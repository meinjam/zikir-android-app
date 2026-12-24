package com.zikir.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.zikir.app.ZikirApp
import com.zikir.app.widget.PrayerWidget
import com.zikir.app.widget.PrayerWidgetUpdateWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? ZikirApp ?: return@launch
                val settings = app.container.settingsRepository.settings.first()
                val districts = app.container.contentRepository.getDistricts()
                PrayerAlarmScheduler.reschedule(context.applicationContext, settings, districts)
                PrayerWidgetUpdateWorker.schedulePeriodic(context.applicationContext)
                PrayerWidget().updateAll(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
