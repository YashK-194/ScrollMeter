# PROGRESS LOG: Scroll Meter

## Current Status
- Current Milestone: Milestone 3 - Signal Lab Experiment
- Status: Complete

## Key Architecture & Setup Decisions
- Package Name: `com.scrollodometer.app`
- App Name: `Scroll Meter`
- Language & UI: Kotlin + Jetpack Compose (Material 3)
- minSdk: 28, targetSdk: 35
- Git Repository & Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Signal Lab Initial Evaluation & Architectural Decisions
1. Continuous scrolling: Use Method A (reported pixel deltas). Method B is dropped.
2. Snap feeds (e.g. Instagram Reels): Count swipes with Method D (swipe bursts), cross-checked by Method C (index changes), multiplied by real screen height measured at runtime. Do not use Method A for snap feeds. Detect snap views by pattern (exactly one item change per swipe burst) plus view class, not per app.
3. Method E (Window Content Inspection) stays OFF.
4. Engine filters for Milestone 4: Ignore the default home/launcher app (resolved via standard `ACTION_MAIN` + `CATEGORY_HOME` intent at runtime), system UI package (`com.android.systemui`), and recents screen. Count vertical movement only and ignore events where horizontal movement dominates.
5. Unmeasurable apps: If an app shows no usable signal after event census, mark it "not measurable" in the app UI and store listing instead of guessing.

## Test Results
- M1 Setup & UI Implementation: Complete (`testDebugUnitTest` passed)
- M2 Accessibility Service, Consent Screen, Keep-Alive Guidance & Debug Panel: Complete (`testDebugUnitTest` passed)
- M3 Signal Lab Experiment: Complete (`testDebugUnitTest` passed)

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
- [x] Task 13: Signal Lab Event Census UI tab, guided census presets, and census report clipboard exporter
- [x] Task 14: Event Census unit tests (`EventCensusRepositoryTest.kt`, `ScrollAccessibilityServiceTest.kt`) & build verification

## Key Features Added in Milestone 3
- Signal Lab experiment screen (`SignalLabScreen.kt`) with dual tabs: "Signal Lab Tests" and "Event Census"
- Raw signal recorder (`SignalLabRepository.kt`)
- 4 candidate signal calculation engines (Method A: Delta sum, Method B: Position diff, Method C: Index changes, Method D: Swipe bursts)
- Guided test runner with preset test cases for Continuous apps, Snap feeds, and Traps
- Compact report clipboard exporter for easy report sharing and analysis
- Event Census telemetry engine (`EventCensusRepository.kt`) capturing raw accessibility scroll and view interaction events per app
- Dynamic non-text accessibility eventTypes mask in `ScrollAccessibilityService` with zero text/notification exposure
- YouTube and unmeasurable app classification support prior to Milestone 4 engine integration
- Comprehensive unit test suites (`EventCensusRepositoryTest.kt`, `ScrollAccessibilityServiceTest.kt`)

## Known Issues / Blockers
- None
