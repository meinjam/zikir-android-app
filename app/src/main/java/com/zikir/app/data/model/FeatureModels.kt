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

enum class DailyAmolStep {
    QURAN,
    HADITH,
    DUROOD,
    ISTIGHFAR,
    ZIKIR
}

@Serializable
data class DailyAmolProgress(
    val dateIso: String = "",
    val quranDone: Boolean = false,
    val hadithDone: Boolean = false,
    val duroodCount: Int = 0,
    val istighfarCount: Int = 0,
    val zikirCount: Int = 0
)

data class DailyDhikrFormula(
    val id: String,
    val step: DailyAmolStep,
    val headlineBn: String,
    val headlineEn: String,
    val ar: String,
    val bnPronunciation: String,
    val bn: String,
    val en: String,
    val target: Int,
    val referenceBn: String,
    val referenceEn: String,
    val noteBn: String,
    val noteEn: String
)

data class DailyQuranReflection(
    val themeBn: String,
    val themeEn: String,
    val reflectBn: String,
    val reflectEn: String
)

object DailyAmolCatalog {
    val duroodFormula = DailyDhikrFormula(
        id = "daily_durood",
        step = DailyAmolStep.DUROOD,
        headlineBn = "নবী ﷺ-এর প্রতি দরূদ পড়ি",
        headlineEn = "Send blessings on the Prophet ﷺ",
        ar = "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ وَّعَلٰى اٰلِ مُحَمَّدٍ",
        bnPronunciation = "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিন ওয়া আলা আলি মুহাম্মাদ",
        bn = "হে আল্লাহ, মুহাম্মাদ ﷺ ও তাঁর পরিবারের ওপর রহমত বর্ষণ করুন।",
        en = "O Allah, send blessings upon Muhammad ﷺ and upon the family of Muhammad.",
        target = 100,
        referenceBn = "সহীহ মুসলিম ৪০৮",
        referenceEn = "Sahih Muslim 408",
        noteBn = "রাসূলুল্লাহ ﷺ বলেছেন: যে ব্যক্তি আমার ওপর একবার দরূদ পাঠ করে, আল্লাহ তার ওপর দশটি রহমত বর্ষণ করেন। এই তালিকার ১০০ সংখ্যাটি নিয়মিত আমলের জন্য একটি ব্যক্তিগত লক্ষ্য।",
        noteEn = "The Prophet ﷺ said: Whoever sends blessings upon me once, Allah sends ten blessings upon them. The target of 100 is a daily consistency goal."
    )

    val istighfarFormula = DailyDhikrFormula(
        id = "daily_istighfar",
        step = DailyAmolStep.ISTIGHFAR,
        headlineBn = "ক্ষমা চেয়ে ফিরে আসি",
        headlineEn = "Return in repentance",
        ar = "اَسْتَغْفِرُ اللّٰهَ وَاَتُوْبُ اِلَيْهِ",
        bnPronunciation = "আস্তাগফিরুল্লাহা ওয়া আতুবু ইলাইহি",
        bn = "আমি আল্লাহর কাছে ক্ষমা চাই এবং তাঁর দিকেই ফিরে আসি।",
        en = "I seek forgiveness from Allah and turn to Him in repentance.",
        target = 100,
        referenceBn = "সহীহ বুখারী ৬৩০৭ · সহীহ মুসলিম ২৭০২",
        referenceEn = "Sahih Bukhari 6307 · Sahih Muslim 2702",
        noteBn = "নবী করীম ﷺ নিজে প্রতিদিন ৭০ বারেরও বেশি ও ১০০ বার আল্লাহর কাছে ক্ষমা প্রার্থনা করতেন। মন স্থির রেখে প্রতিটি উচ্চারণে ক্ষমা ও তওবার অনুভূতি রাখুন।",
        noteEn = "The Prophet ﷺ sought Allah's forgiveness more than 70 and up to 100 times daily. Recite calmly with sincerity and humility."
    )

