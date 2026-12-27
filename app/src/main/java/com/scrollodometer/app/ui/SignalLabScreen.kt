package com.scrollodometer.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scrollodometer.app.lab.CensusTestSummary
import com.scrollodometer.app.lab.EventCensusRepository
import com.scrollodometer.app.lab.SignalLabRepository
import com.scrollodometer.app.lab.TestResultSummary
import com.scrollodometer.app.ui.theme.ScrollMeterTheme

data class SignalLabPreset(
    val name: String,
    val category: String,
    val expectedCount: Int,
    val description: String
)

val SIGNAL_LAB_PRESETS = listOf(
    // Retest Presets
    SignalLabPreset("R1: Reels 5s Idle & Exit", "Retest Presets", 0, "Checks phantom movement on window focus enter/leave"),
    SignalLabPreset("R2: Reels 20 Swipes (10 Up, 10 Down) & Exit", "Retest Presets", 20, "20 swipes (10 up, 10 down) & exit"),
    SignalLabPreset("R3: Reels 10 Fast Flicks Up", "Retest Presets", 10, "10 fast flicks up"),
    // Continuous
    SignalLabPreset("Chrome Article", "Continuous", 20, "~20 scrolls"),
    SignalLabPreset("Settings List", "Continuous", 20, "~20 scrolls"),
    SignalLabPreset("Photos Gallery", "Continuous", 20, "~20 scrolls"),
    // Snap Feeds
    SignalLabPreset("Instagram Reels", "Snap Feeds", 20, "20 swipes: 15 up, 5 down"),
    SignalLabPreset("Instagram Home Feed", "Snap Feeds", 20, "20 swipes"),
    SignalLabPreset("Instagram Explore Grid", "Snap Feeds", 20, "20 swipes"),
    // Traps
    SignalLabPreset("Home Screen Swipes", "Traps", 10, "10 swipes"),
    SignalLabPreset("Notification Pull", "Traps", 5, "5 pulls"),
    SignalLabPreset("Recents Switcher", "Traps", 5, "5 swipes"),
    SignalLabPreset("Horizontal Carousel", "Traps", 10, "10 swipes")
)

data class EventCensusPreset(
    val name: String,
    val expectedCount: Int,
    val description: String
)

val EVENT_CENSUS_PRESETS = listOf(
    EventCensusPreset("Instagram Reels (20 swipes)", 20, "20 swipes on Instagram Reels"),
    EventCensusPreset("Instagram Home Feed (20 swipes)", 20, "20 swipes on Instagram Home Feed"),
    EventCensusPreset("Instagram Explore Grid (20 swipes)", 20, "20 swipes on Instagram Explore Grid"),
    EventCensusPreset("Chrome Article (20 scrolls)", 20, "20 scrolls on Chrome Article"),
    EventCensusPreset("Settings List (20 scrolls)", 20, "20 scrolls on Settings List")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignalLabScreen(
    onBack: () -> Unit = {},
    onOpenDebugMetricsCheck: () -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Signal Lab Engine",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onOpenDebugMetricsCheck) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "Debug Metrics Check"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                TabRow(selectedTabIndex = selectedTabIndex) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Signal Lab", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Event Census", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (selectedTabIndex == 0) {
                SignalLabTabContent(onOpenDebugMetricsCheck = onOpenDebugMetricsCheck)
            } else {
                EventCensusTabContent()
            }
        }
    }
}

