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
        assertEquals("City bus", UnitUtils.getLandmarkComparison(15.0).name)
        assertEquals("Blue whale", UnitUtils.getLandmarkComparison(40.0).name)
        assertEquals("Taj Mahal", UnitUtils.getLandmarkComparison(75.0).name)
        assertEquals("Statue of Liberty", UnitUtils.getLandmarkComparison(100.0).name)
        assertEquals("Great Pyramid", UnitUtils.getLandmarkComparison(150.0).name)
        assertEquals("Eiffel Tower", UnitUtils.getLandmarkComparison(350.0).name)
        assertEquals("Empire State Building", UnitUtils.getLandmarkComparison(500.0).name)
        assertEquals("Burj Khalifa", UnitUtils.getLandmarkComparison(1000.0).name)
        assertEquals("Golden Gate Bridge", UnitUtils.getLandmarkComparison(3000.0).name)
        assertEquals("Mount Everest", UnitUtils.getLandmarkComparison(10000.0).name)
        assertEquals("Marathon", UnitUtils.getLandmarkComparison(50000.0).name)
        assertEquals("ISS orbit altitude", UnitUtils.getLandmarkComparison(500000.0).name)
    }
}
