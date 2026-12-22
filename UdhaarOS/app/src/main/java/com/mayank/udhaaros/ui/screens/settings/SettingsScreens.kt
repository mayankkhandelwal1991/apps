package com.mayank.udhaaros.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.BuildConfig
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.PrimaryButton
import com.mayank.udhaaros.ui.screens.auth.ErrorText
import com.mayank.udhaaros.ui.screens.auth.LanguageToggle
import com.mayank.udhaaros.util.AppLanguage

@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    profile: ShopProfile,
    onEditProfile: () -> Unit,
    onPrivacy: () -> Unit,
    onTerms: () -> Unit,
    onDeleteAccount: () -> Unit,
) {
    var confirmLogout by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Icons.Filled.AccountCircle, stringResource(R.string.settings_profile), "${profile.shopName} · ${profile.ownerName}", onEditProfile, Modifier.testTag("settings_profile"))
        ListItem(
            headlineContent = { Text(stringResource(R.string.settings_language)) },
            supportingContent = { LanguageToggle(Modifier.padding(top = 6.dp)) { vm.saveLanguage(profile, it) } },
            leadingContent = { Icon(Icons.Filled.Settings, null) },
        )
        Row(Icons.Filled.ShoppingCart, stringResource(R.string.settings_currency), stringResource(R.string.settings_currency_value), null)
        HorizontalDivider()
        Column(Modifier.padding(16.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
            com.mayank.appkit.KitDriveBackupCard(hasData = true, makeBackup = { vm.exportCsv() }, onRestore = null)
            com.mayank.appkit.KitAdsCard()
            com.mayank.appkit.KitGamesRow()
            com.mayank.appkit.KitNativeCard()
        }
        HorizontalDivider()
        Row(Icons.Filled.Lock, stringResource(R.string.settings_privacy), null, onPrivacy)
        Row(Icons.Filled.Menu, stringResource(R.string.settings_terms), null, onTerms)
        Row(Icons.Filled.Info, stringResource(R.string.settings_about), stringResource(R.string.settings_version, BuildConfig.VERSION_NAME), null)
        HorizontalDivider()
        Row(Icons.Filled.ExitToApp, stringResource(R.string.settings_logout), vm.account.ifEmpty { profile.phone }, { confirmLogout = true }, Modifier.testTag("settings_logout"))
        Row(Icons.Filled.Delete, stringResource(R.string.settings_delete_account), null, onDeleteAccount, Modifier.testTag("settings_delete"), danger = true)
        Spacer(Modifier.height(24.dp))
    }
    if (confirmLogout) AlertDialog(
        onDismissRequest = { confirmLogout = false },
        text = { Text(stringResource(R.string.settings_logout_confirm)) },
        confirmButton = { TextButton(onClick = { confirmLogout = false; vm.logout() }, modifier = Modifier.testTag("logout_confirm")) { Text(stringResource(R.string.settings_logout)) } },
        dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun Row(icon: ImageVector, title: String, subtitle: String?, onClick: (() -> Unit)?, modifier: Modifier = Modifier, danger: Boolean = false) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    ListItem(
        headlineContent = { Text(title, color = color) },
        supportingContent = subtitle?.let { { Text(it) } },
        leadingContent = { Icon(icon, null, tint = if (danger) color else MaterialTheme.colorScheme.onSurfaceVariant) },
        colors = ListItemDefaults.colors(),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    )
}

/** Shows bundled legal text (assets/legal) in the current app language. */
@Composable
fun LegalScreen(kind: String) {
    val context = LocalContext.current
    val lang = AppLanguage.current()
    val text = remember(kind, lang) {
        val names = listOf("legal/${kind}_$lang.txt", "legal/${kind}_en.txt")
        names.firstNotNullOfOrNull { n -> runCatching { context.assets.open(n).bufferedReader().use { it.readText() } }.getOrNull() }.orEmpty()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text(stringResource(R.string.legal_last_updated), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * Account deletion: explain, type DELETE, re-verify by OTP ([onVerifyIdentity]),
 * then [SettingsViewModel.deleteEverything] runs once [verified] is true.
 */
@Composable
fun DeleteAccountScreen(vm: SettingsViewModel, verified: Boolean, onVerifyIdentity: () -> Unit) {
    val s by vm.delete.collectAsStateWithLifecycle()
    LaunchedEffect(verified) { if (verified && s.confirmed) vm.deleteEverything() }
    if (s.deleting) {
        Column(Modifier.fillMaxSize()) {
            Text(stringResource(R.string.delete_in_progress), Modifier.padding(24.dp), style = MaterialTheme.typography.titleMedium)
            LoadingState()
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text(stringResource(R.string.delete_title), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.delete_body), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = s.confirmText, onValueChange = vm::onConfirmText, singleLine = true,
            label = { Text(stringResource(R.string.delete_type_confirm)) },
            modifier = Modifier.fillMaxWidth().testTag("delete_account_input"),
        )
        ErrorText(s.errorRes)
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            stringResource(R.string.delete_verify), onVerifyIdentity, Modifier.testTag("delete_account_verify"),
            enabled = s.confirmed, container = MaterialTheme.colorScheme.error,
        )
    }
}
