package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerfUiState
import com.example.data.ScreenColorMode
import com.example.data.XSpacePreset
import com.example.ui.theme.RajdhaniFontFamily

enum class ControlCenterCategory(val label: String) {
    ALL("ALL"),
    PERFORMANCE("PERFORMANCE"),
    VISUAL("VISUAL"),
    NETWORK("NETWORK"),
    AUDIO("AUDIO"),
    SYSTEM("SYSTEM")
}

private val ControlCenterSheetShape = CutCornerShape(topStart = 20.dp, topEnd = 20.dp)
private val ControlCenterDrawerShape = CutCornerShape(topStart = 28.dp, bottomStart = 28.dp)
private val ControlCenterCloseShape = parallelogramShape(14f)
private val ControlCenterActionShape = parallelogramShape(8f)
private val ControlCenterCategoryShape = CutCornerShape(topEnd = 14.dp, bottomStart = 8.dp)
private val ControlCenterFeatureShape = RoundedCornerShape(14.dp)
private val ControlPanelCardShape = CutCornerShape(topEnd = 16.dp, bottomStart = 10.dp)
private val ControlModeChipShape = parallelogramShape(10f)
private val ControlQuickTileShape = CutCornerShape(topEnd = 10.dp)

private data class ControlCenterCategoryInfo(
    val category: ControlCenterCategory,
    val title: String,
    val eyebrow: String,
    val subtitle: String,
    val icon: ImageVector
)

private val CONTROL_CENTER_CATEGORIES = listOf(
    ControlCenterCategoryInfo(
        category = ControlCenterCategory.PERFORMANCE,
        title = "Performance",
        eyebrow = "BOOST & FPS",
        subtitle = "Turbo X · GPU · RAM · Cache",
        icon = Icons.Rounded.Bolt
    ),
    ControlCenterCategoryInfo(
        category = ControlCenterCategory.VISUAL,
        title = "Visual",
        eyebrow = "HUD & DISPLAY",
        subtitle = "Overlay · Crosshair · Color",
        icon = Icons.Rounded.Layers
    ),
    ControlCenterCategoryInfo(
        category = ControlCenterCategory.NETWORK,
        title = "Network",
        eyebrow = "LATENCY & LAB",
        subtitle = "DNS · Ping · Session",
        icon = Icons.Rounded.NetworkPing
    ),
    ControlCenterCategoryInfo(
        category = ControlCenterCategory.AUDIO,
        title = "Audio",
        eyebrow = "SOUND & SFX",
        subtitle = "EQ Preset · UI Sound",
        icon = Icons.Rounded.Equalizer
    ),
    ControlCenterCategoryInfo(
        category = ControlCenterCategory.SYSTEM,
        title = "System",
        eyebrow = "DEVICE CONTROLS",
        subtitle = "DND · Mute · Display",
        icon = Icons.Rounded.Settings
    )
)

enum class ControlCenterActionKind {
    TOGGLE,
    CYCLE,
    RUN,
    OPEN
}

data class ControlCenterFeature(
    val id: String,
    val category: ControlCenterCategory,
    val title: String,
    val subtitle: String? = null,
    val description: String = subtitle ?: "",
    val icon: ImageVector,
    val isActive: Boolean,
    val statusBadge: String,
    val actionKind: ControlCenterActionKind = ControlCenterActionKind.TOGGLE,
    val actionLabel: String = when (actionKind) {
        ControlCenterActionKind.TOGGLE -> if (isActive) "ON" else "OFF"
        ControlCenterActionKind.CYCLE -> "CYCLE"
        ControlCenterActionKind.RUN -> "RUN NOW"
        ControlCenterActionKind.OPEN -> "OPEN"
    },
    val onClick: () -> Unit
)

