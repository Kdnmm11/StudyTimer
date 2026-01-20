package com.example.studytimer.ui.history

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studytimer.ui.theme.*
import com.example.studytimer.ui.viewmodel.AppViewModelProvider
import com.example.studytimer.ui.viewmodel.Category
import com.example.studytimer.ui.viewmodel.CategoryViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// [색상 정의]
val SoftRed = Color(0xFFFF8A80)
val SoftBlue = Color(0xFF90CAF9)
val SoftGray = Color(0xFFF5F5F5)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HistoryScreen(
    // [수정] Factory 사용
    categoryViewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val today = remember { LocalDate.now() }
    var selectedDate by remember { mutableStateOf(today) }

    // [신규] 날짜 선택 시 DB 데이터 로드
    LaunchedEffect(selectedDate) {
        categoryViewModel.loadHistoryData(selectedDate)
    }

    // 모든 카테고리 가져오기
    val allCategories = categoryViewModel.allCategories

    // 선택된 날짜에 표시할 카테고리 필터링
    val categoriesToShow = allCategories.filter { category ->
        val studyTime = categoryViewModel.getDailyStudyTime(category.id, selectedDate)
        val hasRecord = studyTime > 0
        val isActiveAtThatTime = !category.isDeleted && !selectedDate.isBefore(category.createdAt)

        hasRecord || isActiveAtThatTime
    }

    val completedCount = categoriesToShow.count { category ->
        val spent = categoryViewModel.getDailyStudyTime(category.id, selectedDate)
        category.goalTime > 0 && spent >= category.goalTime
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // 상단 달력
        ExpandableCalendar(
            selectedDate = selectedDate,
            onDateSelected = { selectedDate = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 중간 리스트 헤더
        Text(
            text = "Activity Details",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp),
            color = Color.Black
        )
        Text(
            text = "Tap a card to see weekly analysis",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 리스트 본문
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(categoriesToShow) { category ->
                val spentTime = categoryViewModel.getDailyStudyTime(category.id, selectedDate)

                // 주간 데이터 로드 (비동기)
                var weeklyData by remember { mutableStateOf<List<Pair<LocalDate, Long>>>(emptyList()) }
                LaunchedEffect(category, selectedDate) {
                    weeklyData = categoryViewModel.getWeeklyStudyData(category.id, selectedDate)
                }

                ExpandableActivityCard(
                    category = category,
                    spentTime = spentTime,
                    weeklyData = weeklyData
                )
            }
        }

        // 하단 요약
        DailySummaryBox(
            totalTasks = categoriesToShow.size,
            completedTasks = completedCount
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

// --- 달력 컴포넌트 ---

@Composable
fun WeeklyDayHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val days = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
        days.forEachIndexed { index, day ->
            val dayColor = when (index) {
                0 -> SoftRed; 6 -> SoftBlue; else -> Color.Gray
            }
            Text(text = day, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = dayColor, modifier = Modifier.width(40.dp), textAlign = TextAlign.Center)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DayCell(date: LocalDate, isSelected: Boolean, isToday: Boolean, onDateSelected: (LocalDate) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDateSelected(date) }
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(32.dp).clip(CircleShape).background(if (isSelected) SageGreen else if (isToday) SageGreen.copy(alpha = 0.1f) else Color.Transparent)
        ) {
            Text(text = date.dayOfMonth.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
        }
        if (isToday && !isSelected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(SageGreen))
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ExpandableCalendar(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var currentMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }

    LaunchedEffect(expanded) {
        if (!expanded) { currentMonth = YearMonth.from(selectedDate) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 8.dp)
        ) {
            // 왼쪽 화살표
            if (expanded) {
                IconButton(
                    onClick = { currentMonth = currentMonth.minusMonths(1) },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Prev", tint = Color.Gray)
                }
            }

            // 제목 + 토글 버튼 (중앙)
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 밸런스용 투명 아이콘
                Icon(Icons.Filled.KeyboardArrowDown, null, tint = Color.Transparent, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${currentMonth.year}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Toggle",
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }

            // 오른쪽 화살표
            if (expanded) {
                IconButton(
                    onClick = { currentMonth = currentMonth.plusMonths(1) },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next", tint = Color.Gray)
                }
            }
        }

        WeeklyDayHeader()

        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                if (targetState) (expandVertically(expandFrom = Alignment.Top) + fadeIn()).togetherWith(shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut())
                else (expandVertically(expandFrom = Alignment.Top) + fadeIn()).togetherWith(shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut())
            },
            label = "CalendarAnimation"
        ) { isExpanded ->
            if (isExpanded) {
                MonthlyGrid(yearMonth = currentMonth, selectedDate = selectedDate, onDateSelected = { onDateSelected(it); expanded = false })
            } else {
                WeeklyStrip(selectedDate = selectedDate, onDateSelected = onDateSelected)
            }
        }

        if (expanded) Divider(color = SoftGray, thickness = 1.dp, modifier = Modifier.padding(top = 8.dp))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MonthlyGrid(yearMonth: YearMonth, selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOfMonth = yearMonth.atDay(1)
    val dayOfWeekOffset = firstDayOfMonth.dayOfWeek.value % 7
    val totalCells = dayOfWeekOffset + daysInMonth
    val gridItems = (0 until totalCells).map { index ->
        if (index < dayOfWeekOffset) null else firstDayOfMonth.plusDays((index - dayOfWeekOffset).toLong())
    }
    val weeks = gridItems.chunked(7)

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                week.forEach { date ->
                    if (date != null) DayCell(date = date, isSelected = date == selectedDate, isToday = date == LocalDate.now(), onDateSelected = onDateSelected)
                    else Spacer(modifier = Modifier.width(40.dp))
                }
                repeat(7 - week.size) { Spacer(modifier = Modifier.width(40.dp)) }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyStrip(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val dayOfWeek = selectedDate.dayOfWeek.value
    val daysToSubtract = if (dayOfWeek == 7) 0 else dayOfWeek
    val startOfWeek = selectedDate.minusDays(daysToSubtract.toLong())
    val weekDates = (0..6).map { startOfWeek.plusDays(it.toLong()) }
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        weekDates.forEach { date -> DayCell(date = date, isSelected = date == selectedDate, isToday = date == LocalDate.now(), onDateSelected = onDateSelected) }
    }
}

// --- 카드 및 그래프 ---

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ExpandableActivityCard(
    category: Category,
    spentTime: Long,
    weeklyData: List<Pair<LocalDate, Long>>
) {
    var isExpanded by remember { mutableStateOf(false) }
    val progress = if (category.goalTime > 0) (spentTime.toFloat() / category.goalTime).coerceIn(0f, 1f) else 0f
    val isCompleted = category.goalTime > 0 && spentTime >= category.goalTime

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftGray),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth().clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 기본 정보 Row
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(category.color), contentAlignment = Alignment.Center) {
                        Text(text = category.symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = category.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                }
                if (isCompleted) Icon(Icons.Filled.CheckCircle, "Completed", tint = SageGreen, modifier = Modifier.size(24.dp))
                else Text(text = "${(progress * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(12.dp))

            // 시간 텍스트 Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                // [수정] 실제 공부 시간 그대로 표시 (초과해도 잘리지 않음)
                Text(text = formatSecondsToMin(spentTime), fontSize = 12.sp, color = SageGreen, fontWeight = FontWeight.Bold)
                Text(text = formatSecondsToMin(category.goalTime), fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(6.dp))

            // 프로그레스 바
            LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = category.color, trackColor = Color.White)

            // 확장 영역 (그래프)
            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = Color.White, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Weekly Analysis", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))

                    WeeklyBarChart(categoryColor = category.color, weeklyData = weeklyData)
                }
            }
        }
    }
}

