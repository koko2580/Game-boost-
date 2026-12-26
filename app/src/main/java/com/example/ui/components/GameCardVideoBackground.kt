package com.example.ui.components

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import android.webkit.MimeTypeMap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.data.InstalledAppInfo
import com.example.ui.theme.RajdhaniFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.math.max

private val cardVideoExecutor = Executors.newSingleThreadExecutor { runnable ->
    Thread(runnable, "xspace-card-video").apply { isDaemon = true }
}

private const val CARD_VIDEO_DIR_NAME = "game_card_videos"
const val CARD_VIDEO_ROTATION_AUTO = -1

@Immutable
data class GameCardVideoConfig(
    val path: String,
    val rotationMode: Int = CARD_VIDEO_ROTATION_AUTO
)

@Immutable
data class VideoMetadataInfo(
    val width: Int,
    val height: Int,
    val rotationDeg: Int
)

@Immutable
data class TextureCoverTransform(
    val scaleX: Float,
    val scaleY: Float,
    val rotationDeg: Float,
    val pivotX: Float,
    val pivotY: Float
)

/**
 * Pure JSON codec for persisting per-game custom card background videos in DataStore.
 * Supports both structured objects (`{"path":"...","rotation":-1}`) and legacy plain strings.
 */
object GameCardVideoCodec {
    fun parseAll(rawJson: String): Map<String, GameCardVideoConfig> {
        if (rawJson.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(rawJson)
            val result = LinkedHashMap<String, GameCardVideoConfig>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val pkg = keys.next()
                val value = root.opt(pkg)
                when (value) {
                    is JSONObject -> {
                        val path = value.optString("path", "").trim()
                        if (path.isNotEmpty()) {
                            result[pkg] = GameCardVideoConfig(
                                path = path,
                                rotationMode = normalizeRotationMode(
                                    value.optInt("rotation", CARD_VIDEO_ROTATION_AUTO)
                                )
                            )
                        }
                    }
                    is String -> {
                        val path = value.trim()
                        if (path.isNotEmpty()) {
                            result[pkg] = GameCardVideoConfig(path = path)
                        }
                    }
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun encodeAll(map: Map<String, GameCardVideoConfig>): String {
        if (map.isEmpty()) return ""
        val root = JSONObject()
        map.forEach { (pkg, config) ->
            if (pkg.isNotBlank() && config.path.isNotBlank()) {
                root.put(
                    pkg,
                    JSONObject()
                        .put("path", config.path)
                        .put("rotation", normalizeRotationMode(config.rotationMode))
                )
            }
        }
        return if (root.length() == 0) "" else root.toString()
    }

    fun withVideo(rawJson: String, packageName: String, config: GameCardVideoConfig): String {
        val next = parseAll(rawJson).toMutableMap()
        next[packageName] = config.copy(rotationMode = normalizeRotationMode(config.rotationMode))
        return encodeAll(next)
    }

    fun withRotation(rawJson: String, packageName: String, rotationMode: Int): String {
        val next = parseAll(rawJson).toMutableMap()
        val current = next[packageName] ?: return rawJson
        next[packageName] = current.copy(rotationMode = normalizeRotationMode(rotationMode))
        return encodeAll(next)
    }

    fun withoutVideo(rawJson: String, packageName: String): String {
        val next = parseAll(rawJson).toMutableMap()
        next.remove(packageName)
        return encodeAll(next)
    }

    fun normalizeRotationMode(mode: Int): Int = when (mode) {
        0, 90, 180, 270 -> mode
        else -> CARD_VIDEO_ROTATION_AUTO
    }
}

/**
 * Detects whether a SurfaceTexture's 4x4 column-major transform matrix already encodes a
 * 90/180/270 rotation applied by the hardware video decoder.
 */
fun detectSurfaceTextureRotationDeg(matrix: FloatArray): Int {
    if (matrix.size < 6) return 0
    val m0 = matrix[0]
    val m1 = matrix[1]
    val m4 = matrix[4]
    val m5 = matrix[5]
    return when {
        abs(m1) > 0.5f || abs(m4) > 0.5f -> if (m1 > 0f) 90 else 270
        m0 < -0.5f && m5 < -0.5f -> 180
        else -> 0
    }
}

/**
 * Computes exact TextureView scale + rotation parameters so any portrait, rotated, or landscape
 * video fills the game card edge-to-edge (center-crop cover) with zero stretching or tilting.
 */
fun computeTextureCoverTransform(
    viewWidth: Float,
    viewHeight: Float,
    contentWidth: Float,
    contentHeight: Float,
    applyRotationDeg: Int
): TextureCoverTransform {
    val safeViewW = viewWidth.coerceAtLeast(1f)
    val safeViewH = viewHeight.coerceAtLeast(1f)
    val safeContentW = contentWidth.coerceAtLeast(1f)
    val safeContentH = contentHeight.coerceAtLeast(1f)
    val normalizedRot = ((applyRotationDeg % 360) + 360) % 360
    val pivotX = safeViewW / 2f
    val pivotY = safeViewH / 2f

    return if (normalizedRot == 90 || normalizedRot == 270) {
        // After rotating 90/270, width and height swap relative to the view.
        val finalW = safeContentH
        val finalH = safeContentW
        val coverScale = max(safeViewW / finalW, safeViewH / finalH)
        val drawFinalW = finalW * coverScale
        val drawFinalH = finalH * coverScale
        TextureCoverTransform(
            scaleX = drawFinalH / safeViewW,
            scaleY = drawFinalW / safeViewH,
            rotationDeg = normalizedRot.toFloat(),
            pivotX = pivotX,
            pivotY = pivotY
        )
    } else {
        val coverScale = max(safeViewW / safeContentW, safeViewH / safeContentH)
        val drawW = safeContentW * coverScale
        val drawH = safeContentH * coverScale
        TextureCoverTransform(
            scaleX = drawW / safeViewW,
            scaleY = drawH / safeViewH,
            rotationDeg = if (normalizedRot == 180) 180f else 0f,
            pivotX = pivotX,
            pivotY = pivotY
        )
    }
}

/**
 * Resolves upright content dimensions and remaining view rotation needed for TextureView so we
 * never double-rotate a video that SurfaceTexture already oriented.
 */
fun resolveVideoOrientationPlan(
    metadata: VideoMetadataInfo,
    rotationMode: Int,
    surfaceTextureRotationDeg: Int
): Pair<Pair<Float, Float>, Int> {
    val metaRot = ((metadata.rotationDeg % 360) + 360) % 360
    val desiredRot = if (rotationMode == CARD_VIDEO_ROTATION_AUTO) metaRot else ((rotationMode % 360) + 360) % 360
    val effectiveSurfaceRot = ((surfaceTextureRotationDeg % 360) + 360) % 360
    val remainingRot = ((desiredRot - effectiveSurfaceRot) % 360 + 360) % 360

    val contentW: Float
    val contentH: Float
    if (effectiveSurfaceRot == 90 || effectiveSurfaceRot == 270) {
        // SurfaceTexture already rotated raw buffer into upright aspect ratio.
        contentW = metadata.height.coerceAtLeast(1).toFloat()
        contentH = metadata.width.coerceAtLeast(1).toFloat()
    } else {
        contentW = metadata.width.coerceAtLeast(1).toFloat()
        contentH = metadata.height.coerceAtLeast(1).toFloat()
    }
    return (contentW to contentH) to remainingRot
}

private fun applyCoverMatrix(
    textureView: TextureView,
    metadata: VideoMetadataInfo,
    rotationMode: Int,
    surfaceTexture: SurfaceTexture?
) {
    val viewW = textureView.width.toFloat()
    val viewH = textureView.height.toFloat()
    if (viewW <= 1f || viewH <= 1f || metadata.width <= 0 || metadata.height <= 0) return

    val stMatrix = FloatArray(16)
    val stRotDeg = if (surfaceTexture != null) {
        runCatching {
            surfaceTexture.getTransformMatrix(stMatrix)
            detectSurfaceTextureRotationDeg(stMatrix)
        }.getOrDefault(0)
    } else {
        0
    }

    val (contentDims, remainingRot) = resolveVideoOrientationPlan(
        metadata = metadata,
        rotationMode = rotationMode,
        surfaceTextureRotationDeg = stRotDeg
    )
    val transform = computeTextureCoverTransform(
        viewWidth = viewW,
        viewHeight = viewH,
        contentWidth = contentDims.first,
        contentHeight = contentDims.second,
        applyRotationDeg = remainingRot
    )
    val matrix = Matrix().apply {
        setScale(transform.scaleX, transform.scaleY, transform.pivotX, transform.pivotY)
        if (transform.rotationDeg != 0f) {
            postRotate(transform.rotationDeg, transform.pivotX, transform.pivotY)
        }
    }
    textureView.setTransform(matrix)
}

private fun readVideoMetadata(path: String): VideoMetadataInfo? {
    val file = File(path)
    if (!file.exists() || file.length() <= 0L) return null
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(path)
        val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
        val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
        val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
        if (width > 0 && height > 0) {
            VideoMetadataInfo(width = width, height = height, rotationDeg = rotation)
        } else {
            null
        }
    } catch (_: Throwable) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

suspend fun copyPickedVideoToAppStorage(
    context: Context,
    uri: Uri,
    packageName: String,
    previousPath: String?
): String? = withContext(Dispatchers.IO) {
    val targetDir = File(context.filesDir, CARD_VIDEO_DIR_NAME).apply { mkdirs() }
    val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(48)
    val mimeType = runCatching { context.contentResolver.getType(uri) }.getOrNull()
    val ext = MimeTypeMap.getSingleton()
        .getExtensionFromMimeType(mimeType)
        ?.lowercase()
        ?.takeIf { it in setOf("mp4", "webm", "mkv", "3gp", "mov") }
        ?: "mp4"
    val targetFile = File(targetDir, "card_${safePkg}_${System.currentTimeMillis()}.$ext")

    val copied = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
            }
            true
        } ?: false
    }.getOrDefault(false)

