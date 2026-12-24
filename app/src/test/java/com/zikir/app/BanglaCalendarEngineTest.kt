package com.zikir.app

import com.zikir.app.data.engine.BanglaCalendarEngine
import com.zikir.app.data.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class BanglaCalendarEngineTest {
    @Test
    fun pohelaBoishakhAndChoitroEnd_followRevised2019Reform() {
        val choitroEnd = BanglaCalendarEngine.fromGregorian(LocalDate.of(2026, 4, 13))
        assertEquals(1432, choitroEnd.year)
        assertEquals(11, choitroEnd.monthIndex)
        assertEquals(30, choitroEnd.day)

        val boishakh1 = BanglaCalendarEngine.fromGregorian(LocalDate.of(2026, 4, 14))
        assertEquals(1433, boishakh1.year)
        assertEquals(0, boishakh1.monthIndex)
        assertEquals(1, boishakh1.day)
        assertEquals("১ বৈশাখ ১৪৩৩", BanglaCalendarEngine.format(LocalDate.of(2026, 4, 14), AppLanguage.BANGLA))
        assertEquals("1 Boishakh 1433", BanglaCalendarEngine.format(LocalDate.of(2026, 4, 14), AppLanguage.ENGLISH))
    }

    @Test
    fun falgunHas30DaysInLeapYearAnd29InNonLeapYear() {
        val leapFalgun1 = BanglaCalendarEngine.fromGregorian(LocalDate.of(2024, 2, 14))
        assertEquals(10, leapFalgun1.monthIndex)
        assertEquals(1, leapFalgun1.day)

        val leapFalgun30 = BanglaCalendarEngine.fromGregorian(LocalDate.of(2024, 3, 14))
        assertEquals(10, leapFalgun30.monthIndex)
        assertEquals(30, leapFalgun30.day)

        val leapChoitro1 = BanglaCalendarEngine.fromGregorian(LocalDate.of(2024, 3, 15))
        assertEquals(11, leapChoitro1.monthIndex)
        assertEquals(1, leapChoitro1.day)

        val normalFalgun29 = BanglaCalendarEngine.fromGregorian(LocalDate.of(2025, 3, 14))
        assertEquals(10, normalFalgun29.monthIndex)
        assertEquals(29, normalFalgun29.day)

        val normalChoitro1 = BanglaCalendarEngine.fromGregorian(LocalDate.of(2025, 3, 15))
        assertEquals(11, normalChoitro1.monthIndex)
        assertEquals(1, normalChoitro1.day)
        assertEquals("৯ পৌষ", BanglaCalendarEngine.formatShort(LocalDate.of(2026, 12, 24), AppLanguage.BANGLA))
        val span = BanglaCalendarEngine.formatMonthSpan(YearMonth.of(2026, 12), AppLanguage.BANGLA)
        assertEquals("অগ্রহায়ণ - পৌষ ১৪৩৩", span)
    }
}
