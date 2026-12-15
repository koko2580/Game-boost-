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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairStyle
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.ui.theme.RajdhaniFontFamily
import java.util.Locale

@Composable
internal fun ModeBLeftTuningPanel(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    brightnessFraction: Float,
    reactorPulse: Float,
    leftTab: Int,
    onSelectLeftTab: (Int) -> Unit,
    callbacks: OverlayCallbacks,
    modifier: Modifier = Modifier,
    useBevelShape: Boolean = true
) {
    var showAimSettingsInline by remember { mutableStateOf(false) }
    var showGameToolsInline by remember { mutableStateOf(false) }

    val cpuValueText = when {
        telemetry.cpuFreqMHz <= 0 -> "N/A"
        settings.cpuUnitFormat == CpuUnitFormat.GHZ -> String.format(Locale.US, "%.2f", telemetry.cpuFreqMHz / 1000f)
        else -> "${telemetry.cpuFreqMHz}"
    }
    val cpuUnitText = when {
        telemetry.cpuFreqMHz <= 0 -> "CPU"
        settings.cpuUnitFormat == CpuUnitFormat.GHZ -> "GHz"
        else -> "MHz"
    }

    val panelModifier = modifier
        .testTag("gamespace_left_wing")
        .fillMaxHeight()
        .drawWithCache {
            val wingPath = if (useBevelShape) {
                modeBLeftWingPath(size.width, size.height)
            } else {
                null
            }
            val topInnerX = size.width * 0.99f
            val botInnerX = size.width * 0.86f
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
                            start = Offset(railX - barLen - 4.dp.toPx(), y),
                            end = Offset(railX - 4.dp.toPx(), y),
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
        .padding(start = 8.dp, top = 7.dp, bottom = 7.dp, end = if (useBevelShape) 18.dp else 8.dp)

    Column(
        modifier = panelModifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Top Navigation: Home | Edit / Tuning | Game Tools | Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModeBCircleNavButton(
                icon = Icons.Rounded.Home,
                description = "Home",
                testTag = "overlay_home",
                onClick = callbacks.onHomeClick
            )
            ModeBCircleNavButton(
                icon = Icons.Rounded.Edit,
                description = "Edit / Tuning",
                active = leftTab == 0 && showAimSettingsInline,
                testTag = "overlay_tool_edit",
                onClick = {
                    onSelectLeftTab(0)
                    showAimSettingsInline = !showAimSettingsInline
                }
            )
            ModeBCircleNavButton(
                icon = Icons.Rounded.SportsEsports,
                description = "Game Tools",
                active = showGameToolsInline,
                testTag = "overlay_games",
                onClick = {
                    showGameToolsInline = !showGameToolsInline
                }
            )
            ModeBCircleNavButton(
                icon = Icons.Rounded.Settings,
                description = "Settings",
                testTag = "overlay_settings",
                onClick = callbacks.onSettingsClick
            )
        }

        // Segmented Tabs: Tuning | Modes
        ModeBLeftSegmentedTabs(selectedIndex = leftTab, onSelect = onSelectLeftTab)

        // Body Row: Vertical Brightness Rail + Scrollable Tuning / Modes Controls
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Vertical Brightness Slider
            ModeBVerticalSlider(
                icon = Icons.Rounded.WbSunny,
                label = "Brightness",
                value = brightnessFraction,
                accent = ModeBColors.PrimaryRed,
                testTag = "overlay_brightness_slider",
                onValueChange = callbacks.onBrightnessChange,
                modifier = Modifier
                    .fillMaxHeight(0.92f)
                    .width(16.dp)
            )

            // Main Scrollable Stack
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (leftTab == 0) {
                    // 1. Esports Touch
                    ModeBTuningBarCard(
                        title = "Esports Touch",
                        active = settings.esportsModeEnabled,
                        level = if (settings.esportsModeEnabled) 5 else 2,
                        testTag = "overlay_tool_esports",
                        onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }
                    )
                    // 2. FPS Stability (ADPF + Frame Pacing)
                    ModeBTuningBarCard(
                        title = "FPS Stability",
                        active = settings.adpfContinuousGuardEnabled || settings.optimizeFramePacing,
                        level = when {
                            settings.adpfContinuousGuardEnabled && settings.optimizeFramePacing -> 5
                            settings.optimizeFramePacing -> 4
                            else -> 2
                        },
                        testTag = "overlay_tool_fps_stability",
                        onClick = { callbacks.onToggleAdpfContinuousGuard(!settings.adpfContinuousGuardEnabled) }
                    )
                    // 3. Drop Guard
                    ModeBTuningBarCard(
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
                    // 4. 60 FPS Display Profile
                    ModeBTuningBarCard(
                        title = "60 FPS Display",
                        active = settings.fps60StableEnabled,
                        level = if (settings.fps60StableEnabled) 5 else 2,
                        testTag = "overlay_tool_fps60",
                        onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }
                    )
                    // 5. Aim Display Settings
                    ModeBTuningBarCard(
                        title = if (settings.crosshairStyle == CrosshairStyle.NONE) {
                            "Aim Display: OFF"
                        } else {
                            "Aim: ${settings.crosshairStyle.label}"
                        },
                        active = settings.crosshairStyle != CrosshairStyle.NONE,
                        level = if (settings.crosshairStyle != CrosshairStyle.NONE) 5 else 1,
                        testTag = "overlay_tool_crosshair",
                        accent = ModeBColors.SecondaryBlue,
                        onClick = callbacks.onCycleCrosshair
                    )
                    if (showAimSettingsInline || settings.crosshairStyle != CrosshairStyle.NONE) {
                        ModeBAimInlinePalette(settings = settings, callbacks = callbacks)
                    }
                    // 6. Plugin Timers (Manual Start / Pause / Reset)
                    OverlayPluginTimersBar(
                        accent = ModeBColors.PrimaryRed,
                        shape = RoundedCornerShape(7.dp)
                    )
                    if (showGameToolsInline) {
                        ModeBQuickGameToolsCard(settings = settings, callbacks = callbacks)
                    }
                } else {
                    // Performance Profiles: BALANCED / PERFORMANCE / EXTREME
                    listOf(
                        CpuMode.BALANCED,
                        CpuMode.ACCELERATION,
                        CpuMode.MAX_PERFORMANCE
                    ).forEach { mode ->
                        val active = settings.cpuMode == mode
                        ModeBTuningBarCard(
                            title = mode.modeBLabel(),
                            active = active,
                            level = when (mode) {
                                CpuMode.BALANCED -> 3
                                CpuMode.ACCELERATION -> 4
                                CpuMode.MAX_PERFORMANCE -> 5
                                else -> 2
                            },
                            testTag = "gs_mode_${mode.name}",
                            onClick = { callbacks.onSelectCpuMode(mode) }
                        )
                    }

                    // Reactor Telemetry Dial + Boost Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ModeBColors.CardBackground)
                            .border(0.8.dp, ModeBColors.SubtleBorder, RoundedCornerShape(8.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ModeBReactorDial(
                            value = cpuValueText,
                            unit = cpuUnitText,
                            label = if (telemetry.cpuFreqMHz > 0) "CPU" else "CLOCK",
                            pulseAlpha = reactorPulse,
                            size = 54.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = settings.cpuMode.modeBLabel(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = ModeBColors.SecondaryBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ModeBActionPillButton(
                                text = "RAM Boost",
                                testTag = "overlay_ram_boost_pill",
                                onClick = callbacks.onBoostRam
                            )
                        }
                    }

                    ModeBQuickGameToolsCard(settings = settings, callbacks = callbacks)
                }
            }
        }
    }
}

