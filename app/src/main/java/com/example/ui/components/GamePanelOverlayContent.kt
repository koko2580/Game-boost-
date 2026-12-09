package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.safeDrawingPadding
import com.example.data.AudioFxEngineStatus
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.ScreenColorMode
import com.example.data.StoragePressureLevel
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemRefreshLockState
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

data class OverlayCallbacks(
    val onHomeClick: () -> Unit,
    val onSettingsClick: () -> Unit,
    val onGamesClick: () -> Unit,
    val onPowerExitClick: () -> Unit,
    val onMinimizeClick: () -> Unit,
    val onSelectCpuMode: (CpuMode) -> Unit,
    val onCycleFrameRate: () -> Unit,
    val onBoostRam: () -> Unit,
    val onClearCache: () -> Unit,
    val onPingTest: () -> Unit,
    val onToggleStopwatch: () -> Unit,
    val onResetStopwatch: () -> Unit,
    val onToggleActiveInfo: () -> Unit,
    val onToggleTurboX: () -> Unit,
    val onToggleDataPanel: () -> Unit,
    val onCycleCrosshair: () -> Unit,
    val onCycleScreenColor: () -> Unit,
    val onToggleScreenZoom: () -> Unit,
    val onToggleBackgroundControl: () -> Unit,
    val onToggleEffectSound: () -> Unit,
    val onToggleScreenScaling: () -> Unit,
    val onToggleKeyMap: () -> Unit,
    val onBrightnessChange: (Float) -> Unit,
    val onVolumeChange: (Float) -> Unit,
    val onToggleAutoRotate: () -> Unit,
    val onToggleAutoBrightness: () -> Unit,
    val onToggleNoNotifications: () -> Unit,
    val onToggleDnd: () -> Unit,
    val onOpenWifi: () -> Unit,
    val onScreenshotInfo: () -> Unit,
    val onQuickApp: (List<String>, String) -> Unit,
    // Gaming Overlay Performance Update (7 New Features)
    val onToggleCoolingEngine: (Boolean) -> Unit = {},
    val onApplyCoolingPrep: () -> Unit = {},
    val onToggleEsportsMode: (Boolean) -> Unit = {},
    val onToggle60FpsStable: (Boolean) -> Unit = {},
    val onTogglePerformanceBoost: (Boolean) -> Unit = {},
    val onToggleFrameDropProtection: (Boolean) -> Unit = {},
    val onSnoozeFrameDropWarning: () -> Unit = {},
    val onApplyFrameDropMitigation: () -> Unit = {},
    val onSelectFpsOptTarget: (Int) -> Unit = {},
    val onSetFpsOptDisplayConsent: (Boolean) -> Unit = {},
    val onConfigureHighFps: (Boolean, Int) -> Unit = { _, _ -> },
    val onOpenDisplaySettings: () -> Unit = {},
    val onOpenBatterySaverSettings: () -> Unit = {},
    val onOpenSoundSettings: () -> Unit = {},
    val onOpenAppSettings: () -> Unit = {},
    // Pro Features 7, 8, 9
    val onSelectCrosshairStyle: (CrosshairStyle) -> Unit = {},
    val onUpdateCrosshairConfig: (Int?, Float?, Float?, Int?, Int?) -> Unit = { _, _, _, _, _ -> },
    val onResetCrosshair: () -> Unit = {},
    val onToggleEdgeMistouchGuard: (Boolean) -> Unit = {},
    val onSetAfkDimmerActive: (Boolean) -> Unit = {},
    val onApplyAudioPro: (Boolean, EqPreset, Float, Boolean) -> Unit = { _, _, _, _ -> },
    val onPlayAudioTestTone: () -> Unit = {},
    val onRefreshStorageHealth: () -> Unit = {},
    val onRunPreLaunchStorageClean: () -> Unit = {},
    // Unified 1-Tap Overlay Execution Hooks (no nested dialogs)
    val onOneTapCooling: (() -> Unit)? = null,
    val onOneTapDropGuard: (() -> Unit)? = null,
    val onOneTapStorageClean: (() -> Unit)? = null,
    // 120Hz Anti-Drop Suite (Features 1, 3, 6, 7)
    val onToggleSystemRefreshLock: (Boolean) -> Unit = {},
    val onToggleOverlaySurfaceVote: (Boolean) -> Unit = {},
    val onToggleAdpfContinuousGuard: (Boolean) -> Unit = {},
    val onToggleGameChecklistStep: (String, String) -> Unit = { _, _ -> },
    val onOpenXiaomiRefreshSettings: () -> Unit = {},
    val onOpenGameBatterySettings: (String?) -> Unit = {}
)

