package com.example

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.view.Choreographer
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CpuMode
import com.example.data.ScreenColorMode
import com.example.data.TutorialCatalog
import com.example.data.TutorialModalType
import com.example.service.GameOverlayService
import com.example.service.PerformanceSessionService
import com.example.ui.components.AfkDimmerOverlay
import com.example.ui.components.CrosshairOverlay
import com.example.ui.components.CyberWarpLaunchOverlay
import com.example.ui.components.EdgeMistouchGuardOverlay
import com.example.ui.components.FloatingHudGuideDialog
import com.example.ui.components.FloatingMobaTimerBubble
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.GameVisualFilterOverlay
import com.example.ui.components.LocalTurboTouchConfig
import com.example.ui.components.NetworkGateOverlay
import com.example.ui.components.OneTapBoosterDialog
import com.example.ui.components.OverlayCallbacks
import com.example.ui.components.ProToolkitStudioDialog
import com.example.ui.components.ProToolkitStudioTab
import com.example.ui.components.RewardedAdDialog
import com.example.ui.components.StarterMissionsDialog
import com.example.ui.components.StoragePressureCleanerDialog
import com.example.ui.components.SuperHighPerformanceWarningDialog
import com.example.ui.components.TurboCoinStoreDialog
import com.example.ui.components.TurboTouchConfig
import com.example.ui.components.TutorialCenterDialog
import com.example.ui.components.WelcomeOnboardingDialog
import com.example.ui.components.XSpaceTourDialog
import com.example.ui.components.cpuModeColor
import com.example.ui.screens.AddAppsScreen
import com.example.ui.screens.HyperPerformanceLabScreen
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.PerformanceActions
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.PluginsHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SuperHighPerformanceScreen
import com.example.ui.screens.TurboSplashScreen
import com.example.ui.screens.TurboXGamingPanel
import com.example.ui.screens.Update13CommandCenterScreen
import com.example.ui.screens.Update14StudioScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.XSpaceBlackHoleIntroScreen
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.GameTurboViewModel
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.firebase.CloudConfigStreamState
import com.example.firebase.CloudSyncUiState
import com.example.firebase.TurboCloudRepository
import com.example.firebase.TurboCloudSessionViewModel
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.currentFirebaseUserOrNull
import com.example.firebase.isFirebaseInitialized
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutGoogleAccount
import com.example.firebase.toCloudUserSummary
import com.example.ui.components.CloudMaintenanceOverlay
import com.example.ui.components.CloudUpdateDialog
import com.example.ui.screens.AccountOnboardingScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine

private const val ROUTE_LAUNCHER = "launcher"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_ADD_APPS = "add_apps"
private const val ROUTE_PERMISSIONS = "permissions"
private const val ROUTE_X_SPACE_INTRO = "x_space_intro"
private const val ROUTE_X_GAME_SPACE = "x_game_space"
private const val ROUTE_SUPER_PERF = PerformanceSessionService.ROUTE_SUPER_PERF
private const val ROUTE_HYPER_PERF_LAB = "hyper_perf_lab"
private const val ROUTE_PLUGINS = "plugins"
private const val ROUTE_UPDATE_13_HUB = "update_13_hub"
private const val ROUTE_UPDATE_14_STUDIO = "update_14_studio"
private const val ROUTE_USER_PROFILE = "user_profile"

class MainActivity : ComponentActivity() {

    private var pendingRoute: String? = null
    private var lastUserInteractionElapsedMs: Long = 0L

