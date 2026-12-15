package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.ScrollState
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
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairStyle
import com.example.data.GamePanelStyle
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

private val RogCrimson = Color(0xFFFF1E42)
private val HyperGold = Color(0xFFFFB300)
private val HyperCyan = Color(0xFF00E5C3)
private val RedMagicCyan = Color(0xFF00E5FF)

/**
 * Restored Update 1.1 Multi-Skin Overlay Renderer for:
 * - ROG_STYLE (ROG Tactical Genie)
 * - XIAOMI_STYLE (HyperOS Game Turbo)
 * - REDMAGIC_STYLE (RedMagic Cyber Matrix)
 */
@Composable
internal fun Update11LegacySkinOverlay(
    style: GamePanelStyle,
    isWideLandscape: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    showFrameDropBanner: Boolean = false,
    brightnessFraction: Float,
    volumeFraction: Float,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    onOpenPerfSuite: (Update11PerfTab) -> Unit,
    compactWindowMode: Boolean = false
) {
    var rightTab by remember(style) { mutableIntStateOf(0) }

    val primaryAccent = when (style) {
        GamePanelStyle.ROG_STYLE -> RogCrimson
        GamePanelStyle.XIAOMI_STYLE -> HyperGold
        GamePanelStyle.REDMAGIC_STYLE -> RogCrimson
        else -> RogCrimson
    }
    val secondaryAccent = when (style) {
        GamePanelStyle.ROG_STYLE -> ElectricCyan
        GamePanelStyle.XIAOMI_STYLE -> HyperCyan
        GamePanelStyle.REDMAGIC_STYLE -> RedMagicCyan
        else -> ElectricCyan
    }
    val outerShape = when (style) {
        GamePanelStyle.XIAOMI_STYLE -> RoundedCornerShape(22.dp)
        else -> CutCornerShape(18.dp)
    }
    val tileShape = when (style) {
        GamePanelStyle.XIAOMI_STYLE -> RoundedCornerShape(14.dp)
        else -> CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp, topEnd = 3.dp, bottomStart = 3.dp)
    }

    val tacticalTiles = listOf(
        DockToolTile("active_info", "Active info", Icons.Rounded.MonitorHeart, settings.activeInfoHud, "overlay_tool_active_info", accent = primaryAccent, onClick = callbacks.onToggleActiveInfo),
        DockToolTile("footsteps", "FPS Footsteps", Icons.Rounded.GraphicEq, settings.effectSoundEnabled, "overlay_tool_audio_pro", accent = primaryAccent, onClick = callbacks.onToggleEffectSound),
        DockToolTile("scaling", "Screen scaling", Icons.Rounded.AspectRatio, settings.screenScalingWide, "overlay_tool_scaling", accent = secondaryAccent, onClick = callbacks.onToggleScreenScaling),
        DockToolTile("keymap", "KeyMap Trigger", Icons.Rounded.Gamepad, settings.keyMapTriggerVisible, "overlay_tool_keymap", accent = secondaryAccent, onClick = callbacks.onToggleKeyMap),
        DockToolTile("turbo_x", "Turbo X mode", Icons.Rounded.Speed, settings.turboXMode, "overlay_tool_turbo_x", accent = primaryAccent, onClick = callbacks.onToggleTurboX),
        DockToolTile("data_panel", "Data Panel", Icons.Rounded.DataUsage, settings.dataPanelVisible, "overlay_tool_data_panel", accent = secondaryAccent, onClick = callbacks.onToggleDataPanel),
        DockToolTile(
            "crosshair",
            "Crosshair: ${settings.crosshairStyle.label}",
            Icons.Rounded.MyLocation,
            settings.crosshairStyle != CrosshairStyle.NONE,
            "overlay_tool_crosshair",
            accent = primaryAccent,
            onClick = callbacks.onCycleCrosshair
        ),
        DockToolTile(
            "color",
            "Color: ${settings.screenColorMode.label}",
            Icons.Rounded.ColorLens,
            settings.screenColorMode != ScreenColorMode.DEFAULT,
            "overlay_tool_screen_color",
            accent = secondaryAccent,
            onClick = callbacks.onCycleScreenColor
        ),
        DockToolTile("zoom", "Screen Zoom", Icons.Rounded.ZoomIn, settings.screenZoomEnabled, "overlay_tool_zoom", accent = primaryAccent, onClick = callbacks.onToggleScreenZoom)
    )

    val systemTiles = listOf(
        DockToolTile("ping", telemetry.pingMs?.let { "Ping ${it}ms" } ?: "Reduce ping", Icons.Rounded.NetworkCheck, telemetry.pingMs != null, "overlay_tool_ping", accent = secondaryAccent, onClick = callbacks.onPingTest),
        DockToolTile("bg", "Background ctrl", Icons.Rounded.Apps, settings.backgroundControlEnabled, "overlay_tool_bg_control", accent = primaryAccent, onClick = callbacks.onToggleBackgroundControl),
        DockToolTile("stopwatch", "Stopwatch", Icons.Rounded.Timer, isStopwatchRunning || stopwatchSeconds > 0L, "overlay_tool_stopwatch", accent = secondaryAccent, onClick = callbacks.onToggleStopwatch),
        DockToolTile("cooling", "Cool Boost", Icons.Rounded.AcUnit, overlayPerfState.xCoolingEngineActive, "overlay_tool_cooling", accent = secondaryAccent, onClick = { (callbacks.onOneTapCooling ?: { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) })() }),
        DockToolTile("edge", "Touch Lock", Icons.Rounded.TouchApp, settings.edgeMistouchGuard, "overlay_tool_edge_guard", accent = primaryAccent, onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }),
        DockToolTile("mute", "Mute Notif", Icons.Rounded.NotificationsOff, settings.notificationMuteMode, "overlay_tile_no_notif", accent = primaryAccent, onClick = callbacks.onToggleNoNotifications),
        DockToolTile("dnd", "No Calls", Icons.Rounded.PhoneDisabled, settings.dndMode, "overlay_tile_dnd", accent = primaryAccent, onClick = callbacks.onToggleDnd),
        DockToolTile("capture", "Screenshot", Icons.Rounded.Crop, false, "overlay_tile_screenshot", accent = secondaryAccent, onClick = callbacks.onScreenshotInfo),
        DockToolTile("wifi", "Wi-Fi", Icons.Rounded.Wifi, false, "overlay_tile_wifi", accent = secondaryAccent, onClick = callbacks.onOpenWifi)
    )

    val legacyDockCard: @Composable (Modifier) -> Unit = { cardMod ->
        Column(
            modifier = cardMod
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = if (isWideLandscape) 4.dp else 10.dp)
                .widthIn(max = if (isWideLandscape) 660.dp else 430.dp)
                .fillMaxWidth()
                .heightIn(max = if (isWideLandscape) 248.dp else 390.dp)
                .clip(outerShape)
                .background(Brush.verticalGradient(listOf(Color(0xF20E121D), Color(0xF5080A11))))
                .border(
                    width = 1.1.dp,
                    brush = Brush.horizontalGradient(listOf(primaryAccent.copy(alpha = 0.75f), secondaryAccent.copy(alpha = 0.75f))),
                    shape = outerShape
                )
                .pointerInput(Unit) { detectTapGestures { /* shield */ } }
                .padding(horizontal = 10.dp, vertical = if (isWideLandscape) 6.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (isWideLandscape) 4.dp else 7.dp)
        ) {
            // Top Bar (Home, Settings, Games, Power + Brand Badge + Perf Suite Trigger)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegacyNavIcon(Icons.Rounded.Home, "Home", "overlay_home", tileShape, primaryAccent, callbacks.onHomeClick)
                    LegacyNavIcon(Icons.Rounded.Settings, "Settings", "overlay_settings", tileShape, secondaryAccent, callbacks.onSettingsClick)
                    LegacyNavIcon(Icons.Rounded.SportsEsports, "Games", "overlay_games", tileShape, secondaryAccent, callbacks.onGamesClick)
                    LegacyNavIcon(Icons.Rounded.PowerSettingsNew, "Power", "overlay_power", tileShape, primaryAccent, callbacks.onPowerExitClick)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (style == GamePanelStyle.REDMAGIC_STYLE) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            drawCircle(secondaryAccent.copy(alpha = 0.75f), radius = size.minDimension / 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx()))
                            drawCircle(primaryAccent.copy(alpha = 0.85f), radius = 2.5.dp.toPx())
                        }
                    }

                    Row(
                        modifier = Modifier
                            .testTag("perf_suite_trigger_chip")
                            .clip(tileShape)
                            .background(Color(0xFF151926))
                            .border(1.dp, secondaryAccent, tileShape)
                            .clickable { onOpenPerfSuite(Update11PerfTab.BOOST) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "7 Modes Perf Suite", tint = secondaryAccent, modifier = Modifier.size(12.dp))
                        Text("7 MODES", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
                    }

                    val fpsBadge = if (telemetry.actualFps > 0) "${telemetry.actualFps} FPS" else "${telemetry.displayRefreshRateHz}Hz"
                    val brandTitle = when (style) {
                        GamePanelStyle.ROG_STYLE -> "ROG GENIE • $fpsBadge"
                        GamePanelStyle.XIAOMI_STYLE -> "$fpsBadge • HyperOS"
                        GamePanelStyle.REDMAGIC_STYLE -> "REDMAGIC • $fpsBadge"
                        else -> "TURBO X • $fpsBadge"
                    }
                    Box(
                        modifier = Modifier
                            .clip(tileShape)
                            .background(if (style == GamePanelStyle.XIAOMI_STYLE) Color(0xFF10242A) else primaryAccent)
                            .border(1.dp, if (style == GamePanelStyle.XIAOMI_STYLE) secondaryAccent else Color(0xFFFF8AA0), tileShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = brandTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                            color = if (style == GamePanelStyle.XIAOMI_STYLE) secondaryAccent else Color.White,
                            maxLines = 1
                        )
                    }

                    LegacyNavIcon(Icons.Rounded.KeyboardArrowDown, "Hide", "overlay_hide_btn", tileShape, primaryAccent, callbacks.onMinimizeClick)
                }
            }

            if (showFrameDropBanner) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    FrameDropAlertPill(
                        riskLevel = overlayPerfState.frameDropRisk.level,
                        onMitigateOneTap = callbacks.onApplyFrameDropMitigation,
                        onSnooze = callbacks.onSnoozeFrameDropWarning
                    )
                }
            }

            // Skin-specific Top Mode Banner
            LegacyModeBanner(
                style = style,
                isWideLandscape = isWideLandscape,
                settings = settings,
                telemetry = telemetry,
                primaryAccent = primaryAccent,
                secondaryAccent = secondaryAccent,
                shape = tileShape,
                onSelectCpuMode = callbacks.onSelectCpuMode,
                onBoostRam = callbacks.onBoostRam
            )

            // Main Body: Telemetry + Sliders vs Paginated/Tabbed Tool Grid
            val bodyContent: @Composable (Modifier) -> Unit = { bodyMod ->
                if (isWideLandscape) {
                    Row(
                        modifier = bodyMod.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val leftScrollState = remember(style) { ScrollState(0) }
                        LegacyTelemetryAndSlidersCard(
                            settings = settings,
                            telemetry = telemetry,
                            brightnessFraction = brightnessFraction,
                            volumeFraction = volumeFraction,
                            primaryAccent = primaryAccent,
                            secondaryAccent = secondaryAccent,
                            shape = tileShape,
                            callbacks = callbacks,
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight()
                                .verticalScroll(leftScrollState)
                        )
                        LegacyToolsGridPanel(
                            style = style,
                            isWideLandscape = true,
                            rightTab = rightTab,
                            onSelectTab = { rightTab = it },
                            tacticalTiles = tacticalTiles,
                            systemTiles = systemTiles,
                            primaryAccent = primaryAccent,
                            secondaryAccent = secondaryAccent,
                            shape = tileShape,
                            stopwatchSeconds = stopwatchSeconds,
                            isStopwatchRunning = isStopwatchRunning,
                            callbacks = callbacks,
                            modifier = Modifier
                                .weight(0.58f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    Column(
                        modifier = bodyMod
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LegacyTelemetryAndSlidersCard(
                            settings = settings,
                            telemetry = telemetry,
                            brightnessFraction = brightnessFraction,
                            volumeFraction = volumeFraction,
                            primaryAccent = primaryAccent,
                            secondaryAccent = secondaryAccent,
                            shape = tileShape,
                            callbacks = callbacks,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LegacyToolsGridPanel(
                            style = style,
                            isWideLandscape = false,
                            rightTab = rightTab,
                            onSelectTab = { rightTab = it },
                            tacticalTiles = tacticalTiles,
                            systemTiles = systemTiles,
                            primaryAccent = primaryAccent,
                            secondaryAccent = secondaryAccent,
                            shape = tileShape,
                            stopwatchSeconds = stopwatchSeconds,
                            isStopwatchRunning = isStopwatchRunning,
                            callbacks = callbacks,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            bodyContent(Modifier.weight(1f))
        }
    }

    if (compactWindowMode) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .testTag("overlay_legacy_skin_${style.name}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, primaryAccent, RoundedCornerShape(999.dp))
            }
            legacyDockCard(Modifier)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overlay_legacy_skin_${style.name}")
        ) {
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

            legacyDockCard(Modifier.align(Alignment.BottomCenter))

            if (statusMessage != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = 6.dp)
                ) {
                    OverlayStatusPill(statusMessage, primaryAccent, RoundedCornerShape(999.dp))
                }
            }
        }
    }
}

@Composable
private fun LegacyNavIcon(
    icon: ImageVector,
    desc: String,
    tag: String,
    shape: androidx.compose.ui.graphics.Shape,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(tag)
            .size(28.dp)
            .clip(shape)
            .background(Color(0xFF141824))
            .border(1.dp, accent.copy(alpha = 0.6f), shape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = TextPrimary, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun LegacyModeBanner(
    style: GamePanelStyle,
    isWideLandscape: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    primaryAccent: Color,
    secondaryAccent: Color,
    shape: androidx.compose.ui.graphics.Shape,
    onSelectCpuMode: (CpuMode) -> Unit,
    onBoostRam: () -> Unit
) {
    when (style) {
        GamePanelStyle.ROG_STYLE -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFF101420))
                    .border(1.dp, CyberBorder, shape),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    CpuMode.ENERGY_SAVING to "ECO",
                    CpuMode.BALANCED to "BALANCE",
                    CpuMode.ACCELERATION to "X-MODE"
                ).forEach { (mode, title) ->
                    val selected = settings.cpuMode == mode || (mode == CpuMode.ACCELERATION && settings.cpuMode == CpuMode.MAX_PERFORMANCE)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (selected) primaryAccent.copy(alpha = 0.25f) else Color.Transparent)
                            .border(if (selected) 1.2.dp else 0.dp, if (selected) primaryAccent else Color.Transparent, shape)
                            .clickable { onSelectCpuMode(mode) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(title, style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = if (selected) Color.White else TextSecondary)
                    }
                }
            }
        }
        GamePanelStyle.XIAOMI_STYLE -> {
            val cpuStr = if (telemetry.cpuFreqMHz > 0) "${telemetry.cpuFreqMHz} MHz" else "N/A"
            val tempStr = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "N/A"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFF121724))
                    .border(1.dp, primaryAccent.copy(alpha = 0.65f), shape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("GAME TURBO BOOSTED", style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = primaryAccent)
                    Text("CPU $cpuStr • RAM ${telemetry.ramUsedPercent}% • $tempStr", style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF192235))
                            .border(1.dp, secondaryAccent, RoundedCornerShape(999.dp))
                            .clickable {
                                val next = if (settings.cpuMode == CpuMode.ACCELERATION) CpuMode.BALANCED else CpuMode.ACCELERATION
                                onSelectCpuMode(next)
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(if (settings.cpuMode == CpuMode.BALANCED) "Balanced" else "Wild", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Row(
                        modifier = Modifier
                            .testTag("overlay_ram_boost_pill")
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(primaryAccent, secondaryAccent)))
                            .clickable { onBoostRam() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = "Boost", tint = Color.Black, modifier = Modifier.size(13.dp))
                        Text("Boost", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.Black)
                    }
                }
            }
        }
        else -> {
            val cpuStr = if (telemetry.cpuFreqMHz > 0) "${telemetry.cpuFreqMHz} MHz" else "N/A"
            val tempStr = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C FAN", telemetry.batteryTempCelsius) else "THERMAL N/A"
            if (isWideLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1.35f)
                            .clip(shape)
                            .background(Color(0xFF131520))
                            .border(1.dp, primaryAccent, shape)
                            .clickable {
                                val next = if (settings.cpuMode == CpuMode.MAX_PERFORMANCE) CpuMode.ACCELERATION else CpuMode.MAX_PERFORMANCE
                                onSelectCpuMode(next)
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (settings.cpuMode == CpuMode.BALANCED) "BALANCE" else "DIABLO TURBO", style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = primaryAccent)
                        Text(cpuStr, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.85f)
                            .testTag("overlay_ram_boost_pill")
                            .clip(shape)
                            .background(Color(0xFF0E1B24))
                            .border(1.dp, secondaryAccent, shape)
                            .clickable { onBoostRam() }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("TURBO ${telemetry.ramUsedPercent}%", style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = secondaryAccent)
                    }
                    Text(
                        tempStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = primaryAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(0.75f)
                            .clip(shape)
                            .background(Color(0x28FF1E42))
                            .border(0.8.dp, primaryAccent.copy(alpha = 0.6f), shape)
                            .padding(vertical = 4.dp)
                    )
                    Text(
                        "${telemetry.displayRefreshRateHz}Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(0.45f)
                            .clip(shape)
                            .background(Color(0x2200E5FF))
                            .border(0.8.dp, secondaryAccent.copy(alpha = 0.6f), shape)
                            .padding(vertical = 4.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(shape)
                                .background(Color(0xFF131520))
                                .border(1.dp, primaryAccent, shape)
                                .clickable {
                                    val next = if (settings.cpuMode == CpuMode.MAX_PERFORMANCE) CpuMode.ACCELERATION else CpuMode.MAX_PERFORMANCE
                                    onSelectCpuMode(next)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (settings.cpuMode == CpuMode.BALANCED) "BALANCE" else "DIABLO TURBO", style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = primaryAccent)
                            Text(cpuStr, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("overlay_ram_boost_pill")
                                .clip(shape)
                                .background(Color(0xFF0E1B24))
                                .border(1.dp, secondaryAccent, shape)
                                .clickable { onBoostRam() }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("TURBO ${telemetry.ramUsedPercent}%", style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = secondaryAccent)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tempStr, style = MaterialTheme.typography.labelSmall, color = primaryAccent, textAlign = TextAlign.Center, modifier = Modifier.weight(1f).clip(shape).background(Color(0x28FF1E42)).border(0.8.dp, primaryAccent.copy(alpha = 0.6f), shape).padding(vertical = 2.dp))
                        Text("${telemetry.displayRefreshRateHz}Hz", style = MaterialTheme.typography.labelSmall, color = secondaryAccent, textAlign = TextAlign.Center, modifier = Modifier.weight(1f).clip(shape).background(Color(0x2200E5FF)).border(0.8.dp, secondaryAccent.copy(alpha = 0.6f), shape).padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LegacyTelemetryAndSlidersCard(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    brightnessFraction: Float,
    volumeFraction: Float,
    primaryAccent: Color,
    secondaryAccent: Color,
    shape: androidx.compose.ui.graphics.Shape,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier
) {
    val cpuFormatted = when {
        telemetry.cpuFreqMHz <= 0 -> "N/A"
        settings.cpuUnitFormat == CpuUnitFormat.GHZ -> String.format(Locale.US, "%.2f GHz", telemetry.cpuFreqMHz / 1000f)
        else -> "${telemetry.cpuFreqMHz} MHz"
    }
    val cpuProg = if (telemetry.cpuFreqMHz > 0) (telemetry.cpuFreqMHz / 3200f).coerceIn(0.1f, 1f) else 0f
    val ramProg = (telemetry.ramUsedPercent / 100f).coerceIn(0.05f, 1f)

    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF10131E))
            .border(1.dp, CyberBorder, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CPU FREQUENCY", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = TextMuted)
            Text(cpuFormatted, style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = TextPrimary)
        }
        LinearProgressIndicator(progress = { cpuProg }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)), color = primaryAccent, trackColor = Color(0xFF1E2334))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("MEMORY LOAD", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = TextMuted)
            Text("${telemetry.ramUsedPercent}% (${telemetry.ramAvailableMb}MB)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = TextPrimary)
        }
        LinearProgressIndicator(progress = { ramProg }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)), color = secondaryAccent, trackColor = Color(0xFF1E2334))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val tempStr = if (telemetry.batteryTempCelsius > 0f) String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius) else "N/A"
            val netStr = telemetry.pingMs?.let { "${it}ms" } ?: telemetry.networkType.ifBlank { "Net" }
            Box(modifier = Modifier.weight(1f).clip(shape).background(Color(0x22FFB300)).border(0.8.dp, CyberAmber.copy(alpha = 0.6f), shape).padding(vertical = 3.dp), contentAlignment = Alignment.Center) {
                Text(tempStr, style = MaterialTheme.typography.labelSmall, color = CyberAmber)
            }
            Box(modifier = Modifier.weight(1f).clip(shape).background(Color(0x2200E5FF)).border(0.8.dp, secondaryAccent.copy(alpha = 0.6f), shape).padding(vertical = 3.dp), contentAlignment = Alignment.Center) {
                Text(netStr, style = MaterialTheme.typography.labelSmall, color = secondaryAccent)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("overlay_purge_boost_btn")
                .clip(shape)
                .background(primaryAccent)
                .clickable { callbacks.onBoostRam() }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("PURGE & BOOST RAM", style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
        }

        EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, primaryAccent, callbacks.onBrightnessChange)
        EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, secondaryAccent, callbacks.onVolumeChange)
    }
}

