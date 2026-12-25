package com.zikir.app.data.model

import com.zikir.app.ui.theme.ThemeMode

enum class AppLanguage {
    BANGLA,
    ENGLISH
}

enum class LocationSource {
    DISTRICT,
    GPS
}

enum class HijriTransition {
    MAGHRIB,
    MIDNIGHT
}

enum class PrayerName {
    FAJR,
    SUNRISE,
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA
}

val ALL_OBLIGATORY_PRAYERS: Set<PrayerName> = setOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
)

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.BANGLA,
    val showBanglaPronunciation: Boolean = true,
    val showEnglishTranslation: Boolean = false,
    val showRepeatCounter: Boolean = true,
    val tajweedColorEnabled: Boolean = true,
    val arabicFontSizeSp: Float = 30f,
    val translationFontSizeSp: Float = 17f,
    val locationSource: LocationSource = LocationSource.DISTRICT,
    val selectedDistrictId: String = "dhaka",
    val gpsLat: Double? = null,
    val gpsLng: Double? = null,
    val gpsLabelBn: String? = null,
    val gpsLabelEn: String? = null,
    val hijriTransition: HijriTransition = HijriTransition.MAGHRIB,
    val hijriOffsetDays: Int = 0,
    val notificationsEnabled: Boolean = false,
    val enabledPrayers: Set<PrayerName> = ALL_OBLIGATORY_PRAYERS
)
