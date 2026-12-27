# PROGRESS LOG: Scroll Meter

## Current Status
- Current Milestone: Phase 2 / P2-M1 - DB Migration 1->2 & Core Telemetry Engine (`Task_24_DebugMetricsCheckAndVerify`)
- Status: Completed P2-M1 (Task 23 & Task 24)

## Phase 2 Roadmap & Milestone Order
- **P2-M1**: DB Migration 1->2 & Core Telemetry Engine (Task 23 & Task 24 - Completed)
- **P2-M2**: Yesterday Comparison Engine & Metrics Repository
- **P2-M3**: Hourly Distribution Charting & Visual Telemetry UI
- **P2-M4**: Landmark Milestone Timestamps & Achievement UI
- **P2-M5**: Phase 2 Verification & UX Polish
- **M6**: Reliability + Ruler Calibration
- **M7**: Play Store Release Bundle & Policy Declarations

## Data Audit Report
- **What is stored today**: `DailyAppScrollEntity` storing `dateString`, `packageName`, `appName`, `scrollDistanceMeters`, `scrollPixels`, `reelsSwiped`, `eventCount`, `lastUpdatedMs`.
- **What is missing**:
  1. Per-app and daily total swipe counts (`swipesCount`).
  2. Local hourly buckets (0..23) for 24-hour distribution tracking.
  3. Milestone reach timestamps (`MilestoneReachedEntity`).
  4. Yesterday comparison metrics (delta distance, delta swipes, percentage change).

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
- Known-Length Verification List: `KnownLengthListScreen` and `KnownLengthVerificationActivity` featuring a 50-item (200dp each = 10,000dp height) RecyclerView with live error tracking to verify scroll distance accuracy within <= 2% threshold.
- Supported Apps Dashboard & Home Screen: `TodayDistanceCard` (with 12 landmark comparisons and Scroll vs Swipes split), `SupportedAppsBreakdownCard` (per-app distance & measurability badges), `ControlActionsCard` (reset today & verify length list), and debug cards.
- Landmark Engine: 12 real-world landmarks (`City bus`, `Blue whale`, `Taj Mahal`, `Statue of Liberty`, `Great Pyramid`, `Eiffel Tower`, `Empire State Building`, `Burj Khalifa`, `Golden Gate Bridge`, `Mount Everest`, `Marathon`, `ISS orbit altitude`) scaling dynamically with total meters scrolled.
- History & Settings Navigation: `MainContainerScreen` with Material 3 `NavigationBar` (Home, History, Settings tabs).
- 7-Day & 30-Day Custom Canvas Charts: `HistoryScreen` featuring custom `Canvas` 7-day bar chart with animated daily height bars and 30-day trend chart with smooth path curve and primary gradient fill.
- Settings & Preferences: `SettingsScreen` and `SettingsRepository` for Metric/Imperial unit selection, per-app tracking toggle for Instagram and Web Browsers, tracking pause switch, data deletion with M3 confirmation dialog, and accessibility service health status.
- Social Share Card: `ShareCardHelper` rendering styled high-DPI 1080x1350 PNG achievement cards saved to app cache directory (`cache/share_cards/`) and shared via system share sheet with `FileProvider` (`com.scrollodometer.app.fileprovider`).
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds.
- Git Repository & Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Test Results
- Task 17 Room DB Data Access Layer & Counting Engine Unit Tests: Complete (38 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 18 Known-Length Test List & Supported Apps Dashboard UI: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 19 Documentation, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 21 History Screen, Settings Screen & Share Card Implementation: Complete (43 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 22 Milestone 5 Completion & Final Verification: Complete (43 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 23 P2-M1 Docs, DB Migration 1->2, Telemetry Engine & Unit Tests: Complete (52 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 24 Debug Metrics Check Screen & P2-M1 Verification: Complete (52 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)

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

## Known Issues / Blockers
- None
