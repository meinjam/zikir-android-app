package com.zikir.app.notification

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.zikir.app.MainActivity
import com.zikir.app.R
import com.zikir.app.ZikirApp
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.PrayerName
import com.zikir.app.ui.i18n.BnStrings
import com.zikir.app.ui.i18n.EnStrings
import com.zikir.app.widget.PrayerWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME)
            ?.let { runCatching { PrayerName.valueOf(it) }.getOrNull() }
            ?: return
        val language = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_LANGUAGE)
            ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.BANGLA

        val canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (canPost) {
            PrayerAlarmScheduler.ensureChannel(context, language)
            val strings = if (language == AppLanguage.BANGLA) BnStrings else EnStrings
            val isFriday = java.time.LocalDate.now().dayOfWeek == java.time.DayOfWeek.FRIDAY
            val prayerTitle = strings.prayerLabel(prayer, isFriday)
            val title = if (language == AppLanguage.BANGLA) {
                "$prayerTitle-এর ওয়াক্ত শুরু হয়েছে"
            } else {
                "Time for $prayerTitle"
            }
            val body = if (language == AppLanguage.BANGLA) {
                "যিকির অ্যাপ খুলতে ট্যাপ করুন"
            } else {
                "Tap to open Zikir"
            }
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                context,
                prayer.ordinal,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, PrayerAlarmScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build()
            NotificationManagerCompat.from(context).notify(2000 + prayer.ordinal, notification)
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? ZikirApp ?: return@launch
                val settings = app.container.settingsRepository.settings.first()
                val districts = app.container.contentRepository.getDistricts()
                PrayerAlarmScheduler.reschedule(context.applicationContext, settings, districts)
                PrayerWidget.refreshAll(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
