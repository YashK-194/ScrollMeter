package com.scrollodometer.app.lab

import android.content.res.Resources
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

data class TestResultSummary(
    val testName: String,
    val expectedCount: Int,
    val eventCount: Int,
    val fieldsPresent: String,
    val methodADeltaSumPx: Int,
    val methodBPosDiffPx: Int,
    val methodCIndexDelta: Int,
    val methodDSwipeBursts: Int,
)

object SignalLabRepository {

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _activeTestName = MutableStateFlow<String?>(null)
    val activeTestName: StateFlow<String?> = _activeTestName.asStateFlow()

    private val _activeTestExpectedCount = MutableStateFlow(0)
    val activeTestExpectedCount: StateFlow<Int> = _activeTestExpectedCount.asStateFlow()

    private val _recordedEvents = MutableStateFlow<List<RecordedSignalEvent>>(emptyList())
    val recordedEvents: StateFlow<List<RecordedSignalEvent>> = _recordedEvents.asStateFlow()

    private val _testResults = MutableStateFlow<List<TestResultSummary>>(emptyList())
    val testResults: StateFlow<List<TestResultSummary>> = _testResults.asStateFlow()

    fun startTest(testName: String, expectedCount: Int) {
        _activeTestName.value = testName
        _activeTestExpectedCount.value = expectedCount
        _recordedEvents.value = emptyList()
        _isRecording.value = true
    }

    fun recordEvent(
        packageName: String?,
        className: String?,
        scrollDeltaY: Int?,
        scrollDeltaX: Int?,
        scrollY: Int?,
        scrollX: Int?,
        fromIndex: Int?,
        toIndex: Int?,
        itemCount: Int?,
        timestamp: Long = System.currentTimeMillis()
    ) {
        if (!_isRecording.value) return

        val event = RecordedSignalEvent(
            timestamp = timestamp,
            packageName = packageName,
            className = className,
            scrollDeltaY = sanitizeSentinel(scrollDeltaY),
            scrollDeltaX = sanitizeSentinel(scrollDeltaX),
            scrollY = sanitizeSentinel(scrollY),
            scrollX = sanitizeSentinel(scrollX),
            fromIndex = sanitizeSentinel(fromIndex),
            toIndex = sanitizeSentinel(toIndex),
            itemCount = sanitizeSentinel(itemCount)
        )

        _recordedEvents.update { it + event }
    }

    fun recordEvent(event: RecordedSignalEvent) {
        if (!_isRecording.value) return
        val sanitized = event.copy(
            scrollDeltaY = sanitizeSentinel(event.scrollDeltaY),
            scrollDeltaX = sanitizeSentinel(event.scrollDeltaX),
            scrollY = sanitizeSentinel(event.scrollY),
            scrollX = sanitizeSentinel(event.scrollX),
            fromIndex = sanitizeSentinel(event.fromIndex),
            toIndex = sanitizeSentinel(event.toIndex),
            itemCount = sanitizeSentinel(event.itemCount)
        )
        _recordedEvents.update { it + sanitized }
    }

    fun finishTest() {
        val name = _activeTestName.value ?: return
        val expected = _activeTestExpectedCount.value
        val events = _recordedEvents.value

        val summary = calculateTestResult(name, expected, events)
        _testResults.update { it + summary }

        _isRecording.value = false
        _activeTestName.value = null
        _activeTestExpectedCount.value = 0
        _recordedEvents.value = emptyList()
    }

    fun clearAll() {
        _isRecording.value = false
        _activeTestName.value = null
        _activeTestExpectedCount.value = 0
        _recordedEvents.value = emptyList()
        _testResults.value = emptyList()
    }

    fun generateReportText(): String {
        val ydpi = try {
            Resources.getSystem().displayMetrics.ydpi
        } catch (_: Exception) {
            160f
        }

        val sb = StringBuilder()
        sb.appendLine("=== SCROLL METER SIGNAL LAB REPORT ===")
        sb.appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android API ${Build.VERSION.SDK_INT})")
        sb.appendLine("ydpi: $ydpi")
        sb.appendLine()
        sb.appendLine("Test | Exp | Evts | Fields | Method A (px) | Method B (px) | Method C (idx) | Method D (bursts)")
        sb.appendLine("-----------------------------------------------------------------------------------------")

        for (res in _testResults.value) {
            sb.appendLine("${res.testName} | ${res.expectedCount} | ${res.eventCount} | ${res.fieldsPresent} | ${res.methodADeltaSumPx} | ${res.methodBPosDiffPx} | ${res.methodCIndexDelta} | ${res.methodDSwipeBursts}")
        }

        return sb.toString()
    }

    private fun sanitizeSentinel(value: Int?): Int? {
        return if (value == null || value == -1) null else value
    }

    private fun calculateTestResult(
        testName: String,
        expectedCount: Int,
        events: List<RecordedSignalEvent>
    ): TestResultSummary {
        val eventCount = events.size

        var deltaSum = 0
        var hasDY = false
        var hasDX = false
        var hasSY = false
        var hasSX = false
        var hasIdx = false
        var hasCnt = false

        for (e in events) {
            if (e.scrollDeltaY != null && e.scrollDeltaY != 0) {
                deltaSum += abs(e.scrollDeltaY)
                hasDY = true
            }
            if (e.scrollDeltaX != null && e.scrollDeltaX != 0) {
                hasDX = true
            }
            if (e.scrollY != null) {
                hasSY = true
            }
            if (e.scrollX != null && e.scrollX != 0) {
                hasSX = true
            }
            if (e.fromIndex != null) {
                hasIdx = true
            }
            if (e.itemCount != null) {
                hasCnt = true
            }
        }

        var posDiffSum = 0
        var prevScrollY: Int? = null
        for (e in events) {
            val sy = e.scrollY
            if (sy != null) {
                if (prevScrollY != null) {
                    posDiffSum += abs(sy - prevScrollY)
                }
                prevScrollY = sy
            }
        }

        var indexDeltaSum = 0
        var prevFromIndex: Int? = null
        for (e in events) {
            val idx = e.fromIndex
            if (idx != null) {
                if (prevFromIndex != null) {
                    indexDeltaSum += abs(idx - prevFromIndex)
                }
                prevFromIndex = idx
            }
        }

        var burstCount = 0
        var lastTimestamp: Long? = null
        for (e in events) {
            val prev = lastTimestamp
            if (prev == null || (e.timestamp - prev) >= 400L) {
                burstCount++
            }
            lastTimestamp = e.timestamp
        }

        val fieldsList = mutableListOf<String>()
        if (hasDY) fieldsList.add("dY")
        if (hasDX) fieldsList.add("dX")
        if (hasSY) fieldsList.add("sY")
        if (hasSX) fieldsList.add("sX")
        if (hasIdx) fieldsList.add("idx")
        if (hasCnt) fieldsList.add("cnt")
        val fieldsPresent = if (fieldsList.isEmpty()) "None" else fieldsList.joinToString(",")

        return TestResultSummary(
            testName = testName,
            expectedCount = expectedCount,
            eventCount = eventCount,
            fieldsPresent = fieldsPresent,
            methodADeltaSumPx = deltaSum,
            methodBPosDiffPx = posDiffSum,
            methodCIndexDelta = indexDeltaSum,
            methodDSwipeBursts = burstCount
        )
    }
}
