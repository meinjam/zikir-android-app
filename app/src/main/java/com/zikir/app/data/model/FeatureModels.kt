package com.zikir.app.data.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class CustomAmol(
    val id: String,
    val title: String
)

@Serializable
data class AmolTrackerData(
    val customAmols: List<CustomAmol> = emptyList(),
    val completedByDate: Map<String, Set<String>> = emptyMap()
)

data class BuiltInAmol(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String
)

val DEFAULT_SUNNAH_AMOLS: List<BuiltInAmol> = listOf(
    BuiltInAmol(
        id = "amol_quran",
        titleBn = "কুরআন তিলাওয়াত",
        titleEn = "Quran Recitation",
        subtitleBn = "অল্প হলেও প্রতিদিন অর্থসহ বা তিলাওয়াত",
        subtitleEn = "Daily recitation, even a few verses"
    ),
    BuiltInAmol(
        id = "amol_morning_evening",
        titleBn = "সকাল-সন্ধ্যার যিকির",
        titleEn = "Morning & Evening Adhkar",
        subtitleBn = "ফজর ও মাগরিবের পর মাসনূন যিকির",
        subtitleEn = "Sunnah adhkar after Fajr & Maghrib"
    ),
    BuiltInAmol(
        id = "amol_istighfar",
        titleBn = "ইস্তিগফার পাঠ",
        titleEn = "Seeking Forgiveness (Istighfar)",
        subtitleBn = "কমপক্ষে ১০০ বার আস্তাগফিরুল্লাহ",
        subtitleEn = "At least 100 times Astaghfirullah"
    ),
    BuiltInAmol(
        id = "amol_durood",
        titleBn = "দরূদ শরীফ পাঠ",
        titleEn = "Sending Durood",
        subtitleBn = "সকাল-সন্ধ্যা ও সারাদিনে দরূদ শরীফ",
        subtitleEn = "Blessings upon the Prophet (SAW)"
    ),
    BuiltInAmol(
        id = "amol_nafl",
        titleBn = "নফল / তাহাজ্জুদ / দুহা সালাত",
        titleEn = "Nafl, Tahajjud or Duha Prayer",
        subtitleBn = "ইশরাক, চাশত, আওয়াবিন বা তাহাজ্জুদ",
        subtitleEn = "Optional prayers during the day or night"
    ),
    BuiltInAmol(
        id = "amol_sadaqah",
        titleBn = "সদকা বা ভালো কাজ",
        titleEn = "Charity or Good Deed",
        subtitleBn = "দান, সাহায্য বা উত্তম আচরণ",
        subtitleEn = "Giving charity or helping someone"
    )
)

fun prayerAmolId(prayer: PrayerName): String = "prayer_${prayer.name}"

object AmolStreakCalculator {
    fun calculateStreak(
        completedByDate: Map<String, Set<String>>,
        today: LocalDate
    ): Int {
        var cursor = if (completedByDate[today.toString()].orEmpty().isNotEmpty()) {
            today
        } else {
            today.minusDays(1)
        }
        var streak = 0
        while (completedByDate[cursor.toString()].orEmpty().isNotEmpty()) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}

data class TasbihPreset(
    val id: String,
    val ar: String,
    val titleBn: String,
    val titleEn: String,
    val defaultTarget: Int
)

val TASBIH_PRESETS: List<TasbihPreset> = listOf(
    TasbihPreset(
        id = "subhanallah",
        ar = "سُبْحَانَ اللّٰهِ",
        titleBn = "সুবহানাল্লাহ",
        titleEn = "SubhanAllah",
        defaultTarget = 33
    ),
    TasbihPreset(
        id = "alhamdulillah",
        ar = "اَلْحَمْدُ لِلّٰهِ",
        titleBn = "আলহামদুলিল্লাহ",
        titleEn = "Alhamdulillah",
        defaultTarget = 33
    ),
    TasbihPreset(
        id = "allahu_akbar",
        ar = "اَللّٰهُ اَكْبَرُ",
        titleBn = "আল্লাহু আকবার",
        titleEn = "Allahu Akbar",
        defaultTarget = 34
    ),
    TasbihPreset(
        id = "astaghfirullah",
        ar = "أَسْتَغْفِرُ اللّٰهَ",
        titleBn = "আস্তাগফিরুল্লাহ",
        titleEn = "Astaghfirullah",
        defaultTarget = 100
    ),
    TasbihPreset(
        id = "la_ilaha_illallah",
        ar = "لَاۤ اِلٰهَ اِلَّا اللّٰهُ",
        titleBn = "লা ইলাহা ইল্লাল্লাহ",
        titleEn = "La ilaha illallah",
        defaultTarget = 100
    ),
    TasbihPreset(
        id = "durood",
        ar = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلٰى نَبِيِّنَا مُحَمَّدٍ",
        titleBn = "দরূদ শরীফ",
        titleEn = "Durood Sharif",
        defaultTarget = 100
    ),
    TasbihPreset(
        id = "free",
        ar = "",
        titleBn = "মুক্ত গণনা",
        titleEn = "Free Count",
        defaultTarget = 0
    )
)

@Serializable
data class TasbihData(
    val selectedPresetId: String = "subhanallah",
    val count: Int = 0,
    val target: Int = 33,
    val rounds: Int = 0,
    val todayDateIso: String = "",
    val todayTotal: Int = 0,
    val allTimeTotal: Long = 0L,
    val hapticEnabled: Boolean = true
)

object TasbihReducer {
    fun increment(state: TasbihData, todayIso: String): Pair<TasbihData, Boolean> {
        val currentTodayTotal = if (state.todayDateIso == todayIso) state.todayTotal else 0
        val nextCount: Int
        val reachedTarget: Boolean
        val nextRounds: Int

        if (state.target > 0) {
            if (state.count >= state.target) {
                nextCount = 1
                reachedTarget = false
                nextRounds = state.rounds
            } else {
                nextCount = state.count + 1
                reachedTarget = nextCount == state.target
                nextRounds = state.rounds + if (reachedTarget) 1 else 0
            }
        } else {
            nextCount = state.count + 1
            reachedTarget = false
            nextRounds = state.rounds
        }

        val updated = state.copy(
            count = nextCount,
            rounds = nextRounds,
            todayDateIso = todayIso,
            todayTotal = currentTodayTotal + 1,
            allTimeTotal = state.allTimeTotal + 1L
        )
        return updated to reachedTarget
    }

    fun selectPreset(state: TasbihData, preset: TasbihPreset): TasbihData = state.copy(
        selectedPresetId = preset.id,
        count = 0,
        rounds = 0,
        target = preset.defaultTarget
    )

    fun setTarget(state: TasbihData, newTarget: Int): TasbihData = state.copy(
        target = newTarget.coerceAtLeast(0),
        count = 0,
        rounds = 0
    )

    fun resetCurrent(state: TasbihData): TasbihData = state.copy(
        count = 0,
        rounds = 0
    )
}
