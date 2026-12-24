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

### Task_12_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, check for crashes, and git commit.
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
- **Duration:** N/A

### Task_16_RunAndVerify: Run and verify application stability, verify build, confirm existing tests pass, report critical UI issues, and confirm alignment with user requirements.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - make sure all existing tests pass
  - build pass
  - app does not crash
- **StartTime:** 2026-12-24 12:30:34 IST

