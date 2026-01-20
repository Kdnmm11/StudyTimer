package com.example.studytimer.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.studytimer.ui.components.CategoryDialog
import com.example.studytimer.ui.navigation.Screen
import com.example.studytimer.ui.theme.*
import com.example.studytimer.ui.viewmodel.Category
import com.example.studytimer.ui.viewmodel.CategoryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    bottomPadding: Dp,
    categoryViewModel: CategoryViewModel = viewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var isEditMode by remember { mutableStateOf(false) }

    val categories = categoryViewModel.activeCategories
    val today = LocalDate.now()

    // UI 상태
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    // 카드 크기 계산 (유령 카드용)
    val cardWidthDp = (configuration.screenWidthDp.dp - 48.dp - 12.dp) / 2
    val cardHeightDp = 160.dp

    // 드래그 상태
    var draggingId by remember { mutableStateOf<Long?>(null) }
    var draggingOffset by remember { mutableStateOf(Offset.Zero) }

    // Today's Focus 계산
    var totalGoalTime = 0L
    var totalStudyTime = 0L
    categories.forEach { category ->
        val spent = categoryViewModel.getDailyStudyTime(category.id, today)
        totalGoalTime += category.goalTime
        totalStudyTime += spent
    }
    val progressPercent = if (totalGoalTime > 0) {
        (totalStudyTime.toFloat() / totalGoalTime.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PastelCream)
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .pointerInput(isEditMode) {
                    if (isEditMode) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { offset ->
                                val hitItem = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
                                    offset.x.toInt() in item.offset.x..(item.offset.x + item.size.width) &&
                                            offset.y.toInt() in item.offset.y..(item.offset.y + item.size.height)
                                }

                                if (hitItem != null) {
                                    val categoryId = hitItem.key as? Long
                                    // 실제 카테고리인지 확인
                                    if (categoryId != null && categories.any { it.id == categoryId }) {
                                        draggingId = categoryId
                                        draggingOffset = Offset(hitItem.offset.x.toFloat(), hitItem.offset.y.toFloat())
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                draggingOffset += dragAmount

                                val currentId = draggingId ?: return@detectDragGesturesAfterLongPress

                                val cardW = with(density) { cardWidthDp.toPx() }
                                val cardH = with(density) { cardHeightDp.toPx() }
                                val centerX = draggingOffset.x + cardW / 2
                                val centerY = draggingOffset.y + cardH / 2

                                val targetItem = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
                                    centerX.toInt() in item.offset.x..(item.offset.x + item.size.width) &&
                                            centerY.toInt() in item.offset.y..(item.offset.y + item.size.height)
                                }

                                if (targetItem != null) {
                                    val targetId = targetItem.key as? Long
                                    if (targetId != null && targetId != currentId) {
                                        val fromIndex = categories.indexOfFirst { it.id == currentId }
                                        val toIndex = categories.indexOfFirst { it.id == targetId }

                                        if (fromIndex != -1 && toIndex != -1) {
                                            categoryViewModel.moveCategory(fromIndex, toIndex)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                }

                                val viewportEnd = gridState.layoutInfo.viewportEndOffset
                                val scrollThreshold = 150f
                                val scrollAmount = when {
                                    draggingOffset.y < scrollThreshold -> -15f
                                    draggingOffset.y > viewportEnd - scrollThreshold -> 15f
                                    else -> 0f
                                }
                                if (scrollAmount != 0f) {
                                    scope.launch { gridState.scrollBy(scrollAmount) }
                                }
                            },
                            onDragEnd = { draggingId = null },
                            onDragCancel = { draggingId = null }
                        )
                    }
                },
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = 10.dp,
                bottom = bottomPadding + 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 헤더
            item(span = { GridItemSpan(2) }) { Column { Spacer(modifier = Modifier.height(10.dp)); HomeHeader() } }
            item(span = { GridItemSpan(2) }) { Spacer(modifier = Modifier.height(20.dp)) }
            item(span = { GridItemSpan(2) }) { Text(text = "Today's Focus", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black) }
            item(span = { GridItemSpan(2) }) { BigStatusCard(progress = progressPercent) }
            item(span = { GridItemSpan(2) }) { Spacer(modifier = Modifier.height(20.dp)) }

            // 카테고리 헤더
            item(span = { GridItemSpan(2) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Categories", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // 편집 모드 버튼
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isEditMode) SageGreen.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { isEditMode = !isEditMode },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Settings, "Edit Mode", tint = if (isEditMode) SageGreen else Color.Gray, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        // 추가 버튼
                        Box(
                            modifier = Modifier
                                .offset(x = (-3).dp, y = (-0.7).dp)
                                .size(30.2.dp)
                                .background(Color.Transparent, CircleShape)
                                .clickable { selectedCategory = null; showDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(11.7.dp)) {
                                drawLine(color = Color.Gray, start = Offset(0f, size.height/2), end = Offset(size.width, size.height/2), strokeWidth = 4.3.dp.toPx(), cap = StrokeCap.Round)
                                drawLine(color = Color.Gray, start = Offset(size.width/2, 0f), end = Offset(size.width/2, size.height), strokeWidth = 4.3.dp.toPx(), cap = StrokeCap.Round)
                            }
                        }
                    }
                }
            }

            // 진짜 아이템들
            itemsIndexed(
                items = categories,
                key = { _, category -> category.id }
            ) { index, category ->
                val spentTime = categoryViewModel.getDailyStudyTime(category.id, today)
                val isDraggingThis = (draggingId == category.id)

                Box(
                    modifier = Modifier
                        .alpha(if (isDraggingThis) 0f else 1f)
                        .animateItemPlacement(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                ) {
                    GridTaskCard(
                        category = category,
                        spentTime = spentTime,
                        isEditMode = isEditMode,
                        onClick = {
                            if (isEditMode) {
                                selectedCategory = category
                                showDialog = true
                            } else {
                                categoryViewModel.currentCategoryIndex = index
                                navController.navigate(Screen.Timer.route)
                            }
                        }
                    )
                }
            }
        }

        // 유령 카드
        if (draggingId != null) {
            val movingCategory = categories.find { it.id == draggingId }
            if (movingCategory != null) {
                val spentTime = categoryViewModel.getDailyStudyTime(movingCategory.id, today)

                GridTaskCard(
                    category = movingCategory,
                    spentTime = spentTime,
                    isEditMode = true,
                    onClick = {},
                    modifier = Modifier
                        .width(cardWidthDp)
                        .height(160.dp)
                        .offset { IntOffset(draggingOffset.x.roundToInt(), draggingOffset.y.roundToInt()) }
                        .shadow(16.dp, RoundedCornerShape(20.dp))
                        .graphicsLayer {
                            scaleX = 1.1f
                            scaleY = 1.1f
                            alpha = 0.95f
                        }
                )
            }
        }

        if (showDialog) {
            CategoryDialog(
                category = selectedCategory,
                onDismiss = { showDialog = false },
                onConfirm = { name, symbol, time, color ->
                    if (selectedCategory == null) {
                        categoryViewModel.addCategory(name, symbol, time, color)
                    } else {
                        categoryViewModel.updateCategory(selectedCategory!!, name, symbol, time, color)
                    }
                    showDialog = false
                },
                onDelete = {
                    selectedCategory?.let { categoryViewModel.deleteCategory(it) }
                    showDialog = false
                }
            )
        }
    }
}

