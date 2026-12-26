package com.zikir.app

import com.zikir.app.data.repository.AssetReader
import com.zikir.app.data.repository.ContentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ContentRepositoryTest {
    private val fileReader = AssetReader { path ->
        val candidates = listOf(
            File("src/main/assets/$path"),
            File("app/src/main/assets/$path")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Asset file not found: $path (cwd=${File(".").absolutePath})")
        file.readText(Charsets.UTF_8)
    }

    private val expectedCounts = mapOf(
        "surah_001" to 7,
        "ayat_002_001_004" to 4,
        "ayat_002_255" to 1,
        "ayat_002_285_286" to 2,
        "ayat_029_56_60" to 5,
        "ayat_037_180_182" to 3,
        "ayat_059_22_24" to 3,
        "ayat_087_14_19" to 6,
        "ayat_088_17_26" to 10,
        "ayat_089_27_30" to 4,
        "surah_093" to 11,
        "surah_095" to 8,
        "surah_097" to 5,
        "ayat_100_09_11" to 3,
        "surah_103" to 3,
        "surah_105" to 5,
        "surah_106" to 4,
        "surah_107" to 7,
        "surah_108" to 3,
        "surah_109" to 6,
        "surah_110" to 3,
        "surah_111" to 5,
        "surah_112" to 4,
        "surah_113" to 5,
        "surah_114" to 6
    )

    @Test
    fun surahsDatasetContainsExact25VerifiedItems() = runTest {
        val repo = ContentRepository(fileReader)
        val surahs = repo.getSurahs()
        assertEquals(25, surahs.size)
        assertEquals(surahs.size, surahs.map { it.id }.toSet().size)
        assertEquals(surahs.map { it.surahNumber }.sorted(), surahs.map { it.surahNumber })
        for (item in surahs) {
            assertEquals("Count mismatch for ${item.id}", expectedCounts[item.id], item.ayahs.size)
            assertTrue("Missing সূরা prefix in ${item.id}: ${item.nameBn}", item.nameBn.startsWith("সূরা "))
            assertTrue("Missing Surah prefix in ${item.id}: ${item.nameEn}", item.nameEn.startsWith("Surah "))
            if (item.id == "surah_001" || item.type == "ayat") {
                assertFalse("Unexpected bismillah on ${item.id}", item.showBismillah)
            } else {
                assertTrue("Expected bismillah on ${item.id}", item.showBismillah)
            }
            for (ayah in item.ayahs) {
                assertTrue(ayah.ar.isNotBlank())
                assertTrue("Missing bnPronunciation in ${item.id}:${ayah.number}", ayah.bnPronunciation.isNotBlank())
                assertTrue(
                    "bnPronunciation has no Bangla chars in ${item.id}:${ayah.number}",
                    ayah.bnPronunciation.any { it in '\u0980'..'\u09FF' }
                )
                assertTrue(ayah.bn.isNotBlank())
                assertTrue(ayah.en.isNotBlank())
                assertFalse("HTML leaked in ${item.id}:${ayah.number}", ayah.bn.contains("<") || ayah.en.contains("<"))
                assertFalse("Unnormalized U+06E1 in ${item.id}:${ayah.number}", ayah.ar.contains('\u06E1'))
                assertFalse("PUA glyph in ${item.id}:${ayah.number}", ayah.ar.any { it in '\uE000'..'\uF8FF' })
                assertFalse("ZWSP/BOM in ${item.id}:${ayah.number}", ayah.ar.any { it == '\u200B' || it == '\uFEFF' })
            }
        }
    }

    @Test
    fun duasDatasetContains33VerifiedItemsAcross7CategoriesWithVirtues() = runTest {
        val repo = ContentRepository(fileReader)
        val duas = repo.getDuas()
        assertEquals(33, duas.duas.size)
        val expectedCatIds = listOf("salah", "after_salah", "fard_salah_adhkar", "best_six_dhikr", "morning_evening", "daily_dhikr", "relief_provision")
        assertEquals(expectedCatIds, duas.categories.map { it.id })
        for (cat in duas.categories) {
            assertTrue("Empty category: ${cat.id}", duas.duas.any { cat.id in it.categoryIds })
            assertTrue("Missing subtitleBn on ${cat.id}", cat.subtitleBn.isNotBlank())
        }
        assertEquals(9, duas.duas.count { "salah" in it.categoryIds })
        assertEquals(12, duas.duas.count { "fard_salah_adhkar" in it.categoryIds })
        assertEquals(7, duas.duas.count { "best_six_dhikr" in it.categoryIds })
        assertEquals(
            listOf(
                "dua_durood_short",
                "dua_istighfar",
                "dua_sayyidul_istighfar",
                "dua_ya_zal_jalali",
                "dua_hawqalah",
                "dua_yunus",
                "dua_four_beloved_words"
            ),
            duas.duas.filter { "best_six_dhikr" in it.categoryIds }.map { it.id }
        )
        assertEquals(duas.duas.size, duas.duas.map { it.id }.toSet().size)
        val validCatIds = expectedCatIds.toSet()
        for (dua in duas.duas) {
            assertTrue("Unknown categoryId in ${dua.id}", dua.categoryIds.all { it in validCatIds })
            assertTrue(dua.titleBn.isNotBlank())
            assertTrue(dua.titleEn.isNotBlank())
            assertTrue(dua.ar.isNotBlank())
            assertTrue("Missing bnPronunciation in ${dua.id}", dua.bnPronunciation.isNotBlank())
            assertTrue(
                "bnPronunciation has no Bangla chars in ${dua.id}",
                dua.bnPronunciation.any { it in '\u0980'..'\u09FF' }
            )
            assertTrue(dua.bn.isNotBlank())
            assertTrue(dua.en.isNotBlank())
            assertTrue("Missing repeatNoteBn in ${dua.id}", dua.repeatNoteBn.isNotBlank())
            assertTrue("Missing repeatNoteEn in ${dua.id}", dua.repeatNoteEn.isNotBlank())
            assertTrue("Missing benefitsBn in ${dua.id}", dua.benefitsBn.isNotEmpty())
            assertTrue("Missing benefitsEn in ${dua.id}", dua.benefitsEn.isNotEmpty())
            assertTrue(dua.repeatCount >= 1)
            assertFalse(dua.titleBn.contains("আল্লাহুম্মা"))
            assertFalse(dua.titleBn.contains("ইয়া হাইয়্যু"))
            assertFalse("Unnormalized U+06E1 in ${dua.id}", dua.ar.contains('\u06E1'))
            assertFalse("PUA glyph in ${dua.id}", dua.ar.any { it in '\uE000'..'\uF8FF' })
            assertFalse("ZWSP/BOM in ${dua.id}", dua.ar.any { it == '\u200B' || it == '\uFEFF' })
        }
    }

    @Test
    fun districtsDatasetContainsAll64BangladeshDistricts() = runTest {
        val repo = ContentRepository(fileReader)
        val districts = repo.getDistricts()
        assertEquals(64, districts.size)
        assertEquals(64, districts.map { it.id }.toSet().size)
        assertTrue(districts.any { it.id == "dhaka" })
        for (d in districts) {
            assertTrue("lat out of BD bounds: $d", d.lat in 20.5..26.7)
            assertTrue("lng out of BD bounds: $d", d.lng in 88.0..92.7)
        }
    }
}
