package com.zikir.app.data.engine

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.PrayerName
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class HeroSlideKind {
    FARD,
    NAFL,
    FORBIDDEN
}

enum class HeroSlideType {
    FAJR,
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA,
    DUHA,
    AWWABIN,
    TAHAJJUD,
    FORBIDDEN_MORNING,
    FORBIDDEN_NOON,
    FORBIDDEN_EVENING
}

data class HeroWaqtSlide(
    val type: HeroSlideType,
    val kind: HeroSlideKind,
    val start: Instant,
    val end: Instant
) {
    fun progressFraction(now: Instant): Float {
        val total = Duration.between(start, end).seconds.coerceAtLeast(1L)
        val elapsed = Duration.between(start, now).seconds.coerceIn(0L, total)
        return elapsed.toFloat() / total.toFloat()
    }
}

data class DailyPrayerSchedule(
    val date: LocalDate,
    val fajr: Instant,
    val sunrise: Instant,
    val dhuhr: Instant,
    val asr: Instant,
    val maghrib: Instant,
    val isha: Instant,
    val yesterdayIsha: Instant,
    val tomorrowFajr: Instant,
    val tomorrowMaghrib: Instant,
    val activeWaqt: PrayerName?,
    val activeWaqtStart: Instant,
    val activeWaqtEnd: Instant,
    val nextEvent: PrayerName,
    val nextEventTime: Instant,
    val isNextEventTomorrow: Boolean
) {
    val sehriEnd: Instant get() = fajr.minusSeconds(60)
    val iftar: Instant get() = maghrib

    val forbiddenMorningStart: Instant get() = sunrise
    val forbiddenMorningEnd: Instant get() = sunrise.plusSeconds(15 * 60)
    val forbiddenNoonStart: Instant get() = dhuhr.minusSeconds(9 * 60)
    val forbiddenNoonEnd: Instant get() = dhuhr.minusSeconds(60)
    val forbiddenEveningStart: Instant get() = maghrib.minusSeconds(15 * 60)
    val forbiddenEveningEnd: Instant get() = maghrib.minusSeconds(60)

    val duhaStart: Instant get() = sunrise.plusSeconds(16 * 60)
    val duhaEnd: Instant get() = dhuhr.minusSeconds(10 * 60)
    val zawalStart: Instant get() = dhuhr
    val awwabinEnd: Instant get() = isha.minusSeconds(60)
    val tahajjudEnd: Instant get() = tomorrowFajr.minusSeconds(60)
    val lastThirdOfNightStart: Instant
        get() {
            val nightSeconds = Duration.between(maghrib, tomorrowFajr).seconds.coerceAtLeast(3L)
            return tomorrowFajr.minusSeconds(nightSeconds / 3L)
        }

    fun nextSehriEnd(now: Instant): Instant =
        if (now.isBefore(sehriEnd)) sehriEnd else tomorrowFajr.minusSeconds(60)

    fun nextIftar(now: Instant): Instant =
        if (now.isBefore(iftar)) iftar else tomorrowMaghrib

    fun activeForbiddenWindow(now: Instant): Pair<Instant, Instant>? = when {
        !now.isBefore(forbiddenMorningStart) && now.isBefore(forbiddenMorningEnd) ->
            forbiddenMorningStart to forbiddenMorningEnd
        !now.isBefore(forbiddenNoonStart) && now.isBefore(dhuhr) ->
            forbiddenNoonStart to forbiddenNoonEnd
        !now.isBefore(forbiddenEveningStart) && now.isBefore(maghrib) ->
            forbiddenEveningStart to forbiddenEveningEnd
        else -> null
    }

    fun isForbiddenTime(now: Instant): Boolean = activeForbiddenWindow(now) != null

    fun activeHeroSlides(now: Instant): List<HeroWaqtSlide> = when {
        now.isBefore(fajr) -> listOf(
            HeroWaqtSlide(HeroSlideType.ISHA, HeroSlideKind.FARD, yesterdayIsha, fajr),
            HeroWaqtSlide(HeroSlideType.TAHAJJUD, HeroSlideKind.NAFL, yesterdayIsha, fajr)
        )
        now.isBefore(sunrise) -> listOf(
            HeroWaqtSlide(HeroSlideType.FAJR, HeroSlideKind.FARD, fajr, sunrise)
        )
        now.isBefore(forbiddenMorningEnd) -> listOf(
            HeroWaqtSlide(HeroSlideType.FORBIDDEN_MORNING, HeroSlideKind.FORBIDDEN, sunrise, forbiddenMorningEnd)
        )
        now.isBefore(forbiddenNoonStart) -> listOf(
            HeroWaqtSlide(HeroSlideType.DUHA, HeroSlideKind.NAFL, forbiddenMorningEnd, forbiddenNoonStart)
        )
        now.isBefore(dhuhr) -> listOf(
            HeroWaqtSlide(HeroSlideType.FORBIDDEN_NOON, HeroSlideKind.FORBIDDEN, forbiddenNoonStart, dhuhr)
        )
        now.isBefore(asr) -> listOf(
            HeroWaqtSlide(HeroSlideType.DHUHR, HeroSlideKind.FARD, dhuhr, asr)
        )
        now.isBefore(maghrib) -> if (!now.isBefore(forbiddenEveningStart)) {
            listOf(
                HeroWaqtSlide(HeroSlideType.FORBIDDEN_EVENING, HeroSlideKind.FORBIDDEN, forbiddenEveningStart, maghrib),
                HeroWaqtSlide(HeroSlideType.ASR, HeroSlideKind.FARD, asr, maghrib)
            )
        } else {
            listOf(HeroWaqtSlide(HeroSlideType.ASR, HeroSlideKind.FARD, asr, maghrib))
        }
        now.isBefore(isha) -> listOf(
            HeroWaqtSlide(HeroSlideType.MAGHRIB, HeroSlideKind.FARD, maghrib, isha),
            HeroWaqtSlide(HeroSlideType.AWWABIN, HeroSlideKind.NAFL, maghrib, isha)
        )
        else -> listOf(
            HeroWaqtSlide(HeroSlideType.ISHA, HeroSlideKind.FARD, isha, tomorrowFajr),
            HeroWaqtSlide(HeroSlideType.TAHAJJUD, HeroSlideKind.NAFL, isha, tomorrowFajr)
        )
    }

    fun timeFor(prayer: PrayerName): Instant = when (prayer) {
        PrayerName.FAJR -> fajr
        PrayerName.SUNRISE -> sunrise
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }

    fun rangeFor(prayer: PrayerName): Pair<Instant, Instant> = when (prayer) {
        PrayerName.FAJR -> fajr to sunrise.minusSeconds(60)
        PrayerName.DHUHR -> dhuhr to asr.minusSeconds(60)
        PrayerName.ASR -> asr to maghrib.minusSeconds(60)
        PrayerName.MAGHRIB -> maghrib to isha.minusSeconds(60)
        PrayerName.ISHA -> isha to tomorrowFajr.minusSeconds(60)
        PrayerName.SUNRISE -> sunrise to sunrise
    }

    fun progressFraction(now: Instant): Float {
        val total = Duration.between(activeWaqtStart, activeWaqtEnd).seconds.coerceAtLeast(1L)
        val elapsed = Duration.between(activeWaqtStart, now).seconds.coerceIn(0L, total)
        return elapsed.toFloat() / total.toFloat()
    }
}

