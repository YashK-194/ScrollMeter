package com.scrollodometer.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollodometer.app.ui.theme.AppTheme
import com.scrollodometer.app.ui.theme.AppThemeMode
import com.scrollodometer.app.ui.theme.ScrollMeterTheme

@Composable
fun NotchPermissionScreen(
    onGrantPermission: () -> Unit,
    onNoThanks: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Icon Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.card),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Layers,
                    contentDescription = null,
                    tint = AppTheme.colors.accent,
                    modifier = Modifier.size(44.dp)
                )
            }

            // Title
            Text(
                text = "Floating Odometer Notch",
                style = AppTheme.typography.screenTitle,
                color = AppTheme.colors.ink,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // Feature Explanation Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppTheme.shapes.cards,
                colors = CardDefaults.cardColors(
                    containerColor = AppTheme.colors.card,
                    contentColor = AppTheme.colors.ink
                ),
                border = BorderStroke(AppTheme.shapes.borderWidth, AppTheme.colors.line)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "What the Floating Notch Shows",
                        style = AppTheme.typography.sectionTitle,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "The Floating Notch places a subtle, compact live scroll meter at the edge of your screen. It displays your real-time total scroll distance as you browse Instagram, Chrome, and other apps, expanding with a tap to show detailed swipe statistics.",
                        style = AppTheme.typography.body,
                        color = AppTheme.colors.muted,
                        lineHeight = 22.sp
                    )
                }
            }

            // Privacy Assurance Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppTheme.shapes.cards,
                colors = CardDefaults.cardColors(
                    containerColor = AppTheme.colors.card,
                    contentColor = AppTheme.colors.ink
                ),
                border = BorderStroke(AppTheme.shapes.borderWidth, AppTheme.colors.accent)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = AppTheme.colors.accent
                        )
                        Text(
                            text = "100% On-Device Privacy",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Scroll Meter reads NOTHING on your screen. It strictly accesses ZERO text, images, form inputs, or private message content. Only physical touch scroll metrics are processed locally on your device.",
                        style = AppTheme.typography.body,
                        color = AppTheme.colors.ink,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onGrantPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.accent,
                    contentColor = AppTheme.colors.onAccent
                ),
                shape = CircleShape
            ) {
                Text(
                    text = "Grant Overlay Permission",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onNoThanks,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                border = BorderStroke(1.dp, AppTheme.colors.line),
                shape = CircleShape
            ) {
                Text(
                    text = "No Thanks",
                    color = AppTheme.colors.ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotchPermissionScreenPreview() {
    ScrollMeterTheme(appThemeMode = AppThemeMode.CREAM_BROWN) {
        NotchPermissionScreen(
            onGrantPermission = {},
            onNoThanks = {}
        )
    }
}
