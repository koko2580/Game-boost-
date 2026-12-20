package com.example.data

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Turbo X Update 1.4 (No Root / No Shizuku) — Models & Pure Engines for:
 *  #1 Per-Game Resolution Downscale Helper (ADB / Android 12+ Game Mode Interventions)
 *  #5 Built-in No-Root Screen Recorder (MediaProjection + MediaRecorder)
 *  #7 Live Ping & Packet-Loss Graph + Private DNS Preset Hub
 *  #8 Real Touch Sampling Rate (Hz) Meter, Gyro Calibration & Sensitivity Calculator
 *  #9 Live Game Visual Filter & Smart Night Eye Shield
 */

// ---------------------------------------------------------------------------
// #1 Per-Game Resolution Downscale (No Shizuku)
// ---------------------------------------------------------------------------

enum class DownscalePreset(
    val percent: Int,
    val label: String,
    val shortLabel: String,
    val ratio: Float,
    val gpuSavingNote: String
) {
    NATIVE_100(100, "Native 100%", "100%", 1.0f, "Full native sharpness"),
    BALANCED_90(90, "90% Crisp", "90%", 0.9f, "~19% fewer GPU pixels"),
    SMOOTH_85(85, "85% Smooth", "85%", 0.85f, "~28% fewer GPU pixels"),
    ESPORTS_75(75, "75% Esports", "75%", 0.75f, "~44% fewer GPU pixels"),
    ULTRA_70(70, "70% Ultra", "70%", 0.7f, "~51% fewer GPU pixels"),
    MAX_FPS_60(60, "60% Max FPS", "60%", 0.6f, "~64% fewer GPU pixels");

    companion object {
        fun fromPercent(percent: Int): DownscalePreset =
            entries.minByOrNull { abs(it.percent - percent) } ?: NATIVE_100
    }
}

@Immutable
data class DownscalePlan(
    val packageName: String,
    val preset: DownscalePreset,
    val nativeWidthPx: Int,
    val nativeHeightPx: Int,
    val targetWidthPx: Int,
    val targetHeightPx: Int,
    val pixelReductionPercent: Int,
    val supportsPerGameCmdGame: Boolean,
    val perGameAdbCommand: String,
    val perGameResetCommand: String,
    val globalWmSizeCommand: String,
    val globalWmResetCommand: String
)

object Update14DownscaleEngine {

    fun buildPlan(
        packageName: String,
        preset: DownscalePreset,
        nativeWidthPx: Int,
        nativeHeightPx: Int,
        targetFps: Int = 60,
        sdkInt: Int = Build.VERSION.SDK_INT
    ): DownscalePlan {
        val safeW = nativeWidthPx.coerceAtLeast(720)
        val safeH = nativeHeightPx.coerceAtLeast(1280)
        // Video/GPU render targets should stay even pixel counts
        val targetW = ((safeW * preset.ratio).roundToInt() / 2) * 2
        val targetH = ((safeH * preset.ratio).roundToInt() / 2) * 2
        val nativeArea = safeW.toLong() * safeH.toLong()
        val targetArea = targetW.toLong() * targetH.toLong()
        val reductionPct = if (nativeArea > 0L) {
            (((nativeArea - targetArea) * 100.0) / nativeArea).roundToInt().coerceIn(0, 80)
        } else 0
        val cleanPkg = packageName.ifBlank { "com.your.game" }
        val ratioStr = String.format(java.util.Locale.US, "%.2f", preset.ratio).trimEnd('0').trimEnd('.')
        val clampedFps = targetFps.coerceIn(30, 120)
        val perGameCmd = if (preset == DownscalePreset.NATIVE_100) {
            "adb shell cmd game reset $cleanPkg"
        } else {
            "adb shell cmd game set --mode 2 --downscale $ratioStr --fps $clampedFps $cleanPkg"
        }
        val perGameReset = "adb shell cmd game reset $cleanPkg"
        val globalCmd = if (preset == DownscalePreset.NATIVE_100) {
            "adb shell wm size reset"
        } else {
            "adb shell wm size ${targetW}x${targetH}"
        }
        return DownscalePlan(
            packageName = cleanPkg,
            preset = preset,
            nativeWidthPx = safeW,
            nativeHeightPx = safeH,
            targetWidthPx = targetW,
            targetHeightPx = targetH,
            pixelReductionPercent = reductionPct,
            supportsPerGameCmdGame = sdkInt >= Build.VERSION_CODES.S,
            perGameAdbCommand = perGameCmd,
            perGameResetCommand = perGameReset,
            globalWmSizeCommand = globalCmd,
            globalWmResetCommand = "adb shell wm size reset"
        )
    }

