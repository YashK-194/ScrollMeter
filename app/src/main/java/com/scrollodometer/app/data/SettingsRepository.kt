package com.scrollodometer.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    enum class UnitSystem {
        METRIC, IMPERIAL
    }

    private val _unitSystem = MutableStateFlow(
        try {
            UnitSystem.valueOf(prefs.getString(KEY_UNIT_SYSTEM, UnitSystem.METRIC.name) ?: UnitSystem.METRIC.name)
        } catch (_: Exception) {
            UnitSystem.METRIC
        }
    )
    val unitSystem: StateFlow<UnitSystem> = _unitSystem.asStateFlow()

    private val _isTrackingPaused = MutableStateFlow(
        prefs.getBoolean(KEY_TRACKING_PAUSED, false)
    )
    val isTrackingPaused: StateFlow<Boolean> = _isTrackingPaused.asStateFlow()

    private val _ignoredPackages = MutableStateFlow(
        prefs.getStringSet(KEY_IGNORED_PACKAGES, emptySet()) ?: emptySet()
    )
    val ignoredPackages: StateFlow<Set<String>> = _ignoredPackages.asStateFlow()

    fun setUnitSystem(unitSystem: UnitSystem) {
        _unitSystem.value = unitSystem
        prefs.edit().putString(KEY_UNIT_SYSTEM, unitSystem.name).apply()
    }

    fun setTrackingPaused(paused: Boolean) {
        _isTrackingPaused.value = paused
        prefs.edit().putBoolean(KEY_TRACKING_PAUSED, paused).apply()
    }

    fun setAppIgnored(packageName: String, ignored: Boolean) {
        val current = _ignoredPackages.value.toMutableSet()
        if (ignored) {
            current.add(packageName)
        } else {
            current.remove(packageName)
        }
        _ignoredPackages.value = current.toSet()
        prefs.edit().putStringSet(KEY_IGNORED_PACKAGES, current).apply()
    }

    fun isAppIgnored(packageName: String): Boolean {
        return _ignoredPackages.value.contains(packageName)
    }

    fun clearAllSettings() {
        prefs.edit().clear().apply()
        _unitSystem.value = UnitSystem.METRIC
        _isTrackingPaused.value = false
        _ignoredPackages.value = emptySet()
    }

    companion object {
        private const val PREFS_NAME = "scroll_odometer_settings"
        private const val KEY_UNIT_SYSTEM = "unit_system"
        private const val KEY_TRACKING_PAUSED = "tracking_paused"
        private const val KEY_IGNORED_PACKAGES = "ignored_packages"

        @Volatile
        private var INSTANCE: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = SettingsRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
