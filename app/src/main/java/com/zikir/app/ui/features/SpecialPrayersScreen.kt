package com.zikir.app.ui.features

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.SpecialPrayerItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.components.ArabicText
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.AppStrings
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.BanglaFont
import com.zikir.app.ui.theme.IndoPakFont
import com.zikir.app.ui.theme.PlusJakartaFont

private enum class SpecialPrayerFilter {
    ALL, NEED_GUIDANCE, OCCASIONAL, DAILY_NAFL
}

private fun groupLabel(group: String, strings: AppStrings): String = when (group) {
    "NEED_GUIDANCE" -> strings.specialPrayersGroupNeed
    "OCCASIONAL" -> strings.specialPrayersGroupOccasional
    else -> strings.specialPrayersGroupDailyNafl
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialPrayersScreen(
    state: SpecialPrayersUiState,
    onBack: () -> Unit,
    onOpenPrayer: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SpecialPrayerFilter.ALL) }

    val filteredPrayers = remember(state.prayers, query, filter) {
        val byGroup = when (filter) {
            SpecialPrayerFilter.ALL -> state.prayers
            SpecialPrayerFilter.NEED_GUIDANCE -> state.prayers.filter { it.group == "NEED_GUIDANCE" }
            SpecialPrayerFilter.OCCASIONAL -> state.prayers.filter { it.group == "OCCASIONAL" }
            SpecialPrayerFilter.DAILY_NAFL -> state.prayers.filter { it.group == "DAILY_NAFL" }
        }
        ContentSearchEngine.searchSpecialPrayers(query, byGroup)
    }

    val countText = NumberFormatter.localizeDigits(state.prayers.size.toString(), lang)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.specialPrayersTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (state.prayers.isNotEmpty()) {
                                "$countText · ${strings.specialPrayersSubtitle}"
                            } else {
                                strings.specialPrayersSubtitle
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                placeholder = {
                    Text(
                        text = strings.specialPrayersSearchHint,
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
                val chips = listOf(
                    SpecialPrayerFilter.ALL to strings.specialPrayersFilterAll,
                    SpecialPrayerFilter.NEED_GUIDANCE to strings.specialPrayersFilterNeed,
                    SpecialPrayerFilter.OCCASIONAL to strings.specialPrayersFilterOccasional,
                    SpecialPrayerFilter.DAILY_NAFL to strings.specialPrayersFilterDailyNafl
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
                if (filteredPrayers.isEmpty() && state.prayers.isNotEmpty()) {
                    item(key = "empty", contentType = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.specialPrayersEmptySearch,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = filteredPrayers,
                        key = { it.id },
                        contentType = { "prayer_card" }
                    ) { prayer ->
                        SpecialPrayerListCard(
                            prayer = prayer,
                            language = lang,
                            onClick = { onOpenPrayer(prayer.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpecialPrayerListCard(
    prayer: SpecialPrayerItem,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val numberText = NumberFormatter.localizeDigits(prayer.number.toString(), language)
    val title = if (language == AppLanguage.BANGLA) prayer.nameBn else prayer.nameEn
    val purpose = if (language == AppLanguage.BANGLA) prayer.shortPurposeBn else prayer.shortPurposeEn
    val rakat = if (language == AppLanguage.BANGLA) prayer.rakatBn else prayer.rakatEn
    val duaCountText = NumberFormatter.localizeDigits(prayer.duaRefs.size.toString(), language)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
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
                    fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else PlusJakartaFont,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = prayer.arName,
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = IndoPakFont,
                        fontSize = 19.sp,
                        lineHeight = 30.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = purpose,
                    fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else PlusJakartaFont,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PrayerBadgePill(
                        text = groupLabel(prayer.group, strings),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    PrayerBadgePill(
                        text = rakat,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (prayer.duaRefs.isNotEmpty()) {
                        PrayerBadgePill(
                            text = "$duaCountText ${strings.quickDuaSubtitle}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialPrayerDetailScreen(
    prayer: SpecialPrayerItem,
    resolvedDuas: List<Pair<String, DuaItem>>,
    settings: UserSettings,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenDua: (categoryId: String, duaId: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = settings.appLanguage
    val bodyFont = if (lang == AppLanguage.BANGLA) BanglaFont else PlusJakartaFont

    val title = if (lang == AppLanguage.BANGLA) prayer.nameBn else prayer.nameEn
    val secondaryTitle = if (lang == AppLanguage.BANGLA) prayer.nameEn else prayer.nameBn
    val purpose = if (lang == AppLanguage.BANGLA) prayer.shortPurposeBn else prayer.shortPurposeEn
    val rakat = if (lang == AppLanguage.BANGLA) prayer.rakatBn else prayer.rakatEn
    val timing = if (lang == AppLanguage.BANGLA) prayer.timingBn else prayer.timingEn
    val mode = if (lang == AppLanguage.BANGLA) prayer.modeBn else prayer.modeEn
    val steps = if (lang == AppLanguage.BANGLA) prayer.stepsBn else prayer.stepsEn
    val virtues = if (lang == AppLanguage.BANGLA) prayer.virtuesBn else prayer.virtuesEn
    val reference = if (lang == AppLanguage.BANGLA) prayer.referenceBn else prayer.referenceEn
    val caution = if (lang == AppLanguage.BANGLA) prayer.cautionBn else prayer.cautionEn

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 10.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero card
            item(key = "hero", contentType = "hero") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PrayerBadgePill(
                            text = groupLabel(prayer.group, strings),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = prayer.arName,
                                fontFamily = IndoPakFont,
                                fontSize = 28.sp,
                                lineHeight = 46.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title,
                            fontFamily = bodyFont,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = secondaryTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = purpose,
                            fontFamily = bodyFont,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Quick overview card
            item(key = "overview", contentType = "overview") {
                SectionCard {
                    OverviewInfoRow(
                        label = strings.specialPrayerRakatLabel,
                        value = rakat,
                        lang = lang
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    OverviewInfoRow(
                        label = strings.specialPrayerTimingLabel,
                        value = timing,
                        lang = lang
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    OverviewInfoRow(
                        label = strings.specialPrayerModeLabel,
                        value = mode,
                        lang = lang
                    )
                }
            }

            // Step-by-step guide
            if (steps.isNotEmpty()) {
                item(key = "steps", contentType = "steps") {
                    SectionCard {
                        Text(
                            text = strings.specialPrayerStepsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            steps.forEachIndexed { idx, stepText ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = NumberFormatter.localizeDigits((idx + 1).toString(), lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stepText,
                                        fontFamily = bodyFont,
                                        fontSize = settings.translationFontSizeSp.sp,
                                        lineHeight = (settings.translationFontSizeSp * 1.48f).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Related supplications
            if (resolvedDuas.isNotEmpty()) {
                item(key = "duas_header", contentType = "section_header") {
                    Text(
                        text = strings.specialPrayerDuasTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }
                items(
                    items = resolvedDuas,
                    key = { (_, dua) -> "ref_dua_${dua.id}" },
                    contentType = { "related_dua" }
                ) { (categoryId, dua) ->
                    RelatedDuaCard(
                        categoryId = categoryId,
                        dua = dua,
                        settings = settings,
                        onOpenDua = onOpenDua
                    )
                }
            }

            // Virtues & Evidence
            if (virtues.isNotEmpty() || reference.isNotBlank()) {
                item(key = "virtues", contentType = "virtues") {
                    SectionCard {
                        Text(
                            text = strings.specialPrayerVirtuesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (virtues.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                virtues.forEach { virtue ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 8.dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = virtue,
                                            fontFamily = bodyFont,
                                            fontSize = settings.translationFontSizeSp.sp,
                                            lineHeight = (settings.translationFontSizeSp * 1.48f).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                        if (reference.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${strings.asmaulHusnaReferenceLabel}: $reference",
                                    fontFamily = bodyFont,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Caution / Scholarly notes
            if (caution.isNotBlank()) {
                item(key = "caution", contentType = "caution") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = strings.specialPrayerCautionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = caution,
                                fontFamily = bodyFont,
                                fontSize = (settings.translationFontSizeSp - 0.5f).coerceAtLeast(13f).sp,
                                lineHeight = (settings.translationFontSizeSp * 1.45f).sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // Prev / Next navigation row
            item(key = "nav_row", contentType = "nav_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = hasPrevious,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_left),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = strings.previous, maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onNext,
                        enabled = hasNext,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = strings.next, maxLines = 1)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewInfoRow(
    label: String,
    value: String,
    lang: AppLanguage
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = if (lang == AppLanguage.BANGLA) BanglaFont else PlusJakartaFont,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RelatedDuaCard(
    categoryId: String,
    dua: DuaItem,
    settings: UserSettings,
    onOpenDua: (categoryId: String, duaId: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = settings.appLanguage
    val duaTitle = if (lang == AppLanguage.BANGLA) dua.titleBn else dua.titleEn
    val reference = if (lang == AppLanguage.BANGLA) dua.referenceBn else dua.referenceEn

    SectionCard {
        Text(
            text = duaTitle,
            fontFamily = if (lang == AppLanguage.BANGLA) BanglaFont else PlusJakartaFont,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(10.dp))
        ArabicText(
            text = dua.ar,
            fontSizeSp = settings.arabicFontSizeSp,
            textAlign = TextAlign.Right,
            tajweedEnabled = settings.tajweedColorEnabled
        )
        if (settings.showBanglaPronunciation && dua.bnPronunciation.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = dua.bnPronunciation,
                fontFamily = BanglaFont,
                fontSize = (settings.translationFontSizeSp - 0.5f).coerceAtLeast(13f).sp,
                lineHeight = (settings.translationFontSizeSp * 1.45f).sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dua.bn,
            fontFamily = BanglaFont,
            fontSize = settings.translationFontSizeSp.sp,
            lineHeight = (settings.translationFontSizeSp * 1.5f).sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (settings.showEnglishTranslation && dua.en.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dua.en,
                fontFamily = PlusJakartaFont,
                fontSize = (settings.translationFontSizeSp - 1f).coerceAtLeast(13f).sp,
                lineHeight = (settings.translationFontSizeSp * 1.42f).sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (reference.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${strings.asmaulHusnaReferenceLabel}: $reference",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            onClick = { onOpenDua(categoryId, dua.id) }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.specialPrayerOpenDuaLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PrayerBadgePill(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
