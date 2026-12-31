package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.CoinHistoryCodec
import com.example.data.CoinPackTier
import com.example.data.CoinStoreItem
import com.example.data.CpuMode
import com.example.data.DEFAULT_AD_REWARD_COINS
import com.example.data.DEFAULT_DAILY_FREE_COINS
import com.example.data.GAME_LAUNCH_COIN_COST
import com.example.data.GOOGLE_SIGN_IN_BONUS_COINS
import com.example.data.GameTurboSettings
import com.example.data.MAX_PERF_LAUNCH_COIN_COST
import com.example.data.MAX_PERF_TOGGLE_COIN_COST
import com.example.data.computeEffectivePackCoins
import com.example.data.computeGameLaunchCoinCost
import com.example.data.estimateLaunchesText
import com.example.data.formatCountdownShort
import com.example.data.formatRemainingUnlockBadge
import com.example.firebase.RedeemGrantType
import com.example.firebase.RemoteAppConfig
import com.example.firebase.RemoteTurboTimeGrant
import com.example.security.AppSecurityGuard
import com.example.viewmodel.GameTurboViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.robolectric.Shadows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TurboCoinsTest {

    @Test
    fun `coin wallet AES-GCM vault round-trips and detects tampering`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val guard = AppSecurityGuard(context)
        val now = 1_800_000_000_000L

        val token = guard.sealCoinWallet(
            coinBalance = 240,
            totalCoinsEarned = 500,
            maxPerfUnlockUntilMs = now + 3_600_000L,
            coinVipUntilMs = now + 86_400_000L
        )
        assertNotNull(token)

        val unsealed = guard.unsealCoinWallet(token)
        assertFalse(unsealed.tampered)
        assertEquals(240, unsealed.coinBalance)
        assertEquals(500, unsealed.totalCoinsEarned)
        assertEquals(now + 3_600_000L, unsealed.maxPerfUnlockUntilMs)
        assertEquals(now + 86_400_000L, unsealed.coinVipUntilMs)

        // Flip a character in the ciphertext payload -> must fail GCM verification
        val tamperedToken = token!!.dropLast(2) + if (token.takeLast(2) == "AA") "BB" else "AA"
        val bad = guard.unsealCoinWallet(tamperedToken)
        assertTrue(bad.tampered)
    }

    @Test
    fun `coin history codec encodes decodes and caps at 20 items`() {
        var json = ""
        for (i in 1..25) {
            json = CoinHistoryCodec.append(json, delta = i * 10, reason = "Tx $i", timestampMs = 1000L + i)
        }
        val items = CoinHistoryCodec.decode(json)
        assertEquals(20, items.size)
        assertEquals("Tx 25", items.first().reason)
        assertEquals(250, items.first().delta)
    }

    @Test
    fun `GameTurboSettings unlocks VIP and Max Performance via Coins`() {
        val now = 1_800_000_000_000L
        val base = GameTurboSettings()
        assertFalse(base.isVipCurrentlyActive(now))
        assertFalse(base.isMaxPerfUnlocked(now))

        val withMaxPerf = base.copy(maxPerfUnlockUntilMs = now + 3_600_000L)
        assertFalse(withMaxPerf.isVipCurrentlyActive(now))
        assertTrue(withMaxPerf.isMaxPerfUnlocked(now))

        val withCoinVip = base.copy(coinVipUntilMs = now + 86_400_000L)
        assertTrue(withCoinVip.isVipCurrentlyActive(now))
        assertTrue(withCoinVip.isMaxPerfUnlocked(now))

        val expired = base.copy(
            maxPerfUnlockUntilMs = now - 1000L,
            coinVipUntilMs = now - 1000L
        )
        assertFalse(expired.isVipCurrentlyActive(now))
        assertFalse(expired.isMaxPerfUnlocked(now))
    }

    @Test
    fun `RemoteAppConfig coin tuning defaults and clamps safely`() {
        val defaults = RemoteAppConfig()
        assertEquals(DEFAULT_AD_REWARD_COINS, defaults.effectiveAdRewardCoins())
        assertEquals(DEFAULT_DAILY_FREE_COINS, defaults.effectiveDailyFreeCoins())

        val tooHigh = RemoteAppConfig(adRewardCoins = 9999L, dailyFreeCoins = 9999L)
        assertEquals(500, tooHigh.effectiveAdRewardCoins())
        assertEquals(500, tooHigh.effectiveDailyFreeCoins())

        val tooLow = RemoteAppConfig(adRewardCoins = 1L, dailyFreeCoins = 0L)
        assertEquals(5, tooLow.effectiveAdRewardCoins())
        assertEquals(5, tooLow.effectiveDailyFreeCoins())
    }

    @Test
    fun `RedeemGrantType and RemoteTurboTimeGrant parse TURBO_COINS`() {
        assertEquals(RedeemGrantType.TURBO_COINS, RedeemGrantType.fromRaw("TURBO_COINS"))
        val grant = RemoteTurboTimeGrant(id = "g1", grantType = "TURBO_COINS", coins = 120L)
        assertEquals(RedeemGrantType.TURBO_COINS, grant.parsedGrantType())
        assertEquals(120, grant.effectiveCoins())
    }

    @Test
    fun `CoinStoreItem prices and unlock formatter are consistent`() {
        val now = 1_800_000_000_000L
        assertEquals(60, CoinStoreItem.MAX_PERFORMANCE_24H.coinCost)
        assertEquals(120, CoinStoreItem.VIP_NO_ADS_24H.coinCost)
        assertEquals(500, CoinStoreItem.VIP_NO_ADS_7D.coinCost)
        assertTrue(CoinStoreItem.VIP_NO_ADS_7D.grantsVipNoAds)
        assertNull(formatRemainingUnlockBadge(now - 1000L, now))
        assertEquals("2h 0m left", formatRemainingUnlockBadge(now + 2 * 3_600_000L, now))
        assertEquals("2d 0h left", formatRemainingUnlockBadge(now + 48 * 3_600_000L, now))
    }

    @Test
    fun `coin rule constants and launch cost helper match spec`() {
        assertEquals(50, GOOGLE_SIGN_IN_BONUS_COINS)
        assertEquals(5, GAME_LAUNCH_COIN_COST)
        assertEquals(10, MAX_PERF_LAUNCH_COIN_COST)
        assertEquals(10, MAX_PERF_TOGGLE_COIN_COST)

        assertEquals(5, computeGameLaunchCoinCost(CpuMode.ENERGY_SAVING, vipActive = false))
        assertEquals(5, computeGameLaunchCoinCost(CpuMode.BALANCED, vipActive = false))
        assertEquals(5, computeGameLaunchCoinCost(CpuMode.ACCELERATION, vipActive = false))
        assertEquals(10, computeGameLaunchCoinCost(CpuMode.MAX_PERFORMANCE, vipActive = false))

        assertEquals(0, computeGameLaunchCoinCost(CpuMode.BALANCED, vipActive = true))
        assertEquals(0, computeGameLaunchCoinCost(CpuMode.MAX_PERFORMANCE, vipActive = true))
    }

    @Test
    fun `google sign in grants 50 coins once per uid and max perf toggle spends 10 coins`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameTurboViewModel(app)
        val collector = CoroutineScope(Dispatchers.Default).launch {
            vm.settings.collect {}
        }

        fun awaitCondition(predicate: () -> Boolean) {
            repeat(80) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (predicate()) return
                Thread.sleep(25L)
            }
        }
        awaitCondition { vm.prefsLoaded.value }

        val startCoins = vm.settings.value.turboCoins
        vm.grantGoogleSignInBonusIfEligible("google_uid_test_1")
        awaitCondition { vm.settings.value.turboCoins == startCoins + 50 }
        assertEquals(startCoins + 50, vm.settings.value.turboCoins)
        assertTrue("google_uid_test_1" in vm.settings.value.googleSignInBonusClaimedUids)

        // Calling again for the same UID must not double-grant
        vm.grantGoogleSignInBonusIfEligible("google_uid_test_1")
        Thread.sleep(80L)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(startCoins + 50, vm.settings.value.turboCoins)

        // Turning on Max Performance deducts 10 Coins and enables MAX_PERFORMANCE
        val beforeMaxPerf = vm.settings.value.turboCoins
        vm.setCpuMode(CpuMode.MAX_PERFORMANCE)
        awaitCondition {
            vm.settings.value.cpuMode == CpuMode.MAX_PERFORMANCE &&
                vm.settings.value.turboCoins == beforeMaxPerf - 10
        }
        assertEquals(CpuMode.MAX_PERFORMANCE, vm.settings.value.cpuMode)
        assertEquals(beforeMaxPerf - 10, vm.settings.value.turboCoins)

        collector.cancel()
    }

    @Test
    fun `coin pack tiers, launch estimates, countdown and bonus breakdown match spec`() {
        assertTrue(CoinPackTier.STARTER_PACK.isStarter)
        assertEquals(150, CoinPackTier.STARTER_PACK.standardTotalCoins)
        assertEquals(840, CoinPackTier.POPULAR_700.standardTotalCoins)
        assertEquals(1950, CoinPackTier.PRO_1500.standardTotalCoins)
        assertTrue(CoinPackTier.VIP_WEEKLY.isVipPass && CoinPackTier.VIP_WEEKLY.vipDays == 7)
        assertTrue(CoinPackTier.VIP_MONTHLY.isVipPass && CoinPackTier.VIP_MONTHLY.vipDays == 30)

        assertEquals("≈ 30 launches or 15 Max Perf", estimateLaunchesText(150))
        assertEquals("≈ 0 launches or 0 Max Perf", estimateLaunchesText(-10))

        val b1 = computeEffectivePackCoins(
            pack = CoinPackTier.MINI_100,
            firstPurchaseEligible = true,
            flashSaleBonusPercent = 30
        )
        assertEquals(100, b1.baseCoins)
        assertEquals(100, b1.firstPurchaseExtraCoins)
        assertEquals(30, b1.flashSaleExtraCoins)
        assertEquals(230, b1.totalCoins)

        val now = 1_800_000_000_000L
        assertNull(formatCountdownShort(now - 1000L, now))
        assertEquals("02h 05m 03s", formatCountdownShort(now + (2 * 3600 + 5 * 60 + 3) * 1000L, now))
        assertEquals("1d 02h 05m", formatCountdownShort(now + (26 * 3600 + 5 * 60) * 1000L, now))

        val cfg = RemoteAppConfig(
            coinFlashSaleBonusPercent = 500L,
            coinFlashSaleEndMs = now + 3600_000L,
            coinFlashSaleLabel = "Weekend Sale",
            firstPurchaseBonusEnabled = false
        )
        assertEquals(200, cfg.effectiveCoinFlashSaleBonusPercent())
        assertTrue(cfg.isCoinFlashSaleActive(now))
        assertFalse(cfg.effectiveFirstPurchaseBonusEnabled())
    }

    @Test
    fun `grantRedeemedCoinPack applies flash sale and first redeem 2x bonus once per uid`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameTurboViewModel(app)
        val collector = CoroutineScope(Dispatchers.Default).launch {
            vm.settings.collect {}
        }

        fun awaitCondition(predicate: () -> Boolean) {
            repeat(80) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (predicate()) return
                Thread.sleep(25L)
            }
        }
        awaitCondition { vm.prefsLoaded.value }

        val now = 1_800_000_000_000L
        vm.applyRemoteCoinStoreEvent(
            flashSaleBonusPercent = 30,
            flashSaleEndMs = now + 3_600_000L,
            flashSaleLabel = "Weekend Flash Sale",
            firstPurchaseBonusEnabled = true
        )

        val before = vm.settings.value.turboCoins
        // First redeem: 100 base + 30 flash sale + 100 first 2x = +230
        vm.grantRedeemedCoinPack(
            code = "STARTER-ABC1",
            baseCoins = 100,
            uid = "uid_store_test",
            nowMs = now
        )
        awaitCondition { vm.settings.value.turboCoins == before + 230 }
        assertEquals(before + 230, vm.settings.value.turboCoins)
        assertTrue("uid_store_test" in vm.settings.value.firstCoinRedeemClaimedUids)
        assertTrue("uid_store_test" in vm.settings.value.starterPackClaimedUids)

        // Second redeem: 100 base + 30 flash sale (NO second 2x bonus) = +130
        vm.grantRedeemedCoinPack(
            code = "PACK-100-XYZ",
            baseCoins = 100,
            uid = "uid_store_test",
            nowMs = now
        )
        awaitCondition { vm.settings.value.turboCoins == before + 360 }
        assertEquals(before + 360, vm.settings.value.turboCoins)

        collector.cancel()
    }
}
