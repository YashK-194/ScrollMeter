package com.scrollodometer.app

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrollodometer.app.data.SettingsRepository
import com.scrollodometer.app.ui.theme.AppShapes
import com.scrollodometer.app.ui.theme.AppThemeMode
import com.scrollodometer.app.ui.theme.AppTypography
import com.scrollodometer.app.ui.theme.BlackWhiteColors
import com.scrollodometer.app.ui.theme.CreamBrownColors
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

class ThemeRepositoryTest {

    private lateinit var context: Context
    private lateinit var settingsRepository: SettingsRepository
    private val prefsMap = mutableMapOf<String, Any?>()

    @Before
    fun setUp() {
        val instanceField = SettingsRepository::class.java.getDeclaredField("INSTANCE")
        instanceField.isAccessible = true
        instanceField.set(null, null)

        prefsMap.clear()
        context = createFakeContext()
        settingsRepository = SettingsRepository.getInstance(context)
        settingsRepository.clearAllSettings()
    }

    private fun createFakeContext(): Context {
        var fakeEditor: SharedPreferences.Editor? = null
        fakeEditor = Proxy.newProxyInstance(
            SharedPreferences.Editor::class.java.classLoader,
            arrayOf(SharedPreferences.Editor::class.java)
        ) { _, method, args ->
            when (method.name) {
                "putString" -> {
                    prefsMap[args[0] as String] = args[1]
                    fakeEditor
                }
                "putBoolean" -> {
                    prefsMap[args[0] as String] = args[1]
                    fakeEditor
                }
                "putStringSet" -> {
                    prefsMap[args[0] as String] = args[1]
                    fakeEditor
                }
                "clear" -> {
                    prefsMap.clear()
                    fakeEditor
                }
                "apply", "commit" -> null
                else -> fakeEditor
            }
        } as SharedPreferences.Editor

        val fakePrefs = Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, args ->
            when (method.name) {
                "getString" -> {
                    val key = args[0] as String
                    val default = args[1] as? String
                    prefsMap[key] as? String ?: default
                }
                "getBoolean" -> {
                    val key = args[0] as String
                    val default = args[1] as? Boolean ?: false
                    prefsMap[key] as? Boolean ?: default
                }
                "getStringSet" -> {
                    val key = args[0] as String
                    @Suppress("UNCHECKED_CAST")
                    val default = args[1] as? Set<String> ?: emptySet()
                    @Suppress("UNCHECKED_CAST")
                    (prefsMap[key] as? Set<String>) ?: default
                }
                "edit" -> fakeEditor
                else -> null
            }
        } as SharedPreferences

        return object : ContextWrapper(null) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = fakePrefs
        }
    }

    @Test
    fun testCreamBrownColorPaletteAttributes() {
        assertEquals(Color(0xFFF3EADB), CreamBrownColors.background)
        assertEquals(Color(0xFFFBF5E9), CreamBrownColors.card)
        assertEquals(Color(0xFF3A2A1E), CreamBrownColors.ink)
        assertEquals(Color(0xFF7C6652), CreamBrownColors.muted)
        assertEquals(Color(0xFF7A4B27), CreamBrownColors.accent)
        assertEquals(Color(0xFFDCCBB0), CreamBrownColors.line)
        assertEquals(Color(0xFFFBF5E9), CreamBrownColors.onAccent)
        assertEquals(Color(0xFF3A2A1E), CreamBrownColors.road)
        assertEquals(Color(0xFFF3EADB), CreamBrownColors.roadLane)
    }

    @Test
    fun testBlackWhiteColorPaletteAttributes() {
        assertEquals(Color(0xFF000000), BlackWhiteColors.background)
        assertEquals(Color(0xFF141414), BlackWhiteColors.card)
        assertEquals(Color(0xFFFFFFFF), BlackWhiteColors.ink)
        assertEquals(Color(0xFFA8A8A8), BlackWhiteColors.muted)
        assertEquals(Color(0xFFFFFFFF), BlackWhiteColors.accent)
        assertEquals(Color(0xFF2E2E2E), BlackWhiteColors.line)
        assertEquals(Color(0xFF000000), BlackWhiteColors.onAccent)
        assertEquals(Color(0xFF2A2A2A), BlackWhiteColors.road)
        assertEquals(Color(0xFFFFFFFF), BlackWhiteColors.roadLane)
    }

    @Test
    fun testTypographyTokens() {
        val typography = AppTypography()
        assertEquals(72.sp, typography.heroNumber.fontSize)
        assertEquals(FontWeight.ExtraBold, typography.heroNumber.fontWeight)
        assertEquals((-1.5).sp, typography.heroNumber.letterSpacing)

        assertEquals(30.sp, typography.screenTitle.fontSize)
        assertEquals(FontWeight.Bold, typography.screenTitle.fontWeight)

        assertEquals(18.sp, typography.sectionTitle.fontSize)
        assertEquals(FontWeight.Bold, typography.sectionTitle.fontWeight)

        assertEquals(16.sp, typography.body.fontSize)
        assertEquals(FontWeight.Normal, typography.body.fontWeight)

        assertEquals(13.sp, typography.meta.fontSize)
        assertEquals(FontWeight.Normal, typography.meta.fontWeight)

        assertEquals(12.sp, typography.smallLabel.fontSize)
        assertEquals(FontWeight.Medium, typography.smallLabel.fontWeight)
    }

    @Test
    fun testShapeTokens() {
        assertEquals(RoundedCornerShape(28.dp), AppShapes.hero)
        assertEquals(RoundedCornerShape(24.dp), AppShapes.cards)
        assertEquals(RoundedCornerShape(20.dp), AppShapes.statTiles)
        assertEquals(RoundedCornerShape(18.dp), AppShapes.milestoneCards)
        assertEquals(CircleShape, AppShapes.pills)
        assertEquals(1.dp, AppShapes.borderWidth)
    }

    @Test
    fun testThemeModeToggleAndPreferencePersistence() {
        // Initial state
        assertEquals(AppThemeMode.CREAM_BROWN, settingsRepository.appTheme.value)

        // Toggle to Black & White
        settingsRepository.setAppTheme(AppThemeMode.BLACK_WHITE)
        assertEquals(AppThemeMode.BLACK_WHITE, settingsRepository.appTheme.value)

        // Verify persistence in shared preferences map
        assertEquals("BLACK_WHITE", prefsMap["app_theme"])

        // Toggle back to Cream & Brown
        settingsRepository.setAppTheme(AppThemeMode.CREAM_BROWN)
        assertEquals(AppThemeMode.CREAM_BROWN, settingsRepository.appTheme.value)
        assertEquals("CREAM_BROWN", prefsMap["app_theme"])
    }

    @Test
    fun testClearAllSettingsResetsThemeMode() {
        settingsRepository.setAppTheme(AppThemeMode.BLACK_WHITE)
        assertEquals(AppThemeMode.BLACK_WHITE, settingsRepository.appTheme.value)

        settingsRepository.clearAllSettings()
        assertEquals(AppThemeMode.CREAM_BROWN, settingsRepository.appTheme.value)
    }
}
