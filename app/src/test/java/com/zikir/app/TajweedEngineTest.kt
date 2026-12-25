package com.zikir.app

import com.zikir.app.data.engine.TajweedEngine
import com.zikir.app.data.engine.TajweedRule
import com.zikir.app.data.repository.AssetReader
import com.zikir.app.data.repository.ContentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TajweedEngineTest {
    private val waqfMarks = setOf(
        '\u0615', '\u06D6', '\u06D7', '\u06D8',
        '\u06D9', '\u06DA', '\u06DB', '\u06DC'
    )

    private val fileReader = AssetReader { path ->
        val candidates = listOf(
            File("src/main/assets/$path"),
            File("app/src/main/assets/$path")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Asset file not found: $path")
        file.readText(Charsets.UTF_8)
    }

    private fun extractPairs(text: String): List<Pair<String, TajweedRule>> =
        TajweedEngine.analyze(text).map { span ->
            text.substring(span.start, span.end) to span.rule
        }

    @Test
    fun fatihahHasNoFalsePositives() {
        val ayahs = listOf(
            "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ",
            "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ",
            "الرَّحْمٰنِ الرَّحِيْمِ",
            "مٰلِكِ يَوْمِ الدِّيْنِ",
            "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَعِيْنُ",
            "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ",
            "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّآلِّيْنَ"
        )
        for (ayah in ayahs) {
            assertTrue("Expected no Tajweed spans in '$ayah' but got ${extractPairs(ayah)}", TajweedEngine.analyze(ayah).isEmpty())
        }
    }

    @Test
    fun kafirunHandlesAssimilatedQalqalahAndTatweelIkhfa() {
        // عَبَدْتُّمْ: دْ is assimilated into تّ (Idgham Mutajanisayn), NO Qalqalah on دْ
        val v4 = "وَلَاۤ اَنَا عَابِدٌ مَّا عَبَدْتُّمْ"
        val pairs4 = extractPairs(v4)
        assertFalse("Assimilated دْ in عَبَدْتُّمْ must NOT trigger Qalqalah", pairs4.any { it.second == TajweedRule.QALQALAH })
        assertTrue("Expected IDGHAM_GHUNNAH on دٌ", pairs4.any { it.first == "دٌ" && it.second == TajweedRule.IDGHAM_GHUNNAH })
        assertTrue("Expected GHUNNAH on مَّا", pairs4.any { it.first == "مَّ" && it.second == TajweedRule.GHUNNAH })

        // اَنْـتُمْ: Tatweel (ـ) must be skipped so نْ before ت is detected as Ikhfa
        val v3 = "وَلَاۤ اَنْـتُمْ عٰبِدُوْنَ مَاۤ اَعْبُدُ"
        val pairs3 = extractPairs(v3)
        assertEquals(listOf("نْ" to TajweedRule.IKHFA), pairs3)
    }

    @Test
    fun izharMutlaqDoesNotTriggerIdgham() {
        val words = listOf("الدُّنْيَا", "بُنْيَانٌ", "قِنْوَانٌ", "صِنْوَانٌ")
        for (word in words) {
            val spans = TajweedEngine.analyze(word)
            assertFalse("Izhar Mutlaq '$word' must NOT trigger Idgham: ${extractPairs(word)}",
                spans.any { it.rule == TajweedRule.IDGHAM_GHUNNAH || it.rule == TajweedRule.IDGHAM_NO_GHUNNAH })
        }
    }

    @Test
    fun waqfRulesRespectMutlaqAndExcludeMarksFromSpans() {
        // Waqf Mutlaq (ؕ): cross-word Idgham no-ghunnah must NOT fire
        val mutlaq = "نَوْمٌؕ لَهٗ"
        assertTrue("Waqf Mutlaq should block cross-word Idgham: ${extractPairs(mutlaq)}", TajweedEngine.analyze(mutlaq).isEmpty())

        // Waqf La (ۙ): continuous recitation applies Idgham with Ghunnah, excluding ۙ
        val quraish = "جُوْعٍ ۙ وَّاٰمَنَهُمْ"
        val quraishPairs = extractPairs(quraish)
        assertEquals(listOf("عٍ" to TajweedRule.IDGHAM_GHUNNAH), quraishPairs)

        // Ikhlas v3: Qalqalah strictly on دْ excluding space and ۙ
        val ikhlas3 = "لَمْ يَلِدْ ۙ وَلَمْ يُوْلَدْ"
        val ikhlas3Pairs = extractPairs(ikhlas3)
        assertEquals(
            listOf("دْ" to TajweedRule.QALQALAH, "دْ" to TajweedRule.QALQALAH),
            ikhlas3Pairs
        )
    }

    @Test
    fun ayatAlKursiAndIkhlasAndMasad() {
        val kursi = "سِنَةٌ وَّلَا مَنْ ذَا عِنْدَهٗۤ بِشَىْءٍ مِّنْ عِلْمِهٖ"
        val kursiPairs = extractPairs(kursi)
        assertTrue(kursiPairs.contains("ةٌ" to TajweedRule.IDGHAM_GHUNNAH))
        assertTrue(kursiPairs.contains("نْ" to TajweedRule.IKHFA))
        assertTrue(kursiPairs.contains("ءٍ" to TajweedRule.IDGHAM_GHUNNAH))
        assertTrue(kursiPairs.contains("مِّ" to TajweedRule.GHUNNAH))

        val ikhlas4 = "وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ"
        assertEquals(listOf("نْ" to TajweedRule.IDGHAM_NO_GHUNNAH), extractPairs(ikhlas4))

        val masad5 = "حَبْلٌ مِّنْ مَّسَدٍ"
        val masadPairs = extractPairs(masad5)
        assertTrue(masadPairs.contains("بْ" to TajweedRule.QALQALAH))
        assertTrue(masadPairs.contains("لٌ" to TajweedRule.IDGHAM_GHUNNAH))
        assertTrue(masadPairs.contains("مِّ" to TajweedRule.GHUNNAH))
        assertTrue(masadPairs.contains("نْ" to TajweedRule.IDGHAM_GHUNNAH))
        assertTrue(masadPairs.contains("مَّ" to TajweedRule.GHUNNAH))
    }

    @Test
    fun meemSakinahAndIqlabRules() {
        val meemIkhfa = "رَبَّهُمْ بِهِمْ"
        assertEquals(listOf("مْ" to TajweedRule.IKHFA), extractPairs(meemIkhfa))

        val meemIdgham = "اَطْعَمَهُمْ مِّنْ خَوْفٍ"
        assertEquals(
            listOf(
                "طْ" to TajweedRule.QALQALAH,
                "مْ" to TajweedRule.IDGHAM_GHUNNAH,
                "مِّ" to TajweedRule.GHUNNAH
            ),
            extractPairs(meemIdgham)
        )

        val iqlabNoon = "مِنْ بَعْدِ"
        assertEquals(listOf("نْ" to TajweedRule.IQLAB), extractPairs(iqlabNoon))

        val iqlabTanween = "سَمِيْعٌ بَصِيْرٌ"
        assertEquals(listOf("عٌ" to TajweedRule.IQLAB), extractPairs(iqlabTanween))
    }

    @Test
    fun idghamNaqisSuppressesQalqalahOnTahBeforeTa() {
        val sample = "اَحَطْتُ"
        assertTrue("Expected no Qalqalah on طْ before ت: ${extractPairs(sample)}", TajweedEngine.analyze(sample).isEmpty())
    }

    @Test
    fun allSurahsAndDuasSatisfySpanInvariants() = runTest {
        val repo = ContentRepository(fileReader)
        val surahs = repo.getSurahs()
        val duas = repo.getDuas().duas

        val corpus = buildList {
            for (s in surahs) {
                for (a in s.ayahs) {
                    add("${s.id}:${a.number}" to a.ar)
                }
            }
            for (d in duas) {
                add(d.id to d.ar)
            }
        }

        assertTrue("Expected populated corpus", corpus.size > 100)

        var totalSpans = 0
        for ((key, ar) in corpus) {
            val spans = TajweedEngine.analyze(ar)
            var prevEnd = 0
            for (span in spans) {
                assertTrue("$key: start >= prevEnd (${span.start} < $prevEnd)", span.start >= prevEnd)
                assertTrue("$key: end > start", span.end > span.start)
                assertTrue("$key: end <= length", span.end <= ar.length)
                val slice = ar.substring(span.start, span.end)
                assertFalse("$key: span '$slice' contains whitespace", slice.any { it.isWhitespace() })
                assertFalse("$key: span '$slice' contains waqf mark", slice.any { it in waqfMarks })
                prevEnd = span.end
                totalSpans += 1
            }
        }
        assertTrue("Expected Tajweed spans across corpus, got $totalSpans", totalSpans > 100)
    }
}
