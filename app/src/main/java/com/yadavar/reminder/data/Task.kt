package com.yadavar.reminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A daily task reminder.
 *
 * [daysOfWeek] is a bitmask where bit 0 = Saturday ... bit 6 = Friday
 * (Persian week order). 0b1111111 (127) means every day.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Int = ALL_DAYS,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ALL_DAYS = 0b1111111

        /** Persian week-day labels, index 0 = Saturday. */
        val DAY_LABELS = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        val DAY_FULL_LABELS =
            listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
    }

    fun isDayEnabled(index: Int): Boolean = daysOfWeek and (1 shl index) != 0
}
