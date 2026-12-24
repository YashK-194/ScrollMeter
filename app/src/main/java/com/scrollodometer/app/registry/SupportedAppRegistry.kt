package com.scrollodometer.app.registry

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.scrollodometer.app.lab.RecordedSignalEvent
import kotlin.math.abs

enum class MeasurabilityStatus(val statusText: String) {
    MEASURABLE("measurable"),
    NOT_MEASURABLE_YET("not measurable yet")
}

sealed class CountingRule {
    object ContinuousScroll : CountingRule()
    object InstagramReels : CountingRule()
    object Unmeasurable : CountingRule()
}

object SupportedAppRegistry {

    const val INSTAGRAM_PACKAGE = "com.instagram.android"
    const val INSTAGRAM_REELS_VIEW_PAGER = "androidx.viewpager.widget.ViewPager"

    val DEFAULT_KNOWN_BROWSERS = listOf(
        "com.android.chrome",
        "org.mozilla.firefox",
        "com.sec.android.app.sbrowser",
        "com.opera.browser",
        "com.brave.browser",
        "com.microsoft.emmx"
    )

    /**
     * Queries installed web browser package names using PackageManager with declared HTTPS intent.
     */
    fun queryInstalledBrowsers(context: Context?): List<String> {
        if (context == null) return emptyList()
        val pm = context.packageManager ?: return emptyList()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))

        return try {
            val resolvedList = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolvedList.mapNotNull { it.activityInfo?.packageName }
                .distinct()
                .filter { it != context.packageName }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Returns supported app packages: com.instagram.android and discovered browser packages.
     */
    fun getSupportedApps(context: Context? = null): List<String> {
        val browsers = queryInstalledBrowsers(context)
        val allBrowsers = if (browsers.isNotEmpty()) browsers else if (context == null) DEFAULT_KNOWN_BROWSERS else emptyList()
        return (listOf(INSTAGRAM_PACKAGE) + allBrowsers).distinct()
    }

    /**
     * Checks if a package is a supported app (Instagram or installed/known browser).
     */
    fun isSupportedApp(packageName: String?, context: Context? = null): Boolean {
        if (packageName.isNullOrBlank()) return false
        if (packageName == INSTAGRAM_PACKAGE) return true
        val browsers = queryInstalledBrowsers(context)
        if (browsers.contains(packageName)) return true
        if (browsers.isEmpty() && DEFAULT_KNOWN_BROWSERS.contains(packageName)) return true
        return false
    }

    /**
     * Returns a map of supported apps to their measurability status ("measurable" vs "not measurable yet").
     */
    fun getMeasurabilityStatusMap(context: Context? = null): Map<String, String> {
        val supported = getSupportedApps(context)
        return supported.associateWith { MeasurabilityStatus.MEASURABLE.statusText }
    }

    /**
     * Gets measurability status for any package name ("measurable" vs "not measurable yet").
     */
    fun getMeasurabilityStatus(packageName: String?, context: Context? = null): String {
        return if (isSupportedApp(packageName, context)) {
            MeasurabilityStatus.MEASURABLE.statusText
        } else {
            MeasurabilityStatus.NOT_MEASURABLE_YET.statusText
        }
    }

    /**
     * Implements rule resolution: package -> counting rule per scrolling view type.
     * Instagram ViewPager -> InstagramReels.
     * Supported app -> ContinuousScroll.
     * Unsupported / unknown app -> Unmeasurable.
     */
    fun resolveCountingRule(packageName: String?, className: String?, context: Context? = null): CountingRule {
        if (packageName.isNullOrBlank()) return CountingRule.Unmeasurable

        if (packageName == INSTAGRAM_PACKAGE) {
            if (className != null && className.contains("ViewPager")) {
                return CountingRule.InstagramReels
            }
            return CountingRule.ContinuousScroll
        }

        if (isSupportedApp(packageName, context)) {
            return CountingRule.ContinuousScroll
        }

        return CountingRule.Unmeasurable
    }

    /**
     * Instagram Reels rule evaluation for a single burst:
     * androidx.viewpager.widget.ViewPager -> 1 burst with real movement = 1 swipe;
     * distance per swipe = screen/page height counted ONCE per burst (non-summing pairs, ignore zero movement bursts).
     *
     * Returns Pair(swipeCount, distancePx)
     */
    fun evaluateInstagramReelsBurst(
        eventsInBurst: List<RecordedSignalEvent>,
        pageHeightPx: Int
    ): Pair<Int, Int> {
        if (eventsInBurst.isEmpty()) return Pair(0, 0)

        val hasRealMovement = eventsInBurst.any { event ->
            val dy = event.scrollDeltaY
            val sy = event.scrollY
            val idx = event.fromIndex
            (dy != null && abs(dy) > 0) || (sy != null && sy > 0) || (idx != null)
        }

        return if (hasRealMovement) {
            Pair(1, pageHeightPx)
        } else {
            Pair(0, 0)
        }
    }
}
