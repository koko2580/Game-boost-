package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.ScreenColorMode
import com.example.data.TurboPluginId
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
// DESIGN 2: GAMESPACE DUAL-WING COCKPIT OVERLAY
// Reference-matched split left/right trapezoid wings with glowing red
// inner diagonal neon spine rails, equalizer ticks, unobstructed open
// center game viewport, CPU/GPU reactors, vertical sliders & 2x5 tiles
// =====================================================================

private val GsNeonRed = Color(0xFFFF1A3D)
private val GsCrimsonMid = Color(0xFFC50D2C)
private val GsWingGlassTop = Color(0xEE080B12)
private val GsWingGlassBot = Color(0xF504060B)

private data class GsTileAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
internal fun GameSpaceCockpitOverlayContent(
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
    onOpen120HzAssistant: () -> Unit
) {
    val entrance = remember(settings.lowRamOverlayMode) {
        Animatable(if (settings.lowRamOverlayMode) 1f else 0f)
    }
    LaunchedEffect(settings.lowRamOverlayMode) {
        if (settings.lowRamOverlayMode) {
            entrance.snapTo(1f)
        } else {
            entrance.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    val reactorPulse = if (!settings.lowRamOverlayMode) {
        val inf = rememberInfiniteTransition(label = "gs_reactor_pulse")
        val p by inf.animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "gs_pulse_alpha"
        )
        p
    } else {
        0.86f
    }

    var leftTab by remember { mutableIntStateOf(0) }
    val clockLabel = remember(telemetry.batteryPercent) {
        SimpleDateFormat("H:mm", Locale.US).format(Date())
    }
    val hasMobaTimers = TurboPluginId.MOBA_TIMERS.id in settings.enabledPluginIds

    // 2x5 Right Wing Grid matching Reference Photo 2
    val rightGridActions = remember(
        settings.edgeMistouchGuard,
        settings.notificationMuteMode,
        overlayPerfState.xCoolingEngineActive,
        isStopwatchRunning,
        stopwatchSeconds,
        settings.effectSoundEnabled,
        settings.afkDimmerActive,
        settings.screenColorMode,
        settings.dndMode,
        settings.systemRefreshLockEnabled,
        settings.overlaySurfaceVoteEnabled,
        callbacks
    ) {
        listOf(
            GsTileAction(
                id = "touch_lock",
                label = "Touch Lock",
                icon = Icons.Rounded.TouchApp,
                active = settings.edgeMistouchGuard,
                testTag = "overlay_tool_edge_guard",
                onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }
            ),
            GsTileAction(
                id = "mute_notif",
                label = "Mute Notif",
                icon = Icons.Rounded.NotificationsOff,
                active = settings.notificationMuteMode,
                testTag = "overlay_tile_no_notif",
                onClick = callbacks.onToggleNoNotifications
            ),
            GsTileAction(
                id = "cool_boost",
                label = "Cool Boost",
                icon = Icons.Rounded.AcUnit,
                active = overlayPerfState.xCoolingEngineActive,
                testTag = "overlay_tool_cooling",
                onClick = {
                    (callbacks.onOneTapCooling ?: {
                        callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive)
                    })()
                }
            ),
            GsTileAction(
                id = "stopwatch",
                label = "Stopwatch",
                icon = Icons.Rounded.Timer,
                active = isStopwatchRunning || stopwatchSeconds > 0L,
                testTag = "overlay_tool_stopwatch",
                onClick = callbacks.onToggleStopwatch
            ),
            GsTileAction(
                id = "audio_pro",
                label = "Audio Pro",
                icon = Icons.Rounded.GraphicEq,
                active = settings.effectSoundEnabled,
                testTag = "overlay_tool_audio_pro",
                onClick = callbacks.onToggleEffectSound
            ),
            GsTileAction(
                id = "afk_dim",
                label = "AFK Dim",
                icon = Icons.Rounded.Brightness2,
                active = settings.afkDimmerActive,
                testTag = "overlay_tile_afk_dimmer",
                onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }
            ),
            GsTileAction(
                id = "color_fx",
                label = "Color FX",
                icon = Icons.Rounded.ColorLens,
                active = settings.screenColorMode != ScreenColorMode.DEFAULT,
                testTag = "overlay_tool_screen_color",
                onClick = callbacks.onCycleScreenColor
            ),
            GsTileAction(
                id = "capture",
                label = "Capture",
                icon = Icons.Rounded.Crop,
                active = false,
                testTag = "overlay_tile_screenshot",
                onClick = callbacks.onScreenshotInfo
            ),
            GsTileAction(
                id = "no_calls",
                label = "No Calls",
                icon = Icons.Rounded.PhoneDisabled,
                active = settings.dndMode,
                testTag = "overlay_tile_dnd",
                onClick = callbacks.onToggleDnd
            ),
            GsTileAction(
                id = "fix_120hz",
                label = "120Hz Fix",
                icon = Icons.Rounded.Tune,
                active = settings.systemRefreshLockEnabled || settings.overlaySurfaceVoteEnabled,
                testTag = "overlay_tool_120hz_fix",
                onClick = onOpen120HzAssistant
            )
        )
    }

    val scrimInteraction = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = Modifier
            .testTag("overlay_gamespace_cockpit_root")
            .fillMaxSize()
    ) {
        // Open center game viewport scrim — tap open center to collapse overlay
        Box(
            modifier = Modifier
                .testTag("overlay_backdrop_scrim")
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isWideLandscape) 0.16f else 0.34f))
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null,
                    onClick = callbacks.onMinimizeClick
                )
        )

        if (isWideLandscape) {
            GameSpaceLandscapeSplitCockpit(
                entranceProgress = entrance.value,
                reactorPulse = reactorPulse,
                settings = settings,
                telemetry = telemetry,
                overlayPerfState = overlayPerfState,
                cpuDisplayValue = cpuDisplayValue,
                cpuDisplayUnit = cpuDisplayUnit,
                brightnessFraction = brightnessFraction,
                volumeFraction = volumeFraction,
                stopwatchSeconds = stopwatchSeconds,
                isStopwatchRunning = isStopwatchRunning,
                statusMessage = statusMessage,
                clockLabel = clockLabel,
                hasMobaTimers = hasMobaTimers,
                leftTab = leftTab,
                onSelectLeftTab = { leftTab = it },
                rightGridActions = rightGridActions,
                callbacks = callbacks
            )
        } else {
            GameSpacePortraitCockpit(
                entranceProgress = entrance.value,
                reactorPulse = reactorPulse,
                settings = settings,
                telemetry = telemetry,
                cpuDisplayValue = cpuDisplayValue,
                cpuDisplayUnit = cpuDisplayUnit,
                brightnessFraction = brightnessFraction,
                volumeFraction = volumeFraction,
                stopwatchSeconds = stopwatchSeconds,
                isStopwatchRunning = isStopwatchRunning,
                statusMessage = statusMessage,
                hasMobaTimers = hasMobaTimers,
                leftTab = leftTab,
                onSelectLeftTab = { leftTab = it },
                rightGridActions = rightGridActions,
                callbacks = callbacks
            )
        }
    }
}

