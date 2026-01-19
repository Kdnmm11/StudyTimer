package com.example.studytimer.ui.timer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class UiConfig {
    // [0. 뒤로가기 버튼]
    var backButtonTopPadding by mutableFloatStateOf(0f)
    var backButtonSidePadding by mutableFloatStateOf(0f)

    // [1. 상단 카테고리 칩]
    var chipTopPadding by mutableFloatStateOf(27f)
    var chipSize by mutableFloatStateOf(40f)
    var chipSpacing by mutableFloatStateOf(17f)
    var chipTextSize by mutableFloatStateOf(17f)

    // [2. 타이머 위치 및 크기]
    var gapChipsToTimer by mutableFloatStateOf(200f)
    var timerSize by mutableFloatStateOf(280f)

    // [3. 타이머 내부 텍스트]
    var timerTextSize by mutableFloatStateOf(70f) // 숫자 & 콜론 크기 (70)
    var timerLetterSpacing by mutableFloatStateOf(4f)

    // [NEW] 숫자와 콜론 사이의 '공백' 크기 (30)
    var timerSpaceSize by mutableFloatStateOf(30f)

    // [3-1. 목표 시간]
    var gapTimeToGoal by mutableFloatStateOf(60f)
    var goalTextSize by mutableFloatStateOf(30f)

    // [4. 카테고리 이름]
    var gapTimerToCategory by mutableFloatStateOf(69f)
    var categoryTextSize by mutableFloatStateOf(29f)

    // [5. 재생 버튼]
    var gapCategoryToButton by mutableFloatStateOf(52f)
    var buttonWidth by mutableFloatStateOf(142f)
    var buttonHeight by mutableFloatStateOf(65f)
    var buttonIconSize by mutableFloatStateOf(34f)
    var buttonTextSize by mutableFloatStateOf(23f)


    // --- 변환 헬퍼 ---
    val backButtonTopPaddingDp: Dp get() = backButtonTopPadding.dp
    val backButtonSidePaddingDp: Dp get() = backButtonSidePadding.dp

    val chipTopPaddingDp: Dp get() = chipTopPadding.dp
    val chipSizeDp: Dp get() = chipSize.dp
    val chipSpacingDp: Dp get() = chipSpacing.dp
    val chipTextSizeSp: TextUnit get() = chipTextSize.sp

    val gapChipsToTimerDp: Dp get() = gapChipsToTimer.dp
    val timerSizeDp: Dp get() = timerSize.dp

    val timerTextSizeSp: TextUnit get() = timerTextSize.sp
    val timerLetterSpacingSp: TextUnit get() = timerLetterSpacing.sp

    // 공백 크기 변환
    val timerSpaceSizeSp: TextUnit get() = timerSpaceSize.sp

    val gapTimeToGoalDp: Dp get() = gapTimeToGoal.dp
    val goalTextSizeSp: TextUnit get() = goalTextSize.sp

    val gapTimerToCategoryDp: Dp get() = gapTimerToCategory.dp
    val categoryTextSizeSp: TextUnit get() = categoryTextSize.sp

    val gapCategoryToButtonDp: Dp get() = gapCategoryToButton.dp
    val buttonWidthDp: Dp get() = buttonWidth.dp
    val buttonHeightDp: Dp get() = buttonHeight.dp
    val buttonIconSizeDp: Dp get() = buttonIconSize.dp
    val buttonTextSizeSp: TextUnit get() = buttonTextSize.sp
}