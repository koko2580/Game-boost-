package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.graphics.RuntimeShader
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.GameTurboSettings
import com.example.data.XSpaceIntroAudioEngine
import com.example.ui.components.TurboXLogoMark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private val CosmicDeepSpace = Color(0xFF010208)
private val CosmicNebulaNavy = Color(0xFF060B1E)
private val CosmicMagenta = Color(0xFFD946EF)
private val CosmicViolet = Color(0xFF8B5CF6)
private val CosmicBlue = Color(0xFF2979FF)
private val CosmicCyan = Color(0xFF00E5FF)
private val CosmicSilver = Color(0xFFEAF2FF)

/**
 * AGSL shader (API 33+ high/mid devices) rendering cosmic spiral nebula accretion,
 * particle wave plasma lensing around the dynamic black hole focal origin, and
 * full-screen radial hyper-speed warp tunnel streaks.
 */
private const val BLACK_HOLE_COSMIC_AGSL = """
    uniform float2 uResolution;
    uniform float2 uFocalPx;
    uniform float uTime;
    uniform float uSingularity;
    uniform float uWarp;

    half4 main(float2 fragCoord) {
        float minDim = max(min(uResolution.x, uResolution.y), 1.0);
        float2 uv = (fragCoord - uFocalPx) / minDim;
        float dist = length(uv);
        float angle = atan(uv.y, uv.x);

        // Swirling galactic spiral accretion field
        float swirl = angle + (1.85 * uSingularity) / (dist + 0.11) - uTime * 2.8;
        float armA = pow(0.5 + 0.5 * sin(swirl * 3.0 + dist * 10.5 - uTime * 4.0), 1.6);
        float armB = pow(0.5 + 0.5 * cos(swirl * 5.0 - dist * 7.0 - uTime * 2.6), 2.0);
        float diskBand = exp(-abs(dist - (0.21 + 0.05 * sin(uTime * 1.6))) * 8.2) * uSingularity;
        float outerHalo = exp(-abs(dist - 0.36) * 5.5) * uSingularity * 0.65;

        float3 blueCol = float3(0.16, 0.48, 1.0);
        float3 violetCol = float3(0.56, 0.34, 0.96);
        float3 magentaCol = float3(0.86, 0.28, 0.94);
        float3 cyanCol = float3(0.0, 0.90, 1.0);

        float3 diskCol = mix(blueCol, violetCol, armA);
        diskCol = mix(diskCol, magentaCol, armB * 0.55);

        float3 color = diskCol * (diskBand * 0.62 + outerHalo * 0.42);
        color += cyanCol * exp(-dist * 4.8) * uSingularity * 0.30;

        // Radial hyper-speed warp tunnel streaks
        float streakNoise = pow(0.5 + 0.5 * sin(angle * 22.0 + sin(angle * 7.0) * 1.4 - uTime * 9.0), 4.0);
        float tunnelMask = smoothstep(0.06, 0.55, dist);
        float3 warpCol = mix(blueCol, magentaCol, 0.5 + 0.5 * sin(angle * 4.0 + uTime));
        warpCol = mix(warpCol, cyanCol, streakNoise * 0.72);
        color += warpCol * streakNoise * tunnelMask * uWarp * 0.95;

        // Crisp dark event horizon singularity core
        float coreMask = smoothstep(0.045, 0.145 + uWarp * 0.18, dist);
        color *= mix(1.0, coreMask, clamp(uSingularity * 0.92, 0.0, 0.92));

        float alpha = clamp((diskBand * 0.78 + outerHalo * 0.45) + uWarp * 0.72, 0.0, 0.88);
        return half4(color, alpha);
    }
"""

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
            particleCount = 12,
            useShaderBackdrop = false,
            useSimplifiedFallback = true
        )
        constrained -> XSpacePerformanceProfile(
            particleCount = 18,
            useShaderBackdrop = false,
            useSimplifiedFallback = false
        )
        else -> XSpacePerformanceProfile(
            particleCount = 48,
            useShaderBackdrop = sdkInt >= Build.VERSION_CODES.TIRAMISU,
            useSimplifiedFallback = false
        )
    }
}

private data class CosmicParticleSeed(
    val baseAngleRad: Float,
    val initialRadiusFraction: Float,
    val angularVelocity: Float,
    val radiusDp: Float,
    val colorIndex: Int,
    val trailArcRad: Float
)

