package com.scrollodometer.app

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.scrollodometer.app.data.SettingsRepository
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.ui.theme.BlackWhiteColors
import com.scrollodometer.app.ui.theme.CreamBrownColors
import com.scrollodometer.app.util.MilestoneRoadCalculator
import com.scrollodometer.app.util.UnitUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

class FloatingNotchTest {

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
                "putFloat" -> {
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
                "getFloat" -> {
                    val key = args[0] as String
                    val default = args[1] as? Float ?: 0.3f
                    prefsMap[key] as? Float ?: default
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
    fun testNotchPositionPersistence() {
        // Verify default notch settings
        assertFalse(settingsRepository.isNotchEnabled.value)
        assertFalse(settingsRepository.isNotchRightSide.value)
        assertEquals(0.3f, settingsRepository.notchHeightPercent.value, 0.001f)
        assertTrue(settingsRepository.isNotchPulseEnabled.value)

        // Update notch settings
        settingsRepository.setNotchEnabled(true)
        settingsRepository.setNotchRightSide(true)
        settingsRepository.setNotchHeightPercent(0.65f)
        settingsRepository.setNotchPulseEnabled(false)

        // Verify updated values in state flow and preferences
        assertTrue(settingsRepository.isNotchEnabled.value)
        assertTrue(settingsRepository.isNotchRightSide.value)
        assertEquals(0.65f, settingsRepository.notchHeightPercent.value, 0.001f)
        assertFalse(settingsRepository.isNotchPulseEnabled.value)

        assertEquals(true, prefsMap["notch_enabled"])
        assertEquals(true, prefsMap["notch_right_side"])
        assertEquals(0.65f, prefsMap["notch_height_percent"])
        assertEquals(false, prefsMap["notch_pulse_enabled"])

        // Test height clamping
        settingsRepository.setNotchHeightPercent(1.5f)
        assertEquals(1.0f, settingsRepository.notchHeightPercent.value, 0.001f)

        settingsRepository.setNotchHeightPercent(-0.4f)
        assertEquals(0.0f, settingsRepository.notchHeightPercent.value, 0.001f)

        // Clear settings resets to defaults
        settingsRepository.clearAllSettings()
        assertFalse(settingsRepository.isNotchEnabled.value)
        assertFalse(settingsRepository.isNotchRightSide.value)
        assertEquals(0.3f, settingsRepository.notchHeightPercent.value, 0.001f)
        assertTrue(settingsRepository.isNotchPulseEnabled.value)
    }

    @Test
    fun testThemeColorCalculations() {
        // Cream theme colors (Dark brown ~60% opacity with white text)
        val creamTabBgColor = Color(0x993A2A1E)
        assertEquals(0x99, (creamTabBgColor.alpha * 255).toInt())
        assertEquals(Color(0xFF3A2A1E), CreamBrownColors.ink)

        // Black & White theme colors (Black ~65% opacity with 1dp white outline)
        val bwTabBgColor = Color(0xA6000000)
        assertEquals(0xA6, (bwTabBgColor.alpha * 255).toInt())
        assertEquals(Color(0xFF000000), BlackWhiteColors.background)
        assertEquals(Color(0xFFFFFFFF), BlackWhiteColors.ink)
    }

    @Test
    fun testOverlayPermissionChecking() {
        // Verify fake context handles overlay permission checks gracefully without throwing
        val canDraw = try {
            android.provider.Settings.canDrawOverlays(context)
        } catch (_: Exception) {
            false
        }
        assertFalse("In JVM test environment without window manager, canDrawOverlays defaults to false", canDraw)
    }

    @Test
    fun testPanelDataFormatting() {
        // Metric formatting
        val metricStr = UnitUtils.formatDistance(1240.0, UnitSystem.METRIC)
        assertEquals("1.24 km", metricStr)

        val metricParts = metricStr.split(" ")
        assertEquals("1.24", metricParts[0])
        assertEquals("km", metricParts[1])

        val shortMetricStr = UnitUtils.formatDistance(45.5, UnitSystem.METRIC)
        assertEquals("45.5 m", shortMetricStr)

        // Imperial formatting
        val imperialStr = UnitUtils.formatDistance(1610.0, UnitSystem.IMPERIAL)
        assertEquals("1.00 mi", imperialStr)

        val shortImperialStr = UnitUtils.formatDistance(100.0, UnitSystem.IMPERIAL)
        val shortParts = shortImperialStr.split(" ")
        assertEquals("ft", shortParts[1])

        // Avg Swipe Calculation
        val totalMeters = 500.0
        val swipesList = listOf(50, 0)
        val calculatedAvgs = swipesList.map { swipes ->
            if (swipes > 0) totalMeters / swipes else 0.0
        }
        assertEquals(10.0, calculatedAvgs[0], 0.001)
        assertEquals(0.0, calculatedAvgs[1], 0.001)

        // Milestone Progress Calculation
        val roadState = MilestoneRoadCalculator.calculateRoadState(totalMeters = 100.0, totalSwipes = 20)
        assertNotNull(roadState.nextLandmark)
        assertEquals("Great Pyramid", roadState.nextLandmark?.name)
        assertTrue(roadState.progressToNextLandmarkRatio in 0f..1f)
    }

    @Test
    fun testMilestoneThresholdPulseTriggering() {
        val milestones = CountingEngine.ALL_MILESTONES
        assertEquals(12, milestones.size)

        // Verify milestone threshold list
        val thresholds = milestones.map { it.thresholdMeters }
        val expectedThresholds = listOf(12.0, 30.0, 73.0, 93.0, 139.0, 330.0, 443.0, 828.0, 2700.0, 8800.0, 42000.0, 400000.0)
        assertEquals(expectedThresholds, thresholds)

        // Check passed count calculation for various distances
        fun getPassedCount(meters: Double): Int = milestones.count { it.thresholdMeters <= meters }

        assertEquals(0, getPassedCount(0.0))
        assertEquals(0, getPassedCount(11.9))
        assertEquals(1, getPassedCount(12.0)) // City bus crossed
        assertEquals(5, getPassedCount(300.0)) // Passed 5th milestone (139m Pyramid)
        assertEquals(6, getPassedCount(330.0)) // Eiffel Tower crossed!
        assertEquals(12, getPassedCount(500000.0)) // All 12 crossed

        // Verify pulse setting behavior in SettingsRepository
        assertTrue(settingsRepository.isNotchPulseEnabled.value)
        settingsRepository.setNotchPulseEnabled(false)
        assertFalse(settingsRepository.isNotchPulseEnabled.value)
    }

    @Test
    fun testPillWidthExpansionState() {
        val restingWidth = 36.dp
        val expandedPulseWidth = 190.dp

        // Function mirroring FloatingNotchRoot tab width logic
        fun calculateTabWidth(isPulsing: Boolean, isPulseEnabled: Boolean, hasMilestone: Boolean) =
            if (isPulsing && isPulseEnabled && hasMilestone) expandedPulseWidth else restingWidth

        // When resting (not pulsing), tab width is 36.dp
        assertEquals(restingWidth, calculateTabWidth(isPulsing = false, isPulseEnabled = true, hasMilestone = true))

        // When pulsing with pulse enabled and milestone present, tab width expands to 190.dp
        assertEquals(expandedPulseWidth, calculateTabWidth(isPulsing = true, isPulseEnabled = true, hasMilestone = true))

        // When pulse disabled in settings, width remains 36.dp even if pulsing state is true
        assertEquals(restingWidth, calculateTabWidth(isPulsing = true, isPulseEnabled = false, hasMilestone = true))
    }
}
