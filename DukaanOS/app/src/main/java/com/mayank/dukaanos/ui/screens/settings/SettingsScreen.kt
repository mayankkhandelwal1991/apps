package com.mayank.dukaanos.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.dukaanos.Brand
import com.mayank.dukaanos.BuildConfig
import com.mayank.dukaanos.R
import com.mayank.dukaanos.data.prefs.Prefs
import com.mayank.dukaanos.ui.SettingsEvent
import com.mayank.dukaanos.ui.SettingsViewModel
import com.mayank.dukaanos.ui.components.CardBox
import com.mayank.dukaanos.ui.components.SectionTitle
import com.mayank.dukaanos.ui.components.TabScaffold
import com.mayank.dukaanos.util.AppLanguage
import com.mayank.dukaanos.util.Dates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: SettingsViewModel, outer: PaddingValues, onLegal: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var confirmRestore by remember { mutableStateOf<android.net.Uri?>(null) }
    var ioError by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            val text = vm.exportCsv()
            ioError = !withContext(Dispatchers.IO) {
                runCatching { ctx.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) } != null }.getOrDefault(false)
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> confirmRestore = uri }

    val msgExported = stringResource(R.string.settings_exported)
    val msgImportFailed = stringResource(R.string.settings_import_failed)
    val msgBlocked = stringResource(R.string.settings_notifications_blocked)
    val msgNothing = stringResource(R.string.settings_nothing_due)
    val remindedTemplate = stringResource(R.string.settings_reminded)
    val msgIo = stringResource(R.string.settings_file_error)
    val importedTemplate = stringResource(R.string.settings_imported)
    LaunchedEffect(s.event) {
        val text = when (val e = s.event) {
            is SettingsEvent.Exported -> msgExported.format(e.count)
            is SettingsEvent.Imported -> importedTemplate.format(e.count, e.skipped)
            SettingsEvent.ImportFailed -> msgImportFailed
            SettingsEvent.NotificationsBlocked -> msgBlocked
            is SettingsEvent.Reminded -> if (e.count == 0) msgNothing else remindedTemplate.format(e.count)
            null -> null
        }
        if (text != null) { vm.consumeEvent(); snackbar.showSnackbar(text) }
    }
    LaunchedEffect(ioError) { if (ioError) { ioError = false; snackbar.showSnackbar(msgIo) } }
    var canNotify by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        canNotify = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        onPauseOrDispose { }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = granted
        if (!granted) openNotificationSettings(ctx)
    }

    TabScaffold(stringResource(R.string.tab_settings), outer, snackbar = { SnackbarHost(snackbar) }) { inner ->
        Column(
            Modifier.fillMaxSize().padding(top = inner.calculateTopPadding()).verticalScroll(rememberScrollState()).padding(16.dp).testTag("settings"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle(stringResource(R.string.shop_section))
            ShopCard()

            SectionTitle(stringResource(R.string.language_label))
            val lang = AppLanguage.current()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = lang == AppLanguage.EN, onClick = { AppLanguage.set(AppLanguage.EN) }, label = { Text("English") })
                FilterChip(selected = lang == AppLanguage.HI, onClick = { AppLanguage.set(AppLanguage.HI) }, label = { Text("हिंदी") })
            }

            if (Brand.HAS_REMINDERS) SectionTitle(stringResource(R.string.settings_reminders))
            if (Brand.HAS_REMINDERS) CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_daily_reminder), style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.settings_reminders_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = s.prefs.remindersOn, onCheckedChange = { vm.setReminders(it, s.prefs.reminderHour) }, modifier = Modifier.testTag("reminders_switch"))
                    }
                    if (s.prefs.remindersOn) {
                        Text(stringResource(R.string.settings_reminder_time), style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Prefs.HOURS.forEach { h ->
                                FilterChip(selected = s.prefs.reminderHour == h, onClick = { vm.setReminders(true, h) }, label = { Text(Dates.hour(h)) }, modifier = Modifier.testTag("hour_$h"))
                            }
                        }
                        if (!canNotify) {
                            Text(stringResource(R.string.settings_notifications_off), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = {
                                if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS) else openNotificationSettings(ctx)
                            }) { Text(stringResource(R.string.action_allow_notifications)) }
                        }
                        TextButton(onClick = vm::remindNow, enabled = s.recordCount > 0, modifier = Modifier.testTag("remind_now")) { Text(stringResource(R.string.settings_remind_now)) }
                    }
                }
            }

            SectionTitle(stringResource(R.string.settings_backup))
            Text(stringResource(R.string.settings_backup_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { exportLauncher.launch("${Brand.NAME}-${LocalDate.now()}.csv") }, enabled = s.recordCount > 0, modifier = Modifier.weight(1f).testTag("export")) {
                    Text(stringResource(R.string.settings_export))
                }
                OutlinedButton(onClick = { importLauncher.launch(arrayOf("text/*", "application/octet-stream")) }, modifier = Modifier.weight(1f).testTag("import")) {
                    Text(stringResource(R.string.settings_import))
                }
            }

            SectionTitle(stringResource(R.string.settings_about))
            CardBox {
                Column {
                    TextButton(onClick = { onLegal("privacy") }) { Text(stringResource(R.string.settings_privacy)) }
                    TextButton(onClick = { onLegal("terms") }) { Text(stringResource(R.string.settings_terms)) }
                    Text(
                        stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    confirmRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { confirmRestore = null },
            title = { Text(stringResource(R.string.settings_restore_title)) },
            text = { Text(stringResource(R.string.settings_restore_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRestore = null
                    scope.launch {
                        val text = withContext(Dispatchers.IO) {
                            runCatching {
                                ctx.contentResolver.openInputStream(uri)?.use { input ->
                                    // Backups are small text files; refuse anything over 10 MB.
                                    val bytes = input.readNBytesCompat(10 * 1024 * 1024 + 1)
                                    if (bytes.size > 10 * 1024 * 1024) null else String(bytes)
                                }
                            }.getOrNull()
                        }
                        if (text == null) ioError = true else vm.importCsv(text)
                    }
                }, modifier = Modifier.testTag("confirm_restore")) { Text(stringResource(R.string.settings_restore_confirm), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

private fun openNotificationSettings(ctx: android.content.Context) {
    ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
}

private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(8192)
    while (out.size() < limit) {
        val n = read(buf, 0, minOf(buf.size, limit - out.size()))
        if (n < 0) break
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(kind: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val lang = if (AppLanguage.current() == AppLanguage.HI) "hi" else "en"
    val file = if (kind == "terms") "terms" else "privacy"
    val text = remember(file, lang) {
        runCatching { ctx.assets.open("legal/${file}_$lang.txt").bufferedReader().use { it.readText() } }.getOrDefault("")
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (file == "terms") R.string.settings_terms else R.string.settings_privacy)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } },
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(stringResource(R.string.legal_last_updated), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Shop name, phone, address and a thank-you line for shared bills. */
@Composable
private fun ShopCard() {
    val shop = com.mayank.dukaanos.ui.container().shop
    val d by shop.details.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    CardBox {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(d.name.ifBlank { stringResource(R.string.shop_not_set) }, style = MaterialTheme.typography.titleSmall)
            listOf(d.address, d.phone).filter { it.isNotBlank() }.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
            Text(stringResource(R.string.shop_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { editing = true }, modifier = Modifier.testTag("edit_shop")) { Text(stringResource(R.string.action_edit)) }
        }
    }
    if (editing) {
        var name by remember { mutableStateOf(d.name) }
        var phone by remember { mutableStateOf(d.phone) }
        var address by remember { mutableStateOf(d.address) }
        var footer by remember { mutableStateOf(d.footer) }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.shop_section)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.mayank.dukaanos.ui.components.TextInput(name, { name = it }, stringResource(R.string.shop_name), max = 40)
                    com.mayank.dukaanos.ui.components.TextInput(phone, { phone = it }, stringResource(R.string.shop_phone), max = 20)
                    com.mayank.dukaanos.ui.components.TextInput(address, { address = it }, stringResource(R.string.shop_address), max = 80)
                    com.mayank.dukaanos.ui.components.TextInput(footer, { footer = it }, stringResource(R.string.shop_footer), max = 80, placeholder = stringResource(R.string.shop_footer_hint))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    shop.save(com.mayank.dukaanos.data.ShopDetails(name.trim(), phone.trim(), address.trim(), footer.trim())); editing = false
                }, modifier = Modifier.testTag("shop_save")) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
