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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairSlotProfile
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.NetworkRadarSnapshot
import com.example.data.ScreenColorMode
import com.example.data.TacticalTimerCatalog
import com.example.data.TacticalTimerItem
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import com.example.voice.preset.VoicePresetCatalog
import java.util.Locale

/**
 * Turbo X Panel 1.0 — Full-screen split-chevron dual-wing gaming overlay
 * faithfully recreating the reference screenshot UI/UX while packing every
 * single real feature from Turbo X 1.1 Dock.
 */
@Composable
internal fun TurboXPanel10Overlay(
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
    networkRadar: NetworkRadarSnapshot = NetworkRadarSnapshot()
) {
    var leftGridMode by remember { mutableStateOf(false) }
    var cpuMenuOpen by remember { mutableStateOf(false) }
    var ramMenuOpen by remember { mutableStateOf(false) }
    var voiceDrawerOpen by remember { mutableStateOf(false) }
    var quickControlOpen by remember { mutableStateOf(false) }
    var crosshairPickerOpen by remember { mutableStateOf(false) }
    var boostSurgeTick by remember { mutableIntStateOf(0) }

    val deployAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        deployAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (settings.lowRamOverlayMode) 80 else 240,
                easing = FastOutSlowInEasing
            )
        )
    }

    val surgeAnim = remember { Animatable(0f) }
    LaunchedEffect(boostSurgeTick) {
        if (boostSurgeTick > 0) {
            surgeAnim.snapTo(1f)
            surgeAnim.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
        }
    }

    val vortexPhase = if (!settings.lowRamOverlayMode) {
        val transition = rememberInfiniteTransition(label = "panel10_vortex")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "panel10_phase"
        )
        p
    } else {
        0.18f
    }

    val rawCpuMhz = if (telemetry.cpuFreqMHz <= 0) 1457 else telemetry.cpuFreqMHz
    val rawRamPct = telemetry.ramUsedPercent.coerceIn(0, 100)
    var observedPeakCpuMhz by remember { mutableIntStateOf(rawCpuMhz.coerceAtLeast(2200)) }
    LaunchedEffect(rawCpuMhz, telemetry.cpuMaxFreqMHz) {
        val candidate = maxOf(telemetry.cpuMaxFreqMHz, rawCpuMhz)
        if (candidate > observedPeakCpuMhz) observedPeakCpuMhz = candidate
    }
    val effectiveMaxCpuMhz = (if (telemetry.cpuMaxFreqMHz > 0) telemetry.cpuMaxFreqMHz else observedPeakCpuMhz)
        .coerceAtLeast(rawCpuMhz.coerceAtLeast(1800))

    val cpuDeltaFlash = remember { Animatable(0f) }
    var lastSeenCpuMhz by remember { mutableIntStateOf(rawCpuMhz) }
    LaunchedEffect(rawCpuMhz) {
        if (rawCpuMhz != lastSeenCpuMhz) {
            lastSeenCpuMhz = rawCpuMhz
            cpuDeltaFlash.snapTo(1f)
            cpuDeltaFlash.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
    }
    val ramDeltaFlash = remember { Animatable(0f) }
    var lastSeenRamPct by remember { mutableIntStateOf(rawRamPct) }
    LaunchedEffect(rawRamPct) {
        if (rawRamPct != lastSeenRamPct) {
            lastSeenRamPct = rawRamPct
            ramDeltaFlash.snapTo(1f)
            ramDeltaFlash.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
    }

    val mhzTarget = (rawCpuMhz.coerceAtLeast(250).toFloat() / effectiveMaxCpuMhz.toFloat()).coerceIn(0.18f, 1f)
    val ramTarget = (rawRamPct.coerceAtLeast(5) / 100f).coerceIn(0.15f, 1f)
    val animDuration = if (settings.lowRamOverlayMode) 120 else 340
    val animatedMhzRatio by animateFloatAsState(mhzTarget, tween(animDuration, easing = FastOutSlowInEasing), label = "p10_mhz")
    val animatedRamRatio by animateFloatAsState(ramTarget, tween(animDuration, easing = FastOutSlowInEasing), label = "p10_ram")

    // Authentic rise-and-fall peak-hold tracker ("တက်ကျ") for the left & right chevron rail meters
    val cpuPeakHold = remember { Animatable(mhzTarget) }
    LaunchedEffect(mhzTarget) {
        if (mhzTarget >= cpuPeakHold.value) {
            cpuPeakHold.snapTo(mhzTarget)
        } else {
            kotlinx.coroutines.delay(520L)
            cpuPeakHold.animateTo(mhzTarget, tween(900, easing = FastOutSlowInEasing))
        }
    }
    val ramPeakHold = remember { Animatable(ramTarget) }
    LaunchedEffect(ramTarget) {
        if (ramTarget >= ramPeakHold.value) {
            ramPeakHold.snapTo(ramTarget)
        } else {
            kotlinx.coroutines.delay(520L)
            ramPeakHold.animateTo(ramTarget, tween(900, easing = FastOutSlowInEasing))
        }
    }
    val animatedCpuMhz by animateIntAsState(rawCpuMhz, tween(animDuration, easing = FastOutSlowInEasing), label = "p10_cpu_mhz_int")
    val animatedCpuGhz by animateFloatAsState(rawCpuMhz / 1000f, tween(animDuration, easing = FastOutSlowInEasing), label = "p10_cpu_ghz_float")
    val animatedRamPct by animateIntAsState(rawRamPct, tween(animDuration, easing = FastOutSlowInEasing), label = "p10_ram_pct_int")

    val cpuValueText = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) {
        String.format(Locale.US, "%.2f", animatedCpuGhz)
    } else {
        "$animatedCpuMhz"
    }
    val ramValueText = "${animatedRamPct}%"
    val cpuUnitText = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) "GHz" else "MHz"
    val cpuModeLabel = when (settings.cpuMode) {
        CpuMode.BALANCED -> "Normal Mode"
        CpuMode.ACCELERATION -> "Acceleration mode"
        CpuMode.ENERGY_SAVING -> "Energy Saving"
        CpuMode.MAX_PERFORMANCE -> "Max Perf"
    }
    val ramModeLabel = when {
        settings.turboXMode -> "TURBO X"
        settings.esportsModeEnabled -> "Esports Mode"
        else -> "Normal Mode"
    }

    // Complete Turbo X 1.1 Dock feature catalog for the left column (screenshot default order on top)
    val leftAllTools = listOf(
        DockToolTile("data_panel", "Data Panel", Icons.Rounded.DataUsage, settings.dataPanelVisible, "overlay_tool_data_panel", onClick = callbacks.onToggleDataPanel),
        DockToolTile("crosshair", "Screen Center Indicator", Icons.Rounded.MyLocation, settings.crosshairStyle != CrosshairStyle.NONE, "overlay_tool_crosshair", onClick = callbacks.onCycleCrosshair),
        DockToolTile("color_fx", "ScreenColor", Icons.Rounded.ColorLens, settings.screenColorMode != ScreenColorMode.DEFAULT, "overlay_tool_screen_color", onClick = callbacks.onCycleScreenColor),
        DockToolTile("scope_zoom", "Screen Zoom Tool", Icons.Rounded.ZoomIn, settings.screenZoomEnabled, "overlay_tool_zoom", onClick = callbacks.onToggleScreenZoom),
        DockToolTile("voice_fx", "Voice FX", Icons.Rounded.Mic, voiceDrawerOpen || voiceState.params.enabled, "overlay_voice_fx_pill", onClick = {
            voiceDrawerOpen = !voiceDrawerOpen
            if (voiceDrawerOpen) { quickControlOpen = false; crosshairPickerOpen = false }
        }),
        DockToolTile("quick_ctrl", "Quick Ctrl", Icons.Rounded.Tune, quickControlOpen, "update11_quick_control_pill", onClick = {
            quickControlOpen = !quickControlOpen
            if (quickControlOpen) { voiceDrawerOpen = false; crosshairPickerOpen = false }
        }),
        DockToolTile("perf_boost", "Perf Boost", Icons.Rounded.Bolt, settings.performanceBoostActive, "overlay_tool_perf_boost", onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }),
        DockToolTile("esports", "Esports", Icons.Rounded.SportsEsports, settings.esportsModeEnabled, "overlay_tool_esports", onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }),
        DockToolTile("fps60", "60 FPS", Icons.Rounded.Speed, settings.fps60StableEnabled, "overlay_tool_fps60", onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }),
        DockToolTile("drop_guard", "Drop Guard", Icons.Rounded.Shield, settings.frameDropProtectionEnabled, "overlay_tool_drop_guard", onClick = {
            (callbacks.onOneTapDropGuard ?: { callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled) })()
        }),
        DockToolTile("fps_opt", "FPS Opt", Icons.Rounded.Tune, settings.fpsOptimizationTarget > 0, "overlay_tool_fps_opt",
            badgeText = if (settings.fpsOptimizationTarget > 0) "${settings.fpsOptimizationTarget}" else "OPT",
            onClick = {
                val custom = callbacks.onOneTapCycleFpsOpt
                if (custom != null) custom() else {
                    val next = when (settings.fpsOptimizationTarget) { 0 -> 60; 60 -> 90; 90 -> 120; else -> 0 }
                    callbacks.onSetFpsOptDisplayConsent(true)
                    callbacks.onSelectFpsOptTarget(next)
                }
            }
        ),
        DockToolTile("active_hud", "ActiveHUD", Icons.Rounded.MonitorHeart, settings.activeInfoHud, "overlay_tool_active_info", onClick = callbacks.onToggleActiveInfo),
        DockToolTile("footsteps", if (settings.eqPreset == EqPreset.OFF) "Audio Pro" else settings.eqPreset.label, Icons.Rounded.GraphicEq, settings.effectSoundEnabled, "overlay_tool_audio_pro", onClick = callbacks.onToggleEffectSound),
        DockToolTile("bg_control", "Background", Icons.Rounded.Apps, settings.backgroundControlEnabled, "overlay_tool_bg_control", onClick = callbacks.onToggleBackgroundControl),
        DockToolTile("ping", telemetry.pingMs?.let { "${it}ms" } ?: "Ping Test", Icons.Rounded.NetworkCheck, telemetry.pingMs != null, "overlay_tool_ping", onClick = callbacks.onPingTest),
        DockToolTile("edge_guard", "Touch Lock", Icons.Rounded.TouchApp, settings.edgeMistouchGuard, "overlay_tool_edge_guard", onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }),
        DockToolTile("fix_120hz", "120Hz Lock", Icons.Rounded.Tune, settings.systemRefreshLockEnabled, "overlay_tool_120hz_fix", onClick = { callbacks.onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled) }),
        DockToolTile("afk_dim", "AFK Dim", Icons.Rounded.Brightness2, settings.afkDimmerActive, "overlay_tile_afk_dimmer", onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }),
        DockToolTile("keymap", "KeyMap L1/R1", Icons.Rounded.Gamepad, settings.keyMapTriggerVisible, "overlay_tool_keymap", onClick = callbacks.onToggleKeyMap),
        DockToolTile("stopwatch", "Stopwatch", Icons.Rounded.Timer, isStopwatchRunning || stopwatchSeconds > 0L, "overlay_tool_stopwatch", onClick = callbacks.onToggleStopwatch),
        DockToolTile("storage_clean", "Deep Clean", Icons.Rounded.Storage, false, "overlay_tool_storage_clean", onClick = { (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)() })
    )

    // Complete Right 2-column grid matching the screenshot rows 1..5 first, plus 1.1 Dock extras below
    val rightGridTiles = listOf(
        DockToolTile("screenshot", "Screenshot", Icons.Rounded.Crop, false, "overlay_tile_screenshot", onClick = callbacks.onScreenshotInfo),
        DockToolTile("rotate", "Auto Rotate", Icons.Rounded.ScreenRotation, autoRotate, "overlay_tool_rotate", onClick = callbacks.onToggleAutoRotate),
        DockToolTile("no_notif", "No notific", Icons.Rounded.NotificationsOff, settings.notificationMuteMode, "overlay_tile_no_notif", onClick = callbacks.onToggleNoNotifications),
        DockToolTile("auto_light", "AutoLight", Icons.Rounded.BrightnessAuto, autoBrightness, "overlay_auto_brightness_btn", onClick = callbacks.onToggleAutoBrightness),
        DockToolTile("framerate", "FrameRate", Icons.Rounded.Speed, true, "overlay_tool_framerate", badgeText = "${settings.frameRateTarget}", onClick = callbacks.onCycleFrameRate),
        DockToolTile("wifi", "Wifi", Icons.Rounded.Wifi, false, "panel10_tile_wifi", onClick = callbacks.onOpenWifi),
        DockToolTile("booster", "Booster", Icons.Rounded.RocketLaunch, settings.turboXMode, "overlay_ram_boost_pill", onClick = {
            boostSurgeTick++
            callbacks.onBoostRam()
        }),
        DockToolTile("dnd", "Do Not D", Icons.Rounded.Brightness2, settings.dndMode, "overlay_tile_dnd", onClick = callbacks.onToggleDnd),
        DockToolTile("clear_trash", "Clear trash", Icons.Rounded.CleaningServices, false, "panel10_tile_clear_trash", onClick = callbacks.onClearCache),
        DockToolTile("cooling", "Cool Boost", Icons.Rounded.AcUnit, overlayPerfState.xCoolingEngineActive, "overlay_tool_cooling", onClick = {
            (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })()
        })
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("overlay_panel10_root")
    ) {
        // Transparent center tap-outside scrim to dismiss overlay cleanly over the live game
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overlay_backdrop_scrim")
                .background(Color(0x28000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    cpuMenuOpen = false
                    ramMenuOpen = false
                    callbacks.onMinimizeClick()
                }
        )

        if (!isWideLandscape) {
            TurboXPanel10PortraitLayout(
                settings = settings,
                telemetry = telemetry,
                cpuValueText = cpuValueText,
                cpuUnitText = cpuUnitText,
                ramValueText = ramValueText,
                cpuModeLabel = cpuModeLabel,
                ramModeLabel = ramModeLabel,
                mhzRatio = animatedMhzRatio,
                ramRatio = animatedRamRatio,
                cpuDeltaFlash = cpuDeltaFlash.value,
                ramDeltaFlash = ramDeltaFlash.value,
                vortexPhase = vortexPhase,
                surgeBoost = surgeAnim.value,
                brightnessFraction = brightnessFraction,
                volumeFraction = volumeFraction,
                leftAllTools = leftAllTools,
                rightGridTiles = rightGridTiles,
                voiceDrawerOpen = voiceDrawerOpen,
                quickControlOpen = quickControlOpen,
                voiceState = voiceState,
                voicePresets = voicePresets,
                crosshairSlots = crosshairSlots,
                tacticalTimers = tacticalTimers,
                networkRadar = networkRadar,
                autoBrightness = autoBrightness,
                statusMessage = statusMessage,
                callbacks = callbacks,
                onBoostSurge = { boostSurgeTick++ },
                onCloseDrawers = { voiceDrawerOpen = false; quickControlOpen = false }
            )
            return@Box
        }

        // Signature full-screen split-chevron rails acting as live CPU MHz (left) & RAM % (right) meters
        TurboXPanel10ChevronBackdrop(
            pulsePhase = vortexPhase,
            deployProgress = deployAnim.value,
            cpuRatio = animatedMhzRatio,
            ramRatio = animatedRamRatio,
            cpuPeakRatio = cpuPeakHold.value,
            ramPeakRatio = ramPeakHold.value,
            cpuPulse = cpuDeltaFlash.value,
            ramPulse = ramDeltaFlash.value,
            surgeBoost = surgeAnim.value,
            lowRamMode = settings.lowRamOverlayMode,
            modifier = Modifier.fillMaxSize()
        )

        // LEFT WING CONTENT
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxHeight()
                .fillMaxWidth(0.325f)
                .safeDrawingPadding()
                .padding(start = 8.dp, top = 6.dp, bottom = 6.dp, end = 12.dp)
        ) {
            // Top Left Header Row: Home | Settings | Games | Power
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TurboXPanel10HeaderIconCircle(Icons.Rounded.Home, "Home", "panel10_btn_home", 34.dp, callbacks.onHomeClick)
                TurboXPanel10HeaderIconCircle(Icons.Rounded.Settings, "Settings", "panel10_btn_settings", 34.dp, callbacks.onSettingsClick)
                TurboXPanel10HeaderIconCircle(Icons.Rounded.SportsEsports, "Games", "panel10_btn_games", 34.dp, callbacks.onGamesClick)
                TurboXPanel10HeaderIconCircle(Icons.Rounded.PowerSettingsNew, "Power", "panel10_btn_power", 34.dp, callbacks.onPowerExitClick)
            }

            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .height(0.9.dp)
                    .background(Panel10DividerWhite.copy(alpha = 0.72f))
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Body: [Outer Tool List/Grid Column] + [Inner CPU Vortex + Mode + Brightness Equalizer]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Outer Left Tool Strip (List / Grid toggle + screenshot cards + 1.1 Dock tools)
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Segmented View Toggle (Red Active List | Dark Grid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Panel10TileBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("panel10_view_list")
                                .background(if (!leftGridMode) Panel10Crimson else Color.Transparent)
                                .clickable { leftGridMode = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, "List view", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("panel10_view_grid")
                                .background(if (leftGridMode) Panel10Crimson else Color.Transparent)
                                .clickable { leftGridMode = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.GridView, "Grid view", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!leftGridMode) {
                            leftAllTools.forEach { tile ->
                                TurboXPanel10LeftToolCard(
                                    label = tile.label,
                                    icon = tile.icon,
                                    active = tile.active,
                                    testTag = tile.testTag,
                                    badgeText = tile.badgeText,
                                    showOverflowDots = tile.id == "crosshair" || tile.id == "color_fx",
                                    onOverflowClick = if (tile.id == "crosshair") {
                                        { crosshairPickerOpen = !crosshairPickerOpen; voiceDrawerOpen = false; quickControlOpen = false }
                                    } else null,
                                    onClick = tile.onClick
                                )
                            }
                        } else {
                            leftAllTools.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    pair.forEach { tile ->
                                        TurboXPanel10RightGridTile(
                                            label = tile.label,
                                            icon = tile.icon,
                                            active = tile.active,
                                            testTag = tile.testTag,
                                            badgeNumber = tile.badgeText,
                                            onClick = tile.onClick,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Inner Left: CPU Vortex + Hex Mode Selector + Tapered Brightness Equalizer
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .padding(top = 4.dp, end = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TurboXPanel10VortexGauge(
                        valueText = cpuValueText,
                        unitText = cpuUnitText,
                        labelText = "CPU",
                        fillRatio = animatedMhzRatio,
                        rotationPhase = vortexPhase,
                        surgeBoost = surgeAnim.value,
                        testTag = "panel10_cpu_vortex",
                        deltaFlash = cpuDeltaFlash.value,
                        lowRamMode = settings.lowRamOverlayMode,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    TurboXPanel10HexModePill(
                        text = cpuModeLabel,
                        active = settings.cpuMode != CpuMode.BALANCED,
                        testTag = "panel10_cpu_mode_pill",
                        onClick = { cpuMenuOpen = !cpuMenuOpen; ramMenuOpen = false },
                        modifier = Modifier.fillMaxWidth(0.92f)
                    )

                    AnimatedVisibility(visible = cpuMenuOpen, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xEE14090C))
                                .border(0.9.dp, Panel10Crimson.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            CpuMode.entries.forEach { mode ->
                                val selected = mode == settings.cpuMode
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("overlay_cpu_${mode.name}")
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (selected) Panel10Crimson.copy(alpha = 0.45f) else Color.Transparent)
                                        .clickable { callbacks.onSelectCpuMode(mode); cpuMenuOpen = false }
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(mode.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = Color.White, maxLines = 1)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    TurboXPanel10VerticalEqualizer(
                        value = brightnessFraction,
                        isLeftBrightness = true,
                        testTag = "panel10_brightness_eq",
                        onValueChange = callbacks.onBrightnessChange,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(104.dp)
                            .align(Alignment.Start)
                            .padding(start = 2.dp, bottom = 2.dp)
                    )
                }
            }
        }

        // RIGHT WING CONTENT
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxHeight()
                .fillMaxWidth(0.325f)
                .safeDrawingPadding()
                .padding(end = 8.dp, top = 6.dp, bottom = 6.dp, start = 12.dp)
        ) {
            // Top Right Header Row: Chrome | X | Facebook | YouTube
            TurboXPanel10QuickAppRow(
                iconSize = 34.dp,
                onQuickApp = callbacks.onQuickApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            )

            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .fillMaxWidth(0.90f)
                    .height(0.9.dp)
                    .background(Panel10DividerWhite.copy(alpha = 0.72f))
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Body: [Inner RAM Vortex + Mode + Volume Equalizer] + [Outer 2-Col Square Tool Matrix]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Inner Right: RAM Vortex + Hex Mode Selector + Tapered Volume Equalizer
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .padding(top = 4.dp, start = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TurboXPanel10VortexGauge(
                        valueText = ramValueText,
                        unitText = null,
                        labelText = "RAM",
                        fillRatio = animatedRamRatio,
                        rotationPhase = 1f - vortexPhase,
                        surgeBoost = surgeAnim.value,
                        testTag = "panel10_ram_vortex",
                        deltaFlash = ramDeltaFlash.value,
                        lowRamMode = settings.lowRamOverlayMode,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    TurboXPanel10HexModePill(
                        text = ramModeLabel,
                        active = settings.turboXMode || settings.esportsModeEnabled,
                        testTag = "panel10_ram_mode_pill",
                        onClick = { ramMenuOpen = !ramMenuOpen; cpuMenuOpen = false },
                        modifier = Modifier.fillMaxWidth(0.92f)
                    )

                    AnimatedVisibility(visible = ramMenuOpen, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xEE14090C))
                                .border(0.9.dp, Panel10Crimson.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Panel10MiniMenuAction("Boost RAM Now", "panel10_ram_boost_now") {
                                boostSurgeTick++; callbacks.onBoostRam(); ramMenuOpen = false
                            }
                            Panel10MiniMenuAction(if (settings.turboXMode) "TURBO X: ON" else "TURBO X Mode", "overlay_tool_turbo_x") {
                                callbacks.onToggleTurboX(); ramMenuOpen = false
                            }
                            Panel10MiniMenuAction(if (settings.esportsModeEnabled) "Esports: ON" else "Esports Mode", "panel10_ram_esports") {
                                callbacks.onToggleEsportsMode(!settings.esportsModeEnabled); ramMenuOpen = false
                            }
                            Panel10MiniMenuAction("Clear Trash", "panel10_ram_clear") {
                                callbacks.onClearCache(); ramMenuOpen = false
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    TurboXPanel10VerticalEqualizer(
                        value = volumeFraction,
                        isLeftBrightness = false,
                        testTag = "panel10_volume_eq",
                        onValueChange = callbacks.onVolumeChange,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(104.dp)
                            .align(Alignment.End)
                            .padding(end = 2.dp, bottom = 2.dp)
                    )
                }

                // Outer Right 2-Column Square Tool Matrix (Screenshot Rows 1..5 exact)
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rightGridTiles.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            pair.forEach { tile ->
                                TurboXPanel10RightGridTile(
                                    label = tile.label,
                                    icon = tile.icon,
                                    active = tile.active,
                                    testTag = tile.testTag,
                                    badgeNumber = if (tile.id == "framerate") "${settings.frameRateTarget}" else null,
                                    badgeUnit = if (tile.id == "framerate") "Hz" else null,
                                    onClick = tile.onClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // CENTER ARENA: Completely open gameplay view + contextual inline drawers & telemetry pill
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.32f)
                .safeDrawingPadding()
                .padding(top = 8.dp, start = 4.dp, end = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, Panel10CrimsonBright, RoundedCornerShape(999.dp))
            }
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = Panel10CrimsonBright,
                    shape = RoundedCornerShape(10.dp),
                    onToggle = callbacks.onToggleStopwatch,
                    onReset = callbacks.onResetStopwatch
                )
            }
            if (showFrameDropBanner) {
                FrameDropAlertPill(
                    riskLevel = overlayPerfState.frameDropRisk.level,
                    onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                    onSnooze = callbacks.onSnoozeFrameDropWarning
                )
            }
            if (settings.dataPanelVisible) {
                Panel10CenterDataCard(telemetry = telemetry, onClose = callbacks.onToggleDataPanel)
            }
        }

        // Bottom-Center inline drawers (Voice FX, Quick Ctrl, Crosshair Picker) + subtle Hide Pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(if (voiceDrawerOpen || quickControlOpen || crosshairPickerOpen) 0.44f else 0.24f)
                .safeDrawingPadding()
                .padding(bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AnimatedVisibility(
                visible = voiceDrawerOpen || quickControlOpen || crosshairPickerOpen,
                enter = fadeIn(tween(160)) + expandVertically(tween(200)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(160))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 186.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xF00B0C12))
                        .border(1.dp, Panel10Crimson.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(6.dp)
                ) {
                    when {
                        voiceDrawerOpen -> VoiceOverlayPanel(voiceState, voicePresets, callbacks)
                        quickControlOpen -> Panel10QuickControlContent(
                            settings = settings,
                            brightnessFraction = brightnessFraction,
                            volumeFraction = volumeFraction,
                            crosshairSlots = crosshairSlots,
                            tacticalTimers = tacticalTimers,
                            networkRadar = networkRadar,
                            callbacks = callbacks
                        )
                        crosshairPickerOpen -> Panel10CrosshairConfigContent(
                            activeStyle = settings.crosshairStyle,
                            onSelectStyle = { callbacks.onSelectCrosshairStyle(it) },
                            onClose = { crosshairPickerOpen = false }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .testTag("overlay_hide_btn")
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xB80A0B0F))
                    .border(0.8.dp, Panel10Crimson.copy(alpha = 0.75f), RoundedCornerShape(999.dp))
                    .clickable { callbacks.onMinimizeClick() }
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Hide overlay", tint = Color.White, modifier = Modifier.size(13.dp))
                Text("HIDE", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp), color = Color.White)
            }
        }
    }
}

