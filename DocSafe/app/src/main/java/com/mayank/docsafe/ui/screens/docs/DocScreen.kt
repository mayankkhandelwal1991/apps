package com.mayank.docsafe.ui.screens.docs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.docsafe.R
import com.mayank.docsafe.data.PhotoStore
import com.mayank.docsafe.domain.Doc
import com.mayank.docsafe.domain.Expiry
import com.mayank.docsafe.domain.Photo
import com.mayank.docsafe.domain.Validation
import com.mayank.docsafe.ui.DocViewModel
import com.mayank.docsafe.ui.components.CardBox
import com.mayank.docsafe.ui.components.ConfirmDialog
import com.mayank.docsafe.ui.components.DateButton
import com.mayank.docsafe.ui.components.HeroCard
import com.mayank.docsafe.ui.components.HeroLabel
import com.mayank.docsafe.ui.components.InfoRow
import com.mayank.docsafe.ui.components.PrimaryButton
import com.mayank.docsafe.ui.components.SectionTitle
import com.mayank.docsafe.ui.components.SubScreen
import com.mayank.docsafe.ui.components.shareText
import com.mayank.docsafe.ui.labelRes
import com.mayank.docsafe.util.Dates
import java.time.LocalDate

@Composable
fun DocScreen(vm: DocViewModel, store: PhotoStore, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val failed by vm.photoFailed.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    var renewing by remember { mutableStateOf(false) }
    var viewing by remember { mutableStateOf<Photo?>(null) }
    var showNumber by rememberSaveable { mutableStateOf(false) }
    var captureUri by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(s.loading, s.doc) { if (!s.loading && s.doc == null) onBack() }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) vm.addPhoto(uri) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> captureUri?.let { if (ok) vm.addPhoto(Uri.parse(it)) } }
    val d = s.doc

    SubScreen(
        d?.title.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_doc")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (d == null) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("doc"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(d.category.emoji + " " + stringResource(d.category.labelRes()) + (if (d.owner.isNotBlank()) " · " + d.owner else ""))
                    Text(expiryText(d, s.today), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    if (d.expiry != null) Text(stringResource(R.string.doc_valid_till, Dates.date(d.expiry)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            if (d.expiry != null) PrimaryButton(stringResource(R.string.action_renew), { renewing = true }, Modifier.testTag("renew"))
            if (d.number.isNotBlank()) CardBox {
                Column {
                    InfoRow(stringResource(R.string.field_number), if (showNumber) d.number else Validation.mask(d.number))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { showNumber = !showNumber }, modifier = Modifier.testTag("toggle_number")) { Text(stringResource(if (showNumber) R.string.action_hide else R.string.action_show)) }
                        TextButton(onClick = { copy(ctx, d.number) }) { Text(stringResource(R.string.action_copy)) }
                    }
                }
            }
            SectionTitle(stringResource(R.string.doc_photos))
            if (s.photos.isEmpty()) Text(stringResource(R.string.doc_photos_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                s.photos.forEach { p -> PhotoThumb(store, p, Modifier.weight(1f).testTag("photo_${p.id}")) { viewing = p } }
                repeat(Validation.PHOTOS_MAX - s.photos.size) { Spacer(Modifier.weight(1f)) }
            }
            if (s.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (failed) Text(stringResource(R.string.doc_photo_failed), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            if (s.photos.size < Validation.PHOTOS_MAX) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = {
                    vm.photoFailed.value = false
                    val u = store.captureUri(); captureUri = u.toString(); runCatching { camera.launch(u) }
                }, modifier = Modifier.weight(1f).testTag("take_photo")) { Text(stringResource(R.string.action_take_photo)) }
                OutlinedButton(onClick = {
                    vm.photoFailed.value = false
                    pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, modifier = Modifier.weight(1f).testTag("pick_photo")) { Text(stringResource(R.string.action_pick_photo)) }
            }
            if (d.note.isNotBlank()) { SectionTitle(stringResource(R.string.note)); CardBox { Text(d.note, style = MaterialTheme.typography.bodyMedium) } }
            val details = shareDetails(d, showNumber)
            OutlinedButton(onClick = { shareText(ctx, details) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_share_details)) }
            Text(stringResource(R.string.doc_remind_before, d.remindDays), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }
    }

    if (renewing && d != null) RenewDialog(d, s.today, { renewing = false }) { vm.renew(it) }
    viewing?.let { p -> PhotoViewer(store, p, onDismiss = { viewing = null }, onDelete = { vm.deletePhoto(p) }) }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_doc_title), stringResource(R.string.delete_doc_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteDoc() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun shareDetails(d: Doc, withNumber: Boolean): String = listOfNotNull(
    d.title + (if (d.owner.isNotBlank()) " (${d.owner})" else ""),
    if (withNumber && d.number.isNotBlank()) stringResource(R.string.field_number) + ": " + d.number else null,
    d.expiry?.let { stringResource(R.string.doc_valid_till, Dates.date(it)) },
).joinToString("\n")

private fun copy(ctx: Context, text: String) {
    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("number", text))
}

@Composable
private fun RenewDialog(d: Doc, today: LocalDate, onDismiss: () -> Unit, onSave: (LocalDate) -> Unit) {
    var date by remember { mutableStateOf(Expiry.suggestRenewal(d, today)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.renew_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.renew_body), style = MaterialTheme.typography.bodyMedium)
                DateButton(date, today, allowFuture = true, onPick = { date = it }, label = stringResource(R.string.field_expiry))
            }
        },
        confirmButton = { TextButton(onClick = { onSave(date); onDismiss() }, modifier = Modifier.testTag("renew_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
