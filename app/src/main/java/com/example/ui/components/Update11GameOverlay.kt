package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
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
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import com.example.voice.preset.VoicePresetCatalog
import java.util.Locale

private val DockCrimson = Color(0xFFFF1E3C)
private val DockObsidian = Color(0xFF0A0C12)
private val DockCardDark = Color(0xFF12151F)

internal data class DockToolTile(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val testTag: String,
    val badgeText: String? = null,
    val accent: Color = DockCrimson,
    val onClick: () -> Unit
)

/**
 * Update 1.1 Tactical Dock Game Overlay (X_MODE_DOCK).
 * Compact bottom chamfered crimson HUD with direct 1-tap Pro Modes,
 * paginated CORE TOOLS & SYSTEM TOOLS, live telemetry, TURBO X Boost hub,
 * and inline Quick Control drawer (no modal popups blocking gameplay).
 */
@Composable
internal fun Update11TacticalDockOverlay(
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
    var coreToolsPage by remember { mutableIntStateOf(0) }
    var sysToolsPage by remember { mutableIntStateOf(0) }
    var quickControlOpen by remember { mutableStateOf(false) }
    var voiceDrawerOpen by remember { mutableStateOf(false) }

    val corePage0 = listOf(
        DockToolTile(
            id = "framerate",
            label = "High FPS",
            icon = Icons.Rounded.Speed,
            active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
            testTag = "overlay_tool_framerate",
            badgeText = "${settings.frameRateTarget}",
            onClick = callbacks.onCycleFrameRate
        ),
        DockToolTile(
            id = "perf_boost",
            label = "Perf Boost",
            icon = Icons.Rounded.Bolt,
            active = settings.performanceBoostActive,
            testTag = "overlay_tool_perf_boost",
            onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }
        ),
        DockToolTile(
            id = "esports",
            label = "Esports",
            icon = Icons.Rounded.SportsEsports,
            active = settings.esportsModeEnabled,
            testTag = "overlay_tool_esports",
            onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }
        ),
        DockToolTile(
            id = "cooling",
            label = "Cool Boost",
            icon = Icons.Rounded.AcUnit,
            active = overlayPerfState.xCoolingEngineActive,
            testTag = "overlay_tool_cooling",
            accent = ElectricCyan,
            onClick = { (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })() }
        )
    )
    val corePage1 = listOf(
        DockToolTile(
            id = "fps60",
            label = "60 FPS",
            icon = Icons.Rounded.Speed,
            active = settings.fps60StableEnabled,
            testTag = "overlay_tool_fps60",
            accent = ElectricCyan,
            onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }
        ),
        DockToolTile(
            id = "drop_guard",
            label = "Drop Guard",
            icon = Icons.Rounded.Shield,
            active = settings.frameDropProtectionEnabled,
            testTag = "overlay_tool_drop_guard",
            accent = EmeraldBright,
            onClick = { (callbacks.onOneTapDropGuard ?: { callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled) })() }
        ),
        DockToolTile(
            id = "fps_opt",
            label = "FPS Opt",
            icon = Icons.Rounded.Tune,
            active = settings.fpsOptimizationTarget > 0,
            testTag = "overlay_tool_fps_opt",
            badgeText = if (settings.fpsOptimizationTarget > 0) "${settings.fpsOptimizationTarget}" else "OFF",
            accent = ElectricCyan,
            onClick = {
                val custom = callbacks.onOneTapCycleFpsOpt
                if (custom != null) {
                    custom()
                } else {
                    val next = when (settings.fpsOptimizationTarget) {
                        0 -> 60
                        60 -> 90
                        90 -> 120
                        else -> 0
                    }
                    callbacks.onSetFpsOptDisplayConsent(true)
                    callbacks.onSelectFpsOptTarget(next)
                }
            }
        ),
        DockToolTile(
            id = "storage_clean",
            label = "Deep Clean",
            icon = Icons.Rounded.Storage,
            active = false,
            testTag = "overlay_tool_storage_clean",
            accent = EmeraldBright,
            onClick = { (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)() }
        )
    )
    val corePage2 = listOf(
        DockToolTile(
            id = "bg_control",
            label = "Background",
            icon = Icons.Rounded.Apps,
            active = settings.backgroundControlEnabled,
            testTag = "overlay_tool_bg_control",
            onClick = callbacks.onToggleBackgroundControl
        ),
        DockToolTile(
            id = "ping",
            label = telemetry.pingMs?.let { "Ping ${it}ms" } ?: "Ping Test",
            icon = Icons.Rounded.NetworkCheck,
            active = telemetry.pingMs != null,
            testTag = "overlay_tool_ping",
            accent = ElectricCyan,
            onClick = callbacks.onPingTest
        ),
        DockToolTile(
            id = "edge_guard",
            label = "Touch Lock",
            icon = Icons.Rounded.TouchApp,
            active = settings.edgeMistouchGuard,
            testTag = "overlay_tool_edge_guard",
            accent = ElectricCyan,
            onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }
        ),
        DockToolTile(
            id = "fix_120hz",
            label = "120Hz Lock",
            icon = Icons.Rounded.Tune,
            active = settings.systemRefreshLockEnabled,
            testTag = "overlay_tool_120hz_fix",
            accent = ElectricCyan,
            onClick = { callbacks.onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled) }
        )
    )
    val corePages = listOf(corePage0, corePage1, corePage2)

    val sysPage0 = listOf(
        DockToolTile(
            id = "color_fx",
            label = settings.screenColorMode.label,
            icon = Icons.Rounded.ColorLens,
            active = settings.screenColorMode != ScreenColorMode.DEFAULT,
            testTag = "overlay_tool_screen_color",
            onClick = callbacks.onCycleScreenColor
        ),
        DockToolTile(
            id = "rotate",
            label = "Rotate",
            icon = Icons.Rounded.ScreenRotation,
            active = autoRotate,
            testTag = "overlay_tool_rotate",
            onClick = callbacks.onToggleAutoRotate
        ),
        DockToolTile(
            id = "active_hud",
            label = "ActiveHUD",
            icon = Icons.Rounded.MonitorHeart,
            active = settings.activeInfoHud,
            testTag = "overlay_tool_active_info",
            onClick = callbacks.onToggleActiveInfo
        ),
        DockToolTile(
            id = "data_panel",
            label = "Data Panel",
            icon = Icons.Rounded.DataUsage,
            active = settings.dataPanelVisible,
            testTag = "overlay_tool_data_panel",
            onClick = callbacks.onToggleDataPanel
        ),
        DockToolTile(
            id = "footsteps",
            label = if (settings.eqPreset == EqPreset.OFF) "Audio Pro" else settings.eqPreset.label,
            icon = Icons.Rounded.GraphicEq,
            active = settings.effectSoundEnabled,
            testTag = "overlay_tool_audio_pro",
            onClick = callbacks.onToggleEffectSound
        ),
        DockToolTile(
            id = "scope_zoom",
            label = "Scope Zoom",
            icon = Icons.Rounded.ZoomIn,
            active = settings.screenZoomEnabled,
            testTag = "overlay_tool_zoom",
            onClick = callbacks.onToggleScreenZoom
        )
    )
    val sysPage1 = listOf(
        DockToolTile(
            id = "mute_notif",
            label = "Mute Notif",
            icon = Icons.Rounded.NotificationsOff,
            active = settings.notificationMuteMode,
            testTag = "overlay_tile_no_notif",
            onClick = callbacks.onToggleNoNotifications
        ),
        DockToolTile(
            id = "dnd",
            label = "No Calls",
            icon = Icons.Rounded.PhoneDisabled,
            active = settings.dndMode,
            testTag = "overlay_tile_dnd",
            onClick = callbacks.onToggleDnd
        ),
        DockToolTile(
            id = "capture",
            label = "Capture",
            icon = Icons.Rounded.Crop,
            active = false,
            testTag = "overlay_tile_screenshot",
            onClick = callbacks.onScreenshotInfo
        ),
        DockToolTile(
            id = "afk_dim",
            label = "AFK Dim",
            icon = Icons.Rounded.Brightness2,
            active = settings.afkDimmerActive,
            testTag = "overlay_tile_afk_dimmer",
            accent = CyberAmber,
            onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }
        ),
        DockToolTile(
            id = "keymap",
            label = "KeyMap L1/R1",
            icon = Icons.Rounded.Gamepad,
            active = settings.keyMapTriggerVisible,
            testTag = "overlay_tool_keymap",
            onClick = callbacks.onToggleKeyMap
        ),
        DockToolTile(
            id = "stopwatch",
            label = "Stopwatch",
            icon = Icons.Rounded.Timer,
            active = isStopwatchRunning || stopwatchSeconds > 0L,
            testTag = "overlay_tool_stopwatch",
            onClick = callbacks.onToggleStopwatch
        )
    )

    val dockShape = CutCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp)

    val dockCluster: @Composable (Modifier) -> Unit = { clusterMod ->
        Column(
            modifier = clusterMod
                .then(if (!compactWindowMode) Modifier.safeDrawingPadding() else Modifier)
                .padding(horizontal = if (isWideLandscape) 8.dp else 6.dp, vertical = 4.dp)
                .widthIn(max = if (isWideLandscape) 720.dp else 440.dp)
                .fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { /* shield dock surface */ } },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = DockCrimson,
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

            // Slim Floating Telemetry & Hide Pill directly above the dock
            Update11TelemetryTopPill(
                settings = settings,
                telemetry = telemetry,
                isWideLandscape = isWideLandscape,
                onHideDock = callbacks.onMinimizeClick
            )

            // Compact Update 1.1 Chamfered Bottom Dock Container
            Column(
                modifier = Modifier
                    .testTag("update11_dock_surface")
                    .fillMaxWidth()
                    .heightIn(
                        max = if (isWideLandscape) {
                            if (voiceDrawerOpen) 256.dp else 184.dp
                        } else {
                            340.dp
                        }
                    )
                    .clip(dockShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xF011141F), Color(0xF5090B12))
                        )
                    )
                    .border(1.dp, DockCrimson.copy(alpha = 0.62f), dockShape)
                    .drawBehind {
                        val accentLen = 32.dp.toPx()
                        drawLine(
                            color = DockCrimson.copy(alpha = 0.9f),
                            start = Offset(size.width * 0.5f - accentLen, 1.dp.toPx()),
                            end = Offset(size.width * 0.5f + accentLen, 1.dp.toPx()),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .clipToBounds()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (voiceDrawerOpen) {
                        VoiceOverlayPanel(
                            voiceState = voiceState,
                            presets = voicePresets,
                            callbacks = callbacks
                        )
                    } else if (quickControlOpen) {
                        Update11QuickControlDrawer(
                            settings = settings,
                            brightnessFraction = brightnessFraction,
                            volumeFraction = volumeFraction,
                            autoBrightness = autoBrightness,
                            crosshairSlots = crosshairSlots,
                            tacticalTimers = tacticalTimers,
                            networkRadar = networkRadar,
                            callbacks = callbacks
                        )
                    } else if (isWideLandscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: CORE TOOLS (Paginated 1/3, 2/3, 3/3)
                            Update11PaginatedToolSection(
                                title = "PRO & CORE",
                                page = coreToolsPage,
                                totalPages = corePages.size,
                                onTogglePage = { coreToolsPage = (coreToolsPage + 1) % corePages.size },
                                pageTestTag = "core_tools_page_btn",
                                tiles = corePages[coreToolsPage % corePages.size],
                                columns = 2,
                                modifier = Modifier.weight(0.95f)
                            )

                            // Center: Mode Switcher + TURBO X + BOOST XX%
                            Update11CenterHub(
                                settings = settings,
                                telemetry = telemetry,
                                onSelectCpuMode = callbacks.onSelectCpuMode,
                                onBoostRam = callbacks.onBoostRam,
                                onToggleTurboX = callbacks.onToggleTurboX,
                                modifier = Modifier.weight(1.05f)
                            )

                            // Right: SYSTEM TOOLS (Paginated 1/2, 2/2)
                            Update11PaginatedToolSection(
                                title = "SYSTEM TOOLS",
                                page = sysToolsPage,
                                totalPages = 2,
                                onTogglePage = { sysToolsPage = (sysToolsPage + 1) % 2 },
                                pageTestTag = "sys_tools_page_btn",
                                tiles = if (sysToolsPage == 0) sysPage0 else sysPage1,
                                columns = 3,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    } else {
                        // Compact Portrait Adaptive Layout
                        Update11CenterHub(
                            settings = settings,
                            telemetry = telemetry,
                            onSelectCpuMode = callbacks.onSelectCpuMode,
                            onBoostRam = callbacks.onBoostRam,
                            onToggleTurboX = callbacks.onToggleTurboX,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Update11PaginatedToolSection(
                            title = "PRO & CORE",
                            page = coreToolsPage,
                            totalPages = corePages.size,
                            onTogglePage = { coreToolsPage = (coreToolsPage + 1) % corePages.size },
                            pageTestTag = "core_tools_page_btn",
                            tiles = corePages[coreToolsPage % corePages.size],
                            columns = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Update11PaginatedToolSection(
                            title = "SYSTEM TOOLS",
                            page = sysToolsPage,
                            totalPages = 2,
                            onTogglePage = { sysToolsPage = (sysToolsPage + 1) % 2 },
                            pageTestTag = "sys_tools_page_btn",
                            tiles = if (sysToolsPage == 0) sysPage0 else sysPage1,
                            columns = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Update11BottomDockBar(
                    settings = settings,
                    telemetry = telemetry,
                    coolingActive = overlayPerfState.xCoolingEngineActive,
                    quickControlOpen = quickControlOpen,
                    voiceDrawerOpen = voiceDrawerOpen,
                    voiceActive = voiceState.params.enabled,
                    isWideLandscape = isWideLandscape,
                    callbacks = callbacks,
                    onToggleQuickControl = {
                        quickControlOpen = !quickControlOpen
                        if (quickControlOpen) voiceDrawerOpen = false
                    },
                    onToggleVoiceDrawer = {
                        voiceDrawerOpen = !voiceDrawerOpen
                        if (voiceDrawerOpen) quickControlOpen = false
                    },
                    onOneTapCool = {
                        (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })()
                    }
                )
            }
        }
    }

    if (compactWindowMode) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .testTag("overlay_update11_dock_root"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, DockCrimson, RoundedCornerShape(999.dp))
            }
            dockCluster(Modifier)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overlay_update11_dock_root")
        ) {
            // Transparent tap-outside scrim for in-app overlay dismissal without darkening the screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("overlay_backdrop_scrim")
                    .background(Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { callbacks.onMinimizeClick() }
            )

            if (statusMessage != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = 6.dp)
                ) {
                    OverlayStatusPill(statusMessage, DockCrimson, RoundedCornerShape(999.dp))
                }
            }

            dockCluster(Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Update11TelemetryTopPill(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    isWideLandscape: Boolean,
    onHideDock: () -> Unit
) {
    val fpsStr = if (telemetry.actualFps > 0) "${telemetry.actualFps} FPS" else "N/A"
    val tempStr = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "N/A"
    val cpuStr = when {
        telemetry.cpuFreqMHz <= 0 -> "N/A"
        settings.cpuUnitFormat == CpuUnitFormat.GHZ -> String.format(Locale.US, "%.2f GHz", telemetry.cpuFreqMHz / 1000f)
        else -> "${telemetry.cpuFreqMHz} MHz"
    }
    val pingStr = telemetry.pingMs?.let { "${it}ms" } ?: telemetry.networkType.ifBlank { "NET" }
    val batStr = if (telemetry.batteryPercent >= 0) "${telemetry.batteryPercent}%" else "N/A"
    val ramStr = "${telemetry.ramUsedPercent}% RAM"
    val hzStr = "${telemetry.displayRefreshRateHz} Hz"

    val pillShape = CutCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    Row(
        modifier = Modifier
            .widthIn(max = if (isWideLandscape) 610.dp else 440.dp)
            .fillMaxWidth()
            .clip(pillShape)
            .background(Color(0xEB0B0D15))
            .border(0.8.dp, DockCrimson.copy(alpha = 0.55f), pillShape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(fpsStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = EmeraldBright)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(tempStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = if (telemetry.batteryTempCelsius >= 40f) CyberAmber else TextPrimary)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(pingStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = ElectricCyan)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(cpuStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = TextPrimary)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(ramStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = DockCrimson)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text("$batStr BAT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = CyberAmber)
            Text("|", color = TextMuted, fontSize = 9.sp)
            Text(hzStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp), color = TextSecondary)
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            modifier = Modifier
                .testTag("overlay_hide_btn")
                .clip(RoundedCornerShape(999.dp))
                .background(DockCrimson.copy(alpha = 0.24f).compositeOver(Color(0xFF0E1018)))
                .border(0.8.dp, DockCrimson.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                .clickable { onHideDock() }
                .padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Hide overlay", tint = Color.White, modifier = Modifier.size(11.dp))
            Text(
                text = "HIDE",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                color = Color.White
            )
        }
    }
}

@Composable
private fun Update11CenterHub(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    onSelectCpuMode: (CpuMode) -> Unit,
    onBoostRam: () -> Unit,
    onToggleTurboX: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(CutCornerShape(10.dp))
            .background(Color(0xFF10131E))
            .border(0.9.dp, DockCrimson.copy(alpha = 0.50f), CutCornerShape(10.dp))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Segmented Performance Switcher (matches screenshot ECO / BAL / X-MODE bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF090B12))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CpuMode.entries.forEach { mode ->
                val selected = settings.cpuMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("overlay_cpu_${mode.name}")
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (selected) DockCrimson.copy(alpha = 0.30f) else Color.Transparent)
                        .border(
                            width = if (selected) 0.9.dp else 0.dp,
                            color = if (selected) DockCrimson else Color.Transparent,
                            shape = RoundedCornerShape(5.dp)
                        )
                        .clickable { onSelectCpuMode(mode) }
                        .padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.compactChipLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        ),
                        color = if (selected) Color.White else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        // Compact middle status readout (MEM + BAT)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MEM ${telemetry.ramAvailableMb}MB",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold),
                color = ElectricCyan,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "BAT ${telemetry.batteryPercent.coerceAtLeast(0)}%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                color = CyberAmber,
                maxLines = 1,
                softWrap = false
            )
        }

        // Bottom row: TURBO X + BOOST XX% + X-MODE toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .testTag("overlay_tool_turbo_x")
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (settings.turboXMode) ElectricCyan.copy(alpha = 0.22f) else Color(0xFF161A26))
                    .border(0.8.dp, if (settings.turboXMode) ElectricCyan else CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                    .clickable { onToggleTurboX() }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (settings.turboXMode) "X-ON" else "TURBO X",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 9.sp
                    ),
                    color = if (settings.turboXMode) ElectricCyan else Color.White,
                    maxLines = 1
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .testTag("overlay_ram_boost_pill")
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFB30E2A), DockCrimson)))
                    .border(0.8.dp, Color(0xFFFF8AA0).copy(alpha = 0.8f), RoundedCornerShape(999.dp))
                    .clickable { onBoostRam() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = "Boost RAM", tint = Color.White, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "BOOST ${telemetry.ramUsedPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun Update11PaginatedToolSection(
    title: String,
    page: Int,
    totalPages: Int,
    onTogglePage: () -> Unit,
    pageTestTag: String,
    tiles: List<DockToolTile>,
    columns: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF10131D))
            .border(0.7.dp, CyberBorder.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 5.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    fontSize = 8.5.sp
                ),
                color = TextSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false).padding(end = 4.dp)
            )
            Box(
                modifier = Modifier
                    .testTag(pageTestTag)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF1A1E2B))
                    .border(0.7.dp, DockCrimson.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
                    .clickable { onTogglePage() }
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${page + 1}/$totalPages >",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        tiles.chunked(columns).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                rowTiles.forEach { tile ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tile.testTag)
                            .clip(RoundedCornerShape(7.dp))
                            .clickable { tile.onClick() }
                            .padding(horizontal = 2.dp, vertical = 1.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Box(modifier = Modifier.size(24.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(if (tile.active) tile.accent.copy(alpha = 0.25f) else Color(0xFF1B2030))
                                    .border(
                                        width = if (tile.active) 1.1.dp else 0.7.dp,
                                        color = if (tile.active) tile.accent else CyberBorder.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (tile.badgeText != null) {
                                    Text(
                                        text = tile.badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                        color = if (tile.active) Color.White else DockCrimson
                                    )
                                } else {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.label,
                                        tint = if (tile.active) Color.White else TextPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            if (tile.active) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldBright)
                                )
                            }
                        }
                        Text(
                            text = tile.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                            color = if (tile.active) Color.White else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                repeat(columns - rowTiles.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Update11QuickControlDrawer(
    settings: GameTurboSettings,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    crosshairSlots: List<CrosshairSlotProfile>,
    tacticalTimers: List<TacticalTimerItem>,
    networkRadar: NetworkRadarSnapshot,
    callbacks: OverlayCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update11_quick_control_drawer")
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E111B))
            .border(0.9.dp, DockCrimson.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                EsportsHorizontalSliderRow(
                    icon = Icons.Rounded.WbSunny,
                    label = "Brightness",
                    value = brightnessFraction,
                    accentColor = DockCrimson,
                    onValueChange = callbacks.onBrightnessChange
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                EsportsHorizontalSliderRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Volume",
                    value = volumeFraction,
                    accentColor = ElectricCyan,
                    onValueChange = callbacks.onVolumeChange
                )
            }
            Box(
                modifier = Modifier
                    .testTag("overlay_auto_brightness_btn")
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (autoBrightness) ElectricCyan.copy(alpha = 0.22f) else DockCardDark)
                    .border(0.8.dp, if (autoBrightness) ElectricCyan else CyberBorder, RoundedCornerShape(6.dp))
                    .clickable { callbacks.onToggleAutoBrightness() }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text("AUTO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
        EsportsQuickAppBar(shape = RoundedCornerShape(8.dp), callbacks = callbacks)
        OverlayPluginTimersBar(accent = DockCrimson, shape = RoundedCornerShape(8.dp))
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
private fun Update11BottomDockBar(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    coolingActive: Boolean,
    quickControlOpen: Boolean,
    voiceDrawerOpen: Boolean,
    voiceActive: Boolean,
    isWideLandscape: Boolean,
    callbacks: OverlayCallbacks,
    onToggleQuickControl: () -> Unit,
    onToggleVoiceDrawer: () -> Unit,
    onOneTapCool: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0A0C13))
            .border(0.7.dp, CyberBorder.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: [X] TURBO X + Home, Settings, Games, 1-Tap Cool, Minimize, Power
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(DockCrimson.copy(alpha = 0.20f))
                        .border(0.9.dp, DockCrimson, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("X", color = DockCrimson, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp)
                }
                if (isWideLandscape) {
                    Text(
                        text = "TURBO X",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp, fontSize = 9.5.sp),
                        color = TextPrimary
                    )
                }
            }
            DockCircleIconBtn(Icons.Rounded.Home, "Home", "overlay_home", onClick = callbacks.onHomeClick)
            DockCircleIconBtn(Icons.Rounded.Settings, "Settings", "overlay_settings", onClick = callbacks.onSettingsClick)
            DockCircleIconBtn(Icons.Rounded.SportsEsports, "Games", "overlay_games", onClick = callbacks.onGamesClick)
            DockCircleIconBtn(
                icon = Icons.Rounded.AcUnit,
                description = "1-Tap Cool Boost",
                testTag = "overlay_cool_suite_btn",
                tint = if (coolingActive) EmeraldBright else ElectricCyan,
                onClick = onOneTapCool
            )
            DockCircleIconBtn(Icons.Rounded.KeyboardArrowDown, "Minimize", "overlay_g_handle", onClick = callbacks.onMinimizeClick)
            DockCircleIconBtn(Icons.Rounded.PowerSettingsNew, "Power Exit", "overlay_power", tint = DockCrimson, onClick = callbacks.onPowerExitClick)
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Right: Quick Control, Voice FX, Crosshair, GPU XXHz (1-Tap Cycle) pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DockBottomPill(
                label = "Quick Control",
                icon = Icons.Rounded.Tune,
                active = quickControlOpen,
                testTag = "update11_quick_control_pill",
                onClick = onToggleQuickControl
            )
            DockBottomPill(
                label = if (voiceActive) "Voice ON" else "Voice FX",
                icon = Icons.Rounded.Mic,
                active = voiceDrawerOpen || voiceActive,
                testTag = "overlay_voice_fx_pill",
                onClick = onToggleVoiceDrawer
            )
            DockBottomPill(
                label = if (settings.crosshairStyle == CrosshairStyle.NONE) "Crosshair" else settings.crosshairStyle.label,
                icon = Icons.Rounded.MyLocation,
                active = settings.crosshairStyle != CrosshairStyle.NONE,
                testTag = "overlay_tool_crosshair",
                onClick = callbacks.onCycleCrosshair
            )
            DockBottomPill(
                label = "GPU ${settings.frameRateTarget}Hz",
                icon = Icons.Rounded.Memory,
                active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                testTag = "update11_gpu_hz_pill",
                onClick = callbacks.onCycleFrameRate
            )
        }
    }
}

@Composable
private fun DockCircleIconBtn(
    icon: ImageVector,
    description: String,
    testTag: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(24.dp)
            .clip(CircleShape)
            .background(DockCardDark)
            .border(0.7.dp, CyberBorder.copy(alpha = 0.65f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun DockBottomPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) DockCrimson.copy(alpha = 0.22f) else DockCardDark)
            .border(1.dp, if (active) DockCrimson else CyberBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) DockCrimson else TextSecondary, modifier = Modifier.size(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
            color = if (active) Color.White else TextSecondary,
            maxLines = 1
        )
    }
}
