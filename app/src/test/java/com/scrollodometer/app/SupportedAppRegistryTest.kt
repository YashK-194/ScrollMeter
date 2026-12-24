package com.scrollodometer.app

import com.scrollodometer.app.registry.CountingRule
import com.scrollodometer.app.registry.DynamicPageHeightLearner
import com.scrollodometer.app.registry.SupportedAppRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SupportedAppRegistryTest {

    @Before
    fun setUp() {
        DynamicPageHeightLearner.clear()
    }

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
    fun resolveCountingRule_appliesMethodAToAllInstagramViewsAndBrowsers() {
        // Instagram ViewPager -> Method A (ContinuousScroll)
        val instagramViewPagerRule = SupportedAppRegistry.resolveCountingRule(
            "com.instagram.android",
            "androidx.viewpager.widget.ViewPager",
            null
        )
        assertTrue(instagramViewPagerRule is CountingRule.ContinuousScroll)

        // Instagram RecyclerView -> Method A (ContinuousScroll)
        val instagramRecyclerViewRule = SupportedAppRegistry.resolveCountingRule(
            "com.instagram.android",
            "androidx.recyclerview.widget.RecyclerView",
            null
        )
        assertTrue(instagramRecyclerViewRule is CountingRule.ContinuousScroll)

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
    fun dynamicPageHeightLearner_learnsPageHeightFromBurstTotalsWithFallback() {
        // Unlearned state: returns fallback screen height
        val fallback = 2400
        assertEquals(fallback, DynamicPageHeightLearner.getLearnedPageHeight(fallback))

        // Record burst totals: 2043px, 2043px, 2043px, 1000px
        DynamicPageHeightLearner.recordBurstTotal(2043)
        DynamicPageHeightLearner.recordBurstTotal(2043)
        DynamicPageHeightLearner.recordBurstTotal(2043)
        DynamicPageHeightLearner.recordBurstTotal(1000)

        // Learned page height should be mode (2043)
        assertEquals(2043, DynamicPageHeightLearner.getLearnedPageHeight(fallback))

        // Clear resets learner
        DynamicPageHeightLearner.clear()
        assertEquals(fallback, DynamicPageHeightLearner.getLearnedPageHeight(fallback))
    }
}
