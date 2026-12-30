package com.example

import com.example.firebase.AppErrorReporter
import com.example.firebase.BugReportCategory
import com.example.firebase.BugReportSeverity
import com.example.firebase.BugReportStatus
import com.example.firebase.RemoteAppConfig
import com.example.firebase.RemoteTurboTimeGrant
import com.example.firebase.TurboCloudRepository
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class AdminCloudFeaturesTest {

    @Test
    fun `redeem code normalization and format validation match firestore rules`() {
        assertEquals("TURBO60", TurboCloudRepository.normalizeRedeemCode(" turbo 60 "))
        assertTrue(TurboCloudRepository.isValidRedeemCodeFormat("TURBO_60-PRO"))
        assertFalse(TurboCloudRepository.isValidRedeemCodeFormat("AB"))
        assertFalse(TurboCloudRepository.isValidRedeemCodeFormat("BAD!CODE"))
        assertFalse(TurboCloudRepository.isValidRedeemCodeFormat("A".repeat(33)))
    }

    @Test
    fun `RemoteAppConfig reward tuning uses safe defaults and clamps bounds`() {
        val defaultCfg = RemoteAppConfig()
        assertEquals(180L, defaultCfg.effectiveAdRewardMinutes())
        assertEquals(10_800_000L, defaultCfg.effectiveAdRewardDurationMs())
        assertEquals(24L, defaultCfg.effectiveProUnlockHours())
        assertEquals(24L * 3_600_000L, defaultCfg.effectiveProUnlockDurationMs())
        assertEquals("", defaultCfg.effectiveRewardEventLabel())

        val tunedCfg = RemoteAppConfig(
            adRewardTurboMinutes = 90L,
            proUnlockHours = 36L,
            rewardEventLabel = "Weekend 1.5x Event!"
        )
        assertEquals(90L, tunedCfg.effectiveAdRewardMinutes())
        assertEquals(36L, tunedCfg.effectiveProUnlockHours())
        assertEquals("Weekend 1.5x Event!", tunedCfg.effectiveRewardEventLabel())

        val clampedCfg = RemoteAppConfig(
            adRewardTurboMinutes = 999L,
            proUnlockHours = 0L
        )
        assertEquals(240L, clampedCfg.effectiveAdRewardMinutes())
        assertEquals(1L, clampedCfg.effectiveProUnlockHours())
    }

    @Test
    fun `RemoteTurboTimeGrant expiry check handles optional expiresAt safely`() {
        val now = 1_766_700_000_000L
        val noExpiry = RemoteTurboTimeGrant(minutes = 60L, expiresAt = null)
        assertFalse(noExpiry.isExpired(now))

        val expired = RemoteTurboTimeGrant(
            minutes = 60L,
            expiresAt = Timestamp(Date(now - 5_000L))
        )
        assertTrue(expired.isExpired(now))

        val active = RemoteTurboTimeGrant(
            minutes = 60L,
            expiresAt = Timestamp(Date(now + 60_000L))
        )
        assertFalse(active.isExpired(now))
    }

    @Test
    fun `AppErrorReporter retains bounded non-PII ring buffer`() {
        AppErrorReporter.clear()
        assertNull(AppErrorReporter.lastErrorSummary)
        repeat(15) { idx ->
            AppErrorReporter.record("Overlay", "stopped:err_$idx")
        }
        assertEquals("Overlay: stopped:err_14", AppErrorReporter.lastErrorSummary)
        val log = AppErrorReporter.recentLogText()
        assertFalse(log.contains("err_0\n"))
        assertTrue(log.contains("err_14"))
        AppErrorReporter.clear()
    }

    @Test
    fun `bug report enums deserialize unknown values safely`() {
        assertEquals(BugReportCategory.OVERLAY, BugReportCategory.fromRaw("overlay"))
        assertEquals(BugReportCategory.OTHER, BugReportCategory.fromRaw("UNKNOWN_CAT"))
        assertEquals(BugReportSeverity.HIGH, BugReportSeverity.fromRaw("HIGH"))
        assertEquals(BugReportSeverity.NORMAL, BugReportSeverity.fromRaw("invalid"))
        assertEquals(BugReportStatus.FIXED, BugReportStatus.fromRaw("fixed"))
        assertEquals(BugReportStatus.OPEN, BugReportStatus.fromRaw("none"))
    }

    @Test
    fun `VipStatus and RedeemGrantType handle lifetime, expiry, and promo codes safely`() {
        val now = 1_766_700_000_000L
        assertFalse(com.example.firebase.VipStatus().isCurrentlyActive(now))
        assertTrue(
            com.example.firebase.VipStatus(active = true, lifetime = true).isCurrentlyActive(now)
        )
        assertTrue(
            com.example.firebase.VipStatus(active = true, expiresAtMs = now + 60_000L).isCurrentlyActive(now)
        )
        assertFalse(
            com.example.firebase.VipStatus(active = true, expiresAtMs = now - 1L).isCurrentlyActive(now)
        )
        assertEquals(
            com.example.firebase.RedeemGrantType.VIP_DAYS,
            com.example.firebase.RedeemGrantType.fromRaw("vip_days")
        )
        assertEquals(
            com.example.firebase.RedeemGrantType.TURBO_MINUTES,
            com.example.firebase.RedeemGrantType.fromRaw("unknown")
        )
    }
}
