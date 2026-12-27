package com.scrollodometer.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val DMSansFontFamily = FontFamily.SansSerif

@Immutable
data class AppTypography(
    val heroNumber: TextStyle = TextStyle(
        fontFamily = DMSansFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 72.sp,
        letterSpacing = (-1.5).sp
    ),
    val screenTitle: TextStyle = TextStyle(
        fontFamily = DMSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp
    ),
    val sectionTitle: TextStyle = TextStyle(
        fontFamily = DMSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    ),
    val body: TextStyle = TextStyle(
        fontFamily = DMSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    val meta: TextStyle = TextStyle(
        fontFamily = DMSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    val smallLabel: TextStyle = TextStyle(
        fontFamily = DMSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

val LocalAppTypography = staticCompositionLocalOf { AppTypography() }

val Typography = Typography(
    displayLarge = AppTypography().heroNumber,
    headlineLarge = AppTypography().screenTitle,
    titleMedium = AppTypography().sectionTitle,
    bodyLarge = AppTypography().body,
    bodySmall = AppTypography().meta,
    labelSmall = AppTypography().smallLabel
)
