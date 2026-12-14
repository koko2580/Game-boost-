package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioFxEngineStatus
import com.example.data.CapabilityStatus
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.StorageRamHealthSnapshot
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

internal enum class Update11PerfTab(val label: String, val icon: ImageVector) {
    COOLING("Cooling", Icons.Rounded.AcUnit),
    ESPORTS("Esports", Icons.Rounded.SportsEsports),
    FPS_60("60 FPS", Icons.Rounded.Speed),
    BOOST("Boost", Icons.Rounded.Bolt),
    DROP_GUARD("Drop Guard", Icons.Rounded.Shield),
    FPS_OPT("FPS Opt", Icons.Rounded.Tune),
    HIGH_FPS("High FPS", Icons.Rounded.GraphicEq),
    AIM_AFK("Aim & AFK", Icons.Rounded.MyLocation),
    AUDIO_PRO("Audio Pro", Icons.Rounded.GraphicEq),
    STORAGE("Storage", Icons.Rounded.Storage)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Update11PerfSuiteSheet(
    visible: Boolean,
    selectedTab: Update11PerfTab,
    onSelectTab: (Update11PerfTab) -> Unit,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    overlayPerfState: GamingOverlayPerfUiState,
    audioFxStatus: AudioFxEngineStatus,
    storageHealth: StorageRamHealthSnapshot,
    accentColor: Color,
    callbacks: OverlayCallbacks,
    onOpen120HzAssistant: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val tempText = if (telemetry.batteryTempCelsius > 0f) {
        String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius)
    } else "N/A"
    val hzText = if (telemetry.displayRefreshRateHz > 0) "${telemetry.displayRefreshRateHz}Hz" else "N/A"
    val sheetSurface = Color(0xFF0A0D16)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.74f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() }
        )
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("perf_suite_sheet_root")
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(sheetSurface)
                .border(1.5.dp, accentColor, RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume clicks inside modal */ }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PERFORMANCE SUITE • PRO MODES",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        ),
                        color = accentColor
                    )
                    Text(
                        text = "$tempText • ${performanceStatus.thermalStatusLabel} • Panel $hzText • RAM ${telemetry.ramUsedPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .testTag("perf_suite_close_btn")
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Performance Suite", tint = Color.White)
                }
            }

            // Wrapped Mode Chips (all modes visible cleanly without horizontal clipping)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Update11PerfTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val hasActiveDot = (tab == Update11PerfTab.COOLING && overlayPerfState.xCoolingEngineActive) ||
                        (tab == Update11PerfTab.ESPORTS && settings.esportsModeEnabled) ||
                        (tab == Update11PerfTab.FPS_60 && settings.fps60StableEnabled) ||
                        (tab == Update11PerfTab.BOOST && settings.performanceBoostActive) ||
                        (tab == Update11PerfTab.DROP_GUARD && settings.frameDropProtectionEnabled)
                    val chipBg = if (selected) {
                        accentColor.copy(alpha = 0.20f).compositeOver(Color(0xFF131723))
                    } else {
                        Color(0xFF151926)
                    }
                    Row(
                        modifier = Modifier
                            .testTag("perf_suite_tab_${tab.name}")
                            .clip(RoundedCornerShape(9.dp))
                            .background(chipBg)
                            .border(
                                width = if (selected) 1.3.dp else 0.9.dp,
                                color = if (selected) accentColor else CyberBorder,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) accentColor else ElectricCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp),
                            color = if (selected) Color.White else TextSecondary,
                            maxLines = 1
                        )
                        if (hasActiveDot) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldBright)
                            )
                        }
                    }
                }
            }

            // Tab Content Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    Update11PerfTab.COOLING -> CoolingTabContent(
                        settings = settings,
                        telemetry = telemetry,
                        performanceStatus = performanceStatus,
                        overlayPerfState = overlayPerfState,
                        callbacks = callbacks
                    )
                    Update11PerfTab.ESPORTS -> EsportsTabContent(
                        settings = settings,
                        accentColor = accentColor,
                        callbacks = callbacks
                    )
                    Update11PerfTab.FPS_60 -> Fps60TabContent(
                        settings = settings,
                        overlayPerfState = overlayPerfState,
                        callbacks = callbacks
                    )
                    Update11PerfTab.BOOST -> BoostTabContent(
                        settings = settings,
                        accentColor = accentColor,
                        callbacks = callbacks
                    )
                    Update11PerfTab.DROP_GUARD -> DropGuardTabContent(
                        settings = settings,
                        overlayPerfState = overlayPerfState,
                        accentColor = accentColor,
                        callbacks = callbacks
                    )
                    Update11PerfTab.FPS_OPT -> FpsOptTabContent(
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        accentColor = accentColor,
                        callbacks = callbacks
                    )
                    Update11PerfTab.HIGH_FPS -> HighFpsTabContent(
                        settings = settings,
                        telemetry = telemetry,
                        overlayPerfState = overlayPerfState,
                        accentColor = accentColor,
                        callbacks = callbacks,
                        onOpen120HzAssistant = onOpen120HzAssistant
                    )
                    Update11PerfTab.AIM_AFK -> AimAndAfkTabContent(
                        settings = settings,
                        accentColor = accentColor,
                        callbacks = callbacks,
                        onDismiss = onDismiss
                    )
                    Update11PerfTab.AUDIO_PRO -> AudioProTabContent(
                        settings = settings,
                        audioFxStatus = audioFxStatus,
                        accentColor = accentColor,
                        callbacks = callbacks
                    )
                    Update11PerfTab.STORAGE -> StorageTabContent(
                        settings = settings,
                        telemetry = telemetry,
                        storageHealth = storageHealth,
                        callbacks = callbacks
                    )
                }
            }
        }
    }
}

