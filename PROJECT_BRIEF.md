# PROJECT BRIEF: Scroll Meter

## Overview
"Scroll Meter" measures how far the user's thumb scrolls on their phone each day across all apps and displays it as real-world distance (e.g., "1.4 km today = 1.7 Burj Khalifas"), with per-app breakdown, history, and a shareable daily card. Everything stays 100% on-device. Goal: Google Play Store publication.

## Repository & Remote
- Git Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Target Audience & Compatibility
- Supported Devices: Every Android phone (all manufacturers, screen sizes, Android 9 / API 28 and up).
- Standard Android APIs with no vendor-specific hacks.
- Manufacturer-aware background keep-alive guidance (Samsung, Xiaomi/Poco, Oppo, Vivo, OnePlus, Huawei, Pixel).

## Tech Stack & Architecture
- Kotlin + Jetpack Compose (Material 3)
- minSdk: 28, compileSdk/targetSdk: 34 or 35 (latest stable)
- Architecture: MVVM / Unidirectional Data Flow with ViewModel & StateFlow
- Persistence: Room Database (storing daily totals per app)
- Libraries & Dependencies: Minimal dependencies (Compose, Material 3, Room, Coroutines)

## Privacy & Security (Hard Constraints)
- 100% on-device data processing. NO internet permission (`android.permission.INTERNET` is forbidden).
- No ads, analytics, crash-reporting SDKs, or accounts.
- AccessibilityService: minimal and passive, listens ONLY to scroll events (`TYPE_VIEW_SCROLLED`).
- `canRetrieveWindowContent = false` (unless explicitly needed and approved).
- NEVER perform actions (no clicks, gestures, global actions, or overlays).
- Do NOT set `isAccessibilityTool = true`.
- Never read, log, or store screen text, content descriptions, or notifications. Only track package name, event type, numbers (scroll amounts, counts), and timestamps.
- Prominent disclosure + consent: full-screen explanation before system Accessibility settings, explicit "I agree" and "No thanks" options.
- Provide "Delete all my data" feature.

## Accuracy & Signal Design
- Odometer concept: distance content moved (scrolling up and down both count).
- Convert pixels to real distance using actual screen density (`ydpi`).
- Support Continuous scrolling (articles, lists, chats, galleries) and Snap feeds (Reels, Shorts, TikTok).
- Per-view mode decision using rule matrix (package + view class + signal pattern), with fallback to approximate swipe counting for unrecognized views.
- Traps handled: nested scroll double-counting, auto-scrolling, back-to-top jumps, horizontal swipes, system UI, screen off/locked, undefined deltas.

### Initial Signal Lab Findings & Architectural Decisions (M3)
1. **Continuous Scrolling**: Use Method A (reported pixel deltas). Method B (position diff) is dropped due to inconsistency across views.
2. **Snap Feeds (e.g. Instagram Reels, Shorts, TikTok)**: Count swipes with Method D (swipe bursts), cross-checked by Method C (index changes), multiplied by real screen height measured at runtime. Method A is excluded for snap feeds. Detect snap views by pattern (exactly one item change per swipe burst) plus view class.
3. **Window Content Inspection (Method E)**: Stays OFF (`canRetrieveWindowContent = false`) to strictly preserve user privacy.
4. **Engine Filters**: Exclude default home/launcher app (resolved at runtime via `ACTION_MAIN` + `CATEGORY_HOME`), System UI (`com.android.systemui`), and recents screen. Count vertical movement only, ignoring horizontal-dominated scroll events.
5. **Unmeasurable Apps**: Apps with no usable signal after event census are marked "not measurable" in UI and store listing rather than displaying inaccurate distance guesses.

### Event Census Extension (Milestone 3)
- Real-time event census telemetry added to Signal Lab (`EventCensusRepository.kt`) to capture and aggregate raw Accessibility scroll and view interaction events across diverse apps without inspecting window text content.
- Dynamic non-text eventTypes mask implemented in `ScrollAccessibilityService` (strictly excluding text, notification, and content inspection types) to ensure reliable event delivery across target apps (including `com.google.android.youtube`).
- Aggregate grouping by `(packageName, className, eventType)` measures delta availability, index jumps, swipe burst clusters, field presence, and view class signatures to classify unknown apps into continuous, snap feed, or unmeasurable categories prior to M4 counting engine integration.
- Dedicated Census UI tab and compact plain-text census report generator (`generateCensusReportText`) with clipboard export support.

## Milestones Summary
- M1: Project setup + phone connection & initial UI ('Today: 0 m') [Completed]
- M2: Accessibility service, consent screen, background keep-alive guidance & debug panel [Completed]
- M3: Signal Lab for continuous vs snap feed experiment [Completed]
  - Signal Lab experiment screen & raw signal recorder
  - 4 candidate signal calculation engines (Delta sum, Position diff, Index changes, Swipe bursts)
  - Event Census extension & pattern classifier
  - Guided test runner with category presets
  - Compact report clipboard exporter
- M4: Counting engine, Room DB, filters & tests
- M5: Real UI (Home, per-app breakdown, 7/30-day history charts, settings, share card)
- M6: Reliability + ruler calibration, multi-device emulator testing
- M7: Play Store preparation, release bundle, policy declarations
