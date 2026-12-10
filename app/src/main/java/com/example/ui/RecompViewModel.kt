package com.example.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BodyMetricEntry
import com.example.data.BodyProfile
import com.example.data.CalculatedMacroTargets
import com.example.data.CustomMealItem
import com.example.data.DayDietState
import com.example.data.DayKey
import com.example.data.DayWorkoutState
import com.example.data.DietCategory
import com.example.data.ExerciseTemplate
import com.example.data.OverloadMilestone
import com.example.data.PreloadedProgramData
import com.example.data.RecompBackupPayload
import com.example.data.RecompDatabase
import com.example.data.RecompRepository
import com.example.data.SetLogEntry
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class MainTab(val route: String, val label: String) {
    WORKOUT("tab_workout", "Workout"),
    DIET("tab_diet", "Diet"),
    STATS("tab_stats", "Stats")
}

data class RestTimerUiState(
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false,
    val label: String = "Tap 90s or 60s to start rest",
    val alertTriggered: Boolean = false
)

data class CardioTimerUiState(
    val totalSeconds: Int = 600,
    val remainingSeconds: Int = 600,
    val isRunning: Boolean = false,
    val alertTriggered: Boolean = false
)

data class RecompUiState(
    val isLoading: Boolean = true,
    val currentTab: MainTab = MainTab.WORKOUT,
    val todayDayKey: DayKey = PreloadedProgramData.detectCurrentDayKey(),
    val selectedDay: DayKey = PreloadedProgramData.detectCurrentDayKey(),
    val dietCategoryOverride: DietCategory? = null,
    val payload: RecompBackupPayload? = null,
    val restTimer: RestTimerUiState = RestTimerUiState(),
    val cardioTimer: CardioTimerUiState = CardioTimerUiState(),
    val statusBannerMessage: String? = null,
    val autoStartRestOnSetComplete: Boolean = true,
    val dietAiState: AiCoachUiState = AiCoachUiState.Idle,
    val exerciseAiStates: Map<String, AiCoachUiState> = emptyMap(),
    val weeklyReviewAiState: AiCoachUiState = AiCoachUiState.Idle
)

