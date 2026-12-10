package com.example

import com.example.data.CalculatedMacroTargets
import com.example.data.DayKey
import com.example.data.DietCategory
import com.example.data.PreloadedProgramData
import com.example.data.RecompKvDao
import com.example.data.RecompKvEntity
import com.example.data.RecompRepository
import com.example.data.SetLogEntry
import com.example.ui.AiCoachClient
import com.example.ui.AiCoachUiState
import com.example.ui.MainTab
import com.example.ui.RecompViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExampleRobolectricTest {

    private class InMemoryRecompKvDao : RecompKvDao {
        private val map = mutableMapOf<String, RecompKvEntity>()
        private val flow = MutableStateFlow<List<RecompKvEntity>>(emptyList())

        override fun observeAll(): Flow<List<RecompKvEntity>> = flow

        override suspend fun getByKey(key: String): RecompKvEntity? = synchronized(map) {
            map[key]
        }

        override suspend fun upsert(entity: RecompKvEntity) {
            synchronized(map) {
                map[entity.key] = entity
                flow.value = map.values.toList()
            }
        }

        override suspend fun clearAll() {
            synchronized(map) {
                map.clear()
                flow.value = emptyList()
            }
        }
    }

    private class FakeAiCoachClient : AiCoachClient {
        var lastPrompt: String = ""

        override suspend fun streamResponse(
            prompt: String,
            onPartialText: (String) -> Unit
        ): String {
            lastPrompt = prompt
            val part1 = "• Estimated macros & coaching guidance "
            onPartialText(part1)
            val full = part1 + "for your current body profile."
            onPartialText(full)
            return full
        }
    }

    private lateinit var dao: RecompKvDao
    private lateinit var repository: RecompRepository
    private lateinit var fakeAiClient: FakeAiCoachClient
    private lateinit var viewModel: RecompViewModel

    @Before
    fun setUp() {
        dao = InMemoryRecompKvDao()
        repository = RecompRepository(dao)
        fakeAiClient = FakeAiCoachClient()
        viewModel = RecompViewModel(repository, appContext = null, aiCoachClient = fakeAiClient)
        // Wait up to 1.5s for initial payload load on Dispatchers.Default
        val deadline = System.currentTimeMillis() + 1500L
        while (viewModel.uiState.value.payload == null && System.currentTimeMillis() < deadline) {
            Thread.sleep(15L)
        }
        assertNotNull("Initial payload should load", viewModel.uiState.value.payload)
    }

    @Test
    fun `verify preloaded program and diet auto-switching`() {
        // Verify Monday Pure Veg & Tuesday Non-Veg diet auto-switching
        assertEquals(DietCategory.PURE_VEG, DayKey.MONDAY.dietCategory)
        assertEquals(DietCategory.NON_VEG, DayKey.TUESDAY.dietCategory)
        assertEquals(DietCategory.PURE_VEG, DayKey.SATURDAY.dietCategory)
        assertEquals(DietCategory.SUNDAY_REST, DayKey.SUNDAY.dietCategory)

        // Verify updated workout split titles and exercises across Monday-Saturday
        assertEquals("Lats & Biceps", DayKey.MONDAY.splitTitle)
        assertEquals("Chest, Triceps & Abs", DayKey.TUESDAY.splitTitle)
        assertEquals("Shoulders & Minimal Legs", DayKey.WEDNESDAY.splitTitle)
        assertEquals("Lats, Biceps & Abs", DayKey.THURSDAY.splitTitle)
        assertEquals("Chest, Triceps & Abs", DayKey.FRIDAY.splitTitle)
        assertEquals("Full Legs & Shoulder Pump", DayKey.SATURDAY.splitTitle)

        assertEquals(
            listOf(
                "Wide-Grip Lat Pulldowns",
                "Seated Cable Rows",
                "Straight-Arm Cable Pulldowns",
                "Face Pulls",
                "EZ-Bar or Barbell Bicep Curls",
                "Hammer Curls"
            ),
            PreloadedProgramData.exercisesByDay[DayKey.MONDAY]!!.map { it.name }
        )
        assertEquals(
            listOf(
                "Incline Dumbbell Press",
                "Flat Barbell or Machine Chest Press",
                "High-to-Low Cable Chest Flyes",
                "Tricep Rope Pushdowns",
                "Overhead Dumbbell Tricep Extension",
                "Hanging Leg Raises (or Lying Leg Raises)"
            ),
            PreloadedProgramData.exercisesByDay[DayKey.TUESDAY]!!.map { it.name }
        )
        assertEquals(
            listOf(
                "Seated Dumbbell Shoulder Press",
                "Dumbbell Lateral Raises",
                "Cable or Plate Front Raises",
                "Reverse Pec-Deck Flyes",
                "Leg Press",
                "Seated or Lying Leg Curls",
                "Standing Calf Raises"
            ),
            PreloadedProgramData.exercisesByDay[DayKey.WEDNESDAY]!!.map { it.name }
        )
        assertEquals(
            listOf(
                "Pull-Ups (or Assisted Pull-Ups)",
                "Single-Arm Dumbbell Rows",
                "Close-Grip Lat Pulldowns",
                "Incline Dumbbell Bicep Curls",
                "Cable Curls (or Concentration Curls)",
                "Planks"
            ),
            PreloadedProgramData.exercisesByDay[DayKey.THURSDAY]!!.map { it.name }
        )
        assertEquals(
            listOf(
                "Incline Barbell or Smith Machine Press",
                "Pec-Deck Machine Flyes",
                "Incline Dumbbell Flyes (or Push-Ups)",
                "Bench Dips (or Assisted Machine Dips)",
                "Single-Arm Cable Tricep Kickbacks",
                "Cable Crunches"
            ),
            PreloadedProgramData.exercisesByDay[DayKey.FRIDAY]!!.map { it.name }
        )
        assertEquals(
            listOf(
                "Barbell Squats (or Goblet Squats)",
                "Romanian Deadlifts",
                "Walking Lunges",
                "Leg Extensions",
                "Seated or Lying Leg Curls",
                "Seated Calf Raises",
                "Cable Lateral Raises",
                "Dumbbell Shrugs"
            ),
            PreloadedProgramData.exercisesByDay[DayKey.SATURDAY]!!.map { it.name }
        )

        // Verify progressive overload top-rep badge detection
        val monLatPulldown = PreloadedProgramData.exercisesByDay[DayKey.MONDAY]!!.first()
        val topRepSets = (1..3).map { idx ->
            SetLogEntry(
                setIndex = idx,
                weightKg = "40",
                reps = "12",
                completed = true,
                prevWeightKg = "40",
                prevReps = "11"
            )
        }
        assertTrue(RecompViewModel.hasHitTopReps(monLatPulldown, topRepSets))
    }

    @Test
    fun `test top sticky rest timer buttons 90s 60s and reset`() {
        // 90s button starts immediately
        viewModel.startRestTimer(90, "90s Rest")
        var timer = viewModel.uiState.value.restTimer
        assertTrue(timer.isRunning)
        assertEquals(90, timer.totalSeconds)
        assertEquals(90, timer.remainingSeconds)

        // 60s button switches and starts immediately
        viewModel.startRestTimer(60, "60s Rest")
        timer = viewModel.uiState.value.restTimer
        assertTrue(timer.isRunning)
        assertEquals(60, timer.totalSeconds)
        assertEquals(60, timer.remainingSeconds)

        // Reset button stops and resets to 00:00
        viewModel.stopAndResetRestTimer()
        timer = viewModel.uiState.value.restTimer
        assertFalse(timer.isRunning)
        assertEquals(0, timer.remainingSeconds)
    }

    @Test
    fun `test workout tab buttons warm-up sets cardio and benchmark save`() {
        viewModel.selectTab(MainTab.WORKOUT)
        viewModel.selectDay(DayKey.TUESDAY)

        // Toggle warm-up
        viewModel.toggleWarmUpCompleted()
        var tueState = viewModel.uiState.value.payload!!.workoutStates[DayKey.TUESDAY.name]!!
        assertTrue(tueState.warmUpCompleted)

        // Update set weight & reps and mark Done
        val firstEx = PreloadedProgramData.exercisesByDay[DayKey.TUESDAY]!!.first()
        viewModel.updateSetWeightOrReps(firstEx.id, 1, "20", "10")
        viewModel.toggleSetCompleted(firstEx, 1)

        tueState = viewModel.uiState.value.payload!!.workoutStates[DayKey.TUESDAY.name]!!
        val set1 = tueState.exerciseSets[firstEx.id]!!.first { it.setIndex == 1 }
        assertEquals("20", set1.weightKg)
        assertEquals("10", set1.reps)
        assertTrue(set1.completed)
        // Checking a set automatically starts the rest timer for that exercise
        assertTrue(viewModel.uiState.value.restTimer.isRunning)
        assertEquals(firstEx.restSeconds, viewModel.uiState.value.restTimer.totalSeconds)

        // Cardio timer Start/Pause & Reset & Mark Done
        viewModel.startOrPauseCardioTimer()
        assertTrue(viewModel.uiState.value.cardioTimer.isRunning)
        viewModel.startOrPauseCardioTimer()
        assertFalse(viewModel.uiState.value.cardioTimer.isRunning)
        viewModel.resetCardioTimer()
        assertEquals(600, viewModel.uiState.value.cardioTimer.remainingSeconds)
        viewModel.toggleCardioCompleted()
        tueState = viewModel.uiState.value.payload!!.workoutStates[DayKey.TUESDAY.name]!!
        assertTrue(tueState.cardioCompleted)

        // Commit session as previous benchmark
        viewModel.commitSessionToHistoryForNextWeek()
        tueState = viewModel.uiState.value.payload!!.workoutStates[DayKey.TUESDAY.name]!!
        val updatedSet1 = tueState.exerciseSets[firstEx.id]!!.first { it.setIndex == 1 }
        assertEquals("20", updatedSet1.prevWeightKg)
        assertEquals("10", updatedSet1.prevReps)
        assertTrue(viewModel.uiState.value.payload!!.overloadHistory.isNotEmpty())

        // Reset day checkmarks
        viewModel.resetDayCheckmarks()
        tueState = viewModel.uiState.value.payload!!.workoutStates[DayKey.TUESDAY.name]!!
        assertFalse(tueState.warmUpCompleted)
        assertFalse(tueState.cardioCompleted)
    }

    @Test
    fun `test diet tab preset meals custom swap restore water and oil buttons`() {
        viewModel.selectTab(MainTab.DIET)
        viewModel.selectDay(DayKey.MONDAY)

        val monBreakfast = PreloadedProgramData.presetMealsByCategory[DietCategory.PURE_VEG]!!.first()
        viewModel.togglePresetMealCompleted(monBreakfast.id)
        var monDiet = viewModel.uiState.value.payload!!.dietStates[DayKey.MONDAY.name]!!
        assertTrue(monDiet.completedMealIds.contains(monBreakfast.id))

        // Quick-add custom meal that swaps out Breakfast
        viewModel.addCustomMeal("Paneer Bhurji Swap", 350, 24, replaceBreakfast = true)
        monDiet = viewModel.uiState.value.payload!!.dietStates[DayKey.MONDAY.name]!!
        assertEquals(1, monDiet.customMeals.size)
        assertEquals(monBreakfast.id, monDiet.customMeals.first().replacesMealId)

        // Restore original swapped breakfast with one tap
        viewModel.restoreSwappedPresetMeal(monBreakfast.id)
        monDiet = viewModel.uiState.value.payload!!.dietStates[DayKey.MONDAY.name]!!
        assertTrue(monDiet.customMeals.isEmpty())
        assertTrue(monDiet.completedMealIds.contains(monBreakfast.id))

        // Water +250ml / -250ml & Cooking Oil tsp buttons
        val initialWater = monDiet.waterMl
        viewModel.adjustWaterMl(250)
        monDiet = viewModel.uiState.value.payload!!.dietStates[DayKey.MONDAY.name]!!
        assertEquals(initialWater + 250, monDiet.waterMl)

        viewModel.setCookingOilTsp(2)
        monDiet = viewModel.uiState.value.payload!!.dietStates[DayKey.MONDAY.name]!!
        assertEquals(2, monDiet.cookingOilTsp)
    }

    @Test
    fun `test stats tab steps body metric check-in and json export import`() {
        viewModel.selectTab(MainTab.STATS)
        viewModel.selectDay(DayKey.WEDNESDAY)

        viewModel.updateDailySteps(8000)
        viewModel.adjustDailySteps(1000)
        assertEquals(9000, viewModel.uiState.value.payload!!.dailyStepsByDay[DayKey.WEDNESDAY.name])

        // Log new body metric entry & delete
        val beforeCount = viewModel.uiState.value.payload!!.bodyMetrics.size
        viewModel.addBodyMetricEntry("Week 5 Check-In", 58.6, 72.5, "Abs visible")
        val afterAdd = viewModel.uiState.value.payload!!.bodyMetrics
        assertEquals(beforeCount + 1, afterAdd.size)
        val addedEntry = afterAdd.last()
        assertEquals(58.6, addedEntry.weightKg, 0.01)

        // Export JSON and re-import JSON backup
        val exportedJson = viewModel.getExportJsonString()
        assertNotNull(exportedJson)
        assertTrue(exportedJson.contains("Week 5 Check-In"))

        viewModel.deleteBodyMetricEntry(addedEntry.id)
        assertEquals(beforeCount, viewModel.uiState.value.payload!!.bodyMetrics.size)

        // Restore via JSON import
        var importCompleted = false
        viewModel.importBackupJson(exportedJson) { ok, _ ->
            importCompleted = ok
        }
        val deadline = System.currentTimeMillis() + 1500L
        while (!importCompleted && System.currentTimeMillis() < deadline) {
            Thread.sleep(15L)
        }
        assertTrue(importCompleted)
        assertEquals(beforeCount + 1, viewModel.uiState.value.payload!!.bodyMetrics.size)
    }

    @Test
    fun `test editable body profile updates macros and logs weight history`() {
        val beforeHistorySize = viewModel.uiState.value.payload!!.bodyMetrics.size

        // Default at 60.0 kg -> 120g protein, ~1,560-1,620 kcal training, ~1,450 kcal Sunday
        val defaultTargets = CalculatedMacroTargets.fromWeightAndCategory(60.0, DietCategory.NON_VEG)
        assertEquals(120, defaultTargets.targetProteinGrams)
        assertEquals(1590, defaultTargets.targetKcalMid)
        assertEquals(1450, defaultTargets.restDayKcalMid)

        // Update height to 168 cm and weight to 62.5 kg
        viewModel.saveBodyProfileAndRecalculate(
            heightCm = 168.0,
            heightFeet = 5,
            heightInches = 6,
            useCmForHeight = true,
            newWeightKg = 62.5
        )

        val updatedPayload = viewModel.uiState.value.payload!!
        assertEquals(62.5, updatedPayload.bodyProfile.currentWeightKg, 0.01)
        assertEquals(168.0, updatedPayload.bodyProfile.heightCm, 0.01)
        assertTrue(updatedPayload.bodyProfile.useCmForHeight)

        // Recalculated macro targets at 62.5 kg -> 125g protein
        val newTrainingTargets = CalculatedMacroTargets.fromWeightAndCategory(
            updatedPayload.bodyProfile.currentWeightKg,
            DietCategory.PURE_VEG
        )
        assertEquals(125, newTrainingTargets.targetProteinGrams)
        assertEquals(1625, newTrainingTargets.targetKcalMin)
        assertEquals(1688, newTrainingTargets.targetKcalMax)

        // Weight history chart has a new entry logged automatically
        assertEquals(beforeHistorySize + 1, updatedPayload.bodyMetrics.size)
        assertEquals(62.5, updatedPayload.bodyMetrics.last().weightKg, 0.01)
    }

    @Test
    fun `test AI Fitness Coach meal swap exercise helper and weekly review flows`() {
        // 1. Smart Meal Swap in Diet tab
        viewModel.selectDay(DayKey.MONDAY)
        viewModel.askAiSmartMealSwap(
            eatenDescription = "I ate oats and veggies khichdi and 2 eggs for breakfast",
            alreadyConsumedKcal = 0,
            alreadyConsumedProtein = 0
        )

        val deadline1 = System.currentTimeMillis() + 1500L
        while (viewModel.uiState.value.dietAiState !is AiCoachUiState.Success &&
            System.currentTimeMillis() < deadline1
        ) {
            Thread.sleep(15L)
        }
        val dietState = viewModel.uiState.value.dietAiState
        assertTrue("Expected Success state for diet AI swap", dietState is AiCoachUiState.Success)
        assertTrue(fakeAiClient.lastPrompt.contains("oats and veggies khichdi"))

        // 2. Exercise Form & Substitute Helper in Workout tab
        val monLatPulldown = PreloadedProgramData.exercisesByDay[DayKey.MONDAY]!!.first()
        viewModel.askAiExerciseHelper(monLatPulldown)

        val deadline2 = System.currentTimeMillis() + 1500L
        while (viewModel.uiState.value.exerciseAiStates[monLatPulldown.id] !is AiCoachUiState.Success &&
            System.currentTimeMillis() < deadline2
        ) {
            Thread.sleep(15L)
        }
        val exAiState = viewModel.uiState.value.exerciseAiStates[monLatPulldown.id]
        assertTrue("Expected Success state for exercise AI helper", exAiState is AiCoachUiState.Success)
        assertTrue(fakeAiClient.lastPrompt.contains(monLatPulldown.name))

        // Dismiss inline helper
        viewModel.dismissExerciseAiHelper(monLatPulldown.id)
        assertFalse(viewModel.uiState.value.exerciseAiStates.containsKey(monLatPulldown.id))

        // 3. Weekly Progress Check-In in Stats tab
        viewModel.askAiWeeklyReview()
        val deadline3 = System.currentTimeMillis() + 1500L
        while (viewModel.uiState.value.weeklyReviewAiState !is AiCoachUiState.Success &&
            System.currentTimeMillis() < deadline3
        ) {
            Thread.sleep(15L)
        }
        val weeklyState = viewModel.uiState.value.weeklyReviewAiState
        assertTrue("Expected Success state for weekly AI review", weeklyState is AiCoachUiState.Success)

        // 4. Direct Gemini API Key storage on phone
        viewModel.saveCustomGeminiApiKey("AIzaSyTestPersonalKey123456789")
        assertEquals("AIzaSyTestPersonalKey123456789", viewModel.uiState.value.payload!!.customGeminiApiKey)
        val directClient = com.example.ui.FirebaseAiCoachClient(
            customApiKeyProvider = { viewModel.uiState.value.payload?.customGeminiApiKey.orEmpty() }
        )
        assertEquals("AIzaSyTestPersonalKey123456789", directClient.resolveDirectApiKey())
    }

    @Test
    fun `test one-tap progressive overload auto-fill AI macro extraction and V-taper WHtR analytics`() {
        // 1. One-tap +1 kg / +2 kg Progressive Overload Auto-Fill
        viewModel.selectDay(DayKey.MONDAY)
        val monLatPulldown = PreloadedProgramData.exercisesByDay[DayKey.MONDAY]!!.first()
        viewModel.updateSetWeightOrReps(monLatPulldown.id, 1, "40", "12")
        viewModel.updateSetWeightOrReps(monLatPulldown.id, 2, "40", "12")
        viewModel.updateSetWeightOrReps(monLatPulldown.id, 3, "40", "12")

        viewModel.applyProgressiveOverloadIncrement(monLatPulldown, 2.0, DayKey.MONDAY)
        val updatedSets = viewModel.uiState.value.payload!!
            .workoutStates[DayKey.MONDAY.name]!!
            .exerciseSets[monLatPulldown.id]!!
        assertEquals("42", updatedSets.first().weightKg)
        assertEquals("42", updatedSets.first().prevWeightKg)
        assertTrue(
            viewModel.uiState.value.payload!!.overloadHistory.first().recommendation.contains("42 kg")
        )

        // 2. AI Meal Swap Macro Extraction for One-Tap Apply to Today's Log
        val sampleAiResponse = """
            • Estimated Macros: 430 kcal | 28g Protein (oats khichdi + 2 eggs).
            • Remaining Daily Budget: 1,160 kcal | 92g Protein.
        """.trimIndent()
        val (extractedKcal, extractedProt) = com.example.ui.AiCoachPromptBuilder.extractEstimatedMacros(sampleAiResponse)
        assertEquals(430, extractedKcal)
        assertEquals(28, extractedProt)

        // 3. V-Taper Waist-to-Height Ratio (WHtR) & Consistency Streak
        val whtr = com.example.data.VTaperAnalytics.calculateWhtr(waistCm = 72.6, heightCm = 165.0)
        assertEquals(0.440, whtr, 0.001)
        assertEquals(72.6, com.example.data.VTaperAnalytics.targetShredWaistCm(165.0), 0.1)
        val streakDays = com.example.data.VTaperAnalytics.calculateWeeklyConsistencyDays(
            viewModel.uiState.value.payload!!
        )
        assertTrue(streakDays >= 1)
    }
}

