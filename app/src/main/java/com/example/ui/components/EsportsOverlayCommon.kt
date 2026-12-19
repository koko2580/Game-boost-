package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FrameDropRiskLevel
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
internal fun EsportsHorizontalSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    val clamped = value.coerceIn(0.05f, 1f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(15.dp))
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0.05f, 1f)
                        onValueChange(frac)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val frac = (change.position.x / size.width.toFloat()).coerceIn(0.05f, 1f)
                        onValueChange(frac)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackH = 7.dp.toPx()
                val topY = (size.height - trackH) / 2f
                val corner = CornerRadius(trackH / 2f)
                drawRoundRect(
                    color = CyberSlate,
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, trackH),
                    cornerRadius = corner
                )
                val fillW = (size.width * clamped).coerceAtLeast(trackH)
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.72f), accentColor)),
                    topLeft = Offset(0f, topY),
                    size = Size(fillW, trackH),
                    cornerRadius = corner
                )
                val thumbX = fillW.coerceIn(6.5.dp.toPx(), (size.width - 6.5.dp.toPx()).coerceAtLeast(6.5.dp.toPx()))
                drawCircle(
                    color = Color.White,
                    radius = 5.5.dp.toPx(),
                    center = Offset(thumbX, size.height / 2f)
                )
                drawCircle(
                    color = accentColor,
                    radius = 2.6.dp.toPx(),
                    center = Offset(thumbX, size.height / 2f)
                )
            }
        }
        Text(
            text = "${(clamped * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
            color = TextSecondary,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
internal fun EsportsQuickAppBar(
    shape: Shape,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickShortcutChip("Browser", Icons.Rounded.Public, Color(0xFF1A73E8), shape, Modifier.weight(1f)) {
            callbacks.onQuickApp(listOf("com.android.chrome"), "https://www.google.com")
        }
        QuickShortcutChip("Chat", Icons.Rounded.Forum, Color(0xFF0088CC), shape, Modifier.weight(1f)) {
            callbacks.onQuickApp(listOf("org.telegram.messenger", "com.whatsapp"), "https://web.telegram.org")
        }
        QuickShortcutChip("Video", Icons.Rounded.VideoLibrary, Color(0xFFE53935), shape, Modifier.weight(1f)) {
            callbacks.onQuickApp(listOf("com.google.android.youtube"), "https://m.youtube.com")
        }
    }
}

