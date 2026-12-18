package com.example.voice.model

import androidx.compose.runtime.Immutable

enum class VoiceEngineStatus(val label: String) {
    IDLE("IDLE"),
    INITIALIZING("INITIALIZING"),
    RUNNING("ACTIVE"),
    PAUSED_THERMAL("THROTTLE PAUSED"),
    PAUSED_FOCUS("FOCUS PAUSED"),
    ERROR("ERROR")
}

enum class MicrophoneStatus(val label: String) {
    STANDBY("Standby"),
    CAPTURING("Capturing Live"),
    MUTED("Mic Muted"),
    PERMISSION_REQUIRED("Permission Required"),
    PERMISSION_DENIED_PERMANENT("Denied in Settings"),
    HARDWARE_ERROR("Capture Unavailable")
}

enum class AudioDeviceRouteType(val label: String, val estimatedAddedLatencyMs: Int, val feedbackSafe: Boolean) {
    WIRED_HEADSET("Wired Headset", 6, true),
    USB_HEADSET("USB-C Audio", 8, true),
    BLUETOOTH_SCO("Bluetooth SCO", 95, true),
    BLUETOOTH_A2DP("Bluetooth Media", 160, true),
    BUILT_IN_EARPIECE("Earpiece", 10, true),
    BUILT_IN_SPEAKER("Phone Speaker", 12, false),
    UNKNOWN("Default Output", 18, false)
}

@Immutable
data class AudioOutputDeviceInfo(
    val id: Int = -1,
    val name: String = "System Default",
    val routeType: AudioDeviceRouteType = AudioDeviceRouteType.UNKNOWN,
    val isBuiltInSpeaker: Boolean = false,
    val isHeadsetOrExternal: Boolean = false,
    val supportsLowLatency: Boolean = false
)

enum class CompatibilitySummaryStatus(val label: String) {
    VOICE_PROCESSING_READY("Voice Processing Ready"),
    LIVE_PREVIEW_READY("Live Preview Ready"),
    EXTERNAL_ROUTING_NOT_AVAILABLE("External Routing Not Available"),
    GAME_VOICE_INTEGRATION_UNSUPPORTED("Game Voice Integration Unsupported"),
    DEVICE_COMPATIBILITY_LIMITED("Device Compatibility Limited")
}

@Immutable
data class GameAudioCompatibilityReport(
    val voiceProcessingAvailable: Boolean = false,
    val liveMonitoringAvailable: Boolean = false,
    val audioOutputDeviceAvailable: Boolean = false,
    val supportedExternalAudioRouting: Boolean = false,
    val officialGameIntegrationAvailable: Boolean = false,
    val inGameMicReplacementSupported: Boolean = false,
    val primaryStatus: CompatibilitySummaryStatus = CompatibilitySummaryStatus.GAME_VOICE_INTEGRATION_UNSUPPORTED,
    val statusMessages: List<String> = emptyList(),
    val activeRouteLabel: String = "Detecting...",
    val headsetRecommendedWarning: Boolean = true,
    val bluetoothLatencyWarning: Boolean = false,
    val honestLimitationSummary: String = "Non-root Android apps cannot replace another game's microphone stream unless an official game SDK or OEM system route is provided."
)

@Immutable
data class DspParameters(
    val enabled: Boolean = false,
    val muted: Boolean = false,
    val bypassDry: Boolean = false,
    val presetId: String = "natural",
    val pitchSemitones: Float = 0f, // -12f..+12f
    val formantShift: Float = 0f, // -1.0f..+1.0f
    val robotIntensity: Float = 0f, // 0f..1f
    val monsterIntensity: Float = 0f, // 0f..1f
    val alienIntensity: Float = 0f, // 0f..1f
    val radioIntensity: Float = 0f, // 0f..1f
    val distortionAmount: Float = 0f, // 0f..1f
    val echoAmount: Float = 0f, // 0f..1f
    val echoDelayMs: Float = 180f, // 50f..550f
    val echoFeedback: Float = 0.28f, // 0f..0.75f
    val reverbAmount: Float = 0f, // 0f..1f
    val reverbRoomSize: Float = 0.45f, // 0.1f..0.95f
    val noiseReductionEnabled: Boolean = true,
    val noiseSuppressionStrength: Float = 0.65f, // 0f..1f
    val voiceGateEnabled: Boolean = false,
    val voiceGateThresholdDb: Float = -42f, // -60f..-18f
    val pushToTalkEnabled: Boolean = false,
    val pushToTalkPressed: Boolean = false,
    val eqLowDb: Float = 0f, // -12f..+12f
    val eqMidDb: Float = 0f, // -12f..+12f
    val eqHighDb: Float = 0f, // -12f..+12f
    val band10EqDb: List<Float> = List(10) { 0f }, // 31Hz..16kHz (-12f..+12f)
    val deEsserAmount: Float = 0.25f, // 0f..1f high-frequency sibilance ducking
    val inputGain: Float = 1.0f, // 0.2f..2.5f
    val outputGain: Float = 1.0f, // 0.1f..2.0f
    val wetDryMix: Float = 1.0f // 0f..1f
)

@Immutable
data class AudioMonitorTelemetry(
    val inputLevel: Float = 0f, // 0f..1f
    val outputLevel: Float = 0f, // 0f..1f
    val clippingDetected: Boolean = false,
    val clipHoldTicks: Int = 0,
    val measuredLatencyMs: Int = 0, // Honest measured pipeline + buffer + route latency; 0 when idle
    val dspComputeTimeMs: Float = 0f,
    val sampleRateHz: Int = 48000,
    val framesPerBuffer: Int = 256,
    val underrunCount: Int = 0,
    val gateOpen: Boolean = true,
    val noiseAttenuationDb: Float = 0f,
    val waveformSamples: List<Float> = List(32) { 0f }
)

@Immutable
data class VoiceEngineUiState(
    val engineStatus: VoiceEngineStatus = VoiceEngineStatus.IDLE,
    val micStatus: MicrophoneStatus = MicrophoneStatus.STANDBY,
    val livePreviewEnabled: Boolean = false,
    val availableOutputDevices: List<AudioOutputDeviceInfo> = emptyList(),
    val activeOutputDevice: AudioOutputDeviceInfo = AudioOutputDeviceInfo(),
    val preferredDeviceId: Int = -1,
    val compatibility: GameAudioCompatibilityReport = GameAudioCompatibilityReport(),
    val monitor: AudioMonitorTelemetry = AudioMonitorTelemetry(),
    val params: DspParameters = DspParameters(),
    val autoThrottledBySystem: Boolean = false,
    val feedbackGuardActive: Boolean = false,
    val lastErrorMessage: String? = null
)
