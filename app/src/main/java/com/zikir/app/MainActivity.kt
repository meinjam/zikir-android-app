package com.zikir.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.UserSettings
import com.zikir.app.notification.PrayerAlarmScheduler
import com.zikir.app.ui.i18n.BnStrings
import com.zikir.app.ui.i18n.EnStrings
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.navigation.ZikirNavHost
import com.zikir.app.ui.theme.ZikirTheme
import com.zikir.app.widget.PrayerWidget
import com.zikir.app.widget.PrayerWidgetUpdateWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val container = (application as ZikirApp).container
        val appContext = applicationContext
        PrayerWidgetUpdateWorker.schedulePeriodic(appContext)

        val syncAlarmsAndWidget: () -> Unit = {
            lifecycleScope.launch {
                val latest = container.settingsRepository.settings.first()
                val districts = container.contentRepository.getDistricts()
                PrayerAlarmScheduler.reschedule(appContext, latest, districts)
                PrayerWidget.refreshAll(appContext)
            }
        }

        setContent {
            val settings by container.settingsRepository.settings
                .collectAsStateWithLifecycle(initialValue = UserSettings())
            val strings = if (settings.appLanguage == AppLanguage.BANGLA) BnStrings else EnStrings

            CompositionLocalProvider(LocalAppStrings provides strings) {
                ZikirTheme(
                    themeMode = settings.themeMode,
                    useBanglaFont = settings.appLanguage == AppLanguage.BANGLA
                ) {
                    ZikirNavHost(
                        container = container,
                        onScheduleOrWidgetChanged = syncAlarmsAndWidget
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch {
            PrayerWidget.refreshAll(applicationContext)
        }
    }
}
