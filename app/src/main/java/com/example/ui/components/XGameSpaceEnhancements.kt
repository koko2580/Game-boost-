package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.InstalledAppInfo
import com.example.data.TelemetryHistorySample
import com.example.data.XSpacePreset
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// =============================================================================
// #2 DYNAMIC GAME-ADAPTIVE COLOR AURA
// =============================================================================

fun computeAdaptiveAuraColor(
    icon: ImageBitmap?,
    cpuMode: CpuMode
): Color {
    val modeFallback = when (cpuMode) {
        CpuMode.ENERGY_SAVING -> EmeraldBright
        CpuMode.BALANCED -> ElectricCyan
        CpuMode.ACCELERATION -> XGameNeonRed
        CpuMode.MAX_PERFORMANCE -> Color(0xFFFFD54F)
    }
    if (icon == null) return modeFallback

    val sampled = runCatching {
        val bmp = icon.asAndroidBitmap()
        if (bmp.width <= 0 || bmp.height <= 0) return@runCatching null
        val stepX = (bmp.width / 8).coerceAtLeast(1)
        val stepY = (bmp.height / 8).coerceAtLeast(1)
        val hsv = FloatArray(3)
        var bestScore = -1f
        var bestHue = 0f
        var bestSat = 0.8f
        var y = stepY
        while (y < bmp.height - stepY) {
            var x = stepX
            while (x < bmp.width - stepX) {
                val px = bmp.getPixel(x, y)
                val alpha = (px ushr 24) and 0xFF
                if (alpha > 160) {
                    AndroidColor.colorToHSV(px, hsv)
                    val sat = hsv[1]
                    val value = hsv[2]
                    if (sat > 0.25f && value in 0.20f..1.0f) {
                        val score = sat * 1.4f + value * 0.6f
                        if (score > bestScore) {
                            bestScore = score
                            bestHue = hsv[0]
                            bestSat = sat
                        }
                    }
                }
                x += stepX
            }
            y += stepY
        }
        if (bestScore > 0f) {
            val boosted = AndroidColor.HSVToColor(
                floatArrayOf(bestHue, bestSat.coerceIn(0.68f, 0.96f), 0.96f)
            )
            Color(boosted)
        } else {
            null
        }
    }.getOrNull() ?: return modeFallback

    // Blend 68% game color + 32% CPU mode aura so mode shifts stay unmistakable
    return Color(
        red = sampled.red * 0.68f + modeFallback.red * 0.32f,
        green = sampled.green * 0.68f + modeFallback.green * 0.32f,
        blue = sampled.blue * 0.68f + modeFallback.blue * 0.32f,
        alpha = 1f
    )
}

@Composable
fun rememberXGameAdaptiveAura(
    selectedGameIcon: ImageBitmap?,
    cpuMode: CpuMode
): Color {
    val target = remember(selectedGameIcon, cpuMode) {
        computeAdaptiveAuraColor(selectedGameIcon, cpuMode)
    }
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "xgame_adaptive_aura"
    )
    return animated
}

// =============================================================================
// #5 PRESET DETECTION HELPER
// =============================================================================

fun detectActiveXSpacePreset(settings: GameTurboSettings): XSpacePreset? {
    val perfOrMax = settings.cpuMode == CpuMode.ACCELERATION || settings.cpuMode == CpuMode.MAX_PERFORMANCE
    return when {
        settings.systemRefreshLockEnabled &&
            settings.adpfContinuousGuardEnabled &&
            perfOrMax -> XSpacePreset.MAX_120
        perfOrMax &&
            settings.increaseGpuPerformance &&
            settings.notificationMuteMode &&
            settings.reduceTouchLatency &&
            settings.turboXMode -> XSpacePreset.ESPORTS
        settings.cpuMode == CpuMode.ENERGY_SAVING &&
            !settings.increaseGpuPerformance &&
            settings.frameRateTarget <= 60 -> XSpacePreset.COOL
        else -> null
    }
}

