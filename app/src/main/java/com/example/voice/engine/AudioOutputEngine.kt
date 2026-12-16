package com.example.voice.engine

import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import com.example.voice.model.AudioDeviceRouteType

/**
 * Real-time low-latency AudioTrack output monitor with preferred device routing and underrun measurement.
 */
class AudioOutputEngine {

    private var audioTrack: AudioTrack? = null
    private var configuredSampleRateHz: Int = 48000
    private var bufferSizeFrames: Int = 512

    fun open(
        sampleRateHz: Int = 48000,
        preferredFramesPerBuffer: Int = 256,
        preferredDevice: AudioDeviceInfo? = null
    ): Boolean {
        stopAndRelease()
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRateHz,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBytes <= 0) return false

        val blockBytes = preferredFramesPerBuffer.coerceIn(128, 512) * 2
        val targetBytes = maxOf(minBytes, blockBytes * 3)

        val track = runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRateHz)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val builder = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(targetBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder.setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            }
            builder.build()
        }.getOrNull() ?: return false

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            return false
        }

        if (preferredDevice != null) {
            runCatching { track.setPreferredDevice(preferredDevice) }
        }

        audioTrack = track
        configuredSampleRateHz = sampleRateHz
        bufferSizeFrames = targetBytes / 2
        return true
    }

    fun setPreferredDevice(device: AudioDeviceInfo?) {
        val track = audioTrack ?: return
        runCatching { track.setPreferredDevice(device) }
    }

    fun play() {
        val track = audioTrack ?: return
        runCatching {
            if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                track.play()
            }
        }
    }

    fun pauseAndFlush() {
        val track = audioTrack ?: return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
                track.flush()
            }
        }
    }

    /**
     * Writes 16-bit PCM samples. When [speakerAttenuation] < 1f (built-in speaker anti-feedback guard),
     * output amplitude is attenuated in-place on a copy to prevent acoustic howling without altering telemetry.
     */
    fun writeFrame(
        samples: ShortArray,
        sampleCount: Int,
        scratchWriteBuffer: ShortArray,
        speakerAttenuation: Float = 1f
    ): Int {
        val track = audioTrack ?: return 0
        val count = sampleCount.coerceIn(0, minOf(samples.size, scratchWriteBuffer.size))
        if (count == 0) return 0
        if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
            play()
        }
        val attenuation = speakerAttenuation.coerceIn(0f, 1f)
        for (i in 0 until count) {
            scratchWriteBuffer[i] = if (attenuation >= 0.99f) {
                samples[i]
            } else {
                (samples[i] * attenuation).toInt().coerceIn(-32768, 32767).toShort()
            }
        }
        return runCatching {
            track.write(scratchWriteBuffer, 0, count, AudioTrack.WRITE_BLOCKING)
        }.getOrDefault(0)
    }

    fun readUnderrunCount(): Int {
        val track = audioTrack ?: return 0
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching { track.underrunCount }.getOrDefault(0)
        } else {
            0
        }
    }

    fun estimateMeasuredLatencyMs(
        captureFramesPerBuffer: Int,
        dspComputeTimeMs: Float,
        routeType: AudioDeviceRouteType,
        monitoringActive: Boolean
    ): Int {
        val captureMs = (captureFramesPerBuffer.toFloat() / configuredSampleRateHz.coerceAtLeast(8000)) * 1000f
        val outputBufMs = if (monitoringActive) {
            (bufferSizeFrames.toFloat() / configuredSampleRateHz.coerceAtLeast(8000)) * 1000f
        } else {
            0f
        }
        val routeAddedMs = if (monitoringActive) routeType.estimatedAddedLatencyMs else 0
        return (captureMs + dspComputeTimeMs + outputBufMs + routeAddedMs)
            .toInt()
            .coerceAtLeast(2)
    }

    fun stopAndRelease() {
        val track = audioTrack
        audioTrack = null
        if (track != null) {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                    track.stop()
                }
            }
            runCatching { track.release() }
        }
    }
}
