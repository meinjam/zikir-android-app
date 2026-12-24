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
    }
}
