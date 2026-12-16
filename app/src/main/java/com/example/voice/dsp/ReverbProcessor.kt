package com.example.voice.dsp

/**
 * Zero-allocation Schroeder/Freeverb room reverb with 4 parallel damped comb filters and 2 series allpass diffusers.
 */
internal class ReverbProcessor(private val sampleRate: Int = 48000) {

    private val scale = sampleRate / 48000f
    private val combDelays = intArrayOf(
        (1557 * scale).toInt().coerceAtLeast(64),
        (1617 * scale).toInt().coerceAtLeast(64),
        (1491 * scale).toInt().coerceAtLeast(64),
        (1422 * scale).toInt().coerceAtLeast(64)
    )
    private val combBuffers = Array(4) { idx -> FloatArray(combDelays[idx]) }
    private val combIndices = IntArray(4)
    private val combDampState = FloatArray(4)

    private val allpassDelays = intArrayOf(
        (556 * scale).toInt().coerceAtLeast(32),
        (441 * scale).toInt().coerceAtLeast(32)
    )
    private val allpassBuffers = Array(2) { idx -> FloatArray(allpassDelays[idx]) }
    private val allpassIndices = IntArray(2)

    fun reset() {
        for (i in combBuffers.indices) {
            combBuffers[i].fill(0f)
            combIndices[i] = 0
            combDampState[i] = 0f
        }
        for (i in allpassBuffers.indices) {
            allpassBuffers[i].fill(0f)
            allpassIndices[i] = 0
        }
    }

    fun processBlock(buffer: FloatArray, count: Int, amount: Float, roomSize: Float) {
        val wetMix = amount.coerceIn(0f, 1f)
        if (wetMix <= 0.01f) return

        val feedback = (0.45f + roomSize.coerceIn(0.1f, 0.95f) * 0.44f).coerceIn(0.4f, 0.9f)
        val damp = 0.28f

        for (i in 0 until count) {
            val dry = buffer[i]
            val inputScaled = dry * 0.28f
            var combSum = 0f

            for (c in 0 until 4) {
                val buf = combBuffers[c]
                val idx = combIndices[c]
                val delayed = buf[idx]
                combDampState[c] = delayed * (1f - damp) + combDampState[c] * damp
                buf[idx] = (inputScaled + combDampState[c] * feedback).coerceIn(-1f, 1f)
                combIndices[c] = (idx + 1) % buf.size
                combSum += delayed
            }

            var diffused = combSum * 0.25f
            for (a in 0 until 2) {
                val buf = allpassBuffers[a]
                val idx = allpassIndices[a]
                val delayed = buf[idx]
                val output = -diffused + delayed
                buf[idx] = (diffused + delayed * 0.5f).coerceIn(-1f, 1f)
                allpassIndices[a] = (idx + 1) % buf.size
                diffused = output
            }

            buffer[i] = (dry * (1f - wetMix * 0.35f) + diffused * wetMix * 0.95f).coerceIn(-1f, 1f)
        }
    }
}
