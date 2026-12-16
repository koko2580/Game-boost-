package com.example.voice.dsp

import kotlin.math.abs
import kotlin.math.tanh

/**
 * Tactical Communications / Radio bandpass + envelope compression + RF saturation + speech-gated static.
 */
internal class RadioProcessor(private val sampleRate: Int = 48000) {

    private val highPass = BiquadFilter()
    private val lowPass = BiquadFilter()
    private val midFocus = BiquadFilter()
    private var env = 0f
    private var lcgState = 0x13579BDF

    init {
        configureFilters()
    }

    private fun configureFilters() {
        highPass.setHighPass(380.0, 0.85, sampleRate)
        lowPass.setLowPass(3100.0, 0.85, sampleRate)
        midFocus.setPeaking(1450.0, 1.35, 5.5, sampleRate)
    }

    fun reset() {
        highPass.reset()
        lowPass.reset()
        midFocus.reset()
        env = 0f
    }

    fun processBlock(buffer: FloatArray, count: Int, intensity: Float) {
        val mix = intensity.coerceIn(0f, 1f)
        if (mix <= 0.01f) return
        configureFilters()

        for (i in 0 until count) {
            val dry = buffer[i]
            val bandLimited = midFocus.processSample(lowPass.processSample(highPass.processSample(dry)))
            val absSample = abs(bandLimited)
            env = if (absSample > env) {
                env * 0.82f + absSample * 0.18f
            } else {
                env * 0.996f + absSample * 0.004f
            }

            // Communications AGC compression + asymmetric RF clipping
            val gain = (0.34f / (env + 0.07f)).coerceIn(0.6f, 2.8f)
            val driven = tanh((bandLimited * gain * (1.25f + mix * 1.9f)).toDouble()).toFloat()

            // Speech-modulated subtle walkie-talkie carrier grit
            lcgState = lcgState * 1664525 + 1013904223
            val whiteNoise = ((lcgState ushr 16) and 0xFFFF) / 32768f - 1f
            val speechMask = (env * 2.5f).coerceIn(0f, 1f)
            val radioStatic = whiteNoise * 0.018f * mix * speechMask

            val wet = (driven * 0.88f + radioStatic).coerceIn(-1f, 1f)
            buffer[i] = dry * (1f - mix) + wet * mix
        }
    }
}
