package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.HardwareTelemetry
import com.example.data.TelemetryHistorySample
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
// #7 THERMAL & LOAD REACTIVE AMBIENT SYSTEM
// =====================================================================

data class ThermalAmbientState(
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val zoneLabel: String,
    val pulseSpeedFactor: Float
)

fun computeThermalAmbientState(
    tempCelsius: Float,
    cpuMode: CpuMode,
    baseAccent: Color,
    isBoosting: Boolean = false
): ThermalAmbientState {
    return when {
        tempCelsius >= 41.0f -> ThermalAmbientState(
            primaryGlow = CrimsonTurbo,
            secondaryGlow = CyberAmber,
            zoneLabel = "OVERDRIVE HOT",
            pulseSpeedFactor = 1.45f
        )
        tempCelsius >= 36.0f -> ThermalAmbientState(
            primaryGlow = CyberAmber,
            secondaryGlow = CrimsonTurbo,
            zoneLabel = "WARM LOAD",
            pulseSpeedFactor = 1.2f
        )
        isBoosting || cpuMode == CpuMode.ACCELERATION -> ThermalAmbientState(
            primaryGlow = baseAccent,
            secondaryGlow = ElectricCyan,
            zoneLabel = "TURBO COOL",
            pulseSpeedFactor = 1.25f
        )
        cpuMode == CpuMode.ENERGY_SAVING -> ThermalAmbientState(
            primaryGlow = EmeraldBright,
            secondaryGlow = ElectricCyan,
            zoneLabel = "ECO ICE",
            pulseSpeedFactor = 0.85f
        )
        else -> ThermalAmbientState(
            primaryGlow = ElectricCyan,
            secondaryGlow = baseAccent,
            zoneLabel = "ICE COOL",
            pulseSpeedFactor = 1.0f
        )
    }
}

// =====================================================================
// #4 MECHA / GUNDAM COCKPIT HUD + GYRO PARALLAX GRID BACKGROUND
// =====================================================================

@Composable
fun rememberGyroParallaxOffset(enabled: Boolean): Offset {
    val context = LocalContext.current
    var rawOffset by remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            rawOffset = Offset.Zero
            return@DisposableEffect onDispose {}
        }
        val sensorManager = runCatching {
            context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }.getOrNull()
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || sensor == null) {
            return@DisposableEffect onDispose {}
        }
        var lastDispatchNs = 0L
        var smoothX = 0f
        var smoothY = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val values = event?.values ?: return
                if (values.size < 2) return
                val nowNs = event.timestamp
                if (nowNs - lastDispatchNs < 32_000_000L) return
                lastDispatchNs = nowNs
                val targetX = (-values[0] / 9.81f).coerceIn(-1f, 1f)
                val targetY = ((values[1] - 4.5f) / 9.81f).coerceIn(-1f, 1f)
                smoothX += (targetX - smoothX) * 0.22f
                smoothY += (targetY - smoothY) * 0.22f
                rawOffset = Offset(smoothX, smoothY)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }

    val animatedX by animateFloatAsState(
        targetValue = rawOffset.x,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "gyro_px_x"
    )
    val animatedY by animateFloatAsState(
        targetValue = rawOffset.y,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "gyro_px_y"
    )
    return Offset(animatedX, animatedY)
}

