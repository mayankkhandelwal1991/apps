package com.mayank.tiffinbook.ui.navigation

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
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.ui.DuesViewModel
import com.mayank.tiffinbook.ui.RootViewModel
import com.mayank.tiffinbook.ui.CustomerEditViewModel
import com.mayank.tiffinbook.ui.CustomerViewModel
import com.mayank.tiffinbook.ui.SettingsViewModel
import com.mayank.tiffinbook.ui.KitchenViewModel
import com.mayank.tiffinbook.ui.appViewModel
import com.mayank.tiffinbook.ui.container
import com.mayank.tiffinbook.ui.screens.dues.DuesScreen
import com.mayank.tiffinbook.ui.screens.customer.CustomerEditScreen
import com.mayank.tiffinbook.ui.screens.customer.CustomerScreen
import com.mayank.tiffinbook.ui.screens.settings.LegalScreen
import com.mayank.tiffinbook.ui.screens.settings.SettingsScreen
import com.mayank.tiffinbook.ui.screens.kitchen.KitchenScreen
import com.mayank.tiffinbook.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_kitchen, "🍱", "tab_home"),
    DUES("dues", R.string.tab_dues, "💰", "tab_dues"),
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
                    com.mayank.tiffinbook.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: KitchenViewModel = appViewModel { KitchenViewModel(it.repository, it.preferences, it.clock) }
                KitchenScreen(vm, pad, onAdd = { nav.navigate("customer_edit?id=0") }, onOpen = { nav.navigate("customer/$it") })
            }
            composable(Tab.DUES.route) {
                val vm: DuesViewModel = appViewModel { DuesViewModel(it.repository, it.clock) }
                DuesScreen(vm, pad, onOpen = { nav.navigate("customer/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("customer/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: CustomerViewModel = appViewModel(key = "cust-$id") { CustomerViewModel(it.repository, it.clock, id) }
                CustomerScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("customer_edit?id=$id") })
            }
            composable("customer_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: CustomerEditViewModel = appViewModel(key = "cedit-$id") { CustomerEditViewModel(it.repository, it.clock, id) }
                CustomerEditScreen(vm, LocalDate.now(c.clock)) { nav.popBackStack() }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