    val zikirFormulas: List<DailyDhikrFormula> = listOf(
        DailyDhikrFormula(
            id = "daily_zikir_subhanallah",
            step = DailyAmolStep.ZIKIR,
            headlineBn = "আল্লাহর পবিত্রতা ঘোষণা করি",
            headlineEn = "Glorify Allah",
            ar = "سُبْحَانَ اللّٰهِ",
            bnPronunciation = "সুবহানাল্লাহ",
            bn = "আল্লাহ সব ত্রুটি থেকে পবিত্র।",
            en = "Glory be to Allah.",
            target = 33,
            referenceBn = "সহীহ মুসলিম ৫৯৭",
            referenceEn = "Sahih Muslim 597",
            noteBn = "প্রতি ফরজ নামাজের পর ৩৩ বার সুবহানাল্লাহ পাঠ করা সুন্নাহ এবং তা গুনাহ মাফের মাধ্যম।",
            noteEn = "Saying SubhanAllah 33 times after each obligatory prayer is an established Sunnah."
        ),
        DailyDhikrFormula(
            id = "daily_zikir_alhamdulillah",
            step = DailyAmolStep.ZIKIR,
            headlineBn = "আল্লাহর প্রশংসা করি",
            headlineEn = "Praise Allah",
            ar = "اَلْحَمْدُ لِلّٰهِ",
            bnPronunciation = "আলহামদুলিল্লাহ",
            bn = "সমস্ত প্রশংসা ও কৃতজ্ঞতা আল্লাহর জন্য।",
            en = "All praise and gratitude belong to Allah.",
            target = 33,
            referenceBn = "সহীহ মুসলিম ৫৯৭ · সহীহ মুসলিম ২২৩",
            referenceEn = "Sahih Muslim 597 · Sahih Muslim 223",
            noteBn = "'আলহামদুলিল্লাহ' মিজান (আমলের পাল্লা) পূর্ণ করে দেয়। প্রতিবার বলার সময় আল্লাহর কোনো একটি নেয়ামতের কথা স্মরণ করুন।",
            noteEn = "Alhamdulillah fills the scale of good deeds. Recall one of Allah's blessings with each count."
        ),
        DailyDhikrFormula(
            id = "daily_zikir_allahu_akbar",
            step = DailyAmolStep.ZIKIR,
            headlineBn = "আল্লাহর মহত্ত্ব ঘোষণা করি",
            headlineEn = "Magnify Allah",
            ar = "اَللّٰهُ اَكْبَرُ",
            bnPronunciation = "আল্লাহু আকবার",
            bn = "আল্লাহ সর্বশ্রেষ্ঠ।",
            en = "Allah is the Greatest.",
            target = 33,
            referenceBn = "সহীহ মুসলিম ৫৯৭",
            referenceEn = "Sahih Muslim 597",
            noteBn = "দুনিয়ার সব চিন্তা ও ব্যস্ততার চেয়ে আল্লাহ বড়—এই বিশ্বাস অন্তরে তাজা করতেই তাকবির পাঠ করা হয়।",
            noteEn = "Remembering Allah is greater than every worry brings calm and clarity to the heart."
        ),
        DailyDhikrFormula(
            id = "daily_zikir_bihamdihi",
            step = DailyAmolStep.ZIKIR,
            headlineBn = "প্রশংসাসহ পবিত্রতা ঘোষণা করি",
            headlineEn = "Glorify Allah with praise",
            ar = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهٖ",
            bnPronunciation = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            bn = "আল্লাহ পবিত্র এবং সমস্ত প্রশংসা তাঁরই।",
            en = "Glory be to Allah and praise be to Him.",
            target = 33,
            referenceBn = "সহীহ বুখারী ৬৪০৫",
            referenceEn = "Sahih Bukhari 6405",
            noteBn = "এটি রহমানের কাছে অত্যন্ত প্রিয় ও মিজানে ভারী একটি যিকির। অল্প হলেও প্রতিদিন নিয়মিত পাঠ করুন।",
            noteEn = "A phrase beloved to the Most Merciful and heavy on the scale of good deeds."
        )
    )

    fun zikirForDate(date: LocalDate): DailyDhikrFormula =
        zikirFormulas[Math.floorMod(date.toEpochDay().toInt(), zikirFormulas.size)]

