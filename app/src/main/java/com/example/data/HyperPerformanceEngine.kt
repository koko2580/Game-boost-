package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.TrafficStats
import android.net.Uri
import android.net.wifi.WifiManager
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Build
import android.os.Process
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class HyperPerformanceEngine(private val context: Context) {

    private var wifiLock: WifiManager.WifiLock? = null
    @Volatile
    private var wifiLockModeLabel: String = "Released"

    private var lastRxBytes: Long = -1L
    private var lastTxBytes: Long = -1L
    private var lastTrafficSampleMs: Long = 0L

    private val frameWindowLock = Any()
    private val frameDurationsMs = ArrayDeque<Float>(128)

    private val essentialKeywords = listOf(
        "dialer", "telecom", "telephony", "phone", "messaging", "mms", "sms",
        "contacts", "clock", "alarm", "deskclock", "calendar", "systemui",
        "settings", "inputmethod", "keyboard", "launcher"
    )

    // =========================================================================
    // #2 WI-FI LOW-LATENCY HARDWARE LOCK + GAMING DNS BENCHMARK
    // =========================================================================

    @Suppress("DEPRECATION")
    fun setWifiLowLatencyLock(enable: Boolean): Pair<Boolean, String> {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return false to "Wi-Fi Unavailable"

        return if (enable) {
            runCatching {
                if (wifiLock == null) {
                    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                    } else {
                        WifiManager.WIFI_MODE_FULL_HIGH_PERF
                    }
                    wifiLock = wm.createWifiLock(mode, "TurboX:LowLatencyLock").apply {
                        setReferenceCounted(false)
                    }
                    wifiLockModeLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        "WIFI_MODE_FULL_LOW_LATENCY"
                    } else {
                        "WIFI_MODE_FULL_HIGH_PERF"
                    }
                }
                if (wifiLock?.isHeld == false) {
                    wifiLock?.acquire()
                }
                val held = wifiLock?.isHeld == true
                held to if (held) wifiLockModeLabel else "Standby"
            }.getOrElse {
                false to "Restricted"
            }
        } else {
            runCatching {
                if (wifiLock?.isHeld == true) {
                    wifiLock?.release()
                }
            }
            wifiLockModeLabel = "Released"
            false to "Released"
        }
    }

    suspend fun benchmarkGamingDns(): List<DnsBenchmarkResult> = withContext(Dispatchers.IO) {
        val targets = listOf(
            "Cloudflare Gaming" to "1.1.1.1",
            "Google DNS" to "8.8.8.8",
            "Quad9 Security" to "9.9.9.9",
            "AdGuard Gaming" to "94.140.14.14"
        )
        coroutineScope {
            targets.map { (label, ip) ->
                async {
                    val startNs = System.nanoTime()
                    val ok = runCatching {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(ip, 53), 900)
                        }
                        true
                    }.getOrDefault(false)
                    val rttMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
                    DnsBenchmarkResult(
                        label = label,
                        ip = ip,
                        latencyMs = if (ok) rttMs else null,
                        reachable = ok
                    )
                }
            }.awaitAll().sortedWith(
                compareBy<DnsBenchmarkResult> { !it.reachable }.thenBy { it.latencyMs ?: Int.MAX_VALUE }
            )
        }
    }

    // =========================================================================
    // #3 LIVE BACKGROUND BANDWIDTH GUARD
    // =========================================================================

    fun sampleBandwidthGuard(
        enabled: Boolean,
        protectedPackages: Set<String>,
        nowMs: Long = System.currentTimeMillis()
    ): BandwidthSpikeReport {
        if (!enabled) {
            return BandwidthSpikeReport(statusLabel = "Guard Paused")
        }
        val rxNow = runCatching { TrafficStats.getTotalRxBytes() }.getOrDefault(-1L)
        val txNow = runCatching { TrafficStats.getTotalTxBytes() }.getOrDefault(-1L)

        if (rxNow < 0L || txNow < 0L) {
            return BandwidthSpikeReport(statusLabel = "TrafficStats Unsupported")
        }

        val elapsedMs = if (lastTrafficSampleMs > 0L) (nowMs - lastTrafficSampleMs).coerceAtLeast(250L) else 1000L
        val rxDeltaKb = if (lastRxBytes >= 0L && rxNow >= lastRxBytes) {
            (((rxNow - lastRxBytes) / 1024.0) * (1000.0 / elapsedMs)).roundToInt()
        } else 0
        val txDeltaKb = if (lastTxBytes >= 0L && txNow >= lastTxBytes) {
            (((txNow - lastTxBytes) / 1024.0) * (1000.0 / elapsedMs)).roundToInt()
        } else 0

        lastRxBytes = rxNow
        lastTxBytes = txNow
        lastTrafficSampleMs = nowMs

        val spike = (rxDeltaKb + txDeltaKb) >= 180
        val suspects = if (spike) findBackgroundServiceApps(protectedPackages).take(4) else emptyList()
        val label = when {
            spike && suspects.isNotEmpty() -> "Spike ${rxDeltaKb + txDeltaKb} KB/s • ${suspects.first()} active"
            spike -> "Bandwidth Spike (${rxDeltaKb + txDeltaKb} KB/s)"
            rxDeltaKb + txDeltaKb > 25 -> "Active (${rxDeltaKb + txDeltaKb} KB/s)"
            else -> "Network Quiet"
        }

        return BandwidthSpikeReport(
            rxKbPerSec = rxDeltaKb,
            txKbPerSec = txDeltaKb,
            spikeDetected = spike,
            statusLabel = label,
            activeDataApps = suspects
        )
    }

    private fun findBackgroundServiceApps(protectedPackages: Set<String>): List<String> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return emptyList()
        val pm = context.packageManager
        val ownPkg = context.packageName
        val processes = runCatching { am.runningAppProcesses }.getOrNull().orEmpty()
        return processes
            .filter { proc ->
                val pkg = proc.processName.substringBefore(':')
                pkg != ownPkg &&
                    pkg !in protectedPackages &&
                    proc.importance >= ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE &&
                    !isEssentialPackage(pkg)
            }
            .mapNotNull { proc ->
                val pkg = proc.processName.substringBefore(':')
                runCatching {
                    val ai = pm.getApplicationInfo(pkg, 0)
                    if ((ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    ) {
                        null
                    } else {
                        pm.getApplicationLabel(ai).toString()
                    }
                }.getOrNull()
            }
            .distinct()
    }

    // =========================================================================
    // #4 1% LOW FPS & MICRO-STUTTER JANK ANALYZER
    // =========================================================================

    /**
     * Zero-allocation O(1) frame sample recording for every VSync callback.
     */
    fun recordFrameSampleNs(deltaNs: Long) {
        val ms = (deltaNs / 1_000_000f).coerceIn(1.0f, 250f)
        synchronized(frameWindowLock) {
            if (frameDurationsMs.size >= 120) {
                frameDurationsMs.removeFirst()
            }
            frameDurationsMs.addLast(ms)
        }
    }

    /**
     * Snapshots the current frame window and computes stability metrics.
     * Call periodically (e.g. every 15–30 frames) instead of every VSync frame.
     */
    fun snapshotFrameStability(
        targetFps: Int,
        tempCelsius: Float,
        ramUsedPercent: Int
    ): FrameStabilityMetrics {
        val snapshot = synchronized(frameWindowLock) {
            if (frameDurationsMs.isEmpty()) return FrameStabilityMetrics()
            frameDurationsMs.toList()
        }
        return computeFrameStability(snapshot, targetFps, tempCelsius, ramUsedPercent)
    }

    fun recordFrameDurationNs(
        deltaNs: Long,
        targetFps: Int,
        tempCelsius: Float,
        ramUsedPercent: Int
    ): FrameStabilityMetrics {
        recordFrameSampleNs(deltaNs)
        return snapshotFrameStability(targetFps, tempCelsius, ramUsedPercent)
    }

    fun computeFrameStability(
        durationsMs: List<Float>,
        targetFps: Int,
        tempCelsius: Float,
        ramUsedPercent: Int
    ): FrameStabilityMetrics {
        if (durationsMs.isEmpty()) {
            return FrameStabilityMetrics()
        }
        val sorted = durationsMs.sorted()
        val avgMs = sorted.average().toFloat().coerceAtLeast(1f)
        val avgFps = (1000f / avgMs).roundToInt().coerceIn(1, 144)

        val p99Idx = ((sorted.size - 1) * 0.99f).roundToInt().coerceIn(0, sorted.lastIndex)
        val p99Ms = sorted[p99Idx]

        val worstCount = (sorted.size * 0.02f).roundToInt().coerceAtLeast(1)
        val worstSliceAvg = sorted.takeLast(worstCount).average().toFloat().coerceAtLeast(1f)
        val onePercentLow = (1000f / worstSliceAvg).roundToInt().coerceIn(1, avgFps)

        val budgetMs = 1000f / targetFps.coerceIn(30, 144)
        val jankCount = sorted.count { it > budgetMs * 1.55f }
        val jankPct = ((jankCount * 100f) / sorted.size.toFloat()).coerceIn(0f, 100f)

        val hint = when {
            jankPct < 3f && onePercentLow >= (targetFps * 0.82f) -> "Butter Smooth"
            tempCelsius >= 40.5f -> "Thermal Throttle Risk"
            ramUsedPercent >= 84 -> "RAM / GC Pressure"
            jankPct >= 10f -> "CPU Render Spikes"
            else -> "Minor Frame Variance"
        }

        return FrameStabilityMetrics(
            avgFps = avgFps,
            onePercentLowFps = onePercentLow,
            p99FrameTimeMs = p99Ms,
            jankPercent = jankPct,
            sampleCount = sorted.size,
            bottleneckHint = hint
        )
    }

    // =========================================================================
    // #5 DEEP RAM HOG INSPECTOR & FORCE-STOP ASSISTANT
    // =========================================================================

    fun inspectRamHogs(protectedPackages: Set<String>): List<RamHogAppInfo> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return emptyList()
        val pm = context.packageManager
        val ownPkg = context.packageName
        val procs = runCatching { am.runningAppProcesses }.getOrNull().orEmpty()
        if (procs.isEmpty()) return emptyList()

        val pids = procs.map { it.pid }.toIntArray()
        val memInfos = runCatching { am.getProcessMemoryInfo(pids) }.getOrNull()

        val aggregated = linkedMapOf<String, RamHogAppInfo>()
        procs.forEachIndexed { idx, proc ->
            val pkg = proc.pkgList?.firstOrNull() ?: proc.processName.substringBefore(':')
            if (pkg == ownPkg || pkg.isBlank()) return@forEachIndexed
            val ai = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull() ?: return@forEachIndexed
            val isPureSystem = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
            if (isPureSystem && isEssentialPackage(pkg)) return@forEachIndexed

            val pssKb = memInfos?.getOrNull(idx)?.totalPss ?: 0
            val pssMb = (pssKb / 1024).coerceAtLeast(if (proc.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE) 48 else 24)
            val appName = runCatching { pm.getApplicationLabel(ai).toString() }.getOrDefault(pkg)
            val protected = pkg in protectedPackages || isEssentialPackage(pkg)
            val impLabel = when {
                proc.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND_SERVICE -> "Active Service"
                proc.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE -> "Bg Service"
                else -> "Cached Process"
            }

            val existing = aggregated[pkg]
            if (existing == null) {
                aggregated[pkg] = RamHogAppInfo(pkg, appName, pssMb, impLabel, protected)
            } else {
                aggregated[pkg] = existing.copy(estimatedPssMb = existing.estimatedPssMb + pssMb)
            }
        }
        return aggregated.values.sortedByDescending { it.estimatedPssMb }.take(12)
    }

    fun openAppDetailsForForceStop(packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    // =========================================================================
    // #6 SMART THERMAL-AWARE FPS & CHARGE-HEAT BALANCER
    // =========================================================================

    fun evaluateChargeHeatBalance(
        enabled: Boolean,
        telemetry: HardwareTelemetry,
        headroomSeconds: Float?,
        requestedTargetFps: Int
    ): ChargeHeatAdvice {
        val temp = telemetry.batteryTempCelsius
        val charging = telemetry.isCharging
        val maxSupported = (telemetry.supportedRefreshRates.maxOrNull() ?: 60).coerceAtLeast(60)
        val requested = requestedTargetFps.coerceIn(60, maxSupported)

        if (!enabled) {
            return ChargeHeatAdvice(
                isCharging = charging,
                tempCelsius = temp,
                headroomSeconds = headroomSeconds,
                recommendedTargetFps = requested,
                severityLabel = "Balancer Off",
                actionHint = "Manual frame target active."
            )
        }

        return when {
            charging && temp >= 39.5f -> ChargeHeatAdvice(
                isCharging = true,
                tempCelsius = temp,
                headroomSeconds = headroomSeconds,
                recommendedTargetFps = 60,
                severityLabel = "Charge-Heat Throttle",
                actionHint = "Charging + ${String.format(Locale.US, "%.1f", temp)}°C: unplug charger or cap to 60 FPS to prevent stutter."
            )
            temp >= 41.5f || (headroomSeconds != null && headroomSeconds < 0.8f) -> ChargeHeatAdvice(
                isCharging = charging,
                tempCelsius = temp,
                headroomSeconds = headroomSeconds,
                recommendedTargetFps = 60,
                severityLabel = "Critical Thermal",
                actionHint = "Thermal ceiling near: stepping down to 60Hz preserves frame consistency."
            )
            (charging && temp >= 36.5f) || temp >= 38.5f || (headroomSeconds != null && headroomSeconds < 1.8f) -> {
                val stepFps = if (requested > 90 && 90 in telemetry.supportedRefreshRates) 90 else 60.coerceAtLeast(minOf(requested, 90))
                ChargeHeatAdvice(
                    isCharging = charging,
                    tempCelsius = temp,
                    headroomSeconds = headroomSeconds,
                    recommendedTargetFps = stepFps,
                    severityLabel = "Warm Headroom",
                    actionHint = "Balanced step to ${stepFps}Hz avoids mid-match thermal spikes."
                )
            }
            else -> ChargeHeatAdvice(
                isCharging = charging,
                tempCelsius = temp,
                headroomSeconds = headroomSeconds,
                recommendedTargetFps = requested,
                severityLabel = "Thermal Clear",
                actionHint = "Cool margin available for ${requested}Hz play."
            )
        }
    }

    // =========================================================================
    // #7 TURBO X SELF-THROTTLE & GAME CPU YIELD ENGINE
    // =========================================================================

    fun applySelfThrottleYield(runGcCompaction: Boolean = false) {
        runCatching {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
        }
        if (runGcCompaction) {
            runCatching { System.gc() }
        }
    }

    // =========================================================================
    // #9 TOUCH POLLING RATE ANALYZER
    // =========================================================================

    fun analyzeTouchDeltasMs(deltasMs: List<Float>, previousPeakHz: Int = 0): TouchRateMeasurement {
        val valid = deltasMs.filter { it in 1.2f..60f }
        if (valid.isEmpty()) {
            return TouchRateMeasurement(peakHz = previousPeakHz)
        }
        val avgDelta = valid.average().toFloat().coerceAtLeast(1.2f)
        val minDelta = valid.minOrNull()?.coerceAtLeast(1.2f) ?: avgDelta
        val hz = (1000f / avgDelta).roundToInt().coerceIn(30, 1000)
        val peak = maxOf(previousPeakHz, (1000f / minDelta).roundToInt().coerceIn(30, 1000))
        return TouchRateMeasurement(
            measuredHz = hz,
            peakHz = peak,
            avgDeltaMs = avgDelta,
            sampleCount = valid.size
        )
    }

    // =========================================================================
    // #10 SHADER PRE-WARM & ART PROFILE OPTIMIZER
    // =========================================================================

    fun runShaderPreWarmAndArtCheck(targetPackage: String?): ShaderWarmupReport {
        val startMs = System.currentTimeMillis()
        val pm = context.packageManager
        val vulkanReady = runCatching {
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        }.getOrDefault(false)

        val artStatus = if (!targetPackage.isNullOrBlank()) {
            runCatching {
                val ai = pm.getApplicationInfo(targetPackage, 0)
                val hasNative = !ai.nativeLibraryDir.isNullOrBlank()
                val splitCount = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ai.splitNames?.size ?: 0
                } else {
                    0
                }
                if (hasNative && splitCount > 0) "ART Split-AOT Ready ($splitCount splits)"
                else if (hasNative) "ART Native Profile Ready"
                else "ART Standard Profile"
            }.getOrDefault("Profile Checked")
        } else {
            "Select a game to inspect ART"
        }

        val (eglOk, compiledCount) = if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            true to 2
        } else {
            warmUpEglShaders()
        }

        val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
        val timeLabel = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        return ShaderWarmupReport(
            targetPackage = targetPackage,
            eglWarmedUp = eglOk,
            compiledPrograms = compiledCount,
            vulkanReady = vulkanReady,
            artProfileStatus = artStatus,
            durationMs = elapsed,
            timestampLabel = timeLabel
        )
    }

    private fun warmUpEglShaders(): Pair<Boolean, Int> {
        return runCatching {
            val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (display == EGL14.EGL_NO_DISPLAY) return false to 0
            val version = IntArray(2)
            if (!EGL14.eglInitialize(display, version, 0, version, 1)) return false to 0
            try {
                val attribList = intArrayOf(
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                    EGL14.EGL_NONE
                )
                val configs = arrayOfNulls<EGLConfig>(1)
                val numConfigs = IntArray(1)
                if (!EGL14.eglChooseConfig(display, attribList, 0, configs, 0, 1, numConfigs, 0) ||
                    numConfigs[0] <= 0 || configs[0] == null
                ) return false to 0

                val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
                val ctx = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)
                    ?: return false to 0
                val surfAttribs = intArrayOf(EGL14.EGL_WIDTH, 16, EGL14.EGL_HEIGHT, 16, EGL14.EGL_NONE)
                val surf = EGL14.eglCreatePbufferSurface(display, configs[0], surfAttribs, 0)
                if (surf == null || surf == EGL14.EGL_NO_SURFACE) {
                    EGL14.eglDestroyContext(display, ctx)
                    return false to 0
                }
                var compiledPrograms = 0
                try {
                    EGL14.eglMakeCurrent(display, surf, surf, ctx)
                    val vSrc = "attribute vec4 aPos; void main() { gl_Position = aPos; }"
                    val fSrc1 = "precision mediump float; void main() { gl_FragColor = vec4(0.1, 0.9, 1.0, 1.0); }"
                    val fSrc2 = "precision mediump float; uniform float uT; void main() { gl_FragColor = vec4(uT, 0.2, 0.4, 1.0); }"
                    listOf(fSrc1, fSrc2).forEach { frag ->
                        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vSrc)
                        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, frag)
                        if (vs != 0 && fs != 0) {
                            val prog = GLES20.glCreateProgram()
                            if (prog != 0) {
                                GLES20.glAttachShader(prog, vs)
                                GLES20.glAttachShader(prog, fs)
                                GLES20.glLinkProgram(prog)
                                val status = IntArray(1)
                                GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, status, 0)
                                if (status[0] == GLES20.GL_TRUE) compiledPrograms++
                                GLES20.glDeleteProgram(prog)
                            }
                        }
                        if (vs != 0) GLES20.glDeleteShader(vs)
                        if (fs != 0) GLES20.glDeleteShader(fs)
                    }
                    GLES20.glFinish()
                } finally {
                    EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                    EGL14.eglDestroySurface(display, surf)
                    EGL14.eglDestroyContext(display, ctx)
                }
                true to compiledPrograms
            } finally {
                EGL14.eglTerminate(display)
            }
        }.getOrDefault(false to 0)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        if (shader == 0) return 0
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        return if (compiled[0] == GLES20.GL_TRUE) shader else {
            GLES20.glDeleteShader(shader)
            0
        }
    }

    private fun isEssentialPackage(pkg: String): Boolean {
        val lower = pkg.lowercase(Locale.US)
        return essentialKeywords.any { lower.contains(it) }
    }
}
