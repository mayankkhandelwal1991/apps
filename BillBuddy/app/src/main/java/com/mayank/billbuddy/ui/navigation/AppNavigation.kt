package com.mayank.billbuddy.ui.navigation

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
import com.mayank.billbuddy.BillApp
import com.mayank.billbuddy.R
import com.mayank.billbuddy.di.AppContainer
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.ui.BillDetailViewModel
import com.mayank.billbuddy.ui.BillEditViewModel
import com.mayank.billbuddy.ui.CalendarViewModel
import com.mayank.billbuddy.ui.HistoryViewModel
import com.mayank.billbuddy.ui.HomeViewModel
import com.mayank.billbuddy.ui.RootViewModel
import com.mayank.billbuddy.ui.SettingsViewModel
import com.mayank.billbuddy.ui.components.labelRes
import com.mayank.billbuddy.ui.screens.bill.BillDetailScreen
import com.mayank.billbuddy.ui.screens.bill.BillEditScreen
import com.mayank.billbuddy.ui.screens.calendar.CalendarScreen
import com.mayank.billbuddy.ui.screens.history.HistoryScreen
import com.mayank.billbuddy.ui.screens.home.HomeScreen
import com.mayank.billbuddy.ui.screens.settings.LegalScreen
import com.mayank.billbuddy.ui.screens.settings.SettingsScreen
import com.mayank.billbuddy.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as BillApp).container

@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val c = container()
    return viewModel(key = key, factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = create(c) as T
    })
}

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_bills, "🧾", "tab_home"),
    CALENDAR("calendar", R.string.tab_calendar, "📅", "tab_calendar"),
    HISTORY("history", R.string.tab_history, "✅", "tab_history"),
    SETTINGS("settings", R.string.tab_settings, "⚙️", "tab_settings"),
}

private fun editRoute(id: Long = 0, kind: BillKind? = null) = "edit?id=$id&kind=${kind?.code.orEmpty()}"

@Composable
fun BillRoot() {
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
                    com.mayank.billbuddy.ui.theme.LOOK,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: HomeViewModel = appViewModel { HomeViewModel(it.repository, it.preferences, it.clock) }
                HomeScreen(vm, pad, onAdd = { kind -> nav.navigate(editRoute(kind = kind)) }, onOpen = { id -> nav.navigate("bill/$id") })
            }
            composable(Tab.CALENDAR.route) {
                val vm: CalendarViewModel = appViewModel { CalendarViewModel(it.repository, it.clock) }
                CalendarScreen(vm, pad, onOpen = { id -> nav.navigate("bill/$id") })
            }
            composable(Tab.HISTORY.route) {
                val vm: HistoryViewModel = appViewModel { HistoryViewModel(it.repository, it.clock) }
                HistoryScreen(vm, pad, onOpen = { id -> nav.navigate("bill/$id") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.repository, it.preferences, it.reminders) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("bill/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: BillDetailViewModel = appViewModel(key = "bill-$id") { BillDetailViewModel(it.repository, it.clock, id) }
                BillDetailScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate(editRoute(it)) })
            }
            composable(
                "edit?id={id}&kind={kind}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("kind") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val kind = BillKind.fromCode(entry.arguments?.getString("kind").orEmpty())
                val vm: BillEditViewModel = appViewModel(key = "edit-$id-${kind?.code}") {
                    BillEditViewModel(it.repository, it.clock, id, kind) { k -> ctx.getString(k.labelRes()) }
                }
                BillEditScreen(vm, LocalDate.now(c.clock)) { _, deleted ->
                    // Deleting from the editor also leaves the (now missing) bill's detail screen.
                    if (deleted) nav.popBackStack(Tab.HOME.route, inclusive = false) else nav.popBackStack()
                }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
