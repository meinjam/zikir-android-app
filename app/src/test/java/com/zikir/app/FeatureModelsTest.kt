package com.zikir.app

import com.zikir.app.data.model.ALL_OBLIGATORY_PRAYERS
import com.zikir.app.data.model.AmolStreakCalculator
import com.zikir.app.data.model.CustomTasbih
import com.zikir.app.data.model.DEFAULT_SUNNAH_AMOLS
import com.zikir.app.data.model.TASBIH_PRESETS
import com.zikir.app.data.model.TasbihData
import com.zikir.app.data.model.TasbihReducer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FeatureModelsTest {

    @Test
    fun tasbihIncrement_completesRoundWrapsAndRollsOverDate() {
        var state = TasbihData(
            selectedPresetId = "subhanallah",
            count = 0,
            target = 3,
            rounds = 0,
            todayDateIso = "2026-12-25",
            todayTotal = 10,
            allTimeTotal = 50L
        )

        val (s1, r1) = TasbihReducer.increment(state, "2026-12-26")
        assertFalse(r1)
        assertEquals(1, s1.count)
        assertEquals(0, s1.rounds)
        assertEquals(1, s1.todayTotal)
        assertEquals(51L, s1.allTimeTotal)
        assertEquals("2026-12-26", s1.todayDateIso)

        val (s2, r2) = TasbihReducer.increment(s1, "2026-12-26")
        assertFalse(r2)
        assertEquals(2, s2.count)

        val (s3, r3) = TasbihReducer.increment(s2, "2026-12-26")
        assertTrue(r3)
        assertEquals(3, s3.count)
        assertEquals(1, s3.rounds)
        assertEquals(3, s3.todayTotal)
        assertEquals(53L, s3.allTimeTotal)

        // Next tap starts a fresh cycle from 1 without losing rounds or totals
        val (s4, r4) = TasbihReducer.increment(s3, "2026-12-26")
        assertFalse(r4)
        assertEquals(1, s4.count)
        assertEquals(1, s4.rounds)
        assertEquals(4, s4.todayTotal)
        assertEquals(54L, s4.allTimeTotal)
    }

    @Test
    fun tasbihFreeModeAndResetAndPresetSwitch() {
        val freePreset = TASBIH_PRESETS.first { it.id == "free" }
        val switched = TasbihReducer.selectPreset(
            TasbihData(count = 12, rounds = 2, todayDateIso = "2026-12-26", todayTotal = 12, allTimeTotal = 20L),
            freePreset
        )
        assertEquals("free", switched.selectedPresetId)
        assertEquals(0, switched.target)
        assertEquals(0, switched.count)
        assertEquals(0, switched.rounds)
        assertEquals(12, switched.todayTotal)
        assertEquals(20L, switched.allTimeTotal)

        val (inc1, reached) = TasbihReducer.increment(switched, "2026-12-26")
        assertFalse(reached)
        assertEquals(1, inc1.count)
        assertEquals(0, inc1.rounds)

        val reset = TasbihReducer.resetCurrent(inc1)
        assertEquals(0, reset.count)
        assertEquals(0, reset.rounds)
        assertEquals(13, reset.todayTotal)
        assertEquals(21L, reset.allTimeTotal)
    }

    @Test
    fun amolStreakCalculator_handlesActiveYesterdayBrokenAndEmpty() {
        val today = LocalDate.of(2026, 12, 26)
        assertEquals(0, AmolStreakCalculator.calculateStreak(emptyMap(), today))

        val activeToday = mapOf(
            "2026-12-26" to setOf("prayer_FAJR"),
            "2026-12-25" to setOf("amol_quran"),
            "2026-12-24" to setOf("amol_istighfar"),
            "2026-12-22" to setOf("amol_durood")
        )
        assertEquals(3, AmolStreakCalculator.calculateStreak(activeToday, today))

        // Grace period when today has no entry yet but yesterday did
        val activeYesterday = mapOf(
            "2026-12-25" to setOf("amol_quran"),
            "2026-12-24" to setOf("amol_istighfar")
        )
        assertEquals(2, AmolStreakCalculator.calculateStreak(activeYesterday, today))

        // Broken streak when neither today nor yesterday has entries
        val broken = mapOf(
            "2026-12-24" to setOf("amol_quran")
        )
        assertEquals(0, AmolStreakCalculator.calculateStreak(broken, today))
    }

    @Test
    fun builtInAmolsCountIs18AndCustomTasbihSelectionResetsCurrentCycle() {
        assertEquals(18, ALL_OBLIGATORY_PRAYERS.size + DEFAULT_SUNNAH_AMOLS.size)
        val custom = CustomTasbih(id = "tasbih_1", title = "সুবহানাল্লাহি ওয়া বিহামদিহি", ar = "", target = 100)
        val selected = TasbihReducer.selectCustom(
            TasbihData(count = 15, rounds = 1, todayTotal = 48, allTimeTotal = 200L),
            custom
        )
        assertEquals("tasbih_1", selected.selectedPresetId)
        assertEquals(100, selected.target)
        assertEquals(0, selected.count)
        assertEquals(0, selected.rounds)
        assertEquals(48, selected.todayTotal)
        assertEquals(200L, selected.allTimeTotal)
    }
}
