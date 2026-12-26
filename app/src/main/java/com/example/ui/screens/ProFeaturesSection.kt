package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.ProFeatureId
import com.example.data.SystemRefreshLockState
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
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun ProFeaturesSection(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    refreshLockState: SystemRefreshLockState,
    adReady: Boolean,
    onUnlockProFeature: (ProFeatureId) -> Unit,
    onToggleProRefreshLock: (Boolean) -> Unit,
    onSelectProRefreshHz: (Int) -> Unit,
    onToggleProAdpfGuard: (Boolean) -> Unit,
    onCopyAdbRefreshCommand: () -> Unit,
    onOpenDisplayRefreshSettings: () -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val refreshRemainingSec = ((settings.proRefreshLockUnlockUntilMs - nowMs) / 1000L).coerceAtLeast(0L)
    val adpfRemainingSec = ((settings.proAdpfGuardUnlockUntilMs - nowMs) / 1000L).coerceAtLeast(0L)
    val refreshUnlocked = refreshRemainingSec > 0L
    val adpfUnlocked = adpfRemainingSec > 0L
    val unlockedCount = (if (refreshUnlocked) 1 else 0) + (if (adpfUnlocked) 1 else 0)

    LaunchedEffect(refreshUnlocked, adpfUnlocked, settings.proRefreshLockUnlockUntilMs, settings.proAdpfGuardUnlockUntilMs) {
        while (refreshUnlocked || adpfUnlocked) {
            delay(1_000L)
            nowMs = System.currentTimeMillis()
            if (settings.proRefreshLockUnlockUntilMs <= nowMs && settings.proAdpfGuardUnlockUntilMs <= nowMs) {
                break
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Header banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pro_features_header")
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF0E1B24),
                            Color(0xFF0C141F)
                        )
                    )
                )
                .border(1.dp, EmeraldBright.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = EmeraldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "PRO FEATURES",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        ),
                        color = TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (unlockedCount > 0) EmeraldBright.copy(alpha = 0.16f) else CyberAmber.copy(alpha = 0.16f))
                        .border(
                            1.dp,
                            if (unlockedCount > 0) EmeraldBright.copy(alpha = 0.6f) else CyberAmber.copy(alpha = 0.5f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$unlockedCount / 2 UNLOCKED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = if (unlockedCount > 0) EmeraldBright else CyberAmber
                    )
                }
            }
            Text(
                text = "Watch 1 short Rewarded Ad to unlock each real Android hardware feature for 24 hours. ${if (adReady) "Ad is ready now." else "Ads load automatically when requested."}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // PRO #1: 90Hz / 120Hz High Refresh Rate Lock
        ProFeatureCard(
            testTag = "pro_feature_card_refresh_lock",
            badge = ProFeatureId.HIGH_REFRESH_LOCK.badge,
            title = ProFeatureId.HIGH_REFRESH_LOCK.title,
            description = "Locks display refresh rate target during gameplay using Android Display & Settings APIs so frames don't drop back to 60Hz.",
            icon = Icons.Rounded.Speed,
            accentColor = ElectricCyan,
            isUnlocked = refreshUnlocked,
            remainingSeconds = refreshRemainingSec,
            isEnabled = refreshUnlocked && settings.systemRefreshLockEnabled,
            unlockBtnTag = "pro_unlock_btn_refresh_lock",
            extendBtnTag = "pro_extend_btn_refresh_lock",
            toggleTag = "pro_toggle_refresh_lock",
            onUnlock = { onUnlockProFeature(ProFeatureId.HIGH_REFRESH_LOCK) },
            onToggle = onToggleProRefreshLock
        ) {
            // Live hardware telemetry chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProMetricChip(
                    label = "DISPLAY",
                    value = "${telemetry.displayRefreshRateHz}Hz",
                    tint = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                ProMetricChip(
                    label = "TARGET",
                    value = "${settings.systemRefreshTargetHz}Hz",
                    tint = if (refreshUnlocked && settings.systemRefreshLockEnabled) EmeraldBright else TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                ProMetricChip(
                    label = "PERMISSION",
                    value = if (refreshLockState.hasWriteSecureSettings) "SECURE OK" else "ADB HELP",
                    tint = if (refreshLockState.hasWriteSecureSettings) EmeraldBright else CyberAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            // Target Hz selector (unlocked or previewable)
            val hzOptions = remember(telemetry.supportedRefreshRates) {
                val base = listOf(60, 90, 120)
                val extra = telemetry.supportedRefreshRates.filter { it >= 90 }
                (base + extra).distinct().sorted().take(4)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                hzOptions.forEach { hz ->
                    val selected = settings.systemRefreshTargetHz == hz
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pro_refresh_hz_$hz")
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) ElectricCyan.copy(alpha = 0.2f) else CyberElevated)
                            .border(
                                1.dp,
                                if (selected) ElectricCyan else CyberBorder.copy(alpha = 0.7f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectProRefreshHz(hz) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${hz}Hz",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected) ElectricCyan else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Real helper actions when WRITE_SECURE_SETTINGS isn't granted yet
            if (!refreshLockState.hasWriteSecureSettings) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyAdbRefreshCommand,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pro_copy_adb_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy ADB command",
                            modifier = Modifier.size(16.dp),
                            tint = CyberAmber
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Copy ADB",
                            color = CyberAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenDisplayRefreshSettings,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pro_open_display_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Display settings",
                            modifier = Modifier.size(16.dp),
                            tint = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Display Hz",
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // PRO #2: ADPF Thermal & Frame-Pacing Guard
        ProFeatureCard(
            testTag = "pro_feature_card_adpf_guard",
            badge = ProFeatureId.ADPF_THERMAL_GUARD.badge,
            title = ProFeatureId.ADPF_THERMAL_GUARD.title,
            description = "Uses Android PerformanceHintManager (ADPF) with an 85ms continuous clock guard to stabilize frame pacing and reduce thermal drops.",
            icon = Icons.Rounded.Thermostat,
            accentColor = EmeraldBright,
            isUnlocked = adpfUnlocked,
            remainingSeconds = adpfRemainingSec,
            isEnabled = adpfUnlocked && settings.adpfContinuousGuardEnabled,
            unlockBtnTag = "pro_unlock_btn_adpf_guard",
            extendBtnTag = "pro_extend_btn_adpf_guard",
            toggleTag = "pro_toggle_adpf_guard",
            onUnlock = { onUnlockProFeature(ProFeatureId.ADPF_THERMAL_GUARD) },
            onToggle = onToggleProAdpfGuard
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProMetricChip(
                    label = "TEMP",
                    value = String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius),
                    tint = if (telemetry.batteryTempCelsius >= 41f) CyberAmber else EmeraldBright,
                    modifier = Modifier.weight(1f)
                )
                ProMetricChip(
                    label = "ADPF API",
                    value = if (performanceStatus.adpfSupported) "SUPPORTED" else "FALLBACK",
                    tint = if (performanceStatus.adpfSupported) EmeraldBright else TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                ProMetricChip(
                    label = "CADENCE",
                    value = if (adpfUnlocked && settings.adpfContinuousGuardEnabled) "85ms LIVE" else "STANDARD",
                    tint = if (adpfUnlocked && settings.adpfContinuousGuardEnabled) ElectricCyan else TextMuted,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "Thermal Status: ${performanceStatus.thermalStatusLabel} • Frame Hint: ${if (performanceStatus.adpfHintActive) "Active (${String.format(Locale.US, "%.1f", performanceStatus.adpfTargetDurationMs)}ms)" else "Standby"}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ProFeatureCard(
    testTag: String,
    badge: String,
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    isUnlocked: Boolean,
    remainingSeconds: Long,
    isEnabled: Boolean,
    unlockBtnTag: String,
    extendBtnTag: String,
    toggleTag: String,
    onUnlock: () -> Unit,
    onToggle: (Boolean) -> Unit,
    detailsContent: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isUnlocked && isEnabled -> EmeraldBright.copy(alpha = 0.72f)
            isUnlocked -> accentColor.copy(alpha = 0.55f)
            else -> CyberBorder.copy(alpha = 0.85f)
        },
        animationSpec = tween(220),
        label = "pro_border_$testTag"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightSurface)
            .border(1.2.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (isUnlocked) 0.2f else 0.12f))
                    .border(1.dp, accentColor.copy(alpha = if (isUnlocked) 0.65f else 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = accentColor
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isUnlocked) EmeraldBright.copy(alpha = 0.16f) else CyberAmber.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isUnlocked) EmeraldBright else CyberAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isUnlocked) formatProRemaining(remainingSeconds) else "LOCKED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = if (isUnlocked) EmeraldBright else CyberAmber
                            )
                        }
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        detailsContent()

        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))

        if (isUnlocked) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.testTag(toggleTag),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = EmeraldBright,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = CyberElevated
                        )
                    )
                    Text(
                        text = if (isEnabled) "ACTIVE" else "STANDBY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = if (isEnabled) EmeraldBright else TextMuted
                    )
                }
                OutlinedButton(
                    onClick = onUnlock,
                    modifier = Modifier
                        .testTag(extendBtnTag)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircleFilled,
                        contentDescription = null,
                        tint = EmeraldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "+24h Ad", color = EmeraldBright, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Button(
                onClick = onUnlock,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldBright,
                    contentColor = ObsidianVoid
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(unlockBtnTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircleFilled,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WATCH AD · UNLOCK 24H",
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun ProMetricChip(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CyberElevated)
            .border(0.8.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 0.9.sp
            ),
            color = TextMuted,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatProRemaining(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    return if (h > 0L) "${h}h ${m}m" else "${m.coerceAtLeast(1L)}m"
}
