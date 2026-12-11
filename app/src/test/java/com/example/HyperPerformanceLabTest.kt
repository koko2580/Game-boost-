package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.BandwidthSpikeReport
import com.example.data.ChargeHeatAdvice
import com.example.data.CpuMode
import com.example.data.DnsBenchmarkResult
import com.example.data.EqPreset
import com.example.data.FrameStabilityMetrics
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.HyperPerformanceEngine
import com.example.data.InstalledAppInfo
import com.example.data.PerGameEngineProfile
import com.example.data.PermissionStatus
import com.example.data.RamHogAppInfo
import com.example.data.ShaderWarmupReport
import com.example.data.TouchRateMeasurement
import com.example.ui.screens.HyperLabTab
import com.example.ui.screens.HyperPerformanceLabScreen
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlin.math.abs
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HyperPerformanceLabTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `1_per_game_profile_encode_decode_roundtrip_is_exact`() {
        val original = mapOf(
            "com.tencent.ig" to PerGameEngineProfile(
                packageName = "com.tencent.ig",
                cpuMode = CpuMode.ACCELERATION,
                targetFps = 120,
                eqPreset = EqPreset.FPS_FOOTSTEPS,
                reduceTouchLatency = true,
                wifiLowLatencyLock = true,
                oledThermalSaver = false
            ),
            "com.miHoYo.GenshinImpact" to PerGameEngineProfile(
                packageName = "com.miHoYo.GenshinImpact",
                cpuMode = CpuMode.BALANCED,
                targetFps = 60,
                eqPreset = EqPreset.BASS_BOOST,
                reduceTouchLatency = false,
                wifiLowLatencyLock = true,
                oledThermalSaver = true
            )
        )
        val json = PerGameEngineProfile.encodeMap(original)
        val decoded = PerGameEngineProfile.decodeMap(json)
        assertEquals(original, decoded)
    }

    @Test
    fun `4_and_6_and_9_and_10_engine_computations_produce_accurate_metrics`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = HyperPerformanceEngine(context)

        // #4 1% Low FPS & Jank
        val durations = MutableList(98) { 8.3f } + listOf(28.0f, 32.0f)
        val stability = engine.computeFrameStability(
            durationsMs = durations,
            targetFps = 120,
            tempCelsius = 34.0f,
            ramUsedPercent = 52
        )
        assertTrue(stability.onePercentLowFps < stability.avgFps)
        assertTrue(stability.jankPercent > 0f)
        assertEquals(100, stability.sampleCount)

        // #6 Charge-Heat Balancer
        val hotAdvice = engine.evaluateChargeHeatBalance(
            enabled = true,
            telemetry = HardwareTelemetry(
                batteryTempCelsius = 40.5f,
                isCharging = true,
                supportedRefreshRates = listOf(60, 90, 120)
            ),
            headroomSeconds = 0.7f,
            requestedTargetFps = 120
        )
        assertEquals(60, hotAdvice.recommendedTargetFps)
        assertEquals("Charge-Heat Throttle", hotAdvice.severityLabel)

        // #9 Touch Polling Rate Analyzer (4.16ms delta ~= 240Hz)
        val touch = engine.analyzeTouchDeltasMs(listOf(4.16f, 4.20f, 4.10f, 4.18f))
        assertTrue(touch.measuredHz in 230..250)
        assertTrue(touch.peakHz >= touch.measuredHz)

        // #10 Shader Warmup & ART Check
        val shader = engine.runShaderPreWarmAndArtCheck(context.packageName)
        assertTrue(shader.eglWarmedUp)
        assertTrue(shader.compiledPrograms >= 1)
    }

    @Test
    fun `ui_all_5_tabs_render_and_dispatch_actions_for_all_10_features`() {
        val games = listOf(
            InstalledAppInfo("com.game.pubg", "PUBG Mobile", "3.4", isSystemApp = false)
        )
        var savedProfile: PerGameEngineProfile? = null
        var wifiToggled = false
        var dnsBenchmarked = false
        var selectedDns = "1.1.1.1"
        var bwScanned = false
        var ramScanned = false
        var forceStoppedPkg: String? = null
        var appliedRecFps = false
        var selfThrottleValue: Boolean? = null
        var oledToggled = false
        var shaderWarmed = false

        var state by mutableStateOf(
            HyperPerfUiState(
                dnsBenchmarks = listOf(
                    DnsBenchmarkResult("Cloudflare Gaming", "1.1.1.1", 14, true),
                    DnsBenchmarkResult("Google DNS", "8.8.8.8", 22, true)
                ),
                bandwidthReport = BandwidthSpikeReport(rxKbPerSec = 42, txKbPerSec = 10, statusLabel = "Active (52 KB/s)"),
                frameStability = FrameStabilityMetrics(avgFps = 118, onePercentLowFps = 96, p99FrameTimeMs = 10.4f, jankPercent = 1.8f, sampleCount = 120, bottleneckHint = "Butter Smooth"),
                ramHogs = listOf(
                    RamHogAppInfo("com.heavy.browser", "Heavy Browser", 310, "Bg Service", isProtected = false),
                    RamHogAppInfo("com.android.dialer", "Phone", 45, "Active Service", isProtected = true)
                ),
                chargeHeatAdvice = ChargeHeatAdvice(isCharging = true, tempCelsius = 39.8f, recommendedTargetFps = 60, severityLabel = "Charge-Heat Throttle", actionHint = "Cap 60Hz"),
                touchMeasurement = TouchRateMeasurement(measuredHz = 240, peakHz = 360, avgDeltaMs = 4.16f, sampleCount = 12),
                shaderReport = ShaderWarmupReport(eglWarmedUp = true, compiledPrograms = 2, vulkanReady = true, artProfileStatus = "ART Native Profile Ready", durationMs = 18, timestampLabel = "12:00:00")
            )
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                HyperPerformanceLabScreen(
                    settings = GameTurboSettings(selectedGamePackage = "com.game.pubg"),
                    telemetry = HardwareTelemetry(supportedRefreshRates = listOf(60, 90, 120)),
                    hyperState = state,
                    addedGames = games,
                    statusMessage = null,
                    onSavePerGameProfile = { savedProfile = it },
                    onDeletePerGameProfile = {},
                    onToggleWifiLowLatency = { wifiToggled = it },
                    onRunDnsBenchmark = { dnsBenchmarked = true },
                    onSelectDns = { selectedDns = it },
                    onToggleBandwidthGuard = {},
                    onScanBandwidth = { bwScanned = true },
                    onRefreshRamHogs = { ramScanned = true },
                    onForceStopApp = { forceStoppedPkg = it },
                    onToggleChargeHeat = {},
                    onApplyRecommendedFps = { appliedRecFps = true },
                    onToggleSelfThrottle = { selfThrottleValue = it },
                    onToggleOledSaver = { en, _ -> oledToggled = en },
                    onRecordTouchSamples = {},
                    onUpdateTouchCalibration = { _, _ -> },
                    onRunShaderWarmup = { shaderWarmed = true },
                    onToggleAutoShaderWarmup = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Tab 1: Profiles & Shader (#1, #10)
        composeTestRule.onNodeWithTag("hyper_card_per_game_profile").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_per_game_profile_btn").performScrollTo().performClick()
        assertEquals("com.game.pubg", savedProfile?.packageName)

        composeTestRule.onNodeWithTag("run_shader_warmup_btn").performScrollTo().performClick()
        assertTrue(shaderWarmed)

        // Tab 2: Wi-Fi & DNS (#2, #3)
        composeTestRule.onNodeWithTag("hyper_tab_${HyperLabTab.NETWORK_DNS.name}").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("toggle_wifi_low_latency_lock").performScrollTo().performClick()
        assertTrue(wifiToggled)
        composeTestRule.onNodeWithTag("run_dns_benchmark_btn").performScrollTo().performClick()
        assertTrue(dnsBenchmarked)
        composeTestRule.onNodeWithTag("dns_option_8.8.8.8").performScrollTo().performClick()
        assertEquals("8.8.8.8", selectedDns)
        composeTestRule.onNodeWithTag("scan_bandwidth_btn").performScrollTo().performClick()
        assertTrue(bwScanned)

        // Tab 3: 1% Low FPS & Thermal (#4, #6, #7, #8)
        composeTestRule.onNodeWithTag("hyper_tab_${HyperLabTab.THERMAL_FPS.name}").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("frame_stability_1pct_low").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("96").assertIsDisplayed()
        composeTestRule.onNodeWithTag("apply_charge_heat_fps_btn").performScrollTo().performClick()
        assertTrue(appliedRecFps)
        composeTestRule.onNodeWithTag("toggle_self_throttle_yield").performScrollTo().performClick()
        assertEquals(false, selfThrottleValue) // default was true, toggling sends false
        composeTestRule.onNodeWithTag("toggle_oled_thermal_saver").performScrollTo().performClick()
        assertTrue(oledToggled)

        // Tab 4: RAM Inspector (#5)
        composeTestRule.onNodeWithTag("hyper_tab_${HyperLabTab.RAM_HOGS.name}").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("scan_ram_hogs_btn").performScrollTo().performClick()
        assertTrue(ramScanned)
        composeTestRule.onNodeWithTag("ram_hog_force_stop_com.heavy.browser").performScrollTo().performClick()
        assertEquals("com.heavy.browser", forceStoppedPkg)

        // Tab 5: Touch Hz Lab (#9)
        composeTestRule.onNodeWithTag("hyper_tab_${HyperLabTab.TOUCH_LAB.name}").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("touch_polling_test_pad").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("360 Hz").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `portrait_cockpit_renders_hero_card_launch_deck_and_power_buttons_unclipped`() {
        var openedSuperPerf = false
        var openedHyperLab = false
        val game = InstalledAppInfo("com.block.blast", "Block Blast!", "1.0", isSystemApp = false)

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(
                        selectedGamePackage = game.packageName,
                        homeAnimation = false,
                        gyroParallaxEnabled = false
                    ),
                    telemetry = HardwareTelemetry(
                        actualFps = 60,
                        cpuFreqMHz = 1150,
                        ramUsedPercent = 74,
                        batteryTempCelsius = 39.4f,
                        pingMs = 50
                    ),
                    permissions = PermissionStatus(),
                    addedGames = listOf(game),
                    sessionHistory = emptyList(),
                    remainingTurboSeconds = 0L,
                    statusMessage = null,
                    isOverlayServiceRunning = false,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSelectGame = {},
                    onStartPlay = {},
                    onAddTurboTimeClick = {},
                    onToggleOverlayService = {},
                    onNavigateAddApps = {},
                    onNavigateSettings = {},
                    onNavigatePermissions = {},
                    onNavigateSuperPerf = { openedSuperPerf = true },
                    onNavigateHyperLab = { openedHyperLab = true },
                    onBoostRam = {},
                    onRunPingTest = {},
                    onSelectCpuMode = {},
                    onSelectWallpaperTheme = { _, _ -> },
                    onDismissStatus = {}
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(300L)

        val heroBounds = composeTestRule.onNodeWithTag("cockpit_hero_card")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val perfPillBounds = composeTestRule.onNodeWithTag("cpu_mode_pill_ACCELERATION")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val maxPerfPillBounds = composeTestRule.onNodeWithTag("cpu_mode_pill_MAX_PERFORMANCE")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val launchBounds = composeTestRule.onNodeWithTag("start_play_button")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val superPerfBounds = composeTestRule.onNodeWithTag("open_super_perf_btn")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val hyperLabBounds = composeTestRule.onNodeWithTag("open_hyper_lab_btn")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val deckBounds = composeTestRule.onNodeWithTag("perspective_game_deck")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val navBounds = composeTestRule.onNodeWithTag("tab_lobby")
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot

        assertTrue(
            "PERFORMANCE pill (${perfPillBounds.bottom}) must stay completely inside CockpitHeroCard (${heroBounds.bottom})",
            perfPillBounds.bottom <= heroBounds.bottom + 1f
        )
        assertTrue(
            "MAX PERFORMANCE pill (${maxPerfPillBounds.bottom}) must stay completely inside CockpitHeroCard (${heroBounds.bottom})",
            maxPerfPillBounds.bottom <= heroBounds.bottom + 1f
        )
        assertTrue(
            "CockpitHeroCard (${heroBounds.bottom}) must not overlap or clip behind LAUNCH TURBO (${launchBounds.top})",
            heroBounds.bottom <= launchBounds.top + 1f
        )
        assertTrue(
            "SUPER PERF (${superPerfBounds.top}) and HYPER LAB (${hyperLabBounds.top}) must align side by side",
            abs(superPerfBounds.top - hyperLabBounds.top) <= 2f && superPerfBounds.right <= hyperLabBounds.left
        )
        assertTrue(
            "PerspectiveGameDeck (${deckBounds.bottom}) must stay cleanly above bottom nav (${navBounds.top})",
            deckBounds.bottom <= navBounds.top + 1f
        )

        composeTestRule.onNodeWithTag("open_super_perf_btn").performClick()
        composeTestRule.onNodeWithTag("open_hyper_lab_btn").performClick()
        assertTrue(openedSuperPerf)
        assertTrue(openedHyperLab)
    }
}
