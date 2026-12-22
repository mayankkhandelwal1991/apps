package com.mayank.tuitionfees.ui.navigation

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
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.ui.BatchesViewModel
import com.mayank.tuitionfees.ui.ClassesViewModel
import com.mayank.tuitionfees.ui.FeesViewModel
import com.mayank.tuitionfees.ui.RootViewModel
import com.mayank.tuitionfees.ui.SettingsViewModel
import com.mayank.tuitionfees.ui.StudentEditViewModel
import com.mayank.tuitionfees.ui.StudentViewModel
import com.mayank.tuitionfees.ui.StudentsViewModel
import com.mayank.tuitionfees.ui.appViewModel
import com.mayank.tuitionfees.ui.container
import com.mayank.tuitionfees.ui.screens.batches.BatchesScreen
import com.mayank.tuitionfees.ui.screens.classes.ClassesScreen
import com.mayank.tuitionfees.ui.screens.fees.FeesScreen
import com.mayank.tuitionfees.ui.screens.settings.LegalScreen
import com.mayank.tuitionfees.ui.screens.settings.SettingsScreen
import com.mayank.tuitionfees.ui.screens.students.StudentEditScreen
import com.mayank.tuitionfees.ui.screens.students.StudentScreen
import com.mayank.tuitionfees.ui.screens.students.StudentsScreen
import com.mayank.tuitionfees.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_classes, "✅", "tab_home"),
    FEES("fees", R.string.tab_fees, "💰", "tab_fees"),
    STUDENTS("students", R.string.tab_students, "🎒", "tab_students"),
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
                    com.mayank.tuitionfees.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: ClassesViewModel = appViewModel { ClassesViewModel(it.repository, it.preferences, it.clock) }
                ClassesScreen(vm, pad, onAddStudent = { nav.navigate("student_edit?id=0") }, onOpen = { nav.navigate("student/$it") })
            }
            composable(Tab.FEES.route) {
                val vm: FeesViewModel = appViewModel { FeesViewModel(it.repository, it.clock) }
                FeesScreen(vm, pad, onOpen = { nav.navigate("student/$it") })
            }
            composable(Tab.STUDENTS.route) {
                val vm: StudentsViewModel = appViewModel { StudentsViewModel(it.repository, it.clock) }
                StudentsScreen(vm, pad, onAdd = { nav.navigate("student_edit?id=0") }, onOpen = { nav.navigate("student/$it") }, onBatches = { nav.navigate("batches") })
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("student/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: StudentViewModel = appViewModel(key = "stu-$id") { StudentViewModel(it.repository, it.clock, id) }
                StudentScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("student_edit?id=$id") })
            }
            composable("student_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: StudentEditViewModel = appViewModel(key = "sedit-$id") { StudentEditViewModel(it.repository, it.clock, id, 0L) }
                StudentEditScreen(vm, LocalDate.now(c.clock), onBatches = { nav.navigate("batches") }) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("student/$saved")
                }
            }
            composable("batches") {
                val vm: BatchesViewModel = appViewModel { BatchesViewModel(it.repository) }
                BatchesScreen(vm, onBack = { nav.popBackStack() })
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
