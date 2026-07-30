package com.yadavar.reminder.notifications

import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri

data class ReminderSound(
    val id: String,
    val title: String,
    val uri: Uri?
)

object SoundHelper {
    const val DEFAULT = "default"
    const val SILENT = "silent"

    fun resolveTitle(context: Context, soundId: String?): String = when (soundId) {
        null, DEFAULT -> "صدای پیش‌فرض"
        SILENT -> "بی‌صدا"
        else -> {
            runCatching {
                RingtoneManager.getRingtone(context, Uri.parse(soundId))?.getTitle(context)
            }.getOrNull() ?: "صدای سفارشی"
        }
    }

    fun listNotificationSounds(context: Context): List<ReminderSound> {
        val result = mutableListOf(
            ReminderSound(DEFAULT, "صدای پیش‌فرض", RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)),
            ReminderSound(SILENT, "بی‌صدا", null)
        )
        val manager = RingtoneManager(context).apply {
            setType(RingtoneManager.TYPE_NOTIFICATION)
        }
        val cursor = manager.cursor
        while (cursor.moveToNext()) {
            val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
            val uri = manager.getRingtoneUri(cursor.position)
            result += ReminderSound(uri.toString(), title, uri)
        }
        return result
    }

    fun playPreview(context: Context, soundId: String?): Ringtone? {
        if (soundId == SILENT) return null
        val uri = when (soundId) {
            null, DEFAULT -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            else -> Uri.parse(soundId)
        }
        return runCatching {
            RingtoneManager.getRingtone(context, uri)?.also { it.play() }
        }.getOrNull()
    }

    fun toUri(soundId: String?): Uri? = when (soundId) {
        null, DEFAULT -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        SILENT -> null
        else -> Uri.parse(soundId)
    }

    fun channelIdFor(soundId: String?): String = when (soundId) {
        null, DEFAULT -> "task_reminders_default_v2"
        SILENT -> "task_reminders_silent_v2"
        else -> "task_reminders_" + (soundId.hashCode().toUInt().toString(16))
    }
}
