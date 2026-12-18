package com.example.voice.engine

import android.content.Context
import android.os.Process
import com.example.voice.compatibility.GameAudioCompatibility
import com.example.voice.dsp.VoiceDspPipeline
import com.example.voice.model.AudioDeviceRouteType
import com.example.voice.model.AudioMonitorTelemetry
import com.example.voice.model.DspParameters
import com.example.voice.model.MicrophoneStatus
import com.example.voice.model.VoiceEngineStatus
import com.example.voice.model.VoiceEngineUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max

/**
 * Core Turbo X real-time native Kotlin AudioRecord -> DSP -> AudioTrack Voice Engine.
 * Runs processing on a dedicated URGENT_AUDIO thread with zero heap allocations inside the hot loop.
 */
class VoiceEngine(private val context: Context) {

    val deviceManager = AudioDeviceManager(context)
    private val captureEngine = AudioCaptureEngine(context)
    private val outputEngine = AudioOutputEngine()
    private val sessionManager = AudioSessionManager(context)
    private val compatibilityChecker = GameAudioCompatibility(context, deviceManager)

    private val running = AtomicBoolean(false)
    private var audioThread: Thread? = null

    @Volatile
    private var currentParams: DspParameters = DspParameters()

    @Volatile
    private var livePreviewRequested: Boolean = false

    @Volatile
    private var systemThrottled: Boolean = false

    @Volatile
    private var focusPaused: Boolean = false

    private val _uiState = MutableStateFlow(VoiceEngineUiState())
    val uiState: StateFlow<VoiceEngineUiState> = _uiState.asStateFlow()

    init {
        deviceManager.setOnDevicesChangedListener {
            syncDeviceAndCompatibilityState()
        }
        deviceManager.startMonitoring()
        syncDeviceAndCompatibilityState()
    }

    fun hasMicrophonePermission(): Boolean = captureEngine.hasMicrophonePermission()

    fun refreshDiagnostics() {
        deviceManager.refreshDevices()
        syncDeviceAndCompatibilityState()
    }

    fun updateParameters(transform: (DspParameters) -> DspParameters) {
        val next = transform(currentParams)
        currentParams = next
        _uiState.update { state ->
            state.copy(
                params = next,
                micStatus = resolveMicStatus(state.engineStatus, next.muted)
            )
        }
    }

    fun setLivePreviewEnabled(enabled: Boolean) {
        livePreviewRequested = enabled
        if (!enabled) {
            outputEngine.pauseAndFlush()
        } else {
            outputEngine.play()
        }
        syncDeviceAndCompatibilityState()
    }

    fun setPreferredOutputDevice(deviceId: Int) {
        deviceManager.setPreferredDeviceId(deviceId)
        val androidDevice = deviceManager.getBestAndroidOutputDevice()
        outputEngine.setPreferredDevice(androidDevice)
        syncDeviceAndCompatibilityState(preferredDeviceIdOverride = deviceId)
    }

    fun setThermalOrSystemThrottle(throttled: Boolean) {
        val changed = systemThrottled != throttled
        systemThrottled = throttled
        if (!changed) return

        if (throttled && running.get()) {
            _uiState.update {
                it.copy(
                    autoThrottledBySystem = true,
                    engineStatus = VoiceEngineStatus.PAUSED_THERMAL
                )
            }
        } else if (!throttled && running.get()) {
            _uiState.update {
                it.copy(
                    autoThrottledBySystem = false,
                    engineStatus = if (focusPaused) VoiceEngineStatus.PAUSED_FOCUS else VoiceEngineStatus.RUNNING
                )
            }
        } else {
            _uiState.update { it.copy(autoThrottledBySystem = throttled) }
        }
    }

