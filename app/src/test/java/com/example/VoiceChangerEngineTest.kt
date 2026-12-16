package com.example

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.AudioFxEngineStatus
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.PermissionStatus
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemRefreshLockState
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.OverlayCallbacks
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.VoiceChangerScreen
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.GameTurboViewModel
import com.example.voice.VoiceEngineCoordinator
import com.example.voice.compatibility.GameAudioCompatibility
import com.example.voice.dsp.VoiceDspPipeline
import com.example.voice.engine.AudioDeviceManager
import com.example.voice.model.AudioDeviceRouteType
import com.example.voice.model.AudioOutputDeviceInfo
import com.example.voice.model.CompatibilitySummaryStatus
import com.example.voice.model.DspParameters
import com.example.voice.model.MicrophoneStatus
import com.example.voice.model.VoiceEngineStatus
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePresetCatalog
import com.example.voice.preset.VoicePresetManager
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.AudioDeviceInfoBuilder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class VoiceChangerEngineTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun generateSpeechLikeFrame(sampleCount: Int = 512, sampleRate: Int = 48000): FloatArray {
        return FloatArray(sampleCount) { i ->
            val t = i.toDouble() / sampleRate
            val fundamental = 0.35 * sin(2.0 * PI * 185.0 * t)
            val harmonic2 = 0.20 * sin(2.0 * PI * 370.0 * t)
            val harmonic3 = 0.10 * sin(2.0 * PI * 920.0 * t)
            (fundamental + harmonic2 + harmonic3).toFloat()
        }
    }

    private fun rms(buffer: FloatArray): Float {
        var sumSq = 0.0
        for (s in buffer) {
            sumSq += (s * s).toDouble()
        }
        return sqrt(sumSq / buffer.size.coerceAtLeast(1)).toFloat()
    }

    private fun waitForCondition(timeoutMs: Long = 3000L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate() && System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(15)
        }
        assertTrue("Timed out waiting for condition", predicate())
    }

    @Test
    fun `dsp_pipeline_all_presets_produce_bounded_finite_audio_and_transform_character`() {
        val sampleRate = 48000
        val dryReference = generateSpeechLikeFrame(512, sampleRate)
        val naturalPipeline = VoiceDspPipeline(sampleRate = sampleRate)
        val naturalOut = dryReference.copyOf()
        val naturalPreset = VoicePresetCatalog.builtInPresets.first { it.id == VoicePresetCatalog.PRESET_NATURAL }
        // Warm up several blocks so overlap-add / filter states settle
        val naturalParams = naturalPreset.applyTo(DspParameters(enabled = true))
        repeat(6) {
            val block = generateSpeechLikeFrame(512, sampleRate)
            naturalPipeline.processFloatFrame(block, block.size, naturalParams)
            if (it == 5) block.copyInto(naturalOut)
        }

        VoicePresetCatalog.builtInPresets.forEach { preset ->
            val pipeline = VoiceDspPipeline(sampleRate = sampleRate)
            val params = preset.applyTo(DspParameters(enabled = true))
            val lastBlock = FloatArray(512)

            repeat(6) { round ->
                val frame = generateSpeechLikeFrame(512, sampleRate)
                pipeline.processFloatFrame(frame, frame.size, params)
                for (sample in frame) {
                    assertTrue("Preset ${preset.id} produced NaN/Inf", sample.isFinite())
                    assertTrue("Preset ${preset.id} exceeded safety bounds: $sample", abs(sample) <= 0.99f)
                }
                if (round == 5) frame.copyInto(lastBlock)
            }

            assertTrue("Preset ${preset.id} produced zero RMS output", rms(lastBlock) > 0.01f)

            if (preset.id in setOf(
                    VoicePresetCatalog.PRESET_ROBOT,
                    VoicePresetCatalog.PRESET_MONSTER,
                    VoicePresetCatalog.PRESET_ALIEN,
                    VoicePresetCatalog.PRESET_RADIO,
                    VoicePresetCatalog.PRESET_DEEP_MALE,
                    VoicePresetCatalog.PRESET_HIGH_FEMALE_STYLE,
                    VoicePresetCatalog.PRESET_ECHO,
                    VoicePresetCatalog.PRESET_CINEMATIC
                )
            ) {
                var meanDiff = 0.0
                for (i in lastBlock.indices) {
                    meanDiff += abs(lastBlock[i] - naturalOut[i])
                }
                meanDiff /= lastBlock.size
                assertTrue("Character preset ${preset.id} did not noticeably alter waveform (diff=$meanDiff)", meanDiff > 0.01)
            }
        }
    }

    @Test
    fun `dsp_pipeline_handles_mute_ptt_dry_bypass_voice_gate_extreme_gain_and_pcm16`() {
        val pipeline = VoiceDspPipeline(sampleRate = 48000)

        // 1. Mute zeros output immediately
        val mutedBuf = generateSpeechLikeFrame(512)
        pipeline.processFloatFrame(
            mutedBuf,
            mutedBuf.size,
            DspParameters(enabled = true, muted = true, robotIntensity = 0.8f)
        )
        assertEquals(0f, rms(mutedBuf), 1e-6f)
        assertEquals(0f, pipeline.lastOutputRms, 1e-6f)

        // 2. Push-to-Talk blocks audio when unpressed and passes audio when pressed
        val pttBlocked = generateSpeechLikeFrame(512)
        pipeline.processFloatFrame(
            pttBlocked,
            pttBlocked.size,
            DspParameters(enabled = true, pushToTalkEnabled = true, pushToTalkPressed = false)
        )
        assertEquals(0f, rms(pttBlocked), 1e-6f)

        val pttOpen = generateSpeechLikeFrame(512)
        pipeline.processFloatFrame(
            pttOpen,
            pttOpen.size,
            DspParameters(enabled = true, pushToTalkEnabled = true, pushToTalkPressed = true)
        )
        assertTrue(rms(pttOpen) > 0.05f)

        // 3. Bypass Dry returns clean normalized signal without robot modulation
        val bypassA = generateSpeechLikeFrame(512)
        val bypassB = bypassA.copyOf()
        pipeline.processFloatFrame(
            bypassA,
            bypassA.size,
            DspParameters(enabled = true, bypassDry = true, robotIntensity = 1.0f, pitchSemitones = -7f)
        )
        for (i in bypassA.indices) {
            assertEquals(bypassB[i].coerceIn(-0.98f, 0.98f), bypassA[i], 1e-5f)
        }

        // 4. Extreme input gain stays soft-limited and finite
        val hotFrame = FloatArray(512) { 0.95f * sin(2.0 * PI * 240.0 * it / 48000.0).toFloat() }
        pipeline.processFloatFrame(
            hotFrame,
            hotFrame.size,
            DspParameters(enabled = true, inputGain = 2.5f, outputGain = 2.0f, distortionAmount = 1.0f)
        )
        for (sample in hotFrame) {
            assertTrue(sample.isFinite())
            assertTrue(abs(sample) <= 0.98f + 1e-5f)
        }

        // 5. Voice gate attenuates very quiet floor signal (-50 dB < -28 dB)
        pipeline.reset()
        val quietParams = DspParameters(enabled = true, voiceGateEnabled = true, voiceGateThresholdDb = -28f)
        var gatedRms = 0f
        repeat(8) {
            val quietNoise = FloatArray(512) { i -> 0.002f * sin(2.0 * PI * 300.0 * i / 48000.0).toFloat() }
            pipeline.processFloatFrame(quietNoise, quietNoise.size, quietParams)
            gatedRms = rms(quietNoise)
        }
        assertFalse(pipeline.lastGateOpen)
        assertTrue("Gated noise should remain heavily attenuated: $gatedRms", gatedRms < 0.001f)

        // 6. PCM 16-bit processing succeeds without overflow
        val pcm = ShortArray(256) { i -> (12000.0 * sin(2.0 * PI * 220.0 * i / 48000.0)).toInt().toShort() }
        pipeline.processPcm16(pcm, pcm.size, DspParameters(enabled = true, pitchSemitones = 3.0f))
        assertTrue(pcm.any { it != 0.toShort() })
    }

    @Test
    fun `preset_manager_builtin_count_custom_crud_and_json_roundtrip`() {
        val manager = VoicePresetManager()
        assertEquals(10, VoicePresetCatalog.builtInPresets.size)
        assertEquals(10, manager.getAllPresets().size)

        val custom = manager.saveCustomPreset(
            name = "Squad Comms Pro",
            params = DspParameters(pitchSemitones = -3.5f, radioIntensity = 0.75f, echoAmount = 0.2f)
        )
        assertTrue(custom.isCustom)
        assertEquals(11, manager.allPresets.value.size)

        val renamed = manager.updateCustomPreset(
            presetId = custom.id,
            newName = "Tactical Deep",
            params = DspParameters(pitchSemitones = -4.5f, monsterIntensity = 0.3f)
        )
        assertEquals(custom.id, renamed.id)
        assertEquals("Tactical Deep", renamed.name)

        val json = manager.exportCustomPresetsJson()
        val restoredManager = VoicePresetManager(json)
        val restored = restoredManager.findByIdOrNull(custom.id)
        assertEquals("Tactical Deep", restored?.name)
        assertEquals(-4.5f, restored?.pitchSemitones ?: 0f, 0.01f)

        assertTrue(restoredManager.deleteCustomPreset(custom.id))
        assertEquals(10, restoredManager.allPresets.value.size)

        manager.resetCustomPresets()
        assertEquals(10, manager.allPresets.value.size)
    }

    @Test
    fun `compatibility_evaluator_reports_honest_limitations_and_permission_total_remains_5`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Shadows.shadowOf(context.packageManager).setSystemFeature(PackageManager.FEATURE_MICROPHONE, true)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val micDevice = AudioDeviceInfoBuilder.newBuilder()
            .setType(AudioDeviceInfo.TYPE_BUILTIN_MIC)
            .build()
        Shadows.shadowOf(audioManager).setInputDevices(listOf(micDevice))

        val deviceManager = AudioDeviceManager(context)
        val compatibility = GameAudioCompatibility(context, deviceManager)

        val speaker = AudioOutputDeviceInfo(
            id = 1,
            name = "Phone Speaker",
            routeType = AudioDeviceRouteType.BUILT_IN_SPEAKER,
            isBuiltInSpeaker = true,
            isHeadsetOrExternal = false,
            supportsLowLatency = true
        )
        val wired = AudioOutputDeviceInfo(
            id = 2,
            name = "Wired Headset",
            routeType = AudioDeviceRouteType.WIRED_HEADSET,
            isBuiltInSpeaker = false,
            isHeadsetOrExternal = true,
            supportsLowLatency = true
        )

        val wiredReport = compatibility.evaluate(
            hasMicPermission = true,
            activeDevice = wired,
            availableDevices = listOf(wired, speaker)
        )
        assertFalse(wiredReport.inGameMicReplacementSupported)
        assertFalse(wiredReport.officialGameIntegrationAvailable)
        assertTrue(wiredReport.voiceProcessingAvailable)
        assertTrue(wiredReport.liveMonitoringAvailable)
        assertFalse(wiredReport.headsetRecommendedWarning)
        assertEquals(CompatibilitySummaryStatus.LIVE_PREVIEW_READY, wiredReport.primaryStatus)

        val speakerReport = compatibility.evaluate(
            hasMicPermission = true,
            activeDevice = speaker,
            availableDevices = listOf(speaker)
        )
        assertTrue(speakerReport.headsetRecommendedWarning)
        assertFalse(speakerReport.supportedExternalAudioRouting)
        assertFalse(speakerReport.inGameMicReplacementSupported)

        val noMicReport = compatibility.evaluate(
            hasMicPermission = false,
            activeDevice = wired,
            availableDevices = listOf(wired)
        )
        assertFalse(noMicReport.voiceProcessingAvailable)
        assertEquals(CompatibilitySummaryStatus.DEVICE_COMPATIBILITY_LIMITED, noMicReport.primaryStatus)

        // Core app permission counter contract must remain 5
        val perm = PermissionStatus(microphoneGranted = true, notificationsGranted = false)
        assertEquals(5, perm.totalCount)
        assertEquals(0, perm.grantedCount)
    }

    @Test
    fun `coordinator_and_viewModel_manage_presets_params_and_thermal_throttle`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameTurboViewModel(app)
        waitForCondition { vm.prefsLoaded.value }

        vm.selectVoicePreset(VoicePresetCatalog.PRESET_ROBOT)
        assertEquals(VoicePresetCatalog.PRESET_ROBOT, vm.voiceState.value.params.presetId)
        assertTrue(vm.voiceState.value.params.robotIntensity > 0.5f)

        vm.updateVoicePitch(-6.0f)
        assertEquals(-6.0f, vm.voiceState.value.params.pitchSemitones, 0.01f)

        vm.toggleVoiceMute()
        assertTrue(vm.voiceState.value.params.muted)
        vm.toggleVoiceBypassDry()
        assertTrue(vm.voiceState.value.params.bypassDry)
        vm.toggleVoicePushToTalkEnabled()
        assertTrue(vm.voiceState.value.params.pushToTalkEnabled)
        vm.setVoicePushToTalkPressed(true)
        assertTrue(vm.voiceState.value.params.pushToTalkPressed)

        vm.saveCustomVoicePreset("Arena Squad")
        val savedId = vm.voiceState.value.params.presetId
        assertNotEquals(VoicePresetCatalog.PRESET_ROBOT, savedId)
        assertTrue(vm.voicePresets.value.any { it.id == savedId && it.name == "Arena Squad" })

        vm.deleteCustomVoicePreset(savedId)
        assertFalse(vm.voicePresets.value.any { it.id == savedId })
        assertEquals(VoicePresetCatalog.PRESET_NATURAL, vm.voiceState.value.params.presetId)

        val coordinator = VoiceEngineCoordinator(app)
        coordinator.applyThermalOrMemoryThrottle(temperatureCelsius = 47.0f, ramPercent = 94, memoryCritical = true)
        assertTrue(coordinator.uiState.value.autoThrottledBySystem)
        coordinator.applyThermalOrMemoryThrottle(temperatureCelsius = 34.0f, ramPercent = 55, memoryCritical = false)
        assertFalse(coordinator.uiState.value.autoThrottledBySystem)
        coordinator.releaseAll()
    }

    @Test
    fun `voice_changer_screen_ui_toggles_ptt_and_saves_custom_preset`() {
        val currentState = VoiceEngineUiState(
            engineStatus = VoiceEngineStatus.IDLE,
            micStatus = MicrophoneStatus.STANDBY,
            params = DspParameters(presetId = VoicePresetCatalog.PRESET_NATURAL)
        )
        val presets = VoicePresetCatalog.builtInPresets
        var savedCustomName: String? = null
        var muteClicks = 0
        var bypassClicks = 0

        val stateHolder = androidx.compose.runtime.mutableStateOf(currentState)
        val presetsHolder = androidx.compose.runtime.mutableStateOf(presets)

        composeTestRule.setContent {
            TurboGameXTheme {
                VoiceChangerScreen(
                    uiState = stateHolder.value,
                    presets = presetsHolder.value,
                    micPermanentlyDenied = false,
                    statusMessage = null,
                    onToggleEngine = {},
                    onToggleMute = {
                        muteClicks++
                        stateHolder.value = stateHolder.value.copy(
                            params = stateHolder.value.params.copy(muted = !stateHolder.value.params.muted)
                        )
                    },
                    onToggleBypassDry = {
                        bypassClicks++
                        stateHolder.value = stateHolder.value.copy(
                            params = stateHolder.value.params.copy(bypassDry = !stateHolder.value.params.bypassDry)
                        )
                    },
                    onToggleLivePreview = {},
                    onTogglePushToTalkEnabled = {
                        stateHolder.value = stateHolder.value.copy(
                            params = stateHolder.value.params.copy(
                                pushToTalkEnabled = !stateHolder.value.params.pushToTalkEnabled
                            )
                        )
                    },
                    onPushToTalkPressed = {},
                    onSelectPreset = {},
                    onUpdatePitch = {},
                    onUpdateFormant = {},
                    onUpdateCharacterFx = { _, _, _, _, _ -> },
                    onUpdateSpatialFx = { _, _, _, _ -> },
                    onToggleNoiseReduction = {},
                    onToggleVoiceGate = {},
                    onUpdateVoiceGateThreshold = {},
                    onUpdateGainAndMix = { _, _, _ -> },
                    onUpdateEq = { _, _, _ -> },
                    onResetAll = {},
                    onSaveCustomPreset = { name, _ ->
                        savedCustomName = name
                        val custom = VoicePresetCatalog.builtInPresets.first().copy(
                            id = "user_test_1",
                            name = name,
                            shortLabel = name.take(10),
                            isCustom = true
                        )
                        presetsHolder.value = presetsHolder.value + custom
                    },
                    onDeleteCustomPreset = {},
                    onResetCustomPresets = {},
                    onSelectOutputDevice = {},
                    onMicPermissionResult = { _, _ -> },
                    onOpenMicSettings = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("TURBO X VOICE CHANGER").assertIsDisplayed()
        composeTestRule.onNode(hasScrollToKeyAction()).performScrollToKey("controls_card")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_mute_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("voice_bypass_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("voice_ptt_toggle").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, muteClicks)
        assertEquals(1, bypassClicks)
        composeTestRule.onNodeWithTag("voice_ptt_hold_btn").assertIsDisplayed()

        // Scroll LazyColumn to Presets card and create custom preset
        composeTestRule.onNode(hasScrollToKeyAction()).performScrollToKey("presets_card")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_save_preset_btn").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_custom_preset_name_input").performScrollTo().performTextInput("My Pro Preset")
        composeTestRule.onNodeWithTag("voice_custom_preset_confirm_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("My Pro Preset", savedCustomName)
        composeTestRule.onNodeWithTag("voice_preset_user_test_1").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `overlay_voice_fx_drawer_toggles_and_dispatches_actions`() {
        var selectedPreset: String? = null
        var studioOpened = false
        var muteToggled = false
        var bypassToggled = false
        var nrToggled = false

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
            onQuickApp = { _, _ -> },
            onToggleVoiceMute = { muteToggled = true },
            onToggleVoiceBypassDry = { bypassToggled = true },
            onToggleVoiceNoiseReduction = { nrToggled = true },
            onOpenVoiceStudio = { studioOpened = true },
            onSelectVoicePreset = { selectedPreset = it }
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(),
                    telemetry = HardwareTelemetry(actualFps = 90, cpuFreqMHz = 2400, batteryTempCelsius = 35.0f),
                    brightnessFraction = 0.6f,
                    volumeFraction = 0.7f,
                    autoBrightness = false,
                    autoRotate = true,
                    stopwatchSeconds = 0L,
                    isStopwatchRunning = false,
                    statusMessage = null,
                    callbacks = callbacks,
                    performanceStatus = com.example.data.PerformanceEngineStatus(),
                    overlayPerfState = GamingOverlayPerfUiState(),
                    audioFxStatus = AudioFxEngineStatus(),
                    storageHealth = StorageRamHealthSnapshot(),
                    refreshLockState = SystemRefreshLockState(),
                    voiceState = VoiceEngineUiState(
                        engineStatus = VoiceEngineStatus.RUNNING,
                        params = DspParameters(enabled = true, pushToTalkEnabled = true)
                    ),
                    voicePresets = VoicePresetCatalog.builtInPresets,
                    forceWideLandscape = true
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("overlay_voice_fx_pill").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("overlay_voice_drawer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_voice_ptt_hold").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_voice_mute_btn").performClick()
        composeTestRule.onNodeWithTag("overlay_voice_bypass_btn").performClick()
        composeTestRule.onNodeWithTag("overlay_voice_nr_btn").performClick()
        composeTestRule.onNodeWithTag("overlay_voice_preset_robot").performClick()
        composeTestRule.onNodeWithTag("overlay_voice_studio_btn").performClick()

        assertTrue(muteToggled)
        assertTrue(bypassToggled)
        assertTrue(nrToggled)
        assertEquals("robot", selectedPreset)
        assertTrue(studioOpened)
    }

    @Test
    fun `launcher_home_displays_voice_changer_entry_and_navigates`() {
        var navigatedToVoiceStudio = false

        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(),
                    telemetry = HardwareTelemetry(actualFps = 120, cpuFreqMHz = 2800, batteryTempCelsius = 34.5f),
                    permissions = PermissionStatus(),
                    addedGames = emptyList(),
                    sessionHistory = emptyList(),
                    remainingTurboSeconds = 0L,
                    statusMessage = null,
                    isOverlayServiceRunning = false,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSelectGame = {},
                    onStartPlay = {},
                    onAddTurboTimeClick = {},
                    onToggleOverlayService = {},
                    onNavigateAddApps = {},
                    onNavigateSettings = {},
                    onNavigatePermissions = {},
                    onBoostRam = {},
                    onRunPingTest = {},
                    onSelectCpuMode = {},
                    onSelectWallpaperTheme = { _, _ -> },
                    onDismissStatus = {},
                    onNavigateVoiceChanger = { navigatedToVoiceStudio = true },
                    allowAdBanner = false
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("open_voice_changer_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(navigatedToVoiceStudio)
    }
}
