package com.zikir.app.ui.home

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import com.zikir.app.R
import com.zikir.app.data.engine.DailyPrayerSchedule
import com.zikir.app.data.engine.HeroSlideType
import com.zikir.app.data.engine.NumberFormatter
import kotlinx.coroutines.delay
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.DailyAmolStep
import com.zikir.app.data.model.PrayerName
import com.zikir.app.ui.components.SectionCard
import com.zikir.app.ui.dailyamol.DailyAmolHomeCard
import com.zikir.app.ui.dailyamol.DailyAmolUiState
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.theme.ForbiddenHeroRed
import com.zikir.app.ui.theme.ForbiddenPillBgDark
import com.zikir.app.ui.theme.ForbiddenPillBgLight
import com.zikir.app.ui.theme.ForbiddenTitleDark
import com.zikir.app.ui.theme.ForbiddenTitleLight
import com.zikir.app.ui.theme.PrayerDotAmber
import com.zikir.app.ui.theme.SkyAsr
import com.zikir.app.ui.theme.SkyDhuhr
import com.zikir.app.ui.theme.SkyFajr
import com.zikir.app.ui.theme.SkyIsha
import com.zikir.app.ui.theme.SkyMaghrib
import com.zikir.app.ui.theme.SkyMorning

private val OBLIGATORY_PRAYERS = listOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
)

private val DARK_SKY_TINT = Color(0xFF07131D)

