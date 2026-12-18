package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Brightness2
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AudioFxEngineStatus
import com.example.data.AudioRouteLatencyMode
import com.example.data.CrosshairColorOption
import com.example.data.CrosshairSlotProfile
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameAudioEnhancer
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.StorageCleanPhase
import com.example.data.StorageCleanUiState
import com.example.data.StoragePressureLevel
import com.example.data.StorageRamHealthSnapshot
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ProToolkitStudioTab(val title: String, val icon: ImageVector) {
    AIM_GUARD("Aim & AFK", Icons.Rounded.MyLocation),
    AUDIO_PRO("Footsteps EQ", Icons.Rounded.GraphicEq),
    STORAGE_CLEAN("Storage & RAM", Icons.Rounded.Storage)
}

/**
 * Compact 3-chip Pro Tactical Bar used on Cockpit / Telemetry / X-Game Space.
 */
@Composable
fun ProTacticalLaunchStrip(
    settings: GameTurboSettings,
    storageHealth: StorageRamHealthSnapshot,
    accentColor: Color,
    compact: Boolean = false,
    onOpenStudio: (ProToolkitStudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val storageAlertColor = when (storageHealth.pressureLevel) {
        StoragePressureLevel.THROTTLE_RISK -> CrimsonTurbo
        StoragePressureLevel.MODERATE -> CyberAmber
        StoragePressureLevel.HEALTHY -> EmeraldBright
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pro_tactical_strip"),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        ProStripChip(
            title = "Aim & Guard",
            subtitle = if (settings.edgeMistouchGuard) "Guard ON" else settings.crosshairStyle.label,
            icon = Icons.Rounded.MyLocation,
            active = settings.crosshairStyle != CrosshairStyle.NONE || settings.edgeMistouchGuard,
            accent = accentColor,
            compact = compact,
            testTag = "pro_chip_aim_guard",
            onClick = { onOpenStudio(ProToolkitStudioTab.AIM_GUARD) },
            modifier = Modifier.weight(1f)
        )
        ProStripChip(
            title = "Footsteps",
            subtitle = if (settings.effectSoundEnabled && settings.eqPreset != EqPreset.OFF) {
                "+${String.format(Locale.US, "%.1f", settings.footstepsBoostDb)}dB"
            } else "Standard",
            icon = Icons.Rounded.GraphicEq,
            active = settings.effectSoundEnabled && settings.eqPreset != EqPreset.OFF,
            accent = ElectricCyan,
            compact = compact,
            testTag = "pro_chip_audio_pro",
            onClick = { onOpenStudio(ProToolkitStudioTab.AUDIO_PRO) },
            modifier = Modifier.weight(1f)
        )
        ProStripChip(
            title = "Storage",
            subtitle = if (storageHealth.storageTotalGb > 0f) {
                "${String.format(Locale.US, "%.1f", storageHealth.storageFreeGb)}GB Free"
            } else "Clean",
            icon = Icons.Rounded.Storage,
            active = storageHealth.pressureLevel != StoragePressureLevel.HEALTHY,
            accent = storageAlertColor,
            compact = compact,
            testTag = "pro_chip_storage_clean",
            onClick = { onOpenStudio(ProToolkitStudioTab.STORAGE_CLEAN) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ProStripChip(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    compact: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp, topEnd = 3.dp, bottomStart = 3.dp)
    Row(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .height(if (compact) 44.dp else 48.dp)
            .clip(shape)
            .background(if (active) accent.copy(alpha = 0.14f) else MidnightSurface.copy(alpha = 0.90f))
            .border(1.dp, if (active) accent.copy(alpha = 0.78f) else CyberBorder.copy(alpha = 0.7f), shape)
            .clickable { onClick() }
            .padding(horizontal = if (compact) 7.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (active) accent else TextSecondary,
            modifier = Modifier.size(if (compact) 15.dp else 17.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.sp,
                    lineHeight = 13.sp
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 10.sp,
                    lineHeight = 11.sp
                ),
                color = if (active) accent else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Unified Pro Tactical Studio Dialog hosting Feature 7, Feature 8, and Feature 9.
 */
@Composable
fun ProToolkitStudioDialog(
    visible: Boolean,
    initialTab: ProToolkitStudioTab,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    audioFxStatus: AudioFxEngineStatus,
    storageHealth: StorageRamHealthSnapshot,
    accentColor: Color,
    onSelectCrosshairStyle: (CrosshairStyle) -> Unit,
    onUpdateCrosshairConfig: (
        colorIndex: Int?,
        sizeDp: Float?,
        opacity: Float?,
        offsetX: Int?,
        offsetY: Int?
    ) -> Unit,
    onResetCrosshair: () -> Unit,
    onToggleEdgeMistouchGuard: (Boolean) -> Unit,
    onLaunchAfkDimmer: () -> Unit,
    onApplyAudioPro: (enabled: Boolean, preset: EqPreset, boostDb: Float, limiterEnabled: Boolean) -> Unit,
    onPlayAudioTestTone: () -> Unit,
    onRefreshStorageHealth: () -> Unit,
    onRunPreLaunchClean: () -> Unit,
    crosshairSlots: List<CrosshairSlotProfile> = CrosshairSlotProfile.defaultSlots(),
    onApplyCrosshairSlot: (Int) -> Unit = {},
    onSaveCrosshairSlot: (Int) -> Unit = {},
    onSelectAudioLatencyMode: (AudioRouteLatencyMode) -> Unit = {},
    onDismiss: () -> Unit
) {
    if (!visible) return
    var selectedTab by remember(initialTab) { androidx.compose.runtime.mutableStateOf(initialTab) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .safeDrawingPadding()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .testTag("pro_toolkit_studio_dialog")
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianVoid.copy(alpha = 0.98f))
                    .border(1.4.dp, accentColor.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PRO TACTICAL SUITE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = accentColor
                        )
                        Text(
                            text = "Crosshair Studio • Footsteps Audio Pro • Storage & RAM Guard",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .testTag("pro_studio_close_btn")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Pro Studio", tint = TextPrimary)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProToolkitStudioTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        Row(
                            modifier = Modifier
                                .testTag("pro_studio_tab_${tab.name}")
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) accentColor.copy(alpha = 0.22f) else CyberSlate)
                                .border(1.dp, if (selected) accentColor else CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .clickable { selectedTab = tab }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (selected) accentColor else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = CyberBorder.copy(alpha = 0.55f))

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (selectedTab) {
                        ProToolkitStudioTab.AIM_GUARD -> {
                            CrosshairAndMistouchCard(
                                settings = settings,
                                accentColor = accentColor,
                                animateVisuals = !settings.lowRamOverlayMode,
                                onSelectStyle = onSelectCrosshairStyle,
                                onUpdateConfig = onUpdateCrosshairConfig,
                                onResetConfig = onResetCrosshair,
                                onToggleEdgeMistouchGuard = onToggleEdgeMistouchGuard,
                                onLaunchAfkDimmer = {
                                    onDismiss()
                                    onLaunchAfkDimmer()
                                },
                                crosshairSlots = crosshairSlots,
                                onApplyCrosshairSlot = onApplyCrosshairSlot,
                                onSaveCrosshairSlot = onSaveCrosshairSlot
                            )
                        }
                        ProToolkitStudioTab.AUDIO_PRO -> {
                            FootstepsAudioProCard(
                                settings = settings,
                                audioFxStatus = audioFxStatus,
                                accentColor = ElectricCyan,
                                animateVisuals = !settings.lowRamOverlayMode,
                                onApplyAudioConfig = onApplyAudioPro,
                                onPlayTestTone = onPlayAudioTestTone,
                                onSelectLatencyMode = onSelectAudioLatencyMode
                            )
                        }
                        ProToolkitStudioTab.STORAGE_CLEAN -> {
                            StoragePressureCleanerCard(
                                health = storageHealth,
                                telemetry = telemetry,
                                lastFreedKb = settings.lastStorageFreedKb,
                                accentColor = EmeraldBright,
                                animateVisuals = !settings.lowRamOverlayMode,
                                onRefreshHealth = onRefreshStorageHealth,
                                onRunPreLaunchClean = onRunPreLaunchClean
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * FEATURE 7: Pro Crosshair Customizer, Edge Mistouch Guard & AFK Battery Saver Launcher
 */
@Composable
fun CrosshairAndMistouchCard(
    settings: GameTurboSettings,
    accentColor: Color,
    animateVisuals: Boolean = true,
    onSelectStyle: (CrosshairStyle) -> Unit,
    onUpdateConfig: (
        colorIndex: Int?,
        sizeDp: Float?,
        opacity: Float?,
        offsetX: Int?,
        offsetY: Int?
    ) -> Unit,
    onResetConfig: () -> Unit,
    onToggleEdgeMistouchGuard: (Boolean) -> Unit,
    onLaunchAfkDimmer: () -> Unit,
    crosshairSlots: List<CrosshairSlotProfile> = CrosshairSlotProfile.defaultSlots(),
    onApplyCrosshairSlot: (Int) -> Unit = {},
    onSaveCrosshairSlot: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeColorOption = CrosshairColorOption.entries[
        settings.crosshairColorIndex.coerceIn(0, CrosshairColorOption.entries.lastIndex)
    ]
    val activePreviewColor = Color(activeColorOption.hexArgb)
    val pulse = if (animateVisuals) {
        val inf = rememberInfiniteTransition(label = "crosshair_scope_pulse")
        val p by inf.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "scope_alpha"
        )
        p
    } else 0.7f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feature_7_aim_guard_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Live Interactive Scope Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.radialGradient(
                        listOf(activePreviewColor.copy(alpha = 0.14f), Color(0xFF060911))
                    )
                )
                .border(1.dp, activePreviewColor.copy(alpha = 0.55f * pulse), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 20.dp.toPx()
                val gridColor = CyberBorder.copy(alpha = 0.28f)
                var x = step
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
            }
            if (settings.crosshairStyle == CrosshairStyle.NONE) {
                Text(
                    text = "Select a Crosshair Style below",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
            } else {
                CrosshairOverlay(
                    style = settings.crosshairStyle,
                    colorIndex = settings.crosshairColorIndex,
                    sizeDp = settings.crosshairSizeDp,
                    opacity = settings.crosshairOpacity,
                    offsetX = settings.crosshairOffsetX,
                    offsetY = settings.crosshairOffsetY
                )
            }
            EdgeMistouchGuardOverlay(
                enabled = settings.edgeMistouchGuard,
                accentColor = ElectricCyan
            )
            Text(
                text = "${settings.crosshairStyle.label} • ${activeColorOption.label} • ${settings.crosshairSizeDp.roundToInt()}dp • (${settings.crosshairOffsetX}, ${settings.crosshairOffsetY})",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            )
        }

        // 10-Style Pro Crosshair Chips (#12 Horizontal Scrollable Studio)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrosshairStyle.entries.forEach { style ->
                val selected = settings.crosshairStyle == style
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("crosshair_style_${style.name}")
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accentColor.copy(alpha = 0.22f) else CyberSlate)
                        .border(1.dp, if (selected) accentColor else CyberBorder, RoundedCornerShape(10.dp))
                        .clickable { onSelectStyle(style) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3 Saved Crosshair Slots (#12)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            crosshairSlots.take(3).forEach { slot ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MidnightSurface)
                        .border(1.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .clickable { onApplyCrosshairSlot(slot.slotIndex) }
                            .padding(vertical = 4.dp)
                            .testTag("crosshair_slot_load_${slot.slotIndex}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(slot.name, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberSlate)
                            .clickable { onSaveCrosshairSlot(slot.slotIndex) }
                            .padding(vertical = 3.dp)
                            .testTag("crosshair_slot_save_${slot.slotIndex}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Save #${slot.slotIndex + 1}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        // Color Swatches
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Reticle Color", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CrosshairColorOption.entries.forEachIndexed { idx, opt ->
                    val selected = settings.crosshairColorIndex == idx
                    val swatchColor = Color(opt.hexArgb)
                    Box(
                        modifier = Modifier
                            .testTag("crosshair_color_$idx")
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onUpdateConfig(idx, null, null, null, null) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selected) 30.dp else 24.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else CyberBorder,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }

        // Size & Opacity Sliders
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Reticle Size", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                Text("${settings.crosshairSizeDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium, color = accentColor)
            }
            Slider(
                value = settings.crosshairSizeDp,
                onValueChange = { onUpdateConfig(null, it, null, null, null) },
                valueRange = 32f..76f,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.testTag("slider_crosshair_size")
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Opacity", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                Text("${(settings.crosshairOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = accentColor)
            }
            Slider(
                value = settings.crosshairOpacity,
                onValueChange = { onUpdateConfig(null, null, it, null, null) },
                valueRange = 0.35f..1f,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.testTag("slider_crosshair_opacity")
            )
        }

        // Micro-Offset Calibration Pad + Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Micro Alignment", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Text(
                    "Offset X:${settings.crosshairOffsetX}px  Y:${settings.crosshairOffsetY}px",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NudgeIconButton(Icons.Rounded.ArrowBack, "Nudge Left", "crosshair_nudge_left") {
                    onUpdateConfig(null, null, null, settings.crosshairOffsetX - 2, null)
                }
                NudgeIconButton(Icons.Rounded.ArrowUpward, "Nudge Up", "crosshair_nudge_up") {
                    onUpdateConfig(null, null, null, null, settings.crosshairOffsetY - 2)
                }
                NudgeIconButton(Icons.Rounded.ArrowDownward, "Nudge Down", "crosshair_nudge_down") {
                    onUpdateConfig(null, null, null, null, settings.crosshairOffsetY + 2)
                }
                NudgeIconButton(Icons.Rounded.ArrowForward, "Nudge Right", "crosshair_nudge_right") {
                    onUpdateConfig(null, null, null, settings.crosshairOffsetX + 2, null)
                }
                NudgeIconButton(Icons.Rounded.Refresh, "Reset Crosshair", "crosshair_reset_btn") {
                    onResetConfig()
                }
            }
        }

        // Edge Mistouch Guard Toggle Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MidnightSurface)
                .border(
                    1.dp,
                    if (settings.edgeMistouchGuard) ElectricCyan.copy(alpha = 0.7f) else CyberBorder.copy(alpha = 0.6f),
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = ElectricCyan)
                Column {
                    Text("Edge Mistouch Guard", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(
                        "Blocks accidental Android back-swipe along screen edges",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Switch(
                checked = settings.edgeMistouchGuard,
                onCheckedChange = onToggleEdgeMistouchGuard,
                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyan, checkedTrackColor = ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("switch_edge_mistouch_guard")
            )
        }

        // AFK OLED Battery Saver Dimmer Launch Button
        Button(
            onClick = onLaunchAfkDimmer,
            colors = ButtonDefaults.buttonColors(containerColor = CyberElevated),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(1.dp, CyberAmber.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                .testTag("btn_launch_afk_dimmer")
        ) {
            Icon(Icons.Rounded.Brightness2, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("ENGAGE AFK OLED DIMMER", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

@Composable
private fun NudgeIconButton(
    icon: ImageVector,
    description: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(CyberElevated)
            .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = TextPrimary, modifier = Modifier.size(16.dp))
    }
}

/**
 * FEATURE 7B: Animated Pure-OLED AFK Battery Saver Dimmer Overlay with Slide-to-Wake Pill.
 */
@Composable
fun AfkDimmerOverlay(
    visible: Boolean,
    telemetry: HardwareTelemetry,
    settings: GameTurboSettings,
    onUnlock: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)),
        exit = fadeOut(tween(220))
    ) {
        var elapsedSec by remember { mutableLongStateOf(0L) }
        LaunchedEffect(visible) {
            elapsedSec = 0L
            while (visible) {
                delay(1000L)
                elapsedSec++
            }
        }

        val inf = rememberInfiniteTransition(label = "afk_dimmer_anim")
        val breathAlpha by inf.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "afk_breath"
        )
        val driftX by inf.animateFloat(
            initialValue = -8f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
            label = "afk_drift"
        )

        var dragOffsetPx by remember { mutableFloatStateOf(0f) }
        val mins = elapsedSec / 60L
        val secs = elapsedSec % 60L
        val timerLabel = String.format(Locale.US, "%02d:%02d", mins, secs)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .pointerInput(Unit) { detectTapGestures { } }
                .safeDrawingPadding()
                .padding(24.dp)
                .testTag("afk_dimmer_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.offset { IntOffset(driftX.roundToInt(), 0) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF05070C))
                        .border(2.dp, ElectricCyan.copy(alpha = 0.55f * breathAlpha), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Brightness2,
                            contentDescription = "AFK Battery Saver",
                            tint = ElectricCyan.copy(alpha = breathAlpha),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = timerLabel,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "OLED DIMMER",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan.copy(alpha = 0.8f)
                        )
                    }
                }

                Text(
                    text = "Bat ${telemetry.batteryPercent}% • ${telemetry.batteryTempCelsius}°C • ${telemetry.actualFps} FPS • ${settings.cpuMode.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )

                // Interactive Slide-to-Wake or Tap Pill
                Box(
                    modifier = Modifier
                        .testTag("afk_dimmer_unlock_btn")
                        .widthIn(min = 240.dp, max = 300.dp)
                        .height(54.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF0E1420))
                        .border(1.2.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                        .clickable { onUnlock() }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (dragOffsetPx >= 90f) onUnlock()
                                    dragOffsetPx = 0f
                                },
                                onDragCancel = { dragOffsetPx = 0f }
                            ) { change, dragAmount ->
                                change.consume()
                                dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, 180f)
                                if (dragOffsetPx >= 135f) {
                                    onUnlock()
                                }
                            }
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.25f))
                            .border(1.dp, ElectricCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = "Unlock AFK Dimmer",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "SLIDE OR TAP TO WAKE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

/**
 * FEATURE 8: Multi-Band Footsteps Audio Pro (DynamicsProcessing API 28+ / Equalizer + Spectrum UI)
 */
@Composable
fun FootstepsAudioProCard(
    settings: GameTurboSettings,
    audioFxStatus: AudioFxEngineStatus,
    accentColor: Color = ElectricCyan,
    animateVisuals: Boolean = true,
    onApplyAudioConfig: (enabled: Boolean, preset: EqPreset, boostDb: Float, limiterEnabled: Boolean) -> Unit,
    onPlayTestTone: () -> Unit,
    onSelectLatencyMode: (AudioRouteLatencyMode) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeEnabled = settings.effectSoundEnabled && settings.eqPreset != EqPreset.OFF
    val liveBands = GameAudioEnhancer.computeBandGainsDb(
        enabled = activeEnabled,
        preset = settings.eqPreset,
        footstepsBoostDb = settings.footstepsBoostDb,
        limiterEnabled = settings.audioLimiterEnabled
    )
    val bandLabels = GameAudioEnhancer.BAND_LABELS

    val phase = if (animateVisuals && activeEnabled) {
        val inf = rememberInfiniteTransition(label = "audio_spectrum_wave")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
            label = "wave_phase"
        )
        p
    } else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feature_8_audio_pro_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Engine Header & Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Hearing, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                Text(
                    "Multi-Band Footsteps Audio",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = audioFxStatus.engineType,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1
                )
            }
        }

        // Animated 5-Band Spectrum Visualizer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF070B14))
                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("audio_eq_spectrum_canvas")
                ) {
                    val midY = size.height * 0.58f
                    drawLine(
                        color = CyberBorder.copy(alpha = 0.45f),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 1.dp.toPx()
                    )
                    val colW = size.width / liveBands.size
                    val curvePath = Path()
                    liveBands.forEachIndexed { idx, gainDb ->
                        val osc = if (activeEnabled && animateVisuals) {
                            (sin((phase + idx * 1.15f).toDouble()) * 0.45).toFloat()
                        } else 0f
                        val effectiveDb = (gainDb + osc).coerceIn(-6f, 9f)
                        val normY = midY - (effectiveDb / 9f) * (size.height * 0.48f)
                        val cx = colW * idx + colW / 2f
                        val barW = colW * 0.36f
                        val topY = minOf(midY, normY)
                        val barH = kotlin.math.abs(midY - normY).coerceAtLeast(4.dp.toPx())
                        val barColor = when {
                            idx == 3 && activeEnabled -> EmeraldBright
                            gainDb >= 0f -> accentColor
                            else -> CyberAmber
                        }
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(barColor, barColor.copy(alpha = 0.28f))),
                            topLeft = Offset(cx - barW / 2f, topY),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        if (idx == 0) curvePath.moveTo(cx, normY) else curvePath.lineTo(cx, normY)
                    }
                    drawPath(
                        path = curvePath,
                        color = EmeraldBright.copy(alpha = 0.78f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    bandLabels.forEachIndexed { idx, lbl ->
                        Text(
                            text = "$lbl\n${String.format(Locale.US, "%+.1f", liveBands[idx])}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
                            color = if (idx == 3 && activeEnabled) EmeraldBright else TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Preset Selector Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EqPreset.entries.forEach { preset ->
                val selected = settings.eqPreset == preset && (preset == EqPreset.OFF || settings.effectSoundEnabled)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("audio_preset_${preset.name}")
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accentColor.copy(alpha = 0.22f) else CyberSlate)
                        .border(1.dp, if (selected) accentColor else CyberBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            onApplyAudioConfig(
                                preset != EqPreset.OFF,
                                preset,
                                settings.footstepsBoostDb,
                                settings.audioLimiterEnabled
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Footsteps Boost Slider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Footsteps Clarity Boost (3.6kHz)", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                Text("+${String.format(Locale.US, "%.1f", settings.footstepsBoostDb)} dB", style = MaterialTheme.typography.labelMedium, color = EmeraldBright)
            }
            Slider(
                value = settings.footstepsBoostDb,
                onValueChange = { boost ->
                    onApplyAudioConfig(
                        settings.eqPreset != EqPreset.OFF || boost > 0f,
                        if (settings.eqPreset == EqPreset.OFF) EqPreset.FPS_FOOTSTEPS else settings.eqPreset,
                        boost,
                        settings.audioLimiterEnabled
                    )
                },
                valueRange = 0f..8f,
                colors = SliderDefaults.colors(thumbColor = EmeraldBright, activeTrackColor = EmeraldBright),
                modifier = Modifier.testTag("slider_footsteps_boost")
            )
        }

        // Gunfire Limiter Toggle + Test Ping
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Gunfire Peak Limiter", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    "Prevents harsh explosion clipping while preserving footsteps",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Switch(
                checked = settings.audioLimiterEnabled,
                onCheckedChange = { lim ->
                    onApplyAudioConfig(
                        settings.effectSoundEnabled,
                        settings.eqPreset,
                        settings.footstepsBoostDb,
                        lim
                    )
                },
                colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("switch_audio_limiter")
            )
        }

        // Spatial Latency Route Calibration (#18 Wired Ultra-Low / BT Lip-Sync)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AudioRouteLatencyMode.entries.forEach { mode ->
                val selected = settings.v13AudioLatencyMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accentColor.copy(alpha = 0.22f) else CyberSlate)
                        .border(1.dp, if (selected) accentColor else CyberBorder, RoundedCornerShape(10.dp))
                        .clickable { onSelectLatencyMode(mode) }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("audio_latency_mode_${mode.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${mode.label}\n${mode.targetOffsetMs}ms",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) accentColor else TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 12.sp
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onPlayTestTone,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_audio_test_tone")
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("TEST TACTICAL AUDIO PING", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

/**
 * FEATURE 9: Pre-Launch Storage & RAM Pressure Cleaner Card + Animated Cleaning Dialog
 */
@Composable
fun StoragePressureCleanerCard(
    health: StorageRamHealthSnapshot,
    telemetry: HardwareTelemetry,
    lastFreedKb: Long,
    accentColor: Color = EmeraldBright,
    animateVisuals: Boolean = true,
    onRefreshHealth: () -> Unit,
    onRunPreLaunchClean: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pressureColor = when (health.pressureLevel) {
        StoragePressureLevel.THROTTLE_RISK -> CrimsonTurbo
        StoragePressureLevel.MODERATE -> CyberAmber
        StoragePressureLevel.HEALTHY -> EmeraldBright
    }
    val storageProgress by animateFloatAsState(
        targetValue = (health.storageUsedPercent / 100f).coerceIn(0.05f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "storage_ring"
    )
    val ramProgress by animateFloatAsState(
        targetValue = ((health.ramUsedPercent.takeIf { it > 0 } ?: telemetry.ramUsedPercent) / 100f).coerceIn(0.05f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ram_ring"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feature_9_storage_cleaner_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Storage, contentDescription = null, tint = pressureColor, modifier = Modifier.size(18.dp))
                Text(
                    "Storage & RAM Pressure Guard",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(pressureColor.copy(alpha = 0.16f))
                    .border(1.dp, pressureColor.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = health.pressureLevel.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = pressureColor
                )
            }
        }

        // Dual Animated Rings (Flash Storage + RAM)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MidnightSurface)
                .border(1.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StorageTelemetryRing(
                progress = storageProgress,
                label = "${health.storageUsedPercent}%",
                subLabel = "${String.format(Locale.US, "%.1f", health.storageFreeGb)} GB Free",
                accentColor = pressureColor,
                size = 86.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Internal: ${String.format(Locale.US, "%.1f", health.storageTotalGb)} GB",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Cache: ${health.appCacheKb + health.externalCacheKb} KB",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberAmber
                )
                if (health.zramTotalMb > 0L) {
                    Text(
                        text = "ZRAM Swap: ${health.zramTotalMb} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
                if (lastFreedKb > 0L) {
                    Text(
                        text = "Last Clean: $lastFreedKb KB",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldBright
                    )
                }
            }
            StorageTelemetryRing(
                progress = ramProgress,
                label = "${health.ramUsedPercent.takeIf { it > 0 } ?: telemetry.ramUsedPercent}%",
                subLabel = "RAM Used",
                accentColor = ElectricCyan,
                size = 86.dp
            )
        }

        Text(
            text = health.advice,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRefreshHealth,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("btn_refresh_storage_health")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Rescan Storage", tint = TextPrimary, modifier = Modifier.size(18.dp))
            }
            Button(
                onClick = onRunPreLaunchClean,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor.copy(alpha = 0.22f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.2.dp, accentColor, RoundedCornerShape(12.dp))
                    .testTag("btn_run_storage_clean")
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "RUN PRE-LAUNCH CLEANUP",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StorageTelemetryRing(
    progress: Float,
    label: String,
    subLabel: String,
    accentColor: Color,
    size: Dp = 86.dp
) {
    val sweep = (progress.coerceIn(0f, 1f)) * 270f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 6.dp.toPx()
                val inset = strokeWidth / 2f + 2.dp.toPx()
                val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
                val topLeft = Offset(inset, inset)
                drawArc(
                    color = CyberSlate,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(accentColor.copy(alpha = 0.7f), accentColor, Color.White.copy(alpha = 0.9f), accentColor)
                    ),
                    startAngle = 135f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        }
        Text(
            text = subLabel,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StoragePressureCleanerDialog(
    state: StorageCleanUiState,
    onReClean: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val animatedProgress by animateFloatAsState(
        targetValue = state.progress.coerceIn(0f, 1f),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "storage_clean_progress"
    )
    val isDone = state.phase == StorageCleanPhase.COMPLETED
    val accent = if (isDone) EmeraldBright else ElectricCyan

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .safeDrawingPadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .testTag("storage_clean_dialog")
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianVoid)
                    .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDone) "STORAGE & RAM READY" else "PRE-LAUNCH CLEANER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = accent
                        )
                        Text(
                            text = state.phase.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .testTag("storage_clean_close_btn")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close cleaner dialog", tint = TextPrimary)
                    }
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = accent,
                    trackColor = CyberSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                val steps = listOf(
                    StorageCleanPhase.SCANNING,
                    StorageCleanPhase.CLEANING_CACHE,
                    StorageCleanPhase.TRIMMING_RAM,
                    StorageCleanPhase.VERIFYING
                )
                steps.forEachIndexed { idx, step ->
                    val currentIdx = steps.indexOf(state.phase).let { if (isDone) steps.size else it }
                    val completed = idx < currentIdx
                    val running = idx == currentIdx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (running) accent.copy(alpha = 0.14f) else MidnightSurface)
                            .border(1.dp, if (completed || running) accent.copy(alpha = 0.55f) else CyberBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (completed || running) TextPrimary else TextMuted
                        )
                        Icon(
                            imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = if (completed) EmeraldBright else if (running) accent else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (isDone) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldActive.copy(alpha = 0.12f))
                            .border(1.dp, EmeraldBright.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${state.freedStorageKb} KB", style = MaterialTheme.typography.titleMedium, color = EmeraldBright, fontWeight = FontWeight.Bold)
                            Text("Cache Freed", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("+${state.freedRamMb} MB", style = MaterialTheme.typography.titleMedium, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            Text("RAM Reclaimed", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${state.trimmedApps}", style = MaterialTheme.typography.titleMedium, color = CyberAmber, fontWeight = FontWeight.Bold)
                            Text("Apps Trimmed", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReClean,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("storage_clean_reclean_btn")
                        ) {
                            Text("RESCAN", color = TextPrimary)
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(1.dp, EmeraldBright, RoundedCornerShape(10.dp))
                                .testTag("storage_clean_done_btn")
                        ) {
                            Text("DONE", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
