package com.scrollodometer.app.ui

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.scrollodometer.app.data.SettingsRepository
import com.scrollodometer.app.data.db.AppDatabase
import com.scrollodometer.app.data.db.DailyScrollDao
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.registry.SupportedAppRegistry
import com.scrollodometer.app.ui.theme.ScrollMeterTheme
import com.scrollodometer.app.util.ShareCardHelper
import com.scrollodometer.app.util.UnitUtils
import com.scrollodometer.app.util.isAccessibilityServiceEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    dao: DailyScrollDao? = null,
    onOpenSignalLab: () -> Unit = {},
    onOpenVerificationList: () -> Unit = {},
    onOpenDebugMetricsCheck: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val databaseDao = remember(context) {
        dao ?: AppDatabase.getInstance(context).dailyScrollDao()
    }

    val consentRepository = remember(context) { ConsentRepository(context) }
    val settingsRepository = remember(context) { SettingsRepository.getInstance(context) }

    var isEnabledBySystem by remember { mutableStateOf(isAccessibilityServiceEnabled(context)) }
    var showDisclosure by remember {
        mutableStateOf(!consentRepository.isConsentGiven && !isEnabledBySystem)
    }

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
    val todayReelsSwiped = metricsMap[SupportedAppRegistry.INSTAGRAM_PACKAGE]?.reelsSwiped ?: 0

    val scrollMeters = metricsMap.values.sumOf { m ->
        val totalPx = m.scrollPixels + m.reelsPixels
        if (totalPx > 0) m.scrollDistanceMeters * (m.scrollPixels.toDouble() / totalPx) else 0.0
    }
    val swipedMeters = metricsMap.values.sumOf { m ->
        val totalPx = m.scrollPixels + m.reelsPixels
        if (totalPx > 0) m.scrollDistanceMeters * (m.reelsPixels.toDouble() / totalPx) else 0.0
    }

    val unitSystem by settingsRepository.unitSystem.collectAsState()
    val isTrackingPaused by settingsRepository.isTrackingPaused.collectAsState()
    val ignoredPackages by settingsRepository.ignoredPackages.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val openAccessibilitySettings = {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (selectedTabIndex) {
                            0 -> "Scroll Meter"
                            1 -> "Scroll History"
                            2 -> "Settings"
                            else -> "Scroll Meter"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            ShareCardHelper.shareTodayCard(
                                context = context,
                                todayMeters = totalMeters,
                                todayReelsSwiped = todayReelsSwiped,
                                unitSystem = unitSystem
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Today's Card"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTabIndex == 0) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTabIndex == 1) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                            contentDescription = "History"
                        )
                    },
                    label = { Text("History") }
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTabIndex == 2) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = "Settings"
                        )
                    },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (selectedTabIndex) {
                0 -> {
                    // Home Screen Body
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

                        TodayDistanceCard(
                            totalMeters = totalMeters,
                            scrollMeters = scrollMeters,
                            swipedMeters = swipedMeters,
                            unitSystem = unitSystem
                        )

                        SupportedAppsBreakdownCard(
                            metricsMap = metricsMap,
                            unitSystem = unitSystem
                        )

                        ControlActionsCard(
                            onResetTodayClick = {
                                CountingEngine.resetTodayData()
                                ScrollTrackingRepository.resetStats()
                            },
                            onOpenVerificationListClick = onOpenVerificationList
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

                                androidx.compose.material3.Button(
                                    onClick = onOpenSignalLab,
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
                            },
                            onOpenDebugMetricsCheck = onOpenDebugMetricsCheck
                        )

                        RestrictedSettingCard()

                        KeepAliveCard()
                    }
                }
                1 -> {
                    // History Screen Body
                    HistoryScreen(
                        historyFlow = databaseDao.getPastDaysTotals(30),
                        unitSystem = unitSystem
                    )
                }
                2 -> {
                    // Settings Screen Body
                    SettingsScreen(
                        unitSystem = unitSystem,
                        onUnitSystemChange = { newSystem ->
                            settingsRepository.setUnitSystem(newSystem)
                        },
                        isTrackingPaused = isTrackingPaused,
                        onTrackingPausedChange = { paused ->
                            settingsRepository.setTrackingPaused(paused)
                        },
                        ignoredPackages = ignoredPackages,
                        onAppIgnoredToggle = { pkg, isIgnored ->
                            settingsRepository.setAppIgnored(pkg, isIgnored)
                        },
                        onDeleteAllData = {
                            CountingEngine.resetTodayData()
                            ScrollTrackingRepository.resetStats()
                            settingsRepository.clearAllSettings()
                            coroutineScope.launch(Dispatchers.IO) {
                                databaseDao.deleteAllData()
                            }
                        },
                        isServiceActive = isTrackingOn,
                        onOpenAccessibilitySettings = openAccessibilitySettings,
                        onReviewDisclosure = {
                            showDisclosure = true
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainContainerScreenPreview() {
    ScrollMeterTheme {
        MainContainerScreen()
    }
}
