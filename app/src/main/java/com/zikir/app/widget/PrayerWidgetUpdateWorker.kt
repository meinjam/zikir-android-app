package com.zikir.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.zikir.app.ZikirApp
import com.zikir.app.notification.PrayerAlarmScheduler
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class PrayerWidgetUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ZikirApp ?: return Result.success()
        val settings = app.container.settingsRepository.settings.first()
        val districts = app.container.contentRepository.getDistricts()
        PrayerAlarmScheduler.reschedule(applicationContext, settings, districts)

        val widget = PrayerWidget()
        val tick = System.currentTimeMillis()
        for (glanceId in GlanceAppWidgetManager(applicationContext).getGlanceIds(PrayerWidget::class.java)) {
            updateAppWidgetState(applicationContext, glanceId) { prefs ->
                prefs[KEY_WIDGET_REFRESH_TICK] = tick
            }
            widget.update(applicationContext, glanceId)
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "zikir_prayer_widget_periodic"

        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<PrayerWidgetUpdateWorker>(30, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
