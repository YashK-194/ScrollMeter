package com.scrollodometer.app.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.scrollodometer.app.data.db.DailyAppScrollEntity
import com.scrollodometer.app.data.db.DailyScrollDao
import com.scrollodometer.app.registry.DynamicPageHeightLearner
import com.scrollodometer.app.registry.SupportedAppRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object CountingEngine {

    const val OWN_PACKAGE_NAME = "com.scrollodometer.app"
    const val SYSTEM_UI_PACKAGE = "com.android.systemui"

    private var dao: DailyScrollDao? = null
    private var settingsRepository: com.scrollodometer.app.data.SettingsRepository? = null
    private var scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var timeZone: TimeZone = TimeZone.getDefault()

    private var defaultLauncherPackage: String? = null
    private var lastReelsWindowOpenTimestamp: Long = 0L

    private var currentDateString: String = formatDate(System.currentTimeMillis())
    private var lastFlushTimestamp: Long = System.currentTimeMillis()
    private var unflushedEventCount: Int = 0

    private var isVerificationMode: Boolean = false

    private val bufferedMetrics = mutableMapOf<String, AppScrollMetrics>()
    private val _metricsFlow = MutableStateFlow<Map<String, AppScrollMetrics>>(emptyMap())
    val metricsFlow: StateFlow<Map<String, AppScrollMetrics>> = _metricsFlow.asStateFlow()

    data class AppScrollMetrics(
        val packageName: String,
        var appName: String,
        var scrollDistanceMeters: Double = 0.0,
        var scrollPixels: Long = 0L,
        var reelsPixels: Long = 0L,
        var reelsSwiped: Int = 0,
        var eventCount: Long = 0L,
        var lastUpdatedMs: Long = 0L,
    )

    fun init(dao: DailyScrollDao, context: Context? = null) {
        this.dao = dao
        context?.let {
            updateDefaultLauncher(it)
            settingsRepository = com.scrollodometer.app.data.SettingsRepository.getInstance(it)
        }
        scope.launch {
            loadTodayMetricsFromDao()
        }
    }

    suspend fun loadTodayMetricsFromDao() {
        val targetDao = dao ?: return
        try {
            val list = targetDao.getTodayAppTotalsList(currentDateString)
            list.forEach { entity ->
                if (!bufferedMetrics.containsKey(entity.packageName)) {
                    bufferedMetrics[entity.packageName] = AppScrollMetrics(
                        packageName = entity.packageName,
                        appName = entity.appName,
                        scrollDistanceMeters = entity.scrollDistanceMeters,
                        scrollPixels = entity.scrollPixels,
                        reelsPixels = 0L,
                        reelsSwiped = entity.reelsSwiped,
                        eventCount = entity.eventCount,
                        lastUpdatedMs = entity.lastUpdatedMs
                    )
                }
            }
            notifyMetricsChanged()
        } catch (_: Exception) {}
    }

    fun setVerificationMode(enabled: Boolean) {
        isVerificationMode = enabled
    }

    fun isVerificationMode(): Boolean = isVerificationMode

    fun getVerificationDistanceMeters(): Double {
        return bufferedMetrics[OWN_PACKAGE_NAME]?.scrollDistanceMeters ?: 0.0
    }

    fun resetVerificationDistance() {
        bufferedMetrics.remove(OWN_PACKAGE_NAME)
        notifyMetricsChanged()
    }

    fun resetTodayData() {
        bufferedMetrics.clear()
        unflushedEventCount = 0
        notifyMetricsChanged()
        val targetDao = dao
        val dateStr = currentDateString
        if (targetDao != null) {
            scope.launch {
                try {
                    targetDao.deleteTodayData(dateStr)
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun notifyMetricsChanged() {
        _metricsFlow.value = bufferedMetrics.toMap()
    }

    fun setDao(dao: DailyScrollDao?) {
        this.dao = dao
    }

    fun setCoroutineScope(coroutineScope: CoroutineScope) {
        this.scope = coroutineScope
    }

    fun setTimeZoneForTesting(tz: TimeZone) {
        this.timeZone = tz
        this.currentDateString = formatDate(System.currentTimeMillis())
    }

    fun updateDefaultLauncher(context: Context) {
        defaultLauncherPackage = try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolveInfo?.activityInfo?.packageName
        } catch (_: Exception) {
            null
        }
    }

    fun setLauncherPackageForTesting(packageName: String?) {
        defaultLauncherPackage = packageName
    }

    fun setDateStringForTesting(dateStr: String) {
        currentDateString = dateStr
    }

    fun onWindowStateChanged(
        packageName: String?,
        className: String? = null,
        timestampMs: Long = System.currentTimeMillis(),
    ) {
        if (packageName.isNullOrBlank()) return

        if ((packageName == SupportedAppRegistry.INSTAGRAM_PACKAGE) || (className?.contains("Reels", ignoreCase = true) == true)) {
            lastReelsWindowOpenTimestamp = timestampMs
        }
    }

    fun getLastReelsWindowOpenTimestamp(): Long = lastReelsWindowOpenTimestamp

    fun processScrollEvent(
        packageName: String?,
        dX: Int,
        dY: Int,
        ydpi: Float = 160.0f,
        timestampMs: Long = System.currentTimeMillis(),
        className: String? = null,
        learnedPageHeight: Int? = null,
    ): Boolean {
        // 0. Check settings pause tracking and ignored apps
        if (settingsRepository?.isTrackingPaused?.value == true) return false
        if (!packageName.isNullOrBlank() && settingsRepository?.isAppIgnored(packageName) == true) return false

        // 1. Exclude missing or own package (unless in verification mode), system UI, default launcher, recents
        if (packageName.isNullOrBlank()) return false
        if (packageName == OWN_PACKAGE_NAME && !isVerificationMode) return false
        if (packageName == SYSTEM_UI_PACKAGE) return false
        if (!defaultLauncherPackage.isNullOrEmpty() && packageName == defaultLauncherPackage) return false
        if (isKnownLauncher(packageName)) return false
        if (isRecents(className)) return false

        // 2. Exclude zero movement
        if (dY == 0) return false

        // 3. Exclude horizontal-dominant movement
        if (abs(dX) > abs(dY)) return false

        // 4. Determine page height for Reels
        val pageHeight = learnedPageHeight ?: DynamicPageHeightLearner.getLearnedPageHeight(1920)

        // 5. Reels-Entry Filter
        if ((packageName == SupportedAppRegistry.INSTAGRAM_PACKAGE) || (className?.contains("Reels", ignoreCase = true) == true)) {
            val timeSinceReelsOpen = timestampMs - lastReelsWindowOpenTimestamp
            if (timeSinceReelsOpen in 0..1000) {
                if (abs(dY) < 0.5 * pageHeight) {
                    // Drop partial movement within 1000ms after Reels opens
                    return false
                }
            }
        }

        // 6. Midnight Rollover Check
        checkMidnightRollover(timestampMs)

        // 7. Calculate pixel-to-meter distance
        val absDy = abs(dY)
        val meters = absDy.toDouble() / ydpi.toDouble() * 0.0254

        // 8. Update in-memory buffer
        val metrics = bufferedMetrics.getOrPut(packageName) {
            AppScrollMetrics(
                packageName = packageName,
                appName = getAppNameForPackage(packageName),
            )
        }

        metrics.scrollPixels += absDy
        metrics.scrollDistanceMeters += meters
        metrics.eventCount += 1
        metrics.lastUpdatedMs = timestampMs

        if (packageName == SupportedAppRegistry.INSTAGRAM_PACKAGE) {
            metrics.reelsPixels += absDy
            metrics.reelsSwiped = (metrics.reelsPixels / pageHeight).toInt()
        }

        unflushedEventCount++
        notifyMetricsChanged()

        // 9. Check memory buffering flush criteria (20 events or 5 seconds)
        val timeSinceLastFlush = timestampMs - lastFlushTimestamp
        if (unflushedEventCount >= 20 || timeSinceLastFlush >= 5000) {
            flush(timestampMs)
        }

        return true
    }

    fun flush(timestampMs: Long = System.currentTimeMillis()) {
        val targetDao = dao ?: return
        if (bufferedMetrics.isEmpty()) return

        val entitiesToFlush = bufferedMetrics.values.map { (pkgName, appName, scrollDistanceMeters, scrollPixels, _, reelsSwiped, eventCount, lastUpdatedMs) ->
            DailyAppScrollEntity(
                id = "${currentDateString}_${pkgName}",
                dateString = currentDateString,
                packageName = pkgName,
                appName = appName,
                scrollDistanceMeters = scrollDistanceMeters,
                scrollPixels = scrollPixels,
                reelsSwiped = reelsSwiped,
                eventCount = eventCount,
                lastUpdatedMs = lastUpdatedMs,
            )
        }

        lastFlushTimestamp = timestampMs
        unflushedEventCount = 0

        scope.launch {
            try {
                targetDao.upsertAppScrolls(entitiesToFlush)
            } catch (_: Exception) {
            }
        }
    }

    suspend fun flushSync(timestampMs: Long = System.currentTimeMillis()) {
        val targetDao = dao ?: return
        if (bufferedMetrics.isEmpty()) return

        val entitiesToFlush = bufferedMetrics.values.map { (pkgName, appName, scrollDistanceMeters, scrollPixels, _, reelsSwiped, eventCount, lastUpdatedMs) ->
            DailyAppScrollEntity(
                id = "${currentDateString}_${pkgName}",
                dateString = currentDateString,
                packageName = pkgName,
                appName = appName,
                scrollDistanceMeters = scrollDistanceMeters,
                scrollPixels = scrollPixels,
                reelsSwiped = reelsSwiped,
                eventCount = eventCount,
                lastUpdatedMs = lastUpdatedMs,
            )
        }

        lastFlushTimestamp = timestampMs
        unflushedEventCount = 0

        try {
            targetDao.upsertAppScrolls(entitiesToFlush)
        } catch (_: Exception) {
        }
    }

    private fun checkMidnightRollover(timestampMs: Long) {
        val eventDateString = formatDate(timestampMs)
        if (eventDateString != currentDateString) {
            flush(timestampMs)
            currentDateString = eventDateString
            bufferedMetrics.clear()
        }
    }

    private fun isKnownLauncher(packageName: String): Boolean {
        val knownLaunchers = setOf(
            "com.google.android.apps.nexuslauncher",
            "com.sec.android.app.launcher",
            "com.miui.home",
            "com.nova.launcher",
            "com.oppo.launcher",
            "com.vivo.launcher",
            "com.oneplus.launcher",
            "com.huawei.android.launcher",
        )
        return knownLaunchers.contains(packageName)
    }

    private fun isRecents(className: String?): Boolean {
        if (className != null) {
            return className.contains("Recents", ignoreCase = true) ||
                    className.contains("Overview", ignoreCase = true) ||
                    className.contains("Quickstep", ignoreCase = true)
        }
        return false
    }

    private fun getAppNameForPackage(packageName: String): String {
        return when (packageName) {
            SupportedAppRegistry.INSTAGRAM_PACKAGE -> "Instagram"
            "com.android.chrome" -> "Chrome"
            "org.mozilla.firefox" -> "Firefox"
            "com.sec.android.app.sbrowser" -> "Samsung Internet"
            "com.opera.browser" -> "Opera"
            "com.brave.browser" -> "Brave"
            "com.microsoft.emmx" -> "Edge"
            else -> packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    fun formatDate(timestampMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = this@CountingEngine.timeZone
        }
        return sdf.format(Date(timestampMs))
    }

    fun getBufferedMetrics(): Map<String, AppScrollMetrics> = bufferedMetrics.toMap()

    fun getCurrentDateString(): String = currentDateString

    fun getUnflushedEventCount(): Int = unflushedEventCount

    fun resetForTesting() {
        bufferedMetrics.clear()
        unflushedEventCount = 0
        isVerificationMode = false
        lastFlushTimestamp = System.currentTimeMillis()
        lastReelsWindowOpenTimestamp = 0L
        timeZone = TimeZone.getDefault()
        currentDateString = formatDate(System.currentTimeMillis())
        defaultLauncherPackage = null
        dao = null
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        notifyMetricsChanged()
    }
}
