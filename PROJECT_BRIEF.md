# PROJECT BRIEF: Scroll Meter

## Overview
"Scroll Meter" measures how far the user's thumb scrolls on their phone each day across supported apps and displays it as real-world distance (e.g., "1.4 km today = 1.7 Burj Khalifas"), with per-app breakdown, history, and a shareable daily card. Everything stays 100% on-device. Goal: Google Play Store publication.

## Scope & Supported Apps (Scope Reduction)
- **Supported Apps**: ONLY Instagram (`com.instagram.android`) and installed Web Browsers (e.g., Chrome, Firefox, Samsung Internet, Opera, Brave, Edge).
- YouTube and TikTok support are completely removed.
- All unsupported apps are explicitly classified as `"not measurable yet"` in the UI debug dashboard and registry.

## Repository & Remote
- Git Remote: `https://github.com/YashK-194/ScrollMeter.git`

## Target Audience & Compatibility
- Supported Devices: Every Android phone (all manufacturers, screen sizes, Android 9 / API 28 and up).
- Standard Android APIs with no vendor-specific hacks.
- Manufacturer-aware background keep-alive guidance (Samsung, Xiaomi/Poco, Oppo, Vivo, OnePlus, Huawei, Pixel).

## Tech Stack & Architecture
- Kotlin + Jetpack Compose (Material 3)
- minSdk: 28, compileSdk/targetSdk: 35 (latest stable)
- Architecture: MVVM / Unidirectional Data Flow with ViewModel & StateFlow
- App Registry Pattern: `com.scrollodometer.app.registry.SupportedAppRegistry`
- Dynamic Page Height Learner: `com.scrollodometer.app.registry.DynamicPageHeightLearner` (learns device page height dynamically per device from burst totals; never hard-coded)
- Manifest Declarations: `<queries>` HTTPS Intent action to discover installed browsers without `QUERY_ALL_PACKAGES`.
- Persistence: Room Database (`com.scrollodometer.app.data.db.AppDatabase`, `DailyAppScrollEntity`, `DailyScrollDao` storing daily totals per app in `scroll_odometer_db`).
- Counting Engine: `com.scrollodometer.app.engine.CountingEngine` (pixel math, filters, Reels-entry filter, dynamic page height swiped calculations, batched writes, midnight rollover).
- Known-Length Test List: `KnownLengthListScreen` & `KnownLengthVerificationActivity` with 50 items x 200dp = 10,000dp height verifying engine tracking accuracy within 2% error threshold.
- Navigation & Material 3 UI: `MainContainerScreen` with top app bar, `NavigationBar` tabs (Home, History, Settings), and `Crossfade(tween(300))` tab transitions.
- Light Theme Text Contrast Architecture: `Theme.kt` applies `toMaterialColorScheme()` mapping (`CreamBrownColors` -> `lightColorScheme`) and wraps theme with explicit `CompositionLocalProvider(LocalContentColor provides appColors.ink)` so all text elements inherit high-contrast `#3A2A1E` ink text even when system dark mode is active on phone.
- Redesigned Home Screen: 6 core sections: Header, HeroCard with yesterday comparisons, StatTiles2x2, 24-hour HourlyChartCard, ByAppCard, and MilestonesRoadSection.
- Restyled History Screen: `HistoryScreen` featuring custom `Canvas` 7-day bar chart with interactive bar tap selection tooltip (showing date, distance, swipes) and 30-day trend chart with smooth Canvas path.
- Restyled Settings Screen & Notch Controls: `SettingsScreen` with Theme selector (Warm Cream / Deep Dark), Floating Notch Card position preview (Side: Left/Right, Height fraction offset, pulse toggle) and disable toggle, overlay permission trigger, Metric/Imperial unit selector, per-app tracking toggles, tracking pause switch, data deletion confirmation dialog, and accessibility health check.
- Floating Notch System Overlay: `FloatingNotchService` (`WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`), `NotchPermissionActivity` & `NotchPermissionScreen` (plain language permission explanation & settings intent launch), translucent resting tab with 1Hz live distance updates, vertical edge drag, spring snap, side flip across screen centerline, system gesture exclusion (`setSystemGestureExclusionRects`), expanded opaque panel with live metrics, top apps breakdown & landmark progress, 5s auto-close timer, keyguard hiding (`KeyguardManager`), live milestone threshold pulse animation (3s expansion to 190dp with flag icon, landmark name, reached text, softly pulsing ring animation), respecting `isNotchPulseEnabled` preference.
- Theme-Matched Social Share Card Helper: `ShareCardHelper` rendering styled high-DPI 1080x1350 PNG achievement cards matching the active app theme (Warm Cream vs Deep Dark) saved to app cache directory (`cache/share_cards/`) and shared via system share sheet with `FileProvider` (`com.scrollodometer.app.fileprovider`).
- Isolated Debug Menu: `DebugToolsMenuScreen` gated under `com.scrollodometer.app.BuildConfig.DEBUG == true`, keeping release builds clean while providing access to Signal Lab Engine, Event Census Inspector, Known-Length Verification List, Raw Metrics Check Screen, and Reset Today Data / Reset Stats controls.
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds.

