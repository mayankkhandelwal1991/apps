package com.mayank.dukaanos.ui.navigation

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
import com.mayank.dukaanos.R
import com.mayank.dukaanos.ui.BillViewModel
import com.mayank.dukaanos.ui.ProductEditViewModel
import com.mayank.dukaanos.ui.ProductViewModel
import com.mayank.dukaanos.ui.ReportsViewModel
import com.mayank.dukaanos.ui.RootViewModel
import com.mayank.dukaanos.ui.SellViewModel
import com.mayank.dukaanos.ui.SettingsViewModel
import com.mayank.dukaanos.ui.StockViewModel
import com.mayank.dukaanos.ui.appViewModel
import com.mayank.dukaanos.ui.screens.reports.ReportsScreen
import com.mayank.dukaanos.ui.screens.sell.BillScreen
import com.mayank.dukaanos.ui.screens.sell.SellScreen
import com.mayank.dukaanos.ui.screens.settings.LegalScreen
import com.mayank.dukaanos.ui.screens.settings.SettingsScreen
import com.mayank.dukaanos.ui.screens.stock.ProductEditScreen
import com.mayank.dukaanos.ui.screens.stock.ProductScreen
import com.mayank.dukaanos.ui.screens.stock.StockScreen
import com.mayank.dukaanos.ui.screens.welcome.WelcomeScreen

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_sell, "🧾", "tab_home"),
    STOCK("stock", R.string.tab_stock, "📦", "tab_stock"),
    REPORTS("reports", R.string.tab_reports, "📈", "tab_reports"),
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
                val vm: SellViewModel = appViewModel { SellViewModel(it.repository, it.preferences, it.clock) }
                SellScreen(vm, pad, onAddProduct = { nav.navigate("product_edit?id=0") }, onBill = { nav.navigate("bill/$it") })
            }
            composable(Tab.STOCK.route) {
                val vm: StockViewModel = appViewModel { StockViewModel(it.repository, it.preferences) }
                StockScreen(vm, pad, onAdd = { nav.navigate("product_edit?id=0") }, onOpen = { nav.navigate("product/$it") })
            }
            composable(Tab.REPORTS.route) {
                val vm: ReportsViewModel = appViewModel { ReportsViewModel(it.repository, it.clock) }
                ReportsScreen(vm, pad, onBill = { nav.navigate("bill/$it") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("bill/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: BillViewModel = appViewModel(key = "bill-$id") { BillViewModel(it.repository, it.shop, id) }
                BillScreen(vm, onBack = { nav.popBackStack() }, onNewBill = { nav.popBackStack(Tab.HOME.route, inclusive = false).let { ok -> if (!ok) goTab(Tab.HOME) } })
            }
            composable("product/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: ProductViewModel = appViewModel(key = "product-$id") { ProductViewModel(it.repository, it.clock, id) }
                ProductScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("product_edit?id=$id") }, onBill = { nav.navigate("bill/$it") })
            }
            composable("product_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: ProductEditViewModel = appViewModel(key = "pedit-$id") { ProductEditViewModel(it.repository, id) }
                ProductEditScreen(vm) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("product/$saved")
                }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
