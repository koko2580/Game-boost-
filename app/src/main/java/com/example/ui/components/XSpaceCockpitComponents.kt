package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CpuMode
import com.example.data.HardwareTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.TelemetryHistorySample
import com.example.ui.theme.RajdhaniFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Tactical obsidian-carbon & fiery orange-red palette matching X Game Space cockpit
val CockpitVoid = Color(0xFF0B0A09)
val CockpitSurface = Color(0xFF171412)
val CockpitSurfaceElevated = Color(0xFF211C1A)
val CockpitSurfaceGlass = Color(0xF2151211)
val CockpitBorder = Color(0xFF332925)
val CockpitBorderBright = Color(0xFF4F3E37)
val CockpitFlame = Color(0xFFFF5226)
val CockpitFlameBright = Color(0xFFFF7547)
val CockpitAmber = Color(0xFFFFB22E)
val CockpitGreen = Color(0xFF3BE38A)
val CockpitRed = Color(0xFFFF3A48)
val CockpitText = Color(0xFFF6F2EE)
val CockpitSecondary = Color(0xFFB5A9A1)
val CockpitMuted = Color(0xFF7D726B)

enum class XSpaceCockpitTab {
    GAMES,
    PERFORMANCE,
    BATTERY,
    CONTROLS
}

/** Right-leaning parallelogram shape used for nav tabs, launch CTA, and close button. */
fun parallelogramShape(skewDp: Float = 18f): GenericShape = GenericShape { size, _ ->
    val s = skewDp.coerceAtMost(size.width * 0.35f)
    moveTo(s, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - s, size.height)
    lineTo(0f, size.height)
    close()
}

// Cached static shapes to avoid per-recomposition GenericShape/CutCornerShape allocations
private val TabParallelogramShape = parallelogramShape(18f)
private val DeckButtonShape = parallelogramShape(16f)
private val SegmentBarShape = parallelogramShape(2f)
private val ModeChipShape = parallelogramShape(10f)
private val CardCutShape = CutCornerShape(topEnd = 18.dp)
private val AddTrailingShape = CutCornerShape(topEnd = 16.dp)
private val TelemetryCardShape = CutCornerShape(topStart = 12.dp)
private val PanelCardShape = CutCornerShape(topEnd = 16.dp, bottomStart = 10.dp)
private val QuickTileShape = CutCornerShape(topEnd = 10.dp)
private val TuneBadgeShape = CutCornerShape(6.dp)

// Precomputed unit-circle hexagon offsets (eliminates ~1,800 cos/sin calls per frame)
private val HEX_COS = FloatArray(6) { i -> cos((PI / 3.0) * i - (PI / 6.0)).toFloat() }
private val HEX_SIN = FloatArray(6) { i -> sin((PI / 3.0) * i - (PI / 6.0)).toFloat() }

private data class EmberSeed(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val swayAmp: Float,
    val alpha: Float
)

private val CACHED_EMBERS = listOf(
    EmberSeed(0.08f, 0.22f, 2.2f, 0.7f, 0.015f, 0.50f),
    EmberSeed(0.19f, 0.78f, 3.0f, 0.45f, 0.020f, 0.36f),
    EmberSeed(0.32f, 0.45f, 1.8f, 0.9f, 0.012f, 0.42f),
    EmberSeed(0.46f, 0.14f, 2.6f, 0.55f, 0.018f, 0.30f),
    EmberSeed(0.55f, 0.65f, 2.0f, 0.8f, 0.014f, 0.48f),
    EmberSeed(0.68f, 0.30f, 3.4f, 0.40f, 0.022f, 0.34f),
    EmberSeed(0.79f, 0.86f, 2.1f, 0.75f, 0.016f, 0.46f),
    EmberSeed(0.88f, 0.52f, 2.8f, 0.50f, 0.019f, 0.40f),
    EmberSeed(0.94f, 0.18f, 3.6f, 0.38f, 0.014f, 0.28f),
    EmberSeed(0.24f, 0.92f, 1.9f, 0.85f, 0.017f, 0.44f)
)

