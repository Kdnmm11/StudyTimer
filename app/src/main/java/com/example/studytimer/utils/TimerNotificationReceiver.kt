package com.example.studytimer.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class TimerNotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "TimerNotifReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        when (intent.action) {
            NotificationHelper.ACTION_TOGGLE -> {
                Log.d(TAG, "Toggle button clicked")
                val toggleIntent = Intent("com.example.studytimer.TIMER_TOGGLE")
                context.sendBroadcast(toggleIntent)
            }
        }
    }
}
