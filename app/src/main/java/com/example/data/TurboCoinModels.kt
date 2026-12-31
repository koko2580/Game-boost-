package com.example.data

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

const val DEFAULT_AD_REWARD_COINS: Int = 50
const val DEFAULT_DAILY_FREE_COINS: Int = 30
const val DEFAULT_WELCOME_BONUS_COINS: Int = 50
const val GOOGLE_SIGN_IN_BONUS_COINS: Int = 50
const val GAME_LAUNCH_COIN_COST: Int = 5
const val MAX_PERF_LAUNCH_COIN_COST: Int = 10
const val MAX_PERF_TOGGLE_COIN_COST: Int = 10
const val LEGACY_HOUR_TO_COINS_RATE: Int = 15
const val MAX_COIN_HISTORY_ITEMS: Int = 20

fun computeGameLaunchCoinCost(cpuMode: CpuMode, vipActive: Boolean): Int {
    if (vipActive) return 0
    return if (cpuMode == CpuMode.MAX_PERFORMANCE) MAX_PERF_LAUNCH_COIN_COST else GAME_LAUNCH_COIN_COST
}

const val FIRST_PURCHASE_BONUS_MAX_COINS: Int = 1_500
const val FLASH_SALE_BONUS_MAX_COINS: Int = 2_000

enum class CoinPackTier(
    val id: String,
    val codeRef: String,
    val title: String,
    val subtitleMy: String,
    val baseCoins: Int,
    val packBonusCoins: Int,
    val badge: String,
    val isStarter: Boolean = false,
    val isPopular: Boolean = false,
    val isBestValue: Boolean = false,
    val isVipPass: Boolean = false,
    val vipDays: Int = 0
) {
    STARTER_PACK(
        id = "starter_150",
        codeRef = "STARTER-150",
        title = "Starter Pack (150 Coins)",
        subtitleMy = "ပထမဆုံးဝယ်သူအတွက် ၁ ကြိမ်သာ • 100 + 50 Bonus",
        baseCoins = 100,
        packBonusCoins = 50,
        badge = "1X ONLY",
        isStarter = true
    ),
    MINI_100(
        id = "pack_100",
        codeRef = "PACK-100",
        title = "100 Coins",
        subtitleMy = "ပေါ့ပေါ့ပါးပါး ဆော့ချင်သူများအတွက်",
        baseCoins = 100,
        packBonusCoins = 0,
        badge = "MINI"
    ),
    STANDARD_300(
        id = "pack_300",
        codeRef = "PACK-300",
        title = "300 + 30 Coins",
        subtitleMy = "+10% Bonus Coins ပါဝင်ပြီး",
        baseCoins = 300,
        packBonusCoins = 30,
        badge = "+10% BONUS"
    ),
    POPULAR_700(
        id = "pack_700",
        codeRef = "PACK-700",
        title = "700 + 140 Coins",
        subtitleMy = "+20% Bonus Coins • လူကြိုက်အများဆုံး",
        baseCoins = 700,
        packBonusCoins = 140,
        badge = "POPULAR",
        isPopular = true
    ),
    PRO_1500(
        id = "pack_1500",
        codeRef = "PACK-1500",
        title = "1,500 + 450 Coins",
        subtitleMy = "+30% Bonus Coins • အတန်ဆုံး",
        baseCoins = 1500,
        packBonusCoins = 450,
        badge = "BEST VALUE",
        isBestValue = true
    ),
    VIP_WEEKLY(
        id = "vip_7d",
        codeRef = "VIP-7D",
        title = "VIP Pass (7 Days)",
        subtitleMy = "၇ ရက်အတွင်း ကြော်ငြာပိတ် + Free Launch + Max Perf",
        baseCoins = 0,
        packBonusCoins = 0,
        badge = "WEEKLY",
        isVipPass = true,
        vipDays = 7
    ),
    VIP_MONTHLY(
        id = "vip_30d",
        codeRef = "VIP-30D",
        title = "VIP Pass (30 Days)",
        subtitleMy = "၃၀ ရက်အတွင်း ကြော်ငြာပိတ် + Free Launch + Max Perf",
        baseCoins = 0,
        packBonusCoins = 0,
        badge = "MONTHLY",
        isVipPass = true,
        vipDays = 30,
        isBestValue = true
    );

    val standardTotalCoins: Int get() = baseCoins + packBonusCoins
}