@Composable
fun XSpaceHexEmberBackdrop(
    animateVisuals: Boolean,
    renderProfile: XSpaceRenderProfile = XSpaceRenderProfile.BALANCED,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hexRadiusDp = renderProfile.hexRadiusDp
    val useAmbientGlows = renderProfile.useAmbientGlows

    Box(modifier = modifier.fillMaxSize()) {
        // Layer 1: Fully cached static gradient + merged honeycomb Path (computed ONCE per resize)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val baseBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0E0B0A), Color(0xFF140D0B), Color(0xFF0A0908)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    val topRightGlow = if (useAmbientGlows) {
                        Brush.radialGradient(
                            colors = listOf(CockpitFlame.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.14f),
                            radius = size.maxDimension * 0.52f
                        )
                    } else null
                    val bottomLeftGlow = if (useAmbientGlows) {
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFAA3112).copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.14f, size.height * 0.85f),
                            radius = size.maxDimension * 0.48f
                        )
                    } else null

                    val hexRadius = hexRadiusDp.dp.toPx()
                    val innerRadius = hexRadius * 0.92f
                    val hexWidth = hexRadius * 1.732f
                    val hexRowStep = hexRadius * 1.5f
                    val cols = (size.width / hexWidth).toInt() + 2
                    val rows = (size.height / hexRowStep).toInt() + 2
                    val hexStroke = Stroke(width = 0.8.dp.toPx())
                    val hexColor = Color(0xFF5A372B).copy(alpha = if (useAmbientGlows) 0.16f else 0.12f)

                    // Single merged Path for entire grid = 1 GPU draw call instead of 300+
                    val mergedHexPath = Path()
                    for (r in 0..rows) {
                        val cy = r * hexRowStep
                        val xOffset = if (r % 2 == 1) hexWidth * 0.5f else 0f
                        for (c in 0..cols) {
                            val cx = c * hexWidth + xOffset
                            for (i in 0 until 6) {
                                val px = cx + innerRadius * HEX_COS[i]
                                val py = cy + innerRadius * HEX_SIN[i]
                                if (i == 0) mergedHexPath.moveTo(px, py) else mergedHexPath.lineTo(px, py)
                            }
                            mergedHexPath.close()
                        }
                    }

                    onDrawBehind {
                        drawRect(brush = baseBrush)
                        if (topRightGlow != null) drawRect(brush = topRightGlow)
                        if (bottomLeftGlow != null) drawRect(brush = bottomLeftGlow)
                        drawPath(path = mergedHexPath, color = hexColor, style = hexStroke)
                    }
                }
        )

        // Layer 2: Lightweight ember overlay (skipped entirely on LITE tier or while occluded/paused)
        val runEmbers = animateVisuals && renderProfile.animateEmbers && renderProfile.emberCount > 0 && !isPaused
        if (runEmbers) {
            XSpaceEmberOverlay(
                emberCount = renderProfile.emberCount,
                useHaloGlow = renderProfile.tier == XSpaceRenderTier.ULTRA
            )
        }
    }
}

@Composable
private fun XSpaceEmberOverlay(
    emberCount: Int,
    useHaloGlow: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "xspace_ember_drift")
    val phaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_phase"
    )
    val count = emberCount.coerceIn(0, CACHED_EMBERS.size)
    val twoPi = 2.0 * PI

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Deferred read inside drawBehind => ZERO recompositions per frame!
                val phase = phaseState.value
                val w = size.width
                val h = size.height
                for (idx in 0 until count) {
                    val e = CACHED_EMBERS[idx]
                    val yFrac = (e.yOffset - phase * e.speed).let { ((it % 1f) + 1f) % 1f }
                    val sway = sin((phase * twoPi) + e.yOffset * 10.0).toFloat() * e.swayAmp
                    val cx = (e.xFrac + sway).coerceIn(0f, 1f) * w
                    val cy = yFrac * h
                    val rad = e.radiusDp.dp.toPx()
                    if (useHaloGlow) {
                        drawCircle(
                            color = CockpitFlame.copy(alpha = e.alpha * 0.30f),
                            radius = rad * 2.5f,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = CockpitFlameBright.copy(alpha = e.alpha),
                        radius = rad,
                        center = Offset(cx, cy)
                    )
                }
            }
    )
}

