package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BodyMetricEntry
import com.example.data.BodyProfile
import com.example.data.CalculatedMacroTargets
import com.example.data.DayKey
import com.example.data.DietCategory
import com.example.data.OverloadMilestone
import com.example.ui.AiCoachUiState
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Rose400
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressMetricsScreenContent(
    selectedDay: DayKey,
    currentDaySteps: Int,
    waterMl: Int = 1500,
    bodyProfile: BodyProfile = BodyProfile(),
    customGeminiApiKey: String = "",
    bodyMetrics: List<BodyMetricEntry>,
    overloadHistory: List<OverloadMilestone>,
    weeklyStreakDays: Int = 1,
    weeklyReviewAiState: AiCoachUiState = AiCoachUiState.Idle,
    onSaveBodyProfile: (Double, Int, Int, Boolean, Double) -> Unit = { _, _, _, _, _ -> },
    onSaveCustomGeminiApiKey: (String) -> Unit = {},
    onAskAiWeeklyReview: () -> Unit = {},
    onAdjustSteps: (Int) -> Unit,
    onSetSteps: (Int) -> Unit,
    onAdjustWaterMl: (Int) -> Unit = {},
    onAddBodyMetric: (String, Double, Double, String) -> Unit,
    onDeleteBodyMetric: (String) -> Unit,
    onRequestExportJson: () -> String,
    onImportJson: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showLogMetricDialog by remember { mutableStateOf(false) }
    var showStepsEditDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var exportedJsonCache by remember { mutableStateOf("") }

    // SAF File launchers for saving and opening .json backup files
    val createJsonDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val jsonBytes = onRequestExportJson().toByteArray(Charsets.UTF_8)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonBytes)
                }
                onShowMessage("Saved JSON backup file successfully!")
            }.onFailure {
                onShowMessage("Failed to save JSON file: ${it.localizedMessage}")
            }
        }
    }

    val openJsonDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    onImportJson(content)
                }
            }.onFailure {
                onShowMessage("Could not read JSON file: ${it.localizedMessage}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("progress_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. EDITABLE BODY PROFILE CARD (Height, Weight, Auto-Macro Recalculation & Weight Track Record)
        EditableBodyProfileCard(
            bodyProfile = bodyProfile,
            weightHistory = bodyMetrics,
            onSaveAndRecalculate = onSaveBodyProfile,
            onDeleteWeightEntry = onDeleteBodyMetric
        )

        // 0a. V-TAPER WAIST-TO-HEIGHT RATIO (WHtR) & WEEKLY CONSISTENCY STREAK CARD
        VTaperRatioAndStreakCard(
            heightCm = bodyProfile.heightCm,
            currentWaistCm = bodyMetrics.lastOrNull()?.waistCm ?: 74.9,
            weeklyStreakDays = weeklyStreakDays
        )

        // 0b. GEMINI API KEY (DIRECT PHONE MODE — NO APP CHECK REQUIRED)
        GeminiDirectApiKeyCard(
            savedApiKey = customGeminiApiKey,
            onSaveApiKey = onSaveCustomGeminiApiKey
        )

        // 1. GEMINI AI WEEKLY PROGRESS CHECK-IN
        AiWeeklyReviewCard(
            aiState = weeklyReviewAiState,
            onRequestReview = onAskAiWeeklyReview
        )

        // 2. DAILY STEP COUNTER INPUT (Goal: 8,000–10,000 steps/day)
        DailyStepCounterCard(
            selectedDay = selectedDay,
            steps = currentDaySteps,
            onAdjustSteps = onAdjustSteps,
            onOpenDirectInput = { showStepsEditDialog = true }
        )

        // 2. DAILY WATER TRACKER (Goal: 3.5L in 250ml steps)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            border = BorderStroke(1.dp, if (waterMl >= 3000) Sky400 else Slate800)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${selectedDay.fullName.uppercase()} WATER INTAKE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Sky400
                )
                Text(
                    text = String.format(Locale.US, "%.2f L / 3.50 L (%d ml)", waterMl / 1000.0, waterMl),
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate100,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { (waterMl.toFloat() / 3500f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Sky400,
                    trackColor = Slate800
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAdjustWaterMl(-250) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Slate700),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Text("-250 ml", color = Slate300, maxLines = 1)
                    }
                    Button(
                        onClick = { onAdjustWaterMl(250) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Sky500, contentColor = Slate950),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Text("+250 ml", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        // 2. SVG / CANVAS TREND LINE CHARTS (Waist at Navel & Body Weight)
        BodyMetricsTrendChartCard(
            entries = bodyMetrics,
            onOpenLogModal = { showLogMetricDialog = true }
        )

        // 3. BODY METRICS LOG HISTORY TABLE
        BodyMetricsHistoryListCard(
            entries = bodyMetrics,
            onOpenLogModal = { showLogMetricDialog = true },
            onDeleteEntry = onDeleteBodyMetric
        )

        // 4. PROGRESSIVE OVERLOAD MILESTONES
        OverloadHistoryCard(milestones = overloadHistory)

        // 5. DATA BACKUP (EXPORT JSON & IMPORT JSON)
        DataBackupExportImportCard(
            onExportClick = {
                exportedJsonCache = onRequestExportJson()
                showExportDialog = true
            },
            onImportClick = {
                showImportDialog = true
            }
        )
    }

    if (showStepsEditDialog) {
        DirectStepsInputDialog(
            initialSteps = currentDaySteps,
            onDismiss = { showStepsEditDialog = false },
            onConfirm = { newSteps ->
                onSetSteps(newSteps)
                showStepsEditDialog = false
            }
        )
    }

    if (showLogMetricDialog) {
        val latest = bodyMetrics.lastOrNull()
        LogBodyMetricDialog(
            defaultWeightKg = latest?.weightKg ?: 60.0,
            defaultWaistCm = latest?.waistCm ?: 75.0,
            onDismiss = { showLogMetricDialog = false },
            onConfirm = { dateLabel, weightKg, waistCm, notes ->
                onAddBodyMetric(dateLabel, weightKg, waistCm, notes)
                showLogMetricDialog = false
            }
        )
    }

    if (showExportDialog) {
        ExportJsonBackupDialog(
            jsonString = exportedJsonCache,
            onDismiss = { showExportDialog = false },
            onCopyClipboard = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("My Fitness Backup", exportedJsonCache))
                onShowMessage("Backup JSON copied to clipboard!")
                showExportDialog = false
            },
            onShareJson = {
                runCatching {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_SUBJECT, "My Fitness JSON Backup")
                        putExtra(Intent.EXTRA_TEXT, exportedJsonCache)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Export My Fitness JSON"))
                }
                showExportDialog = false
            },
            onSaveToFile = {
                showExportDialog = false
                val fileName = "my_fitness_backup_${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.json"
                createJsonDocLauncher.launch(fileName)
            }
        )
    }

    if (showImportDialog) {
        ImportJsonBackupDialog(
            onDismiss = { showImportDialog = false },
            onPickFile = {
                showImportDialog = false
                openJsonDocLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onConfirmJsonPaste = { pastedJson ->
                onImportJson(pastedJson)
                showImportDialog = false
            }
        )
    }
}

