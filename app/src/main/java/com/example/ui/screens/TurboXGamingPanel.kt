package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceEngineStatus
import com.example.data.PermissionStatus
import com.example.data.TelemetryHistorySample
import com.example.data.TutorialLanguage
import com.example.data.XSpacePreset
import com.example.ui.components.CockpitFlame
import com.example.ui.components.CockpitSurfaceElevated
import com.example.ui.components.CockpitText
import com.example.ui.components.CockpitVoid
import com.example.ui.components.ControlCenterCategory
import com.example.ui.components.EditGameCardVideoDialog
import com.example.ui.components.GameCardVideoCodec
import com.example.ui.components.ProToolkitStudioTab
import com.example.ui.components.XSpaceBatteryThermalTabPanel
import com.example.ui.components.XSpaceBottomTelemetryDeck
import com.example.ui.components.XSpaceCockpitTab
import com.example.ui.components.XSpaceControlCenterOverlay
import com.example.ui.components.XSpaceControlsTabPanel
import com.example.ui.components.XSpaceGameCarousel
import com.example.ui.components.XSpaceHexEmberBackdrop
import com.example.ui.components.XSpaceTopRail
import com.example.ui.components.XSpaceTourDialog
import com.example.ui.components.copyPickedVideoToAppStorage
import com.example.ui.components.deleteManagedGameCardVideoFile
import com.example.ui.components.rememberXSpaceRenderProfile
import com.example.ui.theme.RajdhaniFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TURBO X — X GAME SPACE
 * Tactical landscape gaming cockpit featuring carbon hex-grid backdrop with drifting
 * embers, slanted parallelogram navigation tabs, horizontal hero game carousel, live
 * telemetry deck (Ping / Temperature / CPU Speed), and a categorized Control Center drawer.
 */
