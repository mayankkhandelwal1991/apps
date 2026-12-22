package com.mayank.udhaaros.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mayank.udhaaros.BuildConfig
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.domain.TxnType
import com.mayank.udhaaros.ui.SessionState
import com.mayank.udhaaros.ui.SessionViewModel
import com.mayank.udhaaros.ui.appContainer
import com.mayank.udhaaros.ui.components.ErrorState
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.OfflineBanner
import com.mayank.udhaaros.ui.screens.auth.LoginScreen
import com.mayank.udhaaros.ui.screens.auth.LoginViewModel
import com.mayank.udhaaros.ui.screens.auth.WelcomeScreen
import com.mayank.udhaaros.ui.screens.customers.CustomerDetailScreen
import com.mayank.udhaaros.ui.screens.customers.CustomerDetailViewModel
import com.mayank.udhaaros.ui.screens.customers.CustomerEditScreen
import com.mayank.udhaaros.ui.screens.customers.CustomerEditViewModel
import com.mayank.udhaaros.ui.screens.customers.CustomersScreen
import com.mayank.udhaaros.ui.screens.customers.CustomersViewModel
import com.mayank.udhaaros.ui.screens.dashboard.DashboardScreen
import com.mayank.udhaaros.ui.screens.dashboard.DashboardViewModel
import com.mayank.udhaaros.ui.screens.ledger.EntryScreen
import com.mayank.udhaaros.ui.screens.ledger.EntryViewModel
import com.mayank.udhaaros.ui.screens.onboarding.ProfileForm
import com.mayank.udhaaros.ui.screens.onboarding.ProfileViewModel
import com.mayank.udhaaros.ui.screens.reminder.ReminderScreen
import com.mayank.udhaaros.ui.screens.reports.ReportsScreen
import com.mayank.udhaaros.ui.screens.reports.ReportsViewModel
import com.mayank.udhaaros.ui.screens.settings.DeleteAccountScreen
import com.mayank.udhaaros.ui.screens.settings.LegalScreen
import com.mayank.udhaaros.ui.screens.settings.SettingsScreen
import com.mayank.udhaaros.ui.screens.settings.SettingsViewModel
import com.mayank.udhaaros.util.onlineFlow

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val HOME = "home"
    const val CUSTOMERS = "customers"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val CUSTOMER_NEW = "customer/new"
    const val CUSTOMER = "customer/{id}"
    const val CUSTOMER_EDIT = "customer/{id}/edit"
    const val ENTRY = "entry/{type}?customerId={customerId}&edit={edit}"
    const val REMIND = "remind/{id}"
    const val PROFILE_EDIT = "profile/edit"
    const val LEGAL = "legal/{kind}"
    const val DELETE_ACCOUNT = "account/delete"
    const val REAUTH = "account/reauth"

    fun customer(id: String) = "customer/$id"
    fun customerEdit(id: String) = "customer/$id/edit"
    fun entry(type: TxnType, customerId: String? = null, edit: String? = null) =
        "entry/${type.name}" + (customerId?.let { "?customerId=$it" + (edit?.let { e -> "&edit=$e" } ?: "") } ?: "")
    fun remind(id: String) = "remind/$id"
    fun legal(kind: String) = "legal/$kind"

    val tabs = listOf(HOME, CUSTOMERS, REPORTS, SETTINGS)
}