@Composable
private fun GameSpaceLandscapeSplitCockpit(
    entranceProgress: Float,
    reactorPulse: Float,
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
    clockLabel: String,
    hasMobaTimers: Boolean,
    leftTab: Int,
    onSelectLeftTab: (Int) -> Unit,
    rightGridActions: List<GsTileAction>,
    callbacks: OverlayCallbacks
) {
    val leftWingShape = remember {
        GenericShape { size, _ ->
            addPath(gsLeftWingPath(size.width, size.height))
        }
    }
    val rightWingShape = remember {
        GenericShape { size, _ ->
            addPath(gsRightWingPath(size.width, size.height))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        // LEFT TRAPEZOID WING (pinned to Start edge, angling inward at top for inverted-V center)
        Box(
            modifier = Modifier
                .testTag("gamespace_left_wing")
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.37f)
                .fillMaxHeight()
                .graphicsLayer {
                    val t = entranceProgress.coerceIn(0f, 1f)
                    alpha = 0.25f + 0.75f * t
                    translationX = -150f * (1f - t)
                }
                .clip(leftWingShape)
                .drawWithCache {
                    val wingPath = gsLeftWingPath(size.width, size.height)
                    val topInnerX = size.width * 0.99f
                    val botInnerX = size.width * 0.78f
                    val glowStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    val coreStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    val fillBrush = Brush.horizontalGradient(listOf(GsWingGlassBot, GsWingGlassTop))
                    onDrawBehind {
                        drawPath(wingPath, brush = fillBrush)
                        // Neon crimson outer glow + bright inner spine rail along the diagonal cut
                        drawLine(
                            color = GsNeonRed.copy(alpha = 0.35f),
                            start = Offset(topInnerX, 0f),
                            end = Offset(botInnerX, size.height),
                            strokeWidth = glowStroke.width
                        )
                        drawLine(
                            color = GsNeonRed,
                            start = Offset(topInnerX, 0f),
                            end = Offset(botInnerX, size.height),
                            strokeWidth = coreStroke.width
                        )
                        // Vertical crimson equalizer / telemetry tick bars flanking bottom-inner rail (Photo 2)
                        val tickBaseY = size.height * 0.62f
                        val tickEndY = size.height * 0.93f
                        val tickCount = 11
                        val dy = (tickEndY - tickBaseY) / tickCount
                        for (i in 0 until tickCount) {
                            val y = tickBaseY + i * dy
                            val frac = y / size.height
                            val railX = topInnerX + (botInnerX - topInnerX) * frac
                            val barLen = (14.dp.toPx() + (i % 4) * 5.dp.toPx()).coerceAtMost(32.dp.toPx())
                            drawLine(
                                color = if (i % 3 == 0) Color(0xFFFF6D84) else GsNeonRed.copy(alpha = 0.85f),
                                start = Offset(railX - barLen - 5.dp.toPx(), y),
                                end = Offset(railX - 5.dp.toPx(), y),
                                strokeWidth = 2.1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { /* shield wing surface from scrim click */ }
                }
                .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Top-Left 4 circular glass buttons matching Reference Photo 2
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GsCircleNavBtn(Icons.Rounded.Home, "Home", "overlay_home", callbacks.onHomeClick)
                    GsCircleNavBtn(Icons.Rounded.Edit, "Crosshair", "overlay_tool_edit", callbacks.onCycleCrosshair)
                    GsCircleNavBtn(Icons.Rounded.SportsEsports, "Games", "overlay_games", callbacks.onGamesClick)
                    GsCircleNavBtn(Icons.Rounded.Settings, "Settings", "overlay_settings", callbacks.onSettingsClick)
                }

                // Body Row: Left Tuning Stack | Brightness Vertical Rail | CPU Reactor + Boost
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left column: segmented mode switcher + tuning cards
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        GsSegmentedSwitch(
                            selectedIndex = leftTab,
                            onSelect = onSelectLeftTab
                        )
                        if (leftTab == 0) {
                            GsTuningBarCard(
                                title = "Esports Touch",
                                active = settings.esportsModeEnabled,
                                level = if (settings.esportsModeEnabled) 5 else 2,
                                testTag = "overlay_tool_esports",
                                onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }
                            )
                            GsTuningBarCard(
                                title = "FPS ${settings.frameRateTarget}Hz",
                                active = settings.frameRateTarget > 60 || settings.highFpsModeEnabled,
                                level = when {
                                    settings.frameRateTarget >= 120 -> 5
                                    settings.frameRateTarget >= 90 -> 4
                                    else -> 2
                                },
                                testTag = "overlay_tile_frame_rate",
                                onClick = callbacks.onCycleFrameRate
                            )
                            GsTuningBarCard(
                                title = "Drop Guard",
                                active = settings.frameDropProtectionEnabled,
                                level = if (settings.frameDropProtectionEnabled) 4 else 1,
                                testTag = "overlay_tool_drop_guard",
                                onClick = {
                                    (callbacks.onOneTapDropGuard ?: {
                                        callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled)
                                    })()
                                }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                GsMiniChip(
                                    label = "60 FPS",
                                    active = settings.fps60StableEnabled,
                                    testTag = "overlay_tool_fps60",
                                    modifier = Modifier.weight(1f),
                                    onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }
                                )
                                GsMiniChip(
                                    label = "Aim",
                                    active = settings.crosshairStyle.ordinal > 0,
                                    testTag = "overlay_tool_crosshair",
                                    modifier = Modifier.weight(1f),
                                    onClick = callbacks.onCycleCrosshair
                                )
                            }
                            if (hasMobaTimers) {
                                OverlayPluginTimersBar(accent = GsNeonRed, shape = RoundedCornerShape(7.dp))
                            }
                        } else {
                            CpuMode.entries.forEach { mode ->
                                val active = settings.cpuMode == mode
                                GsTuningBarCard(
                                    title = mode.shortLabel,
                                    active = active,
                                    level = mode.ordinal + 2,
                                    testTag = "gs_mode_${mode.name}",
                                    onClick = { callbacks.onSelectCpuMode(mode) }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                GsMiniChip(
                                    label = "Zoom",
                                    active = settings.screenZoomEnabled,
                                    testTag = "overlay_tool_zoom",
                                    modifier = Modifier.weight(1f),
                                    onClick = callbacks.onToggleScreenZoom
                                )
                                GsMiniChip(
                                    label = "L1/R1",
                                    active = settings.keyMapTriggerVisible,
                                    testTag = "overlay_tool_keymap",
                                    modifier = Modifier.weight(1f),
                                    onClick = callbacks.onToggleKeyMap
                                )
                            }
                        }
                    }

                    // Thin Vertical Brightness Bar
                    GsVerticalRedSlider(
                        icon = Icons.Rounded.WbSunny,
                        label = "Brightness",
                        value = brightnessFraction,
                        onValueChange = callbacks.onBrightnessChange,
                        modifier = Modifier
                            .fillMaxHeight(0.88f)
                            .width(20.dp)
                    )

                    // Inner CPU Reactor Dial + Boost Pill (tucked cleanly in wide top-inner pocket)
                    Column(
                        modifier = Modifier.width(68.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                        GsReactorDial(
                            value = cpuDisplayValue,
                            unit = cpuDisplayUnit,
                            label = "CPU",
                            pulseAlpha = reactorPulse,
                            size = 66.dp
                        )
                        GsReactorPillButton(
                            text = "Boost",
                            testTag = "overlay_ram_boost_pill",
                            onClick = callbacks.onBoostRam
                        )
                    }
                }
            }
        }

        // CENTER OPEN GAME VIEWPORT: Bottom subtle status strip + optional stopwatch/status toast
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.36f)
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, GsNeonRed, RoundedCornerShape(999.dp))
            }
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = GsNeonRed,
                    shape = RoundedCornerShape(8.dp),
                    onToggle = callbacks.onToggleStopwatch,
                    onReset = callbacks.onResetStopwatch
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xB8070910))
                    .border(0.8.dp, GsNeonRed.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = clockLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text("•", color = GsNeonRed, fontSize = 10.sp)
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = EmeraldBright
                )
                Text("•", color = GsNeonRed, fontSize = 10.sp)
                Text(
                    text = "${telemetry.batteryTempCelsius.toInt()}°C",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = TextSecondary
                )
            }
        }

        // RIGHT TRAPEZOID WING (pinned to End edge, mirroring the inverted-V center)
        Box(
            modifier = Modifier
                .testTag("gamespace_right_wing")
                .align(Alignment.CenterEnd)
                .fillMaxWidth(0.37f)
                .fillMaxHeight()
                .graphicsLayer {
                    val t = entranceProgress.coerceIn(0f, 1f)
                    alpha = 0.25f + 0.75f * t
                    translationX = 150f * (1f - t)
                }
                .clip(rightWingShape)
                .drawWithCache {
                    val wingPath = gsRightWingPath(size.width, size.height)
                    val topInnerX = size.width * 0.01f
                    val botInnerX = size.width * 0.22f
                    val fillBrush = Brush.horizontalGradient(listOf(GsWingGlassTop, GsWingGlassBot))
                    val glowWidth = 3.dp.toPx()
                    val coreWidth = 1.6.dp.toPx()
                    onDrawBehind {
                        drawPath(wingPath, brush = fillBrush)
                        drawLine(
                            color = GsNeonRed.copy(alpha = 0.35f),
                            start = Offset(topInnerX, 0f),
                            end = Offset(botInnerX, size.height),
                            strokeWidth = glowWidth
                        )
                        drawLine(
                            color = GsNeonRed,
                            start = Offset(topInnerX, 0f),
                            end = Offset(botInnerX, size.height),
                            strokeWidth = coreWidth
                        )
                        val tickBaseY = size.height * 0.62f
                        val tickEndY = size.height * 0.93f
                        val tickCount = 11
                        val dy = (tickEndY - tickBaseY) / tickCount
                        for (i in 0 until tickCount) {
                            val y = tickBaseY + i * dy
                            val frac = y / size.height
                            val railX = topInnerX + (botInnerX - topInnerX) * frac
                            val barLen = (14.dp.toPx() + (i % 4) * 5.dp.toPx()).coerceAtMost(32.dp.toPx())
                            drawLine(
                                color = if (i % 3 == 0) Color(0xFFFF6D84) else GsNeonRed.copy(alpha = 0.85f),
                                start = Offset(railX + 5.dp.toPx(), y),
                                end = Offset(railX + 5.dp.toPx() + barLen, y),
                                strokeWidth = 2.1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { /* shield wing surface from scrim click */ }
                }
                .padding(start = 28.dp, top = 8.dp, bottom = 8.dp, end = 10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Top-Right Header: GAMESPACE wordmark + Hide & Power controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .testTag("overlay_g_handle")
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF171B28))
                                .border(0.9.dp, GsNeonRed.copy(alpha = 0.7f), CircleShape)
                                .clickable { callbacks.onMinimizeClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse overlay", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Box(
                            modifier = Modifier
                                .testTag("overlay_power")
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF171B28))
                                .border(0.9.dp, GsNeonRed.copy(alpha = 0.7f), CircleShape)
                                .clickable { callbacks.onPowerExitClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Stop overlay service", tint = GsNeonRed, modifier = Modifier.size(13.dp))
                        }
                    }
                    Text(
                        text = "GAMESPACE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 16.sp,
                            letterSpacing = 1.6.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                // Body Row: GPU Reactor + Mode Pill | Volume Vertical Rail | 2x5 Square Tile Grid
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Inner GPU Reactor + Mode Pill
                    Column(
                        modifier = Modifier.width(68.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                        GsReactorDial(
                            value = "${telemetry.actualFps}",
                            unit = "FPS",
                            label = "GPU",
                            pulseAlpha = reactorPulse,
                            size = 66.dp
                        )
                        GsReactorPillButton(
                            text = settings.cpuMode.compactChipLabel,
                            testTag = "overlay_cpu_mode_pill",
                            onClick = {
                                val entries = CpuMode.entries
                                val next = entries[(entries.indexOf(settings.cpuMode) + 1) % entries.size]
                                callbacks.onSelectCpuMode(next)
                            }
                        )
                    }

                    // Thin Vertical Volume Rail
                    GsVerticalRedSlider(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = "Volume",
                        value = volumeFraction,
                        onValueChange = callbacks.onVolumeChange,
                        modifier = Modifier
                            .fillMaxHeight(0.88f)
                            .width(20.dp)
                    )

                    // Outer 2x5 Grid of Rounded-Square Dark-Glass Action Tiles
                    GsSquareTileGrid(
                        tiles = rightGridActions,
                        columns = 2,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

@Composable
private fun GameSpacePortraitCockpit(
    entranceProgress: Float,
    reactorPulse: Float,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    brightnessFraction: Float,
    volumeFraction: Float,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    hasMobaTimers: Boolean,
    leftTab: Int,
    onSelectLeftTab: (Int) -> Unit,
    rightGridActions: List<GsTileAction>,
    callbacks: OverlayCallbacks
) {
    val shellShape = CutCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .testTag("overlay_dock_panel")
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .graphicsLayer {
                    val t = entranceProgress.coerceIn(0f, 1f)
                    alpha = 0.25f + 0.75f * t
                    translationY = 120f * (1f - t)
                }
                .clip(shellShape)
                .background(Brush.verticalGradient(listOf(GsWingGlassTop, GsWingGlassBot)))
                .border(1.5.dp, GsNeonRed.copy(alpha = 0.85f), shellShape)
                .pointerInput(Unit) {
                    detectTapGestures { /* shield surface */ }
                }
                .padding(horizontal = 10.dp, vertical = 9.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: 4 circular nav icons + GAMESPACE + Hide/Power
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    GsCircleNavBtn(Icons.Rounded.Home, "Home", "overlay_home", callbacks.onHomeClick)
                    GsCircleNavBtn(Icons.Rounded.Edit, "Crosshair", "overlay_tool_crosshair", callbacks.onCycleCrosshair)
                    GsCircleNavBtn(Icons.Rounded.SportsEsports, "Games", "overlay_games", callbacks.onGamesClick)
                    GsCircleNavBtn(Icons.Rounded.Settings, "Settings", "overlay_settings", callbacks.onSettingsClick)
                }
                Text(
                    text = "GAMESPACE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.4.sp
                    ),
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .testTag("overlay_g_handle")
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF171B28))
                            .border(0.9.dp, GsNeonRed.copy(alpha = 0.7f), CircleShape)
                            .clickable { callbacks.onMinimizeClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse overlay", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                    Box(
                        modifier = Modifier
                            .testTag("overlay_power")
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF171B28))
                            .border(0.9.dp, GsNeonRed.copy(alpha = 0.7f), CircleShape)
                            .clickable { callbacks.onPowerExitClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Stop overlay service", tint = GsNeonRed, modifier = Modifier.size(14.dp))
                    }
                }
            }

            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, GsNeonRed, RoundedCornerShape(8.dp))
            }
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = GsNeonRed,
                    shape = RoundedCornerShape(8.dp),
                    onToggle = callbacks.onToggleStopwatch,
                    onReset = callbacks.onResetStopwatch
                )
            }

            // Dual Reactor Deck (CPU left | Neon Divider | GPU right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A0D16))
                    .border(1.dp, GsNeonRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    GsReactorDial(cpuDisplayValue, cpuDisplayUnit, "CPU", reactorPulse, size = 68.dp)
                    GsReactorPillButton("Boost", "overlay_ram_boost_pill", callbacks.onBoostRam)
                }
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(74.dp)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, GsNeonRed, Color.Transparent))
                        )
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    GsReactorDial("${telemetry.actualFps}", "FPS", "GPU", reactorPulse, size = 68.dp)
                    GsReactorPillButton(
                        text = settings.cpuMode.compactChipLabel,
                        testTag = "overlay_cpu_mode_pill",
                        onClick = {
                            val entries = CpuMode.entries
                            val next = entries[(entries.indexOf(settings.cpuMode) + 1) % entries.size]
                            callbacks.onSelectCpuMode(next)
                        }
                    )
                }
            }

            // Compact Brightness & Volume Sliders + Quick Tuning Switch
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0C101B))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, GsNeonRed, callbacks.onBrightnessChange)
                EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, EmeraldBright, callbacks.onVolumeChange)
            }

            GsSegmentedSwitch(selectedIndex = leftTab, onSelect = onSelectLeftTab)
            if (leftTab == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    GsMiniChip("Esports", settings.esportsModeEnabled, "overlay_tool_esports", Modifier.weight(1f)) {
                        callbacks.onToggleEsportsMode(!settings.esportsModeEnabled)
                    }
                    GsMiniChip("${settings.frameRateTarget}Hz", settings.frameRateTarget > 60, "overlay_tile_frame_rate", Modifier.weight(1f)) {
                        callbacks.onCycleFrameRate()
                    }
                    GsMiniChip("Drop Guard", settings.frameDropProtectionEnabled, "overlay_tool_drop_guard", Modifier.weight(1f)) {
                        (callbacks.onOneTapDropGuard ?: {
                            callbacks.onToggleFrameDropProtection(!settings.frameDropProtectionEnabled)
                        })()
                    }
                    GsMiniChip("60 FPS", settings.fps60StableEnabled, "overlay_tool_fps60", Modifier.weight(1f)) {
                        callbacks.onToggle60FpsStable(!settings.fps60StableEnabled)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CpuMode.entries.forEach { mode ->
                        GsMiniChip(
                            label = mode.compactChipLabel,
                            active = settings.cpuMode == mode,
                            testTag = "gs_mode_${mode.name}",
                            modifier = Modifier.weight(1f),
                            onClick = { callbacks.onSelectCpuMode(mode) }
                        )
                    }
                }
            }

            if (hasMobaTimers) {
                OverlayPluginTimersBar(accent = GsNeonRed, shape = RoundedCornerShape(8.dp))
            }

            // 5x2 Grid of Rounded-Square Dark-Glass Action Tiles
            GsSquareTileGrid(
                tiles = rightGridActions,
                columns = 5,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GsCircleNavBtn(
    icon: ImageVector,
    description: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(27.dp)
            .clip(CircleShape)
            .background(Color(0xCC171B26))
            .border(0.9.dp, Color(0x66FFFFFF), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun GsSegmentedSwitch(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF141824))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf(
            Icons.AutoMirrored.Rounded.FormatListBulleted to "Tuning",
            Icons.Rounded.GridView to "Modes"
        ).forEachIndexed { idx, (icon, label) ->
            val selected = selectedIndex == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) GsNeonRed else Color.Transparent)
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(12.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = if (selected) Color.White else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun GsTuningBarCard(
    title: String,
    active: Boolean,
    level: Int,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) Color(0xFF19111B) else Color(0xFF111622))
            .border(1.dp, if (active) GsNeonRed.copy(alpha = 0.78f) else Color(0xFF252D42), RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                    fontSize = 10.sp
                ),
                color = if (active) Color.White else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (active) GsNeonRed else Color(0xFF2D354A))
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (i in 1..5) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(if (i <= level && active) GsNeonRed else if (i <= level) Color(0xFF47212B) else Color(0xFF1F2536))
                )
            }
        }
    }
}

