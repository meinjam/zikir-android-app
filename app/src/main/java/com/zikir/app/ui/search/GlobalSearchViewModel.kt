package com.zikir.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.DuaDataset
import com.zikir.app.data.model.SurahItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class GlobalSearchUiState(
    val duaDataset: DuaDataset = DuaDataset(1, emptyList(), emptyList()),
    val surahs: List<SurahItem> = emptyList(),
    val allahNames: List<AllahNameItem> = emptyList(),
    val settings: UserSettings = UserSettings()
)

class GlobalSearchViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val contentFlow = flow {
        val duas = contentRepository.getDuas()
        val surahs = contentRepository.getSurahs()
        val names = contentRepository.getAsmaulHusna()
        emit(Triple(duas, surahs, names))
    }

    val uiState: StateFlow<GlobalSearchUiState> = combine(
        contentFlow,
        settingsRepository.settings
    ) { (duas, surahs, names), settings ->
        GlobalSearchUiState(
            duaDataset = duas,
            surahs = surahs,
            allahNames = names,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = GlobalSearchUiState()
    )

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GlobalSearchViewModel(contentRepository, settingsRepository) as T
    }
}
