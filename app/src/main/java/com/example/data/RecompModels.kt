package com.example.data

enum class DayKey(
    val shortLabel: String,
    val fullName: String,
    val splitTitle: String,
    val focusSubtitle: String,
    val dietCategory: DietCategory,
    val hasAbsStep: Boolean,
    val hasCardioStep: Boolean,
    val isRestDay: Boolean = false
) {
    MONDAY(
        shortLabel = "MON",
        fullName = "Monday",
        splitTitle = "Lats & Biceps",
        focusSubtitle = "V-Taper Width",
        dietCategory = DietCategory.PURE_VEG,
        hasAbsStep = false,
        hasCardioStep = false
    ),
    TUESDAY(
        shortLabel = "TUE",
        fullName = "Tuesday",
        splitTitle = "Chest, Triceps & Abs",
        focusSubtitle = "Upper Shelf, Triceps & Core",
        dietCategory = DietCategory.NON_VEG,
        hasAbsStep = true,
        hasCardioStep = true
    ),
    WEDNESDAY(
        shortLabel = "WED",
        fullName = "Wednesday",
        splitTitle = "Shoulders & Minimal Legs",
        focusSubtitle = "3D Delts & Lower Maintenance",
        dietCategory = DietCategory.NON_VEG,
        hasAbsStep = false,
        hasCardioStep = false
    ),
    THURSDAY(
        shortLabel = "THU",
        fullName = "Thursday",
        splitTitle = "Lats, Biceps & Abs",
        focusSubtitle = "Back Detail, Arm Peak & Core",
        dietCategory = DietCategory.NON_VEG,
        hasAbsStep = true,
        hasCardioStep = true
    ),
    FRIDAY(
        shortLabel = "FRI",
        fullName = "Friday",
        splitTitle = "Chest, Triceps & Abs",
        focusSubtitle = "Definition, Cable Tension & Core",
        dietCategory = DietCategory.NON_VEG,
        hasAbsStep = true,
        hasCardioStep = false
    ),
    SATURDAY(
        shortLabel = "SAT",
        fullName = "Saturday",
        splitTitle = "Full Legs & Shoulder Pump",
        focusSubtitle = "Quad/Hamstring Drive & Lateral Width",
        dietCategory = DietCategory.PURE_VEG,
        hasAbsStep = false,
        hasCardioStep = true
    ),
    SUNDAY(
        shortLabel = "SUN",
        fullName = "Sunday",
        splitTitle = "Active Recovery",
        focusSubtitle = "CNS Reset, Steps & Hydration",
        dietCategory = DietCategory.SUNDAY_REST,
        hasAbsStep = false,
        hasCardioStep = false,
        isRestDay = true
    )
}

enum class DietCategory(
    val title: String,
    val badgeText: String,
    val targetKcalLabel: String,
    val targetProteinLabel: String,
    val targetKcalMin: Int,
    val targetKcalMax: Int,
    val targetProteinMin: Int,
    val targetProteinMax: Int
) {
    NON_VEG(
        title = "Non-Veg Recomp Plan",
        badgeText = "Tue • Wed • Thu • Fri",
        targetKcalLabel = "~1,580 kcal",
        targetProteinLabel = "~122g Protein",
        targetKcalMin = 1550,
        targetKcalMax = 1650,
        targetProteinMin = 115,
        targetProteinMax = 125
    ),
    PURE_VEG(
        title = "Pure Veg High-Protein Plan",
        badgeText = "Mon • Sat",
        targetKcalLabel = "~1,600 kcal",
        targetProteinLabel = "~112g Protein",
        targetKcalMin = 1550,
        targetKcalMax = 1650,
        targetProteinMin = 110,
        targetProteinMax = 120
    ),
    SUNDAY_REST(
        title = "Sunday Rest Day (Non-Veg)",
        badgeText = "Sunday Active Recovery",
        targetKcalLabel = "~1,450 kcal",
        targetProteinLabel = "~118g Protein",
        targetKcalMin = 1400,
        targetKcalMax = 1550,
        targetProteinMin = 115,
        targetProteinMax = 122
    )
}

