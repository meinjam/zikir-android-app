package com.zikir.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.AllahNameItem
import com.zikir.app.data.model.DuaDataset
import com.zikir.app.data.model.SpecialPrayerItem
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
    val specialPrayers: List<SpecialPrayerItem> = emptyList(),
    val settings: UserSettings = UserSettings()
)

private data class GlobalSearchBundle(
    val duas: DuaDataset,
    val surahs: List<SurahItem>,
    val names: List<AllahNameItem>,
    val specialPrayers: List<SpecialPrayerItem>
)

class GlobalSearchViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val contentFlow = flow {
        val duas = contentRepository.getDuas()
        val surahs = contentRepository.getSurahs()
        val names = contentRepository.getAsmaulHusna()
        val specialPrayers = contentRepository.getSpecialPrayers()
        emit(GlobalSearchBundle(duas, surahs, names, specialPrayers))
    }

    val uiState: StateFlow<GlobalSearchUiState> = combine(
        contentFlow,
        settingsRepository.settings
    ) { bundle, settings ->
        GlobalSearchUiState(
            duaDataset = bundle.duas,
            surahs = bundle.surahs,
            allahNames = bundle.names,
            specialPrayers = bundle.specialPrayers,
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
