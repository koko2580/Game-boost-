package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RajdhaniFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val Panel10Crimson = Color(0xFFD90018)
internal val Panel10CrimsonBright = Color(0xFFFF172E)
internal val Panel10CrimsonDark = Color(0xFF7A000C)
internal val Panel10WingBg = Color(0xED050507)
internal val Panel10TileBg = Color(0xFF1F2024)
internal val Panel10TileBorder = Color(0xFF2D2F36)
internal val Panel10HeaderCircle = Color(0xFF202124)
internal val Panel10BeamFill = Color(0xFF2C2E34)
internal val Panel10DividerWhite = Color(0xB8FFFFFF)
internal val Panel10TextWhite = Color(0xFFF5F5F7)
internal val Panel10TextSub = Color(0xFFC8CCD4)

/**
 * Full-screen symmetrical split-chevron dark wing frame matching the
 * Turbo X Panel 1.0 reference screenshot:
 * - Semi-opaque dark left & right wings separated by a wide clear game window
 * - Bold angled chevron rails with double crimson edges and diagonal alternating
 *   red & gunmetal blocks running from top to bottom
 * - Clean horizontal white top divider lines beneath both header rows
 */
@Composable
internal fun TurboXPanel10ChevronBackdrop(
    pulsePhase: Float,
    deployProgress: Float,
    cpuRatio: Float = 0.5f,
    ramRatio: Float = 0.5f,
    cpuPeakRatio: Float = cpuRatio,
    ramPeakRatio: Float = ramRatio,
    cpuPulse: Float = 0f,
    ramPulse: Float = 0f,
    surgeBoost: Float = 0f,
    lowRamMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val d = deployProgress.coerceIn(0f, 1f)
        val slideOffset = (1f - d) * w * 0.24f

        val beamWidth = (w * 0.025f).coerceIn(11.dp.toPx(), 20.dp.toPx())
        val topX = w * 0.305f - slideOffset
        val midX = w * 0.348f - slideOffset
        val midY = h * 0.415f
        val botX = w * 0.202f - slideOffset

        // Single continuous closed wing polygons tracing smoothChevronX (no disjoint addPath cut!)
        val steps = 32
        val leftEdgePad = (-slideOffset - 48f)
        val rightEdgePad = (w + slideOffset + 48f)
        val leftWingPath = Path().apply {
            moveTo(leftEdgePad, -8f)
            for (i in 0..steps) {
                val y = h * i / steps.toFloat()
                val x = smoothChevronX(y, topX, midX, midY, botX, h)
                lineTo(x, y)
            }
            lineTo(leftEdgePad, h + 8f)
            close()
        }
        val rightWingPath = Path().apply {
            moveTo(rightEdgePad, -8f)
            for (i in 0..steps) {
                val y = h * i / steps.toFloat()
                val x = w - smoothChevronX(y, topX, midX, midY, botX, h)
                lineTo(x, y)
            }
            lineTo(rightEdgePad, h + 8f)
            close()
        }

        // Left solid translucent dark obsidian wing body
        drawPath(
            path = leftWingPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Panel10WingBg, Color(0xEC09090D), Color(0xE014060A)),
                startX = 0f,
                endX = midX.coerceAtLeast(1f)
            )
        )
        // Right solid translucent dark obsidian wing body
        drawPath(
            path = rightWingPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xE014060A), Color(0xEC09090D), Panel10WingBg),
                startX = (w - midX).coerceAtLeast(0f),
                endX = w
            )
        )

        // Atmospheric crimson glow pools clipped cleanly inside each wing (never bleeding into center game view)
        val leftGlowAlpha = (0.20f + cpuRatio.coerceIn(0f, 1f) * 0.16f + cpuPulse * 0.12f + surgeBoost * 0.14f).coerceAtMost(0.5f)
        val rightGlowAlpha = (0.20f + ramRatio.coerceIn(0f, 1f) * 0.16f + ramPulse * 0.12f + surgeBoost * 0.14f).coerceAtMost(0.5f)
        clipPath(leftWingPath) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Panel10Crimson.copy(alpha = leftGlowAlpha), Color.Transparent),
                    center = Offset(w * 0.228f - slideOffset, h * 0.34f),
                    radius = h * 0.25f
                ),
                radius = h * 0.25f,
                center = Offset(w * 0.228f - slideOffset, h * 0.34f)
            )
        }
        clipPath(rightWingPath) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Panel10Crimson.copy(alpha = rightGlowAlpha), Color.Transparent),
                    center = Offset(w * 0.772f + slideOffset, h * 0.34f),
                    radius = h * 0.25f
                ),
                radius = h * 0.25f,
                center = Offset(w * 0.772f + slideOffset, h * 0.34f)
            )
        }

        // Left chevron rail = real-time bottom-to-top CPU MHz meter
        drawStripedChevronRail(
            topX = topX,
            midX = midX,
            midY = midY,
            botX = botX,
            h = h,
            beamWidth = beamWidth,
            pulsePhase = pulsePhase,
            levelRatio = cpuRatio,
            peakRatio = cpuPeakRatio,
            deltaEnergy = (cpuPulse * 0.7f + surgeBoost).coerceIn(0f, 1.3f),
            isRamRail = false,
            lowRamMode = lowRamMode,
            isLeft = true
        )
        // Right chevron rail = real-time bottom-to-top RAM % meter
        drawStripedChevronRail(
            topX = w - topX,
            midX = w - midX,
            midY = midY,
            botX = w - botX,
            h = h,
            beamWidth = beamWidth,
            pulsePhase = (pulsePhase + 0.35f) % 1f,
            levelRatio = ramRatio,
            peakRatio = ramPeakRatio,
            deltaEnergy = (ramPulse * 0.7f + surgeBoost).coerceIn(0f, 1.3f),
            isRamRail = true,
            lowRamMode = lowRamMode,
            isLeft = false
        )
    }
}

