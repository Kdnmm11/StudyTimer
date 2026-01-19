package com.example.studytimer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studytimer.utils.TimeUtils
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun CircularTimer(
    elapsedTime: Long,
    goalTime: Long,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    activeColor: Color = Color.White,
    inactiveColor: Color = Color.Black.copy(alpha = 0.1f),
    textColor: Color = Color.White,
    textSize: TextUnit = 60.sp,        // 추가됨
    letterSpacing: TextUnit = 0.sp     // 추가됨
) {
    val progress = if (goalTime > 0) min(elapsedTime.toFloat() / goalTime.toFloat(), 1f) else 0f
    val sweepAngle = 360f * progress

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.size(280.dp)) { // Canvas 크기는 부모 Box에 맞춤 (matchParent)
            val diameter = size.minDimension
            val radius = diameter / 2
            val strokePx = strokeWidth.toPx()

            // 1. 배경 원
            drawCircle(
                color = inactiveColor,
                style = Stroke(width = strokePx)
            )

            // 2. 진행 원
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                size = Size(diameter, diameter),
                topLeft = Offset(0f, 0f)
            )

            // 3. Knob
            val angleInDegrees = sweepAngle - 90
            val angleInRadians = Math.toRadians(angleInDegrees.toDouble())
            val knobX = (radius + radius * cos(angleInRadians)).toFloat()
            val knobY = (radius + radius * sin(angleInRadians)).toFloat()

            drawCircle(
                color = activeColor,
                radius = strokePx * 1.5f,
                center = Offset(knobX, knobY)
            )
        }

        // 중앙 텍스트 (크기, 자간 조절 가능)
        Text(
            text = TimeUtils.formatTime(elapsedTime),
            fontSize = textSize,
            letterSpacing = letterSpacing,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}