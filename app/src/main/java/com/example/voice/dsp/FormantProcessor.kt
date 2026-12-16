package com.example.voice.dsp

import kotlin.math.abs

/**
 * Adjustable vocal-tract formant resonance shaper using cascaded peaking & shelf filters
 * to alter vocal body/brightness independently of pitch while preserving speech clarity.
 */
class FormantProcessor {
    private val f1Cut = BiquadFilter()
    private val f1Boost = BiquadFilter()
    private val f2Boost = BiquadFilter()
    private val warmthShelf = BiquadFilter()

    fun reset() {
        f1Cut.reset()
        f1Boost.reset()
        f2Boost.reset()
        warmthShelf.reset()
    }

    fun process(buffer: FloatArray, count: Int, formantShift: Float, sampleRate: Int) {
        val shift = formantShift.coerceIn(-1f, 1f)
        if (abs(shift) < 0.03f || count <= 0) return

        // Negative formant shifts energy downward (chest resonance), positive shifts upward (bright crispness)
        val f1Center = (620.0 + shift * 220.0).coerceIn(320.0, 920.0)
        val f2Center = (1750.0 + shift * 650.0).coerceIn(950.0, 2650.0)
        val cutFreq = if (shift > 0f) 420.0 else 2350.0

        f1Cut.setPeaking(cutFreq, 1.0, -3.8 * abs(shift), sampleRate)
        f1Boost.setPeaking(f1Center, 1.35, 4.5 * abs(shift), sampleRate)
        f2Boost.setPeaking(f2Center, 1.25, 4.2 * abs(shift), sampleRate)
        warmthShelf.setLowShelf(280.0, 0.85, -4.5 * shift, sampleRate)

        for (i in 0 until count) {
            var s = buffer[i]
            s = f1Cut.processSample(s)
            s = f1Boost.processSample(s)
            s = f2Boost.processSample(s)
            s = warmthShelf.processSample(s)
            buffer[i] = s
        }
    }
}