@Composable
fun MechaParallaxHudBackground(
    ambient: ThermalAmbientState,
    parallaxOffset: Offset,
    animateVisuals: Boolean,
    modifier: Modifier = Modifier
) {
    val radarRotationState: State<Float>? = if (animateVisuals) {
        val transition = rememberInfiniteTransition(label = "mecha_radar")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (9000 / ambient.pulseSpeedFactor).toInt().coerceIn(4500, 12000), easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "radar_deg"
        )
    } else {
        null
    }

    val primaryColor by animateColorAsState(
        targetValue = ambient.primaryGlow,
        animationSpec = tween(420),
        label = "mecha_primary"
    )
    val secondaryColor by animateColorAsState(
        targetValue = ambient.secondaryGlow,
        animationSpec = tween(420),
        label = "mecha_secondary"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("mecha_hud_canvas")
    ) {
        val shiftX = parallaxOffset.x * 16.dp.toPx()
        val shiftY = parallaxOffset.y * 16.dp.toPx()

        // Thermal ambient glow pools
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.18f + shiftX, size.height * 0.14f + shiftY),
                radius = size.maxDimension * 0.65f
            ),
            radius = size.maxDimension * 0.65f,
            center = Offset(size.width * 0.18f + shiftX, size.height * 0.14f + shiftY)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryColor.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(size.width * 0.85f - shiftX, size.height * 0.72f - shiftY),
                radius = size.maxDimension * 0.55f
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.85f - shiftX, size.height * 0.72f - shiftY)
        )

        // Mecha coordinate grid with gyro parallax shift
        val step = 42.dp.toPx()
        val gridAlpha = 0.065f
        val ox = ((shiftX % step) + step) % step
        val oy = ((shiftY % step) + step) % step

        var x = ox
        while (x < size.width) {
            drawLine(
                color = primaryColor.copy(alpha = gridAlpha),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 0.8.dp.toPx()
            )
            x += step
        }
        var y = oy
        while (y < size.height) {
            drawLine(
                color = primaryColor.copy(alpha = gridAlpha),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.8.dp.toPx()
            )
            y += step
        }

        // Subtle Cockpit radar sweep ring centered behind hero
        val radarCenter = Offset(size.width * 0.5f + shiftX * 0.5f, size.height * 0.40f + shiftY * 0.5f)
        val radarRadius = size.minDimension * 0.42f
        drawCircle(
            color = primaryColor.copy(alpha = 0.07f),
            radius = radarRadius,
            center = radarCenter,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = secondaryColor.copy(alpha = 0.05f),
            radius = radarRadius * 0.68f,
            center = radarCenter,
            style = Stroke(width = 0.8.dp.toPx())
        )
        rotate(degrees = radarRotationState?.value ?: 35f, pivot = radarCenter) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, primaryColor.copy(alpha = 0.14f), Color.Transparent),
                    center = radarCenter
                ),
                startAngle = 0f,
                sweepAngle = 55f,
                useCenter = true,
                topLeft = Offset(radarCenter.x - radarRadius, radarCenter.y - radarRadius),
                size = Size(radarRadius * 2f, radarRadius * 2f)
            )
        }

        // Corner Mecha HUD Reticle Brackets
        val inset = 10.dp.toPx()
        val bracket = 18.dp.toPx()
        val bracketStroke = 1.4.dp.toPx()
        val bracketColor = primaryColor.copy(alpha = 0.34f)
        // Top-Left
        drawLine(bracketColor, Offset(inset, inset), Offset(inset + bracket, inset), bracketStroke)
        drawLine(bracketColor, Offset(inset, inset), Offset(inset, inset + bracket), bracketStroke)
        // Top-Right
        drawLine(bracketColor, Offset(size.width - inset - bracket, inset), Offset(size.width - inset, inset), bracketStroke)
        drawLine(bracketColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + bracket), bracketStroke)
        // Bottom-Left
        drawLine(bracketColor, Offset(inset, size.height - inset), Offset(inset + bracket, size.height - inset), bracketStroke)
        drawLine(bracketColor, Offset(inset, size.height - inset - bracket), Offset(inset, size.height - inset), bracketStroke)
        // Bottom-Right
        drawLine(bracketColor, Offset(size.width - inset - bracket, size.height - inset), Offset(size.width - inset, size.height - inset), bracketStroke)
        drawLine(bracketColor, Offset(size.width - inset, size.height - inset - bracket), Offset(size.width - inset, size.height - inset), bracketStroke)
    }
}

// =====================================================================
// #1 INTERACTIVE SPIN REACTOR DIAL
// =====================================================================