    private val quranReflections: Map<String, DailyQuranReflection> = mapOf(
        "surah_001" to DailyQuranReflection(
            themeBn = "হিদায়াতের প্রার্থনা",
            themeEn = "Prayer for Guidance",
            reflectBn = "প্রতি রাকাতে আমরা আল্লাহর কাছেই সাহায্য ও সরল পথ চাই। অর্থ বুঝে আজ অন্তত একবার পড়ুন।",
            reflectEn = "In every prayer we ask Allah for guidance and help. Reflect on each line as a personal conversation."
        ),
        "ayat_002_001_004" to DailyQuranReflection(
            themeBn = "মুত্তাকিদের পরিচয়",
            themeEn = "Qualities of the God-Conscious",
            reflectBn = "কুরআন থেকে উপকার পেতে হলে গায়েবে বিশ্বাস, সালাত, দান ও আখিরাতের ওপর দৃঢ় ঈমান জরুরি।",
            reflectEn = "True guidance begins with faith in the unseen, prayer, charity, and certainty in the Hereafter."
        ),
        "ayat_002_255" to DailyQuranReflection(
            themeBn = "আল্লাহর মহিমা ও হেফাজত",
            themeEn = "Allah's Majesty & Protection",
            reflectBn = "আল্লাহ চিরঞ্জীব ও সর্বসংরক্ষক; তাঁর কাছেই সব নিরাপত্তা ও ভরসা ন্যস্ত করুন।",
            reflectEn = "Allah never sleeps and oversees all creation. Rest your heart in His protection today."
        ),
        "ayat_002_285_286" to DailyQuranReflection(
            themeBn = "ক্ষমা ও সহজতার দোয়া",
            themeEn = "Prayer for Mercy & Ease",
            reflectBn = "আল্লাহ কাউকে তার সাধ্যের বাইরে বোঝা দেন না। নিজের দুর্বলতা স্বীকার করে তাঁর ক্ষমা ও সাহায্য চান।",
            reflectEn = "Allah never burdens a soul beyond its capacity. Ask humbly for His pardon and strength."
        ),
        "ayat_029_56_60" to DailyQuranReflection(
            themeBn = "রিজিক ও তাওয়াক্কুল",
            themeEn = "Provision & Trust in Allah",
            reflectBn = "সব প্রাণীর রিজিকের দায়িত্ব আল্লাহরই। চেষ্টার পাশাপাশি অন্তরে তাঁর প্রতি পূর্ণ ভরসা রাখুন।",
            reflectEn = "Allah provides for every living creature. Combine sincere effort with calm trust in Him."
        ),
        "ayat_037_180_182" to DailyQuranReflection(
            themeBn = "পবিত্রতা, সালাম ও প্রশংসা",
            themeEn = "Praise & Peace",
            reflectBn = "নবীদের প্রতি সালাম ও সকল প্রশংসা বিশ্বজগতের রব আল্লাহর জন্য নিবেদন করে দোয়া শেষ করুন।",
            reflectEn = "Close your supplications with glorification of Allah, peace on the messengers, and gratitude."
        ),
        "ayat_059_22_24" to DailyQuranReflection(
            themeBn = "আল্লাহর সুন্দর নামসমূহ",
            themeEn = "Allah's Most Beautiful Names",
            reflectBn = "আজকে আল্লাহর এই গুণবাচক নামগুলোর মধ্য থেকে একটি নিয়ে ভাবুন—আপনার জীবনে এর প্রভাব কী?",
            reflectEn = "Choose one of Allah's beautiful names in these verses and reflect on it throughout your day."
        ),
        "ayat_087_14_19" to DailyQuranReflection(
            themeBn = "আখিরাতের স্থায়ী সফলতা",
            themeEn = "Lasting Success in the Hereafter",
            reflectBn = "দুনিয়ার জীবন ক্ষণস্থায়ী, আর আখিরাতই উত্তম ও চিরস্থায়ী। আজ অন্তত একটি সিদ্ধান্ত আখিরাতের কথা ভেবে নিন।",
            reflectEn = "The Hereafter is better and more enduring. Make one choice today with eternity in mind."
        ),
        "ayat_088_17_26" to DailyQuranReflection(
            themeBn = "সৃষ্টিজগতের নিদর্শন",
            themeEn = "Signs in Creation",
            reflectBn = "আকাশ, পাহাড় ও প্রকৃতির দিকে তাকিয়ে আল্লাহর অপার ক্ষমতার কথা স্মরণ করুন—প্রত্যাবর্তন তাঁর কাছেই।",
            reflectEn = "Pause to notice the sky, earth, and nature around you—all point back to the Creator."
        ),
        "ayat_089_27_30" to DailyQuranReflection(
            themeBn = "প্রশান্ত আত্মার ডাক",
            themeEn = "The Call to a Tranquil Soul",
            reflectBn = "সত্যিকারের মানসিক শান্তি আল্লাহর সন্তুষ্টি ও তাঁর দিকে ফিরে যাওয়ার মধ্যেই নিহিত।",
            reflectEn = "Lasting peace belongs to the soul content with its Lord and welcomed into His mercy."
        ),
        "surah_093" to DailyQuranReflection(
            themeBn = "হতাশায় আশার বাণী",
            themeEn = "Hope in Times of Difficulty",
            reflectBn = "আল্লাহ আপনাকে কখনো ছেড়ে দেননি। অতীতের নেয়ামত স্মরণ করুন এবং আগামীর ওপর ভরসা রাখুন।",
            reflectEn = "Your Lord has not abandoned you. Count past blessings and trust that better days are ahead."
        ),
        "surah_095" to DailyQuranReflection(
            themeBn = "মানুষের মর্যাদা ও নেক আমল",
            themeEn = "Human Dignity & Good Deeds",
            reflectBn = "আল্লাহ মানুষকে সর্বোত্তম অবয়বে সৃষ্টি করেছেন; ঈমান ও সৎকর্মই এই মর্যাদাকে ধরে রাখে।",
            reflectEn = "Human honor is preserved through sincere faith and righteous deeds."
        ),
        "surah_097" to DailyQuranReflection(
            themeBn = "কুরআনের মহিমা ও কদর",
            themeEn = "The Honor of the Quran",
            reflectBn = "যে রাতে কুরআন নাজিল হয়েছে তা হাজার মাসের চেয়েও উত্তম—প্রতিদিন একটু কুরআন পড়া মানেই বরকত।",
            reflectEn = "One night of revelation outweighs a thousand months. Cherish your daily moments with the Quran."
        ),
        "ayat_100_09_11" to DailyQuranReflection(
            themeBn = "অন্তরের গোপন বিষয়ের হিসাব",
            themeEn = "Accountability of the Heart",
            reflectBn = "আল্লাহ আমাদের অন্তরের প্রতিটি নিয়ত সম্পর্কে পূর্ণ অবগত—আজ নিজেকে ভেতর থেকে পরিচ্ছন্ন রাখুন।",
            reflectEn = "Allah is fully aware of what lies in every heart. Guard your intentions gently today."
        ),
        "surah_103" to DailyQuranReflection(
            themeBn = "সময়ের মূল্য ও সফলতার মূলমন্ত্র",
            themeEn = "The Value of Time",
            reflectBn = "ঈমান, সৎকর্ম, সত্যের উপদেশ ও ধৈর্য—এই চারটি ছাড়া মানুষ সময়ের হিসাবে ক্ষতিগ্রস্ত হয়।",
            reflectEn = "Faith, good deeds, truth, and patience are the four pillars that protect our time from loss."
        ),
        "surah_105" to DailyQuranReflection(
            themeBn = "আল্লাহর অপ্রতিরোধ্য ক্ষমতা",
            themeEn = "Allah's Power Over All Plots",
            reflectBn = "অহংকার ও অন্যায়ের শক্তি যত বড়ই হোক, আল্লাহর সিদ্ধান্তের সামনে তা ক্ষণস্থায়ী।",
            reflectEn = "No worldly power can stand against Allah's decree. Put your trust solely in Him."
        ),
        "surah_106" to DailyQuranReflection(
            themeBn = "নিরাপত্তা ও রিজিকের কৃতজ্ঞতা",
            themeEn = "Gratitude for Food & Safety",
            reflectBn = "আজকের খাবার ও নিরাপদ আশ্রয়ের জন্য আল্লাহর ইবাদত ও আন্তরিক শোকর আদায় করুন।",
            reflectEn = "Thank Allah for daily sustenance and safety by turning to Him in sincere worship."
        ),
        "surah_107" to DailyQuranReflection(
            themeBn = "সহমর্মিতা ও আন্তরিক সালাত",
            themeEn = "Compassion & Sincere Worship",
            reflectBn = "প্রকৃত ইবাদত শুধু আনুষ্ঠানিকতা নয়—এটি মানুষকে দয়ালু, বিনয়ী ও সাহায্যকারী করে তোলে।",
            reflectEn = "True worship shows in kindness to the vulnerable and sincerity away from showing off."
        ),
        "surah_108" to DailyQuranReflection(
            themeBn = "অফুরন্ত কল্যাণ ও শোকর",
            themeEn = "Abundance & Gratitude",
            reflectBn = "অভিযোগের বদলে আল্লাহর অগণিত নেয়ামতের কথা ভেবে নামাজ ও কৃতজ্ঞতায় মনোনিবেশ করুন।",
            reflectEn = "Respond to life's blessings with gratitude, steadfast prayer, and sacrifice."
        ),
        "surah_109" to DailyQuranReflection(
            themeBn = "ঈমানের দৃঢ়তা ও স্পষ্টতা",
            themeEn = "Clarity in Faith",
            reflectBn = "বিশ্বাস ও আদর্শে আপসহীন থাকুন, পাশাপাশি সবার সাথে শান্তিপূর্ণ ও ভদ্র আচরণ বজায় রাখুন।",
            reflectEn = "Stay firm and clear in your core beliefs while dealing with everyone with dignity."
        ),
        "surah_110" to DailyQuranReflection(
            themeBn = "বিজয়ে বিনয় ও ইস্তেগফার",
            themeEn = "Humility & Forgiveness in Success",
            reflectBn = "যেকোনো সফলতা এলে গর্ব নয়, বরং আল্লাহর প্রশংসা এবং ইস্তেগফার করাই মুমিনের পরিচয়।",
            reflectEn = "Every success is a gift from Allah—meet it with praise, humility, and seeking forgiveness."
        ),
        "surah_111" to DailyQuranReflection(
            themeBn = "অহংকার ও সত্যবিরোধিতার পরিণতি",
            themeEn = "Lesson Against Arrogance",
            reflectBn = "ধন-সম্পদ বা প্রভাব কখনো কাউকে রক্ষা করতে পারে না; প্রকৃত নিরাপত্তা শুধু আল্লাহর আনুগত্যে।",
            reflectEn = "Wealth and status cannot shield arrogance; true safety lies only in obedience to Allah."
        ),
        "surah_112" to DailyQuranReflection(
            themeBn = "তাওহীদের বিশুদ্ধ পরিচয়",
            themeEn = "Pure Monotheism",
            reflectBn = "আল্লাহ এক, অমুখাপেক্ষী ও সবার আশ্রয়স্থল। জীবনের সব চাহিদা ও ভরসা তাঁর কাছেই সমর্পণ করুন।",
            reflectEn = "Allah is One and the Eternal Refuge. Anchor every hope and need directly in Him."
        ),
        "surah_113" to DailyQuranReflection(
            themeBn = "অনিষ্ট থেকে সুরক্ষা",
            themeEn = "Seeking Refuge from Harm",
            reflectBn = "সব দৃশ্য-অদৃশ্য ক্ষতি ও হিংসা থেকে ভোরের রব আল্লাহর কাছেই আশ্রয় প্রার্থনা করুন।",
            reflectEn = "Turn to the Lord of daybreak for protection from every visible and hidden harm."
        ),
        "surah_114" to DailyQuranReflection(
            themeBn = "অন্তরের ওয়াসওয়াসা থেকে আশ্রয়",
            themeEn = "Protection for the Heart",
            reflectBn = "নেতিবাচক চিন্তা ও কুমন্ত্রণা এলে অস্থির না হয়ে মানুষের রব আল্লাহর আশ্রয় নিন।",
            reflectEn = "When anxious whispers trouble the mind, seek shelter immediately in the Lord of mankind."
        )
    )

