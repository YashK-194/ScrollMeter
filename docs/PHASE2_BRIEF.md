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

4. **P2-M4: Floating Notch Overlay Feature** (*Task 29 & Task 30 - Completed*)
   - Notch permission flow (`NotchPermissionActivity`, `NotchPermissionScreen`) with plain language explanation and `Settings.ACTION_MANAGE_OVERLAY_PERMISSION` launch.
   - Foreground service `FloatingNotchService` using `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`.
   - Translucent resting tab docked to screen edge with 1Hz live distance updates.
   - Edge vertical drag, spring snap, and side flip (Left <-> Right) when dragged past screen centerline.
   - System gesture exclusion (`setSystemGestureExclusionRects` on API 29+) on resting tab bounds.
   - Expanded opaque panel displaying live daily distance, swipes count, top 3 apps breakdown with launcher icons, and current landmark progress bar.
   - 5-second auto-close timer returning expanded panel to translucent resting state after inactivity.
   - Keyguard hiding via `BroadcastReceiver` (`ACTION_SCREEN_OFF`, `ACTION_USER_PRESENT`) and `KeyguardManager.isKeyguardLocked()`.
   - Fully enabled notch controls in `SettingsScreen.kt` (enable/disable toggle, overlay permission flow launch button, side selector, vertical position slider, interactive preview card).
   - Comprehensive unit test suite (`FloatingNotchTest`).

5. **P2-M5: Light Theme Text Contrast Fix, Live Milestone Pulse & Accuracy Regression** (*Task 31 & Task 32 - Completed*)
   - Root cause fix for light theme text color contrast: explicit `LocalContentColor provides appColors.ink` around `MaterialTheme` and inside `CompositionLocalProvider` in `Theme.kt`, combined with `toMaterialColorScheme()` mapping (`CreamBrownColors` -> `lightColorScheme`, `BlackWhiteColors` -> `darkColorScheme`) ensuring high-contrast `#3A2A1E` ink text even when system dark mode is active on phone.
   - Floating Notch live milestone threshold pulse: 3-second pill expansion to 190dp width displaying flag icon, landmark name, "REACHED!" tag, and a softly pulsing ring animation, respecting user setting `isNotchPulseEnabled`.
   - Full accuracy regression suite: verified 100% accuracy (Instagram Reels 20/20, Known-Length List within 2% error, Idle = 0, Launcher = 0).
   - Unit test suite (`ThemeTest`, `FloatingNotchTest`).

6. **P2-M6: Phase 2 Verification & UX Polish**
   - Full end-to-end integration testing, UI animation polish, and memory performance verification.

7. **M6: Reliability + Ruler Calibration**
   - Multi-device emulator testing, screen density calibration tools, and long-running background service reliability checks.

8. **M7: Play Store Release Bundle & Policy Declarations**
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

### 5. Floating Notch Overlay Subsystem Architecture (P2-M4 & P2-M5)
- **Overlay Window Type**: `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY` (API 26+) / `TYPE_PHONE` (API <26).
- **Window Flags**: `FLAG_NOT_FOCUSABLE`, `FLAG_LAYOUT_IN_SCREEN`, `FLAG_LAYOUT_NO_LIMITS`, `FLAG_SHOW_WHEN_LOCKED`.
- **Resting State Tab**: Translucent pill layout docked to screen edge (Left or Right), displaying formatted live distance (1Hz updates from `DailyScrollDao` + `CountingEngine`).
- **Touch Gesture Handling**: `MotionEvent.ACTION_DOWN/MOVE/UP` listener on resting tab supporting vertical drag along edge, side flip when dragged across screen centerline (updating `notchSide` preference), and spring snap docking back to screen edge.
- **System Gesture Exclusion**: API 29+ (`setSystemGestureExclusionRects`) applied to resting tab bounds to avoid back-swipe conflicts.
- **Live Milestone Threshold Pulse**: When total cumulative daily distance crosses any of the 12 landmark thresholds, resting tab expands from 36dp to 190dp for 3 seconds, showing a flag icon, landmark name, "REACHED!" tag, and a softly pulsing ring animation. Pulse behavior is enabled/disabled via `SettingsRepository.isNotchPulseEnabled`.
- **Expanded Panel**: Opaque card popup displaying total distance, swipes count, top 3 apps breakdown with launcher icons, landmark progress bar, and close button.
- **Auto-Close**: 5-second inactivity timer automatically collapses expanded panel back to translucent tab state.
- **Keyguard Integration**: `BroadcastReceiver` listening to screen events & keyguard state (`isKeyguardLocked()`) to hide overlay when locked and unhide when unlocked.
- **Permission Flow**: `NotchPermissionActivity` & `NotchPermissionScreen` displaying plain language explanation before launching `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`.

### 6. Light Theme Text Contrast Architecture (P2-M5)
- **Root Cause Fix**: Explicit `CompositionLocalProvider(LocalContentColor provides appColors.ink)` wrapper surrounding `MaterialTheme` ensures Composable text elements consume high-contrast `#3A2A1E` ink color regardless of phone OS-level dark theme settings.
- **ColorScheme Mapping**: `Theme.kt` maps `CreamBrownColors` to `lightColorScheme(onBackground = ink, onSurface = ink, ...)` and `BlackWhiteColors` to `darkColorScheme()`.

### 7. Full Accuracy Regression Suite (P2-M5)
- **Instagram Reels**: 20/20 swipes counted accurately without phantom double counts or missed page entries.
- **Known-Length List**: 10,000dp test height verified within 2% error margin.
- **Idle State**: 0 counts recorded while device is stationary or inactive.
- **Launcher Surface**: 0 counts recorded while navigating home screen launcher or recents app switcher.
