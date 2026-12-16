package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameTurboSettings
import com.example.data.InstalledAppInfo
import com.example.data.StorageRamHealthSnapshot
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberElevated
import com.example.ui.theme.CyberSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
// #10 GLASSMORPHIC HOLO CARD MODIFIER + CYBER WARP TUNNEL LAUNCH
// =====================================================================

fun Modifier.glassmorphicHoloCard(
    accentColor: Color,
    shape: androidx.compose.ui.graphics.Shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            colors = listOf(
                Color(0xD8141C30),
                Color(0xEA0B101D),
                Color(0xF5060912)
            )
        )
    )
    .border(
        width = 1.2.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.24f),
                accentColor.copy(alpha = 0.72f),
                CyberBorder.copy(alpha = 0.65f)
            )
        ),
        shape = shape
    )

@Composable
fun CyberWarpLaunchOverlay(
    gameName: String,
    cpuModeLabel: String,
    glowColor: Color
) {
    val infinite = rememberInfiniteTransition(label = "warp_tunnel")
    val warpPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(580, easing = LinearEasing)),
        label = "warp_phase"
    )
    val scalePulse by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "warp_scale"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cyber_warp_launch_overlay")
            .background(
                Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.30f), ObsidianVoid)
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        // High-speed 0.6s radial cyber warp streaks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.maxDimension * 0.75f
            val streakCount = 24
            for (i in 0 until streakCount) {
                val angle = Math.toRadians((i * (360.0 / streakCount)))
                val prog = (warpPhase + (i % 4) * 0.25f) % 1f
                val inner = maxR * (0.12f + prog * 0.55f)
                val outer = (inner + maxR * 0.22f).coerceAtMost(maxR)
                drawLine(
                    color = if (i % 2 == 0) glowColor.copy(alpha = 0.55f * (1f - prog * 0.5f))
                    else ElectricCyan.copy(alpha = 0.42f * (1f - prog * 0.5f)),
                    start = Offset(c.x + (inner * cos(angle)).toFloat(), c.y + (inner * sin(angle)).toFloat()),
                    end = Offset(c.x + (outer * cos(angle)).toFloat(), c.y + (outer * sin(angle)).toFloat()),
                    strokeWidth = (1.6f + prog * 1.8f).dp.toPx()
                )
            }
            drawCircle(
                color = glowColor.copy(alpha = 0.30f * (1f - warpPhase)),
                radius = maxR * (0.20f + warpPhase * 0.65f),
                center = c
            )
        }

        val isLandscape = maxWidth > maxHeight
        val reactorSize = if (isLandscape) {
            (maxHeight * 0.52f).coerceIn(120.dp, 176.dp)
        } else {
            (maxWidth * 0.44f).coerceIn(140.dp, 188.dp)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scalePulse)
                .padding(24.dp)
        ) {
            TurboCockpitReactor(
                glowColor = glowColor,
                animatePulse = true,
                centerTitle = "WARP",
                modifier = Modifier.size(reactorSize)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "TURBO X WARP ENGAGED",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.2.sp
                ),
                color = glowColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Launching $gameName • $cpuModeLabel",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "0.6s Hyper-Boost Tunnel",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
        }
    }
}

// =====================================================================
// #2 3D PERSPECTIVE GAME DECK + GAME-SPECIFIC ACCENT
// =====================================================================

private val CURATED_GAME_ACCENTS = listOf(
    CrimsonTurbo,
    ElectricCyan,
    CyberAmber,
    EmeraldBright,
    Color(0xFF9D4EDD),
    Color(0xFFFF6D00)
)

