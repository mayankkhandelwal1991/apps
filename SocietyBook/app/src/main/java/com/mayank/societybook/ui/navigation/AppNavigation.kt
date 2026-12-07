package com.mayank.societybook.ui.navigation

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
import com.mayank.societybook.R
import com.mayank.societybook.ui.AccountsViewModel
import com.mayank.societybook.ui.CollectionViewModel
import com.mayank.societybook.ui.ExpensesViewModel
import com.mayank.societybook.ui.FlatEditViewModel
import com.mayank.societybook.ui.FlatViewModel
import com.mayank.societybook.ui.LeviesViewModel
import com.mayank.societybook.ui.RootViewModel
import com.mayank.societybook.ui.SettingsViewModel
import com.mayank.societybook.ui.appViewModel
import com.mayank.societybook.ui.screens.accounts.AccountsScreen
import com.mayank.societybook.ui.screens.collection.CollectionScreen
import com.mayank.societybook.ui.screens.collection.FlatEditScreen
import com.mayank.societybook.ui.screens.collection.FlatScreen
import com.mayank.societybook.ui.screens.collection.LeviesScreen
import com.mayank.societybook.ui.screens.expenses.ExpensesScreen
import com.mayank.societybook.ui.screens.settings.LegalScreen
import com.mayank.societybook.ui.screens.settings.SettingsScreen
import com.mayank.societybook.ui.screens.welcome.WelcomeScreen

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_collection, "🏢", "tab_home"),
    EXPENSES("expenses", R.string.tab_expenses, "🧾", "tab_expenses"),
    ACCOUNTS("accounts", R.string.tab_accounts, "📒", "tab_accounts"),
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

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBar) NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = current == t.route, onClick = { goTab(t) },
                        icon = { Text(t.emoji, style = MaterialTheme.typography.titleMedium) },
                        label = { Text(stringResource(t.label), maxLines = 1) },
                        modifier = Modifier.testTag(t.tag),
                    )
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: CollectionViewModel = appViewModel { CollectionViewModel(it.repository, it.preferences, it.clock) }
                CollectionScreen(vm, pad, onAdd = { nav.navigate("flat_edit?id=0") }, onOpen = { nav.navigate("flat/$it") }, onLevies = { nav.navigate("levies") })
            }
            composable(Tab.EXPENSES.route) {
                val vm: ExpensesViewModel = appViewModel { ExpensesViewModel(it.repository, it.clock) }
                ExpensesScreen(vm, pad)
            }
            composable(Tab.ACCOUNTS.route) {
                val vm: AccountsViewModel = appViewModel { AccountsViewModel(it.repository, it.clock) }
                AccountsScreen(vm, pad, onFlat = { nav.navigate("flat/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("flat/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: FlatViewModel = appViewModel(key = "flat-$id") { FlatViewModel(it.repository, it.clock, id) }
                FlatScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("flat_edit?id=$id") })
            }
            composable("flat_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: FlatEditViewModel = appViewModel(key = "fedit-$id") { FlatEditViewModel(it.repository, it.clock, id) }
                FlatEditScreen(vm) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("flat/$saved")
                }
            }
            composable("levies") {
                val vm: LeviesViewModel = appViewModel { LeviesViewModel(it.repository, it.clock) }
                LeviesScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
