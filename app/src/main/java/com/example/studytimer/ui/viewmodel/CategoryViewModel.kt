package com.example.studytimer.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.example.studytimer.ui.theme.ThemeStudy
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate

// [수정] UI에서 사용하는 카테고리 모델 (삭제 여부, 생성일 추가)
data class Category(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val symbol: String,
    val goalTime: Long,
    val color: Color,
    var isDeleted: Boolean = false, // 삭제 여부 (Soft Delete)
    val createdAt: LocalDate = LocalDate.now() // 생성일 (과거 필터링용)
)

// [수정] 저장용 데이터 모델
data class SavedCategory(
    val id: Long,
    val name: String,
    val symbol: String,
    val goalTime: Long,
    val colorValue: Long,
    val isDeleted: Boolean,
    val createdAt: String // LocalDate -> String 저장
)

// 공부 기록 데이터: Map<"2026-01-19", Map<CategoryId, Seconds>>
typealias HistoryData = MutableMap<String, MutableMap<Long, Long>>

class CategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("study_timer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // 전체 카테고리 (삭제된 것 포함 - 히스토리 화면용)
    private val _categories = mutableStateListOf<Category>()
    val allCategories: List<Category> get() = _categories

    // [신규] 활성화된 카테고리 (삭제 안 된 것 - 홈/타이머 화면용)
    val activeCategories: List<Category>
        get() = _categories.filter { !it.isDeleted }

    // 공부 기록 데이터 (메모리 캐시)
    private val _history = mutableMapOf<String, MutableMap<Long, Long>>()

    var currentCategoryIndex by mutableIntStateOf(0)

    init {
        loadCategories()
        loadHistory()
    }

    // --- 카테고리 관리 ---

    fun addCategory(name: String, symbol: String, goalTime: Long, color: Color) {
        val finalSymbol = if (symbol.isBlank() && name.isNotEmpty()) name.take(1) else symbol.take(1)
        _categories.add(Category(name = name, symbol = finalSymbol, goalTime = goalTime, color = color))
        saveCategories()
    }

    fun updateCategory(category: Category, newName: String, newSymbol: String, newGoalTime: Long, newColor: Color) {
        val index = _categories.indexOfFirst { it.id == category.id }
        if (index != -1) {
            val finalSymbol = if (newSymbol.isBlank() && newName.isNotEmpty()) newName.take(1) else newSymbol.take(1)
            // 기존 속성 유지하며 업데이트
            _categories[index] = _categories[index].copy(
                name = newName,
                symbol = finalSymbol,
                goalTime = newGoalTime,
                color = newColor
            )
            saveCategories()
        }
    }

    // [핵심 수정] 삭제 대신 '숨김' 처리 (Soft Delete)
    fun deleteCategory(category: Category) {
        val index = _categories.indexOfFirst { it.id == category.id }
        if (index != -1) {
            _categories[index] = _categories[index].copy(isDeleted = true)

            // 인덱스 조정 (활성 목록 범위 내로)
            if (currentCategoryIndex >= activeCategories.size) {
                currentCategoryIndex = (activeCategories.size - 1).coerceAtLeast(0)
            }
            saveCategories()
        }
    }

    // --- 공부 기록 관리 ---

    // 1. 공부 시간 저장 (타이머 종료 시 호출)
    fun saveStudyRecord(categoryId: Long, seconds: Long, date: LocalDate = LocalDate.now()) {
        val dateKey = date.toString()
        val dailyMap = _history.getOrPut(dateKey) { mutableMapOf() }
        val currentSeconds = dailyMap[categoryId] ?: 0L
        dailyMap[categoryId] = currentSeconds + seconds
        saveHistoryToPrefs()
    }

    // 2. 특정 날짜, 특정 카테고리의 공부 시간 조회
    fun getDailyStudyTime(categoryId: Long, date: LocalDate): Long {
        return _history[date.toString()]?.get(categoryId) ?: 0L
    }

    // 3. 주간 데이터 조회 (그래프용)
    fun getWeeklyStudyData(categoryId: Long, centerDate: LocalDate): List<Pair<LocalDate, Long>> {
        val dayOfWeek = centerDate.dayOfWeek.value
        val daysToSubtract = if (dayOfWeek == 7) 0 else dayOfWeek
        val startOfWeek = centerDate.minusDays(daysToSubtract.toLong()) // 일요일 시작

        return (0..6).map { i ->
            val date = startOfWeek.plusDays(i.toLong())
            val time = getDailyStudyTime(categoryId, date)
            date to time
        }
    }

    // --- 내부 저장소 (SharedPreferences) ---

    private fun saveCategories() {
        val savedList = _categories.map {
            SavedCategory(it.id, it.name, it.symbol, it.goalTime, it.color.value.toLong(), it.isDeleted, it.createdAt.toString())
        }
        prefs.edit().putString("categories_data", gson.toJson(savedList)).apply()
    }

    private fun loadCategories() {
        val json = prefs.getString("categories_data", null)
        if (json != null) {
            try {
                val type = object : TypeToken<List<SavedCategory>>() {}.type
                val savedList: List<SavedCategory> = gson.fromJson(json, type)
                _categories.clear()
                _categories.addAll(savedList.map {
                    Category(
                        id = it.id,
                        name = it.name,
                        symbol = it.symbol,
                        goalTime = it.goalTime,
                        color = Color(it.colorValue.toULong()),
                        isDeleted = it.isDeleted,
                        // 저장된 날짜가 없으면(구버전 데이터) 오늘로 처리
                        createdAt = try { LocalDate.parse(it.createdAt) } catch(e: Exception) { LocalDate.now() }
                    )
                })
            } catch (e: Exception) { e.printStackTrace() }
        } else {
            // 초기 데이터
            _categories.add(Category(name = "Study", symbol = "S", goalTime = 7200, color = ThemeStudy))
            saveCategories()
        }
    }

    private fun saveHistoryToPrefs() {
        val json = gson.toJson(_history)
        prefs.edit().putString("history_data", json).apply()
    }

    private fun loadHistory() {
        val json = prefs.getString("history_data", null)
        if (json != null) {
            try {
                val type = object : TypeToken<HistoryData>() {}.type
                val loadedMap: HistoryData = gson.fromJson(json, type)
                _history.clear()
                _history.putAll(loadedMap)
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
}