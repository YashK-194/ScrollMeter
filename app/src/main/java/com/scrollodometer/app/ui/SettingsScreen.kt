package com.scrollodometer.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.registry.SupportedAppRegistry
import com.scrollodometer.app.ui.theme.AppColors
import com.scrollodometer.app.ui.theme.AppTheme
import com.scrollodometer.app.ui.theme.AppThemeMode
import com.scrollodometer.app.ui.theme.BlackWhiteColors
import com.scrollodometer.app.ui.theme.CreamBrownColors
import com.scrollodometer.app.ui.theme.ScrollMeterTheme

@Composable
fun SettingsScreen(
    unitSystem: UnitSystem,
    onUnitSystemChange: (UnitSystem) -> Unit,
    isTrackingPaused: Boolean,
    onTrackingPausedChange: (Boolean) -> Unit,
    ignoredPackages: Set<String>,
    onAppIgnoredToggle: (packageName: String, isIgnored: Boolean) -> Unit,
    onDeleteAllData: () -> Unit,
    isServiceActive: Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onReviewDisclosure: () -> Unit,
    modifier: Modifier = Modifier,
    appThemeMode: AppThemeMode = AppThemeMode.CREAM_BROWN,
    onAppThemeChange: (AppThemeMode) -> Unit = {},
    onOpenDebugMenu: (() -> Unit)? = null,
    isNotchEnabled: Boolean = false,
    onNotchEnabledChange: (Boolean) -> Unit = {},
    isNotchRightSide: Boolean = false,
    onNotchRightSideChange: (Boolean) -> Unit = {},
    notchHeightPercent: Float = 0.3f,
    onNotchHeightPercentChange: (Float) -> Unit = {},
    isNotchPulseEnabled: Boolean = true,
    onNotchPulseEnabledChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    var showRestrictedSettingHelp by remember { mutableStateOf(false) }
    var showKeepAliveHelp by remember { mutableStateOf(false) }

    val supportedApps = remember(context) { SupportedAppRegistry.getSupportedApps(context) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "Delete All Data?",
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all your daily scroll records, Reels statistics, and reset app preferences. This action cannot be undone.",
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.muted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = AppTheme.colors.ink)
                }
            }
        )
    }

    if (showRestrictedSettingHelp) {
        AlertDialog(
            onDismissRequest = { showRestrictedSettingHelp = false },
            title = {
                Text(
                    text = "Restricted Setting Guidance",
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "If Android displays 'Restricted setting' when enabling the service:\n\n1. Open system Settings > Apps > Scroll Meter.\n2. Tap the 3 dots menu in the top right corner.\n3. Select 'Allow restricted settings'.\n4. Re-open Accessibility settings and enable Scroll Meter.",
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.ink
                )
            },
            confirmButton = {
                Button(
                    onClick = { showRestrictedSettingHelp = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.colors.accent,
                        contentColor = AppTheme.colors.onAccent
                    )
                ) {
                    Text("Got It")
                }
            }
        )
    }

    if (showKeepAliveHelp) {
        AlertDialog(
            onDismissRequest = { showKeepAliveHelp = false },
            title = {
                Text(
                    text = "Background Keep-Alive Guidance",
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "To ensure continuous background tracking without Android OS killing the accessibility service:",
                        style = AppTheme.typography.body,
                        color = AppTheme.colors.ink
                    )
                    Text(
                        text = "• Disable Battery Optimization for Scroll Meter in System App Info.\n• Lock Scroll Meter in your Recent Apps switcher.\n• Enable Auto-Start permission if on Xiaomi/Samsung/Oppo/Vivo.",
                        style = AppTheme.typography.meta,
                        color = AppTheme.colors.muted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showKeepAliveHelp = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.colors.accent,
                        contentColor = AppTheme.colors.onAccent
                    )
                ) {
                    Text("Understood")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Settings",
            style = AppTheme.typography.screenTitle,
            color = AppTheme.colors.ink,
            fontWeight = FontWeight.Bold
        )

        // 1. Accessibility Service Health Check Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = AppTheme.shapes.cards,
            colors = CardDefaults.cardColors(
                containerColor = if (isServiceActive) AppTheme.colors.card else AppTheme.colors.card,
                contentColor = AppTheme.colors.ink
            ),
            border = BorderStroke(
                AppTheme.shapes.borderWidth,
                if (isServiceActive) AppTheme.colors.line else Color(0xFFD32F2F)
            ),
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
                        imageVector = if (isServiceActive) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (isServiceActive) AppTheme.colors.accent else Color(0xFFD32F2F)
                    )
                    Text(
                        text = if (isServiceActive) "Accessibility Service Active" else "Accessibility Service Stopped",
                        style = AppTheme.typography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.ink
                    )
                }

                Text(
                    text = if (isServiceActive) {
                        "Scroll Meter is currently active and measuring scroll events in real time."
                    } else {
                        "Accessibility service is stopped. Enable it in System Settings to measure scroll distance."
                    },
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.muted
                )

                if (!isServiceActive) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onOpenAccessibilitySettings,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.accent,
                            contentColor = AppTheme.colors.onAccent
                        )
                    ) {
                        Text("Enable in System Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Theme Selection Section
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
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = AppTheme.colors.accent
                    )
                    Text(
                        text = "App Theme Mode",
                        style = AppTheme.typography.sectionTitle,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThemePreviewTile(
                        title = "Cream & Brown",
                        colors = CreamBrownColors,
                        isSelected = appThemeMode == AppThemeMode.CREAM_BROWN,
                        onClick = { onAppThemeChange(AppThemeMode.CREAM_BROWN) },
                        modifier = Modifier.weight(1f)
                    )

                    ThemePreviewTile(
                        title = "Black & White",
                        colors = BlackWhiteColors,
                        isSelected = appThemeMode == AppThemeMode.BLACK_WHITE,
                        onClick = { onAppThemeChange(AppThemeMode.BLACK_WHITE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Floating Notch Card
        FloatingNotchSettingsCard(
            isNotchEnabled = isNotchEnabled,
            onNotchEnabledToggle = { enabled ->
                if (enabled) {
                    if (android.provider.Settings.canDrawOverlays(context)) {
                        onNotchEnabledChange(true)
                        try {
                            context.startService(android.content.Intent(context, com.scrollodometer.app.service.FloatingNotchService::class.java))
                        } catch (_: Exception) {}
                    } else {
                        context.startActivity(android.content.Intent(context, com.scrollodometer.app.ui.NotchPermissionActivity::class.java))
                    }
                } else {
                    onNotchEnabledChange(false)
                    try {
                        context.stopService(android.content.Intent(context, com.scrollodometer.app.service.FloatingNotchService::class.java))
                    } catch (_: Exception) {}
                }
            },
            isNotchRightSide = isNotchRightSide,
            onNotchRightSideChange = onNotchRightSideChange,
            notchHeightPercent = notchHeightPercent,
            onNotchHeightPercentChange = onNotchHeightPercentChange,
            isNotchPulseEnabled = isNotchPulseEnabled,
            onNotchPulseEnabledChange = onNotchPulseEnabledChange
        )

        // 4. Units Section (Metric / Imperial)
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
                        imageVector = Icons.Outlined.Straighten,
                        contentDescription = null,
                        tint = AppTheme.colors.accent
                    )
                    Text(
                        text = "Measurement Units",
                        style = AppTheme.typography.sectionTitle,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                }

                SegmentedControl(
                    items = listOf(UnitSystem.METRIC, UnitSystem.IMPERIAL),
                    selectedItem = unitSystem,
                    onItemSelected = onUnitSystemChange,
                    labelMapper = { system ->
                        if (system == UnitSystem.METRIC) "Metric (m / km)" else "Imperial (ft / mi)"
                    }
                )
            }
        }

        // 5. Pause Tracking Card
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PauseCircle,
                        contentDescription = null,
                        tint = AppTheme.colors.accent
                    )
                    Column {
                        Text(
                            text = "Pause Tracking",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Temporarily suspend all scroll distance calculations",
                            style = AppTheme.typography.meta,
                            color = AppTheme.colors.muted
                        )
                    }
                }

                Switch(
                    checked = isTrackingPaused,
                    onCheckedChange = onTrackingPausedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppTheme.colors.onAccent,
                        checkedTrackColor = AppTheme.colors.accent,
                        uncheckedThumbColor = AppTheme.colors.muted,
                        uncheckedTrackColor = AppTheme.colors.background
                    )
                )
            }
        }

        // 6. Supported Apps Manager Card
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
                        imageVector = Icons.Outlined.Apps,
                        contentDescription = null,
                        tint = AppTheme.colors.accent
                    )
                    Text(
                        text = "Supported Apps Tracking",
                        style = AppTheme.typography.sectionTitle,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Toggle distance tracking for individual supported applications:",
                    style = AppTheme.typography.meta,
                    color = AppTheme.colors.muted
                )

                supportedApps.forEachIndexed { index, pkgName ->
                    val isTracked = !ignoredPackages.contains(pkgName)
                    val appName = getAppName(pkgName)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = appName,
                                style = AppTheme.typography.body,
                                fontWeight = FontWeight.Medium,
                                color = AppTheme.colors.ink
                            )
                            Text(
                                text = pkgName,
                                style = AppTheme.typography.smallLabel,
                                color = AppTheme.colors.muted
                            )
                        }

                        Switch(
                            checked = isTracked,
                            onCheckedChange = { checked ->
                                onAppIgnoredToggle(pkgName, !checked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = AppTheme.colors.onAccent,
                                checkedTrackColor = AppTheme.colors.accent,
                                uncheckedThumbColor = AppTheme.colors.muted,
                                uncheckedTrackColor = AppTheme.colors.background
                            )
                        )
                    }

                    if (index < supportedApps.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = AppTheme.colors.line
                        )
                    }
                }
            }
        }

        // 7. Privacy & Disclosure Card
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Policy,
                        contentDescription = null,
                        tint = AppTheme.colors.accent
                    )
                    Column {
                        Text(
                            text = "Privacy & Prominent Disclosure",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Review 100% on-device privacy policy & accessibility disclosure",
                            style = AppTheme.typography.meta,
                            color = AppTheme.colors.muted
                        )
                    }
                }

                OutlinedButton(
                    onClick = onReviewDisclosure,
                    border = BorderStroke(1.dp, AppTheme.colors.line)
                ) {
                    Text("Review", color = AppTheme.colors.ink, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 8. Help & Guidance Section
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
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = AppTheme.colors.accent
                    )
                    Text(
                        text = "Help & System Guidance",
                        style = AppTheme.typography.sectionTitle,
                        color = AppTheme.colors.ink,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showRestrictedSettingHelp = true },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, AppTheme.colors.line)
                    ) {
                        Text("Restricted Setting Fix", color = AppTheme.colors.ink, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { showKeepAliveHelp = true },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, AppTheme.colors.line)
                    ) {
                        Text("Keep-Alive Steps", color = AppTheme.colors.ink, fontSize = 12.sp)
                    }
                }
            }
        }

        // 9. Delete Data Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = AppTheme.shapes.cards,
            colors = CardDefaults.cardColors(
                containerColor = AppTheme.colors.card,
                contentColor = AppTheme.colors.ink
            ),
            border = BorderStroke(AppTheme.shapes.borderWidth, Color(0xFFD32F2F)),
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
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F)
                    )
                    Text(
                        text = "Data Management",
                        style = AppTheme.typography.sectionTitle,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD32F2F)
                    )
                }

                Text(
                    text = "Clear all database records, scroll metrics, and preferences stored on this device.",
                    style = AppTheme.typography.body,
                    color = AppTheme.colors.muted
                )

                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete All My Data", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 10. Debug Tools Section (Shown ONLY in debug builds)
        if (com.scrollodometer.app.BuildConfig.DEBUG) {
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
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = AppTheme.colors.accent
                        )
                        Text(
                            text = "Debug Tools Section",
                            style = AppTheme.typography.sectionTitle,
                            color = AppTheme.colors.ink,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Access isolated Signal Lab Engine, Event Census, Verification List, and Raw Metrics Inspector.",
                        style = AppTheme.typography.body,
                        color = AppTheme.colors.muted
                    )

                    Button(
                        onClick = { onOpenDebugMenu?.invoke() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.accent,
                            contentColor = AppTheme.colors.onAccent
                        )
                    ) {
                        Text("Open Debug Tools Menu", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingNotchSettingsCard(
    isNotchEnabled: Boolean,
    onNotchEnabledToggle: (Boolean) -> Unit,
    isNotchRightSide: Boolean,
    onNotchRightSideChange: (Boolean) -> Unit,
    notchHeightPercent: Float,
    onNotchHeightPercentChange: (Float) -> Unit,
    isNotchPulseEnabled: Boolean,
    onNotchPulseEnabledChange: (Boolean) -> Unit
) {
    val side = if (isNotchRightSide) "Right" else "Left"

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
                    imageVector = Icons.Outlined.Smartphone,
                    contentDescription = null,
                    tint = AppTheme.colors.accent
                )
                Text(
                    text = "Floating Notch (Odometer)",
                    style = AppTheme.typography.sectionTitle,
                    color = AppTheme.colors.ink,
                    fontWeight = FontWeight.Bold
                )
            }

            // Show Notch switch toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Show Floating Notch",
                        style = AppTheme.typography.body,
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.colors.ink
                    )
                    Text(
                        text = "Displays live scroll meter overlay over apps",
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.muted
                    )
                }
                Switch(
                    checked = isNotchEnabled,
                    onCheckedChange = { onNotchEnabledToggle(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppTheme.colors.onAccent,
                        checkedTrackColor = AppTheme.colors.accent,
                        uncheckedThumbColor = AppTheme.colors.muted,
                        uncheckedTrackColor = AppTheme.colors.background
                    )
                )
            }

            HorizontalDivider(color = AppTheme.colors.line.copy(alpha = 0.5f))

            // Side Segmented Control
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Notch Screen Side",
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted
                )
                SegmentedControl(
                    items = listOf("Left", "Right"),
                    selectedItem = side,
                    onItemSelected = { selected ->
                        onNotchRightSideChange(selected == "Right")
                    },
                    labelMapper = { it },
                    enabled = true
                )
            }

            // Height Slider & Mini-Phone Preview Container
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Height on Screen",
                    style = AppTheme.typography.smallLabel,
                    color = AppTheme.colors.muted
                )
                Slider(
                    value = notchHeightPercent,
                    onValueChange = onNotchHeightPercentChange,
                    enabled = true,
                    colors = SliderDefaults.colors(
                        thumbColor = AppTheme.colors.accent,
                        activeTrackColor = AppTheme.colors.accent,
                        inactiveTrackColor = AppTheme.colors.line
                    )
                )
                NotchMiniPhonePreview(
                    side = side,
                    heightFraction = notchHeightPercent,
                    isNotchEnabled = isNotchEnabled
                )
            }

            HorizontalDivider(color = AppTheme.colors.line.copy(alpha = 0.5f))

            // Milestone pulse toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Milestone Pulse",
                        style = AppTheme.typography.body,
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.colors.ink
                    )
                    Text(
                        text = "Widen briefly at each milestone",
                        style = AppTheme.typography.smallLabel,
                        color = AppTheme.colors.muted
                    )
                }
                Switch(
                    checked = isNotchPulseEnabled,
                    onCheckedChange = onNotchPulseEnabledChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppTheme.colors.onAccent,
                        checkedTrackColor = AppTheme.colors.accent,
                        uncheckedThumbColor = AppTheme.colors.muted,
                        uncheckedTrackColor = AppTheme.colors.background
                    )
                )
            }
        }
    }
}

