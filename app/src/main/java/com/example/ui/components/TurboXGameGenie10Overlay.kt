package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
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
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val active: Boolean,
    val testTag: String,
    val badgeText: String? = null,
    val showRedDot: Boolean = active,
    val onClick: () -> Unit
)

/**
 * Turbo X Game Genie 1.0 — Faithful ROG Game Genie bottom trapezoid console
 * with 3-stage video-matched entrance animation (laser wireframe trace ->
 * crown & X-Mode unfold with magenta/purple CPU/GPU corner flares ->
 * staggered icon materialization) and every real Turbo X 1.1 Dock feature.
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
    var toolPage by remember { mutableIntStateOf(0) } // 0 = Main 12 tools, 1 = Extended 1.1 Dock 12 tools
    var infoDrawerOpen by remember { mutableStateOf(false) }
    var voiceDrawerOpen by remember { mutableStateOf(false) }
    var boostSurgeTick by remember { mutableIntStateOf(0) }

    // Video-matched 3-stage entrance animation timeline (0f -> 1f)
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
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "genie_pulse_phase"
        )
        p
    } else 0.15f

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

    // Complete Turbo X 1.1 Dock feature catalog across Page 0 (photo-matched layout) & Page 1 (all remaining)
    val leftPage0 = listOf(
        GenieToolSpec("framerate", "Refresh rate", Icons.Rounded.AutoMode, settings.frameRateTarget > 60 || settings.highFpsModeEnabled, "overlay_tool_framerate", badgeText = "${settings.frameRateTarget}Hz", showRedDot = settings.frameRateTarget >= 90, onClick = callbacks.onCycleFrameRate),
        GenieToolSpec("real_info", "Real-time info", Icons.Rounded.Info, settings.dataPanelVisible, "overlay_tool_data_panel", onClick = callbacks.onToggleDataPanel),
        GenieToolSpec("capture", "X Capture", Icons.Rounded.Crop, false, "overlay_tile_screenshot", showRedDot = false, onClick = callbacks.onScreenshotInfo),
        GenieToolSpec("network", "Network switch", Icons.Rounded.Wifi, telemetry.pingMs != null, "overlay_tool_ping", showRedDot = true, onClick = callbacks.onPingTest),
        GenieToolSpec("nav_block", "Navigation block", Icons.Rounded.TouchApp, settings.edgeMistouchGuard, "overlay_tool_edge_guard", onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }),
        GenieToolSpec("no_alerts", "No alerts", Icons.Rounded.NotificationsOff, settings.notificationMuteMode, "overlay_tile_no_notif", onClick = callbacks.onToggleNoNotifications)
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
        GenieToolSpec("clean", "Deep Clean", Icons.Rounded.CleaningServices, false, "overlay_tool_storage_clean", showRedDot = false, onClick = {
            boostSurgeTick++
            (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)()
        }),
        GenieToolSpec("macro", "Macro", Icons.Rounded.Gamepad, settings.keyMapTriggerVisible, "overlay_tool_keymap", onClick = callbacks.onToggleKeyMap),
        GenieToolSpec("edges", "Blocked touch", Icons.Rounded.Shield, settings.frameDropProtectionEnabled, "overlay_tool_drop_guard", showRedDot = settings.frameDropProtectionEnabled, onClick = {
            (callbacks.onOneTapDropGuard ?: { callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled) })()
        }),
        GenieToolSpec("audio_pro", if (settings.eqPreset == EqPreset.OFF) "Audio Pro" else settings.eqPreset.label, Icons.Rounded.GraphicEq, settings.effectSoundEnabled, "overlay_tool_audio_pro", onClick = callbacks.onToggleEffectSound)
    )

    val leftPage1 = listOf(
        GenieToolSpec("cooling", "Cool Boost", Icons.Rounded.AcUnit, overlayPerfState.xCoolingEngineActive, "overlay_tool_cooling", onClick = {
            (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })()
        }),
        GenieToolSpec("esports", "Esports", Icons.Rounded.SportsEsports, settings.esportsModeEnabled, "overlay_tool_esports", onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }),
        GenieToolSpec("perf_boost", "Perf Boost", Icons.Rounded.Bolt, settings.performanceBoostActive, "overlay_tool_perf_boost", onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }),
        GenieToolSpec("fps60", "60 FPS", Icons.Rounded.Speed, settings.fps60StableEnabled, "overlay_tool_fps60", onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }),
        GenieToolSpec("fps_opt", "FPS Opt", Icons.Rounded.Tune, settings.fpsOptimizationTarget > 0, "overlay_tool_fps_opt", badgeText = if (settings.fpsOptimizationTarget > 0) "${settings.fpsOptimizationTarget}" else "OPT", onClick = {
            val custom = callbacks.onOneTapCycleFpsOpt
            if (custom != null) custom() else {
                val next = when (settings.fpsOptimizationTarget) { 0 -> 60; 60 -> 90; 90 -> 120; else -> 0 }
                callbacks.onSetFpsOptDisplayConsent(true)
                callbacks.onSelectFpsOptTarget(next)
            }
        }),
        GenieToolSpec("active_hud", "ActiveHUD", Icons.Rounded.MonitorHeart, settings.activeInfoHud, "overlay_tool_active_info", onClick = callbacks.onToggleActiveInfo)
    )
    val rightPage1 = listOf(
        GenieToolSpec("zoom", "Scope Zoom", Icons.Rounded.ZoomIn, settings.screenZoomEnabled, "overlay_tool_zoom", onClick = callbacks.onToggleScreenZoom),
        GenieToolSpec("color", settings.screenColorMode.label, Icons.Rounded.ColorLens, settings.screenColorMode != ScreenColorMode.DEFAULT, "overlay_tool_screen_color", onClick = callbacks.onCycleScreenColor),
        GenieToolSpec("dnd", "No Calls", Icons.Rounded.PhoneDisabled, settings.dndMode, "overlay_tile_dnd", onClick = callbacks.onToggleDnd),
        GenieToolSpec("stopwatch", "Stopwatch", Icons.Rounded.Timer, isStopwatchRunning || stopwatchSeconds > 0L, "overlay_tool_stopwatch", onClick = callbacks.onToggleStopwatch),
        GenieToolSpec("afk_dim", "AFK Dim", Icons.Rounded.Brightness2, settings.afkDimmerActive, "overlay_tile_afk_dimmer", onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }),
        GenieToolSpec("fix_120hz", "120Hz Lock", Icons.Rounded.MyLocation, settings.systemRefreshLockEnabled, "overlay_tool_120hz_fix", onClick = { callbacks.onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled) })
    )

    val activeLeft = if (toolPage == 0) leftPage0 else leftPage1
    val activeRight = if (toolPage == 0) rightPage0 else rightPage1

    val genieConsole: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod
                .safeDrawingPadding()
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

            // Inline Info / Quick Control drawer (from crown (i) button or bottom gear icon)
            AnimatedVisibility(visible = infoDrawerOpen, enter = expandVertically(tween(200)) + fadeIn(tween(180)), exit = shrinkVertically(tween(160)) + fadeOut(tween(140))) {
                Box(modifier = Modifier.heightIn(max = if (isWideLandscape) 140.dp else 300.dp).verticalScroll(rememberScrollState())) {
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

            // Inline Voice FX drawer (from Voice FX tool or bottom-left Armoury mark)
            AnimatedVisibility(visible = voiceDrawerOpen, enter = expandVertically(tween(200)) + fadeIn(tween(180)), exit = shrinkVertically(tween(160)) + fadeOut(tween(140))) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .heightIn(max = if (isWideLandscape) 140.dp else 300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    VoiceOverlayPanel(voiceState, voicePresets, callbacks)
                }
            }

            // Optional floating real-time info chip right above crown when toggled
            if (settings.dataPanelVisible && !infoDrawerOpen && !voiceDrawerOpen) {
                GenieMiniTelemetryPill(telemetry, onClose = callbacks.onToggleDataPanel)
                Spacer(Modifier.height(2.dp))
            }

            if (isWideLandscape) {
                // Signature ROG Game Genie Landscape Trapezoid Cockpit
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("overlay_genie10_root"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top crimson collapse tab with downward chevron
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = crownAlpha
                            translationY = (1f - crownAlpha) * 26f
                        }
                    ) {
                        GenieTopCollapseTab(onClick = { infoDrawerOpen = false; voiceDrawerOpen = false; callbacks.onMinimizeClick() })
                    }

                    // Upper raised crown bar (Pill toggle + 4 mode rings)
                    GenieUpperCrownBar(
                        activeCpuMode = settings.cpuMode,
                        infoDrawerOpen = infoDrawerOpen,
                        voiceDrawerOpen = voiceDrawerOpen,
                        onSelectToolsTab = { infoDrawerOpen = false; voiceDrawerOpen = false },
                        onToggleInfoTab = { infoDrawerOpen = !infoDrawerOpen; if (infoDrawerOpen) voiceDrawerOpen = false },
                        onSelectCpuMode = { mode -> boostSurgeTick++; callbacks.onSelectCpuMode(mode) },
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .graphicsLayer {
                                alpha = crownAlpha
                                translationY = (1f - crownAlpha) * 34f
                                scaleX = 0.88f + crownAlpha * 0.12f
                            }
                    )

                    // Lower main trapezoid wing chassis overlapping crown bottom edge seamlessly
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(164.dp)
                            .graphicsLayer {
                                translationY = (1f - master) * 42f
                            }
                    ) {
                        GenieChassisCanvas(
                            wireframeProgress = wireframeProgress,
                            fillAlpha = chassisFillAlpha,
                            flareProgress = flareProgress,
                            pulsePhase = pulsePhase,
                            boostSurge = boostSurge.value,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Center arched X-MODE crimson ribbon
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

                        // Inner content row (Left CPU Wing | Center Brand Core | Right GPU Wing)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 26.dp, end = 26.dp, top = 22.dp, bottom = 6.dp)
                                .graphicsLayer { alpha = iconProgress },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Wing: CPU corner badge + 2x3 tool grid
                            Box(modifier = Modifier.weight(1.16f).fillMaxSize()) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(start = 34.dp, end = 6.dp),
                                    verticalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    activeLeft.chunked(3).forEach { rowTools ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                            rowTools.forEach { t ->
                                                GenieWingToolCircle(t.label, t.icon, t.active, t.testTag, t.badgeText, t.showRedDot, 31.dp, t.onClick, Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                GenieCornerHardwareBadge(
                                    label = "CPU",
                                    subtitle = "${telemetry.cpuFreqMHz}MHz",
                                    accent = GenieCrimsonBright,
                                    testTag = "genie_cpu_badge",
                                    onClick = { boostSurgeTick++; callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) },
                                    modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 12.dp)
                                )
                            }

                            // Center Core Column: Time + Battery, GAME GENIE emblem, Armoury mark + Gear
                            Column(
                                modifier = Modifier.weight(0.86f).fillMaxSize().padding(top = 6.dp, bottom = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Status bar: clock + green diagonal battery + %
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.testTag("genie_status_row")
                                ) {
                                    Text(clockText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium), color = Color(0xFFDCE2F0), maxLines = 1)
                                    GenieSegmentedBatteryBar(telemetry.batteryPercent)
                                    Text("${telemetry.batteryPercent}%", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold), color = Color(0xFFDCE2F0), maxLines = 1)
                                }

                                GenieBrandEmblem(compact = false)

                                // Bottom control row: Armoury A (Voice FX) | Page Switch (1/2) | Settings gear (Quick Ctrl)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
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
                                            .testTag("genie_page_switch")
                                            .minimumInteractiveComponentSize()
                                            .clickable { toolPage = if (toolPage == 0) 1 else 0 },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(Color(0xBB190A0E))
                                                .border(0.8.dp, GenieCrimson.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                                .padding(horizontal = 9.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Rounded.SwapHoriz, "Switch tool page", tint = GenieCrimsonBright, modifier = Modifier.size(11.dp))
                                            Text("${toolPage + 1}/2", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold), color = Color.White)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .testTag("update11_quick_control_pill")
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                infoDrawerOpen = !infoDrawerOpen
                                                if (infoDrawerOpen) voiceDrawerOpen = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (infoDrawerOpen) GenieCrimson.copy(alpha = 0.35f) else Color.Transparent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Settings, "Quick control settings", tint = Color.White, modifier = Modifier.size(17.dp))
                                        }
                                    }
                                }
                            }

                            // Right Wing: 2x3 tool grid + GPU corner badge
                            Box(modifier = Modifier.weight(1.16f).fillMaxSize()) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(start = 6.dp, end = 34.dp),
                                    verticalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    activeRight.chunked(3).forEach { rowTools ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                            rowTools.forEach { t ->
                                                GenieWingToolCircle(t.label, t.icon, t.active, t.testTag, t.badgeText, t.showRedDot, 31.dp, t.onClick, Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                GenieCornerHardwareBadge(
                                    label = "GPU",
                                    subtitle = "RAM ${telemetry.ramUsedPercent}%",
                                    accent = GenieCrimsonBright,
                                    testTag = "genie_gpu_badge",
                                    onClick = { boostSurgeTick++; callbacks.onBoostRam() },
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Clean Responsive Portrait Mode preserving the exact ROG Game Genie identity
                GeniePortraitConsole(
                    xModeLabel = xModeLabel,
                    clockText = clockText,
                    settings = settings,
                    telemetry = telemetry,
                    toolPage = toolPage,
                    activeTools = activeLeft + activeRight,
                    infoDrawerOpen = infoDrawerOpen,
                    voiceDrawerOpen = voiceDrawerOpen,
                    wireframeProgress = wireframeProgress,
                    chassisFillAlpha = chassisFillAlpha,
                    flareProgress = flareProgress,
                    pulsePhase = pulsePhase,
                    boostSurge = boostSurge.value,
                    onSelectCpuMode = { mode -> boostSurgeTick++; callbacks.onSelectCpuMode(mode) },
                    onTogglePage = { toolPage = if (toolPage == 0) 1 else 0 },
                    onSelectToolsTab = { infoDrawerOpen = false; voiceDrawerOpen = false },
                    onToggleInfoTab = { infoDrawerOpen = !infoDrawerOpen; if (infoDrawerOpen) voiceDrawerOpen = false },
                    onToggleVoiceTab = { voiceDrawerOpen = !voiceDrawerOpen; if (voiceDrawerOpen) infoDrawerOpen = false },
                    onMinimize = { infoDrawerOpen = false; voiceDrawerOpen = false; callbacks.onMinimizeClick() }
                )
            }
        }
    }

    if (compactWindowMode) {
        Box(modifier = Modifier.wrapContentSize(), contentAlignment = Alignment.BottomCenter) {
            genieConsole(Modifier)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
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

@Composable
private fun GenieMiniTelemetryPill(telemetry: HardwareTelemetry, onClose: () -> Unit) {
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
        Text("FPS ${telemetry.actualFps}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = EmeraldBright)
        Text("CPU ${telemetry.cpuFreqMHz}MHz", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
        Text("RAM ${telemetry.ramUsedPercent}%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = CyberAmber)
        Text(String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius), style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = ElectricCyan)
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
private fun GenieQuickActionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, tag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .size(28.dp)
            .clip(CircleShape)
            .background(Color(0xFF1A1216))
            .border(0.8.dp, CyberBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = Color.White, modifier = Modifier.size(14.dp)) }
}

@Composable
private fun GenieMiniChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, tag: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) GenieCrimson.copy(alpha = 0.4f) else Color(0xFF1A1519))
            .border(0.9.dp, if (active) GenieCrimsonBright else CyberBorder, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = Color.White, maxLines = 1)
    }
}

@Composable
private fun GeniePortraitConsole(
    xModeLabel: String,
    clockText: String,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    toolPage: Int,
    activeTools: List<GenieToolSpec>,
    infoDrawerOpen: Boolean,
    voiceDrawerOpen: Boolean,
    wireframeProgress: Float,
    chassisFillAlpha: Float,
    flareProgress: Float,
    pulsePhase: Float,
    boostSurge: Float,
    onSelectCpuMode: (CpuMode) -> Unit,
    onTogglePage: () -> Unit,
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
            modifier = Modifier.fillMaxWidth(0.94f)
        )
        Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
            GenieChassisCanvas(wireframeProgress, chassisFillAlpha, flareProgress, pulsePhase, boostSurge, Modifier.fillMaxSize())
            GenieXModeRibbon(xModeLabel, {
                onSelectCpuMode(CpuMode.entries[(CpuMode.entries.indexOf(settings.cpuMode) + 1) % CpuMode.entries.size])
            }, Modifier.align(Alignment.TopCenter).offset(y = (-2).dp))
            Column(
                modifier = Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 10.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(clockText, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCE2F0))
                    GenieSegmentedBatteryBar(telemetry.batteryPercent)
                    Text("${telemetry.batteryPercent}%", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCE2F0))
                }
                GenieBrandEmblem(compact = true)
                activeTools.chunked(4).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { t -> GenieWingToolCircle(t.label, t.icon, t.active, t.testTag, t.badgeText, t.showRedDot, 30.dp, t.onClick, Modifier.weight(1f)) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    GenieArmouryMark(voiceDrawerOpen, onToggleVoiceTab)
                    Text("${toolPage + 1}/2", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.testTag("genie_page_switch").clickable(onClick = onTogglePage).padding(horizontal = 8.dp, vertical = 4.dp))
                    Icon(Icons.Rounded.Settings, "Quick control", tint = Color.White, modifier = Modifier.size(18.dp).testTag("update11_quick_control_pill").clickable(onClick = onToggleInfoTab))
                }
            }
        }
    }
}
