package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ControlPanelLayout
import com.example.data.CrosshairStyle
import com.example.data.FloatingPillStyle
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// =====================================================================
// #6 DYNAMIC ISLAND-STYLE SMART FLOATING PILL (4 STYLES)
// =====================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmartFloatingTriggerPill(
    style: FloatingPillStyle,
    layout: ControlPanelLayout,
    telemetry: HardwareTelemetry,
    settings: GameTurboSettings,
    accentColor: Color,
    onPrimaryTap: () -> Unit,
    onOpenFullPanel: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val thermalColor = when {
        telemetry.batteryTempCelsius >= 41f -> CrimsonTurbo
        telemetry.batteryTempCelsius >= 36f -> CyberAmber
        else -> EmeraldBright
    }
    val animatePulse = !settings.lowRamOverlayMode
    val pulseAlpha = if (animatePulse) {
        val transition = rememberInfiniteTransition(label = "pill_pulse")
        transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pill_dot_alpha"
        ).value
    } else 0.9f

    val gestureMod = modifier
        .pointerInput(style) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onDrag(dragAmount.x, dragAmount.y)
            }
        }
        .combinedClickable(
            onClick = onPrimaryTap,
            onLongClick = onOpenFullPanel
        )

    when (style) {
        FloatingPillStyle.DYNAMIC_PILL -> {
            Row(
                modifier = gestureMod
                    .testTag("floating_pill_DYNAMIC_PILL")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ObsidianVoid.copy(alpha = 0.92f), MidnightSurface.copy(alpha = 0.94f))
                        )
                    )
                    .border(1.2.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(thermalColor.copy(alpha = pulseAlpha))
                )
                Text(
                    text = "${telemetry.actualFps} FPS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "${String.format(Locale.US, "%.0f", telemetry.batteryTempCelsius)}°C",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = thermalColor
                )
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Open Turbo Wheel",
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        FloatingPillStyle.DUAL_SPEEDOMETER -> {
            val chipShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)
            Row(
                modifier = gestureMod
                    .testTag("floating_pill_DUAL_SPEEDOMETER")
                    .minimumInteractiveComponentSize()
                    .clip(chipShape)
                    .background(ObsidianVoid.copy(alpha = 0.90f))
                    .border(1.2.dp, ElectricCyan.copy(alpha = 0.85f), chipShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "${telemetry.actualFps}F",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = EmeraldBright
                )
                Box(modifier = Modifier.width(1.dp).height(14.dp).background(CyberBorder))
                Text(
                    text = "${telemetry.cpuFreqMHz}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor
                )
            }
        }

        FloatingPillStyle.EDGE_BLADE -> {
            val isLeft = layout == ControlPanelLayout.LEFT_EDGE_SWIPE || layout == ControlPanelLayout.LEFT_EDGE_MINIMAL
            val bladeShape = if (isLeft) {
                RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp)
            } else {
                RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
            }
            Box(
                modifier = gestureMod
                    .testTag("floating_pill_EDGE_BLADE")
                    .size(width = 24.dp, height = 74.dp)
                    .clip(bladeShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(accentColor.copy(alpha = 0.85f), MidnightSurface.copy(alpha = 0.95f), ElectricCyan.copy(alpha = 0.75f))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.65f), bladeShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "X",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }

        FloatingPillStyle.DOT_RING -> {
            Box(
                modifier = gestureMod
                    .testTag("floating_pill_DOT_RING")
                    .size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.82f))
                        .border(2.dp, accentColor.copy(alpha = pulseAlpha), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(thermalColor)
                    )
                }
            }
        }
    }
}

// =====================================================================
// #3 RADIAL WEAPON-WHEEL OVERLAY
// =====================================================================

enum class RadialWheelSector(val label: String, val icon: ImageVector) {
    BOOST("BOOST", Icons.Rounded.RocketLaunch),
    COOLING("COOL", Icons.Rounded.AcUnit),
    FPS("FPS", Icons.Rounded.Speed),
    CROSSHAIR("AIM", Icons.Rounded.GpsFixed),
    CAPTURE("SNAP", Icons.Rounded.CameraAlt),
    TURBO_X("TURBO X", Icons.Rounded.Bolt)
}