class RecompViewModel(
    private val repository: RecompRepository,
    private val appContext: Context? = null,
    aiCoachClient: AiCoachClient? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecompUiState())
    val uiState: StateFlow<RecompUiState> = _uiState.asStateFlow()

    private val activeAiCoachClient: AiCoachClient = aiCoachClient ?: FirebaseAiCoachClient(
        customApiKeyProvider = { _uiState.value.payload?.customGeminiApiKey.orEmpty() }
    )

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var restTimerJob: Job? = null
    private var cardioTimerJob: Job? = null
    private var persistJob: Job? = null

    init {
        vmScope.launch {
            val initial = repository.loadOrCreateInitial()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    payload = initial
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        vmScope.cancel()
    }

    private fun persistPayloadAsync(payload: RecompBackupPayload) {
        persistJob?.cancel()
        persistJob = vmScope.launch(Dispatchers.IO) {
            repository.saveSnapshot(payload)
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectDay(day: DayKey) {
        _uiState.update {
            it.copy(
                selectedDay = day,
                dietCategoryOverride = null
            )
        }
    }

    fun setDietCategoryOverride(category: DietCategory?) {
        _uiState.update { it.copy(dietCategoryOverride = category) }
    }

    fun clearBannerMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun showBannerMessage(msg: String) {
        _uiState.update { it.copy(statusBannerMessage = msg) }
    }

    // ---------------- TOP STICKY REST TIMER ----------------
    fun startRestTimer(seconds: Int, label: String = if (seconds >= 90) "90s Compound Rest" else "60s Isolation Rest") {
        restTimerJob?.cancel()
        _uiState.update {
            it.copy(
                restTimer = RestTimerUiState(
                    totalSeconds = seconds,
                    remainingSeconds = seconds,
                    isRunning = true,
                    label = label,
                    alertTriggered = false
                )
            )
        }
        launchRestCountdown()
    }

    fun stopAndResetRestTimer() {
        restTimerJob?.cancel()
        restTimerJob = null
        _uiState.update {
            it.copy(
                restTimer = RestTimerUiState(
                    totalSeconds = 0,
                    remainingSeconds = 0,
                    isRunning = false,
                    label = "Tap 90s or 60s to start rest",
                    alertTriggered = false
                )
            )
        }
    }

    fun togglePauseResumeRestTimer() {
        val current = _uiState.value.restTimer
        if (current.remainingSeconds <= 0) return
        if (current.isRunning) {
            restTimerJob?.cancel()
            restTimerJob = null
            _uiState.update { it.copy(restTimer = current.copy(isRunning = false)) }
        } else {
            _uiState.update { it.copy(restTimer = current.copy(isRunning = true, alertTriggered = false)) }
            launchRestCountdown()
        }
    }

    private fun launchRestCountdown() {
        restTimerJob = vmScope.launch {
            while (isActive && _uiState.value.restTimer.isRunning && _uiState.value.restTimer.remainingSeconds > 0) {
                delay(1000L)
                val nextSec = (_uiState.value.restTimer.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSec == 0) {
                    _uiState.update {
                        it.copy(
                            restTimer = it.restTimer.copy(
                                remainingSeconds = 0,
                                isRunning = false,
                                label = "REST COMPLETE!",
                                alertTriggered = true
                            )
                        )
                    }
                    playCompletionBeepAndVibrate()
                    break
                } else {
                    _uiState.update {
                        it.copy(restTimer = it.restTimer.copy(remainingSeconds = nextSec))
                    }
                }
            }
        }
    }

    // ---------------- 10:00 TREADMILL CARDIO TIMER ----------------
    fun startOrPauseCardioTimer() {
        val current = _uiState.value.cardioTimer
        if (current.isRunning) {
            cardioTimerJob?.cancel()
            cardioTimerJob = null
            _uiState.update { it.copy(cardioTimer = current.copy(isRunning = false)) }
        } else {
            val startFromSeconds = if (current.remainingSeconds <= 0) 600 else current.remainingSeconds
            _uiState.update {
                it.copy(
                    cardioTimer = current.copy(
                        remainingSeconds = startFromSeconds,
                        isRunning = true,
                        alertTriggered = false
                    )
                )
            }
            launchCardioCountdown()
        }
    }

    fun resetCardioTimer() {
        cardioTimerJob?.cancel()
        cardioTimerJob = null
        _uiState.update {
            it.copy(
                cardioTimer = CardioTimerUiState(
                    totalSeconds = 600,
                    remainingSeconds = 600,
                    isRunning = false,
                    alertTriggered = false
                )
            )
        }
    }

    private fun launchCardioCountdown() {
        cardioTimerJob = vmScope.launch {
            while (isActive && _uiState.value.cardioTimer.isRunning && _uiState.value.cardioTimer.remainingSeconds > 0) {
                delay(1000L)
                val nextSec = (_uiState.value.cardioTimer.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSec == 0) {
                    _uiState.update {
                        it.copy(
                            cardioTimer = it.cardioTimer.copy(
                                remainingSeconds = 0,
                                isRunning = false,
                                alertTriggered = true
                            )
                        )
                    }
                    toggleCardioCompleted(forceValue = true)
                    playCompletionBeepAndVibrate()
                    break
                } else {
                    _uiState.update {
                        it.copy(cardioTimer = it.cardioTimer.copy(remainingSeconds = nextSec))
                    }
                }
            }
        }
    }

    private fun playCompletionBeepAndVibrate() {
        vmScope.launch {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 95)
                toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 450)
                delay(500L)
                toneGen.release()
            }
        }
        runCatching {
            val ctx = appContext ?: return@runCatching
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 250), -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(400)
                }
            }
        }
    }

    // ---------------- WORKOUT ACTIONS ----------------
    private fun mutateDayWorkout(day: DayKey = _uiState.value.selectedDay, block: (DayWorkoutState) -> DayWorkoutState) {
        val currentPayload = _uiState.value.payload ?: return
        val existingDay = currentPayload.workoutStates[day.name]
            ?: PreloadedProgramData.buildInitialDayWorkoutState(day)
        val updatedDay = block(existingDay)
        val updatedPayload = currentPayload.copy(
            workoutStates = currentPayload.workoutStates + (day.name to updatedDay)
        )
        _uiState.update { it.copy(payload = updatedPayload) }
        persistPayloadAsync(updatedPayload)
    }

    fun toggleWarmUpCompleted(day: DayKey = _uiState.value.selectedDay) {
        mutateDayWorkout(day) { it.copy(warmUpCompleted = !it.warmUpCompleted) }
    }

    fun updateSetWeightOrReps(
        exerciseId: String,
        setIndex: Int,
        newWeight: String? = null,
        newReps: String? = null,
        day: DayKey = _uiState.value.selectedDay
    ) {
        mutateDayWorkout(day) { state ->
            val currentSets = state.exerciseSets[exerciseId].orEmpty()
            val updatedSets = currentSets.map { entry ->
                if (entry.setIndex == setIndex) {
                    entry.copy(
                        weightKg = newWeight ?: entry.weightKg,
                        reps = newReps ?: entry.reps
                    )
                } else entry
            }
            state.copy(exerciseSets = state.exerciseSets + (exerciseId to updatedSets))
        }
    }

    fun toggleSetCompleted(
        exercise: ExerciseTemplate,
        setIndex: Int,
        day: DayKey = _uiState.value.selectedDay
    ) {
        var becameCompleted = false
        mutateDayWorkout(day) { state ->
            val currentSets = state.exerciseSets[exercise.id].orEmpty()
            val updatedSets = currentSets.map { entry ->
                if (entry.setIndex == setIndex) {
                    becameCompleted = !entry.completed
                    val safeWeight = entry.weightKg.ifBlank { entry.prevWeightKg.ifBlank { "BW" } }
                    val safeReps = entry.reps.ifBlank { entry.prevReps.ifBlank { exercise.minTargetReps.toString() } }
                    entry.copy(
                        weightKg = safeWeight,
                        reps = safeReps,
                        completed = !entry.completed
                    )
                } else entry
            }
            state.copy(exerciseSets = state.exerciseSets + (exercise.id to updatedSets))
        }
        if (becameCompleted && _uiState.value.autoStartRestOnSetComplete) {
            val tag = if (exercise.restSeconds >= 90) "90s Rest" else "60s Rest"
            startRestTimer(exercise.restSeconds, "$tag • ${exercise.name}")
        }
    }

    fun toggleCardioCompleted(forceValue: Boolean? = null, day: DayKey = _uiState.value.selectedDay) {
        mutateDayWorkout(day) { state ->
            state.copy(cardioCompleted = forceValue ?: !state.cardioCompleted)
        }
    }

    fun toggleSaturdayReducedIncline() {
        mutateDayWorkout(DayKey.SATURDAY) { state ->
            state.copy(saturdayReducedIncline = !state.saturdayReducedIncline)
        }
    }

    fun toggleSundayChecklistItem(itemId: String) {
        mutateDayWorkout(DayKey.SUNDAY) { state ->
            val current = state.sundayChecklist[itemId] ?: false
            state.copy(sundayChecklist = state.sundayChecklist + (itemId to !current))
        }
    }

    fun commitSessionToHistoryForNextWeek(day: DayKey = _uiState.value.selectedDay) {
        val currentPayload = _uiState.value.payload ?: return
        val dayState = currentPayload.workoutStates[day.name] ?: return
        val templates = PreloadedProgramData.exercisesByDay[day].orEmpty()
        val dateStr = SimpleDateFormat("MMM d", Locale.US).format(Date())

        val newMilestones = mutableListOf<OverloadMilestone>()
        val rolledSetsMap = dayState.exerciseSets.mapValues { (exId, sets) ->
            val template = templates.firstOrNull { it.id == exId }
            if (template != null && hasHitTopReps(template, sets)) {
                val topWeight = sets.firstOrNull()?.weightKg ?: "BW"
                val repsJoined = sets.joinToString(", ") { it.reps }
                newMilestones.add(
                    OverloadMilestone(
                        id = "ov_${UUID.randomUUID().toString().take(8)}",
                        dateLabel = dateStr,
                        exerciseName = template.name,
                        dayName = day.fullName,
                        achievedWeightKg = if (topWeight == "BW") "Bodyweight" else "$topWeight kg",
                        achievedReps = repsJoined,
                        recommendation = "Hit top reps (${template.maxTargetReps})! Add +1–2 kg next ${day.fullName}"
                    )
                )
            }
            sets.map { s ->
                s.copy(
                    prevWeightKg = s.weightKg.ifBlank { s.prevWeightKg },
                    prevReps = s.reps.ifBlank { s.prevReps }
                )
            }
        }

        val updatedDayState = dayState.copy(exerciseSets = rolledSetsMap)
        val updatedPayload = currentPayload.copy(
            workoutStates = currentPayload.workoutStates + (day.name to updatedDayState),
            overloadHistory = (newMilestones + currentPayload.overloadHistory).take(25)
        )
        _uiState.update {
            it.copy(
                payload = updatedPayload,
                statusBannerMessage = "Saved! Current weights & reps are now your Previous Session benchmark."
            )
        }
        persistPayloadAsync(updatedPayload)
    }

    fun applyProgressiveOverloadIncrement(
        exercise: ExerciseTemplate,
        incrementKg: Double,
        day: DayKey = _uiState.value.selectedDay
    ) {
        val currentPayload = _uiState.value.payload ?: return
        val dayState = currentPayload.workoutStates[day.name]
            ?: PreloadedProgramData.buildInitialDayWorkoutState(day)
        val currentSets = dayState.exerciseSets[exercise.id].orEmpty()
        if (currentSets.isEmpty()) return

        var appliedWeightLabel = ""
        val updatedSets = currentSets.map { s ->
            val baseWeight = s.weightKg.trim().toDoubleOrNull()
                ?: s.prevWeightKg.trim().toDoubleOrNull()
                ?: exercise.defaultPrevWeightKg
            val newWeightVal = (baseWeight + incrementKg).coerceAtLeast(0.0)
            val formattedWeight = if (newWeightVal % 1.0 == 0.0) {
                newWeightVal.toInt().toString()
            } else {
                String.format(Locale.US, "%.1f", newWeightVal)
            }
            if (appliedWeightLabel.isEmpty()) {
                appliedWeightLabel = formattedWeight
            }
            s.copy(
                weightKg = formattedWeight,
                prevWeightKg = formattedWeight,
                prevReps = s.reps.ifBlank { s.prevReps }
            )
        }

        val incText = if (incrementKg % 1.0 == 0.0) "+${incrementKg.toInt()} kg" else "+$incrementKg kg"
        val dateStr = SimpleDateFormat("MMM d", Locale.US).format(Date())
        val milestone = OverloadMilestone(
            id = "ov_${UUID.randomUUID().toString().take(8)}",
            dateLabel = dateStr,
            exerciseName = exercise.name,
            dayName = day.fullName,
            achievedWeightKg = "$appliedWeightLabel kg ($incText)",
            achievedReps = currentSets.firstOrNull()?.reps ?: "${exercise.maxTargetReps}",
            recommendation = "Auto-applied $incText overload -> Next target: $appliedWeightLabel kg"
        )

        val updatedDayState = dayState.copy(
            exerciseSets = dayState.exerciseSets + (exercise.id to updatedSets)
        )
        val updatedPayload = currentPayload.copy(
            workoutStates = currentPayload.workoutStates + (day.name to updatedDayState),
            overloadHistory = (listOf(milestone) + currentPayload.overloadHistory).take(25)
        )

        _uiState.update {
            it.copy(
                payload = updatedPayload,
                statusBannerMessage = "Applied $incText to ${exercise.name} → Next target set to $appliedWeightLabel kg!"
            )
        }
        persistPayloadAsync(updatedPayload)
    }

    fun resetDayCheckmarks(day: DayKey = _uiState.value.selectedDay) {
        mutateDayWorkout(day) { state ->
            val clearedSets = state.exerciseSets.mapValues { (_, list) ->
                list.map { it.copy(completed = false) }
            }
            val clearedSunday = state.sundayChecklist.mapValues { false }
            state.copy(
                warmUpCompleted = false,
                exerciseSets = clearedSets,
                cardioCompleted = false,
                sundayChecklist = clearedSunday
            )
        }
        showBannerMessage("${day.fullName} checkmarks reset.")
    }

    // ---------------- DIET & MACRO ACTIONS ----------------
    private fun mutateDayDiet(day: DayKey = _uiState.value.selectedDay, block: (DayDietState) -> DayDietState) {
        val currentPayload = _uiState.value.payload ?: return
        val existing = currentPayload.dietStates[day.name] ?: DayDietState(day = day)
        val updated = block(existing)
        val updatedPayload = currentPayload.copy(
            dietStates = currentPayload.dietStates + (day.name to updated)
        )
        _uiState.update { it.copy(payload = updatedPayload) }
        persistPayloadAsync(updatedPayload)
    }

    fun togglePresetMealCompleted(mealId: String, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            val updatedSet = if (state.completedMealIds.contains(mealId)) {
                state.completedMealIds - mealId
            } else {
                state.completedMealIds + mealId
            }
            state.copy(completedMealIds = updatedSet)
        }
    }

    fun restoreSwappedPresetMeal(mealId: String, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            state.copy(
                completedMealIds = state.completedMealIds + mealId,
                customMeals = state.customMeals.filterNot { it.replacesMealId == mealId }
            )
        }
        showBannerMessage("Restored original preset meal.")
    }

    fun addCustomMeal(
        title: String,
        calories: Int,
        proteinGrams: Int,
        replaceBreakfast: Boolean,
        day: DayKey = _uiState.value.selectedDay
    ) {
        val activeCategory = _uiState.value.dietCategoryOverride ?: day.dietCategory
        val breakfastMealId = PreloadedProgramData.presetMealsByCategory[activeCategory]
            ?.firstOrNull()
            ?.id
        mutateDayDiet(day) { state ->
            val newItem = CustomMealItem(
                id = "cm_${UUID.randomUUID().toString().take(8)}",
                day = day,
                title = if (replaceBreakfast) "Swap: $title" else title,
                calories = calories.coerceAtLeast(0),
                proteinGrams = proteinGrams.coerceAtLeast(0),
                completed = true,
                replacesMealId = if (replaceBreakfast) breakfastMealId else null
            )
            val updatedCompletedIds = if (replaceBreakfast && breakfastMealId != null) {
                state.completedMealIds - breakfastMealId
            } else {
                state.completedMealIds
            }
            state.copy(
                completedMealIds = updatedCompletedIds,
                customMeals = state.customMeals + newItem
            )
        }
        showBannerMessage("Added '$title' (${calories} kcal | ${proteinGrams}g P)")
    }

    fun toggleCustomMealCompleted(customMealId: String, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            state.copy(
                customMeals = state.customMeals.map {
                    if (it.id == customMealId) it.copy(completed = !it.completed) else it
                }
            )
        }
    }

    fun removeCustomMeal(customMealId: String, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            state.copy(
                customMeals = state.customMeals.filterNot { it.id == customMealId }
            )
        }
    }

    fun setCookingOilTsp(tsp: Int, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            state.copy(cookingOilTsp = tsp.coerceIn(0, 4))
        }
    }

    fun adjustWaterMl(deltaMl: Int, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            state.copy(waterMl = (state.waterMl + deltaMl).coerceIn(0, 4000))
        }
    }

    fun setWaterMl(targetMl: Int, day: DayKey = _uiState.value.selectedDay) {
        mutateDayDiet(day) { state ->
            state.copy(waterMl = targetMl.coerceIn(0, 4000))
        }
    }

    // ---------------- STATS, STEPS, BODY METRICS & JSON BACKUP ----------------
    fun updateDailySteps(steps: Int, day: DayKey = _uiState.value.selectedDay) {
        val currentPayload = _uiState.value.payload ?: return
        val clamped = steps.coerceIn(0, 40000)
        val updatedPayload = currentPayload.copy(
            dailyStepsByDay = currentPayload.dailyStepsByDay + (day.name to clamped)
        )
        _uiState.update { it.copy(payload = updatedPayload) }
        persistPayloadAsync(updatedPayload)
    }

    fun adjustDailySteps(delta: Int, day: DayKey = _uiState.value.selectedDay) {
        val currentPayload = _uiState.value.payload ?: return
        val currentSteps = currentPayload.dailyStepsByDay[day.name] ?: 8000
        updateDailySteps(currentSteps + delta, day)
    }

    fun saveBodyProfileAndRecalculate(
        heightCm: Double,
        heightFeet: Int,
        heightInches: Int,
        useCmForHeight: Boolean,
        newWeightKg: Double
    ) {
        val currentPayload = _uiState.value.payload ?: return
        val safeWeight = ((newWeightKg * 10.0).toInt() / 10.0).coerceIn(35.0, 180.0)
        val safeHeightCm = ((heightCm * 10.0).toInt() / 10.0).coerceIn(120.0, 230.0)
        val updatedProfile = BodyProfile(
            heightCm = safeHeightCm,
            heightFeet = heightFeet.coerceIn(3, 7),
            heightInches = heightInches.coerceIn(0, 11),
            useCmForHeight = useCmForHeight,
            currentWeightKg = safeWeight,
            targetBodyFatLabel = "10–12% (V-Taper Shred)"
        )

        val latestWaistCm = currentPayload.bodyMetrics.lastOrNull()?.waistCm ?: 74.9
        val todayLabel = SimpleDateFormat("MMM d", Locale.US).format(Date())
        val weightLogEntry = BodyMetricEntry(
            id = "bm_${UUID.randomUUID().toString().take(8)}",
            dateLabel = todayLabel,
            timestampMillis = System.currentTimeMillis(),
            weightKg = safeWeight,
            waistCm = latestWaistCm,
            notes = "Profile update (${updatedProfile.formattedHeightShort})"
        )

        val newMacros = CalculatedMacroTargets.fromWeightAndCategory(safeWeight, DietCategory.NON_VEG)
        val updatedPayload = currentPayload.copy(
            bodyProfile = updatedProfile,
            bodyMetrics = currentPayload.bodyMetrics + weightLogEntry
        )
        _uiState.update {
            it.copy(
                payload = updatedPayload,
                statusBannerMessage = "Saved ${updatedProfile.formattedHeightShort}, ${safeWeight}kg • Recalculated: ${newMacros.targetProteinGrams}g Protein & ~${newMacros.targetKcalMid} kcal/day"
            )
        }
        persistPayloadAsync(updatedPayload)
    }

    fun addBodyMetricEntry(
        dateLabel: String,
        weightKg: Double,
        waistCm: Double,
        notes: String
    ) {
        val currentPayload = _uiState.value.payload ?: return
        val roundedWeight = ((weightKg * 10.0).toInt() / 10.0).coerceIn(35.0, 180.0)
        val entry = BodyMetricEntry(
            id = "bm_${UUID.randomUUID().toString().take(8)}",
            dateLabel = dateLabel.ifBlank {
                SimpleDateFormat("MMM d", Locale.US).format(Date())
            },
            timestampMillis = System.currentTimeMillis(),
            weightKg = roundedWeight,
            waistCm = ((waistCm * 10.0).toInt() / 10.0).coerceIn(50.0, 130.0),
            notes = notes.trim()
        )
        val updatedProfile = currentPayload.bodyProfile.copy(currentWeightKg = roundedWeight)
        val updatedPayload = currentPayload.copy(
            bodyProfile = updatedProfile,
            bodyMetrics = currentPayload.bodyMetrics + entry
        )
        _uiState.update {
            it.copy(
                payload = updatedPayload,
                statusBannerMessage = "Logged ${entry.weightKg} kg • ${entry.waistCm} cm (${entry.waistInches}\") waist"
            )
        }
        persistPayloadAsync(updatedPayload)
    }

    // ---------------- GEMINI AI FITNESS COACH ACTIONS ----------------
    fun saveCustomGeminiApiKey(rawKey: String) {
        val currentPayload = _uiState.value.payload ?: return
        val cleaned = rawKey.trim()
        val updatedPayload = currentPayload.copy(customGeminiApiKey = cleaned)
        val bannerMsg = if (cleaned.isNotEmpty()) {
            "Gemini API key saved locally on your phone (Direct Mode active — no App Check required)."
        } else {
            "Cleared local Gemini API key."
        }
        _uiState.update {
            it.copy(
                payload = updatedPayload,
                statusBannerMessage = bannerMsg
            )
        }
        persistPayloadAsync(updatedPayload)
    }

    fun askAiSmartMealSwap(
        eatenDescription: String,
        alreadyConsumedKcal: Int,
        alreadyConsumedProtein: Int
    ) {
        if (eatenDescription.isBlank()) {
            showBannerMessage("Enter what you ate so the AI Coach can calculate macros & adjust your meals.")
            return
        }
        val state = _uiState.value
        val payload = state.payload ?: return
        val day = state.selectedDay
        val activeCategory = state.dietCategoryOverride ?: day.dietCategory
        val dayDiet = payload.dietStates[day.name] ?: DayDietState(day = day)
        val macroTargets = CalculatedMacroTargets.fromWeightAndCategory(
            payload.bodyProfile.currentWeightKg,
            activeCategory
        )

        val prompt = AiCoachPromptBuilder.buildSmartMealSwapPrompt(
            eatenDescription = eatenDescription.trim(),
            day = day,
            activeCategory = activeCategory,
            profile = payload.bodyProfile,
            macroTargets = macroTargets,
            alreadyConsumedKcal = alreadyConsumedKcal,
            alreadyConsumedProtein = alreadyConsumedProtein,
            cookingOilTsp = dayDiet.cookingOilTsp
        )

        vmScope.launch {
            _uiState.update { it.copy(dietAiState = AiCoachUiState.Loading) }
            try {
                val fullText = activeAiCoachClient.streamResponse(prompt) { partial ->
                    _uiState.update { it.copy(dietAiState = AiCoachUiState.Streaming(partial)) }
                }
                if (fullText.isNotBlank()) {
                    _uiState.update { it.copy(dietAiState = AiCoachUiState.Success(fullText)) }
                } else {
                    _uiState.update {
                        it.copy(dietAiState = AiCoachUiState.Error("AI Coach returned an empty response."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("RecompViewModel", "Smart Meal Swap AI timed out", e)
                _uiState.update {
                    it.copy(dietAiState = AiCoachUiState.Error("AI Coach timed out. Please try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RecompViewModel", "Smart Meal Swap AI failed", e)
                _uiState.update {
                    it.copy(dietAiState = AiCoachUiState.Error(e.localizedMessage ?: "AI Coach request failed."))
                }
            }
        }
    }

    fun askAiExerciseHelper(exercise: ExerciseTemplate) {
        val payload = _uiState.value.payload ?: return
        val prompt = AiCoachPromptBuilder.buildExerciseHelperPrompt(
            exercise = exercise,
            profile = payload.bodyProfile
        )

        vmScope.launch {
            _uiState.update {
                it.copy(exerciseAiStates = it.exerciseAiStates + (exercise.id to AiCoachUiState.Loading))
            }
            try {
                val fullText = activeAiCoachClient.streamResponse(prompt) { partial ->
                    _uiState.update {
                        it.copy(
                            exerciseAiStates = it.exerciseAiStates + (exercise.id to AiCoachUiState.Streaming(partial))
                        )
                    }
                }
                if (fullText.isNotBlank()) {
                    _uiState.update {
                        it.copy(
                            exerciseAiStates = it.exerciseAiStates + (exercise.id to AiCoachUiState.Success(fullText))
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            exerciseAiStates = it.exerciseAiStates + (exercise.id to AiCoachUiState.Error("AI Coach returned an empty response."))
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("RecompViewModel", "Exercise Helper AI timed out", e)
                _uiState.update {
                    it.copy(
                        exerciseAiStates = it.exerciseAiStates + (exercise.id to AiCoachUiState.Error("AI Coach timed out. Please try again."))
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RecompViewModel", "Exercise Helper AI failed", e)
                _uiState.update {
                    it.copy(
                        exerciseAiStates = it.exerciseAiStates + (exercise.id to AiCoachUiState.Error(e.localizedMessage ?: "AI Coach request failed."))
                    )
                }
            }
        }
    }

    fun dismissExerciseAiHelper(exerciseId: String) {
        _uiState.update {
            it.copy(exerciseAiStates = it.exerciseAiStates - exerciseId)
        }
    }

    fun askAiWeeklyReview() {
        val payload = _uiState.value.payload ?: return
        val prompt = AiCoachPromptBuilder.buildWeeklyReviewPrompt(payload)

        vmScope.launch {
            _uiState.update { it.copy(weeklyReviewAiState = AiCoachUiState.Loading) }
            try {
                val fullText = activeAiCoachClient.streamResponse(prompt) { partial ->
                    _uiState.update { it.copy(weeklyReviewAiState = AiCoachUiState.Streaming(partial)) }
                }
                if (fullText.isNotBlank()) {
                    _uiState.update { it.copy(weeklyReviewAiState = AiCoachUiState.Success(fullText)) }
                } else {
                    _uiState.update {
                        it.copy(weeklyReviewAiState = AiCoachUiState.Error("AI Coach returned an empty response."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("RecompViewModel", "Weekly Review AI timed out", e)
                _uiState.update {
                    it.copy(weeklyReviewAiState = AiCoachUiState.Error("AI Coach timed out. Please try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RecompViewModel", "Weekly Review AI failed", e)
                _uiState.update {
                    it.copy(weeklyReviewAiState = AiCoachUiState.Error(e.localizedMessage ?: "AI Coach request failed."))
                }
            }
        }
    }

    fun deleteBodyMetricEntry(id: String) {
        val currentPayload = _uiState.value.payload ?: return
        if (currentPayload.bodyMetrics.size <= 1) {
            showBannerMessage("Keep at least 1 baseline entry for trend comparison.")
            return
        }
        val updatedPayload = currentPayload.copy(
            bodyMetrics = currentPayload.bodyMetrics.filterNot { it.id == id }
        )
        _uiState.update { it.copy(payload = updatedPayload) }
        persistPayloadAsync(updatedPayload)
    }

    fun getExportJsonString(): String {
        val payload = _uiState.value.payload ?: repository.buildDefaultPayload()
        return repository.exportToJsonString(payload)
    }

    fun importBackupJson(rawJson: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        vmScope.launch {
            val result = repository.importJsonAndSave(rawJson)
            result.fold(
                onSuccess = { imported ->
                    _uiState.update {
                        it.copy(
                            payload = imported,
                            statusBannerMessage = "Backup JSON restored successfully!"
                        )
                    }
                    onResult(true, "Backup JSON restored successfully!")
                },
                onFailure = { err ->
                    val msg = "Invalid JSON backup: ${err.localizedMessage ?: "Parse error"}"
                    _uiState.update { it.copy(statusBannerMessage = msg) }
                    onResult(false, msg)
                }
            )
        }
    }

    companion object {
        fun hasHitTopReps(template: ExerciseTemplate, sets: List<SetLogEntry>): Boolean {
            if (sets.isEmpty()) return false
            return sets.all { set ->
                val numericReps = set.reps.trim().toIntOrNull() ?: 0
                set.completed && numericReps >= template.maxTargetReps
            }
        }

        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = RecompDatabase.getInstance(context)
                    val repo = RecompRepository(db.recompKvDao())
                    return RecompViewModel(repo, context.applicationContext) as T
                }
            }
        }
    }
}
