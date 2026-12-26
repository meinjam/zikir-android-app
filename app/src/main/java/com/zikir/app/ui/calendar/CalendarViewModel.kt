package com.zikir.app.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.engine.BanglaCalendarEngine
import com.zikir.app.data.engine.DailyPrayerSchedule
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.NumberFormatter
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

data class CalendarDayCell(
    val date: LocalDate,
    val gregorianDay: String,
    val hijriDay: String,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isFriday: Boolean
)

data class CalendarDayScheduleItem(
    val date: LocalDate,
    val isToday: Boolean,
    val isFriday: Boolean,
    val gregorianHeader: String,
    val hijriAndBanglaSub: String,
    val schedule: DailyPrayerSchedule
)

data class CalendarUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    val displayedMonthValue: Int = LocalDate.now().monthValue,
    val displayedYear: Int = LocalDate.now().year,
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val language: AppLanguage = AppLanguage.BANGLA,
    val zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
    val locationLabel: String = "ঢাকা",
    val gregorianMonthTitle: String = "",
    val banglaMonthSpan: String = "",
    val hijriMonthSpan: String = "",
    val cells: List<CalendarDayCell?> = emptyList(),
    val dailyItems: List<CalendarDayScheduleItem> = emptyList(),
    val selectedHijriFull: String = "",
    val selectedBanglaFull: String = "",
    val selectedGregorianFull: String = "",
    val selectedSchedule: DailyPrayerSchedule? = null
)

class CalendarViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val defaultZone: ZoneId = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }
    private val displayedMonthFlow = MutableStateFlow(YearMonth.now(defaultZone))
    private val selectedDateFlow = MutableStateFlow(LocalDate.now(defaultZone))

    private val districtsFlow = flow {
        emit(contentRepository.getDistricts())
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        settingsRepository.settings,
        districtsFlow,
        displayedMonthFlow,
        selectedDateFlow
    ) { settings, districts, month, selectedDate ->
        val zoneId = defaultZone
        val today = LocalDate.now(zoneId)
        val lang = settings.appLanguage

        val defaultDistrict = districts.firstOrNull { it.id == "dhaka" } ?: districts.first()
        val selectedDistrict = districts.firstOrNull { it.id == settings.selectedDistrictId } ?: defaultDistrict
        val useGps = settings.locationSource == LocationSource.GPS &&
            settings.gpsLat != null &&
            settings.gpsLng != null
        val lat = if (useGps) settings.gpsLat!! else selectedDistrict.lat
        val lng = if (useGps) settings.gpsLng!! else selectedDistrict.lng
        val label = if (useGps) {
            if (lang == AppLanguage.BANGLA) settings.gpsLabelBn ?: selectedDistrict.nameBn
            else settings.gpsLabelEn ?: selectedDistrict.nameEn
        } else {
            if (lang == AppLanguage.BANGLA) selectedDistrict.nameBn else selectedDistrict.nameEn
        }

        val firstOfMonth = month.atDay(1)
        val leadingEmpty = firstOfMonth.dayOfWeek.value % 7
        val dailyItems = ArrayList<CalendarDayScheduleItem>(month.lengthOfMonth())
        val cells = buildList<CalendarDayCell?> {
            repeat(leadingEmpty) { add(null) }
            for (day in 1..month.lengthOfMonth()) {
                val date = month.atDay(day)
                val hd = HijriCalendarEngine.fromGregorianDate(date, settings.hijriOffsetDays)
                val isToday = date == today
                val isFriday = date.dayOfWeek == DayOfWeek.FRIDAY
                add(
                    CalendarDayCell(
                        date = date,
                        gregorianDay = NumberFormatter.localizeDigits(day.toString(), lang),
                        hijriDay = NumberFormatter.localizeDigits(hd.day.toString(), lang),
                        isToday = isToday,
                        isSelected = date == selectedDate,
                        isFriday = isFriday
                    )
                )
                val daySchedule = PrayerTimeEngine.calculate(
                    date = date,
                    now = date.atTime(LocalTime.NOON).atZone(zoneId).toInstant(),
                    lat = lat,
                    lng = lng,
                    zoneId = zoneId
                )
                val hijriText = HijriCalendarEngine.formatDateOnly(date, settings.hijriOffsetDays, lang)
                val banglaText = BanglaCalendarEngine.format(date, lang)
                dailyItems.add(
                    CalendarDayScheduleItem(
                        date = date,
                        isToday = isToday,
                        isFriday = isFriday,
                        gregorianHeader = HijriCalendarEngine.formatDateWithWeekday(date, lang),
                        hijriAndBanglaSub = "$hijriText • $banglaText",
                        schedule = daySchedule
                    )
                )
            }
            while (size % 7 != 0) {
                add(null)
            }
        }

        val schedule = dailyItems.firstOrNull { it.date == selectedDate }?.schedule
            ?: PrayerTimeEngine.calculate(
                date = selectedDate,
                now = selectedDate.atTime(LocalTime.NOON).atZone(zoneId).toInstant(),
                lat = lat,
                lng = lng,
                zoneId = zoneId
            )

        CalendarUiState(
            displayedMonth = month,
            displayedMonthValue = month.monthValue,
            displayedYear = month.year,
            selectedDate = selectedDate,
            today = today,
            language = lang,
            zoneId = zoneId,
            locationLabel = label,
            gregorianMonthTitle = HijriCalendarEngine.formatGregorianMonthYear(month, lang),
            banglaMonthSpan = BanglaCalendarEngine.formatMonthSpan(month, lang),
            hijriMonthSpan = HijriCalendarEngine.formatMonthSpan(month, settings.hijriOffsetDays, lang),
            cells = cells,
            dailyItems = dailyItems,
            selectedHijriFull = HijriCalendarEngine.formatDateOnly(selectedDate, settings.hijriOffsetDays, lang),
            selectedBanglaFull = BanglaCalendarEngine.format(selectedDate, lang),
            selectedGregorianFull = HijriCalendarEngine.formatGregorian(selectedDate, lang),
            selectedSchedule = schedule
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalendarUiState()
    )

    fun previousMonth() {
        displayedMonthFlow.value = displayedMonthFlow.value.minusMonths(1)
    }

    fun nextMonth() {
        displayedMonthFlow.value = displayedMonthFlow.value.plusMonths(1)
    }

    fun selectMonthYear(year: Int, month: Int) {
        val target = YearMonth.of(year, month.coerceIn(1, 12))
        displayedMonthFlow.value = target
        val currentSelected = selectedDateFlow.value
        val clampedDay = currentSelected.dayOfMonth.coerceAtMost(target.lengthOfMonth())
        selectedDateFlow.value = target.atDay(clampedDay)
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
        val targetMonth = YearMonth.from(date)
        if (displayedMonthFlow.value != targetMonth) {
            displayedMonthFlow.value = targetMonth
        }
    }

    fun jumpToToday() {
        val today = LocalDate.now(defaultZone)
        displayedMonthFlow.value = YearMonth.from(today)
        selectedDateFlow.value = today
    }

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CalendarViewModel(contentRepository, settingsRepository) as T
    }
}
