package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceEngineStatus
import com.example.data.PermissionStatus
import com.example.data.ScreenColorMode
import com.example.data.TelemetryHistorySample
import com.example.data.XSpacePreset
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

internal val XGameDeepBlack = Color(0xFF040509)
internal val XGameGraphite = Color(0xFF0C0F16)
internal val XGameGraphiteElevated = Color(0xFF141925)
internal val XGameNeonRed = Color(0xFFFF1744)
internal val XGameCrimsonDeep = Color(0xFF8A0822)
internal val XGameSteelBorder = Color(0xFF283042)

/**
 * REDMAGIC X-GAME SPACE backdrop with deep black obsidian core,
 * red illuminated side glow panels, and technical HUD telemetry grid.
 */
@Composable
internal fun XGameSpaceBackdropCanvas(
    pulseAlphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val bgBrush = Brush.verticalGradient(
                        colors = listOf(XGameDeepBlack, Color(0xFF09070C), XGameDeepBlack)
                    )
                    val step = 30.dp.toPx().coerceAtLeast(12f)
                    val vGrid = Path().apply {
                        var gx = step
                        while (gx < size.width) {
                            moveTo(gx, 0f); lineTo(gx, size.height); gx += step
                        }
                    }
                    val hGrid = Path().apply {
                        var gy = step
                        while (gy < size.height) {
                            moveTo(0f, gy); lineTo(size.width, gy); gy += step
                        }
                    }
                    val vColor = XGameNeonRed.copy(alpha = 0.035f)
                    val hColor = ElectricCyan.copy(alpha = 0.03f)
                    val stroke = Stroke(width = 1f)
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        drawPath(vGrid, vColor, style = stroke)
                        drawPath(hGrid, hColor, style = stroke)
                    }
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = pulseAlphaProvider() }
                .drawWithCache {
                    val railW = 3.dp.toPx()
                    val railTop = size.height * 0.14f
                    val railH = size.height * 0.72f
                    val railBrush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, XGameNeonRed.copy(alpha = 0.65f), Color.Transparent),
                        startY = railTop,
                        endY = railTop + railH
                    )
                    onDrawBehind {
                        drawRect(brush = railBrush, topLeft = Offset(0f, railTop), size = Size(railW, railH))
                        drawRect(brush = railBrush, topLeft = Offset(size.width - railW, railTop), size = Size(railW, railH))
                    }
                }
        )
    }
}

@Composable
internal fun XGameTopStatusBar(
    clock: String,
    telemetry: HardwareTelemetry,
    remainingTurboSeconds: Long,
    permissions: PermissionStatus,
    compact: Boolean,
    compactHeight: Boolean = compact,
    auraAccent: Color = XGameNeonRed,
    uiSoundEnabled: Boolean = true,
    onToggleUiSound: () -> Unit = {},
    onBack: () -> Unit,
    onAddTurboTime: () -> Unit,
    onNavigateAddApps: () -> Unit,
    onNavigatePermissions: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenTour: () -> Unit = {}
) {
    val badgeShape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp, topEnd = 2.dp, bottomStart = 2.dp)
    val minsRemaining = (remainingTurboSeconds / 60L).coerceAtLeast(0L)
    val timeLabel = if (remainingTurboSeconds <= 0L) "INSTANT PLAY" else String.format(Locale.US, "%02d:%02d", minsRemaining / 60L, minsRemaining % 60L)
    val tightVertical = compact || compactHeight

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(badgeShape)
            .background(Brush.horizontalGradient(listOf(Color(0xEB0E111B), Color(0xEC090B12), Color(0xEB0E111B))))
            .border(1.dp, auraAccent.copy(alpha = 0.58f), badgeShape)
            .mechaCornerBrackets(auraAccent, strokeWidth = 1.4.dp, bracketLength = 8.dp)
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (tightVertical) 4.dp else 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .testTag("xgame_back_btn")
                    .then(if (tightVertical) Modifier else Modifier.minimumInteractiveComponentSize())
                    .size(if (tightVertical) 30.dp else 36.dp)
                    .clip(badgeShape)
                    .background(XGameGraphiteElevated)
                    .border(1.dp, auraAccent.copy(alpha = 0.7f), badgeShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Launcher",
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = auraAccent, fontWeight = FontWeight.Bold)) { append("X-GAME ") }
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) { append("SPACE") }
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontSize = if (tightVertical) 15.sp else 17.sp,
                        lineHeight = if (tightVertical) 18.sp else 20.sp,
                        letterSpacing = 1.6.sp
                    ),
                    maxLines = 1
                )
                if (!tightVertical) {
                    Text(
                        text = "TURBO X ENGINE HUD",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 11.sp, letterSpacing = 1.2.sp),
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp, Alignment.CenterHorizontally)
        ) {
            if (!compact) {
                Text(
                    text = clock,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = TextSecondary
                )
            }
            XGameHudStatusPill(
                icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                text = "${telemetry.batteryPercent}%",
                tint = if (telemetry.batteryPercent <= 20) CyberAmber else EmeraldBright
            )
            if (!compact) {
                XGameHudStatusPill(
                    icon = Icons.Rounded.Thermostat,
                    text = String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius),
                    tint = if (telemetry.batteryTempCelsius >= 41f) CyberAmber else ElectricCyan
                )
                XGameHudStatusPill(
                    icon = Icons.Rounded.NetworkCheck,
                    text = telemetry.pingMs?.let { "${it}ms" } ?: telemetry.networkType,
                    tint = ElectricCyan
                )
            }
            Row(
                modifier = Modifier
                    .clip(badgeShape)
                    .background(if (remainingTurboSeconds > 0L) XGameNeonRed.copy(alpha = 0.16f) else CyberAmber.copy(alpha = 0.14f))
                    .border(1.dp, if (remainingTurboSeconds > 0L) XGameNeonRed else CyberAmber, badgeShape)
                    .clickable { onAddTurboTime() }
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Open Coin Store",
                    tint = if (remainingTurboSeconds > 0L) XGameNeonRed else CyberAmber,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            XGameHeaderIconBtn(
                icon = if (uiSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                description = if (uiSoundEnabled) "Mute Cyber UI Sound" else "Enable Cyber UI Sound",
                tint = if (uiSoundEnabled) auraAccent else TextMuted,
                compact = tightVertical,
                onClick = onToggleUiSound,
                modifier = Modifier.testTag("xgame_sfx_toggle_btn")
            )
            XGameHeaderIconBtn(
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                description = "X-Game Space Tour",
                tint = ElectricCyan,
                compact = tightVertical,
                onClick = onOpenTour,
                modifier = Modifier.testTag("xgame_tour_help_btn")
            )
            XGameHeaderIconBtn(Icons.Rounded.Add, "Add Games", TextPrimary, tightVertical, onNavigateAddApps)
            XGameHeaderIconBtn(
                Icons.Rounded.Security,
                "Permissions",
                if (permissions.allGranted) EmeraldBright else CyberAmber,
                tightVertical,
                onNavigatePermissions
            )
            XGameHeaderIconBtn(Icons.Rounded.Settings, "Settings", TextPrimary, tightVertical, onNavigateSettings)
        }
    }
}

