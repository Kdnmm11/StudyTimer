package com.example.studytimer.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "홈", Icons.Filled.Home)
    object Timer : Screen("timer", "타이머", Icons.Filled.PlayArrow) // 새로 추가됨
    object History : Screen("history", "기록", Icons.Filled.DateRange)
    object MyPage : Screen("mypage", "마이", Icons.Filled.Person)
}