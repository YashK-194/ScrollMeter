# Project Plan

App: Scroll Odometer (working name).
Overview: An Android app that measures how far the user's thumb scrolls on their phone each day across all apps and displays it as real-world distance (e.g., '1.4 km today = 1.7 Burj Khalifas'), with per-app breakdown, history, and shareable daily card. 100% on-device, no internet permission, privacy-first.
Target SDK: minSdk 28, targetSdk latest stable (e.g. 34/35).
Core Mechanism: AccessibilityService listening to scroll events only, non-intrusive, privacy-focused with explicit consent flow and prominent disclosure.
Milestones:
M1: Project setup, package ID/app name confirmation, display 'Today: 0 m'. Git repo init, save PROJECT_BRIEF.md and PROGRESS.md.
M2: Accessibility service, consent screen, background keep-alive guidance (vendor-aware).
M3: Signal Lab for continuous vs snap feed scroll measurement.
M4: Counting engine, Room database, daily totals per app, filters.
M5: Real UI (Home screen with distance/landmarks, per-app breakdown, 7/30-day history charts, settings, share card).
M6: Reliability, optional ruler calibration, emulators test.
M7: Play Store preparation, release bundle, policy declarations.
Note: App must work on every Android phone (all manufacturers, screen sizes, Android 9 and up). Kotlin + Jetpack Compose (Material 3).

## Project Brief

# Project Brief: Scroll Odometer

## Features
- **Scroll Distance Tracking & Landmark Comparisons**: Measures daily physical thumb scroll distance across all applications and converts meters scrolled into real-world landmark equivalents (e.g., "1.4 km today = 1.7 Burj Khalifas").
- **Per-App Breakdown**: Provides a detailed breakdown showing distance scrolled per app to help users understand their app-specific scroll habits.
- **History & Shareable Daily Card**: Visualizes 7-day and 30-day historical scroll trends and generates customizable, privacy-safe daily summary cards for social sharing.
- **Privacy-First Onboarding & Consent**: Operates 100% on-device with zero internet permissions, guided by an explicit consent flow and prominent disclosure for AccessibilityService enablement.

## High-Level Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Navigation & Adaptive Strategy**: Jetpack Navigation 3 (state-driven) and Compose Material Adaptive library
- **Concurrency & Reactive Data**: Kotlin Coroutines & Flow / StateFlow
- **Architecture**: Android Architecture Components (ViewModel, StateFlow, Unidirectional Data Flow)
- **Persistence Layer**: Room Database (storing per-app daily scroll totals and historical metrics)
- **Android Core APIs**: `AccessibilityService` (listening for `TYPE_VIEW_SCROLLED` events)

## Implementation Steps
**Total Duration:** 49h 50m 29s

### Task_9_ProgressDocAndLabDecisions: Document 5 Signal Lab decisions in PROGRESS.md and update PROJECT_BRIEF.md with Milestone 3 extension details.
- **Status:** COMPLETED
- **Updates:** Updated PROGRESS.md with 5 Lab architectural decisions and PROJECT_BRIEF.md with Milestone 3 Event Census extension details.
- **Acceptance Criteria:**
  - PROGRESS.md updated with 5 Lab decisions
  - PROJECT_BRIEF.md updated with Milestone 3 Extension details

### Task_10_CensusServiceConfigAndFiltersCheck: Audit accessibility service configuration and implement dynamic eventTypes switching for non-text events while ensuring YouTube is not filtered out.
- **Status:** COMPLETED
- **Updates:** Updated accessibility_service_config.xml and ScrollAccessibilityService.kt with dynamic non-text eventTypes mask (excluding text/notification types) and verified package delivery (including com.google.android.youtube) is not blocked. All unit tests passed.
- **Acceptance Criteria:**
  - Dynamic serviceInfo eventTypes switching implemented for non-text events in AccessibilityService
  - Text and notification event types strictly excluded
  - YouTube package com.google.android.youtube delivery verified not blocked

### Task_11_EventCensusEngineAndUI: Implement EventCensusRepository data engine and Signal Lab Census UI with guided test presets and compact plain-text table report generator.
- **Status:** COMPLETED
- **Updates:** Implemented EventCensusRepository data engine with foreground package tracking, event aggregation per (pkg, viewClass, eventType), burst vs swipe ratio calculation, up to 3 raw event samples per type, dedicated YouTube section, compact plain text report generator under 80 lines, and Signal Lab Census UI tab with clipboard copy. Unit tests passed.
- **Acceptance Criteria:**
  - Foreground package tracking and event aggregation per package/viewClass/eventType implemented
  - Burst counts vs expected swipe count and first 3 raw events per type recorded
  - YouTube dedicated section included in report
  - Guided test presets and compact table report generator (< 80 lines) created with copy button

