package com.example.data

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class GameAudioEnhancer(private val context: Context) {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var toneGenerator: ToneGenerator? = null
    private var savedNotificationVolume: Int? = null

    fun applyEqPreset(enabled: Boolean, preset: EqPreset): Boolean {
        return applyMultiBandProfile(
            enabled = enabled,
            preset = preset,
            footstepsBoostDb = 4.5f,
            limiterEnabled = true
        ).hardwareApplied
    }

    fun applyMultiBandProfile(
        enabled: Boolean,
        preset: EqPreset,
        footstepsBoostDb: Float = 4.5f,
        limiterEnabled: Boolean = true,
        latencyMode: AudioRouteLatencyMode = AudioRouteLatencyMode.STANDARD
    ): AudioFxEngineStatus {
        releaseAudioFxOnly()
        val clampedBoost = footstepsBoostDb.coerceIn(0f, 8f)
        val bandGains = computeBandGainsDb(
            enabled = enabled,
            preset = preset,
            footstepsBoostDb = clampedBoost,
            limiterEnabled = limiterEnabled
        )
        val latencySuffix = if (latencyMode == AudioRouteLatencyMode.STANDARD) "" else " • ${latencyMode.label} (${latencyMode.targetOffsetMs}ms)"
        if (!enabled || preset == EqPreset.OFF) {
            return AudioFxEngineStatus(
                engineType = "Standard Bypass$latencySuffix",
                activePreset = preset,
                footstepsBoostDb = clampedBoost,
                limiterEnabled = limiterEnabled,
                bandGainsDb = bandGains,
                bandFreqLabels = BAND_LABELS,
                hardwareApplied = true
            )
        }

        // Primary hardware path on Android 9+ (API 28+): DynamicsProcessing 5-band PreEQ + Gunfire Limiter
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val dpResult = runCatching {
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    1,
                    true,
                    BAND_FREQS_HZ.size,
                    false,
                    0,
                    false,
                    0,
                    limiterEnabled
                ).build()
                val dp = DynamicsProcessing(0, 0, config)
                val preEq = DynamicsProcessing.Eq(true, true, BAND_FREQS_HZ.size)
                BAND_FREQS_HZ.forEachIndexed { index, cutoffHz ->
                    preEq.setBand(
                        index,
                        DynamicsProcessing.EqBand(true, cutoffHz, bandGains[index])
                    )
                }
                dp.setPreEqAllChannelsTo(preEq)
                if (limiterEnabled) {
                    val limiter = DynamicsProcessing.Limiter(
                        true,
                        true,
                        0,
                        3.0f,
                        60.0f,
                        6.0f,
                        -6.0f,
                        0.0f
                    )
                    dp.setLimiterAllChannelsTo(limiter)
                }
                dp.enabled = true
                dynamicsProcessing = dp
                AudioFxEngineStatus(
                    engineType = (if (limiterEnabled) "DynamicsProcessing • Limiter" else "DynamicsProcessing 5-Band") + latencySuffix,
                    activePreset = preset,
                    footstepsBoostDb = clampedBoost,
                    limiterEnabled = limiterEnabled,
                    bandGainsDb = bandGains,
                    bandFreqLabels = BAND_LABELS,
                    hardwareApplied = true
                )
            }.getOrNull()
            if (dpResult != null) return dpResult
        }

        // Fallback path for API 24-27 or OEM devices restricting DynamicsProcessing on session 0
        val eqApplied = runCatching {
            val eq = Equalizer(0, 0).apply { this.enabled = true }
            val bands = eq.numberOfBands.toInt().coerceAtLeast(1)
            val minLevel = eq.bandLevelRange[0].toInt()
            val maxLevel = eq.bandLevelRange[1].toInt()
            val mid = (minLevel + maxLevel) / 2

            for (band in 0 until bands) {
                val mappedIdx = ((band.toFloat() / bands.coerceAtLeast(1)) * bandGains.size)
                    .toInt()
                    .coerceIn(0, bandGains.lastIndex)
                val gainDb = bandGains[mappedIdx]
                val targetLevel = (mid + gainDb * 100f).toInt().coerceIn(minLevel, maxLevel)
                eq.setBandLevel(band.toShort(), targetLevel.toShort())
            }
            equalizer = eq

            if (preset == EqPreset.BASS_BOOST) {
                val bb = BassBoost(0, 0).apply {
                    if (strengthSupported) setStrength(700)
                    this.enabled = true
                }
                bassBoost = bb
            }
            true
        }.getOrDefault(false)

        return AudioFxEngineStatus(
            engineType = (if (eqApplied) "5-Band Hardware EQ" else "Profile Active (System DSP)") + latencySuffix,
            activePreset = preset,
            footstepsBoostDb = clampedBoost,
            limiterEnabled = limiterEnabled,
            bandGainsDb = bandGains,
            bandFreqLabels = BAND_LABELS,
            hardwareApplied = eqApplied
        )
    }

    fun playTacticalTone() {
        runCatching {
            val tg = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 35).also {
                toneGenerator = it
            }
            tg.startTone(ToneGenerator.TONE_PROP_ACK, 70)
        }
    }

    fun playCyberUiClick(soundEnabled: Boolean = true, strong: Boolean = false) {
        pulseHaptic(strong = strong)
        if (!soundEnabled || Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) return
        runCatching {
            val tg = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 26).also {
                toneGenerator = it
            }
            val tone = if (strong) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP
            tg.startTone(tone, if (strong) 55 else 24)
        }
    }

    fun pulseHaptic(strong: Boolean = false) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        if (strong) 32L else 16L,
                        if (strong) 180 else 90
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (strong) 32L else 16L)
            }
        }
    }

    fun setNotificationMuted(mute: Boolean): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return runCatching {
            if (mute) {
                if (savedNotificationVolume == null) {
                    savedNotificationVolume = am.getStreamVolume(AudioManager.STREAM_NOTIFICATION)
                }
                am.adjustStreamVolume(AudioManager.STREAM_NOTIFICATION, AudioManager.ADJUST_MUTE, 0)
            } else {
                am.adjustStreamVolume(AudioManager.STREAM_NOTIFICATION, AudioManager.ADJUST_UNMUTE, 0)
                savedNotificationVolume?.let { prev ->
                    am.setStreamVolume(AudioManager.STREAM_NOTIFICATION, prev, 0)
                    savedNotificationVolume = null
                }
            }
            true
        }.getOrDefault(false)
    }

    private fun releaseAudioFxOnly() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { dynamicsProcessing?.release() }
        }
        dynamicsProcessing = null
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
    }

    fun releaseEffects() {
        releaseAudioFxOnly()
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    companion object {
        val BAND_LABELS: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")
        val BAND_FREQS_HZ: List<Float> = listOf(60f, 230f, 910f, 3600f, 14000f)

        fun computeBandGainsDb(
            enabled: Boolean,
            preset: EqPreset,
            footstepsBoostDb: Float = 4.5f,
            limiterEnabled: Boolean = true
        ): List<Float> {
            if (!enabled || preset == EqPreset.OFF) {
                return listOf(0f, 0f, 0f, 0f, 0f)
            }
            val boost = footstepsBoostDb.coerceIn(0f, 8f)
            val limiterTrim = if (limiterEnabled) -0.5f else 0f
            return when (preset) {
                EqPreset.OFF -> listOf(0f, 0f, 0f, 0f, 0f)
                EqPreset.FPS_FOOTSTEPS -> listOf(
                    -2.5f + limiterTrim,
                    -0.8f,
                    (boost * 0.55f).coerceIn(0f, 5.5f),
                    boost,
                    (boost * 0.72f).coerceIn(0f, 6.0f)
                )
                EqPreset.MOBA_CLARITY -> listOf(
                    -1.2f,
                    1.8f,
                    (boost * 0.85f).coerceIn(1.5f, 6.5f),
                    (boost * 0.65f).coerceIn(1.0f, 5.5f),
                    1.2f
                )
                EqPreset.BASS_BOOST -> listOf(
                    (6.0f + limiterTrim).coerceIn(2f, 8f),
                    4.2f,
                    1.0f,
                    (boost * 0.35f).coerceIn(0f, 4f),
                    1.5f
                )
            }
        }
    }
}