@Composable
private fun CoolingTabContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    overlayPerfState: GamingOverlayPerfUiState,
    callbacks: OverlayCallbacks
) {
    val reading = overlayPerfState.latestCoolingReading
    val tempLabel = if (telemetry.batteryTempCelsius > 0f) "${telemetry.batteryTempCelsius}°C" else "N/A"
    val chargeLabel = if (telemetry.isCharging) "Charging" else "Discharging"
    val headroomLabel = reading?.headroomLabel
        ?: performanceStatus.thermalHeadroomSeconds?.let { String.format(Locale.US, "%.2fx", it) }
        ?: "Unavailable"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131723))
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.AcUnit,
            contentDescription = null,
            tint = if (overlayPerfState.xCoolingEngineActive) ElectricCyan else TextSecondary,
            modifier = Modifier.size(34.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("X Cooling Engine", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text(
                    text = if (overlayPerfState.xCoolingEngineActive) "Active" else "Standby",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (overlayPerfState.xCoolingEngineActive) EmeraldBright else TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .border(0.8.dp, CyberBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
            Text(
                text = "Battery: $tempLabel ($chargeLabel)",
                style = MaterialTheme.typography.labelSmall,
                color = CyberAmber
            )
            Text(
                text = "Thermal: ${performanceStatus.thermalStatusLabel} • Headroom: $headroomLabel",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { callbacks.onToggleCoolingEngine(!overlayPerfState.xCoolingEngineActive) },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
            modifier = Modifier.weight(1f).testTag("cooling_toggle_btn")
        ) {
            Text(if (overlayPerfState.xCoolingEngineActive) "Stop X Cooling Engine" else "Start X Cooling Engine", fontSize = 12.sp)
        }
        OutlinedButton(
            onClick = callbacks.onApplyCoolingPrep,
            modifier = Modifier.testTag("cooling_prep_btn")
        ) {
            Text("Cool Prep", fontSize = 12.sp, color = Color.White)
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = callbacks.onOpenDisplaySettings, modifier = Modifier.weight(1f)) {
            Text("Display / Brightness", fontSize = 11.sp, color = TextPrimary, maxLines = 1)
        }
        OutlinedButton(onClick = callbacks.onOpenBatterySaverSettings, modifier = Modifier.weight(1f)) {
            Text("Battery Saver", fontSize = 11.sp, color = TextPrimary, maxLines = 1)
        }
    }

    Text(
        text = "Non-root thermal guide: software cannot add hardware fans. Unplug fast charging if >39°C, lower brightness by 15%, and cap FPS if Thermal reaches HIGH.",
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted
    )
}

@Composable
private fun EsportsTabContent(
    settings: GameTurboSettings,
    accentColor: Color,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131723))
            .border(1.dp, if (settings.esportsModeEnabled) accentColor else CyberBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text("Esports Touch & ADPF Mode", style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(
                "Enables unbuffered touch latency reduction, ADPF hints, Performance CPU profile, and trims background RAM.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = settings.esportsModeEnabled,
            onCheckedChange = callbacks.onToggleEsportsMode,
            colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.35f)),
            modifier = Modifier.testTag("perf_suite_esports_switch")
        )
    }
    Text(
        text = "Disabling restores your exact pre-Esports settings snapshot automatically.",
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted
    )
}

@Composable
private fun Fps60TabContent(
    settings: GameTurboSettings,
    overlayPerfState: GamingOverlayPerfUiState,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131723))
            .border(1.dp, if (settings.fps60StableEnabled) ElectricCyan else CyberBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text("60 FPS Stable Profile (${overlayPerfState.fps60Capability.label})", style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(
                overlayPerfState.fps60Note.ifBlank { "Targets 60Hz Display.Mode + steady frame pacing for cooler play." },
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = settings.fps60StableEnabled,
            onCheckedChange = callbacks.onToggle60FpsStable,
            colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan, checkedTrackColor = ElectricCyan.copy(alpha = 0.35f)),
            modifier = Modifier.testTag("perf_suite_60fps_switch")
        )
    }
}

