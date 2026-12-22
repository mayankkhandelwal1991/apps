package com.mayank.doodhhisaab.ui.navigation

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
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.ui.BillsViewModel
import com.mayank.doodhhisaab.ui.RootViewModel
import com.mayank.doodhhisaab.ui.ServiceEditViewModel
import com.mayank.doodhhisaab.ui.ServiceViewModel
import com.mayank.doodhhisaab.ui.SettingsViewModel
import com.mayank.doodhhisaab.ui.TodayViewModel
import com.mayank.doodhhisaab.ui.appViewModel
import com.mayank.doodhhisaab.ui.container
import com.mayank.doodhhisaab.ui.screens.bills.BillsScreen
import com.mayank.doodhhisaab.ui.screens.service.ServiceEditScreen
import com.mayank.doodhhisaab.ui.screens.service.ServiceScreen
import com.mayank.doodhhisaab.ui.screens.settings.LegalScreen
import com.mayank.doodhhisaab.ui.screens.settings.SettingsScreen
import com.mayank.doodhhisaab.ui.screens.today.TodayScreen
import com.mayank.doodhhisaab.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_today, "📅", "tab_home"),
    BILLS("bills", R.string.tab_bills, "🧾", "tab_bills"),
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
    val c = container()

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
                    com.mayank.doodhhisaab.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: TodayViewModel = appViewModel { TodayViewModel(it.repository, it.preferences, it.clock) }
                TodayScreen(vm, pad, onAdd = { nav.navigate("service_edit?id=0") }, onOpen = { nav.navigate("service/$it") })
            }
            composable(Tab.BILLS.route) {
                val vm: BillsViewModel = appViewModel { BillsViewModel(it.repository, it.clock) }
                BillsScreen(vm, pad, onOpen = { nav.navigate("service/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("service/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: ServiceViewModel = appViewModel(key = "svc-$id") { ServiceViewModel(it.repository, it.clock, id) }
                ServiceScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("service_edit?id=$id") })
            }
            composable("service_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: ServiceEditViewModel = appViewModel(key = "sedit-$id") { ServiceEditViewModel(it.repository, it.clock, id) }
                ServiceEditScreen(vm, LocalDate.now(c.clock)) { nav.popBackStack() }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
