package com.example.voice.dsp

import kotlin.math.abs
import kotlin.math.tanh

/**
 * 3-Band + 10-Band Voice Studio Equalizer + Anti-Clip soft brickwall limiter (Update 1.3 #16).
 */
internal class VoiceEqualizer(private val sampleRate: Int = 48000) {

    private val lowShelf = BiquadFilter()
    private val midPeak = BiquadFilter()
    private val highShelf = BiquadFilter()
    private val studio10Filters = Array(10) { BiquadFilter() }
    private val studio10Active = BooleanArray(10)

    fun reset() {
        lowShelf.reset()
        midPeak.reset()
        highShelf.reset()
        for (i in studio10Filters.indices) {
            studio10Filters[i].reset()
            studio10Active[i] = false
        }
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
        outputGain: Float,
        band10EqDb: List<Float> = emptyList()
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

        var any10BandActive = false
        val bandCount = minOf(band10EqDb.size, 10)
        for (b in 0 until bandCount) {
            val gDb = band10EqDb[b].coerceIn(-12f, 12f)
            val active = abs(gDb) > 0.15f
            studio10Active[b] = active
            if (active) {
                any10BandActive = true
                when (b) {
                    0 -> studio10Filters[b].setLowShelf(BAND10_FREQS_HZ[b], 0.85, gDb.toDouble(), sampleRate)
                    9 -> studio10Filters[b].setHighShelf(BAND10_FREQS_HZ[b], 0.85, gDb.toDouble(), sampleRate)
                    else -> studio10Filters[b].setPeaking(BAND10_FREQS_HZ[b], 1.4, gDb.toDouble(), sampleRate)
                }
            }
        }
        for (b in bandCount until 10) {
            studio10Active[b] = false
        }

        val outGain = outputGain.coerceIn(0.1f, 2.0f)
        var limited = false

        for (i in 0 until count) {
            var s = buffer[i]
            if (eqActive) {
                s = highShelf.processSample(midPeak.processSample(lowShelf.processSample(s)))
            }
            if (any10BandActive) {
                for (b in 0 until 10) {
                    if (studio10Active[b]) {
                        s = studio10Filters[b].processSample(s)
                    }
                }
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

    companion object {
        val BAND10_FREQS_HZ = doubleArrayOf(
            31.0, 62.0, 125.0, 250.0, 500.0,
            1000.0, 2000.0, 4000.0, 8000.0, 16000.0
        )
    }
}