fun deriveGameAccentColor(
    packageName: String?,
    appIcon: ImageBitmap?,
    fallbackAccent: Color
): Color {
    if (packageName.isNullOrBlank()) return fallbackAccent
    if (appIcon != null) {
        runCatching {
            val bmp = appIcon.asAndroidBitmap()
            val w = bmp.width
            val h = bmp.height
            if (w > 4 && h > 4) {
                var bestColor: Color? = null
                var bestScore = 0f
                val stepX = (w / 6).coerceAtLeast(1)
                val stepY = (h / 6).coerceAtLeast(1)
                for (x in stepX until w - stepX step stepX) {
                    for (y in stepY until h - stepY step stepY) {
                        val px = bmp.getPixel(x, y)
                        val alpha = (px ushr 24) and 0xFF
                        if (alpha < 180) continue
                        val r = ((px ushr 16) and 0xFF) / 255f
                        val g = ((px ushr 8) and 0xFF) / 255f
                        val b = (px and 0xFF) / 255f
                        val maxC = maxOf(r, g, b)
                        val minC = minOf(r, g, b)
                        val sat = if (maxC > 0f) (maxC - minC) / maxC else 0f
                        val score = sat * maxC
                        if (score > bestScore && maxC > 0.35f && sat > 0.25f) {
                            bestScore = score
                            bestColor = Color(r.coerceAtLeast(0.18f), g.coerceAtLeast(0.18f), b.coerceAtLeast(0.18f), 1f)
                        }
                    }
                }
                if (bestColor != null) return bestColor
            }
        }
    }
    val idx = abs(packageName.hashCode()) % CURATED_GAME_ACCENTS.size
    return CURATED_GAME_ACCENTS[idx]
}

