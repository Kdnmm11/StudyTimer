package com.example.studytimer.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studytimer.StudyApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        // [수정] TimerViewModel (Application, Repository 전달)
        initializer {
            TimerViewModel(
                studyApplication(),
                studyApplication().repository
            )
        }

        // [수정] CategoryViewModel (Application, Repository 전달)
        // 지난번 런타임 에러 해결을 위해 꼭 추가해야 합니다.
        initializer {
            CategoryViewModel(
                studyApplication(),
                studyApplication().repository
            )
        }

        // HistoryViewModel (기존 유지)
        initializer {
            HistoryViewModel(studyApplication().repository)
        }
    }
}

// 확장 함수: Application 객체를 쉽게 가져오기 위함
fun CreationExtras.studyApplication(): StudyApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StudyApplication)