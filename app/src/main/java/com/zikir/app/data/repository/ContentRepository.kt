package com.zikir.app.data.repository

import android.content.res.AssetManager
import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.AsmaulHusnaDataset
import com.zikir.app.data.model.District
import com.zikir.app.data.model.DuaDataset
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
        return mutex.withLock {
            cachedDuas?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = assetReader.readText("data/duas.json")
                json.decodeFromString<DuaDataset>(raw)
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
}
