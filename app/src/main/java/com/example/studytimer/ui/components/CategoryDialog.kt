package com.example.studytimer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.studytimer.R
import com.example.studytimer.ui.viewmodel.Category
import com.example.studytimer.ui.theme.*

@Composable
fun CategoryDialog(
    category: Category? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, Color) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var symbol by remember { mutableStateOf(category?.symbol ?: "") }
    var goalMinutes by remember { mutableStateOf(if (category != null && category.goalTime > 0) (category.goalTime / 60).toString() else "") }
    var selectedColor by remember { mutableStateOf(category?.color ?: ThemeStudy) }

    val colors = listOf(ThemeStudy, ThemeWork, ThemeReading, ThemeRest, Color(0xFF9575CD), Color(0xFF4DD0E1), Color(0xFFFF8A65))

    // [추가] 폰트 설정
    val studyFont = FontFamily(Font(R.font.study_font))

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. 헤더
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (category == null) "Add Category" else "Edit Category",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. 제목 입력
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Title", fontSize = 12.sp, color = SageGreen, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    SlimTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "ex) Spanish",
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = studyFont // [적용] 폰트 전달
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. 심볼 + 미리보기
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Symbol 입력
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Symbol (1 char)", fontSize = 12.sp, color = SageGreen, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        SlimTextField(
                            value = symbol,
                            onValueChange = { if (it.length <= 1) symbol = it },
                            placeholder = "ex) S",
                            modifier = Modifier.fillMaxWidth(),
                            fontFamily = studyFont // [적용] 폰트 전달
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // 미리보기
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(selectedColor),
                            contentAlignment = Alignment.Center
                        ) {
                            val previewSymbol = if (symbol.isNotEmpty()) symbol else name.take(1)
                            Text(
                                text = previewSymbol,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = studyFont // [적용] 미리보기에도 폰트 적용
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4. 목표 시간
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Goal (min)", fontSize = 12.sp, color = SageGreen, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    SlimTextField(
                        value = goalMinutes,
                        onValueChange = { if (it.all { char -> char.isDigit() }) goalMinutes = it },
                        placeholder = "ex) 90",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = studyFont // [적용] 폰트 전달
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 5. 색상 선택
                Text("Color Theme", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedColor == color) 2.dp else 0.dp,
                                    color = if (selectedColor == color) Color.Gray else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 6. 버튼
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (category != null && onDelete != null) {
                        Button(
                            onClick = onDelete,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color.Red),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            elevation = null
                        ) {
                            Text("Delete", fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            val time = (goalMinutes.toLongOrNull() ?: 0) * 60
                            onConfirm(name, symbol, time, selectedColor)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (category == null) "Add" else "Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// [수정] fontFamily 파라미터를 추가하여 입력 텍스트에 폰트 적용
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlimTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    fontFamily: FontFamily? = null // [추가] 폰트 파라미터
) {
    val interactionSource = remember { MutableInteractionSource() }
    val enabled = true
    val singleLine = true

    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        cursorColor = SageGreen,
        focusedBorderColor = SageGreen,
        unfocusedBorderColor = Color.LightGray
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        interactionSource = interactionSource,
        enabled = enabled,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        textStyle = TextStyle(
            fontFamily = fontFamily, // [적용] 전달받은 폰트 사용
            fontSize = 14.sp,
            color = Color.Black,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        ),
        cursorBrush = SolidColor(SageGreen),
        decorationBox = { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = {
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = Color.Gray.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                },
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = VisualTransformation.None,
                interactionSource = interactionSource,
                isError = false,
                label = null,
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp),
                colors = colors,
                container = {
                    OutlinedTextFieldDefaults.ContainerBox(
                        enabled = enabled,
                        isError = false,
                        interactionSource = interactionSource,
                        colors = colors,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            )
        }
    )
}