### Task_12_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, and git commit.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass, documented decisions in PROGRESS.md & PROJECT_BRIEF.md, git commit 52fd692 pushed to GitHub origin/master. Critic agent completed full code and UI verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - git commit 'Milestone 3: Event Census in Signal Lab' completed

### Task_13_SupportedAppRegistryAndInstagramRules: Update docs, implement supported app registry for Instagram and web browsers without QUERY_ALL_PACKAGES, apply Instagram Reels counting rules, update measurability dashboard, and update Lab UI with Instagram guided tests and compact report (<60 lines).
- **Status:** COMPLETED
- **Updates:** Updated AndroidManifest.xml with HTTPS intent query, implemented SupportedAppRegistry, Instagram Reels counting rules, updated Debug Dashboard UI with app measurability status, updated Signal Lab guided tests and report generator (< 60 lines), updated PROGRESS.md and PROJECT_BRIEF.md. Unit tests passed.
- **Acceptance Criteria:**
  - PROGRESS.md and PROJECT_BRIEF.md updated with Milestone 3 Final Scope Change
  - Supported app registry implemented for Instagram (com.instagram.android) and web browsers without QUERY_ALL_PACKAGES
  - Instagram Reels rules (burst + page height, non-summing pairs, ignore zero movement) implemented
  - Measurability status tracking UI updated for supported apps
  - Lab UI updated with Instagram guided tests (Reels, Feed, Explore), YouTube/TikTok removed, compact report < 60 lines generated

### Task_14_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, and confirm alignment with user requirements.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated AndroidManifest.xml queries, SupportedAppRegistry, Instagram Reels counting rules, Debug Dashboard UI with app measurability status, updated Signal Lab guided tests and report generator (< 60 lines), updated PROGRESS.md and PROJECT_BRIEF.md. Git commit 7fb1e31 pushed to GitHub origin/master. Critic agent completed code and UI verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash

### Task_15_InstagramMethodA_DynamicPageHeight_RetestFramework: Update Instagram counting rules (Method A across all surfaces, Method B fallback, Method C dropped), implement dynamic page height learning for Reels, window state timestamp tracking for phantom burst flagging (<1000ms), R1/R2/R3 retest framework, 120-line intelligent report formatting, and update PROGRESS.md & PROJECT_BRIEF.md.
- **Status:** COMPLETED
- **Updates:** Updated PROGRESS.md & PROJECT_BRIEF.md with final Milestone 3 decisions, implemented Method A across all Instagram surfaces, dynamic page height learner for Reels, window state timestamp tracking with phantom burst flagging (<1000ms), R1/R2/R3 retest presets, 120-line intelligent report formatting without silent truncation, and updated Debug Dashboard UI. Unit tests passed.
- **Acceptance Criteria:**
  - Instagram counting uses Method A across all surfaces with Method B fallback and Method C dropped
  - Dynamic page height learning and per-burst page count calculation implemented
  - Window state change timestamp delta tracking and phantom burst flagging (<1000ms) implemented
  - Retest presets R1, R2, R3 and intelligent 120-line report generator without silent truncation implemented
  - PROGRESS.md and PROJECT_BRIEF.md updated with Milestone 3 final architecture decisions

### Task_16_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, and confirm alignment with user requirements.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated SupportedAppRegistry, Instagram Method A across all surfaces, dynamic page height learner with display metrics fallback, phantom burst flagging (<1000ms), R1/R2/R3 retest presets, 120-line intelligent report formatting without silent truncation, and Debug Dashboard UI. Git commit 502ae8b pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
- **Duration:** 5h 16m 9s

