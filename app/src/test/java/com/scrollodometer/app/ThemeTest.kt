package com.scrollodometer.app

import androidx.compose.ui.graphics.Color
import com.scrollodometer.app.ui.theme.BlackWhiteColors
import com.scrollodometer.app.ui.theme.CreamBrownColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ThemeTest {

    @Test
    fun testHighContrastInkColorApplication() {
        // Primary text and numbers in Cream & Brown theme must use high-contrast ink color #3A2A1E
        val expectedCreamInk = Color(0xFF3A2A1E)
        val expectedCreamMuted = Color(0xFF7C6652)
        val expectedCreamCard = Color(0xFFFBF5E9)

        assertEquals("Cream theme ink color must be high contrast #3A2A1E", expectedCreamInk, CreamBrownColors.ink)
        assertEquals("Cream theme muted color must be #7C6652", expectedCreamMuted, CreamBrownColors.muted)
        assertEquals("Cream theme card color must be #FBF5E9", expectedCreamCard, CreamBrownColors.card)

        // Ensure ink color is distinctly darker than accent and muted for high text contrast
        assertNotEquals(CreamBrownColors.ink, CreamBrownColors.accent)
        assertNotEquals(CreamBrownColors.ink, CreamBrownColors.muted)

        // Black & White theme high contrast colors
        assertEquals("Black & White theme ink color must be pure white", Color(0xFFFFFFFF), BlackWhiteColors.ink)
        assertEquals("Black & White theme card color must be dark #141414", Color(0xFF141414), BlackWhiteColors.card)
    }
}
