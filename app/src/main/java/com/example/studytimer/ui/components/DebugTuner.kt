package com.example.studytimer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studytimer.ui.timer.UiConfig
import kotlin.math.roundToInt

@Composable
fun DebugTuner(
    config: UiConfig,
    modifier: Modifier = Modifier
) {
    // 튜너 창 위치
    var offsetX by remember { mutableFloatStateOf(50f) }
    var offsetY by remember { mutableFloatStateOf(100f) }

    Card(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .width(280.dp)
            .height(400.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.9f))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "🎨 UI Tuner",
                color = Color.Green,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 0. Back Button
            TunerHeader("0. 뒤로가기 버튼")
            TunerControl("상단 위치", config.backButtonTopPadding, 0f..150f) { config.backButtonTopPadding = it }
            TunerControl("좌측 위치", config.backButtonSidePadding, 0f..100f) { config.backButtonSidePadding = it }

            // 1. Chips Section
            TunerHeader("1. 상단 칩 (Category)")
            TunerControl("세로 위치", config.chipTopPadding, -50f..200f) { config.chipTopPadding = it }
            TunerControl("칩 크기", config.chipSize, 20f..80f) { config.chipSize = it }
            TunerControl("칩 간격", config.chipSpacing, 0f..50f) { config.chipSpacing = it }
            TunerControl("칩 글자", config.chipTextSize, 10f..30f) { config.chipTextSize = it }

            // 2. Timer Section
            TunerHeader("2. 타이머 (Timer)")
            TunerControl("세로 위치", config.gapChipsToTimer, -50f..200f) { config.gapChipsToTimer = it }
            TunerControl("전체 크기", config.timerSize, 100f..400f) { config.timerSize = it }

            // 3. Timer Text Section
            TunerHeader("3. 타이머 내부 글자")
            TunerControl("시간 크기", config.timerTextSize, 30f..120f) { config.timerTextSize = it }
            TunerControl("시간 자간", config.timerLetterSpacing, -5f..20f) { config.timerLetterSpacing = it }
            TunerControl("목표시간 간격", config.gapTimeToGoal, 0f..50f) { config.gapTimeToGoal = it }
            TunerControl("목표시간 크기", config.goalTextSize, 10f..40f) { config.goalTextSize = it }

            // 4. Category Name
            TunerHeader("4. 카테고리 이름")
            TunerControl("세로 위치", config.gapTimerToCategory, -50f..100f) { config.gapTimerToCategory = it }
            TunerControl("글자 크기", config.categoryTextSize, 10f..50f) { config.categoryTextSize = it }

            // 5. Button Section
            TunerHeader("5. 재생 버튼")
            TunerControl("세로 위치", config.gapCategoryToButton, -50f..150f) { config.gapCategoryToButton = it }
            TunerControl("너비", config.buttonWidth, 50f..300f) { config.buttonWidth = it }
            TunerControl("높이", config.buttonHeight, 30f..100f) { config.buttonHeight = it }
            TunerControl("아이콘 크기", config.buttonIconSize, 10f..50f) { config.buttonIconSize = it }
            TunerControl("글자 크기", config.buttonTextSize, 10f..30f) { config.buttonTextSize = it }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun TunerHeader(title: String) {
    Column {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = title, color = Color(0xFFFFA500), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Divider(color = Color.Gray, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
    }
}

@Composable
fun TunerControl(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = String.format("%.0f", value),
                color = Color.Cyan,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.Green,
                activeTrackColor = Color.Green,
                inactiveTrackColor = Color.Gray
            ),
            modifier = Modifier.height(20.dp)
        )
    }
}