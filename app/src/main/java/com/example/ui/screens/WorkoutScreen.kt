package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SelfImprovement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayKey
import com.example.data.DayWorkoutState
import com.example.data.ExerciseSection
import com.example.data.ExerciseTemplate
import com.example.data.PreloadedProgramData
import com.example.data.SetLogEntry
import com.example.ui.AiCoachUiState
import com.example.ui.CardioTimerUiState
import com.example.ui.RecompViewModel
import com.example.ui.components.formatSecondsMmSs
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald950
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Rose400
import com.example.ui.theme.Sky400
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
fun WorkoutScreenContent(
    selectedDay: DayKey,
    dayWorkoutState: DayWorkoutState,
    cardioTimer: CardioTimerUiState,
    exerciseAiStates: Map<String, AiCoachUiState> = emptyMap(),
    onToggleWarmUp: () -> Unit,
    onUpdateSet: (String, Int, String?, String?) -> Unit,
    onToggleSetCompleted: (ExerciseTemplate, Int) -> Unit,
    onAskAiExercise: (ExerciseTemplate) -> Unit = {},
    onDismissAiExercise: (String) -> Unit = {},
    onApplyOverloadIncrement: (ExerciseTemplate, Double) -> Unit = { _, _ -> },
    onToggleCardioTimer: () -> Unit,
    onResetCardioTimer: () -> Unit,
    onToggleCardioCompleted: () -> Unit,
    onToggleSaturdayIncline: () -> Unit,
    onToggleSundayItem: (String) -> Unit,
    onSaveSessionOverload: () -> Unit,
    onResetDayCheckmarks: () -> Unit
) {
    if (selectedDay.isRestDay) {
        SundayActiveRecoveryCard(
            dayWorkoutState = dayWorkoutState,
            onToggleSundayItem = onToggleSundayItem,
            onResetDayCheckmarks = onResetDayCheckmarks
        )
        return
    }

    var autoCollapseCompleted by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(true)
    }

    val allTemplates = remember(selectedDay) {
        PreloadedProgramData.exercisesByDay[selectedDay].orEmpty()
    }
    val mainExercises = remember(allTemplates) {
        allTemplates.filter { it.section == ExerciseSection.MAIN_WEIGHTS }
    }
    val absExercises = remember(allTemplates) {
        allTemplates.filter { it.section == ExerciseSection.ABS_CORE }
    }

    val nextUpExerciseId = remember(dayWorkoutState, allTemplates) {
        allTemplates.firstOrNull { ex ->
            val rows = dayWorkoutState.exerciseSets[ex.id].orEmpty()
            rows.isEmpty() || !rows.all { it.completed }
        }?.id
    }

    val (completedSetsCount, totalSetsCount) = remember(dayWorkoutState, allTemplates) {
        var done = 0
        var total = 0
        allTemplates.forEach { ex ->
            val rows = dayWorkoutState.exerciseSets[ex.id].orEmpty()
            total += rows.size
            done += rows.count { it.completed }
        }
        done to total
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // LIVE SESSION PROGRESS BAR
        if (totalSetsCount > 0) {
            val progressFraction = (completedSetsCount.toFloat() / totalSetsCount.toFloat()).coerceIn(0f, 1f)
            val progressPercent = (progressFraction * 100).toInt()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                border = BorderStroke(1.dp, if (completedSetsCount == totalSetsCount) Emerald500 else Slate800)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SESSION PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                        Text(
                            text = "$completedSetsCount / $totalSetsCount Sets Done ($progressPercent%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate100,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Emerald500,
                        trackColor = Slate800
                    )
                }
            }
        }

        // STEP 1: WARM-UP (5 MINS)
        Step1WarmUpCard(
            completed = dayWorkoutState.warmUpCompleted,
            onToggle = onToggleWarmUp
        )

        // STEP 2: MAIN WEIGHT TRAINING + AUTO-COLLAPSE FOCUS TOGGLE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WORKOUT EXERCISES",
                style = MaterialTheme.typography.titleMedium,
                color = Emerald400,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = if (autoCollapseCompleted) Emerald950 else Slate900,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (autoCollapseCompleted) Emerald500 else Slate700),
                modifier = Modifier
                    .clickable { autoCollapseCompleted = !autoCollapseCompleted }
                    .testTag("btn_toggle_auto_collapse_done")
            ) {
                Text(
                    text = if (autoCollapseCompleted) "Compact Done ✓" else "Show All",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (autoCollapseCompleted) Emerald400 else Slate300,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        mainExercises.forEach { exercise ->
            val setRows = dayWorkoutState.exerciseSets[exercise.id].orEmpty()
            ExerciseTrackerCard(
                exercise = exercise,
                sets = setRows,
                isNextUp = exercise.id == nextUpExerciseId,
                autoCollapseCompleted = autoCollapseCompleted,
                aiState = exerciseAiStates[exercise.id] ?: AiCoachUiState.Idle,
                onUpdateSet = { setIdx, w, r -> onUpdateSet(exercise.id, setIdx, w, r) },
                onToggleSetCompleted = { setIdx -> onToggleSetCompleted(exercise, setIdx) },
                onAskAi = { onAskAiExercise(exercise) },
                onDismissAi = { onDismissAiExercise(exercise.id) },
                onApplyOverloadIncrement = { incKg -> onApplyOverloadIncrement(exercise, incKg) }
            )
        }

        // STEP 3: ABS (TUE, THU, FRI ONLY)
        if (selectedDay.hasAbsStep && absExercises.isNotEmpty()) {
            Text(
                text = "ABS & CORE",
                style = MaterialTheme.typography.titleMedium,
                color = Emerald400,
                fontWeight = FontWeight.Bold
            )
            absExercises.forEach { absEx ->
                val setRows = dayWorkoutState.exerciseSets[absEx.id].orEmpty()
                ExerciseTrackerCard(
                    exercise = absEx,
                    sets = setRows,
                    isNextUp = absEx.id == nextUpExerciseId,
                    autoCollapseCompleted = autoCollapseCompleted,
                    aiState = exerciseAiStates[absEx.id] ?: AiCoachUiState.Idle,
                    onUpdateSet = { setIdx, w, r -> onUpdateSet(absEx.id, setIdx, w, r) },
                    onToggleSetCompleted = { setIdx -> onToggleSetCompleted(absEx, setIdx) },
                    onAskAi = { onAskAiExercise(absEx) },
                    onDismissAi = { onDismissAiExercise(absEx.id) },
                    onApplyOverloadIncrement = { incKg -> onApplyOverloadIncrement(absEx, incKg) }
                )
            }
        }

        // STEP 4: INCLINE TREADMILL FINISHER (10 MINS — TUE, THU, SAT ONLY)
        if (selectedDay.hasCardioStep) {
            Step4InclineCardioCard(
                selectedDay = selectedDay,
                completed = dayWorkoutState.cardioCompleted,
                saturdayReducedIncline = dayWorkoutState.saturdayReducedIncline,
                cardioTimer = cardioTimer,
                onToggleCompleted = onToggleCardioCompleted,
                onToggleSaturdayIncline = onToggleSaturdayIncline,
                onToggleTimer = onToggleCardioTimer,
                onResetTimer = onResetCardioTimer
            )
        }

        // SESSION FOOTER ACTIONS (Single-column stacked buttons)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSaveSessionOverload,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_save_session_overload"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald500,
                    contentColor = Slate950
                )
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save Session Benchmark",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onResetDayCheckmarks,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("btn_reset_day_checkmarks"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Slate700),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate300)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reset Checkmarks",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun Step1WarmUpCard(
    completed: Boolean,
    onToggle: () -> Unit
) {
    val bgColor = if (completed) Emerald950.copy(alpha = 0.45f) else Slate900
    val borderColor = if (completed) Emerald500 else Slate800

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .testTag("step1_warmup_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = completed,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Emerald500,
                    checkmarkColor = Slate950,
                    uncheckedColor = Slate400
                ),
                modifier = Modifier.testTag("checkbox_step1_warmup")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Warm-Up (5 mins)",
                style = MaterialTheme.typography.titleLarge,
                color = Slate100,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Clean Exercise Card:
 * - Top line: Exercise Name (bold, text-base)
 * - Below it: Sets × Reps badge + Rest info (never overlapping)
 * - One-line form cue in muted gray text (text-xs)
 * - Clean Set Cards inside
 */
@Composable
private fun ExerciseTrackerCard(
    exercise: ExerciseTemplate,
    sets: List<SetLogEntry>,
    isNextUp: Boolean = false,
    autoCollapseCompleted: Boolean = true,
    aiState: AiCoachUiState,
    onUpdateSet: (Int, String?, String?) -> Unit,
    onToggleSetCompleted: (Int) -> Unit,
    onAskAi: () -> Unit,
    onDismissAi: () -> Unit,
    onApplyOverloadIncrement: (Double) -> Unit = {}
) {
    val hitTopReps = RecompViewModel.hasHitTopReps(exercise, sets)
    val allSetsCompleted = sets.isNotEmpty() && sets.all { it.completed }
    var manualExpanded by androidx.compose.runtime.remember(allSetsCompleted, autoCollapseCompleted) {
        androidx.compose.runtime.mutableStateOf(false)
    }
    val isCollapsedDone = allSetsCompleted && autoCollapseCompleted && !manualExpanded

    val borderCol = when {
        hitTopReps -> Emerald400
        allSetsCompleted -> Emerald500
        isNextUp -> Amber400
        else -> Slate800
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allSetsCompleted) Emerald950.copy(alpha = 0.25f) else Slate900
        ),
        border = BorderStroke(if (isNextUp || hitTopReps) 1.5.dp else 1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Optional "NEXT UP" focus badge or "COMPLETED" collapse toggle row
            if (isNextUp || allSetsCompleted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isNextUp) {
                        Surface(
                            color = Amber500,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("next_up_badge_${exercise.id}")
                        ) {
                            Text(
                                text = "NEXT UP",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate950,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else if (allSetsCompleted) {
                        val firstW = sets.firstOrNull()?.weightKg ?: "BW"
                        val firstR = sets.firstOrNull()?.reps ?: "${exercise.maxTargetReps}"
                        val wUnit = if (firstW == "BW") "BW" else "${firstW}kg"
                        Surface(
                            color = Emerald500,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "✓ ${sets.size}/${sets.size} DONE ($wUnit × $firstR)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate950,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (allSetsCompleted) {
                        Surface(
                            color = Slate850,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, Slate700),
                            modifier = Modifier
                                .clickable { manualExpanded = !manualExpanded }
                                .testTag("btn_toggle_collapse_${exercise.id}")
                        ) {
                            Text(
                                text = if (isCollapsedDone) "Expand" else "Compact",
                                style = MaterialTheme.typography.labelMedium,
                                color = Emerald400,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Top Line: Exercise Name (bold, prominent titleLarge)
            Text(
                text = "${exercise.orderNumber}. ${exercise.name}",
                style = MaterialTheme.typography.titleLarge,
                color = Slate100,
                fontWeight = FontWeight.Bold
            )

            if (!isCollapsedDone) {
                // Below it: Sets × Reps • Rest badge on its own dedicated row
                Surface(
                    color = Slate850,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Slate700)
                ) {
                    Text(
                        text = "${exercise.setsCount} sets × ${exercise.repRangeLabel}  •  ${exercise.restSeconds}s rest",
                        style = MaterialTheme.typography.labelLarge,
                        color = Emerald400,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Dedicated full-width "Ask AI" Form & Substitute button
                OutlinedButton(
                    onClick = onAskAi,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Sky400),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Sky950.copy(alpha = 0.45f),
                        contentColor = Sky400
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .testTag("btn_ask_ai_${exercise.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Sky400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ask AI: Form & Substitutes",
                        style = MaterialTheme.typography.labelLarge,
                        color = Sky400,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Collapsible AI Form Checklist & Substitute Helper Panel
                if (aiState !is AiCoachUiState.Idle) {
                    Surface(
                        color = Sky950.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Sky400),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_helper_panel_${exercise.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Sky400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "GEMINI AI FORM & SUBSTITUTE COACH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Sky400,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = onDismissAi,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close AI Helper",
                                        tint = Slate300,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            when (aiState) {
                                is AiCoachUiState.Loading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            color = Sky400,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Analyzing V-taper cues & gym alternatives...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate300
                                        )
                                    }
                                }
                                is AiCoachUiState.Streaming -> {
                                    Text(
                                        text = aiState.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate100
                                    )
                                }
                                is AiCoachUiState.Success -> {
                                    Text(
                                        text = aiState.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate100
                                    )
                                }
                                is AiCoachUiState.Error -> {
                                    Text(
                                        text = aiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Rose400
                                    )
                                }
                                AiCoachUiState.Idle -> Unit
                            }
                        }
                    }
                }

                // Set Cards list
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sets.forEach { setEntry ->
                        CleanSetCard(
                            exerciseId = exercise.id,
                            setEntry = setEntry,
                            isTimedHold = exercise.isTimedHoldSeconds,
                            onWeightChange = { newW -> onUpdateSet(setEntry.setIndex, newW, null) },
                            onRepsChange = { newR -> onUpdateSet(setEntry.setIndex, null, newR) },
                            onToggleComplete = { onToggleSetCompleted(setEntry.setIndex) }
                        )
                    }
                }
            }

            // Progressive Overload Badge + One-Tap "+1 kg / +2 kg" Auto-Fill when all sets hit maxTargetReps
            if (hitTopReps) {
                Surface(
                    color = Emerald950,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Emerald400),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("overload_badge_${exercise.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = Emerald400,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hit top reps? +1–2 kg next week",
                                style = MaterialTheme.typography.labelLarge,
                                color = Emerald400,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!exercise.isBodyweightOrFailure && !exercise.isTimedHoldSeconds) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onApplyOverloadIncrement(1.0) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Emerald500,
                                        contentColor = Slate950
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("btn_overload_plus1_${exercise.id}")
                                ) {
                                    Text(
                                        text = "Apply +1 kg",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = { onApplyOverloadIncrement(2.0) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Amber500,
                                        contentColor = Slate950
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("btn_overload_plus2_${exercise.id}")
                                ) {
                                    Text(
                                        text = "Apply +2 kg",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean Set Card:
 * - Top row: "Set 1" cleanly on the left (NO redundant circle icon), and "Prev: BW × 10" as a single short badge on the right (`maxLines = 1`).
 * - Bottom row: 3 evenly spaced columns (`grid-cols-3 gap-2`):
 *   - Column 1 (`weight(1f)`): `kg` input
 *   - Column 2 (`weight(1f)`): `reps` input
 *   - Column 3 (`weight(1f)`): Full-height `Done` toggle button that turns bright emerald green when checked.
 */
@Composable
private fun CleanSetCard(
    exerciseId: String,
    setEntry: SetLogEntry,
    isTimedHold: Boolean,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onToggleComplete: () -> Unit
) {
    val cardBg = if (setEntry.completed) Emerald950.copy(alpha = 0.35f) else Slate850
    val cardBorder = if (setEntry.completed) Emerald500 else Slate800

    val prevWShort = if (setEntry.prevWeightKg == "BW" || setEntry.prevWeightKg == "0") "BW"
    else "${setEntry.prevWeightKg}kg"
    val prevUnit = if (isTimedHold) "s" else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header Row: "Set 1" on the left | "Prev: BW × 10" on the right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Set ${setEntry.setIndex}",
                style = MaterialTheme.typography.titleSmall,
                color = Slate100,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Surface(
                color = Slate900,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Slate700)
            ) {
                Text(
                    text = "Prev: $prevWShort × ${setEntry.prevReps}$prevUnit",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate300,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // 3-Column Equal Grid Row (`grid-cols-3 gap-2`): [kg input] | [reps input] | [Done button]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Column 1: kg input
            GridMetricInputField(
                value = setEntry.weightKg,
                onValueChange = onWeightChange,
                unitSuffix = "kg",
                keyboardType = KeyboardType.Text,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("input_weight_${exerciseId}_${setEntry.setIndex}")
            )

            // Column 2: reps input
            GridMetricInputField(
                value = setEntry.reps,
                onValueChange = onRepsChange,
                unitSuffix = if (isTimedHold) "sec" else "reps",
                keyboardType = KeyboardType.Number,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("input_reps_${exerciseId}_${setEntry.setIndex}")
            )

            // Column 3: Full-height Done toggle button that turns bright emerald green when checked
            Button(
                onClick = onToggleComplete,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (setEntry.completed) Emerald500 else Slate800,
                    contentColor = if (setEntry.completed) Slate950 else Slate100
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("btn_check_set_${exerciseId}_${setEntry.setIndex}")
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GridMetricInputField(
    value: String,
    onValueChange: (String) -> Unit,
    unitSuffix: String,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Slate950)
            .border(1.dp, Slate700, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                if (raw.length <= 6) onValueChange(raw)
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = Slate100,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(Emerald400),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = Slate700,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.weight(1f)
        )
        Text(
            text = unitSuffix,
            style = MaterialTheme.typography.labelSmall,
            color = Slate400,
            maxLines = 1
        )
    }
}

@Composable
private fun Step4InclineCardioCard(
    selectedDay: DayKey,
    completed: Boolean,
    saturdayReducedIncline: Boolean,
    cardioTimer: CardioTimerUiState,
    onToggleCompleted: () -> Unit,
    onToggleSaturdayIncline: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit
) {
    val activeInclineText = if (selectedDay == DayKey.SATURDAY && saturdayReducedIncline) {
        "10–12% (Saturday fatigued legs mode)"
    } else {
        "20% (drop to 10–12% on Saturday if legs are fatigued after squats)"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("step4_cardio_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) Emerald950.copy(alpha = 0.4f) else Slate900
        ),
        border = BorderStroke(1.dp, if (completed) Emerald500 else Amber500)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                    contentDescription = null,
                    tint = Amber400,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Treadmill Finisher (Tuesday, Thursday, Saturday — after weights & abs)",
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate100,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "• Duration: 10 minutes",
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald400,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• Incline: $activeInclineText",
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald400,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• Speed: 4 km/h (hands-free)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald400,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (selectedDay == DayKey.SATURDAY) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate850)
                        .clickable { onToggleSaturdayIncline() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("saturday_incline_toggle_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Drop to 10–12% incline (legs fatigued after squats)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber400,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = saturdayReducedIncline,
                        onCheckedChange = { onToggleSaturdayIncline() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Slate950,
                            checkedTrackColor = Amber500
                        )
                    )
                }
            }

            // Large 10:00 Countdown Display + Start/Pause/Reset buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate950)
                    .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = formatSecondsMmSs(cardioTimer.remainingSeconds),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = if (cardioTimer.isRunning) Amber400 else Slate100,
                    modifier = Modifier.testTag("cardio_timer_display")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleTimer,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (cardioTimer.isRunning) Amber500 else Emerald500,
                            contentColor = Slate950
                        ),
                        modifier = Modifier
                            .weight(1.6f)
                            .height(44.dp)
                            .testTag("btn_cardio_timer_start_pause")
                    ) {
                        Icon(
                            imageVector = if (cardioTimer.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (cardioTimer.isRunning) "Pause Timer" else "Start 10:00 Treadmill Timer",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onResetTimer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier
                            .weight(0.7f)
                            .height(44.dp)
                            .testTag("btn_cardio_timer_reset")
                    ) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate300,
                            maxLines = 1
                        )
                    }
                }
            }

            Button(
                onClick = onToggleCompleted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("checkbox_step4_cardio"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (completed) Emerald500 else Slate800,
                    contentColor = if (completed) Slate950 else Slate100
                )
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (completed) "Cardio Finisher Done" else "Mark Cardio Finisher Done",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SundayActiveRecoveryCard(
    dayWorkoutState: DayWorkoutState,
    onToggleSundayItem: (String) -> Unit,
    onResetDayCheckmarks: () -> Unit
) {
    val items = PreloadedProgramData.sundayRecoveryItems

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sunday_active_recovery_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, Sky400)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SelfImprovement,
                    contentDescription = null,
                    tint = Sky400,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Sunday Active Recovery Checklist",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate100,
                    fontWeight = FontWeight.Bold
                )
            }

            items.forEach { (id, label) ->
                val checked = dayWorkoutState.sundayChecklist[id] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (checked) Emerald950.copy(alpha = 0.45f) else Slate850)
                        .border(
                            1.dp,
                            if (checked) Emerald500 else Slate700,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggleSundayItem(id) }
                        .padding(12.dp)
                        .testTag("sunday_check_$id"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleSundayItem(id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Emerald500,
                            checkmarkColor = Slate950
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (checked) Emerald400 else Slate100
                    )
                }
            }

            OutlinedButton(
                onClick = onResetDayCheckmarks,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Slate700)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Slate300)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Sunday Checklist", color = Slate300)
            }
        }
    }
}