private data class StardustSeed(
    val normX: Float,
    val normY: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val twinkleSpeed: Float,
    val colorIndex: Int
)

private data class WarpBeamSeed(
    val angleRad: Float,
    val startFraction: Float,
    val lengthFraction: Float,
    val widthDp: Float,
    val speedFactor: Float,
    val colorIndex: Int
)

private fun buildParticlePool(count: Int): Array<CosmicParticleSeed> {
    var seed = 133742
    return Array(count) { idx ->
        seed = seed * 1103515245 + 12345
        val r1 = ((seed ushr 16) and 0x7FFF) / 32767f
        seed = seed * 1103515245 + 12345
        val r2 = ((seed ushr 16) and 0x7FFF) / 32767f
        seed = seed * 1103515245 + 12345
        val r3 = ((seed ushr 16) and 0x7FFF) / 32767f
        CosmicParticleSeed(
            baseAngleRad = (idx.toFloat() / count.toFloat()) * (2f * PI.toFloat()) + r1 * 0.35f,
            initialRadiusFraction = 0.22f + r2 * 0.72f,
            angularVelocity = 1.8f + r3 * 3.1f,
            radiusDp = 1.2f + r1 * 2.2f,
            colorIndex = idx % 4,
            trailArcRad = 0.10f + r2 * 0.18f
        )
    }
}

private fun buildStardustPool(count: Int): Array<StardustSeed> {
    var seed = 779113
    return Array(count) { idx ->
        seed = seed * 1664525 + 1013904223
        val rx = ((seed ushr 16) and 0x7FFF) / 32767f
        seed = seed * 1664525 + 1013904223
        val ry = ((seed ushr 16) and 0x7FFF) / 32767f
        seed = seed * 1664525 + 1013904223
        val rSize = ((seed ushr 16) and 0x7FFF) / 32767f
        StardustSeed(
            normX = rx,
            normY = ry,
            radiusDp = 0.65f + rSize * 1.55f,
            baseAlpha = 0.25f + rSize * 0.55f,
            twinkleSpeed = 2.0f + (idx % 7) * 0.7f,
            colorIndex = idx % 4
        )
    }
}

