package com.example.studytimer

import android.app.Application
import com.example.studytimer.data.local.AppDatabase
import com.example.studytimer.data.repository.StudyRepository

class StudyApplication : Application() {
    // 앱 전체에서 공유할 데이터베이스와 레포지토리 인스턴스
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { StudyRepository(database.studyDao()) }
}