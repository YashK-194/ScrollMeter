# PHASE 2 BRIEF: Scroll Meter Telemetry, DB Migration & Milestones

## Overview & Vision
Phase 2 upgrades **Scroll Meter** from single-metric daily scroll distance tracking to a multi-dimensional telemetry system. It introduces per-app and daily swipe counts, local 24-hour activity distribution, real-time landmark milestone reach timestamps, and yesterday comparison metrics—all processed 100% on-device while maintaining maximum privacy and performance.

---

## Phase 2 Milestone Roadmap & Order
1. **P2-M1: DB Migration 1->2 & Core Telemetry Engine** (*Task 23 & Task 24 - Completed*)
   - Database schema upgrade (Room v1 -> v2).
   - Addition of `swipesCount` to `DailyAppScrollEntity`.
   - Addition of `HourlyScrollEntity` for 24-hour local bucketing (0..23).
   - Addition of `MilestoneReachedEntity` for landmark reach timestamps.
   - Continuous scroll burst swipe detection (<400ms inter-event gap) and snap feed page swipe detection.
   - Threshold engine for 12 real-world landmarks.
   - Comprehensive unit test suite (`MigrationTest`, `CountingEngineSwipeAndHourlyTest`).

2. **P2-M2: Redesigned Home Screen & Design System** (*Task 26 - Completed*)
   - Redesigned 6-section Home Screen (`RedesignedHomeScreen.kt`).
   - HeroCard with count-up distance animation and yesterday comparison chip.
   - StatTiles2x2 grid (Total Swipes, Avg Swipe, Busiest Hour, Top App).
   - Hourly 24-bar distribution chart with peak label.
   - ByAppCard with real launcher app icons.
   - MilestonesRoadSection with left road lane, phone icon marker, and 12 landmark cards.

3. **P2-M3: Everything else restyled, history charts, settings, and debug isolation** (*Task 27 & Task 28 - Completed*)
   - Restyled History Screen (`HistoryScreen.kt`) with interactive 7-day bar selection tooltip overlay (date, distance, swipes) and 30-day Canvas trend curve.
   - Restyled Settings Screen (`SettingsScreen.kt`) with Theme preview selector (Warm Cream / Deep Dark), Floating Notch Card position controls, Unit selector, Per-app toggles, and isolated Debug Tools entry.
   - Isolated Debug Menu (`DebugToolsMenuScreen.kt`) gated under `BuildConfig.DEBUG == true`.
   - Theme-Matched Share Card Helper (`ShareCardHelper.kt`) rendering 1080x1350 PNG cards in Warm Cream vs Deep Dark styles with FileProvider integration.
   - Smooth `Crossfade(tween(300))` tab transition animations in `MainContainerScreen.kt`.

4. **P2-M4: Landmark Milestone Timestamps & Achievement UI**
   - Detailed landmark timeline screen showing exact reach timestamps (e.g., "Taj Mahal reached at 2:14 PM").
   - Enhanced social share cards incorporating landmark achievement timestamps and swipe counts.

5. **P2-M5: Phase 2 Verification & UX Polish**
   - Full end-to-end integration testing, UI animation polish, and memory performance verification.

6. **M6: Reliability + Ruler Calibration**
   - Multi-device emulator testing, screen density calibration tools, and long-running background service reliability checks.

7. **M7: Play Store Release Bundle & Policy Declarations**
   - Production AAB generation, ProGuard/R8 optimization rules, and Google Play Store compliance policy audit.

---

## Data Audit Report

### 1. What Is Stored Today (Room Schema v2)
`DailyAppScrollEntity` stores daily aggregates per application with the following fields:
- `id` (String): Primary key formatted as `${dateString}_${packageName}`.
- `dateString` (String): Date formatted as `yyyy-MM-dd`.
- `packageName` (String): Package identifier (e.g., `com.instagram.android`).
- `appName` (String): Display name (e.g., `Instagram`).
- `scrollDistanceMeters` (Double): Accumulated scroll distance in meters.
- `scrollPixels` (Long): Raw accumulated vertical pixels.
- `reelsSwiped` (Int): Estimated reels/pages swiped for Instagram.
- `eventCount` (Long): Count of raw `TYPE_VIEW_SCROLLED` events.
- `lastUpdatedMs` (Long): Timestamp of last event flush.
- `swipesCount` (Int): Total gesture swipe count.

`HourlyScrollEntity` stores 24-hour local distribution:
- `id` (String): Key formatted as `${dateString}_${hour}_${packageName}`.
- `dateString` (String): `yyyy-MM-dd`.
- `hour` (Int): Local hour (0..23).
- `packageName` (String): Package identifier.
- `appName` (String): Display name.
- `distanceMeters` (Double): Accumulated distance in that hour.
- `swipesCount` (Int): Gesture swipe count in that hour.
- `lastUpdatedMs` (Long): Timestamp.

`MilestoneReachedEntity` stores landmark timestamps:
- `id` (String): Key formatted as `${dateString}_${milestoneId}`.
- `dateString` (String): `yyyy-MM-dd`.
- `milestoneId` (String): Unique landmark key (e.g., `BURJ_KHALIFA`).
- `milestoneName` (String): Landmark name.
- `targetDistanceMeters` (Double): Threshold distance.
- `reachedTimestampMs` (Long): Exact timestamp when crossed.

---

## Detailed Telemetry & Algorithm Requirements

### 1. Continuous Scroll Swipe Detection (<400ms Inter-Event Gap)
- **Rule**: Group scroll events with inter-event gap <400ms into a single swipe gesture.
- **Logic**: A new swipe is counted when `currentEventTimestamp - lastEventTimestamp >= 400ms`.

### 2. Snap Feed (Reels) Swipe Detection
- **Rule**: 1 page change = 1 swipe based on dynamic page height crossings.

### 3. 24-Hour Local Bucketing (0..23)
- **Rule**: Map all events to local hour buckets (0..23) and record hourly distance & swipe density.

### 4. Landmark Milestone Threshold Engine
- **Rule**: Detect crossings of 12 landmark thresholds and record reach timestamps in `MilestoneReachedEntity`.