@Composable
private fun GsMiniChip(
    label: String,
    active: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .height(24.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) GsNeonRed.copy(alpha = 0.25f) else Color(0xFF131826))
            .border(1.dp, if (active) GsNeonRed else Color(0xFF2B3349), RoundedCornerShape(6.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            color = if (active) Color.White else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GsReactorDial(
    value: String,
    unit: String,
    label: String,
    pulseAlpha: Float,
    size: Dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = (minOf(this.size.width, this.size.height) * 0.46f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GsNeonRed.copy(alpha = 0.24f * pulseAlpha), Color(0xFF0A0D16)),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
            drawCircle(
                color = GsNeonRed.copy(alpha = 0.88f * pulseAlpha),
                radius = r,
                center = c,
                style = Stroke(width = 2.2.dp.toPx())
            )
            drawCircle(
                color = Color(0xFFFF7A90).copy(alpha = 0.45f),
                radius = r * 0.80f,
                center = c,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Column(
            modifier = Modifier.wrapContentHeight(unbounded = true),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            @Suppress("DEPRECATION")
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    lineHeight = 15.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = Color.White,
                maxLines = 1
            )
            @Suppress("DEPRECATION")
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = TextSecondary,
                maxLines = 1
            )
            @Suppress("DEPRECATION")
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = GsNeonRed,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GsReactorPillButton(
    text: String,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .height(24.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(GsCrimsonMid, GsNeonRed, GsCrimsonMid)))
            .border(0.8.dp, Color(0xFFFF8AA0), shape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp
            ),
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun GsVerticalRedSlider(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0.05f, 1f)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .width(12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF141825))
                .border(0.8.dp, Color(0xFF2B3246), RoundedCornerShape(999.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (1f - (offset.y / size.height.toFloat())).coerceIn(0.05f, 1f)
                        onValueChange(frac)
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val frac = (1f - (change.position.y / size.height.toFloat())).coerceIn(0.05f, 1f)
                        onValueChange(frac)
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                val fillH = (size.height * clamped).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFF6D84), GsNeonRed)),
                    topLeft = Offset(0f, size.height - fillH),
                    size = Size(size.width, fillH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
        }
        Icon(icon, contentDescription = label, tint = Color(0xFFD5DCEB), modifier = Modifier.size(13.dp))
    }
}