@Composable
fun XSpaceTopRail(
    activeTab: XSpaceCockpitTab,
    clockText: String,
    telemetry: HardwareTelemetry,
    remainingTurboSeconds: Long,
    turboCoins: Int = 0,
    vipActive: Boolean = false,
    onSelectTab: (XSpaceCockpitTab) -> Unit,
    onAddTurboTime: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Official Turbo X logo + X Game Space wordmark
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TurboXLogoMark(
                accentColor = CockpitFlame,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("xspace_turbo_x_logo")
            )
            Column(verticalArrangement = Arrangement.spacedBy((-4).dp)) {
                Text(
                    text = "X GAME",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        letterSpacing = 2.4.sp
                    ),
                    color = CockpitSecondary
                )
                Text(
                    text = "SPACE",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 1.6.sp
                    ),
                    color = CockpitText
                )
            }
        }

        // Center: 4 slanted parallelogram tab buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CockpitTabButton(
                icon = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Games",
                selected = activeTab == XSpaceCockpitTab.GAMES,
                testTag = "xspace_tab_games",
                onClick = { onSelectTab(XSpaceCockpitTab.GAMES) }
            )
            CockpitTabButton(
                icon = Icons.Rounded.Speed,
                contentDescription = "Performance",
                selected = activeTab == XSpaceCockpitTab.PERFORMANCE,
                testTag = "xspace_tab_perf",
                onClick = { onSelectTab(XSpaceCockpitTab.PERFORMANCE) }
            )
            CockpitTabButton(
                icon = Icons.Rounded.BatteryChargingFull,
                contentDescription = "Battery & Thermal",
                selected = activeTab == XSpaceCockpitTab.BATTERY,
                testTag = "xspace_tab_battery",
                onClick = { onSelectTab(XSpaceCockpitTab.BATTERY) }
            )
            CockpitTabButton(
                icon = Icons.Rounded.ManageAccounts,
                contentDescription = "Controls & Settings",
                selected = activeTab == XSpaceCockpitTab.CONTROLS,
                testTag = "xspace_tab_controls",
                onClick = { onSelectTab(XSpaceCockpitTab.CONTROLS) }
            )
        }

        // Right: Turbo time energy readout + battery + clock + exit power button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val coinAccent = if (vipActive) CockpitGreen else CockpitAmber
            Row(
                modifier = Modifier
                    .testTag("xspace_turbo_time_chip")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(coinAccent.copy(alpha = 0.16f))
                    .border(1.dp, coinAccent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .clickable { onAddTurboTime() }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (vipActive) Icons.Rounded.WorkspacePremium else Icons.Rounded.MonetizationOn,
                    contentDescription = if (vipActive) "VIP Active" else "Turbo Coins",
                    tint = coinAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (vipActive) "VIP • $turboCoins" else "$turboCoins Coins",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = coinAccent,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Open Coin Store",
                    tint = CockpitText,
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery",
                        tint = when {
                            telemetry.isCharging -> CockpitGreen
                            telemetry.batteryPercent <= 20 -> CockpitRed
                            else -> CockpitFlame
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = CockpitText
                    )
                }
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    color = CockpitSecondary
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(CockpitBorderBright.copy(alpha = 0.7f))
            )

            Box(
                modifier = Modifier
                    .testTag("xspace_exit_button")
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onExit() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = "Exit X Game Space",
                    tint = CockpitText,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun CockpitTabButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) CockpitFlame else Color(0xFF211B19).copy(alpha = 0.90f),
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "tab_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color(0xFF140D0B) else CockpitSecondary,
        animationSpec = tween(durationMillis = 150),
        label = "tab_icon"
    )

    Box(
        modifier = Modifier
            .testTag(testTag)
            .width(54.dp)
            .height(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(TabParallelogramShape)
                .background(bgColor)
                .then(
                    if (!selected) Modifier.border(0.8.dp, CockpitBorder.copy(alpha = 0.7f), TabParallelogramShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun XSpaceGameCarousel(
    addedGames: List<InstalledAppInfo>,
    selectedGamePackage: String?,
    totalUsageMinutes: Int,
    compactHeight: Boolean,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectGame: (String) -> Unit,
    onOpenGameTools: () -> Unit,
    onNavigateAddApps: () -> Unit,
    gameCardVideos: Map<String, GameCardVideoConfig> = emptyMap(),
    onEditGameCard: (InstalledAppInfo) -> Unit = { onOpenGameTools() },
    renderProfile: XSpaceRenderProfile = XSpaceRenderProfile.BALANCED,
    isOccluded: Boolean = false,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val selectedIndex = remember(addedGames, selectedGamePackage) {
        addedGames.indexOfFirst { it.packageName == selectedGamePackage }.coerceAtLeast(0)
    }

    LaunchedEffect(selectedIndex) {
        if (addedGames.isNotEmpty() && selectedIndex in addedGames.indices) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    val activeHeight: Dp = if (compactHeight) 142.dp else 172.dp
    val inactiveHeight: Dp = if (compactHeight) 118.dp else 142.dp
    val activeWidth: Dp = if (compactHeight) 288.dp else 334.dp
    val inactiveWidth: Dp = if (compactHeight) 226.dp else 258.dp

    if (addedGames.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(activeHeight),
            contentAlignment = Alignment.CenterStart
        ) {
            val cardShape = CutCornerShape(topEnd = 18.dp)
            Box(
                modifier = Modifier
                    .testTag("xspace_add_first_game_card")
                    .width(activeWidth)
                    .height(activeHeight)
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(CockpitSurfaceElevated, Color(0xFF2B1610))
                        )
                    )
                    .border(1.dp, CockpitFlame.copy(alpha = 0.55f), cardShape)
                    .clickable { onNavigateAddApps() }
                    .padding(18.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CockpitFlame.copy(alpha = 0.2f))
                            .border(1.dp, CockpitFlame, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Game",
                            tint = CockpitFlameBright,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Add Your First Game",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CockpitText
                        )
                        Text(
                            text = "Tap to load games into X Game Space",
                            style = MaterialTheme.typography.bodySmall,
                            color = CockpitSecondary
                        )
                    }
                }
            }
        }
        return
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(
            items = addedGames,
            key = { _, app -> app.packageName }
        ) { index, game ->
            val isSelected = index == selectedIndex
            val cardScaleState = animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.90f,
                animationSpec = if (renderProfile.useSpringAnimations) {
                    spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                } else {
                    tween(durationMillis = renderProfile.transitionDurationMs, easing = FastOutSlowInEasing)
                },
                label = "card_scale_${game.packageName}"
            )
            val cardAlphaState = animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.78f,
                animationSpec = tween(renderProfile.transitionDurationMs),
                label = "card_alpha_${game.packageName}"
            )

            val iconBitmap by produceState<ImageBitmap?>(
                initialValue = peekAppIcon(game.packageName),
                key1 = game.packageName
            ) {
                value = peekAppIcon(game.packageName) ?: loadAppIconAsync(game.packageName)
            }

            val videoConfig = gameCardVideos[game.packageName]
            val hasCustomVideo = isSelected && videoConfig != null && videoConfig.path.isNotBlank()
            val showAmbientGlow = renderProfile.useAmbientGlows

            // Fixed slot dimensions + GPU graphicsLayer scale = ZERO relayouts during card switching!
            Box(
                modifier = Modifier
                    .testTag("xspace_game_card_${game.packageName}")
                    .width(activeWidth)
                    .height(activeHeight)
                    .graphicsLayer {
                        val s = cardScaleState.value
                        scaleX = s
                        scaleY = s
                        alpha = cardAlphaState.value
                        transformOrigin = TransformOrigin.Center
                    }
                    .clip(CardCutShape)
                    .background(
                        if (isSelected) Color(0xFF171311) else Color(0xFF12100F)
                    )
                    .border(
                        width = if (isSelected) 1.1.dp else 0.8.dp,
                        color = if (isSelected) CockpitFlame.copy(alpha = 0.55f) else CockpitBorder.copy(alpha = 0.85f),
                        shape = CardCutShape
                    )
                    .clickable {
                        onSelectGame(game.packageName)
                    }
            ) {
                if (hasCustomVideo && videoConfig != null) {
                    GameCardVideoBackground(
                        videoConfig = videoConfig,
                        isActive = true,
                        isPaused = isOccluded || listState.isScrollInProgress,
                        startDelayMs = renderProfile.videoStartDelayMs,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Cached matte-carbon tactical surface & flame accent lines (zero per-frame allocations)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val w = size.width
                            val h = size.height
                            val bgGrad = if (!hasCustomVideo) {
                                Brush.verticalGradient(
                                    colors = if (isSelected) {
                                        listOf(Color(0xFF1B1513), Color(0xFF141110), Color(0xFF211410))
                                    } else {
                                        listOf(Color(0xFF141211), Color(0xFF100E0D))
                                    }
                                )
                            } else null
                            val glowBrush = if (isSelected && !hasCustomVideo && showAmbientGlow) {
                                Brush.radialGradient(
                                    colors = listOf(CockpitFlame.copy(alpha = 0.16f), Color.Transparent),
                                    center = Offset(w * 0.16f, h * 0.72f),
                                    radius = w * 0.48f
                                )
                            } else null
                            val bottomAccentBrush = if (isSelected) {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        CockpitFlame.copy(alpha = 0.72f),
                                        CockpitFlame.copy(alpha = 0.25f),
                                        Color.Transparent
                                    )
                                )
                            } else null
                            val step = 18.dp.toPx()
                            val lineColor = Color.White.copy(alpha = if (isSelected) 0.032f else 0.018f)
                            val tick = 14.dp.toPx()
                            val tickStroke = 1.5.dp.toPx()
                            val accentStroke = 1.6.dp.toPx()
                            val tickColor = CockpitFlame.copy(alpha = 0.60f)

                            onDrawBehind {
                                if (bgGrad != null) drawRect(brush = bgGrad)
                                if (!hasCustomVideo && showAmbientGlow) {
                                    var x = -h
                                    while (x < w + h) {
                                        drawLine(
                                            color = lineColor,
                                            start = Offset(x, 0f),
                                            end = Offset(x + h * 0.65f, h),
                                            strokeWidth = 1f
                                        )
                                        x += step
                                    }
                                }
                                if (glowBrush != null) {
                                    drawCircle(
                                        brush = glowBrush,
                                        radius = w * 0.48f,
                                        center = Offset(w * 0.16f, h * 0.72f)
                                    )
                                }
                                if (bottomAccentBrush != null) {
                                    drawLine(
                                        brush = bottomAccentBrush,
                                        start = Offset(0f, h - 1.dp.toPx()),
                                        end = Offset(w * 0.92f, h - 1.dp.toPx()),
                                        strokeWidth = accentStroke
                                    )
                                    drawLine(tickColor, Offset(0f, 0f), Offset(tick, 0f), strokeWidth = tickStroke)
                                    drawLine(tickColor, Offset(0f, 0f), Offset(0f, tick), strokeWidth = tickStroke)
                                }
                            }
                        }
                )

                // Top-right chamfered pencil edit button on selected card to set custom video
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .testTag("xspace_game_tune_btn")
                            .align(Alignment.TopEnd)
                            .size(48.dp)
                            .clickable { onEditGameCard(game) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(TuneBadgeShape)
                                .background(Color(0xD8181311))
                                .border(1.dp, CockpitFlame.copy(alpha = 0.58f), TuneBadgeShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit game card video",
                                tint = CockpitFlame,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom-left icon + title + version metadata
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val iconSize = if (isSelected) 54.dp else 44.dp
                    Box(
                        modifier = Modifier
                            .size(iconSize)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CockpitSurfaceElevated)
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap!!,
                                contentDescription = game.appName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = game.appName.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CockpitFlameBright
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = game.appName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isSelected) 18.sp else 15.sp
                            ),
                            color = CockpitText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val versionTag = if (game.versionName.isNotBlank()) "v${game.versionName}" else "installed"
                        val timeTag = if (isSelected && totalUsageMinutes > 0) "${totalUsageMinutes}m · $versionTag" else versionTag
                        Text(
                            text = timeTag,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontSize = 11.sp
                            ),
                            color = CockpitSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Trailing compact Add Game tile
        item(key = "xspace_add_game_trailing") {
            Box(
                modifier = Modifier
                    .testTag("xspace_add_game_btn")
                    .width(96.dp)
                    .height(inactiveHeight)
                    .clip(AddTrailingShape)
                    .background(CockpitSurface.copy(alpha = 0.80f))
                    .border(1.dp, CockpitBorderBright.copy(alpha = 0.65f), AddTrailingShape)
                    .clickable { onNavigateAddApps() },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Game",
                        tint = CockpitFlame,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "ADD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        ),
                        color = CockpitSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun XSpaceBottomTelemetryDeck(
    selectedGame: InstalledAppInfo?,
    performPercent: Int,
    remainingTurboSeconds: Long,
    telemetry: HardwareTelemetry,
    telemetryHistory: List<TelemetryHistorySample>,
    onLaunchClick: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onRunPingTest: () -> Unit,
    launchCoinCost: Int = 5,
    modifier: Modifier = Modifier
) {
    val safePerform = performPercent.coerceIn(0, 100)
    val filledSegments = (safePerform / 10).coerceIn(0, 10)
    val btnShape = DeckButtonShape

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Bottom-Left: Game title + package + LAUNCH CTA + 9-dot Control Center + PERFORM meter
        Column(
            modifier = Modifier.weight(0.46f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = selectedGame?.appName ?: "X Game Space",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = CockpitText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = selectedGame?.packageName ?: "Select a game above to launch",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp
                    ),
                    color = CockpitMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Big skewed fiery orange LAUNCH button
                Row(
                    modifier = Modifier
                        .testTag("xspace_launch_button")
                        .height(48.dp)
                        .clip(btnShape)
                        .background(
                            Brush.horizontalGradient(listOf(CockpitFlame, CockpitFlameBright))
                        )
                        .clickable { onLaunchClick() }
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "LAUNCH",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 1.6.sp
                        ),
                        color = Color(0xFF140B08)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(18.dp)
                            .background(Color(0x55140B08))
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (launchCoinCost <= 0) Icons.Rounded.WorkspacePremium else Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = Color(0xFF140B08),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (launchCoinCost <= 0) "VIP" else "$launchCoinCost Coins",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF140B08)
                        )
                    }
                }

                // Skewed 9-dot Control Center trigger button (matches Screenshot 1 -> opens Screenshot 2!)
                Box(
                    modifier = Modifier
                        .testTag("xspace_control_center_button")
                        .width(54.dp)
                        .height(48.dp)
                        .clip(btnShape)
                        .background(CockpitSurfaceElevated)
                        .border(1.dp, CockpitBorderBright.copy(alpha = 0.75f), btnShape)
                        .clickable { onOpenControlCenter() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = "Open Control Center",
                        tint = CockpitText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Perform % segmented bar gauge
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "$safePerform%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = CockpitText
                        )
                        Text(
                            text = "PERFORM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.6.sp
                            ),
                            color = CockpitMuted,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 0 until 10) {
                            val active = i < filledSegments
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .height(5.dp)
                                    .clip(SegmentBarShape)
                                    .background(if (active) CockpitFlame else Color(0xFF332D2A))
                            )
                        }
                    }
                }
            }
        }

        // Bottom-Right: 3 Chamfered live telemetry cards (PING, TEMP, CPU SPEED)
        Column(
            modifier = Modifier.weight(0.52f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "TX · ${telemetry.displayRefreshRateHz}Hz · RAM ${telemetry.ramUsedPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                ),
                color = CockpitMuted.copy(alpha = 0.72f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                PingIntervalCard(
                    pingMs = telemetry.pingMs,
                    history = telemetryHistory,
                    onClick = onRunPingTest,
                    modifier = Modifier.weight(1.1f)
                )
                TemperatureCard(
                    tempCelsius = telemetry.batteryTempCelsius,
                    modifier = Modifier.weight(1.05f)
                )
                CpuSpeedGaugeCard(
                    cpuFreqMHz = telemetry.cpuFreqMHz,
                    cpuMaxFreqMHz = telemetry.cpuMaxFreqMHz,
                    modifier = Modifier.weight(0.95f)
                )
            }
        }
    }
}

