package com.scrollodometer.app.service

import android.app.KeyguardManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.ImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.scrollodometer.app.MainActivity
import com.scrollodometer.app.data.SettingsRepository
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.engine.CountingEngine
import com.scrollodometer.app.ui.theme.AppThemeMode
import com.scrollodometer.app.ui.theme.BlackWhiteColors
import com.scrollodometer.app.ui.theme.CreamBrownColors
import com.scrollodometer.app.ui.theme.LocalAppColors
import com.scrollodometer.app.ui.theme.LocalAppTypography
import com.scrollodometer.app.util.MilestoneRoadCalculator
import com.scrollodometer.app.util.UnitUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

class FloatingNotchService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var settingsRepository: SettingsRepository
    private var composeView: ComposeView? = null
    private var lifecycleOwner: ServiceLifecycleOwner? = null

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val isExpandedState = MutableStateFlow(false)
    private val isScreenVisibleState = MutableStateFlow(true)
    private val todayMetersState = MutableStateFlow(0.0)
    private val todaySwipesState = MutableStateFlow(0)
    private val metricsMapState = MutableStateFlow<Map<String, CountingEngine.AppScrollMetrics>>(emptyMap())

    private var idleTimerJob: Job? = null
    private var windowParams: WindowManager.LayoutParams? = null

    private var lastMilestonePassedCount = -1
    private val isPulsingState = MutableStateFlow(false)
    private val pulsingMilestoneState = MutableStateFlow<CountingEngine.MilestoneDefinition?>(null)
    private var pulseJob: Job? = null

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> isScreenVisibleState.value = false
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> checkKeyguardAndVisibility()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        settingsRepository = SettingsRepository.getInstance(this)

        registerScreenReceiver()
        checkKeyguardAndVisibility()

        setupLifecycleAndComposeView()
        startDataCollection()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun registerScreenReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)
    }

    private fun checkKeyguardAndVisibility() {
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isLocked = keyguardManager?.isKeyguardLocked ?: false
        isScreenVisibleState.value = !isLocked
    }

    private fun setupLifecycleAndComposeView() {
        lifecycleOwner = ServiceLifecycleOwner().apply { onCreate() }

        val density = resources.displayMetrics.density
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels

        val restingWidthPx = (36 * density).toInt()
        val restingHeightPx = (68 * density).toInt()

        val initialIsRight = settingsRepository.isNotchRightSide.value
        val initialHeightPercent = settingsRepository.notchHeightPercent.value

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (initialIsRight) (screenWidth - restingWidthPx) else 0
            y = (screenHeight * initialHeightPercent).toInt().coerceIn(0, (screenHeight - restingHeightPx).coerceAtLeast(1))
        }
        windowParams = params

        composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)

            setContent {
                val isExpanded by isExpandedState.collectAsState()
                val isVisible by isScreenVisibleState.collectAsState()
                val isRightSide by settingsRepository.isNotchRightSide.collectAsState()
                val heightPercent by settingsRepository.notchHeightPercent.collectAsState()
                val unitSystem by settingsRepository.unitSystem.collectAsState()
                val appThemeMode by settingsRepository.appTheme.collectAsState()
                val isPulseEnabled by settingsRepository.isNotchPulseEnabled.collectAsState()
                val isPulsing by isPulsingState.collectAsState()
                val pulsingMilestone by pulsingMilestoneState.collectAsState()

                val todayMeters by todayMetersState.collectAsState()
                val todaySwipes by todaySwipesState.collectAsState()
                val metricsMap by metricsMapState.collectAsState()

                if (isVisible) {
                    FloatingNotchRoot(
                        isExpanded = isExpanded,
                        isRightSide = isRightSide,
                        heightPercent = heightPercent,
                        unitSystem = unitSystem,
                        appThemeMode = appThemeMode,
                        isPulseEnabled = isPulseEnabled,
                        isPulsing = isPulsing,
                        pulsingMilestone = pulsingMilestone,
                        todayMeters = todayMeters,
                        todaySwipes = todaySwipes,
                        metricsMap = metricsMap,
                        onExpandToggle = {
                            toggleExpanded()
                        },
                        onCollapse = {
                            collapseExpanded()
                        },
                        onOpenApp = {
                            collapseExpanded()
                            openMainActivity()
                        },
                        onUserInteraction = {
                            resetIdleTimer()
                        }
                    )
                }
            }
        }

        // Setup Touch Listener for Drag & Tap
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isDragging = false
        var touchStartTime = 0L

        composeView?.setOnTouchListener { _, event ->
            if (isExpandedState.value) {
                // When expanded, let Compose handle touch inside full screen layout
                return@setOnTouchListener false
            }

            val currentParams = windowParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = currentParams.x
                    initialY = currentParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    touchStartTime = System.currentTimeMillis()
                    isDragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dX = (event.rawX - initialTouchX).toInt()
                    val dY = (event.rawY - initialTouchY).toInt()

                    if (!isDragging && (abs(dX) > touchSlop || abs(dY) > touchSlop)) {
                        isDragging = true
                    }

                    if (isDragging) {
                        val currScreenWidth = resources.displayMetrics.widthPixels
                        val currScreenHeight = resources.displayMetrics.heightPixels
                        currentParams.x = (initialX + dX).coerceIn(0, (currScreenWidth - restingWidthPx).coerceAtLeast(1))
                        currentParams.y = (initialY + dY).coerceIn(0, (currScreenHeight - restingHeightPx).coerceAtLeast(1))
                        try {
                            windowManager.updateViewLayout(composeView, currentParams)
                        } catch (_: Exception) {}
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val duration = System.currentTimeMillis() - touchStartTime
                    if (!isDragging && duration < 300) {
                        toggleExpanded()
                    } else if (isDragging) {
                        val currScreenWidth = resources.displayMetrics.widthPixels
                        val currScreenHeight = resources.displayMetrics.heightPixels
                        val centerX = currentParams.x + restingWidthPx / 2
                        val targetIsRight = centerX > currScreenWidth / 2
                        val targetX = if (targetIsRight) (currScreenWidth - restingWidthPx) else 0
                        val targetHeightPercent = (currentParams.y.toFloat() / (currScreenHeight - restingHeightPx).toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)

                        settingsRepository.setNotchRightSide(targetIsRight)
                        settingsRepository.setNotchHeightPercent(targetHeightPercent)

                        currentParams.x = targetX
                        try {
                            windowManager.updateViewLayout(composeView, currentParams)
                        } catch (_: Exception) {}

                        // Update System Gesture Exclusion Rect on API 29+
                        applyGestureExclusionRect(restingWidthPx, restingHeightPx)
                    }
                    true
                }
                else -> false
            }
        }

        try {
            windowManager.addView(composeView, params)
            applyGestureExclusionRect(restingWidthPx, restingHeightPx)
        } catch (_: Exception) {}

        // Observe position/expanded changes to update LayoutParams
        serviceScope.launch {
            settingsRepository.isNotchRightSide.collectLatest { isRight ->
                updateWindowLayoutParams(isExpandedState.value, isRight, settingsRepository.notchHeightPercent.value)
            }
        }
        serviceScope.launch {
            settingsRepository.notchHeightPercent.collectLatest { percent ->
                updateWindowLayoutParams(isExpandedState.value, settingsRepository.isNotchRightSide.value, percent)
            }
        }
        serviceScope.launch {
            settingsRepository.isNotchEnabled.collectLatest { enabled ->
                if (!enabled) {
                    stopSelf()
                }
            }
        }
    }

    private fun applyGestureExclusionRect(widthPx: Int, heightPx: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val view = composeView ?: return
            view.post {
                try {
                    val rect = Rect(0, 0, widthPx, heightPx)
                    view.systemGestureExclusionRects = listOf(rect)
                } catch (_: Exception) {}
            }
        }
    }

    private fun updateWindowLayoutParams(isExpanded: Boolean, isRight: Boolean, heightPercent: Float) {
        val params = windowParams ?: return
        val view = composeView ?: return

        val density = resources.displayMetrics.density
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels

        val restingWidthPx = (36 * density).toInt()
        val restingHeightPx = (68 * density).toInt()

        if (isExpanded) {
            params.width = WindowManager.LayoutParams.MATCH_PARENT
            params.height = WindowManager.LayoutParams.MATCH_PARENT
            params.x = 0
            params.y = 0
        } else {
            params.width = WindowManager.LayoutParams.WRAP_CONTENT
            params.height = WindowManager.LayoutParams.WRAP_CONTENT
            params.x = if (isRight) (screenWidth - restingWidthPx) else 0
            params.y = (screenHeight * heightPercent).toInt().coerceIn(0, (screenHeight - restingHeightPx).coerceAtLeast(1))
            applyGestureExclusionRect(restingWidthPx, restingHeightPx)
        }

        try {
            windowManager.updateViewLayout(view, params)
        } catch (_: Exception) {}
    }

    private fun toggleExpanded() {
        if (isExpandedState.value) {
            collapseExpanded()
        } else {
            expandPanel()
        }
    }

    private fun expandPanel() {
        isExpandedState.value = true
        updateWindowLayoutParams(
            isExpanded = true,
            isRight = settingsRepository.isNotchRightSide.value,
            heightPercent = settingsRepository.notchHeightPercent.value
        )
        resetIdleTimer()
    }

    private fun collapseExpanded() {
        idleTimerJob?.cancel()
        idleTimerJob = null
        isExpandedState.value = false
        updateWindowLayoutParams(
            isExpanded = false,
            isRight = settingsRepository.isNotchRightSide.value,
            heightPercent = settingsRepository.notchHeightPercent.value
        )
    }

    private fun resetIdleTimer() {
        idleTimerJob?.cancel()
        idleTimerJob = serviceScope.launch {
            delay(5000)
            collapseExpanded()
        }
    }

    private fun startDataCollection() {
        // Throttle updates to 1Hz for battery efficiency
        serviceScope.launch {
            while (true) {
                delay(1000)
                if (isScreenVisibleState.value) {
                    val map = CountingEngine.metricsFlow.value
                    metricsMapState.value = map

                    val totalMeters = map.values.sumOf { it.scrollDistanceMeters }
                    val totalSwipes = map.values.sumOf { it.swipesCount }

                    todayMetersState.value = totalMeters
                    todaySwipesState.value = totalSwipes

                    // Check milestone pulse
                    if (settingsRepository.isNotchPulseEnabled.value) {
                        val passedCount = CountingEngine.ALL_MILESTONES.count { it.thresholdMeters <= totalMeters }
                        if (lastMilestonePassedCount < 0) {
                            lastMilestonePassedCount = passedCount
                        } else if (passedCount > lastMilestonePassedCount) {
                            val newlyPassed = CountingEngine.ALL_MILESTONES.getOrNull(passedCount - 1)
                            if (newlyPassed != null) {
                                triggerMilestonePulse(newlyPassed)
                            }
                            lastMilestonePassedCount = passedCount
                        }
                    }
                }
            }
        }
    }

    private fun triggerMilestonePulse(milestone: CountingEngine.MilestoneDefinition) {
        pulseJob?.cancel()
        pulseJob = serviceScope.launch {
            pulsingMilestoneState.value = milestone
            isPulsingState.value = true
            delay(3000)
            isPulsingState.value = false
            pulsingMilestoneState.value = null
        }
    }

    private fun openMainActivity() {
        try {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: Exception) {}

        idleTimerJob?.cancel()
        serviceScope.cancel()

        composeView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {}
        }
        lifecycleOwner?.onDestroy()
        composeView = null
        super.onDestroy()
    }
}

