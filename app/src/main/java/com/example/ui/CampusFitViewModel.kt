package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitRepository
import com.example.data.CampusFitStoreData
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.DateUtils
import com.example.data.DaySummary
import com.example.data.MinutesValidationResult
import com.example.data.WATER_INCREMENT_ML
import com.example.data.WaterEntry
import com.example.data.validateWholeMinutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class CampusFitTab {
    TODAY,
    WEEK,
}

data class CampusFitUiState(
    val activeTab: CampusFitTab = CampusFitTab.TODAY,
    val todayDateKey: String,
    val todayHeaderLabel: String,
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val todayActiveMinutes: Int = 0,
    val todayWaterMl: Int = 0,
    val todayWaterCount: Int = 0,
    val todayEntries: List<ActivityEntry> = emptyList(),
    val weekDays: List<DaySummary> = emptyList(),
    val weekTotalMinutes: Int = 0,
    val selectedWeekDateKey: String,
    val lastDeletedActivity: ActivityEntry? = null,
) {
    val progressFraction: Float
        get() = if (dailyGoalMinutes <= 0) {
            0f
        } else {
            (todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
        }

    val selectedWeekDay: DaySummary?
        get() = weekDays.firstOrNull { it.dateKey == selectedWeekDateKey } ?: weekDays.lastOrNull()

    val canUndoWaterToday: Boolean
        get() = todayWaterCount > 0
}

class CampusFitViewModel(
    private val repository: CampusFitRepository,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

    private var storeData: CampusFitStoreData = repository.load()
    private var currentTab: CampusFitTab = CampusFitTab.TODAY
    private var currentTodayKey: String = DateUtils.toDateKey(clock())
    private var selectedWeekKey: String = currentTodayKey
    private var lastDeleted: ActivityEntry? = null

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

    fun selectTab(tab: CampusFitTab) {
        if (currentTab == tab) return
        currentTab = tab
        emitState()
    }

    fun selectWeekDay(dateKey: String) {
        selectedWeekKey = dateKey
        emitState()
    }

    /**
     * Checks if the local calendar day changed (e.g. at midnight or after resume/timezone change).
     * Returns true if the displayed date was refreshed.
     */
    fun refreshDateIfNeeded(): Boolean {
        val nowKey = DateUtils.toDateKey(clock())
        if (nowKey == currentTodayKey) return false
        val previousToday = currentTodayKey
        currentTodayKey = nowKey
        val validWeekKeys = DateUtils.lastSevenDaysKeys(clock())
        if (selectedWeekKey == previousToday || selectedWeekKey !in validWeekKeys) {
            selectedWeekKey = nowKey
        }
        emitState()
        return true
    }

    fun logActivity(type: ActivityType, rawMinutes: String): MinutesValidationResult {
        val validation = validateWholeMinutes(rawMinutes)
        if (validation !is MinutesValidationResult.Valid) return validation

        val now = clock()
        val todayKey = DateUtils.toDateKey(now)
        currentTodayKey = todayKey

        val newEntry = ActivityEntry(
            id = UUID.randomUUID().toString(),
            dateKey = todayKey,
            type = type,
            minutes = validation.value,
            createdAtMillis = now,
        )
        storeData = storeData.copy(activities = storeData.activities + newEntry)
        repository.save(storeData)
        emitState()
        return validation
    }

    fun deleteActivity(entryId: String): ActivityEntry? {
        val target = storeData.activities.firstOrNull { it.id == entryId } ?: return null
        storeData = storeData.copy(activities = storeData.activities.filterNot { it.id == entryId })
        lastDeleted = target
        repository.save(storeData)
        emitState()
        return target
    }

    fun undoDeleteActivity() {
        val entry = lastDeleted ?: return
        lastDeleted = null
        if (storeData.activities.none { it.id == entry.id }) {
            storeData = storeData.copy(activities = storeData.activities + entry)
            repository.save(storeData)
        }
        emitState()
    }

    fun clearLastDeletedActivity() {
        if (lastDeleted != null) {
            lastDeleted = null
            emitState()
        }
    }

    fun addWater() {
        val now = clock()
        val todayKey = DateUtils.toDateKey(now)
        currentTodayKey = todayKey

        val entry = WaterEntry(
            id = UUID.randomUUID().toString(),
            dateKey = todayKey,
            amountMl = WATER_INCREMENT_ML,
            createdAtMillis = now,
        )
        storeData = storeData.copy(waterEntries = storeData.waterEntries + entry)
        repository.save(storeData)
        emitState()
    }

    fun undoLastWaterToday(): WaterEntry? {
        val todayKey = DateUtils.toDateKey(clock())
        currentTodayKey = todayKey
        val index = storeData.waterEntries.indexOfLast { it.dateKey == todayKey }
        if (index < 0) return null
        val removed = storeData.waterEntries[index]
        val updated = storeData.waterEntries.toMutableList().apply { removeAt(index) }
        storeData = storeData.copy(waterEntries = updated)
        repository.save(storeData)
        emitState()
        return removed
    }

    fun updateDailyGoal(rawGoal: String): MinutesValidationResult {
        val validation = validateWholeMinutes(rawGoal)
        if (validation !is MinutesValidationResult.Valid) return validation

        storeData = storeData.copy(dailyGoalMinutes = validation.value)
        repository.save(storeData)
        emitState()
        return validation
    }

    fun clearAllData() {
        storeData = repository.clearAll()
        lastDeleted = null
        val nowKey = DateUtils.toDateKey(clock())
        currentTodayKey = nowKey
        selectedWeekKey = nowKey
        emitState()
    }

    private fun emitState() {
        _uiState.value = buildUiState()
    }

    private fun buildUiState(): CampusFitUiState {
        val now = clock()
        val todayKey = currentTodayKey
        val activitiesByDate = storeData.activities.groupBy { it.dateKey }
        val waterByDate = storeData.waterEntries.groupBy { it.dateKey }

        val todayEntries = activitiesByDate[todayKey]
            .orEmpty()
            .sortedByDescending { it.createdAtMillis }
        val todayActiveMinutes = todayEntries.sumOf { it.minutes }

        val todayWaterEntries = waterByDate[todayKey].orEmpty()
        val todayWaterMl = todayWaterEntries.sumOf { it.amountMl }

        val weekKeys = DateUtils.lastSevenDaysKeys(now)
        val weekDays = weekKeys.map { key ->
            val dayEntries = activitiesByDate[key]
                .orEmpty()
                .sortedByDescending { it.createdAtMillis }
            val dayWater = waterByDate[key].orEmpty().sumOf { it.amountMl }
            DaySummary(
                dateKey = key,
                weekdayShort = DateUtils.formatWeekdayShort(key),
                dayNumber = DateUtils.formatDayNumber(key),
                fullDateLabel = DateUtils.formatFullDate(key),
                isToday = key == todayKey,
                totalMinutes = dayEntries.sumOf { it.minutes },
                totalWaterMl = dayWater,
                entries = dayEntries,
            )
        }
        val effectiveSelectedWeekKey = if (selectedWeekKey in weekKeys) {
            selectedWeekKey
        } else {
            todayKey
        }
        selectedWeekKey = effectiveSelectedWeekKey

        return CampusFitUiState(
            activeTab = currentTab,
            todayDateKey = todayKey,
            todayHeaderLabel = DateUtils.formatTodayHeader(todayKey),
            dailyGoalMinutes = storeData.dailyGoalMinutes,
            todayActiveMinutes = todayActiveMinutes,
            todayWaterMl = todayWaterMl,
            todayWaterCount = todayWaterEntries.size,
            todayEntries = todayEntries,
            weekDays = weekDays,
            weekTotalMinutes = weekDays.sumOf { it.totalMinutes },
            selectedWeekDateKey = effectiveSelectedWeekKey,
            lastDeletedActivity = lastDeleted,
        )
    }

    class Factory(
        private val repository: CampusFitRepository,
        private val clock: () -> Long = { System.currentTimeMillis() },
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CampusFitViewModel(repository, clock) as T
        }
    }
}