// [수정] 0분이어도 표시되도록 수정
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyBarChart(
    categoryColor: Color,
    weeklyData: List<Pair<LocalDate, Long>>
) {
    val maxTime = weeklyData.maxOfOrNull { it.second }?.toFloat() ?: 1f
    val today = LocalDate.now()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        weeklyData.forEach { (date, seconds) ->
            val isToday = date == today
            val barAlpha = if (isToday) 1.0f else 0.3f
            val fillFraction = if (maxTime > 0) (seconds / maxTime).coerceIn(0.1f, 1f) else 0.1f
            val minutes = seconds / 60

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.fillMaxHeight()
            ) {
                // [수정] 조건 없이 항상 숫자 표시
                Text(
                    text = "$minutes", // 숫자만 표시
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))

                // 막대 그래프
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .weight(1f, fill = false)
                        .fillMaxHeight(fraction = fillFraction)
                        .clip(RoundedCornerShape(4.dp))
                        .background(categoryColor.copy(alpha = barAlpha))
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 요일 라벨
                Text(
                    text = date.dayOfWeek.name.take(1),
                    fontSize = 10.sp,
                    color = if (isToday) Color.Black else Color.Gray,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun DailySummaryBox(totalTasks: Int, completedTasks: Int) {
    Card(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), colors = CardDefaults.cardColors(containerColor = SageGreen), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(24.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(text = "Daily Summary", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                Text(text = "You completed", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = "$completedTasks", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "/$totalTasks", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 4.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Tasks", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

fun formatSecondsToMin(seconds: Long): String {
    val min = seconds / 60
    return "${min}m"
}