package com.scrollodometer.app.data

import android.content.Context
import android.content.SharedPreferences

class ConsentRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isConsentGiven: Boolean
        get() = prefs.getBoolean(KEY_CONSENT_GIVEN, false)
        set(value) = prefs.edit().putBoolean(KEY_CONSENT_GIVEN, value).apply()

    fun clearConsent() {
        prefs.edit().remove(KEY_CONSENT_GIVEN).apply()
    }

    companion object {
        private const val PREFS_NAME = "scroll_odometer_consent"
        private const val KEY_CONSENT_GIVEN = "is_consent_given"
    }
}
