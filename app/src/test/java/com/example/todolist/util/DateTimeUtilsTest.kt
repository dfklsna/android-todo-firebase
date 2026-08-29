package com.example.todolist.util

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateTimeUtilsTest {
    @Test
    fun futureReminder_isSchedulable() {
        assertTrue(DateTimeUtils.isFutureReminder(dateMillis = 2_000L, nowMillis = 1_000L))
    }

    @Test
    fun missingOrPastReminder_isNotSchedulable() {
        assertFalse(DateTimeUtils.isFutureReminder(dateMillis = null, nowMillis = 1_000L))
        assertFalse(DateTimeUtils.isFutureReminder(dateMillis = 1_000L, nowMillis = 1_000L))
        assertFalse(DateTimeUtils.isFutureReminder(dateMillis = 999L, nowMillis = 1_000L))
    }

    @Test
    fun sameDay_matchesDifferentTimesButNotNextDay() {
        val timeZone = TimeZone.getTimeZone("Asia/Seoul")
        val morning = calendarMillis(timeZone, 2026, Calendar.AUGUST, 29, 8)
        val evening = calendarMillis(timeZone, 2026, Calendar.AUGUST, 29, 22)
        val nextDay = calendarMillis(timeZone, 2026, Calendar.AUGUST, 30, 8)

        assertTrue(DateTimeUtils.isSameDay(morning, evening, timeZone))
        assertFalse(DateTimeUtils.isSameDay(morning, nextDay, timeZone))
    }

    private fun calendarMillis(
        timeZone: TimeZone,
        year: Int,
        month: Int,
        day: Int,
        hour: Int
    ): Long {
        return Calendar.getInstance(timeZone).apply {
            clear()
            set(year, month, day, hour, 0, 0)
        }.timeInMillis
    }
}
