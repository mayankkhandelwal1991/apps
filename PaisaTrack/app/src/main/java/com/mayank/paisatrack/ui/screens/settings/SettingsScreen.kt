package com.mayank.paisatrack.ui.screens.settings

import com.mayank.paisatrack.ui.screens.entry.CategoryDialog
import com.mayank.paisatrack.ui.components.label
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.domain.CustomCategories
import com.mayank.paisatrack.domain.Category
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.paisatrack.BuildConfig
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.Validation
import com.mayank.paisatrack.ui.SettingsEvent
import com.mayank.paisatrack.ui.SettingsViewModel
import com.mayank.paisatrack.ui.components.CardBox
import com.mayank.paisatrack.ui.components.SectionTitle
import com.mayank.paisatrack.ui.components.TabScaffold
import com.mayank.paisatrack.util.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

private sealed interface MemberDialog {
    data object Add : MemberDialog
    data class Rename(val name: String) : MemberDialog
    data class Remove(val name: String) : MemberDialog
}

@Composable
fun SettingsScreen(vm: SettingsViewModel, outer: PaddingValues, onLegal: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var dialog by remember { mutableStateOf<MemberDialog?>(null) }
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
    val msgMemberInvalid = stringResource(R.string.settings_member_invalid)
    val msgIo = stringResource(R.string.settings_file_error)
    val importedTemplate = stringResource(R.string.settings_imported)
    LaunchedEffect(s.event) {
        val text = when (val e = s.event) {
            is SettingsEvent.Exported -> msgExported.format(e.count)
            is SettingsEvent.Imported -> importedTemplate.format(e.count, e.skipped)
            SettingsEvent.ImportFailed -> msgImportFailed
            SettingsEvent.MemberInvalid -> msgMemberInvalid
            null -> null
        }
        if (text != null) { vm.consumeEvent(); snackbar.showSnackbar(text) }
    }
    LaunchedEffect(ioError) { if (ioError) { ioError = false; snackbar.showSnackbar(msgIo) } }

    TabScaffold(stringResource(R.string.tab_settings), outer, snackbar = { SnackbarHost(snackbar) }) { inner ->
        Column(
            Modifier.fillMaxSize().padding(top = inner.calculateTopPadding()).verticalScroll(rememberScrollState()).padding(16.dp).testTag("settings"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle(stringResource(R.string.language_label))
            val lang = AppLanguage.current()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = lang == AppLanguage.EN, onClick = { AppLanguage.set(AppLanguage.EN) }, label = { Text("English") })
                FilterChip(selected = lang == AppLanguage.HI, onClick = { AppLanguage.set(AppLanguage.HI) }, label = { Text("हिंदी") })
            }

            SectionTitle(stringResource(R.string.settings_family))
            Text(stringResource(R.string.settings_family_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CardBox {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.member_me), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(vertical = 12.dp))
                    }
                    s.members.forEach { m ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(m, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            IconButton(onClick = { dialog = MemberDialog.Rename(m) }) { Icon(Icons.Filled.Edit, stringResource(R.string.action_rename)) }
                            IconButton(onClick = { dialog = MemberDialog.Remove(m) }) { Icon(Icons.Filled.Close, stringResource(R.string.action_remove)) }
                        }
                    }
                    if (s.members.size < Validation.MEMBERS_MAX) {
                        TextButton(onClick = { dialog = MemberDialog.Add }, modifier = Modifier.testTag("member_add")) { Text("+ " + stringResource(R.string.settings_add_member)) }
                    }
                }
            }

            SectionTitle(stringResource(R.string.settings_backup))
            Text(stringResource(R.string.settings_backup_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { exportLauncher.launch("PaisaTrack-${LocalDate.now()}.csv") }, enabled = s.entryCount > 0, modifier = Modifier.weight(1f).testTag("export")) {
                    Text(stringResource(R.string.settings_export))
                }
                OutlinedButton(onClick = { importLauncher.launch(arrayOf("text/*", "application/octet-stream")) }, modifier = Modifier.weight(1f).testTag("import")) {
                    Text(stringResource(R.string.settings_import))
                }
            }
            com.mayank.appkit.KitDriveBackupCard(
                hasData = s.entryCount > 0,
                makeBackup = { vm.exportCsv() },
                onRestore = { importLauncher.launch(arrayOf("text/*", "application/octet-stream")) },
            )

            MyCategories(s.categories, vm)

            com.mayank.appkit.KitAdsCard()
            com.mayank.appkit.KitGamesRow()
            com.mayank.appkit.KitNativeCard()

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

    when (val d = dialog) {
        null -> {}
        MemberDialog.Add, is MemberDialog.Rename -> {
            val initial = (d as? MemberDialog.Rename)?.name.orEmpty()
            var name by remember(d) { mutableStateOf(initial) }
            AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text(stringResource(if (d is MemberDialog.Rename) R.string.action_rename else R.string.settings_add_member)) },
                text = {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it.take(Validation.MEMBER_MAX) }, singleLine = true,
                        label = { Text(stringResource(R.string.settings_member_name)) },
                        modifier = Modifier.fillMaxWidth().testTag("member_name"),
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (d is MemberDialog.Rename) vm.renameMember(d.name, name) else vm.addMember(name)
                        dialog = null
                    }, enabled = name.isNotBlank(), modifier = Modifier.testTag("member_save")) { Text(stringResource(R.string.action_save)) }
                },
                dismissButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.action_cancel)) } },
            )
        }
        is MemberDialog.Remove -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.settings_remove_member_title, d.name)) },
            text = { Text(stringResource(R.string.settings_remove_member_body)) },
            confirmButton = {
                TextButton(onClick = { vm.removeMember(d.name); dialog = null }) { Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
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

/** The user's own categories: add, rename / change icon, delete (entries move to Other). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyCategories(list: List<Category>, vm: SettingsViewModel) {
    var adding by remember { mutableStateOf<TxnType?>(null) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }
    SectionTitle(stringResource(R.string.settings_my_categories))
    Text(stringResource(R.string.settings_my_categories_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    CardBox {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (list.isEmpty()) Text(stringResource(R.string.settings_no_categories), style = MaterialTheme.typography.bodyMedium)
            list.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().testTag("mycat_${c.code}")) {
                    Text(c.emoji, style = MaterialTheme.typography.titleLarge)
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(c.label(), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(if (c.type == TxnType.EXPENSE) R.string.filter_expense else R.string.filter_income), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { editing = c }) { Text(stringResource(R.string.cat_edit)) }
                    TextButton(onClick = { deleting = c }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { adding = TxnType.EXPENSE }, modifier = Modifier.testTag("mycat_add_expense")) {
                    Text("➕ " + stringResource(R.string.cat_new) + " · " + stringResource(R.string.filter_expense))
                }
                OutlinedButton(onClick = { adding = TxnType.INCOME }) {
                    Text("➕ " + stringResource(R.string.cat_new) + " · " + stringResource(R.string.filter_income))
                }
            }
        }
    }
    adding?.let { type ->
        CategoryDialog(stringResource(R.string.cat_new), "", CustomCategories.EMOJIS.first(), onDismiss = { adding = null },
            onSave = { n, e -> vm.addCategory(n, type, e).also { if (it == null) adding = null } })
    }
    editing?.let { c ->
        CategoryDialog(stringResource(R.string.cat_edit), c.customName.orEmpty(), c.emoji, onDismiss = { editing = null },
            onSave = { n, e -> vm.editCategory(c, n, e).also { if (it == null) editing = null } })
    }
    deleting?.let { c ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.cat_delete_title)) },
            text = { Text(stringResource(R.string.cat_delete_body, c.label())) },
            confirmButton = {
                TextButton(onClick = { vm.deleteCategory(c); deleting = null }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
