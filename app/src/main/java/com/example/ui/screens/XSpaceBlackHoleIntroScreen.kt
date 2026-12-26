package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ads.isRobolectricEnvironment
import com.example.data.GameTurboSettings
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

private val mediaReleaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

private fun releaseMediaPlayerAsync(player: MediaPlayer?, surface: Surface?) {
    if (player == null && surface == null) return
    mediaReleaseScope.launch {
        if (player != null) {
            runCatching {
                if (player.isPlaying) player.stop()
            }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
        runCatching { surface?.release() }
    }
}

private class TextureViewRefHolder {
    var view: TextureView? = null
    var lastVideoWidth: Int = 0
    var lastVideoHeight: Int = 0
    var lastViewWidth: Int = 0
    var lastViewHeight: Int = 0
}

private val GlassObsidian = Color(0xFF040509)
private val GlassCrimsonGlow = Color(0xFFFF1744)

internal const val FLAGSHIP_INTRO_DURATION_MS = 1500
internal const val FLAGSHIP_INTRO_LITE_DURATION_MS = 340
private const val VIDEO_FADE_IN_MS = 220
private const val VIDEO_OUTRO_DISSOLVE_WINDOW_MS = 720L
private const val VIDEO_SKIP_DISSOLVE_MS = 260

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
 * Computes a CENTER_CROP matrix so the 16:9 intro video fills any landscape or
 * mid-rotation viewport edge-to-edge without black letterbox bars or distortion.
 */
private fun applyCenterCropTransform(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int
) {
    val viewWidth = textureView.width.toFloat()
    val viewHeight = textureView.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val viewAspect = viewWidth / viewHeight

    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = videoAspect / viewAspect
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewAspect / videoAspect
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth * 0.5f, viewHeight * 0.5f)
    textureView.setTransform(matrix)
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
    val haptics = LocalHapticFeedback.current
    val currentOnFinished by rememberUpdatedState(onFinished)

    val useFallbackMode = remember { isRobolectricEnvironment() }

    var localMuted by rememberSaveable { mutableStateOf(!settings.xSpaceIntroSoundEnabled) }
    var transitionDispatched by rememberSaveable { mutableStateOf(false) }
    var isExiting by remember { mutableStateOf(false) }
    var savedPositionMs by rememberSaveable { mutableIntStateOf(0) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var mediaErrorOccurred by remember { mutableStateOf(false) }
    var isPrepared by remember { mutableStateOf(false) }
    var firstFrameRendered by remember { mutableStateOf(false) }
    var videoWidth by remember { mutableIntStateOf(1280) }
    var videoHeight by remember { mutableIntStateOf(720) }

    val videoAlpha = remember { Animatable(0f) }
    val exitOverlayAlpha = remember { Animatable(0f) }
    val videoZoomScale = remember { Animatable(1f) }

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    val textureViewHolder = remember { TextureViewRefHolder() }
    val playerGeneration = remember { AtomicInteger(0) }

    fun releasePlayerSafely() {
        playerGeneration.incrementAndGet()
        val player = mediaPlayerRef
        mediaPlayerRef = null
        val surface = surfaceRef
        surfaceRef = null
        isPrepared = false
        releaseMediaPlayerAsync(player, surface)
    }

    fun applyVolume(volume: Float) {
        val player = mediaPlayerRef ?: return
        val v = if (localMuted) 0f else volume.coerceIn(0f, 1f)
        runCatching { player.setVolume(v, v) }
    }

    fun triggerSmoothExit(durationMs: Int) {
        if (transitionDispatched || isExiting) return
        isExiting = true
        scope.launch {
            runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
            val startVol = if (localMuted) 0f else 1f
            launch {
                exitOverlayAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                )
            }
            launch {
                videoZoomScale.animateTo(
                    targetValue = 1.06f,
                    animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                )
            }
            if (startVol > 0f && mediaPlayerRef != null) {
                val steps = 8
                val stepDelay = (durationMs / steps).coerceAtLeast(16).toLong()
                for (i in 1..steps) {
                    applyVolume(1f - (i.toFloat() / steps.toFloat()))
                    delay(stepDelay)
                }
            } else {
                delay(durationMs.toLong())
            }
            if (!transitionDispatched) {
                transitionDispatched = true
                releasePlayerSafely()
                currentOnFinished()
            }
        }
    }

    BackHandler(enabled = !transitionDispatched) {
        triggerSmoothExit(VIDEO_SKIP_DISSOLVE_MS)
    }

    // Sync external mute setting changes live.
    LaunchedEffect(settings.xSpaceIntroSoundEnabled) {
        val nextMuted = !settings.xSpaceIntroSoundEnabled
        localMuted = nextMuted
        val player = mediaPlayerRef
        if (player != null && isPrepared) {
            runCatching {
                val v = if (nextMuted) 0f else 1f
                player.setVolume(v, v)
            }
        }
    }

    // Fallback when running under Robolectric or if MediaPlayer encounters a codec error.
    LaunchedEffect(useFallbackMode, mediaErrorOccurred, transitionDispatched) {
        if ((!useFallbackMode && !mediaErrorOccurred) || transitionDispatched) return@LaunchedEffect
        delay(FLAGSHIP_INTRO_LITE_DURATION_MS.toLong())
        triggerSmoothExit(VIDEO_SKIP_DISSOLVE_MS)
    }

    // Safety guard so a stalled hardware decoder can never trap the user.
    LaunchedEffect(isPrepared, mediaErrorOccurred, useFallbackMode, transitionDispatched) {
        if (useFallbackMode || mediaErrorOccurred || isPrepared || transitionDispatched) return@LaunchedEffect
        delay(3_500L)
        if (!isPrepared && !transitionDispatched) {
            mediaErrorOccurred = true
        }
    }

    // Reveal the video smoothly as soon as the first frame renders.
    LaunchedEffect(firstFrameRendered, isPrepared) {
        if (isPrepared && firstFrameRendered) {
            videoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = VIDEO_FADE_IN_MS, easing = FastOutSlowInEasing)
            )
        }
    }

    // Poll playback progress for the bottom hairline and start the seamless outro dissolve
    // right as the "Turbo X Game Space" title flash concludes.
    LaunchedEffect(isPrepared, isLifecycleResumed, isExiting, transitionDispatched) {
        if (!isPrepared || !isLifecycleResumed || isExiting || transitionDispatched) return@LaunchedEffect
        while (isActive && !isExiting && !transitionDispatched) {
            val player = mediaPlayerRef ?: break
            val duration = runCatching { player.duration }.getOrDefault(0)
            val position = runCatching { player.currentPosition }.getOrDefault(0)
            if (duration > 0) {
                savedPositionMs = position
                playbackProgress = (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                val remainingMs = (duration - position).toLong()
                if (remainingMs in 0L..VIDEO_OUTRO_DISSOLVE_WINDOW_MS) {
                    val dissolveDuration = remainingMs.toInt().coerceIn(320, VIDEO_OUTRO_DISSOLVE_WINDOW_MS.toInt())
                    triggerSmoothExit(dissolveDuration)
                    break
                }
            }
            delay(40L)
        }
    }

    // Lifecycle pause/resume/release management.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isLifecycleResumed = true
                    val player = mediaPlayerRef
                    if (player != null && isPrepared && !isExiting && !transitionDispatched) {
                        runCatching {
                            if (!player.isPlaying) {
                                player.start()
                            }
                        }
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isLifecycleResumed = false
                    val player = mediaPlayerRef
                    if (player != null && isPrepared) {
                        runCatching {
                            if (player.isPlaying) {
                                savedPositionMs = player.currentPosition
                                player.pause()
                            }
                        }
                    }
                }
                Lifecycle.Event.ON_DESTROY -> {
                    releasePlayerSafely()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            releasePlayerSafely()
        }
    }

    // Re-apply center-crop matrix whenever video dimensions change.
    LaunchedEffect(videoWidth, videoHeight) {
        textureViewHolder.view?.let { tv ->
            textureViewHolder.lastVideoWidth = videoWidth
            textureViewHolder.lastVideoHeight = videoHeight
            textureViewHolder.lastViewWidth = tv.width
            textureViewHolder.lastViewHeight = tv.height
            applyCenterCropTransform(tv, videoWidth, videoHeight)
        }
    }

    fun startVideoOnSurface(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
        if (transitionDispatched || mediaPlayerRef != null || useFallbackMode) return
        val myGen = playerGeneration.incrementAndGet()
        scope.launch {
            // Let the window orientation SurfaceSyncGroup finish cleanly before opening the video decoder.
            withFrameNanos { }
            delay(120L)
            if (transitionDispatched || !isActive || playerGeneration.get() != myGen) return@launch

            val videoUri = Uri.parse("android.resource://${context.packageName}/${R.raw.xspace_intro}")
            val preparedTuple = withContext(Dispatchers.IO) {
                if (playerGeneration.get() != myGen) return@withContext null
                var surface: Surface? = null
                var player: MediaPlayer? = null
                runCatching {
                    surface = Surface(surfaceTexture)
                    player = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                .build()
                        )
                        setDataSource(context, videoUri)
                        setSurface(surface)
                        isLooping = false
                        setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                        val vol = if (localMuted) 0f else 1f
                        setVolume(vol, vol)
                    }
                    player to surface
                }.getOrElse {
                    releaseMediaPlayerAsync(player, surface)
                    null
                }
            }

            if (preparedTuple == null) {
                if (playerGeneration.get() == myGen) {
                    mediaErrorOccurred = true
                }
                return@launch
            }

            val (player, surface) = preparedTuple
            if (transitionDispatched || !isActive || playerGeneration.get() != myGen || textureViewHolder.view == null) {
                releaseMediaPlayerAsync(player, surface)
                return@launch
            }

            surfaceRef = surface
            mediaPlayerRef = player

            runCatching {
                player.setOnVideoSizeChangedListener { _, vw, vh ->
                    if (vw > 0 && vh > 0 && playerGeneration.get() == myGen) {
                        videoWidth = vw
                        videoHeight = vh
                        textureViewHolder.view?.post {
                            textureViewHolder.view?.let { tv ->
                                applyCenterCropTransform(tv, vw, vh)
                            }
                        }
                    }
                }

                player.setOnInfoListener { _, what, _ ->
                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START && playerGeneration.get() == myGen) {
                        firstFrameRendered = true
                    }
                    false
                }

                player.setOnPreparedListener { mp ->
                    if (transitionDispatched || playerGeneration.get() != myGen) {
                        releaseMediaPlayerAsync(mp, null)
                        return@setOnPreparedListener
                    }
                    isPrepared = true
                    if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                        videoWidth = mp.videoWidth
                        videoHeight = mp.videoHeight
                        textureViewHolder.view?.let { tv ->
                            applyCenterCropTransform(tv, mp.videoWidth, mp.videoHeight)
                        }
                    }
                    val v = if (localMuted) 0f else 1f
                    runCatching { mp.setVolume(v, v) }
                    if (savedPositionMs in 1 until (mp.duration - 400).coerceAtLeast(1)) {
                        runCatching { mp.seekTo(savedPositionMs) }
                    }
                    if (isLifecycleResumed) {
                        runCatching { mp.start() }
                    }
                    // Ensure reveal triggers even on decoders that skip MEDIA_INFO_VIDEO_RENDERING_START.
                    scope.launch {
                        delay(120L)
                        if (!firstFrameRendered && playerGeneration.get() == myGen) {
                            firstFrameRendered = true
                        }
                    }
                }

                player.setOnCompletionListener {
                    if (playerGeneration.get() == myGen) {
                        playbackProgress = 1f
                        triggerSmoothExit(380)
                    }
                }

                player.setOnErrorListener { _, _, _ ->
                    if (playerGeneration.get() == myGen) {
                        mediaErrorOccurred = true
                        releasePlayerSafely()
                    }
                    true
                }

                player.prepareAsync()
            }.onFailure {
                mediaErrorOccurred = true
                releasePlayerSafely()
            }
        }
    }

    Box(
        modifier = modifier
            .testTag("xspace_black_hole_intro_root")
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (!useFallbackMode && !mediaErrorOccurred) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = videoAlpha.value
                        scaleX = videoZoomScale.value
                        scaleY = videoZoomScale.value
                    },
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = true
                        textureViewHolder.view = this
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                textureViewHolder.lastViewWidth = width
                                textureViewHolder.lastViewHeight = height
                                applyCenterCropTransform(this@apply, videoWidth, videoHeight)
                                startVideoOnSurface(surfaceTexture, width, height)
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                textureViewHolder.lastViewWidth = width
                                textureViewHolder.lastViewHeight = height
                                applyCenterCropTransform(this@apply, videoWidth, videoHeight)
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                textureViewHolder.view = null
                                releasePlayerSafely()
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                                if (!firstFrameRendered) {
                                    firstFrameRendered = true
                                }
                            }
                        }
                    }
                },
                update = { view ->
                    textureViewHolder.view = view
                    if (textureViewHolder.lastVideoWidth != videoWidth ||
                        textureViewHolder.lastVideoHeight != videoHeight ||
                        textureViewHolder.lastViewWidth != view.width ||
                        textureViewHolder.lastViewHeight != view.height
                    ) {
                        textureViewHolder.lastVideoWidth = videoWidth
                        textureViewHolder.lastVideoHeight = videoHeight
                        textureViewHolder.lastViewWidth = view.width
                        textureViewHolder.lastViewHeight = view.height
                        applyCenterCropTransform(view, videoWidth, videoHeight)
                    }
                }
            )
        }

        // Smooth dissolve veil transitioning seamlessly out of the video into X Space.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = exitOverlayAlpha.value
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0A1424),
                            GlassObsidian,
                            GlassObsidian
                        )
                    )
                )
        )

        // Sleek bottom progress hairline synced directly to video playback.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 48.dp, vertical = 14.dp)
                .fillMaxWidth()
                .height(2.5.dp)
                .graphicsLayer {
                    alpha = (1f - exitOverlayAlpha.value * 1.4f).coerceIn(0f, 1f)
                }
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = playbackProgress.coerceIn(0f, 1f)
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
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .graphicsLayer {
                    alpha = (1f - exitOverlayAlpha.value * 1.8f).coerceIn(0f, 1f)
                },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pillShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .testTag("xspace_intro_mute_btn")
                    .minimumInteractiveComponentSize()
                    .clip(pillShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), pillShape)
                    .clickable(enabled = !isExiting && !transitionDispatched) {
                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                        val nextMuted = !localMuted
                        localMuted = nextMuted
                        applyVolume(1f)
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
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), pillShape)
                    .clickable(enabled = !isExiting && !transitionDispatched) {
                        triggerSmoothExit(VIDEO_SKIP_DISSOLVE_MS)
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
