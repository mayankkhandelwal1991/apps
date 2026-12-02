package com.mayank.udhaaros.ui.screens.reminder

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.ReminderComposer
import com.mayank.udhaaros.ui.components.ErrorState
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.PrimaryButton
import com.mayank.udhaaros.util.AppLanguage
import kotlinx.coroutines.launch

/**
 * The shopkeeper reviews (and may edit) the reminder, then sends it themselves
 * through WhatsApp or another app. Sending a reminder never changes balances.
 */
@Composable
fun ReminderScreen(repo: LedgerRepository, customerId: String, shopName: String, snackbar: SnackbarHostState) {
    val customer by androidx.compose.runtime.remember(customerId) { repo.observeCustomer(customerId) }
        .collectAsStateWithLifecycle(initialValue = null)
    var loaded by rememberSaveable { mutableStateOf(false) }
    var lang by rememberSaveable { mutableStateOf(if (AppLanguage.current() == AppLanguage.HI) "HI" else "EN") }
    var text by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val c = customer
    LaunchedEffect(c?.id, lang) {
        if (c != null) {
            text = ReminderComposer.compose(ReminderComposer.Lang.valueOf(lang), c.name, shopName, c.balancePaise)
            loaded = true
        }
    }
    if (c == null) { if (!loaded) LoadingState() else ErrorState(R.string.customer_not_found, null); return }
    if (c.balancePaise <= 0) { Text(stringResource(R.string.reminder_no_dues, c.name), Modifier.padding(24.dp), style = MaterialTheme.typography.titleMedium); return }

    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text(stringResource(R.string.reminder_language), style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(lang == "EN", { lang = "EN" }, { Text(stringResource(R.string.reminder_english)) })
            FilterChip(lang == "HI", { lang = "HI" }, { Text(stringResource(R.string.reminder_hindi)) })
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it.take(1000) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp).testTag("reminder_text"),
            textStyle = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.reminder_review), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            stringResource(R.string.reminder_whatsapp),
            {
                if (!openWhatsApp(context, c.phone, text)) scope.launch { snackbar.showSnackbar(context.getString(R.string.reminder_no_app)) }
            },
            Modifier.testTag("reminder_whatsapp"), container = Color(0xFF128C4A),
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = {
                val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                try { context.startActivity(Intent.createChooser(send, null)) } catch (_: ActivityNotFoundException) {
                    scope.launch { snackbar.showSnackbar(context.getString(R.string.reminder_no_app)) }
                }
            }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(stringResource(R.string.reminder_share)) }
            OutlinedButton(onClick = {
                context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("reminder", text))
                scope.launch { snackbar.showSnackbar(context.getString(R.string.reminder_copied)) }
            }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(stringResource(R.string.reminder_copy)) }
        }
    }
}

private fun openWhatsApp(context: Context, phone: String, text: String): Boolean {
    val uri = Uri.parse(ReminderComposer.whatsAppUrl(phone.ifEmpty { null }, text))
    for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b", null)) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).apply { if (pkg != null) setPackage(pkg) })
            return true
        } catch (_: ActivityNotFoundException) { }
    }
    return false
}
