package com.scrollodometer.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ScrollTrackingRepositoryTest {

    @Before
    fun setUp() {
        ScrollTrackingRepository.resetStats()
        ScrollTrackingRepository.setServiceActive(false)
    }

    @Test
    fun testInitialState() {
        assertFalse(ScrollTrackingRepository.isServiceActive.value)
        assertEquals(0L, ScrollTrackingRepository.totalEventsCount.value)
        assertEquals("", ScrollTrackingRepository.lastAppPackage.value)
        assertEquals(0, ScrollTrackingRepository.lastScrollAmountPx.value)
        assertEquals(0L, ScrollTrackingRepository.todayTotalScrollPx.value)
    }

    @Test
    fun testServiceActiveState() {
        ScrollTrackingRepository.setServiceActive(true)
        assertTrue(ScrollTrackingRepository.isServiceActive.value)

        ScrollTrackingRepository.setServiceActive(false)
        assertFalse(ScrollTrackingRepository.isServiceActive.value)
    }

    @Test
    fun testRecordScroll() {
        ScrollTrackingRepository.recordScroll("com.example.app", 150)
        assertEquals(1L, ScrollTrackingRepository.totalEventsCount.value)
        assertEquals("com.example.app", ScrollTrackingRepository.lastAppPackage.value)
        assertEquals(150, ScrollTrackingRepository.lastScrollAmountPx.value)
        assertEquals(150L, ScrollTrackingRepository.todayTotalScrollPx.value)

        ScrollTrackingRepository.recordScroll("com.example.app", 250)
        assertEquals(2L, ScrollTrackingRepository.totalEventsCount.value)
        assertEquals(250, ScrollTrackingRepository.lastScrollAmountPx.value)
        assertEquals(400L, ScrollTrackingRepository.todayTotalScrollPx.value)
    }

    @Test
    fun testResetStats() {
        ScrollTrackingRepository.recordScroll("com.example.app", 100)
        ScrollTrackingRepository.resetStats()

        assertEquals(0L, ScrollTrackingRepository.totalEventsCount.value)
        assertEquals("", ScrollTrackingRepository.lastAppPackage.value)
        assertEquals(0, ScrollTrackingRepository.lastScrollAmountPx.value)
        assertEquals(0L, ScrollTrackingRepository.todayTotalScrollPx.value)
    }
}