    /**
     * Starts real-time AudioRecord -> DSP -> AudioTrack monitoring loop.
     * Requires explicit RECORD_AUDIO permission and user initiation.
     */
    @Synchronized
    fun start(): Boolean {
        if (running.get()) {
            updateParameters { it.copy(enabled = true) }
            return true
        }

        if (!captureEngine.hasMicrophonePermission()) {
            updateParameters { it.copy(enabled = false) }
            _uiState.update {
                it.copy(
                    engineStatus = VoiceEngineStatus.ERROR,
                    micStatus = MicrophoneStatus.PERMISSION_REQUIRED,
                    lastErrorMessage = "Microphone permission is required for real-time voice processing."
                )
            }
            syncDeviceAndCompatibilityState()
            return false
        }

        _uiState.update {
            it.copy(
                engineStatus = VoiceEngineStatus.INITIALIZING,
                lastErrorMessage = null
            )
        }

        deviceManager.refreshDevices()
        val preferredSampleRate = deviceManager.recommendedSampleRateHz()
        val preferredFrames = deviceManager.recommendedFramesPerBuffer()

        if (!captureEngine.open(preferredSampleRate, preferredFrames)) {
            _uiState.update {
                it.copy(
                    engineStatus = VoiceEngineStatus.ERROR,
                    micStatus = MicrophoneStatus.HARDWARE_ERROR,
                    lastErrorMessage = "Unable to initialize AudioRecord microphone capture on this device."
                )
            }
            syncDeviceAndCompatibilityState()
            return false
        }

        val activeRate = captureEngine.sampleRateHz
        val activeFrames = captureEngine.frameSamples
        val bestOutDevice = deviceManager.getBestAndroidOutputDevice()
        outputEngine.open(
            sampleRateHz = activeRate,
            preferredFramesPerBuffer = activeFrames,
            preferredDevice = bestOutDevice
        )

        sessionManager.registerCallbacks(
            onFocusLost = {
                focusPaused = true
                outputEngine.pauseAndFlush()
                _uiState.update {
                    if (running.get()) it.copy(engineStatus = VoiceEngineStatus.PAUSED_FOCUS) else it
                }
            },
            onFocusGained = {
                focusPaused = false
                if (running.get() && livePreviewRequested) {
                    outputEngine.play()
                }
                _uiState.update {
                    if (running.get()) {
                        it.copy(
                            engineStatus = if (systemThrottled) VoiceEngineStatus.PAUSED_THERMAL
                            else VoiceEngineStatus.RUNNING
                        )
                    } else it
                }
            },
            onBecomingNoisy = {
                // Immediately disable live speaker output when wired/BT headset disconnects to avoid howling
                if (livePreviewRequested) {
                    livePreviewRequested = false
                    outputEngine.pauseAndFlush()
                    syncDeviceAndCompatibilityState()
                }
            }
        )
        sessionManager.requestSessionFocus()
        focusPaused = false

        if (!captureEngine.startRecording()) {
            captureEngine.stopAndRelease()
            outputEngine.stopAndRelease()
            sessionManager.release()
            _uiState.update {
                it.copy(
                    engineStatus = VoiceEngineStatus.ERROR,
                    micStatus = MicrophoneStatus.HARDWARE_ERROR,
                    lastErrorMessage = "Failed to start microphone capture stream."
                )
            }
            syncDeviceAndCompatibilityState()
            return false
        }

        if (livePreviewRequested) {
            outputEngine.play()
        }

        currentParams = currentParams.copy(enabled = true)
        running.set(true)

        val worker = Thread(
            { runAudioProcessingLoop(activeRate, activeFrames) },
            "TurboX-VoiceAudioThread"
        ).apply {
            priority = Thread.MAX_PRIORITY
        }
        audioThread = worker
        worker.start()

        _uiState.update { state ->
            state.copy(
                engineStatus = if (systemThrottled) VoiceEngineStatus.PAUSED_THERMAL else VoiceEngineStatus.RUNNING,
                micStatus = if (currentParams.muted) MicrophoneStatus.MUTED else MicrophoneStatus.CAPTURING,
                params = currentParams,
                lastErrorMessage = null
            )
        }
        syncDeviceAndCompatibilityState()
        return true
    }

    @Synchronized
    fun stop() {
        running.set(false)
        currentParams = currentParams.copy(enabled = false, pushToTalkPressed = false)
        captureEngine.stopAndRelease()
        outputEngine.stopAndRelease()
        sessionManager.release()

        val worker = audioThread
        audioThread = null
        if (worker != null && worker !== Thread.currentThread()) {
            runCatching { worker.join(250) }
        }

        _uiState.update { state ->
            state.copy(
                engineStatus = VoiceEngineStatus.IDLE,
                micStatus = resolveMicStatus(VoiceEngineStatus.IDLE, currentParams.muted),
                params = currentParams,
                monitor = state.monitor.copy(
                    inputLevel = 0f,
                    outputLevel = 0f,
                    clippingDetected = false,
                    measuredLatencyMs = 0,
                    dspComputeTimeMs = 0f,
                    waveformSamples = List(32) { 0f }
                )
            )
        }
        syncDeviceAndCompatibilityState()
    }

    fun release() {
        stop()
        deviceManager.stopMonitoring()
    }

