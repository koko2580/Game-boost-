package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.view.Choreographer
import android.view.Gravity
import android.view.KeyEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyan
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.TurboGameApplication
import com.example.data.AudioFxEngineStatus
import com.example.data.ControlPanelLayout
import com.example.data.CpuMode
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.FrameDropRiskLevel
import com.example.data.GameAudioEnhancer
import com.example.data.GamePanelStyle
import com.example.data.GameTurboPreferencesRepository
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfController
import com.example.data.HardwareTelemetry
import com.example.data.RefreshRateGuardEngine
import com.example.data.ScreenColorMode
import com.example.data.StoragePressureCleaner
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemHardwareController
import com.example.data.SystemRefreshLockState
import com.example.network.NetworkGateMonitor
import com.example.ui.components.AfkDimmerOverlay
import com.example.ui.components.CrosshairOverlay
import com.example.ui.components.EdgeMistouchGuardOverlay
import com.example.ui.components.FrameDropAlertPill
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.ModeBActiveSheet
import com.example.ui.components.ModeBAudioProSheet
import com.example.ui.components.ModeBBottomStatusArea
import com.example.ui.components.ModeBCenterFramePassThroughLayer
import com.example.ui.components.ModeBColorFxSheet
import com.example.ui.components.ModeBColors
import com.example.ui.components.ModeBLeftTuningPanel
import com.example.ui.components.ModeBNoCallsSheet
import com.example.ui.components.ModeBRightQuickPanel
import com.example.ui.components.ModeBTopStatusStrip
import com.example.ui.components.ModeBTouchLockBadge
import com.example.ui.components.Overlay120HzAssistantSheet
import com.example.ui.components.OverlayCallbacks
import com.example.ui.components.RadialWeaponWheelOverlay
import com.example.ui.components.RadialWheelSector
import com.example.ui.components.SmartFloatingTriggerPill
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboGameXTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class GameOverlayService : Service() {

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set

        const val EXTRA_START_ROUTE = "extra_start_route"
        private const val CHANNEL_ID = "turbo_game_x_overlay"
        private const val NOTIFICATION_ID = 7001
        private const val ACTION_STOP = "com.example.action.STOP_OVERLAY"
    }

    private lateinit var windowManager: WindowManager
    private lateinit var repo: GameTurboPreferencesRepository
    private lateinit var hardware: SystemHardwareController
    private lateinit var overlayPerfController: GamingOverlayPerfController
    private lateinit var storageCleaner: StoragePressureCleaner
    private var networkMonitor: NetworkGateMonitor? = null
    private var controlView: ComposeView? = null
    private var leftWingView: ComposeView? = null
    private var rightWingView: ComposeView? = null
    private var topStatusView: ComposeView? = null
    private var bottomStatusView: ComposeView? = null
    private var hudPassThroughView: View? = null
    private var surfaceAnchorView: SurfaceView? = null
    private var lifecycleOwner: ServiceLifecycleOwner? = null
    private var controlLayoutParams: WindowManager.LayoutParams? = null
    private var leftWingParams: WindowManager.LayoutParams? = null
    private var rightWingParams: WindowManager.LayoutParams? = null
    private var topStatusParams: WindowManager.LayoutParams? = null
    private var bottomStatusParams: WindowManager.LayoutParams? = null
    private var lastHudSyncKey: String? = null
    private var lastOverlaySyncKey: OverlayWindowSyncKey? = null
    private var lastCollapsedX: Int = 0
    private var lastCollapsedY: Int = 0
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var telemetryJob: Job? = null

    private data class OverlayWindowSyncKey(
        val showModalOnControl: Boolean,
        val compactBottomDock: Boolean,
        val showModeBSplit: Boolean,
        val isWideLandscape: Boolean,
        val screenWidthPx: Int,
        val layout: ControlPanelLayout,
        val panelStyle: GamePanelStyle,
        val perfSignature: String
    )

    private var isExpanded by mutableStateOf(false)
    private var isRadialWheelOpen by mutableStateOf(false)
    private var hasDockChildModal by mutableStateOf(false)
    private var leftTab by mutableIntStateOf(0)
    private var compactSideTab by mutableIntStateOf(0)
    private var activeSheet by mutableStateOf(ModeBActiveSheet.NONE)
    private var overlayViewportWidthPx by mutableIntStateOf(0)
    private var overlayViewportHeightPx by mutableIntStateOf(0)
    private var isWideLandscapeOverlay by mutableStateOf(true)
    private val telemetryFlow = MutableStateFlow(HardwareTelemetry())
    private val statusMsgFlow = MutableStateFlow<String?>(null)
    private val brightnessFlow = MutableStateFlow(0.5f)
    private val volumeFlow = MutableStateFlow(0.5f)
    private val stopwatchSecFlow = MutableStateFlow(0L)
    private val stopwatchRunningFlow = MutableStateFlow(false)
    private val storageHealthFlow = MutableStateFlow(StorageRamHealthSnapshot())
    private val audioFxStatusFlow = MutableStateFlow(AudioFxEngineStatus())
    private val refreshLockStateFlow = MutableStateFlow(SystemRefreshLockState())

    private var lastFrameNs = 0L
    private var windowStartNs = 0L
    private var frameCount = 0
    @Volatile
    private var liveFps = 0
    @Volatile
    private var liveFrameMs = 0f
    private var knownPackages: List<String> = emptyList()
    private var appLabelsByPackage: Map<String, String> = emptyMap()
    private var lastAutoDetectedGamePkg: String? = null
    @Volatile
    private var latestSettings: GameTurboSettings = GameTurboSettings()
    private var hudPassThroughParams: WindowManager.LayoutParams? = null
    private val powerManager: PowerManager? by lazy(LazyThreadSafetyMode.NONE) {
        getSystemService(Context.POWER_SERVICE) as? PowerManager
    }
    @Volatile
    private var choreographerPausedForScreenOff = false
    @Volatile
    private var turboAppliedDnd = false
    @Volatile
    private var turboMutedNotifications = false
    @Volatile
    private var systemRefreshLockedByService = false
    @Volatile
    private var activeGamePkgForAssistant: String? = null

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!isRunning) return
            if (powerManager?.isInteractive == false) {
                choreographerPausedForScreenOff = true
                return
            }
            if (lastFrameNs > 0L) {
                val deltaNs = (frameTimeNanos - lastFrameNs).coerceAtLeast(1_000_000L)
                liveFrameMs = deltaNs / 1_000_000f
                hardware.performanceEngine.reportFrameDurationNanos(deltaNs, latestSettings)
            }
            lastFrameNs = frameTimeNanos
            if (windowStartNs == 0L) windowStartNs = frameTimeNanos
            frameCount++
            val elapsed = frameTimeNanos - windowStartNs
            if (elapsed >= 500_000_000L) {
                liveFps = ((frameCount * 1_000_000_000.0) / elapsed).toInt().coerceIn(1, 144)
                frameCount = 0
                windowStartNs = frameTimeNanos
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        repo = GameTurboPreferencesRepository(applicationContext)
        hardware = SystemHardwareController(applicationContext)
        overlayPerfController = GamingOverlayPerfController(hardware)
        storageCleaner = StoragePressureCleaner(applicationContext, hardware)
        networkMonitor = NetworkGateMonitor(applicationContext)
        serviceScope.launch {
            storageHealthFlow.value = storageCleaner.inspectHealth()
        }

        createNotificationChannel()
        val notification = buildNotification()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }

        if (!Settings.canDrawOverlays(this) || networkMonitor?.refreshNow() != true) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf()
            return
        }

        if (!attachOverlayWindows()) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf()
            return
        }
        Choreographer.getInstance().postFrameCallback(frameCallback)
        startTelemetryUpdates()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP ||
            !Settings.canDrawOverlays(this) ||
            networkMonitor?.refreshNow() != true
        ) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf()
            return START_NOT_STICKY
        }
        return START_NOT_STICKY
    }

    private fun startTelemetryUpdates() {
        telemetryJob?.cancel()
        telemetryJob = serviceScope.launch {
            val apps = hardware.loadLaunchableApps()
            knownPackages = apps.map { it.packageName }
            appLabelsByPackage = apps.associate { it.packageName to it.appName }
            val (_, supportedRates) = hardware.readDisplayRefreshInfo()
            launch {
                networkMonitor?.isConnected?.collect { online ->
                    if (!online) stopSelf()
                }
            }
            launch {
                repo.settingsFlow.collect { s ->
                    latestSettings = s
                    val currentTelemetry = telemetryFlow.value
                    hardware.performanceEngine.applyProfile(
                        settings = s,
                        supportedRates = supportedRates,
                        isInGameLaunch = true,
                        batteryPercent = currentTelemetry.batteryPercent,
                        isCharging = currentTelemetry.isCharging
                    )
                    hardware.performanceEngine.setClockGuardWakeLock(s.adpfContinuousGuardEnabled)
                    val targetVoteHz = maxOf(
                        hardware.performanceEngine.computeEffectiveTargetFps(s, supportedRates),
                        s.systemRefreshTargetHz
                    )
                    hardware.performanceEngine.applySurfaceFrameRateVote(
                        surface = surfaceAnchorView?.holder?.surface,
                        targetHz = targetVoteHz,
                        enabled = s.overlaySurfaceVoteEnabled
                    )
                    refreshLockStateFlow.value = hardware.refreshRateGuard.inspectSystemRefreshState(
                        lockEnabled = s.systemRefreshLockEnabled || systemRefreshLockedByService,
                        targetHz = s.systemRefreshTargetHz
                    )
                    val hudSyncKey = buildPerfWindowSignature(s)
                    if (hudSyncKey != lastHudSyncKey) {
                        lastHudSyncKey = hudSyncKey
                        hudPassThroughParams?.let { hp ->
                            hardware.performanceEngine.applyToOverlayWindowParams(hp, s, supportedRates, hudPassThroughView)
                            hudPassThroughView?.let { hv -> runCatching { windowManager.updateViewLayout(hv, hp) } }
                        }
                    }
                    syncModeBOverlayWindows()
                }
            }
            while (true) {
                if (powerManager?.isInteractive == false) {
                    delay(2500L)
                    continue
                }
                if (choreographerPausedForScreenOff) {
                    choreographerPausedForScreenOff = false
                    Choreographer.getInstance().postFrameCallback(frameCallback)
                }
                val settings = latestSettings
                val prevPing = telemetryFlow.value.pingMs
                val prevJitter = telemetryFlow.value.pingJitterMs
                val fps = liveFps
                val frameMs = liveFrameMs
                val snapshot = withContext(Dispatchers.Default) {
                    hardware.readHardwareTelemetry(
                        cpuMode = settings.cpuMode,
                        lastPingMs = prevPing,
                        lastJitterMs = prevJitter,
                        actualFps = fps,
                        frameTimeMs = frameMs
                    )
                }
                telemetryFlow.value = snapshot
                brightnessFlow.value = hardware.getBrightnessFraction()
                volumeFlow.value = hardware.getVolumeFraction()
                if (stopwatchRunningFlow.value) {
                    stopwatchSecFlow.value += 1L
                }
                overlayPerfController.refreshDiagnostics(
                    settings = settings,
                    telemetry = snapshot,
                    perfStatus = hardware.performanceEngine.status.value
                )

                if (settings.cpuMode == CpuMode.MAX_PERFORMANCE &&
                    System.currentTimeMillis() > settings.turboTimeExpiresAtMs
                ) {
                    hardware.performanceEngine.setClockGuardWakeLock(false)
                    repo.updateSettings { cur ->
                        if (cur.cpuMode == CpuMode.MAX_PERFORMANCE) cur.copy(cpuMode = CpuMode.ACCELERATION) else cur
                    }
                    showTransientStatus("Turbo Time ended — switched to Performance")
                }

                if (settings.autoPerformanceOptimization) {
                    val decision = hardware.performanceEngine.evaluateAutoPerformance(
                        batteryPercent = snapshot.batteryPercent,
                        isCharging = snapshot.isCharging
                    )
                    if (settings.cpuMode != decision.recommendedCpuMode ||
                        settings.sustainedPerformanceMode != decision.recommendSustained
                    ) {
                        repo.updateSettings { cur ->
                            if (!cur.autoPerformanceOptimization) cur
                            else cur.copy(
                                cpuMode = decision.recommendedCpuMode,
                                sustainedPerformanceMode = decision.recommendSustained
                            )
                        }
                    }
                }

                val fgPkg = hardware.getForegroundPackageName()
                if (fgPkg != null && fgPkg !in settings.addedGamePackages && fgPkg != packageName) {
                    lastAutoDetectedGamePkg = null
                    if (systemRefreshLockedByService && !settings.systemRefreshLockEnabled) {
                        val restored = hardware.refreshRateGuard.restoreSystemRefreshLock(settings.systemRefreshRestoreSnapshot)
                        refreshLockStateFlow.value = restored
                        systemRefreshLockedByService = false
                        repo.updateSettings { it.copy(systemRefreshRestoreSnapshot = "") }
                    }
                } else if (fgPkg != null && fgPkg in settings.addedGamePackages) {
                    activeGamePkgForAssistant = fgPkg
                }
                val triggeredGame = SystemHardwareController.evaluateForegroundGameTrigger(
                    foregroundPkg = fgPkg,
                    lastDetectedPkg = lastAutoDetectedGamePkg,
                    settings = settings,
                    ownPackage = packageName
                )
                if (triggeredGame != null) {
                    lastAutoDetectedGamePkg = triggeredGame
                    activeGamePkgForAssistant = triggeredGame
                    if (settings.autoDndOnEnter || settings.dndMode) {
                        if (hardware.setDoNotDisturb(true)) {
                            turboAppliedDnd = true
                        }
                    }
                    if (settings.muteNotificationsInGame || settings.notificationMuteMode) {
                        hardware.audioEnhancer.setNotificationMuted(true)
                        turboMutedNotifications = true
                    }
                    if ((settings.systemRefreshLockEnabled || settings.systemRefreshLockAutoOnGame) &&
                        (hardware.refreshRateGuard.hasWriteSecureSettings() || Settings.System.canWrite(this@GameOverlayService))
                    ) {
                        val (snap, lockState) = hardware.refreshRateGuard.applySystemRefreshLock(
                            requestedHz = settings.systemRefreshTargetHz,
                            supportedRates = supportedRates,
                            existingSnapshotJson = settings.systemRefreshRestoreSnapshot
                        )
                        refreshLockStateFlow.value = lockState
                        if (lockState.isLocked) {
                            systemRefreshLockedByService = true
                            if (snap != settings.systemRefreshRestoreSnapshot) {
                                repo.updateSettings { it.copy(systemRefreshRestoreSnapshot = snap) }
                            }
                        }
                    }
                    hardware.performanceEngine.applyProfile(
                        settings = settings,
                        supportedRates = supportedRates,
                        isInGameLaunch = true,
                        batteryPercent = snapshot.batteryPercent,
                        isCharging = snapshot.isCharging
                    )
                    if (settings.preventMemoryLeaks || settings.smartBackgroundControl) {
                        hardware.performRealMemoryBoost(
                            protectedPackages = settings.addedGamePackages + triggeredGame,
                            allKnownPackages = knownPackages,
                            backgroundLimitIndex = settings.backgroundLimitIndex,
                            cacheLimitIndex = settings.cacheLimitIndex
                        )
                    }
                }

                delay(1200L)
            }
        }
    }

    private fun refreshViewportDimensions() {
        val (w, h) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = windowManager.currentWindowMetrics.bounds
            b.width() to b.height()
        } else {
            val dm = resources.displayMetrics
            dm.widthPixels to dm.heightPixels
        }
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        overlayViewportWidthPx = w
        overlayViewportHeightPx = h
        isWideLandscapeOverlay = (w / density) >= 500f
    }

    private fun attachOverlayWindows(): Boolean {
        if (!Settings.canDrawOverlays(this)) return false
        refreshViewportDimensions()
        val owner = ServiceLifecycleOwner()
        owner.performRestore()
        owner.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        owner.handleLifecycleEvent(Lifecycle.Event.ON_START)
        owner.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        lifecycleOwner = owner

        // 1. Non-touchable persistent HUD window (Crosshair, ScreenColor tint, Active Info, Stopwatch)
        val hudContainer = FrameLayout(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
        }
        val anchorSurface = SurfaceView(this).apply {
            setZOrderOnTop(false)
            holder.setFormat(PixelFormat.TRANSLUCENT)
            holder.addCallback(object : SurfaceHolder.Callback {
                override fun surfaceCreated(holder: SurfaceHolder) {
                    val (_, supportedRates) = hardware.readDisplayRefreshInfo()
                    val targetVoteHz = maxOf(
                        hardware.performanceEngine.computeEffectiveTargetFps(latestSettings, supportedRates),
                        latestSettings.systemRefreshTargetHz
                    )
                    hardware.performanceEngine.applySurfaceFrameRateVote(
                        surface = holder.surface,
                        targetHz = targetVoteHz,
                        enabled = latestSettings.overlaySurfaceVoteEnabled
                    )
                }

                override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                    val (_, supportedRates) = hardware.readDisplayRefreshInfo()
                    val targetVoteHz = maxOf(
                        hardware.performanceEngine.computeEffectiveTargetFps(latestSettings, supportedRates),
                        latestSettings.systemRefreshTargetHz
                    )
                    hardware.performanceEngine.applySurfaceFrameRateVote(
                        surface = holder.surface,
                        targetHz = targetVoteHz,
                        enabled = latestSettings.overlaySurfaceVoteEnabled
                    )
                }

                override fun surfaceDestroyed(holder: SurfaceHolder) = Unit
            })
        }
        surfaceAnchorView = anchorSurface
        hudContainer.addView(anchorSurface, FrameLayout.LayoutParams(1, 1))

        val hudView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                val settings by repo.settingsFlow.collectAsState(initial = GameTurboSettings())
                val telemetry by telemetryFlow.collectAsState()
                val stopwatchSec by stopwatchSecFlow.collectAsState()
                val stopwatchRunning by stopwatchRunningFlow.collectAsState()

                TurboGameXTheme(wallpaperTheme = settings.wallpaperTheme) {
                    PersistentHudPassThroughLayer(
                        isExpanded = isExpanded,
                        settings = settings,
                        telemetry = telemetry,
                        stopwatchSeconds = stopwatchSec,
                        isStopwatchRunning = stopwatchRunning
                    )
                }
            }
        }
        hudContainer.addView(
            hudView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        hudPassThroughView = hudContainer
        val hudParams = createHudPassThroughParams()
        val (_, initialRates) = hardware.readDisplayRefreshInfo()
        hardware.performanceEngine.applyToOverlayWindowParams(hudParams, latestSettings, initialRates, hudContainer)
        hudPassThroughParams = hudParams
        val hudAdded = runCatching { windowManager.addView(hudContainer, hudParams) }.isSuccess
        if (!hudAdded) {
            surfaceAnchorView = null
            hudPassThroughView = null
            return false
        }

        // 2. Interactive Handle / Radial Wheel / Modal Sheets / AFK Dimmer
        val ctrlView = ComposeView(this).apply {
            isFocusableInTouchMode = true
            setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    when {
                        activeSheet != ModeBActiveSheet.NONE -> {
                            activeSheet = ModeBActiveSheet.NONE
                            syncModeBOverlayWindows()
                            true
                        }
                        isRadialWheelOpen -> {
                            toggleRadialWheel(false, latestSettings.controlPanelLayout)
                            true
                        }
                        isExpanded -> {
                            toggleExpanded(false, latestSettings.controlPanelLayout)
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                val settings by repo.settingsFlow.collectAsState(initial = GameTurboSettings())
                val telemetry by telemetryFlow.collectAsState()
                val perfStatus by hardware.performanceEngine.status.collectAsState()
                val overlayPerfState by overlayPerfController.uiState.collectAsState()
                val audioFxStatus by audioFxStatusFlow.collectAsState()
                val refreshLockState by refreshLockStateFlow.collectAsState()
                val ownAppInForeground by TurboGameApplication.isForegroundAppFlow.collectAsState()
                val showServiceDimmer = settings.afkDimmerActive && !ownAppInForeground

                LaunchedEffect(
                    showServiceDimmer,
                    settings.controlPanelLayout,
                    settings.gamePanelStyle,
                    settings.keyMapTriggerVisible,
                    isRadialWheelOpen,
                    isExpanded,
                    activeSheet,
                    hasDockChildModal,
                    isWideLandscapeOverlay
                ) {
                    syncModeBOverlayWindows()
                }

                TurboGameXTheme(wallpaperTheme = settings.wallpaperTheme) {
                    val callbacks = createCallbacks(settings)
                    if (showServiceDimmer) {
                        AfkDimmerOverlay(
                            visible = true,
                            telemetry = telemetry,
                            settings = settings,
                            onUnlock = {
                                serviceScope.launch { repo.updateSettings { it.copy(afkDimmerActive = false) } }
                            }
                        )
                    } else if (isExpanded && activeSheet != ModeBActiveSheet.NONE) {
                        val activePkg = activeGamePkgForAssistant ?: settings.selectedGamePackage
                        val activeLabel = activePkg?.let { appLabelsByPackage[it] }
                        when (activeSheet) {
                            ModeBActiveSheet.AUDIO_PRO -> ModeBAudioProSheet(
                                settings = settings,
                                audioFxStatus = audioFxStatus,
                                callbacks = callbacks,
                                onDismiss = {
                                    activeSheet = ModeBActiveSheet.NONE
                                    syncModeBOverlayWindows()
                                }
                            )
                            ModeBActiveSheet.COLOR_FX -> ModeBColorFxSheet(
                                settings = settings,
                                callbacks = callbacks,
                                onDismiss = {
                                    activeSheet = ModeBActiveSheet.NONE
                                    syncModeBOverlayWindows()
                                }
                            )
                            ModeBActiveSheet.NO_CALLS_DND -> ModeBNoCallsSheet(
                                settings = settings,
                                callbacks = callbacks,
                                onDismiss = {
                                    activeSheet = ModeBActiveSheet.NONE
                                    syncModeBOverlayWindows()
                                }
                            )
                            ModeBActiveSheet.FIX_120HZ -> Overlay120HzAssistantSheet(
                                visible = true,
                                settings = settings,
                                telemetry = telemetry,
                                performanceStatus = perfStatus,
                                refreshLockState = refreshLockState,
                                activeGamePackage = activePkg,
                                activeGameLabel = activeLabel,
                                accentColor = ModeBColors.PrimaryRed,
                                onToggleSystemRefreshLock = callbacks.onToggleSystemRefreshLock,
                                onToggleOverlaySurfaceVote = callbacks.onToggleOverlaySurfaceVote,
                                onToggleAdpfContinuousGuard = callbacks.onToggleAdpfContinuousGuard,
                                onToggleChecklistStep = callbacks.onToggleGameChecklistStep,
                                onOpenXiaomiRefreshSettings = callbacks.onOpenXiaomiRefreshSettings,
                                onOpenGameBatterySettings = callbacks.onOpenGameBatterySettings,
                                onDismiss = {
                                    activeSheet = ModeBActiveSheet.NONE
                                    syncModeBOverlayWindows()
                                }
                            )
                            ModeBActiveSheet.NONE -> Unit
                        }
                    } else if (isRadialWheelOpen) {
                        RadialWeaponWheelOverlay(
                            settings = settings,
                            telemetry = telemetry,
                            isCoolingActive = overlayPerfState.xCoolingEngineActive,
                            accentColor = ElectricCyan,
                            onSectorClick = { sector ->
                                when (sector) {
                                    RadialWheelSector.BOOST -> callbacks.onBoostRam()
                                    RadialWheelSector.COOLING -> (callbacks.onOneTapCooling ?: callbacks.onApplyCoolingPrep).invoke()
                                    RadialWheelSector.FPS -> callbacks.onCycleFrameRate()
                                    RadialWheelSector.CROSSHAIR -> callbacks.onCycleCrosshair()
                                    RadialWheelSector.CAPTURE -> callbacks.onScreenshotInfo()
                                    RadialWheelSector.TURBO_X -> callbacks.onToggleTurboX()
                                }
                                toggleRadialWheel(false, settings.controlPanelLayout)
                            },
                            onOpenFullPanel = {
                                isRadialWheelOpen = false
                                toggleExpanded(true, settings.controlPanelLayout)
                            },
                            onDismiss = {
                                toggleRadialWheel(false, settings.controlPanelLayout)
                            }
                        )
                    } else if (isExpanded && settings.gamePanelStyle != GamePanelStyle.GAMESPACE_COCKPIT) {
                        val brightness by brightnessFlow.collectAsState()
                        val volume by volumeFlow.collectAsState()
                        val stopwatchSec by stopwatchSecFlow.collectAsState()
                        val stopwatchRunning by stopwatchRunningFlow.collectAsState()
                        val statusMsg by statusMsgFlow.collectAsState()
                        val storageHealth by storageHealthFlow.collectAsState()
                        val activePkg = activeGamePkgForAssistant ?: settings.selectedGamePackage
                        val activeLabel = activePkg?.let { appLabelsByPackage[it] }
                        GamePanelOverlayContent(
                            settings = settings,
                            telemetry = telemetry,
                            brightnessFraction = brightness,
                            volumeFraction = volume,
                            autoBrightness = hardware.isAutoBrightnessEnabled(),
                            autoRotate = hardware.isAutoRotateEnabled(),
                            stopwatchSeconds = stopwatchSec,
                            isStopwatchRunning = stopwatchRunning,
                            statusMessage = statusMsg,
                            callbacks = callbacks,
                            performanceStatus = perfStatus,
                            overlayPerfState = overlayPerfState,
                            audioFxStatus = audioFxStatus,
                            storageHealth = storageHealth,
                            refreshLockState = refreshLockState,
                            activeGamePackage = activePkg,
                            activeGameLabel = activeLabel,
                            compactWindowMode = true,
                            forceWideLandscape = isWideLandscapeOverlay,
                            onModalVisibilityChanged = { hasDockChildModal = it }
                        )
                    } else if (!isExpanded) {
                        SmartFloatingTriggerPill(
                            style = settings.floatingPillStyle,
                            layout = settings.controlPanelLayout,
                            telemetry = telemetry,
                            settings = settings,
                            accentColor = ElectricCyan,
                            onPrimaryTap = {
                                if (settings.radialOverlayWheelEnabled) {
                                    toggleRadialWheel(true, settings.controlPanelLayout)
                                } else {
                                    toggleExpanded(true, settings.controlPanelLayout)
                                }
                            },
                            onOpenFullPanel = { toggleExpanded(true, settings.controlPanelLayout) },
                            onDrag = { dx, dy -> dragHandleBy(dx, dy) }
                        )
                    }
                }
            }
        }
        controlView = ctrlView
        val params = createControlParams(expanded = false, layout = latestSettings.controlPanelLayout).apply {
            x = lastCollapsedX
            y = lastCollapsedY
        }
        val (_, supportedRates) = hardware.readDisplayRefreshInfo()
        hardware.performanceEngine.applyToOverlayWindowParams(params, latestSettings, supportedRates, ctrlView)
        controlLayoutParams = params
        if (!runCatching { windowManager.addView(ctrlView, params) }.isSuccess) {
            controlView = null
            runCatching { windowManager.removeView(hudContainer) }
            surfaceAnchorView = null
            hudPassThroughView = null
            hudPassThroughParams = null
            return false
        }

        lastHudSyncKey = buildPerfWindowSignature(latestSettings)
        val initialSyncKey = buildOverlaySyncKey(latestSettings)
        if (initialSyncKey.showModalOnControl || initialSyncKey.showModeBSplit) {
            syncModeBOverlayWindows()
        } else {
            lastOverlaySyncKey = initialSyncKey
        }
        return true
    }

    private fun buildPerfWindowSignature(settings: GameTurboSettings): String = listOf(
        settings.cpuMode.name,
        settings.frameRateTarget,
        settings.highFpsModeEnabled,
        settings.highFpsTargetHz,
        settings.fps60StableEnabled,
        settings.fpsOptimizationTarget,
        settings.displayResolutionOpt,
        settings.preferredDisplayModeId,
        settings.forceGpuOpenGl,
        settings.enableSkiaVulkan,
        settings.increaseGpuPerformance,
        settings.highPerfFpsControl,
        settings.optimizeFramePacing,
        settings.overlaySurfaceVoteEnabled,
        settings.enhanceTouchSensitivity,
        settings.reduceTouchLatency
    ).joinToString("|")

    private fun buildOverlaySyncKey(settings: GameTurboSettings): OverlayWindowSyncKey {
        val ownAppInForeground = TurboGameApplication.isForegroundAppFlow.value
        val showServiceDimmer = settings.afkDimmerActive && !ownAppInForeground
        val isModeBCockpit = settings.gamePanelStyle == GamePanelStyle.GAMESPACE_COCKPIT
        val needsFullWindowModal = showServiceDimmer ||
            isRadialWheelOpen ||
            (isExpanded && (activeSheet != ModeBActiveSheet.NONE || hasDockChildModal || settings.keyMapTriggerVisible))
        val compactBottomDock = isExpanded && !isModeBCockpit && !needsFullWindowModal
        val showModalOnControl = needsFullWindowModal || compactBottomDock
        val showModeBSplit = isExpanded && !showModalOnControl && isModeBCockpit
        val screenW = overlayViewportWidthPx.coerceAtLeast(resources.displayMetrics.widthPixels).coerceAtLeast(320)
        return OverlayWindowSyncKey(
            showModalOnControl = showModalOnControl,
            compactBottomDock = compactBottomDock,
            showModeBSplit = showModeBSplit,
            isWideLandscape = isWideLandscapeOverlay,
            screenWidthPx = screenW,
            layout = settings.controlPanelLayout,
            panelStyle = settings.gamePanelStyle,
            perfSignature = buildPerfWindowSignature(settings)
        )
    }

    private fun buildLeftWingView(owner: ServiceLifecycleOwner): ComposeView = ComposeView(this).apply {
        setViewTreeLifecycleOwner(owner)
        setViewTreeViewModelStoreOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setContent {
            val settings by repo.settingsFlow.collectAsState(initial = GameTurboSettings())
            val telemetry by telemetryFlow.collectAsState()
            val brightness by brightnessFlow.collectAsState()
            val reactorPulse = rememberServiceReactorPulse(settings.lowRamOverlayMode)
            TurboGameXTheme(wallpaperTheme = settings.wallpaperTheme) {
                val callbacks = createCallbacks(settings)
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                    ModeBLeftTuningPanel(
                        settings = settings,
                        telemetry = telemetry,
                        brightnessFraction = brightness,
                        reactorPulse = reactorPulse,
                        leftTab = leftTab,
                        onSelectLeftTab = { leftTab = it },
                        callbacks = callbacks,
                        useBevelShape = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    private fun buildRightWingView(owner: ServiceLifecycleOwner): ComposeView = ComposeView(this).apply {
        setViewTreeLifecycleOwner(owner)
        setViewTreeViewModelStoreOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setContent {
            val settings by repo.settingsFlow.collectAsState(initial = GameTurboSettings())
            val telemetry by telemetryFlow.collectAsState()
            val volume by volumeFlow.collectAsState()
            val stopwatchSec by stopwatchSecFlow.collectAsState()
            val stopwatchRunning by stopwatchRunningFlow.collectAsState()
            val overlayPerfState by overlayPerfController.uiState.collectAsState()
            val reactorPulse = rememberServiceReactorPulse(settings.lowRamOverlayMode)
            TurboGameXTheme(wallpaperTheme = settings.wallpaperTheme) {
                val callbacks = createCallbacks(settings)
                Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                    ModeBRightQuickPanel(
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        volumeFraction = volume,
                        stopwatchSeconds = stopwatchSec,
                        isStopwatchRunning = stopwatchRunning,
                        reactorPulse = reactorPulse,
                        callbacks = callbacks,
                        onOpenAudioProSheet = {
                            activeSheet = ModeBActiveSheet.AUDIO_PRO
                            syncModeBOverlayWindows()
                        },
                        onOpenColorFxSheet = {
                            activeSheet = ModeBActiveSheet.COLOR_FX
                            syncModeBOverlayWindows()
                        },
                        onOpenNoCallsNotice = {
                            activeSheet = ModeBActiveSheet.NO_CALLS_DND
                            syncModeBOverlayWindows()
                        },
                        onOpen120HzAssistant = {
                            activeSheet = ModeBActiveSheet.FIX_120HZ
                            syncModeBOverlayWindows()
                        },
                        useBevelShape = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    private fun buildTopStatusView(owner: ServiceLifecycleOwner): ComposeView = ComposeView(this).apply {
        setViewTreeLifecycleOwner(owner)
        setViewTreeViewModelStoreOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setContent {
            val settings by repo.settingsFlow.collectAsState(initial = GameTurboSettings())
            val telemetry by telemetryFlow.collectAsState()
            val overlayPerfState by overlayPerfController.uiState.collectAsState()
            TurboGameXTheme(wallpaperTheme = settings.wallpaperTheme) {
                val callbacks = createCallbacks(settings)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModeBTopStatusStrip(settings = settings, telemetry = telemetry)
                    if (settings.edgeMistouchGuard) {
                        ModeBTouchLockBadge(
                            onUnlock = { callbacks.onToggleEdgeMistouchGuard(false) }
                        )
                    }
                }
            }
        }
    }

    private fun buildBottomStatusView(owner: ServiceLifecycleOwner): ComposeView = ComposeView(this).apply {
        setViewTreeLifecycleOwner(owner)
        setViewTreeViewModelStoreOwner(owner)
        setViewTreeSavedStateRegistryOwner(owner)
        setContent {
            val settings by repo.settingsFlow.collectAsState(initial = GameTurboSettings())
            val telemetry by telemetryFlow.collectAsState()
            val brightness by brightnessFlow.collectAsState()
            val volume by volumeFlow.collectAsState()
            val stopwatchSec by stopwatchSecFlow.collectAsState()
            val stopwatchRunning by stopwatchRunningFlow.collectAsState()
            val statusMsg by statusMsgFlow.collectAsState()
            val overlayPerfState by overlayPerfController.uiState.collectAsState()
            val reactorPulse = rememberServiceReactorPulse(settings.lowRamOverlayMode)
            val activePkg = activeGamePkgForAssistant ?: settings.selectedGamePackage
            TurboGameXTheme(wallpaperTheme = settings.wallpaperTheme) {
                val callbacks = createCallbacks(settings)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isWideLandscapeOverlay) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ModeBColors.PanelBackground)
                                .border(1.2.dp, ModeBColors.PrimaryRed, RoundedCornerShape(14.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Left • Tuning", "Right • Quick Controls").forEachIndexed { idx, title ->
                                    val selected = compactSideTab == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(if (selected) ModeBColors.PrimaryRed else ModeBColors.CardBackground)
                                            .clickable { compactSideTab = idx }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = ModeBColors.TextPrimary
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                if (compactSideTab == 0) {
                                    ModeBLeftTuningPanel(
                                        settings = settings,
                                        telemetry = telemetry,
                                        brightnessFraction = brightness,
                                        reactorPulse = reactorPulse,
                                        leftTab = leftTab,
                                        onSelectLeftTab = { leftTab = it },
                                        callbacks = callbacks,
                                        useBevelShape = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    ModeBRightQuickPanel(
                                        settings = settings,
                                        telemetry = telemetry,
                                        overlayPerfState = overlayPerfState,
                                        volumeFraction = volume,
                                        stopwatchSeconds = stopwatchSec,
                                        isStopwatchRunning = stopwatchRunning,
                                        reactorPulse = reactorPulse,
                                        callbacks = callbacks,
                                        onOpenAudioProSheet = {
                                            activeSheet = ModeBActiveSheet.AUDIO_PRO
                                            syncModeBOverlayWindows()
                                        },
                                        onOpenColorFxSheet = {
                                            activeSheet = ModeBActiveSheet.COLOR_FX
                                            syncModeBOverlayWindows()
                                        },
                                        onOpenNoCallsNotice = {
                                            activeSheet = ModeBActiveSheet.NO_CALLS_DND
                                            syncModeBOverlayWindows()
                                        },
                                        onOpen120HzAssistant = {
                                            activeSheet = ModeBActiveSheet.FIX_120HZ
                                            syncModeBOverlayWindows()
                                        },
                                        useBevelShape = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    ModeBBottomStatusArea(
                        settings = settings,
                        telemetry = telemetry,
                        brightnessFraction = brightness,
                        volumeFraction = volume,
                        autoBrightness = hardware.isAutoBrightnessEnabled(),
                        stopwatchSeconds = stopwatchSec,
                        isStopwatchRunning = stopwatchRunning,
                        statusMessage = statusMsg,
                        activeGamePackage = activePkg,
                        callbacks = callbacks
                    )
                }
            }
        }
    }

    private fun detachOverlayView(view: View?) {
        if (view == null) return
        runCatching { windowManager.removeViewImmediate(view) }
            .onFailure { runCatching { windowManager.removeView(view) } }
    }

    private fun syncSplitWindow(
        active: Boolean,
        existingView: ComposeView?,
        createView: () -> ComposeView,
        buildParams: () -> WindowManager.LayoutParams,
        assignView: (ComposeView?) -> Unit,
        assignParams: (WindowManager.LayoutParams?) -> Unit
    ) {
        if (active) {
            val lp = buildParams()
            if (existingView == null) {
                val created = createView()
                val added = runCatching { windowManager.addView(created, lp) }.isSuccess
                if (added) {
                    assignView(created)
                    assignParams(lp)
                }
            } else {
                assignParams(lp)
                runCatching { windowManager.updateViewLayout(existingView, lp) }
            }
        } else if (existingView != null) {
            detachOverlayView(existingView)
            assignView(null)
            assignParams(null)
        }
    }

    private fun syncModeBOverlayWindows() {
        val syncKey = buildOverlaySyncKey(latestSettings)
        if (syncKey == lastOverlaySyncKey) return
        lastOverlaySyncKey = syncKey

        val (_, supportedRates) = hardware.readDisplayRefreshInfo()
        val screenW = syncKey.screenWidthPx
        val owner = lifecycleOwner

        controlView?.let { cv ->
            when {
                syncKey.showModalOnControl -> {
                    cv.visibility = View.VISIBLE
                    val cp = createControlParams(
                        expanded = true,
                        layout = syncKey.layout,
                        compactBottomDock = syncKey.compactBottomDock
                    )
                    hardware.performanceEngine.applyToOverlayWindowParams(cp, latestSettings, supportedRates, cv)
                    controlLayoutParams = cp
                    runCatching { windowManager.updateViewLayout(cv, cp) }
                }
                syncKey.showModeBSplit -> {
                    // Keep a 1x1 transparent non-touchable window instead of 0x0 View.GONE to avoid SurfaceSyncGroup 1000ms stalls.
                    cv.visibility = View.VISIBLE
                    val hp = createHiddenPassThroughParams()
                    controlLayoutParams = hp
                    runCatching { windowManager.updateViewLayout(cv, hp) }
                }
                else -> {
                    cv.visibility = View.VISIBLE
                    val cp = createControlParams(expanded = false, layout = syncKey.layout).apply {
                        x = lastCollapsedX
                        y = lastCollapsedY
                    }
                    hardware.performanceEngine.applyToOverlayWindowParams(cp, latestSettings, supportedRates, cv)
                    controlLayoutParams = cp
                    runCatching { windowManager.updateViewLayout(cv, cp) }
                }
            }
        }

        if (owner == null) return

        val showWings = syncKey.showModeBSplit && syncKey.isWideLandscape
        syncSplitWindow(
            active = showWings,
            existingView = leftWingView,
            createView = { buildLeftWingView(owner) },
            buildParams = {
                createWingParams(
                    widthPx = (screenW * 0.26f).roundToInt().coerceAtLeast(1),
                    gravity = Gravity.START or Gravity.TOP
                ).also { lp ->
                    hardware.performanceEngine.applyToOverlayWindowParams(lp, latestSettings, supportedRates, leftWingView)
                }
            },
            assignView = { leftWingView = it },
            assignParams = { leftWingParams = it }
        )

        syncSplitWindow(
            active = showWings,
            existingView = rightWingView,
            createView = { buildRightWingView(owner) },
            buildParams = {
                createWingParams(
                    widthPx = (screenW * 0.26f).roundToInt().coerceAtLeast(1),
                    gravity = Gravity.END or Gravity.TOP
                ).also { rp ->
                    hardware.performanceEngine.applyToOverlayWindowParams(rp, latestSettings, supportedRates, rightWingView)
                }
            },
            assignView = { rightWingView = it },
            assignParams = { rightWingParams = it }
        )

        syncSplitWindow(
            active = syncKey.showModeBSplit,
            existingView = topStatusView,
            createView = { buildTopStatusView(owner) },
            buildParams = {
                createCenterBarParams(
                    widthPx = (screenW * (if (syncKey.isWideLandscape) 0.44f else 0.94f)).roundToInt().coerceAtLeast(1),
                    gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                ).also { tp ->
                    hardware.performanceEngine.applyToOverlayWindowParams(tp, latestSettings, supportedRates, topStatusView)
                }
            },
            assignView = { topStatusView = it },
            assignParams = { topStatusParams = it }
        )

        syncSplitWindow(
            active = syncKey.showModeBSplit,
            existingView = bottomStatusView,
            createView = { buildBottomStatusView(owner) },
            buildParams = {
                createCenterBarParams(
                    widthPx = (screenW * (if (syncKey.isWideLandscape) 0.44f else 0.96f)).roundToInt().coerceAtLeast(1),
                    gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                ).also { bp ->
                    hardware.performanceEngine.applyToOverlayWindowParams(bp, latestSettings, supportedRates, bottomStatusView)
                }
            },
            assignView = { bottomStatusView = it },
            assignParams = { bottomStatusParams = it }
        )
    }

    private fun dragHandleBy(dx: Float, dy: Float) {
        val params = controlLayoutParams ?: return
        val view = controlView ?: return
        if (isExpanded || isRadialWheelOpen) return
        val mult = hardware.performanceEngine.computeScrollMultiplier(latestSettings)
        params.x = (params.x + (dx * mult).roundToInt())
        params.y = (params.y + (dy * mult).roundToInt())
        lastCollapsedX = params.x
        lastCollapsedY = params.y
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun toggleRadialWheel(open: Boolean, layout: ControlPanelLayout) {
        isRadialWheelOpen = open
        if (open) {
            isExpanded = false
            hasDockChildModal = false
            activeSheet = ModeBActiveSheet.NONE
        }
        syncModeBOverlayWindows()
        if (open) controlView?.requestFocus()
    }

    private fun toggleExpanded(expand: Boolean, layout: ControlPanelLayout) {
        if (expand) {
            refreshViewportDimensions()
            isRadialWheelOpen = false
        } else {
            hasDockChildModal = false
            activeSheet = ModeBActiveSheet.NONE
        }
        isExpanded = expand
        syncModeBOverlayWindows()
    }

    private fun overlayWindowType(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else {
        @Suppress("DEPRECATION")
        WindowManager.LayoutParams.TYPE_PHONE
    }

    private fun createHudPassThroughParams(): WindowManager.LayoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        overlayWindowType(),
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
        PixelFormat.TRANSLUCENT
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    private fun createHiddenPassThroughParams(): WindowManager.LayoutParams = WindowManager.LayoutParams(
        1,
        1,
        overlayWindowType(),
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        alpha = 0f
    }

    private fun createWingParams(widthPx: Int, gravity: Int): WindowManager.LayoutParams = WindowManager.LayoutParams(
        widthPx,
        WindowManager.LayoutParams.MATCH_PARENT,
        overlayWindowType(),
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply {
        this.gravity = gravity
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    private fun createCenterBarParams(widthPx: Int, gravity: Int): WindowManager.LayoutParams = WindowManager.LayoutParams(
        widthPx,
        WindowManager.LayoutParams.WRAP_CONTENT,
        overlayWindowType(),
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply {
        this.gravity = gravity
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    private fun createControlParams(
        expanded: Boolean,
        layout: ControlPanelLayout,
        compactBottomDock: Boolean = false
    ): WindowManager.LayoutParams {
        return if (expanded && compactBottomDock) {
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        } else if (expanded) {
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        } else {
            val gravity = when (layout) {
                ControlPanelLayout.LEFT_EDGE_SWIPE,
                ControlPanelLayout.LEFT_EDGE_MINIMAL -> Gravity.START or Gravity.CENTER_VERTICAL
                ControlPanelLayout.RIGHT_EDGE_MENU -> Gravity.END or Gravity.CENTER_VERTICAL
                ControlPanelLayout.TOP_G_HANDLE -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            }
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                this.gravity = gravity
            }
        }
    }

    private fun showTransientStatus(msg: String) {
        serviceScope.launch {
            statusMsgFlow.value = msg
            delay(1500L)
            if (statusMsgFlow.value == msg) statusMsgFlow.value = null
        }
    }

    private fun createCallbacks(settings: GameTurboSettings): OverlayCallbacks = OverlayCallbacks(
        onHomeClick = {
            toggleExpanded(false, settings.controlPanelLayout)
            openMainActivity("launcher")
        },
        onSettingsClick = {
            toggleExpanded(false, settings.controlPanelLayout)
            openMainActivity("settings")
        },
        onGamesClick = {
            toggleExpanded(false, settings.controlPanelLayout)
            openMainActivity("add_apps")
        },
        onPowerExitClick = { stopSelf() },
        onMinimizeClick = { toggleExpanded(false, settings.controlPanelLayout) },
        onSelectCpuMode = { mode ->
            if (mode == CpuMode.MAX_PERFORMANCE &&
                System.currentTimeMillis() >= latestSettings.turboTimeExpiresAtMs
            ) {
                hardware.audioEnhancer.pulseHaptic(false)
                showTransientStatus("Max Performance needs Turbo Time — watch Ad in Turbo X")
            } else if (mode == CpuMode.MAX_PERFORMANCE) {
                hardware.audioEnhancer.pulseHaptic(true)
                hardware.performanceEngine.setClockGuardWakeLock(true)
                serviceScope.launch {
                    val maxHz = (telemetryFlow.value.supportedRefreshRates.maxOrNull() ?: 60).coerceIn(60, 144)
                    repo.updateSettings {
                        it.copy(
                            cpuMode = CpuMode.MAX_PERFORMANCE,
                            increaseCpuPerformance = true,
                            increaseGpuPerformance = true,
                            optimizeFramePacing = true,
                            enableAdpfHints = true,
                            adpfContinuousGuardEnabled = true,
                            highPerfFpsControl = true,
                            reduceTouchLatency = true,
                            enhanceTouchSensitivity = true,
                            frameRateTarget = maxOf(it.frameRateTarget, maxHz)
                        )
                    }
                }
                showTransientStatus("Max Performance ACTIVE")
            } else {
                hardware.audioEnhancer.pulseHaptic(false)
                serviceScope.launch { repo.updateSettings { it.copy(cpuMode = mode) } }
                showTransientStatus("CPU: ${mode.label}")
            }
        },
        onCycleFrameRate = {
            hardware.audioEnhancer.pulseHaptic(true)
            val opts = listOf(60, 90, 120, 144)
            val next = opts[(opts.indexOf(settings.frameRateTarget).coerceAtLeast(0) + 1) % opts.size]
            val modes = hardware.performanceEngine.status.value.supportedResolutionModes
            val matchedMode = modes.firstOrNull { abs(it.refreshRateHz - next) <= 3 }
            serviceScope.launch {
                if (next <= 60) {
                    repo.updateSettings { cur ->
                        cur.copy(
                            frameRateTarget = 60,
                            fps60StableEnabled = false,
                            highFpsModeEnabled = false,
                            fpsOptimizationTarget = 60,
                            fpsOptDisplayConsent = true,
                            fpsGameTarget = 0,
                            highPerfFpsControl = false,
                            displayResolutionOpt = matchedMode != null,
                            preferredDisplayModeId = matchedMode?.modeId ?: 0
                        )
                    }
                    showTransientStatus("High FPS: 60Hz (Standard)")
                } else {
                    val highHz = if (next >= 120) 120 else 90
                    repo.updateSettings { cur ->
                        cur.copy(
                            frameRateTarget = next,
                            fpsGameTarget = next,
                            fps60StableEnabled = false,
                            highFpsModeEnabled = true,
                            highFpsTargetHz = highHz,
                            fpsOptimizationTarget = highHz,
                            fpsOptDisplayConsent = true,
                            highPerfFpsControl = true,
                            optimizeFramePacing = true,
                            displayResolutionOpt = matchedMode != null,
                            preferredDisplayModeId = matchedMode?.modeId ?: cur.preferredDisplayModeId
                        )
                    }
                    showTransientStatus("High FPS: ${next}Hz Active")
                }
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
            }
        },
        onBoostRam = {
            hardware.audioEnhancer.pulseHaptic(true)
            serviceScope.launch {
                val res = hardware.performRealMemoryBoost(
                    protectedPackages = settings.addedGamePackages,
                    allKnownPackages = knownPackages,
                    backgroundLimitIndex = settings.backgroundLimitIndex,
                    cacheLimitIndex = settings.cacheLimitIndex
                )
                repo.updateSettings {
                    it.copy(totalBoostCount = it.totalBoostCount + 1, lastFreedMb = res.freedMb)
                }
                showTransientStatus("Freed ${res.freedMb} MB • Trimmed ${res.trimmedPackages} apps")
            }
        },
        onClearCache = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                val freedKb = hardware.clearAppCaches(settings.cacheLimitIndex)
                showTransientStatus("Cleared $freedKb KB cache")
            }
        },
        onPingTest = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                showTransientStatus("Testing ping...")
                val (ping, jitter) = hardware.measurePingWithJitter()
                telemetryFlow.value = telemetryFlow.value.copy(pingMs = ping, pingJitterMs = jitter)
                repo.updateSettings { it.copy(reducePingEnabled = ping != null) }
                showTransientStatus(ping?.let { "Ping: ${it}ms (Jitter ${jitter ?: 0}ms)" } ?: "Offline")
            }
        },
        onToggleStopwatch = {
            hardware.audioEnhancer.pulseHaptic(false)
            stopwatchRunningFlow.value = !stopwatchRunningFlow.value
        },
        onResetStopwatch = {
            stopwatchRunningFlow.value = false
            stopwatchSecFlow.value = 0L
        },
        onToggleActiveInfo = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch { repo.updateSettings { it.copy(activeInfoHud = !it.activeInfoHud) } }
        },
        onToggleTurboX = {
            hardware.audioEnhancer.pulseHaptic(true)
            val next = !settings.turboXMode
            serviceScope.launch {
                repo.updateSettings {
                    it.copy(
                        turboXMode = next,
                        cpuMode = if (next) CpuMode.ACCELERATION else CpuMode.BALANCED,
                        activeInfoHud = if (next) true else it.activeInfoHud
                    )
                }
                if (next) {
                    val res = hardware.performRealMemoryBoost(
                        protectedPackages = settings.addedGamePackages,
                        allKnownPackages = knownPackages,
                        backgroundLimitIndex = settings.backgroundLimitIndex,
                        cacheLimitIndex = settings.cacheLimitIndex
                    )
                    showTransientStatus("Turbo X Engaged • Freed ${res.freedMb} MB")
                } else {
                    showTransientStatus("Turbo X Off")
                }
            }
        },
        onToggleDataPanel = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch { repo.updateSettings { it.copy(dataPanelVisible = !it.dataPanelVisible) } }
        },
        onCycleCrosshair = {
            hardware.audioEnhancer.pulseHaptic(false)
            val entries = CrosshairStyle.entries
            val next = entries[(settings.crosshairStyle.ordinal + 1) % entries.size]
            serviceScope.launch { repo.updateSettings { it.copy(crosshairStyle = next) } }
            showTransientStatus("Crosshair: ${next.label}")
        },
        onCycleScreenColor = {
            hardware.audioEnhancer.pulseHaptic(false)
            val entries = ScreenColorMode.entries
            val next = entries[(settings.screenColorMode.ordinal + 1) % entries.size]
            serviceScope.launch { repo.updateSettings { it.copy(screenColorMode = next) } }
            showTransientStatus("Color: ${next.label}")
        },
        onToggleScreenZoom = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                if (!settings.screenZoomEnabled) {
                    repo.updateSettings { it.copy(screenZoomEnabled = true, zoomScale = 1.5f) }
                    showTransientStatus("Scope Zoom: 1.5x")
                } else if (settings.zoomScale < 2.5f) {
                    val nextScale = if (settings.zoomScale < 1.8f) 2.0f else 3.0f
                    repo.updateSettings { it.copy(zoomScale = nextScale) }
                    showTransientStatus("Scope Zoom: ${nextScale}x")
                } else {
                    repo.updateSettings { it.copy(screenZoomEnabled = false, zoomScale = 2.0f) }
                    showTransientStatus("Scope Zoom Off")
                }
            }
        },
        onToggleBackgroundControl = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                val next = !settings.backgroundControlEnabled
                repo.updateSettings { it.copy(backgroundControlEnabled = next) }
                if (next) {
                    val res = hardware.performRealMemoryBoost(
                        protectedPackages = settings.addedGamePackages,
                        allKnownPackages = knownPackages,
                        backgroundLimitIndex = settings.backgroundLimitIndex,
                        cacheLimitIndex = settings.cacheLimitIndex
                    )
                    showTransientStatus("BG Control: Trimmed ${res.trimmedPackages} apps")
                } else {
                    showTransientStatus("Background Control Paused")
                }
            }
        },
        onToggleEffectSound = {
            hardware.audioEnhancer.pulseHaptic(false)
            val entries = EqPreset.entries
            val nextPreset = entries[(settings.eqPreset.ordinal + 1) % entries.size]
            val enabled = nextPreset != EqPreset.OFF
            val fx = hardware.audioEnhancer.applyMultiBandProfile(
                enabled = enabled,
                preset = nextPreset,
                footstepsBoostDb = settings.footstepsBoostDb,
                limiterEnabled = settings.audioLimiterEnabled
            )
            audioFxStatusFlow.value = fx
            if (enabled) hardware.audioEnhancer.playTacticalTone()
            serviceScope.launch {
                repo.updateSettings { it.copy(effectSoundEnabled = enabled, eqPreset = nextPreset) }
            }
            showTransientStatus("Audio Pro: ${nextPreset.label}")
        },
        onToggleScreenScaling = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                repo.updateSettings { it.copy(screenScalingWide = !it.screenScalingWide) }
                showTransientStatus(if (!settings.screenScalingWide) "Immersive Scaling On" else "Standard Scaling")
            }
        },
        onToggleKeyMap = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch { repo.updateSettings { it.copy(keyMapTriggerVisible = !it.keyMapTriggerVisible) } }
        },
        onBrightnessChange = { f ->
            brightnessFlow.value = f
            if (!hardware.setBrightnessFraction(f)) {
                showTransientStatus("Grant Write Settings for system brightness")
            }
        },
        onVolumeChange = { f ->
            volumeFlow.value = f
            hardware.setVolumeFraction(f)
        },
        onToggleAutoRotate = {
            if (hardware.toggleAutoRotate() == null) {
                showTransientStatus("Grant Write Settings for Auto-Rotate")
            }
        },
        onToggleAutoBrightness = {
            if (hardware.toggleAutoBrightness() == null) {
                showTransientStatus("Grant Write Settings for AutoLight")
            }
        },
        onToggleNoNotifications = {
            val next = !settings.notificationMuteMode
            hardware.audioEnhancer.setNotificationMuted(next)
            turboMutedNotifications = next
            serviceScope.launch { repo.updateSettings { it.copy(notificationMuteMode = next) } }
            showTransientStatus(if (next) "Notifications Muted" else "Notifications Active")
        },
        onToggleDnd = {
            val next = !settings.dndMode
            if (hardware.setDoNotDisturb(next)) {
                turboAppliedDnd = next
                serviceScope.launch { repo.updateSettings { it.copy(dndMode = next) } }
                showTransientStatus(if (next) "DND On" else "DND Off")
            } else {
                showTransientStatus("Grant Do Not Disturb permission first")
            }
        },
        onOpenWifi = {
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.openWifiSettingsPanel()
        },
        onScreenshotInfo = {
            toggleExpanded(false, settings.controlPanelLayout)
            runCatching {
                startActivity(
                    Intent(this, ScreenCaptureActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        },
        onQuickApp = { pkgs, url ->
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.launchQuickShortcut(pkgs, url)
        },
        onToggleCoolingEngine = { enabled ->
            val snap = overlayPerfController.toggleCoolingEngine(
                enable = enabled,
                telemetry = telemetryFlow.value,
                perfStatus = hardware.performanceEngine.status.value
            )
            showTransientStatus(
                if (enabled) "X Cooling Engine: ${snap.batteryTempCelsius}°C (${snap.thermalStatusLabel})"
                else "X Cooling Engine Stopped"
            )
        },
        onApplyCoolingPrep = {
            serviceScope.launch {
                val kb = overlayPerfController.applyManualCoolingAction { t -> repo.updateSettings(t) }
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus("Cool Prep applied • Cleared $kb KB cache")
            }
        },
        onToggleEsportsMode = { enabled ->
            serviceScope.launch {
                val res = overlayPerfController.toggleEsportsMode(
                    enable = enabled,
                    currentSettings = settings,
                    knownPackages = knownPackages,
                    updateSettings = { t -> repo.updateSettings(t) }
                )
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus(
                    if (enabled) "Esports Mode ON • Freed ${res?.freedMb ?: 0} MB"
                    else "Esports Mode OFF • Restored"
                )
            }
        },
        onToggle60FpsStable = { enabled ->
            serviceScope.launch {
                overlayPerfController.toggle60FpsStable(
                    enable = enabled,
                    supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                    updateSettings = { t -> repo.updateSettings(t) }
                )
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus(if (enabled) "60 FPS Stable ON" else "60 FPS Stable OFF")
            }
        },
        onTogglePerformanceBoost = { enabled ->
            serviceScope.launch {
                val msg = overlayPerfController.togglePerformanceBoost(
                    enable = enabled,
                    currentSettings = settings,
                    knownPackages = knownPackages,
                    updateSettings = { t -> repo.updateSettings(t) }
                )
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus(msg)
            }
        },
        onToggleFrameDropProtection = { enabled ->
            serviceScope.launch {
                overlayPerfController.toggleFrameDropProtection(enabled) { t -> repo.updateSettings(t) }
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
            }
        },
        onSnoozeFrameDropWarning = {
            serviceScope.launch {
                overlayPerfController.snoozeFrameDropWarning(10) { t -> repo.updateSettings(t) }
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus("Frame Drop alerts snoozed 10m")
            }
        },
        onApplyFrameDropMitigation = {
            serviceScope.launch {
                overlayPerfController.applyFrameDropMitigation { t -> repo.updateSettings(t) }
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus("Mitigation applied")
            }
        },
        onSelectFpsOptTarget = { targetFps ->
            serviceScope.launch {
                overlayPerfController.selectFpsOptimizationTarget(
                    targetFps = targetFps,
                    consentGranted = settings.fpsOptDisplayConsent,
                    supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                    updateSettings = { t -> repo.updateSettings(t) }
                )
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
            }
        },
        onSetFpsOptDisplayConsent = { consent ->
            serviceScope.launch {
                if (consent && settings.fpsOptimizationTarget > 0) {
                    overlayPerfController.selectFpsOptimizationTarget(
                        targetFps = settings.fpsOptimizationTarget,
                        consentGranted = true,
                        supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                        updateSettings = { t -> repo.updateSettings(t) }
                    )
                } else {
                    repo.updateSettings { it.copy(fpsOptDisplayConsent = consent) }
                }
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
            }
        },
        onConfigureHighFps = { enabled, hz ->
            serviceScope.launch {
                overlayPerfController.configureHighFpsMode(
                    enable = enabled,
                    targetHz = hz,
                    supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                    updateSettings = { t -> repo.updateSettings(t) }
                )
                overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                showTransientStatus(if (enabled) "High FPS ${hz}Hz Preference ON" else "High FPS Mode OFF")
            }
        },
        onOpenDisplaySettings = {
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.performanceEngine.openDisplaySettings()
        },
        onOpenBatterySaverSettings = {
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.performanceEngine.openPowerSaverSettings()
        },
        onOpenSoundSettings = {
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.performanceEngine.openSoundSettings()
        },
        onOpenAppSettings = {
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.performanceEngine.openAppManagementSettings()
        },
        onSelectCrosshairStyle = { style ->
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch { repo.updateSettings { it.copy(crosshairStyle = style) } }
            showTransientStatus("Crosshair: ${style.label}")
        },
        onUpdateCrosshairConfig = { colorIdx, sizeDp, opacity, offX, offY ->
            serviceScope.launch {
                repo.updateSettings { cur ->
                    cur.copy(
                        crosshairColorIndex = (colorIdx ?: cur.crosshairColorIndex).coerceIn(0, CrosshairColorOption.entries.lastIndex),
                        crosshairSizeDp = (sizeDp ?: cur.crosshairSizeDp).coerceIn(32f, 76f),
                        crosshairOpacity = (opacity ?: cur.crosshairOpacity).coerceIn(0.35f, 1f),
                        crosshairOffsetX = (offX ?: cur.crosshairOffsetX).coerceIn(-40, 40),
                        crosshairOffsetY = (offY ?: cur.crosshairOffsetY).coerceIn(-40, 40)
                    )
                }
            }
        },
        onResetCrosshair = {
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                repo.updateSettings {
                    it.copy(
                        crosshairColorIndex = 0,
                        crosshairSizeDp = 48f,
                        crosshairOpacity = 0.92f,
                        crosshairOffsetX = 0,
                        crosshairOffsetY = 0
                    )
                }
            }
            showTransientStatus("Crosshair centered")
        },
        onToggleEdgeMistouchGuard = { enabled ->
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch { repo.updateSettings { it.copy(edgeMistouchGuard = enabled) } }
            showTransientStatus(if (enabled) "Edge Mistouch Guard ON" else "Edge Mistouch Guard OFF")
        },
        onSetAfkDimmerActive = { active ->
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch { repo.updateSettings { it.copy(afkDimmerActive = active) } }
        },
        onApplyAudioPro = { enabled, preset, boostDb, limiterEnabled ->
            val fx = hardware.audioEnhancer.applyMultiBandProfile(
                enabled = enabled,
                preset = preset,
                footstepsBoostDb = boostDb,
                limiterEnabled = limiterEnabled
            )
            audioFxStatusFlow.value = fx
            serviceScope.launch {
                repo.updateSettings {
                    it.copy(
                        effectSoundEnabled = enabled,
                        eqPreset = preset,
                        footstepsBoostDb = boostDb.coerceIn(0f, 8f),
                        audioLimiterEnabled = limiterEnabled
                    )
                }
            }
        },
        onPlayAudioTestTone = {
            hardware.audioEnhancer.pulseHaptic(false)
            hardware.audioEnhancer.playTacticalTone()
        },
        onRefreshStorageHealth = {
            serviceScope.launch { storageHealthFlow.value = storageCleaner.inspectHealth() }
        },
        onRunPreLaunchStorageClean = {
            hardware.audioEnhancer.pulseHaptic(true)
            serviceScope.launch {
                val res = storageCleaner.runPreLaunchClean(
                    protectedPackages = settings.addedGamePackages,
                    allKnownPackages = knownPackages,
                    backgroundLimitIndex = settings.backgroundLimitIndex,
                    cacheLimitIndex = settings.cacheLimitIndex,
                    stepDelayMs = 0L
                )
                res.afterSnapshot?.let { storageHealthFlow.value = it }
                repo.updateSettings {
                    it.copy(
                        lastFreedMb = res.freedRamMb.coerceAtLeast(it.lastFreedMb),
                        lastStorageFreedKb = res.freedStorageKb,
                        lastStorageCleanedAtMs = System.currentTimeMillis()
                    )
                }
                hardware.audioEnhancer.playTacticalTone()
                showTransientStatus("Cleaned ${res.freedStorageKb} KB • +${res.freedRamMb} MB RAM")
            }
        },
        onOneTapCooling = {
            val next = !overlayPerfController.uiState.value.xCoolingEngineActive
            hardware.audioEnhancer.pulseHaptic(next)
            if (next) {
                val snap = overlayPerfController.toggleCoolingEngine(
                    enable = true,
                    telemetry = telemetryFlow.value,
                    perfStatus = hardware.performanceEngine.status.value
                )
                serviceScope.launch {
                    val kb = overlayPerfController.applyManualCoolingAction { t -> repo.updateSettings(t) }
                    overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                    showTransientStatus("Cooling Active • ${snap.batteryTempCelsius}°C • Cleared $kb KB")
                }
            } else {
                overlayPerfController.toggleCoolingEngine(
                    enable = false,
                    telemetry = telemetryFlow.value,
                    perfStatus = hardware.performanceEngine.status.value
                )
                showTransientStatus("X Cooling Engine Stopped")
            }
        },
        onOneTapDropGuard = {
            val next = !settings.frameDropProtectionEnabled
            hardware.audioEnhancer.pulseHaptic(next)
            serviceScope.launch {
                overlayPerfController.toggleFrameDropProtection(next) { t -> repo.updateSettings(t) }
                val risk = overlayPerfController.uiState.value.frameDropRisk.level
                if (next && risk != FrameDropRiskLevel.LOW) {
                    overlayPerfController.applyFrameDropMitigation { t -> repo.updateSettings(t) }
                    overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                    showTransientStatus("Drop Guard ON • Mitigation applied")
                } else {
                    overlayPerfController.refreshDiagnostics(latestSettings, telemetryFlow.value, hardware.performanceEngine.status.value)
                    showTransientStatus(if (next) "Drop Guard ON" else "Drop Guard Paused")
                }
            }
        },
        onOneTapStorageClean = {
            hardware.audioEnhancer.pulseHaptic(true)
            serviceScope.launch {
                val res = storageCleaner.runPreLaunchClean(
                    protectedPackages = settings.addedGamePackages,
                    allKnownPackages = knownPackages,
                    backgroundLimitIndex = settings.backgroundLimitIndex,
                    cacheLimitIndex = settings.cacheLimitIndex,
                    stepDelayMs = 0L
                )
                res.afterSnapshot?.let { storageHealthFlow.value = it }
                repo.updateSettings {
                    it.copy(
                        lastFreedMb = res.freedRamMb.coerceAtLeast(it.lastFreedMb),
                        lastStorageFreedKb = res.freedStorageKb,
                        lastStorageCleanedAtMs = System.currentTimeMillis()
                    )
                }
                hardware.audioEnhancer.playTacticalTone()
                showTransientStatus("Cleaned ${res.freedStorageKb} KB • +${res.freedRamMb} MB RAM")
            }
        },
        onToggleSystemRefreshLock = { enable ->
            hardware.audioEnhancer.pulseHaptic(enable)
            serviceScope.launch {
                val (_, supportedRates) = hardware.readDisplayRefreshInfo()
                if (enable) {
                    val (snap, lockState) = hardware.refreshRateGuard.applySystemRefreshLock(
                        requestedHz = settings.systemRefreshTargetHz,
                        supportedRates = supportedRates,
                        existingSnapshotJson = settings.systemRefreshRestoreSnapshot
                    )
                    refreshLockStateFlow.value = lockState
                    systemRefreshLockedByService = lockState.isLocked
                    repo.updateSettings {
                        it.copy(
                            systemRefreshLockEnabled = lockState.isLocked,
                            systemRefreshRestoreSnapshot = snap
                        )
                    }
                    showTransientStatus(
                        if (lockState.isLocked) "System ${lockState.targetHz}Hz Lock ON"
                        else "Grant ADB WRITE_SECURE_SETTINGS in 120Hz Lab"
                    )
                } else {
                    val restored = hardware.refreshRateGuard.restoreSystemRefreshLock(settings.systemRefreshRestoreSnapshot)
                    refreshLockStateFlow.value = restored
                    systemRefreshLockedByService = false
                    repo.updateSettings {
                        it.copy(
                            systemRefreshLockEnabled = false,
                            systemRefreshRestoreSnapshot = ""
                        )
                    }
                    showTransientStatus("System Refresh Rate Restored")
                }
            }
        },
        onToggleOverlaySurfaceVote = { enable ->
            hardware.audioEnhancer.pulseHaptic(enable)
            serviceScope.launch {
                val (_, supportedRates) = hardware.readDisplayRefreshInfo()
                repo.updateSettings { it.copy(overlaySurfaceVoteEnabled = enable) }
                val res = hardware.performanceEngine.applySurfaceFrameRateVote(
                    surface = surfaceAnchorView?.holder?.surface,
                    targetHz = maxOf(settings.frameRateTarget, settings.systemRefreshTargetHz),
                    enabled = enable
                )
                showTransientStatus(if (enable) res.methodLabel else "Overlay Surface Vote OFF")
            }
        },
        onToggleAdpfContinuousGuard = { enable ->
            hardware.audioEnhancer.pulseHaptic(enable)
            serviceScope.launch {
                repo.updateSettings {
                    it.copy(
                        adpfContinuousGuardEnabled = enable,
                        enableAdpfHints = enable || it.enableAdpfHints
                    )
                }
                hardware.performanceEngine.setClockGuardWakeLock(enable)
                showTransientStatus(if (enable) "ADPF 85ms Clock Guard ON" else "ADPF Clock Guard Standard")
            }
        },
        onToggleGameChecklistStep = { pkg, stepId ->
            hardware.audioEnhancer.pulseHaptic(false)
            serviceScope.launch {
                repo.updateSettings {
                    it.copy(
                        game120HzChecklistJson = RefreshRateGuardEngine.toggleChecklistStep(
                            it.game120HzChecklistJson,
                            pkg,
                            stepId
                        )
                    )
                }
            }
        },
        onOpenXiaomiRefreshSettings = {
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.refreshRateGuard.openXiaomiHighRefreshOrDisplaySettings()
        },
        onOpenGameBatterySettings = { pkg ->
            toggleExpanded(false, settings.controlPanelLayout)
            hardware.refreshRateGuard.openAppBatteryUnrestrictedSettings(pkg)
        }
    )

    private fun openMainActivity(route: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(EXTRA_START_ROUTE, route)
        }
        runCatching { startActivity(intent) }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Turbo X Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active floating Game Turbo HUD service"
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, GameOverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Turbo X Active")
            .setContentText("Tap floating handle to open Game Control Panel")
            .setContentIntent(openIntent)
            .addAction(0, "Stop Overlay", stopIntent)
            .setOngoing(true)
            .build()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshViewportDimensions()
        syncModeBOverlayWindows()
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        networkMonitor?.unregister()
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        telemetryJob?.cancel()
        serviceScope.cancel()
        // Restore only system states changed by this overlay session
        if (systemRefreshLockedByService) {
            hardware.refreshRateGuard.restoreSystemRefreshLock(latestSettings.systemRefreshRestoreSnapshot)
            systemRefreshLockedByService = false
        }
        hardware.performanceEngine.closeSession()
        if (turboMutedNotifications) {
            hardware.audioEnhancer.setNotificationMuted(false)
            turboMutedNotifications = false
        }
        hardware.audioEnhancer.releaseEffects()
        if (turboAppliedDnd) {
            hardware.setDoNotDisturb(false)
            turboAppliedDnd = false
        }
        listOfNotNull(
            leftWingView,
            rightWingView,
            topStatusView,
            bottomStatusView,
            controlView,
            hudPassThroughView
        ).forEach { v ->
            detachOverlayView(v)
        }
        leftWingView = null
        rightWingView = null
        topStatusView = null
        bottomStatusView = null
        controlView = null
        hudPassThroughView = null
        surfaceAnchorView = null
        leftWingParams = null
        rightWingParams = null
        topStatusParams = null
        bottomStatusParams = null
        controlLayoutParams = null
        hudPassThroughParams = null
        lastHudSyncKey = null
        lastOverlaySyncKey = null
        lifecycleOwner?.let {
            it.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            it.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            it.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            it.viewModelStore.clear()
        }
        lifecycleOwner = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

@Composable
private fun rememberServiceReactorPulse(lowRam: Boolean): Float {
    return if (!lowRam) {
        val inf = rememberInfiniteTransition(label = "service_modeb_reactor")
        val p by inf.animateFloat(
            initialValue = 0.86f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "service_modeb_pulse"
        )
        p
    } else {
        0.92f
    }
}

@Composable
private fun PersistentHudPassThroughLayer(
    isExpanded: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean
) {
    // Only render passive pass-through HUD elements when playing games outside Turbo X
    val ownAppInForeground by TurboGameApplication.isForegroundAppFlow.collectAsState()
    if (ownAppInForeground) return

    val tint = when (settings.screenColorMode) {
        ScreenColorMode.DEFAULT -> Color.Transparent
        ScreenColorMode.VIVID -> Color(0x16FF2438)
        ScreenColorMode.NIGHT_VISION -> Color(0x1C00E5FF)
        ScreenColorMode.WARM_EYE -> Color(0x20FFB300)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(tint)
    ) {
        CrosshairOverlay(
            style = settings.crosshairStyle,
            colorIndex = settings.crosshairColorIndex,
            sizeDp = settings.crosshairSizeDp,
            opacity = settings.crosshairOpacity,
            offsetX = settings.crosshairOffsetX,
            offsetY = settings.crosshairOffsetY
        )
        EdgeMistouchGuardOverlay(
            enabled = settings.edgeMistouchGuard,
            accentColor = ModeBColors.PrimaryRed
        )

        if (settings.screenZoomEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(110.dp)
                    .graphicsLayer(
                        scaleX = 1f + (settings.zoomScale - 1f) * 0.14f,
                        scaleY = 1f + (settings.zoomScale - 1f) * 0.14f
                    )
                    .border(1.dp, ModeBColors.SecondaryBlue.copy(alpha = 0.45f), CircleShape)
                    .background(ModeBColors.SecondaryBlue.copy(alpha = 0.05f), CircleShape),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "${settings.zoomScale}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = ModeBColors.SecondaryBlue.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
        }

        if (!isExpanded && (settings.activeInfoHud || settings.dataPanelVisible)) {
            val fpsStr = if (telemetry.actualFps > 0) "${telemetry.actualFps} FPS" else "N/A"
            val tempStr = if (telemetry.batteryTempCelsius > 0f) "${telemetry.batteryTempCelsius.toInt()}°C" else null
            val pingStr = telemetry.pingMs?.let { "${it}ms" }
            val summary = listOfNotNull(fpsStr, tempStr, pingStr).joinToString(" • ")
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .safeDrawingPadding()
                    .padding(start = 10.dp, top = 6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianVoid.copy(alpha = 0.52f))
                    .border(0.7.dp, CyberBorder.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = EmeraldBright.copy(alpha = 0.92f)
                )
            }
        }

        if (!isExpanded && (isStopwatchRunning || stopwatchSeconds > 0L)) {
            val mins = stopwatchSeconds / 60
            val secs = stopwatchSeconds % 60
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
                    .padding(end = 10.dp, top = 6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianVoid.copy(alpha = 0.52f))
                    .border(0.7.dp, CyberAmber.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = CyberAmber.copy(alpha = 0.92f)
                )
            }
        }
    }
}

private class ServiceLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun performRestore() {
        savedStateController.performRestore(null)
    }

    fun handleLifecycleEvent(event: Lifecycle.Event) {
        lifecycleRegistry.handleLifecycleEvent(event)
    }
}
