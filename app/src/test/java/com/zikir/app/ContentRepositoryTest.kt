package com.zikir.app

import com.zikir.app.data.model.DuaCatalogDataset
import com.zikir.app.data.repository.AssetReader
import com.zikir.app.data.repository.ContentRepository
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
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
                assertFalse(
                    "Unexpected PUA glyph in ${item.id}:${ayah.number}",
                    ayah.ar.any { it in '\uE000'..'\uF8FF' && it !in '\uE01A'..'\uE020' }
                )
                assertFalse("ZWSP/BOM in ${item.id}:${ayah.number}", ayah.ar.any { it == '\u200B' || it == '\uFEFF' })
            }
        }
    }

    @Test
    fun duasDatasetResolves67CatalogDuasWith60ListedAcross7CategoriesAndOverrides() = runTest {
        val repo = ContentRepository(fileReader)
        val surahsById = repo.getSurahs().associateBy { it.id }
        val duas = repo.getDuas()
        assertEquals(67, duas.duas.size)
        assertEquals(60, duas.listedDuas.size)
        assertEquals(duas.duas.size, duas.duas.map { it.id }.toSet().size)
        assertEquals(
            "Duplicate canonical Arabic text found in catalog.json",
            67,
            duas.duas.map { it.ar.trim() }.toSet().size
        )

        val expectedCatIds = listOf("salah", "after_fard_salah", "morning_evening", "fard_salah_adhkar", "best_six_dhikr", "before_sleep", "daily_duas")
        assertEquals(expectedCatIds, duas.categories.map { it.id })
        val categoriesById = duas.categories.associateBy { it.id }
        assertEquals(
            "https://youtu.be/g6JW4z0ZTjU?si=GC2Ib8b7fH8IRpYg",
            categoriesById["fard_salah_adhkar"]?.referenceVideoUrl
        )
        assertEquals(
            "https://youtu.be/V6nSNQgdUDI?si=Tyub5H4n22o7E9vz",
            categoriesById["best_six_dhikr"]?.referenceVideoUrl
        )
        for (cat in duas.categories) {
            assertTrue("Empty category: ${cat.id}", duas.duasForCategory(cat.id).isNotEmpty())
            assertTrue("Missing subtitleBn on ${cat.id}", cat.subtitleBn.isNotBlank())
            val videoUrl = cat.referenceVideoUrl
            if (cat.id !in setOf("fard_salah_adhkar", "best_six_dhikr")) {
                assertEquals("Unexpected referenceVideoUrl on ${cat.id}", null, videoUrl)
            } else {
                assertTrue("Invalid video URL scheme on ${cat.id}: $videoUrl", videoUrl != null && videoUrl.startsWith("https://"))
            }
        }

        assertEquals(9, duas.duasForCategory("salah").size)
        assertEquals(20, duas.duasForCategory("after_fard_salah").size)
        assertEquals(
            listOf(
                "dua_allahu_akbar",
                "dua_istighfar_short",
                "dua_antas_salam",
                "dua_ayatul_kursi",
                "dua_tasbih_combined",
                "dua_afs_tahlil_yuhyi",
                "dua_afs_hawqalah_azim",
                "dua_yunus",
                "dua_ya_hayyu",
                "dua_hasbiyallah",
                "dua_hasbunallah",
                "dua_afs_rabbi_inni_lima",
                "dua_afs_rabbi_habli",
                "dua_ajirni_minannar",
                "dua_salah_durood",
                "dua_afs_rabbana_atina",
                "dua_afs_rabbir_hamhuma",
                "dua_afs_rabbana_zalamna",
                "dua_rabbana_taqabbal",
                "dua_subhana_rabbika"
            ),
            duas.duasForCategory("after_fard_salah").map { it.id }
        )
        assertEquals(12, duas.duasForCategory("fard_salah_adhkar").size)
        assertEquals(7, duas.duasForCategory("best_six_dhikr").size)
        assertEquals(
            listOf(
                "dua_salah_durood",
                "dua_istighfar",
                "dua_sayyidul_istighfar",
                "dua_ya_zal_jalali",
                "dua_hawqalah",
                "dua_yunus",
                "dua_four_beloved_words"
            ),
            duas.duasForCategory("best_six_dhikr").map { it.id }
        )
        assertEquals(6, duas.duasForCategory("morning_evening").size)
        assertEquals(10, duas.duasForCategory("before_sleep").size)
        assertEquals(10, duas.duasForCategory("daily_duas").size)
        assertEquals(
            listOf(
                "dua_enter_mosque",
                "dua_exit_mosque",
                "dua_wake_up",
                "dua_leave_home",
                "dua_enter_washroom",
                "dua_exit_washroom",
                "dua_before_meal",
                "dua_after_meal",
                "dua_after_wudu",
                "dua_travel_vehicle"
            ),
            duas.duasForCategory("daily_duas").map { it.id }
        )

        // Verify per-category overrides resolve accurately
        assertEquals(7, duas.findDua("morning_evening", "dua_ajirni_minannar")?.repeatCount)
        assertEquals(1, duas.findDua("after_fard_salah", "dua_ajirni_minannar")?.repeatCount)
        assertEquals(7, duas.findDua("morning_evening", "dua_hasbiyallah")?.repeatCount)
        assertEquals(1, duas.findDua("after_fard_salah", "dua_hasbiyallah")?.repeatCount)
        assertEquals(34, duas.findDua("fard_salah_adhkar", "dua_allahu_akbar")?.repeatCount)
        assertEquals(1, duas.findDua("after_fard_salah", "dua_allahu_akbar")?.repeatCount)
        assertEquals(100, duas.findDua("before_sleep", "dua_tasbih_combined")?.repeatCount)
        assertEquals(30, duas.findDua("after_fard_salah", "dua_tasbih_combined")?.repeatCount)

        // Verify Quranic surahRefs pull verbatim from surahs.json
        val ayatulKursiAr = surahsById.getValue("ayat_002_255").ayahs.first().ar
        for (catId in listOf("after_fard_salah", "fard_salah_adhkar", "before_sleep")) {
            assertEquals(ayatulKursiAr, duas.findDua(catId, "dua_ayatul_kursi")?.ar)
        }
        assertTrue(duas.findDua("before_sleep", "dua_ayatul_kursi")!!.titleBn.contains("ঘুমানোর আগে"))

        // Verify raw catalog.json omits duplicated Quranic text on surahRefs entries
        val rawCatalog = Json { ignoreUnknownKeys = true }
            .decodeFromString<DuaCatalogDataset>(fileReader.readText("data/duas/catalog.json"))
        val surahRefItems = rawCatalog.duas.filter { it.surahRefs.isNotEmpty() }
        assertEquals(7, surahRefItems.size)
        for (rawItem in surahRefItems) {
            assertTrue("Expected empty ar on ${rawItem.id}", rawItem.ar.isEmpty())
            assertTrue("Expected empty bnPronunciation on ${rawItem.id}", rawItem.bnPronunciation.isEmpty())
            assertTrue("Expected empty bn on ${rawItem.id}", rawItem.bn.isEmpty())
            assertTrue("Expected empty en on ${rawItem.id}", rawItem.en.isEmpty())
        }

        val specialPrayerOnlyIds = setOf(
            "dua_istikhara",
            "dua_hajat_karb",
            "dua_istighfar_tawbah",
            "dua_istisqa_rain",
            "dua_rain_beneficial",
            "dua_tahajjud_night",
            "dua_duha_istighfar"
        )
        val validCatIds = expectedCatIds.toSet()
        for (dua in duas.duas) {
            if (dua.id in specialPrayerOnlyIds) {
                assertTrue("Special-prayer-only dua should have no categoryIds: ${dua.id}", dua.categoryIds.isEmpty())
            } else {
                assertTrue("Orphaned dua: ${dua.id}", dua.categoryIds.isNotEmpty())
                assertTrue("Unknown categoryId in ${dua.id}", dua.categoryIds.all { it in validCatIds })
            }
            val loc = "catalog/${dua.id}"
            assertTrue("Blank titleBn in $loc", dua.titleBn.isNotBlank())
            assertTrue("Blank titleEn in $loc", dua.titleEn.isNotBlank())
            assertTrue("Blank ar in $loc", dua.ar.isNotBlank())
            assertTrue("Missing bnPronunciation in $loc", dua.bnPronunciation.isNotBlank())
            assertTrue(
                "bnPronunciation has no Bangla chars in $loc",
                dua.bnPronunciation.any { it in '\u0980'..'\u09FF' }
            )
            assertTrue("Blank bn in $loc", dua.bn.isNotBlank())
            assertTrue("Blank en in $loc", dua.en.isNotBlank())
            assertTrue("Missing repeatNoteBn in $loc", dua.repeatNoteBn.isNotBlank())
            assertTrue("Missing repeatNoteEn in $loc", dua.repeatNoteEn.isNotBlank())
            assertTrue("Missing benefitsBn in $loc", dua.benefitsBn.isNotEmpty())
            assertTrue("Missing benefitsEn in $loc", dua.benefitsEn.isNotEmpty())
            assertTrue("Invalid repeatCount in $loc", dua.repeatCount >= 1)
            assertFalse("Forbidden titleBn in $loc", dua.titleBn.contains("আল্লাহুম্মা"))
            assertFalse("Forbidden titleBn in $loc", dua.titleBn.contains("ইয়া হাইয়্যু"))
            assertFalse("Unnormalized U+06E1 in $loc", dua.ar.contains('\u06E1'))
            assertFalse(
                "Unexpected PUA glyph in $loc",
                dua.ar.any { it in '\uE000'..'\uF8FF' && it !in '\uE01A'..'\uE020' }
            )
            assertFalse("ZWSP/BOM in $loc", dua.ar.any { it == '\u200B' || it == '\uFEFF' })
        }

        // Check every resolved dua in every category satisfies all invariants
        for (cat in duas.categories) {
            for (dua in duas.duasForCategory(cat.id)) {
                val loc = "${cat.id}/${dua.id}"
                assertTrue("Blank titleBn in $loc", dua.titleBn.isNotBlank())
                assertTrue("Blank titleEn in $loc", dua.titleEn.isNotBlank())
                assertTrue("Blank ar in $loc", dua.ar.isNotBlank())
                assertTrue("Missing bnPronunciation in $loc", dua.bnPronunciation.isNotBlank())
                assertTrue(
                    "bnPronunciation has no Bangla chars in $loc",
                    dua.bnPronunciation.any { it in '\u0980'..'\u09FF' }
                )
                assertTrue("Blank bn in $loc", dua.bn.isNotBlank())
                assertTrue("Blank en in $loc", dua.en.isNotBlank())
                assertTrue("Missing repeatNoteBn in $loc", dua.repeatNoteBn.isNotBlank())
                assertTrue("Missing repeatNoteEn in $loc", dua.repeatNoteEn.isNotBlank())
                assertTrue("Missing benefitsBn in $loc", dua.benefitsBn.isNotEmpty())
                assertTrue("Missing benefitsEn in $loc", dua.benefitsEn.isNotEmpty())
                assertTrue("Invalid repeatCount in $loc", dua.repeatCount >= 1)
                assertFalse("Forbidden titleBn in $loc", dua.titleBn.contains("আল্লাহুম্মা"))
                assertFalse("Forbidden titleBn in $loc", dua.titleBn.contains("ইয়া হাইয়্যু"))
                assertFalse("Unnormalized U+06E1 in $loc", dua.ar.contains('\u06E1'))
                assertFalse(
                    "Unexpected PUA glyph in $loc",
                    dua.ar.any { it in '\uE000'..'\uF8FF' && it !in '\uE01A'..'\uE020' }
                )
                assertFalse("ZWSP/BOM in $loc", dua.ar.any { it == '\u200B' || it == '\uFEFF' })
            }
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

    @Test
    fun asmaulHusnaDatasetContainsExact99VerifiedNames() = runTest {
        val repo = ContentRepository(fileReader)
        val names = repo.getAsmaulHusna()
        assertEquals(99, names.size)
        assertEquals((1..99).toList(), names.map { it.number })
        assertEquals("Ar-Rahman", names.first().enTransliteration)
        assertEquals("As-Sabur", names.last().enTransliteration)
        for (item in names) {
            assertTrue("Blank ar on #${item.number}", item.ar.isNotBlank())
            assertTrue("Missing Bangla chars in bnName on #${item.number}", item.bnName.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank enTransliteration on #${item.number}", item.enTransliteration.isNotBlank())
            assertTrue("Missing Bangla chars in meaningBn on #${item.number}", item.meaningBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank meaningEn on #${item.number}", item.meaningEn.isNotBlank())
            assertTrue("Missing Bangla chars in descriptionBn on #${item.number}", item.descriptionBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank descriptionEn on #${item.number}", item.descriptionEn.isNotBlank())
            assertTrue("Blank referenceBn on #${item.number}", item.referenceBn.isNotBlank())
            assertTrue("Blank referenceEn on #${item.number}", item.referenceEn.isNotBlank())
            assertFalse("Unnormalized U+06E1 in #${item.number}", item.ar.contains('\u06E1'))
            assertFalse("PUA glyph in #${item.number}", item.ar.any { it in '\uE000'..'\uF8FF' })
            assertFalse("ZWSP/BOM in #${item.number}", item.ar.any { it == '\u200B' || it == '\uFEFF' })
        }
    }

    @Test
    fun islamicMonthsDatasetContains12AuthenticMonthsWithValidReferences() = runTest {
        val repo = ContentRepository(fileReader)
        val dataset = repo.getIslamicMonths()
        assertEquals(12, dataset.months.size)
        assertEquals((1..12).toList(), dataset.months.map { it.number })
        assertEquals(listOf(1, 7, 11, 12), dataset.months.filter { it.isSacredMonth }.map { it.number })
        assertEquals(3, dataset.recurringSunnahs.size)

        val validImportance = setOf("MOST_IMPORTANT", "IMPORTANT")
        for (item in dataset.recurringSunnahs) {
            assertTrue("Invalid importance on recurring: ${item.titleEn}", item.importance in validImportance)
            assertTrue("Missing Bangla title", item.titleBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Missing Bangla detail", item.detailBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Missing Bangla reference", item.referenceBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank English fields", item.titleEn.isNotBlank() && item.detailEn.isNotBlank() && item.referenceEn.isNotBlank())
        }

        for (month in dataset.months) {
            assertFalse("Unnormalized U+06E1 in month ${month.number}", month.arName.contains('\u06E1'))
            assertFalse("PUA glyph in month ${month.number}", month.arName.any { it in '\uE000'..'\uF8FF' })
            assertFalse("ZWSP/BOM in month ${month.number}", month.arName.any { it == '\u200B' || it == '\uFEFF' })
            assertTrue("Missing Bangla name in month ${month.number}", month.nameBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Missing Bangla summary in month ${month.number}", month.summaryBn.any { it in '\u0980'..'\u09FF' })
            if (month.number in setOf(2, 3, 4, 5, 6)) {
                assertTrue("Month ${month.number} must not have unverified specific sunnahs", month.sunnahs.isEmpty())
            }
            if (month.number in setOf(1, 8, 9, 10, 12)) {
                assertTrue(
                    "Month ${month.number} should contain at least one MOST_IMPORTANT sunnah",
                    month.sunnahs.any { it.importance == "MOST_IMPORTANT" }
                )
            }
            for (s in month.sunnahs) {
                assertTrue("Invalid importance on ${month.number}/${s.titleEn}", s.importance in validImportance)
                assertTrue("Missing Bangla title in month ${month.number}", s.titleBn.any { it in '\u0980'..'\u09FF' })
                assertTrue("Missing Bangla detail in month ${month.number}", s.detailBn.any { it in '\u0980'..'\u09FF' })
                assertTrue("Missing Bangla reference in month ${month.number}", s.referenceBn.any { it in '\u0980'..'\u09FF' })
                assertTrue("Blank English fields in month ${month.number}", s.titleEn.isNotBlank() && s.detailEn.isNotBlank() && s.referenceEn.isNotBlank())
            }
        }
    }

    @Test
    fun specialPrayersDatasetContains10VerifiedPrayersWithValidDuaRefs() = runTest {
        val repo = ContentRepository(fileReader)
        val prayers = repo.getSpecialPrayers()
        val duasById = repo.getDuas().duas.associateBy { it.id }

        assertEquals(10, prayers.size)
        assertEquals((1..10).toList(), prayers.map { it.number })
        assertEquals(prayers.size, prayers.map { it.id }.toSet().size)

        val validGroups = setOf("NEED_GUIDANCE", "OCCASIONAL", "DAILY_NAFL")
        for (prayer in prayers) {
            val loc = prayer.id
            assertTrue("Invalid group in $loc: ${prayer.group}", prayer.group in validGroups)
            assertTrue("Blank arName in $loc", prayer.arName.isNotBlank())
            assertFalse("Unnormalized U+06E1 in $loc", prayer.arName.contains('\u06E1'))
            assertFalse("PUA glyph in $loc", prayer.arName.any { it in '\uE000'..'\uF8FF' })
            assertFalse("ZWSP/BOM in $loc", prayer.arName.any { it == '\u200B' || it == '\uFEFF' })
            assertTrue("Missing Bangla chars in nameBn for $loc", prayer.nameBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank nameEn in $loc", prayer.nameEn.isNotBlank())
            assertTrue("Blank shortPurposeBn/En in $loc", prayer.shortPurposeBn.isNotBlank() && prayer.shortPurposeEn.isNotBlank())
            assertTrue("Blank rakatBn/En in $loc", prayer.rakatBn.isNotBlank() && prayer.rakatEn.isNotBlank())
            assertTrue("Blank timingBn/En in $loc", prayer.timingBn.isNotBlank() && prayer.timingEn.isNotBlank())
            assertTrue("Blank modeBn/En in $loc", prayer.modeBn.isNotBlank() && prayer.modeEn.isNotBlank())
            assertTrue("Blank referenceBn/En in $loc", prayer.referenceBn.isNotBlank() && prayer.referenceEn.isNotBlank())
            assertTrue("Empty stepsBn/En in $loc", prayer.stepsBn.isNotEmpty() && prayer.stepsEn.isNotEmpty())
            assertTrue("Empty virtuesBn/En in $loc", prayer.virtuesBn.isNotEmpty() && prayer.virtuesEn.isNotEmpty())
            assertTrue("Blank cautionBn/En in $loc", prayer.cautionBn.isNotBlank() && prayer.cautionEn.isNotBlank())
            for (duaId in prayer.duaRefs) {
                val dua = duasById[duaId]
                assertTrue("Missing duaRef '$duaId' in $loc", dua != null)
            }
        }
    }

    @Test
    fun dailyHadithsDatasetContains30ValidAuthenticItems() = runTest {
        val repo = ContentRepository(fileReader)
        val hadiths = repo.getDailyHadiths()
        assertEquals(30, hadiths.size)
        assertEquals(hadiths.size, hadiths.map { it.id }.toSet().size)
        for (h in hadiths) {
            val loc = h.id
            assertTrue("Blank titleBn/En in $loc", h.titleBn.isNotBlank() && h.titleEn.isNotBlank())
            assertTrue("Missing Bangla chars in titleBn for $loc", h.titleBn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank ar in $loc", h.ar.isNotBlank())
            assertFalse("Unnormalized U+06E1 in $loc", h.ar.contains('\u06E1'))
            assertFalse("PUA glyph in $loc", h.ar.any { it in '\uE000'..'\uF8FF' })
            assertFalse("ZWSP/BOM in $loc", h.ar.any { it == '\u200B' || it == '\uFEFF' })
            assertFalse("HTML leaked in $loc", h.bn.contains("<") || h.en.contains("<"))
            assertTrue("Missing Bangla chars in bn for $loc", h.bn.any { it in '\u0980'..'\u09FF' })
            assertTrue("Blank en in $loc", h.en.isNotBlank())
            assertTrue("Blank referenceBn/En in $loc", h.referenceBn.isNotBlank() && h.referenceEn.isNotBlank())
            assertTrue("Blank actionTipBn/En in $loc", h.actionTipBn.isNotBlank() && h.actionTipEn.isNotBlank())
        }
    }
}
