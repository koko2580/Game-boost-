package com.example.voice.dsp

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow

/**
 * Dual-tap time-domain overlap-add pitch shifter using a circular ring buffer and
 * Hann-windowed crossfade between phase-offset read pointers.
 * Adjusts pitch smoothly without changing playback tempo/speed.
 */
class PitchShifter {
    private val bufferSize = 4096
    private val bufferMask = bufferSize - 1
    private val ringBuffer = FloatArray(bufferSize)
    private var writeIdx = 0

    // Grain window size (~42ms @ 48kHz, short enough for low latency & high voice intelligibility)
    private val grainSamples = 2048f
    private var delayA = 1024f
    private var delayB = 2048f

    fun reset() {
        ringBuffer.fill(0f)
        writeIdx = 0
        delayA = grainSamples * 0.5f
        delayB = grainSamples
    }

    fun process(buffer: FloatArray, count: Int, semitones: Float) {
        if (abs(semitones) < 0.08f || count <= 0) {
            // Keep ring buffer warm to avoid clicks when engaging pitch in real time
            for (i in 0 until count) {
                ringBuffer[writeIdx] = buffer[i]
                writeIdx = (writeIdx + 1) and bufferMask
            }
            return
        }

        val pitchRatio = 2.0.pow((semitones.coerceIn(-12f, 12f) / 12.0)).toFloat()
        val delayDelta = 1.0f - pitchRatio // rate at which read pointer trails or catches write pointer

        for (i in 0 until count) {
            val dry = buffer[i]
            ringBuffer[writeIdx] = dry

            // Advance and wrap both phase-offset delay taps smoothly within [1, grainSamples]
            delayA += delayDelta
            if (delayA >= grainSamples) delayA -= grainSamples
            else if (delayA < 1f) delayA += grainSamples

            delayB = delayA + grainSamples * 0.5f
            if (delayB >= grainSamples) delayB -= grainSamples

            val sampleA = readInterpolated(delayA)
            val sampleB = readInterpolated(delayB)

            // Raised-cosine Hann crossfade guarantees zero clicks at pointer wrap points
            val normPhaseA = (delayA / grainSamples).coerceIn(0f, 1f)
            val gainA = 0.5f - 0.5f * cos((2.0 * PI * normPhaseA)).toFloat()
            val gainB = 1.0f - gainA

            buffer[i] = sampleA * gainA + sampleB * gainB
            writeIdx = (writeIdx + 1) and bufferMask
        }
    }

    private fun readInterpolated(delay: Float): Float {
        val pos = writeIdx - delay
        val wrapped = if (pos < 0f) pos + bufferSize else pos
        val idx0 = wrapped.toInt() and bufferMask
        val idx1 = (idx0 + 1) and bufferMask
        val frac = wrapped - wrapped.toInt()
        val s0 = ringBuffer[idx0]
        val s1 = ringBuffer[idx1]
        return s0 + (s1 - s0) * frac
    }
}