data class PackCoinBreakdown(
    val baseCoins: Int,
    val packBonusCoins: Int,
    val firstPurchaseExtraCoins: Int,
    val flashSaleExtraCoins: Int
) {
    val totalCoins: Int
        get() = baseCoins + packBonusCoins + firstPurchaseExtraCoins + flashSaleExtraCoins
}

fun computeEffectivePackCoins(
    pack: CoinPackTier,
    firstPurchaseEligible: Boolean,
    flashSaleBonusPercent: Int
): PackCoinBreakdown {
    if (pack.isVipPass) {
        return PackCoinBreakdown(0, 0, 0, 0)
    }
    val safePct = flashSaleBonusPercent.coerceIn(0, 200)
    val flashExtra = if (safePct > 0) {
        ((pack.baseCoins * safePct) / 100).coerceAtMost(FLASH_SALE_BONUS_MAX_COINS)
    } else 0
    val firstExtra = if (firstPurchaseEligible) {
        pack.baseCoins.coerceAtMost(FIRST_PURCHASE_BONUS_MAX_COINS)
    } else 0
    return PackCoinBreakdown(
        baseCoins = pack.baseCoins,
        packBonusCoins = pack.packBonusCoins,
        firstPurchaseExtraCoins = firstExtra,
        flashSaleExtraCoins = flashExtra
    )
}

fun estimateLaunchesText(totalCoins: Int): String {
    val safe = totalCoins.coerceAtLeast(0)
    val normalLaunches = safe / GAME_LAUNCH_COIN_COST
    val maxPerfLaunches = safe / MAX_PERF_LAUNCH_COIN_COST
    return "≈ $normalLaunches launches or $maxPerfLaunches Max Perf"
}

fun formatCountdownShort(endMs: Long, nowMs: Long = System.currentTimeMillis()): String? {
    val diffMs = endMs - nowMs
    if (diffMs <= 0L) return null
    val totalSec = diffMs / 1000L
    val days = totalSec / 86_400L
    val hours = (totalSec % 86_400L) / 3_600L
    val mins = (totalSec % 3_600L) / 60L
    val secs = totalSec % 60L
    return if (days > 0L) {
        String.format(java.util.Locale.US, "%dd %02dh %02dm", days, hours, mins)
    } else {
        String.format(java.util.Locale.US, "%02dh %02dm %02ds", hours, mins, secs)
    }
}