@Composable
private fun NotchMiniPhonePreview(
    side: String,
    heightFraction: Float,
    isNotchEnabled: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(AppTheme.shapes.statTiles)
            .background(AppTheme.colors.background.copy(alpha = 0.6f))
            .border(BorderStroke(1.dp, AppTheme.colors.line), AppTheme.shapes.statTiles),
        contentAlignment = Alignment.Center
    ) {
        // Mini Phone Outline
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(90.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppTheme.colors.card)
                .border(BorderStroke(1.5.dp, AppTheme.colors.muted), RoundedCornerShape(12.dp))
        ) {
            // Camera Punchhole / Notch
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.muted)
            )

            val alignment = if (side == "Left") Alignment.TopStart else Alignment.TopEnd
            val topOffset = 8.dp + (60.dp * heightFraction.coerceIn(0f, 1f))

            // Floating Notch Pill
            Box(
                modifier = Modifier
                    .padding(top = topOffset, start = if (side == "Left") 2.dp else 0.dp, end = if (side == "Right") 2.dp else 0.dp)
                    .align(alignment)
                    .width(16.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (isNotchEnabled) AppTheme.colors.accent else AppTheme.colors.muted.copy(alpha = 0.6f)
                    )
            )
        }
    }
}

@Composable
fun <T> SegmentedControl(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    labelMapper: (T) -> String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (enabled) AppTheme.colors.background else AppTheme.colors.background.copy(alpha = 0.5f))
            .border(BorderStroke(1.dp, AppTheme.colors.line), CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { item ->
            val isSelected = item == selectedItem
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        when {
                            isSelected && enabled -> AppTheme.colors.accent
                            isSelected && !enabled -> AppTheme.colors.muted.copy(alpha = 0.4f)
                            else -> Color.Transparent
                        }
                    )
                    .clickable(enabled = enabled) { onItemSelected(item) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelMapper(item),
                    style = AppTheme.typography.smallLabel,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isSelected && enabled -> AppTheme.colors.onAccent
                        isSelected && !enabled -> AppTheme.colors.onAccent.copy(alpha = 0.7f)
                        enabled -> AppTheme.colors.ink
                        else -> AppTheme.colors.muted
                    }
                )
            }
        }
    }
}

