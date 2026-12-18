package com.example.voice

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.data.GameTurboSettings
import com.example.voice.engine.VoiceEngine
import com.example.voice.model.DspParameters
import com.example.voice.model.VoiceEngineUiState
import com.example.voice.preset.VoicePreset
import com.example.voice.preset.VoicePresetManager
import com.example.voice.service.VoiceChangerService
import kotlinx.coroutines.flow.StateFlow

/**
 * Shared process-wide Voice Changer coordinator accessed by TurboGameApplication,
 * GameTurboViewModel, VoiceChangerService, and GameOverlayService so all surfaces
 * control the single live PCM engine cleanly without duplicate AudioRecord sessions.
 */
class VoiceEngineCoordinator(context: Context) {

    private val appContext = context.applicationContext
    val engine: VoiceEngine = VoiceEngine(appContext)
    val presetManager: VoicePresetManager = VoicePresetManager()

    val uiState: StateFlow<VoiceEngineUiState> = engine.uiState
    val presets: StateFlow<List<VoicePreset>> = presetManager.allPresets

    fun syncFromSettings(settings: GameTurboSettings) {
        presetManager.loadCustomPresetsFromJson(settings.voiceCustomPresetsJson)
        if (settings.voicePreferredAudioDevice != engine.deviceManager.getPreferredDeviceId()) {
            engine.setPreferredOutputDevice(settings.voicePreferredAudioDevice)
        }
        val selectedPreset = presetManager.findByIdOrNull(settings.voiceSelectedPreset)
        val parsed10Band = settings.voice10BandEqCsv
            .split(',')
            .mapNotNull { it.trim().toFloatOrNull()?.coerceIn(-12f, 12f) }
            .let { list ->
                if (list.size == 10) list else List(10) { idx -> list.getOrElse(idx) { 0f } }
            }
        engine.updateParameters { current ->
            current.copy(
                muted = settings.voiceMuted,
                presetId = selectedPreset?.id ?: settings.voiceSelectedPreset,
                pitchSemitones = settings.voicePitchValue.coerceIn(-12f, 12f),
                formantShift = settings.voiceFormantValue.coerceIn(-1f, 1f),
                robotIntensity = selectedPreset?.robotIntensity ?: current.robotIntensity,
                monsterIntensity = selectedPreset?.monsterIntensity ?: current.monsterIntensity,
                alienIntensity = selectedPreset?.alienIntensity ?: current.alienIntensity,
                radioIntensity = selectedPreset?.radioIntensity ?: current.radioIntensity,
                echoAmount = settings.voiceEchoValue.coerceIn(0f, 1f),
                reverbAmount = settings.voiceReverbValue.coerceIn(0f, 1f),
                distortionAmount = settings.voiceDistortionValue.coerceIn(0f, 1f),
                noiseReductionEnabled = settings.voiceNoiseReductionEnabled,
                voiceGateEnabled = settings.voiceVoiceGateEnabled,
                voiceGateThresholdDb = settings.voiceVoiceGateThresholdDb.coerceIn(-60f, -18f),
                pushToTalkEnabled = settings.voicePushToTalkEnabled,
                eqLowDb = settings.voiceEqLowDb.coerceIn(-12f, 12f),
                eqMidDb = settings.voiceEqMidDb.coerceIn(-12f, 12f),
                eqHighDb = settings.voiceEqHighDb.coerceIn(-12f, 12f),
                band10EqDb = parsed10Band,
                deEsserAmount = settings.voiceDeEsserAmount.coerceIn(0f, 1f),
                inputGain = settings.voiceInputGain.coerceIn(0.2f, 2.5f),
                outputGain = settings.voiceOutputGain.coerceIn(0.1f, 2.0f),
                wetDryMix = settings.voiceWetDryMix.coerceIn(0f, 1f)
            )
        }
    }

    fun startVoiceChangerServiceOrEngine(withLivePreview: Boolean? = null): Boolean {
        if (!engine.hasMicrophonePermission()) {
            engine.refreshDiagnostics()
            return false
        }
        if (withLivePreview != null) {
            engine.setLivePreviewEnabled(withLivePreview)
        }
        val started = engine.start()
        if (started) {
            val intent = Intent(appContext, VoiceChangerService::class.java).apply {
                action = VoiceChangerService.ACTION_START
            }
            runCatching { ContextCompat.startForegroundService(appContext, intent) }
        }
        return started
    }

    fun stopVoiceChangerServiceAndEngine() {
        engine.stop()
        val intent = Intent(appContext, VoiceChangerService::class.java).apply {
            action = VoiceChangerService.ACTION_STOP
        }
        runCatching { appContext.startService(intent) }
        runCatching { appContext.stopService(Intent(appContext, VoiceChangerService::class.java)) }
    }

    fun applyPreset(presetId: String): VoicePreset? {
        val preset = presetManager.findByIdOrNull(presetId) ?: return null
        engine.updateParameters { current -> preset.applyTo(current) }
        return preset
    }

    fun updateDspParameters(transform: (DspParameters) -> DspParameters) {
        engine.updateParameters(transform)
    }

    fun setLivePreviewEnabled(enabled: Boolean) {
        engine.setLivePreviewEnabled(enabled)
    }

    fun setPreferredDevice(deviceId: Int) {
        engine.setPreferredOutputDevice(deviceId)
    }

    fun applyThermalOrMemoryThrottle(temperatureCelsius: Float, ramPercent: Int, memoryCritical: Boolean) {
        // Engage protective throttle only if device runs very hot (>=45.5°C) or OS flags critical memory pressure
        val shouldThrottle = memoryCritical || (temperatureCelsius >= 45.5f && ramPercent >= 90)
        engine.setThermalOrSystemThrottle(shouldThrottle)
    }

    fun releaseAll() {
        engine.release()
    }
}
