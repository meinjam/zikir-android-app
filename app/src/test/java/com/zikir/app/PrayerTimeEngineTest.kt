package com.zikir.app

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Madhab
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.PrayerName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class PrayerTimeEngineTest {
    private val dhakaLat = 23.8103
    private val dhakaLng = 90.4125
    private val dhakaZone = ZoneId.of("Asia/Dhaka")
    private val date = LocalDate.of(2026, 12, 24)

    @Test
    fun dhakaKarachiHanafi_timesAreOrderedAndHanafiAsrLaterThanShafi() {
        val noon = date.atTime(LocalTime.NOON).atZone(dhakaZone).toInstant()
        val hanafi = PrayerTimeEngine.calculate(date, noon, dhakaLat, dhakaLng, dhakaZone, CalculationMethod.KARACHI, Madhab.HANAFI)
        val shafi = PrayerTimeEngine.calculate(date, noon, dhakaLat, dhakaLng, dhakaZone, CalculationMethod.KARACHI, Madhab.SHAFI)

        assertTrue(hanafi.fajr.isBefore(hanafi.sunrise))
        assertTrue(hanafi.sunrise.isBefore(hanafi.dhuhr))
        assertTrue(hanafi.dhuhr.isBefore(hanafi.asr))
        assertTrue(hanafi.asr.isBefore(hanafi.maghrib))
        assertTrue(hanafi.maghrib.isBefore(hanafi.isha))
        assertTrue(hanafi.asr.isAfter(shafi.asr))
    }

    @Test
    fun stateMachine_followsSixPhaseBangladeshSchedule() {
        val base = PrayerTimeEngine.calculate(
            date,
            date.atTime(12, 0).atZone(dhakaZone).toInstant(),
            dhakaLat, dhakaLng, dhakaZone
        )

        val beforeFajr = PrayerTimeEngine.calculate(date, base.fajr.minusSeconds(60), dhakaLat, dhakaLng, dhakaZone)
        assertEquals(PrayerName.ISHA, beforeFajr.activeWaqt)
        assertEquals(PrayerName.FAJR, beforeFajr.nextEvent)
        assertFalse(beforeFajr.isNextEventTomorrow)

        val duringFajr = PrayerTimeEngine.calculate(date, base.fajr.plusSeconds(60), dhakaLat, dhakaLng, dhakaZone)
        assertEquals(PrayerName.FAJR, duringFajr.activeWaqt)
        assertEquals(PrayerName.SUNRISE, duringFajr.nextEvent)
        assertFalse(duringFajr.isNextEventTomorrow)

        val afterSunrise = PrayerTimeEngine.calculate(date, base.sunrise.plusSeconds(60), dhakaLat, dhakaLng, dhakaZone)
        assertNull(afterSunrise.activeWaqt)
        assertEquals(PrayerName.DHUHR, afterSunrise.nextEvent)
        assertFalse(afterSunrise.isNextEventTomorrow)

        val duringDhuhr = PrayerTimeEngine.calculate(date, base.dhuhr.plusSeconds(60), dhakaLat, dhakaLng, dhakaZone)
        assertEquals(PrayerName.DHUHR, duringDhuhr.activeWaqt)
        assertEquals(PrayerName.ASR, duringDhuhr.nextEvent)

        val duringAsr = PrayerTimeEngine.calculate(date, base.asr.plusSeconds(60), dhakaLat, dhakaLng, dhakaZone)
        assertEquals(PrayerName.ASR, duringAsr.activeWaqt)
        assertEquals(PrayerName.MAGHRIB, duringAsr.nextEvent)

        val duringMaghrib = PrayerTimeEngine.calculate(date, base.maghrib.plusSeconds(60), dhakaLat, dhakaLng, dhakaZone)
        assertEquals(PrayerName.MAGHRIB, duringMaghrib.activeWaqt)
        assertEquals(PrayerName.ISHA, duringMaghrib.nextEvent)

        val afterIshaInstant: Instant = base.isha.plusSeconds(3600)
        val afterIsha = PrayerTimeEngine.calculate(date, afterIshaInstant, dhakaLat, dhakaLng, dhakaZone)
        assertEquals(PrayerName.ISHA, afterIsha.activeWaqt)
        assertEquals(PrayerName.FAJR, afterIsha.nextEvent)
        assertTrue(afterIsha.isNextEventTomorrow)
        assertTrue(afterIsha.nextEventTime.isAfter(afterIshaInstant))

        // Verify rangeFor, progressFraction, and compact time formatting
        assertEquals(base.fajr to base.sunrise.minusSeconds(60), base.rangeFor(PrayerName.FAJR))
        assertEquals(base.isha to base.tomorrowFajr.minusSeconds(60), base.rangeFor(PrayerName.ISHA))
        assertTrue(duringDhuhr.progressFraction(base.dhuhr.plusSeconds(60)) in 0f..1f)
        assertTrue(beforeFajr.progressFraction(base.fajr.minusSeconds(60)) in 0f..1f)
        val compactBn = PrayerTimeEngine.formatTimeCompact(
            base.fajr,
            dhakaZone,
            com.zikir.app.data.model.AppLanguage.BANGLA
        )
        val compactEn = PrayerTimeEngine.formatTimeCompact(
            base.fajr,
            dhakaZone,
            com.zikir.app.data.model.AppLanguage.ENGLISH
        )
        assertTrue(compactBn.contains(":") && compactBn.any { it in '০'..'৯' })
        assertTrue(compactEn.contains(":") && compactEn.any { it in '0'..'9' })
        assertEquals(base.fajr.minusSeconds(60), base.sehriEnd)
        assertEquals(base.maghrib, base.iftar)
        val amPmEn = PrayerTimeEngine.formatTime12hAmPm(
            base.isha,
            dhakaZone,
            com.zikir.app.data.model.AppLanguage.ENGLISH
        )
        assertTrue(amPmEn.contains("PM"))

        // Verify forbidden prayer windows
        assertEquals(base.sunrise, base.forbiddenMorningStart)
        assertEquals(base.sunrise.plusSeconds(15 * 60), base.forbiddenMorningEnd)
        assertEquals(base.dhuhr.minusSeconds(9 * 60), base.forbiddenNoonStart)
        assertEquals(base.dhuhr.minusSeconds(60), base.forbiddenNoonEnd)
        assertEquals(base.maghrib.minusSeconds(15 * 60), base.forbiddenEveningStart)
        assertEquals(base.maghrib.minusSeconds(60), base.forbiddenEveningEnd)

        // Verify Nafl prayer windows and last third of night
        assertEquals(base.sunrise.plusSeconds(16 * 60), base.duhaStart)
        assertEquals(base.dhuhr.minusSeconds(10 * 60), base.duhaEnd)
        assertTrue(base.duhaStart.isBefore(base.duhaEnd))
        assertTrue(base.lastThirdOfNightStart.isAfter(base.maghrib))
        assertTrue(base.lastThirdOfNightStart.isBefore(base.tomorrowFajr))
        val nightSeconds = java.time.Duration.between(base.maghrib, base.tomorrowFajr).seconds
        val lastThirdSeconds = java.time.Duration.between(base.lastThirdOfNightStart, base.tomorrowFajr).seconds
        assertEquals(nightSeconds / 3L, lastThirdSeconds)

        // Verify nextSehriEnd and nextIftar switch to tomorrow after today's passes
        assertEquals(base.sehriEnd, base.nextSehriEnd(base.sehriEnd.minusSeconds(60)))
        assertEquals(base.tomorrowFajr.minusSeconds(60), base.nextSehriEnd(base.sehriEnd.plusSeconds(60)))
        assertEquals(base.iftar, base.nextIftar(base.iftar.minusSeconds(60)))
        assertEquals(base.tomorrowMaghrib, base.nextIftar(base.iftar.plusSeconds(60)))
    }

    @Test
    fun heroSlides_showCarouselOnlyWhenMultiplePrayersOverlap() {
        val base = PrayerTimeEngine.calculate(
            date,
            date.atTime(12, 0).atZone(dhakaZone).toInstant(),
            dhakaLat, dhakaLng, dhakaZone
        )

        val beforeFajrSlides = base.activeHeroSlides(base.fajr.minusSeconds(60))
        assertEquals(2, beforeFajrSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.ISHA, beforeFajrSlides[0].type)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.TAHAJJUD, beforeFajrSlides[1].type)

        val fajrSlides = base.activeHeroSlides(base.fajr.plusSeconds(60))
        assertEquals(1, fajrSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.FAJR, fajrSlides[0].type)

        val morningForbiddenSlides = base.activeHeroSlides(base.sunrise.plusSeconds(60))
        assertEquals(1, morningForbiddenSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.FORBIDDEN_MORNING, morningForbiddenSlides[0].type)

        val duhaSlides = base.activeHeroSlides(base.duhaStart.plusSeconds(60))
        assertEquals(1, duhaSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.DUHA, duhaSlides[0].type)
        assertEquals(com.zikir.app.data.engine.HeroSlideKind.NAFL, duhaSlides[0].kind)

        val noonForbiddenSlides = base.activeHeroSlides(base.forbiddenNoonStart.plusSeconds(60))
        assertEquals(1, noonForbiddenSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.FORBIDDEN_NOON, noonForbiddenSlides[0].type)

        val dhuhrSlides = base.activeHeroSlides(base.dhuhr.plusSeconds(60))
        assertEquals(1, dhuhrSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.DHUHR, dhuhrSlides[0].type)

        val asrSlides = base.activeHeroSlides(base.asr.plusSeconds(60))
        assertEquals(1, asrSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.ASR, asrSlides[0].type)

        val maghribSlides = base.activeHeroSlides(base.maghrib.plusSeconds(60))
        assertEquals(2, maghribSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.MAGHRIB, maghribSlides[0].type)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.AWWABIN, maghribSlides[1].type)

        val ishaSlides = base.activeHeroSlides(base.isha.plusSeconds(60))
        assertEquals(2, ishaSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.ISHA, ishaSlides[0].type)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.TAHAJJUD, ishaSlides[1].type)

        // Verify forbidden evening detection & Hero slides (FORBIDDEN_EVENING + ASR)
        assertTrue(base.isForbiddenTime(base.forbiddenMorningStart.plusSeconds(60)))
        assertTrue(base.isForbiddenTime(base.forbiddenNoonStart.plusSeconds(60)))
        assertTrue(base.isForbiddenTime(base.forbiddenEveningStart.plusSeconds(60)))
        assertFalse(base.isForbiddenTime(base.dhuhr.plusSeconds(60)))
        val eveningForbiddenSlides = base.activeHeroSlides(base.forbiddenEveningStart.plusSeconds(60))
        assertEquals(2, eveningForbiddenSlides.size)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.FORBIDDEN_EVENING, eveningForbiddenSlides[0].type)
        assertEquals(com.zikir.app.data.engine.HeroSlideType.ASR, eveningForbiddenSlides[1].type)

        // Verify Friday Jummah label
        assertEquals("জুমআ", com.zikir.app.ui.i18n.BnStrings.prayerLabel(PrayerName.DHUHR, isFriday = true))
        assertEquals("যোহর", com.zikir.app.ui.i18n.BnStrings.prayerLabel(PrayerName.DHUHR, isFriday = false))
        assertEquals("Jummah", com.zikir.app.ui.i18n.EnStrings.prayerLabel(PrayerName.DHUHR, isFriday = true))
        assertEquals("Dhuhr", com.zikir.app.ui.i18n.EnStrings.prayerLabel(PrayerName.DHUHR, isFriday = false))
    }
}