@Composable
private fun XGameHeaderIconBtn(
    icon: ImageVector,
    description: String,
    tint: Color,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CutCornerShape(6.dp)
    Box(
        modifier = modifier
            .then(if (compact) Modifier else Modifier.minimumInteractiveComponentSize())
            .size(30.dp)
            .clip(shape)
            .background(XGameGraphiteElevated)
            .border(1.dp, XGameSteelBorder, shape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun XGameHudStatusPill(icon: ImageVector, text: String, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(XGameGraphiteElevated)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp
            ),
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
internal fun XGamePerformanceLeftPanel(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    pulseAlphaProvider: () -> Float,
    compactHeight: Boolean,
    auraAccent: Color = XGameNeonRed,
    telemetryHistory: List<TelemetryHistorySample> = emptyList(),
    animateVisuals: Boolean = true,
    remainingTurboSeconds: Long = 0L,
    onUiSfx: (Boolean) -> Unit = {},
    onSelectCpuMode: (CpuMode) -> Unit,
    onRunPingTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelShape = remember { CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 4.dp, bottomStart = 4.dp) }
    val chipShape = remember { CutCornerShape(6.dp) }
    val cpuFormatted = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) {
        String.format(Locale.US, "%.2f", telemetry.cpuFreqMHz / 1000f)
    } else {
        "${telemetry.cpuFreqMHz}"
    }
    val cpuUnit = if (settings.cpuUnitFormat == CpuUnitFormat.GHZ) "GHz" else "MHz"

    Column(
        modifier = modifier
            .clip(panelShape)
            .background(Brush.verticalGradient(listOf(Color(0xED101420), Color(0xEB070910))))
            .border(
                width = 1.3.dp,
                brush = Brush.verticalGradient(
                    listOf(auraAccent.copy(alpha = 0.76f), auraAccent.copy(alpha = 0.25f), XGameSteelBorder)
                ),
                shape = panelShape
            )
            .mechaCornerBrackets(auraAccent, strokeWidth = 1.4.dp, bracketLength = 10.dp)
            .padding(horizontal = 9.dp, vertical = if (compactHeight) 3.dp else 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TELEMETRY CORE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                ),
                color = auraAccent
            )
            Text(
                text = "${telemetry.cpuCoreCount} CORES",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp
                ),
                color = ElectricCyan
            )
        }

        val fpsCap = maxOf(settings.frameRateTarget, 60).toFloat()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            XGameArcDialGauge(
                valueText = cpuFormatted,
                unitText = cpuUnit,
                titleText = "CPU CLOCK",
                progress = (telemetry.cpuFreqMHz / 3200f).coerceIn(0.18f, 1f),
                arcColor = auraAccent,
                pulseAlphaProvider = pulseAlphaProvider,
                compact = compactHeight,
                modifier = Modifier.weight(1f)
            )
            XGameCyberCoolingFanDial(
                cpuMode = settings.cpuMode,
                tempCelsius = telemetry.batteryTempCelsius,
                accent = auraAccent,
                animate = animateVisuals,
                compact = compactHeight,
                modifier = Modifier.padding(horizontal = 1.dp)
            )
            XGameArcDialGauge(
                valueText = "${telemetry.actualFps}",
                unitText = "FPS",
                titleText = "FRAME RATE",
                progress = (telemetry.actualFps / fpsCap).coerceIn(0.15f, 1f),
                arcColor = ElectricCyan,
                pulseAlphaProvider = pulseAlphaProvider,
                compact = compactHeight,
                modifier = Modifier.weight(1f)
            )
        }

        XGameFpsSparklineChart(
            history = telemetryHistory,
            currentFps = telemetry.actualFps,
            targetFps = maxOf(settings.frameRateTarget, settings.fpsGameTarget),
            accent = auraAccent,
            compact = compactHeight,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(if (compactHeight) 3.dp else 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                XGameMonitorMetricTile(
                    label = "RAM",
                    value = "${telemetry.ramUsedPercent}%",
                    valueColor = if (telemetry.ramUsedPercent >= 85) CyberAmber else ElectricCyan,
                    shape = chipShape,
                    modifier = Modifier.weight(0.85f)
                )
                XGameMonitorMetricTile(
                    label = "THERMAL",
                    value = "${telemetry.batteryTempCelsius}°C",
                    valueColor = if (telemetry.batteryTempCelsius >= 41f) CyberAmber else EmeraldBright,
                    shape = chipShape,
                    modifier = Modifier.weight(1.05f)
                )
                XGameMonitorMetricTile(
                    label = "PING",
                    value = telemetry.pingMs?.let { "${it}ms" } ?: "TAP",
                    valueColor = ElectricCyan,
                    shape = chipShape,
                    onClick = {
                        onUiSfx(false)
                        onRunPingTest()
                    },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("xgame_ping_tile")
                )
            }
            if (!compactHeight) {
                XGameMonitorMetricTile(
                    label = "ENGINE PIPELINE",
                    value = "${performanceStatus.activeGpuPipelineLabel} • ${settings.frameRateTarget}Hz",
                    valueColor = TextPrimary,
                    shape = chipShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(chipShape)
                .background(XGameDeepBlack)
                .border(1.dp, XGameSteelBorder, chipShape)
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CpuMode.entries.forEach { mode ->
                val selected = settings.cpuMode == mode
                val isLocked = mode.requiresTurboTime && !settings.isMaxPerfUnlocked()
                val mColor = cpuModeColor(mode, auraAccent)
                val label = mode.compactChipLabel
                val bg by animateColorAsState(
                    targetValue = if (selected) mColor.copy(alpha = 0.28f) else Color.Transparent,
                    animationSpec = tween(200),
                    label = "xgame_mode_bg_$label"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compactHeight) 22.dp else 26.dp)
                        .testTag("xgame_mode_$label")
                        .clip(chipShape)
                        .background(bg)
                        .border(1.dp, if (selected) mColor else Color.Transparent, chipShape)
                        .clickable {
                            onUiSfx(false)
                            onSelectCpuMode(mode)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (isLocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Requires Turbo Time",
                                tint = TextMuted,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.4.sp
                            ),
                            color = if (selected) Color.White else if (isLocked) TextMuted.copy(alpha = 0.8f) else TextMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun XGameArcDialGauge(
    valueText: String,
    unitText: String,
    titleText: String,
    progress: Float,
    arcColor: Color,
    pulseAlphaProvider: () -> Float,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val dialSize = if (compact) 38.dp else 82.dp
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Box(modifier = Modifier.size(dialSize), contentAlignment = Alignment.Center) {
            // Static background track + foreground sweep arc cached once per (size, arcColor, compact)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val strokeW = (if (compact) 4.2.dp else 5.dp).toPx()
                        val pad = strokeW * 0.9f
                        val arcSize = Size((size.width - pad * 2f).coerceAtLeast(1f), (size.height - pad * 2f).coerceAtLeast(1f))
                        val topLeft = Offset(pad, pad)
                        val trackStroke = Stroke(width = strokeW, cap = StrokeCap.Round)
                        val trackColor = XGameSteelBorder.copy(alpha = 0.7f)
                        val sweepBrush = Brush.sweepGradient(listOf(arcColor.copy(alpha = 0.75f), arcColor, Color.White))
                        onDrawBehind {
                            val sweep = 260f * progress
                            drawArc(
                                color = trackColor,
                                startAngle = 140f,
                                sweepAngle = 260f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = trackStroke
                            )
                            drawArc(
                                brush = sweepBrush,
                                startAngle = 140f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = trackStroke
                            )
                        }
                    }
            )
            // Outer glow arc animated purely on GPU alpha layer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = pulseAlphaProvider() }
                    .drawWithCache {
                        val strokeW = (if (compact) 4.2.dp else 5.dp).toPx()
                        val pad = strokeW * 0.9f
                        val arcSize = Size((size.width - pad * 2f).coerceAtLeast(1f), (size.height - pad * 2f).coerceAtLeast(1f))
                        val topLeft = Offset(pad, pad)
                        val glowStroke = Stroke(width = strokeW * 1.9f, cap = StrokeCap.Round)
                        val glowColor = arcColor.copy(alpha = 0.25f)
                        onDrawBehind {
                            drawArc(
                                color = glowColor,
                                startAngle = 140f,
                                sweepAngle = 260f * progress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = glowStroke
                            )
                        }
                    }
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 13.sp else 18.sp,
                        lineHeight = if (compact) 15.sp else 21.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = unitText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 7.5.sp else 8.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = arcColor,
                    maxLines = 1
                )
            }
        }
        Text(
            text = titleText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.7.sp
            ),
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun XGameMonitorMetricTile(
    label: String,
    value: String,
    valueColor: Color,
    shape: CutCornerShape,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(XGameGraphiteElevated.copy(alpha = 0.88f))
            .border(1.dp, XGameSteelBorder, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, lineHeight = 10.sp, letterSpacing = 0.7.sp), color = TextMuted, maxLines = 1)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 13.sp
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun XGameCenterGameplayFrame(
    selectedGame: InstalledAppInfo?,
    selectedGameIcon: ImageBitmap?,
    addedGames: List<InstalledAppInfo>,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    pulseAlphaProvider: () -> Float,
    compactHeight: Boolean,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectGame: (String) -> Unit,
    onStartPlay: () -> Unit,
    onNavigateAddApps: () -> Unit,
    auraAccent: Color = XGameNeonRed,
    hyperPerfState: HyperPerfUiState = HyperPerfUiState(),
    animateVisuals: Boolean = true,
    onBoostAndLaunch: () -> Unit = onStartPlay,
    onToggleSystemRefreshLock: (Boolean) -> Unit = {},
    onNavigateHyperLab: () -> Unit = {},
    onUiSfx: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val frameShape = remember { CutCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 12.dp, bottomEnd = 12.dp) }
    val badgeShape = remember { CutCornerShape(5.dp) }
    val targetHz = maxOf(settings.frameRateTarget, settings.fpsGameTarget)
    val hasPerGameProfile = selectedGame?.packageName?.let { hyperPerfState.perGameProfiles.containsKey(it) } == true
    val refreshLocked = settings.systemRefreshLockEnabled && hyperPerfState.refreshLockState.isLocked

    Box(
        modifier = modifier
            .clip(frameShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        auraAccent.copy(alpha = 0.14f),
                        Color(0xFF0A0D16),
                        XGameDeepBlack
                    )
                )
            )
            .mechaCornerBrackets(auraAccent, strokeWidth = 1.6.dp, bracketLength = 12.dp)
    ) {
        // Static crisp border path cached once per (size, auraAccent)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cut = 18.dp.toPx()
                    val outerPath = Path().apply {
                        moveTo(cut, 0f); lineTo(w - cut, 0f); lineTo(w, cut)
                        lineTo(w, h - cut * 0.7f); lineTo(w - cut * 0.7f, h)
                        lineTo(cut * 0.7f, h); lineTo(0f, h - cut * 0.7f); lineTo(0f, cut); close()
                    }
                    val borderBrush = Brush.horizontalGradient(listOf(auraAccent, ElectricCyan.copy(alpha = 0.85f), auraAccent))
                    val borderStroke = Stroke(width = 1.6.dp.toPx())
                    onDrawBehind {
                        drawPath(path = outerPath, brush = borderBrush, style = borderStroke)
                    }
                }
        )
        // Pulsing aura stroke + center plasma wash animated purely via GPU graphicsLayer alpha
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = pulseAlphaProvider() }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cut = 18.dp.toPx()
                    val outerPath = Path().apply {
                        moveTo(cut, 0f); lineTo(w - cut, 0f); lineTo(w, cut)
                        lineTo(w, h - cut * 0.7f); lineTo(w - cut * 0.7f, h)
                        lineTo(cut * 0.7f, h); lineTo(0f, h - cut * 0.7f); lineTo(0f, cut); close()
                    }
                    val haloStroke = Stroke(width = 5.dp.toPx())
                    val haloColor = auraAccent.copy(alpha = 0.28f)
                    val plasmaCenter = Offset(w * 0.5f, h * 0.44f)
                    val plasmaRadius = (minOf(w, h) * 0.48f).coerceAtLeast(1f)
                    val plasmaBrush = Brush.radialGradient(
                        colors = listOf(auraAccent.copy(alpha = 0.22f), Color.Transparent),
                        center = plasmaCenter,
                        radius = plasmaRadius
                    )
                    onDrawBehind {
                        drawPath(outerPath, haloColor, style = haloStroke)
                        drawCircle(brush = plasmaBrush, radius = plasmaRadius, center = plasmaCenter)
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = if (compactHeight) 5.dp else 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 3.dp else 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xC2090B12))
                        .border(1.dp, auraAccent.copy(alpha = 0.42f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = if (compactHeight) 2.dp else 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${telemetry.actualFps} FPS LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = EmeraldBright
                    )
                    Text(
                        text = settings.cpuMode.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 1.sp
                        ),
                        color = auraAccent
                    )
                    Text(
                        text = "${targetHz}Hz TARGET",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        ),
                        color = ElectricCyan
                    )
                }

                // #6 Quick 120Hz Lock & Per-Game Profile Badges inside X-Game Space
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("xgame_120hz_quick_pill")
                            .clip(badgeShape)
                            .background(
                                if (refreshLocked) EmeraldBright.copy(alpha = 0.16f)
                                else XGameGraphiteElevated.copy(alpha = 0.9f)
                            )
                            .border(
                                1.dp,
                                if (refreshLocked) EmeraldBright else auraAccent.copy(alpha = 0.45f),
                                badgeShape
                            )
                            .clickable {
                                onUiSfx(false)
                                onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled)
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Toggle 120Hz System Lock",
                            tint = if (refreshLocked) EmeraldBright else auraAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (refreshLocked) "${settings.systemRefreshTargetHz}Hz LOCKED" else "120Hz LOCK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                lineHeight = 11.sp
                            ),
                            color = if (refreshLocked) EmeraldBright else TextPrimary,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .testTag("xgame_profile_quick_pill")
                            .clip(badgeShape)
                            .background(
                                if (hasPerGameProfile) ElectricCyan.copy(alpha = 0.16f)
                                else XGameGraphiteElevated.copy(alpha = 0.9f)
                            )
                            .border(
                                1.dp,
                                if (hasPerGameProfile) ElectricCyan else XGameSteelBorder,
                                badgeShape
                            )
                            .clickable {
                                onUiSfx(false)
                                onNavigateHyperLab()
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Per-Game Profile",
                            tint = if (hasPerGameProfile) ElectricCyan else TextSecondary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (hasPerGameProfile) "CUSTOM PROFILE" else "AUTO PROFILE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                lineHeight = 11.sp
                            ),
                            color = if (hasPerGameProfile) ElectricCyan else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 2.dp else 4.dp, Alignment.CenterVertically),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = if (compactHeight) 1.dp else 2.dp)
            ) {
                XGameReactorRingIcon(
                    icon = selectedGameIcon,
                    gameTitle = selectedGame?.appName,
                    auraAccent = auraAccent,
                    animate = animateVisuals,
                    holdBoosting = false,
                    compactHeight = compactHeight,
                    onClick = {
                        onUiSfx(true)
                        if (selectedGame == null) onNavigateAddApps() else onStartPlay()
                    }
                )

                Text(
                    text = selectedGame?.appName ?: "NO GAME ARMED",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compactHeight) 14.sp else 18.sp,
                        lineHeight = if (compactHeight) 17.sp else 22.sp,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (selectedGame != null) {
                        "RAM ${telemetry.ramUsedPercent}% • FRAME ${String.format(Locale.US, "%.1f", telemetry.frameTimeMs)}ms"
                    } else {
                        "Tap + to arm games inside X-Game Space"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compactHeight) 8.5.sp else 10.sp,
                        lineHeight = 11.sp
                    ),
                    color = TextSecondary,
                    maxLines = 1
                )

                XGameReactorLaunchButton(
                    hasGame = selectedGame != null,
                    auraAccent = auraAccent,
                    compactHeight = compactHeight,
                    onTapLaunch = {
                        onUiSfx(true)
                        if (selectedGame == null) onNavigateAddApps() else onStartPlay()
                    },
                    onHoldBoostAndLaunch = {
                        onUiSfx(true)
                        onBoostAndLaunch()
                    }
                )
            }

            if (addedGames.isNotEmpty()) {
                XGameHangar3DCarousel(
                    games = addedGames,
                    selectedPackage = selectedGame?.packageName,
                    auraAccent = auraAccent,
                    compactHeight = compactHeight,
                    peekAppIcon = peekAppIcon,
                    loadAppIconAsync = loadAppIconAsync,
                    onSelectGame = { pkg ->
                        onUiSfx(false)
                        onSelectGame(pkg)
                    },
                    onLaunchSelected = {
                        onUiSfx(true)
                        onStartPlay()
                    }
                )
            }
        }
    }
}

