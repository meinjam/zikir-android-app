package com.zikir.app.ui.features

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.ALL_OBLIGATORY_PRAYERS
import com.zikir.app.data.model.AmolStreakCalculator
import com.zikir.app.data.model.AmolTrackerData
import com.zikir.app.data.model.CustomAmol
import com.zikir.app.data.model.DEFAULT_SUNNAH_AMOLS
import com.zikir.app.data.model.PrayerName
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.model.prayerAmolId
import com.zikir.app.data.model.prayerJamaahId
import com.zikir.app.data.model.prayerTakbirUlaId
import com.zikir.app.data.repository.FeatureRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class AmolTrackerUiState(
    val settings: UserSettings = UserSettings(),
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val completedIds: Set<String> = emptySet(),
    val completedBonuses: Set<String> = emptySet(),
    val customAmols: List<CustomAmol> = emptyList(),
    val streakDays: Int = 0,
    val totalCount: Int = ALL_OBLIGATORY_PRAYERS.size + DEFAULT_SUNNAH_AMOLS.size,
    val completedTodayCount: Int = 0
) {
    val isToday: Boolean get() = selectedDate == today
    val completedCount: Int get() = completedIds.size
}

class AmolTrackerViewModel(
    private val settingsRepository: SettingsRepository,
    private val featureRepository: FeatureRepository
) : ViewModel() {

    private val zoneId: ZoneId
        get() = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }

    private val selectedDateFlow = MutableStateFlow(LocalDate.now(zoneId))

    val uiState: StateFlow<AmolTrackerUiState> = combine(
        settingsRepository.settings,
        settingsRepository.prayerTracker,
        featureRepository.amolTrackerData,
        selectedDateFlow
    ) { settings: UserSettings, prayerTracker: Pair<String, Set<PrayerName>>, amolData: AmolTrackerData, selectedDate: LocalDate ->
        val today = LocalDate.now(zoneId)
        val todayIso = today.toString()
        val selectedIso = selectedDate.toString()
        val (trackedDate, trackedPrayers) = prayerTracker
        val liveTodayPrayers = if (trackedDate == todayIso) trackedPrayers else emptySet()

        // Merge Home's live prayer tracker into today's view for seamless bi-directional sync
        val mergedByDate = amolData.completedByDate.toMutableMap()
        val todayNonPrayer = mergedByDate[todayIso].orEmpty().filterNot { it.startsWith("prayer_") }.toSet()
        val todayMerged = todayNonPrayer + liveTodayPrayers.map { prayerAmolId(it) }.toSet()
        if (todayMerged.isEmpty()) {
            mergedByDate.remove(todayIso)
        } else {
            mergedByDate[todayIso] = todayMerged
        }

        val validIds = buildSet {
            ALL_OBLIGATORY_PRAYERS.forEach { add(prayerAmolId(it)) }
            DEFAULT_SUNNAH_AMOLS.forEach { add(it.id) }
            amolData.customAmols.forEach { add(it.id) }
        }

        val completedForSelected = mergedByDate[selectedIso].orEmpty().intersect(validIds)
        val completedForToday = mergedByDate[todayIso].orEmpty().intersect(validIds)
        val bonusesForSelected = amolData.prayerBonusesByDate[selectedIso].orEmpty()
        val streak = AmolStreakCalculator.calculateStreak(mergedByDate, today)

        AmolTrackerUiState(
            settings = settings,
            selectedDate = selectedDate,
            today = today,
            completedIds = completedForSelected,
            completedBonuses = bonusesForSelected,
            customAmols = amolData.customAmols,
            streakDays = streak,
            totalCount = validIds.size,
            completedTodayCount = completedForToday.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AmolTrackerUiState()
    )

    fun selectDate(date: LocalDate) {
        val today = LocalDate.now(zoneId)
        if (!date.isAfter(today)) {
            selectedDateFlow.value = date
        }
    }

    fun togglePrayer(prayer: PrayerName) {
        val current = uiState.value
        val selectedIso = current.selectedDate.toString()
        val isToday = current.selectedDate == current.today
        viewModelScope.launch {
            if (isToday) {
                val nextPrayers = current.completedIds
                    .filter { it.startsWith("prayer_") }
                    .mapNotNull { runCatching { PrayerName.valueOf(it.removePrefix("prayer_")) }.getOrNull() }
                    .toMutableSet()
                if (!nextPrayers.add(prayer)) {
                    nextPrayers.remove(prayer)
                }
                settingsRepository.togglePrayerCompleted(selectedIso, prayer)
                featureRepository.syncPrayerSetForDate(selectedIso, nextPrayers)
            } else {
                featureRepository.toggleAmol(selectedIso, prayerAmolId(prayer))
            }
        }
    }

    fun togglePrayerBonus(prayer: PrayerName, isJamaah: Boolean) {
        val current = uiState.value
        val selectedIso = current.selectedDate.toString()
        val bonusId = if (isJamaah) prayerJamaahId(prayer) else prayerTakbirUlaId(prayer)
        val turningOn = bonusId !in current.completedBonuses
        val prayerDone = prayerAmolId(prayer) in current.completedIds
        viewModelScope.launch {
            featureRepository.togglePrayerBonus(selectedIso, bonusId)
            // Automatically mark parent prayer completed when a bonus tag is checked
            if (turningOn && !prayerDone) {
                togglePrayer(prayer)
            }
        }
    }

    fun toggleAmol(amolId: String) {
        val selectedIso = uiState.value.selectedDate.toString()
        viewModelScope.launch {
            featureRepository.toggleAmol(selectedIso, amolId)
        }
    }

    fun addCustomAmol(title: String) {
        viewModelScope.launch {
            featureRepository.addCustomAmol(title)
        }
    }

    fun deleteCustomAmol(id: String) {
        viewModelScope.launch {
            featureRepository.deleteCustomAmol(id)
        }
    }

    fun previousDay() {
        selectedDateFlow.value = selectedDateFlow.value.minusDays(1)
    }

    fun nextDay() {
        val today = LocalDate.now(zoneId)
        if (selectedDateFlow.value.isBefore(today)) {
            selectedDateFlow.value = selectedDateFlow.value.plusDays(1)
        }
    }

    fun jumpToToday() {
        selectedDateFlow.value = LocalDate.now(zoneId)
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val featureRepository: FeatureRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AmolTrackerViewModel(settingsRepository, featureRepository) as T
    }
}
