package com.example.data

import androidx.annotation.StringRes
import com.example.R

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_MINUTES = 1
const val MAX_MINUTES = 1440
const val WATER_INCREMENT_ML = 250

enum class ActivityType(
    val storageKey: String,
    @StringRes val labelRes: Int,
) {
    WALKING("walking", R.string.activity_walking),
    CYCLING("cycling", R.string.activity_cycling),
    BADMINTON("badminton", R.string.activity_badminton),
    GYM("gym", R.string.activity_gym),
    OTHER("other", R.string.activity_other);

    companion object {
        fun fromStorageKey(key: String): ActivityType {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: OTHER
        }
    }
}

data class ActivityEntry(
    val id: String,
    val dateKey: String,
    val type: ActivityType,
    val minutes: Int,
    val createdAtMillis: Long,
)

data class WaterEntry(
    val id: String,
    val dateKey: String,
    val amountMl: Int,
    val createdAtMillis: Long,
)

data class CampusFitStoreData(
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val activities: List<ActivityEntry> = emptyList(),
    val waterEntries: List<WaterEntry> = emptyList(),
)

data class DaySummary(
    val dateKey: String,
    val weekdayShort: String,
    val dayNumber: String,
    val fullDateLabel: String,
    val isToday: Boolean,
    val totalMinutes: Int,
    val totalWaterMl: Int,
    val entries: List<ActivityEntry>,
)
