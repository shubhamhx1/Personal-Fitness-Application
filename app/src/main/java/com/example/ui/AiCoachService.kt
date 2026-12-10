package com.example.ui

import android.util.Log
import com.example.BuildConfig
import com.example.data.BodyProfile
import com.example.data.CalculatedMacroTargets
import com.example.data.DayKey
import com.example.data.DietCategory
import com.example.data.ExerciseTemplate
import com.example.data.RecompBackupPayload
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "AiCoachService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private const val COACH_SYSTEM_PROMPT = """
You are My Fitness AI, an elite body recomposition and V-taper strength coach.
Athlete Goal: V-taper shredded physique at 10-12% body fat.
Diet Rules:
- Monday & Saturday are STRICTLY Pure Veg (zero meat, zero eggs; use paneer, soya chunks, whey, tofu, dal, Greek yogurt/curd).
- Tuesday, Wednesday, Thursday, Friday & Sunday allow Non-Veg (eggs, chicken breast, fish, whey).
- Maximum 2 teaspoons (10 ml) cooking oil per day across all meals.
Output Formatting Rules:
- Keep every response concise, punchy, and formatted in clean bullet points (•).
- Do not use markdown tables or long paragraphs that overflow narrow mobile screens.
"""

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Loading : AiCoachUiState
    data class Streaming(val text: String) : AiCoachUiState
    data class Success(val text: String) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

interface AiCoachClient {
    suspend fun streamResponse(
        prompt: String,
        onPartialText: (String) -> Unit
    ): String
}

// Data classes for direct Gemini REST API payload serialization/deserialization via Moshi
internal data class GeminiRestPart(
    val text: String? = null,
    val thought: Boolean? = null
)
internal data class GeminiRestContent(val role: String? = null, val parts: List<GeminiRestPart> = emptyList())
internal data class GeminiRestRequest(
    val systemInstruction: GeminiRestContent? = null,
    val contents: List<GeminiRestContent>
)
internal data class GeminiRestCandidate(val content: GeminiRestContent? = null)
internal data class GeminiRestResponse(val candidates: List<GeminiRestCandidate>? = null)
internal data class GeminiModelDescriptor(
    val name: String? = null,
    val supportedGenerationMethods: List<String>? = null
)
internal data class GeminiModelListResponse(
    val models: List<GeminiModelDescriptor>? = null
)

class FirebaseAiCoachClient(
    private val customApiKeyProvider: () -> String = { "" }
) : AiCoachClient {

    private val moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }
    private val requestAdapter by lazy { moshi.adapter(GeminiRestRequest::class.java) }
    private val responseAdapter by lazy { moshi.adapter(GeminiRestResponse::class.java) }
    private val modelListAdapter by lazy { moshi.adapter(GeminiModelListResponse::class.java) }

    private val coachSystemInstruction = content {
        text(COACH_SYSTEM_PROMPT.trimIndent())
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    /**
     * Resolves an active direct Gemini API key from either:
     * 1. In-app key saved in local device storage (`customApiKeyProvider()`)
     * 2. Build-time key injected via AI Studio Secrets (`BuildConfig.GEMINI_API_KEY`)
     */
    fun resolveDirectApiKey(): String? {
        val localKey = customApiKeyProvider().trim()
        if (isValidGeminiKey(localKey)) return localKey

        val buildConfigKey = runCatching { BuildConfig.GEMINI_API_KEY.trim() }.getOrDefault("")
        if (isValidGeminiKey(buildConfigKey)) return buildConfigKey

        return null
    }

    private fun isValidGeminiKey(candidate: String): Boolean {
        if (candidate.length < 16) return false
        val upper = candidate.uppercase()
        if (upper.contains("PLACEHOLDER") || upper.contains("DEFAULT_VALUE") || upper.contains("YOUR_")) {
            return false
        }
        return true
    }

    private fun discoverAvailableGeminiModel(apiKey: String, alreadyTried: Set<String>): String? {
        return runCatching {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            if (conn.responseCode in 200..299) {
                val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val list = modelListAdapter.fromJson(raw)?.models.orEmpty()
                val generateModels = list.filter { m ->
                    m.supportedGenerationMethods.orEmpty().contains("generateContent")
                }.mapNotNull { m ->
                    m.name?.removePrefix("models/")
                }.filter { id ->
                    id !in alreadyTried &&
                        !id.contains("image", ignoreCase = true) &&
                        !id.contains("tts", ignoreCase = true) &&
                        !id.contains("embedding", ignoreCase = true)
                }
                generateModels.firstOrNull { it.contains("flash", ignoreCase = true) }
                    ?: generateModels.firstOrNull { it.startsWith("gemini", ignoreCase = true) }
            } else null
        }.getOrNull()
    }

    private suspend fun callDirectGeminiRestApi(
        apiKey: String,
        prompt: String,
        onPartialText: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val candidateModels = ArrayDeque(
            listOf(
                "gemini-3.8-flash",
                "gemini-flash-latest",
                "gemini-4-hydrogen",
                "gemini-3.5-flash-lite"
            )
        )
        val triedModels = mutableSetOf<String>()
        var attemptedDiscovery = false
        var lastError: Exception? = null

        val payload = GeminiRestRequest(
            systemInstruction = GeminiRestContent(
                parts = listOf(GeminiRestPart(text = COACH_SYSTEM_PROMPT.trimIndent()))
            ),
            contents = listOf(
                GeminiRestContent(
                    role = "user",
                    parts = listOf(GeminiRestPart(text = prompt))
                )
            )
        )
        val bodyJson = requestAdapter.toJson(payload)

        while (candidateModels.isNotEmpty()) {
            val modelId = candidateModels.removeFirst()
            if (!triedModels.add(modelId)) continue

            try {
                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20_000
                    readTimeout = 25_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }

                conn.outputStream.use { os ->
                    os.write(bodyJson.toByteArray(Charsets.UTF_8))
                }

                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val rawResponse = stream?.let {
                    BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() }
                }.orEmpty()

                if (status in 200..299) {
                    val parsed = responseAdapter.fromJson(rawResponse)
                    val allParts = parsed?.candidates
                        ?.firstOrNull()
                        ?.content
                        ?.parts
                        .orEmpty()
                    // Exclude internal chain-of-thought parts (thought == true)
                    val nonThoughtText = allParts
                        .filter { it.thought != true }
                        .mapNotNull { it.text }
                        .joinToString("")
                        .trim()
                    val text = nonThoughtText.ifEmpty {
                        allParts.mapNotNull { it.text }.joinToString("").trim()
                    }

                    if (text.isNotEmpty()) {
                        onPartialText(text)
                        return@withContext text
                    } else {
                        throw IllegalStateException("Gemini returned an empty response.")
                    }
                } else {
                    // Check if the error specifically indicates an invalid API key
                    val isInvalidKey = status == 401 ||
                        rawResponse.contains("API_KEY_INVALID", ignoreCase = true) ||
                        rawResponse.contains("API key not valid", ignoreCase = true)
                    if (isInvalidKey) {
                        throw IllegalStateException(
                            "Invalid Gemini API key. Please check your Gemini API key in the Stats tab."
                        )
                    }

                    // If the API returns 404 suggesting a newer model ID ("use models/<name>"), queue it first
                    if (status == 404) {
                        val suggestedModel = Regex("models/([a-zA-Z0-9._-]+)")
                            .findAll(rawResponse)
                            .mapNotNull { it.groupValues.getOrNull(1) }
                            .firstOrNull { it != modelId && it !in triedModels }
                        if (!suggestedModel.isNullOrBlank()) {
                            candidateModels.addFirst(suggestedModel)
                        }
                    }

                    lastError = IllegalStateException("Gemini API HTTP $status ($modelId): ${rawResponse.take(180)}")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                Log.w(TAG, "Direct Gemini REST call with $modelId failed: ${e.message}")
                if (e.message?.contains("Invalid Gemini API key") == true) {
                    throw e
                }
            }

            // If all static models have been tried and failed, query /v1beta/models once to auto-discover an active Flash model
            if (candidateModels.isEmpty() && !attemptedDiscovery) {
                attemptedDiscovery = true
                val discovered = discoverAvailableGeminiModel(apiKey, triedModels)
                if (!discovered.isNullOrBlank()) {
                    candidateModels.addLast(discovered)
                }
            }
        }
        throw lastError ?: IllegalStateException("Direct Gemini API request failed.")
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun streamResponse(
        prompt: String,
        onPartialText: (String) -> Unit
    ): String {
        // 1. Direct Gemini API Key Mode (bypasses Firebase App Check completely on physical phones)
        val directApiKey = resolveDirectApiKey()
        if (!directApiKey.isNullOrBlank()) {
            return callDirectGeminiRestApi(directApiKey, prompt, onPartialText)
        }

        // 2. Fallback to Firebase AI Logic if no direct API key is configured yet
        return try {
            runWithFallback { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onPartialText(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("App Check", ignoreCase = true) || msg.contains("token is invalid", ignoreCase = true)) {
                throw IllegalStateException(
                    "To use AI Coach directly on your phone without App Check, paste your Gemini API Key in the 'Gemini API Key (Phone Direct Mode)' card in the Stats tab (or add GEMINI_API_KEY in AI Studio Secrets)."
                )
            }
            throw e
        }
    }
}

object AiCoachPromptBuilder {

    fun buildSmartMealSwapPrompt(
        eatenDescription: String,
        day: DayKey,
        activeCategory: DietCategory,
        profile: BodyProfile,
        macroTargets: CalculatedMacroTargets,
        alreadyConsumedKcal: Int,
        alreadyConsumedProtein: Int,
        cookingOilTsp: Int
    ): String {
        val vegRule = if (activeCategory == DietCategory.PURE_VEG || day == DayKey.MONDAY || day == DayKey.SATURDAY) {
            "STRICT PURE VEG DAY (Mon/Sat) — NO eggs, NO chicken/meat. If the user mentions eggs/meat on Mon/Sat, flag it and suggest a Pure Veg high-protein fix (paneer, whey, soya chunks, curd)."
        } else {
            "NON-VEG DAY (${day.fullName}) — Eggs, chicken breast, whey, and lean protein allowed."
        }
        return """
            Athlete Stats: ${profile.formattedHeightShort}, ${profile.currentWeightKg} kg, Goal: ${profile.targetBodyFatLabel}.
            Day: ${day.fullName} (${activeCategory.title}).
            Daily Target: ${macroTargets.targetKcalMin}–${macroTargets.targetKcalMax} kcal | ${macroTargets.targetProteinGrams}g Protein (2.0g/kg).
            Already Logged Today (before this meal): $alreadyConsumedKcal kcal | ${alreadyConsumedProtein}g Protein | Oil used: $cookingOilTsp / 2 tsp max.
            Dietary Rule Today: $vegRule

            What I just ate: "$eatenDescription"

            Give me a concise 4-bullet response:
            • Estimated Macros: <exact number> kcal | <exact number>g Protein (for what I just ate).
            • Remaining Daily Budget (subtracting what I ate + already logged meals from ${macroTargets.targetKcalMid} kcal and ${macroTargets.targetProteinGrams}g protein).
            • Exact Lunch Adjustment (specific food quantities in grams/pieces respecting $vegRule).
            • Exact Dinner Adjustment (zero/low carb, high protein to lock in ${macroTargets.targetProteinGrams}g protein under 2 tsp total oil).
        """.trimIndent()
    }

    /**
     * Extracts the estimated calories (kcal) and protein (grams) from an AI meal swap response
     * so the user can apply the meal directly to today's macro log with 1 tap.
     */
    fun extractEstimatedMacros(aiText: String): Pair<Int, Int> {
        val firstSection = aiText.lines().take(5).joinToString(" ")
        val kcalMatch = Regex("(\\d{2,4})\\s*(?:kcal|cal|calories)", RegexOption.IGNORE_CASE)
            .find(firstSection) ?: Regex("(\\d{2,4})\\s*(?:kcal|cal|calories)", RegexOption.IGNORE_CASE).find(aiText)
        val proteinMatch = Regex("(\\d{1,3})\\s*g\\s*(?:of\\s+)?protein", RegexOption.IGNORE_CASE)
            .find(firstSection) ?: Regex("(\\d{1,3})\\s*g\\s*(?:of\\s+)?protein", RegexOption.IGNORE_CASE).find(aiText)

        val kcal = (kcalMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 350).coerceIn(50, 2500)
        val protein = (proteinMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 22).coerceIn(0, 200)
        return kcal to protein
    }

    fun buildExerciseHelperPrompt(
        exercise: ExerciseTemplate,
        profile: BodyProfile
    ): String {
        return """
            Athlete Stats: ${profile.formattedHeightShort}, ${profile.currentWeightKg} kg, Goal: ${profile.targetBodyFatLabel}.
            Exercise: ${exercise.name} (${exercise.setsCount} sets × ${exercise.repRangeLabel}, Rest: ${exercise.restSeconds}s).
            Existing Cue: ${exercise.formCue ?: "Controlled tempo, full range of motion"}.

            Provide a short, high-impact response with:
            • 3-Bullet Form Checklist tailored for a ${profile.formattedHeightShort}, ${profile.currentWeightKg} kg lifter targeting V-taper aesthetics.
            • 2 Instant Gym Substitutes (1 Dumbbell/Cable option + 1 Machine option) if this station is busy, with exact sets × reps.
        """.trimIndent()
    }

    fun buildWeeklyReviewPrompt(
        payload: RecompBackupPayload
    ): String {
        val profile = payload.bodyMetrics
        val firstMetric = profile.firstOrNull()
        val latestMetric = profile.lastOrNull()
        val avgSteps = if (payload.dailyStepsByDay.isNotEmpty()) {
            payload.dailyStepsByDay.values.average().toInt()
        } else 8000

        val topRepExercises = mutableListOf<String>()
        var totalCompletedSets = 0
        payload.workoutStates.forEach { (dayName, dayState) ->
            val dayKey = runCatching { DayKey.valueOf(dayName) }.getOrNull() ?: return@forEach
            val templates = com.example.data.PreloadedProgramData.exercisesByDay[dayKey].orEmpty()
            templates.forEach { ex ->
                val sets = dayState.exerciseSets[ex.id].orEmpty()
                totalCompletedSets += sets.count { it.completed }
                if (RecompViewModel.hasHitTopReps(ex, sets)) {
                    val w = sets.firstOrNull()?.weightKg ?: "BW"
                    val r = sets.firstOrNull()?.reps ?: "${ex.maxTargetReps}"
                    topRepExercises.add("${ex.name} ($w kg × $r)")
                }
            }
        }

        val topRepsSummary = if (topRepExercises.isEmpty()) {
            "Recent milestones: ${payload.overloadHistory.take(3).joinToString { "${it.exerciseName} (${it.achievedWeightKg} × ${it.achievedReps})" }}"
        } else {
            "Hit top target reps this week on: ${topRepExercises.joinToString()}"
        }

        return """
            Athlete Profile: ${payload.bodyProfile.formattedHeightShort}, Current Weight: ${payload.bodyProfile.currentWeightKg} kg, Goal: ${payload.bodyProfile.targetBodyFatLabel}.
            Weight & Waist Trend: Start (${firstMetric?.weightKg ?: 60.0} kg, ${firstMetric?.waistCm ?: 78.7} cm waist) -> Latest (${latestMetric?.weightKg ?: payload.bodyProfile.currentWeightKg} kg, ${latestMetric?.waistCm ?: 74.9} cm waist).
            Average Daily Steps: $avgSteps steps/day (Goal: 8,000–10,000).
            Sets Completed This Week: $totalCompletedSets sets.
            Progressive Overload Status: $topRepsSummary.

            Give me a concise 4-bullet AI Weekly Review:
            • Fat-Loss & Waist-to-Shoulder V-Taper Pace (analyze weight & navel waist trend).
            • Progressive Overload Action Plan (which lifts to increase by +1–2 kg next week).
            • Step Count & Cardio Assessment (vs. 8k–10k daily goal).
            • #1 Priority Focus for Next Week's Recomp Target (${CalculatedMacroTargets.fromWeightAndCategory(payload.bodyProfile.currentWeightKg, DietCategory.NON_VEG).targetProteinGrams}g daily protein).
        """.trimIndent()
    }
}
