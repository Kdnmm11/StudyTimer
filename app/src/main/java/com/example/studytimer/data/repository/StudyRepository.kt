package com.example.studytimer.data.repository

import com.example.studytimer.data.local.CategoryTotalTime
import com.example.studytimer.data.local.StudyDao
import com.example.studytimer.data.local.StudyRecord
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val studyDao: StudyDao) {

    suspend fun saveRecord(record: StudyRecord) {
        studyDao.insertRecord(record)
    }

    fun getRecordsByDate(date: String): Flow<List<StudyRecord>> = studyDao.getRecordsByDate(date)
    fun getAllRecords(): Flow<List<StudyRecord>> = studyDao.getAllRecords()
    fun getTodayTotalTime(date: String): Flow<Long?> = studyDao.getTodayTotalTime(date)
    fun getTodayTotalTimeByCategory(date: String, category: String): Flow<Long?> = studyDao.getTodayTotalTimeByCategory(date, category)

    // [추가]
    fun getTodayTotalTimePerCategory(date: String): Flow<List<CategoryTotalTime>> {
        return studyDao.getTodayTotalTimePerCategory(date)
    }

    // [추가]
    suspend fun getWeeklyRecords(category: String, startDate: String, endDate: String): List<StudyRecord> {
        return studyDao.getWeeklyRecords(category, startDate, endDate)
    }
}