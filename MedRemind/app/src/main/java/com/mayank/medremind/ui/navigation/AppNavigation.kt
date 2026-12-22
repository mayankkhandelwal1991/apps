package com.mayank.medremind.ui.navigation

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
import com.mayank.medremind.R
import com.mayank.medremind.ui.FamilyViewModel
import com.mayank.medremind.ui.MedEditViewModel
import com.mayank.medremind.ui.MedicineViewModel
import com.mayank.medremind.ui.MedsViewModel
import com.mayank.medremind.ui.RootViewModel
import com.mayank.medremind.ui.SettingsViewModel
import com.mayank.medremind.ui.TodayViewModel
import com.mayank.medremind.ui.appViewModel
import com.mayank.medremind.ui.container
import com.mayank.medremind.ui.screens.family.FamilyScreen
import com.mayank.medremind.ui.screens.meds.MedEditScreen
import com.mayank.medremind.ui.screens.meds.MedicineScreen
import com.mayank.medremind.ui.screens.meds.MedsScreen
import com.mayank.medremind.ui.screens.settings.LegalScreen
import com.mayank.medremind.ui.screens.settings.SettingsScreen
import com.mayank.medremind.ui.screens.today.TodayScreen
import com.mayank.medremind.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_today, "⏰", "tab_home"),
    MEDS("meds", R.string.tab_medicines, "💊", "tab_meds"),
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
                    com.mayank.medremind.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: TodayViewModel = appViewModel { TodayViewModel(it.repository, it.preferences, it.doses, it.clock) }
                TodayScreen(vm, pad, onAdd = { nav.navigate("med_edit?id=0&person=0") }, onOpen = { nav.navigate("med/$it") })
            }
            composable(Tab.MEDS.route) {
                val vm: MedsViewModel = appViewModel { MedsViewModel(it.repository, it.clock) }
                MedsScreen(vm, pad, onAdd = { p -> nav.navigate("med_edit?id=0&person=$p") }, onOpen = { nav.navigate("med/$it") }, onFamily = { nav.navigate("family") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("med/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: MedicineViewModel = appViewModel(key = "med-$id") { MedicineViewModel(it.repository, it.clock, id) }
                MedicineScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("med_edit?id=$id&person=0") })
            }
            composable(
                "med_edit?id={id}&person={person}",
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L }, navArgument("person") { type = NavType.LongType; defaultValue = 0L }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val person = entry.arguments?.getLong("person") ?: 0L
                val vm: MedEditViewModel = appViewModel(key = "medit-$id-$person") { MedEditViewModel(it.repository, it.clock, id, person) }
                MedEditScreen(vm, LocalDate.now(c.clock)) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("med/$saved")
                }
            }
            composable("family") {
                val vm: FamilyViewModel = appViewModel { FamilyViewModel(it.repository, it.clock) }
                FamilyScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
