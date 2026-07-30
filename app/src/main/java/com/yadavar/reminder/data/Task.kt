package com.yadavar.reminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yadavar.reminder.util.JalaliCalendar

/**
 * A task reminder.
 *
 * [repeatMode]:
 * - [REPEAT_WEEKLY]: [daysOfWeek] bitmask (bit 0 = Saturday … bit 6 = Friday)
 * - [REPEAT_ONCE]: one Jalali date via [jalaliYear]/[jalaliMonth]/[jalaliDay]
 * - [REPEAT_MONTHLY]: every Jalali month on [dayOfMonth] (clamped to month length)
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
    /** @deprecated Prefer [repeatMode]; kept for DB migration compatibility. */
    val isOneShot: Boolean = false,
    val jalaliYear: Int = 0,
    val jalaliMonth: Int = 0,
    val jalaliDay: Int = 0,
    val repeatMode: Int = REPEAT_WEEKLY,
    /** Day of Jalali month (1–31) for [REPEAT_MONTHLY]. */
    val dayOfMonth: Int = 1,
    val soundUri: String? = null,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ALL_DAYS = 0b1111111
        const val REPEAT_WEEKLY = 0
        const val REPEAT_ONCE = 1
        const val REPEAT_MONTHLY = 2

        val DAY_LABELS = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        val DAY_FULL_LABELS =
            listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
    }

    fun resolvedMode(): Int = when {
        repeatMode == REPEAT_MONTHLY || repeatMode == REPEAT_ONCE || repeatMode == REPEAT_WEEKLY ->
            if (repeatMode == REPEAT_WEEKLY && isOneShot) REPEAT_ONCE else repeatMode
        isOneShot -> REPEAT_ONCE
        else -> REPEAT_WEEKLY
    }

    fun isDayEnabled(index: Int): Boolean = daysOfWeek and (1 shl index) != 0

    fun jalaliDateOrNull(): JalaliCalendar.Date? =
        if (resolvedMode() == REPEAT_ONCE && jalaliYear > 0 && jalaliMonth in 1..12 && jalaliDay > 0)
            JalaliCalendar.Date(jalaliYear, jalaliMonth, jalaliDay)
        else null
}
