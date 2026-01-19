package com.example.studytimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge // 이 부분이 중요합니다
import com.example.studytimer.ui.StudyTimerApp
import com.example.studytimer.ui.theme.StudyTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // [핵심] 앱이 시스템 바 영역까지 침범해서 그릴 수 있게 허용함
        enableEdgeToEdge()

        setContent {
            StudyTimerTheme {
                StudyTimerApp()
            }
        }
    }
}