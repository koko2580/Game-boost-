package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CoinHistoryCodec
import com.example.data.CoinStoreItem
import com.example.data.DEFAULT_AD_REWARD_COINS
import com.example.data.DEFAULT_DAILY_FREE_COINS
import com.example.data.GameTurboSettings
import com.example.data.formatRemainingUnlockBadge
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TurboCoinBalancePill(
    coins: Int,
    vipActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = if (vipActive) EmeraldBright else CyberAmber
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.14f),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .testTag("turbo_coin_balance_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (vipActive) Icons.Rounded.WorkspacePremium else Icons.Rounded.MonetizationOn,
                contentDescription = if (vipActive) "VIP Active" else "Turbo Coins",
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (vipActive) "VIP • $coins" else "$coins Coins",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun TurboCoinWalletCard(
    settings: GameTurboSettings,
    vipActive: Boolean,
    dailyClaimedToday: Boolean,
    adRewardCoins: Int = DEFAULT_AD_REWARD_COINS,
    dailyFreeCoins: Int = DEFAULT_DAILY_FREE_COINS,
    onOpenStore: () -> Unit,
    onClaimDailyCoins: () -> Unit,
    onWatchAdForCoins: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboAccent.current
    val accent = if (vipActive) EmeraldBright else CyberAmber
    val activePassLabel = remember(settings.coinVipUntilMs, settings.maxPerfUnlockUntilMs, settings.vipExpiresAtMs, settings.vipLifetime, vipActive) {
        val now = System.currentTimeMillis()
        when {
            settings.vipActiveCached && settings.vipLifetime -> "VIP Lifetime Active"
            settings.coinVipUntilMs > now -> "VIP • ${formatRemainingUnlockBadge(settings.coinVipUntilMs, now) ?: "Active"}"
            vipActive && settings.vipExpiresAtMs > now -> "VIP • ${formatRemainingUnlockBadge(settings.vipExpiresAtMs, now) ?: "Active"}"
            settings.maxPerfUnlockUntilMs > now -> "Max Perf • ${formatRemainingUnlockBadge(settings.maxPerfUnlockUntilMs, now) ?: "Active"}"
            else -> "Coins never expire"
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.16f),
                        CyberElevated,
                        MidnightSurface
                    )
                )
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (vipActive) Icons.Rounded.WorkspacePremium else Icons.Rounded.MonetizationOn,
                            contentDescription = "Turbo Coins Wallet",
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "TURBO COINS WALLET",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = accent
                            )
                        }
                        Text(
                            text = "${settings.turboCoins} Coins",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = activePassLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (vipActive || settings.maxPerfUnlockUntilMs > System.currentTimeMillis()) EmeraldBright else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = onOpenStore,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_coin_store_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Store",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onClaimDailyCoins,
                    enabled = !dailyClaimedToday,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("claim_daily_coins_button")
                ) {
                    Icon(
                        imageVector = if (dailyClaimedToday) Icons.Rounded.CheckCircle else Icons.Rounded.Redeem,
                        contentDescription = null,
                        tint = if (dailyClaimedToday) EmeraldBright else CyberAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (dailyClaimedToday) "Claimed" else "Daily +$dailyFreeCoins",
                        color = if (dailyClaimedToday) EmeraldBright else TextPrimary,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onWatchAdForCoins,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("watch_ad_coins_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircleFilled,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Ad +$adRewardCoins",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TurboCoinStoreDialog(
    settings: GameTurboSettings,
    vipActive: Boolean,
    dailyClaimedToday: Boolean,
    adRewardCoins: Int = DEFAULT_AD_REWARD_COINS,
    dailyFreeCoins: Int = DEFAULT_DAILY_FREE_COINS,
    cloudState: com.example.firebase.CloudSyncUiState = com.example.firebase.CloudSyncUiState(),
    flashSaleBonusPercent: Int = 0,
    flashSaleEndMs: Long = 0L,
    flashSaleLabel: String = "",
    firstPurchaseBonusEnabled: Boolean = true,
    onClaimDailyCoins: () -> Unit,
    onWatchAdForCoins: () -> Unit,
    onPurchaseItem: (CoinStoreItem) -> Unit,
    onRedeemCode: (String) -> Unit = {},
    onSignInClick: () -> Unit = {},
    onPackRefCopied: (com.example.data.CoinPackTier) -> Unit = {},
    onDismiss: () -> Unit
) {
    val palette = LocalTurboAccent.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Packs, 1 = Passes, 2 = Free, 3 = Activity
    val transactions = remember(settings.coinHistoryJson) {
        CoinHistoryCodec.decode(settings.coinHistoryJson)
    }
    val nowMs = System.currentTimeMillis()
    val dateFmt = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }
    val uid = cloudState.user?.uid.orEmpty()
    val firstPurchaseEligible = firstPurchaseBonusEnabled &&
        (uid.isBlank() || uid !in settings.firstCoinRedeemClaimedUids)
    val starterClaimed = uid.isNotBlank() && uid in settings.starterPackClaimedUids
    val googleBonusClaimed = uid.isNotBlank() && uid in settings.googleSignInBonusClaimedUids
    val activeFlashPct = if (flashSaleBonusPercent > 0 && flashSaleEndMs > nowMs) flashSaleBonusPercent else 0
    var copyFeedback by remember { mutableStateOf<String?>(null) }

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
                .background(Color.Black.copy(alpha = 0.78f))
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.union(
                        WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MidnightSurface)
                    .border(1.5.dp, CyberAmber.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CyberAmber.copy(alpha = 0.16f))
                                .border(1.dp, CyberAmber, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Turbo Coin Store",
                                tint = CyberAmber,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Turbo Coin Store",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = if (vipActive) {
                                    "VIP Active • ${settings.turboCoins} Coins"
                                } else {
                                    "Balance: ${settings.turboCoins} Coins • Never expires"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (vipActive) EmeraldBright else CyberAmber
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_coin_store_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Coin Store",
                            tint = TextSecondary
                        )
                    }
                }

                // Live Event / First Purchase 2x Banner (#6, #7)
                CoinStoreEventBanner(
                    flashSaleBonusPercent = flashSaleBonusPercent,
                    flashSaleEndMs = flashSaleEndMs,
                    flashSaleLabel = flashSaleLabel,
                    firstPurchaseEligible = firstPurchaseEligible
                )

                // 4-Tab Switcher: Packs | Passes | Free | Activity
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberElevated)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Packs", "Passes", "Free", "History").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) CyberAmber.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (active) CyberAmber.copy(alpha = 0.65f) else Color.Transparent,
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable { selectedTab = idx }
                                .testTag("coin_store_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) CyberAmber else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                when (selectedTab) {
                    // Tab 0: Direct APK Coin Packs & Redeem Code (#1, #2, #3, #4, #5, #6, #7, #8)
                    0 -> {
                        InlineRedeemCodeCard(
                            cloudState = cloudState,
                            onRedeemCode = onRedeemCode,
                            onSignInClick = onSignInClick
                        )
                        DirectApkHowToCard()
                        if (!copyFeedback.isNullOrBlank()) {
                            Text(
                                text = copyFeedback!!,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldBright
                            )
                        }
                        Text(
                            text = "STARTER & COIN PACKS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = CyberAmber
                        )
                        com.example.data.CoinPackTier.entries
                            .filter { !it.isVipPass }
                            .forEach { pack ->
                                CoinPackCard(
                                    pack = pack,
                                    claimedStarter = starterClaimed,
                                    firstPurchaseEligible = firstPurchaseEligible,
                                    flashSaleBonusPercent = activeFlashPct,
                                    onCopyPackRef = {
                                        copyFeedback = "Copied ${it.codeRef} — send this Pack ID when requesting a Redeem Code."
                                        onPackRefCopied(it)
                                    }
                                )
                            }
                        Text(
                            text = "VIP PASSES (WEEKLY / MONTHLY)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = EmeraldBright
                        )
                        com.example.data.CoinPackTier.entries
                            .filter { it.isVipPass }
                            .forEach { pack ->
                                CoinPackCard(
                                    pack = pack,
                                    claimedStarter = false,
                                    firstPurchaseEligible = false,
                                    flashSaleBonusPercent = 0,
                                    onCopyPackRef = {
                                        copyFeedback = "Copied ${it.codeRef} — send this Pass ID when requesting a Redeem Code."
                                        onPackRefCopied(it)
                                    }
                                )
                            }
                        CoinStoreGuaranteeFooter()
                    }

                    // Tab 1: Spend Coins on Unlock Passes
                    1 -> {
                        Text(
                            text = "Google Sign-In: +50 Coins • Game Launch: 5 Coins • Max Performance: 10 Coins (VIP = Free).",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        CoinStoreItem.entries.forEach { item ->
                            val canAfford = settings.turboCoins >= item.coinCost
                            val activeRemaining = when (item) {
                                CoinStoreItem.MAX_PERFORMANCE_24H -> formatRemainingUnlockBadge(settings.maxPerfUnlockUntilMs, nowMs)
                                CoinStoreItem.PRO_REFRESH_LOCK_24H -> formatRemainingUnlockBadge(settings.proRefreshLockUnlockUntilMs, nowMs)
                                CoinStoreItem.PRO_ADPF_GUARD_24H -> formatRemainingUnlockBadge(settings.proAdpfGuardUnlockUntilMs, nowMs)
                                CoinStoreItem.VIP_NO_ADS_24H, CoinStoreItem.VIP_NO_ADS_7D -> {
                                    when {
                                        settings.vipActiveCached && settings.vipLifetime -> "Lifetime"
                                        settings.coinVipUntilMs > nowMs -> formatRemainingUnlockBadge(settings.coinVipUntilMs, nowMs)
                                        vipActive && settings.vipExpiresAtMs > nowMs -> formatRemainingUnlockBadge(settings.vipExpiresAtMs, nowMs)
                                        else -> null
                                    }
                                }
                            }
                            val itemIcon = when (item) {
                                CoinStoreItem.MAX_PERFORMANCE_24H -> Icons.Rounded.Bolt
                                CoinStoreItem.PRO_REFRESH_LOCK_24H -> Icons.Rounded.Speed
                                CoinStoreItem.PRO_ADPF_GUARD_24H -> Icons.Rounded.Thermostat
                                CoinStoreItem.VIP_NO_ADS_24H, CoinStoreItem.VIP_NO_ADS_7D -> Icons.Rounded.WorkspacePremium
                            }
                            val itemTint = when {
                                item.grantsVipNoAds -> EmeraldBright
                                item.grantsMaxPerf -> palette.accent
                                else -> ElectricCyan
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CyberElevated)
                                    .border(
                                        1.dp,
                                        if (activeRemaining != null) EmeraldBright.copy(alpha = 0.55f) else CyberBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(itemTint.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = itemIcon,
                                            contentDescription = item.title,
                                            tint = itemTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.benefitMy,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (activeRemaining != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = EmeraldBright,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Active • $activeRemaining",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = EmeraldBright
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = item.badge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = itemTint
                                        )
                                    }
                                    Button(
                                        onClick = { onPurchaseItem(item) },
                                        enabled = canAfford,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (canAfford) CyberAmber else CyberBorder,
                                            contentColor = if (canAfford) Color.Black else TextMuted
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("coin_buy_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MonetizationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${item.coinCost} Coins",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                        CoinStoreGuaranteeFooter()
                    }

                    // Tab 2: Free Coins (#9)
                    2 -> {
                        CoinStoreFreeTab(
                            signedIn = cloudState.signedIn,
                            googleBonusClaimed = googleBonusClaimed,
                            dailyClaimedToday = dailyClaimedToday,
                            adRewardCoins = adRewardCoins,
                            dailyFreeCoins = dailyFreeCoins,
                            onSignInClick = onSignInClick,
                            onClaimDailyCoins = onClaimDailyCoins,
                            onWatchAdForCoins = onWatchAdForCoins
                        )
                    }

                    // Tab 3: Activity / Transaction History (#8)
                    else -> {
                        if (transactions.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberElevated)
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "No coin activity yet",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CyberElevated)
                                    .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                            ) {
                                transactions.forEachIndexed { idx, tx ->
                                    val positive = tx.delta >= 0
                                    val txColor = if (positive) EmeraldBright else palette.accent
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tx.reason,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (tx.timestampMs > 0L) {
                                                Text(
                                                    text = dateFmt.format(Date(tx.timestampMs)),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (positive) "+${tx.delta}" else "${tx.delta}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = txColor
                                        )
                                    }
                                    if (idx != transactions.lastIndex) {
                                        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                        CoinStoreGuaranteeFooter()
                    }
                }
            }
        }
    }
}