@Composable
private fun QuickShortcutChip(
    label: String,
    icon: ImageVector,
    color: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(30.dp)
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.55f), shape)
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
internal fun OverlayStatusPill(
    message: String,
    accent: Color,
    shape: Shape
) {
    Surface(
        color = Color(0xFF10141F),
        shape = shape,
        shadowElevation = 6.dp,
        modifier = Modifier
            .widthIn(max = 420.dp)
            .border(1.dp, accent.copy(alpha = 0.75f), shape)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun EsportsStopwatchBar(
    stopwatchSeconds: Long,
    isRunning: Boolean,
    accent: Color,
    shape: Shape,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mins = stopwatchSeconds / 60L
    val secs = stopwatchSeconds % 60L
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    Row(
        modifier = modifier
            .testTag("overlay_stopwatch_pill")
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF131826))
            .border(1.dp, accent.copy(alpha = 0.7f), shape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
            Text(
                text = if (isRunning) "RUN" else "PAUSE",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = accent
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .testTag("overlay_stopwatch_toggle")
                    .size(30.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isRunning) "Pause stopwatch" else "Resume stopwatch",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(
                onClick = onReset,
                modifier = Modifier
                    .testTag("overlay_stopwatch_reset")
                    .size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset stopwatch",
                    tint = TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
internal fun FrameDropAlertPill(
    riskLevel: FrameDropRiskLevel,
    onMitigateOneTap: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (riskLevel == FrameDropRiskLevel.HIGH) Color(0xFFE84A5F) else CyberAmber
    Row(
        modifier = modifier
            .testTag("frame_drop_alert_banner")
            .clip(RoundedCornerShape(999.dp))
            .background(ObsidianVoid.copy(alpha = 0.88f))
            .border(0.9.dp, color.copy(alpha = 0.72f), RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Rounded.WarningAmber, contentDescription = "Frame drop risk", tint = color, modifier = Modifier.size(13.dp))
        Text(
            text = "Drop Risk: ${riskLevel.label} • Fix 1-Tap",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp),
            color = TextPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onMitigateOneTap() }
                .padding(horizontal = 3.dp, vertical = 1.dp)
                .testTag("frame_drop_banner_open")
        )
        Text(
            text = "Snooze",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp),
            color = color,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onSnooze() }
                .padding(horizontal = 4.dp, vertical = 1.dp)
                .testTag("frame_drop_banner_snooze")
        )
    }
}

@Composable
internal fun OverlayPluginTimersBar(
    accent: Color,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    var buffLeft by remember { mutableIntStateOf(0) }
    var buffRunning by remember { mutableStateOf(false) }
    var turtleLeft by remember { mutableIntStateOf(0) }
    var turtleRunning by remember { mutableStateOf(false) }
    var lordLeft by remember { mutableIntStateOf(0) }
    var lordRunning by remember { mutableStateOf(false) }

    LaunchedEffect(buffRunning, turtleRunning, lordRunning) {
        while (buffRunning || turtleRunning || lordRunning) {
            delay(1000L)
            if (buffRunning && buffLeft > 0) {
                buffLeft -= 1
                if (buffLeft == 0) buffRunning = false
            }
            if (turtleRunning && turtleLeft > 0) {
                turtleLeft -= 1
                if (turtleLeft == 0) turtleRunning = false
            }
            if (lordRunning && lordLeft > 0) {
                lordLeft -= 1
                if (lordLeft == 0) lordRunning = false
            }
        }
    }

    Column(
        modifier = modifier
            .testTag("overlay_plugin_timers_bar")
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF101117))
            .border(1.dp, accent.copy(alpha = 0.55f), shape)
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
                Text(
                    text = "PLUGIN TIMERS • MANUAL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    ),
                    color = Color(0xFF9699A5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PluginCountdownChip(
                label = "Buff",
                defaultSec = 90,
                secondsLeft = buffLeft,
                isRunning = buffRunning,
                accent = accent,
                shape = shape,
                testTag = "overlay_timer_buff",
                resetTag = "overlay_timer_buff_reset",
                modifier = Modifier.weight(1f),
                onToggleStartPause = {
                    if (buffLeft == 0) {
                        buffLeft = 90
                        buffRunning = true
                    } else {
                        buffRunning = !buffRunning
                    }
                },
                onReset = {
                    buffRunning = false
                    buffLeft = 0
                }
            )
            PluginCountdownChip(
                label = "Turtle",
                defaultSec = 120,
                secondsLeft = turtleLeft,
                isRunning = turtleRunning,
                accent = CyberAmber,
                shape = shape,
                testTag = "overlay_timer_turtle",
                resetTag = "overlay_timer_turtle_reset",
                modifier = Modifier.weight(1f),
                onToggleStartPause = {
                    if (turtleLeft == 0) {
                        turtleLeft = 120
                        turtleRunning = true
                    } else {
                        turtleRunning = !turtleRunning
                    }
                },
                onReset = {
                    turtleRunning = false
                    turtleLeft = 0
                }
            )
            PluginCountdownChip(
                label = "Lord",
                defaultSec = 180,
                secondsLeft = lordLeft,
                isRunning = lordRunning,
                accent = Color(0xFF00B8FF),
                shape = shape,
                testTag = "overlay_timer_lord",
                resetTag = "overlay_timer_lord_reset",
                modifier = Modifier.weight(1f),
                onToggleStartPause = {
                    if (lordLeft == 0) {
                        lordLeft = 180
                        lordRunning = true
                    } else {
                        lordRunning = !lordRunning
                    }
                },
                onReset = {
                    lordRunning = false
                    lordLeft = 0
                }
            )
        }
    }
}

@Composable
private fun PluginCountdownChip(
    label: String,
    defaultSec: Int,
    secondsLeft: Int,
    isRunning: Boolean,
    accent: Color,
    shape: Shape,
    testTag: String,
    resetTag: String,
    modifier: Modifier = Modifier,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit
) {
    val active = secondsLeft > 0
    val displayTime = if (active) {
        String.format(Locale.US, "%d:%02d", secondsLeft / 60, secondsLeft % 60)
    } else {
        "${defaultSec}s"
    }
    Column(
        modifier = modifier
            .testTag(testTag)
            .clip(shape)
            .background(if (active) accent.copy(alpha = 0.20f) else Color(0xFF151822))
            .border(if (active) 1.2.dp else 1.dp, if (active) accent else CyberBorder.copy(alpha = 0.6f), shape)
            .clickable { onToggleStartPause() }
            .padding(horizontal = 3.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (active) Color.White else Color(0xFF9699A5),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = displayTime,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = if (active) accent else Color.White,
            maxLines = 1
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pause $label timer" else "Start $label timer",
                tint = if (active) accent else Color(0xFF9699A5),
                modifier = Modifier.size(11.dp)
            )
            if (active) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset $label timer",
                    tint = Color(0xFF9699A5),
                    modifier = Modifier
                        .testTag(resetTag)
                        .size(11.dp)
                        .clickable { onReset() }
                )
            }
        }
    }
}

internal data class DockToolTile(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val testTag: String,
    val badgeText: String? = null,
    val accent: Color = Color(0xFFFF1E3C),
    val onClick: () -> Unit
)
