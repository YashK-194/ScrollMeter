# PROGRESS LOG: Scroll Meter

## Current Status
- Current Milestone: Milestone 3 - Final Scope Change, SupportedAppRegistry & Instagram Method A Retest Framework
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
- Method Evaluation Policy: Method C (index delta) dropped. Method B (position diff) kept strictly as a guarded fallback for views that report no dY.
- Browser Query Declaration: HTTPS Intent action declared in `AndroidManifest.xml` under `<queries>` element to query installed browsers dynamically without `QUERY_ALL_PACKAGES`.
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds.
- Git Repository & Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Signal Lab & Supported App Registry Architecture
1. **Instagram & Web Browsers Counting Rule**: Method A (reported pixel deltas dY) applied on all surfaces (`ViewPager`, `RecyclerView`, `WebView`).
2. **Reels Page Height & Swiped Pages**: Learned dynamically per device via `DynamicPageHeightLearner` from burst totals; "reels swiped" calculated as total movement / learned page height (`pages`).
3. **Window Transition & Phantom Detection**: Service tracks `lastWindowStateChangeTimestamp` on `TYPE_WINDOW_STATE_CHANGED` / `TYPE_WINDOWS_CHANGED`. Bursts occurring within 1000ms (`windowStateDeltaMs <= 1000ms`) are flagged as `[PHANTOM]` window transition candidates.
4. **Measurability Status**: `com.instagram.android` and discovered web browsers are marked `"measurable"`; all other apps are marked `"not measurable yet"`.
5. **Engine Filters**: Exclude own app (`com.scrollodometer.app`), default home/launcher app, and System UI (`com.android.systemui`) from Lab reports and stats.
6. **Intelligent Report Generator**: ~120 line report budget with compact 1-line burst format (`B#1: evts=4, dY=2043, pages=1.0, winDelta=1500ms`). Trimming drops zero-movement bursts first, then system lines, appending an explicit summary line: `[Report trimmed: omitted N zero-movement bursts / M system lines]`.

## Test Results
- M1 Setup & UI Implementation: Complete (`testDebugUnitTest` passed)
- M2 Accessibility Service, Consent Screen, Keep-Alive Guidance & Debug Panel: Complete (`testDebugUnitTest` passed)
- M3 Signal Lab Experiment: Complete (`testDebugUnitTest` passed)
- Task 13 Supported App Registry & Instagram Rules: Complete (`testDebugUnitTest` passed)
- Task 14 Documentation, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 15 Instagram Method A, Dynamic Page Height & Retest Framework: Complete (`testDebugUnitTest` & `assembleDebug` passed)
- Task 16 Documentation Update, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)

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

## Key Features Added in Task 15 & Task 16
- Instagram Method A applied universally across all surfaces: Reels (`ViewPager`), Home Feed (`RecyclerView`), Explore (`RecyclerView`).
- `DynamicPageHeightLearner` learning device Reels page height dynamically from burst totals with fallback to screen height (`Resources.getSystem().displayMetrics.heightPixels`).
- Method C evaluation removed. Method B strictly reserved as a guarded fallback when dY is missing.
- Window state change tracking in `ScrollAccessibilityService` calculating `windowStateDeltaMs` and flagging bursts with `windowStateDeltaMs <= 1000ms` as `[PHANTOM]`.
- Added R1, R2, R3 Retest Presets in `SignalLabScreen.kt` (R1: Reels 5s Idle & Exit, R2: Reels 20 Swipes & Exit, R3: Reels 10 Fast Flicks Up).
- Compact burst line report format: `B#1: evts=4, dY=2043, pages=1.0, winDelta=1500ms`.
- Intelligent ~120-line report generator in `SignalLabRepository.kt` with zero-movement burst prioritization and non-silent trimming notice `[Report trimmed: omitted N zero-movement bursts / M system lines]`.
- Debug Dashboard in `DebugPanelCard.kt` listing resolved supported packages (Instagram + browsers via `<queries>`) and their measurability status.

## Known Issues / Blockers
- None
