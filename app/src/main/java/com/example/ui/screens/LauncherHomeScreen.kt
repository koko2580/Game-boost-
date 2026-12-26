package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ads.UnityAdsBannerBar
import com.example.data.CpuMode
import com.example.data.GameSessionRecord
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.InstalledAppInfo
import com.example.data.PermissionStatus
import com.example.data.StorageRamHealthSnapshot
import com.example.data.TelemetryHistorySample
import com.example.data.TutorialCatalog
import com.example.data.TutorialLanguage
import com.example.data.ChargingGuardSnapshot
import com.example.data.GameLibraryLayoutMode
import com.example.data.NetworkRadarSnapshot
import com.example.data.PerGameCustomMeta
import com.example.data.ThermalPredictionSnapshot
import com.example.data.UserProfileEngine
import com.example.data.UserProfileStatsSnapshot
import com.example.data.WallpaperTheme
import com.example.data.XSpacePreset
import com.example.firebase.CloudSyncUiState
import com.example.ui.components.CloudAnnouncementBanner
import com.example.ui.components.CloudSyncPromptChip
import androidx.compose.material.icons.rounded.AutoAwesome
import com.example.ui.components.GameCustomMetaDialog
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.components.Update13CommandBannerCard
import com.example.ui.components.Update13InteractiveGameLibrary
import com.example.ui.components.EsportsTurbineRotor
import com.example.ui.components.HoldToBoostLaunchButton
import com.example.ui.components.InteractiveSpinReactorDial
import com.example.ui.components.LiveTelemetrySparklineCard
import com.example.ui.components.MechaParallaxHudBackground
import com.example.ui.components.PerspectiveGameDeck
import com.example.ui.components.ProTacticalLaunchStrip
import com.example.ui.components.ProToolkitStudioTab
import com.example.ui.components.QuickDrawGesturePill
import com.example.ui.components.QuickDrawToolDockSheet
import com.example.ui.components.SpotlightCoachmarkOverlay
import com.example.ui.components.ThermalAmbientState
import com.example.ui.components.ThermalZoneBadge
import com.example.ui.components.TurboXLogoMark
import com.example.ui.components.computeThermalAmbientState
import com.example.ui.components.cpuModeColor
import com.example.ui.components.deriveGameAccentColor
import com.example.ui.components.formatCompactTurboClock
import com.example.ui.components.glassmorphicHoloCard
import com.example.ui.components.rememberGyroParallaxOffset
import com.example.ui.components.rememberTurboFlingBehavior
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LocalTurboAccent
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LauncherHomeScreen(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    permissions: PermissionStatus,
    addedGames: List<InstalledAppInfo>,
    sessionHistory: List<GameSessionRecord>,
    remainingTurboSeconds: Long,
    statusMessage: String?,
    isOverlayServiceRunning: Boolean,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectGame: (String) -> Unit,
    onStartPlay: () -> Unit,
    onAddTurboTimeClick: () -> Unit,
    onToggleOverlayService: () -> Unit,
    onNavigateAddApps: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigatePermissions: () -> Unit,
    onBoostRam: () -> Unit,
    onRunPingTest: () -> Unit,
    onSelectCpuMode: (CpuMode) -> Unit,
    onSelectWallpaperTheme: (WallpaperTheme, String?) -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateXGameSpace: () -> Unit = {},
    onNavigateSuperPerf: () -> Unit = {},
    storageHealth: StorageRamHealthSnapshot = StorageRamHealthSnapshot(),
    onOpenProStudio: (ProToolkitStudioTab) -> Unit = {},
    telemetryHistory: List<TelemetryHistorySample> = emptyList(),
    onHoldBoostAndLaunch: () -> Unit = onStartPlay,
    hyperPerfState: HyperPerfUiState = HyperPerfUiState(),
    onNavigateHyperLab: () -> Unit = {},
    onOpenTutorialCenter: () -> Unit = {},
    showSpotlightCoachmarks: Boolean = false,
    onCompleteSpotlightCoachmarks: () -> Unit = {},
    onSelectTutorialLanguage: (TutorialLanguage) -> Unit = {},
    onNavigatePlugins: () -> Unit = {},
    thermalPrediction: ThermalPredictionSnapshot = ThermalPredictionSnapshot(),
    chargingGuard: ChargingGuardSnapshot = ChargingGuardSnapshot(),
    networkRadar: NetworkRadarSnapshot = NetworkRadarSnapshot(),
    perGameCustomMeta: Map<String, PerGameCustomMeta> = emptyMap(),
    onSelectGameLibraryLayout: (GameLibraryLayoutMode) -> Unit = {},
    onSaveGameCustomMeta: (String, String, Long) -> Unit = { _, _, _ -> },
    onNavigateUpdate13Hub: () -> Unit = {},
    onNavigateUpdate14Studio: () -> Unit = {},
    lowRamMode: Boolean = settings.lowRamOverlayMode || settings.v13UltraLiteUi,
    allowAdBanner: Boolean = true,
    cloudState: CloudSyncUiState = CloudSyncUiState(),
    onCloudSignIn: () -> Unit = {},
    onDismissCloudAnnouncement: (Long) -> Unit = {},
    onDismissCloudSignInPrompt: () -> Unit = {},
    profileStats: UserProfileStatsSnapshot = UserProfileStatsSnapshot(),
    onNavigateProfile: () -> Unit = {}
) {
    val palette = LocalTurboAccent.current
    var selectedBottomTab by remember { mutableIntStateOf(0) } // 0 = Cockpit, 1 = Telemetry
    var showWallpaperDialog by remember { mutableStateOf(false) }
    var showQuickDrawDock by remember { mutableStateOf(false) }
    var editingGameMetaTarget by remember { mutableStateOf<Pair<InstalledAppInfo, PerGameCustomMeta?>?>(null) }
    val spotlightBounds = remember { mutableStateMapOf<String, Rect>() }
    var homeContainerOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
    var homeContainerHeightPx by remember { mutableFloatStateOf(0f) }
    var spotlightStepIndex by remember(showSpotlightCoachmarks) { mutableIntStateOf(0) }
    var isWideLayout by remember { mutableStateOf(false) }
    val portraitCockpitScrollState = rememberScrollState()
    val wideHeroScrollState = rememberScrollState()

    LaunchedEffect(showSpotlightCoachmarks) {
        if (showSpotlightCoachmarks) {
            selectedBottomTab = 0
            wideHeroScrollState.animateScrollTo(0)
        }
    }

    var currentClock by remember { mutableStateOf(formatClock()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentClock = formatClock()
            delay(15_000L)
        }
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2800L)
            onDismissStatus()
        }
    }

    val selectedGame = addedGames.find { it.packageName == settings.selectedGamePackage }
        ?: addedGames.firstOrNull()
    val selectedGameIcon by produceState<ImageBitmap?>(
        initialValue = selectedGame?.let { peekAppIcon(it.packageName) },
        key1 = selectedGame?.packageName
    ) {
        val pkg = selectedGame?.packageName
        value = if (pkg != null) {
            peekAppIcon(pkg) ?: loadAppIconAsync(pkg)
        } else {
            null
        }
    }

    val selectedGameAccent = remember(
        selectedGame?.packageName,
        if (lowRamMode) null else selectedGameIcon,
        palette.accent,
        lowRamMode
    ) {
        deriveGameAccentColor(
            selectedGame?.packageName,
            if (lowRamMode) null else selectedGameIcon,
            palette.accent
        )
    }
    val modeGlowColor = cpuModeColor(settings.cpuMode, selectedGameAccent)
    val thermalAmbient = remember(
        telemetry.batteryTempCelsius,
        settings.cpuMode,
        selectedGameAccent,
        settings.turboXMode
    ) {
        computeThermalAmbientState(
            tempCelsius = telemetry.batteryTempCelsius,
            cpuMode = settings.cpuMode,
            baseAccent = selectedGameAccent,
            isBoosting = settings.turboXMode
        )
    }
    val gyroParallax = rememberGyroParallaxOffset(
        enabled = settings.gyroParallaxEnabled && !lowRamMode
    )

    val context = LocalContext.current
    val customWallpaperBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = settings.customWallpaperUri,
        key2 = settings.wallpaperTheme
    ) {
        value = if (settings.wallpaperTheme == WallpaperTheme.CUSTOM && settings.customWallpaperUri != null) {
            withContext(Dispatchers.IO) {
                decodeSampledWallpaper(context, Uri.parse(settings.customWallpaperUri), maxDimensionPx = 1280)
            }
        } else {
            null
        }
    }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (showSpotlightCoachmarks && coords.isAttached) {
                    homeContainerOffsetInRoot = coords.positionInRoot()
                    homeContainerHeightPx = coords.size.height.toFloat()
                }
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianVoid,
                        Color(0xFF0A0F1B),
                        ObsidianVoid
                    )
                )
            )
    ) {
        // #4 Mecha HUD Gyro Parallax Grid + #7 Thermal Reactive Ambient Glow
        MechaParallaxHudBackground(
            ambient = thermalAmbient,
            parallaxOffset = gyroParallax,
            animateVisuals = settings.homeAnimation && !lowRamMode
        )

        customWallpaperBitmap?.let { wallpaper ->
            Image(
                bitmap = wallpaper,
                contentDescription = "Custom launcher background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.30f)
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWide = maxWidth >= 520.dp
            val isNarrowPortrait = maxWidth < 395.dp
            val isCompactHeight = maxHeight < 500.dp
            val inlineHeaderTabs = isWide && isCompactHeight
            val showHeaderClock = maxWidth >= 740.dp || !inlineHeaderTabs
            val showHeaderSecondaryShortcuts = maxWidth >= 760.dp || !inlineHeaderTabs
            LaunchedEffect(isWide) {
                isWideLayout = isWide
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // ORIGINAL TURBO X HEADER BAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isCompactHeight) 12.dp else 16.dp,
                            vertical = if (isCompactHeight) 2.dp else 7.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
                    ) {
                        TurboXLogoMark(
                            accentColor = palette.accent,
                            modifier = Modifier.size(if (isCompactHeight) 30.dp else 38.dp)
                        )
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
                                        append("TURBO ")
                                    }
                                    withStyle(SpanStyle(color = palette.accent, fontWeight = FontWeight.Bold)) {
                                        append("X")
                                    }
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontSize = if (isCompactHeight) 20.sp else if (isWide) 25.sp else 22.sp,
                                    letterSpacing = 1.2.sp
                                )
                            )
                            if (!inlineHeaderTabs) {
                                Text(
                                    text = "PRECISION ENGINE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.5.sp
                                    ),
                                    color = TextMuted
                                )
                            }
                        }

                        if (isWide) {
                            HeaderStatusCluster(
                                clock = currentClock,
                                telemetry = telemetry,
                                remainingTurboSeconds = remainingTurboSeconds,
                                accentColor = palette.accent,
                                compact = isCompactHeight,
                                showClock = showHeaderClock,
                                onAddTimeClick = onAddTurboTimeClick
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (inlineHeaderTabs) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MidnightSurface.copy(alpha = 0.94f))
                                    .border(1.dp, CyberBorder.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                                    .padding(2.5.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CockpitNavPill(
                                    title = "Cockpit",
                                    icon = Icons.Rounded.Dashboard,
                                    selected = selectedBottomTab == 0,
                                    accentColor = palette.accent,
                                    compact = true,
                                    onClick = { selectedBottomTab = 0 },
                                    testTag = "tab_lobby",
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                CockpitNavPill(
                                    title = "Telemetry",
                                    icon = Icons.Rounded.Analytics,
                                    selected = selectedBottomTab == 1,
                                    accentColor = palette.accent,
                                    compact = true,
                                    onClick = { selectedBottomTab = 1 },
                                    testTag = "tab_database",
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                            HeaderCircleButton(
                                icon = Icons.Rounded.SportsEsports,
                                description = "X-Game Space",
                                badgeDotColor = palette.accent,
                                compact = true,
                                onClick = onNavigateXGameSpace,
                                testTag = "tab_x_game_space",
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    if (showSpotlightCoachmarks && coords.isAttached) {
                                        spotlightBounds["x_game_space"] = coords.boundsInRoot()
                                    }
                                }
                            )
                            HeaderCircleButton(
                                icon = Icons.Rounded.Person,
                                description = "User Profile",
                                badgeDotColor = if (cloudState.signedIn) EmeraldActive else CyberAmber,
                                compact = true,
                                onClick = onNavigateProfile,
                                testTag = "profile_header_btn"
                            )
                        }

                        val allPermsOk = permissions.allGranted
                        HeaderCircleButton(
                            icon = Icons.Rounded.Security,
                            description = "Permissions",
                            badgeDotColor = if (allPermsOk) EmeraldActive else CyberAmber,
                            compact = isCompactHeight,
                            onClick = onNavigatePermissions,
                            testTag = "permissions_button"
                        )
                        HeaderCircleButton(
                            icon = Icons.Rounded.Brush,
                            description = "Wallpaper and Theme",
                            compact = isCompactHeight,
                            onClick = { showWallpaperDialog = true },
                            testTag = "wallpaper_button"
                        )
                        if (isWide && showHeaderSecondaryShortcuts) {
                            HeaderCircleButton(
                                icon = Icons.Rounded.AutoAwesome,
                                description = "Turbo X 1.3 Command Hub",
                                badgeDotColor = palette.accent,
                                compact = isCompactHeight,
                                onClick = onNavigateUpdate13Hub,
                                testTag = "open_update13_hub_btn"
                            )
                            HeaderCircleButton(
                                icon = Icons.Rounded.Extension,
                                description = "Turbo Plugins",
                                badgeDotColor = if (settings.enabledPluginIds.isNotEmpty()) EmeraldActive else null,
                                compact = isCompactHeight,
                                onClick = onNavigatePlugins,
                                testTag = "plugins_button"
                            )
                        }
                        HeaderCircleButton(
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            description = "Tutorials & Starter Missions",
                            badgeDotColor = if (settings.hasCompletedWelcomeTutorial && settings.addedGamePackages.isNotEmpty() && settings.totalBoostCount > 0) null else CyberAmber,
                            compact = isCompactHeight,
                            onClick = onOpenTutorialCenter,
                            testTag = "tutorial_center_button"
                        )
                        HeaderCircleButton(
                            icon = Icons.Rounded.Settings,
                            description = "Settings",
                            compact = isCompactHeight,
                            onClick = onNavigateSettings,
                            testTag = "settings_button"
                        )
                    }
                }

                // Balanced Status Strip for Portrait Phones
                if (!isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderStatusCluster(
                            clock = currentClock,
                            telemetry = telemetry,
                            remainingTurboSeconds = remainingTurboSeconds,
                            accentColor = palette.accent,
                            fillWidth = true,
                            onAddTimeClick = onAddTurboTimeClick
                        )
                    }
                }

                // Remote Admin Notice Banner (only when signed in & enabled) or optional Cloud Sync prompt
                val activeAnnouncement = cloudState.config?.takeIf { cfg ->
                    cfg.announcementEnabled &&
                        (cfg.announcementTitle.isNotBlank() || cfg.announcementBody.isNotBlank()) &&
                        cfg.announcementVersion != cloudState.dismissedAnnouncementVersion
                }
                if (activeAnnouncement != null) {
                    CloudAnnouncementBanner(
                        config = activeAnnouncement,
                        onDismiss = { onDismissCloudAnnouncement(activeAnnouncement.announcementVersion) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                } else if (cloudState.firebaseAvailable && !cloudState.signedIn && !cloudState.dismissedSignInPrompt) {
                    CloudSyncPromptChip(
                        authBusy = cloudState.authBusy,
                        onSignInClick = onCloudSignIn,
                        onDismiss = onDismissCloudSignInPrompt,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // MAIN ANIMATED BODY AREA
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = selectedBottomTab,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                initialOffsetX = { dir * (it / 5) }
                            ) + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(
                                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                                    targetOffsetX = { -dir * (it / 6) }
                                ) + fadeOut(tween(180)))
                        },
                        label = "main_tab_transition"
                    ) { tabIndex ->
                        if (tabIndex == 0) {
                            // COCKPIT TAB
                            if (isWide) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            horizontal = 16.dp,
                                            vertical = if (isCompactHeight) 2.dp else 6.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 16.dp)
                                ) {
                                    // Left Game Dock
                                    Column(
                                        modifier = Modifier
                                            .width(if (isCompactHeight) 196.dp else 248.dp)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        GameDockList(
                                            games = addedGames,
                                            selectedPackage = selectedGame?.packageName,
                                            accentColor = palette.accent,
                                            compact = isCompactHeight,
                                            lowRamMode = lowRamMode,
                                            peekAppIcon = peekAppIcon,
                                            loadAppIconAsync = loadAppIconAsync,
                                            onSelectGame = onSelectGame,
                                            onAddGames = onNavigateAddApps,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))
                                        AddGameSquareButton(
                                            label = "Add Games",
                                            compact = isCompactHeight,
                                            onClick = onNavigateAddApps,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .onGloballyPositioned { coords ->
                                                    if (showSpotlightCoachmarks && coords.isAttached) {
                                                        spotlightBounds["add_game"] = coords.boundsInRoot()
                                                    }
                                                }
                                        )
                                    }

                                    // Center Flagship Cockpit Hero Card + Right Action Deck
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .verticalScroll(wideHeroScrollState),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CockpitHeroCard(
                                                selectedGame = selectedGame,
                                                selectedGameIcon = selectedGameIcon,
                                                settings = settings,
                                                telemetry = telemetry,
                                                thermalAmbient = thermalAmbient,
                                                glowColor = modeGlowColor,
                                                secondaryColor = palette.secondaryGlow,
                                                compact = isCompactHeight,
                                                remainingTurboSeconds = remainingTurboSeconds,
                                                onSelectCpuMode = onSelectCpuMode,
                                                onBoostRam = onBoostRam,
                                                onRunPingTest = onRunPingTest,
                                                onAddGames = onNavigateAddApps,
                                                oneTapButtonModifier = Modifier.onGloballyPositioned { coords ->
                                                    if (showSpotlightCoachmarks && coords.isAttached) {
                                                        spotlightBounds["one_tap_boost"] = coords.boundsInRoot()
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        StartPlayButtonCluster(
                                            accentColor = selectedGameAccent,
                                            accentDeep = palette.accentDeep,
                                            remainingTurboSeconds = remainingTurboSeconds,
                                            compact = isCompactHeight,
                                            fullWidth = false,
                                            onStartPlay = onStartPlay,
                                            onHoldBoostAndLaunch = onHoldBoostAndLaunch,
                                            onOpenSuperPerf = onNavigateSuperPerf,
                                            onOpenHyperLab = onNavigateHyperLab,
                                            launchButtonModifier = Modifier.onGloballyPositioned { coords ->
                                                if (showSpotlightCoachmarks && coords.isAttached) {
                                                    spotlightBounds["reactor_launch"] = coords.boundsInRoot()
                                                }
                                            }
                                        )
                                    }
                                }
                            } else {
                                // Portrait Adaptive Cockpit (Unified Smooth Scroll — Zero Half-Cut Cards)
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(portraitCockpitScrollState, flingBehavior = rememberTurboFlingBehavior())
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CockpitHeroCard(
                                        selectedGame = selectedGame,
                                        selectedGameIcon = selectedGameIcon,
                                        settings = settings,
                                        telemetry = telemetry,
                                        thermalAmbient = thermalAmbient,
                                        glowColor = modeGlowColor,
                                        secondaryColor = palette.secondaryGlow,
                                        narrowPortrait = isNarrowPortrait,
                                        remainingTurboSeconds = remainingTurboSeconds,
                                        onSelectCpuMode = onSelectCpuMode,
                                        onBoostRam = onBoostRam,
                                        onRunPingTest = onRunPingTest,
                                        onAddGames = onNavigateAddApps,
                                        oneTapButtonModifier = Modifier.onGloballyPositioned { coords ->
                                            if (showSpotlightCoachmarks && coords.isAttached) {
                                                spotlightBounds["one_tap_boost"] = coords.boundsInRoot()
                                            }
                                        },
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                    )

                                    StartPlayButtonCluster(
                                        accentColor = selectedGameAccent,
                                        accentDeep = palette.accentDeep,
                                        remainingTurboSeconds = remainingTurboSeconds,
                                        fullWidth = true,
                                        onStartPlay = onStartPlay,
                                        onHoldBoostAndLaunch = onHoldBoostAndLaunch,
                                        onOpenSuperPerf = onNavigateSuperPerf,
                                        onOpenHyperLab = onNavigateHyperLab,
                                        launchButtonModifier = Modifier.onGloballyPositioned { coords ->
                                            if (showSpotlightCoachmarks && coords.isAttached) {
                                                spotlightBounds["reactor_launch"] = coords.boundsInRoot()
                                            }
                                        },
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                    )

                                    // Interactive Game Library Switcher (#3 Banner / Grid / 3D Carousel + Custom Game Card)
                                    if (addedGames.isEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .widthIn(max = 520.dp)
                                                .fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AddGameSquareButton(
                                                onClick = onNavigateAddApps,
                                                modifier = Modifier.onGloballyPositioned { coords ->
                                                    if (showSpotlightCoachmarks && coords.isAttached) {
                                                        spotlightBounds["add_game"] = coords.boundsInRoot()
                                                    }
                                                }
                                            )
                                            val emptyDeckShape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(52.dp)
                                                    .clip(emptyDeckShape)
                                                    .background(CyberSlate.copy(alpha = 0.65f))
                                                    .border(1.dp, CyberBorder.copy(alpha = 0.6f), emptyDeckShape)
                                                    .clickable { onNavigateAddApps() }
                                                    .padding(horizontal = 14.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(
                                                    text = "Tap + to add games to Turbo X",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .widthIn(max = 520.dp)
                                                .fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AddGameSquareButton(
                                                onClick = onNavigateAddApps,
                                                modifier = Modifier
                                                    .padding(top = 6.dp)
                                                    .onGloballyPositioned { coords ->
                                                        if (showSpotlightCoachmarks && coords.isAttached) {
                                                            spotlightBounds["add_game"] = coords.boundsInRoot()
                                                        }
                                                    }
                                            )
                                            Update13InteractiveGameLibrary(
                                                games = addedGames,
                                                selectedPackage = selectedGame?.packageName,
                                                layoutMode = settings.v13GameLibraryLayout,
                                                customMetaMap = perGameCustomMeta,
                                                accentColor = selectedGameAccent,
                                                lowRamMode = lowRamMode,
                                                peekAppIcon = peekAppIcon,
                                                loadAppIconAsync = loadAppIconAsync,
                                                onSelectLayoutMode = onSelectGameLibraryLayout,
                                                onSelectGame = onSelectGame,
                                                onEditGameMeta = { app, meta ->
                                                    editingGameMetaTarget = app to meta
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    ProTacticalLaunchStrip(
                                        settings = settings,
                                        storageHealth = storageHealth,
                                        accentColor = selectedGameAccent,
                                        compact = false,
                                        onOpenStudio = onOpenProStudio,
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                    )

                                    Update13CommandBannerCard(
                                        thermalPrediction = thermalPrediction,
                                        chargingGuard = chargingGuard,
                                        networkRadar = networkRadar,
                                        accentColor = selectedGameAccent,
                                        ultraLite = lowRamMode,
                                        onOpenCommandHub = onNavigateUpdate13Hub,
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                    )

                                    val pluginsCardShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)
                                    Row(
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                            .testTag("open_update14_studio_btn")
                                            .minimumInteractiveComponentSize()
                                            .clip(pluginsCardShape)
                                            .background(MidnightSurface.copy(alpha = 0.92f))
                                            .border(1.dp, ElectricCyan.copy(alpha = 0.65f), pluginsCardShape)
                                            .clickable { onNavigateUpdate14Studio() }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = "Turbo X 1.4 Pro Studio",
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(18.dp)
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
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                            .testTag("open_plugins_btn")
                                            .minimumInteractiveComponentSize()
                                            .clip(pluginsCardShape)
                                            .background(MidnightSurface.copy(alpha = 0.90f))
                                            .border(1.dp, EmeraldBright.copy(alpha = 0.55f), pluginsCardShape)
                                            .clickable { onNavigatePlugins() }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Extension,
                                                contentDescription = "Turbo Plugins",
                                                tint = EmeraldBright,
                                                modifier = Modifier.size(18.dp)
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

                                    GamerProfileQuickCard(
                                        settings = settings,
                                        cloudState = cloudState,
                                        profileStats = profileStats,
                                        onOpenProfile = onNavigateProfile,
                                        testTag = "open_profile_card_btn",
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                    )

                                    QuickDrawGesturePill(
                                        accentColor = selectedGameAccent,
                                        onOpenQuickDock = { showQuickDrawDock = true },
                                        fullWidth = true,
                                        modifier = Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth()
                                            .onGloballyPositioned { coords ->
                                                if (showSpotlightCoachmarks && coords.isAttached) {
                                                    spotlightBounds["quick_draw_pill"] = coords.boundsInRoot()
                                                }
                                            }
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                            }
                        } else {
                            // TELEMETRY TAB
                            TelemetryPageContent(
                                settings = settings,
                                telemetry = telemetry,
                                telemetryHistory = telemetryHistory,
                                sessionHistory = sessionHistory,
                                remainingTurboSeconds = remainingTurboSeconds,
                                isOverlayRunning = isOverlayServiceRunning,
                                isWide = isWide,
                                isCompactHeight = isCompactHeight,
                                storageHealth = storageHealth,
                                hyperPerfState = hyperPerfState,
                                onAddTurboTime = onAddTurboTimeClick,
                                onBoostRam = onBoostRam,
                                onRunPingTest = onRunPingTest,
                                onToggleOverlayService = onToggleOverlayService,
                                onOpenProStudio = onOpenProStudio,
                                onNavigateHyperLab = onNavigateHyperLab,
                                cloudState = cloudState,
                                profileStats = profileStats,
                                onOpenProfile = onNavigateProfile
                            )
                        }
                    }

                    // Smooth Animated Status Banner
                    androidx.compose.animation.AnimatedVisibility(
                        visible = statusMessage != null,
                        enter = slideInVertically(
                            initialOffsetY = { -it },
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                        ) + fadeIn(tween(180)),
                        exit = slideOutVertically(
                            targetOffsetY = { -it },
                            animationSpec = tween(160)
                        ) + fadeOut(tween(150)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp, start = 16.dp, end = 16.dp)
                    ) {
                        if (statusMessage != null) {
                            Surface(
                                color = CyberElevated.copy(alpha = 0.96f),
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = 8.dp,
                                modifier = Modifier.border(1.dp, palette.accent.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                            ) {
                                Text(
                                    text = statusMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                // BOTTOM FLOATING PILL NAVIGATION BAR (Portrait & Tablets; Landscape phones show inline in Header)
                if (!inlineHeaderTabs) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = if (isNarrowPortrait) 10.dp else 16.dp,
                                vertical = if (isCompactHeight) 2.dp else 4.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 500.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(26.dp))
                                .background(MidnightSurface.copy(alpha = 0.94f))
                                .border(1.dp, CyberBorder.copy(alpha = 0.8f), RoundedCornerShape(26.dp))
                                .padding(if (isCompactHeight || isNarrowPortrait) 3.dp else 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (isNarrowPortrait) 3.dp else 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CockpitNavPill(
                                title = "Cockpit",
                                icon = Icons.Rounded.Dashboard,
                                selected = selectedBottomTab == 0,
                                accentColor = palette.accent,
                                compact = isCompactHeight,
                                narrow = isNarrowPortrait,
                                onClick = { selectedBottomTab = 0 },
                                testTag = "tab_lobby",
                                modifier = Modifier.weight(1f)
                            )
                            CockpitNavPill(
                                title = "Telemetry",
                                icon = Icons.Rounded.Analytics,
                                selected = selectedBottomTab == 1,
                                accentColor = palette.accent,
                                compact = isCompactHeight,
                                narrow = isNarrowPortrait,
                                onClick = { selectedBottomTab = 1 },
                                testTag = "tab_database",
                                modifier = Modifier.weight(1f)
                            )
                            CockpitNavPill(
                                title = "X-Space",
                                icon = Icons.Rounded.SportsEsports,
                                selected = false,
                                accentColor = palette.accent,
                                compact = isCompactHeight,
                                narrow = isNarrowPortrait,
                                onClick = onNavigateXGameSpace,
                                testTag = "tab_x_game_space",
                                modifier = Modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coords ->
                                        if (showSpotlightCoachmarks && coords.isAttached) {
                                            spotlightBounds["x_game_space"] = coords.boundsInRoot()
                                        }
                                    }
                            )
                            CockpitNavPill(
                                title = "Profile",
                                icon = Icons.Rounded.Person,
                                selected = false,
                                accentColor = palette.accent,
                                badgeDotColor = if (cloudState.signedIn) EmeraldActive else CyberAmber,
                                compact = isCompactHeight,
                                narrow = isNarrowPortrait,
                                onClick = onNavigateProfile,
                                testTag = "tab_profile",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // DEDICATED BOTTOM-ANCHORED BANNER AD DOCK
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = if (isCompactHeight) 2.dp else 4.dp,
                            bottom = if (isCompactHeight) 2.dp else 4.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    UnityAdsBannerBar(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth(),
                        compact = isCompactHeight,
                        allowAdLoad = allowAdBanner
                    )
                }
            }
        }

        // #9 Swipe-Up Quick-Draw Tactical Dock Sheet
        QuickDrawToolDockSheet(
            visible = showQuickDrawDock,
            settings = settings,
            storageHealth = storageHealth,
            accentColor = selectedGameAccent,
            onDismiss = { showQuickDrawDock = false },
            onBoostRam = onBoostRam,
            onRunPingTest = onRunPingTest,
            onToggleOverlay = onToggleOverlayService,
            onOpenProStudio = onOpenProStudio,
            onOpenHyperLab = onNavigateHyperLab,
            onOpenPlugins = onNavigatePlugins
        )

        // #2 Interactive Spotlight Coachmarks over Live Home Screen Controls
        val activeSpotlightSteps = remember(isWideLayout) {
            TutorialCatalog.homeSpotlightSteps.filter { step ->
                !isWideLayout || step.targetId != "quick_draw_pill"
            }
        }
        LaunchedEffect(showSpotlightCoachmarks, spotlightStepIndex, isWideLayout) {
            if (showSpotlightCoachmarks && !isWideLayout) {
                val activeStep = activeSpotlightSteps.getOrNull(spotlightStepIndex) ?: return@LaunchedEffect
                withFrameNanos { }
                val targetRect = spotlightBounds[activeStep.targetId]
                if (targetRect != null && homeContainerHeightPx > 0f) {
                    val localTop = targetRect.top - homeContainerOffsetInRoot.y
                    val localBottom = targetRect.bottom - homeContainerOffsetInRoot.y
                    val safeBottom = homeContainerHeightPx - 140f
                    val safeTop = 100f
                    if (localBottom > safeBottom) {
                        portraitCockpitScrollState.animateScrollBy(localBottom - safeBottom + 48f)
                    } else if (localTop < safeTop && portraitCockpitScrollState.value > 0) {
                        portraitCockpitScrollState.animateScrollBy(localTop - safeTop - 48f)
                    }
                }
            }
        }
        if (showSpotlightCoachmarks) {
            BackHandler(enabled = true) {
                onCompleteSpotlightCoachmarks()
            }
        }
        SpotlightCoachmarkOverlay(
            visible = showSpotlightCoachmarks,
            steps = activeSpotlightSteps,
            currentStepIndex = spotlightStepIndex,
            targetBoundsMap = spotlightBounds,
            containerOffsetInRoot = homeContainerOffsetInRoot,
            language = settings.tutorialLanguage,
            onSelectLanguage = onSelectTutorialLanguage,
            onStepSelected = { spotlightStepIndex = it },
            onComplete = onCompleteSpotlightCoachmarks
        )
    }

    if (showWallpaperDialog) {
        WallpaperThemeDialog(
            currentTheme = settings.wallpaperTheme,
            onSelectTheme = { theme ->
                if (theme == WallpaperTheme.CUSTOM) {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    onSelectWallpaperTheme(theme, null)
                }
                showWallpaperDialog = false
            },
            onDismiss = { showWallpaperDialog = false }
        )
    }

    editingGameMetaTarget?.let { (targetApp, existingMeta) ->
        GameCustomMetaDialog(
            app = targetApp,
            existing = existingMeta,
            onSave = { nick, hex ->
                onSaveGameCustomMeta(targetApp.packageName, nick, hex)
            },
            onDismiss = { editingGameMetaTarget = null }
        )
    }
}

@Composable
private fun CockpitHeroCard(
    selectedGame: InstalledAppInfo?,
    selectedGameIcon: ImageBitmap?,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    thermalAmbient: ThermalAmbientState,
    glowColor: Color,
    secondaryColor: Color,
    compact: Boolean = false,
    narrowPortrait: Boolean = false,
    remainingTurboSeconds: Long = 0L,
    onSelectCpuMode: (CpuMode) -> Unit,
    onBoostRam: () -> Unit,
    onRunPingTest: () -> Unit,
    onAddGames: () -> Unit,
    oneTapButtonModifier: Modifier = Modifier,
    modifier: Modifier = Modifier
) {
    val targetHz = maxOf(settings.frameRateTarget, settings.fpsGameTarget)
    val themeAccent = LocalTurboAccent.current.accent
    val animatedAccent by animateColorAsState(
        targetValue = glowColor,
        animationSpec = tween(320),
        label = "hero_accent"
    )
    val cpuFraction by animateFloatAsState(
        targetValue = (telemetry.cpuFreqMHz / 3200f).coerceIn(0.18f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "hero_cpu_bar"
    )
    val ramFraction by animateFloatAsState(
        targetValue = (telemetry.ramUsedPercent / 100f).coerceIn(0.10f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "hero_ram_bar"
    )

    val heroShape = CutCornerShape(
        topStart = if (compact) 14.dp else 20.dp,
        bottomEnd = if (compact) 14.dp else 20.dp,
        topEnd = if (compact) 6.dp else 8.dp,
        bottomStart = if (compact) 6.dp else 8.dp
    )
    Column(
        modifier = modifier
            .testTag("cockpit_hero_card")
            .glassmorphicHoloCard(accentColor = animatedAccent, shape = heroShape)
            .padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 3.dp else 9.dp
            ),
        verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 5.dp)
    ) {
        // 1. Selected Game Profile Header + Quick Boost Chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = selectedGame == null) { onAddGames() }
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 28.dp else 44.dp)
                        .clip(RoundedCornerShape(if (compact) 8.dp else 12.dp))
                        .background(CyberElevated)
                        .border(
                            1.dp,
                            animatedAccent.copy(alpha = 0.55f),
                            RoundedCornerShape(if (compact) 8.dp else 12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedGameIcon != null) {
                        Image(
                            bitmap = selectedGameIcon,
                            contentDescription = selectedGame?.appName ?: "Selected Game",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(if (compact) 8.dp else 12.dp))
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Add Game",
                            tint = animatedAccent,
                            modifier = Modifier.size(if (compact) 16.dp else 24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedGame?.appName ?: "No Game Selected",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 13.sp else 18.sp,
                            lineHeight = if (compact) 14.sp else 22.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedGame != null) {
                            "${targetHz}Hz Target • ${telemetry.cpuCoreCount} Cores Active"
                        } else {
                            "Tap + to add a game"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 9.5.sp else 11.sp,
                            lineHeight = if (compact) 11.sp else 14.sp
                        ),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // One Tap Booster Pill
            val oneTapShape = CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp, topEnd = 3.dp, bottomStart = 3.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = oneTapButtonModifier
                    .testTag("hero_quick_boost_btn")
                    .height(if (compact) 26.dp else 48.dp)
                    .clip(oneTapShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(animatedAccent.copy(alpha = 0.24f), animatedAccent.copy(alpha = 0.12f))
                        )
                    )
                    .border(1.1.dp, animatedAccent.copy(alpha = 0.8f), oneTapShape)
                    .clickable { onBoostRam() }
                    .padding(horizontal = if (compact) 10.dp else 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = "Run One Tap Booster",
                    tint = animatedAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "ONE TAP",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        lineHeight = 14.sp
                    ),
                    color = TextPrimary
                )
            }
        }

        // Subtle divider line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CyberBorder.copy(alpha = 0.45f))
        )

        // #7 Thermal Reactive Badge + #8 Esports Turbine Strip (non-compact)
        if (!compact) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThermalZoneBadge(
                    ambient = thermalAmbient,
                    tempCelsius = telemetry.batteryTempCelsius
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    EsportsTurbineRotor(
                        accentColor = animatedAccent,
                        isTurboOrCooling = settings.cpuMode == CpuMode.ACCELERATION || settings.cpuMode == CpuMode.MAX_PERFORMANCE || settings.turboXMode,
                        animateVisuals = settings.homeAnimation && !settings.lowRamOverlayMode,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "SPIN DIAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = TextMuted
                    )
                }
            }
        }

        // 2. #1 Interactive Spin Reactor Dial + Live Hardware Readout Stack
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)
        ) {
            InteractiveSpinReactorDial(
                glowColor = animatedAccent,
                secondaryColor = secondaryColor,
                cpuMode = settings.cpuMode,
                actualFps = telemetry.actualFps,
                cpuFreqMHz = telemetry.cpuFreqMHz,
                ramUsedPercent = telemetry.ramUsedPercent,
                animatePulse = settings.homeAnimation,
                onSelectCpuMode = onSelectCpuMode,
                modifier = Modifier.size(
                    when {
                        compact -> 54.dp
                        narrowPortrait -> 96.dp
                        else -> 110.dp
                    }
                )
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 6.dp)
            ) {
                HeroTelemetryBarRow(
                    label = "CPU CLOCK",
                    valueText = "${telemetry.cpuFreqMHz} MHz",
                    progress = cpuFraction,
                    barColor = animatedAccent,
                    compact = compact
                )
                HeroTelemetryBarRow(
                    label = "MEMORY LOAD",
                    valueText = "${telemetry.ramUsedPercent}% RAM",
                    progress = ramFraction,
                    barColor = secondaryColor,
                    compact = compact
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroMiniBadge(
                        icon = Icons.Rounded.Thermostat,
                        label = "${telemetry.batteryTempCelsius}°C",
                        tint = if (telemetry.batteryTempCelsius >= 41f) CyberAmber else EmeraldBright,
                        compact = compact,
                        modifier = Modifier.weight(1f)
                    )
                    HeroMiniBadge(
                        icon = Icons.Rounded.NetworkCheck,
                        label = telemetry.pingMs?.let { "${it} ms" } ?: "Ping",
                        tint = ElectricCyan,
                        compact = compact,
                        onClick = onRunPingTest,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Interactive Engine Mode Selector (2x2 Grid: Battery Save, Balanced | Performance, Max Performance)
        val modeRows = remember { CpuMode.entries.chunked(2) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(if (compact) 10.dp else 14.dp))
                .background(ObsidianVoid.copy(alpha = 0.78f))
                .border(
                    1.dp,
                    CyberBorder.copy(alpha = 0.65f),
                    RoundedCornerShape(if (compact) 10.dp else 14.dp)
                )
                .padding(if (compact) 2.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp)
        ) {
            modeRows.forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowModes.forEach { mode ->
                        val selected = settings.cpuMode == mode
                        val isLocked = mode.requiresTurboTime && remainingTurboSeconds <= 0L
                        val pillColor = cpuModeColor(mode, themeAccent)
                        val bg by animateColorAsState(
                            targetValue = if (selected) pillColor.copy(alpha = 0.22f) else Color.Transparent,
                            animationSpec = tween(220),
                            label = "mode_pill_bg_${mode.name}"
                        )
                        val border by animateColorAsState(
                            targetValue = if (selected) pillColor.copy(alpha = 0.85f) else Color.Transparent,
                            animationSpec = tween(220),
                            label = "mode_pill_border_${mode.name}"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(if (compact) 20.dp else 30.dp)
                                .testTag("cpu_mode_pill_${mode.name}")
                                .clip(RoundedCornerShape(if (compact) 7.dp else 9.dp))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(if (compact) 7.dp else 9.dp))
                                .clickable { onSelectCpuMode(mode) }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (mode.requiresTurboTime) {
                                    Icon(
                                        imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.Bolt,
                                        contentDescription = if (isLocked) "Unlock with Turbo Time" else "Turbo Time Active",
                                        tint = if (selected) pillColor else if (isLocked) CyberAmber.copy(alpha = 0.85f) else pillColor.copy(alpha = 0.8f),
                                        modifier = Modifier.size(if (compact) 11.dp else 13.dp)
                                    )
                                }
                                Text(
                                    text = mode.label.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.7.sp,
                                        fontSize = if (compact) 10.sp else 11.sp,
                                        lineHeight = if (compact) 12.sp else 14.sp
                                    ),
                                    color = if (selected) pillColor else TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTelemetryBarRow(
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color,
    compact: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    letterSpacing = 0.8.sp,
                    fontSize = if (compact) 8.5.sp else 10.sp,
                    lineHeight = if (compact) 10.sp else 13.sp
                ),
                color = TextMuted
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 12.sp,
                    lineHeight = if (compact) 11.sp else 15.sp
                ),
                color = TextPrimary
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = barColor,
            trackColor = CyberSlate,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 3.dp else 6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun HeroMiniBadge(
    icon: ImageVector,
    label: String,
    tint: Color,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .background(CyberElevated.copy(alpha = 0.85f))
            .border(1.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 1.5.dp else 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(if (compact) 11.dp else 14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 10.sp else 11.sp,
                lineHeight = if (compact) 11.sp else 15.sp
            ),
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun HeaderStatusCluster(
    clock: String,
    telemetry: HardwareTelemetry,
    remainingTurboSeconds: Long,
    accentColor: Color,
    compact: Boolean = false,
    showClock: Boolean = true,
    fillWidth: Boolean = false,
    onAddTimeClick: () -> Unit
) {
    val hasTime = remainingTurboSeconds > 0L
    val timeColor by animateColorAsState(
        targetValue = if (hasTime) EmeraldBright else CyberAmber,
        animationSpec = tween(250),
        label = "turbo_time_color"
    )
    val formattedRemaining = if (hasTime) formatCompactTurboClock(remainingTurboSeconds) else "READY"

    Row(
        modifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (fillWidth) {
            Arrangement.SpaceBetween
        } else {
            Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
        ) {
            if (showClock) {
                Text(
                    text = clock,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontSize = if (compact) 14.sp else 16.sp
                    ),
                    color = TextSecondary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberSlate.copy(alpha = 0.7f))
                    .padding(horizontal = if (compact) 6.dp else 7.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery level",
                    tint = EmeraldActive,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .testTag("turbo_time_badge")
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasTime) EmeraldActive.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.14f))
                    .border(
                        1.dp,
                        if (hasTime) EmeraldActive.copy(alpha = 0.55f) else CyberAmber.copy(alpha = 0.55f),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onAddTimeClick() }
                    .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = if (compact) 4.dp else 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Remaining Turbo Time",
                    tint = timeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = formattedRemaining,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 13.sp else 14.sp
                    ),
                    color = timeColor,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .testTag("header_add_time_btn")
                    .minimumInteractiveComponentSize()
                    .size(if (compact) 32.dp else 40.dp)
                    .clip(CircleShape)
                    .background(CyberElevated)
                    .border(1.dp, if (hasTime) CyberBorder else CyberAmber, CircleShape)
                    .clickable { onAddTimeClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Watch ad to add 1 hour Turbo Time",
                    tint = if (hasTime) TextPrimary else CyberAmber,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderCircleButton(
    icon: ImageVector,
    description: String,
    badgeDotColor: Color? = null,
    compact: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "header_btn_scale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .testTag(testTag)
            .size(if (compact) 38.dp else 44.dp)
            .clip(CircleShape)
            .background(CyberSlate.copy(alpha = 0.9f))
            .border(1.dp, CyberBorder.copy(alpha = 0.9f), CircleShape)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = TextPrimary,
            modifier = Modifier.size(if (compact) 18.dp else 20.dp)
        )
        if (badgeDotColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (compact) 6.dp else 7.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(badgeDotColor)
            )
        }
    }
}

@Composable
private fun GameDockList(
    games: List<InstalledAppInfo>,
    selectedPackage: String?,
    accentColor: Color,
    compact: Boolean = false,
    lowRamMode: Boolean = false,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectGame: (String) -> Unit,
    onAddGames: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (games.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MidnightSurface.copy(alpha = 0.88f))
                .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
                .clickable { onAddGames() }
                .padding(if (compact) 10.dp else 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(if (compact) 26.dp else 34.dp)
                )
                Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))
                Text(
                    "No games added",
                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tap below to add installed games",
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        val dockRowShape = remember(compact) { RoundedCornerShape(if (compact) 10.dp else 14.dp) }
        val dockIconShape = remember(compact) { RoundedCornerShape(if (compact) 7.dp else 10.dp) }
        val selectedBg = remember(accentColor) { accentColor.copy(alpha = 0.16f) }
        val idleBg = remember { MidnightSurface.copy(alpha = 0.82f) }
        val idleBorder = remember { CyberBorder.copy(alpha = 0.55f) }
        LazyColumn(
            modifier = modifier
                .testTag("game_dock_list")
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MidnightSurface.copy(alpha = 0.55f))
                .border(1.dp, CyberBorder.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
            verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp),
            flingBehavior = rememberTurboFlingBehavior(),
            contentPadding = PaddingValues(if (compact) 5.dp else 6.dp)
        ) {
            items(
                items = games,
                key = { it.packageName },
                contentType = { "dock_game" }
            ) { game ->
                val isSelected = game.packageName == selectedPackage
                val iconBitmap by produceState<ImageBitmap?>(
                    initialValue = peekAppIcon(game.packageName),
                    key1 = game.packageName
                ) {
                    if (value == null) {
                        value = loadAppIconAsync(game.packageName)
                    }
                }
                val bgColor: Color
                val borderColor: Color
                if (lowRamMode) {
                    bgColor = if (isSelected) selectedBg else idleBg
                    borderColor = if (isSelected) accentColor else idleBorder
                } else {
                    val animBg by animateColorAsState(
                        targetValue = if (isSelected) selectedBg else idleBg,
                        animationSpec = tween(200),
                        label = "dock_bg"
                    )
                    val animBorder by animateColorAsState(
                        targetValue = if (isSelected) accentColor else idleBorder,
                        animationSpec = tween(200),
                        label = "dock_border"
                    )
                    bgColor = animBg
                    borderColor = animBorder
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(dockRowShape)
                        .background(bgColor)
                        .border(
                            if (isSelected) 1.5.dp else 1.dp,
                            borderColor,
                            dockRowShape
                        )
                        .clickable { onSelectGame(game.packageName) }
                        .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 5.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
                ) {
                    val resolvedDockIcon = iconBitmap
                    val iconSize = if (compact) 28.dp else 40.dp
                    if (resolvedDockIcon != null) {
                        Image(
                            bitmap = resolvedDockIcon,
                            contentDescription = game.appName,
                            modifier = Modifier
                                .size(iconSize)
                                .clip(dockIconShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(iconSize)
                                .clip(dockIconShape)
                                .background(CyberElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(if (compact) 16.dp else 22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.appName,
                            style = if (compact) MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                lineHeight = 14.sp
                            ) else MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "v${game.versionName}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 10.sp else 11.sp,
                                lineHeight = if (compact) 11.sp else 14.sp
                            ),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortraitGameChip(
    game: InstalledAppInfo,
    selected: Boolean,
    accentColor: Color,
    icon: ImageBitmap?,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.22f) else CyberSlate.copy(alpha = 0.9f),
        animationSpec = tween(200),
        label = "chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else CyberBorder,
        animationSpec = tween(200),
        label = "chip_border"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "chip_scale"
    )

    Row(
        modifier = Modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (selected) 1.4.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = game.appName,
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Text(
            text = game.appName,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun AddGameSquareButton(
    label: String? = null,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = if (label == null && !compact) {
        CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    } else {
        RoundedCornerShape(if (compact) 11.dp else 14.dp)
    }
    Row(
        modifier = modifier
            .testTag("add_games_button")
            .height(if (compact) 38.dp else 52.dp)
            .then(if (label == null) Modifier.width(52.dp) else Modifier)
            .clip(shape)
            .background(CyberElevated)
            .border(1.dp, CyberBorder, shape)
            .clickable { onClick() }
            .padding(horizontal = if (label == null) 0.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.Add,
            contentDescription = "Add Apps",
            tint = TextPrimary,
            modifier = Modifier.size(if (compact) 18.dp else 22.dp)
        )
        if (label != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

@Composable
private fun StartPlayButtonCluster(
    accentColor: Color,
    accentDeep: Color,
    remainingTurboSeconds: Long,
    compact: Boolean = false,
    fullWidth: Boolean = false,
    onStartPlay: () -> Unit,
    onHoldBoostAndLaunch: () -> Unit = onStartPlay,
    onOpenSuperPerf: () -> Unit = {},
    onOpenHyperLab: () -> Unit = {},
    launchButtonModifier: Modifier = Modifier,
    modifier: Modifier = Modifier
) {
    val hasTime = remainingTurboSeconds > 0L
    val secondaryShape = CutCornerShape(topStart = 11.dp, bottomEnd = 11.dp, topEnd = 4.dp, bottomStart = 4.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        HoldToBoostLaunchButton(
            accentColor = accentColor,
            accentDeep = accentDeep,
            compact = compact,
            fullWidth = fullWidth,
            onInstantLaunch = onStartPlay,
            onHoldBoostAndLaunch = onHoldBoostAndLaunch,
            modifier = launchButtonModifier.then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
        )
        Text(
            text = if (hasTime) {
                "Turbo Active • ${formatCompactTurboClock(remainingTurboSeconds)} left • Hold to Overdrive"
            } else {
                "Tap to Play • Hold LAUNCH to Boost + Launch"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (hasTime) EmeraldBright else TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = if (fullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(max = if (compact) 220.dp else 280.dp)
        )

        if (fullWidth) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_super_perf_btn")
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(secondaryShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(CyberElevated.copy(alpha = 0.95f), accentColor.copy(alpha = 0.16f))
                            )
                        )
                        .border(1.dp, accentColor.copy(alpha = 0.70f), secondaryShape)
                        .clickable { onOpenSuperPerf() }
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = "Super High Performance Mode",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SUPER PERF",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_hyper_lab_btn")
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(secondaryShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(CyberElevated.copy(alpha = 0.95f), ElectricCyan.copy(alpha = 0.18f))
                            )
                        )
                        .border(1.dp, ElectricCyan.copy(alpha = 0.72f), secondaryShape)
                        .clickable { onOpenHyperLab() }
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Open Hyper Performance Lab",
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HYPER LAB",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .testTag("open_super_perf_btn")
                    .minimumInteractiveComponentSize()
                    .widthIn(min = if (compact) 192.dp else 210.dp, max = if (compact) 224.dp else 264.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CyberElevated.copy(alpha = 0.95f), ElectricCyan.copy(alpha = 0.14f))
                        )
                    )
                    .border(1.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .clickable { onOpenSuperPerf() }
                    .padding(horizontal = 12.dp, vertical = if (compact) 7.dp else 9.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = "Super High Performance Mode",
                    tint = ElectricCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SUPER HIGH PERFORMANCE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.sp else 12.sp,
                        letterSpacing = 0.45.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CockpitNavPill(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    badgeDotColor: Color? = null,
    compact: Boolean = false,
    narrow: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.22f) else Color.Transparent,
        animationSpec = tween(220),
        label = "nav_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.75f) else Color.Transparent,
        animationSpec = tween(220),
        label = "nav_pill_border"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) TextPrimary else TextSecondary,
        animationSpec = tween(200),
        label = "nav_pill_text"
    )

    Row(
        modifier = modifier
            .testTag(testTag)
            .height(if (compact) 32.dp else 48.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = if (compact) 10.dp else if (narrow) 3.dp else 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconSize = if (compact || narrow) 15.dp else 18.dp
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else TextSecondary,
                modifier = Modifier.size(iconSize)
            )
            if (badgeDotColor != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(badgeDotColor)
                        .border(1.dp, MidnightSurface, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.width(if (compact) 4.dp else if (narrow) 3.dp else 6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (compact) 13.sp else if (narrow) 12.sp else 14.5.sp,
                letterSpacing = if (narrow) 0.sp else 0.2.sp
            ),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TelemetryPageContent(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    telemetryHistory: List<TelemetryHistorySample> = emptyList(),
    sessionHistory: List<GameSessionRecord>,
    remainingTurboSeconds: Long,
    isOverlayRunning: Boolean,
    isWide: Boolean = false,
    isCompactHeight: Boolean = false,
    storageHealth: StorageRamHealthSnapshot = StorageRamHealthSnapshot(),
    hyperPerfState: HyperPerfUiState = HyperPerfUiState(),
    onAddTurboTime: () -> Unit,
    onBoostRam: () -> Unit,
    onRunPingTest: () -> Unit,
    onToggleOverlayService: () -> Unit,
    onOpenProStudio: (ProToolkitStudioTab) -> Unit = {},
    onNavigateHyperLab: () -> Unit = {},
    cloudState: CloudSyncUiState = CloudSyncUiState(),
    profileStats: UserProfileStatsSnapshot = UserProfileStatsSnapshot(),
    onOpenProfile: () -> Unit = {}
) {
    val palette = LocalTurboAccent.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState(), flingBehavior = rememberTurboFlingBehavior())
            .padding(
                horizontal = 16.dp,
                vertical = if (isCompactHeight) 4.dp else 8.dp
            ),
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetrySummaryCard(
                    title = "CPU & Live FPS",
                    value = "${telemetry.cpuFreqMHz} MHz",
                    subtitle = "${telemetry.actualFps} FPS (${String.format(Locale.US, "%.1f", telemetry.frameTimeMs)}ms) • ${telemetry.cpuCoreCount} Cores",
                    icon = Icons.Rounded.Speed,
                    accent = palette.accent,
                    compact = isCompactHeight,
                    modifier = Modifier.weight(1f)
                )
                TelemetrySummaryCard(
                    title = "Memory (RAM)",
                    value = "${telemetry.ramUsedPercent}%",
                    subtitle = "${telemetry.ramAvailableMb} / ${telemetry.ramTotalMb} MB Free",
                    icon = Icons.Rounded.Memory,
                    accent = ElectricCyan,
                    compact = isCompactHeight,
                    modifier = Modifier.weight(1f)
                )
                TelemetrySummaryCard(
                    title = "Thermal & Net",
                    value = "${telemetry.batteryTempCelsius}°C",
                    subtitle = "${telemetry.displayRefreshRateHz}Hz • ${telemetry.networkType}" +
                        (telemetry.wifiLinkMbps?.let { " ${it}Mbps" } ?: ""),
                    icon = Icons.Rounded.Thermostat,
                    accent = CyberAmber,
                    compact = isCompactHeight,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                CpuCoreFrequenciesCard(
                    coreFreqsMHz = telemetry.cpuCoreFreqsMHz,
                    accentColor = palette.accent,
                    twoColumnGrid = true,
                    modifier = Modifier.weight(1.05f)
                )

                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // #8 Esports Turbine & Live Sparkline Telemetry
                    LiveTelemetrySparklineCard(
                        samples = telemetryHistory,
                        currentTelemetry = telemetry,
                        accentColor = palette.accent,
                        isTurboOrCooling = settings.cpuMode == CpuMode.ACCELERATION || settings.cpuMode == CpuMode.MAX_PERFORMANCE || settings.turboXMode,
                        animateVisuals = settings.homeAnimation && !settings.lowRamOverlayMode,
                        compact = isCompactHeight,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HyperTelemetryBanner(
                        hyperPerfState = hyperPerfState,
                        accentColor = palette.accent,
                        onOpenHyperLab = onNavigateHyperLab
                    )
                    GamerProfileQuickCard(
                        settings = settings,
                        cloudState = cloudState,
                        profileStats = profileStats,
                        onOpenProfile = onOpenProfile,
                        testTag = "telemetry_profile_card",
                        modifier = Modifier.fillMaxWidth()
                    )
                    TurboPlayTimeTelemetryCard(
                        settings = settings,
                        remainingTurboSeconds = remainingTurboSeconds,
                        accentColor = palette.accent,
                        onAddTurboTime = onAddTurboTime
                    )
                    TelemetryActionsRow(
                        settings = settings,
                        telemetry = telemetry,
                        isOverlayRunning = isOverlayRunning,
                        isWide = true,
                        accentColor = palette.accent,
                        onBoostRam = onBoostRam,
                        onRunPingTest = onRunPingTest,
                        onToggleOverlayService = onToggleOverlayService
                    )
                    ProTacticalLaunchStrip(
                        settings = settings,
                        storageHealth = storageHealth,
                        accentColor = palette.accent,
                        compact = isCompactHeight,
                        onOpenStudio = onOpenProStudio
                    )
                    RecentLaunchSessionsCard(sessionHistory = sessionHistory)
                }
            }
        } else {
            // #8 Esports Turbine & Live Sparkline Telemetry
            LiveTelemetrySparklineCard(
                samples = telemetryHistory,
                currentTelemetry = telemetry,
                accentColor = palette.accent,
                isTurboOrCooling = settings.cpuMode == CpuMode.ACCELERATION || settings.cpuMode == CpuMode.MAX_PERFORMANCE || settings.turboXMode,
                animateVisuals = settings.homeAnimation && !settings.lowRamOverlayMode,
                compact = false,
                modifier = Modifier.fillMaxWidth()
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetrySummaryCard(
                        title = "CPU & Live FPS",
                        value = "${telemetry.cpuFreqMHz} MHz",
                        subtitle = "${telemetry.actualFps} FPS • ${telemetry.cpuCoreCount} Cores",
                        icon = Icons.Rounded.Speed,
                        accent = palette.accent,
                        compact = false,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetrySummaryCard(
                        title = "Memory (RAM)",
                        value = "${telemetry.ramUsedPercent}%",
                        subtitle = "${telemetry.ramAvailableMb} / ${telemetry.ramTotalMb} MB Free",
                        icon = Icons.Rounded.Memory,
                        accent = ElectricCyan,
                        compact = false,
                        modifier = Modifier.weight(1f)
                    )
                }
                TelemetrySummaryCard(
                    title = "Thermal & Network",
                    value = "${telemetry.batteryTempCelsius}°C • ${telemetry.networkType}",
                    subtitle = "${telemetry.displayRefreshRateHz}Hz Display • Frame Time ${String.format(Locale.US, "%.1f", telemetry.frameTimeMs)}ms" +
                        (telemetry.wifiLinkMbps?.let { " • ${it}Mbps" } ?: ""),
                    icon = Icons.Rounded.Thermostat,
                    accent = CyberAmber,
                    compact = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            CpuCoreFrequenciesCard(
                coreFreqsMHz = telemetry.cpuCoreFreqsMHz,
                accentColor = palette.accent,
                twoColumnGrid = false,
                modifier = Modifier.fillMaxWidth()
            )
            HyperTelemetryBanner(
                hyperPerfState = hyperPerfState,
                accentColor = palette.accent,
                onOpenHyperLab = onNavigateHyperLab
            )
            GamerProfileQuickCard(
                settings = settings,
                cloudState = cloudState,
                profileStats = profileStats,
                onOpenProfile = onOpenProfile,
                testTag = "telemetry_profile_card",
                modifier = Modifier.fillMaxWidth()
            )
            TurboPlayTimeTelemetryCard(
                settings = settings,
                remainingTurboSeconds = remainingTurboSeconds,
                accentColor = palette.accent,
                onAddTurboTime = onAddTurboTime
            )
            TelemetryActionsRow(
                settings = settings,
                telemetry = telemetry,
                isOverlayRunning = isOverlayRunning,
                isWide = false,
                accentColor = palette.accent,
                onBoostRam = onBoostRam,
                onRunPingTest = onRunPingTest,
                onToggleOverlayService = onToggleOverlayService
            )
            ProTacticalLaunchStrip(
                settings = settings,
                storageHealth = storageHealth,
                accentColor = palette.accent,
                compact = false,
                onOpenStudio = onOpenProStudio
            )
            RecentLaunchSessionsCard(sessionHistory = sessionHistory)
        }
    }
}

@Composable
private fun CpuCoreFrequenciesCard(
    coreFreqsMHz: List<Int>,
    accentColor: Color,
    twoColumnGrid: Boolean,
    modifier: Modifier = Modifier
) {
    val maxFreq = (coreFreqsMHz.maxOrNull() ?: 2400).coerceAtLeast(1800)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightSurface.copy(alpha = 0.92f))
            .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text("CPU Core Frequencies", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        if (twoColumnGrid && coreFreqsMHz.size > 2) {
            val indexedCores = coreFreqsMHz.mapIndexed { idx, freq -> idx to freq }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                indexedCores.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { (idx, freq) ->
                            CpuCoreRowItem(
                                idx = idx,
                                freq = freq,
                                maxFreq = maxFreq,
                                accentColor = accentColor,
                                compact = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            coreFreqsMHz.forEachIndexed { idx, freq ->
                CpuCoreRowItem(
                    idx = idx,
                    freq = freq,
                    maxFreq = maxFreq,
                    accentColor = accentColor,
                    compact = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CpuCoreRowItem(
    idx: Int,
    freq: Int,
    maxFreq: Int,
    accentColor: Color,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedRatio by animateFloatAsState(
        targetValue = (freq.toFloat() / maxFreq.toFloat()).coerceIn(0.1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "core_bar_$idx"
    )
    Row(
        modifier = modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "CPU $idx",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.width(42.dp)
        )
        LinearProgressIndicator(
            progress = { animatedRatio },
            color = accentColor,
            trackColor = CyberElevated,
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text(
            text = "$freq MHz",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            modifier = Modifier.width(if (compact) 58.dp else 68.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun TurboPlayTimeTelemetryCard(
    settings: GameTurboSettings,
    remainingTurboSeconds: Long,
    accentColor: Color,
    onAddTurboTime: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightSurface.copy(alpha = 0.92f))
            .border(
                1.dp,
                if (remainingTurboSeconds > 0L) EmeraldActive.copy(alpha = 0.6f) else CyberAmber.copy(alpha = 0.6f),
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Turbo Play Time", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(
                text = "${formatCompactTurboClock(remainingTurboSeconds)} left • ${settings.adsWatchedCount} ads watched",
                style = MaterialTheme.typography.bodyMedium,
                color = if (remainingTurboSeconds > 0L) EmeraldBright else CyberAmber
            )
        }
        Button(
            onClick = onAddTurboTime,
            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp)
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("+1h Ad", maxLines = 1)
        }
    }
}

@Composable
private fun TelemetryActionsRow(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    isOverlayRunning: Boolean,
    isWide: Boolean = true,
    accentColor: Color,
    onBoostRam: () -> Unit,
    onRunPingTest: () -> Unit,
    onToggleOverlayService: () -> Unit
) {
    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBoostRam,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    "One Tap (${settings.totalBoostCount})",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onRunPingTest,
                colors = ButtonDefaults.buttonColors(containerColor = CyberElevated),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.NetworkCheck, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    telemetry.pingMs?.let { "${it}ms" } ?: "Ping",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onToggleOverlayService,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOverlayRunning) EmeraldActive else CyberElevated
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .height(48.dp)
            ) {
                Text(
                    if (isOverlayRunning) "HUD ON" else "HUD OFF",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onBoostRam,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Run One Tap Booster (${settings.totalBoostCount})",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRunPingTest,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberElevated),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.NetworkCheck, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        telemetry.pingMs?.let { "${it}ms Ping" } ?: "Ping Test",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onToggleOverlayService,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOverlayRunning) EmeraldActive else CyberElevated
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        if (isOverlayRunning) "Floating HUD ON" else "Floating HUD OFF",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentLaunchSessionsCard(sessionHistory: List<GameSessionRecord>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightSurface.copy(alpha = 0.92f))
            .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text("Recent Launch Sessions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        if (sessionHistory.isEmpty()) {
            Text(
                text = "No game sessions recorded yet. Select a game in Cockpit and tap LAUNCH TURBO.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        } else {
            sessionHistory.forEach { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(rec.appName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text(
                        text = "${rec.cpuMode.label} • ${formatTime(rec.timestampMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetrySummaryCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightSurface.copy(alpha = 0.92f))
            .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
            .padding(if (compact) 10.dp else 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
        }
        Spacer(modifier = Modifier.height(if (compact) 3.dp else 6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontSize = if (compact) 21.sp else 24.sp
            ),
            color = TextPrimary,
            maxLines = 1
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WallpaperThemeDialog(
    currentTheme: WallpaperTheme,
    onSelectTheme: (WallpaperTheme) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 520.dp
            Column(
                modifier = Modifier
                    .widthIn(max = if (isWide) 560.dp else 440.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MidnightSurface)
                    .border(1.dp, CyberBorder, RoundedCornerShape(20.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cockpit Theme & Wallpaper", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = TextSecondary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clickable { onDismiss() }
                    )
                }
                val themes = WallpaperTheme.entries
                if (isWide) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        themes.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { theme ->
                                    WallpaperThemeOptionRow(
                                        theme = theme,
                                        selected = theme == currentTheme,
                                        onClick = { onSelectTheme(theme) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    themes.forEach { theme ->
                        WallpaperThemeOptionRow(
                            theme = theme,
                            selected = theme == currentTheme,
                            onClick = { onSelectTheme(theme) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperThemeOptionRow(
    theme: WallpaperTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) CyberElevated else CyberSlate)
            .border(1.dp, if (selected) LocalTurboAccent.current.accent else CyberBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = theme.label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (theme == WallpaperTheme.CUSTOM) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick photo", tint = TextSecondary)
        }
    }
}

@Composable
private fun HyperTelemetryBanner(
    hyperPerfState: HyperPerfUiState,
    accentColor: Color,
    onOpenHyperLab: () -> Unit
) {
    val stability = hyperPerfState.frameStability
    val bw = hyperPerfState.bandwidthReport
    val shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("telemetry_hyper_banner")
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(MidnightSurface.copy(alpha = 0.90f))
            .border(1.dp, accentColor.copy(alpha = 0.50f), shape)
            .clickable { onOpenHyperLab() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = "1% LOW: ${stability.onePercentLowFps} FPS • ${stability.bottleneckHint}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = EmeraldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${bw.statusLabel} • Wi-Fi Lock: ${if (hyperPerfState.wifiLockActive) "ON" else "Standby"}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(ElectricCyan.copy(alpha = 0.16f))
                .border(1.dp, ElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
            Text(
                text = "LAB",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
    }
}

private fun decodeSampledWallpaper(
    context: android.content.Context,
    uri: Uri,
    maxDimensionPx: Int
): ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    var sampleSize = 1
    val width = bounds.outWidth
    val height = bounds.outHeight
    if (width > maxDimensionPx || height > maxDimensionPx) {
        while ((width / sampleSize) > maxDimensionPx * 2 || (height / sampleSize) > maxDimensionPx * 2) {
            sampleSize *= 2
        }
    }
    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
    }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
    }
}.getOrNull()

@Composable
private fun GamerProfileQuickCard(
    settings: GameTurboSettings,
    cloudState: CloudSyncUiState,
    profileStats: UserProfileStatsSnapshot,
    onOpenProfile: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTurboAccent.current
    val resolvedName = settings.profileDisplayName
        .ifBlank { cloudState.user?.displayName.orEmpty() }
        .ifBlank { "Turbo X Player" }
    val subtitle = buildString {
        val email = cloudState.user?.email.orEmpty()
        if (email.isNotBlank()) {
            append(email)
        } else {
            append("Guest")
        }
        append(" • 7d: ${UserProfileEngine.formatPlayDuration(profileStats.weeklyTotalMinutes)}")
        profileStats.topGameOfWeek?.let { top ->
            append(" • Top: ${top.appName}")
        }
    }
    val shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Row(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(MidnightSurface.copy(alpha = 0.92f))
            .border(1.dp, palette.accent.copy(alpha = 0.55f), shape)
            .clickable { onOpenProfile() }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileAvatarBadge(
                avatarPreset = settings.profileAvatarPreset,
                avatarUri = settings.profileAvatarUri,
                size = 36.dp
            )
            Column {
                Text(
                    text = "$resolvedName • ${profileStats.gamerRank.tier.label}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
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
                .background(palette.accent.copy(alpha = 0.16f))
                .border(1.dp, palette.accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "PROFILE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.accent
            )
        }
    }
}

private fun formatClock(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatTime(millis: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
