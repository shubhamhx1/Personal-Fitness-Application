package com.example.data

import java.util.Calendar

object PreloadedProgramData {

    fun detectCurrentDayKey(): DayKey {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> DayKey.MONDAY
            Calendar.TUESDAY -> DayKey.TUESDAY
            Calendar.WEDNESDAY -> DayKey.WEDNESDAY
            Calendar.THURSDAY -> DayKey.THURSDAY
            Calendar.FRIDAY -> DayKey.FRIDAY
            Calendar.SATURDAY -> DayKey.SATURDAY
            Calendar.SUNDAY -> DayKey.SUNDAY
            else -> DayKey.MONDAY
        }
    }

    val sundayRecoveryItems: List<Pair<String, String>> = listOf(
        "sun_steps" to "8,000–10,000 outdoor steps (Low-cortisol fat oxidation)",
        "sun_water" to "3.0–3.5L water intake (Keep muscles full & flush sodium)",
        "sun_sleep" to "7–8 hours deep quality sleep (Growth hormone & CNS reset)",
        "sun_no_weights" to "Zero weight lifting (Full joint & tendon recovery)"
    )

    val exercisesByDay: Map<DayKey, List<ExerciseTemplate>> = mapOf(
        DayKey.MONDAY to listOf(
            ExerciseTemplate(
                id = "mon_1_lat_pulldown",
                day = DayKey.MONDAY,
                orderNumber = 1,
                name = "Wide-Grip Lat Pulldowns",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Drive elbows toward pockets, pause at bottom",
                defaultPrevWeightKg = 40.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "mon_2_seated_cable_row",
                day = DayKey.MONDAY,
                orderNumber = 2,
                name = "Seated Cable Rows",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Chest up, squeeze shoulder blades",
                defaultPrevWeightKg = 42.5,
                defaultPrevReps = 11
            ),
            ExerciseTemplate(
                id = "mon_3_straight_arm_pulldown",
                day = DayKey.MONDAY,
                orderNumber = 3,
                name = "Straight-Arm Cable Pulldowns",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Pure lat isolation",
                defaultPrevWeightKg = 17.5,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "mon_4_face_pulls",
                day = DayKey.MONDAY,
                orderNumber = 4,
                name = "Face Pulls",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "15 reps",
                minTargetReps = 15,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Pull to forehead, flare elbows for rear delts",
                defaultPrevWeightKg = 15.0,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "mon_5_ez_bar_curls",
                day = DayKey.MONDAY,
                orderNumber = 5,
                name = "EZ-Bar or Barbell Bicep Curls",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Keep elbows pinned to ribs, zero torso swing",
                defaultPrevWeightKg = 20.0,
                defaultPrevReps = 11
            ),
            ExerciseTemplate(
                id = "mon_6_hammer_curls",
                day = DayKey.MONDAY,
                orderNumber = 6,
                name = "Hammer Curls",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12 reps",
                minTargetReps = 12,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Thickens outer arm & forearms",
                defaultPrevWeightKg = 10.0,
                defaultPrevReps = 12
            )
        ),

        DayKey.TUESDAY to listOf(
            ExerciseTemplate(
                id = "tue_1_incline_db_press",
                day = DayKey.TUESDAY,
                orderNumber = 1,
                name = "Incline Dumbbell Press",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "8–10 reps",
                minTargetReps = 8,
                maxTargetReps = 10,
                restSeconds = 90,
                formCue = "30° bench angle builds the upper chest shelf",
                defaultPrevWeightKg = 17.5,
                defaultPrevReps = 10
            ),
            ExerciseTemplate(
                id = "tue_2_flat_chest_press",
                day = DayKey.TUESDAY,
                orderNumber = 2,
                name = "Flat Barbell or Machine Chest Press",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "8–10 reps",
                minTargetReps = 8,
                maxTargetReps = 10,
                restSeconds = 90,
                formCue = "Retract scapula, controlled touch & drive",
                defaultPrevWeightKg = 45.0,
                defaultPrevReps = 9
            ),
            ExerciseTemplate(
                id = "tue_3_high_to_low_flyes",
                day = DayKey.TUESDAY,
                orderNumber = 3,
                name = "High-to-Low Cable Chest Flyes",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Carves the lower-outer chest line",
                defaultPrevWeightKg = 12.5,
                defaultPrevReps = 14
            ),
            ExerciseTemplate(
                id = "tue_4_tricep_rope_pushdown",
                day = DayKey.TUESDAY,
                orderNumber = 4,
                name = "Tricep Rope Pushdowns",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Spread rope apart at bottom",
                defaultPrevWeightKg = 20.0,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "tue_5_overhead_db_tricep",
                day = DayKey.TUESDAY,
                orderNumber = 5,
                name = "Overhead Dumbbell Tricep Extension",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Deep stretch on the long head",
                defaultPrevWeightKg = 15.0,
                defaultPrevReps = 11
            ),
            ExerciseTemplate(
                id = "tue_6_abs_leg_raises",
                day = DayKey.TUESDAY,
                orderNumber = 6,
                name = "Hanging Leg Raises (or Lying Leg Raises)",
                section = ExerciseSection.ABS_CORE,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Curl pelvis up at top to engage lower abs",
                isBodyweightOrFailure = true,
                defaultPrevWeightKg = 0.0,
                defaultPrevReps = 15
            )
        ),

        DayKey.WEDNESDAY to listOf(
            ExerciseTemplate(
                id = "wed_1_seated_db_shoulder_press",
                day = DayKey.WEDNESDAY,
                orderNumber = 1,
                name = "Seated Dumbbell Shoulder Press",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "8–10 reps",
                minTargetReps = 8,
                maxTargetReps = 10,
                restSeconds = 90,
                formCue = "Core braced, press overhead without arching low back",
                defaultPrevWeightKg = 15.0,
                defaultPrevReps = 10
            ),
            ExerciseTemplate(
                id = "wed_2_db_lateral_raises",
                day = DayKey.WEDNESDAY,
                orderNumber = 2,
                name = "Dumbbell Lateral Raises",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 4,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Lead with elbows, 2–3s slow negative",
                defaultPrevWeightKg = 7.5,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "wed_3_front_raises",
                day = DayKey.WEDNESDAY,
                orderNumber = 3,
                name = "Cable or Plate Front Raises",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12 reps",
                minTargetReps = 12,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Raise to eye level with controlled pause",
                defaultPrevWeightKg = 10.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "wed_4_reverse_pec_deck",
                day = DayKey.WEDNESDAY,
                orderNumber = 4,
                name = "Reverse Pec-Deck Flyes",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "15 reps",
                minTargetReps = 15,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Sweep arms out wide to isolate rear delts",
                defaultPrevWeightKg = 25.0,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "wed_5_leg_press",
                day = DayKey.WEDNESDAY,
                orderNumber = 5,
                name = "Leg Press",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12 reps",
                minTargetReps = 12,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Shoulder-width stance, full 90° knee flexion",
                defaultPrevWeightKg = 90.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "wed_6_leg_curls",
                day = DayKey.WEDNESDAY,
                orderNumber = 6,
                name = "Seated or Lying Leg Curls",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Keep hips pressed into pad, 1s peak squeeze",
                defaultPrevWeightKg = 35.0,
                defaultPrevReps = 14
            ),
            ExerciseTemplate(
                id = "wed_7_standing_calf_raises",
                day = DayKey.WEDNESDAY,
                orderNumber = 7,
                name = "Standing Calf Raises",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "15–20 reps",
                minTargetReps = 15,
                maxTargetReps = 20,
                restSeconds = 60,
                formCue = "Full stretch at bottom, 2s pause on tiptoes",
                defaultPrevWeightKg = 45.0,
                defaultPrevReps = 18
            )
        ),

        DayKey.THURSDAY to listOf(
            ExerciseTemplate(
                id = "thu_1_pullups",
                day = DayKey.THURSDAY,
                orderNumber = 1,
                name = "Pull-Ups (or Assisted Pull-Ups)",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "To failure (~10–12)",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Upper chest to bar, full dead-hang stretch",
                isBodyweightOrFailure = true,
                defaultPrevWeightKg = 0.0,
                defaultPrevReps = 10
            ),
            ExerciseTemplate(
                id = "thu_2_single_arm_db_row",
                day = DayKey.THURSDAY,
                orderNumber = 2,
                name = "Single-Arm Dumbbell Rows",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps/arm",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Row in an arc toward back pocket",
                defaultPrevWeightKg = 20.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "thu_3_close_grip_pulldown",
                day = DayKey.THURSDAY,
                orderNumber = 3,
                name = "Close-Grip Lat Pulldowns",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "V-handle to lower sternum for lower-lat sweep",
                defaultPrevWeightKg = 42.5,
                defaultPrevReps = 11
            ),
            ExerciseTemplate(
                id = "thu_4_incline_db_curls",
                day = DayKey.THURSDAY,
                orderNumber = 4,
                name = "Incline Dumbbell Bicep Curls",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Arms hang behind torso to target bicep peak",
                defaultPrevWeightKg = 9.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "thu_5_cable_concentration_curls",
                day = DayKey.THURSDAY,
                orderNumber = 5,
                name = "Cable Curls (or Concentration Curls)",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Hard 1-second contraction at top",
                defaultPrevWeightKg = 15.0,
                defaultPrevReps = 14
            ),
            ExerciseTemplate(
                id = "thu_6_abs_planks",
                day = DayKey.THURSDAY,
                orderNumber = 6,
                name = "Planks",
                section = ExerciseSection.ABS_CORE,
                setsCount = 3,
                repRangeLabel = "45–60 sec hold",
                minTargetReps = 45,
                maxTargetReps = 60,
                restSeconds = 60,
                formCue = "Pull belly button to spine, squeeze glutes",
                isBodyweightOrFailure = true,
                isTimedHoldSeconds = true,
                defaultPrevWeightKg = 0.0,
                defaultPrevReps = 60
            )
        ),

        DayKey.FRIDAY to listOf(
            ExerciseTemplate(
                id = "fri_1_incline_bb_smith_press",
                day = DayKey.FRIDAY,
                orderNumber = 1,
                name = "Incline Barbell or Smith Machine Press",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "8–10 reps",
                minTargetReps = 8,
                maxTargetReps = 10,
                restSeconds = 90,
                formCue = "Lower bar to upper clavicle with 2s negative",
                defaultPrevWeightKg = 40.0,
                defaultPrevReps = 10
            ),
            ExerciseTemplate(
                id = "fri_2_pec_deck_flyes",
                day = DayKey.FRIDAY,
                orderNumber = 2,
                name = "Pec-Deck Machine Flyes",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Constant tension across inner-chest striation",
                defaultPrevWeightKg = 35.0,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "fri_3_incline_db_flyes",
                day = DayKey.FRIDAY,
                orderNumber = 3,
                name = "Incline Dumbbell Flyes (or Push-Ups)",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12 reps",
                minTargetReps = 12,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Slight elbow bend, hug a wide tree barrel",
                defaultPrevWeightKg = 10.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "fri_4_bench_machine_dips",
                day = DayKey.FRIDAY,
                orderNumber = 4,
                name = "Bench Dips (or Assisted Machine Dips)",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 60,
                formCue = "Stay upright to bias triceps, lock out smoothly",
                defaultPrevWeightKg = 20.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "fri_5_single_arm_cable_kickbacks",
                day = DayKey.FRIDAY,
                orderNumber = 5,
                name = "Single-Arm Cable Tricep Kickbacks",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Upper arm parallel to floor, squeeze horseshoe",
                defaultPrevWeightKg = 7.5,
                defaultPrevReps = 14
            ),
            ExerciseTemplate(
                id = "fri_6_abs_cable_crunches",
                day = DayKey.FRIDAY,
                orderNumber = 6,
                name = "Cable Crunches",
                section = ExerciseSection.ABS_CORE,
                setsCount = 3,
                repRangeLabel = "15 reps",
                minTargetReps = 15,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Flex spine ribs-to-hips, don't just bow with hips",
                defaultPrevWeightKg = 25.0,
                defaultPrevReps = 15
            )
        ),

        DayKey.SATURDAY to listOf(
            ExerciseTemplate(
                id = "sat_1_barbell_squats",
                day = DayKey.SATURDAY,
                orderNumber = 1,
                name = "Barbell Squats (or Goblet Squats)",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "8–10 reps",
                minTargetReps = 8,
                maxTargetReps = 10,
                restSeconds = 90,
                formCue = "Brace core 360°, break parallel, drive through mid-foot",
                defaultPrevWeightKg = 50.0,
                defaultPrevReps = 10
            ),
            ExerciseTemplate(
                id = "sat_2_romanian_deadlifts",
                day = DayKey.SATURDAY,
                orderNumber = 2,
                name = "Romanian Deadlifts",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "10–12 reps",
                minTargetReps = 10,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Push hips straight back until deep hamstring stretch",
                defaultPrevWeightKg = 45.0,
                defaultPrevReps = 11
            ),
            ExerciseTemplate(
                id = "sat_3_walking_lunges",
                day = DayKey.SATURDAY,
                orderNumber = 3,
                name = "Walking Lunges",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12 steps/leg",
                minTargetReps = 12,
                maxTargetReps = 12,
                restSeconds = 90,
                formCue = "Controlled step, trailing knee 1 inch above floor",
                defaultPrevWeightKg = 10.0,
                defaultPrevReps = 12
            ),
            ExerciseTemplate(
                id = "sat_4_leg_extensions",
                day = DayKey.SATURDAY,
                orderNumber = 4,
                name = "Leg Extensions",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "1s pause at full quad lockout",
                defaultPrevWeightKg = 40.0,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "sat_5_seated_lying_leg_curls",
                day = DayKey.SATURDAY,
                orderNumber = 5,
                name = "Seated or Lying Leg Curls",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "2s eccentric lowering for hamstring density",
                defaultPrevWeightKg = 35.0,
                defaultPrevReps = 14
            ),
            ExerciseTemplate(
                id = "sat_6_seated_calf_raises",
                day = DayKey.SATURDAY,
                orderNumber = 6,
                name = "Seated Calf Raises",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "15–20 reps",
                minTargetReps = 15,
                maxTargetReps = 20,
                restSeconds = 60,
                formCue = "Targets soleus width, pause at top & bottom",
                defaultPrevWeightKg = 35.0,
                defaultPrevReps = 20
            ),
            ExerciseTemplate(
                id = "sat_7_cable_lateral_raises",
                day = DayKey.SATURDAY,
                orderNumber = 7,
                name = "Cable Lateral Raises",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 4,
                repRangeLabel = "15 reps",
                minTargetReps = 15,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Extra side-delt volume for extreme V-taper illusion",
                defaultPrevWeightKg = 5.0,
                defaultPrevReps = 15
            ),
            ExerciseTemplate(
                id = "sat_8_dumbbell_shrugs",
                day = DayKey.SATURDAY,
                orderNumber = 8,
                name = "Dumbbell Shrugs",
                section = ExerciseSection.MAIN_WEIGHTS,
                setsCount = 3,
                repRangeLabel = "12–15 reps",
                minTargetReps = 12,
                maxTargetReps = 15,
                restSeconds = 60,
                formCue = "Shrug straight toward ears, hold 2s at peak",
                defaultPrevWeightKg = 22.5,
                defaultPrevReps = 15
            )
        ),

        DayKey.SUNDAY to emptyList()
    )

    val presetMealsByCategory: Map<DietCategory, List<PresetMealTemplate>> = mapOf(
        DietCategory.NON_VEG to listOf(
            PresetMealTemplate(
                id = "nv_breakfast",
                dietCategory = DietCategory.NON_VEG,
                slotTitle = "Breakfast",
                timingNote = "Morning Fuel",
                description = "3 whole eggs + 2 egg whites + 1 slice whole wheat toast + black coffee/green tea",
                calories = 310,
                proteinGrams = 25
            ),
            PresetMealTemplate(
                id = "nv_preworkout",
                dietCategory = DietCategory.NON_VEG,
                slotTitle = "Pre-Workout",
                timingNote = "Optional / 20–30m prior",
                description = "1 scoop Redskull Carnivox L-Carnitine (0 kcal) + 1 small banana + black coffee",
                calories = 90,
                proteinGrams = 1
            ),
            PresetMealTemplate(
                id = "nv_postworkout",
                dietCategory = DietCategory.NON_VEG,
                slotTitle = "Post-Workout",
                timingNote = "Within 30m post-session",
                description = "1 scoop whey in water OR 5 boiled egg whites",
                calories = 120,
                proteinGrams = 24
            ),
            PresetMealTemplate(
                id = "nv_lunch",
                dietCategory = DietCategory.NON_VEG,
                slotTitle = "Lunch",
                timingNote = "Mid-Day Anabolic Meal",
                description = "150g grilled/pan-seared chicken breast + 1 medium roti (or ¾ cup rice) + ½ bowl dal + salad",
                calories = 450,
                proteinGrams = 43
            ),
            PresetMealTemplate(
                id = "nv_dinner",
                dietCategory = DietCategory.NON_VEG,
                slotTitle = "Dinner",
                timingNote = "Zero-Grain Lean Cut",
                description = "150g tandoori/air-fried chicken breast + sautéed green veggies + ½ bowl dal (No roti/rice)",
                calories = 380,
                proteinGrams = 38
            )
        ),

        DietCategory.PURE_VEG to listOf(
            PresetMealTemplate(
                id = "pv_breakfast",
                dietCategory = DietCategory.PURE_VEG,
                slotTitle = "Breakfast",
                timingNote = "Morning Fuel",
                description = "40g oats in 200ml toned milk + 1 scoop whey + 4 almonds (Alt: 100g low-fat paneer bhurji + 1 toast)",
                calories = 360,
                proteinGrams = 30
            ),
            PresetMealTemplate(
                id = "pv_preworkout",
                dietCategory = DietCategory.PURE_VEG,
                slotTitle = "Pre-Workout",
                timingNote = "20–30m prior",
                description = "1 small banana + black coffee",
                calories = 90,
                proteinGrams = 1
            ),
            PresetMealTemplate(
                id = "pv_postworkout",
                dietCategory = DietCategory.PURE_VEG,
                slotTitle = "Post-Workout",
                timingNote = "Recovery Window",
                description = "1 scoop whey in water OR 200g low-fat hung curd + 20g roasted chana",
                calories = 120,
                proteinGrams = 24
            ),
            PresetMealTemplate(
                id = "pv_lunch",
                dietCategory = DietCategory.PURE_VEG,
                slotTitle = "Lunch",
                timingNote = "Soya & Dal Protein Stack",
                description = "50g (dry weight) boiled soya chunks bhurji/curry + 1 medium roti + 1 bowl thick dal + salad",
                calories = 440,
                proteinGrams = 34
            ),
            PresetMealTemplate(
                id = "pv_dinner",
                dietCategory = DietCategory.PURE_VEG,
                slotTitle = "Dinner",
                timingNote = "Evening Slow-Digest Protein",
                description = "100g low-fat paneer or tofu tikka/bhurji + 1 medium roti + sautéed green veggies",
                calories = 410,
                proteinGrams = 24
            )
        ),

        DietCategory.SUNDAY_REST to listOf(
            PresetMealTemplate(
                id = "sr_breakfast",
                dietCategory = DietCategory.SUNDAY_REST,
                slotTitle = "Breakfast",
                timingNote = "Rest Day Morning",
                description = "2 whole eggs + 4 egg whites + 1 slice whole wheat toast + black coffee/green tea",
                calories = 280,
                proteinGrams = 26
            ),
            PresetMealTemplate(
                id = "sr_lunch",
                dietCategory = DietCategory.SUNDAY_REST,
                slotTitle = "Lunch",
                timingNote = "Mid-Day Recovery",
                description = "150g chicken breast + 1 medium roti + ½ bowl dal + salad",
                calories = 450,
                proteinGrams = 43
            ),
            PresetMealTemplate(
                id = "sr_snack",
                dietCategory = DietCategory.SUNDAY_REST,
                slotTitle = "Evening Snack",
                timingNote = "Late Afternoon Protein",
                description = "1 scoop whey in water OR 5 boiled egg whites",
                calories = 120,
                proteinGrams = 24
            ),
            PresetMealTemplate(
                id = "sr_dinner",
                dietCategory = DietCategory.SUNDAY_REST,
                slotTitle = "Dinner",
                timingNote = "No Roti/Rice Rest Cut",
                description = "150g tandoori/pan-cooked chicken breast + sautéed green veggies + ½ bowl dal (No roti/rice)",
                calories = 380,
                proteinGrams = 38
            )
        )
    )

    val quickSwapPresets: List<Triple<String, Int, Int>> = listOf(
        Triple("Oats & Veggies Khichdi + 2 Whole Eggs", 340, 20),
        Triple("100g Low-Fat Paneer Bhurji + 1 Wheat Toast", 350, 24),
        Triple("3 Boiled Eggs + 3 Egg Whites Masala Omelette", 290, 27),
        Triple("1 Scoop Whey Isolate + 15g Almonds", 210, 27),
        Triple("150g Chicken Tikka Salad Bowl", 260, 38),
        Triple("200g Greek Yogurt / Hung Curd + Berries", 160, 18)
    )

    fun defaultBodyMetrics(): List<BodyMetricEntry> {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        return listOf(
            BodyMetricEntry(
                id = "bm_1",
                dateLabel = "Week 1 (Start)",
                timestampMillis = now - 42 * dayMs,
                weightKg = 60.0,
                waistCm = 78.8,
                notes = "Baseline start — 5'5\", 60.0 kg"
            ),
            BodyMetricEntry(
                id = "bm_2",
                dateLabel = "Week 3",
                timestampMillis = now - 28 * dayMs,
                weightKg = 59.6,
                waistCm = 77.4,
                notes = "Upper lats filling out, waist down 1.4 cm"
            ),
            BodyMetricEntry(
                id = "bm_3",
                dateLabel = "Week 5",
                timestampMillis = now - 14 * dayMs,
                weightKg = 59.3,
                waistCm = 76.1,
                notes = "Incline DB press up +2.5 kg, visible top abs"
            ),
            BodyMetricEntry(
                id = "bm_4",
                dateLabel = "Current",
                timestampMillis = now,
                weightKg = 59.1,
                waistCm = 74.9,
                notes = "Recomp on track toward 10–12% BF V-taper"
            )
        )
    }

    fun defaultOverloadHistory(): List<OverloadMilestone> = listOf(
        OverloadMilestone(
            id = "ov_1",
            dateLabel = "Last Session",
            exerciseName = "Wide-Grip Lat Pulldowns",
            dayName = "Monday",
            achievedWeightKg = "40.0 kg",
            achievedReps = "12, 12, 12",
            recommendation = "Target 42.5 kg × 10 reps next Monday"
        ),
        OverloadMilestone(
            id = "ov_2",
            dateLabel = "Last Session",
            exerciseName = "Incline Dumbbell Press (30°)",
            dayName = "Tuesday",
            achievedWeightKg = "17.5 kg",
            achievedReps = "10, 10, 10",
            recommendation = "Target 20.0 kg × 8 reps next Tuesday"
        ),
        OverloadMilestone(
            id = "ov_3",
            dateLabel = "Last Session",
            exerciseName = "Dumbbell Lateral Raises",
            dayName = "Wednesday",
            achievedWeightKg = "7.5 kg",
            achievedReps = "15, 15, 15, 15",
            recommendation = "Target 9.0 kg × 12 reps next Wednesday"
        )
    )

    fun formatWeight(weight: Double): String {
        return if (weight == 0.0) "BW"
        else if (weight % 1.0 == 0.0) weight.toInt().toString()
        else weight.toString()
    }

    fun buildInitialDayWorkoutState(day: DayKey): DayWorkoutState {
        val templates = exercisesByDay[day].orEmpty()
        val setsMap = templates.associate { ex ->
            val prevW = formatWeight(ex.defaultPrevWeightKg)
            val prevR = ex.defaultPrevReps.toString()
            ex.id to (1..ex.setsCount).map { setNum ->
                SetLogEntry(
                    setIndex = setNum,
                    weightKg = prevW,
                    reps = prevR,
                    completed = false,
                    prevWeightKg = prevW,
                    prevReps = prevR
                )
            }
        }
        val sunMap = if (day == DayKey.SUNDAY) {
            sundayRecoveryItems.associate { it.first to false }
        } else emptyMap()

        return DayWorkoutState(
            day = day,
            warmUpCompleted = false,
            exerciseSets = setsMap,
            cardioCompleted = false,
            saturdayReducedIncline = false,
            sundayChecklist = sunMap
        )
    }
}
