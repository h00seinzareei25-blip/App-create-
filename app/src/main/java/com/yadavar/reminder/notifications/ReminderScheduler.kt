package com.yadavar.reminder.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.yadavar.reminder.data.Task
import com.yadavar.reminder.util.JalaliCalendar
import java.util.Calendar
import kotlin.math.min

object ReminderScheduler {

    const val EXTRA_TASK_ID = "task_id"

    fun schedule(context: Context, task: Task) {
        if (!task.enabled) {
            cancel(context, task.id)
            return
        }
        val triggerAt = nextTriggerTime(task)
        if (triggerAt == null) {
            cancel(context, task.id)
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, task.id)

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAt, 10 * 60_000L, pi)
        }
    }

    fun cancel(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntent(context, taskId))
    }

    suspend fun rescheduleAll(context: Context) {
        val tasks = com.yadavar.reminder.data.AppDatabase.get(context).taskDao().getAll()
        tasks.forEach { schedule(context, it) }
    }

    fun nextTriggerTime(task: Task, now: Calendar = Calendar.getInstance()): Long? {
        return when (task.resolvedMode()) {
            Task.REPEAT_ONCE -> {
                val date = task.jalaliDateOrNull() ?: return null
                val millis = JalaliCalendar.toEpochMillis(date, task.hour, task.minute) ?: return null
                millis.takeIf { it > now.timeInMillis }
            }
            Task.REPEAT_MONTHLY -> nextMonthlyTrigger(task.dayOfMonth, task.hour, task.minute, now)
            else -> nextWeeklyTrigger(task, now)
        }
    }

    private fun nextWeeklyTrigger(task: Task, now: Calendar): Long? {
        if (task.daysOfWeek == 0) return null
        val candidate = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, task.hour)
            set(Calendar.MINUTE, task.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        repeat(8) {
            val dayIndex = candidate.get(Calendar.DAY_OF_WEEK) % 7
            if (task.isDayEnabled(dayIndex) && candidate.timeInMillis > now.timeInMillis) {
                return candidate.timeInMillis
            }
            candidate.add(Calendar.DAY_OF_YEAR, 1)
        }
        return null
    }

    /**
     * Next fire on [dayOfMonth] of a Jalali month (clamped when the month is shorter).
     */
    fun nextMonthlyTrigger(
        dayOfMonth: Int,
        hour: Int,
        minute: Int,
        now: Calendar = Calendar.getInstance()
    ): Long? {
        if (dayOfMonth !in 1..31) return null
        var year = JalaliCalendar.today().year
        var month = JalaliCalendar.today().month
        repeat(14) {
            val dim = JalaliCalendar.daysInMonth(year, month)
            val day = min(dayOfMonth, dim)
            val millis = JalaliCalendar.toEpochMillis(
                JalaliCalendar.Date(year, month, day),
                hour,
                minute
            )
            if (millis != null && millis > now.timeInMillis) return millis
            if (month == 12) {
                month = 1
                year++
            } else {
                month++
            }
        }
        return null
    }

    private fun pendingIntent(context: Context, taskId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