object PrayerTimeEngine {
    private val TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
    private val COMPACT_TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm", Locale.US)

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

        val tomorrow = date.plusDays(1)
        val tomorrowTimes = PrayerTimes(
            coordinates,
            DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth),
            params
        )
        val tomorrowFajr = Instant.ofEpochMilli(tomorrowTimes.fajr.toEpochMilliseconds())
        val tomorrowMaghrib = Instant.ofEpochMilli(tomorrowTimes.maghrib.toEpochMilliseconds())

        val yesterday = date.minusDays(1)
        val yesterdayTimes = PrayerTimes(
            coordinates,
            DateComponents(yesterday.year, yesterday.monthValue, yesterday.dayOfMonth),
            params
        )
        val yesterdayIsha = Instant.ofEpochMilli(yesterdayTimes.isha.toEpochMilliseconds())

        val phase = when {
            now.isBefore(fajr) -> Phase(PrayerName.ISHA, yesterdayIsha, fajr, PrayerName.FAJR, fajr, false)
            now.isBefore(sunrise) -> Phase(PrayerName.FAJR, fajr, sunrise, PrayerName.SUNRISE, sunrise, false)
            now.isBefore(dhuhr) -> Phase(null, sunrise, dhuhr, PrayerName.DHUHR, dhuhr, false)
            now.isBefore(asr) -> Phase(PrayerName.DHUHR, dhuhr, asr, PrayerName.ASR, asr, false)
            now.isBefore(maghrib) -> Phase(PrayerName.ASR, asr, maghrib, PrayerName.MAGHRIB, maghrib, false)
            now.isBefore(isha) -> Phase(PrayerName.MAGHRIB, maghrib, isha, PrayerName.ISHA, isha, false)
            else -> Phase(PrayerName.ISHA, isha, tomorrowFajr, PrayerName.FAJR, tomorrowFajr, true)
        }

        return DailyPrayerSchedule(
            date = date,
            fajr = fajr,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            yesterdayIsha = yesterdayIsha,
            tomorrowFajr = tomorrowFajr,
            tomorrowMaghrib = tomorrowMaghrib,
            activeWaqt = phase.active,
            activeWaqtStart = phase.activeStart,
            activeWaqtEnd = phase.activeEnd,
            nextEvent = phase.next,
            nextEventTime = phase.nextTime,
            isNextEventTomorrow = phase.isTomorrow
        )
    }

    fun formatTimeCompact(
        instant: Instant,
        zoneId: ZoneId,
        language: AppLanguage
    ): String {
        val raw = COMPACT_TIME_FORMATTER.format(instant.atZone(zoneId))
        return NumberFormatter.localizeDigits(raw, language)
    }

    fun formatTime12hAmPm(
        instant: Instant,
        zoneId: ZoneId,
        language: AppLanguage
    ): String {
        val local = instant.atZone(zoneId)
        return if (language == AppLanguage.ENGLISH) {
            TIME_FORMATTER.format(local)
        } else {
            NumberFormatter.localizeDigits(COMPACT_TIME_FORMATTER.format(local), language)
        }
    }

    fun formatTime(
        instant: Instant,
        zoneId: ZoneId,
        language: AppLanguage
    ): String {
        val local = instant.atZone(zoneId)
        val raw = TIME_FORMATTER.format(local)
        if (language == AppLanguage.ENGLISH) return raw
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

    private data class Phase(
        val active: PrayerName?,
        val activeStart: Instant,
        val activeEnd: Instant,
        val next: PrayerName,
        val nextTime: Instant,
        val isTomorrow: Boolean
    )
}