@Composable
fun RadialWeaponWheelOverlay(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    isCoolingActive: Boolean,
    accentColor: Color,
    onSectorClick: (RadialWheelSector) -> Unit,
    onOpenFullPanel: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scaleAnim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "wheel_pop"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("radial_wheel_overlay")
            .background(ObsidianVoid.copy(alpha = 0.62f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        val wheelRadiusDp = if (maxHeight < 420.dp) 96.dp else 118.dp
        val density = LocalDensity.current
        val radiusPx = with(density) { wheelRadiusDp.toPx() }

        Box(
            modifier = Modifier
                .size((wheelRadiusDp * 2) + 88.dp)
                .clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            // Outer orbital weapon-wheel HUD rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val outerR = radiusPx * 1.18f * scaleAnim
                drawCircle(
                    color = accentColor.copy(alpha = 0.25f),
                    radius = outerR,
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = ElectricCyan.copy(alpha = 0.18f),
                    radius = radiusPx * 0.56f,
                    center = c,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                for (i in 0 until 6) {
                    val deg = i * 60.0 - 90.0
                    val rad = Math.toRadians(deg)
                    drawLine(
                        color = CyberBorder.copy(alpha = 0.55f),
                        start = Offset(c.x + (radiusPx * 0.44f * cos(rad)).toFloat(), c.y + (radiusPx * 0.44f * sin(rad)).toFloat()),
                        end = Offset(c.x + (outerR * cos(rad)).toFloat(), c.y + (outerR * sin(rad)).toFloat()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // 6 Radial Action Nodes
            val sectors = RadialWheelSector.entries
            sectors.forEachIndexed { idx, sector ->
                val angleRad = Math.toRadians((idx * 60.0) - 90.0)
                val offsetX = (radiusPx * cos(angleRad)).roundToInt()
                val offsetY = (radiusPx * sin(angleRad)).roundToInt()

                val isActive = when (sector) {
                    RadialWheelSector.COOLING -> isCoolingActive
                    RadialWheelSector.FPS -> settings.frameRateTarget > 60
                    RadialWheelSector.CROSSHAIR -> settings.crosshairStyle != CrosshairStyle.NONE
                    RadialWheelSector.TURBO_X -> settings.turboXMode
                    else -> false
                }
                val nodeColor = if (isActive) EmeraldBright else accentColor
                val chipShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)

                Column(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .testTag("wheel_sector_${sector.name}")
                        .size(width = 68.dp, height = 58.dp)
                        .clip(chipShape)
                        .background(
                            if (isActive) nodeColor.copy(alpha = 0.24f) else MidnightSurface.copy(alpha = 0.94f)
                        )
                        .border(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) nodeColor else CyberBorder,
                            shape = chipShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSectorClick(sector)
                        }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = sector.icon,
                        contentDescription = sector.label,
                        tint = if (isActive) nodeColor else TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sector.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = if (isActive) nodeColor else TextSecondary,
                        maxLines = 1
                    )
                }
            }

            // Center Core: Live FPS + Open Full HUD Panel
            Column(
                modifier = Modifier
                    .testTag("wheel_open_full_hud")
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(CyberElevated, ObsidianVoid)
                        )
                    )
                    .border(2.dp, accentColor, CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenFullPanel()
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dashboard,
                    contentDescription = "Open Full Game Panel",
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${telemetry.actualFps} FPS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "FULL HUD",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = TextSecondary
                )
            }

            // Dismiss Pill at bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .testTag("wheel_dismiss_btn")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MidnightSurface.copy(alpha = 0.92f))
                    .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
                    .clickable { onDismiss() }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close Wheel", tint = TextSecondary, modifier = Modifier.size(14.dp))
                Text(
                    text = "CLOSE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = TextSecondary
                )
            }
        }
    }
}
