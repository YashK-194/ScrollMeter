package com.scrollodometer.app.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import com.scrollodometer.app.data.ScrollTrackingRepository
import com.scrollodometer.app.data.db.AppDatabase
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.lab.EventCensusRepository
import com.scrollodometer.app.lab.SignalLabRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.abs

class ScrollAccessibilityService : AccessibilityService() {

    private var isScreenInteractive: Boolean = true
    private var screenReceiverRegistered: Boolean = false
    private var serviceScope: CoroutineScope? = null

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

        val database = AppDatabase.getInstance(this)
        CountingEngine.init(database.dailyScrollDao(), this)

        ensureNonTextEventMaskActive()

        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        isScreenInteractive = powerManager?.isInteractive ?: true

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
        screenReceiverRegistered = true

        serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        serviceScope?.launch {
            SignalLabRepository.isRecording.collect { isRecording ->
                if (isRecording) {
                    ensureNonTextEventMaskActive()
                }
            }
        }
        serviceScope?.launch {
            EventCensusRepository.isCensusActive.collect { isCensusActive ->
                if (isCensusActive) {
                    ensureNonTextEventMaskActive()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val eventType = event.eventType
        val pkgName = event.packageName?.toString()
        val className = event.className?.toString()
        val timestampMs = System.currentTimeMillis()

        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            CountingEngine.onWindowStateChanged(pkgName, className, timestampMs)
            EventCensusRepository.updateForegroundPackage(pkgName)
            SignalLabRepository.onWindowStateChanged(timestampMs)
        }

        if (!isScreenInteractive()) return

        // Strictly filter out any text/notification event types. Never read text or content descriptions.
        if (isTextOrNotificationEvent(eventType)) {
            return
        }

        if (EventCensusRepository.isCensusActive.value) {
            ensureNonTextEventMaskActive()
            EventCensusRepository.recordCensusEvent(
                eventType = eventType,
                packageName = pkgName,
                className = className,
                scrollDeltaY = event.scrollDeltaY,
                scrollDeltaX = event.scrollDeltaX,
                scrollY = event.scrollY,
                scrollX = event.scrollX,
                fromIndex = event.fromIndex,
                toIndex = event.toIndex,
                itemCount = event.itemCount
            )
        }

        if (SignalLabRepository.isRecording.value) {
            ensureNonTextEventMaskActive()
            SignalLabRepository.recordEvent(
                packageName = pkgName,
                className = className,
                scrollDeltaY = event.scrollDeltaY,
                scrollDeltaX = event.scrollDeltaX,
                scrollY = event.scrollY,
                scrollX = event.scrollX,
                fromIndex = event.fromIndex,
                toIndex = event.toIndex,
                itemCount = event.itemCount
            )
        }

        if (eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        val dY = if (event.scrollDeltaY != -1) event.scrollDeltaY else 0
        val dX = if (event.scrollDeltaX != -1) event.scrollDeltaX else 0

        val ydpi = resources?.displayMetrics?.ydpi?.let { if (it > 0f) it else 160.0f } ?: 160.0f
        val isCounted = CountingEngine.processScrollEvent(
            packageName = pkgName,
            dX = dX,
            dY = dY,
            ydpi = ydpi,
            timestampMs = timestampMs,
            className = className
        )

        if (isCounted) {
            val scrollDelta = abs(dY)
            ScrollTrackingRepository.recordScroll(pkgName ?: "Unknown", scrollDelta)
        }
    }

    fun ensureNonTextEventMaskActive() {
        val info = serviceInfo ?: return
        if ((info.eventTypes and NON_TEXT_EVENT_MASK) != NON_TEXT_EVENT_MASK) {
            info.eventTypes = info.eventTypes or NON_TEXT_EVENT_MASK
            serviceInfo = info
        }
    }

    override fun onInterrupt() {
        // Required by AccessibilityService API
    }

    override fun onUnbind(intent: Intent?): Boolean {
        ScrollTrackingRepository.setServiceActive(false)
        unregisterScreenReceiver()
        cancelServiceScope()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        ScrollTrackingRepository.setServiceActive(false)
        unregisterScreenReceiver()
        cancelServiceScope()
        super.onDestroy()
    }

    private fun cancelServiceScope() {
        serviceScope?.cancel()
        serviceScope = null
    }

    private fun isScreenInteractive(): Boolean {
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        return isScreenInteractive && (powerManager?.isInteractive ?: true)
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

    companion object {
        const val NON_TEXT_EVENT_MASK = AccessibilityEvent.TYPE_VIEW_SCROLLED or
                AccessibilityEvent.TYPE_VIEW_SELECTED or
                AccessibilityEvent.TYPE_VIEW_CLICKED or
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOWS_CHANGED or
                AccessibilityEvent.TYPE_VIEW_FOCUSED or
                AccessibilityEvent.TYPE_TOUCH_INTERACTION_START or
                AccessibilityEvent.TYPE_TOUCH_INTERACTION_END or
                AccessibilityEvent.TYPE_GESTURE_DETECTION_START or
                AccessibilityEvent.TYPE_GESTURE_DETECTION_END

        fun isTextOrNotificationEvent(eventType: Int): Boolean {
            return eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED ||
                    eventType == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED ||
                    eventType == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED ||
                    eventType == AccessibilityEvent.TYPE_ANNOUNCEMENT
        }
    }
}
