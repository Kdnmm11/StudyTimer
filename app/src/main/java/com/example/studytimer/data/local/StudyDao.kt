package com.example.studytimer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    // 기록 추가
    @Insert
    suspend fun insertRecord(record: StudyRecord)

    // 특정 날짜의 기록 가져오기 (달력 클릭 시)
    @Query("SELECT * FROM study_records WHERE date = :date")
    fun getRecordsByDate(date: String): Flow<List<StudyRecord>>

    // 전체 기록 가져오기 (통계용)
    @Query("SELECT * FROM study_records ORDER BY startTime DESC")
    fun getAllRecords(): Flow<List<StudyRecord>>

    // 오늘 총 공부 시간 합계 (초 단위)
    @Query("SELECT SUM(durationSeconds) FROM study_records WHERE date = :date")
    fun getTodayTotalTime(date: String): Flow<Long?>
}