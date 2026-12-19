package com.example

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
import com.example.data.AudioFxEngineStatus
import com.example.data.AudioRouteLatencyMode
import com.example.data.CpuMode
import com.example.data.CrosshairSlotProfile
import com.example.data.CrosshairStyle
import com.example.data.GameLibraryLayoutMode
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.MatchSessionReport
import com.example.data.PerGameAutoRule
import com.example.data.PerGameCustomMeta
import com.example.data.PerformanceEngineStatus
import com.example.data.ScreenshotVaultItem
import com.example.data.SoundboardCatalog
import com.example.data.SoundboardWaveformKind
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemRefreshLockState
import com.example.data.TacticalTimerCatalog
import com.example.data.TelemetryHistorySample
import com.example.data.ThermalPredictRisk
import com.example.data.TurboXFullBackupCodec
import com.example.data.Update13AccentPreset
import com.example.data.Update13FeedbackAndSoundboard
import com.example.data.Update13IntelligenceEngine
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.OverlayCallbacks
import com.example.ui.screens.Update13CommandCenterScreen
import com.example.ui.theme.TurboGameXTheme
import com.example.voice.dsp.VoiceDspPipeline
import com.example.voice.model.DspParameters
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePresetCatalog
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Update13UpgradeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `intelligence_engine_evaluates_thermal_charging_network_and_match_report`() {
        val heatingHistory = listOf(
            TelemetryHistorySample(2400, 35.0f, 60, 16.6f),
            TelemetryHistorySample(2400, 36.2f, 60, 16.6f),
            TelemetryHistorySample(2200, 37.8f, 58, 17.2f),
            TelemetryHistorySample(2000, 39.6f, 55, 18.1f),
            TelemetryHistorySample(1800, 40.4f, 52, 19.2f),
            TelemetryHistorySample(1700, 41.2f, 50, 20.0f)
        )
        val thermal = Update13IntelligenceEngine.evaluateThermalPrediction(
            currentTempC = 41.2f,
            history = heatingHistory,
            isCharging = true
        )
        assertTrue(thermal.riskLevel == ThermalPredictRisk.THROTTLE_SOON || thermal.riskLevel == ThermalPredictRisk.CRITICAL)
        assertNotNull(thermal.minutesToThrottle)

        val telemetry = HardwareTelemetry(
            batteryTempCelsius = 40.5f,
            batteryPercent = 65,
            batteryVoltageMv = 4210,
            isCharging = true,
            pingMs = 28,
            pingJitterMs = 4,
            wifiRssiDbm = -58,
            actualFps = 58,
            ramUsedPercent = 62
        )
        val charging = Update13IntelligenceEngine.evaluateChargingGuard(telemetry)
        assertTrue(charging.warningActive)
        assertTrue(charging.advice.contains("Hot Charging"))

        val radar = Update13IntelligenceEngine.evaluateNetworkRadar(telemetry)
        assertTrue(radar.stabilityScore in 70..100)
        assertEquals(28, radar.pingMs)

        val report = Update13IntelligenceEngine.buildMatchReport(
            packageName = "com.tencent.ig",
            appName = "PUBG Mobile",
            durationSeconds = 300,
            history = heatingHistory,
            currentTelemetry = telemetry,
            startBatteryPercent = 72
        )
        assertEquals("PUBG Mobile", report.appName)
        assertEquals(7, report.batteryDrainPercent)
        assertTrue(report.avgFps in 50..60)
        assertTrue(report.onePercentLowFps <= report.avgFps)
    }

    @Test
    fun `full_backup_codec_round_trips_all_v13_settings_and_rejects_invalid_codes`() {
        val slots = listOf(
            CrosshairSlotProfile(0, "AKM", CrosshairStyle.DYNAMIC_RECOIL, 2, 52f, 0.9f, 4, -2),
            CrosshairSlotProfile(1, "AWM", CrosshairStyle.SNIPER, 0, 56f, 0.95f, 0, 0),
            CrosshairSlotProfile(2, "SMG", CrosshairStyle.DIAMOND_OPTIC, 1, 40f, 0.85f, -2, 2)
        )
        val rules = mapOf(
            "com.game.fps" to PerGameAutoRule(
                packageName = "com.game.fps",
                enabled = true,
                autoBoost = true,
                autoDnd = true,
                targetCpuMode = CpuMode.MAX_PERFORMANCE,
                targetFps = 120,
                overlayStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
                voicePresetId = "tactical_radio",
                autoEnableVoice = true
            )
        )
        val customMeta = mapOf(
            "com.game.fps" to PerGameCustomMeta("com.game.fps", "Rank Grinder", 0xFF00E5FFL)
        )
        val source = GameTurboSettings(
            v13AccentPreset = Update13AccentPreset.ROG_PURPLE,
            v13CustomAccentHex = 0xFFB366FFL,
            v13CardGlassAlpha = 0.72f,
            v13GlowIntensity = 1.25f,
            v13GameLibraryLayout = GameLibraryLayoutMode.CAROUSEL_3D,
            v13HapticsEnabled = false,
            v13SoundPackEnabled = true,
            v13UltraLiteUi = true,
            v13FloatingPillLocked = true,
            v13FloatingPillOpacity = 0.68f,
            v13MiniTelemetryPillEnabled = true,
            v13AudioLatencyMode = AudioRouteLatencyMode.LOW_LATENCY_WIRED,
            v13CrosshairSlotsJson = CrosshairSlotProfile.encodeList(slots),
            v13PerGameAutoRulesJson = PerGameAutoRule.encodeMap(rules),
            v13PerGameCustomMetaJson = PerGameCustomMeta.encodeMap(customMeta),
            voice10BandEqCsv = "2.0,1.0,0.0,-1.0,0.0,1.5,3.0,2.5,1.0,0.5",
            voiceDeEsserAmount = 0.65f,
            crosshairStyle = CrosshairStyle.TRIANGLE_APEX
        )

        val code = TurboXFullBackupCodec.exportBackupCode(source)
        assertTrue(code.startsWith("TX13:"))

        val restoredPayload = TurboXFullBackupCodec.applyBackupCode(GameTurboSettings(), code)
        assertNotNull(restoredPayload)
        val restored = restoredPayload!!.settings
        assertEquals(Update13AccentPreset.ROG_PURPLE, restored.v13AccentPreset)
        assertEquals(GameLibraryLayoutMode.CAROUSEL_3D, restored.v13GameLibraryLayout)
        assertTrue(restored.v13FloatingPillLocked)
        assertTrue(restored.v13UltraLiteUi)
        assertEquals(AudioRouteLatencyMode.LOW_LATENCY_WIRED, restored.v13AudioLatencyMode)
        assertEquals(CrosshairStyle.TRIANGLE_APEX, restored.crosshairStyle)
        assertEquals("AKM", CrosshairSlotProfile.decodeList(restored.v13CrosshairSlotsJson).first().name)
        assertEquals("Rank Grinder", PerGameCustomMeta.decodeList(restored.v13PerGameCustomMetaJson)["com.game.fps"]?.customNickname)
        assertEquals(120, PerGameAutoRule.decodeMap(restored.v13PerGameAutoRulesJson)["com.game.fps"]?.targetFps)
        assertEquals(0.65f, restored.voiceDeEsserAmount, 0.01f)

        assertNull(TurboXFullBackupCodec.applyBackupCode(GameTurboSettings(), "INVALID_CODE"))
    }

    @Test
    fun `soundboard_synthesizes_valid_pcm_and_dsp_processes_10_band_eq_and_deesser`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val feedback = Update13FeedbackAndSoundboard(context)

        SoundboardWaveformKind.entries.forEachIndexed { idx, _ ->
            val pcm = feedback.playSoundboardClip(SoundboardCatalog.clips[idx], hapticsEnabled = false)
            assertTrue("Clip $idx should produce samples", pcm.size > 1500)
            assertTrue("Clip $idx should have audible amplitude", pcm.any { abs(it.toInt()) > 500 })
        }

        val pipeline = VoiceDspPipeline(48000)
        val sibilantTone = FloatArray(1024) { i ->
            val t = i.toDouble() / 48000.0
            (0.45 * sin(2.0 * PI * 6800.0 * t)).toFloat()
        }
        val dryOut = sibilantTone.copyOf()
        pipeline.processFloatFrame(
            buffer = dryOut,
            sampleCount = dryOut.size,
            params = DspParameters(
                enabled = true,
                noiseReductionEnabled = true,
                deEsserAmount = 0f,
                band10EqDb = List(10) { 0f }
            )
        )
        val processedOut = sibilantTone.copyOf()
        pipeline.processFloatFrame(
            buffer = processedOut,
            sampleCount = processedOut.size,
            params = DspParameters(
                enabled = true,
                noiseReductionEnabled = true,
                deEsserAmount = 1.0f,
                band10EqDb = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, -6f, -6f)
            )
        )

        val rmsDry = sqrt(dryOut.map { it * it.toDouble() }.average())
        val rmsCut = sqrt(processedOut.map { it * it.toDouble() }.average())
        assertTrue("De-Esser + HF cut should attenuate 6.8kHz sibilance ($rmsCut vs $rmsDry)", rmsCut < rmsDry)
        assertTrue(pipeline.lastNoiseAttenuationDb >= 0f)
    }

    @Test
    fun `model_json_codecs_round_trip_vault_and_reports`() {
        val reports = listOf(
            MatchSessionReport("r1", "com.game.a", "Apex", 123456L, 240, 118, 102, 38.4f, 64, 5, 86)
        )
        val decodedReports = MatchSessionReport.decodeList(MatchSessionReport.encodeList(reports))
        assertEquals(1, decodedReports.size)
        assertEquals(118, decodedReports.first().avgFps)

        val shots = listOf(
            ScreenshotVaultItem("s1", "content://media/external/images/1", "Clutch.png", "Apex", "1v3", 999L)
        )
        val decodedShots = ScreenshotVaultItem.decodeList(ScreenshotVaultItem.encodeList(shots))
        assertEquals(1, decodedShots.size)
        assertEquals("1v3", decodedShots.first().tagNote)
    }

    @Test
    fun `update13_command_hub_switches_all_tabs_and_triggers_controls`() {
        var ultraLiteState by mutableStateOf(false)
        var selectedPreset by mutableStateOf(Update13AccentPreset.CRIMSON)
        var pillLocked by mutableStateOf(false)
        var exported = false
        var timerToggledId: String? = null

        composeTestRule.setContent {
            TurboGameXTheme(v13AccentPreset = selectedPreset) {
                Update13CommandCenterScreen(
                    settings = GameTurboSettings(
                        v13AccentPreset = selectedPreset,
                        v13UltraLiteUi = ultraLiteState,
                        v13FloatingPillLocked = pillLocked
                    ),
                    addedGames = listOf(InstalledAppInfo("com.tencent.ig", "PUBG Mobile", "3.4", false)),
                    thermalPrediction = Update13IntelligenceEngine.evaluateThermalPrediction(37.5f, emptyList(), false),
                    chargingGuard = Update13IntelligenceEngine.evaluateChargingGuard(HardwareTelemetry()),
                    networkRadar = Update13IntelligenceEngine.evaluateNetworkRadar(HardwareTelemetry(pingMs = 24)),
                    matchReports = emptyList(),
                    screenshotVault = emptyList(),
                    tacticalTimers = TacticalTimerCatalog.defaults(),
                    autoRules = emptyMap(),
                    voicePresets = VoicePresetCatalog.builtInPresets,
                    onUpdateTheme = { p, _, _, _ -> if (p != null) selectedPreset = p },
                    onSetFeedback = { _, _ -> },
                    onSetUltraLite = { ultraLiteState = it },
                    onSetFloatingPillConfig = { lock, _, _ -> if (lock != null) pillLocked = lock },
                    onRunPingTest = {},
                    onRecordMatchReport = {},
                    onClearMatchReports = {},
                    onUpsertRule = {},
                    onDeleteRule = {},
                    onToggleTimer = { timerToggledId = it },
                    onResetTimer = {},
                    onSetMobaBubbleVisible = {},
                    onAddVaultPhotoUri = {},
                    onUpdateShotTag = { _, _ -> },
                    onDeleteShot = {},
                    onShowMessage = {},
                    onExportBackupCode = {
                        exported = true
                        "TX13:TEST"
                    },
                    onImportBackupCode = { true },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("update13_command_hub_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_v13_ultralite").performClick()
        assertTrue(ultraLiteState)

        composeTestRule.onNodeWithTag("u13_tab_1").performClick()
        composeTestRule.onNodeWithTag("btn_record_match_report").assertIsDisplayed()

        composeTestRule.onNodeWithTag("u13_tab_2").performClick()
        composeTestRule.onNodeWithTag("timer_toggle_turtle").performClick()
        assertEquals("turtle", timerToggledId)

        composeTestRule.onNodeWithTag("u13_tab_3").performClick()
        composeTestRule.onNodeWithTag("touch_gyro_lab_pad").assertIsDisplayed()

        composeTestRule.onNodeWithTag("u13_tab_4").performClick()
        composeTestRule.onNodeWithTag("btn_regen_backup").performClick()
        assertTrue(exported)
        composeTestRule.onNodeWithText("TX13:TEST").assertIsDisplayed()
    }

    @Test
    fun `overlay_voice_soundboard_and_crosshair_slots_work_inside_rog12_overlay`() {
        var playedSfx: String? = null
        var appliedSlot = -1

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(
                        gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
                        lowRamOverlayMode = true
                    ),
                    telemetry = HardwareTelemetry(cpuFreqMHz = 2600, ramUsedPercent = 48, actualFps = 120),
                    brightnessFraction = 0.6f,
                    volumeFraction = 0.7f,
                    autoBrightness = false,
                    autoRotate = true,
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
                        onPlaySoundboardClip = { playedSfx = it },
                        onApplyCrosshairSlot = { appliedSlot = it }
                    ),
                    performanceStatus = PerformanceEngineStatus(),
                    overlayPerfState = GamingOverlayPerfUiState(),
                    audioFxStatus = AudioFxEngineStatus(),
                    storageHealth = StorageRamHealthSnapshot(),
                    refreshLockState = SystemRefreshLockState(),
                    voiceState = VoiceEngineUiState(),
                    voicePresets = VoicePresetCatalog.builtInPresets,
                    compactWindowMode = false
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open Voice Drawer and trigger #17 Soundboard clip
        composeTestRule.onNodeWithTag("genie_armoury_mark").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_voice_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_soundboard_strip").performScrollTo()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_sfx_rush").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("rush", playedSfx)

        // Open Quick Control Drawer and trigger #12 Crosshair Slot 1
        composeTestRule.onNodeWithTag("update11_quick_control_pill").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("genie_quick_ctrl_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_tactical_extension_strip").performScrollTo()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_crosshair_slot_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, appliedSlot)
    }
}
