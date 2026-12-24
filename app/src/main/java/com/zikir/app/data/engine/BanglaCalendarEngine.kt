package com.zikir.app.data.engine

import com.zikir.app.data.model.AppLanguage
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class BanglaDate(
    val year: Int,
    val monthIndex: Int,
    val day: Int
)

object BanglaCalendarEngine {
    val MONTHS_BN = arrayOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    val MONTHS_EN = arrayOf(
        "Boishakh", "Jyoishtho", "Asharh", "Shraban", "Bhadro", "Ashwin",
        "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro"
    )

    /**
     * Revised Bangla Academy 2019 Bangladesh calendar:
     * - 1 Boishakh = April 14
     * - Boishakh..Ashwin = 31 days each (6 * 31 = 186 days)
     * - Kartik..Magh = 30 days each (4 * 30 = 120 days)
     * - Falgun = 30 days in Gregorian leap year (the year containing Feb), else 29
     * - Choitro = 30 days
     */
    fun fromGregorian(date: LocalDate): BanglaDate {
        val thisYearStart = LocalDate.of(date.year, 4, 14)
        val banglaYear: Int
        val startOfYear: LocalDate
        val falgunLeapYear: Int

        if (!date.isBefore(thisYearStart)) {
            banglaYear = date.year - 593
            startOfYear = thisYearStart
            falgunLeapYear = date.year + 1
        } else {
            banglaYear = date.year - 594
            startOfYear = LocalDate.of(date.year - 1, 4, 14)
            falgunLeapYear = date.year
        }

        val falgunDays = if (Year.isLeap(falgunLeapYear.toLong())) 30 else 29
        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)

        var remaining = ChronoUnit.DAYS.between(startOfYear, date).toInt()
        for (m in monthLengths.indices) {
            if (remaining < monthLengths[m]) {
                return BanglaDate(year = banglaYear, monthIndex = m, day = remaining + 1)
            }
            remaining -= monthLengths[m]
        }
        return BanglaDate(year = banglaYear, monthIndex = 11, day = 30)
    }

    fun format(date: LocalDate, language: AppLanguage): String {
        val bd = fromGregorian(date)
        val month = if (language == AppLanguage.BANGLA) MONTHS_BN[bd.monthIndex] else MONTHS_EN[bd.monthIndex]
        val text = "${bd.day} $month ${bd.year}"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatShort(date: LocalDate, language: AppLanguage): String {
        val bd = fromGregorian(date)
        val month = if (language == AppLanguage.BANGLA) MONTHS_BN[bd.monthIndex] else MONTHS_EN[bd.monthIndex]
        val text = "${bd.day} $month"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatMonthSpan(yearMonth: YearMonth, language: AppLanguage): String {
        val first = fromGregorian(yearMonth.atDay(1))
        val last = fromGregorian(yearMonth.atEndOfMonth())
        val months = if (language == AppLanguage.BANGLA) MONTHS_BN else MONTHS_EN
        val text = if (first.monthIndex == last.monthIndex) {
            "${months[first.monthIndex]} ${first.year}"
        } else if (first.year == last.year) {
            "${months[first.monthIndex]} - ${months[last.monthIndex]} ${last.year}"
        } else {
            "${months[first.monthIndex]} ${first.year} - ${months[last.monthIndex]} ${last.year}"
        }
        return NumberFormatter.localizeDigits(text, language)
    }
}