@Composable
private fun BoostTabContent(
    settings: GameTurboSettings,
    accentColor: Color,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131723))
            .border(1.dp, if (settings.performanceBoostActive) accentColor else CyberBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF0A0D16))
                .border(2.dp, accentColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (settings.performanceBoostActive) "ACTIVE" else "IDLE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text("TURBO X", style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp), color = TextMuted)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Performance Boost", style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(
                settings.lastPerfBoostSummary.ifBlank {
                    "Optimizes Turbo X animations, enables frame pacing + ADPF, clears app temp cache, and requests Android background trim. Never uses fake root actions."
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }

    Button(
        onClick = { callbacks.onTogglePerformanceBoost(!settings.performanceBoostActive) },
        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().testTag("perf_suite_boost_run_btn")
    ) {
        Text(if (settings.performanceBoostActive) "Restore Prior Boost Snapshot" else "Run Performance Boost Now")
    }
}

@Composable
private fun DropGuardTabContent(
    settings: GameTurboSettings,
    overlayPerfState: GamingOverlayPerfUiState,
    accentColor: Color,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131723))
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Drop Guard • ${overlayPerfState.frameDropRisk.level.label}", style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text("Monitors thermals, RAM pressure & frame jitter.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = settings.frameDropProtectionEnabled,
            onCheckedChange = callbacks.onToggleFrameDropProtection,
            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldBright)
        )
    }

    overlayPerfState.frameDropRisk.reasons.forEach { reason ->
        Text("• $reason", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }

    Button(
        onClick = callbacks.onApplyFrameDropMitigation,
        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Mitigate Frame Drops Now (1-Tap)")
    }
}

@Composable
private fun FpsOptTabContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    accentColor: Color,
    callbacks: OverlayCallbacks
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131723))
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Allow Turbo X display preference updates", style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
        Switch(
            checked = settings.fpsOptDisplayConsent,
            onCheckedChange = callbacks.onSetFpsOptDisplayConsent,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accentColor)
        )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(30, 60, 90, 120).forEach { tier ->
            val cap = overlayPerfState.fpsOptimizationStates[tier] ?: CapabilityStatus.UNSUPPORTED
            val selected = settings.fpsOptimizationTarget == tier
            val capColor = when (cap) {
                CapabilityStatus.SUPPORTED, CapabilityStatus.APP_PACING, CapabilityStatus.ACTIVE -> ElectricCyan
                CapabilityStatus.WARNING, CapabilityStatus.REQUIRES_SETTINGS -> CyberAmber
                CapabilityStatus.UNSUPPORTED -> Color(0xFFFF5252)
            }
            val selectedBg = accentColor.copy(alpha = 0.22f).compositeOver(Color(0xFF131723))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("fps_opt_tier_$tier")
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) selectedBg else Color(0xFF131723))
                    .border(1.dp, if (selected) accentColor else CyberBorder, RoundedCornerShape(10.dp))
                    .clickable { callbacks.onSelectFpsOptTarget(if (selected) 0 else tier) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$tier", style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
                Text("FPS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(cap.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = capColor, maxLines = 1, textAlign = TextAlign.Center)
            }
        }
    }

    Text(
        text = "Detected panel rates: ${telemetry.supportedRefreshRates.joinToString("/") { "${it}Hz" }}",
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted
    )
}

@Composable
private fun HighFpsTabContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    overlayPerfState: GamingOverlayPerfUiState,
    accentColor: Color,
    callbacks: OverlayCallbacks,
    onOpen120HzAssistant: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(60, 90, 120).forEach { hz ->
            val cap = overlayPerfState.highFpsStates[hz] ?: CapabilityStatus.UNSUPPORTED
            val active = settings.highFpsModeEnabled && settings.highFpsTargetHz == hz
            val activeBg = accentColor.copy(alpha = 0.22f).compositeOver(Color(0xFF131723))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) activeBg else Color(0xFF131723))
                    .border(1.dp, if (active) accentColor else CyberBorder, RoundedCornerShape(10.dp))
                    .clickable { callbacks.onConfigureHighFps(!active, hz) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${hz}Hz", style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
                Text(cap.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = ElectricCyan)
            }
        }
    }
    OutlinedButton(onClick = onOpen120HzAssistant, modifier = Modifier.fillMaxWidth()) {
        Text("Open 120Hz System Lock Assistant (${telemetry.displayRefreshRateHz}Hz)", color = ElectricCyan, fontSize = 12.sp)
    }
}

