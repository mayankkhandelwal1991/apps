package com.mayank.kiraayabook.ui.navigation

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
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.ui.CollectionsViewModel
import com.mayank.kiraayabook.ui.HomeViewModel
import com.mayank.kiraayabook.ui.RootViewModel
import com.mayank.kiraayabook.ui.SettingsViewModel
import com.mayank.kiraayabook.ui.TenantEditViewModel
import com.mayank.kiraayabook.ui.TenantViewModel
import com.mayank.kiraayabook.ui.appViewModel
import com.mayank.kiraayabook.ui.container
import com.mayank.kiraayabook.ui.screens.collections.CollectionsScreen
import com.mayank.kiraayabook.ui.screens.home.HomeScreen
import com.mayank.kiraayabook.ui.screens.settings.LegalScreen
import com.mayank.kiraayabook.ui.screens.settings.SettingsScreen
import com.mayank.kiraayabook.ui.screens.tenant.TenantEditScreen
import com.mayank.kiraayabook.ui.screens.tenant.TenantScreen
import com.mayank.kiraayabook.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_tenants, "🏠", "tab_home"),
    COLLECTIONS("collections", R.string.tab_collections, "🧾", "tab_collections"),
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
                    com.mayank.kiraayabook.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: HomeViewModel = appViewModel { HomeViewModel(it.repository, it.preferences, it.clock) }
                HomeScreen(vm, pad, onAdd = { nav.navigate("tenant_edit?id=0") }, onOpen = { nav.navigate("tenant/$it") })
            }
            composable(Tab.COLLECTIONS.route) {
                val vm: CollectionsViewModel = appViewModel { CollectionsViewModel(it.repository, it.clock) }
                CollectionsScreen(vm, pad, onOpenTenant = { nav.navigate("tenant/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("tenant/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: TenantViewModel = appViewModel(key = "tenant-$id") { TenantViewModel(it.repository, it.clock, id) }
                TenantScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("tenant_edit?id=$id") })
            }
            composable("tenant_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: TenantEditViewModel = appViewModel(key = "tedit-$id") { TenantEditViewModel(it.repository, it.clock, id) }
                TenantEditScreen(vm, LocalDate.now(c.clock)) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("tenant/$saved")
                }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
