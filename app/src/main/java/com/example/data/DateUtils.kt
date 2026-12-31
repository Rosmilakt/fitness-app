package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Local calendar day helpers compatible with minSdk 24 (no java.time required).
 * All date keys use ISO-like "yyyy-MM-dd" strings in the device's local timezone.
 */
object DateUtils {

    private fun dateKeyFormat(timeZone: TimeZone = TimeZone.getDefault()): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
            isLenient = false
        }
    }

    fun toDateKey(
        timeMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        return dateKeyFormat(timeZone).format(Date(timeMillis))
    }

    fun parseDateKey(
        dateKey: String,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Calendar? {
        return try {
            val parsed = dateKeyFormat(timeZone).parse(dateKey) ?: return null
            Calendar.getInstance(timeZone).apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }

    /** Returns the last 7 local calendar days ordered oldest -> today (inclusive). */
    fun lastSevenDaysKeys(
        todayMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): List<String> {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = todayMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        val formatter = dateKeyFormat(timeZone)
        return List(7) {
            val key = formatter.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            key
        }
    }

    fun formatTodayHeader(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseDateKey(dateKey, timeZone) ?: return dateKey
        val format = SimpleDateFormat("EEE, MMM d", locale).apply {
            this.timeZone = timeZone
        }
        return format.format(cal.time)
    }

    fun formatFullDate(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseDateKey(dateKey, timeZone) ?: return dateKey
        val format = SimpleDateFormat("EEEE, MMM d", locale).apply {
            this.timeZone = timeZone
        }
        return format.format(cal.time)
    }

    fun formatWeekdayShort(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseDateKey(dateKey, timeZone) ?: return dateKey
        val format = SimpleDateFormat("EEE", locale).apply {
            this.timeZone = timeZone
        }
        return format.format(cal.time)
    }

    fun formatDayNumber(
        dateKey: String,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val cal = parseDateKey(dateKey, timeZone) ?: return ""
        return cal.get(Calendar.DAY_OF_MONTH).toString()
    }

    fun formatTime(
        timeMillis: Long,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val format = SimpleDateFormat("h:mm a", locale).apply {
            this.timeZone = timeZone
        }
        return format.format(Date(timeMillis))
    }

    /** Computes milliseconds remaining until the next local midnight plus a small buffer. */
    fun millisUntilNextMidnight(
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val nextMidnight = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = nextMidnight.timeInMillis - nowMillis
        return (diff + 250L).coerceAtLeast(1_000L)
    }
}