@Composable
private fun ModeBLeftSegmentedTabs(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(25.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF141824))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf(
            Triple(Icons.AutoMirrored.Rounded.FormatListBulleted, "Tuning", "overlay_tab_tuning"),
            Triple(Icons.Rounded.GridView, "Modes", "overlay_tab_modes")
        ).forEachIndexed { idx, (icon, label, tag) ->
            val selected = selectedIndex == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .testTag(tag)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) ModeBColors.PrimaryRed else Color.Transparent)
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = ModeBColors.TextPrimary, modifier = Modifier.size(11.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = if (selected) ModeBColors.TextPrimary else ModeBColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeBTuningBarCard(
    title: String,
    active: Boolean,
    level: Int,
    testTag: String,
    accent: Color = ModeBColors.PrimaryRed,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) accent.copy(alpha = 0.14f) else ModeBColors.CardBackground)
            .border(1.dp, if (active) accent.copy(alpha = 0.85f) else ModeBColors.SubtleBorder, RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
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
                color = if (active) ModeBColors.TextPrimary else ModeBColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (active) accent else Color(0xFF2D354A))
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
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(
                            when {
                                i <= level && active -> accent
                                i <= level -> Color(0xFF3E202B)
                                else -> Color(0xFF1F2536)
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun ModeBAimInlinePalette(
    settings: GameTurboSettings,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(ModeBColors.CardBackground)
            .border(0.8.dp, ModeBColors.SecondaryBlue.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CrosshairColorOption.entries.forEachIndexed { idx, opt ->
            val selected = settings.crosshairColorIndex == idx
            Box(
                modifier = Modifier
                    .size(if (selected) 14.dp else 11.dp)
                    .clip(CircleShape)
                    .background(Color(opt.hexArgb))
                    .border(
                        width = if (selected) 1.5.dp else 0.7.dp,
                        color = if (selected) Color.White else Color(0x66FFFFFF),
                        shape = CircleShape
                    )
                    .clickable { callbacks.onUpdateCrosshairConfig(idx, null, null, null, null) }
            )
        }
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Reset crosshair",
            tint = ModeBColors.TextSecondary,
            modifier = Modifier
                .size(14.dp)
                .clickable { callbacks.onResetCrosshair() }
        )
    }
}

@Composable
private fun ModeBQuickGameToolsCard(
    settings: GameTurboSettings,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ModeBMiniToggleChip(
            label = if (settings.screenZoomEnabled) "${settings.zoomScale}x" else "Zoom",
            active = settings.screenZoomEnabled,
            testTag = "overlay_tool_zoom",
            modifier = Modifier.weight(1f),
            onClick = callbacks.onToggleScreenZoom
        )
        ModeBMiniToggleChip(
            label = "L1/R1",
            active = settings.keyMapTriggerVisible,
            testTag = "overlay_tool_keymap",
            modifier = Modifier.weight(1f),
            onClick = callbacks.onToggleKeyMap
        )
        ModeBMiniToggleChip(
            label = "Library",
            active = false,
            testTag = "overlay_tool_library_jump",
            modifier = Modifier.weight(1f),
            onClick = callbacks.onGamesClick
        )
    }
}

@Composable
private fun ModeBMiniToggleChip(
    label: String,
    active: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .height(23.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) ModeBColors.SecondaryBlue.copy(alpha = 0.22f) else ModeBColors.CardBackground)
            .border(1.dp, if (active) ModeBColors.SecondaryBlue else ModeBColors.SubtleBorder, RoundedCornerShape(6.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            ),
            color = if (active) ModeBColors.TextPrimary else ModeBColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
