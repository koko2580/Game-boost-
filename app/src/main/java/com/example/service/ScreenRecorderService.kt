package com.example.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.data.RecorderBitrate
import com.example.data.RecorderCountdown
import com.example.data.RecorderFps
import com.example.data.RecorderOrientationLock
import com.example.data.RecorderQuality
import com.example.data.RecorderVideoCodec
import com.example.data.ScreenRecorderProUtils
import com.example.data.ScreenRecorderUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared live state holder for Turbo X Pro No-Root Screen Recorder.
 * Accessible by Studio UI, ViewModel, and Floating Gaming Overlays.
 */
object ScreenRecorderState {
    private val _state = MutableStateFlow(ScreenRecorderUiState())
    val state: StateFlow<ScreenRecorderUiState> = _state.asStateFlow()

    var onRecordingSaved: ((displayName: String, uriString: String?, bookmarks: List<Long>) -> Unit)? = null

    fun update(transform: (ScreenRecorderUiState) -> ScreenRecorderUiState) {
        _state.value = transform(_state.value)
    }

    fun requestStart(
        context: Context,
        quality: RecorderQuality,
        fps: RecorderFps,
        bitrate: RecorderBitrate,
        codec: RecorderVideoCodec = RecorderVideoCodec.H264,
        orientation: RecorderOrientationLock = RecorderOrientationLock.AUTO,
        countdown: RecorderCountdown = RecorderCountdown.OFF,
        showFloatingPill: Boolean = true
    ) {
        val intent = Intent(context, ScreenRecorderRequestActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(ScreenRecorderService.EXTRA_QUALITY, quality.name)
            putExtra(ScreenRecorderService.EXTRA_FPS, fps.fps)
            putExtra(ScreenRecorderService.EXTRA_BITRATE, bitrate.bps)
            putExtra(ScreenRecorderService.EXTRA_CODEC, codec.name)
            putExtra(ScreenRecorderService.EXTRA_ORIENTATION, orientation.name)
            putExtra(ScreenRecorderService.EXTRA_COUNTDOWN_SEC, countdown.seconds)
            putExtra(ScreenRecorderService.EXTRA_SHOW_PILL, showFloatingPill)
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestPause(context: Context) {
        sendAction(context, ScreenRecorderService.ACTION_PAUSE)
    }

    fun requestResume(context: Context) {
        sendAction(context, ScreenRecorderService.ACTION_RESUME)
    }

    fun requestTogglePause(context: Context) {
        if (_state.value.isPaused) requestResume(context) else requestPause(context)
    }

    fun requestBookmark(context: Context) {
        sendAction(context, ScreenRecorderService.ACTION_BOOKMARK)
    }

    fun requestStop(context: Context) {
        sendAction(context, ScreenRecorderService.ACTION_STOP)
    }

    private fun sendAction(context: Context, action: String) {
        val intent = Intent(context, ScreenRecorderService::class.java).apply { this.action = action }
        runCatching { context.startService(intent) }
    }
}

/**
 * Translucent permission prompt Activity that requests MediaProjection consent
 * without Root, Shizuku, Microphone, or broad storage permissions.
 */
class ScreenRecorderRequestActivity : ComponentActivity() {

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            val serviceIntent = Intent(this, ScreenRecorderService::class.java).apply {
                action = ScreenRecorderService.ACTION_START
                putExtra(ScreenRecorderService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenRecorderService.EXTRA_RESULT_DATA, data)
                putExtra(
                    ScreenRecorderService.EXTRA_QUALITY,
                    intent?.getStringExtra(ScreenRecorderService.EXTRA_QUALITY) ?: RecorderQuality.HD_720P.name
                )
                putExtra(
                    ScreenRecorderService.EXTRA_FPS,
                    intent?.getIntExtra(ScreenRecorderService.EXTRA_FPS, RecorderFps.FPS_30.fps) ?: RecorderFps.FPS_30.fps
                )
                putExtra(
                    ScreenRecorderService.EXTRA_BITRATE,
                    intent?.getIntExtra(ScreenRecorderService.EXTRA_BITRATE, RecorderBitrate.MBPS_10.bps) ?: RecorderBitrate.MBPS_10.bps
                )
                putExtra(
                    ScreenRecorderService.EXTRA_CODEC,
                    intent?.getStringExtra(ScreenRecorderService.EXTRA_CODEC) ?: RecorderVideoCodec.H264.name
                )
                putExtra(
                    ScreenRecorderService.EXTRA_ORIENTATION,
                    intent?.getStringExtra(ScreenRecorderService.EXTRA_ORIENTATION) ?: RecorderOrientationLock.AUTO.name
                )
                putExtra(
                    ScreenRecorderService.EXTRA_COUNTDOWN_SEC,
                    intent?.getIntExtra(ScreenRecorderService.EXTRA_COUNTDOWN_SEC, 0) ?: 0
                )
                putExtra(
                    ScreenRecorderService.EXTRA_SHOW_PILL,
                    intent?.getBooleanExtra(ScreenRecorderService.EXTRA_SHOW_PILL, true) ?: true
                )
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }
            }.onFailure { err ->
                ScreenRecorderState.update { it.copy(isRecording = false, countdownSeconds = 0, lastError = err.message ?: "Unable to start recorder") }
                Toast.makeText(this, "Unable to start screen recorder", Toast.LENGTH_SHORT).show()
            }
        } else {
            ScreenRecorderState.update { it.copy(lastError = "Screen recording permission cancelled") }
            Toast.makeText(this, "Screen recording cancelled", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        if (mgr == null) {
            ScreenRecorderState.update { it.copy(lastError = "MediaProjection unavailable on this device") }
            Toast.makeText(this, "Screen recorder unavailable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        runCatching {
            captureLauncher.launch(mgr.createScreenCaptureIntent())
        }.onFailure {
            ScreenRecorderState.update { it.copy(lastError = "Unable to request recording permission") }
            finish()
        }
    }
}

/**
 * Hardware-accelerated H.264 / H.265 (HEVC) Video-Only MP4 Screen Recorder Service.
 * Supports Pause/Resume, Countdown, Floating Pill, Orientation Lock, Highlight Bookmarks,
 * Rich Notification Actions, and Post-Save Play/Share Preview (No Root / No Shizuku / No RECORD_AUDIO).
 */
class ScreenRecorderService : Service() {

    companion object {
        const val ACTION_START = "com.example.action.START_RECORDER"
        const val ACTION_PAUSE = "com.example.action.PAUSE_RECORDER"
        const val ACTION_RESUME = "com.example.action.RESUME_RECORDER"
        const val ACTION_BOOKMARK = "com.example.action.BOOKMARK_RECORDER"
        const val ACTION_STOP = "com.example.action.STOP_RECORDER"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_QUALITY = "quality"
        const val EXTRA_FPS = "fps"
        const val EXTRA_BITRATE = "bitrate"
        const val EXTRA_CODEC = "codec"
        const val EXTRA_ORIENTATION = "orientation"
        const val EXTRA_COUNTDOWN_SEC = "countdown_sec"
        const val EXTRA_SHOW_PILL = "show_pill"
        private const val CHANNEL_ONGOING_ID = "turbo_screen_recorder_channel"
        private const val CHANNEL_SAVED_ID = "turbo_screen_recorder_saved_channel"
        private const val NOTIF_ID = 7005
        private const val NOTIF_SAVED_ID = 7006
    }

    private data class PendingSessionConfig(
        val resultCode: Int,
        val resultData: Intent,
        val quality: RecorderQuality,
        val fps: Int,
        val bitrate: Int,
        val codec: RecorderVideoCodec,
        val orientation: RecorderOrientationLock,
        val showPill: Boolean
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaProjection: MediaProjection? = null
    private var projectionCallback: MediaProjection.Callback? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var mediaRecorder: MediaRecorder? = null
    private var outputUri: Uri? = null
    private var outputPfd: ParcelFileDescriptor? = null
    private var outputFilePath: String? = null
    private var outputDisplayName: String = ""
    private var floatingPill: RecordingFloatingPill? = null

    private var recordingActive = false
    private var isPaused = false
    private var countdownRemaining = 0
    private var startTimeMs = 0L
    private var pausedAtMs = 0L
    private var pausedAccumMs = 0L
    private var activeCodecLabel = RecorderVideoCodec.H264.label
    private var activeQualityLabel = RecorderQuality.HD_720P.label
    private var activeFps = RecorderFps.FPS_30.fps
    private var activeOrientationLabel = RecorderOrientationLock.AUTO.label
    private val bookmarks = mutableListOf<Long>()
    private var pendingConfig: PendingSessionConfig? = null

    private fun currentElapsedSeconds(): Long {
        if (!recordingActive || startTimeMs == 0L) return 0L
        val effectiveNow = if (isPaused && pausedAtMs > 0L) pausedAtMs else System.currentTimeMillis()
        return ((effectiveNow - startTimeMs - pausedAccumMs) / 1000L).coerceAtLeast(0L)
    }

    private val countdownTick = object : Runnable {
        override fun run() {
            if (countdownRemaining <= 0) {
                val cfg = pendingConfig ?: run {
                    stopRecording(saveOutput = false)
                    return
                }
                pendingConfig = null
                ScreenRecorderState.update { it.copy(countdownSeconds = 0) }
                beginMediaProjectionCapture(cfg)
                return
            }
            ScreenRecorderState.update { it.copy(countdownSeconds = countdownRemaining) }
            floatingPill?.update(0L, false, countdownRemaining, 0)
            updateOngoingNotification(0L)
            countdownRemaining -= 1
            mainHandler.postDelayed(this, 1000L)
        }
    }

    private val timerTick = object : Runnable {
        override fun run() {
            if (!recordingActive) return
            val elapsed = currentElapsedSeconds()
            ScreenRecorderState.update {
                it.copy(isRecording = true, isPaused = isPaused, elapsedSeconds = elapsed)
            }
            floatingPill?.update(elapsed, isPaused, 0, bookmarks.size)
            updateOngoingNotification(elapsed)
            mainHandler.postDelayed(this, 1000L)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopRecording(saveOutput = recordingActive)
                return START_NOT_STICKY
            }
            ACTION_PAUSE -> {
                pauseRecording()
                return START_NOT_STICKY
            }
            ACTION_RESUME -> {
                resumeRecording()
                return START_NOT_STICKY
            }
            ACTION_BOOKMARK -> {
                addBookmark()
                return START_NOT_STICKY
            }
        }

        if (recordingActive || countdownRemaining > 0 || pendingConfig != null) {
            return START_NOT_STICKY
        }

        createChannels()
        val fgStarted = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, buildOngoingNotification(0L), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
            } else {
                startForeground(NOTIF_ID, buildOngoingNotification(0L))
            }
        }.isSuccess
        if (!fgStarted) {
            failAndStop("Foreground service blocked by system")
            return START_NOT_STICKY
        }

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
            ?: Activity.RESULT_CANCELED
        val resultData: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }
        if (resultCode != Activity.RESULT_OK || resultData == null) {
            failAndStop("Invalid screen capture permission")
            return START_NOT_STICKY
        }

