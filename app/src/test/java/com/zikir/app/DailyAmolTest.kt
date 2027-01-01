package com.zikir.app

import com.zikir.app.data.model.DailyAmolCatalog
import com.zikir.app.data.model.DailyAmolProgress
import com.zikir.app.data.model.DailyAmolReducer
import com.zikir.app.data.model.DailyAmolStep
import com.zikir.app.data.repository.AssetReader
import com.zikir.app.data.repository.ContentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class DailyAmolTest {
    private val fileReader = AssetReader { path ->
        val candidates = listOf(
            File("src/main/assets/$path"),
            File("app/src/main/assets/$path")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Asset file not found: $path")
        file.readText(Charsets.UTF_8)
    }

    @Test
    fun reducerResetsAutomaticallyOnNewDate() {
        val yesterday = DailyAmolProgress(
            dateIso = "2026-12-31",
            quranDone = true,
            hadithDone = true,
            duroodCount = 100,
            istighfarCount = 50,
            zikirCount = 33
        )
        val today = DailyAmolReducer.forDate(yesterday, "2027-01-01")
        assertEquals("2027-01-01", today.dateIso)
        assertFalse(today.quranDone)
        assertFalse(today.hadithDone)
        assertEquals(0, today.duroodCount)
        assertEquals(0, today.istighfarCount)
        assertEquals(0, today.zikirCount)
        assertEquals(0, DailyAmolReducer.completedCount(today))
        assertEquals(DailyAmolStep.QURAN, DailyAmolReducer.nextIncompleteStep(today))
    }

    @Test
    fun reducerCapsAtTargetAndTriggersCompletionOnce() {
        var state = DailyAmolProgress(dateIso = "2027-01-01", zikirCount = 31)
        val (s32, done32) = DailyAmolReducer.incrementStep(state, DailyAmolStep.ZIKIR, 33, "2027-01-01")
        assertEquals(32, s32.zikirCount)
        assertFalse(done32)

        val (s33, done33) = DailyAmolReducer.incrementStep(s32, DailyAmolStep.ZIKIR, 33, "2027-01-01")
        assertEquals(33, s33.zikirCount)
        assertTrue(done33)

        val (sCap, doneCap) = DailyAmolReducer.incrementStep(s33, DailyAmolStep.ZIKIR, 33, "2027-01-01")
        assertEquals(33, sCap.zikirCount)
        assertFalse(doneCap)

        state = DailyAmolReducer.markQuranDone(sCap, "2027-01-01")
        state = DailyAmolReducer.markHadithDone(state, "2027-01-01")
        assertEquals(3, DailyAmolReducer.completedCount(state))
        assertEquals(DailyAmolStep.DUROOD, DailyAmolReducer.nextIncompleteStep(state))

        state = state.copy(duroodCount = 100, istighfarCount = 100)
        assertEquals(5, DailyAmolReducer.completedCount(state))
        assertNull(DailyAmolReducer.nextIncompleteStep(state))

        val afterResetStep = DailyAmolReducer.resetStep(state, DailyAmolStep.DUROOD, "2027-01-01")
        assertEquals(0, afterResetStep.duroodCount)
        assertEquals(4, DailyAmolReducer.completedCount(afterResetStep))

        val afterResetAll = DailyAmolReducer.resetAll("2027-01-01")
        assertEquals(0, DailyAmolReducer.completedCount(afterResetAll))
    }

    @Test
    fun catalogCoversAll25SurahsAndValidZikirRotation() = runTest {
        val repo = ContentRepository(fileReader)
        val surahs = repo.getSurahs()
        assertEquals(25, surahs.size)
        for (surah in surahs) {
            val ref = DailyAmolCatalog.quranReflectionFor(surah.id)
            assertTrue("Blank themeBn for ${surah.id}", ref.themeBn.isNotBlank())
            assertTrue("Blank themeEn for ${surah.id}", ref.themeEn.isNotBlank())
            assertTrue("Blank reflectBn for ${surah.id}", ref.reflectBn.isNotBlank())
            assertTrue("Blank reflectEn for ${surah.id}", ref.reflectEn.isNotBlank())
        }

        val seenZikirIds = (0L..3L).map { offset ->
            DailyAmolCatalog.zikirForDate(LocalDate.of(2027, 1, 1).plusDays(offset)).id
        }.toSet()
        assertEquals(4, seenZikirIds.size)
        assertEquals(100, DailyAmolCatalog.duroodFormula.target)
        assertEquals(100, DailyAmolCatalog.istighfarFormula.target)
        assertTrue(DailyAmolCatalog.zikirFormulas.all { it.target == 33 && it.ar.isNotBlank() })
    }
}
