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
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.CrosshairStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.ScreenColorMode
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
 * Restored Update 1.1 Tactical Dock Game Overlay (X_MODE_DOCK).
 * Faithfully matches the Nov 30 Update 1.1 bottom chamfered crimson HUD with
 * paginated CORE TOOLS, live telemetry, TURBO X Boost hub, SYSTEM CONTROLS,
 * Quick Control drawer (Brightness/Volume/Quick Apps/Timers), and Performance Suite.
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
    onOpenPerfSuite: (Update11PerfTab) -> Unit,
    onOpen120HzAssistant: () -> Unit
) {
    var coreToolsPage by remember { mutableIntStateOf(0) }
    var sysToolsPage by remember { mutableIntStateOf(0) }
    var quickControlOpen by remember { mutableStateOf(false) }

    val corePage0 = listOf(
        DockToolTile(
            id = "framerate",
            label = "FrameRate",
            icon = Icons.Rounded.Speed,
            active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
            testTag = "overlay_tool_framerate",
            badgeText = "${settings.frameRateTarget}",
            onClick = callbacks.onCycleFrameRate
        ),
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
            id = "clear_cache",
            label = "Clear Cache",
            icon = Icons.Rounded.CleaningServices,
            active = false,
            testTag = "overlay_tool_clear_cache",
            onClick = callbacks.onClearCache
        )
    )
    val corePage1 = listOf(
        DockToolTile(
            id = "cooling",
            label = "Cool Boost",
            icon = Icons.Rounded.AcUnit,
            active = overlayPerfState.xCoolingEngineActive,
            testTag = "overlay_tool_cooling",
            accent = ElectricCyan,
            onClick = { (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })() }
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
            label = "120Hz Fix",
            icon = Icons.Rounded.Tune,
            active = settings.systemRefreshLockEnabled || settings.overlaySurfaceVoteEnabled,
            testTag = "overlay_tool_120hz_fix",
            accent = ElectricCyan,
            onClick = onOpen120HzAssistant
        )
    )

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
            label = "FPS Footsteps",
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

    val dockShape = CutCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 8.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("overlay_update11_dock_root")
    ) {
        // Dismiss scrim behind floating dock
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overlay_backdrop_scrim")
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { callbacks.onMinimizeClick() }
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = if (isWideLandscape) 16.dp else 8.dp, vertical = 6.dp)
                .widthIn(max = if (isWideLandscape) 860.dp else 460.dp)
                .fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { /* shield dock surface */ } },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, DockCrimson, RoundedCornerShape(999.dp))
            }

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

            // Floating Top Telemetry & X-Mode Bar directly above the dock wings
            Update11TelemetryTopPill(
                settings = settings,
                telemetry = telemetry,
                onSelectCpuMode = callbacks.onSelectCpuMode,
                onOpenPerfSuite = { onOpenPerfSuite(Update11PerfTab.BOOST) }
            )

            // Main Update 1.1 Chamfered Bottom Dock Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = if (isWideLandscape) 258.dp else 390.dp)
                    .clip(dockShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF11131D), DockObsidian, Color(0xFF07080D))
                        )
                    )
                    .border(1.4.dp, DockCrimson.copy(alpha = 0.85f), dockShape)
                    .drawBehind {
                        val accentLen = 36.dp.toPx()
                        drawLine(
                            color = DockCrimson,
                            start = Offset(size.width * 0.5f - accentLen, 1.dp.toPx()),
                            end = Offset(size.width * 0.5f + accentLen, 1.dp.toPx()),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .clipToBounds()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (quickControlOpen) {
                        Update11QuickControlDrawer(
                            brightnessFraction = brightnessFraction,
                            volumeFraction = volumeFraction,
                            autoBrightness = autoBrightness,
                            callbacks = callbacks
                        )
                    }

                    if (isWideLandscape) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: CORE TOOLS (Paginated 1/2, 2/2)
                            Update11PaginatedToolSection(
                                title = "CORE TOOLS",
                                page = coreToolsPage,
                                totalPages = 2,
                                onTogglePage = { coreToolsPage = (coreToolsPage + 1) % 2 },
                                tiles = if (coreToolsPage == 0) corePage0 else corePage1,
                                columns = 2,
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                            )

                            // Center: TURBO X + BOOST XX% + Mode Switcher
                            Update11CenterHub(
                                settings = settings,
                                telemetry = telemetry,
                                onBoostRam = callbacks.onBoostRam,
                                onToggleTurboX = callbacks.onToggleTurboX,
                                onOpenPerfSuite = { onOpenPerfSuite(Update11PerfTab.COOLING) },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .fillMaxHeight()
                            )

                            // Right: SYSTEM CONTROLS (Paginated 1/2, 2/2)
                            Update11PaginatedToolSection(
                                title = "SYSTEM TOOLS",
                                page = sysToolsPage,
                                totalPages = 2,
                                onTogglePage = { sysToolsPage = (sysToolsPage + 1) % 2 },
                                tiles = if (sysToolsPage == 0) sysPage0 else sysPage1,
                                columns = 3,
                                modifier = Modifier
                                    .weight(1.35f)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        // Compact Portrait Adaptive Layout
                        Update11CenterHub(
                            settings = settings,
                            telemetry = telemetry,
                            onBoostRam = callbacks.onBoostRam,
                            onToggleTurboX = callbacks.onToggleTurboX,
                            onOpenPerfSuite = { onOpenPerfSuite(Update11PerfTab.COOLING) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Update11PaginatedToolSection(
                            title = "CORE TOOLS",
                            page = coreToolsPage,
                            totalPages = 2,
                            onTogglePage = { coreToolsPage = (coreToolsPage + 1) % 2 },
                            tiles = if (coreToolsPage == 0) corePage0 else corePage1,
                            columns = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Update11PaginatedToolSection(
                            title = "SYSTEM TOOLS",
                            page = sysToolsPage,
                            totalPages = 2,
                            onTogglePage = { sysToolsPage = (sysToolsPage + 1) % 2 },
                            tiles = if (sysToolsPage == 0) sysPage0 else sysPage1,
                            columns = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Bottom Utility Bar (Exact match to Update 1.1 Nov 30 screenshot)
                Update11BottomDockBar(
                    settings = settings,
                    telemetry = telemetry,
                    quickControlOpen = quickControlOpen,
                    isWideLandscape = isWideLandscape,
                    callbacks = callbacks,
                    onToggleQuickControl = { quickControlOpen = !quickControlOpen },
                    onOpenCoolSuite = { onOpenPerfSuite(Update11PerfTab.COOLING) },
                    onOpenFpsSuite = { onOpenPerfSuite(Update11PerfTab.FPS_OPT) }
                )
            }
        }
    }
}

@Composable
private fun Update11TelemetryTopPill(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    onSelectCpuMode: (CpuMode) -> Unit,
    onOpenPerfSuite: () -> Unit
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

    val pillShape = CutCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(pillShape)
            .background(Color(0xFF0C0E16))
            .border(1.dp, DockCrimson.copy(alpha = 0.65f), pillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(fpsStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = DockCrimson)
            Text("•", color = TextMuted, fontSize = 10.sp)
            Text(tempStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = if (telemetry.batteryTempCelsius >= 40f) CyberAmber else TextPrimary)
            Text("•", color = TextMuted, fontSize = 10.sp)
            Text(pingStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = EmeraldBright)
            Text("•", color = TextMuted, fontSize = 10.sp)
            Text(cpuStr, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = ElectricCyan)
            Text("•", color = TextMuted, fontSize = 10.sp)
            Text("BAT $batStr", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = TextSecondary)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            CpuMode.entries.forEach { mode ->
                val selected = settings.cpuMode == mode
                Box(
                    modifier = Modifier
                        .testTag("overlay_cpu_${mode.name}")
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) DockCrimson else Color(0xFF161A26))
                        .border(0.8.dp, if (selected) Color(0xFFFF8899) else CyberBorder, RoundedCornerShape(6.dp))
                        .clickable { onSelectCpuMode(mode) }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = mode.compactChipLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                        color = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .testTag("perf_suite_trigger_chip")
                    .clip(RoundedCornerShape(999.dp))
                    .background(DockCrimson.copy(alpha = 0.24f).compositeOver(Color(0xFF0C0E16)))
                    .border(1.dp, DockCrimson, RoundedCornerShape(999.dp))
                    .clickable { onOpenPerfSuite() }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = "7 Modes Perf Suite", tint = DockCrimson, modifier = Modifier.size(11.dp))
                Text(
                    text = "7 MODES",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun Update11CenterHub(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    onBoostRam: () -> Unit,
    onToggleTurboX: () -> Unit,
    onOpenPerfSuite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(CutCornerShape(10.dp))
            .background(Color(0xFF111420))
            .border(1.dp, DockCrimson.copy(alpha = 0.55f), CutCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "TURBO X",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 2.2.sp
            ),
            color = Color.White
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .testTag("overlay_ram_boost_pill")
                    .clip(CutCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFB30E2A), DockCrimson)))
                    .border(1.dp, Color(0xFFFF8AA0), CutCornerShape(8.dp))
                    .clickable { onBoostRam() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = "Boost RAM", tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "BOOST ${telemetry.ramUsedPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .testTag("overlay_tool_turbo_x")
                    .clip(CutCornerShape(8.dp))
                    .background(if (settings.turboXMode) ElectricCyan.copy(alpha = 0.22f) else DockCardDark)
                    .border(1.dp, if (settings.turboXMode) ElectricCyan else CyberBorder, CutCornerShape(8.dp))
                    .clickable { onToggleTurboX() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (settings.turboXMode) "X-ON" else "X-MODE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = if (settings.turboXMode) ElectricCyan else TextSecondary
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF0A0D15))
                .clickable { onOpenPerfSuite() }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MEM ${telemetry.ramAvailableMb}MB FREE",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = ElectricCyan
            )
            Text(
                text = "PERF SUITE >",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                color = DockCrimson
            )
        }
    }
}

