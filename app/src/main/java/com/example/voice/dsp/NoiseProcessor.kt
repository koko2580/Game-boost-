package com.example.voice.dsp

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

/**
 * Input preamp + rumble HPF (85Hz) + adaptive background fan/noise expander + soft voice-activity gate
 * + dynamic 6.8kHz De-Esser clarity filter (Update 1.3 #19).
 */
internal class NoiseProcessor(private val sampleRate: Int = 48000) {

    private val rumbleFilter = BiquadFilter()
    private val hissTamer = BiquadFilter()
    private val sibilanceBandFilter = BiquadFilter()
    private val deEsserCutFilter = BiquadFilter()
    private var signalEnv = 0f
    private var sibilanceEnv = 0f
    private var noiseFloor = 0.008f
    private var gateGain = 1f

    init {
        rumbleFilter.setHighPass(85.0, 0.707, sampleRate)
        hissTamer.setLowPass(8600.0, 0.707, sampleRate)
        sibilanceBandFilter.setBandPass(6800.0, 1.6, sampleRate)
        deEsserCutFilter.setPeaking(6800.0, 1.4, 0.0, sampleRate)
    }

    var lastGateOpen: Boolean = true
        private set
    var lastNoiseAttenuationDb: Float = 0f
        private set

    fun reset() {
        rumbleFilter.reset()
        hissTamer.reset()
        sibilanceBandFilter.reset()
        deEsserCutFilter.reset()
        signalEnv = 0f
        sibilanceEnv = 0f
        noiseFloor = 0.008f
        gateGain = 1f
        lastGateOpen = true
        lastNoiseAttenuationDb = 0f
    }

    fun processBlock(
        buffer: FloatArray,
        count: Int,
        inputGain: Float,
        noiseReductionEnabled: Boolean,
        suppressionStrength: Float,
        voiceGateEnabled: Boolean,
        voiceGateThresholdDb: Float,
        deEsserAmount: Float = 0.25f
    ) {
        val gain = inputGain.coerceIn(0.2f, 2.5f)
        val nrStrength = if (noiseReductionEnabled) suppressionStrength.coerceIn(0f, 1f) else 0f
        val deEss = deEsserAmount.coerceIn(0f, 1f)

        var avgGateGain = 0f
        var avgSibilance = 0f

        for (i in 0 until count) {
            var s = buffer[i] * gain
            if (noiseReductionEnabled) {
                s = rumbleFilter.processSample(s)
                if (nrStrength > 0.35f) {
                    s = hissTamer.processSample(s)
                }
            }

            if (deEss > 0.02f) {
                val sibSample = abs(sibilanceBandFilter.processSample(s))
                sibilanceEnv = sibilanceEnv * 0.92f + sibSample * 0.08f
                avgSibilance += sibilanceEnv
            }

            val a = abs(s)
            signalEnv = if (a > signalEnv) {
                signalEnv * 0.85f + a * 0.15f
            } else {
                signalEnv * 0.996f + a * 0.004f
            }

            // Track slow ambient noise floor when speech isn't dominating
            if (a < noiseFloor * 2.2f) {
                noiseFloor = noiseFloor * 0.9992f + a * 0.0008f
            } else {
                noiseFloor = min(0.05f, noiseFloor * 1.00005f)
            }

            var targetMultiplier = 1f
            if (noiseReductionEnabled && nrStrength > 0f) {
                val threshold = max(0.004f, noiseFloor * (1.8f + nrStrength * 1.7f))
                if (signalEnv < threshold) {
                    val ratio = (signalEnv / threshold).coerceIn(0f, 1f)
                    val expander = (ratio * ratio)
                    targetMultiplier *= (1f - nrStrength * 0.88f) + expander * nrStrength * 0.88f
                }
            }

            if (voiceGateEnabled) {
                val envDb = 20f * log10(max(signalEnv, 1e-5f))
                val open = envDb >= voiceGateThresholdDb.coerceIn(-60f, -18f)
                lastGateOpen = open
                targetMultiplier *= if (open) 1f else 0.04f
            } else {
                lastGateOpen = true
            }

            // Smooth gain envelope avoids clicks/chatter
            gateGain = if (targetMultiplier > gateGain) {
                gateGain * 0.92f + targetMultiplier * 0.08f
            } else {
                gateGain * 0.985f + targetMultiplier * 0.015f
            }
            avgGateGain += gateGain

            buffer[i] = (s * gateGain).coerceIn(-1f, 1f)
        }

        // Dynamic De-Esser pass once per block (coefficient updates only when sibilance ratio rises)
        if (deEss > 0.02f && count > 0) {
            val meanSib = avgSibilance / count
            val excess = ((meanSib - 0.03f) * 8.5f).coerceIn(0f, 1f)
            val cutDb = -(deEss * (2.5f + excess * 7.5f)).coerceIn(0f, 10.5f)
            if (cutDb < -0.25f) {
                deEsserCutFilter.setPeaking(6800.0, 1.4, cutDb.toDouble(), sampleRate)
                for (i in 0 until count) {
                    buffer[i] = deEsserCutFilter.processSample(buffer[i]).coerceIn(-1f, 1f)
                }
            }
        }

        val meanGain = if (count > 0) (avgGateGain / count).coerceIn(0.01f, 1f) else 1f
        lastNoiseAttenuationDb = (-20f * log10(meanGain)).coerceIn(0f, 36f)
    }
}
