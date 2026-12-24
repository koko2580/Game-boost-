package com.example.extreme

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.CpuMode
import com.example.data.GameTurboPreferencesRepository
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerformanceEngine
import com.example.data.InstalledAppInfo
import com.example.data.PermissionStatus
import com.example.data.SystemHardwareController
import com.example.service.PerformanceSessionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

interface ExtremeSessionServiceBridge {
    val isServiceRunning: Boolean
    val isWakeLockHeld: Boolean
    fun startSessionService(gameName: String, gamePackage: String, acquireWakeLock: Boolean)
    fun stopSessionService()
}

class AndroidExtremeSessionServiceBridge(
    private val context: Context
) : ExtremeSessionServiceBridge {

    override val isServiceRunning: Boolean
        get() = PerformanceSessionService.isRunningFlow.value

    override val isWakeLockHeld: Boolean
        get() = PerformanceSessionService.wakeLockHeldFlow.value

    override fun startSessionService(
        gameName: String,
        gamePackage: String,
        acquireWakeLock: Boolean
    ) {
        val intent = PerformanceSessionService.createStartIntent(
            context = context,
            gameName = gameName,
            gamePackage = gamePackage,
            acquireWakeLock = acquireWakeLock
        )
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    override fun stopSessionService() {
        runCatching {
            context.stopService(Intent(context, PerformanceSessionService::class.java))
        }
        PerformanceSessionService.resetStateForCleanShutdown()
    }
}

sealed interface ActivationAttemptResult {
    data class Activated(val game: SelectedGameInfo) : ActivationAttemptResult
    data object NeedsWarningConfirmation : ActivationAttemptResult
    data class Blocked(val reason: String) : ActivationAttemptResult
}

class ExtremePerformanceManager(
    private val context: Context,
    private val repo: GameTurboPreferencesRepository,
    private val hardware: SystemHardwareController,
    val selectedGameManager: SelectedGameManager = SelectedGameManager(context, repo),
    val thermalManager: ThermalProtectionManager = ThermalProtectionManager(context),
    val backgroundOptimizer: BackgroundOptimizer = BackgroundOptimizer(context, hardware),
    val selectedGameMonitor: SelectedGameMonitor = SelectedGameMonitor(context),
    val performanceMonitor: GamePerformanceMonitor = GamePerformanceMonitor(
        context = context,
        hardware = hardware,
        backgroundOptimizer = backgroundOptimizer,
        thermalManager = thermalManager
    ),
    val unlockManager: RewardedAdUnlockManager = RewardedAdUnlockManager(repo),
    private val hyperPerfEngine: HyperPerformanceEngine = HyperPerformanceEngine(context),
    private val serviceBridge: ExtremeSessionServiceBridge = AndroidExtremeSessionServiceBridge(context)
) {
    private val _uiState = MutableStateFlow(ExtremeUiState())
    val uiState: StateFlow<ExtremeUiState> = _uiState.asStateFlow()

    @Volatile
    private var activeSessionGamePackage: String? = null

    @Volatile
    private var manualSessionActive: Boolean = false

    @Volatile
    private var hasActivatedAtLeastOnce: Boolean = false

    @Volatile
    private var thermalProtectionTripped: Boolean = false

    @Volatile
    private var lastClearedCacheKb: Long = 0L

    @Volatile
    private var lastRamFreedMb: Int = 0

    @Volatile
    private var lastTrimmedCount: Int = 0

    @Volatile
    private var wifiLockHeld: Boolean = false

    @Volatile
    private var wifiLockLabel: String = "Released"

    @Volatile
    private var shaderWarmedUp: Boolean = false

    @Volatile
    private var vulkanReady: Boolean = false

    @Volatile
    private var shaderReportSummary: String = "Standby"

    @Volatile
    private var sessionStartedAtMs: Long = 0L

    @Volatile
    private var peakTempCelsius: Float = 0f

    @Volatile
    private var thermalStepdownCount: Int = 0

    @Volatile
    private var currentAggressiveness: OptimizationAggressiveness = OptimizationAggressiveness.STOPPED

    val isSessionActive: Boolean
        get() = activeSessionGamePackage != null

    val activePackageName: String?
        get() = activeSessionGamePackage

    private fun buildPipelineSteps(
        preset: SuperPerfPreset,
        engineAdpfActive: Boolean
    ): List<PipelineStepStatus> {
        val active = isSessionActive
        return listOf(
            PipelineStepStatus(
                label = "Safe RAM Sweep",
                detail = if (lastRamFreedMb > 0 || lastTrimmedCount > 0) {
                    "+${lastRamFreedMb} MB • $lastTrimmedCount apps trimmed"
                } else if (active) {
                    "Clean headroom ready"
                } else {
                    "Excludes calls, alarms & system"
                },
                active = active
            ),
            PipelineStepStatus(
                label = "Wi-Fi Low-Latency Lock",
                detail = if (wifiLockHeld) wifiLockLabel else if (!preset.enableWifiLock) "Disabled in ${preset.label}" else "Standby",
                active = wifiLockHeld
            ),
            PipelineStepStatus(
                label = "Shader & ART Pre-Warm",
                detail = shaderReportSummary,
                active = shaderWarmedUp
            ),
            PipelineStepStatus(
                label = "ADPF & Frame Pacing",
                detail = if (engineAdpfActive) "Hints active" else "Standby",
                active = active && engineAdpfActive
            ),
            PipelineStepStatus(
                label = "Turbo CPU Yield",
                detail = if (active && preset.enableSelfThrottle) "Background yield ON" else "Standby",
                active = active && preset.enableSelfThrottle
            )
        )
    }

    fun syncState(
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus
    ) {
        val unlock = unlockManager.syncFromSettings(settings)
        val preset = SuperPerfPreset.fromName(settings.superPerfPreset)
        val availableGames = selectedGameManager.buildAvailableGames(settings, installedApps)
        val selectedGame = selectedGameManager.resolveSelectedGame(settings, installedApps)
        val thermal = thermalManager.evaluate()
        if (isSessionActive && thermal.batteryTempCelsius > peakTempCelsius) {
            peakTempCelsius = thermal.batteryTempCelsius
        }
        val usageGranted = selectedGameMonitor.hasUsageAccess() || permissions.usageStatsGranted

        val resolvedModeState = computeModeState(
            unlockState = unlock,
            thermal = thermal
        )

        val engineStatus = hardware.performanceEngine.status.value
        val elapsedSec = if (isSessionActive && sessionStartedAtMs > 0L) {
            ((System.currentTimeMillis() - sessionStartedAtMs) / 1000L).coerceAtLeast(0L)
        } else {
            0L
        }
        val metrics = performanceMonitor.buildLiveMetrics(
            selectedGame = selectedGame,
            telemetry = telemetry,
            engineStatus = engineStatus,
            thermalSnapshot = thermal,
            aggressiveness = if (isSessionActive) currentAggressiveness else OptimizationAggressiveness.STOPPED,
            clearedCacheKb = lastClearedCacheKb,
            wakeLockHeld = serviceBridge.isWakeLockHeld,
            serviceRunning = serviceBridge.isServiceRunning,
            ramFreedMb = lastRamFreedMb,
            trimmedAppsCount = lastTrimmedCount,
            wifiLockActive = wifiLockHeld,
            wifiLockModeLabel = wifiLockLabel,
            shaderWarmedUp = shaderWarmedUp,
            vulkanReady = vulkanReady,
            shaderReportSummary = shaderReportSummary,
            sessionElapsedSeconds = elapsedSec,
            peakTempCelsius = peakTempCelsius,
            thermalStepdownCount = thermalStepdownCount,
            pipelineSteps = buildPipelineSteps(preset, engineStatus.adpfHintActive)
        )

        val capabilityReport = performanceMonitor.buildCapabilityReport(
            telemetry = telemetry,
            engineStatus = engineStatus,
            usageAccessGranted = usageGranted,
            writeSettingsGranted = permissions.writeSettingsGranted
        )

        _uiState.value = _uiState.value.copy(
            modeState = resolvedModeState,
            unlockState = unlock,
            selectedGame = selectedGame,
            availableGames = availableGames,
            activePreset = preset,
            warningAccepted = settings.superPerfWarningAccepted,
            autoStartOnLaunch = settings.superPerfAutoStartOnLaunch,
            usageAccessGranted = usageGranted,
            metrics = metrics,
            capabilityReport = capabilityReport
        )
    }

    suspend fun acceptWarningDialog(
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus
    ) {
        repo.updateSettings { it.copy(superPerfWarningAccepted = true) }
        val updated = repo.settingsFlow.first()
        syncState(updated, installedApps, telemetry, permissions)
    }

    suspend fun selectGame(
        packageName: String?,
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus,
        activity: Activity? = null
    ) {
        selectedGameManager.selectSingleGame(packageName) { prevPkg, newPkg ->
            if (isSessionActive && prevPkg != newPkg) {
                deactivateAndRestoreAll(
                    reason = "Stopped previous session for ${prevPkg ?: "game"} before switching",
                    settings = settings,
                    installedApps = installedApps,
                    telemetry = telemetry,
                    permissions = permissions,
                    activity = activity
                )
            }
        }
        val refreshed = repo.settingsFlow.first()
        syncState(refreshed, installedApps, telemetry, permissions)
    }

    suspend fun activateForSelectedGame(
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus,
        knownNonEssentialPackages: List<String>,
        activity: Activity? = null,
        manualActivation: Boolean = true
    ): ActivationAttemptResult {
        val unlock = unlockManager.syncFromSettings(settings)
        if (!unlock.isUnlocked) {
            return ActivationAttemptResult.Blocked("Watch 2 rewarded ads to unlock Super High Performance Mode.")
        }

        val selected = selectedGameManager.resolveSelectedGame(settings, installedApps)
            ?: return ActivationAttemptResult.Blocked("Select one game from your library before activating.")

        if (!selected.isInstalled) {
            return ActivationAttemptResult.Blocked("${selected.appName} is not installed on this device.")
        }

        if (!settings.superPerfWarningAccepted) {
            return ActivationAttemptResult.NeedsWarningConfirmation
        }

        val thermal = thermalManager.evaluate()
        if (thermal.protectionLevel == ThermalProtectionLevel.PROTECTED) {
            thermalProtectionTripped = true
            deactivateAndRestoreAll(
                reason = thermal.notice,
                settings = settings,
                installedApps = installedApps,
                telemetry = telemetry,
                permissions = permissions,
                activity = activity,
                markThermalProtected = true
            )
            return ActivationAttemptResult.Blocked(thermal.notice)
        }

        // Stop any stale session targeting a different package before starting
        if (activeSessionGamePackage != null && activeSessionGamePackage != selected.packageName) {
            deactivateAndRestoreAll(
                reason = "Switching active target to ${selected.appName}",
                settings = settings,
                installedApps = installedApps,
                telemetry = telemetry,
                permissions = permissions,
                activity = activity
            )
        }

        _uiState.value = _uiState.value.copy(
            modeState = ExtremeModeState.ACTIVATING,
            lastTransitionReason = "Activating Super High Performance for ${selected.appName}..."
        )

        thermalProtectionTripped = false
        val preset = SuperPerfPreset.fromName(settings.superPerfPreset)
        val thermalAggressiveness = thermalManager.recommendedAggressiveness(thermal)
        val targetAggressiveness = if (!preset.aggressiveTrim && thermalAggressiveness == OptimizationAggressiveness.FULL) {
            OptimizationAggressiveness.REDUCED
        } else {
            thermalAggressiveness
        }
        currentAggressiveness = targetAggressiveness
        activeSessionGamePackage = selected.packageName
        manualSessionActive = manualActivation
        hasActivatedAtLeastOnce = true
        sessionStartedAtMs = System.currentTimeMillis()
        peakTempCelsius = thermal.batteryTempCelsius
        thermalStepdownCount = if (thermalAggressiveness == OptimizationAggressiveness.REDUCED) 1 else 0

        selectedGameMonitor.startMonitoring()

        // 1. Safe RAM & cache sweep (strictly excludes calls, SMS, alarms & system apps)
        val prep = backgroundOptimizer.prepareForGameLaunch(
            selectedGamePackage = selected.packageName,
            knownNonEssentialPackages = knownNonEssentialPackages,
            addedGames = settings.addedGamePackages,
            aggressiveness = targetAggressiveness
        )
        lastClearedCacheKb = prep.clearedCacheKb
        lastRamFreedMb = prep.freedMb
        lastTrimmedCount = prep.trimmedPackages.size

        // 2. Wi-Fi low-latency hardware lock (preset-aware)
        if (preset.enableWifiLock) {
            val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(true)
            wifiLockHeld = held
            wifiLockLabel = label
        } else {
            hyperPerfEngine.setWifiLowLatencyLock(false)
            wifiLockHeld = false
            wifiLockLabel = "Off (${preset.label})"
        }

        // 3. EGL shader pre-warm & ART profile check
        if (preset.enableShaderWarmup) {
            val report = withContext(Dispatchers.Default) {
                hyperPerfEngine.runShaderPreWarmAndArtCheck(selected.packageName)
            }
            shaderWarmedUp = report.eglWarmedUp
            vulkanReady = report.vulkanReady
            val vkTag = if (report.vulkanReady) "Vulkan" else "GLES"
            shaderReportSummary = "${report.compiledPrograms} shaders • $vkTag • ${report.durationMs}ms"
        } else {
            shaderWarmedUp = false
            shaderReportSummary = "Skipped"
        }

        // 4. Turbo X self-throttle CPU yield so the game receives priority headroom
        if (preset.enableSelfThrottle) {
            withContext(Dispatchers.Default) {
                hyperPerfEngine.applySelfThrottleYield(runGcCompaction = true)
            }
        }

        val maxSupportedHz = telemetry.supportedRefreshRates.maxOrNull() ?: 60
        val effectiveTargetHz = when (preset) {
            SuperPerfPreset.BALANCED -> minOf(maxSupportedHz, maxOf(settings.frameRateTarget, 60))
            SuperPerfPreset.COMPETITIVE,
            SuperPerfPreset.PRO_MAX -> maxOf(settings.frameRateTarget, maxSupportedHz)
        }
        val extremeSettings = settings.copy(
            cpuMode = if (targetAggressiveness == OptimizationAggressiveness.FULL) CpuMode.ACCELERATION else CpuMode.BALANCED,
            increaseCpuPerformance = true,
            increaseGpuPerformance = true,
            highPerfFpsControl = true,
            optimizeFramePacing = true,
            enableAdpfHints = true,
            adpfContinuousGuardEnabled = preset == SuperPerfPreset.PRO_MAX && targetAggressiveness == OptimizationAggressiveness.FULL,
            reduceTouchLatency = true,
            enhanceTouchSensitivity = preset != SuperPerfPreset.BALANCED,
            sustainedPerformanceMode = targetAggressiveness == OptimizationAggressiveness.REDUCED ||
                preset == SuperPerfPreset.BALANCED ||
                settings.sustainedPerformanceMode,
            frameRateTarget = effectiveTargetHz,
            smartBackgroundControl = true
        )

        hardware.performanceEngine.applyProfile(
            settings = extremeSettings,
            supportedRates = telemetry.supportedRefreshRates,
            activity = activity,
            isInGameLaunch = true,
            batteryPercent = thermal.batteryPercent,
            isCharging = thermal.isCharging
        )

        serviceBridge.startSessionService(
            gameName = selected.appName,
            gamePackage = selected.packageName,
            acquireWakeLock = targetAggressiveness == OptimizationAggressiveness.FULL && preset != SuperPerfPreset.BALANCED
        )

        _uiState.value = _uiState.value.copy(
            lastTransitionReason = if (targetAggressiveness == OptimizationAggressiveness.FULL) {
                "${preset.label} ACTIVE for ${selected.appName} (+${lastRamFreedMb} MB RAM)"
            } else {
                "${preset.label} ACTIVE (Thermal Balanced) for ${selected.appName}"
            }
        )
        syncState(settings, installedApps, telemetry, permissions)
        return ActivationAttemptResult.Activated(selected)
    }

    suspend fun evaluateForegroundApp(
        foregroundPackage: String?,
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus,
        knownNonEssentialPackages: List<String>,
        activity: Activity? = null
    ): ForegroundEvaluationResult {
        val selectedPkg = settings.superPerfSelectedGamePackage
            ?.takeIf { it in settings.addedGamePackages }

        val result = selectedGameMonitor.evaluatePackageChange(
            foregroundPackage = foregroundPackage,
            selectedGamePackage = selectedPkg,
            isSessionCurrentlyActive = isSessionActive,
            allowTurboXForegroundWhileManual = manualSessionActive
        )

        _uiState.value = _uiState.value.copy(
            lastMonitorDecision = result.decision,
            lastDetectedForegroundPkg = result.foregroundPackage
        )

        when (result.decision) {
            ForegroundDecision.ACTIVATE_SELECTED -> {
                if (!isSessionActive && settings.superPerfAutoStartOnLaunch &&
                    settings.superPerfUnlocked && settings.superPerfWarningAccepted
                ) {
                    activateForSelectedGame(
                        settings = settings,
                        installedApps = installedApps,
                        telemetry = telemetry,
                        permissions = permissions,
                        knownNonEssentialPackages = knownNonEssentialPackages,
                        activity = activity,
                        manualActivation = false
                    )
                }
            }
            ForegroundDecision.EXIT_STOP -> {
                if (isSessionActive) {
                    val reason = if (backgroundOptimizer.isCallOrEmergencyPackage(foregroundPackage)) {
                        "Paused/stopped cleanly for incoming call/essential service ($foregroundPackage)"
                    } else {
                        "Selected game exited (foreground: ${foregroundPackage ?: "system"}) — auto-restored"
                    }
                    deactivateAndRestoreAll(
                        reason = reason,
                        settings = settings,
                        installedApps = installedApps,
                        telemetry = telemetry,
                        permissions = permissions,
                        activity = activity
                    )
                }
            }
            ForegroundDecision.IGNORE_NON_SELECTED -> {
                // Non-selected games/apps are NEVER optimized
                _uiState.value = _uiState.value.copy(
                    lastTransitionReason = if (foregroundPackage != null) {
                        "Ignored $foregroundPackage (not the selected game)"
                    } else {
                        _uiState.value.lastTransitionReason
                    }
                )
            }
            ForegroundDecision.NO_SELECTED_GAME,
            ForegroundDecision.PERMISSION_MISSING -> Unit
        }
        return result
    }

    fun evaluateThermalTick(
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus,
        activity: Activity? = null
    ): ThermalSnapshot {
        val thermal = thermalManager.evaluate()
        if (isSessionActive) {
            when (thermal.protectionLevel) {
                ThermalProtectionLevel.PROTECTED -> {
                    thermalProtectionTripped = true
                    deactivateAndRestoreAll(
                        reason = thermal.notice,
                        settings = settings,
                        installedApps = installedApps,
                        telemetry = telemetry,
                        permissions = permissions,
                        activity = activity,
                        markThermalProtected = true
                    )
                }
                ThermalProtectionLevel.REDUCED -> {
                    if (currentAggressiveness != OptimizationAggressiveness.REDUCED) {
                        currentAggressiveness = OptimizationAggressiveness.REDUCED
                        thermalStepdownCount += 1
                        backgroundOptimizer.throttleTurboWorkloads(true)
                        val reducedSettings = settings.copy(
                            cpuMode = CpuMode.BALANCED,
                            sustainedPerformanceMode = true,
                            enableAdpfHints = true,
                            adpfContinuousGuardEnabled = false
                        )
                        hardware.performanceEngine.applyProfile(
                            settings = reducedSettings,
                            supportedRates = telemetry.supportedRefreshRates,
                            activity = activity,
                            isInGameLaunch = false,
                            batteryPercent = thermal.batteryPercent,
                            isCharging = thermal.isCharging
                        )
                        activeSessionGamePackage?.let { pkg ->
                            val gameName = installedApps.firstOrNull { it.packageName == pkg }?.appName ?: pkg
                            serviceBridge.startSessionService(gameName, pkg, acquireWakeLock = false)
                        }
                        _uiState.value = _uiState.value.copy(
                            lastTransitionReason = thermal.notice
                        )
                    }
                }
                ThermalProtectionLevel.NORMAL -> {
                    thermalProtectionTripped = false
                    val preset = SuperPerfPreset.fromName(settings.superPerfPreset)
                    // Hysteresis recovery: restore FULL load once cooled safely below COOL_RECOVERY_TEMP_C
                    if (currentAggressiveness == OptimizationAggressiveness.REDUCED &&
                        preset.aggressiveTrim &&
                        thermalManager.canRecoverToFull(thermal)
                    ) {
                        currentAggressiveness = OptimizationAggressiveness.FULL
                        val restoredSettings = settings.copy(
                            cpuMode = CpuMode.ACCELERATION,
                            enableAdpfHints = true,
                            adpfContinuousGuardEnabled = preset == SuperPerfPreset.PRO_MAX,
                            frameRateTarget = maxOf(settings.frameRateTarget, telemetry.supportedRefreshRates.maxOrNull() ?: 60)
                        )
                        hardware.performanceEngine.applyProfile(
                            settings = restoredSettings,
                            supportedRates = telemetry.supportedRefreshRates,
                            activity = activity,
                            isInGameLaunch = true,
                            batteryPercent = thermal.batteryPercent,
                            isCharging = thermal.isCharging
                        )
                        activeSessionGamePackage?.let { pkg ->
                            val gameName = installedApps.firstOrNull { it.packageName == pkg }?.appName ?: pkg
                            serviceBridge.startSessionService(gameName, pkg, acquireWakeLock = true)
                        }
                        _uiState.value = _uiState.value.copy(
                            lastTransitionReason = "Cooled (${thermal.batteryTempCelsius}°C) — restored FULL ${preset.label} mode"
                        )
                    }
                }
            }
        } else if (thermal.protectionLevel == ThermalProtectionLevel.NORMAL && thermalProtectionTripped) {
            thermalProtectionTripped = false
        }
        syncState(settings, installedApps, telemetry, permissions)
        return thermal
    }

    fun deactivateAndRestoreAll(
        reason: String,
        settings: GameTurboSettings,
        installedApps: List<InstalledAppInfo>,
        telemetry: HardwareTelemetry,
        permissions: PermissionStatus,
        activity: Activity? = null,
        markThermalProtected: Boolean = false
    ) {
        activeSessionGamePackage = null
        manualSessionActive = false
        currentAggressiveness = OptimizationAggressiveness.STOPPED
        thermalProtectionTripped = markThermalProtected
        sessionStartedAtMs = 0L

        hyperPerfEngine.setWifiLowLatencyLock(false)
        wifiLockHeld = false
        wifiLockLabel = "Released"

        selectedGameMonitor.stopMonitoring()
        backgroundOptimizer.restoreWorkloads()
        hardware.performanceEngine.restoreAfterExtremeSession(activity)
        serviceBridge.stopSessionService()

        _uiState.value = _uiState.value.copy(
            lastTransitionReason = reason
        )
        syncState(settings, installedApps, telemetry, permissions)
    }

    fun resetSessionWithoutPersistedChanges() {
        activeSessionGamePackage = null
        manualSessionActive = false
        currentAggressiveness = OptimizationAggressiveness.STOPPED
        sessionStartedAtMs = 0L
        hyperPerfEngine.setWifiLowLatencyLock(false)
        wifiLockHeld = false
        wifiLockLabel = "Released"
        selectedGameMonitor.stopMonitoring()
        backgroundOptimizer.restoreWorkloads()
        hardware.performanceEngine.restoreAfterExtremeSession(null)
        serviceBridge.stopSessionService()
    }

    private fun computeModeState(
        unlockState: RewardedUnlockState,
        thermal: ThermalSnapshot
    ): ExtremeModeState {
        if (!unlockState.isUnlocked) return ExtremeModeState.LOCKED
        if (thermalProtectionTripped || thermal.protectionLevel == ThermalProtectionLevel.PROTECTED) {
            return ExtremeModeState.THERMAL_PROTECTED
        }
        if (isSessionActive) return ExtremeModeState.ACTIVE
        return if (hasActivatedAtLeastOnce) ExtremeModeState.INACTIVE else ExtremeModeState.UNLOCKED
    }
}
