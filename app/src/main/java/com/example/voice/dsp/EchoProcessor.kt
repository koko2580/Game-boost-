package com.example.voice.dsp

/**
 * Circular buffer delay echo processor with damped feedback path and zero per-frame allocations.
 */
internal class EchoProcessor(private val sampleRate: Int = 48000) {

    private val delaySize = sampleRate // Up to 1 second circular delay line
    private val delayLine = FloatArray(delaySize)
    private var writeIndex = 0
    private var feedbackLowPass = 0f

    fun reset() {
        delayLine.fill(0f)
        writeIndex = 0
        feedbackLowPass = 0f
    }

    fun processBlock(
        buffer: FloatArray,
        count: Int,
        amount: Float,
        delayMs: Float,
        feedback: Float
    ) {
        val mix = amount.coerceIn(0f, 1f)
        if (mix <= 0.01f) return

        val delaySamples = ((delayMs.coerceIn(50f, 550f) / 1000f) * sampleRate)
            .toInt()
            .coerceIn(1, delaySize - 1)
        val fb = feedback.coerceIn(0f, 0.72f)

        for (i in 0 until count) {
            val dry = buffer[i]
            val readIndex = (writeIndex - delaySamples + delaySize) % delaySize
            val delayed = delayLine[readIndex]

            // Damped warm echo tail
            feedbackLowPass = feedbackLowPass * 0.42f + delayed * 0.58f
            val nextDelay = (dry + feedbackLowPass * fb).coerceIn(-1f, 1f)
            delayLine[writeIndex] = nextDelay
            writeIndex = (writeIndex + 1) % delaySize

            buffer[i] = (dry + delayed * mix * 0.72f).coerceIn(-1f, 1f)
        }
    }
}
