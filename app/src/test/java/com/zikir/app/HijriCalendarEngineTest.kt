package com.zikir.app

import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.HijriTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

class HijriCalendarEngineTest {
    private val zone = ZoneId.of("Asia/Dhaka")
    private val date = LocalDate.of(2026, 12, 24)
    private val maghrib = date.atTime(17, 18).atZone(zone).toInstant()

    @Test
    fun maghribTransitionAdvancesAfterMaghribAndMidnightDoesNot() {
        val before = HijriCalendarEngine.fromDateTime(date, maghrib.minusSeconds(60), maghrib, HijriTransition.MAGHRIB, 0)
        val after = HijriCalendarEngine.fromDateTime(date, maghrib.plusSeconds(60), maghrib, HijriTransition.MAGHRIB, 0)
        val midnightAfter = HijriCalendarEngine.fromDateTime(date, maghrib.plusSeconds(60), maghrib, HijriTransition.MIDNIGHT, 0)

        val expectedBase = HijrahDate.from(date)
        val expectedNext = HijrahDate.from(date.plusDays(1))

        assertEquals(expectedBase.get(ChronoField.DAY_OF_MONTH), before.day)
        assertEquals(expectedNext.get(ChronoField.DAY_OF_MONTH), after.day)
        assertEquals(before, midnightAfter)
    }

    @Test
    fun manualOffsetsShiftDateByOneDayAndFormatPerLanguage() {
        val now = maghrib.minusSeconds(3600)
        val minus = HijriCalendarEngine.fromDateTime(date, now, maghrib, HijriTransition.MAGHRIB, -1)
        val zero = HijriCalendarEngine.fromDateTime(date, now, maghrib, HijriTransition.MAGHRIB, 0)
        val plus = HijriCalendarEngine.fromDateTime(date, now, maghrib, HijriTransition.MAGHRIB, 1)

        assertNotEquals(minus, zero)
        assertNotEquals(zero, plus)

        val bnText = HijriCalendarEngine.format(date, now, maghrib, HijriTransition.MAGHRIB, 0, AppLanguage.BANGLA)
        val enText = HijriCalendarEngine.format(date, now, maghrib, HijriTransition.MAGHRIB, 0, AppLanguage.ENGLISH)
        assertTrue(bnText.any { it in '০'..'৯' })
        assertTrue(enText.any { it in '0'..'9' })

        val shortHeaderBn = HijriCalendarEngine.formatWeekdayAndHijriShort(
            date, now, maghrib, HijriTransition.MAGHRIB, 0, AppLanguage.BANGLA
        )
        assertTrue(shortHeaderBn.contains("বৃহঃ") && shortHeaderBn.contains(","))
        val dec2026 = YearMonth.of(2026, 12)
        val monthTitleEn = HijriCalendarEngine.formatGregorianMonthYear(dec2026, AppLanguage.ENGLISH)
        assertEquals("December 2026", monthTitleEn)
        val monthSpanBn = HijriCalendarEngine.formatMonthSpan(dec2026, 0, AppLanguage.BANGLA)
        assertTrue(monthSpanBn.any { it in '০'..'৯' })
        val directHd = HijriCalendarEngine.fromGregorianDate(date, 0)
        assertEquals(zero, directHd)
        val hijriShortBn = HijriCalendarEngine.formatHijriShort(
            date, now, maghrib, HijriTransition.MAGHRIB, 0, AppLanguage.BANGLA
        )
        assertTrue(hijriShortBn.any { it in '০'..'৯' } && !hijriShortBn.contains(","))
        val fullWeekdayEn = HijriCalendarEngine.formatFullWeekdayAndGregorian(date, AppLanguage.ENGLISH)
        assertEquals("Thursday, 24 Dec", fullWeekdayEn)
    }
}