@Composable
private fun Panel10MiniMenuAction(label: String, testTag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0x55221216))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium), color = Color.White, maxLines = 1)
    }
}

@Composable
private fun Panel10CenterDataCard(telemetry: HardwareTelemetry, onClose: () -> Unit) {
    val fps = if (telemetry.actualFps > 0) "${telemetry.actualFps}" else "--"
    val temp = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "--"
    val ping = telemetry.pingMs?.let { "${it}ms" } ?: "--"
    Row(
        modifier = Modifier
            .testTag("panel10_data_panel_card")
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xDD0B0C12))
            .border(0.9.dp, Panel10Crimson.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("FPS $fps", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = EmeraldBright)
        Text(temp, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
        Text(ping, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = ElectricCyan)
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close data panel",
            tint = TextSecondary,
            modifier = Modifier.size(13.dp).clickable { onClose() }
        )
    }
}

@Composable
private fun Panel10QuickControlContent(
    settings: GameTurboSettings,
    brightnessFraction: Float,
    volumeFraction: Float,
    crosshairSlots: List<CrosshairSlotProfile>,
    tacticalTimers: List<TacticalTimerItem>,
    networkRadar: NetworkRadarSnapshot,
    callbacks: OverlayCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag("panel10_quick_ctrl_drawer"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, Panel10CrimsonBright, callbacks.onBrightnessChange)
        EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, ElectricCyan, callbacks.onVolumeChange)
        EsportsQuickAppBar(RoundedCornerShape(8.dp), callbacks)
        OverlayPluginTimersBar(Panel10CrimsonBright, RoundedCornerShape(8.dp))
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
private fun Panel10CrosshairConfigContent(
    activeStyle: CrosshairStyle,
    onSelectStyle: (CrosshairStyle) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag("panel10_crosshair_drawer"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SCREEN CENTER INDICATOR", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
            Icon(Icons.Rounded.Close, "Close", tint = TextSecondary, modifier = Modifier.size(14.dp).clickable { onClose() })
        }
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CrosshairStyle.entries.forEach { style ->
                val selected = style == activeStyle
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) Panel10Crimson else Panel10TileBg)
                        .border(0.8.dp, if (selected) Panel10CrimsonBright else CyberBorder, RoundedCornerShape(6.dp))
                        .clickable { onSelectStyle(style) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(style.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun TurboXPanel10PortraitLayout(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    cpuValueText: String,
    cpuUnitText: String,
    ramValueText: String,
    cpuModeLabel: String,
    ramModeLabel: String,
    mhzRatio: Float,
    ramRatio: Float,
    cpuDeltaFlash: Float,
    ramDeltaFlash: Float,
    vortexPhase: Float,
    surgeBoost: Float,
    brightnessFraction: Float,
    volumeFraction: Float,
    leftAllTools: List<DockToolTile>,
    rightGridTiles: List<DockToolTile>,
    voiceDrawerOpen: Boolean,
    quickControlOpen: Boolean,
    voiceState: VoiceEngineUiState,
    voicePresets: List<VoicePreset>,
    crosshairSlots: List<CrosshairSlotProfile>,
    tacticalTimers: List<TacticalTimerItem>,
    networkRadar: NetworkRadarSnapshot,
    autoBrightness: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    onBoostSurge: () -> Unit,
    onCloseDrawers: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Panel10WingBg)
                .border(1.4.dp, Panel10Crimson, RoundedCornerShape(14.dp))
                .padding(10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TurboXPanel10HeaderIconCircle(Icons.Rounded.Home, "Home", "panel10_btn_home", 32.dp, callbacks.onHomeClick)
                    TurboXPanel10HeaderIconCircle(Icons.Rounded.Settings, "Settings", "panel10_btn_settings", 32.dp, callbacks.onSettingsClick)
                    TurboXPanel10HeaderIconCircle(Icons.Rounded.SportsEsports, "Games", "panel10_btn_games", 32.dp, callbacks.onGamesClick)
                    TurboXPanel10HeaderIconCircle(Icons.Rounded.PowerSettingsNew, "Power", "panel10_btn_power", 32.dp, callbacks.onPowerExitClick)
                }
                Text("TURBO X 1.0", style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Panel10CrimsonBright)
            }
            if (statusMessage != null) OverlayStatusPill(statusMessage, Panel10CrimsonBright, RoundedCornerShape(999.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    TurboXPanel10VortexGauge(cpuValueText, cpuUnitText, "CPU", mhzRatio, vortexPhase, surgeBoost, "panel10_cpu_vortex", deltaFlash = cpuDeltaFlash, lowRamMode = settings.lowRamOverlayMode)
                    TurboXPanel10HexModePill(cpuModeLabel, settings.cpuMode != CpuMode.BALANCED, "panel10_cpu_mode_pill", {
                        val all = CpuMode.entries
                        callbacks.onSelectCpuMode(all[(all.indexOf(settings.cpuMode) + 1) % all.size])
                    })
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    TurboXPanel10VortexGauge(ramValueText, null, "RAM", ramRatio, 1f - vortexPhase, surgeBoost, "panel10_ram_vortex", deltaFlash = ramDeltaFlash, lowRamMode = settings.lowRamOverlayMode)
                    TurboXPanel10HexModePill(ramModeLabel, settings.turboXMode, "panel10_ram_mode_pill", {
                        onBoostSurge(); callbacks.onBoostRam()
                    })
                }
            }
            if (voiceDrawerOpen) VoiceOverlayPanel(voiceState, voicePresets, callbacks)
            if (quickControlOpen) Panel10QuickControlContent(settings, brightnessFraction, volumeFraction, crosshairSlots, tacticalTimers, networkRadar, callbacks)
            rightGridTiles.chunked(4).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { t ->
                        TurboXPanel10RightGridTile(t.label, t.icon, t.active, t.testTag, if (t.id == "framerate") "${settings.frameRateTarget}" else null, if (t.id == "framerate") "Hz" else null, t.onClick, Modifier.weight(1f))
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            leftAllTools.take(8).chunked(4).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { t ->
                        TurboXPanel10RightGridTile(t.label, t.icon, t.active, t.testTag, t.badgeText, null, t.onClick, Modifier.weight(1f))
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, Panel10CrimsonBright, callbacks.onBrightnessChange)
            EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, ElectricCyan, callbacks.onVolumeChange)
            TurboXPanel10QuickAppRow(34.dp, callbacks.onQuickApp, Modifier.fillMaxWidth())
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier
                    .testTag("overlay_hide_btn")
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xDD0A0B0F))
                    .border(1.dp, Panel10Crimson, RoundedCornerShape(999.dp))
                    .clickable { onCloseDrawers(); callbacks.onMinimizeClick() }
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, "Hide", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("HIDE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    }
}
