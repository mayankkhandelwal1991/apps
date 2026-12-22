package com.mayank.gaadicare.ui.navigation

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
import com.mayank.gaadicare.R
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.ui.ExpensesViewModel
import com.mayank.gaadicare.ui.GarageViewModel
import com.mayank.gaadicare.ui.LogEditViewModel
import com.mayank.gaadicare.ui.RenewalEditViewModel
import com.mayank.gaadicare.ui.RootViewModel
import com.mayank.gaadicare.ui.SettingsViewModel
import com.mayank.gaadicare.ui.VehicleEditViewModel
import com.mayank.gaadicare.ui.VehicleViewModel
import com.mayank.gaadicare.ui.appViewModel
import com.mayank.gaadicare.ui.container
import com.mayank.gaadicare.ui.screens.expenses.ExpensesScreen
import com.mayank.gaadicare.ui.screens.garage.GarageScreen
import com.mayank.gaadicare.ui.screens.settings.LegalScreen
import com.mayank.gaadicare.ui.screens.settings.SettingsScreen
import com.mayank.gaadicare.ui.screens.vehicle.LogEditScreen
import com.mayank.gaadicare.ui.screens.vehicle.RenewalEditScreen
import com.mayank.gaadicare.ui.screens.vehicle.VehicleEditScreen
import com.mayank.gaadicare.ui.screens.vehicle.VehicleScreen
import com.mayank.gaadicare.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_garage, "🚗", "tab_home"),
    EXPENSES("expenses", R.string.tab_expenses, "⛽", "tab_expenses"),
    SETTINGS("settings", R.string.tab_settings, "⚙️", "tab_settings"),
}

private fun vehicleEdit(id: Long = 0) = "vehicle_edit?id=$id"
private fun renewalEdit(id: Long = 0, vehicle: Long = 0, kind: RenewalKind? = null) = "renewal?id=$id&v=$vehicle&kind=${kind?.code.orEmpty()}"
private fun logEdit(id: Long = 0, vehicle: Long = 0, kind: LogKind? = null) = "log?id=$id&v=$vehicle&kind=${kind?.code.orEmpty()}"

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
                    com.mayank.gaadicare.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: GarageViewModel = appViewModel { GarageViewModel(it.repository, it.preferences, it.clock) }
                GarageScreen(vm, pad, onAddVehicle = { nav.navigate(vehicleEdit()) }, onOpenVehicle = { nav.navigate("vehicle/$it") })
            }
            composable(Tab.EXPENSES.route) {
                val vm: ExpensesViewModel = appViewModel { ExpensesViewModel(it.repository, it.clock) }
                ExpensesScreen(vm, pad, onAdd = { nav.navigate(logEdit()) }, onOpen = { nav.navigate(logEdit(it)) })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("vehicle/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: VehicleViewModel = appViewModel(key = "vehicle-$id") { VehicleViewModel(it.repository, it.clock, id) }
                VehicleScreen(
                    vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate(vehicleEdit(id)) },
                    onAddRenewal = { k -> nav.navigate(renewalEdit(vehicle = id, kind = k)) }, onEditRenewal = { nav.navigate(renewalEdit(it)) },
                    onAddLog = { k -> nav.navigate(logEdit(vehicle = id, kind = k)) }, onEditLog = { nav.navigate(logEdit(it)) },
                )
            }
            composable("vehicle_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: VehicleEditViewModel = appViewModel(key = "vedit-$id") { VehicleEditViewModel(it.repository, id) }
                VehicleEditScreen(vm) { saved ->
                    nav.popBackStack()
                    // A new vehicle opens straight away so renewals can be added.
                    if (saved != null && id == 0L) nav.navigate("vehicle/$saved")
                }
            }
            composable(
                "renewal?id={id}&v={v}&kind={kind}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("v") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("kind") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val v = entry.arguments?.getLong("v") ?: 0L
                val kind = RenewalKind.fromCode(entry.arguments?.getString("kind").orEmpty())
                val vm: RenewalEditViewModel = appViewModel(key = "redit-$id-$v-${kind?.code}") { RenewalEditViewModel(it.repository, it.clock, id, v, kind) }
                RenewalEditScreen(vm, LocalDate.now(c.clock)) { nav.popBackStack() }
            }
            composable(
                "log?id={id}&v={v}&kind={kind}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("v") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("kind") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val v = entry.arguments?.getLong("v") ?: 0L
                val kind = LogKind.fromCode(entry.arguments?.getString("kind").orEmpty())
                val vm: LogEditViewModel = appViewModel(key = "ledit-$id-$v-${kind?.code}") { LogEditViewModel(it.repository, it.clock, id, v, kind) }
                LogEditScreen(vm, LocalDate.now(c.clock)) { nav.popBackStack() }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
