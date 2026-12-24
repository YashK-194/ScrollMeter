package com.scrollodometer.app.lab

import android.content.res.Resources
import android.os.Build
import com.scrollodometer.app.registry.DynamicPageHeightLearner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import kotlin.math.abs

data class TestResultSummary(
    val testName: String,
    val expectedCount: Int,
    val eventCount: Int,
    val fieldsPresent: String,
    val methodADeltaSumPx: Int,
    val methodBPosDiffPx: Int,
    val methodDSwipeBursts: Int,
    val burstLines: List<String> = emptyList()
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

    private var lastWindowStateChangeTimestamp: Long? = null

    fun onWindowStateChanged(timestamp: Long = System.currentTimeMillis()) {
        lastWindowStateChangeTimestamp = timestamp
    }

    fun isFilteredPackage(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        if (packageName == "com.scrollodometer.app" || packageName == "com.android.systemui") return true
        val lower = packageName.lowercase()
        if (lower.contains("launcher") || lower.contains("home") || lower.contains("recents")) return true
        return false
    }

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
        if (isFilteredPackage(packageName)) return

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
            itemCount = sanitizeSentinel(itemCount),
            windowStateChangeTimestamp = lastWindowStateChangeTimestamp
        )

        _recordedEvents.update { it + event }
    }

    fun recordEvent(event: RecordedSignalEvent) {
        if (!_isRecording.value) return
        if (isFilteredPackage(event.packageName)) return

        val sanitized = event.copy(
            scrollDeltaY = sanitizeSentinel(event.scrollDeltaY),
            scrollDeltaX = sanitizeSentinel(event.scrollDeltaX),
            scrollY = sanitizeSentinel(event.scrollY),
            scrollX = sanitizeSentinel(event.scrollX),
            fromIndex = sanitizeSentinel(event.fromIndex),
            toIndex = sanitizeSentinel(event.toIndex),
            itemCount = sanitizeSentinel(event.itemCount),
            windowStateChangeTimestamp = event.windowStateChangeTimestamp ?: lastWindowStateChangeTimestamp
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
        lastWindowStateChangeTimestamp = null
    }

    fun generateReportText(): String {
        val ydpi = try {
            Resources.getSystem().displayMetrics.ydpi
        } catch (_: Exception) {
            160f
        }
        val learnedPageHeight = DynamicPageHeightLearner.getLearnedPageHeight()

        val sb = StringBuilder()
        sb.appendLine("=== SCROLL METER SIGNAL LAB REPORT ===")
        sb.appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android API ${Build.VERSION.SDK_INT})")
        sb.appendLine("ydpi: $ydpi")
        sb.appendLine("Learned Page Height: ${learnedPageHeight}px")
        sb.appendLine()
        sb.appendLine("Test | Exp | Evts | Fields | Method A (px) | Method B (px) | Method D (bursts)")
        sb.appendLine("-----------------------------------------------------------------------------------------")

        for (res in _testResults.value) {
            sb.appendLine("${res.testName} | ${res.expectedCount} | ${res.eventCount} | ${res.fieldsPresent} | ${res.methodADeltaSumPx} | ${res.methodBPosDiffPx} | ${res.methodDSwipeBursts}")
            if (res.burstLines.isNotEmpty()) {
                sb.appendLine("  Burst Breakdown:")
                for (bLine in res.burstLines) {
                    sb.appendLine("    $bLine")
                }
            }
        }

        val lines = sb.toString().lines()
        if (lines.size <= 120) {
            return sb.toString().trimEnd()
        }

        // Target budget = 120 lines total (119 content lines + 1 trimming line notice)
        val maxContentLines = 119
        var zeroMovementOmitted = 0
        var systemLinesOmitted = 0

        val mutableLines = lines.toMutableList()

        // 1. First drop zero-movement burst lines ("dY=0" or "pages=0.0")
        var i = mutableLines.size - 1
        while (mutableLines.size > maxContentLines && i >= 0) {
            val line = mutableLines[i]
            if (line.contains("dY=0") || line.contains("pages=0.0")) {
                mutableLines.removeAt(i)
                zeroMovementOmitted++
            }
            i--
        }

        // 2. If still over budget, drop remaining burst / system lines from the end
        while (mutableLines.size > maxContentLines && mutableLines.isNotEmpty()) {
            mutableLines.removeAt(mutableLines.lastIndex)
            systemLinesOmitted++
        }

        val trimmingNotice = "[Report trimmed: omitted $zeroMovementOmitted zero-movement bursts / $systemLinesOmitted system lines]"
        mutableLines.add(trimmingNotice)

        return mutableLines.joinToString("\n").trimEnd()
    }

    private fun sanitizeSentinel(value: Int?): Int? {
        return if (value == null || value == -1) null else value
    }

    private fun calculateTestResult(
        testName: String,
        expectedCount: Int,
        events: List<RecordedSignalEvent>
    ): TestResultSummary {
        val filtered = events.filterNot { isFilteredPackage(it.packageName) }
        val eventCount = filtered.size

        var deltaSum = 0
        var hasDY = false
        var hasDX = false
        var hasSY = false
        var hasSX = false
        var hasIdx = false
        var hasCnt = false

        for (e in filtered) {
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

        // Method B: position diff sum is evaluated ONLY if dY is missing
        var posDiffSum = 0
        if (!hasDY) {
            var prevScrollY: Int? = null
            for (e in filtered) {
                val sy = e.scrollY
                if (sy != null) {
                    if (prevScrollY != null) {
                        posDiffSum += abs(sy - prevScrollY)
                    }
                    prevScrollY = sy
                }
            }
        }

        // Calculate bursts (400ms threshold)
        val bursts = mutableListOf<MutableList<RecordedSignalEvent>>()
        for (e in filtered) {
            if (bursts.isEmpty()) {
                bursts.add(mutableListOf(e))
            } else {
                val currentBurst = bursts.last()
                val lastTs = currentBurst.last().timestamp
                if ((e.timestamp - lastTs) < 400L) {
                    currentBurst.add(e)
                } else {
                    bursts.add(mutableListOf(e))
                }
            }
        }
        val burstCount = bursts.size

        val burstLines = mutableListOf<String>()
        for ((idx, burstEvents) in bursts.withIndex()) {
            val numEvts = burstEvents.size
            val burstHasDY = burstEvents.any { it.scrollDeltaY != null && it.scrollDeltaY != 0 }

            val burstSumDy = if (burstHasDY) {
                burstEvents.mapNotNull { it.scrollDeltaY }.sumOf { abs(it) }
            } else {
                // Method B fallback if dY missing
                var bDiff = 0
                var pY: Int? = null
                for (be in burstEvents) {
                    val sy = be.scrollY
                    if (sy != null) {
                        if (pY != null) {
                            bDiff += abs(sy - pY)
                        }
                        pY = sy
                    }
                }
                bDiff
            }

            if (burstSumDy > 0) {
                DynamicPageHeightLearner.recordBurstTotal(burstSumDy)
            }

            val learnedPageHeight = DynamicPageHeightLearner.getLearnedPageHeight()
            val pages = if (learnedPageHeight > 0) burstSumDy.toFloat() / learnedPageHeight else 0f
            val pagesStr = String.format(Locale.US, "%.1f", pages)

            val firstEvent = burstEvents.first()
            val winTs = firstEvent.windowStateChangeTimestamp
            val windowStateDeltaMs = if (winTs != null && firstEvent.timestamp >= winTs) {
                firstEvent.timestamp - winTs
            } else {
                9999L
            }
            val isPhantom = (windowStateDeltaMs <= 1000L)
            val phantomTag = if (isPhantom) " [PHANTOM]" else ""

            burstLines.add("B#${idx + 1}: evts=$numEvts, dY=$burstSumDy, pages=$pagesStr, winDelta=${windowStateDeltaMs}ms$phantomTag")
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
            methodDSwipeBursts = burstCount,
            burstLines = burstLines
        )
    }
}
