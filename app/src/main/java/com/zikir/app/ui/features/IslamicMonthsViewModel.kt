package com.zikir.app.ui.features

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.IslamicMonthItem
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.MonthSunnahItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class IslamicMonthsUiState(
    val months: List<IslamicMonthItem> = emptyList(),
    val recurringSunnahs: List<MonthSunnahItem> = emptyList(),
    val activeMonthNumber: Int = 1,
    val activeHijriDay: Int = 1,
    val activeHijriDateFormatted: String = "",
    val activeHijriMonthLabel: String = "",
    val isAyyamAlBidToday: Boolean = false,
    val settings: UserSettings = UserSettings()
)

class IslamicMonthsViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val dataFlow = flow {
        val dataset = contentRepository.getIslamicMonths()
        val districts = contentRepository.getDistricts()
        emit(dataset to districts)
    }

    val uiState: StateFlow<IslamicMonthsUiState> = combine(
        dataFlow,
        settingsRepository.settings
    ) { (dataset, districts), settings ->
        val zoneId = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }
        val now = Instant.now()
        val today = LocalDate.now(zoneId)
        val lang = settings.appLanguage

        val defaultDistrict = districts.firstOrNull { it.id == "dhaka" } ?: districts.firstOrNull()
        val selectedDistrict = districts.firstOrNull { it.id == settings.selectedDistrictId } ?: defaultDistrict
        val useGps = settings.locationSource == LocationSource.GPS &&
            settings.gpsLat != null &&
            settings.gpsLng != null
        val lat = if (useGps) settings.gpsLat!! else (selectedDistrict?.lat ?: 23.8103)
        val lng = if (useGps) settings.gpsLng!! else (selectedDistrict?.lng ?: 90.4125)

        val schedule = PrayerTimeEngine.calculate(
            date = today,
            now = now,
            lat = lat,
            lng = lng,
            zoneId = zoneId
        )

        val hd = HijriCalendarEngine.fromDateTime(
            date = today,
            now = now,
            maghrib = schedule.maghrib,
            transition = settings.hijriTransition,
            offsetDays = settings.hijriOffsetDays
        )
        val monthLabel = if (lang == AppLanguage.BANGLA) {
            HijriCalendarEngine.MONTHS_BN[hd.monthIndex]
        } else {
            HijriCalendarEngine.MONTHS_EN[hd.monthIndex]
        }
        val formattedDate = NumberFormatter.localizeDigits("${hd.day} $monthLabel ${hd.year}", lang)

        IslamicMonthsUiState(
            months = dataset.months,
            recurringSunnahs = dataset.recurringSunnahs,
            activeMonthNumber = hd.monthIndex + 1,
            activeHijriDay = hd.day,
            activeHijriDateFormatted = formattedDate,
            activeHijriMonthLabel = monthLabel,
            isAyyamAlBidToday = hd.day in 13..15,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = IslamicMonthsUiState()
    )

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            IslamicMonthsViewModel(contentRepository, settingsRepository) as T
    }
}
