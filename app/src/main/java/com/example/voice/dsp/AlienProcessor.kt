package com.example.voice.dsp

import kotlin.math.PI
import kotlin.math.sin

/**
 * Alien DSP combining LFO-modulated comb phaser delay, sweeping resonant filter,
 * and subtle dual-sideband sci-fi shimmer.
 */
class AlienProcessor {
    private var lfoPhase = 0.0
    private var shimmerPhase = 0.0
    private val phaserSize = 1024
    private val phaserMask = phaserSize - 1
    private val phaserBuffer = FloatArray(phaserSize)
    private var writeIdx = 0
    private val sweepFilter = BiquadFilter()
    private var filterUpdateCounter = 0

    fun reset() {
        lfoPhase = 0.0
        shimmerPhase = 0.0
        phaserBuffer.fill(0f)
        writeIdx = 0
        sweepFilter.reset()
        filterUpdateCounter = 0
    }

    fun process(buffer: FloatArray, count: Int, intensity: Float, sampleRate: Int) {
        val amt = intensity.coerceIn(0f, 1f)
        if (amt < 0.02f || count <= 0) return

        val lfoInc = 2.0 * PI * (4.6 + amt * 3.8) / sampleRate
        val shimmerInc = 2.0 * PI * 145.0 / sampleRate
        val baseDelaySamples = (sampleRate * 0.0045).toFloat()
        val depthSamples = (sampleRate * 0.0032).toFloat()

        for (i in 0 until count) {
            val dry = buffer[i]
            val lfo = sin(lfoPhase).toFloat()
            lfoPhase += lfoInc
            if (lfoPhase >= 2.0 * PI) lfoPhase -= 2.0 * PI

            val shimmer = sin(shimmerPhase).toFloat()
            shimmerPhase += shimmerInc
            if (shimmerPhase >= 2.0 * PI) shimmerPhase -= 2.0 * PI

            // Periodically sweep resonant filter every 32 samples to keep CPU light & allocation-free
            if ((filterUpdateCounter and 31) == 0) {
                val centerHz = 1150.0 + lfo * 650.0
                sweepFilter.setPeaking(centerHz, 1.9, 6.0 * amt, sampleRate)
            }
            filterUpdateCounter++

            val delaySamples = (baseDelaySamples + lfo * depthSamples).coerceIn(4f, (phaserSize - 4).toFloat())
            val pos = writeIdx - delaySamples
            val wrapped = if (pos < 0f) pos + phaserSize else pos
            val idx0 = wrapped.toInt() and phaserMask
            val idx1 = (idx0 + 1) and phaserMask
            val frac = wrapped - wrapped.toInt()
            val delayed = phaserBuffer[idx0] + (phaserBuffer[idx1] - phaserBuffer[idx0]) * frac

            phaserBuffer[writeIdx] = dry + delayed * (0.38f * amt)
            writeIdx = (writeIdx + 1) and phaserMask

            val swept = sweepFilter.processSample(dry * 0.65f + delayed * 0.45f)
            val sciFi = swept + (dry * shimmer * 0.22f * amt)
            buffer[i] = dry * (1f - amt) + sciFi * amt
        }
    }
}