@Composable
private fun DailyStepCounterCard(
    selectedDay: DayKey,
    steps: Int,
    onAdjustSteps: (Int) -> Unit,
    onOpenDirectInput: () -> Unit
) {
    val minGoal = 8000
    val maxGoal = 10000
    val progress = (steps.toFloat() / maxGoal.toFloat()).coerceIn(0f, 1f)
    val hitMinGoal = steps >= minGoal

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_step_counter_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, if (hitMinGoal) Emerald500 else Slate800)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (hitMinGoal) Emerald950 else Amber950),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                            contentDescription = null,
                            tint = if (hitMinGoal) Emerald400 else Amber400,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${selectedDay.fullName.uppercase()} STEP COUNTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hitMinGoal) Emerald400 else Amber400
                        )
                        Text(
                            text = "%,d steps".format(steps),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Slate100,
                            modifier = Modifier
                                .clickable { onOpenDirectInput() }
                                .testTag("steps_count_value_text")
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenDirectInput,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate700),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_edit_steps_direct")
                ) {
                    Text(
                        text = "Set Exact",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate300
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Target: 8,000–10,000 steps/day",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400
                )
                Text(
                    text = if (steps >= maxGoal) "10k Peak Goal Crushed!"
                    else if (hitMinGoal) "In 8k–10k Fat-Burn Zone!"
                    else "${minGoal - steps} steps to 8k minimum",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hitMinGoal) Emerald400 else Amber400
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = if (hitMinGoal) Emerald500 else Amber500,
                trackColor = Slate800
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick increment buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    -500 to "-500",
                    500 to "+500",
                    1000 to "+1,000",
                    2500 to "+2,500"
                ).forEach { (delta, label) ->
                    val isPositive = delta > 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPositive) Slate850 else Slate950)
                            .border(
                                1.dp,
                                if (isPositive) Emerald500.copy(alpha = 0.4f) else Slate800,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onAdjustSteps(delta) }
                            .testTag("btn_steps_delta_$delta"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isPositive) Emerald400 else Slate300
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyMetricsTrendChartCard(
    entries: List<BodyMetricEntry>,
    onOpenLogModal: () -> Unit
) {
    val firstEntry = entries.firstOrNull()
    val latestEntry = entries.lastOrNull()
    val weightDelta = if (firstEntry != null && latestEntry != null) {
        ((latestEntry.weightKg - firstEntry.weightKg) * 10.0).toInt() / 10.0
    } else 0.0
    val waistDeltaCm = if (firstEntry != null && latestEntry != null) {
        ((latestEntry.waistCm - firstEntry.waistCm) * 10.0).toInt() / 10.0
    } else 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("body_metrics_chart_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, Slate800)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BI-WEEKLY RECOMP TREND CHARTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                    Text(
                        text = "Waist at Navel vs. Body Weight",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate100
                    )
                }

                Button(
                    onClick = onOpenLogModal,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald500,
                        contentColor = Slate950
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("btn_log_body_metric")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Check-In", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Delta Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Waist Shrinkage Summary Box
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Emerald950.copy(alpha = 0.45f))
                        .border(1.dp, Emerald500.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "WAIST AT NAVEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                    Text(
                        text = "${latestEntry?.waistCm ?: 75.0} cm (${latestEntry?.waistInches ?: 29.5}\")",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate100
                    )
                    Text(
                        text = if (waistDeltaCm <= 0) "${waistDeltaCm} cm since start" else "+${waistDeltaCm} cm",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                }

                // Body Weight Summary Box
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate850)
                        .border(1.dp, Amber500.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "BODY WEIGHT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber400
                    )
                    Text(
                        text = "${latestEntry?.weightKg ?: 60.0} kg",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate100
                    )
                    Text(
                        text = if (weightDelta <= 0) "${weightDelta} kg recomp shift" else "+${weightDelta} kg lean mass",
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber400
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Waist at Navel Trend Chart (Emerald)
            MetricSvgLineChart(
                title = "Waist at Navel Shrinkage Trend (cm)",
                values = entries.map { it.waistCm.toFloat() },
                labels = entries.map { it.dateLabel },
                unitSuffix = "cm",
                lineColor = Emerald400,
                fillColor = Emerald500
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Body Weight Trend Chart (Amber)
            MetricSvgLineChart(
                title = "Body Weight Recomp Trend (kg)",
                values = entries.map { it.weightKg.toFloat() },
                labels = entries.map { it.dateLabel },
                unitSuffix = "kg",
                lineColor = Amber400,
                fillColor = Amber500
            )
        }
    }
}

