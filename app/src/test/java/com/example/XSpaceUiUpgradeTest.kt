package com.example

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.InstalledAppInfo
import com.example.data.PerGameEngineProfile
import com.example.data.PerformanceEngineStatus
import com.example.data.PermissionStatus
import com.example.data.SystemRefreshLockState
import com.example.data.TelemetryHistorySample
import com.example.data.XSpacePreset
import com.example.ui.components.computeAdaptiveAuraColor
import com.example.ui.components.detectActiveXSpacePreset
import com.example.ui.screens.TurboXGamingPanel
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.GameTurboViewModel
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class XSpaceUiUpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun solidBitmap(rgb: Int) = Bitmap.createBitmap(
        IntArray(32 * 32) { rgb },
        32,
        32,
        Bitmap.Config.ARGB_8888
    ).asImageBitmap()

    @Test
    @Config(sdk = [36])
    fun `adaptive aura samples game icon color and shifts across cpu modes`() {
        val blueBitmap = solidBitmap(android.graphics.Color.rgb(20, 140, 255))
        val goldBitmap = solidBitmap(android.graphics.Color.rgb(255, 190, 20))

        val blueAccel = computeAdaptiveAuraColor(blueBitmap, CpuMode.ACCELERATION)
        val goldAccel = computeAdaptiveAuraColor(goldBitmap, CpuMode.ACCELERATION)
        val goldEco = computeAdaptiveAuraColor(goldBitmap, CpuMode.ENERGY_SAVING)
        val fallbackBalanced = computeAdaptiveAuraColor(null, CpuMode.BALANCED)
        val fallbackAccel = computeAdaptiveAuraColor(null, CpuMode.ACCELERATION)

        assertNotEquals(blueAccel, goldAccel)
        assertNotEquals(goldAccel, goldEco)
        assertNotEquals(fallbackBalanced, fallbackAccel)
    }

    @Test
    @Config(sdk = [36])
    fun `viewmodel tactical presets and ui sound toggle update settings deterministically`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameTurboViewModel(app)
        val collector = kotlinx.coroutines.CoroutineScope(Dispatchers.Default).launch {
            vm.settings.collect {}
        }

        fun awaitCondition(predicate: (GameTurboSettings) -> Boolean) {
            repeat(80) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (predicate(vm.settings.value)) return
                Thread.sleep(25L)
            }
        }

        awaitCondition { vm.settings.value.xSpaceUiSoundEnabled }
        assertTrue(vm.settings.value.xSpaceUiSoundEnabled)
        vm.toggleXSpaceUiSound()
        awaitCondition { !vm.settings.value.xSpaceUiSoundEnabled }
        assertFalse(vm.settings.value.xSpaceUiSoundEnabled)

        vm.applyXSpacePreset(XSpacePreset.ESPORTS)
        awaitCondition { detectActiveXSpacePreset(it) == XSpacePreset.ESPORTS }
        val esports = vm.settings.value
        assertEquals(CpuMode.ACCELERATION, esports.cpuMode)
        assertTrue(esports.increaseGpuPerformance)
        assertTrue(esports.notificationMuteMode)
        assertTrue(esports.reduceTouchLatency)
        assertTrue(esports.turboXMode)
        assertEquals(XSpacePreset.ESPORTS, detectActiveXSpacePreset(esports))

        vm.applyXSpacePreset(XSpacePreset.COOL)
        awaitCondition { detectActiveXSpacePreset(it) == XSpacePreset.COOL }
        val cool = vm.settings.value
        assertEquals(CpuMode.ENERGY_SAVING, cool.cpuMode)
        assertEquals(60, cool.frameRateTarget)
        assertFalse(cool.increaseGpuPerformance)
        assertFalse(cool.systemRefreshLockEnabled)
        assertEquals(XSpacePreset.COOL, detectActiveXSpacePreset(cool))

        vm.applyXSpacePreset(XSpacePreset.MAX_120)
        awaitCondition {
            it.cpuMode == CpuMode.ACCELERATION &&
                it.adpfContinuousGuardEnabled &&
                it.overlaySurfaceVoteEnabled
        }
        val max120 = vm.settings.value
        assertEquals(CpuMode.ACCELERATION, max120.cpuMode)
        assertTrue(max120.adpfContinuousGuardEnabled)
        assertTrue(max120.overlaySurfaceVoteEnabled)
        assertTrue(max120.systemRefreshTargetHz >= 60)
        assertNull(detectActiveXSpacePreset(GameTurboSettings()))
        collector.cancel()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w780dp-h360dp")
    fun `landscape X-Game Space exposes carousel sparkline fan dial presets quick pills and lab controls`() {
        var selectedPkg: String? = null
        var tappedLaunch = false
        var holdBoostLaunched = false
        var appliedPreset: XSpacePreset? = null
        var toggled120Lock: Boolean? = null
        var toggledSfx = false
        var openedLab = false
        var pingTested = false

        val games = listOf(
            InstalledAppInfo("com.mobile.legends", "Mobile Legends", "1.9", false),
            InstalledAppInfo("com.tencent.ig", "PUBG Mobile", "3.5", false)
        )
        val history = listOf(
            TelemetryHistorySample(2400, 38.0f, 114, 8.7f),
            TelemetryHistorySample(2500, 38.2f, 118, 8.5f),
            TelemetryHistorySample(2600, 38.4f, 120, 8.3f),
            TelemetryHistorySample(2580, 38.5f, 119, 8.4f)
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                TurboXGamingPanel(
                    settings = GameTurboSettings(
                        selectedGamePackage = "com.mobile.legends",
                        frameRateTarget = 120,
                        systemRefreshTargetHz = 120,
                        systemRefreshLockEnabled = true,
                        xSpaceUiSoundEnabled = true
                    ),
                    telemetry = HardwareTelemetry(
                        cpuFreqMHz = 2600,
                        actualFps = 120,
                        ramUsedPercent = 45,
                        batteryPercent = 84,
                        batteryTempCelsius = 38.5f,
                        pingMs = 24,
                        networkType = "Wi-Fi"
                    ),
                    performanceStatus = PerformanceEngineStatus(),
                    permissions = PermissionStatus(),
                    addedGames = games,
                    remainingTurboSeconds = 1800L,
                    brightnessFraction = 0.72f,
                    volumeFraction = 0.55f,
                    autoBrightness = false,
                    autoRotate = true,
                    isOverlayServiceRunning = false,
                    statusMessage = null,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onBack = {},
                    onSelectGame = { selectedPkg = it },
                    onStartPlay = { tappedLaunch = true },
                    onBoostRam = {},
                    onClearCache = {},
                    onRunPingTest = { pingTested = true },
                    onSelectCpuMode = {},
                    onToggleTurboX = {},
                    onToggleGpuBoost = {},
                    onCycleFrameRate = {},
                    onCycleCrosshair = {},
                    onCycleScreenColor = {},
                    onCycleEqPreset = {},
                    onToggleDnd = {},
                    onToggleNoNotif = {},
                    onToggleAutoRotate = {},
                    onToggleAutoBrightness = {},
                    onToggleActiveInfo = {},
                    onBrightnessChange = {},
                    onVolumeChange = {},
                    onToggleOverlayService = {},
                    onOpenInAppOverlay = {},
                    onAddTurboTime = {},
                    onNavigateAddApps = {},
                    onNavigatePermissions = {},
                    onNavigateSettings = {},
                    onDismissStatus = {},
                    telemetryHistory = history,
                    hyperPerfState = HyperPerfUiState(
                        perGameProfiles = mapOf("com.mobile.legends" to PerGameEngineProfile(packageName = "com.mobile.legends")),
                        refreshLockState = SystemRefreshLockState(isLocked = true, targetHz = 120)
                    ),
                    onBoostAndLaunch = { holdBoostLaunched = true },
                    onApplyXSpacePreset = { appliedPreset = it },
                    onToggleSystemRefreshLock = { toggled120Lock = it },
                    onToggleXSpaceUiSound = { toggledSfx = true },
                    onNavigateHyperLab = { openedLab = true },
                    onPlayUiSfx = {}
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(550L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("xspace_turbo_x_logo").assertIsDisplayed()
        composeTestRule.onNodeWithText("X GAME").assertIsDisplayed()
        composeTestRule.onNodeWithText("SPACE").assertIsDisplayed()
        composeTestRule.onNodeWithText("LVL", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithTag("xspace_ping_card").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("xspace_temp_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cpu_gauge_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("24 ms").assertIsDisplayed()
        composeTestRule.onNodeWithText("38.5°C").assertIsDisplayed()

        composeTestRule.onNodeWithTag("xspace_tab_games").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_tab_perf").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_tab_battery").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(320L)
        composeTestRule.onNodeWithTag("xspace_tab_controls").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(320L)
        composeTestRule.onNodeWithText("72%").assertIsDisplayed()
        composeTestRule.onNodeWithText("55%").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_tab_perf").performClick()
        composeTestRule.mainClock.advanceTimeBy(320L)

        composeTestRule.onNodeWithTag("xspace_game_card_com.tencent.ig").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("xspace_launch_button").assertIsDisplayed().performClick()

        // Open Control Center sheet containing ONLY category cards, then slide open Network category drawer
        composeTestRule.onNodeWithTag("xspace_control_center_button").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(550L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("xspace_control_center_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_cat_performance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_cat_visual").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_cat_network").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_cat_audio").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_cat_system").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_detail_drawer").assertDoesNotExist()
        composeTestRule.onNodeWithTag("xspace_cc_item_session_monitor").assertDoesNotExist()

        // Tap Network category to slide in the right-side drawer with Network features
        composeTestRule.onNodeWithTag("xspace_cc_cat_network").performClick()
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("xspace_cc_detail_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_item_dns_tuner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_item_ping_test").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cc_item_session_monitor").assertIsDisplayed()

        // Close only the drawer; Control Center sheet stays open with all categories
        composeTestRule.onNodeWithTag("xspace_cc_detail_close_btn").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("xspace_cc_detail_drawer").assertDoesNotExist()
        composeTestRule.onNodeWithTag("xspace_control_center_sheet").assertIsDisplayed()

        // Re-open Network category and invoke Session Monitor's action button to open Hyper Lab
        composeTestRule.onNodeWithTag("xspace_cc_cat_network").performClick()
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("xspace_cc_action_session_monitor").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(250L)

        assertEquals("com.tencent.ig", selectedPkg)
        assertTrue(pingTested)
        assertTrue(openedLab)
        assertTrue(holdBoostLaunched)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w780dp-h360dp")
    fun `X-Game Space does not recompose panel tree on animation ticks when lowRamOverlayMode is false`() {
        var topLevelCompositions = 0
        val games = listOf(
            InstalledAppInfo("com.mobile.legends", "Mobile Legends", "1.9", false)
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                androidx.compose.runtime.SideEffect {
                    topLevelCompositions++
                }
                TurboXGamingPanel(
                    settings = GameTurboSettings(
                        lowRamOverlayMode = false,
                        homeAnimation = true,
                        selectedGamePackage = "com.mobile.legends",
                        frameRateTarget = 120
                    ),
                    telemetry = HardwareTelemetry(
                        cpuFreqMHz = 2600,
                        actualFps = 120,
                        ramUsedPercent = 42,
                        batteryTempCelsius = 36.2f
                    ),
                    performanceStatus = PerformanceEngineStatus(),
                    permissions = PermissionStatus(),
                    addedGames = games,
                    remainingTurboSeconds = 1800L,
                    brightnessFraction = 0.8f,
                    volumeFraction = 0.6f,
                    autoBrightness = false,
                    autoRotate = true,
                    isOverlayServiceRunning = false,
                    statusMessage = null,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onBack = {},
                    onSelectGame = {},
                    onStartPlay = {},
                    onBoostRam = {},
                    onClearCache = {},
                    onRunPingTest = {},
                    onSelectCpuMode = {},
                    onToggleTurboX = {},
                    onToggleGpuBoost = {},
                    onCycleFrameRate = {},
                    onCycleCrosshair = {},
                    onCycleScreenColor = {},
                    onCycleEqPreset = {},
                    onToggleDnd = {},
                    onToggleNoNotif = {},
                    onToggleAutoRotate = {},
                    onToggleAutoBrightness = {},
                    onToggleActiveInfo = {},
                    onBrightnessChange = {},
                    onVolumeChange = {},
                    onToggleOverlayService = {},
                    onOpenInAppOverlay = {},
                    onAddTurboTime = {},
                    onNavigateAddApps = {},
                    onNavigatePermissions = {},
                    onNavigateSettings = {},
                    onDismissStatus = {},
                    isLowRamDevice = false
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(600L)
        composeTestRule.waitForIdle()
        val baseline = topLevelCompositions
        repeat(20) {
            composeTestRule.mainClock.advanceTimeBy(16L)
        }
        assertEquals(baseline, topLevelCompositions)
        composeTestRule.onNodeWithTag("xspace_launch_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_cpu_gauge_card").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w780dp-h360dp")
    fun `X-Game Space renders cleanly on low-end devices even when lowRamOverlayMode is false`() {
        val games = listOf(
            InstalledAppInfo("com.tencent.ig", "PUBG Mobile", "3.5", false)
        )
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                TurboXGamingPanel(
                    settings = GameTurboSettings(
                        lowRamOverlayMode = false,
                        homeAnimation = true,
                        selectedGamePackage = "com.tencent.ig"
                    ),
                    telemetry = HardwareTelemetry(cpuFreqMHz = 1800, actualFps = 60),
                    performanceStatus = PerformanceEngineStatus(),
                    permissions = PermissionStatus(),
                    addedGames = games,
                    remainingTurboSeconds = 600L,
                    brightnessFraction = 0.7f,
                    volumeFraction = 0.5f,
                    autoBrightness = false,
                    autoRotate = true,
                    isOverlayServiceRunning = false,
                    statusMessage = null,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onBack = {},
                    onSelectGame = {},
                    onStartPlay = {},
                    onBoostRam = {},
                    onClearCache = {},
                    onRunPingTest = {},
                    onSelectCpuMode = {},
                    onToggleTurboX = {},
                    onToggleGpuBoost = {},
                    onCycleFrameRate = {},
                    onCycleCrosshair = {},
                    onCycleScreenColor = {},
                    onCycleEqPreset = {},
                    onToggleDnd = {},
                    onToggleNoNotif = {},
                    onToggleAutoRotate = {},
                    onToggleAutoBrightness = {},
                    onToggleActiveInfo = {},
                    onBrightnessChange = {},
                    onVolumeChange = {},
                    onToggleOverlayService = {},
                    onOpenInAppOverlay = {},
                    onAddTurboTime = {},
                    onNavigateAddApps = {},
                    onNavigatePermissions = {},
                    onNavigateSettings = {},
                    onDismissStatus = {},
                    isLowRamDevice = true
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(550L)
        composeTestRule.onNodeWithTag("turbo_x_gaming_panel_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_launch_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_ping_card").assertIsDisplayed()
    }
}
