package com.scrollodometer.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scrollodometer.app.data.db.AppDatabase
import com.scrollodometer.app.data.db.DailyScrollDao
import com.scrollodometer.app.data.db.HourlyScrollDao
import com.scrollodometer.app.data.db.MilestoneReachedDao
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.ui.theme.ScrollMeterTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HourBucket(
    val hour: Int,
    val distanceMeters: Double,
    val swipesCount: Int
)

data class MilestoneItemState(
    val definition: CountingEngine.MilestoneDefinition,
    val isReached: Boolean,
    val timestampMs: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugMetricsCheckScreen(
    onBack: () -> Unit = {},
    dailyScrollDao: DailyScrollDao? = null,
    hourlyScrollDao: HourlyScrollDao? = null,
    milestoneReachedDao: MilestoneReachedDao? = null
) {
    val context = LocalContext.current
    val db = remember(context) { AppDatabase.getInstance(context) }
    val dao = dailyScrollDao ?: db.dailyScrollDao()

    val liveMetricsMap by CountingEngine.metricsFlow.collectAsState()
    val currentDateStr = CountingEngine.getCurrentDateString()

    var yesterdayDistance by remember { mutableDoubleStateOf(0.0) }
    var yesterdaySwipes by remember { mutableIntStateOf(0) }

    val yesterdayDateStr = remember(currentDateStr) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(currentDateStr) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, -1)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            ""
        }
    }

    LaunchedEffect(yesterdayDateStr) {
        if (yesterdayDateStr.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                try {
                    val list = dao.getTodayAppTotalsList(yesterdayDateStr)
                    yesterdayDistance = list.sumOf { it.scrollDistanceMeters }
                    yesterdaySwipes = list.sumOf { it.swipesCount }
                } catch (_: Exception) {
                    yesterdayDistance = 0.0
                    yesterdaySwipes = 0
                }
            }
        }
    }

    val todayTotalDistance = liveMetricsMap.values.sumOf { it.scrollDistanceMeters }
    val todayTotalSwipes = liveMetricsMap.values.sumOf { it.swipesCount }

    // Hourly buckets 0..23
    val bufferedHourly = CountingEngine.getBufferedHourlyMetrics()
    val hourlyData = remember(bufferedHourly, liveMetricsMap) {
        (0..23).map { hour ->
            val hourItems = bufferedHourly.values.filter { it.hour == hour }
            val dist = hourItems.sumOf { it.distanceMeters }
            val swipes = hourItems.sumOf { it.swipesCount }
            HourBucket(hour = hour, distanceMeters = dist, swipesCount = swipes)
        }
    }

    // Milestones
    val bufferedMilestones = CountingEngine.getBufferedMilestones()
    val milestoneData = remember(bufferedMilestones, liveMetricsMap) {
        CountingEngine.ALL_MILESTONES.map { def ->
            val entity = bufferedMilestones["${currentDateStr}_${def.id}"]
                ?: bufferedMilestones.values.find { it.milestoneId == def.id }
            val reached = entity != null || todayTotalDistance >= def.thresholdMeters
            val timestamp = entity?.reachedTimestampMs ?: 0L
            MilestoneItemState(
                definition = def,
                isReached = reached,
                timestampMs = timestamp
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Debug Metrics Check",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Today & Yesterday Comparison Card
                item {
                    TodayYesterdayComparisonCard(
                        todayDistance = todayTotalDistance,
                        todaySwipes = todayTotalSwipes,
                        yesterdayDistance = yesterdayDistance,
                        yesterdaySwipes = yesterdaySwipes
                    )
                }

                // 2. Per-App Breakdown Card
                item {
                    PerAppBreakdownCard(
                        appsList = liveMetricsMap.values.toList()
                    )
                }

                // 3. 24 Hourly Buckets (0..23)
                item {
                    HourlyBucketsCard(
                        hourlyBuckets = hourlyData
                    )
                }

                // 4. Milestone Reached Times
                item {
                    MilestonesListCard(
                        milestones = milestoneData
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayYesterdayComparisonCard(
    todayDistance: Double,
    todaySwipes: Int,
    yesterdayDistance: Double,
    yesterdaySwipes: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Today vs Yesterday Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricSummaryBox(
                    label = "Today's Total",
                    distance = todayDistance,
                    swipes = todaySwipes,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                MetricSummaryBox(
                    label = "Yesterday's Total",
                    distance = yesterdayDistance,
                    swipes = yesterdaySwipes,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Distance % Change:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                ChangeBadge(
                    changeText = formatPercentChange(todayDistance, yesterdayDistance)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Swipes % Change:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                ChangeBadge(
                    changeText = formatPercentChange(todaySwipes.toDouble(), yesterdaySwipes.toDouble())
                )
            }
        }
    }
}

@Composable
private fun MetricSummaryBox(
    label: String,
    distance: Double,
    swipes: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format(Locale.US, "%.2f m", distance),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$swipes swipes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun ChangeBadge(changeText: String) {
    val isPositive = changeText.startsWith("+")
    val isZero = changeText == "0.0%"
    val bgColor = when {
        isZero -> MaterialTheme.colorScheme.surface
        isPositive -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val textColor = when {
        isZero -> MaterialTheme.colorScheme.onSurface
        isPositive -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = changeText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
private fun PerAppBreakdownCard(
    appsList: List<CountingEngine.AppScrollMetrics>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Smartphone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Per-App Breakdown (Today)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (appsList.isEmpty()) {
                Text(
                    text = "No app telemetry recorded today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                appsList.forEachIndexed { index, app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.appName.ifEmpty { app.packageName },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale.US, "%.2f m", app.scrollDistanceMeters),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${app.swipesCount} swipes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    if (index < appsList.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyBucketsCard(
    hourlyBuckets: List<HourBucket>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "24 Hourly Buckets (0..23)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            hourlyBuckets.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    pair.forEach { bucket ->
                        val hourText = String.format(Locale.US, "%02d:00", bucket.hour)
                        val valText = String.format(Locale.US, "%.2fm | %d sw", bucket.distanceMeters, bucket.swipesCount)

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = hourText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (bucket.distanceMeters > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = valText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (bucket.distanceMeters > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestonesListCard(
    milestones: List<MilestoneItemState>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Milestone Reached Times (12)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            milestones.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (item.isReached) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (item.isReached) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Column {
                            Text(
                                text = item.definition.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Height: ${String.format(Locale.US, "%.0f m", item.definition.thresholdMeters)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        StatusChip(isReached = item.isReached)
                        Text(
                            text = if (item.isReached) formatReachTime(item.timestampMs) else "--",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (item.isReached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
                if (index < milestones.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun StatusChip(isReached: Boolean) {
    val bgColor = if (isReached) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
    val textColor = if (isReached) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = if (isReached) "REACHED" else "LOCKED",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

private fun formatPercentChange(current: Double, previous: Double): String {
    if (previous <= 0.0) {
        return if (current > 0.0) "+100.0%" else "0.0%"
    }
    val diff = ((current - previous) / previous) * 100.0
    return if (diff >= 0) {
        "+${String.format(Locale.US, "%.1f", diff)}%"
    } else {
        "${String.format(Locale.US, "%.1f", diff)}%"
    }
}

private fun formatReachTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return "--"
    val sdf = SimpleDateFormat("h:mm a", Locale.US)
    return sdf.format(Date(timestampMs))
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DebugMetricsCheckScreenPreview() {
    ScrollMeterTheme {
        DebugMetricsCheckScreen()
    }
}
