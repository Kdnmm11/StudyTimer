package com.example.studytimer.ui.timer

import android.content.Context
import android.os.PowerManager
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studytimer.ui.components.CircularTimer
import com.example.studytimer.ui.viewmodel.AppViewModelProvider
import com.example.studytimer.ui.viewmodel.CategoryViewModel
import com.example.studytimer.ui.viewmodel.TimerViewModel
import com.example.studytimer.utils.TimeUtils

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TimerScreen(
    navController: NavController,
    viewModel: TimerViewModel = viewModel(factory = AppViewModelProvider.Factory),
    categoryViewModel: CategoryViewModel = viewModel()
) {
    // [핵심 수정] 삭제되지 않은 '활성 카테고리'만 사용
    val categories = categoryViewModel.activeCategories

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

    // 배경색 연하게 (0.85 투명도)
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
            // [0. 뒤로가기 버튼]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalSpacing(uiConfig.backButtonTopPaddingDp)
                    .padding(start = uiConfig.backButtonSidePaddingDp),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = {
                    // [핵심 추가] 뒤로가기 시 공부 시간 저장
                    if (viewModel.elapsedTime > 0) {
                        categoryViewModel.saveStudyRecord(
                            categoryId = currentCategory.id,
                            seconds = viewModel.elapsedTime
                        )
                    }

                    viewModel.finishTimer(currentCategory.name)
                    navController.popBackStack()
                }) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                }
            }

            // [1. 상단 칩]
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
                            elapsedTime = viewModel.elapsedTime,
                            goalTime = if (pageCategory.goalTime > 0) pageCategory.goalTime else 3600,
                            textSize = 0.sp,
                            activeColor = Color.White,
                            inactiveColor = Color.White.copy(alpha = 0.2f),
                            textColor = Color.Transparent
                        )

                        val totalSeconds = viewModel.elapsedTime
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

                    // [카테고리 이름] - Bold 적용됨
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
                            if (viewModel.isRunning) viewModel.pauseTimer() else viewModel.startTimer()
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
                            Icon(
                                imageVector = if (viewModel.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(uiConfig.buttonIconSizeDp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (viewModel.isRunning) "PAUSE" else "START",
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