// =============================================================================
// #9 CYBER-GLASS DEPTH & MECHA CORNER BRACKETS
// =============================================================================

fun Modifier.mechaCornerBrackets(
    color: Color,
    strokeWidth: Dp = 1.6.dp,
    bracketLength: Dp = 10.dp
): Modifier = drawWithCache {
    val sw = strokeWidth.toPx()
    val len = bracketLength.toPx().coerceAtMost(minOf(size.width, size.height) * 0.35f)
    val w = size.width
    val h = size.height
    val glow = color.copy(alpha = 0.85f)
    val hairlineStroke = 1.dp.toPx()
    val highlightBrush = Brush.horizontalGradient(
        listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent)
    )
    onDrawBehind {
        // Top-left L
        drawLine(glow, Offset(0f, sw * 0.5f), Offset(len, sw * 0.5f), strokeWidth = sw, cap = StrokeCap.Square)
        drawLine(glow, Offset(sw * 0.5f, 0f), Offset(sw * 0.5f, len), strokeWidth = sw, cap = StrokeCap.Square)
        // Top-right L
        drawLine(glow, Offset(w - len, sw * 0.5f), Offset(w, sw * 0.5f), strokeWidth = sw, cap = StrokeCap.Square)
        drawLine(glow, Offset(w - sw * 0.5f, 0f), Offset(w - sw * 0.5f, len), strokeWidth = sw, cap = StrokeCap.Square)
        // Bottom-left L
        drawLine(glow, Offset(0f, h - sw * 0.5f), Offset(len, h - sw * 0.5f), strokeWidth = sw, cap = StrokeCap.Square)
        drawLine(glow, Offset(sw * 0.5f, h - len), Offset(sw * 0.5f, h), strokeWidth = sw, cap = StrokeCap.Square)
        // Bottom-right L
        drawLine(glow, Offset(w - len, h - sw * 0.5f), Offset(w, h - sw * 0.5f), strokeWidth = sw, cap = StrokeCap.Square)
        drawLine(glow, Offset(w - sw * 0.5f, h - len), Offset(w - sw * 0.5f, h), strokeWidth = sw, cap = StrokeCap.Square)

        // Top inner glass highlight hairline
        drawLine(
            brush = highlightBrush,
            start = Offset(len, sw),
            end = Offset(w - len, sw),
            strokeWidth = hairlineStroke
        )
    }
}