private class ServiceLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val _viewModelStore = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = _viewModelStore

    fun onCreate() {
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        _viewModelStore.clear()
    }
}

@Composable
fun FloatingNotchRoot(
    isExpanded: Boolean,
    isRightSide: Boolean,
    heightPercent: Float,
    unitSystem: UnitSystem,
    appThemeMode: AppThemeMode,
    isPulseEnabled: Boolean,
    isPulsing: Boolean,
    pulsingMilestone: CountingEngine.MilestoneDefinition? = null,
    todayMeters: Double,
    todaySwipes: Int,
    metricsMap: Map<String, CountingEngine.AppScrollMetrics>,
    onExpandToggle: () -> Unit,
    onCollapse: () -> Unit,
    onOpenApp: () -> Unit,
    onUserInteraction: () -> Unit
) {
    val appColors = when (appThemeMode) {
        AppThemeMode.CREAM_BROWN -> CreamBrownColors
        AppThemeMode.BLACK_WHITE -> BlackWhiteColors
    }

    CompositionLocalProvider(
        LocalAppColors provides appColors,
        LocalAppTypography provides com.scrollodometer.app.ui.theme.AppTypography()
    ) {
        if (isExpanded) {
            // Full screen overlay with outside touch dismissal
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable { onCollapse() },
                contentAlignment = if (isRightSide) Alignment.TopEnd else Alignment.TopStart
            ) {
                val topPadding = (600.dp * heightPercent.coerceIn(0f, 1f))
                Box(
                    modifier = Modifier
                        .padding(
                            top = topPadding,
                            start = if (isRightSide) 0.dp else 12.dp,
                            end = if (isRightSide) 12.dp else 0.dp
                        )
                        .clickable(enabled = false) {}
                ) {
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + scaleIn(spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut() + scaleOut(spring(stiffness = Spring.StiffnessMediumLow))
                    ) {
                        ExpandedNotchPanel(
                            unitSystem = unitSystem,
                            appThemeMode = appThemeMode,
                            todayMeters = todayMeters,
                            todaySwipes = todaySwipes,
                            metricsMap = metricsMap,
                            onClose = onCollapse,
                            onOpenApp = onOpenApp,
                            onUserInteraction = onUserInteraction
                        )
                    }
                }
            }
        } else {
            // Collapsed Resting Tab
            val isPulsingActive = isPulsing && isPulseEnabled && pulsingMilestone != null

            val tabWidth by animateDpAsState(
                targetValue = if (isPulsingActive) 190.dp else 36.dp,
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                label = "TabWidthPulse"
            )

            val roundedShape = if (isRightSide) {
                RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 0.dp, bottomEnd = 0.dp)
            } else {
                RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = 16.dp, bottomEnd = 16.dp)
            }

            val backgroundColor = if (appThemeMode == AppThemeMode.CREAM_BROWN) {
                Color(0x993A2A1E)
            } else {
                Color(0xA6000000)
            }

            val border = if (appThemeMode == AppThemeMode.BLACK_WHITE) {
                BorderStroke(1.dp, Color.White)
            } else {
                BorderStroke(0.dp, Color.Transparent)
            }

            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .height(68.dp)
                    .clip(roundedShape)
                    .background(backgroundColor)
                    .border(border, roundedShape)
                    .clickable { onExpandToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (isPulsingActive && pulsingMilestone != null) {
                    val infiniteTransition = rememberInfiniteTransition(label = "NotchFlagPulse")
                    val ringScale by infiniteTransition.animateFloat(
                        initialValue = 1.0f,
                        targetValue = 1.45f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "FlagRingScale"
                    )
                    val ringAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.6f,
                        targetValue = 0.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "FlagRingAlpha"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        // Flag Icon with Softly Pulsing Outer Ring
                        Box(
                            modifier = Modifier.size(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(ringScale)
                                    .alpha(ringAlpha)
                                    .background(Color.White.copy(alpha = 0.5f), CircleShape)
                            )
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = "Milestone Reached",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = pulsingMilestone.name,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${UnitUtils.formatDistance(pulsingMilestone.thresholdMeters, unitSystem)} reached",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    val formattedDistance = UnitUtils.formatDistance(todayMeters, unitSystem)
                    val parts = formattedDistance.split(" ")
                    val numberStr = parts.getOrNull(0) ?: "0"
                    val unitStr = parts.getOrNull(1) ?: "m"

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Text(
                            text = numberStr,
                            color = Color.White,
                            fontSize = if (numberStr.length > 4) 10.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = unitStr,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedNotchPanel(
    unitSystem: UnitSystem,
    appThemeMode: AppThemeMode,
    todayMeters: Double,
    todaySwipes: Int,
    metricsMap: Map<String, CountingEngine.AppScrollMetrics>,
    onClose: () -> Unit,
    onOpenApp: () -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    val roadState = remember(todayMeters, todaySwipes) {
        MilestoneRoadCalculator.calculateRoadState(todayMeters, todaySwipes)
    }

    val topApps = remember(metricsMap) {
        metricsMap.values
            .filter { it.scrollDistanceMeters > 0 }
            .sortedByDescending { it.scrollDistanceMeters }
            .take(3)
    }

    Card(
        modifier = modifier
            .width(244.dp)
            .clickable { onUserInteraction() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = appColors.card,
            contentColor = appColors.ink
        ),
        border = BorderStroke(1.dp, appColors.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Smartphone,
                        contentDescription = null,
                        tint = appColors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Scroll Odometer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.ink
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Panel",
                        tint = appColors.muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Hero Distance
            Column {
                Text(
                    text = UnitUtils.formatDistance(todayMeters, unitSystem),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = appColors.ink
                )
                Text(
                    text = "Total Distance Today",
                    fontSize = 11.sp,
                    color = appColors.muted
                )
            }

            HorizontalDivider(color = appColors.line.copy(alpha = 0.6f))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "$todaySwipes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.ink
                    )
                    Text(
                        text = "Total Swipes",
                        fontSize = 10.sp,
                        color = appColors.muted
                    )
                }

                val avgDistanceStr = if (todaySwipes > 0) {
                    UnitUtils.formatDistance(todayMeters / todaySwipes, unitSystem)
                } else "0 m"

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = avgDistanceStr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.ink
                    )
                    Text(
                        text = "Avg / Swipe",
                        fontSize = 10.sp,
                        color = appColors.muted
                    )
                }
            }

            // Milestone Progress
            roadState.nextLandmark?.let { nextLandmark ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Next: ${nextLandmark.name}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = appColors.ink
                        )
                        Text(
                            text = UnitUtils.formatDistance(roadState.distanceToNextLandmarkMeters, unitSystem),
                            fontSize = 10.sp,
                            color = appColors.muted
                        )
                    }

                    LinearProgressIndicator(
                        progress = { roadState.progressToNextLandmarkRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = appColors.accent,
                        trackColor = appColors.line
                    )
                }
            }

            // Per-App Breakdown
            if (topApps.isNotEmpty()) {
                HorizontalDivider(color = appColors.line.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Top Apps",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.muted
                    )

                    topApps.forEach { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AppLauncherIcon(
                                    packageName = app.packageName,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = app.appName.ifEmpty { app.packageName.substringAfterLast('.') },
                                    fontSize = 11.sp,
                                    color = appColors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = UnitUtils.formatDistance(app.scrollDistanceMeters, unitSystem),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = appColors.ink
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Open App Button
            Button(
                onClick = onOpenApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = appColors.accent,
                    contentColor = appColors.onAccent
                ),
                shape = CircleShape
            ) {
                Text(
                    text = "Open Scroll Meter",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AppLauncherIcon(packageName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val drawable = remember(packageName) {
        try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: Exception) {
            context.packageManager.defaultActivityIcon
        }
    }
    AndroidView(
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageDrawable(drawable)
            }
        },
        update = { imageView ->
            imageView.setImageDrawable(drawable)
        },
        modifier = modifier
    )
}