@Composable
fun InteractiveSpinReactorDial(
    glowColor: Color,
    secondaryColor: Color,
    cpuMode: CpuMode,
    actualFps: Int,
    cpuFreqMHz: Int,
    ramUsedPercent: Int,
    animatePulse: Boolean,
    onSelectCpuMode: (CpuMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var dialSize by remember { mutableStateOf(IntSize.Zero) }
    var lastSpunMode by remember(cpuMode) { mutableStateOf(cpuMode) }

    val targetModeAngle = when (cpuMode) {
        CpuMode.ENERGY_SAVING -> 205f
        CpuMode.BALANCED -> 270f
        CpuMode.ACCELERATION -> 335f
        CpuMode.MAX_PERFORMANCE -> 90f
    }
    val smoothAngle by animateFloatAsState(
        targetValue = targetModeAngle,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "spin_dial_angle"
    )

    fun angleToCpuMode(angleDeg: Float): CpuMode {
        val norm = ((angleDeg % 360f) + 360f) % 360f
        return when {
            norm in 30f..150f -> CpuMode.MAX_PERFORMANCE
            norm in 150f..238f -> CpuMode.ENERGY_SAVING
            norm in 238f..302f -> CpuMode.BALANCED
            else -> CpuMode.ACCELERATION
        }
    }

    Box(
        modifier = modifier
            .testTag("spin_reactor_dial")
            .onSizeChanged { dialSize = it }
            .pointerInput(cpuMode) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val cx = dialSize.width / 2f
                    val cy = dialSize.height / 2f
                    if (cx > 0f && cy > 0f) {
                        val deg = (atan2(change.position.y - cy, change.position.x - cx) * 180.0 / PI).toFloat()
                        val nextMode = angleToCpuMode(deg)
                        if (nextMode != lastSpunMode) {
                            lastSpunMode = nextMode
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectCpuMode(nextMode)
                        }
                    }
                }
            }
            .clickable {
                val next = when (cpuMode) {
                    CpuMode.ENERGY_SAVING -> CpuMode.BALANCED
                    CpuMode.BALANCED -> CpuMode.ACCELERATION
                    CpuMode.ACCELERATION -> CpuMode.MAX_PERFORMANCE
                    CpuMode.MAX_PERFORMANCE -> CpuMode.ENERGY_SAVING
                }
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectCpuMode(next)
            },
        contentAlignment = Alignment.Center
    ) {
        TurboCockpitReactor(
            glowColor = glowColor,
            secondaryColor = secondaryColor,
            actualFps = actualFps,
            cpuFreqMHz = cpuFreqMHz,
            ramUsedPercent = ramUsedPercent,
            animatePulse = animatePulse,
            modifier = Modifier.fillMaxSize()
        )

        // Interactive magnetic mode notch & orbital selector knob
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val orbitRadius = radius - 4.dp.toPx()

            val stops = listOf(
                205f to EmeraldBright,
                270f to ElectricCyan,
                335f to CrimsonTurbo,
                90f to Color(0xFFFFD54F)
            )
            stops.forEach { (deg, color) ->
                val rad = Math.toRadians(deg.toDouble())
                val pos = Offset(
                    x = center.x + (orbitRadius * cos(rad)).toFloat(),
                    y = center.y + (orbitRadius * sin(rad)).toFloat()
                )
                drawCircle(
                    color = color.copy(alpha = 0.55f),
                    radius = 2.6.dp.toPx(),
                    center = pos
                )
            }

            val knobRad = Math.toRadians(smoothAngle.toDouble())
            val knobPos = Offset(
                x = center.x + (orbitRadius * cos(knobRad)).toFloat(),
                y = center.y + (orbitRadius * sin(knobRad)).toFloat()
            )
            drawCircle(
                color = glowColor.copy(alpha = 0.35f),
                radius = 7.dp.toPx(),
                center = knobPos
            )
            drawCircle(
                color = Color.White,
                radius = 3.8.dp.toPx(),
                center = knobPos
            )
            drawCircle(
                color = glowColor,
                radius = 4.6.dp.toPx(),
                center = knobPos,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    }
}

// =====================================================================
// #8 ESPORTS TURBINE & LIVE SPARKLINE TELEMETRY
// =====================================================================