@Composable
internal fun XGameCyberBackdropEnhanced(
    auraAccent: Color,
    pulseAlphaProvider: () -> Float,
    enableScanlines: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Static HWUI-cached backdrop (gradient + merged vector grid + optional CRT scanlines).
        // Cached once per (size, auraAccent, enableScanlines) into an offscreen layer so 120Hz frames never redraw lines.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val bgBrush = Brush.verticalGradient(
                        colors = listOf(
                            XGameDeepBlack,
                            Color(
                                red = 0.03f + auraAccent.red * 0.04f,
                                green = 0.03f + auraAccent.green * 0.03f,
                                blue = 0.05f + auraAccent.blue * 0.04f,
                                alpha = 1f
                            ),
                            XGameDeepBlack
                        )
                    )
                    val step = 30.dp.toPx().coerceAtLeast(12f)
                    val vGridPath = Path().apply {
                        var gx = step
                        while (gx < size.width) {
                            moveTo(gx, 0f)
                            lineTo(gx, size.height)
                            gx += step
                        }
                    }
                    val hGridPath = Path().apply {
                        var gy = step
                        while (gy < size.height) {
                            moveTo(0f, gy)
                            lineTo(size.width, gy)
                            gy += step
                        }
                    }
                    val scanPath = if (enableScanlines) {
                        val scanStep = 8.dp.toPx().coerceAtLeast(8f)
                        Path().apply {
                            var sy = 0f
                            while (sy < size.height) {
                                moveTo(0f, sy)
                                lineTo(size.width, sy)
                                sy += scanStep
                            }
                        }
                    } else {
                        null
                    }
                    val vGridColor = auraAccent.copy(alpha = 0.045f)
                    val hGridColor = ElectricCyan.copy(alpha = 0.03f)
                    val scanColor = Color.Black.copy(alpha = 0.14f)
                    val lineStroke = Stroke(width = 1f)
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        drawPath(path = vGridPath, color = vGridColor, style = lineStroke)
                        drawPath(path = hGridPath, color = hGridColor, style = lineStroke)
                        if (scanPath != null) {
                            drawPath(path = scanPath, color = scanColor, style = lineStroke)
                        }
                    }
                }
        )

        // Pulsing ambient plasma + side light rails animated purely via RenderThread GPU layer alpha.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = pulseAlphaProvider() }
                .drawWithCache {
                    val centerOffset = Offset(size.width * 0.5f, size.height * 0.45f)
                    val plasmaRadius = maxOf(size.width, size.height) * 0.55f
                    val plasmaBrush = Brush.radialGradient(
                        colors = listOf(auraAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = centerOffset,
                        radius = plasmaRadius.coerceAtLeast(1f)
                    )
                    val railW = 3.2.dp.toPx()
                    val railTop = size.height * 0.12f
                    val railHeight = size.height * 0.76f
                    val railBrush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, auraAccent.copy(alpha = 0.72f), Color.Transparent),
                        startY = railTop,
                        endY = railTop + railHeight
                    )
                    onDrawBehind {
                        drawCircle(
                            brush = plasmaBrush,
                            radius = plasmaRadius,
                            center = centerOffset
                        )
                        drawRect(
                            brush = railBrush,
                            topLeft = Offset(0f, railTop),
                            size = Size(railW, railHeight)
                        )
                        drawRect(
                            brush = railBrush,
                            topLeft = Offset(size.width - railW, railTop),
                            size = Size(railW, railHeight)
                        )
                    }
                }
        )
    }
}

// =============================================================================
// #4 LIVE FPS SPARKLINE & CYBER COOLING FAN DIAL
// =============================================================================

