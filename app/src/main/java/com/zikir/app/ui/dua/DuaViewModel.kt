package com.zikir.app.ui.dua

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.DuaCategory
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class DuaUiState(
    val categories: List<DuaCategory> = emptyList(),
    val allDuas: List<DuaItem> = emptyList(),
    val duasByCategory: Map<String, List<DuaItem>> = emptyMap(),
    val settings: UserSettings = UserSettings()
) {
    fun duasForCategory(categoryId: String): List<DuaItem> =
        duasByCategory[categoryId] ?: allDuas.filter { categoryId in it.categoryIds }

    fun findDua(categoryId: String?, duaId: String): DuaItem? =
        categoryId?.let { duasByCategory[it]?.firstOrNull { d -> d.id == duaId } }
            ?: allDuas.firstOrNull { it.id == duaId }
}

class DuaViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val datasetFlow = flow {
        emit(contentRepository.getDuas())
    }

    val uiState: StateFlow<DuaUiState> = combine(
        datasetFlow,
        settingsRepository.settings
    ) { dataset, settings ->
        DuaUiState(
            categories = dataset.categories,
            allDuas = dataset.duas,
            duasByCategory = dataset.duasByCategory,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DuaUiState()
    )

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DuaViewModel(contentRepository, settingsRepository) as T
    }
}
