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
@Config(sdk = [36], qualifiers = "w800dp-h412dp")
class Rog12NewOverlayTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `settings_and_share_codec_support_rog_1_2_new_alongside_turbo_x_dock`() {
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
        composeTestRule.onNodeWithText("ROG 1.2 New").assertIsDisplayed()

        composeTestRule.onNodeWithTag("panel_style_ROG_1_2_NEW").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GamePanelStyle.ROG_1_2_NEW, selectedStyle)

        val encoded = PluginShareCodec.exportSetup(GameTurboSettings(gamePanelStyle = GamePanelStyle.ROG_1_2_NEW))
        val decoded = PluginShareCodec.importSetup(encoded)
        assertEquals(GamePanelStyle.ROG_1_2_NEW, decoded?.gamePanelStyle)
    }

    @Test
    fun `rog_1_2_new_overlay_renders_wings_abcd_core_and_executes_all_real_actions`() {
        var coolingToggled = false
        var fpsCycled = false
        var ramBoosted = false
        var turboXToggled = false
        var selectedCpu: CpuMode? = null
        var esportsToggled = false
        var crosshairCycled = false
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
            onPingTest = {},
            onToggleStopwatch = {},
            onResetStopwatch = {},
            onToggleActiveInfo = {},
            onToggleTurboX = { turboXToggled = true },
            onToggleDataPanel = {},
            onCycleCrosshair = { crosshairCycled = true },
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
            onToggleCoolingEngine = { coolingToggled = true },
            onToggleEsportsMode = { esportsToggled = true }
        )

        composeTestRule.mainClock.autoAdvance = false
        try {
            composeTestRule.setContent {
                TurboGameXTheme {
                    GamePanelOverlayContent(
                        settings = GameTurboSettings(
                            gamePanelStyle = GamePanelStyle.ROG_1_2_NEW,
                            cpuUnitFormat = CpuUnitFormat.MHZ,
                            lowRamOverlayMode = false
                        ),
                        telemetry = HardwareTelemetry(
                            cpuFreqMHz = 2850,
                            ramUsedPercent = 64,
                            batteryTempCelsius = 36.5f,
                            actualFps = 120,
                            batteryPercent = 84
                        ),
                        brightnessFraction = 0.7f,
                        volumeFraction = 0.6f,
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
            // Advance past entrance deploy spring animation
            repeat(20) { composeTestRule.mainClock.advanceTimeBy(25) }

            composeTestRule.onNodeWithTag("overlay_rog12_root").assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_top_telemetry_ridge").assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_dock_surface").assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_mhz_wing").assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_ram_wing").assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_center_core").assertIsDisplayed()
            composeTestRule.onNodeWithTag("overlay_tool_cooling").assertIsDisplayed()
            composeTestRule.onNodeWithTag("overlay_tool_framerate").assertIsDisplayed()
            composeTestRule.onNodeWithTag("overlay_voice_fx_pill").assertIsDisplayed()
            composeTestRule.onNodeWithTag("update11_quick_control_pill").assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_slot_a", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_slot_b", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_slot_c", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("rog12_slot_d", useUnmergedTree = true).assertIsDisplayed()

            // Verify real telemetry values on left MHz wing & right RAM wing
            composeTestRule.onNodeWithText("2850").assertIsDisplayed()
            composeTestRule.onNodeWithText("64%").assertIsDisplayed()

            // Trigger Slot A (Cool), Slot B (FPS), Center Core (CPU Mode, TURBO X, BOOST), Crosshair
            composeTestRule.onNodeWithTag("overlay_tool_cooling").performClick()
            composeTestRule.onNodeWithTag("overlay_tool_framerate").performClick()
            composeTestRule.onNodeWithTag("overlay_cpu_MAX_PERFORMANCE").performClick()
            composeTestRule.onNodeWithTag("overlay_tool_turbo_x").performClick()
            composeTestRule.onNodeWithTag("overlay_ram_boost_pill").performClick()
            composeTestRule.onNodeWithTag("overlay_tool_crosshair").performClick()
            repeat(6) { composeTestRule.mainClock.advanceTimeBy(25) }

            assertTrue(coolingToggled)
            assertTrue(fpsCycled)
            assertEquals(CpuMode.MAX_PERFORMANCE, selectedCpu)
            assertTrue(turboXToggled)
            assertTrue(ramBoosted)
            assertTrue(crosshairCycled)

            // Slot C opens Voice FX drawer cleanly inside ROG 1.2 New
            composeTestRule.onNodeWithTag("overlay_voice_fx_pill").performClick()
            repeat(12) { composeTestRule.mainClock.advanceTimeBy(25) }
            composeTestRule.onNodeWithTag("overlay_voice_drawer").assertIsDisplayed()

            // Slot D switches to ROG Tactical Tools Drawer & triggers Esports Mode
            composeTestRule.onNodeWithTag("update11_quick_control_pill").performClick()
            repeat(12) { composeTestRule.mainClock.advanceTimeBy(25) }
            composeTestRule.onNodeWithTag("rog12_tools_drawer").assertIsDisplayed()
            composeTestRule.onNodeWithTag("overlay_tool_esports").performClick()
            assertTrue(esportsToggled)

            // Top ridge hide button collapses overlay cleanly
            composeTestRule.onNodeWithTag("overlay_hide_btn").performClick()
            assertTrue(minimized)
        } finally {
            composeTestRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `rog_1_2_new_overlay_renders_cleanly_in_portrait_and_low_ram_mode`() {
        val callbacks = OverlayCallbacks(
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
            onQuickApp = { _, _ -> }
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(
                        gamePanelStyle = GamePanelStyle.ROG_1_2_NEW,
                        lowRamOverlayMode = true
                    ),
                    telemetry = HardwareTelemetry(cpuFreqMHz = 1950, ramUsedPercent = 52),
                    brightnessFraction = 0.5f,
                    volumeFraction = 0.5f,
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

        composeTestRule.onNodeWithTag("overlay_rog12_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rog12_mhz_wing").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rog12_ram_wing").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rog12_center_core").assertIsDisplayed()
    }
}
