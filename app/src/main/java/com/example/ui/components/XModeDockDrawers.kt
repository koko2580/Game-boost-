package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.ScreenColorMode
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

internal enum class XModeDrawer {
    NONE, QUICK_CONTROL, EDGE_TOOL
}

internal enum class XModeCustomGlyph {
    BYPASS_CHARGING,
    NAV_BLOCKING,
    AIR_TRIGGERS,
    MACRO_BOLT
}

internal val XModeCrimson = Color(0xFFFF2A4B)
internal val XModeRose = Color(0xFFE11D48)
internal val XModeCrimsonDeep = Color(0xFF7F091F)
internal val XModeObsidianTop = Color(0xED161922)
internal val XModeObsidianBot = Color(0xF60A0C10)

@Composable
internal fun XModeToolDrawerCard(
    drawer: XModeDrawer,
    settings: GameTurboSettings,
    overlayPerfState: GamingOverlayPerfUiState,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    hasMobaTimers: Boolean,
    callbacks: OverlayCallbacks,
    onOpen120HzAssistant: () -> Unit,
    onClose: () -> Unit
) {
    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Column(
        modifier = Modifier
            .testTag(if (drawer == XModeDrawer.QUICK_CONTROL) "xmode_quick_control_drawer" else "xmode_edge_tool_drawer")
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xF40A0C10))
            .border(1.2.dp, XModeCrimson.copy(alpha = 0.88f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (drawer == XModeDrawer.QUICK_CONTROL) {
                    "QUICK CONTROL • DISPLAY, AUDIO & SYSTEM"
                } else {
                    "EDGE TOOL • TURBO SUITE & CROSSHAIR"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp
                ),
                color = XModeCrimson,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "CLOSE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { onClose() }
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }

        if (drawer == XModeDrawer.QUICK_CONTROL) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    EsportsHorizontalSliderRow(Icons.Rounded.WbSunny, "Brightness", brightnessFraction, XModeCrimson, callbacks.onBrightnessChange)
                }
                DrawerPillButton(
                    label = "Auto",
                    icon = Icons.Rounded.BrightnessAuto,
                    active = autoBrightness,
                    testTag = "overlay_tool_auto_bright",
                    modifier = Modifier.width(62.dp),
                    onClick = callbacks.onToggleAutoBrightness
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    EsportsHorizontalSliderRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume", volumeFraction, EmeraldBright, callbacks.onVolumeChange)
                }
                DrawerPillButton(
                    label = "Rotate",
                    icon = Icons.Rounded.ScreenRotation,
                    active = autoRotate,
                    testTag = "overlay_tool_auto_rotate",
                    modifier = Modifier.width(62.dp),
                    onClick = callbacks.onToggleAutoRotate
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DrawerPillButton(
                    label = if (settings.eqPreset == EqPreset.OFF) "Audio Pro" else settings.eqPreset.label,
                    icon = Icons.Rounded.GraphicEq,
                    active = settings.effectSoundEnabled && settings.eqPreset != EqPreset.OFF,
                    testTag = "overlay_tool_audio_pro",
                    modifier = Modifier.weight(1.1f),
                    onClick = callbacks.onToggleEffectSound
                )
                DrawerPillButton(
                    label = "Tone",
                    icon = Icons.Rounded.VolumeUp,
                    active = false,
                    testTag = "overlay_tool_audio_tone",
                    modifier = Modifier.weight(0.75f),
                    onClick = callbacks.onPlayAudioTestTone
                )
                DrawerPillButton(
                    label = "Wi-Fi",
                    icon = Icons.Rounded.Wifi,
                    active = false,
                    testTag = "overlay_tool_wifi",
                    modifier = Modifier.weight(0.75f),
                    onClick = callbacks.onOpenWifi
                )
                DrawerPillButton(
                    label = "120Hz",
                    icon = Icons.Rounded.Tune,
                    active = settings.systemRefreshLockEnabled || settings.overlaySurfaceVoteEnabled,
                    testTag = "drawer_120hz_fix",
                    modifier = Modifier.weight(0.85f),
                    onClick = {
                        onClose()
                        onOpen120HzAssistant()
                    }
                )
                DrawerPillButton(
                    label = "Cache",
                    icon = Icons.Rounded.DeleteSweep,
                    active = false,
                    testTag = "overlay_tool_clear_cache",
                    modifier = Modifier.weight(0.8f),
                    onClick = callbacks.onClearCache
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DrawerPillButton(
                    label = "HUD",
                    icon = Icons.Rounded.Info,
                    active = settings.activeInfoHud,
                    testTag = "overlay_tool_active_info",
                    modifier = Modifier.weight(0.85f),
                    onClick = callbacks.onToggleActiveInfo
                )
                DrawerPillButton(
                    label = "Data",
                    icon = Icons.Rounded.DataUsage,
                    active = settings.dataPanelVisible,
                    testTag = "overlay_tool_data_panel",
                    modifier = Modifier.weight(0.85f),
                    onClick = callbacks.onToggleDataPanel
                )
                DrawerPillButton(
                    label = "Timer",
                    icon = Icons.Rounded.Timer,
                    active = isStopwatchRunning || stopwatchSeconds > 0L,
                    testTag = "overlay_tool_stopwatch",
                    modifier = Modifier.weight(0.85f),
                    onClick = callbacks.onToggleStopwatch
                )
                DrawerPillButton(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    active = false,
                    testTag = "overlay_home",
                    modifier = Modifier.weight(0.85f),
                    onClick = callbacks.onHomeClick
                )
                DrawerPillButton(
                    label = "Games",
                    icon = Icons.Rounded.SportsEsports,
                    active = false,
                    testTag = "overlay_games",
                    modifier = Modifier.weight(0.9f),
                    onClick = callbacks.onGamesClick
                )
                DrawerPillButton(
                    label = "Exit",
                    icon = Icons.Rounded.PowerSettingsNew,
                    active = false,
                    testTag = "overlay_power",
                    modifier = Modifier.weight(0.8f),
                    onClick = callbacks.onPowerExitClick
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DrawerPillButton(
                    label = "Cooling",
                    icon = Icons.Rounded.AcUnit,
                    active = overlayPerfState.xCoolingEngineActive,
                    testTag = "overlay_tool_cooling",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        (callbacks.onOneTapCooling ?: {
                            callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive)
                        })()
                    }
                )
                DrawerPillButton(
                    label = "Esports",
                    icon = Icons.Rounded.SportsEsports,
                    active = settings.esportsModeEnabled,
                    testTag = "overlay_tool_esports",
                    modifier = Modifier.weight(1f),
                    onClick = { callbacks.onToggleEsportsMode(!settings.esportsModeEnabled) }
                )
                DrawerPillButton(
                    label = "60 FPS",
                    icon = Icons.Rounded.Speed,
                    active = settings.fps60StableEnabled,
                    testTag = "overlay_tool_fps60",
                    modifier = Modifier.weight(1f),
                    onClick = { callbacks.onToggle60FpsStable(!settings.fps60StableEnabled) }
                )
                DrawerPillButton(
                    label = "Deep Clean",
                    icon = Icons.Rounded.CleaningServices,
                    active = false,
                    testTag = "overlay_tile_storage_clean",
                    modifier = Modifier.weight(1f),
                    onClick = { (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)() }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DrawerPillButton(
                    label = if (settings.screenColorMode == ScreenColorMode.DEFAULT) "Color FX" else settings.screenColorMode.label,
                    icon = Icons.Rounded.ColorLens,
                    active = settings.screenColorMode != ScreenColorMode.DEFAULT,
                    testTag = "overlay_tool_screen_color",
                    modifier = Modifier.weight(1f),
                    onClick = callbacks.onCycleScreenColor
                )
                DrawerPillButton(
                    label = if (settings.screenZoomEnabled) "Zoom ${settings.zoomScale}x" else "Scope Zoom",
                    icon = Icons.Rounded.ZoomIn,
                    active = settings.screenZoomEnabled,
                    testTag = "overlay_tool_zoom",
                    modifier = Modifier.weight(1f),
                    onClick = callbacks.onToggleScreenZoom
                )
                DrawerPillButton(
                    label = "AFK Dim",
                    icon = Icons.Rounded.Brightness2,
                    active = settings.afkDimmerActive,
                    testTag = "overlay_tile_afk_dimmer",
                    modifier = Modifier.weight(1f),
                    onClick = { callbacks.onSetAfkDimmerActive(!settings.afkDimmerActive) }
                )
                DrawerPillButton(
                    label = "Scaling",
                    icon = Icons.Rounded.AspectRatio,
                    active = settings.screenScalingWide,
                    testTag = "overlay_tool_screen_scale",
                    modifier = Modifier.weight(1f),
                    onClick = callbacks.onToggleScreenScaling
                )
            }
            // Crosshair Quick-Tune Row (Style + Color swatches + Reset)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF131722))
                    .border(1.dp, XModeCrimson.copy(alpha = 0.4f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .clickable { callbacks.onCycleCrosshair() }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Crosshair style",
                        tint = if (settings.crosshairStyle != CrosshairStyle.NONE) XModeCrimson else TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (settings.crosshairStyle == CrosshairStyle.NONE) "Aim: OFF" else "Aim: ${settings.crosshairStyle.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CrosshairColorOption.entries.forEachIndexed { idx, opt ->
                        val selected = settings.crosshairColorIndex == idx
                        Box(
                            modifier = Modifier
                                .size(if (selected) 15.dp else 12.dp)
                                .clip(CircleShape)
                                .background(Color(opt.hexArgb))
                                .border(
                                    width = if (selected) 1.5.dp else 0.8.dp,
                                    color = if (selected) Color.White else Color(0x66FFFFFF),
                                    shape = CircleShape
                                )
                                .clickable { callbacks.onUpdateCrosshairConfig(idx, null, null, null, null) }
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset crosshair",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(15.dp)
                            .clickable { callbacks.onResetCrosshair() }
                    )
                }
            }
            EsportsQuickAppBar(shape = RoundedCornerShape(8.dp), callbacks = callbacks)
            if (hasMobaTimers) {
                OverlayPluginTimersBar(accent = XModeCrimson, shape = RoundedCornerShape(8.dp))
            }
        }
    }
}

