package com.scrollodometer.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val background: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val line: Color,
    val onAccent: Color,
    val road: Color,
    val roadLane: Color
)

val CreamBrownColors = AppColors(
    background = Color(0xFFF3EADB),
    card = Color(0xFFFBF5E9),
    ink = Color(0xFF3A2A1E),
    muted = Color(0xFF7C6652),
    accent = Color(0xFF7A4B27),
    line = Color(0xFFDCCBB0),
    onAccent = Color(0xFFFBF5E9),
    road = Color(0xFF3A2A1E),
    roadLane = Color(0xFFF3EADB)
)

val BlackWhiteColors = AppColors(
    background = Color(0xFF000000),
    card = Color(0xFF141414),
    ink = Color(0xFFFFFFFF),
    muted = Color(0xFFA8A8A8),
    accent = Color(0xFFFFFFFF),
    line = Color(0xFF2E2E2E),
    onAccent = Color(0xFF000000),
    road = Color(0xFF2A2A2A),
    roadLane = Color(0xFFFFFFFF)
)
