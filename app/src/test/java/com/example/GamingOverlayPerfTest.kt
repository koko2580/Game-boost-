package com.example

import android.content.Context
import android.os.PowerManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.CapabilityStatus
import com.example.data.CpuMode
import com.example.data.CrosshairStyle
import com.example.data.DisplayModeOption
import com.example.data.EqPreset
import com.example.data.FrameDropRiskLevel
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfController
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.SystemHardwareController
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.OverlayCallbacks
import com.example.ui.theme.TurboGameXTheme
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GamingOverlayPerfTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun noopCallbacks(
        onToggleCooling: (Boolean) -> Unit = {},
        onApplyCoolingPrep: () -> Unit = {},
        onToggleEsports: (Boolean) -> Unit = {},
        onToggle60Fps: (Boolean) -> Unit = {},
        onTogglePerfBoost: (Boolean) -> Unit = {},
        onToggleFrameDrop: (Boolean) -> Unit = {},
        onSnoozeFrameDrop: () -> Unit = {},
        onApplyMitigation: () -> Unit = {},
        onSelectFpsOpt: (Int) -> Unit = {},
        onSetConsent: (Boolean) -> Unit = {},
        onConfigureHighFps: (Boolean, Int) -> Unit = { _, _ -> },
        onCycleFrameRate: () -> Unit = {},
        onCycleCrosshair: () -> Unit = {},
        onToggleEffectSound: () -> Unit = {},
        onToggleEdgeMistouchGuard: (Boolean) -> Unit = {},
        onSetAfkDimmerActive: (Boolean) -> Unit = {},
        onOneTapCooling: (() -> Unit)? = null,
        onOneTapDropGuard: (() -> Unit)? = null,
        onOneTapStorageClean: (() -> Unit)? = null
    ): OverlayCallbacks = OverlayCallbacks(
        onHomeClick = {},
        onSettingsClick = {},
        onGamesClick = {},
        onPowerExitClick = {},
        onMinimizeClick = {},
        onSelectCpuMode = {},
        onCycleFrameRate = onCycleFrameRate,
        onBoostRam = {},
        onClearCache = {},
        onPingTest = {},
        onToggleStopwatch = {},
        onResetStopwatch = {},
        onToggleActiveInfo = {},
        onToggleTurboX = {},
        onToggleDataPanel = {},
        onCycleCrosshair = onCycleCrosshair,
        onCycleScreenColor = {},
        onToggleScreenZoom = {},
        onToggleBackgroundControl = {},
        onToggleEffectSound = onToggleEffectSound,
        onToggleScreenScaling = {},
        onToggleKeyMap = {},
        onBrightnessChange = {},
        onVolumeChange = {},
        onToggleAutoRotate = {},
        onToggleAutoBrightness = {},
        onToggleNoNotifications = {},
        onToggleDnd = {},
        onOpenWifi = {},
        onScreenshotInfo = {},
        onQuickApp = { _, _ -> },
        onToggleCoolingEngine = onToggleCooling,
        onApplyCoolingPrep = onApplyCoolingPrep,
        onToggleEsportsMode = onToggleEsports,
        onToggle60FpsStable = onToggle60Fps,
        onTogglePerformanceBoost = onTogglePerfBoost,
        onToggleFrameDropProtection = onToggleFrameDrop,
        onSnoozeFrameDropWarning = onSnoozeFrameDrop,
        onApplyFrameDropMitigation = onApplyMitigation,
        onSelectFpsOptTarget = onSelectFpsOpt,
        onSetFpsOptDisplayConsent = onSetConsent,
        onConfigureHighFps = onConfigureHighFps,
        onToggleEdgeMistouchGuard = onToggleEdgeMistouchGuard,
        onSetAfkDimmerActive = onSetAfkDimmerActive,
        onOneTapCooling = onOneTapCooling,
        onOneTapDropGuard = onOneTapDropGuard,
        onOneTapStorageClean = onOneTapStorageClean
    )

    @Test
    fun `X Cooling Engine never auto-starts and toggles manually with timestamped reading`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = GamingOverlayPerfController(SystemHardwareController(context))

        // Initial state: never auto-started
        assertFalse(controller.uiState.value.xCoolingEngineActive)

        // Refreshing diagnostics alone must NOT auto-start cooling
        val telemetry = HardwareTelemetry(batteryTempCelsius = 38.4f, isCharging = true)
        val perfStatus = PerformanceEngineStatus(thermalStatusLabel = "MODERATE", thermalStatusCode = PowerManager.THERMAL_STATUS_MODERATE)
        controller.refreshDiagnostics(GameTurboSettings(), telemetry, perfStatus, nowMs = 1_700_000_000_000L)
        assertFalse(controller.uiState.value.xCoolingEngineActive)

        // Manual start records snapshot and timestamp
        val snap = controller.toggleCoolingEngine(true, telemetry, perfStatus, nowMs = 1_700_000_005_000L)
        assertTrue(controller.uiState.value.xCoolingEngineActive)
        assertEquals(38.4f, snap.batteryTempCelsius, 0.01f)
        assertTrue(snap.isCharging)
        assertNotNull(controller.uiState.value.latestCoolingReading)

        // Manual stop halts active cooling state
        controller.toggleCoolingEngine(false, telemetry, perfStatus, nowMs = 1_700_000_010_000L)
        assertFalse(controller.uiState.value.xCoolingEngineActive)
    }

    @Test
    fun `Esports Mode saves and restores prior Turbo X settings cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = GamingOverlayPerfController(SystemHardwareController(context))

        var settings = GameTurboSettings(
            cpuMode = CpuMode.BALANCED,
            lowRamOverlayMode = false,
            reduceTouchLatency = false,
            enhanceTouchSensitivity = false,
            optimizeFramePacing = false,
            smartBackgroundControl = false,
            backgroundControlEnabled = false,
            enableAdpfHints = false
        )

        controller.toggleEsportsMode(
            enable = true,
            currentSettings = settings,
            knownPackages = emptyList(),
            updateSettings = { transform -> settings = transform(settings) }
        )
        assertTrue(settings.esportsModeEnabled)
        assertEquals(CpuMode.ACCELERATION, settings.cpuMode)
        assertTrue(settings.reduceTouchLatency)
        assertTrue(settings.enhanceTouchSensitivity)
        assertTrue(settings.optimizeFramePacing)
        assertTrue(settings.lowRamOverlayMode)

        controller.toggleEsportsMode(
            enable = false,
            currentSettings = settings,
            knownPackages = emptyList(),
            updateSettings = { transform -> settings = transform(settings) }
        )
        assertFalse(settings.esportsModeEnabled)
        assertEquals(CpuMode.BALANCED, settings.cpuMode)
        assertFalse(settings.reduceTouchLatency)
        assertFalse(settings.enhanceTouchSensitivity)
        assertFalse(settings.optimizeFramePacing)
        assertFalse(settings.lowRamOverlayMode)
    }

    @Test
    fun `60FPS Stable, Performance Boost, FPS Optimization, and High FPS Mode persist and restore cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = GamingOverlayPerfController(SystemHardwareController(context))
        val modes = listOf(
            DisplayModeOption(1, 1080, 2400, 60),
            DisplayModeOption(2, 1080, 2400, 90),
            DisplayModeOption(3, 1080, 2400, 120)
        )

        var settings = GameTurboSettings(
            frameRateTarget = 90,
            fpsGameTarget = 90,
            highPerfFpsControl = true,
            displayResolutionOpt = false,
            preferredDisplayModeId = 0,
            openingAnimation = true,
            homeAnimation = true,
            lowRamOverlayMode = false
        )

        // 60 FPS Stable enable -> restore
        controller.toggle60FpsStable(true, modes) { t -> settings = t(settings) }
        assertTrue(settings.fps60StableEnabled)
        assertEquals(60, settings.frameRateTarget)
        assertEquals(1, settings.preferredDisplayModeId)

        controller.toggle60FpsStable(false, modes) { t -> settings = t(settings) }
        assertFalse(settings.fps60StableEnabled)
        assertEquals(90, settings.frameRateTarget)
        assertEquals(90, settings.fpsGameTarget)
        assertTrue(settings.highPerfFpsControl)

        // Performance Boost enable -> log actions -> restore
        val boostMsg = controller.togglePerformanceBoost(true, settings, emptyList()) { t -> settings = t(settings) }
        assertTrue(settings.performanceBoostActive)
        assertTrue(settings.lowRamOverlayMode)
        assertFalse(settings.openingAnimation)
        assertTrue(boostMsg.contains("Cleared"))

        controller.togglePerformanceBoost(false, settings, emptyList()) { t -> settings = t(settings) }
        assertFalse(settings.performanceBoostActive)
        assertFalse(settings.lowRamOverlayMode)
        assertTrue(settings.openingAnimation)

        // FPS Optimization requires consent before mutating display preference
        controller.selectFpsOptimizationTarget(120, consentGranted = false, supportedModes = modes) { t -> settings = t(settings) }
        assertEquals(120, settings.fpsOptimizationTarget)
        assertEquals(90, settings.frameRateTarget) // unchanged without consent

        controller.selectFpsOptimizationTarget(120, consentGranted = true, supportedModes = modes) { t -> settings = t(settings) }
        assertEquals(120, settings.frameRateTarget)
        assertEquals(3, settings.preferredDisplayModeId)

        controller.selectFpsOptimizationTarget(0, consentGranted = true, supportedModes = modes) { t -> settings = t(settings) }
        assertEquals(0, settings.fpsOptimizationTarget)
        assertEquals(90, settings.frameRateTarget)

        // High FPS Mode 90Hz enable -> restore
        controller.configureHighFpsMode(true, 90, modes) { t -> settings = t(settings) }
        assertTrue(settings.highFpsModeEnabled)
        assertEquals(90, settings.highFpsTargetHz)
        assertEquals(2, settings.preferredDisplayModeId)

        controller.configureHighFpsMode(false, 90, modes) { t -> settings = t(settings) }
        assertFalse(settings.highFpsModeEnabled)
        assertEquals(0, settings.preferredDisplayModeId)
    }

    @Test
    fun `Frame Drop Protection evaluates thermal and RAM pressure and enforces snooze cooldown`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = GamingOverlayPerfController(SystemHardwareController(context))

        val now = 1_700_000_000_000L
        val stressedTelemetry = HardwareTelemetry(
            batteryTempCelsius = 43.2f,
            ramUsedPercent = 88,
            supportedRefreshRates = listOf(60, 120)
        )
        val stressedPerf = PerformanceEngineStatus(
            thermalStatusLabel = "HIGH",
            thermalStatusCode = PowerManager.THERMAL_STATUS_SEVERE,
            thermalHeadroomSeconds = 0.96f,
            batterySaverActive = true
        )
        var settings = GameTurboSettings(frameDropProtectionEnabled = true)

        val highRisk = GamingOverlayPerfController.evaluateFrameDropRisk(stressedTelemetry, stressedPerf, settings, now)
        assertEquals(FrameDropRiskLevel.HIGH, highRisk.level)
        assertTrue(highRisk.bannerVisible)

        // Snooze 10m suppresses banner during cooldown
        controller.snoozeFrameDropWarning(10, nowMs = now) { t -> settings = t(settings) }
        val duringSnooze = GamingOverlayPerfController.evaluateFrameDropRisk(stressedTelemetry, stressedPerf, settings, now + 60_000L)
        assertFalse(duringSnooze.bannerVisible)
        assertTrue(duringSnooze.snoozedRemainingMinutes > 0)

        // After snooze expires banner can show again
        val afterSnooze = GamingOverlayPerfController.evaluateFrameDropRisk(stressedTelemetry, stressedPerf, settings, now + 11 * 60_000L)
        assertTrue(afterSnooze.bannerVisible)

        // Normal gaming temperatures/RAM (e.g. 42.4°C, 74% RAM) must NOT trigger distracting alert banner
        val normalGamingRisk = GamingOverlayPerfController.evaluateFrameDropRisk(
            HardwareTelemetry(batteryTempCelsius = 42.4f, ramUsedPercent = 74, supportedRefreshRates = listOf(60, 120)),
            PerformanceEngineStatus(thermalStatusLabel = "MODERATE", thermalStatusCode = PowerManager.THERMAL_STATUS_MODERATE),
            GameTurboSettings(frameDropProtectionEnabled = true),
            now
        )
        assertFalse(normalGamingRisk.bannerVisible)

        // Warm session with normal UI frame jitter (41.0°C, 75% RAM, 0.85f headroom, 14ms jitter) must stay quiet
        val warmSessionRisk = GamingOverlayPerfController.evaluateFrameDropRisk(
            HardwareTelemetry(batteryTempCelsius = 41.0f, ramUsedPercent = 75, supportedRefreshRates = listOf(60, 120)),
            PerformanceEngineStatus(
                thermalStatusLabel = "MODERATE",
                thermalStatusCode = PowerManager.THERMAL_STATUS_MODERATE,
                thermalHeadroomSeconds = 0.85f,
                framePacingJitterMs = 14.0f
            ),
            GameTurboSettings(frameDropProtectionEnabled = true),
            now
        )
        assertFalse(warmSessionRisk.bannerVisible)

        // Capability checks distinguish unsupported high-Hz vs supported vs app-pacing 30FPS
        assertEquals(CapabilityStatus.APP_PACING, GamingOverlayPerfController.evaluateFpsOptTierCapability(30, listOf(60)))
        assertEquals(CapabilityStatus.UNSUPPORTED, GamingOverlayPerfController.evaluateFpsOptTierCapability(120, listOf(60)))
        assertEquals(CapabilityStatus.SUPPORTED, GamingOverlayPerfController.evaluateFpsOptTierCapability(120, listOf(60, 120)))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `landscape overlay executes all 1-tap performance features directly in Update 1_1 dock`() {
        var currentSettings by mutableStateOf(
            GameTurboSettings(
                gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
                lowRamOverlayMode = true,
                frameRateTarget = 60
            )
        )
        var currentPerfState by mutableStateOf(
            GamingOverlayPerfUiState(
                xCoolingEngineActive = false,
                frameDropRisk = GamingOverlayPerfController.evaluateFrameDropRisk(
                    HardwareTelemetry(batteryTempCelsius = 42.5f, ramUsedPercent = 87),
                    PerformanceEngineStatus(thermalStatusCode = PowerManager.THERMAL_STATUS_SEVERE, thermalStatusLabel = "HIGH"),
                    GameTurboSettings(frameDropProtectionEnabled = true)
                )
            )
        )
        var mitigated = false

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = currentSettings,
                    telemetry = HardwareTelemetry(
                        actualFps = 60,
                        displayRefreshRateHz = 60,
                        supportedRefreshRates = listOf(60, 90, 120),
                        batteryTempCelsius = 42.5f,
                        ramUsedPercent = 87
                    ),
                    brightnessFraction = 0.7f,
                    volumeFraction = 0.6f,
                    autoBrightness = false,
                    autoRotate = true,
                    stopwatchSeconds = 0L,
                    isStopwatchRunning = false,
                    statusMessage = null,
                    performanceStatus = PerformanceEngineStatus(
                        thermalStatusLabel = "HIGH",
                        thermalStatusCode = PowerManager.THERMAL_STATUS_SEVERE
                    ),
                    overlayPerfState = currentPerfState,
                    callbacks = noopCallbacks(
                        onOneTapCooling = {
                            currentPerfState = currentPerfState.copy(xCoolingEngineActive = !currentPerfState.xCoolingEngineActive)
                        },
                        onToggleEsports = { en -> currentSettings = currentSettings.copy(esportsModeEnabled = en) },
                        onToggle60Fps = { en -> currentSettings = currentSettings.copy(fps60StableEnabled = en) },
                        onTogglePerfBoost = { en -> currentSettings = currentSettings.copy(performanceBoostActive = en) },
                        onOneTapDropGuard = {
                            currentSettings = currentSettings.copy(frameDropProtectionEnabled = !currentSettings.frameDropProtectionEnabled)
                        },
                        onApplyMitigation = { mitigated = true },
                        onSnoozeFrameDrop = {
                            currentPerfState = currentPerfState.copy(
                                frameDropRisk = currentPerfState.frameDropRisk.copy(bannerVisible = false)
                            )
                        },
                        onCycleFrameRate = {
                            val next = if (currentSettings.frameRateTarget == 60) 90 else 120
                            currentSettings = currentSettings.copy(frameRateTarget = next, highFpsModeEnabled = true)
                        },
                        onCycleCrosshair = {
                            currentSettings = currentSettings.copy(crosshairStyle = CrosshairStyle.RETICLE)
                        },
                        onToggleEffectSound = {
                            currentSettings = currentSettings.copy(effectSoundEnabled = true, eqPreset = EqPreset.FPS_FOOTSTEPS)
                        },
                        onToggleEdgeMistouchGuard = { en ->
                            currentSettings = currentSettings.copy(edgeMistouchGuard = en)
                        },
                        onSetAfkDimmerActive = { en ->
                            currentSettings = currentSettings.copy(afkDimmerActive = en)
                        }
                    )
                )
            }
        }

        composeTestRule.waitForIdle()
        // Old cluttered Performance Suite trigger & popup sheet are gone
        assertEquals(0, composeTestRule.onAllNodesWithTag("perf_suite_trigger_chip").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("perf_suite_sheet_root").fetchSemanticsNodes().size)

        // Alert banner mitigates in 1 tap and snoozes cleanly
        composeTestRule.onNodeWithTag("frame_drop_alert_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("frame_drop_banner_open").performClick()
        assertTrue(mitigated)
        composeTestRule.onNodeWithTag("frame_drop_banner_snooze").performClick()
        composeTestRule.waitForIdle()
        assertFalse(currentPerfState.frameDropRisk.bannerVisible)

        // PRO & CORE Page 1: Esports, Cool Boost, Perf Boost, High FPS
        composeTestRule.onNodeWithTag("overlay_tool_esports").performScrollTo().performClick()
        assertTrue(currentSettings.esportsModeEnabled)
        composeTestRule.onNodeWithTag("overlay_tool_perf_boost").performScrollTo().performClick()
        assertTrue(currentSettings.performanceBoostActive)
        composeTestRule.onNodeWithTag("overlay_tool_cooling").performScrollTo().performClick()
        assertTrue(currentPerfState.xCoolingEngineActive)
        composeTestRule.onNodeWithTag("overlay_tool_framerate").performScrollTo().performClick()
        assertEquals(90, currentSettings.frameRateTarget)

        // PRO & CORE Page 2: 60 FPS & Drop Guard
        composeTestRule.onNodeWithTag("core_tools_page_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_tool_drop_guard").performScrollTo().performClick()
        assertFalse(currentSettings.frameDropProtectionEnabled)
        composeTestRule.onNodeWithTag("overlay_tool_drop_guard").performScrollTo().performClick()
        assertTrue(currentSettings.frameDropProtectionEnabled)
        composeTestRule.onNodeWithTag("overlay_tool_fps60").performScrollTo().performClick()
        assertTrue(currentSettings.fps60StableEnabled)

        // PRO & CORE Page 3: Touch Lock
        composeTestRule.onNodeWithTag("core_tools_page_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_tool_edge_guard").performScrollTo().performClick()
        assertTrue(currentSettings.edgeMistouchGuard)

        // Bottom dock Crosshair & SYSTEM TOOLS 1-tap Audio Pro (no popup sheet!) + Page 2 AFK Dim
        composeTestRule.onNodeWithTag("overlay_tool_crosshair").performClick()
        assertEquals(CrosshairStyle.RETICLE, currentSettings.crosshairStyle)

        composeTestRule.onNodeWithTag("overlay_tool_audio_pro").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(EqPreset.FPS_FOOTSTEPS, currentSettings.eqPreset)
        assertEquals(0, composeTestRule.onAllNodesWithTag("modeb_audio_pro_sheet").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("sys_tools_page_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_tile_afk_dimmer").performScrollTo().performClick()
        assertTrue(currentSettings.afkDimmerActive)
    }

    @Test
    @Config(sdk = [36])
    fun `GameTurboViewModel 1-tap overlay handlers clean silently without modal dialog`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.GameTurboViewModel(app)
        vm.oneTapCooling()
        assertTrue(vm.overlayPerfState.value.xCoolingEngineActive)
        vm.oneTapOverlayStorageClean()
        // Overlay storage clean runs silently without opening StoragePressureCleanerDialog
        assertFalse(vm.storageCleanState.value.isVisible)
        vm.oneTapCooling()
        assertFalse(vm.overlayPerfState.value.xCoolingEngineActive)
    }
}
