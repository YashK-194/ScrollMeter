package com.scrollodometer.app.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import com.scrollodometer.app.data.ScrollTrackingRepository
import com.scrollodometer.app.lab.SignalLabRepository
import kotlin.math.abs

class ScrollAccessibilityService : AccessibilityService() {

    private var isScreenInteractive: Boolean = true
    private var screenReceiverRegistered: Boolean = false

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_ON -> isScreenInteractive = true
                Intent.ACTION_SCREEN_OFF -> isScreenInteractive = false
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        ScrollTrackingRepository.setServiceActive(true)

        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        isScreenInteractive = powerManager?.isInteractive ?: true

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
        screenReceiverRegistered = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!isScreenInteractive()) return
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        if (SignalLabRepository.isRecording.value) {
            SignalLabRepository.recordEvent(
                packageName = event.packageName?.toString(),
                className = event.className?.toString(),
                scrollDeltaY = event.scrollDeltaY,
                scrollDeltaX = event.scrollDeltaX,
                scrollY = event.scrollY,
                scrollX = event.scrollX,
                fromIndex = event.fromIndex,
                toIndex = event.toIndex,
                itemCount = event.itemCount
            )
        }

        val scrollDelta = extractScrollDelta(event)
        if (scrollDelta <= 0) return

        val packageName = event.packageName?.toString() ?: "Unknown"
        ScrollTrackingRepository.recordScroll(packageName, scrollDelta)
    }

    override fun onInterrupt() {
        // Required by AccessibilityService API
    }

    override fun onUnbind(intent: Intent?): Boolean {
        ScrollTrackingRepository.setServiceActive(false)
        unregisterScreenReceiver()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        ScrollTrackingRepository.setServiceActive(false)
        unregisterScreenReceiver()
        super.onDestroy()
    }

    private fun isScreenInteractive(): Boolean {
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        return isScreenInteractive && (powerManager?.isInteractive ?: true)
    }

    private fun extractScrollDelta(event: AccessibilityEvent): Int {
        val deltaY = event.scrollDeltaY
        if (deltaY != -1 && deltaY != 0) {
            val absY = abs(deltaY)
            if (absY > 0) return absY
        }
        val deltaX = event.scrollDeltaX
        if (deltaX != -1 && deltaX != 0) {
            val absX = abs(deltaX)
            if (absX > 0) return absX
        }
        return -1
    }

    private fun unregisterScreenReceiver() {
        if (screenReceiverRegistered) {
            try {
                unregisterReceiver(screenStateReceiver)
            } catch (e: Exception) {
                // Ignore if already unregistered
            }
            screenReceiverRegistered = false
        }
    }
}
