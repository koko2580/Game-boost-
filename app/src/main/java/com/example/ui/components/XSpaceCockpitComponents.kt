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
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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

private data class EmberSeed(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val swayAmp: Float,
    val alpha: Float
)

@Composable
fun XSpaceHexEmberBackdrop(
    animateVisuals: Boolean,
    modifier: Modifier = Modifier
) {
    val embers = remember {
        listOf(
            EmberSeed(0.08f, 0.22f, 2.2f, 0.7f, 0.015f, 0.50f),
            EmberSeed(0.19f, 0.78f, 3.0f, 0.45f, 0.020f, 0.36f),
            EmberSeed(0.32f, 0.45f, 1.8f, 0.9f, 0.012f, 0.42f),
            EmberSeed(0.46f, 0.14f, 2.6f, 0.55f, 0.018f, 0.30f),
            EmberSeed(0.55f, 0.65f, 2.0f, 0.8f, 0.014f, 0.48f),
            EmberSeed(0.68f, 0.30f, 3.4f, 0.40f, 0.022f, 0.34f),
            EmberSeed(0.79f, 0.86f, 2.1f, 0.75f, 0.016f, 0.46f),
            EmberSeed(0.88f, 0.52f, 2.8f, 0.50f, 0.019f, 0.40f),
            EmberSeed(0.94f, 0.18f, 3.6f, 0.38f, 0.014f, 0.28f),
            EmberSeed(0.24f, 0.92f, 1.9f, 0.85f, 0.017f, 0.44f),
            EmberSeed(0.62f, 0.88f, 2.4f, 0.62f, 0.015f, 0.38f),
            EmberSeed(0.40f, 0.60f, 1.6f, 0.95f, 0.011f, 0.36f)
        )
    }

    val driftProgressState = if (animateVisuals) {
        val infinite = rememberInfiniteTransition(label = "xspace_ember_drift")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ember_phase"
        )
    } else {
        null
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Warm obsidian carbon base
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0E0B0A), Color(0xFF140D0B), Color(0xFF0A0908)),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        // Subtle warm ambient flame vignettes
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(CockpitFlame.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.14f),
                radius = size.maxDimension * 0.52f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFAA3112).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.14f, size.height * 0.85f),
                radius = size.maxDimension * 0.48f
            )
        )

        // Subtle honeycomb hexagon grid
        val hexRadius = 18.dp.toPx()
        val hexWidth = (hexRadius * 1.732f)
        val hexRowStep = hexRadius * 1.5f
        val cols = (size.width / hexWidth).toInt() + 2
        val rows = (size.height / hexRowStep).toInt() + 2
        val hexStroke = Stroke(width = 0.8.dp.toPx())
        val hexColor = Color(0xFF5A372B).copy(alpha = 0.16f)
        val path = Path()

        for (r in 0..rows) {
            val cy = r * hexRowStep
            val xOffset = if (r % 2 == 1) hexWidth * 0.5f else 0f
            for (c in 0..cols) {
                val cx = c * hexWidth + xOffset
                path.reset()
                for (i in 0 until 6) {
                    val angle = (PI / 3.0) * i - (PI / 6.0)
                    val px = cx + (hexRadius * 0.92f) * cos(angle).toFloat()
                    val py = cy + (hexRadius * 0.92f) * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = hexColor, style = hexStroke)
            }
        }

        // Gently rising ember particles
        val phase = driftProgressState?.value ?: 0.25f
        embers.forEach { e ->
            val yFrac = (e.yOffset - phase * e.speed).let { ((it % 1f) + 1f) % 1f }
            val sway = sin((phase * 2.0 * PI) + e.yOffset * 10.0).toFloat() * e.swayAmp
            val cx = (e.xFrac + sway).coerceIn(0f, 1f) * size.width
            val cy = yFrac * size.height
            val rad = e.radiusDp.dp.toPx()
            drawCircle(
                color = CockpitFlame.copy(alpha = e.alpha * 0.35f),
                radius = rad * 2.8f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = CockpitFlameBright.copy(alpha = e.alpha),
                radius = rad,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun XSpaceTopRail(
    activeTab: XSpaceCockpitTab,
    boostLevel: Int,
    clockText: String,
    telemetry: HardwareTelemetry,
    remainingTurboSeconds: Long,
    onSelectTab: (XSpaceCockpitTab) -> Unit,
    onAddTurboTime: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeLevel = boostLevel.coerceIn(0, 3)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Angled X Game Space brand + LVL indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                XGameSpaceWingMark(modifier = Modifier.size(34.dp))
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

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(CockpitBorderBright.copy(alpha = 0.7f))
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LVL ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        ),
                        color = CockpitMuted
                    )
                    Text(
                        text = "$safeLevel",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = if (safeLevel > 0) CockpitFlame else CockpitRed
                    )
                    Text(
                        text = "/3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = CockpitMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (idx in 0 until 3) {
                        val filled = idx < safeLevel
                        val segColor by animateColorAsState(
                            targetValue = if (filled) CockpitFlame else Color(0xFF332D2A),
                            animationSpec = tween(260),
                            label = "lvl_seg_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .width(13.dp)
                                .height(4.dp)
                                .clip(parallelogramShape(3f))
                                .background(segColor)
                        )
                    }
                }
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
            val minsLeft = (remainingTurboSeconds / 60L).toInt()
            val timeActive = remainingTurboSeconds > 0L
            Row(
                modifier = Modifier
                    .testTag("xspace_turbo_time_chip")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onAddTurboTime() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Turbo Time",
                    tint = if (timeActive) CockpitFlame else CockpitAmber,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (timeActive) "${minsLeft}m" else "+1h",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = CockpitText
                )
                Text(
                    text = "/ ${if (timeActive) "ON" else "AD"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontSize = 11.sp
                    ),
                    color = if (timeActive) CockpitMuted else CockpitAmber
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
        targetValue = if (selected) CockpitFlame else Color(0xFF211B19).copy(alpha = 0.88f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "tab_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color(0xFF140D0B) else CockpitSecondary,
        animationSpec = tween(durationMillis = 200),
        label = "tab_icon"
    )
    val shape = remember { parallelogramShape(18f) }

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
                .clip(shape)
                .background(bgColor)
                .then(
                    if (!selected) Modifier.border(0.8.dp, CockpitBorder.copy(alpha = 0.7f), shape)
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
private fun XGameSpaceWingMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val outer = Path().apply {
            moveTo(0f, h * 0.42f)
            lineTo(w * 0.62f, h * 0.08f)
            lineTo(w * 0.96f, h * 0.14f)
            lineTo(w * 0.48f, h * 0.44f)
            lineTo(w * 0.78f, h * 0.60f)
            lineTo(w * 0.56f, h * 0.92f)
            close()
        }
        val inner = Path().apply {
            moveTo(w * 0.24f, h * 0.46f)
            lineTo(w * 0.66f, h * 0.25f)
            lineTo(w * 0.52f, h * 0.46f)
            lineTo(w * 0.64f, h * 0.68f)
            close()
        }
        drawPath(
            path = outer,
            brush = Brush.linearGradient(listOf(CockpitFlameBright, CockpitFlame))
        )
        drawPath(
            path = inner,
            color = CockpitVoid
        )
        drawCircle(
            color = CockpitFlameBright,
            radius = w * 0.06f,
            center = Offset(w * 0.52f, h * 0.47f)
        )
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
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(
            items = addedGames,
            key = { _, app -> app.packageName }
        ) { index, game ->
            val isSelected = index == selectedIndex
            val cardWidth by animateDpAsState(
                targetValue = if (isSelected) activeWidth else inactiveWidth,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "card_w_${game.packageName}"
            )
            val cardHeight by animateDpAsState(
                targetValue = if (isSelected) activeHeight else inactiveHeight,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "card_h_${game.packageName}"
            )
            val cardAlpha by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.58f,
                animationSpec = tween(240),
                label = "card_a_${game.packageName}"
            )

            val iconBitmap by produceState<ImageBitmap?>(
                initialValue = peekAppIcon(game.packageName),
                key1 = game.packageName
            ) {
                value = peekAppIcon(game.packageName) ?: loadAppIconAsync(game.packageName)
            }

            val cardShape = remember { CutCornerShape(topEnd = 18.dp) }
            Box(
                modifier = Modifier
                    .testTag("xspace_game_card_${game.packageName}")
                    .width(cardWidth)
                    .height(cardHeight)
                    .graphicsLayer { alpha = cardAlpha }
                    .clip(cardShape)
                    .background(CockpitSurface)
                    .border(
                        width = if (isSelected) 1.2.dp else 0.8.dp,
                        color = if (isSelected) CockpitFlame.copy(alpha = 0.58f) else CockpitBorder,
                        shape = cardShape
                    )
                    .clickable {
                        onSelectGame(game.packageName)
                    }
            ) {
                // Soft zoomed app icon backdrop art
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (isSelected) 0.55f else 0.35f)
                            .blur(if (isSelected) 22.dp else 18.dp)
                    )
                }

                // Bottom warm flame vignette overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (isSelected) {
                                    listOf(
                                        Color(0x66120F0E),
                                        Color(0x991C130F),
                                        Color(0xD96C2612)
                                    )
                                } else {
                                    listOf(Color(0x9912100F), Color(0xCC12100F))
                                }
                            )
                        )
                )

                // Top-right chamfered settings/tune button on selected card
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .testTag("xspace_game_tune_btn")
                            .align(Alignment.TopEnd)
                            .size(48.dp)
                            .clickable { onOpenGameTools() },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CutCornerShape(6.dp))
                                .background(Color(0xCC181311))
                                .border(1.dp, CockpitFlame.copy(alpha = 0.5f), CutCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Control Center",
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
            val addShape = remember { CutCornerShape(topEnd = 16.dp) }
            Box(
                modifier = Modifier
                    .testTag("xspace_add_game_btn")
                    .width(96.dp)
                    .height(inactiveHeight)
                    .clip(addShape)
                    .background(CockpitSurface.copy(alpha = 0.72f))
                    .border(1.dp, CockpitBorderBright.copy(alpha = 0.65f), addShape)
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
    modifier: Modifier = Modifier
) {
    val safePerform = performPercent.coerceIn(0, 100)
    val filledSegments = (safePerform / 10).coerceIn(0, 10)
    val btnShape = remember { parallelogramShape(16f) }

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
                        text = if (remainingTurboSeconds > 0L) "LAUNCH" else "UNLOCK & PLAY",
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
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = Color(0xFF140B08),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (remainingTurboSeconds > 0L) {
                                "${(remainingTurboSeconds / 60L).coerceAtLeast(1L)}m"
                            } else {
                                "AD"
                            },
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
                                    .clip(parallelogramShape(2f))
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
    val shape = remember { CutCornerShape(topStart = 12.dp) }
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
            .clip(shape)
            .background(CockpitSurface.copy(alpha = 0.92f))
            .border(0.8.dp, CockpitBorder, shape)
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
            // Mini sparkline curve driven by frame-time/FPS stability
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val points = if (history.size >= 4) {
                    history.takeLast(12).map { it.frameTimeMs.coerceIn(8f, 40f) }
                } else {
                    listOf(16f, 18f, 15f, 19f, 16f, 17f, 15f)
                }
                val minV = points.minOrNull() ?: 10f
                val maxV = (points.maxOrNull() ?: 30f).coerceAtLeast(minV + 1f)
                val path = Path()
                val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                points.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val norm = (v - minV) / (maxV - minV)
                    val y = size.height - norm * size.height
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(CockpitFlame, CockpitAmber, pingColor)),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )
                val lastY = size.height - ((points.last() - minV) / (maxV - minV)) * size.height
                drawCircle(
                    color = pingColor,
                    radius = 2.6.dp.toPx(),
                    center = Offset(size.width, lastY)
                )
            }
        }
    }
}

