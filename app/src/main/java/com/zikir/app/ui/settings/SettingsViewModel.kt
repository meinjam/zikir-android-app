package com.zikir.app.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.engine.LocationHelper
import com.zikir.app.data.model.AppLanguage
import com.zikir.app.data.model.District
import com.zikir.app.data.model.HijriTransition
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import com.zikir.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SettingsNotice {
    NONE,
    GPS_UPDATED,
    GPS_UNAVAILABLE,
    GPS_PERMISSION_DENIED,
    NOTIFICATION_PERMISSION_DENIED
}

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val districts: List<District> = emptyList(),
    val notice: SettingsNotice = SettingsNotice.NONE
)

class SettingsViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
    private val onScheduleOrWidgetChanged: () -> Unit = {}
) : ViewModel() {

    private val districtsFlow = flow {
        emit(contentRepository.getDistricts())
    }

    private val noticeFlow = MutableStateFlow(SettingsNotice.NONE)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        districtsFlow,
        noticeFlow
    ) { settings, districts, notice ->
        SettingsUiState(settings = settings, districts = districts, notice = notice)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
    }

    fun setAppLanguage(language: AppLanguage) = viewModelScope.launch {
        settingsRepository.setAppLanguage(language)
        onScheduleOrWidgetChanged()
    }

    fun setShowBanglaPronunciation(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowBanglaPronunciation(show)
    }

    fun setShowEnglishTranslation(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowEnglishTranslation(show)
    }

    fun setShowRepeatCounter(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowRepeatCounter(show)
    }

    fun setTajweedColorEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setTajweedColorEnabled(enabled)
    }

    fun setArabicFontSize(sizeSp: Float) = viewModelScope.launch {
        settingsRepository.setArabicFontSizeSp(sizeSp)
    }

    fun setTranslationFontSize(sizeSp: Float) = viewModelScope.launch {
        settingsRepository.setTranslationFontSizeSp(sizeSp)
    }

    fun selectDistrict(districtId: String) = viewModelScope.launch {
        settingsRepository.selectDistrict(districtId)
        noticeFlow.value = SettingsNotice.NONE
        onScheduleOrWidgetChanged()
    }

    fun refreshGpsLocation(context: Context) = viewModelScope.launch {
        val coords = LocationHelper.getLastKnownCoordinates(context)
        if (coords == null) {
            noticeFlow.value = SettingsNotice.GPS_UNAVAILABLE
            return@launch
        }
        val districts = contentRepository.getDistricts()
        val nearest = LocationHelper.nearestDistrict(coords.first, coords.second, districts)
        settingsRepository.setGpsLocation(coords.first, coords.second, nearest)
        noticeFlow.value = SettingsNotice.GPS_UPDATED
        onScheduleOrWidgetChanged()
    }

    fun setGpsPermissionDenied() {
        noticeFlow.value = SettingsNotice.GPS_PERMISSION_DENIED
    }

    fun setNotificationPermissionDenied() {
        noticeFlow.value = SettingsNotice.NOTIFICATION_PERMISSION_DENIED
    }

    fun setHijriTransition(transition: HijriTransition) = viewModelScope.launch {
        settingsRepository.setHijriTransition(transition)
        onScheduleOrWidgetChanged()
    }

    fun setHijriOffsetDays(offset: Int) = viewModelScope.launch {
        settingsRepository.setHijriOffsetDays(offset)
        onScheduleOrWidgetChanged()
    }

    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setNotificationsEnabled(enabled)
        onScheduleOrWidgetChanged()
    }

    fun togglePrayerNotification(prayer: PrayerName, enabled: Boolean) = viewModelScope.launch {
        settingsRepository.togglePrayerNotification(prayer, enabled)
        onScheduleOrWidgetChanged()
    }

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository,
        private val onScheduleOrWidgetChanged: () -> Unit = {}
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(contentRepository, settingsRepository, onScheduleOrWidgetChanged) as T
    }
}