@Composable
fun PerspectiveGameDeck(
    games: List<InstalledAppInfo>,
    selectedPackage: String?,
    accentColor: Color,
    peekAppIcon: (String) -> ImageBitmap?,
    loadAppIconAsync: suspend (String) -> ImageBitmap?,
    onSelectGame: (String) -> Unit,
    modifier: Modifier = Modifier,
    lowRamMode: Boolean = false
) {
    val selectedIdx = games.indexOfFirst { it.packageName == selectedPackage }.coerceAtLeast(0)
    val cardShape = remember { CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp) }
    val iconShape = remember { RoundedCornerShape(8.dp) }
    val idleBrush = remember {
        Brush.horizontalGradient(
            listOf(CyberSlate.copy(alpha = 0.88f), MidnightSurface.copy(alpha = 0.88f))
        )
    }

    LazyRow(
        modifier = modifier
            .testTag("perspective_game_deck")
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
        flingBehavior = rememberTurboFlingBehavior()
    ) {
        itemsIndexed(
            items = games,
            key = { _, item -> item.packageName },
            contentType = { _, _ -> "deck_card" }
        ) { idx, game ->
            val selected = game.packageName == selectedPackage
            val icon by produceState<ImageBitmap?>(
                initialValue = peekAppIcon(game.packageName),
                key1 = game.packageName
            ) {
                if (value == null) {
                    value = loadAppIconAsync(game.packageName)
                }
            }
            val cardAccent = remember(game.packageName, if (lowRamMode) null else icon, accentColor, lowRamMode) {
                if (lowRamMode) {
                    deriveGameAccentColor(game.packageName, null, accentColor)
                } else {
                    deriveGameAccentColor(game.packageName, icon, accentColor)
                }
            }
            val rotY: Float
            val cardScale: Float
            val borderCol: Color
            if (lowRamMode) {
                rotY = 0f
                cardScale = 1.0f
                borderCol = if (selected) cardAccent else CyberBorder
            } else {
                val dist = (idx - selectedIdx).coerceIn(-2, 2)
                val animatedRotY by animateFloatAsState(
                    targetValue = when {
                        games.size <= 1 || selected -> 0f
                        dist < 0 -> 10f
                        else -> -10f
                    },
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                    label = "deck_rot_${game.packageName}"
                )
                val animatedScale by animateFloatAsState(
                    targetValue = if (selected || games.size <= 1) 1.0f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.72f),
                    label = "deck_scale_${game.packageName}"
                )
                val animatedBorder by animateColorAsState(
                    targetValue = if (selected) cardAccent else CyberBorder,
                    animationSpec = tween(220),
                    label = "deck_border_${game.packageName}"
                )
                rotY = animatedRotY
                cardScale = animatedScale
                borderCol = animatedBorder
            }

            val baseModifier = Modifier
                .testTag("deck_card_${game.packageName}")
                .let { mod ->
                    if (lowRamMode) {
                        mod
                    } else {
                        mod.graphicsLayer {
                            rotationY = rotY
                            scaleX = cardScale
                            scaleY = cardScale
                            cameraDistance = 12f * density
                        }
                    }
                }

            Row(
                modifier = baseModifier
                    .height(52.dp)
                    .clip(cardShape)
                    .background(
                        if (selected) Brush.horizontalGradient(
                            listOf(cardAccent.copy(alpha = 0.26f), MidnightSurface.copy(alpha = 0.94f))
                        ) else idleBrush
                    )
                    .border(if (selected) 1.5.dp else 1.dp, borderCol, cardShape)
                    .clickable { onSelectGame(game.packageName) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon!!,
                        contentDescription = game.appName,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(iconShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(iconShape)
                            .background(CyberElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = cardAccent, modifier = Modifier.size(18.dp))
                    }
                }
                Column {
                    Text(
                        text = game.appName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.5.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (selected) {
                        Text(
                            text = "ACTIVE DECK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp
                            ),
                            color = cardAccent
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// #9 GESTURE-FIRST HOLD-TO-BOOST LAUNCH & SWIPE-UP QUICK-DRAW DOCK
// =====================================================================

@Composable
fun HoldToBoostLaunchButton(
    accentColor: Color,
    accentDeep: Color,
    compact: Boolean = false,
    fullWidth: Boolean = false,
    onInstantLaunch: () -> Unit,
    onHoldBoostAndLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }

    val buttonScale by animateFloatAsState(
        targetValue = if (isHolding) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "hold_launch_scale"
    )
    // Ensure white label text always has strong contrast even when a game icon has bright yellow/cyan accent
    val luma = 0.2126f * accentColor.red + 0.7152f * accentColor.green + 0.0722f * accentColor.blue
    val gradStart = if (luma > 0.42f) {
        androidx.compose.ui.graphics.lerp(accentColor, accentDeep, 0.52f)
    } else {
        accentColor
    }
    val gradEnd = androidx.compose.ui.graphics.lerp(accentDeep, ObsidianVoid, 0.28f)
    val btnShape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 6.dp, bottomStart = 6.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .scale(buttonScale)
                .testTag("start_play_button")
                .height(if (compact) 48.dp else 52.dp)
                .then(
                    if (fullWidth) Modifier.fillMaxWidth()
                    else Modifier.widthIn(min = if (compact) 192.dp else 226.dp, max = if (compact) 228.dp else 272.dp)
                )
                .clip(btnShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(gradStart, accentDeep, gradEnd)
                    )
                )
                .border(
                    1.4.dp,
                    if (isHolding) Color.White else accentColor.copy(alpha = 0.92f),
                    btnShape
                )
                .pointerInput(onInstantLaunch, onHoldBoostAndLaunch) {
                    detectTapGestures(
                        onTap = {
                            onInstantLaunch()
                        },
                        onPress = {
                            isHolding = true
                            holdProgress = 0f
                            val chargeJob = scope.launch {
                                val steps = 14
                                for (i in 1..steps) {
                                    delay(45L)
                                    holdProgress = i / steps.toFloat()
                                }
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isHolding = false
                                holdProgress = 0f
                                onHoldBoostAndLaunch()
                            }
                            try {
                                tryAwaitRelease()
                            } finally {
                                if (chargeJob.isActive) {
                                    chargeJob.cancel()
                                }
                                isHolding = false
                                holdProgress = 0f
                            }
                        }
                    )
                }
                .padding(horizontal = if (compact) 16.dp else 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isHolding) Icons.Rounded.Bolt else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (compact) 19.dp else 22.dp)
                    )
                    Text(
                        text = if (isHolding) "CHARGING BOOST..." else "LAUNCH TURBO",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 15.sp else 17.sp,
                            letterSpacing = 1.0.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
                if (isHolding) {
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { holdProgress },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .width(120.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun QuickDrawGesturePill(
    accentColor: Color,
    onOpenQuickDock: () -> Unit,
    modifier: Modifier = Modifier,
    fullWidth: Boolean = false
) {
    val pillShape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Row(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .testTag("quick_draw_dock_trigger")
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .background(MidnightSurface.copy(alpha = 0.88f))
            .border(1.dp, accentColor.copy(alpha = 0.55f), pillShape)
            .pointerInput(Unit) {
                var dragY = 0f
                detectVerticalDragGestures(
                    onDragEnd = { dragY = 0f },
                    onDragCancel = { dragY = 0f }
                ) { change, dragAmount ->
                    change.consume()
                    dragY += dragAmount
                    if (dragY < -28f) {
                        dragY = 0f
                        onOpenQuickDock()
                    }
                }
            }
            .clickable { onOpenQuickDock() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowUp,
            contentDescription = "Swipe up for Quick Tools",
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "SWIPE UP • QUICK-DRAW TACTICAL DOCK",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun QuickDrawToolDockSheet(
    visible: Boolean,
    settings: GameTurboSettings,
    storageHealth: StorageRamHealthSnapshot,
    accentColor: Color,
    onDismiss: () -> Unit,
    onBoostRam: () -> Unit,
    onRunPingTest: () -> Unit,
    onToggleOverlay: () -> Unit,
    onOpenProStudio: (ProToolkitStudioTab) -> Unit,
    onOpenHyperLab: () -> Unit = {},
    onOpenPlugins: () -> Unit = {},
    onOpenVoiceChanger: () -> Unit = {}
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        ),
        exit = fadeOut(tween(150)) + slideOutVertically(targetOffsetY = { it / 2 })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("quick_draw_tool_dock_sheet")
                .background(ObsidianVoid.copy(alpha = 0.65f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .glassmorphicHoloCard(accentColor)
                    .clickable(enabled = false) {}
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUICK-DRAW TACTICAL DOCK",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        ),
                        color = accentColor
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Quick Dock",
                        tint = TextSecondary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clickable { onDismiss() }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickDockActionTile(
                        title = "One Tap Boost",
                        subtitle = "Free RAM",
                        icon = Icons.Rounded.RocketLaunch,
                        color = accentColor,
                        onClick = { onDismiss(); onBoostRam() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockActionTile(
                        title = "Ping Guard",
                        subtitle = "Test Latency",
                        icon = Icons.Rounded.NetworkCheck,
                        color = ElectricCyan,
                        onClick = { onDismiss(); onRunPingTest() },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockActionTile(
                        title = "Floating HUD",
                        subtitle = "Pill / Wheel",
                        icon = Icons.Rounded.AcUnit,
                        color = EmeraldBright,
                        onClick = { onDismiss(); onToggleOverlay() },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickDockActionTile(
                        title = "Crosshair",
                        subtitle = settings.crosshairStyle.label,
                        icon = Icons.Rounded.GpsFixed,
                        color = CrimsonTurbo,
                        onClick = { onDismiss(); onOpenProStudio(ProToolkitStudioTab.AIM_GUARD) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockActionTile(
                        title = "Audio Pro",
                        subtitle = settings.eqPreset.label,
                        icon = Icons.Rounded.VolumeUp,
                        color = CyberAmber,
                        onClick = { onDismiss(); onOpenProStudio(ProToolkitStudioTab.AUDIO_PRO) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockActionTile(
                        title = "Storage Clean",
                        subtitle = "${String.format(java.util.Locale.US, "%.1f", storageHealth.storageFreeGb)} GB Free",
                        icon = Icons.Rounded.CleaningServices,
                        color = EmeraldBright,
                        onClick = { onDismiss(); onOpenProStudio(ProToolkitStudioTab.STORAGE_CLEAN) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickDockActionTile(
                        title = "Hyper Lab",
                        subtitle = "10 Pro Modules",
                        icon = Icons.Rounded.Bolt,
                        color = ElectricCyan,
                        onClick = { onDismiss(); onOpenHyperLab() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_dock_hyper_lab_btn")
                    )
                    QuickDockActionTile(
                        title = "Turbo Plugins",
                        subtitle = "${settings.enabledPluginIds.size} Active • Packs",
                        icon = Icons.Rounded.Extension,
                        color = EmeraldBright,
                        onClick = { onDismiss(); onOpenPlugins() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_dock_plugins_btn")
                    )
                    QuickDockActionTile(
                        title = "Voice FX",
                        subtitle = "Real-Time DSP",
                        icon = Icons.Rounded.GraphicEq,
                        color = ElectricCyan,
                        onClick = { onDismiss(); onOpenVoiceChanger() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_dock_voice_changer_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDockActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 4.dp, bottomStart = 4.dp)
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(CyberSlate.copy(alpha = 0.88f))
            .border(1.dp, color.copy(alpha = 0.5f), shape)
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
