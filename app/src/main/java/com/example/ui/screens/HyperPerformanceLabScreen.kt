package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.InstalledAppInfo
import com.example.data.PerGameEngineProfile
import com.example.data.PerformanceEngineStatus
import com.example.data.TutorialLanguage
import com.example.ui.components.BandwidthGuardCard
import com.example.ui.components.ContextualHelpIconButton
import com.example.ui.components.ContextualTipDialog
import com.example.ui.components.FrameStabilityAndThermalCards
import com.example.ui.components.InGame120HzAssistantCard
import com.example.ui.components.OverlaySurfaceAndAdpfCard
import com.example.ui.components.PerGameProfileCard
import com.example.ui.components.RamHogInspectorCard
import com.example.ui.components.ShaderWarmupCard
import com.example.ui.components.SystemRefreshLockCard
import com.example.ui.components.TouchPollingLabCard
import com.example.ui.components.TurboXTopBar
import com.example.ui.components.WifiLockAndDnsCard
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class HyperLabTab(val title: String) {
    PROFILES_SHADER("Profiles & Shader"),
    REFRESH_120HZ("120Hz Lock"),
    NETWORK_DNS("Wi-Fi & DNS"),
    THERMAL_FPS("1% Low & Thermal"),
    RAM_HOGS("RAM Inspector"),
    TOUCH_LAB("Touch Hz Lab")
}

