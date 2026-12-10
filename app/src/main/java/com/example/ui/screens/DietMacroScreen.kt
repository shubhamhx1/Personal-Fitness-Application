package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.BodyProfile
import com.example.data.CalculatedMacroTargets
import com.example.data.CustomMealItem
import com.example.data.DayDietState
import com.example.data.DayKey
import com.example.data.DietCategory
import com.example.data.PreloadedProgramData
import com.example.data.PresetMealTemplate
import com.example.ui.AiCoachUiState
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky950
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

@Composable
fun DietMacroScreenContent(
    selectedDay: DayKey,
    dietCategoryOverride: DietCategory?,
    dayDietState: DayDietState,
    bodyProfile: BodyProfile = BodyProfile(),
    dietAiState: AiCoachUiState = AiCoachUiState.Idle,
    onSelectCategoryOverride: (DietCategory?) -> Unit,
    onTogglePresetMeal: (String) -> Unit,
    onAddCustomMeal: (String, Int, Int, Boolean) -> Unit,
    onToggleCustomMeal: (String) -> Unit,
    onRemoveCustomMeal: (String) -> Unit,
    onSetCookingOilTsp: (Int) -> Unit,
    onAdjustWaterMl: (Int) -> Unit,
    onSetWaterMl: (Int) -> Unit,
    onRestoreSwappedMeal: (String) -> Unit = {},
    onAskAiMealSwap: (String, Int, Int) -> Unit = { _, _, _ -> }
) {
    val activeCategory = dietCategoryOverride ?: selectedDay.dietCategory
    val macroTargets = remember(bodyProfile.currentWeightKg, activeCategory) {
        CalculatedMacroTargets.fromWeightAndCategory(bodyProfile.currentWeightKg, activeCategory)
    }
    val presetMeals = remember(activeCategory) {
        PreloadedProgramData.presetMealsByCategory[activeCategory].orEmpty()
    }
    val replacedMealIds = remember(dayDietState.customMeals) {
        dayDietState.customMeals
            .filter { it.completed && it.replacesMealId != null }
            .mapNotNull { it.replacesMealId }
            .toSet()
    }

    val (consumedCalories, consumedProtein) = remember(dayDietState, presetMeals, replacedMealIds) {
        val completedPresetMeals = presetMeals.filter {
            dayDietState.completedMealIds.contains(it.id) && !replacedMealIds.contains(it.id)
        }
        val completedCustomMeals = dayDietState.customMeals.filter { it.completed }
        val extraOilKcal = if (dayDietState.cookingOilTsp > 2) (dayDietState.cookingOilTsp - 2) * 45 else 0

        val kcal = completedPresetMeals.sumOf { it.calories } +
            completedCustomMeals.sumOf { it.calories } +
            extraOilKcal
        val protein = completedPresetMeals.sumOf { it.proteinGrams } +
            completedCustomMeals.sumOf { it.proteinGrams }
        kcal to protein
    }

    var showCustomMealDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diet_macro_screen_content"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. DIET PLAN AUTO-SWITCHER CARD
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            border = BorderStroke(1.dp, Slate800)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "TODAY'S DIET PLAN (${selectedDay.fullName.uppercase()})",
                    style = MaterialTheme.typography.labelLarge,
                    color = Emerald400
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activeCategory.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate100
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${macroTargets.targetKcalMid} kcal  •  ${macroTargets.targetProteinGrams}g Protein",
                    style = MaterialTheme.typography.titleMedium,
                    color = Emerald400,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("diet_auto_target_label")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DietCategory.entries.forEach { category ->
                        val isSelected = category == activeCategory
                        val label = when (category) {
                            DietCategory.NON_VEG -> "Non-Veg\n(Tue–Fri)"
                            DietCategory.PURE_VEG -> "Pure Veg\n(Mon & Sat)"
                            DietCategory.SUNDAY_REST -> "Sunday\nRest Day"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) Emerald500 else Slate850)
                                .border(
                                    1.5.dp,
                                    if (isSelected) Emerald400 else Slate700,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (category == selectedDay.dietCategory) {
                                        onSelectCategoryOverride(null)
                                    } else {
                                        onSelectCategoryOverride(category)
                                    }
                                }
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                                .testTag("diet_cat_chip_${category.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Slate950 else Slate100,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // 2. LIVE CALORIE & PROTEIN PROGRESS DASHBOARD (AUTO-RECALCULATED FROM WEIGHT)
        MacroProgressDashboardCard(
            consumedCalories = consumedCalories,
            consumedProtein = consumedProtein,
            targetKcalMin = macroTargets.targetKcalMin,
            targetKcalMax = macroTargets.targetKcalMax,
            targetProteinMin = macroTargets.targetProteinMin,
            targetProteinMax = macroTargets.targetProteinMax
        )

        // 3. COLLAPSIBLE GEMINI AI COACH — SMART MEAL SWAP & MACRO CALCULATOR
        SmartMealSwapAiCoachCard(
            selectedDay = selectedDay,
            activeCategory = activeCategory,
            dietAiState = dietAiState,
            onAdjustTodayMeals = { mealText ->
                onAskAiMealSwap(mealText, consumedCalories, consumedProtein)
            },
            onApplyAiMealToLog = { title, kcal, prot, replaceBreakfast ->
                onAddCustomMeal(title, kcal, prot, replaceBreakfast)
            }
        )

        // 4. WATER INTAKE COUNTER & COOKING OIL TRACKER
        HydrationAndOilRow(
            waterMl = dayDietState.waterMl,
            cookingOilTsp = dayDietState.cookingOilTsp,
            onAdjustWaterMl = onAdjustWaterMl,
            onSetWaterMl = onSetWaterMl,
            onSetCookingOilTsp = onSetCookingOilTsp
        )

        // 4. MEAL CHECKLIST HEADER + QUICK-ADD BUTTON (clean vertical single-column stack)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            border = BorderStroke(1.dp, Slate800)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "MEAL CHECKLIST",
                    style = MaterialTheme.typography.titleMedium,
                    color = Emerald400,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showCustomMealDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Amber500,
                        contentColor = Slate950
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("btn_custom_meal_quick_add")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Quick-Add / Swap Custom Meal",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5. PRESET MEAL CARDS
        presetMeals.forEach { meal ->
            val isReplacedBySwap = replacedMealIds.contains(meal.id)
            val isChecked = dayDietState.completedMealIds.contains(meal.id) && !isReplacedBySwap
            PresetMealCard(
                meal = meal,
                isChecked = isChecked,
                isReplacedBySwap = isReplacedBySwap,
                onToggle = { onTogglePresetMeal(meal.id) },
                onRestoreSwapped = { onRestoreSwappedMeal(meal.id) }
            )
        }

        // 6. CUSTOM / SWAPPED MEALS SECTION
        if (dayDietState.customMeals.isNotEmpty()) {
            Text(
                text = "YOUR CUSTOM & SWAPPED MEALS",
                style = MaterialTheme.typography.titleMedium,
                color = Amber400,
                modifier = Modifier.padding(top = 4.dp)
            )
            dayDietState.customMeals.forEach { customMeal ->
                CustomMealCard(
                    customMeal = customMeal,
                    onToggle = { onToggleCustomMeal(customMeal.id) },
                    onRemove = { onRemoveCustomMeal(customMeal.id) }
                )
            }
        }
    }

    if (showCustomMealDialog) {
        CustomMealQuickAddDialog(
            onDismiss = { showCustomMealDialog = false },
            onConfirmAdd = { title, kcal, protein, replaceBreakfast ->
                onAddCustomMeal(title, kcal, protein, replaceBreakfast)
                showCustomMealDialog = false
            }
        )
    }
}