@Composable
private fun MetricSvgLineChart(
    title: String,
    values: List<Float>,
    labels: List<String>,
    unitSuffix: String,
    lineColor: Color,
    fillColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Slate950)
            .border(1.dp, Slate800, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Slate300
            )
            if (values.isNotEmpty()) {
                Text(
                    text = "Start: ${values.first()}$unitSuffix → Now: ${values.last()}$unitSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = lineColor
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (values.isEmpty()) {
            Text(
                text = "Log your first check-in to plot trend line.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val w = size.width
                val h = size.height
                val padX = 24f
                val padY = 18f
                val usableW = (w - padX * 2).coerceAtLeast(1f)
                val usableH = (h - padY * 2).coerceAtLeast(1f)

                val minVal = (values.minOrNull() ?: 0f) - 0.8f
                val maxVal = (values.maxOrNull() ?: 100f) + 0.8f
                val range = (maxVal - minVal).coerceAtLeast(1f)

                // Horizontal guide grid lines
                for (g in 0..2) {
                    val gy = padY + (usableH * g / 2f)
                    drawLine(
                        color = Slate800,
                        start = Offset(padX, gy),
                        end = Offset(w - padX, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val points = values.mapIndexed { index, v ->
                    val x = if (values.size == 1) w / 2f
                    else padX + (index.toFloat() / (values.size - 1).toFloat()) * usableW
                    val normY = 1f - ((v - minVal) / range)
                    val y = padY + normY * usableH
                    Offset(x, y)
                }

                if (points.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, h - padY)
                        lineTo(points.first().x, h - padY)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(fillColor.copy(alpha = 0.30f), Color.Transparent),
                            startY = 0f,
                            endY = h
                        )
                    )

                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Draw data point nodes
                points.forEach { pt ->
                    drawCircle(
                        color = Slate950,
                        radius = 6.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = lineColor,
                        radius = 4.dp.toPx(),
                        center = pt
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // X-axis date & value labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val indicesToShow = if (values.size <= 5) values.indices.toList()
                else listOf(0, values.size / 2, values.lastIndex).distinct()

                indicesToShow.forEach { idx ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${values[idx]}$unitSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = lineColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = labels.getOrNull(idx).orEmpty().take(10),
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyMetricsHistoryListCard(
    entries: List<BodyMetricEntry>,
    onOpenLogModal: () -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("body_metrics_history_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, Slate800)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BODY METRICS CHECK-IN LOG",
                    style = MaterialTheme.typography.labelMedium,
                    color = Emerald400
                )
                Text(
                    text = "${entries.size} entries",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                entries.asReversed().forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Slate850)
                            .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = entry.dateLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Emerald950,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${entry.waistCm} cm (${entry.waistInches}\")",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Emerald400,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Amber950,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${entry.weightKg} kg",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Amber400,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (entry.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = entry.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteEntry(entry.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete metric entry",
                                tint = Slate400,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverloadHistoryCard(
    milestones: List<OverloadMilestone>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overload_history_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, Slate800)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Amber400,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "PROGRESSIVE OVERLOAD MILESTONES",
                        style = MaterialTheme.typography.titleSmall,
                        color = Amber400,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                milestones.take(8).forEach { m ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Slate850)
                            .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = m.exerciseName,
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate100
                            )
                            Text(
                                text = "${m.dayName} • ${m.dateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Completed: ${m.achievedWeightKg} × (${m.achievedReps} reps)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                        Text(
                            text = m.recommendation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Amber400
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DataBackupExportImportCard(
    onExportClick: () -> Unit,
    onImportClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("data_backup_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "DATA BACKUP & RESTORE",
                style = MaterialTheme.typography.titleSmall,
                color = Emerald400,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onExportClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_export_json"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald500,
                        contentColor = Slate950
                    )
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onImportClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_import_json"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Amber500),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber400)
                ) {
                    Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import JSON", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DirectStepsInputDialog(
    initialSteps: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var stepsText by remember { mutableStateOf(initialSteps.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = Slate100,
        title = { Text("Enter Today's Step Count") },
        text = {
            OutlinedTextField(
                value = stepsText,
                onValueChange = { stepsText = it.filter { c -> c.isDigit() } },
                label = { Text("Steps (Target: 8,000–10,000)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Emerald400,
                    unfocusedBorderColor = Slate700,
                    focusedTextColor = Slate100,
                    unfocusedTextColor = Slate100
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(stepsText.toIntOrNull() ?: initialSteps) },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950)
            ) {
                Text("Save Steps", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Slate300) }
        }
    )
}

@Composable
private fun LogBodyMetricDialog(
    defaultWeightKg: Double,
    defaultWaistCm: Double,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Double, String) -> Unit
) {
    val todayLabel = remember { SimpleDateFormat("MMM d", Locale.US).format(Date()) }
    var dateInput by remember { mutableStateOf(todayLabel) }
    var weightInput by remember { mutableStateOf(defaultWeightKg.toString()) }
    var useInchesForInput by remember { mutableStateOf(false) }
    var waistInput by remember { mutableStateOf(defaultWaistCm.toString()) }
    var notesInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = Slate100,
        title = { Text("Log Body Weight & Waist at Navel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("Date / Week Label") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_metric_date")
                )

                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Body Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Amber400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_metric_weight")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = waistInput,
                        onValueChange = { waistInput = it },
                        label = { Text(if (useInchesForInput) "Waist at Navel (inches)" else "Waist at Navel (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Emerald400,
                            unfocusedBorderColor = Slate700,
                            focusedTextColor = Slate100,
                            unfocusedTextColor = Slate100
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_metric_waist")
                    )

                    OutlinedButton(
                        onClick = {
                            val currentVal = waistInput.toDoubleOrNull()
                            if (currentVal != null) {
                                waistInput = if (useInchesForInput) {
                                    // Convert inches -> cm
                                    String.format(Locale.US, "%.1f", currentVal * 2.54)
                                } else {
                                    // Convert cm -> inches
                                    String.format(Locale.US, "%.1f", currentVal / 2.54)
                                }
                            }
                            useInchesForInput = !useInchesForInput
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Emerald500)
                    ) {
                        Text(
                            text = if (useInchesForInput) "in → cm" else "cm → in",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                    }
                }

                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Physique / Visual Notes (Optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val wKg = weightInput.toDoubleOrNull() ?: defaultWeightKg
                    val rawWaist = waistInput.toDoubleOrNull() ?: defaultWaistCm
                    val waistCm = if (useInchesForInput) rawWaist * 2.54 else rawWaist
                    onConfirm(dateInput, wKg, waistCm, notesInput)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950),
                modifier = Modifier.testTag("btn_confirm_body_metric")
            ) {
                Text("Save Entry", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Slate300) }
        }
    )
}

@Composable
private fun ExportJsonBackupDialog(
    jsonString: String,
    onDismiss: () -> Unit,
    onCopyClipboard: () -> Unit,
    onShareJson: () -> Unit,
    onSaveToFile: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = Slate100,
        title = { Text("Export Recomp Backup JSON") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Save your complete workout sets, previous session benchmarks, macros, and body metrics:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate300
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSaveToFile,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950)
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save .json", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onShareJson,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Amber500)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Amber400, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", style = MaterialTheme.typography.labelLarge, color = Amber400)
                    }
                }

                OutlinedTextField(
                    value = jsonString.take(800) + if (jsonString.length > 800) "\n... (${jsonString.length} chars)" else "",
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 6,
                    textStyle = MaterialTheme.typography.labelSmall,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Slate700,
                        unfocusedBorderColor = Slate800,
                        focusedTextColor = Slate300,
                        unfocusedTextColor = Slate300
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onCopyClipboard,
                colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Slate950),
                modifier = Modifier.testTag("btn_copy_export_json")
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy JSON", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Slate300) }
        }
    )
}

@Composable
private fun ImportJsonBackupDialog(
    onDismiss: () -> Unit,
    onPickFile: () -> Unit,
    onConfirmJsonPaste: (String) -> Unit
) {
    val context = LocalContext.current
    var pastedJson by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Slate900,
        titleContentColor = Slate100,
        title = { Text("Import Recomp Backup JSON") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPickFile,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Slate950)
                    ) {
                        Icon(imageVector = Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick .json", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                            if (!clipText.isNullOrBlank()) {
                                pastedJson = clipText
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("btn_paste_clipboard_json"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Emerald500)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, tint = Emerald400, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Paste Clip", style = MaterialTheme.typography.labelLarge, color = Emerald400, maxLines = 1)
                    }
                }

                Text(
                    text = "Or paste your exported JSON text directly below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )

                OutlinedTextField(
                    value = pastedJson,
                    onValueChange = { pastedJson = it },
                    placeholder = { Text("Paste exported JSON here...") },
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .testTag("input_import_json_paste")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmJsonPaste(pastedJson) },
                enabled = pastedJson.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950),
                modifier = Modifier.testTag("btn_confirm_import_json")
            ) {
                Text("Restore JSON", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Slate300) }
        }
    )
}