@Composable
private fun Update11PaginatedToolSection(
    title: String,
    page: Int,
    totalPages: Int,
    onTogglePage: () -> Unit,
    tiles: List<DockToolTile>,
    columns: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF121520))
            .border(0.9.dp, CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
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
                    letterSpacing = 0.9.sp,
                    fontSize = 9.5.sp
                ),
                color = DockCrimson
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF1A1E2B))
                    .border(0.8.dp, DockCrimson.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                    .clickable { onTogglePage() }
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${page + 1}/$totalPages >",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                    color = Color.White
                )
            }
        }
        tiles.chunked(columns).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowTiles.forEach { tile ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tile.testTag)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (tile.active) tile.accent.copy(alpha = 0.22f).compositeOver(DockCardDark) else DockCardDark)
                            .border(1.dp, if (tile.active) tile.accent else CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .clickable { tile.onClick() }
                            .padding(horizontal = 3.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (tile.active) tile.accent.copy(alpha = 0.24f) else Color(0xFF1A1F2E)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (tile.badgeText != null) {
                                Text(
                                    text = tile.badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                    color = if (tile.active) Color.White else DockCrimson
                                )
                            } else {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.label,
                                    tint = if (tile.active) tile.accent else TextPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = tile.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 9.5.sp),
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
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    callbacks: OverlayCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update11_quick_control_drawer")
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E111B))
            .border(1.dp, DockCrimson.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    .border(1.dp, if (autoBrightness) ElectricCyan else CyberBorder, RoundedCornerShape(6.dp))
                    .clickable { callbacks.onToggleAutoBrightness() }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text("AUTO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
        EsportsQuickAppBar(shape = RoundedCornerShape(8.dp), callbacks = callbacks)
        OverlayPluginTimersBar(accent = DockCrimson, shape = RoundedCornerShape(8.dp))
    }
}