// HomeHeader
@Composable
fun HomeHeader() {
    val currentHour = remember { LocalTime.now().hour }
    val greeting = remember(currentHour) {
        when (currentHour) {
            in 5..11 -> "Good Morning,"
            in 12..16 -> "Good Afternoon,"
            in 17..20 -> "Good Evening,"
            else -> "Good Night,"
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = greeting, fontSize = 14.sp, color = TextGray)
            Text(text = "Hyun", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = SageGreen)
        }
        Box(
            modifier = Modifier.size(48.dp).border(1.dp, Color.LightGray, CircleShape).clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Notifications, contentDescription = null, tint = TextGray)
        }
    }
}

// BigStatusCard
@Composable
fun BigStatusCard(progress: Float) {
    val percentText = (progress * 100).toInt()

    val motivationText = when {
        progress == 0f -> "Let's start!"
        progress < 0.3f -> "Good start!"
        progress < 0.7f -> "Keep going!"
        progress < 1f -> "Almost there!"
        else -> "Goal Achieved!"
    }

    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SageGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Daily Goal", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$percentText%", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = motivationText, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.Filled.CheckCircle, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(80.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GridTaskCard(
    category: Category,
    spentTime: Long,
    isEditMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColor = if (isEditMode) category.color.copy(alpha = 0.4f) else category.color.copy(alpha = 0.2f)
    val borderStroke = if (isEditMode) BorderStroke(2.dp, SageGreen.copy(alpha = 0.5f)) else null

    // [수정] 목표 달성 여부 체크
    val isCompleted = category.goalTime > 0 && spentTime >= category.goalTime

    Card(
        modifier = modifier
            .height(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isEditMode) 2.dp else 0.dp),
        border = borderStroke
    ) {
        // [수정] Box로 감싸서 아이콘을 겹쳐 올릴 수 있게 함
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. 기존 내용 (Column)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = category.color, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(text = category.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = category.color)

                    val spentMin = spentTime / 60
                    val goalMin = category.goalTime / 60
                    val timeText = if (category.goalTime > 0) "$spentMin m / $goalMin m" else "$spentMin m / Free"

                    Text(
                        text = timeText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = category.color.copy(alpha = 0.7f)
                    )
                }
            }

            // 2. [신규] 완료 체크 아이콘 (오른쪽 중앙)
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Completed",
                    tint = category.color.copy(alpha = 0.4f), // 카테고리 색상에 맞춰 은은하게
                    modifier = Modifier
                        .align(Alignment.CenterEnd) // 오른쪽 중앙 정렬
                        .padding(end = 8.dp) // 약간의 여백
                        .size(50.dp) // 적당히 큰 사이즈
                )
            }
        }
    }
}