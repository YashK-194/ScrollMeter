package com.scrollodometer.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.ui.theme.AppShapes
import com.scrollodometer.app.ui.theme.AppTheme
import com.scrollodometer.app.ui.theme.AppTypography
import com.scrollodometer.app.ui.theme.ScrollMeterTheme
import com.scrollodometer.app.util.MilestoneRoadCalculator
import com.scrollodometer.app.util.MilestoneRoadItem
import com.scrollodometer.app.util.MilestoneRoadState
import com.scrollodometer.app.util.UnitUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun RedesignedHomeScreen(
    totalMeters: Double,
    totalSwipes: Int,
    yesterdayMeters: Double?,
    yesterdaySwipes: Int?,
    hourlyMap: Map<Int, Double>,
    appMetricsList: List<CountingEngine.AppScrollMetrics>,
    reachedMilestonesMap: Map<String, Long>,
    unitSystem: UnitSystem,
    isTrackingOn: Boolean,
    isTrackingPaused: Boolean,
    onTogglePause: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val roadState = remember(totalMeters, totalSwipes, reachedMilestonesMap) {
        MilestoneRoadCalculator.calculateRoadState(totalMeters, totalSwipes, reachedMilestonesMap)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        HomeScreenHeader(
            isTrackingOn = isTrackingOn,
            isTrackingPaused = isTrackingPaused,
            onTogglePause = onTogglePause,
            onOpenAccessibility = onOpenAccessibility,
            onShareClick = onShareClick
        )

        // 2. HeroCard
        HeroDistanceCard(
            totalMeters = totalMeters,
            yesterdayMeters = yesterdayMeters,
            roadState = roadState,
            unitSystem = unitSystem
        )

        // 3. StatTiles2x2
        StatTiles2x2(
            totalMeters = totalMeters,
            totalSwipes = totalSwipes,
            yesterdaySwipes = yesterdaySwipes,
            hourlyMap = hourlyMap,
            appMetricsList = appMetricsList,
            unitSystem = unitSystem
        )

        // 4. HourlyChartCard
        HourlyChartCard(
            hourlyMap = hourlyMap,
            unitSystem = unitSystem
        )

        // 5. ByAppCard
        ByAppCard(
            appMetricsList = appMetricsList,
            totalMeters = totalMeters,
            unitSystem = unitSystem
        )

        // 6. MilestonesRoadSection
        MilestonesRoadSection(
            roadState = roadState,
            unitSystem = unitSystem
        )
    }
}