private enum class ReferenceDialogType {
    FORBIDDEN,
    NAFL
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    dailyAmolState: DailyAmolUiState,
    contentPadding: PaddingValues,
    onOpenDua: () -> Unit,
    onOpenSurah: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSearch: () -> Unit,
    onTogglePrayerCompleted: (PrayerName) -> Unit,
    onOpenDailyAmolStep: (DailyAmolStep) -> Unit,
    onOpenDailyAmolOverview: () -> Unit,
    onResetDailyAmolToday: () -> Unit
) {
    val strings = LocalAppStrings.current
    val schedule = state.schedule
    val activeWaqt = schedule?.activeWaqt
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var activeReferenceDialog by remember { mutableStateOf<ReferenceDialogType?>(null) }

    val baseSky = when (activeWaqt) {
        PrayerName.FAJR -> SkyFajr
        PrayerName.SUNRISE, null -> SkyMorning
        PrayerName.DHUHR -> SkyDhuhr
        PrayerName.ASR -> SkyAsr
        PrayerName.MAGHRIB -> SkyMaghrib
        PrayerName.ISHA -> SkyIsha
    }
    val skyColors = if (isDark) {
        baseSky.map { lerp(it, DARK_SKY_TINT, 0.18f) }
    } else {
        baseSky
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
        DisposableEffect(view, isDark) {
            onDispose {
                val window = (view.context as? Activity)?.window ?: return@onDispose
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        )
    ) {
        item(key = "hero_and_sheet", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(skyColors))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawSkyIllustration(activeWaqt)
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = contentPadding.calculateTopPadding() + 12.dp,
                                bottom = 18.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top date + bell header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenCalendar() }
                                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_calendar),
                                    contentDescription = strings.calendarTitle,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = state.heroHijriHeader,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.heroSubDateHeader,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.84f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable { onOpenSearch() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_search),
                                        contentDescription = strings.searchTitle,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .clickable { onOpenLocationSettings() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_bell),
                                        contentDescription = strings.alarmAction,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    if (state.notificationsEnabled) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 7.dp, end = 7.dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(PrayerDotAmber)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Single steady arc gauge; only the waqt title auto-cycles when multiple overlap
                        val isFriday = schedule?.date?.dayOfWeek == java.time.DayOfWeek.FRIDAY
                        val slides = state.heroSlides
                        val primarySlide = slides.firstOrNull()
                        val activeTitles = remember(slides, strings, activeWaqt, isFriday) {
                            if (slides.isNotEmpty()) {
                                slides.map { slide ->
                                    val isForbidden = slide.type == HeroSlideType.FORBIDDEN_MORNING ||
                                        slide.type == HeroSlideType.FORBIDDEN_NOON ||
                                        slide.type == HeroSlideType.FORBIDDEN_EVENING
                                    heroSlideTitle(slide.type, strings, isFriday) to isForbidden
                                }
                            } else {
                                listOf((activeWaqt?.let { strings.prayerLabel(it, isFriday) } ?: strings.morningTime) to false)
                            }
                        }
                        val gaugeProgress = primarySlide?.progressFraction ?: state.waqtProgressFraction
                        val gaugeCountdown = primarySlide?.countdownSeconds ?: state.countdownSeconds
                        val gaugeSubtitle = when {
                            primarySlide != null -> strings.remainingToEnd
                            schedule == null -> ""
                            activeWaqt != null -> strings.remainingToEnd
                            else -> "${strings.prayerLabel(schedule.nextEvent, isFriday)} · ${strings.startsIn}"
                        }

                        ArcCountdownGauge(
                            progress = gaugeProgress,
                            titles = activeTitles,
                            subtitle = gaugeSubtitle,
                            countdown = NumberFormatter.formatCountdown(gaugeCountdown, state.language)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Location + sunrise/sunset pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .height(34.dp)
                                    .weight(1f, fill = false)
                                    .clip(CircleShape)
                                    .clickable { onOpenLocationSettings() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (state.isGpsActive) R.drawable.ic_gps else R.drawable.ic_location
                                        ),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = state.locationLabel,
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (schedule != null) {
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
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sunrise),
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.92f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${strings.sunrise}: ",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Text(
                                            text = sunriseText,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(14.dp)
                                                .background(Color.White.copy(alpha = 0.35f))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sunset),
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.92f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${strings.sunset}: ",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Text(
                                            text = sunsetText,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Rounded top prayer sheet
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            if (schedule != null) {
                                OBLIGATORY_PRAYERS.forEach { prayer ->
                                    PrayerTrackerRow(
                                        prayer = prayer,
                                        schedule = schedule,
                                        state = state,
                                        onToggleCompleted = { onTogglePrayerCompleted(prayer) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clickable { onOpenLocationSettings() },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_bell),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.alarmAction,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(24.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                )

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clickable { onOpenCalendar() },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_calendar),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.calendarTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "daily_amol", contentType = "daily_amol") {
            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                DailyAmolHomeCard(
                    state = dailyAmolState,
                    onOpenStep = onOpenDailyAmolStep,
                    onOpenOverview = onOpenDailyAmolOverview,
                    onResetToday = onResetDailyAmolToday
                )
            }
        }

        item(key = "shortcuts", contentType = "shortcuts") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickShortcutCard(
                    iconRes = R.drawable.ic_dua,
                    title = strings.quickDuaTitle,
                    subtitle = "${NumberFormatter.localizeDigits(state.duaCount.toString(), state.language)} ${strings.quickDuaSubtitle}",
                    onClick = onOpenDua,
                    modifier = Modifier.weight(1f)
                )
                QuickShortcutCard(
                    iconRes = R.drawable.ic_surah,
                    title = strings.quickSurahTitle,
                    subtitle = "${NumberFormatter.localizeDigits(state.surahCount.toString(), state.language)} ${strings.quickSurahSubtitle}",
                    onClick = onOpenSurah,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (schedule != null) {
            item(key = "sehri_iftar", contentType = "sehri_iftar") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                    SehriIftarCard(state = state)
                }
            }

            item(key = "forbidden_times", contentType = "forbidden_times") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                    ForbiddenTimesCard(
                        schedule = schedule,
                        state = state,
                        isDark = isDark,
                        onOpenReference = { activeReferenceDialog = ReferenceDialogType.FORBIDDEN }
                    )
                }
            }

            item(key = "nafl_times", contentType = "nafl_times") {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                    NaflTimesCard(
                        schedule = schedule,
                        state = state,
                        onOpenReference = { activeReferenceDialog = ReferenceDialogType.NAFL }
                    )
                }
            }
        }
    }

    activeReferenceDialog?.let { dialogType ->
        val isForbidden = dialogType == ReferenceDialogType.FORBIDDEN
        val title = if (isForbidden) strings.forbiddenTimesTitle else strings.naflTimesTitle
        val body = if (isForbidden) strings.forbiddenReferenceBody else strings.naflReferenceBody
        val accentColor = if (isForbidden) {
            if (isDark) ForbiddenTitleDark else ForbiddenTitleLight
        } else {
            MaterialTheme.colorScheme.primary
        }
        ReferenceModalDialog(
            title = title,
            body = body,
            accentColor = accentColor,
            closeLabel = strings.closeLabel,
            onDismiss = { activeReferenceDialog = null }
        )
    }
}

