package com.scrollodometer.app.lab

import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CensusRawSample(
    val scrollDeltaY: Int? = null,
    val scrollDeltaX: Int? = null,
    val scrollY: Int? = null,
    val scrollX: Int? = null,
    val fromIndex: Int? = null,
    val toIndex: Int? = null,
    val itemCount: Int? = null
) {
    fun toSummaryString(): String {
        val parts = mutableListOf<String>()
        if (scrollDeltaY != null) parts.add("dY=$scrollDeltaY")
        if (scrollDeltaX != null) parts.add("dX=$scrollDeltaX")
        if (scrollY != null) parts.add("sY=$scrollY")
        if (scrollX != null) parts.add("sX=$scrollX")
        if (fromIndex != null) parts.add("idx=$fromIndex")
        if (toIndex != null) parts.add("toIdx=$toIndex")
        if (itemCount != null) parts.add("cnt=$itemCount")
        return if (parts.isEmpty()) "{}" else "{${parts.joinToString(", ")}}"
    }
}

data class CensusAggregateGroup(
    val packageName: String,
    val className: String,
    val eventTypeName: String,
    val eventCount: Int,
    val burstCount: Int,
    val presentFields: String,
    val samples: List<CensusRawSample>
)

data class CensusTestSummary(
    val testName: String,
    val expectedCount: Int,
    val totalEvents: Int,
    val aggregateGroups: List<CensusAggregateGroup>
)

data class RecordedCensusEvent(
    val eventType: Int,
    val eventTypeName: String,
    val packageName: String,
    val className: String,
    val scrollDeltaY: Int? = null,
    val scrollDeltaX: Int? = null,
    val scrollY: Int? = null,
    val scrollX: Int? = null,
    val fromIndex: Int? = null,
    val toIndex: Int? = null,
    val itemCount: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)

object EventCensusRepository {

    private val _isCensusActive = MutableStateFlow(false)
    val isCensusActive: StateFlow<Boolean> = _isCensusActive.asStateFlow()

    private val _currentForegroundPackage = MutableStateFlow<String?>(null)
    val currentForegroundPackage: StateFlow<String?> = _currentForegroundPackage.asStateFlow()

    private val _activeTestName = MutableStateFlow<String?>(null)
    val activeTestName: StateFlow<String?> = _activeTestName.asStateFlow()

    private val _activeExpectedCount = MutableStateFlow(0)
    val activeExpectedCount: StateFlow<Int> = _activeExpectedCount.asStateFlow()

    private val _recordedEvents = MutableStateFlow<List<RecordedCensusEvent>>(emptyList())
    val recordedEvents: StateFlow<List<RecordedCensusEvent>> = _recordedEvents.asStateFlow()

    private val _censusTestResults = MutableStateFlow<List<CensusTestSummary>>(emptyList())
    val censusTestResults: StateFlow<List<CensusTestSummary>> = _censusTestResults.asStateFlow()

    fun updateForegroundPackage(packageName: String?) {
        if (!packageName.isNullOrBlank()) {
            _currentForegroundPackage.value = packageName
        }
    }

    fun startCensusTest(testName: String, expectedCount: Int) {
        _activeTestName.value = testName
        _activeExpectedCount.value = expectedCount
        _recordedEvents.value = emptyList()
        _isCensusActive.value = true
    }

    fun recordCensusEvent(
        eventType: Int,
        packageName: String?,
        className: String?,
        scrollDeltaY: Int? = null,
        scrollDeltaX: Int? = null,
        scrollY: Int? = null,
        scrollX: Int? = null,
        fromIndex: Int? = null,
        toIndex: Int? = null,
        itemCount: Int? = null,
        timestamp: Long = System.currentTimeMillis()
    ) {
        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            updateForegroundPackage(packageName)
        }

        if (!_isCensusActive.value) return

        val pkg = packageName ?: _currentForegroundPackage.value ?: "Unknown"
        val cls = className ?: "Unknown"
        val eventTypeName = getEventTypeName(eventType)

