package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PERF_SESSION_LOG_MAX_ENTRIES
import com.example.data.PerfEventCause
import com.example.data.PerfExitSnapshot
import com.example.data.PerfSessionEvent
import com.example.data.PerfSuiteRuntimeState
import com.example.data.PerformanceSuiteCodec
import com.example.ui.screens.PerformanceActions
import com.example.ui.screens.PerformanceSuiteSection
import com.example.ui.theme.TurboGameXTheme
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
class PerformanceSuiteTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `exit snapshot encodes and decodes cleanly`() {
        val snap = PerfExitSnapshot(
            timestampMs = 1_700_000_000_000L,
            gameName = "PUBG Mobile",
            brightnessFraction = 0.72f,
            autoBrightness = true,
            volumeFraction = 0.65f,
            autoRotate = false,
            wifiLockWasEnabled = true,
            keepAwakeWasEnabled = true,
            dndWasEnabled = false
        )
        val decoded = PerformanceSuiteCodec.decodeSnapshot(PerformanceSuiteCodec.encodeSnapshot(snap))
        assertNotNull(decoded)
        assertEquals("PUBG Mobile", decoded!!.gameName)
        assertEquals(0.72f, decoded.brightnessFraction, 0.001f)
        assertTrue(decoded.autoBrightness)
        assertEquals(0.65f, decoded.volumeFraction, 0.001f)
        assertFalse(decoded.autoRotate)
        assertTrue(decoded.wifiLockWasEnabled)
        assertTrue(decoded.keepAwakeWasEnabled)
        assertFalse(decoded.dndWasEnabled)
    }

    @Test
    fun `session event log caps size and preserves newest first`() {
        var list = emptyList<PerfSessionEvent>()
        for (i in 1..(PERF_SESSION_LOG_MAX_ENTRIES + 5)) {
            list = PerformanceSuiteCodec.appendSessionEvent(
                list,
                PerfSessionEvent(i.toLong() * 1000L, PerfEventCause.STUTTER, "Spike #$i")
            )
        }
        assertEquals(PERF_SESSION_LOG_MAX_ENTRIES, list.size)
        assertEquals("Spike #30", list.first().detail)
        val roundTrip = PerformanceSuiteCodec.decodeSessionEvents(PerformanceSuiteCodec.encodeSessionEvents(list))
        assertEquals(PERF_SESSION_LOG_MAX_ENTRIES, roundTrip.size)
        assertEquals(PerfEventCause.STUTTER, roundTrip.first().cause)
    }

    @Test
    fun `thermal stepdown and charging brightness helpers respect bounds`() {
        assertTrue(PerformanceSuiteCodec.shouldTriggerThermalStepdown(42.5f, 42, null))
        assertFalse(PerformanceSuiteCodec.shouldTriggerThermalStepdown(38.0f, 42, 40f))
        assertTrue(PerformanceSuiteCodec.shouldTriggerThermalStepdown(38.0f, 42, 5.0f))

        assertEquals(0.64f, PerformanceSuiteCodec.computeSteppedBrightness(0.8f, 20), 0.001f)
        assertEquals(0.08f, PerformanceSuiteCodec.computeSteppedBrightness(0.05f, 50), 0.001f)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `performance suite section renders all 7 features and triggers actions`() {
        var wifiToggled: Boolean? = null
        var thresholdPicked: Int? = null
        var dimPicked: Int? = null
        var pipelineRan = false
        var restoreRan = false
        var logCleared = false
        var awakeToggled: Boolean? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    PerformanceSuiteSection(
                        settings = GameTurboSettings(
                            perfKeepScreenAwake = true,
                            perfIdleDimEnabled = true
                        ),
                        telemetry = HardwareTelemetry(batteryTempCelsius = 37.5f, isCharging = true),
                        suiteState = PerfSuiteRuntimeState(
                            hasRestoreSnapshot = true,
                            restoreSnapshotSummary = "Saved before MLBB",
                            sessionEvents = listOf(
                                PerfSessionEvent(1_700_000_000_000L, PerfEventCause.THERMAL, "Stepdown 42.1°C")
                            )
                        ),
                        actions = PerformanceActions(
                            onSetFpsGameTarget = {},
                            onSetFrameRateTarget = {},
                            onSetSlidingFrictionIndex = {},
                            onSetScrollingSensitivity = {},
                            onSetEnhanceTouchSensitivity = {},
                            onSetReduceTouchLatency = {},
                            onSetIncreaseCpuPerformance = {},
                            onSetIncreaseGpuPerformance = {},
                            onSetForceGpuOpenGl = {},
                            onSetEnableSkiaVulkan = {},
                            onSetHighPerfFpsControl = {},
                            onOpenPermissions = {},
                            onOpenDeveloperOptions = {},
                            onTogglePerfWifiLowLatency = { wifiToggled = it },
                            onRestorePreGameSnapshotNow = { restoreRan = true },
                            onSetPerfThermalThresholdC = { thresholdPicked = it },
                            onSetPerfChargeDimPercent = { dimPicked = it },
                            onRunPreLaunchPipelineNow = { pipelineRan = true },
                            onSetPerfKeepScreenAwake = { awakeToggled = it },
                            onClearPerfSessionLog = { logCleared = true }
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("toggle_perf_wifi_lock").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(true, wifiToggled)

        composeTestRule.onNodeWithTag("btn_perf_restore_now").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(restoreRan)

        composeTestRule.onNodeWithTag("perf_thermal_limit_41").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(41, thresholdPicked)

        composeTestRule.onNodeWithTag("perf_charge_dim_30").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(30, dimPicked)

        composeTestRule.onNodeWithTag("btn_perf_run_pipeline").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(pipelineRan)

        composeTestRule.onNodeWithTag("toggle_perf_keep_awake").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(false, awakeToggled)

        composeTestRule.onNodeWithTag("btn_perf_clear_log").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(logCleared)
    }
}