        val quality = runCatching {
            RecorderQuality.valueOf(intent?.getStringExtra(EXTRA_QUALITY) ?: RecorderQuality.HD_720P.name)
        }.getOrDefault(RecorderQuality.HD_720P)
        val fps = (intent?.getIntExtra(EXTRA_FPS, 30) ?: 30).coerceIn(24, 120)
        val bitrate = (intent?.getIntExtra(EXTRA_BITRATE, 10_000_000) ?: 10_000_000).coerceIn(2_000_000, 60_000_000)
        val codec = runCatching {
            RecorderVideoCodec.valueOf(intent?.getStringExtra(EXTRA_CODEC) ?: RecorderVideoCodec.H264.name)
        }.getOrDefault(RecorderVideoCodec.H264)
        val orientation = runCatching {
            RecorderOrientationLock.valueOf(intent?.getStringExtra(EXTRA_ORIENTATION) ?: RecorderOrientationLock.AUTO.name)
        }.getOrDefault(RecorderOrientationLock.AUTO)
        val countdownSec = (intent?.getIntExtra(EXTRA_COUNTDOWN_SEC, 0) ?: 0).coerceIn(0, 10)
        val showPill = intent?.getBooleanExtra(EXTRA_SHOW_PILL, true) ?: true

        val cfg = PendingSessionConfig(resultCode, resultData, quality, fps, bitrate, codec, orientation, showPill)
        if (showPill) {
            ensureFloatingPill()
        }

