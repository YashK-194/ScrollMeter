package com.scrollodometer.app

import com.scrollodometer.app.lab.RecordedSignalEvent
import com.scrollodometer.app.lab.SignalLabRepository
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

class SignalLabRepositoryTest {

    @Before
    fun setUp() {
        SignalLabRepository.clearAll()
    }

    @Test
    fun startTest_setsInitialStateCorrectly() {
        assertFalse(SignalLabRepository.isRecording.value)
        assertNull(SignalLabRepository.activeTestName.value)
        assertEquals(0, SignalLabRepository.activeTestExpectedCount.value)
        assertTrue(SignalLabRepository.recordedEvents.value.isEmpty())

        SignalLabRepository.startTest("Chrome Article", 20)

        assertTrue(SignalLabRepository.isRecording.value)
        assertEquals("Chrome Article", SignalLabRepository.activeTestName.value)
        assertEquals(20, SignalLabRepository.activeTestExpectedCount.value)
        assertTrue(SignalLabRepository.recordedEvents.value.isEmpty())
    }

    @Test
    fun recordEvent_storesEventsOnlyWhenRecording() {
        // Not recording - event should be ignored
        SignalLabRepository.recordEvent("com.android.chrome", "RecyclerView", 100, 0, 500, 0, 0, 10, 100)
        assertTrue(SignalLabRepository.recordedEvents.value.isEmpty())

        // Start recording
        SignalLabRepository.startTest("Chrome Article", 20)
        SignalLabRepository.recordEvent("com.android.chrome", "RecyclerView", 150, 0, 650, 0, 2, 12, 100)

        assertEquals(1, SignalLabRepository.recordedEvents.value.size)
        val event = SignalLabRepository.recordedEvents.value.first()
        assertEquals("com.android.chrome", event.packageName)
        assertEquals("RecyclerView", event.className)
        assertEquals(150, event.scrollDeltaY)
        assertEquals(650, event.scrollY)
    }

    @Test
    fun recordEvent_filtersOutOwnAppSystemUiAndLauncher() {
        SignalLabRepository.startTest("Filter Test", 10)

        // Events from own app, system UI, and launcher should be ignored
        SignalLabRepository.recordEvent("com.scrollodometer.app", "View", 100, 0, 100, 0, 0, 1, 10, 1000L)
        SignalLabRepository.recordEvent("com.android.systemui", "View", 100, 0, 100, 0, 0, 1, 10, 1100L)
        SignalLabRepository.recordEvent("com.android.launcher3", "View", 100, 0, 100, 0, 0, 1, 10, 1200L)

        assertTrue(SignalLabRepository.recordedEvents.value.isEmpty())

        // Event from valid app should be recorded
        SignalLabRepository.recordEvent("com.instagram.android", "ViewPager", 500, 0, 500, 0, 0, 1, 10, 1300L)
        assertEquals(1, SignalLabRepository.recordedEvents.value.size)
    }

    @Test
    fun recordEvent_sanitizesSentinelMinusOneToNull() {
        SignalLabRepository.startTest("Test Sentinel", 5)
        SignalLabRepository.recordEvent(
            packageName = "test.app",
            className = "ListView",
            scrollDeltaY = -1,
            scrollDeltaX = -1,
            scrollY = -1,
            scrollX = -1,
            fromIndex = -1,
            toIndex = -1,
            itemCount = -1
        )

        assertEquals(1, SignalLabRepository.recordedEvents.value.size)
        val event = SignalLabRepository.recordedEvents.value.first()
        assertNull(event.scrollDeltaY)
        assertNull(event.scrollDeltaX)
        assertNull(event.scrollY)
        assertNull(event.scrollX)
        assertNull(event.fromIndex)
        assertNull(event.toIndex)
        assertNull(event.itemCount)
    }

