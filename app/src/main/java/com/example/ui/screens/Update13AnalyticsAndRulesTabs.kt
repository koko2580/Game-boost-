package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChargingGuardSnapshot
import com.example.data.CpuMode
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.InstalledAppInfo
import com.example.data.MatchSessionReport
import com.example.data.NetworkRadarSnapshot
import com.example.data.PerGameAutoRule
import com.example.data.TacticalTimerItem
import com.example.data.ThermalPredictRisk
import com.example.data.ThermalPredictionSnapshot
import com.example.data.Update13AccentPreset
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.preset.VoicePreset
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Tab 0: #2 Theme & RGB Accent Studio + #4 Haptic/SFX + #5 Ultra-Lite UI + #11 Floating Pill Config
 */
@Composable
fun Update13ThemeAndHudTab(
    settings: GameTurboSettings,
    accent: Color,
    onUpdateTheme: (Update13AccentPreset?, Long?, Float?, Float?) -> Unit,
    onSetFeedback: (Boolean?, Boolean?) -> Unit,
    onSetUltraLite: (Boolean) -> Unit,
    onSetFloatingPillConfig: (Boolean?, Float?, Boolean?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HubSectionCard(title = "RGB ACCENT & GLASS STUDIO", accent = accent) {
            Text("Signature Theme Presets", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Update13AccentPreset.entries.forEach { preset ->
                    val selected = settings.v13AccentPreset == preset
                    val pColor = Color(preset.primaryHex)
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) pColor.copy(alpha = 0.22f) else CyberSlate)
                            .border(1.dp, if (selected) pColor else CyberBorder, RoundedCornerShape(10.dp))
                            .clickable { onUpdateTheme(preset, preset.primaryHex, null, null) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("theme_preset_${preset.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(pColor)
                        )
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }

            Text("Custom RGB Hex Swatch", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            val customSwatches = listOf(0xFFFF2438L, 0xFF00E5FFL, 0xFFB366FFL, 0xFF00E676L, 0xFFFFB300L, 0xFFFF4081L)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                customSwatches.forEachIndexed { idx, hex ->
                    val active = settings.v13AccentPreset == Update13AccentPreset.CUSTOM_RGB && settings.v13CustomAccentHex == hex
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(if (active) 2.5.dp else 1.dp, Color.White.copy(alpha = if (active) 1f else 0.4f), CircleShape)
                            .clickable { onUpdateTheme(Update13AccentPreset.CUSTOM_RGB, hex, null, null) }
                            .testTag("custom_rgb_swatch_$idx")
                    )
                }
            }

            SliderLabelValue(
                label = "Card Glass Opacity",
                valueText = "${(settings.v13CardGlassAlpha * 100).roundToInt()}%",
                value = settings.v13CardGlassAlpha,
                range = 0.45f..0.98f,
                accent = accent,
                testTag = "slider_glass_alpha",
                onValueChange = { onUpdateTheme(null, null, it, null) }
            )
            SliderLabelValue(
                label = "Mecha Glow Intensity",
                valueText = "${(settings.v13GlowIntensity * 100).roundToInt()}%",
                value = settings.v13GlowIntensity,
                range = 0f..1.5f,
                accent = ElectricCyan,
                testTag = "slider_glow_intensity",
                onValueChange = { onUpdateTheme(null, null, null, it) }
            )
        }

        HubSectionCard(title = "TACTILE HAPTICS, SFX & ENGINE UI", accent = ElectricCyan) {
            HubToggleRow(
                title = "Tactile Haptic Feedback",
                subtitle = "Precision vibration pulses on HUD & boost triggers",
                checked = settings.v13HapticsEnabled,
                onCheckedChange = { onSetFeedback(it, null) },
                testTag = "switch_v13_haptics"
            )
            HubToggleRow(
                title = "Cyber UI Sound Pack",
                subtitle = "Synthesized real-time audio clicks & boost chimes",
                checked = settings.v13SoundPackEnabled,
                onCheckedChange = { onSetFeedback(null, it) },
                testTag = "switch_v13_soundpack"
            )
            HubToggleRow(
                title = "Ultra-Lite Low-RAM UI",
                subtitle = "Reduces blur, shaders & animation cost for max free RAM",
                checked = settings.v13UltraLiteUi,
                onCheckedChange = onSetUltraLite,
                testTag = "switch_v13_ultralite"
            )
        }

        HubSectionCard(title = "FLOATING MINI PILL & HUD LOCK (#11)", accent = CyberAmber) {
            HubToggleRow(
                title = "Show Floating FPS/Temp Mini Pill",
                subtitle = "Quick in-app status capsule above gameplay",
                checked = settings.v13MiniTelemetryPillEnabled,
                onCheckedChange = { onSetFloatingPillConfig(null, null, it) },
                testTag = "switch_v13_mini_pill"
            )
            HubToggleRow(
                title = "Lock Mini Pill Position",
                subtitle = "Prevent accidental drag movement during combat",
                checked = settings.v13FloatingPillLocked,
                onCheckedChange = { onSetFloatingPillConfig(it, null, null) },
                testTag = "switch_v13_pill_lock"
            )
            SliderLabelValue(
                label = "Floating HUD Opacity",
                valueText = "${(settings.v13FloatingPillOpacity * 100).roundToInt()}%",
                value = settings.v13FloatingPillOpacity,
                range = 0.35f..1f,
                accent = CyberAmber,
                testTag = "slider_floating_pill_opacity",
                onValueChange = { onSetFloatingPillConfig(null, it, null) }
            )
        }
    }
}