@Composable
private fun HomeScreenHeader(
    isTrackingOn: Boolean,
    isTrackingPaused: Boolean,
    onTogglePause: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onShareClick: () -> Unit
) {
    val dateText = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.US).format(Date())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = dateText,
                style = AppTheme.typography.smallLabel,
                color = AppTheme.colors.muted
            )
            Text(
                text = "Today",
                style = AppTheme.typography.screenTitle,
                color = AppTheme.colors.ink
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Status Pill
            val (statusText, statusColor) = when {
                !isTrackingOn -> "Disabled" to Color(0xFFE53935)
                isTrackingPaused -> "Paused" to Color(0xFFFB8C00)
                else -> "Active" to Color(0xFF4CAF50)
            }

            Surface(
                modifier = Modifier
                    .clip(AppShapes.pills)
                    .clickable {
                        if (!isTrackingOn) {
                            onOpenAccessibility()
                        } else {
                            onTogglePause()
                        }
                    },
                shape = AppShapes.pills,
                color = AppTheme.colors.card,
                border = BorderStroke(AppShapes.borderWidth, AppTheme.colors.line)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(statusColor, CircleShape)
                    )
                    Text(
                        text = statusText,
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Share Button
            IconButton(
                onClick = onShareClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(AppTheme.colors.card, CircleShape)
                    .border(AppShapes.borderWidth, AppTheme.colors.line, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share Today's Card",
                    tint = AppTheme.colors.ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroDistanceCard(
    totalMeters: Double,
    yesterdayMeters: Double?,
    roadState: MilestoneRoadState,
    unitSystem: UnitSystem
) {
    val animatedDistance by animateFloatAsState(
        targetValue = totalMeters.toFloat(),
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "DistanceCountUp"
    )

    val formattedDistance = UnitUtils.formatDistance(animatedDistance.toDouble(), unitSystem)

    // Calculate vs yesterday comparison
    val comparisonText: String
    val isPositive: Boolean?
    if (yesterdayMeters != null && yesterdayMeters > 0.0) {
        val diffPercent = ((totalMeters - yesterdayMeters) / yesterdayMeters) * 100.0
        if (diffPercent > 0.1) {
            comparisonText = "↑ ${String.format(Locale.US, "%.0f", diffPercent)}% more than yesterday"
            isPositive = true
        } else if (diffPercent < -0.1) {
            comparisonText = "↓ ${String.format(Locale.US, "%.0f", abs(diffPercent))}% less than yesterday"
            isPositive = false
        } else {
            comparisonText = "0% vs yesterday"
            isPositive = null
        }
    } else {
        comparisonText = "First day tracking"
        isPositive = null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.hero,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
        border = BorderStroke(AppShapes.borderWidth, AppTheme.colors.line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "TODAY'S DISTANCE",
                style = AppTheme.typography.smallLabel,
                color = AppTheme.colors.muted,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            )

            // Dynamic Font Size Hero Number
            val heroFontSize = if (formattedDistance.length > 7) 54.sp else 72.sp
            Text(
                text = formattedDistance,
                style = AppTypography().heroNumber.copy(fontSize = heroFontSize),
                color = AppTheme.colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Comparison Chip
            Surface(
                shape = AppShapes.pills,
                color = when (isPositive) {
                    true -> AppTheme.colors.accent.copy(alpha = 0.12f)
                    false -> AppTheme.colors.muted.copy(alpha = 0.12f)
                    null -> AppTheme.colors.line.copy(alpha = 0.3f)
                },
                border = BorderStroke(1.dp, AppTheme.colors.line.copy(alpha = 0.5f))
            ) {
                Text(
                    text = comparisonText,
                    style = AppTheme.typography.smallLabel,
                    color = when (isPositive) {
                        true -> AppTheme.colors.accent
                        false -> AppTheme.colors.muted
                        null -> AppTheme.colors.ink
                    },
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Next Landmark Line
            val nextLandmark = roadState.nextLandmark
            val landmarkText = if (nextLandmark != null) {
                "Next: ${nextLandmark.name}, ${UnitUtils.formatDistance(roadState.distanceToNextLandmarkMeters, unitSystem)} to go"
            } else {
                "All 12 landmarks unlocked! 🎉"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        tint = AppTheme.colors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = landmarkText,
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "${(roadState.progressToNextLandmarkRatio * 100).toInt()}%",
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted,
                    fontWeight = FontWeight.Bold
                )
            }

            // Accent Progress Bar
            val animatedProgress by animateFloatAsState(
                targetValue = roadState.progressToNextLandmarkRatio,
                animationSpec = tween(600),
                label = "ProgressRatio"
            )

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = AppTheme.colors.accent,
                trackColor = AppTheme.colors.line
            )
        }
    }
}

@Composable
private fun StatTiles2x2(
    totalMeters: Double,
    totalSwipes: Int,
    yesterdaySwipes: Int?,
    hourlyMap: Map<Int, Double>,
    appMetricsList: List<CountingEngine.AppScrollMetrics>,
    unitSystem: UnitSystem
) {
    // 1. Total Swipes comparison
    val swipeComparisonText = if (yesterdaySwipes != null && yesterdaySwipes > 0) {
        val diffPercent = ((totalSwipes - yesterdaySwipes).toDouble() / yesterdaySwipes) * 100.0
        if (diffPercent > 0.1) {
            "↑ ${String.format(Locale.US, "%.0f", diffPercent)}% more than yesterday"
        } else if (diffPercent < -0.1) {
            "↓ ${String.format(Locale.US, "%.0f", abs(diffPercent))}% less than yesterday"
        } else {
            "0% vs yesterday"
        }
    } else {
        "logged today"
    }

    // 2. Average Swipe
    val avgSwipeText = if (totalSwipes > 0) {
        val metersPerSwipe = totalMeters / totalSwipes
        if (unitSystem == UnitSystem.METRIC) {
            val cm = metersPerSwipe * 100.0
            String.format(Locale.US, "%.0f cm", cm)
        } else {
            val inches = metersPerSwipe * 39.3701
            String.format(Locale.US, "%.1f in", inches)
        }
    } else {
        "0 cm"
    }

    // 3. Busiest Hour
    val peakHour = hourlyMap.maxByOrNull { it.value }?.key
    val peakMeters = if (peakHour != null) hourlyMap[peakHour] ?: 0.0 else 0.0
    val peakHourText = if (peakHour != null && peakMeters > 0.0) {
        formatHourLabel(peakHour)
    } else {
        "--"
    }
    val busiestHourSubtext = if (peakMeters > 0.0) {
        "${UnitUtils.formatDistance(peakMeters, unitSystem)} in that hour"
    } else {
        "52 m in that hour"
    }

    // 4. Top App
    val topApp = appMetricsList.maxByOrNull { it.scrollDistanceMeters }
    val topAppName = topApp?.appName ?: "Instagram"
    val topAppMeters = topApp?.scrollDistanceMeters ?: 0.0
    val topAppPercent = if (totalMeters > 0) (topAppMeters / totalMeters) * 100.0 else 65.0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tile 1: Total Swipes
            StatTile(
                modifier = Modifier.weight(1f),
                title = "TOTAL SWIPES",
                mainValue = NumberFormat.getInstance(Locale.US).format(totalSwipes),
                subtext = swipeComparisonText,
                icon = Icons.Outlined.TouchApp
            )

            // Tile 2: Avg Swipe
            StatTile(
                modifier = Modifier.weight(1f),
                title = "AVERAGE SWIPE",
                mainValue = avgSwipeText,
                subtext = "per swipe or scroll",
                icon = Icons.Outlined.Speed
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tile 3: Busiest Hour
            StatTile(
                modifier = Modifier.weight(1f),
                title = "BUSIEST HOUR",
                mainValue = peakHourText,
                subtext = busiestHourSubtext,
                icon = Icons.Outlined.Timer
            )

            // Tile 4: Top App
            StatTile(
                modifier = Modifier.weight(1f),
                title = "TOP APP",
                mainValue = topAppName,
                subtext = "${String.format(Locale.US, "%.0f", topAppPercent)}% of distance",
                icon = Icons.Outlined.BarChart
            )
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    mainValue: String,
    subtext: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = AppShapes.statTiles,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
        border = BorderStroke(AppShapes.borderWidth, AppTheme.colors.line)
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
                    text = title,
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppTheme.colors.accent.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = mainValue,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                color = AppTheme.colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtext,
                style = AppTheme.typography.meta.copy(fontSize = 12.sp),
                color = AppTheme.colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HourlyChartCard(
    hourlyMap: Map<Int, Double>,
    unitSystem: UnitSystem
) {
    val maxMeters = hourlyMap.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val peakHour = hourlyMap.maxByOrNull { it.value }?.key
    val peakLabel = if (peakHour != null && (hourlyMap[peakHour] ?: 0.0) > 0.0) {
        "Peak ${formatHourLabel(peakHour)}"
    } else {
        "Peak 9 PM"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.cards,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
        border = BorderStroke(AppShapes.borderWidth, AppTheme.colors.line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "24-Hour Activity",
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink
                )

                Surface(
                    shape = AppShapes.pills,
                    color = AppTheme.colors.accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AppTheme.colors.accent.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = peakLabel,
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 24 Bars Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                for (h in 0..23) {
                    val meters = hourlyMap[h] ?: 0.0
                    val targetRatio = (meters / maxMeters).toFloat()
                    val animRatio by animateFloatAsState(
                        targetValue = targetRatio,
                        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                        label = "BarHeight_$h"
                    )

                    val isPeak = h == peakHour && meters > 0.0
                    val barColor = if (isPeak) {
                        AppTheme.colors.accent
                    } else if (meters > 0.0) {
                        AppTheme.colors.accent.copy(alpha = 0.45f)
                    } else {
                        AppTheme.colors.line.copy(alpha = 0.5f)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(animRatio.coerceAtLeast(0.06f))
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(barColor)
                        )
                    }
                }
            }

            // Axis Labels Row (12 AM, 6 AM, 12 PM, 6 PM, 11 PM)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "12 AM", style = AppTheme.typography.smallLabel, color = AppTheme.colors.muted)
                Text(text = "6 AM", style = AppTheme.typography.smallLabel, color = AppTheme.colors.muted)
                Text(text = "12 PM", style = AppTheme.typography.smallLabel, color = AppTheme.colors.muted)
                Text(text = "6 PM", style = AppTheme.typography.smallLabel, color = AppTheme.colors.muted)
                Text(text = "11 PM", style = AppTheme.typography.smallLabel, color = AppTheme.colors.muted)
            }
        }
    }
}

@Composable
private fun ByAppCard(
    appMetricsList: List<CountingEngine.AppScrollMetrics>,
    totalMeters: Double,
    unitSystem: UnitSystem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.cards,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
        border = BorderStroke(AppShapes.borderWidth, AppTheme.colors.line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Usage By App",
                style = AppTheme.typography.sectionTitle,
                color = AppTheme.colors.ink
            )

            if (appMetricsList.isEmpty()) {
                Text(
                    text = "No app scroll activity recorded today yet.",
                    style = AppTheme.typography.meta,
                    color = AppTheme.colors.muted,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                val sortedApps = remember(appMetricsList) {
                    appMetricsList.sortedByDescending { it.scrollDistanceMeters }
                }

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    sortedApps.forEach { app ->
                        AppMetricRow(
                            app = app,
                            totalMeters = totalMeters,
                            unitSystem = unitSystem
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppMetricRow(
    app: CountingEngine.AppScrollMetrics,
    totalMeters: Double,
    unitSystem: UnitSystem
) {
    val iconBitmap = rememberAppIcon(app.packageName)
    val percentage = if (totalMeters > 0) (app.scrollDistanceMeters / totalMeters) * 100.0 else 0.0

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Real launcher icon or fallback
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhoneAndroid,
                    contentDescription = app.appName,
                    tint = AppTheme.colors.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.appName,
                    style = AppTheme.typography.body,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.ink
                )
                Text(
                    text = UnitUtils.formatDistance(app.scrollDistanceMeters, unitSystem),
                    style = AppTheme.typography.body,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.accent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${NumberFormat.getInstance(Locale.US).format(app.swipesCount)} swipes",
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted
                )
                Text(
                    text = "${String.format(Locale.US, "%.0f", percentage)}%",
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted,
                    fontWeight = FontWeight.SemiBold
                )
            }

            LinearProgressIndicator(
                progress = { (percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = AppTheme.colors.accent,
                trackColor = AppTheme.colors.line
            )
        }
    }
}

@Composable
private fun MilestonesRoadSection(
    roadState: MilestoneRoadState,
    unitSystem: UnitSystem
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Landmark Journey",
            style = AppTheme.typography.sectionTitle,
            color = AppTheme.colors.ink
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 44dp-wide rounded road down the left side
            RoadTrackColumn(
                roadState = roadState,
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
            )

            // Milestone Cards List on the right
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 3 Recent Passed
                roadState.recentPassed.forEach { milestone ->
                    PassedMilestoneCard(
                        milestone = milestone,
                        unitSystem = unitSystem
                    )
                }

                // Current Card ("You are here")
                CurrentMarkerCard(
                    roadState = roadState,
                    unitSystem = unitSystem
                )

                // 3 Upcoming
                roadState.upcoming.forEachIndexed { index, milestone ->
                    UpcomingMilestoneCard(
                        milestone = milestone,
                        unitSystem = unitSystem,
                        isNext = index == 0
                    )
                }
            }
        }
    }
}

@Composable
private fun RoadTrackColumn(
    roadState: MilestoneRoadState,
    modifier: Modifier = Modifier
) {
    val roadColor = AppTheme.colors.road
    val laneColor = AppTheme.colors.roadLane

    val infiniteTransition = rememberInfiniteTransition(label = "PulsingRing")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RingScale"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RingAlpha"
    )

    val passedCount = roadState.recentPassed.size
    val totalNodes = passedCount + 1 + roadState.upcoming.size
    val currentMarkerIndex = passedCount

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(roadColor)
            .drawBehind {
                val centerPx = size.width / 2f
                val totalH = size.height

                val cardHeightPx = 76.dp.toPx()
                val gapPx = 16.dp.toPx()
                val rowHeightPx = cardHeightPx + gapPx

                val markerCenterY = currentMarkerIndex * rowHeightPx + cardHeightPx / 2f

                // Solid center lane behind marker (top to markerCenterY)
                drawLine(
                    color = laneColor,
                    start = Offset(centerPx, 0f),
                    end = Offset(centerPx, markerCenterY),
                    strokeWidth = 3.dp.toPx()
                )

                // Dashed center lane ahead of marker (markerCenterY to bottom)
                val dashedPathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 10.dp.toPx()), 0f)
                drawLine(
                    color = laneColor.copy(alpha = 0.7f),
                    start = Offset(centerPx, markerCenterY),
                    end = Offset(centerPx, totalH),
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = dashedPathEffect
                )

                // Horizontal ticks joining road to milestone cards
                for (i in 0 until totalNodes) {
                    val nodeY = i * rowHeightPx + cardHeightPx / 2f
                    val isUpcoming = i > currentMarkerIndex
                    val tickColor = if (isUpcoming) laneColor.copy(alpha = 0.6f) else laneColor
                    val tickEffect = if (isUpcoming) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), 0f) else null

                    drawLine(
                        color = tickColor,
                        start = Offset(centerPx, nodeY),
                        end = Offset(size.width, nodeY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = tickEffect
                    )
                }
            }
    ) {
        val cardHeightDp = 76.dp
        val gapDp = 16.dp
        val rowHeightDp = cardHeightDp + gapDp

        for (i in 0 until totalNodes) {
            val centerYDp = rowHeightDp * i + cardHeightDp / 2

            when {
                i < currentMarkerIndex -> {
                    // Passed node: checked node ✓
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = centerYDp - 11.dp)
                            .size(22.dp)
                            .background(AppTheme.colors.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Passed",
                            tint = AppTheme.colors.onAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                i == currentMarkerIndex -> {
                    // 30x44dp phone icon marker sitting on road with softly pulsing ring
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = centerYDp - 22.dp)
                            .size(width = 30.dp, height = 44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Pulsing Ring
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .scale(ringScale)
                                .alpha(ringAlpha)
                                .background(AppTheme.colors.accent.copy(alpha = 0.6f), CircleShape)
                        )

                        // 30x44dp Phone Icon Marker Container
                        Surface(
                            modifier = Modifier.size(width = 30.dp, height = 44.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = AppTheme.colors.accent,
                            shadowElevation = 4.dp
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = "You are here",
                                    tint = AppTheme.colors.onAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
                else -> {
                    // Upcoming node: hollow node ◯
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = centerYDp - 10.dp)
                            .size(20.dp)
                            .background(roadColor, CircleShape)
                            .border(2.dp, laneColor.copy(alpha = 0.7f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun PassedMilestoneCard(
    milestone: MilestoneRoadItem,
    unitSystem: UnitSystem
) {
    val timestampText = milestone.reachedTimestampMs?.let {
        MilestoneRoadCalculator.formatTimestamp(it)
    } ?: "reached"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        shape = AppShapes.milestoneCards,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
        border = BorderStroke(AppShapes.borderWidth, AppTheme.colors.line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = milestone.name,
                    style = AppTheme.typography.body,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.ink
                )
                Text(
                    text = formatLandmarkHeight(milestone.thresholdMeters, unitSystem),
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted
                )
            }

            Surface(
                shape = AppShapes.pills,
                color = AppTheme.colors.accent.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = AppTheme.colors.accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = timestampText,
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentMarkerCard(
    roadState: MilestoneRoadState,
    unitSystem: UnitSystem
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        shape = AppShapes.milestoneCards,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.accent),
        border = BorderStroke(1.dp, AppTheme.colors.accent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(
                    shape = AppShapes.pills,
                    color = AppTheme.colors.onAccent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "You are here",
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.onAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "${UnitUtils.formatDistance(roadState.currentDistanceMeters, unitSystem)} · ${NumberFormat.getInstance(Locale.US).format(roadState.totalSwipes)} swipes",
                    style = AppTheme.typography.body,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.onAccent
                )
            }

            Icon(
                imageVector = Icons.Filled.PhoneAndroid,
                contentDescription = "You are here",
                tint = AppTheme.colors.onAccent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun UpcomingMilestoneCard(
    milestone: MilestoneRoadItem,
    unitSystem: UnitSystem,
    isNext: Boolean
) {
    val line = AppTheme.colors.line
    val containerAlpha = if (isNext) 0.5f else 0.35f
    val borderAlpha = if (isNext) 0.9f else 0.6f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(AppShapes.milestoneCards)
            .background(AppTheme.colors.card.copy(alpha = containerAlpha))
            .drawBehind {
                val strokePx = 1.dp.toPx()
                val dashPx = 8.dp.toPx()
                val gapPx = 6.dp.toPx()
                val radiusPx = 18.dp.toPx()
                val pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
                drawRoundRect(
                    color = line.copy(alpha = borderAlpha),
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = strokePx, pathEffect = pathEffect)
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = milestone.name,
                    style = AppTheme.typography.body,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.ink.copy(alpha = if (isNext) 0.95f else 0.75f)
                )
                Text(
                    text = formatLandmarkHeight(milestone.thresholdMeters, unitSystem),
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted
                )
            }

            Surface(
                shape = AppShapes.pills,
                color = if (isNext) AppTheme.colors.accent.copy(alpha = 0.12f) else AppTheme.colors.line.copy(alpha = 0.35f)
            ) {
                Text(
                    text = formatDistanceToGo(milestone.remainingDistanceMeters, unitSystem),
                    style = AppTheme.typography.smallLabel,
                    color = if (isNext) AppTheme.colors.accent else AppTheme.colors.muted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun formatLandmarkHeight(meters: Double, unitSystem: UnitSystem): String {
    return when (unitSystem) {
        UnitSystem.METRIC -> {
            when {
                meters >= 1000.0 -> {
                    val km = meters / 1000.0
                    if (km % 1.0 == 0.0) {
                        String.format(Locale.US, "%.0f km", km)
                    } else {
                        String.format(Locale.US, "%.1f km", km)
                    }
                }
                else -> String.format(Locale.US, "%.0f m", meters)
            }
        }
        UnitSystem.IMPERIAL -> UnitUtils.formatDistance(meters, unitSystem)
    }
}

private fun formatDistanceToGo(meters: Double, unitSystem: UnitSystem): String {
    val dist = UnitUtils.formatDistance(meters, unitSystem)
    val cleaned = dist
        .replace(".0 m", " m")
        .replace(".00 km", " km")
        .replace(Regex("(\\.\\d)0 km"), "$1 km")
        .replace(Regex("(\\.\\d)0 mi"), "$1 mi")
    return "$cleaned to go"
}

private fun formatHourLabel(hour: Int): String {
    return when {
        hour == 0 -> "12 AM"
        hour < 12 -> "$hour AM"
        hour == 12 -> "12 PM"
        else -> "${hour - 12} PM"
    }
}

@Composable
private fun rememberAppIcon(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    val imageBitmapState = remember(packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(packageName) {
        withContext(Dispatchers.IO) {
            try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                val bitmap = if (drawable is BitmapDrawable) {
                    drawable.bitmap
                } else {
                    val bmp = Bitmap.createBitmap(
                        drawable.intrinsicWidth.coerceAtLeast(1),
                        drawable.intrinsicHeight.coerceAtLeast(1),
                        Bitmap.Config.ARGB_8888
                    )
                    val canvas = Canvas(bmp)
                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                    drawable.draw(canvas)
                    bmp
                }
                imageBitmapState.value = bitmap.asImageBitmap()
            } catch (_: Exception) {
                imageBitmapState.value = null
            }
        }
    }
    return imageBitmapState.value
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RedesignedHomeScreenPreview() {
    ScrollMeterTheme {
        RedesignedHomeScreen(
            totalMeters = 416.0,
            totalSwipes = 2140,
            yesterdayMeters = 350.0,
            yesterdaySwipes = 1910,
            hourlyMap = mapOf(
                9 to 45.0,
                12 to 20.0,
                15 to 30.0,
                21 to 52.0
            ),
            appMetricsList = listOf(
                CountingEngine.AppScrollMetrics(
                    packageName = "com.instagram.android",
                    appName = "Instagram",
                    scrollDistanceMeters = 270.0,
                    swipesCount = 1390
                ),
                CountingEngine.AppScrollMetrics(
                    packageName = "com.android.chrome",
                    appName = "Chrome",
                    scrollDistanceMeters = 146.0,
                    swipesCount = 750
                )
            ),
            reachedMilestonesMap = mapOf(
                "city_bus" to 1700000000000L,
                "blue_whale" to 1700003600000L,
                "taj_mahal" to 1700007200000L,
                "statue_of_liberty" to 1700010800000L,
                "great_pyramid" to 1700014400000L,
                "eiffel_tower" to 1700018000000L
            ),
            unitSystem = UnitSystem.METRIC,
            isTrackingOn = true,
            isTrackingPaused = false,
            onTogglePause = {},
            onOpenAccessibility = {},
            onShareClick = {}
        )
    }
}
