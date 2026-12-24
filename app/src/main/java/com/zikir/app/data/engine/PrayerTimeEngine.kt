package com.zikir.app.data.engine

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import com.zikir.app.data.model.PrayerName
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DailyPrayerSchedule(
    val date: LocalDate,
    val fajr: Instant,
    val sunrise: Instant,
    val dhuhr: Instant,
    val asr: Instant,
    val maghrib: Instant,
    val isha: Instant,
    val activeWaqt: PrayerName?,
    val nextEvent: PrayerName,
    val nextEventTime: Instant,
    val isNextEventTomorrow: Boolean
) {
    fun timeFor(prayer: PrayerName): Instant = when (prayer) {
        PrayerName.FAJR -> fajr
        PrayerName.SUNRISE -> sunrise
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }
}

object PrayerTimeEngine {
    private val TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    fun calculate(
        date: LocalDate,
        now: Instant,
        lat: Double,
        lng: Double,
        zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
        method: CalculationMethod = CalculationMethod.KARACHI,
        madhab: Madhab = Madhab.HANAFI
    ): DailyPrayerSchedule {
        val coordinates = Coordinates(lat, lng)
        val params = method.parameters.copy(madhab = madhab)
        val todayTimes = PrayerTimes(
            coordinates,
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            params
        )

        val fajr = Instant.ofEpochMilli(todayTimes.fajr.toEpochMilliseconds())
        val sunrise = Instant.ofEpochMilli(todayTimes.sunrise.toEpochMilliseconds())
        val dhuhr = Instant.ofEpochMilli(todayTimes.dhuhr.toEpochMilliseconds())
        val asr = Instant.ofEpochMilli(todayTimes.asr.toEpochMilliseconds())
        val maghrib = Instant.ofEpochMilli(todayTimes.maghrib.toEpochMilliseconds())
        val isha = Instant.ofEpochMilli(todayTimes.isha.toEpochMilliseconds())

        val (activeWaqt, nextEvent, nextEventTime, isTomorrow) = when {
            now.isBefore(fajr) -> Quad(PrayerName.ISHA, PrayerName.FAJR, fajr, false)
            now.isBefore(sunrise) -> Quad(PrayerName.FAJR, PrayerName.SUNRISE, sunrise, false)
            now.isBefore(dhuhr) -> Quad(null, PrayerName.DHUHR, dhuhr, false)
            now.isBefore(asr) -> Quad(PrayerName.DHUHR, PrayerName.ASR, asr, false)
            now.isBefore(maghrib) -> Quad(PrayerName.ASR, PrayerName.MAGHRIB, maghrib, false)
            now.isBefore(isha) -> Quad(PrayerName.MAGHRIB, PrayerName.ISHA, isha, false)
            else -> {
                val tomorrow = date.plusDays(1)
                val tomorrowTimes = PrayerTimes(
                    coordinates,
                    DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth),
                    params
                )
                val tomorrowFajr = Instant.ofEpochMilli(tomorrowTimes.fajr.toEpochMilliseconds())
                Quad(PrayerName.ISHA, PrayerName.FAJR, tomorrowFajr, true)
            }
        }

        return DailyPrayerSchedule(
            date = date,
            fajr = fajr,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            activeWaqt = activeWaqt,
            nextEvent = nextEvent,
            nextEventTime = nextEventTime,
            isNextEventTomorrow = isTomorrow
        )
    }

    fun formatTime(
        instant: Instant,
        zoneId: ZoneId,
        language: com.zikir.app.data.model.AppLanguage
    ): String {
        val local = instant.atZone(zoneId)
        val raw = TIME_FORMATTER.format(local)
        if (language == com.zikir.app.data.model.AppLanguage.ENGLISH) return raw
        val hour = local.hour
        val periodBn = when {
            hour < 4 -> "রাত"
            hour < 6 -> "ভোর"
            hour < 12 -> "সকাল"
            hour < 15 -> "দুপুর"
            hour < 18 -> "বিকাল"
            hour < 20 -> "সন্ধ্যা"
            else -> "রাত"
        }
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val formatted = String.format(Locale.US, "%s %d:%02d", periodBn, hour12, local.minute)
        return NumberFormatter.localizeDigits(formatted, language)
    }

    private data class Quad(
        val active: PrayerName?,
        val next: PrayerName,
        val nextTime: Instant,
        val isTomorrow: Boolean
    )
}
