package com.example.studytimer.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.data.local.StudyRecord
import com.example.studytimer.data.repository.StudyRepository
import com.example.studytimer.ui.theme.ThemeStudy
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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

class CategoryViewModel(
    application: Application,
    private val repository: StudyRepository // [수정] DB 사용을 위한 레포지토리 주입
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("study_timer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _categories = mutableStateListOf<Category>()
    val allCategories: List<Category> get() = _categories

    val activeCategories: List<Category>
        get() = _categories.filter { !it.isDeleted }

    // [수정] DB 데이터를 실시간으로 반영하기 위한 Map (Key: CategoryName, Value: Seconds)
    private val _todayStudyMap = mutableStateMapOf<String, Long>()

    // [수정] 히스토리 화면용 선택된 날짜 데이터
    private val _selectedDateStudyMap = mutableStateMapOf<String, Long>()

    var currentCategoryIndex by mutableIntStateOf(0)
    var historyUpdateTrigger by mutableIntStateOf(0)

    // 타이머 상태 관리
    var currentSessionSeconds by mutableLongStateOf(0L)
    var isTimerRunning by mutableStateOf(false)
    private var timerJob: Job? = null

    init {
        loadCategories()
        // [신규] 앱 시작 시 오늘 공부 기록 DB 관찰 시작
        observeTodayStudyData()
    }

    // --- DB 데이터 관찰 ---
    private fun observeTodayStudyData() {
        viewModelScope.launch {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            // Repository가 오늘 날짜의 카테고리별 총합을 Flow로 제공한다고 가정
            repository.getTodayTotalTimePerCategory(today).collectLatest { list ->
                _todayStudyMap.clear()
                list.forEach { item ->
                    _todayStudyMap[item.category] = item.totalTime
                }
            }
        }
    }

    // 히스토리 화면에서 날짜 변경 시 데이터 로드
    fun loadHistoryData(date: LocalDate) {
        viewModelScope.launch {
            _selectedDateStudyMap.clear()
            val dateStr = date.format(DateTimeFormatter.ISO_DATE)
            repository.getTodayTotalTimePerCategory(dateStr).collectLatest { list ->
                list.forEach { item ->
                    _selectedDateStudyMap[item.category] = item.totalTime
                }
            }
        }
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

    // 타이머 종료 및 저장
    fun stopTimerAndSave() {
        pauseTimer()
        if (currentSessionSeconds > 0) {
            val category = activeCategories.getOrNull(currentCategoryIndex)
            if (category != null) {
                saveStudyRecord(category.id, currentSessionSeconds)
            }
            currentSessionSeconds = 0
        }
    }

    // --- 카테고리 관리 (기존 유지) ---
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

    // --- 공부 기록 관리 (DB 연동 수정) ---
    fun saveStudyRecord(categoryId: Long, seconds: Long, date: LocalDate = LocalDate.now()) {
        // 카테고리 ID로 이름을 찾아서 저장 (DB 스키마가 이름을 사용하는 경우)
        val categoryName = _categories.find { it.id == categoryId }?.name ?: return

        viewModelScope.launch {
            val record = StudyRecord(
                category = categoryName,
                startTime = System.currentTimeMillis() - (seconds * 1000),
                endTime = System.currentTimeMillis(),
                durationSeconds = seconds,
                date = date.format(DateTimeFormatter.ISO_DATE)
            )
            repository.saveRecord(record)
            // historyUpdateTrigger++ // DB Flow가 자동 업데이트하므로 트리거 불필요
        }
    }

    // [수정] DB Map에서 데이터 조회
    fun getDailyStudyTime(categoryId: Long, date: LocalDate): Long {
        val categoryName = _categories.find { it.id == categoryId }?.name ?: return 0L

        return if (date == LocalDate.now()) {
            _todayStudyMap[categoryName] ?: 0L
        } else {
            _selectedDateStudyMap[categoryName] ?: 0L
        }
    }

    // [수정] 주간 데이터 조회 (비동기, DB 사용)
    suspend fun getWeeklyStudyData(categoryId: Long, centerDate: LocalDate): List<Pair<LocalDate, Long>> {
        val categoryName = _categories.find { it.id == categoryId }?.name ?: return emptyList()

        val dayOfWeek = centerDate.dayOfWeek.value
        val daysToSubtract = if (dayOfWeek == 7) 0 else dayOfWeek
        val startOfWeek = centerDate.minusDays(daysToSubtract.toLong())
        val endOfWeek = startOfWeek.plusDays(6)

        val records = repository.getWeeklyRecords(
            categoryName,
            startOfWeek.format(DateTimeFormatter.ISO_DATE),
            endOfWeek.format(DateTimeFormatter.ISO_DATE)
        )

        val map = records.groupBy { it.date }.mapValues { entry ->
            entry.value.sumOf { it.durationSeconds }
        }

        return (0..6).map { i ->
            val date = startOfWeek.plusDays(i.toLong())
            val dateStr = date.format(DateTimeFormatter.ISO_DATE)
            date to (map[dateStr] ?: 0L)
        }
    }

    // --- 내부 저장소 (카테고리만 Prefs 사용 유지) ---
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
}