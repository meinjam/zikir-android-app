package com.zikir.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.zikir.app.MainActivity
import com.zikir.app.R
import com.zikir.app.ZikirApp
import com.zikir.app.data.engine.DailyPrayerSchedule
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.District
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.UserSettings
import com.zikir.app.ui.i18n.BnStrings
import com.zikir.app.ui.i18n.EnStrings
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal val KEY_WIDGET_REFRESH_TICK = longPreferencesKey("widget_refresh_tick")

private val WhiteText = ColorProvider(Color.White)
private val WhiteText90 = ColorProvider(Color(0xE6FFFFFF))
private val WhiteText82 = ColorProvider(Color(0xD1FFFFFF))
private val ForbiddenWidgetRed = ColorProvider(Color(0xFFFF9490))

private data class WidgetSnapshot(
    val language: AppLanguage,
    val hijriShort: String,
    val weekdayGregorian: String,
    val updatedTime: String,
    val schedule: DailyPrayerSchedule,
    val activeWaqtTitle: String,
    val isForbiddenActive: Boolean,
    val activeRange: String,
    val sunriseCompact: String,
    val sunsetCompact: String,
    val sehriCompact: String,
    val iftarCompact: String,
    val bgResId: Int,
    val celestialResId: Int
)

class RefreshPrayerWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[KEY_WIDGET_REFRESH_TICK] = System.currentTimeMillis()
        }
        PrayerWidget().update(context, glanceId)
    }
}

class PrayerWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, EXPANDED_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? ZikirApp
        if (app == null) {
            provideContent { EmptyWidgetContent() }
            return
        }
        val initialSettings = app.container.settingsRepository.settings.first()
        val districts = app.container.contentRepository.getDistricts()

        provideContent {
            val size = LocalSize.current
            val prefs = currentState<Preferences>()
            val refreshTick = prefs[KEY_WIDGET_REFRESH_TICK] ?: 0L
            val settings by app.container.settingsRepository.settings.collectAsState(initial = initialSettings)
            val snapshot = remember(refreshTick, settings, districts) {
                if (districts.isEmpty()) null else computeSnapshot(settings, districts, Instant.now())
            }

            if (snapshot == null) {
                EmptyWidgetContent()
            } else if (size.width >= EXPANDED_SIZE.width) {
                ExpandedWidgetContent(snapshot)
            } else {
                CompactWidgetContent(snapshot)
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable
    ) {
        val fallback = RemoteViews(context.packageName, R.layout.widget_error_fallback)
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    private fun computeSnapshot(
        settings: UserSettings,
        districts: List<District>,
        now: Instant
    ): WidgetSnapshot {
        val zoneId = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }
        val today = LocalDate.now(zoneId)
        val lang = settings.appLanguage
        val strings = if (lang == AppLanguage.BANGLA) BnStrings else EnStrings

        val defaultDistrict = districts.firstOrNull { it.id == "dhaka" } ?: districts.first()
        val selectedDistrict = districts.firstOrNull { it.id == settings.selectedDistrictId } ?: defaultDistrict
        val useGps = settings.locationSource == LocationSource.GPS &&
            settings.gpsLat != null &&
            settings.gpsLng != null
        val lat = if (useGps) settings.gpsLat!! else selectedDistrict.lat
        val lng = if (useGps) settings.gpsLng!! else selectedDistrict.lng

        val schedule = PrayerTimeEngine.calculate(today, now, lat, lng, zoneId)
        val activeWaqt = schedule.activeWaqt
        val isFriday = today.dayOfWeek == java.time.DayOfWeek.FRIDAY
        val forbiddenWindow = schedule.activeForbiddenWindow(now)
        val isForbiddenActive = forbiddenWindow != null
        val activeWaqtTitle = when {
            isForbiddenActive -> strings.forbiddenShortTitle
            activeWaqt != null -> strings.prayerLabel(activeWaqt, isFriday)
            else -> strings.duhaLabel
        }
        val (rangeStart, rangeEnd) = when {
            forbiddenWindow != null -> forbiddenWindow
            activeWaqt != null -> schedule.rangeFor(activeWaqt)
            else -> schedule.duhaStart to schedule.duhaEnd
        }
        val activeRange = "${PrayerTimeEngine.formatTimeCompact(rangeStart, zoneId, lang)} - ${
            PrayerTimeEngine.formatTimeCompact(rangeEnd, zoneId, lang)
        }"

        val hijriShort = HijriCalendarEngine.formatHijriShort(
            date = today,
            now = now,
            maghrib = schedule.maghrib,
            transition = settings.hijriTransition,
            offsetDays = settings.hijriOffsetDays,
            language = lang
        )
        val weekdayGregorian = HijriCalendarEngine.formatFullWeekdayAndGregorian(today, lang)
        val updatedTime = PrayerTimeEngine.formatTime12hAmPm(now, zoneId, lang)

        val bgResId = when (activeWaqt) {
            PrayerName.FAJR -> R.drawable.widget_bg_fajr
            PrayerName.SUNRISE, null -> R.drawable.widget_bg_morning
            PrayerName.DHUHR -> R.drawable.widget_bg_dhuhr
            PrayerName.ASR -> R.drawable.widget_bg_asr
            PrayerName.MAGHRIB -> R.drawable.widget_bg_maghrib
            PrayerName.ISHA -> R.drawable.widget_bg_isha
        }
        val celestialResId = when (activeWaqt) {
            PrayerName.FAJR -> R.drawable.ic_widget_fajr
            PrayerName.SUNRISE, null -> R.drawable.ic_widget_morning
            PrayerName.DHUHR -> R.drawable.ic_widget_dhuhr
            PrayerName.ASR -> R.drawable.ic_widget_asr
            PrayerName.MAGHRIB -> R.drawable.ic_widget_maghrib
            PrayerName.ISHA -> R.drawable.ic_widget_isha
        }

        return WidgetSnapshot(
            language = lang,
            hijriShort = hijriShort,
            weekdayGregorian = weekdayGregorian,
            updatedTime = updatedTime,
            schedule = schedule,
            activeWaqtTitle = activeWaqtTitle,
            isForbiddenActive = isForbiddenActive,
            activeRange = activeRange,
            sunriseCompact = PrayerTimeEngine.formatTimeCompact(schedule.sunrise, zoneId, lang),
            sunsetCompact = PrayerTimeEngine.formatTimeCompact(schedule.maghrib, zoneId, lang),
            sehriCompact = PrayerTimeEngine.formatTimeCompact(schedule.sehriEnd, zoneId, lang),
            iftarCompact = PrayerTimeEngine.formatTimeCompact(schedule.iftar, zoneId, lang),
            bgResId = bgResId,
            celestialResId = celestialResId
        )
    }

    companion object {
        val COMPACT_SIZE = DpSize(140.dp, 100.dp)
        val EXPANDED_SIZE = DpSize(250.dp, 110.dp)

        suspend fun refreshAll(context: Context) {
            val widget = PrayerWidget()
            val tick = System.currentTimeMillis()
            for (glanceId in GlanceAppWidgetManager(context).getGlanceIds(PrayerWidget::class.java)) {
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[KEY_WIDGET_REFRESH_TICK] = tick
                }
                widget.update(context, glanceId)
            }
        }
    }
}

