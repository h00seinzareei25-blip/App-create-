package com.yadavar.reminder.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import androidx.core.content.ContextCompat
import com.yadavar.reminder.MainActivity
import com.yadavar.reminder.R
import com.yadavar.reminder.data.Task

object NotificationHelper {

    fun ensureChannel(context: Context, soundId: String?) {
        val channelId = SoundHelper.channelIdFor(soundId)
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(channelId) != null) return

        val channel = NotificationChannel(
            channelId,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_desc)
            enableVibration(true)
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            when (soundId) {
                SoundHelper.SILENT -> setSound(null, attrs)
                else -> setSound(SoundHelper.toUri(soundId), attrs)
            }
        }
        manager.createNotificationChannel(channel)
    }

    /** Default channel used at app start (system notification sound). */
    fun createChannel(context: Context) {
        ensureChannel(context, SoundHelper.DEFAULT)
    }

    fun showTaskNotification(context: Context, task: Task) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_DENIED && android.os.Build.VERSION.SDK_INT >= 33
        ) {
            return
        }

        ensureChannel(context, task.soundUri)
        val channelId = SoundHelper.channelIdFor(task.soundUri)

        val contentIntent = PendingIntent.getActivity(
            context,
            task.id.toInt(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = task.note.ifBlank { context.getString(R.string.notification_default_text) }
        val builder = Notification.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(task.title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)

        // Also set per-notification sound for devices that honor it.
        when (task.soundUri) {
            SoundHelper.SILENT -> builder.setSound(null as Uri?)
            else -> builder.setSound(SoundHelper.toUri(task.soundUri))
        }

        context.getSystemService(NotificationManager::class.java)
            .notify(task.id.toInt(), builder.build())
    }
}
