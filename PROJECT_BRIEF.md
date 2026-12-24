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
- minSdk: 28, compileSdk/targetSdk: 34 or 35 (latest stable)
- Architecture: MVVM / Unidirectional Data Flow with ViewModel & StateFlow
- App Registry Pattern: `com.scrollodometer.app.registry.SupportedAppRegistry`
- Manifest Declarations: `<queries>` HTTPS Intent action to discover installed browsers without `QUERY_ALL_PACKAGES`.
- Persistence: Room Database (storing daily totals per app)
- Release Build Policy: Passive scroll-only event policy (`TYPE_VIEW_SCROLLED`) for release builds.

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
- **Continuous Scrolling (Web Browsers, Home Feed, Explore Grid)**: Use Method A (reported pixel deltas).
- **Instagram Reels Counting Rule**: `androidx.viewpager.widget.ViewPager` -> 1 burst with real movement = 1 swipe; distance per swipe = screen/page height counted ONCE per burst (non-summing pairs, ignore zero-movement bursts).
- Rule resolution: `SupportedAppRegistry` maps `(package, view class) -> CountingRule`.
- Traps handled: nested scroll double-counting, auto-scrolling, back-to-top jumps, horizontal swipes, system UI, screen off/locked, undefined deltas. Excludes own app (`com.scrollodometer.app`), system UI (`com.android.systemui`), and launcher apps.

## Milestones Summary
- M1: Project setup + phone connection & initial UI ('Today: 0 m') [Completed]
- M2: Accessibility service, consent screen, background keep-alive guidance & debug panel [Completed]
- M3: Signal Lab, SupportedAppRegistry, Instagram Reels counting rules, browser HTTPS query declaration, UI measurability status [Completed]
- M4: Counting engine, Room DB, filters & tests
- M5: Real UI (Home, per-app breakdown, 7/30-day history charts, settings, share card)
- M6: Reliability + ruler calibration, multi-device emulator testing
- M7: Play Store preparation, release bundle, policy declarations
