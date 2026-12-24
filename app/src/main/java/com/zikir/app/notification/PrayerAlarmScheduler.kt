package com.zikir.app.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.ALL_OBLIGATORY_PRAYERS
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.District
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.UserSettings
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object PrayerAlarmScheduler {
    const val CHANNEL_ID = "prayer_times"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_LANGUAGE = "extra_language"

    fun ensureChannel(context: Context, language: AppLanguage) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val name = if (language == AppLanguage.BANGLA) "নামাজের সময়" else "Prayer Times"
        val description = if (language == AppLanguage.BANGLA) {
            "নির্বাচিত ওয়াক্তের অফলাইন রিমাইন্ডার"
        } else {
            "Offline reminders for selected prayer times"
        }
        val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_HIGH).apply {
            this.description = description
        }
        manager.createNotificationChannel(channel)
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (prayer in ALL_OBLIGATORY_PRAYERS) {
            val pending = buildPendingIntent(context, prayer, AppLanguage.BANGLA, PendingIntent.FLAG_NO_CREATE)
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    fun reschedule(
        context: Context,
        settings: UserSettings,
        districts: List<District>
    ) {
        cancelAll(context)
        if (!settings.notificationsEnabled || settings.enabledPrayers.isEmpty() || districts.isEmpty()) return

        ensureChannel(context, settings.appLanguage)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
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

        val todaySchedule = PrayerTimeEngine.calculate(today, now, lat, lng, zoneId)
        val tomorrowSchedule = PrayerTimeEngine.calculate(today.plusDays(1), now, lat, lng, zoneId)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

        for (prayer in settings.enabledPrayers) {
            if (prayer == PrayerName.SUNRISE) continue
            val candidateToday = todaySchedule.timeFor(prayer)
            val triggerAt = if (candidateToday.isAfter(now)) candidateToday else tomorrowSchedule.timeFor(prayer)
            val triggerMs = triggerAt.toEpochMilli()
            val pending = buildPendingIntent(
                context,
                prayer,
                settings.appLanguage,
                PendingIntent.FLAG_UPDATE_CURRENT
            ) ?: continue

            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
            }
        }
    }

    private fun buildPendingIntent(
        context: Context,
        prayer: PrayerName,
        language: AppLanguage,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayer.name)
            putExtra(EXTRA_LANGUAGE, language.name)
        }
        return PendingIntent.getBroadcast(
            context,
            1000 + prayer.ordinal,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