    fun quranReflectionFor(surahId: String): DailyQuranReflection =
        quranReflections[surahId] ?: DailyQuranReflection(
            themeBn = "আল্লাহর কালাম নিয়ে চিন্তা",
            themeEn = "Reflecting on Allah's Words",
            reflectBn = "ধীরে ধীরে অর্থসহ আয়াতগুলো পড়ুন এবং আজকের জীবনে একটি শিক্ষা ধারণ করুন।",
            reflectEn = "Read these verses calmly with their meaning and carry one lesson into your day."
        )
}

object DailyAmolReducer {
    fun forDate(progress: DailyAmolProgress, todayIso: String): DailyAmolProgress =
        if (progress.dateIso == todayIso) progress else DailyAmolProgress(dateIso = todayIso)

    fun markQuranDone(progress: DailyAmolProgress, todayIso: String): DailyAmolProgress =
        forDate(progress, todayIso).copy(quranDone = true)

    fun markHadithDone(progress: DailyAmolProgress, todayIso: String): DailyAmolProgress =
        forDate(progress, todayIso).copy(hadithDone = true)

    fun incrementStep(
        progress: DailyAmolProgress,
        step: DailyAmolStep,
        target: Int,
        todayIso: String
    ): Pair<DailyAmolProgress, Boolean> {
        val current = forDate(progress, todayIso)
        return when (step) {
            DailyAmolStep.DUROOD -> {
                val old = current.duroodCount
                val next = (old + 1).coerceAtMost(target)
                current.copy(duroodCount = next) to (old < target && next == target)
            }
            DailyAmolStep.ISTIGHFAR -> {
                val old = current.istighfarCount
                val next = (old + 1).coerceAtMost(target)
                current.copy(istighfarCount = next) to (old < target && next == target)
            }
            DailyAmolStep.ZIKIR -> {
                val old = current.zikirCount
                val next = (old + 1).coerceAtMost(target)
                current.copy(zikirCount = next) to (old < target && next == target)
            }
            DailyAmolStep.QURAN -> current.copy(quranDone = true) to !current.quranDone
            DailyAmolStep.HADITH -> current.copy(hadithDone = true) to !current.hadithDone
        }
    }

