package com.example.studytimer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.data.local.StudyRecord
import com.example.studytimer.data.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HistoryViewModel(private val repository: StudyRepository) : ViewModel() {

    // 오늘 날짜
    private val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)

    // 전체 기록 리스트 (최신순) - Flow를 StateFlow로 변환하여 UI가 구독하기 쉽게 만듦
    val allRecords: StateFlow<List<StudyRecord>> = repository.getAllRecords()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 오늘 총 공부 시간
    val todayTotalTime: StateFlow<Long?> = repository.getTodayTotalTime(today)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )
}