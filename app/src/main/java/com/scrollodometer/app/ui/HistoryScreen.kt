package com.scrollodometer.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.data.db.DailyTotalAggregate
import com.scrollodometer.app.ui.theme.AppTheme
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
            .background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        Text(
            text = "History",
            style = AppTheme.typography.screenTitle,
            color = AppTheme.colors.ink,
            fontWeight = FontWeight.Bold
        )

        if (historyList.isEmpty()) {
            EmptyHistoryView()
        } else {
            val past7Days = remember(historyList) { getPast7DaysAggregates(historyList) }
            val sorted30Days = remember(historyList) { historyList.sortedBy { it.dateString } }

            val total30DaysMeters = historyList.sumOf { it.totalDistanceMeters }
            val total30DaysSwipes = historyList.sumOf {
                if (it.totalSwipesCount > 0) it.totalSwipesCount else it.totalReelsSwiped
            }
            val avgDailyMeters = if (historyList.isNotEmpty()) total30DaysMeters / historyList.size else 0.0

            // 1. Summary Tiles (3 stat tiles)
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
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = AppTheme.colors.accent
                        )
                        Text(
                            text = "30-Day Scroll Summary",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatTile(
                            label = "30-Day Total",
                            value = UnitUtils.formatDistance(total30DaysMeters, unitSystem),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "Daily Avg",
                            value = UnitUtils.formatDistance(avgDailyMeters, unitSystem),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatTile(
                            label = "Total Swipes",
                            value = "$total30DaysSwipes",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. 7-Day Bar Chart Card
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
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = null,
                            tint = AppTheme.colors.accent
                        )
                        Text(
                            text = "7-Day Scroll Distance",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    BarChart7Days(days7Data = past7Days, unitSystem = unitSystem)
                }
            }

            // 3. 30-Day Trend Chart Card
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
                            imageVector = Icons.AutoMirrored.Outlined.ShowChart,
                            contentDescription = null,
                            tint = AppTheme.colors.accent
                        )
                        Text(
                            text = "30-Day Scroll Trend",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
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
private fun SummaryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(AppTheme.shapes.statTiles)
            .background(AppTheme.colors.background)
            .border(BorderStroke(1.dp, AppTheme.colors.line), AppTheme.shapes.statTiles)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = AppTheme.typography.sectionTitle.copy(fontSize = 16.sp),
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.accent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = AppTheme.typography.smallLabel,
                color = AppTheme.colors.muted,
                textAlign = TextAlign.Center
            )
        }
    }
}

data class Day7BarItem(
    val dateString: String,
    val dayLabel: String,
    val distanceMeters: Double,
    val reelsSwiped: Int = 0,
    val swipesCount: Int = 0,
    val isToday: Boolean = false,
    val topApp: String = "Instagram"
)

private fun getPast7DaysAggregates(historyList: List<DailyTotalAggregate>): List<Day7BarItem> {
    val map = historyList.associateBy { it.dateString }
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

    val result = mutableListOf<Day7BarItem>()
    val cal = Calendar.getInstance()
    val todayDateStr = sdf.format(cal.time)

    for (i in 6 downTo 0) {
        val tempCal = cal.clone() as Calendar
        tempCal.add(Calendar.DAY_OF_YEAR, -i)
        val dateStr = sdf.format(tempCal.time)
        val dayLabel = if (dateStr == todayDateStr) "Today" else dayFormat.format(tempCal.time)
        val agg = map[dateStr]
        val dist = agg?.totalDistanceMeters ?: 0.0
        val reels = agg?.totalReelsSwiped ?: 0
        val swipes = if ((agg?.totalSwipesCount ?: 0) > 0) agg!!.totalSwipesCount else reels
        val topApp = if (reels > 0) "Instagram" else "Chrome / Web"

        result.add(
            Day7BarItem(
                dateString = dateStr,
                dayLabel = dayLabel,
                distanceMeters = dist,
                reelsSwiped = reels,
                swipesCount = swipes,
                isToday = (dateStr == todayDateStr),
                topApp = topApp
            )
        )
    }
    return result
}

