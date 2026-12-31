package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import com.example.BuildConfig
import com.example.R
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioFxEngineStatus
import com.example.data.BACKGROUND_LIMIT_LABELS
import com.example.data.CACHE_LIMIT_LABELS
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PerformanceEngineStatus
import com.example.data.PermissionStatus
import com.example.data.StorageRamHealthSnapshot
import com.example.data.WallpaperTheme
import com.example.security.SecurityAuditReport
import com.example.firebase.BugReportCategory
import com.example.firebase.BugReportSeverity
import com.example.firebase.CloudSyncUiState
import com.example.ui.components.BugReportCard
import com.example.ui.components.CloudAccountSettingsCard
import com.example.ui.components.RedeemGiftCodeCard
import com.example.ui.components.ContextualHelpIconButton
import com.example.ui.components.ContextualTipDialog
import com.example.ui.components.CrosshairAndMistouchCard
import com.example.ui.components.FootstepsAudioProCard
import com.example.ui.components.HolographicGaugeRing
import com.example.ui.components.ProTacticalLaunchStrip
import com.example.ui.components.ProToolkitStudioTab
import com.example.ui.components.StoragePressureCleanerCard
import com.example.ui.components.TutorialCenterContent
import com.example.ui.components.TurboCoinWalletCard
import com.example.ui.components.TurboXTopBar
import com.example.ui.components.Update13CommandBannerCard
import com.example.ui.components.cpuModeColor
import com.example.ui.components.rememberTurboFlingBehavior
import kotlinx.coroutines.delay
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private enum class SettingsCategory(val title: String) {
    DISTURBANCE("Focus & DND"),
    PRO_FEATURES("Pro Features"),
    PROTECTION("Memory Guard"),
    PRO_SUITE("Pro Aim & Audio"),
    LABS_PLUGINS("Labs & Plugins"),
    CPU("CPU Tuning"),
    PERFORMANCE("Performance"),
    RAM("RAM & Cache"),
    WALLPAPER("Themes"),
    CONTROL_PANEL("HUD Handle"),
    GAME_PANEL("Overlay Style"),
    OTHER("Advanced"),
    TUTORIAL_GUIDE("Tutorial & Guide"),
    ABOUT("About & Security")
}

