package com.zikir.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zikir.app.data.model.AmolTrackerData
import com.zikir.app.data.model.CustomAmol
import com.zikir.app.data.model.CustomTasbih
import com.zikir.app.data.model.DailyAmolProgress
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.TASBIH_PRESETS
import com.zikir.app.data.model.TasbihData
import com.zikir.app.data.model.prayerAmolId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.featuresDataStore: DataStore<Preferences> by preferencesDataStore(name = "zikir_features")

class FeatureRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val AMOL_TRACKER_JSON = stringPreferencesKey("amol_tracker_json")
        val TASBIH_JSON = stringPreferencesKey("tasbih_json")
        val DAILY_AMOL_JSON = stringPreferencesKey("daily_amol_json")
    }

    val amolTrackerData: Flow<AmolTrackerData> = context.featuresDataStore.data.map { prefs ->
        prefs[Keys.AMOL_TRACKER_JSON]?.let { raw ->
            runCatching { json.decodeFromString<AmolTrackerData>(raw) }.getOrNull()
        } ?: AmolTrackerData()
    }

    val tasbihData: Flow<TasbihData> = context.featuresDataStore.data.map { prefs ->
        prefs[Keys.TASBIH_JSON]?.let { raw ->
            runCatching { json.decodeFromString<TasbihData>(raw) }.getOrNull()
        } ?: TasbihData()
    }

    val dailyAmolProgress: Flow<DailyAmolProgress> = context.featuresDataStore.data.map { prefs ->
        prefs[Keys.DAILY_AMOL_JSON]?.let { raw ->
            runCatching { json.decodeFromString<DailyAmolProgress>(raw) }.getOrNull()
        } ?: DailyAmolProgress()
    }

    suspend fun updateDailyAmol(transform: (DailyAmolProgress) -> DailyAmolProgress) {
        context.featuresDataStore.edit { prefs ->
            val current = prefs[Keys.DAILY_AMOL_JSON]?.let { raw ->
                runCatching { json.decodeFromString<DailyAmolProgress>(raw) }.getOrNull()
            } ?: DailyAmolProgress()
            val updated = transform(current)
            if (updated != current) {
                prefs[Keys.DAILY_AMOL_JSON] = json.encodeToString(updated)
            }
        }
    }

    suspend fun markAmolCompleted(dateIso: String, amolId: String) {
        updateAmolData { current ->
            val existing = current.completedByDate[dateIso].orEmpty()
            if (amolId in existing) return@updateAmolData current
            val nextMap = current.completedByDate.toMutableMap()
            nextMap[dateIso] = existing + amolId
            current.copy(completedByDate = pruneOldDates(nextMap, dateIso))
        }
    }

    suspend fun toggleAmol(dateIso: String, amolId: String) {
        updateAmolData { current ->
            val daySet = current.completedByDate[dateIso].orEmpty().toMutableSet()
            if (!daySet.add(amolId)) {
                daySet.remove(amolId)
            }
            val nextMap = current.completedByDate.toMutableMap()
            if (daySet.isEmpty()) {
                nextMap.remove(dateIso)
            } else {
                nextMap[dateIso] = daySet
            }
            current.copy(completedByDate = pruneOldDates(nextMap, dateIso))
        }
    }

    suspend fun togglePrayerBonus(dateIso: String, bonusId: String) {
        updateAmolData { current ->
            val daySet = current.prayerBonusesByDate[dateIso].orEmpty().toMutableSet()
            if (!daySet.add(bonusId)) {
                daySet.remove(bonusId)
            }
            val nextMap = current.prayerBonusesByDate.toMutableMap()
            if (daySet.isEmpty()) {
                nextMap.remove(dateIso)
            } else {
                nextMap[dateIso] = daySet
            }
            current.copy(prayerBonusesByDate = pruneOldDates(nextMap, dateIso))
        }
    }

    suspend fun syncPrayerSetForDate(dateIso: String, prayers: Set<PrayerName>) {
        updateAmolData { current ->
            val existing = current.completedByDate[dateIso].orEmpty()
            val nonPrayer = existing.filterNot { it.startsWith("prayer_") }.toSet()
            val prayerIds = prayers.map { prayerAmolId(it) }.toSet()
            val merged = nonPrayer + prayerIds
            if (merged == existing) return@updateAmolData current

            val nextMap = current.completedByDate.toMutableMap()
            if (merged.isEmpty()) {
                nextMap.remove(dateIso)
            } else {
                nextMap[dateIso] = merged
            }
            current.copy(completedByDate = pruneOldDates(nextMap, dateIso))
        }
    }

    suspend fun addCustomAmol(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        updateAmolData { current ->
            val id = "custom_${System.currentTimeMillis()}"
            current.copy(customAmols = current.customAmols + CustomAmol(id = id, title = trimmed))
        }
    }

    suspend fun deleteCustomAmol(id: String) {
        updateAmolData { current ->
            val remaining = current.customAmols.filterNot { it.id == id }
            val cleanedDates = current.completedByDate.mapValues { (_, set) ->
                set - id
            }.filterValues { it.isNotEmpty() }
            current.copy(
                customAmols = remaining,
                completedByDate = cleanedDates
            )
        }
    }

    suspend fun addCustomTasbih(title: String, ar: String, target: Int) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        val item = CustomTasbih(
            id = "tasbih_${System.currentTimeMillis()}",
            title = trimmedTitle,
            ar = ar.trim(),
            target = target.coerceAtLeast(0)
        )
        updateTasbih { current ->
            current.copy(
                customTasbihs = current.customTasbihs + item,
                selectedPresetId = item.id,
                target = item.target,
                count = 0,
                rounds = 0
            )
        }
    }

    suspend fun deleteCustomTasbih(id: String) {
        updateTasbih { current ->
            val remaining = current.customTasbihs.filterNot { it.id == id }
            if (current.selectedPresetId == id) {
                val fallback = TASBIH_PRESETS.first()
                current.copy(
                    customTasbihs = remaining,
                    selectedPresetId = fallback.id,
                    target = fallback.defaultTarget,
                    count = 0,
                    rounds = 0
                )
            } else {
                current.copy(customTasbihs = remaining)
            }
        }
    }

    suspend fun updateTasbih(transform: (TasbihData) -> TasbihData) {
        context.featuresDataStore.edit { prefs ->
            val current = prefs[Keys.TASBIH_JSON]?.let { raw ->
                runCatching { json.decodeFromString<TasbihData>(raw) }.getOrNull()
            } ?: TasbihData()
            val updated = transform(current)
            prefs[Keys.TASBIH_JSON] = json.encodeToString(updated)
        }
    }

    private suspend fun updateAmolData(transform: (AmolTrackerData) -> AmolTrackerData) {
        context.featuresDataStore.edit { prefs ->
            val current = prefs[Keys.AMOL_TRACKER_JSON]?.let { raw ->
                runCatching { json.decodeFromString<AmolTrackerData>(raw) }.getOrNull()
            } ?: AmolTrackerData()
            val updated = transform(current)
            if (updated != current) {
                prefs[Keys.AMOL_TRACKER_JSON] = json.encodeToString(updated)
            }
        }
    }

    private fun pruneOldDates(
        map: Map<String, Set<String>>,
        referenceDateIso: String
    ): Map<String, Set<String>> {
        val cutoff = runCatching { LocalDate.parse(referenceDateIso).minusDays(60) }.getOrNull()
            ?: return map
        return map.filterKeys { key ->
            val date = runCatching { LocalDate.parse(key) }.getOrNull()
            date == null || !date.isBefore(cutoff)
        }
    }
}
