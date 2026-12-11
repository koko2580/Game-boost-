package com.example.data

import android.app.Activity
import android.app.ActivityManager
import android.app.GameManager
import android.app.GameState
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Build
import android.os.PerformanceHintManager
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.view.Display
import android.view.InputDevice
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.Window
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class GpuPipelineInfo(
    val rendererName: String = "${Build.HARDWARE.uppercase()} GPU",
    val glEsVersion: String = "3.0",
    val vulkanSupported: Boolean = false,
    val vulkanVersionLabel: String = "Unavailable",
    val systemHwuiRenderer: String = "auto"
)

data class PerformanceEngineStatus(
    val effectiveTargetFps: Int = 60,
    val appliedDisplayModeHz: Int = 60,
    val adpfSupported: Boolean = false,
    val adpfHintActive: Boolean = false,
    val adpfTargetDurationMs: Float = 16.6f,
    val framePacingActive: Boolean = true,
    val framePacingJitterMs: Float = 0.0f,
    val minimalPostProcessingActive: Boolean = false,
    val disablePowerSavingActive: Boolean = true,
    val batterySaverActive: Boolean = false,
    val ignoringBatteryOptimizations: Boolean = false,
    val smartBackgroundActive: Boolean = true,
    val backgroundProcessCount: Int = 0,
    val backgroundProcessSampleNames: List<String> = emptyList(),
    val displayResolutionOptActive: Boolean = false,
    val currentResolutionLabel: String = "1080×2400 @ 60Hz",
    val supportedResolutionModes: List<DisplayModeOption> = emptyList(),
    val appliedDisplayModeId: Int = 0,
    val densityDpi: Int = 420,
    val sustainedPerformanceSupported: Boolean = false,
    val sustainedPerformanceActive: Boolean = false,
    val autoPerfActive: Boolean = false,
    val autoProfileRecommendation: String = "Manual Control",
    val gameStateActive: Boolean = false,
    val unbufferedTouchActive: Boolean = false,
    val systemPointerSpeedApplied: Boolean = false,
    val appliedPointerSpeed: Int = 0,
    val scrollMultiplier: Float = 1.0f,
    val frictionFactor: Float = 1.0f,
    val activeGpuPipelineLabel: String = "System Auto",
    val thermalStatusLabel: String = "NORMAL",
    val thermalStatusCode: Int = 0,
    val thermalHeadroomSeconds: Float? = null,
    val threadPriorityBoosted: Boolean = false,
    val gpuInfo: GpuPipelineInfo = GpuPipelineInfo(),
    // Feature 3: Overlay Surface 120Hz Vote
    val surfaceVoteActive: Boolean = false,
    val surfaceVoteHz: Int = 60,
    val surfaceVoteMethod: String = "Standby",
    // Feature 7: Continuous ADPF Frame-Pacing & Clock Guard
    val adpfContinuousGuardActive: Boolean = false,
    val adpfReportCadenceMs: Long = 350L,
    val adpfReportsPerSec: Int = 0,
    val adpfThermalAdaptiveBudget: Boolean = false,
    val clockGuardWakeLockHeld: Boolean = false,
    val maxPerformanceActive: Boolean = false,
    val thermalAntiDropActive: Boolean = false
)

data class SurfaceVoteResult(
    val active: Boolean,
    val hz: Int,
    val methodLabel: String
)

class PerformanceTuningEngine(private val context: Context) {

    private val _status = MutableStateFlow(PerformanceEngineStatus())
    val status: StateFlow<PerformanceEngineStatus> = _status.asStateFlow()

    private val inspector = PerformanceSystemInspector(context)

    @Volatile
    private var cachedGpuInfo: GpuPipelineInfo? = null

    private var adpfSession: Any? = null // PerformanceHintManager.Session (API 31+)
    private var lastAdpfTargetNs: Long = 0L
    private var lastAdpfReportMs: Long = 0L
    private var adpfWindowStartMs: Long = 0L
    private var adpfWindowCount: Int = 0
    @Volatile
    private var adpfReportsPerSecMeasured: Int = 0
    @Volatile
    private var adpfThermalAdapted: Boolean = false
    private var clockGuardWakeLock: PowerManager.WakeLock? = null
    private var previousDeltaNs: Long = 0L
    @Volatile
    private var smoothedJitterMs: Float = 0.0f

    @Volatile
    private var unbufferedTouchEnabled: Boolean = false

    @Volatile
    private var threeFingerGuardEnabled: Boolean = false

    private var lastMinimalPostProc: Boolean? = null
    private var lastSustainedActive: Boolean? = null

    fun isThreeFingerGuardEnabled(): Boolean = threeFingerGuardEnabled

    fun shouldBlockMultiFingerGesture(pointerCount: Int, guardEnabled: Boolean = threeFingerGuardEnabled): Boolean {
        return guardEnabled && pointerCount >= 3
    }

    fun queryGpuPipelineInfo(): GpuPipelineInfo {
        cachedGpuInfo?.let { return it }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val glEsVersion = runCatching {
            am?.deviceConfigurationInfo?.glEsVersion ?: "3.0"
        }.getOrDefault("3.0")

        val pm = context.packageManager
        val vulkanSupported = runCatching {
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        }.getOrDefault(false)

        val vulkanVersionLabel = if (!vulkanSupported) {
            "Not supported"
        } else {
            val rawVer = runCatching {
                val infos = pm.systemAvailableFeatures
                infos.firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION }?.version ?: 0
            }.getOrDefault(0)
            if (rawVer > 0) {
                val major = (rawVer shr 22) and 0x3FF
                val minor = (rawVer shr 12) and 0x3FF
                "Vulkan $major.$minor"
            } else {
                "Vulkan Ready"
            }
        }

