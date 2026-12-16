package com.example.voice.dsp

import kotlin.math.PI
import kotlin.math.sin

/**
 * Robotic DSP combining dual-carrier ring modulation, short metallic comb delay,
 * and subtle harmonic clipping.
 */
class RobotProcessor {
    private var phase1 = 0.0
    private var phase2 = 0.0
    private val combSize = 512
    private val combMask = combSize - 1
    private val combBuffer = FloatArray(combSize)
    private var combWrite = 0

    fun reset() {
        phase1 = 0.0
        phase2 = 0.0
        combBuffer.fill(0f)
        combWrite = 0
    }

    fun process(buffer: FloatArray, count: Int, intensity: Float, sampleRate: Int) {
        val amt = intensity.coerceIn(0f, 1f)
        if (amt < 0.02f || count <= 0) return

        val inc1 = 2.0 * PI * (48.0 + amt * 18.0) / sampleRate
        val inc2 = 2.0 * PI * (96.0 + amt * 32.0) / sampleRate
        val combDelay = (sampleRate * 0.0065).toInt().coerceIn(48, combSize - 2) // ~6.5ms metallic resonance
        val combFb = 0.42f * amt

        for (i in 0 until count) {
            val dry = buffer[i]
            val carrier = (0.68 * sin(phase1) + 0.32 * sin(phase2)).toFloat()
            phase1 += inc1
            if (phase1 >= 2.0 * PI) phase1 -= 2.0 * PI
            phase2 += inc2
            if (phase2 >= 2.0 * PI) phase2 -= 2.0 * PI

            val ring = dry * (0.25f + 0.75f * carrier)
            val combReadIdx = (combWrite - combDelay + combSize) and combMask
            val combSample = combBuffer[combReadIdx]
            val excited = ring + combSample * combFb
            combBuffer[combWrite] = excited
            combWrite = (combWrite + 1) and combMask

            // Subtle metallic waveshaping
            val driven = excited * (1f + amt * 1.4f)
            val shaped = driven / (1f + kotlin.math.abs(driven) * 0.65f)
            buffer[i] = dry * (1f - amt) + shaped * amt
        }
    }
}
