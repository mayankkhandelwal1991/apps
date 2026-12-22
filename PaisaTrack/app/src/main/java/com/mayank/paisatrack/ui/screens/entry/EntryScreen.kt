package com.mayank.paisatrack.ui.screens.entry

import com.mayank.paisatrack.domain.CustomCategories
import com.mayank.paisatrack.data.CategoryStore
import androidx.compose.material3.SuggestionChip
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.ui.EntryError
import com.mayank.paisatrack.ui.EntryViewModel
import com.mayank.paisatrack.ui.components.PrimaryButton
import com.mayank.paisatrack.ui.components.SegmentedTwo
import com.mayank.paisatrack.ui.components.label
import com.mayank.paisatrack.ui.components.labelRes
import com.mayank.paisatrack.ui.components.memberLabel
import com.mayank.paisatrack.ui.theme.AmountStyle
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import com.mayank.paisatrack.util.Dates
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EntryScreen(vm: EntryViewModel, onDone: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var pickDate by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var newCategory by rememberSaveable { mutableStateOf(false) }
    val amountFocus = remember { FocusRequester() }

    LaunchedEffect(s.saved, s.deleted) { if (s.saved || s.deleted) onDone() }
    LaunchedEffect(s.loading) { if (!s.loading && !s.isEdit) runCatching { amountFocus.requestFocus() } }

    val color = if (s.type == TxnType.EXPENSE) mc.expense else mc.income
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (s.isEdit) R.string.entry_edit_title else R.string.entry_new_title)) },
                navigationIcon = { IconButton(onClick = onDone, modifier = Modifier.testTag("nav_back")) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } },
                actions = {
                    if (s.isEdit) IconButton(onClick = { confirmDelete = true }, modifier = Modifier.testTag("entry_delete")) {
                        Icon(Icons.Filled.Delete, stringResource(R.string.action_delete))
                    }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SegmentedTwo(
                stringResource(R.string.filter_expense), stringResource(R.string.filter_income), s.type == TxnType.EXPENSE,
                onLeft = { vm.setType(TxnType.EXPENSE) }, onRight = { vm.setType(TxnType.INCOME) },
                leftColor = mc.expense, rightColor = mc.income,
            )
            OutlinedTextField(
                value = s.amount, onValueChange = vm::setAmount, singleLine = true,
                label = { Text(stringResource(R.string.entry_amount)) },
                prefix = { Text("₹ ", style = MaterialTheme.typography.headlineSmall) },
                textStyle = MaterialTheme.typography.headlineSmall.merge(AmountStyle).copy(color = color),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = s.error == EntryError.AMOUNT,
                supportingText = if (s.error == EntryError.AMOUNT) { { Text(stringResource(R.string.error_amount)) } } else null,
                modifier = Modifier.fillMaxWidth().focusRequester(amountFocus).testTag("entry_amount"),
            )
            // What it was: an item or expense name (stored as the entry's note). Past names are suggested.
            OutlinedTextField(
                value = s.note, onValueChange = vm::setNote, singleLine = true,
                label = { Text(stringResource(if (s.type == TxnType.EXPENSE) R.string.entry_note else R.string.entry_income_name)) },
                placeholder = { Text(stringResource(if (s.type == TxnType.EXPENSE) R.string.entry_note_hint else R.string.entry_income_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("entry_note"),
            )
            val suggestions = s.suggestions
            if (suggestions.isNotEmpty()) {
                Text(stringResource(R.string.entry_used_before), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    suggestions.forEach { n ->
                        SuggestionChip(
                            onClick = { vm.pickName(n) },
                            label = { Text((n.category?.emoji?.plus(" ") ?: "") + n.name, maxLines = 1) },
                            modifier = Modifier.testTag("suggest_${n.name}"),
                        )
                    }
                }
            }
            Text(stringResource(R.string.entry_category), style = MaterialTheme.typography.titleSmall,
                color = if (s.error == EntryError.CATEGORY) MaterialTheme.colorScheme.error else Color.Unspecified)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                s.categories.forEach { c -> CategoryChip(c, s.category == c) { vm.setCategory(c) } }
                NewCategoryChip { newCategory = true }
            }
            if (s.error == EntryError.CATEGORY) Text(stringResource(R.string.error_category), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

            Text(stringResource(R.string.entry_mode), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PayMode.entries.forEach { m ->
                    FilterChip(selected = s.mode == m, onClick = { vm.setMode(m) }, label = { Text(stringResource(m.labelRes())) }, modifier = Modifier.testTag("mode_${m.name}"))
                }
            }
            if (s.members.isNotEmpty()) {
                Text(stringResource(if (s.type == TxnType.EXPENSE) R.string.entry_spent_by else R.string.entry_earned_by), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    (listOf("") + s.members).forEach { m ->
                        FilterChip(selected = s.member == m, onClick = { vm.setMember(m) }, label = { Text(memberLabel(m)) })
                    }
                }
            }
            OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.fillMaxWidth().testTag("entry_date")) {
                Icon(Icons.Filled.DateRange, null)
                Spacer(Modifier.width(8.dp))
                Text(if (s.date == s.today) stringResource(R.string.entry_today) else Dates.date(s.date))
            }
            if (s.error == EntryError.FUTURE_DATE) Text(stringResource(R.string.error_future_date), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            PrimaryButton(
                stringResource(if (s.type == TxnType.EXPENSE) R.string.entry_save_expense else R.string.entry_save_income),
                vm::save, Modifier.testTag("entry_save"), enabled = !s.loading, container = color,
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (pickDate) {
        val todayUtc = s.today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = s.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayUtc
            },
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { vm.setDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                    pickDate = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.action_cancel)) } },
        ) { DatePicker(state) }
    }

    if (newCategory) {
        CategoryDialog(
            title = stringResource(R.string.cat_new),
            initialName = "", initialEmoji = CustomCategories.EMOJIS.first(),
            onDismiss = { newCategory = false },
            onSave = { name, emoji -> vm.addCategory(name, emoji).also { if (it == null) newCategory = false } },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.entry_delete_title)) },
            text = { Text(stringResource(R.string.entry_delete_body)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.delete() }, modifier = Modifier.testTag("confirm_delete")) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun CategoryChip(c: Category, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (selected) Color(c.color).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Color(c.color) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.width(104.dp).testTag("cat_${c.code}"),
    ) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(c.emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(c.label(), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
private fun NewCategoryChip(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.width(104.dp).testTag("cat_new"),
    ) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("➕", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.cat_new), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/**
 * Name + icon for the user's own category. [onSave] returns null when saved, else the problem to show.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryDialog(
    title: String, initialName: String, initialEmoji: String,
    onDismiss: () -> Unit, onSave: (String, String) -> CategoryStore.Problem?,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var emoji by rememberSaveable { mutableStateOf(initialEmoji) }
    var problem by remember { mutableStateOf<CategoryStore.Problem?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it.take(CustomCategories.NAME_MAX); problem = null }, singleLine = true,
                    label = { Text(stringResource(R.string.cat_name)) },
                    isError = problem != null,
                    supportingText = problem?.let { p ->
                        { Text(stringResource(when (p) {
                            CategoryStore.Problem.NAME -> R.string.cat_error_name
                            CategoryStore.Problem.DUPLICATE -> R.string.cat_error_duplicate
                            CategoryStore.Problem.TOO_MANY -> R.string.cat_error_many
                        })) }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("cat_name"),
                )
                Text(stringResource(R.string.cat_icon), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CustomCategories.EMOJIS.forEach { e ->
                        Surface(
                            onClick = { emoji = e },
                            shape = MaterialTheme.shapes.small,
                            color = if (e == emoji) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = if (e == emoji) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        ) { Text(e, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(6.dp)) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { problem = onSave(name, emoji) }, modifier = Modifier.testTag("cat_save")) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