enum class CoinStoreItem(
    val id: String,
    val title: String,
    val shortTitle: String,
    val badge: String,
    val coinCost: Int,
    val durationHours: Long,
    val shortBenefit: String,
    val benefitMy: String,
    val grantsVipNoAds: Boolean = false,
    val grantsMaxPerf: Boolean = false,
    val grantsRefreshLock: Boolean = false,
    val grantsAdpfGuard: Boolean = false
) {
    MAX_PERFORMANCE_24H(
        id = "max_perf_24h",
        title = "Max Performance (24h)",
        shortTitle = "Max Perf",
        badge = "POWER",
        coinCost = 60,
        durationHours = 24L,
        shortBenefit = "Peak CPU/GPU ADPF priority & anti-drop FPS mode for 24 hours",
        benefitMy = "24 နာရီအတွင်း Max Performance အမြင့်ဆုံးအဆင့် ဖွင့်သုံးနိုင်မယ်",
        grantsMaxPerf = true
    ),
    PRO_REFRESH_LOCK_24H(
        id = "refresh_lock_24h",
        title = "90/120Hz Refresh Lock (24h)",
        shortTitle = "120Hz Lock",
        badge = "PRO #1",
        coinCost = 50,
        durationHours = 24L,
        shortBenefit = "Hold your panel at 90Hz/120Hz during matches for 24 hours",
        benefitMy = "ဂိမ်းဆော့ချိန် 90Hz/120Hz မကျသွားအောင် 24 နာရီ ထိန်းပေးမယ်",
        grantsRefreshLock = true
    ),
    PRO_ADPF_GUARD_24H(
        id = "adpf_guard_24h",
        title = "ADPF Thermal Guard (24h)",
        shortTitle = "ADPF Guard",
        badge = "PRO #2",
        coinCost = 50,
        durationHours = 24L,
        shortBenefit = "85ms frame pacing & thermal stability guard for 24 hours",
        benefitMy = "ဖုန်းပူလာချိန် Frame Pacing တည်ငြိမ်အောင် 24 နာရီ စောင့်ထိန်းပေးမယ်",
        grantsAdpfGuard = true
    ),
    VIP_NO_ADS_24H(
        id = "vip_no_ads_24h",
        title = "VIP No-Ads Pass (24h)",
        shortTitle = "VIP 1 Day",
        badge = "VIP 24H",
        coinCost = 120,
        durationHours = 24L,
        shortBenefit = "No banner ads + Max Performance + all Pro features for 24 hours",
        benefitMy = "ကြော်ငြာပိတ် + Max Perf နဲ့ Pro Features အားလုံး 1 ရက်အပြည့်ဖွင့်မယ်",
        grantsVipNoAds = true,
        grantsMaxPerf = true,
        grantsRefreshLock = true,
        grantsAdpfGuard = true
    ),
    VIP_NO_ADS_7D(
        id = "vip_no_ads_7d",
        title = "VIP No-Ads Pass (7 Days)",
        shortTitle = "VIP 7 Days",
        badge = "BEST VALUE",
        coinCost = 500,
        durationHours = 24L * 7L,
        shortBenefit = "No banner ads + Max Performance + all Pro features for 7 full days",
        benefitMy = "ကြော်ငြာပိတ် + Max Perf နဲ့ Pro Features အားလုံး 7 ရက်အပြည့်ဖွင့်မယ်",
        grantsVipNoAds = true,
        grantsMaxPerf = true,
        grantsRefreshLock = true,
        grantsAdpfGuard = true
    );

    val durationMs: Long get() = durationHours * 3_600_000L
}

@Immutable
data class CoinTransaction(
    val id: String = UUID.randomUUID().toString().take(8),
    val delta: Int,
    val reason: String,
    val timestampMs: Long = System.currentTimeMillis()
)

object CoinHistoryCodec {
    fun decode(rawJson: String?): List<CoinTransaction> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val reason = obj.optString("reason", "").trim()
                    if (reason.isEmpty()) continue
                    add(
                        CoinTransaction(
                            id = obj.optString("id", "tx_$i"),
                            delta = obj.optInt("delta", 0),
                            reason = reason.take(80),
                            timestampMs = obj.optLong("ts", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.timestampMs }.take(MAX_COIN_HISTORY_ITEMS)
        }.getOrDefault(emptyList())
    }

    fun append(existingJson: String, delta: Int, reason: String, timestampMs: Long = System.currentTimeMillis()): String {
        val current = decode(existingJson).toMutableList()
        current.add(
            0,
            CoinTransaction(
                id = UUID.randomUUID().toString().take(8),
                delta = delta,
                reason = reason.trim().take(80),
                timestampMs = timestampMs
            )
        )
        return encode(current.take(MAX_COIN_HISTORY_ITEMS))
    }

    fun encode(items: List<CoinTransaction>): String {
        val arr = JSONArray()
        items.take(MAX_COIN_HISTORY_ITEMS).forEach { tx ->
            arr.put(
                JSONObject().apply {
                    put("id", tx.id)
                    put("delta", tx.delta)
                    put("reason", tx.reason.take(80))
                    put("ts", tx.timestampMs)
                }
            )
        }
        return arr.toString()
    }
}

fun formatRemainingUnlockBadge(expiresAtMs: Long, nowMs: Long = System.currentTimeMillis()): String? {
    val diffMs = expiresAtMs - nowMs
    if (diffMs <= 0L) return null
    val totalMinutes = (diffMs + 59_999L) / 60_000L
    val days = totalMinutes / (24L * 60L)
    val hours = (totalMinutes % (24L * 60L)) / 60L
    val mins = totalMinutes % 60L
    return when {
        days > 0L -> "${days}d ${hours}h left"
        hours > 0L -> "${hours}h ${mins}m left"
        else -> "${mins}m left"
    }
}
