package com.scrollodometer.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppThemeMode {
    CREAM_BROWN,
    BLACK_WHITE
}

object AppShapes {
    val hero: Shape = RoundedCornerShape(28.dp)
    val cards: Shape = RoundedCornerShape(24.dp)
    val statTiles: Shape = RoundedCornerShape(20.dp)
    val milestoneCards: Shape = RoundedCornerShape(18.dp)
    val pills: Shape = CircleShape
    val borderWidth: Dp = 1.dp
}

val LocalAppColors = staticCompositionLocalOf { CreamBrownColors }

object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current

    val shapes: AppShapes
        get() = AppShapes
}