@Composable
private fun EditableBodyProfileCard(
    bodyProfile: BodyProfile,
    weightHistory: List<BodyMetricEntry> = emptyList(),
    onSaveAndRecalculate: (Double, Int, Int, Boolean, Double) -> Unit,
    onDeleteWeightEntry: (String) -> Unit = {}
) {
    var useCm by remember(bodyProfile) { mutableStateOf(bodyProfile.useCmForHeight) }
    var feetInput by remember(bodyProfile) { mutableStateOf(bodyProfile.heightFeet.toString()) }
    var inchesInput by remember(bodyProfile) { mutableStateOf(bodyProfile.heightInches.toString()) }
    var cmInput by remember(bodyProfile) { mutableStateOf(bodyProfile.heightCm.toInt().toString()) }
    var weightInput by remember(bodyProfile.currentWeightKg) {
        mutableStateOf(bodyProfile.currentWeightKg.toString())
    }

    val previewWeight = weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg
    val previewMacros = remember(previewWeight) {
        CalculatedMacroTargets.fromWeightAndCategory(previewWeight, DietCategory.NON_VEG)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("body_profile_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.5.dp, Emerald500)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .background(Emerald950),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "BODY PROFILE & WEIGHT TRACK RECORD",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                        Text(
                            text = "Editable Height & Weight",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate100,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = {
                        if (!useCm) {
                            val ft = feetInput.toIntOrNull() ?: 5
                            val inc = inchesInput.toIntOrNull() ?: 5
                            val totalCm = kotlin.math.round((ft * 12 + inc) * 2.54).toInt()
                            cmInput = totalCm.toString()
                            useCm = true
                        } else {
                            val cmVal = cmInput.toDoubleOrNull() ?: 165.0
                            val totalIn = kotlin.math.round(cmVal / 2.54).toInt()
                            feetInput = (totalIn / 12).toString()
                            inchesInput = (totalIn % 12).toString()
                            useCm = false
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate700),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("btn_toggle_height_unit")
                ) {
                    Text(
                        text = if (useCm) "Use ft / in" else "Use cm",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                }
            }

            // Target Body Fat Badge
            Surface(
                color = Slate850,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Slate700),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Target Body Fat:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )
                    Text(
                        text = bodyProfile.targetBodyFatLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Emerald400,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Height Input Row (either Feet + Inches or Centimeters)
            if (useCm) {
                OutlinedTextField(
                    value = cmInput,
                    onValueChange = { cmInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Height (cm) — Default: 165 cm") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald400,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_profile_height_cm")
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = feetInput,
                        onValueChange = { feetInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Height (Feet)") },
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
                            .testTag("input_profile_height_ft")
                    )

                    OutlinedTextField(
                        value = inchesInput,
                        onValueChange = { inchesInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Height (Inches)") },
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
                            .testTag("input_profile_height_in")
                    )
                }
            }

            // Current Weight (kg) Input + Quick -0.5 / +0.5 kg step buttons
            OutlinedTextField(
                value = weightInput,
                onValueChange = { weightInput = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Current Weight (kg) — Default: 60.0 kg") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amber400,
                    unfocusedBorderColor = Slate700,
                    focusedTextColor = Slate100,
                    unfocusedTextColor = Slate100
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_profile_weight_kg")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val nextW = ((weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg) - 0.5)
                            .coerceAtLeast(35.0)
                        weightInput = String.format(Locale.US, "%.1f", nextW)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate700),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Text("-0.5 kg", color = Slate300, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = {
                        val nextW = ((weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg) + 0.5)
                            .coerceAtMost(180.0)
                        weightInput = String.format(Locale.US, "%.1f", nextW)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate700),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Text("+0.5 kg", color = Emerald400, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Live Recalculated Macro Targets Box
            Surface(
                color = Emerald950.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "AUTO-RECALCULATED RECOMP TARGETS (${String.format(Locale.US, "%.1f", previewWeight)} KG):",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400
                    )
                    Text(
                        text = "• Daily Protein (2.0g × kg): ${previewMacros.targetProteinGrams}g protein",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate100,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Training Days (~26–27 kcal × kg): ${previewMacros.targetKcalMin}–${previewMacros.targetKcalMax} kcal (~${previewMacros.targetKcalMid} kcal)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate300
                    )
                    Text(
                        text = "• Sunday Rest Day: ~${previewMacros.restDayKcalMid} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate300
                    )
                }
            }

            Button(
                onClick = {
                    val parsedWeight = weightInput.toDoubleOrNull() ?: bodyProfile.currentWeightKg
                    if (useCm) {
                        val cmVal = (cmInput.toDoubleOrNull() ?: 165.0).coerceIn(120.0, 230.0)
                        val totalIn = kotlin.math.round(cmVal / 2.54).toInt()
                        val ft = totalIn / 12
                        val inc = totalIn % 12
                        onSaveAndRecalculate(cmVal, ft, inc, true, parsedWeight)
                    } else {
                        val ft = (feetInput.toIntOrNull() ?: 5).coerceIn(3, 7)
                        val inc = (inchesInput.toIntOrNull() ?: 5).coerceIn(0, 11)
                        val cmVal = kotlin.math.round((ft * 12 + inc) * 2.54 * 10.0) / 10.0
                        onSaveAndRecalculate(cmVal, ft, inc, false, parsedWeight)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald500,
                    contentColor = Slate950
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_save_body_profile")
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save & Log Weight Track Record",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Inline Weight Track Record & Macro History inside the Body Profile card
            if (weightHistory.isNotEmpty()) {
                val baselineWeight = weightHistory.first().weightKg
                Surface(
                    color = Slate950,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate800),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inline_weight_track_record")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "WEIGHT TRACK RECORD (${weightHistory.size} LOGS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Amber400,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Start: ${baselineWeight} kg → Now: ${bodyProfile.currentWeightKg} kg",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald400
                            )
                        }

                        weightHistory.takeLast(6).reversed().forEach { entry ->
                            val entryMacros = CalculatedMacroTargets.fromWeightAndCategory(
                                entry.weightKg,
                                DietCategory.NON_VEG
                            )
                            val delta = entry.weightKg - baselineWeight
                            val deltaLabel = when {
                                delta > 0.04 -> String.format(Locale.US, "+%.1f kg", delta)
                                delta < -0.04 -> String.format(Locale.US, "%.1f kg", delta)
                                else -> "0.0 kg"
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Slate900)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.dateLabel}  •  ${entry.weightKg} kg ($deltaLabel)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate100,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Target at ${entry.weightKg} kg: ${entryMacros.targetProteinGrams}g Protein • ~${entryMacros.targetKcalMid} kcal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400
                                    )
                                }

                                if (weightHistory.size > 1) {
                                    IconButton(
                                        onClick = { onDeleteWeightEntry(entry.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete weight log",
                                            tint = Slate400,
                                            modifier = Modifier.size(16.dp)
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
}

@Composable
private fun AiWeeklyReviewCard(
    aiState: AiCoachUiState,
    onRequestReview: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_review_ai_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.5.dp, Sky400)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI WEEKLY REVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = Sky400
                    )
                    Text(
                        text = "Overload & Fat-Loss Check-In",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate100,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = onRequestReview,
                enabled = aiState !is AiCoachUiState.Loading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Sky500,
                    contentColor = Slate950
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_ai_weekly_review")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (aiState is AiCoachUiState.Loading) "Analyzing Weekly Recomp Data..." else "Get AI Weekly Review",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (aiState !is AiCoachUiState.Idle) {
                Surface(
                    color = Slate950,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Sky400.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_review_ai_response_box")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (aiState) {
                            is AiCoachUiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        color = Sky400,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Reviewing your sets, waist trend, and daily steps...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate300
                                    )
                                }
                            }
                            is AiCoachUiState.Streaming -> {
                                Text(
                                    text = aiState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate100
                                )
                            }
                            is AiCoachUiState.Success -> {
                                Text(
                                    text = aiState.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate100
                                )
                            }
                            is AiCoachUiState.Error -> {
                                Text(
                                    text = aiState.message,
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

@Composable
private fun GeminiDirectApiKeyCard(
    savedApiKey: String,
    onSaveApiKey: (String) -> Unit
) {
    val buildConfigHasKey = remember {
        runCatching {
            val k = com.example.BuildConfig.GEMINI_API_KEY.trim()
            k.length >= 16 && !k.uppercase().contains("PLACEHOLDER") && !k.uppercase().contains("DEFAULT_VALUE")
        }.getOrDefault(false)
    }
    var keyInput by remember(savedApiKey) { mutableStateOf(savedApiKey) }
    val isDirectKeyConfigured = savedApiKey.trim().length >= 16 || buildConfigHasKey
    var expanded by remember(isDirectKeyConfigured) { mutableStateOf(!isDirectKeyConfigured) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gemini_direct_api_key_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.dp, if (isDirectKeyConfigured) Emerald500 else Amber500)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GEMINI API KEY (DIRECT PHONE MODE)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDirectKeyConfigured) Emerald400 else Amber400
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isDirectKeyConfigured) {
                            "Direct Gemini Key Active (No App Check Needed)"
                        } else {
                            "Tap to Add Personal Gemini API Key"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = Slate100,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("btn_toggle_gemini_key_card")
                ) {
                    Text(
                        text = if (expanded) "Hide" else "Configure",
                        color = Sky400,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (expanded) {
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Personal Gemini API Key (AIza...)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald500,
                        unfocusedBorderColor = Slate700,
                        focusedTextColor = Slate100,
                        unfocusedTextColor = Slate100,
                        focusedContainerColor = Slate950,
                        unfocusedContainerColor = Slate950
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_custom_gemini_api_key")
                )

                Button(
                    onClick = {
                        onSaveApiKey(keyInput.trim())
                        if (keyInput.trim().length >= 16) {
                            expanded = false
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald500,
                        contentColor = Slate950
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("btn_save_custom_gemini_api_key")
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Gemini Key on Phone",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VTaperRatioAndStreakCard(
    heightCm: Double,
    currentWaistCm: Double,
    weeklyStreakDays: Int
) {
    val whtr = com.example.data.VTaperAnalytics.calculateWhtr(currentWaistCm, heightCm)
    val targetWaistCm = com.example.data.VTaperAnalytics.targetShredWaistCm(heightCm)
    val zoneLabel = com.example.data.VTaperAnalytics.whtrZoneLabel(whtr)
    val cmToShredGoal = kotlin.math.round((currentWaistCm - targetWaistCm).coerceAtLeast(0.0) * 10.0) / 10.0
    val isInShredZone = whtr <= 0.440

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vtaper_whtr_streak_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        border = BorderStroke(1.5.dp, if (isInShredZone) Emerald500 else Amber500.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "V-TAPER WAIST-TO-HEIGHT RATIO (WHtR)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isInShredZone) Emerald400 else Amber400
                    )
                    Text(
                        text = "Ratio: ${String.format(Locale.US, "%.3f", whtr)} (Target ≤ 0.440)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate100,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = Emerald950,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Emerald500)
                ) {
                    Text(
                        text = "🔥 $weeklyStreakDays/7 Days Active",
                        style = MaterialTheme.typography.labelMedium,
                        color = Emerald400,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = "Status: $zoneLabel",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isInShredZone) Emerald400 else Amber400,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Slate950,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate800),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "CURRENT NAVEL WAIST",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                        Text(
                            text = "${currentWaistCm} cm",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate100,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "At ${heightCm.toInt()} cm height",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                }

                Surface(
                    color = Emerald950.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "10–12% SHRED TARGET",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald400
                        )
                        Text(
                            text = "≤ ${targetWaistCm} cm",
                            style = MaterialTheme.typography.titleMedium,
                            color = Emerald400,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (cmToShredGoal <= 0.0) "Goal Reached! ✓" else "-${cmToShredGoal} cm to target",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate100
                        )
                    }
                }
            }
        }
    }
}

