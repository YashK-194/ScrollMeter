package com.scrollodometer.app.util

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityManager
import com.scrollodometer.app.service.ScrollAccessibilityService

fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val expectedComponentName = ComponentName(context, ScrollAccessibilityService::class.java)

    val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    val enabledServices = am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
    if (enabledServices != null) {
        for (service in enabledServices) {
            val serviceComponent = ComponentName(
                service.resolveInfo.serviceInfo.packageName,
                service.resolveInfo.serviceInfo.name
            )
            if (serviceComponent == expectedComponentName) {
                return true
            }
        }
    }

    val accessibilityEnabled = try {
        Settings.Secure.getInt(context.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED)
    } catch (e: Settings.SettingNotFoundException) {
        0
    }

    if (accessibilityEnabled == 1) {
        val settingValue = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        if (settingValue != null) {
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(settingValue)
            while (splitter.hasNext()) {
                val accessibilityService = splitter.next()
                if (accessibilityService.equals(expectedComponentName.flattenToString(), ignoreCase = true) ||
                    accessibilityService.equals(expectedComponentName.flattenToShortString(), ignoreCase = true)
                ) {
                    return true
                }
            }
        }
    }
    return false
}
