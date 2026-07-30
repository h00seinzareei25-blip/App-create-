package com.yadavar.reminder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yadavar.reminder.data.AppDatabase
import com.yadavar.reminder.data.Task
import com.yadavar.reminder.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).taskDao()

    val tasks: StateFlow<List<Task>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(task: Task) {
        viewModelScope.launch {
            val saved = if (task.id == 0L) {
                task.copy(id = dao.insert(task))
            } else {
                dao.update(task)
                task
            }
            ReminderScheduler.schedule(getApplication(), saved)
        }
    }

    fun toggleEnabled(task: Task, enabled: Boolean) {
        save(task.copy(enabled = enabled))
    }

    fun delete(task: Task) {
        viewModelScope.launch {
            dao.delete(task)
            ReminderScheduler.cancel(getApplication(), task.id)
        }
    }
}
