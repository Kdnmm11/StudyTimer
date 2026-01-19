package com.example.studytimer.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studytimer.StudyApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        // TimerViewModel 생성 규칙
        initializer {
            TimerViewModel(studyApplication().repository)
        }
        // HistoryViewModel 생성 규칙
        initializer {
            HistoryViewModel(studyApplication().repository)
        }
    }
}

// 확장 함수: Application 객체를 쉽게 가져오기 위함
fun CreationExtras.studyApplication(): StudyApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StudyApplication)