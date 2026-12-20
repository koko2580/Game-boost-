package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.DownscalePreset
import com.example.data.GameTurboSettings
import com.example.data.GameVisualFilterPreset
import com.example.data.LiveNetworkMonitorSnapshot
import com.example.data.PingProbeSample
import com.example.data.PrivateDnsPreset
import com.example.data.ScreenRecorderUiState
import com.example.data.SensitivityGamePreset
import com.example.data.SensitivityProfileTier
import com.example.data.TouchHzStats
import com.example.data.Update14DownscaleEngine
import com.example.data.Update14NetworkAnalyzer
import com.example.data.Update14SensitivityCalculator
import com.example.data.Update14VisualFilterMath
import com.example.ui.screens.Update14StudioScreen
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Update14FeaturesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `downscale engine computes even target dimensions, GPU savings, and valid ADB commands`() {
        val plan = Update14DownscaleEngine.buildPlan(
            packageName = "com.tencent.ig",
            preset = DownscalePreset.ESPORTS_75,
            nativeWidthPx = 1080,
            nativeHeightPx = 2400,
            targetFps = 90,
            sdkInt = 34
        )
        assertEquals(810, plan.targetWidthPx)
        assertEquals(1800, plan.targetHeightPx)
        assertTrue(plan.pixelReductionPercent in 40..46)
        assertTrue(plan.supportsPerGameCmdGame)
        assertEquals("adb shell cmd game set --mode 2 --downscale 0.75 --fps 90 com.tencent.ig", plan.perGameAdbCommand)
        assertEquals("adb shell cmd game reset com.tencent.ig", plan.perGameResetCommand)
        assertEquals("adb shell wm size 810x1800", plan.globalWmSizeCommand)
        assertEquals("adb shell wm size reset", plan.globalWmResetCommand)
    }

    @Test
    fun `downscale profile map encodes and decodes cleanly`() {
        val original = mapOf(
            "com.tencent.ig" to DownscalePreset.ULTRA_70,
            "com.mobile.legends" to DownscalePreset.SMOOTH_85
        )
        val encoded = Update14DownscaleEngine.encodeMap(original)
        val decoded = Update14DownscaleEngine.decodeMap(encoded)
        assertEquals(original, decoded)
        assertTrue(Update14DownscaleEngine.decodeMap("invalid-json").isEmpty())
    }

    @Test
    fun `network analyzer summarizes average, jitter, packet loss and quality label`() {
        val samples = listOf(
            PingProbeSample(30, 1000L),
            PingProbeSample(40, 2000L),
            PingProbeSample(null, 3000L),
            PingProbeSample(50, 4000L)
        )
        val snap = Update14NetworkAnalyzer.summarize(samples, isProbing = true)
        assertEquals(40, snap.avgPingMs)
        assertEquals(30, snap.minPingMs)
        assertEquals(50, snap.maxPingMs)
        assertEquals(10, snap.jitterMs)
        assertEquals(25, snap.packetLossPercent)
        assertEquals("LOSS ALERT", snap.qualityLabel)
        assertTrue(snap.isProbing)
    }

    @Test
    fun `touch hz stats ignores noise and tracks avg and peak accurately`() {
        var stats = TouchHzStats()
        stats = stats.recordDeltaMs(0.4f) // noise ignored
        assertEquals(0, stats.sampleCount)
        stats = stats.recordDeltaMs(8.0f) // 125 Hz
        stats = stats.recordDeltaMs(4.0f) // 250 Hz
        assertEquals(2, stats.sampleCount)
        assertEquals(250, stats.peakHz)
        assertTrue(stats.avgHz in 125..250)
    }

    @Test
    fun `sensitivity calculator returns balanced values for all supported games`() {
        SensitivityGamePreset.entries.forEach { game ->
            val rows = Update14SensitivityCalculator.compute(
                game = game,
                tier = SensitivityProfileTier.PRO,
                baseCamera = game.baseDefault
            )
            assertTrue(rows.isNotEmpty())
            assertTrue(rows.all { it.value > 0 })
        }
    }

    @Test
    fun `visual filter color strictly caps opacity at safe maximum`() {
        val offColor = Update14VisualFilterMath.computeFilterColor(
            preset = GameVisualFilterPreset.OFF,
            warmth = 1f,
            dimmer = 0.45f,
            opacity = 0.55f
        )
        assertEquals(0f, offColor.alpha, 0.0001f)

        val extremeColor = Update14VisualFilterMath.computeFilterColor(
            preset = GameVisualFilterPreset.CUSTOM,
            warmth = 1f,
            dimmer = 1f,
            opacity = 1f
        )
        assertTrue(extremeColor.alpha <= 0.5501f)
    }

    @Test
    fun `screen recorder ui state formats duration cleanly`() {
        assertEquals("00:00", ScreenRecorderUiState(elapsedSeconds = 0L).formattedDuration())
        assertEquals("02:05", ScreenRecorderUiState(elapsedSeconds = 125L).formattedDuration())
    }

    @Test
    fun `update 14 studio screen navigates across all 5 tabs and triggers actions`() {
        var recorderToggled = false
        var selectedFilter: GameVisualFilterPreset? = null
        var selectedDns: PrivateDnsPreset? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                Update14StudioScreen(
                    settings = GameTurboSettings(),
                    addedGames = emptyList(),
                    recorderState = ScreenRecorderUiState(),
                    liveNetSnapshot = LiveNetworkMonitorSnapshot(),
                    onSelectDownscalePreset = { _, _ -> },
                    onUpdateRecorderConfig = { _, _, _ -> },
                    onToggleRecording = { recorderToggled = true },
                    onOpenRecordingsGallery = {},
                    onStartLivePingProbe = {},
                    onStopLivePingProbe = {},
                    onClearLivePingSamples = {},
                    onSelectPrivateDnsPreset = { selectedDns = it },
                    onOpenPrivateDnsSettings = {},
                    onOpenDeveloperOptions = {},
                    onOpenDisplaySettings = {},
                    onUpdateVisualFilter = { preset, _, _, _ -> selectedFilter = preset },
                    onCopyText = { _, _ -> },
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("update14_studio_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("v14_copy_game_adb_btn").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("v14_tab_recorder").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("v14_recorder_toggle_btn").performScrollTo().performClick()
        assertTrue(recorderToggled)

        composeTestRule.onNodeWithTag("v14_tab_network").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("v14_ping_probe_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("v14_copy_dns_btn").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("v14_tab_touch").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("v14_touch_hz_pad").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("v14_copy_sens_btn").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("v14_tab_filter").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("v14_filter_preset_NIGHT_VISION").performScrollTo().performClick()
        assertEquals(GameVisualFilterPreset.NIGHT_VISION, selectedFilter)
    }
}
