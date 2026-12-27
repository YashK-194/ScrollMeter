package com.scrollodometer.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scrollodometer.app.registry.SupportedAppRegistry
import java.util.Locale

@Composable
fun DebugPanelCard(
    totalEvents: Long,
    lastAppPackage: String,
    lastScrollDeltaPx: Int,
    todayTotalScrollPx: Long,
    onResetClick: () -> Unit,
    onOpenDebugMetricsCheck: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val displayMetrics = context.resources.displayMetrics
    val ydpi = if (displayMetrics.ydpi > 0f) displayMetrics.ydpi else displayMetrics.densityDpi.toFloat()
    val approxMeters = (todayTotalScrollPx / ydpi) * 0.0254f

    val supportedAppsMap = remember(context) {
        SupportedAppRegistry.getMeasurabilityStatusMap(context)
    }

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
                text = "Temporary Debug Panel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            DebugItem(label = "Total Events Received", value = "$totalEvents")
            DebugItem(label = "Last App Package", value = lastAppPackage.ifEmpty { "None" })
            if (lastAppPackage.isNotEmpty()) {
                val lastAppStatus = SupportedAppRegistry.getMeasurabilityStatus(lastAppPackage, context)
                DebugItem(label = "Last App Status", value = lastAppStatus)
            }
            DebugItem(label = "Last Scroll Delta", value = "$lastScrollDeltaPx px")
            DebugItem(
                label = "Today's Scroll Total",
                value = "$todayTotalScrollPx px (~${String.format(Locale.US, "%.2f", approxMeters)} m)"
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Supported Apps Measurability Status",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))

            supportedAppsMap.forEach { (pkg, statusText) ->
                DebugItem(label = pkg, value = statusText)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onOpenDebugMetricsCheck,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Debug Metrics Check")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onResetClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Debug Counters")
            }
        }
    }
}

@Composable
private fun DebugItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
