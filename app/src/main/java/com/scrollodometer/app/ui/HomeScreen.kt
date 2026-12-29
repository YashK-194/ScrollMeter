package com.scrollodometer.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.engine.CountingEngine

/**
 * Main Home Screen for Scroll Meter app.
 * Delegates to [RedesignedHomeScreen].
 */
@Composable
fun HomeScreen(
    totalMeters: Double,
    totalSwipes: Int,
    yesterdayMeters: Double?,
    yesterdaySwipes: Int?,
    hourlyMap: Map<Int, Double>,
    appMetricsList: List<CountingEngine.AppScrollMetrics>,
    reachedMilestonesMap: Map<String, Long>,
    unitSystem: UnitSystem,
    isTrackingOn: Boolean,
    isTrackingPaused: Boolean,
    onTogglePause: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RedesignedHomeScreen(
        totalMeters = totalMeters,
        totalSwipes = totalSwipes,
        yesterdayMeters = yesterdayMeters,
        yesterdaySwipes = yesterdaySwipes,
        hourlyMap = hourlyMap,
        appMetricsList = appMetricsList,
        reachedMilestonesMap = reachedMilestonesMap,
        unitSystem = unitSystem,
        isTrackingOn = isTrackingOn,
        isTrackingPaused = isTrackingPaused,
        onTogglePause = onTogglePause,
        onOpenAccessibility = onOpenAccessibility,
        onShareClick = onShareClick,
        modifier = modifier
    )
}
