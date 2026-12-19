package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.data.CpuMode
import com.example.data.CrosshairSlotProfile
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.NetworkRadarSnapshot
import com.example.data.ScreenColorMode
import com.example.data.TacticalTimerCatalog
import com.example.data.TacticalTimerItem
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextSecondary
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import com.example.voice.preset.VoicePresetCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class GenieToolSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val testTag: String,
    val badgeText: String? = null,
    val showRedDot: Boolean = active,
    val onClick: () -> Unit
)

/**
 * Turbo X Game Genie 1.0 — Spacious, non-blocking ROG Game Genie bottom trapezoid
 * console sized cleanly for real landscape & portrait phone screens, with smooth
 * 3-stage opening animation and every real Turbo X 1.1 Dock feature.
 */
@Composable
internal fun TurboXGameGenie10Overlay(
    isWideLandscape: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    showFrameDropBanner: Boolean = false,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    voiceState: VoiceEngineUiState = VoiceEngineUiState(),
    voicePresets: List<VoicePreset> = VoicePresetCatalog.builtInPresets,
    crosshairSlots: List<CrosshairSlotProfile> = CrosshairSlotProfile.defaultSlots(),
    tacticalTimers: List<TacticalTimerItem> = TacticalTimerCatalog.defaults(),
    networkRadar: NetworkRadarSnapshot = NetworkRadarSnapshot(),
    compactWindowMode: Boolean = false
) {
    var infoDrawerOpen by remember { mutableStateOf(false) }
    var voiceDrawerOpen by remember { mutableStateOf(false) }
    var boostSurgeTick by remember { mutableIntStateOf(0) }

    val entranceProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (settings.lowRamOverlayMode) 90 else 440,
                easing = FastOutSlowInEasing
            )
        )
    }

    // Bottom-to-top MHz & RAM ramp sweep on every overlay open, then live real-time tracking
    val introMeterSweep = remember { Animatable(if (settings.lowRamOverlayMode) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!settings.lowRamOverlayMode) {
            delay(120L)
            introMeterSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    val boostSurge = remember { Animatable(0f) }
    LaunchedEffect(boostSurgeTick) {
        if (boostSurgeTick > 0) {
            boostSurge.snapTo(1f)
            boostSurge.animateTo(0f, tween(480, easing = FastOutSlowInEasing))
        }
    }

    val pulsePhase = if (!settings.lowRamOverlayMode) {
        val transition = rememberInfiniteTransition(label = "genie_pulse")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "genie_pulse_phase"
        )
        p
    } else 0.15f

    val cpuFreqRaw = telemetry.cpuFreqMHz.coerceAtLeast(0)
    val ramPctRaw = telemetry.ramUsedPercent.coerceIn(0, 100)
    var observedPeakCpuMhz by remember { mutableIntStateOf(cpuFreqRaw.coerceAtLeast(2200)) }
    LaunchedEffect(cpuFreqRaw, telemetry.cpuMaxFreqMHz) {
        val candidate = maxOf(telemetry.cpuMaxFreqMHz, cpuFreqRaw)
        if (candidate > observedPeakCpuMhz) observedPeakCpuMhz = candidate
    }
    val effectiveMaxCpuMhz = (if (telemetry.cpuMaxFreqMHz > 0) telemetry.cpuMaxFreqMHz else observedPeakCpuMhz)
        .coerceAtLeast(cpuFreqRaw.coerceAtLeast(1800))

    val cpuDeltaPulse = remember { Animatable(0f) }
    var lastSeenCpuMhz by remember { mutableIntStateOf(cpuFreqRaw) }
    LaunchedEffect(cpuFreqRaw) {
        if (cpuFreqRaw != lastSeenCpuMhz) {
            lastSeenCpuMhz = cpuFreqRaw
            cpuDeltaPulse.snapTo(1f)
            cpuDeltaPulse.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        }
    }
    val ramDeltaPulse = remember { Animatable(0f) }
    var lastSeenRamPct by remember { mutableIntStateOf(ramPctRaw) }
    LaunchedEffect(ramPctRaw) {
        if (ramPctRaw != lastSeenRamPct) {
            lastSeenRamPct = ramPctRaw
            ramDeltaPulse.snapTo(1f)
            ramDeltaPulse.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        }
    }

    val animatedCpuMhz by animateIntAsState(
        targetValue = cpuFreqRaw,
        animationSpec = tween(
            durationMillis = if (settings.lowRamOverlayMode) 120 else 360,
            easing = FastOutSlowInEasing
        ),
        label = "genie_cpu_mhz"
    )
    val animatedRamPct by animateIntAsState(
        targetValue = ramPctRaw,
        animationSpec = tween(
            durationMillis = if (settings.lowRamOverlayMode) 120 else 360,
            easing = FastOutSlowInEasing
        ),
        label = "genie_ram_pct"
    )
    val animatedCpuRatio by animateFloatAsState(
        targetValue = (cpuFreqRaw.coerceAtLeast(250).toFloat() / effectiveMaxCpuMhz.toFloat()).coerceIn(0.14f, 1f),
        animationSpec = tween(
            durationMillis = if (settings.lowRamOverlayMode) 120 else 380,
            easing = FastOutSlowInEasing
        ),
        label = "genie_cpu_ratio"
    )
    val animatedRamRatio by animateFloatAsState(
        targetValue = (ramPctRaw / 100f).coerceIn(0.10f, 1f),
        animationSpec = tween(
            durationMillis = if (settings.lowRamOverlayMode) 120 else 380,
            easing = FastOutSlowInEasing
        ),
        label = "genie_ram_ratio"
    )

    val sweep = introMeterSweep.value.coerceIn(0f, 1f)
    val displayCpuRatio = (animatedCpuRatio * sweep).coerceIn(0f, 1f)
    val displayRamRatio = (animatedRamRatio * sweep).coerceIn(0f, 1f)
    val displayCpuMhz = (animatedCpuMhz * sweep).toInt()
    val displayRamPct = (animatedRamPct * sweep).toInt()

    val master = entranceProgress.value.coerceIn(0f, 1f)
    val wireframeProgress = (master / 0.52f).coerceIn(0f, 1f)
    val chassisFillAlpha = ((master - 0.18f) / 0.45f).coerceIn(0f, 1f)
    val flareProgress = ((master - 0.28f) / 0.52f).coerceIn(0f, 1f)
    val crownAlpha = ((master - 0.22f) / 0.42f).coerceIn(0f, 1f)
    val iconProgress = ((master - 0.40f) / 0.60f).coerceIn(0f, 1f)

    val clockText = remember(telemetry.actualFps, telemetry.batteryPercent) {
        SimpleDateFormat("a h:mm", Locale.US).format(Date())
    }
    val xModeLabel = when (settings.cpuMode) {
        CpuMode.MAX_PERFORMANCE -> "X-MODE"
        CpuMode.ACCELERATION -> "PERF MODE"
        CpuMode.ENERGY_SAVING -> "ECO MODE"
        CpuMode.BALANCED -> "BALANCED"
    }

    // Concise, non-truncating labels for real phone landscape screens
    val leftPage0 = listOf(
        GenieToolSpec("framerate", "Refresh", Icons.Rounded.AutoMode, settings.frameRateTarget > 60 || settings.highFpsModeEnabled, "overlay_tool_framerate", badgeText = "${settings.frameRateTarget}Hz", showRedDot = settings.frameRateTarget >= 90, onClick = callbacks.onCycleFrameRate),
        GenieToolSpec("real_info", "Info", Icons.Rounded.Info, settings.dataPanelVisible, "overlay_tool_data_panel", onClick = callbacks.onToggleDataPanel),
        GenieToolSpec("capture", "Capture", Icons.Rounded.Crop, false, "overlay_tile_screenshot", showRedDot = false, onClick = callbacks.onScreenshotInfo),
        GenieToolSpec("network", "Network", Icons.Rounded.Wifi, telemetry.pingMs != null, "overlay_tool_ping", showRedDot = true, onClick = callbacks.onPingTest),
        GenieToolSpec("nav_block", "Nav Lock", Icons.Rounded.TouchApp, settings.edgeMistouchGuard, "overlay_tool_edge_guard", onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }),
        GenieToolSpec("no_alerts", "No Alert", Icons.Rounded.NotificationsOff, settings.notificationMuteMode, "overlay_tile_no_notif", onClick = callbacks.onToggleNoNotifications)
    )
    val rightPage0 = listOf(
        GenieToolSpec("voice_fx", "Voice FX", Icons.Rounded.Mic, voiceDrawerOpen || voiceState.params.enabled, "overlay_voice_fx_pill", onClick = {
            voiceDrawerOpen = !voiceDrawerOpen
            if (voiceDrawerOpen) infoDrawerOpen = false
        }),
        GenieToolSpec("turbo_x", "Turbo X", Icons.Rounded.RocketLaunch, settings.turboXMode, "overlay_tool_turbo_x", onClick = {
            boostSurgeTick++
            callbacks.onToggleTurboX()
        }),
        GenieToolSpec("clean", "Clean", Icons.Rounded.CleaningServices, false, "overlay_tool_storage_clean", showRedDot = false, onClick = {
            boostSurgeTick++
            (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)()
        }),
        GenieToolSpec("macro", "Macro", Icons.Rounded.Gamepad, settings.keyMapTriggerVisible, "overlay_tool_keymap", onClick = callbacks.onToggleKeyMap),
        GenieToolSpec("edges", "Drop Grd", Icons.Rounded.Shield, settings.frameDropProtectionEnabled, "overlay_tool_drop_guard", showRedDot = settings.frameDropProtectionEnabled, onClick = {
            (callbacks.onOneTapDropGuard ?: { callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled) })()
        }),
        GenieToolSpec("audio_pro", if (settings.eqPreset == EqPreset.OFF) "Audio" else settings.eqPreset.label, Icons.Rounded.GraphicEq, settings.effectSoundEnabled, "overlay_tool_audio_pro", onClick = callbacks.onToggleEffectSound)
    )

    val leftPage1 = listOf(
        GenieToolSpec("cooling", "Cool", Icons.Rounded.AcUnit, overlayPerfState.xCoolingEngineActive, "overlay_tool_cooling", onClick = {
            (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })()
        }),
        GenieToolSpec("esports", "Esports", Icons.Rounded.SportsEsports, settings.esportsModeEnabled, "overlay_tool_esports", onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }),
        GenieToolSpec("perf_boost", "Boost", Icons.Rounded.Bolt, settings.performanceBoostActive, "overlay_tool_perf_boost", onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }),
        GenieToolSpec("fps60", "60 FPS", Icons.Rounded.Speed, settings.fps60StableEnabled, "overlay_tool_fps60", onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }),
        GenieToolSpec("fps_opt", "FPS Opt", Icons.Rounded.Tune, settings.fpsOptimizationTarget > 0, "overlay_tool_fps_opt", badgeText = if (settings.fpsOptimizationTarget > 0) "${settings.fpsOptimizationTarget}" else "OPT", onClick = {
            val custom = callbacks.onOneTapCycleFpsOpt
            if (custom != null) custom() else {
                val next = when (settings.fpsOptimizationTarget) { 0 -> 60; 60 -> 90; 90 -> 120; else -> 0 }
                callbacks.onSetFpsOptDisplayConsent(true)
                callbacks.onSelectFpsOptTarget(next)
            }
        }),
        GenieToolSpec("active_hud", "HUD", Icons.Rounded.MonitorHeart, settings.activeInfoHud, "overlay_tool_active_info", onClick = callbacks.onToggleActiveInfo)
    )
    val rightPage1 = listOf(
        GenieToolSpec("zoom", "Scope", Icons.Rounded.ZoomIn, settings.screenZoomEnabled, "overlay_tool_zoom", onClick = callbacks.onToggleScreenZoom),
        GenieToolSpec("color", settings.screenColorMode.label, Icons.Rounded.ColorLens, settings.screenColorMode != ScreenColorMode.DEFAULT, "overlay_tool_screen_color", onClick = callbacks.onCycleScreenColor),
        GenieToolSpec("dnd", "No Calls", Icons.Rounded.PhoneDisabled, settings.dndMode, "overlay_tile_dnd", onClick = callbacks.onToggleDnd),
        GenieToolSpec("stopwatch", "Timer", Icons.Rounded.Timer, isStopwatchRunning || stopwatchSeconds > 0L, "overlay_tool_stopwatch", onClick = callbacks.onToggleStopwatch),
        GenieToolSpec("afk_dim", "AFK Dim", Icons.Rounded.Brightness2, settings.afkDimmerActive, "overlay_tile_afk_dimmer", onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }),
        GenieToolSpec("fix_120hz", "120Hz", Icons.Rounded.MyLocation, settings.systemRefreshLockEnabled, "overlay_tool_120hz_fix", onClick = { callbacks.onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled) })
    )

    val allLeftTools = leftPage0 + leftPage1
    val allRightTools = rightPage0 + rightPage1

    val genieConsole: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod
                .then(if (!compactWindowMode) Modifier.safeDrawingPadding() else Modifier)
                .widthIn(max = if (isWideLandscape) 780.dp else 440.dp)
                .fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { /* shield touch from falling through */ } },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(stopwatchSeconds, isStopwatchRunning, GenieCrimsonBright, RoundedCornerShape(10.dp), callbacks.onToggleStopwatch, callbacks.onResetStopwatch)
                Spacer(Modifier.height(4.dp))
            }
            if (showFrameDropBanner) {
                FrameDropAlertPill(
                    riskLevel = overlayPerfState.frameDropRisk.level,
                    onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                    onSnooze = callbacks.onSnoozeFrameDropWarning
                )
                Spacer(Modifier.height(4.dp))
            }
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, GenieCrimsonBright, RoundedCornerShape(999.dp))
                Spacer(Modifier.height(4.dp))
            }

            AnimatedVisibility(visible = infoDrawerOpen, enter = expandVertically(tween(200)) + fadeIn(tween(180)), exit = shrinkVertically(tween(160)) + fadeOut(tween(140))) {
                Box(modifier = Modifier.heightIn(max = if (isWideLandscape) 140.dp else 280.dp).verticalScroll(rememberScrollState())) {
                    GenieQuickInfoDrawer(
                        settings = settings,
                        telemetry = telemetry,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        autoRotate = autoRotate,
                        crosshairSlots = crosshairSlots,
                        tacticalTimers = tacticalTimers,
                        networkRadar = networkRadar,
                        callbacks = callbacks,
                        onClose = { infoDrawerOpen = false }
                    )
                }
            }

            AnimatedVisibility(visible = voiceDrawerOpen, enter = expandVertically(tween(200)) + fadeIn(tween(180)), exit = shrinkVertically(tween(160)) + fadeOut(tween(140))) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .heightIn(max = if (isWideLandscape) 140.dp else 280.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    VoiceOverlayPanel(voiceState, voicePresets, callbacks)
                }
            }

            if (settings.dataPanelVisible && !infoDrawerOpen && !voiceDrawerOpen) {
                GenieMiniTelemetryPill(telemetry, displayCpuMhz, displayRamPct, onClose = callbacks.onToggleDataPanel)
                Spacer(Modifier.height(2.dp))
            }

            if (isWideLandscape) {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("overlay_genie10_root"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = crownAlpha
                            translationY = (1f - crownAlpha) * 26f
                        }
                    ) {
                        GenieTopCollapseTab(onClick = { infoDrawerOpen = false; voiceDrawerOpen = false; callbacks.onMinimizeClick() })
                    }

                    GenieUpperCrownBar(
                        activeCpuMode = settings.cpuMode,
                        infoDrawerOpen = infoDrawerOpen,
                        voiceDrawerOpen = voiceDrawerOpen,
                        onSelectToolsTab = { infoDrawerOpen = false; voiceDrawerOpen = false },
                        onToggleInfoTab = { infoDrawerOpen = !infoDrawerOpen; if (infoDrawerOpen) voiceDrawerOpen = false },
                        onSelectCpuMode = { mode -> boostSurgeTick++; callbacks.onSelectCpuMode(mode) },
                        modifier = Modifier
                            .fillMaxWidth(0.64f)
                            .graphicsLayer {
                                alpha = crownAlpha
                                translationY = (1f - crownAlpha) * 34f
                                scaleX = 0.88f + crownAlpha * 0.12f
                            }
                    )

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                            .graphicsLayer { translationY = (1f - master) * 42f }
                    ) {
                        val safeEdgePad = (maxWidth * 0.068f).coerceAtLeast(42.dp)
                        val wingShoulderInset = (maxWidth * 0.056f).coerceAtLeast(36.dp)
                        val toolCircleSize = if (maxWidth >= 700.dp) 30.dp else 26.dp

                        GenieChassisCanvas(
                            wireframeProgress = wireframeProgress,
                            fillAlpha = chassisFillAlpha,
                            flareProgress = flareProgress,
                            pulsePhase = pulsePhase,
                            boostSurge = boostSurge.value,
                            cpuRatio = displayCpuRatio,
                            ramRatio = displayRamRatio,
                            cpuPulse = cpuDeltaPulse.value,
                            ramPulse = ramDeltaPulse.value,
                            lowRamMode = settings.lowRamOverlayMode,
                            modifier = Modifier.fillMaxSize()
                        )

                        GenieXModeRibbon(
                            label = xModeLabel,
                            onClick = {
                                val next = CpuMode.entries[(CpuMode.entries.indexOf(settings.cpuMode) + 1) % CpuMode.entries.size]
                                boostSurgeTick++; callbacks.onSelectCpuMode(next)
                            },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-2).dp)
                                .graphicsLayer {
                                    alpha = crownAlpha
                                    scaleX = 0.72f + crownAlpha * 0.28f
                                }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = safeEdgePad, end = safeEdgePad, top = 24.dp, bottom = 10.dp)
                                .graphicsLayer { alpha = iconProgress },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Wing: CPU badge + smooth animated scrollable tool list kept strictly inside the slanted rail
                            Box(modifier = Modifier.weight(1.26f).fillMaxSize()) {
                                GenieAnimatedScrollWing(
                                    tools = allLeftTools,
                                    columns = 3,
                                    circleSize = toolCircleSize,
                                    indicatorOnEnd = true,
                                    lowRamMode = settings.lowRamOverlayMode,
                                    testTag = "genie_left_scroll_wing",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = wingShoulderInset + 4.dp, end = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                GenieCornerHardwareBadge(
                                    label = "CPU",
                                    subtitle = if (cpuFreqRaw > 0) "${displayCpuMhz}MHz" else "N/A",
                                    accent = GenieCrimsonBright,
                                    liveRatio = displayCpuRatio,
                                    boostSurge = (boostSurge.value + cpuDeltaPulse.value * 0.55f).coerceAtMost(1f),
                                    testTag = "genie_cpu_badge",
                                    onClick = { boostSurgeTick++; callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) },
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 4.dp, bottom = 4.dp)
                                )
                            }

                            // Center Core Column: Status row, TURBO X emblem, Armoury A / accent bar / Settings
                            Column(
                                modifier = Modifier.weight(0.84f).fillMaxSize().padding(top = 6.dp, bottom = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.testTag("genie_status_row")
                                ) {
                                    val batteryText = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "N/A"
                                    Text(clockText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium), color = Color(0xFFDCE2F0), maxLines = 1, softWrap = false)
                                    GenieSegmentedBatteryBar(telemetry.batteryPercent)
                                    Text(batteryText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold), color = Color(0xFFDCE2F0), maxLines = 1, softWrap = false)
                                }

                                GenieBrandEmblem(compact = false)

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GenieArmouryMark(
                                        active = voiceDrawerOpen || voiceState.params.enabled,
                                        onClick = {
                                            voiceDrawerOpen = !voiceDrawerOpen
                                            if (voiceDrawerOpen) infoDrawerOpen = false
                                        }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(44.dp)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color.Transparent, GenieCrimsonBright.copy(alpha = 0.72f), Color.Transparent)
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .testTag("update11_quick_control_pill")
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (infoDrawerOpen) GenieCrimson.copy(alpha = 0.35f) else Color.Transparent)
                                            .clickable {
                                                infoDrawerOpen = !infoDrawerOpen
                                                if (infoDrawerOpen) voiceDrawerOpen = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Settings, "Quick control settings", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            // Right Wing: smooth animated scrollable tool list + GPU badge kept strictly inside the slanted rail
                            Box(modifier = Modifier.weight(1.26f).fillMaxSize()) {
                                GenieAnimatedScrollWing(
                                    tools = allRightTools,
                                    columns = 3,
                                    circleSize = toolCircleSize,
                                    indicatorOnEnd = false,
                                    lowRamMode = settings.lowRamOverlayMode,
                                    testTag = "genie_right_scroll_wing",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 4.dp, end = wingShoulderInset + 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                GenieCornerHardwareBadge(
                                    label = "GPU",
                                    subtitle = "RAM ${displayRamPct}%",
                                    accent = if (displayRamRatio >= 0.78f) GenieFlareMagenta else GenieCrimsonBright,
                                    liveRatio = displayRamRatio,
                                    boostSurge = (boostSurge.value + ramDeltaPulse.value * 0.55f).coerceAtMost(1f),
                                    testTag = "genie_gpu_badge",
                                    onClick = { boostSurgeTick++; callbacks.onBoostRam() },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 4.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                GeniePortraitConsole(
                    xModeLabel = xModeLabel,
                    clockText = clockText,
                    settings = settings,
                    telemetry = telemetry,
                    allTools = allLeftTools + allRightTools,
                    infoDrawerOpen = infoDrawerOpen,
                    voiceDrawerOpen = voiceDrawerOpen,
                    wireframeProgress = wireframeProgress,
                    chassisFillAlpha = chassisFillAlpha,
                    flareProgress = flareProgress,
                    pulsePhase = pulsePhase,
                    boostSurge = boostSurge.value,
                    cpuRatio = displayCpuRatio,
                    ramRatio = displayRamRatio,
                    cpuPulse = cpuDeltaPulse.value,
                    ramPulse = ramDeltaPulse.value,
                    lowRamMode = settings.lowRamOverlayMode,
                    onSelectCpuMode = { mode -> boostSurgeTick++; callbacks.onSelectCpuMode(mode) },
                    onSelectToolsTab = { infoDrawerOpen = false; voiceDrawerOpen = false },
                    onToggleInfoTab = { infoDrawerOpen = !infoDrawerOpen; if (infoDrawerOpen) voiceDrawerOpen = false },
                    onToggleVoiceTab = { voiceDrawerOpen = !voiceDrawerOpen; if (voiceDrawerOpen) infoDrawerOpen = false },
                    onMinimize = { infoDrawerOpen = false; voiceDrawerOpen = false; callbacks.onMinimizeClick() }
                )
            }
        }
    }

    if (compactWindowMode) {
        Box(modifier = Modifier.fillMaxWidth().wrapContentHeight(), contentAlignment = Alignment.BottomCenter) {
            genieConsole(Modifier)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overlay_genie_backdrop_scrim")
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        infoDrawerOpen = false
                        voiceDrawerOpen = false
                        callbacks.onMinimizeClick()
                    })
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            genieConsole(Modifier.align(Alignment.BottomCenter))
        }
    }
}