@Composable
private fun MacroProgressDashboardCard(
    consumedCalories: Int,
    consumedProtein: Int,
    targetKcalMin: Int,
    targetKcalMax: Int,
    targetProteinMin: Int,
    targetProteinMax: Int
) {
    val kcalProgress = (consumedCalories.toFloat() / targetKcalMax.toFloat()).coerceIn(0f, 1f)
    val proteinProgress = (consumedProtein.toFloat() / targetProteinMax.toFloat()).coerceIn(0f, 1f)
    val proteinGoalReached = consumedProtein >= targetProteinMin
    val kcalOverTarget = consumedCalories > targetKcalMax + 50
    val remainingProtein = (targetProteinMin - consumedProtein).coerceAtLeast(0)
    val remainingKcal = (targetKcalMax - consumedCalories).coerceAtLeast(0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("macro_progress_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.5.dp, if (proteinGoalReached) Emerald500 else Slate800)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "LIVE MACRO TRACKER",
                style = MaterialTheme.typography.labelLarge,
                color = Emerald400
            )

            // Protein Bar Section (Stacked full-width for maximum clarity)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (proteinGoalReached) Emerald950.copy(alpha = 0.55f) else Slate850)
                    .border(
                        1.dp,
                        if (proteinGoalReached) Emerald500 else Slate700,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DAILY PROTEIN (TARGET: $targetProteinMin–${targetProteinMax}g)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400
                        )
                    }
                    Text(
                        text = "${consumedProtein}g / ${targetProteinMax}g",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate100,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("live_protein_text")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { proteinProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Emerald500,
                    trackColor = Slate800
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (proteinGoalReached) "Target Reached ✓"
                    else "${remainingProtein}g remaining",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (proteinGoalReached) Emerald400 else Slate300
                )
            }

            // Calories Bar Section (Stacked full-width for maximum clarity)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate850)
                    .border(1.dp, Slate700, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Amber400,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CALORIES ($targetKcalMin–$targetKcalMax)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Amber400
                        )
                    }
                    Text(
                        text = "$consumedCalories kcal",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (kcalOverTarget) Rose400 else Slate100,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("live_calories_text")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { kcalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (kcalOverTarget) Rose500 else Amber500,
                    trackColor = Slate800
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (kcalOverTarget) "Over Target"
                    else "$remainingKcal kcal remaining",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (kcalOverTarget) Rose400 else Slate300
                )
            }
        }
    }
}

