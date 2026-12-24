package com.scrollodometer.app

import com.scrollodometer.app.lab.RecordedSignalEvent
import com.scrollodometer.app.lab.SignalLabRepository
import com.scrollodometer.app.registry.DynamicPageHeightLearner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SignalLabRepositoryTest {

    @Before
    fun setUp() {
        SignalLabRepository.clearAll()
        DynamicPageHeightLearner.clear()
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
    fun finishTest_evaluatesMethodAAndMethodBOnlyWhenDYMissing() {
        // Test 1: Events with dY present -> Method A evaluated, Method B = 0
        SignalLabRepository.startTest("DY Present Test", 10)
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1000L,
                packageName = "com.instagram.android",
                className = "RecyclerView",
                scrollDeltaY = 500,
                scrollY = 500
            )
        )
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1100L,
                packageName = "com.instagram.android",
                className = "RecyclerView",
                scrollDeltaY = 300,
                scrollY = 800
            )
        )
        SignalLabRepository.finishTest()

        val summary1 = SignalLabRepository.testResults.value.first()
        assertEquals(800, summary1.methodADeltaSumPx)
        assertEquals(0, summary1.methodBPosDiffPx)

        // Test 2: Events with dY missing -> Method B evaluated as fallback
        SignalLabRepository.clearAll()
        SignalLabRepository.startTest("DY Missing Test", 10)
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1000L,
                packageName = "com.instagram.android",
                className = "CustomView",
                scrollDeltaY = null,
                scrollY = 200
            )
        )
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1100L,
                packageName = "com.instagram.android",
                className = "CustomView",
                scrollDeltaY = null,
                scrollY = 600
            )
        )
        SignalLabRepository.finishTest()

        val summary2 = SignalLabRepository.testResults.value.first()
        assertEquals(0, summary2.methodADeltaSumPx)
        assertEquals(400, summary2.methodBPosDiffPx)
    }

    @Test
    fun windowStateDelta_flagsPhantomBurstsWhenDeltaWithin1000ms() {
        SignalLabRepository.startTest("Phantom Burst Test", 10)
        SignalLabRepository.onWindowStateChanged(1000L)

        // Burst 1 at t=1500ms (delta = 500ms <= 1000ms) -> PHANTOM
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1500L,
                packageName = "com.instagram.android",
                className = "ViewPager",
                scrollDeltaY = 0
            )
        )
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 1550L,
                packageName = "com.instagram.android",
                className = "ViewPager",
                scrollDeltaY = 0
            )
        )

        // Burst 2 at t=3000ms (delta = 2000ms > 1000ms) -> Normal
        SignalLabRepository.recordEvent(
            RecordedSignalEvent(
                timestamp = 3000L,
                packageName = "com.instagram.android",
                className = "ViewPager",
                scrollDeltaY = 1920
            )
        )

        SignalLabRepository.finishTest()

        val summary = SignalLabRepository.testResults.value.first()
        assertEquals(2, summary.burstLines.size)
        assertTrue(summary.burstLines[0].contains("winDelta=500ms [PHANTOM]"))
        assertFalse(summary.burstLines[1].contains("[PHANTOM]"))
        assertTrue(summary.burstLines[1].contains("winDelta=2000ms"))
    }

    @Test
    fun generateReportText_intelligent120LineBudgetWithoutSilentTruncation() {
        SignalLabRepository.startTest("R2: Reels 20 Swipes & Exit", 20)
        SignalLabRepository.onWindowStateChanged(1000L)

        var ts = 2500L
        // Record 150 bursts (mix of real movement and zero-movement)
        for (i in 1..150) {
            val dYVal = if (i % 2 == 0) 0 else 1920
            SignalLabRepository.recordEvent(
                RecordedSignalEvent(
                    timestamp = ts,
                    packageName = "com.instagram.android",
                    className = "ViewPager",
                    scrollDeltaY = dYVal
                )
            )
            ts += 500L // Each event forms its own burst
        }
        SignalLabRepository.finishTest()

        val reportText = SignalLabRepository.generateReportText()
        val lines = reportText.lines()

        assertEquals(120, lines.size)
        assertTrue(lines.last().startsWith("[Report trimmed: omitted"))
        assertTrue(lines.last().contains("zero-movement bursts"))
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
