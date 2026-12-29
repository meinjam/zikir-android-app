package com.zikir.app

import com.zikir.app.data.engine.ArabicDisplayFormatter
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
        '\u06D9', '\u06DA', '\u06DB', '\u06DC',
        '\uE01A', '\uE01B', '\uE01C', '\uE01D',
        '\uE01E', '\uE01F', '\uE020'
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

    @Test
    fun displayFormatterCentersWaqfMarksAndPreservesSpans() = runTest {
        // Left-projecting zero-width waqf marks (ط U+0615, ج U+06DA): gap AFTER, none before
        val sampleZeroWidth = "وُسْعَهَا\u0615 لَهَا"
        val formattedZw = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleZeroWidth)
        assertEquals("وُسْعَهَا\u0615\u2060 \u2060 لَهَا", formattedZw.text)

        val sampleJeem = "اَخْطَاْنَا\u06DA رَبَّنَا"
        val formattedJeem = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleJeem)
        assertEquals("اَخْطَاْنَا\u06DA\u2060 \u2060 رَبَّنَا", formattedJeem.text)

        // Positive-width PUA waqf marks (وقفة U+E01F, قف U+E01E): gap BEFORE, keep existing space after
        val sampleWaqfah = "عَنَّا\uE01F وَاغْفِرْ"
        val formattedWaqfah = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleWaqfah)
        assertEquals("عَنَّا\u2060 \u2060\uE01F وَاغْفِرْ", formattedWaqfah.text)

        val sampleQif = "وَرُسُلِهٖ\uE01E لَا"
        val formattedQif = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleQif)
        assertEquals("وَرُسُلِهٖ\u2060 \u2060\uE01E لَا", formattedQif.text)

        // Mixed PUA + stacked waqf marks
        val sampleMixed = "رِزْقَهَا\u06D6\uE01C اللّٰهُ"
        val formattedMixed = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleMixed)
        assertEquals("رِزْقَهَا\u06D6\u2060 \u2060\uE01C\u2060 \u2060 اللّٰهُ", formattedMixed.text)

        val sampleQifMutlaq = "فَذَكِّرْ\uE01E\u0615 اِنَّمَاۤ"
        val formattedQifMutlaq = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleQifMutlaq)
        assertEquals("فَذَكِّرْ\u2060 \u2060\uE01E\u0615\u2060 \u2060 اِنَّمَاۤ", formattedQifMutlaq.text)

        // In-word saktah (ۜ U+06DC) must remain untouched
        val sampleSaktah = "بِمُص\u06DCَيْطِرٍ"
        val formattedSaktah = ArabicDisplayFormatter.formatForIndoPakDisplay(sampleSaktah)
        assertEquals(sampleSaktah, formattedSaktah.text)

        val mutlaqWithSpan = "نَوْمٌ\u0615 لَهٗ"
        assertTrue(TajweedEngine.analyze(mutlaqWithSpan).isEmpty())

        // Strong PUA waqf (قف U+E01E) blocks cross-word assimilation just like ؕ
        val qifStop = "مِنْ\uE01E رَّبِّهِ"
        assertTrue("قف (U+E01E) must block cross-word Idgham", TajweedEngine.analyze(qifStop).isEmpty())

        val repo = ContentRepository(fileReader)
        val surahs = repo.getSurahs()
        val duas = repo.getDuas().duas
        for (s in surahs) {
            for (a in s.ayahs) {
                val origSpans = TajweedEngine.analyze(a.ar)
                val formatted = ArabicDisplayFormatter.formatForIndoPakDisplay(a.ar, origSpans)
                assertEquals(origSpans.size, formatted.spans.size)
                for (i in origSpans.indices) {
                    val o = origSpans[i]
                    val r = formatted.spans[i]
                    assertEquals(
                        "${s.id}:${a.number} span $i mismatch",
                        a.ar.substring(o.start, o.end),
                        formatted.text.substring(r.start, r.end)
                    )
                }
            }
        }
        for (d in duas) {
            val origSpans = TajweedEngine.analyze(d.ar)
            val formatted = ArabicDisplayFormatter.formatForIndoPakDisplay(d.ar, origSpans)
            assertEquals(origSpans.size, formatted.spans.size)
            for (i in origSpans.indices) {
                val o = origSpans[i]
                val r = formatted.spans[i]
                assertEquals(
                    "${d.id} span $i mismatch",
                    d.ar.substring(o.start, o.end),
                    formatted.text.substring(r.start, r.end)
                )
            }
        }
    }
}
