package com.zikir.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zikir.app.R
import com.zikir.app.data.model.DailyAmolStep
import com.zikir.app.di.AppContainer
import com.zikir.app.ui.calendar.CalendarScreen
import com.zikir.app.ui.calendar.CalendarViewModel
import com.zikir.app.ui.dailyamol.DailyAmolFlowScreen
import com.zikir.app.ui.dailyamol.DailyAmolOverviewScreen
import com.zikir.app.ui.dailyamol.DailyAmolViewModel
import com.zikir.app.ui.dua.DuaCategoryDuasScreen
import com.zikir.app.ui.dua.DuaCategoryListScreen
import com.zikir.app.ui.dua.DuaDetailScreen
import com.zikir.app.ui.dua.DuaViewModel
import com.zikir.app.ui.features.AmolTrackerScreen
import com.zikir.app.ui.features.AmolTrackerViewModel
import com.zikir.app.ui.features.AsmaulHusnaScreen
import com.zikir.app.ui.features.AsmaulHusnaViewModel
import com.zikir.app.ui.features.FeaturesScreen
import com.zikir.app.ui.features.IslamicMonthsScreen
import com.zikir.app.ui.features.IslamicMonthsViewModel
import com.zikir.app.ui.features.SpecialPrayerDetailScreen
import com.zikir.app.ui.features.SpecialPrayersScreen
import com.zikir.app.ui.features.SpecialPrayersViewModel
import com.zikir.app.ui.features.TasbihScreen
import com.zikir.app.ui.features.TasbihViewModel
import com.zikir.app.ui.home.HomeScreen
import com.zikir.app.ui.home.HomeViewModel
import com.zikir.app.ui.i18n.LocalAppStrings
import com.zikir.app.ui.search.GlobalSearchScreen
import com.zikir.app.ui.search.GlobalSearchViewModel
import com.zikir.app.ui.settings.SettingsScreen
import com.zikir.app.ui.settings.SettingsViewModel
import com.zikir.app.ui.surah.SurahDetailScreen
import com.zikir.app.ui.surah.SurahListScreen
import com.zikir.app.ui.surah.SurahViewModel

object Routes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val DUA = "dua"
    const val DUA_CATEGORY = "dua_category/{categoryId}"
    const val DUA_DETAIL = "dua/{categoryId}/{id}"
    const val SURAH = "surah"
    const val SURAH_DETAIL = "surah/{id}"
    const val FEATURES = "features"
    const val AMOL_TRACKER = "amol_tracker"
    const val TASBIH = "tasbih"
    const val ASMAUL_HUSNA = "asmaul_husna"
    const val ISLAMIC_MONTHS = "islamic_months"
    const val SPECIAL_PRAYERS = "special_prayers"
    const val SPECIAL_PRAYER_DETAIL = "special_prayer/{id}"
    const val DAILY_AMOL_FLOW = "daily_amol/{step}"
    const val DAILY_AMOL_OVERVIEW = "daily_amol_overview"
    const val SEARCH = "search"
    const val SETTINGS = "settings"

    fun duaCategory(id: String) = "dua_category/$id"
    fun duaDetail(categoryId: String, id: String) = "dua/$categoryId/$id"
    fun surahDetail(id: String) = "surah/$id"
    fun specialPrayerDetail(id: String) = "special_prayer/$id"
    fun dailyAmolFlow(step: DailyAmolStep) = "daily_amol/${step.name}"
}

private data class BottomTab(
    val route: String,
    val iconRes: Int
)

private val BOTTOM_TABS = listOf(
    BottomTab(Routes.HOME, R.drawable.ic_home),
    BottomTab(Routes.DUA, R.drawable.ic_dua),
    BottomTab(Routes.SURAH, R.drawable.ic_surah),
    BottomTab(Routes.FEATURES, R.drawable.ic_features),
    BottomTab(Routes.SETTINGS, R.drawable.ic_settings)
)

