package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.example.data.AudioFxEngineStatus
import com.example.data.CpuMode
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.PluginShareCodec
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemRefreshLockState
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.OverlayCallbacks
import com.example.ui.screens.GamePanelStyleSection
import com.example.ui.theme.TurboGameXTheme
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePresetCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w840dp-h412dp")
class TurboXGameGenie10OverlayTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `settings_and_share_codec_support_turbo_x_game_genie_1_0`() {
        var selectedStyle by mutableStateOf(GamePanelStyle.TURBO_X_PANEL_1_0)

        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    GamePanelStyleSection(
                        selectedStyle = selectedStyle,
                        onSelectStyle = { selectedStyle = it }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("panel_style_X_MODE_DOCK").assertDoesNotExist()
        composeTestRule.onNodeWithTag("panel_style_ROG_1_2_NEW").assertDoesNotExist()
        composeTestRule.onNodeWithTag("panel_style_TURBO_X_GAME_GENIE_1_0").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Turbo X Game Genie 1.0").assertIsDisplayed()

        composeTestRule.onNodeWithTag("panel_style_TURBO_X_GAME_GENIE_1_0").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GamePanelStyle.TURBO_X_GAME_GENIE_1_0, selectedStyle)

        val encoded = PluginShareCodec.exportSetup(GameTurboSettings(gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0))
        val decoded = PluginShareCodec.importSetup(encoded)
        assertEquals(GamePanelStyle.TURBO_X_GAME_GENIE_1_0, decoded?.gamePanelStyle)
    }

    @Test
    fun `turbo_x_game_genie_1_0_animates_and_executes_dock_1_1_features`() {
        var selectedCpu: CpuMode? = null
        var fpsCycled = false
        var dataPanelToggled = false
        var pingClicked = false
        var screenshotClicked = false
        var turboXToggled = false
        var noNotifToggled = false
        var coolingToggled = false
        var zoomToggled = false
        var ramBoosted = false
        var minimized = false

        val callbacks = OverlayCallbacks(
            onHomeClick = {},
            onSettingsClick = {},
            onGamesClick = {},
            onPowerExitClick = {},
            onMinimizeClick = { minimized = true },
            onSelectCpuMode = { selectedCpu = it },
            onCycleFrameRate = { fpsCycled = true },
            onBoostRam = { ramBoosted = true },
            onClearCache = {},
            onPingTest = { pingClicked = true },
            onToggleStopwatch = {},
            onResetStopwatch = {},
            onToggleActiveInfo = {},
            onToggleTurboX = { turboXToggled = true },
            onToggleDataPanel = { dataPanelToggled = true },
            onCycleCrosshair = {},
            onCycleScreenColor = {},
            onToggleScreenZoom = { zoomToggled = true },
            onToggleBackgroundControl = {},
            onToggleEffectSound = {},
            onToggleScreenScaling = {},
            onToggleKeyMap = {},
            onBrightnessChange = {},
            onVolumeChange = {},
            onToggleAutoRotate = {},
            onToggleAutoBrightness = {},
            onToggleNoNotifications = { noNotifToggled = true },
            onToggleDnd = {},
            onOpenWifi = {},
            onScreenshotInfo = { screenshotClicked = true },
            onQuickApp = { _, _ -> },
            onToggleCoolingEngine = { coolingToggled = true }
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(
                        gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
                        cpuMode = CpuMode.MAX_PERFORMANCE,
                        lowRamOverlayMode = false,
                        dataPanelVisible = true
                    ),
                    telemetry = HardwareTelemetry(
                        cpuFreqMHz = 2150,
                        ramUsedPercent = 64,
                        batteryPercent = 84,
                        actualFps = 120,
                        batteryTempCelsius = 35.4f
                    ),
                    brightnessFraction = 0.72f,
                    volumeFraction = 0.60f,
                    autoBrightness = false,
                    autoRotate = true,
                    stopwatchSeconds = 0L,
                    isStopwatchRunning = false,
                    statusMessage = null,
                    callbacks = callbacks,
                    performanceStatus = PerformanceEngineStatus(),
                    overlayPerfState = GamingOverlayPerfUiState(),
                    audioFxStatus = AudioFxEngineStatus(),
                    storageHealth = StorageRamHealthSnapshot(),
                    refreshLockState = SystemRefreshLockState(),
                    voiceState = VoiceEngineUiState(),
                    voicePresets = VoicePresetCatalog.builtInPresets,
                    compactWindowMode = true,
                    forceWideLandscape = true
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(900L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("overlay_genie10_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_upper_crown").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_xmode_ribbon").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_status_row").assertIsDisplayed()
        composeTestRule.onNodeWithText("TURBO X").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_page_switch").assertDoesNotExist()
        composeTestRule.onNodeWithText("X-MODE").assertIsDisplayed()
        composeTestRule.onNodeWithText("84%").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_cpu_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_gpu_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_data_panel_card").assertIsDisplayed()

        // Verify all 4 crown mode rings are visible without clipping
        composeTestRule.onNodeWithTag("overlay_cpu_MAX_PERFORMANCE").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_cpu_ACCELERATION").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_cpu_ENERGY_SAVING").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_cpu_BALANCED").assertIsDisplayed()

        composeTestRule.onNodeWithTag("overlay_cpu_ACCELERATION").performClick()
        assertEquals(CpuMode.ACCELERATION, selectedCpu)

        composeTestRule.onNodeWithTag("overlay_tool_framerate").performClick()
        composeTestRule.onNodeWithTag("overlay_tool_data_panel").performClick()
        composeTestRule.onNodeWithTag("overlay_tile_screenshot").performClick()
        composeTestRule.onNodeWithTag("overlay_tool_ping").performClick()
        composeTestRule.onNodeWithTag("overlay_tile_no_notif").performClick()
        composeTestRule.onNodeWithTag("overlay_tool_turbo_x").performClick()
        composeTestRule.onNodeWithTag("genie_gpu_badge").performClick()

        assertTrue(fpsCycled)
        assertTrue(dataPanelToggled)
        assertTrue(screenshotClicked)
        assertTrue(pingClicked)
        assertTrue(noNotifToggled)
        assertTrue(turboXToggled)
        assertTrue(ramBoosted)

        // Extra tools are accessed via smooth vertical scrolling instead of 1/2 page switching
        composeTestRule.onNodeWithTag("genie_left_scroll_wing").performTouchInput { swipeUp() }
        composeTestRule.onNodeWithTag("genie_right_scroll_wing").performTouchInput { swipeUp() }
        composeTestRule.mainClock.advanceTimeBy(450L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_tool_cooling").performClick()
        composeTestRule.onNodeWithTag("overlay_tool_zoom").performClick()
        assertTrue(coolingToggled)
        assertTrue(zoomToggled)

        composeTestRule.onNodeWithTag("genie_armoury_mark").performClick()
        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_voice_drawer").assertIsDisplayed()

        composeTestRule.onNodeWithTag("genie_crown_info_btn").performClick()
        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("genie_quick_ctrl_drawer").assertIsDisplayed()

        // Tapping outside the bottom overlay closes it immediately
        composeTestRule.onNodeWithTag("overlay_genie_backdrop_scrim").performTouchInput {
            click(Offset(centerX, top + 20f))
        }
        assertTrue(minimized)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `turbo_x_game_genie_1_0_renders_cleanly_in_portrait`() {
        val callbacks = OverlayCallbacks(
            onHomeClick = {}, onSettingsClick = {}, onGamesClick = {}, onPowerExitClick = {},
            onMinimizeClick = {}, onSelectCpuMode = {}, onCycleFrameRate = {}, onBoostRam = {},
            onClearCache = {}, onPingTest = {}, onToggleStopwatch = {}, onResetStopwatch = {},
            onToggleActiveInfo = {}, onToggleTurboX = {}, onToggleDataPanel = {}, onCycleCrosshair = {},
            onCycleScreenColor = {}, onToggleScreenZoom = {}, onToggleBackgroundControl = {},
            onToggleEffectSound = {}, onToggleScreenScaling = {}, onToggleKeyMap = {},
            onBrightnessChange = {}, onVolumeChange = {}, onToggleAutoRotate = {},
            onToggleAutoBrightness = {}, onToggleNoNotifications = {}, onToggleDnd = {},
            onOpenWifi = {}, onScreenshotInfo = {}, onQuickApp = { _, _ -> }
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(
                        gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
                        lowRamOverlayMode = true
                    ),
                    telemetry = HardwareTelemetry(cpuFreqMHz = 1800, ramUsedPercent = 58, batteryPercent = 84),
                    brightnessFraction = 0.6f,
                    volumeFraction = 0.7f,
                    autoBrightness = false,
                    autoRotate = true,
                    stopwatchSeconds = 0L,
                    isStopwatchRunning = false,
                    statusMessage = null,
                    callbacks = callbacks,
                    compactWindowMode = false
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("overlay_genie10_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_upper_crown").assertIsDisplayed()
        composeTestRule.onNodeWithTag("genie_xmode_ribbon").assertIsDisplayed()
    }
}
