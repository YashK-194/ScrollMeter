package com.scrollodometer.app

import com.scrollodometer.app.lab.RecordedSignalEvent
import com.scrollodometer.app.registry.CountingRule
import com.scrollodometer.app.registry.SupportedAppRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportedAppRegistryTest {

    @Test
    fun getSupportedApps_includesInstagramAndBrowsers() {
        val supported = SupportedAppRegistry.getSupportedApps(null)
        assertTrue(supported.contains("com.instagram.android"))
        assertTrue(supported.contains("com.android.chrome"))
    }

    @Test
    fun isSupportedApp_validatesInstagramAndKnownBrowsers() {
        assertTrue(SupportedAppRegistry.isSupportedApp("com.instagram.android", null))
        assertTrue(SupportedAppRegistry.isSupportedApp("com.android.chrome", null))
        assertTrue(SupportedAppRegistry.isSupportedApp("org.mozilla.firefox", null))
        assertFalse(SupportedAppRegistry.isSupportedApp("com.unsupported.randomapp", null))
    }

    @Test
    fun getMeasurabilityStatus_returnsMeasurableOrNotMeasurableYet() {
        assertEquals("measurable", SupportedAppRegistry.getMeasurabilityStatus("com.instagram.android", null))
        assertEquals("measurable", SupportedAppRegistry.getMeasurabilityStatus("com.android.chrome", null))
        assertEquals("not measurable yet", SupportedAppRegistry.getMeasurabilityStatus("com.unknown.app", null))
    }

    @Test
    fun resolveCountingRule_mapsPackagesAndViewsCorrectly() {
        // Instagram ViewPager -> InstagramReels
        val instagramReelsRule = SupportedAppRegistry.resolveCountingRule(
            "com.instagram.android",
            "androidx.viewpager.widget.ViewPager",
            null
        )
        assertTrue(instagramReelsRule is CountingRule.InstagramReels)

        // Instagram RecyclerView -> ContinuousScroll
        val instagramFeedRule = SupportedAppRegistry.resolveCountingRule(
            "com.instagram.android",
            "androidx.recyclerview.widget.RecyclerView",
            null
        )
        assertTrue(instagramFeedRule is CountingRule.ContinuousScroll)

        // Chrome -> ContinuousScroll
        val chromeRule = SupportedAppRegistry.resolveCountingRule(
            "com.android.chrome",
            "android.webkit.WebView",
            null
        )
        assertTrue(chromeRule is CountingRule.ContinuousScroll)

        // Unknown package -> Unmeasurable
        val unknownRule = SupportedAppRegistry.resolveCountingRule(
            "com.unknown.app",
            "android.widget.ListView",
            null
        )
        assertTrue(unknownRule is CountingRule.Unmeasurable)
    }

    @Test
    fun evaluateInstagramReelsBurst_handlesRealMovementAndZeroMovement() {
        val pageHeight = 1920

        // Burst with real movement
        val eventsWithMovement = listOf(
            RecordedSignalEvent(timestamp = 1000L, packageName = "com.instagram.android", scrollDeltaY = 500),
            RecordedSignalEvent(timestamp = 1100L, packageName = "com.instagram.android", scrollDeltaY = 1080)
        )
        val (swipes1, dist1) = SupportedAppRegistry.evaluateInstagramReelsBurst(eventsWithMovement, pageHeight)
        assertEquals(1, swipes1)
        assertEquals(1920, dist1)

        // Burst with zero movement
        val eventsZeroMovement = listOf(
            RecordedSignalEvent(timestamp = 1000L, packageName = "com.instagram.android", scrollDeltaY = 0),
            RecordedSignalEvent(timestamp = 1100L, packageName = "com.instagram.android", scrollDeltaY = 0)
        )
        val (swipes2, dist2) = SupportedAppRegistry.evaluateInstagramReelsBurst(eventsZeroMovement, pageHeight)
        assertEquals(0, swipes2)
        assertEquals(0, dist2)
    }
}
