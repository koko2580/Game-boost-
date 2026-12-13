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
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceEngineStatus
import com.example.data.PerformanceTuningEngine
import com.example.data.RefreshLockCapability
import com.example.data.RefreshRateGuardEngine
import com.example.data.SystemRefreshLockState
import com.example.data.SystemRefreshSnapshot
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.OverlayCallbacks
import com.example.ui.screens.HyperLabTab
import com.example.ui.screens.HyperPerformanceLabScreen
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Refresh120HzSuiteTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `feature_1_refresh_snapshot_roundtrip_and_target_resolution`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val guard = RefreshRateGuardEngine(context)

        val adbCmd = guard.buildAdbGrantCommand()
        assertTrue(adbCmd.contains("WRITE_SECURE_SETTINGS"))
        assertTrue(adbCmd.contains(context.packageName))

        val snap = SystemRefreshSnapshot(
            sysMinRefreshRate = null,
            sysPeakRefreshRate = "120.0",
            sysUserRefreshRate = "60",
            globalMinRefreshRate = null,
            globalPeakRefreshRate = "120",
            secMiuiRefreshRate = null
        )
        val decoded = SystemRefreshSnapshot.decode(snap.encode())
        assertNotNull(decoded)
        assertNull(decoded?.sysMinRefreshRate)
        assertEquals("120.0", decoded?.sysPeakRefreshRate)
        assertEquals("60", decoded?.sysUserRefreshRate)
        assertNull(decoded?.secMiuiRefreshRate)

        assertEquals(120, RefreshRateGuardEngine.resolveSupportedRefreshTarget(120, listOf(60, 90, 120)))
        assertEquals(90, RefreshRateGuardEngine.resolveSupportedRefreshTarget(90, listOf(60, 90, 120)))
        assertEquals(120, RefreshRateGuardEngine.resolveSupportedRefreshTarget(144, listOf(60, 90, 120)))
    }

    @Test
    fun `feature_3_and_7_surface_vote_and_adpf_cadence_update_engine_status`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = PerformanceTuningEngine(context)

        val enabledVote = engine.applySurfaceFrameRateVote(
            surface = null,
            targetHz = 120,
            enabled = true
        )
        assertTrue(enabledVote.active)
        assertEquals(120, enabledVote.hz)
        assertTrue(enabledVote.methodLabel.contains("120Hz"))
        assertTrue(engine.status.value.surfaceVoteActive)

        val disabledVote = engine.applySurfaceFrameRateVote(
            surface = null,
            targetHz = 120,
            enabled = false
        )
        assertFalse(disabledVote.active)
        assertEquals(60, disabledVote.hz)
        assertFalse(engine.status.value.surfaceVoteActive)

        val statusGuardOn = engine.applyProfile(
            settings = GameTurboSettings(adpfContinuousGuardEnabled = true),
            supportedRates = listOf(60, 90, 120)
        )
        assertEquals(85L, statusGuardOn.adpfReportCadenceMs)

        val statusGuardOff = engine.applyProfile(
            settings = GameTurboSettings(adpfContinuousGuardEnabled = false),
            supportedRates = listOf(60, 90, 120)
        )
        assertEquals(350L, statusGuardOff.adpfReportCadenceMs)
    }

    @Test
    fun `feature_6_game_playbooks_and_checklist_persistence_roundtrip`() {
        val mlbb = RefreshRateGuardEngine.getPlaybookForGame("com.mobile.legends", "Mobile Legends")
        assertTrue(mlbb.loadingScreenNote.contains("60 FPS"))
        assertTrue(mlbb.steps.any { it.id == "mlbb_refresh" })

        val pubg = RefreshRateGuardEngine.getPlaybookForGame("com.tencent.ig", "PUBG Mobile")
        assertTrue(pubg.recommendedInGamePreset.contains("Smooth"))

        var json = ""
        json = RefreshRateGuardEngine.toggleChecklistStep(json, "com.mobile.legends", "mlbb_refresh")
        val afterAdd = RefreshRateGuardEngine.decodeChecklistState(json)
        assertTrue("mlbb_refresh" in afterAdd["com.mobile.legends"].orEmpty())

        json = RefreshRateGuardEngine.toggleChecklistStep(json, "com.mobile.legends", "mlbb_refresh")
        val afterRemove = RefreshRateGuardEngine.decodeChecklistState(json)
        assertTrue(afterRemove["com.mobile.legends"].isNullOrEmpty())
    }

    @Test
    fun `hyper_lab_120hz_tab_renders_and_dispatches_all_4_feature_actions`() {
        val mlbb = InstalledAppInfo("com.mobile.legends", "Mobile Legends", "2.2", isSystemApp = false)
        var adbCopied = false
        var selectedHz = 60
        var surfaceVoteToggled: Boolean? = null
        var adpfGuardToggled: Boolean? = null
        var toggledStep: Pair<String, String>? = null

        val lockState = SystemRefreshLockState(
            isLocked = false,
            targetHz = 120,
            hasWriteSecureSettings = false,
            shizukuInstalled = true,
            capability = RefreshLockCapability.NEEDS_ADB_PERMISSION,
            statusDetail = "Grant 1-time ADB or Shizuku permission",
            adbGrantCommand = "adb shell pm grant com.turbo.x android.permission.WRITE_SECURE_SETTINGS"
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                HyperPerformanceLabScreen(
                    settings = GameTurboSettings(
                        selectedGamePackage = "com.mobile.legends",
                        overlaySurfaceVoteEnabled = false,
                        adpfContinuousGuardEnabled = false
                    ),
                    telemetry = HardwareTelemetry(
                        actualFps = 120,
                        displayRefreshRateHz = 120,
                        supportedRefreshRates = listOf(60, 90, 120)
                    ),
                    hyperState = HyperPerfUiState(refreshLockState = lockState),
                    addedGames = listOf(mlbb),
                    statusMessage = null,
                    onSavePerGameProfile = {},
                    onDeletePerGameProfile = {},
                    onToggleWifiLowLatency = {},
                    onRunDnsBenchmark = {},
                    onSelectDns = {},
                    onToggleBandwidthGuard = {},
                    onScanBandwidth = {},
                    onRefreshRamHogs = {},
                    onForceStopApp = {},
                    onToggleChargeHeat = {},
                    onApplyRecommendedFps = {},
                    onToggleSelfThrottle = {},
                    onToggleOledSaver = { _, _ -> },
                    onRecordTouchSamples = {},
                    onUpdateTouchCalibration = { _, _ -> },
                    onRunShaderWarmup = {},
                    onToggleAutoShaderWarmup = {},
                    onBack = {},
                    performanceStatus = PerformanceEngineStatus(
                        surfaceVoteActive = true,
                        surfaceVoteHz = 120,
                        surfaceVoteMethod = "Surface.setFrameRate ALWAYS (120Hz)",
                        adpfReportsPerSec = 11,
                        adpfTargetDurationMs = 6.5f
                    ),
                    onSelectSystemRefreshTargetHz = { selectedHz = it },
                    onCopyAdbRefreshCommand = { adbCopied = true },
                    onToggleOverlaySurfaceVote = { surfaceVoteToggled = it },
                    onToggleAdpfContinuousGuard = { adpfGuardToggled = it },
                    onToggleGameChecklistStep = { pkg, step -> toggledStep = pkg to step }
                )
            }
        }

        composeTestRule.onNodeWithTag("hyper_tab_${HyperLabTab.REFRESH_120HZ.name}").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hyper_card_system_refresh_lock").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sys_lock_hz_90").performScrollTo().performClick()
        assertEquals(90, selectedHz)

        composeTestRule.onNodeWithTag("copy_adb_grant_btn").performScrollTo().performClick()
        assertTrue(adbCopied)

        composeTestRule.onNodeWithTag("hyper_card_surface_and_adpf").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_overlay_surface_vote").performScrollTo().performClick()
        assertEquals(true, surfaceVoteToggled)

        composeTestRule.onNodeWithTag("toggle_adpf_clock_guard").performScrollTo().performClick()
        assertEquals(true, adpfGuardToggled)

        composeTestRule.onNodeWithTag("hyper_card_ingame_assistant").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("assistant_step_mlbb_refresh").performScrollTo().performClick()
        assertEquals("com.mobile.legends" to "mlbb_refresh", toggledStep)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `overlay_120hz_fix_tool_opens_in_game_assistant_sheet_and_toggles_modes`() {
        var surfaceVoteToggled: Boolean? = null
        var settingsState by mutableStateOf(
            GameTurboSettings(
                gamePanelStyle = GamePanelStyle.GAMESPACE_COCKPIT,
                selectedGamePackage = "com.mobile.legends",
                overlaySurfaceVoteEnabled = true,
                adpfContinuousGuardEnabled = false,
                lowRamOverlayMode = true
            )
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = settingsState,
                    telemetry = HardwareTelemetry(
                        actualFps = 60,
                        displayRefreshRateHz = 60,
                        supportedRefreshRates = listOf(60, 120)
                    ),
                    brightnessFraction = 0.7f,
                    volumeFraction = 0.6f,
                    autoBrightness = false,
                    autoRotate = false,
                    stopwatchSeconds = 0L,
                    isStopwatchRunning = false,
                    statusMessage = null,
                    callbacks = OverlayCallbacks(
                        onHomeClick = {},
                        onSettingsClick = {},
                        onGamesClick = {},
                        onPowerExitClick = {},
                        onMinimizeClick = {},
                        onSelectCpuMode = {},
                        onCycleFrameRate = {},
                        onBoostRam = {},
                        onClearCache = {},
                        onPingTest = {},
                        onToggleStopwatch = {},
                        onResetStopwatch = {},
                        onToggleActiveInfo = {},
                        onToggleTurboX = {},
                        onToggleDataPanel = {},
                        onCycleCrosshair = {},
                        onCycleScreenColor = {},
                        onToggleScreenZoom = {},
                        onToggleBackgroundControl = {},
                        onToggleEffectSound = {},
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
                        onToggleOverlaySurfaceVote = {
                            surfaceVoteToggled = it
                            settingsState = settingsState.copy(overlaySurfaceVoteEnabled = it)
                        }
                    ),
                    performanceStatus = PerformanceEngineStatus(
                        surfaceVoteActive = true,
                        surfaceVoteHz = 120,
                        surfaceVoteMethod = "Surface.setFrameRate ALWAYS (120Hz)"
                    ),
                    activeGamePackage = "com.mobile.legends",
                    activeGameLabel = "Mobile Legends"
                )
            }
        }

        composeTestRule.onNodeWithTag("overlay_tool_120hz_fix").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("overlay_120hz_assistant_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("120HZ ANTI-DROP SUITE").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_sheet_toggle_surface_vote").performClick()
        assertEquals(false, surfaceVoteToggled)

        composeTestRule.onNodeWithTag("close_overlay_120hz_sheet").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_120hz_assistant_sheet").assertDoesNotExist()
    }
}
