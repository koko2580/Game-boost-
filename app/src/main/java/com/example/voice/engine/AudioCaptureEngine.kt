package com.example.voice.engine

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat

/**
 * Real-time low-latency PCM 16-bit microphone capture wrapper around Android AudioRecord.
 */
class AudioCaptureEngine(private val context: Context) {

    private var audioRecord: AudioRecord? = null

    var sampleRateHz: Int = 48000
        private set
    var frameSamples: Int = 256
        private set

    fun hasMicrophonePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    fun open(requestedSampleRate: Int = 48000, preferredFramesPerBuffer: Int = 256): Boolean {
        stopAndRelease()
        if (!hasMicrophonePermission()) return false

        val candidateRates = listOf(requestedSampleRate, 48000, 44100).distinct()
        val candidateSources = listOf(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            MediaRecorder.AudioSource.MIC
        )

        for (rate in candidateRates) {
            val minBufferBytes = AudioRecord.getMinBufferSize(
                rate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBufferBytes <= 0) continue

            val adaptiveFrames = preferredFramesPerBuffer.coerceIn(128, 512)
            val blockBytes = adaptiveFrames * 2 // 16-bit mono
            val bufferBytes = maxOf(minBufferBytes, blockBytes * 4)

            for (source in candidateSources) {
                val created = runCatching {
                    @Suppress("MissingPermission")
                    AudioRecord(
                        source,
                        rate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferBytes
                    )
                }.getOrNull()

                if (created != null && created.state == AudioRecord.STATE_INITIALIZED) {
                    audioRecord = created
                    sampleRateHz = rate
                    frameSamples = adaptiveFrames
                    return true
                } else {
                    runCatching { created?.release() }
                }
            }
        }
        return false
    }

    fun startRecording(): Boolean {
        val record = audioRecord ?: return false
        return runCatching {
            record.startRecording()
            record.recordingState == AudioRecord.RECORDSTATE_RECORDING
        }.getOrDefault(false)
    }

    fun readFrame(destination: ShortArray, samplesToRead: Int): Int {
        val record = audioRecord ?: return -1
        val count = samplesToRead.coerceIn(1, destination.size)
        return runCatching {
            record.read(destination, 0, count, AudioRecord.READ_BLOCKING)
        }.getOrDefault(-1)
    }

    fun stopAndRelease() {
        val record = audioRecord
        audioRecord = null
        if (record != null) {
            runCatching {
                if (record.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    record.stop()
                }
            }
            runCatching { record.release() }
        }
    }
}
