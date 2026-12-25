package com.zikir.app.ui.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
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
import com.zikir.app.di.AppContainer
import com.zikir.app.ui.calendar.CalendarScreen
import com.zikir.app.ui.calendar.CalendarViewModel
import com.zikir.app.ui.dua.DuaCategoryDuasScreen
import com.zikir.app.ui.dua.DuaCategoryListScreen
import com.zikir.app.ui.dua.DuaDetailScreen
import com.zikir.app.ui.dua.DuaViewModel
import com.zikir.app.ui.home.HomeScreen
import com.zikir.app.ui.home.HomeViewModel
import com.zikir.app.ui.i18n.LocalAppStrings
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
    const val DUA_DETAIL = "dua/{id}"
    const val SURAH = "surah"
    const val SURAH_DETAIL = "surah/{id}"
    const val SETTINGS = "settings"

    fun duaCategory(id: String) = "dua_category/$id"
    fun duaDetail(id: String) = "dua/$id"
    fun surahDetail(id: String) = "surah/$id"
}

private data class BottomTab(
    val route: String,
    val iconRes: Int
)

private val BOTTOM_TABS = listOf(
    BottomTab(Routes.HOME, R.drawable.ic_home),
    BottomTab(Routes.DUA, R.drawable.ic_dua),
    BottomTab(Routes.SURAH, R.drawable.ic_surah),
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
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.DUA, Routes.SURAH, Routes.SETTINGS)
    val strings = LocalAppStrings.current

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
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    for (tab in BOTTOM_TABS) {
                        val label = when (tab.route) {
                            Routes.HOME -> strings.tabHome
                            Routes.DUA -> strings.tabDua
                            Routes.SURAH -> strings.tabSurah
                            else -> strings.tabSettings
                        }
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navigateTab(tab.route) },
                            icon = {
                                Icon(
                                    painter = painterResource(tab.iconRes),
                                    contentDescription = label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME
        ) {
            composable(Routes.HOME) {
                val state by homeVm.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onOpenDua = { navigateTab(Routes.DUA) },
                    onOpenSurah = { navigateTab(Routes.SURAH) },
                    onOpenLocationSettings = { navigateTab(Routes.SETTINGS) },
                    onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                    onTogglePrayerCompleted = homeVm::togglePrayerCompleted
                )
            }

            composable(Routes.CALENDAR) {
                val state by calendarVm.uiState.collectAsStateWithLifecycle()
                CalendarScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onPreviousMonth = calendarVm::previousMonth,
                    onNextMonth = calendarVm::nextMonth,
                    onSelectDate = calendarVm::selectDate,
                    onJumpToToday = calendarVm::jumpToToday
                )
            }

            composable(Routes.DUA) {
                val state by duaVm.uiState.collectAsStateWithLifecycle()
                DuaCategoryListScreen(
                    state = state,
                    contentPadding = innerPadding,
                    onOpenCategory = { catId -> navController.navigate(Routes.duaCategory(catId)) }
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
                        onOpenDua = { id -> navController.navigate(Routes.duaDetail(id)) }
                    )
                }
            }

            composable(
                route = Routes.DUA_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val duaId = entry.arguments?.getString("id")
                val state by duaVm.uiState.collectAsStateWithLifecycle()
                val dua = state.allDuas.firstOrNull { it.id == duaId }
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