    fun resetStep(
        progress: DailyAmolProgress,
        step: DailyAmolStep,
        todayIso: String
    ): DailyAmolProgress {
        val current = forDate(progress, todayIso)
        return when (step) {
            DailyAmolStep.QURAN -> current.copy(quranDone = false)
            DailyAmolStep.HADITH -> current.copy(hadithDone = false)
            DailyAmolStep.DUROOD -> current.copy(duroodCount = 0)
            DailyAmolStep.ISTIGHFAR -> current.copy(istighfarCount = 0)
            DailyAmolStep.ZIKIR -> current.copy(zikirCount = 0)
        }
    }

    fun resetAll(todayIso: String): DailyAmolProgress = DailyAmolProgress(dateIso = todayIso)

    fun isStepCompleted(
        progress: DailyAmolProgress,
        step: DailyAmolStep,
        duroodTarget: Int = DailyAmolCatalog.duroodFormula.target,
        istighfarTarget: Int = DailyAmolCatalog.istighfarFormula.target,
        zikirTarget: Int = 33
    ): Boolean = when (step) {
        DailyAmolStep.QURAN -> progress.quranDone
        DailyAmolStep.HADITH -> progress.hadithDone
        DailyAmolStep.DUROOD -> progress.duroodCount >= duroodTarget
        DailyAmolStep.ISTIGHFAR -> progress.istighfarCount >= istighfarTarget
        DailyAmolStep.ZIKIR -> progress.zikirCount >= zikirTarget
    }

    fun completedCount(
        progress: DailyAmolProgress,
        duroodTarget: Int = DailyAmolCatalog.duroodFormula.target,
        istighfarTarget: Int = DailyAmolCatalog.istighfarFormula.target,
        zikirTarget: Int = 33
    ): Int = DailyAmolStep.entries.count {
        isStepCompleted(progress, it, duroodTarget, istighfarTarget, zikirTarget)
    }

    fun nextIncompleteStep(
        progress: DailyAmolProgress,
        duroodTarget: Int = DailyAmolCatalog.duroodFormula.target,
        istighfarTarget: Int = DailyAmolCatalog.istighfarFormula.target,
        zikirTarget: Int = 33
    ): DailyAmolStep? = DailyAmolStep.entries.firstOrNull {
        !isStepCompleted(progress, it, duroodTarget, istighfarTarget, zikirTarget)
    }
}
