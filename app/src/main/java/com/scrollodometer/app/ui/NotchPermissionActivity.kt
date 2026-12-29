package com.scrollodometer.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.scrollodometer.app.data.SettingsRepository
import com.scrollodometer.app.service.FloatingNotchService
import com.scrollodometer.app.ui.theme.ScrollMeterTheme

class NotchPermissionActivity : ComponentActivity() {

    private lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        settingsRepository = SettingsRepository.getInstance(this)

        setContent {
            val appThemeMode by settingsRepository.appTheme.collectAsState()
            ScrollMeterTheme(appThemeMode = appThemeMode) {
                NotchPermissionScreen(
                    onGrantPermission = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                        startActivity(intent)
                    },
                    onNoThanks = {
                        finish()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (Settings.canDrawOverlays(this)) {
            settingsRepository.setNotchEnabled(true)
            try {
                startService(Intent(this, FloatingNotchService::class.java))
            } catch (_: Exception) {}
            finish()
        }
    }
}
