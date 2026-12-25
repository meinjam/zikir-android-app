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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikir.app.R
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.PrayerName
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings
import java.time.LocalDate
import java.time.YearMonth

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
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit
) {
    val strings = LocalAppStrings.current
    val showTodayButton = state.selectedDate != state.today ||
        state.displayedMonth != YearMonth.from(state.today)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.calendarTitle,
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.prayerTimesForDate} · ${state.locationLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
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
