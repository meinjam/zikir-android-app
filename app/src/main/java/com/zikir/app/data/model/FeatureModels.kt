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
    val completedByDate: Map<String, Set<String>> = emptyMap(),
    val prayerBonusesByDate: Map<String, Set<String>> = emptyMap()
)

enum class AmolCategory {
    NAFL,
    QURAN_ILM,
    PROTECTION_DUAS,
    SELF_DEV
}

data class BuiltInAmol(
    val id: String,
    val category: AmolCategory,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String
)

val DEFAULT_SUNNAH_AMOLS: List<BuiltInAmol> = listOf(
    // নফল নামাজ সমূহ (2)
    BuiltInAmol(
        id = "amol_duha",
        category = AmolCategory.NAFL,
        titleBn = "দুহা (ইশরাক ও চাশত)",
        titleEn = "Duha (Ishraq & Chasht)",
        subtitleBn = "সূর্যোদয়ের পর থেকে জাওয়ালের আগে",
        subtitleEn = "Between sunrise and Zawal"
    ),
    BuiltInAmol(
        id = "amol_tahajjud",
        category = AmolCategory.NAFL,
        titleBn = "তাহাজ্জুদ",
        titleEn = "Tahajjud",
        subtitleBn = "রাতের শেষ তৃতীয়াংশে নফল সালাত",
        subtitleEn = "Night prayer in the last third"
    ),

    // কুরআন ও দ্বীনী ইলম (3)
    BuiltInAmol(
        id = "amol_quran",
        category = AmolCategory.QURAN_ILM,
        titleBn = "কুরআন তিলাওয়াত",
        titleEn = "Quran Recitation",
        subtitleBn = "অল্প হলেও প্রতিদিন নিয়মিত তিলাওয়াত",
        subtitleEn = "Daily recitation, even a few verses"
    ),
    BuiltInAmol(
        id = "amol_quran_meaning",
        category = AmolCategory.QURAN_ILM,
        titleBn = "অর্থসহ কুরআন অধ্যয়ন",
        titleEn = "Quran with Translation",
        subtitleBn = "অন্তত ১ রুকু বা কিছু আয়াতের অর্থ পড়া",
        subtitleEn = "Reflect on meanings of selected verses"
    ),
    BuiltInAmol(
        id = "amol_hadith_ilm",
        category = AmolCategory.QURAN_ILM,
        titleBn = "হাদীস বা দ্বীনী ইলম চর্চা",
        titleEn = "Hadith & Islamic Study",
        subtitleBn = "সহীহ হাদীস বা উপকারী ইসলামী বই পড়া",
        subtitleEn = "Read a hadith or beneficial knowledge"
    ),

    // হেফাজতের দুআ ও যিকির (5)
    BuiltInAmol(
        id = "amol_morning_evening",
        category = AmolCategory.PROTECTION_DUAS,
        titleBn = "সকাল-সন্ধ্যার যিকির",
        titleEn = "Morning & Evening Adhkar",
        subtitleBn = "ফজর ও মাগরিবের পর মাসনূন যিকির",
        subtitleEn = "Sunnah adhkar after Fajr & Maghrib"
    ),
    BuiltInAmol(
        id = "amol_ayatul_kursi",
        category = AmolCategory.PROTECTION_DUAS,
        titleBn = "ফরজ নামাজের পর আয়াতুল কুরসি",
        titleEn = "Ayatul Kursi After Prayer",
        subtitleBn = "প্রতি ফরজ সালাতের পর পাঠ",
        subtitleEn = "Recite after every obligatory prayer"
    ),
    BuiltInAmol(
        id = "amol_sleep_surah",
        category = AmolCategory.PROTECTION_DUAS,
        titleBn = "ঘুমানোর আগে সূরা মুলক / তিন কুল",
        titleEn = "Bedtime Surah Mulk / 3 Quls",
        subtitleBn = "রাতে সুরক্ষার মাসনূন আমল",
        subtitleEn = "Sunnah bedtime protection recitation"
    ),
    BuiltInAmol(
        id = "amol_istighfar",
        category = AmolCategory.PROTECTION_DUAS,
        titleBn = "ইস্তিগফার (১০০ বার)",
        titleEn = "Istighfar (100x)",
        subtitleBn = "সকাল-সন্ধ্যা ও সারাদিনে ক্ষমা প্রার্থনা",
        subtitleEn = "Seeking Allah's forgiveness daily"
    ),
    BuiltInAmol(
        id = "amol_durood",
        category = AmolCategory.PROTECTION_DUAS,
        titleBn = "দরূদ শরীফ পাঠ",
        titleEn = "Sending Durood",
        subtitleBn = "নবী করীম (সা.)-এর ওপর দরূদ ও সালাম",
        subtitleEn = "Blessings upon the Prophet (SAW)"
    ),

    // আত্ম উন্নয়ন (3)
    BuiltInAmol(
        id = "amol_sadaqah",
        category = AmolCategory.SELF_DEV,
        titleBn = "সদকা বা দান-খয়রাত",
        titleEn = "Charity (Sadaqah)",
        subtitleBn = "অল্প হলেও দান বা কারও উপকার করা",
        subtitleEn = "Give charity or help someone in need"
    ),
    BuiltInAmol(
        id = "amol_avoid_backbiting",
        category = AmolCategory.SELF_DEV,
        titleBn = "গীবত ও অপ্রয়োজনীয় কথা বর্জন",
        titleEn = "Avoid Backbiting & Idle Talk",
        subtitleBn = "জিহ্বা ও আচরণে সংযম বজায় রাখা",
        subtitleEn = "Guard speech and conduct today"
    ),
    BuiltInAmol(
        id = "amol_family_service",
        category = AmolCategory.SELF_DEV,
        titleBn = "পিতা-মাতা ও পরিবারের খেদমত",
        titleEn = "Serving Parents & Family",
        subtitleBn = "উত্তম আচরণ, খোঁজখবর ও দোয়া",
        subtitleEn = "Kindness, care and dua for family"
    )
)

fun prayerAmolId(prayer: PrayerName): String = "prayer_${prayer.name}"
fun prayerJamaahId(prayer: PrayerName): String = "jamaah_${prayer.name}"
fun prayerTakbirUlaId(prayer: PrayerName): String = "takbir_${prayer.name}"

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

@Serializable
data class CustomTasbih(
    val id: String,
    val title: String,
    val ar: String = "",
    val target: Int = 33
)

data class TasbihPreset(
    val id: String,
    val ar: String,
    val titleBn: String,
    val titleEn: String,
    val defaultTarget: Int
)

val TASBIH_PRESETS: List<TasbihPreset> = listOf(
    TasbihPreset(
        id = "general",
        ar = "",
        titleBn = "সাধারণ",
        titleEn = "General",
        defaultTarget = 100
    ),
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
    val selectedPresetId: String = "general",
    val count: Int = 0,
    val target: Int = 100,
    val rounds: Int = 0,
    val todayDateIso: String = "",
    val todayTotal: Int = 0,
    val allTimeTotal: Long = 0L,
    val hapticEnabled: Boolean = true,
    val customTasbihs: List<CustomTasbih> = emptyList()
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

    fun selectCustom(state: TasbihData, custom: CustomTasbih): TasbihData = state.copy(
        selectedPresetId = custom.id,
        count = 0,
        rounds = 0,
        target = custom.target.coerceAtLeast(0)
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
