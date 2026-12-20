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
import com.example.data.RecorderFps
import com.example.data.RecorderQuality
import com.example.data.ScreenRecorderUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared live state holder for Turbo X v1.4 Built-in No-Root Screen Recorder.
 * Accessible by both Update 1.4 Studio UI and Floating Gaming Overlays.
 */
object ScreenRecorderState {
    private val _state = MutableStateFlow(ScreenRecorderUiState())
    val state: StateFlow<ScreenRecorderUiState> = _state.asStateFlow()

    fun update(transform: (ScreenRecorderUiState) -> ScreenRecorderUiState) {
        _state.value = transform(_state.value)
    }

    fun requestStart(
        context: Context,
        quality: RecorderQuality,
        fps: RecorderFps,
        bitrate: RecorderBitrate
    ) {
        val intent = Intent(context, ScreenRecorderRequestActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(ScreenRecorderService.EXTRA_QUALITY, quality.name)
            putExtra(ScreenRecorderService.EXTRA_FPS, fps.fps)
            putExtra(ScreenRecorderService.EXTRA_BITRATE, bitrate.bps)
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestStop(context: Context) {
        val intent = Intent(context, ScreenRecorderService::class.java).apply {
            action = ScreenRecorderService.ACTION_STOP
        }
        runCatching { context.startService(intent) }
    }
}

/**
 * Translucent permission prompt Activity that requests MediaProjection consent
 * without Root, Shizuku, or Microphone permissions (video-only MP4 capture).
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
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }
            }.onFailure { err ->
                ScreenRecorderState.update { it.copy(isRecording = false, lastError = err.message ?: "Unable to start recorder") }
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
 * Hardware-accelerated H.264 MP4 Screen Recorder Service (No Root, No Shizuku, No Storage Permission).
 * Saves directly to Movies/TurboX via MediaStore on Android 10+.
 */
class ScreenRecorderService : Service() {

    companion object {
        const val ACTION_START = "com.example.action.START_RECORDER"
        const val ACTION_STOP = "com.example.action.STOP_RECORDER"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_QUALITY = "quality"
        const val EXTRA_FPS = "fps"
        const val EXTRA_BITRATE = "bitrate"
        private const val CHANNEL_ID = "turbo_screen_recorder_channel"
        private const val NOTIF_ID = 7005
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaProjection: MediaProjection? = null
    private var projectionCallback: MediaProjection.Callback? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var mediaRecorder: MediaRecorder? = null
    private var outputUri: Uri? = null
    private var outputPfd: ParcelFileDescriptor? = null
    private var outputFilePath: String? = null
    private var outputDisplayName: String = ""
    private var startTimeMs: Long = 0L
    private var recordingActive: Boolean = false

    private val timerTick = object : Runnable {
        override fun run() {
            if (!recordingActive) return
            val elapsed = ((System.currentTimeMillis() - startTimeMs) / 1000L).coerceAtLeast(0L)
            ScreenRecorderState.update { it.copy(isRecording = true, elapsedSeconds = elapsed) }
            updateNotification(elapsed)
            mainHandler.postDelayed(this, 1000L)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopRecording(saveOutput = true)
            return START_NOT_STICKY
        }

        if (recordingActive) {
            return START_NOT_STICKY
        }

        createChannel()
        val fgStarted = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, buildNotification(0L), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
            } else {
                startForeground(NOTIF_ID, buildNotification(0L))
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

        val qualityName = intent?.getStringExtra(EXTRA_QUALITY) ?: RecorderQuality.HD_720P.name
        val quality = runCatching { RecorderQuality.valueOf(qualityName) }.getOrDefault(RecorderQuality.HD_720P)
        val fps = (intent?.getIntExtra(EXTRA_FPS, 30) ?: 30).coerceIn(24, 60)
        val bitrate = (intent?.getIntExtra(EXTRA_BITRATE, 10_000_000) ?: 10_000_000).coerceIn(2_000_000, 24_000_000)

        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        val projection = mgr?.getMediaProjection(resultCode, resultData)
        if (projection == null) {
            failAndStop("Unable to acquire MediaProjection")
            return START_NOT_STICKY
        }
        mediaProjection = projection

        val cb = object : MediaProjection.Callback() {
            override fun onStop() {
                if (recordingActive) stopRecording(saveOutput = true)
            }
        }
        projectionCallback = cb
        projection.registerCallback(cb, mainHandler)

        val (recW, recH, densityDpi) = resolveRecordingDimensions(quality)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        outputDisplayName = "TurboX_${stamp}.mp4"

        val recorderPrepared = runCatching {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            recorder.setVideoSize(recW, recH)
            recorder.setVideoFrameRate(fps)
            recorder.setVideoEncodingBitRate(bitrate)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, outputDisplayName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/TurboX")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Unable to create MediaStore video entry")
                outputUri = uri
                val pfd = contentResolver.openFileDescriptor(uri, "rw")
                    ?: error("Unable to open output file descriptor")
                outputPfd = pfd
                recorder.setOutputFile(pfd.fileDescriptor)
                outputFilePath = "Movies/TurboX/$outputDisplayName"
            } else {
                val dir = File(getExternalFilesDir(Environment.DIRECTORY_MOVIES), "TurboX").apply { mkdirs() }
                val file = File(dir, outputDisplayName)
                outputFilePath = file.absolutePath
                recorder.setOutputFile(file.absolutePath)
            }

            recorder.prepare()
            mediaRecorder = recorder

            virtualDisplay = projection.createVirtualDisplay(
                "TurboXScreenRecorder",
                recW,
                recH,
                densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                recorder.surface,
                null,
                mainHandler
            )
            recorder.start()
        }

        if (recorderPrepared.isFailure) {
            val reason = recorderPrepared.exceptionOrNull()?.message ?: "Recorder setup failed"
            stopRecording(saveOutput = false)
            ScreenRecorderState.update { it.copy(isRecording = false, lastError = reason) }
            Toast.makeText(applicationContext, "Recorder error: $reason", Toast.LENGTH_SHORT).show()
            return START_NOT_STICKY
        }

        recordingActive = true
        startTimeMs = System.currentTimeMillis()
        ScreenRecorderState.update {
            it.copy(
                isRecording = true,
                elapsedSeconds = 0L,
                lastError = null,
                activeQualityLabel = quality.label,
                activeFps = fps
            )
        }
        mainHandler.postDelayed(timerTick, 1000L)
        Toast.makeText(applicationContext, "Recording started (${quality.label} • ${fps}fps)", Toast.LENGTH_SHORT).show()
        return START_NOT_STICKY
    }

    private fun resolveRecordingDimensions(quality: RecorderQuality): Triple<Int, Int, Int> {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val density = resources.displayMetrics.densityDpi.coerceAtLeast(160)
        val rawW: Int
        val rawH: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            rawW = bounds.width().coerceAtLeast(720)
            rawH = bounds.height().coerceAtLeast(720)
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            rawW = dm.widthPixels.coerceAtLeast(720)
            rawH = dm.heightPixels.coerceAtLeast(720)
        }
        val isLandscape = rawW >= rawH
        val targetW = if (isLandscape) quality.longEdge else quality.shortEdge
        val targetH = if (isLandscape) quality.shortEdge else quality.longEdge
        // Align to multiples of 16 for broad H.264 encoder compatibility
        val alignedW = (targetW / 16) * 16
        val alignedH = (targetH / 16) * 16
        return Triple(alignedW.coerceAtLeast(640), alignedH.coerceAtLeast(640), density)
    }