    fun detectNativeResolution(context: Context): Pair<Int, Int> {
        val dm = context.resources.displayMetrics
        val minDim = minOf(dm.widthPixels, dm.heightPixels).coerceAtLeast(720)
        val maxDim = maxOf(dm.widthPixels, dm.heightPixels).coerceAtLeast(1280)
        return minDim to maxDim
    }

    fun encodeMap(map: Map<String, DownscalePreset>): String {
        if (map.isEmpty()) return ""
        val obj = JSONObject()
        map.forEach { (pkg, preset) ->
            if (pkg.isNotBlank()) obj.put(pkg, preset.percent)
        }
        return obj.toString()
    }

    fun decodeMap(json: String): Map<String, DownscalePreset> {
        if (json.isBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(json)
            val result = mutableMapOf<String, DownscalePreset>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val pkg = keys.next()
                val pct = obj.optInt(pkg, 100)
                result[pkg] = DownscalePreset.fromPercent(pct)
            }
            result
        }.getOrDefault(emptyMap())
    }
}

// ---------------------------------------------------------------------------
// #5 Built-in No-Root Screen Recorder
// ---------------------------------------------------------------------------

enum class RecorderQuality(val shortEdge: Int, val longEdge: Int, val label: String) {
    SD_480P(480, 854, "480p"),
    HD_720P(720, 1280, "720p"),
    FHD_1080P(1080, 1920, "1080p"),
    QHD_2K(1440, 2560, "2K"),
    UHD_4K(2160, 3840, "4K")
}

enum class RecorderFps(val fps: Int, val label: String) {
    FPS_30(30, "30 FPS"),
    FPS_60(60, "60 FPS"),
    FPS_120(120, "120 FPS")
}

enum class RecorderBitrate(val bps: Int, val label: String) {
    MBPS_6(6_000_000, "6 Mbps"),
    MBPS_10(10_000_000, "10 Mbps"),
    MBPS_16(16_000_000, "16 Mbps"),
    MBPS_24(24_000_000, "24 Mbps"),
    MBPS_40(40_000_000, "40 Mbps")
}

@Immutable
data class ScreenRecorderUiState(
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val countdownSeconds: Int = 0,
    val elapsedSeconds: Long = 0L,
    val bookmarksSec: List<Long> = emptyList(),
    val lastSavedPath: String? = null,
    val lastSavedUri: String? = null,
    val lastSavedDisplayName: String? = null,
    val lastError: String? = null,
    val activeQualityLabel: String = RecorderQuality.HD_720P.label,
    val activeFps: Int = RecorderFps.FPS_30.fps,
    val activeCodecLabel: String = RecorderVideoCodec.H264.label,
    val activeOrientationLabel: String = RecorderOrientationLock.AUTO.label
) {
    fun formattedDuration(): String = ScreenRecorderProUtils.formatElapsed(elapsedSeconds)
}

// ---------------------------------------------------------------------------
// #7 Live Ping & Packet-Loss Graph + Private DNS Preset Hub
// ---------------------------------------------------------------------------