enum class ExerciseSection {
    MAIN_WEIGHTS,
    ABS_CORE
}

data class ExerciseTemplate(
    val id: String,
    val day: DayKey,
    val orderNumber: Int,
    val name: String,
    val section: ExerciseSection,
    val setsCount: Int,
    val repRangeLabel: String,
    val minTargetReps: Int,
    val maxTargetReps: Int,
    val restSeconds: Int,
    val formCue: String? = null,
    val isBodyweightOrFailure: Boolean = false,
    val isTimedHoldSeconds: Boolean = false,
    val defaultPrevWeightKg: Double,
    val defaultPrevReps: Int
)

data class SetLogEntry(
    val setIndex: Int,
    val weightKg: String,
    val reps: String,
    val completed: Boolean,
    val prevWeightKg: String,
    val prevReps: String
)

data class DayWorkoutState(
    val day: DayKey,
    val warmUpCompleted: Boolean = false,
    val exerciseSets: Map<String, List<SetLogEntry>> = emptyMap(),
    val cardioCompleted: Boolean = false,
    val saturdayReducedIncline: Boolean = false, // 10-12% incline toggle on Saturday
    val sundayChecklist: Map<String, Boolean> = emptyMap()
)

data class PresetMealTemplate(
    val id: String,
    val dietCategory: DietCategory,
    val slotTitle: String,
    val timingNote: String? = null,
    val description: String,
    val calories: Int,
    val proteinGrams: Int
)

data class CustomMealItem(
    val id: String,
    val day: DayKey,
    val title: String,
    val calories: Int,
    val proteinGrams: Int,
    val completed: Boolean = true,
    val replacesMealId: String? = null
)

data class DayDietState(
    val day: DayKey,
    val completedMealIds: Set<String> = emptySet(),
    val customMeals: List<CustomMealItem> = emptyList(),
    val cookingOilTsp: Int = 0, // 0, 1, 2 (max 2 tsp/day)
    val waterMl: Int = 0 // 0 to 3500 ml in 250ml increments
)

data class BodyMetricEntry(
    val id: String,
    val dateLabel: String, // e.g. "2026-11-12"
    val timestampMillis: Long,
    val weightKg: Double,
    val waistCm: Double,
    val notes: String = ""
) {
    val waistInches: Double
        get() = (waistCm / 2.54 * 10.0).toInt() / 10.0
}

data class BodyProfile(
    val heightCm: Double = 165.0,
    val heightFeet: Int = 5,
    val heightInches: Int = 5,
    val useCmForHeight: Boolean = false,
    val currentWeightKg: Double = 60.0,
    val targetBodyFatLabel: String = "10–12% (V-Taper Shred)"
) {
    val formattedHeightShort: String
        get() = if (useCmForHeight) "${heightCm.toInt()} cm (${heightFeet}'${heightInches}\")"
        else "${heightFeet}'${heightInches}\" (${heightCm.toInt()} cm)"
}

