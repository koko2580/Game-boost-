package com.example.cloud

import androidx.annotation.Keep
import com.example.data.CpuMode
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
enum class FeedbackCategory(val label: String) {
    PERFORMANCE("Performance"),
    OVERLAY("Overlay"),
    ADS("Ads & Timer"),
    BUG("Bug"),
    FEATURE("Feature"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): FeedbackCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

@Keep
enum class FeedbackStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Review"),
    RESOLVED("Resolved");

    companion object {
        fun fromRaw(raw: String?): FeedbackStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val bannerEnabled: Boolean = false,
    val bannerTitle: String = "",
    val bannerMessage: String = "",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val latestVersionCode: Long = 2L,
    val latestVersionName: String = "1.1",
    val forceUpdate: Boolean = false,
    val updateNotes: String = "",
    val updateUrl: String = "",
    val xSpacePromoEnabled: Boolean = true,
    val turboRewardMinutes: Long = 60L,
    val recommendedCpuMode: String = "ACCELERATION",
    val globalGiftId: String = "",
    val globalGiftMinutes: Long = 0L,
    val globalGiftTitle: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRecommendedCpuMode(): CpuMode =
        CpuMode.entries.firstOrNull { it.name == recommendedCpuMode } ?: CpuMode.BALANCED

    fun hasActiveGlobalGift(): Boolean =
        globalGiftId.isNotBlank() && globalGiftMinutes in 1L..10080L
}

@Keep
@IgnoreExtraProperties
data class DeviceGift(
    @DocumentId val id: String = "",
    val deviceId: String = "",
    val giftId: String = "",
    val bonusMinutes: Long = 0L,
    val giftTitle: String = "",
    val giftMessage: String = "",
    val status: String = "ACTIVE",
    val deviceSuspended: Boolean = false,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isActiveGift(): Boolean =
        status == "ACTIVE" && giftId.isNotBlank() && bonusMinutes in 1L..10080L
}

@Keep
@IgnoreExtraProperties
data class GiftCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val bonusMinutes: Long = 0L,
    val giftTitle: String = "",
    val giftMessage: String = "",
    val active: Boolean = false,
    val targetDeviceId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isRedeemableFor(deviceId: String): Boolean {
        if (!active || bonusMinutes !in 1L..10080L) return false
        val target = targetDeviceId?.trim().orEmpty()
        return target.isEmpty() || target.equals(deviceId, ignoreCase = true)
    }
}

@Keep
@IgnoreExtraProperties
data class UserCloudProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val deviceModel: String = "",
    val androidVersion: String = "",
    val appVersionName: String = "",
    val appVersionCode: Long = 2L,
    val cpuMode: String = "BALANCED",
    val wallpaperTheme: String? = null,
    val panelStyle: String? = null,
    val totalBoostCount: Long = 0L,
    val adsWatchedCount: Long = 0L,
    val accountStatus: String = "ACTIVE",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isSuspended(): Boolean = accountStatus == "SUSPENDED"
}

@Keep
@IgnoreExtraProperties
data class UserFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String? = null,
    val displayName: String? = null,
    val category: String = "OTHER",
    val message: String = "",
    val deviceModel: String = "",
    val appVersion: String = "",
    val status: String = "OPEN",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): FeedbackCategory = FeedbackCategory.fromRaw(category)
    fun resolvedStatus(): FeedbackStatus = FeedbackStatus.fromRaw(status)
}
