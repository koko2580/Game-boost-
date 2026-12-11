package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CrosshairStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.TurboPluginId
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DESIGN 1: TURBO X — X-MODE BOTTOM TACTICAL HUD
 *
 * Visual & Tactical Architecture:
 * - Dark obsidian/charcoal chamfered trapezoid chassis (`#0A0C10` - `#161922`) with subtle
 *   glowing crimson (`#E11D48` / `#FF2A4B`) accents and 4-slat corner louver vents.
 * - Top Telemetry Strip: FPS / Refresh Rate, Device Temp (°C), RAM/System %, Network Ping (MS),
 *   and SoC CPU Frequency in tabular numerals (`tnum`), paired with the crimson 120Hz Assistant pill.
 * - Center Performance Hub: `X-MODE` mode switcher bar, live clock & diagonal green battery bars,
 *   central `TURBO X` / `GAME SPACE` branding, and compact utility controls (mode selector, active HUD,
 *   collapse/minimize, and settings).
 * - Left & Right 2x3 icon-above-label feature wings + expandable Quick Control & Edge Tool drawers
 *   preserving every Update 1.1 & 1.2 feature.
 *
 * Non-Root Android Compatibility (Android 8–16 / API 26–36):
 * - Floating window rendering uses `TYPE_APPLICATION_OVERLAY` gated by `Settings.canDrawOverlays()`,
 *   hosted inside a `FOREGROUND_SERVICE_TYPE_SPECIAL_USE` foreground service (`GameOverlayService`).
 * - Do Not Disturb ("No calls") requires `ACCESS_NOTIFICATION_POLICY` (`NotificationManager.isNotificationPolicyAccessGranted`);
 *   otherwise the service degrades gracefully and prompts user grant.
 * - System brightness & auto-rotation edits in Quick Control require `WRITE_SETTINGS` (`Settings.System.canWrite()`).
 * - Refresh-rate locking & CPU/GPU tuning operate strictly without root or Shizuku using Android
 *   `WindowManager.LayoutParams.preferredDisplayModeId`, `Surface.setFrameRate` voting, and ADPF `PerformanceHintManager`.
 */

