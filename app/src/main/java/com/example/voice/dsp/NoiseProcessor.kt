package com.example.voice.dsp

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

/**
 * Input preamp + rumble HPF (85Hz) + adaptive background fan/noise expander + soft voice-activity gate.
 */
internal class NoiseProcessor(private val sampleRate: Int = 48000) {

    private val rumbleFilter = BiquadFilter()
    private val hissTamer = BiquadFilter()
    private var signalEnv = 0f
    private var noiseFloor = 0.008f
    private var gateGain = 1f

    init {
        rumbleFilter.setHighPass(85.0, 0.707, sampleRate)
        hissTamer.setLowPass(8600.0, 0.707, sampleRate)
    }

    var lastGateOpen: Boolean = true
        private set

    fun reset() {
        rumbleFilter.reset()
        hissTamer.reset()
        signalEnv = 0f
        noiseFloor = 0.008f
        gateGain = 1f
        lastGateOpen = true
    }

    fun processBlock(
        buffer: FloatArray,
        count: Int,
        inputGain: Float,
        noiseReductionEnabled: Boolean,
        suppressionStrength: Float,
        voiceGateEnabled: Boolean,
        voiceGateThresholdDb: Float
    ) {
        val gain = inputGain.coerceIn(0.2f, 2.5f)
        val nrStrength = if (noiseReductionEnabled) suppressionStrength.coerceIn(0f, 1f) else 0f

        var blockPeak = 0f
        for (i in 0 until count) {
            var s = buffer[i] * gain
            if (noiseReductionEnabled) {
                s = rumbleFilter.processSample(s)
                if (nrStrength > 0.35f) {
                    s = hissTamer.processSample(s)
                }
            }

            val a = abs(s)
            if (a > blockPeak) blockPeak = a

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

            buffer[i] = (s * gateGain).coerceIn(-1f, 1f)
        }
    }
}
