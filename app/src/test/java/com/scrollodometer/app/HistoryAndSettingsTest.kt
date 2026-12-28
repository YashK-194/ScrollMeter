package com.scrollodometer.app

import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.data.db.DailyTotalAggregate
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.ui.theme.AppThemeMode
import com.scrollodometer.app.util.MilestoneRoadCalculator
import com.scrollodometer.app.util.UnitUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryAndSettingsTest {

    @Test
    fun testHistorySummaryMathCalculations() {
        val historyList = listOf(
            DailyTotalAggregate("2025-05-18", 1200.0, 50, 600000L, 60),
            DailyTotalAggregate("2025-05-17", 2400.0, 110, 1200000L, 130),
            DailyTotalAggregate("2025-05-16", 600.0, 20, 300000L, 30)
        )

        val total30DaysMeters = historyList.sumOf { it.totalDistanceMeters }
        assertEquals(4200.0, total30DaysMeters, 0.001)

        val avgDailyMeters = total30DaysMeters / historyList.size
        assertEquals(1400.0, avgDailyMeters, 0.001)

        val totalSwipes = historyList.sumOf {
            if (it.totalSwipesCount > 0) it.totalSwipesCount else it.totalReelsSwiped
        }
        assertEquals(220, totalSwipes)
    }

    @Test
    fun testEmptyHistorySummaryMathCalculations() {
        val emptyList = emptyList<DailyTotalAggregate>()

        val total30DaysMeters = emptyList.sumOf { it.totalDistanceMeters }
        assertEquals(0.0, total30DaysMeters, 0.001)

        val avgDailyMeters = if (emptyList.isEmpty()) 0.0 else total30DaysMeters / emptyList.size
        assertEquals(0.0, avgDailyMeters, 0.001)

        val totalSwipes = emptyList.sumOf {
            if (it.totalSwipesCount > 0) it.totalSwipesCount else it.totalReelsSwiped
        }
        assertEquals(0, totalSwipes)
    }

    @Test
    fun testThemeMatchedShareCardFormatting() {
        val metricDistanceStr = UnitUtils.formatDistance(1250.0, UnitSystem.METRIC)
        assertEquals("1.25 km", metricDistanceStr)

        val imperialDistanceStr = UnitUtils.formatDistance(1610.0, UnitSystem.IMPERIAL)
        assertEquals("1.00 mi", imperialDistanceStr)

        val landmark = UnitUtils.getLandmarkComparison(1250.0)
        assertNotNull(landmark)
        assertTrue(landmark.description.isNotEmpty())

        val roadState = MilestoneRoadCalculator.calculateRoadState(1250.0, 80)
        val latestMilestone = roadState.recentPassed.lastOrNull()?.name
        assertEquals("Burj Khalifa", latestMilestone)

        // Verify themes enum entries match expected active modes
        val creamBrownMode = AppThemeMode.CREAM_BROWN
        val blackWhiteMode = AppThemeMode.BLACK_WHITE
        assertEquals("CREAM_BROWN", creamBrownMode.name)
        assertEquals("BLACK_WHITE", blackWhiteMode.name)
    }

    @Test
    fun testDebugIsolationAndStatsReset() {
        // Verify com.scrollodometer.app.BuildConfig.DEBUG flag is defined
        val isDebug = com.scrollodometer.app.BuildConfig.DEBUG
        assertTrue("BuildConfig.DEBUG should be true in debug test build", isDebug)

        // Reset today's metrics and stats cleanly
        CountingEngine.resetTodayData()
        val metricsMap = CountingEngine.metricsFlow.value
        assertTrue("Metrics map should be empty after reset", metricsMap.isEmpty())
    }
}
