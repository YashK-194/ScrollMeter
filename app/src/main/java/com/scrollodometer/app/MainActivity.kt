package com.scrollodometer.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.scrollodometer.app.data.SettingsRepository
import com.scrollodometer.app.ui.DebugMetricsCheckScreen
import com.scrollodometer.app.ui.DebugToolsMenuScreen
import com.scrollodometer.app.ui.KnownLengthListScreen
import com.scrollodometer.app.ui.KnownLengthVerificationActivity
import com.scrollodometer.app.ui.MainContainerScreen
import com.scrollodometer.app.ui.SignalLabScreen
import com.scrollodometer.app.ui.theme.ScrollMeterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsRepository = remember(context) { SettingsRepository.getInstance(context) }
            val appThemeMode by settingsRepository.appTheme.collectAsState()
            ScrollMeterTheme(appThemeMode = appThemeMode) {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var showSignalLab by remember { mutableStateOf(false) }
    var showKnownLengthVerification by remember { mutableStateOf(false) }
    var showDebugMetricsCheck by remember { mutableStateOf(false) }
    var showDebugMenu by remember { mutableStateOf(false) }

    if (showDebugMetricsCheck) {
        DebugMetricsCheckScreen(
            onBack = { showDebugMetricsCheck = false }
        )
    } else if (showKnownLengthVerification) {
        KnownLengthListScreen(
            onBack = { showKnownLengthVerification = false }
        )
    } else if (showSignalLab) {
        SignalLabScreen(
            onBack = { showSignalLab = false },
            onOpenDebugMetricsCheck = { showDebugMetricsCheck = true }
        )
    } else if (showDebugMenu) {
        DebugToolsMenuScreen(
            onBack = { showDebugMenu = false },
            onOpenSignalLab = { showSignalLab = true },
            onOpenVerificationList = {
                try {
                    val intent = Intent(context, KnownLengthVerificationActivity::class.java)
                    context.startActivity(intent)
                } catch (_: Exception) {
                    showKnownLengthVerification = true
                }
            },
            onOpenDebugMetricsCheck = { showDebugMetricsCheck = true }
        )
    } else {
        MainContainerScreen(
            onOpenDebugMenu = { showDebugMenu = true }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    ScrollMeterTheme {
        MainScreen()
    }
}
