package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AnnouncementType {
    INFO,
    UPDATE,
    EVENT,
    WARNING;

    companion object {
        fun fromRaw(raw: String?): AnnouncementType {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INFO
        }
    }
}

enum class GrantStatus {
    PENDING,
    CLAIMED,
    REVOKED;

    companion object {
        fun fromRaw(raw: String?): GrantStatus {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
        }
    }
}

enum class BugReportCategory(val label: String) {
    OVERLAY("Overlay"),
    CRASH("Crash"),
    PERFORMANCE("Performance"),
    ADS("Ads & Reward"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): BugReportCategory {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OTHER
        }
    }
}

enum class BugReportSeverity(val label: String) {
    LOW("Low"),
    NORMAL("Normal"),
    HIGH("High");

    companion object {
        fun fromRaw(raw: String?): BugReportSeverity {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
        }
    }
}

enum class BugReportStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    FIXED("Fixed"),
    CLOSED("Closed");

    companion object {
        fun fromRaw(raw: String?): BugReportStatus {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OPEN
        }
    }
}

@Keep
@IgnoreExtraProperties
data class RemoteAppConfig(
    @DocumentId val id: String = "",
    val configVersion: Long = 1L,
    val maintenanceMode: Boolean = false,
    val maintenanceTitle: String = "",
    val maintenanceMessage: String = "",
    val latestVersionCode: Long = 1L,
    val latestVersionName: String = "1.5",
    val minSupportedVersionCode: Long = 1L,
    val updateUrl: String = "",
    val updateMessage: String = "",
    val forceUpdate: Boolean = false,
    val announcementEnabled: Boolean = false,
    val announcementTitle: String = "",
    val announcementBody: String = "",
    val announcementType: String = AnnouncementType.INFO.name,
    val announcementVersion: Long = 0L,
    // Optional #4 Remote Reward & Ad Tuning fields (backward-compatible with older Admin configs)
    val adRewardTurboMinutes: Long? = null,
    val proUnlockHours: Long? = null,
    val maxDailyAdRewards: Long? = null,
    val rewardEventLabel: String? = null,
    // Turbo Coins remote tuning (optional, backward-compatible)
    val adRewardCoins: Long? = null,
    val dailyFreeCoins: Long? = null,
    // Direct APK Coin Store events (optional, backward-compatible)
    val coinFlashSaleBonusPercent: Long? = null,
    val coinFlashSaleEndMs: Long? = null,
    val coinFlashSaleLabel: String? = null,
    val firstPurchaseBonusEnabled: Boolean? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val updatedBy: String = ""
) {
    fun parsedAnnouncementType(): AnnouncementType = AnnouncementType.fromRaw(announcementType)

    fun hasUpdateFor(currentVersionCode: Int): Boolean {
        return latestVersionCode > currentVersionCode.toLong()
    }

    fun requiresForceUpdateFor(currentVersionCode: Int): Boolean {
        val current = currentVersionCode.toLong()
        return (forceUpdate && latestVersionCode > current) ||
            (minSupportedVersionCode > current)
    }

    fun safeHttpsUpdateUrl(): String? {
        val trimmed = updateUrl.trim()
        return trimmed.takeIf { it.startsWith("https://", ignoreCase = true) && it.length <= 300 }
    }

    fun effectiveAdRewardMinutes(): Long = (adRewardTurboMinutes ?: 180L).coerceIn(5L, 240L)

    fun effectiveAdRewardDurationMs(): Long = effectiveAdRewardMinutes() * 60_000L

    fun effectiveProUnlockHours(): Long = (proUnlockHours ?: 24L).coerceIn(1L, 72L)

    fun effectiveProUnlockDurationMs(): Long = effectiveProUnlockHours() * 3_600_000L

    fun effectiveAdRewardCoins(): Int = (adRewardCoins ?: 50L).coerceIn(5L, 500L).toInt()

    fun effectiveDailyFreeCoins(): Int = (dailyFreeCoins ?: 30L).coerceIn(5L, 500L).toInt()

    fun effectiveCoinFlashSaleBonusPercent(): Int =
        (coinFlashSaleBonusPercent ?: 0L).coerceIn(0L, 200L).toInt()

    fun effectiveCoinFlashSaleEndMs(): Long =
        (coinFlashSaleEndMs ?: 0L).coerceAtLeast(0L)

    fun effectiveCoinFlashSaleLabel(): String =
        coinFlashSaleLabel?.trim()?.take(60).orEmpty()

    fun isCoinFlashSaleActive(nowMs: Long = System.currentTimeMillis()): Boolean =
        effectiveCoinFlashSaleBonusPercent() > 0 && effectiveCoinFlashSaleEndMs() > nowMs

    fun effectiveFirstPurchaseBonusEnabled(): Boolean = firstPurchaseBonusEnabled ?: true

    fun effectiveRewardEventLabel(): String = rewardEventLabel?.trim()?.take(60).orEmpty()
}