@Composable
fun ZikirNavHost(
    container: AppContainer,
    onScheduleOrWidgetChanged: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(
        Routes.HOME,
        Routes.DUA,
        Routes.SURAH,
        Routes.FEATURES,
        Routes.SETTINGS
    )

    val homeVm: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val calendarVm: CalendarViewModel = viewModel(
        factory = CalendarViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val duaVm: DuaViewModel = viewModel(
        factory = DuaViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val surahVm: SurahViewModel = viewModel(
        factory = SurahViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val amolTrackerVm: AmolTrackerViewModel = viewModel(
        factory = AmolTrackerViewModel.Factory(container.settingsRepository, container.featureRepository)
    )
    val tasbihVm: TasbihViewModel = viewModel(
        factory = TasbihViewModel.Factory(container.settingsRepository, container.featureRepository)
    )
    val asmaulHusnaVm: AsmaulHusnaViewModel = viewModel(
        factory = AsmaulHusnaViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val islamicMonthsVm: IslamicMonthsViewModel = viewModel(
        factory = IslamicMonthsViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val specialPrayersVm: SpecialPrayersViewModel = viewModel(
        factory = SpecialPrayersViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val dailyAmolVm: DailyAmolViewModel = viewModel(
        factory = DailyAmolViewModel.Factory(
            container.contentRepository,
            container.settingsRepository,
            container.featureRepository
        )
    )
    val searchVm: GlobalSearchViewModel = viewModel(
        factory = GlobalSearchViewModel.Factory(container.contentRepository, container.settingsRepository)
    )
    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            container.contentRepository,
            container.settingsRepository,
            onScheduleOrWidgetChanged
        )
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                FloatingBottomBar(
                    tabs = BOTTOM_TABS,
                    currentRoute = currentRoute,
                    onSelectTab = navigateTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME
        ) {
            composable(Routes.HOME) {
                val state by homeVm.uiState.collectAsStateWithLifecycle()
                val dailyAmolState by dailyAmolVm.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    dailyAmolState = dailyAmolState,
                    contentPadding = innerPadding,
                    onOpenDua = { navigateTab(Routes.DUA) },
                    onOpenSurah = { navigateTab(Routes.SURAH) },
                    onOpenLocationSettings = { navigateTab(Routes.SETTINGS) },
                    onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                    onOpenSearch = { navController.navigate(Routes.SEARCH) },
                    onTogglePrayerCompleted = homeVm::togglePrayerCompleted,
                    onOpenDailyAmolStep = { step -> navController.navigate(Routes.dailyAmolFlow(step)) },
                    onOpenDailyAmolOverview = { navController.navigate(Routes.DAILY_AMOL_OVERVIEW) },
                    onResetDailyAmolToday = dailyAmolVm::resetAllToday
                )
            }

            composable(
                route = Routes.DAILY_AMOL_FLOW,
                arguments = listOf(navArgument("step") { type = NavType.StringType })
            ) { entry ->
                val stepArg = entry.arguments?.getString("step")
                val initialStep = runCatching { DailyAmolStep.valueOf(stepArg.orEmpty()) }
                    .getOrDefault(DailyAmolStep.QURAN)
                val dailyAmolState by dailyAmolVm.uiState.collectAsStateWithLifecycle()
                DailyAmolFlowScreen(
                    state = dailyAmolState,
                    initialStep = initialStep,
                    onBack = { navController.popBackStack() },
                    onOpenOverview = {
                        navController.navigate(Routes.DAILY_AMOL_OVERVIEW) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSurah = { surahId -> navController.navigate(Routes.surahDetail(surahId)) },
                    onMarkQuranDone = dailyAmolVm::markQuranDone,
                    onMarkHadithDone = dailyAmolVm::markHadithDone,
                    onTapDhikr = { step, onReached -> dailyAmolVm.tapDhikrStep(step, onReached) },
                    onResetStep = dailyAmolVm::resetStep,
                    onResetAllToday = dailyAmolVm::resetAllToday
                )
            }

            composable(Routes.DAILY_AMOL_OVERVIEW) {
                val dailyAmolState by dailyAmolVm.uiState.collectAsStateWithLifecycle()
                DailyAmolOverviewScreen(
                    state = dailyAmolState,
                    onBack = { navController.popBackStack() },
                    onOpenStep = { step ->
                        navController.navigate(Routes.dailyAmolFlow(step)) {
                            popUpTo(Routes.DAILY_AMOL_OVERVIEW) { inclusive = true }
                        }
                    },
                    onOpenAmolTracker = { navController.navigate(Routes.AMOL_TRACKER) }
                )
            }

            composable(Routes.CALENDAR) {
                val state by calendarVm.uiState.collectAsStateWithLifecycle()
                CalendarScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onPreviousMonth = calendarVm::previousMonth,
                    onNextMonth = calendarVm::nextMonth,
                    onSelectMonthYear = calendarVm::selectMonthYear,
                    onSelectDate = calendarVm::selectDate,
                    onJumpToToday = calendarVm::jumpToToday
                )
            }

            composable(Routes.DUA) {
                val state by duaVm.uiState.collectAsStateWithLifecycle()
                DuaCategoryListScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onOpenCategory = { catId -> navController.navigate(Routes.duaCategory(catId)) },
                    onOpenDua = { catId, duaId -> navController.navigate(Routes.duaDetail(catId, duaId)) }
                )
            }

            composable(
                route = Routes.DUA_CATEGORY,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { entry ->
                val catId = entry.arguments?.getString("categoryId")
                val state by duaVm.uiState.collectAsStateWithLifecycle()
                val category = state.categories.firstOrNull { it.id == catId }
                if (category != null) {
                    DuaCategoryDuasScreen(
                        category = category,
                        duas = state.duasForCategory(category.id),
                        settings = state.settings,
                        onBack = { navController.popBackStack() },
                        onOpenDua = { id -> navController.navigate(Routes.duaDetail(category.id, id)) }
                    )
                }
            }

            composable(
                route = Routes.DUA_DETAIL,
                arguments = listOf(
                    navArgument("categoryId") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType }
                )
            ) { entry ->
                val categoryId = entry.arguments?.getString("categoryId")
                val duaId = entry.arguments?.getString("id")
                val state by duaVm.uiState.collectAsStateWithLifecycle()
                val dua = duaId?.let { state.findDua(categoryId, it) }
                if (dua != null) {
                    DuaDetailScreen(
                        dua = dua,
                        settings = state.settings,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.SURAH) {
                val state by surahVm.uiState.collectAsStateWithLifecycle()
                SurahListScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onOpenSurah = { id -> navController.navigate(Routes.surahDetail(id)) }
                )
            }

            composable(
                route = Routes.SURAH_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val surahId = entry.arguments?.getString("id")
                val state by surahVm.uiState.collectAsStateWithLifecycle()
                val index = state.surahs.indexOfFirst { it.id == surahId }
                if (index >= 0) {
                    SurahDetailScreen(
                        surah = state.surahs[index],
                        settings = state.settings,
                        hasPrevious = index > 0,
                        hasNext = index < state.surahs.lastIndex,
                        onBack = { navController.popBackStack() },
                        onPrevious = {
                            navController.navigate(Routes.surahDetail(state.surahs[index - 1].id)) {
                                popUpTo(Routes.SURAH_DETAIL) { inclusive = true }
                            }
                        },
                        onNext = {
                            navController.navigate(Routes.surahDetail(state.surahs[index + 1].id)) {
                                popUpTo(Routes.SURAH_DETAIL) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(Routes.FEATURES) {
                val amolState by amolTrackerVm.uiState.collectAsStateWithLifecycle()
                val tasbihState by tasbihVm.uiState.collectAsStateWithLifecycle()
                val monthsState by islamicMonthsVm.uiState.collectAsStateWithLifecycle()
                val specialPrayersState by specialPrayersVm.uiState.collectAsStateWithLifecycle()
                val districts by produceState(initialValue = emptyList<com.zikir.app.data.model.District>()) {
                    value = container.contentRepository.getDistricts()
                }
                val selectedDistrict = districts.firstOrNull {
                    it.id == amolState.settings.selectedDistrictId
                } ?: districts.firstOrNull { it.id == "dhaka" }
                FeaturesScreen(
                    settings = amolState.settings,
                    amolCompletedToday = amolState.completedTodayCount,
                    amolTotalToday = amolState.totalCount,
                    tasbihTotalToday = tasbihState.displayTodayTotal,
                    activeHijriMonthLabel = monthsState.activeHijriMonthLabel,
                    specialPrayersCount = specialPrayersState.prayers.size,
                    fallbackDistrictCoords = selectedDistrict?.let { it.lat to it.lng },
                    contentPadding = innerPadding,
                    onOpenAmolTracker = { navController.navigate(Routes.AMOL_TRACKER) },
                    onOpenTasbih = { navController.navigate(Routes.TASBIH) },
                    onOpenAsmaulHusna = { navController.navigate(Routes.ASMAUL_HUSNA) },
                    onOpenIslamicMonths = { navController.navigate(Routes.ISLAMIC_MONTHS) },
                    onOpenSpecialPrayers = { navController.navigate(Routes.SPECIAL_PRAYERS) }
                )
            }

            composable(Routes.AMOL_TRACKER) {
                val state by amolTrackerVm.uiState.collectAsStateWithLifecycle()
                AmolTrackerScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onSelectDate = amolTrackerVm::selectDate,
                    onJumpToToday = amolTrackerVm::jumpToToday,
                    onTogglePrayer = amolTrackerVm::togglePrayer,
                    onTogglePrayerBonus = amolTrackerVm::togglePrayerBonus,
                    onToggleAmol = amolTrackerVm::toggleAmol,
                    onAddCustomAmol = amolTrackerVm::addCustomAmol,
                    onDeleteCustomAmol = amolTrackerVm::deleteCustomAmol
                )
            }

            composable(Routes.TASBIH) {
                val state by tasbihVm.uiState.collectAsStateWithLifecycle()
                TasbihScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onTap = { onReached -> tasbihVm.tap(onReached) },
                    onSelectPreset = tasbihVm::selectPreset,
                    onSelectCustom = tasbihVm::selectCustomTasbih,
                    onAddCustom = tasbihVm::addCustomTasbih,
                    onDeleteCustom = tasbihVm::deleteCustomTasbih,
                    onSetTarget = tasbihVm::setTarget,
                    onReset = tasbihVm::reset,
                    onToggleHaptic = tasbihVm::toggleHaptic
                )
            }

            composable(Routes.ASMAUL_HUSNA) {
                val state by asmaulHusnaVm.uiState.collectAsStateWithLifecycle()
                AsmaulHusnaScreen(
                    state = state,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ISLAMIC_MONTHS) {
                val state by islamicMonthsVm.uiState.collectAsStateWithLifecycle()
                IslamicMonthsScreen(
                    state = state,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SPECIAL_PRAYERS) {
                val state by specialPrayersVm.uiState.collectAsStateWithLifecycle()
                SpecialPrayersScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenPrayer = { id -> navController.navigate(Routes.specialPrayerDetail(id)) }
                )
            }

            composable(
                route = Routes.SPECIAL_PRAYER_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val prayerId = entry.arguments?.getString("id")
                val state by specialPrayersVm.uiState.collectAsStateWithLifecycle()
                val index = state.prayers.indexOfFirst { it.id == prayerId }
                if (index >= 0) {
                    val prayer = state.prayers[index]
                    SpecialPrayerDetailScreen(
                        prayer = prayer,
                        resolvedDuas = state.resolvedDuasFor(prayer),
                        settings = state.settings,
                        hasPrevious = index > 0,
                        hasNext = index < state.prayers.lastIndex,
                        onBack = { navController.popBackStack() },
                        onPrevious = {
                            navController.navigate(Routes.specialPrayerDetail(state.prayers[index - 1].id)) {
                                popUpTo(Routes.SPECIAL_PRAYER_DETAIL) { inclusive = true }
                            }
                        },
                        onNext = {
                            navController.navigate(Routes.specialPrayerDetail(state.prayers[index + 1].id)) {
                                popUpTo(Routes.SPECIAL_PRAYER_DETAIL) { inclusive = true }
                            }
                        },
                        onOpenDua = { catId, duaId -> navController.navigate(Routes.duaDetail(catId, duaId)) }
                    )
                }
            }

            composable(Routes.SEARCH) {
                val state by searchVm.uiState.collectAsStateWithLifecycle()
                GlobalSearchScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenDua = { catId, duaId -> navController.navigate(Routes.duaDetail(catId, duaId)) },
                    onOpenSurah = { id -> navController.navigate(Routes.surahDetail(id)) },
                    onOpenSpecialPrayer = { id -> navController.navigate(Routes.specialPrayerDetail(id)) }
                )
            }

            composable(Routes.SETTINGS) {
                val state by settingsVm.uiState.collectAsStateWithLifecycle()
                SettingsScreen(
                    state = state,
                    viewModel = settingsVm,
                    contentPadding = innerPadding
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    tabs: List<BottomTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit
) {
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (tab in tabs) {
                    val label = when (tab.route) {
                        Routes.HOME -> strings.tabHome
                        Routes.DUA -> strings.tabDua
                        Routes.SURAH -> strings.tabSurah
                        Routes.FEATURES -> strings.tabFeatures
                        else -> strings.tabSettings
                    }
                    val isSelected = currentRoute == tab.route
                    val itemColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "nav_item_color"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .semantics { selected = isSelected }
                            .clickable(role = Role.Tab) { onSelectTab(tab.route) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(tab.iconRes),
                            contentDescription = label,
                            tint = itemColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp
                            ),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = itemColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
