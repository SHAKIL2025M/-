package com.example

import com.example.data.model.FinanceCategory
import com.example.data.model.FinanceEntryEntity
import com.example.data.model.WorkLogEntity
import com.example.data.model.WorkerSettings
import com.example.util.CalendarUtils
import com.example.util.YearMonthKey
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun workLog_incomeCalculations_areAccurate() {
        val log = WorkLogEntity(
            dateKey = "2026-12-14",
            regularHours = 8.0,
            overtimeHours = 2.5,
            regularHourlyRate = 8.0,
            overtimeHourlyRate = 12.0
        )
        assertEquals(64.0, log.regularIncome, 0.001)
        assertEquals(30.0, log.overtimeIncome, 0.001)
        assertEquals(94.0, log.totalIncome, 0.001)
        assertEquals(10.5, log.totalHours, 0.001)
    }

    @Test
    fun workerSettings_defaultCurrencyIsEuroForCyprus() {
        val defaults = WorkerSettings()
        assertEquals("EUR", defaults.currencyCode)
        assertEquals("€", defaults.currencySymbol)
    }

    @Test
    fun financeEntry_categoryAndCashflowBalance_areAccurate() {
        val sent = FinanceEntryEntity(
            yearMonthKey = "2026-12",
            dateKey = "2026-12-10",
            category = FinanceCategory.SENT_HOME.code,
            amount = 750.0,
            note = "Bank transfer"
        )
        val living = FinanceEntryEntity(
            yearMonthKey = "2026-12",
            dateKey = "2026-12-12",
            category = FinanceCategory.LIVING_SELF.code,
            amount = 320.0,
            note = "Rent & food"
        )
        assertEquals(FinanceCategory.SENT_HOME, sent.financeCategory)
        assertEquals(FinanceCategory.LIVING_SELF, living.financeCategory)
        val earned = 1450.0
        val netBalance = earned - sent.amount - living.amount
        assertEquals(380.0, netBalance, 0.001)
    }

    @Test
    fun calendarUtils_shiftDuration_handlesDayAndNightShifts() {
        val dayHours = CalendarUtils.calculateHoursFromMinutes(8 * 60, 19 * 60, 60)
        assertEquals(10.0, dayHours, 0.001)

        val nightHours = CalendarUtils.calculateHoursFromMinutes(20 * 60, 6 * 60, 60)
        assertEquals(9.0, nightHours, 0.001)
    }

    @Test
    fun yearMonthKey_navigation_rollsOverYears() {
        val dec = YearMonthKey(2026, 12)
        assertEquals(YearMonthKey(2027, 1), dec.nextMonth())

        val jan = YearMonthKey(2026, 1)
        assertEquals(YearMonthKey(2025, 12), jan.prevMonth())
    }

    @Test
    fun calendarGrid_december2026_containsAll31Days() {
        val grid = CalendarUtils.buildMonthGrid(2026, 12)
        val days = grid.filterNotNull()
        assertEquals(31, days.size)
        assertEquals("2026-12-01", days.first().dateKey)
        assertEquals("2026-12-31", days.last().dateKey)
        assertEquals(0, grid.size % 7)
    }
}