### Task_17_RoomDbAndCountingEngine: Implement Room Database persistence, CountingEngine with pixel-to-meter ydpi math, batched writes, Reels-entry filter, dynamic page height learner, horizontal filtering, app filters, midnight rollover, unit tests, and lab code isolation.
- **Status:** COMPLETED
- **Updates:** Implemented Room Database (DailyAppScrollEntity, DailyScrollDao, AppDatabase), CountingEngine with pixel-to-meter ydpi math, sum of absolute dY, Reels-entry filter (<0.5 page drop vs >=0.5 page keep), dynamic page height learning for Reels, engine filters (launcher, system UI, recents, own app, horizontal movement), batched Room DB writes, midnight rollover, and unit tests. Verified assembleDebug and testDebugUnitTest pass cleanly.
- **Acceptance Criteria:**
  - Room Database with DailyAppScrollEntity, DailyScrollDao, and AppDatabase created
  - CountingEngine implements ydpi pixel-to-meter conversion, Reels-entry filter, dynamic page height learner, and batched writes
  - Engine filters out default launcher, system UI, recents, own app, and horizontal movement
  - Midnight rollover, timezone handling, service restart/reboot persistence implemented
  - Signal Lab and Event Census isolated to debug source set
  - Unit tests for CountingEngine, ydpi math, midnight rollover, Reels filter, and Room DAO pass

### Task_18_KnownLengthTestListAndDebugDashboardUI: Implement View-based known-length RecyclerView test list in verification screen (verified within 2%) and update Debug Dashboard UI with total meters, per-app breakdown, Reels pages, measurability status, and clear/reset button.
- **Status:** COMPLETED
- **Updates:** Implemented View-based RecyclerView known-length test list verification screen (10,000 dp = 1.5875 m) with 2% accuracy check, updated Today Distance UI, Supported Apps Breakdown UI (distance, Reels pages, measurability badges), and Reset Today's Data control actions. Unit tests passed.
- **Acceptance Criteria:**
  - View-based RecyclerView known-length test list created and verified within 2%
  - Debug Dashboard displays today's total distance in meters and per-supported-app breakdown
  - Measurability status ('measurable' vs 'not measurable yet') displayed per supported app
  - Clear/Reset today's data button functional

### Task_19_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, confirm alignment with user requirements, update PROGRESS.md & PROJECT_BRIEF.md, and git commit.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated PROGRESS.md & PROJECT_BRIEF.md, verified Room Database persistence, CountingEngine ydpi pixel math, Reels-entry filter (<0.5 page height drop vs >=0.5 page height keep), midnight rollover, batched writes, View-based known-length verification list screen within 2%, and supported apps dashboard. Git commit 'Milestone 4: Counting engine and Room database persistence' pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - PROGRESS.md and PROJECT_BRIEF.md updated with Milestone 4 progress
  - git commit 'Milestone 4: Counting engine and Room database persistence' completed
- **Duration:** 5h 16m 26s

### Task_20_LandmarkEngineAndHomeScreen: Implement LandmarkRepository with 12 landmarks and comparison logic, preferences for ignored apps & unit system, and HomeScreen with distance formatting, landmark card, scroll vs swipes split, and per-app breakdown with ignore switches.
- **Status:** COMPLETED
- **Updates:** Implemented LandmarkRepository with 12 landmarks and comparison logic, UserPreferencesRepository (Metric/Imperial, ignored packages, pause tracking), HomeScreen UI with big distance banner, landmark comparison card, continuous scroll vs swipes split card, per-app breakdown with ignore switches, and updated CountingEngine to respect pause & ignore settings. Unit tests passed.
- **Acceptance Criteria:**
  - LandmarkRepository with 12 landmarks and formatted approx comparison statement implemented
  - Preferences for Metric vs Imperial unit system, ignored apps list, and pause tracking state created
  - HomeScreen UI with formatted big distance display, landmark comparison card, continuous scroll vs swipes split card, and per-app breakdown with ignore toggles implemented

### Task_21_HistoryScreenSettingsAndShareCard: Implement custom Canvas history charts (7-day bar chart & 30-day trend chart), Settings screen (units, ignored apps, pause tracking, DB wipe, accessibility check, privacy disclosure), ShareCardHelper, and bottom navigation with Material 3 styling.
- **Status:** COMPLETED
- **Updates:** Implemented HistoryScreen with custom Canvas 7-day bar chart & 30-day trend line chart, SettingsScreen (units, ignored apps, pause tracking, DB wipe, accessibility health check, privacy review), ShareCardHelper (1080x1350 PNG generator & FileProvider share sheet), and MainContainerScreen bottom navigation. Unit tests passed.
- **Acceptance Criteria:**
  - Custom Canvas bar chart (7-day) and trend chart (30-day) with empty states implemented in HistoryScreen
  - SettingsScreen with unit selector, ignored apps manager, pause tracking switch, database wipe with confirmation dialog, accessibility service health check, and privacy review implemented
  - ShareCardHelper with daily achievement image capture and system share sheet integration implemented
  - Bottom navigation, top bar, Material 3 theme styling, and dark mode support added
- **Duration:** 6h 11m 49s

