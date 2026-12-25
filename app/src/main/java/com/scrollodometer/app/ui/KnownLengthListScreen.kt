package com.scrollodometer.app.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.scrollodometer.app.engine.CountingEngine
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnownLengthListScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val displayMetrics = context.resources.displayMetrics
    val ydpi = if (displayMetrics.ydpi > 0f) displayMetrics.ydpi else 160.0f

    val itemCount = 50
    val itemHeightDp = 200
    val totalDp = itemCount * itemHeightDp // 10,000 dp
    val targetMeters = (totalDp / 160.0) * 0.0254 // 1.5875 m

    DisposableEffect(Unit) {
        CountingEngine.setVerificationMode(true)
        onDispose {
            CountingEngine.setVerificationMode(false)
        }
    }

    val metricsMap by CountingEngine.metricsFlow.collectAsState()
    val trackedMeters = metricsMap[CountingEngine.OWN_PACKAGE_NAME]?.scrollDistanceMeters ?: 0.0

    val errorPercent = if (targetMeters > 0) {
        kotlin.math.abs(trackedMeters - targetMeters) / targetMeters * 100.0
    } else {
        0.0
    }
    val isPass = (errorPercent <= 2.0)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Known-Length Verification List",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Verification Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                                text = "Live Verification Card",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            VerificationBadge(isPass = isPass, errorPercent = errorPercent)
                        }

                        VerificationMetricRow(
                            label = "Target List Height (50 x 200dp)",
                            value = String.format(Locale.US, "%.4f m", targetMeters)
                        )
                        VerificationMetricRow(
                            label = "Distance Tracked by Engine",
                            value = String.format(Locale.US, "%.4f m", trackedMeters)
                        )
                        VerificationMetricRow(
                            label = "Error Percentage",
                            value = String.format(Locale.US, "%.2f %%", errorPercent)
                        )
                        VerificationMetricRow(
                            label = "Pass Criterion",
                            value = "Error % <= 2.0%"
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = { CountingEngine.resetVerificationDistance() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text("Reset Verification Distance")
                        }
                    }
                }

                Text(
                    text = "Scroll the list below (50 items x 200dp = 10,000dp total content height):",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                // Classic View-based RecyclerView with LinearLayoutManager
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { ctx ->
                        RecyclerView(ctx).apply {
                            layoutManager = LinearLayoutManager(ctx)
                            adapter = KnownLengthAdapter(itemCount = itemCount, itemHeightDp = itemHeightDp, ydpi = ydpi)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun VerificationMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VerificationBadge(isPass: Boolean, errorPercent: Double) {
    val backgroundColor = if (isPass) Color(0xFF2E7D32) else Color(0xFFD84315)
    val text = if (isPass) {
        String.format(Locale.US, "PASS (%.1f%%)", errorPercent)
    } else {
        String.format(Locale.US, "FAIL (%.1f%%)", errorPercent)
    }

    Box(
        modifier = Modifier
            .background(backgroundColor, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private class KnownLengthAdapter(
    private val itemCount: Int,
    private val itemHeightDp: Int,
    private val ydpi: Float
) : RecyclerView.Adapter<KnownLengthAdapter.ViewHolder>() {

    class ViewHolder(val frameLayout: FrameLayout, val textView: TextView) : RecyclerView.ViewHolder(frameLayout)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val density = context.resources.displayMetrics.density
        val itemHeightPx = (itemHeightDp * density).toInt()

        val frameLayout = FrameLayout(context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                itemHeightPx
            )
        }

        val textView = TextView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER
            textSize = 16f
        }

        frameLayout.addView(textView)
        return ViewHolder(frameLayout, textView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.textView.text = "Item #${position + 1} of $itemCount ($itemHeightDp dp)"
        val bgColor = if (position % 2 == 0) 0xFFE8EAF6.toInt() else 0xFFFFFFFF.toInt()
        holder.frameLayout.setBackgroundColor(bgColor)
    }

    override fun getItemCount(): Int = itemCount
}
