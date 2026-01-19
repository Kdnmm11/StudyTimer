package com.example.studytimer.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.studytimer.ui.components.CategoryDialog
import com.example.studytimer.ui.navigation.Screen
import com.example.studytimer.ui.theme.*
import com.example.studytimer.ui.viewmodel.Category
import com.example.studytimer.ui.viewmodel.CategoryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(
    navController: NavController,
    bottomPadding: Dp,
    categoryViewModel: CategoryViewModel = viewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    // [핵심 수정] 삭제되지 않은 '활성 카테고리'만 가져옴
    val categories = categoryViewModel.activeCategories

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PastelCream)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = 10.dp,
                bottom = bottomPadding + 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 상단 여백
            item(span = { GridItemSpan(2) }) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    HomeHeader()
                }
            }

            item(span = { GridItemSpan(2) }) { Spacer(modifier = Modifier.height(20.dp)) }

            // Today's Focus
            item(span = { GridItemSpan(2) }) {
                Text(text = "Today's Focus", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
            item(span = { GridItemSpan(2) }) { BigStatusCard() }
            item(span = { GridItemSpan(2) }) { Spacer(modifier = Modifier.height(20.dp)) }

            // Categories Header
            item(span = { GridItemSpan(2) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Categories", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                    // 추가 버튼
                    Box(
                        modifier = Modifier
                            .offset(x = (-3).dp, y = (-0.7).dp)
                            .size(30.2.dp)
                            .border(1.5.dp, Color.LightGray, CircleShape)
                            .background(Color.Transparent, CircleShape)
                            .clickable {
                                selectedCategory = null
                                showDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(11.7.dp)) {
                            drawLine(
                                color = Color.Gray,
                                start = Offset(0f, size.height / 2),
                                end = Offset(size.width, size.height / 2),
                                strokeWidth = 4.3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.Gray,
                                start = Offset(size.width / 2, 0f),
                                end = Offset(size.width / 2, size.height),
                                strokeWidth = 4.3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // [수정] categories 변수(activeCategories) 사용
            itemsIndexed(categories) { index, category ->
                GridTaskCard(
                    category = category,
                    onClick = {
                        categoryViewModel.currentCategoryIndex = index
                        navController.navigate(Screen.Timer.route)
                    },
                    onLongClick = {
                        selectedCategory = category
                        showDialog = true
                    }
                )
            }
        }

        // 팝업 다이얼로그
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
                    // [참고] ViewModel 내부에서 Soft Delete 처리됨
                    selectedCategory?.let { categoryViewModel.deleteCategory(it) }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "Good Morning,", fontSize = 14.sp, color = TextGray)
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

@Composable
fun BigStatusCard() {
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
                Text(text = "85%", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Keep going", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.Outlined.CheckCircle, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(80.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GridTaskCard(
    category: Category,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .height(160.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = category.color.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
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

                val timeText = if (category.goalTime > 0) "${category.goalTime / 60}m left" else "Free"
                Text(text = timeText, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = category.color.copy(alpha = 0.7f))
            }
        }
    }
}