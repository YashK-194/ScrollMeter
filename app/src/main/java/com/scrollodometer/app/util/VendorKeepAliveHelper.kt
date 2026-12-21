package com.scrollodometer.app.util

import android.os.Build
import java.util.Locale

data class VendorKeepAliveInfo(
    val vendorName: String,
    val steps: List<String>
)

object VendorKeepAliveHelper {

    fun getKeepAliveInstructions(): VendorKeepAliveInfo {
        return getKeepAliveInstructionsForManufacturer(Build.MANUFACTURER)
    }

    fun getKeepAliveInstructionsForManufacturer(manufacturerRaw: String): VendorKeepAliveInfo {
        val manufacturer = manufacturerRaw.lowercase(Locale.ROOT)
        return when {
            manufacturer.contains("xiaomi") || manufacturer.contains("poco") || manufacturer.contains("redmi") -> {
                VendorKeepAliveInfo(
                    vendorName = "Xiaomi / Poco",
                    steps = listOf(
                        "1. Open Settings -> Apps -> Manage Apps -> Scroll Meter.",
                        "2. Enable 'Autostart'.",
                        "3. Set Battery Saver to 'No restrictions'.",
                        "4. Lock the app in the recent apps / task switcher."
                    )
                )
            }
            manufacturer.contains("samsung") -> {
                VendorKeepAliveInfo(
                    vendorName = "Samsung",
                    steps = listOf(
                        "1. Open Settings -> Battery and device care -> Battery.",
                        "2. Tap 'Background usage limits' -> 'Never sleeping apps'.",
                        "3. Add Scroll Meter to the list.",
                        "4. Disable 'Put unused apps to sleep'."
                    )
                )
            }
            manufacturer.contains("oneplus") || manufacturer.contains("oppo") || manufacturer.contains("realme") || manufacturer.contains("vivo") -> {
                VendorKeepAliveInfo(
                    vendorName = "OnePlus / Oppo / Vivo / Realme",
                    steps = listOf(
                        "1. Open Settings -> Battery -> App Battery Management.",
                        "2. Find Scroll Meter and enable 'Allow background activity'.",
                        "3. Disable 'Optimize battery use' for Scroll Meter.",
                        "4. Lock the app in Recent Apps overview."
                    )
                )
            }
            manufacturer.contains("huawei") || manufacturer.contains("honor") -> {
                VendorKeepAliveInfo(
                    vendorName = "Huawei / Honor",
                    steps = listOf(
                        "1. Open Settings -> Battery -> App launch.",
                        "2. Find Scroll Meter, disable 'Manage automatically'.",
                        "3. Enable 'Auto-launch', 'Secondary launch', and 'Run in background'.",
                        "4. Lock app in recent apps screen."
                    )
                )
            }
            manufacturer.contains("google") -> {
                VendorKeepAliveInfo(
                    vendorName = "Pixel",
                    steps = listOf(
                        "1. Open Settings -> Apps -> Scroll Meter -> App battery usage.",
                        "2. Select 'Unrestricted' battery usage."
                    )
                )
            }
            else -> {
                val formattedName = if (manufacturerRaw.isNotBlank()) {
                    manufacturerRaw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                } else {
                    "Generic"
                }
                VendorKeepAliveInfo(
                    vendorName = formattedName,
                    steps = listOf(
                        "1. Open Settings -> Apps -> Scroll Meter.",
                        "2. Select Battery / Battery usage.",
                        "3. Set battery optimization to 'Unrestricted' or 'Don't optimize'.",
                        "4. Allow background execution and autostart if available."
                    )
                )
            }
        }
    }
}
