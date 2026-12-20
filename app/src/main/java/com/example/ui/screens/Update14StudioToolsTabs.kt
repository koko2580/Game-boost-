package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.GameVisualFilterPreset
import com.example.data.LiveNetworkMonitorSnapshot
import com.example.data.PrivateDnsPreset
import com.example.data.SensitivityGamePreset
import com.example.data.SensitivityProfileTier
import com.example.data.TouchHzStats
import com.example.data.Update14SensitivityCalculator
import com.example.data.Update14VisualFilterMath
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Tab 2: #7 Live Ping & Packet-Loss Graph + Private DNS Preset Hub
// ---------------------------------------------------------------------------

@Composable
internal fun LiveNetworkDnsTab(
    settings: GameTurboSettings,
    snapshot: LiveNetworkMonitorSnapshot,
    onStartProbe: () -> Unit,
    onStopProbe: () -> Unit,
    onClearSamples: () -> Unit,
    onSelectDnsPreset: (PrivateDnsPreset) -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenPrivateDnsSettings: () -> Unit
) {
    val activeDns = settings.v14PrivateDnsPreset
    val qualityColor = when (snapshot.qualityLabel) {
        "EXCELLENT" -> EmeraldBright
        "GOOD" -> ElectricCyan
        "LOSS ALERT", "OFFLINE / LOSS" -> CrimsonBright
        "SPIKY" -> CyberAmber
        else -> TextSecondary
    }

    StudioCard(title = "LIVE PING & PACKET-LOSS GRAPH", accent = ElectricCyan) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = snapshot.currentPingMs?.let { "$it ms" } ?: if (snapshot.isProbing) "PROBING..." else "IDLE",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = qualityColor
                )
                Text(
                    text = "Target: ${activeDns.label} (${activeDns.ipDisplay}:53)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Text(
                text = snapshot.qualityLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = qualityColor
            )
        }

        // Real-time TCP RTT Sparkline Graph
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF060A14))
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            if (snapshot.samples.isEmpty()) {
                Text(
                    text = "Tap Start Probe to measure real TCP ping, jitter & packet loss",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxPing = (snapshot.samples.mapNotNull { it.pingMs }.maxOrNull() ?: 120).coerceAtLeast(100)
                    val stepX = if (snapshot.samples.size > 1) size.width / (snapshot.samples.size - 1) else size.width
                    val gridY = size.height / 2f
                    drawLine(
                        color = Color(0x33FFFFFF),
                        start = Offset(0f, gridY),
                        end = Offset(size.width, gridY),
                        strokeWidth = 1f
                    )
                    val path = Path()
                    var hasPrev = false
                    snapshot.samples.forEachIndexed { idx, sample ->
                        val x = idx * stepX
                        val ms = sample.pingMs
                        if (ms == null) {
                            drawLine(
                                color = CrimsonBright,
                                start = Offset(x, size.height * 0.12f),
                                end = Offset(x, size.height * 0.92f),
                                strokeWidth = 3f
                            )
                            hasPrev = false
                        } else {
                            val norm = (ms.toFloat() / maxPing.toFloat()).coerceIn(0f, 1f)
                            val y = size.height - (norm * (size.height - 14f)) - 7f
                            if (!hasPrev) {
                                path.moveTo(x, y)
                                hasPrev = true
                            } else {
                                path.lineTo(x, y)
                            }
                            drawCircle(
                                color = if (ms <= 55) EmeraldBright else if (ms <= 110) CyberAmber else CrimsonBright,
                                radius = 4f,
                                center = Offset(x, y)
                            )
                        }
                    }
                    drawPath(
                        path = path,
                        color = ElectricCyan,
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MetricPill("Avg", if (snapshot.avgPingMs > 0) "${snapshot.avgPingMs}ms" else "--", TextPrimary)
            MetricPill("Jitter", if (snapshot.samples.isNotEmpty()) "${snapshot.jitterMs}ms" else "--", CyberAmber)
            MetricPill("Loss", "${snapshot.packetLossPercent}%", if (snapshot.packetLossPercent > 0) CrimsonBright else EmeraldBright)
            MetricPill("Peak", if (snapshot.maxPingMs > 0) "${snapshot.maxPingMs}ms" else "--", ElectricCyan)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { if (snapshot.isProbing) onStopProbe() else onStartProbe() },
                modifier = Modifier.weight(1f).testTag("v14_ping_probe_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (snapshot.isProbing) CrimsonBright else ElectricCyan,
                    contentColor = ObsidianVoid
                )
            ) {
                Icon(
                    imageVector = if (snapshot.isProbing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (snapshot.isProbing) "Stop Probe" else "Start Probe", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onClearSamples) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Clear samples", modifier = Modifier.size(18.dp))
            }
        }
    }

    StudioCard(title = "PRIVATE DNS PRESET HUB (NO ROOT)", accent = EmeraldBright) {
        Text(
            text = "Pick a low-latency DNS provider, copy its hostname, then paste into Android Settings → Network → Private DNS.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrivateDnsPreset.entries.forEach { preset ->
                SelectableChip(
                    label = "${preset.label} (${preset.ipDisplay})",
                    selected = activeDns == preset,
                    accent = EmeraldBright,
                    onClick = { onSelectDnsPreset(preset) }
                )
            }
        }
        CodeBox(text = activeDns.hostname)
        Text(text = activeDns.tagline, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onCopyText("Private DNS Hostname", activeDns.hostname) },
                modifier = Modifier.weight(1f).testTag("v14_copy_dns_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianVoid)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Hostname", fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenPrivateDnsSettings,
                modifier = Modifier.weight(1f).testTag("v14_open_dns_settings_btn")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("DNS Settings", maxLines = 1)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Tab 3: #8 Touch Sampling Rate (Hz) Meter, Gyro Calibration & Sens Calculator
// ---------------------------------------------------------------------------

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun TouchGyroSensitivityTab(
    onCopyText: (String, String) -> Unit
) {
    val context = LocalContext.current
    var touchStats by remember { mutableStateOf(TouchHzStats()) }
    var lastEventTimeMs by remember { mutableLongStateOf(0L) }

    // Real Gyroscope sensor state + zero-drift calibration offsets
    var gyroAvailable by remember { mutableStateOf(false) }
    var rawX by remember { mutableFloatStateOf(0f) }
    var rawY by remember { mutableFloatStateOf(0f) }
    var rawZ by remember { mutableFloatStateOf(0f) }
    var biasX by remember { mutableFloatStateOf(0f) }
    var biasY by remember { mutableFloatStateOf(0f) }
    var biasZ by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyro = sm?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        gyroAvailable = gyro != null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                rawX = event.values[0]
                rawY = event.values[1]
                rawZ = event.values[2]
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (gyro != null) {
            sm.registerListener(listener, gyro, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose {
            sm?.unregisterListener(listener)
        }
    }

    var selectedGame by remember { mutableStateOf(SensitivityGamePreset.PUBGM) }
    var selectedTier by remember { mutableStateOf(SensitivityProfileTier.BALANCED) }
    var baseCam by remember(selectedGame) { mutableIntStateOf(selectedGame.baseDefault) }
    val sensEntries = remember(selectedGame, selectedTier, baseCam) {
        Update14SensitivityCalculator.compute(selectedGame, selectedTier, baseCam)
    }

    StudioCard(title = "REAL TOUCH SAMPLING RATE (HZ) METER", accent = ElectricCyan) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF070C17))
                .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .testTag("v14_touch_hz_pad")
                .pointerInteropFilter { ev ->
                    when (ev.actionMasked) {
                        MotionEvent.ACTION_DOWN -> lastEventTimeMs = ev.eventTime
                        MotionEvent.ACTION_MOVE -> {
                            if (lastEventTimeMs > 0L) {
                                val delta = (ev.eventTime - lastEventTimeMs).toFloat()
                                if (delta >= 1.5f) {
                                    touchStats = touchStats.recordDeltaMs(delta)
                                    lastEventTimeMs = ev.eventTime
                                }
                            } else {
                                lastEventTimeMs = ev.eventTime
                            }
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> lastEventTimeMs = 0L
                    }
                    true
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (touchStats.sampleCount > 0) "${touchStats.avgHz} Hz" else "SWIPE FAST HERE",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ElectricCyan
                )
                Text(
                    text = if (touchStats.sampleCount > 0) {
                        "Latency ~${String.format(Locale.US, "%.1f", touchStats.latencyMs)} ms • ${touchStats.sampleCount} samples"
                    } else {
                        "Drag finger rapidly across this pad to sample real Hz"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MetricPill("Avg Hz", "${touchStats.avgHz}", ElectricCyan)
            MetricPill("Peak Hz", "${touchStats.peakHz}", EmeraldBright)
            MetricPill("Interval", "${String.format(Locale.US, "%.1f", touchStats.latencyMs)}ms", CyberAmber)
            OutlinedButton(
                onClick = {
                    touchStats = TouchHzStats()
                    lastEventTimeMs = 0L
                }
            ) {
                Text("Reset", fontSize = 11.sp)
            }
        }
    }

    StudioCard(title = "GYROSCOPE MONITOR & ZERO-DRIFT CALIBRATION", accent = EmeraldBright) {
        if (!gyroAvailable) {
            Text(
                text = "No hardware Gyroscope sensor detected on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            val calX = rawX - biasX
            val calY = rawY - biasY
            val calZ = rawZ - biasZ
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricPill("X (Pitch)", String.format(Locale.US, "%.2f", calX), ElectricCyan)
                MetricPill("Y (Roll)", String.format(Locale.US, "%.2f", calY), EmeraldBright)
                MetricPill("Z (Yaw)", String.format(Locale.US, "%.2f", calZ), CyberAmber)
            }
            Text(
                text = "Lay your phone flat and tap Calibrate Zero to remove idle drift bias.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        biasX = rawX
                        biasY = rawY
                        biasZ = rawZ
                    },
                    modifier = Modifier.weight(1f).testTag("v14_gyro_calibrate_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianVoid)
                ) {
                    Text("Calibrate Zero", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        biasX = 0f; biasY = 0f; biasZ = 0f
                    }
                ) {
                    Text("Clear Bias")
                }
            }
        }
    }

    StudioCard(title = "SENSITIVITY CALCULATOR", accent = CyberAmber) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SensitivityGamePreset.entries.forEach { game ->
                SelectableChip(
                    label = game.label,
                    selected = selectedGame == game,
                    accent = CyberAmber,
                    onClick = { selectedGame = game }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SensitivityProfileTier.entries.forEach { tier ->
                SelectableChip(
                    label = tier.label,
                    selected = selectedTier == tier,
                    accent = ElectricCyan,
                    onClick = { selectedTier = tier }
                )
            }
        }
        Text("Base Camera Scale: $baseCam", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Slider(
            value = baseCam.toFloat(),
            onValueChange = { baseCam = it.roundToInt() },
            valueRange = 40f..160f
        )
        sensEntries.forEach { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(CyberElevated)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(entry.label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Text(
                    text = "${entry.value}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CyberAmber
                )
            }
        }
        Button(
            onClick = {
                val formatted = buildString {
                    appendLine("${selectedGame.label} (${selectedTier.label}):")
                    sensEntries.forEach { appendLine("- ${it.label}: ${it.value}%") }
                }
                onCopyText("${selectedGame.label} Sensitivity", formatted)
            },
            modifier = Modifier.fillMaxWidth().testTag("v14_copy_sens_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberAmber, contentColor = ObsidianVoid)
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Copy Sensitivity Preset", fontWeight = FontWeight.Bold)
        }
    }
}

// ---------------------------------------------------------------------------
// Tab 4: #9 Game Visual Filter & Smart Night Eye Shield
// ---------------------------------------------------------------------------

@Composable
internal fun VisualFilterEyeShieldTab(
    settings: GameTurboSettings,
    onUpdateFilter: (GameVisualFilterPreset?, Float?, Float?, Float?) -> Unit
) {
    val active = settings.v14VisualFilterPreset
    val previewColor = Update14VisualFilterMath.computeFilterColor(
        preset = active,
        warmth = settings.v14FilterWarmth,
        dimmer = settings.v14FilterDimmer,
        opacity = settings.v14FilterOpacity
    )

    StudioCard(title = "LIVE GAME VISUAL FILTER & EYE SHIELD", accent = CyberAmber) {
        Text(
            text = "Applies a non-blocking, touch-through tint layer in Turbo X and the Floating Game Overlay. Safely capped at 55% opacity so your screen never goes dark.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        // Live preview card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1D2C44))
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF4CA9FF)))
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF46D98B)))
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFC14A)))
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFF4D6D)))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(previewColor)
            )
            Text(
                text = "PREVIEW: ${active.label.uppercase(Locale.US)}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameVisualFilterPreset.entries.forEach { preset ->
                SelectableChip(
                    label = preset.label,
                    selected = active == preset,
                    accent = if (preset == GameVisualFilterPreset.OFF) TextSecondary else CyberAmber,
                    modifier = Modifier.testTag("v14_filter_preset_${preset.name}"),
                    onClick = { onUpdateFilter(preset, null, null, null) }
                )
            }
        }
        Text(text = active.description, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }

    if (active != GameVisualFilterPreset.OFF) {
        StudioCard(title = "FINE TUNE INTENSITY (SAFE CAP ≤ 55%)", accent = ElectricCyan) {
            Text("Warmth (Blue-Light Cut): ${(settings.v14FilterWarmth * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
            Slider(
                value = settings.v14FilterWarmth,
                onValueChange = { onUpdateFilter(null, it, null, null) },
                valueRange = 0f..1f
            )
            Text("Night Dimmer: ${(settings.v14FilterDimmer * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
            Slider(
                value = settings.v14FilterDimmer,
                onValueChange = { onUpdateFilter(null, null, it, null) },
                valueRange = 0f..0.45f
            )
            Text("Filter Opacity: ${(settings.v14FilterOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
            Slider(
                value = settings.v14FilterOpacity,
                onValueChange = { onUpdateFilter(null, null, null, it) },
                valueRange = 0f..0.55f
            )
            OutlinedButton(
                onClick = { onUpdateFilter(GameVisualFilterPreset.OFF, 0f, 0f, 0f) },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Text("Turn Off Filter")
            }
        }
    }
}
