package com.scrollodometer.app

import android.view.accessibility.AccessibilityEvent
import com.scrollodometer.app.lab.EventCensusRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EventCensusRepositoryTest {

    @Before
    fun setUp() {
        EventCensusRepository.clearCensus()
    }

    @Test
    fun testForegroundPackageTracking() {
        EventCensusRepository.updateForegroundPackage("com.google.android.youtube")
        assertEquals("com.google.android.youtube", EventCensusRepository.currentForegroundPackage.value)

        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            packageName = "com.instagram.android",
            className = "com.instagram.mainactivity.MainActivity"
        )
        assertEquals("com.instagram.android", EventCensusRepository.currentForegroundPackage.value)
    }

    @Test
    fun testEventAggregationAndBurstCalculation() {
        assertFalse(EventCensusRepository.isCensusActive.value)
        EventCensusRepository.startCensusTest("YouTube Shorts (20 swipes, Run 1)", 20)
        assertTrue(EventCensusRepository.isCensusActive.value)
        assertEquals("YouTube Shorts (20 swipes, Run 1)", EventCensusRepository.activeTestName.value)
        assertEquals(20, EventCensusRepository.activeExpectedCount.value)

        // Event 1: t=1000 (Burst 1)
        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_VIEW_SCROLLED,
            packageName = "com.google.android.youtube",
            className = "androidx.recyclerview.widget.RecyclerView",
            scrollDeltaY = 150,
            scrollY = 300,
            fromIndex = 0,
            itemCount = 10,
            timestamp = 1000L
        )

        // Event 2: t=1200 (gap 200ms < 400ms -> same Burst 1)
        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_VIEW_SCROLLED,
            packageName = "com.google.android.youtube",
            className = "androidx.recyclerview.widget.RecyclerView",
            scrollDeltaY = 200,
            scrollY = 500,
            fromIndex = 1,
            itemCount = 10,
            timestamp = 1200L
        )

        // Event 3: t=2000 (gap 800ms >= 400ms -> Burst 2)
        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_VIEW_SCROLLED,
            packageName = "com.google.android.youtube",
            className = "androidx.recyclerview.widget.RecyclerView",
            scrollDeltaY = 180,
            scrollY = 680,
            fromIndex = 2,
            itemCount = 10,
            timestamp = 2000L
        )

        assertEquals(3, EventCensusRepository.recordedEvents.value.size)

        EventCensusRepository.finishCensusTest()

        assertFalse(EventCensusRepository.isCensusActive.value)
        assertNull(EventCensusRepository.activeTestName.value)
        assertEquals(1, EventCensusRepository.censusTestResults.value.size)

        val summary = EventCensusRepository.censusTestResults.value.first()
        assertEquals("YouTube Shorts (20 swipes, Run 1)", summary.testName)
        assertEquals(20, summary.expectedCount)
        assertEquals(3, summary.totalEvents)

        assertEquals(1, summary.aggregateGroups.size)
        val group = summary.aggregateGroups.first()
        assertEquals("com.google.android.youtube", group.packageName)
        assertEquals("androidx.recyclerview.widget.RecyclerView", group.className)
        assertEquals("TYPE_VIEW_SCROLLED", group.eventTypeName)
        assertEquals(3, group.eventCount)
        assertEquals(2, group.burstCount)
        assertTrue(group.presentFields.contains("dY"))
        assertTrue(group.presentFields.contains("sY"))
        assertTrue(group.presentFields.contains("idx"))
        assertTrue(group.presentFields.contains("cnt"))
    }

    @Test
    fun testSampleCollectionLimit() {
        EventCensusRepository.startCensusTest("Sample Test", 10)

        for (i in 1..5) {
            EventCensusRepository.recordCensusEvent(
                eventType = AccessibilityEvent.TYPE_VIEW_SCROLLED,
                packageName = "com.example.app",
                className = "android.widget.ListView",
                scrollDeltaY = i * 10,
                scrollY = i * 100,
                timestamp = i * 500L
            )
        }

        EventCensusRepository.finishCensusTest()

        val summary = EventCensusRepository.censusTestResults.value.first()
        val group = summary.aggregateGroups.first()

        assertEquals(5, group.eventCount)
        assertEquals(3, group.samples.size)

        assertEquals(10, group.samples[0].scrollDeltaY)
        assertEquals(20, group.samples[1].scrollDeltaY)
        assertEquals(30, group.samples[2].scrollDeltaY)
    }

    @Test
    fun testYouTubeSectionFormatting() {
        // Test with 0 YouTube events
        EventCensusRepository.startCensusTest("Non-YT Test", 5)
        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_VIEW_SCROLLED,
            packageName = "com.other.app",
            className = "android.view.View"
        )
        EventCensusRepository.finishCensusTest()

        var report = EventCensusRepository.generateCensusReportText()
        assertTrue(report.contains("--- YOUTUBE SPECIAL CENSUS ---"))
        assertTrue(report.contains("com.google.android.youtube Total Events: 0"))
        assertTrue(report.contains("TYPE_VIEW_SCROLLED: 0"))

        // Test with YouTube events recorded
        EventCensusRepository.clearCensus()
        EventCensusRepository.startCensusTest("YT Test", 5)
        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_VIEW_SCROLLED,
            packageName = "com.google.android.youtube",
            className = "android.view.View"
        )
        EventCensusRepository.recordCensusEvent(
            eventType = AccessibilityEvent.TYPE_VIEW_CLICKED,
            packageName = "com.google.android.youtube",
            className = "android.widget.Button"
        )
        EventCensusRepository.finishCensusTest()

        report = EventCensusRepository.generateCensusReportText()
        assertTrue(report.contains("--- YOUTUBE SPECIAL CENSUS ---"))
        assertTrue(report.contains("com.google.android.youtube Total Events: 2"))
        assertTrue(report.contains("TYPE_VIEW_SCROLLED: 1"))
        assertTrue(report.contains("TYPE_VIEW_CLICKED: 1"))
    }

    @Test
    fun testReportLengthConstraintUnder80Lines() {
        EventCensusRepository.startCensusTest("Big Test", 100)

        // Record 50 events with different packages and event types to generate large report content
        val packages = listOf("com.app.a", "com.app.b", "com.app.c", "com.app.d", "com.app.e")
        val classes = listOf("ClassA", "ClassB", "ClassC")
        val types = listOf(
            AccessibilityEvent.TYPE_VIEW_SCROLLED,
            AccessibilityEvent.TYPE_VIEW_CLICKED,
            AccessibilityEvent.TYPE_VIEW_FOCUSED,
            AccessibilityEvent.TYPE_VIEW_SELECTED
        )

        var time = 1000L
        for (pkg in packages) {
            for (cls in classes) {
                for (t in types) {
                    EventCensusRepository.recordCensusEvent(
                        eventType = t,
                        packageName = pkg,
                        className = cls,
                        scrollDeltaY = 50,
                        scrollY = 100,
                        timestamp = time
                    )
                    time += 500L
                }
            }
        }

        EventCensusRepository.finishCensusTest()

        val report = EventCensusRepository.generateCensusReportText()
        val lineCount = report.lines().size
        assertTrue("Report line count ($lineCount) must be strictly under 80 lines", lineCount < 80)
    }
}