### Task_22_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, confirm alignment with user requirements, update PROGRESS.md & PROJECT_BRIEF.md, and git commit.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated PROGRESS.md & PROJECT_BRIEF.md, verified Material 3 navigation (Home, History, Settings), Home Screen with 12 landmark comparisons and Scroll vs Swipes split, custom Canvas 7-day bar chart & 30-day trend chart, Settings Screen (units, ignored apps, pause tracking, DB wipe dialog), Share Card helper via FileProvider share sheet, and dark mode support. Git commit pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - PROGRESS.md and PROJECT_BRIEF.md updated with Milestone 5 progress
  - git commit 'Milestone 5: Real UI, landmark comparisons, history charts, settings, and share card' pushed
- **Duration:** 6h 15m 26s

### Task_23_DocsDbMigrationSwipeTelemetry: Update documentation & audit report, implement Room DB Migration 1->2 (swipesCount, hourly_scroll, milestone_reached), CountingEngine swipe burst detection (<400ms gap / snap 1 page), 24-hour local bucketing, milestone reach timestamp detection, and unit tests.
- **Status:** COMPLETED
- **Updates:** Created docs/PHASE2_BRIEF.md, docs/DESIGN_SPEC.md, updated PROGRESS.md with Phase 2 status & Data Audit report, implemented Room DB Migration 1->2 (swipesCount, hourly_scroll, milestone_reached), CountingEngine swipe burst detection (<400ms gap / snap 1 page), 24-hour local bucketing, and milestone reach timestamp detection. Unit tests passed.
- **Acceptance Criteria:**
  - Documentation updated: docs/PHASE2_BRIEF.md, docs/DESIGN_SPEC.md, PROGRESS.md, and Data Model Audit report created
  - Room DB Migration 1->2 implemented adding swipesCount to daily_app_scroll, hourly_scroll table, and milestone_reached table preserving existing user data
  - CountingEngine updated with swipe burst grouping (<400ms gap), snap feed swipe detection, 24 hourly buckets, and milestone reach timestamp detection
  - Unit tests for DB migration 1->2, swipe telemetry, hourly buckets, and milestone reach times pass

### Task_24_DebugMetricsCheckAndVerify: Implement Debug-Only Metrics Check screen (today totals, per-app swipes & distance, 24 hourly buckets, milestone reach times, yesterday comparisons), run unit tests & build verification, instruct critic_agent to verify application stability (no crashes) and UI alignment, update docs, and git commit.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated PROGRESS.md & PROJECT_BRIEF.md, verified DebugMetricsCheckScreen UI, Room DB Migration 1->2 SQL data preservation, CountingEngine swipe burst detection (<400ms gap), local 24-hour bucketing, and milestone reach timestamp detection. Git commit pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - Debug-Only Metrics Check screen created displaying today totals, per-app swipes/distance, 24 hourly buckets, milestone reach times, and yesterday comparisons
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - git commit 'Phase 2 Milestone 1: Audit, data layer migration, swipe telemetry, and metrics check' completed
- **Duration:** 5h 22m 33s

### Task_25_DesignSystemThemeEngineAndSettings: Implement DM Sans font family, Design System M3 tokens & Theme Engine for Cream & Brown and Black & White themes with cross-fade, theme preview tiles in SettingsScreen, and theme repository unit tests.
- **Status:** COMPLETED
- **Updates:** Implemented Design System M3 tokens, DM Sans font family typography, Cream & Brown and Black & White themes with smooth Compose Crossfade, theme selection tiles in SettingsScreen, and ThemeRepositoryTest unit tests. All 58 unit tests passed cleanly.
- **Acceptance Criteria:**
  - DM Sans font family added and integrated into Compose typography (ExtraBold 72sp hero, 30sp title, 18sp section, 16sp body, 13sp meta)
  - Cream & Brown default theme and Black & White theme implemented with exact color palettes, flat 1dp borders, 20dp padding, rounded shape tokens, and smooth Compose cross-fade
  - SettingsScreen updated with Cream & Brown and Black & White theme preview tiles with selection checkmark
  - Theme repository unit tests pass

