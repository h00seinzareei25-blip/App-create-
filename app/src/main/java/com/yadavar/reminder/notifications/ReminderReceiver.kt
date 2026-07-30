package com.yadavar.reminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yadavar.reminder.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.get(context).taskDao()
                val task = dao.getById(taskId)
                if (task != null && task.enabled) {
                    NotificationHelper.showTaskNotification(context, task)
                    if (task.resolvedMode() == com.yadavar.reminder.data.Task.REPEAT_ONCE) {
                        // One-shot: disable after firing so it stays in the list as done.
                        dao.update(task.copy(enabled = false))
                        ReminderScheduler.cancel(context, task.id)
                    } else {
                        // Weekly / monthly: chain the next occurrence.
                        ReminderScheduler.schedule(context, task)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
