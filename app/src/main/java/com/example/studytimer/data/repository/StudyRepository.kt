package com.example.studytimer.data.repository

import com.example.studytimer.data.local.StudyDao
import com.example.studytimer.data.local.StudyRecord
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val studyDao: StudyDao) {

    // 기록 저장
    suspend fun saveRecord(record: StudyRecord) {
        studyDao.insertRecord(record)
    }

    // 날짜별 기록 조회
    fun getRecordsByDate(date: String): Flow<List<StudyRecord>> {
        return studyDao.getRecordsByDate(date)
    }

    // 전체 기록 조회 (이 부분이 빠져서 오류가 났었습니다)
    fun getAllRecords(): Flow<List<StudyRecord>> {
        return studyDao.getAllRecords()
    }

    // 오늘 총 공부 시간
    fun getTodayTotalTime(date: String): Flow<Long?> {
        return studyDao.getTodayTotalTime(date)
    }
}