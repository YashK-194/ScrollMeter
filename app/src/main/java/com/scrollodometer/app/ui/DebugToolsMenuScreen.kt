package com.scrollodometer.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scrollodometer.app.data.ScrollTrackingRepository
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.lab.EventCensusRepository
import com.scrollodometer.app.ui.theme.AppTheme
import com.scrollodometer.app.ui.theme.ScrollMeterTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugToolsMenuScreen(
    onBack: () -> Unit,
    onOpenSignalLab: () -> Unit,
    onOpenVerificationList: () -> Unit,
    onOpenDebugMetricsCheck: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEventCensusDialog by remember { mutableStateOf(false) }

    if (showEventCensusDialog) {
        val recordedEvents by EventCensusRepository.recordedEvents.collectAsState()
        val testResults by EventCensusRepository.censusTestResults.collectAsState()

        AlertDialog(
            onDismissRequest = { showEventCensusDialog = false },
            title = {
                Text(
                    text = "Event Census Inspector",
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Total Recorded Events: ${recordedEvents.size}",
                        style = AppTheme.typography.body,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.ink
                    )
                    Text(
                        text = "Recorded Test Suites: ${testResults.size}",
                        style = AppTheme.typography.meta,
                        color = AppTheme.colors.accent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (recordedEvents.isEmpty()) {
                        Text(
                            text = "No events logged in the census repository yet.",
                            style = AppTheme.typography.smallLabel,
                            color = AppTheme.colors.muted
                        )
                    } else {
                        recordedEvents.takeLast(10).forEach { ev ->
                            Text(
                                text = "• ${ev.packageName} (${ev.eventTypeName}): dY=${ev.scrollDeltaY ?: 0}",
                                style = AppTheme.typography.smallLabel,
                                color = AppTheme.colors.muted
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEventCensusDialog = false }) {
                    Text("Close", color = AppTheme.colors.accent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Debug Tools Menu",
                        style = AppTheme.typography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.ink
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppTheme.colors.ink
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppTheme.colors.card,
                    titleContentColor = AppTheme.colors.ink
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Isolated Internal Testing Utilities",
                style = AppTheme.typography.meta,
                color = AppTheme.colors.muted
            )

            // 1. Signal Lab Engine
            DebugToolMenuItemCard(
                icon = Icons.Default.Science,
                title = "Signal Lab Engine",
                description = "Record accessibility scroll signals across target apps and generate multi-method distance accuracy reports.",
                buttonText = "Open Signal Lab",
                onClick = onOpenSignalLab
            )

            // 2. Event Census
            DebugToolMenuItemCard(
                icon = Icons.Default.Assessment,
                title = "Event Census Inspector",
                description = "View recorded raw signal event counts, burst groupings, and present field signatures.",
                buttonText = "View Event Census",
                onClick = { showEventCensusDialog = true }
            )

            // 3. Known-Length Verification List
            DebugToolMenuItemCard(
                icon = Icons.Default.Checklist,
                title = "Known-Length Verification List",
                description = "Run verification test sequences against fixed pixel height lists to validate displacement calculation accuracy.",
                buttonText = "Open Verification List",
                onClick = onOpenVerificationList
            )

            // 4. Raw Metrics Check Screen
            DebugToolMenuItemCard(
                icon = Icons.Default.DeveloperMode,
                title = "Raw Metrics Check Screen",
                description = "View live internal metrics, raw pixel scroll deltas, reels pixel counts, and active calculation states.",
                buttonText = "Open Raw Metrics Check",
                onClick = onOpenDebugMetricsCheck
            )

            // 5. Reset Buttons Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppTheme.shapes.cards,
                colors = CardDefaults.cardColors(
                    containerColor = AppTheme.colors.card,
                    contentColor = AppTheme.colors.ink
                ),
                border = BorderStroke(AppTheme.shapes.borderWidth, AppTheme.colors.line),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = null,
                            tint = AppTheme.colors.accent
                        )
                        Text(
                            text = "Reset Controls",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Reset today's in-memory tracking metrics or clear live accessibility statistics.",
                        style = AppTheme.typography.body,
                        color = AppTheme.colors.muted
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                CountingEngine.resetTodayData()
                                ScrollTrackingRepository.resetStats()
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, AppTheme.colors.line)
                        ) {
                            Text("Reset Today Data", color = AppTheme.colors.ink)
                        }

                        Button(
                            onClick = {
                                ScrollTrackingRepository.resetStats()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTheme.colors.accent,
                                contentColor = AppTheme.colors.onAccent
                            )
                        ) {
                            Text("Reset Stats")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DebugToolMenuItemCard(
    icon: ImageVector,
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppTheme.shapes.cards,
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.colors.card,
            contentColor = AppTheme.colors.ink
        ),
        border = BorderStroke(AppTheme.shapes.borderWidth, AppTheme.colors.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppTheme.colors.accent
                )
                Text(
                    text = title,
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = description,
                style = AppTheme.typography.body,
                color = AppTheme.colors.muted
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.accent,
                    contentColor = AppTheme.colors.onAccent
                )
            ) {
                Text(buttonText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DebugToolsMenuScreenPreview() {
    ScrollMeterTheme {
        DebugToolsMenuScreen(
            onBack = {},
            onOpenSignalLab = {},
            onOpenVerificationList = {},
            onOpenDebugMetricsCheck = {}
        )
    }
}