    if (!copied || !targetFile.exists() || targetFile.length() <= 0L) {
        runCatching { targetFile.delete() }
        return@withContext null
    }

    if (!previousPath.isNullOrBlank() && previousPath != targetFile.absolutePath) {
        deleteManagedGameCardVideoFile(context, previousPath)
    }
    targetFile.absolutePath
}

fun deleteManagedGameCardVideoFile(context: Context, path: String?) {
    if (path.isNullOrBlank()) return
    runCatching {
        val allowedRoot = File(context.filesDir, CARD_VIDEO_DIR_NAME).canonicalPath + File.separator
        val candidate = File(path)
        if (candidate.exists() && candidate.canonicalPath.startsWith(allowedRoot)) {
            candidate.delete()
        }
    }
}

@Composable
fun GameCardVideoBackground(
    videoConfig: GameCardVideoConfig,
    isActive: Boolean,
    isPaused: Boolean = false,
    startDelayMs: Long = 140L,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val videoPath = videoConfig.path
    val rotationMode = videoConfig.rotationMode

    var metadata by remember(videoPath) { mutableStateOf<VideoMetadataInfo?>(null) }
    var fileAvailable by remember(videoPath) { mutableStateOf(false) }

    LaunchedEffect(videoPath) {
        val info = withContext(Dispatchers.IO) { readVideoMetadata(videoPath) }
        metadata = info
        fileAvailable = info != null
    }

    if (!fileAvailable) return

    val generation = remember { AtomicInteger(0) }
    val playerRef = remember { arrayOfNulls<MediaPlayer>(1) }
    val surfaceRef = remember { arrayOfNulls<Surface>(1) }
    val textureViewRef = remember { arrayOfNulls<TextureView>(1) }
    val surfaceTextureRef = remember { arrayOfNulls<SurfaceTexture>(1) }
    var lifecycleResumed by remember { mutableStateOf(true) }

    fun releaseActivePlayer() {
        generation.incrementAndGet()
        val oldPlayer = playerRef[0]
        playerRef[0] = null
        val oldSurface = surfaceRef[0]
        surfaceRef[0] = null
        if (oldPlayer != null || oldSurface != null) {
            cardVideoExecutor.execute {
                if (oldPlayer != null) {
                    runCatching { oldPlayer.stop() }
                    runCatching { oldPlayer.reset() }
                    runCatching { oldPlayer.release() }
                }
                runCatching { oldSurface?.release() }
            }
        }
    }

    fun startOrPreparePlayer(surfaceTexture: SurfaceTexture) {
        if (!isActive || isPaused || !File(videoPath).exists()) return
        val myGen = generation.incrementAndGet()
        val oldPlayer = playerRef[0]
        playerRef[0] = null
        val oldSurface = surfaceRef[0]
        surfaceRef[0] = null
        val newSurface = Surface(surfaceTexture)
        surfaceRef[0] = newSurface

        cardVideoExecutor.execute {
            if (oldPlayer != null) {
                runCatching { oldPlayer.stop() }
                runCatching { oldPlayer.reset() }
                runCatching { oldPlayer.release() }
            }
            if (oldSurface != null) {
                runCatching { oldSurface.release() }
            }
            if (generation.get() != myGen) {
                runCatching { newSurface.release() }
                return@execute
            }
            val mp = MediaPlayer()
            try {
                mp.setSurface(newSurface)
                mp.setDataSource(videoPath)
                mp.isLooping = true
                mp.setVolume(0f, 0f)
                mp.setOnVideoSizeChangedListener { _, w, h ->
                    val tv = textureViewRef[0] ?: return@setOnVideoSizeChangedListener
                    val currentMeta = metadata ?: VideoMetadataInfo(w, h, 0)
                    val mergedMeta = if (w > 0 && h > 0) {
                        currentMeta.copy(width = w, height = h)
                    } else {
                        currentMeta
                    }
                    tv.post {
                        if (generation.get() == myGen) {
                            applyCoverMatrix(tv, mergedMeta, rotationMode, surfaceTextureRef[0])
                        }
                    }
                }
                mp.setOnPreparedListener { prepared ->
                    if (generation.get() != myGen) {
                        runCatching { prepared.release() }
                        return@setOnPreparedListener
                    }
                    playerRef[0] = prepared
                    val tv = textureViewRef[0]
                    val currentMeta = metadata ?: VideoMetadataInfo(
                        width = prepared.videoWidth.coerceAtLeast(1),
                        height = prepared.videoHeight.coerceAtLeast(1),
                        rotationDeg = 0
                    )
                    tv?.post {
                        applyCoverMatrix(tv, currentMeta, rotationMode, surfaceTextureRef[0])
                    }
                    if (isActive && !isPaused && lifecycleResumed) {
                        runCatching { prepared.start() }
                    }
                }
                mp.setOnErrorListener { failed, _, _ ->
                    if (playerRef[0] === failed) playerRef[0] = null
                    runCatching { failed.release() }
                    true
                }
                mp.prepareAsync()
            } catch (_: Throwable) {
                runCatching { mp.release() }
            }
        }
    }

    // Re-apply orientation transform immediately whenever user toggles rotation chip
    LaunchedEffect(rotationMode, metadata) {
        val tv = textureViewRef[0]
        val meta = metadata
        if (tv != null && meta != null) {
            tv.post { applyCoverMatrix(tv, meta, rotationMode, surfaceTextureRef[0]) }
        }
    }

    // Pause/resume immediately when occluded (Control Center / dialogs) or carousel is scrolling
    LaunchedEffect(isPaused, isActive, lifecycleResumed, videoPath) {
        val mp = playerRef[0]
        if (isPaused || !isActive || !lifecycleResumed) {
            if (mp != null) {
                cardVideoExecutor.execute {
                    runCatching { if (mp.isPlaying) mp.pause() }
                }
            }
        } else if (mp != null) {
            cardVideoExecutor.execute {
                runCatching { if (!mp.isPlaying) mp.start() }
            }
        } else {
            val existing = surfaceTextureRef[0]
            if (existing != null) {
                if (startDelayMs > 0L) delay(startDelayMs)
                startOrPreparePlayer(existing)
            }
        }
    }

    // Pause/resume safely with app lifecycle
    DisposableEffect(lifecycleOwner, isActive, isPaused) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    lifecycleResumed = true
                    if (isActive && !isPaused) {
                        playerRef[0]?.let { mp ->
                            cardVideoExecutor.execute {
                                runCatching { if (!mp.isPlaying) mp.start() }
                            }
                        }
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    lifecycleResumed = false
                    playerRef[0]?.let { mp ->
                        cardVideoExecutor.execute {
                            runCatching { if (mp.isPlaying) mp.pause() }
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Start (debounced) or release playback when selection or video path changes
    DisposableEffect(videoPath, isActive, context) {
        onDispose {
            releaseActivePlayer()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = true
                    textureViewRef[0] = this
                    addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                        val meta = metadata ?: return@addOnLayoutChangeListener
                        applyCoverMatrix(this, meta, rotationMode, surfaceTextureRef[0])
                    }
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(
                            surface: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            surfaceTextureRef[0] = surface
                            metadata?.let { applyCoverMatrix(this@apply, it, rotationMode, surface) }
                            startOrPreparePlayer(surface)
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surface: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            surfaceTextureRef[0] = surface
                            metadata?.let { applyCoverMatrix(this@apply, it, rotationMode, surface) }
                        }

                        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                            surfaceTextureRef[0] = null
                            releaseActivePlayer()
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                            surfaceTextureRef[0] = surface
                            val meta = metadata ?: return
                            val stMatrix = FloatArray(16)
                            val detectedRot = runCatching {
                                surface.getTransformMatrix(stMatrix)
                                detectSurfaceTextureRotationDeg(stMatrix)
                            }.getOrDefault(0)
                            val tv = textureViewRef[0] ?: return
                            if (tv.tag != detectedRot && tv.width > 0 && tv.height > 0) {
                                tv.tag = detectedRot
                                applyCoverMatrix(tv, meta, rotationMode, surface)
                            }
                        }
                    }
                }
            },
            update = { tv ->
                textureViewRef[0] = tv
                val meta = metadata
                if (meta != null && tv.width > 0 && tv.height > 0) {
                    applyCoverMatrix(tv, meta, rotationMode, surfaceTextureRef[0])
                }
            }
        )

        // Subtle readability scrim so game icon, title, and pencil button stay crisp over any video
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.24f),
                            Color.Black.copy(alpha = 0.14f),
                            Color(0xFF0C0908).copy(alpha = 0.80f)
                        )
                    )
                )
        )
    }
}