@Composable
private fun HydrationAndOilRow(
    waterMl: Int,
    cookingOilTsp: Int,
    onAdjustWaterMl: (Int) -> Unit,
    onSetWaterMl: (Int) -> Unit,
    onSetCookingOilTsp: (Int) -> Unit
) {
    val waterLiters = waterMl / 1000.0
    val waterProgress = (waterMl.toFloat() / 3500f).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Water Intake Counter
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("water_tracker_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            border = BorderStroke(1.dp, if (waterMl >= 3000) Sky400 else Slate800)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Sky950),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = Sky400,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "WATER INTAKE (GOAL: 3.5 LITERS)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Sky400
                            )
                            Text(
                                text = String.format("%.2f L / 3.50 L (%d ml)", waterLiters, waterMl),
                                style = MaterialTheme.typography.titleLarge,
                                color = Slate100,
                                modifier = Modifier.testTag("water_intake_value_text")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { waterProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Sky400,
                    trackColor = Slate800
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onAdjustWaterMl(-250) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Slate800,
                            contentColor = Slate100
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_water_minus_250")
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease 250ml")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("-250 ml", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = { onAdjustWaterMl(250) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sky500,
                            contentColor = Slate950
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("btn_water_plus_250")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+250 ml Glass", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Cooking Oil Tracker (Max 2 tsp/day toggle)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cooking_oil_tracker_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            border = BorderStroke(
                1.dp,
                if (cookingOilTsp > 2) Rose500 else if (cookingOilTsp == 2) Amber500 else Slate800
            )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "COOKING OIL TRACKER (MAX 2 TSP / DAY)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (cookingOilTsp > 2) Rose400 else Amber400
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (cookingOilTsp) {
                        0 -> "0 tsp used today — Air-fried / Boiled"
                        1 -> "1 tsp used today — 1 tsp allowance remaining"
                        2 -> "2 tsp used today — Daily Maximum Reached"
                        else -> "$cookingOilTsp tsp used — Over 2 tsp daily limit (+${(cookingOilTsp - 2) * 45} extra kcal added)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (cookingOilTsp > 2) Rose400 else Slate100
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        0 to "0 tsp",
                        1 to "1 tsp",
                        2 to "2 tsp Max",
                        3 to "3+ tsp"
                    ).forEach { (tspVal, label) ->
                        val isSelected = cookingOilTsp == tspVal
                        val activeBg = when {
                            !isSelected -> Slate850
                            tspVal <= 1 -> Emerald500
                            tspVal == 2 -> Amber500
                            else -> Rose500
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(activeBg)
                                .border(
                                    1.dp,
                                    if (isSelected) Slate100.copy(alpha = 0.5f) else Slate700,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSetCookingOilTsp(tspVal) }
                                .testTag("oil_tsp_btn_$tspVal"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Slate950 else Slate100,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetMealCard(
    meal: PresetMealTemplate,
    isChecked: Boolean,
    isReplacedBySwap: Boolean,
    onToggle: () -> Unit,
    onRestoreSwapped: () -> Unit
) {
    val bgColor = when {
        isReplacedBySwap -> Slate900.copy(alpha = 0.45f)
        isChecked -> Emerald950.copy(alpha = 0.45f)
        else -> Slate900
    }
    val borderColor = when {
        isReplacedBySwap -> Slate800
        isChecked -> Emerald500
        else -> Slate700
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isReplacedBySwap) { onToggle() }
            .testTag("preset_meal_card_${meal.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Top Row: Meal Slot Name + Timing Note + Macro Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meal.slotTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isReplacedBySwap) Slate400 else Slate100,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isReplacedBySwap) TextDecoration.LineThrough else null
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = Amber950,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Amber500)
                    ) {
                        Text(
                            text = "${meal.calories} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = Amber400,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        color = Emerald950,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Emerald500)
                    ) {
                        Text(
                            text = "${meal.proteinGrams}g Protein",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Food items description box
            Surface(
                color = Slate850,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Slate800)
            ) {
                Text(
                    text = if (isReplacedBySwap) "Swapped out via Custom Meal Quick-Add below" else meal.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isChecked) Emerald400 else if (isReplacedBySwap) Amber400 else Slate100,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                )
            }

            if (!isReplacedBySwap) {
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onToggle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("checkbox_meal_${meal.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isChecked) Emerald500 else Slate800,
                        contentColor = if (isChecked) Slate950 else Slate100
                    )
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isChecked) "${meal.slotTitle} Eaten ✓" else "Mark ${meal.slotTitle} Eaten",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onRestoreSwapped,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_restore_meal_${meal.id}")
                ) {
                    Text(
                        text = "Restore Original ${meal.slotTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Amber400
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomMealCard(
    customMeal: CustomMealItem,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_meal_card_${customMeal.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (customMeal.completed) Amber950.copy(alpha = 0.45f) else Slate900
        ),
        border = BorderStroke(1.5.dp, if (customMeal.completed) Amber500 else Slate700)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = customMeal.completed,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Amber500,
                    checkmarkColor = Slate950
                )
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customMeal.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate100
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${customMeal.calories} kcal  •  ${customMeal.proteinGrams}g Protein",
                    style = MaterialTheme.typography.labelMedium,
                    color = Amber400
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("btn_remove_custom_meal_${customMeal.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Remove custom meal",
                    tint = Rose400
                )
            }
        }
    }
}

@Composable
private fun CustomMealQuickAddDialog(
    onDismiss: () -> Unit,
    onConfirmAdd: (String, Int, Int, Boolean) -> Unit
) {
    var mealName by remember { mutableStateOf("Oats & Veggies Khichdi + 2 Whole Eggs") }
    var caloriesInput by remember { mutableStateOf("340") }
    var proteinInput by remember { mutableStateOf("20") }
    var replaceBreakfast by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = Slate100,
        textContentColor = Slate300,
        title = {
            Text(
                text = "Custom Meal Quick-Add / Swap",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Tap a quick-swap preset or enter your meal macros:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate300
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PreloadedProgramData.quickSwapPresets.forEach { (presetTitle, kcal, prot) ->
                        Surface(
                            color = if (mealName == presetTitle) Emerald950 else Slate850,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (mealName == presetTitle) Emerald400 else Slate700
                            ),
                            modifier = Modifier.clickable {
                                mealName = presetTitle
                                caloriesInput = kcal.toString()
                                proteinInput = prot.toString()
                            }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = presetTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate100
                                )
                                Text(
                                    text = "$kcal kcal • ${prot}g Protein",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald400
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = mealName,
                    onValueChange = { mealName = it },
                    label = { Text("Meal Description") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_custom_meal_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = caloriesInput,
                        onValueChange = { caloriesInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Calories (kcal)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Amber400,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Slate100,
                            unfocusedTextColor = Slate100
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_custom_meal_kcal")
                    )

                    OutlinedTextField(
                        value = proteinInput,
                        onValueChange = { proteinInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Protein (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Emerald400,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Slate100,
                            unfocusedTextColor = Slate100
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_custom_meal_protein")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate850)
                        .clickable { replaceBreakfast = !replaceBreakfast }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = Amber400,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Swap out today's preset Breakfast",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate100
                        )
                    }
                    Switch(
                        checked = replaceBreakfast,
                        onCheckedChange = { replaceBreakfast = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Slate950,
                            checkedTrackColor = Amber500
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kcal = caloriesInput.toIntOrNull() ?: 300
                    val prot = proteinInput.toIntOrNull() ?: 20
                    onConfirmAdd(mealName.ifBlank { "Custom Recomp Meal" }, kcal, prot, replaceBreakfast)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald500,
                    contentColor = Slate950
                ),
                modifier = Modifier.testTag("btn_confirm_custom_meal")
            ) {
                Text("Add Meal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate300)
            }
        }
    )
}

@Composable
private fun SmartMealSwapAiCoachCard(
    selectedDay: DayKey,
    activeCategory: DietCategory,
    dietAiState: AiCoachUiState,
    onAdjustTodayMeals: (String) -> Unit,
    onApplyAiMealToLog: (String, Int, Int, Boolean) -> Unit = { _, _, _, _ -> }
) {
    var expanded by remember { mutableStateOf(true) }
    var eatenInput by remember(selectedDay) {
        mutableStateOf(
            if (activeCategory == DietCategory.PURE_VEG) {
                "I ate oats and veggies khichdi and 100g paneer bhurji for breakfast"
            } else {
                "I ate oats and veggies khichdi and 2 eggs for breakfast"
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diet_ai_coach_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.5.dp, Sky400)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Sky950),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Sky400,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI FITNESS COACH (GEMINI)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Sky400
                        )
                        Text(
                            text = "Smart Meal Swap & Macro Calculator",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate100,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("btn_toggle_diet_ai_drawer")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse AI Coach" else "Expand AI Coach",
                        tint = Sky400
                    )
                }
            }

            if (expanded) {
                OutlinedTextField(
                    value = eatenInput,
                    onValueChange = { eatenInput = it },
                    label = { Text("What did you eat today?") },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Sky400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_ai_meal_swap")
                )

                Button(
                    onClick = { onAdjustTodayMeals(eatenInput) },
                    enabled = dietAiState !is AiCoachUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Sky500,
                        contentColor = Slate950
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_ai_adjust_meals")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (dietAiState is AiCoachUiState.Loading) "Calculating Macros & Portions..." else "Adjust Today's Meals",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (dietAiState !is AiCoachUiState.Idle) {
                    Surface(
                        color = Slate950,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Sky400.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diet_ai_response_box")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (dietAiState) {
                                is AiCoachUiState.Loading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            color = Sky400,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Estimating macros & recalculating Lunch/Dinner portions...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate300
                                        )
                                    }
                                }
                                is AiCoachUiState.Streaming -> {
                                    Text(
                                        text = dietAiState.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Slate100
                                    )
                                }
                                is AiCoachUiState.Success -> {
                                    val (parsedKcal, parsedProt) = remember(dietAiState.text) {
                                        com.example.ui.AiCoachPromptBuilder.extractEstimatedMacros(dietAiState.text)
                                    }
                                    var applyKcalInput by remember(parsedKcal) { mutableStateOf(parsedKcal.toString()) }
                                    var applyProteinInput by remember(parsedProt) { mutableStateOf(parsedProt.toString()) }
                                    var replaceBreakfastToggle by remember { mutableStateOf(true) }
                                    var appliedConfirmed by remember(dietAiState.text) { mutableStateOf(false) }

                                    Text(
                                        text = dietAiState.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Slate100
                                    )

                                    // One-Tap "Apply AI Meal Swap to Today's Log" Action Box
                                    Surface(
                                        color = Emerald950.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.7f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "ONE-TAP APPLY AI MEAL SWAP TO TODAY'S LOG",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Emerald400,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = applyKcalInput,
                                                    onValueChange = { applyKcalInput = it.filter { c -> c.isDigit() } },
                                                    label = { Text("Est. Calories (kcal)") },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Amber400,
                                                        unfocusedBorderColor = Slate700,
                                                        focusedTextColor = Slate100,
                                                        unfocusedTextColor = Slate100
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("input_ai_apply_kcal")
                                                )
                                                OutlinedTextField(
                                                    value = applyProteinInput,
                                                    onValueChange = { applyProteinInput = it.filter { c -> c.isDigit() } },
                                                    label = { Text("Est. Protein (g)") },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Emerald400,
                                                        unfocusedBorderColor = Slate700,
                                                        focusedTextColor = Slate100,
                                                        unfocusedTextColor = Slate100
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("input_ai_apply_protein")
                                                )
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Slate900)
                                                    .clickable { replaceBreakfastToggle = !replaceBreakfastToggle }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Swap out today's preset Breakfast",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Slate100
                                                )
                                                Switch(
                                                    checked = replaceBreakfastToggle,
                                                    onCheckedChange = { replaceBreakfastToggle = it },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = Slate950,
                                                        checkedTrackColor = Amber500
                                                    )
                                                )
                                            }

                                            Button(
                                                onClick = {
                                                    val k = applyKcalInput.toIntOrNull() ?: parsedKcal
                                                    val p = applyProteinInput.toIntOrNull() ?: parsedProt
                                                    val shortTitle = eatenInput
                                                        .removePrefix("I ate ")
                                                        .removePrefix("i ate ")
                                                        .trim()
                                                        .replaceFirstChar { it.uppercase() }
                                                        .take(55)
                                                        .ifBlank { "AI Swapped Meal" }
                                                    onApplyAiMealToLog(shortTitle, k, p, replaceBreakfastToggle)
                                                    appliedConfirmed = true
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Emerald500,
                                                    contentColor = Slate950
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(44.dp)
                                                    .testTag("btn_apply_ai_meal_swap")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (appliedConfirmed) "Logged to Today's Macros ✓" else "Log This Meal & Update Today's Macros",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                is AiCoachUiState.Error -> {
                                    Text(
                                        text = dietAiState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Rose400
                                    )
                                }
                                AiCoachUiState.Idle -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}
