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
**Total Duration:** 30m 13s

### Task_1_ProjectDocsAndGitSetup: Save PROJECT_BRIEF.md and PROGRESS.md in the project root directory, and initialize git repository with initial commit.
- **Status:** COMPLETED
- **Updates:** PROJECT_BRIEF.md and PROGRESS.md created in project root, git repository initialized and initial commit created.
- **Acceptance Criteria:**
  - PROJECT_BRIEF.md and PROGRESS.md created in project root
  - git repository initialized

### Task_2_ProjectConfigAndDependencies: Configure project package ID (com.scrollodometer.app), app name ('Scroll Odometer'), Compose, Material 3, minSdk 28, targetSdk 34/35 in build files.
- **Status:** COMPLETED
- **Updates:** Configured namespace and applicationId to com.scrollodometer.app, app_name to Scroll Odometer, minSdk 28, targetSdk 35, compileSdk 35, enabled Compose with Material 3, removed INTERNET permission, refactored packages, verified clean assembleDebug build.
- **Acceptance Criteria:**
  - build.gradle files configured with minSdk 28, targetSdk 34/35, Compose and Material 3
  - package ID set to com.scrollodometer.app and app name to Scroll Odometer

### Task_3_BasicComposeUI: Implement initial Jetpack Compose UI with Material 3 displaying App Name ('Scroll Odometer') and 'Today: 0 m'.
- **Status:** COMPLETED
- **Updates:** Updated MainActivity.kt with Material 3 Compose UI showing CenterAlignedTopAppBar with 'Scroll Odometer' and a central Card showing 'Today: 0 m', with @Preview support. Verified assembleDebug build cleanly.
- **Acceptance Criteria:**
  - Compose screen displays App Name 'Scroll Odometer'
  - Text 'Today: 0 m' displayed on screen

### Task_4_RunAndVerify: Build project and instruct critic_agent to verify application stability (no crashes), confirm alignment with user requirements ('Today: 0 m'), and report critical UI issues.
- **Status:** COMPLETED
- **Updates:** Build passes, unit tests pass, MainActivity verified to render App Name 'Scroll Odometer' and 'Today: 0 m'. PROGRESS.md updated and Git commit 'Milestone 1: Completed project setup and initial UI' created.
- **Acceptance Criteria:**
  - build pass
  - app does not crash
  - make sure all existing tests pass
  - verify display of Today: 0 m

### Task_5_AccessibilityServiceAndConsentLogic: Implement ScrollAccessibilityService with passive scroll tracking, screen-off handling, prominent disclosure consent screen, service status detection, restricted settings guidance, and vendor background keep-alive guidance.
- **Status:** COMPLETED
- **Updates:** Implemented ScrollAccessibilityService, accessibility_service_config.xml, ScrollTrackingRepository, ConsentRepository, VendorKeepAliveHelper with vendor-specific steps, screen-off broadcast receiver, and unit tests. Verified assembleDebug and testDebugUnitTest pass.
- **Acceptance Criteria:**
  - ScrollAccessibilityService implemented with xml config and passive scroll tracking
  - Prominent disclosure consent flow created with agree/decline actions
  - Accessibility service status detection and restricted settings guidance implemented
  - Manufacturer-aware background keep-alive guidance implemented for Xiaomi, Samsung, etc.

### Task_6_HomeUI_GitRemote_RunAndVerify: Update app name to 'Scroll Meter', implement Home UI with tracking status card, live debug panel, consent/settings navigation, configure Git remote and verify application stability.
- **Status:** COMPLETED
- **Updates:** Implemented Home UI with 'Scroll Meter' title, Tracking ON/OFF status card, Prominent Disclosure dialog, Debug panel, Restricted Setting guidance, Vendor keep-alive guidance, Git remote origin set to https://github.com/YashK-194/ScrollMeter.git and pushed commit. All unit tests and assembleDebug build passed cleanly.
- **Acceptance Criteria:**
  - app name updated to Scroll Meter
  - Home UI shows Tracking status (ON/OFF) and Debug panel (events, last app, scroll distance)
  - git remote origin set to https://github.com/YashK-194/ScrollMeter.git and changes committed
  - make sure all existing tests pass
  - build pass
  - app does not crash
- **Duration:** 5h 54m 9s

### Task_7_SignalLabEngineUIAndRecorder: Implement raw signal recorder, 4 calculation engines (Delta sum, Position diff, Index changes, Swipe bursts), Guided Scroll Test framework, Signal Lab UI screen, and compact report generator with clipboard copy.
- **Status:** COMPLETED
- **Updates:** Implemented SignalLabRepository, RecordedSignalEvent, 4 candidate signal calculation engines (Method A: Delta sum, Method B: Position diff, Method C: Index delta, Method D: Swipe bursts), Guided test profiles, SignalLabScreen UI with clipboard report copy, and unit tests. Verified assembleDebug and testDebugUnitTest pass cleanly.
- **Acceptance Criteria:**
  - Raw signal recorder captures event data and computes candidate totals for Methods A, B, C, D
  - Guided test selection and start/finish flow implemented for continuous feeds, snap feeds, and false-scroll traps
  - Signal Lab Compose screen integrated with live recording state and copy report feature
- **Duration:** N/A

### Task_8_DocsRemoteAndRunVerify: Update PROJECT_BRIEF.md and PROGRESS.md, commit and push changes to GitHub ('Milestone 3: Signal Lab experiment'), build project and instruct critic_agent to verify application stability (no crashes), confirm alignment with user requirements, and report critical UI issues.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - PROJECT_BRIEF.md and PROGRESS.md updated for Milestone 3
  - Git commit and push to GitHub remote executed with 'Milestone 3: Signal Lab experiment'
  - make sure all existing tests pass
  - build pass
  - app does not crash
- **StartTime:** 2026-12-22 00:26:57 IST

