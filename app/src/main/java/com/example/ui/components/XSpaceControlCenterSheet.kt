package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

data class ControlCenterFeature(
    val id: String,
    val category: ControlCenterCategory,
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector,
    val isActive: Boolean,
    val statusBadge: String,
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
    modifier: Modifier = Modifier
) {
    val allFeatures = remember(
        settings,
        telemetry,
        hyperPerfState,
        autoBrightness,
        autoRotate,
        isOverlayServiceRunning
    ) {
        listOf(
            // PERFORMANCE
            ControlCenterFeature(
                id = "turbo_x",
                category = ControlCenterCategory.PERFORMANCE,
                title = "Turbo X Engine",
                subtitle = if (settings.turboXMode) "Peak boost armed" else "Balanced scheduler",
                icon = Icons.Rounded.Bolt,
                isActive = settings.turboXMode,
                statusBadge = if (settings.turboXMode) "ON" else "OFF",
                onClick = onToggleTurboX
            ),
            ControlCenterFeature(
                id = "gpu_boost",
                category = ControlCenterCategory.PERFORMANCE,
                title = "GPU Acceleration",
                subtitle = if (settings.increaseGpuPerformance) "Enhanced rendering" else "Default pipeline",
                icon = Icons.Rounded.Speed,
                isActive = settings.increaseGpuPerformance,
                statusBadge = if (settings.increaseGpuPerformance) "ON" else "OFF",
                onClick = onToggleGpuBoost
            ),
            ControlCenterFeature(
                id = "fps_target",
                category = ControlCenterCategory.PERFORMANCE,
                title = "Frame Rate Target",
                subtitle = "${settings.frameRateTarget} FPS cap",
                icon = Icons.Rounded.MonitorHeart,
                isActive = settings.frameRateTarget >= 90,
                statusBadge = "${settings.frameRateTarget}",
                onClick = onCycleFrameRate
            ),
            ControlCenterFeature(
                id = "refresh_lock",
                category = ControlCenterCategory.PERFORMANCE,
                title = "120Hz Refresh Lock",
                subtitle = "${telemetry.displayRefreshRateHz}Hz active",
                icon = Icons.Rounded.Speed,
                isActive = settings.systemRefreshLockEnabled,
                statusBadge = if (settings.systemRefreshLockEnabled) "ON" else "OFF",
                onClick = { onToggleSystemRefreshLock(!settings.systemRefreshLockEnabled) }
            ),
            ControlCenterFeature(
                id = "boost_ram",
                category = ControlCenterCategory.PERFORMANCE,
                title = "RAM Booster",
                subtitle = "${telemetry.ramAvailableMb} MB free",
                icon = Icons.Rounded.Memory,
                isActive = false,
                statusBadge = "RUN",
                onClick = onBoostRam
            ),
            ControlCenterFeature(
                id = "clear_cache",
                category = ControlCenterCategory.PERFORMANCE,
                title = "Clear Cache",
                subtitle = "Purge temp files",
                icon = Icons.Rounded.CleaningServices,
                isActive = false,
                statusBadge = "RUN",
                onClick = onClearCache
            ),

            // VISUAL
            ControlCenterFeature(
                id = "overlay_service",
                category = ControlCenterCategory.VISUAL,
                title = "Floating Overlay",
                subtitle = if (isOverlayServiceRunning) "HUD active" else "Tap to launch HUD",
                icon = Icons.Rounded.Layers,
                isActive = isOverlayServiceRunning,
                statusBadge = if (isOverlayServiceRunning) "ON" else "OFF",
                onClick = onToggleOverlayService
            ),
            ControlCenterFeature(
                id = "crosshair",
                category = ControlCenterCategory.VISUAL,
                title = "Tactical Crosshair",
                subtitle = settings.crosshairStyle.label,
                icon = Icons.Rounded.GpsFixed,
                isActive = settings.crosshairStyle != CrosshairStyle.NONE,
                statusBadge = if (settings.crosshairStyle != CrosshairStyle.NONE) "ON" else "OFF",
                onClick = onCycleCrosshair
            ),
            ControlCenterFeature(
                id = "screen_color",
                category = ControlCenterCategory.VISUAL,
                title = "Screen Color Filter",
                subtitle = settings.screenColorMode.label,
                icon = Icons.Rounded.ColorLens,
                isActive = settings.screenColorMode != ScreenColorMode.DEFAULT,
                statusBadge = if (settings.screenColorMode != ScreenColorMode.DEFAULT) "ON" else "OFF",
                onClick = onCycleScreenColor
            ),
            ControlCenterFeature(
                id = "info_hud",
                category = ControlCenterCategory.VISUAL,
                title = "Active Info HUD",
                subtitle = "FPS & temp badge",
                icon = Icons.Rounded.Visibility,
                isActive = settings.activeInfoHud,
                statusBadge = if (settings.activeInfoHud) "ON" else "OFF",
                onClick = onToggleActiveInfo
            ),
            ControlCenterFeature(
                id = "inapp_hud",
                category = ControlCenterCategory.VISUAL,
                title = "Quick Overlay Deck",
                subtitle = "Preview landscape HUD",
                icon = Icons.Rounded.Palette,
                isActive = false,
                statusBadge = "OPEN",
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
                icon = Icons.Rounded.Speed,
                isActive = settings.reducePingEnabled || settings.wifiLowLatencyLockEnabled,
                statusBadge = if (settings.reducePingEnabled || settings.wifiLowLatencyLockEnabled) "ON" else "OFF",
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
                icon = Icons.Rounded.NetworkPing,
                isActive = telemetry.pingMs != null && telemetry.pingMs <= 65,
                statusBadge = "RUN",
                onClick = onRunPingTest
            ),
            ControlCenterFeature(
                id = "session_monitor",
                category = ControlCenterCategory.NETWORK,
                title = "Session Monitor",
                subtitle = "Hyper Performance Lab",
                icon = Icons.Rounded.MonitorHeart,
                isActive = hyperPerfState.wifiLockActive || hyperPerfState.selfThrottleYieldActive,
                statusBadge = if (hyperPerfState.wifiLockActive || hyperPerfState.selfThrottleYieldActive) "ON" else "OFF",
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
                icon = Icons.Rounded.Equalizer,
                isActive = settings.eqPreset != EqPreset.OFF,
                statusBadge = if (settings.eqPreset != EqPreset.OFF) "ON" else "OFF",
                onClick = onCycleEqPreset
            ),
            ControlCenterFeature(
                id = "ui_sound",
                category = ControlCenterCategory.AUDIO,
                title = "UI Tactile SFX",
                subtitle = if (settings.xSpaceUiSoundEnabled) "Cockpit clicks on" else "Muted",
                icon = if (settings.xSpaceUiSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                isActive = settings.xSpaceUiSoundEnabled,
                statusBadge = if (settings.xSpaceUiSoundEnabled) "ON" else "OFF",
                onClick = onToggleXSpaceUiSound
            ),

            // SYSTEM
            ControlCenterFeature(
                id = "dnd",
                category = ControlCenterCategory.SYSTEM,
                title = "Do Not Disturb",
                subtitle = "Block interruptions",
                icon = Icons.Rounded.DoNotDisturbOn,
                isActive = settings.dndMode,
                statusBadge = if (settings.dndMode) "ON" else "OFF",
                onClick = onToggleDnd
            ),
            ControlCenterFeature(
                id = "no_notif",
                category = ControlCenterCategory.SYSTEM,
                title = "Mute Notifications",
                subtitle = "Silence pop-ups",
                icon = Icons.Rounded.NotificationsOff,
                isActive = settings.notificationMuteMode,
                statusBadge = if (settings.notificationMuteMode) "ON" else "OFF",
                onClick = onToggleNoNotif
            ),
            ControlCenterFeature(
                id = "auto_brightness",
                category = ControlCenterCategory.SYSTEM,
                title = "Auto-Brightness",
                subtitle = "Adaptive display",
                icon = Icons.Rounded.BrightnessAuto,
                isActive = autoBrightness,
                statusBadge = if (autoBrightness) "ON" else "OFF",
                onClick = onToggleAutoBrightness
            ),
            ControlCenterFeature(
                id = "auto_rotate",
                category = ControlCenterCategory.SYSTEM,
                title = "Auto-Rotate",
                subtitle = "Screen orientation",
                icon = Icons.Rounded.ScreenRotation,
                isActive = autoRotate,
                statusBadge = if (autoRotate) "ON" else "OFF",
                onClick = onToggleAutoRotate
            )
        )
    }

    val filtered = remember(allFeatures, selectedCategory) {
        if (selectedCategory == ControlCenterCategory.ALL) allFeatures
        else allFeatures.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Dimmed clickable scrim
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        // Chamfered bottom Control Center sheet (exact Screenshot 2 layout!)
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(220)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(220)
            ) + fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val sheetShape = remember { CutCornerShape(topStart = 20.dp, topEnd = 20.dp) }
            Column(
                modifier = Modifier
                    .testTag("xspace_control_center_sheet")
                    .fillMaxWidth()
                    .heightIn(min = 190.dp, max = 300.dp)
                    .clip(sheetShape)
                    .background(CockpitSurfaceGlass)
                    .border(1.dp, CockpitBorderBright.copy(alpha = 0.72f), sheetShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header: vertical orange bar + title + category chips + skewed close X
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
                        Text(
                            text = "Control Center",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            ),
                            color = CockpitText,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ControlCenterCategory.entries.forEach { cat ->
                                val isSel = cat == selectedCategory
                                val chipBg by animateColorAsState(
                                    targetValue = if (isSel) CockpitFlame else CockpitSurfaceElevated,
                                    animationSpec = tween(180),
                                    label = "cat_bg_${cat.name}"
                                )
                                val chipText by animateColorAsState(
                                    targetValue = if (isSel) Color(0xFF140B08) else CockpitSecondary,
                                    animationSpec = tween(180),
                                    label = "cat_txt_${cat.name}"
                                )
                                Box(
                                    modifier = Modifier
                                        .testTag("xspace_cc_cat_${cat.name.lowercase()}")
                                        .minimumInteractiveComponentSize()
                                        .clip(parallelogramShape(10f))
                                        .background(chipBg)
                                        .border(
                                            0.8.dp,
                                            if (isSel) CockpitFlame else CockpitBorder,
                                            parallelogramShape(10f)
                                        )
                                        .clickable { onSelectCategory(cat) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            letterSpacing = 1.sp
                                        ),
                                        color = chipText
                                    )
                                }
                            }
                        }
                    }

                    // Skewed parallelogram close X button (exact Screenshot 2 match!)
                    val closeShape = remember { parallelogramShape(14f) }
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

                // Categorized feature card grid (exact Screenshot 2 card anatomy!)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 210.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    contentPadding = PaddingValues(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        ControlCenterFeatureCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCenterFeatureCard(item: ControlCenterFeature) {
    val cardShape = remember { CutCornerShape(topEnd = 14.dp, bottomStart = 8.dp) }
    val borderColor by animateColorAsState(
        targetValue = if (item.isActive) CockpitFlame.copy(alpha = 0.78f) else CockpitBorder,
        animationSpec = tween(200),
        label = "cc_border_${item.id}"
    )
    val iconBg by animateColorAsState(
        targetValue = if (item.isActive) CockpitFlame.copy(alpha = 0.18f) else Color(0xFF2A2523),
        animationSpec = tween(200),
        label = "cc_icon_bg_${item.id}"
    )
    val iconTint by animateColorAsState(
        targetValue = if (item.isActive) CockpitFlameBright else CockpitText,
        animationSpec = tween(200),
        label = "cc_icon_tint_${item.id}"
    )
    val pillBg by animateColorAsState(
        targetValue = if (item.isActive) CockpitFlame else Color(0xFF2A2523),
        animationSpec = tween(200),
        label = "cc_pill_bg_${item.id}"
    )
    val pillText by animateColorAsState(
        targetValue = if (item.isActive) Color(0xFF140B08) else CockpitMuted,
        animationSpec = tween(200),
        label = "cc_pill_txt_${item.id}"
    )

    Row(
        modifier = Modifier
            .testTag("xspace_cc_item_${item.id}")
            .fillMaxWidth()
            .height(72.dp)
            .clip(cardShape)
            .background(Color(0xFF1E1A18).copy(alpha = 0.94f))
            .border(1.dp, borderColor, cardShape)
            .clickable { item.onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconBg)
                .border(0.8.dp, if (item.isActive) CockpitFlame.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = item.category.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp,
                    letterSpacing = 1.4.sp
                ),
                color = if (item.isActive) CockpitFlameBright else CockpitMuted,
                maxLines = 1
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp
                ),
                color = CockpitText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.subtitle.isNullOrBlank()) {
                Text(
                    text = item.subtitle,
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
                    if (item.isActive) CockpitFlameBright else CockpitBorderBright,
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.statusBadge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                ),
                color = pillText
            )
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
    val cardShape = remember { CutCornerShape(topEnd = 16.dp, bottomStart = 10.dp) }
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
                .background(CockpitSurface.copy(alpha = 0.92f))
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
                .background(CockpitSurface.copy(alpha = 0.92f))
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
                            .clip(parallelogramShape(10f))
                            .background(if (sel) CockpitFlame else CockpitSurfaceElevated)
                            .border(0.8.dp, if (sel) CockpitFlameBright else CockpitBorder, parallelogramShape(10f))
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
    val cardShape = remember { CutCornerShape(topEnd = 16.dp, bottomStart = 10.dp) }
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
                .background(CockpitSurface.copy(alpha = 0.92f))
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
                .background(CockpitSurface.copy(alpha = 0.92f))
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
            .clip(CutCornerShape(topEnd = 10.dp))
            .background(CockpitSurfaceElevated)
            .border(0.8.dp, CockpitBorderBright, CutCornerShape(topEnd = 10.dp))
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