    private fun stopRecording(saveOutput: Boolean) {
        recordingActive = false
        mainHandler.removeCallbacks(timerTick)

        val stopOk = runCatching { mediaRecorder?.stop() }.isSuccess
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            outputUri?.let { uri ->
                if (saveOutput && stopOk) {
                    val values = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
                    runCatching { contentResolver.update(uri, values, null, null) }
                } else {
                    runCatching { contentResolver.delete(uri, null, null) }
                }
            }
        }
        val savedPath = if (saveOutput && stopOk) outputFilePath else null
        outputUri = null

        ScreenRecorderState.update {
            it.copy(
                isRecording = false,
                elapsedSeconds = 0L,
                lastSavedPath = savedPath ?: it.lastSavedPath,
                lastError = if (saveOutput && !stopOk) "Recording stopped before enough frames captured" else null
            )
        }
        if (savedPath != null) {
            Toast.makeText(applicationContext, "Saved: $outputDisplayName", Toast.LENGTH_SHORT).show()
        }

        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun failAndStop(message: String) {
        ScreenRecorderState.update { it.copy(isRecording = false, lastError = message) }
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Turbo X Screen Recorder",
                NotificationManager.IMPORTANCE_LOW
            )
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(elapsedSeconds: Long): Notification {
        val stopIntent = Intent(this, ScreenRecorderService::class.java).apply { action = ACTION_STOP }
        val stopPending = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val mins = elapsedSeconds / 60L
        val secs = elapsedSeconds % 60L
        val timeText = String.format(Locale.US, "%02d:%02d", mins, secs)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Turbo X Recording • $timeText")
            .setContentText("Tap Stop to save MP4 to Movies/TurboX")
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopPending)
            .build()
    }

    private fun updateNotification(elapsedSeconds: Long) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.notify(NOTIF_ID, buildNotification(elapsedSeconds)) }
    }

    override fun onDestroy() {
        if (recordingActive) {
            stopRecording(saveOutput = true)
        } else {
            mainHandler.removeCallbacks(timerTick)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