@Composable
internal fun XGameControlsRightPanel(
    settings: GameTurboSettings,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    pulseAlphaProvider: () -> Float,
    onCycleFrameRate: () -> Unit,
    onToggleTurboX: () -> Unit,
    onToggleGpuBoost: () -> Unit,
    onCycleCrosshair: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleNoNotif: () -> Unit,
    onCycleEqPreset: () -> Unit,
    onCycleScreenColor: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onToggleActiveInfo: () -> Unit,
    onClearCache: () -> Unit,
    scrollableGrid: Boolean = true,
    auraAccent: Color = XGameNeonRed,
    onApplyPreset: (XSpacePreset) -> Unit = {},
    onUiSfx: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val panelShape = remember { CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp, topStart = 3.dp, bottomEnd = 3.dp) }
    val tabShape = remember { CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp, topEnd = 2.dp, bottomStart = 2.dp) }
    val perfControls = remember(
        settings.frameRateTarget,
        settings.turboXMode,
        settings.increaseGpuPerformance
    ) {
        listOf(
            XGameControlSpec("hz", "${settings.frameRateTarget}Hz", Icons.Rounded.Speed, settings.frameRateTarget > 60) { onUiSfx(false); onCycleFrameRate() },
            XGameControlSpec("turbox", "Turbo X", Icons.Rounded.RocketLaunch, settings.turboXMode) { onUiSfx(false); onToggleTurboX() },
            XGameControlSpec("gpu", "GPU Boost", Icons.Rounded.Memory, settings.increaseGpuPerformance) { onUiSfx(false); onToggleGpuBoost() },
            XGameControlSpec("cache", "Clear", Icons.Rounded.CleaningServices, false) { onUiSfx(false); onClearCache() }
        )
    }
    val toolsControls = remember(
        settings.crosshairStyle,
        settings.dndMode,
        settings.notificationMuteMode,
        settings.eqPreset
    ) {
        listOf(
            XGameControlSpec("aim", if (settings.crosshairStyle == CrosshairStyle.NONE) "Crosshair" else settings.crosshairStyle.label, Icons.Rounded.MyLocation, settings.crosshairStyle != CrosshairStyle.NONE) { onUiSfx(false); onCycleCrosshair() },
            XGameControlSpec("dnd", "DND", Icons.Rounded.DarkMode, settings.dndMode) { onUiSfx(false); onToggleDnd() },
            XGameControlSpec("mute", "Mute Notif", Icons.Rounded.NotificationsOff, settings.notificationMuteMode) { onUiSfx(false); onToggleNoNotif() },
            XGameControlSpec("eq", if (settings.eqPreset == EqPreset.OFF) "Audio EQ" else settings.eqPreset.label, Icons.Rounded.GraphicEq, settings.eqPreset != EqPreset.OFF) { onUiSfx(false); onCycleEqPreset() }
        )
    }
    val displayControls = remember(
        settings.screenColorMode,
        autoRotate,
        autoBrightness,
        settings.activeInfoHud
    ) {
        listOf(
            XGameControlSpec("color", settings.screenColorMode.label, Icons.Rounded.ColorLens, settings.screenColorMode != ScreenColorMode.DEFAULT) { onUiSfx(false); onCycleScreenColor() },
            XGameControlSpec("rot", "Rotate", Icons.Rounded.ScreenRotation, autoRotate) { onUiSfx(false); onToggleAutoRotate() },
            XGameControlSpec("lit", "AutoLit", Icons.Rounded.BrightnessAuto, autoBrightness) { onUiSfx(false); onToggleAutoBrightness() },
            XGameControlSpec("hud", "Active HUD", Icons.Rounded.MonitorHeart, settings.activeInfoHud) { onUiSfx(false); onToggleActiveInfo() }
        )
    }
    val totalActive = perfControls.count { it.active } + toolsControls.count { it.active } + displayControls.count { it.active }

    var activeTab by remember { mutableIntStateOf(0) } // 0 = PERF, 1 = TOOLS, 2 = DISPLAY
    val tabLabels = remember { listOf("PERF", "TOOLS", "DISPLAY") }
    val tabActiveCounts = remember(perfControls, toolsControls, displayControls) {
        listOf(
            perfControls.count { it.active },
            toolsControls.count { it.active },
            displayControls.count { it.active }
        )
    }

    val activePreset = remember(
        settings.cpuMode,
        settings.frameRateTarget,
        settings.increaseGpuPerformance,
        settings.dndMode,
        settings.systemRefreshLockEnabled,
        settings.adpfContinuousGuardEnabled
    ) {
        detectActiveXSpacePreset(settings)
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(panelShape)
            .background(Brush.verticalGradient(listOf(Color(0xF00E131E), Color(0xEE070910))))
            .border(
                width = 1.3.dp,
                brush = Brush.verticalGradient(
                    listOf(auraAccent.copy(alpha = 0.85f), auraAccent.copy(alpha = 0.24f), XGameSteelBorder)
                ),
                shape = panelShape
            )
            .mechaCornerBrackets(auraAccent, strokeWidth = 1.5.dp, bracketLength = 10.dp)
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        val compactDrawer = scrollableGrid && maxHeight < 250.dp
        val tileH = if (compactDrawer) 44.dp else 56.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (compactDrawer) 5.dp else 7.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUICK DRAWER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    ),
                    color = auraAccent,
                    maxLines = 1
                )
                Text(
                    text = "$totalActive ON",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = EmeraldBright
                )
            }

            // C2: 3-Tab Quick Drawer Segmented Switcher (PERF / TOOLS / DISPLAY)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tabShape)
                    .background(XGameDeepBlack.copy(alpha = 0.85f))
                    .border(1.dp, XGameSteelBorder, tabShape)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    val count = tabActiveCounts[idx]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("xgame_drawer_tab_$idx")
                            .clip(tabShape)
                            .background(if (selected) auraAccent.copy(alpha = 0.24f) else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (selected) auraAccent else Color.Transparent,
                                shape = tabShape
                            )
                            .clickable {
                                runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                onUiSfx(false)
                                activeTab = idx
                            }
                            .padding(vertical = if (compactDrawer) 5.dp else 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = if (selected) Color.White else TextSecondary,
                                maxLines = 1
                            )
                            if (count > 0) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp
                                    ),
                                    color = if (selected) ElectricCyan else auraAccent
                                )
                            }
                        }
                    }
                }
            }

            // Tab 0 keeps 1-Tap Tactical Loadout Presets immediately accessible
            if (activeTab == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tabShape)
                        .background(XGameDeepBlack.copy(alpha = 0.78f))
                        .border(1.dp, XGameSteelBorder, tabShape)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    XSpacePreset.entries.forEach { preset ->
                        val isPresetActive = activePreset == preset
                        val presetTint = when (preset) {
                            XSpacePreset.ESPORTS -> auraAccent
                            XSpacePreset.COOL -> EmeraldBright
                            XSpacePreset.MAX_120 -> ElectricCyan
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("xgame_preset_${preset.name}")
                                .height(if (compactDrawer) 22.dp else 26.dp)
                                .clip(tabShape)
                                .background(if (isPresetActive) presetTint.copy(alpha = 0.24f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isPresetActive) presetTint else Color.Transparent,
                                    tabShape
                                )
                                .clickable {
                                    runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                    onUiSfx(true)
                                    onApplyPreset(preset)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = if (isPresetActive) Color.White else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Smooth 2x2 Drawer Grid per Tab (Zero clutter, big crisp ROG tiles)
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (fadeIn(tween(150)) + slideInHorizontally(tween(160)) { it / 6 * dir })
                        .togetherWith(fadeOut(tween(110)) + slideOutHorizontally(tween(120)) { -it / 6 * dir })
                },
                label = "xgame_drawer_content",
                modifier = Modifier.weight(1f, fill = scrollableGrid).fillMaxWidth()
            ) { tab ->
                val tabItems = when (tab) {
                    0 -> perfControls
                    1 -> toolsControls
                    else -> displayControls
                }
                val rows = tabItems.chunked(2)
                val gridModifier = if (scrollableGrid) {
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                } else {
                    Modifier.fillMaxWidth()
                }
                Column(
                    modifier = gridModifier,
                    verticalArrangement = Arrangement.spacedBy(if (compactDrawer) 5.dp else 7.dp, Alignment.CenterVertically)
                ) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { item ->
                                key(item.id) {
                                    XGameControlTile(
                                        spec = item,
                                        auraAccent = auraAccent,
                                        tileHeight = tileH,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class XGameControlSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun XGameControlTile(
    spec: XGameControlSpec,
    auraAccent: Color = XGameNeonRed,
    tileHeight: androidx.compose.ui.unit.Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val tileShape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp, topEnd = 2.dp, bottomStart = 2.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "xgame_tile_scale_${spec.id}"
    )
    val bg by animateColorAsState(
        targetValue = if (spec.active) auraAccent.copy(alpha = 0.24f) else XGameGraphiteElevated,
        animationSpec = tween(160),
        label = "xgame_tile_bg_${spec.id}"
    )
    val border by animateColorAsState(
        targetValue = if (spec.active) auraAccent else XGameSteelBorder,
        animationSpec = tween(160),
        label = "xgame_tile_border_${spec.id}"
    )

    Column(
        modifier = modifier
            .testTag("xgame_tile_${spec.id}")
            .scale(scale)
            .then(if (tileHeight < 48.dp) Modifier else Modifier.minimumInteractiveComponentSize())
            .height(tileHeight)
            .clip(tileShape)
            .background(bg)
            .border(if (spec.active) 1.4.dp else 1.dp, border, tileShape)
            .then(
                if (spec.active) {
                    Modifier.drawWithCache {
                        val tileGlow = Brush.radialGradient(
                            listOf(auraAccent.copy(alpha = 0.26f), Color.Transparent)
                        )
                        onDrawBehind {
                            drawRect(brush = tileGlow)
                        }
                    }
                } else {
                    Modifier
                }
            )
            .clickable(interactionSource = interactionSource, indication = null) {
                runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                spec.onClick()
            }
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.label,
            tint = if (spec.active) auraAccent else TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = spec.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontSize = 10.sp,
                fontWeight = if (spec.active) FontWeight.Bold else FontWeight.SemiBold,
                letterSpacing = 0.4.sp
            ),
            color = if (spec.active) Color.White else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun XGameBottomCommandBar(
    totalBoostCount: Int,
    brightnessFraction: Float,
    volumeFraction: Float,
    isOverlayServiceRunning: Boolean,
    compact: Boolean,
    compactHeight: Boolean = compact,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBoostRam: () -> Unit,
    onToggleOverlayService: () -> Unit,
    onOpenInAppOverlay: () -> Unit,
    onOpenProStudio: (ProToolkitStudioTab) -> Unit = {},
    auraAccent: Color = XGameNeonRed,
    pingMs: Int? = null,
    networkType: String = "Online",
    onRunPingTest: () -> Unit = {},
    onNavigateHyperLab: () -> Unit = {},
    onUiSfx: (Boolean) -> Unit = {}
) {
    val barShape = CutCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    val pillShape = CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp, topEnd = 2.dp, bottomStart = 2.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(Brush.horizontalGradient(listOf(Color(0xEE0D101A), Color(0xF0080A11), Color(0xEE0D101A))))
            .border(1.dp, auraAccent.copy(alpha = 0.58f), barShape)
            .mechaCornerBrackets(auraAccent, strokeWidth = 1.3.dp, bracketLength = 8.dp)
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact || compactHeight) 3.dp else 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TurboXLogoMark(accentColor = auraAccent, modifier = Modifier.size(if (compact || compactHeight) 20.dp else 24.dp))
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) { append("TURBO ") }
                        withStyle(SpanStyle(color = auraAccent, fontWeight = FontWeight.Bold)) { append("X") }
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontSize = if (compact || compactHeight) 13.sp else 15.sp,
                        lineHeight = if (compact || compactHeight) 16.sp else 18.sp,
                        letterSpacing = 1.4.sp
                    )
                )
                if (!compact && !compactHeight) {
                    Text(
                        text = "$totalBoostCount BOOSTS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp, letterSpacing = 0.8.sp),
                        color = TextMuted
                    )
                }
            }
        }

        if (!compact) {
            Row(
                modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                XGameCompactSlider(Icons.Rounded.WbSunny, brightnessFraction, auraAccent, onBrightnessChange, Modifier.weight(1f))
                XGameCompactSlider(Icons.AutoMirrored.Rounded.VolumeUp, volumeFraction, ElectricCyan, onVolumeChange, Modifier.weight(1f))
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            val pillSizeMod = if (compact || compactHeight) Modifier else Modifier.minimumInteractiveComponentSize()
            // #10 Live Ping Latency Pill
            Row(
                modifier = Modifier
                    .testTag("xgame_bottom_ping_pill")
                    .then(pillSizeMod)
                    .clip(pillShape)
                    .background(XGameGraphiteElevated)
                    .border(1.dp, ElectricCyan.copy(alpha = 0.5f), pillShape)
                    .clickable {
                        onUiSfx(false)
                        onRunPingTest()
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.NetworkCheck, contentDescription = "Ping Latency", tint = ElectricCyan, modifier = Modifier.size(12.dp))
                Text(
                    text = pingMs?.let { "${it}ms" } ?: networkType.take(4).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    color = ElectricCyan,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .testTag("xgame_onetap_btn")
                    .then(pillSizeMod)
                    .clip(pillShape)
                    .background(Brush.horizontalGradient(listOf(auraAccent, auraAccent.copy(alpha = 0.65f))))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), pillShape)
                    .clickable {
                        onUiSfx(true)
                        onBoostRam()
                    }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = "One Tap Booster", tint = Color.White, modifier = Modifier.size(13.dp))
                Text(
                    text = "ONE TAP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .testTag("xgame_hud_toggle_btn")
                    .then(pillSizeMod)
                    .clip(pillShape)
                    .background(if (isOverlayServiceRunning) EmeraldBright.copy(alpha = 0.18f) else XGameGraphiteElevated)
                    .border(1.dp, if (isOverlayServiceRunning) EmeraldBright else XGameSteelBorder, pillShape)
                    .clickable {
                        onUiSfx(false)
                        onToggleOverlayService()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = "Floating HUD Service",
                    tint = if (isOverlayServiceRunning) EmeraldBright else TextSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (isOverlayServiceRunning) "HUD ON" else "HUD OFF",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = if (isOverlayServiceRunning) EmeraldBright else TextPrimary
                )
            }

            if (!compact) {
                Row(
                    modifier = Modifier
                        .testTag("xgame_hyper_lab_btn")
                        .then(pillSizeMod)
                        .clip(pillShape)
                        .background(auraAccent.copy(alpha = 0.15f))
                        .border(1.dp, auraAccent.copy(alpha = 0.7f), pillShape)
                        .clickable {
                            onUiSfx(false)
                            onNavigateHyperLab()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = "Hyper Performance Lab", tint = auraAccent, modifier = Modifier.size(12.dp))
                    Text(
                        text = "LAB",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .testTag("xgame_pro_studio_btn")
                        .then(pillSizeMod)
                        .clip(pillShape)
                        .background(ElectricCyan.copy(alpha = 0.14f))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.65f), pillShape)
                        .clickable {
                            onUiSfx(false)
                            onOpenProStudio(ProToolkitStudioTab.AIM_GUARD)
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = "Open Pro Tactical Suite", tint = ElectricCyan, modifier = Modifier.size(12.dp))
                    Text(
                        text = "PRO",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .testTag("xgame_overlay_preview_btn")
                        .then(pillSizeMod)
                        .clip(pillShape)
                        .background(XGameGraphiteElevated)
                        .border(1.dp, XGameSteelBorder, pillShape)
                        .clickable {
                            onUiSfx(false)
                            onOpenInAppOverlay()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Open Overlay Panel", tint = auraAccent, modifier = Modifier.size(12.dp))
                    Text(
                        text = "PANEL",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun XGameCompactSlider(
    icon: ImageVector,
    value: Float,
    accent: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 1f)
    val pct = (clamped * 100f).toInt()
    var trackWidthPx by remember { mutableIntStateOf(1) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .semantics { contentDescription = "Adjust level" }
                .onSizeChanged { size -> trackWidthPx = size.width.coerceAtLeast(1) }
                .pointerInput(onValueChange) {
                    detectTapGestures { offset ->
                        onValueChange((offset.x / trackWidthPx.toFloat()).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(onValueChange) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onValueChange((change.position.x / trackWidthPx.toFloat()).coerceIn(0f, 1f))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackH = 5.dp.toPx()
                val thumbR = 6.dp.toPx()
                val usableW = (size.width - thumbR * 2f).coerceAtLeast(1f)
                val cy = size.height / 2f
                val activeW = usableW * clamped
                val thumbX = thumbR + activeW

                drawRoundRect(
                    color = XGameSteelBorder,
                    topLeft = Offset(thumbR, cy - trackH / 2f),
                    size = Size(usableW, trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(accent.copy(alpha = 0.72f), accent)),
                    topLeft = Offset(thumbR, cy - trackH / 2f),
                    size = Size(activeW.coerceAtLeast(trackH), trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.30f),
                    radius = thumbR * 1.45f,
                    center = Offset(thumbX, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = thumbR,
                    center = Offset(thumbX, cy)
                )
                drawCircle(
                    color = accent,
                    radius = thumbR * 0.62f,
                    center = Offset(thumbX, cy)
                )
            }
        }
        Text(
            text = "$pct%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            ),
            color = TextSecondary,
            maxLines = 1
        )
    }
}
