package com.example.voice.engine

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import com.example.voice.model.AudioDeviceRouteType
import com.example.voice.model.AudioOutputDeviceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors connected Android audio output devices (Wired, USB-C, Bluetooth SCO/A2DP, Earpiece, Speaker)
 * via AudioManager + AudioDeviceCallback and recommends low-latency, feedback-safe routes.
 */
class AudioDeviceManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val _availableDevices = MutableStateFlow<List<AudioOutputDeviceInfo>>(emptyList())
    val availableDevices: StateFlow<List<AudioOutputDeviceInfo>> = _availableDevices.asStateFlow()

    private val _activeDevice = MutableStateFlow(AudioOutputDeviceInfo())
    val activeDevice: StateFlow<AudioOutputDeviceInfo> = _activeDevice.asStateFlow()

    @Volatile
    private var preferredDeviceId: Int = -1
    private var registeredCallback: AudioDeviceCallback? = null

    private var onDevicesChangedListener: (() -> Unit)? = null

    fun setOnDevicesChangedListener(listener: (() -> Unit)?) {
        onDevicesChangedListener = listener
    }

    fun startMonitoring() {
        val am = audioManager
        if (am != null && registeredCallback == null) {
            val callback = object : AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                    refreshDevices()
                    onDevicesChangedListener?.invoke()
                }

                override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                    refreshDevices()
                    onDevicesChangedListener?.invoke()
                }
            }
            registeredCallback = callback
            runCatching {
                am.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
            }
        }
        refreshDevices()
    }

    fun stopMonitoring() {
        val am = audioManager
        val cb = registeredCallback
        if (am != null && cb != null) {
            runCatching { am.unregisterAudioDeviceCallback(cb) }
        }
        registeredCallback = null
        onDevicesChangedListener = null
    }

    fun setPreferredDeviceId(deviceId: Int) {
        preferredDeviceId = deviceId
        refreshDevices()
    }

    fun getPreferredDeviceId(): Int = preferredDeviceId

    fun findAndroidOutputDevice(deviceId: Int): AudioDeviceInfo? {
        if (deviceId <= 0) return null
        val am = audioManager ?: return null
        return runCatching {
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.id == deviceId }
        }.getOrNull()
    }

    fun getBestAndroidOutputDevice(): AudioDeviceInfo? {
        val explicit = findAndroidOutputDevice(preferredDeviceId)
        if (explicit != null) return explicit

        val am = audioManager ?: return null
        val outputs = runCatching { am.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }.getOrNull().orEmpty()
        // Prefer wired / USB headset -> BT SCO -> BT A2DP -> Earpiece -> Speaker
        return outputs.minByOrNull { routePriority(mapDeviceType(it.type)) }
    }

    fun recommendedFramesPerBuffer(): Int {
        val am = audioManager ?: return 256
        val prop = runCatching { am.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER) }.getOrNull()
        val parsed = prop?.toIntOrNull() ?: 256
        return parsed.coerceIn(128, 1024)
    }

    fun recommendedSampleRateHz(): Int {
        val am = audioManager ?: return 48000
        val prop = runCatching { am.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE) }.getOrNull()
        val parsed = prop?.toIntOrNull() ?: 48000
        return if (parsed == 44100 || parsed == 48000) parsed else 48000
    }

    fun hasInputMicrophone(): Boolean {
        val am = audioManager ?: return true
        val inputs = runCatching { am.getDevices(AudioManager.GET_DEVICES_INPUTS) }.getOrNull()
        return inputs == null || inputs.isNotEmpty()
    }

    fun refreshDevices() {
        val am = audioManager
        val rawOutputs = runCatching {
            am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.toList().orEmpty()
        }.getOrDefault(emptyList())

        val mapped = rawOutputs.map { info ->
            val routeType = mapDeviceType(info.type)
            val product = info.productName?.toString()?.takeIf { it.isNotBlank() }
            val displayName = when {
                product != null && routeType != AudioDeviceRouteType.BUILT_IN_SPEAKER &&
                    routeType != AudioDeviceRouteType.BUILT_IN_EARPIECE -> "$product (${routeType.label})"
                else -> routeType.label
            }
            AudioOutputDeviceInfo(
                id = info.id,
                name = displayName,
                routeType = routeType,
                isBuiltInSpeaker = routeType == AudioDeviceRouteType.BUILT_IN_SPEAKER,
                isHeadsetOrExternal = routeType == AudioDeviceRouteType.WIRED_HEADSET ||
                    routeType == AudioDeviceRouteType.USB_HEADSET ||
                    routeType == AudioDeviceRouteType.BLUETOOTH_SCO ||
                    routeType == AudioDeviceRouteType.BLUETOOTH_A2DP,
                supportsLowLatency = routeType == AudioDeviceRouteType.WIRED_HEADSET ||
                    routeType == AudioDeviceRouteType.USB_HEADSET ||
                    routeType == AudioDeviceRouteType.BUILT_IN_EARPIECE
            )
        }.distinctBy { "${it.id}_${it.routeType}" }

        val resolvedList = if (mapped.isNotEmpty()) {
            mapped.sortedBy { routePriority(it.routeType) }
        } else {
            listOf(
                AudioOutputDeviceInfo(
                    id = -1,
                    name = AudioDeviceRouteType.BUILT_IN_SPEAKER.label,
                    routeType = AudioDeviceRouteType.BUILT_IN_SPEAKER,
                    isBuiltInSpeaker = true,
                    isHeadsetOrExternal = false,
                    supportsLowLatency = true
                )
            )
        }

        _availableDevices.value = resolvedList
        val chosen = resolvedList.firstOrNull { it.id == preferredDeviceId }
            ?: resolvedList.firstOrNull { it.isHeadsetOrExternal }
            ?: resolvedList.firstOrNull()
            ?: AudioOutputDeviceInfo()
        _activeDevice.value = chosen
    }

    private fun routePriority(type: AudioDeviceRouteType): Int = when (type) {
        AudioDeviceRouteType.WIRED_HEADSET -> 0
        AudioDeviceRouteType.USB_HEADSET -> 1
        AudioDeviceRouteType.BLUETOOTH_SCO -> 2
        AudioDeviceRouteType.BLUETOOTH_A2DP -> 3
        AudioDeviceRouteType.BUILT_IN_EARPIECE -> 4
        AudioDeviceRouteType.BUILT_IN_SPEAKER -> 5
        AudioDeviceRouteType.UNKNOWN -> 6
    }

    private fun mapDeviceType(type: Int): AudioDeviceRouteType = when (type) {
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> AudioDeviceRouteType.WIRED_HEADSET
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE -> AudioDeviceRouteType.USB_HEADSET
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        26 /* AudioDeviceInfo.TYPE_BLE_HEADSET (API 31) */,
        27 /* AudioDeviceInfo.TYPE_BLE_SPEAKER (API 31) */ -> AudioDeviceRouteType.BLUETOOTH_SCO
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> AudioDeviceRouteType.BLUETOOTH_A2DP
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> AudioDeviceRouteType.BUILT_IN_EARPIECE
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> AudioDeviceRouteType.BUILT_IN_SPEAKER
        else -> AudioDeviceRouteType.UNKNOWN
    }
}
