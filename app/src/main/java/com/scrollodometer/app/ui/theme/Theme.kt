package com.scrollodometer.app.ui.theme

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalContentColor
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
        onSurfaceVariant = ink,
        outline = line,
        outlineVariant = line
    )
} else {
    lightColorScheme(
        primary = ink,
        onPrimary = ink,
        primaryContainer = card,
        onPrimaryContainer = ink,
        secondary = ink,
        onSecondary = ink,
        secondaryContainer = card,
        onSecondaryContainer = ink,
        background = background,
        onBackground = ink,
        surface = card,
        onSurface = ink,
        surfaceVariant = card,
        onSurfaceVariant = ink,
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
            LocalAppTypography provides AppTypography(),
            LocalContentColor provides appColors.ink
        ) {
            MaterialTheme(
                colorScheme = materialColorScheme,
                typography = Typography
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides appColors.ink,
                    content = content
                )
            }
        }
    }
}