@Composable
private fun LegacyToolsGridPanel(
    style: GamePanelStyle,
    isWideLandscape: Boolean,
    rightTab: Int,
    onSelectTab: (Int) -> Unit,
    tacticalTiles: List<DockToolTile>,
    systemTiles: List<DockToolTile>,
    primaryAccent: Color,
    secondaryAccent: Color,
    shape: androidx.compose.ui.graphics.Shape,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier
) {
    val tabNames = when (style) {
        GamePanelStyle.XIAOMI_STYLE -> "Utilities" to "Quick Controls"
        GamePanelStyle.REDMAGIC_STYLE -> "ESPORTS PLUGINS" to "SYSTEM MATRIX"
        else -> "TACTICAL TOOLS" to "SYSTEM CONTROLS"
    }
    val shownTiles = if (rightTab == 0) tacticalTiles else systemTiles
    val gridScrollState = remember(style) { ScrollState(0) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0xFF121622))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(tabNames.first, tabNames.second).forEachIndexed { idx, title ->
                val selected = rightTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(if (selected) (if (style == GamePanelStyle.ROG_STYLE) primaryAccent else secondaryAccent) else Color.Transparent)
                        .clickable { onSelectTab(idx) }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = if (selected && style != GamePanelStyle.ROG_STYLE) Color.Black else if (selected) Color.White else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Column(
            modifier = if (isWideLandscape) {
                Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(gridScrollState)
            } else {
                Modifier.fillMaxWidth()
            },
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            shownTiles.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEach { tile ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .testTag(tile.testTag)
                                .minimumInteractiveComponentSize()
                                .clip(shape)
                                .background(if (tile.active) tile.accent.copy(alpha = 0.22f).compositeOver(Color(0xFF141824)) else Color(0xFF141824))
                                .border(1.dp, if (tile.active) tile.accent else CyberBorder, shape)
                                .clickable { tile.onClick() }
                                .padding(horizontal = 4.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(tile.icon, contentDescription = tile.label, tint = if (tile.active) tile.accent else TextPrimary, modifier = Modifier.size(15.dp))
                            Text(
                                text = tile.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                color = if (tile.active) Color.White else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }

            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(stopwatchSeconds, isStopwatchRunning, primaryAccent, shape, callbacks.onToggleStopwatch, callbacks.onResetStopwatch)
            }

            EsportsQuickAppBar(shape = shape, callbacks = callbacks)
        }
    }
}
