package com.zikir.app.data.engine

import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.HijriTransition
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class HijriDate(
    val year: Int,
    val monthIndex: Int,
    val day: Int
)

object HijriCalendarEngine {
    val MONTHS_BN = arrayOf(
        "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জুমাদাল উলা", "জুমাদাস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    val MONTHS_EN = arrayOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val GREGORIAN_MONTHS_BN = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val GREGORIAN_MONTHS_EN = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val GREGORIAN_MONTHS_FULL_EN = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val WEEKDAYS_SHORT_BN = arrayOf(
        "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি", "রবি"
    )

    private val WEEKDAYS_SHORT_EN = arrayOf(
        "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
    )

    private val WEEKDAYS_FULL_BN = arrayOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    )

    private val WEEKDAYS_FULL_EN = arrayOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    fun fromGregorianDate(date: LocalDate, offsetDays: Int): HijriDate {
        val effectiveDate = date.plusDays(offsetDays.coerceIn(-1, 1).toLong())
        val hijrah = HijrahDate.from(effectiveDate)
        return HijriDate(
            year = hijrah.get(ChronoField.YEAR),
            monthIndex = hijrah.get(ChronoField.MONTH_OF_YEAR) - 1,
            day = hijrah.get(ChronoField.DAY_OF_MONTH)
        )
    }

    fun fromDateTime(
        date: LocalDate,
        now: Instant,
        maghrib: Instant,
        transition: HijriTransition,
        offsetDays: Int
    ): HijriDate {
        val afterMaghribShift = if (transition == HijriTransition.MAGHRIB && !now.isBefore(maghrib)) 1L else 0L
        val effectiveDate = date.plusDays(afterMaghribShift + offsetDays.coerceIn(-1, 1).toLong())
        val hijrah = HijrahDate.from(effectiveDate)
        return HijriDate(
            year = hijrah.get(ChronoField.YEAR),
            monthIndex = hijrah.get(ChronoField.MONTH_OF_YEAR) - 1,
            day = hijrah.get(ChronoField.DAY_OF_MONTH)
        )
    }

    fun format(
        date: LocalDate,
        now: Instant,
        maghrib: Instant,
        transition: HijriTransition,
        offsetDays: Int,
        language: AppLanguage
    ): String {
        val hd = fromDateTime(date, now, maghrib, transition, offsetDays)
        val month = if (language == AppLanguage.BANGLA) MONTHS_BN[hd.monthIndex] else MONTHS_EN[hd.monthIndex]
        val text = "${hd.day} $month ${hd.year}"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatDateOnly(date: LocalDate, offsetDays: Int, language: AppLanguage): String {
        val hd = fromGregorianDate(date, offsetDays)
        val month = if (language == AppLanguage.BANGLA) MONTHS_BN[hd.monthIndex] else MONTHS_EN[hd.monthIndex]
        val text = "${hd.day} $month ${hd.year}"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatHijriShort(
        date: LocalDate,
        now: Instant,
        maghrib: Instant,
        transition: HijriTransition,
        offsetDays: Int,
        language: AppLanguage
    ): String {
        val hd = fromDateTime(date, now, maghrib, transition, offsetDays)
        val month = if (language == AppLanguage.BANGLA) MONTHS_BN[hd.monthIndex] else MONTHS_EN[hd.monthIndex]
        val text = "${hd.day} $month"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatFullWeekdayAndGregorian(date: LocalDate, language: AppLanguage): String {
        val weekday = if (language == AppLanguage.BANGLA) {
            WEEKDAYS_FULL_BN[date.dayOfWeek.value - 1]
        } else {
            WEEKDAYS_FULL_EN[date.dayOfWeek.value - 1]
        }
        val shortDate = formatGregorianShort(date, language)
        return "$weekday, $shortDate"
    }

    fun formatWeekdayAndHijriShort(
        date: LocalDate,
        now: Instant,
        maghrib: Instant,
        transition: HijriTransition,
        offsetDays: Int,
        language: AppLanguage
    ): String {
        val hd = fromDateTime(date, now, maghrib, transition, offsetDays)
        val weekday = if (language == AppLanguage.BANGLA) {
            WEEKDAYS_SHORT_BN[date.dayOfWeek.value - 1]
        } else {
            WEEKDAYS_SHORT_EN[date.dayOfWeek.value - 1]
        }
        val month = if (language == AppLanguage.BANGLA) MONTHS_BN[hd.monthIndex] else MONTHS_EN[hd.monthIndex]
        val text = "$weekday, ${hd.day} $month"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatGregorian(date: LocalDate, language: AppLanguage): String {
        val month = if (language == AppLanguage.BANGLA) {
            GREGORIAN_MONTHS_BN[date.monthValue - 1]
        } else {
            GREGORIAN_MONTHS_EN[date.monthValue - 1]
        }
        val text = "${date.dayOfMonth} $month ${date.year}"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatGregorianShort(date: LocalDate, language: AppLanguage): String {
        val month = if (language == AppLanguage.BANGLA) {
            GREGORIAN_MONTHS_BN[date.monthValue - 1]
        } else {
            GREGORIAN_MONTHS_EN[date.monthValue - 1]
        }
        val text = "${date.dayOfMonth} $month"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatGregorianMonthYear(yearMonth: YearMonth, language: AppLanguage): String {
        val month = if (language == AppLanguage.BANGLA) {
            GREGORIAN_MONTHS_BN[yearMonth.monthValue - 1]
        } else {
            GREGORIAN_MONTHS_FULL_EN[yearMonth.monthValue - 1]
        }
        val text = "$month ${yearMonth.year}"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun gregorianMonthName(monthValue: Int, language: AppLanguage): String {
        val idx = (monthValue - 1).coerceIn(0, 11)
        return if (language == AppLanguage.BANGLA) GREGORIAN_MONTHS_BN[idx] else GREGORIAN_MONTHS_FULL_EN[idx]
    }

    fun weekdayShort(dayOfWeek: java.time.DayOfWeek, language: AppLanguage): String {
        val idx = dayOfWeek.value - 1
        return if (language == AppLanguage.BANGLA) WEEKDAYS_SHORT_BN[idx] else WEEKDAYS_SHORT_EN[idx]
    }

    fun weekdayFull(dayOfWeek: java.time.DayOfWeek, language: AppLanguage): String {
        val idx = dayOfWeek.value - 1
        return if (language == AppLanguage.BANGLA) WEEKDAYS_FULL_BN[idx] else WEEKDAYS_FULL_EN[idx]
    }

    fun formatDateWithWeekday(date: LocalDate, language: AppLanguage): String {
        val month = if (language == AppLanguage.BANGLA) {
            GREGORIAN_MONTHS_BN[date.monthValue - 1]
        } else {
            GREGORIAN_MONTHS_EN[date.monthValue - 1]
        }
        val weekday = weekdayFull(date.dayOfWeek, language)
        val text = "${date.dayOfMonth} $month, ${date.year} - $weekday"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatWeekdayMonthDayYear(date: LocalDate, language: AppLanguage): String {
        val month = if (language == AppLanguage.BANGLA) {
            GREGORIAN_MONTHS_BN[date.monthValue - 1]
        } else {
            GREGORIAN_MONTHS_EN[date.monthValue - 1]
        }
        val weekday = weekdayFull(date.dayOfWeek, language)
        val text = "$weekday, $month ${date.dayOfMonth}, ${date.year}"
        return NumberFormatter.localizeDigits(text, language)
    }

    fun formatMonthSpan(yearMonth: YearMonth, offsetDays: Int, language: AppLanguage): String {
        val first = fromGregorianDate(yearMonth.atDay(1), offsetDays)
        val last = fromGregorianDate(yearMonth.atEndOfMonth(), offsetDays)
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