@Composable
fun SettingsScreen(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    permissions: PermissionStatus,
    securityAudit: SecurityAuditReport,
    statusMessage: String?,
    performanceActions: PerformanceActions,
    onUpdateSettings: ((GameTurboSettings) -> GameTurboSettings) -> Unit,
    onBoostRam: () -> Unit,
    onClearCache: () -> Unit,
    onSelectWallpaperTheme: (WallpaperTheme, String?) -> Unit,
    onOpenPermissions: () -> Unit,
    onDismissStatus: () -> Unit,
    onBack: () -> Unit,
    audioFxStatus: AudioFxEngineStatus = AudioFxEngineStatus(),
    storageHealth: StorageRamHealthSnapshot = StorageRamHealthSnapshot(),
    onApplyAudioPro: (Boolean, EqPreset, Float, Boolean) -> Unit = { _, _, _, _ -> },
    onPlayAudioTestTone: () -> Unit = {},
    onRefreshStorageHealth: () -> Unit = {},
    onRunPreLaunchStorageClean: () -> Unit = {},
    onLaunchAfkDimmer: () -> Unit = {},
    onOpenHyperLab: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onOpenHomeSpotlight: () -> Unit = {},
    onOpenXSpaceTour: () -> Unit = {},
    onOpenHudGuide: () -> Unit = {},
    onStarterMissionAction: (String) -> Unit = {},
    onOpenPlugins: () -> Unit = {},
    remainingTurboSeconds: Long = 0L,
    onSelectCpuMode: (CpuMode) -> Unit = { mode -> onUpdateSettings { it.copy(cpuMode = mode) } },
    perfSuiteState: com.example.data.PerfSuiteRuntimeState = com.example.data.PerfSuiteRuntimeState(),
    cloudState: CloudSyncUiState = CloudSyncUiState(),
    onCloudSignIn: () -> Unit = {},
    onCloudSignOut: () -> Unit = {},
    onCloudSyncNow: () -> Unit = {},
    onCloudCopiedUid: () -> Unit = {},
    onCloudRedeemCode: (String) -> Unit = {},
    onCloudSubmitBugReport: (BugReportCategory, BugReportSeverity, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    dailyFreeClaimedToday: Boolean = false,
    onClaimDailyFreeTime: () -> Unit = {},
    onOpenUserProfile: () -> Unit = {},
    refreshLockState: com.example.data.SystemRefreshLockState = com.example.data.SystemRefreshLockState(),
    rewardedAdReady: Boolean = false,
    onUnlockProFeature: (com.example.data.ProFeatureId) -> Unit = {},
    onToggleProRefreshLock: (Boolean) -> Unit = {},
    onSelectProRefreshHz: (Int) -> Unit = {},
    onToggleProAdpfGuard: (Boolean) -> Unit = {},
    onCopyAdbRefreshCommand: () -> Unit = {},
    onOpenDisplayRefreshSettings: () -> Unit = {},
    thermalPrediction: com.example.data.ThermalPredictionSnapshot = com.example.data.ThermalPredictionSnapshot(),
    chargingGuard: com.example.data.ChargingGuardSnapshot = com.example.data.ChargingGuardSnapshot(),
    networkRadar: com.example.data.NetworkRadarSnapshot = com.example.data.NetworkRadarSnapshot(),
    onOpenUpdate13Hub: () -> Unit = {},
    onOpenUpdate14Studio: () -> Unit = {},
    onOpenProStudio: (ProToolkitStudioTab) -> Unit = {},
    adRewardCoins: Int = com.example.data.DEFAULT_AD_REWARD_COINS,
    dailyFreeCoins: Int = com.example.data.DEFAULT_DAILY_FREE_COINS,
    onOpenCoinStore: () -> Unit = {},
    onWatchAdForCoins: () -> Unit = {}
) {
    val accent = LocalTurboAccent.current.accent
    val turboFling = rememberTurboFlingBehavior()
    var selectedCategory by remember { mutableStateOf(SettingsCategory.DISTURBANCE) }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2800L)
            onDismissStatus()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 520.dp
        val isCompactHeight = maxHeight < 480.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Sleek Original Turbo X Top Bar
            TurboXTopBar(
                title = "Turbo X Settings",
                subtitle = selectedCategory.title,
                compact = isCompactHeight,
                onBack = onBack,
                backTestTag = "settings_back_btn"
            ) {
                if (statusMessage != null) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 2
                    )
                }
            }

            if (isWide) {
                val railListState = rememberLazyListState()
                LaunchedEffect(selectedCategory) {
                    val idx = SettingsCategory.entries.indexOf(selectedCategory)
                    if (idx >= 0) {
                        railListState.animateScrollToItem(idx)
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            start = if (isCompactHeight) 10.dp else 14.dp,
                            end = if (isCompactHeight) 10.dp else 16.dp,
                            top = if (isCompactHeight) 8.dp else 12.dp,
                            bottom = if (isCompactHeight) 8.dp else 12.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 16.dp)
                ) {
                    // Left Category Rail inside framed cyber panel
                    LazyColumn(
                        state = railListState,
                        contentPadding = PaddingValues(vertical = 6.dp, horizontal = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .testTag("settings_category_rail")
                            .width(if (isCompactHeight) 172.dp else 224.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0B101D))
                            .border(1.dp, CyberBorder.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                    ) {
                        itemsIndexed(
                            items = SettingsCategory.entries,
                            key = { _, cat -> cat.name },
                            contentType = { _, _ -> "settings_category" }
                        ) { _, category ->
                            val isSelected = category == selectedCategory
                            val itemShape = remember { RoundedCornerShape(10.dp) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_cat_${category.name}")
                                    .clip(itemShape)
                                    .background(
                                        if (isSelected) {
                                            Brush.horizontalGradient(
                                                listOf(CyberSlate.copy(alpha = 0.92f), accent.copy(alpha = 0.28f))
                                            )
                                        } else {
                                            Brush.horizontalGradient(
                                                listOf(Color.Transparent, Color.Transparent)
                                            )
                                        }
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(1.dp, accent.copy(alpha = 0.65f), itemShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedCategory = category }
                                    .height(if (isCompactHeight) 38.dp else 48.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.5.dp)
                                            .fillMaxHeight()
                                            .background(accent)
                                    )
                                }
                                Text(
                                    text = category.title,
                                    style = if (isCompactHeight) {
                                        MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 16.sp
                                        )
                                    } else {
                                        MaterialTheme.typography.bodyLarge
                                    },
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = if (isCompactHeight) 10.dp else 14.dp)
                                )
                            }
                        }
                    }

                    // Right Animated Detail Pane
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState(), flingBehavior = turboFling)
                            .padding(
                                start = 4.dp,
                                end = 4.dp,
                                top = 2.dp,
                                bottom = if (isCompactHeight) 16.dp else 18.dp
                            ),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                        ) {
                            AnimatedContent(
                                targetState = selectedCategory,
                                transitionSpec = {
                                    (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                        slideInVertically(tween(200)) { it / 16 }) togetherWith
                                        fadeOut(tween(140))
                                },
                                label = "settings_detail_wide"
                            ) { cat ->
                                SettingsCategoryDetail(
                                    category = cat,
                                    settings = settings,
                                    telemetry = telemetry,
                                    performanceStatus = performanceStatus,
                                    permissions = permissions,
                                    securityAudit = securityAudit,
                                    performanceActions = performanceActions,
                                    onUpdateSettings = onUpdateSettings,
                                    onBoostRam = onBoostRam,
                                    onClearCache = onClearCache,
                                    onSelectWallpaperTheme = onSelectWallpaperTheme,
                                    onOpenPermissions = onOpenPermissions,
                                    audioFxStatus = audioFxStatus,
                                    storageHealth = storageHealth,
                                    onApplyAudioPro = onApplyAudioPro,
                                    onPlayAudioTestTone = onPlayAudioTestTone,
                                    onRefreshStorageHealth = onRefreshStorageHealth,
                                    onRunPreLaunchStorageClean = onRunPreLaunchStorageClean,
                                    onLaunchAfkDimmer = onLaunchAfkDimmer,
                                    onOpenHyperLab = onOpenHyperLab,
                                    onReplayOnboarding = onReplayOnboarding,
                                    onOpenHomeSpotlight = onOpenHomeSpotlight,
                                    onOpenXSpaceTour = onOpenXSpaceTour,
                                    onOpenHudGuide = onOpenHudGuide,
                                    onStarterMissionAction = onStarterMissionAction,
                                    onOpenPlugins = onOpenPlugins,
                                    remainingTurboSeconds = remainingTurboSeconds,
                                    onSelectCpuMode = onSelectCpuMode,
                                    perfSuiteState = perfSuiteState,
                                    cloudState = cloudState,
                                    onCloudSignIn = onCloudSignIn,
                                    onCloudSignOut = onCloudSignOut,
                                    onCloudSyncNow = onCloudSyncNow,
                                    onCloudCopiedUid = onCloudCopiedUid,
                                    onCloudRedeemCode = onCloudRedeemCode,
                                    onCloudSubmitBugReport = onCloudSubmitBugReport,
                                    dailyFreeClaimedToday = dailyFreeClaimedToday,
                                    onClaimDailyFreeTime = onClaimDailyFreeTime,
                                    onOpenUserProfile = onOpenUserProfile,
                                    adRewardCoins = adRewardCoins,
                                    dailyFreeCoins = dailyFreeCoins,
                                    onOpenCoinStore = onOpenCoinStore,
                                    onWatchAdForCoins = onWatchAdForCoins,
                                    refreshLockState = refreshLockState,
                                    rewardedAdReady = rewardedAdReady,
                                    onUnlockProFeature = onUnlockProFeature,
                                    onToggleProRefreshLock = onToggleProRefreshLock,
                                    onSelectProRefreshHz = onSelectProRefreshHz,
                                    onToggleProAdpfGuard = onToggleProAdpfGuard,
                                    onCopyAdbRefreshCommand = onCopyAdbRefreshCommand,
                                    onOpenDisplayRefreshSettings = onOpenDisplayRefreshSettings,
                                    thermalPrediction = thermalPrediction,
                                    chargingGuard = chargingGuard,
                                    networkRadar = networkRadar,
                                    onOpenUpdate13Hub = onOpenUpdate13Hub,
                                    onOpenUpdate14Studio = onOpenUpdate14Studio,
                                    onOpenProStudio = onOpenProStudio
                                )
                            }
                        }
                    }
                }
            } else {
                // Portrait Adaptive Layout: Smooth pill tabs + animated detail pane
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0B0F1A))
                            .horizontalScroll(rememberScrollState(), flingBehavior = turboFling)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsCategory.entries.forEach { category ->
                            val isSelected = category == selectedCategory
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) accent else CyberSlate,
                                animationSpec = tween(180),
                                label = "cat_pill_bg_${category.name}"
                            )
                            Box(
                                modifier = Modifier
                                    .testTag("settings_cat_${category.name}")
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(pillBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) accent else CyberBorder.copy(alpha = 0.6f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) Color.White else TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState(), flingBehavior = turboFling)
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp)
                    ) {
                        AnimatedContent(
                            targetState = selectedCategory,
                            transitionSpec = {
                                (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                    slideInVertically(tween(200)) { it / 16 }) togetherWith
                                    fadeOut(tween(140))
                            },
                            label = "settings_detail_portrait"
                        ) { cat ->
                            SettingsCategoryDetail(
                                category = cat,
                                settings = settings,
                                telemetry = telemetry,
                                performanceStatus = performanceStatus,
                                permissions = permissions,
                                securityAudit = securityAudit,
                                performanceActions = performanceActions,
                                onUpdateSettings = onUpdateSettings,
                                onBoostRam = onBoostRam,
                                onClearCache = onClearCache,
                                onSelectWallpaperTheme = onSelectWallpaperTheme,
                                onOpenPermissions = onOpenPermissions,
                                audioFxStatus = audioFxStatus,
                                storageHealth = storageHealth,
                                onApplyAudioPro = onApplyAudioPro,
                                onPlayAudioTestTone = onPlayAudioTestTone,
                                onRefreshStorageHealth = onRefreshStorageHealth,
                                onRunPreLaunchStorageClean = onRunPreLaunchStorageClean,
                                onLaunchAfkDimmer = onLaunchAfkDimmer,
                                onOpenHyperLab = onOpenHyperLab,
                                onReplayOnboarding = onReplayOnboarding,
                                onOpenHomeSpotlight = onOpenHomeSpotlight,
                                onOpenXSpaceTour = onOpenXSpaceTour,
                                onOpenHudGuide = onOpenHudGuide,
                                onStarterMissionAction = onStarterMissionAction,
                                onOpenPlugins = onOpenPlugins,
                                remainingTurboSeconds = remainingTurboSeconds,
                                onSelectCpuMode = onSelectCpuMode,
                                perfSuiteState = perfSuiteState,
                                cloudState = cloudState,
                                onCloudSignIn = onCloudSignIn,
                                onCloudSignOut = onCloudSignOut,
                                onCloudSyncNow = onCloudSyncNow,
                                onCloudCopiedUid = onCloudCopiedUid,
                                onCloudRedeemCode = onCloudRedeemCode,
                                onCloudSubmitBugReport = onCloudSubmitBugReport,
                                dailyFreeClaimedToday = dailyFreeClaimedToday,
                                onClaimDailyFreeTime = onClaimDailyFreeTime,
                                onOpenUserProfile = onOpenUserProfile,
                                adRewardCoins = adRewardCoins,
                                dailyFreeCoins = dailyFreeCoins,
                                onOpenCoinStore = onOpenCoinStore,
                                onWatchAdForCoins = onWatchAdForCoins,
                                refreshLockState = refreshLockState,
                                rewardedAdReady = rewardedAdReady,
                                onUnlockProFeature = onUnlockProFeature,
                                onToggleProRefreshLock = onToggleProRefreshLock,
                                onSelectProRefreshHz = onSelectProRefreshHz,
                                onToggleProAdpfGuard = onToggleProAdpfGuard,
                                onCopyAdbRefreshCommand = onCopyAdbRefreshCommand,
                                onOpenDisplayRefreshSettings = onOpenDisplayRefreshSettings,
                                thermalPrediction = thermalPrediction,
                                chargingGuard = chargingGuard,
                                networkRadar = networkRadar,
                                onOpenUpdate13Hub = onOpenUpdate13Hub,
                                onOpenUpdate14Studio = onOpenUpdate14Studio,
                                onOpenProStudio = onOpenProStudio
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryDetail(
    category: SettingsCategory,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    permissions: PermissionStatus,
    securityAudit: SecurityAuditReport,
    performanceActions: PerformanceActions,
    onUpdateSettings: ((GameTurboSettings) -> GameTurboSettings) -> Unit,
    onBoostRam: () -> Unit,
    onClearCache: () -> Unit,
    onSelectWallpaperTheme: (WallpaperTheme, String?) -> Unit,
    onOpenPermissions: () -> Unit,
    audioFxStatus: AudioFxEngineStatus,
    storageHealth: StorageRamHealthSnapshot,
    onApplyAudioPro: (Boolean, EqPreset, Float, Boolean) -> Unit,
    onPlayAudioTestTone: () -> Unit,
    onRefreshStorageHealth: () -> Unit,
    onRunPreLaunchStorageClean: () -> Unit,
    onLaunchAfkDimmer: () -> Unit,
    onOpenHyperLab: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenHomeSpotlight: () -> Unit,
    onOpenXSpaceTour: () -> Unit,
    onOpenHudGuide: () -> Unit,
    onStarterMissionAction: (String) -> Unit,
    onOpenPlugins: () -> Unit = {},
    remainingTurboSeconds: Long = 0L,
    onSelectCpuMode: (CpuMode) -> Unit = { mode -> onUpdateSettings { it.copy(cpuMode = mode) } },
    perfSuiteState: com.example.data.PerfSuiteRuntimeState = com.example.data.PerfSuiteRuntimeState(),
    cloudState: CloudSyncUiState = CloudSyncUiState(),
    onCloudSignIn: () -> Unit = {},
    onCloudSignOut: () -> Unit = {},
    onCloudSyncNow: () -> Unit = {},
    onCloudCopiedUid: () -> Unit = {},
    onCloudRedeemCode: (String) -> Unit = {},
    onCloudSubmitBugReport: (BugReportCategory, BugReportSeverity, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    dailyFreeClaimedToday: Boolean = false,
    onClaimDailyFreeTime: () -> Unit = {},
    onOpenUserProfile: () -> Unit = {},
    adRewardCoins: Int = com.example.data.DEFAULT_AD_REWARD_COINS,
    dailyFreeCoins: Int = com.example.data.DEFAULT_DAILY_FREE_COINS,
    onOpenCoinStore: () -> Unit = {},
    onWatchAdForCoins: () -> Unit = {},
    refreshLockState: com.example.data.SystemRefreshLockState = com.example.data.SystemRefreshLockState(),
    rewardedAdReady: Boolean = false,
    onUnlockProFeature: (com.example.data.ProFeatureId) -> Unit = {},
    onToggleProRefreshLock: (Boolean) -> Unit = {},
    onSelectProRefreshHz: (Int) -> Unit = {},
    onToggleProAdpfGuard: (Boolean) -> Unit = {},
    onCopyAdbRefreshCommand: () -> Unit = {},
    onOpenDisplayRefreshSettings: () -> Unit = {},
    thermalPrediction: com.example.data.ThermalPredictionSnapshot = com.example.data.ThermalPredictionSnapshot(),
    chargingGuard: com.example.data.ChargingGuardSnapshot = com.example.data.ChargingGuardSnapshot(),
    networkRadar: com.example.data.NetworkRadarSnapshot = com.example.data.NetworkRadarSnapshot(),
    onOpenUpdate13Hub: () -> Unit = {},
    onOpenUpdate14Studio: () -> Unit = {},
    onOpenProStudio: (ProToolkitStudioTab) -> Unit = {}
) {
    var activeTipId by remember { mutableStateOf<String?>(null) }

    when (category) {
        SettingsCategory.DISTURBANCE -> {
            Column {
                SettingToggleRow(
                    title = "Do Not Disturb mode will be enabled as soon as you enter Game Mode.",
                    subtitle = "Turn on Do Not Disturb mode when entering the game",
                    checked = settings.autoDndOnEnter,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoDndOnEnter = v) } },
                    testTag = "toggle_auto_dnd"
                )
                SettingToggleRow(
                    title = "Turn off notifications while playing games",
                    subtitle = "Notifications will be disabled while playing the game.",
                    checked = settings.muteNotificationsInGame,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(muteNotificationsInGame = v) } },
                    testTag = "toggle_mute_notif"
                )
            }
        }

        SettingsCategory.PRO_FEATURES -> {
            ProFeaturesSection(
                settings = settings,
                telemetry = telemetry,
                performanceStatus = performanceStatus,
                refreshLockState = refreshLockState,
                adReady = rewardedAdReady,
                onUnlockProFeature = onUnlockProFeature,
                onToggleProRefreshLock = onToggleProRefreshLock,
                onSelectProRefreshHz = onSelectProRefreshHz,
                onToggleProAdpfGuard = onToggleProAdpfGuard,
                onCopyAdbRefreshCommand = onCopyAdbRefreshCommand,
                onOpenDisplayRefreshSettings = onOpenDisplayRefreshSettings
            )
        }

        SettingsCategory.PROTECTION -> {
            Column {
                SettingToggleRow(
                    title = "Prevent memory leaks",
                    subtitle = "Prevent memory leaks when using GameMode and unnecessary background processes.",
                    checked = settings.preventMemoryLeaks,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(preventMemoryLeaks = v) } }
                )
                SettingToggleRow(
                    title = "Disable three-finger screenshot function",
                    subtitle = "Blocks three-finger gesture triggers inside Turbo X cockpit and floating overlays.",
                    checked = settings.disableThreeFingerScreenshot,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(disableThreeFingerScreenshot = v) } },
                    testTag = "toggle_three_finger_guard"
                )
                SettingToggleRow(
                    title = "Edge Mistouch Guard",
                    subtitle = "Suppresses accidental Android back-swipe gestures along screen edges during play.",
                    checked = settings.edgeMistouchGuard,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(edgeMistouchGuard = v) } },
                    testTag = "toggle_edge_mistouch_guard"
                )
            }
        }

        SettingsCategory.PRO_SUITE -> {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PRO AIM & AUDIO SUITE",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                        color = ElectricCyan
                    )
                    Row {
                        ContextualHelpIconButton(
                            contentDescription = "Crosshair & Guard Tip",
                            onClick = { activeTipId = "pro_aim_guard" },
                            modifier = Modifier.testTag("tip_pro_aim_guard")
                        )
                        ContextualHelpIconButton(
                            contentDescription = "Audio EQ Tip",
                            onClick = { activeTipId = "pro_audio_eq" },
                            tint = EmeraldBright,
                            modifier = Modifier.testTag("tip_pro_audio_eq")
                        )
                    }
                }
                Button(
                    onClick = onOpenPlugins,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_open_plugins_btn")
                ) {
                    Text(
                        text = "OPEN TURBO PLUGINS HUB (${settings.enabledPluginIds.size} ACTIVE)",
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                CrosshairAndMistouchCard(
                    settings = settings,
                    accentColor = LocalTurboAccent.current.accent,
                    animateVisuals = !settings.lowRamOverlayMode,
                    onSelectStyle = { style -> onUpdateSettings { it.copy(crosshairStyle = style) } },
                    onUpdateConfig = { colorIdx, sizeDp, opacity, offX, offY ->
                        onUpdateSettings { cur ->
                            cur.copy(
                                crosshairColorIndex = (colorIdx ?: cur.crosshairColorIndex).coerceIn(0, CrosshairColorOption.entries.lastIndex),
                                crosshairSizeDp = (sizeDp ?: cur.crosshairSizeDp).coerceIn(32f, 76f),
                                crosshairOpacity = (opacity ?: cur.crosshairOpacity).coerceIn(0.35f, 1f),
                                crosshairOffsetX = (offX ?: cur.crosshairOffsetX).coerceIn(-40, 40),
                                crosshairOffsetY = (offY ?: cur.crosshairOffsetY).coerceIn(-40, 40)
                            )
                        }
                    },
                    onResetConfig = {
                        onUpdateSettings {
                            it.copy(
                                crosshairColorIndex = 0,
                                crosshairSizeDp = 48f,
                                crosshairOpacity = 0.92f,
                                crosshairOffsetX = 0,
                                crosshairOffsetY = 0
                            )
                        }
                    },
                    onToggleEdgeMistouchGuard = { enabled ->
                        onUpdateSettings { it.copy(edgeMistouchGuard = enabled) }
                    },
                    onLaunchAfkDimmer = onLaunchAfkDimmer
                )
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.55f))
                FootstepsAudioProCard(
                    settings = settings,
                    audioFxStatus = audioFxStatus,
                    accentColor = ElectricCyan,
                    animateVisuals = !settings.lowRamOverlayMode,
                    onApplyAudioConfig = onApplyAudioPro,
                    onPlayTestTone = onPlayAudioTestTone
                )
                ProTacticalLaunchStrip(
                    settings = settings,
                    storageHealth = storageHealth,
                    accentColor = LocalTurboAccent.current.accent,
                    compact = false,
                    onOpenStudio = onOpenProStudio,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SettingsCategory.LABS_PLUGINS -> {
            val hubCardShape = remember {
                CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "COMMAND HUBS, LABS & PLUGINS",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                    color = ElectricCyan
                )
                Update13CommandBannerCard(
                    thermalPrediction = thermalPrediction,
                    chargingGuard = chargingGuard,
                    networkRadar = networkRadar,
                    accentColor = LocalTurboAccent.current.accent,
                    ultraLite = settings.lowRamOverlayMode,
                    onOpenCommandHub = onOpenUpdate13Hub,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_update14_studio_btn")
                        .minimumInteractiveComponentSize()
                        .clip(hubCardShape)
                        .background(MidnightSurface.copy(alpha = 0.94f))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.65f), hubCardShape)
                        .clickable { onOpenUpdate14Studio() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Turbo X 1.4 Pro Lab",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "TURBO X 1.4 PRO LAB (NO SHIZUKU)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Downscale • Recorder • Ping Graph • Touch Hz • Eye Filter",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCyan.copy(alpha = 0.16f))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "LAB",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ElectricCyan
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_plugins_btn")
                        .minimumInteractiveComponentSize()
                        .clip(hubCardShape)
                        .background(MidnightSurface.copy(alpha = 0.92f))
                        .border(1.dp, EmeraldBright.copy(alpha = 0.55f), hubCardShape)
                        .clickable { onOpenPlugins() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = "Turbo Plugins",
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "TURBO PLUGINS (${settings.enabledPluginIds.size} ACTIVE)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "1-Tap Game Packs • Boss Timers • Share",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldBright.copy(alpha = 0.16f))
                            .border(1.dp, EmeraldBright.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "OPEN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = EmeraldBright
                        )
                    }
                }
            }
        }

        SettingsCategory.CPU -> {
            CpuSettingsSection(
                settings = settings,
                telemetry = telemetry,
                remainingTurboSeconds = remainingTurboSeconds,
                onUpdateSettings = onUpdateSettings,
                onSelectCpuMode = onSelectCpuMode
            )
        }

        SettingsCategory.PERFORMANCE -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenHyperLab,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_open_hyper_lab_btn")
                    ) {
                        Text(
                            text = "OPEN HYPER-PERFORMANCE LAB (10 TOOLS)",
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ContextualHelpIconButton(
                        contentDescription = "Hyper-Performance Lab Tip",
                        onClick = { activeTipId = "hyper_lab_intro" },
                        modifier = Modifier.testTag("tip_hyper_lab_intro")
                    )
                }
                PerformanceSettingsSection(
                    settings = settings,
                    telemetry = telemetry,
                    engineStatus = performanceStatus,
                    permissions = permissions,
                    actions = performanceActions,
                    perfSuiteState = perfSuiteState
                )
            }
        }

        SettingsCategory.RAM -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STORAGE & MEMORY GUARD",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                        color = EmeraldBright
                    )
                    ContextualHelpIconButton(
                        contentDescription = "Storage Pressure Guard Tip",
                        onClick = { activeTipId = "storage_pressure" },
                        tint = EmeraldBright,
                        modifier = Modifier.testTag("tip_storage_pressure")
                    )
                }
                StoragePressureCleanerCard(
                    health = storageHealth,
                    telemetry = telemetry,
                    lastFreedKb = settings.lastStorageFreedKb,
                    accentColor = EmeraldBright,
                    animateVisuals = !settings.lowRamOverlayMode,
                    onRefreshHealth = onRefreshStorageHealth,
                    onRunPreLaunchClean = onRunPreLaunchStorageClean
                )
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.55f))
                RamSettingsSection(
                    settings = settings,
                    telemetry = telemetry,
                    onUpdateSettings = onUpdateSettings,
                    onBoostRam = onBoostRam,
                    onClearCache = onClearCache
                )
            }
        }

        SettingsCategory.WALLPAPER -> {
            WallpaperSettingsSection(
                settings = settings,
                onSelectWallpaperTheme = onSelectWallpaperTheme
            )
        }

        SettingsCategory.CONTROL_PANEL -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HUD HANDLE & PILL",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                        color = ElectricCyan
                    )
                    ContextualHelpIconButton(
                        contentDescription = "HUD Handle Tip",
                        onClick = { activeTipId = "overlay_hud_handle" },
                        modifier = Modifier.testTag("tip_overlay_hud_handle")
                    )
                }
                ControlPanelSettingSection(
                    selectedLayout = settings.controlPanelLayout,
                    onSelectLayout = { layout -> onUpdateSettings { it.copy(controlPanelLayout = layout) } },
                    selectedPillStyle = settings.floatingPillStyle,
                    onSelectPillStyle = { style -> onUpdateSettings { it.copy(floatingPillStyle = style) } },
                    radialWheelEnabled = settings.radialOverlayWheelEnabled,
                    onToggleRadialWheel = { enabled -> onUpdateSettings { it.copy(radialOverlayWheelEnabled = enabled) } }
                )
            }
        }

        SettingsCategory.GAME_PANEL -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OVERLAY SKINS",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                        color = ElectricCyan
                    )
                    ContextualHelpIconButton(
                        contentDescription = "Overlay Skins Tip",
                        onClick = { activeTipId = "overlay_panel_skins" },
                        modifier = Modifier.testTag("tip_overlay_panel_skins")
                    )
                }
                GamePanelStyleSection(
                    selectedStyle = settings.gamePanelStyle,
                    onSelectStyle = { style -> onUpdateSettings { it.copy(gamePanelStyle = style) } }
                )
            }
        }

        SettingsCategory.OTHER -> {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ADVANCED CONTROLS",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
                        color = ElectricCyan
                    )
                    ContextualHelpIconButton(
                        contentDescription = "X-Space Intro & Audio Tip",
                        onClick = { activeTipId = "xspace_intro_tips" },
                        modifier = Modifier.testTag("tip_xspace_intro_tips")
                    )
                }
                SettingToggleRow(
                    title = "Notification mute mode",
                    checked = settings.notificationMuteMode,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(notificationMuteMode = v) } }
                )
                SettingToggleRow(
                    title = "Do Not Disturb Mode",
                    checked = settings.dndMode,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(dndMode = v) } }
                )
                SettingToggleRow(
                    title = "Lock brightness",
                    checked = settings.lockBrightness,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(lockBrightness = v) } }
                )
                SettingToggleRow(
                    title = "Rotation lock",
                    checked = settings.rotationLock,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(rotationLock = v) } }
                )
                SettingToggleRow(
                    title = "GameMode opening animation",
                    subtitle = "When enabled, the game mode's on/off animation will be enabled.",
                    checked = settings.openingAnimation,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(openingAnimation = v) } }
                )
                SettingToggleRow(
                    title = "GameMode Home Animation",
                    subtitle = "Open all animations in the app including the home page.",
                    checked = settings.homeAnimation,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(homeAnimation = v) } }
                )
                SettingToggleRow(
                    title = "X Space Black Hole Intro",
                    subtitle = "Play the cosmic portal animation when entering X-Game Space.",
                    checked = settings.xSpaceIntroEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(xSpaceIntroEnabled = v) } },
                    testTag = "toggle_x_space_intro"
                )
                SettingToggleRow(
                    title = "X Space Intro Sound Effects",
                    subtitle = "Play synchronized cosmic portal audio during the X Space intro (respects media volume).",
                    checked = settings.xSpaceIntroSoundEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(xSpaceIntroSoundEnabled = v) } },
                    testTag = "toggle_x_space_intro_sound"
                )
                SettingToggleRow(
                    title = "Auto-detect game launch",
                    subtitle = "Automatically apply Turbo Boost and floating HUD when an added game comes to foreground (requires Usage Access).",
                    checked = settings.autoDetectGameLaunch,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoDetectGameLaunch = v) } },
                    testTag = "toggle_auto_detect_game"
                )
                SettingToggleRow(
                    title = "RAM and CPU-saving mode for UI rendering: Game Mode",
                    subtitle = "Enabling this will limit certain animations in the Game Mode Overlay to reduce latency.",
                    checked = settings.lowRamOverlayMode,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(lowRamOverlayMode = v) } }
                )
                SettingToggleRow(
                    title = "Mecha Cockpit Gyro Parallax",
                    subtitle = "Subtle 3D grid depth response to device tilt inside Turbo X Cockpit.",
                    checked = settings.gyroParallaxEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(gyroParallaxEnabled = v) } },
                    testTag = "toggle_gyro_parallax"
                )
            }
        }

        SettingsCategory.TUTORIAL_GUIDE -> {
            TutorialCenterContent(
                settings = settings,
                permissions = permissions,
                onSelectLanguage = { lang -> onUpdateSettings { it.copy(tutorialLanguage = lang) } },
                onReplayOnboarding = onReplayOnboarding,
                onOpenHomeSpotlight = onOpenHomeSpotlight,
                onOpenXSpaceTour = onOpenXSpaceTour,
                onOpenHudGuide = onOpenHudGuide,
                onMissionAction = onStarterMissionAction
            )
        }

        SettingsCategory.ABOUT -> {
            AboutAppSection(
                settings = settings,
                telemetry = telemetry,
                securityAudit = securityAudit,
                onOpenPermissions = onOpenPermissions,
                cloudState = cloudState,
                onCloudSignIn = onCloudSignIn,
                onCloudSignOut = onCloudSignOut,
                onCloudSyncNow = onCloudSyncNow,
                onCloudCopiedUid = onCloudCopiedUid,
                onCloudRedeemCode = onCloudRedeemCode,
                onCloudSubmitBugReport = onCloudSubmitBugReport,
                dailyFreeClaimedToday = dailyFreeClaimedToday,
                onClaimDailyFreeTime = onClaimDailyFreeTime,
                onOpenUserProfile = onOpenUserProfile,
                adRewardCoins = adRewardCoins,
                dailyFreeCoins = dailyFreeCoins,
                onOpenCoinStore = onOpenCoinStore,
                onWatchAdForCoins = onWatchAdForCoins
            )
        }
    }

    if (activeTipId != null) {
        ContextualTipDialog(
            tipId = activeTipId,
            language = settings.tutorialLanguage,
            onSelectLanguage = { lang -> onUpdateSettings { it.copy(tutorialLanguage = lang) } },
            onDismiss = { activeTipId = null }
        )
    }
}

