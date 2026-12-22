package com.mayank.gymdesk.ui.navigation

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
import com.mayank.gymdesk.R
import com.mayank.gymdesk.ui.MemberEditViewModel
import com.mayank.gymdesk.ui.MemberViewModel
import com.mayank.gymdesk.ui.MembersViewModel
import com.mayank.gymdesk.ui.MoneyViewModel
import com.mayank.gymdesk.ui.PlansViewModel
import com.mayank.gymdesk.ui.RootViewModel
import com.mayank.gymdesk.ui.SettingsViewModel
import com.mayank.gymdesk.ui.appViewModel
import com.mayank.gymdesk.ui.container
import com.mayank.gymdesk.ui.screens.members.MemberEditScreen
import com.mayank.gymdesk.ui.screens.members.MemberScreen
import com.mayank.gymdesk.ui.screens.members.MembersScreen
import com.mayank.gymdesk.ui.screens.money.MoneyScreen
import com.mayank.gymdesk.ui.screens.plans.PlansScreen
import com.mayank.gymdesk.ui.screens.settings.LegalScreen
import com.mayank.gymdesk.ui.screens.settings.SettingsScreen
import com.mayank.gymdesk.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_members, "🏋️", "tab_home"),
    MONEY("money", R.string.tab_money, "💰", "tab_money"),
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
                    com.mayank.gymdesk.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: MembersViewModel = appViewModel { MembersViewModel(it.repository, it.preferences, it.clock) }
                MembersScreen(vm, pad, onAdd = { nav.navigate("member_edit?id=0") }, onOpen = { nav.navigate("member/$it") }, onPlans = { nav.navigate("plans") })
            }
            composable(Tab.MONEY.route) {
                val vm: MoneyViewModel = appViewModel { MoneyViewModel(it.repository, it.clock) }
                MoneyScreen(vm, pad, onOpen = { nav.navigate("member/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("member/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: MemberViewModel = appViewModel(key = "mem-$id") { MemberViewModel(it.repository, it.clock, id) }
                MemberScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("member_edit?id=$id") })
            }
            composable("member_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: MemberEditViewModel = appViewModel(key = "medit-$id") { MemberEditViewModel(it.repository, it.clock, id) }
                MemberEditScreen(vm, LocalDate.now(c.clock), onPlans = { nav.navigate("plans") }) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("member/$saved")
                }
            }
            composable("plans") {
                val vm: PlansViewModel = appViewModel { PlansViewModel(it.repository) }
                PlansScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