private fun buildWarpBeamPool(count: Int): Array<WarpBeamSeed> {
    var seed = 49127
    return Array(count) { idx ->
        seed = seed * 1103515245 + 12345
        val r1 = ((seed ushr 16) and 0x7FFF) / 32767f
        seed = seed * 1103515245 + 12345
        val r2 = ((seed ushr 16) and 0x7FFF) / 32767f
        WarpBeamSeed(
            angleRad = (idx.toFloat() / count.toFloat()) * (2f * PI.toFloat()) + (r1 - 0.5f) * 0.08f,
            startFraction = 0.06f + r1 * 0.28f,
            lengthFraction = 0.26f + r2 * 0.52f,
            widthDp = 1.4f + r2 * 3.0f,
            speedFactor = 0.85f + r1 * 0.65f,
            colorIndex = idx % 4
        )
    }
}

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

    val profile = remember(settings.lowRamOverlayMode, settings.openingAnimation) {
        resolveXSpacePerformanceProfile(context, settings)
    }
    val particles = remember(profile.particleCount) {
        buildParticlePool(profile.particleCount)
    }
    val stardust = remember(profile.particleCount) {
        buildStardustPool((profile.particleCount * 2).coerceIn(24, 96))
    }
    val warpBeams = remember(profile.particleCount) {
        buildWarpBeamPool((profile.particleCount + 12).coerceIn(24, 60))
    }
    val spiralArmPaths = remember { Array(10) { Path() } }
    val waveRingPath = remember { Path() }

    val runtimeShader = remember(profile.useShaderBackdrop) {
        if (profile.useShaderBackdrop && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(BLACK_HOLE_COSMIC_AGSL) }.getOrNull()
        } else {
            null
        }
    }

    val audioEngine = remember(context) { XSpaceIntroAudioEngine(context) }

    var savedProgress by rememberSaveable { mutableFloatStateOf(0f) }
    val introProgress = remember { Animatable(savedProgress.coerceIn(0f, 1f)) }
    var transitionDispatched by rememberSaveable { mutableStateOf(false) }
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var localMuted by rememberSaveable { mutableStateOf(!settings.xSpaceIntroSoundEnabled) }
    var controlsVisible by remember { mutableStateOf(false) }

    // Measured root-space geometry so the Black Hole spawns at the exact 'X' in "TURBO X"
    var rootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var rootSizePx by remember { mutableStateOf(Size.Zero) }
    var logoColumnCenterLocal by remember { mutableStateOf(Offset.Unspecified) }
    var xSingularityOriginLocal by remember { mutableStateOf(Offset.Unspecified) }
    var brandTextPosInRoot by remember { mutableStateOf(Offset.Unspecified) }
    var xGlyphLocalCenter by remember { mutableStateOf(Offset.Unspecified) }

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
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (!profile.useSimplifiedFallback && !transitionDispatched) {
            audioEngine.start(
                scope = scope,
                initialMuted = localMuted,
                startProgress = introProgress.value
            )
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioEngine.release()
        }
    }

    LaunchedEffect(Unit) {
        controlsVisible = true
    }

    LaunchedEffect(isLifecycleResumed, profile.useSimplifiedFallback, transitionDispatched) {
        if (!isLifecycleResumed || transitionDispatched) return@LaunchedEffect
        val totalMs = if (profile.useSimplifiedFallback) 340 else XSpaceIntroAudioEngine.DURATION_MS
        val remainingFraction = (1f - introProgress.value).coerceIn(0f, 1f)
        val remainingMs = (totalMs * remainingFraction).toInt().coerceAtLeast(16)
        introProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing)
        )
        savedProgress = 1f
        completeIntro()
    }

    val p = introProgress.value
    savedProgress = p

    // Choreography phases aligned with 3.35s X Space audio & existing phase labels
    val logoFadeIn = easeOutCubic(((p - 0.01f) / 0.18f).coerceIn(0f, 1f))
    val logoScaleInitial = 0.72f + 0.28f * easeOutCubic(((p - 0.01f) / 0.22f).coerceIn(0f, 1f))
    val sweepProgress = ((p - 0.08f) / 0.20f).coerceIn(0f, 1f)

    // Black hole ignites at 'X' around p=0.22, blossoms into accretion vortex, then pulls Turbo X inside
    val xSparkStrength = easeOutCubic(((p - 0.20f) / 0.10f).coerceIn(0f, 1f))
    val singularityStrength = easeInOutCubic(((p - 0.24f) / 0.26f).coerceIn(0f, 1f))
    val focusCenterGlide = easeInOutCubic(((p - 0.28f) / 0.34f).coerceIn(0f, 1f))
    val suctionProgress = easeInCubic(((p - 0.56f) / 0.30f).coerceIn(0f, 1f))
    val warpProgress = easeOutCubic(((p - 0.84f) / 0.16f).coerceIn(0f, 1f))

    // Capture exact resting 'X' coordinates before suction pull translates the logo column
    if (suctionProgress < 0.01f &&
        brandTextPosInRoot != Offset.Unspecified &&
        xGlyphLocalCenter != Offset.Unspecified
    ) {
        val computedLocal = (brandTextPosInRoot - rootOriginInRoot) + xGlyphLocalCenter
        if (xSingularityOriginLocal == Offset.Unspecified ||
            (computedLocal - xSingularityOriginLocal).getDistance() > 1f
        ) {
            xSingularityOriginLocal = computedLocal
        }
    }

    val screenCenter = Offset(
        x = rootSizePx.width * 0.5f,
        y = rootSizePx.height * 0.48f
    )
    val startFocal = if (xSingularityOriginLocal != Offset.Unspecified) {
        xSingularityOriginLocal
    } else {
        Offset(rootSizePx.width * 0.56f, rootSizePx.height * 0.52f)
    }
    val bhFocal = Offset(
        x = lerp(startFocal.x, screenCenter.x, focusCenterGlide),
        y = lerp(startFocal.y, screenCenter.y, focusCenterGlide)
    )

    // Gravitational suction motion pulling TURBO X straight into the Black Hole eye
    val logoOriginCenter = if (logoColumnCenterLocal != Offset.Unspecified) logoColumnCenterLocal else screenCenter
    val pullDelta = if (rootSizePx.width > 0f && suctionProgress > 0f) {
        (bhFocal - logoOriginCenter) * (suctionProgress * 0.96f)
    } else {
        Offset.Zero
    }
    val logoScale = (logoScaleInitial * (1f - 0.94f * suctionProgress)).coerceAtLeast(0.03f)
    val logoScaleX = logoScale * (1f + 0.32f * sin(suctionProgress * PI.toFloat()))
    val logoScaleY = logoScale * (1f - 0.30f * suctionProgress)
    val logoRotation = 155f * suctionProgress.pow(1.65f)
    val logoAlpha = (logoFadeIn * (1f - easeInCubic(((p - 0.68f) / 0.17f).coerceIn(0f, 1f)))).coerceIn(0f, 1f)

    // Controlled luminous warp burst peak as tunnel opens into X Space (0.85 -> 1.00)
    val burstPhase = ((p - 0.85f) / 0.15f).coerceIn(0f, 1f)
    val burstAlpha = if (burstPhase <= 0.45f) {
        (burstPhase / 0.45f) * 0.52f
    } else {
        ((1f - burstPhase) / 0.55f) * 0.52f
    }.coerceIn(0f, 0.52f)

    val statusText = when {
        p < 0.28f -> stringResource(R.string.xspace_intro_phase_cosmic)
        p < 0.66f -> stringResource(R.string.xspace_intro_phase_horizon)
        p < 0.87f -> stringResource(R.string.xspace_intro_phase_vortex)
        else -> stringResource(R.string.xspace_intro_phase_warp)
    }

    BoxWithConstraints(
        modifier = modifier
            .testTag("xspace_black_hole_intro_root")
            .fillMaxSize()
            .background(Color.Black)
            .onGloballyPositioned { coords ->
                rootOriginInRoot = coords.positionInRoot()
                rootSizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            // Absorb stray background taps cleanly without merging child button semantics
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        val isCompactWidth = maxWidth < 380.dp
        val isLandscape = maxWidth > maxHeight
        val baseLogoSize = if (isLandscape) {
            (maxHeight * 0.34f).coerceIn(88.dp, 138.dp)
        } else {
            (maxWidth * 0.32f).coerceIn(104.dp, 148.dp)
        }

        // Layer 1: Full-screen Deep Space Stardust, Cyan-Violet Particle Wave Halo,
        // Purple-Blue Spiral Accretion Vortex, Black Hole Core, & Hyper-Speed Warp Tunnel
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.48f
            val minDim = minOf(w, h)
            val diagonal = sqrt(w * w + h * h)

            val focalX = if (bhFocal.x > 0f) bhFocal.x else cx
            val focalY = if (bhFocal.y > 0f) bhFocal.y else cy

            // Deep cosmic dark nebula backdrop
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CosmicNebulaNavy,
                        CosmicDeepSpace,
                        Color.Black
                    ),
                    center = Offset(cx, cy),
                    radius = diagonal * 0.72f
                )
            )

            // Ambient drifting indigo & magenta nebula glow centered on the singularity
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CosmicViolet.copy(alpha = 0.14f + 0.16f * singularityStrength),
                        CosmicBlue.copy(alpha = 0.11f + 0.12f * singularityStrength),
                        CosmicMagenta.copy(alpha = 0.05f + 0.08f * singularityStrength),
                        Color.Transparent
                    ),
                    center = Offset(focalX, focalY),
                    radius = minDim * (0.52f + 0.24f * singularityStrength)
                ),
                radius = minDim * (0.52f + 0.24f * singularityStrength),
                center = Offset(focalX, focalY)
            )

            // Optional API 33+ AGSL GPU shader backdrop
            if (runtimeShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching {
                    runtimeShader.setFloatUniform("uResolution", w, h)
                    runtimeShader.setFloatUniform("uFocalPx", focalX, focalY)
                    runtimeShader.setFloatUniform("uTime", p * 3.35f)
                    runtimeShader.setFloatUniform("uSingularity", singularityStrength)
                    runtimeShader.setFloatUniform("uWarp", warpProgress)
                    drawRect(brush = ShaderBrush(runtimeShader))
                }
            }

            // Full-screen cosmic stardust field pulled gradually into the black hole
            val starPull = easeInCubic(((p - 0.34f) / 0.56f).coerceIn(0f, 1f))
            for (i in stardust.indices) {
                val star = stardust[i]
                val rawX = star.normX * w
                val rawY = star.normY * h
                val dx = rawX - focalX
                val dy = rawY - focalY
                val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val baseAngle = kotlin.math.atan2(dy, dx)
                val pulledDist = dist * (1f - 0.85f * starPull) + diagonal * 0.35f * warpProgress * (dist / diagonal)
                val pulledAngle = baseAngle + starPull * (1.2f + (1f - dist / diagonal) * 2.1f)
                val sx = focalX + cos(pulledAngle) * pulledDist
                val sy = focalY + sin(pulledAngle) * pulledDist
                val twinkle = 0.65f + 0.35f * sin(p * star.twinkleSpeed * PI.toFloat() * 2f)
                val starColor = when (star.colorIndex) {
                    0 -> CosmicSilver
                    1 -> CosmicCyan
                    2 -> CosmicBlue
                    else -> CosmicViolet
                }
                drawCircle(
                    color = starColor.copy(alpha = (star.baseAlpha * twinkle * (1f - warpProgress * 0.5f)).coerceIn(0f, 0.9f)),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }

            // Spark at exact 'X' location before full vortex expands
            if (xSparkStrength > 0.01f && singularityStrength < 0.85f) {
                val sparkFade = (1f - singularityStrength * 0.9f).coerceIn(0f, 1f)
                val sparkRadius = minDim * (0.045f + 0.085f * xSparkStrength)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f * xSparkStrength * sparkFade),
                            CosmicCyan.copy(alpha = 0.70f * xSparkStrength * sparkFade),
                            CosmicMagenta.copy(alpha = 0.35f * xSparkStrength * sparkFade),
                            Color.Transparent
                        ),
                        center = Offset(focalX, focalY),
                        radius = sparkRadius
                    ),
                    radius = sparkRadius,
                    center = Offset(focalX, focalY)
                )
            }

            // Spiraling cosmic accretion particles & glowing suction trails
            val spiralPull = easeInCubic(((p - 0.24f) / 0.64f).coerceIn(0f, 1f))
            val warpStretch = warpProgress * 1.45f
            for (i in particles.indices) {
                val pt = particles[i]
                val pColor = when (pt.colorIndex) {
                    0 -> CosmicCyan
                    1 -> CosmicBlue
                    2 -> CosmicViolet
                    else -> CosmicMagenta
                }
                val radial = minDim * pt.initialRadiusFraction * (1f - 0.90f * spiralPull) +
                    diagonal * 0.42f * warpStretch * pt.initialRadiusFraction
                val angle = pt.baseAngleRad + p * pt.angularVelocity * (1f + 2.8f * spiralPull)
                val px = focalX + cos(angle) * radial
                val py = focalY + sin(angle) * radial * (0.95f - 0.08f * singularityStrength)
                val particleAlpha = (0.38f + 0.56f * (1f - warpProgress * 0.65f)).coerceIn(0f, 0.95f)

                if (spiralPull > 0.06f || warpProgress > 0.04f) {
                    val prevAngle = angle - pt.trailArcRad * (0.7f + spiralPull * 1.8f)
                    val prevRadius = if (warpProgress > 0.04f) {
                        (radial * 0.72f).coerceAtLeast(4f)
                    } else {
                        radial * 1.10f
                    }
                    val tx = focalX + cos(prevAngle) * prevRadius
                    val ty = focalY + sin(prevAngle) * prevRadius * (0.95f - 0.08f * singularityStrength)
                    drawLine(
                        color = pColor.copy(alpha = particleAlpha * 0.70f),
                        start = Offset(tx, ty),
                        end = Offset(px, py),
                        strokeWidth = pt.radiusDp.dp.toPx() * 0.95f,
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(
                    color = pColor.copy(alpha = particleAlpha),
                    radius = pt.radiusDp.dp.toPx(),
                    center = Offset(px, py)
                )
            }

            // Particle-wave halo ring + spiral accretion vortex + pitch-black singularity core
            if (singularityStrength > 0.01f) {
                val baseDiskRadius = minDim * (0.20f + 0.11f * singularityStrength) * (1f - 0.12f * suctionProgress) +
                    diagonal * 0.64f * warpProgress
                val ringTiltY = 0.76f + 0.24f * warpProgress

                // Undulating dotted/wave outer plasma halo
                val waveSegments = 64
                waveRingPath.reset()
                for (s in 0..waveSegments) {
                    val theta = (s.toFloat() / waveSegments.toFloat()) * (2f * PI.toFloat())
                    val ripple = 1f +
                        0.085f * sin(theta * 5f - p * 18f) +
                        0.055f * cos(theta * 9f + p * 24f)
                    val rWave = baseDiskRadius * 1.48f * ripple
                    val wx = focalX + cos(theta) * rWave
                    val wy = focalY + sin(theta) * rWave * ringTiltY
                    if (s == 0) waveRingPath.moveTo(wx, wy) else waveRingPath.lineTo(wx, wy)
                    if (s < waveSegments && s % 2 == 0) {
                        drawCircle(
                            color = (if (s % 4 == 0) CosmicCyan else CosmicViolet).copy(
                                alpha = (0.58f * singularityStrength * (1f - warpProgress * 0.8f)).coerceIn(0f, 1f)
                            ),
                            radius = 1.6.dp.toPx(),
                            center = Offset(wx, wy)
                        )
                    }
                }
                waveRingPath.close()
                drawPath(
                    path = waveRingPath,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            CosmicBlue.copy(alpha = 0.35f * singularityStrength),
                            CosmicCyan.copy(alpha = 0.65f * singularityStrength),
                            CosmicViolet.copy(alpha = 0.60f * singularityStrength),
                            CosmicMagenta.copy(alpha = 0.45f * singularityStrength),
                            CosmicBlue.copy(alpha = 0.35f * singularityStrength)
                        ),
                        center = Offset(focalX, focalY)
                    ),
                    style = Stroke(width = 2.6.dp.toPx())
                )

                // Logarithmic spiral accretion arms swirling into the black hole eye
                val armCount = spiralArmPaths.size
                val armSteps = 18
                for (arm in 0 until armCount) {
                    val path = spiralArmPaths[arm]
                    path.reset()
                    val armOffsetAngle = (arm.toFloat() / armCount.toFloat()) * (2f * PI.toFloat()) - p * 11.5f
                    for (step in 0..armSteps) {
                        val frac = step.toFloat() / armSteps.toFloat()
                        val rArm = baseDiskRadius * (0.40f + 1.45f * (1f - frac))
                        val thetaArm = armOffsetAngle + frac * 2.35f
                        val ax = focalX + cos(thetaArm) * rArm
                        val ay = focalY + sin(thetaArm) * rArm * ringTiltY
                        if (step == 0) path.moveTo(ax, ay) else path.lineTo(ax, ay)
                    }
                    val armColor = when (arm % 3) {
                        0 -> CosmicMagenta
                        1 -> CosmicCyan
                        else -> CosmicViolet
                    }
                    drawPath(
                        path = path,
                        color = armColor.copy(
                            alpha = (0.42f * singularityStrength * (1f - warpProgress * 0.85f)).coerceIn(0f, 0.65f)
                        ),
                        style = Stroke(
                            width = (3.4f - (arm % 2) * 1.1f).dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }

                // Glowing tilted inner cyan-violet photon ring
                rotate(degrees = -p * 740f, pivot = Offset(focalX, focalY)) {
                    drawOval(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                CosmicViolet.copy(alpha = 0.16f),
                                CosmicCyan.copy(alpha = 0.88f * singularityStrength),
                                Color.White.copy(alpha = 0.72f * singularityStrength),
                                CosmicMagenta.copy(alpha = 0.64f * singularityStrength),
                                CosmicBlue.copy(alpha = 0.48f * singularityStrength),
                                CosmicViolet.copy(alpha = 0.16f)
                            ),
                            center = Offset(focalX, focalY)
                        ),
                        topLeft = Offset(focalX - baseDiskRadius * 0.92f, focalY - baseDiskRadius * 0.92f * ringTiltY),
                        size = Size(baseDiskRadius * 1.84f, baseDiskRadius * 1.84f * ringTiltY),
                        style = Stroke(width = 4.8.dp.toPx())
                    )
                }

                // Event horizon core expanding during final warp transition
                val coreRadius = (minDim * 0.115f * singularityStrength * (1f + 0.34f * suctionProgress)) +
                    (diagonal * 0.64f * warpProgress.pow(1.45f))

                // Soft horizon rim glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black,
                            Color.Black,
                            CosmicBlue.copy(alpha = 0.76f * singularityStrength),
                            CosmicMagenta.copy(alpha = 0.42f * singularityStrength),
                            Color.Transparent
                        ),
                        center = Offset(focalX, focalY),
                        radius = (coreRadius * 1.62f).coerceAtLeast(1f)
                    ),
                    radius = (coreRadius * 1.62f).coerceAtLeast(1f),
                    center = Offset(focalX, focalY)
                )

                // Pure black singularity void
                drawCircle(
                    color = Color.Black,
                    radius = coreRadius.coerceAtLeast(1f),
                    center = Offset(focalX, focalY)
                )

                // Crisp cyan photon horizon ring
                drawCircle(
                    color = CosmicCyan.copy(alpha = (0.82f * singularityStrength * (1f - warpProgress * 0.78f)).coerceIn(0f, 1f)),
                    radius = coreRadius.coerceAtLeast(1f),
                    center = Offset(focalX, focalY),
                    style = Stroke(width = 2.4.dp.toPx())
                )
            }

            // Full-screen hyper-speed cosmic warp tunnel streaks
            if (warpProgress > 0.01f) {
                for (i in warpBeams.indices) {
                    val beam = warpBeams[i]
                    val beamColor = when (beam.colorIndex) {
                        0 -> CosmicCyan
                        1 -> CosmicMagenta
                        2 -> CosmicBlue
                        else -> Color.White
                    }
                    val travel = ((warpProgress * beam.speedFactor) % 1.0f)
                    val innerR = diagonal * (beam.startFraction * 0.25f + travel * 0.38f)
                    val outerR = innerR + diagonal * beam.lengthFraction * (0.35f + warpProgress * 0.85f)
                    val startPt = Offset(
                        x = focalX + cos(beam.angleRad) * innerR,
                        y = focalY + sin(beam.angleRad) * innerR
                    )
                    val endPt = Offset(
                        x = focalX + cos(beam.angleRad) * outerR,
                        y = focalY + sin(beam.angleRad) * outerR
                    )
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                beamColor.copy(alpha = (0.78f * warpProgress).coerceIn(0f, 0.88f)),
                                Color.White.copy(alpha = (0.55f * warpProgress).coerceIn(0f, 0.65f))
                            ),
                            start = startPt,
                            end = endPt
                        ),
                        start = startPt,
                        end = endPt,
                        strokeWidth = beam.widthDp.dp.toPx() * (0.7f + 0.8f * warpProgress),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Controlled luminous portal flash peak as X Space opens
            if (burstAlpha > 0.005f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = burstAlpha * 0.85f),
                            CosmicCyan.copy(alpha = burstAlpha),
                            CosmicMagenta.copy(alpha = burstAlpha * 0.58f),
                            CosmicBlue.copy(alpha = burstAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(focalX, focalY),
                        radius = diagonal * (0.30f + 0.60f * warpProgress)
                    ),
                    radius = diagonal * (0.30f + 0.60f * warpProgress),
                    center = Offset(focalX, focalY)
                )
            }
        }

        // Layer 2: Centered "TURBO X" Logo + Metallic Sweep + Suction Pull into 'X' Singularity
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(bottom = if (isLandscape) 12.dp else 28.dp)
                    .onGloballyPositioned { coords ->
                        if (suctionProgress < 0.01f) {
                            val pos = coords.positionInRoot() - rootOriginInRoot
                            logoColumnCenterLocal = Offset(
                                x = pos.x + coords.size.width * 0.5f,
                                y = pos.y + coords.size.height * 0.5f
                            )
                        }
                    }
                    .graphicsLayer {
                        alpha = logoAlpha
                        translationX = pullDelta.x
                        translationY = pullDelta.y
                        scaleX = logoScaleX
                        scaleY = logoScaleY
                        rotationZ = logoRotation
                    }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(baseLogoSize * 1.42f)
                ) {
                    // Neon cyan/magenta emblem aura
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension * 0.48f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    CosmicCyan.copy(alpha = 0.44f * logoFadeIn),
                                    CosmicMagenta.copy(alpha = 0.24f * logoFadeIn),
                                    Color.Transparent
                                )
                            ),
                            radius = r
                        )
                    }

                    TurboXLogoMark(
                        accentColor = CosmicCyan,
                        modifier = Modifier.size(baseLogoSize)
                    )

                    // Diagonal metallic light sweep across the emblem
                    if (sweepProgress in 0.01f..0.99f) {
                        Canvas(
                            modifier = Modifier
                                .size(baseLogoSize)
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            val w = size.width
                            val h = size.height
                            val bandX = -w * 0.5f + w * 2.0f * sweepProgress
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        CosmicSilver.copy(alpha = 0.62f),
                                        CosmicCyan.copy(alpha = 0.78f),
                                        Color.Transparent
                                    ),
                                    start = Offset(bandX - w * 0.22f, 0f),
                                    end = Offset(bandX + w * 0.22f, h)
                                ),
                                start = Offset(bandX - w * 0.28f, h * 0.95f),
                                end = Offset(bandX + w * 0.28f, h * 0.05f),
                                strokeWidth = w * 0.24f
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 10.dp))

                val brandText = stringResource(R.string.xspace_intro_brand)
                Text(
                    text = brandText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompactWidth || isLandscape) 24.sp else 32.sp,
                        letterSpacing = 6.sp
                    ),
                    color = CosmicSilver,
                    onTextLayout = { layout ->
                        if (suctionProgress < 0.01f && brandText.isNotEmpty()) {
                            xGlyphLocalCenter = layout.getBoundingBox(brandText.lastIndex).center
                        }
                    },
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            if (suctionProgress < 0.01f) {
                                brandTextPosInRoot = coords.positionInRoot()
                            }
                        }
                        .alpha((logoAlpha * (1f - warpProgress)).coerceIn(0f, 1f))
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.xspace_intro_subtitle),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 3.4.sp
                    ),
                    color = CosmicCyan,
                    modifier = Modifier.alpha((logoAlpha * 0.92f * (1f - warpProgress)).coerceIn(0f, 1f))
                )
            }
        }

        // Layer 3: Safe-area Top Controls (Mute / Skip Intro) & Bottom Phase Indicator
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(240)),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val muteDesc = stringResource(
                        if (localMuted) R.string.xspace_intro_unmute_cd else R.string.xspace_intro_mute_cd
                    )
                    Box(
                        modifier = Modifier
                            .testTag("xspace_intro_mute_btn")
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xA60B1224))
                            .border(1.dp, CosmicBlue.copy(alpha = 0.65f), CircleShape)
                            .clickable {
                                val nextMuted = !localMuted
                                localMuted = nextMuted
                                audioEngine.setMuted(nextMuted, scope, introProgress.value)
                                onToggleMute(!nextMuted)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (localMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = muteDesc,
                            tint = if (localMuted) TextMuted else CosmicCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    val skipShape = CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp, topEnd = 3.dp, bottomStart = 3.dp)
                    Row(
                        modifier = Modifier
                            .testTag("xspace_intro_skip_btn")
                            .minimumInteractiveComponentSize()
                            .clip(skipShape)
                            .background(Color(0xB80B1224))
                            .border(1.dp, CosmicViolet.copy(alpha = 0.72f), skipShape)
                            .clickable(enabled = !transitionDispatched) { completeIntro() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.xspace_intro_skip),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = CosmicSilver
                        )
                        Icon(
                            imageVector = Icons.Rounded.DoubleArrow,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = if (isLandscape) 6.dp else 14.dp)
                    .alpha((1f - warpProgress * 0.9f).coerceIn(0f, 1f))
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(if (isCompactWidth) 140.dp else 180.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0x402979FF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(p.coerceIn(0.03f, 1f))
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(CosmicBlue, CosmicMagenta, CosmicCyan)
                                )
                            )
                    )
                }
            }
        }
    }
}

private fun lerp(start: Float, end: Float, fraction: Float): Float {
    return start + (end - start) * fraction.coerceIn(0f, 1f)
}

private fun easeOutCubic(x: Float): Float {
    val inv = 1f - x.coerceIn(0f, 1f)
    return 1f - inv * inv * inv
}

private fun easeInCubic(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * c
}

private fun easeInOutCubic(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return if (c < 0.5f) 4f * c * c * c else 1f - (-2f * c + 2f).let { it * it * it } / 2f
}
