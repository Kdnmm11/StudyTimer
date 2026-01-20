package com.example.studytimer.ui.viewmodel

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.data.local.StudyRecord
import com.example.studytimer.data.repository.StudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TimerViewModel(private val repository: StudyRepository) : ViewModel() {

    // UI 표시용 흐른 시간 (초 단위)
    private val _elapsedTime = mutableLongStateOf(0L)
    val elapsedTime: Long get() = _elapsedTime.longValue

    // 버튼 아이콘 반응용 (즉시 변경됨)
    private val _isRunning = mutableStateOf(false)
    val isRunning: Boolean get() = _isRunning.value

    // 활성 카테고리 (즉시 변경됨)
    private val _activeCategoryName = mutableStateOf<String?>(null)
    val activeCategoryName: String? get() = _activeCategoryName.value

    private var timerJob: Job? = null

    // [수정] 정밀 계산을 위해 나노초 단위 사용
    private var startTimeNano: Long = 0L

    // 오늘 해당 카테고리 총 공부 시간 조회
    fun getTodayCategoryTotalTime(category: String): Flow<Long> {
        val currentDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        return repository.getTodayTotalTimeByCategory(currentDate, category)
            .map { it ?: 0L }
    }

    fun startTimer(categoryName: String) {
        if (_isRunning.value) return

        // 1. 카테고리 변경 시 이전 기록 저장 (동기화 이슈 방지)
        if (_activeCategoryName.value != null && _activeCategoryName.value != categoryName) {
            finishTimer(_activeCategoryName.value!!)
        }

        // 2. [핵심] UI 상태 '먼저' 업데이트 (터치하자마자 아이콘 바뀌게)
        _activeCategoryName.value = categoryName
        _isRunning.value = true

        // 3. 시작 기준점 설정 (나노초 단위)
        val currentNano = System.nanoTime()
        if (startTimeNano == 0L) {
            // 처음 시작: 현재 시간 - 이미 흐른 시간(나노초 변환)
            startTimeNano = currentNano - (_elapsedTime.longValue * 1_000_000_000L)
        } else {
            // 일시정지 후 재시작 시점 보정
            startTimeNano = currentNano - (_elapsedTime.longValue * 1_000_000_000L)
        }

        // 4. 타이머 루프 시작 (백그라운드)
        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                // [핵심] 딜레이 없이 계산 먼저 수행 (즉각 반응)
                val now = System.nanoTime()
                val newElapsedSeconds = (now - startTimeNano) / 1_000_000_000L

                // 시간이 변했을 때만 State 업데이트 (불필요한 렌더링 방지)
                if (newElapsedSeconds > _elapsedTime.longValue) {
                    _elapsedTime.longValue = newElapsedSeconds
                }

                // [핵심] 반응성을 위해 짧게 대기 (약 30프레임 속도)
                // 기존 100ms -> 30ms로 단축하여 딜레이 체감 제거
                delay(30L)
            }
        }
    }

    fun pauseTimer() {
        // 즉시 정지 상태로 변경
        _isRunning.value = false
        timerJob?.cancel()
        // startTimeNano는 초기화하지 않음 (이어하기 위해)
    }

    fun finishTimer(category: String) {
        pauseTimer()
        val duration = _elapsedTime.longValue

        if (duration > 0) {
            saveRecord(category, duration)
        }

        // 완전 초기화
        _elapsedTime.longValue = 0
        startTimeNano = 0L
        _activeCategoryName.value = null
    }

    private fun saveRecord(category: String, duration: Long) {
        // DB 저장은 IO 스레드에서 비동기로 처리 (UI 버벅임 방지)
        viewModelScope.launch {
            val currentDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            val currentTimeMillis = System.currentTimeMillis()

            val record = StudyRecord(
                category = category,
                startTime = currentTimeMillis - (duration * 1000), // 역산하여 대략적 시작 시간 기록
                endTime = currentTimeMillis,
                durationSeconds = duration,
                date = currentDate
            )
            repository.saveRecord(record)
        }
    }
}