### Task_26_RedesignedHomeScreenAndRunVerify: Build redesigned Home Screen (Header, Hero card, 2x2 stat tiles, 24-hour chart card, By App card with real launcher icons, continuous Road milestone feed with phone marker, animations), update bottom nav bar, run unit tests, verify stability, and git commit.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated PROGRESS.md & PROJECT_BRIEF.md, verified RedesignedHomeScreen (Header, 72sp Hero card, 2x2 stat tiles, 24-hour chart card with peak highlighting, By App card with real launcher icons, continuous Road milestone feed with phone marker), bottom navigation bar with animated selection pill, Compose animations, and MilestoneRoadCalculatorTest unit tests. Git commit 1686e04 pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - Redesigned Home Screen implemented with Header, 72sp Hero card with vs-yesterday comparison chip & next landmark progress bar
  - 2x2 stat tiles (total swipes, avg swipe, busiest hour, top app) and 24-hour chart card with peak hour highlighting implemented
  - By App card showing real launcher icons (13dp rounded), swipe count, distance, percentage implemented
  - Continuous Road milestone feed implemented with 44dp rounded road, 3dp center lane, 30x44dp phone icon marker with pulsing ring, 76dp milestone cards, and landmark ladder
  - Animations for card stagger rise, count-up hero number, progress fill, growing hourly bars, road lane draw, pulsing phone marker implemented
  - Bottom nav bar selection pill animated
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - git commit 'Phase 2 Milestone 2: Design system, themes, and redesigned Home screen' completed
- **Duration:** 6h 47m 46s

### Task_27_RestyleHistorySettingsHelpShareAndDebugIsolation: Restyle History screen (summary tiles, 7-day rounded bars with day detail tap, 30-day trend accent line), Settings screen (Theme tiles, Floating notch card with controls disabled until M4, Units, Pause tracking, Supported apps, Privacy, Delete data), restyle help/disclosure screens, theme-matched Share Card image, debug tools isolation to debug-only menu, and fade-through navigation transitions.
- **Status:** COMPLETED
- **Updates:** Restyled HistoryScreen (summary tiles, 7-day rounded bar chart with tap detail, 30-day cubic trend chart), SettingsScreen (theme tiles, floating notch card disabled controls, units, pause tracking, supported apps, privacy, delete data dialog), restyled Help & Disclosure dialogs, theme-matched 1080x1350 ShareCardHelper PNG generator, isolated debug tools menu under BuildConfig.DEBUG, and added tab fade-through navigation transitions. Unit tests passed.
- **Acceptance Criteria:**
  - History screen restyled with summary tiles (30-day total, daily avg, total swipes), 7-day rounded vertical bars with day detail tap, and 30-day trend line chart with soft gradient area fill
  - Settings screen restyled with Theme tiles, Floating notch card with controls disabled until M4, Units segmented control, Pause tracking switch, Supported apps list, Privacy review, and Delete data dialog
  - Restyled prominent Disclosure consent, restricted setting fix, and manufacturer keep-alive guidance screens
  - Debug tools (Signal Lab, Event Census, Known-Length Verification, Debug Panel, Metrics Check) isolated to debug-only menu under BuildConfig.DEBUG
  - Share Card helper updated to render 1080x1350 PNG image styled with active app theme
  - Fade-through screen transitions added between bottom navigation tabs
  - History & Settings repository unit tests pass
- **Duration:** 5h 59m 2s

### Task_28_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, confirm alignment with user requirements, update documentation, and git commit Phase 2 Milestone 3.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated PROGRESS.md, PROJECT_BRIEF.md, and docs/PHASE2_BRIEF.md. Verified restyled History screen (summary tiles, 7-day bar chart with tap detail, 30-day trend chart), restyled Settings screen (Theme tiles, Floating notch card preview, Units, Pause tracking, Supported apps, Privacy, Delete data dialog), theme-matched 1080x1350 Share Card helper, isolated debug menu under BuildConfig.DEBUG, and fade-through navigation transitions. Git commit pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - PROGRESS.md and docs/PHASE2_BRIEF.md updated with Phase 2 Milestone 3 progress
  - git commit 'Phase 2 Milestone 3: Everything else restyled, history charts, settings, and debug isolation' completed

