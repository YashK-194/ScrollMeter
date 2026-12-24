package com.scrollodometer.app.registry

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.net.Uri

enum class MeasurabilityStatus(val statusText: String) {
    MEASURABLE("measurable"),
    NOT_MEASURABLE_YET("not measurable yet")
}

sealed class CountingRule {
    object ContinuousScroll : CountingRule() // Method A: sum of reported dY
    object Unmeasurable : CountingRule()
}

/**
 * Dynamically learns Reels / page height per device from burst totals.
 * Uses the mode of recorded burst totals (with binning for small variations)
 * and falls back to actual screen height if unlearned.
 */
object DynamicPageHeightLearner {
    private val burstTotals = mutableListOf<Int>()

    fun recordBurstTotal(sumDy: Int) {
        if (sumDy > 0) {
            burstTotals.add(sumDy)
        }
    }

    fun getLearnedPageHeight(fallbackScreenHeight: Int? = null): Int {
        if (burstTotals.isEmpty()) {
            return fallbackScreenHeight ?: getSystemScreenHeight()
        }
        // Group by 50px bin to find the most popular magnitude range, then take average of samples in that bin
        val mostPopularBin = burstTotals.groupBy { it / 50 }.maxByOrNull { it.value.size }?.value
        if (!mostPopularBin.isNullOrEmpty()) {
            val avg = mostPopularBin.average().toInt()
            if (avg > 0) return avg
        }
        val mode = burstTotals.groupBy { it }.maxByOrNull { it.value.size }?.key
        return mode ?: fallbackScreenHeight ?: getSystemScreenHeight()
    }

    private fun getSystemScreenHeight(): Int {
        return try {
            Resources.getSystem().displayMetrics.heightPixels
        } catch (_: Exception) {
            1920
        }
    }

    fun clear() {
        burstTotals.clear()
    }
}

object SupportedAppRegistry {

    const val INSTAGRAM_PACKAGE = "com.instagram.android"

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
        val allBrowsers = if (browsers.isNotEmpty()) browsers else DEFAULT_KNOWN_BROWSERS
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
     * Instagram (all surfaces: ViewPager, RecyclerView) -> ContinuousScroll (Method A: sum of reported dY).
     * Supported app -> ContinuousScroll.
     * Unsupported / unknown app -> Unmeasurable.
     */
    fun resolveCountingRule(packageName: String?, className: String?, context: Context? = null): CountingRule {
        if (packageName.isNullOrBlank()) return CountingRule.Unmeasurable

        if (packageName == INSTAGRAM_PACKAGE) {
            return CountingRule.ContinuousScroll
        }

        if (isSupportedApp(packageName, context)) {
            return CountingRule.ContinuousScroll
        }

        return CountingRule.Unmeasurable
    }
}
