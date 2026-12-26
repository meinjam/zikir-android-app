package com.zikir.app.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.PrayerName
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.ForbiddenPillBgDark
import com.zikir.app.ui.theme.ForbiddenPillBgLight
import com.zikir.app.ui.theme.ForbiddenTitleDark
import com.zikir.app.ui.theme.ForbiddenTitleLight
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private val CALENDAR_PRAYERS = listOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit
) {
    val strings = LocalAppStrings.current
    var isGridView by rememberSaveable { mutableStateOf(false) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val showTodayButton = state.selectedDate != state.today ||
        state.displayedMonth != YearMonth.from(state.today)
    val listState = rememberLazyListState()

    LaunchedEffect(state.displayedMonth, isGridView) {
        if (!isGridView && state.displayedMonth == YearMonth.from(state.today)) {
            val targetIdx = (state.today.dayOfMonth - 1).coerceAtLeast(0)
            if (targetIdx < state.dailyItems.size) {
                listState.scrollToItem(targetIdx)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = strings.calendarTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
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
                },
                actions = {
                    if (showTodayButton) {
                        TextButton(onClick = onJumpToToday) {
                            Text(
                                text = strings.todayLabel,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            painter = painterResource(
                                if (isGridView) R.drawable.ic_list_view else R.drawable.ic_features
                            ),
                            contentDescription = if (isGridView) strings.calendarToggleList else strings.calendarToggleGrid,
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
                .padding(top = innerPadding.calculateTopPadding())
                .consumeWindowInsets(innerPadding)
        ) {
            MonthYearSelectorRow(
                monthValue = state.displayedMonthValue,
                year = state.displayedYear,
                todayYear = state.today.year,
                language = state.language,
                onSelectMonth = { m -> onSelectMonthYear(state.displayedYear, m) },
                onSelectYear = { y -> onSelectMonthYear(y, state.displayedMonthValue) }
            )

            if (!isGridView) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = innerPadding.calculateBottomPadding() + 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = state.dailyItems,
                        key = { it.date.toString() },
                        contentType = { "daily_schedule" }
                    ) { item ->
                        CalendarDailyScheduleCard(
                            item = item,
                            zoneId = state.zoneId,
                            language = state.language,
                            isDark = isDark
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = innerPadding.calculateBottomPadding() + 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "month_header", contentType = "header") {
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(onClick = onPreviousMonth) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_chevron_left),
                                        contentDescription = strings.previous,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = state.gregorianMonthTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = state.hijriMonthSpan,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = state.banglaMonthSpan,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                IconButton(onClick = onNextMonth) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_chevron_right),
                                        contentDescription = strings.next,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    item(key = "grid", contentType = "grid") {
                        SectionCard {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                strings.weekdaysSunFirst.forEachIndexed { index, label ->
                                    val isFriday = index == 5
                                    Text(
                                        text = label,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(vertical = 6.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isFriday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isFriday) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                state.cells.chunked(7).forEach { week ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        week.forEach { cell ->
                                            if (cell == null) {
                                                Box(modifier = Modifier.weight(1f).height(50.dp))
                                            } else {
                                                CalendarDayTile(
                                                    cell = cell,
                                                    onClick = { onSelectDate(cell.date) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "selected_dates", contentType = "dates") {
                        SectionCard {
                            DateSummaryRow(strings.hijriDateLabel, state.selectedHijriFull)
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            DateSummaryRow(strings.banglaDateLabel, state.selectedBanglaFull)
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            DateSummaryRow(strings.gregorianDateLabel, state.selectedGregorianFull)
                        }
                    }

                    val schedule = state.selectedSchedule
                    if (schedule != null) {
                        item(key = "selected_prayers", contentType = "prayers") {
                            SectionCard {
                                Text(
                                    text = "${strings.prayerTimesForDate} · ${state.locationLabel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val sunriseText = PrayerTimeEngine.formatTimeCompact(
                                    schedule.sunrise,
                                    state.zoneId,
                                    state.language
                                )
                                val sunsetText = PrayerTimeEngine.formatTimeCompact(
                                    schedule.maghrib,
                                    state.zoneId,
                                    state.language
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sunrise),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${strings.sunrise}: $sunriseText",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sunset),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${strings.sunset}: $sunsetText",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                val sehriText = PrayerTimeEngine.formatTimeCompact(
                                    schedule.sehriEnd,
                                    state.zoneId,
                                    state.language
                                )
                                val iftarText = PrayerTimeEngine.formatTimeCompact(
                                    schedule.iftar,
                                    state.zoneId,
                                    state.language
                                )
                                Text(
                                    text = "${strings.sehri}: $sehriText   ·   ${strings.iftar}: $iftarText",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(6.dp))

                                val isFriday = state.selectedDate.dayOfWeek == java.time.DayOfWeek.FRIDAY
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    CALENDAR_PRAYERS.forEach { prayer ->
                                        val (start, end) = schedule.rangeFor(prayer)
                                        val range = "${PrayerTimeEngine.formatTimeCompact(start, state.zoneId, state.language)} - ${
                                            PrayerTimeEngine.formatTimeCompact(end, state.zoneId, state.language)
                                        }"
                                        val iconRes = when (prayer) {
                                            PrayerName.FAJR -> R.drawable.ic_prayer_fajr
                                            PrayerName.DHUHR -> R.drawable.ic_prayer_dhuhr
                                            PrayerName.ASR -> R.drawable.ic_prayer_asr
                                            PrayerName.MAGHRIB -> R.drawable.ic_prayer_maghrib
                                            PrayerName.ISHA -> R.drawable.ic_prayer_isha
                                            PrayerName.SUNRISE -> R.drawable.ic_sunrise
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                painter = painterResource(iconRes),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = strings.prayerLabel(prayer, isFriday),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = range,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthYearSelectorRow(
    monthValue: Int,
    year: Int,
    todayYear: Int,
    language: AppLanguage,
    onSelectMonth: (Int) -> Unit,
    onSelectYear: (Int) -> Unit
) {
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var yearMenuExpanded by remember { mutableStateOf(false) }
    val yearOptions = remember(todayYear) { (todayYear - 5..todayYear + 5).toList() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            DropdownSelectorBox(
                label = HijriCalendarEngine.gregorianMonthName(monthValue, language),
                onClick = { monthMenuExpanded = true }
            )
            DropdownMenu(
                expanded = monthMenuExpanded,
                onDismissRequest = { monthMenuExpanded = false }
            ) {
                (1..12).forEach { m ->
                    DropdownMenuItem(
                        text = { Text(HijriCalendarEngine.gregorianMonthName(m, language)) },
                        onClick = {
                            monthMenuExpanded = false
                            onSelectMonth(m)
                        }
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            DropdownSelectorBox(
                label = NumberFormatter.localizeDigits(year.toString(), language),
                onClick = { yearMenuExpanded = true }
            )
            DropdownMenu(
                expanded = yearMenuExpanded,
                onDismissRequest = { yearMenuExpanded = false }
            ) {
                yearOptions.forEach { y ->
                    DropdownMenuItem(
                        text = { Text(NumberFormatter.localizeDigits(y.toString(), language)) },
                        onClick = {
                            yearMenuExpanded = false
                            onSelectYear(y)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DropdownSelectorBox(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CalendarDailyScheduleCard(
    item: CalendarDayScheduleItem,
    zoneId: ZoneId,
    language: AppLanguage,
    isDark: Boolean
) {
    val strings = LocalAppStrings.current
    val schedule = item.schedule
    val forbiddenBg = if (isDark) ForbiddenPillBgDark else ForbiddenPillBgLight
    val forbiddenText = if (isDark) ForbiddenTitleDark else ForbiddenTitleLight

    Column(modifier = Modifier.fillMaxWidth()) {
        // Primary date header banner (Muslim Day style, Ocean Cyan-Teal palette)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.gregorianHeader,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center
                    )
                    if (item.isToday) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = strings.todayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.hijriAndBanglaSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 5-column Prayer Times card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CALENDAR_PRAYERS.forEach { prayer ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = strings.prayerLabel(prayer, item.isFriday),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = PrayerTimeEngine.formatTimeCompact(
                                    schedule.timeFor(prayer),
                                    zoneId,
                                    language
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Two split cards: Sunrise/Sunset and Sehri/Iftar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SplitMetricCard(
                    leftLabel = strings.sunrise,
                    leftValue = PrayerTimeEngine.formatTimeCompact(schedule.sunrise, zoneId, language),
                    rightLabel = strings.sunset,
                    rightValue = PrayerTimeEngine.formatTimeCompact(schedule.maghrib, zoneId, language),
                    modifier = Modifier.weight(1f)
                )
                SplitMetricCard(
                    leftLabel = strings.sehri,
                    leftValue = PrayerTimeEngine.formatTimeCompact(schedule.sehriEnd, zoneId, language),
                    rightLabel = strings.iftar,
                    rightValue = PrayerTimeEngine.formatTimeCompact(schedule.iftar, zoneId, language),
                    modifier = Modifier.weight(1f)
                )
            }

            // Forbidden times section
            Text(
                text = strings.forbiddenTimesTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForbiddenRangeChip(
                    label = strings.forbiddenMorning,
                    range = "${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenMorningStart, zoneId, language)} - ${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenMorningEnd, zoneId, language)}",
                    bgColor = forbiddenBg,
                    textColor = forbiddenText,
                    modifier = Modifier.weight(1f)
                )
                ForbiddenRangeChip(
                    label = strings.forbiddenNoon,
                    range = "${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenNoonStart, zoneId, language)} - ${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenNoonEnd, zoneId, language)}",
                    bgColor = forbiddenBg,
                    textColor = forbiddenText,
                    modifier = Modifier.weight(1f)
                )
                ForbiddenRangeChip(
                    label = strings.forbiddenEvening,
                    range = "${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenEveningStart, zoneId, language)} - ${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenEveningEnd, zoneId, language)}",
                    bgColor = forbiddenBg,
                    textColor = forbiddenText,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SplitMetricCard(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = leftLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = leftValue,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(32.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = rightLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = rightValue,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ForbiddenRangeChip(
    label: String,
    range: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = textColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = range,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CalendarDayTile(
    cell: CalendarDayCell,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        cell.isSelected -> MaterialTheme.colorScheme.primary
        cell.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        else -> Color.Transparent
    }
    val borderMod = if (cell.isToday && !cell.isSelected) {
        Modifier.border(
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(10.dp)
        )
    } else {
        Modifier
    }
    val primaryTextColor = when {
        cell.isSelected -> MaterialTheme.colorScheme.onPrimary
        cell.isFriday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subTextColor = when {
        cell.isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(borderMod)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = cell.gregorianDay,
            fontSize = 14.sp,
            fontWeight = if (cell.isSelected || cell.isToday) FontWeight.Bold else FontWeight.Medium,
            color = primaryTextColor,
            maxLines = 1
        )
        Text(
            text = cell.hijriDay,
            fontSize = 10.sp,
            color = subTextColor,
            maxLines = 1
        )
    }
}

@Composable
private fun DateSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
