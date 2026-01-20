package com.example.studytimer.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.ui.theme.ThemeStudy
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

// UI에서 사용하는 카테고리 모델
data class Category(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val symbol: String,
    val goalTime: Long,
    val color: Color,
    var isDeleted: Boolean = false,
    val createdAt: LocalDate = LocalDate.now()
)

// 저장용 데이터 모델
data class SavedCategory(
    val id: Long,
    val name: String,
    val symbol: String,
    val goalTime: Long,
    val colorValue: Long,
    val isDeleted: Boolean,
    val createdAt: String
)

typealias HistoryData = MutableMap<String, MutableMap<Long, Long>>

class CategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("study_timer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _categories = mutableStateListOf<Category>()
    val allCategories: List<Category> get() = _categories

    val activeCategories: List<Category>
        get() = _categories.filter { !it.isDeleted }

    private val _history = mutableMapOf<String, MutableMap<Long, Long>>()

    var currentCategoryIndex by mutableIntStateOf(0)
    var historyUpdateTrigger by mutableIntStateOf(0)

    // [신규] 타이머 상태 관리 (뷰모델로 이동하여 화면 이동 시에도 유지)
    var currentSessionSeconds by mutableLongStateOf(0L) // 현재 세션에서 흐르고 있는 시간
    var isTimerRunning by mutableStateOf(false)
    private var timerJob: Job? = null

    init {
        loadCategories()
        loadHistory()
    }

    // --- 타이머 제어 함수 ---
    fun toggleTimer() {
        if (isTimerRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun startTimer() {
        if (isTimerRunning) return
        isTimerRunning = true
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                currentSessionSeconds++
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning = false
        timerJob?.cancel()
    }

    // 타이머 종료 및 저장 (뒤로가기 시 호출)
    fun stopTimerAndSave() {
        // [중요] 사용자가 원할 때만 저장하거나, 혹은 자동 저장 로직을 여기에 둠
        // 여기서는 뒤로가기 시 현재까지 흐른 시간을 저장하고 세션을 초기화하는 로직입니다.
        // 만약 '일시정지' 상태로 유지하고 싶다면 resetSession = false 로 처리해야 합니다.
        // 여기서는 요청하신 대로 "기존에 했던 시간들이 저장" 되도록 저장 로직을 수행합니다.

        pauseTimer()
        if (currentSessionSeconds > 0) {
            val category = activeCategories.getOrNull(currentCategoryIndex)
            if (category != null) {
                saveStudyRecord(category.id, currentSessionSeconds)
            }
            currentSessionSeconds = 0 // 저장 후 초기화
        }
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
            _categories[index] = _categories[index].copy(
                name = newName,
                symbol = finalSymbol,
                goalTime = newGoalTime,
                color = newColor
            )
            saveCategories()
        }
    }

    fun deleteCategory(category: Category) {
        val index = _categories.indexOfFirst { it.id == category.id }
        if (index != -1) {
            _categories[index] = _categories[index].copy(isDeleted = true)
            if (currentCategoryIndex >= activeCategories.size) {
                currentCategoryIndex = (activeCategories.size - 1).coerceAtLeast(0)
            }
            saveCategories()
        }
    }

    fun moveCategory(fromIndex: Int, toIndex: Int) {
        val activeList = activeCategories
        if (fromIndex in activeList.indices && toIndex in activeList.indices) {
            val fromCategory = activeList[fromIndex]
            val toCategory = activeList[toIndex]

            val realFromIndex = _categories.indexOf(fromCategory)
            val realToIndex = _categories.indexOf(toCategory)

            if (realFromIndex != -1 && realToIndex != -1) {
                val item = _categories.removeAt(realFromIndex)
                _categories.add(realToIndex, item)
                saveCategories()
            }
        }
    }

    // --- 공부 기록 관리 ---
    fun saveStudyRecord(categoryId: Long, seconds: Long, date: LocalDate = LocalDate.now()) {
        val dateKey = date.toString()
        val dailyMap = _history.getOrPut(dateKey) { mutableMapOf() }
        val currentSeconds = dailyMap[categoryId] ?: 0L
        dailyMap[categoryId] = currentSeconds + seconds

        saveHistoryToPrefs()
        historyUpdateTrigger++
    }

    fun getDailyStudyTime(categoryId: Long, date: LocalDate): Long {
        return _history[date.toString()]?.get(categoryId) ?: 0L
    }

    fun getWeeklyStudyData(categoryId: Long, centerDate: LocalDate): List<Pair<LocalDate, Long>> {
        val dayOfWeek = centerDate.dayOfWeek.value
        val daysToSubtract = if (dayOfWeek == 7) 0 else dayOfWeek
        val startOfWeek = centerDate.minusDays(daysToSubtract.toLong())

        return (0..6).map { i ->
            val date = startOfWeek.plusDays(i.toLong())
            val time = getDailyStudyTime(categoryId, date)
            date to time
        }
    }

    // --- 내부 저장소 ---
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
                        createdAt = try { LocalDate.parse(it.createdAt) } catch(e: Exception) { LocalDate.now() }
                    )
                })
            } catch (e: Exception) { e.printStackTrace() }
        } else {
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