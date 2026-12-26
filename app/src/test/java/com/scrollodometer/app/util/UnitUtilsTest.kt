package com.scrollodometer.app.util

import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitUtilsTest {

    @Test
    fun testFormatDistanceMetric() {
        assertEquals("0.0 m", UnitUtils.formatDistance(0.0, UnitSystem.METRIC))
        assertEquals("450.5 m", UnitUtils.formatDistance(450.5, UnitSystem.METRIC))
        assertEquals("1.42 km", UnitUtils.formatDistance(1420.0, UnitSystem.METRIC))
    }

    @Test
    fun testFormatDistanceImperial() {
        assertEquals("0 ft", UnitUtils.formatDistance(0.0, UnitSystem.IMPERIAL))
        assertEquals("328 ft", UnitUtils.formatDistance(100.0, UnitSystem.IMPERIAL))
        assertEquals("1.00 mi", UnitUtils.formatDistance(1609.344, UnitSystem.IMPERIAL))
        assertEquals("1.24 mi", UnitUtils.formatDistance(2000.0, UnitSystem.IMPERIAL))
    }

    @Test
    fun testLandmarkComparison() {
        assertEquals("Taj Mahal", UnitUtils.getLandmarkComparison(50.0).name)
        assertEquals("Statue of Liberty", UnitUtils.getLandmarkComparison(100.0).name)
        assertEquals("Big Ben", UnitUtils.getLandmarkComparison(140.0).name)
        assertEquals("Space Needle", UnitUtils.getLandmarkComparison(200.0).name)
        assertEquals("Eiffel Tower", UnitUtils.getLandmarkComparison(450.0).name)
        assertEquals("Empire State Building", UnitUtils.getLandmarkComparison(600.0).name)
        assertEquals("Burj Khalifa", UnitUtils.getLandmarkComparison(1400.0).name)
        assertEquals("Golden Gate Bridge", UnitUtils.getLandmarkComparison(2800.0).name)
        assertEquals("Mount Fuji", UnitUtils.getLandmarkComparison(5000.0).name)
        assertEquals("Mount Everest", UnitUtils.getLandmarkComparison(10000.0).name)
        assertEquals("Deep Sea Trench", UnitUtils.getLandmarkComparison(15000.0).name)
        assertEquals("Marathon", UnitUtils.getLandmarkComparison(50000.0).name)
    }
}
