package com.example.studytimer.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.studytimer.MainActivity
import com.example.studytimer.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "hora_timer_channel"
        const val NOTIFICATION_ID = 50005
        const val ACTION_TOGGLE = "com.example.studytimer.ACTION_TOGGLE"
    }

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Hora Timer"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                setSound(null, null)
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun getNotification(
        categoryName: String,
        goalTime: Long,
        elapsedTimeSeconds: Long,
        isRunning: Boolean,
        themeColor: Int
    ): Notification {
        val timeText = formatTime(elapsedTimeSeconds)
        val goalText = "Goal ${formatTime(goalTime)}"

        val remoteViews = RemoteViews(context.packageName, R.layout.notification_timer)

        remoteViews.setInt(R.id.notification_root, "setBackgroundColor", themeColor)
        remoteViews.setTextViewText(R.id.tv_notif_category, categoryName)
        remoteViews.setTextViewText(R.id.tv_notif_goal, goalText)
        remoteViews.setTextViewText(R.id.tv_notif_time, timeText)

        val actionIcon = if (isRunning) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        remoteViews.setImageViewResource(R.id.btn_notif_action, actionIcon)
        remoteViews.setInt(R.id.btn_notif_action, "setColorFilter", themeColor)

        val toggleIntent = Intent(context, TimerNotificationReceiver::class.java).apply {
            action = ACTION_TOGGLE
        }
        val togglePendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        remoteViews.setOnClickPendingIntent(R.id.btn_notif_action, togglePendingIntent)

        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val appPendingIntent = PendingIntent.getActivity(
            context,
            0,
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setCustomContentView(remoteViews)
            .setContentIntent(appPendingIntent)
            .setColor(themeColor)
            .setColorized(true)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun formatTime(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) {
            String.format("%02d:%02d:%02d", h, m, s)
        } else {
            String.format("%02d:%02d", m, s)
        }
    }
}