/**
 * Smooth animated vertically scrollable tool grid with scroll-linked row scale/alpha
 * choreography, soft top/bottom edge fade masks, and a slim glowing crimson scroll thumb.
 */
@Composable
private fun GenieAnimatedScrollWing(
    tools: List<GenieToolSpec>,
    columns: Int,
    circleSize: Dp,
    indicatorOnEnd: Boolean,
    lowRamMode: Boolean,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val topFadeAlpha by animateFloatAsState(
        targetValue = if (scrollState.canScrollBackward) 1f else 0f,
        animationSpec = tween(durationMillis = if (lowRamMode) 80 else 180),
        label = "genie_scroll_top_fade"
    )
    val bottomFadeAlpha by animateFloatAsState(
        targetValue = if (scrollState.canScrollForward) 1f else 0f,
        animationSpec = tween(durationMillis = if (lowRamMode) 80 else 180),
        label = "genie_scroll_bottom_fade"
    )
    val indicatorGlow by animateFloatAsState(
        targetValue = if (scrollState.isScrollInProgress) 1f else 0.62f,
        animationSpec = tween(durationMillis = if (lowRamMode) 80 else 220),
        label = "genie_scroll_thumb_glow"
    )

    BoxWithConstraints(modifier = modifier.testTag(testTag)) {
        val viewportHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
        val innerPadStart = if (indicatorOnEnd) 0.dp else 7.dp
        val innerPadEnd = if (indicatorOnEnd) 7.dp else 0.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .verticalScroll(scrollState)
                .padding(start = innerPadStart, end = innerPadEnd, top = 4.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tools.chunked(columns).forEach { rowTools ->
                val rowMetrics = remember { FloatArray(2) { 1f } }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPlaced { coords ->
                            rowMetrics[0] = coords.positionInParent().y
                            rowMetrics[1] = coords.size.height.toFloat().coerceAtLeast(1f)
                        }
                        .graphicsLayer {
                            if (!lowRamMode && scrollState.maxValue > 0) {
                                val visibleTop = scrollState.value.toFloat()
                                val visibleBottom = visibleTop + viewportHeightPx
                                val rowTopY = rowMetrics[0]
                                val rowHeightPx = rowMetrics[1]
                                val rowCenter = rowTopY + rowHeightPx * 0.5f
                                val fadeBand = (rowHeightPx * 0.68f).coerceAtLeast(24f)
                                val topFactor = ((rowCenter - visibleTop) / fadeBand).coerceIn(0f, 1f)
                                val bottomFactor = ((visibleBottom - rowCenter) / fadeBand).coerceIn(0f, 1f)
                                val edgeFactor = minOf(topFactor, bottomFactor)
                                val smooth = edgeFactor * edgeFactor * (3f - 2f * edgeFactor)
                                val scale = 0.86f + smooth * 0.14f
                                scaleX = scale
                                scaleY = scale
                                alpha = 0.34f + smooth * 0.66f
                                translationY = when {
                                    topFactor < 1f -> (1f - smooth) * 6.dp.toPx()
                                    bottomFactor < 1f -> -(1f - smooth) * 6.dp.toPx()
                                    else -> 0f
                                }
                            }
                        },
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowTools.forEach { t ->
                        GenieWingToolCircle(
                            label = t.label,
                            icon = t.icon,
                            active = t.active,
                            testTag = t.testTag,
                            badgeText = t.badgeText,
                            showRedDot = t.showRedDot,
                            circleSize = circleSize,
                            onClick = t.onClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat((columns - rowTools.size).coerceAtLeast(0)) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Soft top & bottom fade edges for smooth clipping
        if (topFadeAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(14.dp)
                    .padding(start = innerPadStart, end = innerPadEnd)
                    .graphicsLayer { alpha = topFadeAlpha }
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xDA07060A), Color.Transparent)
                        )
                    )
            )
        }
        if (bottomFadeAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(16.dp)
                    .padding(start = innerPadStart, end = innerPadEnd)
                    .graphicsLayer { alpha = bottomFadeAlpha }
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xEC060508))
                        )
                    )
            )
        }

        // Sleek vertical glowing crimson scroll indicator bar along the inner wing divider
        if (scrollState.maxValue > 0) {
            val trackHeightDp = (maxHeight - 16.dp).coerceAtLeast(36.dp)
            val totalContentPx = viewportHeightPx + scrollState.maxValue.toFloat()
            val thumbFraction = (viewportHeightPx / totalContentPx).coerceIn(0.24f, 0.72f)
            val thumbHeightDp = (trackHeightDp * thumbFraction).coerceAtLeast(22.dp)
            val maxThumbOffsetPx = with(density) { (trackHeightDp - thumbHeightDp).toPx().coerceAtLeast(0f) }
            val scrollFraction = (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .align(if (indicatorOnEnd) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(vertical = 8.dp)
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x40FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(thumbHeightDp)
                        .graphicsLayer {
                            translationY = scrollFraction * maxThumbOffsetPx
                            alpha = indicatorGlow
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(GenieCrimsonBright, GenieCrimson, GenieCrimsonBright)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun GenieMiniTelemetryPill(
    telemetry: HardwareTelemetry,
    animatedCpuMhz: Int,
    animatedRamPct: Int,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag("genie_data_panel_card")
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xDE0B090F))
            .border(1.dp, GenieCrimson.copy(alpha = 0.78f), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fpsLabel = if (telemetry.actualFps > 0) "FPS ${telemetry.actualFps}" else "FPS N/A"
        val cpuLabel = if (telemetry.cpuFreqMHz > 0) "CPU ${animatedCpuMhz}MHz" else "CPU N/A"
        val ramLabel = "RAM ${animatedRamPct}%"
        val tempLabel = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "TEMP N/A"
        Text(fpsLabel, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = EmeraldBright, maxLines = 1, softWrap = false)
        Text(cpuLabel, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, softWrap = false)
        Text(ramLabel, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = CyberAmber, maxLines = 1, softWrap = false)
        Text(tempLabel, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = ElectricCyan, maxLines = 1, softWrap = false)
        Icon(Icons.Rounded.Close, "Close data panel", tint = TextSecondary, modifier = Modifier.size(13.dp).clickable(onClick = onClose))
    }
}

@Composable
private fun GenieQuickInfoDrawer(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    crosshairSlots: List<CrosshairSlotProfile>,
    tacticalTimers: List<TacticalTimerItem>,
    networkRadar: NetworkRadarSnapshot,
    callbacks: OverlayCallbacks,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .testTag("genie_quick_ctrl_drawer")
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xEE0B090F))
            .border(1.2.dp, GenieCrimson.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                GenieQuickActionIcon(Icons.Rounded.Home, "Home", "genie_btn_home", callbacks.onHomeClick)
                GenieQuickActionIcon(Icons.Rounded.Settings, "Settings", "genie_btn_settings", callbacks.onSettingsClick)
                GenieQuickActionIcon(Icons.Rounded.SportsEsports, "Games", "genie_btn_games", callbacks.onGamesClick)
                GenieQuickActionIcon(Icons.Rounded.PowerSettingsNew, "Exit", "genie_btn_power", callbacks.onPowerExitClick)
                Text("${telemetry.actualFps} FPS • ${String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius)} • ${telemetry.pingMs?.let { "${it}ms" } ?: "--ms"}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.Close, "Close drawer", tint = TextSecondary, modifier = Modifier.size(16.dp).clickable(onClick = onClose))
        }
        EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, GenieCrimsonBright, callbacks.onBrightnessChange)
        EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, ElectricCyan, callbacks.onVolumeChange)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GenieMiniChip("Auto-Rot", Icons.Rounded.ScreenRotation, autoRotate, "overlay_tool_rotate", callbacks.onToggleAutoRotate)
            GenieMiniChip("Auto-Brt", Icons.Rounded.BrightnessAuto, autoBrightness, "genie_chip_autobrt", callbacks.onToggleAutoBrightness)
            GenieMiniChip("Background", Icons.Rounded.Apps, settings.backgroundControlEnabled, "overlay_tool_bg_control", callbacks.onToggleBackgroundControl)
            GenieMiniChip("Wi-Fi", Icons.Rounded.Wifi, false, "genie_chip_wifi", callbacks.onOpenWifi)
        }
        EsportsQuickAppBar(RoundedCornerShape(8.dp), callbacks)
        OverlayPluginTimersBar(GenieCrimsonBright, RoundedCornerShape(8.dp))
        OverlayTacticalExtensionStrip(
            activeStyle = settings.crosshairStyle,
            crosshairSlots = crosshairSlots,
            tacticalTimers = tacticalTimers,
            networkRadar = networkRadar,
            mobaBubbleVisible = settings.v13MobaBubbleVisible,
            onApplyCrosshairSlot = callbacks.onApplyCrosshairSlot,
            onSaveCrosshairSlot = callbacks.onSaveCrosshairSlot,
            onToggleTimer = callbacks.onToggleTacticalTimer,
            onToggleMobaBubble = callbacks.onToggleMobaTimerBubble
        )
    }
}