@Composable
private fun AimAndAfkTabContent(
    settings: GameTurboSettings,
    accentColor: Color,
    callbacks: OverlayCallbacks,
    onDismiss: () -> Unit
) {
    val activeColorOption = CrosshairColorOption.entries[
        settings.crosshairColorIndex.coerceIn(0, CrosshairColorOption.entries.lastIndex)
    ]
    val previewColor = Color(activeColorOption.hexArgb)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(94.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.radialGradient(listOf(previewColor.copy(alpha = 0.14f), ObsidianVoid)))
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 18.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(CyberBorder.copy(alpha = 0.22f), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(CyberBorder.copy(alpha = 0.22f), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
        }
        if (settings.crosshairStyle != CrosshairStyle.NONE) {
            CrosshairOverlay(
                style = settings.crosshairStyle,
                colorIndex = settings.crosshairColorIndex,
                sizeDp = settings.crosshairSizeDp,
                opacity = settings.crosshairOpacity,
                offsetX = settings.crosshairOffsetX,
                offsetY = settings.crosshairOffsetY
            )
        }
        Text(
            text = "${settings.crosshairStyle.label} • ${activeColorOption.label} • ${settings.crosshairSizeDp.toInt()}dp • (${settings.crosshairOffsetX}, ${settings.crosshairOffsetY})",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
        )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CrosshairStyle.entries.forEach { style ->
            val selected = settings.crosshairStyle == style
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) accentColor.copy(alpha = 0.24f) else Color(0xFF151926))
                    .border(1.dp, if (selected) accentColor else CyberBorder, RoundedCornerShape(9.dp))
                    .clickable { callbacks.onSelectCrosshairStyle(style) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(style.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Reticle Color", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CrosshairColorOption.entries.forEachIndexed { idx, opt ->
                val selected = settings.crosshairColorIndex == idx
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(opt.hexArgb))
                        .border(if (selected) 2.5.dp else 1.dp, Color.White.copy(alpha = if (selected) 1f else 0.4f), CircleShape)
                        .clickable { callbacks.onUpdateCrosshairConfig(idx, null, null, null, null) }
                )
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { callbacks.onToggleEdgeMistouchGuard(!settings.edgeMistouchGuard) },
            modifier = Modifier.weight(1f)
        ) {
            Text(if (settings.edgeMistouchGuard) "Edge Guard: ON" else "Edge Guard: OFF", fontSize = 11.sp, color = Color.White)
        }
        Button(
            onClick = {
                onDismiss()
                callbacks.onSetAfkDimmerActive(true)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2234)),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Rounded.Brightness2, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("AFK OLED Dim", fontSize = 11.sp, color = Color.White)
        }
    }
}

@Composable
private fun AudioProTabContent(
    settings: GameTurboSettings,
    audioFxStatus: AudioFxEngineStatus,
    accentColor: Color,
    callbacks: OverlayCallbacks
) {
    Text("Audio Engine: ${audioFxStatus.engineType}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        EqPreset.entries.forEach { preset ->
            val selected = settings.eqPreset == preset
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) accentColor.copy(alpha = 0.24f) else Color(0xFF151926))
                    .border(1.dp, if (selected) accentColor else CyberBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        callbacks.onApplyAudioPro(
                            preset != EqPreset.OFF,
                            preset,
                            settings.footstepsBoostDb,
                            settings.audioLimiterEnabled
                        )
                    }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(preset.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = callbacks.onPlayAudioTestTone,
            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
            modifier = Modifier.weight(1f)
        ) {
            Text("Play Test Tone", fontSize = 11.sp)
        }
        OutlinedButton(onClick = callbacks.onOpenSoundSettings, modifier = Modifier.weight(1f)) {
            Text("Sound Settings", fontSize = 11.sp, color = Color.White)
        }
    }
}

@Composable
private fun StorageTabContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    storageHealth: StorageRamHealthSnapshot,
    callbacks: OverlayCallbacks
) {
    Text(
        text = "RAM: ${telemetry.ramUsedPercent}% (${telemetry.ramAvailableMb} MB free) • Pressure: ${storageHealth.pressureLevel.label}",
        style = MaterialTheme.typography.labelMedium,
        color = ElectricCyan
    )
    Text(
        text = if (settings.lastStorageFreedKb > 0L) "Last cleanup freed ${settings.lastStorageFreedKb} KB" else storageHealth.advice,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)() },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = Color.Black),
            modifier = Modifier.weight(1f)
        ) {
            Text("1-Tap Clean & Boost", fontSize = 11.sp)
        }
        OutlinedButton(onClick = callbacks.onOpenAppSettings, modifier = Modifier.weight(1f)) {
            Text("App Manager", fontSize = 11.sp, color = Color.White)
        }
    }
}