enum class PrivateDnsPreset(
    val id: String,
    val label: String,
    val hostname: String,
    val ipDisplay: String,
    val tagline: String
) {
    CLOUDFLARE(
        id = "cloudflare",
        label = "Cloudflare",
        hostname = "1dot1dot1dot1.cloudflare-dns.com",
        ipDisplay = "1.1.1.1",
        tagline = "Fastest gaming lookup"
    ),
    GOOGLE(
        id = "google",
        label = "Google DNS",
        hostname = "dns.google",
        ipDisplay = "8.8.8.8",
        tagline = "Global low-jitter routing"
    ),
    ADGUARD(
        id = "adguard",
        label = "AdGuard",
        hostname = "dns.adguard-dns.com",
        ipDisplay = "94.140.14.14",
        tagline = "Blocks ad/tracker domains"
    ),
    QUAD9(
        id = "quad9",
        label = "Quad9",
        hostname = "dns.quad9.net",
        ipDisplay = "9.9.9.9",
        tagline = "Security & malware shield"
    )
}

@Immutable
data class PingProbeSample(
    val pingMs: Int?, // null = timeout / packet lost
    val timestampMs: Long
)

@Immutable
data class LiveNetworkMonitorSnapshot(
    val samples: List<PingProbeSample> = emptyList(),
    val currentPingMs: Int? = null,
    val avgPingMs: Int = 0,
    val minPingMs: Int = 0,
    val maxPingMs: Int = 0,
    val jitterMs: Int = 0,
    val packetLossPercent: Int = 0,
    val qualityLabel: String = "IDLE",
    val isProbing: Boolean = false
)

object Update14NetworkAnalyzer {
    fun summarize(samples: List<PingProbeSample>, isProbing: Boolean): LiveNetworkMonitorSnapshot {
        if (samples.isEmpty()) {
            return LiveNetworkMonitorSnapshot(isProbing = isProbing, qualityLabel = if (isProbing) "PROBING" else "IDLE")
        }
        val valid = samples.mapNotNull { it.pingMs }
        val lossPct = (((samples.size - valid.size) * 100.0) / samples.size).roundToInt().coerceIn(0, 100)
        if (valid.isEmpty()) {
            return LiveNetworkMonitorSnapshot(
                samples = samples,
                currentPingMs = null,
                packetLossPercent = 100,
                qualityLabel = "OFFLINE / LOSS",
                isProbing = isProbing
            )
        }
        val avg = valid.average().roundToInt()
        val min = valid.minOrNull() ?: 0
        val max = valid.maxOrNull() ?: 0
        val diffs = valid.zipWithNext { a, b -> abs(b - a) }
        val jitter = if (diffs.isNotEmpty()) diffs.average().roundToInt() else 0
        val quality = when {
            lossPct >= 20 -> "LOSS ALERT"
            avg <= 45 && jitter <= 10 && lossPct == 0 -> "EXCELLENT"
            avg <= 85 && jitter <= 22 && lossPct <= 5 -> "GOOD"
            else -> "SPIKY"
        }
        return LiveNetworkMonitorSnapshot(
            samples = samples,
            currentPingMs = samples.lastOrNull()?.pingMs,
            avgPingMs = avg,
            minPingMs = min,
            maxPingMs = max,
            jitterMs = jitter,
            packetLossPercent = lossPct,
            qualityLabel = quality,
            isProbing = isProbing
        )
    }
}

// ---------------------------------------------------------------------------
// #8 Touch Sampling Rate (Hz) Meter & Gyro Calibration + Sensitivity Calculator
// ---------------------------------------------------------------------------

enum class SensitivityGamePreset(val label: String, val baseDefault: Int) {
    PUBGM("PUBG Mobile", 100),
    CODM("COD Mobile", 85),
    MLBB("MLBB", 70),
    FREE_FIRE("Free Fire", 92)
}

