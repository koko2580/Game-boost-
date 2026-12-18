package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrosshairSlotProfile
import com.example.data.CrosshairStyle
import com.example.data.HardwareTelemetry
import com.example.data.NetworkRadarSnapshot
import com.example.data.SoundboardCatalog
import com.example.data.TacticalTimerItem
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

/**
 * #11 Lockable & Opacity-Adjustable Floating Mini Telemetry Pill
 */
@Composable
fun LockableFloatingTelemetryMiniPill(
    telemetry: HardwareTelemetry,
    locked: Boolean,
    opacity: Float,
    accentColor: Color,
    onOpenOverlay: () -> Unit,
    onToggleLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val dragMod = if (locked) {
        Modifier
    } else {
        Modifier.pointerInput(locked) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                offsetX = (offsetX + dragAmount.x).coerceIn(-180f, 180f)
                offsetY = (offsetY + dragAmount.y).coerceIn(-120f, 240f)
            }
        }
    }

    Row(
        modifier = modifier
            .safeDrawingPadding()
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .alpha(opacity.coerceIn(0.35f, 1f))
            .then(dragMod)
            .clip(RoundedCornerShape(999.dp))
            .background(ObsidianVoid.copy(alpha = 0.88f))
            .border(1.dp, accentColor.copy(alpha = 0.72f), RoundedCornerShape(999.dp))
            .clickable { onOpenOverlay() }
            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
            .testTag("v13_floating_mini_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val fpsText = if (telemetry.actualFps > 0) "${telemetry.actualFps}FPS" else "LIVE"
        val tempText = "${telemetry.batteryTempCelsius.toInt().coerceAtLeast(25)}°C"
        val pingText = telemetry.pingMs?.let { "${it}ms" } ?: "--ms"
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (telemetry.batteryTempCelsius >= 40f) CyberAmber else EmeraldBright)
        )
        Text(
            text = "$fpsText • $tempText • $pingText",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp
            ),
            color = TextPrimary
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(if (locked) accentColor.copy(alpha = 0.22f) else MidnightSurface)
                .clickable { onToggleLock() }
                .padding(5.dp)
                .testTag("v13_floating_pill_lock_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                contentDescription = if (locked) "Unlock floating pill" else "Lock floating pill",
                tint = if (locked) accentColor else TextSecondary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

/**
 * #15 Floating MOBA / BR Tactical Objective Countdown Bubble
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingMobaTimerBubble(
    timers: List<TacticalTimerItem>,
    accentColor: Color,
    onToggleTimer: (String) -> Unit,
    onResetTimer: (String) -> Unit,
    onCloseBubble: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (timers.isEmpty()) return
    var selectedIdx by remember { mutableIntStateOf(0) }
    val activeOrFirst = timers.firstOrNull { it.isRunning } ?: timers[selectedIdx % timers.size]
    val secs = if (activeOrFirst.remainingSeconds > 0 || activeOrFirst.isRunning) {
        activeOrFirst.remainingSeconds
    } else {
        activeOrFirst.durationSeconds
    }
    val bubbleAccent = Color(activeOrFirst.accentHex)

    Row(
        modifier = modifier
            .safeDrawingPadding()
            .clip(RoundedCornerShape(999.dp))
            .background(ObsidianVoid.copy(alpha = 0.90f))
            .border(1.1.dp, bubbleAccent.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
            .combinedClickable(
                onClick = { onToggleTimer(activeOrFirst.id) },
                onLongClick = { onResetTimer(activeOrFirst.id) }
            )
            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
            .testTag("v13_moba_timer_bubble"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = "Objective Timer",
            tint = if (activeOrFirst.isRunning) EmeraldBright else bubbleAccent,
            modifier = Modifier.size(13.dp)
        )
        Column {
            Text(
                text = "${activeOrFirst.label} • ${String.format(Locale.US, "%02d:%02d", secs / 60, secs % 60)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp
                ),
                color = if (activeOrFirst.isRunning) EmeraldBright else TextPrimary
            )
            Text(
                text = if (activeOrFirst.isRunning) "RUNNING • TAP PAUSE" else "TAP START • NEXT ->",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = TextSecondary,
                modifier = Modifier.clickable {
                    selectedIdx = (selectedIdx + 1) % timers.size
                }
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(MidnightSurface)
                .clickable { onCloseBubble() }
                .padding(5.dp)
                .testTag("v13_moba_bubble_close_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Hide Timer Bubble",
                tint = accentColor,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

/**
 * #17 Compact 1-Row Soundboard SFX Trigger Strip for Voice Overlay Drawer
 */
@Composable
fun OverlaySoundboardStrip(
    onPlayClip: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("overlay_soundboard_strip"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = "Soundboard SFX",
            tint = CyberAmber,
            modifier = Modifier.size(12.dp)
        )
        SoundboardCatalog.clips.forEach { clip ->
            val color = Color(clip.accentHex)
            Box(
                modifier = Modifier
                    .testTag("overlay_sfx_${clip.id}")
                    .clip(RoundedCornerShape(7.dp))
                    .background(color.copy(alpha = 0.16f))
                    .border(0.8.dp, color.copy(alpha = 0.72f), RoundedCornerShape(7.dp))
                    .clickable { onPlayClip(clip.id) }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Text(
                    text = clip.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp
                    ),
                    color = color,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * #12 Crosshair 3-Slot Switcher + #10 Live Network Radar + #15 MOBA Timers Compact Overlay Strip
 */
@Composable
fun OverlayTacticalExtensionStrip(
    activeStyle: CrosshairStyle,
    crosshairSlots: List<CrosshairSlotProfile>,
    tacticalTimers: List<TacticalTimerItem>,
    networkRadar: NetworkRadarSnapshot,
    mobaBubbleVisible: Boolean,
    onApplyCrosshairSlot: (Int) -> Unit,
    onSaveCrosshairSlot: (Int) -> Unit,
    onToggleTimer: (String) -> Unit,
    onToggleMobaBubble: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overlay_tactical_extension_strip")
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF101421))
            .border(0.7.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(11.dp))
            crosshairSlots.forEach { slot ->
                val active = activeStyle == slot.style && activeStyle != CrosshairStyle.NONE
                Row(
                    modifier = Modifier
                        .testTag("overlay_crosshair_slot_${slot.slotIndex}")
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) ElectricCyan.copy(alpha = 0.22f) else MidnightSurface)
                        .border(0.7.dp, if (active) ElectricCyan else CyberBorder, RoundedCornerShape(6.dp))
                        .clickable { onApplyCrosshairSlot(slot.slotIndex) }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = slot.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                        color = if (active) ElectricCyan else TextPrimary
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MidnightSurface)
                    .border(0.7.dp, CyberBorder, RoundedCornerShape(6.dp))
                    .clickable { onSaveCrosshairSlot(0) }
                    .padding(horizontal = 5.dp, vertical = 3.dp)
                    .testTag("overlay_crosshair_save_slot0")
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save Crosshair Slot 1", tint = CyberAmber, modifier = Modifier.size(11.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(EmeraldBright.copy(alpha = 0.14f))
                    .border(0.7.dp, EmeraldBright.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .testTag("overlay_network_radar_badge"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Rounded.NetworkCheck, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(10.dp))
                Text(
                    text = "${networkRadar.stabilityScore}% • ${networkRadar.jitterMs}ms jit",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    color = EmeraldBright
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (mobaBubbleVisible) CyberAmber.copy(alpha = 0.22f) else MidnightSurface)
                    .border(0.7.dp, if (mobaBubbleVisible) CyberAmber else CyberBorder, RoundedCornerShape(6.dp))
                    .clickable { onToggleMobaBubble() }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .testTag("overlay_toggle_moba_bubble_btn")
            ) {
                Text(
                    text = if (mobaBubbleVisible) "Bubble ON" else "Bubble",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    color = if (mobaBubbleVisible) CyberAmber else TextSecondary
                )
            }
            tacticalTimers.forEach { t ->
                val secs = if (t.remainingSeconds > 0 || t.isRunning) t.remainingSeconds else t.durationSeconds
                val tColor = Color(t.accentHex)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (t.isRunning) tColor.copy(alpha = 0.24f) else MidnightSurface)
                        .border(0.7.dp, if (t.isRunning) tColor else CyberBorder, RoundedCornerShape(6.dp))
                        .clickable { onToggleTimer(t.id) }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("overlay_v13_timer_${t.id}")
                ) {
                    Text(
                        text = "${t.label} ${secs}s",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = if (t.isRunning) tColor else TextPrimary
                    )
                }
            }
        }
    }
}
