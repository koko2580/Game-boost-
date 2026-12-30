package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AD_REWARD_DURATION_MS
import com.example.ui.components.formatCompactTurboClock
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Turbo X", appName)
    assertEquals("com.turbo.x", context.packageName)
  }

  @Test
  fun `ad reward grants three hours and formats clock`() {
    assertEquals(10_800_000L, AD_REWARD_DURATION_MS)
    assertEquals("0:00:00", formatCompactTurboClock(0L))
    assertEquals("1:00:00", formatCompactTurboClock(3600L))
    assertEquals("3:00:00", formatCompactTurboClock(10_800L))
    assertEquals("0:59:59", formatCompactTurboClock(3599L))
  }

  @Test
  fun `unity ads resources match configured placement ids`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("6244101", context.getString(R.string.unity_game_id))
    assertEquals("Banner_Android", context.getString(R.string.unity_banner_placement))
    assertEquals("Interstitial_Android", context.getString(R.string.unity_interstitial_placement))
    assertEquals("Rewarded_Android", context.getString(R.string.unity_rewarded_placement))
    assertEquals(true, com.example.ads.UnityAdUnitIds.isValidGameId(context.getString(R.string.unity_game_id)))
  }

  @Test
  fun `performance tuning engine applies high fps touch sensitivity and gpu pipeline`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val engine = com.example.data.PerformanceTuningEngine(context)

    val baseSettings = com.example.data.GameTurboSettings(
      frameRateTarget = 60,
      fpsGameTarget = 90,
      highPerfFpsControl = true,
      scrollingSensitivity = 7,
      slidingFrictionIndex = 7,
      enhanceTouchSensitivity = true,
      reduceTouchLatency = true,
      increaseCpuPerformance = true,
      increaseGpuPerformance = true,
      forceGpuOpenGl = true,
      enableSkiaVulkan = false
    )

    val status = engine.applyProfile(
      settings = baseSettings,
      supportedRates = listOf(60, 90, 120)
    )

    assertEquals(120, status.effectiveTargetFps)
    assertEquals(true, status.unbufferedTouchActive)
    assertEquals(2.0f, status.frictionFactor, 0.01f)
    assertEquals(true, status.scrollMultiplier > 1.5f)
    assertEquals(true, status.activeGpuPipelineLabel.contains("OpenGL ES"))
  }

  @Test
  fun `security guard seals and verifies turbo credit vault and rejects tampering`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val guard = com.example.security.AppSecurityGuard(context)

    val futureExpiry = System.currentTimeMillis() + 3_600_000L
    val sealed = guard.sealTurboCredit(expiresAtWallMs = futureExpiry, adsWatchedCount = 2)
    org.junit.Assert.assertNotNull(sealed)

    val valid = guard.unsealTurboCredit(sealed)
    assertEquals(false, valid.tampered)
    assertEquals(2, valid.adsWatchedCount)
    assertEquals(true, valid.effectiveRemainingSeconds in 3590L..3601L)

    // Tamper with ciphertext token and confirm AES-GCM authentication rejects it
    val tamperedToken = sealed!!.dropLast(4) + "AAAA"
    val rejected = guard.unsealTurboCredit(tamperedToken)
    assertEquals(true, rejected.tampered)
    assertEquals(0L, rejected.effectiveRemainingSeconds)

    val audit = guard.runSecurityAudit()
    assertEquals(true, audit.isSafeForGameplay)
    assertEquals(true, audit.packageIntegrityOk)
  }

  @Test
  fun `ad load policy enforces cooldown backoff and sanitizes raw sdk messages`() {
    val rawThrottle = "Error building request URL: Too many recently failed requests for placement Rewarded_Android. You must wait a few seconds before making another ad request."
    assertEquals(true, com.example.ads.AdLoadPolicy.isThrottleError(com.example.ads.AdLoadPolicy.ERROR_CODE_THROTTLE, rawThrottle))
    assertEquals(30_000L, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_THROTTLE, rawThrottle, 1))
    assertEquals(60_000L, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_THROTTLE, rawThrottle, 2))
    assertEquals(15_000L, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_NO_FILL, "No fill.", 1))
    assertEquals(30_000L, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_NO_FILL, "No fill.", 2))
    assertEquals(2_500L, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_NO_FILL, "No fill.", 1, isRewarded = true))
    assertEquals(5_000L, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_NO_FILL, "No fill.", 2, isRewarded = true))

    val sanitized = com.example.ads.AdLoadPolicy.sanitizeUserErrorMessage(com.example.ads.AdLoadPolicy.ERROR_CODE_THROTTLE, rawThrottle)
    assertEquals(false, sanitized.contains("Rewarded_Android"))
    assertEquals(false, sanitized.contains("request URL"))

    val sslMsg = "SSL handshake failed: net_error -200"
    assertEquals(true, com.example.ads.AdLoadPolicy.isSslOrWebViewError(sslMsg))
    assertEquals(com.example.ads.AdLoadPolicy.SSL_CIRCUIT_BREAKER_MS, com.example.ads.AdLoadPolicy.computeBackoffMs(com.example.ads.AdLoadPolicy.ERROR_CODE_NETWORK, sslMsg, 1))
    val sanitizedSsl = com.example.ads.AdLoadPolicy.sanitizeUserErrorMessage(com.example.ads.AdLoadPolicy.ERROR_CODE_NETWORK, sslMsg)
    assertEquals(true, sanitizedSsl.contains("TLS"))
    assertEquals(false, sanitizedSsl.contains("net_error"))
  }

  @Test
  fun `network gate policy rejects offline and unvalidated connections`() {
    assertEquals(false, com.example.network.NetworkGatePolicy.isCapabilitiesOnline(null))
    assertEquals(false, com.example.network.NetworkGatePolicy.hasValidatedInternet(false, false))
    assertEquals(false, com.example.network.NetworkGatePolicy.hasValidatedInternet(true, false))
    assertEquals(true, com.example.network.NetworkGatePolicy.hasValidatedInternet(true, true))
  }

  @Test
  fun `privacy policy url resource matches configured https endpoint`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals(
      "https://videodownloaderttk.blogspot.com/2026/11/turbo-x-game-space.html?m=1",
      context.getString(R.string.privacy_policy_url)
    )
  }
}