@Composable
private fun PingIntervalCard(
    pingMs: Int?,
    history: List<TelemetryHistorySample>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pingColor = when {
        pingMs == null -> CockpitMuted
        pingMs <= 55 -> CockpitGreen
        pingMs <= 110 -> CockpitAmber
        else -> CockpitRed
    }
    Box(
        modifier = modifier
            .testTag("xspace_ping_card")
            .height(82.dp)
            .clip(TelemetryCardShape)
            .background(CockpitSurface)
            .border(0.8.dp, CockpitBorder, TelemetryCardShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "PING INTERVAL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                ),
                color = CockpitMuted,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (pingMs != null) "$pingMs ms" else "TAP",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = CockpitText,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(pingColor)
                )
            }
            // Cached mini sparkline curve driven by frame-time/FPS stability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .drawWithCache {
                        val points = if (history.size >= 4) {
                            history.takeLast(12).map { it.frameTimeMs.coerceIn(8f, 40f) }
                        } else {
                            listOf(16f, 18f, 15f, 19f, 16f, 17f, 15f)
                        }
                        val minV = points.minOrNull() ?: 10f
                        val maxV = (points.maxOrNull() ?: 30f).coerceAtLeast(minV + 1f)
                        val span = maxV - minV
                        val sparkPath = Path()
                        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                        points.forEachIndexed { idx, v ->
                            val x = idx * stepX
                            val y = size.height - ((v - minV) / span) * size.height
                            if (idx == 0) sparkPath.moveTo(x, y) else sparkPath.lineTo(x, y)
                        }
                        val sparkBrush = Brush.horizontalGradient(listOf(CockpitFlame, CockpitAmber, pingColor))
                        val sparkStroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        val lastY = size.height - ((points.last() - minV) / span) * size.height
                        val dotRadius = 2.6.dp.toPx()

                        onDrawBehind {
                            drawPath(path = sparkPath, brush = sparkBrush, style = sparkStroke)
                            drawCircle(
                                color = pingColor,
                                radius = dotRadius,
                                center = Offset(size.width, lastY)
                            )
                        }
                    }
            )
        }
    }
}