@Composable
private fun ReferenceModalDialog(
    title: String,
    body: String,
    accentColor: Color,
    closeLabel: String,
    onDismiss: () -> Unit
) {
    val paragraphs = remember(body) { body.split("\n\n").filter { it.isNotBlank() } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = title,
                    color = accentColor,
                    fontSize = 19.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    paragraphs.forEach { paragraph ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                FilledTonalButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = closeLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSkyIllustration(activeWaqt: PrayerName?) {
    // Gentle atmospheric curve behind the lower hero
    drawCircle(
        color = Color.White.copy(alpha = 0.045f),
        radius = size.width * 0.65f,
        center = Offset(size.width * 0.14f, size.height * 0.56f)
    )

    when (activeWaqt) {
        PrayerName.FAJR -> {
            // Soft dawn glow near bottom-right horizon + 3 fading stars
            val glowCenter = Offset(size.width * 0.55f, size.height * 0.44f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8FD4E6).copy(alpha = 0.22f), Color.Transparent),
                    center = glowCenter,
                    radius = size.width * 0.48f
                ),
                center = glowCenter,
                radius = size.width * 0.48f
            )
            drawStar(Offset(size.width * 0.18f, size.height * 0.20f), 2.0.dp.toPx(), 0.35f)
            drawStar(Offset(size.width * 0.72f, size.height * 0.16f), 1.8.dp.toPx(), 0.30f)
            drawStar(Offset(size.width * 0.85f, size.height * 0.24f), 2.2.dp.toPx(), 0.26f)
        }
        PrayerName.SUNRISE, null -> {
            // Fresh morning rising sun glow
            val sunCenter = Offset(size.width * 0.80f, size.height * 0.26f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF3C4).copy(alpha = 0.26f),
                        Color(0xFFFFE599).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = size.width * 0.26f
                ),
                center = sunCenter,
                radius = size.width * 0.26f
            )
            drawCircle(color = Color(0xFFFFF8DC).copy(alpha = 0.55f), radius = 11.dp.toPx(), center = sunCenter)
        }
        PrayerName.DHUHR -> {
            // Crisp midday sun glow
            val sunCenter = Offset(size.width * 0.78f, size.height * 0.20f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = size.width * 0.28f
                ),
                center = sunCenter,
                radius = size.width * 0.28f
            )
            drawCircle(color = Color.White.copy(alpha = 0.62f), radius = 12.dp.toPx(), center = sunCenter)
        }
        PrayerName.ASR -> {
            // Warm golden afternoon sun lower on the right
            val sunCenter = Offset(size.width * 0.82f, size.height * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD580).copy(alpha = 0.30f),
                        Color(0xFFFFC14D).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = size.width * 0.28f
                ),
                center = sunCenter,
                radius = size.width * 0.28f
            )
            drawCircle(color = Color(0xFFFFE09E).copy(alpha = 0.65f), radius = 11.dp.toPx(), center = sunCenter)
        }
        PrayerName.MAGHRIB -> {
            // Warm twilight amber horizon glow + first evening star
            val glowCenter = Offset(size.width * 0.52f, size.height * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFB070).copy(alpha = 0.28f),
                        Color(0xFFFF8C5A).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = glowCenter,
                    radius = size.width * 0.46f
                ),
                center = glowCenter,
                radius = size.width * 0.46f
            )
            drawStar(Offset(size.width * 0.78f, size.height * 0.19f), 2.4.dp.toPx(), 0.60f)
            drawStar(Offset(size.width * 0.22f, size.height * 0.21f), 1.6.dp.toPx(), 0.35f)
        }
        PrayerName.ISHA -> {
            // Clean crescent moon (PathOperation.Difference) + radial aura + 5 stars
            val moonCenter = Offset(size.width * 0.80f, size.height * 0.21f)
            val moonR = 13.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF8E1).copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = moonCenter,
                    radius = size.width * 0.22f
                ),
                center = moonCenter,
                radius = size.width * 0.22f
            )
            val outerMoon = Path().apply {
                addOval(Rect(center = moonCenter, radius = moonR))
            }
            val cutoutMoon = Path().apply {
                addOval(
                    Rect(
                        center = Offset(moonCenter.x + moonR * 0.42f, moonCenter.y - moonR * 0.30f),
                        radius = moonR * 0.84f
                    )
                )
            }
            val crescent = Path().apply {
                op(outerMoon, cutoutMoon, PathOperation.Difference)
            }
            drawPath(crescent, color = Color(0xFFFFF8E1).copy(alpha = 0.90f))

            drawStar(Offset(size.width * 0.16f, size.height * 0.20f), 1.8.dp.toPx(), 0.42f)
            drawStar(Offset(size.width * 0.28f, size.height * 0.27f), 1.4.dp.toPx(), 0.28f)
            drawStar(Offset(size.width * 0.67f, size.height * 0.17f), 1.5.dp.toPx(), 0.38f)
            drawStar(Offset(size.width * 0.90f, size.height * 0.28f), 1.7.dp.toPx(), 0.48f)
            drawStar(Offset(size.width * 0.12f, size.height * 0.31f), 1.3.dp.toPx(), 0.25f)
        }
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, alpha: Float) {
    drawCircle(color = Color.White.copy(alpha = alpha), radius = radius, center = center)
}

