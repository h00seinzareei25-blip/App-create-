package com.yadavar.reminder

import android.app.Application
import com.yadavar.reminder.notifications.NotificationHelper

class ReminderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
