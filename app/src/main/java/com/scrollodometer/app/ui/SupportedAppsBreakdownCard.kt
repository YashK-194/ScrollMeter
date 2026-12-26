package com.scrollodometer.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.engine.CountingEngine.AppScrollMetrics
import com.scrollodometer.app.registry.SupportedAppRegistry
import com.scrollodometer.app.util.UnitUtils

@Composable
fun SupportedAppsBreakdownCard(
    metricsMap: Map<String, AppScrollMetrics>,
    unitSystem: UnitSystem = UnitSystem.METRIC,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val supportedApps = remember(context) {
        SupportedAppRegistry.getSupportedApps(context)
    }

    val allPackages = (supportedApps + metricsMap.keys).distinct()

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
            Text(
                text = "Supported Apps Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            allPackages.forEachIndexed { index, pkgName ->
                val metrics = metricsMap[pkgName]
                val appName = metrics?.appName ?: getAppNameForPackage(pkgName)
                val distanceMeters = metrics?.scrollDistanceMeters ?: 0.0
                val reelsSwiped = metrics?.reelsSwiped ?: 0
                val statusText = SupportedAppRegistry.getMeasurabilityStatus(pkgName, context)
                val isMeasurable = statusText.equals("measurable", ignoreCase = true)

                AppBreakdownItem(
                    appName = appName,
                    packageName = pkgName,
                    distanceMeters = distanceMeters,
                    reelsSwiped = reelsSwiped,
                    isInstagram = (pkgName == SupportedAppRegistry.INSTAGRAM_PACKAGE),
                    isMeasurable = isMeasurable,
                    unitSystem = unitSystem
                )

                if (index < allPackages.size - 1) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun AppBreakdownItem(
    appName: String,
    packageName: String,
    distanceMeters: Double,
    reelsSwiped: Int,
    isInstagram: Boolean,
    isMeasurable: Boolean,
    unitSystem: UnitSystem
) {
    val formattedDistance = UnitUtils.formatDistance(distanceMeters, unitSystem)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            MeasurabilityBadge(isMeasurable = isMeasurable)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Distance: $formattedDistance",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            if (isInstagram) {
                Text(
                    text = "Reels swiped: $reelsSwiped",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun MeasurabilityBadge(isMeasurable: Boolean) {
    val backgroundColor = if (isMeasurable) Color(0xFF2E7D32) else Color(0xFF757575)
    val labelText = if (isMeasurable) "Measurable" else "Not measurable yet"

    Box(
        modifier = Modifier
            .background(backgroundColor, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = labelText,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun getAppNameForPackage(packageName: String): String {
    return when (packageName) {
        SupportedAppRegistry.INSTAGRAM_PACKAGE -> "Instagram"
        "com.android.chrome" -> "Chrome"
        "org.mozilla.firefox" -> "Firefox"
        "com.sec.android.app.sbrowser" -> "Samsung Internet"
        "com.opera.browser" -> "Opera"
        "com.brave.browser" -> "Brave"
        "com.microsoft.emmx" -> "Edge"
        else -> packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}
