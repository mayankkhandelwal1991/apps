package com.mayank.padhaiplan.ui.navigation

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
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.ui.ProgressViewModel
import com.mayank.padhaiplan.ui.RootViewModel
import com.mayank.padhaiplan.ui.SettingsViewModel
import com.mayank.padhaiplan.ui.SubjectEditViewModel
import com.mayank.padhaiplan.ui.SubjectViewModel
import com.mayank.padhaiplan.ui.SubjectsViewModel
import com.mayank.padhaiplan.ui.TodayViewModel
import com.mayank.padhaiplan.ui.appViewModel
import com.mayank.padhaiplan.ui.container
import com.mayank.padhaiplan.ui.screens.progress.ProgressScreen
import com.mayank.padhaiplan.ui.screens.settings.LegalScreen
import com.mayank.padhaiplan.ui.screens.settings.SettingsScreen
import com.mayank.padhaiplan.ui.screens.subjects.SubjectEditScreen
import com.mayank.padhaiplan.ui.screens.subjects.SubjectScreen
import com.mayank.padhaiplan.ui.screens.subjects.SubjectsScreen
import com.mayank.padhaiplan.ui.screens.today.TodayScreen
import com.mayank.padhaiplan.ui.screens.welcome.WelcomeScreen
import java.time.LocalDate

private enum class Tab(val route: String, @StringRes val label: Int, val emoji: String, val tag: String) {
    HOME("home", R.string.tab_today, "🎯", "tab_home"),
    SUBJECTS("subjects", R.string.tab_subjects, "📚", "tab_subjects"),
    PROGRESS("progress", R.string.tab_progress, "📈", "tab_progress"),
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
                    com.mayank.padhaiplan.Brand.STYLE,
                    Tab.entries.map { com.mayank.appkit.KitTab(stringResource(it.label), it.emoji, it.tag) },
                    Tab.entries.indexOfFirst { it.route == current },
                ) { goTab(Tab.entries[it]) }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = Tab.HOME.route, modifier = Modifier.fillMaxSize()) {
            composable(Tab.HOME.route) {
                val vm: TodayViewModel = appViewModel { TodayViewModel(it.repository, it.preferences, it.clock) }
                TodayScreen(vm, pad, onAddSubject = { nav.navigate("subject_edit?id=0") }, onOpenSubject = { nav.navigate("subject/$it") })
            }
            composable(Tab.SUBJECTS.route) {
                val vm: SubjectsViewModel = appViewModel { SubjectsViewModel(it.repository, it.clock) }
                SubjectsScreen(vm, pad, onAdd = { nav.navigate("subject_edit?id=0") }, onOpen = { nav.navigate("subject/$it") })
            }
            composable(Tab.PROGRESS.route) {
                val vm: ProgressViewModel = appViewModel { ProgressViewModel(it.repository, it.clock) }
                ProgressScreen(vm, pad)
            }
            composable(Tab.SETTINGS.route) {
                val vm: SettingsViewModel = appViewModel { SettingsViewModel(it.preferences, it.reminders, it.backup, it.recordCount) }
                SettingsScreen(vm, pad, onLegal = { kind -> nav.navigate("legal/$kind") })
            }
            composable("subject/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: SubjectViewModel = appViewModel(key = "subject-$id") { SubjectViewModel(it.repository, it.clock, id) }
                SubjectScreen(vm, onBack = { nav.popBackStack() }, onEdit = { nav.navigate("subject_edit?id=$id") })
            }
            composable("subject_edit?id={id}", arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm: SubjectEditViewModel = appViewModel(key = "sedit-$id") { SubjectEditViewModel(it.repository, it.clock, id) }
                SubjectEditScreen(vm, LocalDate.now(c.clock)) { saved ->
                    nav.popBackStack()
                    if (saved != null && id == 0L) nav.navigate("subject/$saved")
                }
            }
            composable("legal/{kind}") { entry ->
                LegalScreen(entry.arguments?.getString("kind") ?: "privacy", onBack = { nav.popBackStack() })
            }
        }
    }
}
