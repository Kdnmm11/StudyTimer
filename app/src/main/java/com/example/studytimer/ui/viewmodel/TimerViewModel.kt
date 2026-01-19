package com.example.studytimer.ui.viewmodel

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.data.local.StudyRecord
import com.example.studytimer.data.repository.StudyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TimerViewModel(private val repository: StudyRepository) : ViewModel() {

    // 흐른 시간 (0초부터 시작) - UI 표시용
    private val _elapsedTime = mutableLongStateOf(0L)
    val elapsedTime: Long get() = _elapsedTime.longValue

    // 목표 시간 (설정값, 예: 25분) - 게이지 계산용
    private val _goalTime = mutableLongStateOf(60 * 25L)
    val goalTime: Long get() = _goalTime.longValue

    // 타이머 작동 여부
    private val _isRunning = mutableStateOf(false)
    val isRunning: Boolean get() = _isRunning.value

    private var timerJob: Job? = null
    private var startTimeMillis: Long = 0

    // 타이머 시작/재개
    fun startTimer() {
        if (_isRunning.value) return

        if (startTimeMillis == 0L) {
            startTimeMillis = System.currentTimeMillis()
        }

        _isRunning.value = true
        timerJob = viewModelScope.launch {
            while (true) { // 무한 루프 (목표 시간을 넘겨도 계속 갈 수 있게)
                delay(1000L)
                _elapsedTime.longValue += 1 // 1초씩 증가
            }
        }
    }

    // 타이머 일시정지
    fun pauseTimer() {
        _isRunning.value = false
        timerJob?.cancel()
    }

    // 종료 및 저장 (뒤로가기 시 호출 등)
    fun finishTimer(category: String) {
        pauseTimer()
        val duration = _elapsedTime.longValue

        if (duration > 0) {
            saveRecord(category, duration)
        }

        // 초기화
        _elapsedTime.longValue = 0
        startTimeMillis = 0
    }

    private fun saveRecord(category: String, duration: Long) {
        viewModelScope.launch {
            val currentDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            val record = StudyRecord(
                category = category,
                startTime = startTimeMillis,
                endTime = System.currentTimeMillis(),
                durationSeconds = duration,
                date = currentDate
            )
            repository.saveRecord(record)
        }
    }

    // 목표 시간 설정 (설정만 하고 흐른 시간은 0으로)
    fun setGoalTime(minutes: Long) {
        pauseTimer()
        _goalTime.longValue = minutes * 60
        _elapsedTime.longValue = 0
    }
}