package com.mayank.followup.ui.screens.templates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.followup.R
import com.mayank.followup.domain.Template
import com.mayank.followup.domain.Validation
import com.mayank.followup.ui.TemplatesViewModel
import com.mayank.followup.ui.components.CardBox
import com.mayank.followup.ui.components.EmptyState
import com.mayank.followup.ui.components.PrimaryButton
import com.mayank.followup.ui.components.SubScreen
import com.mayank.followup.ui.screens.leads.suggestedTemplates

/** Saved messages. Editing uses a dialog; {name} is filled in with the lead's first name. */
@Composable
fun TemplatesScreen(vm: TemplatesViewModel, onBack: () -> Unit) {
    val list by vm.templates.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Template?>(null) }
    var adding by remember { mutableStateOf(false) }
    val suggested = suggestedTemplates()
    SubScreen(
        stringResource(R.string.templates_title), onBack,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_template)) }, modifier = Modifier.testTag("fab_template")) },
    ) { pad ->
        val l = list ?: return@SubScreen
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text(stringResource(R.string.templates_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (l.isEmpty()) item {
                EmptyState("✉️", stringResource(R.string.templates_empty_title), stringResource(R.string.templates_empty_body)) {
                    PrimaryButton(stringResource(R.string.action_add_suggested), { vm.addSuggested(suggested.map { it.title to it.body }) }, Modifier.testTag("add_suggested"))
                }
            }
            items(l, key = { it.id }) { t ->
                CardBox(Modifier.clickable { editing = t }) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(t.title, style = MaterialTheme.typography.titleSmall)
                        Text(t.body, style = MaterialTheme.typography.bodyMedium, maxLines = 4, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    if (adding || editing != null) TemplateDialog(editing, onDismiss = { adding = false; editing = null },
        onDelete = editing?.let { t -> { vm.delete(t) } }) { title, body -> vm.save(editing, title, body) }
}

@Composable
private fun TemplateDialog(existing: Template?, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (String, String) -> Boolean) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var body by remember { mutableStateOf(existing?.body.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_template else R.string.template_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it.take(Validation.TITLE_MAX); invalid = false }, label = { Text(stringResource(R.string.template_name)) },
                    singleLine = true, isError = invalid && title.isBlank(), modifier = Modifier.fillMaxWidth().testTag("tpl_title"))
                OutlinedTextField(body, { body = it.take(Validation.BODY_MAX); invalid = false }, label = { Text(stringResource(R.string.template_text)) },
                    isError = invalid && body.isBlank(), supportingText = { Text(stringResource(R.string.template_text_hint)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).testTag("tpl_body"))
                TextButton(onClick = { body = (body.trimEnd() + " {name}").trimStart().take(Validation.BODY_MAX) }) { Text(stringResource(R.string.template_insert_name)) }
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(title, body)) onDismiss() else invalid = true }, modifier = Modifier.testTag("tpl_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
