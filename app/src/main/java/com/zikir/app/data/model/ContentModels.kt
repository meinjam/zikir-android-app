package com.zikir.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SurahDataset(
    val version: Int,
    val surahs: List<SurahItem>
)

@Serializable
data class SurahItem(
    val id: String,
    val surahNumber: Int,
    val type: String,
    val nameAr: String,
    val nameBn: String,
    val nameEn: String,
    val revelationBn: String,
    val revelationEn: String,
    val ayahRange: String,
    val showBismillah: Boolean,
    val ayahs: List<AyahItem>
)

@Serializable
data class AyahItem(
    val number: Int,
    val ar: String,
    val bnPronunciation: String = "",
    val bn: String,
    val en: String
)

data class DuaDataset(
    val version: Int,
    val categories: List<DuaCategory>,
    val duas: List<DuaItem>,
    val duasByCategory: Map<String, List<DuaItem>> = emptyMap()
) {
    val listedDuas: List<DuaItem>
        get() = duas.filter { it.categoryIds.isNotEmpty() }

    fun duasForCategory(categoryId: String): List<DuaItem> =
        duasByCategory[categoryId] ?: duas.filter { categoryId in it.categoryIds }

    fun findDua(categoryId: String?, duaId: String): DuaItem? =
        categoryId?.let { cid -> duasForCategory(cid).firstOrNull { it.id == duaId } }
            ?: duas.firstOrNull { it.id == duaId }
}

@Serializable
data class DuaCatalogDataset(
    val version: Int,
    val duas: List<DuaCatalogItem>
)

@Serializable
data class DuaCatalogItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val ar: String = "",
    val bnPronunciation: String = "",
    val bn: String = "",
    val en: String = "",
    val surahRefs: List<String> = emptyList(),
    val repeatCount: Int = 1,
    val repeatNoteBn: String = "",
    val repeatNoteEn: String = "",
    val benefitsBn: List<String> = emptyList(),
    val benefitsEn: List<String> = emptyList(),
    val referenceBn: String,
    val referenceEn: String
)

@Serializable
data class DuaCategoriesDataset(
    val version: Int,
    val categories: List<DuaCategoryConfig>
)

@Serializable
data class DuaCategoryConfig(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String = "",
    val subtitleEn: String = "",
    val referenceVideoUrl: String? = null,
    val items: List<DuaCategoryEntry>
)

@Serializable
data class DuaCategoryEntry(
    val duaId: String,
    val repeatCount: Int? = null,
    val titleBn: String? = null,
    val titleEn: String? = null,
    val bnPronunciation: String? = null,
    val bn: String? = null,
    val en: String? = null,
    val repeatNoteBn: String? = null,
    val repeatNoteEn: String? = null,
    val benefitsBn: List<String>? = null,
    val benefitsEn: List<String>? = null,
    val referenceBn: String? = null,
    val referenceEn: String? = null
)

@Serializable
data class DuaCategory(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String = "",
    val subtitleEn: String = "",
    val referenceVideoUrl: String? = null
)

@Serializable
data class DuaItem(
    val id: String,
    val categoryIds: List<String> = emptyList(),
    val titleBn: String,
    val titleEn: String,
    val ar: String,
    val bnPronunciation: String = "",
    val bn: String,
    val en: String,
    val repeatCount: Int,
    val repeatNoteBn: String = "",
    val repeatNoteEn: String = "",
    val benefitsBn: List<String> = emptyList(),
    val benefitsEn: List<String> = emptyList(),
    val referenceBn: String,
    val referenceEn: String
)

@Serializable
data class District(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val lat: Double,
    val lng: Double
)

@Serializable
data class AsmaulHusnaDataset(
    val version: Int,
    val names: List<AllahNameItem>
)

@Serializable
data class AllahNameItem(
    val number: Int,
    val ar: String,
    val bnName: String,
    val enTransliteration: String,
    val meaningBn: String,
    val meaningEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val referenceBn: String = "",
    val referenceEn: String = ""
)

@Serializable
data class IslamicMonthsDataset(
    val version: Int,
    val recurringSunnahs: List<MonthSunnahItem>,
    val months: List<IslamicMonthItem>
)

@Serializable
data class IslamicMonthItem(
    val number: Int,
    val arName: String,
    val nameBn: String,
    val nameEn: String,
    val isSacredMonth: Boolean = false,
    val summaryBn: String,
    val summaryEn: String,
    val sunnahs: List<MonthSunnahItem> = emptyList(),
    val cautionBn: String = "",
    val cautionEn: String = ""
)

@Serializable
data class MonthSunnahItem(
    val titleBn: String,
    val titleEn: String,
    val timingBn: String = "",
    val timingEn: String = "",
    val detailBn: String,
    val detailEn: String,
    val referenceBn: String,
    val referenceEn: String,
    val importance: String = "IMPORTANT"
)

@Serializable
data class SpecialPrayersDataset(
    val version: Int,
    val prayers: List<SpecialPrayerItem>
)

@Serializable
data class SpecialPrayerItem(
    val id: String,
    val number: Int,
    val group: String,
    val arName: String,
    val nameBn: String,
    val nameEn: String,
    val shortPurposeBn: String,
    val shortPurposeEn: String,
    val rakatBn: String,
    val rakatEn: String,
    val timingBn: String,
    val timingEn: String,
    val modeBn: String,
    val modeEn: String,
    val stepsBn: List<String>,
    val stepsEn: List<String>,
    val virtuesBn: List<String>,
    val virtuesEn: List<String>,
    val duaRefs: List<String> = emptyList(),
    val referenceBn: String,
    val referenceEn: String,
    val cautionBn: String = "",
    val cautionEn: String = ""
)

@Serializable
data class DailyHadithDataset(
    val version: Int,
    val hadiths: List<DailyHadithItem>
)

@Serializable
data class DailyHadithItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val ar: String,
    val bn: String,
    val en: String,
    val referenceBn: String,
    val referenceEn: String,
    val actionTipBn: String,
    val actionTipEn: String
)
