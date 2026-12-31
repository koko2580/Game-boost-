package com.example.ui.components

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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinPackTier
import com.example.data.computeEffectivePackCoins
import com.example.data.estimateLaunchesText
import com.example.data.formatCountdownShort
import com.example.firebase.CloudSyncUiState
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
import kotlinx.coroutines.delay

@Composable
fun CoinStoreEventBanner(
    flashSaleBonusPercent: Int,
    flashSaleEndMs: Long,
    flashSaleLabel: String,
    firstPurchaseEligible: Boolean,
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val flashActive = flashSaleBonusPercent > 0 && flashSaleEndMs > nowMs

    LaunchedEffect(flashSaleBonusPercent, flashSaleEndMs) {
        if (flashSaleBonusPercent > 0 && flashSaleEndMs > System.currentTimeMillis()) {
            while (true) {
                nowMs = System.currentTimeMillis()
                if (nowMs >= flashSaleEndMs) break
                delay(1000L)
            }
        }
    }

    if (!flashActive && !firstPurchaseEligible) return

    val bannerAccent = if (flashActive) Color(0xFFFF6D00) else EmeraldBright
    val countdown = if (flashActive) formatCountdownShort(flashSaleEndMs, nowMs) else null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        bannerAccent.copy(alpha = 0.24f),
                        CyberElevated
                    )
                )
            )
            .border(1.dp, bannerAccent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("coin_store_event_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(bannerAccent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (flashActive) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Star,
                contentDescription = null,
                tint = bannerAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (flashActive) {
                    val label = flashSaleLabel.ifBlank { "Flash Sale Event" }
                    "$label • +$flashSaleBonusPercent% Bonus!"
                } else {
                    "First Purchase 2x Bonus Ready!"
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = bannerAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (flashActive && firstPurchaseEligible) {
                    "Redeem Code အသုံးပြုပါက 2x Bonus နဲ့ Flash Sale ပါ တစ်ခါတည်းရမည်"
                } else if (flashActive) {
                    "Redeem Code သုံးလျှင် +$flashSaleBonusPercent% Extra Coins ချက်ချင်းရမည်"
                } else {
                    "ပထမဆုံး Coin Redeem Code အတွက် Coins ၂ ဆ (up to +1,500) ရမည်"
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
        }
        if (countdown != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, bannerAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = countdown,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = bannerAccent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun InlineRedeemCodeCard(
    cloudState: CloudSyncUiState,
    onRedeemCode: (String) -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboAccent.current
    val clipboard = LocalClipboardManager.current
    var codeInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CyberElevated)
            .border(1.dp, CyberAmber.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Redeem,
                contentDescription = null,
                tint = CyberAmber,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Redeem Coin / VIP Code",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        }

        if (!cloudState.signedIn) {
            Text(
                text = "Code ဖြည့်ပြီး Coin လက်ခံရန် Google Account ဝင်ထားပေးပါ (+50 Bonus Coins ပါ ရမည်)",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Button(
                onClick = onSignInClick,
                enabled = !cloudState.authBusy && cloudState.firebaseAvailable,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberAmber,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("store_redeem_sign_in_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (cloudState.authBusy) "Signing in..." else "Sign in with Google (+50 Coins)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { raw ->
                        codeInput = raw.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(32)
                    },
                    placeholder = {
                        Text("Enter code (e.g. TX-PACK700)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val pasted = clipboard.getText()?.text.orEmpty()
                                    .trim()
                                    .uppercase()
                                    .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
                                    .take(32)
                                if (pasted.isNotBlank()) codeInput = pasted
                            },
                            modifier = Modifier.testTag("store_paste_code_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = "Paste code",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberAmber,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = CyberAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("store_redeem_code_input")
                )
                Button(
                    onClick = {
                        if (codeInput.length >= 4) {
                            onRedeemCode(codeInput)
                        }
                    },
                    enabled = !cloudState.redeeming && codeInput.length >= 4,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("store_redeem_code_submit")
                ) {
                    if (cloudState.redeeming) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "Redeem",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
            if (!cloudState.redeemMessage.isNullOrBlank()) {
                Text(
                    text = cloudState.redeemMessage,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldBright
                )
            }
            if (!cloudState.redeemError.isNullOrBlank()) {
                Text(
                    text = cloudState.redeemError,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberAmber
                )
            }
        }
    }
}

@Composable
fun DirectApkHowToCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MidnightSurface)
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "Direct APK Coin Store (3-Step Guide)",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = ElectricCyan
        )
        Text(
            text = "၁။ အောက်က Coin Pack / VIP Pass ကိုနှိပ်ပြီး Pack Code ကူးယူပါ။",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = "၂။ Admin ထံမှ Redeem Code ရယူပြီး အပေါ် Box ထဲထည့်ပါ။",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = "၃။ Coins သည် Expiry မရှိဘဲ Google Account နဲ့ လုံခြုံစွာသိမ်းပေးထားပါသည်။",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
fun CoinPackCard(
    pack: CoinPackTier,
    claimedStarter: Boolean,
    firstPurchaseEligible: Boolean,
    flashSaleBonusPercent: Int,
    onCopyPackRef: (CoinPackTier) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboAccent.current
    val clipboard = LocalClipboardManager.current
    val breakdown = remember(pack, firstPurchaseEligible, flashSaleBonusPercent) {
        computeEffectivePackCoins(pack, firstPurchaseEligible, flashSaleBonusPercent)
    }
    val accent = when {
        pack.isVipPass -> EmeraldBright
        pack.isStarter -> Color(0xFFFF6D00)
        pack.isBestValue -> CyberAmber
        pack.isPopular -> palette.accent
        else -> ElectricCyan
    }
    val disabled = pack.isStarter && claimedStarter

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (pack.isPopular || pack.isBestValue || pack.isStarter) accent.copy(alpha = 0.08f) else CyberElevated)
            .border(
                width = if (pack.isPopular || pack.isBestValue || pack.isStarter) 1.4.dp else 1.dp,
                color = if (disabled) CyberBorder else accent.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(enabled = !disabled) {
                clipboard.setText(AnnotatedString(pack.codeRef))
                onCopyPackRef(pack)
            }
            .padding(12.dp)
            .testTag("coin_pack_${pack.id}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            pack.isVipPass -> Icons.Rounded.WorkspacePremium
                            pack.isStarter -> Icons.Rounded.Bolt
                            else -> Icons.Rounded.MonetizationOn
                        },
                        contentDescription = pack.title,
                        tint = if (disabled) TextMuted else accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pack.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (disabled) TextMuted else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pack.subtitleMy,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (disabled) CyberBorder else accent.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (disabled) "CLAIMED" else pack.badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = if (disabled) TextMuted else accent,
                    maxLines = 1
                )
            }
        }

        // Value preview (#5) + Bonus chips (#6, #7)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (pack.isVipPass) {
                        "Unlimited Launches & Zero Ads • ${pack.vipDays} Days"
                    } else {
                        estimateLaunchesText(breakdown.totalCoins)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (disabled) TextMuted else EmeraldBright
                )
                if (!pack.isVipPass && !disabled && (breakdown.firstPurchaseExtraCoins > 0 || breakdown.flashSaleExtraCoins > 0)) {
                    val chips = buildList {
                        if (breakdown.firstPurchaseExtraCoins > 0) add("2x First +${breakdown.firstPurchaseExtraCoins}")
                        if (breakdown.flashSaleExtraCoins > 0) add("Flash +${breakdown.flashSaleExtraCoins}")
                    }
                    Text(
                        text = "Redeem Total: ${breakdown.totalCoins} Coins (${chips.joinToString(" • ")})",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!disabled) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberElevated)
                        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(pack.codeRef))
                            onCopyPackRef(pack)
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy Pack ID",
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = pack.codeRef,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CoinStoreFreeTab(
    signedIn: Boolean,
    googleBonusClaimed: Boolean,
    dailyClaimedToday: Boolean,
    adRewardCoins: Int,
    dailyFreeCoins: Int,
    onSignInClick: () -> Unit,
    onClaimDailyCoins: () -> Unit,
    onWatchAdForCoins: () -> Unit
) {
    val palette = LocalTurboAccent.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "မဝယ်သေးဘဲ Free Coins ရယူနိုင်သည့် နည်းလမ်းများ",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )

        // Google Sign-In +50 Coins
        FreeRewardRowCard(
            icon = Icons.Rounded.AccountCircle,
            tint = ElectricCyan,
            title = "Google Sign-In Bonus",
            subtitle = "အကောင့် ၁ ခုလျှင် ၁ ကြိမ်သာ +50 Coins",
            buttonLabel = if (googleBonusClaimed) "Claimed" else if (signedIn) "Ready" else "Sign In +50",
            enabled = !googleBonusClaimed && !signedIn,
            onClick = onSignInClick,
            testTag = "free_tab_google_bonus_btn"
        )

        // Daily Free Check-In
        FreeRewardRowCard(
            icon = Icons.Rounded.Redeem,
            tint = CyberAmber,
            title = "Daily Free Check-In",
            subtitle = "နေ့စဉ် ဝင်ယူရုံဖြင့် +$dailyFreeCoins Coins",
            buttonLabel = if (dailyClaimedToday) "Claimed" else "Claim +$dailyFreeCoins",
            enabled = !dailyClaimedToday,
            onClick = onClaimDailyCoins,
            testTag = "free_tab_daily_btn"
        )

        // Watch Rewarded Ad
        FreeRewardRowCard(
            icon = Icons.Rounded.PlayCircleFilled,
            tint = palette.accent,
            title = "Watch Rewarded Ad",
            subtitle = "ကြော်ငြာ ၁ ခုကြည့်လျှင် +$adRewardCoins Coins",
            buttonLabel = "Watch +$adRewardCoins",
            enabled = true,
            onClick = onWatchAdForCoins,
            testTag = "free_tab_watch_ad_btn"
        )

        // Coin Rates Summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CyberElevated)
                .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = EmeraldBright,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Usage Rates: Game Launch = 5 Coins • Max Performance = 10 Coins • VIP = Free. ဂိမ်းမဖွင့်ဘဲထားလျှင် လုံးဝမကုန်ပါ။",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun FreeRewardRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CyberElevated)
            .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (!enabled && buttonLabel == "Claimed") Icons.Rounded.CheckCircle else icon,
                contentDescription = title,
                tint = if (!enabled && buttonLabel == "Claimed") EmeraldBright else tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = tint,
                contentColor = if (tint == CyberAmber || tint == ElectricCyan) Color.Black else Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag(testTag)
        ) {
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }
    }
}

@Composable
fun CoinStoreGuaranteeFooter(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(EmeraldBright.copy(alpha = 0.08f))
            .border(1.dp, EmeraldBright.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = null,
            tint = EmeraldBright,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Coins never expire • Encrypted wallet • Backed by your Google Account",
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldBright
        )
    }
}
