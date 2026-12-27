package com.scrollodometer.app.ui.theme

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

fun AppColors.toMaterialColorScheme() = if (this == BlackWhiteColors) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = card,
        onPrimaryContainer = ink,
        secondary = muted,
        onSecondary = background,
        secondaryContainer = card,
        onSecondaryContainer = ink,
        background = background,
        onBackground = ink,
        surface = card,
        onSurface = ink,
        surfaceVariant = card,
        onSurfaceVariant = muted,
        outline = line,
        outlineVariant = line
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = card,
        onPrimaryContainer = ink,
        secondary = muted,
        onSecondary = background,
        secondaryContainer = card,
        onSecondaryContainer = ink,
        background = background,
        onBackground = ink,
        surface = card,
        onSurface = ink,
        surfaceVariant = card,
        onSurfaceVariant = muted,
        outline = line,
        outlineVariant = line
    )
}

@Composable
fun ScrollMeterTheme(
    appThemeMode: AppThemeMode = AppThemeMode.CREAM_BROWN,
    content: @Composable () -> Unit
) {
    Crossfade(
        targetState = appThemeMode,
        animationSpec = tween(durationMillis = 300),
        label = "ThemeCrossfade"
    ) { mode ->
        val appColors = when (mode) {
            AppThemeMode.CREAM_BROWN -> CreamBrownColors
            AppThemeMode.BLACK_WHITE -> BlackWhiteColors
        }
        val materialColorScheme = appColors.toMaterialColorScheme()

        CompositionLocalProvider(
            LocalAppColors provides appColors,
            LocalAppTypography provides AppTypography()
        ) {
            MaterialTheme(
                colorScheme = materialColorScheme,
                typography = Typography,
                content = content
            )
        }
    }
}
