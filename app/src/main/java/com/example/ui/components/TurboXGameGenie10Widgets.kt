package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.ui.theme.RajdhaniFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

internal val GenieObsidian = Color(0xF2060609)
internal val GenieCrownFill = Color(0xEA0D0B10)
internal val GenieCrimson = Color(0xFFD61930)
internal val GenieCrimsonBright = Color(0xFFFF2442)
internal val GenieCrimsonDeep = Color(0xFF6B0B17)
internal val GenieRailFill = Color(0xFF28070C)
internal val GenieRailTick = Color(0xFF9C1627)
internal val GenieFlareMagenta = Color(0xFFE022D0)
internal val GenieFlarePurple = Color(0xFF7B2BFF)
internal val GenieBatteryGreen = Color(0xFF28DC4C)
internal val GenieRingStroke = Color(0xC4DDE3F0)
internal val GenieIconWhite = Color(0xFFF3F6FC)

/**
 * Top-center bright crimson trapezoidal collapse tab with thin white chevron.
 */
@Composable
internal fun GenieTopCollapseTab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("overlay_hide_btn")
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(
            modifier = Modifier
                .width(104.dp)
                .height(22.dp)
        ) {
            val w = size.width
            val h = size.height
            val tabPath = Path().apply {
                moveTo(w * 0.14f, h * 0.08f)
                lineTo(w * 0.86f, h * 0.08f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                tabPath,
                brush = Brush.verticalGradient(
                    listOf(GenieCrimsonBright, GenieCrimson, Color(0xFF8C0D1D))
                )
            )
            drawLine(
                color = Color(0xFFFF7A8C),
                start = Offset(w * 0.16f, h * 0.12f),
                end = Offset(w * 0.84f, h * 0.12f),
                strokeWidth = 1.dp.toPx()
            )
            val chev = Path().apply {
                moveTo(w * 0.43f, h * 0.42f)
                lineTo(w * 0.50f, h * 0.72f)
                lineTo(w * 0.57f, h * 0.42f)
            }
            drawPath(
                chev,
                color = Color.White,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Upper raised trapezoidal crown console with pill toggle (Tools / Info) and
 * 4 strictly circular ROG mode rings (X-Mode, Performance, Eco, Balanced).
 */
@Composable
internal fun GenieUpperCrownBar(
    activeCpuMode: CpuMode,
    infoDrawerOpen: Boolean,
    voiceDrawerOpen: Boolean,
    onSelectToolsTab: () -> Unit,
    onToggleInfoTab: () -> Unit,
    onSelectCpuMode: (CpuMode) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ringSize = if (compact) 32.dp else 36.dp
    Box(
        modifier = modifier
            .height(if (compact) 46.dp else 52.dp)
            .testTag("genie_upper_crown")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val slope = w * 0.065f
            val crownPath = Path().apply {
                moveTo(slope, h * 0.08f)
                lineTo(w - slope, h * 0.08f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(crownPath, color = GenieCrownFill)
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, GenieCrimsonBright.copy(alpha = 0.55f), Color.Transparent)
                ),
                start = Offset(slope * 1.4f, h * 0.14f),
                end = Offset(w - slope * 1.4f, h * 0.14f),
                strokeWidth = 2.dp.toPx()
            )
            drawPath(
                Path().apply {
                    moveTo(0f, h)
                    lineTo(slope, h * 0.08f)
                    lineTo(w - slope, h * 0.08f)
                    lineTo(w, h)
                },
                color = GenieCrimson,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 16.dp else 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp, Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xCC1E090D))
                    .border(1.dp, GenieCrimson.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val toolsActive = !infoDrawerOpen && !voiceDrawerOpen
                Box(
                    modifier = Modifier
                        .testTag("genie_crown_tools_btn")
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (toolsActive) GenieCrimson else Color.Transparent)
                        .clickable { onSelectToolsTab() }
                        .padding(horizontal = if (compact) 9.dp else 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = "Tools deck",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .testTag("genie_crown_info_btn")
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (infoDrawerOpen) GenieCrimson else Color.Transparent)
                        .clickable { onToggleInfoTab() }
                        .padding(horizontal = if (compact) 9.dp else 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Quick control and live info",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            GenieModeRingButton(
                selected = activeCpuMode == CpuMode.MAX_PERFORMANCE,
                size = ringSize,
                contentDescription = "X-Mode Max Performance",
                testTag = "overlay_cpu_MAX_PERFORMANCE",
                isXModeGlyph = true,
                icon = Icons.Rounded.Close,
                onClick = { onSelectCpuMode(CpuMode.MAX_PERFORMANCE) }
            )
            GenieModeRingButton(
                selected = activeCpuMode == CpuMode.ACCELERATION,
                size = ringSize,
                contentDescription = "Dynamic Performance Mode",
                testTag = "overlay_cpu_ACCELERATION",
                isXModeGlyph = false,
                icon = Icons.Rounded.Speed,
                onClick = { onSelectCpuMode(CpuMode.ACCELERATION) }
            )
            GenieModeRingButton(
                selected = activeCpuMode == CpuMode.ENERGY_SAVING,
                size = ringSize,
                contentDescription = "Ultra Durable Battery Save",
                testTag = "overlay_cpu_ENERGY_SAVING",
                isXModeGlyph = false,
                icon = Icons.Rounded.Eco,
                onClick = { onSelectCpuMode(CpuMode.ENERGY_SAVING) }
            )
            GenieModeRingButton(
                selected = activeCpuMode == CpuMode.BALANCED,
                size = ringSize,
                contentDescription = "Balanced Custom Mode",
                testTag = "overlay_cpu_BALANCED",
                isXModeGlyph = false,
                icon = Icons.Rounded.ManageAccounts,
                onClick = { onSelectCpuMode(CpuMode.BALANCED) }
            )
        }
    }
}

@Composable
private fun GenieModeRingButton(
    selected: Boolean,
    size: Dp,
    contentDescription: String,
    testTag: String,
    isXModeGlyph: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .requiredSize(size)
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(
                if (selected) Brush.radialGradient(listOf(GenieCrimson.copy(alpha = 0.58f), Color(0xCC24060B)))
                else Brush.radialGradient(listOf(Color(0x9920232D), Color(0xCC0D0E14)))
            )
            .border(
                width = if (selected) 1.6.dp else 1.dp,
                color = if (selected) GenieCrimsonBright else GenieRingStroke,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isXModeGlyph) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = this.size.width
                val h = this.size.height
                val strokeColor = if (selected) Color.White else GenieIconWhite
                drawLine(strokeColor, Offset(w * 0.14f, h * 0.12f), Offset(w * 0.86f, h * 0.88f), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFF0B0A0F), Offset(w * 0.24f, h * 0.14f), Offset(w * 0.76f, h * 0.86f), strokeWidth = 0.9.dp.toPx())
                drawLine(strokeColor, Offset(w * 0.86f, h * 0.12f), Offset(w * 0.14f, h * 0.88f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) Color.White else GenieIconWhite,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * Full-width lower ROG Game Genie trapezoid chassis Canvas featuring:
 *  - Video-matched crimson laser wireframe contour draw-in animation
 *  - Real-time animated bottom-to-top CPU MHz (left) & RAM % (right) diagonal wing meters
 *  - Neon crimson-to-magenta-to-purple corner flares behind CPU / GPU badges
 *  - Subtle crimson halftone dot-matrix backdrop inside the center core column
 */
@Composable
internal fun GenieChassisCanvas(
    wireframeProgress: Float,
    fillAlpha: Float,
    flareProgress: Float,
    pulsePhase: Float,
    boostSurge: Float,
    cpuRatio: Float = 0.5f,
    ramRatio: Float = 0.5f,
    cpuPulse: Float = 0f,
    ramPulse: Float = 0f,
    lowRamMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 4f || h <= 4f) return@Canvas

        val shoulderTop = h * 0.08f
        val leftShoulderX = w * 0.095f
        val rightShoulderX = w * 0.905f
        val leftMidX = w * 0.01f
        val rightMidX = w * 0.99f
        val cornerApexY = h * 0.82f
        val bottomInsetX = w * 0.042f

        val chassisPath = Path().apply {
            moveTo(bottomInsetX, h)
            lineTo(leftMidX, cornerApexY)
            lineTo(leftShoulderX, shoulderTop)
            lineTo(w * 0.36f, shoulderTop)
            quadraticTo(w * 0.50f, -h * 0.04f, w * 0.64f, shoulderTop)
            lineTo(rightShoulderX, shoulderTop)
            lineTo(rightMidX, cornerApexY)
            lineTo(w - bottomInsetX, h)
            close()
        }

        if (fillAlpha > 0.01f) {
            drawPath(
                chassisPath,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xDA0E0C12).copy(alpha = 0.88f * fillAlpha),
                        0.28f to GenieObsidian.copy(alpha = 0.94f * fillAlpha),
                        1.0f to Color(0xFA040406).copy(alpha = 0.98f * fillAlpha)
                    )
                )
            )

            // Center core dot-matrix halftone glow behind GAME GENIE
            val cx = w * 0.50f
            val cy = h * 0.54f
            val cols = 15
            val rows = 6
            val stepX = w * 0.016f
            val stepY = h * 0.072f
            for (r in -rows..rows) {
                for (c in -cols..cols) {
                    val nx = c / cols.toFloat()
                    val ny = r / rows.toFloat()
                    val dist = abs(nx) * 0.82f + abs(ny) * 0.95f
                    if (dist < 1.0f) {
                        val dotAlpha = (1f - dist) * (0.28f + boostSurge * 0.35f) * fillAlpha
                        drawCircle(
                            color = GenieCrimsonBright.copy(alpha = dotAlpha.coerceIn(0f, 0.7f)),
                            radius = (1.15f + (1f - dist) * 0.85f).dp.toPx(),
                            center = Offset(cx + c * stepX, cy + r * stepY)
                        )
                    }
                }
            }

            // Real-time animated full-length diagonal outer rail meters (left = CPU MHz, right = RAM %)
            val railW = w * 0.028f
            val leftRailOuter = Path().apply {
                moveTo(bottomInsetX, h)
                lineTo(leftMidX, cornerApexY)
                lineTo(leftShoulderX, shoulderTop)
                lineTo(leftShoulderX + railW, shoulderTop)
                lineTo(leftMidX + railW * 1.15f, cornerApexY)
                lineTo(bottomInsetX + railW * 1.1f, h)
                close()
            }
            drawPath(leftRailOuter, GenieRailFill.copy(alpha = 0.96f * fillAlpha))

            val rightRailOuter = Path().apply {
                moveTo(w - bottomInsetX, h)
                lineTo(rightMidX, cornerApexY)
                lineTo(rightShoulderX, shoulderTop)
                lineTo(rightShoulderX - railW, shoulderTop)
                lineTo(rightMidX - railW * 1.15f, cornerApexY)
                lineTo(w - bottomInsetX - railW * 1.1f, h)
                close()
            }
            drawPath(rightRailOuter, GenieRailFill.copy(alpha = 0.96f * fillAlpha))

            val tickCount = 10
            val cpuClamped = cpuRatio.coerceIn(0f, 1f)
            val ramClamped = ramRatio.coerceIn(0f, 1f)
            val sweepPos = if (lowRamMode) -1f else pulsePhase
            val cpuEnergy = (boostSurge + cpuPulse * 0.65f).coerceIn(0f, 1.2f)
            val ramEnergy = (boostSurge + ramPulse * 0.65f).coerceIn(0f, 1.2f)
            val cpuLeadingIdx = (cpuClamped * (tickCount - 1)).coerceIn(0f, (tickCount - 1).toFloat())
            val ramLeadingIdx = (ramClamped * (tickCount - 1)).coerceIn(0f, (tickCount - 1).toFloat())

            // Full rail point interpolation covering both lower corner and main diagonal flank
            fun railY(t: Float): Float = if (t < 0.16f) {
                val u = t / 0.16f
                h + (cornerApexY - h) * u
            } else {
                val u = (t - 0.16f) / 0.84f
                cornerApexY + (shoulderTop - cornerApexY) * u
            }
            fun leftRailX(t: Float): Float = if (t < 0.16f) {
                val u = t / 0.16f
                bottomInsetX + (leftMidX - bottomInsetX) * u
            } else {
                val u = (t - 0.16f) / 0.84f
                leftMidX + (leftShoulderX - leftMidX) * u
            }
            fun rightRailX(t: Float): Float = if (t < 0.16f) {
                val u = t / 0.16f
                (w - bottomInsetX) + (rightMidX - (w - bottomInsetX)) * u
            } else {
                val u = (t - 0.16f) / 0.84f
                rightMidX + (rightShoulderX - rightMidX) * u
            }

            val inactiveBorder = Stroke(width = 0.7.dp.toPx())
            for (i in 0 until tickCount) {
                val t0 = 0.03f + (i.toFloat() / tickCount) * 0.92f
                val t1 = t0 + (0.68f / tickCount) * 0.92f
                val tMid = (t0 + t1) * 0.5f

                val y0 = railY(t0)
                val y1 = railY(t1)
                val lx0 = leftRailX(t0)
                val lx1 = leftRailX(t1)
                val rx0 = rightRailX(t0)
                val rx1 = rightRailX(t1)

                // Left rail: CPU MHz equalizer bar (bottom -> top)
                val cpuFill = ((cpuClamped * tickCount) - i).coerceIn(0f, 1f)
                val cpuWave = if (lowRamMode) 0f else (sin((pulsePhase * 2f * PI) - i * 0.62).toFloat() * 0.5f + 0.5f)
                val cpuScan = if (sweepPos >= 0f) (1f - (abs((sweepPos * tickCount) - i) / 2.3f)).coerceIn(0f, 1f) else 0f
                val cpuActiveColor = when {
                    i >= 8 -> lerp(GenieCrimsonBright, Color(0xFFFFB86B), 0.42f + cpuEnergy * 0.35f)
                    i >= 5 -> lerp(GenieCrimson, GenieCrimsonBright, 0.55f + cpuWave * 0.35f)
                    else -> lerp(Color(0xFFC4142E), GenieCrimsonBright, 0.38f + cpuWave * 0.35f)
                }
                val cpuSlatColor = if (cpuFill > 0.02f) {
                    val boosted = lerp(cpuActiveColor, Color(0xFFFFEBEF), (cpuScan * 0.46f + cpuEnergy * 0.38f).coerceIn(0f, 0.88f))
                    boosted.copy(alpha = ((0.60f + cpuFill * 0.40f) * (0.84f + cpuWave * 0.16f) * fillAlpha).coerceIn(0f, 1f))
                } else {
                    Color(0xFF330810).copy(alpha = 0.78f * fillAlpha)
                }

                val leftSlat = Path().apply {
                    moveTo(lx0 + railW * 0.10f, y0)
                    lineTo(lx0 + railW * 0.98f, y0 - h * 0.010f)
                    lineTo(lx1 + railW * 0.98f, y1 - h * 0.010f)
                    lineTo(lx1 + railW * 0.10f, y1)
                    close()
                }
                if (cpuFill > 0.22f) {
                    drawLine(
                        color = cpuActiveColor.copy(alpha = (0.34f + cpuWave * 0.20f + cpuEnergy * 0.26f) * cpuFill * fillAlpha),
                        start = Offset(lx0 + railW * 0.08f, (y0 + y1) * 0.5f),
                        end = Offset(lx1 + railW * 1.04f, (y0 + y1) * 0.5f - h * 0.010f),
                        strokeWidth = 7.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawPath(leftSlat, color = cpuSlatColor)
                if (cpuFill <= 0.02f) {
                    drawPath(leftSlat, color = GenieCrimson.copy(alpha = 0.28f * fillAlpha), style = inactiveBorder)
                }

                // Right rail: RAM % equalizer bar (bottom -> top)
                val ramFill = ((ramClamped * tickCount) - i).coerceIn(0f, 1f)
                val ramWave = if (lowRamMode) 0f else (sin((pulsePhase * 2f * PI) - i * 0.62 + 1.25).toFloat() * 0.5f + 0.5f)
                val ramScan = if (sweepPos >= 0f) (1f - (abs((((sweepPos + 0.35f) % 1f) * tickCount) - i) / 2.3f)).coerceIn(0f, 1f) else 0f
                val ramBaseColor = when {
                    ramClamped >= 0.78f -> lerp(GenieCrimsonBright, GenieFlareMagenta, 0.38f)
                    ramClamped >= 0.52f -> lerp(GenieCrimson, Color(0xFFFF9800), 0.34f)
                    else -> lerp(Color(0xFF1AE2CC), GenieCrimsonBright, 0.22f)
                }
                val ramSlatColor = if (ramFill > 0.02f) {
                    val boosted = lerp(ramBaseColor, Color(0xFFFFECFA), (ramScan * 0.46f + ramEnergy * 0.38f).coerceIn(0f, 0.88f))
                    boosted.copy(alpha = ((0.60f + ramFill * 0.40f) * (0.84f + ramWave * 0.16f) * fillAlpha).coerceIn(0f, 1f))
                } else {
                    Color(0xFF330810).copy(alpha = 0.78f * fillAlpha)
                }

                val rightSlat = Path().apply {
                    moveTo(rx0 - railW * 0.10f, y0)
                    lineTo(rx0 - railW * 0.98f, y0 - h * 0.010f)
                    lineTo(rx1 - railW * 0.98f, y1 - h * 0.010f)
                    lineTo(rx1 - railW * 0.10f, y1)
                    close()
                }
                if (ramFill > 0.22f) {
                    drawLine(
                        color = ramBaseColor.copy(alpha = (0.34f + ramWave * 0.20f + ramEnergy * 0.26f) * ramFill * fillAlpha),
                        start = Offset(rx0 - railW * 0.08f, (y0 + y1) * 0.5f),
                        end = Offset(rx1 - railW * 1.04f, (y0 + y1) * 0.5f - h * 0.010f),
                        strokeWidth = 7.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawPath(rightSlat, color = ramSlatColor)
                if (ramFill <= 0.02f) {
                    drawPath(rightSlat, color = GenieCrimson.copy(alpha = 0.28f * fillAlpha), style = inactiveBorder)
                }

                // Bright live tip beacon at current CPU MHz and RAM % levels
                if (cpuClamped > 0.04f && abs(i - cpuLeadingIdx) < 0.65f) {
                    val tipX = leftRailX(tMid) + railW * 0.55f
                    val tipY = railY(tMid)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFDCE0).copy(alpha = (0.72f + cpuEnergy * 0.25f).coerceAtMost(1f) * fillAlpha), GenieCrimsonBright.copy(alpha = 0.30f * fillAlpha), Color.Transparent),
                            center = Offset(tipX, tipY),
                            radius = (17f + cpuEnergy * 6f).dp.toPx()
                        ),
                        radius = (17f + cpuEnergy * 6f).dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                }
                if (ramClamped > 0.04f && abs(i - ramLeadingIdx) < 0.65f) {
                    val tipX = rightRailX(tMid) - railW * 0.55f
                    val tipY = railY(tMid)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFDCF6).copy(alpha = (0.72f + ramEnergy * 0.25f).coerceAtMost(1f) * fillAlpha), ramBaseColor.copy(alpha = 0.30f * fillAlpha), Color.Transparent),
                            center = Offset(tipX, tipY),
                            radius = (17f + ramEnergy * 6f).dp.toPx()
                        ),
                        radius = (17f + ramEnergy * 6f).dp.toPx(),
                        center = Offset(tipX, tipY)
                    )
                }
            }

            // Neon crimson -> magenta -> purple corner flare sweeps
            if (flareProgress > 0.01f) {
                val flareAlpha = (0.80f + boostSurge * 0.20f) * flareProgress
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(GenieFlarePurple.copy(alpha = flareAlpha), GenieFlareMagenta.copy(alpha = flareAlpha), GenieCrimsonBright.copy(alpha = flareAlpha * 0.8f)),
                        start = Offset(bottomInsetX, h * 0.99f),
                        end = Offset(leftMidX + w * 0.05f, cornerApexY - h * 0.08f)
                    ),
                    start = Offset(bottomInsetX * 0.95f, h * 0.99f),
                    end = Offset(leftMidX + w * 0.015f, cornerApexY),
                    strokeWidth = (3.4f + flareProgress * 2.2f).dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GenieFlareMagenta.copy(alpha = 0.45f * flareAlpha), GenieFlarePurple.copy(alpha = 0.22f * flareAlpha), Color.Transparent),
                        center = Offset(leftMidX + w * 0.05f, h * 0.93f),
                        radius = w * 0.085f
                    ),
                    radius = w * 0.085f,
                    center = Offset(leftMidX + w * 0.05f, h * 0.93f)
                )

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(GenieFlarePurple.copy(alpha = flareAlpha), GenieFlareMagenta.copy(alpha = flareAlpha), GenieCrimsonBright.copy(alpha = flareAlpha * 0.8f)),
                        start = Offset(w - bottomInsetX, h * 0.99f),
                        end = Offset(rightMidX - w * 0.05f, cornerApexY - h * 0.08f)
                    ),
                    start = Offset(w - bottomInsetX * 0.95f, h * 0.99f),
                    end = Offset(rightMidX - w * 0.015f, cornerApexY),
                    strokeWidth = (3.4f + flareProgress * 2.2f).dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GenieFlareMagenta.copy(alpha = 0.45f * flareAlpha), GenieFlarePurple.copy(alpha = 0.22f * flareAlpha), Color.Transparent),
                        center = Offset(rightMidX - w * 0.05f, h * 0.93f),
                        radius = w * 0.085f
                    ),
                    radius = w * 0.085f,
                    center = Offset(rightMidX - w * 0.05f, h * 0.93f)
                )
            }

            val dividerColor = GenieCrimson.copy(alpha = 0.58f * fillAlpha)
            drawLine(dividerColor, Offset(w * 0.382f, h * 0.22f), Offset(w * 0.365f, h * 0.98f), strokeWidth = 1.dp.toPx())
            drawLine(dividerColor, Offset(w * 0.618f, h * 0.22f), Offset(w * 0.635f, h * 0.98f), strokeWidth = 1.dp.toPx())
        }

        val wp = wireframeProgress.coerceIn(0f, 1f)
        if (wp > 0.01f) {
            val leftContour = Path().apply {
                moveTo(w * 0.50f, h * 0.02f)
                quadraticTo(w * 0.42f, shoulderTop * 0.65f, w * 0.36f, shoulderTop)
                lineTo(leftShoulderX, shoulderTop)
                lineTo(leftMidX, cornerApexY)
                lineTo(bottomInsetX, h * 0.99f)
            }
            val rightContour = Path().apply {
                moveTo(w * 0.50f, h * 0.02f)
                quadraticTo(w * 0.58f, shoulderTop * 0.65f, w * 0.64f, shoulderTop)
                lineTo(rightShoulderX, shoulderTop)
                lineTo(rightMidX, cornerApexY)
                lineTo(w - bottomInsetX, h * 0.99f)
            }
            val leftSeg = Path()
            val rightSeg = Path()
            PathMeasure().apply { setPath(leftContour, false); getSegment(0f, length * wp, leftSeg, true) }
            PathMeasure().apply { setPath(rightContour, false); getSegment(0f, length * wp, rightSeg, true) }

            val glowAlpha = (0.32f + boostSurge * 0.40f + 0.12f * kotlin.math.sin(pulsePhase * Math.PI * 2).toFloat()).coerceIn(0.1f, 0.9f)
            drawPath(leftSeg, GenieCrimsonBright.copy(alpha = glowAlpha), style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightSeg, GenieCrimsonBright.copy(alpha = glowAlpha), style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(leftSeg, GenieCrimsonBright, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightSeg, GenieCrimsonBright, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
internal fun GenieXModeRibbon(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("genie_xmode_ribbon")
            .clickable(onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .width(196.dp)
                .height(26.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val ribbon = Path().apply {
                    moveTo(0f, h * 0.85f)
                    quadraticTo(w * 0.50f, -h * 0.16f, w, h * 0.85f)
                    lineTo(w * 0.90f, h)
                    quadraticTo(w * 0.50f, h * 0.56f, w * 0.10f, h)
                    close()
                }
                drawPath(
                    ribbon,
                    brush = Brush.horizontalGradient(
                        listOf(GenieCrimsonDeep, GenieCrimsonBright, GenieCrimson, GenieCrimsonBright, GenieCrimsonDeep)
                    )
                )
                drawPath(
                    Path().apply {
                        moveTo(0f, h * 0.85f)
                        quadraticTo(w * 0.50f, -h * 0.16f, w, h * 0.85f)
                    },
                    color = Color(0xFFFF8293),
                    style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.4.sp,
                    fontSize = 12.5.sp
                ),
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
internal fun GenieSegmentedBatteryBar(
    percent: Int,
    modifier: Modifier = Modifier
) {
    val clamped = percent.coerceIn(0, 100)
    val segments = 5
    val activeCount = if (percent < 0) 0 else ((clamped + 10) / 20).coerceIn(1, segments)
    val barColor = when {
        clamped <= 20 -> GenieCrimsonBright
        clamped <= 35 -> Color(0xFFFFB300)
        else -> GenieBatteryGreen
    }
    Canvas(modifier = modifier.width(24.dp).height(9.dp)) {
        val w = size.width
        val h = size.height
        val segW = w / (segments * 1.38f)
        val gap = segW * 0.36f
        val slant = 2.dp.toPx()
        for (i in 0 until segments) {
            val sx = i * (segW + gap)
            val p = Path().apply {
                moveTo(sx + slant, 0f)
                lineTo(sx + slant + segW, 0f)
                lineTo(sx + segW, h)
                lineTo(sx, h)
                close()
            }
            drawPath(p, color = if (i < activeCount) barColor else Color(0x55757D8F))
        }
    }
}

@Composable
internal fun GenieBrandEmblem(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TURBO X",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = if (compact) 16.sp else 21.sp,
                letterSpacing = if (compact) 2.0.sp else 2.8.sp
            ),
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
        Box(
            modifier = Modifier
                .width(if (compact) 76.dp else 104.dp)
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, GenieCrimsonBright, Color.Transparent)
                    )
                )
        )
    }
}

@Composable
internal fun GenieArmouryMark(
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("genie_armoury_mark")
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) GenieCrimson.copy(alpha = 0.28f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val tri = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.92f, h * 0.88f)
                lineTo(w * 0.68f, h * 0.88f)
                lineTo(w * 0.50f, h * 0.50f)
                lineTo(w * 0.32f, h * 0.88f)
                lineTo(w * 0.08f, h * 0.88f)
                close()
            }
            drawPath(tri, color = if (active) GenieCrimsonBright else Color.White)
            drawCircle(GenieCrimsonBright, radius = 1.6.dp.toPx(), center = Offset(w * 0.50f, h * 0.78f))
        }
    }
}