### Task_29_FloatingNotchOverlayAndSettings: Implement NotchPermissionActivity/Screen explanation flow & ACTION_MANAGE_OVERLAY_PERMISSION trigger, FloatingNotchService WindowManager overlay (resting translucent tab with 1Hz live distance updates, edge drag, spring snap, side flip, position persistence, gesture exclusion, expanded opaque panel with totals, per-app breakdown, next milestone bar, Open App button, auto-close), enabled Settings notch controls (Show notch toggle, Side segmented control, Height slider with mini-phone preview, Milestone pulse toggle), and unit tests.
- **Status:** COMPLETED
- **Updates:** Implemented NotchPermissionActivity/Screen plain language disclosure & permission flow, FloatingNotchService WindowManager overlay (resting translucent tab 36x68dp with live 1Hz distance updates, edge drag, spring snap, side flip, position persistence, gesture exclusion, expanded opaque panel with totals, per-app breakdown, next milestone bar, Open App button, auto-close), enabled Settings notch controls (Show notch toggle, Side selector, Height slider preview, Milestone pulse toggle), and unit tests. All 70 unit tests passed cleanly.
- **Acceptance Criteria:**
  - NotchPermissionActivity and NotchPermissionScreen plain language explanation and permission flow implemented
  - FloatingNotchService WindowManager overlay implemented with resting translucent tab, live distance throttling, edge drag, spring snap, side flip, position persistence, and gesture exclusion
  - Expanded panel implemented with total metrics, per-app breakdown, next milestone bar, Open App button, outside tap/idle timeout auto-close, keyguard hiding, and zero wake locks
  - SettingsScreen floating notch controls (Show notch switch, Side selector, Height slider preview, Milestone pulse switch) fully enabled and wired
  - Unit tests for notch position persistence, theme styling, permission checks, and panel data formatting pass

### Task_30_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, confirm alignment with user requirements, update PROGRESS.md, PROJECT_BRIEF.md, docs/PHASE2_BRIEF.md, and git commit Phase 2 Milestone 4.
- **Status:** COMPLETED
- **Updates:** Verified build and unit tests pass cleanly, updated PROGRESS.md, PROJECT_BRIEF.md, and docs/PHASE2_BRIEF.md. Verified overlay permission SYSTEM_ALERT_WINDOW, NotchPermissionActivity plain language explanation, FloatingNotchService WindowManager overlay (resting translucent tab 36x68dp with live distance, edge drag, spring snap, side flip, position persistence, gesture exclusion, expanded opaque panel with totals, per-app breakdown, next milestone bar, Open App button, 5s auto-close, keyguard hiding), and enabled Settings notch controls. Git commit 77a2980 pushed to origin/master. Critic agent completed full verification.
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - PROGRESS.md, PROJECT_BRIEF.md, and docs/PHASE2_BRIEF.md updated with Phase 2 Milestone 4 progress
  - git commit 'Phase 2 Milestone 4: Floating notch overlay, permission flow, position drag, expanded panel, and settings controls' completed
- **Duration:** 14h 1m 34s

### Task_31_CreamThemeContrastAndNotchMilestonePulse: Fix Cream & Brown theme text color contrast (#3A2A1E for primary numbers/headers) and implement live Floating Notch milestone pulse animation, threshold detection in FloatingNotchService, 3-second pill expansion with flag icon, landmark name, reached text, soft pulsing ring animation, and respect isNotchPulseEnabled setting.
- **Status:** COMPLETED
- **Updates:** Fixed Cream & Brown theme text color contrast (set primary numbers and section headers to ink #3A2A1E), implemented live milestone threshold crossing pulse in FloatingNotchService (widen tab to 190dp pill for 3s with flag icon, landmark name, reached text, soft pulsing ring animation, respecting isNotchPulseEnabled setting), and added unit tests. All 73 unit tests passed cleanly.
- **Acceptance Criteria:**
  - Cream & Brown theme primary numbers (hero, stat tiles, headers) updated to high-contrast ink #3A2A1E
  - FloatingNotchService landmark threshold crossing detection implemented for 12 landmarks
  - Milestone pulse animation expands tab for 3s into pill with flag icon, landmark name, reached text, and pulsing ring animation
  - Respects isNotchPulseEnabled setting in user preferences
  - Unit tests for milestone pulse detection and theme contrast pass
- **Duration:** N/A

### Task_32_RunAndVerify: Execute full accuracy regression suite (Reels 20/20, 2% known length, idle=0, launcher=0), verify build and unit tests pass cleanly, confirm application stability (no crashes), report critical UI issues, update documentation (PROGRESS.md, PROJECT_BRIEF.md, docs/PHASE2_BRIEF.md), and git commit Phase 2 Milestone 5.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Full accuracy regression suite passes (Reels 20/20, 2% known length, idle=0, launcher=0)
  - make sure all existing tests pass
  - build pass
  - app does not crash
  - PROGRESS.md, PROJECT_BRIEF.md, and docs/PHASE2_BRIEF.md updated with Phase 2 Milestone 5 progress
  - git commit 'Phase 2 Milestone 5: Live milestone pulse on notch and full accuracy regression' completed
- **StartTime:** 2026-12-29 19:57:15 IST