@Composable
private fun TemperatureCard(
    tempCelsius: Float,
    modifier: Modifier = Modifier
) {
    val safeTemp = if (tempCelsius.isFinite()) tempCelsius else 35.0f
    val normalized = ((safeTemp - 25f) / 25f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .testTag("xspace_temp_card")
            .height(82.dp)
            .clip(TelemetryCardShape)
            .background(CockpitSurface)
            .border(0.8.dp, CockpitBorder, TelemetryCardShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TEMPERATURE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                ),
                color = CockpitMuted,
                maxLines = 1
            )
            Text(
                text = String.format(java.util.Locale.US, "%.1f°C", safeTemp),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                color = CockpitText,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .drawWithCache {
                        val barH = 4.dp.toPx()
                        val barY = size.height - barH
                        val barBrush = Brush.horizontalGradient(
                            listOf(CockpitGreen, CockpitAmber, CockpitFlame, CockpitRed)
                        )
                        val barRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        val markerX = (normalized * size.width).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                        val tri = Path().apply {
                            moveTo(markerX, barY - 1.dp.toPx())
                            lineTo(markerX - 4.dp.toPx(), barY - 7.dp.toPx())
                            lineTo(markerX + 4.dp.toPx(), barY - 7.dp.toPx())
                            close()
                        }
                        onDrawBehind {
                            drawRoundRect(
                                brush = barBrush,
                                topLeft = Offset(0f, barY),
                                size = Size(size.width, barH),
                                cornerRadius = barRadius
                            )
                            drawPath(path = tri, color = CockpitText)
                        }
                    }
            )
        }
    }
}

