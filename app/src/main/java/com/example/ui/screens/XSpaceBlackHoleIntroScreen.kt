package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DoubleArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.GameTurboSettings
import com.example.data.XSpaceIntroAudioEngine
import com.example.ui.components.TurboXLogoMark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

private val GlassObsidian = Color(0xFF040509)
private val GlassSurfaceTop = Color(0x36FFFFFF)
private val GlassSurfaceBottom = Color(0x0DFFFFFF)
private val GlassCrimsonGlow = Color(0xFFFF1744)
private val GlassBorderBright = Color(0x47FFFFFF)
private val GlassBorderDim = Color(0x14FFFFFF)

internal const val FLAGSHIP_INTRO_DURATION_MS = 1500
internal const val FLAGSHIP_INTRO_LITE_DURATION_MS = 340

internal data class XSpacePerformanceProfile(
    val particleCount: Int,
    val useShaderBackdrop: Boolean,
    val useSimplifiedFallback: Boolean
)

internal fun resolveXSpacePerformanceProfile(
    context: Context,
    settings: GameTurboSettings,
    sdkInt: Int = Build.VERSION.SDK_INT
): XSpacePerformanceProfile {
    val am = runCatching {
        context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    }.getOrNull()
    val isLowRam = am?.isLowRamDevice == true
    val cores = Runtime.getRuntime().availableProcessors()
    val constrained = isLowRam || cores <= 4 || settings.lowRamOverlayMode
    val fallbackOnly = !settings.openingAnimation

    return when {
        fallbackOnly -> XSpacePerformanceProfile(
            particleCount = 0,
            useShaderBackdrop = false,
            useSimplifiedFallback = true
        )
        constrained -> XSpacePerformanceProfile(
            particleCount = 0,
            useShaderBackdrop = false,
            useSimplifiedFallback = false
        )
        else -> XSpacePerformanceProfile(
            particleCount = 0,
            useShaderBackdrop = false,
            useSimplifiedFallback = false
        )
    }
}

/**
 * A3: Minimal Flagship Glass X-Space Intro (~1.5s).
 * Clean dark frosted-glass emblem, soft ambient aura glow, smooth scale-zoom entry,
 * ultra-lightweight GPU rendering (zero shaders / zero heavy particle loops).
 */