@Composable
fun EditGameCardVideoDialog(
    game: InstalledAppInfo,
    iconBitmap: ImageBitmap?,
    currentConfig: GameCardVideoConfig?,
    isCopying: Boolean,
    errorText: String?,
    onPickVideo: () -> Unit,
    onSelectRotation: (Int) -> Unit,
    onRemoveVideo: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onDismiss: () -> Unit
) {
    val hasVideo = currentConfig != null && currentConfig.path.isNotBlank()
    val currentRotation = currentConfig?.rotationMode ?: CARD_VIDEO_ROTATION_AUTO
    val dialogShape = CutCornerShape(topEnd = 20.dp, bottomStart = 20.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF151210),
            shape = dialogShape,
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(max = 460.dp)
                .border(1.2.dp, CockpitFlame.copy(alpha = 0.65f), dialogShape)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CockpitSurfaceElevated)
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap,
                                contentDescription = game.appName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = CockpitFlameBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GAME CARD VIDEO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = CockpitFlameBright
                        )
                        Text(
                            text = game.appName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CockpitText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .testTag("xspace_close_card_video_dialog_btn")
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = CockpitSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Current status card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CockpitSurfaceElevated)
                        .border(
                            width = 0.8.dp,
                            color = if (hasVideo) CockpitFlame.copy(alpha = 0.45f) else CockpitBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = if (hasVideo) CockpitFlameBright else CockpitSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasVideo) "Custom Video Active" else "Default Matte Carbon",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CockpitText
                        )
                        Text(
                            text = if (hasVideo) {
                                "Auto-fits card orientation · Muted loop"
                            } else {
                                "Pick any portrait or landscape video for this card"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CockpitSecondary
                        )
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = CockpitFlameBright
                    )
                }

                // Rotation selector (Auto recommended; manual override for mis-tagged clips)
                if (hasVideo) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RotateRight,
                                contentDescription = null,
                                tint = CockpitSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "VIDEO ORIENTATION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = CockpitSecondary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val options = listOf(
                                CARD_VIDEO_ROTATION_AUTO to "Auto",
                                0 to "0°",
                                90 to "90°",
                                180 to "180°",
                                270 to "270°"
                            )
                            options.forEach { (rotValue, label) ->
                                val selected = currentRotation == rotValue
                                val tagSuffix = if (rotValue == CARD_VIDEO_ROTATION_AUTO) "auto" else rotValue.toString()
                                Box(
                                    modifier = Modifier
                                        .testTag("xspace_video_rot_$tagSuffix")
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(CutCornerShape(6.dp))
                                        .background(
                                            if (selected) CockpitFlame.copy(alpha = 0.22f)
                                            else CockpitSurfaceElevated
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) CockpitFlame else CockpitBorder,
                                            shape = CutCornerShape(6.dp)
                                        )
                                        .clickable { onSelectRotation(rotValue) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) CockpitFlameBright else CockpitText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPickVideo,
                        enabled = !isCopying,
                        shape = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CockpitFlame,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .testTag("xspace_pick_card_video_btn")
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        if (isCopying) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Saving...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (hasVideo) "Change Video" else "Pick Video",
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (hasVideo) {
                        OutlinedButton(
                            onClick = onRemoveVideo,
                            enabled = !isCopying,
                            shape = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                CockpitFlame.copy(alpha = 0.55f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CockpitFlameBright),
                            modifier = Modifier
                                .testTag("xspace_remove_card_video_btn")
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove Video",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Remove",
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Secondary shortcut to keep Control Center reachable directly from the card
                OutlinedButton(
                    onClick = onOpenControlCenter,
                    shape = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorderBright),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CockpitText),
                    modifier = Modifier
                        .testTag("xspace_dialog_control_center_btn")
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Open Control Center",
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
