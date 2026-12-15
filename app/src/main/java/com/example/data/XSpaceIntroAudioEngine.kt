package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Procedural 16-bit PCM cosmic audio synthesizer synchronized to the
 * 3.35-second X Space Black Hole intro phases:
 *  1. Ambient cosmic pad (0.00s - 3.35s)
 *  2. Logo appearance whoosh & metallic shimmer (0.08s - 0.78s)
 *  3. Singularity energy charging sweep (0.85s - 1.90s)
 *  4. Deep black hole sub-bass rumble (0.95s - 2.92s)
 *  5. Suction / vortex Doppler swirl (2.08s - 2.95s)
 *  6. Final warp transition impact & crystal tail (2.92s - 3.35s)
 *
 * Uses zero external asset dependencies, runs synthesis and AudioTrack IPC off the UI thread,
 * honors user mute preference and device STREAM_MUSIC volume, and cleans up safely.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class XSpaceIntroAudioEngine(private val context: Context) {

    companion object {
        const val SAMPLE_RATE_HZ = 22050
        const val DURATION_MS = 3350
        private val TOTAL_SAMPLES = (SAMPLE_RATE_HZ * DURATION_MS) / 1000

        /**
         * Pure-Kotlin PCM synthesis helper (exposed for deterministic unit testing).
         * Combines a warm cosmic synth chord pad & pentatonic arpeggio motif ("song effect")
         * with black hole gravitational suction and final hyper-warp drop.
         */
        fun synthesizeSoundscapePcm(
            sampleRate: Int = SAMPLE_RATE_HZ,
            durationMs: Int = DURATION_MS
        ): ShortArray {
            val totalSamples = ((sampleRate.toLong() * durationMs) / 1000L).toInt().coerceAtLeast(1)
            val pcm = ShortArray(totalSamples)
            val twoPi = 2.0 * PI

            // Deterministic LCG + 1-pole filter states for smooth atmospheric noise sweeps
            var seed = 0x5A17C0DE
            var lpNoise = 0.0
            var lpSuction = 0.0
            var lpWarp = 0.0

            // Phase accumulators for frequency-swept oscillators
            var chargePhase = 0.0
            var suctionPhase = 0.0
            var impactPhase = 0.0

            // Pentatonic cosmic synth arpeggio notes synced to visual reveals (Hz)
            val arpStarts = doubleArrayOf(0.10, 0.34, 0.60, 0.90, 1.24, 1.60, 1.96)
            val arpFreqs = doubleArrayOf(440.0, 523.25, 659.25, 783.99, 880.0, 1046.50, 1318.51)

            val dt = 1.0 / sampleRate.toDouble()

            for (i in 0 until totalSamples) {
                val t = i * dt
                val norm = i.toDouble() / totalSamples.toDouble()

                // Deterministic white noise in [-1, 1]
                seed = seed * 1664525 + 1013904223
                val white = ((seed shr 16) and 0xFFFF) / 32768.0 - 1.0

                // 1. Warm cosmic synth chord pad (A1 55Hz + E2 82.41Hz + C3 130.81Hz + B3 246.94Hz)
                val ambientEnv = smoothWindow(t, start = 0.0, fadeIn = 0.22, fadeOutStart = 2.95, end = 3.35)
                val lfo = 0.80 + 0.20 * sin(twoPi * 1.25 * t)
                val padWarmth =
                    0.22 * sin(twoPi * 55.0 * t) +
                        0.15 * sin(twoPi * 82.41 * t + 0.15 * sin(twoPi * 0.55 * t)) +
                        0.11 * sin(twoPi * 130.81 * t + 0.25 * sin(twoPi * 0.85 * t)) +
                        0.07 * sin(twoPi * 246.94 * t + 0.35 * sin(twoPi * 1.10 * t))
                val ambient = ambientEnv * lfo * padWarmth

                // 1b. Melodic crystalline arpeggio ("song effect") weaving across intro phases
                var arpCue = 0.0
                for (idx in arpStarts.indices) {
                    val noteAge = t - arpStarts[idx]
                    if (noteAge in 0.0..0.68) {
                        val noteEnv = ((noteAge / 0.025).coerceIn(0.0, 1.0)) * exp(-noteAge * 5.2)
                        val f = arpFreqs[idx]
                        arpCue += noteEnv * (
                            0.11 * sin(twoPi * f * noteAge) +
                                0.045 * sin(twoPi * (f * 1.5) * noteAge) +
                                0.025 * sin(twoPi * (f * 2.003) * noteAge)
                            )
                    }
                }

                // 2. Turbo X appearance whoosh + metallic shimmer (0.05s -> 0.85s)
                val whooshEnv = bellEnvelope(t, start = 0.05, peak = 0.34, end = 0.84)
                val whooshAlpha = 0.03 + 0.20 * ((t - 0.05) / 0.79).coerceIn(0.0, 1.0)
                lpNoise += whooshAlpha * (white - lpNoise)
                val shimmerEnv = bellEnvelope(t, start = 0.20, peak = 0.38, end = 0.88)
                val logoCue = (whooshEnv * lpNoise * 0.40) +
                    (shimmerEnv * 0.14 * sin(twoPi * 659.25 * t)) +
                    (shimmerEnv * 0.09 * sin(twoPi * 987.77 * t))

                // 3. Singularity ignition from 'X' & harmonic charge sweep (0.82s -> 1.98s)
                val chargeEnv = bellEnvelope(t, start = 0.82, peak = 1.58, end = 2.00)
                val chargeProgress = ((t - 0.82) / 1.18).coerceIn(0.0, 1.0)
                val chargeFreq = 110.0 + 390.0 * chargeProgress * chargeProgress
                chargePhase += twoPi * chargeFreq * dt
                val chargeCue = chargeEnv * (
                    0.23 * sin(chargePhase) +
                        0.11 * sin(chargePhase * 2.0) +
                        0.05 * sin(chargePhase * 3.0)
                    )

                // 4. Deep black hole gravity sub-bass rumble (0.90s -> 2.95s)
                val rumbleEnv = smoothWindow(t, start = 0.90, fadeIn = 0.32, fadeOutStart = 2.65, end = 2.96)
                val rumbleTremor = 0.76 + 0.24 * sin(twoPi * 7.8 * t)
                val rumble = rumbleEnv * rumbleTremor * (
                    0.34 * sin(twoPi * 36.0 * t) +
                        0.22 * sin(twoPi * 54.0 * t + 0.75 * sin(twoPi * 3.4 * t))
                    )

                // 5. Suction / vortex acceleration pulling Turbo X into 'X' (2.02s -> 2.94s)
                val suctionEnv = bellEnvelope(t, start = 2.02, peak = 2.84, end = 2.96)
                val suctionProg = ((t - 2.02) / 0.94).coerceIn(0.0, 1.0)
                val suctionAlpha = 0.04 + 0.36 * suctionProg
                lpSuction += suctionAlpha * (white - lpSuction)
                val suctionFreq = 140.0 + 680.0 * suctionProg * suctionProg * suctionProg
                suctionPhase += twoPi * suctionFreq * dt
                val suctionCue = suctionEnv * (
                    0.30 * lpSuction +
                        0.22 * sin(suctionPhase) * (0.7 + 0.3 * sin(twoPi * 15.0 * t))
                    )

                // 6. Hyper-speed warp tunnel drop + uplifting X-Space crystal chord (2.90s -> 3.35s)
                val impactTime = (t - 2.90).coerceAtLeast(0.0)
                val impactActive = if (t >= 2.90) 1.0 else 0.0
                val impactEnv = impactActive * exp(-impactTime * 7.2)
                val impactFreq = 92.0 * exp(-impactTime * 4.5) + 34.0
                impactPhase += twoPi * impactFreq * dt
                lpWarp += 0.22 * (white - lpWarp)
                val warpWhoosh = impactActive * exp(-impactTime * 8.5) * 0.24 * lpWarp
                val impactTailEnv = impactActive * exp(-impactTime * 5.2) * smoothWindow(t, 2.90, 0.02, 3.16, 3.35)
                val impactCue = (impactEnv * 0.58 * sin(impactPhase)) +
                    warpWhoosh +
                    (impactTailEnv * 0.16 * sin(twoPi * 440.0 * t)) +
                    (impactTailEnv * 0.14 * sin(twoPi * 554.37 * t)) +
                    (impactTailEnv * 0.12 * sin(twoPi * 659.25 * t))

                val masterFadeOut = if (norm > 0.94) ((1.0 - norm) / 0.06).coerceIn(0.0, 1.0) else 1.0
                val mix = (ambient + arpCue + logoCue + chargeCue + rumble + suctionCue + impactCue) * masterFadeOut
                val saturated = tanh(mix * 1.12) * 0.88
                pcm[i] = (saturated * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            return pcm
        }

        private fun smoothWindow(
            t: Double,
            start: Double,
            fadeIn: Double,
            fadeOutStart: Double,
            end: Double
        ): Double {
            if (t < start || t > end) return 0.0
            val inGain = if (fadeIn > 0.0) ((t - start) / fadeIn).coerceIn(0.0, 1.0) else 1.0
            val outLen = (end - fadeOutStart).coerceAtLeast(0.001)
            val outGain = if (t > fadeOutStart) ((end - t) / outLen).coerceIn(0.0, 1.0) else 1.0
            return inGain * outGain
        }

        private fun bellEnvelope(t: Double, start: Double, peak: Double, end: Double): Double {
            if (t < start || t > end) return 0.0
            return if (t <= peak) {
                val p = ((t - start) / (peak - start).coerceAtLeast(0.001)).coerceIn(0.0, 1.0)
                p * p
            } else {
                val p = ((end - t) / (end - peak).coerceAtLeast(0.001)).coerceIn(0.0, 1.0)
                p
            }
        }
    }

    private val audioDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val audioScope = CoroutineScope(SupervisorJob() + audioDispatcher)

    private var audioTrack: AudioTrack? = null
    private var prepJob: Job? = null
    private var prepared = false
    @Volatile private var isMuted = false
    @Volatile private var isPaused = false
    @Volatile private var isReleased = false
    @Volatile private var lastProgress = 0f

    fun start(
        scope: CoroutineScope,
        initialMuted: Boolean,
        startProgress: Float = 0f
    ) {
        isReleased = false
        isMuted = initialMuted
        lastProgress = startProgress.coerceIn(0f, 1f)
        if (isMuted) return
        audioScope.launch {
            if (isReleased || isMuted || !hasAudibleDeviceVolume()) return@launch
            ensurePreparedAndPlayOnAudioThread(lastProgress)
        }
    }

    fun setMuted(muted: Boolean, scope: CoroutineScope, currentProgress: Float) {
        isMuted = muted
        lastProgress = currentProgress.coerceIn(0f, 1f)
        audioScope.launch {
            if (muted) {
                runCatching {
                    audioTrack?.apply {
                        setVolume(0f)
                        if (playState == AudioTrack.PLAYSTATE_PLAYING) pause()
                    }
                }
            } else if (!isPaused && !isReleased && hasAudibleDeviceVolume()) {
                ensurePreparedAndPlayOnAudioThread(lastProgress)
            }
        }
    }

    fun pause() {
        isPaused = true
        audioScope.launch {
            runCatching {
                audioTrack?.apply {
                    if (playState == AudioTrack.PLAYSTATE_PLAYING) pause()
                }
            }
        }
    }

    fun resume(scope: CoroutineScope, currentProgress: Float) {
        isPaused = false
        lastProgress = currentProgress.coerceIn(0f, 1f)
        if (isMuted || isReleased) return
        audioScope.launch {
            if (!isMuted && !isPaused && !isReleased && hasAudibleDeviceVolume()) {
                ensurePreparedAndPlayOnAudioThread(lastProgress)
            }
        }
    }

    fun release() {
        isReleased = true
        prepJob?.cancel()
        prepJob = null
        audioScope.launch {
            runCatching {
                audioTrack?.apply {
                    if (playState == AudioTrack.PLAYSTATE_PLAYING) stop()
                    flush()
                    release()
                }
            }
            audioTrack = null
            prepared = false
        }
    }

    private fun hasAudibleDeviceVolume(): Boolean {
        return runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return true
            am.getStreamVolume(AudioManager.STREAM_MUSIC) > 0
        }.getOrDefault(true)
    }

    private fun ensurePreparedAndPlayOnAudioThread(progress: Float) {
        val existing = audioTrack
        if (prepared && existing != null) {
            playTrackFromProgress(existing, progress)
            return
        }
        if (prepJob?.isActive == true) return

        prepJob = audioScope.launch {
            val pcm = synthesizeSoundscapePcm()
            if (isReleased || isMuted || isPaused) return@launch
            runCatching {
                val byteCount = pcm.size * 2
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                val track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                if (isReleased) {
                    track.release()
                    return@runCatching
                }
                audioTrack = track
                prepared = true
                if (!isMuted && !isPaused && hasAudibleDeviceVolume()) {
                    playTrackFromProgress(track, lastProgress)
                }
            }
        }
    }

    private fun playTrackFromProgress(track: AudioTrack, progress: Float) {
        runCatching {
            val frame = (progress.coerceIn(0f, 0.98f) * TOTAL_SAMPLES).toInt().coerceIn(0, TOTAL_SAMPLES - 1)
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
            }
            track.setPlaybackHeadPosition(frame)
            track.setVolume(0.92f)
            track.play()
        }
    }
}
