package com.zikir.app.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.ContentSearchEngine
import com.zikir.app.data.engine.DuaSearchResult
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.SpecialPrayerItem
import com.zikir.app.data.model.SurahItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.features.AllahNameDetailSheetContent
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.BanglaFont
import com.zikir.app.ui.theme.IndoPakFont

private enum class SearchFilter {
    ALL, DUAS, PRAYERS, SURAHS, NAMES
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GlobalSearchScreen(
    state: GlobalSearchUiState,
    onBack: () -> Unit,
    onOpenDua: (categoryId: String, duaId: String) -> Unit,
    onOpenSurah: (String) -> Unit,
    onOpenSpecialPrayer: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val settings = state.settings
    val lang = settings.appLanguage

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SearchFilter.ALL) }
    var selectedNameNumber by remember { mutableStateOf<Int?>(null) }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val hasQuery = query.isNotBlank()

    val duaResults = remember(state.duaDataset, query) {
        if (query.isBlank()) emptyList() else ContentSearchEngine.searchDuas(query, state.duaDataset)
    }
    val surahResults = remember(state.surahs, query) {
        if (query.isBlank()) emptyList() else ContentSearchEngine.searchSurahs(query, state.surahs)
    }
    val nameResults = remember(state.allahNames, query) {
        if (query.isBlank()) emptyList() else ContentSearchEngine.searchAllahNames(query, state.allahNames)
    }
    val prayerResults = remember(state.specialPrayers, query) {
        if (query.isBlank()) emptyList() else ContentSearchEngine.searchSpecialPrayers(query, state.specialPrayers)
    }

    val showDuas = (filter == SearchFilter.ALL || filter == SearchFilter.DUAS) && duaResults.isNotEmpty()
    val showPrayers = (filter == SearchFilter.ALL || filter == SearchFilter.PRAYERS) && prayerResults.isNotEmpty()
    val showSurahs = (filter == SearchFilter.ALL || filter == SearchFilter.SURAHS) && surahResults.isNotEmpty()
    val showNames = (filter == SearchFilter.ALL || filter == SearchFilter.NAMES) && nameResults.isNotEmpty()

    val suggestions = remember(lang) {
        if (lang == AppLanguage.BANGLA) {
            listOf("ইস্তিখারা", "আয়াতুল কুরসি", "ঘুম", "মসজিদ", "ইউনুস", "ইস্তিগফার", "ইখলাস", "রাহমান", "মা-বাবা")
        } else {
            listOf("Istikhara", "Ayatul Kursi", "Sleep", "Mosque", "Yunus", "Istighfar", "Ikhlas", "Rahman", "Parents")
        }
    }

    val selectedNameIndex = remember(state.allahNames, selectedNameNumber) {
        val target = selectedNameNumber ?: return@remember -1
        state.allahNames.indexOfFirst { it.number == target }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.searchTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .focusRequester(focusRequester),
                placeholder = {
                    Text(
                        text = strings.searchGlobalHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = strings.reset,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val totalCount = duaResults.size + prayerResults.size + surahResults.size + nameResults.size
                val chips = listOf(
                    SearchFilter.ALL to if (hasQuery) "${strings.searchFilterAll} (${NumberFormatter.localizeDigits(totalCount.toString(), lang)})" else strings.searchFilterAll,
                    SearchFilter.DUAS to if (hasQuery) "${strings.searchFilterDuas} (${NumberFormatter.localizeDigits(duaResults.size.toString(), lang)})" else strings.searchFilterDuas,
                    SearchFilter.PRAYERS to if (hasQuery) "${strings.searchFilterSpecialPrayers} (${NumberFormatter.localizeDigits(prayerResults.size.toString(), lang)})" else strings.searchFilterSpecialPrayers,
                    SearchFilter.SURAHS to if (hasQuery) "${strings.searchFilterSurahs} (${NumberFormatter.localizeDigits(surahResults.size.toString(), lang)})" else strings.searchFilterSurahs,
                    SearchFilter.NAMES to if (hasQuery) "${strings.searchFilterNames} (${NumberFormatter.localizeDigits(nameResults.size.toString(), lang)})" else strings.searchFilterNames
                )
                items(chips, key = { it.first.name }) { (chipFilter, label) ->
                    FilterChip(
                        selected = filter == chipFilter,
                        onClick = { filter = chipFilter },
                        label = { Text(text = label, maxLines = 1) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!hasQuery) {
                    item(key = "suggestions", contentType = "suggestions") {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Text(
                                text = strings.searchQuickSuggestionsLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                suggestions.forEach { chipText ->
                                    SuggestionChip(
                                        onClick = { query = chipText },
                                        label = { Text(text = chipText) }
                                    )
                                }
                            }
                        }
                    }
                } else if (!showDuas && !showPrayers && !showSurahs && !showNames) {
                    item(key = "empty", contentType = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.searchNoResults,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    if (showDuas) {
                        item(key = "header_duas", contentType = "section_header") {
                            SearchSectionHeader(
                                title = strings.searchFilterDuas,
                                count = duaResults.size,
                                lang = lang
                            )
                        }
                        items(
                            items = duaResults,
                            key = { "dua_${it.primaryCategoryId}_${it.dua.id}" },
                            contentType = { "dua_result" }
                        ) { result ->
                            SearchDuaCard(
                                result = result,
                                settings = settings,
                                onClick = { onOpenDua(result.primaryCategoryId, result.dua.id) }
                            )
                        }
                    }

                    if (showPrayers) {
                        item(key = "header_prayers", contentType = "section_header") {
                            SearchSectionHeader(
                                title = strings.searchFilterSpecialPrayers,
                                count = prayerResults.size,
                                lang = lang,
                                topSpacing = showDuas
                            )
                        }
                        items(
                            items = prayerResults,
                            key = { "prayer_${it.id}" },
                            contentType = { "prayer_result" }
                        ) { prayer ->
                            SearchSpecialPrayerCard(
                                prayer = prayer,
                                language = lang,
                                onClick = { onOpenSpecialPrayer(prayer.id) }
                            )
                        }
                    }

                    if (showSurahs) {
                        item(key = "header_surahs", contentType = "section_header") {
                            SearchSectionHeader(
                                title = strings.searchFilterSurahs,
                                count = surahResults.size,
                                lang = lang,
                                topSpacing = showDuas || showPrayers
                            )
                        }
                        items(
                            items = surahResults,
                            key = { "surah_${it.id}" },
                            contentType = { "surah_result" }
                        ) { surah ->
                            SearchSurahCard(
                                surah = surah,
                                language = lang,
                                ayatLabel = strings.ayatCountLabel,
                                onClick = { onOpenSurah(surah.id) }
                            )
                        }
                    }

                    if (showNames) {
                        item(key = "header_names", contentType = "section_header") {
                            SearchSectionHeader(
                                title = strings.searchFilterNames,
                                count = nameResults.size,
                                lang = lang,
                                topSpacing = showDuas || showPrayers || showSurahs
                            )
                        }
                        items(
                            items = nameResults,
                            key = { "name_${it.number}" },
                            contentType = { "name_result" }
                        ) { item ->
                            SearchAllahNameCard(
                                item = item,
                                settings = settings,
                                onClick = { selectedNameNumber = item.number }
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedNameIndex >= 0 && selectedNameIndex < state.allahNames.size) {
        val currentItem = state.allahNames[selectedNameIndex]
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedNameNumber = null },
            sheetState = sheetState
        ) {
            AllahNameDetailSheetContent(
                item = currentItem,
                total = state.allahNames.size,
                settings = settings,
                hasPrevious = selectedNameIndex > 0,
                hasNext = selectedNameIndex < state.allahNames.lastIndex,
                onPrevious = {
                    if (selectedNameIndex > 0) {
                        selectedNameNumber = state.allahNames[selectedNameIndex - 1].number
                    }
                },
                onNext = {
                    if (selectedNameIndex < state.allahNames.lastIndex) {
                        selectedNameNumber = state.allahNames[selectedNameIndex + 1].number
                    }
                }
            )
        }
    }
}

@Composable
private fun SearchSectionHeader(
    title: String,
    count: Int,
    lang: AppLanguage,
    topSpacing: Boolean = false
) {
    val countText = NumberFormatter.localizeDigits(count.toString(), lang)
    Text(
        text = "$title ($countText)",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = if (topSpacing) 10.dp else 2.dp, bottom = 2.dp)
    )
}

@Composable
private fun SearchDuaCard(
    result: DuaSearchResult,
    settings: UserSettings,
    onClick: () -> Unit
) {
    val lang = settings.appLanguage
    val dua = result.dua
    val title = if (lang == AppLanguage.BANGLA) dua.titleBn else dua.titleEn
    val categoryTitle = if (lang == AppLanguage.BANGLA) result.primaryCategoryTitleBn else result.primaryCategoryTitleEn

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (categoryTitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = categoryTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = dua.ar,
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = IndoPakFont,
                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                        lineHeight = MaterialTheme.typography.displaySmall.lineHeight,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (settings.showBanglaPronunciation && dua.bnPronunciation.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = dua.bnPronunciation,
                        fontFamily = BanglaFont,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SearchSurahCard(
    surah: SurahItem,
    language: AppLanguage,
    ayatLabel: String,
    onClick: () -> Unit
) {
    val title = if (language == AppLanguage.BANGLA) surah.nameBn else surah.nameEn
    val rev = if (language == AppLanguage.BANGLA) surah.revelationBn else surah.revelationEn
    val numberText = NumberFormatter.localizeDigits(surah.surahNumber.toString(), language)
    val rangeText = NumberFormatter.localizeDigits(surah.ayahRange, language)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$rev · $ayatLabel $rangeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = surah.nameAr,
                fontFamily = IndoPakFont,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SearchAllahNameCard(
    item: AllahNameItem,
    settings: UserSettings,
    onClick: () -> Unit
) {
    val lang = settings.appLanguage
    val numberText = NumberFormatter.localizeDigits(item.number.toString(), lang)
    val primaryName = if (lang == AppLanguage.BANGLA) item.bnName else item.enTransliteration
    val primaryMeaning = if (lang == AppLanguage.BANGLA) item.meaningBn else item.meaningEn
    val arabicScale = (settings.arabicFontSizeSp / 30f).coerceIn(0.85f, 1.3f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = primaryMeaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.ar,
                    fontFamily = IndoPakFont,
                    fontSize = (22f * arabicScale).sp,
                    lineHeight = (34f * arabicScale).sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Right,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun SearchSpecialPrayerCard(
    prayer: SpecialPrayerItem,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val numberText = NumberFormatter.localizeDigits(prayer.number.toString(), language)
    val title = if (language == AppLanguage.BANGLA) prayer.nameBn else prayer.nameEn
    val rakat = if (language == AppLanguage.BANGLA) prayer.rakatBn else prayer.rakatEn

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = rakat,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = prayer.arName,
                    fontFamily = IndoPakFont,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Right,
                    maxLines = 1
                )
            }
        }
    }
}