private fun heroSlideTitle(
    type: HeroSlideType,
    strings: com.zikir.app.ui.i18n.AppStrings,
    isFriday: Boolean
): String = when (type) {
    HeroSlideType.FAJR -> strings.fajr
    HeroSlideType.DHUHR -> strings.prayerLabel(PrayerName.DHUHR, isFriday)
    HeroSlideType.ASR -> strings.asr
    HeroSlideType.MAGHRIB -> strings.maghrib
    HeroSlideType.ISHA -> strings.isha
    HeroSlideType.DUHA -> strings.duhaLabel
    HeroSlideType.AWWABIN -> strings.awwabinLabel
    HeroSlideType.TAHAJJUD -> strings.tahajjudLabel
    HeroSlideType.FORBIDDEN_MORNING,
    HeroSlideType.FORBIDDEN_NOON,
    HeroSlideType.FORBIDDEN_EVENING -> strings.forbiddenShortTitle
}

@Composable
private fun TabularCountdownText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    digitWidth: Dp,
    colonWidth: Dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        text.forEach { ch ->
            val isColon = ch == ':'
            Box(
                modifier = Modifier.width(if (isColon) colonWidth else digitWidth),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ch.toString(),
                    color = color,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun ArcCountdownGauge(
    progress: Float,
    titles: List<Pair<String, Boolean>>,
    subtitle: String,
    countdown: String
) {
    val clamped = progress.coerceIn(0f, 1f)
    var titleIndex by remember(titles) { mutableStateOf(0) }
    LaunchedEffect(titles) {
        titleIndex = 0
        if (titles.size > 1) {
            while (true) {
                delay(3_200L)
                titleIndex = (titleIndex + 1) % titles.size
            }
        }
    }
    val displayedEntry = titles.getOrElse(titleIndex) { titles.firstOrNull() ?: ("" to false) }

    Box(
        modifier = Modifier
            .width(220.dp)
            .height(166.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 11.dp.toPx()
            val arcSize = minOf(186.dp.toPx(), size.width - strokeWidth)
            val topLeft = Offset(
                x = (size.width - arcSize) / 2f,
                y = strokeWidth / 2f + 4.dp.toPx()
            )
            drawArc(
                color = Color.White.copy(alpha = 0.18f),
                startAngle = 145f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (clamped > 0f) {
                drawArc(
                    color = Color.White,
                    startAngle = 145f,
                    sweepAngle = 250f * clamped,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                if (titles.size > 1) {
                    AnimatedContent(
                        targetState = displayedEntry,
                        transitionSpec = {
                            (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                (slideOutVertically { -it / 2 } + fadeOut())
                        },
                        label = "waqtTitle"
                    ) { (currentTitle, isForbidden) ->
                        Text(
                            text = currentTitle,
                            color = if (isForbidden) ForbiddenHeroRed else Color.White,
                            fontSize = 23.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = displayedEntry.first,
                        color = if (displayedEntry.second) ForbiddenHeroRed else Color.White,
                        fontSize = 23.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(5.dp))
            TabularCountdownText(
                text = countdown,
                color = Color.White,
                fontSize = 24.sp,
                digitWidth = 15.dp,
                colonWidth = 7.dp
            )
        }
    }
}

@Composable
private fun PrayerTrackerRow(
    prayer: PrayerName,
    schedule: DailyPrayerSchedule,
    state: HomeUiState,
    onToggleCompleted: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isActive = schedule.activeWaqt == prayer
    val isCompleted = prayer in state.completedPrayers
    val showNotifyDot = state.notificationsEnabled && prayer in state.enabledNotificationPrayers
    val (start, end) = schedule.rangeFor(prayer)
    val rangeText = "${PrayerTimeEngine.formatTimeCompact(start, state.zoneId, state.language)} - ${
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

    val rowBg = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.60f)
    } else {
        Color.Transparent
    }
    val contentColor = if (isActive) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val mutedColor = if (isActive) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(role = Role.Checkbox, onClick = onToggleCompleted)
            .padding(start = 18.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        val isFriday = schedule.date.dayOfWeek == java.time.DayOfWeek.FRIDAY
        Text(
            text = strings.prayerLabel(prayer, isFriday),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = contentColor,
            modifier = Modifier.weight(1f)
        )
        if (showNotifyDot) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(PrayerDotAmber)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = rangeText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = mutedColor
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun SehriIftarCard(state: HomeUiState) {
    val strings = LocalAppStrings.current
    val nextSehriText = state.nextSehriTime?.let {
        PrayerTimeEngine.formatTimeCompact(it, state.zoneId, state.language)
    } ?: "--:--"
    val nextIftarText = state.nextIftarTime?.let {
        PrayerTimeEngine.formatTimeCompact(it, state.zoneId, state.language)
    } ?: "--:--"
    val countdownText = NumberFormatter.formatCountdown(state.sehriIftarCountdownSeconds, state.language)
    val countdownLabel = if (state.isNextFastEventSehri) {
        strings.untilSehriLabel
    } else {
        strings.untilIftarLabel
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = nextSehriText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.nextSehriLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(42.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = nextIftarText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.nextIftarLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TabularCountdownText(
                        text = countdownText,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        digitWidth = 10.dp,
                        colonWidth = 5.dp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = countdownLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ForbiddenTimesCard(
    schedule: DailyPrayerSchedule,
    state: HomeUiState,
    isDark: Boolean,
    onOpenReference: () -> Unit
) {
    val strings = LocalAppStrings.current
    val titleColor = if (isDark) ForbiddenTitleDark else ForbiddenTitleLight
    val pillBg = if (isDark) ForbiddenPillBgDark else ForbiddenPillBgLight

    val morningRange = "${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenMorningStart, state.zoneId, state.language)} - ${
        PrayerTimeEngine.formatTimeCompact(schedule.forbiddenMorningEnd, state.zoneId, state.language)
    }"
    val noonRange = "${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenNoonStart, state.zoneId, state.language)} - ${
        PrayerTimeEngine.formatTimeCompact(schedule.forbiddenNoonEnd, state.zoneId, state.language)
    }"
    val eveningRange = "${PrayerTimeEngine.formatTimeCompact(schedule.forbiddenEveningStart, state.zoneId, state.language)} - ${
        PrayerTimeEngine.formatTimeCompact(schedule.forbiddenEveningEnd, state.zoneId, state.language)
    }"

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.forbiddenTimesTitle,
                style = MaterialTheme.typography.titleMedium,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            Text(
                text = strings.viewReference,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenReference)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = strings.forbiddenTimesNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ForbiddenPill(strings.forbiddenMorning, morningRange, pillBg, Modifier.weight(1f))
            ForbiddenPill(strings.forbiddenNoon, noonRange, pillBg, Modifier.weight(1f))
            ForbiddenPill(strings.forbiddenEvening, eveningRange, pillBg, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ForbiddenPill(
    label: String,
    range: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = range,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun NaflTimesCard(
    schedule: DailyPrayerSchedule,
    state: HomeUiState,
    onOpenReference: () -> Unit
) {
    val strings = LocalAppStrings.current
    val duhaRange = "${PrayerTimeEngine.formatTimeCompact(schedule.duhaStart, state.zoneId, state.language)} - ${
        PrayerTimeEngine.formatTimeCompact(schedule.duhaEnd, state.zoneId, state.language)
    }"
    val zawalTime = PrayerTimeEngine.formatTimeCompact(schedule.zawalStart, state.zoneId, state.language)
    val awwabinRange = "${strings.afterMaghrib} - ${
        PrayerTimeEngine.formatTimeCompact(schedule.awwabinEnd, state.zoneId, state.language)
    }"
    val tahajjudRange = "${strings.afterIsha} - ${
        PrayerTimeEngine.formatTimeCompact(schedule.tahajjudEnd, state.zoneId, state.language)
    }"
    val lastThirdTime = PrayerTimeEngine.formatTimeCompact(schedule.lastThirdOfNightStart, state.zoneId, state.language)

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.naflTimesTitle,
                style = MaterialTheme.typography.titleMedium,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = strings.viewReference,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenReference)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NaflTimeRow(R.drawable.ic_prayer_dhuhr, strings.duhaLabel, duhaRange)
            NaflTimeRow(R.drawable.ic_prayer_zawal, strings.zawalStartLabel, zawalTime)
            NaflTimeRow(R.drawable.ic_prayer_maghrib, strings.awwabinLabel, awwabinRange)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_prayer_isha),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp).size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = strings.tahajjudLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = tahajjudRange,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.lastThirdNightStarts}: $lastThirdTime",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NaflTimeRow(
    iconRes: Int,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickShortcutCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