## Privacy & Security (Hard Constraints)
- 100% on-device data processing. NO internet permission (`android.permission.INTERNET` is forbidden).
- No ads, analytics, crash-reporting SDKs, or accounts.
- AccessibilityService: minimal and passive, listens ONLY to scroll events (`TYPE_VIEW_SCROLLED`) & window state changes.
- `canRetrieveWindowContent = false` (unless explicitly needed and approved).
- NEVER perform actions (no clicks, gestures, global actions, or overlays).
- Do NOT set `isAccessibilityTool = true`.
- Never read, log, or store screen text, content descriptions, or notifications. Only track package name, event type, numbers (scroll amounts, counts), and timestamps.
- Prominent disclosure + consent: full-screen explanation before system Accessibility settings, explicit "I agree" and "No thanks" options.
- Provide "Delete all my data" feature.

## Accuracy & Signal Design (Milestone 4 Architecture)
- Odometer concept: distance content moved (scrolling up and down both count).
- Convert pixels to real distance using actual screen density (`ydpi`) with `meters = abs(dY) / ydpi * 0.0254`. Sum of absolute dY.
- **Instagram Counting Rule**: Method A (sum of reported dY) across ALL surfaces: Reels (`ViewPager`), Home Feed (`RecyclerView`), Explore (`RecyclerView`).
- **Reels Swiped Calculation**: Reels swiped = total movement / learned page height (`pages`). Learned dynamically per device via `DynamicPageHeightLearner` from burst totals with fallback to screen height if unlearned.
- **Reels-Entry Filter**: Tracks `lastReelsWindowOpenTimestamp` on `TYPE_WINDOW_STATE_CHANGED`. Within 1000ms after entry, drops ONLY partial movement (`abs(dY) < 0.5 * learnedPageHeight`) while preserving full-page swipes (`abs(dY) >= 0.5 * learnedPageHeight`).
- **Memory Buffering & Batched Writes**: In-memory accumulation with batched flushes to Room DB every 5 seconds or 20 events.
- **Midnight Rollover**: Automatic rollover to new `yyyy-MM-dd` date string at midnight, flushing old date metrics and resetting memory buffers for the new date.
- **Filter Pipeline**: Excludes own app (`com.scrollodometer.app`), System UI (`com.android.systemui`), default launcher package (`ACTION_MAIN` + `CATEGORY_HOME`), Recents switcher window, horizontal-dominant movement (`abs(dX) > abs(dY)`), and zero-movement events (`dY == 0`).
- **Accuracy Regression Suite**: Verified 100% accuracy across tests: Instagram Reels 20/20 swipes counted, Known-Length List within 2% error, Idle = 0, Launcher = 0.
- **Phase 2 Milestone 1 Telemetry**: DB Migration 1->2 (`MIGRATION_1_2`), `swipesCount` tracking, 24 hourly buckets (`HourlyScrollEntity`), landmark milestone reach timestamps (`MilestoneReachedEntity`), and `DebugMetricsCheckScreen`.

## Milestones Summary
- M1: Project setup + phone connection & initial UI ('Today: 0 m') [Completed]
- M2: Accessibility service, consent screen, background keep-alive guidance & debug panel [Completed]
- M3: Signal Lab, SupportedAppRegistry, Instagram Method A on all surfaces, Dynamic Page Height Learner, R1/R2/R3 Retest Framework, browser HTTPS query declaration, UI measurability status [Completed]
- M4: Counting engine, Room DB, filters, unit tests, known-length test list verification screen & supported apps dashboard [Completed]
- M5: Real UI (Home, per-app breakdown, landmark comparisons, scroll vs swipes split, 7/30-day history charts, settings, share card) [Completed]
- P2-M1: DB Migration 1->2, Swipe & Hourly Telemetry, Debug Metrics Check Screen & Verification [Completed]
- P2-M2: Redesigned Home Screen & Milestone Road Calculator [Completed]
- P2-M3: Everything else restyled, history charts, settings, floating notch card, theme share card & debug isolation [Completed]
- P2-M4: Floating Notch Overlay Feature, Permission Flow, Drag, Expanded Panel & Settings Controls [Completed]
- P2-M5: Light theme text contrast fix, live milestone pulse on notch, and full accuracy regression [Completed]
- M6: Reliability + ruler calibration, multi-device emulator testing
- M7: Play Store preparation, release bundle, policy declarations
