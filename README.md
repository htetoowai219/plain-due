<div align="center">
  <img src="assets/plain-due-app-icon-dark.svg" alt="Plain Due icon" height="64" />
  <h1>plain-due</h1>
  <p>Offline-first Android tracker for countdowns, subscriptions, warranties, and expiry dates — part of the Plain Suite.</p>
  <p>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-4A7C64?style=flat-square" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square" alt="Kotlin 2.0.21" />
    <img src="https://img.shields.io/badge/Offline-No%20Internet%20Permission-242725?style=flat-square" alt="Offline Only" />
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-84B59F?style=flat-square" alt="MIT License" /></a>
  </p>
</div>

Plain Due tracks renewals, warranties, expiration dates, and personal countdowns locally on the device without network access. It stores entries in Room (SQLite), persists preferences in Jetpack DataStore, rolls `Monthly` and `Yearly` cycles forward automatically, triggers local reminders through WorkManager, and exports or restores versioned JSON backups via Android's Storage Access Framework.

## Quick Start

### Prerequisites
- JDK 17
- Android SDK (`compileSdk = 35`, `minSdk = 26`) with `ANDROID_HOME` or `local.properties` configured, or Android Studio
- An Android device (API 26+) or emulator for installation

### Build & Install
```bash
# 1. Clone the repository
git clone https://github.com/htetoowai219/plain-due.git
cd plain-due

# 2. Run JVM unit tests
./gradlew testDebugUnitTest

# 3. Build the debug APK (or signed release APK if keystore.properties is configured)
./gradlew assembleDebug
# ./gradlew assembleRelease

# 4. Install onto a connected Android device or emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

You can also install the signed release APK (`plain-due-v0.1.0.apk`) directly from the [v0.1.0 release](https://github.com/htetoowai219/plain-due/releases/tag/v0.1.0).

## Key Features
- **Countdown Cards & Elapsed Hairlines:** Displays `All`, `Subscriptions`, `Warranties`, `Expiry`, and `Events` with a `2dp` bottom progress bar computed from cycle start to target date. Items within 7 days (including `Today`) switch to Amber borders and pills; past `One-time` items mark as `Expired`.
- **Automatic Recurring Rollover:** `Monthly` and `Yearly` items advance to the next upcoming cycle once their target date passes without drifting off month-end anchor dates (for example, Jan 31 steps through Feb 28 and back to Mar 31).
- **Subscription Summary & Expired Cleanup:** Normalizes active `Monthly` and `Yearly` subscription costs (`Monthly + Yearly / 12` and `Monthly * 12 + Yearly`) grouped per currency in tabular `JetBrains Mono`, counts items `Due This Week` and `Active Trackers`, and lets you inspect or clear `Past & Expired` entries.
- **Bottom-Up Add/Edit Sheet:** Scrollable modal sheet with a pinned footer (`Save Item`, `Cancel`, and `Delete` with confirmation when editing), `imePadding()` keyboard clearance, flat `DatePickerDialog`, per-item currency picker (common symbols/codes or custom input) + nullable decimal `Cost`, `Repeat` pills, `Remind Me` toggle with `1d` / `3d` / `7d` lead times, and notes.
- **Local Reminders & SAF JSON Backups:** Requests `POST_NOTIFICATIONS` only when reminders are enabled, checks due windows every 6 hours via `WorkManager` with per-day deduplication, and exports or imports schema-versioned (`schemaVersion: 1`) `.json` backups with `Merge` and `Replace` modes.

## How It Works

`MainViewModel` combines the reactive Room `Flow<List<DueItemEntity>>` and DataStore `UserPreferences` into a single unidirectional `StateFlow<PlainDueUiState>`, projecting display state and summary totals through `DueScheduleCalculator`.

```text
Compose UI (Upcoming List / Summary / Settings / Add-Edit Sheet)
   │
   ├──> MainViewModel ──> DueScheduleCalculator (cycle rollover, progressRatio, SummaryMetrics)
   │
   ├──> DueRepository
   │       ├──> Room SQLite (plain_due.db: due_items table)
   │       ├──> UserPreferencesRepository (Jetpack DataStore: theme, lead days, sent keys)
   │       └──> DueBackupJson (schemaVersion = 1) <──> Android SAF Document Pickers
   │
   └──> ReminderScheduler ──> WorkManager (DueReminderWorker every 6h + immediate check on save)