        if (countdownSec > 0) {
            pendingConfig = cfg
            countdownRemaining = countdownSec
            mainHandler.post(countdownTick)
        } else {
            beginMediaProjectionCapture(cfg)
        }
        return START_NOT_STICKY
    }

    private fun beginMediaProjectionCapture(cfg: PendingSessionConfig) {
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        val projection = mgr?.getMediaProjection(cfg.resultCode, cfg.resultData)
        if (projection == null) {
            failAndStop("Unable to acquire MediaProjection")
            return
        }
        mediaProjection = projection

        val cb = object : MediaProjection.Callback() {
            override fun onStop() {
                if (recordingActive) stopRecording(saveOutput = true)
            }
        }
        projectionCallback = cb
        projection.registerCallback(cb, mainHandler)

        val (rawW, rawH, densityDpi) = readDisplayMetrics()
        val candidates = ScreenRecorderProUtils.buildFallbackCandidates(
            rawWidth = rawW,
            rawHeight = rawH,
            requestedQuality = cfg.quality,
            orientation = cfg.orientation,
            requestedFps = cfg.fps,
            requestedCodec = cfg.codec,
            requestedBitrateBps = cfg.bitrate
        )
        activeOrientationLabel = cfg.orientation.label
        bookmarks.clear()

        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        var chosen: com.example.data.RecorderCandidate? = null
        var lastFailureReason = "No compatible hardware video encoder found"

        for (candidate in candidates) {
            outputDisplayName = "TurboX_${stamp}.mp4"
            var candidateRecorder: MediaRecorder? = null
            var candidatePfd: ParcelFileDescriptor? = null
            var candidateUri: Uri? = null
            var candidateFile: File? = null
            var candidatePath: String? = null

            val attempt = runCatching {
                val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    MediaRecorder(this)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }
                candidateRecorder = recorder
                recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
                recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                recorder.setVideoEncoder(
                    if (candidate.codec == RecorderVideoCodec.HEVC) {
                        MediaRecorder.VideoEncoder.HEVC
                    } else {
                        MediaRecorder.VideoEncoder.H264
                    }
                )
                recorder.setVideoSize(candidate.width, candidate.height)
                recorder.setVideoFrameRate(candidate.fps)
                recorder.setVideoEncodingBitRate(candidate.bitrateBps)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, outputDisplayName)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/TurboX")
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Unable to create MediaStore video entry")
                    candidateUri = uri
                    val pfd = contentResolver.openFileDescriptor(uri, "rw")
                        ?: error("Unable to open output file descriptor")
                    candidatePfd = pfd
                    recorder.setOutputFile(pfd.fileDescriptor)
                    candidatePath = "Movies/TurboX/$outputDisplayName"
                } else {
                    val dir = File(getExternalFilesDir(Environment.DIRECTORY_MOVIES), "TurboX").apply { mkdirs() }
                    val file = File(dir, outputDisplayName)
                    candidateFile = file
                    candidatePath = file.absolutePath
                    recorder.setOutputFile(file.absolutePath)
                }

                recorder.prepare()
                val surface = recorder.surface
                val existingVd = virtualDisplay
                if (existingVd == null) {
                    virtualDisplay = projection.createVirtualDisplay(
                        "TurboXScreenRecorder",
                        candidate.width,
                        candidate.height,
                        densityDpi,
                        DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        surface,
                        null,
                        mainHandler
                    )
                } else {
                    existingVd.resize(candidate.width, candidate.height, densityDpi)
                    existingVd.surface = surface
                }
                recorder.start()
            }

            if (attempt.isSuccess) {
                mediaRecorder = candidateRecorder
                outputUri = candidateUri
                outputPfd = candidatePfd
                outputFilePath = candidatePath
                chosen = candidate
                break
            } else {
                lastFailureReason = attempt.exceptionOrNull()?.message ?: "Encoder rejected ${candidate.quality.label} ${candidate.fps}fps"
                runCatching { virtualDisplay?.surface = null }
                runCatching { candidateRecorder?.reset() }
                runCatching { candidateRecorder?.release() }
                runCatching { candidatePfd?.close() }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    candidateUri?.let { uri -> runCatching { contentResolver.delete(uri, null, null) } }
                } else {
                    candidateFile?.let { file -> runCatching { if (file.exists()) file.delete() } }
                }
            }
        }

        if (chosen == null) {
            stopRecording(saveOutput = false)
            ScreenRecorderState.update {
                it.copy(isRecording = false, isPaused = false, countdownSeconds = 0, lastError = lastFailureReason)
            }
            Toast.makeText(applicationContext, "Recorder error: $lastFailureReason", Toast.LENGTH_SHORT).show()
            return
        }

        activeQualityLabel = chosen.quality.label
        activeFps = chosen.fps
        activeCodecLabel = chosen.codec.label

        val usedFallback = chosen.quality != cfg.quality ||
            chosen.fps != cfg.fps ||
            chosen.codec != cfg.codec
        val fallbackNotice = if (usedFallback) {
            "Device capped ${cfg.quality.label} ${cfg.fps}fps — recording ${chosen.quality.label} ${chosen.fps}fps (${chosen.codec.label})"
        } else {
            null
        }

        recordingActive = true
        isPaused = false
        startTimeMs = System.currentTimeMillis()
        pausedAtMs = 0L
        pausedAccumMs = 0L
        ScreenRecorderState.update {
            it.copy(
                isRecording = true,
                isPaused = false,
                countdownSeconds = 0,
                elapsedSeconds = 0L,
                bookmarksSec = emptyList(),
                lastError = fallbackNotice,
                activeQualityLabel = activeQualityLabel,
                activeFps = activeFps,
                activeCodecLabel = activeCodecLabel,
                activeOrientationLabel = activeOrientationLabel
            )
        }
        floatingPill?.update(0L, false, 0, 0)
        updateOngoingNotification(0L)
        mainHandler.postDelayed(timerTick, 1000L)
        Toast.makeText(
            applicationContext,
            fallbackNotice ?: "Recording (${chosen.quality.label} • ${chosen.fps}fps • $activeCodecLabel)",
            if (usedFallback) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        ).show()
    }

    private fun pauseRecording() {
        if (!recordingActive || isPaused) return
        val ok = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.pause()
                true
            } else false
        }.getOrDefault(false)
        if (!ok) {
            Toast.makeText(applicationContext, "Pause requires Android 7.0+", Toast.LENGTH_SHORT).show()
            return
        }
        isPaused = true
        pausedAtMs = System.currentTimeMillis()
        val elapsed = currentElapsedSeconds()
        ScreenRecorderState.update { it.copy(isPaused = true, elapsedSeconds = elapsed) }
        floatingPill?.update(elapsed, true, 0, bookmarks.size)
        updateOngoingNotification(elapsed)
    }

    private fun resumeRecording() {
        if (!recordingActive || !isPaused) return
        val ok = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.resume()
                true
            } else false
        }.getOrDefault(false)
        if (!ok) return
        if (pausedAtMs > 0L) {
            pausedAccumMs += (System.currentTimeMillis() - pausedAtMs).coerceAtLeast(0L)
        }
        pausedAtMs = 0L
        isPaused = false
        val elapsed = currentElapsedSeconds()
        ScreenRecorderState.update { it.copy(isPaused = false, elapsedSeconds = elapsed) }
        floatingPill?.update(elapsed, false, 0, bookmarks.size)
        updateOngoingNotification(elapsed)
    }

    private fun addBookmark() {
        if (!recordingActive) return
        val elapsed = currentElapsedSeconds()
        if (bookmarks.lastOrNull() != elapsed) {
            bookmarks.add(elapsed)
        }
        val copy = bookmarks.toList()
        ScreenRecorderState.update { it.copy(bookmarksSec = copy) }
        floatingPill?.update(elapsed, isPaused, 0, copy.size)
        updateOngoingNotification(elapsed)
        Toast.makeText(
            applicationContext,
            "Highlight marked at ${ScreenRecorderProUtils.formatElapsed(elapsed)}",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun ensureFloatingPill() {
        if (floatingPill == null) {
            floatingPill = RecordingFloatingPill(
                context = this,
                onPauseResume = { if (isPaused) resumeRecording() else pauseRecording() },
                onBookmark = { addBookmark() },
                onStop = { stopRecording(saveOutput = recordingActive) }
            )
        }
        floatingPill?.show()
    }

    private fun readDisplayMetrics(): Triple<Int, Int, Int> {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val density = resources.displayMetrics.densityDpi.coerceAtLeast(160)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            Triple(bounds.width().coerceAtLeast(720), bounds.height().coerceAtLeast(720), density)
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            Triple(dm.widthPixels.coerceAtLeast(720), dm.heightPixels.coerceAtLeast(720), density)
        }
    }

    private fun stopRecording(saveOutput: Boolean) {
        val wasActive = recordingActive
        recordingActive = false
        isPaused = false
        countdownRemaining = 0
        pendingConfig = null
        mainHandler.removeCallbacks(countdownTick)
        mainHandler.removeCallbacks(timerTick)
        floatingPill?.dismiss()
        floatingPill = null

        val stopOk = if (wasActive) runCatching { mediaRecorder?.stop() }.isSuccess else false
        runCatching { mediaRecorder?.reset() }
        runCatching { mediaRecorder?.release() }
        mediaRecorder = null

        runCatching { virtualDisplay?.release() }
        virtualDisplay = null

        projectionCallback?.let { cb -> runCatching { mediaProjection?.unregisterCallback(cb) } }
        projectionCallback = null
        runCatching { mediaProjection?.stop() }
        mediaProjection = null

        runCatching { outputPfd?.close() }
        outputPfd = null

        val finalizedUri = outputUri
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            finalizedUri?.let { uri ->
                if (saveOutput && stopOk) {
                    val values = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
                    runCatching { contentResolver.update(uri, values, null, null) }
                } else {
                    runCatching { contentResolver.delete(uri, null, null) }
                }
            }
        }
        val savedPath = if (saveOutput && stopOk) outputFilePath else null
        val savedName = if (saveOutput && stopOk) outputDisplayName else null
        val savedUriStr = if (saveOutput && stopOk) finalizedUri?.toString() else null
        val savedBookmarks = if (saveOutput && stopOk) bookmarks.toList() else emptyList()
        outputUri = null

        ScreenRecorderState.update {
            it.copy(
                isRecording = false,
                isPaused = false,
                countdownSeconds = 0,
                elapsedSeconds = 0L,
                bookmarksSec = savedBookmarks,
                lastSavedPath = savedPath ?: it.lastSavedPath,
                lastSavedUri = savedUriStr ?: it.lastSavedUri,
                lastSavedDisplayName = savedName ?: it.lastSavedDisplayName,
                lastError = if (wasActive && saveOutput && !stopOk) "Recording stopped before enough frames captured" else null
            )
        }
        if (savedName != null) {
            ScreenRecorderState.onRecordingSaved?.invoke(savedName, savedUriStr, savedBookmarks)
            postSavedNotification(savedName, finalizedUri, savedBookmarks.size)
            Toast.makeText(applicationContext, "Saved: $savedName", Toast.LENGTH_SHORT).show()
        }

        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun failAndStop(message: String) {
        floatingPill?.dismiss()
        floatingPill = null
        ScreenRecorderState.update { it.copy(isRecording = false, isPaused = false, countdownSeconds = 0, lastError = message) }
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ONGOING_ID, "Turbo X Screen Recorder", NotificationManager.IMPORTANCE_LOW)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_SAVED_ID, "Saved Recordings", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, ScreenRecorderService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildOngoingNotification(elapsedSeconds: Long): Notification {
        val timeText = ScreenRecorderProUtils.formatElapsed(elapsedSeconds)
        val title = when {
            countdownRemaining > 0 -> "Starting in ${countdownRemaining}s..."
            isPaused -> "Paused • $timeText"
            else -> "Recording • $timeText"
        }
        val subtitle = buildString {
            append("$activeQualityLabel • ${activeFps}fps • $activeCodecLabel • $activeOrientationLabel")
            if (bookmarks.isNotEmpty()) append(" • ${bookmarks.size} mark${if (bookmarks.size == 1) "" else "s"}")
        }
        val builder = NotificationCompat.Builder(this, CHANNEL_ONGOING_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setOngoing(true)

        if (recordingActive) {
            if (isPaused) {
                builder.addAction(android.R.drawable.ic_media_play, "Resume", servicePendingIntent(ACTION_RESUME, 11))
            } else {
                builder.addAction(android.R.drawable.ic_media_pause, "Pause", servicePendingIntent(ACTION_PAUSE, 12))
            }
            builder.addAction(android.R.drawable.btn_star_big_off, "Mark", servicePendingIntent(ACTION_BOOKMARK, 13))
        }
        builder.addAction(android.R.drawable.ic_delete, "Stop", servicePendingIntent(ACTION_STOP, 14))
        return builder.build()
    }

    private fun updateOngoingNotification(elapsedSeconds: Long) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.notify(NOTIF_ID, buildOngoingNotification(elapsedSeconds)) }
    }

    private fun postSavedNotification(displayName: String, uri: Uri?, bookmarkCount: Int) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val builder = NotificationCompat.Builder(this, CHANNEL_SAVED_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Recording Saved")
            .setContentText(
                if (bookmarkCount > 0) "$displayName • $bookmarkCount highlight mark(s)"
                else "$displayName saved to Movies/TurboX"
            )
            .setAutoCancel(true)

        if (uri != null) {
            val playIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/mp4")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val playPending = PendingIntent.getActivity(
                this,
                21,
                playIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val shareIntent = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                "Share Recording"
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val sharePending = PendingIntent.getActivity(
                this,
                22,
                shareIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setContentIntent(playPending)
                .addAction(android.R.drawable.ic_media_play, "Play", playPending)
                .addAction(android.R.drawable.ic_menu_share, "Share", sharePending)
        }
        runCatching { nm.notify(NOTIF_SAVED_ID, builder.build()) }
    }

    override fun onDestroy() {
        if (recordingActive) {
            stopRecording(saveOutput = true)
        } else {
            mainHandler.removeCallbacks(countdownTick)
            mainHandler.removeCallbacks(timerTick)
            floatingPill?.dismiss()
            floatingPill = null
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
