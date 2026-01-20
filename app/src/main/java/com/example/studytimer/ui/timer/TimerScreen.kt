package com.example.studytimer.ui.timer

import android.content.Context
import android.os.PowerManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.example.studytimer.ui.components.CircularTimer
import com.example.studytimer.ui.viewmodel.CategoryViewModel
import com.example.studytimer.ui.viewmodel.TimerViewModel
import com.example.studytimer.utils.TimeUtils

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TimerScreen(
    navController: NavController,
    viewModel: TimerViewModel,
    categoryViewModel: CategoryViewModel
) {
    val categories = categoryViewModel.activeCategories

    // 카테고리가 없을 경우 예외 처리
    if (categories.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.DarkGray),
            contentAlignment = Alignment.Center
        ) {
            Text("No Categories. Please add one in Home.", color = Color.White)
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart).padding(16.dp).statusBarsPadding()
            ) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
            }
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = categoryViewModel.currentCategoryIndex,
        pageCount = { categories.size }
    )
    val currentCategory = categories[pagerState.currentPage]

    // ----------------------------------------------------------------
    // [기능 1] 뒤로가기 로직 (시스템 백 버튼 + 상단 버튼 공용)
    // ----------------------------------------------------------------
    val onBack = {
        // 현재 흐르고 있는 시간이 있다면 저장 후 종료
        if (viewModel.elapsedTime > 0) {
            viewModel.finishTimer(currentCategory.name)
        } else {
            viewModel.pauseTimer()
        }
        navController.popBackStack()
    }

    // 시스템 뒤로가기 제스처 감지
    BackHandler(onBack = { onBack() })

    // ----------------------------------------------------------------
    // [기능 2] 페이지 스와이프 시 '이전 과목' 자동 저장 로직
    // ----------------------------------------------------------------
    LaunchedEffect(pagerState.currentPage) {
        val activeName = viewModel.activeCategoryName
        if (activeName != null && activeName != currentCategory.name) {
            viewModel.finishTimer(activeName)
        }
    }

    // 배경색 애니메이션
    val targetColor = currentCategory.color.copy(alpha = 0.85f).compositeOver(Color.White)
    val animatedBackgroundColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 500),
        label = "ColorAnimation"
    )

    // UI 설정값
    val uiConfig = remember { UiConfig() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 앱 라이프사이클 감지 (홈 버튼 등으로 나갈 때 일시정지)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                if (powerManager.isInteractive) viewModel.pauseTimer()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedBackgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // [0. 상단 뒤로가기 버튼]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalSpacing(uiConfig.backButtonTopPaddingDp)
                    .padding(start = uiConfig.backButtonSidePaddingDp),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = { onBack() }) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                }
            }

            // [1. 상단 칩 (Chips)]
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalSpacing(uiConfig.chipTopPaddingDp)
            ) {
                val totalCount = categories.size
                val current = pagerState.currentPage
                val windowSize = 5

                val start = kotlin.math.max(0, kotlin.math.min(current - windowSize / 2, totalCount - windowSize))
                val end = kotlin.math.min(totalCount, start + windowSize)

                for (i in start until end) {
                    val category = categories[i]
                    val isSelected = i == current
                    val bgColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.3f)
                    val textColor = if (isSelected) currentCategory.color else Color.White

                    Box(
                        modifier = Modifier
                            .padding(horizontal = uiConfig.chipSpacingDp / 2)
                            .size(uiConfig.chipSizeDp)
                            .clip(CircleShape)
                            .background(bgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.symbol,
                            color = textColor,
                            fontSize = uiConfig.chipTextSizeSp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // [2. 타이머 & 컨텐츠]
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .verticalSpacing(uiConfig.gapChipsToTimerDp)
            ) { page ->
                val pageCategory = categories[page]

                // [기능 3] DB 시간 + 현재 세션 시간 합산 표시
                val savedTotalTime by viewModel.getTodayCategoryTotalTime(pageCategory.name).collectAsState(initial = 0L)
                val currentSessionTime = if (viewModel.activeCategoryName == pageCategory.name) viewModel.elapsedTime else 0L
                val displayTime = savedTotalTime + currentSessionTime

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // [타이머 원형 및 시간]
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(uiConfig.timerSizeDp)
                    ) {
                        CircularTimer(
                            elapsedTime = displayTime,
                            goalTime = if (pageCategory.goalTime > 0) pageCategory.goalTime else 3600,
                            textSize = 0.sp,
                            activeColor = Color.White,
                            inactiveColor = Color.White.copy(alpha = 0.2f),
                            textColor = Color.Transparent
                        )

                        // ----------------------------------------------------------------
                        // [디자인 수정] 목표 달성 체크 아이콘 (반투명, 크기 UP, 위치 UP)
                        // ----------------------------------------------------------------
                        val isGoalReached = pageCategory.goalTime > 0 && displayTime >= pageCategory.goalTime
                        if (isGoalReached) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Goal Achieved",
                                // [수정] 반투명 적용 (0.4f)
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    // [수정] 위로 더 이동 (-50dp -> -56dp)
                                    .offset(y = (-70).dp)
                                    // [수정] 크기 증가 (32dp -> 50dp)
                                    .size(55.dp)
                            )
                        }

                        val totalSeconds = displayTime
                        val minutes = (totalSeconds / 60).toString().padStart(2, '0')
                        val seconds = (totalSeconds % 60).toString().padStart(2, '0')

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontSize = uiConfig.timerTextSizeSp, letterSpacing = uiConfig.timerLetterSpacingSp)) {
                                    append(minutes)
                                }
                                withStyle(SpanStyle(fontSize = uiConfig.timerSpaceSizeSp)) {
                                    append(" ")
                                }
                                withStyle(SpanStyle(fontSize = uiConfig.timerTextSizeSp)) {
                                    append(":")
                                }
                                withStyle(SpanStyle(fontSize = uiConfig.timerSpaceSizeSp)) {
                                    append(" ")
                                }
                                withStyle(SpanStyle(fontSize = uiConfig.timerTextSizeSp, letterSpacing = uiConfig.timerLetterSpacingSp)) {
                                    append(seconds)
                                }
                            },
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.align(Alignment.Center)
                        )

                        val goalText = if (pageCategory.goalTime > 0) TimeUtils.formatTime(pageCategory.goalTime) else "Free"
                        Text(
                            text = goalText,
                            fontSize = uiConfig.goalTextSizeSp,
                            color = Color.White.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = uiConfig.gapTimeToGoalDp)
                        )
                    }

                    // [카테고리 이름]
                    Text(
                        text = pageCategory.name,
                        fontSize = uiConfig.categoryTextSizeSp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.verticalSpacing(uiConfig.gapTimerToCategoryDp)
                    )

                    // [버튼]
                    Button(
                        onClick = {
                            val isRunningThis = viewModel.isRunning && viewModel.activeCategoryName == pageCategory.name
                            if (isRunningThis) viewModel.pauseTimer() else viewModel.startTimer(pageCategory.name)
                        },
                        modifier = Modifier
                            .verticalSpacing(uiConfig.gapCategoryToButtonDp)
                            .width(uiConfig.buttonWidthDp)
                            .height(uiConfig.buttonHeightDp),
                        shape = RoundedCornerShape(100.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = currentCategory.color
                        ),
                        elevation = null,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val isRunningThis = viewModel.isRunning && viewModel.activeCategoryName == pageCategory.name

                            Icon(
                                imageVector = if (isRunningThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(uiConfig.buttonIconSizeDp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRunningThis) "PAUSE" else "START",
                                fontSize = uiConfig.buttonTextSizeSp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

fun Modifier.verticalSpacing(space: Dp) = this.layout { measurable, constraints ->
    val spacePx = space.roundToPx()
    val placeable = measurable.measure(constraints)
    val layoutHeight = (placeable.height + spacePx).coerceAtLeast(0)
    layout(placeable.width, layoutHeight) {
        placeable.placeRelative(0, spacePx)
    }
}