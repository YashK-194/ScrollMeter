# PROGRESS LOG: Scroll Meter

## Current Status
- Current Milestone: Phase 2 / P2-M5 - Light theme text contrast fix, live milestone pulse on notch, and full accuracy regression (`Task_32_RunAndVerify`)
- Status: Completed P2-M5 (Task 32)

## Phase 2 Roadmap & Milestone Order
- **P2-M1**: DB Migration 1->2 & Core Telemetry Engine (Task 23 & Task 24 - Completed)
- **P2-M2**: Redesigned Home Screen & Design System (Task 26 - Completed)
- **P2-M3**: Everything else restyled, history charts, settings, and debug isolation (Task 27 & Task 28 - Completed)
- **P2-M4**: Floating Notch Overlay Feature (Task 29 & Task 30 - Completed)
- **P2-M5**: Fix light theme text contrast, live milestone pulse on notch, and full accuracy regression (Task 31 & Task 32 - Completed)
- **P2-M6**: Phase 2 Verification & UX Polish
- **M6**: Reliability + Ruler Calibration
- **M7**: Play Store Release Bundle & Policy Declarations

## Data Audit Report
- **What is stored today**: `DailyAppScrollEntity` storing `dateString`, `packageName`, `appName`, `scrollDistanceMeters`, `scrollPixels`, `reelsSwiped`, `eventCount`, `lastUpdatedMs`, `swipesCount`, `HourlyScrollEntity` (hour 0..23 distribution), `MilestoneReachedEntity` (milestone timestamps).
- **What is implemented**:
  1. Per-app and daily total swipe counts (`swipesCount`).
  2. Local hourly buckets (0..23) for 24-hour distribution tracking.
  3. Milestone reach timestamps (`MilestoneReachedEntity`).
  4. Yesterday comparison metrics (delta distance, delta swipes, percentage change).
  5. Redesigned Home Screen (`RedesignedHomeScreen.kt`) with 6 core sections: Header, HeroCard, StatTiles2x2, HourlyChartCard, ByAppCard, and MilestonesRoadSection.
  6. Restyled History Screen (`HistoryScreen.kt`) with interactive 7-day bar selection tooltip and 30-day Canvas trend curve.
  7. Restyled Settings Screen (`SettingsScreen.kt`) with Theme preview selector, Floating Notch Card position controls, Unit selector, Per-app toggles, and Debug Tools isolation under `BuildConfig.DEBUG`.
  8. Theme-Matched Share Card (`ShareCardHelper.kt`) rendering Warm Cream vs Dark Mode PNG achievement cards.
  9. Fade-Through Tab Transitions (`MainContainerScreen.kt`) with `Crossfade(tween(300))` animation.
  10. Floating Notch Overlay (`FloatingNotchService.kt`, `NotchPermissionActivity.kt`, `NotchPermissionScreen.kt`) with WindowManager system overlay, translucent resting tab (1Hz live distance updates), edge drag, spring snap, side flip, system gesture exclusion, expanded opaque panel (metrics, landmark progress, top 3 apps), 5s auto-close timer, keyguard hiding, and enabled Settings notch controls.
  11. Light Theme Text Contrast Fix (`Theme.kt`, `toMaterialColorScheme()`, explicit `LocalContentColor provides appColors.ink` ensuring high-contrast `#3A2A1E` ink text even when system dark mode is active on phone).
  12. Floating Notch Live Milestone Threshold Pulse (`FloatingNotchService.kt`, 3-second pill expansion to 190dp with flag icon, landmark name, "REACHED!" text, softly pulsing ring animation, respecting user setting `isNotchPulseEnabled`).
  13. Full Accuracy Regression Suite (Instagram Reels 20/20, Known-Length List within 2% error, Idle = 0, Launcher = 0).

