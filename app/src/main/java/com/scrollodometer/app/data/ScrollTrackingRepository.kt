package com.scrollodometer.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object ScrollTrackingRepository {

    private val _isServiceActive = MutableStateFlow(false)
    val isServiceActive: StateFlow<Boolean> = _isServiceActive.asStateFlow()

    private val _totalEventsCount = MutableStateFlow(0L)
    val totalEventsCount: StateFlow<Long> = _totalEventsCount.asStateFlow()

    private val _lastAppPackage = MutableStateFlow("")
    val lastAppPackage: StateFlow<String> = _lastAppPackage.asStateFlow()

    private val _lastScrollAmountPx = MutableStateFlow(0)
    val lastScrollAmountPx: StateFlow<Int> = _lastScrollAmountPx.asStateFlow()

    private val _todayTotalScrollPx = MutableStateFlow(0L)
    val todayTotalScrollPx: StateFlow<Long> = _todayTotalScrollPx.asStateFlow()

    fun setServiceActive(active: Boolean) {
        _isServiceActive.value = active
    }

    fun recordScroll(packageName: String, scrollDeltaPx: Int) {
        _lastAppPackage.value = packageName
        _lastScrollAmountPx.value = scrollDeltaPx
        _totalEventsCount.update { it + 1L }
        _todayTotalScrollPx.update { it + scrollDeltaPx.toLong() }
    }

    fun resetStats() {
        _totalEventsCount.value = 0L
        _lastAppPackage.value = ""
        _lastScrollAmountPx.value = 0
        _todayTotalScrollPx.value = 0L
    }
}