@Composable
fun XSpaceBlackHoleIntroScreen(
    settings: GameTurboSettings,
    onToggleMute: (Boolean) -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current

    val profile = remember(settings.lowRamOverlayMode, settings.openingAnimation) {
        resolveXSpacePerformanceProfile(context, settings)
    }
    val audioEngine = remember(context) { XSpaceIntroAudioEngine(context) }

    var savedProgress by rememberSaveable { mutableFloatStateOf(0f) }
    val introProgress = remember { Animatable(savedProgress.coerceIn(0f, 1f)) }
    var transitionDispatched by rememberSaveable { mutableStateOf(false) }
    var readyHapticSent by remember { mutableStateOf(false) }
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var localMuted by rememberSaveable { mutableStateOf(!settings.xSpaceIntroSoundEnabled) }

    val statusText by remember {
        derivedStateOf {
            val p = introProgress.value
            when {
                p < 0.48f -> "INITIALIZING X-SPACE"
                p < 0.84f -> "CALIBRATING ENGINE"
                else -> "READY TO LAUNCH"
            }
        }
    }

    fun completeIntro() {
        if (transitionDispatched) return
        transitionDispatched = true
        savedProgress = 1f
        audioEngine.release()
        onFinished()
    }

    BackHandler(enabled = !transitionDispatched) {
        completeIntro()
    }

    LaunchedEffect(settings.xSpaceIntroSoundEnabled) {
        val nextMuted = !settings.xSpaceIntroSoundEnabled
        localMuted = nextMuted
        audioEngine.setMuted(nextMuted, scope, introProgress.value)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isLifecycleResumed = true
                    audioEngine.resume(scope, introProgress.value)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isLifecycleResumed = false
                    savedProgress = introProgress.value
                    audioEngine.pause()
                }
                Lifecycle.Event.ON_DESTROY -> {
                    audioEngine.release()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioEngine.release()
        }
    }

    LaunchedEffect(isLifecycleResumed, profile.useSimplifiedFallback, transitionDispatched) {
        if (!isLifecycleResumed || transitionDispatched) return@LaunchedEffect
        val totalMs = if (profile.useSimplifiedFallback) {
            FLAGSHIP_INTRO_LITE_DURATION_MS
        } else {
            FLAGSHIP_INTRO_DURATION_MS
        }
        if (!profile.useSimplifiedFallback) {
            audioEngine.start(scope, localMuted, introProgress.value)
        }
        val remainingFraction = (1f - introProgress.value).coerceIn(0f, 1f)
        val duration = (totalMs * remainingFraction).toInt().coerceAtLeast(80)
        introProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = LinearEasing)
        )
        completeIntro()
    }

    LaunchedEffect(statusText, profile.useSimplifiedFallback) {
        if (!profile.useSimplifiedFallback && !readyHapticSent && statusText == "READY TO LAUNCH") {
            readyHapticSent = true
            runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
        }
    }

    Box(
        modifier = modifier
            .testTag("xspace_black_hole_intro_root")
            .fillMaxSize()
            .background(GlassObsidian)
            .drawWithCache {
                val center = Offset(size.width * 0.5f, size.height * 0.48f)
                val maxR = maxOf(size.width, size.height) * 0.62f
                val bgBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF060912), GlassObsidian, Color(0xFF05060C))
                )
                val crimsonAura = Brush.radialGradient(
                    colors = listOf(GlassCrimsonGlow.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(center.x - size.width * 0.08f, center.y - size.height * 0.04f),
                    radius = (maxR * 0.72f).coerceAtLeast(1f)
                )
                val cyanAura = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(center.x + size.width * 0.10f, center.y + size.height * 0.06f),
                    radius = (maxR * 0.68f).coerceAtLeast(1f)
                )
                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = crimsonAura)
                    drawRect(brush = cyanAura)
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Minimal frosted-glass emblem pedestal with precision sweep ring
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val p = introProgress.value
                    val enterAlpha = (p / 0.24f).coerceIn(0f, 1f)
                    val exitFade = if (p > 0.86f) ((1f - p) / 0.14f).coerceIn(0f, 1f) else 1f
                    alpha = enterAlpha * exitFade
                    val scale = when {
                        p < 0.35f -> 0.88f + (p / 0.35f) * 0.12f
                        p > 0.82f -> 1f + ((p - 0.82f) / 0.18f) * 0.08f
                        else -> 1f
                    }
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer precision progress sweep ring (GPU redraw only — zero recomposition)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 2.4.dp.toPx()
                        val inset = strokeW * 2f
                        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                        val topLeft = Offset(inset, inset)
                        val p = introProgress.value.coerceIn(0f, 1f)

                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = arcSize.minDimension * 0.5f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(GlassCrimsonGlow, ElectricCyan, Color.White.copy(alpha = 0.9f), GlassCrimsonGlow)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * p,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }

                    // Frosted glass circular pedestal
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(GlassSurfaceTop, GlassSurfaceBottom)
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        GlassBorderBright,
                                        GlassBorderDim,
                                        ElectricCyan.copy(alpha = 0.38f)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        TurboXLogoMark(
                            accentColor = GlassCrimsonGlow,
                            modifier = Modifier.size(62.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "TURBO X",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            letterSpacing = 6.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "X-SPACE PORTAL",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            letterSpacing = 4.sp
                        ),
                        color = ElectricCyan.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 2.2.sp
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Minimal progress hairline at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 48.dp, vertical = 28.dp)
                .fillMaxWidth()
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(Color.White.copy(alpha = 0.10f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = introProgress.value.coerceIn(0f, 1f)
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                        scaleX = p
                    }
                    .background(
                        Brush.horizontalGradient(listOf(GlassCrimsonGlow, ElectricCyan))
                    )
            )
        }

        // Top-right frosted glass Mute & Skip controls (48dp touch targets)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pillShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .testTag("xspace_intro_mute_btn")
                    .minimumInteractiveComponentSize()
                    .clip(pillShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), pillShape)
                    .clickable {
                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                        val nextMuted = !localMuted
                        localMuted = nextMuted
                        audioEngine.setMuted(nextMuted, scope, introProgress.value)
                        onToggleMute(!nextMuted)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (localMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (localMuted) "Unmute Intro Audio" else "Mute Intro Audio",
                    tint = if (localMuted) TextMuted else ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                modifier = Modifier
                    .testTag("xspace_intro_skip_btn")
                    .minimumInteractiveComponentSize()
                    .clip(pillShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), pillShape)
                    .clickable {
                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                        completeIntro()
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) { append("SKIP") }
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        letterSpacing = 1.6.sp
                    )
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Rounded.DoubleArrow,
                    contentDescription = "Skip Intro",
                    tint = GlassCrimsonGlow,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
