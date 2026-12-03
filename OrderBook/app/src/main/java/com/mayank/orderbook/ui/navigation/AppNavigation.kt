package com.mayank.orderbook.ui.navigation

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
import com.mayank.orderbook.R
import com.mayank.orderbook.ui.MoneyViewModel
import com.mayank.orderbook.ui.OrderEditViewModel
import com.mayank.orderbook.ui.OrderViewModel
import com.mayank.orderbook.ui.OrdersViewModel
import com.mayank.orderbook.ui.RootViewModel
import com.mayank.orderbook.ui.SettingsViewModel
import com.mayank.orderbook.ui.appViewModel
import com.mayank.orderbook.ui.container
import com.mayank.orderbook.ui.screens.dues.MoneyScreen
import com.mayank.orderbook.ui.screens.orders.OrderEditScreen
import com.mayank.orderbook.ui.screens.orders.OrderScreen
import com.mayank.orderbook.ui.screens.orders.OrdersScreen
import com.mayank.orderbook.ui.screens.settings.LegalScreen
import com.mayank.orderbook.ui.screens.settings.SettingsScreen
import com.mayank.orderbook.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_orders, "📦", "tab_home"),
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
                val vm: OrdersViewModel = appViewModel { OrdersViewModel(it.repository, it.preferences, it.clock) }
                OrdersScreen(vm, pad, onAdd = { nav.navigate("order_edit?id=0&copy=0") }, onOpen = { nav.navigate("order/$it") })
            }
            composable(Tab.MONEY.route) {
                val vm: MoneyViewModel = appViewModel { MoneyViewModel(it.repository, it.clock) }
                MoneyScreen(vm, pad, onOpen = { nav.navigate("order/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("order/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: OrderViewModel = appViewModel(key = "order-$id") { OrderViewModel(it.repository, it.clock, id) }
                OrderScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("order_edit?id=$id&copy=0") }, onRepeat = { nav.navigate("order_edit?id=0&copy=$id") })
            }
            composable(
                "order_edit?id={id}&copy={copy}",
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L }, navArgument("copy") { type = NavType.LongType; defaultValue = 0L }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val copy = entry.arguments?.getLong("copy") ?: 0L
                val vm: OrderEditViewModel = appViewModel(key = "oedit-$id-$copy") { OrderEditViewModel(it.repository, it.clock, id, copy) }
                OrderEditScreen(vm, LocalDate.now(c.clock)) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("order/$saved")
                }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