@Composable
private fun CpuSettingsSection(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    remainingTurboSeconds: Long = 0L,
    onUpdateSettings: ((GameTurboSettings) -> GameTurboSettings) -> Unit,
    onSelectCpuMode: (CpuMode) -> Unit = { mode -> onUpdateSettings { it.copy(cpuMode = mode) } }
) {
    val accent = LocalTurboAccent.current.accent
    val ringColor = cpuModeColor(settings.cpuMode, accent)
    val ghzText = String.format(Locale.US, "%.2f", telemetry.cpuFreqMHz / 1000f)
    val mhzText = "${telemetry.cpuFreqMHz}"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Select Format", style = MaterialTheme.typography.titleMedium, color = TextPrimary)

        Row(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CpuFormatCard(
                valueText = ghzText,
                unitText = "GHz",
                ringColor = ringColor,
                selected = settings.cpuUnitFormat == CpuUnitFormat.GHZ,
                accentColor = accent,
                onClick = { onUpdateSettings { it.copy(cpuUnitFormat = CpuUnitFormat.GHZ) } },
                testTag = "cpu_format_ghz",
                modifier = Modifier.weight(1f)
            )
            CpuFormatCard(
                valueText = mhzText,
                unitText = "MHz",
                ringColor = ringColor,
                selected = settings.cpuUnitFormat == CpuUnitFormat.MHZ,
                accentColor = accent,
                onClick = { onUpdateSettings { it.copy(cpuUnitFormat = CpuUnitFormat.MHZ) } },
                testTag = "cpu_format_mhz",
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = settings.cpuMode.description,
            style = MaterialTheme.typography.bodyLarge,
            color = ringColor,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CpuMode.entries.chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowModes.forEach { mode ->
                        val isSelected = settings.cpuMode == mode
                        val isLocked = mode.requiresTurboTime && !settings.isMaxPerfUnlocked()
                        val modeColor = cpuModeColor(mode, accent)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cpu_mode_${mode.name}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) modeColor.copy(alpha = 0.24f) else Color.Transparent)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) modeColor else CyberBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectCpuMode(mode) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (mode.requiresTurboTime) {
                                        Icon(
                                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.Bolt,
                                            contentDescription = if (isLocked) "Unlock with 10 Coins or VIP" else "Max Performance Ready",
                                            tint = if (isSelected) modeColor else if (isLocked) CyberAmber else modeColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) Color.White else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (mode.requiresTurboTime) {
                                    Text(
                                        text = if (isLocked) "10 Coins / VIP" else "Unlocked • SoC Max",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (isLocked) CyberAmber else EmeraldBright,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CpuFormatCard(
    valueText: String,
    unitText: String,
    ringColor: Color,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentColor else Color.White.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        HolographicGaugeRing(
            valueText = valueText,
            unitText = unitText,
            bottomLabel = "CPU",
            ringColor = ringColor
        )
    }
}

@Composable
private fun RamSettingsSection(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    onUpdateSettings: ((GameTurboSettings) -> GameTurboSettings) -> Unit,
    onBoostRam: () -> Unit,
    onClearCache: () -> Unit
) {
    val accent = LocalTurboAccent.current.accent
    var helpDialogTitle by remember { mutableStateOf<String?>(null) }
    var helpDialogBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Customization",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = "Live Memory: ${telemetry.ramAvailableMb} MB free of ${telemetry.ramTotalMb} MB (${telemetry.ramUsedPercent}% used)",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))

        DiscreteSliderRow(
            title = "Background limit: ${BACKGROUND_LIMIT_LABELS[settings.backgroundLimitIndex.coerceIn(0, 4)]}",
            labels = listOf("Def", "0", "1", "2", "3"),
            selectedIndex = settings.backgroundLimitIndex.coerceIn(0, 4),
            description = "Target background process retention profile during Game Mode.",
            accentColor = accent,
            onIndexChange = { idx -> onUpdateSettings { it.copy(backgroundLimitIndex = idx) } },
            onHelpClick = {
                helpDialogTitle = "Background Process Limit"
                helpDialogBody = "Controls how many non-game background apps are retained when Booster runs. 'No background' trims all non-protected background apps; 1-3 keeps the top recent apps active."
            },
            helpTestTag = "ram_bg_limit_help"
        )

        DiscreteSliderRow(
            title = "Cache limit: ${CACHE_LIMIT_LABELS[settings.cacheLimitIndex.coerceIn(0, 2)]}",
            labels = CACHE_LIMIT_LABELS,
            selectedIndex = settings.cacheLimitIndex.coerceIn(0, 2),
            description = "Controls how aggressively temporary app caches are trimmed.",
            accentColor = accent,
            onIndexChange = { idx -> onUpdateSettings { it.copy(cacheLimitIndex = idx) } },
            onHelpClick = {
                helpDialogTitle = "Cache Clearing Policy"
                helpDialogBody = "Default clears internal app/code cache. Minimal also clears external caches and shrinks icon caches. Strict evicts all cached bitmaps and temporary caches."
            },
            helpTestTag = "ram_cache_limit_help"
        )

        Button(
            onClick = onBoostRam,
            colors = ButtonDefaults.buttonColors(containerColor = CyberElevated),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_force_memory_clear")
        ) {
            Text(
                text = "FORCE AUTOMATIC MEMORY CLEARING",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
        Text(
            text = "Clear phone memory. If your phone has 6-24 GB memory, you don't need to enable it continuously.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        Button(
            onClick = onClearCache,
            colors = ButtonDefaults.buttonColors(containerColor = CyberElevated),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_clear_cache")
        ) {
            Text(
                text = "CLEAR CACHE OF ALL APPS",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
        Text(
            text = "Clear temporary app caches, which helps your phone run smoother.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }

    if (helpDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { helpDialogTitle = null },
            containerColor = MidnightSurface,
            title = { Text(helpDialogTitle ?: "", color = TextPrimary) },
            text = { Text(helpDialogBody, color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = { helpDialogTitle = null },
                    modifier = Modifier.testTag("ram_help_dialog_ok")
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun WallpaperSettingsSection(
    settings: GameTurboSettings,
    onSelectWallpaperTheme: (WallpaperTheme, String?) -> Unit
) {
    val accent = LocalTurboAccent.current.accent
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onSelectWallpaperTheme(WallpaperTheme.CUSTOM, uri.toString())
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Select Launcher Theme & Background", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        WallpaperTheme.entries.forEach { theme ->
            val selected = settings.wallpaperTheme == theme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) accent.copy(alpha = 0.18f) else CyberSlate)
                    .border(1.dp, if (selected) accent else CyberBorder, RoundedCornerShape(12.dp))
                    .clickable {
                        if (theme == WallpaperTheme.CUSTOM) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            onSelectWallpaperTheme(theme, null)
                        }
                    }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(theme.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = if (selected) "ACTIVE" else if (theme == WallpaperTheme.CUSTOM) "PICK PHOTO" else "SELECT",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) accent else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun AboutAppSection(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    securityAudit: SecurityAuditReport,
    onOpenPermissions: () -> Unit,
    cloudState: CloudSyncUiState = CloudSyncUiState(),
    onCloudSignIn: () -> Unit = {},
    onCloudSignOut: () -> Unit = {},
    onCloudSyncNow: () -> Unit = {},
    onCloudCopiedUid: () -> Unit = {},
    onCloudRedeemCode: (String) -> Unit = {},
    onCloudSubmitBugReport: (BugReportCategory, BugReportSeverity, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    dailyFreeClaimedToday: Boolean = false,
    onClaimDailyFreeTime: () -> Unit = {},
    onOpenUserProfile: () -> Unit = {},
    adRewardCoins: Int = com.example.data.DEFAULT_AD_REWARD_COINS,
    dailyFreeCoins: Int = com.example.data.DEFAULT_DAILY_FREE_COINS,
    onOpenCoinStore: () -> Unit = {},
    onWatchAdForCoins: () -> Unit = {}
) {
    val accent = LocalTurboAccent.current.accent
    val uriHandler = LocalUriHandler.current
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)
    val privacyPolicyLabel = stringResource(R.string.action_privacy_policy)
    val shortSig = securityAudit.signatureSha256.take(12).ifBlank { "Verified" }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TurboCoinWalletCard(
            settings = settings,
            vipActive = settings.isVipCurrentlyActive(),
            dailyClaimedToday = dailyFreeClaimedToday,
            adRewardCoins = adRewardCoins,
            dailyFreeCoins = dailyFreeCoins,
            onOpenStore = onOpenCoinStore,
            onClaimDailyCoins = onClaimDailyFreeTime,
            onWatchAdForCoins = onWatchAdForCoins
        )
        Button(
            onClick = onOpenUserProfile,
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("settings_open_profile_btn")
        ) {
            Text("Open Gamer Profile & Screen Time", fontWeight = FontWeight.Bold)
        }
        CloudAccountSettingsCard(
            cloudState = cloudState,
            onSignInClick = onCloudSignIn,
            onSignOutClick = onCloudSignOut,
            onSyncNowClick = onCloudSyncNow,
            onCopiedUid = onCloudCopiedUid,
            dailyFreeClaimedToday = dailyFreeClaimedToday,
            onClaimDailyFreeTime = onClaimDailyFreeTime
        )
        RedeemGiftCodeCard(
            cloudState = cloudState,
            onRedeemCode = onCloudRedeemCode
        )
        BugReportCard(
            cloudState = cloudState,
            onSubmitReport = onCloudSubmitBugReport
        )
        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
        Text(
            text = "Turbo X",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = RajdhaniFontFamily),
            color = accent
        )
        Text(
            text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • Cyber HUD & Game Launcher",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
        InfoRow("Device Model", telemetry.deviceModel)
        InfoRow("Android Version", "Android ${telemetry.androidVersion}")
        InfoRow("Processor Cores", "${telemetry.cpuCoreCount} Cores (${telemetry.cpuFreqMHz} MHz)")
        InfoRow("System Memory", "${telemetry.ramTotalMb} MB Total (${telemetry.ramAvailableMb} MB Free)")
        InfoRow("Display Refresh Rate", "${telemetry.displayRefreshRateHz} Hz")
        InfoRow("Graphics Pipeline", telemetry.gpuRenderer)

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
        Text(
            text = "SECURITY SHIELD & INTEGRITY",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily),
            color = if (securityAudit.isSafeForGameplay) Color(0xFF00E676) else accent
        )
        InfoRow(
            "APK & Signature Integrity",
            if (securityAudit.packageIntegrityOk && !securityAudit.repackagedDebuggable) "Verified ($shortSig…)" else "Tamper Alert"
        )
        InfoRow(
            "Anti-Debug & Anti-Hook",
            if (!securityAudit.debuggerDetected && !securityAudit.hookingDetected) "Protected (No Frida/Xposed)" else "Hook / Debug Detected"
        )
        InfoRow(
            "Credit Vault & Anti-Rollback",
            if (securityAudit.clockTamperDetected) "Clock Tamper Blocked" else if (securityAudit.vaultKeystoreBacked) "Keystore AES-256-GCM" else "AES-256-GCM Sealed"
        )
        InfoRow("Network & Backup Policy", "HTTPS-Only TLS • Backup Disabled")

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onOpenPermissions,
            colors = ButtonDefaults.buttonColors(containerColor = accent)
        ) {
            Text("Manage System Permissions")
        }
        OutlinedButton(
            onClick = { runCatching { uriHandler.openUri(privacyPolicyUrl) } },
            modifier = Modifier.testTag("privacy_policy_button")
        ) {
            Text(privacyPolicyLabel, color = TextPrimary)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
