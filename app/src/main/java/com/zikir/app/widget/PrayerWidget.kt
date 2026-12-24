package com.zikir.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.zikir.app.MainActivity
import com.zikir.app.R
import com.zikir.app.ZikirApp
import com.zikir.app.data.engine.DailyPrayerSchedule
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.PrayerName
import com.zikir.app.ui.i18n.BnStrings
import com.zikir.app.ui.i18n.EnStrings
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val WIDGET_FARD_PRAYERS = listOf(
    PrayerName.FAJR,
    PrayerName.DHUHR,
    PrayerName.ASR,
    PrayerName.MAGHRIB,
    PrayerName.ISHA
)

private val BgColor = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF16201C))
private val PrimaryColor = ColorProvider(day = Color(0xFF2D6A4F), night = Color(0xFF74C69D))
private val HighlightBgColor = ColorProvider(day = Color(0xFFD8F3DC), night = Color(0xFF1D4231))
private val OnSurfaceColor = ColorProvider(day = Color(0xFF13211B), night = Color(0xFFEDF5F0))
private val OnSurfaceMutedColor = ColorProvider(day = Color(0xFF4A5E54), night = Color(0xFF9AB0A5))

private data class WidgetSnapshot(
    val language: AppLanguage,
    val locationLabel: String,
    val hijriDate: String,
    val schedule: DailyPrayerSchedule,
    val zoneId: ZoneId
)

class PrayerWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, EXPANDED_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context.applicationContext)
        provideContent {
            val size = LocalSize.current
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

    private suspend fun loadSnapshot(appContext: Context): WidgetSnapshot? {
        val app = appContext as? ZikirApp ?: return null
        val settings = app.container.settingsRepository.settings.first()
        val districts = app.container.contentRepository.getDistricts()
        if (districts.isEmpty()) return null

        val zoneId = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }
        val now = Instant.now()
        val today = LocalDate.now(zoneId)
        val defaultDistrict = districts.firstOrNull { it.id == "dhaka" } ?: districts.first()
        val selectedDistrict = districts.firstOrNull { it.id == settings.selectedDistrictId } ?: defaultDistrict
        val useGps = settings.locationSource == LocationSource.GPS &&
            settings.gpsLat != null &&
            settings.gpsLng != null
        val lat = if (useGps) settings.gpsLat!! else selectedDistrict.lat
        val lng = if (useGps) settings.gpsLng!! else selectedDistrict.lng
        val lang = settings.appLanguage
        val label = if (useGps) {
            if (lang == AppLanguage.BANGLA) settings.gpsLabelBn ?: selectedDistrict.nameBn
            else settings.gpsLabelEn ?: selectedDistrict.nameEn
        } else {
            if (lang == AppLanguage.BANGLA) selectedDistrict.nameBn else selectedDistrict.nameEn
        }
        val schedule = PrayerTimeEngine.calculate(today, now, lat, lng, zoneId)
        val hijri = HijriCalendarEngine.format(
            date = today,
            now = now,
            maghrib = schedule.maghrib,
            transition = settings.hijriTransition,
            offsetDays = settings.hijriOffsetDays,
            language = lang
        )
        return WidgetSnapshot(lang, label, hijri, schedule, zoneId)
    }

    companion object {
        val COMPACT_SIZE = DpSize(140.dp, 100.dp)
        val EXPANDED_SIZE = DpSize(250.dp, 120.dp)
    }
}

@Composable
private fun EmptyWidgetContent() {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(BgColor)
            .cornerRadius(18.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Zikir",
            style = TextStyle(color = PrimaryColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun CompactWidgetContent(snapshot: WidgetSnapshot) {
    val strings = if (snapshot.language == AppLanguage.BANGLA) BnStrings else EnStrings
    val nextTitle = when {
        snapshot.schedule.nextEvent == PrayerName.SUNRISE -> strings.sunrise
        snapshot.schedule.isNextEventTomorrow -> strings.tomorrowFajr
        else -> strings.prayerLabel(snapshot.schedule.nextEvent)
    }
    val nextTime = PrayerTimeEngine.formatTime(
        snapshot.schedule.nextEventTime,
        snapshot.zoneId,
        snapshot.language
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(BgColor)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${strings.appName} · ${snapshot.locationLabel}",
            style = TextStyle(color = OnSurfaceMutedColor, fontSize = 11.sp, fontWeight = FontWeight.Medium),
            maxLines = 1
        )
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = nextTitle,
            style = TextStyle(color = PrimaryColor, fontSize = 14.sp, fontWeight = FontWeight.Bold),
            maxLines = 1
        )
        Text(
            text = nextTime,
            style = TextStyle(color = OnSurfaceColor, fontSize = 18.sp, fontWeight = FontWeight.Bold),
            maxLines = 1
        )
    }
}

@Composable
private fun ExpandedWidgetContent(snapshot: WidgetSnapshot) {
    val strings = if (snapshot.language == AppLanguage.BANGLA) BnStrings else EnStrings
    val nextTitle = when {
        snapshot.schedule.nextEvent == PrayerName.SUNRISE -> strings.fajrEndsAtSunrise
        snapshot.schedule.isNextEventTomorrow -> strings.tomorrowFajr
        else -> strings.prayerLabel(snapshot.schedule.nextEvent)
    }
    val nextTime = PrayerTimeEngine.formatTime(
        snapshot.schedule.nextEventTime,
        snapshot.zoneId,
        snapshot.language
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(BgColor)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "${snapshot.locationLabel} · ${snapshot.hijriDate}",
                    style = TextStyle(color = OnSurfaceMutedColor, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1
                )
                Text(
                    text = nextTitle,
                    style = TextStyle(color = PrimaryColor, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
            Text(
                text = nextTime,
                style = TextStyle(color = OnSurfaceColor, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (prayer in WIDGET_FARD_PRAYERS) {
                val isActive = snapshot.schedule.activeWaqt == prayer
                val timeLabel = NumberFormatter.localizeDigits(
                    PrayerTimeEngine.formatTime(
                        snapshot.schedule.timeFor(prayer),
                        snapshot.zoneId,
                        AppLanguage.ENGLISH
                    ).substringBefore(" "),
                    snapshot.language
                )
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .background(if (isActive) HighlightBgColor else BgColor)
                        .cornerRadius(10.dp)
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.prayerLabel(prayer),
                        style = TextStyle(
                            color = if (isActive) PrimaryColor else OnSurfaceMutedColor,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = timeLabel,
                        style = TextStyle(
                            color = OnSurfaceColor,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