@Keep
@IgnoreExtraProperties
data class RemoteTurboTimeGrant(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val minutes: Long = 0L,
    val reason: String = "",
    val status: String = GrantStatus.PENDING.name,
    val grantedBy: String = "",
    // Optional #7 Bulk Compensation metadata
    val grantType: String = "TURBO_MINUTES",
    val coins: Long? = null,
    val batchId: String? = null,
    val targetAppVersion: String? = null,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val claimedAt: Timestamp? = null
) {
    fun isExpired(nowMs: Long = System.currentTimeMillis()): Boolean {
        val exp = expiresAt ?: return false
        return exp.toDate().time < nowMs
    }

    fun parsedGrantType(): RedeemGrantType = RedeemGrantType.fromRaw(grantType)

    fun effectiveCoins(): Int = (coins ?: 0L).coerceIn(0L, 100_000L).toInt()
}

@Keep
@IgnoreExtraProperties
data class RemoteBugReport(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String? = null,
    val category: String = BugReportCategory.OTHER.name,
    val severity: String = BugReportSeverity.NORMAL.name,
    val title: String = "",
    val description: String = "",
    val errorLog: String? = null,
    val deviceModel: String = "",
    val androidApi: Long = 0L,
    val appVersionCode: Long = 0L,
    val appVersionName: String = "",
    val status: String = BugReportStatus.OPEN.name,
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedStatus(): BugReportStatus = BugReportStatus.fromRaw(status)
    fun parsedCategory(): BugReportCategory = BugReportCategory.fromRaw(category)
}

enum class RedeemGrantType {
    TURBO_MINUTES,
    VIP_DAYS,
    TURBO_COINS;

    companion object {
        fun fromRaw(raw: String?): RedeemGrantType {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TURBO_MINUTES
        }
    }
}

data class VipStatus(
    val active: Boolean = false,
    val expiresAtMs: Long = 0L,
    val lifetime: Boolean = false,
    val label: String = "",
    val source: String = ""
) {
    fun isCurrentlyActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!active) return false
        return lifetime || expiresAtMs > nowMs
    }
}

data class RedeemCodeResult(
    val code: String,
    val grantType: RedeemGrantType = RedeemGrantType.TURBO_MINUTES,
    val minutes: Long = 0L,
    val vipDays: Long = 0L,
    val coins: Long = 0L,
    val description: String = ""
)

data class CloudUserSummary(
    val uid: String = "",
    val email: String = "",
    val displayName: String = ""
)

data class CloudSyncUiState(
    val firebaseAvailable: Boolean = false,
    val user: CloudUserSummary? = null,
    val authBusy: Boolean = false,
    val syncing: Boolean = false,
    val config: RemoteAppConfig? = null,
    val pendingGrantCount: Int = 0,
    val lastGrantMessage: String? = null,
    val lastSyncedAtMs: Long = 0L,
    val errorMessage: String? = null,
    val dismissedAnnouncementVersion: Long = -1L,
    val dismissedUpdateVersionCode: Long = -1L,
    val dismissedSignInPrompt: Boolean = false,
    // #2 Redeem code UI state
    val redeeming: Boolean = false,
    val redeemMessage: String? = null,
    val redeemError: String? = null,
    // #3 Bug report UI state
    val submittingBugReport: Boolean = false,
    val bugReportMessage: String? = null,
    val bugReportError: String? = null,
    val myBugReports: List<RemoteBugReport> = emptyList(),
    // v1.5 Admin-granted / promo VIP No-Ads Pass state
    val vipStatus: VipStatus = VipStatus()
) {
    val signedIn: Boolean get() = user != null && user.uid.isNotBlank()
}