@Composable
fun TurboXGamingPanel(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    performanceStatus: PerformanceEngineStatus,
    permissions: PermissionStatus,
    addedGames: List<InstalledAppInfo>,
    remainingTurboSeconds: Long,
    brightnessFraction: Float,
    volumeFraction: Float,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    isOverlayServiceRunning: Boolean,
    statusMessage: String?,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onBack: () -> Unit,
    onSelectGame: (String) -> Unit,
    onStartPlay: () -> Unit,
    onBoostRam: () -> Unit,
    onClearCache: () -> Unit,
    onRunPingTest: () -> Unit,
    onSelectCpuMode: (CpuMode) -> Unit,
    onToggleTurboX: () -> Unit,
    onToggleGpuBoost: () -> Unit,
    onCycleFrameRate: () -> Unit,
    onCycleCrosshair: () -> Unit,
    onCycleScreenColor: () -> Unit,
    onCycleEqPreset: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleNoNotif: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onToggleActiveInfo: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleOverlayService: () -> Unit,
    onOpenInAppOverlay: () -> Unit,
    onAddTurboTime: () -> Unit,
    onNavigateAddApps: () -> Unit,
    onNavigatePermissions: () -> Unit,
    onNavigateSettings: () -> Unit,
    onDismissStatus: () -> Unit,
    onOpenProStudio: (ProToolkitStudioTab) -> Unit = {},
    telemetryHistory: List<TelemetryHistorySample> = emptyList(),
    hyperPerfState: HyperPerfUiState = HyperPerfUiState(),
    onBoostAndLaunch: () -> Unit = onStartPlay,
    onApplyXSpacePreset: (XSpacePreset) -> Unit = {},
    onToggleSystemRefreshLock: (Boolean) -> Unit = {},
    onToggleXSpaceUiSound: () -> Unit = {},
    onNavigateHyperLab: () -> Unit = {},
    onPlayUiSfx: (Boolean) -> Unit = {},
    autoShowXSpaceTour: Boolean = false,
    onCompleteXSpaceTour: () -> Unit = {},
    onSelectTutorialLanguage: (TutorialLanguage) -> Unit = {},
    isLowRamDevice: Boolean = false,
    onSetGameCardVideo: (String, String?) -> Unit = { _, _ -> },
    onSetGameCardVideoRotation: (String, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderProfile = rememberXSpaceRenderProfile(
        settings = settings,
        isLowRamDeviceFlag = isLowRamDevice
    )
    val animateVisuals = settings.homeAnimation && !renderProfile.isLite
    var isLifecycleResumed by remember { mutableStateOf(true) }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
                Lifecycle.Event.ON_PAUSE -> isLifecycleResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var activeTab by remember { mutableStateOf(XSpaceCockpitTab.PERFORMANCE) }
    var isControlCenterOpen by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(ControlCenterCategory.ALL) }
    var showTourDialog by remember { mutableStateOf(false) }
    var editingVideoGame by remember { mutableStateOf<InstalledAppInfo?>(null) }
    var isCopyingCardVideo by remember { mutableStateOf(false) }
    var cardVideoErrorText by remember { mutableStateOf<String?>(null) }
    var entered by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val gameCardVideos = remember(settings.gameCardVideosJson) {
        GameCardVideoCodec.parseAll(settings.gameCardVideosJson)
    }

    val pickCardVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri ->
        val targetGame = editingVideoGame ?: return@rememberLauncherForActivityResult
        if (pickedUri == null) return@rememberLauncherForActivityResult
        isCopyingCardVideo = true
        cardVideoErrorText = null
        val previousPath = gameCardVideos[targetGame.packageName]?.path
        coroutineScope.launch {
            val savedPath = copyPickedVideoToAppStorage(
                context = context,
                uri = pickedUri,
                packageName = targetGame.packageName,
                previousPath = previousPath
            )
            isCopyingCardVideo = false
            if (savedPath != null) {
                onSetGameCardVideo(targetGame.packageName, savedPath)
            } else {
                cardVideoErrorText = "Could not load that video file. Please pick another clip."
            }
        }
    }

    LaunchedEffect(Unit) {
        entered = true
    }

    LaunchedEffect(autoShowXSpaceTour) {
        if (autoShowXSpaceTour) {
            delay(850L)
            showTourDialog = true
        } else {
            showTourDialog = false
        }
    }

    var clockText by remember {
        mutableStateOf(SimpleDateFormat("hh:mm a", Locale.US).format(Date()))
    }
    LaunchedEffect(isLifecycleResumed) {
        if (!isLifecycleResumed) return@LaunchedEffect
        clockText = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        while (true) {
            delay(15_000L)
            clockText = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        }
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2600L)
            onDismissStatus()
        }
    }

    val selectedGame = remember(addedGames, settings.selectedGamePackage) {
        addedGames.find { it.packageName == settings.selectedGamePackage }
            ?: addedGames.firstOrNull()
    }

    // Real dynamic performance score (0..100%)
    val performPercent = remember(
        telemetry.ramUsedPercent,
        telemetry.batteryTempCelsius,
        settings.cpuMode,
        settings.turboXMode,
        settings.increaseGpuPerformance,
        remainingTurboSeconds
    ) {
        val ramHeadroom = (100 - telemetry.ramUsedPercent).coerceIn(10, 95)
        val tempBonus = when {
            telemetry.batteryTempCelsius <= 35f -> 15
            telemetry.batteryTempCelsius <= 39f -> 8
            telemetry.batteryTempCelsius <= 42f -> 2
            else -> -8
        }
        val modeBonus = when (settings.cpuMode) {
            CpuMode.MAX_PERFORMANCE -> 26
            CpuMode.ACCELERATION -> 18
            CpuMode.BALANCED -> 10
            CpuMode.ENERGY_SAVING -> 0
        }
        val turboBonus = (if (settings.turboXMode) 10 else 0) +
            (if (settings.increaseGpuPerformance) 8 else 0) +
            (if (remainingTurboSeconds > 0L) 6 else 0)
        (ramHeadroom * 0.45f + tempBonus + modeBonus + turboBonus).toInt().coerceIn(12, 100)
    }

    val entranceAlphaState = animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = if (renderProfile.isLite) 160 else 360, easing = FastOutSlowInEasing),
        label = "cockpit_entrance_alpha"
    )
    val entranceOffsetYState = animateFloatAsState(
        targetValue = if (entered) 0f else if (renderProfile.isLite) 0f else 18f,
        animationSpec = if (renderProfile.useSpringAnimations) {
            spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        } else {
            tween(durationMillis = if (renderProfile.isLite) 140 else 300, easing = FastOutSlowInEasing)
        },
        label = "cockpit_entrance_y"
    )
    val isOverlayOccluded = isControlCenterOpen || editingVideoGame != null || showTourDialog

    BackHandler {
        when {
            editingVideoGame != null -> {
                onPlayUiSfx(false)
                editingVideoGame = null
                cardVideoErrorText = null
            }
            isControlCenterOpen -> {
                onPlayUiSfx(false)
                isControlCenterOpen = false
            }
            activeTab != XSpaceCockpitTab.PERFORMANCE && activeTab != XSpaceCockpitTab.GAMES -> {
                onPlayUiSfx(false)
                activeTab = XSpaceCockpitTab.PERFORMANCE
            }
            else -> {
                onPlayUiSfx(false)
                onBack()
            }
        }
    }

    Box(
        modifier = Modifier
            .testTag("turbo_x_gaming_panel_root")
            .fillMaxSize()
            .background(CockpitVoid)
    ) {
        // Cached GPU Carbon Hex-Grid + optional low-cost ember layer (paused when occluded/backgrounded)
        XSpaceHexEmberBackdrop(
            animateVisuals = animateVisuals,
            renderProfile = renderProfile,
            isPaused = isOverlayOccluded || !isLifecycleResumed
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .graphicsLayer {
                    // Deferred reads inside graphicsLayer => ZERO root recompositions during entrance!
                    alpha = entranceAlphaState.value
                    translationY = entranceOffsetYState.value
                }
        ) {
            val compactHeight = maxHeight < 395.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Rail: Turbo X Logo + X Game Space | 4 Skewed Tabs | Energy + Battery + Clock + Power
                XSpaceTopRail(
                    activeTab = activeTab,
                    clockText = clockText,
                    telemetry = telemetry,
                    remainingTurboSeconds = remainingTurboSeconds,
                    turboCoins = settings.turboCoins,
                    vipActive = settings.isVipCurrentlyActive(),
                    onSelectTab = { tab ->
                        onPlayUiSfx(false)
                        activeTab = tab
                    },
                    onAddTurboTime = {
                        onPlayUiSfx(false)
                        onAddTurboTime()
                    },
                    onExit = {
                        onPlayUiSfx(false)
                        onBack()
                    }
                )

                // Center Adaptive Zone: Smooth GPU-friendly switch across cockpit tabs
                val tabMs = renderProfile.transitionDurationMs
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        if (renderProfile.isLite) {
                            fadeIn(tween(tabMs)) togetherWith fadeOut(tween((tabMs - 20).coerceAtLeast(70)))
                        } else {
                            (fadeIn(tween(tabMs, easing = FastOutSlowInEasing)) +
                                slideInVertically(tween(tabMs, easing = FastOutSlowInEasing)) { it / 20 }) togetherWith
                                (fadeOut(tween((tabMs - 40).coerceAtLeast(100))) +
                                    slideOutVertically(tween((tabMs - 40).coerceAtLeast(100))) { -it / 20 })
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    label = "xspace_center_tab_content"
                ) { tab ->
                    when (tab) {
                        XSpaceCockpitTab.GAMES, XSpaceCockpitTab.PERFORMANCE -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                XSpaceGameCarousel(
                                    addedGames = addedGames,
                                    selectedGamePackage = selectedGame?.packageName,
                                    totalUsageMinutes = settings.totalUsageMinutes,
                                    compactHeight = compactHeight,
                                    peekAppIcon = peekAppIcon,
                                    loadAppIconAsync = loadAppIconAsync,
                                    onSelectGame = { pkg ->
                                        onPlayUiSfx(false)
                                        onSelectGame(pkg)
                                    },
                                    onOpenGameTools = {
                                        onPlayUiSfx(true)
                                        selectedCategory = ControlCenterCategory.ALL
                                        isControlCenterOpen = true
                                    },
                                    onNavigateAddApps = {
                                        onPlayUiSfx(false)
                                        onNavigateAddApps()
                                    },
                                    gameCardVideos = gameCardVideos,
                                    onEditGameCard = { game ->
                                        onPlayUiSfx(true)
                                        cardVideoErrorText = null
                                        editingVideoGame = game
                                    },
                                    renderProfile = renderProfile,
                                    isOccluded = isOverlayOccluded || !isLifecycleResumed
                                )
                            }
                        }

                        XSpaceCockpitTab.BATTERY -> {
                            XSpaceBatteryThermalTabPanel(
                                settings = settings,
                                telemetry = telemetry,
                                onSelectCpuMode = { mode ->
                                    onPlayUiSfx(true)
                                    onSelectCpuMode(mode)
                                },
                                onApplyPreset = { preset ->
                                    onPlayUiSfx(true)
                                    onApplyXSpacePreset(preset)
                                }
                            )
                        }

                        XSpaceCockpitTab.CONTROLS -> {
                            XSpaceControlsTabPanel(
                                brightnessFraction = brightnessFraction,
                                volumeFraction = volumeFraction,
                                onBrightnessChange = onBrightnessChange,
                                onVolumeChange = onVolumeChange,
                                onNavigateAddApps = {
                                    onPlayUiSfx(false)
                                    onNavigateAddApps()
                                },
                                onNavigatePermissions = {
                                    onPlayUiSfx(false)
                                    onNavigatePermissions()
                                },
                                onNavigateSettings = {
                                    onPlayUiSfx(false)
                                    onNavigateSettings()
                                },
                                onOpenTour = {
                                    onPlayUiSfx(false)
                                    showTourDialog = true
                                },
                                onOpenControlCenter = {
                                    onPlayUiSfx(true)
                                    selectedCategory = ControlCenterCategory.ALL
                                    isControlCenterOpen = true
                                }
                            )
                        }
                    }
                }

                // Bottom Deck: Game Title + Skewed LAUNCH + Control Center + PERFORM | 3 Telemetry Cards
                XSpaceBottomTelemetryDeck(
                    selectedGame = selectedGame,
                    performPercent = performPercent,
                    remainingTurboSeconds = remainingTurboSeconds,
                    telemetry = telemetry,
                    telemetryHistory = telemetryHistory,
                    onLaunchClick = {
                        onPlayUiSfx(true)
                        onBoostAndLaunch()
                    },
                    onOpenControlCenter = {
                        onPlayUiSfx(true)
                        selectedCategory = ControlCenterCategory.ALL
                        isControlCenterOpen = true
                    },
                    onRunPingTest = {
                        onPlayUiSfx(false)
                        onRunPingTest()
                    },
                    launchCoinCost = com.example.data.computeGameLaunchCoinCost(
                        settings.cpuMode,
                        settings.isVipCurrentlyActive()
                    )
                )
            }
        }

        // Slide-up Categorized Control Center Sheet (Screenshot 2!)
        XSpaceControlCenterOverlay(
            visible = isControlCenterOpen,
            selectedCategory = selectedCategory,
            onSelectCategory = { cat ->
                onPlayUiSfx(false)
                selectedCategory = cat
            },
            settings = settings,
            telemetry = telemetry,
            hyperPerfState = hyperPerfState,
            autoBrightness = autoBrightness,
            autoRotate = autoRotate,
            isOverlayServiceRunning = isOverlayServiceRunning,
            onDismiss = {
                onPlayUiSfx(false)
                isControlCenterOpen = false
            },
            onToggleTurboX = {
                onPlayUiSfx(true)
                onToggleTurboX()
            },
            onToggleGpuBoost = {
                onPlayUiSfx(true)
                onToggleGpuBoost()
            },
            onCycleFrameRate = {
                onPlayUiSfx(false)
                onCycleFrameRate()
            },
            onToggleSystemRefreshLock = { enabled ->
                onPlayUiSfx(true)
                onToggleSystemRefreshLock(enabled)
            },
            onBoostRam = {
                onPlayUiSfx(true)
                onBoostRam()
            },
            onClearCache = {
                onPlayUiSfx(false)
                onClearCache()
            },
            onToggleOverlayService = {
                onPlayUiSfx(true)
                onToggleOverlayService()
            },
            onOpenInAppOverlay = {
                onPlayUiSfx(false)
                onOpenInAppOverlay()
            },
            onCycleCrosshair = {
                onPlayUiSfx(false)
                onCycleCrosshair()
            },
            onCycleScreenColor = {
                onPlayUiSfx(false)
                onCycleScreenColor()
            },
            onToggleActiveInfo = {
                onPlayUiSfx(false)
                onToggleActiveInfo()
            },
            onRunPingTest = {
                onPlayUiSfx(false)
                onRunPingTest()
            },
            onOpenProStudio = onOpenProStudio,
            onNavigateHyperLab = onNavigateHyperLab,
            onCycleEqPreset = {
                onPlayUiSfx(false)
                onCycleEqPreset()
            },
            onToggleXSpaceUiSound = {
                onPlayUiSfx(false)
                onToggleXSpaceUiSound()
            },
            onToggleDnd = {
                onPlayUiSfx(false)
                onToggleDnd()
            },
            onToggleNoNotif = {
                onPlayUiSfx(false)
                onToggleNoNotif()
            },
            onToggleAutoBrightness = {
                onPlayUiSfx(false)
                onToggleAutoBrightness()
            },
            onToggleAutoRotate = {
                onPlayUiSfx(false)
                onToggleAutoRotate()
            },
            renderProfile = renderProfile
        )

        // Status toast matching cockpit flame styling
        AnimatedVisibility(
            visible = statusMessage != null,
            enter = slideInVertically(
                initialOffsetY = { -it },
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(160)) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 56.dp)
        ) {
            if (statusMessage != null) {
                val toastShape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)
                Surface(
                    color = CockpitSurfaceElevated.copy(alpha = 0.96f),
                    shape = toastShape,
                    shadowElevation = 10.dp,
                    modifier = Modifier.border(1.dp, CockpitFlame, toastShape)
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CockpitText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (editingVideoGame != null) {
            val targetGame = editingVideoGame!!
            val targetConfig = gameCardVideos[targetGame.packageName]
            EditGameCardVideoDialog(
                game = targetGame,
                iconBitmap = peekAppIcon(targetGame.packageName),
                currentConfig = targetConfig,
                isCopying = isCopyingCardVideo,
                errorText = cardVideoErrorText,
                onPickVideo = {
                    onPlayUiSfx(true)
                    cardVideoErrorText = null
                    pickCardVideoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                onSelectRotation = { rotation ->
                    onPlayUiSfx(false)
                    onSetGameCardVideoRotation(targetGame.packageName, rotation)
                },
                onRemoveVideo = {
                    onPlayUiSfx(false)
                    val pathToDelete = targetConfig?.path
                    onSetGameCardVideo(targetGame.packageName, null)
                    if (!pathToDelete.isNullOrBlank()) {
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                deleteManagedGameCardVideoFile(context, pathToDelete)
                            }
                        }
                    }
                    cardVideoErrorText = null
                },
                onOpenControlCenter = {
                    onPlayUiSfx(true)
                    editingVideoGame = null
                    cardVideoErrorText = null
                    selectedCategory = ControlCenterCategory.ALL
                    isControlCenterOpen = true
                },
                onDismiss = {
                    onPlayUiSfx(false)
                    editingVideoGame = null
                    cardVideoErrorText = null
                }
            )
        }

        if (showTourDialog) {
            XSpaceTourDialog(
                language = settings.tutorialLanguage,
                onSelectLanguage = onSelectTutorialLanguage,
                onComplete = {
                    showTourDialog = false
                    onCompleteXSpaceTour()
                }
            )
        }
    }
}
