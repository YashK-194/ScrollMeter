package com.scrollodometer.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.scrollodometer.app.data.ConsentRepository
import com.scrollodometer.app.data.ScrollTrackingRepository
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.ui.ControlActionsCard
import com.scrollodometer.app.ui.DebugPanelCard
import com.scrollodometer.app.ui.KeepAliveCard
import com.scrollodometer.app.ui.KnownLengthListScreen
import com.scrollodometer.app.ui.KnownLengthVerificationActivity
import com.scrollodometer.app.ui.ProminentDisclosureDialog
import com.scrollodometer.app.ui.RestrictedSettingCard
import com.scrollodometer.app.ui.SignalLabScreen
import com.scrollodometer.app.ui.StatusCard
import com.scrollodometer.app.ui.SupportedAppsBreakdownCard
import com.scrollodometer.app.ui.TodayDistanceCard
import com.scrollodometer.app.ui.theme.ScrollMeterTheme
import com.scrollodometer.app.util.isAccessibilityServiceEnabled

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScrollMeterTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val consentRepository = remember { ConsentRepository(context) }

    var isEnabledBySystem by remember { mutableStateOf(isAccessibilityServiceEnabled(context)) }
    var showDisclosure by remember {
        mutableStateOf(!consentRepository.isConsentGiven && !isEnabledBySystem)
    }

    var showSignalLab by remember { mutableStateOf(false) }
    var showKnownLengthVerification by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isEnabledBySystem = isAccessibilityServiceEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isServiceActiveState by ScrollTrackingRepository.isServiceActive.collectAsState()
    val isTrackingOn = isServiceActiveState || isEnabledBySystem

    val totalEvents by ScrollTrackingRepository.totalEventsCount.collectAsState()
    val lastAppPackage by ScrollTrackingRepository.lastAppPackage.collectAsState()
    val lastScrollDeltaPx by ScrollTrackingRepository.lastScrollAmountPx.collectAsState()
    val todayTotalScrollPx by ScrollTrackingRepository.todayTotalScrollPx.collectAsState()

    val metricsMap by CountingEngine.metricsFlow.collectAsState()
    val totalMeters = metricsMap.values.sumOf { it.scrollDistanceMeters }

    val openAccessibilitySettings = {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        context.startActivity(intent)
    }

    if (showDisclosure) {
        ProminentDisclosureDialog(
            onAgree = {
                consentRepository.isConsentGiven = true
                showDisclosure = false
                openAccessibilitySettings()
            },
            onDismiss = {
                showDisclosure = false
            }
        )
    }

    if (showKnownLengthVerification) {
        KnownLengthListScreen(
            onBack = { showKnownLengthVerification = false }
        )
    } else if (showSignalLab) {
        SignalLabScreen(
            onBack = { showSignalLab = false }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Scroll Meter",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatusCard(
                        isTrackingOn = isTrackingOn,
                        onConfigureClick = {
                            if (!consentRepository.isConsentGiven) {
                                showDisclosure = true
                            } else {
                                openAccessibilitySettings()
                            }
                        }
                    )

                    TodayDistanceCard(totalMeters = totalMeters)

                    SupportedAppsBreakdownCard(metricsMap = metricsMap)

                    ControlActionsCard(
                        onResetTodayClick = {
                            CountingEngine.resetTodayData()
                            ScrollTrackingRepository.resetStats()
                        },
                        onOpenVerificationListClick = {
                            try {
                                val intent = Intent(context, KnownLengthVerificationActivity::class.java)
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                showKnownLengthVerification = true
                            }
                        }
                    )

                    // Signal Lab Entry Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Signal Lab Engine",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "Record accessibility scroll signals across apps and generate method evaluation reports.",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { showSignalLab = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Signal Lab")
                            }
                        }
                    }

                    DebugPanelCard(
                        totalEvents = totalEvents,
                        lastAppPackage = lastAppPackage,
                        lastScrollDeltaPx = lastScrollDeltaPx,
                        todayTotalScrollPx = todayTotalScrollPx,
                        onResetClick = {
                            ScrollTrackingRepository.resetStats()
                        }
                    )

                    RestrictedSettingCard()

                    KeepAliveCard()
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    ScrollMeterTheme {
        MainScreen()
    }
}