    @Test
    fun finishTest_calculatesMethodsAccurately() {
        SignalLabRepository.startTest("Settings List", 10)

        // Event 1 (t=1000): deltaY=200, scrollY=200, fromIndex=0
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1000L,
                packageName = "com.android.settings",
                className = "ListView",
                scrollDeltaY = 200,
                scrollY = 200,
                fromIndex = 0
            )
        )

        // Event 2 (t=1100, gap 100ms < 400ms -> same burst): deltaY=150, scrollY=350, fromIndex=3
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1100L,
                packageName = "com.android.settings",
                className = "ListView",
                scrollDeltaY = 150,
                scrollY = 350,
                fromIndex = 3
            )
        )

        // Event 3 (t=2000, gap 900ms >= 400ms -> burst 2): deltaY=300, scrollY=650, fromIndex=8
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 2000L,
                packageName = "com.android.settings",
                className = "ListView",
                scrollDeltaY = 300,
                scrollY = 650,
                fromIndex = 8
            )
        )

        SignalLabRepository.finishTest()

        assertFalse(SignalLabRepository.isRecording.value)
        assertEquals(1, SignalLabRepository.testResults.value.size)

        val summary = SignalLabRepository.testResults.value.first()
        assertEquals("Settings List", summary.testName)
        assertEquals(10, summary.expectedCount)
        assertEquals(3, summary.eventCount)
        assertEquals("dY,sY,idx", summary.fieldsPresent)

        // Method A (Delta Sum): 200 + 150 + 300 = 650
        assertEquals(650, summary.methodADeltaSumPx)

        // Method B (Pos Diff): abs(350-200) + abs(650-350) = 150 + 300 = 450
        assertEquals(450, summary.methodBPosDiffPx)

        // Method C (Index Delta): abs(3-0) + abs(8-3) = 3 + 5 = 8
        assertEquals(8, summary.methodCIndexDelta)

        // Method D (Swipe Bursts): 2 bursts (t=1000 starts burst 1, t=2000 starts burst 2)
        assertEquals(2, summary.methodDSwipeBursts)
    }

    @Test
    fun finishTest_instagramReels_reportsBurstBreakdownLineByLine() {
        SignalLabRepository.startTest("Instagram Reels (20 swipes: 15 up, 5 down)", 20)

        // Burst 1: Up swipe (t=1000, 1100) -> max dY = +1080, idx change +1
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1000L,
                packageName = "com.instagram.android",
                className = "androidx.viewpager.widget.ViewPager",
                scrollDeltaY = 300,
                fromIndex = 0
            )
        )
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1100L,
                packageName = "com.instagram.android",
                className = "androidx.viewpager.widget.ViewPager",
                scrollDeltaY = 1080,
                fromIndex = 1
            )
        )

        // Burst 2: Down swipe (t=2000, 2100) -> max dY = -950, idx change -1
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 2000L,
                packageName = "com.instagram.android",
                className = "androidx.viewpager.widget.ViewPager",
                scrollDeltaY = -400,
                fromIndex = 1
            )
        )
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 2100L,
                packageName = "com.instagram.android",
                className = "androidx.viewpager.widget.ViewPager",
                scrollDeltaY = -950,
                fromIndex = 0
            )
        )

        SignalLabRepository.finishTest()

        val summary = SignalLabRepository.testResults.value.first()
        assertEquals(2, summary.burstLines.size)
        assertEquals("Burst 1: events=2, largest dY=+1080, index change=+1", summary.burstLines[0])
        assertEquals("Burst 2: events=2, largest dY=-950, index change=-1", summary.burstLines[1])
    }

    @Test
    fun generateReportText_enforcesLineCountUnder60Lines() {
        SignalLabRepository.startTest("Instagram Reels (20 swipes: 15 up, 5 down)", 20)
        var ts = 1000L
        for (i in 1..40) {
            SignalLabRepository.recordEvent(
                RecordedSignalEvent(
                    timestamp = ts,
                    packageName = "com.instagram.android",
                    className = "androidx.viewpager.widget.ViewPager",
                    scrollDeltaY = 500,
                    fromIndex = i
                )
            )
            ts += 500L // Each event starts a new burst -> 40 bursts
        }
        SignalLabRepository.finishTest()

        val reportText = SignalLabRepository.generateReportText()
        val lineCount = reportText.lines().size
        assertTrue("Report text lines ($lineCount) must be strictly < 60", lineCount < 60)
    }

    @Test
    fun clearAll_resetsAllData() {
        SignalLabRepository.startTest("Test 1", 5)
        SignalLabRepository.recordEvent("com.instagram.android", "view", 50, 0, 50, 0, 0, 1, 10)
        SignalLabRepository.finishTest()

        assertEquals(1, SignalLabRepository.testResults.value.size)

        SignalLabRepository.clearAll()

        assertFalse(SignalLabRepository.isRecording.value)
        assertNull(SignalLabRepository.activeTestName.value)
        assertEquals(0, SignalLabRepository.activeTestExpectedCount.value)
        assertTrue(SignalLabRepository.recordedEvents.value.isEmpty())
        assertTrue(SignalLabRepository.testResults.value.isEmpty())
    }
}