@Composable
fun XSpaceControlCenterOverlay(
    visible: Boolean,
    selectedCategory: ControlCenterCategory,
    onSelectCategory: (ControlCenterCategory) -> Unit,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    hyperPerfState: HyperPerfUiState,
    autoBrightness: Boolean,
    autoRotate: Boolean,
    isOverlayServiceRunning: Boolean,
    onDismiss: () -> Unit,
    onToggleTurboX: () -> Unit,
    onToggleGpuBoost: () -> Unit,
    onCycleFrameRate: () -> Unit,
    onToggleSystemRefreshLock: (Boolean) -> Unit,
    onBoostRam: () -> Unit,
    onClearCache: () -> Unit,
    onToggleOverlayService: () -> Unit,
    onOpenInAppOverlay: () -> Unit,
    onCycleCrosshair: () -> Unit,
    onCycleScreenColor: () -> Unit,
    onToggleActiveInfo: () -> Unit,
    onRunPingTest: () -> Unit,
    onOpenProStudio: (ProToolkitStudioTab) -> Unit,
    onNavigateHyperLab: () -> Unit,
    onCycleEqPreset: () -> Unit,
    onToggleXSpaceUiSound: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleNoNotif: () -> Unit,
    onToggleAutoBrightness: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    renderProfile: XSpaceRenderProfile = XSpaceRenderProfile.BALANCED,
    modifier: Modifier = Modifier
) {
    val allFeatures = remember(
        visible,
        settings,
        telemetry,
        hyperPerfState,
        autoBrightness,
        autoRotate,
        isOverlayServiceRunning
    ) {
        if (!visible) {
            emptyList()
        } else listOf(
            // PERFORMANCE
            ControlCenterFeature(
                id = "turbo_x",
                category = ControlCenterCategory.PERFORMANCE,
                title = "Turbo X Engine",
                subtitle = if (settings.turboXMode) "Peak boost armed" else "Balanced scheduler",
                description = "Prioritize game frames and keep the performance scheduler armed while playing.",
                icon = Icons.Rounded.Bolt,
                isActive = settings.turboXMode,
                statusBadge = if (settings.turboXMode) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleTurboX
            ),
            ControlCenterFeature(
                id = "gpu_boost",
                category = ControlCenterCategory.PERFORMANCE,
                title = "GPU Acceleration",
                subtitle = if (settings.increaseGpuPerformance) "Enhanced rendering" else "Default pipeline",
                description = "Favor hardware rendering throughput to reduce frame pacing dips in heavy scenes.",
                icon = Icons.Rounded.Speed,
                isActive = settings.increaseGpuPerformance,
                statusBadge = if (settings.increaseGpuPerformance) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleGpuBoost
            ),
            ControlCenterFeature(
                id = "fps_target",
                category = ControlCenterCategory.PERFORMANCE,
                title = "Frame Rate Target",
                subtitle = "${settings.frameRateTarget} FPS cap",
                description = "Cycle the target display refresh profile to match your game's frame rate cap.",
                icon = Icons.Rounded.MonitorHeart,
                isActive = settings.frameRateTarget >= 90,
                statusBadge = "${settings.frameRateTarget}",
                actionKind = ControlCenterActionKind.CYCLE,
                actionLabel = "NEXT FPS",
                onClick = onCycleFrameRate
            ),
            ControlCenterFeature(
                id = "refresh_lock",
                category = ControlCenterCategory.PERFORMANCE,
                title = "120Hz Refresh Lock",
                subtitle = "${telemetry.displayRefreshRateHz}Hz active",
                description = "Request high refresh rate lock during gameplay to keep motion crisp and responsive.",
                icon = Icons.Rounded.Speed,
                isActive = settings.systemRefreshLockEnabled,
                statusBadge = if (settings.systemRefreshLockEnabled) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = { onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled) }
            ),
            ControlCenterFeature(
                id = "boost_ram",
                category = ControlCenterCategory.PERFORMANCE,
                title = "RAM Booster",
                subtitle = "${telemetry.ramAvailableMb} MB free",
                description = "Trim background processes and reclaim free memory before starting your match.",
                icon = Icons.Rounded.Memory,
                isActive = false,
                statusBadge = "RUN",
                actionKind = ControlCenterActionKind.RUN,
                actionLabel = "BOOST RAM",
                onClick = onBoostRam
            ),
            ControlCenterFeature(
                id = "clear_cache",
                category = ControlCenterCategory.PERFORMANCE,
                title = "Clear Cache",
                subtitle = "Purge temp files",
                description = "Clean temporary cache files to free storage and keep app loading snappy.",
                icon = Icons.Rounded.CleaningServices,
                isActive = false,
                statusBadge = "RUN",
                actionKind = ControlCenterActionKind.RUN,
                actionLabel = "CLEAR NOW",
                onClick = onClearCache
            ),

            // VISUAL
            ControlCenterFeature(
                id = "overlay_service",
                category = ControlCenterCategory.VISUAL,
                title = "Floating Overlay",
                subtitle = if (isOverlayServiceRunning) "HUD active" else "Tap to launch HUD",
                description = "Show the floating in-game performance HUD and quick controls over active games.",
                icon = Icons.Rounded.Layers,
                isActive = isOverlayServiceRunning,
                statusBadge = if (isOverlayServiceRunning) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleOverlayService
            ),
            ControlCenterFeature(
                id = "crosshair",
                category = ControlCenterCategory.VISUAL,
                title = "Tactical Crosshair",
                subtitle = settings.crosshairStyle.label,
                description = "Cycle precision crosshair reticle presets for shooter and action games.",
                icon = Icons.Rounded.GpsFixed,
                isActive = settings.crosshairStyle != CrosshairStyle.NONE,
                statusBadge = if (settings.crosshairStyle != CrosshairStyle.NONE) "ON" else "OFF",
                actionKind = ControlCenterActionKind.CYCLE,
                actionLabel = "NEXT STYLE",
                onClick = onCycleCrosshair
            ),
            ControlCenterFeature(
                id = "screen_color",
                category = ControlCenterCategory.VISUAL,
                title = "Screen Color Filter",
                subtitle = settings.screenColorMode.label,
                description = "Switch visual tint filters to improve enemy contrast or ease eye strain.",
                icon = Icons.Rounded.ColorLens,
                isActive = settings.screenColorMode != ScreenColorMode.DEFAULT,
                statusBadge = if (settings.screenColorMode != ScreenColorMode.DEFAULT) "ON" else "OFF",
                actionKind = ControlCenterActionKind.CYCLE,
                actionLabel = "NEXT MODE",
                onClick = onCycleScreenColor
            ),
            ControlCenterFeature(
                id = "info_hud",
                category = ControlCenterCategory.VISUAL,
                title = "Active Info HUD",
                subtitle = "FPS & temp badge",
                description = "Display live FPS, thermal temperature, and frame pacing telemetry badges.",
                icon = Icons.Rounded.Visibility,
                isActive = settings.activeInfoHud,
                statusBadge = if (settings.activeInfoHud) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleActiveInfo
            ),
            ControlCenterFeature(
                id = "inapp_hud",
                category = ControlCenterCategory.VISUAL,
                title = "Quick Overlay Deck",
                subtitle = "Preview landscape HUD",
                description = "Open the full landscape quick overlay deck to inspect controls and layout.",
                icon = Icons.Rounded.Palette,
                isActive = false,
                statusBadge = "OPEN",
                actionKind = ControlCenterActionKind.OPEN,
                actionLabel = "OPEN DECK",
                onClick = {
                    onDismiss()
                    onOpenInAppOverlay()
                }
            ),

            // NETWORK
            ControlCenterFeature(
                id = "dns_tuner",
                category = ControlCenterCategory.NETWORK,
                title = "DNS & Latency Tuner",
                subtitle = settings.preferredDnsServer,
                description = "Keep connection warm & reduce latency spikes in Hyper Performance Lab.",
                icon = Icons.Rounded.Speed,
                isActive = settings.reducePingEnabled || settings.wifiLowLatencyLockEnabled,
                statusBadge = if (settings.reducePingEnabled || settings.wifiLowLatencyLockEnabled) "ON" else "OFF",
                actionKind = ControlCenterActionKind.OPEN,
                actionLabel = "OPEN TUNER",
                onClick = {
                    onDismiss()
                    onNavigateHyperLab()
                }
            ),
            ControlCenterFeature(
                id = "ping_test",
                category = ControlCenterCategory.NETWORK,
                title = "Live Ping Test",
                subtitle = telemetry.pingMs?.let { "${it} ms · ${telemetry.networkType}" } ?: telemetry.networkType,
                description = "Measure real-time round-trip latency across your active Wi-Fi or mobile link.",
                icon = Icons.Rounded.NetworkPing,
                isActive = telemetry.pingMs != null && telemetry.pingMs <= 65,
                statusBadge = "RUN",
                actionKind = ControlCenterActionKind.RUN,
                actionLabel = "TEST PING",
                onClick = onRunPingTest
            ),
            ControlCenterFeature(
                id = "session_monitor",
                category = ControlCenterCategory.NETWORK,
                title = "Session Monitor",
                subtitle = "Hyper Performance Lab",
                description = "Inspect Wi-Fi low-latency lock and live thermal throttle protection status.",
                icon = Icons.Rounded.MonitorHeart,
                isActive = hyperPerfState.wifiLockActive || hyperPerfState.selfThrottleYieldActive,
                statusBadge = if (hyperPerfState.wifiLockActive || hyperPerfState.selfThrottleYieldActive) "ON" else "OFF",
                actionKind = ControlCenterActionKind.OPEN,
                actionLabel = "OPEN LAB",
                onClick = {
                    onDismiss()
                    onNavigateHyperLab()
                }
            ),

            // AUDIO
            ControlCenterFeature(
                id = "eq_preset",
                category = ControlCenterCategory.AUDIO,
                title = "Audio EQ Preset",
                subtitle = settings.eqPreset.label,
                description = "Cycle tuned sound equalizer curves for footsteps, bass punch, or voice clarity.",
                icon = Icons.Rounded.Equalizer,
                isActive = settings.eqPreset != EqPreset.OFF,
                statusBadge = if (settings.eqPreset != EqPreset.OFF) "ON" else "OFF",
                actionKind = ControlCenterActionKind.CYCLE,
                actionLabel = "NEXT EQ",
                onClick = onCycleEqPreset
            ),
            ControlCenterFeature(
                id = "ui_sound",
                category = ControlCenterCategory.AUDIO,
                title = "UI Tactile SFX",
                subtitle = if (settings.xSpaceUiSoundEnabled) "Cockpit clicks on" else "Muted",
                description = "Play crisp futuristic click feedback when navigating X Game Space controls.",
                icon = if (settings.xSpaceUiSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                isActive = settings.xSpaceUiSoundEnabled,
                statusBadge = if (settings.xSpaceUiSoundEnabled) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleXSpaceUiSound
            ),

            // SYSTEM
            ControlCenterFeature(
                id = "dnd",
                category = ControlCenterCategory.SYSTEM,
                title = "Do Not Disturb",
                subtitle = "Block interruptions",
                description = "Silence incoming calls and system alerts while you focus inside a match.",
                icon = Icons.Rounded.DoNotDisturbOn,
                isActive = settings.dndMode,
                statusBadge = if (settings.dndMode) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleDnd
            ),
            ControlCenterFeature(
                id = "no_notif",
                category = ControlCenterCategory.SYSTEM,
                title = "Mute Notifications",
                subtitle = "Silence pop-ups",
                description = "Suppress distracting heads-up notification banners during active gaming sessions.",
                icon = Icons.Rounded.NotificationsOff,
                isActive = settings.notificationMuteMode,
                statusBadge = if (settings.notificationMuteMode) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleNoNotif
            ),
            ControlCenterFeature(
                id = "auto_brightness",
                category = ControlCenterCategory.SYSTEM,
                title = "Auto-Brightness",
                subtitle = "Adaptive display",
                description = "Allow the system ambient sensor to adjust screen brightness automatically.",
                icon = Icons.Rounded.BrightnessAuto,
                isActive = autoBrightness,
                statusBadge = if (autoBrightness) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleAutoBrightness
            ),
            ControlCenterFeature(
                id = "auto_rotate",
                category = ControlCenterCategory.SYSTEM,
                title = "Auto-Rotate",
                subtitle = "Screen orientation",
                description = "Enable or lock automatic screen rotation across your device.",
                icon = Icons.Rounded.ScreenRotation,
                isActive = autoRotate,
                statusBadge = if (autoRotate) "ON" else "OFF",
                actionKind = ControlCenterActionKind.TOGGLE,
                onClick = onToggleAutoRotate
            )
        )
    }

    val activeCategoryInfo = remember(selectedCategory) {
        CONTROL_CENTER_CATEGORIES.find { it.category == selectedCategory }
    }
    val categoryFeaturesMap = remember(allFeatures) {
        allFeatures.groupBy { it.category }
    }
    val activeCategoryFeatures = remember(categoryFeaturesMap, activeCategoryInfo) {
        activeCategoryInfo?.let { categoryFeaturesMap[it.category].orEmpty() }.orEmpty()
    }

    val isDrawerOpen = visible && activeCategoryInfo != null

    BackHandler(enabled = isDrawerOpen) {
        onSelectCategory(ControlCenterCategory.ALL)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wideLayout = maxWidth >= 580.dp
        val drawerWidth = if (wideLayout) {
            (maxWidth * 0.49f).coerceIn(300.dp, 460.dp)
        } else {
            (maxWidth * 0.84f).coerceIn(260.dp, 360.dp)
        }
        val animMs = renderProfile.transitionDurationMs
        val targetEndPad = if (isDrawerOpen && wideLayout) drawerWidth + 6.dp else 0.dp
        val gridEndPadding by if (renderProfile.isLite) {
            remember(targetEndPad) { mutableStateOf(targetEndPad) }
        } else {
            animateDpAsState(
                targetValue = targetEndPad,
                animationSpec = tween(durationMillis = animMs, easing = FastOutSlowInEasing),
                label = "cc_grid_end_pad"
            )
        }

        // Dimmed clickable scrim
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(animMs)),
            exit = fadeOut(tween((animMs - 20).coerceAtLeast(80)))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (renderProfile.useTranslucentSurfaces) 0.56f else 0.72f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (activeCategoryInfo != null) {
                                onSelectCategory(ControlCenterCategory.ALL)
                            } else {
                                onDismiss()
                            }
                        }
                    )
            )
        }

        // Chamfered bottom Control Center sheet containing ONLY Category cards (Screenshot 1 & 2 anatomy)
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = if (renderProfile.useSpringAnimations) {
                    spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                } else {
                    tween(durationMillis = animMs, easing = FastOutSlowInEasing)
                }
            ) + fadeIn(tween(animMs)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween((animMs - 20).coerceAtLeast(90), easing = FastOutSlowInEasing)
            ) + fadeOut(tween((animMs - 30).coerceAtLeast(80))),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val sheetBg = if (renderProfile.useTranslucentSurfaces) CockpitSurfaceGlass else Color(0xFF151211)
            Column(
                modifier = Modifier
                    .testTag("xspace_control_center_sheet")
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = if (isDrawerOpen && wideLayout) 300.dp else 248.dp)
                    .clip(ControlCenterSheetShape)
                    .background(sheetBg)
                    .border(1.dp, CockpitBorderBright.copy(alpha = 0.72f), ControlCenterSheetShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Clean header: vertical orange bar + title + skewed close X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(CockpitFlame)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text(
                                text = "Control Center",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    lineHeight = 21.sp
                                ),
                                color = CockpitText,
                                maxLines = 1
                            )
                            Text(
                                text = "Select a category to configure features",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp
                                ),
                                color = CockpitMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val closeShape = ControlCenterCloseShape
                    Box(
                        modifier = Modifier
                            .testTag("xspace_cc_close_btn")
                            .width(56.dp)
                            .height(48.dp)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(closeShape)
                                .background(Color(0xFF2E2927))
                                .border(0.8.dp, CockpitBorderBright, closeShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Control Center",
                                tint = CockpitText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Category cards grid (shifts clear of right drawer so all categories remain clickable)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = if (isDrawerOpen && wideLayout) 152.dp else 190.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(end = gridEndPadding.coerceAtLeast(0.dp)),
                    contentPadding = PaddingValues(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(CONTROL_CENTER_CATEGORIES, key = { it.category.name }) { info ->
                        val catFeatures = categoryFeaturesMap[info.category].orEmpty()
                        val activeCount = catFeatures.count { it.isActive }
                        val isSelected = info.category == selectedCategory
                        ControlCenterCategoryCard(
                            info = info,
                            totalCount = catFeatures.size,
                            activeCount = activeCount,
                            isSelected = isSelected,
                            compact = isDrawerOpen && wideLayout,
                            onSelect = {
                                if (isSelected) {
                                    onSelectCategory(ControlCenterCategory.ALL)
                                } else {
                                    onSelectCategory(info.category)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Chamfered right-side category drawer sliding in with all features for the selected category (Screenshot 2!)
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = if (renderProfile.useSpringAnimations) {
                    spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                } else {
                    tween(durationMillis = animMs, easing = FastOutSlowInEasing)
                }
            ) + fadeIn(tween(animMs)),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween((animMs - 20).coerceAtLeast(90), easing = FastOutSlowInEasing)
            ) + fadeOut(tween((animMs - 30).coerceAtLeast(80))),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            val currentInfo = activeCategoryInfo
            if (currentInfo != null) {
                XSpaceControlCenterCategoryDrawer(
                    categoryInfo = currentInfo,
                    features = activeCategoryFeatures,
                    drawerWidth = drawerWidth,
                    renderProfile = renderProfile,
                    onClose = { onSelectCategory(ControlCenterCategory.ALL) }
                )
            }
        }
    }
}

@Composable
private fun XSpaceControlCenterCategoryDrawer(
    categoryInfo: ControlCenterCategoryInfo,
    features: List<ControlCenterFeature>,
    drawerWidth: androidx.compose.ui.unit.Dp,
    renderProfile: XSpaceRenderProfile,
    onClose: () -> Unit
) {
    val drawerShape = ControlCenterDrawerShape
    val closeShape = ControlCenterCloseShape

    Box(
        modifier = Modifier
            .testTag("xspace_cc_detail_drawer")
            .fillMaxHeight()
            .width(drawerWidth)
            .clip(drawerShape)
            .then(
                if (renderProfile.useTranslucentSurfaces) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xF6211C19), Color(0xF8171311), Color(0xFC141110))
                        )
                    )
                } else {
                    Modifier.background(Color(0xFF171311))
                }
            )
            .border(1.dp, CockpitBorderBright.copy(alpha = 0.65f), drawerShape)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
        AnimatedContent(
            targetState = Pair(categoryInfo, features),
            contentKey = { it.first.category },
            transitionSpec = {
                (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(160, easing = FastOutSlowInEasing)) { -it / 6 } + fadeOut(tween(140)))
            },
            label = "cc_category_drawer_content",
            modifier = Modifier.fillMaxSize()
        ) { (currentCat, currentFeatures) ->
            val activeCount = currentFeatures.count { it.isActive }
            val headerIconTint by animateColorAsState(
                targetValue = if (activeCount > 0) CockpitFlameBright else CockpitText,
                animationSpec = tween(200),
                label = "cat_hdr_icon_${currentCat.category.name}"
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: circular category icon + eyebrow + category title + slanted X close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2B2522))
                                .border(
                                    0.9.dp,
                                    if (activeCount > 0) CockpitFlame.copy(alpha = 0.58f) else CockpitBorderBright.copy(alpha = 0.55f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = currentCat.icon,
                                contentDescription = currentCat.title,
                                tint = headerIconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "${currentCat.eyebrow} · ${currentFeatures.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 1.4.sp
                                ),
                                color = if (activeCount > 0) CockpitFlameBright else CockpitMuted,
                                maxLines = 1
                            )
                            Text(
                                text = currentCat.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    lineHeight = 23.sp
                                ),
                                color = CockpitText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .testTag("xspace_cc_detail_close_btn")
                            .width(54.dp)
                            .height(48.dp)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(closeShape)
                                .background(Color(0xFF2E2927))
                                .border(0.8.dp, CockpitBorderBright, closeShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close category panel",
                                tint = CockpitText,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // Vertical list of all features belonging to the selected category
                LazyColumn(
                    modifier = Modifier
                        .testTag("xspace_cc_drawer_list")
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listItems(currentFeatures, key = { it.id }) { feature ->
                        DrawerFeatureControlCard(feature = feature)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun DrawerFeatureControlCard(
    feature: ControlCenterFeature
) {
    val cardBorder by animateColorAsState(
        targetValue = if (feature.isActive) CockpitFlame.copy(alpha = 0.56f) else CockpitBorder.copy(alpha = 0.88f),
        animationSpec = tween(220),
        label = "drawer_card_border_${feature.id}"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (feature.isActive) CockpitFlame.copy(alpha = 0.24f) else CockpitFlame.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "drawer_badge_bg_${feature.id}"
    )

    Row(
        modifier = Modifier
            .testTag("xspace_cc_item_${feature.id}")
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141110))
            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = feature.onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(badgeBg)
                .border(
                    0.8.dp,
                    CockpitFlame.copy(alpha = if (feature.isActive) 0.55f else 0.25f),
                    RoundedCornerShape(11.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = feature.title,
                tint = CockpitFlame,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = feature.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    lineHeight = 18.sp
                ),
                color = CockpitText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = feature.description,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                ),
                color = CockpitSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (feature.actionKind == ControlCenterActionKind.TOGGLE) {
            CyberBlockToggle(
                checked = feature.isActive,
                onToggle = feature.onClick,
                testTag = "xspace_cc_toggle_${feature.id}"
            )
        } else {
            Box(
                modifier = Modifier
                    .testTag("xspace_cc_action_${feature.id}")
                    .minimumInteractiveComponentSize()
                    .clip(ControlCenterActionShape)
                    .background(
                        if (feature.actionKind == ControlCenterActionKind.RUN || feature.isActive) CockpitFlame
                        else Color(0xFF2B2421)
                    )
                    .border(
                        0.9.dp,
                        if (feature.actionKind == ControlCenterActionKind.RUN || feature.isActive) CockpitFlameBright else CockpitFlame.copy(alpha = 0.6f),
                        ControlCenterActionShape
                    )
                    .clickable(onClick = feature.onClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = feature.actionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = if (feature.actionKind == ControlCenterActionKind.RUN || feature.isActive) Color(0xFF140B08) else CockpitText,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CyberBlockToggle(
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) CockpitFlame.copy(alpha = 0.34f) else Color(0xFF332D2A),
        animationSpec = tween(160),
        label = "cyber_toggle_track"
    )
    val trackBorder by animateColorAsState(
        targetValue = if (checked) CockpitFlame else CockpitBorderBright.copy(alpha = 0.65f),
        animationSpec = tween(160),
        label = "cyber_toggle_border"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) CockpitFlameBright else Color(0xFF7B726C),
        animationSpec = tween(160),
        label = "cyber_toggle_thumb"
    )
    val maxSlidePx = with(LocalDensity.current) { 20.dp.toPx() }
    val thumbProgressState = animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "cyber_toggle_offset"
    )

    Box(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .width(48.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(trackColor)
            .border(1.dp, trackBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onToggle)
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = thumbProgressState.value.toPx().coerceIn(0f, maxSlidePx)
                }
                .size(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(thumbColor)
        )
    }
}

@Composable
private fun ControlCenterCategoryCard(
    info: ControlCenterCategoryInfo,
    totalCount: Int,
    activeCount: Int,
    isSelected: Boolean,
    compact: Boolean,
    onSelect: () -> Unit
) {
    val cardShape = ControlCenterCategoryShape
    val hasActive = activeCount > 0
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> CockpitFlame.copy(alpha = 0.88f)
            hasActive -> CockpitFlame.copy(alpha = 0.56f)
            else -> CockpitBorder
        },
        animationSpec = tween(200),
        label = "cc_cat_border_${info.category.name}"
    )
    val iconBg by animateColorAsState(
        targetValue = if (hasActive || isSelected) CockpitFlame.copy(alpha = 0.18f) else Color(0xFF2A2523),
        animationSpec = tween(200),
        label = "cc_cat_icon_bg_${info.category.name}"
    )
    val iconTint by animateColorAsState(
        targetValue = if (hasActive || isSelected) CockpitFlameBright else CockpitText,
        animationSpec = tween(200),
        label = "cc_cat_icon_tint_${info.category.name}"
    )
    val pillBg by animateColorAsState(
        targetValue = if (hasActive) CockpitFlame else Color(0xFF2A2523),
        animationSpec = tween(200),
        label = "cc_cat_pill_bg_${info.category.name}"
    )
    val pillText by animateColorAsState(
        targetValue = if (hasActive) Color(0xFF140B08) else CockpitMuted,
        animationSpec = tween(200),
        label = "cc_cat_pill_txt_${info.category.name}"
    )

    Box(
        modifier = Modifier
            .testTag("xspace_cc_cat_${info.category.name.lowercase()}")
            .fillMaxWidth()
            .height(if (compact) 58.dp else 70.dp)
            .clip(cardShape)
            .background(
                if (isSelected) Color(0xFF261E1B).copy(alpha = 0.96f)
                else Color(0xFF1E1A18).copy(alpha = 0.94f)
            )
            .border(1.dp, borderColor, cardShape)
            .clickable(onClick = onSelect)
    ) {
        // Left chamfer flame accent bar matching Screenshot 2 selected card state
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(CockpitFlame)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 34.dp else 40.dp)
                    .clip(CircleShape)
                    .background(iconBg)
                    .border(
                        0.8.dp,
                        if (hasActive || isSelected) CockpitFlame.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = info.icon,
                    contentDescription = info.title,
                    tint = iconTint,
                    modifier = Modifier.size(if (compact) 17.dp else 20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                if (!compact) {
                    Text(
                        text = info.eyebrow,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 1.3.sp
                        ),
                        color = if (hasActive || isSelected) CockpitFlameBright else CockpitMuted,
                        maxLines = 1
                    )
                }
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 14.sp else 16.sp,
                        lineHeight = 18.sp
                    ),
                    color = CockpitText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Text(
                        text = info.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        ),
                        color = CockpitSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(pillBg)
                    .border(
                        0.8.dp,
                        if (hasActive) CockpitFlameBright else CockpitBorderBright,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (hasActive) "$activeCount ON" else "$totalCount",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 9.sp else 10.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = pillText,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun XSpaceBatteryThermalTabPanel(
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    onSelectCpuMode: (CpuMode) -> Unit,
    onApplyPreset: (XSpacePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = ControlPanelCardShape
    Row(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Power & Thermal metrics
        Column(
            modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight()
                .clip(cardShape)
                .background(CockpitSurface)
                .border(1.dp, CockpitBorder, cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = if (telemetry.isCharging) CockpitGreen else CockpitFlame,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "POWER & THERMAL",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    ),
                    color = CockpitText
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricReadout("BATTERY", "${telemetry.batteryPercent}%", if (telemetry.isCharging) "CHARGING" else "DISCHARGING")
                MetricReadout(
                    "TEMP",
                    String.format(java.util.Locale.US, "%.1f°C", telemetry.batteryTempCelsius),
                    if (telemetry.batteryTempCelsius >= 40f) "WARM" else "OPTIMAL"
                )
                MetricReadout("VOLTAGE", "${telemetry.batteryVoltageMv}mV", "${telemetry.cpuCoreCount} Cores")
            }
        }

        // Right: Performance / Power Mode & Quick Presets
        Column(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight()
                .clip(cardShape)
                .background(CockpitSurface)
                .border(1.dp, CockpitBorder, cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = CockpitFlameBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "THERMAL & CPU PROFILE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    ),
                    color = CockpitText
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CpuMode.entries.forEach { mode ->
                    val sel = settings.cpuMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(ControlModeChipShape)
                            .background(if (sel) CockpitFlame else CockpitSurfaceElevated)
                            .border(0.8.dp, if (sel) CockpitFlameBright else CockpitBorder, ControlModeChipShape)
                            .clickable { onSelectCpuMode(mode) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.compactChipLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = if (sel) Color(0xFF140B08) else CockpitText
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                XSpacePreset.entries.forEach { preset ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CockpitSurfaceElevated)
                            .border(0.8.dp, CockpitBorderBright, RoundedCornerShape(10.dp))
                            .clickable { onApplyPreset(preset) }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CockpitFlameBright
                            )
                            Text(
                                text = preset.tagline,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = CockpitMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricReadout(label: String, value: String, hint: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                letterSpacing = 1.2.sp,
                fontSize = 10.sp
            ),
            color = CockpitMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = CockpitText
        )
        Text(
            text = hint,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = CockpitFlameBright
        )
    }
}

@Composable
fun XSpaceControlsTabPanel(
    brightnessFraction: Float,
    volumeFraction: Float,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onNavigateAddApps: () -> Unit,
    onNavigatePermissions: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenTour: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = ControlPanelCardShape
    Row(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Live Brightness & Volume sliders
        Column(
            modifier = Modifier
                .weight(0.48f)
                .fillMaxHeight()
                .clip(cardShape)
                .background(CockpitSurface)
                .border(1.dp, CockpitBorder, cardShape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.BrightnessHigh, contentDescription = "Brightness", tint = CockpitAmber, modifier = Modifier.size(20.dp))
                Slider(
                    value = brightnessFraction.coerceIn(0f, 1f),
                    onValueChange = onBrightnessChange,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = CockpitFlameBright,
                        activeTrackColor = CockpitFlame,
                        inactiveTrackColor = CockpitBorder
                    )
                )
                Text(
                    text = "${(brightnessFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = CockpitText,
                    modifier = Modifier.width(36.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Volume", tint = CockpitFlameBright, modifier = Modifier.size(20.dp))
                Slider(
                    value = volumeFraction.coerceIn(0f, 1f),
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = CockpitFlameBright,
                        activeTrackColor = CockpitFlame,
                        inactiveTrackColor = CockpitBorder
                    )
                )
                Text(
                    text = "${(volumeFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
                    color = CockpitText,
                    modifier = Modifier.width(36.dp)
                )
            }
        }

        // Right: Quick Navigation actions
        Column(
            modifier = Modifier
                .weight(0.52f)
                .fillMaxHeight()
                .clip(cardShape)
                .background(CockpitSurface)
                .border(1.dp, CockpitBorder, cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickNavTile("Add Games", Icons.Rounded.Add, onNavigateAddApps, Modifier.weight(1f))
                QuickNavTile("Control Center", Icons.Rounded.Layers, onOpenControlCenter, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickNavTile("Permissions", Icons.Rounded.Security, onNavigatePermissions, Modifier.weight(1f))
                QuickNavTile("Settings", Icons.Rounded.Settings, onNavigateSettings, Modifier.weight(1f))
                QuickNavTile("Guide", Icons.AutoMirrored.Rounded.HelpOutline, onOpenTour, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickNavTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(ControlQuickTileShape)
            .background(CockpitSurfaceElevated)
            .border(0.8.dp, CockpitBorderBright, ControlQuickTileShape)
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = CockpitFlameBright, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = CockpitText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
