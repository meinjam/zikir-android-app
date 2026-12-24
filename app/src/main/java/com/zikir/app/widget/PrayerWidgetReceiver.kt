package com.zikir.app.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class PrayerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        PrayerWidgetUpdateWorker.schedulePeriodic(context.applicationContext)
    }
}
