package com.scrollodometer.app.service

import android.view.accessibility.AccessibilityEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrollAccessibilityServiceTest {

    @Test
    fun testTextAndNotificationEventsAreStrictlyFiltered() {
        assertTrue(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED))
        assertTrue(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED))
        assertTrue(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED))
        assertTrue(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_ANNOUNCEMENT))
    }

    @Test
    fun testNonTextEventsAreNotFilteredAsTextOrNotification() {
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_VIEW_SCROLLED))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_VIEW_SELECTED))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_VIEW_CLICKED))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_WINDOWS_CHANGED))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_GESTURE_DETECTION_START))
        assertFalse(ScrollAccessibilityService.isTextOrNotificationEvent(AccessibilityEvent.TYPE_GESTURE_DETECTION_END))
    }

    @Test
    fun testNonTextEventMaskContainsAllNonTextEventTypes() {
        val mask = ScrollAccessibilityService.NON_TEXT_EVENT_MASK

        assertEquals(AccessibilityEvent.TYPE_VIEW_SCROLLED, mask and AccessibilityEvent.TYPE_VIEW_SCROLLED)
        assertEquals(AccessibilityEvent.TYPE_VIEW_SELECTED, mask and AccessibilityEvent.TYPE_VIEW_SELECTED)
        assertEquals(AccessibilityEvent.TYPE_VIEW_CLICKED, mask and AccessibilityEvent.TYPE_VIEW_CLICKED)
        assertEquals(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, mask and AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
        assertEquals(AccessibilityEvent.TYPE_WINDOWS_CHANGED, mask and AccessibilityEvent.TYPE_WINDOWS_CHANGED)
        assertEquals(AccessibilityEvent.TYPE_VIEW_FOCUSED, mask and AccessibilityEvent.TYPE_VIEW_FOCUSED)
        assertEquals(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, mask and AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
        assertEquals(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END, mask and AccessibilityEvent.TYPE_TOUCH_INTERACTION_END)
        assertEquals(AccessibilityEvent.TYPE_GESTURE_DETECTION_START, mask and AccessibilityEvent.TYPE_GESTURE_DETECTION_START)
        assertEquals(AccessibilityEvent.TYPE_GESTURE_DETECTION_END, mask and AccessibilityEvent.TYPE_GESTURE_DETECTION_END)
    }
}
