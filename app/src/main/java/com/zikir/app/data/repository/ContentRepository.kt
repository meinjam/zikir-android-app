package com.zikir.app.data.repository

import android.content.res.AssetManager
import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.AsmaulHusnaDataset
import com.zikir.app.data.model.DailyHadithDataset
import com.zikir.app.data.model.DailyHadithItem
import com.zikir.app.data.model.District
import com.zikir.app.data.model.DuaCatalogDataset
import com.zikir.app.data.model.DuaCategoriesDataset
import com.zikir.app.data.model.DuaCategory
import com.zikir.app.data.model.DuaDataset
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.IslamicMonthsDataset
import com.zikir.app.data.model.SpecialPrayerItem
import com.zikir.app.data.model.SpecialPrayersDataset
import com.zikir.app.data.model.SurahDataset
import com.zikir.app.data.model.SurahItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

fun interface AssetReader {
    fun readText(path: String): String
}

class AndroidAssetReader(private val assets: AssetManager) : AssetReader {
    override fun readText(path: String): String =
        assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
}

class ContentRepository(private val assetReader: AssetReader) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    @Volatile
    private var cachedSurahs: List<SurahItem>? = null

    @Volatile
    private var cachedDuas: DuaDataset? = null

    @Volatile
    private var cachedDistricts: List<District>? = null

    @Volatile
    private var cachedAsmaulHusna: List<AllahNameItem>? = null

    @Volatile
    private var cachedIslamicMonths: IslamicMonthsDataset? = null

    @Volatile
    private var cachedSpecialPrayers: List<SpecialPrayerItem>? = null

    @Volatile
    private var cachedDailyHadiths: List<DailyHadithItem>? = null

    suspend fun getSurahs(): List<SurahItem> {
        cachedSurahs?.let { return it }
        return mutex.withLock {
            cachedSurahs?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/surahs.json")
                json.decodeFromString<SurahDataset>(raw).surahs
            }
            cachedSurahs = loaded
            loaded
        }
    }

    suspend fun getDuas(): DuaDataset {
        cachedDuas?.let { return it }
        // Load surahs BEFORE acquiring mutex (Kotlin Mutex is non-reentrant).
        val surahsById = getSurahs().associateBy { it.id }
        return mutex.withLock {
            cachedDuas?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val catalogRaw = assetReader.readText("data/duas/catalog.json")
                val categoriesRaw = assetReader.readText("data/duas/categories.json")
                val catalog = json.decodeFromString<DuaCatalogDataset>(catalogRaw)
                val categoriesDataset = json.decodeFromString<DuaCategoriesDataset>(categoriesRaw)

                val categoryIdsByDuaId = mutableMapOf<String, MutableList<String>>()
                for (catConfig in categoriesDataset.categories) {
                    for (entry in catConfig.items) {
                        val list = categoryIdsByDuaId.getOrPut(entry.duaId) { mutableListOf() }
                        if (catConfig.id !in list) {
                            list.add(catConfig.id)
                        }
                    }
                }

                val canonicalById = LinkedHashMap<String, DuaItem>(catalog.duas.size)
                for (item in catalog.duas) {
                    val refs = item.surahRefs.map { refId ->
                        surahsById[refId] ?: error("Unknown surahRef '$refId' in dua '${item.id}'")
                    }
                    val arText = item.ar.ifBlank {
                        refs.joinToString("\n\n") { s -> s.ayahs.joinToString("\n") { it.ar } }
                    }
                    val bnPronText = item.bnPronunciation.ifBlank {
                        refs.joinToString("\n") { s -> s.ayahs.joinToString(" ") { it.bnPronunciation } }
                    }
                    val bnText = item.bn.ifBlank {
                        refs.joinToString("\n") { s -> s.ayahs.joinToString(" ") { it.bn } }
                    }
                    val enText = item.en.ifBlank {
                        refs.joinToString("\n") { s -> s.ayahs.joinToString(" ") { it.en } }
                    }
                    canonicalById[item.id] = DuaItem(
                        id = item.id,
                        categoryIds = categoryIdsByDuaId[item.id].orEmpty().toList(),
                        titleBn = item.titleBn,
                        titleEn = item.titleEn,
                        ar = arText,
                        bnPronunciation = bnPronText,
                        bn = bnText,
                        en = enText,
                        repeatCount = item.repeatCount,
                        repeatNoteBn = item.repeatNoteBn,
                        repeatNoteEn = item.repeatNoteEn,
                        benefitsBn = item.benefitsBn,
                        benefitsEn = item.benefitsEn,
                        referenceBn = item.referenceBn,
                        referenceEn = item.referenceEn
                    )
                }

                val categories = categoriesDataset.categories.map { cfg ->
                    DuaCategory(
                        id = cfg.id,
                        titleBn = cfg.titleBn,
                        titleEn = cfg.titleEn,
                        subtitleBn = cfg.subtitleBn,
                        subtitleEn = cfg.subtitleEn,
                        referenceVideoUrl = cfg.referenceVideoUrl
                    )
                }

                val duasByCategory = LinkedHashMap<String, List<DuaItem>>(categoriesDataset.categories.size)
                for (cfg in categoriesDataset.categories) {
                    duasByCategory[cfg.id] = cfg.items.map { entry ->
                        val base = canonicalById[entry.duaId]
                            ?: error("Unknown duaId '${entry.duaId}' in category '${cfg.id}'")
                        base.copy(
                            titleBn = entry.titleBn ?: base.titleBn,
                            titleEn = entry.titleEn ?: base.titleEn,
                            bnPronunciation = entry.bnPronunciation ?: base.bnPronunciation,
                            bn = entry.bn ?: base.bn,
                            en = entry.en ?: base.en,
                            repeatCount = entry.repeatCount ?: base.repeatCount,
                            repeatNoteBn = entry.repeatNoteBn ?: base.repeatNoteBn,
                            repeatNoteEn = entry.repeatNoteEn ?: base.repeatNoteEn,
                            benefitsBn = entry.benefitsBn ?: base.benefitsBn,
                            benefitsEn = entry.benefitsEn ?: base.benefitsEn,
                            referenceBn = entry.referenceBn ?: base.referenceBn,
                            referenceEn = entry.referenceEn ?: base.referenceEn
                        )
                    }
                }

                DuaDataset(
                    version = catalog.version,
                    categories = categories,
                    duas = canonicalById.values.toList(),
                    duasByCategory = duasByCategory
                )
            }
            cachedDuas = loaded
            loaded
        }
    }

    suspend fun getDistricts(): List<District> {
        cachedDistricts?.let { return it }
        return mutex.withLock {
            cachedDistricts?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/bd_districts.json")
                json.decodeFromString<List<District>>(raw)
            }
            cachedDistricts = loaded
            loaded
        }
    }

    suspend fun getAsmaulHusna(): List<AllahNameItem> {
        cachedAsmaulHusna?.let { return it }
        return mutex.withLock {
            cachedAsmaulHusna?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/asmaul_husna.json")
                json.decodeFromString<AsmaulHusnaDataset>(raw).names
            }
            cachedAsmaulHusna = loaded
            loaded
        }
    }

    suspend fun getIslamicMonths(): IslamicMonthsDataset {
        cachedIslamicMonths?.let { return it }
        return mutex.withLock {
            cachedIslamicMonths?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/islamic_months.json")
                json.decodeFromString<IslamicMonthsDataset>(raw)
            }
            cachedIslamicMonths = loaded
            loaded
        }
    }

    suspend fun getSpecialPrayers(): List<SpecialPrayerItem> {
        cachedSpecialPrayers?.let { return it }
        return mutex.withLock {
            cachedSpecialPrayers?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/special_prayers.json")
                json.decodeFromString<SpecialPrayersDataset>(raw).prayers
            }
            cachedSpecialPrayers = loaded
            loaded
        }
    }

    suspend fun getDailyHadiths(): List<DailyHadithItem> {
        cachedDailyHadiths?.let { return it }
        return mutex.withLock {
            cachedDailyHadiths?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/daily_hadiths.json")
                json.decodeFromString<DailyHadithDataset>(raw).hadiths
            }
            cachedDailyHadiths = loaded
            loaded
        }
    }
}
