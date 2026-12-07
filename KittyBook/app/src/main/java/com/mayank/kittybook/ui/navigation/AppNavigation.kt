package com.mayank.kittybook.ui.navigation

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
import com.mayank.kittybook.R
import com.mayank.kittybook.ui.DuesViewModel
import com.mayank.kittybook.ui.GroupEditViewModel
import com.mayank.kittybook.ui.GroupViewModel
import com.mayank.kittybook.ui.GroupsViewModel
import com.mayank.kittybook.ui.RootViewModel
import com.mayank.kittybook.ui.SettingsViewModel
import com.mayank.kittybook.ui.appViewModel
import com.mayank.kittybook.ui.screens.dues.DuesScreen
import com.mayank.kittybook.ui.screens.groups.GroupEditScreen
import com.mayank.kittybook.ui.screens.groups.GroupScreen
import com.mayank.kittybook.ui.screens.groups.GroupsScreen
import com.mayank.kittybook.ui.screens.settings.LegalScreen
import com.mayank.kittybook.ui.screens.settings.SettingsScreen
import com.mayank.kittybook.ui.screens.welcome.WelcomeScreen

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_groups, "🪙", "tab_home"),
    DUES("dues", R.string.tab_dues, "⏳", "tab_dues"),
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
                val vm: GroupsViewModel = appViewModel { GroupsViewModel(it.repository, it.preferences, it.clock) }
                GroupsScreen(vm, pad, onAdd = { nav.navigate("group_edit?id=0") }, onOpen = { nav.navigate("group/$it") })
            }
            composable(Tab.DUES.route) {
                val vm: DuesViewModel = appViewModel { DuesViewModel(it.repository, it.clock) }
                DuesScreen(vm, pad, onGroup = { nav.navigate("group/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("group/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: GroupViewModel = appViewModel(key = "group-$id") { GroupViewModel(it.repository, it.clock, id) }
                GroupScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("group_edit?id=$id") })
            }
            composable("group_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: GroupEditViewModel = appViewModel(key = "gedit-$id") { GroupEditViewModel(it.repository, it.clock, id) }
                GroupEditScreen(vm) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("group/$saved")
                }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