@Composable
private fun EmptyWidgetContent() {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_bg_isha))
            .cornerRadius(22.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "যিকির",
            style = TextStyle(color = WhiteText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun CompactWidgetContent(snapshot: WidgetSnapshot) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(snapshot.bgResId))
            .cornerRadius(22.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = snapshot.hijriShort,
                style = TextStyle(color = WhiteText90, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Box(
                modifier = GlanceModifier
                    .size(28.dp)
                    .background(ImageProvider(R.drawable.widget_refresh_circle_bg))
                    .clickable(actionRunCallback<RefreshPrayerWidgetAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_refresh),
                    contentDescription = "Refresh",
                    modifier = GlanceModifier.size(15.dp)
                )
            }
        }
        Spacer(modifier = GlanceModifier.defaultWeight())
        Text(
            text = snapshot.activeWaqtTitle,
            style = TextStyle(
                color = if (snapshot.isForbiddenActive) ForbiddenWidgetRed else WhiteText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Text(
            text = snapshot.activeRange,
            style = TextStyle(color = WhiteText90, fontSize = 12.sp, fontWeight = FontWeight.Medium),
            maxLines = 1
        )
    }
}

@Composable
private fun ExpandedWidgetContent(snapshot: WidgetSnapshot) {
    val strings = if (snapshot.language == AppLanguage.BANGLA) BnStrings else EnStrings

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(snapshot.bgResId))
            .cornerRadius(22.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Top row: brand + dates on left, updated timestamp + celestial icon + refresh button on right
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = GlanceModifier.defaultWeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_brand),
                    contentDescription = strings.appName,
                    modifier = GlanceModifier.size(38.dp)
                )
                Spacer(modifier = GlanceModifier.width(10.dp))
                Column {
                    Text(
                        text = snapshot.hijriShort,
                        style = TextStyle(
                            color = WhiteText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = snapshot.weekdayGregorian,
                        style = TextStyle(
                            color = WhiteText82,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        maxLines = 1
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${strings.updatedLabel}: ${snapshot.updatedTime}",
                    style = TextStyle(
                        color = WhiteText82,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(snapshot.celestialResId),
                        contentDescription = null,
                        modifier = GlanceModifier.size(34.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(34.dp)
                            .background(ImageProvider(R.drawable.widget_refresh_circle_bg))
                            .clickable(actionRunCallback<RefreshPrayerWidgetAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_refresh),
                            contentDescription = "Refresh",
                            modifier = GlanceModifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.defaultWeight())

        // Bottom row: active waqt + range on left, Sunrise/Sunset/Sehri/Iftar on right
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = GlanceModifier.defaultWeight(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = snapshot.activeWaqtTitle,
                    style = TextStyle(
                        color = if (snapshot.isForbiddenActive) ForbiddenWidgetRed else WhiteText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = snapshot.activeRange,
                    style = TextStyle(
                        color = WhiteText90,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${strings.sunrise}: ${snapshot.sunriseCompact}",
                    style = TextStyle(
                        color = WhiteText82,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    maxLines = 1
                )
                Text(
                    text = "${strings.sunset}: ${snapshot.sunsetCompact}",
                    style = TextStyle(
                        color = WhiteText82,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = "${strings.sehri}: ${snapshot.sehriCompact}",
                    style = TextStyle(
                        color = WhiteText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = "${strings.iftar}: ${snapshot.iftarCompact}",
                    style = TextStyle(
                        color = WhiteText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