        val event = RecordedCensusEvent(
            eventType = eventType,
            eventTypeName = eventTypeName,
            packageName = pkg,
            className = cls,
            scrollDeltaY = sanitizeSentinel(scrollDeltaY),
            scrollDeltaX = sanitizeSentinel(scrollDeltaX),
            scrollY = sanitizeSentinel(scrollY),
            scrollX = sanitizeSentinel(scrollX),
            fromIndex = sanitizeSentinel(fromIndex),
            toIndex = sanitizeSentinel(toIndex),
            itemCount = sanitizeSentinel(itemCount),
            timestamp = timestamp
        )

        _recordedEvents.update { it + event }
    }

    fun finishCensusTest() {
        val name = _activeTestName.value ?: return
        val expected = _activeExpectedCount.value
        val events = _recordedEvents.value

        val groups = calculateAggregateGroups(events)
        val summary = CensusTestSummary(
            testName = name,
            expectedCount = expected,
            totalEvents = events.size,
            aggregateGroups = groups
        )

        _censusTestResults.update { it + summary }

        _isCensusActive.value = false
        _activeTestName.value = null
        _activeExpectedCount.value = 0
        _recordedEvents.value = emptyList()
    }

    fun clearCensus() {
        _isCensusActive.value = false
        _activeTestName.value = null
        _activeExpectedCount.value = 0
        _recordedEvents.value = emptyList()
        _censusTestResults.value = emptyList()
    }

    fun generateCensusReportText(): String {
        val sb = StringBuilder()
        sb.appendLine("=== EVENT CENSUS REPORT ===")
        sb.appendLine("Foreground Pkg: ${currentForegroundPackage.value ?: "Unknown"}")
        sb.appendLine("Completed Tests: ${censusTestResults.value.size}")
        sb.appendLine()

        for (test in censusTestResults.value) {
            sb.appendLine("[Test: ${test.testName} | Exp: ${test.expectedCount} | Evts: ${test.totalEvents}]")
            for (group in test.aggregateGroups) {
                sb.appendLine("  Pkg: ${group.packageName} | Cls: ${group.className} | Type: ${group.eventTypeName}")
                sb.appendLine("  Count: ${group.eventCount} | Bursts: ${group.burstCount} | Fields: ${group.presentFields}")
                if (group.samples.isNotEmpty()) {
                    val sampleStr = group.samples.joinToString("; ") { it.toSummaryString() }
                    sb.appendLine("  Samples: $sampleStr")
                }
            }
        }

        sb.appendLine()
        sb.appendLine("--- YOUTUBE SPECIAL CENSUS ---")
        val youtubeEvents = censusTestResults.value.flatMap { test ->
            test.aggregateGroups.filter { it.packageName == "com.google.android.youtube" }
        }
        val youtubeTotal = youtubeEvents.sumOf { it.eventCount }
        sb.appendLine("com.google.android.youtube Total Events: $youtubeTotal")

        val standardTypes = listOf(
            "TYPE_VIEW_SCROLLED",
            "TYPE_VIEW_CLICKED",
            "TYPE_VIEW_SELECTED",
            "TYPE_WINDOW_STATE_CHANGED",
            "TYPE_WINDOWS_CHANGED",
            "TYPE_VIEW_FOCUSED",
            "TYPE_TOUCH_INTERACTION_START",
            "TYPE_TOUCH_INTERACTION_END",
            "TYPE_GESTURE_DETECTION_START",
            "TYPE_GESTURE_DETECTION_END"
        )

        val youtubeCountsByType = mutableMapOf<String, Int>()
        standardTypes.forEach { youtubeCountsByType[it] = 0 }

        for (group in youtubeEvents) {
            val current = youtubeCountsByType.getOrDefault(group.eventTypeName, 0)
            youtubeCountsByType[group.eventTypeName] = current + group.eventCount
        }

        for ((typeName, count) in youtubeCountsByType) {
            sb.appendLine("$typeName: $count")
        }

        val lines = sb.toString().lines()
        if (lines.size < 80) {
            return sb.toString().trimEnd()
        }

        val truncatedLines = lines.take(78)
        return (truncatedLines + "... [Report truncated to stay under 80 lines]").joinToString("\n")
    }

    private fun sanitizeSentinel(value: Int?): Int? {
        return if (value == null || value == -1) null else value
    }

    fun getEventTypeName(eventType: Int): String {
        return when (eventType) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> "TYPE_VIEW_SCROLLED"
            AccessibilityEvent.TYPE_VIEW_SELECTED -> "TYPE_VIEW_SELECTED"
            AccessibilityEvent.TYPE_VIEW_CLICKED -> "TYPE_VIEW_CLICKED"
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> "TYPE_WINDOW_STATE_CHANGED"
            AccessibilityEvent.TYPE_WINDOWS_CHANGED -> "TYPE_WINDOWS_CHANGED"
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> "TYPE_VIEW_FOCUSED"
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> "TYPE_TOUCH_INTERACTION_START"
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> "TYPE_TOUCH_INTERACTION_END"
            AccessibilityEvent.TYPE_GESTURE_DETECTION_START -> "TYPE_GESTURE_DETECTION_START"
            AccessibilityEvent.TYPE_GESTURE_DETECTION_END -> "TYPE_GESTURE_DETECTION_END"
            else -> "TYPE_UNKNOWN_$eventType"
        }
    }

    private fun calculateAggregateGroups(events: List<RecordedCensusEvent>): List<CensusAggregateGroup> {
        val groups = events.groupBy { Triple(it.packageName, it.className, it.eventTypeName) }
        return groups.map { (key, groupEvents) ->
            val (pkg, cls, typeName) = key

            var burstCount = 0
            var lastTs: Long? = null
            for (e in groupEvents) {
                if (lastTs == null || (e.timestamp - lastTs) >= 400L) {
                    burstCount++
                }
                lastTs = e.timestamp
            }

            var hasDY = false
            var hasDX = false
            var hasSY = false
            var hasSX = false
            var hasIdx = false
            var hasToIdx = false
            var hasCnt = false

            for (e in groupEvents) {
                if (e.scrollDeltaY != null && e.scrollDeltaY != 0) hasDY = true
                if (e.scrollDeltaX != null && e.scrollDeltaX != 0) hasDX = true
                if (e.scrollY != null) hasSY = true
                if (e.scrollX != null && e.scrollX != 0) hasSX = true
                if (e.fromIndex != null) hasIdx = true
                if (e.toIndex != null) hasToIdx = true
                if (e.itemCount != null) hasCnt = true
            }

            val fieldsList = mutableListOf<String>()
            if (hasDY) fieldsList.add("dY")
            if (hasDX) fieldsList.add("dX")
            if (hasSY) fieldsList.add("sY")
            if (hasSX) fieldsList.add("sX")
            if (hasIdx) fieldsList.add("idx")
            if (hasToIdx) fieldsList.add("toIdx")
            if (hasCnt) fieldsList.add("cnt")
            val presentFields = if (fieldsList.isEmpty()) "None" else fieldsList.joinToString(",")

            val samples = groupEvents.take(3).map { e ->
                CensusRawSample(
                    scrollDeltaY = e.scrollDeltaY,
                    scrollDeltaX = e.scrollDeltaX,
                    scrollY = e.scrollY,
                    scrollX = e.scrollX,
                    fromIndex = e.fromIndex,
                    toIndex = e.toIndex,
                    itemCount = e.itemCount
                )
            }

            CensusAggregateGroup(
                packageName = pkg,
                className = cls,
                eventTypeName = typeName,
                eventCount = groupEvents.size,
                burstCount = burstCount,
                presentFields = presentFields,
                samples = samples
            )
        }
    }
}
