package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceEngineStatus
import com.example.data.RefreshLockCapability
import com.example.data.RefreshRateGuardEngine
import com.example.data.SystemRefreshLockState
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun SystemRefreshLockCard(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    lockState: SystemRefreshLockState,
    accentColor: Color,
    onToggleSystemLock: (Boolean) -> Unit,
    onSelectTargetHz: (Int) -> Unit,
    onToggleAutoOnGame: (Boolean) -> Unit,
    onCopyAdbCommand: () -> Unit,
    onVerifySecurePermission: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenXiaomiRefreshSettings: () -> Unit
) {
    val badgeText = when (lockState.capability) {
        RefreshLockCapability.LOCKED_SECURE -> "${lockState.targetHz}HZ LOCKED"
        RefreshLockCapability.PARTIAL_SYSTEM_WRITE -> "PARTIAL WRITE"
        RefreshLockCapability.NEEDS_ADB_PERMISSION -> "ADB / SHIZUKU"
        RefreshLockCapability.UNLOCKED -> if (lockState.hasWriteSecureSettings) "READY" else "STANDBY"
    }
    val badgeColor = when (lockState.capability) {
        RefreshLockCapability.LOCKED_SECURE -> EmeraldBright
        RefreshLockCapability.PARTIAL_SYSTEM_WRITE -> CyberAmber
        RefreshLockCapability.NEEDS_ADB_PERMISSION -> CyberAmber
        RefreshLockCapability.UNLOCKED -> if (lockState.hasWriteSecureSettings) ElectricCyan else accentColor
    }

    HyperCardContainer(
        title = "#1 System 120Hz Force Lock",
        badge = badgeText,
        icon = if (lockState.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
        accentColor = badgeColor,
        testTag = "hyper_card_system_refresh_lock"
    ) {
        Text(
            text = lockState.statusDetail,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        val panelMax = (telemetry.supportedRefreshRates.maxOrNull() ?: 120).coerceAtLeast(90)
        val hzOptions = listOf(90, 120, 144).filter { it <= panelMax }.ifEmpty { listOf(90, 120) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            hzOptions.forEach { hz ->
                val selected = settings.systemRefreshTargetHz == hz
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sys_lock_hz_$hz")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) ElectricCyan.copy(alpha = 0.22f) else CyberSlate.copy(alpha = 0.8f))
                        .border(1.dp, if (selected) ElectricCyan else CyberBorder, RoundedCornerShape(8.dp))
                        .clickable { onSelectTargetHz(hz) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${hz}Hz",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (selected) TextPrimary else TextSecondary
                    )
                }
            }
        }

        // Live OS Refresh Parameters Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianVoid.copy(alpha = 0.72f))
                .border(1.dp, CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Display: ${telemetry.displayRefreshRateHz}Hz",
                style = MaterialTheme.typography.labelSmall,
                color = if (telemetry.displayRefreshRateHz >= 90) EmeraldBright else CyberAmber
            )
            Text(
                text = "min: ${lockState.currentMinHz?.let { "${it}Hz" } ?: "Auto"}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "peak: ${lockState.currentPeakHz?.let { "${it}Hz" } ?: "Auto"}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "miui: ${lockState.currentUserHz?.let { "${it}Hz" } ?: "Auto"}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Auto-Lock in Games & Restore on Exit",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Locks 120Hz when entering selected games and reverts when exiting.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Switch(
                checked = settings.systemRefreshLockAutoOnGame,
                onCheckedChange = onToggleAutoOnGame,
                modifier = Modifier.testTag("toggle_auto_refresh_lock_game"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = EmeraldBright,
                    checkedTrackColor = EmeraldBright.copy(alpha = 0.35f)
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onToggleSystemLock(!settings.systemRefreshLockEnabled) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("toggle_system_refresh_lock_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (settings.systemRefreshLockEnabled) CrimsonTurbo else EmeraldBright,
                    contentColor = if (settings.systemRefreshLockEnabled) Color.White else ObsidianVoid
                )
            ) {
                Icon(
                    imageVector = if (settings.systemRefreshLockEnabled) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (settings.systemRefreshLockEnabled) "Restore Default Hz" else "Lock ${settings.systemRefreshTargetHz}Hz Now",
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = onOpenXiaomiRefreshSettings,
                modifier = Modifier.testTag("open_xiaomi_refresh_btn")
            ) {
                Icon(Icons.Rounded.DisplaySettings, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Display")
            }
        }

        if (!lockState.hasWriteSecureSettings) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberAmber.copy(alpha = 0.08f))
                    .border(1.dp, CyberAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "1-Time ADB / Shizuku Grant (No Root)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberAmber
                )
                Text(
                    text = lockState.adbGrantCommand,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyAdbCommand,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_adb_grant_btn")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy ADB", fontSize = 11.sp, maxLines = 1)
                    }
                    if (lockState.shizukuInstalled) {
                        OutlinedButton(
                            onClick = onOpenShizuku,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Shizuku", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = onVerifySecurePermission,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("verify_adb_grant_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verify", fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun OverlaySurfaceAndAdpfCard(
    settings: GameTurboSettings,
    perfStatus: PerformanceEngineStatus,
    onToggleOverlaySurfaceVote: (Boolean) -> Unit,
    onToggleAdpfContinuousGuard: (Boolean) -> Unit
) {
    HyperCardContainer(
        title = "#3 Surface Vote & #7 ADPF Clock Guard",
        badge = if (perfStatus.surfaceVoteActive || perfStatus.adpfContinuousGuardActive) "ENGAGED" else "STANDBY",
        icon = Icons.Rounded.Speed,
        accentColor = ElectricCyan,
        testTag = "hyper_card_surface_and_adpf"
    ) {
        // Feature 3: Surface.setFrameRate ALWAYS Vote
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianVoid.copy(alpha = 0.65f))
                .border(1.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "#3 Overlay 120Hz Surface Vote",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Method: ${perfStatus.surfaceVoteMethod} • Requests CHANGE_FRAME_RATE_ALWAYS while overlay runs.",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (perfStatus.surfaceVoteActive) ElectricCyan else TextSecondary
                )
            }
            Switch(
                checked = settings.overlaySurfaceVoteEnabled,
                onCheckedChange = onToggleOverlaySurfaceVote,
                modifier = Modifier.testTag("toggle_overlay_surface_vote"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ElectricCyan,
                    checkedTrackColor = ElectricCyan.copy(alpha = 0.35f)
                )
            )
        }

        // Feature 7: ADPF Continuous Clock Guard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianVoid.copy(alpha = 0.65f))
                .border(1.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "#7 ADPF Continuous Clock Guard",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = "85ms PowerHAL heartbeat (${perfStatus.adpfReportsPerSec}/s) • Budget ${String.format(Locale.US, "%.1f", perfStatus.adpfTargetDurationMs)}ms • WakeLock ${if (perfStatus.clockGuardWakeLockHeld) "HELD" else "IDLE"}" +
                        if (perfStatus.adpfThermalAdaptiveBudget) " • Thermal Safe" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (perfStatus.adpfContinuousGuardActive) EmeraldBright else TextSecondary
                )
            }
            Switch(
                checked = settings.adpfContinuousGuardEnabled,
                onCheckedChange = onToggleAdpfContinuousGuard,
                modifier = Modifier.testTag("toggle_adpf_clock_guard"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = EmeraldBright,
                    checkedTrackColor = EmeraldBright.copy(alpha = 0.35f)
                )
            )
        }
    }
}

