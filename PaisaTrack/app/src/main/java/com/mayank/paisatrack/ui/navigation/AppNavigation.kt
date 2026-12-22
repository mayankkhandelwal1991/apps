package com.mayank.paisatrack.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mayank.paisatrack.PaisaApp
import com.mayank.paisatrack.R
import com.mayank.paisatrack.di.AppContainer
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.ui.BudgetViewModel
import com.mayank.paisatrack.ui.EntryViewModel
import com.mayank.paisatrack.ui.HistoryViewModel
import com.mayank.paisatrack.ui.HomeViewModel
import com.mayank.paisatrack.ui.ReportsViewModel
import com.mayank.paisatrack.ui.RootViewModel
import com.mayank.paisatrack.ui.SettingsViewModel
import com.mayank.paisatrack.ui.components.label
import com.mayank.paisatrack.ui.components.labelRes
import com.mayank.paisatrack.ui.screens.budget.BudgetScreen
import com.mayank.paisatrack.ui.screens.entry.EntryScreen
import com.mayank.paisatrack.ui.screens.history.HistoryScreen
import com.mayank.paisatrack.ui.screens.home.HomeScreen
import com.mayank.paisatrack.ui.screens.reports.ReportsScreen
import com.mayank.paisatrack.ui.screens.settings.LegalScreen
import com.mayank.paisatrack.ui.screens.settings.SettingsScreen
import com.mayank.paisatrack.ui.screens.welcome.WelcomeScreen

@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as PaisaApp).container

@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val c = container()
    return viewModel(key = key, factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = create(c) as T
    })
}

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_home, "🏠", "tab_home"),
    HISTORY("history", R.string.tab_history, "📒", "tab_history"),
    BUDGET("budget", R.string.tab_budget, "🎯", "tab_budget"),
    REPORTS("reports", R.string.tab_reports, "📊", "tab_reports"),
    SETTINGS("settings", R.string.tab_settings, "⚙️", "tab_settings"),
}

private fun entryRoute(id: Long = 0, type: TxnType = TxnType.EXPENSE) = "entry?id=$id&type=${type.name}"

@Composable
fun PaisaRoot() {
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
    val ctx = LocalContext.current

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
                    com.mayank.paisatrack.ui.theme.LOOK,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: HomeViewModel = appViewModel { HomeViewModel(it.repository, it.preferences, it.clock) }
                HomeScreen(vm, pad,
                    onAdd = { type -> nav.navigate(entryRoute(type = type)) },
                    onOpen = { id -> nav.navigate(entryRoute(id)) },
                    onSeeAll = { goTab(Tab.HISTORY) },
                    onBudget = { goTab(Tab.BUDGET) })
            }
            composable(Tab.HISTORY.route) {
                val vm: HistoryViewModel = appViewModel { c -> HistoryViewModel(c.repository, c.preferences, c.clock) { cat -> cat.label(ctx) } }
                HistoryScreen(vm, pad, onOpen = { id -> nav.navigate(entryRoute(id)) }, onAdd = { nav.navigate(entryRoute()) })
            }
            composable(Tab.BUDGET.route) {
                val vm: BudgetViewModel = appViewModel { BudgetViewModel(it.repository, it.clock) }
                BudgetScreen(vm, pad)
            }
            composable(Tab.REPORTS.route) {
                val vm: ReportsViewModel = appViewModel { ReportsViewModel(it.repository, it.preferences, it.clock) }
                ReportsScreen(vm, pad)
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.repository, it.preferences, it.clock, it.categories) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable(
                "entry?id={id}&type={type}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("type") { type = NavType.StringType; defaultValue = TxnType.EXPENSE.name },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val type = runCatching { TxnType.valueOf(entry.arguments?.getString("type").orEmpty()) }.getOrDefault(TxnType.EXPENSE)
                val vm: EntryViewModel = appViewModel(key = "entry-$id-$type") { EntryViewModel(it.repository, it.preferences, it.clock, id, type, it.categories) }
                EntryScreen(vm, onDone = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
