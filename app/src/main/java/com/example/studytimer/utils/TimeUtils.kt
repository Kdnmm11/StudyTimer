package com.example.studytimer.utils

import java.util.Locale

object TimeUtils {
    // 3600초 -> "60:00", 65초 -> "01:05" 형태로 변환
    fun formatTime(seconds: Long): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)
    }
}