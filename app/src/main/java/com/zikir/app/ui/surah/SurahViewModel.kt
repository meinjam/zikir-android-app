package com.zikir.app.ui.surah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.SurahItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class SurahUiState(
    val surahs: List<SurahItem> = emptyList(),
    val settings: UserSettings = UserSettings()
)

class SurahViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val surahsFlow = flow {
        emit(contentRepository.getSurahs())
    }

    val uiState: StateFlow<SurahUiState> = combine(
        surahsFlow,
        settingsRepository.settings
    ) { surahs, settings ->
        SurahUiState(surahs = surahs, settings = settings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SurahUiState()
    )

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SurahViewModel(contentRepository, settingsRepository) as T
    }
}
