package com.example.util

import com.example.data.model.AppLanguage
import java.text.DecimalFormat
import java.util.Calendar
import java.util.Locale

data class YearMonthKey(val year: Int, val month: Int) { // month: 1..12
    fun prevMonth(): YearMonthKey = if (month == 1) YearMonthKey(year - 1, 12) else YearMonthKey(year, month - 1)
    fun nextMonth(): YearMonthKey = if (month == 12) YearMonthKey(year + 1, 1) else YearMonthKey(year, month + 1)
    fun prefix(): String = "%04d-%02d-".format(Locale.US, year, month)
}

data class CalendarDayCell(
    val dateKey: String,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean
)

object CalendarUtils {

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        return formatDateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentYearMonth(): YearMonthKey {
        val cal = Calendar.getInstance()
        return YearMonthKey(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1
        )
    }

    fun formatDateKey(year: Int, month: Int, day: Int): String {
        return "%04d-%02d-%02d".format(Locale.US, year, month, day)
    }

    fun parseDateKey(dateKey: String): Triple<Int, Int, Int>? {
        val parts = dateKey.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Triple(y, m, d)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /**
     * Generates a 35 or 42-cell calendar grid starting on Sunday (Calendar.SUNDAY = 1).
     */
    fun buildMonthGrid(year: Int, month: Int): List<CalendarDayCell?> {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat
        val leadingEmpty = firstDayOfWeek - Calendar.SUNDAY
        val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<CalendarDayCell?>()
        repeat(leadingEmpty) { cells.add(null) }
        for (day in 1..totalDays) {
            cells.add(
                CalendarDayCell(
                    dateKey = formatDateKey(year, month, day),
                    dayOfMonth = day,
                    isCurrentMonth = true
                )
            )
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun formatTime12h(minutesSinceMidnight: Int, language: AppLanguage): String {
        val normalized = ((minutesSinceMidnight % 1440) + 1440) % 1440
        val h24 = normalized / 60
        val min = normalized % 60
        val isPm = h24 >= 12
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val amPm = if (language == AppLanguage.BENGALI) {
            if (isPm) "PM" else "AM"
        } else {
            if (isPm) "PM" else "AM"
        }
        return "%d:%02d %s".format(Locale.US, h12, min, amPm)
    }

    fun calculateHoursFromMinutes(startMin: Int, endMin: Int, breakMin: Int): Double {
        val durationMin = if (endMin >= startMin) {
            endMin - startMin
        } else {
            (1440 - startMin) + endMin // Overnight shift support!
        }
        val netMin = (durationMin - breakMin).coerceAtLeast(0)
        return (netMin / 60.0)
    }

    fun monthName(month: Int, language: AppLanguage): String {
        return if (language == AppLanguage.BENGALI) {
            when (month) {
                1 -> "জানুয়ারি"
                2 -> "ফেব্রুয়ারি"
                3 -> "মার্চ"
                4 -> "এপ্রিল"
                5 -> "মে"
                6 -> "জুন"
                7 -> "জুলাই"
                8 -> "আগস্ট"
                9 -> "সেপ্টেম্বর"
                10 -> "অক্টোবর"
                11 -> "নভেম্বর"
                12 -> "ডিসেম্বর"
                else -> ""
            }
        } else {
            when (month) {
                1 -> "January"
                2 -> "February"
                3 -> "March"
                4 -> "April"
                5 -> "May"
                6 -> "June"
                7 -> "July"
                8 -> "August"
                9 -> "September"
                10 -> "October"
                11 -> "November"
                12 -> "December"
                else -> ""
            }
        }
    }

    fun shortMonthName(month: Int, language: AppLanguage): String {
        return if (language == AppLanguage.BENGALI) {
            when (month) {
                1 -> "জানু"
                2 -> "ফেব্রু"
                3 -> "মার্চ"
                4 -> "এপ্রি"
                5 -> "মে"
                6 -> "জুন"
                7 -> "জুলা"
                8 -> "আগ"
                9 -> "সেপ্টে"
                10 -> "অক্টো"
                11 -> "নভে"
                12 -> "ডিসে"
                else -> ""
            }
        } else {
            when (month) {
                1 -> "Jan"
                2 -> "Feb"
                3 -> "Mar"
                4 -> "Apr"
                5 -> "May"
                6 -> "Jun"
                7 -> "Jul"
                8 -> "Aug"
                9 -> "Sep"
                10 -> "Oct"
                11 -> "Nov"
                12 -> "Dec"
                else -> ""
            }
        }
    }

    fun weekdayHeaders(language: AppLanguage): List<String> {
        return if (language == AppLanguage.BENGALI) {
            listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
        } else {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        }
    }

    fun formatReadableDate(dateKey: String, language: AppLanguage): String {
        val (y, m, d) = parseDateKey(dateKey) ?: return dateKey
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(y, m - 1, d)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val dayName = if (language == AppLanguage.BENGALI) {
            when (dow) {
                Calendar.SUNDAY -> "রবিবার"
                Calendar.MONDAY -> "সোমবার"
                Calendar.TUESDAY -> "মঙ্গলবার"
                Calendar.WEDNESDAY -> "বুধবার"
                Calendar.THURSDAY -> "বৃহস্পতিবার"
                Calendar.FRIDAY -> "শুক্রবার"
                Calendar.SATURDAY -> "শনিবার"
                else -> ""
            }
        } else {
            when (dow) {
                Calendar.SUNDAY -> "Sunday"
                Calendar.MONDAY -> "Monday"
                Calendar.TUESDAY -> "Tuesday"
                Calendar.WEDNESDAY -> "Wednesday"
                Calendar.THURSDAY -> "Thursday"
                Calendar.FRIDAY -> "Friday"
                Calendar.SATURDAY -> "Saturday"
                else -> ""
            }
        }
        return "$dayName, $d ${monthName(m, language)} $y"
    }

    private val moneyFormatter = DecimalFormat("#,##0.##")
    private val hoursFormatter = DecimalFormat("0.##")

    fun formatMoney(amount: Double, symbol: String): String {
        val formatted = moneyFormatter.format(amount)
        return if (symbol.length <= 2) "$symbol$formatted" else "$formatted $symbol"
    }

    fun formatCompactMoney(amount: Double, symbol: String): String {
        val formatted = if (amount >= 100000) {
            "%.1fk".format(Locale.US, amount / 1000.0)
        } else {
            moneyFormatter.format(amount)
        }
        return if (symbol.length <= 2) "$symbol$formatted" else "$formatted $symbol"
    }

    fun formatHours(hours: Double): String {
        return hoursFormatter.format(hours)
    }
}
