package com.example.voice.compatibility

import android.content.Context
import android.content.pm.PackageManager
import com.example.voice.engine.AudioDeviceManager
import com.example.voice.model.AudioDeviceRouteType
import com.example.voice.model.AudioOutputDeviceInfo
import com.example.voice.model.CompatibilitySummaryStatus
import com.example.voice.model.GameAudioCompatibilityReport

/**
 * Honest evaluator of Android audio capabilities & game integration limitations (non-root Android 10–16).
 * Never falsely claims universal third-party game microphone replacement.
 */
class GameAudioCompatibility(
    private val context: Context,
    private val deviceManager: AudioDeviceManager
) {
    fun evaluate(
        hasMicPermission: Boolean,
        activeDevice: AudioOutputDeviceInfo,
        availableDevices: List<AudioOutputDeviceInfo>
    ): GameAudioCompatibilityReport {
        val hasMicFeature = runCatching {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
        }.getOrDefault(true) && deviceManager.hasInputMicrophone()

        val voiceProcessingAvailable = hasMicPermission && hasMicFeature
        val outputAvailable = availableDevices.isNotEmpty()
        val hasExternalRoute = availableDevices.any { it.isHeadsetOrExternal }
        val activeIsExternal = activeDevice.isHeadsetOrExternal
        val isBluetooth = activeDevice.routeType == AudioDeviceRouteType.BLUETOOTH_SCO ||
            activeDevice.routeType == AudioDeviceRouteType.BLUETOOTH_A2DP

        // Standard non-root Android APIs do not provide universal in-game microphone injection
        // into other apps (e.g., PUBG Mobile, Mobile Legends, CODM) unless an official OEM/game SDK exists.
        val officialGameIntegrationAvailable = false
        val inGameMicReplacementSupported = false

        val primaryStatus = when {
            !hasMicFeature || !outputAvailable -> CompatibilitySummaryStatus.DEVICE_COMPATIBILITY_LIMITED
            !hasMicPermission -> CompatibilitySummaryStatus.DEVICE_COMPATIBILITY_LIMITED
            activeIsExternal && !isBluetooth -> CompatibilitySummaryStatus.LIVE_PREVIEW_READY
            voiceProcessingAvailable -> CompatibilitySummaryStatus.VOICE_PROCESSING_READY
            else -> CompatibilitySummaryStatus.DEVICE_COMPATIBILITY_LIMITED
        }

        val statusMessages = buildList {
            if (voiceProcessingAvailable) {
                add("Voice Processing Ready (Real-time 16-bit PCM DSP)")
            } else if (!hasMicPermission) {
                add("Device Compatibility Limited: Microphone permission not granted")
            } else {
                add("Device Compatibility Limited: Microphone input unavailable")
            }

            if (activeIsExternal) {
                add("Live Preview Ready via ${activeDevice.name}")
            } else {
                add("Headset recommended for live preview (Speaker anti-feedback guard active)")
            }

            if (isBluetooth) {
                add("Bluetooth monitoring active (~${activeDevice.routeType.estimatedAddedLatencyMs}ms route delay); wired/USB-C gives lowest latency")
            }

            if (!hasExternalRoute) {
                add("External Routing Not Available: connect wired/USB-C/Bluetooth headset")
            }

            add("Game Voice Integration Unsupported: non-root Android cannot replace another game's mic stream")
        }

        val routeSummary = when (activeDevice.routeType) {
            AudioDeviceRouteType.WIRED_HEADSET,
            AudioDeviceRouteType.USB_HEADSET -> "${activeDevice.routeType.label} • Low Latency"
            AudioDeviceRouteType.BLUETOOTH_SCO,
            AudioDeviceRouteType.BLUETOOTH_A2DP -> "${activeDevice.routeType.label} • Higher Latency"
            AudioDeviceRouteType.BUILT_IN_SPEAKER -> "Speaker • Feedback Guard Active"
            AudioDeviceRouteType.BUILT_IN_EARPIECE -> "Earpiece • Moderate"
            AudioDeviceRouteType.UNKNOWN -> "Default Route"
        }

        return GameAudioCompatibilityReport(
            voiceProcessingAvailable = voiceProcessingAvailable,
            liveMonitoringAvailable = voiceProcessingAvailable && outputAvailable,
            audioOutputDeviceAvailable = outputAvailable,
            supportedExternalAudioRouting = hasExternalRoute,
            officialGameIntegrationAvailable = officialGameIntegrationAvailable,
            inGameMicReplacementSupported = inGameMicReplacementSupported,
            primaryStatus = primaryStatus,
            statusMessages = statusMessages,
            activeRouteLabel = routeSummary,
            headsetRecommendedWarning = !activeIsExternal,
            bluetoothLatencyWarning = isBluetooth,
            honestLimitationSummary = "Real-time PCM DSP preview & monitoring run natively on-device. Third-party game mic replacement (PUBG/CODM/MLBB) is unsupported on non-root Android unless an official game SDK or OEM system route exists."
        )
    }
}
