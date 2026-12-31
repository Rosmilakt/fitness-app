package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Stores dated activity entries, water entries, and the daily goal as JSON inside SharedPreferences.
 * Totals are never persisted; they are always derived from entries.
 */
class CampusFitRepository(
    private val preferences: SharedPreferences,
) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    )

    fun load(): CampusFitStoreData {
        val raw = preferences.getString(KEY_STORE_JSON, null) ?: return CampusFitStoreData()
        return deserialize(raw)
    }

    fun save(data: CampusFitStoreData) {
        val json = serialize(data)
        preferences.edit().putString(KEY_STORE_JSON, json).apply()
    }

    fun clearAll(): CampusFitStoreData {
        val empty = CampusFitStoreData()
        preferences.edit().remove(KEY_STORE_JSON).apply()
        return empty
    }

    companion object {
        const val PREFS_NAME = "campusfit_prefs"
        const val KEY_STORE_JSON = "campusfit_data_v1"

        private const val FIELD_DAILY_GOAL = "dailyGoalMinutes"
        private const val FIELD_ACTIVITIES = "activities"
        private const val FIELD_WATER = "waterEntries"

        private const val FIELD_ID = "id"
        private const val FIELD_DATE = "dateKey"
        private const val FIELD_TYPE = "type"
        private const val FIELD_MINUTES = "minutes"
        private const val FIELD_AMOUNT_ML = "amountMl"
        private const val FIELD_CREATED_AT = "createdAtMillis"

        fun serialize(data: CampusFitStoreData): String {
            val root = JSONObject()
            val safeGoal = data.dailyGoalMinutes.coerceIn(MIN_MINUTES, MAX_MINUTES)
            root.put(FIELD_DAILY_GOAL, safeGoal)

            val activitiesJson = JSONArray()
            data.activities.forEach { entry ->
                activitiesJson.put(
                    JSONObject().apply {
                        put(FIELD_ID, entry.id)
                        put(FIELD_DATE, entry.dateKey)
                        put(FIELD_TYPE, entry.type.storageKey)
                        put(FIELD_MINUTES, entry.minutes)
                        put(FIELD_CREATED_AT, entry.createdAtMillis)
                    },
                )
            }
            root.put(FIELD_ACTIVITIES, activitiesJson)

            val waterJson = JSONArray()
            data.waterEntries.forEach { entry ->
                waterJson.put(
                    JSONObject().apply {
                        put(FIELD_ID, entry.id)
                        put(FIELD_DATE, entry.dateKey)
                        put(FIELD_AMOUNT_ML, entry.amountMl)
                        put(FIELD_CREATED_AT, entry.createdAtMillis)
                    },
                )
            }
            root.put(FIELD_WATER, waterJson)

            return root.toString()
        }

        fun deserialize(rawJson: String): CampusFitStoreData {
            return try {
                val root = JSONObject(rawJson)
                val goal = root.optInt(FIELD_DAILY_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
                    .takeIf { it in MIN_MINUTES..MAX_MINUTES }
                    ?: DEFAULT_DAILY_GOAL_MINUTES

                val activities = mutableListOf<ActivityEntry>()
                val activitiesArray = root.optJSONArray(FIELD_ACTIVITIES) ?: JSONArray()
                for (i in 0 until activitiesArray.length()) {
                    val obj = activitiesArray.optJSONObject(i) ?: continue
                    val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
                    val dateKey = obj.optString(FIELD_DATE).takeIf { DateUtils.parseDateKey(it) != null }
                        ?: continue
                    val type = ActivityType.fromStorageKey(obj.optString(FIELD_TYPE))
                    val minutes = obj.optInt(FIELD_MINUTES, -1)
                    if (minutes !in MIN_MINUTES..MAX_MINUTES) continue
                    val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
                    activities.add(
                        ActivityEntry(
                            id = id,
                            dateKey = dateKey,
                            type = type,
                            minutes = minutes,
                            createdAtMillis = createdAt,
                        ),
                    )
                }

                val waterEntries = mutableListOf<WaterEntry>()
                val waterArray = root.optJSONArray(FIELD_WATER) ?: JSONArray()
                for (i in 0 until waterArray.length()) {
                    val obj = waterArray.optJSONObject(i) ?: continue
                    val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
                    val dateKey = obj.optString(FIELD_DATE).takeIf { DateUtils.parseDateKey(it) != null }
                        ?: continue
                    val amountMl = obj.optInt(FIELD_AMOUNT_ML, -1)
                    if (amountMl <= 0) continue
                    val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
                    waterEntries.add(
                        WaterEntry(
                            id = id,
                            dateKey = dateKey,
                            amountMl = amountMl,
                            createdAtMillis = createdAt,
                        ),
                    )
                }

                CampusFitStoreData(
                    dailyGoalMinutes = goal,
                    activities = activities,
                    waterEntries = waterEntries,
                )
            } catch (_: Exception) {
                CampusFitStoreData()
            }
        }
    }
}