@Composable
fun GamePanelOverlayContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier,
    performanceStatus: PerformanceEngineStatus = PerformanceEngineStatus(),
    overlayPerfState: GamingOverlayPerfUiState = GamingOverlayPerfUiState(),
    audioFxStatus: AudioFxEngineStatus = AudioFxEngineStatus(),
    storageHealth: StorageRamHealthSnapshot = StorageRamHealthSnapshot(),
    refreshLockState: SystemRefreshLockState = SystemRefreshLockState(),
    activeGamePackage: String? = null,
    activeGameLabel: String? = null
) {
    val palette = LocalTurboAccent.current
    val haptics = LocalHapticFeedback.current
    val isClassic = settings.gamePanelStyle == GamePanelStyle.CLASSIC
    val panelAccent = if (isClassic) CyberAmber else palette.accent
    val cpuRingColor = cpuModeColor(settings.cpuMode, panelAccent)

    var show120HzAssistant by remember { mutableStateOf(false) }
    var keyL1X by remember { mutableFloatStateOf(-70f) }
    var keyL1Y by remember { mutableFloatStateOf(0f) }
    var keyR1X by remember { mutableFloatStateOf(70f) }
    var keyR1Y by remember { mutableFloatStateOf(0f) }

    val esportsBorderAlpha = if (settings.esportsModeEnabled && !settings.lowRamOverlayMode) {
        val inf = rememberInfiniteTransition(label = "esports_overlay_border")
        val a by inf.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "esports_border_alpha"
        )
        a
    } else if (settings.esportsModeEnabled) {
        0.55f
    } else {
        0f
    }

    val leftTools = remember(
        overlayPerfState.xCoolingEngineActive,
        telemetry.batteryTempCelsius,
        settings.esportsModeEnabled,
        settings.fps60StableEnabled,
        settings.performanceBoostActive,
        settings.frameDropProtectionEnabled,
        settings.edgeMistouchGuard,
        telemetry.pingMs,
        settings.reducePingEnabled,
        settings.backgroundControlEnabled,
        isStopwatchRunning,
        stopwatchSeconds,
        settings.activeInfoHud,
        settings.eqPreset,
        settings.effectSoundEnabled,
        settings.screenScalingWide,
        settings.keyMapTriggerVisible,
        settings.turboXMode,
        settings.dataPanelVisible,
        settings.crosshairStyle,
        settings.screenColorMode,
        settings.screenZoomEnabled,
        settings.zoomScale,
        settings.systemRefreshLockEnabled,
        settings.overlaySurfaceVoteEnabled,
        settings.adpfContinuousGuardEnabled,
        callbacks
    ) {
        listOf(
            WingToolItem(
                id = "cooling",
                label = if (overlayPerfState.xCoolingEngineActive) "Cool ${telemetry.batteryTempCelsius.toInt()}°" else "Cooling",
                icon = Icons.Rounded.AcUnit,
                isActive = overlayPerfState.xCoolingEngineActive,
                testTag = "overlay_tool_cooling",
                onClick = {
                    (callbacks.onOneTapCooling ?: {
                        callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive)
                    })()
                }
            ),
            WingToolItem(
                id = "esports",
                label = "Esports",
                icon = Icons.Rounded.SportsEsports,
                isActive = settings.esportsModeEnabled,
                testTag = "overlay_tool_esports",
                onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }
            ),
            WingToolItem(
                id = "fps60_stable",
                label = "60 FPS",
                icon = Icons.Rounded.Speed,
                isActive = settings.fps60StableEnabled,
                testTag = "overlay_tool_fps60",
                onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }
            ),
            WingToolItem(
                id = "perf_boost",
                label = "Perf Boost",
                icon = Icons.Rounded.Bolt,
                isActive = settings.performanceBoostActive,
                testTag = "overlay_tool_perf_boost",
                onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }
            ),
            WingToolItem(
                id = "fix_120hz",
                label = "120Hz Fix",
                icon = Icons.Rounded.Tune,
                isActive = settings.systemRefreshLockEnabled ||
                    settings.overlaySurfaceVoteEnabled ||
                    settings.adpfContinuousGuardEnabled,
                testTag = "overlay_tool_120hz_fix",
                onClick = { show120HzAssistant = true }
            ),
            WingToolItem(
                id = "drop_guard",
                label = "Drop Guard",
                icon = Icons.Rounded.Shield,
                isActive = settings.frameDropProtectionEnabled,
                testTag = "overlay_tool_drop_guard",
                onClick = {
                    (callbacks.onOneTapDropGuard ?: {
                        callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled)
                    })()
                }
            ),
            WingToolItem(
                id = "turbo_x",
                label = "Turbo X",
                icon = Icons.Rounded.RocketLaunch,
                isActive = settings.turboXMode,
                testTag = "overlay_tool_turbo_x",
                onClick = callbacks.onToggleTurboX
            ),
            WingToolItem(
                id = "crosshair",
                label = if (settings.crosshairStyle == CrosshairStyle.NONE) "Aim Off" else "Aim: ${settings.crosshairStyle.label}",
                icon = Icons.Rounded.MyLocation,
                isActive = settings.crosshairStyle.ordinal > 0,
                testTag = "overlay_tool_crosshair",
                onClick = callbacks.onCycleCrosshair
            ),
            WingToolItem(
                id = "edge_guard",
                label = "Edge Guard",
                icon = Icons.Rounded.TouchApp,
                isActive = settings.edgeMistouchGuard,
                testTag = "overlay_tool_edge_guard",
                onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }
            ),
            WingToolItem(
                id = "effect_sound",
                label = if (settings.eqPreset == EqPreset.OFF) "Audio Pro" else settings.eqPreset.label,
                icon = Icons.Rounded.GraphicEq,
                isActive = settings.effectSoundEnabled && settings.eqPreset != EqPreset.OFF,
                testTag = "overlay_tool_audio_pro",
                onClick = callbacks.onToggleEffectSound
            ),
            WingToolItem(
                id = "zoom",
                label = if (settings.screenZoomEnabled) "Zoom ${settings.zoomScale}x" else "Scope Zoom",
                icon = Icons.Rounded.ZoomIn,
                isActive = settings.screenZoomEnabled,
                testTag = "overlay_tool_zoom",
                onClick = callbacks.onToggleScreenZoom
            ),
            WingToolItem(
                id = "screen_color",
                label = if (settings.screenColorMode == ScreenColorMode.DEFAULT) "Color FX" else settings.screenColorMode.label,
                icon = Icons.Rounded.ColorLens,
                isActive = settings.screenColorMode != ScreenColorMode.DEFAULT,
                testTag = "overlay_tool_screen_color",
                onClick = callbacks.onCycleScreenColor
            ),
            WingToolItem(
                id = "keymap",
                label = "KeyMap L/R",
                icon = Icons.Rounded.Gamepad,
                isActive = settings.keyMapTriggerVisible,
                testTag = "overlay_tool_keymap",
                onClick = callbacks.onToggleKeyMap
            ),
            WingToolItem(
                id = "ping",
                label = telemetry.pingMs?.let { "Ping ${it}ms" } ?: "Reduce Ping",
                icon = Icons.Rounded.NetworkCheck,
                isActive = settings.reducePingEnabled,
                testTag = "overlay_tool_ping",
                onClick = callbacks.onPingTest
            ),
            WingToolItem(
                id = "bg",
                label = "Background",
                icon = Icons.Rounded.Apps,
                isActive = settings.backgroundControlEnabled,
                testTag = "overlay_tool_bg",
                onClick = callbacks.onToggleBackgroundControl
            ),
            WingToolItem(
                id = "active_info",
                label = "Active HUD",
                icon = Icons.Rounded.MonitorHeart,
                isActive = settings.activeInfoHud,
                testTag = "overlay_tool_active_info",
                onClick = callbacks.onToggleActiveInfo
            ),
            WingToolItem(
                id = "data_panel",
                label = "Data Panel",
                icon = Icons.Rounded.Memory,
                isActive = settings.dataPanelVisible,
                testTag = "overlay_tool_data_panel",
                onClick = callbacks.onToggleDataPanel
            ),
            WingToolItem(
                id = "stopwatch",
                label = "Stopwatch",
                icon = Icons.Rounded.Timer,
                isActive = isStopwatchRunning || stopwatchSeconds > 0,
                testTag = "overlay_tool_stopwatch",
                onClick = callbacks.onToggleStopwatch
            ),
            WingToolItem(
                id = "screen_scale",
                label = "Scaling",
                icon = Icons.Rounded.AspectRatio,
                isActive = settings.screenScalingWide,
                testTag = "overlay_tool_screen_scale",
                onClick = callbacks.onToggleScreenScaling
            )
        )
    }

    val rightTiles = remember(
        autoRotate,
        settings.notificationMuteMode,
        autoBrightness,
        settings.frameRateTarget,
        settings.highFpsModeEnabled,
        settings.afkDimmerActive,
        storageHealth.pressureLevel,
        telemetry.wifiLinkMbps,
        telemetry.networkType,
        settings.totalBoostCount,
        settings.dndMode,
        callbacks
    ) {
        listOf(
            RightTileItem(
                id = "frame_rate",
                label = "High FPS",
                icon = null,
                customBadgeText = "${settings.frameRateTarget}Hz",
                isActive = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                testTag = "overlay_tile_frame_rate",
                onClick = callbacks.onCycleFrameRate
            ),
            RightTileItem(
                id = "clear_trash",
                label = "Deep Clean",
                icon = Icons.Rounded.CleaningServices,
                customBadgeText = null,
                isActive = storageHealth.pressureLevel != StoragePressureLevel.HEALTHY,
                testTag = "overlay_tile_storage_clean",
                onClick = {
                    (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)()
                }
            ),
            RightTileItem(
                id = "afk_dimmer",
                label = "AFK Dim",
                icon = Icons.Rounded.Brightness2,
                customBadgeText = null,
                isActive = settings.afkDimmerActive,
                testTag = "overlay_tile_afk_dimmer",
                onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }
            ),
            RightTileItem(
                id = "booster",
                label = "RAM Boost",
                icon = Icons.Rounded.RocketLaunch,
                customBadgeText = null,
                isActive = settings.totalBoostCount > 0,
                testTag = "overlay_tile_ram_boost",
                onClick = callbacks.onBoostRam
            ),
            RightTileItem(
                id = "no_notif",
                label = "Mute Notif",
                icon = Icons.Rounded.NotificationsOff,
                customBadgeText = null,
                isActive = settings.notificationMuteMode,
                testTag = "overlay_tile_no_notif",
                onClick = callbacks.onToggleNoNotifications
            ),
            RightTileItem(
                id = "dnd",
                label = "Do Not Disturb",
                icon = Icons.Rounded.DarkMode,
                customBadgeText = null,
                isActive = settings.dndMode,
                testTag = "overlay_tile_dnd",
                onClick = callbacks.onToggleDnd
            ),
            RightTileItem(
                id = "auto_rotate",
                label = "Auto Rotate",
                icon = Icons.Rounded.ScreenRotation,
                customBadgeText = null,
                isActive = autoRotate,
                testTag = "overlay_tile_auto_rotate",
                onClick = callbacks.onToggleAutoRotate
            ),
            RightTileItem(
                id = "auto_light",
                label = "AutoLight",
                icon = Icons.Rounded.BrightnessAuto,
                customBadgeText = null,
                isActive = autoBrightness,
                testTag = "overlay_tile_auto_light",
                onClick = callbacks.onToggleAutoBrightness
            ),
            RightTileItem(
                id = "wifi",
                label = telemetry.wifiLinkMbps?.let { "${it}Mbps" } ?: "Wi-Fi",
                icon = Icons.Rounded.Wifi,
                customBadgeText = null,
                isActive = telemetry.networkType != "Offline",
                testTag = "overlay_tile_wifi",
                onClick = callbacks.onOpenWifi
            ),
            RightTileItem(
                id = "screenshot",
                label = "Capture",
                icon = Icons.Rounded.Crop,
                customBadgeText = null,
                isActive = false,
                testTag = "overlay_tile_screenshot",
                onClick = callbacks.onScreenshotInfo
            )
        )
    }

    val screenTintColor = when (settings.screenColorMode) {
        ScreenColorMode.DEFAULT -> Color.Transparent
        ScreenColorMode.VIVID -> Color(0x18FF2438)
        ScreenColorMode.NIGHT_VISION -> Color(0x2200E5FF)
        ScreenColorMode.WARM_EYE -> Color(0x24FFB300)
    }

    val cpuDisplayValue = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) {
        String.format(Locale.US, "%.2f", telemetry.cpuFreqMHz / 1000f)
    } else {
        "${telemetry.cpuFreqMHz}"
    }
    val cpuDisplayUnit = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) "GHz" else "MHz"

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(screenTintColor)
    ) {
        val isWideLandscape = maxWidth >= 520.dp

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
            accentColor = panelAccent
        )

        if (settings.screenZoomEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(118.dp)
                    .graphicsLayer(
                        scaleX = 1f + (settings.zoomScale - 1f) * 0.14f,
                        scaleY = 1f + (settings.zoomScale - 1f) * 0.14f
                    )
                    .border(2.dp, ElectricCyan.copy(alpha = 0.85f), CircleShape)
                    .background(ElectricCyan.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "${settings.zoomScale}x SCOPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        when (settings.gamePanelStyle) {
            GamePanelStyle.ROG_STYLE -> {
                RogArmouryOverlayContent(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    leftTools = leftTools,
                    rightTiles = rightTiles,
                    callbacks = callbacks,
                    primaryAccent = Color(0xFFFF1744),
                    deepAccent = Color(0xFF9E0B22),
                    rootTag = "overlay_rog_root"
                )
            }
            GamePanelStyle.NEW -> {
                RogArmouryOverlayContent(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    leftTools = leftTools,
                    rightTiles = rightTiles,
                    callbacks = callbacks,
                    primaryAccent = palette.accent,
                    deepAccent = palette.accentDeep,
                    rootTag = "overlay_new_root"
                )
            }
            GamePanelStyle.XIAOMI_STYLE -> {
                XiaomiHyperOverlayContent(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    leftTools = leftTools,
                    rightTiles = rightTiles,
                    callbacks = callbacks
                )
            }
            GamePanelStyle.REDMAGIC_STYLE -> {
                RedMagicCyberOverlayContent(
                    isWideLandscape = isWideLandscape,
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    leftTools = leftTools,
                    rightTiles = rightTiles,
                    callbacks = callbacks
                )
            }
            GamePanelStyle.APEX_HOLO -> {
                ApexHoloOverlayContent(
                    isWideLandscape = isWideLandscape,
                    activeGameLabel = activeGameLabel,
                    settings = settings,
                    telemetry = telemetry,
                    storageHealth = storageHealth,
                    refreshLockState = refreshLockState,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    leftTools = leftTools,
                    rightTiles = rightTiles,
                    callbacks = callbacks
                )
            }
            GamePanelStyle.CLASSIC -> {
                CyberWingHalfOverlayContent(
                    isWideLandscape = isWideLandscape,
                    isClassic = isClassic,
                    panelAccent = panelAccent,
                    cpuRingColor = cpuRingColor,
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    brightnessFraction = brightnessFraction,
                    volumeFraction = volumeFraction,
                    stopwatchSeconds = stopwatchSeconds,
                    isStopwatchRunning = isStopwatchRunning,
                    statusMessage = statusMessage,
                    leftTools = leftTools,
                    rightTiles = rightTiles,
                    callbacks = callbacks
                )
            }
        }

        if (settings.keyMapTriggerVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(keyL1X.roundToInt(), keyL1Y.roundToInt()) }
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(panelAccent.copy(alpha = 0.45f))
                    .border(2.dp, panelAccent, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            keyL1X += drag.x
                            keyL1Y += drag.y
                        }
                    }
                    .clickable { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                contentAlignment = Alignment.Center
            ) {
                Text("L1", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(keyR1X.roundToInt(), keyR1Y.roundToInt()) }
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(ElectricCyan.copy(alpha = 0.42f))
                    .border(2.dp, ElectricCyan, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            keyR1X += drag.x
                            keyR1Y += drag.y
                        }
                    }
                    .clickable { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                contentAlignment = Alignment.Center
            ) {
                Text("R1", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (esportsBorderAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, panelAccent.copy(alpha = esportsBorderAlpha))
            )
        }

        if (overlayPerfState.frameDropRisk.bannerVisible) {
            FrameDropAlertPill(
                riskLevel = overlayPerfState.frameDropRisk.level,
                onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                onSnooze = callbacks.onSnoozeFrameDropWarning,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 6.dp)
            )
        }

        Overlay120HzAssistantSheet(
            visible = show120HzAssistant,
            settings = settings,
            telemetry = telemetry,
            performanceStatus = performanceStatus,
            refreshLockState = refreshLockState,
            activeGamePackage = activeGamePackage,
            activeGameLabel = activeGameLabel,
            accentColor = panelAccent,
            onToggleSystemRefreshLock = callbacks.onToggleSystemRefreshLock,
            onToggleOverlaySurfaceVote = callbacks.onToggleOverlaySurfaceVote,
            onToggleAdpfContinuousGuard = callbacks.onToggleAdpfContinuousGuard,
            onToggleChecklistStep = callbacks.onToggleGameChecklistStep,
            onOpenXiaomiRefreshSettings = callbacks.onOpenXiaomiRefreshSettings,
            onOpenGameBatterySettings = callbacks.onOpenGameBatterySettings,
            onDismiss = { show120HzAssistant = false }
        )
    }
}

