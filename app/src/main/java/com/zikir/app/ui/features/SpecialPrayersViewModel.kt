package com.zikir.app.ui.features

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.DuaDataset
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.SpecialPrayerItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class SpecialPrayersUiState(
    val prayers: List<SpecialPrayerItem> = emptyList(),
    val duaDataset: DuaDataset = DuaDataset(1, emptyList(), emptyList()),
    val settings: UserSettings = UserSettings()
) {
    fun resolvedDuasFor(prayer: SpecialPrayerItem): List<Pair<String, DuaItem>> {
        val byId = duaDataset.duas.associateBy { it.id }
        return prayer.duaRefs.mapNotNull { duaId ->
            val dua = byId[duaId] ?: return@mapNotNull null
            val categoryId = dua.categoryIds.firstOrNull()?.takeIf { it.isNotBlank() } ?: "_special_prayer"
            categoryId to dua
        }
    }
}

class SpecialPrayersViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val dataFlow = flow {
        val prayers = contentRepository.getSpecialPrayers()
        val duas = contentRepository.getDuas()
        emit(prayers to duas)
    }

    val uiState: StateFlow<SpecialPrayersUiState> = combine(
        dataFlow,
        settingsRepository.settings
    ) { (prayers, duas), settings ->
        SpecialPrayersUiState(
            prayers = prayers,
            duaDataset = duas,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SpecialPrayersUiState()
    )

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SpecialPrayersViewModel(contentRepository, settingsRepository) as T
    }
}
