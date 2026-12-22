package com.mayank.shaadiplanner.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.ui.BudgetViewModel
import com.mayank.shaadiplanner.ui.GuestsViewModel
import com.mayank.shaadiplanner.ui.HomeViewModel
import com.mayank.shaadiplanner.ui.RootViewModel
import com.mayank.shaadiplanner.ui.SettingsViewModel
import com.mayank.shaadiplanner.ui.TasksViewModel
import com.mayank.shaadiplanner.ui.VendorViewModel
import com.mayank.shaadiplanner.ui.appViewModel
import com.mayank.shaadiplanner.ui.screens.budget.BudgetScreen
import com.mayank.shaadiplanner.ui.screens.budget.VendorScreen
import com.mayank.shaadiplanner.ui.screens.guests.GuestsScreen
import com.mayank.shaadiplanner.ui.screens.home.HomeScreen
import com.mayank.shaadiplanner.ui.screens.settings.LegalScreen
import com.mayank.shaadiplanner.ui.screens.settings.SettingsScreen
import com.mayank.shaadiplanner.ui.screens.tasks.TasksScreen
import com.mayank.shaadiplanner.ui.screens.welcome.WelcomeScreen

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_home, "💍", "tab_home"),
    GUESTS("guests", R.string.tab_guests, "👪", "tab_guests"),
    BUDGET("budget", R.string.tab_budget, "💰", "tab_budget"),
    TASKS("tasks", R.string.tab_tasks, "📝", "tab_tasks"),
    SETTINGS("settings", R.string.tab_settings, "⚙️", "tab_settings"),
}

@Composable
fun AppRoot() {
    val root: RootViewModel = appViewModel { RootViewModel(it.preferences) }
    val prefs by root.prefsState.collectAsStateWithLifecycle()
    val p = prefs ?: return Box(Modifier.fillMaxSize())
    if (!p.onboarded) WelcomeScreen(onStart = root::finishOnboarding) else MainNav()
}

@Composable
private fun MainNav() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val showBar = Tab.entries.any { it.route == current }

    fun goTab(t: Tab) = nav.navigate(t.route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    // Coming back to a tab from an add/edit screen is a natural break for a full-screen ad.
    com.mayank.appkit.KitNavWatcher(current, showBar)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBar) androidx.compose.foundation.layout.Column {
                com.mayank.appkit.KitBanner()
                com.mayank.appkit.KitNavBar(
                    com.mayank.shaadiplanner.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: HomeViewModel = appViewModel { HomeViewModel(it.repository, it.preferences, it.clock) }
                HomeScreen(vm, pad, onGuests = { goTab(Tab.GUESTS) }, onBudget = { goTab(Tab.BUDGET) }, onTasks = { goTab(Tab.TASKS) }, onVendor = { nav.navigate("vendor/$it") })
            }
            composable(Tab.GUESTS.route) {
                val vm: GuestsViewModel = appViewModel { GuestsViewModel(it.repository) }
                GuestsScreen(vm, pad)
            }
            composable(Tab.BUDGET.route) {
                val vm: BudgetViewModel = appViewModel { BudgetViewModel(it.repository, it.clock) }
                BudgetScreen(vm, pad, onVendor = { nav.navigate("vendor/$it") })
            }
            composable(Tab.TASKS.route) {
                val vm: TasksViewModel = appViewModel { TasksViewModel(it.repository, it.clock) }
                TasksScreen(vm, pad)
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("vendor/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: VendorViewModel = appViewModel(key = "vendor-$id") { VendorViewModel(it.repository, it.clock, id) }
                VendorScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
