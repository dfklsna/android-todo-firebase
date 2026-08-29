package com.example.todolist.util

import java.util.Calendar
import java.util.TimeZone

object DateTimeUtils {
    fun isFutureReminder(dateMillis: Long?, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return dateMillis != null && dateMillis > nowMillis
    }

    fun isSameDay(
        firstMillis: Long,
        secondMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val first = Calendar.getInstance(timeZone).apply { timeInMillis = firstMillis }
        val second = Calendar.getInstance(timeZone).apply { timeInMillis = secondMillis }

        return first.get(Calendar.ERA) == second.get(Calendar.ERA) &&
            first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    }
}
