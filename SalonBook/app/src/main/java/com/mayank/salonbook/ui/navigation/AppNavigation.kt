package com.mayank.salonbook.ui.navigation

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
import com.mayank.salonbook.R
import com.mayank.salonbook.ui.CustomerViewModel
import com.mayank.salonbook.ui.CustomersViewModel
import com.mayank.salonbook.ui.EarningsViewModel
import com.mayank.salonbook.ui.RootViewModel
import com.mayank.salonbook.ui.ScheduleViewModel
import com.mayank.salonbook.ui.ServicesViewModel
import com.mayank.salonbook.ui.SettingsViewModel
import com.mayank.salonbook.ui.VisitEditViewModel
import com.mayank.salonbook.ui.VisitViewModel
import com.mayank.salonbook.ui.appViewModel
import com.mayank.salonbook.ui.container
import com.mayank.salonbook.ui.screens.customers.CustomerScreen
import com.mayank.salonbook.ui.screens.customers.CustomersScreen
import com.mayank.salonbook.ui.screens.earnings.EarningsScreen
import com.mayank.salonbook.ui.screens.schedule.ScheduleScreen
import com.mayank.salonbook.ui.screens.schedule.VisitEditScreen
import com.mayank.salonbook.ui.screens.schedule.VisitScreen
import com.mayank.salonbook.ui.screens.services.ServicesScreen
import com.mayank.salonbook.ui.screens.settings.LegalScreen
import com.mayank.salonbook.ui.screens.settings.SettingsScreen
import com.mayank.salonbook.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_schedule, "📅", "tab_home"),
    CUSTOMERS("customers", R.string.tab_customers, "🙋", "tab_customers"),
    EARNINGS("earnings", R.string.tab_earnings, "💰", "tab_earnings"),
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
                    com.mayank.salonbook.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: ScheduleViewModel = appViewModel { ScheduleViewModel(it.repository, it.preferences, it.clock) }
                ScheduleScreen(vm, pad, onBook = { nav.navigate("visit_edit?id=0&customer=0&walkin=false") }, onWalkIn = { nav.navigate("visit_edit?id=0&customer=0&walkin=true") },
                    onOpen = { nav.navigate("visit/$it") }, onServices = { nav.navigate("services") })
            }
            composable(Tab.CUSTOMERS.route) {
                val vm: CustomersViewModel = appViewModel { CustomersViewModel(it.repository, it.clock) }
                CustomersScreen(vm, pad, onOpen = { nav.navigate("customer/$it") })
            }
            composable(Tab.EARNINGS.route) {
                val vm: EarningsViewModel = appViewModel { EarningsViewModel(it.repository, it.clock) }
                EarningsScreen(vm, pad, onVisit = { nav.navigate("visit/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("visit/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: VisitViewModel = appViewModel(key = "visit-$id") { VisitViewModel(it.repository, it.clock, id) }
                VisitScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("visit_edit?id=$id&customer=0&walkin=false") }, onCustomer = { nav.navigate("customer/$it") })
            }
            composable(
                "visit_edit?id={id}&customer={customer}&walkin={walkin}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = 0L }, navArgument("customer") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("walkin") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val customer = entry.arguments?.getLong("customer") ?: 0L
                val walkIn = entry.arguments?.getBoolean("walkin") ?: false
                val vm: VisitEditViewModel = appViewModel(key = "vedit-$id-$customer-$walkIn") { VisitEditViewModel(it.repository, it.clock, id, customer, walkIn) }
                VisitEditScreen(vm, LocalDate.now(c.clock), onServices = { nav.navigate("services") }) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("visit/$saved")
                }
            }
            composable("customer/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: CustomerViewModel = appViewModel(key = "cust-$id") { CustomerViewModel(it.repository, it.clock, id) }
                CustomerScreen(vm, onBack = { nav.popBackStack() }, onBook = { nav.navigate("visit_edit?id=0&customer=$id&walkin=false") }, onVisit = { nav.navigate("visit/$it") })
            }
            composable("services") {
                val vm: ServicesViewModel = appViewModel { ServicesViewModel(it.repository) }
                ServicesScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