@Composable
private fun ThemePreviewTile(
    title: String,
    colors: AppColors,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) AppTheme.colors.accent else colors.line
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Card(
        modifier = modifier
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        shape = AppTheme.shapes.statTiles,
        border = BorderStroke(borderWidth, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = colors.background
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Preview Thumbnail Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(AppTheme.shapes.milestoneCards)
                    .background(colors.card)
                    .border(BorderStroke(1.dp, colors.line), AppTheme.shapes.milestoneCards)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "12.4 km",
                        color = colors.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(colors.accent)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    color = colors.ink,
                    style = AppTheme.typography.body,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selected checkmark",
                        tint = AppTheme.colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun getAppName(packageName: String): String {
    return when (packageName) {
        SupportedAppRegistry.INSTAGRAM_PACKAGE -> "Instagram"
        "com.android.chrome" -> "Google Chrome"
        "org.mozilla.firefox" -> "Firefox"
        "com.sec.android.app.sbrowser" -> "Samsung Internet"
        "com.opera.browser" -> "Opera Browser"
        "com.brave.browser" -> "Brave Browser"
        "com.microsoft.emmx" -> "Microsoft Edge"
        else -> packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    ScrollMeterTheme(appThemeMode = AppThemeMode.CREAM_BROWN) {
        SettingsScreen(
            unitSystem = UnitSystem.METRIC,
            onUnitSystemChange = {},
            appThemeMode = AppThemeMode.CREAM_BROWN,
            onAppThemeChange = {},
            isTrackingPaused = false,
            onTrackingPausedChange = {},
            ignoredPackages = emptySet(),
            onAppIgnoredToggle = { _, _ -> },
            onDeleteAllData = {},
            isServiceActive = true,
            onOpenAccessibilitySettings = {},
            onReviewDisclosure = {}
        )
    }
}