@Composable
private fun CpuSpeedGaugeCard(
    cpuFreqMHz: Int,
    cpuMaxFreqMHz: Int,
    modifier: Modifier = Modifier
) {
    val ghz = (cpuFreqMHz.coerceAtLeast(100) / 1000f)
    val maxRef = cpuMaxFreqMHz.takeIf { it > 400 } ?: 3200
    val ratio = (cpuFreqMHz.toFloat() / maxRef.toFloat()).coerceIn(0.08f, 1f)
    val animatedRatioState = animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "cpu_gauge_ratio"
    )

    Box(
        modifier = modifier
            .testTag("xspace_cpu_gauge_card")
            .height(92.dp)
            .clip(TelemetryCardShape)
            .background(CockpitSurface)
            .border(0.8.dp, CockpitBorder, TelemetryCardShape)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "CPU SPEED",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                ),
                color = CockpitMuted,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .drawWithCache {
                            val strokeW = 5.dp.toPx()
                            val inset = strokeW * 0.6f
                            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                            val topLeft = Offset(inset, inset)
                            val arcStroke = Stroke(width = strokeW, cap = StrokeCap.Round)
                            val sweepBrush = Brush.sweepGradient(
                                listOf(CockpitFlame, CockpitFlameBright, CockpitAmber)
                            )
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val innerR = (arcSize.minDimension / 2f) - strokeW * 1.1f
                            val outerR = (arcSize.minDimension / 2f) + strokeW * 0.4f
                            val needleStroke = 2.dp.toPx()

                            onDrawBehind {
                                // Deferred read inside draw phase => zero recompositions during sweep!
                                val currentRatio = animatedRatioState.value
                                drawArc(
                                    color = Color(0xFF332D2A),
                                    startAngle = 140f,
                                    sweepAngle = 260f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = arcStroke
                                )
                                drawArc(
                                    brush = sweepBrush,
                                    startAngle = 140f,
                                    sweepAngle = 260f * currentRatio,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = arcStroke
                                )
                                val angleRad = Math.toRadians((140f + 260f * currentRatio).toDouble())
                                val cosA = cos(angleRad).toFloat()
                                val sinA = sin(angleRad).toFloat()
                                drawLine(
                                    color = CockpitText,
                                    start = Offset(center.x + innerR * cosA, center.y + innerR * sinA),
                                    end = Offset(center.x + outerR * cosA, center.y + outerR * sinA),
                                    strokeWidth = needleStroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(java.util.Locale.US, "%.2f", ghz),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = CockpitText
                    )
                    Text(
                        text = "GHz",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontSize = 9.sp
                        ),
                        color = CockpitMuted
                    )
                }
            }
        }
    }
}
