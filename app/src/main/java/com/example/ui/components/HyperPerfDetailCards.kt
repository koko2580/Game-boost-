package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BandwidthSpikeReport
import com.example.data.ChargeHeatAdvice
import com.example.data.CpuMode
import com.example.data.DnsBenchmarkResult
import com.example.data.EqPreset
import com.example.data.FrameStabilityMetrics
import com.example.data.GameTurboSettings
import com.example.data.InstalledAppInfo
import com.example.data.PerGameEngineProfile
import com.example.data.RamHogAppInfo
import com.example.data.ShaderWarmupReport
import com.example.data.TouchRateMeasurement
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun HyperCardContainer(
    title: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    content: @Composable () -> Unit
) {
    val shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .glassmorphicHoloCard(accentColor, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        content()
    }
}

@Composable
fun PerGameProfileCard(
    addedGames: List<InstalledAppInfo>,
    selectedGamePackage: String?,
    profiles: Map<String, PerGameEngineProfile>,
    supportedRates: List<Int>,
    accentColor: Color,
    onSaveProfile: (PerGameEngineProfile) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    val targetGame = addedGames.find { it.packageName == selectedGamePackage } ?: addedGames.firstOrNull()
    val pkg = targetGame?.packageName
    val existing = pkg?.let { profiles[it] }

    var draftCpu by remember(pkg, existing) { mutableStateOf(existing?.cpuMode ?: CpuMode.ACCELERATION) }
    var draftFps by remember(pkg, existing) { mutableIntStateOf(existing?.targetFps ?: (supportedRates.maxOrNull() ?: 120)) }
    var draftEq by remember(pkg, existing) { mutableStateOf(existing?.eqPreset ?: EqPreset.FPS_FOOTSTEPS) }
    var draftTouch by remember(pkg, existing) { mutableStateOf(existing?.reduceTouchLatency ?: true) }
    var draftWifi by remember(pkg, existing) { mutableStateOf(existing?.wifiLowLatencyLock ?: true) }
    var draftOled by remember(pkg, existing) { mutableStateOf(existing?.oledThermalSaver ?: false) }

    HyperCardContainer(
        title = "#1 Per-Game Custom Engine Profile",
        badge = if (existing != null) "CUSTOM ARMED" else "AUTO-SWITCH",
        icon = Icons.Rounded.SportsEsports,
        accentColor = accentColor,
        testTag = "hyper_card_per_game_profile"
    ) {
        if (pkg == null) {
            Text(
                text = "Add at least one game to assign custom per-game FPS, Audio EQ, Wi-Fi Lock & Touch settings.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            Text(
                text = "Target: ${targetGame.appName} (${profiles.size} saved profiles)",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            // CPU Mode selector (2x2 clean grid)
            val cpuOptions = listOf(
                CpuMode.ENERGY_SAVING to "Battery Save",
                CpuMode.BALANCED to "Balanced",
                CpuMode.ACCELERATION to "Performance",
                CpuMode.MAX_PERFORMANCE to "Max Perf"
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cpuOptions.chunked(2).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowItems.forEach { (mode, label) ->
                            val sel = draftCpu == mode
                            ChoiceChip(
                                label = label,
                                selected = sel,
                                accent = accentColor,
                                onClick = { draftCpu = mode },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            // Target FPS selector
            val fpsChoices = (listOf(60, 90, 120, 144).filter { it <= (supportedRates.maxOrNull() ?: 120).coerceAtLeast(90) })
                .ifEmpty { listOf(60, 90, 120) }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                fpsChoices.forEach { hz ->
                    ChoiceChip(
                        label = "${hz}Hz",
                        selected = draftFps == hz,
                        accent = ElectricCyan,
                        onClick = { draftFps = hz },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            // Audio EQ preset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EqPreset.entries.forEach { preset ->
                    ChoiceChip(
                        label = preset.label,
                        selected = draftEq == preset,
                        accent = EmeraldBright,
                        onClick = { draftEq = preset }
                    )
                }
            }
            // Quick flags
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChoiceChip("Low-Lag Touch", draftTouch, accentColor, { draftTouch = !draftTouch }, Modifier.weight(1f))
                ChoiceChip("Wi-Fi Lock", draftWifi, ElectricCyan, { draftWifi = !draftWifi }, Modifier.weight(1f))
                ChoiceChip("OLED Saver", draftOled, CyberAmber, { draftOled = !draftOled }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSaveProfile(
                            PerGameEngineProfile(
                                packageName = pkg,
                                cpuMode = draftCpu,
                                targetFps = draftFps,
                                eqPreset = draftEq,
                                reduceTouchLatency = draftTouch,
                                wifiLowLatencyLock = draftWifi,
                                oledThermalSaver = draftOled
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("save_per_game_profile_btn")
                ) {
                    Text("SAVE PROFILE", fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold)
                }
                if (existing != null) {
                    OutlinedButton(
                        onClick = { onDeleteProfile(pkg) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_per_game_profile_btn")
                    ) {
                        Text("CLEAR", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun ShaderWarmupCard(
    report: ShaderWarmupReport,
    warming: Boolean,
    autoWarmOnLaunch: Boolean,
    onToggleAutoWarm: (Boolean) -> Unit,
    onRunWarmup: () -> Unit
) {
    HyperCardContainer(
        title = "#10 Shader Pre-Warm & ART Profile",
        badge = if (report.eglWarmedUp) "${report.compiledPrograms} SHADERS WARM" else "READY",
        icon = Icons.Rounded.Bolt,
        accentColor = ElectricCyan,
        testTag = "hyper_card_shader_warmup"
    ) {
        Text(
            text = "ART Status: ${report.artProfileStatus} • Vulkan: ${if (report.vulkanReady) "Supported" else "OpenGL ES"}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        if (report.eglWarmedUp) {
            Text(
                text = "Compiled ${report.compiledPrograms} EGL pipelines in ${report.durationMs}ms (${report.timestampLabel})",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldBright
            )
        }
        ToggleLine("Auto pre-warm GPU shaders before game launch", autoWarmOnLaunch, ElectricCyan, onToggleAutoWarm, "toggle_auto_shader_warmup")
        Button(
            onClick = onRunWarmup,
            enabled = !warming,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("run_shader_warmup_btn")
        ) {
            Text(
                text = if (warming) "COMPILING SHADERS..." else "WARM SHADERS NOW",
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WifiLockAndDnsCard(
    wifiLockEnabled: Boolean,
    wifiLockActive: Boolean,
    wifiLockModeLabel: String,
    preferredDns: String,
    benchmarks: List<DnsBenchmarkResult>,
    benchmarkRunning: Boolean,
    onToggleWifiLock: (Boolean) -> Unit,
    onRunBenchmark: () -> Unit,
    onSelectDns: (String) -> Unit
) {
    HyperCardContainer(
        title = "#2 Wi-Fi Low-Latency Lock & DNS",
        badge = if (wifiLockActive) "LOCK HELD" else wifiLockModeLabel,
        icon = Icons.Rounded.Wifi,
        accentColor = ElectricCyan,
        testTag = "hyper_card_wifi_dns"
    ) {
        ToggleLine(
            label = "Hold WIFI_MODE_FULL_LOW_LATENCY hardware lock",
            checked = wifiLockEnabled,
            accent = ElectricCyan,
            onCheckedChange = onToggleWifiLock,
            testTag = "toggle_wifi_low_latency_lock"
        )
        Button(
            onClick = onRunBenchmark,
            enabled = !benchmarkRunning,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("run_dns_benchmark_btn")
        ) {
            Icon(Icons.Rounded.Dns, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (benchmarkRunning) "PROBING GAMING DNS..." else "BENCHMARK GAMING DNS",
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            )
        }
        benchmarks.forEach { entry ->
            val selected = entry.ip == preferredDns
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dns_option_${entry.ip}")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) ElectricCyan.copy(alpha = 0.14f) else CyberSlate.copy(alpha = 0.7f))
                    .border(1.dp, if (selected) ElectricCyan else CyberBorder, RoundedCornerShape(10.dp))
                    .clickable { onSelectDns(entry.ip) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(entry.label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text(entry.ip, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                Text(
                    text = when {
                        entry.latencyMs != null -> "${entry.latencyMs} ms"
                        selected -> "SELECTED"
                        else -> "PROBE"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = if (entry.latencyMs != null) EmeraldBright else TextSecondary
                )
            }
        }
    }
}

@Composable
fun BandwidthGuardCard(
    enabled: Boolean,
    report: BandwidthSpikeReport,
    onToggle: (Boolean) -> Unit,
    onScanNow: () -> Unit
) {
    val badgeColor = if (report.spikeDetected) CrimsonTurbo else EmeraldBright
    HyperCardContainer(
        title = "#3 Live Background Bandwidth Guard",
        badge = if (report.spikeDetected) "SPIKE ALERT" else "MONITORING",
        icon = Icons.Rounded.NetworkCheck,
        accentColor = badgeColor,
        testTag = "hyper_card_bandwidth_guard"
    ) {
        ToggleLine("Detect background download / sync spikes", enabled, badgeColor, onToggle, "toggle_bandwidth_guard")
        Text(
            text = "${report.statusLabel} • Down ${report.rxKbPerSec} KB/s • Up ${report.txKbPerSec} KB/s",
            style = MaterialTheme.typography.bodySmall,
            color = if (report.spikeDetected) CrimsonTurbo else TextPrimary
        )
        if (report.activeDataApps.isNotEmpty()) {
            Text(
                text = "Active Bg Services: ${report.activeDataApps.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberAmber
            )
        }
        OutlinedButton(
            onClick = onScanNow,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("scan_bandwidth_btn")
        ) {
            Text("SCAN TRAFFIC DELTA NOW", color = TextPrimary, fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FrameStabilityAndThermalCards(
    settings: GameTurboSettings,
    stability: FrameStabilityMetrics,
    chargeHeatAdvice: ChargeHeatAdvice,
    selfThrottleActive: Boolean,
    onToggleChargeHeat: (Boolean) -> Unit,
    onApplyRecommendedFps: () -> Unit,
    onToggleSelfThrottle: (Boolean) -> Unit,
    onToggleOledSaver: (Boolean, Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // #4 1% Low FPS & Micro-Stutter Jank Analyzer
        HyperCardContainer(
            title = "#4 1% Low FPS & Jank Analyzer",
            badge = stability.bottleneckHint.uppercase(Locale.US),
            icon = Icons.Rounded.Speed,
            accentColor = EmeraldBright,
            testTag = "hyper_card_frame_stability"
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile("AVG FPS", "${stability.avgFps}", ElectricCyan, Modifier.weight(1f))
                MetricTile("1% LOW FPS", "${stability.onePercentLowFps}", EmeraldBright, Modifier.weight(1f), "frame_stability_1pct_low")
                MetricTile("P99 / JANK", "${String.format(Locale.US, "%.1f", stability.p99FrameTimeMs)}ms • ${String.format(Locale.US, "%.0f", stability.jankPercent)}%", CyberAmber, Modifier.weight(1.2f))
            }
        }

        // #6 Smart Charge-Heat Balancer
        val heatColor = if (chargeHeatAdvice.recommendedTargetFps <= 60 && chargeHeatAdvice.tempCelsius >= 38f) CrimsonTurbo else CyberAmber
        HyperCardContainer(
            title = "#6 Charge-Heat & Thermal FPS Balancer",
            badge = chargeHeatAdvice.severityLabel,
            icon = Icons.Rounded.BatteryChargingFull,
            accentColor = heatColor,
            testTag = "hyper_card_charge_heat"
        ) {
            ToggleLine("Auto-balance thermal headroom while charging", settings.chargeHeatBalancerEnabled, heatColor, onToggleChargeHeat, "toggle_charge_heat_balancer")
            Text(
                text = chargeHeatAdvice.actionHint,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            OutlinedButton(
                onClick = onApplyRecommendedFps,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("apply_charge_heat_fps_btn")
            ) {
                Text("APPLY ${chargeHeatAdvice.recommendedTargetFps}Hz SAFE TARGET", color = heatColor, fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold)
            }
        }

        // #7 Self-Throttle & CPU Yield Engine
        HyperCardContainer(
            title = "#7 Turbo X CPU Yield & Self-Throttle",
            badge = if (selfThrottleActive) "5.5s YIELD" else "READY",
            icon = Icons.Rounded.Tune,
            accentColor = ElectricCyan,
            testTag = "hyper_card_self_throttle"
        ) {
            ToggleLine(
                label = "Lower Turbo X background thread priority & polling rate in-game",
                checked = settings.selfThrottleInGameEnabled,
                accent = ElectricCyan,
                onCheckedChange = onToggleSelfThrottle,
                testTag = "toggle_self_throttle_yield"
            )
        }

        // #8 OLED Thermal Power Saver
        HyperCardContainer(
            title = "#8 OLED Thermal Power Saver",
            badge = if (settings.oledThermalSaverEnabled) "-${(settings.oledDimStrength * 100).toInt()}% NIT" else "OFF",
            icon = Icons.Rounded.BrightnessLow,
            accentColor = CyberAmber,
            testTag = "hyper_card_oled_saver"
        ) {
            ToggleLine(
                label = "Lock adaptive brightness wakeups & dim OLED pixel heat",
                checked = settings.oledThermalSaverEnabled,
                accent = CyberAmber,
                onCheckedChange = { onToggleOledSaver(it, settings.oledDimStrength) },
                testTag = "toggle_oled_thermal_saver"
            )
            Text(
                text = "Thermal Dim Curve: ${(settings.oledDimStrength * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Slider(
                value = settings.oledDimStrength,
                onValueChange = { onToggleOledSaver(settings.oledThermalSaverEnabled, it) },
                valueRange = 0.05f..0.35f,
                colors = SliderDefaults.colors(thumbColor = CyberAmber, activeTrackColor = CyberAmber)
            )
        }
    }
}

@Composable
fun RamHogInspectorCard(
    hogs: List<RamHogAppInfo>,
    scanning: Boolean,
    onRefresh: () -> Unit,
    onForceStopApp: (String) -> Unit
) {
    HyperCardContainer(
        title = "#5 Deep RAM Hog Inspector & Force-Stop",
        badge = "${hogs.size} APPS",
        icon = Icons.Rounded.Memory,
        accentColor = CrimsonTurbo,
        testTag = "hyper_card_ram_hogs"
    ) {
        Button(
            onClick = onRefresh,
            enabled = !scanning,
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonTurbo),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("scan_ram_hogs_btn")
        ) {
            Text(if (scanning) "INSPECTING MEMORY..." else "SCAN HEAVY BACKGROUND APPS", fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold)
        }
        if (hogs.isEmpty()) {
            Text(
                text = "Tap scan to inspect real memory PSS usage of running apps (calls & games stay protected).",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            hogs.forEach { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberSlate.copy(alpha = 0.78f))
                        .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(app.appName, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("~${app.estimatedPssMb} MB • ${app.importanceLabel}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    if (app.isProtected) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = "Protected", tint = EmeraldBright, modifier = Modifier.size(14.dp))
                            Text("SAFE", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onForceStopApp(app.packageName) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ram_hog_force_stop_${app.packageName}")
                        ) {
                            Text("FORCE STOP", style = MaterialTheme.typography.labelSmall, color = CrimsonTurbo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TouchPollingLabCard(
    measurement: TouchRateMeasurement,
    edgeDeadzonePx: Int,
    aimCurveGain: Float,
    onRecordTouchSamples: (List<Float>) -> Unit,
    onUpdateCalibration: (Int, Float) -> Unit
) {
    HyperCardContainer(
        title = "#9 Touch Polling Rate (Hz) & Calibrator",
        badge = if (measurement.measuredHz > 0) "${measurement.measuredHz} Hz" else "LIVE PAD",
        icon = Icons.Rounded.TouchApp,
        accentColor = ElectricCyan,
        testTag = "hyper_card_touch_lab"
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile("LIVE TOUCH HZ", if (measurement.measuredHz > 0) "${measurement.measuredHz} Hz" else "--", ElectricCyan, Modifier.weight(1f), "touch_measured_hz_label")
            MetricTile("PEAK HZ", if (measurement.peakHz > 0) "${measurement.peakHz} Hz" else "--", EmeraldBright, Modifier.weight(1f))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .testTag("touch_polling_test_pad")
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.radialGradient(listOf(ElectricCyan.copy(alpha = 0.16f), CyberElevated))
                )
                .border(1.2.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var prevTime = System.nanoTime()
                        val deltas = mutableListOf<Float>()
                        while (true) {
                            val event = awaitPointerEvent()
                            val nowNs = System.nanoTime()
                            val dtMs = (nowNs - prevTime) / 1_000_000f
                            if (dtMs in 1.2f..60f) deltas.add(dtMs)
                            prevTime = nowNs
                            if (deltas.size >= 12) {
                                onRecordTouchSamples(deltas.toList())
                                deltas.clear()
                            }
                            if (event.changes.none { it.pressed }) {
                                if (deltas.isNotEmpty()) onRecordTouchSamples(deltas.toList())
                                break
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SWIPE RAPIDLY HERE TO MEASURE TOUCH HZ",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                color = ElectricCyan
            )
        }
        Text("Edge Deadzone Guard: ${edgeDeadzonePx}px", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Slider(
            value = edgeDeadzonePx.toFloat(),
            onValueChange = { onUpdateCalibration(it.toInt(), aimCurveGain) },
            valueRange = 0f..40f,
            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
        )
        Text("Flick / Aim Curve Gain: ${String.format(Locale.US, "%.2fx", aimCurveGain)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Slider(
            value = aimCurveGain,
            onValueChange = { onUpdateCalibration(edgeDeadzonePx, it) },
            valueRange = 0.8f..1.6f,
            colors = SliderDefaults.colors(thumbColor = EmeraldBright, activeTrackColor = EmeraldBright)
        )
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else CyberSlate.copy(alpha = 0.78f))
            .border(1.dp, if (selected) accent else CyberBorder, RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = if (selected) accent else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ToggleLine(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(MidnightSurface.copy(alpha = 0.85f))
            .border(1.dp, if (checked) accent.copy(alpha = 0.65f) else CyberBorder, RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        CyberToggleSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    Column(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .background(CyberSlate.copy(alpha = 0.84f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = TextMuted, maxLines = 1)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1
        )
    }
}