@Composable
internal fun XGameFpsSparklineChart(
    history: List<TelemetryHistorySample>,
    currentFps: Int,
    targetFps: Int,
    accent: Color,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val samples = remember(history, currentFps) {
        val raw = history.takeLast(18).map { it.actualFps.coerceIn(15, 144) }
        when {
            raw.size >= 4 -> raw
            raw.isEmpty() -> List(8) { currentFps.coerceIn(15, 144) }
            else -> List(6 - raw.size) { raw.first() } + raw
        }
    }
    val shape = CutCornerShape(6.dp)
    Row(
        modifier = modifier
            .testTag("xgame_fps_sparkline")
            .clip(shape)
            .background(XGameDeepBlack.copy(alpha = 0.75f))
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .padding(horizontal = 6.dp, vertical = if (compact) 1.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (compact) {
            Text(
                text = "FPS $currentFps",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                ),
                color = if (currentFps >= (targetFps * 0.85f).toInt()) EmeraldBright else CyberAmber,
                maxLines = 1
            )
        } else {
            Column(modifier = Modifier.width(50.dp)) {
                Text(
                    text = "FPS WAVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.sp,
                        lineHeight = 8.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = TextMuted,
                    maxLines = 1
                )
                Text(
                    text = "${currentFps}/${targetFps.coerceAtLeast(60)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp
                    ),
                    color = if (currentFps >= (targetFps * 0.85f).toInt()) EmeraldBright else CyberAmber,
                    maxLines = 1
                )
            }
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(if (compact) 13.dp else 22.dp)
        ) {
            val w = size.width
            val h = size.height
            if (w <= 2f || h <= 2f || samples.size < 2) return@Canvas
            val maxV = maxOf(targetFps.toFloat(), 120f)
            val minV = 20f
            val span = (maxV - minV).coerceAtLeast(30f)

            // Target line
            val targetY = h - (((targetFps.toFloat() - minV) / span).coerceIn(0f, 1f) * h)
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 1f
            )

            val strokePath = Path()
            val fillPath = Path()
            val stepX = w / (samples.size - 1).coerceAtLeast(1)
            samples.forEachIndexed { idx, fps ->
                val x = idx * stepX
                val norm = ((fps - minV) / span).coerceIn(0.05f, 0.98f)
                val y = h - norm * h
                if (idx == 0) {
                    strokePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    strokePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
                if (idx == samples.lastIndex) {
                    fillPath.lineTo(x, h)
                    fillPath.close()
                }
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.34f), Color.Transparent)
                )
            )
            drawPath(
                path = strokePath,
                color = accent,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
internal fun XGameCyberCoolingFanDial(
    cpuMode: CpuMode,
    tempCelsius: Float,
    accent: Color,
    animate: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val speedMs = remember(cpuMode, tempCelsius) {
        when {
            tempCelsius >= 41f -> 680
            cpuMode == CpuMode.MAX_PERFORMANCE -> 620
            cpuMode == CpuMode.ACCELERATION -> 950
            cpuMode == CpuMode.BALANCED -> 1600
            else -> 2500
        }
    }
    val rpmLabel = remember(cpuMode, tempCelsius) {
        when {
            tempCelsius >= 41f -> "MAX"
            cpuMode == CpuMode.MAX_PERFORMANCE -> "7200"
            cpuMode == CpuMode.ACCELERATION -> "6200"
            cpuMode == CpuMode.BALANCED -> "4100"
            else -> "2400"
        }
    }
    val rotationState: State<Float>? = if (animate) {
        val infinite = rememberInfiniteTransition(label = "xgame_cooling_fan")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = speedMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "fan_blade_deg"
        )
    } else {
        null
    }

    val dialSize = if (compact) 26.dp else 40.dp
    Column(
        modifier = modifier.testTag("xgame_cooling_fan_dial"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Box(modifier = Modifier.size(dialSize), contentAlignment = Alignment.Center) {
            // Static fan shroud + center hub cached once
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val center = Offset(cx, cy)
                        val radius = (minOf(cx, cy) - 2.dp.toPx()).coerceAtLeast(1f)
                        val ringStroke = Stroke(width = 1.4.dp.toPx())
                        val fillTint = accent.copy(alpha = 0.16f)
                        val ringTint = accent.copy(alpha = 0.72f)
                        onDrawBehind {
                            drawCircle(color = fillTint, radius = radius, center = center)
                            drawCircle(color = ringTint, radius = radius, center = center, style = ringStroke)
                            drawCircle(color = XGameDeepBlack, radius = radius * 0.28f, center = center)
                            drawCircle(color = accent, radius = radius * 0.14f, center = center)
                        }
                    }
            )
            // Fan blades rotated purely on GPU via graphicsLayer { rotationZ = ... } (0 Canvas redraws / 0 recompositions)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = rotationState?.value ?: 24f }
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = (minOf(cx, cy) - 2.dp.toPx()).coerceAtLeast(1f)
                        val strokeW = 2.4.dp.toPx()
                        val bladePoints = Array(6) { i ->
                            val theta = (i * 60.0) * (Math.PI / 180.0)
                            Offset(
                                cx + (radius * 0.76f) * cos(theta).toFloat(),
                                cy + (radius * 0.76f) * sin(theta).toFloat()
                            )
                        }
                        val center = Offset(cx, cy)
                        val whiteBlade = Color.White.copy(alpha = 0.78f)
                        onDrawBehind {
                            for (i in 0 until 6) {
                                drawLine(
                                    color = if (i % 2 == 0) accent else whiteBlade,
                                    start = center,
                                    end = bladePoints[i],
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
            )
        }
        Text(
            text = "$rpmLabel RPM",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 7.5.sp,
                lineHeight = 9.sp
            ),
            color = TextSecondary,
            maxLines = 1
        )
    }
}