@Composable
fun InGame120HzAssistantCard(
    settings: GameTurboSettings,
    addedGames: List<InstalledAppInfo>,
    onToggleChecklistStep: (packageName: String, stepId: String) -> Unit,
    onOpenXiaomiRefreshSettings: () -> Unit,
    onOpenGameBatterySettings: (String?) -> Unit
) {
    val defaultGames = remember(addedGames) {
        if (addedGames.isNotEmpty()) {
            addedGames
        } else {
            listOf(
                InstalledAppInfo("com.mobile.legends", "Mobile Legends", "Preset", false),
                InstalledAppInfo("com.tencent.ig", "PUBG Mobile", "Preset", false),
                InstalledAppInfo("com.activision.callofduty.shooter", "CoD Mobile", "Preset", false)
            )
        }
    }
    var inspectedPkg by remember(settings.selectedGamePackage, defaultGames) {
        mutableStateOf(
            settings.selectedGamePackage?.takeIf { sel -> defaultGames.any { it.packageName == sel } }
                ?: defaultGames.first().packageName
        )
    }
    val inspectedApp = defaultGames.find { it.packageName == inspectedPkg }
    val playbook = remember(inspectedPkg, inspectedApp?.appName) {
        RefreshRateGuardEngine.getPlaybookForGame(inspectedPkg, inspectedApp?.appName)
    }
    val checkedMap = remember(settings.game120HzChecklistJson) {
        RefreshRateGuardEngine.decodeChecklistState(settings.game120HzChecklistJson)
    }
    val checkedSteps = checkedMap[playbook.packageName].orEmpty()

    HyperCardContainer(
        title = "#6 In-Game 120Hz Unlock Assistant",
        badge = "${checkedSteps.size}/${playbook.steps.size} DONE",
        icon = Icons.Rounded.SportsEsports,
        accentColor = CyberAmber,
        testTag = "hyper_card_ingame_assistant"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            defaultGames.forEach { app ->
                val selected = app.packageName == inspectedPkg
                Box(
                    modifier = Modifier
                        .testTag("assistant_game_chip_${app.packageName}")
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CyberAmber.copy(alpha = 0.22f) else CyberSlate.copy(alpha = 0.8f))
                        .border(1.dp, if (selected) CyberAmber else CyberBorder, RoundedCornerShape(8.dp))
                        .clickable { inspectedPkg = app.packageName }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianVoid.copy(alpha = 0.72f))
                .border(1.dp, CyberAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = playbook.recommendedInGamePreset,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                color = CyberAmber
            )
            Text(
                text = playbook.loadingScreenNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            playbook.steps.forEach { step ->
                val done = step.id in checkedSteps
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assistant_step_${step.id}")
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (done) EmeraldBright.copy(alpha = 0.12f) else CyberSlate.copy(alpha = 0.55f))
                        .border(
                            1.dp,
                            if (done) EmeraldBright.copy(alpha = 0.5f) else CyberBorder.copy(alpha = 0.6f),
                            RoundedCornerShape(9.dp)
                        )
                        .clickable { onToggleChecklistStep(playbook.packageName, step.id) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = if (done) "Completed" else "Mark complete",
                        tint = if (done) EmeraldBright else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = step.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenXiaomiRefreshSettings,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.DisplaySettings, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("120Hz Apps List", fontSize = 11.sp, maxLines = 1)
            }
            OutlinedButton(
                onClick = { onOpenGameBatterySettings(playbook.packageName) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Battery: No Limit", fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun Overlay120HzAssistantSheet(
    visible: Boolean,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    refreshLockState: SystemRefreshLockState,
    activeGamePackage: String?,
    activeGameLabel: String?,
    accentColor: Color,
    onToggleSystemRefreshLock: (Boolean) -> Unit,
    onToggleOverlaySurfaceVote: (Boolean) -> Unit,
    onToggleAdpfContinuousGuard: (Boolean) -> Unit,
    onToggleChecklistStep: (String, String) -> Unit,
    onOpenXiaomiRefreshSettings: () -> Unit,
    onOpenGameBatterySettings: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val playbook = remember(activeGamePackage, activeGameLabel) {
        RefreshRateGuardEngine.getPlaybookForGame(activeGamePackage, activeGameLabel)
    }
    val checkedSteps = remember(settings.game120HzChecklistJson, playbook.packageName) {
        RefreshRateGuardEngine.decodeChecklistState(settings.game120HzChecklistJson)[playbook.packageName].orEmpty()
    }
    val sheetShape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp, topEnd = 6.dp, bottomStart = 6.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("overlay_120hz_assistant_sheet")
            .background(Color.Black.copy(alpha = 0.56f))
            .safeDrawingPadding()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 430.dp)
                .clip(sheetShape)
                .background(ObsidianVoid.copy(alpha = 0.96f))
                .border(1.5.dp, accentColor.copy(alpha = 0.78f), sheetShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "120HZ ANTI-DROP SUITE",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor
                    )
                    Text(
                        text = "Live: ${telemetry.actualFps}F / ${telemetry.displayRefreshRateHz}Hz • ${playbook.gameTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (telemetry.displayRefreshRateHz >= 90) EmeraldBright else CyberAmber
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_overlay_120hz_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close 120Hz Assistant", tint = TextPrimary)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick 1-Tap Controls inside the active game
                Overlay120HzQuickRow(
                    title = "#1 System 120Hz Lock",
                    subtitle = if (refreshLockState.isLocked) "Locked at ${refreshLockState.targetHz}Hz" else if (refreshLockState.hasWriteSecureSettings) "ADB Ready — Tap to Lock" else "Grant ADB permission in Hyper Lab",
                    checked = settings.systemRefreshLockEnabled,
                    accent = EmeraldBright,
                    testTag = "overlay_sheet_toggle_sys_lock",
                    onToggle = onToggleSystemRefreshLock
                )
                Overlay120HzQuickRow(
                    title = "#3 Overlay Surface Vote",
                    subtitle = performanceStatus.surfaceVoteMethod,
                    checked = settings.overlaySurfaceVoteEnabled,
                    accent = ElectricCyan,
                    testTag = "overlay_sheet_toggle_surface_vote",
                    onToggle = onToggleOverlaySurfaceVote
                )
                Overlay120HzQuickRow(
                    title = "#7 ADPF 85ms Clock Guard",
                    subtitle = "Reports ${performanceStatus.adpfReportsPerSec}/s • ${String.format(Locale.US, "%.1f", performanceStatus.adpfTargetDurationMs)}ms budget",
                    checked = settings.adpfContinuousGuardEnabled,
                    accent = accentColor,
                    testTag = "overlay_sheet_toggle_adpf_guard",
                    onToggle = onToggleAdpfContinuousGuard
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberSlate.copy(alpha = 0.65f))
                        .border(1.dp, CyberAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "#6 ${playbook.recommendedInGamePreset}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberAmber
                    )
                    Text(
                        text = playbook.loadingScreenNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                playbook.steps.forEach { step ->
                    val done = step.id in checkedSteps
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (done) EmeraldBright.copy(alpha = 0.12f) else CyberSlate.copy(alpha = 0.45f))
                            .clickable { onToggleChecklistStep(playbook.packageName, step.id) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (done) EmeraldBright else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.title, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            Text(step.detail, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenXiaomiRefreshSettings,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("120Hz Apps", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { onOpenGameBatterySettings(playbook.packageName) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Battery No Limit", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Overlay120HzQuickRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CyberSlate.copy(alpha = 0.55f))
            .border(1.dp, if (checked) accent.copy(alpha = 0.5f) else CyberBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = accent,
                checkedTrackColor = accent.copy(alpha = 0.35f)
            )
        )
    }
}
