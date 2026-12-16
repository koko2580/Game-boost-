package com.example.voice.dsp

import kotlin.math.abs
import kotlin.math.tanh

/**
 * 3-Band Voice Equalizer (Low 180Hz shelf, Mid 1.2kHz peaking, High 4.5kHz shelf) + Anti-Clip soft brickwall limiter.
 */
internal class VoiceEqualizer(private val sampleRate: Int = 48000) {

    private val lowShelf = BiquadFilter()
    private val midPeak = BiquadFilter()
    private val highShelf = BiquadFilter()

    fun reset() {
        lowShelf.reset()
        midPeak.reset()
        highShelf.reset()
    }

    /**
     * Returns true if soft limiter engaged due to peak >= 0.95f.
     */
    fun processBlock(
        buffer: FloatArray,
        count: Int,
        lowDb: Float,
        midDb: Float,
        highDb: Float,
        outputGain: Float
    ): Boolean {
        val lDb = lowDb.coerceIn(-12f, 12f)
        val mDb = midDb.coerceIn(-12f, 12f)
        val hDb = highDb.coerceIn(-12f, 12f)
        val eqActive = abs(lDb) > 0.1f || abs(mDb) > 0.1f || abs(hDb) > 0.1f
        if (eqActive) {
            lowShelf.setLowShelf(180.0, 0.75, lDb.toDouble(), sampleRate)
            midPeak.setPeaking(1200.0, 1.0, mDb.toDouble(), sampleRate)
            highShelf.setHighShelf(4500.0, 0.75, hDb.toDouble(), sampleRate)
        }

        val outGain = outputGain.coerceIn(0.1f, 2.0f)
        var limited = false

        for (i in 0 until count) {
            var s = buffer[i]
            if (eqActive) {
                s = highShelf.processSample(midPeak.processSample(lowShelf.processSample(s)))
            }
            s *= outGain
            val absS = abs(s)
            if (absS > 0.95f) {
                limited = true
                // Smooth brickwall limiting prevents digital hard clipping
                s = (tanh((s * 1.12).toDouble()) * 0.95).toFloat()
            }
            buffer[i] = if (s.isFinite()) s.coerceIn(-0.98f, 0.98f) else 0f
        }
        return limited
    }
}
