package com.zikir.app

import com.zikir.app.data.engine.ContentSearchEngine
import com.zikir.app.data.repository.AssetReader
import com.zikir.app.data.repository.ContentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ContentSearchEngineTest {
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
    fun globalSearchFindsAyatulKursiInDuasAndSurahs() = runTest {
        val repo = ContentRepository(fileReader)
        val duas = repo.getDuas()
        val surahs = repo.getSurahs()

        val duaHits = ContentSearchEngine.searchDuas("আয়াতুল কুরসি", duas)
        val surahHits = ContentSearchEngine.searchSurahs("আয়াতুল কুরসি", surahs)

        assertTrue("Expected dua_ayatul_kursi in results", duaHits.any { it.dua.id == "dua_ayatul_kursi" })
        assertTrue("Expected ayat_002_255 in results", surahHits.any { it.id == "ayat_002_255" })
    }

    @Test
    fun duaSearchMatchesTitlesCategoriesAndKeywords() = runTest {
        val repo = ContentRepository(fileReader)
        val duas = repo.getDuas()

        val mosqueHits = ContentSearchEngine.searchDuas("মসজিদ", duas).map { it.dua.id }
        assertTrue(mosqueHits.contains("dua_enter_mosque"))
        assertTrue(mosqueHits.contains("dua_exit_mosque"))

        val sleepHits = ContentSearchEngine.searchDuas("ঘুম", duas)
        assertTrue(sleepHits.isNotEmpty())
        assertTrue(sleepHits.any { it.primaryCategoryId == "before_sleep" })

        val ahmadullahHits = ContentSearchEngine.searchDuas("আহমাদুল্লাহ", duas)
        assertTrue(ahmadullahHits.isNotEmpty())
        assertTrue(ahmadullahHits.any { it.primaryCategoryId in setOf("fard_salah_adhkar", "best_six_dhikr") })

        assertTrue(ContentSearchEngine.searchDuas("   ", duas).isEmpty())
    }

    @Test
    fun allahNamesSearchSupportsHarakatFreeArabicAndLocalizedDigits() = runTest {
        val repo = ContentRepository(fileReader)
        val names = repo.getAsmaulHusna()

        val arHits = ContentSearchEngine.searchAllahNames("الرحمن", names)
        assertEquals(1, arHits.first().number)
        assertEquals("Ar-Rahman", arHits.first().enTransliteration)

        val bnDigitHits = ContentSearchEngine.searchAllahNames("৯৯", names)
        assertEquals(99, bnDigitHits.first().number)

        val asciiDigitHits = ContentSearchEngine.searchAllahNames("99", names)
        assertEquals(99, asciiDigitHits.first().number)

        assertEquals(99, ContentSearchEngine.searchAllahNames("", names).size)
    }

    @Test
    fun surahSearchMatchesNumberAndBanglaName() = runTest {
        val repo = ContentRepository(fileReader)
        val surahs = repo.getSurahs()

        assertEquals("surah_112", ContentSearchEngine.searchSurahs("112", surahs).first().id)
        assertEquals("surah_112", ContentSearchEngine.searchSurahs("ইখলাস", surahs).first().id)
        assertEquals(surahs.size, ContentSearchEngine.searchSurahs("", surahs).size)
    }

    @Test
    fun specialPrayersAndNewDuasAreSearchableInBanglaEnglishAndArabic() = runTest {
        val repo = ContentRepository(fileReader)
        val prayers = repo.getSpecialPrayers()
        val duas = repo.getDuas()

        assertEquals("salatul_istikhara", ContentSearchEngine.searchSpecialPrayers("ইস্তিখারা", prayers).first().id)
        assertTrue(ContentSearchEngine.searchSpecialPrayers("বৃষ্টি", prayers).any { it.id == "salatul_istisqa" })
        assertTrue(ContentSearchEngine.searchSpecialPrayers("হাজত", prayers).any { it.id == "salatul_hajat" })
        assertTrue(ContentSearchEngine.searchSpecialPrayers("istisqa", prayers).any { it.id == "salatul_istisqa" })
        assertEquals("salatul_istikhara", ContentSearchEngine.searchSpecialPrayers("صلاة الاستخارة", prayers).first().id)
        assertEquals(10, ContentSearchEngine.searchSpecialPrayers("", prayers).size)

        assertTrue(ContentSearchEngine.searchDuas("ইস্তিখারা", duas).none { it.dua.id == "dua_istikhara" })
        assertTrue(ContentSearchEngine.searchDuas("বৃষ্টি", duas).none { it.dua.id == "dua_istisqa_rain" })
    }
}
