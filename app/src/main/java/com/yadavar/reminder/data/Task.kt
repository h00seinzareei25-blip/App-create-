package com.yadavar.reminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yadavar.reminder.util.JalaliCalendar

/**
 * A task reminder.
 *
 * Weekly mode: [isOneShot]=false and [daysOfWeek] bitmask
 * (bit 0 = Saturday … bit 6 = Friday). 0b1111111 = every day.
 *
 * One-shot mode: [isOneShot]=true with Jalali [jalaliYear]/[jalaliMonth]/[jalaliDay].
 *
 * [soundUri]: null/"default" = system default, "silent" = mute, else ringtone URI.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Int = ALL_DAYS,
    val isOneShot: Boolean = false,
    val jalaliYear: Int = 0,
    val jalaliMonth: Int = 0,
    val jalaliDay: Int = 0,
    val soundUri: String? = null,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ALL_DAYS = 0b1111111

        val DAY_LABELS = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        val DAY_FULL_LABELS =
            listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
    }

    fun isDayEnabled(index: Int): Boolean = daysOfWeek and (1 shl index) != 0

    fun jalaliDateOrNull(): JalaliCalendar.Date? =
        if (isOneShot && jalaliYear > 0 && jalaliMonth in 1..12 && jalaliDay > 0)
            JalaliCalendar.Date(jalaliYear, jalaliMonth, jalaliDay)
        else null
}
