package com.example.voice.dsp

import com.example.voice.model.DspParameters
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Full real-time zero-allocation DSP processing chain for Turbo X Voice Changer.
 * Owns pre-allocated working buffers so the audio thread performs zero per-frame allocations.
 */
class VoiceDspPipeline(
    val sampleRate: Int = 48000,
    maxFrameSamples: Int = 4096
) {
    private val floatBuffer = FloatArray(maxFrameSamples)
    private val dryBuffer = FloatArray(maxFrameSamples)

    private val noiseProcessor = NoiseProcessor(sampleRate)
    private val pitchShifter = PitchShifter()
    private val formantProcessor = FormantProcessor()
    private val robotProcessor = RobotProcessor()
    private val monsterProcessor = MonsterProcessor()
    private val alienProcessor = AlienProcessor()
    private val radioProcessor = RadioProcessor(sampleRate)
    private val echoProcessor = EchoProcessor(sampleRate)
    private val reverbProcessor = ReverbProcessor(sampleRate)
    private val equalizer = VoiceEqualizer(sampleRate)

    var lastInputRms: Float = 0f
        private set
    var lastOutputRms: Float = 0f
        private set
    var lastClippingDetected: Boolean = false
        private set
    var lastGateOpen: Boolean = true
        private set
    var lastNoiseAttenuationDb: Float = 0f
        private set

    fun reset() {
        floatBuffer.fill(0f)
        dryBuffer.fill(0f)
        noiseProcessor.reset()
        pitchShifter.reset()
        formantProcessor.reset()
        robotProcessor.reset()
        monsterProcessor.reset()
        alienProcessor.reset()
        radioProcessor.reset()
        echoProcessor.reset()
        reverbProcessor.reset()
        equalizer.reset()
        lastInputRms = 0f
        lastOutputRms = 0f
        lastClippingDetected = false
        lastGateOpen = true
        lastNoiseAttenuationDb = 0f
    }

    /**
     * Processes 16-bit mono PCM samples in-place. Safe on URGENT_AUDIO thread (zero heap allocations).
     */
    fun processPcm16(
        pcmBuffer: ShortArray,
        sampleCount: Int,
        params: DspParameters
    ) {
        val count = sampleCount.coerceIn(0, minOf(pcmBuffer.size, floatBuffer.size))
        if (count == 0) return

        for (i in 0 until count) {
            floatBuffer[i] = pcmBuffer[i] / 32768f
        }

        processFloatFrame(floatBuffer, count, params)

        for (i in 0 until count) {
            val clamped = floatBuffer[i].coerceIn(-1f, 1f)
            pcmBuffer[i] = (clamped * 32767f).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    /**
     * Processes normalized [-1f, 1f] float mono samples in-place. Also directly testable in JVM unit tests.
     */
    fun processFloatFrame(
        buffer: FloatArray,
        sampleCount: Int,
        params: DspParameters
    ) {
        val count = sampleCount.coerceIn(0, minOf(buffer.size, dryBuffer.size))
        if (count == 0) return

        // Measure input RMS before muting/processing
        var inSumSq = 0.0
        for (i in 0 until count) {
            val s = buffer[i]
            inSumSq += (s * s).toDouble()
            dryBuffer[i] = s
        }
        lastInputRms = sqrt(inSumSq / count).toFloat().coerceIn(0f, 1f)

        // Mute or Push-to-Talk standby silences output cleanly
        val pttBlocked = params.pushToTalkEnabled && !params.pushToTalkPressed
        if (params.muted || pttBlocked) {
            for (i in 0 until count) {
                buffer[i] = 0f
            }
            lastOutputRms = 0f
            lastClippingDetected = false
            lastGateOpen = false
            return
        }

        // 1-Tap Instant Dry Bypass or Disabled engine -> natural passthrough (only output gain safety)
        if (params.bypassDry || !params.enabled) {
            var outSumSq = 0.0
            val outGain = if (params.bypassDry) 1.0f else params.outputGain.coerceIn(0.1f, 2.0f)
            for (i in 0 until count) {
                val out = (buffer[i] * outGain).coerceIn(-0.98f, 0.98f)
                buffer[i] = out
                outSumSq += (out * out).toDouble()
            }
            lastOutputRms = sqrt(outSumSq / count).toFloat().coerceIn(0f, 1f)
            lastClippingDetected = false
            lastGateOpen = true
            return
        }

        // Stage 1: Input Gain + Rumble HPF + Adaptive Noise Reduction + Soft Voice Gate + De-Esser
        noiseProcessor.processBlock(
            buffer = buffer,
            count = count,
            inputGain = params.inputGain,
            noiseReductionEnabled = params.noiseReductionEnabled,
            suppressionStrength = params.noiseSuppressionStrength,
            voiceGateEnabled = params.voiceGateEnabled,
            voiceGateThresholdDb = params.voiceGateThresholdDb,
            deEsserAmount = params.deEsserAmount
        )
        lastGateOpen = noiseProcessor.lastGateOpen
        lastNoiseAttenuationDb = noiseProcessor.lastNoiseAttenuationDb

        // Update clean dry reference after preamp/noise cleaning for balanced wet/dry blend
        for (i in 0 until count) {
            dryBuffer[i] = buffer[i]
        }

        // Stage 2: Real-Time Pitch Shifting (semitones -> ratio)
        pitchShifter.process(buffer, count, params.pitchSemitones)

        // Stage 3: Formant Vocal-Tract Shaping
        formantProcessor.process(buffer, count, params.formantShift, sampleRate)

        // Stage 4: Character Voice Effects
        if (params.robotIntensity > 0.01f) {
            robotProcessor.process(buffer, count, params.robotIntensity, sampleRate)
        }
        if (params.monsterIntensity > 0.01f) {
            monsterProcessor.process(buffer, count, params.monsterIntensity, params.distortionAmount, sampleRate)
        }
        if (params.alienIntensity > 0.01f) {
            alienProcessor.process(buffer, count, params.alienIntensity, sampleRate)
        }
        if (params.radioIntensity > 0.01f) {
            radioProcessor.processBlock(buffer, count, params.radioIntensity)
        }

        // Stage 5: Optional Harmonic Distortion (MonsterProcessor already handles distortion when active)
        val dist = params.distortionAmount.coerceIn(0f, 1f)
        if (dist > 0.01f && params.monsterIntensity <= 0.01f) {
            val drive = 1.0 + dist * 6.5
            for (i in 0 until count) {
                val dry = buffer[i]
                val sat = tanh(dry * drive).toFloat()
                buffer[i] = dry * (1f - dist * 0.7f) + sat * (dist * 0.7f)
            }
        }

        // Stage 6: 3-Band + 10-Band EQ + Soft Anti-Clip Limiter & Output Gain
        val eqLimited = equalizer.processBlock(
            buffer = buffer,
            count = count,
            lowDb = params.eqLowDb,
            midDb = params.eqMidDb,
            highDb = params.eqHighDb,
            outputGain = params.outputGain,
            band10EqDb = params.band10EqDb
        )

        // Stage 7: Spatial Echo & Reverb
        echoProcessor.processBlock(
            buffer = buffer,
            count = count,
            amount = params.echoAmount,
            delayMs = params.echoDelayMs,
            feedback = params.echoFeedback
        )
        reverbProcessor.processBlock(
            buffer = buffer,
            count = count,
            amount = params.reverbAmount,
            roomSize = params.reverbRoomSize
        )

        // Stage 8: Wet / Dry Blend + Final Safety Clamp & Output Telemetry
        val wetMix = params.wetDryMix.coerceIn(0f, 1f)
        var outSumSq = 0.0
        var maxAbs = 0f
        for (i in 0 until count) {
            val blended = dryBuffer[i] * (1f - wetMix) + buffer[i] * wetMix
            val safe = if (blended.isFinite()) blended.coerceIn(-0.98f, 0.98f) else 0f
            buffer[i] = safe
            outSumSq += (safe * safe).toDouble()
            maxAbs = max(maxAbs, abs(safe))
        }

        lastOutputRms = sqrt(outSumSq / count).toFloat().coerceIn(0f, 1f)
        lastClippingDetected = eqLimited || maxAbs >= 0.95f
    }
}