@Composable
private fun GenieQuickActionIcon(icon: ImageVector, desc: String, tag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .testTag(tag)
            .size(28.dp)
            .clip(CircleShape)
            .background(Color(0xFF1A1216))
            .border(0.8.dp, CyberBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = Color.White, modifier = Modifier.size(14.dp)) }
}

@Composable
private fun GenieMiniChip(label: String, icon: ImageVector, active: Boolean, tag: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .testTag(tag)
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) GenieCrimson.copy(alpha = 0.4f) else Color(0xFF1A1519))
            .border(0.9.dp, if (active) GenieCrimsonBright else CyberBorder, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = Color.White, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun GeniePortraitConsole(
    xModeLabel: String,
    clockText: String,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    allTools: List<GenieToolSpec>,
    infoDrawerOpen: Boolean,
    voiceDrawerOpen: Boolean,
    wireframeProgress: Float,
    chassisFillAlpha: Float,
    flareProgress: Float,
    pulsePhase: Float,
    boostSurge: Float,
    cpuRatio: Float,
    ramRatio: Float,
    cpuPulse: Float,
    ramPulse: Float,
    lowRamMode: Boolean,
    onSelectCpuMode: (CpuMode) -> Unit,
    onSelectToolsTab: () -> Unit,
    onToggleInfoTab: () -> Unit,
    onToggleVoiceTab: () -> Unit,
    onMinimize: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag("overlay_genie10_root"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GenieTopCollapseTab(onClick = onMinimize)
        GenieUpperCrownBar(
            activeCpuMode = settings.cpuMode,
            infoDrawerOpen = infoDrawerOpen,
            voiceDrawerOpen = voiceDrawerOpen,
            onSelectToolsTab = onSelectToolsTab,
            onToggleInfoTab = onToggleInfoTab,
            onSelectCpuMode = onSelectCpuMode,
            compact = true,
            modifier = Modifier.fillMaxWidth(0.96f)
        )
        Box(modifier = Modifier.fillMaxWidth().height(276.dp)) {
            GenieChassisCanvas(
                wireframeProgress = wireframeProgress,
                fillAlpha = chassisFillAlpha,
                flareProgress = flareProgress,
                pulsePhase = pulsePhase,
                boostSurge = boostSurge,
                cpuRatio = cpuRatio,
                ramRatio = ramRatio,
                cpuPulse = cpuPulse,
                ramPulse = ramPulse,
                lowRamMode = lowRamMode,
                modifier = Modifier.fillMaxSize()
            )
            GenieXModeRibbon(xModeLabel, {
                onSelectCpuMode(CpuMode.entries[(CpuMode.entries.indexOf(settings.cpuMode) + 1) % CpuMode.entries.size])
            }, Modifier.align(Alignment.TopCenter).offset(y = (-2).dp))
            Column(
                modifier = Modifier.fillMaxSize().padding(start = 36.dp, end = 36.dp, top = 28.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val batteryText = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "N/A"
                    Text(clockText, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCE2F0), maxLines = 1, softWrap = false)
                    GenieSegmentedBatteryBar(telemetry.batteryPercent)
                    Text(batteryText, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCE2F0), maxLines = 1, softWrap = false)
                }
                GenieBrandEmblem(compact = true)
                GenieAnimatedScrollWing(
                    tools = allTools,
                    columns = 4,
                    circleSize = 28.dp,
                    indicatorOnEnd = true,
                    lowRamMode = lowRamMode,
                    testTag = "genie_portrait_scroll_wing",
                    modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp))
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    GenieArmouryMark(voiceDrawerOpen, onToggleVoiceTab)
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, GenieCrimsonBright.copy(alpha = 0.72f), Color.Transparent)
                                )
                            )
                    )
                    Icon(Icons.Rounded.Settings, "Quick control", tint = Color.White, modifier = Modifier.size(18.dp).testTag("update11_quick_control_pill").clickable(onClick = onToggleInfoTab))
                }
            }
        }
    }
}
