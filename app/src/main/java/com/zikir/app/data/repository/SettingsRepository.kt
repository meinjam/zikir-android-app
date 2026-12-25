package com.zikir.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zikir.app.data.model.ALL_OBLIGATORY_PRAYERS
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.District
import com.zikir.app.data.model.HijriTransition
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zikirDataStore: DataStore<Preferences> by preferencesDataStore(name = "zikir_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SHOW_BANGLA_PRONUNCIATION = booleanPreferencesKey("show_bangla_pronunciation")
        val SHOW_ENGLISH_TRANSLATION = booleanPreferencesKey("show_english_translation")
        val SHOW_REPEAT_COUNTER = booleanPreferencesKey("show_repeat_counter")
        val TAJWEED_COLOR_ENABLED = booleanPreferencesKey("tajweed_color_enabled")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_FONT_SIZE = floatPreferencesKey("translation_font_size")
        val LOCATION_SOURCE = stringPreferencesKey("location_source")
        val SELECTED_DISTRICT_ID = stringPreferencesKey("selected_district_id")
        val GPS_LAT = doublePreferencesKey("gps_lat")
        val GPS_LNG = doublePreferencesKey("gps_lng")
        val GPS_LABEL_BN = stringPreferencesKey("gps_label_bn")
        val GPS_LABEL_EN = stringPreferencesKey("gps_label_en")
        val HIJRI_TRANSITION = stringPreferencesKey("hijri_transition")
        val HIJRI_OFFSET_DAYS = intPreferencesKey("hijri_offset_days")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ENABLED_PRAYERS = stringSetPreferencesKey("enabled_prayers")
        val PRAYER_TRACKER_DATE = stringPreferencesKey("prayer_tracker_date")
        val PRAYER_TRACKER_DONE = stringSetPreferencesKey("prayer_tracker_done")
    }

    val prayerTracker: Flow<Pair<String, Set<PrayerName>>> = context.zikirDataStore.data.map { prefs ->
        val dateIso = prefs[Keys.PRAYER_TRACKER_DATE] ?: ""
        val done = prefs[Keys.PRAYER_TRACKER_DONE]
            ?.mapNotNull { runCatching { PrayerName.valueOf(it) }.getOrNull() }
            ?.toSet()
            ?: emptySet()
        dateIso to done
    }

    val settings: Flow<UserSettings> = context.zikirDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val language = prefs[Keys.APP_LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.BANGLA
        val locSource = prefs[Keys.LOCATION_SOURCE]?.let { runCatching { LocationSource.valueOf(it) }.getOrNull() }
            ?: LocationSource.DISTRICT
        val transition = prefs[Keys.HIJRI_TRANSITION]?.let { runCatching { HijriTransition.valueOf(it) }.getOrNull() }
            ?: HijriTransition.MAGHRIB
        val prayers = prefs[Keys.ENABLED_PRAYERS]
            ?.mapNotNull { runCatching { PrayerName.valueOf(it) }.getOrNull() }
            ?.toSet()
            ?: ALL_OBLIGATORY_PRAYERS

        UserSettings(
            themeMode = theme,
            appLanguage = language,
            showBanglaPronunciation = prefs[Keys.SHOW_BANGLA_PRONUNCIATION] ?: true,
            showEnglishTranslation = prefs[Keys.SHOW_ENGLISH_TRANSLATION] ?: false,
            showRepeatCounter = prefs[Keys.SHOW_REPEAT_COUNTER] ?: true,
            tajweedColorEnabled = prefs[Keys.TAJWEED_COLOR_ENABLED] ?: true,
            arabicFontSizeSp = (prefs[Keys.ARABIC_FONT_SIZE] ?: 30f).coerceIn(22f, 40f),
            translationFontSizeSp = (prefs[Keys.TRANSLATION_FONT_SIZE] ?: 17f).coerceIn(14f, 24f),
            locationSource = locSource,
            selectedDistrictId = prefs[Keys.SELECTED_DISTRICT_ID] ?: "dhaka",
            gpsLat = prefs[Keys.GPS_LAT],
            gpsLng = prefs[Keys.GPS_LNG],
            gpsLabelBn = prefs[Keys.GPS_LABEL_BN],
            gpsLabelEn = prefs[Keys.GPS_LABEL_EN],
            hijriTransition = transition,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET_DAYS] ?: 0).coerceIn(-1, 1),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            enabledPrayers = prayers
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.zikirDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.zikirDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setShowBanglaPronunciation(show: Boolean) {
        context.zikirDataStore.edit { it[Keys.SHOW_BANGLA_PRONUNCIATION] = show }
    }

    suspend fun setShowEnglishTranslation(show: Boolean) {
        context.zikirDataStore.edit { it[Keys.SHOW_ENGLISH_TRANSLATION] = show }
    }

    suspend fun setShowRepeatCounter(show: Boolean) {
        context.zikirDataStore.edit { it[Keys.SHOW_REPEAT_COUNTER] = show }
    }

    suspend fun setTajweedColorEnabled(enabled: Boolean) {
        context.zikirDataStore.edit { it[Keys.TAJWEED_COLOR_ENABLED] = enabled }
    }

    suspend fun setArabicFontSizeSp(size: Float) {
        context.zikirDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = size.coerceIn(22f, 40f) }
    }

    suspend fun setTranslationFontSizeSp(size: Float) {
        context.zikirDataStore.edit { it[Keys.TRANSLATION_FONT_SIZE] = size.coerceIn(14f, 24f) }
    }

    suspend fun selectDistrict(districtId: String) {
        context.zikirDataStore.edit {
            it[Keys.LOCATION_SOURCE] = LocationSource.DISTRICT.name
            it[Keys.SELECTED_DISTRICT_ID] = districtId
        }
    }

    suspend fun setGpsLocation(lat: Double, lng: Double, nearest: District) {
        context.zikirDataStore.edit {
            it[Keys.LOCATION_SOURCE] = LocationSource.GPS.name
            it[Keys.GPS_LAT] = lat
            it[Keys.GPS_LNG] = lng
            it[Keys.GPS_LABEL_BN] = nearest.nameBn
            it[Keys.GPS_LABEL_EN] = nearest.nameEn
        }
    }

    suspend fun setHijriTransition(transition: HijriTransition) {
        context.zikirDataStore.edit { it[Keys.HIJRI_TRANSITION] = transition.name }
    }

    suspend fun setHijriOffsetDays(offset: Int) {
        context.zikirDataStore.edit { it[Keys.HIJRI_OFFSET_DAYS] = offset.coerceIn(-1, 1) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.zikirDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun togglePrayerNotification(prayer: PrayerName, enabled: Boolean) {
        context.zikirDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_PRAYERS]
                ?.mapNotNull { runCatching { PrayerName.valueOf(it) }.getOrNull() }
                ?.toMutableSet()
                ?: ALL_OBLIGATORY_PRAYERS.toMutableSet()
            if (enabled) current.add(prayer) else current.remove(prayer)
            prefs[Keys.ENABLED_PRAYERS] = current.map { it.name }.toSet()
        }
    }

    suspend fun togglePrayerCompleted(dateIso: String, prayer: PrayerName) {
        context.zikirDataStore.edit { prefs ->
            val savedDate = prefs[Keys.PRAYER_TRACKER_DATE]
            val current = if (savedDate == dateIso) {
                prefs[Keys.PRAYER_TRACKER_DONE]
                    ?.mapNotNull { runCatching { PrayerName.valueOf(it) }.getOrNull() }
                    ?.toMutableSet()
                    ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            if (!current.add(prayer)) {
                current.remove(prayer)
            }
            prefs[Keys.PRAYER_TRACKER_DATE] = dateIso
            prefs[Keys.PRAYER_TRACKER_DONE] = current.map { it.name }.toSet()
        }
    }
}
