package com.zikir.app.ui.dailyamol

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zikir.app.data.model.DailyAmolCatalog
import com.zikir.app.data.model.DailyAmolProgress
import com.zikir.app.data.model.DailyAmolReducer
import com.zikir.app.data.model.DailyAmolStep
import com.zikir.app.data.model.DailyDhikrFormula
import com.zikir.app.data.model.DailyHadithItem
import com.zikir.app.data.model.DailyQuranReflection
import com.zikir.app.data.model.SurahItem
import com.zikir.app.data.model.TasbihData
import com.zikir.app.data.model.UserSettings
import com.zikir.app.data.repository.ContentRepository
import com.zikir.app.data.repository.FeatureRepository
import com.zikir.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class DailyAmolUiState(
    val isLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    val todayIso: String = "",
    val progress: DailyAmolProgress = DailyAmolProgress(),
    val todaySurah: SurahItem? = null,
    val todayReflection: DailyQuranReflection? = null,
    val todayHadith: DailyHadithItem? = null,
    val duroodFormula: DailyDhikrFormula = DailyAmolCatalog.duroodFormula,
    val istighfarFormula: DailyDhikrFormula = DailyAmolCatalog.istighfarFormula,
    val zikirFormula: DailyDhikrFormula = DailyAmolCatalog.zikirFormulas.first(),
    val hapticEnabled: Boolean = true
) {
    val quranTarget: Int
        get() = todaySurah?.ayahs?.size?.coerceAtLeast(1) ?: 1

    val quranCount: Int
        get() = if (progress.quranDone) quranTarget else 0

    val hadithCount: Int
        get() = if (progress.hadithDone) 1 else 0

    val completedCount: Int
        get() = DailyAmolReducer.completedCount(
            progress = progress,
            duroodTarget = duroodFormula.target,
            istighfarTarget = istighfarFormula.target,
            zikirTarget = zikirFormula.target
        )

    val nextIncompleteStep: DailyAmolStep?
        get() = DailyAmolReducer.nextIncompleteStep(
            progress = progress,
            duroodTarget = duroodFormula.target,
            istighfarTarget = istighfarFormula.target,
            zikirTarget = zikirFormula.target
        )

    fun isCompleted(step: DailyAmolStep): Boolean =
        DailyAmolReducer.isStepCompleted(
            progress = progress,
            step = step,
            duroodTarget = duroodFormula.target,
            istighfarTarget = istighfarFormula.target,
            zikirTarget = zikirFormula.target
        )

    fun countFor(step: DailyAmolStep): Int = when (step) {
        DailyAmolStep.QURAN -> quranCount
        DailyAmolStep.HADITH -> hadithCount
        DailyAmolStep.DUROOD -> progress.duroodCount.coerceAtMost(duroodFormula.target)
        DailyAmolStep.ISTIGHFAR -> progress.istighfarCount.coerceAtMost(istighfarFormula.target)
        DailyAmolStep.ZIKIR -> progress.zikirCount.coerceAtMost(zikirFormula.target)
    }

    fun targetFor(step: DailyAmolStep): Int = when (step) {
        DailyAmolStep.QURAN -> quranTarget
        DailyAmolStep.HADITH -> 1
        DailyAmolStep.DUROOD -> duroodFormula.target
        DailyAmolStep.ISTIGHFAR -> istighfarFormula.target
        DailyAmolStep.ZIKIR -> zikirFormula.target
    }

    fun fractionFor(step: DailyAmolStep): Float {
        val target = targetFor(step).coerceAtLeast(1)
        return (countFor(step).toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    fun formulaFor(step: DailyAmolStep): DailyDhikrFormula = when (step) {
        DailyAmolStep.DUROOD -> duroodFormula
        DailyAmolStep.ISTIGHFAR -> istighfarFormula
        else -> zikirFormula
    }
}

class DailyAmolViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
    private val featureRepository: FeatureRepository
) : ViewModel() {

    private val zoneId: ZoneId
        get() = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("Asia/Dhaka") }

    private val contentFlow: Flow<Pair<List<SurahItem>, List<DailyHadithItem>>> = flow {
        val surahs = contentRepository.getSurahs()
        val hadiths = contentRepository.getDailyHadiths()
        emit(surahs to hadiths)
    }

    val uiState: StateFlow<DailyAmolUiState> = combine(
        settingsRepository.settings,
        featureRepository.dailyAmolProgress,
        featureRepository.tasbihData,
        contentFlow
    ) { settings: UserSettings, rawProgress: DailyAmolProgress, tasbihData: TasbihData, content ->
        val (surahs, hadiths) = content
        val today = LocalDate.now(zoneId)
        val todayIso = today.toString()
        val epochDay = today.toEpochDay().toInt()
        val todaySurah = if (surahs.isNotEmpty()) {
            surahs[Math.floorMod(epochDay, surahs.size)]
        } else null
        val todayHadith = if (hadiths.isNotEmpty()) {
            hadiths[Math.floorMod(epochDay, hadiths.size)]
        } else null

        DailyAmolUiState(
            isLoading = false,
            settings = settings,
            todayIso = todayIso,
            progress = DailyAmolReducer.forDate(rawProgress, todayIso),
            todaySurah = todaySurah,
            todayReflection = todaySurah?.let { DailyAmolCatalog.quranReflectionFor(it.id) },
            todayHadith = todayHadith,
            duroodFormula = DailyAmolCatalog.duroodFormula,
            istighfarFormula = DailyAmolCatalog.istighfarFormula,
            zikirFormula = DailyAmolCatalog.zikirForDate(today),
            hapticEnabled = tasbihData.hapticEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DailyAmolUiState()
    )

    fun markQuranDone() {
        val todayIso = LocalDate.now(zoneId).toString()
        viewModelScope.launch {
            featureRepository.updateDailyAmol { DailyAmolReducer.markQuranDone(it, todayIso) }
            featureRepository.markAmolCompleted(todayIso, "amol_quran")
            featureRepository.markAmolCompleted(todayIso, "amol_quran_meaning")
        }
    }

    fun markHadithDone() {
        val todayIso = LocalDate.now(zoneId).toString()
        viewModelScope.launch {
            featureRepository.updateDailyAmol { DailyAmolReducer.markHadithDone(it, todayIso) }
            featureRepository.markAmolCompleted(todayIso, "amol_hadith_ilm")
        }
    }

    fun tapDhikrStep(step: DailyAmolStep, onTargetReached: () -> Unit = {}) {
        val todayIso = LocalDate.now(zoneId).toString()
        val target = uiState.value.targetFor(step)
        viewModelScope.launch {
            var completedNow = false
            featureRepository.updateDailyAmol { current ->
                val (next, justCompleted) = DailyAmolReducer.incrementStep(current, step, target, todayIso)
                completedNow = justCompleted
                next
            }
            if (completedNow) {
                onTargetReached()
                when (step) {
                    DailyAmolStep.DUROOD -> featureRepository.markAmolCompleted(todayIso, "amol_durood")
                    DailyAmolStep.ISTIGHFAR -> featureRepository.markAmolCompleted(todayIso, "amol_istighfar")
                    else -> Unit
                }
            }
        }
    }

    fun resetStep(step: DailyAmolStep) {
        val todayIso = LocalDate.now(zoneId).toString()
        viewModelScope.launch {
            featureRepository.updateDailyAmol { DailyAmolReducer.resetStep(it, step, todayIso) }
        }
    }

    fun resetAllToday() {
        val todayIso = LocalDate.now(zoneId).toString()
        viewModelScope.launch {
            featureRepository.updateDailyAmol { DailyAmolReducer.resetAll(todayIso) }
        }
    }

    class Factory(
        private val contentRepository: ContentRepository,
        private val settingsRepository: SettingsRepository,
        private val featureRepository: FeatureRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DailyAmolViewModel(contentRepository, settingsRepository, featureRepository) as T
    }
}