enum class SensitivityProfileTier(val label: String, val multiplier: Float) {
    LOW("Control (Low)", 0.80f),
    BALANCED("Balanced", 1.00f),
    HIGH("Aggressive", 1.22f),
    PRO("Esports Rush", 1.38f)
}

@Immutable
data class SensitivityEntry(
    val label: String,
    val value: Int
)

object Update14SensitivityCalculator {
    fun compute(
        game: SensitivityGamePreset,
        tier: SensitivityProfileTier,
        baseCamera: Int
    ): List<SensitivityEntry> {
        val base = (baseCamera.coerceIn(40, 200) * tier.multiplier).roundToInt()
        return when (game) {
            SensitivityGamePreset.PUBGM -> listOf(
                SensitivityEntry("TPP Camera", base.coerceIn(50, 300)),
                SensitivityEntry("Red Dot / Holo", (base * 0.56f).roundToInt().coerceIn(20, 300)),
                SensitivityEntry("2x Scope", (base * 0.36f).roundToInt().coerceIn(15, 250)),
                SensitivityEntry("3x Scope", (base * 0.25f).roundToInt().coerceIn(12, 200)),
                SensitivityEntry("4x Scope", (base * 0.19f).roundToInt().coerceIn(10, 180)),
                SensitivityEntry("Gyro Red Dot", (base * 2.85f).roundToInt().coerceIn(80, 400)),
                SensitivityEntry("Gyro 3x Scope", (base * 2.15f).roundToInt().coerceIn(60, 400))
            )
            SensitivityGamePreset.CODM -> listOf(
                SensitivityEntry("Standard Camera", base.coerceIn(30, 300)),
                SensitivityEntry("ADS Sensitivity", (base * 0.88f).roundToInt().coerceIn(25, 300)),
                SensitivityEntry("Red Dot / Tactical", (base * 0.92f).roundToInt().coerceIn(25, 300)),
                SensitivityEntry("Sniper Scope", (base * 0.42f).roundToInt().coerceIn(15, 200)),
                SensitivityEntry("Gyro Standard", (base * 1.45f).roundToInt().coerceIn(40, 300)),
                SensitivityEntry("Gyro ADS", (base * 1.15f).roundToInt().coerceIn(30, 300))
            )
            SensitivityGamePreset.MLBB -> listOf(
                SensitivityEntry("Camera Sensitivity", base.coerceIn(30, 100)),
                SensitivityEntry("Skill Aim Pan", (base * 0.92f).roundToInt().coerceIn(30, 100)),
                SensitivityEntry("Minimap Drag", (base * 1.08f).roundToInt().coerceIn(30, 100)),
                SensitivityEntry("Assisted Lock Speed", (base * 0.85f).roundToInt().coerceIn(25, 100))
            )
            SensitivityGamePreset.FREE_FIRE -> listOf(
                SensitivityEntry("General", base.coerceIn(50, 200)),
                SensitivityEntry("Red Dot", (base * 0.88f).roundToInt().coerceIn(40, 200)),
                SensitivityEntry("2x Scope", (base * 0.78f).roundToInt().coerceIn(35, 200)),
                SensitivityEntry("4x Scope", (base * 0.65f).roundToInt().coerceIn(30, 200)),
                SensitivityEntry("Sniper Scope", (base * 0.48f).roundToInt().coerceIn(20, 180)),
                SensitivityEntry("Free Look", (base * 0.70f).roundToInt().coerceIn(20, 200))
            )
        }
    }
}

