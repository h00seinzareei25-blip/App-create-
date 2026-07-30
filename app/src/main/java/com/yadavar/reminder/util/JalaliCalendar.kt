package com.yadavar.reminder.util

import java.util.Calendar

/** Jalali (Persian Solar) calendar conversion and helpers. */
object JalaliCalendar {

    data class Date(val year: Int, val month: Int, val day: Int) {
        fun format(): String = "%04d/%02d/%02d".format(year, month, day)

        fun formatLong(): String = "$day ${MONTH_NAMES[month - 1]} $year"
    }

    val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    fun today(): Date {
        val c = Calendar.getInstance()
        return toJalali(
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun daysInMonth(year: Int, month: Int): Int = when {
        month in 1..6 -> 31
        month in 7..11 -> 30
        month == 12 -> if (isLeap(year)) 30 else 29
        else -> 0
    }

    /** Approximate leap check matching the conversion algorithm below. */
    fun isLeap(year: Int): Boolean {
        val a = year - (if (year > 0) 474 else 473)
        val b = a % 2820 + 474
        return ((b + 38) * 682) % 2816 < 682
    }

    fun toJalali(gy: Int, gm: Int, gd: Int): Date {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 +
            (gy2 + 399) / 400 + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return Date(jy, jm, jd)
    }

    fun toGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jy2 = jy + 1595
        var days = -355668 + 365 * jy + (jy2 / 33) * 8 + ((jy2 % 33) + 3) / 4 + jd +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30 + 186)
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val salA = intArrayOf(
            0, 31,
            if ((gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )
        var gm = 0
        while (gm < 13 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }

    /** Epoch millis for Jalali date at given local hour:minute, or null if invalid. */
    fun toEpochMillis(date: Date, hour: Int, minute: Int): Long? {
        if (date.month !in 1..12) return null
        val dim = daysInMonth(date.year, date.month)
        if (date.day !in 1..dim) return null
        val (gy, gm, gd) = toGregorian(date.year, date.month, date.day)
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, gy)
            set(Calendar.MONTH, gm - 1)
            set(Calendar.DAY_OF_MONTH, gd)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Weekday index 0=Saturday … 6=Friday for a Jalali date. */
    fun weekdayIndex(date: Date): Int {
        val (gy, gm, gd) = toGregorian(date.year, date.month, date.day)
        val cal = Calendar.getInstance().apply {
            set(gy, gm - 1, gd)
        }
        return cal.get(Calendar.DAY_OF_WEEK) % 7
    }
}
