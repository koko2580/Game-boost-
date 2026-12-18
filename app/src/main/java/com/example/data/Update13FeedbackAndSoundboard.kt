package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes authentic Cyber Mech UI clicks, boost ignition swells,
 * tactile timer beeps, and In-Game Soundboard SFX (#4 & #17) via native PCM AudioTrack
 * plus Android Vibrator haptics. Zero external asset dependencies & safe in unit tests.
 */
class Update13FeedbackAndSoundboard(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val isRobolectric: Boolean = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    fun pulseHaptic(enabled: Boolean, strong: Boolean = false) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        if (strong) 28L else 14L,
                        if (strong) 185 else 95
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (strong) 28L else 14L)
            }
        }
    }

    fun playUiClick(soundEnabled: Boolean, hapticsEnabled: Boolean, strong: Boolean = false) {
        pulseHaptic(enabled = hapticsEnabled, strong = strong)
        if (!soundEnabled || isRobolectric) return
        scope.launch {
            val pcm = synthesizeUiTonePcm(strong)
            playPcmShort(pcm, sampleRate = 24000)
        }
    }

    fun playSoundboardClip(
        clip: SoundboardClipSpec,
        hapticsEnabled: Boolean
    ): ShortArray {
        pulseHaptic(enabled = hapticsEnabled, strong = true)
        val pcm = synthesizeSoundboardPcm(clip.kind, sampleRate = 24000)
        if (!isRobolectric) {
            scope.launch {
                playPcmShort(pcm, sampleRate = 24000)
            }
        }
        return pcm
    }

    private fun playPcmShort(samples: ShortArray, sampleRate: Int) {
        runCatching {
            val bufferBytes = samples.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes.coerceAtLeast(1024))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val durMs = ((samples.size.toFloat() / sampleRate) * 1000f).toLong() + 60L
            Thread.sleep(durMs)
            track.stop()
            track.release()
        }
    }

    companion object {
        fun synthesizeUiTonePcm(strong: Boolean, sampleRate: Int = 24000): ShortArray {
            val durationSec = if (strong) 0.11f else 0.045f
            val count = (sampleRate * durationSec).toInt().coerceAtLeast(64)
            val out = ShortArray(count)
            val fStart = if (strong) 520f else 1180f
            val fEnd = if (strong) 1380f else 840f
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val freq = fStart + (fEnd - fStart) * t
                phase += (2.0 * PI * freq) / sampleRate
                val env = exp((-t * 5.2f).toDouble()).toFloat() * (1f - t * 0.25f)
                val sample = (sin(phase).toFloat() * env * 0.48f).coerceIn(-0.98f, 0.98f)
                out[i] = (sample * 32767f).toInt().toShort()
            }
            return out
        }

        fun synthesizeSoundboardPcm(kind: SoundboardWaveformKind, sampleRate: Int = 24000): ShortArray {
            val durationSec = when (kind) {
                SoundboardWaveformKind.PRO_AIRHORN -> 0.48f
                SoundboardWaveformKind.GG_FANFARE -> 0.45f
                SoundboardWaveformKind.CYBER_RUSH -> 0.34f
                SoundboardWaveformKind.TACTICAL_RELOAD -> 0.28f
                SoundboardWaveformKind.CLUTCH_CHIME -> 0.36f
                SoundboardWaveformKind.RADAR_PING -> 0.26f
            }
            val count = (sampleRate * durationSec).toInt().coerceAtLeast(256)
            val out = ShortArray(count)
            var phase1 = 0.0
            var phase2 = 0.0

            for (i in 0 until count) {
                val t = i.toFloat() / count
                var sig = 0.0
                when (kind) {
                    SoundboardWaveformKind.CYBER_RUSH -> {
                        val freq = 340.0 + 1260.0 * t * t
                        phase1 += 2.0 * PI * freq / sampleRate
                        phase2 += 2.0 * PI * (freq * 1.5) / sampleRate
                        val env = sin(t * PI) * 0.65
                        sig = (sin(phase1) * 0.7 + sin(phase2) * 0.3) * env
                    }
                    SoundboardWaveformKind.TACTICAL_RELOAD -> {
                        // Crisp two-stage metallic bolt click
                        val hit = if (t < 0.28f) 1.0 else if (t in 0.42f..0.75f) 0.9 else 0.1
                        phase1 += 2.0 * PI * (if (t < 0.4f) 920.0 else 1480.0) / sampleRate
                        val env = hit * exp((-((t % 0.4f) * 14f)).toDouble())
                        sig = sin(phase1) * env * 0.72
                    }
                    SoundboardWaveformKind.PRO_AIRHORN -> {
                        phase1 += 2.0 * PI * 440.0 / sampleRate
                        phase2 += 2.0 * PI * 554.37 / sampleRate
                        val raw = (sin(phase1) + sin(phase1 * 2.0) * 0.4 + sin(phase2) * 0.7) * 0.35
                        val env = if (t < 0.08f) t / 0.08f else if (t > 0.8f) (1f - t) / 0.2f else 1f
                        sig = raw * env
                    }
                    SoundboardWaveformKind.CLUTCH_CHIME -> {
                        val f = if (t < 0.45f) 784.0 else 1174.66
                        phase1 += 2.0 * PI * f / sampleRate
                        val env = exp((-((t % 0.45f) * 7f)).toDouble())
                        sig = sin(phase1) * env * 0.65
                    }
                    SoundboardWaveformKind.GG_FANFARE -> {
                        val f = when {
                            t < 0.33f -> 523.25
                            t < 0.66f -> 659.25
                            else -> 783.99
                        }
                        phase1 += 2.0 * PI * f / sampleRate
                        val env = exp((-((t % 0.33f) * 6f)).toDouble())
                        sig = sin(phase1) * env * 0.65
                    }
                    SoundboardWaveformKind.RADAR_PING -> {
                        phase1 += 2.0 * PI * 1650.0 / sampleRate
                        val env = exp((-t * 9.0).toDouble())
                        sig = sin(phase1) * env * 0.7
                    }
                }
                val clamped = sig.coerceIn(-0.98, 0.98)
                out[i] = (clamped * 32767.0).toInt().toShort()
            }
            return out
        }
    }
}
