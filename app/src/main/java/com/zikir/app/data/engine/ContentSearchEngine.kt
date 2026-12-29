package com.zikir.app.data.engine

import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.DuaDataset
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.SpecialPrayerItem
import com.zikir.app.data.model.SurahItem

data class DuaSearchResult(
    val dua: DuaItem,
    val primaryCategoryId: String,
    val primaryCategoryTitleBn: String,
    val primaryCategoryTitleEn: String
)

object ContentSearchEngine {
    private val ARABIC_DIACRITICS_REGEX = Regex("[\u0610-\u061A\u0640\u064B-\u065F\u0670\u06D6-\u06ED\uE01A-\uE020]")

    fun stripArabicDiacritics(input: String): String {
        val stripped = ARABIC_DIACRITICS_REGEX.replace(input, "")
        return buildString(stripped.length) {
            for (ch in stripped) {
                when (ch) {
                    '\u0671', '\u0623', '\u0625', '\u0622' -> append('\u0627')
                    '\u0649' -> append('\u064A')
                    else -> append(ch)
                }
            }
        }
    }

    fun searchDuas(query: String, dataset: DuaDataset): List<DuaSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val lower = trimmed.lowercase()
        val strippedQuery = stripArabicDiacritics(trimmed)
        val categoriesById = dataset.categories.associateBy { it.id }