// =============================================================================
// #3 ANIMATED REACTOR RING & HOLD-TO-BOOST LAUNCH DOCK
// =============================================================================

@Composable
internal fun XGameReactorRingIcon(
    icon: ImageBitmap?,
    gameTitle: String?,
    auraAccent: Color,
    animate: Boolean,
    holdBoosting: Boolean,
    compactHeight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringRotationState: State<Float>? = if (animate) {
        val infinite = rememberInfiniteTransition(label = "xgame_reactor_ring")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "reactor_cw"
        )
    } else {
        null
    }

    val ringSize = if (compactHeight) 44.dp else 72.dp
    val iconSize = if (compactHeight) 32.dp else 52.dp
    val iconShape = CutCornerShape(if (compactHeight) 8.dp else 12.dp)

    Box(
        modifier = modifier
            .size(ringSize)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Rotating arcs cached in drawWithCache + rotated purely on GPU via graphicsLayer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = ringRotationState?.value ?: 0f }
                .drawWithCache {
                    val stroke = 2.dp.toPx()
                    val pad = stroke * 1.5f
                    val arcSize = Size((size.width - pad * 2f).coerceAtLeast(1f), (size.height - pad * 2f).coerceAtLeast(1f))
                    val tl = Offset(pad, pad)
                    val arcStroke = Stroke(width = stroke, cap = StrokeCap.Round)
                    val primaryArcColor = auraAccent.copy(alpha = 0.85f)
                    val secondaryArcColor = ElectricCyan.copy(alpha = 0.72f)
                    onDrawBehind {
                        drawArc(
                            color = primaryArcColor,
                            startAngle = 0f,
                            sweepAngle = 70f,
                            useCenter = false,
                            topLeft = tl,
                            size = arcSize,
                            style = arcStroke
                        )
                        drawArc(
                            color = secondaryArcColor,
                            startAngle = 120f,
                            sweepAngle = 70f,
                            useCenter = false,
                            topLeft = tl,
                            size = arcSize,
                            style = arcStroke
                        )
                        drawArc(
                            color = primaryArcColor,
                            startAngle = 240f,
                            sweepAngle = 70f,
                            useCenter = false,
                            topLeft = tl,
                            size = arcSize,
                            style = arcStroke
                        )
                    }
                }
        )
        if (holdBoosting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            color = auraAccent.copy(alpha = 0.45f),
                            radius = size.minDimension * 0.49f,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
            )
        }
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(iconShape)
                .background(XGameGraphiteElevated)
                .border(1.8.dp, auraAccent.copy(alpha = 0.92f), iconShape),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = gameTitle ?: "Selected Game",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = "Add Game",
                    tint = auraAccent,
                    modifier = Modifier.size(if (compactHeight) 22.dp else 34.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun XGameReactorLaunchButton(
    hasGame: Boolean,
    auraAccent: Color,
    compactHeight: Boolean,
    onTapLaunch: () -> Unit,
    onHoldBoostAndLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val btnShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 3.dp, bottomStart = 3.dp)
    Box(
        modifier = modifier
            .testTag("xgame_launch_btn")
            .then(if (compactHeight) Modifier.widthIn(min = 110.dp) else Modifier.minimumInteractiveComponentSize())
            .height(if (compactHeight) 32.dp else 40.dp)
            .clip(btnShape)
            .background(
                Brush.horizontalGradient(
                    listOf(auraAccent, auraAccent.copy(alpha = 0.72f), Color(0xFF141826))
                )
            )
            .border(1.3.dp, Color.White.copy(alpha = 0.35f), btnShape)
            .combinedClickable(
                onClick = onTapLaunch,
                onLongClick = { if (hasGame) onHoldBoostAndLaunch() else onTapLaunch() }
            )
            .padding(horizontal = if (compactHeight) 16.dp else 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (!hasGame) Icons.Rounded.Add else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (compactHeight) 16.dp else 18.dp)
            )
            Text(
                text = if (!hasGame) "ADD GAME" else "ENTER GAME",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = Color.White,
                maxLines = 1
            )
            if (hasGame && !compactHeight) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Hold for Boost & Launch",
                    tint = CyberAmber,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// =============================================================================
// #1 3D COVERFLOW / HANGAR GAME CAROUSEL
// =============================================================================

@Composable
internal fun XGameHangar3DCarousel(
    games: List<InstalledAppInfo>,
    selectedPackage: String?,
    auraAccent: Color,
    compactHeight: Boolean,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectGame: (String) -> Unit,
    onLaunchSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (games.isEmpty()) return
    val selectedIdx = remember(games, selectedPackage) {
        games.indexOfFirst { it.packageName == selectedPackage }.coerceAtLeast(0)
    }
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIdx, games.size) {
        if (selectedIdx in games.indices) {
            listState.animateScrollToItem(selectedIdx)
        }
    }

    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    LazyRow(
        state = listState,
        modifier = modifier
            .testTag("xgame_hangar_carousel")
            .fillMaxWidth()
            .pointerInput(games, selectedIdx) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                        if (dragAccumulated > 72f && selectedIdx > 0) {
                            dragAccumulated = 0f
                            onSelectGame(games[selectedIdx - 1].packageName)
                        } else if (dragAccumulated < -72f && selectedIdx < games.lastIndex) {
                            dragAccumulated = 0f
                            onSelectGame(games[selectedIdx + 1].packageName)
                        }
                    }
                )
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(games, key = { _, g -> g.packageName }) { idx, game ->
            val distance = (idx - selectedIdx).coerceIn(-3, 3)
            val active = idx == selectedIdx
            val scale by animateFloatAsState(
                targetValue = when (abs(distance)) {
                    0 -> 1.12f
                    1 -> 0.90f
                    else -> 0.78f
                },
                animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium),
                label = "hangar_scale_${game.packageName}"
            )
            val rotY by animateFloatAsState(
                targetValue = (distance * -18f).coerceIn(-38f, 38f),
                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                label = "hangar_rot_${game.packageName}"
            )
            val itemAlpha by animateFloatAsState(
                targetValue = if (active) 1f else (0.72f - abs(distance) * 0.12f).coerceAtLeast(0.4f),
                animationSpec = tween(180),
                label = "hangar_alpha_${game.packageName}"
            )
            val iconBmp by produceState<ImageBitmap?>(
                initialValue = peekAppIcon(game.packageName),
                key1 = game.packageName
            ) {
                if (value == null) value = loadAppIconAsync(game.packageName)
            }
            val cardShape = CutCornerShape(7.dp)
            val cardSize = if (compactHeight) 28.dp else 36.dp

            Box(
                modifier = Modifier
                    .testTag("xgame_carousel_item_${game.packageName}")
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        rotationY = rotY
                        alpha = itemAlpha
                        cameraDistance = 10f * density
                    }
                    .size(cardSize)
                    .clip(cardShape)
                    .background(if (active) auraAccent.copy(alpha = 0.28f) else XGameGraphiteElevated)
                    .border(
                        width = if (active) 1.8.dp else 1.dp,
                        color = if (active) auraAccent else XGameSteelBorder,
                        shape = cardShape
                    )
                    .clickable {
                        if (active) onLaunchSelected() else onSelectGame(game.packageName)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (iconBmp != null) {
                    Image(
                        bitmap = iconBmp!!,
                        contentDescription = game.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = game.appName,
                        tint = if (active) auraAccent else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