private data class XModeCircleAction(
    val id: String,
    val label: String,
    val icon: ImageVector?,
    val customGlyph: XModeCustomGlyph?,
    val badgeText: String?,
    val isActive: Boolean,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
internal fun XModeDockOverlayContent(
    isWideLandscape: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    brightnessFraction: Float,
    volumeFraction: Float,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    callbacks: OverlayCallbacks,
    onOpen120HzAssistant: () -> Unit,
    autoBrightness: Boolean = false,
    autoRotate: Boolean = false
) {
    var activeDrawer by remember { mutableStateOf(XModeDrawer.NONE) }
    var cpuMenuExpanded by remember { mutableStateOf(false) }

    val pulseAlpha = if (!settings.lowRamOverlayMode) {
        val inf = rememberInfiniteTransition(label = "xmode_pulse")
        val v by inf.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "xmode_pulse_alpha"
        )
        v
    } else {
        0.90f
    }

    val clockLabel = remember(telemetry.batteryPercent) {
        SimpleDateFormat("H:mm", Locale.US).format(Date())
    }
    val hasMobaTimers = TurboPluginId.MOBA_TIMERS.id in settings.enabledPluginIds

    // Left 2x3 tactical control wing matching Reference Screenshot proportions
    val leftActions = remember(
        settings.frameRateTarget,
        settings.highFpsModeEnabled,
        settings.frameDropProtectionEnabled,
        settings.backgroundControlEnabled,
        settings.notificationMuteMode,
        settings.dndMode,
        settings.edgeMistouchGuard,
        callbacks
    ) {
        listOf(
            XModeCircleAction(
                id = "refresh_rate",
                label = "Refresh rate",
                icon = null,
                customGlyph = null,
                badgeText = "${settings.frameRateTarget}",
                isActive = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                testTag = "overlay_tile_frame_rate",
                onClick = callbacks.onCycleFrameRate
            ),
            XModeCircleAction(
                id = "bypass_charging",
                label = "Bypass charging",
                icon = null,
                customGlyph = XModeCustomGlyph.BYPASS_CHARGING,
                badgeText = null,
                isActive = settings.frameDropProtectionEnabled,
                testTag = "overlay_tool_drop_guard",
                onClick = {
                    (callbacks.onOneTapDropGuard ?: {
                        callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled)
                    })()
                }
            ),
            XModeCircleAction(
                id = "background_mode",
                label = "Background Mode",
                icon = Icons.Rounded.Apps,
                customGlyph = null,
                badgeText = null,
                isActive = settings.backgroundControlEnabled,
                testTag = "overlay_tool_bg",
                onClick = callbacks.onToggleBackgroundControl
            ),
            XModeCircleAction(
                id = "no_alerts",
                label = "No alerts",
                icon = Icons.Rounded.NotificationsOff,
                customGlyph = null,
                badgeText = null,
                isActive = settings.notificationMuteMode,
                testTag = "overlay_tile_no_notif",
                onClick = callbacks.onToggleNoNotifications
            ),
            XModeCircleAction(
                id = "no_calls",
                label = "No calls",
                icon = Icons.Rounded.PhoneDisabled,
                customGlyph = null,
                badgeText = null,
                isActive = settings.dndMode,
                testTag = "overlay_tile_dnd",
                onClick = callbacks.onToggleDnd
            ),
            XModeCircleAction(
                id = "nav_blocking",
                label = "Navigation blocking",
                icon = null,
                customGlyph = XModeCustomGlyph.NAV_BLOCKING,
                badgeText = null,
                isActive = settings.edgeMistouchGuard,
                testTag = "overlay_tool_edge_guard",
                onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }
            )
        )
    }

    // Right 2x3 tactical control wing matching Reference Screenshot proportions
    val rightActions = remember(
        settings.keyMapTriggerVisible,
        activeDrawer,
        settings.crosshairStyle,
        settings.totalBoostCount,
        callbacks
    ) {
        listOf(
            XModeCircleAction(
                id = "air_triggers",
                label = "AirTriggers",
                icon = null,
                customGlyph = XModeCustomGlyph.AIR_TRIGGERS,
                badgeText = null,
                isActive = settings.keyMapTriggerVisible,
                testTag = "overlay_tool_keymap",
                onClick = callbacks.onToggleKeyMap
            ),
            XModeCircleAction(
                id = "edge_tool",
                label = "Edge tool",
                icon = Icons.Rounded.DashboardCustomize,
                customGlyph = null,
                badgeText = null,
                isActive = activeDrawer == XModeDrawer.EDGE_TOOL,
                testTag = "overlay_xmode_edge_tool",
                onClick = {
                    activeDrawer = if (activeDrawer == XModeDrawer.EDGE_TOOL) XModeDrawer.NONE else XModeDrawer.EDGE_TOOL
                }
            ),
            XModeCircleAction(
                id = "record",
                label = "Record",
                icon = Icons.Rounded.RadioButtonChecked,
                customGlyph = null,
                badgeText = null,
                isActive = false,
                testTag = "overlay_tile_screenshot",
                onClick = callbacks.onScreenshotInfo
            ),
            XModeCircleAction(
                id = "quick_control",
                label = "Quick Control",
                icon = Icons.Rounded.Tune,
                customGlyph = null,
                badgeText = null,
                isActive = activeDrawer == XModeDrawer.QUICK_CONTROL,
                testTag = "overlay_xmode_quick_control",
                onClick = {
                    activeDrawer = if (activeDrawer == XModeDrawer.QUICK_CONTROL) XModeDrawer.NONE else XModeDrawer.QUICK_CONTROL
                }
            ),
            XModeCircleAction(
                id = "crosshair",
                label = "Crosshair",
                icon = Icons.Rounded.MyLocation,
                customGlyph = null,
                badgeText = null,
                isActive = settings.crosshairStyle != CrosshairStyle.NONE,
                testTag = "overlay_tool_crosshair",
                onClick = callbacks.onCycleCrosshair
            ),
            XModeCircleAction(
                id = "macro",
                label = "Macro",
                icon = null,
                customGlyph = XModeCustomGlyph.MACRO_BOLT,
                badgeText = null,
                isActive = settings.totalBoostCount > 0,
                testTag = "overlay_ram_boost_pill",
                onClick = callbacks.onBoostRam
            )
        )
    }

    val drawerOpen = activeDrawer != XModeDrawer.NONE
    RogBottomCockpitShell(
        isWideLandscape = isWideLandscape,
        lowRamOverlayMode = settings.lowRamOverlayMode,
        rootTag = "overlay_xmode_dock_root",
        maxLandscapeHeightFraction = if (drawerOpen) 0.94f else 0.56f,
        maxLandscapeHeightDp = if (drawerOpen) 356.dp else 206.dp,
        maxPortraitHeightFraction = if (drawerOpen) 0.88f else 0.72f,
        onDismissToHandle = callbacks.onMinimizeClick
    ) { _, _ ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(
                    message = statusMessage,
                    accent = XModeCrimson,
                    shape = CutCornerShape(6.dp)
                )
            }
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = XModeCrimson,
                    shape = CutCornerShape(6.dp),
                    onToggle = callbacks.onToggleStopwatch,
                    onReset = callbacks.onResetStopwatch
                )
            }

            if (activeDrawer != XModeDrawer.NONE) {
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    XModeToolDrawerCard(
                        drawer = activeDrawer,
                        settings = settings,
                        overlayPerfState = overlayPerfState,
                        brightnessFraction = brightnessFraction,
                        volumeFraction = volumeFraction,
                        autoBrightness = autoBrightness,
                        autoRotate = autoRotate,
                        stopwatchSeconds = stopwatchSeconds,
                        isStopwatchRunning = isStopwatchRunning,
                        hasMobaTimers = hasMobaTimers,
                        callbacks = callbacks,
                        onOpen120HzAssistant = onOpen120HzAssistant,
                        onClose = { activeDrawer = XModeDrawer.NONE }
                    )
                }
            }

            if (isWideLandscape) {
                XModeLandscapeConsole(
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    clockLabel = clockLabel,
                    pulseAlpha = pulseAlpha,
                    leftActions = leftActions,
                    rightActions = rightActions,
                    cpuMenuExpanded = cpuMenuExpanded,
                    onToggleCpuMenu = { cpuMenuExpanded = it },
                    callbacks = callbacks,
                    onOpen120HzAssistant = onOpen120HzAssistant
                )
            } else {
                XModePortraitConsole(
                    settings = settings,
                    telemetry = telemetry,
                    cpuDisplayValue = cpuDisplayValue,
                    cpuDisplayUnit = cpuDisplayUnit,
                    clockLabel = clockLabel,
                    pulseAlpha = pulseAlpha,
                    allActions = leftActions + rightActions,
                    cpuMenuExpanded = cpuMenuExpanded,
                    onToggleCpuMenu = { cpuMenuExpanded = it },
                    callbacks = callbacks,
                    onOpen120HzAssistant = onOpen120HzAssistant
                )
            }
        }
    }
}

