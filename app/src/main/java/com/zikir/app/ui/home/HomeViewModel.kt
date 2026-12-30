package com.zikir.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.engine.BanglaCalendarEngine
import com.zikir.app.data.engine.DailyPrayerSchedule
import com.zikir.app.data.engine.HeroSlideKind
import com.zikir.app.data.engine.HeroSlideType
import com.zikir.app.data.engine.HijriCalendarEngine
import com.zikir.app.data.engine.PrayerTimeEngine
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.District
import com.zikir.app.data.model.LocationSource
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class HomeHeroSlideUi(
    val id: String,
    val type: HeroSlideType,
    val kind: HeroSlideKind,
    val countdownSeconds: Long,
    val progressFraction: Float
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.BANGLA,
    val locationLabel: String = "ঢাকা",
    val isGpsActive: Boolean = false,
    val heroHijriHeader: String = "",
    val heroSubDateHeader: String = "",
    val todayIso: String = "",
    val banglaDate: String = "",
    val hijriDate: String = "",
    val hijriOffsetDays: Int = -1,
    val gregorianDate: String = "",
    val schedule: DailyPrayerSchedule? = null,
    val heroSlides: List<HomeHeroSlideUi> = emptyList(),
    val countdownSeconds: Long = 0L,
    val waqtProgressFraction: Float = 0f,
    val nextSehriTime: Instant? = null,
    val nextIftarTime: Instant? = null,
    val sehriIftarCountdownSeconds: Long = 0L,
    val isNextFastEventSehri: Boolean = true,
    val completedPrayers: Set<PrayerName> = emptySet(),
    val notificationsEnabled: Boolean = false,
    val enabledNotificationPrayers: Set<PrayerName> = emptySet(),
    val zoneId: ZoneId = ZoneId.of("Asia/Dhaka"),
    val duaCount: Int = 0,
    val surahCount: Int = 0
)

class HomeViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val tickerFlow: Flow<Instant> = flow {
        while (true) {
            emit(Instant.now())
            delay(1_000L)
        }
    }

    private val staticMetaFlow: Flow<Triple<List<District>, Int, Int>> = flow {
        val districts = contentRepository.getDistricts()
        val duasCount = contentRepository.getDuas().listedDuas.size
        val surahsCount = contentRepository.getSurahs().size
        emit(Triple(districts, duasCount, surahsCount))
    }

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settings,
        settingsRepository.prayerTracker,
        staticMetaFlow,
        tickerFlow
    ) { settings: UserSettings, tracker: Pair<String, Set<PrayerName>>, meta, now ->
        val (districts, duaCount, surahCount) = meta
        val zoneId = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }
        val today = LocalDate.now(zoneId)
        val todayIso = today.toString()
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

        val schedule = PrayerTimeEngine.calculate(
            date = today,
            now = now,
            lat = lat,
            lng = lng,
            zoneId = zoneId
        )

        val remaining = Duration.between(now, schedule.nextEventTime).seconds.coerceAtLeast(0L)
        val heroSlides = schedule.activeHeroSlides(now).map { slide ->
            HomeHeroSlideUi(
                id = slide.type.name,
                type = slide.type,
                kind = slide.kind,
                countdownSeconds = Duration.between(now, slide.end).seconds.coerceAtLeast(0L),
                progressFraction = slide.progressFraction(now)
            )
        }
        val nextSehri = schedule.nextSehriEnd(now)
        val nextIftar = schedule.nextIftar(now)
        val isSehriNext = nextSehri.isBefore(nextIftar)
        val targetFast = if (isSehriNext) nextSehri else nextIftar
        val fastCountdown = Duration.between(now, targetFast).seconds.coerceAtLeast(0L)
        val (trackerDate, trackedDone) = tracker
        val completed = if (trackerDate == todayIso) trackedDone else emptySet()

        val heroHijri = HijriCalendarEngine.formatWeekdayAndHijriShort(
            date = today,
            now = now,
            maghrib = schedule.maghrib,
            transition = settings.hijriTransition,
            offsetDays = settings.hijriOffsetDays,
            language = lang
        )
        val heroSub = "${HijriCalendarEngine.formatGregorianShort(today, lang)}, ${BanglaCalendarEngine.formatShort(today, lang)}"

        HomeUiState(
            isLoading = false,
            language = lang,
            locationLabel = label,
            isGpsActive = useGps,
            heroHijriHeader = heroHijri,
            heroSubDateHeader = heroSub,
            todayIso = todayIso,
            banglaDate = BanglaCalendarEngine.format(today, lang),
            hijriDate = HijriCalendarEngine.format(
                date = today,
                now = now,
                maghrib = schedule.maghrib,
                transition = settings.hijriTransition,
                offsetDays = settings.hijriOffsetDays,
                language = lang
            ),
            hijriOffsetDays = settings.hijriOffsetDays,
            gregorianDate = HijriCalendarEngine.formatGregorian(today, lang),
            schedule = schedule,
            heroSlides = heroSlides,
            countdownSeconds = remaining,
            waqtProgressFraction = schedule.progressFraction(now),
            nextSehriTime = nextSehri,
            nextIftarTime = nextIftar,
            sehriIftarCountdownSeconds = fastCountdown,
            isNextFastEventSehri = isSehriNext,
            completedPrayers = completed,
            notificationsEnabled = settings.notificationsEnabled,
            enabledNotificationPrayers = settings.enabledPrayers,
            zoneId = zoneId,
            duaCount = duaCount,
            surahCount = surahCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState()
    )

    fun togglePrayerCompleted(prayer: PrayerName) {
        val dateIso = uiState.value.todayIso
        if (dateIso.isBlank()) return
        viewModelScope.launch {
            settingsRepository.togglePrayerCompleted(dateIso, prayer)
        }
    }

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(contentRepository, settingsRepository) as T
    }
}