@Composable
private fun GsSquareTileGrid(
    tiles: List<GsTileAction>,
    columns: Int,
    modifier: Modifier = Modifier
) {
    val rows = tiles.chunked(columns)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowItems.forEach { item ->
                    GsSquareTileButton(
                        tile = item,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GsSquareTileButton(
    tile: GsTileAction,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "gs_tile_scale"
    )
    val bg by animateColorAsState(
        targetValue = if (tile.active) GsNeonRed.copy(alpha = 0.24f) else Color(0xCC121623),
        animationSpec = tween(180),
        label = "gs_tile_bg"
    )
    val border by animateColorAsState(
        targetValue = if (tile.active) GsNeonRed else Color(0xFF283047),
        animationSpec = tween(180),
        label = "gs_tile_border"
    )

    Column(
        modifier = modifier
            .testTag(tile.testTag)
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null) { tile.onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(29.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(bg)
                .border(if (tile.active) 1.2.dp else 0.9.dp, border, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = tile.label,
                tint = if (tile.active) Color(0xFFFF7A90) else Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = tile.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = if (tile.active) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (tile.active) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

private fun gsLeftWingPath(width: Float, height: Float): Path = Path().apply {
    moveTo(0f, 0f)
    lineTo(width, 0f)
    lineTo(width * 0.78f, height)
    lineTo(0f, height)
    close()
}

private fun gsRightWingPath(width: Float, height: Float): Path = Path().apply {
    moveTo(0f, 0f)
    lineTo(width, 0f)
    lineTo(width, height)
    lineTo(width * 0.22f, height)
    close()
}
