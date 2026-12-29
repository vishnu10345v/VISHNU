package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    private const val DATE_KEY_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_DATE_PATTERN = "EEE, dd MMM yyyy"
    private const val SHORT_DATE_PATTERN = "dd MMM"
    private const val TIME_PATTERN = "hh:mm a"
    private const val TIMESTAMP_PATTERN = "dd MMM yyyy, hh:mm a"

    fun todayKey(): String = formatDateKey(System.currentTimeMillis())

    fun formatDateKey(epochMs: Long): String {
        val sdf = SimpleDateFormat(DATE_KEY_PATTERN, Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun parseDateKey(dateKey: String): Calendar {
        val sdf = SimpleDateFormat(DATE_KEY_PATTERN, Locale.US)
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: Date()
        return Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun shiftDateKey(dateKey: String, daysDelta: Int): String {
        val cal = parseDateKey(dateKey)
        cal.add(Calendar.DAY_OF_YEAR, daysDelta)
        return formatDateKey(cal.timeInMillis)
    }

    fun formatDisplayDate(dateKey: String): String {
        val cal = parseDateKey(dateKey)
        val sdf = SimpleDateFormat(DISPLAY_DATE_PATTERN, Locale.getDefault())
        return sdf.format(cal.time)
    }

    fun formatShortDate(dateKey: String): String {
        val cal = parseDateKey(dateKey)
        val sdf = SimpleDateFormat(SHORT_DATE_PATTERN, Locale.getDefault())
        return sdf.format(cal.time)
    }

    fun formatTime(epochMs: Long): String {
        val sdf = SimpleDateFormat(TIME_PATTERN, Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun formatTimestamp(epochMs: Long): String {
        val sdf = SimpleDateFormat(TIMESTAMP_PATTERN, Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun deadlineForDate(dateKey: String, hour24: Int, minute: Int): Long {
        val cal = parseDateKey(dateKey)
        cal.set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun extractHourAndMinute(epochMs: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }

    fun formatTimeRemaining(deadlineMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        val diff = deadlineMs - nowMs
        if (diff <= 0L) return "Deadline passed"
        val totalMinutes = diff / 60_000L
        val days = totalMinutes / (60 * 24)
        val hours = (totalMinutes % (60 * 24)) / 60
        val mins = totalMinutes % 60
        return when {
            days > 0 -> "Closes in ${days}d ${hours}h"
            hours > 0 -> "Closes in ${hours}h ${mins}m"
            mins > 0 -> "Closes in ${mins}m"
            else -> "Closes in < 1m"
        }
    }

    fun relativeLabel(dateKey: String): String {
        val today = todayKey()
        return when (dateKey) {
            today -> "Today"
            shiftDateKey(today, 1) -> "Tomorrow"
            shiftDateKey(today, -1) -> "Yesterday"
            else -> formatShortDate(dateKey)
        }
    }
}