/** Root: chooses welcome/login, onboarding, or the main app from the session. */
@Composable
fun UdhaarRoot() {
    val c = appContainer()
    val session: SessionViewModel = viewModel { SessionViewModel(c.authRepository, c.profileRepository, c.preferences) }
    val state by session.state.collectAsStateWithLifecycle()
    when (val s = state) {
        SessionState.Loading -> LoadingState()
        is SessionState.Error -> ErrorState(s.messageRes, session::retry)
        is SessionState.SignedOut -> AuthFlow(introSeen = s.introSeen, onIntroDone = session::markIntroSeen)
        is SessionState.NeedsProfile -> {
            val vm: ProfileViewModel = viewModel(key = "onboard-${s.uid}") { ProfileViewModel(c.profileRepository, s.uid, s.phone) }
            ProfileForm(
                vm, c.authRepository.currentAccount ?: s.phone, stringResource(R.string.profile_setup_title), stringResource(R.string.profile_setup_subtitle),
                stringResource(R.string.profile_finish), showLanguage = true, onSaved = {},
                modifier = Modifier.testTag("onboarding"),
            )
        }
        is SessionState.Ready -> MainApp(s.profile)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthFlow(introSeen: Boolean, onIntroDone: () -> Unit) {
    val nav = rememberNavController()
    val c = appContainer()
    NavHost(nav, startDestination = if (introSeen) Routes.LOGIN else Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(onStart = { onIntroDone(); nav.navigate(Routes.LOGIN) { popUpTo(Routes.WELCOME) { inclusive = true } } })
        }
        composable(Routes.LOGIN) {
            val vm: LoginViewModel = viewModel { LoginViewModel(c.authRepository) }
            val google = !BuildConfig.PHONE_LOGIN_ENABLED
            LoginScreen(
                vm, onOpenTerms = { nav.navigate(Routes.legal("terms")) }, googleMode = google,
                title = stringResource(if (google) R.string.login_google_title else R.string.login_title),
            )
        }
        composable(Routes.LEGAL, arguments = listOf(navArgument("kind") { type = NavType.StringType })) { e ->
            Scaffold(topBar = { BackBar(stringResource(R.string.settings_terms)) { nav.popBackStack() } }) { p ->
                Column(Modifier.padding(p)) { LegalScreen(e.arguments?.getString("kind") ?: "terms") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainApp(profile: ShopProfile) {
    val nav = rememberNavController()
    val c = appContainer()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val online by remember { context.onlineFlow() }.collectAsStateWithLifecycle(initialValue = true)
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val isTab = route in Routes.tabs
    // Coming back to a tab from an add/edit screen is a natural break for a full-screen ad.
    com.mayank.appkit.KitNavWatcher(route, isTab)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (route == Routes.ENTRY && entry?.arguments?.getString("edit") != null) stringResource(R.string.entry_edit_title) else titleFor(route, entry?.arguments?.getString("type")), maxLines = 1) },
                navigationIcon = {
                    if (!isTab) IconButton(onClick = { nav.popBackStack() }, modifier = Modifier.testTag("nav_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (isTab) com.mayank.appkit.KitGamesButton()
                    if (route == Routes.CUSTOMER) entry?.arguments?.getString("id")?.let { id ->
                        IconButton(onClick = { nav.navigate(Routes.customerEdit(id)) }, modifier = Modifier.testTag("detail_edit")) {
                            Icon(Icons.Filled.Edit, stringResource(R.string.action_edit))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (isTab) Column {
                com.mayank.appkit.KitBanner()
                BottomBar(nav, route)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (!online) OfflineBanner()
            NavHost(nav, startDestination = Routes.HOME, modifier = Modifier.weight(1f)) {
                composable(Routes.HOME) {
                    val vm: DashboardViewModel = viewModel { DashboardViewModel(c.ledgerRepository) }
                    DashboardScreen(
                        vm, profile.ownerName, profile.shopName,
                        onAddCustomer = { nav.navigate(Routes.CUSTOMER_NEW) },
                        onGiveCredit = { nav.navigate(Routes.entry(TxnType.CREDIT)) },
                        onGotPayment = { nav.navigate(Routes.entry(TxnType.PAYMENT)) },
                        onOpenCustomer = { nav.navigate(Routes.customer(it)) },
                        onViewCustomers = { switchTab(nav, Routes.CUSTOMERS) },
                    )
                }
                composable(Routes.CUSTOMERS) {
                    val vm: CustomersViewModel = viewModel { CustomersViewModel(c.ledgerRepository) }
                    CustomersScreen(vm, onOpen = { nav.navigate(Routes.customer(it)) }, onAdd = { nav.navigate(Routes.CUSTOMER_NEW) })
                }
                composable(Routes.REPORTS) {
                    val vm: ReportsViewModel = viewModel { ReportsViewModel(c.ledgerRepository) }
                    ReportsScreen(vm, onOpenCustomer = { nav.navigate(Routes.customer(it)) })
                }
                composable(Routes.SETTINGS) {
                    val vm: SettingsViewModel = viewModel { SettingsViewModel(c.authRepository, c.profileRepository, c.ledgerRepository) }
                    SettingsScreen(
                        vm, profile,
                        onEditProfile = { nav.navigate(Routes.PROFILE_EDIT) },
                        onPrivacy = { nav.navigate(Routes.legal("privacy")) },
                        onTerms = { nav.navigate(Routes.legal("terms")) },
                        onDeleteAccount = { nav.navigate(Routes.DELETE_ACCOUNT) },
                    )
                }
                composable(Routes.CUSTOMER_NEW) {
                    val vm: CustomerEditViewModel = viewModel { CustomerEditViewModel(c.ledgerRepository, null) }
                    CustomerEditScreen(vm, onSaved = { id, _ ->
                        nav.navigate(Routes.customer(id)) { popUpTo(Routes.CUSTOMER_NEW) { inclusive = true } }
                    }, onDeleted = {})
                }
                composable(Routes.CUSTOMER, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    val id = e.arguments?.getString("id").orEmpty()
                    val vm: CustomerDetailViewModel = viewModel { CustomerDetailViewModel(c.ledgerRepository, id) }
                    CustomerDetailScreen(vm, snackbar, onAddEntry = { nav.navigate(Routes.entry(it, id)) }, onRemind = { nav.navigate(Routes.remind(id)) },
                        onEditEntry = { t -> nav.navigate(Routes.entry(t.type, id, t.id)) })
                }
                composable(Routes.CUSTOMER_EDIT, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    val id = e.arguments?.getString("id").orEmpty()
                    val vm: CustomerEditViewModel = viewModel { CustomerEditViewModel(c.ledgerRepository, id) }
                    val deletedMsg = stringResource(R.string.customer_deleted)
                    CustomerEditScreen(
                        vm,
                        onSaved = { _, _ -> nav.popBackStack() },
                        onDeleted = {
                            nav.popBackStack(Routes.CUSTOMERS, inclusive = false).let { ok -> if (!ok) nav.popBackStack(Routes.HOME, false) }
                            Toast.makeText(context, deletedMsg, Toast.LENGTH_SHORT).show()
                        },
                    )
                }
                composable(
                    Routes.ENTRY,
                    arguments = listOf(
                        navArgument("type") { type = NavType.StringType },
                        navArgument("customerId") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("edit") { type = NavType.StringType; nullable = true; defaultValue = null },
                    )
                ) { e ->
                    val type = TxnType.valueOf(e.arguments?.getString("type") ?: TxnType.CREDIT.name)
                    val cid = e.arguments?.getString("customerId")
                    val editId = e.arguments?.getString("edit")
                    val vm: EntryViewModel = viewModel { EntryViewModel(c.ledgerRepository, type, cid, editTxnId = editId) }
                    val savedMsg = stringResource(R.string.saved)
                    EntryScreen(
                        vm,
                        onSaved = {
                            Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                            nav.popBackStack()
                        },
                        onAddCustomer = { nav.navigate(Routes.CUSTOMER_NEW) { popUpTo(Routes.ENTRY) { inclusive = true } } },
                    )
                }
                composable(Routes.REMIND, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    ReminderScreen(c.ledgerRepository, e.arguments?.getString("id").orEmpty(), profile.shopName, snackbar)
                }
                composable(Routes.PROFILE_EDIT) {
                    val vm: ProfileViewModel = viewModel { ProfileViewModel(c.profileRepository, profile.uid, profile.phone, profile) }
                    ProfileForm(vm, c.authRepository.currentAccount ?: profile.phone, stringResource(R.string.settings_profile), null, stringResource(R.string.action_save), showLanguage = false, onSaved = { nav.popBackStack() })
                }
                composable(Routes.LEGAL, arguments = listOf(navArgument("kind") { type = NavType.StringType })) { e ->
                    LegalScreen(e.arguments?.getString("kind") ?: "privacy")
                }
                composable(Routes.DELETE_ACCOUNT) { e ->
                    val vm: SettingsViewModel = viewModel { SettingsViewModel(c.authRepository, c.profileRepository, c.ledgerRepository) }
                    val verified by e.savedStateHandle.getStateFlow("verified", false).collectAsStateWithLifecycle()
                    val done by vm.delete.collectAsStateWithLifecycle()
                    val doneMsg = stringResource(R.string.delete_done)
                    LaunchedEffect(done.done) { if (done.done) Toast.makeText(context, doneMsg, Toast.LENGTH_LONG).show() }
                    DeleteAccountScreen(vm, verified, onVerifyIdentity = { nav.navigate(Routes.REAUTH) })
                }
                composable(Routes.REAUTH) {
                    val vm: LoginViewModel = viewModel { LoginViewModel(c.authRepository, reauthMode = true) }
                    LoginScreen(
                        vm,
                        onVerified = {
                            nav.previousBackStackEntry?.savedStateHandle?.set("verified", true)
                            nav.popBackStack()
                        },
                        title = stringResource(if (c.authRepository.isGoogleUser) R.string.auth_reverify_google else R.string.auth_err_recent_login),
                        lockedPhone = c.authRepository.currentPhone ?: profile.phone,
                        googleMode = c.authRepository.isGoogleUser,
                        showTerms = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun titleFor(route: String?, entryType: String? = null): String = stringResource(
    when (route) {
        Routes.HOME -> R.string.app_name
        Routes.CUSTOMERS -> R.string.customers_title
        Routes.REPORTS -> R.string.reports_title
        Routes.SETTINGS -> R.string.settings_title
        Routes.CUSTOMER_NEW -> R.string.customer_add_title
        Routes.CUSTOMER_EDIT -> R.string.customer_edit_title
        Routes.REMIND -> R.string.reminder_title
        Routes.PROFILE_EDIT -> R.string.settings_profile
        Routes.DELETE_ACCOUNT, Routes.REAUTH -> R.string.settings_delete_account
        Routes.LEGAL -> R.string.settings_privacy
        Routes.ENTRY -> if (entryType == TxnType.PAYMENT.name) R.string.entry_payment_title else R.string.entry_credit_title
        Routes.CUSTOMER -> R.string.ledger_history
        else -> R.string.app_name
    }
)

private fun switchTab(nav: NavHostController, route: String) {
    nav.navigate(route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun BottomBar(nav: NavHostController, current: String?) {
    NavigationBar {
        listOf(
            Triple(Routes.HOME, Icons.Filled.Home, R.string.nav_home),
            Triple(Routes.CUSTOMERS, Icons.Filled.Person, R.string.nav_customers),
            Triple(Routes.REPORTS, Icons.Filled.DateRange, R.string.nav_reports),
            Triple(Routes.SETTINGS, Icons.Filled.Settings, R.string.nav_settings),
        ).forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = current == route,
                onClick = { switchTab(nav, route) },
                icon = { Icon(icon, null) },
                label = { Text(stringResource(label)) },
                modifier = Modifier.testTag("tab_$route"),
            )
        }
    }
}