/**
 * Tab 1: #6 Thermal Predictor + #7 Match Reports + #8 Charging Heat Guard + #10 Live Network Radar
 */
@Composable
fun Update13AnalyticsAndGuardTab(
    thermalPrediction: ThermalPredictionSnapshot,
    chargingGuard: ChargingGuardSnapshot,
    networkRadar: NetworkRadarSnapshot,
    matchReports: List<MatchSessionReport>,
    accent: Color,
    onRunPingTest: () -> Unit,
    onRecordMatchReport: () -> Unit,
    onClearMatchReports: () -> Unit
) {
    val riskColor = when (thermalPrediction.riskLevel) {
        ThermalPredictRisk.COOL -> EmeraldBright
        ThermalPredictRisk.WARMING -> ElectricCyan
        ThermalPredictRisk.THROTTLE_SOON -> CyberAmber
        ThermalPredictRisk.CRITICAL -> CrimsonTurbo
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // #6 Thermal Throttling Predictor
        HubSectionCard(title = "THERMAL THROTTLING PREDICTOR (#6)", accent = riskColor) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = riskColor)
                    Column {
                        Text(
                            text = "${String.format(Locale.US, "%.1f", thermalPrediction.currentTempC)}°C • ${thermalPrediction.riskLevel.label}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                            color = riskColor
                        )
                        Text(
                            text = "Slope: ${String.format(Locale.US, "%+.2f", thermalPrediction.tempSlopeCPerMin)}°C/min" +
                                (thermalPrediction.minutesToThrottle?.let { " • ~${it}m to throttle" } ?: " • Stable"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Text(thermalPrediction.coachTip, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
        }

        // #8 Charging Heat Guard
        HubSectionCard(
            title = "CHARGING HEAT GUARD (#8)",
            accent = if (chargingGuard.warningActive) CrimsonTurbo else EmeraldBright
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = if (chargingGuard.warningActive) CrimsonTurbo else EmeraldBright
                    )
                    Column {
                        Text(
                            text = if (chargingGuard.isCharging) "CHARGING ACTIVE • ${chargingGuard.batteryPercent}%" else "BATTERY DISCHARGING • ${chargingGuard.batteryPercent}%",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Voltage: ${chargingGuard.voltageMv} mV • Temp: ${String.format(Locale.US, "%.1f", chargingGuard.batteryTempC)}°C",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Text(
                text = chargingGuard.advice,
                style = MaterialTheme.typography.bodySmall,
                color = if (chargingGuard.warningActive) CrimsonTurbo else TextSecondary
            )
        }

        // #10 Live Network Jitter & Signal Radar
        HubSectionCard(title = "NETWORK JITTER & SIGNAL RADAR (#10)", accent = ElectricCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.NetworkCheck, contentDescription = null, tint = ElectricCyan)
                    Column {
                        Text(
                            text = "${networkRadar.qualityLabel} • Score ${networkRadar.stabilityScore}/100",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Ping: ${networkRadar.pingMs?.let { "${it}ms" } ?: "--"} • Jitter: ${networkRadar.jitterMs}ms • Wi-Fi: ${networkRadar.wifiRssiDbm?.let { "${it} dBm" } ?: "--"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                OutlinedButton(
                    onClick = onRunPingTest,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_radar_ping_test")
                ) {
                    Text("Test", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // #7 Post-Game Match Reports
        HubSectionCard(title = "POST-GAME MATCH REPORTS (#7)", accent = accent) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRecordMatchReport,
                    colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, accent, RoundedCornerShape(10.dp))
                        .testTag("btn_record_match_report")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Session Report", color = TextPrimary)
                }
                if (matchReports.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearMatchReports,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_clear_match_reports")
                    ) {
                        Text("Clear")
                    }
                }
            }

            if (matchReports.isEmpty()) {
                Text(
                    text = "Launch any game or tap 'Log Session Report' to track Avg FPS, 1% Low FPS, Peak Temp, and Stability Score.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                // Multi-match FPS stability bar chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A1220))
                        .padding(10.dp)
                ) {
                    val items = matchReports.take(8).reversed()
                    val stepW = size.width / items.size.coerceAtLeast(1)
                    items.forEachIndexed { idx, r ->
                        val frac = (r.avgFps / 120f).coerceIn(0.12f, 1f)
                        val barH = size.height * frac
                        drawRoundRect(
                            color = if (r.frameStabilityScore >= 85) EmeraldBright else CyberAmber,
                            topLeft = Offset(idx * stepW + stepW * 0.2f, size.height - barH),
                            size = Size(stepW * 0.6f, barH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                matchReports.take(6).forEach { report ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberSlate)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = report.appName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${report.avgFps} Avg • ${report.onePercentLowFps} 1% Low • ${String.format(Locale.US, "%.1f", report.peakTempC)}°C • -${report.batteryDrainPercent}% Bat",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "${report.frameStabilityScore}%",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                            color = if (report.frameStabilityScore >= 85) EmeraldBright else CyberAmber
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 2: #9 Per-Game Auto-Launch Rules Engine + #15 MOBA / BR Pro Tactical Timers 2.0
 */
@Composable
fun Update13RulesAndTimersTab(
    settings: GameTurboSettings,
    addedGames: List<InstalledAppInfo>,
    autoRules: Map<String, PerGameAutoRule>,
    tacticalTimers: List<TacticalTimerItem>,
    voicePresets: List<VoicePreset>,
    accent: Color,
    onUpsertRule: (PerGameAutoRule) -> Unit,
    onDeleteRule: (String) -> Unit,
    onToggleTimer: (String) -> Unit,
    onResetTimer: (String) -> Unit,
    onSetMobaBubbleVisible: (Boolean) -> Unit
) {
    var selectedPkg by remember(addedGames) {
        mutableStateOf(settings.selectedGamePackage ?: addedGames.firstOrNull()?.packageName.orEmpty())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HubSectionCard(title = "PER-GAME AUTO-LAUNCH RULES (#9)", accent = accent) {
            if (addedGames.isEmpty()) {
                Text(
                    text = "Add a game to your library first to configure automatic boost, DND, FPS, overlay & voice rules on launch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    addedGames.forEach { app ->
                        val active = app.packageName == selectedPkg
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) accent.copy(alpha = 0.22f) else CyberSlate)
                                .border(1.dp, if (active) accent else CyberBorder, RoundedCornerShape(8.dp))
                                .clickable { selectedPkg = app.packageName }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) TextPrimary else TextSecondary
                            )
                        }
                    }
                }

                val currentRule = autoRules[selectedPkg] ?: PerGameAutoRule(packageName = selectedPkg)
                HubToggleRow(
                    title = "Enable Auto-Rule on Launch",
                    subtitle = "Apply profile automatically when launching game",
                    checked = currentRule.enabled,
                    onCheckedChange = { onUpsertRule(currentRule.copy(enabled = it)) },
                    testTag = "switch_autorule_enabled"
                )
                HubToggleRow(
                    title = "Auto RAM Boost & DND",
                    subtitle = "Sweep background processes + mute distractions",
                    checked = currentRule.autoBoost && currentRule.autoDnd,
                    onCheckedChange = { onUpsertRule(currentRule.copy(autoBoost = it, autoDnd = it)) },
                    testTag = "switch_autorule_boost_dnd"
                )

                Text("Target CPU Mode & Panel Style", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(CpuMode.BALANCED, CpuMode.ACCELERATION, CpuMode.MAX_PERFORMANCE).forEach { cpu ->
                        val sel = currentRule.targetCpuMode == cpu
                        OutlinedButton(
                            onClick = { onUpsertRule(currentRule.copy(targetCpuMode = cpu)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(cpu.shortLabel, color = if (sel) accent else TextSecondary)
                        }
                    }
                    GamePanelStyle.entries.forEach { panel ->
                        val sel = currentRule.overlayStyle == panel
                        OutlinedButton(
                            onClick = { onUpsertRule(currentRule.copy(overlayStyle = panel)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(if (panel == GamePanelStyle.ROG_1_2_NEW) "ROG 1.2" else "Dock", color = if (sel) ElectricCyan else TextSecondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voice Preset: ${voicePresets.find { it.id == currentRule.voicePresetId }?.name ?: "Natural"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                val nextIdx = (voicePresets.indexOfFirst { it.id == currentRule.voicePresetId } + 1) % voicePresets.size.coerceAtLeast(1)
                                val nextId = voicePresets.getOrNull(nextIdx)?.id ?: "natural"
                                onUpsertRule(currentRule.copy(voicePresetId = nextId))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Cycle Voice")
                        }
                        if (autoRules.containsKey(selectedPkg)) {
                            IconButton(
                                onClick = { onDeleteRule(selectedPkg) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete rule", tint = CrimsonTurbo)
                            }
                        }
                    }
                }
            }
        }

        HubSectionCard(title = "MOBA / BR TACTICAL TIMERS 2.0 (#15)", accent = ElectricCyan) {
            HubToggleRow(
                title = "Floating Boss Timer HUD Bubble",
                subtitle = "Keep live countdown bubble visible in Cockpit & Game Panel",
                checked = settings.v13MobaBubbleVisible,
                onCheckedChange = onSetMobaBubbleVisible,
                testTag = "switch_moba_bubble"
            )
            tacticalTimers.forEach { timer ->
                val tColor = Color(timer.accentHex)
                val mm = timer.remainingSeconds / 60
                val ss = timer.remainingSeconds % 60
                val formatted = if (timer.remainingSeconds > 0) String.format(Locale.US, "%02d:%02d", mm, ss)
                else "${timer.durationSeconds}s"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberSlate)
                        .border(1.dp, if (timer.isRunning) tColor else CyberBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = tColor, modifier = Modifier.size(18.dp))
                        Column {
                            Text(timer.label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text(
                                text = if (timer.isRunning) "Counting: $formatted" else "Preset: $formatted",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (timer.isRunning) tColor else TextSecondary
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { onToggleTimer(timer.id) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("timer_toggle_${timer.id}")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Start or Pause ${timer.label}", tint = tColor)
                        }
                        IconButton(
                            onClick = { onResetTimer(timer.id) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("timer_reset_${timer.id}")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset ${timer.label}", tint = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HubSectionCard(
    title: String,
    accent: Color,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightSurface)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = accent
        )
        content()
    }
}

@Composable
internal fun HubToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
internal fun SliderLabelValue(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
            modifier = Modifier.testTag(testTag)
        )
    }
}
