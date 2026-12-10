package com.example.data

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

/**
 * #1 Per-Game Custom Engine Profile
 */
@Immutable
data class PerGameEngineProfile(
    val packageName: String,
    val cpuMode: CpuMode = CpuMode.ACCELERATION,
    val targetFps: Int = 120,
    val eqPreset: EqPreset = EqPreset.FPS_FOOTSTEPS,
    val reduceTouchLatency: Boolean = true,
    val wifiLowLatencyLock: Boolean = true,
    val oledThermalSaver: Boolean = false
) {
    companion object {
        fun decodeMap(jsonRaw: String): Map<String, PerGameEngineProfile> {
            if (jsonRaw.isBlank()) return emptyMap()
            return runCatching {
                val arr = JSONArray(jsonRaw)
                buildMap {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val pkg = obj.optString("pkg")
                        if (pkg.isBlank()) continue
                        put(
                            pkg,
                            PerGameEngineProfile(
                                packageName = pkg,
                                cpuMode = runCatching { CpuMode.valueOf(obj.optString("cpu")) }.getOrDefault(CpuMode.ACCELERATION),
                                targetFps = obj.optInt("fps", 120).coerceIn(60, 144),
                                eqPreset = runCatching { EqPreset.valueOf(obj.optString("eq")) }.getOrDefault(EqPreset.FPS_FOOTSTEPS),
                                reduceTouchLatency = obj.optBoolean("touch", true),
                                wifiLowLatencyLock = obj.optBoolean("wifi", true),
                                oledThermalSaver = obj.optBoolean("oled", false)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyMap())
        }

        fun encodeMap(profiles: Map<String, PerGameEngineProfile>): String {
            val arr = JSONArray()
            profiles.values.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("pkg", p.packageName)
                        put("cpu", p.cpuMode.name)
                        put("fps", p.targetFps)
                        put("eq", p.eqPreset.name)
                        put("touch", p.reduceTouchLatency)
                        put("wifi", p.wifiLowLatencyLock)
                        put("oled", p.oledThermalSaver)
                    }
                )
            }
            return arr.toString()
        }
    }
}

/**
 * #2 Gaming DNS Benchmark Entry
 */
@Immutable
data class DnsBenchmarkResult(
    val label: String,
    val ip: String,
    val latencyMs: Int?,
    val reachable: Boolean
)

/**
 * #3 Live Background Bandwidth Guard Report
 */
@Immutable
data class BandwidthSpikeReport(
    val rxKbPerSec: Int = 0,
    val txKbPerSec: Int = 0,
    val spikeDetected: Boolean = false,
    val statusLabel: String = "Network Quiet",
    val activeDataApps: List<String> = emptyList()
)

/**
 * #4 1% Low FPS & Micro-Stutter Jank Analyzer
 */
@Immutable
data class FrameStabilityMetrics(
    val avgFps: Int = 60,
    val onePercentLowFps: Int = 58,
    val p99FrameTimeMs: Float = 17.2f,
    val jankPercent: Float = 0.0f,
    val sampleCount: Int = 0,
    val bottleneckHint: String = "Butter Smooth"
)

/**
 * #5 Deep RAM Hog Inspector Item
 */
@Immutable
data class RamHogAppInfo(
    val packageName: String,
    val appName: String,
    val estimatedPssMb: Int,
    val importanceLabel: String,
    val isProtected: Boolean
)

/**
 * #6 Smart Thermal-Aware FPS & Charge-Heat Advice
 */
@Immutable
data class ChargeHeatAdvice(
    val isCharging: Boolean = false,
    val tempCelsius: Float = 32.5f,
    val headroomSeconds: Float? = null,
    val recommendedTargetFps: Int = 120,
    val severityLabel: String = "Thermal Clear",
    val actionHint: String = "Full frame rate headroom available."
)

/**
 * #9 Touch Polling Rate Measurement
 */
@Immutable
data class TouchRateMeasurement(
    val measuredHz: Int = 0,
    val peakHz: Int = 0,
    val avgDeltaMs: Float = 0f,
    val sampleCount: Int = 0
)

/**
 * #10 Shader Pre-Warm & ART Profile Report
 */
@Immutable
data class ShaderWarmupReport(
    val targetPackage: String? = null,
    val eglWarmedUp: Boolean = false,
    val compiledPrograms: Int = 0,
    val vulkanReady: Boolean = false,
    val artProfileStatus: String = "Standby",
    val durationMs: Long = 0L,
    val timestampLabel: String = "--:--:--"
)

@Immutable
data class HyperPerfUiState(
    val perGameProfiles: Map<String, PerGameEngineProfile> = emptyMap(),
    val wifiLockActive: Boolean = false,
    val wifiLockModeLabel: String = "Released",
    val dnsBenchmarks: List<DnsBenchmarkResult> = listOf(
        DnsBenchmarkResult("Cloudflare Gaming", "1.1.1.1", null, false),
        DnsBenchmarkResult("Google DNS", "8.8.8.8", null, false),
        DnsBenchmarkResult("Quad9 Security", "9.9.9.9", null, false),
        DnsBenchmarkResult("AdGuard Gaming", "94.140.14.14", null, false)
    ),
    val dnsBenchmarkRunning: Boolean = false,
    val bandwidthReport: BandwidthSpikeReport = BandwidthSpikeReport(),
    val frameStability: FrameStabilityMetrics = FrameStabilityMetrics(),
    val ramHogs: List<RamHogAppInfo> = emptyList(),
    val ramHogsScanning: Boolean = false,
    val chargeHeatAdvice: ChargeHeatAdvice = ChargeHeatAdvice(),
    val selfThrottleYieldActive: Boolean = false,
    val touchMeasurement: TouchRateMeasurement = TouchRateMeasurement(),
    val shaderReport: ShaderWarmupReport = ShaderWarmupReport(),
    val shaderWarming: Boolean = false,
    val refreshLockState: SystemRefreshLockState = SystemRefreshLockState()
)
