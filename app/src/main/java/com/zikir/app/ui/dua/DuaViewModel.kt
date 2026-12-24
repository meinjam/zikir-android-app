package com.zikir.app.ui.dua

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.DuaCategory
import com.zikir.app.data.model.DuaItem
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class DuaUiState(
    val categories: List<DuaCategory> = emptyList(),
    val selectedCategoryId: String = "all",
    val duas: List<DuaItem> = emptyList(),
    val allDuas: List<DuaItem> = emptyList(),
    val settings: UserSettings = UserSettings()
)

class DuaViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val datasetFlow = flow {
        emit(contentRepository.getDuas())
    }

    private val selectedCategoryFlow = MutableStateFlow("all")

    val uiState: StateFlow<DuaUiState> = combine(
        datasetFlow,
        selectedCategoryFlow,
        settingsRepository.settings
    ) { dataset, catId, settings ->
        val filtered = if (catId == "all") dataset.duas
        else dataset.duas.filter { catId in it.categoryIds }

        DuaUiState(
            categories = dataset.categories,
            selectedCategoryId = catId,
            duas = filtered,
            allDuas = dataset.duas,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DuaUiState()
    )

    fun selectCategory(id: String) {
        selectedCategoryFlow.value = id
    }

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DuaViewModel(contentRepository, settingsRepository) as T
    }
}
