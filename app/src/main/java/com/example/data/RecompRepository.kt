package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecompRepository(private val dao: RecompKvDao) {

    companion object {
        private const val MASTER_SNAPSHOT_KEY = "shubham_recomp_master_v1"
        private val moshi: Moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        private val payloadAdapter = moshi.adapter(RecompBackupPayload::class.java)
    }

    val stateFlow: Flow<RecompBackupPayload?> = dao.observeAll().map { list ->
        val record = list.firstOrNull { it.key == MASTER_SNAPSHOT_KEY }
        record?.let { parseBackupJson(it.jsonValue).getOrNull() }
    }

    suspend fun loadOrCreateInitial(): RecompBackupPayload {
        val existing = dao.getByKey(MASTER_SNAPSHOT_KEY)
        if (existing != null) {
            val parsed = parseBackupJson(existing.jsonValue).getOrNull()
            if (parsed != null) return parsed
        }
        val initial = buildDefaultPayload()
        saveSnapshot(initial)
        return initial
    }

    suspend fun saveSnapshot(payload: RecompBackupPayload) {
        val json = serializeToJson(payload)
        dao.upsert(RecompKvEntity(key = MASTER_SNAPSHOT_KEY, jsonValue = json))
    }

    suspend fun importJsonAndSave(rawJson: String): Result<RecompBackupPayload> {
        val parsedResult = parseBackupJson(rawJson)
        return parsedResult.onSuccess { payload ->
            saveSnapshot(payload)
        }
    }

    fun exportToJsonString(payload: RecompBackupPayload): String {
        val stamped = payload.copy(
            exportedAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        )
        return serializeToJson(stamped, indentSpaces = 2)
    }

    fun buildDefaultPayload(): RecompBackupPayload {
        val workoutMap = DayKey.entries.associate { day ->
            day.name to PreloadedProgramData.buildInitialDayWorkoutState(day)
        }
        val dietMap = DayKey.entries.associate { day ->
            day.name to DayDietState(
                day = day,
                completedMealIds = emptySet(),
                customMeals = emptyList(),
                cookingOilTsp = 1,
                waterMl = 1500
            )
        }
        val stepsMap = DayKey.entries.associate { day ->
            day.name to if (day == PreloadedProgramData.detectCurrentDayKey()) 6500 else 8500
        }
        return RecompBackupPayload(
            version = 1,
            exportedAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date()),
            athleteName = "My Fitness",
            workoutStates = workoutMap,
            dietStates = dietMap,
            dailyStepsByDay = stepsMap,
            bodyMetrics = PreloadedProgramData.defaultBodyMetrics(),
            overloadHistory = PreloadedProgramData.defaultOverloadHistory(),
            executionRulesChecked = setOf("rule_warmup", "rule_incline_handsfree", "rule_oil")
        )
    }

    fun serializeToJson(payload: RecompBackupPayload, indentSpaces: Int = 0): String {
        runCatching {
            val adapter = if (indentSpaces > 0) payloadAdapter.indent(" ".repeat(indentSpaces)) else payloadAdapter
            return adapter.toJson(payload)
        }
        val root = JSONObject()
        root.put("version", payload.version)
        root.put("exportedAt", payload.exportedAt)
        root.put("athleteName", payload.athleteName)
        root.put("customGeminiApiKey", payload.customGeminiApiKey)

        val profileObj = JSONObject().apply {
            put("heightCm", payload.bodyProfile.heightCm)
            put("heightFeet", payload.bodyProfile.heightFeet)
            put("heightInches", payload.bodyProfile.heightInches)
            put("useCmForHeight", payload.bodyProfile.useCmForHeight)
            put("currentWeightKg", payload.bodyProfile.currentWeightKg)
            put("targetBodyFatLabel", payload.bodyProfile.targetBodyFatLabel)
        }
        root.put("bodyProfile", profileObj)

        // Workout States
        val workoutsObj = JSONObject()
        payload.workoutStates.forEach { (dayName, state) ->
            val dayObj = JSONObject()
            dayObj.put("warmUpCompleted", state.warmUpCompleted)
            dayObj.put("cardioCompleted", state.cardioCompleted)
            dayObj.put("saturdayReducedIncline", state.saturdayReducedIncline)

            val setsObj = JSONObject()
            state.exerciseSets.forEach { (exId, setList) ->
                val arr = JSONArray()
                setList.forEach { s ->
                    val sObj = JSONObject()
                    sObj.put("setIndex", s.setIndex)
                    sObj.put("weightKg", s.weightKg)
                    sObj.put("reps", s.reps)
                    sObj.put("completed", s.completed)
                    sObj.put("prevWeightKg", s.prevWeightKg)
                    sObj.put("prevReps", s.prevReps)
                    arr.put(sObj)
                }
                setsObj.put(exId, arr)
            }
            dayObj.put("exerciseSets", setsObj)

            val sunObj = JSONObject()
            state.sundayChecklist.forEach { (k, v) -> sunObj.put(k, v) }
            dayObj.put("sundayChecklist", sunObj)

            workoutsObj.put(dayName, dayObj)
        }
        root.put("workoutStates", workoutsObj)

        // Diet States
        val dietsObj = JSONObject()
        payload.dietStates.forEach { (dayName, dState) ->
            val dObj = JSONObject()
            val completedArr = JSONArray()
            dState.completedMealIds.forEach { completedArr.put(it) }
            dObj.put("completedMealIds", completedArr)

            val customArr = JSONArray()
            dState.customMeals.forEach { cm ->
                val cObj = JSONObject()
                cObj.put("id", cm.id)
                cObj.put("day", cm.day.name)
                cObj.put("title", cm.title)
                cObj.put("calories", cm.calories)
                cObj.put("proteinGrams", cm.proteinGrams)
                cObj.put("completed", cm.completed)
                if (cm.replacesMealId != null) {
                    cObj.put("replacesMealId", cm.replacesMealId)
                }
                customArr.put(cObj)
            }
            dObj.put("customMeals", customArr)
            dObj.put("cookingOilTsp", dState.cookingOilTsp)
            dObj.put("waterMl", dState.waterMl)
            dietsObj.put(dayName, dObj)
        }
        root.put("dietStates", dietsObj)

        // Steps
        val stepsObj = JSONObject()
        payload.dailyStepsByDay.forEach { (k, v) -> stepsObj.put(k, v) }
        root.put("dailyStepsByDay", stepsObj)

        // Body Metrics
        val metricsArr = JSONArray()
        payload.bodyMetrics.forEach { bm ->
            val mObj = JSONObject()
            mObj.put("id", bm.id)
            mObj.put("dateLabel", bm.dateLabel)
            mObj.put("timestampMillis", bm.timestampMillis)
            mObj.put("weightKg", bm.weightKg)
            mObj.put("waistCm", bm.waistCm)
            mObj.put("notes", bm.notes)
            metricsArr.put(mObj)
        }
        root.put("bodyMetrics", metricsArr)

        // Overload History
        val overloadArr = JSONArray()
        payload.overloadHistory.forEach { ov ->
            val oObj = JSONObject()
            oObj.put("id", ov.id)
            oObj.put("dateLabel", ov.dateLabel)
            oObj.put("exerciseName", ov.exerciseName)
            oObj.put("dayName", ov.dayName)
            oObj.put("achievedWeightKg", ov.achievedWeightKg)
            oObj.put("achievedReps", ov.achievedReps)
            oObj.put("recommendation", ov.recommendation)
            overloadArr.put(oObj)
        }
        root.put("overloadHistory", overloadArr)

        // Execution rules checked
        val rulesArr = JSONArray()
        payload.executionRulesChecked.forEach { rulesArr.put(it) }
        root.put("executionRulesChecked", rulesArr)

        return if (indentSpaces > 0) root.toString(indentSpaces) else root.toString()
    }

    fun parseBackupJson(rawJson: String): Result<RecompBackupPayload> {
        return runCatching {
            val trimmed = rawJson.trim()
            val moshiParsed = runCatching { payloadAdapter.fromJson(trimmed) }.getOrNull()
            if (moshiParsed != null) {
                return@runCatching moshiParsed
            }
            val root = JSONObject(trimmed)
            val defaults = buildDefaultPayload()

            val version = root.optInt("version", 1)
            val exportedAt = root.optString("exportedAt", defaults.exportedAt)
            val athleteName = root.optString("athleteName", "My Fitness")

            // Parse Workouts
            val workoutsObj = root.optJSONObject("workoutStates")
            val workoutMap = DayKey.entries.associate { day ->
                val defaultDayState = defaults.workoutStates[day.name]
                    ?: PreloadedProgramData.buildInitialDayWorkoutState(day)
                val dayObj = workoutsObj?.optJSONObject(day.name)
                if (dayObj == null) {
                    day.name to defaultDayState
                } else {
                    val setsObj = dayObj.optJSONObject("exerciseSets")
                    val templates = PreloadedProgramData.exercisesByDay[day].orEmpty()
                    val parsedSets = templates.associate { ex ->
                        val arr = setsObj?.optJSONArray(ex.id)
                        if (arr == null || arr.length() == 0) {
                            ex.id to defaultDayState.exerciseSets[ex.id].orEmpty()
                        } else {
                            val list = mutableListOf<SetLogEntry>()
                            for (i in 0 until arr.length()) {
                                val sObj = arr.getJSONObject(i)
                                list.add(
                                    SetLogEntry(
                                        setIndex = sObj.optInt("setIndex", i + 1),
                                        weightKg = sObj.optString("weightKg", "0"),
                                        reps = sObj.optString("reps", "10"),
                                        completed = sObj.optBoolean("completed", false),
                                        prevWeightKg = sObj.optString("prevWeightKg", "0"),
                                        prevReps = sObj.optString("prevReps", "10")
                                    )
                                )
                            }
                            ex.id to list
                        }
                    }

                    val sunObj = dayObj.optJSONObject("sundayChecklist")
                    val sunMap = if (day == DayKey.SUNDAY) {
                        PreloadedProgramData.sundayRecoveryItems.associate { (id, _) ->
                            id to (sunObj?.optBoolean(id, false) ?: false)
                        }
                    } else emptyMap()

                    day.name to DayWorkoutState(
                        day = day,
                        warmUpCompleted = dayObj.optBoolean("warmUpCompleted", false),
                        exerciseSets = parsedSets,
                        cardioCompleted = dayObj.optBoolean("cardioCompleted", false),
                        saturdayReducedIncline = dayObj.optBoolean("saturdayReducedIncline", false),
                        sundayChecklist = sunMap
                    )
                }
            }

            // Parse Diets
            val dietsObj = root.optJSONObject("dietStates")
            val dietMap = DayKey.entries.associate { day ->
                val dObj = dietsObj?.optJSONObject(day.name)
                if (dObj == null) {
                    day.name to (defaults.dietStates[day.name] ?: DayDietState(day = day))
                } else {
                    val completedSet = mutableSetOf<String>()
                    val cArr = dObj.optJSONArray("completedMealIds")
                    if (cArr != null) {
                        for (i in 0 until cArr.length()) {
                            completedSet.add(cArr.getString(i))
                        }
                    }

                    val customList = mutableListOf<CustomMealItem>()
                    val cmArr = dObj.optJSONArray("customMeals")
                    if (cmArr != null) {
                        for (i in 0 until cmArr.length()) {
                            val cmObj = cmArr.getJSONObject(i)
                            customList.add(
                                CustomMealItem(
                                    id = cmObj.optString("id", "cm_$i"),
                                    day = day,
                                    title = cmObj.optString("title", "Custom Meal"),
                                    calories = cmObj.optInt("calories", 250),
                                    proteinGrams = cmObj.optInt("proteinGrams", 20),
                                    completed = cmObj.optBoolean("completed", true),
                                    replacesMealId = if (cmObj.has("replacesMealId")) cmObj.optString("replacesMealId") else null
                                )
                            )
                        }
                    }

                    day.name to DayDietState(
                        day = day,
                        completedMealIds = completedSet,
                        customMeals = customList,
                        cookingOilTsp = dObj.optInt("cookingOilTsp", 1),
                        waterMl = dObj.optInt("waterMl", 1500)
                    )
                }
            }

            // Parse Steps
            val stepsObj = root.optJSONObject("dailyStepsByDay")
            val stepsMap = DayKey.entries.associate { day ->
                day.name to (stepsObj?.optInt(day.name, 8000) ?: 8000)
            }

            // Parse Body Metrics
            val metricsArr = root.optJSONArray("bodyMetrics")
            val metricsList = if (metricsArr == null) {
                defaults.bodyMetrics
            } else {
                buildList {
                    for (i in 0 until metricsArr.length()) {
                        val mObj = metricsArr.getJSONObject(i)
                        add(
                            BodyMetricEntry(
                                id = mObj.optString("id", "bm_$i"),
                                dateLabel = mObj.optString("dateLabel", "Entry ${i + 1}"),
                                timestampMillis = mObj.optLong("timestampMillis", System.currentTimeMillis()),
                                weightKg = mObj.optDouble("weightKg", 60.0),
                                waistCm = mObj.optDouble("waistCm", 78.0),
                                notes = mObj.optString("notes", "")
                            )
                        )
                    }
                }
            }

            // Parse Overload History
            val ovArr = root.optJSONArray("overloadHistory")
            val ovList = if (ovArr == null) {
                defaults.overloadHistory
            } else {
                buildList {
                    for (i in 0 until ovArr.length()) {
                        val oObj = ovArr.getJSONObject(i)
                        add(
                            OverloadMilestone(
                                id = oObj.optString("id", "ov_$i"),
                                dateLabel = oObj.optString("dateLabel", "Session"),
                                exerciseName = oObj.optString("exerciseName", "Exercise"),
                                dayName = oObj.optString("dayName", "Monday"),
                                achievedWeightKg = oObj.optString("achievedWeightKg", "0 kg"),
                                achievedReps = oObj.optString("achievedReps", "12"),
                                recommendation = oObj.optString("recommendation", "+1–2 kg next week")
                            )
                        )
                    }
                }
            }

            // Parse Execution Rules
            val rulesArr = root.optJSONArray("executionRulesChecked")
            val rulesSet = if (rulesArr == null) {
                defaults.executionRulesChecked
            } else {
                buildSet {
                    for (i in 0 until rulesArr.length()) {
                        add(rulesArr.getString(i))
                    }
                }
            }

            val customGeminiApiKey = root.optString("customGeminiApiKey", "")
            val bpObj = root.optJSONObject("bodyProfile")
            val latestMetricWeight = metricsList.lastOrNull()?.weightKg ?: 60.0
            val parsedBodyProfile = if (bpObj == null) {
                BodyProfile(currentWeightKg = latestMetricWeight)
            } else {
                BodyProfile(
                    heightCm = bpObj.optDouble("heightCm", 165.0),
                    heightFeet = bpObj.optInt("heightFeet", 5),
                    heightInches = bpObj.optInt("heightInches", 5),
                    useCmForHeight = bpObj.optBoolean("useCmForHeight", false),
                    currentWeightKg = bpObj.optDouble("currentWeightKg", latestMetricWeight),
                    targetBodyFatLabel = bpObj.optString("targetBodyFatLabel", "10–12% (V-Taper Shred)")
                )
            }

            RecompBackupPayload(
                version = version,
                exportedAt = exportedAt,
                athleteName = athleteName,
                bodyProfile = parsedBodyProfile,
                customGeminiApiKey = customGeminiApiKey,
                workoutStates = workoutMap,
                dietStates = dietMap,
                dailyStepsByDay = stepsMap,
                bodyMetrics = metricsList,
                overloadHistory = ovList,
                executionRulesChecked = rulesSet
            )
        }
    }
}
