package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.StoragePressureLevel
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemRefreshLockState
import com.example.data.TurboPluginId
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

// =====================================================================
// APEX HOLO 2.0 — FROSTED GLASSMORPHIC ESPORTS OVERLAY DOCK
// Half-screen side dock (landscape) / bottom glass deck (portrait)
// Live FPS sparkline • 1-Tap Quick-Pins • 3-Tier Mode Bar • 3 Pro Tabs
// =====================================================================
@Composable
internal fun ApexHoloOverlayContent(
    isWideLandscape: Boolean,
    activeGameLabel: String?,
    settings: GameTurboSettings,
    telemetry: HardwareTelemetry,
    storageHealth: StorageRamHealthSnapshot,
    refreshLockState: SystemRefreshLockState,
    cpuDisplayValue: String,
    cpuDisplayUnit: String,
    brightnessFraction: Float,
    volumeFraction: Float,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    statusMessage: String?,
    leftTools: List<WingToolItem>,
    rightTiles: List<RightTileItem>,
    callbacks: OverlayCallbacks
) {
    val holoEmerald = EmeraldBright
    val holoCyan = ElectricCyan
    val glassBgTop = Color(0xF008101A)
    val glassBgBottom = Color(0xF5050911)
    val glassCardBg = Color(0xCC0F1926)
    val glassTileBg = Color(0xD9152234)
    val glassBorder = Color(0xFF1F384C)

    val modeAccent by animateColorAsState(
        targetValue = when (settings.cpuMode) {
            CpuMode.ENERGY_SAVING -> Color(0xFF38BDF8)
            CpuMode.BALANCED -> holoEmerald
            CpuMode.ACCELERATION -> holoCyan
            CpuMode.MAX_PERFORMANCE -> Color(0xFFFFD54F)
        },
        animationSpec = tween(240),
        label = "apex_holo_mode_accent"
    )

    val headerPulse = if (!settings.lowRamOverlayMode) {
        val inf = rememberInfiniteTransition(label = "apex_holo_pulse")
        val p by inf.animateFloat(
            initialValue = 0.52f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "apex_holo_pulse_alpha"
        )
        p
    } else {
        0.78f
    }

    var activeTab by remember { mutableIntStateOf(0) }

    val fpsSamples = remember { mutableStateListOf(58f, 60f, 59f, 60f, 60f, 59f, 60f, 60f, 59f, 60f) }
    val tempSamples = remember { mutableStateListOf(36f, 36.2f, 36.5f, 36.4f, 36.6f, 36.8f, 36.7f, 36.9f, 36.8f, 36.8f) }
    LaunchedEffect(telemetry.actualFps, telemetry.batteryTempCelsius) {
        fpsSamples.add(telemetry.actualFps.toFloat().coerceIn(5f, 144f))
        if (fpsSamples.size > 24) fpsSamples.removeAt(0)
        tempSamples.add(telemetry.batteryTempCelsius.coerceIn(20f, 60f))
        if (tempSamples.size > 24) tempSamples.removeAt(0)
    }

    val toolById = remember(leftTools) { leftTools.associateBy { it.id } }
    val tileById = remember(rightTiles) { rightTiles.associateBy { it.id } }

    val cardShape = RoundedCornerShape(12.dp)
    val dockShape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 10.dp, bottomStart = 10.dp)

    EsportsHalfDockShell(
        isWideLandscape = isWideLandscape,
        controlPanelLayout = settings.controlPanelLayout,
        lowRamOverlayMode = settings.lowRamOverlayMode,
        rootTag = "overlay_apex_holo_root",
        onDismissToHandle = callbacks.onMinimizeClick,
        maxLandscapeWidthFraction = 0.46f,
        maxLandscapeWidthDp = 408.dp,
        maxPortraitHeightFraction = 0.64f
    ) { dockEdge, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(dockShape)
                .background(Brush.verticalGradient(listOf(glassBgTop, glassBgBottom)))
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            modeAccent.copy(alpha = 0.85f * headerPulse),
                            glassBorder,
                            holoEmerald.copy(alpha = 0.65f)
                        )
                    ),
                    shape = dockShape
                )
                .padding(if (isWideLandscape) 6.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (isWideLandscape) 4.dp else 7.dp)
        ) {
            // 1. FROSTED GLASS HEADER WITH BRANDING, GAME TAG & COLLAPSE CHIP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.horizontalGradient(listOf(holoEmerald, holoCyan)))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "APEX 2.0",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFF031214)
                        )
                    }
                    if (isWideLandscape) {
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "APEX HOLO",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    fontSize = 13.5.sp
                                ),
                                color = TextPrimary,
                                maxLines = 1
                            )
                            val badge = activeGameLabel?.takeIf { it.isNotBlank() } ?: "$cpuDisplayValue$cpuDisplayUnit"
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                                color = modeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = "APEX HOLO",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp,
                                    fontSize = 14.sp
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = activeGameLabel?.takeIf { it.isNotBlank() } ?: "HUD • $cpuDisplayValue$cpuDisplayUnit"
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = modeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    OverlayActionIconRow(
                        accentColor = modeAccent,
                        containerColor = glassCardBg,
                        shape = RoundedCornerShape(8.dp),
                        callbacks = callbacks,
                        iconSizeDp = if (isWideLandscape) 24.dp else 28.dp
                    )
                    EsportsCollapseChip(
                        label = "HIDE",
                        dockEdge = dockEdge,
                        accent = modeAccent,
                        shape = RoundedCornerShape(9.dp),
                        onClick = callbacks.onMinimizeClick
                    )
                }
            }

            if (statusMessage != null) {
                OverlayStatusPill(statusMessage, modeAccent, RoundedCornerShape(8.dp))
            }
            if (isStopwatchRunning || stopwatchSeconds > 0L) {
                EsportsStopwatchBar(
                    stopwatchSeconds = stopwatchSeconds,
                    isRunning = isStopwatchRunning,
                    accent = modeAccent,
                    shape = RoundedCornerShape(9.dp),
                    onToggle = callbacks.onToggleStopwatch,
                    onReset = callbacks.onResetStopwatch
                )
            }

            // 2. HOLO TELEMETRY + DUAL-LINE LIVE SPARKLINE + CPU MODE + 1-TAP BOOST
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(glassCardBg)
                    .border(1.dp, modeAccent.copy(alpha = 0.40f), cardShape)
                    .padding(horizontal = 8.dp, vertical = if (isWideLandscape) 4.dp else 6.dp),
                verticalArrangement = Arrangement.spacedBy(if (isWideLandscape) 3.dp else 5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.width(if (isWideLandscape) 94.dp else 104.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${telemetry.actualFps}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isWideLandscape) 20.sp else 23.sp,
                                    lineHeight = 20.sp
                                ),
                                color = modeAccent
                            )
                            Text(
                                text = "FPS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = when (settings.cpuMode) {
                                    CpuMode.ENERGY_SAVING -> "SAVE"
                                    CpuMode.BALANCED -> "BAL"
                                    CpuMode.ACCELERATION -> "PERF"
                                    CpuMode.MAX_PERFORMANCE -> "MAX"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = modeAccent,
                                modifier = Modifier
                                    .testTag("overlay_cpu_mode_pill")
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(modeAccent.copy(alpha = 0.14f))
                                    .border(0.8.dp, modeAccent.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
                                    .clickable {
                                        val next = CpuMode.entries[(settings.cpuMode.ordinal + 1) % CpuMode.entries.size]
                                        callbacks.onSelectCpuMode(next)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.1f", telemetry.frameTimeMs)}ms • ${telemetry.batteryTempCelsius.toInt()}°C",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isWideLandscape) 28.dp else 38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF070C14))
                            .border(1.dp, glassBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        ApexHoloSparklineCanvas(
                            fpsSamples = fpsSamples,
                            tempSamples = tempSamples,
                            fpsColor = modeAccent,
                            thermalColor = CyberAmber,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "$cpuDisplayValue$cpuDisplayUnit",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp
                            ),
                            color = TextMuted,
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                    }
                }

                // Mode Switcher Segmented Bar + 1-Tap RAM Boost Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("apex_holo_mode_segment")
                            .weight(1.05f)
                            .height(if (isWideLandscape) 25.dp else 28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A121D))
                            .border(1.dp, modeAccent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 3.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ApexModeChip("SAVE", settings.cpuMode == CpuMode.ENERGY_SAVING, Color(0xFF38BDF8), "apex_mode_SAVE", Modifier.weight(1f)) {
                            callbacks.onSelectCpuMode(CpuMode.ENERGY_SAVING)
                        }
                        ApexModeChip("BAL", settings.cpuMode == CpuMode.BALANCED, holoEmerald, "apex_mode_BAL", Modifier.weight(1f)) {
                            callbacks.onSelectCpuMode(CpuMode.BALANCED)
                        }
                        ApexModeChip("PERF", settings.cpuMode == CpuMode.ACCELERATION, holoCyan, "apex_mode_PERF", Modifier.weight(1f)) {
                            callbacks.onSelectCpuMode(CpuMode.ACCELERATION)
                        }
                        ApexModeChip("MAX", settings.cpuMode == CpuMode.MAX_PERFORMANCE, Color(0xFFFFD54F), "apex_mode_MAX", Modifier.weight(1f)) {
                            callbacks.onSelectCpuMode(CpuMode.MAX_PERFORMANCE)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .testTag("overlay_ram_boost_pill")
                            .weight(0.95f)
                            .height(if (isWideLandscape) 25.dp else 28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(modeAccent.copy(alpha = 0.16f))
                            .border(1.2.dp, modeAccent, RoundedCornerShape(8.dp))
                            .clickable { callbacks.onBoostRam() }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Boost RAM",
                            tint = modeAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "BOOST • ${telemetry.ramUsedPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = modeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3. 1-TAP QUICK-PIN MACRO BAR (Cooling, Crosshair, Frame Rate, Drop Guard)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apex_holo_quick_pins"),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val coolingTool = toolById["cooling"]
                val aimTool = toolById["crosshair"]
                val fpsTile = tileById["frame_rate"]
                val guardTool = toolById["drop_guard"]

                ApexQuickPinChip(
                    label = "Cool",
                    icon = Icons.Rounded.AcUnit,
                    active = coolingTool?.isActive == true,
                    accent = holoCyan,
                    modifier = Modifier.weight(1f),
                    testTag = "apex_pin_cooling"
                ) { coolingTool?.onClick?.invoke() }

                ApexQuickPinChip(
                    label = "Aim",
                    icon = Icons.Rounded.MyLocation,
                    active = aimTool?.isActive == true,
                    accent = holoEmerald,
                    modifier = Modifier.weight(1f),
                    testTag = "apex_pin_crosshair"
                ) { aimTool?.onClick?.invoke() }

                ApexQuickPinChip(
                    label = "${settings.frameRateTarget}Hz",
                    icon = Icons.Rounded.Speed,
                    active = fpsTile?.isActive == true,
                    accent = modeAccent,
                    modifier = Modifier.weight(1f),
                    testTag = "apex_pin_hz"
                ) { fpsTile?.onClick?.invoke() }

                ApexQuickPinChip(
                    label = "Guard",
                    icon = Icons.Rounded.Shield,
                    active = guardTool?.isActive == true,
                    accent = CyberAmber,
                    modifier = Modifier.weight(1f),
                    testTag = "apex_pin_guard"
                ) { guardTool?.onClick?.invoke() }
            }

            // 4. 3-TAB NAVIGATION STRIP
            StyleTabStrip(
                tabs = listOf("Pro Tools", "Sliders & Apps", "Status & Clean"),
                selectedIndex = activeTab,
                accent = modeAccent,
                shape = RoundedCornerShape(9.dp),
                onSelect = { activeTab = it },
                selectedTextColor = Color(0xFF041214),
                containerColor = glassCardBg
            )

            // 5. ANIMATED TAB BODY (ZERO CLIPPING)
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "apex_holo_tab_content",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { tab ->
                val cols = if (isWideLandscape) 4 else 3
                when (tab) {
                    0 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cols),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            items(leftTools, key = { it.id }) { tool ->
                                EsportsToolCard(
                                    label = tool.label,
                                    icon = tool.icon,
                                    badgeText = null,
                                    active = tool.isActive,
                                    activeAccent = modeAccent,
                                    inactiveContainer = glassTileBg,
                                    shape = RoundedCornerShape(10.dp),
                                    cardHeight = if (isWideLandscape) 42.dp else 48.dp,
                                    testTag = tool.testTag,
                                    onClick = tool.onClick
                                )
                            }
                        }
                    }
                    1 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cols),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            item(span = { GridItemSpan(cols) }, key = "apex_sliders_card") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(glassCardBg)
                                        .border(1.dp, glassBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    EsportsHorizontalSliderRow(
                                        icon = Icons.Rounded.WbSunny,
                                        label = "Brightness",
                                        value = brightnessFraction,
                                        accentColor = modeAccent,
                                        onValueChange = callbacks.onBrightnessChange
                                    )
                                    EsportsHorizontalSliderRow(
                                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                        label = "Volume",
                                        value = volumeFraction,
                                        accentColor = holoCyan,
                                        onValueChange = callbacks.onVolumeChange
                                    )
                                }
                            }
                            item(span = { GridItemSpan(cols) }, key = "apex_quick_apps") {
                                EsportsQuickAppBar(
                                    shape = RoundedCornerShape(8.dp),
                                    callbacks = callbacks
                                )
                            }
                            items(rightTiles, key = { it.id }) { tile ->
                                EsportsToolCard(
                                    label = tile.label,
                                    icon = tile.icon,
                                    badgeText = tile.customBadgeText,
                                    active = tile.isActive,
                                    activeAccent = modeAccent,
                                    inactiveContainer = glassTileBg,
                                    shape = RoundedCornerShape(10.dp),
                                    cardHeight = if (isWideLandscape) 42.dp else 46.dp,
                                    testTag = tile.testTag,
                                    onClick = tile.onClick
                                )
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Storage & Memory Headroom Card + 1-Tap Clean
                            val pressureColor = when (storageHealth.pressureLevel) {
                                StoragePressureLevel.HEALTHY -> holoEmerald
                                StoragePressureLevel.MODERATE -> CyberAmber
                                StoragePressureLevel.THROTTLE_RISK -> Color(0xFFFF3D57)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(glassCardBg)
                                    .border(1.dp, pressureColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "STORAGE & RAM • ${storageHealth.pressureLevel.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = pressureColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", storageHealth.storageFreeGb)} GB Free • RAM ${telemetry.ramUsedPercent}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .testTag("apex_holo_deep_clean_btn")
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(modeAccent.copy(alpha = 0.16f))
                                        .border(1.dp, modeAccent, RoundedCornerShape(8.dp))
                                        .clickable {
                                            (callbacks.onOneTapStorageClean ?: callbacks.onRunPreLaunchStorageClean)()
                                        }
                                        .padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = modeAccent, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "Clean",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = modeAccent
                                    )
                                }
                            }

                            // 120Hz Refresh Lock + ADPF Continuous Guard Toggles
                            val lockActive = refreshLockState.isLocked || settings.systemRefreshLockEnabled
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EsportsToolCard(
                                    label = "120Hz Lock",
                                    icon = Icons.Rounded.Speed,
                                    badgeText = if (lockActive) "${refreshLockState.targetHz}Hz" else null,
                                    active = lockActive,
                                    activeAccent = modeAccent,
                                    inactiveContainer = glassTileBg,
                                    shape = RoundedCornerShape(10.dp),
                                    cardHeight = 46.dp,
                                    testTag = "apex_holo_refresh_lock",
                                    modifier = Modifier.weight(1f),
                                    onClick = { callbacks.onToggleSystemRefreshLock(!lockActive) }
                                )
                                EsportsToolCard(
                                    label = "ADPF Guard",
                                    icon = Icons.Rounded.Thermostat,
                                    badgeText = null,
                                    active = settings.adpfContinuousGuardEnabled,
                                    activeAccent = holoCyan,
                                    inactiveContainer = glassTileBg,
                                    shape = RoundedCornerShape(10.dp),
                                    cardHeight = 46.dp,
                                    testTag = "apex_holo_adpf_guard",
                                    modifier = Modifier.weight(1f),
                                    onClick = { callbacks.onToggleAdpfContinuousGuard(!settings.adpfContinuousGuardEnabled) }
                                )
                            }

                            // Match Stopwatch Control Always Accessible Here
                            EsportsStopwatchBar(
                                stopwatchSeconds = stopwatchSeconds,
                                isRunning = isStopwatchRunning,
                                accent = modeAccent,
                                shape = RoundedCornerShape(9.dp),
                                onToggle = callbacks.onToggleStopwatch,
                                onReset = callbacks.onResetStopwatch
                            )

                            if (TurboPluginId.MOBA_TIMERS.id in settings.enabledPluginIds) {
                                OverlayPluginTimersBar(
                                    accent = holoEmerald,
                                    shape = RoundedCornerShape(9.dp)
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
private fun ApexModeChip(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accent else Color.Transparent,
        animationSpec = tween(180),
        label = "apex_mode_chip_$label"
    )
    Box(
        modifier = modifier
            .testTag(testTag)
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            color = if (selected) Color(0xFF041016) else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ApexQuickPinChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (active) accent.copy(alpha = 0.20f) else Color(0xCC111C2A),
        animationSpec = tween(180),
        label = "apex_pin_bg_$label"
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) accent else Color(0xFF23394D),
        animationSpec = tween(180),
        label = "apex_pin_border_$label"
    )
    Row(
        modifier = modifier
            .testTag(testTag)
            .height(29.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accent else TextSecondary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = if (active) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ApexHoloSparklineCanvas(
    fpsSamples: List<Float>,
    tempSamples: List<Float>,
    fpsColor: Color,
    thermalColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
        drawLine(
            color = Color(0xFF1F3245),
            start = Offset(0f, h * 0.5f),
            end = Offset(w, h * 0.5f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = dash
        )

        if (tempSamples.size >= 2) {
            val tempPath = Path()
            tempSamples.forEachIndexed { idx, temp ->
                val x = (idx.toFloat() / (tempSamples.size - 1).coerceAtLeast(1)) * w
                val norm = ((temp - 24f) / 30f).coerceIn(0.08f, 0.92f)
                val y = h - (norm * h)
                if (idx == 0) tempPath.moveTo(x, y) else tempPath.lineTo(x, y)
            }
            drawPath(
                path = tempPath,
                color = thermalColor.copy(alpha = 0.55f),
                style = Stroke(width = 1.3.dp.toPx(), pathEffect = dash, cap = StrokeCap.Round)
            )
        }

        if (fpsSamples.size >= 2) {
            val path = Path()
            val fill = Path()
            val maxFps = 128f
            fpsSamples.forEachIndexed { idx, fps ->
                val x = (idx.toFloat() / (fpsSamples.size - 1).coerceAtLeast(1)) * w
                val y = h - ((fps / maxFps).coerceIn(0.08f, 0.95f) * h)
                if (idx == 0) {
                    path.moveTo(x, y)
                    fill.moveTo(x, h)
                    fill.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fill.lineTo(x, y)
                }
                if (idx == fpsSamples.lastIndex) {
                    fill.lineTo(x, h)
                    fill.close()
                }
            }
            drawPath(
                path = fill,
                brush = Brush.verticalGradient(listOf(fpsColor.copy(alpha = 0.28f), Color.Transparent))
            )
            drawPath(
                path = path,
                color = fpsColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val lastY = h - ((fpsSamples.last() / maxFps).coerceIn(0.08f, 0.95f) * h)
            drawCircle(color = Color.White, radius = 2.6.dp.toPx(), center = Offset(w, lastY))
            drawCircle(
                color = fpsColor,
                radius = 4.8.dp.toPx(),
                center = Offset(w, lastY),
                style = Stroke(1.3.dp.toPx())
            )
        }
    }
}
