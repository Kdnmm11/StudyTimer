package com.example.studytimer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// [추가] 쿼리 결과를 담을 간단한 클래스
data class CategoryTotalTime(
    val category: String,
    val totalTime: Long
)

@Dao
interface StudyDao {
    @Insert
    suspend fun insertRecord(record: StudyRecord)

    // 날짜별 기록 가져오기
    @Query("SELECT * FROM study_records WHERE date = :date")
    fun getRecordsByDate(date: String): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records")
    fun getAllRecords(): Flow<List<StudyRecord>>

    @Query("SELECT SUM(durationSeconds) FROM study_records WHERE date = :date")
    fun getTodayTotalTime(date: String): Flow<Long?>

    @Query("SELECT SUM(durationSeconds) FROM study_records WHERE date = :date AND category = :category")
    fun getTodayTotalTimeByCategory(date: String, category: String): Flow<Long?>

    // [핵심 추가] 오늘 날짜의 '모든 카테고리별' 총 공부 시간 조회 (홈 화면용)
    @Query("SELECT category, SUM(durationSeconds) as totalTime FROM study_records WHERE date = :date GROUP BY category")
    fun getTodayTotalTimePerCategory(date: String): Flow<List<CategoryTotalTime>>

    // [핵심 추가] 주간 데이터 조회를 위한 범위 쿼리 (히스토리 화면용)
    @Query("SELECT * FROM study_records WHERE category = :category AND date BETWEEN :startDate AND :endDate")
    suspend fun getWeeklyRecords(category: String, startDate: String, endDate: String): List<StudyRecord>
}