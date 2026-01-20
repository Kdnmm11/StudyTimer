package com.example.studytimer.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studytimer.ui.history.HistoryScreen
import com.example.studytimer.ui.home.HomeScreen
import com.example.studytimer.ui.mypage.MyPageScreen
import com.example.studytimer.ui.navigation.Screen
import com.example.studytimer.ui.theme.SageGreen
import com.example.studytimer.ui.timer.TimerScreen
import com.example.studytimer.ui.viewmodel.AppViewModelProvider
import com.example.studytimer.ui.viewmodel.CategoryViewModel
import com.example.studytimer.ui.viewmodel.TimerViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

@Composable
fun StudyTimerApp() {
    val navController = rememberNavController()
    val systemUiController = rememberSystemUiController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // [핵심 수정] Factory를 사용하여 뷰모델 생성 (DB Repository 주입을 위해 필수)
    val categoryViewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
    // [추가 권장] TimerViewModel도 여기서 생성하여 공유하면 상태 관리가 더 수월할 수 있음 (선택 사항)
    val timerViewModel: TimerViewModel = viewModel(factory = AppViewModelProvider.Factory)

    val useDarkIcons = currentRoute != Screen.Timer.route

    SideEffect {
        systemUiController.setStatusBarColor(color = Color.Transparent, darkIcons = useDarkIcons)
        systemUiController.setNavigationBarColor(color = Color.Transparent, darkIcons = useDarkIcons)
    }

    val bottomNavItems = listOf(
        BottomNavItem(Screen.Home.route, "Home", Icons.Filled.Home),
        BottomNavItem(Screen.History.route, "Activity", Icons.Outlined.BarChart),
        BottomNavItem(Screen.MyPage.route, "Setting", Icons.Filled.Settings)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            if (currentRoute != Screen.Timer.route) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.Transparent).height(80.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().background(Color.White).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route
                            val interactionSource = remember { MutableInteractionSource() }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f).fillMaxHeight()
                                    .clickable(interactionSource = interactionSource, indication = null) {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                            ) {
                                if (isSelected) {
                                    Box(modifier = Modifier.width(24.dp).height(3.dp).background(SageGreen, RoundedCornerShape(2.dp)))
                                    Spacer(modifier = Modifier.height(4.dp))
                                } else {
                                    Spacer(modifier = Modifier.height(7.dp))
                                }
                                Icon(item.icon, item.title, tint = if (isSelected) SageGreen else Color.Gray, modifier = Modifier.size(24.dp))
                                Text(item.title, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) SageGreen else Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val timerEnterDuration = 200
        val timerExitDuration = 700

        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(
                route = Screen.Home.route,
                popEnterTransition = { fadeIn(animationSpec = tween(timerExitDuration)) },
                exitTransition = { fadeOut(animationSpec = tween(timerEnterDuration)) }
            ) {
                HomeScreen(
                    navController = navController,
                    bottomPadding = innerPadding.calculateBottomPadding(),
                    categoryViewModel = categoryViewModel // 공유된 VM 전달
                )
            }
            composable(Screen.History.route) {
                // HistoryScreen 내부에서도 뷰모델을 생성하지만, 여기서 공유된 것을 넘겨줄 수도 있습니다.
                // 현재 구조상 HistoryScreen 내부에서 viewModel()을 호출하므로,
                // HistoryScreen.kt 파일 내부에서도 factory = AppViewModelProvider.Factory 를 사용했는지 확인해야 합니다.
                HistoryScreen(categoryViewModel = categoryViewModel)
            }
            composable(Screen.MyPage.route) { MyPageScreen() }
            composable(
                route = Screen.Timer.route,
                enterTransition = { fadeIn(animationSpec = tween(timerEnterDuration)) },
                popExitTransition = { fadeOut(animationSpec = tween(timerExitDuration)) }
            ) {
                TimerScreen(
                    navController = navController,
                    viewModel = timerViewModel, // [수정] 위에서 생성한 timerViewModel 전달
                    categoryViewModel = categoryViewModel
                )
            }
        }
    }
}