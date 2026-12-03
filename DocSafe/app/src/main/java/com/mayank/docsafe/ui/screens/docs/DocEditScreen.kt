package com.mayank.docsafe.ui.screens.docs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.docsafe.R
import com.mayank.docsafe.domain.Category
import com.mayank.docsafe.domain.Expiry
import com.mayank.docsafe.domain.Validation
import com.mayank.docsafe.ui.DocEditViewModel
import com.mayank.docsafe.ui.components.ChoiceChips
import com.mayank.docsafe.ui.components.DateButton
import com.mayank.docsafe.ui.components.EmojiTiles
import com.mayank.docsafe.ui.components.PrimaryButton
import com.mayank.docsafe.ui.components.SubScreen
import com.mayank.docsafe.ui.components.TextInput
import com.mayank.docsafe.ui.examplesRes
import com.mayank.docsafe.ui.labelRes
import java.time.LocalDate

@Composable
fun DocEditScreen(vm: DocEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.doc_edit_title else R.string.doc_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.field_category), style = MaterialTheme.typography.titleSmall)
            EmojiTiles(Category.entries, s.category, { it.emoji }, { it.color }, { stringResource(it.labelRes()) }, vm::setCategory) { "cat_${it.code}" }
            Text(stringResource(s.category.examplesRes()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = s.title, onValueChange = vm::setTitle, singleLine = true, isError = s.titleError,
                label = { Text(stringResource(R.string.field_title)) }, placeholder = { Text(stringResource(R.string.field_title_hint)) },
                supportingText = if (s.titleError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("doc_title"),
            )
            TextInput(s.owner, vm::setOwner, stringResource(R.string.field_owner), placeholder = stringResource(R.string.field_owner_hint), max = Validation.OWNER_MAX)
            if (s.owners.isNotEmpty()) ChoiceChips(s.owners, s.owners.firstOrNull { it.equals(s.owner.trim(), true) }, { it }, vm::setOwner) { "o_$it" }
            TextInput(s.number, vm::setNumber, stringResource(R.string.field_number_optional), max = Validation.NUMBER_MAX)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.field_has_expiry), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(checked = s.hasExpiry, onCheckedChange = vm::setHasExpiry, modifier = Modifier.testTag("has_expiry"))
            }
            if (s.hasExpiry) {
                DateButton(s.expiry, today, allowFuture = true, onPick = vm::setExpiry, label = stringResource(R.string.field_expiry))
                Text(stringResource(R.string.field_remind), style = MaterialTheme.typography.titleSmall)
                ChoiceChips(Expiry.REMIND_OPTIONS, s.remindDays, { pluralStringResource(R.plurals.remind_days, it, it) }, vm::setRemindDays) { "rd_$it" }
            }
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX, singleLine = false,
                placeholder = stringResource(R.string.field_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
