package com.example

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.PerformanceTuningEngine
import com.example.data.PermissionStatus
import com.example.data.TutorialCatalog
import com.example.security.SecurityAuditReport
import com.example.ui.screens.PerformanceActions
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.GameTurboViewModel
import com.example.viewmodel.RewardedAdStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MaxPerformanceModeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun noopPerformanceActions() = PerformanceActions(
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
        onSetOptimizeFramePacing = {},
        onSetEnableAdpfHints = {},
        onSetDisablePowerSavingInGame = {},
        onOpenPowerSaverSettings = {},
        onSetSmartBackgroundControl = {},
        onRunSmartBackgroundTrim = {},
        onOpenAppManagementSettings = {},
        onSetDisplayResolutionOpt = {},
        onSelectDisplayModeId = {},
        onOpenDisplaySettings = {},
        onSetSustainedPerformanceMode = {},
        onSetAutoPerformanceOptimization = {}
    )

    @Test
    fun `cpu modes expose renamed labels and Turbo Time gate flag`() {
        assertEquals("Battery Save", CpuMode.ENERGY_SAVING.label)
        assertEquals("Balanced", CpuMode.BALANCED.label)
        assertEquals("Performance", CpuMode.ACCELERATION.label)
        assertEquals("Max Performance", CpuMode.MAX_PERFORMANCE.label)

        assertFalse(CpuMode.ENERGY_SAVING.requiresTurboTime)
        assertFalse(CpuMode.BALANCED.requiresTurboTime)
        assertFalse(CpuMode.ACCELERATION.requiresTurboTime)
        assertTrue(CpuMode.MAX_PERFORMANCE.requiresTurboTime)

        assertEquals("v1.5", TutorialCatalog.whatsNewEntries.first().version)
        assertTrue(TutorialCatalog.whatsNewEntries.any { it.version == "v1.4.1" })
        assertTrue(TutorialCatalog.whatsNewEntries.any { it.version == "v1.4" })
        assertTrue(TutorialCatalog.whatsNewEntries.any { it.version == "v1.3" })
        assertTrue(TutorialCatalog.whatsNewEntries.any { it.version == "v1.2" })
        assertEquals(10_800_000L, com.example.data.AD_REWARD_DURATION_MS)
        assertEquals(7_200_000L, com.example.data.DAILY_FREE_TURBO_DURATION_MS)
    }

    @Test
    fun `performance tuning engine applies non-root max performance boost and panel Hz ceiling`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = PerformanceTuningEngine(context)
        val rates = listOf(60, 90, 120)

        val perfStatus = engine.applyProfile(
            settings = GameTurboSettings(
                cpuMode = CpuMode.ACCELERATION,
                frameRateTarget = 90,
                fpsGameTarget = 90,
                enableAdpfHints = true,
                increaseCpuPerformance = true,
                increaseGpuPerformance = true
            ),
            supportedRates = rates
        )
        val maxStatus = engine.applyProfile(
            settings = GameTurboSettings(
                cpuMode = CpuMode.MAX_PERFORMANCE,
                frameRateTarget = 60,
                fpsGameTarget = 60,
                enableAdpfHints = true,
                increaseCpuPerformance = true,
                increaseGpuPerformance = true
            ),
            supportedRates = rates
        )

        assertFalse(perfStatus.maxPerformanceActive)
        assertTrue(maxStatus.maxPerformanceActive)
        assertEquals(120, maxStatus.effectiveTargetFps)
        assertTrue(
            "Max Performance target FPS (${maxStatus.effectiveTargetFps}) must be >= Performance (${perfStatus.effectiveTargetFps})",
            maxStatus.effectiveTargetFps >= perfStatus.effectiveTargetFps
        )
        assertTrue(
            "Max Performance ADPF budget (${maxStatus.adpfTargetDurationMs}ms) must be tighter than Performance (${perfStatus.adpfTargetDurationMs}ms)",
            maxStatus.adpfTargetDurationMs < perfStatus.adpfTargetDurationMs
        )
        assertTrue(maxStatus.unbufferedTouchActive)
        assertTrue(maxStatus.framePacingActive)
        assertTrue(maxStatus.activeGpuPipelineLabel.contains("Max SoC GPU"))
    }

    @Test
    fun `viewmodel requires Turbo Time to unlock Max Performance and auto-engages when active`() {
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
        awaitCondition { vm.prefsLoaded.value }

        // Switching between Battery Save, Balanced, Performance never requires Turbo Time
        vm.setCpuMode(CpuMode.ENERGY_SAVING)
        awaitCondition { vm.settings.value.cpuMode == CpuMode.ENERGY_SAVING }
        assertEquals(CpuMode.ENERGY_SAVING, vm.settings.value.cpuMode)

        vm.setCpuMode(CpuMode.ACCELERATION)
        awaitCondition { vm.settings.value.cpuMode == CpuMode.ACCELERATION }
        assertEquals(CpuMode.ACCELERATION, vm.settings.value.cpuMode)

        // Selecting Max Performance with 0 Turbo Time opens Rewarded Ad TimeGatePrompt
        assertEquals(0L, vm.remainingTurboSeconds.value)
        vm.setCpuMode(CpuMode.MAX_PERFORMANCE)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(CpuMode.ACCELERATION, vm.settings.value.cpuMode)
        val step = vm.adStep.value
        assertTrue("Expected TimeGatePrompt, got $step", step is RewardedAdStep.TimeGatePrompt)
        assertTrue((step as RewardedAdStep.TimeGatePrompt).unlockMaxPerfAfterReward)

        // With active Turbo Time, selecting Max Performance succeeds and enables full SoC profile
        vm.dismissAdDialog()
        vm.updateSettings { it.copy(turboTimeExpiresAtMs = System.currentTimeMillis() + 3_600_000L) }
        repeat(40) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (vm.remainingTurboSeconds.value > 0L) return@repeat
            Thread.sleep(20L)
        }
        assertTrue(vm.remainingTurboSeconds.value > 0L)

        vm.setCpuMode(CpuMode.MAX_PERFORMANCE)
        repeat(25) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (vm.settings.value.cpuMode == CpuMode.MAX_PERFORMANCE && vm.performanceStatus.value.maxPerformanceActive) return@repeat
            Thread.sleep(15L)
        }
        assertEquals(CpuMode.MAX_PERFORMANCE, vm.settings.value.cpuMode)
        assertTrue(vm.settings.value.enableAdpfHints)
        assertTrue(vm.settings.value.adpfContinuousGuardEnabled)
        assertTrue(vm.settings.value.reduceTouchLatency)
        assertTrue(vm.settings.value.enhanceTouchSensitivity)
        assertTrue(vm.settings.value.optimizeFramePacing)
        assertTrue(vm.performanceStatus.value.maxPerformanceActive)

        collector.cancel()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `settings cpu section shows 4 renamed modes and routes click through onSelectCpuMode`() {
        var clickedMode: CpuMode? = null
        composeTestRule.setContent {
            TurboGameXTheme {
                SettingsScreen(
                    settings = GameTurboSettings(cpuMode = CpuMode.BALANCED),
                    telemetry = HardwareTelemetry(cpuFreqMHz = 2100),
                    performanceStatus = PerformanceEngineStatus(),
                    permissions = PermissionStatus(),
                    securityAudit = SecurityAuditReport(),
                    statusMessage = null,
                    performanceActions = noopPerformanceActions(),
                    onUpdateSettings = {},
                    onBoostRam = {},
                    onClearCache = {},
                    onSelectWallpaperTheme = { _, _ -> },
                    onOpenPermissions = {},
                    onDismissStatus = {},
                    onBack = {},
                    remainingTurboSeconds = 0L,
                    onSelectCpuMode = { clickedMode = it }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_cat_CPU").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cpu_mode_ENERGY_SAVING").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cpu_mode_BALANCED").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cpu_mode_ACCELERATION").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cpu_mode_MAX_PERFORMANCE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Battery Save").assertIsDisplayed()
        composeTestRule.onNodeWithText("Balanced").assertIsDisplayed()
        composeTestRule.onNodeWithText("Max Performance").assertIsDisplayed()
        composeTestRule.onNodeWithText("Needs Turbo Time").assertIsDisplayed()

        composeTestRule.onNodeWithTag("cpu_mode_MAX_PERFORMANCE").performClick()
        assertEquals(CpuMode.MAX_PERFORMANCE, clickedMode)
    }

    @Test
    @Config(sdk = [36])
    fun `applyProfileAsync preserves default window colorMode and keeps attributes stable`() {
        val controller = Robolectric.buildActivity(Activity::class.java).setup()
        val activity = controller.get()
        val engine = PerformanceTuningEngine(activity.applicationContext)
        val initialColorMode = activity.window.colorMode

        val status = runBlocking {
            engine.applyProfileAsync(
                settings = GameTurboSettings(
                    cpuMode = CpuMode.MAX_PERFORMANCE,
                    increaseGpuPerformance = true,
                    optimizeFramePacing = true,
                    frameRateTarget = 120
                ),
                supportedRates = listOf(60, 120),
                activity = activity,
                batteryPercent = 90
            )
        }

        assertTrue(status.maxPerformanceActive)
        assertTrue(status.effectiveTargetFps >= 120)
        assertEquals(ActivityInfo.COLOR_MODE_DEFAULT, activity.window.colorMode)
        assertEquals(initialColorMode, activity.window.colorMode)
    }

    @Test
    @Config(sdk = [36])
    fun `applyProfileAsync avoids forced displayModeId and refreshRate override on default 60Hz settings`() {
        val controller = Robolectric.buildActivity(Activity::class.java).setup()
        val activity = controller.get()
        val engine = PerformanceTuningEngine(activity.applicationContext)

        val status = runBlocking {
            engine.applyProfileAsync(
                settings = GameTurboSettings(
                    cpuMode = CpuMode.BALANCED,
                    frameRateTarget = 60,
                    optimizeFramePacing = true,
                    displayResolutionOpt = false
                ),
                supportedRates = listOf(60, 120),
                activity = activity,
                batteryPercent = 85
            )
        }

        assertEquals(0, activity.window.attributes.preferredDisplayModeId)
        assertEquals(0f, activity.window.attributes.preferredRefreshRate, 0.001f)
        assertEquals(false, status.minimalPostProcessingActive)
    }
}
