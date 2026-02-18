package com.harmony.smarttaskplanner.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    fun startOfDayMillis(timeMillis: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = timeMillis
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun todayStartMillis(): Long = startOfDayMillis(System.currentTimeMillis())

    fun monthStartMillis(anyTimeInMonthMillis: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = anyTimeInMonthMillis
        c.set(Calendar.DAY_OF_MONTH, 1)
        return startOfDayMillis(c.timeInMillis)
    }

    fun monthEndMillis(anyTimeInMonthMillis: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = anyTimeInMonthMillis
        c.set(Calendar.DAY_OF_MONTH, 1)
        c.add(Calendar.MONTH, 1)
        c.add(Calendar.MILLISECOND, -1)
        return c.timeInMillis
    }

    fun formatDate(millis: Long, pattern: String = "EEE, dd MMM yyyy"): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
    }

    fun formatTime(millis: Long, pattern: String = "hh:mm a"): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
    }

    fun addDays(dayStartMillis: Long, days: Int): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = dayStartMillis
        c.add(Calendar.DAY_OF_YEAR, days)
        return startOfDayMillis(c.timeInMillis)
    }
}

