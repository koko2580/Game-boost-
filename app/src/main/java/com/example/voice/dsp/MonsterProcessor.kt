package com.example.voice.dsp

import kotlin.math.abs

/**
 * Monster DSP providing sub-harmonic octave weight, deep resonance, and controlled grit.
 */
class MonsterProcessor {
    private val subLowPass = BiquadFilter()
    private val chestShelf = BiquadFilter()
    private var prevSignPositive = true
    private var octaveFlip = 1f
    private var subEnv = 0f

    fun reset() {
        subLowPass.reset()
        chestShelf.reset()
        prevSignPositive = true
        octaveFlip = 1f
        subEnv = 0f
    }

    fun process(buffer: FloatArray, count: Int, intensity: Float, distortion: Float, sampleRate: Int) {
        val amt = intensity.coerceIn(0f, 1f)
        if (amt < 0.02f || count <= 0) return

        subLowPass.setLowPass(170.0, 0.85, sampleRate)
        chestShelf.setLowShelf(220.0, 0.8, 5.5 * amt, sampleRate)
        val grit = (0.35f + distortion.coerceIn(0f, 1f) * 1.6f) * amt

        for (i in 0 until count) {
            val dry = buffer[i]
            val currentPositive = dry >= 0f
            if (currentPositive != prevSignPositive) {
                if (currentPositive) octaveFlip = -octaveFlip
                prevSignPositive = currentPositive
            }
            val mag = abs(dry)
            subEnv = subEnv * 0.96f + mag * 0.04f
            val subHarmonic = subLowPass.processSample(octaveFlip * subEnv * 1.35f)
            val thick = chestShelf.processSample(dry + subHarmonic * (0.48f * amt))

            // Controlled asymmetric monster saturation
            val driven = thick * (1f + grit)
            val saturated = driven / (1f + abs(driven) * 0.72f)
            buffer[i] = dry * (1f - amt) + saturated * amt
        }
    }
}