@Composable
private fun DrawerPillButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .testTag(testTag)
            .height(25.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) XModeRose.copy(alpha = 0.25f) else Color(0xFF161922))
            .border(1.dp, if (active) XModeCrimson else Color(0xFF2B344D), RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = if (active) Color(0xFFFF7A90) else TextPrimary, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
            color = if (active) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Custom crisp crimson-and-white vector icons drawn on Canvas to match the reference
 * tactical hardware glyphs for slots without direct Material icon matches.
 */
@Composable
internal fun XModeCustomVectorGlyph(
    glyph: XModeCustomGlyph,
    isActive: Boolean,
    size: Dp = 14.dp
) {
    val primary = if (isActive) Color.White else Color(0xFFE0E6F2)
    val crimson = XModeCrimson
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.35.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (glyph) {
            XModeCustomGlyph.BYPASS_CHARGING -> {
                // Phone outline + direct power plug bypass line
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(w * 0.24f, h * 0.12f),
                    size = Size(w * 0.52f, h * 0.76f),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = stroke
                )
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.28f)
                    lineTo(w * 0.41f, h * 0.52f)
                    lineTo(w * 0.53f, h * 0.52f)
                    lineTo(w * 0.46f, h * 0.74f)
                    lineTo(w * 0.61f, h * 0.47f)
                    lineTo(w * 0.49f, h * 0.47f)
                    close()
                }
                drawPath(bolt, color = crimson)
            }
            XModeCustomGlyph.NAV_BLOCKING -> {
                // Gesture bar lock + diagonal slash
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(w * 0.16f, h * 0.20f),
                    size = Size(w * 0.68f, h * 0.60f),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = stroke
                )
                drawLine(primary, Offset(w * 0.30f, h * 0.66f), Offset(w * 0.70f, h * 0.66f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(crimson, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.78f, h * 0.22f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
            }
            XModeCustomGlyph.AIR_TRIGGERS -> {
                // Dual shoulder trigger arcs + L/R pad
                drawArc(
                    color = crimson,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f, h * 0.12f),
                    size = Size(w * 0.80f, h * 0.46f),
                    style = stroke
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(w * 0.16f, h * 0.42f),
                    size = Size(w * 0.68f, h * 0.38f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = stroke
                )
                drawCircle(crimson, radius = 1.6.dp.toPx(), center = Offset(w * 0.35f, h * 0.61f))
                drawCircle(primary, radius = 1.6.dp.toPx(), center = Offset(w * 0.65f, h * 0.61f))
            }
            XModeCustomGlyph.MACRO_BOLT -> {
                // Circular tactical target ring + crimson high-speed spark
                drawCircle(color = primary, radius = w * 0.38f, style = stroke)
                val bolt = Path().apply {
                    moveTo(w * 0.55f, h * 0.22f)
                    lineTo(w * 0.36f, h * 0.54f)
                    lineTo(w * 0.52f, h * 0.54f)
                    lineTo(w * 0.45f, h * 0.80f)
                    lineTo(w * 0.66f, h * 0.46f)
                    lineTo(w * 0.49f, h * 0.46f)
                    close()
                }
                drawPath(bolt, color = crimson)
            }
        }
    }
}

@Composable
internal fun TurboXTriangleEmblem(
    accent: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outer = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h)
            lineTo(w * 0.72f, h)
            lineTo(w * 0.5f, h * 0.45f)
            lineTo(w * 0.28f, h)
            lineTo(0f, h)
            close()
        }
        drawPath(outer, color = accent)
        drawCircle(
            color = XModeCrimson,
            radius = w * 0.14f,
            center = Offset(w * 0.5f, h * 0.80f)
        )
    }
}