@Composable
fun BarChart7Days(
    days7Data: List<Day7BarItem>,
    unitSystem: UnitSystem
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxDistance = remember(days7Data) {
        days7Data.maxOfOrNull { it.distanceMeters }?.coerceAtLeast(1.0) ?: 1.0
    }

    val accentColor = AppTheme.colors.accent
    val lineColor = AppTheme.colors.line
    val inkColor = AppTheme.colors.ink

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(days7Data) {
                    detectTapGestures { offset ->
                        val itemWidth = size.width / days7Data.size.coerceAtLeast(1)
                        val idx = (offset.x / itemWidth).toInt().coerceIn(0, days7Data.size - 1)
                        selectedIndex = if (selectedIndex == idx) null else idx
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val itemCount = days7Data.size
                if (itemCount == 0) return@Canvas

                val totalSpacing = 12.dp.toPx() * (itemCount + 1)
                val barWidth = (canvasWidth - totalSpacing) / itemCount
                val cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                days7Data.forEachIndexed { index, item ->
                    val left = 12.dp.toPx() + index * (barWidth + 12.dp.toPx())
                    val barHeightFraction = (item.distanceMeters / maxDistance).toFloat().coerceIn(0.06f, 1.0f)
                    val barHeight = (canvasHeight - 20.dp.toPx()) * barHeightFraction
                    val top = canvasHeight - barHeight

                    val isMax = item.distanceMeters == maxDistance && item.distanceMeters > 0
                    val isSelected = selectedIndex == index

                    val barColor = when {
                        isSelected -> accentColor
                        isMax -> accentColor
                        item.isToday -> accentColor.copy(alpha = 0.85f)
                        else -> accentColor.copy(alpha = 0.45f)
                    }

                    // Draw bar background highlight if selected
                    if (isSelected) {
                        drawRoundRect(
                            color = lineColor.copy(alpha = 0.5f),
                            topLeft = Offset(left - 4.dp.toPx(), 0f),
                            size = Size(barWidth + 8.dp.toPx(), canvasHeight),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }

                    // Draw actual bar
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = cornerRadius
                    )

                    // Outline if peak
                    if (isMax) {
                        drawRoundRect(
                            color = inkColor,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = cornerRadius,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Day labels row below canvas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            days7Data.forEachIndexed { index, item ->
                val isSelected = selectedIndex == index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedIndex = if (selectedIndex == index) null else index }
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.dayLabel,
                        style = AppTheme.typography.smallLabel,
                        fontWeight = if (isSelected || item.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected || item.isToday) AppTheme.colors.accent else AppTheme.colors.ink
                    )
                    Text(
                        text = UnitUtils.formatDistance(item.distanceMeters, unitSystem),
                        style = AppTheme.typography.smallLabel.copy(fontSize = 9.sp),
                        color = AppTheme.colors.muted
                    )
                }
            }
        }

        // Selected Detail Card
        selectedIndex?.let { idx ->
            val selectedItem = days7Data.getOrNull(idx)
            if (selectedItem != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppTheme.shapes.statTiles)
                        .background(AppTheme.colors.background)
                        .border(BorderStroke(1.dp, AppTheme.colors.line), AppTheme.shapes.statTiles)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${selectedItem.dayLabel} (${selectedItem.dateString})",
                                style = AppTheme.typography.body,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.ink
                            )
                            Text(
                                text = "Top App: ${selectedItem.topApp}",
                                style = AppTheme.typography.meta,
                                color = AppTheme.colors.muted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = UnitUtils.formatDistance(selectedItem.distanceMeters, unitSystem),
                                style = AppTheme.typography.sectionTitle,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.accent
                            )
                            Text(
                                text = "${selectedItem.swipesCount} swipes",
                                style = AppTheme.typography.meta,
                                color = AppTheme.colors.muted
                            )
                        }
                    }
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
    val accentColor = AppTheme.colors.accent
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

            // Draw area gradient path underneath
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
                        accentColor.copy(alpha = 0.35f),
                        accentColor.copy(alpha = 0.02f)
                    )
                )
            )

            // Draw smooth cubic bezier curve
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
                color = accentColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw data point dots
            points.forEach { pt ->
                drawCircle(
                    color = accentColor,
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
                style = AppTheme.typography.smallLabel,
                color = AppTheme.colors.muted
            )
            Text(
                text = "Peak: ${UnitUtils.formatDistance(maxDistance, unitSystem)}",
                style = AppTheme.typography.smallLabel,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.accent
            )
            Text(
                text = lastDate,
                style = AppTheme.typography.smallLabel,
                color = AppTheme.colors.muted
            )
        }
    }
}

@Composable
fun EmptyHistoryView(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(AppTheme.colors.accent.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = AppTheme.colors.accent
                )
            }

            Text(
                text = "No Scroll History Yet",
                style = AppTheme.typography.sectionTitle,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.ink,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Scroll distance history and trends will appear here as you browse Instagram or web browsers over time.",
                style = AppTheme.typography.body,
                textAlign = TextAlign.Center,
                color = AppTheme.colors.muted
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    val mockData = listOf(
        DailyTotalAggregate("2025-05-18", 1450.0, 120, 850000L, 120),
        DailyTotalAggregate("2025-05-17", 980.0, 85, 620000L, 85),
        DailyTotalAggregate("2025-05-16", 2100.0, 180, 1200000L, 180),
        DailyTotalAggregate("2025-05-15", 450.0, 40, 290000L, 40),
        DailyTotalAggregate("2025-05-14", 1750.0, 140, 990000L, 140),
        DailyTotalAggregate("2025-05-13", 1100.0, 95, 710000L, 95),
        DailyTotalAggregate("2025-05-12", 800.0, 65, 500000L, 65)
    )

    ScrollMeterTheme {
        HistoryScreen(
            historyFlow = flowOf(mockData),
            unitSystem = UnitSystem.METRIC
        )
    }
}