@Composable
private fun CyberWingHalfOverlayContent(
    isWideLandscape: Boolean,
    isClassic: Boolean,
    panelAccent: Color,
    cpuRingColor: Color,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    brightnessFraction: Float,
    volumeFraction: Float,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    leftTools: List<WingToolItem>,
    rightTiles: List<RightTileItem>,
    callbacks: OverlayCallbacks
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var cpuDropdownOpen by remember { mutableStateOf(false) }
    val shellShape = if (isClassic) RoundedCornerShape(16.dp) else CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
    val tileShape = RoundedCornerShape(9.dp)

    EsportsHalfDockShell(
        isWideLandscape = isWideLandscape,
        controlPanelLayout = settings.controlPanelLayout,
        lowRamOverlayMode = settings.lowRamOverlayMode,
        rootTag = if (isClassic) "overlay_classic_root" else "overlay_new_root",
        onDismissToHandle = callbacks.onMinimizeClick,
        maxLandscapeWidthFraction = 0.46f,
        maxLandscapeWidthDp = 400.dp,
        maxPortraitHeightFraction = 0.62f
    ) { dockEdge, _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shellShape)
                .background(ObsidianVoid.copy(alpha = 0.94f))
                .border(1.5.dp, panelAccent.copy(alpha = 0.72f), shellShape)
        ) {
            if (!isClassic) {
                // Tactical Neon Wing Corner Brackets for NEW Cyber HUD
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bracketLen = 22.dp.toPx()
                    val stroke = 2.2.dp.toPx()
                    drawLine(panelAccent, Offset(0f, bracketLen), Offset(0f, 0f), stroke, StrokeCap.Round)
                    drawLine(panelAccent, Offset(0f, 0f), Offset(bracketLen, 0f), stroke, StrokeCap.Round)
                    drawLine(ElectricCyan, Offset(size.width - bracketLen, size.height), Offset(size.width, size.height), stroke, StrokeCap.Round)
                    drawLine(ElectricCyan, Offset(size.width, size.height - bracketLen), Offset(size.width, size.height), stroke, StrokeCap.Round)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Header: Brand Title + Quick Actions + Effortless HIDE button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isClassic) "TURBO CLASSIC" else "TURBO X HUD",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = panelAccent,
                        maxLines = 1
                    )
                    OverlayActionIconRow(
                        accentColor = panelAccent,
                        containerColor = Color(0xFF1A1F2D),
                        shape = tileShape,
                        callbacks = callbacks,
                        iconSizeDp = 26.dp
                    )
                    EsportsCollapseChip(
                        label = "HIDE",
                        dockEdge = dockEdge,
                        accent = panelAccent,
                        shape = tileShape,
                        onClick = callbacks.onMinimizeClick
                    )
                }

                // Compact Live Telemetry + CPU Mode Selector + RAM Boost Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tileShape)
                        .background(Color(0xFF141824))
                        .border(1.dp, CyberBorder.copy(alpha = 0.7f), tileShape)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${telemetry.actualFps} FPS • $cpuDisplayValue $cpuDisplayUnit",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = EmeraldBright
                        )
                        Text(
                            text = "${telemetry.batteryTempCelsius}°C • RAM ${telemetry.ramUsedPercent}%" +
                                (telemetry.pingMs?.let { " • ${it}ms" } ?: ""),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextSecondary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .testTag("overlay_cpu_mode_pill")
                                    .clip(HexBadgeShape)
                                    .background(cpuRingColor.copy(alpha = 0.22f))
                                    .border(1.dp, cpuRingColor, HexBadgeShape)
                                    .clickable { cpuDropdownOpen = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = settings.cpuMode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Select CPU mode", tint = TextPrimary, modifier = Modifier.size(13.dp))
                            }
                            DropdownMenu(
                                expanded = cpuDropdownOpen,
                                onDismissRequest = { cpuDropdownOpen = false }
                            ) {
                                CpuMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode.label) },
                                        onClick = {
                                            cpuDropdownOpen = false
                                            callbacks.onSelectCpuMode(mode)
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .testTag("overlay_ram_boost_pill")
                                .clip(HexBadgeShape)
                                .background(panelAccent.copy(alpha = 0.22f))
                                .border(1.dp, panelAccent, HexBadgeShape)
                                .clickable { callbacks.onBoostRam() }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = panelAccent, modifier = Modifier.size(12.dp))
                            Text(
                                text = "Boost",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (statusMessage != null) {
                    OverlayStatusPill(statusMessage, panelAccent, tileShape)
                }
                if (isStopwatchRunning || stopwatchSeconds > 0L) {
                    EsportsStopwatchBar(
                        stopwatchSeconds = stopwatchSeconds,
                        isRunning = isStopwatchRunning,
                        accent = panelAccent,
                        shape = tileShape,
                        onToggle = callbacks.onToggleStopwatch,
                        onReset = callbacks.onResetStopwatch
                    )
                }

                StyleTabStrip(
                    tabs = listOf("FPS Tools", "Quick Tiles", "Audio & Apps"),
                    selectedIndex = activeTab,
                    accent = panelAccent,
                    shape = tileShape,
                    onSelect = { activeTab = it },
                    containerColor = Color(0xFF151926)
                )

                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "classic_new_tab",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { tab ->
                    when (tab) {
                        0 -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                items(leftTools, key = { it.id }) { tool ->
                                    EsportsToolCard(
                                        label = tool.label,
                                        icon = tool.icon,
                                        badgeText = null,
                                        active = tool.isActive,
                                        activeAccent = panelAccent,
                                        inactiveContainer = Color(0xFF191E2D),
                                        shape = tileShape,
                                        cardHeight = if (isWideLandscape) 42.dp else 48.dp,
                                        testTag = tool.testTag,
                                        onClick = tool.onClick
                                    )
                                }
                            }
                        }
                        1 -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                items(rightTiles, key = { it.id }) { tile ->
                                    EsportsToolCard(
                                        label = tile.label,
                                        icon = tile.icon,
                                        badgeText = tile.customBadgeText,
                                        active = tile.isActive,
                                        activeAccent = panelAccent,
                                        inactiveContainer = Color(0xFF191E2D),
                                        shape = tileShape,
                                        cardHeight = if (isWideLandscape) 42.dp else 48.dp,
                                        testTag = tile.testTag,
                                        onClick = tile.onClick
                                    )
                                }
                            }
                        }
                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(tileShape)
                                        .background(Color(0xFF151926))
                                        .border(1.dp, CyberBorder.copy(alpha = 0.5f), tileShape)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, panelAccent, callbacks.onBrightnessChange)
                                    EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, ElectricCyan, callbacks.onVolumeChange)
                                }
                                EsportsQuickAppBar(shape = tileShape, callbacks = callbacks)
                            }
                        }
                    }
                }
            }
        }
    }
}