    private fun runAudioProcessingLoop(sampleRateHz: Int, framesPerBuffer: Int) {
        runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO) }

        val pipeline = VoiceDspPipeline(
            sampleRate = sampleRateHz,
            maxFrameSamples = max(framesPerBuffer, 2048)
        )
        val pcmBuffer = ShortArray(framesPerBuffer)
        val outputScratch = ShortArray(framesPerBuffer)
        val waveformBins = FloatArray(32)
        var lastTelemetryPushNs = 0L
        var clipHoldCounter = 0

        while (running.get()) {
            val readCount = captureEngine.readFrame(pcmBuffer, framesPerBuffer)
            if (readCount <= 0) {
                if (!running.get()) break
                runCatching { Thread.sleep(4) }
                continue
            }

            if (systemThrottled || focusPaused) {
                // Cooling/Thermal/Focus safe idle wait: keep loop safe with zero heavy DSP CPU burn
                runCatching { Thread.sleep(16) }
                continue
            }

            val startNs = System.nanoTime()
            val paramsSnapshot = currentParams
            pipeline.processPcm16(pcmBuffer, readCount, paramsSnapshot)
            val computeMs = (System.nanoTime() - startNs) / 1_000_000f

            val activeDevice = deviceManager.activeDevice.value
            val previewOn = livePreviewRequested && !paramsSnapshot.muted
            val guardSpeaker = previewOn && !activeDevice.routeType.feedbackSafe
            if (previewOn) {
                // Anti-feedback protection: strongly attenuate speaker preview so phone mic doesn't howl
                val attenuation = if (guardSpeaker) 0.16f else 1.0f
                outputEngine.writeFrame(
                    samples = pcmBuffer,
                    sampleCount = readCount,
                    scratchWriteBuffer = outputScratch,
                    speakerAttenuation = attenuation
                )
            }

            val nowNs = System.nanoTime()
            if (nowNs - lastTelemetryPushNs >= 38_000_000L) {
                lastTelemetryPushNs = nowNs
                if (pipeline.lastClippingDetected) {
                    clipHoldCounter = 12
                } else if (clipHoldCounter > 0) {
                    clipHoldCounter--
                }

                // Downsample current frame cleanly into 32 waveform bars
                val step = max(1, readCount / 32)
                for (b in 0 until 32) {
                    val idx = (b * step).coerceIn(0, readCount - 1)
                    waveformBins[b] = (pcmBuffer[idx] / 32768f).coerceIn(-1f, 1f)
                }

                val latencyMs = outputEngine.estimateMeasuredLatencyMs(
                    captureFramesPerBuffer = framesPerBuffer,
                    dspComputeTimeMs = computeMs,
                    routeType = activeDevice.routeType,
                    monitoringActive = previewOn
                )
                val underruns = outputEngine.readUnderrunCount()
                val waveformList = waveformBins.toList()

                _uiState.update { state ->
                    state.copy(
                        feedbackGuardActive = guardSpeaker,
                        monitor = AudioMonitorTelemetry(
                            inputLevel = pipeline.lastInputRms,
                            outputLevel = pipeline.lastOutputRms,
                            clippingDetected = clipHoldCounter > 0,
                            clipHoldTicks = clipHoldCounter,
                            measuredLatencyMs = latencyMs,
                            dspComputeTimeMs = computeMs,
                            sampleRateHz = sampleRateHz,
                            framesPerBuffer = framesPerBuffer,
                            underrunCount = underruns,
                            gateOpen = pipeline.lastGateOpen,
                            noiseAttenuationDb = pipeline.lastNoiseAttenuationDb,
                            waveformSamples = waveformList
                        )
                    )
                }
            }
        }
        pipeline.reset()
    }

    private fun syncDeviceAndCompatibilityState(preferredDeviceIdOverride: Int? = null) {
        val available = deviceManager.availableDevices.value
        val active = deviceManager.activeDevice.value
        val prefId = preferredDeviceIdOverride ?: deviceManager.getPreferredDeviceId()
        val compatReport = compatibilityChecker.evaluate(
            hasMicPermission = captureEngine.hasMicrophonePermission(),
            activeDevice = active,
            availableDevices = available
        )
        val previewOn = livePreviewRequested
        val feedbackGuard = previewOn && !active.routeType.feedbackSafe
        _uiState.update { state ->
            state.copy(
                livePreviewEnabled = previewOn,
                availableOutputDevices = available,
                activeOutputDevice = active,
                preferredDeviceId = prefId,
                compatibility = compatReport,
                feedbackGuardActive = feedbackGuard,
                micStatus = resolveMicStatus(state.engineStatus, state.params.muted)
            )
        }
    }

    private fun resolveMicStatus(
        engineStatus: VoiceEngineStatus,
        muted: Boolean
    ): MicrophoneStatus {
        if (!captureEngine.hasMicrophonePermission()) {
            return MicrophoneStatus.PERMISSION_REQUIRED
        }
        if (muted && engineStatus == VoiceEngineStatus.RUNNING) {
            return MicrophoneStatus.MUTED
        }
        return when (engineStatus) {
            VoiceEngineStatus.RUNNING -> MicrophoneStatus.CAPTURING
            VoiceEngineStatus.ERROR -> MicrophoneStatus.HARDWARE_ERROR
            else -> if (muted) MicrophoneStatus.MUTED else MicrophoneStatus.STANDBY
        }
    }
}
