package com.example.todolist.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.todolist.util.DateTimeUtils

object NotificationScheduler {
    fun scheduleTodoReminder(
        context: Context,
        todoId: String,
        title: String,
        dateMillis: Long?
    ): Boolean {
        if (!DateTimeUtils.isFutureReminder(dateMillis)) return false

        val triggerTime = requireNotNull(dateMillis)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = createPendingIntent(
            context = context,
            todoId = todoId,
            title = title,
            flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        ) ?: return false

        return runCatching {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !alarmManager.canScheduleExactAlarms() -> {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                    Log.i(TAG, "Exact alarm access unavailable; scheduled an inexact reminder")
                }

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }

                else -> {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            }
            true
        }.onFailure {
            Log.e(TAG, "Failed to schedule todo reminder", it)
        }.getOrDefault(false)
    }

    fun cancelTodoReminder(context: Context, todoId: String): Boolean {
        val pendingIntent = createPendingIntent(
            context = context,
            todoId = todoId,
            title = "",
            flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return false

        return runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            true
        }.onFailure {
            Log.e(TAG, "Failed to cancel todo reminder", it)
        }.getOrDefault(false)
    }

    fun rescheduleTodoReminder(
        context: Context,
        todoId: String,
        title: String,
        dateMillis: Long?
    ): Boolean {
        cancelTodoReminder(context, todoId)
        return scheduleTodoReminder(context, todoId, title, dateMillis)
    }

    private fun createPendingIntent(
        context: Context,
        todoId: String,
        title: String,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, TodoAlarmReceiver::class.java).apply {
            data = Uri.parse("todolist://reminder/${Uri.encode(todoId)}")
            putExtra(EXTRA_TODO_ID, todoId)
            putExtra(EXTRA_TITLE, title)
        }

        return PendingIntent.getBroadcast(context, todoId.hashCode(), intent, flags)
    }

    const val EXTRA_TODO_ID = "todo_id"
    const val EXTRA_TITLE = "title"
    private const val TAG = "NotificationScheduler"
}