@Composable
fun EsportsTurbineRotor(
    accentColor: Color,
    isTurboOrCooling: Boolean,
    animateVisuals: Boolean,
    modifier: Modifier = Modifier
) {
    val angleState: State<Float>? = if (animateVisuals) {
        val transition = rememberInfiniteTransition(label = "turbine_spin")
        val durationMs = if (isTurboOrCooling) 950 else 2800
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "turbine_blade_angle"
        )
    } else {
        null
    }

    Box(modifier = modifier.testTag("esports_turbine_rotor")) {
        // Static outer ring & hub cached once
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = (size.minDimension / 2f).coerceAtLeast(1f)
                    val bgBrush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.24f), MidnightSurface.copy(alpha = 0.9f)),
                        center = c,
                        radius = r
                    )
                    val outerRingRadius = (r - 1.dp.toPx()).coerceAtLeast(1f)
                    val outerStroke = Stroke(width = 1.4.dp.toPx())
                    val outerColor = accentColor.copy(alpha = 0.65f)
                    val hubRadius = r * 0.22f
                    val hubStroke = Stroke(width = 1.3.dp.toPx())
                    onDrawBehind {
                        drawCircle(brush = bgBrush, radius = r, center = c)
                        drawCircle(color = outerColor, radius = outerRingRadius, center = c, style = outerStroke)
                        drawCircle(color = CyberElevated, radius = hubRadius, center = c)
                        drawCircle(color = accentColor, radius = hubRadius, center = c, style = hubStroke)
                    }
                }
        )
        // Blades cached once in drawWithCache & rotated purely via GPU graphicsLayer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = angleState?.value ?: 22f }
                .drawWithCache {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = (size.minDimension / 2f).coerceAtLeast(1f)
                    val bladePath = Path().apply {
                        moveTo(c.x, c.y - r * 0.16f)
                        quadraticTo(c.x + r * 0.42f, c.y - r * 0.45f, c.x + r * 0.12f, c.y - r * 0.80f)
                        quadraticTo(c.x - r * 0.12f, c.y - r * 0.52f, c.x, c.y - r * 0.16f)
                        close()
                    }
                    val bladeBrush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), accentColor.copy(alpha = 0.72f))
                    )
                    onDrawBehind {
                        val bladeCount = 7
                        for (i in 0 until bladeCount) {
                            rotate(degrees = i * (360f / bladeCount), pivot = c) {
                                drawPath(path = bladePath, brush = bladeBrush)
                            }
                        }
                    }
                }
        )
    }
}

