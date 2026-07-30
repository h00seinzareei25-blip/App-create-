package com.yadavar.reminder.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.yadavar.reminder.data.Task
import java.util.Calendar

object ReminderScheduler {

    const val EXTRA_TASK_ID = "task_id"

    fun schedule(context: Context, task: Task) {
        if (!task.enabled || task.daysOfWeek == 0) {
            cancel(context, task.id)
            return
        }
        val triggerAt = nextTriggerTime(task) ?: return
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, task.id)

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            // Fall back to a short window when exact alarms are not permitted.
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

    /**
     * Next epoch-millis this task should fire, or null if no day is enabled.
     * Task day index: 0 = Saturday ... 6 = Friday; Calendar.DAY_OF_WEEK maps
     * to it via `dayOfWeek % 7` (SATURDAY=7 -> 0, SUNDAY=1 -> 1, ...).
     */
    fun nextTriggerTime(task: Task, now: Calendar = Calendar.getInstance()): Long? {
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