@Composable
private fun Update11BottomDockBar(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    quickControlOpen: Boolean,
    isWideLandscape: Boolean,
    callbacks: OverlayCallbacks,
    onToggleQuickControl: () -> Unit,
    onOpenCoolSuite: () -> Unit,
    onOpenFpsSuite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A0C13))
            .border(0.8.dp, CyberBorder, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: [X] TURBO X + Home, Settings, Games, Cool, Minimize, Power
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(DockCrimson.copy(alpha = 0.22f))
                        .border(1.dp, DockCrimson, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("X", color = DockCrimson, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                }
                if (isWideLandscape) {
                    Text(
                        text = "TURBO X",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = TextPrimary
                    )
                }
            }
            DockCircleIconBtn(Icons.Rounded.Home, "Home", "overlay_home", onClick = callbacks.onHomeClick)
            DockCircleIconBtn(Icons.Rounded.Settings, "Settings", "overlay_settings", onClick = callbacks.onSettingsClick)
            DockCircleIconBtn(Icons.Rounded.SportsEsports, "Games", "overlay_games", onClick = callbacks.onGamesClick)
            DockCircleIconBtn(Icons.Rounded.AcUnit, "Cooling Suite", "overlay_cool_suite_btn", tint = ElectricCyan, onClick = onOpenCoolSuite)
            DockCircleIconBtn(Icons.Rounded.KeyboardArrowDown, "Minimize", "overlay_g_handle", onClick = callbacks.onMinimizeClick)
            DockCircleIconBtn(Icons.Rounded.PowerSettingsNew, "Power Exit", "overlay_power", tint = DockCrimson, onClick = callbacks.onPowerExitClick)
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right: Quick Control, Crosshair, GPU XXHz pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            DockBottomPill(
                label = "Quick Control",
                icon = Icons.Rounded.Tune,
                active = quickControlOpen,
                testTag = "update11_quick_control_pill",
                onClick = onToggleQuickControl
            )
            DockBottomPill(
                label = if (settings.crosshairStyle == CrosshairStyle.NONE) "Crosshair" else settings.crosshairStyle.label,
                icon = Icons.Rounded.MyLocation,
                active = settings.crosshairStyle != CrosshairStyle.NONE,
                testTag = "overlay_tool_crosshair",
                onClick = callbacks.onCycleCrosshair
            )
            DockBottomPill(
                label = "GPU ${telemetry.displayRefreshRateHz}Hz",
                icon = Icons.Rounded.Memory,
                active = settings.frameRateTarget > 60,
                testTag = "update11_gpu_hz_pill",
                onClick = onOpenFpsSuite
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
            .size(28.dp)
            .clip(CircleShape)
            .background(DockCardDark)
            .border(0.9.dp, CyberBorder, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(14.dp))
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
