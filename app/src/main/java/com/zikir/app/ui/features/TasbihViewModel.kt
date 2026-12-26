package com.zikir.app.ui.features

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.CustomTasbih
import com.zikir.app.data.model.TASBIH_PRESETS
import com.zikir.app.data.model.TasbihData
import com.zikir.app.data.model.TasbihPreset
import com.zikir.app.data.model.TasbihReducer
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.FeatureRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class TasbihUiState(
    val settings: UserSettings = UserSettings(),
    val data: TasbihData = TasbihData(),
    val displayTodayTotal: Int = 0
) {
    val activeCustom: CustomTasbih?
        get() = data.customTasbihs.firstOrNull { it.id == data.selectedPresetId }

    val activePreset: TasbihPreset
        get() = TASBIH_PRESETS.firstOrNull { it.id == data.selectedPresetId } ?: TASBIH_PRESETS.first()

    val activeTitleBn: String
        get() = activeCustom?.title ?: activePreset.titleBn

    val activeTitleEn: String
        get() = activeCustom?.title ?: activePreset.titleEn

    val activeArabic: String
        get() = activeCustom?.ar ?: activePreset.ar
}

class TasbihViewModel(
    settingsRepository: SettingsRepository,
    private val featureRepository: FeatureRepository
) : ViewModel() {

    private val zoneId: ZoneId
        get() = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }

    private fun todayIso(): String = LocalDate.now(zoneId).toString()

    val uiState: StateFlow<TasbihUiState> = combine(
        settingsRepository.settings,
        featureRepository.tasbihData
    ) { settings: UserSettings, data: TasbihData ->
        val today = todayIso()
        val displayToday = if (data.todayDateIso == today) data.todayTotal else 0
        TasbihUiState(
            settings = settings,
            data = data,
            displayTodayTotal = displayToday
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TasbihUiState()
    )

    fun tap(onReachedTarget: () -> Unit = {}) {
        val today = todayIso()
        viewModelScope.launch {
            var completedRound = false
            featureRepository.updateTasbih { current ->
                val (updated, reached) = TasbihReducer.increment(current, today)
                completedRound = reached
                updated
            }
            if (completedRound) {
                onReachedTarget()
            }
        }
    }

    fun selectPreset(preset: TasbihPreset) {
        viewModelScope.launch {
            featureRepository.updateTasbih { TasbihReducer.selectPreset(it, preset) }
        }
    }

    fun selectCustomTasbih(custom: CustomTasbih) {
        viewModelScope.launch {
            featureRepository.updateTasbih { TasbihReducer.selectCustom(it, custom) }
        }
    }

    fun addCustomTasbih(title: String, ar: String, target: Int) {
        viewModelScope.launch {
            featureRepository.addCustomTasbih(title, ar, target)
        }
    }

    fun deleteCustomTasbih(id: String) {
        viewModelScope.launch {
            featureRepository.deleteCustomTasbih(id)
        }
    }

    fun setTarget(target: Int) {
        viewModelScope.launch {
            featureRepository.updateTasbih { TasbihReducer.setTarget(it, target) }
        }
    }

    fun reset() {
        viewModelScope.launch {
            featureRepository.updateTasbih { TasbihReducer.resetCurrent(it) }
        }
    }

    fun toggleHaptic() {
        viewModelScope.launch {
            featureRepository.updateTasbih { it.copy(hapticEnabled = !it.hapticEnabled) }
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val featureRepository: FeatureRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TasbihViewModel(settingsRepository, featureRepository) as T
    }
}
