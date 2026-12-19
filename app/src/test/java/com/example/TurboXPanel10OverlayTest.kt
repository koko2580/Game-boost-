package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.AudioFxEngineStatus
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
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
class TurboXPanel10OverlayTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `settings_and_share_codec_support_turbo_x_panel_1_0`() {
        var selectedStyle by mutableStateOf(GamePanelStyle.X_MODE_DOCK)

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

        composeTestRule.onNodeWithTag("panel_style_X_MODE_DOCK").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel_style_ROG_1_2_NEW").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel_style_TURBO_X_PANEL_1_0").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Turbo X Panel 1.0").assertIsDisplayed()

        composeTestRule.onNodeWithTag("panel_style_TURBO_X_PANEL_1_0").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GamePanelStyle.TURBO_X_PANEL_1_0, selectedStyle)

        val encoded = PluginShareCodec.exportSetup(GameTurboSettings(gamePanelStyle = GamePanelStyle.TURBO_X_PANEL_1_0))
        val decoded = PluginShareCodec.importSetup(encoded)
        assertEquals(GamePanelStyle.TURBO_X_PANEL_1_0, decoded?.gamePanelStyle)
    }

    @Test
    fun `turbo_x_panel_1_0_renders_screenshot_layout_and_executes_dock_1_1_features`() {
        var homeClicked = false
        var settingsClicked = false
        var selectedCpu: CpuMode? = null
        var ramBoosted = false
        var turboXToggled = false
        var fpsCycled = false
        var dataPanelToggled = false
        var quickAppCalled: String? = null
        var cacheCleared = false
        var minimized = false

        val callbacks = OverlayCallbacks(
            onHomeClick = { homeClicked = true },
            onSettingsClick = { settingsClicked = true },
            onGamesClick = {},
            onPowerExitClick = {},
            onMinimizeClick = { minimized = true },
            onSelectCpuMode = { selectedCpu = it },
            onCycleFrameRate = { fpsCycled = true },
            onBoostRam = { ramBoosted = true },
            onClearCache = { cacheCleared = true },
            onPingTest = {},
            onToggleStopwatch = {},
            onResetStopwatch = {},
            onToggleActiveInfo = {},
            onToggleTurboX = { turboXToggled = true },
            onToggleDataPanel = { dataPanelToggled = true },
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
            onQuickApp = { _, url -> quickAppCalled = url }
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(
                        gamePanelStyle = GamePanelStyle.TURBO_X_PANEL_1_0,
                        cpuMode = CpuMode.ACCELERATION,
                        cpuUnitFormat = CpuUnitFormat.MHZ,
                        lowRamOverlayMode = true,
                        dataPanelVisible = true
                    ),
                    telemetry = HardwareTelemetry(
                        cpuFreqMHz = 1457,
                        ramUsedPercent = 79,
                        actualFps = 120,
                        batteryTempCelsius = 36.2f
                    ),
                    brightnessFraction = 0.72f,
                    volumeFraction = 0.65f,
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
        composeTestRule.waitForIdle()

        // Verify signature split chevron elements from the screenshot
        composeTestRule.onNodeWithTag("overlay_panel10_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_cpu_vortex").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_ram_vortex").assertIsDisplayed()
        composeTestRule.onNodeWithText("1457").assertIsDisplayed()
        composeTestRule.onNodeWithText("79%").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_brightness_eq").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_volume_eq").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_data_panel_card").assertIsDisplayed()

        // Header buttons + quick apps
        composeTestRule.onNodeWithTag("panel10_btn_home").performClick()
        composeTestRule.onNodeWithTag("panel10_btn_settings").performClick()
        composeTestRule.onNodeWithTag("panel10_app_youtube").performClick()
        assertTrue(homeClicked)
        assertTrue(settingsClicked)
        assertEquals("https://m.youtube.com", quickAppCalled)

        // CPU hex dropdown & RAM hex dropdown
        composeTestRule.onNodeWithTag("panel10_cpu_mode_pill").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_cpu_MAX_PERFORMANCE").performClick()
        assertEquals(CpuMode.MAX_PERFORMANCE, selectedCpu)

        composeTestRule.onNodeWithTag("panel10_ram_mode_pill").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_tool_turbo_x").performClick()
        assertTrue(turboXToggled)

        // Right 2-column grid tiles
        composeTestRule.onNodeWithTag("overlay_tool_framerate").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("overlay_ram_boost_pill").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("panel10_tile_clear_trash").performScrollTo().performClick()
        assertTrue(fpsCycled)
        assertTrue(ramBoosted)
        assertTrue(cacheCleared)

        // Left tool strip: Data Panel, View Toggle Grid, Voice FX & Quick Ctrl drawers
        composeTestRule.onNodeWithTag("overlay_tool_data_panel").performScrollTo().performClick()
        assertTrue(dataPanelToggled)

        composeTestRule.onNodeWithTag("panel10_view_grid").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_voice_fx_pill").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_voice_drawer").assertIsDisplayed()

        composeTestRule.onNodeWithTag("update11_quick_control_pill").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panel10_quick_ctrl_drawer").assertIsDisplayed()

        composeTestRule.onNodeWithTag("overlay_hide_btn").performClick()
        assertTrue(minimized)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `turbo_x_panel_1_0_renders_cleanly_in_portrait`() {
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
                        gamePanelStyle = GamePanelStyle.TURBO_X_PANEL_1_0,
                        lowRamOverlayMode = true
                    ),
                    telemetry = HardwareTelemetry(cpuFreqMHz = 1457, ramUsedPercent = 79),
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

        composeTestRule.onNodeWithTag("overlay_panel10_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_cpu_vortex").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panel10_ram_vortex").assertIsDisplayed()
    }
}
