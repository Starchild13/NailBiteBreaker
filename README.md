# NailBiteBreaker 🛑✋

**NailBiteBreaker** is an advanced, modular Android application designed to help users overcome nail-biting habits through interactive distraction games, guided coping exercises, AI-powered social support coaching, and robust score/level tracking.

---

## 🏗️ Project Architecture & Modularization

NailBiteBreaker follows modern Android development best practices and Clean Architecture principles, utilizing a multi-module Gradle structure with Kotlin DSL:

```
NailBiteBreaker/
├── app/                  # Application entry point, navigation graph, theme setup
├── core/
│   ├── data/             # Repositories, shared preferences (GameScorePreferences, etc.), AI agents
│   ├── database/         # Local database storage & DAOs
│   └── model/            # Shared data models and window size utilities
└── feature/
    ├── exercise/         # Coping tools, breathing, and distraction games (Reaction, Pattern Memory, Finger Tapping)
    ├── home/             # Home dashboard, score summaries, and history components
    ├── mirror/           # Virtual mirror redirection feature
    ├── progress/         # Habit progress tracking and analytics
    └── social/           # AI coaching and social support chat
```

---

## 🎮 Key Features & Modules

### 1. Distraction Games & Motor Exercises (`:feature:exercise`)
Distractive cognitive and motor exercises designed to redirect hand impulses and build steady focus:
* **Reaction Tap Game (`ReactionGame`)**: Tests and trains visual reflexes by tapping spawning targets. Features dynamic spawn delay scaling (`calculateSpawnDelay`) and real-time score tracking.
* **Pattern Memory Game (`PatternMemoryGame`)**: Challenges spatial and sequential memory. Users follow expanding light/color sequences across progressive levels (`Level 1`, `Level 2`, ...).
* **Finger Tapping Exercise (`FingerTappingExercise`)**: Motor reset and bilateral coordination exercise featuring multiple hand exercise sets (Classic, Reverse Flow, Zig-Zag, Pinch & Hold). Integrates **CameraX** computer vision (or 5s timer fallback) to detect touch motion and advance steps automatically.

### 2. Centralized Score & History Tracking (`GameScorePreferences`)
All games feature persistent score and level tracking powered by `GameScorePreferences` in `:core:data`:
* **Persistent Statistics**: Automatically records last score, high score, total plays, and historical game records (timestamped JSON logs up to 50 entries).
* **Reusable UI Components (`:feature:home`)**:
  * `GameScoreSummaryRow`: Displays last score, high score, and total plays in a sleek Material 3 card.
  * `GameHistorySection`: Displays recent attempts with timestamps and expandable view for full history.
  * `AllGamesScoreHistoryDialog`: Overview dialog aggregating stats across all distraction games.

### 3. AI Coaching & Social Support (`:feature:social`)
* **Social Chat Screen (`SocialChatScreen`)**: An interactive AI coaching and supportive friend interface powered by `SocialSupportAgent` and `CoachingAgent` to provide 24/7 encouragement and distraction advice.

### 4. Breathing & Impulse Control (`:feature:exercise`)
* **Breathing Exercise (`BreathingExercise`)**: Guided paced breathing sessions to calm the nervous system and reduce stress-induced urges.

---

## 📱 App Screenshots & Responsive UI Gallery

NailBiteBreaker features a fully responsive, adaptive Material 3 UI optimized for both **Phones** and **Tablets / Large Screens**.

### 🏛️ Tablet / Large Screen Layouts
| Home Dashboard | Coping Tools | Games & Distractions |
| :---: | :---: | :---: |
| ![Tablet Home](Tablet%20Screen%20shots/home.png) | ![Tablet Coping Tools](Tablet%20Screen%20shots/coping_tools.png) | ![Tablet Games](Tablet%20Screen%20shots/games.png) |

| Habit Dashboard | Progress & Badges | Affirmation Mirror |
| :---: | :---: | :---: |
| ![Tablet Habit Dashboard](Tablet%20Screen%20shots/habit_dashboard.png) | ![Tablet Progress](Tablet%20Screen%20shots/progress.png) | ![Tablet Mirror](Tablet%20Screen%20shots/mirror.png) |

| Box Breathing | Supportive Friend (AI) | |
| :---: | :---: | :---: |
| ![Tablet Breathing](Tablet%20Screen%20shots/breathing.png) | ![Tablet Chat](Tablet%20Screen%20shots/chat.png) | |

### 📱 Phone Layouts
| Home Dashboard | Coping Tools | Games |
| :---: | :---: | :---: |
| ![Phone Home](Phone%20Screen%20shots/homescreen.png) | ![Phone Coping Tools](Phone%20Screen%20shots/copingtools.png) | ![Phone Games](Phone%20Screen%20shots/games.png) |

| Habit Dashboard | Milestone Badges | Affirmation Mirror |
| :---: | :---: | :---: |
| ![Phone Habit Dashboard](Phone%20Screen%20shots/progress.png) | ![Phone Progress](Phone%20Screen%20shots/badges.png) | ![Phone Mirror](Phone%20Screen%20shots/affirmationmirror.png) |

| Box Breathing | Supportive Friend (AI) | |
| :---: | :---: | :---: |
| ![Phone Breathing](Phone%20Screen%20shots/breathingexercise.png) | ![Phone Chat](Phone%20Screen%20shots/supportfriend.png) | |

---

## 🛠️ Tech Stack & Libraries

* **Language**: [Kotlin](https://kotlinlang.org/) (100%)
* **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with [Material 3](https://m3.material.io/)
* **Architecture**: MVVM, Unidirectional Data Flow (UDF), Kotlin Coroutines & Flows
* **Camera Integration**: [CameraX](https://developer.android.com/jetpack/androidx/releases/camera) for gesture/motion analysis in motor exercises
* **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`)

---

## 🚀 Getting Started & Building

1. **Prerequisites**:
   * Android Studio (Ladybug / Jellyfish or newer)
   * Android SDK (Compile SDK 34+, Min SDK 24+)
   * Android device or emulator with camera support (for camera features).

2. **Clone & Open**:
   Open the project root folder (`/Users/jessicarandall/Desktop/NailBiteBreaker`) in Android Studio.

3. **Build the Project**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run Unit Tests**:
   ```bash
   ./gradlew testDebugUnitTest
   ```

---

## 📄 Policies & Documentation
* [Privacy Policy](file:///Users/jessicarandall/Desktop/NailBiteBreaker/PRIVACY_POLICY.md)
* [Terms and Conditions](file:///Users/jessicarandall/Desktop/NailBiteBreaker/TERMS_AND_CONDITIONS.md)