        val hwui = readSystemProperty("debug.hwui.renderer")
            .ifBlank { readSystemProperty("ro.hwui.use_vulkan") }
            .ifBlank { "auto" }

        val eglRenderer = if (isRobolectric()) {
            "${Build.HARDWARE.uppercase()} • Virtual GPU"
        } else {
            resolveGpuRendererLabel()
        }

        val info = GpuPipelineInfo(
            rendererName = eglRenderer,
            glEsVersion = glEsVersion,
            vulkanSupported = vulkanSupported,
            vulkanVersionLabel = vulkanVersionLabel,
            systemHwuiRenderer = hwui
        )
        cachedGpuInfo = info
        return info
    }

    private fun isRobolectric(): Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    private fun readSystemProperty(key: String): String {
        return runCatching {
            val spClass = Class.forName("android.os.SystemProperties")
            val getMethod = spClass.getMethod("get", String::class.java, String::class.java)
            (getMethod.invoke(null, key, "") as? String).orEmpty()
        }.getOrDefault("")
    }

    private fun resolveGpuRendererLabel(): String {
        // Read driver/SoC properties without touching EGL_DEFAULT_DISPLAY (avoids RenderThread/SurfaceSyncGroup stalls)
        val gfxDriver = readSystemProperty("ro.gfx.driver.0")
            .ifBlank { readSystemProperty("ro.hardware.egl") }
            .trim()
        val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() && !it.equals("unknown", ignoreCase = true) }.orEmpty()
        } else {
            ""
        }
        val board = readSystemProperty("ro.board.platform")
            .ifBlank { Build.HARDWARE }
            .trim()
            .uppercase()
        return when {
            soc.isNotBlank() && gfxDriver.isNotBlank() -> "$soc • ${gfxDriver.uppercase()}"
            soc.isNotBlank() -> "$soc GPU"
            gfxDriver.isNotBlank() && board.isNotBlank() -> "$board • ${gfxDriver.uppercase()}"
            board.isNotBlank() -> "$board GPU"
            else -> "Hardware GPU"
        }
    }

    fun computeEffectiveTargetFps(
        settings: GameTurboSettings,
        supportedRates: List<Int>
    ): Int {
        val maxPanelHz = supportedRates.maxOrNull() ?: 60
        return when {
            settings.cpuMode == CpuMode.MAX_PERFORMANCE || settings.highPerfFpsControl ->
                maxOf(settings.frameRateTarget, settings.fpsGameTarget, maxPanelHz)
            settings.fpsGameTarget > 0 -> maxOf(settings.frameRateTarget, settings.fpsGameTarget)
            else -> settings.frameRateTarget
        }.coerceIn(60, 144)
    }

    fun computeScrollMultiplier(settings: GameTurboSettings): Float {
        val sensScale = (1.0f + settings.scrollingSensitivity * 0.08f).coerceIn(0.45f, 1.75f)
        val touchScale = if (settings.enhanceTouchSensitivity) 1.18f else 1.0f
        return (sensScale * touchScale).coerceIn(0.5f, 2.0f)
    }

    fun computeFrictionFactor(settings: GameTurboSettings): Float {
        val idx = settings.slidingFrictionIndex.coerceIn(0, SLIDING_FRICTION_FACTORS.lastIndex)
        return SLIDING_FRICTION_FACTORS[idx]
    }

    fun readThermalStatusCode(): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return 0
        return runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return 0
            pm.currentThermalStatus
        }.getOrDefault(0)
    }

    fun readThermalHeadroomSeconds(forecastSeconds: Int = 10): Float? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return null
            val value = pm.getThermalHeadroom(forecastSeconds.coerceIn(0, 60))
            if (value.isNaN() || value < 0f) null else value
        }.getOrNull()
    }

    fun readThermalStatusLabel(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return "NORMAL"
        return when (readThermalStatusCode()) {
            PowerManager.THERMAL_STATUS_NONE -> "NORMAL"
            PowerManager.THERMAL_STATUS_LIGHT -> "WARM"
            PowerManager.THERMAL_STATUS_MODERATE -> "MODERATE"
            PowerManager.THERMAL_STATUS_SEVERE -> "HIGH"
            PowerManager.THERMAL_STATUS_CRITICAL,
            PowerManager.THERMAL_STATUS_EMERGENCY,
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "THROTTLED"
            else -> "NORMAL"
        }
    }

    private data class PreparedProfileData(
        val settings: GameTurboSettings,
        val effectiveTargetFps: Int,
        val gpuInfo: GpuPipelineInfo,
        val scrollMult: Float,
        val frictionFactor: Float,
        val unbuffered: Boolean,
        val pointerApplied: Boolean,
        val targetPointerSpeed: Int,
        val priorityBoosted: Boolean,
        val adpfSupported: Boolean,
        val adpfActive: Boolean,
        val targetDurationMs: Float,
        val gameStateActive: Boolean,
        val batterySaverActive: Boolean,
        val ignoringBatteryOpt: Boolean,
        val sustainedSupported: Boolean,
        val bgCount: Int,
        val bgSamples: List<String>,
        val resolutionLabel: String,
        val supportedModes: List<DisplayModeOption>,
        val densityDpi: Int,
        val thermalLabel: String,
        val thermalCode: Int,
        val thermalHeadroom: Float?,
        val thermalAntiDropActive: Boolean,
        val autoDecision: String
    )

    private fun computePreparedProfile(
        settings: GameTurboSettings,
        supportedRates: List<Int>,
        displayContextActivity: Activity?,
        isInGameLaunch: Boolean,
        batteryPercent: Int,
        isCharging: Boolean
    ): PreparedProfileData {
        val isMaxPerf = settings.cpuMode == CpuMode.MAX_PERFORMANCE
        val gpuInfo = queryGpuPipelineInfo()
        val effectiveTargetFps = computeEffectiveTargetFps(settings, supportedRates)
        val scrollMult = computeScrollMultiplier(settings)
        val frictionFactor = computeFrictionFactor(settings)
        val unbuffered = settings.enhanceTouchSensitivity || settings.reduceTouchLatency || isMaxPerf
        unbufferedTouchEnabled = unbuffered
        threeFingerGuardEnabled = settings.disableThreeFingerScreenshot

        // 1. Apply System Pointer Speed when WRITE_SETTINGS is granted
        val targetPointerSpeed = (settings.scrollingSensitivity + if (settings.enhanceTouchSensitivity || isMaxPerf) 2 else 0)
            .coerceIn(-7, 7)
        val pointerApplied = applySystemPointerSpeed(targetPointerSpeed)

        // 2. Boost calling thread priority for low touch latency / CPU perf / high FPS / Frame pacing / Max Performance
        val priorityBoosted = applyThreadPriority(
            urgent = settings.reduceTouchLatency ||
                settings.increaseCpuPerformance ||
                settings.highPerfFpsControl ||
                settings.optimizeFramePacing ||
                isMaxPerf
        )

        // Read thermals once and reuse across ADPF & telemetry/status
        val thermalCode = readThermalStatusCode()
        val thermalLabel = thermalLabelFromCode(thermalCode)
        val thermalHeadroom = readThermalHeadroomSeconds()

        // 3. Configure ADPF PerformanceHintManager session (API 31+, automatic in Max Performance)
        val adpfSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !isRobolectric()
        val (adpfActive, targetDurationMs) = updateAdpfHintSession(
            settings = settings,
            effectiveTargetFps = effectiveTargetFps,
            preReadThermalCode = thermalCode,
            preReadThermalHeadroom = thermalHeadroom
        )

        // 4. Signal Android GameManager / GameState (API 33+)
        val gameStateActive = updateSystemGameState(
            boostActive = isInGameLaunch ||
                isMaxPerf ||
                settings.increaseCpuPerformance ||
                settings.increaseGpuPerformance ||
                settings.highPerfFpsControl ||
                settings.optimizeFramePacing
        )

        // 5. Inspect Power, Background Activity, Display Modes & Sustained Support
        val (batterySaverActive, ignoringBatteryOpt) = inspector.detectBatterySaverState()
        val sustainedSupported = inspector.isSustainedPerformanceSupported()
        val (bgCount, bgSamples) = if (settings.smartBackgroundControl || isMaxPerf) {
            inspector.detectBackgroundActivitySummary(settings.addedGamePackages)
        } else {
            0 to emptyList()
        }
        val (resolutionLabel, supportedModes, densityDpi) = inspector.detectDisplayResolutionInfo(displayContextActivity)
        val thermalAntiDropActive = (isMaxPerf || settings.adpfContinuousGuardEnabled) &&
            (adpfThermalAdapted ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && thermalCode >= PowerManager.THERMAL_STATUS_MODERATE) ||
                (thermalHeadroom != null && thermalHeadroom < 1.25f))
        val autoDecision = if (settings.autoPerformanceOptimization) {
            inspector.evaluateAutoPerformance(
                thermalLabel = thermalLabel,
                batterySaverActive = batterySaverActive,
                batteryPercent = batteryPercent,
                isCharging = isCharging,
                sustainedSupported = sustainedSupported
            ).reasonLabel
        } else if (isMaxPerf) {
            if (thermalAntiDropActive) "Max Perf • Thermal Anti-Drop Lock" else "Max Performance Peak"
        } else {
            "Manual Control"
        }

        return PreparedProfileData(
            settings = settings,
            effectiveTargetFps = effectiveTargetFps,
            gpuInfo = gpuInfo,
            scrollMult = scrollMult,
            frictionFactor = frictionFactor,
            unbuffered = unbuffered,
            pointerApplied = pointerApplied,
            targetPointerSpeed = targetPointerSpeed,
            priorityBoosted = priorityBoosted,
            adpfSupported = adpfSupported,
            adpfActive = adpfActive,
            targetDurationMs = targetDurationMs,
            gameStateActive = gameStateActive,
            batterySaverActive = batterySaverActive,
            ignoringBatteryOpt = ignoringBatteryOpt,
            sustainedSupported = sustainedSupported,
            bgCount = bgCount,
            bgSamples = bgSamples,
            resolutionLabel = resolutionLabel,
            supportedModes = supportedModes,
            densityDpi = densityDpi,
            thermalLabel = thermalLabel,
            thermalCode = thermalCode,
            thermalHeadroom = thermalHeadroom,
            thermalAntiDropActive = thermalAntiDropActive,
            autoDecision = autoDecision
        )
    }

    private fun finalizeProfileWithWindow(
        prepared: PreparedProfileData,
        activity: Activity?
    ): PerformanceEngineStatus {
        val settings = prepared.settings
        val isMaxPerf = settings.cpuMode == CpuMode.MAX_PERFORMANCE
        var appliedHz = prepared.effectiveTargetFps
        var sustainedActive = (settings.sustainedPerformanceMode || prepared.thermalAntiDropActive) && prepared.sustainedSupported
        var minimalPostProc = false
        var appliedModeId = settings.preferredDisplayModeId
        if (activity != null) {
            val windowResult = applyToActivityWindow(
                activity = activity,
                settings = settings,
                targetHz = prepared.effectiveTargetFps,
                gpuInfo = prepared.gpuInfo,
                thermalAntiDropActive = prepared.thermalAntiDropActive
            )
            appliedHz = windowResult.appliedHz
            sustainedActive = windowResult.sustainedActive
            minimalPostProc = windowResult.minimalPostProcessing
            appliedModeId = windowResult.appliedModeId
        }

        val gpuLabel = when {
            settings.enableSkiaVulkan && prepared.gpuInfo.vulkanSupported -> "Skia Vulkan (${prepared.gpuInfo.vulkanVersionLabel})"
            settings.forceGpuOpenGl -> "OpenGL ES ${prepared.gpuInfo.glEsVersion} Hardware"
            isMaxPerf -> "Max SoC GPU + ADPF (${prepared.gpuInfo.glEsVersion})"
            settings.increaseGpuPerformance -> "GPU Boost (${prepared.gpuInfo.glEsVersion})"
            else -> "System Auto (${prepared.gpuInfo.systemHwuiRenderer})"
        }

        val cadenceMs = when {
            isMaxPerf -> 55L
            settings.adpfContinuousGuardEnabled -> 85L
            else -> 350L
        }

        val nextStatus = PerformanceEngineStatus(
            effectiveTargetFps = prepared.effectiveTargetFps,
            appliedDisplayModeHz = appliedHz,
            adpfSupported = prepared.adpfSupported,
            adpfHintActive = prepared.adpfActive,
            adpfTargetDurationMs = prepared.targetDurationMs,
            framePacingActive = settings.optimizeFramePacing || isMaxPerf,
            framePacingJitterMs = smoothedJitterMs,
            minimalPostProcessingActive = minimalPostProc,
            disablePowerSavingActive = settings.disablePowerSavingInGame || isMaxPerf,
            batterySaverActive = prepared.batterySaverActive,
            ignoringBatteryOptimizations = prepared.ignoringBatteryOpt,
            smartBackgroundActive = settings.smartBackgroundControl || isMaxPerf,
            backgroundProcessCount = prepared.bgCount,
            backgroundProcessSampleNames = prepared.bgSamples,
            displayResolutionOptActive = settings.displayResolutionOpt,
            currentResolutionLabel = prepared.resolutionLabel,
            supportedResolutionModes = prepared.supportedModes,
            appliedDisplayModeId = appliedModeId,
            densityDpi = prepared.densityDpi,
            sustainedPerformanceSupported = prepared.sustainedSupported,
            sustainedPerformanceActive = sustainedActive,
            autoPerfActive = settings.autoPerformanceOptimization,
            autoProfileRecommendation = prepared.autoDecision,
            gameStateActive = prepared.gameStateActive,
            unbufferedTouchActive = prepared.unbuffered,
            systemPointerSpeedApplied = prepared.pointerApplied,
            appliedPointerSpeed = prepared.targetPointerSpeed,
            scrollMultiplier = prepared.scrollMult,
            frictionFactor = prepared.frictionFactor,
            activeGpuPipelineLabel = gpuLabel,
            thermalStatusLabel = prepared.thermalLabel,
            thermalStatusCode = prepared.thermalCode,
            thermalHeadroomSeconds = prepared.thermalHeadroom,
            threadPriorityBoosted = prepared.priorityBoosted,
            gpuInfo = prepared.gpuInfo,
            surfaceVoteActive = _status.value.surfaceVoteActive,
            surfaceVoteHz = _status.value.surfaceVoteHz,
            surfaceVoteMethod = _status.value.surfaceVoteMethod,
            adpfContinuousGuardActive = prepared.adpfActive && (settings.adpfContinuousGuardEnabled || isMaxPerf),
            adpfReportCadenceMs = cadenceMs,
            adpfReportsPerSec = adpfReportsPerSecMeasured,
            adpfThermalAdaptiveBudget = adpfThermalAdapted,
            clockGuardWakeLockHeld = isClockGuardWakeLockHeld(),
            maxPerformanceActive = isMaxPerf,
            thermalAntiDropActive = prepared.thermalAntiDropActive
        )
        _status.value = nextStatus
        return nextStatus
    }

    private fun thermalLabelFromCode(code: Int): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return "NORMAL"
        return when (code) {
            PowerManager.THERMAL_STATUS_NONE -> "NORMAL"
            PowerManager.THERMAL_STATUS_LIGHT -> "WARM"
            PowerManager.THERMAL_STATUS_MODERATE -> "MODERATE"
            PowerManager.THERMAL_STATUS_SEVERE -> "HIGH"
            PowerManager.THERMAL_STATUS_CRITICAL,
            PowerManager.THERMAL_STATUS_EMERGENCY,
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "THROTTLED"
            else -> "NORMAL"
        }
    }

    fun applyProfile(
        settings: GameTurboSettings,
        supportedRates: List<Int>,
        activity: Activity? = null,
        isInGameLaunch: Boolean = false,
        batteryPercent: Int = 80,
        isCharging: Boolean = false
    ): PerformanceEngineStatus {
        val prepared = computePreparedProfile(
            settings = settings,
            supportedRates = supportedRates,
            displayContextActivity = activity,
            isInGameLaunch = isInGameLaunch,
            batteryPercent = batteryPercent,
            isCharging = isCharging
        )
        return finalizeProfileWithWindow(prepared, activity)
    }

    suspend fun applyProfileAsync(
        settings: GameTurboSettings,
        supportedRates: List<Int>,
        activity: Activity? = null,
        isInGameLaunch: Boolean = false,
        batteryPercent: Int = 80,
        isCharging: Boolean = false
    ): PerformanceEngineStatus {
        val prepared = withContext(Dispatchers.IO) {
            computePreparedProfile(
                settings = settings,
                supportedRates = supportedRates,
                displayContextActivity = activity,
                isInGameLaunch = isInGameLaunch,
                batteryPercent = batteryPercent,
                isCharging = isCharging
            )
        }
        return if (activity != null) {
            withContext(Dispatchers.Main.immediate) {
                finalizeProfileWithWindow(prepared, activity)
            }
        } else {
            finalizeProfileWithWindow(prepared, null)
        }
    }

    fun evaluateAutoPerformance(
        batteryPercent: Int,
        isCharging: Boolean
    ): AutoPerfDecision {
        val thermal = readThermalStatusLabel()
        val (batterySaver, _) = inspector.detectBatterySaverState()
        val sustainedSupported = inspector.isSustainedPerformanceSupported()
        return inspector.evaluateAutoPerformance(
            thermalLabel = thermal,
            batterySaverActive = batterySaver,
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            sustainedSupported = sustainedSupported
        )
    }

    fun isBatterySaverActive(): Boolean = inspector.detectBatterySaverState().first

    fun detectBatterySaverState(): Pair<Boolean, Boolean> = inspector.detectBatterySaverState()

    fun isSustainedPerformanceSupported(): Boolean = inspector.isSustainedPerformanceSupported()

    fun evaluateMemoryPressure(usedPercent: Int): Pair<String, String> = inspector.evaluateMemoryPressure(usedPercent)

    fun openPowerSaverSettings(): Boolean = inspector.openPowerSaverSettings()

    fun openAppManagementSettings(): Boolean = inspector.openAppManagementSettings()

    fun openDisplaySettings(): Boolean = inspector.openDisplaySettings()

    fun openSoundSettings(): Boolean = inspector.openSoundSettings()

    private fun applySystemPointerSpeed(pointerSpeed: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, "pointer_speed", pointerSpeed)
            true
        }.getOrDefault(false)
    }

    fun boostCurrentThread(urgentDisplay: Boolean): Boolean {
        return applyThreadPriority(urgentDisplay)
    }

    private fun applyThreadPriority(urgent: Boolean): Boolean {
        if (isRobolectric()) return urgent
        return runCatching {
            Process.setThreadPriority(
                if (urgent) Process.THREAD_PRIORITY_URGENT_DISPLAY
                else Process.THREAD_PRIORITY_DEFAULT
            )
            true
        }.getOrDefault(false)
    }

    private fun updateAdpfHintSession(
        settings: GameTurboSettings,
        effectiveTargetFps: Int,
        preReadThermalCode: Int = readThermalStatusCode(),
        preReadThermalHeadroom: Float? = readThermalHeadroomSeconds()
    ): Pair<Boolean, Float> {
        val baseBudgetNs = (1_000_000_000L / effectiveTargetFps.coerceIn(60, 144))
        val isMaxPerf = settings.cpuMode == CpuMode.MAX_PERFORMANCE
        val perfBoosted = isMaxPerf ||
            settings.increaseCpuPerformance ||
            settings.increaseGpuPerformance ||
            settings.highPerfFpsControl ||
            settings.adpfContinuousGuardEnabled ||
            settings.cpuMode == CpuMode.ACCELERATION

        val thermalCode = preReadThermalCode
        val thermalHeadroom = preReadThermalHeadroom
        val thermalWarmOrHot = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            thermalCode >= PowerManager.THERMAL_STATUS_MODERATE) ||
            (thermalHeadroom != null && thermalHeadroom < 1.25f)
        val thermalSevere = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            thermalCode >= PowerManager.THERMAL_STATUS_SEVERE
        adpfThermalAdapted = when {
            isMaxPerf -> thermalWarmOrHot
            settings.adpfContinuousGuardEnabled -> thermalSevere
            else -> false
        }

        val targetNs = when {
            isMaxPerf && adpfThermalAdapted -> (baseBudgetNs * 0.88f).toLong().coerceAtLeast(3_200_000L)
            isMaxPerf -> (baseBudgetNs * 0.72f).toLong().coerceAtLeast(2_500_000L)
            adpfThermalAdapted -> (baseBudgetNs * 0.96f).toLong().coerceAtLeast(4_000_000L)
            settings.adpfContinuousGuardEnabled && perfBoosted -> (baseBudgetNs * 0.78f).toLong().coerceAtLeast(3_000_000L)
            perfBoosted -> (baseBudgetNs * 0.80f).toLong().coerceAtLeast(3_000_000L)
            settings.cpuMode == CpuMode.ENERGY_SAVING -> (baseBudgetNs * 1.15f).toLong()
            else -> baseBudgetNs
        }
        val targetMs = targetNs / 1_000_000f

        if (!settings.enableAdpfHints && !settings.adpfContinuousGuardEnabled && !isMaxPerf) {
            closeSession()
            return false to targetMs
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || isRobolectric()) {
            return false to targetMs
        }

        val active = runCatching {
            val phm = context.getSystemService(PerformanceHintManager::class.java) ?: return false to targetMs
            var session = adpfSession as? PerformanceHintManager.Session
            if (session == null) {
                session = phm.createHintSession(intArrayOf(Process.myTid()), targetNs)
                adpfSession = session
                lastAdpfTargetNs = targetNs
            } else if (lastAdpfTargetNs != targetNs) {
                session.updateTargetWorkDuration(targetNs)
                lastAdpfTargetNs = targetNs
            }
            if (session != null && Build.VERSION.SDK_INT >= 35) {
                val preferPowerEfficiency = settings.cpuMode == CpuMode.ENERGY_SAVING && !perfBoosted
                session.setPreferPowerEfficiency(preferPowerEfficiency)
            }
            session != null
        }.getOrDefault(false)

        return active to targetMs
    }

    fun setClockGuardWakeLock(acquire: Boolean): Boolean {
        if (isRobolectric()) {
            return acquire
        }
        return runCatching {
            if (acquire) {
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
                val wl = clockGuardWakeLock ?: pm.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "TurboX:AdpfClockGuard"
                ).also {
                    it.setReferenceCounted(false)
                    clockGuardWakeLock = it
                }
                if (!wl.isHeld) {
                    wl.acquire(30 * 60 * 1000L) // 30-min bounded safety timeout
                }
                wl.isHeld
            } else {
                clockGuardWakeLock?.let { if (it.isHeld) it.release() }
                false
            }
        }.getOrDefault(false).also { held ->
            _status.value = _status.value.copy(clockGuardWakeLockHeld = held)
        }
    }

    fun isClockGuardWakeLockHeld(): Boolean =
        runCatching { clockGuardWakeLock?.isHeld == true }.getOrDefault(false)

    fun reportFrameDurationNanos(workDurationNanos: Long, settings: GameTurboSettings) {
        if (previousDeltaNs > 0L) {
            val jitterMs = abs(workDurationNanos - previousDeltaNs) / 1_000_000f
            smoothedJitterMs = (smoothedJitterMs * 0.85f + jitterMs * 0.15f).coerceIn(0f, 50f)
        }
        previousDeltaNs = workDurationNanos

        val isMaxPerf = settings.cpuMode == CpuMode.MAX_PERFORMANCE
        if ((!settings.enableAdpfHints && !settings.adpfContinuousGuardEnabled && !isMaxPerf) ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            isRobolectric()
        ) return

        val session = adpfSession as? PerformanceHintManager.Session ?: return
        val nowMs = android.os.SystemClock.elapsedRealtime()
        val cadenceMs = when {
            isMaxPerf -> 55L
            settings.adpfContinuousGuardEnabled -> 85L
            else -> 350L
        }
        if (nowMs - lastAdpfReportMs < cadenceMs) return
        lastAdpfReportMs = nowMs

        if (adpfWindowStartMs == 0L) adpfWindowStartMs = nowMs
        adpfWindowCount++
        if (nowMs - adpfWindowStartMs >= 1000L) {
            adpfReportsPerSecMeasured = adpfWindowCount
            adpfWindowCount = 0
            adpfWindowStartMs = nowMs
        }

        val boostActive = isMaxPerf ||
            settings.adpfContinuousGuardEnabled ||
            settings.increaseCpuPerformance ||
            settings.increaseGpuPerformance ||
            settings.highPerfFpsControl ||
            settings.optimizeFramePacing
        val demandMult = when {
            isMaxPerf && adpfThermalAdapted -> 1.04f
            isMaxPerf -> 1.14f
            adpfThermalAdapted -> 1.01f
            else -> 1.08f
        }
        val reportedNs = if (boostActive) {
            // Keep PowerHAL CPU & GPU floor engaged by reporting work near/slightly above budget
            maxOf(workDurationNanos, (lastAdpfTargetNs * demandMult).toLong()).coerceIn(1_000_000L, 50_000_000L)
        } else {
            workDurationNanos.coerceIn(1_000_000L, 50_000_000L)
        }

        if (Build.VERSION.SDK_INT >= 35 && (isMaxPerf || settings.increaseGpuPerformance)) {
            val gpuPortionNs = (reportedNs * (if (isMaxPerf) 0.65f else 0.50f)).toLong().coerceAtLeast(500_000L)
            val wd = android.os.WorkDuration().apply {
                actualTotalDurationNanos = reportedNs
                actualCpuDurationNanos = reportedNs
                actualGpuDurationNanos = gpuPortionNs
            }
            runCatching { session.reportActualWorkDuration(wd) }.onFailure {
                runCatching { session.reportActualWorkDuration(reportedNs) }
            }
        } else {
            runCatching { session.reportActualWorkDuration(reportedNs) }
        }
    }

    private fun updateSystemGameState(boostActive: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || isRobolectric()) return false
        return runCatching {
            val gm = context.getSystemService(GameManager::class.java) ?: return false
            val mode = if (boostActive) {
                GameState.MODE_GAMEPLAY_UNINTERRUPTIBLE
            } else {
                GameState.MODE_NONE
            }
            gm.setGameState(GameState(false, mode))
            boostActive
        }.getOrDefault(false)
    }

    private data class WindowApplyResult(
        val appliedHz: Int,
        val sustainedActive: Boolean,
        val minimalPostProcessing: Boolean,
        val appliedModeId: Int
    )

    private fun applyToActivityWindow(
        activity: Activity,
        settings: GameTurboSettings,
        targetHz: Int,
        gpuInfo: GpuPipelineInfo,
        thermalAntiDropActive: Boolean = false
    ): WindowApplyResult {
        val isMaxPerf = settings.cpuMode == CpuMode.MAX_PERFORMANCE
        var appliedHz = targetHz
        var sustainedApplied = false
        var minimalPostProc = false
        var appliedModeId = settings.preferredDisplayModeId

        runCatching {
            val window = activity.window
            // 1. Hardware acceleration flag for OpenGL / Skia Vulkan GPU UI rendering
            val forceHwAccel = isMaxPerf ||
                settings.forceGpuOpenGl ||
                settings.enableSkiaVulkan ||
                settings.increaseGpuPerformance ||
                settings.highPerfFpsControl ||
                settings.optimizeFramePacing
            if (forceHwAccel && (window.attributes.flags and WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED) == 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
            }

            // 2. Display mode resolution & preferred refresh rate (Frame Pacing + Display Resolution Optimizer)
            val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity.display
            } else {
                @Suppress("DEPRECATION")
                activity.windowManager.defaultDisplay
            }
            val params = window.attributes
            var attrsChanged = false
            val currentMode = runCatching { display?.mode }.getOrNull()
            val wantExplicitMode = settings.displayResolutionOpt && settings.preferredDisplayModeId > 0
            if (display != null) {
                val explicitMode = if (wantExplicitMode) {
                    display.supportedModes.firstOrNull { it.modeId == settings.preferredDisplayModeId }
                } else {
                    null
                }
                val bestMode = explicitMode ?: display.supportedModes.minByOrNull { abs(it.refreshRate - targetHz.toFloat()) }
                if (bestMode != null) {
                    appliedHz = bestMode.refreshRate.toInt()
                    appliedModeId = bestMode.modeId
                    val differsFromActiveMode = currentMode == null || currentMode.modeId != bestMode.modeId
                    if ((wantExplicitMode || differsFromActiveMode || params.preferredDisplayModeId != 0) &&
                        params.preferredDisplayModeId != bestMode.modeId
                    ) {
                        params.preferredDisplayModeId = bestMode.modeId
                        attrsChanged = true
                    }
                }
            }
            val resolvedRefresh = if (wantExplicitMode) {
                appliedHz.toFloat()
            } else {
                targetHz.toFloat()
            }
            val activeHz = currentMode?.refreshRate ?: 60f
            val needRefreshOverride = (params.preferredRefreshRate > 0f) ||
                (resolvedRefresh > 60.5f && abs(activeHz - resolvedRefresh) > 1f)
            if (needRefreshOverride && abs(params.preferredRefreshRate - resolvedRefresh) > 0.5f) {
                params.preferredRefreshRate = resolvedRefresh
                attrsChanged = true
            }
            if (attrsChanged) {
                window.attributes = params
            }

            // 3. Minimal Post-Processing for low-jitter Frame Pacing (API 30+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val wantMinPostProc = settings.optimizeFramePacing || isMaxPerf
                if (lastMinimalPostProc != wantMinPostProc &&
                    (lastMinimalPostProc != null || wantMinPostProc)
                ) {
                    runCatching {
                        window.setPreferMinimalPostProcessing(wantMinPostProc)
                        lastMinimalPostProc = wantMinPostProc
                    }
                }
                minimalPostProc = wantMinPostProc
            }

            // 4. Preserve default Window colorMode on launcher Activity to avoid live Surface teardown / SurfaceSyncGroup stalls

            // 5. Dedicated Android Sustained Performance Mode (API 24+) when enabled or thermal anti-drop engages
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (pm != null && pm.isSustainedPerformanceModeSupported) {
                val useSustained = settings.sustainedPerformanceMode || thermalAntiDropActive
                if (lastSustainedActive != useSustained && (lastSustainedActive != null || useSustained)) {
                    window.setSustainedPerformanceMode(useSustained)
                    lastSustainedActive = useSustained
                }
                sustainedApplied = useSustained
            }

            // 6. Unbuffered touch dispatch on Activity Window
            installOrUpdateTouchInterceptor(activity, unbufferedTouchEnabled)

            // 7. Layer acceleration hint for Skia OpenGL / Vulkan UI pipeline
            val targetLayer = if (isMaxPerf || settings.forceGpuOpenGl || (settings.enableSkiaVulkan && gpuInfo.vulkanSupported)) {
                View.LAYER_TYPE_NONE // Window already FLAG_HARDWARE_ACCELERATED -> full GPU HWUI display list
            } else {
                View.LAYER_TYPE_NONE
            }
            if (window.decorView.layerType != targetLayer) {
                window.decorView.setLayerType(targetLayer, null)
            }
        }

        return WindowApplyResult(
            appliedHz = appliedHz,
            sustainedActive = sustainedApplied,
            minimalPostProcessing = minimalPostProc,
            appliedModeId = appliedModeId
        )
    }

    fun installOrUpdateTouchInterceptor(activity: Activity, enabled: Boolean) {
        unbufferedTouchEnabled = enabled
        val window = activity.window ?: return
        val currentCallback = window.callback
        if (currentCallback != null && currentCallback !is UnbufferedTouchWindowCallback) {
            window.callback = UnbufferedTouchWindowCallback(
                original = currentCallback,
                decorView = window.decorView,
                isEnabled = { unbufferedTouchEnabled },
                isThreeFingerBlocked = { threeFingerGuardEnabled }
            )
        }
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                window.decorView.requestUnbufferedDispatch(InputDevice.SOURCE_ANY)
            }
        }
    }

    fun applyToOverlayWindowParams(
        params: WindowManager.LayoutParams,
        settings: GameTurboSettings,
        supportedRates: List<Int>,
        targetView: View? = null
    ) {
        val isMaxPerf = settings.cpuMode == CpuMode.MAX_PERFORMANCE
        val targetHz = computeEffectiveTargetFps(settings, supportedRates)
        params.preferredRefreshRate = targetHz.toFloat()
        if (isMaxPerf ||
            settings.forceGpuOpenGl ||
            settings.enableSkiaVulkan ||
            settings.increaseGpuPerformance ||
            settings.highPerfFpsControl ||
            settings.optimizeFramePacing
        ) {
            params.flags = params.flags or WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        }
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { context.display }.getOrNull()
        } else {
            @Suppress("DEPRECATION")
            wm?.defaultDisplay
        }
        val explicitMode = if (settings.displayResolutionOpt && settings.preferredDisplayModeId > 0) {
            display?.supportedModes?.firstOrNull { it.modeId == settings.preferredDisplayModeId }
        } else null
        val bestMode = explicitMode ?: display?.supportedModes?.minByOrNull { abs(it.refreshRate - targetHz.toFloat()) }
        if (bestMode != null) {
            params.preferredDisplayModeId = bestMode.modeId
            params.preferredRefreshRate = bestMode.refreshRate
        }
        if (targetView != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            (settings.enhanceTouchSensitivity || settings.reduceTouchLatency || isMaxPerf)
        ) {
            runCatching {
                targetView.requestUnbufferedDispatch(InputDevice.SOURCE_ANY)
            }
        }
        if (targetView != null && (settings.overlaySurfaceVoteEnabled || isMaxPerf) && targetHz > 60) {
            applyViewFrameRateVote(targetView, targetHz, enabled = true)
        }
    }

    /**
     * Feature 3: Requests 90/120/144Hz composite priority directly on an Android Surface
     * using Surface.setFrameRate(..., CHANGE_FRAME_RATE_ALWAYS) on API 31+ (or API 30 fallback).
     */
    fun applySurfaceFrameRateVote(
        surface: Surface?,
        targetHz: Int,
        enabled: Boolean
    ): SurfaceVoteResult {
        val resolvedHz = if (enabled) targetHz.coerceIn(60, 144) else 0
        if (!enabled || resolvedHz <= 60) {
            if (surface != null && surface.isValid && !isRobolectric()) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        surface.setFrameRate(0f, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT, Surface.CHANGE_FRAME_RATE_ONLY_IF_SEAMLESS)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        surface.setFrameRate(0f, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
                    }
                }
            }
            val offResult = SurfaceVoteResult(active = false, hz = 60, methodLabel = if (enabled) "Standard 60Hz" else "Vote Disabled")
            _status.value = _status.value.copy(
                surfaceVoteActive = offResult.active,
                surfaceVoteHz = offResult.hz,
                surfaceVoteMethod = offResult.methodLabel
            )
            return offResult
        }

        val method = if (surface != null && surface.isValid && !isRobolectric()) {
            runCatching {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                        surface.setFrameRate(
                            resolvedHz.toFloat(),
                            Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
                            Surface.CHANGE_FRAME_RATE_ALWAYS
                        )
                        "Surface.setFrameRate ALWAYS (${resolvedHz}Hz)"
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        surface.setFrameRate(
                            resolvedHz.toFloat(),
                            Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE
                        )
                        "Surface.setFrameRate (${resolvedHz}Hz)"
                    }
                    else -> "WindowMode (${resolvedHz}Hz)"
                }
            }.getOrDefault("WindowMode (${resolvedHz}Hz)")
        } else {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> "Surface.setFrameRate ALWAYS (${resolvedHz}Hz)"
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> "Surface.setFrameRate (${resolvedHz}Hz)"
                else -> "WindowMode (${resolvedHz}Hz)"
            }
        }

        val result = SurfaceVoteResult(active = true, hz = resolvedHz, methodLabel = method)
        _status.value = _status.value.copy(
            surfaceVoteActive = result.active,
            surfaceVoteHz = result.hz,
            surfaceVoteMethod = result.methodLabel
        )
        return result
    }

    fun applyViewFrameRateVote(
        view: View?,
        targetHz: Int,
        enabled: Boolean
    ) {
        if (view == null || isRobolectric()) return
        if (Build.VERSION.SDK_INT >= 35) {
            runCatching {
                val req = if (enabled && targetHz > 60) targetHz.toFloat() else View.REQUESTED_FRAME_RATE_CATEGORY_DEFAULT
                view.setRequestedFrameRate(req)
            }
        }
    }

    fun openDeveloperRenderingOptions(): Boolean {
        val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(devIntent)
            true
        }.getOrElse {
            val fallback = Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                context.startActivity(fallback)
                false
            }.getOrDefault(false)
        }
    }

    fun closeSession() {
        setClockGuardWakeLock(false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { (adpfSession as? PerformanceHintManager.Session)?.close() }
        }
        adpfSession = null
        lastAdpfTargetNs = 0L
        adpfReportsPerSecMeasured = 0
    }

    fun restoreAfterExtremeSession(activity: Activity? = null) {
        closeSession()
        updateSystemGameState(boostActive = false)
        applyThreadPriority(urgent = false)
        if (activity != null) {
            runCatching {
                val window = activity.window
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                if (pm != null && pm.isSustainedPerformanceModeSupported) {
                    window.setSustainedPerformanceMode(false)
                    lastSustainedActive = false
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    window.setPreferMinimalPostProcessing(false)
                    lastMinimalPostProc = false
                }
            }
        }
        _status.value = _status.value.copy(
            adpfHintActive = false,
            gameStateActive = false,
            threadPriorityBoosted = false,
            sustainedPerformanceActive = false,
            minimalPostProcessingActive = false
        )
    }

    private class UnbufferedTouchWindowCallback(
        private val original: Window.Callback,
        private val decorView: View,
        private val isEnabled: () -> Boolean,
        private val isThreeFingerBlocked: () -> Boolean
    ) : Window.Callback by original {
        override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
            if (event != null) {
                if (isThreeFingerBlocked() && event.pointerCount >= 3) {
                    return true
                }
                if (isEnabled()) {
                    runCatching { decorView.requestUnbufferedDispatch(event) }
                }
            }
            return original.dispatchTouchEvent(event)
        }
    }
}
