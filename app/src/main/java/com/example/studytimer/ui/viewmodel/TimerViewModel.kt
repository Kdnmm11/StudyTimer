package com.example.studytimer.ui.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.data.local.StudyRecord
import com.example.studytimer.data.repository.StudyRepository
import com.example.studytimer.service.TimerService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TimerViewModel(
    application: Application,
    private val repository: StudyRepository
) : AndroidViewModel(application) {

    private val _elapsedTime = mutableLongStateOf(0L)
    val elapsedTime: Long get() = _elapsedTime.longValue

    private val _isRunning = mutableStateOf(false)
    val isRunning: Boolean get() = _isRunning.value

    private val _activeCategoryName = mutableStateOf<String?>(null)
    val activeCategoryName: String? get() = _activeCategoryName.value

    private var timerJob: Job? = null
    private var startTimeNano: Long = 0L
    private var currentCategoryInfo: Category? = null

    // BroadcastReceiver 등록
    private val toggleReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.example.studytimer.TIMER_TOGGLE") {
                toggleTimer()
            }
        }
    }

    init {
        val filter = IntentFilter("com.example.studytimer.TIMER_TOGGLE")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getApplication<Application>().registerReceiver(
                toggleReceiver,
                filter,
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            getApplication<Application>().registerReceiver(toggleReceiver, filter)
        }
    }

    private fun toggleTimer() {
        if (_activeCategoryName.value != null) {
            if (_isRunning.value) pauseTimer()
            else startTimer(_activeCategoryName.value!!)
        }
    }

    private fun updateServiceNotification(category: Category, elapsedTime: Long, isRunning: Boolean) {
        val context = getApplication<Application>()
        val intent = Intent(context, TimerService::class.java).apply {
            putExtra("CATEGORY_NAME", category.name)
            putExtra("CATEGORY_SYMBOL", category.symbol)
            putExtra("CATEGORY_COLOR", category.color.toArgb())
            putExtra("GOAL_TIME", category.goalTime)
            putExtra("ELAPSED_TIME", elapsedTime)
            putExtra("IS_RUNNING", isRunning)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun updateCurrentCategory(category: Category) {
        currentCategoryInfo = category
        if (_elapsedTime.longValue > 0) {
            updateServiceNotification(category, _elapsedTime.longValue, _isRunning.value)
        }
    }

    fun getTodayCategoryTotalTime(category: String): Flow<Long> {
        val currentDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        return repository.getTodayTotalTimeByCategory(currentDate, category)
            .map { it ?: 0L }
    }

    fun startTimer(categoryName: String) {
        if (_isRunning.value) return

        if (_activeCategoryName.value != null && _activeCategoryName.value != categoryName) {
            finishTimer(_activeCategoryName.value!!)
        }

        _activeCategoryName.value = categoryName
        _isRunning.value = true

        val currentNano = System.nanoTime()
        startTimeNano = currentNano - (_elapsedTime.longValue * 1_000_000_000L)

        currentCategoryInfo?.let {
            updateServiceNotification(it, _elapsedTime.longValue, true)
        }

        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                val now = System.nanoTime()
                val newElapsedSeconds = (now - startTimeNano) / 1_000_000_000L

                if (newElapsedSeconds > _elapsedTime.longValue) {
                    _elapsedTime.longValue = newElapsedSeconds

                    currentCategoryInfo?.let {
                        updateServiceNotification(it, newElapsedSeconds, true)
                    }
                }
                delay(30L)
            }
        }
    }

    fun pauseTimer() {
        _isRunning.value = false
        timerJob?.cancel()

        currentCategoryInfo?.let {
            updateServiceNotification(it, _elapsedTime.longValue, false)
        }
    }

    fun finishTimer(category: String) {
        pauseTimer()
        val duration = _elapsedTime.longValue

        if (duration > 0) {
            saveRecord(category, duration)
        }

        _elapsedTime.longValue = 0
        startTimeNano = 0L
        _activeCategoryName.value = null

        val context = getApplication<Application>()
        val intent = Intent(context, TimerService::class.java)
        context.stopService(intent)
    }

    private fun saveRecord(category: String, duration: Long) {
        viewModelScope.launch {
            val currentDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            val currentTimeMillis = System.currentTimeMillis()
            val record = StudyRecord(
                category = category,
                startTime = currentTimeMillis - (duration * 1000),
                endTime = currentTimeMillis,
                durationSeconds = duration,
                date = currentDate
            )
            repository.saveRecord(record)
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(toggleReceiver)
        } catch (e: Exception) {
            // 이미 해제된 경우 무시
        }

        val context = getApplication<Application>()
        val intent = Intent(context, TimerService::class.java)
        context.stopService(intent)
    }
}