@Immutable
data class TouchHzStats(
    val avgHz: Int = 0,
    val peakHz: Int = 0,
    val latencyMs: Float = 0f,
    val sampleCount: Int = 0,
    val recentHzBars: List<Int> = emptyList()
) {
    fun recordDeltaMs(deltaMs: Float): TouchHzStats {
        if (deltaMs !in 1.5f..250f) return this
        val hz = (1000f / deltaMs).roundToInt().coerceIn(1, 1000)
        val newCount = sampleCount + 1
        val newAvg = if (sampleCount == 0) hz else ((avgHz * 0.78f) + (hz * 0.22f)).roundToInt()
        val newPeak = max(peakHz, hz)
        val updatedBars = (recentHzBars + hz).takeLast(20)
        return TouchHzStats(
            avgHz = newAvg,
            peakHz = newPeak,
            latencyMs = deltaMs,
            sampleCount = newCount,
            recentHzBars = updatedBars
        )
    }
}

// ---------------------------------------------------------------------------
// #9 Game Visual Filter & Smart Night Eye Shield
// ---------------------------------------------------------------------------

enum class GameVisualFilterPreset(
    val label: String,
    val shortLabel: String,
    val description: String,
    val baseHex: Long,
    val defaultOpacity: Float,
    val defaultWarmth: Float,
    val defaultDimmer: Float
) {
    OFF("Off", "Off", "Original game colors", 0x00000000L, 0f, 0f, 0f),
    NIGHT_VISION("Night Vision", "Night", "Cool emerald lift for dark scenes", 0xFF00E676L, 0.14f, 0.10f, 0.0f),
    ENEMY_CONTRAST("Enemy Contrast", "Contrast", "Crisp amber-red warmth for clarity", 0xFFFF7A24L, 0.14f, 0.35f, 0.0f),
    BLUE_LIGHT_SHIELD("Blue-Light Shield", "Eye Care", "Reduces eye strain at night", 0xFFFFB038L, 0.24f, 0.80f, 0.08f),
    BRIGHT_LIFT("FPS Bright Lift", "Bright", "Subtle cool daylight tone for fog", 0xFFE8F4FFL, 0.12f, 0.0f, 0.0f),
    CUSTOM("Custom Filter", "Custom", "Tune warmth, dimmer & opacity", 0xFFFFA040L, 0.18f, 0.40f, 0.05f);

    fun next(): GameVisualFilterPreset {
        val all = entries
        return all[(all.indexOf(this) + 1) % all.size]
    }
}

object Update14VisualFilterMath {
    private const val MAX_SAFE_ALPHA = 0.55f

    /**
     * Computes a non-blocking, touch-through tint layer color safely capped at 55% opacity
     * so users can never accidentally black out their screen during gameplay.
     */
    fun computeFilterColor(
        preset: GameVisualFilterPreset,
        warmth: Float,
        dimmer: Float,
        opacity: Float
    ): Color {
        if (preset == GameVisualFilterPreset.OFF) return Color.Transparent
        val safeWarmth = warmth.coerceIn(0f, 1f)
        val safeDimmer = dimmer.coerceIn(0f, 0.45f)
        val safeOpacity = opacity.coerceIn(0f, MAX_SAFE_ALPHA)

        val base = Color(preset.baseHex)
        val warmAmber = Color(0xFFFF9800L)
        val tinted = Color(
            red = base.red * (1f - safeWarmth * 0.45f) + warmAmber.red * (safeWarmth * 0.45f),
            green = base.green * (1f - safeWarmth * 0.45f) + warmAmber.green * (safeWarmth * 0.45f),
            blue = base.blue * (1f - safeWarmth * 0.45f) + warmAmber.blue * (safeWarmth * 0.45f),
            alpha = 1f
        )
        // Blend dimmer darkening directly into RGB without exceeding safe alpha
        val darkScale = 1f - (safeDimmer * 0.85f)
        val finalAlpha = (safeOpacity + safeDimmer * 0.35f).coerceIn(0f, MAX_SAFE_ALPHA)
        return Color(
            red = (tinted.red * darkScale).coerceIn(0f, 1f),
            green = (tinted.green * darkScale).coerceIn(0f, 1f),
            blue = (tinted.blue * darkScale).coerceIn(0f, 1f),
            alpha = finalAlpha
        )
    }
}
