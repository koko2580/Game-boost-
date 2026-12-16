package com.example.voice.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.TurboGameApplication
import com.example.voice.VoiceEngineCoordinator

/**
 * Play-Policy compliant FOREGROUND_SERVICE_MICROPHONE service for explicit user-started voice processing.
 * Verifies RECORD_AUDIO permission, displays a persistent Stop-action notification, and immediately
 * releases microphone capture resources on stop/destroy.
 */
class VoiceChangerService : Service() {

    companion object {
        const val ACTION_START = "com.example.action.START_VOICE_CHANGER"
        const val ACTION_STOP = "com.example.action.STOP_VOICE_CHANGER"
        private const val CHANNEL_ID = "turbo_x_voice_changer"
        private const val NOTIFICATION_ID = 7042

        @Volatile
        var isRunning: Boolean = false
            private set
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVoiceAndSelf()
            return START_NOT_STICKY
        }

        val hasMicPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasMicPermission) {
            getCoordinator()?.engine?.stop()
            stopSelf()
            return START_NOT_STICKY
        }

        ensureNotificationChannel()
        val notification = buildNotification()
        val startedForeground = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        }.getOrDefault(false)

        if (!startedForeground) {
            getCoordinator()?.engine?.stop()
            stopSelf()
            return START_NOT_STICKY
        }

        isRunning = true
        val coordinator = getCoordinator()
        if (coordinator != null && !coordinator.uiState.value.params.enabled) {
            val ok = coordinator.engine.start()
            if (!ok) {
                stopVoiceAndSelf()
                return START_NOT_STICKY
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        getCoordinator()?.engine?.stop()
        super.onDestroy()
    }

    private fun stopVoiceAndSelf() {
        isRunning = false
        getCoordinator()?.engine?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun getCoordinator(): VoiceEngineCoordinator? =
        (application as? TurboGameApplication)?.voiceCoordinator

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.voice_service_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.voice_service_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            101,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            102,
            Intent(this, VoiceChangerService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val activePresetId = getCoordinator()?.uiState?.value?.params?.presetId ?: "natural"
        val presetName = getCoordinator()?.presetManager?.findById(activePresetId)?.name ?: "Natural"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.voice_service_notif_title))
            .setContentText("Active Preset: $presetName • Real-time DSP")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.voice_service_stop_action), stopIntent)
            .build()
    }
}
