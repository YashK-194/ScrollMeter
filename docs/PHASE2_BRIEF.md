# PHASE 2 BRIEF: Scroll Meter Telemetry, DB Migration & Milestones

## Overview & Vision
Phase 2 upgrades **Scroll Meter** from single-metric daily scroll distance tracking to a multi-dimensional telemetry system. It introduces per-app and daily swipe counts, local 24-hour activity distribution, real-time landmark milestone reach timestamps, and yesterday comparison metrics—all processed 100% on-device while maintaining maximum privacy and performance.

---

## Phase 2 Milestone Roadmap & Order
1. **P2-M1: DB Migration 1->2 & Core Telemetry Engine** (*Task 23 - In Progress*)
   - Database schema upgrade (Room v1 -> v2).
   - Addition of `swipesCount` to `DailyAppScrollEntity`.
   - Addition of `HourlyScrollEntity` for 24-hour local bucketing (0..23).
   - Addition of `MilestoneReachedEntity` for landmark reach timestamps.
   - Continuous scroll burst swipe detection (<400ms inter-event gap) and snap feed page swipe detection.
   - Threshold engine for 12 real-world landmarks.
   - Comprehensive unit test suite (`MigrationTest`, `CountingEngineSwipeAndHourlyTest`).

2. **P2-M2: Yesterday Comparison Engine & Metrics Repository**
   - Repository layer integration for querying yesterday's metrics (`dateString - 1 day`).
   - Comparison math for scroll distance, swipe count, and percentage change.
   - UI state updates for home screen delta cards.

3. **P2-M3: Hourly Distribution Charting & Visual Telemetry UI**
   - M3 Expressive 24-hour bar chart displaying hourly scroll distance & swipe density.
   - Interactive hour selection with per-hour app breakdowns.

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

### 1. What Is Stored Today (Room Schema v1)
Currently, `DailyAppScrollEntity` stores daily aggregates per application with the following fields:
- `id` (String): Primary key formatted as `${dateString}_${packageName}`.
- `dateString` (String): Date formatted as `yyyy-MM-dd`.
- `packageName` (String): Package identifier (e.g., `com.instagram.android`).
- `appName` (String): Display name (e.g., `Instagram`).
- `scrollDistanceMeters` (Double): Accumulated scroll distance in meters.
- `scrollPixels` (Long): Raw accumulated vertical pixels.
- `reelsSwiped` (Int): Estimated reels/pages swiped for Instagram.
- `eventCount` (Long): Count of raw `TYPE_VIEW_SCROLLED` events.
- `lastUpdatedMs` (Long): Timestamp of last event flush.

### 2. What Is Missing Today (Identified Gaps)
- **Per-App & Daily Total Swipe Counts (`swipesCount`)**: No distinction between continuous micro-scrolls and deliberate swipe gestures across applications.
- **Local Hourly Buckets (0..23)**: No temporal distribution data. Daily totals are flat aggregates with no breakdown of when during the day scrolling occurred.
- **Milestone Reach Timestamps (`MilestoneReachedEntity`)**: No record of the exact time a user crossed landmark distance thresholds during their daily routine.
- **Yesterday Comparison Metrics**: No historical comparative metrics calculation (e.g., "+15% vs yesterday", "-200m vs yesterday").

---

## Detailed Telemetry & Algorithm Requirements

### 1. Continuous Scroll Swipe Detection (<400ms Inter-Event Gap)
- **Problem**: Continuous list scrolling (`RecyclerView`, `ScrollView`, `WebView`) generates dozens of raw `TYPE_VIEW_SCROLLED` events per finger flick.
- **Rule**: If the time gap between consecutive scroll events for a continuous feed is **less than 400ms**, they are grouped into **1 single swipe gesture**.
- **Logic**: A new swipe is counted when `currentEventTimestamp - lastEventTimestamp >= 400ms` (or on initial touch). Subsequent events within <400ms maintain the current swipe count.

### 2. Snap Feed (Reels) Swipe Detection
- **Rule**: For page-based snap feeds (e.g., Instagram Reels), **1 page change = 1 swipe**.
- **Logic**: Driven by page height threshold crossings. Each full page scrolled (`reelsSwiped`) increments `swipesCount` by 1.

### 3. 24-Hour Local Bucketing (0..23)
- **Rule**: All events are assigned to an hourly bucket (0..23) using the device local time zone.
- **Entity**: `HourlyScrollEntity` keyed by `${dateString}_${hour}_${packageName}`.
- **Metrics**: Distance in meters (`distanceMeters`) and swipe gestures (`swipesCount`) per hour per app.

### 4. Landmark Milestone Threshold Engine
- **Rule**: Detect when total daily distance across all apps crosses any of 12 landmark height/distance thresholds:
  1. **City bus**: 12m
  2. **Blue whale**: 30m
  3. **Taj Mahal**: 73m
  4. **Statue of Liberty**: 93m
  5. **Great Pyramid**: 139m
  6. **Eiffel Tower**: 330m
  7. **Empire State Building**: 443m
  8. **Burj Khalifa**: 828m
  9. **Golden Gate Bridge**: 2.7 km (2,700m)
  10. **Mount Everest**: 8.8 km (8,800m)
  11. **Marathon**: 42 km (42,000m)
  12. **ISS orbit altitude**: 400 km (400,000m)
- **Timestamping**: Record the exact timestamp (`reachedTimestampMs`) in `MilestoneReachedEntity` when a landmark threshold is first crossed on that day.