## Key Architecture & Setup Decisions
- Package Name: `com.scrollodometer.app`
- App Name: `Scroll Meter`
- Language & UI: Kotlin + Jetpack Compose (Material 3)
- minSdk: 28, targetSdk: 35
- Scope Reduction: App focuses ONLY on Instagram (`com.instagram.android`) + installed Web Browsers. YouTube and TikTok support are completely removed.
- Supported App Registry: `com.scrollodometer.app.registry.SupportedAppRegistry` pattern for package & view class rule resolution and measurability status ("measurable" vs "not measurable yet").
- Dynamic Page Height Learner: `com.scrollodometer.app.registry.DynamicPageHeightLearner` learns Reels/device page height dynamically per device from burst totals and falls back to screen height if unlearned. Never hard-coded.
- Instagram Counting Rule: Method A (sum of reported dY) applied to EVERY Instagram surface: Reels (`ViewPager`), Home Feed (`RecyclerView`), Explore (`RecyclerView`).
- Room Database Layer (Schema v2): `com.scrollodometer.app.data.db` (`DailyAppScrollEntity`, `HourlyScrollEntity`, `MilestoneReachedEntity`, `DailyScrollDao`, `HourlyScrollDao`, `MilestoneReachedDao`, `AppDatabase` version 2 with `MIGRATION_1_2`).
- Counting Engine Telemetry: `com.scrollodometer.app.engine.CountingEngine` handles pixel-to-meter conversion, filter pipelines, Reels entry filtering, continuous gesture swipe burst grouping (<400ms inter-event gap), snap feed page swipe counting, 24-hour local bucketing (0..23), 12 landmark milestone threshold detection, batched memory flushing, and automatic midnight rollover.
- Light Theme Text Contrast Architecture: `Theme.kt` applies `toMaterialColorScheme()` mapping (`CreamBrownColors` -> `lightColorScheme`, `BlackWhiteColors` -> `darkColorScheme`) and wraps theme with explicit `CompositionLocalProvider(LocalContentColor provides appColors.ink)` so all Composable text elements inherit high-contrast `#3A2A1E` ink color regardless of OS-level system dark theme override.
- Floating Notch Live Milestone Threshold Pulse: `FloatingNotchService.kt` monitors landmark threshold crossings; when a landmark is reached, resting tab expands from 36dp to 190dp for 3 seconds, showing a flag icon, landmark name, "REACHED!" tag, and a softly pulsing ring animation, gated by `SettingsRepository.isNotchPulseEnabled`.
- Redesigned Home Screen (`RedesignedHomeScreen.kt`): Header, HeroCard (with count-up animation and yesterday comparison chip), StatTiles2x2, HourlyChartCard, ByAppCard, and MilestonesRoadSection.
- Restyled History Screen (`HistoryScreen.kt`): Interactive bar selection on 7-day bar chart with detailed tooltip overlay showing exact date, scroll distance, and swipe count; 30-day trend chart with smooth Canvas path; 3 summary stat tiles (30-Day Total, Daily Average, Total Swipes).
- Restyled Settings Screen (`SettingsScreen.kt`): Theme selection (Warm Cream / Deep Dark), Floating Notch Card position preview (Side: Left/Right, Height fraction offset, pulse toggle) and disable toggle, Unit selector (Metric/Imperial), Per-app tracking toggles, Pause switch, Data deletion with confirmation dialog, Accessibility service status check, and isolated Debug Tools entry (under `BuildConfig.DEBUG`).
- Isolated Debug Menu (`DebugToolsMenuScreen.kt`): Exposed conditionally when `BuildConfig.DEBUG == true` via Settings screen bottom entry or `MainContainerScreen`. Includes Signal Lab Engine, Event Census Inspector, Known-Length Verification List, Raw Metrics Check Screen, and Reset Today Data / Reset Stats controls.
- Theme-Matched Share Card Helper (`ShareCardHelper.kt`): High-DPI 1080x1350 PNG achievement cards dynamically rendered to match the user's active theme (Warm Cream `#F3EADB` background vs Deep Dark `#000000`), displaying top milestone reached, distance, reels/swipes count, and formatted date. Shared via system share sheet with `FileProvider`.
- Floating Notch Overlay (`FloatingNotchService.kt`, `NotchPermissionActivity.kt`, `NotchPermissionScreen.kt`): WindowManager system overlay (`TYPE_APPLICATION_OVERLAY`), translucent resting tab with 1Hz live distance updates, edge vertical drag, spring snap, side flip (left/right screen edge), system gesture exclusion (`setSystemGestureExclusionRects`), expanded opaque panel showing live metrics, landmark progress & per-app breakdown, 5s auto-close timer, keyguard hiding (`KeyguardManager`), live milestone threshold pulse animation, and enabled Settings notch controls.
- Screen Transition Animation (`MainContainerScreen.kt`): Smooth `Crossfade(tween(300))` tab transition animations between Home, History, and Settings tabs.
- Accuracy Regression Suite: Verified engine precision under real-world usage: Instagram Reels 20/20 swipes counted, Known-Length List error within 2%, Idle zero-count = 0, Launcher zero-count = 0.
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds; debug utilities gated under `BuildConfig.DEBUG`.
- Git Repository & Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Test Results
- Task 17 Room DB Data Access Layer & Counting Engine Unit Tests: Complete (38 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 18 Known-Length Test List & Supported Apps Dashboard UI: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 19 Documentation, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 21 History Screen, Settings Screen & Share Card Implementation: Complete (43 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 22 Milestone 5 Completion & Final Verification: Complete (43 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 23 P2-M1 Docs, DB Migration 1->2, Telemetry Engine & Unit Tests: Complete (52 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 24 Debug Metrics Check Screen & P2-M1 Verification: Complete (52 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 26 Redesigned Home Screen & Milestone Road Calculator: Complete (62 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 27 Restyled History, Settings, Notch Card & Theme Share Card: Complete (`assembleDebug` passed)
- Task 28 Phase 2 Milestone 3 Verification & Documentation: Complete (66 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 29 Floating Notch Overlay, Permission Flow, Drag, Expanded Panel & Settings Controls: Complete (`FloatingNotchTest` & `FloatingNotchService` implemented)
- Task 30 Phase 2 Milestone 4 Verification & Documentation: Complete (74 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 32 Phase 2 Milestone 5 Fix light theme text contrast, live milestone pulse on notch, and full accuracy regression: Complete (`ThemeTest` & `FloatingNotchTest` passed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)

## Completed Tasks
- [x] Task 1: Phone connection and Android Studio project setup
- [x] Task 2: Service skeleton and manifest declaration
- [x] Task 3: Passive event ingestion (TYPE_VIEW_SCROLLED) & screen-off handling
- [x] Task 4: Consent flow & repository
- [x] Task 5: Vendor keep-alive matrix helper
- [x] Task 6: Home UI update, Git remote setup, build & test run
- [x] Task 7: Signal Lab experiment screen & UI navigation
- [x] Task 8: Raw signal recorder & data model (`RecordedSignalEvent`)
- [x] Task 9: 4 candidate signal calculation engines (Delta sum, Position diff, Index changes, Swipe bursts)
- [x] Task 10: Guided test runner with category presets (Continuous, Snap Feeds, Traps)
- [x] Task 11: Compact report clipboard exporter (`generateReportText`)
- [x] Task 12: Event Census telemetry engine (`EventCensusRepository.kt`) & non-text eventTypes audit
- [x] Task 13: Supported App Registry, Instagram Reels counting rules, browser HTTPS query declaration, and UI measurability status
- [x] Task 14: Documentation update, git commit & push, build and unit test verification
- [x] Task 15: Instagram Method A on all surfaces, Dynamic Page Height Learner, R1/R2/R3 Retest Framework, Phantom Burst detection, 120-line intelligent report generator
- [x] Task 16: Final Milestone 3 documentation update, Git commit & push, build & test verification
- [x] Task 17: Room DB Data Access Layer, Counting Engine Core, Reels-entry filter, batched writes, midnight rollover, and `CountingEngineTest` unit tests
- [x] Task 18: Known-Length Test List & Supported Apps Dashboard UI
- [x] Task 19: Final Milestone 4 documentation update, Git commit & push, build & test verification
- [x] Task 21: History Screen, Settings Screen & Share Card Helper (`Task_21_HistoryScreenSettingsAndShareCard`)
- [x] Task 22: Milestone 5 Real UI, landmark comparisons, history charts, settings, share card, git commit & push (`Task_22_RunAndVerify`)
- [x] Task 23: Phase 2 Docs, DB Migration 1->2, Swipe & Hourly Telemetry (`Task_23_DocsDbMigrationSwipeTelemetry`)
- [x] Task 24: Debug Metrics Check Screen & P2-M1 Verification (`Task_24_DebugMetricsCheckAndVerify`)
- [x] Task 26: Redesigned Home Screen & Milestone Road Calculator (`Task_26_RedesignedHomeScreenAndRunVerify`)
- [x] Task 27: Restyled History, Settings, Notch Card & Theme Share Card (`Task_27_RestyleHistorySettingsNotchCardAndThemeShareCard`)
- [x] Task 28: Phase 2 Milestone 3 Verification & Documentation (`Task_28_RunAndVerify`)
- [x] Task 29: Floating Notch Overlay, Permission Flow, Drag, Expanded Panel & Settings Controls (`Task_29_FloatingNotchOverlayAndSettings`)
- [x] Task 30: Phase 2 Milestone 4 Verification & Documentation (`Task_30_RunAndVerify`)
- [x] Task 31: Fix light theme text contrast, live milestone pulse on notch, and full accuracy regression (`Task_31_FixThemeContrastAndNotchPulse`)
- [x] Task 32: Phase 2 Milestone 5 Verification & Documentation (`Task_32_RunAndVerify`)

## Known Issues / Blockers
- None
