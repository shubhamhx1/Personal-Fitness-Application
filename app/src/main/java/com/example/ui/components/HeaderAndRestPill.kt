package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayKey
import com.example.ui.RestTimerUiState
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald950
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

/**
 * Sleek, compact sticky header bar at the very top of the screen (`height: 56.dp`, `px-4`)
 * containing ONLY:
 * - Left: Live timer display (`00:00` in bold monospace)
 * - Right: Three compact single-line buttons: `90s`, `60s`, and `Reset`.
 */
@Composable
fun TopStickyRestTimerBar(
    restTimer: RestTimerUiState,
    onStart90s: () -> Unit,
    onStart60s: () -> Unit,
    onStopReset: () -> Unit,
    onTogglePauseResume: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isAlert = restTimer.alertTriggered
    val isRunning = restTimer.isRunning

    val bgColor = if (isAlert) Emerald950 else Slate900
    val borderColor = when {
        isAlert -> Emerald400
        isRunning -> Amber500
        else -> Slate800
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("rest_timer_pill"),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Live timer display (00:00 in bold monospace, tap to pause/resume when active)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = restTimer.remainingSeconds > 0) { onTogglePauseResume() }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "Rest Timer",
                    tint = if (isAlert) Emerald400 else if (isRunning) Amber400 else Slate400,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatSecondsMmSs(restTimer.remainingSeconds),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = if (isAlert) Emerald400 else if (isRunning) Amber400 else Slate100,
                    maxLines = 1,
                    modifier = Modifier.testTag("rest_timer_clock_text")
                )
            }

            // Right: Three compact single-line buttons: 90s, 60s, and Reset
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onStart90s,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning && restTimer.totalSeconds == 90) Amber500 else Slate800,
                        contentColor = if (isRunning && restTimer.totalSeconds == 90) Slate950 else Amber400
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("btn_rest_90s")
                ) {
                    Text(
                        text = "90s",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onStart60s,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning && restTimer.totalSeconds == 60) Emerald500 else Slate800,
                        contentColor = if (isRunning && restTimer.totalSeconds == 60) Slate950 else Emerald400
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("btn_rest_60s")
                ) {
                    Text(
                        text = "60s",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onStopReset,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Slate700),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("btn_rest_reset")
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 12.sp,
                        color = Slate300,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CleanSingleColumnHeader(
    selectedDay: DayKey,
    todayDay: DayKey,
    currentWeightKg: Double,
    currentWaistCm: Double,
    currentHeightLabel: String = "5'5\" (165 cm)",
    bodyProfile: com.example.data.BodyProfile = com.example.data.BodyProfile(currentWeightKg = currentWeightKg),
    recentWeightEntries: List<com.example.data.BodyMetricEntry> = emptyList(),
    weeklyStreakDays: Int = 1,
    onSaveBodyProfile: (Double, Int, Int, Boolean, Double) -> Unit = { _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var showEditModal by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val activeMacros = com.example.data.CalculatedMacroTargets.fromWeightAndCategory(
        currentWeightKg,
        selectedDay.dietCategory
    )
    val whtr = com.example.data.VTaperAnalytics.calculateWhtr(currentWaistCm, bodyProfile.heightCm)
    val targetWaistCm = com.example.data.VTaperAnalytics.targetShredWaistCm(bodyProfile.heightCm)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("athlete_hero_header"),
        shape = RoundedCornerShape(16.dp),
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
                text = "${selectedDay.fullName}: ${selectedDay.splitTitle}",
                style = MaterialTheme.typography.headlineMedium,
                color = Slate100,
                fontWeight = FontWeight.Bold
            )

            // Tappable Athlete Height & Weight Badge Row
            Surface(
                color = Slate950,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEditModal = true }
                    .testTag("btn_header_edit_profile")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$currentHeightLabel  •  ${currentWeightKg} kg  •  Waist ${currentWaistCm} cm",
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate100,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${activeMacros.targetProteinGrams}g Protein  •  ${activeMacros.targetKcalMid} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Emerald500,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate950,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // V-Taper Waist-to-Height Ratio (WHtR) & Weekly Consistency Streak Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Slate950,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (whtr <= 0.440) Emerald500.copy(alpha = 0.7f) else Amber500.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("header_whtr_badge")
                ) {
                    Text(
                        text = "WHtR: ${String.format(java.util.Locale.US, "%.2f", whtr)} (Goal ≤${targetWaistCm.toInt()}cm)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (whtr <= 0.440) Emerald400 else Amber400,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    color = Emerald950,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("header_streak_badge")
                ) {
                    Text(
                        text = "🔥 $weeklyStreakDays/7 Days",
                        style = MaterialTheme.typography.labelMedium,
                        color = Emerald400,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    if (showEditModal) {
        QuickEditHeightWeightDialog(
            bodyProfile = bodyProfile,
            recentWeightEntries = recentWeightEntries,
            onDismiss = { showEditModal = false },
            onSave = { hCm, hFt, hIn, useCm, wKg ->
                onSaveBodyProfile(hCm, hFt, hIn, useCm, wKg)
                showEditModal = false
            }
        )
    }
}

@Composable
private fun QuickEditHeightWeightDialog(
    bodyProfile: com.example.data.BodyProfile,
    recentWeightEntries: List<com.example.data.BodyMetricEntry>,
    onDismiss: () -> Unit,
    onSave: (Double, Int, Int, Boolean, Double) -> Unit
) {
    var useCm by androidx.compose.runtime.remember(bodyProfile.useCmForHeight) {
        androidx.compose.runtime.mutableStateOf(bodyProfile.useCmForHeight)
    }
    var feetInput by androidx.compose.runtime.remember(bodyProfile.heightFeet) {
        androidx.compose.runtime.mutableStateOf(bodyProfile.heightFeet.toString())
    }
    var inchesInput by androidx.compose.runtime.remember(bodyProfile.heightInches) {
        androidx.compose.runtime.mutableStateOf(bodyProfile.heightInches.toString())
    }
    var cmInput by androidx.compose.runtime.remember(bodyProfile.heightCm) {
        androidx.compose.runtime.mutableStateOf(bodyProfile.heightCm.toInt().toString())
    }
    var weightInput by androidx.compose.runtime.remember(bodyProfile.currentWeightKg) {
        androidx.compose.runtime.mutableStateOf(bodyProfile.currentWeightKg.toString())
    }

    val liveWeight = weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg
    val liveMacros = com.example.data.CalculatedMacroTargets.fromWeightAndCategory(
        liveWeight,
        com.example.data.DietCategory.NON_VEG
    )

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = Slate100,
        textContentColor = Slate300,
        title = {
            Text(
                text = "Edit Height & Log Weight",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Height Format:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )
                    OutlinedButton(
                        onClick = {
                            if (!useCm) {
                                val ft = feetInput.toIntOrNull() ?: 5
                                val inc = inchesInput.toIntOrNull() ?: 5
                                cmInput = kotlin.math.round((ft * 12 + inc) * 2.54).toInt().toString()
                                useCm = true
                            } else {
                                val cmVal = cmInput.toDoubleOrNull() ?: 165.0
                                val totalIn = kotlin.math.round(cmVal / 2.54).toInt()
                                feetInput = (totalIn / 12).toString()
                                inchesInput = (totalIn % 12).toString()
                                useCm = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Slate700),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = if (useCm) "Switch to ft / in" else "Switch to cm",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                    }
                }

                if (useCm) {
                    androidx.compose.material3.OutlinedTextField(
                        value = cmInput,
                        onValueChange = { cmInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Height (cm)") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = feetInput,
                            onValueChange = { feetInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Feet") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.OutlinedTextField(
                            value = inchesInput,
                            onValueChange = { inchesInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Inches") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                androidx.compose.material3.OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Current Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick -0.5 kg / +0.5 kg step buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val w = (weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg) - 0.5
                            weightInput = String.format(java.util.Locale.US, "%.1f", w.coerceAtLeast(35.0))
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("-0.5 kg", color = Slate300)
                    }
                    OutlinedButton(
                        onClick = {
                            val w = (weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg) + 0.5
                            weightInput = String.format(java.util.Locale.US, "%.1f", w.coerceAtMost(180.0))
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+0.5 kg", color = Emerald400)
                    }
                }

                // Live Macro Calculation Preview
                Surface(
                    color = Emerald950.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "MACROS FOR ${String.format(java.util.Locale.US, "%.1f", liveWeight)} KG:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                        Text(
                            text = "• Daily Protein: ${liveMacros.targetProteinGrams}g (2.0g × kg)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate100,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "• Training Days: ${liveMacros.targetKcalMin}–${liveMacros.targetKcalMax} kcal (~${liveMacros.targetKcalMid} kcal)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate300
                        )
                        Text(
                            text = "• Sunday Rest Day: ~${liveMacros.restDayKcalMid} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate300
                        )
                    }
                }

                // Recent Weight Track Record preview
                if (recentWeightEntries.isNotEmpty()) {
                    Text(
                        text = "RECENT WEIGHT TRACK RECORD:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber400
                    )
                    recentWeightEntries.takeLast(4).reversed().forEach { entry ->
                        val entryMacros = com.example.data.CalculatedMacroTargets.fromWeightAndCategory(
                            entry.weightKg,
                            com.example.data.DietCategory.NON_VEG
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${entry.dateLabel}: ${entry.weightKg} kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate100,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${entryMacros.targetProteinGrams}g P • ~${entryMacros.targetKcalMid} kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedWeight = weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg
                    if (useCm) {
                        val cmVal = (cmInput.toDoubleOrNull() ?: 165.0).coerceIn(120.0, 230.0)
                        val totalIn = kotlin.math.round(cmVal / 2.54).toInt()
                        onSave(cmVal, totalIn / 12, totalIn % 12, true, parsedWeight)
                    } else {
                        val ft = (feetInput.toIntOrNull() ?: 5).coerceIn(3, 7)
                        val inc = (inchesInput.toIntOrNull() ?: 5).coerceIn(0, 11)
                        val cmVal = kotlin.math.round((ft * 12 + inc) * 2.54 * 10.0) / 10.0
                        onSave(cmVal, ft, inc, false, parsedWeight)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald500,
                    contentColor = Slate950
                )
            ) {
                Text("Save & Log Weight", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate300)
            }
        }
    )
}

@Composable
fun DayOfWeekSwitcherBar(
    selectedDay: DayKey,
    todayDay: DayKey,
    onSelectDay: (DayKey) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("day_switcher_bar"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DayKey.entries.forEach { day ->
            val isSelected = day == selectedDay
            val isToday = day == todayDay
            val bgColor = if (isSelected) Emerald500 else Slate900
            val borderColor = when {
                isSelected -> Emerald400
                isToday -> Amber500
                else -> Slate800
            }
            val textColor = if (isSelected) Slate950 else Slate100

            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickable { onSelectDay(day) }
                    .padding(horizontal = 14.dp)
                    .testTag("day_chip_${day.shortLabel.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = day.shortLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (isToday) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Slate950 else Amber400)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusToastBanner(
    message: String?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Emerald950,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Emerald500)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Emerald400,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate100
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = Slate300,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

fun formatSecondsMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format("%02d:%02d", mins, secs)
}
