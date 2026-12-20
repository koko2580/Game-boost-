package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PERF_CHARGE_DIM_OPTIONS
import com.example.data.PERF_IDLE_DIM_MINUTES_OPTIONS
import com.example.data.PERF_THERMAL_THRESHOLD_OPTIONS
import com.example.data.PerfEventCause
import com.example.data.PerfSuiteRuntimeState
import com.example.ui.components.CyberToggleSwitch
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun PerformanceSuiteSection(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    suiteState: PerfSuiteRuntimeState,
    actions: PerformanceActions
) {
    val accent = LocalTurboAccent.current.accent

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "PRO GAMING GUARD SUITE (NO ROOT)",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            ),
            color = accent
        )

        // #1 Wi-Fi Low-Latency Lock
        SuiteToggleCard(
            icon = Icons.Rounded.Wifi,
            title = "Wi-Fi Low-Latency Lock",
            badgeText = when {
                suiteState.wifiLockActive -> "LOCKED • ${suiteState.wifiLockModeLabel}"
                settings.wifiLowLatencyLockEnabled -> "ARMED FOR WI-FI"
                else -> "OFF"
            },
            badgeColor = if (suiteState.wifiLockActive) EmeraldBright else if (settings.wifiLowLatencyLockEnabled) ElectricCyan else TextMuted,
            subtitle = "Holds Android WIFI_MODE_FULL_LOW_LATENCY lock during play to stop Wi-Fi sleep ping spikes.",
            checked = settings.wifiLowLatencyLockEnabled,
            onCheckedChange = actions.onTogglePerfWifiLowLatency,
            toggleTag = "toggle_perf_wifi_lock"
        )

        // #3 Auto-Restore On Game Exit
        SuiteToggleCard(
            icon = Icons.Rounded.Restore,
            title = "Auto-Restore On Game Exit",
            badgeText = if (suiteState.hasRestoreSnapshot) suiteState.restoreSnapshotSummary else if (settings.perfAutoRestoreOnExit) "Snapshot Armed" else "Disabled",
            badgeColor = if (suiteState.hasRestoreSnapshot) ElectricCyan else if (settings.perfAutoRestoreOnExit) EmeraldBright else TextMuted,
            subtitle = "Saves brightness, volume, DND, rotation & Wi-Fi lock before launch and restores them on exit.",
            checked = settings.perfAutoRestoreOnExit,
            onCheckedChange = actions.onSetPerfAutoRestoreOnExit,
            toggleTag = "toggle_perf_auto_restore"
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SuiteActionButton(
                label = if (suiteState.hasRestoreSnapshot) "RESTORE SNAPSHOT NOW" else "NO ACTIVE SNAPSHOT",
                accentColor = if (suiteState.hasRestoreSnapshot) ElectricCyan else TextMuted,
                testTag = "btn_perf_restore_now",
                onClick = actions.onRestorePreGameSnapshotNow
            )
        }

        // #4 Thermal Auto-Stepdown Guard
        SuiteToggleCard(
            icon = Icons.Rounded.Thermostat,
            title = "Thermal Auto-Stepdown Guard",
            badgeText = if (suiteState.thermalStepdownActive) {
                "STEPDOWN ACTIVE • ${String.format(Locale.US, "%.1f", telemetry.batteryTempCelsius)}°C"
            } else {
                "Limit ${settings.perfThermalThresholdC}°C • Now ${String.format(Locale.US, "%.1f", telemetry.batteryTempCelsius)}°C"
            },
            badgeColor = if (suiteState.thermalStepdownActive) CrimsonTurbo else if (settings.selfThrottleInGameEnabled) CyberAmber else TextMuted,
            subtitle = "Monitors real battery temp & thermal headroom and steps into Sustained Mode before FPS drops.",
            checked = settings.selfThrottleInGameEnabled,
            onCheckedChange = actions.onSetPerfThermalGuardEnabled,
            toggleTag = "toggle_perf_thermal_guard"
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SuiteChipSelectorRow(
                options = PERF_THERMAL_THRESHOLD_OPTIONS,
                selected = settings.perfThermalThresholdC,
                labelOf = { "${it}°C" },
                tagPrefix = "perf_thermal_limit_",
                accentColor = CyberAmber,
                onSelect = actions.onSetPerfThermalThresholdC
            )
        }

        // #5 Charging Heat Brightness Step-Down
        SuiteToggleCard(
            icon = Icons.Rounded.BrightnessMedium,
            title = "Charging Heat Brightness Step-Down",
            badgeText = when {
                suiteState.chargeHeatDimActive -> "ACTIVE (-${suiteState.appliedChargeDimPercent}% BRI)"
                telemetry.isCharging -> "Charging • ${String.format(Locale.US, "%.1f", telemetry.batteryTempCelsius)}°C"
                settings.chargeHeatBalancerEnabled -> "Armed (${String.format(Locale.US, "%.0f", 38f)}°C+ on charge)"
                else -> "Disabled"
            },
            badgeColor = if (suiteState.chargeHeatDimActive) CyberAmber else if (settings.chargeHeatBalancerEnabled) EmeraldBright else TextMuted,
            subtitle = "Dims brightness and eases heat when charging above 38°C to protect FPS stability and battery.",
            checked = settings.chargeHeatBalancerEnabled,
            onCheckedChange = actions.onSetPerfChargeDimEnabled,
            toggleTag = "toggle_perf_charge_dim"
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SuiteChipSelectorRow(
                options = PERF_CHARGE_DIM_OPTIONS,
                selected = settings.perfChargeDimPercent,
                labelOf = { "-${it}%" },
                tagPrefix = "perf_charge_dim_",
                accentColor = ElectricCyan,
                onSelect = actions.onSetPerfChargeDimPercent
            )
        }

        // #6 Pre-Launch Booster Pipeline
        SuiteToggleCard(
            icon = Icons.Rounded.Bolt,
            title = "Pre-Launch Booster Pipeline",
            badgeText = if (suiteState.pipelineRunning) "RUNNING PIPELINE..." else suiteState.lastPipelineSummary,
            badgeColor = if (suiteState.pipelineRunning) ElectricCyan else if (settings.perfPreLaunchPipelineEnabled) EmeraldBright else TextMuted,
            subtitle = "Snapshots state, clears cache, trims background apps, checks RAM & locks Wi-Fi before game start.",
            checked = settings.perfPreLaunchPipelineEnabled,
            onCheckedChange = actions.onSetPerfPreLaunchPipelineEnabled,
            toggleTag = "toggle_perf_prelaunch_pipeline"
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SuiteActionButton(
                label = if (suiteState.pipelineRunning) "CLEANING..." else "RUN PIPELINE NOW",
                accentColor = EmeraldBright,
                testTag = "btn_perf_run_pipeline",
                onClick = actions.onRunPreLaunchPipelineNow
            )
        }

        // #8 Keep Screen Awake + Smart Idle Dimmer
        SuiteToggleCard(
            icon = Icons.Rounded.Bedtime,
            title = "Keep Screen Awake & Idle Dim",
            badgeText = when {
                suiteState.idleDimActive -> "IDLE DIM ACTIVE"
                settings.perfKeepScreenAwake && settings.perfIdleDimEnabled -> "Awake • Dim after ${settings.perfIdleDimMinutes}m"
                settings.perfKeepScreenAwake -> "Screen Kept Awake"
                else -> "System Timeout"
            },
            badgeColor = if (suiteState.idleDimActive) CyberAmber else if (settings.perfKeepScreenAwake) ElectricCyan else TextMuted,
            subtitle = "Prevents screen sleep during queues/auto-farm and smoothly dims after idle minutes to save OLED.",
            checked = settings.perfKeepScreenAwake,
            onCheckedChange = actions.onSetPerfKeepScreenAwake,
            toggleTag = "toggle_perf_keep_awake"
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { actions.onSetPerfIdleDimEnabled(!settings.perfIdleDimEnabled) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Smart Idle Dimmer",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                CyberToggleSwitch(
                    checked = settings.perfIdleDimEnabled,
                    onCheckedChange = actions.onSetPerfIdleDimEnabled,
                    testTag = "toggle_perf_idle_dim"
                )
            }
            if (settings.perfIdleDimEnabled) {
                Spacer(modifier = Modifier.height(6.dp))
                SuiteChipSelectorRow(
                    options = PERF_IDLE_DIM_MINUTES_OPTIONS,
                    selected = settings.perfIdleDimMinutes,
                    labelOf = { "${it}m" },
                    tagPrefix = "perf_idle_dim_",
                    accentColor = ElectricCyan,
                    onSelect = actions.onSetPerfIdleDimMinutes
                )
            }
        }

        // #10 Session Stutter & Thermal Log
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Session Stutter & Thermal Log",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${suiteState.sessionEvents.size} recorded events",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (suiteState.sessionEvents.isEmpty()) TextMuted else ElectricCyan
                        )
                    }
                }
                SuiteActionButton(
                    label = "CLEAR",
                    accentColor = if (suiteState.sessionEvents.isEmpty()) TextMuted else CrimsonTurbo,
                    testTag = "btn_perf_clear_log",
                    onClick = actions.onClearPerfSessionLog,
                    modifier = Modifier.width(84.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (suiteState.sessionEvents.isEmpty()) {
                Text(
                    text = "No frame drops, thermal stepdowns, charging dims, or boost events recorded yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suiteState.sessionEvents.take(8).forEach { ev ->
                        val color = when (ev.cause) {
                            PerfEventCause.THERMAL, PerfEventCause.STUTTER -> CrimsonTurbo
                            PerfEventCause.CHARGING, PerfEventCause.PING -> CyberAmber
                            PerfEventCause.BOOST -> EmeraldBright
                            PerfEventCause.RESTORE -> ElectricCyan
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberElevated.copy(alpha = 0.72f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = ev.cause.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = color,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Text(
                                text = ev.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = ev.formattedTime(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
    }
}

@Composable
private fun SuiteToggleCard(
    icon: ImageVector,
    title: String,
    badgeText: String,
    badgeColor: Color,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    toggleTag: String,
    extraContent: (@Composable () -> Unit)? = null
) {
    val accent = LocalTurboAccent.current.accent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MidnightSurface)
            .border(
                width = 1.dp,
                color = if (checked) accent.copy(alpha = 0.48f) else CyberBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = badgeColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            CyberToggleSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                testTag = toggleTag
            )
        }
        if (extraContent != null) {
            extraContent()
        }
    }
}

@Composable
private fun <T> SuiteChipSelectorRow(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    tagPrefix: String,
    accentColor: Color,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .testTag("$tagPrefix$option")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) accentColor.copy(alpha = 0.18f) else CyberElevated)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) accentColor else CyberBorder,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelect(option) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelOf(option),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) accentColor else TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SuiteActionButton(
    label: String,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
