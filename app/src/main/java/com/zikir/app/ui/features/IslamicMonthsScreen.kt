package com.zikir.app.ui.features

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.IslamicMonthItem
import com.zikir.app.data.model.MonthSunnahItem
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.BanglaFont
import com.zikir.app.ui.theme.IndoPakFont

private enum class MonthFilter {
    ALL, MOST_IMPORTANT, SACRED
}

private const val IMPORTANCE_MOST = "MOST_IMPORTANT"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IslamicMonthsScreen(
    state: IslamicMonthsUiState,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = state.settings.appLanguage

    var filter by rememberSaveable { mutableStateOf(MonthFilter.ALL) }
    var recurringExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedMonthNumber by remember { mutableStateOf<Int?>(null) }

    val activeMonth = remember(state.months, state.activeMonthNumber) {
        state.months.firstOrNull { it.number == state.activeMonthNumber }
    }

    val filteredMonths = remember(state.months, filter) {
        when (filter) {
            MonthFilter.ALL -> state.months
            MonthFilter.MOST_IMPORTANT -> state.months.filter { m ->
                m.sunnahs.any { it.importance == IMPORTANCE_MOST }
            }
            MonthFilter.SACRED -> state.months.filter { it.isSacredMonth }
        }
    }

    val selectedIndex = remember(state.months, selectedMonthNumber) {
        val target = selectedMonthNumber ?: return@remember -1
        state.months.indexOfFirst { it.number == target }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.islamicMonthsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (state.activeHijriDateFormatted.isNotBlank()) {
                            Text(
                                text = state.activeHijriDateFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
            if (activeMonth != null) {
                item(key = "active_month_hero", contentType = "hero") {
                    ActiveMonthHeroCard(
                        month = activeMonth,
                        formattedDate = state.activeHijriDateFormatted,
                        isAyyamAlBidToday = state.isAyyamAlBidToday,
                        language = lang,
                        onClick = { selectedMonthNumber = activeMonth.number }
                    )
                }
            }

            if (state.recurringSunnahs.isNotEmpty()) {
                item(key = "recurring_sunnahs", contentType = "recurring") {
                    RecurringSunnahsCard(
                        sunnahs = state.recurringSunnahs,
                        expanded = recurringExpanded,
                        language = lang,
                        onToggle = { recurringExpanded = !recurringExpanded }
                    )
                }
            }

            item(key = "filter_chips", contentType = "filters") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val chips = listOf(
                        MonthFilter.ALL to strings.islamicMonthsFilterAll,
                        MonthFilter.MOST_IMPORTANT to strings.islamicMonthsFilterMostImportant,
                        MonthFilter.SACRED to strings.islamicMonthsFilterSacred
                    )
                    items(chips, key = { it.first.name }) { (chipFilter, label) ->
                        FilterChip(
                            selected = filter == chipFilter,
                            onClick = { filter = chipFilter },
                            label = { Text(text = label, maxLines = 1) }
                        )
                    }
                }
            }

            items(
                items = filteredMonths,
                key = { it.number },
                contentType = { "month_row" }
            ) { month ->
                IslamicMonthRowCard(
                    month = month,
                    isActive = month.number == state.activeMonthNumber,
                    language = lang,
                    onClick = { selectedMonthNumber = month.number }
                )
            }
        }
    }

    if (selectedIndex >= 0 && selectedIndex < state.months.size) {
        val currentMonth = state.months[selectedIndex]
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedMonthNumber = null },
            sheetState = sheetState
        ) {
            IslamicMonthDetailSheetContent(
                month = currentMonth,
                isActive = currentMonth.number == state.activeMonthNumber,
                totalMonths = state.months.size,
                language = lang,
                hasPrevious = selectedIndex > 0,
                hasNext = selectedIndex < state.months.lastIndex,
                onPrevious = {
                    if (selectedIndex > 0) {
                        selectedMonthNumber = state.months[selectedIndex - 1].number
                    }
                },
                onNext = {
                    if (selectedIndex < state.months.lastIndex) {
                        selectedMonthNumber = state.months[selectedIndex + 1].number
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveMonthHeroCard(
    month: IslamicMonthItem,
    formattedDate: String,
    isAyyamAlBidToday: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val name = if (language == AppLanguage.BANGLA) month.nameBn else month.nameEn
    val summary = if (language == AppLanguage.BANGLA) month.summaryBn else month.summaryEn
    val caution = if (language == AppLanguage.BANGLA) month.cautionBn else month.cautionEn
    val topSunnahs = remember(month.sunnahs) {
        month.sunnahs.sortedByDescending { it.importance == IMPORTANCE_MOST }.take(3)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmallBadgePill(
                    text = strings.islamicMonthsCurrentBadge,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
                if (month.isSacredMonth) {
                    SmallBadgePill(
                        text = strings.islamicMonthsSacredBadge,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                if (isAyyamAlBidToday) {
                    SmallBadgePill(
                        text = strings.islamicMonthsAyyamAlBidToday,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (formattedDate.isNotBlank()) {
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = month.arName,
                        fontFamily = IndoPakFont,
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = summary,
                fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            if (topSunnahs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    topSunnahs.forEach { sunnah ->
                        val sTitle = if (language == AppLanguage.BANGLA) sunnah.titleBn else sunnah.titleEn
                        val isMost = sunnah.importance == IMPORTANCE_MOST
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (isMost) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                            )
                            Text(
                                text = sTitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isMost) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (caution.isNotBlank()) caution else strings.islamicMonthsNoSpecificSunnah,
                    fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.islamicMonthsViewDetails,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun RecurringSunnahsCard(
    sunnahs: List<MonthSunnahItem>,
    expanded: Boolean,
    language: AppLanguage,
    onToggle: () -> Unit
) {
    val strings = LocalAppStrings.current
    val countText = NumberFormatter.localizeDigits(sunnahs.size.toString(), language)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onToggle
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_hijri_months),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.islamicMonthsRecurringTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$countText ${strings.islamicMonthsCountUnit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    painter = painterResource(
                        if (expanded) R.drawable.ic_chevron_down else R.drawable.ic_chevron_right
                    ),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    sunnahs.forEach { item ->
                        MonthSunnahDetailCard(item = item, language = language)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IslamicMonthRowCard(
    month: IslamicMonthItem,
    isActive: Boolean,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val numberText = NumberFormatter.localizeDigits(month.number.toString(), language)
    val name = if (language == AppLanguage.BANGLA) month.nameBn else month.nameEn
    val summary = if (language == AppLanguage.BANGLA) month.summaryBn else month.summaryEn
    val hasMostImportant = month.sunnahs.any { it.importance == IMPORTANCE_MOST }
    val sunnahCountText = "${NumberFormatter.localizeDigits(month.sunnahs.size.toString(), language)} ${strings.islamicMonthsCountUnit}"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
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
                    .background(
                        if (isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = month.arName,
                            fontFamily = IndoPakFont,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = summary,
                    fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isActive) {
                        SmallBadgePill(
                            text = strings.islamicMonthsCurrentBadge,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    if (month.isSacredMonth) {
                        SmallBadgePill(
                            text = strings.islamicMonthsSacredBadge,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    if (hasMostImportant) {
                        SmallBadgePill(
                            text = strings.islamicMonthsMostImportantBadge,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (month.sunnahs.isNotEmpty()) {
                        SmallBadgePill(
                            text = sunnahCountText,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IslamicMonthDetailSheetContent(
    month: IslamicMonthItem,
    isActive: Boolean,
    totalMonths: Int,
    language: AppLanguage,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val strings = LocalAppStrings.current
    val progressText = "${NumberFormatter.localizeDigits(month.number.toString(), language)} / ${NumberFormatter.localizeDigits(totalMonths.toString(), language)}"
    val name = if (language == AppLanguage.BANGLA) month.nameBn else month.nameEn
    val secondaryName = if (language == AppLanguage.BANGLA) month.nameEn else month.nameBn
    val summary = if (language == AppLanguage.BANGLA) month.summaryBn else month.summaryEn
    val caution = if (language == AppLanguage.BANGLA) month.cautionBn else month.cautionEn
    val mostImportantList = remember(month.sunnahs) { month.sunnahs.filter { it.importance == IMPORTANCE_MOST } }
    val importantList = remember(month.sunnahs) { month.sunnahs.filter { it.importance != IMPORTANCE_MOST } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SmallBadgePill(
                text = progressText,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isActive) {
                SmallBadgePill(
                    text = strings.islamicMonthsCurrentBadge,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
            if (month.isSacredMonth) {
                SmallBadgePill(
                    text = strings.islamicMonthsSacredBadge,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = month.arName,
                fontFamily = IndoPakFont,
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = secondaryName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = summary,
            fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (mostImportantList.isNotEmpty()) {
                Text(
                    text = strings.islamicMonthsMostImportantBadge,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                mostImportantList.forEach { item ->
                    MonthSunnahDetailCard(item = item, language = language)
                }
            }

            if (importantList.isNotEmpty()) {
                if (mostImportantList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = strings.islamicMonthsImportantBadge,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                importantList.forEach { item ->
                    MonthSunnahDetailCard(item = item, language = language)
                }
            }

            if (month.sunnahs.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = strings.islamicMonthsNoSpecificSunnah,
                        fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (caution.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.islamicMonthsCautionTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = caution,
                            fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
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

@Composable
private fun MonthSunnahDetailCard(
    item: MonthSunnahItem,
    language: AppLanguage
) {
    val strings = LocalAppStrings.current
    val isMost = item.importance == IMPORTANCE_MOST
    val title = if (language == AppLanguage.BANGLA) item.titleBn else item.titleEn
    val timing = if (language == AppLanguage.BANGLA) item.timingBn else item.timingEn
    val detail = if (language == AppLanguage.BANGLA) item.detailBn else item.detailEn
    val reference = if (language == AppLanguage.BANGLA) item.referenceBn else item.referenceEn

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isMost) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isMost) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (isMost) {
                    Spacer(modifier = Modifier.width(8.dp))
                    SmallBadgePill(
                        text = strings.islamicMonthsMostImportantBadge,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            if (timing.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = timing,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = detail,
                fontFamily = if (language == AppLanguage.BANGLA) BanglaFont else null,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
            if (reference.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${strings.asmaulHusnaReferenceLabel}: $reference",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SmallBadgePill(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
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
            maxLines = 1
        )
    }
}