@Composable
private fun XModeLandscapeConsole(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    clockLabel: String,
    pulseAlpha: Float,
    leftActions: List<XModeCircleAction>,
    rightActions: List<XModeCircleAction>,
    cpuMenuExpanded: Boolean,
    onToggleCpuMenu: (Boolean) -> Unit,
    callbacks: OverlayCallbacks,
    onOpen120HzAssistant: () -> Unit
) {
    val chassisShape = remember {
        GenericShape { size, _ ->
            addPath(xModeTrapezoidChassisPath(size.width, size.height, isLandscape = true))
        }
    }
    val pullTabShape = remember {
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            moveTo(w * 0.14f, 0f)
            lineTo(w * 0.86f, 0f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top-center crimson pull-down chevron tab
        Box(
            modifier = Modifier
                .testTag("overlay_g_handle")
                .size(width = 64.dp, height = 12.dp)
                .clip(pullTabShape)
                .background(Brush.verticalGradient(listOf(XModeCrimson, XModeCrimsonDeep)))
                .border(0.8.dp, Color(0xFFFF889C).copy(alpha = 0.72f), pullTabShape)
                .clickable { callbacks.onMinimizeClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Collapse overlay",
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }

        // Top Telemetry Bridge: 120Hz Info Pill + FPS/Hz | Temp °C | RAM % | Ping MS | CPU Clock
        XModeTelemetryCrown(
            telemetry = telemetry,
            cpuDisplayValue = cpuDisplayValue,
            cpuDisplayUnit = cpuDisplayUnit,
            onOpen120HzAssistant = onOpen120HzAssistant,
            onPingTest = callbacks.onPingTest,
            modifier = Modifier.fillMaxWidth(0.58f)
        )

        // Main Trapezoid Winged Console
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(chassisShape)
                .drawWithCache {
                    val path = xModeTrapezoidChassisPath(size.width, size.height, isLandscape = true)
                    val bgBrush = Brush.verticalGradient(listOf(XModeObsidianTop, XModeObsidianBot))
                    val borderBrush = Brush.horizontalGradient(
                        listOf(
                            XModeCrimson.copy(alpha = 0.90f),
                            XModeRose.copy(alpha = 0.58f),
                            Color(0xFFFF6680),
                            XModeRose.copy(alpha = 0.58f),
                            XModeCrimson.copy(alpha = 0.90f)
                        )
                    )
                    val borderStroke = Stroke(width = 1.6.dp.toPx())
                    val louverW = 11.dp.toPx()
                    val louverH = 3.2.dp.toPx()
                    val stepY = 12.dp.toPx()
                    val startY = size.height * 0.25f
                    onDrawBehind {
                        drawPath(path, brush = bgBrush)
                        drawPath(path, brush = borderBrush, style = borderStroke)
                        // 4 crimson diagonal corner louvers on outer left and outer right slants
                        for (i in 0 until 4) {
                            val y = startY + i * stepY
                            val leftInset = (size.width * 0.042f) * (1f - (y / size.height))
                            val leftLouver = Path().apply {
                                moveTo(leftInset + 2f, y)
                                lineTo(leftInset + louverW, y + louverH)
                                lineTo(leftInset + louverW - 2f, y + louverH + 3.dp.toPx())
                                lineTo(leftInset, y + 3.dp.toPx())
                                close()
                            }
                            drawPath(leftLouver, color = XModeCrimson.copy(alpha = 0.94f))

                            val rightEdge = size.width - leftInset
                            val rightLouver = Path().apply {
                                moveTo(rightEdge - louverW, y + louverH)
                                lineTo(rightEdge - 2f, y)
                                lineTo(rightEdge, y + 3.dp.toPx())
                                lineTo(rightEdge - louverW + 2f, y + louverH + 3.dp.toPx())
                                close()
                            }
                            drawPath(rightLouver, color = XModeCrimson.copy(alpha = 0.94f))
                        }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // LEFT WING: 2x3 tactical action circles + TURBO X ENGINE bottom-left brand badge
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    XModeCircularWingGrid(
                        actions = leftActions,
                        columns = 3,
                        circleSize = 23.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .testTag("overlay_tool_turbo_x")
                            .clickable { callbacks.onToggleTurboX() }
                            .padding(start = 6.dp, bottom = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        TurboXTriangleEmblem(
                            accent = if (settings.turboXMode) XModeCrimson else Color.White,
                            size = 13.dp
                        )
                        @Suppress("DEPRECATION")
                        Text(
                            text = "TURBO X ENGINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                letterSpacing = 0.8.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = if (settings.turboXMode) XModeCrimson else Color(0xFFD5DBE8),
                            maxLines = 1
                        )
                    }
                }

                // CENTER PERFORMANCE HUB: X-MODE bar + Clock/Battery + TURBO X GAME SPACE + Compact Utility Bar
                XModeCenterPod(
                    settings = settings,
                    telemetry = telemetry,
                    clockLabel = clockLabel,
                    pulseAlpha = pulseAlpha,
                    cpuMenuExpanded = cpuMenuExpanded,
                    onToggleCpuMenu = onToggleCpuMenu,
                    callbacks = callbacks,
                    modifier = Modifier
                        .width(156.dp)
                        .fillMaxHeight()
                )

                // RIGHT WING: 2x3 tactical action circles + GPU crimson bottom-right badge
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    XModeCircularWingGrid(
                        actions = rightActions,
                        columns = 3,
                        circleSize = 23.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.padding(end = 6.dp, bottom = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        @Suppress("DEPRECATION")
                        Text(
                            text = if (settings.performanceBoostActive) "GPU BOOST ON" else "GPU",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 0.9.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = if (settings.performanceBoostActive) Color(0xFFFF7A90) else XModeCrimson,
                            modifier = Modifier
                                .testTag("overlay_tool_perf_boost")
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (settings.performanceBoostActive) XModeRose.copy(alpha = 0.24f)
                                    else Color.Transparent
                                )
                                .clickable { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun XModePortraitConsole(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    clockLabel: String,
    pulseAlpha: Float,
    allActions: List<XModeCircleAction>,
    cpuMenuExpanded: Boolean,
    onToggleCpuMenu: (Boolean) -> Unit,
    callbacks: OverlayCallbacks,
    onOpen120HzAssistant: () -> Unit
) {
    val chassisShape = remember {
        GenericShape { size, _ ->
            addPath(xModeTrapezoidChassisPath(size.width, size.height, isLandscape = false))
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .testTag("overlay_g_handle")
                .size(width = 64.dp, height = 14.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(Brush.verticalGradient(listOf(XModeCrimson, XModeCrimsonDeep)))
                .clickable { callbacks.onMinimizeClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse overlay", tint = Color.White, modifier = Modifier.size(14.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(chassisShape)
                .background(Brush.verticalGradient(listOf(XModeObsidianTop, XModeObsidianBot)))
                .border(1.5.dp, XModeCrimson.copy(alpha = 0.85f), chassisShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            XModeTelemetryCrown(
                telemetry = telemetry,
                cpuDisplayValue = cpuDisplayValue,
                cpuDisplayUnit = cpuDisplayUnit,
                onOpen120HzAssistant = onOpen120HzAssistant,
                onPingTest = callbacks.onPingTest,
                modifier = Modifier.fillMaxWidth()
            )

            XModeCenterPod(
                settings = settings,
                telemetry = telemetry,
                clockLabel = clockLabel,
                pulseAlpha = pulseAlpha,
                cpuMenuExpanded = cpuMenuExpanded,
                onToggleCpuMenu = onToggleCpuMenu,
                callbacks = callbacks,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
            )

            XModeCircularWingGrid(
                actions = allActions,
                columns = 4,
                circleSize = 30.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .testTag("overlay_tool_turbo_x")
                        .clickable { callbacks.onToggleTurboX() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TurboXTriangleEmblem(
                        accent = if (settings.turboXMode) XModeCrimson else Color.White,
                        size = 14.dp
                    )
                    Text(
                        text = "TURBO X ENGINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = if (settings.turboXMode) XModeCrimson else TextPrimary
                    )
                }
                Text(
                    text = if (settings.performanceBoostActive) "GPU ON" else "GPU",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic
                    ),
                    color = if (settings.performanceBoostActive) Color(0xFFFF7A90) else XModeCrimson,
                    modifier = Modifier
                        .testTag("overlay_tool_perf_boost")
                        .clip(RoundedCornerShape(4.dp))
                        .background(XModeRose.copy(alpha = if (settings.performanceBoostActive) 0.25f else 0.12f))
                        .border(1.dp, XModeCrimson.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                        .clickable { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) }
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun XModeTelemetryCrown(
    telemetry: HardwareTelemetry,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    onOpen120HzAssistant: () -> Unit,
    onPingTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val crownShape = remember {
        GenericShape { size, _ ->
            val bevel = 10f
            moveTo(bevel, 0f)
            lineTo(size.width - bevel, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
    }
    Row(
        modifier = modifier
            .testTag("overlay_telemetry_strip")
            .height(28.dp)
            .clip(crownShape)
            .background(Color(0xEE0A0C10))
            .border(1.dp, XModeCrimson.copy(alpha = 0.78f), crownShape)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Red gamepad + info pill opening 120Hz / System Assistant
        Row(
            modifier = Modifier
                .testTag("overlay_tool_120hz_fix")
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(XModeCrimson, XModeCrimsonDeep)))
                .clickable { onOpen120HzAssistant() }
                .padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.SportsEsports, contentDescription = "120Hz Engine", tint = Color.White, modifier = Modifier.size(12.dp))
            Icon(Icons.Rounded.Info, contentDescription = "System Assistant", tint = Color.White, modifier = Modifier.size(11.dp))
        }

        CrownDivider()
        CrownMetric(
            label = "FPS",
            value = "${telemetry.actualFps}",
            valueColor = Color.White
        )
        CrownDivider()
        CrownMetric(
            icon = Icons.Rounded.Thermostat,
            value = "${telemetry.batteryTempCelsius.toInt()}°C",
            valueColor = if (telemetry.batteryTempCelsius >= 42f) Color(0xFFFF7A90) else Color.White
        )
        CrownDivider()
        CrownMetric(
            icon = Icons.Rounded.SwapVert,
            value = "${telemetry.ramUsedPercent}%",
            valueColor = Color(0xFFD0D8EA)
        )
        CrownDivider()
        CrownMetric(
            icon = Icons.Rounded.NetworkCheck,
            value = telemetry.pingMs?.let { "${it}MS" } ?: "--",
            valueColor = EmeraldBright,
            modifier = Modifier
                .testTag("overlay_tool_ping")
                .clickable { onPingTest() }
        )
        CrownDivider()
        CrownMetric(
            icon = Icons.Rounded.Memory,
            value = "$cpuDisplayValue$cpuDisplayUnit",
            valueColor = Color.White
        )
    }
}

@Composable
private fun CrownDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(13.dp)
            .background(Color(0x38FFFFFF))
    )
}

@Composable
private fun CrownMetric(
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, fontWeight = FontWeight.Bold),
                color = XModeCrimson,
                modifier = Modifier
                    .border(0.8.dp, XModeCrimson.copy(alpha = 0.72f), RoundedCornerShape(2.dp))
                    .padding(horizontal = 2.dp)
            )
        } else if (icon != null) {
            Icon(icon, contentDescription = null, tint = XModeCrimson, modifier = Modifier.size(11.dp))
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun XModeCenterPod(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    clockLabel: String,
    pulseAlpha: Float,
    cpuMenuExpanded: Boolean,
    onToggleCpuMenu: (Boolean) -> Unit,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier
) {
    val bannerShape = CutCornerShape(6.dp)
    val bannerText = when (settings.cpuMode) {
        CpuMode.ENERGY_SAVING -> "X-MODE • SAVE"
        CpuMode.BALANCED -> "X-MODE • BAL"
        CpuMode.ACCELERATION -> "X-MODE"
        CpuMode.MAX_PERFORMANCE -> "X-MODE • MAX"
    }

    Column(
        modifier = modifier
            .drawWithCache {
                val dotColor = XModeCrimson.copy(alpha = 0.14f)
                val step = 7.dp.toPx()
                onDrawBehind {
                    var y = size.height * 0.42f
                    while (y < size.height * 0.86f) {
                        var x = 8f
                        while (x < size.width - 8f) {
                            drawCircle(dotColor, radius = 0.85f, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Bright Crimson X-MODE Mode Switcher Banner
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .testTag("overlay_cpu_mode_pill")
                    .fillMaxWidth()
                    .height(23.dp)
                    .clip(bannerShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                XModeCrimsonDeep,
                                XModeRose.copy(alpha = pulseAlpha),
                                XModeCrimson,
                                XModeRose.copy(alpha = pulseAlpha),
                                XModeCrimsonDeep
                            )
                        )
                    )
                    .border(0.8.dp, Color(0xFFFF9AAD).copy(alpha = 0.72f), bannerShape)
                    .clickable {
                        val entries = CpuMode.entries
                        val next = entries[(entries.indexOf(settings.cpuMode) + 1) % entries.size]
                        callbacks.onSelectCpuMode(next)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        letterSpacing = 1.4.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
            DropdownMenu(
                expanded = cpuMenuExpanded,
                onDismissRequest = { onToggleCpuMenu(false) }
            ) {
                CpuMode.entries.forEach { mode ->
                    DropdownMenuItem(
                        text = { Text(mode.label) },
                        onClick = {
                            onToggleCpuMenu(false)
                            callbacks.onSelectCpuMode(mode)
                        }
                    )
                }
            }
        }

        // Clock + 4 Diagonal Green Battery Bars + Percentage
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = clockLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color(0xFFCBD2E1)
            )
            DiagonalBatteryBars(percent = telemetry.batteryPercent)
            Text(
                text = "${telemetry.batteryPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = Color(0xFFCBD2E1)
            )
        }

        // Rebranded Central TURBO X / GAME SPACE Wordmark (matching reference hierarchy)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            @Suppress("DEPRECATION")
            Text(
                text = "TURBO X",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 19.sp,
                    lineHeight = 19.sp,
                    letterSpacing = 2.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = Color.White,
                maxLines = 1
            )
            @Suppress("DEPRECATION")
            Text(
                text = "GAME SPACE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    letterSpacing = 2.2.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = XModeCrimson,
                maxLines = 1
            )
        }

        // Compact Base Utility Controls: Mode Menu (left) + Active HUD & Minimize (center) + Settings Gear (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TurboXTriangleEmblem(
                accent = Color.White,
                size = 13.dp,
                modifier = Modifier
                    .testTag("overlay_mode_menu_btn")
                    .clickable { onToggleCpuMenu(true) }
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = "Toggle Active HUD",
                    tint = if (settings.activeInfoHud) XModeCrimson else Color(0xFF9BA5BC),
                    modifier = Modifier
                        .testTag("overlay_center_hud_toggle")
                        .size(14.dp)
                        .clickable { callbacks.onToggleActiveInfo() }
                )
                Icon(
                    imageVector = Icons.Rounded.CloseFullscreen,
                    contentDescription = "Minimize overlay",
                    tint = Color(0xFFCBD2E1),
                    modifier = Modifier
                        .testTag("overlay_minimize_btn")
                        .size(13.dp)
                        .clickable { callbacks.onMinimizeClick() }
                )
            }
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Overlay Settings",
                tint = Color(0xFFE0E5F0),
                modifier = Modifier
                    .testTag("overlay_settings")
                    .size(15.dp)
                    .clickable { callbacks.onSettingsClick() }
            )
        }
    }
}

@Composable
private fun DiagonalBatteryBars(percent: Int) {
    val activeBars = when {
        percent >= 75 -> 4
        percent >= 50 -> 3
        percent >= 25 -> 2
        else -> 1
    }
    Canvas(modifier = Modifier.size(width = 24.dp, height = 9.dp)) {
        val barW = 3.5.dp.toPx()
        val gap = 2.dp.toPx()
        val slant = 2.5.dp.toPx()
        for (i in 0 until 4) {
            val x = i * (barW + gap)
            val p = Path().apply {
                moveTo(x + slant, 0f)
                lineTo(x + slant + barW, 0f)
                lineTo(x + barW, size.height)
                lineTo(x, size.height)
                close()
            }
            drawPath(
                path = p,
                color = if (i < activeBars) EmeraldBright else Color(0xFF283044)
            )
        }
    }
}

@Composable
private fun XModeCircularWingGrid(
    actions: List<XModeCircleAction>,
    columns: Int,
    circleSize: Dp,
    modifier: Modifier = Modifier
) {
    val rows = actions.chunked(columns)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                rowItems.forEach { item ->
                    XModeCircularButton(
                        action = item,
                        circleSize = circleSize,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun XModeCircularButton(
    action: XModeCircleAction,
    circleSize: Dp,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "xmode_circle_scale"
    )
    val ringColor by animateColorAsState(
        targetValue = if (action.isActive) XModeCrimson else Color(0xFF343C54),
        animationSpec = tween(180),
        label = "xmode_circle_ring"
    )
    val bgColor by animateColorAsState(
        targetValue = if (action.isActive) XModeRose.copy(alpha = 0.25f) else Color(0xCC161922),
        animationSpec = tween(180),
        label = "xmode_circle_bg"
    )

    Column(
        modifier = modifier
            .testTag(action.testTag)
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) { action.onClick() }
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(bgColor)
                .border(if (action.isActive) 1.3.dp else 0.9.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (action.badgeText != null) {
                @Suppress("DEPRECATION")
                Text(
                    text = action.badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = if (action.isActive) Color(0xFFFF7A90) else XModeCrimson,
                    maxLines = 1
                )
            } else if (action.customGlyph != null) {
                XModeCustomVectorGlyph(
                    glyph = action.customGlyph,
                    isActive = action.isActive,
                    size = (circleSize * 0.58f)
                )
            } else if (action.icon != null) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = action.label,
                    tint = if (action.isActive) Color.White else Color(0xFFD5DCEB),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        @Suppress("DEPRECATION")
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 7.8.sp,
                lineHeight = 8.8.sp,
                fontWeight = if (action.isActive) FontWeight.SemiBold else FontWeight.Normal,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = if (action.isActive) TextPrimary else TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

internal fun xModeTrapezoidChassisPath(width: Float, height: Float, isLandscape: Boolean): Path {
    val topWingInset = if (isLandscape) width * 0.045f else width * 0.03f
    val bottomInset = if (isLandscape) width * 0.008f else width * 0.01f
    val topShoulder = if (isLandscape) 8f else 6f
    return Path().apply {
        moveTo(topWingInset, topShoulder)
        lineTo(width - topWingInset, topShoulder)
        lineTo(width - bottomInset, height - 6f)
        lineTo(width - bottomInset - 8f, height)
        lineTo(bottomInset + 8f, height)
        lineTo(bottomInset, height - 6f)
        close()
    }
}