private fun lerpChevronX(y: Float, topX: Float, midX: Float, midY: Float, botX: Float, h: Float): Float {
    return if (y <= midY) {
        val t = (y / midY.coerceAtLeast(1f)).coerceIn(0f, 1f)
        topX + (midX - topX) * t
    } else {
        val t = ((y - midY) / (h - midY).coerceAtLeast(1f)).coerceIn(0f, 1f)
        midX + (botX - midX) * t
    }
}

private fun buildChevronCurve(
    topX: Float,
    topY: Float,
    midX: Float,
    midY: Float,
    botX: Float,
    botY: Float,
    cornerR: Float,
    isLeft: Boolean
): Path = Path().apply {
    val upperY = (midY - cornerR).coerceAtLeast(topY + 4f)
    val lowerY = (midY + cornerR).coerceAtMost(botY - 4f)
    val upperT = (upperY / midY.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val lowerT = ((lowerY - midY) / (botY - midY).coerceAtLeast(1f)).coerceIn(0f, 1f)
    val upperX = topX + (midX - topX) * upperT
    val lowerX = midX + (botX - midX) * lowerT
    moveTo(topX, topY)
    lineTo(upperX, upperY)
    quadraticTo(midX + if (isLeft) 2f else -2f, midY, lowerX, lowerY)
    lineTo(botX, botY)
}

private fun DrawScope.drawStripedChevronRail(
    topX: Float,
    midX: Float,
    midY: Float,
    botX: Float,
    h: Float,
    beamWidth: Float,
    pulsePhase: Float,
    levelRatio: Float,
    peakRatio: Float,
    deltaEnergy: Float,
    isRamRail: Boolean,
    lowRamMode: Boolean,
    isLeft: Boolean
) {
    val half = beamWidth * 0.5f
    val sign = if (isLeft) 1f else -1f
    val clampedLevel = levelRatio.coerceIn(0.06f, 1f)
    val clampedPeak = peakRatio.coerceIn(clampedLevel, 1f)

    // Build filled thick chevron rail strip polygon
    val railPath = Path().apply {
        val steps = 28
        for (i in 0..steps) {
            val y = h * i / steps.toFloat()
            val x = smoothChevronX(y, topX, midX, midY, botX, h)
            if (i == 0) moveTo(x - half * sign, y) else lineTo(x - half * sign, y)
        }
        for (i in steps downTo 0) {
            val y = h * i / steps.toFloat()
            val x = smoothChevronX(y, topX, midX, midY, botX, h)
            lineTo(x + half * sign, y)
        }
        close()
    }

    // Dark gunmetal inner track backing
    drawPath(railPath, color = Color(0xFF17181E))

    // 16 real-time bottom-to-top animated equalizer blocks along the chevron rail
    val segCount = 16
    val segH = h / segCount
    val activePos = clampedLevel * segCount
    val scanIndex = if (lowRamMode) -1f else pulsePhase * (activePos.coerceAtLeast(2f))
    val peakIdx = ((clampedPeak * segCount).toInt() - 1).coerceIn(0, segCount - 1)
    val liveTipIdx = (activePos.toInt() - 1).coerceIn(0, segCount - 1)

    for (bottomIdx in 0 until segCount) {
        // bottomIdx = 0 at screen bottom -> segCount - 1 at screen top
        val topIdx = (segCount - 1) - bottomIdx
        val y0 = topIdx * segH + segH * 0.14f
        val y1 = (topIdx + 1) * segH - segH * 0.16f
        val yMid = (y0 + y1) * 0.5f
        val x0 = smoothChevronX(y0, topX, midX, midY, botX, h)
        val x1 = smoothChevronX(y1, topX, midX, midY, botX, h)

        val segFill = (activePos - bottomIdx).coerceIn(0f, 1f)
        val wave = if (lowRamMode) 0f else (sin((pulsePhase * 2f * PI) - bottomIdx * 0.52).toFloat() * 0.5f + 0.5f)
        val scanGlow = if (scanIndex >= 0f && segFill > 0.05f) {
            (1f - kotlin.math.abs(scanIndex - bottomIdx) / 2.2f).coerceIn(0f, 1f)
        } else 0f

        val segPath = Path().apply {
            moveTo(x0 - half * 0.74f * sign, y0)
            lineTo(x0 + half * 0.74f * sign, y0)
            lineTo(x1 + half * 0.74f * sign, y1)
            lineTo(x1 - half * 0.74f * sign, y1)
            close()
        }

        if (segFill > 0.02f) {
            val baseColor = if (isRamRail) {
                when {
                    clampedLevel >= 0.78f -> lerp(Panel10CrimsonBright, Color(0xFFFF2DA8), 0.35f + (bottomIdx.toFloat() / segCount) * 0.25f)
                    clampedLevel >= 0.52f -> lerp(Panel10Crimson, Color(0xFFFF9A2E), (bottomIdx.toFloat() / segCount) * 0.55f)
                    else -> lerp(Color(0xFF15C8B8), Panel10CrimsonBright, (bottomIdx.toFloat() / segCount) * 0.55f)
                }
            } else {
                when {
                    bottomIdx >= 12 -> lerp(Panel10CrimsonBright, Color(0xFFFFB24D), 0.42f + deltaEnergy * 0.30f)
                    bottomIdx >= 7 -> lerp(Panel10Crimson, Panel10CrimsonBright, 0.55f + wave * 0.35f)
                    else -> lerp(Color(0xFF9E0014), Panel10CrimsonBright, 0.35f + wave * 0.30f)
                }
            }
            val glowingColor = lerp(
                baseColor,
                Color(0xFFFFECEF),
                (scanGlow * 0.48f + deltaEnergy * 0.36f + if (bottomIdx == liveTipIdx) 0.26f else 0f).coerceIn(0f, 0.85f)
            )

            // Soft outer neon bloom behind active blocks
            drawLine(
                color = baseColor.copy(alpha = (0.30f + wave * 0.16f + deltaEnergy * 0.24f) * segFill),
                start = Offset(x0, y0),
                end = Offset(x1, y1),
                strokeWidth = beamWidth * 1.15f,
                cap = StrokeCap.Round
            )
            drawPath(
                path = segPath,
                color = glowingColor.copy(alpha = (0.64f + segFill * 0.36f).coerceIn(0f, 1f))
            )

            // Radiant halo & crisp white-hot leading cap at live CPU/RAM height
            if (bottomIdx == liveTipIdx) {
                val tipX = smoothChevronX(yMid, topX, midX, midY, botX, h)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFE5EA).copy(alpha = (0.72f + deltaEnergy * 0.25f).coerceAtMost(1f)),
                            baseColor.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        center = Offset(tipX, yMid),
                        radius = beamWidth * 1.9f
                    ),
                    radius = beamWidth * 1.9f,
                    center = Offset(tipX, yMid)
                )
            }
        } else if (bottomIdx == peakIdx && clampedPeak > clampedLevel + 0.04f) {
            // Peak-hold marker tick showing recent high MHz / RAM spike gracefully dropping
            drawPath(
                path = segPath,
                color = lerp(Panel10CrimsonBright, Color(0xFFFFE1E6), 0.55f).copy(alpha = 0.78f)
            )
        } else {
            // Unlit recessed gunmetal segment slot
            drawPath(
                path = segPath,
                color = Color(0xFF2E3138).copy(alpha = 0.76f)
            )
        }
    }

    // Outer & inner crisp crimson border strokes along the chevron rail
    val innerStrokePath = Path().apply {
        val steps = 28
        for (i in 0..steps) {
            val y = h * i / steps.toFloat()
            val x = smoothChevronX(y, topX, midX, midY, botX, h) + half * sign
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    val outerStrokePath = Path().apply {
        val steps = 28
        for (i in 0..steps) {
            val y = h * i / steps.toFloat()
            val x = smoothChevronX(y, topX, midX, midY, botX, h) - half * sign
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    // Live active border trace rising bottom-to-top to the exact CPU / RAM fill level
    val activeBottomY = h * (1f - clampedLevel)
    val activeInnerStroke = Path().apply {
        val steps = 20
        for (i in 0..steps) {
            val y = h - (h - activeBottomY) * (i / steps.toFloat())
            val x = smoothChevronX(y, topX, midX, midY, botX, h) + half * sign
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }

    val borderGlow = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val borderCore = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(innerStrokePath, color = Panel10Crimson.copy(alpha = 0.42f), style = borderCore)
    drawPath(outerStrokePath, color = Panel10Crimson.copy(alpha = 0.65f), style = borderCore)
    drawPath(activeInnerStroke, color = Panel10CrimsonBright.copy(alpha = (0.38f + deltaEnergy * 0.30f).coerceAtMost(0.9f)), style = borderGlow)
    drawPath(activeInnerStroke, color = lerp(Panel10CrimsonBright, Color(0xFFFFD8DE), (deltaEnergy * 0.45f).coerceIn(0f, 0.7f)), style = borderCore)
}

private fun smoothChevronX(y: Float, topX: Float, midX: Float, midY: Float, botX: Float, h: Float): Float {
    val blend = (h * 0.055f).coerceAtLeast(12f)
    if (y < midY - blend) {
        return topX + (midX - topX) * (y / midY.coerceAtLeast(1f))
    }
    if (y > midY + blend) {
        return midX + (botX - midX) * ((y - midY) / (h - midY).coerceAtLeast(1f))
    }
    val p0x = topX + (midX - topX) * ((midY - blend) / midY.coerceAtLeast(1f))
    val p2x = midX + (botX - midX) * (blend / (h - midY).coerceAtLeast(1f))
    val t = ((y - (midY - blend)) / (2f * blend)).coerceIn(0f, 1f)
    val omt = 1f - t
    return omt * omt * p0x + 2f * omt * t * midX + t * t * p2x
}

/**
 * 3D-perspective concentric red glowing vortex ring gauge with metallic wing crest
 * labeled CPU or RAM, faithfully recreating the screenshot centerpiece telemetry.
 */
@Composable
internal fun TurboXPanel10VortexGauge(
    valueText: String,
    unitText: String?,
    labelText: String,
    fillRatio: Float,
    rotationPhase: Float,
    surgeBoost: Float,
    testTag: String,
    deltaFlash: Float = 0f,
    lowRamMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val clampedFill = fillRatio.coerceIn(0.08f, 1f)
    val energy = (surgeBoost + deltaFlash * 0.65f).coerceIn(0f, 1.3f)
    Column(
        modifier = modifier.testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Real-time animated semicircular arc gauge framing the MHz / RAM readout (clip-free headroom)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .graphicsLayer {
                    val pop = 1f + energy * 0.055f
                    scaleX = pop
                    scaleY = pop
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.62f
                val radius = (minOf(size.width * 0.39f, size.height * 0.44f)).coerceAtLeast(20.dp.toPx())
                val startDeg = 160f
                val totalSweep = 220f
                val activeSweep = totalSweep * clampedFill
                val pulseWave = if (lowRamMode) 0.5f else (sin(rotationPhase * 2f * PI).toFloat() * 0.5f + 0.5f)
                val arcAccent = lerp(Panel10CrimsonBright, Color(0xFFFFA857), ((clampedFill - 0.55f) / 0.45f).coerceIn(0f, 0.55f) + energy * 0.25f)

                // Soft breathing halo right behind the live MHz / RAM digits
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            arcAccent.copy(alpha = (0.20f + clampedFill * 0.16f + pulseWave * 0.08f + energy * 0.24f).coerceAtMost(0.58f)),
                            Panel10Crimson.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy - 2.dp.toPx()),
                        radius = radius * 1.15f
                    ),
                    radius = radius * 1.15f,
                    center = Offset(cx, cy - 2.dp.toPx())
                )

                // Subtle outer calibration ticks around the arc perimeter
                val tickCount = 11
                val tickOuter = radius + 4.8.dp.toPx()
                val tickInner = radius + 2.2.dp.toPx()
                for (i in 0 until tickCount) {
                    val frac = i.toFloat() / (tickCount - 1)
                    val angleRad = Math.toRadians((startDeg + frac * totalSweep).toDouble())
                    val lit = frac <= clampedFill + 0.02f
                    val cosA = cos(angleRad).toFloat()
                    val sinA = sin(angleRad).toFloat()
                    drawLine(
                        color = if (lit) {
                            arcAccent.copy(alpha = (0.64f + pulseWave * 0.28f + energy * 0.20f).coerceIn(0f, 1f))
                        } else {
                            Color(0x44FFFFFF)
                        },
                        start = Offset(cx + tickInner * cosA, cy + tickInner * sinA),
                        end = Offset(cx + tickOuter * cosA, cy + tickOuter * sinA),
                        strokeWidth = if (i % 5 == 0) 1.7.dp.toPx() else 1.1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Delicate counter-rotating inner radar ring framing the digits
                val innerR = radius * 0.78f
                val innerTopLeft = Offset(cx - innerR, cy - innerR)
                val innerSize = Size(innerR * 2f, innerR * 2f)
                val radarAngle = (-(rotationPhase * 360f) % 360f)
                for (s in 0 until 3) {
                    drawArc(
                        color = Panel10CrimsonBright.copy(alpha = (0.28f + energy * 0.28f).coerceAtMost(0.75f)),
                        startAngle = radarAngle + s * 120f,
                        sweepAngle = 52f,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                val arcTopLeft = Offset(cx - radius, cy - radius)
                val arcSize = Size(radius * 2f, radius * 2f)

                // Dim background rail track
                drawArc(
                    color = Color(0xFF3A1016),
                    startAngle = startDeg,
                    sweepAngle = totalSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Outer glowing bloom arc
                drawArc(
                    color = arcAccent.copy(alpha = (0.30f + pulseWave * 0.16f + energy * 0.30f).coerceAtMost(0.78f)),
                    startAngle = startDeg,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 6.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Core bright live arc sweep
                drawArc(
                    brush = Brush.sweepGradient(
                        colorStops = arrayOf(
                            0.0f to Panel10Crimson,
                            0.45f to Panel10CrimsonBright,
                            0.85f to arcAccent,
                            1.0f to Color(0xFFFFE5E9)
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = startDeg,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )

                // Live endpoint beacon + traveling energy comet along the active arc
                val tipAngleRad = Math.toRadians((startDeg + activeSweep).toDouble())
                val tipOffset = Offset(
                    cx + radius * cos(tipAngleRad).toFloat(),
                    cy + radius * sin(tipAngleRad).toFloat()
                )
                drawCircle(
                    color = arcAccent.copy(alpha = (0.44f + pulseWave * 0.25f + energy * 0.22f).coerceAtMost(0.95f)),
                    radius = (4.8f + pulseWave * 1.8f + energy * 2.8f).dp.toPx(),
                    center = tipOffset
                )
                drawCircle(
                    color = Color(0xFFFFF2F4),
                    radius = 2.2.dp.toPx(),
                    center = tipOffset
                )

                if (!lowRamMode && activeSweep > 16f) {
                    val cometStart = startDeg + ((rotationPhase * totalSweep * 1.4f) % activeSweep)
                    val cometSweep = (28f).coerceAtMost(startDeg + activeSweep - cometStart).coerceAtLeast(8f)
                    drawArc(
                        color = Color(0xFFFFE3E8).copy(alpha = 0.88f),
                        startAngle = cometStart,
                        sweepAngle = cometSweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 25.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 0.4.sp
                    ),
                    color = lerp(Panel10TextWhite, Color(0xFFFFDFE4), (energy * 0.45f).coerceIn(0f, 0.7f)),
                    maxLines = 1,
                    softWrap = false
                )
                if (!unitText.isNullOrBlank()) {
                    Text(
                        text = unitText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            lineHeight = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = lerp(Panel10TextSub, Panel10CrimsonBright, (energy * 0.4f).coerceIn(0f, 0.6f)),
                        maxLines = 1,
                        softWrap = false
                    )
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.38f
                val maxRx = (size.width * 0.46f).coerceAtMost(72.dp.toPx())
                val maxRy = (size.height * 0.28f).coerceAtMost(19.dp.toPx())
                val intensity = (0.72f + 0.36f * clampedFill + energy * 0.42f).coerceIn(0.6f, 1.5f)

                // Soft atmospheric crimson glow pool
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Panel10CrimsonBright.copy(alpha = (0.34f * intensity).coerceAtMost(0.68f)), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = maxRx * 1.18f
                    ),
                    topLeft = Offset(cx - maxRx * 1.18f, cy - maxRy * 1.85f),
                    size = Size(maxRx * 2.36f, maxRy * 3.7f)
                )

                // Concentric tilted tornado / vortex rings driven by live fillRatio & deltaFlash
                val rings = 5
                for (i in 0 until rings) {
                    val f = 1f - i * 0.16f
                    val rx = maxRx * f
                    val ry = maxRy * (0.42f + (1f - f) * 0.45f + f * 0.48f)
                    val ringY = cy + i * 2.3.dp.toPx()
                    val strokeW = (if (i == 0) 3.4f else if (i == 1) 2.2f else 1.2f).dp.toPx()
                    val alpha = ((if (i == 0) 0.96f else 0.85f - i * 0.12f) * (0.78f + clampedFill * 0.26f)).coerceIn(0.25f, 1f)
                    val angleOffset = (rotationPhase * 360f * (1f + clampedFill * 0.4f) + i * 52f) % 360f

                    drawOval(
                        color = Panel10Crimson.copy(alpha = alpha * 0.42f),
                        topLeft = Offset(cx - rx, ringY - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = strokeW * 1.45f)
                    )
                    drawArc(
                        color = if (i % 2 == 0) Panel10CrimsonBright.copy(alpha = alpha) else Panel10Crimson.copy(alpha = alpha),
                        startAngle = angleOffset,
                        sweepAngle = 210f + clampedFill * 95f,
                        useCenter = false,
                        topLeft = Offset(cx - rx, ringY - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                // Bright rising swirl filament accent above center
                val swirlAngle = rotationPhase * 2f * PI.toFloat() * (1f + clampedFill * 0.35f)
                val swirlRx = maxRx * 0.56f
                val swirlRy = maxRy * 0.65f
                drawArc(
                    color = lerp(Panel10CrimsonBright, Color(0xFFFFD8DE), (energy * 0.45f).coerceIn(0f, 0.7f)).copy(alpha = 0.92f),
                    startAngle = (swirlAngle * 57.3f) % 360f,
                    sweepAngle = 120f + clampedFill * 60f,
                    useCenter = false,
                    topLeft = Offset(cx - swirlRx, cy - swirlRy - 4.5.dp.toPx()),
                    size = Size(swirlRx * 2f, swirlRy * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Metallic glowing horizontal wing crest directly under vortex
                val barY = size.height * 0.80f
                val barHalfW = maxRx * 0.88f
                val leftWing = Path().apply {
                    moveTo(cx - barHalfW, barY)
                    lineTo(cx - barHalfW * 0.25f, barY - 2.6.dp.toPx())
                    lineTo(cx - barHalfW * 0.25f, barY + 2.6.dp.toPx())
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(cx + barHalfW, barY)
                    lineTo(cx + barHalfW * 0.25f, barY - 2.6.dp.toPx())
                    lineTo(cx + barHalfW * 0.25f, barY + 2.6.dp.toPx())
                    close()
                }
                drawPath(leftWing, brush = Brush.horizontalGradient(listOf(Color.Transparent, Panel10CrimsonBright, Color(0xFF8B8E98)), cx - barHalfW, cx - barHalfW * 0.22f))
                drawPath(rightWing, brush = Brush.horizontalGradient(listOf(Color(0xFF8B8E98), Panel10CrimsonBright, Color.Transparent), cx + barHalfW * 0.22f, cx + barHalfW))
            }

            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp
                ),
                color = Panel10CrimsonBright,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
            )
        }
    }
}

/**
 * Hexagonal crimson-outlined mode selector pill directly below the CPU / RAM vortices.
 */
@Composable
internal fun TurboXPanel10HexModePill(
    text: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val bevel = 9.dp.toPx()
                val hex = Path().apply {
                    moveTo(bevel, 1.dp.toPx())
                    lineTo(w - bevel, 1.dp.toPx())
                    lineTo(w - 1.dp.toPx(), h * 0.5f)
                    lineTo(w - bevel, h - 1.dp.toPx())
                    lineTo(bevel, h - 1.dp.toPx())
                    lineTo(1.dp.toPx(), h * 0.5f)
                    close()
                }
                drawPath(
                    hex,
                    color = if (active) Color(0xD945060C) else Color(0xD91A0609)
                )
                drawPath(
                    hex,
                    brush = Brush.horizontalGradient(
                        listOf(Panel10CrimsonDark, Panel10CrimsonBright, Panel10CrimsonDark)
                    ),
                    style = Stroke(width = if (active) 1.7.dp.toPx() else 1.2.dp.toPx(), join = StrokeJoin.Round)
                )
                // Bright top-center and bottom-center diamond sheen accents
                drawLine(
                    color = Panel10CrimsonBright,
                    start = Offset(w * 0.30f, 1.dp.toPx()),
                    end = Offset(w * 0.70f, 1.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = Panel10TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Select $text",
            tint = Panel10TextWhite,
            modifier = Modifier
                .padding(top = 0.dp)
                .size(13.dp)
        )
    }
}

/**
 * Tapered diagonal white stacked-bar equalizer slider for Brightness (left) & Volume (right).
 */
@Composable
internal fun TurboXPanel10VerticalEqualizer(
    value: Float,
    isLeftBrightness: Boolean,
    testTag: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0.05f, 1f)
    Box(
        modifier = modifier
            .clipToBounds()
            .testTag(testTag)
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
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalBars = 18
            val iconReserve = 16.dp.toPx()
            val usableH = (size.height - 4.dp.toPx()).coerceAtLeast(36f)
            val gap = 2.dp.toPx()
            val barH = ((usableH - gap * (totalBars - 1)) / totalBars).coerceAtLeast(1.8.dp.toPx())
            val filledCount = (clamped * totalBars).toInt().coerceIn(1, totalBars)

            for (i in 0 until totalBars) {
                // i=0 bottom narrowest bar -> i=totalBars-1 top widest bar
                val level = i.toFloat() / (totalBars - 1).toFloat()
                val y = size.height - barH - i * (barH + gap)
                val barStartPad = if (isLeftBrightness) iconReserve else 0f
                val maxBarW = (size.width - iconReserve).coerceAtLeast(18f)
                val barW = maxBarW * (0.34f + 0.66f * level)
                val x = if (isLeftBrightness) barStartPad else (size.width - iconReserve - barW)
                val isFilled = i < filledCount
                drawRoundRect(
                    color = if (isFilled) Color.White else Color(0x664C5058),
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(1.dp.toPx())
                )
            }
        }
        Icon(
            imageVector = if (isLeftBrightness) Icons.Rounded.WbSunny else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = if (isLeftBrightness) "Brightness" else "Volume",
            tint = Color.White,
            modifier = Modifier
                .align(if (isLeftBrightness) Alignment.BottomStart else Alignment.BottomEnd)
                .padding(bottom = 0.dp)
                .size(13.dp)
        )
    }
}

/**
 * Header circular quick-action icon button (Home, Settings, Games, Power).
 */
@Composable
internal fun TurboXPanel10HeaderIconCircle(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    sizeDp: Dp = 36.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(sizeDp)
            .clip(CircleShape)
            .background(Panel10HeaderCircle)
            .border(0.7.dp, Color.White.copy(alpha = 0.08f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(sizeDp * 0.56f)
        )
    }
}

/**
 * Right-top quick app circular badges matching the screenshot:
 * Chrome, X, Facebook, YouTube — wired to real app intents / web fallbacks.
 */
@Composable
internal fun TurboXPanel10QuickAppRow(
    iconSize: Dp,
    onQuickApp: (List<String>, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chrome multi-color circle
        Box(
            modifier = Modifier
                .testTag("panel10_app_chrome")
                .size(iconSize)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onQuickApp(listOf("com.android.chrome"), "https://www.google.com") },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(1.5.dp)) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawArc(Color(0xFFEA4335), -150f, 120f, true)
                drawArc(Color(0xFFFBBC05), -30f, 120f, true)
                drawArc(Color(0xFF34A853), 90f, 120f, true)
                drawCircle(Color.White, radius = r * 0.48f, center = c)
                drawCircle(Color(0xFF1A73E8), radius = r * 0.38f, center = c)
            }
        }

        // X (Twitter) crisp white glyph
        Box(
            modifier = Modifier
                .testTag("panel10_app_x")
                .size(iconSize)
                .clip(CircleShape)
                .background(Color.Transparent)
                .clickable { onQuickApp(listOf("com.twitter.android"), "https://x.com") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "𝕏",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Facebook blue circle
        Box(
            modifier = Modifier
                .testTag("panel10_app_facebook")
                .size(iconSize)
                .clip(CircleShape)
                .background(Color(0xFF1877F2))
                .clickable { onQuickApp(listOf("com.facebook.katana"), "https://m.facebook.com") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "f",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        // YouTube red circle
        Box(
            modifier = Modifier
                .testTag("panel10_app_youtube")
                .size(iconSize)
                .clip(CircleShape)
                .background(Color(0xFFFF0000))
                .clickable { onQuickApp(listOf("com.google.android.youtube"), "https://m.youtube.com") },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(iconSize * 0.62f)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.04f, h * 0.16f),
                    size = Size(w * 0.92f, h * 0.68f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                val tri = Path().apply {
                    moveTo(w * 0.42f, h * 0.34f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.42f, h * 0.66f)
                    close()
                }
                drawPath(tri, Color(0xFFFF0000))
            }
        }
    }
}

/**
 * Left vertical wide rounded card with optional 3-dot settings icon & label below.
 */
@Composable
internal fun TurboXPanel10LeftToolCard(
    label: String,
    icon: ImageVector,
    active: Boolean,
    testTag: String,
    badgeText: String? = null,
    showOverflowDots: Boolean = false,
    onOverflowClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) Panel10Crimson else Panel10TileBg,
        animationSpec = tween(160),
        label = "p10_left_$testTag"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
            .testTag(testTag)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
                .border(0.7.dp, if (active) Panel10CrimsonBright else Panel10TileBorder, RoundedCornerShape(8.dp))
        ) {
            if (badgeText != null) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier
                        .size(21.dp)
                        .align(Alignment.Center)
                )
            }
            if (showOverflowDots) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .minimumInteractiveComponentSize()
                        .clickable { (onOverflowClick ?: onClick)() }
                        .padding(3.dp)
                        .testTag("${testTag}_more")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "$label options",
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.8.sp, lineHeight = 10.sp),
            color = Panel10TextWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
        )
    }
}

/**
 * Right 2-column square rounded tile with label directly beneath (matching screenshot).
 */
@Composable
internal fun TurboXPanel10RightGridTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    testTag: String,
    badgeNumber: String? = null,
    badgeUnit: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) Panel10Crimson else Panel10TileBg,
        animationSpec = tween(160),
        label = "p10_right_$testTag"
    )
    Column(
        modifier = modifier
            .testTag(testTag)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
                .border(0.7.dp, if (active) Panel10CrimsonBright else Panel10TileBorder, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (badgeNumber != null) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = badgeNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 15.sp
                        ),
                        color = Color.White
                    )
                    if (!badgeUnit.isNullOrBlank()) {
                        Text(
                            text = badgeUnit,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 10.sp),
            color = Panel10TextWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
