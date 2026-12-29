package com.scrollodometer.app.data

import android.content.Context
import android.content.SharedPreferences
import com.scrollodometer.app.ui.theme.AppThemeMode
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

    private val _appTheme = MutableStateFlow(
        try {
            AppThemeMode.valueOf(prefs.getString(KEY_APP_THEME, AppThemeMode.CREAM_BROWN.name) ?: AppThemeMode.CREAM_BROWN.name)
        } catch (_: Exception) {
            AppThemeMode.CREAM_BROWN
        }
    )
    val appTheme: StateFlow<AppThemeMode> = _appTheme.asStateFlow()

    private val _isTrackingPaused = MutableStateFlow(
        prefs.getBoolean(KEY_TRACKING_PAUSED, false)
    )
    val isTrackingPaused: StateFlow<Boolean> = _isTrackingPaused.asStateFlow()

    private val _ignoredPackages = MutableStateFlow(
        prefs.getStringSet(KEY_IGNORED_PACKAGES, emptySet()) ?: emptySet()
    )
    val ignoredPackages: StateFlow<Set<String>> = _ignoredPackages.asStateFlow()

    private val _isNotchEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_NOTCH_ENABLED, false)
    )
    val isNotchEnabled: StateFlow<Boolean> = _isNotchEnabled.asStateFlow()

    private val _isNotchRightSide = MutableStateFlow(
        prefs.getBoolean(KEY_NOTCH_RIGHT_SIDE, false)
    )
    val isNotchRightSide: StateFlow<Boolean> = _isNotchRightSide.asStateFlow()

    private val _notchHeightPercent = MutableStateFlow(
        try {
            prefs.getFloat(KEY_NOTCH_HEIGHT_PERCENT, 0.3f)
        } catch (_: Exception) {
            0.3f
        }
    )
    val notchHeightPercent: StateFlow<Float> = _notchHeightPercent.asStateFlow()

    private val _isNotchPulseEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_NOTCH_PULSE_ENABLED, true)
    )
    val isNotchPulseEnabled: StateFlow<Boolean> = _isNotchPulseEnabled.asStateFlow()

    fun setUnitSystem(unitSystem: UnitSystem) {
        _unitSystem.value = unitSystem
        prefs.edit().putString(KEY_UNIT_SYSTEM, unitSystem.name).apply()
    }

    fun setAppTheme(mode: AppThemeMode) {
        _appTheme.value = mode
        prefs.edit().putString(KEY_APP_THEME, mode.name).apply()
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

    fun setNotchEnabled(enabled: Boolean) {
        _isNotchEnabled.value = enabled
        prefs.edit().putBoolean(KEY_NOTCH_ENABLED, enabled).apply()
    }

    fun setNotchRightSide(isRight: Boolean) {
        _isNotchRightSide.value = isRight
        prefs.edit().putBoolean(KEY_NOTCH_RIGHT_SIDE, isRight).apply()
    }

    fun setNotchHeightPercent(percent: Float) {
        val clamped = percent.coerceIn(0f, 1f)
        _notchHeightPercent.value = clamped
        prefs.edit().putFloat(KEY_NOTCH_HEIGHT_PERCENT, clamped).apply()
    }

    fun setNotchPulseEnabled(enabled: Boolean) {
        _isNotchPulseEnabled.value = enabled
        prefs.edit().putBoolean(KEY_NOTCH_PULSE_ENABLED, enabled).apply()
    }

    fun clearAllSettings() {
        prefs.edit().clear().apply()
        _unitSystem.value = UnitSystem.METRIC
        _appTheme.value = AppThemeMode.CREAM_BROWN
        _isTrackingPaused.value = false
        _ignoredPackages.value = emptySet()
        _isNotchEnabled.value = false
        _isNotchRightSide.value = false
        _notchHeightPercent.value = 0.3f
        _isNotchPulseEnabled.value = true
    }

    companion object {
        private const val PREFS_NAME = "scroll_odometer_settings"
        private const val KEY_UNIT_SYSTEM = "unit_system"
        private const val KEY_APP_THEME = "app_theme"
        private const val KEY_TRACKING_PAUSED = "tracking_paused"
        private const val KEY_IGNORED_PACKAGES = "ignored_packages"
        private const val KEY_NOTCH_ENABLED = "notch_enabled"
        private const val KEY_NOTCH_RIGHT_SIDE = "notch_right_side"
        private const val KEY_NOTCH_HEIGHT_PERCENT = "notch_height_percent"
        private const val KEY_NOTCH_PULSE_ENABLED = "notch_pulse_enabled"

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
