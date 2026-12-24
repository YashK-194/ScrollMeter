# PROGRESS LOG: Scroll Meter

## Current Status
- Current Milestone: Milestone 3 - Final scope change and SupportedAppRegistry
- Status: Complete

## Key Architecture & Setup Decisions
- Package Name: `com.scrollodometer.app`
- App Name: `Scroll Meter`
- Language & UI: Kotlin + Jetpack Compose (Material 3)
- minSdk: 28, targetSdk: 35
- Scope Reduction: App focuses ONLY on Instagram (`com.instagram.android`) + installed Web Browsers. YouTube and TikTok support are completely removed.
- Supported App Registry: `com.scrollodometer.app.registry.SupportedAppRegistry` pattern for package & view class rule resolution and measurability status ("measurable" vs "not measurable yet").
- Browser Query Declaration: HTTPS Intent action declared in `AndroidManifest.xml` under `<queries>` element to query installed browsers dynamically without `QUERY_ALL_PACKAGES`.
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds.
- Git Repository & Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Signal Lab & Supported App Registry Architecture
1. **Continuous Scrolling (Web Browsers & Standard Views)**: Use Method A (reported pixel deltas).
2. **Instagram Reels Counting Rules**: `androidx.viewpager.widget.ViewPager` -> 1 burst with real movement = 1 swipe; distance per swipe = screen/page height counted ONCE per burst (non-summing pairs, ignore zero-movement bursts).
3. **Measurability Status**: `com.instagram.android` and discovered web browsers are marked `"measurable"`; all other apps are marked `"not measurable yet"`.
4. **Engine Filters**: Exclude own app (`com.scrollodometer.app`), default home/launcher app, and System UI (`com.android.systemui`) from Lab reports and stats.
5. **Report Constraints**: Signal Lab report length strictly enforced < 60 lines with 1 line per burst for Instagram Reels (num events, largest dY with sign, index change).

## Test Results
- M1 Setup & UI Implementation: Complete (`testDebugUnitTest` passed)
- M2 Accessibility Service, Consent Screen, Keep-Alive Guidance & Debug Panel: Complete (`testDebugUnitTest` passed)
- M3 Signal Lab Experiment: Complete (`testDebugUnitTest` passed)
- Task 13 Supported App Registry & Instagram Rules: Complete (`testDebugUnitTest` passed)
- Task 14 Documentation, Git Commit & Push, Build & Unit Test Verification: Complete (`testDebugUnitTest` & `assembleDebug` passed)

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

## Key Features Added in Task 13
- `<queries>` element with HTTPS Intent action in `AndroidManifest.xml` for zero-permission browser discovery.
- `SupportedAppRegistry.kt` (`com.scrollodometer.app.registry`) managing supported apps, measurability status map ("measurable" vs "not measurable yet"), and rule resolution (`package -> counting rule per view type`).
- Instagram Reels rule implementation: `androidx.viewpager.widget.ViewPager` -> 1 burst with real movement = 1 swipe; distance = screen/page height counted ONCE per burst (non-summing pairs, ignore zero-movement bursts).
- Updated guided test presets removing YouTube/TikTok and adding Instagram Reels (20 swipes: 15 up, 5 down), Instagram Home Feed, and Instagram Explore Grid.
- 1 line per burst reporting for Instagram Reels (num events, largest dY with sign, index change) in `SignalLabRepository.kt`.
- Filtering out own app (`com.scrollodometer.app`), system UI (`com.android.systemui`), and home launcher apps.
- Enforced report length constraint < 60 lines.
- Updated Debug Dashboard UI in `MainActivity.kt` & `DebugPanelCard.kt` displaying measurability status for each supported app.

## Known Issues / Blockers
- None