data class CalculatedMacroTargets(
    val targetProteinGrams: Int,
    val targetProteinMin: Int,
    val targetProteinMax: Int,
    val targetKcalMid: Int,
    val targetKcalMin: Int,
    val targetKcalMax: Int,
    val restDayKcalMid: Int
) {
    companion object {
        /**
         * Body recomposition macro formulas based on current weight (kg):
         * - Daily Protein Target: 2.0g × current weight (kg) (e.g., 60 kg -> 120g protein)
         * - Daily Calorie Target: ~26–27 kcal × current weight (kg) on training days
         *   (e.g., 60 kg -> 1,560–1,620 kcal, mid ~1,590 kcal) and proportional ~24.17 kcal/kg
         *   on Sunday rest day (e.g., 60 kg -> ~1,450 kcal).
         */
        fun fromWeightAndCategory(weightKg: Double, category: DietCategory): CalculatedMacroTargets {
            val safeWeight = weightKg.coerceIn(35.0, 180.0)
            val exactProtein = kotlin.math.round(safeWeight * 2.0).toInt()
            val protMin = (exactProtein - 5).coerceAtLeast(60)
            val protMax = exactProtein

            val trainMin = kotlin.math.round(safeWeight * 26.0).toInt()
            val trainMax = kotlin.math.round(safeWeight * 27.0).toInt()
            val trainMid = kotlin.math.round(safeWeight * 26.5).toInt()
            val restMid = kotlin.math.round(safeWeight * (1450.0 / 60.0)).toInt()

            return if (category == DietCategory.SUNDAY_REST) {
                CalculatedMacroTargets(
                    targetProteinGrams = exactProtein,
                    targetProteinMin = protMin,
                    targetProteinMax = protMax,
                    targetKcalMid = restMid,
                    targetKcalMin = (restMid - 50).coerceAtLeast(1000),
                    targetKcalMax = restMid + 50,
                    restDayKcalMid = restMid
                )
            } else {
                CalculatedMacroTargets(
                    targetProteinGrams = exactProtein,
                    targetProteinMin = protMin,
                    targetProteinMax = protMax,
                    targetKcalMid = trainMid,
                    targetKcalMin = trainMin,
                    targetKcalMax = trainMax,
                    restDayKcalMid = restMid
                )
            }
        }
    }
}

data class OverloadMilestone(
    val id: String,
    val dateLabel: String,
    val exerciseName: String,
    val dayName: String,
    val achievedWeightKg: String,
    val achievedReps: String,
    val recommendation: String
)

data class RecompBackupPayload(
    val version: Int = 1,
    val exportedAt: String,
    val athleteName: String = "My Fitness",
    val bodyProfile: BodyProfile = BodyProfile(),
    val customGeminiApiKey: String = "",
    val workoutStates: Map<String, DayWorkoutState>,
    val dietStates: Map<String, DayDietState>,
    val dailyStepsByDay: Map<String, Int>,
    val bodyMetrics: List<BodyMetricEntry>,
    val overloadHistory: List<OverloadMilestone>,
    val executionRulesChecked: Set<String>
)

object VTaperAnalytics {
    /**
     * Waist-to-Height Ratio (WHtR) = waist (cm) / height (cm).
     * At 10–12% shredded V-taper body fat, ideal WHtR is <= 0.440 (e.g., 72.6 cm at 165 cm height).
     */
    fun calculateWhtr(waistCm: Double, heightCm: Double): Double {
        val safeHeight = heightCm.coerceIn(120.0, 230.0)
        val raw = waistCm.coerceIn(50.0, 140.0) / safeHeight
        return kotlin.math.round(raw * 1000.0) / 1000.0
    }

    fun targetShredWaistCm(heightCm: Double): Double {
        val safeHeight = heightCm.coerceIn(120.0, 230.0)
        return kotlin.math.round(safeHeight * 0.44 * 10.0) / 10.0
    }

    fun whtrZoneLabel(whtr: Double): String = when {
        whtr <= 0.440 -> "Shredded 10–12% V-Taper Zone (≤ 0.440)"
        whtr <= 0.465 -> "Lean Recomp Zone (Target ≤ 0.440)"
        else -> "Fat-Loss Phase (Target ≤ 0.440)"
    }

    fun calculateWeeklyConsistencyDays(payload: RecompBackupPayload): Int {
        return DayKey.entries.count { day ->
            val wState = payload.workoutStates[day.name]
            val dState = payload.dietStates[day.name]
            val hasWorkoutActivity = wState != null && (
                wState.warmUpCompleted ||
                    wState.cardioCompleted ||
                    wState.exerciseSets.values.any { sets -> sets.any { it.completed } } ||
                    wState.sundayChecklist.values.any { it }
                )
            val hasDietActivity = dState != null && (
                dState.completedMealIds.isNotEmpty() ||
                    dState.customMeals.any { it.completed }
                )
            hasWorkoutActivity || hasDietActivity
        }.coerceAtLeast(1)
    }
}
