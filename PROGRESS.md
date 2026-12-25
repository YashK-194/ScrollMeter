# PROGRESS LOG: Scroll Meter

## Current Status
- Current Milestone: Milestone 4 - Room DB & Counting Engine Core
- Status: Complete

## Key Architecture & Setup Decisions
- Package Name: `com.scrollodometer.app`
- App Name: `Scroll Meter`
- Language & UI: Kotlin + Jetpack Compose (Material 3)
- minSdk: 28, targetSdk: 35
- Scope Reduction: App focuses ONLY on Instagram (`com.instagram.android`) + installed Web Browsers. YouTube and TikTok support are completely removed.
- Supported App Registry: `com.scrollodometer.app.registry.SupportedAppRegistry` pattern for package & view class rule resolution and measurability status ("measurable" vs "not measurable yet").
- Dynamic Page Height Learner: `com.scrollodometer.app.registry.DynamicPageHeightLearner` learns Reels/device page height dynamically per device from burst totals and falls back to screen height if unlearned. Never hard-coded.
- Instagram Counting Rule: Method A (sum of reported dY) applied to EVERY Instagram surface: Reels (`ViewPager`), Home Feed (`RecyclerView`), Explore (`RecyclerView`).
- Room Database Layer: `com.scrollodometer.app.data.db` (`DailyAppScrollEntity`, `DailyScrollDao`, `AppDatabase` with DB name `scroll_odometer_db`).
- Counting Engine Core: `com.scrollodometer.app.engine.CountingEngine` handles pixel-to-meter conversion, filter pipelines, Reels entry filtering, dynamic page height swiped calculation, batched memory flushing, and automatic midnight rollover.
- Known-Length Verification List: `KnownLengthListScreen` and `KnownLengthVerificationActivity` featuring a 50-item (200dp each = 10,000dp height) RecyclerView with live error tracking to verify scroll distance accuracy within <= 2% threshold.
- Supported Apps Dashboard: `SupportedAppsBreakdownCard`, `TodayDistanceCard`, and `ControlActionsCard` displaying total daily scroll distance, per-app distance, reels swiped count, measurability status ("Measurable" vs "Not measurable yet"), and reset actions.
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds.
- Git Repository & Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Room DB & Counting Engine Architecture
1. **Room Data Access Layer (`com.scrollodometer.app.data.db`)**:
   - `DailyAppScrollEntity.kt`: Primary key `id` (`"${dateString}_${packageName}"`), `dateString`, `packageName`, `appName`, `scrollDistanceMeters`, `scrollPixels`, `reelsSwiped`, `eventCount`, `lastUpdatedMs`.
   - `DailyScrollDao.kt`: Provides `getTodayAppTotals(dateString)`, `getTodayTotalDistance(dateString)`, `upsertAppScroll(...)`, `upsertAppScrolls(...)`, and `deleteAllData()`.
   - `AppDatabase.kt`: Abstract `RoomDatabase` class managing database `scroll_odometer_db`.
2. **Pixel-to-Meter Conversion**:
   - Exact physical formula: `meters = abs(dY) / ydpi * 0.0254`. Sums absolute dY so both upward and downward scrolls accumulate distance positively.
3. **Filter Pipeline**:
   - Excludes default launcher package (`ACTION_MAIN` + `CATEGORY_HOME`), System UI (`com.android.systemui`), Recents switcher window, own app (`com.scrollodometer.app`), horizontal-dominant movement (`abs(dX) > abs(dY)`), and zero-movement events (`dY == 0`).
4. **Reels-Entry Filter**:
   - Tracks `lastReelsWindowOpenTimestamp` on `TYPE_WINDOW_STATE_CHANGED`. Within 1000ms after entry, drops ONLY partial movement (`abs(dY) < 0.5 * learnedPageHeight`) while preserving full-page swipes (`abs(dY) >= 0.5 * learnedPageHeight`).
5. **Dynamic Page Height Learning for Reels**:
   - Computes `reelsSwiped = (reelsPixels / learnedPageHeight).toInt()` using `DynamicPageHeightLearner` page height.
6. **Memory Buffering & Batched Writes**:
   - Accumulates metrics in memory and flushes to Room DB via DAO upsert every 5 seconds or 20 events.
7. **Midnight Rollover**:
   - Automatically detects date string change (`yyyy-MM-dd`) at midnight, flushes preceding day metrics to DB, and resets memory buffers for the new date.
8. **Known-Length Test List (Verification Mode)**:
   - Verification mode in `CountingEngine` isolated to `OWN_PACKAGE_NAME` when running `KnownLengthListScreen`. Verifies pixel-to-meter conversion on exact 10,000dp RecyclerView content height within <= 2.0% error margin.
9. **Supported Apps Breakdown Dashboard**:
   - Displays real-time today distance, per-app metrics (distance and Reels swiped count), measurability status badges, and data management controls.

## Test Results
- M1 Setup & UI Implementation: Complete (`testDebugUnitTest` passed)
- M2 Accessibility Service, Consent Screen, Keep-Alive Guidance & Debug Panel: Complete (`testDebugUnitTest` passed)
- M3 Signal Lab Experiment: Complete (`testDebugUnitTest` passed)
- Task 13 Supported App Registry & Instagram Rules: Complete (`testDebugUnitTest` passed)
- Task 14 Documentation, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 15 Instagram Method A, Dynamic Page Height & Retest Framework: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 16 Documentation Update, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 17 Room DB Data Access Layer & Counting Engine Unit Tests: Complete (38 passed, 0 failed via `./gradlew :app:assembleDebug app:testDebugUnitTest`)
- Task 18 Known-Length Test List & Supported Apps Dashboard UI: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 19 Documentation, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)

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

## Known Issues / Blockers
- None