@Composable
fun HyperPerformanceLabScreen(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    hyperState: HyperPerfUiState,
    addedGames: List<InstalledAppInfo>,
    statusMessage: String?,
    onSavePerGameProfile: (PerGameEngineProfile) -> Unit,
    onDeletePerGameProfile: (String) -> Unit,
    onToggleWifiLowLatency: (Boolean) -> Unit,
    onRunDnsBenchmark: () -> Unit,
    onSelectDns: (String) -> Unit,
    onToggleBandwidthGuard: (Boolean) -> Unit,
    onScanBandwidth: () -> Unit,
    onRefreshRamHogs: () -> Unit,
    onForceStopApp: (String) -> Unit,
    onToggleChargeHeat: (Boolean) -> Unit,
    onApplyRecommendedFps: () -> Unit,
    onToggleSelfThrottle: (Boolean) -> Unit,
    onToggleOledSaver: (Boolean, Float) -> Unit,
    onRecordTouchSamples: (List<Float>) -> Unit,
    onUpdateTouchCalibration: (Int, Float) -> Unit,
    onRunShaderWarmup: () -> Unit,
    onToggleAutoShaderWarmup: (Boolean) -> Unit,
    onBack: () -> Unit,
    performanceStatus: PerformanceEngineStatus = PerformanceEngineStatus(),
    onToggleSystemRefreshLock: (Boolean) -> Unit = {},
    onSelectSystemRefreshTargetHz: (Int) -> Unit = {},
    onToggleAutoRefreshLockOnGame: (Boolean) -> Unit = {},
    onCopyAdbRefreshCommand: () -> Unit = {},
    onVerifySecureRefreshPermission: () -> Unit = {},
    onOpenShizukuApp: () -> Unit = {},
    onOpenXiaomiRefreshSettings: () -> Unit = {},
    onToggleOverlaySurfaceVote: (Boolean) -> Unit = {},
    onToggleAdpfContinuousGuard: (Boolean) -> Unit = {},
    onToggleGameChecklistStep: (String, String) -> Unit = { _, _ -> },
    onOpenGameBatterySettings: (String?) -> Unit = {},
    onSelectTutorialLanguage: (TutorialLanguage) -> Unit = {}
) {
    val accent = LocalTurboAccent.current.accent
    var selectedTab by remember { mutableStateOf(HyperLabTab.PROFILES_SHADER) }
    var showLabTipDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(selectedTab) {
        scrollState.scrollTo(0)
        if (selectedTab == HyperLabTab.RAM_HOGS && hyperState.ramHogs.isEmpty()) {
            onRefreshRamHogs()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hyper_performance_lab_screen")
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isCompactHeight = maxHeight < 480.dp

        Column(modifier = Modifier.fillMaxSize()) {
            TurboXTopBar(
                title = "Hyper-Performance Lab",
                subtitle = "10 Pro Hardware Modules",
                compact = isCompactHeight,
                onBack = onBack,
                backTestTag = "hyper_lab_back_btn"
            ) {
                if (statusMessage != null) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1
                    )
                }
                ContextualHelpIconButton(
                    contentDescription = "Hyper Lab Tips",
                    onClick = { showLabTipDialog = true },
                    tint = ElectricCyan,
                    modifier = Modifier.testTag("hyper_lab_help_btn")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HyperLabTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val shape = CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp, topEnd = 3.dp, bottomStart = 3.dp)
                    Column(
                        modifier = Modifier
                            .testTag("hyper_tab_${tab.name}")
                            .minimumInteractiveComponentSize()
                            .clip(shape)
                            .background(if (selected) accent.copy(alpha = 0.20f) else CyberSlate.copy(alpha = 0.85f))
                            .border(1.dp, if (selected) accent else CyberBorder, shape)
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        HyperLabTab.PROFILES_SHADER -> {
                            PerGameProfileCard(
                                addedGames = addedGames,
                                selectedGamePackage = settings.selectedGamePackage,
                                profiles = hyperState.perGameProfiles,
                                supportedRates = telemetry.supportedRefreshRates,
                                accentColor = accent,
                                onSaveProfile = onSavePerGameProfile,
                                onDeleteProfile = onDeletePerGameProfile
                            )
                            ShaderWarmupCard(
                                report = hyperState.shaderReport,
                                warming = hyperState.shaderWarming,
                                autoWarmOnLaunch = settings.autoShaderWarmupOnLaunch,
                                onToggleAutoWarm = onToggleAutoShaderWarmup,
                                onRunWarmup = onRunShaderWarmup
                            )
                        }

                        HyperLabTab.REFRESH_120HZ -> {
                            SystemRefreshLockCard(
                                settings = settings,
                                telemetry = telemetry,
                                lockState = hyperState.refreshLockState,
                                accentColor = accent,
                                onToggleSystemLock = onToggleSystemRefreshLock,
                                onSelectTargetHz = onSelectSystemRefreshTargetHz,
                                onToggleAutoOnGame = onToggleAutoRefreshLockOnGame,
                                onCopyAdbCommand = onCopyAdbRefreshCommand,
                                onVerifySecurePermission = onVerifySecureRefreshPermission,
                                onOpenShizuku = onOpenShizukuApp,
                                onOpenXiaomiRefreshSettings = onOpenXiaomiRefreshSettings
                            )
                            OverlaySurfaceAndAdpfCard(
                                settings = settings,
                                perfStatus = performanceStatus,
                                onToggleOverlaySurfaceVote = onToggleOverlaySurfaceVote,
                                onToggleAdpfContinuousGuard = onToggleAdpfContinuousGuard
                            )
                            InGame120HzAssistantCard(
                                settings = settings,
                                addedGames = addedGames,
                                onToggleChecklistStep = onToggleGameChecklistStep,
                                onOpenXiaomiRefreshSettings = onOpenXiaomiRefreshSettings,
                                onOpenGameBatterySettings = onOpenGameBatterySettings
                            )
                        }

                        HyperLabTab.NETWORK_DNS -> {
                            WifiLockAndDnsCard(
                                wifiLockEnabled = settings.wifiLowLatencyLockEnabled,
                                wifiLockActive = hyperState.wifiLockActive,
                                wifiLockModeLabel = hyperState.wifiLockModeLabel,
                                preferredDns = settings.preferredDnsServer,
                                benchmarks = hyperState.dnsBenchmarks,
                                benchmarkRunning = hyperState.dnsBenchmarkRunning,
                                onToggleWifiLock = onToggleWifiLowLatency,
                                onRunBenchmark = onRunDnsBenchmark,
                                onSelectDns = onSelectDns
                            )
                            BandwidthGuardCard(
                                enabled = settings.bandwidthGuardEnabled,
                                report = hyperState.bandwidthReport,
                                onToggle = onToggleBandwidthGuard,
                                onScanNow = onScanBandwidth
                            )
                        }

                        HyperLabTab.THERMAL_FPS -> {
                            FrameStabilityAndThermalCards(
                                settings = settings,
                                stability = hyperState.frameStability,
                                chargeHeatAdvice = hyperState.chargeHeatAdvice,
                                selfThrottleActive = hyperState.selfThrottleYieldActive,
                                onToggleChargeHeat = onToggleChargeHeat,
                                onApplyRecommendedFps = onApplyRecommendedFps,
                                onToggleSelfThrottle = onToggleSelfThrottle,
                                onToggleOledSaver = onToggleOledSaver
                            )
                        }

                        HyperLabTab.RAM_HOGS -> {
                            RamHogInspectorCard(
                                hogs = hyperState.ramHogs,
                                scanning = hyperState.ramHogsScanning,
                                onRefresh = onRefreshRamHogs,
                                onForceStopApp = onForceStopApp
                            )
                        }

                        HyperLabTab.TOUCH_LAB -> {
                            TouchPollingLabCard(
                                measurement = hyperState.touchMeasurement,
                                edgeDeadzonePx = settings.touchEdgeDeadzonePx,
                                aimCurveGain = settings.touchAimCurveGain,
                                onRecordTouchSamples = onRecordTouchSamples,
                                onUpdateCalibration = onUpdateTouchCalibration
                            )
                        }
                    }
                }
            }
        }

        if (showLabTipDialog) {
            ContextualTipDialog(
                tipId = "hyper_lab_intro",
                language = settings.tutorialLanguage,
                onSelectLanguage = onSelectTutorialLanguage,
                onDismiss = { showLabTipDialog = false }
            )
        }
    }
}
