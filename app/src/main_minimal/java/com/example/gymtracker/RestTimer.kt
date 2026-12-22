package com.example.gymtracker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.gymtracker.ui.TrainingMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Rest timer that keeps running when the app leaves the foreground.
 * The notification carries the live countdown and an "Omitir" action; the
 * companion StateFeed lets the workout screen show the same countdown.
 */
class RestTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var endAt = 0L
    private var running = false

    companion object {
        private const val CHANNEL_ID = "rest_timer"
        private const val NOTIF_ID = 1001
        private const val ACTION_START = "com.example.gymtracker.action.START_REST"
        private const val ACTION_STOP = "com.example.gymtracker.action.STOP_REST"
        private const val ACTION_ADD = "com.example.gymtracker.action.ADD_REST"
        private const val ACTION_SUB = "com.example.gymtracker.action.SUB_REST"
        private const val EXTRA_SECONDS = "seconds"

        private val _remaining = MutableStateFlow<Int?>(null)
        val remaining: StateFlow<Int?> = _remaining

        fun start(context: Context, seconds: Int) {
            val intent = Intent(context, RestTimerService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_SECONDS, seconds.coerceAtLeast(1))
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, RestTimerService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopTimer()
            return START_NOT_STICKY
        }
        val seconds = when (intent?.action) {
            ACTION_ADD -> ((endAt - System.currentTimeMillis()) / 1000L + 15).toInt().coerceAtLeast(1)
            ACTION_SUB -> ((endAt - System.currentTimeMillis()) / 1000L - 15).toInt().coerceAtLeast(1)
            else -> intent?.getIntExtra(EXTRA_SECONDS, 90) ?: 90
        }
        startTimer(seconds)
        return START_NOT_STICKY
    }

    private fun startTimer(seconds: Int) {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Descanso", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Temporizador de descanso entre series"
                }
            )
        }
        endAt = System.currentTimeMillis() + seconds * 1000L
        running = true
        _remaining.value = seconds
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_ID,
                buildNotification(seconds),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, buildNotification(seconds))
        }
        handler.removeCallbacksAndMessages(null)
        handler.post(ticker)
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (!running) return
            val left = ((endAt - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
            _remaining.value = if (left > 0) left else 0
            if (left <= 0) {
                stopTimer()
                return
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification(left))
            }
            handler.postDelayed(this, 1000L)
        }
    }

    private fun stopTimer() {
        running = false
        handler.removeCallbacksAndMessages(null)
        _remaining.value = null
        stopForeground(true)
        stopSelf()
    }

        fun pendingAction(action: String): PendingIntent =
        PendingIntent.getService(
            this,
            action.hashCode() and 0x7fffffff,
            Intent(this, RestTimerService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun buildNotification(secondsLeft: Int): Notification {
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val skip = PendingIntent.getService(
            this, 1,
            Intent(this, RestTimerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle("Descanso")
            .setContentText(TrainingMath.formatDuration(secondsLeft))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openApp)
            .addAction(0, "+15 s", pendingAction(ACTION_ADD))
            .addAction(0, "-15 s", pendingAction(ACTION_SUB))
            .addAction(0, "Omitir", skip)
            .build()
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        _remaining.value = null
        super.onDestroy()
    }
}