        return dataset.listedDuas.mapIndexedNotNull { index, dua ->
            val matchingCategoryId = dua.categoryIds.firstOrNull { cid ->
                val cat = categoriesById[cid] ?: return@firstOrNull false
                cat.titleBn.contains(trimmed, ignoreCase = true) ||
                    cat.titleEn.lowercase().contains(lower) ||
                    cat.subtitleBn.contains(trimmed, ignoreCase = true) ||
                    cat.subtitleEn.lowercase().contains(lower)
            }

            val primaryHit = dua.titleBn.contains(trimmed, ignoreCase = true) ||
                dua.titleEn.lowercase().contains(lower) ||
                dua.bnPronunciation.contains(trimmed, ignoreCase = true) ||
                (strippedQuery.isNotEmpty() && stripArabicDiacritics(dua.ar).contains(strippedQuery))

            val secondaryHit = matchingCategoryId != null

            val tertiaryHit = dua.bn.contains(trimmed, ignoreCase = true) ||
                dua.en.lowercase().contains(lower) ||
                dua.referenceBn.contains(trimmed, ignoreCase = true) ||
                dua.referenceEn.lowercase().contains(lower) ||
                dua.repeatNoteBn.contains(trimmed, ignoreCase = true) ||
                dua.repeatNoteEn.lowercase().contains(lower) ||
                dua.benefitsBn.any { it.contains(trimmed, ignoreCase = true) } ||
                dua.benefitsEn.any { it.lowercase().contains(lower) }

            val score = when {
                primaryHit -> 3
                secondaryHit -> 2
                tertiaryHit -> 1
                else -> 0
            }
            if (score == 0) return@mapIndexedNotNull null

            val primaryCategoryId = matchingCategoryId ?: dua.categoryIds.firstOrNull().orEmpty()
            val resolvedDua = dataset.findDua(primaryCategoryId.ifEmpty { null }, dua.id) ?: dua
            val category = categoriesById[primaryCategoryId]
            Triple(
                score,
                index,
                DuaSearchResult(
                    dua = resolvedDua,
                    primaryCategoryId = primaryCategoryId,
                    primaryCategoryTitleBn = category?.titleBn.orEmpty(),
                    primaryCategoryTitleEn = category?.titleEn.orEmpty()
                )
            )
        }.sortedWith(compareByDescending<Triple<Int, Int, DuaSearchResult>> { it.first }.thenBy { it.second })
            .map { it.third }
    }

    fun searchSurahs(query: String, surahs: List<SurahItem>): List<SurahItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return surahs
        val lower = trimmed.lowercase()
        val strippedQuery = stripArabicDiacritics(trimmed)

        return surahs.mapIndexedNotNull { index, surah ->
            val bnNum = NumberFormatter.localizeDigits(surah.surahNumber.toString(), AppLanguage.BANGLA)
            val primaryHit = surah.surahNumber.toString() == trimmed ||
                bnNum == trimmed ||
                surah.nameBn.contains(trimmed, ignoreCase = true) ||
                surah.nameEn.lowercase().contains(lower) ||
                (strippedQuery.isNotEmpty() && stripArabicDiacritics(surah.nameAr).contains(strippedQuery))

            val secondaryHit = surah.ayahRange.contains(trimmed, ignoreCase = true) ||
                surah.revelationBn.contains(trimmed, ignoreCase = true) ||
                surah.revelationEn.lowercase().contains(lower)

            val tertiaryHit = surah.ayahs.any { ayah ->
                ayah.bnPronunciation.contains(trimmed, ignoreCase = true) ||
                    ayah.bn.contains(trimmed, ignoreCase = true) ||
                    ayah.en.lowercase().contains(lower) ||
                    (strippedQuery.isNotEmpty() && stripArabicDiacritics(ayah.ar).contains(strippedQuery))
            }

            val score = when {
                primaryHit -> 3
                secondaryHit -> 2
                tertiaryHit -> 1
                else -> 0
            }
            if (score == 0) return@mapIndexedNotNull null
            Triple(score, index, surah)
        }.sortedWith(compareByDescending<Triple<Int, Int, SurahItem>> { it.first }.thenBy { it.second })
            .map { it.third }
    }

    fun searchAllahNames(query: String, names: List<AllahNameItem>): List<AllahNameItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return names
        val lower = trimmed.lowercase()
        val strippedQuery = stripArabicDiacritics(trimmed)

        return names.mapIndexedNotNull { index, item ->
            val bnNum = NumberFormatter.localizeDigits(item.number.toString(), AppLanguage.BANGLA)
            val primaryHit = item.number.toString() == trimmed ||
                bnNum == trimmed ||
                item.bnName.contains(trimmed, ignoreCase = true) ||
                item.enTransliteration.lowercase().contains(lower) ||
                (strippedQuery.isNotEmpty() && stripArabicDiacritics(item.ar).contains(strippedQuery))

            val secondaryHit = item.meaningBn.contains(trimmed, ignoreCase = true) ||
                item.meaningEn.lowercase().contains(lower)

            val tertiaryHit = item.descriptionBn.contains(trimmed, ignoreCase = true) ||
                item.descriptionEn.lowercase().contains(lower) ||
                item.referenceBn.contains(trimmed, ignoreCase = true) ||
                item.referenceEn.lowercase().contains(lower)

            val score = when {
                primaryHit -> 3
                secondaryHit -> 2
                tertiaryHit -> 1
                else -> 0
            }
            if (score == 0) return@mapIndexedNotNull null
            Triple(score, index, item)
        }.sortedWith(compareByDescending<Triple<Int, Int, AllahNameItem>> { it.first }.thenBy { it.second })
            .map { it.third }
    }

    fun searchSpecialPrayers(query: String, prayers: List<SpecialPrayerItem>): List<SpecialPrayerItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return prayers
        val lower = trimmed.lowercase()
        val strippedQuery = stripArabicDiacritics(trimmed)

        return prayers.mapIndexedNotNull { index, item ->
            val bnNum = NumberFormatter.localizeDigits(item.number.toString(), AppLanguage.BANGLA)
            val primaryHit = item.number.toString() == trimmed ||
                bnNum == trimmed ||
                item.nameBn.contains(trimmed, ignoreCase = true) ||
                item.nameEn.lowercase().contains(lower) ||
                (strippedQuery.isNotEmpty() && stripArabicDiacritics(item.arName).contains(strippedQuery))

            val secondaryHit = item.shortPurposeBn.contains(trimmed, ignoreCase = true) ||
                item.shortPurposeEn.lowercase().contains(lower) ||
                item.rakatBn.contains(trimmed, ignoreCase = true) ||
                item.rakatEn.lowercase().contains(lower) ||
                item.timingBn.contains(trimmed, ignoreCase = true) ||
                item.timingEn.lowercase().contains(lower)

            val tertiaryHit = item.stepsBn.any { it.contains(trimmed, ignoreCase = true) } ||
                item.stepsEn.any { it.lowercase().contains(lower) } ||
                item.virtuesBn.any { it.contains(trimmed, ignoreCase = true) } ||
                item.virtuesEn.any { it.lowercase().contains(lower) } ||
                item.referenceBn.contains(trimmed, ignoreCase = true) ||
                item.referenceEn.lowercase().contains(lower) ||
                item.cautionBn.contains(trimmed, ignoreCase = true) ||
                item.cautionEn.lowercase().contains(lower)

            val score = when {
                primaryHit -> 3
                secondaryHit -> 2
                tertiaryHit -> 1
                else -> 0
            }
            if (score == 0) return@mapIndexedNotNull null
            Triple(score, index, item)
        }.sortedWith(compareByDescending<Triple<Int, Int, SpecialPrayerItem>> { it.first }.thenBy { it.second })
            .map { it.third }
    }
}
