package com.mayank.followup.ui.navigation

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
import com.mayank.followup.R
import com.mayank.followup.ui.LeadEditViewModel
import com.mayank.followup.ui.LeadViewModel
import com.mayank.followup.ui.LeadsViewModel
import com.mayank.followup.ui.RootViewModel
import com.mayank.followup.ui.SettingsViewModel
import com.mayank.followup.ui.TemplatesViewModel
import com.mayank.followup.ui.TodayViewModel
import com.mayank.followup.ui.appViewModel
import com.mayank.followup.ui.container
import com.mayank.followup.ui.screens.leads.LeadEditScreen
import com.mayank.followup.ui.screens.leads.LeadScreen
import com.mayank.followup.ui.screens.leads.LeadsScreen
import com.mayank.followup.ui.screens.settings.LegalScreen
import com.mayank.followup.ui.screens.settings.SettingsScreen
import com.mayank.followup.ui.screens.templates.TemplatesScreen
import com.mayank.followup.ui.screens.today.TodayScreen
import com.mayank.followup.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_today, "📅", "tab_home"),
    LEADS("leads", R.string.tab_leads, "📇", "tab_leads"),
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
                val vm: TodayViewModel = appViewModel { TodayViewModel(it.repository, it.preferences, it.clock) }
                TodayScreen(vm, pad, onAdd = { nav.navigate("lead_edit?id=0") }, onOpen = { nav.navigate("lead/$it") }, onTemplates = { nav.navigate("templates") })
            }
            composable(Tab.LEADS.route) {
                val vm: LeadsViewModel = appViewModel { LeadsViewModel(it.repository, it.clock) }
                LeadsScreen(vm, pad, onAdd = { nav.navigate("lead_edit?id=0") }, onOpen = { nav.navigate("lead/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("lead/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: LeadViewModel = appViewModel(key = "lead-$id") { LeadViewModel(it.repository, it.clock, id) }
                LeadScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("lead_edit?id=$id") })
            }
            composable("lead_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: LeadEditViewModel = appViewModel(key = "ledit-$id") { LeadEditViewModel(it.repository, it.clock, id) }
                LeadEditScreen(vm, LocalDate.now(c.clock)) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("lead/$saved")
                }
            }
            composable("templates") {
                val vm: TemplatesViewModel = appViewModel { TemplatesViewModel(it.repository) }
                TemplatesScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
