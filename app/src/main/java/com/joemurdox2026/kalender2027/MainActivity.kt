package com.joemurdox2026.kalender2027

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.joemurdox2026.kalender2027.ui.MainViewModel
import com.joemurdox2026.kalender2027.ui.components.HolidayHistoryBottomSheet
import com.joemurdox2026.kalender2027.ui.navigation.BottomNavTab
import com.joemurdox2026.kalender2027.ui.screens.calendar.CalendarScreen
import com.joemurdox2026.kalender2027.ui.screens.info.InfoCurrencyScreen
import com.joemurdox2026.kalender2027.ui.screens.jakarta.JakartaEventScreen
import com.joemurdox2026.kalender2027.ui.screens.tech.TechSecurityScreen
import com.joemurdox2026.kalender2027.ui.theme.GoldPrimary
import com.joemurdox2026.kalender2027.ui.theme.Kalender2027Theme
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B1F3A")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B1F3A"))
        )

        val app = application as KalenderApplication

        setContent {
            Kalender2027Theme {
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(
                        holidayRepository = app.holidayRepository,
                        noteRepository = app.noteRepository,
                        currencyRepository = app.currencyRepository,
                        jakartaEventRepository = app.jakartaEventRepository,
                        techSecurityRepository = app.techSecurityRepository
                    )
                )
                Kalender2027App(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun Kalender2027App(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val holidays by viewModel.holidays.collectAsStateWithLifecycle()
    val notesByDate by viewModel.notesByDate.collectAsStateWithLifecycle()
    val policyMetadata by viewModel.policyMetadata.collectAsStateWithLifecycle()
    val isSyncingPolicy by viewModel.isSyncingPolicy.collectAsStateWithLifecycle()
    val policySyncMessage by viewModel.policySyncMessage.collectAsStateWithLifecycle()
    val selectedDateForSheet by viewModel.selectedDateForSheet.collectAsStateWithLifecycle()

    val exchangeRate by viewModel.cachedExchangeRate.collectAsStateWithLifecycle()
    val isRefreshingRate by viewModel.isRefreshingRate.collectAsStateWithLifecycle()
    val currencyHistory by viewModel.currencyHistory.collectAsStateWithLifecycle()
    val isLoadingHistory by viewModel.isLoadingHistory.collectAsStateWithLifecycle()

    val jakartaState by viewModel.jakartaEventsState.collectAsStateWithLifecycle()
    val jakartaFilter by viewModel.jakartaFilter.collectAsStateWithLifecycle()

    val techState by viewModel.techState.collectAsStateWithLifecycle()
    val techFilter by viewModel.techFilter.collectAsStateWithLifecycle()

    val navigateToTab: (BottomNavTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NavyPrimary,
        bottomBar = {
            NavigationBar(
                containerColor = NavyPrimary,
                contentColor = Color.White
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyPrimary,
                            selectedTextColor = GoldPrimary,
                            indicatorColor = GoldPrimary,
                            unselectedIconColor = Color.White.copy(alpha = 0.65f),
                            unselectedTextColor = Color.White.copy(alpha = 0.65f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = BottomNavTab.KALENDER.route
            ) {
                composable(BottomNavTab.KALENDER.route) {
                    CalendarScreen(
                        selectedMonth = selectedMonth,
                        holidays = holidays,
                        notesByDate = notesByDate,
                        policyMetadata = policyMetadata,
                        isSyncingPolicy = isSyncingPolicy,
                        policySyncMessage = policySyncMessage,
                        onSelectMonth = viewModel::selectMonth,
                        onPreviousMonth = viewModel::previousMonth,
                        onNextMonth = viewModel::nextMonth,
                        onDateClick = viewModel::openDateSheet,
                        onHolidayClick = viewModel::openHolidaySheet,
                        onCheckPolicyUpdate = viewModel::checkSkbPolicyUpdate,
                        onOpenJakartaEvents = { navigateToTab(BottomNavTab.JAKARTA) }
                    )
                }

                composable(BottomNavTab.JAKARTA.route) {
                    JakartaEventScreen(
                        selectedMonth = selectedMonth,
                        state = jakartaState,
                        selectedFilter = jakartaFilter,
                        onFilterSelected = viewModel::setJakartaFilter,
                        onRefresh = { viewModel.refreshJakartaEvents(selectedMonth) }
                    )
                }

                composable(BottomNavTab.TECH.route) {
                    TechSecurityScreen(
                        selectedMonth = selectedMonth,
                        state = techState,
                        selectedFilter = techFilter,
                        onFilterSelected = viewModel::setTechFilter,
                        onRefresh = { viewModel.refreshTechSecurity(selectedMonth) }
                    )
                }

                composable(BottomNavTab.KURS.route) {
                    InfoCurrencyScreen(
                        selectedMonth = selectedMonth,
                        exchangeRate = exchangeRate,
                        isRefreshingRate = isRefreshingRate,
                        currencyHistory = currencyHistory,
                        isLoadingHistory = isLoadingHistory,
                        onRefreshRate = viewModel::refreshExchangeRate
                    )
                }
            }
        }
    }

    selectedDateForSheet?.let { selection ->
        HolidayHistoryBottomSheet(
            date = selection.date,
            holiday = selection.holiday,
            existingNote = notesByDate[selection.date].orEmpty(),
            onSaveNote = { content -> viewModel.saveManualNote(selection.date, content) },
            onDeleteNote = { viewModel.deleteManualNote(selection.date) },
            onDismiss = viewModel::dismissDateSheet
        )
    }
}