@Composable
private fun TemperatureCard(
    tempCelsius: Float,
    modifier: Modifier = Modifier
) {
    val shape = remember { CutCornerShape(topStart = 12.dp) }
    val safeTemp = if (tempCelsius.isFinite()) tempCelsius else 35.0f
    val normalized = ((safeTemp - 25f) / 25f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .testTag("xspace_temp_card")
            .height(82.dp)
            .clip(shape)
            .background(CockpitSurface.copy(alpha = 0.92f))
            .border(0.8.dp, CockpitBorder, shape)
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
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val barY = size.height - 4.dp.toPx()
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(CockpitGreen, CockpitAmber, CockpitFlame, CockpitRed)
                    ),
                    topLeft = Offset(0f, barY),
                    size = Size(size.width, 4.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                val markerX = (normalized * size.width).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
                val tri = Path().apply {
                    moveTo(markerX, barY - 1.dp.toPx())
                    lineTo(markerX - 4.dp.toPx(), barY - 7.dp.toPx())
                    lineTo(markerX + 4.dp.toPx(), barY - 7.dp.toPx())
                    close()
                }
                drawPath(path = tri, color = CockpitText)
            }
        }
    }
}

@Composable
private fun CpuSpeedGaugeCard(
    cpuFreqMHz: Int,
    cpuMaxFreqMHz: Int,
    modifier: Modifier = Modifier
) {
    val shape = remember { CutCornerShape(topStart = 12.dp) }
    val ghz = (cpuFreqMHz.coerceAtLeast(100) / 1000f)
    val maxRef = cpuMaxFreqMHz.takeIf { it > 400 } ?: 3200
    val ratio = (cpuFreqMHz.toFloat() / maxRef.toFloat()).coerceIn(0.08f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "cpu_gauge_ratio"
    )

    Box(
        modifier = modifier
            .testTag("xspace_cpu_gauge_card")
            .height(92.dp)
            .clip(shape)
            .background(CockpitSurface.copy(alpha = 0.92f))
            .border(0.8.dp, CockpitBorder, shape)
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
                Canvas(modifier = Modifier.size(68.dp)) {
                    val strokeW = 5.dp.toPx()
                    val inset = strokeW * 0.6f
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)
                    drawArc(
                        color = Color(0xFF332D2A),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(CockpitFlame, CockpitFlameBright, CockpitAmber)
                        ),
                        startAngle = 140f,
                        sweepAngle = 260f * animatedRatio,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    // Subtle needle tick along arc
                    val angleDeg = 140f + 260f * animatedRatio
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val innerR = (arcSize.minDimension / 2f) - strokeW * 1.1f
                    val outerR = (arcSize.minDimension / 2f) + strokeW * 0.4f
                    drawLine(
                        color = CockpitText,
                        start = Offset(
                            center.x + innerR * cos(angleRad).toFloat(),
                            center.y + innerR * sin(angleRad).toFloat()
                        ),
                        end = Offset(
                            center.x + outerR * cos(angleRad).toFloat(),
                            center.y + outerR * sin(angleRad).toFloat()
                        ),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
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
