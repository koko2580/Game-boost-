package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.viewmodel.RewardedAdStep
import java.util.Locale

@Composable
fun RewardedAdDialog(
    step: RewardedAdStep,
    remainingTurboSeconds: Long,
    adReady: Boolean,
    adLoading: Boolean,
    adError: String?,
    cooldownSeconds: Int = 0,
    adRewardMinutes: Long = 180L,
    adRewardCoins: Int = 50,
    currentCoins: Int = 0,
    onWatchAd: () -> Unit,
    onRetryLoad: () -> Unit,
    onPlayWithoutAd: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalTurboAccent.current
    val safeRewardMinutes = adRewardMinutes.coerceIn(5L, 240L)
    val rewardHours = safeRewardMinutes / 60L
    val rewardRemMins = safeRewardMinutes % 60L
    val shortRewardLabel = if (rewardRemMins == 0L) "+${rewardHours}h" else "+${safeRewardMinutes}m"
    val titleDurationLabel = when {
        rewardRemMins == 0L && rewardHours == 1L -> "+1 Hour"
        rewardRemMins == 0L -> "+$rewardHours Hours"
        else -> "+$safeRewardMinutes Min"
    }
    val rewardClockLabel = String.format(Locale.US, "%d:%02d:00", rewardHours, rewardRemMins)
    val burmeseDurationLabel = if (rewardRemMins == 0L) "$rewardHours နာရီ" else "$safeRewardMinutes မိနစ်"

    when (step) {
        RewardedAdStep.Hidden -> Unit

        is RewardedAdStep.TimeGatePrompt -> {
            val isLoadingNow = adLoading || step.waitingForLoad
            Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.74f))
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.union(
                                WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val isLandscape = maxWidth >= 520.dp && maxWidth > maxHeight
                    val summaryCard: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CyberElevated)
                                .border(1.dp, EmeraldBright.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "1 Short Ad  →  Never Expires",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (step.unlockMaxPerfAfterReward) {
                                                "+$adRewardCoins Coins & 24h Max Perf"
                                            } else {
                                                "+$adRewardCoins Turbo Coins"
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = EmeraldBright,
                                            maxLines = 1
                                        )
                                    }
                                }
                                val badgeColor = when {
                                    adReady -> EmeraldBright
                                    isLoadingNow -> ElectricCyan
                                    cooldownSeconds > 0 -> CyberAmber
                                    else -> TextSecondary
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(badgeColor.copy(alpha = 0.14f))
                                        .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = when {
                                            adReady -> "⚡ Ready"
                                            isLoadingNow -> "Loading..."
                                            cooldownSeconds > 0 -> "${cooldownSeconds}s"
                                            else -> "Retry"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (adReady) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = badgeColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "• Peak FPS Boost & Smooth Frame Pacing",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "• Floating HUD, Crosshair & Overlay Unlocked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "• Low-Ping Wi-Fi Lock & Smart Thermal Guard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                                if (step.launchAfterReward && step.targetGameName != null) {
                                    Text(
                                        text = "• ${step.targetGameName} launches automatically right after!",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan
                                    )
                                }
                            }

                            if (!adReady && !isLoadingNow && (!adError.isNullOrBlank() || cooldownSeconds > 0)) {
                                val statusText = adError ?: "Ad is warming up — tap Retry to unlock your $safeRewardMinutes min session."
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberAmber,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = onRetryLoad,
                                        enabled = true,
                                        modifier = Modifier
                                            .testTag("retry_ad_load_button")
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Refresh ad",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Retry")
                                    }
                                }
                            }
                        }
                    }

                    val actionRow: @Composable () -> Unit = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .testTag("cancel_ad_prompt_button")
                                    .weight(0.9f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Not Now",
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Button(
                                onClick = onWatchAd,
                                enabled = !step.waitingForLoad,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (step.launchAfterReward) EmeraldBright else palette.accent,
                                    contentColor = if (step.launchAfterReward) Color.Black else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .testTag("watch_ad_button")
                                    .weight(1.7f)
                                    .height(48.dp)
                            ) {
                                if (step.waitingForLoad || isLoadingNow) {
                                    CircularProgressIndicator(
                                        color = if (step.launchAfterReward) Color.Black else Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Loading Ad...",
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircleFilled,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (step.launchAfterReward) {
                                            "Earn +$adRewardCoins Coins & Play"
                                        } else {
                                            "Watch Ad (+$adRewardCoins Coins)"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    val titleString = when {
                        step.unlockMaxPerfAfterReward -> "Unlock Max Performance"
                        step.launchAfterReward -> "Earn Coins & Enter Game"
                        else -> "Earn +$adRewardCoins Turbo Coins"
                    }
                    val bodyString = when {
                        step.unlockMaxPerfAfterReward ->
                            "Ad တစ်ခုတည်း ကြည့်ပြီး +$adRewardCoins Turbo Coins (လုံးဝမကုန်) နဲ့ Max Performance 24 နာရီ ချက်ချင်းဖွင့်လိုက်ပါ!"
                        step.launchAfterReward && step.targetGameName != null ->
                            "Ad တစ်ခုကြည့်ပြီး +$adRewardCoins Coins စုထားနိုင်ပြီ! ကြည့်ပြီးတာနဲ့ ${step.targetGameName} ထဲ အလိုအလျောက် တန်းဝင်ပေးပါမယ် 🚀"
                        else ->
                            "လက်ရှိ Coin: $currentCoins Coins။ Ad တစ်ခုကြည့်ပြီး +$adRewardCoins Coins ထပ်စုပါ — ဂိမ်းမဆော့ရင် လုံးဝမကုန်ပါဘူး!"
                    }

                    if (isLandscape) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 660.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MidnightSurface)
                                .border(1.5.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(0.42f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent.copy(alpha = 0.16f))
                                        .border(1.dp, palette.accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = "Turbo Time",
                                        tint = palette.accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = titleString,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = bodyString,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Column(
                                modifier = Modifier.weight(0.58f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                summaryCard()
                                actionRow()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 420.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MidnightSurface)
                                .border(1.5.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.16f))
                                    .border(1.dp, palette.accent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = "Turbo Time",
                                    tint = palette.accent,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = titleString,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = bodyString,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            summaryCard()
                            actionRow()
                        }
                    }
                }
            }
        }

        is RewardedAdStep.ProFeatureUnlockPrompt -> {
            val isLoadingNow = adLoading || step.waitingForLoad
            val feature = step.featureId
            Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.74f))
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.union(
                                WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val isLandscape = maxWidth >= 520.dp && maxWidth > maxHeight
                    val summaryCard: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CyberElevated)
                                .border(1.dp, EmeraldBright.copy(alpha = 0.48f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${feature.badge}  ·  1 Short Ad",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                        Text(
                                            text = "+24 Hours Unlocked",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = EmeraldBright
                                        )
                                    }
                                }
                                Text(
                                    text = when {
                                        adReady -> "Ready Now"
                                        isLoadingNow -> "Preparing..."
                                        cooldownSeconds > 0 -> "Retry (${cooldownSeconds}s)"
                                        else -> "Tap Retry"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (adReady) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = when {
                                        adReady -> EmeraldBright
                                        isLoadingNow -> ElectricCyan
                                        cooldownSeconds > 0 -> CyberAmber
                                        else -> TextSecondary
                                    }
                                )
                            }
                            Text(
                                text = feature.shortBenefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "• Real Android hardware API — no fake boost\n• Auto-enables immediately after watching\n• Re-lock or toggle OFF anytime in Settings",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )

                            if (!adReady && !isLoadingNow && (!adError.isNullOrBlank() || cooldownSeconds > 0)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = adError ?: "Ad is preparing — tap Retry to unlock.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberAmber,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = onRetryLoad,
                                        modifier = Modifier
                                            .testTag("retry_ad_load_button")
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Refresh ad",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Retry")
                                    }
                                }
                            }
                        }
                    }

                    val actionRow: @Composable () -> Unit = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .testTag("cancel_ad_prompt_button")
                                    .weight(0.9f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Not Now", color = TextSecondary, fontWeight = FontWeight.Medium)
                            }
                            Button(
                                onClick = onWatchAd,
                                enabled = !step.waitingForLoad,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldBright,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .testTag("watch_ad_button")
                                    .weight(1.7f)
                                    .height(48.dp)
                            ) {
                                if (step.waitingForLoad || isLoadingNow) {
                                    CircularProgressIndicator(
                                        color = Color.Black,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Loading Ad...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircleFilled,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Watch Ad (24h)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (isLandscape) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MidnightSurface)
                                .border(1.5.dp, EmeraldBright.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(0.42f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldBright.copy(alpha = 0.16f))
                                        .border(1.dp, EmeraldBright, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = feature.title,
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "Unlock ${feature.badge}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = feature.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldBright,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Column(
                                modifier = Modifier.weight(0.58f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                summaryCard()
                                actionRow()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 420.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MidnightSurface)
                                .border(1.5.dp, EmeraldBright.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldBright.copy(alpha = 0.16f))
                                    .border(1.dp, EmeraldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = feature.title,
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = "Unlock ${feature.title}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            summaryCard()
                            actionRow()
                        }
                    }
                }
            }
        }
    }
}

fun formatCountdownClock(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%dh:%02dm:%02ds", hours, mins, secs)
}

fun formatCompactTurboClock(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
    } else {
        String.format(Locale.US, "0:%02d:%02d", mins, secs)
    }
}
