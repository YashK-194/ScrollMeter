package com.scrollodometer.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MilestoneRoadCalculatorTest {

    @Test
    fun `calculateRoadState with 0 meters returns 0 passed and 3 upcoming`() {
        val state = MilestoneRoadCalculator.calculateRoadState(
            totalMeters = 0.0,
            totalSwipes = 0
        )

        assertEquals(0, state.recentPassed.size)
        assertEquals(3, state.upcoming.size)
        assertEquals("City bus", state.upcoming[0].name)
        assertEquals("Blue whale", state.upcoming[1].name)
        assertEquals("Taj Mahal", state.upcoming[2].name)
        assertNotNull(state.nextLandmark)
        assertEquals("City bus", state.nextLandmark?.name)
        assertEquals(12.0, state.distanceToNextLandmarkMeters, 0.001)
        assertEquals(0f, state.progressToNextLandmarkRatio, 0.001f)
    }

    @Test
    fun `calculateRoadState with 50 meters returns 2 passed and 3 upcoming`() {
        val reachedTimestamps = mapOf(
            "city_bus" to 1700000000000L,
            "blue_whale" to 1700003600000L
        )

        val state = MilestoneRoadCalculator.calculateRoadState(
            totalMeters = 50.0,
            totalSwipes = 250,
            reachedTimestamps = reachedTimestamps
        )

        assertEquals(2, state.recentPassed.size)
        assertEquals("City bus", state.recentPassed[0].name)
        assertEquals(1700000000000L, state.recentPassed[0].reachedTimestampMs)
        assertEquals("Blue whale", state.recentPassed[1].name)
        assertEquals(1700003600000L, state.recentPassed[1].reachedTimestampMs)

        assertEquals(3, state.upcoming.size)
        assertEquals("Taj Mahal", state.upcoming[0].name)
        assertEquals(23.0, state.upcoming[0].remainingDistanceMeters, 0.001)
        assertEquals("Statue of Liberty", state.upcoming[1].name)
        assertEquals("Great Pyramid", state.upcoming[2].name)

        assertEquals("Taj Mahal", state.nextLandmark?.name)
        assertEquals(23.0, state.distanceToNextLandmarkMeters, 0.001)
    }

    @Test
    fun `calculateRoadState with 1000 meters returns exactly 3 recent passed and 3 upcoming`() {
        val state = MilestoneRoadCalculator.calculateRoadState(
            totalMeters = 1000.0,
            totalSwipes = 4500
        )

        // Passed landmarks for 1000m: City bus(12), Blue whale(30), Taj Mahal(73), Statue of Liberty(93),
        // Great Pyramid(139), Eiffel Tower(330), Empire State Building(443), Burj Khalifa(828). Total 8.
        // Recent passed takes last 3: Eiffel Tower, Empire State Building, Burj Khalifa
        assertEquals(3, state.recentPassed.size)
        assertEquals("Eiffel Tower", state.recentPassed[0].name)
        assertEquals("Empire State Building", state.recentPassed[1].name)
        assertEquals("Burj Khalifa", state.recentPassed[2].name)

        // Upcoming landmarks for 1000m: Golden Gate Bridge(2700), Mount Everest(8800), Marathon(42000), ISS orbit(400000)
        // Take 3: Golden Gate Bridge, Mount Everest, Marathon
        assertEquals(3, state.upcoming.size)
        assertEquals("Golden Gate Bridge", state.upcoming[0].name)
        assertEquals(1700.0, state.upcoming[0].remainingDistanceMeters, 0.001)
        assertEquals("Mount Everest", state.upcoming[1].name)
        assertEquals("Marathon", state.upcoming[2].name)

        assertEquals("Golden Gate Bridge", state.nextLandmark?.name)
        assertEquals(1700.0, state.distanceToNextLandmarkMeters, 0.001)
    }

    @Test
    fun `calculateRoadState with 500000 meters passed all landmarks`() {
        val state = MilestoneRoadCalculator.calculateRoadState(
            totalMeters = 500000.0,
            totalSwipes = 250000
        )

        assertEquals(3, state.recentPassed.size)
        assertEquals("Mount Everest", state.recentPassed[0].name)
        assertEquals("Marathon", state.recentPassed[1].name)
        assertEquals("ISS orbit altitude", state.recentPassed[2].name)

        assertEquals(0, state.upcoming.size)
        assertNull(state.nextLandmark)
        assertEquals(0.0, state.distanceToNextLandmarkMeters, 0.001)
        assertEquals(1f, state.progressToNextLandmarkRatio, 0.001f)
    }
}
