package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.ScreenColorMode
import com.example.ui.theme.RajdhaniFontFamily

@Composable
internal fun ModeBRightQuickPanel(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    volumeFraction: Float,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    reactorPulse: Float,
    callbacks: OverlayCallbacks,
    onOpenAudioProSheet: () -> Unit,
    onOpenColorFxSheet: () -> Unit,
    onOpenNoCallsNotice: () -> Unit,
    onOpen120HzAssistant: () -> Unit,
    modifier: Modifier = Modifier,
    useBevelShape: Boolean = true
) {
    val gridActions = remember(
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
            ModeBTileAction(
                id = "touch_lock",
                label = "Touch Lock",
                icon = Icons.Rounded.TouchApp,
                active = settings.edgeMistouchGuard,
                testTag = "overlay_tool_edge_guard",
                activeColor = ModeBColors.SecondaryBlue,
                onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) }
            ),
            ModeBTileAction(
                id = "mute_notif",
                label = "Mute Notif",
                icon = Icons.Rounded.NotificationsOff,
                active = settings.notificationMuteMode,
                testTag = "overlay_tile_no_notif",
                onClick = callbacks.onToggleNoNotifications
            ),
            ModeBTileAction(
                id = "cool_boost",
                label = "Cool Boost",
                icon = Icons.Rounded.AcUnit,
                active = overlayPerfState.xCoolingEngineActive,
                testTag = "overlay_tool_cooling",
                activeColor = ModeBColors.SecondaryBlue,
                onClick = {
                    (callbacks.onOneTapCooling ?: {
                        callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive)
                    })()
                }
            ),
            ModeBTileAction(
                id = "stopwatch",
                label = "Stopwatch",
                icon = Icons.Rounded.Timer,
                active = isStopwatchRunning || stopwatchSeconds > 0L,
                testTag = "overlay_tool_stopwatch",
                onClick = callbacks.onToggleStopwatch
            ),
            ModeBTileAction(
                id = "audio_pro",
                label = "Audio Pro",
                icon = Icons.Rounded.GraphicEq,
                active = settings.effectSoundEnabled,
                testTag = "overlay_tool_audio_pro",
                onClick = onOpenAudioProSheet
            ),
            ModeBTileAction(
                id = "afk_dim",
                label = "AFK Dim",
                icon = Icons.Rounded.Brightness2,
                active = settings.afkDimmerActive,
                testTag = "overlay_tile_afk_dimmer",
                activeColor = ModeBColors.SecondaryBlue,
                onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }
            ),
            ModeBTileAction(
                id = "color_fx",
                label = "Color FX",
                icon = Icons.Rounded.ColorLens,
                active = settings.screenColorMode != ScreenColorMode.DEFAULT,
                testTag = "overlay_tool_screen_color",
                onClick = onOpenColorFxSheet
            ),
            ModeBTileAction(
                id = "capture",
                label = "Capture",
                icon = Icons.Rounded.Crop,
                active = false,
                testTag = "overlay_tile_screenshot",
                onClick = callbacks.onScreenshotInfo
            ),
            ModeBTileAction(
                id = "no_calls",
                label = "No Calls",
                icon = Icons.Rounded.PhoneDisabled,
                active = settings.dndMode,
                testTag = "overlay_tile_dnd",
                onClick = onOpenNoCallsNotice
            ),
            ModeBTileAction(
                id = "fix_120hz",
                label = "120Hz Fix",
                icon = Icons.Rounded.Tune,
                active = settings.systemRefreshLockEnabled || settings.overlaySurfaceVoteEnabled,
                testTag = "overlay_tool_120hz_fix",
                activeColor = ModeBColors.SecondaryBlue,
                onClick = onOpen120HzAssistant
            )
        )
    }

    val panelModifier = modifier
        .testTag("gamespace_right_wing")
        .fillMaxHeight()
        .drawWithCache {
            val wingPath = if (useBevelShape) {
                modeBRightWingPath(size.width, size.height)
            } else {
                null
            }
            val topInnerX = size.width * 0.01f
            val botInnerX = size.width * 0.14f
            val fillBrush = Brush.verticalGradient(
                listOf(ModeBColors.PanelBackground.copy(alpha = 0.95f), ModeBColors.Background.copy(alpha = 0.96f))
            )
            val glowStroke = 2.5.dp.toPx()
            val coreStroke = 1.2.dp.toPx()
            onDrawBehind {
                if (wingPath != null) {
                    drawPath(wingPath, brush = fillBrush)
                    drawLine(
                        color = ModeBColors.PrimaryRed.copy(alpha = 0.16f),
                        start = Offset(topInnerX, 0f),
                        end = Offset(botInnerX, size.height),
                        strokeWidth = glowStroke
                    )
                    drawLine(
                        color = ModeBColors.PrimaryRed.copy(alpha = 0.68f),
                        start = Offset(topInnerX, 0f),
                        end = Offset(botInnerX, size.height),
                        strokeWidth = coreStroke
                    )
                    val tickBaseY = size.height * 0.64f
                    val tickEndY = size.height * 0.94f
                    val tickCount = 10
                    val dy = (tickEndY - tickBaseY) / tickCount
                    for (i in 0 until tickCount) {
                        val y = tickBaseY + i * dy
                        val frac = y / size.height
                        val railX = topInnerX + (botInnerX - topInnerX) * frac
                        val barLen = (6.dp.toPx() + (i % 4) * 2.5.dp.toPx()).coerceAtMost(16.dp.toPx())
                        drawLine(
                            color = if (i % 3 == 0) Color(0xFFFF6D84).copy(alpha = 0.45f) else ModeBColors.PrimaryRed.copy(alpha = 0.32f),
                            start = Offset(railX + 4.dp.toPx(), y),
                            end = Offset(railX + 4.dp.toPx() + barLen, y),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    drawRect(brush = fillBrush)
                }
            }
        }
        .pointerInput(Unit) { detectTapGestures { /* shield wing surface */ } }
        .padding(start = if (useBevelShape) 18.dp else 8.dp, top = 7.dp, bottom = 7.dp, end = 8.dp)

    Column(
        modifier = panelModifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Top Header: Minimize + Close + TURBO X Branding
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
                        .size(25.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF171B28))
                        .border(0.9.dp, ModeBColors.PrimaryRed.copy(alpha = 0.75f), CircleShape)
                        .clickable { callbacks.onMinimizeClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize panels",
                        tint = ModeBColors.TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .testTag("overlay_power")
                        .size(25.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF171B28))
                        .border(0.9.dp, ModeBColors.PrimaryRed.copy(alpha = 0.75f), CircleShape)
                        .clickable { callbacks.onPowerExitClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Close overlay",
                        tint = ModeBColors.PrimaryRed,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TURBO X",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        letterSpacing = 1.4.sp
                    ),
                    color = ModeBColors.TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = "GAME SPACE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.5.sp,
                        letterSpacing = 1.1.sp
                    ),
                    color = ModeBColors.PrimaryRed,
                    maxLines = 1
                )
            }
        }

        // Reactor Summary Row: FPS/Refresh Dial + Profile Switch Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(ModeBColors.CardBackground)
                .border(0.8.dp, ModeBColors.SubtleBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ModeBReactorDial(
                value = if (telemetry.actualFps > 0) "${telemetry.actualFps}" else "N/A",
                unit = if (telemetry.actualFps > 0) "FPS" else "",
                label = if (telemetry.displayRefreshRateHz > 0) "${telemetry.displayRefreshRateHz}Hz" else "GPU",
                pulseAlpha = reactorPulse,
                accent = ModeBColors.PrimaryRed,
                size = 52.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (telemetry.batteryTempCelsius > 0f) {
                        "${telemetry.batteryTempCelsius.toInt()}°C • RAM ${telemetry.ramUsedPercent}%"
                    } else {
                        "RAM ${telemetry.ramUsedPercent}%"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = ModeBColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                ModeBActionPillButton(
                    text = settings.cpuMode.modeBLabel(),
                    testTag = "overlay_cpu_mode_pill",
                    onClick = {
                        val cycleModes = listOf(CpuMode.BALANCED, CpuMode.ACCELERATION, CpuMode.MAX_PERFORMANCE)
                        val idx = cycleModes.indexOf(settings.cpuMode)
                        val next = cycleModes[(idx + 1) % cycleModes.size]
                        callbacks.onSelectCpuMode(next)
                    }
                )
            }
        }

        // Body Row: 2-Column Scrollable Grid of 10 Quick Controls + Volume Vertical Rail
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                gridActions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        pair.forEach { item ->
                            ModeBSquareTileButton(
                                tile = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            ModeBVerticalSlider(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                label = "Volume",
                value = volumeFraction,
                accent = ModeBColors.SecondaryBlue,
                testTag = "overlay_volume_slider",
                onValueChange = callbacks.onVolumeChange,
                modifier = Modifier
                    .fillMaxHeight(0.92f)
                    .width(16.dp)
            )
        }
    }
}
