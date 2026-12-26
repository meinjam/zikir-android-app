package com.zikir.app.ui.features

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zikir.app.R
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.model.AmolCategory
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.BuiltInAmol
import com.zikir.app.data.model.DEFAULT_SUNNAH_AMOLS
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.prayerAmolId
import com.zikir.app.data.model.prayerJamaahId
import com.zikir.app.data.model.prayerTakbirUlaId
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.i18n.LocalAppStrings
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

private val TRACKABLE_PRAYERS = listOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmolTrackerScreen(
    state: AmolTrackerUiState,
    onBack: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
    onTogglePrayer: (PrayerName) -> Unit,
    onTogglePrayerBonus: (PrayerName, Boolean) -> Unit,
    onToggleAmol: (String) -> Unit,
    onAddCustomAmol: (String) -> Unit,
    onDeleteCustomAmol: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lang = state.settings.appLanguage
    val haptics = LocalHapticFeedback.current
    var showAddDialog by remember { mutableStateOf(false) }

    var fardExpanded by remember { mutableStateOf(true) }
    var naflExpanded by remember { mutableStateOf(false) }
    var quranExpanded by remember { mutableStateOf(false) }
    var protectionExpanded by remember { mutableStateOf(false) }
    var selfDevExpanded by remember { mutableStateOf(false) }
    var customExpanded by remember { mutableStateOf(true) }

    val progress = if (state.totalCount > 0) {
        (state.completedCount.toFloat() / state.totalCount).coerceIn(0f, 1f)
    } else {
        0f
    }
    val pctText = "${NumberFormatter.localizeDigits((progress * 100f).roundToInt().toString(), lang)}%"
    val isFriday = state.selectedDate.dayOfWeek == DayOfWeek.FRIDAY

    val dateStrip = remember(state.today) {
        (-30L..3L).map { state.today.plusDays(it) }
    }
    val dateRowState = rememberLazyListState()
    LaunchedEffect(state.selectedDate, dateStrip) {
        val idx = dateStrip.indexOf(state.selectedDate)
        if (idx >= 0) {
            dateRowState.animateScrollToItem((idx - 2).coerceAtLeast(0))
        }
    }

    val naflItems = remember { DEFAULT_SUNNAH_AMOLS.filter { it.category == AmolCategory.NAFL } }
    val quranItems = remember { DEFAULT_SUNNAH_AMOLS.filter { it.category == AmolCategory.QURAN_ILM } }
    val protectionItems = remember { DEFAULT_SUNNAH_AMOLS.filter { it.category == AmolCategory.PROTECTION_DUAS } }
    val selfDevItems = remember { DEFAULT_SUNNAH_AMOLS.filter { it.category == AmolCategory.SELF_DEV } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = strings.featureAmolTrackerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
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
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = strings.amolAddButton,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    if (!state.isToday) {
                        IconButton(onClick = onJumpToToday) {
                            Icon(
                                painter = painterResource(R.drawable.ic_reset),
                                contentDescription = strings.todayLabel,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
            // Sticky Date Strip Header (Muslim Day style)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = HijriCalendarEngine.formatWeekdayMonthDayYear(state.selectedDate, lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = onJumpToToday) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar),
                                contentDescription = strings.todayLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    LazyRow(
                        state = dateRowState,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = dateStrip, key = { it.toString() }) { date ->
                            val isSelected = date == state.selectedDate
                            val isFuture = date.isAfter(state.today)
                            val dayText = NumberFormatter.localizeDigits(date.dayOfMonth.toString(), lang)
                            val weekdayText = HijriCalendarEngine.weekdayShort(date.dayOfWeek, lang)
                            Column(
                                modifier = Modifier
                                    .width(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (isFuture) {
                                            Toast.makeText(
                                                context,
                                                strings.amolFutureNotAllowed,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            onSelectDate(date)
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = weekdayText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surface
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || date == state.today) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Medium
                                        },
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = innerPadding.calculateBottomPadding() + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary circular progress card
                item(key = "summary", contentType = "summary") {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularPercentRing(
                                progress = progress,
                                label = pctText,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.amolTrackTodayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (state.isToday) {
                                        "${NumberFormatter.localizeDigits(state.streakDays.toString(), lang)} ${strings.amolStreakLabel} · ${strings.amolSyncedWithHomeNote}"
                                    } else {
                                        "${NumberFormatter.localizeDigits(state.streakDays.toString(), lang)} ${strings.amolStreakLabel}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${NumberFormatter.localizeDigits(state.completedCount.toString(), lang)}/${NumberFormatter.localizeDigits(state.totalCount.toString(), lang)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }

                // 1. Fard Prayers collapsible accordion card
                val fardDoneCount = TRACKABLE_PRAYERS.count { prayerAmolId(it) in state.completedIds }
                item(key = "fard_section", contentType = "accordion") {
                    CollapsibleAmolSectionCard(
                        title = strings.amolPrayersSection,
                        doneCount = fardDoneCount,
                        totalCount = TRACKABLE_PRAYERS.size,
                        expanded = fardExpanded,
                        language = lang,
                        onToggleExpand = { fardExpanded = !fardExpanded }
                    ) {
                        TRACKABLE_PRAYERS.forEachIndexed { index, prayer ->
                            val done = prayerAmolId(prayer) in state.completedIds
                            val jamaahDone = prayerJamaahId(prayer) in state.completedBonuses
                            val takbirDone = prayerTakbirUlaId(prayer) in state.completedBonuses
                            val iconRes = when (prayer) {
                                PrayerName.FAJR -> R.drawable.ic_prayer_fajr
                                PrayerName.DHUHR -> R.drawable.ic_prayer_dhuhr
                                PrayerName.ASR -> R.drawable.ic_prayer_asr
                                PrayerName.MAGHRIB -> R.drawable.ic_prayer_maghrib
                                PrayerName.ISHA -> R.drawable.ic_prayer_isha
                                PrayerName.SUNRISE -> R.drawable.ic_sunrise
                            }
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePrayer(prayer)
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(iconRes),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = strings.prayerLabel(prayer, isFriday),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    CheckCircleBadge(checked = done)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 52.dp, bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BonusToggleChip(
                                        label = strings.amolPrayedInJamaah,
                                        checked = jamaahDone,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePrayerBonus(prayer, true)
                                        }
                                    )
                                    BonusToggleChip(
                                        label = strings.amolTakbirUla,
                                        checked = takbirDone,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePrayerBonus(prayer, false)
                                        }
                                    )
                                }
                            }
                            if (index < TRACKABLE_PRAYERS.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }

                // 2. Nafl Prayers
                item(key = "nafl_section", contentType = "accordion") {
                    BuiltInAmolCategoryCard(
                        title = strings.amolNaflSection,
                        iconRes = R.drawable.ic_mosque,
                        items = naflItems,
                        completedIds = state.completedIds,
                        expanded = naflExpanded,
                        language = lang,
                        onToggleExpand = { naflExpanded = !naflExpanded },
                        onToggleItem = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAmol(id)
                        }
                    )
                }

                // 3. Quran & Islamic Knowledge
                item(key = "quran_section", contentType = "accordion") {
                    BuiltInAmolCategoryCard(
                        title = strings.amolQuranIlmSection,
                        iconRes = R.drawable.ic_surah,
                        items = quranItems,
                        completedIds = state.completedIds,
                        expanded = quranExpanded,
                        language = lang,
                        onToggleExpand = { quranExpanded = !quranExpanded },
                        onToggleItem = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAmol(id)
                        }
                    )
                }

                // 4. Protection Duas & Dhikr
                item(key = "protection_section", contentType = "accordion") {
                    BuiltInAmolCategoryCard(
                        title = strings.amolProtectionDuasSection,
                        iconRes = R.drawable.ic_dua,
                        items = protectionItems,
                        completedIds = state.completedIds,
                        expanded = protectionExpanded,
                        language = lang,
                        onToggleExpand = { protectionExpanded = !protectionExpanded },
                        onToggleItem = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAmol(id)
                        }
                    )
                }

                // 5. Self Development
                item(key = "self_dev_section", contentType = "accordion") {
                    BuiltInAmolCategoryCard(
                        title = strings.amolSelfDevSection,
                        iconRes = R.drawable.ic_amol_tracker,
                        items = selfDevItems,
                        completedIds = state.completedIds,
                        expanded = selfDevExpanded,
                        language = lang,
                        onToggleExpand = { selfDevExpanded = !selfDevExpanded },
                        onToggleItem = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAmol(id)
                        }
                    )
                }

                // 6. Custom Amols
                val customDone = state.customAmols.count { it.id in state.completedIds }
                item(key = "custom_section", contentType = "accordion") {
                    CollapsibleAmolSectionCard(
                        title = strings.amolCustomSection,
                        doneCount = customDone,
                        totalCount = state.customAmols.size,
                        expanded = customExpanded,
                        language = lang,
                        onToggleExpand = { customExpanded = !customExpanded }
                    ) {
                        if (state.customAmols.isEmpty()) {
                            Text(
                                text = strings.amolAddPlaceholder,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            state.customAmols.forEachIndexed { index, custom ->
                                val done = custom.id in state.completedIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleAmol(custom.id)
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CheckCircleBadge(checked = done)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = custom.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (done) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteCustomAmol(custom.id) }) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_delete),
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (index < state.customAmols.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = { showAddDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_add),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.amolAddButton)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var input by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.amolAddDialogTitle) },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(strings.amolAddPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onAddCustomAmol(input)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(strings.saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}

@Composable
private fun BuiltInAmolCategoryCard(
    title: String,
    @DrawableRes iconRes: Int,
    items: List<BuiltInAmol>,
    completedIds: Set<String>,
    expanded: Boolean,
    language: AppLanguage,
    onToggleExpand: () -> Unit,
    onToggleItem: (String) -> Unit
) {
    val doneCount = items.count { it.id in completedIds }
    CollapsibleAmolSectionCard(
        title = title,
        doneCount = doneCount,
        totalCount = items.size,
        expanded = expanded,
        language = language,
        onToggleExpand = onToggleExpand
    ) {
        items.forEachIndexed { index, item ->
            val done = item.id in completedIds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleItem(item.id) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.BANGLA) item.titleBn else item.titleEn,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (language == AppLanguage.BANGLA) item.subtitleBn else item.subtitleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CheckCircleBadge(checked = done)
            }
            if (index < items.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun CollapsibleAmolSectionCard(
    title: String,
    doneCount: Int,
    totalCount: Int,
    expanded: Boolean,
    language: AppLanguage,
    onToggleExpand: () -> Unit,
    content: @Composable () -> Unit
) {
    val progress = if (totalCount > 0) (doneCount.toFloat() / totalCount).coerceIn(0f, 1f) else 0f
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "accordion_arrow"
    )
    val countText = "${NumberFormatter.localizeDigits(doneCount.toString(), language)}/${NumberFormatter.localizeDigits(totalCount.toString(), language)}"

    SectionCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggleExpand() }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .width(120.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(rotation)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun BonusToggleChip(
    label: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(11.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                color = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CheckCircleBadge(checked: Boolean) {
    Surface(
        modifier = Modifier.size(28.dp),
        shape = CircleShape,
        color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.4.dp,
            color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        if (checked) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CircularPercentRing(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = MaterialTheme.colorScheme.primary
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 5.dp.toPx()
            drawCircle(color = trackColor, style = Stroke(width = strokePx))
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = progress.coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
