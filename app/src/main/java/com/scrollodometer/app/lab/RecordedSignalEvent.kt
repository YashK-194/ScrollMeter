package com.scrollodometer.app.lab

data class RecordedSignalEvent(
    val timestamp: Long = System.currentTimeMillis(),
    val packageName: String? = null,
    val className: String? = null,
    val scrollDeltaY: Int? = null,
    val scrollDeltaX: Int? = null,
    val scrollY: Int? = null,
    val scrollX: Int? = null,
    val fromIndex: Int? = null,
    val toIndex: Int? = null,
    val itemCount: Int? = null,
    val windowStateChangeTimestamp: Long? = null
)
