package com.zikir.app.ui.features

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class AsmaulHusnaUiState(
    val names: List<AllahNameItem> = emptyList(),
    val settings: UserSettings = UserSettings()
)

class AsmaulHusnaViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val namesFlow = flow {
        emit(contentRepository.getAsmaulHusna())
    }

    val uiState: StateFlow<AsmaulHusnaUiState> = combine(
        namesFlow,
        settingsRepository.settings
    ) { names, settings ->
        AsmaulHusnaUiState(
            names = names,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AsmaulHusnaUiState()
    )

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AsmaulHusnaViewModel(contentRepository, settingsRepository) as T
    }
}
