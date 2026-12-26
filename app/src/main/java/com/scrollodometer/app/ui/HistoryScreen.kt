package com.scrollodometer.app.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.data.db.DailyTotalAggregate
import com.scrollodometer.app.ui.theme.ScrollMeterTheme
import com.scrollodometer.app.util.UnitUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    historyFlow: Flow<List<DailyTotalAggregate>>,
    unitSystem: UnitSystem = UnitSystem.METRIC,
    modifier: Modifier = Modifier
) {
    val historyList by historyFlow.collectAsState(initial = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (historyList.isEmpty()) {
            EmptyHistoryView()
        } else {
            val past7Days = remember(historyList) { getPast7DaysAggregates(historyList) }
            val sorted30Days = remember(historyList) { historyList.sortedBy { it.dateString } }

            val total30DaysMeters = historyList.sumOf { it.totalDistanceMeters }
            val total30DaysReels = historyList.sumOf { it.totalReelsSwiped }
            val avgDailyMeters = if (historyList.isNotEmpty()) total30DaysMeters / historyList.size else 0.0

            // Overall Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Scroll History Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatTile(
                            label = "30-Day Total",
                            value = UnitUtils.formatDistance(total30DaysMeters, unitSystem)
                        )
                        StatTile(
                            label = "Daily Avg",
                            value = UnitUtils.formatDistance(avgDailyMeters, unitSystem)
                        )
                        StatTile(
                            label = "Reels Swiped",
                            value = "$total30DaysReels"
                        )
                    }
                }
            }

            // 7-Day Bar Chart Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "7-Day Scroll Distance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    BarChart7Days(days7Data = past7Days, unitSystem = unitSystem)
                }
            }

            // 30-Day Trend Chart Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            imageVector = Icons.AutoMirrored.Outlined.ShowChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "30-Day Scroll Trend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TrendChart30Days(days30Data = sorted30Days, unitSystem = unitSystem)
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

data class Day7BarItem(
    val dateString: String,
    val dayLabel: String,
    val distanceMeters: Double
)

private fun getPast7DaysAggregates(historyList: List<DailyTotalAggregate>): List<Day7BarItem> {
    val map = historyList.associateBy { it.dateString }
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

    val result = mutableListOf<Day7BarItem>()
    val cal = Calendar.getInstance()

    for (i in 6 downTo 0) {
        val tempCal = cal.clone() as Calendar
        tempCal.add(Calendar.DAY_OF_YEAR, -i)
        val dateStr = sdf.format(tempCal.time)
        val dayLabel = dayFormat.format(tempCal.time)
        val dist = map[dateStr]?.totalDistanceMeters ?: 0.0
        result.add(Day7BarItem(dateString = dateStr, dayLabel = dayLabel, distanceMeters = dist))
    }
    return result
}

@Composable
fun BarChart7Days(
    days7Data: List<Day7BarItem>,
    unitSystem: UnitSystem
) {
    val maxDistance = remember(days7Data) {
        days7Data.maxOfOrNull { it.distanceMeters }?.coerceAtLeast(1.0) ?: 1.0
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(vertical = 8.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val itemCount = days7Data.size
            if (itemCount == 0) return@Canvas

            val totalSpacing = 16.dp.toPx() * (itemCount + 1)
            val barWidth = (canvasWidth - totalSpacing) / itemCount
            val cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

            days7Data.forEachIndexed { index, item ->
                val left = 16.dp.toPx() + index * (barWidth + 16.dp.toPx())
                val barHeightFraction = (item.distanceMeters / maxDistance).toFloat().coerceIn(0.05f, 1.0f)
                val barHeight = canvasHeight * barHeightFraction
                val top = canvasHeight - barHeight

                val isMax = item.distanceMeters == maxDistance && item.distanceMeters > 0

                drawRoundRect(
                    color = if (isMax) primaryColor else primaryColor.copy(alpha = 0.65f),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = cornerRadius
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            days7Data.forEach { item ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = item.dayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = UnitUtils.formatDistance(item.distanceMeters, unitSystem),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun TrendChart30Days(
    days30Data: List<DailyTotalAggregate>,
    unitSystem: UnitSystem
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val maxDistance = remember(days30Data) {
        days30Data.maxOfOrNull { it.totalDistanceMeters }?.coerceAtLeast(1.0) ?: 1.0
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(vertical = 8.dp)
        ) {
            val width = size.width
            val height = size.height

            if (days30Data.isEmpty()) return@Canvas

            val padding = 16.dp.toPx()
            val availableWidth = width - 2 * padding
            val availableHeight = height - 2 * padding

            val points = days30Data.mapIndexed { index, item ->
                val x = padding + if (days30Data.size > 1) {
                    (index.toFloat() / (days30Data.size - 1)) * availableWidth
                } else {
                    availableWidth / 2f
                }
                val y = height - padding - (item.totalDistanceMeters / maxDistance).toFloat() * availableHeight
                Offset(x, y)
            }

            // Draw area gradient path
            val fillPath = Path().apply {
                moveTo(points.first().x, height - padding)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, height - padding)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.4f),
                        primaryColor.copy(alpha = 0.02f)
                    )
                )
            )

            // Draw line path
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                    val p1 = points[i]
                    val p2 = points[i + 1]
                    val control1 = Offset((p1.x + p2.x) / 2, p1.y)
                    val control2 = Offset((p1.x + p2.x) / 2, p2.y)
                    cubicTo(control1.x, control1.y, control2.x, control2.y, p2.x, p2.y)
                }
            }

            drawPath(
                path = strokePath,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw data point dots
            points.forEach { pt ->
                drawCircle(
                    color = primaryColor,
                    radius = 3.dp.toPx(),
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val firstDate = days30Data.firstOrNull()?.dateString ?: ""
            val lastDate = days30Data.lastOrNull()?.dateString ?: ""
            Text(
                text = firstDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Peak: ${UnitUtils.formatDistance(maxDistance, unitSystem)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = lastDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyHistoryView(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "No Scroll History Yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Scroll distance history and trends will appear here as you browse Instagram or web browsers over time.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    val mockData = listOf(
        DailyTotalAggregate("2025-05-18", 1450.0, 120, 850000L),
        DailyTotalAggregate("2025-05-17", 980.0, 85, 620000L),
        DailyTotalAggregate("2025-05-16", 2100.0, 180, 1200000L),
        DailyTotalAggregate("2025-05-15", 450.0, 40, 290000L),
        DailyTotalAggregate("2025-05-14", 1750.0, 140, 990000L),
        DailyTotalAggregate("2025-05-13", 1100.0, 95, 710000L),
        DailyTotalAggregate("2025-05-12", 800.0, 65, 500000L)
    )

    ScrollMeterTheme {
        HistoryScreen(
            historyFlow = flowOf(mockData),
            unitSystem = UnitSystem.METRIC
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyHistoryViewPreview() {
    ScrollMeterTheme {
        EmptyHistoryView(modifier = Modifier.padding(16.dp))
    }
}