```

### Engineering Trade-Offs
- **Dynamic Rollover from Anchor Dates:** Storing the original anchor `targetDateEpochDay` in Room and computing the active cycle in `DueScheduleCalculator` keeps `plusMonths(k)` / `plusYears(k)` exact across short months instead of overwriting the database date and drifting from the 31st to the 28th.
- **Built-In `org.json` Backup Codec:** `DueBackupJson` uses Android's built-in `JSONObject` and `JSONArray` with explicit `schemaVersion` validation instead of adding a reflection or codegen JSON library, keeping APK size and dependency surface small.
- **Adaptive Width & Layout:** `UpcomingListScreen` switches from a single column on phones to a 2-column grid at `>= 600dp`, while `SettingsScreen` uses `SubcomposeLayout` for inline segmented theme and reminder controls so rows stack automatically on narrow screens or large font scales.

## Design System

Plain Due implements the **Plain Suite — Matcha Design System** with `Dark` (default), `Light`, and `System` theme switching:
- **Mineral Gray Dark Mode (Default):** `#1C1E1D` background, `#242725` surface, `#161817` navigation bar, `#323634` hairline border, `#84B59F` Matcha primary, `#E5A93C` Amber warning.
- **Milk & Matcha Light Mode:** `#F6F4EF` background, `#FDFCFA` surface, `#EFECE4` navigation bar, `#E2DDD3` hairline border, `#4A7C64` Matcha primary, `#D97706` Amber warning.

Surfaces are flat (`1dp` hairline borders, `16dp` cards, `12dp` inputs and buttons, pill chips, zero shadows, zero gradients) with `Inter` (`400`, `500`), `JetBrains Mono` (`300`, `400`, `tnum`), and `1.5dp` stroke monochrome vector icons.

<details>
<summary>Tech Stack & Project Structure</summary>

### Stack
- **UI:** Kotlin `2.0.21`, Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose `2.8.4`, AndroidX `core-splashscreen` `1.0.1`
- **Persistence & Scheduling:** Room `2.6.1` (KSP `2.0.21-1.0.28`), Preferences DataStore `1.1.1`, WorkManager `2.10.0`, Coroutines `1.9.0`
- **Testing:** JUnit `4.13.2`, Kotlinx Coroutines Test `1.9.0`

### Structure
```text
app/src/main/java/com/plainsuite/plaindue/
├── data/
│   ├── backup/              # DueBackupJson (schemaVersion = 1, Merge/Replace)
│   ├── local/               # PlainDueDatabase, DueItemDao, DueItemEntity
│   ├── model/               # DueCategory, CategoryFilter, RepeatFrequency, ThemeMode, ReminderLeadTime
│   ├── preferences/         # UserPreferencesRepository (Jetpack DataStore)
│   └── repository/          # DueRepository
├── domain/
│   └── DueScheduleCalculator.kt
├── notifications/
│   ├── DueReminderWorker.kt
│   └── ReminderScheduler.kt
├── theme/                   # Color.kt, Shape.kt, Type.kt, Theme.kt (Matcha tokens)
├── ui/
│   ├── components/          # AddEditItemSheet, BootSplashOverlay, DueItemCard, FlatDialog, PlainComponents, PlainDueBottomBar
│   ├── icons/               # PlainDueIcons (1.5dp monochrome vectors)
│   ├── screens/             # UpcomingListScreen, SummaryScreen, SettingsScreen
│   ├── MainViewModel.kt
│   └── PlainDueApp.kt
├── MainActivity.kt
└── PlainDueApplication.kt
```

</details>

## Development & Testing
```bash
./gradlew testDebugUnitTest   # Run JVM unit tests (DueScheduleCalculatorTest)
./gradlew assembleDebug       # Build app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease     # Build R8-minified signed APK (requires keystore.properties)
```

## License
MIT. See [LICENSE](LICENSE) for details.