    override fun onUserInteraction() {
        super.onUserInteraction()
        lastUserInteractionElapsedMs = SystemClock.elapsedRealtime()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingRoute = intent?.getStringExtra(GameOverlayService.EXTRA_START_ROUTE)
        window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        WindowCompat.getInsetsController(window, window.decorView).systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (Build.VERSION.SDK_INT in Build.VERSION_CODES.P until Build.VERSION_CODES.R) {
            val lp = window.attributes
            if (lp.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                window.attributes = lp
            }
        }
        setContent {
            val viewModel: GameTurboViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
            val telemetryHistory by viewModel.telemetryHistory.collectAsStateWithLifecycle()
            val permissions by viewModel.permissions.collectAsStateWithLifecycle()
            val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
            val appsLoading by viewModel.appsLoading.collectAsStateWithLifecycle()
            val addedGames by viewModel.addedGames.collectAsStateWithLifecycle()
            val sessionHistory by viewModel.sessionHistory.collectAsStateWithLifecycle()
            val brightness by viewModel.brightnessFraction.collectAsStateWithLifecycle()
            val volume by viewModel.volumeFraction.collectAsStateWithLifecycle()
            val autoBrightness by viewModel.autoBrightness.collectAsStateWithLifecycle()
            val autoRotate by viewModel.autoRotate.collectAsStateWithLifecycle()
            val stopwatchRunning by viewModel.isStopwatchRunning.collectAsStateWithLifecycle()
            val stopwatchSeconds by viewModel.stopwatchSeconds.collectAsStateWithLifecycle()
            val isOverlayOpen by viewModel.isInAppOverlayOpen.collectAsStateWithLifecycle()
            val launchingGameName by viewModel.launchingGameName.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
            val isOverlayServiceRunning by viewModel.isOverlayServiceRunning.collectAsStateWithLifecycle()
            val remainingTurboSeconds by viewModel.remainingTurboSeconds.collectAsStateWithLifecycle()
            val adRewardCoins by viewModel.adRewardCoins.collectAsStateWithLifecycle()
            val dailyFreeCoins by viewModel.dailyFreeCoins.collectAsStateWithLifecycle()
            var showCoinStoreDialog by remember { mutableStateOf(false) }
            val adStep by viewModel.adStep.collectAsStateWithLifecycle()
            val rewardedAdReady by viewModel.rewardedAdReady.collectAsStateWithLifecycle()
            val rewardedAdLoading by viewModel.rewardedAdLoading.collectAsStateWithLifecycle()
            val rewardedAdError by viewModel.rewardedAdError.collectAsStateWithLifecycle()
            val rewardedCooldownSeconds by viewModel.rewardedCooldownSeconds.collectAsStateWithLifecycle()
            val performanceStatus by viewModel.performanceStatus.collectAsStateWithLifecycle()
            val overlayPerfState by viewModel.overlayPerfState.collectAsStateWithLifecycle()
            val securityAudit by viewModel.securityAudit.collectAsStateWithLifecycle()
            val showSplash by viewModel.showSplash.collectAsStateWithLifecycle()
            val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
            val isNetworkConnected by viewModel.isNetworkConnected.collectAsStateWithLifecycle()
            val oneTapState by viewModel.oneTapBooster.collectAsStateWithLifecycle()
            val extremeUiState by viewModel.extremeUiState.collectAsStateWithLifecycle()
            val showSuperPerfWarning by viewModel.showSuperPerfWarningDialog.collectAsStateWithLifecycle()
            val storageHealth by viewModel.storageRamHealth.collectAsStateWithLifecycle()
            val storageCleanState by viewModel.storageCleanState.collectAsStateWithLifecycle()
            val audioFxStatus by viewModel.audioFxStatus.collectAsStateWithLifecycle()
            val thermalPrediction by viewModel.thermalPrediction.collectAsStateWithLifecycle()
            val chargingGuard by viewModel.chargingGuard.collectAsStateWithLifecycle()
            val networkRadar by viewModel.networkRadar.collectAsStateWithLifecycle()
            val matchReports by viewModel.matchReports.collectAsStateWithLifecycle()
            val screenshotVault by viewModel.screenshotVault.collectAsStateWithLifecycle()
            val tacticalTimers by viewModel.tacticalTimers.collectAsStateWithLifecycle()
            val crosshairSlots by viewModel.crosshairSlots.collectAsStateWithLifecycle()
            val perGameAutoRules by viewModel.perGameAutoRules.collectAsStateWithLifecycle()
            val perGameCustomMeta by viewModel.perGameCustomMeta.collectAsStateWithLifecycle()
            val recorderState by viewModel.recorderState.collectAsStateWithLifecycle()
            val savedRecordings by viewModel.savedRecordings.collectAsStateWithLifecycle()
            val liveNetSnapshot by viewModel.liveNetSnapshot.collectAsStateWithLifecycle()
            val perfSuiteState by viewModel.perfSuiteState.collectAsStateWithLifecycle()
            val profileStats by viewModel.profileStats.collectAsStateWithLifecycle()
            val activeTutorialModal by viewModel.activeTutorialModal.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            var isResumed by remember {
                mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
            }
            val cloudScope = rememberCoroutineScope()
            val credentialManager = remember { CredentialManager.create(this@MainActivity) }
            val firebaseAvailable = remember { isFirebaseInitialized(this@MainActivity) }
            var currentFirebaseUser by remember {
                mutableStateOf(currentFirebaseUserOrNull(this@MainActivity))
            }
            var cloudAuthBusy by remember { mutableStateOf(false) }
            var cloudAuthError by remember { mutableStateOf<String?>(null) }
            var cloudSignInPromptDismissed by remember { mutableStateOf(false) }
            var cloudAutoAttempted by remember { mutableStateOf(false) }

            DisposableEffect(firebaseAvailable) {
                if (!firebaseAvailable) {
                    onDispose { }
                } else {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentFirebaseUser = auth.currentUser
                    }
                    Firebase.auth.addAuthStateListener(listener)
                    onDispose {
                        Firebase.auth.removeAuthStateListener(listener)
                    }
                }
            }

            LaunchedEffect(firebaseAvailable, showSplash, isNetworkConnected, isResumed) {
                if (!firebaseAvailable || cloudAutoAttempted || showSplash || !isNetworkConnected || !isResumed) {
                    return@LaunchedEffect
                }
                cloudAutoAttempted = true
                if (currentFirebaseUser == null) {
                    attemptAutoSignIn(
                        context = this@MainActivity,
                        credentialManager = credentialManager,
                        onAuthSuccess = { user -> currentFirebaseUser = user },
                        onUnauthenticated = { },
                        scope = cloudScope
                    )
                }
            }

            val signedInUid = currentFirebaseUser?.uid?.takeIf { it.isNotBlank() }
            var activeCloudState by remember {
                mutableStateOf(
                    CloudSyncUiState(
                        firebaseAvailable = firebaseAvailable
                    )
                )
            }
            var activeCloudSignOut by remember { mutableStateOf<() -> Unit>({}) }
            var activeCloudSyncNow by remember { mutableStateOf<() -> Unit>({}) }
            var activeCloudRedeemCode by remember { mutableStateOf<(String) -> Unit>({}) }
            var activeCloudSubmitBugReport by remember {
                mutableStateOf<(com.example.firebase.BugReportCategory, com.example.firebase.BugReportSeverity, String, String, Boolean) -> Unit>({ _, _, _, _, _ -> })
            }
            var activeDismissAnnouncement by remember { mutableStateOf<(Long) -> Unit>({}) }
            var activeDismissUpdate by remember { mutableStateOf<(Long) -> Unit>({}) }

            if (firebaseAvailable && signedInUid != null && currentFirebaseUser != null) {
                key(signedInUid) {
                    val summary = remember(currentFirebaseUser) {
                        currentFirebaseUser!!.toCloudUserSummary()
                    }
                    val cloudSessionVm: TurboCloudSessionViewModel = viewModel(
                        key = signedInUid,
                        factory = viewModelFactory {
                            initializer {
                                val db = FirebaseFirestore.getInstance(
                                    applicationContext.getString(R.string.firestore_database_id)
                                )
                                TurboCloudSessionViewModel(
                                    repository = TurboCloudRepository(db),
                                    user = summary
                                )
                            }
                        }
                    )
                    val sessionMeta by cloudSessionVm.sessionMeta.collectAsStateWithLifecycle()
                    val configStream by cloudSessionVm.configState.collectAsStateWithLifecycle()
                    val latestTelemetry by rememberUpdatedState(telemetry)

                    LaunchedEffect(summary.uid) {
                        viewModel.grantGoogleSignInBonusIfEligible(summary.uid)
                    }

                    LaunchedEffect(cloudSessionVm) {
                        cloudSessionVm.startGrantObserver(
                            onGrantClaimed = { minutes, reason ->
                                viewModel.grantAdminBonusTurboTime(minutes, reason)
                            },
                            onCoinsClaimed = { coins, reason ->
                                viewModel.grantBonusCoins(coins, reason)
                            }
                        )
                        cloudSessionVm.startBugReportsObserver()
                        cloudSessionVm.startVipObserver { status ->
                            viewModel.applyRemoteVipStatus(status)
                        }
                    }

                    LaunchedEffect(cloudSessionVm, isNetworkConnected, isResumed) {
                        if (isNetworkConnected && isResumed) {
                            cloudSessionVm.syncDeviceProfile(
                                telemetry = latestTelemetry,
                                totalGamesAdded = settings.addedGamePackages.size,
                                force = false
                            )
                        }
                    }

                    val resolvedConfig = (configStream as? CloudConfigStreamState.Success)?.config
                    val streamError = (configStream as? CloudConfigStreamState.Error)?.message

                    LaunchedEffect(resolvedConfig) {
                        if (resolvedConfig != null) {
                            viewModel.applyRemoteRewardTuning(
                                adRewardMinutes = resolvedConfig.effectiveAdRewardMinutes(),
                                proUnlockHours = resolvedConfig.effectiveProUnlockHours(),
                                eventLabel = resolvedConfig.effectiveRewardEventLabel()
                            )
                            viewModel.applyRemoteCoinTuning(
                                adCoins = resolvedConfig.effectiveAdRewardCoins(),
                                dailyCoins = resolvedConfig.effectiveDailyFreeCoins()
                            )
                            viewModel.applyRemoteCoinStoreEvent(
                                flashSaleBonusPercent = resolvedConfig.effectiveCoinFlashSaleBonusPercent(),
                                flashSaleEndMs = resolvedConfig.effectiveCoinFlashSaleEndMs(),
                                flashSaleLabel = resolvedConfig.effectiveCoinFlashSaleLabel(),
                                firstPurchaseBonusEnabled = resolvedConfig.effectiveFirstPurchaseBonusEnabled()
                            )
                        }
                    }

                    val combinedCloudState = sessionMeta.copy(
                        firebaseAvailable = true,
                        user = summary,
                        authBusy = cloudAuthBusy,
                        config = resolvedConfig,
                        errorMessage = cloudAuthError ?: sessionMeta.errorMessage ?: streamError,
                        dismissedSignInPrompt = cloudSignInPromptDismissed
                    )

                    SideEffect {
                        activeCloudState = combinedCloudState
                        activeCloudSyncNow = {
                            cloudSessionVm.syncDeviceProfile(
                                telemetry = latestTelemetry,
                                totalGamesAdded = settings.addedGamePackages.size,
                                force = true
                            )
                        }
                        activeCloudRedeemCode = { rawCode ->
                            cloudSessionVm.redeemGiftCode(rawCode) { redeemed ->
                                when (redeemed.grantType) {
                                    com.example.firebase.RedeemGrantType.TURBO_COINS -> {
                                        if (redeemed.coins > 0L) {
                                            viewModel.grantRedeemedCoinPack(
                                                code = redeemed.code,
                                                baseCoins = redeemed.coins.toInt(),
                                                uid = summary.uid
                                            )
                                        }
                                    }
                                    com.example.firebase.RedeemGrantType.VIP_DAYS -> {
                                        if (redeemed.minutes > 0L) {
                                            viewModel.grantAdminBonusTurboTime(
                                                minutes = redeemed.minutes,
                                                reason = "Code ${redeemed.code}"
                                            )
                                        }
                                        viewModel.showStatus("VIP No-Ads Pass activated (${redeemed.vipDays}d)!")
                                    }
                                    com.example.firebase.RedeemGrantType.TURBO_MINUTES -> {
                                        if (redeemed.minutes > 0L) {
                                            viewModel.grantAdminBonusTurboTime(
                                                minutes = redeemed.minutes,
                                                reason = "Code ${redeemed.code}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        activeCloudSubmitBugReport = { category, severity, title, desc, attachLog ->
                            cloudSessionVm.submitBugReport(
                                category = category,
                                severity = severity,
                                title = title,
                                description = desc,
                                telemetry = latestTelemetry,
                                attachErrorLog = attachLog
                            )
                        }
                        activeDismissAnnouncement = { version ->
                            cloudSessionVm.dismissAnnouncement(version)
                        }
                        activeDismissUpdate = { versionCode ->
                            cloudSessionVm.dismissUpdate(versionCode)
                        }
                        activeCloudSignOut = {
                            cloudAuthBusy = true
                            cloudAuthError = null
                            signOutGoogleAccount(
                                credentialManager = credentialManager,
                                scope = cloudScope,
                                onBeforeSignOut = { cloudSessionVm.cancelActiveListeners() },
                                onSignOutComplete = {
                                    cloudAuthBusy = false
                                    currentFirebaseUser = null
                                    viewModel.applyRemoteVipStatus(com.example.firebase.VipStatus())
                                }
                            )
                        }
                    }
                }
            } else {
                SideEffect {
                    activeCloudState = CloudSyncUiState(
                        firebaseAvailable = firebaseAvailable,
                        user = null,
                        authBusy = cloudAuthBusy,
                        errorMessage = cloudAuthError,
                        dismissedSignInPrompt = cloudSignInPromptDismissed
                    )
                    activeCloudSyncNow = {}
                    activeCloudRedeemCode = {}
                    activeCloudSubmitBugReport = { _, _, _, _, _ -> }
                    activeCloudSignOut = {}
                    activeDismissAnnouncement = {}
                    activeDismissUpdate = {}
                }
            }

            val triggerCloudSignIn: () -> Unit = {
                cloudAuthBusy = true
                cloudAuthError = null
                onGoogleSignInClicked(
                    context = this@MainActivity,
                    credentialManager = credentialManager,
                    onAuthSuccess = { user ->
                        cloudAuthBusy = false
                        cloudAuthError = null
                        currentFirebaseUser = user
                        viewModel.showStatus("Google account connected for Cloud Sync")
                    },
                    onAuthError = { msg ->
                        cloudAuthBusy = false
                        cloudAuthError = msg
                        viewModel.showStatus("Cloud sign-in failed: $msg")
                    },
                    scope = cloudScope,
                    onAuthCancelled = {
                        cloudAuthBusy = false
                    }
                )
            }

            var activeProStudioTab by remember { mutableStateOf<ProToolkitStudioTab?>(null) }
            var autoWelcomeShownThisSession by remember { mutableStateOf(false) }
            var autoSpotlightShownThisSession by remember { mutableStateOf(false) }
            var lastOrientationChangeElapsedMs by remember { mutableLongStateOf(0L) }
            var lastSystemBarsChangeElapsedMs by remember { mutableLongStateOf(0L) }
            var splashSettledElapsedMs by remember { mutableLongStateOf(0L) }

            val isRobolectricEnv = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
            val isSplashVisibleState = rememberUpdatedState(showSplash && pendingRoute == null)
            DisposableEffect(lifecycleOwner) {
                var choreographerActive = false
                val frameCallback = object : Choreographer.FrameCallback {
                    override fun doFrame(frameTimeNanos: Long) {
                        if (!choreographerActive) return
                        val lastTransitionMs = maxOf(
                            lastOrientationChangeElapsedMs,
                            lastSystemBarsChangeElapsedMs,
                            splashSettledElapsedMs
                        )
                        val settling = isSplashVisibleState.value ||
                            (lastTransitionMs > 0L && (SystemClock.elapsedRealtime() - lastTransitionMs) < 1_400L)
                        if (!settling) {
                            viewModel.onChoreographerFrame(frameTimeNanos)
                        }
                        Choreographer.getInstance().postFrameCallback(this)
                    }
                }
                fun startChoreographer() {
                    if (!isRobolectricEnv && !choreographerActive) {
                        choreographerActive = true
                        Choreographer.getInstance().postFrameCallback(frameCallback)
                    }
                }
                fun stopChoreographer() {
                    choreographerActive = false
                    if (!isRobolectricEnv) {
                        Choreographer.getInstance().removeFrameCallback(frameCallback)
                    }
                }
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> {
                            viewModel.setUiActive(true)
                        }
                        Lifecycle.Event.ON_RESUME -> {
                            isResumed = true
                            startChoreographer()
                            viewModel.refreshNetworkConnectionAsync()
                            viewModel.refreshPermissionsAndHardware()
                            viewModel.checkForegroundGameAutoLaunch()
                        }
                        Lifecycle.Event.ON_PAUSE -> {
                            isResumed = false
                            stopChoreographer()
                        }
                        Lifecycle.Event.ON_STOP -> {
                            isResumed = false
                            viewModel.setUiActive(false)
                            stopChoreographer()
                        }
                        else -> Unit
                    }
                }
                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    viewModel.setUiActive(true)
                }
                isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                if (isResumed) {
                    startChoreographer()
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    stopChoreographer()
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(showSplash, pendingRoute) {
                if (!showSplash || pendingRoute != null) {
                    if (splashSettledElapsedMs == 0L) {
                        splashSettledElapsedMs = SystemClock.elapsedRealtime()
                    }
                } else {
                    splashSettledElapsedMs = 0L
                }
            }

            val maxSupportedHz = remember(telemetry.supportedRefreshRates) {
                telemetry.supportedRefreshRates.maxOrNull() ?: 60
            }

            val rateOverrideRequested = settings.cpuMode == CpuMode.MAX_PERFORMANCE ||
                settings.highPerfFpsControl ||
                settings.systemRefreshLockEnabled ||
                settings.frameRateTarget > 60 ||
                settings.fpsGameTarget > 60 ||
                settings.displayResolutionOpt
            val effectiveMaxSupportedHzKey = if (rateOverrideRequested) maxSupportedHz else 60

            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route

            LaunchedEffect(
                settings.rotationLock,
                currentRoute,
                isOverlayOpen,
                isResumed,
                prefsLoaded,
                showSplash,
                pendingRoute
            ) {
                if (!isResumed || !prefsLoaded || (showSplash && pendingRoute == null)) return@LaunchedEffect
                val isXSpaceRoute = isOverlayOpen ||
                    currentRoute == ROUTE_X_SPACE_INTRO ||
                    currentRoute == ROUTE_X_GAME_SPACE
                val targetOrientation = when {
                    isXSpaceRoute -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    settings.rotationLock -> ActivityInfo.SCREEN_ORIENTATION_LOCKED
                    else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
                if (requestedOrientation != targetOrientation) {
                    if (!isXSpaceRoute) {
                        delay(180L)
                        withFrameNanos { }
                        if (!isRobolectricEnv) {
                            awaitMainLooperIdle()
                        }
                    }
                    if (isFinishing || isDestroyed || !isResumed || !window.decorView.isAttachedToWindow) return@LaunchedEffect
                    if (requestedOrientation != targetOrientation) {
                        lastOrientationChangeElapsedMs = SystemClock.elapsedRealtime()
                        requestedOrientation = targetOrientation
                    }
                }
            }

            var systemBarsHidden by remember { mutableStateOf(false) }
            LaunchedEffect(
                isResumed,
                prefsLoaded,
                showSplash,
                pendingRoute,
                settings.screenScalingWide,
                currentRoute,
                isOverlayOpen,
                lastOrientationChangeElapsedMs
            ) {
                if (!isResumed || !prefsLoaded || (showSplash && pendingRoute == null)) return@LaunchedEffect
                val isXSpaceImmersive = currentRoute == ROUTE_X_SPACE_INTRO || currentRoute == ROUTE_X_GAME_SPACE || isOverlayOpen
                val shouldHide = settings.screenScalingWide || isXSpaceImmersive
                if (shouldHide != systemBarsHidden) {
                    val now = SystemClock.elapsedRealtime()
                    val orientationWait = if (lastOrientationChangeElapsedMs > 0L) {
                        (1_200L - (now - lastOrientationChangeElapsedMs)).coerceAtLeast(0L)
                    } else 0L
                    val splashWait = if (splashSettledElapsedMs > 0L) {
                        (1_100L - (now - splashSettledElapsedMs)).coerceAtLeast(0L)
                    } else 0L
                    val settleWaitMs = maxOf(260L, orientationWait, splashWait)
                    delay(settleWaitMs)
                    withFrameNanos { }
                    if (!isRobolectricEnv) {
                        awaitMainLooperIdle()
                    }
                    if (isFinishing || isDestroyed || !isResumed || !window.decorView.isAttachedToWindow) return@LaunchedEffect
                    lastSystemBarsChangeElapsedMs = SystemClock.elapsedRealtime()
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    if (shouldHide) {
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                    systemBarsHidden = shouldHide
                }
            }

            // Apply real Window refresh rate, ADPF hint, unbuffered touch & GPU pipeline strictly AFTER window syncs settle
            LaunchedEffect(
                isResumed,
                prefsLoaded,
                showSplash,
                pendingRoute,
                currentRoute,
                isOverlayOpen,
                lastOrientationChangeElapsedMs,
                lastSystemBarsChangeElapsedMs,
                settings.frameRateTarget,
                settings.fpsGameTarget,
                settings.highPerfFpsControl,
                settings.cpuMode,
                settings.increaseCpuPerformance,
                settings.increaseGpuPerformance,
                settings.forceGpuOpenGl,
                settings.enableSkiaVulkan,
                settings.enhanceTouchSensitivity,
                settings.reduceTouchLatency,
                settings.scrollingSensitivity,
                settings.slidingFrictionIndex,
                settings.optimizeFramePacing,
                settings.enableAdpfHints,
                settings.disablePowerSavingInGame,
                settings.smartBackgroundControl,
                settings.displayResolutionOpt,
                settings.preferredDisplayModeId,
                settings.sustainedPerformanceMode,
                settings.autoPerformanceOptimization,
                settings.overlaySurfaceVoteEnabled,
                settings.adpfContinuousGuardEnabled,
                settings.systemRefreshLockEnabled,
                settings.systemRefreshTargetHz,
                effectiveMaxSupportedHzKey
            ) {
                if (!isResumed || !prefsLoaded || (showSplash && pendingRoute == null)) return@LaunchedEffect
                val now = SystemClock.elapsedRealtime()
                val lastWindowTransitionMs = maxOf(
                    lastOrientationChangeElapsedMs,
                    lastSystemBarsChangeElapsedMs,
                    splashSettledElapsedMs
                )
                val transitionWait = if (lastWindowTransitionMs > 0L) {
                    (1_400L - (now - lastWindowTransitionMs)).coerceAtLeast(0L)
                } else 0L
                val splashWait = if (splashSettledElapsedMs > 0L) {
                    (1_400L - (now - splashSettledElapsedMs)).coerceAtLeast(0L)
                } else 0L
                val settleDelayMs = maxOf(600L, transitionWait, splashWait)
                delay(settleDelayMs)
                withFrameNanos { }
                if (!isRobolectricEnv) {
                    awaitMainLooperIdle()
                }
                if (isFinishing || isDestroyed || !isResumed || !window.decorView.isAttachedToWindow) return@LaunchedEffect
                viewModel.syncWindowPerformance(this@MainActivity)
                val rawVoteTarget = if (settings.systemRefreshLockEnabled) {
                    maxOf(settings.frameRateTarget, settings.fpsGameTarget, settings.systemRefreshTargetHz)
                } else {
                    maxOf(settings.frameRateTarget, settings.fpsGameTarget)
                }
                val voteTarget = if (maxSupportedHz > 60) rawVoteTarget.coerceAtMost(maxSupportedHz) else 60
                if (!isFinishing && !isDestroyed && window.decorView.isAttachedToWindow) {
                    viewModel.hardware.performanceEngine.applyViewFrameRateVote(
                        view = window.decorView,
                        targetHz = voteTarget,
                        enabled = settings.overlaySurfaceVoteEnabled
                    )
                }
            }
            LaunchedEffect(
                settings.perfKeepScreenAwake,
                isResumed,
                prefsLoaded,
                showSplash,
                pendingRoute,
                lastOrientationChangeElapsedMs,
                lastSystemBarsChangeElapsedMs
            ) {
                if (!isResumed || !prefsLoaded || (showSplash && pendingRoute == null)) return@LaunchedEffect
                val hasFlag = (window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
                if (settings.perfKeepScreenAwake == hasFlag) return@LaunchedEffect
                val now = SystemClock.elapsedRealtime()
                val orientationWait = if (lastOrientationChangeElapsedMs > 0L) {
                    (850L - (now - lastOrientationChangeElapsedMs)).coerceAtLeast(0L)
                } else 0L
                val systemBarsWait = if (lastSystemBarsChangeElapsedMs > 0L) {
                    (850L - (now - lastSystemBarsChangeElapsedMs)).coerceAtLeast(0L)
                } else 0L
                val splashWait = if (splashSettledElapsedMs > 0L) {
                    (850L - (now - splashSettledElapsedMs)).coerceAtLeast(0L)
                } else 0L
                delay(maxOf(200L, orientationWait, systemBarsWait, splashWait))
                withFrameNanos { }
                if (!isRobolectricEnv) {
                    awaitMainLooperIdle()
                }
                if (isFinishing || isDestroyed || !isResumed || !window.decorView.isAttachedToWindow) return@LaunchedEffect
                val currentHasFlag = (window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
                if (settings.perfKeepScreenAwake && !currentHasFlag) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else if (!settings.perfKeepScreenAwake && currentHasFlag) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            LaunchedEffect(isResumed, settings.perfKeepScreenAwake, settings.perfIdleDimEnabled, settings.perfIdleDimMinutes) {
                if (!isResumed || !settings.perfKeepScreenAwake || !settings.perfIdleDimEnabled) {
                    viewModel.setPerfIdleDimActive(false)
                    return@LaunchedEffect
                }
                if (lastUserInteractionElapsedMs == 0L) {
                    lastUserInteractionElapsedMs = SystemClock.elapsedRealtime()
                }
                val timeoutMs = settings.perfIdleDimMinutes.coerceIn(1, 5) * 60_000L
                while (true) {
                    val idleMs = SystemClock.elapsedRealtime() - lastUserInteractionElapsedMs
                    viewModel.setPerfIdleDimActive(idleMs >= timeoutMs)
                    delay(if (idleMs >= timeoutMs) 1_000L else 5_000L)
                }
            }
            var hadBrightnessOverride by remember { mutableStateOf(false) }
            LaunchedEffect(
                settings.lockBrightness,
                brightness,
                perfSuiteState.idleDimActive,
                perfSuiteState.chargeHeatDimActive,
                perfSuiteState.appliedChargeDimPercent,
                isResumed,
                prefsLoaded,
                showSplash,
                pendingRoute,
                lastOrientationChangeElapsedMs,
                lastSystemBarsChangeElapsedMs
            ) {
                if (!isResumed || !prefsLoaded || (showSplash && pendingRoute == null)) return@LaunchedEffect
                val targetBrightness = when {
                    perfSuiteState.idleDimActive -> 0.08f
                    perfSuiteState.chargeHeatDimActive -> com.example.data.PerformanceSuiteCodec.computeSteppedBrightness(
                        baseBrightness = brightness,
                        dimPercent = perfSuiteState.appliedChargeDimPercent
                    )
                    settings.lockBrightness -> brightness
                    else -> null
                }
                if (targetBrightness == null && !hadBrightnessOverride) return@LaunchedEffect
                val now = SystemClock.elapsedRealtime()
                val orientationWait = if (lastOrientationChangeElapsedMs > 0L) {
                    (850L - (now - lastOrientationChangeElapsedMs)).coerceAtLeast(0L)
                } else 0L
                val systemBarsWait = if (lastSystemBarsChangeElapsedMs > 0L) {
                    (850L - (now - lastSystemBarsChangeElapsedMs)).coerceAtLeast(0L)
                } else 0L
                val splashWait = if (splashSettledElapsedMs > 0L) {
                    (850L - (now - splashSettledElapsedMs)).coerceAtLeast(0L)
                } else 0L
                delay(maxOf(200L, orientationWait, systemBarsWait, splashWait))
                withFrameNanos { }
                if (!isRobolectricEnv) {
                    awaitMainLooperIdle()
                }
                if (isFinishing || isDestroyed || !isResumed || !window.decorView.isAttachedToWindow) return@LaunchedEffect
                if (targetBrightness != null) {
                    val lp = window.attributes
                    if (abs(lp.screenBrightness - targetBrightness) > 0.001f) {
                        lp.screenBrightness = targetBrightness
                        window.attributes = lp
                    }
                    hadBrightnessOverride = true
                } else if (hadBrightnessOverride) {
                    val lp = window.attributes
                    if (abs(lp.screenBrightness - WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) > 0.001f) {
                        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                        window.attributes = lp
                    }
                    hadBrightnessOverride = false
                }
            }
            val touchConfig = remember(performanceStatus) {
                TurboTouchConfig(
                    scrollMultiplier = performanceStatus.scrollMultiplier,
                    frictionFactor = performanceStatus.frictionFactor,
                    unbufferedTouch = performanceStatus.unbufferedTouchActive
                )
            }

            CompositionLocalProvider(LocalTurboTouchConfig provides touchConfig) {
                TurboGameXTheme(
                    wallpaperTheme = settings.wallpaperTheme,
                    v13AccentPreset = settings.v13AccentPreset,
                    customAccentHex = settings.v13CustomAccentHex,
                    glassAlpha = settings.v13CardGlassAlpha,
                    glowIntensity = settings.v13GlowIntensity
                ) {

                            LaunchedEffect(pendingRoute) {
                                val target = pendingRoute
                                if (target != null && target != ROUTE_LAUNCHER) {
                                    viewModel.markSplashComplete()
                                    navController.navigate(target) { launchSingleTop = true }
                                    pendingRoute = null
                                }
                            }

                            LaunchedEffect(
                                prefsLoaded,
                                settings.hasCompletedPermissionSetup,
                                settings.hasCompletedWelcomeTutorial,
                                settings.hasCompletedHomeSpotlight,
                                activeTutorialModal,
                                showSplash,
                                isNetworkConnected,
                                currentRoute,
                                pendingRoute
                            ) {
                                val readyOnLauncher = isResumed &&
                                    prefsLoaded &&
                                    settings.hasCompletedPermissionSetup &&
                                    !showSplash &&
                                    isNetworkConnected &&
                                    pendingRoute == null &&
                                    currentRoute == ROUTE_LAUNCHER
                                if (!readyOnLauncher) return@LaunchedEffect

                                delay(500L)
                                withFrameNanos { }

                                if (!autoWelcomeShownThisSession && !settings.hasCompletedWelcomeTutorial) {
                                    autoWelcomeShownThisSession = true
                                    viewModel.openTutorialModal(TutorialModalType.WELCOME_ONBOARDING)
                                } else if (!autoSpotlightShownThisSession &&
                                    settings.hasCompletedWelcomeTutorial &&
                                    !settings.hasCompletedHomeSpotlight &&
                                    activeTutorialModal == TutorialModalType.NONE
                                ) {
                                    autoSpotlightShownThisSession = true
                                    viewModel.openTutorialModal(TutorialModalType.HOME_SPOTLIGHT)
                                }
                            }

                            val handleStarterMissionAction: (String) -> Unit = { missionId ->
                                viewModel.dismissTutorialModal()
                                when (missionId) {
                                    "mission_add_game" -> navController.navigate(ROUTE_ADD_APPS) { launchSingleTop = true }
                                    "mission_permissions" -> navController.navigate(ROUTE_PERMISSIONS) { launchSingleTop = true }
                                    "mission_boost" -> {
                                        navController.popBackStack(ROUTE_LAUNCHER, inclusive = false)
                                        viewModel.runOneTapBooster()
                                    }
                                    "mission_xspace" -> {
                                        lastOrientationChangeElapsedMs = SystemClock.elapsedRealtime()
                                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        val destRoute = if (viewModel.shouldPlayXSpaceIntro()) ROUTE_X_SPACE_INTRO else ROUTE_X_GAME_SPACE
                                        window.decorView.post {
                                            if (!isFinishing && !isDestroyed) {
                                                navController.navigate(destRoute) { launchSingleTop = true }
                                            }
                                        }
                                    }
                                    "mission_hud_tools" -> {
                                        viewModel.openTutorialModal(TutorialModalType.FLOATING_HUD_GUIDE)
                                    }
                                }
                            }

                            TurboXRootFrame(
                                showSplash = showSplash,
                                prefsLoaded = prefsLoaded,
                                hasCompletedPermissionSetup = settings.hasCompletedPermissionSetup,
                                hasCompletedAccountOnboarding = settings.hasCompletedAccountOnboarding || activeCloudState.signedIn,
                                isNetworkConnected = isNetworkConnected,
                                launchingGameName = launchingGameName,
                                pendingRoute = pendingRoute,
                                navHostContent = {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_LAUNCHER
                            ) {
                        composable(ROUTE_LAUNCHER) {
                            val hyperPerfState by viewModel.hyperPerfState.collectAsStateWithLifecycle()
                            LauncherHomeScreen(
                                settings = settings,
                                telemetry = telemetry,
                                permissions = permissions,
                                addedGames = addedGames,
                                sessionHistory = sessionHistory,
                                remainingTurboSeconds = remainingTurboSeconds,
                                statusMessage = if (isOverlayOpen) null else statusMessage,
                                isOverlayServiceRunning = isOverlayServiceRunning,
                                peekAppIcon = viewModel::peekAppIcon,
                                loadAppIconAsync = viewModel::loadAppIconAsync,
                                onSelectGame = viewModel::selectGame,
                                onStartPlay = viewModel::launchSelectedGame,
                                onAddTurboTimeClick = { viewModel.openWatchAdPrompt() },
                                onToggleOverlayService = {
                                    if (isOverlayServiceRunning) {
                                        viewModel.stopFloatingOverlayService()
                                    } else {
                                        viewModel.startFloatingOverlayService()
                                    }
                                },
                                onNavigateAddApps = { navController.navigate(ROUTE_ADD_APPS) },
                                onNavigateSettings = { navController.navigate(ROUTE_SETTINGS) },
                                onNavigatePermissions = { navController.navigate(ROUTE_PERMISSIONS) },
                                onBoostRam = { viewModel.runOneTapBooster() },
                                onRunPingTest = viewModel::runPingTest,
                                onSelectCpuMode = viewModel::setCpuMode,
                                onSelectWallpaperTheme = viewModel::setWallpaperTheme,
                                onDismissStatus = viewModel::clearStatus,
                                onNavigateXGameSpace = {
                                    if (currentRoute == ROUTE_LAUNCHER) {
                                        lastOrientationChangeElapsedMs = SystemClock.elapsedRealtime()
                                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        val destRoute = if (viewModel.shouldPlayXSpaceIntro()) ROUTE_X_SPACE_INTRO else ROUTE_X_GAME_SPACE
                                        window.decorView.post {
                                            if (!isFinishing && !isDestroyed && navController.currentDestination?.route == ROUTE_LAUNCHER) {
                                                navController.navigate(destRoute) { launchSingleTop = true }
                                            }
                                        }
                                    }
                                },
                                onNavigateSuperPerf = {
                                    navController.navigate(ROUTE_SUPER_PERF) { launchSingleTop = true }
                                },
                                storageHealth = storageHealth,
                                onOpenProStudio = { tab -> activeProStudioTab = tab },
                                telemetryHistory = telemetryHistory,
                                onHoldBoostAndLaunch = viewModel::boostAndLaunchSelectedGame,
                                hyperPerfState = hyperPerfState,
                                onNavigateHyperLab = {
                                    navController.navigate(ROUTE_HYPER_PERF_LAB) { launchSingleTop = true }
                                },
                                onOpenTutorialCenter = {
                                    viewModel.openTutorialModal(TutorialModalType.TUTORIAL_CENTER)
                                },
                                showSpotlightCoachmarks = activeTutorialModal == TutorialModalType.HOME_SPOTLIGHT,
                                onCompleteSpotlightCoachmarks = viewModel::completeHomeSpotlight,
                                onSelectTutorialLanguage = viewModel::setTutorialLanguage,
                                onNavigatePlugins = {
                                    navController.navigate(ROUTE_PLUGINS) { launchSingleTop = true }
                                },
                                thermalPrediction = thermalPrediction,
                                chargingGuard = chargingGuard,
                                networkRadar = networkRadar,
                                perGameCustomMeta = perGameCustomMeta,
                                onSelectGameLibraryLayout = viewModel::setGameLibraryLayout,
                                onSaveGameCustomMeta = viewModel::updateGameCustomMeta,
                                onNavigateUpdate13Hub = {
                                    navController.navigate(ROUTE_UPDATE_13_HUB) { launchSingleTop = true }
                                },
                                onNavigateUpdate14Studio = {
                                    navController.navigate(ROUTE_UPDATE_14_STUDIO) { launchSingleTop = true }
                                },
                                lowRamMode = settings.lowRamOverlayMode || settings.v13UltraLiteUi || viewModel.isLowRamDevice,
                                allowAdBanner = !showSplash &&
                                    settings.hasCompletedPermissionSetup &&
                                    isNetworkConnected &&
                                    !isOverlayOpen &&
                                    launchingGameName == null &&
                                    currentRoute == ROUTE_LAUNCHER &&
                                    !settings.isVipCurrentlyActive() &&
                                    !activeCloudState.vipStatus.isCurrentlyActive(),
                                cloudState = activeCloudState,
                                onCloudSignIn = triggerCloudSignIn,
                                onDismissCloudAnnouncement = activeDismissAnnouncement,
                                onDismissCloudSignInPrompt = { cloudSignInPromptDismissed = true },
                                profileStats = profileStats,
                                onNavigateProfile = {
                                    navController.navigate(ROUTE_USER_PROFILE) { launchSingleTop = true }
                                },
                                adRewardCoins = adRewardCoins,
                                dailyFreeCoins = dailyFreeCoins,
                                dailyCoinClaimedToday = settings.lastDailyCoinClaimDateKey == viewModel.todayDateKey(),
                                onOpenCoinStore = { showCoinStoreDialog = true },
                                onClaimDailyCoins = viewModel::claimDailyFreeCoins
                            )
                        }

                        composable(
                            route = ROUTE_X_SPACE_INTRO,
                            enterTransition = { fadeIn(tween(240)) },
                            exitTransition = { fadeOut(tween(520)) }
                        ) {
                            XSpaceBlackHoleIntroScreen(
                                settings = settings,
                                onToggleMute = { soundEnabled ->
                                    viewModel.setXSpaceIntroSoundEnabled(soundEnabled)
                                },
                                onFinished = {
                                    viewModel.markXSpaceIntroPlayed()
                                    navController.navigate(ROUTE_X_GAME_SPACE) {
                                        popUpTo(ROUTE_X_SPACE_INTRO) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(ROUTE_SUPER_PERF) {
                            SuperHighPerformanceScreen(
                                uiState = extremeUiState,
                                adReady = rewardedAdReady,
                                adLoading = rewardedAdLoading,
                                adError = rewardedAdError,
                                adCooldownSeconds = rewardedCooldownSeconds,
                                statusMessage = statusMessage,
                                peekAppIcon = viewModel::peekAppIcon,
                                loadAppIconAsync = viewModel::loadAppIconAsync,
                                onSelectGame = { pkg ->
                                    viewModel.selectSuperPerfGame(pkg, this@MainActivity)
                                },
                                onWatchUnlockAd = {
                                    viewModel.watchSuperPerfUnlockAd(this@MainActivity)
                                },
                                onActivate = {
                                    viewModel.activateSuperHighPerformance(this@MainActivity)
                                },
                                onActivateAndLaunch = {
                                    viewModel.activateAndLaunchSuperPerfGame(this@MainActivity)
                                },
                                onDeactivate = {
                                    viewModel.deactivateSuperHighPerformance(activity = this@MainActivity)
                                },
                                onSelectPreset = viewModel::selectSuperPerfPreset,
                                onToggleAutoStart = viewModel::toggleSuperPerfAutoStart,
                                onViewWarningInfo = {
                                    viewModel.openSuperPerfWarningDialog(activateOnConfirm = false)
                                },
                                onRequestUsageAccess = {
                                    viewModel.suppressAppOpenForExternalFlow()
                                    viewModel.hardware.openUsageAccessSettings()
                                },
                                onNavigateAddGames = { navController.navigate(ROUTE_ADD_APPS) },
                                onRunPingTest = viewModel::runPingTest,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_X_GAME_SPACE,
                            enterTransition = {
                                fadeIn(tween(620)) + scaleIn(
                                    initialScale = 0.96f,
                                    animationSpec = tween(620)
                                )
                            },
                            exitTransition = { fadeOut(tween(220)) }
                        ) {
                            val hyperPerfState by viewModel.hyperPerfState.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                viewModel.markXGameSpaceVisited()
                            }
                            TurboXGamingPanel(
                                settings = settings,
                                telemetry = telemetry,
                                performanceStatus = performanceStatus,
                                permissions = permissions,
                                addedGames = addedGames,
                                remainingTurboSeconds = remainingTurboSeconds,
                                brightnessFraction = brightness,
                                volumeFraction = volume,
                                autoBrightness = autoBrightness,
                                autoRotate = autoRotate,
                                isOverlayServiceRunning = isOverlayServiceRunning,
                                statusMessage = if (isOverlayOpen) null else statusMessage,
                                peekAppIcon = viewModel::peekAppIcon,
                                loadAppIconAsync = viewModel::loadAppIconAsync,
                                onBack = { navController.popBackStack() },
                                onSelectGame = viewModel::selectGame,
                                onStartPlay = viewModel::launchSelectedGame,
                                onBoostRam = { viewModel.runOneTapBooster() },
                                onClearCache = viewModel::clearCache,
                                onRunPingTest = viewModel::runPingTest,
                                onSelectCpuMode = viewModel::setCpuMode,
                                onToggleTurboX = viewModel::engageTurboX,
                                onToggleGpuBoost = {
                                    viewModel.setIncreaseGpuPerformance(!settings.increaseGpuPerformance)
                                },
                                onCycleFrameRate = viewModel::cycleFrameRate,
                                onCycleCrosshair = viewModel::cycleCrosshair,
                                onCycleScreenColor = viewModel::cycleScreenColor,
                                onCycleEqPreset = viewModel::cycleEffectSound,
                                onToggleDnd = viewModel::toggleDoNotDisturb,
                                onToggleNoNotif = viewModel::toggleNoNotifications,
                                onToggleAutoRotate = viewModel::toggleAutoRotate,
                                onToggleAutoBrightness = viewModel::toggleAutoBrightness,
                                onToggleActiveInfo = {
                                    viewModel.updateSettings { it.copy(activeInfoHud = !it.activeInfoHud) }
                                },
                                onBrightnessChange = viewModel::setBrightness,
                                onVolumeChange = viewModel::setVolume,
                                onToggleOverlayService = {
                                    if (isOverlayServiceRunning) {
                                        viewModel.stopFloatingOverlayService()
                                    } else {
                                        viewModel.startFloatingOverlayService()
                                    }
                                },
                                onOpenInAppOverlay = viewModel::openInAppOverlay,
                                onAddTurboTime = { showCoinStoreDialog = true },
                                onNavigateAddApps = { navController.navigate(ROUTE_ADD_APPS) },
                                onNavigatePermissions = { navController.navigate(ROUTE_PERMISSIONS) },
                                onNavigateSettings = { navController.navigate(ROUTE_SETTINGS) },
                                onDismissStatus = viewModel::clearStatus,
                                onOpenProStudio = { tab -> activeProStudioTab = tab },
                                telemetryHistory = telemetryHistory,
                                hyperPerfState = hyperPerfState,
                                onBoostAndLaunch = viewModel::boostAndLaunchSelectedGame,
                                onApplyXSpacePreset = viewModel::applyXSpacePreset,
                                onToggleSystemRefreshLock = viewModel::toggleSystemRefreshLock,
                                onToggleXSpaceUiSound = viewModel::toggleXSpaceUiSound,
                                onNavigateHyperLab = {
                                    navController.navigate(ROUTE_HYPER_PERF_LAB) { launchSingleTop = true }
                                },
                                onPlayUiSfx = viewModel::playXSpaceUiFeedback,
                                autoShowXSpaceTour = prefsLoaded && !settings.hasCompletedXSpaceTour,
                                onCompleteXSpaceTour = viewModel::completeXSpaceTour,
                                onSelectTutorialLanguage = viewModel::setTutorialLanguage,
                                isLowRamDevice = viewModel.isLowRamDevice,
                                onSetGameCardVideo = { pkg, path -> viewModel.setGameCardVideo(pkg, path) },
                                onSetGameCardVideoRotation = viewModel::setGameCardVideoRotation
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            val settingsHyperPerfState by viewModel.hyperPerfState.collectAsStateWithLifecycle()
                            val perfActions = remember(viewModel) {
                                PerformanceActions(
                                    onSetFpsGameTarget = viewModel::setFpsGameTarget,
                                    onSetFrameRateTarget = viewModel::setFrameRateTarget,
                                    onSetSlidingFrictionIndex = viewModel::setSlidingFrictionIndex,
                                    onSetScrollingSensitivity = viewModel::setScrollingSensitivity,
                                    onSetEnhanceTouchSensitivity = viewModel::setEnhanceTouchSensitivity,
                                    onSetReduceTouchLatency = viewModel::setReduceTouchLatency,
                                    onSetIncreaseCpuPerformance = viewModel::setIncreaseCpuPerformance,
                                    onSetIncreaseGpuPerformance = viewModel::setIncreaseGpuPerformance,
                                    onSetForceGpuOpenGl = viewModel::setForceGpuOpenGl,
                                    onSetEnableSkiaVulkan = viewModel::setEnableSkiaVulkan,
                                    onSetHighPerfFpsControl = viewModel::setHighPerfFpsControl,
                                    onOpenPermissions = { navController.navigate(ROUTE_PERMISSIONS) },
                                    onOpenDeveloperOptions = viewModel::openDeveloperRenderingOptions,
                                    onSetOptimizeFramePacing = viewModel::setOptimizeFramePacing,
                                    onSetEnableAdpfHints = viewModel::setEnableAdpfHints,
                                    onSetDisablePowerSavingInGame = viewModel::setDisablePowerSavingInGame,
                                    onOpenPowerSaverSettings = viewModel::openPowerSaverSettings,
                                    onSetSmartBackgroundControl = viewModel::setSmartBackgroundControl,
                                    onRunSmartBackgroundTrim = viewModel::runSmartBackgroundTrim,
                                    onOpenAppManagementSettings = viewModel::openAppManagementSettings,
                                    onSetDisplayResolutionOpt = viewModel::setDisplayResolutionOpt,
                                    onSelectDisplayModeId = viewModel::selectDisplayModeId,
                                    onOpenDisplaySettings = viewModel::openDisplaySettings,
                                    onSetSustainedPerformanceMode = viewModel::setSustainedPerformanceMode,
                                    onSetAutoPerformanceOptimization = viewModel::setAutoPerformanceOptimization,
                                    onTogglePerfWifiLowLatency = viewModel::toggleWifiLowLatencyLock,
                                    onSetPerfAutoRestoreOnExit = viewModel::setPerfAutoRestoreOnExit,
                                    onRestorePreGameSnapshotNow = viewModel::restorePreGameSnapshotNow,
                                    onSetPerfThermalGuardEnabled = viewModel::toggleSelfThrottleInGame,
                                    onSetPerfThermalThresholdC = viewModel::setPerfThermalThresholdC,
                                    onSetPerfChargeDimEnabled = viewModel::toggleChargeHeatBalancer,
                                    onSetPerfChargeDimPercent = viewModel::setPerfChargeDimPercent,
                                    onSetPerfPreLaunchPipelineEnabled = viewModel::setPerfPreLaunchPipelineEnabled,
                                    onRunPreLaunchPipelineNow = viewModel::runPreLaunchPipelineNow,
                                    onSetPerfKeepScreenAwake = viewModel::setPerfKeepScreenAwake,
                                    onSetPerfIdleDimEnabled = viewModel::setPerfIdleDimEnabled,
                                    onSetPerfIdleDimMinutes = viewModel::setPerfIdleDimMinutes,
                                    onClearPerfSessionLog = viewModel::clearPerfSessionLog
                                )
                            }
                            SettingsScreen(
                                settings = settings,
                                telemetry = telemetry,
                                performanceStatus = performanceStatus,
                                permissions = permissions,
                                securityAudit = securityAudit,
                                statusMessage = statusMessage,
                                performanceActions = perfActions,
                                onUpdateSettings = viewModel::updateSettings,
                                onSelectCpuMode = viewModel::setCpuMode,
                                remainingTurboSeconds = remainingTurboSeconds,
                                onBoostRam = viewModel::performBoost,
                                onClearCache = viewModel::clearCache,
                                onSelectWallpaperTheme = viewModel::setWallpaperTheme,
                                onOpenPermissions = { navController.navigate(ROUTE_PERMISSIONS) },
                                onDismissStatus = viewModel::clearStatus,
                                onBack = {
                                    viewModel.maybeShowInterstitial(this@MainActivity) {
                                        navController.popBackStack()
                                    }
                                },
                                audioFxStatus = audioFxStatus,
                                storageHealth = storageHealth,
                                onApplyAudioPro = { en, preset, boost, lim ->
                                    viewModel.applyAudioProConfig(en, preset, boost, lim)
                                },
                                onPlayAudioTestTone = viewModel::playAudioProTestTone,
                                onRefreshStorageHealth = viewModel::refreshStorageHealth,
                                onRunPreLaunchStorageClean = { viewModel.runPreLaunchStorageClean() },
                                onLaunchAfkDimmer = { viewModel.setAfkDimmerActive(true) },
                                onOpenHyperLab = {
                                    navController.navigate(ROUTE_HYPER_PERF_LAB) { launchSingleTop = true }
                                },
                                onReplayOnboarding = {
                                    viewModel.openTutorialModal(TutorialModalType.WELCOME_ONBOARDING)
                                },
                                onOpenHomeSpotlight = {
                                    navController.popBackStack(ROUTE_LAUNCHER, inclusive = false)
                                    viewModel.openTutorialModal(TutorialModalType.HOME_SPOTLIGHT)
                                },
                                onOpenXSpaceTour = {
                                    viewModel.openTutorialModal(TutorialModalType.XSPACE_TOUR)
                                },
                                onOpenHudGuide = {
                                    viewModel.openTutorialModal(TutorialModalType.FLOATING_HUD_GUIDE)
                                },
                                onStarterMissionAction = handleStarterMissionAction,
                                onOpenPlugins = {
                                    navController.navigate(ROUTE_PLUGINS) { launchSingleTop = true }
                                },
                                perfSuiteState = perfSuiteState,
                                cloudState = activeCloudState,
                                onCloudSignIn = triggerCloudSignIn,
                                onCloudSignOut = activeCloudSignOut,
                                onCloudSyncNow = activeCloudSyncNow,
                                onCloudCopiedUid = { viewModel.showStatus("User ID copied") },
                                onCloudRedeemCode = activeCloudRedeemCode,
                                onCloudSubmitBugReport = activeCloudSubmitBugReport,
                                dailyFreeClaimedToday = settings.lastDailyCoinClaimDateKey == viewModel.todayDateKey(),
                                onClaimDailyFreeTime = viewModel::claimDailyFreeCoins,
                                onOpenUserProfile = {
                                    navController.navigate(ROUTE_USER_PROFILE) { launchSingleTop = true }
                                },
                                refreshLockState = settingsHyperPerfState.refreshLockState,
                                rewardedAdReady = rewardedAdReady,
                                onUnlockProFeature = viewModel::requestProFeatureUnlock,
                                onToggleProRefreshLock = viewModel::toggleProRefreshLockFromSettings,
                                onSelectProRefreshHz = viewModel::selectSystemRefreshTargetHz,
                                onToggleProAdpfGuard = viewModel::toggleProAdpfGuardFromSettings,
                                onCopyAdbRefreshCommand = viewModel::copyAdbRefreshCommand,
                                onOpenDisplayRefreshSettings = viewModel::openXiaomiRefreshSettings,
                                thermalPrediction = thermalPrediction,
                                chargingGuard = chargingGuard,
                                networkRadar = networkRadar,
                                onOpenUpdate13Hub = {
                                    navController.navigate(ROUTE_UPDATE_13_HUB) { launchSingleTop = true }
                                },
                                onOpenUpdate14Studio = {
                                    navController.navigate(ROUTE_UPDATE_14_STUDIO) { launchSingleTop = true }
                                },
                                onOpenProStudio = { tab -> activeProStudioTab = tab },
                                adRewardCoins = adRewardCoins,
                                dailyFreeCoins = dailyFreeCoins,
                                onOpenCoinStore = { showCoinStoreDialog = true },
                                onWatchAdForCoins = { viewModel.openWatchAdPrompt() }
                            )
                        }

                        composable(ROUTE_ADD_APPS) {
                            AddAppsScreen(
                                apps = installedApps,
                                addedPackages = settings.addedGamePackages,
                                isLoading = appsLoading,
                                peekAppIcon = viewModel::peekAppIcon,
                                loadAppIconAsync = viewModel::loadAppIconAsync,
                                onToggleApp = viewModel::toggleGameAdded,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_PERMISSIONS) {
                            PermissionsScreen(
                                permissions = permissions,
                                onRefreshPermissions = viewModel::refreshPermissionsAndHardware,
                                onRequestDnd = {
                                    viewModel.suppressAppOpenForExternalFlow()
                                    viewModel.hardware.openDndPermissionSettings()
                                },
                                onRequestOverlay = {
                                    viewModel.suppressAppOpenForExternalFlow()
                                    viewModel.hardware.openOverlayPermissionSettings()
                                },
                                onRequestWriteSettings = {
                                    viewModel.suppressAppOpenForExternalFlow()
                                    viewModel.hardware.openWriteSettingsPermission()
                                },
                                onRequestUsageStats = {
                                    viewModel.suppressAppOpenForExternalFlow()
                                    viewModel.hardware.openUsageAccessSettings()
                                },
                                onSuppressAppOpen = viewModel::suppressAppOpenForExternalFlow,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_HYPER_PERF_LAB) {
                            val hyperPerfState by viewModel.hyperPerfState.collectAsStateWithLifecycle()
                            HyperPerformanceLabScreen(
                                settings = settings,
                                telemetry = telemetry,
                                hyperState = hyperPerfState,
                                addedGames = addedGames,
                                statusMessage = statusMessage,
                                onSavePerGameProfile = viewModel::savePerGameProfile,
                                onDeletePerGameProfile = viewModel::deletePerGameProfile,
                                onToggleWifiLowLatency = viewModel::toggleWifiLowLatencyLock,
                                onRunDnsBenchmark = viewModel::runDnsBenchmark,
                                onSelectDns = viewModel::selectPreferredDns,
                                onToggleBandwidthGuard = viewModel::toggleBandwidthGuard,
                                onScanBandwidth = viewModel::scanBandwidthNow,
                                onRefreshRamHogs = viewModel::refreshRamHogs,
                                onForceStopApp = viewModel::openAppForceStopSettings,
                                onToggleChargeHeat = viewModel::toggleChargeHeatBalancer,
                                onApplyRecommendedFps = viewModel::applyChargeHeatRecommendedFps,
                                onToggleSelfThrottle = viewModel::toggleSelfThrottleInGame,
                                onToggleOledSaver = viewModel::toggleOledThermalSaver,
                                onRecordTouchSamples = viewModel::recordTouchRateSamples,
                                onUpdateTouchCalibration = viewModel::updateTouchCalibration,
                                onRunShaderWarmup = viewModel::runShaderWarmupForSelectedGame,
                                onToggleAutoShaderWarmup = viewModel::setAutoShaderWarmupOnLaunch,
                                onBack = { navController.popBackStack() },
                                performanceStatus = performanceStatus,
                                onToggleSystemRefreshLock = viewModel::toggleSystemRefreshLock,
                                onSelectSystemRefreshTargetHz = viewModel::selectSystemRefreshTargetHz,
                                onToggleAutoRefreshLockOnGame = viewModel::toggleAutoRefreshLockOnGame,
                                onCopyAdbRefreshCommand = viewModel::copyAdbRefreshCommand,
                                onVerifySecureRefreshPermission = viewModel::verifySecureRefreshPermission,
                                onOpenShizukuApp = viewModel::openShizukuApp,
                                onOpenXiaomiRefreshSettings = viewModel::openXiaomiRefreshSettings,
                                onToggleOverlaySurfaceVote = viewModel::toggleOverlaySurfaceVote,
                                onToggleAdpfContinuousGuard = viewModel::toggleAdpfContinuousGuard,
                                onToggleGameChecklistStep = viewModel::toggleGame120HzChecklistStep,
                                onOpenGameBatterySettings = viewModel::openGameBatterySettings,
                                onSelectTutorialLanguage = viewModel::setTutorialLanguage
                            )
                        }

                        composable(ROUTE_PLUGINS) {
                            val hyperPerfState by viewModel.hyperPerfState.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                viewModel.refreshStorageHealth()
                                viewModel.refreshRamHogs()
                            }
                            PluginsHubScreen(
                                settings = settings,
                                statusMessage = statusMessage,
                                onTogglePlugin = viewModel::togglePlugin,
                                onApplyQuickPack = viewModel::applyPluginBundle,
                                onExportSetupCode = viewModel::exportPluginSetupCode,
                                onImportSetupCode = viewModel::importPluginSetupCode,
                                onSelectLanguage = viewModel::setTutorialLanguage,
                                onOpenProStudio = { tab -> activeProStudioTab = tab },
                                onLaunchAfkDimmer = { viewModel.setAfkDimmerActive(true) },
                                onDismissStatus = viewModel::clearStatus,
                                onBack = { navController.popBackStack() },
                                telemetry = telemetry,
                                storageHealth = storageHealth,
                                ramHogs = hyperPerfState.ramHogs,
                                onRunAllDeepBoosters = viewModel::runAllActiveDeepBoosters,
                                onRunPluginNow = viewModel::runDeepBoosterAction,
                                onOpenSystemStorageCleaner = viewModel::openSystemStorageCleaner,
                                onForceStopRamHog = viewModel::openAppForceStopSettings
                            )
                        }

                        composable(ROUTE_UPDATE_13_HUB) {
                            Update13CommandCenterScreen(
                                settings = settings,
                                addedGames = addedGames,
                                thermalPrediction = thermalPrediction,
                                chargingGuard = chargingGuard,
                                networkRadar = networkRadar,
                                matchReports = matchReports,
                                screenshotVault = screenshotVault,
                                tacticalTimers = tacticalTimers,
                                autoRules = perGameAutoRules,
                                onUpdateTheme = viewModel::updateAccentTheme,
                                onSetFeedback = viewModel::setHapticsAndSoundPack,
                                onSetUltraLite = viewModel::setUltraLiteUi,
                                onSetFloatingPillConfig = viewModel::setFloatingPillConfig,
                                onRunPingTest = viewModel::runPingTest,
                                onRecordMatchReport = { viewModel.generateMatchReportSnapshot() },
                                onClearMatchReports = viewModel::clearMatchReports,
                                onUpsertRule = viewModel::upsertPerGameAutoRule,
                                onDeleteRule = viewModel::deletePerGameAutoRule,
                                onToggleTimer = viewModel::toggleTacticalTimer,
                                onResetTimer = viewModel::resetTacticalTimer,
                                onSetMobaBubbleVisible = viewModel::setMobaBubbleVisible,
                                onAddVaultPhotoUri = { uri -> viewModel.addImportedPhotoToVault(uri) },
                                onUpdateShotTag = viewModel::updateScreenshotTag,
                                onDeleteShot = viewModel::deleteScreenshotVaultItem,
                                onShowMessage = viewModel::showStatus,
                                onExportBackupCode = viewModel::exportFullBackupCode,
                                onImportBackupCode = viewModel::importFullBackupCode,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(ROUTE_UPDATE_14_STUDIO) {
                            LaunchedEffect(Unit) {
                                viewModel.refreshSavedRecordings()
                            }
                            val recProActions = remember(viewModel) {
                                com.example.ui.screens.ScreenRecorderProActions(
                                    onUpdateConfig = viewModel::updateRecorderConfig,
                                    onUpdateCodec = viewModel::updateRecorderCodec,
                                    onUpdateOrientation = viewModel::updateRecorderOrientation,
                                    onUpdateCountdown = viewModel::updateRecorderCountdown,
                                    onToggleFloatingPill = viewModel::setRecorderFloatingPill,
                                    onToggleRecording = viewModel::toggleScreenRecording,
                                    onTogglePauseResume = viewModel::togglePauseResumeRecording,
                                    onAddBookmark = viewModel::addRecordingBookmark,
                                    onOpenGallery = viewModel::openRecordingsGallery,
                                    onRefreshRecordings = viewModel::refreshSavedRecordings,
                                    onPlayRecording = viewModel::playSavedRecording,
                                    onShareRecording = viewModel::shareSavedRecording,
                                    onRenameRecording = viewModel::renameSavedRecording,
                                    onDeleteRecording = viewModel::deleteSavedRecording
                                )
                            }
                            Update14StudioScreen(
                                settings = settings,
                                addedGames = addedGames,
                                recorderState = recorderState,
                                liveNetSnapshot = liveNetSnapshot,
                                onSelectDownscalePreset = viewModel::setDownscalePresetForGame,
                                onUpdateRecorderConfig = viewModel::updateRecorderConfig,
                                onToggleRecording = viewModel::toggleScreenRecording,
                                onOpenRecordingsGallery = viewModel::openRecordingsGallery,
                                onStartLivePingProbe = viewModel::startLivePingProbe,
                                onStopLivePingProbe = viewModel::stopLivePingProbe,
                                onClearLivePingSamples = viewModel::clearLivePingSamples,
                                onSelectPrivateDnsPreset = viewModel::selectPrivateDnsPreset,
                                onOpenPrivateDnsSettings = viewModel::openPrivateDnsSettings,
                                onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                                onOpenDisplaySettings = viewModel::openDisplaySettings,
                                onUpdateVisualFilter = viewModel::updateVisualFilter,
                                onCopyText = viewModel::copyTextToClipboard,
                                onBack = { navController.popBackStack() },
                                savedRecordings = savedRecordings,
                                recorderProActions = recProActions
                            )
                        }
                        composable(ROUTE_USER_PROFILE) {
                            UserProfileScreen(
                                settings = settings,
                                telemetry = telemetry,
                                permissions = permissions,
                                profileStats = profileStats,
                                remainingTurboSeconds = remainingTurboSeconds,
                                cloudState = activeCloudState,
                                statusMessage = statusMessage,
                                peekAppIcon = viewModel::peekAppIcon,
                                loadAppIconAsync = viewModel::loadAppIconAsync,
                                onSaveProfile = viewModel::updateUserProfile,
                                onRefreshProfileStats = viewModel::refreshProfileStats,
                                onLaunchGame = viewModel::launchGameByPackage,
                                onNavigateAddApps = { navController.navigate(ROUTE_ADD_APPS) },
                                onRequestUsageAccess = {
                                    viewModel.suppressAppOpenForExternalFlow()
                                    viewModel.hardware.openUsageAccessSettings()
                                },
                                onCloudSignIn = triggerCloudSignIn,
                                onCloudSignOut = activeCloudSignOut,
                                onCloudSyncNow = activeCloudSyncNow,
                                onCopiedUid = { viewModel.showStatus("User ID copied") },
                                onDismissStatus = viewModel::clearStatus,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    // Screen Color subtle tint / v1.4 Visual Filter, OLED Thermal Saver scrim & Edge Mistouch Guard
                    if (!isOverlayOpen) {
                        GameVisualFilterOverlay(settings = settings)
                        if (settings.oledThermalSaverEnabled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = settings.oledDimStrength.coerceIn(0.05f, 0.35f)))
                            )
                        }
                        EdgeMistouchGuardOverlay(
                            enabled = settings.edgeMistouchGuard,
                            accentColor = LocalTurboAccent.current.accent
                        )
                        if (!settings.afkDimmerActive) {
                            if (settings.v13MobaBubbleVisible) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    FloatingMobaTimerBubble(
                                        timers = tacticalTimers,
                                        accentColor = LocalTurboAccent.current.accent,
                                        onToggleTimer = viewModel::toggleTacticalTimer,
                                        onResetTimer = viewModel::resetTacticalTimer,
                                        onCloseBubble = { viewModel.setMobaBubbleVisible(false) },
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(start = 12.dp, bottom = 84.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Interactive In-App Dual-Wing / Esports Game Panel Overlay
                    AnimatedVisibility(
                        visible = isOverlayOpen,
                        enter = fadeIn(tween(220)) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow)
                        ),
                        exit = fadeOut(tween(180)) + scaleOut(
                            targetScale = 0.96f,
                            animationSpec = tween(180)
                        )
                    ) {
                        val hyperPerfState by viewModel.hyperPerfState.collectAsStateWithLifecycle()
                        BackHandler(enabled = isOverlayOpen) {
                            viewModel.closeInAppOverlay()
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Transparent)
                        ) {
                        GamePanelOverlayContent(
                            settings = settings,
                            telemetry = telemetry,
                            brightnessFraction = brightness,
                            volumeFraction = volume,
                            autoBrightness = autoBrightness,
                            autoRotate = autoRotate,
                            stopwatchSeconds = stopwatchSeconds,
                            isStopwatchRunning = stopwatchRunning,
                            statusMessage = statusMessage,
                            callbacks = OverlayCallbacks(
                                onHomeClick = {
                                    viewModel.closeInAppOverlay()
                                    navController.popBackStack(ROUTE_LAUNCHER, inclusive = false)
                                },
                                onSettingsClick = {
                                    viewModel.closeInAppOverlay()
                                    navController.navigate(ROUTE_SETTINGS)
                                },
                                onGamesClick = {
                                    viewModel.closeInAppOverlay()
                                    navController.navigate(ROUTE_ADD_APPS)
                                },
                                onPowerExitClick = {
                                    viewModel.closeInAppOverlay()
                                    viewModel.stopFloatingOverlayService()
                                },
                                onMinimizeClick = viewModel::closeInAppOverlay,
                                onSelectCpuMode = viewModel::setCpuMode,
                                onCycleFrameRate = viewModel::cycleOverlayFrameRate,
                                onBoostRam = viewModel::performBoost,
                                onClearCache = viewModel::clearCache,
                                onPingTest = viewModel::runPingTest,
                                onToggleStopwatch = viewModel::toggleStopwatch,
                                onResetStopwatch = viewModel::resetStopwatch,
                                onToggleActiveInfo = {
                                    viewModel.updateSettings { it.copy(activeInfoHud = !it.activeInfoHud) }
                                },
                                onToggleTurboX = viewModel::engageTurboX,
                                onToggleDataPanel = {
                                    viewModel.updateSettings { it.copy(dataPanelVisible = !it.dataPanelVisible) }
                                },
                                onCycleCrosshair = viewModel::cycleCrosshair,
                                onCycleScreenColor = viewModel::cycleScreenColor,
                                onToggleScreenZoom = viewModel::toggleOrCycleScreenZoom,
                                onToggleBackgroundControl = {
                                    val next = !settings.backgroundControlEnabled
                                    viewModel.updateSettings { it.copy(backgroundControlEnabled = next) }
                                    if (next) viewModel.performBoost()
                                },
                                onToggleEffectSound = viewModel::cycleEffectSound,
                                onToggleScreenScaling = {
                                    viewModel.updateSettings { it.copy(screenScalingWide = !it.screenScalingWide) }
                                },
                                onToggleKeyMap = {
                                    viewModel.updateSettings { it.copy(keyMapTriggerVisible = !it.keyMapTriggerVisible) }
                                },
                                onBrightnessChange = viewModel::setBrightness,
                                onVolumeChange = viewModel::setVolume,
                                onToggleAutoRotate = viewModel::toggleAutoRotate,
                                onToggleAutoBrightness = viewModel::toggleAutoBrightness,
                                onToggleNoNotifications = viewModel::toggleNoNotifications,
                                onToggleDnd = viewModel::toggleDoNotDisturb,
                                onOpenWifi = viewModel.hardware::openWifiSettingsPanel,
                                onScreenshotInfo = { viewModel.captureScreenshot(this@MainActivity) },
                                onQuickApp = viewModel.hardware::launchQuickShortcut,
                                onToggleCoolingEngine = viewModel::toggleCoolingEngine,
                                onApplyCoolingPrep = viewModel::applyCoolingPrep,
                                onToggleEsportsMode = viewModel::toggleEsportsMode,
                                onToggle60FpsStable = viewModel::toggle60FpsStable,
                                onTogglePerformanceBoost = viewModel::togglePerformanceBoost,
                                onToggleFrameDropProtection = viewModel::toggleFrameDropProtection,
                                onSnoozeFrameDropWarning = viewModel::snoozeFrameDropWarning,
                                onApplyFrameDropMitigation = viewModel::applyFrameDropMitigation,
                                onSelectFpsOptTarget = viewModel::selectFpsOptTarget,
                                onSetFpsOptDisplayConsent = viewModel::setFpsOptDisplayConsent,
                                onConfigureHighFps = viewModel::configureHighFpsMode,
                                onOpenDisplaySettings = viewModel::openDisplaySettings,
                                onOpenBatterySaverSettings = viewModel::openPowerSaverSettings,
                                onOpenSoundSettings = viewModel::openSoundSettings,
                                onOpenAppSettings = viewModel::openAppManagementSettings,
                                onSelectCrosshairStyle = viewModel::updateCrosshairStyle,
                                onUpdateCrosshairConfig = { colorIdx, sizeDp, opacity, offX, offY ->
                                    viewModel.updateCrosshairConfig(
                                        colorIndex = colorIdx,
                                        sizeDp = sizeDp,
                                        opacity = opacity,
                                        offsetX = offX,
                                        offsetY = offY
                                    )
                                },
                                onResetCrosshair = viewModel::resetCrosshairConfig,
                                onToggleEdgeMistouchGuard = { en -> viewModel.toggleEdgeMistouchGuard(en) },
                                onSetAfkDimmerActive = viewModel::setAfkDimmerActive,
                                onApplyAudioPro = { en, preset, boost, lim ->
                                    viewModel.applyAudioProConfig(en, preset, boost, lim)
                                },
                                onPlayAudioTestTone = viewModel::playAudioProTestTone,
                                onRefreshStorageHealth = viewModel::refreshStorageHealth,
                                onRunPreLaunchStorageClean = { viewModel.oneTapOverlayStorageClean() },
                                onOneTapCooling = viewModel::oneTapCooling,
                                onOneTapDropGuard = viewModel::oneTapDropGuard,
                                onOneTapStorageClean = viewModel::oneTapOverlayStorageClean,
                                onOneTapCycleFpsOpt = viewModel::oneTapCycleFpsOpt,
                                onToggleSystemRefreshLock = viewModel::toggleSystemRefreshLock,
                                onToggleOverlaySurfaceVote = viewModel::toggleOverlaySurfaceVote,
                                onToggleAdpfContinuousGuard = viewModel::toggleAdpfContinuousGuard,
                                onToggleGameChecklistStep = viewModel::toggleGame120HzChecklistStep,
                                onOpenXiaomiRefreshSettings = viewModel::openXiaomiRefreshSettings,
                                onOpenGameBatterySettings = viewModel::openGameBatterySettings,
                                onPlaySoundboardClip = viewModel::playSoundboardClip,
                                onApplyCrosshairSlot = viewModel::applyCrosshairSlot,
                                onSaveCrosshairSlot = { idx -> viewModel.saveCurrentCrosshairToSlot(idx) },
                                onToggleMobaTimerBubble = {
                                    viewModel.setMobaBubbleVisible(!settings.v13MobaBubbleVisible)
                                },
                                onToggleTacticalTimer = viewModel::toggleTacticalTimer,
                                onResetTacticalTimer = viewModel::resetTacticalTimer,
                                onSelectAudioLatencyMode = viewModel::setAudioLatencyMode,
                                onToggleScreenRecord = viewModel::toggleScreenRecording,
                                onCycleVisualFilter = viewModel::cycleVisualFilter,
                                onOpenUpdate14Studio = {
                                    viewModel.closeInAppOverlay()
                                    navController.navigate(ROUTE_UPDATE_14_STUDIO) { launchSingleTop = true }
                                }
                            ),
                            performanceStatus = performanceStatus,
                            overlayPerfState = overlayPerfState,
                            audioFxStatus = audioFxStatus,
                            storageHealth = storageHealth,
                            refreshLockState = hyperPerfState.refreshLockState,
                            crosshairSlots = crosshairSlots,
                            tacticalTimers = tacticalTimers,
                            thermalPrediction = thermalPrediction,
                            networkRadar = networkRadar,
                            recorderState = recorderState,
                            activeGamePackage = settings.selectedGamePackage,
                            activeGameLabel = addedGames.find { it.packageName == settings.selectedGamePackage }?.appName
                        )
                        }
                    }

                    // Cyber Warp Tunnel 0.6s Launch Animation Overlay (#10)
                    AnimatedVisibility(
                        visible = launchingGameName != null,
                        enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)),
                        exit = fadeOut(tween(150))
                    ) {
                        CyberWarpLaunchOverlay(
                            gameName = launchingGameName ?: "",
                            cpuModeLabel = settings.cpuMode.label,
                            glowColor = cpuModeColor(settings.cpuMode, LocalTurboAccent.current.accent)
                        )
                    }

                    // One Tap Booster 6-Stage Diagnostic & Final Report Dialog
                    OneTapBoosterDialog(
                        state = oneTapState,
                        onReBoost = { viewModel.runOneTapBooster() },
                        onOpenPowerSettings = viewModel::openPowerSaverSettings,
                        onDismiss = viewModel::dismissOneTapBooster
                    )

                    // Pro Tactical Suite Studio Dialog (Features 7, 8, 9)
                    ProToolkitStudioDialog(
                        visible = activeProStudioTab != null,
                        initialTab = activeProStudioTab ?: ProToolkitStudioTab.AIM_GUARD,
                        settings = settings,
                        telemetry = telemetry,
                        audioFxStatus = audioFxStatus,
                        storageHealth = storageHealth,
                        accentColor = LocalTurboAccent.current.accent,
                        onSelectCrosshairStyle = viewModel::updateCrosshairStyle,
                        onUpdateCrosshairConfig = { colorIdx, sizeDp, opacity, offX, offY ->
                            viewModel.updateCrosshairConfig(
                                colorIndex = colorIdx,
                                sizeDp = sizeDp,
                                opacity = opacity,
                                offsetX = offX,
                                offsetY = offY
                            )
                        },
                        onResetCrosshair = viewModel::resetCrosshairConfig,
                        onToggleEdgeMistouchGuard = { en -> viewModel.toggleEdgeMistouchGuard(en) },
                        onLaunchAfkDimmer = { viewModel.setAfkDimmerActive(true) },
                        onApplyAudioPro = { en, preset, boost, lim ->
                            viewModel.applyAudioProConfig(en, preset, boost, lim)
                        },
                        onPlayAudioTestTone = viewModel::playAudioProTestTone,
                        onRefreshStorageHealth = viewModel::refreshStorageHealth,
                        onRunPreLaunchClean = {
                            activeProStudioTab = null
                            viewModel.runPreLaunchStorageClean()
                        },
                        crosshairSlots = crosshairSlots,
                        onApplyCrosshairSlot = viewModel::applyCrosshairSlot,
                        onSaveCrosshairSlot = { idx -> viewModel.saveCurrentCrosshairToSlot(idx) },
                        onSelectAudioLatencyMode = viewModel::setAudioLatencyMode,
                        onDismiss = { activeProStudioTab = null }
                    )

                    // Pre-Launch Storage & RAM Pressure Cleaner Dialog (Feature 9)
                    StoragePressureCleanerDialog(
                        state = storageCleanState,
                        onReClean = { viewModel.runPreLaunchStorageClean() },
                        onDismiss = viewModel::dismissStorageCleanDialog
                    )

                    // AFK OLED Battery Saver Dimmer Overlay (Feature 7)
                    AfkDimmerOverlay(
                        visible = settings.afkDimmerActive,
                        telemetry = telemetry,
                        settings = settings,
                        onUnlock = { viewModel.setAfkDimmerActive(false) }
                    )

                    // Turbo Coin Reward & Max Performance Gate Dialog
                    RewardedAdDialog(
                        step = adStep,
                        remainingTurboSeconds = remainingTurboSeconds,
                        adReady = rewardedAdReady,
                        adLoading = rewardedAdLoading,
                        adError = rewardedAdError,
                        cooldownSeconds = rewardedCooldownSeconds,
                        adRewardMinutes = activeCloudState.config?.effectiveAdRewardMinutes() ?: 180L,
                        adRewardCoins = adRewardCoins,
                        currentCoins = settings.turboCoins,
                        onWatchAd = { viewModel.watchRealRewardedAd(this@MainActivity) },
                        onRetryLoad = viewModel::retryLoadRewardedAd,
                        onPlayWithoutAd = viewModel::skipAdAndLaunchSelectedGame,
                        onDismiss = viewModel::dismissAdDialog
                    )

                    if (showCoinStoreDialog) {
                        val flashPct by viewModel.coinFlashSaleBonusPercent.collectAsStateWithLifecycle()
                        val flashEndMs by viewModel.coinFlashSaleEndMs.collectAsStateWithLifecycle()
                        val flashLabel by viewModel.coinFlashSaleLabel.collectAsStateWithLifecycle()
                        val firstBonusEnabled by viewModel.firstPurchaseBonusEnabled.collectAsStateWithLifecycle()
                        TurboCoinStoreDialog(
                            settings = settings,
                            vipActive = settings.isVipCurrentlyActive() || activeCloudState.vipStatus.isCurrentlyActive(),
                            dailyClaimedToday = settings.lastDailyCoinClaimDateKey == viewModel.todayDateKey(),
                            adRewardCoins = adRewardCoins,
                            dailyFreeCoins = dailyFreeCoins,
                            cloudState = activeCloudState,
                            flashSaleBonusPercent = flashPct,
                            flashSaleEndMs = flashEndMs,
                            flashSaleLabel = flashLabel,
                            firstPurchaseBonusEnabled = firstBonusEnabled,
                            onClaimDailyCoins = viewModel::claimDailyFreeCoins,
                            onWatchAdForCoins = {
                                showCoinStoreDialog = false
                                viewModel.openWatchAdPrompt()
                            },
                            onPurchaseItem = { item -> viewModel.purchaseCoinStoreItem(item) },
                            onRedeemCode = { rawCode -> activeCloudRedeemCode(rawCode) },
                            onSignInClick = triggerCloudSignIn,
                            onPackRefCopied = { pack ->
                                viewModel.showStatus("Copied ${pack.codeRef} — request a Redeem Code & paste above")
                            },
                            onDismiss = { showCoinStoreDialog = false }
                        )
                    }

                    SuperHighPerformanceWarningDialog(
                        visible = showSuperPerfWarning,
                        onContinue = { viewModel.confirmSuperPerfWarningDialog(this@MainActivity) },
                        onCancel = viewModel::dismissSuperPerfWarningDialog
                    )

                    // Bilingual Tutorial System Modals (Features 1, 4, 5, 8, 9, 10)
                    when (activeTutorialModal) {
                        TutorialModalType.WELCOME_ONBOARDING -> {
                            WelcomeOnboardingDialog(
                                language = settings.tutorialLanguage,
                                onSelectLanguage = viewModel::setTutorialLanguage,
                                onComplete = viewModel::completeWelcomeTutorial,
                                onOpenMissions = {
                                    viewModel.completeWelcomeTutorial()
                                    viewModel.openTutorialModal(TutorialModalType.STARTER_MISSIONS)
                                }
                            )
                        }
                        TutorialModalType.XSPACE_TOUR -> {
                            XSpaceTourDialog(
                                language = settings.tutorialLanguage,
                                onSelectLanguage = viewModel::setTutorialLanguage,
                                onComplete = viewModel::completeXSpaceTour
                            )
                        }
                        TutorialModalType.FLOATING_HUD_GUIDE -> {
                            FloatingHudGuideDialog(
                                language = settings.tutorialLanguage,
                                onSelectLanguage = viewModel::setTutorialLanguage,
                                onTryFloatingHud = {
                                    viewModel.markFloatingHudTested()
                                    viewModel.dismissTutorialModal()
                                    viewModel.openInAppOverlay()
                                },
                                onDismiss = {
                                    viewModel.markFloatingHudTested()
                                    viewModel.dismissTutorialModal()
                                }
                            )
                        }
                        TutorialModalType.STARTER_MISSIONS -> {
                            StarterMissionsDialog(
                                missions = TutorialCatalog.buildStarterMissions(settings, permissions),
                                language = settings.tutorialLanguage,
                                onSelectLanguage = viewModel::setTutorialLanguage,
                                onMissionAction = handleStarterMissionAction,
                                onDismiss = viewModel::dismissTutorialModal
                            )
                        }
                        TutorialModalType.TUTORIAL_CENTER -> {
                            TutorialCenterDialog(
                                settings = settings,
                                permissions = permissions,
                                onSelectLanguage = viewModel::setTutorialLanguage,
                                onReplayOnboarding = {
                                    viewModel.openTutorialModal(TutorialModalType.WELCOME_ONBOARDING)
                                },
                                onOpenHomeSpotlight = {
                                    navController.popBackStack(ROUTE_LAUNCHER, inclusive = false)
                                    viewModel.openTutorialModal(TutorialModalType.HOME_SPOTLIGHT)
                                },
                                onOpenXSpaceTour = {
                                    viewModel.openTutorialModal(TutorialModalType.XSPACE_TOUR)
                                },
                                onOpenHudGuide = {
                                    viewModel.openTutorialModal(TutorialModalType.FLOATING_HUD_GUIDE)
                                },
                                onMissionAction = handleStarterMissionAction,
                                onDismiss = viewModel::dismissTutorialModal
                            )
                        }
                        TutorialModalType.HOME_SPOTLIGHT,
                        TutorialModalType.NONE -> Unit
                    }
                                },
                                onboardingContent = {
                                    BackHandler(enabled = true) {
                                        viewModel.completePermissionSetup()
                                    }
                                    PermissionsScreen(
                                        permissions = permissions,
                                        onRefreshPermissions = viewModel::refreshPermissionsAndHardware,
                                        onRequestDnd = {
                                            viewModel.suppressAppOpenForExternalFlow()
                                            viewModel.hardware.openDndPermissionSettings()
                                        },
                                        onRequestOverlay = {
                                            viewModel.suppressAppOpenForExternalFlow()
                                            viewModel.hardware.openOverlayPermissionSettings()
                                        },
                                        onRequestWriteSettings = {
                                            viewModel.suppressAppOpenForExternalFlow()
                                            viewModel.hardware.openWriteSettingsPermission()
                                        },
                                        onRequestUsageStats = {
                                            viewModel.suppressAppOpenForExternalFlow()
                                            viewModel.hardware.openUsageAccessSettings()
                                        },
                                        onSuppressAppOpen = viewModel::suppressAppOpenForExternalFlow,
                                        onBack = viewModel::completePermissionSetup,
                                        isOnboardingMode = true,
                                        onCompleteOnboarding = viewModel::completePermissionSetup
                                    )
                                },
                                accountOnboardingContent = {
                                    BackHandler(enabled = true) {
                                        viewModel.completeAccountOnboarding()
                                    }
                                    AccountOnboardingScreen(
                                        cloudState = activeCloudState,
                                        onSignInClick = triggerCloudSignIn,
                                        onContinueClick = viewModel::completeAccountOnboarding,
                                        onSkipClick = viewModel::completeAccountOnboarding
                                    )
                                },
                                networkGateContent = {
                                    NetworkGateOverlay(
                                        onOpenNetworkSettings = viewModel::openNetworkSettings,
                                        onRetryCheck = { viewModel.refreshNetworkConnection(forceAdInit = true) }
                                    )
                                },
                                splashContent = {
                                    TurboSplashScreen(
                                        onFinished = viewModel::markSplashComplete,
                                        prefsLoaded = prefsLoaded,
                                        isLowRamDevice = viewModel.isLowRamDevice
                                    )
                                }
                            )

                            val remoteCfg = activeCloudState.config
                            if (!showSplash && remoteCfg != null) {
                                if (remoteCfg.maintenanceMode) {
                                    CloudMaintenanceOverlay(
                                        config = remoteCfg,
                                        onRetrySync = activeCloudSyncNow
                                    )
                                } else if (remoteCfg.hasUpdateFor(BuildConfig.VERSION_CODE)) {
                                    val isForced = remoteCfg.requiresForceUpdateFor(BuildConfig.VERSION_CODE)
                                    val dismissedThisVersion =
                                        activeCloudState.dismissedUpdateVersionCode == remoteCfg.latestVersionCode
                                    if (isForced || !dismissedThisVersion) {
                                        CloudUpdateDialog(
                                            config = remoteCfg,
                                            isForced = isForced,
                                            onDismiss = { activeDismissUpdate(remoteCfg.latestVersionCode) }
                                        )
                                    }
                                }
                            }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingRoute = intent.getStringExtra(GameOverlayService.EXTRA_START_ROUTE)
    }
}

private suspend fun awaitMainLooperIdle() {
    suspendCancellableCoroutine { cont ->
        val queue = Looper.myQueue()
        val handler = android.os.MessageQueue.IdleHandler {
            if (cont.isActive) cont.resume(Unit)
            false
        }
        queue.addIdleHandler(handler)
        cont.invokeOnCancellation {
            runCatching { queue.removeIdleHandler(handler) }
        }
    }
}

@Composable
internal fun TurboXRootFrame(
    showSplash: Boolean,
    prefsLoaded: Boolean,
    hasCompletedPermissionSetup: Boolean,
    hasCompletedAccountOnboarding: Boolean = true,
    isNetworkConnected: Boolean,
    launchingGameName: String?,
    pendingRoute: String?,
    navHostContent: @Composable () -> Unit,
    onboardingContent: @Composable () -> Unit,
    accountOnboardingContent: @Composable () -> Unit = {},
    networkGateContent: @Composable () -> Unit,
    splashContent: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val needsPermissionOnboarding = prefsLoaded && !hasCompletedPermissionSetup && pendingRoute == null
        val needsAccountOnboarding = prefsLoaded && hasCompletedPermissionSetup && !hasCompletedAccountOnboarding && pendingRoute == null
        val canRenderNavHost = (!showSplash && !needsPermissionOnboarding && !needsAccountOnboarding) ||
            launchingGameName != null || pendingRoute != null
        if (canRenderNavHost) {
            navHostContent()
        }

        // First-Launch Required Permissions Onboarding Screen
        AnimatedVisibility(
            visible = needsPermissionOnboarding,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220))
        ) {
            onboardingContent()
        }

        // Step 2: Account Sign-In Onboarding Screen (immediately after Permissions)
        AnimatedVisibility(
            visible = needsAccountOnboarding,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220))
        ) {
            accountOnboardingContent()
        }

        // Mandatory Online Gate (blocks app usage completely when offline)
        AnimatedVisibility(
            visible = !isNetworkConnected && !showSplash,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220))
        ) {
            networkGateContent()
        }

        // Animated Turbo X Brand Splash Screen
        AnimatedVisibility(
            visible = showSplash && launchingGameName == null,
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(220))
        ) {
            splashContent()
        }
    }
}
