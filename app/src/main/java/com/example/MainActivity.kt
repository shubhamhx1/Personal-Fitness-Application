package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DayDietState
import com.example.data.PreloadedProgramData
import com.example.ui.MainTab
import com.example.ui.RecompUiState
import com.example.ui.RecompViewModel
import com.example.ui.components.CleanSingleColumnHeader
import com.example.ui.components.DayOfWeekSwitcherBar
import com.example.ui.components.StatusToastBanner
import com.example.ui.components.TopStickyRestTimerBar
import com.example.ui.screens.DietMacroScreenContent
import com.example.ui.screens.ProgressMetricsScreenContent
import com.example.ui.screens.WorkoutScreenContent
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald950
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val viewModel: RecompViewModel = viewModel(
                    factory = RecompViewModel.provideFactory(context)
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                MyFitnessAppShell(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun MyFitnessAppShell(
    uiState: RecompUiState,
    viewModel: RecompViewModel
) {
    val context = LocalContext.current
    val isAnyTimerRunning = uiState.restTimer.isRunning || uiState.cardioTimer.isRunning

    // Keep phone screen awake while rest timer or 10:00 cardio timer is actively counting down
    androidx.compose.runtime.DisposableEffect(isAnyTimerRunning) {
        val window = (context as? android.app.Activity)?.window
        if (isAnyTimerRunning) {
            window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler(enabled = uiState.currentTab != MainTab.WORKOUT) {
        viewModel.selectTab(MainTab.WORKOUT)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950),
        containerColor = Slate950,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            // Sleek, compact 56dp sticky header bar padded safely below the phone status/notification bar & camera cutout
            val topHeaderBg = if (uiState.restTimer.alertTriggered) Emerald950 else Slate900
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topHeaderBg)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                TopStickyRestTimerBar(
                    restTimer = uiState.restTimer,
                    onStart90s = { viewModel.startRestTimer(90, "90s Rest") },
                    onStart60s = { viewModel.startRestTimer(60, "60s Rest") },
                    onStopReset = { viewModel.stopAndResetRestTimer() },
                    onTogglePauseResume = { viewModel.togglePauseResumeRestTimer() },
                    modifier = Modifier.widthIn(max = 440.dp)
                )
            }
        },
        bottomBar = {
            // Clean 3-Tab Bottom Navigation Bar (Workout, Diet, Stats) padded safely above system navigation bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate900)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                RecompBottomNavBar(
                    currentTab = uiState.currentTab,
                    onSelectTab = { viewModel.selectTab(it) },
                    modifier = Modifier.widthIn(max = 440.dp)
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading || uiState.payload == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Emerald500)
            }
        } else {
            val payload = uiState.payload
            val selectedDay = uiState.selectedDay
            val latestBodyMetric = payload.bodyMetrics.lastOrNull()
            val dayWorkoutState = payload.workoutStates[selectedDay.name]
                ?: PreloadedProgramData.buildInitialDayWorkoutState(selectedDay)
            val dayDietState = payload.dietStates[selectedDay.name]
                ?: DayDietState(day = selectedDay)
            val currentDaySteps = payload.dailyStepsByDay[selectedDay.name] ?: 8000

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .testTag("main_lazy_column"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 96.dp // pb-24 so last card is never hidden behind bottom bar
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "toast_banner") {
                        StatusToastBanner(
                            message = uiState.statusBannerMessage,
                            onDismiss = { viewModel.clearBannerMessage() }
                        )
                    }

                    item(key = "clean_header") {
                        val weeklyStreakDays = com.example.data.VTaperAnalytics.calculateWeeklyConsistencyDays(payload)
                        CleanSingleColumnHeader(
                            selectedDay = selectedDay,
                            todayDay = uiState.todayDayKey,
                            currentWeightKg = payload.bodyProfile.currentWeightKg,
                            currentWaistCm = latestBodyMetric?.waistCm ?: 74.9,
                            currentHeightLabel = payload.bodyProfile.formattedHeightShort,
                            bodyProfile = payload.bodyProfile,
                            recentWeightEntries = payload.bodyMetrics,
                            weeklyStreakDays = weeklyStreakDays,
                            onSaveBodyProfile = { hCm, hFt, hIn, useCm, weightKg ->
                                viewModel.saveBodyProfileAndRecalculate(hCm, hFt, hIn, useCm, weightKg)
                            }
                        )
                    }

                    item(key = "day_switcher") {
                        DayOfWeekSwitcherBar(
                            selectedDay = selectedDay,
                            todayDay = uiState.todayDayKey,
                            onSelectDay = { viewModel.selectDay(it) }
                        )
                    }

                    item(key = "active_tab_content_${uiState.currentTab.name}") {
                        when (uiState.currentTab) {
                            MainTab.WORKOUT -> {
                                WorkoutScreenContent(
                                    selectedDay = selectedDay,
                                    dayWorkoutState = dayWorkoutState,
                                    cardioTimer = uiState.cardioTimer,
                                    exerciseAiStates = uiState.exerciseAiStates,
                                    onToggleWarmUp = { viewModel.toggleWarmUpCompleted() },
                                    onUpdateSet = { exId, setIdx, w, r ->
                                        viewModel.updateSetWeightOrReps(exId, setIdx, w, r)
                                    },
                                    onToggleSetCompleted = { ex, setIdx ->
                                        viewModel.toggleSetCompleted(ex, setIdx)
                                    },
                                    onApplyOverloadIncrement = { ex, incKg ->
                                        viewModel.applyProgressiveOverloadIncrement(ex, incKg)
                                    },
                                    onAskAiExercise = { ex ->
                                        viewModel.askAiExerciseHelper(ex)
                                    },
                                    onDismissAiExercise = { exId ->
                                        viewModel.dismissExerciseAiHelper(exId)
                                    },
                                    onToggleCardioTimer = { viewModel.startOrPauseCardioTimer() },
                                    onResetCardioTimer = { viewModel.resetCardioTimer() },
                                    onToggleCardioCompleted = { viewModel.toggleCardioCompleted() },
                                    onToggleSaturdayIncline = { viewModel.toggleSaturdayReducedIncline() },
                                    onToggleSundayItem = { itemId ->
                                        viewModel.toggleSundayChecklistItem(itemId)
                                    },
                                    onSaveSessionOverload = {
                                        viewModel.commitSessionToHistoryForNextWeek()
                                    },
                                    onResetDayCheckmarks = {
                                        viewModel.resetDayCheckmarks()
                                    }
                                )
                            }

                            MainTab.DIET -> {
                                DietMacroScreenContent(
                                    selectedDay = selectedDay,
                                    dietCategoryOverride = uiState.dietCategoryOverride,
                                    dayDietState = dayDietState,
                                    bodyProfile = payload.bodyProfile,
                                    dietAiState = uiState.dietAiState,
                                    onSelectCategoryOverride = { viewModel.setDietCategoryOverride(it) },
                                    onTogglePresetMeal = { viewModel.togglePresetMealCompleted(it) },
                                    onAddCustomMeal = { title, kcal, prot, swap ->
                                        viewModel.addCustomMeal(title, kcal, prot, swap)
                                    },
                                    onToggleCustomMeal = { viewModel.toggleCustomMealCompleted(it) },
                                    onRemoveCustomMeal = { viewModel.removeCustomMeal(it) },
                                    onSetCookingOilTsp = { viewModel.setCookingOilTsp(it) },
                                    onAdjustWaterMl = { viewModel.adjustWaterMl(it) },
                                    onSetWaterMl = { viewModel.setWaterMl(it) },
                                    onRestoreSwappedMeal = { viewModel.restoreSwappedPresetMeal(it) },
                                    onAskAiMealSwap = { mealText, consumedKcal, consumedProt ->
                                        viewModel.askAiSmartMealSwap(mealText, consumedKcal, consumedProt)
                                    }
                                )
                            }

                            MainTab.STATS -> {
                                val weeklyStreakDays = com.example.data.VTaperAnalytics.calculateWeeklyConsistencyDays(payload)
                                ProgressMetricsScreenContent(
                                    selectedDay = selectedDay,
                                    currentDaySteps = currentDaySteps,
                                    waterMl = dayDietState.waterMl,
                                    bodyProfile = payload.bodyProfile,
                                    customGeminiApiKey = payload.customGeminiApiKey,
                                    bodyMetrics = payload.bodyMetrics,
                                    overloadHistory = payload.overloadHistory,
                                    weeklyStreakDays = weeklyStreakDays,
                                    weeklyReviewAiState = uiState.weeklyReviewAiState,
                                    onSaveBodyProfile = { hCm, hFt, hIn, useCm, weightKg ->
                                        viewModel.saveBodyProfileAndRecalculate(hCm, hFt, hIn, useCm, weightKg)
                                    },
                                    onSaveCustomGeminiApiKey = { rawKey ->
                                        viewModel.saveCustomGeminiApiKey(rawKey)
                                    },
                                    onAskAiWeeklyReview = { viewModel.askAiWeeklyReview() },
                                    onAdjustSteps = { viewModel.adjustDailySteps(it) },
                                    onSetSteps = { viewModel.updateDailySteps(it) },
                                    onAdjustWaterMl = { viewModel.adjustWaterMl(it) },
                                    onAddBodyMetric = { dateLbl, wKg, waistCm, notes ->
                                        viewModel.addBodyMetricEntry(dateLbl, wKg, waistCm, notes)
                                    },
                                    onDeleteBodyMetric = { viewModel.deleteBodyMetricEntry(it) },
                                    onRequestExportJson = { viewModel.getExportJsonString() },
                                    onImportJson = { raw -> viewModel.importBackupJson(raw) },
                                    onShowMessage = { msg -> viewModel.showBannerMessage(msg) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecompBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = Slate900,
        contentColor = Slate100,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.testTag("bottom_navigation_bar")
    ) {
        MainTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = getTabIcon(tab, selected),
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Emerald400,
                    selectedTextColor = Emerald400,
                    indicatorColor = Emerald950,
                    unselectedIconColor = Slate400,
                    unselectedTextColor = Slate400
                ),
                modifier = Modifier.testTag("nav_tab_${tab.route}")
            )
        }
    }
}

private fun getTabIcon(tab: MainTab, selected: Boolean): ImageVector {
    return when (tab) {
        MainTab.WORKOUT -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
        MainTab.DIET -> if (selected) Icons.Filled.RestaurantMenu else Icons.Outlined.RestaurantMenu
        MainTab.STATS -> if (selected) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Outlined.TrendingUp
    }
}
