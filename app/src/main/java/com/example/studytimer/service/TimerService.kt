package com.example.studytimer.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.example.studytimer.utils.NotificationHelper

class TimerService : Service() {

    private lateinit var notificationHelper: NotificationHelper

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val categoryName = intent?.getStringExtra("CATEGORY_NAME") ?: return START_NOT_STICKY
        val colorInt = intent.getIntExtra("CATEGORY_COLOR", 0)
        val goalTime = intent.getLongExtra("GOAL_TIME", 0L)
        val elapsedTime = intent.getLongExtra("ELAPSED_TIME", 0L)
        val isRunning = intent.getBooleanExtra("IS_RUNNING", false)

        val notification = notificationHelper.getNotification(
            categoryName = categoryName,
            goalTime = goalTime,
            elapsedTimeSeconds = elapsedTime,
            isRunning = isRunning,
            themeColor = colorInt
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NotificationHelper.NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NotificationHelper.NOTIFICATION_ID, notification)
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