/**
 * Strictly circular tool button inside the left/right 2x3 Game Genie wing grids.
 * Uses requiredSize + aspectRatio(1f) so icons NEVER squish into ovals on any screen width.
 */
@Composable
internal fun GenieWingToolCircle(
    label: String,
    icon: ImageVector,
    active: Boolean,
    testTag: String,
    badgeText: String? = null,
    showRedDot: Boolean = active,
    circleSize: Dp = 32.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier.requiredSize(circleSize + 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .requiredSize(circleSize)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(
                        if (active) Brush.radialGradient(listOf(GenieCrimson.copy(alpha = 0.55f), Color(0xCC1E080D)))
                        else Brush.radialGradient(listOf(Color(0x991E212B), Color(0xCC0D0E13)))
                    )
                    .border(
                        width = if (active) 1.3.dp else 0.9.dp,
                        color = if (active) GenieCrimsonBright else Color(0x66DCE3F0),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (active) Color.White else GenieIconWhite,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (showRedDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(GenieCrimsonBright)
                        .border(0.8.dp, Color(0xFF0A080C), CircleShape)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.6.sp,
                lineHeight = 9.5.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (active) Color.White else Color(0xFFDCE2F0),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 1.dp)
        )
    }
}

@Composable
internal fun GenieCornerHardwareBadge(
    label: String,
    subtitle: String,
    accent: Color = GenieCrimsonBright,
    liveRatio: Float? = null,
    boostSurge: Float = 0f,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag(testTag)
            .graphicsLayer {
                val pop = 1f + boostSurge * 0.08f
                scaleX = pop
                scaleY = pop
            }
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp
            ),
            color = accent,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 7.8.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color(0xFFCFD6E6),
            maxLines = 1,
            softWrap = false
        )
        if (liveRatio != null) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .width(34.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x663A0B14))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(liveRatio.coerceIn(0.08f, 1f))
                        .height(2.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(accent.copy(alpha = 0.8f), Color(0xFFFFD6DF))
                            )
                        )
                )
            }
        }
    }
}
