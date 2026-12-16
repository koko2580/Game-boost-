package com.example.voice.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal class BiquadFilter {
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0

    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    private var lastType = -1
    private var lastFreq = -1.0
    private var lastQ = -1.0
    private var lastGainDb = -999.0
    private var lastSampleRate = -1

    fun reset() {
        x1 = 0.0
        x2 = 0.0
        y1 = 0.0
        y2 = 0.0
    }

    fun setHighPass(freqHz: Double, q: Double, sampleRate: Int) {
        if (lastType == 1 && lastFreq == freqHz && lastQ == q && lastSampleRate == sampleRate) return
        lastType = 1; lastFreq = freqHz; lastQ = q; lastSampleRate = sampleRate
        val clampedFreq = freqHz.coerceIn(20.0, sampleRate * 0.45)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW0 = cos(w0)
        val alpha = sin(w0) / (2.0 * q.coerceAtLeast(0.1))
        val a0 = 1.0 + alpha
        b0 = ((1.0 + cosW0) / 2.0) / a0
        b1 = -(1.0 + cosW0) / a0
        b2 = ((1.0 + cosW0) / 2.0) / a0
        a1 = (-2.0 * cosW0) / a0
        a2 = (1.0 - alpha) / a0
    }

    fun setLowPass(freqHz: Double, q: Double, sampleRate: Int) {
        if (lastType == 2 && lastFreq == freqHz && lastQ == q && lastSampleRate == sampleRate) return
        lastType = 2; lastFreq = freqHz; lastQ = q; lastSampleRate = sampleRate
        val clampedFreq = freqHz.coerceIn(20.0, sampleRate * 0.45)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW0 = cos(w0)
        val alpha = sin(w0) / (2.0 * q.coerceAtLeast(0.1))
        val a0 = 1.0 + alpha
        b0 = ((1.0 - cosW0) / 2.0) / a0
        b1 = (1.0 - cosW0) / a0
        b2 = ((1.0 - cosW0) / 2.0) / a0
        a1 = (-2.0 * cosW0) / a0
        a2 = (1.0 - alpha) / a0
    }

    fun setBandPass(freqHz: Double, q: Double, sampleRate: Int) {
        if (lastType == 3 && lastFreq == freqHz && lastQ == q && lastSampleRate == sampleRate) return
        lastType = 3; lastFreq = freqHz; lastQ = q; lastSampleRate = sampleRate
        val clampedFreq = freqHz.coerceIn(20.0, sampleRate * 0.45)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / (2.0 * q.coerceAtLeast(0.1))
        val a0 = 1.0 + alpha
        b0 = alpha / a0
        b1 = 0.0
        b2 = -alpha / a0
        a1 = (-2.0 * cosW0) / a0
        a2 = (1.0 - alpha) / a0
    }

    fun setPeaking(freqHz: Double, q: Double, gainDb: Double, sampleRate: Int) {
        if (lastType == 4 && lastFreq == freqHz && lastQ == q && lastGainDb == gainDb && lastSampleRate == sampleRate) return
        lastType = 4; lastFreq = freqHz; lastQ = q; lastGainDb = gainDb; lastSampleRate = sampleRate
        val clampedFreq = freqHz.coerceIn(20.0, sampleRate * 0.45)
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW0 = cos(w0)
        val alpha = sin(w0) / (2.0 * q.coerceAtLeast(0.1))
        val a0 = 1.0 + alpha / a
        b0 = (1.0 + alpha * a) / a0
        b1 = (-2.0 * cosW0) / a0
        b2 = (1.0 - alpha * a) / a0
        a1 = (-2.0 * cosW0) / a0
        a2 = (1.0 - alpha / a) / a0
    }

    fun setLowShelf(freqHz: Double, slope: Double, gainDb: Double, sampleRate: Int) {
        if (lastType == 5 && lastFreq == freqHz && lastQ == slope && lastGainDb == gainDb && lastSampleRate == sampleRate) return
        lastType = 5; lastFreq = freqHz; lastQ = slope; lastGainDb = gainDb; lastSampleRate = sampleRate
        val clampedFreq = freqHz.coerceIn(20.0, sampleRate * 0.45)
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / 2.0 * sqrt((a + 1.0 / a) * (1.0 / slope.coerceAtLeast(0.2) - 1.0) + 2.0)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
        val a0 = (a + 1.0) + (a - 1.0) * cosW0 + twoSqrtAAlpha
        b0 = (a * ((a + 1.0) - (a - 1.0) * cosW0 + twoSqrtAAlpha)) / a0
        b1 = (2.0 * a * ((a - 1.0) - (a + 1.0) * cosW0)) / a0
        b2 = (a * ((a + 1.0) - (a - 1.0) * cosW0 - twoSqrtAAlpha)) / a0
        a1 = (-2.0 * ((a - 1.0) + (a + 1.0) * cosW0)) / a0
        a2 = ((a + 1.0) + (a - 1.0) * cosW0 - twoSqrtAAlpha) / a0
    }

    fun setHighShelf(freqHz: Double, slope: Double, gainDb: Double, sampleRate: Int) {
        if (lastType == 6 && lastFreq == freqHz && lastQ == slope && lastGainDb == gainDb && lastSampleRate == sampleRate) return
        lastType = 6; lastFreq = freqHz; lastQ = slope; lastGainDb = gainDb; lastSampleRate = sampleRate
        val clampedFreq = freqHz.coerceIn(20.0, sampleRate * 0.45)
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * clampedFreq / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / 2.0 * sqrt((a + 1.0 / a) * (1.0 / slope.coerceAtLeast(0.2) - 1.0) + 2.0)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
        val a0 = (a + 1.0) - (a - 1.0) * cosW0 + twoSqrtAAlpha
        b0 = (a * ((a + 1.0) + (a - 1.0) * cosW0 + twoSqrtAAlpha)) / a0
        b1 = (-2.0 * a * ((a - 1.0) + (a + 1.0) * cosW0)) / a0
        b2 = (a * ((a + 1.0) + (a - 1.0) * cosW0 - twoSqrtAAlpha)) / a0
        a1 = (2.0 * ((a - 1.0) - (a + 1.0) * cosW0)) / a0
        a2 = ((a + 1.0) - (a - 1.0) * cosW0 - twoSqrtAAlpha) / a0
    }

    fun processSample(input: Float): Float {
        val x = input.toDouble()
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return y.toFloat()
    }
}
