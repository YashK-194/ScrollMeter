package com.scrollodometer.app.ui

import com.scrollodometer.app.data.db.DailyAppScrollEntity
import com.scrollodometer.app.data.db.HourlyScrollEntity
import com.scrollodometer.app.data.db.MilestoneReachedEntity
import com.scrollodometer.app.engine.CountingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class DebugMetricsCheckTest {

    @Test
    fun testPercentageChangeCalculation() {
        val todayDist = 12.5
        val yestDist = 10.0
        val changePct = ((todayDist - yestDist) / yestDist) * 100.0
        assertEquals(25.0, changePct, 0.001)

        val todaySwipes = 45
        val yestSwipes = 30
        val swipesChangePct = ((todaySwipes - yestSwipes).toDouble() / yestSwipes.toDouble()) * 100.0
        assertEquals(50.0, swipesChangePct, 0.001)
    }

    @Test
    fun testZeroPreviousDayComparison() {
        val todayDist = 10.0
        val yestDist = 0.0
        val pctString = if (yestDist <= 0.0) {
            if (todayDist > 0.0) "+100.0%" else "0.0%"
        } else {
            "${((todayDist - yestDist) / yestDist) * 100.0}%"
        }
        assertEquals("+100.0%", pctString)
    }

    @Test
    fun testHourlyBucketsAccumulation() {
        val dateStr = "2026-03-31"
        val entities = listOf(
            HourlyScrollEntity("id1", dateStr, 9, "com.instagram.android", 5.5, 12),
            HourlyScrollEntity("id2", dateStr, 9, "com.android.chrome", 2.3, 5),
            HourlyScrollEntity("id3", dateStr, 14, "com.instagram.android", 10.0, 20)
        )

        val hour9Meters = entities.filter { it.hour == 9 }.sumOf { it.distanceMeters }
        val hour9Swipes = entities.filter { it.hour == 9 }.sumOf { it.swipesCount }

        assertEquals(7.8, hour9Meters, 0.001)
        assertEquals(17, hour9Swipes)
    }

    @Test
    fun testMilestoneStatusResolution() {
        val allMilestones = CountingEngine.ALL_MILESTONES
        val totalMetersToday = 100.0 // > 12, 30, 73, 93 (4 milestones)

        val reachedMilestones = allMilestones.filter { totalMetersToday >= it.thresholdMeters }
        assertEquals(4, reachedMilestones.size)
        assertTrue(reachedMilestones.any { it.id == "city_bus" })
        assertTrue(reachedMilestones.any { it.id == "statue_of_liberty" })
        assertFalse(reachedMilestones.any { it.id == "eiffel_tower" })
    }
}
