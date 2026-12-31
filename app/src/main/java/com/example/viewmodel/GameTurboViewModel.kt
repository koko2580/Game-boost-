package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.TurboGameApplication
import com.example.ads.UnityAdsManager
import com.example.data.AD_REWARD_DURATION_MS
import com.example.data.DAILY_FREE_TURBO_DURATION_MS
import com.example.firebase.VipStatus
import com.example.data.AudioFxEngineStatus
import com.example.data.BoostStepId
import com.example.data.BoostStepStatus
import com.example.data.ControlPanelLayout
import com.example.data.CpuMode
import com.example.data.CpuUnitFormat
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.FrameDropRiskLevel
import com.example.data.GameAudioEnhancer
import com.example.data.GameSessionRecord
import com.example.data.GameTurboPreferencesRepository
import com.example.data.GameTurboSettings
import com.example.data.GamingOverlayPerfController
import com.example.data.GamingOverlayPerfUiState
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.HyperPerformanceEngine
import com.example.data.InstalledAppInfo
import com.example.data.OneTapBoosterState
import com.example.data.OneTapStepResult
import com.example.data.PerGameEngineProfile
import com.example.data.PerformanceEngineStatus
import com.example.data.PermissionStatus
import com.example.data.RefreshRateGuardEngine
import com.example.data.ScreenColorMode
import com.example.data.StorageCleanPhase
import com.example.data.StorageCleanUiState
import com.example.data.StoragePressureCleaner
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemHardwareController
import com.example.data.TelemetryHistorySample
import com.example.data.WallpaperTheme
import com.example.data.XSpacePreset
import android.net.Uri
import com.example.data.ScreenshotHelper
import com.example.data.AudioRouteLatencyMode
import com.example.data.ChargingGuardSnapshot
import com.example.data.CrosshairSlotProfile
import com.example.data.GameLibraryLayoutMode
import com.example.data.LocalPlaySessionEntry
import com.example.data.MatchSessionReport
import com.example.data.SystemWeeklyUsageRaw
import com.example.data.UserProfileEngine
import com.example.data.UserProfileStatsSnapshot
import com.example.data.NetworkRadarSnapshot
import com.example.data.PerGameAutoRule
import com.example.data.PerGameCustomMeta
import com.example.data.ScreenshotVaultItem
import com.example.data.SoundboardCatalog
import com.example.data.TacticalTimerCatalog
import com.example.data.TacticalTimerItem
import com.example.data.ThermalPredictionSnapshot
import com.example.data.TurboXFullBackupCodec
import com.example.data.Update13AccentPreset
import com.example.data.Update13FeedbackAndSoundboard
import com.example.data.Update13IntelligenceEngine
import com.example.data.DownscalePreset
import com.example.data.GameVisualFilterPreset
import com.example.data.LiveNetworkMonitorSnapshot
import com.example.data.PingProbeSample
import com.example.data.PrivateDnsPreset
import com.example.data.RecorderBitrate
import com.example.data.RecorderFps
import com.example.data.RecorderQuality
import com.example.data.ScreenRecorderUiState
import com.example.data.PERF_CHARGE_HEAT_RESET_C
import com.example.data.PERF_CHARGE_HEAT_TRIGGER_C
import com.example.data.PerfEventCause
import com.example.data.PerfExitSnapshot
import com.example.data.PerfSessionEvent
import com.example.data.PerfSuiteRuntimeState
import com.example.data.PerformanceSuiteCodec
import com.example.data.RecorderCountdown
import com.example.data.RecorderOrientationLock
import com.example.data.RecorderVideoCodec
import com.example.data.RecordingsLibraryRepository
import com.example.data.SavedRecordingItem
import com.example.data.ScreenRecorderBookmarksCodec
import com.example.data.Update14DownscaleEngine
import com.example.data.Update14NetworkAnalyzer
import com.example.network.NetworkGateMonitor
import com.example.security.SecurityAuditReport
import com.example.extreme.ActivationAttemptResult
import com.example.extreme.ExtremePerformanceManager
import com.example.extreme.ExtremeUiState
import com.example.extreme.UnlockStepResult
import com.example.service.GameOverlayService
import com.example.service.PerformanceSessionService
import com.example.service.ScreenCaptureActivity
import com.example.service.ScreenRecorderState
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.provider.Settings
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

sealed interface RewardedAdStep {
    data object Hidden : RewardedAdStep
    data class TimeGatePrompt(
        val targetGameName: String?,
        val launchAfterReward: Boolean,
        val waitingForLoad: Boolean = false,
        val unlockMaxPerfAfterReward: Boolean = false
    ) : RewardedAdStep
    data class ProFeatureUnlockPrompt(
        val featureId: com.example.data.ProFeatureId,
        val waitingForLoad: Boolean = false
    ) : RewardedAdStep
}

class GameTurboViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GameTurboPreferencesRepository(application)
    val hardware = SystemHardwareController(application)
    val isLowRamDevice: Boolean get() = hardware.isLowRamDevice

    val settings: StateFlow<GameTurboSettings> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameTurboSettings()
    )

    private val _telemetry = MutableStateFlow(HardwareTelemetry())
    val telemetry: StateFlow<HardwareTelemetry> = _telemetry.asStateFlow()

    private val _telemetryHistory = MutableStateFlow<List<TelemetryHistorySample>>(emptyList())
    val telemetryHistory: StateFlow<List<TelemetryHistorySample>> = _telemetryHistory.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionStatus())
    val permissions: StateFlow<PermissionStatus> = _permissions.asStateFlow()

    val performanceStatus: StateFlow<PerformanceEngineStatus> = hardware.performanceEngine.status

    private val _securityAudit = MutableStateFlow(SecurityAuditReport())
    val securityAudit: StateFlow<SecurityAuditReport> = _securityAudit.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _appsLoading = MutableStateFlow(true)
    val appsLoading: StateFlow<Boolean> = _appsLoading.asStateFlow()

    val addedGames: StateFlow<List<InstalledAppInfo>> = combine(
        _installedApps,
        settings
    ) { apps, s ->
        apps.filter { it.packageName in s.addedGamePackages }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _brightnessFraction = MutableStateFlow(0.5f)
    val brightnessFraction: StateFlow<Float> = _brightnessFraction.asStateFlow()

    private val _volumeFraction = MutableStateFlow(0.5f)
    val volumeFraction: StateFlow<Float> = _volumeFraction.asStateFlow()

    private val _autoBrightness = MutableStateFlow(false)
    val autoBrightness: StateFlow<Boolean> = _autoBrightness.asStateFlow()

    private val _autoRotate = MutableStateFlow(true)
    val autoRotate: StateFlow<Boolean> = _autoRotate.asStateFlow()

    private val _isStopwatchRunning = MutableStateFlow(false)
    val isStopwatchRunning: StateFlow<Boolean> = _isStopwatchRunning.asStateFlow()

    private val _stopwatchSeconds = MutableStateFlow(0L)
    val stopwatchSeconds: StateFlow<Long> = _stopwatchSeconds.asStateFlow()

    private val _isInAppOverlayOpen = MutableStateFlow(false)
    val isInAppOverlayOpen: StateFlow<Boolean> = _isInAppOverlayOpen.asStateFlow()

    private val _launchingGameName = MutableStateFlow<String?>(null)
    val launchingGameName: StateFlow<String?> = _launchingGameName.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()
    private var statusDismissJob: Job? = null

    private val _sessionHistory = MutableStateFlow<List<GameSessionRecord>>(emptyList())
    val sessionHistory: StateFlow<List<GameSessionRecord>> = _sessionHistory.asStateFlow()

    private val _isOverlayServiceRunning = MutableStateFlow(GameOverlayService.isRunning)
    val isOverlayServiceRunning: StateFlow<Boolean> = _isOverlayServiceRunning.asStateFlow()

    private val unityAdsManager: UnityAdsManager? = (application as? TurboGameApplication)?.unityAdsManager

    val rewardedAdReady: StateFlow<Boolean> =
        unityAdsManager?.rewardedAdReady ?: MutableStateFlow(false).asStateFlow()

    val rewardedAdLoading: StateFlow<Boolean> =
        unityAdsManager?.rewardedAdLoading ?: MutableStateFlow(false).asStateFlow()

    val rewardedAdError: StateFlow<String?> =
        unityAdsManager?.rewardedAdError ?: MutableStateFlow<String?>(null).asStateFlow()

    val rewardedCooldownSeconds: StateFlow<Int> =
        unityAdsManager?.rewardedCooldownSeconds ?: MutableStateFlow(0).asStateFlow()

    private val _remainingTurboSeconds = MutableStateFlow(0L)
    val remainingTurboSeconds: StateFlow<Long> = _remainingTurboSeconds.asStateFlow()

    @Volatile
    private var remoteAdRewardMinutes: Long = 180L
    @Volatile
    private var remoteProUnlockHours: Long = 24L
    @Volatile
    private var remoteRewardEventLabel: String = ""
    @Volatile
    private var remoteAdRewardCoins: Int = com.example.data.DEFAULT_AD_REWARD_COINS
    @Volatile
    private var remoteDailyFreeCoins: Int = com.example.data.DEFAULT_DAILY_FREE_COINS

    private val _adRewardCoinsFlow = MutableStateFlow(com.example.data.DEFAULT_AD_REWARD_COINS)
    val adRewardCoins: StateFlow<Int> = _adRewardCoinsFlow.asStateFlow()

    private val _dailyFreeCoinsFlow = MutableStateFlow(com.example.data.DEFAULT_DAILY_FREE_COINS)
    val dailyFreeCoins: StateFlow<Int> = _dailyFreeCoinsFlow.asStateFlow()

    private val _coinFlashSaleBonusPercent = MutableStateFlow(0)
    val coinFlashSaleBonusPercent: StateFlow<Int> = _coinFlashSaleBonusPercent.asStateFlow()

    private val _coinFlashSaleEndMs = MutableStateFlow(0L)
    val coinFlashSaleEndMs: StateFlow<Long> = _coinFlashSaleEndMs.asStateFlow()

    private val _coinFlashSaleLabel = MutableStateFlow("")
    val coinFlashSaleLabel: StateFlow<String> = _coinFlashSaleLabel.asStateFlow()

    private val _firstPurchaseBonusEnabled = MutableStateFlow(true)
    val firstPurchaseBonusEnabled: StateFlow<Boolean> = _firstPurchaseBonusEnabled.asStateFlow()

    private val _vipStatus = MutableStateFlow(VipStatus())
    val vipStatus: StateFlow<VipStatus> = _vipStatus.asStateFlow()

    @Volatile
    private var maxPerfSessionPaid: Boolean = false
    @Volatile
    private var maxPerfFirstLaunchCovered: Boolean = false

    fun isVipActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        return _vipStatus.value.isCurrentlyActive(nowMs) || settings.value.isVipCurrentlyActive(nowMs)
    }

    fun isMaxPerfUnlocked(nowMs: Long = System.currentTimeMillis()): Boolean {
        return _vipStatus.value.isCurrentlyActive(nowMs) || settings.value.isMaxPerfUnlocked(nowMs)
    }

    fun applyRemoteVipStatus(status: VipStatus) {
        val active = status.isCurrentlyActive()
        _vipStatus.value = status
        val effectiveVip = active || settings.value.coinVipUntilMs > System.currentTimeMillis()
        unityAdsManager?.setVipAdsDisabled(effectiveVip)
        val cur = settings.value
        if (cur.vipActiveCached != active ||
            cur.vipExpiresAtMs != status.expiresAtMs ||
            cur.vipLifetime != status.lifetime ||
            cur.vipLabel != status.label
        ) {
            updateSettings {
                it.copy(
                    vipActiveCached = active,
                    vipExpiresAtMs = if (active) status.expiresAtMs else 0L,
                    vipLifetime = active && status.lifetime,
                    vipLabel = if (active) status.label.take(60) else ""
                )
            }
        }
    }

    fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            .format(java.util.Date(nowMs))
    }

    fun isDailyFreeClaimedToday(nowMs: Long = System.currentTimeMillis()): Boolean {
        return settings.value.lastDailyFreeClaimDateKey == todayDateKey(nowMs)
    }

    fun isDailyCoinClaimedToday(nowMs: Long = System.currentTimeMillis()): Boolean {
        return settings.value.lastDailyCoinClaimDateKey == todayDateKey(nowMs)
    }

    fun claimDailyFreeCoins() {
        val now = System.currentTimeMillis()
        val key = todayDateKey(now)
        val rewardCoins = remoteDailyFreeCoins.coerceIn(5, 500)
        if (settings.value.lastDailyCoinClaimDateKey == key) {
            showStatus("Daily Free +$rewardCoins Coins already claimed today!")
            return
        }
        hardware.audioEnhancer.playTacticalTone()
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            var alreadyClaimed = false
            repo.updateSettings { current ->
                if (current.lastDailyCoinClaimDateKey == key) {
                    alreadyClaimed = true
                    current
                } else {
                    val newBalance = (current.turboCoins + rewardCoins).coerceAtMost(1_000_000)
                    val newTotal = (current.totalCoinsEarned + rewardCoins).coerceAtLeast(newBalance)
                    current.copy(
                        turboCoins = newBalance,
                        totalCoinsEarned = newTotal,
                        lastDailyCoinClaimDateKey = key,
                        lastDailyFreeClaimDateKey = key,
                        coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                            current.coinHistoryJson,
                            delta = rewardCoins,
                            reason = "Daily Free Check-in",
                            timestampMs = now
                        )
                    )
                }
            }
            if (!alreadyClaimed) {
                showStatus("+$rewardCoins Turbo Coins claimed! (Never expires)")
            } else {
                showStatus("Daily Free Coins already claimed today")
            }
        }
    }

    fun grantBonusCoins(amount: Int, reason: String) {
        val safeAmount = amount.coerceIn(1, 100_000)
        val now = System.currentTimeMillis()
        val label = reason.trim().take(60).ifBlank { "Bonus Coins" }
        hardware.audioEnhancer.playTacticalTone()
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            repo.updateSettings { current ->
                val newBalance = (current.turboCoins + safeAmount).coerceAtMost(1_000_000)
                val newTotal = (current.totalCoinsEarned + safeAmount).coerceAtLeast(newBalance)
                current.copy(
                    turboCoins = newBalance,
                    totalCoinsEarned = newTotal,
                    coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                        current.coinHistoryJson,
                        delta = safeAmount,
                        reason = label,
                        timestampMs = now
                    )
                )
            }
            showStatus("+$safeAmount Turbo Coins added ($label)")
        }
    }

    fun grantRedeemedCoinPack(
        code: String,
        baseCoins: Int,
        uid: String,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val safeBase = baseCoins.coerceIn(1, 100_000)
        val cleanCode = code.trim().uppercase().take(32)
        val cleanUid = uid.trim()
        val isStarterCode = cleanCode.startsWith("STARTER")
        val flashPct = if (_coinFlashSaleEndMs.value > nowMs) {
            _coinFlashSaleBonusPercent.value.coerceIn(0, 200)
        } else 0
        val flashExtra = if (flashPct > 0) {
            ((safeBase * flashPct) / 100).coerceAtMost(com.example.data.FLASH_SALE_BONUS_MAX_COINS)
        } else 0
        val firstBonusAllowed = _firstPurchaseBonusEnabled.value && cleanUid.isNotBlank()

        hardware.audioEnhancer.playTacticalTone()
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            var grantedFirstExtra = 0
            var totalGranted = 0
            repo.updateSettings { current ->
                val qualifiesFirst = firstBonusAllowed && cleanUid !in current.firstCoinRedeemClaimedUids
                val firstExtra = if (qualifiesFirst) {
                    safeBase.coerceAtMost(com.example.data.FIRST_PURCHASE_BONUS_MAX_COINS)
                } else 0
                grantedFirstExtra = firstExtra
                totalGranted = safeBase + flashExtra + firstExtra

                val newBalance = (current.turboCoins + totalGranted).coerceAtMost(1_000_000)
                val newTotal = (current.totalCoinsEarned + totalGranted).coerceAtLeast(newBalance)

                var nextHistory = com.example.data.CoinHistoryCodec.append(
                    current.coinHistoryJson,
                    delta = safeBase,
                    reason = "Code $cleanCode",
                    timestampMs = nowMs
                )
                if (flashExtra > 0) {
                    nextHistory = com.example.data.CoinHistoryCodec.append(
                        nextHistory,
                        delta = flashExtra,
                        reason = "Flash Sale +$flashPct% Bonus",
                        timestampMs = nowMs + 1L
                    )
                }
                if (firstExtra > 0) {
                    nextHistory = com.example.data.CoinHistoryCodec.append(
                        nextHistory,
                        delta = firstExtra,
                        reason = "First Redeem 2x Bonus",
                        timestampMs = nowMs + 2L
                    )
                }
                val nextFirstSet = if (qualifiesFirst) {
                    current.firstCoinRedeemClaimedUids + cleanUid
                } else {
                    current.firstCoinRedeemClaimedUids
                }
                val nextStarterSet = if (isStarterCode && cleanUid.isNotBlank()) {
                    current.starterPackClaimedUids + cleanUid
                } else {
                    current.starterPackClaimedUids
                }
                current.copy(
                    turboCoins = newBalance,
                    totalCoinsEarned = newTotal,
                    coinHistoryJson = nextHistory,
                    firstCoinRedeemClaimedUids = nextFirstSet,
                    starterPackClaimedUids = nextStarterSet
                )
            }
            val extras = buildList {
                if (flashExtra > 0) add("+$flashExtra Flash Sale")
                if (grantedFirstExtra > 0) add("+$grantedFirstExtra First 2x")
            }
            val suffix = if (extras.isNotEmpty()) " (${extras.joinToString(", ")})" else ""
            showStatus("+$totalGranted Turbo Coins redeemed$suffix!")
        }
    }

    fun grantGoogleSignInBonusIfEligible(uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return
        if (cleanUid in settings.value.googleSignInBonusClaimedUids) return
        val now = System.currentTimeMillis()
        val bonus = com.example.data.GOOGLE_SIGN_IN_BONUS_COINS
        viewModelScope.launch {
            var granted = false
            repo.updateSettings { current ->
                if (cleanUid in current.googleSignInBonusClaimedUids) {
                    current
                } else {
                    granted = true
                    val newBalance = (current.turboCoins + bonus).coerceAtMost(1_000_000)
                    val newTotal = (current.totalCoinsEarned + bonus).coerceAtLeast(newBalance)
                    current.copy(
                        turboCoins = newBalance,
                        totalCoinsEarned = newTotal,
                        googleSignInBonusClaimedUids = current.googleSignInBonusClaimedUids + cleanUid,
                        coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                            current.coinHistoryJson,
                            delta = bonus,
                            reason = "Google Sign-In Bonus",
                            timestampMs = now
                        )
                    )
                }
            }
            if (granted) {
                hardware.audioEnhancer.playTacticalTone()
                hardware.audioEnhancer.pulseHaptic(true)
                showStatus("+$bonus Turbo Coins! Google Sign-In Bonus received")
            }
        }
    }

    fun purchaseCoinStoreItem(item: com.example.data.CoinStoreItem): Boolean {
        val cur = settings.value
        if (cur.turboCoins < item.coinCost) {
            hardware.audioEnhancer.pulseHaptic(false)
            showStatus("Need ${item.coinCost - cur.turboCoins} more Coins for ${item.shortTitle}")
            return false
        }
        hardware.audioEnhancer.playTacticalTone()
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            var purchased = false
            var newCoinVipUntil = cur.coinVipUntilMs
            repo.updateSettings { current ->
                if (current.turboCoins < item.coinCost) {
                    current
                } else {
                    purchased = true
                    val newBalance = (current.turboCoins - item.coinCost).coerceAtLeast(0)
                    val maxPerfUntil = if (item.grantsMaxPerf) {
                        maxOf(now, current.maxPerfUnlockUntilMs) + item.durationMs
                    } else current.maxPerfUnlockUntilMs
                    val refreshUntil = if (item.grantsRefreshLock) {
                        maxOf(now, current.proRefreshLockUnlockUntilMs) + item.durationMs
                    } else current.proRefreshLockUnlockUntilMs
                    val adpfUntil = if (item.grantsAdpfGuard) {
                        maxOf(now, current.proAdpfGuardUnlockUntilMs) + item.durationMs
                    } else current.proAdpfGuardUnlockUntilMs
                    val vipUntil = if (item.grantsVipNoAds) {
                        maxOf(now, current.coinVipUntilMs) + item.durationMs
                    } else current.coinVipUntilMs
                    newCoinVipUntil = vipUntil
                    current.copy(
                        turboCoins = newBalance,
                        maxPerfUnlockUntilMs = maxPerfUntil,
                        proRefreshLockUnlockUntilMs = refreshUntil,
                        proAdpfGuardUnlockUntilMs = adpfUntil,
                        coinVipUntilMs = vipUntil,
                        coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                            current.coinHistoryJson,
                            delta = -item.coinCost,
                            reason = "Unlocked ${item.shortTitle}",
                            timestampMs = now
                        )
                    )
                }
            }
            if (purchased) {
                if (item.grantsVipNoAds && newCoinVipUntil > now) {
                    unityAdsManager?.setVipAdsDisabled(true)
                }
                if (item.grantsMaxPerf) {
                    activateMaxPerformanceMode(announceUnlocked = false)
                }
                showStatus("${item.title} unlocked with ${item.coinCost} Coins!")
            } else {
                showStatus("Not enough Turbo Coins")
            }
        }
        return true
    }

    fun claimDailyFreeTurboTime() {
        claimDailyFreeCoins()
    }

    fun applyRemoteRewardTuning(
        adRewardMinutes: Long,
        proUnlockHours: Long,
        eventLabel: String
    ) {
        remoteAdRewardMinutes = adRewardMinutes.coerceIn(5L, 240L)
        remoteProUnlockHours = proUnlockHours.coerceIn(1L, 72L)
        remoteRewardEventLabel = eventLabel.trim().take(60)
    }

    fun applyRemoteCoinTuning(
        adCoins: Int,
        dailyCoins: Int
    ) {
        val safeAd = adCoins.coerceIn(5, 500)
        val safeDaily = dailyCoins.coerceIn(5, 500)
        remoteAdRewardCoins = safeAd
        remoteDailyFreeCoins = safeDaily
        _adRewardCoinsFlow.value = safeAd
        _dailyFreeCoinsFlow.value = safeDaily
    }

    fun applyRemoteCoinStoreEvent(
        flashSaleBonusPercent: Int,
        flashSaleEndMs: Long,
        flashSaleLabel: String,
        firstPurchaseBonusEnabled: Boolean
    ) {
        _coinFlashSaleBonusPercent.value = flashSaleBonusPercent.coerceIn(0, 200)
        _coinFlashSaleEndMs.value = flashSaleEndMs.coerceAtLeast(0L)
        _coinFlashSaleLabel.value = flashSaleLabel.trim().take(60)
        _firstPurchaseBonusEnabled.value = firstPurchaseBonusEnabled
    }

    private val _adStep = MutableStateFlow<RewardedAdStep>(RewardedAdStep.Hidden)
    val adStep: StateFlow<RewardedAdStep> = _adStep.asStateFlow()

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    private val _oneTapBooster = MutableStateFlow(OneTapBoosterState())
    val oneTapBooster: StateFlow<OneTapBoosterState> = _oneTapBooster.asStateFlow()

    private var oneTapJob: Job? = null

    private val networkMonitor = NetworkGateMonitor(application)
    val isNetworkConnected: StateFlow<Boolean> = networkMonitor.isConnected

    val extremeManager = ExtremePerformanceManager(application, repo, hardware)
    val extremeUiState: StateFlow<ExtremeUiState> = extremeManager.uiState

    val overlayPerfController = GamingOverlayPerfController(hardware)
    val overlayPerfState: StateFlow<GamingOverlayPerfUiState> = overlayPerfController.uiState

    val hyperPerfEngine = HyperPerformanceEngine(application)
    private val _hyperPerfState = MutableStateFlow(HyperPerfUiState())
    val hyperPerfState: StateFlow<HyperPerfUiState> = _hyperPerfState.asStateFlow()

    private val _perfSuiteState = MutableStateFlow(PerfSuiteRuntimeState())
    val perfSuiteState: StateFlow<PerfSuiteRuntimeState> = _perfSuiteState.asStateFlow()
    private var consecutiveStutterFrames = 0
    private var lastStutterLogMs = 0L
    private var lastThermalLogMs = 0L
    private var lastChargeDimLogMs = 0L

    val storageCleaner = StoragePressureCleaner(application, hardware)
    private val _storageRamHealth = MutableStateFlow(StorageRamHealthSnapshot())
    val storageRamHealth: StateFlow<StorageRamHealthSnapshot> = _storageRamHealth.asStateFlow()

    private val _storageCleanState = MutableStateFlow(StorageCleanUiState())
    val storageCleanState: StateFlow<StorageCleanUiState> = _storageCleanState.asStateFlow()
    private var storageCleanJob: Job? = null

    private val _audioFxStatus = MutableStateFlow(AudioFxEngineStatus())
    val audioFxStatus: StateFlow<AudioFxEngineStatus> = _audioFxStatus.asStateFlow()

    // Update 1.3 BIG UPDATE Engines & Reactive State
    val feedbackAndSoundboard = Update13FeedbackAndSoundboard(application)

    private val _thermalPrediction = MutableStateFlow(ThermalPredictionSnapshot())
    val thermalPrediction: StateFlow<ThermalPredictionSnapshot> = _thermalPrediction.asStateFlow()

    private val _chargingGuard = MutableStateFlow(ChargingGuardSnapshot())
    val chargingGuard: StateFlow<ChargingGuardSnapshot> = _chargingGuard.asStateFlow()

    private val _networkRadar = MutableStateFlow(NetworkRadarSnapshot())
    val networkRadar: StateFlow<NetworkRadarSnapshot> = _networkRadar.asStateFlow()

    private val _matchReports = MutableStateFlow<List<MatchSessionReport>>(emptyList())
    val matchReports: StateFlow<List<MatchSessionReport>> = _matchReports.asStateFlow()

    private val _screenshotVault = MutableStateFlow<List<ScreenshotVaultItem>>(emptyList())
    val screenshotVault: StateFlow<List<ScreenshotVaultItem>> = _screenshotVault.asStateFlow()

    private val _tacticalTimers = MutableStateFlow(TacticalTimerCatalog.defaults())
    val tacticalTimers: StateFlow<List<TacticalTimerItem>> = _tacticalTimers.asStateFlow()

    private val _crosshairSlots = MutableStateFlow(CrosshairSlotProfile.defaultSlots())
    val crosshairSlots: StateFlow<List<CrosshairSlotProfile>> = _crosshairSlots.asStateFlow()

    private val _perGameAutoRules = MutableStateFlow<Map<String, PerGameAutoRule>>(emptyMap())
    val perGameAutoRules: StateFlow<Map<String, PerGameAutoRule>> = _perGameAutoRules.asStateFlow()

    private val _perGameCustomMeta = MutableStateFlow<Map<String, PerGameCustomMeta>>(emptyMap())
    val perGameCustomMeta: StateFlow<Map<String, PerGameCustomMeta>> = _perGameCustomMeta.asStateFlow()

    // Update 1.4 (No Root / No Shizuku) Live Recorder & Continuous Ping Probe
    val recorderState: StateFlow<ScreenRecorderUiState> = ScreenRecorderState.state
    private val recordingsRepo = RecordingsLibraryRepository(application)
    private val _savedRecordings = MutableStateFlow<List<SavedRecordingItem>>(emptyList())
    val savedRecordings: StateFlow<List<SavedRecordingItem>> = _savedRecordings.asStateFlow()

    private val _liveNetSnapshot = MutableStateFlow(LiveNetworkMonitorSnapshot())
    val liveNetSnapshot: StateFlow<LiveNetworkMonitorSnapshot> = _liveNetSnapshot.asStateFlow()
    private val livePingSamples = mutableListOf<PingProbeSample>()
    private var livePingJob: Job? = null

    private val _profileStats = MutableStateFlow(UserProfileStatsSnapshot())
    val profileStats: StateFlow<UserProfileStatsSnapshot> = _profileStats.asStateFlow()
    @Volatile
    private var cachedSystemUsageRaw: SystemWeeklyUsageRaw? = null
    @Volatile
    private var cachedUsageLabels: Map<String, String> = emptyMap()
    @Volatile
    private var cachedLocalPlaySessions: List<LocalPlaySessionEntry> = emptyList()

    private var activeMatchPkg: String? = null
    private var activeMatchName: String? = null
    private var activeMatchStartMs: Long = 0L
    private var activeMatchStartBattery: Int = 80

    private val _showSuperPerfWarningDialog = MutableStateFlow(false)
    val showSuperPerfWarningDialog: StateFlow<Boolean> = _showSuperPerfWarningDialog.asStateFlow()

    private val _superPerfPendingActivateAfterWarning = MutableStateFlow(false)

    private val _activeTutorialModal = MutableStateFlow(com.example.data.TutorialModalType.NONE)
    val activeTutorialModal: StateFlow<com.example.data.TutorialModalType> = _activeTutorialModal.asStateFlow()

    private var lastPingMs: Int? = null
    private var lastJitterMs: Int? = null
    private var lastThermalFlushAtMs: Long = 0L
    private var lastFrameNanos: Long = 0L
    private var frameCountWindow: Int = 0
    private var windowStartNanos: Long = 0L
    @Volatile
    private var measuredFps: Int = 0
    @Volatile
    private var measuredFrameMs: Float = 0f
    @Volatile
    private var cachedKnownPackageNames: List<String> = emptyList()
    private val _isUiActive = MutableStateFlow(true)
    private val createdElapsedMs: Long = android.os.SystemClock.elapsedRealtime()
    private val memoryTrimCallback: (Int) -> Unit = { level ->
        hardware.trimCachesForMemoryPressure(level)
    }

    init {
        (application as? TurboGameApplication)?.registerMemoryTrimListener(memoryTrimCallback)
        viewModelScope.launch {
            val loaded = repo.settingsFlow.first()
            if (!loaded.coinMigrationDone) {
                val nowMs = System.currentTimeMillis()
                val legacyRemMs = (loaded.turboTimeExpiresAtMs - nowMs).coerceAtLeast(0L)
                val legacyHours = (legacyRemMs + 3_599_999L) / 3_600_000L
                val convertedCoins = (legacyHours * com.example.data.LEGACY_HOUR_TO_COINS_RATE.toLong())
                    .coerceAtMost(5000L).toInt()
                repo.updateSettings { current ->
                    if (current.coinMigrationDone) current
                    else if (convertedCoins > 0) {
                        val newBal = (current.turboCoins + convertedCoins).coerceAtMost(1_000_000)
                        val newTotal = (current.totalCoinsEarned + convertedCoins).coerceAtLeast(newBal)
                        current.copy(
                            turboCoins = newBal,
                            totalCoinsEarned = newTotal,
                            coinMigrationDone = true,
                            coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                                current.coinHistoryJson,
                                delta = convertedCoins,
                                reason = "Legacy Time Converted (+${legacyHours}h)",
                                timestampMs = nowMs
                            )
                        )
                    } else {
                        current.copy(coinMigrationDone = true)
                    }
                }
            }
            if (loaded.coinVipUntilMs > System.currentTimeMillis()) {
                unityAdsManager?.setVipAdsDisabled(true)
            }
            _prefsLoaded.value = true
            _audioFxStatus.value = AudioFxEngineStatus(
                engineType = if (loaded.effectSoundEnabled && loaded.eqPreset != EqPreset.OFF) {
                    "Ready (${loaded.eqPreset.label})"
                } else "Standard Bypass",
                activePreset = loaded.eqPreset,
                footstepsBoostDb = loaded.footstepsBoostDb,
                limiterEnabled = loaded.audioLimiterEnabled,
                bandGainsDb = GameAudioEnhancer.computeBandGainsDb(
                    enabled = loaded.effectSoundEnabled,
                    preset = loaded.eqPreset,
                    footstepsBoostDb = loaded.footstepsBoostDb,
                    limiterEnabled = loaded.audioLimiterEnabled
                ),
                hardwareApplied = false
            )
            val (decodedProfiles, lockResult, refreshState) = withContext(Dispatchers.IO) {
                val decoded = PerGameEngineProfile.decodeMap(loaded.perGameProfilesJson)
                val lockPair = if (loaded.wifiLowLatencyLockEnabled) {
                    hyperPerfEngine.setWifiLowLatencyLock(true)
                } else {
                    false to "Released"
                }
                val refresh = hardware.refreshRateGuard.inspectSystemRefreshState(
                    lockEnabled = loaded.systemRefreshLockEnabled,
                    targetHz = loaded.systemRefreshTargetHz
                )
                Triple(decoded, lockPair, refresh)
            }
            val (lockHeld, lockLabel) = lockResult
            _hyperPerfState.value = _hyperPerfState.value.copy(
                perGameProfiles = decodedProfiles,
                wifiLockActive = lockHeld,
                wifiLockModeLabel = lockLabel,
                refreshLockState = refreshState
            )
            val savedSnap = PerformanceSuiteCodec.decodeSnapshot(loaded.perfExitRestoreSnapshot)
            val savedEvents = PerformanceSuiteCodec.decodeSessionEvents(loaded.perfSessionLogJson)
            _perfSuiteState.value = _perfSuiteState.value.copy(
                wifiLockActive = lockHeld,
                wifiLockModeLabel = lockLabel,
                hasRestoreSnapshot = savedSnap != null,
                restoreSnapshotSummary = savedSnap?.summary() ?: "No active snapshot yet",
                lastPipelineSummary = loaded.perfLastPipelineSummary.ifBlank { "Ready — runs before game launch" },
                sessionEvents = savedEvents
            )
            refreshStorageHealth()
            refreshSavedRecordings()
        }
        ScreenRecorderState.onRecordingSaved = { displayName, _, marks ->
            if (marks.isNotEmpty()) {
                val updatedJson = ScreenRecorderBookmarksCodec.putBookmarks(
                    settings.value.v14RecorderBookmarksJson,
                    displayName,
                    marks
                )
                updateSettings { it.copy(v14RecorderBookmarksJson = updatedJson) }
            }
            refreshSavedRecordings()
        }
        viewModelScope.launch(Dispatchers.IO) {
            hardware.isLowRamDevice
            _permissions.value = hardware.checkPermissions()
            _brightnessFraction.value = hardware.getBrightnessFraction()
            _volumeFraction.value = hardware.getVolumeFraction()
            _autoBrightness.value = hardware.isAutoBrightnessEnabled()
            _autoRotate.value = hardware.isAutoRotateEnabled()
        }
        viewModelScope.launch(Dispatchers.Default) {
            hardware.performanceEngine.queryGpuPipelineInfo()
            _securityAudit.value = repo.securityGuard.runSecurityAudit()
        }
        PerformanceSessionService.onExternalStopRequested = {
            deactivateSuperHighPerformance("Stopped via session notification")
        }
        refreshInstalledApps()
        startTelemetryLoop()
        startStopwatchLoop()
        startTurboTimeLoop()
        startTacticalTimersLoop()
        observeUpdate13Settings()
        observeNetworkGate()
        observeExtremeStateSync()
        refreshProfileStats()
    }

    private data class ExtremeSyncTuple(
        val settings: GameTurboSettings,
        val apps: List<InstalledAppInfo>,
        val telemetry: HardwareTelemetry,
        val permissions: PermissionStatus
    )

    private fun observeExtremeStateSync() {
        viewModelScope.launch {
            combine(settings, _installedApps, _telemetry, _permissions) { s, apps, t, perms ->
                ExtremeSyncTuple(s, apps, t, perms)
            }
                .distinctUntilChanged()
                .conflate()
                .collect { (s, apps, t, perms) ->
                    extremeManager.syncState(
                        settings = s,
                        installedApps = apps,
                        telemetry = t,
                        permissions = perms
                    )
                }
        }
    }

    private fun observeNetworkGate() {
        var wasConnected = isNetworkConnected.value
        viewModelScope.launch {
            isNetworkConnected.collect { connected ->
                if (!connected) {
                    _isInAppOverlayOpen.value = false
                    _adStep.value = RewardedAdStep.Hidden
                    stopFloatingOverlayService()
                } else if (!wasConnected) {
                    unityAdsManager?.onNetworkConnected()
                }
                wasConnected = connected
            }
        }
    }

    fun refreshNetworkConnection(forceAdInit: Boolean = false): Boolean {
        val wasOnline = isNetworkConnected.value
        val online = networkMonitor.refreshNow()
        applyNetworkPostCheck(wasOnline = wasOnline, online = online, forceAdInit = forceAdInit)
        return online
    }

    fun refreshNetworkConnectionAsync(forceAdInit: Boolean = false) {
        viewModelScope.launch {
            val wasOnline = isNetworkConnected.value
            val online = withContext(Dispatchers.IO) { networkMonitor.refreshNow() }
            applyNetworkPostCheck(wasOnline = wasOnline, online = online, forceAdInit = forceAdInit)
        }
    }

    private fun applyNetworkPostCheck(wasOnline: Boolean, online: Boolean, forceAdInit: Boolean) {
        if (!online) {
            hardware.audioEnhancer.pulseHaptic(false)
        } else if (!wasOnline) {
            unityAdsManager?.onNetworkConnected()
        } else if (unityAdsManager != null) {
            if (forceAdInit || !unityAdsManager.isSdkInitialized.value) {
                unityAdsManager.initialize(userInitiated = forceAdInit)
            } else if (!unityAdsManager.rewardedAdReady.value) {
                unityAdsManager.ensureRewardedAdReady(forceEvenIfThrottled = forceAdInit)
            }
        }
    }

    fun openNetworkSettings() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        networkMonitor.openInternetSettings()
    }

    fun refreshSecurityAudit(): SecurityAuditReport {
        val report = repo.securityGuard.runSecurityAudit()
        _securityAudit.value = report
        return report
    }

    fun onChoreographerFrame(frameTimeNanos: Long) {
        if (lastFrameNanos > 0L) {
            val deltaNs = (frameTimeNanos - lastFrameNanos).coerceAtLeast(1_000_000L)
            measuredFrameMs = deltaNs / 1_000_000f
            val curSettings = settings.value
            hardware.performanceEngine.reportFrameDurationNanos(deltaNs, curSettings)
            hyperPerfEngine.recordFrameSampleNs(deltaNs)
            if (!_showSplash.value && measuredFrameMs >= 38f) {
                consecutiveStutterFrames++
                val nowMs = System.currentTimeMillis()
                if (consecutiveStutterFrames >= 3 && (nowMs - lastStutterLogMs) >= 20_000L) {
                    lastStutterLogMs = nowMs
                    consecutiveStutterFrames = 0
                    val fpsDrop = (1000f / measuredFrameMs).toInt().coerceAtLeast(1)
                    recordPerfSessionEvent(
                        PerfEventCause.STUTTER,
                        "Frame spike ${measuredFrameMs.toInt()}ms (~${fpsDrop} FPS)"
                    )
                }
            } else {
                consecutiveStutterFrames = 0
            }
        }
        lastFrameNanos = frameTimeNanos
        if (windowStartNanos == 0L) windowStartNanos = frameTimeNanos
        frameCountWindow++
        val elapsedNs = frameTimeNanos - windowStartNanos
        if (elapsedNs >= 500_000_000L) {
            measuredFps = ((frameCountWindow * 1_000_000_000.0) / elapsedNs.toDouble())
                .toInt()
                .coerceIn(1, 144)
            frameCountWindow = 0
            windowStartNanos = frameTimeNanos
        }
    }

    suspend fun syncWindowPerformance(activity: Activity) {
        val t = _telemetry.value
        hardware.performanceEngine.applyProfileAsync(
            settings = settings.value,
            supportedRates = t.supportedRefreshRates,
            activity = activity,
            isInGameLaunch = false,
            batteryPercent = t.batteryPercent,
            isCharging = t.isCharging
        )
    }

    private var lastAutoDetectedPackage: String? = null

    fun refreshPermissionsAndHardware() {
        val cur = settings.value
        viewModelScope.launch(Dispatchers.IO) {
            val perms = hardware.checkPermissions()
            val bright = hardware.getBrightnessFraction()
            val vol = hardware.getVolumeFraction()
            val autoBright = hardware.isAutoBrightnessEnabled()
            val autoRot = hardware.isAutoRotateEnabled()
            val overlayRunning = GameOverlayService.isRunning
            val refreshState = hardware.refreshRateGuard.inspectSystemRefreshState(
                lockEnabled = cur.systemRefreshLockEnabled,
                targetHz = cur.systemRefreshTargetHz
            )
            _permissions.value = perms
            _brightnessFraction.value = bright
            _volumeFraction.value = vol
            _autoBrightness.value = autoBright
            _autoRotate.value = autoRot
            _isOverlayServiceRunning.value = overlayRunning
            _hyperPerfState.value = _hyperPerfState.value.copy(
                refreshLockState = refreshState
            )
            refreshProfileStatsInternal(cur, perms.usageStatsGranted)
        }
    }

    fun checkForegroundGameAutoLaunch() {
        val current = settings.value
        val ownPkg = getApplication<Application>().packageName
        recordReturnedGameSessionIfNeeded()
        if (current.perfAutoRestoreOnExit &&
            activeMatchPkg != null &&
            current.perfExitRestoreSnapshot.isNotBlank() &&
            (System.currentTimeMillis() - activeMatchStartMs) >= 3_000L
        ) {
            restorePreGameSnapshotNow()
        }
        viewModelScope.launch(Dispatchers.IO) {
            val fgPkg = hardware.getForegroundPackageName()
            extremeManager.evaluateForegroundApp(
                foregroundPackage = fgPkg,
                settings = current,
                installedApps = _installedApps.value,
                telemetry = _telemetry.value,
                permissions = _permissions.value,
                knownNonEssentialPackages = _installedApps.value.map { it.packageName }
            )
            if (fgPkg != null && fgPkg !in current.addedGamePackages && fgPkg != ownPkg) {
                lastAutoDetectedPackage = null
            }
            val triggered = SystemHardwareController.evaluateForegroundGameTrigger(
                foregroundPkg = fgPkg,
                lastDetectedPkg = lastAutoDetectedPackage,
                settings = current,
                ownPackage = ownPkg
            ) ?: return@launch
            lastAutoDetectedPackage = triggered
            if (current.autoDndOnEnter || current.dndMode) {
                hardware.setDoNotDisturb(true)
            }
            if (current.muteNotificationsInGame || current.notificationMuteMode) {
                hardware.audioEnhancer.setNotificationMuted(true)
            }
            val t = _telemetry.value
            hardware.performanceEngine.applyProfile(
                settings = current,
                supportedRates = t.supportedRefreshRates,
                isInGameLaunch = true,
                batteryPercent = t.batteryPercent,
                isCharging = t.isCharging
            )
            val overlayGranted = hardware.checkPermissions().overlayGranted
            withContext(Dispatchers.Main) {
                if (overlayGranted && !GameOverlayService.isRunning) {
                    startFloatingOverlayService()
                }
                val appName = addedGames.value.find { it.packageName == triggered }?.appName ?: triggered
                showStatus("Auto-detected $appName: Turbo Boost Active")
            }
        }
    }

    fun completePermissionSetup() {
        viewModelScope.launch {
            repo.updateSettings { it.copy(hasCompletedPermissionSetup = true) }
        }
    }

    fun completeAccountOnboarding() {
        viewModelScope.launch {
            repo.updateSettings { it.copy(hasCompletedAccountOnboarding = true) }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _appsLoading.value = true
            val loaded = hardware.loadLaunchableApps()
            cachedKnownPackageNames = loaded.map { it.packageName }
            _installedApps.value = loaded
            _appsLoading.value = false
            refreshProfileStats()
        }
    }

    fun setUiActive(active: Boolean) {
        if (!active) {
            lastFrameNanos = 0L
            frameCountWindow = 0
            windowStartNanos = 0L
        }
        _isUiActive.value = active
    }

    fun getAppIcon(packageName: String): ImageBitmap? = hardware.getAppIcon(packageName)

    fun peekAppIcon(packageName: String): ImageBitmap? = hardware.peekCachedAppIcon(packageName)

    suspend fun loadAppIconAsync(packageName: String): ImageBitmap? = hardware.loadAppIconAsync(packageName)

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            delay(1_200L)
            var lastRefreshLockConfig: Boolean? = null
            val maxHistorySamples = if (hardware.isLowRamDevice) 20 else 36
            while (true) {
                if (!_isUiActive.value) {
                    _isUiActive.first { it }
                }
                val currentSettings = settings.value
                val mode = currentSettings.cpuMode
                val ping = lastPingMs
                val jitter = lastJitterMs
                val fps = measuredFps
                val frameMs = measuredFrameMs
                val (snapshot, volumeFrac) = withContext(Dispatchers.Default) {
                    val snap = hardware.readHardwareTelemetry(
                        cpuMode = mode,
                        lastPingMs = ping,
                        lastJitterMs = jitter,
                        actualFps = fps,
                        frameTimeMs = frameMs
                    )
                    val vol = hardware.getVolumeFraction()
                    snap to vol
                }
                _telemetry.value = snapshot
                val sample = TelemetryHistorySample(
                    cpuFreqMHz = snapshot.cpuFreqMHz,
                    batteryTempCelsius = snapshot.batteryTempCelsius,
                    actualFps = snapshot.actualFps,
                    frameTimeMs = snapshot.frameTimeMs
                )
                val prevHistory = _telemetryHistory.value
                val trimmedPrev = if (prevHistory.size >= maxHistorySamples) {
                    prevHistory.subList(prevHistory.size - (maxHistorySamples - 1), prevHistory.size)
                } else {
                    prevHistory
                }
                val updatedHistory = trimmedPrev + sample
                _telemetryHistory.value = updatedHistory
                _thermalPrediction.value = Update13IntelligenceEngine.evaluateThermalPrediction(
                    currentTempC = snapshot.batteryTempCelsius,
                    history = updatedHistory,
                    isCharging = snapshot.isCharging
                )
                _chargingGuard.value = Update13IntelligenceEngine.evaluateChargingGuard(snapshot)
                _networkRadar.value = Update13IntelligenceEngine.evaluateNetworkRadar(snapshot)
                _volumeFraction.value = volumeFrac
                _isOverlayServiceRunning.value = GameOverlayService.isRunning

                if (currentSettings.autoPerformanceOptimization) {
                    val decision = withContext(Dispatchers.Default) {
                        hardware.performanceEngine.evaluateAutoPerformance(
                            batteryPercent = snapshot.batteryPercent,
                            isCharging = snapshot.isCharging
                        )
                    }
                    if (currentSettings.cpuMode != decision.recommendedCpuMode ||
                        currentSettings.sustainedPerformanceMode != decision.recommendSustained
                    ) {
                        repo.updateSettings { s ->
                            if (!s.autoPerformanceOptimization) s
                            else s.copy(
                                cpuMode = decision.recommendedCpuMode,
                                sustainedPerformanceMode = decision.recommendSustained
                            )
                        }
                    }
                }
                val installedSnapshot = _installedApps.value
                if (extremeManager.isSessionActive || extremeManager.selectedGameMonitor.hasUsageAccess()) {
                    val fg = withContext(Dispatchers.IO) { hardware.getForegroundPackageName() }
                    if (fg != null && (extremeManager.isSessionActive || currentSettings.superPerfAutoStartOnLaunch)) {
                        extremeManager.evaluateForegroundApp(
                            foregroundPackage = fg,
                            settings = currentSettings,
                            installedApps = installedSnapshot,
                            telemetry = snapshot,
                            permissions = _permissions.value,
                            knownNonEssentialPackages = cachedKnownPackageNames
                        )
                    }
                    extremeManager.evaluateThermalTick(
                        settings = currentSettings,
                        installedApps = installedSnapshot,
                        telemetry = snapshot,
                        permissions = _permissions.value
                    )
                } else {
                    extremeManager.syncState(
                        settings = currentSettings,
                        installedApps = installedSnapshot,
                        telemetry = snapshot,
                        permissions = _permissions.value
                    )
                }
                overlayPerfController.refreshDiagnostics(
                    settings = currentSettings,
                    telemetry = snapshot,
                    perfStatus = hardware.performanceEngine.status.value
                )
                val curHyper = _hyperPerfState.value
                val (bwChPair, nextRefreshLock, nextFrameStability) = withContext(Dispatchers.IO) {
                    val bw = hyperPerfEngine.sampleBandwidthGuard(
                        enabled = currentSettings.bandwidthGuardEnabled,
                        protectedPackages = currentSettings.addedGamePackages
                    )
                    val ch = hyperPerfEngine.evaluateChargeHeatBalance(
                        enabled = currentSettings.chargeHeatBalancerEnabled,
                        telemetry = snapshot,
                        headroomSeconds = hardware.performanceEngine.status.value.thermalHeadroomSeconds,
                        requestedTargetFps = maxOf(currentSettings.frameRateTarget, currentSettings.fpsGameTarget)
                    )
                    val refreshLock = if (currentSettings.systemRefreshLockEnabled ||
                        lastRefreshLockConfig != currentSettings.systemRefreshLockEnabled
                    ) {
                        lastRefreshLockConfig = currentSettings.systemRefreshLockEnabled
                        hardware.refreshRateGuard.inspectSystemRefreshState(
                            lockEnabled = currentSettings.systemRefreshLockEnabled,
                            targetHz = currentSettings.systemRefreshTargetHz
                        )
                    } else {
                        curHyper.refreshLockState
                    }
                    val stability = if (!_showSplash.value) {
                        hyperPerfEngine.snapshotFrameStability(
                            targetFps = currentSettings.frameRateTarget.coerceAtLeast(60),
                            tempCelsius = snapshot.batteryTempCelsius,
                            ramUsedPercent = snapshot.ramUsedPercent
                        )
                    } else {
                        curHyper.frameStability
                    }
                    Triple(bw to ch, refreshLock, stability)
                }
                val (bwReport, chAdvice) = bwChPair
                _hyperPerfState.value = curHyper.copy(
                    bandwidthReport = bwReport,
                    chargeHeatAdvice = chAdvice,
                    refreshLockState = nextRefreshLock,
                    frameStability = nextFrameStability
                )
                evaluateThermalAutoFlushIfNeeded(snapshot.batteryTempCelsius)
                evaluatePerfSuiteGuards(
                    s = currentSettings,
                    t = snapshot,
                    headroomSeconds = hardware.performanceEngine.status.value.thermalHeadroomSeconds
                )
                val intervalMs = when {
                    _hyperPerfState.value.selfThrottleYieldActive && currentSettings.selfThrottleInGameEnabled -> 5500L
                    extremeManager.backgroundOptimizer.turboWorkloadsThrottled.value -> 4000L
                    hardware.isLowRamDevice -> 2800L
                    else -> 1800L
                }
                delay(intervalMs)
            }
        }
    }

    private fun startStopwatchLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (_isStopwatchRunning.value) {
                    _stopwatchSeconds.value += 1L
                }
            }
        }
    }

    private fun startTurboTimeLoop() {
        var maxObservedWallMs = System.currentTimeMillis()
        viewModelScope.launch {
            settings.collect { s ->
                val rem = computeRemainingSeconds(s.turboTimeExpiresAtMs)
                _remainingTurboSeconds.value = rem
            }
        }
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                val rem: Long = if (now + 60_000L < maxObservedWallMs) {
                    // System clock jumped backward during active session: re-verify against sealed vault
                    val checked = repo.getRemainingTurboSecondsChecked()
                    _remainingTurboSeconds.value = checked
                    refreshSecurityAudit()
                    showStatus("Clock tamper detected — using verified Turbo timer")
                    checked
                } else {
                    if (now > maxObservedWallMs) maxObservedWallMs = now
                    val computed = computeRemainingSeconds(settings.value.turboTimeExpiresAtMs)
                    _remainingTurboSeconds.value = computed
                    computed
                }
                if (!isMaxPerfUnlocked(now) && !maxPerfSessionPaid && _prefsLoaded.value) {
                    if (settings.value.cpuMode == CpuMode.MAX_PERFORMANCE) {
                        hardware.performanceEngine.setClockGuardWakeLock(false)
                        updateSettings { s ->
                            if (s.cpuMode == CpuMode.MAX_PERFORMANCE) {
                                s.copy(cpuMode = CpuMode.ACCELERATION)
                            } else {
                                s
                            }
                        }
                        showStatus("Max Performance pass ended — switched to Performance mode")
                    }
                }
                if (_prefsLoaded.value && settings.value.coinVipUntilMs > 0L && !isVipActive(now)) {
                    unityAdsManager?.setVipAdsDisabled(false)
                }
                if (settings.value.turboCoins < 60 && isNetworkConnected.value) {
                    unityAdsManager?.ensureRewardedAdReady()
                }
                delay(1000L)
            }
        }
    }

    private fun computeRemainingSeconds(expiresAtMs: Long): Long {
        if (repo.lastVaultTamperDetected) return 0L
        val diffMs = expiresAtMs - System.currentTimeMillis()
        return if (diffMs <= 0L) 0L else (diffMs + 999L) / 1000L
    }

    fun openWatchAdPrompt(
        targetGameName: String? = null,
        launchAfterReward: Boolean = false,
        unlockMaxPerfAfterReward: Boolean = false
    ) {
        hardware.audioEnhancer.pulseHaptic(false)
        unityAdsManager?.ensureRewardedAdReady(forceEvenIfThrottled = true)
        _adStep.value = RewardedAdStep.TimeGatePrompt(
            targetGameName = targetGameName,
            launchAfterReward = launchAfterReward,
            waitingForLoad = false,
            unlockMaxPerfAfterReward = unlockMaxPerfAfterReward
        )
    }

    fun retryLoadRewardedAd() {
        val manager = unityAdsManager ?: return
        manager.forceReloadRewardedAd()
    }

    private suspend fun awaitRewardedAdReady(
        manager: UnityAdsManager,
        timeoutMs: Long = 14_000L
    ): Boolean {
        if (manager.rewardedAdReady.value) return true
        // Give forceReloadRewardedAd a brief chance to flip loading state before observing completion.
        var sawLoading = manager.rewardedAdLoading.value
        val result = withTimeoutOrNull(timeoutMs) {
            kotlinx.coroutines.flow.combine(
                manager.rewardedAdReady,
                manager.rewardedAdLoading
            ) { ready, loading ->
                if (loading) sawLoading = true
                ready to loading
            }.first { (ready, loading) ->
                ready || (sawLoading && !loading)
            }.first
        }
        return result == true || manager.rewardedAdReady.value
    }

    fun watchRealRewardedAd(activity: Activity?) {
        val currentStep = _adStep.value
        if (currentStep !is RewardedAdStep.TimeGatePrompt &&
            currentStep !is RewardedAdStep.ProFeatureUnlockPrompt
        ) return
        if (activity == null || unityAdsManager == null) {
            showStatus("Ad service unavailable — please try again shortly")
            return
        }
        hardware.audioEnhancer.pulseHaptic(false)

        if (currentStep is RewardedAdStep.ProFeatureUnlockPrompt) {
            if (unityAdsManager.rewardedAdReady.value) {
                showLoadedProFeatureAd(activity, currentStep.featureId)
            } else {
                _adStep.value = currentStep.copy(waitingForLoad = true)
                unityAdsManager.forceReloadRewardedAd()
                viewModelScope.launch {
                    val ready = awaitRewardedAdReady(unityAdsManager, timeoutMs = 14_000L)
                    val activeStep = _adStep.value as? RewardedAdStep.ProFeatureUnlockPrompt
                    if (activeStep != null && activeStep.waitingForLoad) {
                        if (ready && !activity.isFinishing && !activity.isDestroyed) {
                            showLoadedProFeatureAd(activity, activeStep.featureId)
                        } else {
                            _adStep.value = activeStep.copy(waitingForLoad = false)
                            showStatus(
                                unityAdsManager.rewardedAdError.value
                                    ?: "Ad is still preparing — tap Retry in a moment"
                            )
                        }
                    }
                }
            }
            return
        }

        val timeStep = currentStep as RewardedAdStep.TimeGatePrompt
        if (unityAdsManager.rewardedAdReady.value) {
            showLoadedRewardedAd(
                activity = activity,
                launchAfterReward = timeStep.launchAfterReward,
                unlockMaxPerfAfterReward = timeStep.unlockMaxPerfAfterReward,
                targetGameName = timeStep.targetGameName
            )
        } else {
            _adStep.value = timeStep.copy(waitingForLoad = true)
            unityAdsManager.forceReloadRewardedAd()
            viewModelScope.launch {
                val ready = awaitRewardedAdReady(unityAdsManager, timeoutMs = 14_000L)
                val activeStep = _adStep.value as? RewardedAdStep.TimeGatePrompt
                if (activeStep != null && activeStep.waitingForLoad) {
                    if (ready && !activity.isFinishing && !activity.isDestroyed) {
                        showLoadedRewardedAd(
                            activity = activity,
                            launchAfterReward = activeStep.launchAfterReward,
                            unlockMaxPerfAfterReward = activeStep.unlockMaxPerfAfterReward,
                            targetGameName = activeStep.targetGameName
                        )
                    } else {
                        _adStep.value = activeStep.copy(waitingForLoad = false)
                        showStatus(
                            unityAdsManager.rewardedAdError.value
                                ?: "Ad is still preparing — tap Retry in a moment"
                        )
                    }
                }
            }
        }
    }

    fun skipAdAndLaunchSelectedGame() {
        _adStep.value = RewardedAdStep.Hidden
        launchSelectedGame()
    }

    private fun showLoadedRewardedAd(
        activity: Activity,
        launchAfterReward: Boolean,
        unlockMaxPerfAfterReward: Boolean = false,
        targetGameName: String? = null
    ) {
        val manager = unityAdsManager ?: return
        _adStep.value = RewardedAdStep.Hidden
        manager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                grantOneHourReward(launchAfterReward, unlockMaxPerfAfterReward)
            },
            onClosedWithoutReward = {
                showStatus("Watch the full ad to earn +$remoteAdRewardCoins Turbo Coins")
            },
            onNotReady = {
                _adStep.value = RewardedAdStep.TimeGatePrompt(
                    targetGameName = targetGameName ?: if (unlockMaxPerfAfterReward) "Max Performance" else null,
                    launchAfterReward = launchAfterReward,
                    waitingForLoad = false,
                    unlockMaxPerfAfterReward = unlockMaxPerfAfterReward
                )
                showStatus("Reloading Unity Rewarded Ad — tap again in a second")
            }
        )
    }

    private fun grantOneHourReward(
        launchAfterReward: Boolean,
        unlockMaxPerfAfterReward: Boolean = false
    ) {
        val audit = refreshSecurityAudit()
        if (!audit.isSafeForGameplay) {
            showStatus("Security check failed: ${audit.reasons.firstOrNull() ?: "Tampered environment"}")
            return
        }
        hardware.audioEnhancer.playTacticalTone()
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val earnedCoins = remoteAdRewardCoins.coerceIn(5, 500)
            repo.updateSettings { current ->
                val newBalance = (current.turboCoins + earnedCoins).coerceAtMost(1_000_000)
                val newTotal = (current.totalCoinsEarned + earnedCoins).coerceAtLeast(newBalance)
                val newMaxPerfUntil = if (unlockMaxPerfAfterReward) {
                    maxOf(now, current.maxPerfUnlockUntilMs) + 24L * 3_600_000L
                } else {
                    current.maxPerfUnlockUntilMs
                }
                current.copy(
                    turboCoins = newBalance,
                    totalCoinsEarned = newTotal,
                    adsWatchedCount = current.adsWatchedCount + 1,
                    maxPerfUnlockUntilMs = newMaxPerfUntil,
                    coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                        current.coinHistoryJson,
                        delta = earnedCoins,
                        reason = if (unlockMaxPerfAfterReward) "Rewarded Ad (+24h Max Perf)" else "Rewarded Ad Bonus",
                        timestampMs = now
                    )
                )
            }
            if (unlockMaxPerfAfterReward) {
                activateMaxPerformanceMode(announceUnlocked = true)
            } else {
                val eventSuffix = if (remoteRewardEventLabel.isNotBlank()) " • $remoteRewardEventLabel" else ""
                showStatus("+$earnedCoins Turbo Coins earned! (Never expires)$eventSuffix")
            }
            if (launchAfterReward) {
                val s = settings.value
                val pkg = s.selectedGamePackage ?: addedGames.value.firstOrNull()?.packageName
                if (pkg != null) {
                    launchGamePackage(pkg, s)
                }
            }
        }
    }

    fun isProFeatureUnlocked(
        featureId: com.example.data.ProFeatureId,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (isVipActive(nowMs)) return true
        val cur = settings.value
        val expires = when (featureId) {
            com.example.data.ProFeatureId.HIGH_REFRESH_LOCK -> cur.proRefreshLockUnlockUntilMs
            com.example.data.ProFeatureId.ADPF_THERMAL_GUARD -> cur.proAdpfGuardUnlockUntilMs
        }
        return expires > nowMs
    }

    fun requestProFeatureUnlock(featureId: com.example.data.ProFeatureId) {
        if (isVipActive()) {
            hardware.audioEnhancer.pulseHaptic(true)
            when (featureId) {
                com.example.data.ProFeatureId.HIGH_REFRESH_LOCK -> toggleSystemRefreshLock(true)
                com.example.data.ProFeatureId.ADPF_THERMAL_GUARD -> toggleAdpfContinuousGuard(true)
            }
            return
        }
        hardware.audioEnhancer.pulseHaptic(false)
        unityAdsManager?.ensureRewardedAdReady(forceEvenIfThrottled = true)
        _adStep.value = RewardedAdStep.ProFeatureUnlockPrompt(featureId = featureId)
    }

    fun toggleProRefreshLockFromSettings(enable: Boolean) {
        if (enable && !isProFeatureUnlocked(com.example.data.ProFeatureId.HIGH_REFRESH_LOCK)) {
            requestProFeatureUnlock(com.example.data.ProFeatureId.HIGH_REFRESH_LOCK)
            return
        }
        toggleSystemRefreshLock(enable)
    }

    fun toggleProAdpfGuardFromSettings(enable: Boolean) {
        if (enable && !isProFeatureUnlocked(com.example.data.ProFeatureId.ADPF_THERMAL_GUARD)) {
            requestProFeatureUnlock(com.example.data.ProFeatureId.ADPF_THERMAL_GUARD)
            return
        }
        toggleAdpfContinuousGuard(enable)
    }

    private fun showLoadedProFeatureAd(
        activity: Activity,
        featureId: com.example.data.ProFeatureId
    ) {
        val manager = unityAdsManager ?: return
        _adStep.value = RewardedAdStep.Hidden
        manager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                grantProFeatureReward(featureId)
            },
            onClosedWithoutReward = {
                showStatus("Watch the full ad to unlock ${featureId.title} for 24h")
            },
            onNotReady = {
                _adStep.value = RewardedAdStep.ProFeatureUnlockPrompt(
                    featureId = featureId,
                    waitingForLoad = false
                )
                showStatus("Reloading Unity Rewarded Ad — tap again in a second")
            }
        )
    }

    fun grantProFeatureReward(featureId: com.example.data.ProFeatureId) {
        val audit = refreshSecurityAudit()
        if (!audit.isSafeForGameplay) {
            showStatus("Security check failed: ${audit.reasons.firstOrNull() ?: "Tampered environment"}")
            return
        }
        hardware.audioEnhancer.playTacticalTone()
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val unlockHours = remoteProUnlockHours.coerceIn(1L, 72L)
            val unlockMs = unlockHours * 3_600_000L
            repo.updateSettings { current ->
                when (featureId) {
                    com.example.data.ProFeatureId.HIGH_REFRESH_LOCK -> {
                        val base = maxOf(now, current.proRefreshLockUnlockUntilMs)
                        current.copy(
                            proRefreshLockUnlockUntilMs = base + unlockMs,
                            adsWatchedCount = current.adsWatchedCount + 1
                        )
                    }
                    com.example.data.ProFeatureId.ADPF_THERMAL_GUARD -> {
                        val base = maxOf(now, current.proAdpfGuardUnlockUntilMs)
                        current.copy(
                            proAdpfGuardUnlockUntilMs = base + unlockMs,
                            adsWatchedCount = current.adsWatchedCount + 1
                        )
                    }
                }
            }
            when (featureId) {
                com.example.data.ProFeatureId.HIGH_REFRESH_LOCK -> {
                    toggleSystemRefreshLock(true)
                    showStatus("${featureId.title} unlocked for ${unlockHours}h!")
                }
                com.example.data.ProFeatureId.ADPF_THERMAL_GUARD -> {
                    toggleAdpfContinuousGuard(true)
                    showStatus("${featureId.title} unlocked for ${unlockHours}h!")
                }
            }
        }
    }

    fun grantAdminBonusTurboTime(minutes: Long, reason: String) {
        val clampedMinutes = minutes.coerceIn(1L, 1440L)
        val bonusMs = clampedMinutes * 60_000L
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            var newExpiresAt = now + bonusMs
            repo.updateSettings { current ->
                val base = maxOf(now, current.turboTimeExpiresAtMs)
                newExpiresAt = base + bonusMs
                current.copy(turboTimeExpiresAtMs = newExpiresAt)
            }
            _remainingTurboSeconds.value = computeRemainingSeconds(newExpiresAt)
            val label = if (reason.isNotBlank()) " ($reason)" else ""
            showStatus("+${clampedMinutes}m Turbo Time added by Admin$label")
        }
    }

    fun maybeShowInterstitial(activity: Activity?, onComplete: () -> Unit = {}) {
        if (activity == null || unityAdsManager == null) {
            onComplete()
            return
        }
        unityAdsManager.showInterstitialIfReady(activity, onComplete)
    }

    fun suppressAppOpenForExternalFlow() {
        unityAdsManager?.suppressForegroundAdTemporarily()
    }

    fun dismissAdDialog() {
        _adStep.value = RewardedAdStep.Hidden
    }

    fun markSplashComplete() {
        _showSplash.value = false
    }

    fun toggleStopwatch() {
        hardware.audioEnhancer.pulseHaptic(false)
        _isStopwatchRunning.value = !_isStopwatchRunning.value
    }

    fun resetStopwatch() {
        _isStopwatchRunning.value = false
        _stopwatchSeconds.value = 0L
    }

    fun updateSettings(transform: (GameTurboSettings) -> GameTurboSettings) {
        viewModelScope.launch {
            val prev = settings.value
            repo.updateSettings(transform)
            // Apply immediate side-effects when relevant settings change
            val next = transform(prev)
            if (next.rotationLock != prev.rotationLock) {
                hardware.setAutoRotate(!next.rotationLock)
                _autoRotate.value = !next.rotationLock
            }
            if (next.lockBrightness != prev.lockBrightness) {
                if (next.lockBrightness) {
                    hardware.setAutoBrightness(false)
                    hardware.setBrightnessFraction(_brightnessFraction.value)
                    _autoBrightness.value = false
                }
            }
            if (next.notificationMuteMode != prev.notificationMuteMode) {
                hardware.audioEnhancer.setNotificationMuted(next.notificationMuteMode)
            }
            if (next.dndMode != prev.dndMode) {
                hardware.setDoNotDisturb(next.dndMode)
            }
            if (next.xSpaceIntroEnabled && !prev.xSpaceIntroEnabled) {
                hasPlayedXSpaceIntroInSession = false
            }
            val t = _telemetry.value
            hardware.performanceEngine.applyProfile(
                settings = next,
                supportedRates = t.supportedRefreshRates,
                batteryPercent = t.batteryPercent,
                isCharging = t.isCharging
            )
        }
    }

    fun setFpsGameTarget(targetFps: Int) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(fpsGameTarget = targetFps) }
        val maxSupported = _telemetry.value.supportedRefreshRates.maxOrNull() ?: 60
        showStatus(
            if (targetFps == 0) "FPS Game Target: Auto"
            else "FPS Game Target: ${targetFps}Hz (Panel max ${maxSupported}Hz)"
        )
    }

    fun setFrameRateTarget(targetHz: Int) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(frameRateTarget = targetHz) }
        val maxSupported = _telemetry.value.supportedRefreshRates.maxOrNull() ?: 60
        val note = if (targetHz > maxSupported) " (Panel max ${maxSupported}Hz)" else ""
        showStatus("Display Frame Rate: ${targetHz}Hz$note")
    }

    fun setSlidingFrictionIndex(index: Int) {
        updateSettings { it.copy(slidingFrictionIndex = index) }
        val factor = com.example.data.SLIDING_FRICTION_FACTORS[index.coerceIn(0, com.example.data.SLIDING_FRICTION_FACTORS.lastIndex)]
        val label = com.example.data.SLIDING_FRICTION_LABELS[index.coerceIn(0, com.example.data.SLIDING_FRICTION_LABELS.lastIndex)]
        showStatus("Sliding Friction: $label (Glide x${String.format(java.util.Locale.US, "%.2f", factor)})")
    }

    fun setScrollingSensitivity(value: Int) {
        updateSettings { it.copy(scrollingSensitivity = value.coerceIn(-7, 7)) }
        val pointerOk = hardware.checkPermissions().writeSettingsGranted
        val sign = if (value > 0) "+$value" else "$value"
        showStatus(
            if (pointerOk) "Scrolling Sensitivity $sign applied to touch & pointer"
            else "Scrolling Sensitivity $sign (App & Overlay active)"
        )
    }

    fun setEnhanceTouchSensitivity(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(enhanceTouchSensitivity = enabled) }
        showStatus(
            if (enabled) "Touch Sensitivity Enhanced (Unbuffered +18%)"
            else "Standard Touch Sensitivity"
        )
    }

    fun setReduceTouchLatency(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(reduceTouchLatency = enabled) }
        showStatus(
            if (enabled) "Unbuffered Touch Dispatch & Display Thread Priority ON"
            else "Standard Touch Latency"
        )
    }

    fun setIncreaseCpuPerformance(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enabled)
        updateSettings {
            it.copy(
                increaseCpuPerformance = enabled,
                cpuMode = if (enabled) CpuMode.ACCELERATION else it.cpuMode
            )
        }
        if (enabled) {
            viewModelScope.launch {
                val cur = settings.value
                val res = hardware.performRealMemoryBoost(
                    protectedPackages = cur.addedGamePackages,
                    allKnownPackages = _installedApps.value.map { it.packageName },
                    backgroundLimitIndex = cur.backgroundLimitIndex,
                    cacheLimitIndex = cur.cacheLimitIndex
                )
                showStatus("CPU Boost Active (ADPF) • Freed ${res.freedMb} MB")
            }
        } else {
            showStatus("CPU Performance Boost Off")
        }
    }

    fun setIncreaseGpuPerformance(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enabled)
        updateSettings { it.copy(increaseGpuPerformance = enabled) }
        showStatus(
            if (enabled) "GPU Performance Boost + Hardware Color Pipeline Active"
            else "GPU Performance Boost Off"
        )
    }

    fun setForceGpuOpenGl(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings {
            it.copy(
                forceGpuOpenGl = enabled,
                enableSkiaVulkan = if (enabled) false else it.enableSkiaVulkan
            )
        }
        showStatus(
            if (enabled) "UI Pipeline: Force GPU (OpenGL ES) enabled"
            else "UI Pipeline: System Default"
        )
    }

    fun setEnableSkiaVulkan(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        val gpuInfo = hardware.performanceEngine.queryGpuPipelineInfo()
        if (enabled && !gpuInfo.vulkanSupported) {
            updateSettings { it.copy(enableSkiaVulkan = false) }
            showStatus("Vulkan hardware not supported on this device")
            return
        }
        updateSettings {
            it.copy(
                enableSkiaVulkan = enabled,
                forceGpuOpenGl = if (enabled) false else it.forceGpuOpenGl
            )
        }
        showStatus(
            if (enabled) "UI Pipeline: Skia (${gpuInfo.vulkanVersionLabel}) prioritized"
            else "Skia Vulkan override Off"
        )
    }

    fun setHighPerfFpsControl(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enabled)
        updateSettings { it.copy(highPerfFpsControl = enabled) }
        val maxPanel = _telemetry.value.supportedRefreshRates.maxOrNull() ?: 60
        showStatus(
            if (enabled) "High Perf FPS Control Locked (${maxOf(settings.value.frameRateTarget, settings.value.fpsGameTarget, maxPanel)}Hz target)"
            else "High Perf FPS Control Off"
        )
    }

    fun openDeveloperRenderingOptions() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        val openedDev = hardware.performanceEngine.openDeveloperRenderingOptions()
        if (!openedDev) {
            showStatus("Enable Developer Options in About Phone -> Tap Build Number 7x")
        }
    }

    fun setOptimizeFramePacing(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(optimizeFramePacing = enabled) }
        showStatus(
            if (enabled) "Frame Pacing Optimization & Minimal Post-Processing ON"
            else "Frame Pacing Optimization Off"
        )
    }

    fun setEnableAdpfHints(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(enableAdpfHints = enabled) }
        val adpfStatus = hardware.performanceEngine.status.value
        showStatus(
            when {
                !enabled -> "ADPF PerformanceHintManager Disabled"
                adpfStatus.adpfSupported -> "ADPF Performance Hints Enabled"
                else -> "ADPF Preference Saved (Requires Android 12+ PowerHAL)"
            }
        )
    }

    fun setDisablePowerSavingInGame(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(disablePowerSavingInGame = enabled) }
        val saverOn = hardware.performanceEngine.isBatterySaverActive()
        showStatus(
            when {
                enabled && saverOn -> "Battery Saver is ON! Tap Power Settings below to disable for full FPS"
                enabled -> "Gaming Battery Saver Guard Armed"
                else -> "Battery Saver Guard Off"
            }
        )
    }

    fun openPowerSaverSettings() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.performanceEngine.openPowerSaverSettings()) {
            showStatus("Open Device Settings -> Battery to disable Battery Saver")
        }
    }

    fun setSmartBackgroundControl(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(smartBackgroundControl = enabled, backgroundControlEnabled = enabled) }
        showStatus(
            if (enabled) "Smart Background Activity Control Enabled"
            else "Smart Background Activity Control Paused"
        )
    }

    fun runSmartBackgroundTrim() {
        performBoost()
    }

    fun openAppManagementSettings() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.performanceEngine.openAppManagementSettings()) {
            showStatus("Open Device Settings -> Apps to manage background apps")
        }
    }

    fun setDisplayResolutionOpt(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(displayResolutionOpt = enabled) }
        val res = hardware.performanceEngine.status.value.currentResolutionLabel
        showStatus(
            if (enabled) "Display Resolution Optimizer Active ($res)"
            else "Display Resolution Optimizer Off"
        )
    }

    fun selectDisplayModeId(modeId: Int) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(displayResolutionOpt = true, preferredDisplayModeId = modeId) }
        val match = hardware.performanceEngine.status.value.supportedResolutionModes.firstOrNull { it.modeId == modeId }
        showStatus(
            if (match != null) "Display Mode: ${match.label}" else "Preferred Display Mode Updated"
        )
    }

    fun openDisplaySettings() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.performanceEngine.openDisplaySettings()) {
            showStatus("Open Device Settings -> Display for system resolution options")
        }
    }

    fun setSustainedPerformanceMode(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(sustainedPerformanceMode = enabled) }
        val supported = hardware.performanceEngine.status.value.sustainedPerformanceSupported
        showStatus(
            when {
                !enabled -> "Sustained Performance Mode Off"
                supported -> "Android Sustained Performance Mode Engaged"
                else -> "Sustained Mode Saved (Not reported supported on this device)"
            }
        )
    }

    fun setAutoPerformanceOptimization(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enabled)
        if (!enabled) {
            updateSettings { it.copy(autoPerformanceOptimization = false) }
            showStatus("Auto Performance Optimization Off (Manual profile)")
            return
        }
        val t = _telemetry.value
        val decision = hardware.performanceEngine.evaluateAutoPerformance(
            batteryPercent = t.batteryPercent,
            isCharging = t.isCharging
        )
        updateSettings {
            it.copy(
                autoPerformanceOptimization = true,
                cpuMode = decision.recommendedCpuMode,
                sustainedPerformanceMode = decision.recommendSustained
            )
        }
        showStatus("Auto Optimize: ${decision.reasonLabel}")
    }

    fun toggleGameAdded(packageName: String) {
        hardware.audioEnhancer.pulseHaptic(false)
        if (packageName == settings.value.superPerfSelectedGamePackage && extremeManager.isSessionActive) {
            extremeManager.deactivateAndRestoreAll(
                reason = "Removed selected game from library",
                settings = settings.value,
                installedApps = _installedApps.value,
                telemetry = _telemetry.value,
                permissions = _permissions.value
            )
        }
        updateSettings { current ->
            val nextSet = if (packageName in current.addedGamePackages) {
                current.addedGamePackages - packageName
            } else {
                current.addedGamePackages + packageName
            }
            val nextSelected = when {
                current.selectedGamePackage in nextSet -> current.selectedGamePackage
                else -> nextSet.firstOrNull()
            }
            val nextSuperSelected = current.superPerfSelectedGamePackage?.takeIf { it in nextSet }
            current.copy(
                addedGamePackages = nextSet,
                selectedGamePackage = nextSelected,
                superPerfSelectedGamePackage = nextSuperSelected
            )
        }
    }

    fun selectGame(packageName: String) {
        hardware.audioEnhancer.pulseHaptic(false)
        viewModelScope.launch {
            if (extremeManager.isSessionActive && extremeManager.activePackageName != packageName) {
                extremeManager.deactivateAndRestoreAll(
                    reason = "Stopped previous session before switching games",
                    settings = settings.value,
                    installedApps = _installedApps.value,
                    telemetry = _telemetry.value,
                    permissions = _permissions.value
                )
            }
            val profile = _hyperPerfState.value.perGameProfiles[packageName]
            if (profile != null) {
                val (held, lockLabel) = hyperPerfEngine.setWifiLowLatencyLock(profile.wifiLowLatencyLock)
                _hyperPerfState.value = _hyperPerfState.value.copy(
                    wifiLockActive = held,
                    wifiLockModeLabel = lockLabel
                )
                updateSettings {
                    it.copy(
                        selectedGamePackage = packageName,
                        cpuMode = profile.cpuMode,
                        frameRateTarget = profile.targetFps,
                        eqPreset = profile.eqPreset,
                        reduceTouchLatency = profile.reduceTouchLatency,
                        wifiLowLatencyLockEnabled = profile.wifiLowLatencyLock,
                        oledThermalSaverEnabled = profile.oledThermalSaver
                    )
                }
                val gameTitle = _installedApps.value.find { it.packageName == packageName }?.appName ?: packageName
                showStatus("Loaded custom profile for $gameTitle (${profile.targetFps}Hz)")
            } else {
                updateSettings { it.copy(selectedGamePackage = packageName) }
            }
        }
    }

    fun selectSuperPerfGame(packageName: String?, activity: Activity? = null) {
        hardware.audioEnhancer.pulseHaptic(false)
        viewModelScope.launch {
            extremeManager.selectGame(
                packageName = packageName,
                settings = settings.value,
                installedApps = _installedApps.value,
                telemetry = _telemetry.value,
                permissions = _permissions.value,
                activity = activity
            )
            if (packageName != null) {
                val appName = _installedApps.value.firstOrNull { it.packageName == packageName }?.appName ?: packageName
                showStatus("Selected $appName for Super High Performance")
            } else {
                showStatus("Selected game cleared")
            }
        }
    }

    fun toggleSuperPerfAutoStart(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(superPerfAutoStartOnLaunch = enabled) }
    }

    fun selectSuperPerfPreset(preset: com.example.extreme.SuperPerfPreset) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(superPerfPreset = preset.name) }
        showStatus("Super High Performance preset set to ${preset.label}")
    }

    fun activateAndLaunchSuperPerfGame(activity: Activity? = null) {
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val result = extremeManager.activateForSelectedGame(
                settings = settings.value,
                installedApps = _installedApps.value,
                telemetry = _telemetry.value,
                permissions = _permissions.value,
                knownNonEssentialPackages = _installedApps.value.map { it.packageName },
                activity = activity,
                manualActivation = true
            )
            when (result) {
                is ActivationAttemptResult.NeedsWarningConfirmation -> {
                    openSuperPerfWarningDialog(activateOnConfirm = true)
                }
                is ActivationAttemptResult.Blocked -> {
                    showStatus(result.reason)
                }
                is ActivationAttemptResult.Activated -> {
                    hardware.audioEnhancer.playTacticalTone()
                    launchGamePackage(result.game.packageName, settings.value)
                }
            }
        }
    }

    fun openSuperPerfWarningDialog(activateOnConfirm: Boolean = false) {
        hardware.audioEnhancer.pulseHaptic(false)
        _superPerfPendingActivateAfterWarning.value = activateOnConfirm
        _showSuperPerfWarningDialog.value = true
    }

    fun dismissSuperPerfWarningDialog() {
        _superPerfPendingActivateAfterWarning.value = false
        _showSuperPerfWarningDialog.value = false
    }

    fun confirmSuperPerfWarningDialog(activity: Activity? = null) {
        val shouldActivate = _superPerfPendingActivateAfterWarning.value
        _superPerfPendingActivateAfterWarning.value = false
        _showSuperPerfWarningDialog.value = false
        viewModelScope.launch {
            extremeManager.acceptWarningDialog(
                settings = settings.value,
                installedApps = _installedApps.value,
                telemetry = _telemetry.value,
                permissions = _permissions.value
            )
            if (shouldActivate) {
                activateSuperHighPerformance(activity)
            }
        }
    }

    fun activateSuperHighPerformance(activity: Activity? = null) {
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val result = extremeManager.activateForSelectedGame(
                settings = settings.value,
                installedApps = _installedApps.value,
                telemetry = _telemetry.value,
                permissions = _permissions.value,
                knownNonEssentialPackages = _installedApps.value.map { it.packageName },
                activity = activity,
                manualActivation = true
            )
            when (result) {
                is ActivationAttemptResult.NeedsWarningConfirmation -> {
                    openSuperPerfWarningDialog(activateOnConfirm = true)
                }
                is ActivationAttemptResult.Blocked -> {
                    showStatus(result.reason)
                }
                is ActivationAttemptResult.Activated -> {
                    hardware.audioEnhancer.playTacticalTone()
                    showStatus("Super High Performance ACTIVE for ${result.game.appName}")
                }
            }
        }
    }

    fun deactivateSuperHighPerformance(
        reason: String = "Disabled by user — all temporary settings restored",
        activity: Activity? = null
    ) {
        hardware.audioEnhancer.pulseHaptic(false)
        extremeManager.deactivateAndRestoreAll(
            reason = reason,
            settings = settings.value,
            installedApps = _installedApps.value,
            telemetry = _telemetry.value,
            permissions = _permissions.value,
            activity = activity
        )
        showStatus("Super High Performance stopped & settings restored")
    }

    fun watchSuperPerfUnlockAd(activity: Activity?) {
        val unlockState = extremeUiState.value.unlockState
        if (unlockState.isUnlocked) {
            showStatus("Super High Performance is already unlocked")
            return
        }
        val step = unlockState.nextRequiredStep
        val token = extremeManager.unlockManager.beginAdAttempt(step) ?: return

        if (activity == null || unityAdsManager == null) {
            extremeManager.unlockManager.recordAdSkippedOrFailed("Ad service unavailable")
            showStatus("Ad service unavailable — try again on a connected device")
            return
        }
        hardware.audioEnhancer.pulseHaptic(false)

        if (unityAdsManager.rewardedAdReady.value) {
            showSuperPerfRewardedAd(activity, step, token)
        } else {
            unityAdsManager.forceReloadRewardedAd()
            viewModelScope.launch {
                val ready = awaitRewardedAdReady(unityAdsManager, timeoutMs = 14_000L)
                if (ready && !activity.isFinishing && !activity.isDestroyed) {
                    showSuperPerfRewardedAd(activity, step, token)
                } else {
                    val err = unityAdsManager.rewardedAdError.value ?: "Rewarded ad not ready yet. Please retry."
                    extremeManager.unlockManager.recordAdSkippedOrFailed(err)
                    showStatus(err)
                }
            }
        }
    }

    private fun showSuperPerfRewardedAd(activity: Activity, step: Int, sessionToken: String) {
        val manager = unityAdsManager ?: return
        manager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    val res = extremeManager.unlockManager.verifyAdRewardEarned(step, sessionToken)
                    extremeManager.syncState(
                        settings = settings.value,
                        installedApps = _installedApps.value,
                        telemetry = _telemetry.value,
                        permissions = _permissions.value
                    )
                    when (res) {
                        is UnlockStepResult.Step1Completed -> {
                            hardware.audioEnhancer.pulseHaptic(true)
                            showStatus("Ad 1 of 2 complete! Watch 1 more ad to unlock.")
                        }
                        is UnlockStepResult.Unlocked -> {
                            hardware.audioEnhancer.playTacticalTone()
                            hardware.audioEnhancer.pulseHaptic(true)
                            showStatus("Super High Performance UNLOCKED!")
                        }
                        is UnlockStepResult.Rejected -> {
                            showStatus(res.reason)
                        }
                    }
                }
            },
            onClosedWithoutReward = {
                extremeManager.unlockManager.recordAdSkippedOrFailed(
                    "Ad $step skipped before reward — step not counted"
                )
                showStatus("Watch the full rewarded ad ($step/2) to earn unlock progress")
            },
            onNotReady = {
                extremeManager.unlockManager.recordAdSkippedOrFailed("Loading rewarded ad — please retry")
                showStatus("Loading rewarded ad, please try again")
            }
        )
    }

    fun setCpuMode(mode: CpuMode) {
        if (mode == CpuMode.MAX_PERFORMANCE) {
            if (isMaxPerfUnlocked()) {
                activateMaxPerformanceMode(announceUnlocked = false)
                return
            }
            val cost = com.example.data.MAX_PERF_TOGGLE_COIN_COST
            if (settings.value.turboCoins >= cost) {
                viewModelScope.launch {
                    val now = System.currentTimeMillis()
                    var paid = false
                    repo.updateSettings { current ->
                        if (current.turboCoins < cost) {
                            current
                        } else {
                            paid = true
                            current.copy(
                                turboCoins = (current.turboCoins - cost).coerceAtLeast(0),
                                coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                                    current.coinHistoryJson,
                                    delta = -cost,
                                    reason = "Max Performance Activated",
                                    timestampMs = now
                                )
                            )
                        }
                    }
                    if (paid) {
                        maxPerfSessionPaid = true
                        maxPerfFirstLaunchCovered = true
                        activateMaxPerformanceMode(announceUnlocked = false)
                        showStatus("-$cost Coins • Max Performance ON")
                    } else {
                        openWatchAdPrompt(
                            targetGameName = "Max Performance",
                            launchAfterReward = false,
                            unlockMaxPerfAfterReward = true
                        )
                        showStatus("Need $cost Coins for Max Performance (Watch Ad +$remoteAdRewardCoins Coins)")
                    }
                }
                return
            }
            hardware.audioEnhancer.pulseHaptic(false)
            openWatchAdPrompt(
                targetGameName = "Max Performance",
                launchAfterReward = false,
                unlockMaxPerfAfterReward = true
            )
            showStatus("Need $cost Coins to turn on Max Performance — Sign in (+50) or Watch Ad (+$remoteAdRewardCoins)")
            return
        }
        maxPerfSessionPaid = false
        maxPerfFirstLaunchCovered = false
        hardware.audioEnhancer.pulseHaptic(false)
        if (mode == CpuMode.ENERGY_SAVING && settings.value.cpuMode == CpuMode.MAX_PERFORMANCE) {
            hardware.performanceEngine.setClockGuardWakeLock(false)
            val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(false)
            _hyperPerfState.value = _hyperPerfState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
        }
        updateSettings { it.copy(cpuMode = mode) }
        showStatus("Switched to ${mode.label}")
    }

    private fun activateMaxPerformanceMode(announceUnlocked: Boolean) {
        hardware.audioEnhancer.pulseHaptic(true)
        val maxSupportedHz = (_telemetry.value.supportedRefreshRates.maxOrNull() ?: 60).coerceIn(60, 144)
        hardware.performanceEngine.setClockGuardWakeLock(true)
        val (wifiHeld, wifiLabel) = hyperPerfEngine.setWifiLowLatencyLock(true)
        _hyperPerfState.value = _hyperPerfState.value.copy(wifiLockActive = wifiHeld, wifiLockModeLabel = wifiLabel)

        updateSettings { cur ->
            cur.copy(
                cpuMode = CpuMode.MAX_PERFORMANCE,
                increaseCpuPerformance = true,
                increaseGpuPerformance = true,
                optimizeFramePacing = true,
                enableAdpfHints = true,
                adpfContinuousGuardEnabled = true,
                highPerfFpsControl = true,
                reduceTouchLatency = true,
                enhanceTouchSensitivity = true,
                disablePowerSavingInGame = true,
                smartBackgroundControl = true,
                frameRateTarget = maxOf(cur.frameRateTarget, maxSupportedHz),
                lowRamOverlayMode = hardware.isLowRamDevice || cur.lowRamOverlayMode
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            val cur = settings.value
            val boost = hardware.performRealMemoryBoost(
                protectedPackages = cur.addedGamePackages,
                allKnownPackages = _installedApps.value.map { it.packageName },
                backgroundLimitIndex = 2,
                cacheLimitIndex = 2
            )
            hardware.performanceEngine.applyProfile(
                settings = cur.copy(cpuMode = CpuMode.MAX_PERFORMANCE),
                supportedRates = _telemetry.value.supportedRefreshRates,
                isInGameLaunch = true,
                batteryPercent = _telemetry.value.batteryPercent,
                isCharging = _telemetry.value.isCharging
            )
            val prefix = if (announceUnlocked) "+$remoteAdRewardCoins Coins & 24h " else ""
            showStatus("${prefix}Max Performance ACTIVE (${maxSupportedHz}Hz ADPF + ${boost.freedMb}MB freed)")
        }
    }

    fun setWallpaperTheme(theme: WallpaperTheme, customUri: String? = null) {
        updateSettings {
            it.copy(
                wallpaperTheme = theme,
                customWallpaperUri = if (theme == WallpaperTheme.CUSTOM) customUri else it.customWallpaperUri
            )
        }
    }

    fun cycleCrosshair() {
        hardware.audioEnhancer.pulseHaptic(false)
        val entries = CrosshairStyle.entries
        val next = entries[(settings.value.crosshairStyle.ordinal + 1) % entries.size]
        updateSettings { it.copy(crosshairStyle = next) }
        showStatus("Crosshair: ${next.label}")
    }

    fun cycleScreenColor() {
        hardware.audioEnhancer.pulseHaptic(false)
        val entries = ScreenColorMode.entries
        val next = entries[(settings.value.screenColorMode.ordinal + 1) % entries.size]
        updateSettings { it.copy(screenColorMode = next) }
        showStatus("Screen Color: ${next.label}")
    }

    fun toggleOrCycleScreenZoom() {
        hardware.audioEnhancer.pulseHaptic(false)
        val s = settings.value
        if (!s.screenZoomEnabled) {
            updateSettings { it.copy(screenZoomEnabled = true, zoomScale = 1.5f) }
            showStatus("Screen Zoom: 1.5x")
        } else if (s.zoomScale < 2.5f) {
            val nextScale = if (s.zoomScale < 1.8f) 2.0f else 3.0f
            updateSettings { it.copy(zoomScale = nextScale) }
            showStatus("Screen Zoom: ${nextScale}x")
        } else {
            updateSettings { it.copy(screenZoomEnabled = false, zoomScale = 2.0f) }
            showStatus("Screen Zoom Off")
        }
    }

    fun cycleEffectSound() {
        hardware.audioEnhancer.pulseHaptic(false)
        val entries = EqPreset.entries
        val current = settings.value
        val nextPreset = entries[(current.eqPreset.ordinal + 1) % entries.size]
        val enabled = nextPreset != EqPreset.OFF
        applyAudioProConfig(
            enabled = enabled,
            preset = nextPreset,
            footstepsBoostDb = current.footstepsBoostDb,
            limiterEnabled = current.audioLimiterEnabled,
            playTestTone = enabled
        )
    }

    fun applyAudioProConfig(
        enabled: Boolean,
        preset: EqPreset,
        footstepsBoostDb: Float,
        limiterEnabled: Boolean,
        playTestTone: Boolean = false
    ) {
        val clampedBoost = footstepsBoostDb.coerceIn(0f, 8f)
        val fxStatus = hardware.audioEnhancer.applyMultiBandProfile(
            enabled = enabled,
            preset = preset,
            footstepsBoostDb = clampedBoost,
            limiterEnabled = limiterEnabled,
            latencyMode = settings.value.v13AudioLatencyMode
        )
        _audioFxStatus.value = fxStatus
        if (playTestTone && enabled && preset != EqPreset.OFF) {
            hardware.audioEnhancer.playTacticalTone()
        }
        updateSettings {
            it.copy(
                effectSoundEnabled = enabled,
                eqPreset = preset,
                footstepsBoostDb = clampedBoost,
                audioLimiterEnabled = limiterEnabled
            )
        }
        showStatus(
            if (enabled && preset != EqPreset.OFF) {
                "Audio Pro: ${preset.label} (+${String.format(java.util.Locale.US, "%.1f", clampedBoost)}dB)"
            } else {
                "Effect Sound: Standard"
            }
        )
    }

    fun playAudioProTestTone() {
        hardware.audioEnhancer.pulseHaptic(false)
        hardware.audioEnhancer.playTacticalTone()
    }

    fun updateCrosshairStyle(style: CrosshairStyle) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(crosshairStyle = style) }
        showStatus("Crosshair: ${style.label}")
    }

    fun updateCrosshairConfig(
        style: CrosshairStyle? = null,
        colorIndex: Int? = null,
        sizeDp: Float? = null,
        opacity: Float? = null,
        offsetX: Int? = null,
        offsetY: Int? = null
    ) {
        updateSettings { cur ->
            cur.copy(
                crosshairStyle = style ?: cur.crosshairStyle,
                crosshairColorIndex = (colorIndex ?: cur.crosshairColorIndex).coerceIn(0, CrosshairColorOption.entries.lastIndex),
                crosshairSizeDp = (sizeDp ?: cur.crosshairSizeDp).coerceIn(32f, 76f),
                crosshairOpacity = (opacity ?: cur.crosshairOpacity).coerceIn(0.35f, 1f),
                crosshairOffsetX = (offsetX ?: cur.crosshairOffsetX).coerceIn(-40, 40),
                crosshairOffsetY = (offsetY ?: cur.crosshairOffsetY).coerceIn(-40, 40)
            )
        }
    }

    fun resetCrosshairConfig() {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings {
            it.copy(
                crosshairColorIndex = 0,
                crosshairSizeDp = 48f,
                crosshairOpacity = 0.92f,
                crosshairOffsetX = 0,
                crosshairOffsetY = 0
            )
        }
        showStatus("Crosshair alignment reset to center")
    }

    fun toggleEdgeMistouchGuard(enabled: Boolean? = null) {
        hardware.audioEnhancer.pulseHaptic(false)
        val next = enabled ?: !settings.value.edgeMistouchGuard
        updateSettings { it.copy(edgeMistouchGuard = next) }
        showStatus(if (next) "Edge Mistouch Guard ON (System swipe suppressed)" else "Edge Mistouch Guard OFF")
    }

    fun setAfkDimmerActive(active: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(afkDimmerActive = active) }
        if (active) {
            showStatus("AFK OLED Battery Saver active — Slide pill to wake")
        }
    }

    fun refreshStorageHealth() {
        viewModelScope.launch {
            val snap = storageCleaner.inspectHealth()
            _storageRamHealth.value = snap
        }
    }

    fun runPreLaunchStorageClean(stepDelayMs: Long = 220L) {
        hardware.audioEnhancer.pulseHaptic(true)
        storageCleanJob?.cancel()
        storageCleanJob = viewModelScope.launch {
            _storageCleanState.value = StorageCleanUiState(
                isVisible = true,
                phase = StorageCleanPhase.SCANNING,
                progress = 0.1f,
                beforeSnapshot = _storageRamHealth.value
            )
            val s = settings.value
            val allPkgs = _installedApps.value.map { it.packageName }
            val result = storageCleaner.runPreLaunchClean(
                protectedPackages = s.addedGamePackages,
                allKnownPackages = allPkgs,
                backgroundLimitIndex = s.backgroundLimitIndex,
                cacheLimitIndex = s.cacheLimitIndex,
                stepDelayMs = stepDelayMs
            ) { phase, prog, beforeSnap ->
                _storageCleanState.value = _storageCleanState.value.copy(
                    isVisible = true,
                    phase = phase,
                    progress = prog,
                    beforeSnapshot = beforeSnap ?: _storageCleanState.value.beforeSnapshot
                )
            }
            _storageCleanState.value = result
            result.afterSnapshot?.let { _storageRamHealth.value = it }
            updateSettings { cur ->
                cur.copy(
                    lastFreedMb = result.freedRamMb.coerceAtLeast(cur.lastFreedMb),
                    lastStorageFreedKb = result.freedStorageKb,
                    lastStorageCleanedAtMs = System.currentTimeMillis()
                )
            }
            hardware.audioEnhancer.playTacticalTone()
            showStatus("Pre-Launch Ready • Cleared ${result.freedStorageKb} KB cache & +${result.freedRamMb} MB RAM")
        }
    }

    fun dismissStorageCleanDialog() {
        storageCleanJob?.cancel()
        storageCleanJob = null
        _storageCleanState.value = _storageCleanState.value.copy(isVisible = false)
    }

    fun oneTapOverlayStorageClean() {
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val s = settings.value
            val allPkgs = _installedApps.value.map { it.packageName }
            val result = storageCleaner.runPreLaunchClean(
                protectedPackages = s.addedGamePackages,
                allKnownPackages = allPkgs,
                backgroundLimitIndex = s.backgroundLimitIndex,
                cacheLimitIndex = s.cacheLimitIndex,
                stepDelayMs = 0L
            )
            result.afterSnapshot?.let { _storageRamHealth.value = it }
            repo.updateSettings { cur ->
                cur.copy(
                    lastFreedMb = result.freedRamMb.coerceAtLeast(cur.lastFreedMb),
                    lastStorageFreedKb = result.freedStorageKb,
                    lastStorageCleanedAtMs = System.currentTimeMillis()
                )
            }
            hardware.audioEnhancer.playTacticalTone()
            showStatus("Cleaned ${result.freedStorageKb} KB • +${result.freedRamMb} MB RAM")
        }
    }

    fun cycleFrameRate() {
        hardware.audioEnhancer.pulseHaptic(false)
        val supported = _telemetry.value.supportedRefreshRates
        val options = listOf(60, 90, 120, 144)
        val currentIdx = options.indexOf(settings.value.frameRateTarget).coerceAtLeast(0)
        val next = options[(currentIdx + 1) % options.size]
        updateSettings { it.copy(frameRateTarget = next) }
        val maxSupported = supported.maxOrNull() ?: 60
        val note = if (next > maxSupported) " (Panel max ${maxSupported}Hz)" else ""
        showStatus("Frame Rate Target: ${next}Hz$note")
    }

    fun cycleOverlayFrameRate() {
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val modes = hardware.performanceEngine.status.value.supportedResolutionModes
            val supported = _telemetry.value.supportedRefreshRates
            val options = listOf(60, 90, 120, 144)
            val currentIdx = options.indexOf(settings.value.frameRateTarget).coerceAtLeast(0)
            val next = options[(currentIdx + 1) % options.size]
            val matchedMode = modes.firstOrNull { abs(it.refreshRateHz - next) <= 3 }
            if (next <= 60) {
                repo.updateSettings { cur ->
                    cur.copy(
                        frameRateTarget = 60,
                        fps60StableEnabled = false,
                        highFpsModeEnabled = false,
                        fpsOptimizationTarget = 60,
                        fpsOptDisplayConsent = true,
                        fpsGameTarget = 0,
                        highPerfFpsControl = false,
                        displayResolutionOpt = matchedMode != null,
                        preferredDisplayModeId = matchedMode?.modeId ?: 0
                    )
                }
                refreshOverlayPerfDiagnostics()
                showStatus("High FPS: 60Hz (Standard)")
            } else {
                val highHz = if (next >= 120) 120 else 90
                repo.updateSettings { cur ->
                    cur.copy(
                        frameRateTarget = next,
                        fpsGameTarget = next,
                        fps60StableEnabled = false,
                        highFpsModeEnabled = true,
                        highFpsTargetHz = highHz,
                        fpsOptimizationTarget = highHz,
                        fpsOptDisplayConsent = true,
                        highPerfFpsControl = true,
                        optimizeFramePacing = true,
                        displayResolutionOpt = matchedMode != null,
                        preferredDisplayModeId = matchedMode?.modeId ?: cur.preferredDisplayModeId
                    )
                }
                refreshOverlayPerfDiagnostics()
                val maxSupported = supported.maxOrNull() ?: 60
                val note = if (next > maxSupported) " (Panel max ${maxSupported}Hz)" else ""
                showStatus("High FPS: ${next}Hz Active$note")
            }
        }
    }

    fun runPingTest() {
        viewModelScope.launch {
            showStatus("Measuring latency & jitter...")
            val (ping, jitter) = hardware.measurePingWithJitter()
            lastPingMs = ping
            lastJitterMs = jitter
            val mode = settings.value.cpuMode
            val fps = measuredFps
            val frameMs = measuredFrameMs
            val updated = withContext(Dispatchers.Default) {
                hardware.readHardwareTelemetry(
                    cpuMode = mode,
                    lastPingMs = ping,
                    lastJitterMs = jitter,
                    actualFps = fps,
                    frameTimeMs = frameMs
                )
            }
            _telemetry.value = updated
            if (ping != null) {
                updateSettings { it.copy(reducePingEnabled = true) }
                showStatus("Ping: ${ping}ms • Jitter: ${jitter ?: 0}ms (${updated.networkType})")
            } else {
                showStatus("Network offline — connect Wi-Fi or Data")
            }
        }
    }

    fun dismissOneTapBooster() {
        oneTapJob?.cancel()
        oneTapJob = null
        _oneTapBooster.value = _oneTapBooster.value.copy(isVisible = false, isRunning = false)
    }

    fun runOneTapBooster(stepDelayMs: Long = 220L) {
        hardware.audioEnhancer.pulseHaptic(false)
        oneTapJob?.cancel()
        oneTapJob = viewModelScope.launch {
            val initialSteps = OneTapBoosterState.defaultSteps()
            _oneTapBooster.value = OneTapBoosterState(
                isVisible = true,
                isRunning = true,
                isCompleted = false,
                currentStepIndex = 0,
                progress = 0.06f,
                steps = updateStepList(
                    initialSteps,
                    BoostStepId.DEVICE_SCAN,
                    BoostStepStatus.RUNNING,
                    "Scanning"
                )
            )
            if (stepDelayMs > 0L) delay(stepDelayMs)

            // STEP 1: Device Performance Scan (CPU, RAM, Battery, Thermal)
            val currentMode = settings.value.cpuMode
            val scanTelemetry = withContext(Dispatchers.Default) {
                hardware.readHardwareTelemetry(
                    cpuMode = currentMode,
                    lastPingMs = lastPingMs,
                    lastJitterMs = lastJitterMs,
                    actualFps = measuredFps,
                    frameTimeMs = measuredFrameMs
                )
            }
            _telemetry.value = scanTelemetry
            val scanThermal = hardware.performanceEngine.readThermalStatusLabel()
            val scanDetail = "${scanTelemetry.cpuFreqMHz}MHz (${scanTelemetry.cpuCoreCount}C) • RAM ${scanTelemetry.ramUsedPercent}% • Bat ${scanTelemetry.batteryPercent}% • ${scanTelemetry.batteryTempCelsius}°C"

            var steps = updateStepList(
                _oneTapBooster.value.steps,
                BoostStepId.DEVICE_SCAN,
                BoostStepStatus.DONE,
                "${scanTelemetry.cpuFreqMHz}MHz",
                scanDetail
            )
            steps = updateStepList(steps, BoostStepId.MEMORY_OPTIMIZATION, BoostStepStatus.RUNNING, "Analyzing")
            _oneTapBooster.value = _oneTapBooster.value.copy(
                currentStepIndex = 1,
                progress = 0.22f,
                steps = steps,
                scanCpuMHz = scanTelemetry.cpuFreqMHz,
                scanCpuCores = scanTelemetry.cpuCoreCount,
                ramUsedBeforePercent = scanTelemetry.ramUsedPercent,
                thermalLabel = scanThermal,
                batteryTempC = scanTelemetry.batteryTempCelsius,
                batteryPercent = scanTelemetry.batteryPercent,
                isCharging = scanTelemetry.isCharging
            )
            if (stepDelayMs > 0L) delay(stepDelayMs)

            // STEP 2: Memory Optimization (Pressure Check + Advice + Real Memory Trim)
            val (pressureLabel, pressureAdvice) = hardware.performanceEngine.evaluateMemoryPressure(scanTelemetry.ramUsedPercent)
            val allPackages = _installedApps.value.map { it.packageName }
            val curBoostSettings = settings.value
            val boostRes = hardware.performRealMemoryBoost(
                protectedPackages = curBoostSettings.addedGamePackages,
                allKnownPackages = allPackages,
                backgroundLimitIndex = curBoostSettings.backgroundLimitIndex,
                cacheLimitIndex = curBoostSettings.cacheLimitIndex
            )
            val afterTelemetry = withContext(Dispatchers.Default) {
                hardware.readHardwareTelemetry(
                    cpuMode = currentMode,
                    lastPingMs = lastPingMs,
                    lastJitterMs = lastJitterMs,
                    actualFps = measuredFps,
                    frameTimeMs = measuredFrameMs
                )
            }
            _telemetry.value = afterTelemetry
            val memStatus = if (pressureLabel == "CRITICAL") BoostStepStatus.WARNING else BoostStepStatus.DONE
            val memDetail = "$pressureLabel pressure • Freed ${boostRes.freedMb}MB (${boostRes.trimmedPackages} apps, ${boostRes.clearedCacheKb}KB cache). $pressureAdvice"

            steps = updateStepList(
                steps,
                BoostStepId.MEMORY_OPTIMIZATION,
                memStatus,
                "+${boostRes.freedMb} MB",
                memDetail
            )
            steps = updateStepList(steps, BoostStepId.THERMAL_PROTECTION, BoostStepStatus.RUNNING, "Checking")
            _oneTapBooster.value = _oneTapBooster.value.copy(
                currentStepIndex = 2,
                progress = 0.42f,
                steps = steps,
                ramUsedAfterPercent = afterTelemetry.ramUsedPercent,
                memoryPressureLabel = pressureLabel,
                memoryAdvice = pressureAdvice,
                freedMb = boostRes.freedMb,
                trimmedApps = boostRes.trimmedPackages,
                clearedCacheKb = boostRes.clearedCacheKb
            )
            if (stepDelayMs > 0L) delay(stepDelayMs)

            // STEP 3: Thermal Protection
            val sustainedSupported = hardware.performanceEngine.isSustainedPerformanceSupported()
            val thermalHot = scanThermal == "HIGH" || scanThermal == "THROTTLED" || scanThermal == "MODERATE" || afterTelemetry.batteryTempCelsius >= 39.5f
            val thermalStatus = if (scanThermal == "HIGH" || scanThermal == "THROTTLED") BoostStepStatus.WARNING else BoostStepStatus.DONE
            val thermalAdvice = when {
                scanThermal == "HIGH" || scanThermal == "THROTTLED" ->
                    "High thermal load (${afterTelemetry.batteryTempCelsius}°C, $scanThermal) — Sustained Thermal Guard engaged."
                thermalHot ->
                    "Warm state (${afterTelemetry.batteryTempCelsius}°C, $scanThermal) — balancing sustained clocks to prevent throttling."
                else ->
                    "Optimal thermals (${afterTelemetry.batteryTempCelsius}°C, $scanThermal) — full thermal headroom unlocked."
            }
            steps = updateStepList(
                steps,
                BoostStepId.THERMAL_PROTECTION,
                thermalStatus,
                "${afterTelemetry.batteryTempCelsius}°C",
                thermalAdvice
            )
            steps = updateStepList(steps, BoostStepId.POWER_OPTIMIZATION, BoostStepStatus.RUNNING, "Inspecting")
            _oneTapBooster.value = _oneTapBooster.value.copy(
                currentStepIndex = 3,
                progress = 0.60f,
                steps = steps,
                thermalLabel = scanThermal,
                batteryTempC = afterTelemetry.batteryTempCelsius,
                thermalAdvice = thermalAdvice
            )
            if (stepDelayMs > 0L) delay(stepDelayMs)

            // STEP 4: Power Optimization (Battery Saver & Exemption Check)
            val (batterySaverOn, ignoringBatteryOpt) = hardware.performanceEngine.detectBatterySaverState()
            val powerStatus = if (batterySaverOn) BoostStepStatus.WARNING else BoostStepStatus.DONE
            val powerAdvice = when {
                batterySaverOn ->
                    "Battery Saver is ON (restricts CPU/FPS). Tap 'Open Power Settings' in Report to disable for peak speed."
                ignoringBatteryOpt ->
                    "Battery Saver OFF • Turbo X battery optimization exempted (${afterTelemetry.batteryPercent}%)."
                else ->
                    "Battery Saver OFF • Standard power active (${afterTelemetry.batteryPercent}%${if (afterTelemetry.isCharging) ", Charging" else ""})."
            }
            steps = updateStepList(
                steps,
                BoostStepId.POWER_OPTIMIZATION,
                powerStatus,
                if (batterySaverOn) "Saver ON" else "${afterTelemetry.batteryPercent}% OK",
                powerAdvice
            )
            steps = updateStepList(steps, BoostStepId.GAMING_PROFILE, BoostStepStatus.RUNNING, "Tuning")
            _oneTapBooster.value = _oneTapBooster.value.copy(
                currentStepIndex = 4,
                progress = 0.78f,
                steps = steps,
                batterySaverActive = batterySaverOn,
                ignoringBatteryOpt = ignoringBatteryOpt,
                powerAdvice = powerAdvice
            )
            if (stepDelayMs > 0L) delay(stepDelayMs)

            // STEP 5: Gaming Profile Selection & Application
            val autoDecision = hardware.performanceEngine.evaluateAutoPerformance(
                batteryPercent = afterTelemetry.batteryPercent,
                isCharging = afterTelemetry.isCharging
            )
            val useSustained = autoDecision.recommendSustained || (thermalHot && sustainedSupported)
            val nextSettingsSnapshot = settings.value.copy(
                cpuMode = autoDecision.recommendedCpuMode,
                sustainedPerformanceMode = useSustained,
                optimizeFramePacing = true,
                enableAdpfHints = true,
                disablePowerSavingInGame = true,
                increaseCpuPerformance = autoDecision.recommendedCpuMode == CpuMode.ACCELERATION,
                totalBoostCount = settings.value.totalBoostCount + 1,
                lastFreedMb = boostRes.freedMb
            )
            repo.updateSettings {
                it.copy(
                    cpuMode = nextSettingsSnapshot.cpuMode,
                    sustainedPerformanceMode = nextSettingsSnapshot.sustainedPerformanceMode,
                    optimizeFramePacing = true,
                    enableAdpfHints = true,
                    disablePowerSavingInGame = true,
                    increaseCpuPerformance = nextSettingsSnapshot.increaseCpuPerformance,
                    totalBoostCount = it.totalBoostCount + 1,
                    lastFreedMb = boostRes.freedMb
                )
            }
            hardware.performanceEngine.applyProfile(
                settings = nextSettingsSnapshot,
                supportedRates = afterTelemetry.supportedRefreshRates,
                batteryPercent = afterTelemetry.batteryPercent,
                isCharging = afterTelemetry.isCharging
            )
            val profileLabel = "${autoDecision.recommendedCpuMode.label} • ADPF + Frame Pacing"
            steps = updateStepList(
                steps,
                BoostStepId.GAMING_PROFILE,
                BoostStepStatus.DONE,
                autoDecision.recommendedCpuMode.label,
                "${autoDecision.reasonLabel} • Frame Pacing & ADPF active"
            )
            steps = updateStepList(steps, BoostStepId.FINAL_REPORT, BoostStepStatus.RUNNING, "Finalizing")
            _oneTapBooster.value = _oneTapBooster.value.copy(
                currentStepIndex = 5,
                progress = 0.92f,
                steps = steps,
                selectedCpuMode = autoDecision.recommendedCpuMode,
                sustainedEnabled = useSustained,
                appliedProfileLabel = profileLabel
            )
            if (stepDelayMs > 0L) delay(stepDelayMs)

            // STEP 6: Final Performance Report
            val score = computeBoosterScore(
                ramAfterPercent = afterTelemetry.ramUsedPercent,
                thermalLabel = scanThermal,
                batterySaverOn = batterySaverOn,
                freedMb = boostRes.freedMb
            )
            val verdict = when {
                batterySaverOn -> "POWER SAVER LIMIT"
                scanThermal == "HIGH" || scanThermal == "THROTTLED" -> "THERMAL GUARDED"
                score >= 85 -> "BATTLE READY"
                else -> "OPTIMIZED"
            }
            steps = updateStepList(
                steps,
                BoostStepId.FINAL_REPORT,
                if (batterySaverOn) BoostStepStatus.WARNING else BoostStepStatus.DONE,
                "$score/100",
                "Freed ${boostRes.freedMb} MB • $profileLabel • Verdict: $verdict"
            )
            hardware.audioEnhancer.playTacticalTone()
            hardware.audioEnhancer.pulseHaptic(true)
            _oneTapBooster.value = _oneTapBooster.value.copy(
                isRunning = false,
                isCompleted = true,
                currentStepIndex = 5,
                progress = 1f,
                steps = steps,
                finalScore = score,
                finalVerdict = verdict
            )
            showStatus("One Tap Complete • Freed ${boostRes.freedMb} MB • Score $score/100")
        }
    }

    private fun updateStepList(
        current: List<OneTapStepResult>,
        targetId: BoostStepId,
        status: BoostStepStatus,
        badge: String,
        detail: String? = null
    ): List<OneTapStepResult> = current.map { item ->
        if (item.id == targetId) {
            item.copy(
                status = status,
                metricBadge = badge,
                detail = detail ?: item.detail
            )
        } else {
            item
        }
    }

    private fun computeBoosterScore(
        ramAfterPercent: Int,
        thermalLabel: String,
        batterySaverOn: Boolean,
        freedMb: Int
    ): Int {
        var score = 100
        if (ramAfterPercent >= 85) score -= 18
        else if (ramAfterPercent >= 70) score -= 9
        else if (ramAfterPercent >= 55) score -= 4

        when (thermalLabel) {
            "THROTTLED", "HIGH" -> score -= 16
            "MODERATE" -> score -= 8
            "WARM" -> score -= 3
        }
        if (batterySaverOn) score -= 18
        if (freedMb >= 32) score += 2
        return score.coerceIn(45, 100)
    }

    fun performBoost() {
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val cur = settings.value
            val allPackages = _installedApps.value.map { it.packageName }
            val result = hardware.performRealMemoryBoost(
                protectedPackages = cur.addedGamePackages,
                allKnownPackages = allPackages,
                backgroundLimitIndex = cur.backgroundLimitIndex,
                cacheLimitIndex = cur.cacheLimitIndex
            )
            updateSettings {
                it.copy(
                    totalBoostCount = it.totalBoostCount + 1,
                    lastFreedMb = result.freedMb
                )
            }
            val mode = settings.value.cpuMode
            val ping = lastPingMs
            val jitter = lastJitterMs
            val fps = measuredFps
            val frameMs = measuredFrameMs
            _telemetry.value = withContext(Dispatchers.Default) {
                hardware.readHardwareTelemetry(
                    cpuMode = mode,
                    lastPingMs = ping,
                    lastJitterMs = jitter,
                    actualFps = fps,
                    frameTimeMs = frameMs
                )
            }
            showStatus("Boosted! Freed ${result.freedMb} MB • Trimmed ${result.trimmedPackages} apps")
        }
    }

    fun clearCache() {
        hardware.audioEnhancer.pulseHaptic(false)
        viewModelScope.launch {
            val freedKb = hardware.clearAppCaches(settings.value.cacheLimitIndex)
            showStatus("Cache cleared — ${freedKb} KB reclaimed")
        }
    }

    fun engageTurboX() {
        hardware.audioEnhancer.pulseHaptic(true)
        val next = !settings.value.turboXMode
        updateSettings { s ->
            s.copy(
                turboXMode = next,
                cpuMode = if (next) CpuMode.ACCELERATION else CpuMode.BALANCED,
                increaseCpuPerformance = next,
                increaseGpuPerformance = next,
                highPerfFpsControl = next,
                activeInfoHud = if (next) true else s.activeInfoHud
            )
        }
        if (next) {
            val cur = settings.value
            _audioFxStatus.value = hardware.audioEnhancer.applyMultiBandProfile(
                enabled = true,
                preset = cur.eqPreset,
                footstepsBoostDb = cur.footstepsBoostDb,
                limiterEnabled = cur.audioLimiterEnabled
            )
            performBoost()
        } else {
            showStatus("Turbo X Overdrive Disengaged")
        }
    }

    fun captureScreenshot(activity: Activity?) {
        playUiFeedback(strong = false)
        if (activity != null) {
            ScreenshotHelper.captureActivityWindowForVault(activity) { saved, err ->
                if (saved != null) {
                    val gameTitle = settings.value.selectedGamePackage?.let { pkg ->
                        addedGames.value.find { it.packageName == pkg }?.appName
                    } ?: "Turbo X"
                    appendScreenshotVaultEntry(
                        uriOrPath = saved.uriOrPath,
                        displayName = saved.displayName,
                        gameName = gameTitle,
                        timestampMs = saved.timestampMs
                    )
                    showStatus("Saved to Match Vault: ${saved.displayPath}")
                } else {
                    showStatus(err ?: "Failed to save screenshot")
                }
            }
        } else {
            val ctx = getApplication<Application>()
            runCatching {
                ctx.startActivity(
                    Intent(ctx, ScreenCaptureActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }.onFailure {
                showStatus("Screen capture permission cannot be launched from here")
            }
        }
    }

    fun setBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        _brightnessFraction.value = clamped
        updateSettings { it.copy(lockedBrightnessValue = clamped) }
        if (hardware.setBrightnessFraction(clamped)) {
            _autoBrightness.value = false
        }
    }

    fun toggleAutoBrightness() {
        hardware.audioEnhancer.pulseHaptic(false)
        val result = hardware.toggleAutoBrightness()
        if (result == null) {
            showStatus("Grant 'Modifying system settings' in Permissions to toggle AutoLight")
        } else {
            _autoBrightness.value = result
            if (result) updateSettings { it.copy(lockBrightness = false) }
            showStatus(if (result) "Auto-Brightness Enabled" else "Auto-Brightness Manual")
        }
    }

    fun toggleAutoRotate() {
        hardware.audioEnhancer.pulseHaptic(false)
        val result = hardware.toggleAutoRotate()
        if (result == null) {
            showStatus("Grant 'Modifying system settings' in Permissions to toggle Auto-Rotate")
        } else {
            _autoRotate.value = result
            updateSettings { it.copy(rotationLock = !result) }
            showStatus(if (result) "Auto-Rotate Enabled" else "Rotation Locked")
        }
    }

    fun setVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        _volumeFraction.value = clamped
        hardware.setVolumeFraction(clamped)
    }

    fun toggleDoNotDisturb() {
        hardware.audioEnhancer.pulseHaptic(false)
        val next = !settings.value.dndMode
        if (hardware.setDoNotDisturb(next)) {
            updateSettings { it.copy(dndMode = next) }
            showStatus(if (next) "Do Not Disturb Activated" else "Do Not Disturb Off")
        } else {
            showStatus("Grant 'Do Not Disturb' permission in Permissions first")
        }
    }

    fun toggleNoNotifications() {
        hardware.audioEnhancer.pulseHaptic(false)
        val next = !settings.value.notificationMuteMode
        hardware.audioEnhancer.setNotificationMuted(next)
        updateSettings { it.copy(notificationMuteMode = next) }
        showStatus(if (next) "Notification Sound Muted" else "Notification Sound Restored")
    }

    fun openInAppOverlay() {
        hardware.audioEnhancer.pulseHaptic(false)
        _statusMessage.value = null
        overlayPerfController.refreshDiagnostics(
            settings = settings.value,
            telemetry = _telemetry.value,
            perfStatus = hardware.performanceEngine.status.value
        )
        _isInAppOverlayOpen.value = true
    }

    fun closeInAppOverlay() {
        _isInAppOverlayOpen.value = false
    }

    // ---- Gaming Overlay Performance Update (7 New Features) ----

    fun oneTapCooling() {
        val next = !overlayPerfController.uiState.value.xCoolingEngineActive
        hardware.audioEnhancer.pulseHaptic(next)
        if (next) {
            val snap = overlayPerfController.toggleCoolingEngine(
                enable = true,
                telemetry = _telemetry.value,
                perfStatus = hardware.performanceEngine.status.value
            )
            viewModelScope.launch {
                val clearedKb = overlayPerfController.applyManualCoolingAction { transform ->
                    repo.updateSettings(transform)
                }
                refreshOverlayPerfDiagnostics()
                showStatus("Cooling Active • ${snap.batteryTempCelsius}°C • Cleared $clearedKb KB")
            }
        } else {
            overlayPerfController.toggleCoolingEngine(
                enable = false,
                telemetry = _telemetry.value,
                perfStatus = hardware.performanceEngine.status.value
            )
            showStatus("X Cooling Engine Stopped")
        }
    }

    fun oneTapDropGuard() {
        val next = !settings.value.frameDropProtectionEnabled
        hardware.audioEnhancer.pulseHaptic(next)
        viewModelScope.launch {
            overlayPerfController.toggleFrameDropProtection(next) { transform ->
                repo.updateSettings(transform)
            }
            val currentRisk = overlayPerfController.uiState.value.frameDropRisk.level
            if (next && currentRisk != FrameDropRiskLevel.LOW) {
                overlayPerfController.applyFrameDropMitigation { transform ->
                    repo.updateSettings(transform)
                }
                refreshOverlayPerfDiagnostics()
                showStatus("Drop Guard ON • Mitigation applied")
            } else {
                refreshOverlayPerfDiagnostics()
                showStatus(if (next) "Drop Guard ON" else "Drop Guard Paused")
            }
        }
    }

    fun toggleCoolingEngine(enabled: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        val snap = overlayPerfController.toggleCoolingEngine(
            enable = enabled,
            telemetry = _telemetry.value,
            perfStatus = hardware.performanceEngine.status.value
        )
        showStatus(
            if (enabled) "X Cooling Engine Active • ${snap.batteryTempCelsius}°C (${snap.thermalStatusLabel})"
            else "X Cooling Engine Stopped"
        )
    }

    fun applyCoolingPrep() {
        viewModelScope.launch {
            val clearedKb = overlayPerfController.applyManualCoolingAction { transform ->
                repo.updateSettings(transform)
            }
            refreshOverlayPerfDiagnostics()
            showStatus("Cool Prep applied • Animations reduced & cleared $clearedKb KB cache")
        }
    }

    fun toggleEsportsMode(enabled: Boolean) {
        viewModelScope.launch {
            val res = overlayPerfController.toggleEsportsMode(
                enable = enabled,
                currentSettings = settings.value,
                knownPackages = _installedApps.value.map { it.packageName },
                updateSettings = { transform -> repo.updateSettings(transform) }
            )
            refreshOverlayPerfDiagnostics()
            showStatus(
                if (enabled) "Gaming Esports Mode ON • Freed ${res?.freedMb ?: 0} MB"
                else "Gaming Esports Mode OFF • Prior settings restored"
            )
        }
    }

    fun toggle60FpsStable(enabled: Boolean) {
        viewModelScope.launch {
            overlayPerfController.toggle60FpsStable(
                enable = enabled,
                supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                updateSettings = { transform -> repo.updateSettings(transform) }
            )
            refreshOverlayPerfDiagnostics()
            showStatus(
                if (enabled) "60 FPS Stable Preference ON (Turbo X window 60Hz)"
                else "60 FPS Stable OFF • Display preference restored"
            )
        }
    }

    fun togglePerformanceBoost(enabled: Boolean) {
        viewModelScope.launch {
            val summary = overlayPerfController.togglePerformanceBoost(
                enable = enabled,
                currentSettings = settings.value,
                knownPackages = _installedApps.value.map { it.packageName },
                updateSettings = { transform -> repo.updateSettings(transform) }
            )
            refreshOverlayPerfDiagnostics()
            showStatus(summary)
        }
    }

    fun toggleFrameDropProtection(enabled: Boolean) {
        viewModelScope.launch {
            overlayPerfController.toggleFrameDropProtection(enabled) { transform ->
                repo.updateSettings(transform)
            }
            refreshOverlayPerfDiagnostics()
            showStatus(if (enabled) "Frame Drop Protection ON" else "Frame Drop Protection Paused")
        }
    }

    fun snoozeFrameDropWarning() {
        viewModelScope.launch {
            overlayPerfController.snoozeFrameDropWarning(10) { transform ->
                repo.updateSettings(transform)
            }
            refreshOverlayPerfDiagnostics()
            showStatus("Frame Drop warnings snoozed for 10 min")
        }
    }

    fun applyFrameDropMitigation() {
        viewModelScope.launch {
            overlayPerfController.applyFrameDropMitigation { transform ->
                repo.updateSettings(transform)
            }
            refreshOverlayPerfDiagnostics()
            showStatus("Mitigation applied: Pacing & low-RAM overlay animations")
        }
    }

    fun selectFpsOptTarget(targetFps: Int) {
        viewModelScope.launch {
            val s = settings.value
            overlayPerfController.selectFpsOptimizationTarget(
                targetFps = targetFps,
                consentGranted = s.fpsOptDisplayConsent,
                supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                updateSettings = { transform -> repo.updateSettings(transform) }
            )
            refreshOverlayPerfDiagnostics()
            showStatus(
                when {
                    targetFps == 0 -> "FPS Optimization cleared & prior target restored"
                    s.fpsOptDisplayConsent -> "FPS Optimization: $targetFps FPS target + guide active"
                    else -> "FPS Optimization guide: $targetFps FPS (display preference unchanged)"
                }
            )
        }
    }

    fun setFpsOptDisplayConsent(consentGranted: Boolean) {
        viewModelScope.launch {
            val s = settings.value
            if (consentGranted && s.fpsOptimizationTarget > 0) {
                overlayPerfController.selectFpsOptimizationTarget(
                    targetFps = s.fpsOptimizationTarget,
                    consentGranted = true,
                    supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                    updateSettings = { transform -> repo.updateSettings(transform) }
                )
            } else {
                repo.updateSettings { it.copy(fpsOptDisplayConsent = consentGranted) }
            }
            refreshOverlayPerfDiagnostics()
        }
    }

    fun oneTapCycleFpsOpt() {
        hardware.audioEnhancer.pulseHaptic(true)
        viewModelScope.launch {
            val s = settings.value
            val nextTarget = when (s.fpsOptimizationTarget) {
                0 -> 60
                60 -> 90
                90 -> 120
                else -> 0
            }
            overlayPerfController.selectFpsOptimizationTarget(
                targetFps = nextTarget,
                consentGranted = true,
                supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                updateSettings = { transform -> repo.updateSettings(transform) }
            )
            refreshOverlayPerfDiagnostics()
            showStatus(
                if (nextTarget == 0) "FPS Opt OFF • Prior target restored"
                else "FPS Opt: $nextTarget FPS active"
            )
        }
    }

    fun configureHighFpsMode(enabled: Boolean, targetHz: Int) {
        viewModelScope.launch {
            overlayPerfController.configureHighFpsMode(
                enable = enabled,
                targetHz = targetHz,
                supportedModes = hardware.performanceEngine.status.value.supportedResolutionModes,
                updateSettings = { transform -> repo.updateSettings(transform) }
            )
            refreshOverlayPerfDiagnostics()
            showStatus(
                if (enabled) "High FPS Mode: ${targetHz}Hz preference applied"
                else "High FPS Mode OFF • Prior display target restored"
            )
        }
    }

    fun openSoundSettings() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.performanceEngine.openSoundSettings()) {
            showStatus("Open Device Settings -> Sound to adjust audio")
        }
    }

    private fun refreshOverlayPerfDiagnostics() {
        overlayPerfController.refreshDiagnostics(
            settings = settings.value,
            telemetry = _telemetry.value,
            perfStatus = hardware.performanceEngine.status.value
        )
    }

    fun startFloatingOverlayService() {
        if (!networkMonitor.refreshNow()) {
            showStatus("Internet connection required to use Turbo X")
            return
        }
        val ctx = getApplication<Application>()
        if (!hardware.checkPermissions().overlayGranted) {
            openInAppOverlay()
            return
        }
        val intent = Intent(ctx, GameOverlayService::class.java)
        val startResult = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(intent)
            } else {
                ctx.startService(intent)
            }
        }
        if (startResult.isSuccess) {
            _isOverlayServiceRunning.value = true
            showStatus("Floating Game Turbo handle activated")
        } else {
            _isOverlayServiceRunning.value = false
            openInAppOverlay()
            showStatus("Could not start floating overlay — opened in-app panel")
        }
    }

    fun stopFloatingOverlayService() {
        val ctx = getApplication<Application>()
        ctx.stopService(Intent(ctx, GameOverlayService::class.java))
        _isOverlayServiceRunning.value = false
    }

    fun boostAndLaunchSelectedGame() {
        val audit = refreshSecurityAudit()
        if (!audit.isSafeForGameplay) {
            hardware.audioEnhancer.pulseHaptic(false)
            showStatus("Security lock: ${audit.reasons.firstOrNull() ?: "APK integrity violation"}")
            return
        }
        val s = settings.value
        val pkg = s.selectedGamePackage ?: addedGames.value.firstOrNull()?.packageName
        if (pkg == null) {
            showStatus("Tap '+' to add a game to your Launcher first")
            return
        }
        viewModelScope.launch {
            val remaining = runCatching { repo.getRemainingTurboSecondsChecked() }.getOrDefault(0L)
            _remainingTurboSeconds.value = remaining
            hardware.audioEnhancer.playTacticalTone()
            hardware.audioEnhancer.pulseHaptic(true)
            val res = hardware.performRealMemoryBoost(
                protectedPackages = s.addedGamePackages + pkg,
                allKnownPackages = _installedApps.value.map { it.packageName },
                backgroundLimitIndex = s.backgroundLimitIndex,
                cacheLimitIndex = s.cacheLimitIndex
            )
            updateSettings {
                it.copy(
                    cpuMode = CpuMode.ACCELERATION,
                    totalBoostCount = it.totalBoostCount + 1,
                    lastFreedMb = res.freedMb
                )
            }
            showStatus("Overdrive Boosted +${res.freedMb} MB • Launching!")
            launchGamePackage(pkg, settings.value.copy(cpuMode = CpuMode.ACCELERATION))
        }
    }

    fun launchSelectedGame() {
        val audit = refreshSecurityAudit()
        if (!audit.isSafeForGameplay) {
            hardware.audioEnhancer.pulseHaptic(false)
            showStatus("Security lock: ${audit.reasons.firstOrNull() ?: "APK integrity violation"}")
            return
        }
        val s = settings.value
        val pkg = s.selectedGamePackage ?: addedGames.value.firstOrNull()?.packageName
        if (pkg == null) {
            showStatus("Tap '+' to add a game to your Launcher first")
            return
        }
        viewModelScope.launch {
            val remaining = runCatching { repo.getRemainingTurboSecondsChecked() }.getOrDefault(0L)
            _remainingTurboSeconds.value = remaining
            launchGamePackage(pkg, s)
        }
    }

    fun launchGameByPackage(pkg: String) {
        val audit = refreshSecurityAudit()
        if (!audit.isSafeForGameplay) {
            hardware.audioEnhancer.pulseHaptic(false)
            showStatus("Security lock: ${audit.reasons.firstOrNull() ?: "APK integrity violation"}")
            return
        }
        val s = settings.value.copy(selectedGamePackage = pkg)
        selectGame(pkg)
        viewModelScope.launch {
            val remaining = runCatching { repo.getRemainingTurboSecondsChecked() }.getOrDefault(0L)
            _remainingTurboSeconds.value = remaining
            launchGamePackage(pkg, s)
        }
    }

    private suspend fun launchGamePackage(pkg: String, s: GameTurboSettings) {
        val nowMs = System.currentTimeMillis()
        val vipActive = isVipActive(nowMs)
        val hasMaxPerfAccess = vipActive || s.isMaxPerfUnlocked(nowMs)
        val profile = _hyperPerfState.value.perGameProfiles[pkg]
        val autoRule = _perGameAutoRules.value[pkg]?.takeIf { it.enabled }
        var effectiveSettings = if (profile != null) {
            val resolvedCpuMode = if (profile.cpuMode == CpuMode.MAX_PERFORMANCE && !hasMaxPerfAccess && s.turboCoins < com.example.data.MAX_PERF_LAUNCH_COIN_COST) {
                CpuMode.ACCELERATION
            } else {
                profile.cpuMode
            }
            s.copy(
                cpuMode = resolvedCpuMode,
                frameRateTarget = profile.targetFps,
                eqPreset = profile.eqPreset,
                reduceTouchLatency = profile.reduceTouchLatency,
                wifiLowLatencyLockEnabled = profile.wifiLowLatencyLock,
                oledThermalSaverEnabled = profile.oledThermalSaver
            )
        } else s
        if (autoRule != null) {
            val ruleCpu = if (autoRule.targetCpuMode == CpuMode.MAX_PERFORMANCE && !hasMaxPerfAccess && s.turboCoins < com.example.data.MAX_PERF_LAUNCH_COIN_COST) {
                CpuMode.ACCELERATION
            } else {
                autoRule.targetCpuMode
            }
            effectiveSettings = effectiveSettings.copy(
                cpuMode = ruleCpu,
                frameRateTarget = autoRule.targetFps,
                autoDndOnEnter = autoRule.autoDnd,
                gamePanelStyle = autoRule.overlayStyle
            )
            repo.updateSettings {
                it.copy(
                    cpuMode = ruleCpu,
                    frameRateTarget = autoRule.targetFps,
                    autoDndOnEnter = autoRule.autoDnd,
                    gamePanelStyle = autoRule.overlayStyle
                )
            }
            if (autoRule.autoBoost) {
                hardware.performRealMemoryBoost(
                    protectedPackages = effectiveSettings.addedGamePackages + pkg,
                    allKnownPackages = _installedApps.value.map { it.packageName },
                    backgroundLimitIndex = effectiveSettings.backgroundLimitIndex,
                    cacheLimitIndex = effectiveSettings.cacheLimitIndex
                )
            }
        }

        // Coin deduction: Normal launch = 5 Coins, Max Performance launch = 10 Coins (VIP = Free)
        val rawLaunchCost = com.example.data.computeGameLaunchCoinCost(effectiveSettings.cpuMode, vipActive)
        val coveredByToggle = effectiveSettings.cpuMode == CpuMode.MAX_PERFORMANCE && maxPerfFirstLaunchCovered
        val launchCost = if (coveredByToggle) 0 else rawLaunchCost
        if (coveredByToggle) {
            maxPerfFirstLaunchCovered = false
        }
        if (launchCost > 0) {
            val gameName = _installedApps.value.firstOrNull { it.packageName == pkg }?.appName
                ?: pkg.substringAfterLast('.')
            var charged = false
            repo.updateSettings { current ->
                if (current.turboCoins < launchCost) {
                    current
                } else {
                    charged = true
                    current.copy(
                        turboCoins = (current.turboCoins - launchCost).coerceAtLeast(0),
                        coinHistoryJson = com.example.data.CoinHistoryCodec.append(
                            current.coinHistoryJson,
                            delta = -launchCost,
                            reason = if (effectiveSettings.cpuMode == CpuMode.MAX_PERFORMANCE) {
                                "Max Perf Launch $gameName"
                            } else {
                                "Launch $gameName"
                            },
                            timestampMs = nowMs
                        )
                    )
                }
            }
            if (!charged) {
                hardware.audioEnhancer.pulseHaptic(false)
                openWatchAdPrompt(
                    targetGameName = gameName,
                    launchAfterReward = true,
                    unlockMaxPerfAfterReward = effectiveSettings.cpuMode == CpuMode.MAX_PERFORMANCE
                )
                val modeLabel = if (effectiveSettings.cpuMode == CpuMode.MAX_PERFORMANCE) "Max Performance launch" else "Game launch"
                showStatus("Need $launchCost Coins for $modeLabel — Google Sign-In (+50), Daily (+$remoteDailyFreeCoins) or Ad (+$remoteAdRewardCoins)")
                return
            }
        }
        val gameName = addedGames.value.find { it.packageName == pkg }?.appName ?: pkg
        activeMatchPkg = pkg
        activeMatchName = gameName
        activeMatchStartMs = System.currentTimeMillis()
        activeMatchStartBattery = _telemetry.value.batteryPercent
        playUiFeedback(strong = true)
        if (effectiveSettings.perfAutoRestoreOnExit) {
            capturePreGameSnapshot(gameName, effectiveSettings)
        }
        if (effectiveSettings.perfPreLaunchPipelineEnabled) {
            runPreLaunchPipelineInternal(protectedPkg = pkg, s = effectiveSettings)
        }
        val wifiPluginActive = com.example.data.TurboPluginId.PING_BANDWIDTH_CLEANER.id in effectiveSettings.enabledPluginIds
        val preGamePluginActive = com.example.data.TurboPluginId.AUTO_PREGAME_FLUSH.id in effectiveSettings.enabledPluginIds
        if (effectiveSettings.wifiLowLatencyLockEnabled || wifiPluginActive) {
            val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(true)
            _hyperPerfState.value = _hyperPerfState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
            _perfSuiteState.value = _perfSuiteState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
        }
        if (effectiveSettings.autoShaderWarmupOnLaunch || preGamePluginActive) {
            val report = withContext(Dispatchers.Default) {
                hyperPerfEngine.runShaderPreWarmAndArtCheck(pkg)
            }
            _hyperPerfState.value = _hyperPerfState.value.copy(shaderReport = report)
        }
        if (effectiveSettings.selfThrottleInGameEnabled) {
            withContext(Dispatchers.Default) {
                hyperPerfEngine.applySelfThrottleYield(runGcCompaction = true)
            }
            _hyperPerfState.value = _hyperPerfState.value.copy(selfThrottleYieldActive = true)
        }
        if (effectiveSettings.openingAnimation) {
            _launchingGameName.value = gameName
            delay(600L)
            _launchingGameName.value = null
        }
        if (effectiveSettings.autoDndOnEnter || effectiveSettings.dndMode) {
            hardware.setDoNotDisturb(true)
        }
        if (effectiveSettings.muteNotificationsInGame || effectiveSettings.notificationMuteMode) {
            hardware.audioEnhancer.setNotificationMuted(true)
        }
        if (effectiveSettings.lockBrightness) {
            hardware.setAutoBrightness(false)
            hardware.setBrightnessFraction(_brightnessFraction.value)
        }
        if (effectiveSettings.rotationLock) {
            hardware.setAutoRotate(false)
        }
        if (effectiveSettings.effectSoundEnabled && effectiveSettings.eqPreset != EqPreset.OFF) {
            _audioFxStatus.value = hardware.audioEnhancer.applyMultiBandProfile(
                enabled = true,
                preset = effectiveSettings.eqPreset,
                footstepsBoostDb = effectiveSettings.footstepsBoostDb,
                limiterEnabled = effectiveSettings.audioLimiterEnabled
            )
        }
        val t = _telemetry.value
        if ((effectiveSettings.systemRefreshLockEnabled || effectiveSettings.systemRefreshLockAutoOnGame) &&
            (hardware.refreshRateGuard.hasWriteSecureSettings() ||
                android.provider.Settings.System.canWrite(getApplication()))
        ) {
            val (snap, lockState) = hardware.refreshRateGuard.applySystemRefreshLock(
                requestedHz = effectiveSettings.systemRefreshTargetHz,
                supportedRates = t.supportedRefreshRates,
                existingSnapshotJson = effectiveSettings.systemRefreshRestoreSnapshot
            )
            _hyperPerfState.value = _hyperPerfState.value.copy(refreshLockState = lockState)
            if (lockState.isLocked && snap != effectiveSettings.systemRefreshRestoreSnapshot) {
                repo.updateSettings { it.copy(systemRefreshRestoreSnapshot = snap) }
            }
        }
        hardware.performanceEngine.setClockGuardWakeLock(effectiveSettings.adpfContinuousGuardEnabled)
        hardware.performanceEngine.applyProfile(
            settings = effectiveSettings,
            supportedRates = t.supportedRefreshRates,
            isInGameLaunch = true,
            batteryPercent = t.batteryPercent,
            isCharging = t.isCharging
        )
        if (effectiveSettings.disablePowerSavingInGame && hardware.performanceEngine.isBatterySaverActive()) {
            showStatus("Battery Saver detected — disable Power Saving for max FPS")
        }
        if (preGamePluginActive) {
            val allPkgs = _installedApps.value.map { it.packageName }
            val cleanRes = storageCleaner.runPreLaunchClean(
                protectedPackages = effectiveSettings.addedGamePackages + pkg,
                allKnownPackages = allPkgs,
                backgroundLimitIndex = effectiveSettings.backgroundLimitIndex,
                cacheLimitIndex = effectiveSettings.cacheLimitIndex.coerceAtLeast(1),
                stepDelayMs = 0L
            )
            cleanRes.afterSnapshot?.let { _storageRamHealth.value = it }
            updateSettings { cur ->
                cur.copy(
                    totalBoostCount = cur.totalBoostCount + 1,
                    lastFreedMb = cleanRes.freedRamMb.coerceAtLeast(cur.lastFreedMb),
                    lastStorageFreedKb = cleanRes.freedStorageKb,
                    lastStorageCleanedAtMs = System.currentTimeMillis()
                )
            }
        } else if (
            effectiveSettings.preventMemoryLeaks ||
            effectiveSettings.smartBackgroundControl ||
            effectiveSettings.increaseCpuPerformance ||
            effectiveSettings.increaseGpuPerformance ||
            effectiveSettings.highPerfFpsControl ||
            com.example.data.TurboPluginId.DEEP_RAM_SWEEPER.id in effectiveSettings.enabledPluginIds
        ) {
            val allPkgs = _installedApps.value.map { it.packageName }
            hardware.performRealMemoryBoost(
                protectedPackages = effectiveSettings.addedGamePackages + pkg,
                allKnownPackages = allPkgs,
                backgroundLimitIndex = effectiveSettings.backgroundLimitIndex,
                cacheLimitIndex = effectiveSettings.cacheLimitIndex
            )
        }
        if (hardware.checkPermissions().overlayGranted) {
            startFloatingOverlayService()
        }
        _sessionHistory.value = listOf(
            GameSessionRecord(
                packageName = pkg,
                appName = gameName,
                timestampMillis = System.currentTimeMillis(),
                cpuMode = effectiveSettings.cpuMode
            )
        ) + _sessionHistory.value.take(19)
        updateSettings { it.copy(totalUsageMinutes = it.totalUsageMinutes + 1) }

        unityAdsManager?.suppressForegroundAdTemporarily(180_000L)
        val launched = hardware.launchPackage(pkg)
        if (!launched) {
            showStatus("Could not launch $gameName — opening Game Panel")
            _isInAppOverlayOpen.value = true
        }
    }

    private var hasPlayedXSpaceIntroInSession: Boolean = false

    fun shouldPlayXSpaceIntro(): Boolean {
        return settings.value.xSpaceIntroEnabled
    }

    fun markXSpaceIntroPlayed() {
        hasPlayedXSpaceIntroInSession = true
    }

    fun setXSpaceIntroEnabled(enabled: Boolean) {
        if (enabled) {
            hasPlayedXSpaceIntroInSession = false
        }
        updateSettings { it.copy(xSpaceIntroEnabled = enabled) }
    }

    fun setXSpaceIntroSoundEnabled(enabled: Boolean) {
        updateSettings { it.copy(xSpaceIntroSoundEnabled = enabled) }
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
        statusDismissJob?.cancel()
        statusDismissJob = viewModelScope.launch {
            delay(2600L)
            if (_statusMessage.value == message) {
                _statusMessage.value = null
            }
        }
    }

    fun clearStatus() {
        statusDismissJob?.cancel()
        _statusMessage.value = null
    }

    // =========================================================================
    // UPDATE 1.2: 10 HYPER-PERFORMANCE ACTIONS
    // =========================================================================

    fun savePerGameProfile(profile: PerGameEngineProfile) {
        val nextMap = _hyperPerfState.value.perGameProfiles.toMutableMap().apply {
            put(profile.packageName, profile)
        }
        _hyperPerfState.value = _hyperPerfState.value.copy(perGameProfiles = nextMap)
        val encoded = PerGameEngineProfile.encodeMap(nextMap)
        updateSettings { cur ->
            if (cur.selectedGamePackage == profile.packageName) {
                cur.copy(
                    perGameProfilesJson = encoded,
                    cpuMode = profile.cpuMode,
                    frameRateTarget = profile.targetFps,
                    eqPreset = profile.eqPreset,
                    reduceTouchLatency = profile.reduceTouchLatency,
                    wifiLowLatencyLockEnabled = profile.wifiLowLatencyLock,
                    oledThermalSaverEnabled = profile.oledThermalSaver
                )
            } else {
                cur.copy(perGameProfilesJson = encoded)
            }
        }
        val appName = _installedApps.value.find { it.packageName == profile.packageName }?.appName ?: profile.packageName
        showStatus("Saved custom profile for $appName")
    }

    fun deletePerGameProfile(packageName: String) {
        val nextMap = _hyperPerfState.value.perGameProfiles.toMutableMap().apply { remove(packageName) }
        _hyperPerfState.value = _hyperPerfState.value.copy(perGameProfiles = nextMap)
        updateSettings { it.copy(perGameProfilesJson = PerGameEngineProfile.encodeMap(nextMap)) }
        showStatus("Cleared custom profile")
    }

    fun toggleWifiLowLatencyLock(enable: Boolean) {
        val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(enable)
        _hyperPerfState.value = _hyperPerfState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
        _perfSuiteState.value = _perfSuiteState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
        updateSettings { it.copy(wifiLowLatencyLockEnabled = enable) }
        showStatus(if (enable) "Wi-Fi Low-Latency Lock: $label" else "Wi-Fi Low-Latency Lock released")
    }

    fun runDnsBenchmark() {
        viewModelScope.launch {
            _hyperPerfState.value = _hyperPerfState.value.copy(dnsBenchmarkRunning = true)
            val results = hyperPerfEngine.benchmarkGamingDns()
            val fastest = results.firstOrNull { it.reachable }
            _hyperPerfState.value = _hyperPerfState.value.copy(
                dnsBenchmarks = results,
                dnsBenchmarkRunning = false
            )
            showStatus(
                fastest?.let { "Fastest DNS: ${it.label} (${it.latencyMs}ms)" }
                    ?: "DNS probe finished — check Wi-Fi/Cellular"
            )
        }
    }

    fun selectPreferredDns(ip: String) {
        updateSettings { it.copy(preferredDnsServer = ip) }
        showStatus("Preferred Gaming DNS set to $ip")
    }

    fun toggleBandwidthGuard(enable: Boolean) {
        updateSettings { it.copy(bandwidthGuardEnabled = enable) }
        val report = hyperPerfEngine.sampleBandwidthGuard(enable, settings.value.addedGamePackages)
        _hyperPerfState.value = _hyperPerfState.value.copy(bandwidthReport = report)
    }

    fun scanBandwidthNow() {
        val report = hyperPerfEngine.sampleBandwidthGuard(true, settings.value.addedGamePackages)
        _hyperPerfState.value = _hyperPerfState.value.copy(bandwidthReport = report)
        showStatus("Bandwidth: ${report.statusLabel}")
    }

    fun refreshRamHogs() {
        viewModelScope.launch {
            _hyperPerfState.value = _hyperPerfState.value.copy(ramHogsScanning = true)
            val hogs = withContext(Dispatchers.Default) {
                hyperPerfEngine.inspectRamHogs(settings.value.addedGamePackages)
            }
            _hyperPerfState.value = _hyperPerfState.value.copy(ramHogs = hogs, ramHogsScanning = false)
        }
    }

    fun openAppForceStopSettings(packageName: String) {
        unityAdsManager?.suppressForegroundAdTemporarily()
        val opened = hyperPerfEngine.openAppDetailsForForceStop(packageName)
        if (!opened) {
            showStatus("Unable to open App Settings for $packageName")
        }
    }

    fun toggleChargeHeatBalancer(enable: Boolean) {
        updateSettings { it.copy(chargeHeatBalancerEnabled = enable) }
        val advice = hyperPerfEngine.evaluateChargeHeatBalance(
            enabled = enable,
            telemetry = _telemetry.value,
            headroomSeconds = hardware.performanceEngine.status.value.thermalHeadroomSeconds,
            requestedTargetFps = maxOf(settings.value.frameRateTarget, settings.value.fpsGameTarget)
        )
        _hyperPerfState.value = _hyperPerfState.value.copy(chargeHeatAdvice = advice)
    }

    fun applyChargeHeatRecommendedFps() {
        val rec = _hyperPerfState.value.chargeHeatAdvice.recommendedTargetFps
        updateSettings { it.copy(frameRateTarget = rec, fpsGameTarget = 0) }
        showStatus("Thermal Balancer applied ${rec}Hz target")
    }

    fun toggleSelfThrottleInGame(enable: Boolean) {
        if (enable) {
            hyperPerfEngine.applySelfThrottleYield(runGcCompaction = true)
        }
        _hyperPerfState.value = _hyperPerfState.value.copy(selfThrottleYieldActive = enable)
        updateSettings { it.copy(selfThrottleInGameEnabled = enable) }
        showStatus(if (enable) "Turbo X CPU Yield & Self-Throttle Armed" else "Self-Throttle Disabled")
    }

    fun toggleOledThermalSaver(enable: Boolean, strength: Float = settings.value.oledDimStrength) {
        val clamped = strength.coerceIn(0.05f, 0.35f)
        if (enable) {
            hardware.setAutoBrightness(false)
        }
        updateSettings { it.copy(oledThermalSaverEnabled = enable, oledDimStrength = clamped) }
        showStatus(if (enable) "OLED Thermal Power Saver ON (${(clamped * 100).toInt()}%)" else "OLED Thermal Power Saver OFF")
    }

    fun updateTouchCalibration(deadzonePx: Int, aimGain: Float) {
        updateSettings {
            it.copy(
                touchEdgeDeadzonePx = deadzonePx.coerceIn(0, 40),
                touchAimCurveGain = aimGain.coerceIn(0.8f, 1.6f)
            )
        }
    }

    fun recordTouchRateSamples(deltasMs: List<Float>) {
        val measured = hyperPerfEngine.analyzeTouchDeltasMs(deltasMs, _hyperPerfState.value.touchMeasurement.peakHz)
        _hyperPerfState.value = _hyperPerfState.value.copy(touchMeasurement = measured)
    }

    fun runShaderWarmupForSelectedGame() {
        viewModelScope.launch {
            _hyperPerfState.value = _hyperPerfState.value.copy(shaderWarming = true)
            val pkg = settings.value.selectedGamePackage ?: addedGames.value.firstOrNull()?.packageName
            val report = withContext(Dispatchers.Default) {
                hyperPerfEngine.runShaderPreWarmAndArtCheck(pkg)
            }
            _hyperPerfState.value = _hyperPerfState.value.copy(
                shaderReport = report,
                shaderWarming = false
            )
            showStatus("Shader Warmup: ${report.compiledPrograms} pipelines in ${report.durationMs}ms")
        }
    }

    fun setAutoShaderWarmupOnLaunch(enable: Boolean) {
        updateSettings { it.copy(autoShaderWarmupOnLaunch = enable) }
    }

    // =========================================================================
    // 120HZ ANTI-DROP SUITE (Features 1, 3, 6, 7)
    // =========================================================================

    fun toggleSystemRefreshLock(enable: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enable)
        val cur = settings.value
        if (enable) {
            val (snap, lockState) = hardware.refreshRateGuard.applySystemRefreshLock(
                requestedHz = cur.systemRefreshTargetHz,
                supportedRates = _telemetry.value.supportedRefreshRates,
                existingSnapshotJson = cur.systemRefreshRestoreSnapshot
            )
            _hyperPerfState.value = _hyperPerfState.value.copy(refreshLockState = lockState)
            updateSettings {
                it.copy(
                    systemRefreshLockEnabled = lockState.isLocked,
                    systemRefreshRestoreSnapshot = snap
                )
            }
            showStatus(
                when {
                    lockState.hasWriteSecureSettings && lockState.isLocked ->
                        "System ${lockState.targetHz}Hz Force Lock ACTIVE"
                    lockState.isLocked ->
                        "System Write ${lockState.targetHz}Hz applied (Grant ADB for PowerKeeper)"
                    else ->
                        "Copy ADB command below to grant WRITE_SECURE_SETTINGS"
                }
            )
        } else {
            val restored = hardware.refreshRateGuard.restoreSystemRefreshLock(cur.systemRefreshRestoreSnapshot)
            _hyperPerfState.value = _hyperPerfState.value.copy(refreshLockState = restored)
            updateSettings {
                it.copy(
                    systemRefreshLockEnabled = false,
                    systemRefreshRestoreSnapshot = ""
                )
            }
            showStatus("System default refresh rate restored")
        }
    }

    fun selectSystemRefreshTargetHz(hz: Int) {
        hardware.audioEnhancer.pulseHaptic(false)
        val resolved = RefreshRateGuardEngine.resolveSupportedRefreshTarget(
            requestedHz = hz,
            supportedRates = _telemetry.value.supportedRefreshRates
        )
        val cur = settings.value
        if (cur.systemRefreshLockEnabled) {
            val (snap, lockState) = hardware.refreshRateGuard.applySystemRefreshLock(
                requestedHz = resolved,
                supportedRates = _telemetry.value.supportedRefreshRates,
                existingSnapshotJson = cur.systemRefreshRestoreSnapshot
            )
            _hyperPerfState.value = _hyperPerfState.value.copy(refreshLockState = lockState)
            updateSettings {
                it.copy(
                    systemRefreshTargetHz = resolved,
                    frameRateTarget = resolved,
                    systemRefreshRestoreSnapshot = snap
                )
            }
        } else {
            updateSettings { it.copy(systemRefreshTargetHz = resolved, frameRateTarget = resolved) }
            _hyperPerfState.value = _hyperPerfState.value.copy(
                refreshLockState = hardware.refreshRateGuard.inspectSystemRefreshState(false, resolved)
            )
        }
        showStatus("System lock target set to ${resolved}Hz")
    }

    fun toggleAutoRefreshLockOnGame(enable: Boolean) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings { it.copy(systemRefreshLockAutoOnGame = enable) }
        showStatus(
            if (enable) "Auto 120Hz Lock armed for game launches"
            else "Auto 120Hz Lock on launch disabled"
        )
    }

    fun copyAdbRefreshCommand() {
        val copied = hardware.refreshRateGuard.copyAdbCommandToClipboard()
        showStatus(
            if (copied) "ADB command copied! Run via PC ADB or Shizuku"
            else hardware.refreshRateGuard.buildAdbGrantCommand()
        )
    }

    fun verifySecureRefreshPermission() {
        refreshPermissionsAndHardware()
        val state = _hyperPerfState.value.refreshLockState
        showStatus(
            if (state.hasWriteSecureSettings) "WRITE_SECURE_SETTINGS verified! You can lock 120Hz now"
            else "Permission not granted yet — run ADB or Shizuku command first"
        )
    }

    fun openShizukuApp() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.refreshRateGuard.openShizukuApp()) {
            showStatus("Shizuku app not found on this device")
        }
    }

    fun openXiaomiRefreshSettings() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.refreshRateGuard.openXiaomiHighRefreshOrDisplaySettings()) {
            showStatus("Open Settings -> Display -> Refresh Rate")
        }
    }

    fun openGameBatterySettings(packageName: String?) {
        unityAdsManager?.suppressForegroundAdTemporarily()
        if (!hardware.refreshRateGuard.openAppBatteryUnrestrictedSettings(packageName)) {
            showStatus("Open App Info -> Battery -> No restrictions")
        }
    }

    fun toggleOverlaySurfaceVote(enable: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enable)
        updateSettings { it.copy(overlaySurfaceVoteEnabled = enable) }
        showStatus(
            if (enable) "Overlay 120Hz Surface Vote ON (CHANGE_FRAME_RATE_ALWAYS)"
            else "Overlay Surface Vote OFF"
        )
    }

    fun toggleAdpfContinuousGuard(enable: Boolean) {
        hardware.audioEnhancer.pulseHaptic(enable)
        updateSettings {
            it.copy(
                adpfContinuousGuardEnabled = enable,
                enableAdpfHints = enable || it.enableAdpfHints
            )
        }
        hardware.performanceEngine.setClockGuardWakeLock(enable)
        showStatus(
            if (enable) "ADPF 85ms Continuous Clock Guard ON"
            else "ADPF Clock Guard back to standard cadence"
        )
    }

    fun toggleGame120HzChecklistStep(packageName: String, stepId: String) {
        hardware.audioEnhancer.pulseHaptic(false)
        updateSettings {
            it.copy(
                game120HzChecklistJson = RefreshRateGuardEngine.toggleChecklistStep(
                    jsonRaw = it.game120HzChecklistJson,
                    packageName = packageName,
                    stepId = stepId
                )
            )
        }
    }

    // =========================================================================
    // X-GAME SPACE UI/UX ENHANCEMENTS (Haptic/SFX & Tactical Loadout Presets)
    // =========================================================================

    fun playXSpaceUiFeedback(strong: Boolean = false) {
        hardware.audioEnhancer.playCyberUiClick(
            soundEnabled = settings.value.xSpaceUiSoundEnabled,
            strong = strong
        )
    }

    fun toggleXSpaceUiSound() {
        val next = !settings.value.xSpaceUiSoundEnabled
        updateSettings { it.copy(xSpaceUiSoundEnabled = next) }
        hardware.audioEnhancer.playCyberUiClick(soundEnabled = next, strong = false)
        showStatus(if (next) "Cyber UI Sound ON" else "Cyber UI Sound Muted")
    }

    fun setGameCardVideo(packageName: String, videoPath: String?, rotationMode: Int = com.example.ui.components.CARD_VIDEO_ROTATION_AUTO) {
        updateSettings { current ->
            val updatedJson = if (videoPath.isNullOrBlank()) {
                com.example.ui.components.GameCardVideoCodec.withoutVideo(current.gameCardVideosJson, packageName)
            } else {
                com.example.ui.components.GameCardVideoCodec.withVideo(
                    rawJson = current.gameCardVideosJson,
                    packageName = packageName,
                    config = com.example.ui.components.GameCardVideoConfig(
                        path = videoPath,
                        rotationMode = rotationMode
                    )
                )
            }
            current.copy(gameCardVideosJson = updatedJson)
        }
        showStatus(if (videoPath.isNullOrBlank()) "Card video removed" else "Card video updated")
    }

    fun setGameCardVideoRotation(packageName: String, rotationMode: Int) {
        updateSettings { current ->
            current.copy(
                gameCardVideosJson = com.example.ui.components.GameCardVideoCodec.withRotation(
                    rawJson = current.gameCardVideosJson,
                    packageName = packageName,
                    rotationMode = rotationMode
                )
            )
        }
    }

    fun applyXSpacePreset(preset: XSpacePreset) {
        val resolvedMax = RefreshRateGuardEngine.resolveSupportedRefreshTarget(
            requestedHz = 120,
            supportedRates = _telemetry.value.supportedRefreshRates
        )
        when (preset) {
            XSpacePreset.ESPORTS -> {
                val dndGranted = hardware.setDoNotDisturb(true)
                hardware.audioEnhancer.setNotificationMuted(true)
                hardware.performanceEngine.setClockGuardWakeLock(true)
                updateSettings { s ->
                    s.copy(
                        cpuMode = CpuMode.ACCELERATION,
                        frameRateTarget = resolvedMax,
                        increaseCpuPerformance = true,
                        increaseGpuPerformance = true,
                        optimizeFramePacing = true,
                        reduceTouchLatency = true,
                        highPerfFpsControl = true,
                        dndMode = dndGranted || s.dndMode,
                        notificationMuteMode = true,
                        activeInfoHud = true,
                        turboXMode = true
                    )
                }
                playXSpaceUiFeedback(strong = true)
                showStatus("E-Sports Pro Loadout Engaged (${resolvedMax}Hz)")
            }

            XSpacePreset.COOL -> {
                if (settings.value.systemRefreshLockEnabled) {
                    val restored = hardware.refreshRateGuard.restoreSystemRefreshLock(
                        settings.value.systemRefreshRestoreSnapshot
                    )
                    _hyperPerfState.value = _hyperPerfState.value.copy(refreshLockState = restored)
                }
                hardware.performanceEngine.setClockGuardWakeLock(false)
                updateSettings { s ->
                    s.copy(
                        cpuMode = CpuMode.ENERGY_SAVING,
                        frameRateTarget = 60,
                        fpsGameTarget = 0,
                        increaseCpuPerformance = false,
                        increaseGpuPerformance = false,
                        turboXMode = false,
                        systemRefreshLockEnabled = false,
                        systemRefreshRestoreSnapshot = "",
                        adpfContinuousGuardEnabled = false,
                        oledThermalSaverEnabled = true
                    )
                }
                playXSpaceUiFeedback(strong = false)
                showStatus("Cool Balance Loadout Active (60Hz Eco)")
            }

            XSpacePreset.MAX_120 -> {
                val cur = settings.value
                val (snap, lockState) = hardware.refreshRateGuard.applySystemRefreshLock(
                    requestedHz = resolvedMax,
                    supportedRates = _telemetry.value.supportedRefreshRates,
                    existingSnapshotJson = cur.systemRefreshRestoreSnapshot
                )
                _hyperPerfState.value = _hyperPerfState.value.copy(refreshLockState = lockState)
                hardware.performanceEngine.setClockGuardWakeLock(true)
                updateSettings { s ->
                    s.copy(
                        cpuMode = CpuMode.ACCELERATION,
                        frameRateTarget = resolvedMax,
                        systemRefreshTargetHz = resolvedMax,
                        systemRefreshLockEnabled = lockState.isLocked,
                        systemRefreshRestoreSnapshot = snap,
                        adpfContinuousGuardEnabled = true,
                        enableAdpfHints = true,
                        overlaySurfaceVoteEnabled = true,
                        increaseGpuPerformance = true,
                        optimizeFramePacing = true,
                        highPerfFpsControl = true,
                        turboXMode = true
                    )
                }
                playXSpaceUiFeedback(strong = true)
                showStatus(
                    if (lockState.isLocked) {
                        "Max ${resolvedMax}Hz Anti-Drop Suite ACTIVE"
                    } else {
                        "Max ${resolvedMax}Hz Profile Ready — Grant ADB/Shizuku for System Lock"
                    }
                )
            }
        }
    }

    // region Bilingual Tutorial System (Features 1, 4, 5, 7, 8, 9, 10)
    fun openTutorialModal(type: com.example.data.TutorialModalType) {
        _activeTutorialModal.value = type
    }

    fun dismissTutorialModal() {
        _activeTutorialModal.value = com.example.data.TutorialModalType.NONE
    }

    fun setTutorialLanguage(language: com.example.data.TutorialLanguage) {
        updateSettings { it.copy(tutorialLanguage = language) }
    }

    fun completeWelcomeTutorial() {
        if (_activeTutorialModal.value == com.example.data.TutorialModalType.WELCOME_ONBOARDING) {
            _activeTutorialModal.value = com.example.data.TutorialModalType.NONE
        }
        updateSettings { it.copy(hasCompletedWelcomeTutorial = true) }
    }

    fun completeHomeSpotlight() {
        if (_activeTutorialModal.value == com.example.data.TutorialModalType.HOME_SPOTLIGHT) {
            _activeTutorialModal.value = com.example.data.TutorialModalType.NONE
        }
        updateSettings { it.copy(hasCompletedHomeSpotlight = true) }
    }

    fun completeXSpaceTour() {
        if (_activeTutorialModal.value == com.example.data.TutorialModalType.XSPACE_TOUR) {
            _activeTutorialModal.value = com.example.data.TutorialModalType.NONE
        }
        updateSettings { it.copy(hasCompletedXSpaceTour = true, hasVisitedXGameSpace = true) }
    }

    fun markXGameSpaceVisited() {
        if (!settings.value.hasVisitedXGameSpace) {
            updateSettings { it.copy(hasVisitedXGameSpace = true) }
        }
    }

    fun markFloatingHudTested() {
        if (!settings.value.hasTestedFloatingHud) {
            updateSettings { it.copy(hasTestedFloatingHud = true) }
        }
    }
    // endregion

    // region Simple 1-Tap Plugins Hub (User-Friendly Add-ons & Share Setup)
    fun togglePlugin(pluginId: String) {
        val current = settings.value
        val enabling = pluginId !in current.enabledPluginIds
        val nextIds = if (enabling) {
            current.enabledPluginIds + pluginId
        } else {
            current.enabledPluginIds - pluginId
        }
        hardware.audioEnhancer.pulseHaptic(enabling)

        updateSettings { s ->
            val withIds = s.copy(enabledPluginIds = nextIds)
            when (pluginId) {
                com.example.data.TurboPluginId.AIM_RETICLE.id -> withIds.copy(
                    crosshairStyle = if (enabling) {
                        if (s.crosshairStyle == CrosshairStyle.NONE) CrosshairStyle.RETICLE else s.crosshairStyle
                    } else {
                        CrosshairStyle.NONE
                    }
                )
                com.example.data.TurboPluginId.FOOTSTEPS_AUDIO.id -> withIds.copy(
                    effectSoundEnabled = enabling || s.effectSoundEnabled,
                    eqPreset = if (enabling) EqPreset.FPS_FOOTSTEPS else EqPreset.OFF
                )
                com.example.data.TurboPluginId.EDGE_SHIELD.id -> withIds.copy(
                    edgeMistouchGuard = enabling
                )
                com.example.data.TurboPluginId.THERMAL_GUARD.id -> withIds.copy(
                    frameDropProtectionEnabled = enabling
                )
                com.example.data.TurboPluginId.AUTO_PREGAME_FLUSH.id -> withIds.copy(
                    autoShaderWarmupOnLaunch = enabling
                )
                com.example.data.TurboPluginId.PING_BANDWIDTH_CLEANER.id -> withIds.copy(
                    wifiLowLatencyLockEnabled = enabling,
                    bandwidthGuardEnabled = enabling
                )
                else -> withIds
            }
        }

        when (pluginId) {
            com.example.data.TurboPluginId.FOOTSTEPS_AUDIO.id -> {
                applyAudioProConfig(
                    enabled = enabling,
                    preset = if (enabling) EqPreset.FPS_FOOTSTEPS else EqPreset.OFF,
                    footstepsBoostDb = current.footstepsBoostDb,
                    limiterEnabled = current.audioLimiterEnabled
                )
            }
            com.example.data.TurboPluginId.THERMAL_GUARD.id -> toggleFrameDropProtection(enabling)
            com.example.data.TurboPluginId.EDGE_SHIELD.id -> toggleEdgeMistouchGuard(enabling)
            com.example.data.TurboPluginId.DEEP_RAM_SWEEPER.id -> {
                if (enabling) {
                    refreshRamHogs()
                    refreshStorageHealth()
                }
                val label = com.example.data.PluginCatalog.plugins.find { it.id == pluginId }?.title?.resolve(current.tutorialLanguage) ?: "RAM Sweeper"
                showStatus(if (enabling) "$label ON" else "$label OFF")
            }
            com.example.data.TurboPluginId.DEEP_CACHE_CLEANER.id -> {
                if (enabling) refreshStorageHealth()
                val label = com.example.data.PluginCatalog.plugins.find { it.id == pluginId }?.title?.resolve(current.tutorialLanguage) ?: "Cache Cleaner"
                showStatus(if (enabling) "$label ON" else "$label OFF")
            }
            com.example.data.TurboPluginId.PING_BANDWIDTH_CLEANER.id -> {
                val (held, modeLabel) = hyperPerfEngine.setWifiLowLatencyLock(enabling)
                val bw = hyperPerfEngine.sampleBandwidthGuard(enabling, current.addedGamePackages)
                _hyperPerfState.value = _hyperPerfState.value.copy(
                    wifiLockActive = held,
                    wifiLockModeLabel = modeLabel,
                    bandwidthReport = bw
                )
                val label = com.example.data.PluginCatalog.plugins.find { it.id == pluginId }?.title?.resolve(current.tutorialLanguage) ?: "Ping Cleaner"
                showStatus(if (enabling) "$label ON ($modeLabel)" else "$label OFF")
            }
            else -> {
                val spec = com.example.data.PluginCatalog.plugins.find { it.id == pluginId }
                val label = spec?.title?.resolve(current.tutorialLanguage) ?: "Plugin"
                showStatus(if (enabling) "$label ON" else "$label OFF")
            }
        }
    }

    fun applyPluginBundle(packId: String) {
        val pack = com.example.data.PluginCatalog.quickPacks.find { it.id == packId } ?: return
        val cur = settings.value
        hardware.audioEnhancer.pulseHaptic(true)
        val hasAim = com.example.data.TurboPluginId.AIM_RETICLE.id in pack.pluginIds
        val hasAudio = com.example.data.TurboPluginId.FOOTSTEPS_AUDIO.id in pack.pluginIds
        val hasShield = com.example.data.TurboPluginId.EDGE_SHIELD.id in pack.pluginIds
        val hasGuard = com.example.data.TurboPluginId.THERMAL_GUARD.id in pack.pluginIds
        val hasAutoPreGame = com.example.data.TurboPluginId.AUTO_PREGAME_FLUSH.id in pack.pluginIds
        val hasPingCleaner = com.example.data.TurboPluginId.PING_BANDWIDTH_CLEANER.id in pack.pluginIds
        val hasRamSweeper = com.example.data.TurboPluginId.DEEP_RAM_SWEEPER.id in pack.pluginIds
        val isAfkPack = pack.id == "pack_afk"

        updateSettings { s ->
            s.copy(
                enabledPluginIds = pack.pluginIds,
                crosshairStyle = if (hasAim) {
                    if (s.crosshairStyle == CrosshairStyle.NONE) CrosshairStyle.RETICLE else s.crosshairStyle
                } else CrosshairStyle.NONE,
                eqPreset = if (hasAudio) EqPreset.FPS_FOOTSTEPS else EqPreset.OFF,
                effectSoundEnabled = hasAudio || s.effectSoundEnabled,
                edgeMistouchGuard = hasShield,
                frameDropProtectionEnabled = hasGuard,
                autoShaderWarmupOnLaunch = hasAutoPreGame || s.autoShaderWarmupOnLaunch,
                wifiLowLatencyLockEnabled = hasPingCleaner || s.wifiLowLatencyLockEnabled,
                bandwidthGuardEnabled = hasPingCleaner || s.bandwidthGuardEnabled,
                cpuMode = if (isAfkPack) CpuMode.ENERGY_SAVING else s.cpuMode
            )
        }
        if (hasAudio) {
            applyAudioProConfig(true, EqPreset.FPS_FOOTSTEPS, cur.footstepsBoostDb, cur.audioLimiterEnabled)
        }
        if (hasPingCleaner) {
            val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(true)
            val bw = hyperPerfEngine.sampleBandwidthGuard(true, cur.addedGamePackages)
            _hyperPerfState.value = _hyperPerfState.value.copy(
                wifiLockActive = held,
                wifiLockModeLabel = label,
                bandwidthReport = bw
            )
        }
        if (hasRamSweeper) {
            refreshRamHogs()
            refreshStorageHealth()
        }
        val title = pack.title.resolve(cur.tutorialLanguage)
        showStatus("$title Applied!")
    }

    fun runDeepBoosterAction(pluginId: String) {
        hardware.audioEnhancer.pulseHaptic(true)
        val lang = settings.value.tutorialLanguage
        viewModelScope.launch {
            val s = settings.value
            val allPkgs = _installedApps.value.map { it.packageName }
            when (pluginId) {
                com.example.data.TurboPluginId.DEEP_RAM_SWEEPER.id -> {
                    val res = hardware.performRealMemoryBoost(
                        protectedPackages = s.addedGamePackages,
                        allKnownPackages = allPkgs,
                        backgroundLimitIndex = 2,
                        cacheLimitIndex = s.cacheLimitIndex.coerceAtLeast(1)
                    )
                    val hogs = withContext(Dispatchers.Default) {
                        hyperPerfEngine.inspectRamHogs(s.addedGamePackages)
                    }
                    _hyperPerfState.value = _hyperPerfState.value.copy(ramHogs = hogs, ramHogsScanning = false)
                    _storageRamHealth.value = storageCleaner.inspectHealth()
                    updateSettings {
                        it.copy(
                            totalBoostCount = it.totalBoostCount + 1,
                            lastFreedMb = res.freedMb.coerceAtLeast(it.lastFreedMb)
                        )
                    }
                    hardware.audioEnhancer.playTacticalTone()
                    showStatus(
                        if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                            "App ${res.trimmedPackages} ခု ရှင်းပြီး RAM +${res.freedMb} MB ရရှိပါပြီ"
                        } else {
                            "Swept ${res.trimmedPackages} bg apps • +${res.freedMb} MB RAM freed"
                        }
                    )
                }

                com.example.data.TurboPluginId.DEEP_CACHE_CLEANER.id -> {
                    val res = storageCleaner.runPreLaunchClean(
                        protectedPackages = s.addedGamePackages,
                        allKnownPackages = allPkgs,
                        backgroundLimitIndex = s.backgroundLimitIndex,
                        cacheLimitIndex = 2,
                        stepDelayMs = 0L
                    )
                    res.afterSnapshot?.let { _storageRamHealth.value = it }
                    updateSettings {
                        it.copy(
                            lastFreedMb = res.freedRamMb.coerceAtLeast(it.lastFreedMb),
                            lastStorageFreedKb = res.freedStorageKb,
                            lastStorageCleanedAtMs = System.currentTimeMillis()
                        )
                    }
                    hardware.audioEnhancer.playTacticalTone()
                    showStatus(
                        if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                            "Cache ${res.freedStorageKb} KB နှင့် RAM +${res.freedRamMb} MB ရှင်းလင်းပြီးပါပြီ"
                        } else {
                            "Deep cleaned ${res.freedStorageKb} KB cache • +${res.freedRamMb} MB RAM"
                        }
                    )
                }

                com.example.data.TurboPluginId.AUTO_PREGAME_FLUSH.id -> {
                    val pkg = s.selectedGamePackage ?: addedGames.value.firstOrNull()?.packageName
                    val cleanRes = storageCleaner.runPreLaunchClean(
                        protectedPackages = s.addedGamePackages,
                        allKnownPackages = allPkgs,
                        backgroundLimitIndex = 2,
                        cacheLimitIndex = 2,
                        stepDelayMs = 0L
                    )
                    val shaderReport = withContext(Dispatchers.Default) {
                        hyperPerfEngine.runShaderPreWarmAndArtCheck(pkg)
                    }
                    cleanRes.afterSnapshot?.let { _storageRamHealth.value = it }
                    _hyperPerfState.value = _hyperPerfState.value.copy(shaderReport = shaderReport)
                    updateSettings {
                        it.copy(
                            totalBoostCount = it.totalBoostCount + 1,
                            lastFreedMb = cleanRes.freedRamMb.coerceAtLeast(it.lastFreedMb),
                            lastStorageFreedKb = cleanRes.freedStorageKb,
                            lastStorageCleanedAtMs = System.currentTimeMillis()
                        )
                    }
                    hardware.audioEnhancer.playTacticalTone()
                    showStatus(
                        if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                            "ဂိမ်းအတွက် RAM +${cleanRes.freedRamMb} MB & Shader အသင့်ပြင်ပြီးပါပြီ"
                        } else {
                            "Pre-Game Flush ready • +${cleanRes.freedRamMb} MB RAM & ${shaderReport.compiledPrograms} shaders"
                        }
                    )
                }

                com.example.data.TurboPluginId.PING_BANDWIDTH_CLEANER.id -> {
                    val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(true)
                    val bw = hyperPerfEngine.sampleBandwidthGuard(true, s.addedGamePackages)
                    if (bw.spikeDetected) {
                        hardware.performRealMemoryBoost(
                            protectedPackages = s.addedGamePackages,
                            allKnownPackages = allPkgs,
                            backgroundLimitIndex = 1,
                            cacheLimitIndex = 0
                        )
                    }
                    _hyperPerfState.value = _hyperPerfState.value.copy(
                        wifiLockActive = held,
                        wifiLockModeLabel = label,
                        bandwidthReport = bw
                    )
                    updateSettings { it.copy(wifiLowLatencyLockEnabled = true, bandwidthGuardEnabled = true) }
                    showStatus(
                        if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                            "Wi-Fi Ping Lock ဖွင့်ပြီး • ${bw.statusLabel}"
                        } else {
                            "Wi-Fi Ping Lock ON • ${bw.statusLabel}"
                        }
                    )
                }

                com.example.data.TurboPluginId.THERMAL_BG_FLUSH.id -> {
                    lastThermalFlushAtMs = System.currentTimeMillis()
                    val res = hardware.performRealMemoryBoost(
                        protectedPackages = s.addedGamePackages,
                        allKnownPackages = allPkgs,
                        backgroundLimitIndex = 2,
                        cacheLimitIndex = 2
                    )
                    val hogs = withContext(Dispatchers.Default) {
                        hyperPerfEngine.inspectRamHogs(s.addedGamePackages)
                    }
                    _hyperPerfState.value = _hyperPerfState.value.copy(ramHogs = hogs)
                    _storageRamHealth.value = storageCleaner.inspectHealth()
                    updateSettings {
                        it.copy(
                            totalBoostCount = it.totalBoostCount + 1,
                            lastFreedMb = res.freedMb.coerceAtLeast(it.lastFreedMb)
                        )
                    }
                    hardware.audioEnhancer.playTacticalTone()
                    showStatus(
                        if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                            "အပူဝန်လျှော့ပြီး • App ${res.trimmedPackages} ခု ရှင်းလင်းပြီး"
                        } else {
                            "Thermal load flushed • ${res.trimmedPackages} bg apps trimmed"
                        }
                    )
                }
            }
        }
    }

    fun runAllActiveDeepBoosters() {
        hardware.audioEnhancer.pulseHaptic(true)
        val lang = settings.value.tutorialLanguage
        viewModelScope.launch {
            val s = settings.value
            val allPkgs = _installedApps.value.map { it.packageName }
            val cleanRes = storageCleaner.runPreLaunchClean(
                protectedPackages = s.addedGamePackages,
                allKnownPackages = allPkgs,
                backgroundLimitIndex = 2,
                cacheLimitIndex = 2,
                stepDelayMs = 0L
            )
            cleanRes.afterSnapshot?.let { _storageRamHealth.value = it }

            val hogs = withContext(Dispatchers.Default) {
                hyperPerfEngine.inspectRamHogs(s.addedGamePackages)
            }
            var wifiHeld = _hyperPerfState.value.wifiLockActive
            var wifiLabel = _hyperPerfState.value.wifiLockModeLabel
            var bwReport = _hyperPerfState.value.bandwidthReport
            if (com.example.data.TurboPluginId.PING_BANDWIDTH_CLEANER.id in s.enabledPluginIds || s.bandwidthGuardEnabled) {
                val lockRes = hyperPerfEngine.setWifiLowLatencyLock(true)
                wifiHeld = lockRes.first
                wifiLabel = lockRes.second
                bwReport = hyperPerfEngine.sampleBandwidthGuard(true, s.addedGamePackages)
            }
            var shaderReport = _hyperPerfState.value.shaderReport
            if (com.example.data.TurboPluginId.AUTO_PREGAME_FLUSH.id in s.enabledPluginIds) {
                val pkg = s.selectedGamePackage ?: addedGames.value.firstOrNull()?.packageName
                shaderReport = withContext(Dispatchers.Default) {
                    hyperPerfEngine.runShaderPreWarmAndArtCheck(pkg)
                }
            }
            _hyperPerfState.value = _hyperPerfState.value.copy(
                ramHogs = hogs,
                ramHogsScanning = false,
                wifiLockActive = wifiHeld,
                wifiLockModeLabel = wifiLabel,
                bandwidthReport = bwReport,
                shaderReport = shaderReport
            )
            val refreshedTelemetry = withContext(Dispatchers.Default) {
                hardware.readHardwareTelemetry(
                    cpuMode = s.cpuMode,
                    lastPingMs = lastPingMs,
                    lastJitterMs = lastJitterMs,
                    actualFps = measuredFps,
                    frameTimeMs = measuredFrameMs
                )
            }
            _telemetry.value = refreshedTelemetry
            updateSettings { cur ->
                cur.copy(
                    totalBoostCount = cur.totalBoostCount + 1,
                    lastFreedMb = cleanRes.freedRamMb.coerceAtLeast(cur.lastFreedMb),
                    lastStorageFreedKb = cleanRes.freedStorageKb,
                    lastStorageCleanedAtMs = System.currentTimeMillis()
                )
            }
            hardware.audioEnhancer.playTacticalTone()
            showStatus(
                if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                    "Deep Boost ပြီးပါပြီ • RAM +${cleanRes.freedRamMb} MB • Cache ${cleanRes.freedStorageKb} KB • App ${cleanRes.trimmedApps} ခု"
                } else {
                    "Deep Boost Done • +${cleanRes.freedRamMb} MB RAM • ${cleanRes.freedStorageKb} KB • ${cleanRes.trimmedApps} apps"
                }
            )
        }
    }

    fun openSystemStorageCleaner() {
        unityAdsManager?.suppressForegroundAdTemporarily()
        val opened = hardware.openSystemStorageCleanup()
        if (!opened) {
            val lang = settings.value.tutorialLanguage
            showStatus(
                if (lang == com.example.data.TutorialLanguage.MYANMAR) {
                    "ဖုန်း Settings -> Storage ကို ဖွင့်ပြီး ရှင်းလင်းနိုင်ပါသည်"
                } else {
                    "Open Android Settings -> Storage to manage large app caches"
                }
            )
        }
    }

    internal fun evaluateThermalAutoFlushIfNeeded(
        tempCelsius: Float,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        val cur = settings.value
        if (com.example.data.TurboPluginId.THERMAL_BG_FLUSH.id !in cur.enabledPluginIds) return false
        if (tempCelsius < 40.5f) return false
        if ((nowMs - lastThermalFlushAtMs) < 45_000L) return false

        lastThermalFlushAtMs = nowMs
        viewModelScope.launch {
            val allPkgs = _installedApps.value.map { it.packageName }
            val res = hardware.performRealMemoryBoost(
                protectedPackages = cur.addedGamePackages,
                allKnownPackages = allPkgs,
                backgroundLimitIndex = 2,
                cacheLimitIndex = 1
            )
            _storageRamHealth.value = storageCleaner.inspectHealth()
            val msg = if (cur.tutorialLanguage == com.example.data.TutorialLanguage.MYANMAR) {
                "အပူ ${String.format(java.util.Locale.US, "%.1f", tempCelsius)}°C ကျော်၍ နောက်ကွယ် App ${res.trimmedPackages} ခု Auto ရှင်းလိုက်ပါပြီ"
            } else {
                "Thermal Auto-Flush (${String.format(java.util.Locale.US, "%.1f", tempCelsius)}°C) • Trimmed ${res.trimmedPackages} bg apps"
            }
            showStatus(msg)
        }
        return true
    }

    fun exportPluginSetupCode(): String {
        val code = com.example.data.PluginShareCodec.exportSetup(settings.value)
        val cm = getApplication<Application>().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        cm?.setPrimaryClip(android.content.ClipData.newPlainText("TurboX Setup Code", code))
        val msg = if (settings.value.tutorialLanguage == com.example.data.TutorialLanguage.MYANMAR) {
            "Setup Code ကို Copy ကူးပြီးပါပြီ"
        } else {
            "Setup Code copied to clipboard!"
        }
        showStatus(msg)
        return code
    }

    fun importPluginSetupCode(rawInput: String): Boolean {
        val imported = com.example.data.PluginShareCodec.importSetup(rawInput)
        if (imported == null) {
            val err = if (settings.value.tutorialLanguage == com.example.data.TutorialLanguage.MYANMAR) {
                "Setup Code မမှန်ကန်ပါ — ပြန်စစ်ပေးပါ"
            } else {
                "Invalid Setup Code — please check and try again"
            }
            showStatus(err)
            return false
        }
        hardware.audioEnhancer.pulseHaptic(true)
        updateSettings { s ->
            s.copy(
                enabledPluginIds = imported.enabledPlugins,
                cpuMode = imported.cpuMode ?: s.cpuMode,
                gamePanelStyle = imported.gamePanelStyle ?: s.gamePanelStyle,
                crosshairStyle = imported.crosshairStyle ?: s.crosshairStyle,
                eqPreset = imported.eqPreset ?: s.eqPreset,
                edgeMistouchGuard = imported.edgeMistouchGuard ?: s.edgeMistouchGuard,
                frameDropProtectionEnabled = imported.frameDropProtectionEnabled ?: s.frameDropProtectionEnabled
            )
        }
        val ok = if (settings.value.tutorialLanguage == com.example.data.TutorialLanguage.MYANMAR) {
            "Setup Code ကို ထည့်သွင်းပြီးပါပြီ!"
        } else {
            "Setup imported successfully!"
        }
        showStatus(ok)
        return true
    }
    // endregion

    // region Update 1.3 BIG UPDATE Actions
    private fun observeUpdate13Settings() {
        viewModelScope.launch {
            settings.collect { s ->
                _crosshairSlots.value = CrosshairSlotProfile.decodeList(s.v13CrosshairSlotsJson)
                _perGameAutoRules.value = PerGameAutoRule.decodeMap(s.v13PerGameAutoRulesJson)
                _perGameCustomMeta.value = PerGameCustomMeta.decodeList(s.v13PerGameCustomMetaJson)
                _matchReports.value = MatchSessionReport.decodeList(s.v13MatchReportsJson)
                _screenshotVault.value = ScreenshotVaultItem.decodeList(s.v13ScreenshotVaultJson)
                cachedLocalPlaySessions = LocalPlaySessionEntry.decodeList(s.profileWeeklyPlayJson)
                rebuildProfileStatsState(s)
            }
        }
    }

    private fun startTacticalTimersLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _tacticalTimers.value
                var anyRunning = false
                var completedLabel: String? = null
                val next = current.map { item ->
                    if (item.isRunning && item.remainingSeconds > 1) {
                        anyRunning = true
                        item.copy(remainingSeconds = item.remainingSeconds - 1)
                    } else if (item.isRunning && item.remainingSeconds <= 1) {
                        completedLabel = item.label
                        item.copy(remainingSeconds = 0, isRunning = false)
                    } else {
                        item
                    }
                }
                if (anyRunning || completedLabel != null) {
                    _tacticalTimers.value = next
                    completedLabel?.let { label ->
                        feedbackAndSoundboard.playSoundboardClip(
                            SoundboardCatalog.clips.last(),
                            hapticsEnabled = settings.value.v13HapticsEnabled
                        )
                        showStatus("$label Respawn READY!")
                    }
                }
            }
        }
    }

    fun playUiFeedback(strong: Boolean = false) {
        val s = settings.value
        feedbackAndSoundboard.playUiClick(
            soundEnabled = s.v13SoundPackEnabled,
            hapticsEnabled = s.v13HapticsEnabled,
            strong = strong
        )
    }

    fun updateAccentTheme(
        preset: Update13AccentPreset? = null,
        customHex: Long? = null,
        glassAlpha: Float? = null,
        glowIntensity: Float? = null
    ) {
        playUiFeedback(false)
        updateSettings { cur ->
            val resolvedPreset = preset ?: cur.v13AccentPreset
            cur.copy(
                v13AccentPreset = resolvedPreset,
                v13CustomAccentHex = customHex ?: cur.v13CustomAccentHex,
                v13CardGlassAlpha = (glassAlpha ?: cur.v13CardGlassAlpha).coerceIn(0.45f, 0.98f),
                v13GlowIntensity = (glowIntensity ?: cur.v13GlowIntensity).coerceIn(0f, 1.5f)
            )
        }
    }

    fun setHapticsAndSoundPack(haptics: Boolean? = null, soundPack: Boolean? = null) {
        updateSettings { cur ->
            cur.copy(
                v13HapticsEnabled = haptics ?: cur.v13HapticsEnabled,
                v13SoundPackEnabled = soundPack ?: cur.v13SoundPackEnabled
            )
        }
        playUiFeedback(false)
    }

    fun setUltraLiteUi(enabled: Boolean) {
        playUiFeedback(false)
        updateSettings { cur ->
            cur.copy(
                v13UltraLiteUi = enabled,
                lowRamOverlayMode = enabled || hardware.isLowRamDevice
            )
        }
        showStatus(if (enabled) "Ultra-Lite UI 1.3 Enabled (Lowest RAM)" else "Full Glass-Mecha UI Restored")
    }

    fun setGameLibraryLayout(mode: GameLibraryLayoutMode) {
        playUiFeedback(false)
        updateSettings { it.copy(v13GameLibraryLayout = mode) }
    }

    fun updateGameCustomMeta(packageName: String, nickname: String, accentColorHex: Long) {
        playUiFeedback(false)
        val updated = _perGameCustomMeta.value.toMutableMap()
        updated[packageName] = PerGameCustomMeta(
            packageName = packageName,
            customNickname = nickname.trim().take(22),
            accentColorHex = accentColorHex
        )
        _perGameCustomMeta.value = updated
        val encoded = PerGameCustomMeta.encodeMap(updated)
        updateSettings { it.copy(v13PerGameCustomMetaJson = encoded) }
        showStatus("Updated game card styling")
    }

    fun upsertPerGameAutoRule(rule: PerGameAutoRule) {
        playUiFeedback(false)
        val updated = _perGameAutoRules.value.toMutableMap()
        updated[rule.packageName] = rule
        _perGameAutoRules.value = updated
        val encoded = PerGameAutoRule.encodeMap(updated)
        updateSettings { it.copy(v13PerGameAutoRulesJson = encoded) }
        showStatus("Saved Auto-Launch rule")
    }

    fun deletePerGameAutoRule(packageName: String) {
        playUiFeedback(false)
        val updated = _perGameAutoRules.value.toMutableMap()
        updated.remove(packageName)
        _perGameAutoRules.value = updated
        val encoded = PerGameAutoRule.encodeMap(updated)
        updateSettings { it.copy(v13PerGameAutoRulesJson = encoded) }
        showStatus("Removed Auto-Launch rule")
    }

    fun generateMatchReportSnapshot(packageName: String? = null) {
        playUiFeedback(true)
        val s = settings.value
        val targetPkg = packageName ?: activeMatchPkg ?: s.selectedGamePackage ?: "com.turbo.session"
        val targetName = addedGames.value.find { it.packageName == targetPkg }?.appName
            ?: activeMatchName
            ?: "Turbo X Session"
        val durationSec = if (activeMatchStartMs > 0L) {
            ((System.currentTimeMillis() - activeMatchStartMs) / 1000L).toInt().coerceAtLeast(15)
        } else 180
        val report = Update13IntelligenceEngine.buildMatchReport(
            packageName = targetPkg,
            appName = targetName,
            durationSeconds = durationSec,
            history = _telemetryHistory.value,
            currentTelemetry = _telemetry.value,
            startBatteryPercent = activeMatchStartBattery
        )
        val updated = listOf(report) + _matchReports.value.take(23)
        _matchReports.value = updated
        val encoded = MatchSessionReport.encodeList(updated)
        updateSettings { it.copy(v13MatchReportsJson = encoded) }
        showStatus("Match Report Logged: ${report.avgFps} Avg FPS • ${report.frameStabilityScore}% Stability")
    }

    fun clearMatchReports() {
        playUiFeedback(false)
        _matchReports.value = emptyList()
        updateSettings { it.copy(v13MatchReportsJson = "") }
        showStatus("Match reports cleared")
    }

    fun setFloatingPillConfig(
        locked: Boolean? = null,
        opacity: Float? = null,
        miniPillEnabled: Boolean? = null
    ) {
        playUiFeedback(false)
        updateSettings { cur ->
            cur.copy(
                v13FloatingPillLocked = locked ?: cur.v13FloatingPillLocked,
                v13FloatingPillOpacity = (opacity ?: cur.v13FloatingPillOpacity).coerceIn(0.35f, 1f),
                v13MiniTelemetryPillEnabled = miniPillEnabled ?: cur.v13MiniTelemetryPillEnabled
            )
        }
    }

    fun saveCurrentCrosshairToSlot(slotIndex: Int, slotName: String? = null) {
        playUiFeedback(true)
        val s = settings.value
        val idx = slotIndex.coerceIn(0, 2)
        val currentSlots = _crosshairSlots.value.toMutableList()
        val existingName = currentSlots.find { it.slotIndex == idx }?.name ?: "Slot ${idx + 1}"
        val nextSlot = CrosshairSlotProfile(
            slotIndex = idx,
            name = slotName?.trim()?.take(14)?.ifBlank { existingName } ?: existingName,
            style = if (s.crosshairStyle == CrosshairStyle.NONE) CrosshairStyle.DYNAMIC_RECOIL else s.crosshairStyle,
            colorIndex = s.crosshairColorIndex,
            sizeDp = s.crosshairSizeDp,
            opacity = s.crosshairOpacity,
            offsetX = s.crosshairOffsetX,
            offsetY = s.crosshairOffsetY
        )
        val replaced = (0..2).map { i -> if (i == idx) nextSlot else currentSlots.getOrElse(i) { CrosshairSlotProfile.defaultSlots()[i] } }
        _crosshairSlots.value = replaced
        val encoded = CrosshairSlotProfile.encodeList(replaced)
        updateSettings { it.copy(v13CrosshairSlotsJson = encoded) }
        showStatus("Saved Crosshair Slot ${idx + 1}: ${nextSlot.name}")
    }

    fun applyCrosshairSlot(slotIndex: Int) {
        playUiFeedback(false)
        val idx = slotIndex.coerceIn(0, 2)
        val slot = _crosshairSlots.value.find { it.slotIndex == idx } ?: return
        updateSettings { cur ->
            cur.copy(
                crosshairStyle = slot.style,
                crosshairColorIndex = slot.colorIndex,
                crosshairSizeDp = slot.sizeDp,
                crosshairOpacity = slot.opacity,
                crosshairOffsetX = slot.offsetX,
                crosshairOffsetY = slot.offsetY
            )
        }
        showStatus("Applied Crosshair: ${slot.name}")
    }

    private fun appendScreenshotVaultEntry(
        uriOrPath: String,
        displayName: String,
        gameName: String,
        timestampMs: Long,
        tagNote: String = "Highlight"
    ) {
        val item = ScreenshotVaultItem(
            id = "shot_$timestampMs",
            uriOrPath = uriOrPath,
            displayName = displayName,
            gameName = gameName,
            tagNote = tagNote,
            timestampMs = timestampMs
        )
        val updated = listOf(item) + _screenshotVault.value.take(35)
        _screenshotVault.value = updated
        val encoded = ScreenshotVaultItem.encodeList(updated)
        updateSettings { it.copy(v13ScreenshotVaultJson = encoded) }
    }

    fun addImportedPhotoToVault(uri: Uri, label: String = "Imported Capture") {
        val now = System.currentTimeMillis()
        appendScreenshotVaultEntry(
            uriOrPath = uri.toString(),
            displayName = label,
            gameName = settings.value.selectedGamePackage?.let { pkg ->
                addedGames.value.find { it.packageName == pkg }?.appName
            } ?: "Match Vault",
            timestampMs = now,
            tagNote = "Clutch"
        )
        showStatus("Added photo to Match Vault")
    }

    fun updateScreenshotTag(id: String, tagNote: String) {
        val updated = _screenshotVault.value.map {
            if (it.id == id) it.copy(tagNote = tagNote.trim().take(24).ifBlank { "Highlight" }) else it
        }
        _screenshotVault.value = updated
        updateSettings { it.copy(v13ScreenshotVaultJson = ScreenshotVaultItem.encodeList(updated)) }
    }

    fun deleteScreenshotVaultItem(id: String) {
        playUiFeedback(false)
        val updated = _screenshotVault.value.filterNot { it.id == id }
        _screenshotVault.value = updated
        updateSettings { it.copy(v13ScreenshotVaultJson = ScreenshotVaultItem.encodeList(updated)) }
    }

    fun toggleTacticalTimer(id: String) {
        playUiFeedback(false)
        val next = _tacticalTimers.value.map { item ->
            if (item.id == id) {
                val resetRem = if (item.remainingSeconds <= 0) item.durationSeconds else item.remainingSeconds
                item.copy(remainingSeconds = resetRem, isRunning = !item.isRunning)
            } else {
                item
            }
        }
        _tacticalTimers.value = next
    }

    fun resetTacticalTimer(id: String) {
        playUiFeedback(false)
        val next = _tacticalTimers.value.map { item ->
            if (item.id == id) item.copy(remainingSeconds = item.durationSeconds, isRunning = false) else item
        }
        _tacticalTimers.value = next
    }

    fun setMobaBubbleVisible(visible: Boolean) {
        playUiFeedback(false)
        updateSettings { it.copy(v13MobaBubbleVisible = visible) }
    }

    fun playSoundboardClip(clipId: String) {
        val clip = SoundboardCatalog.clips.find { it.id == clipId } ?: SoundboardCatalog.clips.first()
        feedbackAndSoundboard.playSoundboardClip(
            clip = clip,
            hapticsEnabled = settings.value.v13HapticsEnabled
        )
        showStatus("SFX Played: ${clip.label}")
    }

    fun setAudioLatencyMode(mode: AudioRouteLatencyMode) {
        playUiFeedback(false)
        val s = settings.value
        val fxStatus = hardware.audioEnhancer.applyMultiBandProfile(
            enabled = s.effectSoundEnabled,
            preset = s.eqPreset,
            footstepsBoostDb = s.footstepsBoostDb,
            limiterEnabled = s.audioLimiterEnabled,
            latencyMode = mode
        )
        _audioFxStatus.value = fxStatus
        updateSettings { it.copy(v13AudioLatencyMode = mode) }
        showStatus("Audio Route: ${mode.label} (~${mode.targetOffsetMs}ms)")
    }

    fun exportFullBackupCode(): String {
        playUiFeedback(true)
        return TurboXFullBackupCodec.exportBackupCode(settings.value)
    }

    fun importFullBackupCode(rawCode: String): Boolean {
        val current = settings.value
        val payload = TurboXFullBackupCodec.applyBackupCode(current, rawCode) ?: run {
            showStatus("Invalid TX13 backup code")
            return false
        }
        viewModelScope.launch {
            repo.updateSettings { payload.settings }
        }
        playUiFeedback(true)
        showStatus("Full Turbo X 1.3 profile restored!")
        return true
    }
    // endregion

    // region Update 1.4 (No Root / No Shizuku) Studio Actions
    fun setDownscalePresetForGame(packageName: String, preset: DownscalePreset) {
        if (packageName.isBlank()) return
        playUiFeedback(false)
        updateSettings { current ->
            val map = Update14DownscaleEngine.decodeMap(current.v14DownscaleProfilesJson).toMutableMap()
            map[packageName] = preset
            current.copy(v14DownscaleProfilesJson = Update14DownscaleEngine.encodeMap(map))
        }
        showStatus("Downscale plan saved: ${preset.label} (Copy ADB command to apply)")
    }

    fun updateRecorderConfig(
        quality: RecorderQuality? = null,
        fps: RecorderFps? = null,
        bitrate: RecorderBitrate? = null
    ) {
        playUiFeedback(false)
        updateSettings { current ->
            current.copy(
                v14RecorderQuality = quality ?: current.v14RecorderQuality,
                v14RecorderFps = fps ?: current.v14RecorderFps,
                v14RecorderBitrate = bitrate ?: current.v14RecorderBitrate
            )
        }
    }

    fun startScreenRecording() {
        val s = settings.value
        playUiFeedback(true)
        ScreenRecorderState.requestStart(
            context = getApplication(),
            quality = s.v14RecorderQuality,
            fps = s.v14RecorderFps,
            bitrate = s.v14RecorderBitrate,
            codec = s.v14RecorderCodec,
            orientation = s.v14RecorderOrientation,
            countdown = s.v14RecorderCountdown,
            showFloatingPill = s.v14RecorderFloatingPill
        )
    }

    fun stopScreenRecording() {
        playUiFeedback(false)
        ScreenRecorderState.requestStop(getApplication())
    }

    fun toggleScreenRecording() {
        if (recorderState.value.isRecording || recorderState.value.countdownSeconds > 0) {
            stopScreenRecording()
        } else {
            startScreenRecording()
        }
    }

    fun updateRecorderCodec(codec: RecorderVideoCodec) {
        playUiFeedback(false)
        updateSettings { it.copy(v14RecorderCodec = codec) }
    }

    fun updateRecorderOrientation(orientation: RecorderOrientationLock) {
        playUiFeedback(false)
        updateSettings { it.copy(v14RecorderOrientation = orientation) }
    }

    fun updateRecorderCountdown(countdown: RecorderCountdown) {
        playUiFeedback(false)
        updateSettings { it.copy(v14RecorderCountdown = countdown) }
    }

    fun setRecorderFloatingPill(enabled: Boolean) {
        playUiFeedback(false)
        updateSettings { it.copy(v14RecorderFloatingPill = enabled) }
    }

    fun togglePauseResumeRecording() {
        playUiFeedback(false)
        ScreenRecorderState.requestTogglePause(getApplication())
    }

    fun addRecordingBookmark() {
        playUiFeedback(false)
        ScreenRecorderState.requestBookmark(getApplication())
    }

    fun refreshSavedRecordings() {
        val bookmarksMap = ScreenRecorderBookmarksCodec.decodeMap(settings.value.v14RecorderBookmarksJson)
        viewModelScope.launch(Dispatchers.IO) {
            _savedRecordings.value = recordingsRepo.loadRecordings(bookmarksMap)
        }
    }

    fun playSavedRecording(item: SavedRecordingItem) {
        val ctx = getApplication<Application>()
        if (runCatching { ctx.startActivity(recordingsRepo.createPlayIntent(item)) }.isFailure) {
            showStatus("No video player app found")
        }
    }

    fun shareSavedRecording(item: SavedRecordingItem) {
        val ctx = getApplication<Application>()
        val chooser = Intent.createChooser(recordingsRepo.createShareIntent(item), "Share Recording")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { ctx.startActivity(chooser) }.isFailure) {
            showStatus("Unable to share recording")
        }
    }

    fun renameSavedRecording(item: SavedRecordingItem, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val renamed = recordingsRepo.renameRecording(item, newName)
            if (renamed != null) {
                val updatedBookmarks = ScreenRecorderBookmarksCodec.renameKey(
                    settings.value.v14RecorderBookmarksJson,
                    item.displayName,
                    renamed
                )
                repo.updateSettings { it.copy(v14RecorderBookmarksJson = updatedBookmarks) }
                val map = ScreenRecorderBookmarksCodec.decodeMap(updatedBookmarks)
                _savedRecordings.value = recordingsRepo.loadRecordings(map)
                showStatus("Renamed to $renamed")
            } else {
                showStatus("Unable to rename recording")
            }
        }
    }

    fun deleteSavedRecording(item: SavedRecordingItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val deleted = recordingsRepo.deleteRecording(item)
            if (deleted) {
                val updatedBookmarks = ScreenRecorderBookmarksCodec.removeKey(
                    settings.value.v14RecorderBookmarksJson,
                    item.displayName
                )
                repo.updateSettings { it.copy(v14RecorderBookmarksJson = updatedBookmarks) }
                val map = ScreenRecorderBookmarksCodec.decodeMap(updatedBookmarks)
                _savedRecordings.value = recordingsRepo.loadRecordings(map)
                showStatus("Deleted ${item.displayName}")
            } else {
                showStatus("Unable to delete recording")
            }
        }
    }

    fun selectPrivateDnsPreset(preset: PrivateDnsPreset) {
        playUiFeedback(false)
        updateSettings { it.copy(v14PrivateDnsPreset = preset, preferredDnsServer = preset.ipDisplay) }
        showStatus("DNS preset: ${preset.label} (${preset.ipDisplay})")
    }

    fun startLivePingProbe() {
        if (livePingJob?.isActive == true) return
        val host = settings.value.v14PrivateDnsPreset.ipDisplay.ifBlank { "1.1.1.1" }
        _liveNetSnapshot.value = Update14NetworkAnalyzer.summarize(livePingSamples.toList(), isProbing = true)
        livePingJob = viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                val targetHost = settings.value.v14PrivateDnsPreset.ipDisplay.ifBlank { host }
                val startedNs = System.nanoTime()
                val rttMs: Int? = runCatching {
                    Socket().use { socket ->
                        socket.connect(InetSocketAddress(targetHost, 53), 1200)
                        ((System.nanoTime() - startedNs) / 1_000_000L).toInt().coerceIn(1, 1500)
                    }
                }.getOrNull() ?: runCatching {
                    val retryStart = System.nanoTime()
                    Socket().use { socket ->
                        socket.connect(InetSocketAddress("8.8.8.8", 53), 1200)
                        ((System.nanoTime() - retryStart) / 1_000_000L).toInt().coerceIn(1, 1500)
                    }
                }.getOrNull()

                synchronized(livePingSamples) {
                    livePingSamples.add(PingProbeSample(pingMs = rttMs, timestampMs = System.currentTimeMillis()))
                    while (livePingSamples.size > 24) {
                        livePingSamples.removeAt(0)
                    }
                    _liveNetSnapshot.value = Update14NetworkAnalyzer.summarize(
                        samples = livePingSamples.toList(),
                        isProbing = true
                    )
                }
                delay(1200L)
            }
        }
    }

    fun stopLivePingProbe() {
        livePingJob?.cancel()
        livePingJob = null
        synchronized(livePingSamples) {
            _liveNetSnapshot.value = Update14NetworkAnalyzer.summarize(
                samples = livePingSamples.toList(),
                isProbing = false
            )
        }
    }

    fun clearLivePingSamples() {
        synchronized(livePingSamples) {
            livePingSamples.clear()
        }
        _liveNetSnapshot.value = LiveNetworkMonitorSnapshot(isProbing = livePingJob?.isActive == true)
    }

    fun updateVisualFilter(
        preset: GameVisualFilterPreset? = null,
        warmth: Float? = null,
        dimmer: Float? = null,
        opacity: Float? = null
    ) {
        updateSettings { current ->
            val targetPreset = preset ?: current.v14VisualFilterPreset
            val applyDefaults = preset != null && preset != current.v14VisualFilterPreset
            current.copy(
                v14VisualFilterPreset = targetPreset,
                v14FilterWarmth = (warmth ?: if (applyDefaults) targetPreset.defaultWarmth else current.v14FilterWarmth).coerceIn(0f, 1f),
                v14FilterDimmer = (dimmer ?: if (applyDefaults) targetPreset.defaultDimmer else current.v14FilterDimmer).coerceIn(0f, 0.45f),
                v14FilterOpacity = (opacity ?: if (applyDefaults) targetPreset.defaultOpacity else current.v14FilterOpacity).coerceIn(0f, 0.55f)
            )
        }
    }

    fun cycleVisualFilter() {
        playUiFeedback(false)
        val next = settings.value.v14VisualFilterPreset.next()
        updateVisualFilter(preset = next)
        showStatus("Visual Filter: ${next.label}")
    }

    fun copyTextToClipboard(label: String, text: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        playUiFeedback(false)
        showStatus("Copied: $label")
    }

    fun openDeveloperOptions() {
        val ctx = getApplication<Application>()
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { ctx.startActivity(intent) }.isFailure) {
            showStatus("Enable Developer Options in Settings → About phone")
        }
    }

    fun openPrivateDnsSettings() {
        val ctx = getApplication<Application>()
        val intents = listOf(
            Intent("android.settings.NETWORK_OPERATOR_SETTINGS"),
            Intent(Settings.ACTION_WIRELESS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (i in intents) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { ctx.startActivity(i) }.isSuccess) return
        }
        showStatus("Open Settings → Network → Private DNS")
    }

    fun openRecordingsGallery() {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW).apply {
            type = "video/*"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { ctx.startActivity(intent) }.isFailure) {
            showStatus("Videos saved in Movies/TurboX")
        }
    }
    // endregion

    // region Performance Settings Suite (#1, #3, #4, #5, #6, #8, #10)
    fun setPerfAutoRestoreOnExit(enabled: Boolean) {
        updateSettings { it.copy(perfAutoRestoreOnExit = enabled) }
        showStatus(if (enabled) "Auto-Restore on game exit armed" else "Auto-Restore disabled")
    }

    fun setPerfThermalThresholdC(celsius: Int) {
        val clamped = celsius.coerceIn(39, 45)
        updateSettings { it.copy(perfThermalThresholdC = clamped) }
        showStatus("Thermal stepdown limit set to ${clamped}°C")
    }

    fun setPerfChargeDimPercent(percent: Int) {
        val clamped = percent.coerceIn(10, 30)
        updateSettings { it.copy(perfChargeDimPercent = clamped) }
        if (_perfSuiteState.value.chargeHeatDimActive) {
            _perfSuiteState.value = _perfSuiteState.value.copy(appliedChargeDimPercent = clamped)
        }
        showStatus("Charging heat brightness step-down: -${clamped}%")
    }

    fun setPerfPreLaunchPipelineEnabled(enabled: Boolean) {
        updateSettings { it.copy(perfPreLaunchPipelineEnabled = enabled) }
        showStatus(if (enabled) "Pre-Launch Booster Pipeline enabled" else "Pre-Launch Pipeline disabled")
    }

    fun setPerfKeepScreenAwake(enabled: Boolean) {
        updateSettings { it.copy(perfKeepScreenAwake = enabled) }
        if (!enabled) {
            _perfSuiteState.value = _perfSuiteState.value.copy(idleDimActive = false)
        }
        showStatus(if (enabled) "Screen kept awake during active use" else "System screen timeout restored")
    }

    fun setPerfIdleDimEnabled(enabled: Boolean) {
        updateSettings { it.copy(perfIdleDimEnabled = enabled) }
        if (!enabled) {
            _perfSuiteState.value = _perfSuiteState.value.copy(idleDimActive = false)
        }
    }

    fun setPerfIdleDimMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 5)
        updateSettings { it.copy(perfIdleDimMinutes = clamped) }
    }

    fun setPerfIdleDimActive(active: Boolean) {
        if (_perfSuiteState.value.idleDimActive != active) {
            _perfSuiteState.value = _perfSuiteState.value.copy(idleDimActive = active)
        }
    }

    fun runPreLaunchPipelineNow() {
        if (_perfSuiteState.value.pipelineRunning) return
        val s = settings.value
        viewModelScope.launch {
            val summary = runPreLaunchPipelineInternal(protectedPkg = s.selectedGamePackage, s = s)
            showStatus(summary)
        }
    }

    fun restorePreGameSnapshotNow() {
        val raw = settings.value.perfExitRestoreSnapshot
        val snap = PerformanceSuiteCodec.decodeSnapshot(raw)
        if (snap == null) {
            showStatus("No saved pre-game snapshot to restore")
            return
        }
        activeMatchPkg = null
        viewModelScope.launch(Dispatchers.IO) {
            hardware.setAutoBrightness(snap.autoBrightness)
            if (!snap.autoBrightness) {
                hardware.setBrightnessFraction(snap.brightnessFraction)
            }
            hardware.setVolumeFraction(snap.volumeFraction)
            hardware.setAutoRotate(snap.autoRotate)
            hardware.setDoNotDisturb(snap.dndWasEnabled)
            val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(snap.wifiLockWasEnabled)
            _hyperPerfState.value = _hyperPerfState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
            _perfSuiteState.value = _perfSuiteState.value.copy(
                wifiLockActive = held,
                wifiLockModeLabel = label,
                hasRestoreSnapshot = false,
                restoreSnapshotSummary = "No active snapshot yet",
                chargeHeatDimActive = false,
                appliedChargeDimPercent = 0,
                idleDimActive = false
            )
            repo.updateSettings {
                it.copy(
                    perfExitRestoreSnapshot = "",
                    wifiLowLatencyLockEnabled = snap.wifiLockWasEnabled,
                    perfKeepScreenAwake = snap.keepAwakeWasEnabled
                )
            }
            recordPerfSessionEvent(
                PerfEventCause.RESTORE,
                "Restored state from before ${snap.gameName}"
            )
            showStatus("Pre-game settings restored (${snap.gameName})")
        }
    }

    fun clearPerfSessionLog() {
        _perfSuiteState.value = _perfSuiteState.value.copy(sessionEvents = emptyList())
        updateSettings { it.copy(perfSessionLogJson = "") }
        showStatus("Performance session log cleared")
    }

    private fun recordPerfSessionEvent(cause: PerfEventCause, detail: String) {
        val ev = PerfSessionEvent(
            timestampMs = System.currentTimeMillis(),
            cause = cause,
            detail = detail
        )
        val updated = PerformanceSuiteCodec.appendSessionEvent(_perfSuiteState.value.sessionEvents, ev)
        _perfSuiteState.value = _perfSuiteState.value.copy(sessionEvents = updated)
        val encoded = PerformanceSuiteCodec.encodeSessionEvents(updated)
        viewModelScope.launch {
            repo.updateSettings { it.copy(perfSessionLogJson = encoded) }
        }
    }

    private suspend fun capturePreGameSnapshot(gameName: String, s: GameTurboSettings) {
        val snap = withContext(Dispatchers.IO) {
            PerfExitSnapshot(
                timestampMs = System.currentTimeMillis(),
                gameName = gameName,
                brightnessFraction = hardware.getBrightnessFraction(),
                autoBrightness = hardware.isAutoBrightnessEnabled(),
                volumeFraction = hardware.getVolumeFraction(),
                autoRotate = hardware.isAutoRotateEnabled(),
                wifiLockWasEnabled = s.wifiLowLatencyLockEnabled,
                keepAwakeWasEnabled = s.perfKeepScreenAwake,
                dndWasEnabled = s.dndMode
            )
        }
        val encoded = PerformanceSuiteCodec.encodeSnapshot(snap)
        repo.updateSettings { it.copy(perfExitRestoreSnapshot = encoded) }
        _perfSuiteState.value = _perfSuiteState.value.copy(
            hasRestoreSnapshot = true,
            restoreSnapshotSummary = snap.summary()
        )
    }

    private suspend fun runPreLaunchPipelineInternal(protectedPkg: String?, s: GameTurboSettings): String {
        _perfSuiteState.value = _perfSuiteState.value.copy(pipelineRunning = true)
        val protected = if (protectedPkg != null) s.addedGamePackages + protectedPkg else s.addedGamePackages
        val result = withContext(Dispatchers.IO) {
            hardware.performRealMemoryBoost(
                protectedPackages = protected,
                allKnownPackages = _installedApps.value.map { it.packageName },
                backgroundLimitIndex = s.backgroundLimitIndex.coerceAtLeast(1),
                cacheLimitIndex = s.cacheLimitIndex.coerceAtLeast(1)
            )
        }
        var wifiNote = ""
        if (s.wifiLowLatencyLockEnabled) {
            val (held, label) = hyperPerfEngine.setWifiLowLatencyLock(true)
            _hyperPerfState.value = _hyperPerfState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
            _perfSuiteState.value = _perfSuiteState.value.copy(wifiLockActive = held, wifiLockModeLabel = label)
            wifiNote = if (held) " • Wi-Fi Locked" else ""
        }
        val summary = "Trimmed ${result.trimmedPackages} apps • +${result.freedMb}MB RAM$wifiNote"
        _perfSuiteState.value = _perfSuiteState.value.copy(
            pipelineRunning = false,
            lastPipelineSummary = summary
        )
        repo.updateSettings { it.copy(perfLastPipelineSummary = summary) }
        recordPerfSessionEvent(PerfEventCause.BOOST, summary)
        return summary
    }

    private fun evaluatePerfSuiteGuards(
        s: GameTurboSettings,
        t: HardwareTelemetry,
        headroomSeconds: Float?
    ) {
        val nowMs = System.currentTimeMillis()
        // #4 Thermal Auto-Stepdown Guard
        val shouldStepdown = s.selfThrottleInGameEnabled && PerformanceSuiteCodec.shouldTriggerThermalStepdown(
            batteryTempCelsius = t.batteryTempCelsius,
            thresholdCelsius = s.perfThermalThresholdC,
            thermalHeadroomSeconds = headroomSeconds
        )
        if (shouldStepdown && !_perfSuiteState.value.thermalStepdownActive) {
            _perfSuiteState.value = _perfSuiteState.value.copy(thermalStepdownActive = true)
            if (!s.sustainedPerformanceMode) {
                updateSettings { it.copy(sustainedPerformanceMode = true) }
            }
            if ((nowMs - lastThermalLogMs) >= 60_000L) {
                lastThermalLogMs = nowMs
                recordPerfSessionEvent(
                    PerfEventCause.THERMAL,
                    "Stepdown at ${String.format(java.util.Locale.US, "%.1f", t.batteryTempCelsius)}°C (limit ${s.perfThermalThresholdC}°C)"
                )
            }
        } else if (!shouldStepdown &&
            _perfSuiteState.value.thermalStepdownActive &&
            t.batteryTempCelsius <= (s.perfThermalThresholdC - 2f)
        ) {
            _perfSuiteState.value = _perfSuiteState.value.copy(thermalStepdownActive = false)
        }

        // #5 Charging Heat Brightness Step-Down
        val wantChargeDim = s.chargeHeatBalancerEnabled &&
            t.isCharging &&
            t.batteryTempCelsius >= PERF_CHARGE_HEAT_TRIGGER_C
        if (wantChargeDim && !_perfSuiteState.value.chargeHeatDimActive) {
            _perfSuiteState.value = _perfSuiteState.value.copy(
                chargeHeatDimActive = true,
                appliedChargeDimPercent = s.perfChargeDimPercent
            )
            if ((nowMs - lastChargeDimLogMs) >= 60_000L) {
                lastChargeDimLogMs = nowMs
                recordPerfSessionEvent(
                    PerfEventCause.CHARGING,
                    "Dim -${s.perfChargeDimPercent}% at ${String.format(java.util.Locale.US, "%.1f", t.batteryTempCelsius)}°C on charge"
                )
            }
        } else if (_perfSuiteState.value.chargeHeatDimActive &&
            (!t.isCharging || !s.chargeHeatBalancerEnabled || t.batteryTempCelsius <= PERF_CHARGE_HEAT_RESET_C)
        ) {
            _perfSuiteState.value = _perfSuiteState.value.copy(
                chargeHeatDimActive = false,
                appliedChargeDimPercent = 0
            )
        }
    }
    // endregion

    // region User Profile & Weekly Screen Time Analytics
    private fun rebuildProfileStatsState(s: GameTurboSettings = settings.value) {
        _profileStats.value = UserProfileEngine.buildWeeklyProfileSnapshot(
            settings = s,
            addedGames = addedGames.value,
            matchReports = _matchReports.value,
            localPlaySessions = cachedLocalPlaySessions,
            usageAccessGranted = _permissions.value.usageStatsGranted,
            systemUsageRaw = cachedSystemUsageRaw,
            resolvedLabels = cachedUsageLabels
        )
    }

    private fun refreshProfileStatsInternal(
        s: GameTurboSettings = settings.value,
        usageGranted: Boolean = _permissions.value.usageStatsGranted
    ) {
        if (usageGranted) {
            val (sysRaw, labels) = UserProfileEngine.queryDeviceWeeklyGameStats(
                context = getApplication(),
                candidateGamePackages = s.addedGamePackages +
                    _matchReports.value.map { it.packageName } +
                    cachedLocalPlaySessions.map { it.packageName },
                allInstalledGames = _installedApps.value
            )
            cachedSystemUsageRaw = sysRaw
            cachedUsageLabels = labels
        } else {
            cachedSystemUsageRaw = null
        }
        rebuildProfileStatsState(s)
    }

    fun refreshProfileStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val perms = hardware.checkPermissions()
            _permissions.value = perms
            refreshProfileStatsInternal(settings.value, perms.usageStatsGranted)
        }
    }

    private fun recordReturnedGameSessionIfNeeded() {
        val pkg = activeMatchPkg ?: return
        val startMs = activeMatchStartMs
        if (startMs <= 0L) return
        val nowMs = System.currentTimeMillis()
        val elapsedSec = ((nowMs - startMs) / 1000L).toInt()
        if (elapsedSec < 5) return
        val resolvedName = activeMatchName
            ?: addedGames.value.find { it.packageName == pkg }?.appName
            ?: pkg
        // Clear start timestamp so returning to foreground doesn't double-count the same launch
        activeMatchStartMs = 0L
        val extraWholeMins = ((elapsedSec / 60) - 1).coerceAtLeast(0)
        val entry = LocalPlaySessionEntry(
            packageName = pkg,
            appName = resolvedName,
            timestampMs = nowMs,
            durationSeconds = elapsedSec
        )
        val updatedList = listOf(entry) + cachedLocalPlaySessions
        cachedLocalPlaySessions = updatedList
        val encoded = LocalPlaySessionEntry.encodeList(updatedList, nowMs)
        updateSettings { cur ->
            cur.copy(
                profileWeeklyPlayJson = encoded,
                totalUsageMinutes = cur.totalUsageMinutes + extraWholeMins
            )
        }
    }

    fun updateUserProfile(
        displayName: String,
        gamerTitle: String,
        dailyGoalMinutes: Int,
        avatarPreset: Int,
        avatarUri: String?
    ) {
        playUiFeedback(true)
        val cleanName = displayName.trim().take(36)
        val cleanTitle = gamerTitle.trim().take(32).ifBlank { "Tactical Striker" }
        val cleanGoal = dailyGoalMinutes.coerceIn(15, 720)
        val cleanPreset = avatarPreset.coerceIn(0, 5)
        updateSettings { cur ->
            cur.copy(
                profileDisplayName = cleanName,
                profileGamerTitle = cleanTitle,
                profileDailyGoalMinutes = cleanGoal,
                profileAvatarPreset = cleanPreset,
                profileAvatarUri = avatarUri
            )
        }
        showStatus("Gamer profile saved")
    }
    // endregion

    override fun onCleared() {
        super.onCleared()
        livePingJob?.cancel()
        livePingJob = null
        (getApplication<Application>() as? TurboGameApplication)?.unregisterMemoryTrimListener(memoryTrimCallback)
        PerformanceSessionService.onExternalStopRequested = null
        ScreenRecorderState.onRecordingSaved = null
        hyperPerfEngine.setWifiLowLatencyLock(false)
        extremeManager.resetSessionWithoutPersistedChanges()
        networkMonitor.unregister()
        hardware.performanceEngine.closeSession()
        hardware.audioEnhancer.releaseEffects()
    }
}
