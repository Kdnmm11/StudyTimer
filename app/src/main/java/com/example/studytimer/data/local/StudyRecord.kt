package com.example.studytimer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_records")
data class StudyRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String,      // 과목명 (예: "국어", "수학")
    val startTime: Long,       // 시작 시간 (Timestamp)
    val endTime: Long,         // 종료 시간 (Timestamp)
    val durationSeconds: Long, // 공부한 시간 (초 단위)
    val date: String           // 날짜 (예: "2024-05-01" -> 달력 표시용)
)