@Composable
fun LiveTelemetrySparklineCard(
    samples: List<TelemetryHistorySample>,
    currentTelemetry: HardwareTelemetry,
    accentColor: Color,
    isTurboOrCooling: Boolean,
    animateVisuals: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeSamples = remember(samples, currentTelemetry) {
        if (samples.size >= 2) samples
        else listOf(
            TelemetryHistorySample(
                cpuFreqMHz = (currentTelemetry.cpuFreqMHz * 0.92f).toInt(),
                batteryTempCelsius = currentTelemetry.batteryTempCelsius - 0.3f,
                actualFps = (currentTelemetry.actualFps - 2).coerceAtLeast(30),
                frameTimeMs = currentTelemetry.frameTimeMs
            ),
            TelemetryHistorySample(
                cpuFreqMHz = currentTelemetry.cpuFreqMHz,
                batteryTempCelsius = currentTelemetry.batteryTempCelsius,
                actualFps = currentTelemetry.actualFps,
                frameTimeMs = currentTelemetry.frameTimeMs
            )
        )
    }

    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Column(
        modifier = modifier
            .testTag("live_telemetry_sparkline_card")
            .clip(shape)
            .background(MidnightSurface.copy(alpha = 0.86f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), shape)
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 6.dp else 10.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EsportsTurbineRotor(
                    accentColor = accentColor,
                    isTurboOrCooling = isTurboOrCooling,
                    animateVisuals = animateVisuals,
                    modifier = Modifier.size(if (compact) 22.dp else 28.dp)
                )
                Column {
                    Text(
                        text = "TURBINE TELEMETRY WAVEFORM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            fontSize = if (compact) 9.5.sp else 11.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "${currentTelemetry.actualFps} FPS • ${currentTelemetry.cpuFreqMHz} MHz • ${String.format(Locale.US, "%.1f", currentTelemetry.batteryTempCelsius)}°C",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 9.sp else 10.5.sp),
                        color = TextSecondary
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                SparklineLegendChip("FPS", EmeraldBright)
                SparklineLegendChip("CPU", accentColor)
                SparklineLegendChip("TEMP", CyberAmber)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 34.dp else 56.dp)
        ) {
            val w = size.width
            val h = size.height
            val padY = 4.dp.toPx()
            val usableH = (h - padY * 2f).coerceAtLeast(8f)

            // Reference baseline grid
            drawLine(CyberBorder.copy(alpha = 0.45f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 0.8.dp.toPx())
            drawLine(CyberBorder.copy(alpha = 0.30f), Offset(0f, padY), Offset(w, padY), 0.6.dp.toPx())
            drawLine(CyberBorder.copy(alpha = 0.30f), Offset(0f, h - padY), Offset(w, h - padY), 0.6.dp.toPx())

            fun drawSeries(values: List<Float>, minVal: Float, maxVal: Float, lineColor: Color, fillArea: Boolean) {
                if (values.size < 2) return
                val range = (maxVal - minVal).coerceAtLeast(1f)
                val stepX = w / (values.size - 1).coerceAtLeast(1)
                val linePath = Path()
                val fillPath = Path()
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val norm = ((v - minVal) / range).coerceIn(0.04f, 0.96f)
                    val y = (h - padY) - norm * usableH
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, h - padY)
                        fillPath.lineTo(x, y)
                    } else {
                        val prevX = (idx - 1) * stepX
                        val prevNorm = ((values[idx - 1] - minVal) / range).coerceIn(0.04f, 0.96f)
                        val prevY = (h - padY) - prevNorm * usableH
                        val midX = (prevX + x) / 2f
                        linePath.cubicTo(midX, prevY, midX, y, x, y)
                        fillPath.cubicTo(midX, prevY, midX, y, x, y)
                    }
                    if (idx == values.lastIndex) {
                        fillPath.lineTo(x, h - padY)
                        fillPath.close()
                    }
                }
                if (fillArea) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
                }
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            drawSeries(
                values = safeSamples.map { it.batteryTempCelsius },
                minVal = 24f,
                maxVal = 48f,
                lineColor = CyberAmber,
                fillArea = false
            )
            drawSeries(
                values = safeSamples.map { it.cpuFreqMHz.toFloat() },
                minVal = 600f,
                maxVal = 3400f,
                lineColor = accentColor,
                fillArea = true
            )
            drawSeries(
                values = safeSamples.map { it.actualFps.toFloat() },
                minVal = 20f,
                maxVal = 144f,
                lineColor = EmeraldBright,
                fillArea = false
            )
        }
    }
}

@Composable
private fun SparklineLegendChip(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            ),
            color = TextMuted
        )
    }
}

@Composable
fun ThermalZoneBadge(
    ambient: ThermalAmbientState,
    tempCelsius: Float,
    modifier: Modifier = Modifier
) {
    val icon = when {
        tempCelsius >= 41f -> Icons.Rounded.Whatshot
        tempCelsius >= 36f -> Icons.Rounded.LocalFireDepartment
        else -> Icons.Rounded.AcUnit
    }
    Row(
        modifier = modifier
            .testTag("thermal_zone_badge")
            .clip(CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp, topEnd = 2.dp, bottomStart = 2.dp))
            .background(ambient.primaryGlow.copy(alpha = 0.14f))
            .border(1.dp, ambient.primaryGlow.copy(alpha = 0.65f), CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp, topEnd = 2.dp, bottomStart = 2.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ambient.primaryGlow, modifier = Modifier.size(12.dp))
        Text(
            text = "${ambient.zoneLabel} • ${String.format(Locale.US, "%.1f", tempCelsius)}°C",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            color = TextPrimary,
            maxLines = 1
        )
    }
}