@Composable
private fun SignalLabTabContent(
    onOpenDebugMetricsCheck: () -> Unit = {}
) {
    val context = LocalContext.current
    val isRecording by SignalLabRepository.isRecording.collectAsState()
    val activeTestName by SignalLabRepository.activeTestName.collectAsState()
    val activeTestExpectedCount by SignalLabRepository.activeTestExpectedCount.collectAsState()
    val recordedEvents by SignalLabRepository.recordedEvents.collectAsState()
    val testResults by SignalLabRepository.testResults.collectAsState()

    var selectedCategory by remember { mutableStateOf("Retest Presets") }
    var selectedPreset by remember { mutableStateOf(SIGNAL_LAB_PRESETS.first()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (isRecording) {
                RecordingActiveCard(
                    testName = activeTestName ?: "Test",
                    expectedCount = activeTestExpectedCount,
                    liveEventCount = recordedEvents.size,
                    onFinishClick = {
                        SignalLabRepository.finishTest()
                    }
                )
            } else {
                TestSelectorCard(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { category ->
                        selectedCategory = category
                        val firstInCat = SIGNAL_LAB_PRESETS.firstOrNull { it.category == category }
                        if (firstInCat != null) {
                            selectedPreset = firstInCat
                        }
                    },
                    selectedPreset = selectedPreset,
                    onPresetSelected = { selectedPreset = it },
                    onStartTestClick = {
                        SignalLabRepository.startTest(selectedPreset.name, selectedPreset.expectedCount)
                    }
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val reportText = SignalLabRepository.generateReportText()
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Signal Lab Report", reportText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Report copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            enabled = testResults.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text("Copy Report")
                        }

                        OutlinedButton(
                            onClick = {
                                SignalLabRepository.clearAll()
                                Toast.makeText(context, "All tests cleared", Toast.LENGTH_SHORT).show()
                            },
                            enabled = testResults.isNotEmpty() || isRecording,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text("Clear Tests")
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenDebugMetricsCheck,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Open Debug Metrics Check")
                    }
                }
            }
        }

        item {
            Text(
                text = "Completed Tests (${testResults.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (testResults.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Text(
                        text = "No test results recorded yet. Select a preset and tap 'Start Test' above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(testResults) { summary ->
                TestResultCard(summary = summary)
            }
        }
    }
}

@Composable
private fun EventCensusTabContent() {
    val context = LocalContext.current
    val isCensusActive by EventCensusRepository.isCensusActive.collectAsState()
    val currentForegroundPackage by EventCensusRepository.currentForegroundPackage.collectAsState()
    val activeTestName by EventCensusRepository.activeTestName.collectAsState()
    val activeExpectedCount by EventCensusRepository.activeExpectedCount.collectAsState()
    val recordedEvents by EventCensusRepository.recordedEvents.collectAsState()
    val censusTestResults by EventCensusRepository.censusTestResults.collectAsState()

    var selectedPreset by remember { mutableStateOf(EVENT_CENSUS_PRESETS.first()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Foreground App:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentForegroundPackage ?: "None Detected",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            if (isCensusActive) {
                CensusRecordingActiveCard(
                    testName = activeTestName ?: "Census Test",
                    expectedCount = activeExpectedCount,
                    liveEventCount = recordedEvents.size,
                    foregroundPackage = currentForegroundPackage ?: "Unknown",
                    onFinishClick = {
                        EventCensusRepository.finishCensusTest()
                    }
                )
            } else {
                CensusSelectorCard(
                    selectedPreset = selectedPreset,
                    onPresetSelected = { selectedPreset = it },
                    onStartCensusClick = {
                        EventCensusRepository.startCensusTest(selectedPreset.name, selectedPreset.expectedCount)
                    }
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val reportText = EventCensusRepository.generateCensusReportText()
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Event Census Report", reportText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Census report copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            enabled = censusTestResults.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text("Copy Census Report to Clipboard")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                EventCensusRepository.clearCensus()
                                Toast.makeText(context, "Census data cleared", Toast.LENGTH_SHORT).show()
                            },
                            enabled = censusTestResults.isNotEmpty() || isCensusActive,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text("Clear Census Data")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Completed Census Tests (${censusTestResults.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (censusTestResults.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Text(
                        text = "No event census results recorded yet. Select a preset and tap 'Start Census' above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(censusTestResults) { summary ->
                CensusTestResultCard(summary = summary)
            }
        }
    }
}

@Composable
private fun CensusRecordingActiveCard(
    testName: String,
    expectedCount: Int,
    liveEventCount: Int,
    foregroundPackage: String,
    onFinishClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "🔴 CENSUS RECORDING IN PROGRESS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = testName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Foreground App: $foregroundPackage",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Live Events Captured: ",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "$liveEventCount",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "/ Exp: $expectedCount",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Perform interactions in target app, then return here and tap Finish Census.",
                style = MaterialTheme.typography.bodySmall
            )

            Button(
                onClick = onFinishClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Finish Census")
            }
        }
    }
}

@Composable
private fun CensusSelectorCard(
    selectedPreset: EventCensusPreset,
    onPresetSelected: (EventCensusPreset) -> Unit,
    onStartCensusClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Event Census Selector",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EVENT_CENSUS_PRESETS.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPresetSelected(preset) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (selectedPreset.name == preset.name),
                            onClick = { onPresetSelected(preset) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = preset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onStartCensusClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Start Census")
            }
        }
    }
}

