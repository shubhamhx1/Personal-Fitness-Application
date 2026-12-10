<p align="center">
  <img src="docs/my_fitness_banner.jpg" alt="My Fitness — Strength, Macros, Recomposition & AI Coach" width="100%" />
</p>

<h1 align="center">My Fitness</h1>

<p align="center">
  <strong>Android Strength, Body Recomposition, Macro Nutrition &amp; Gemini AI Coach App</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%E2%80%9336)-3B82F6?style=for-the-badge&logo=android&logoColor=white" alt="Platform Android" />
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-06B6D4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Database-Room%20SQLite-F59E0B?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room Database" />
  <img src="https://img.shields.io/badge/AI-Gemini%20%2F%20Firebase%20AI-2563EB?style=for-the-badge&logo=google&logoColor=white" alt="Gemini AI" />
</p>

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Weekly Training Split](#weekly-training-split)
- [Auto-Switching Nutrition Engine](#auto-switching-nutrition-engine)
- [Design System](#design-system)
- [Architecture & Project Structure](#architecture--project-structure)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [AI Coach Configuration](#ai-coach-configuration)
- [Building & Testing](#building--testing)

---

## Overview

**My Fitness** is a native Android application built with **Kotlin** and **Jetpack Compose (Material 3)** for structured hypertrophy training, progressive overload logging, dynamic macro tracking, and V-Taper body recomposition analytics.

Designed with an offline-first **Room** database, a high-contrast **Carbon Obsidian** dark interface, and integrated **Gemini AI** coaching, the app streamlines gym execution with zero clutter—keeping timers, overload targets, nutrition compliance, and body metrics one tap away.

---

## Key Features

### 1. Workout & Progressive Overload Engine
- **Smart Focus Mode (`NEXT UP` & Auto-Collapse):** Automatically highlights your next incomplete exercise and collapses finished movements into sleek one-line summary cards to eliminate mid-workout scrolling.
- **One-Tap Progressive Overload (`+1 kg` / `+2 kg`):** Tracks previous session numbers (`Prev: weight × reps`) and detects when you hit top target reps across all sets, surfacing instant `+1 kg` / `+2 kg` increment chips to auto-fill your working sets.
- **Sticky 56dp Rest Timer (`90s` / `60s`):** Always accessible at the top of the screen with Pause/Resume, Reset, haptic + audio completion cue, and `FLAG_KEEP_SCREEN_ON` wake-lock while running.
- **Incline Treadmill Finisher Timer:** Dedicated `10:00` countdown timer on **Tuesday, Thursday, and Saturday** (`20% Incline • 4 km/h • Hands-Free`), including a Saturday fatigue toggle (`10–12% Incline` post-squats).
- **Per-Exercise AI Coach:** Tap the sparkle action on any exercise for instant form cues or machine/dumbbell equipment swaps.

### 2. Auto-Switching Diet & Macro Tracker
- **Dynamic Weight-Based Targets:** Automatically recalculates daily protein (`2.0 g/kg`) and calorie targets (`26–27 kcal/kg` training days, `23.5 kcal/kg` rest days) whenever you update your body weight.
- **Day-Aware Meal Plans:** Automatically switches between **Non-Veg (Tue–Fri)**, **Pure Veg (Mon & Sat)**, and **Sunday Active Recovery** meal presets, with manual override pills when plans change.
- **Compliance Trackers:** Built-in **Cooking Oil Cap (`0–2 tsp/day`)** counter, **3.5L Hydration Tracker** (`+250 ml` / `+500 ml` quick buttons), and custom meal logger with optional preset meal swap.
- **Gemini AI Smart Meal Swap + One-Tap Logging:** Enter any off-plan meal to get macro estimates and remaining-day adjustments, then tap **Log This Meal & Update Today's Macros** to save it straight into your daily totals.

### 3. Body Metrics, V-Taper Analytics & Backup
- **Editable Body Profile (`ft/in` or `cm` & `kg`):** Update height and body weight from the top header or Stats tab to automatically record weight history and refresh macro targets.
- **V-Taper WHtR & Consistency Streak:** Live **Waist-to-Height Ratio (WHtR)** badge (`< 0.46` V-Taper lean zone) and 7-day weekly consistency streak indicator.
- **Interactive Trend Chart:** Custom Jetpack Compose `Canvas` chart plotting body weight (`kg`) and waist (`cm`) history over time.
- **Offline JSON Backup & Restore:** Export your entire workout history, overload logs, diet records, and body metrics to a `.json` file and restore on any device.

---

## Weekly Training Split

| Day | Focus | Exercises | Cardio Finisher |
| :--- | :--- | :--- | :--- |
| **Monday** | **Lats & Biceps** | Wide-Grip Lat Pulldowns • Seated Cable Rows • Straight-Arm Cable Pulldowns • Face Pulls • EZ-Bar / Barbell Bicep Curls • Hammer Curls | — |
| **Tuesday** | **Chest, Triceps & Abs** | Incline Dumbbell Press • Flat Barbell / Machine Chest Press • High-to-Low Cable Chest Flyes • Tricep Rope Pushdowns • Overhead Dumbbell Tricep Extension • Hanging / Lying Leg Raises | 10 min • 20% Incline • 4 km/h (Hands-Free) |
| **Wednesday** | **Shoulders & Minimal Legs** | Seated Dumbbell Shoulder Press • Dumbbell Lateral Raises • Cable / Plate Front Raises • Reverse Pec-Deck Flyes • Leg Press • Seated / Lying Leg Curls • Standing Calf Raises | — |
| **Thursday** | **Lats, Biceps & Abs** | Pull-Ups (or Assisted) • Single-Arm Dumbbell Rows • Close-Grip Lat Pulldowns • Incline Dumbbell Bicep Curls • Cable / Concentration Curls • Planks | 10 min • 20% Incline • 4 km/h (Hands-Free) |
| **Friday** | **Chest, Triceps & Abs** | Incline Barbell / Smith Machine Press • Pec-Deck Machine Flyes • Incline Dumbbell Flyes (or Push-Ups) • Bench / Assisted Dips • Single-Arm Cable Tricep Kickbacks • Cable Crunches | — |
| **Saturday** | **Full Legs & Shoulder Pump** | Barbell / Goblet Squats • Romanian Deadlifts • Walking Lunges • Leg Extensions • Seated / Lying Leg Curls • Seated Calf Raises • Cable Lateral Raises • Dumbbell Shrugs | 10 min • 20% Incline (or 10–12% if fatigued) • 4 km/h |
| **Sunday** | **Active Recovery** | 8,000–10,000 outdoor steps • 3.0–3.5L hydration • 7–8h sleep • Zero heavy lifting | Active Recovery Walk |

---

## Auto-Switching Nutrition Engine

| Mode | Active Days | Macro Strategy | Key Rules |
| :--- | :--- | :--- | :--- |
| **Non-Veg Recomp** | Tue, Wed, Thu, Fri | `~26–27 kcal/kg` • `2.0 g/kg` protein | Lean chicken breast, egg whites, whey, measured carbs, max 2 tsp oil/day |
| **Pure Veg Recomp** | Mon, Sat | `~26–27 kcal/kg` • `2.0 g/kg` protein | Strictly zero meat/eggs; paneer, soya chunks, whey, dal, curd/Greek yogurt |
| **Sunday Rest Day** | Sun | `~23.5 kcal/kg` • `2.0 g/kg` protein | Lower carbs for recovery deficit while keeping protein elevated |

---

## Design System

Built for effortless readability under bright gym lighting with high-contrast typography and a refined dark palette:

| Role | Color Name | Hex | Usage |
| :--- | :--- | :--- | :--- |
| **Background** | Carbon Obsidian | `#0A0D12` | App canvas & scaffold surface |
| **Surface** | Gunmetal Graphite | `#121722` / `#1A2232` | Cards, sticky timer bar, navigation bar |
| **Primary Accent** | Executive Sapphire | `#3B82F6` / `#7CC4FA` | Active tabs, `NEXT UP` highlight, progress bars |
| **Secondary Accent** | Brushed Champagne Gold | `#F59E0B` / `#FCD34D` | Timers, calorie gauges, overload milestones |
| **Tertiary Accent** | Crisp Aqua Teal | `#06B6D4` / `#67E8F9` | Hydration tracker & AI Coach highlights |
| **Primary Text** | Pure / Cool White | `#FFFFFF` / `#E5ECF6` | Headlines, exercise titles, metric values |

**Typography:**
- **Display & Headings:** `Space Grotesk` (Bold)
- **Body & UI Labels:** `Plus Jakarta Sans` (Medium / SemiBold / Bold)
- **Timers, Weights & Metrics:** `JetBrains Mono` (Bold tabular readability)

---

## Architecture & Project Structure

The app follows **MVVM (Model-View-ViewModel)** with unidirectional state flow (`StateFlow` + `collectAsStateWithLifecycle`) and offline-first Room persistence serialized via Moshi.

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(Workout • Diet • Stats)"] -->|User Intents| VM["RecompViewModel\n(StateFlow + Timers)"]
    VM -->|Read / Save Snapshot| REPO["RecompRepository"]
    REPO -->|SQLite KV Store| ROOM["Room Database\n(Moshi JSON)"]
    VM -->|Streaming Prompts| AI["AiCoachService\n(Gemini Direct / Firebase AI)"]
```

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt                  # Edge-to-edge host, 3-tab Scaffold & screen wake-lock
│       │   │   ├── AppCheckHelper.kt                # Firebase App Check initialization
│       │   │   ├── data/
│       │   │   │   ├── PreloadedProgramData.kt      # 6-day workout split & auto-switching meal presets
│       │   │   │   ├── RecompModels.kt              # Domain models, macro formulas & WHtR analytics
│       │   │   │   ├── RecompDatabase.kt            # Room database & DAO
│       │   │   │   └── RecompRepository.kt          # Snapshot persistence, schema sync & JSON backup
│       │   │   └── ui/
│       │   │       ├── RecompViewModel.kt           # UI state, timers, overload logic & AI orchestration
│       │   │       ├── AiCoachService.kt            # Streaming Gemini client (Direct API + Firebase AI)
│       │   │       ├── components/
│       │   │       │   └── HeaderAndRestPill.kt     # Sticky rest bar, header, profile editor & day picker
│       │   │       ├── screens/
│       │   │       │   ├── WorkoutScreen.kt         # Exercise cards, +1/+2 kg overload & treadmill timer
│       │   │       │   ├── DietMacroScreen.kt       # Macro gauges, meal checklist, oil/water & AI swap
│       │   │       │   └── ProgressMetricsScreen.kt # WHtR/streak, trend chart, AI review & JSON backup
│       │   │       └── theme/
│       │   │           ├── Color.kt                 # Carbon Obsidian / Sapphire / Champagne palette
│       │   │           ├── Theme.kt                 # Material 3 dark color scheme
│       │   │           └── Type.kt                  # Space Grotesk, Plus Jakarta Sans & JetBrains Mono
│       │   └── res/
│       │       ├── drawable/                        # Adaptive launcher icon assets
│       │       ├── font/                            # Bundled TTF font families
│       │       ├── mipmap-*/                        # Adaptive launcher icon configs
│       │       └── values/                          # App name & Material theme resources
│       └── test/java/com/example/
│           └── ExampleRobolectricTest.kt            # Unit tests for ViewModel, macros, overload & AI
├── docs/
│   └── my_fitness_banner.jpg                        # GitHub repository banner
├── gradle/
│   └── libs.versions.toml                           # Version catalog
├── .env.example                                     # Gemini API key template
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Tech Stack

| Category | Library / Tool |
| :--- | :--- |
| **Language** | Kotlin `2.4.21` |
| **UI Framework** | Jetpack Compose (`Compose BOM 2024.09.00`), Material 3, Material Icons Extended |
| **Lifecycle & State** | AndroidX Lifecycle ViewModel Compose & Runtime Compose `2.8.7`, Kotlin Coroutines `1.10.2` |
| **Local Storage** | Room `2.7.0` (with KSP `2.3.14`), Moshi `1.15.2` |
| **AI Integration** | Google Gemini REST API (Direct Mode) + Firebase AI Logic (`Firebase BOM 35.1.0`) |
| **Build & Config** | Android Gradle Plugin `9.1.1`, Secrets Gradle Plugin `2.0.1`, Compile/Target SDK `36`, Min SDK `24` |
| **Testing** | JUnit 4, Robolectric `4.16.1`, Coroutines Test `1.10.2` |

---

## Getting Started

### Prerequisites
- **Android Studio** (Meerkat / Narwhal or newer)
- **JDK 11+**
- **Android SDK 36** (minimum device API 24 / Android 7.0+)

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/my-fitness.git
   cd my-fitness
   ```
2. Open the project in Android Studio and allow Gradle to sync.
3. Run on a physical device or emulator:
   ```bash
   ./gradlew assembleDebug
   ```

---

## AI Coach Configuration

All workout, macro, hydration, and analytics features work **100% offline**. To enable the **Gemini AI Coach** (Exercise Helper, Smart Meal Swap, and Weekly Review), configure either option below:

### Option A: Direct Gemini API Key (Recommended for Standalone Phone Builds)
1. Get a free API key from [Google AI Studio](https://aistudio.google.com/apikey).
2. Either:
   - **In-App (No Rebuild Required):** Open the **Stats** tab → **AI Coach API Key** card → paste your key and tap **Save**.
   - **Build-Time (`.env`):** Copy `.env.example` to `.env` in the project root (git-ignored) and set:
     ```env
     GEMINI_API_KEY=your_gemini_api_key_here
     ```

### Option B: Firebase AI Logic
If no custom API key is set, `AiCoachService` automatically falls back to **Firebase AI Logic** (`Firebase.ai`) using your project's `app/google-services.json` and Firebase App Check configuration.

---

## Building & Testing

Run the unit test suite (covers progressive overload calculations, macro/WHtR formulas, auto-switching diets, exercise schedules, AI prompt routing, and JSON backup/restore):

```bash
./gradlew :app:testDebugUnitTest
```

Build the debug APK:

```bash
./gradlew assembleDebug
```