@Composable
private fun CensusTestResultCard(
    summary: CensusTestSummary
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.testName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Total Events: ${summary.totalEvents} / Exp: ${summary.expectedCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Aggregate Groups (${summary.aggregateGroups.size}):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            summary.aggregateGroups.forEach { group ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 2.dp, bottom = 2.dp)
                ) {
                    Text(
                        text = "• ${group.packageName} (${group.className})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "  Type: ${group.eventTypeName} | Count: ${group.eventCount} | Bursts: ${group.burstCount}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "  Present Fields: ${group.presentFields}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (group.samples.isNotEmpty()) {
                        val sampleStr = group.samples.joinToString("; ") { it.toSummaryString() }
                        Text(
                            text = "  Samples: $sampleStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingActiveCard(
    testName: String,
    expectedCount: Int,
    liveEventCount: Int,
    onFinishClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "🔴 RECORDING IN PROGRESS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = testName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Live Events Captured: ",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "$liveEventCount",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "/ Exp: $expectedCount",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "Perform scrolls/swipes in the target app, then return here and tap Finish Test.",
                style = MaterialTheme.typography.bodySmall
            )

            Button(
                onClick = onFinishClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Finish Test")
            }
        }
    }
}

@Composable
private fun TestSelectorCard(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    selectedPreset: SignalLabPreset,
    onPresetSelected: (SignalLabPreset) -> Unit,
    onStartTestClick: () -> Unit
) {
    val categories = listOf("Retest Presets", "Continuous", "Snap Feeds", "Traps")
    val filteredPresets = SIGNAL_LAB_PRESETS.filter { it.category == selectedCategory }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Guided Test Selector",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = (selectedCategory == category),
                        onClick = { onCategorySelected(category) },
                        label = { Text(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                filteredPresets.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPresetSelected(preset) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (selectedPreset.name == preset.name),
                            onClick = { onPresetSelected(preset) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = preset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onStartTestClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Start Test: ${selectedPreset.name}")
            }
        }
    }
}

@Composable
private fun TestResultCard(
    summary: TestResultSummary
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.testName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Events: ${summary.eventCount} / Exp: ${summary.expectedCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Fields Present: ${summary.fieldsPresent}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            MethodRow(label = "Method A (Delta Sum)", value = "${summary.methodADeltaSumPx} px")
            MethodRow(
                label = "Method B (Position Diff)",
                value = if (summary.methodADeltaSumPx == 0 && summary.methodBPosDiffPx > 0) "${summary.methodBPosDiffPx} px (fallback)" else "0 px (unused)"
            )
            MethodRow(label = "Method D (Swipe Bursts)", value = "${summary.methodDSwipeBursts} bursts")
        }
    }
}

@Composable
private fun MethodRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignalLabScreenPreview() {
    ScrollMeterTheme {
        SignalLabScreen()
    }
}
