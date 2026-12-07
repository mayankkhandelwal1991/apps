package com.mayank.societybook.ui.screens.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.societybook.R
import com.mayank.societybook.domain.Category
import com.mayank.societybook.domain.Expense
import com.mayank.societybook.domain.Money
import com.mayank.societybook.domain.PayMode
import com.mayank.societybook.domain.Validation
import com.mayank.societybook.ui.ExpensesState
import com.mayank.societybook.ui.ExpensesViewModel
import com.mayank.societybook.ui.components.AmountText
import com.mayank.societybook.ui.components.CardBox
import com.mayank.societybook.ui.components.ChoiceChips
import com.mayank.societybook.ui.components.DateButton
import com.mayank.societybook.ui.components.HeroCard
import com.mayank.societybook.ui.components.HeroLabel
import com.mayank.societybook.ui.components.InfoRow
import com.mayank.societybook.ui.components.ItemRow
import com.mayank.societybook.ui.components.ListCard
import com.mayank.societybook.ui.components.MoneyField
import com.mayank.societybook.ui.components.MonthSwitcher
import com.mayank.societybook.ui.components.TabScaffold
import com.mayank.societybook.ui.components.TextInput
import com.mayank.societybook.ui.labelRes
import com.mayank.societybook.util.Dates

@Composable
fun ExpensesScreen(vm: ExpensesViewModel, outer: PaddingValues) {
    val s by vm.state.collectAsStateWithLifecycle()
    var edit by remember { mutableStateOf<Expense?>(null) }
    var adding by remember { mutableStateOf(false) }
    TabScaffold(
        stringResource(R.string.tab_expenses), outer,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_expense)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("expenses"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.spent_in, Dates.month(s.month)))
                        AmountText(s.total, MaterialTheme.typography.displaySmall, Color.White)
                    }
                }
            }
            if (s.byCategory.isNotEmpty()) item {
                CardBox { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { s.byCategory.forEach { (c, v) -> InfoRow(c.emoji + " " + stringResource(c.labelRes()), Money.format(v)) } } }
            }
            if (s.list.isEmpty()) item { CardBox { Text(stringResource(R.string.no_expenses), style = MaterialTheme.typography.bodyLarge) } }
            else item {
                ListCard(s.list) { e ->
                    ItemRow(e.category.emoji, 0xFF5D4037, stringResource(e.category.labelRes()) + (if (e.paidTo.isNotBlank()) " · " + e.paidTo else ""),
                        Dates.date(e.date) + " · " + stringResource(e.mode.labelRes()) + (if (e.note.isNotBlank()) " · " + e.note else ""),
                        onClick = { edit = e }, modifier = Modifier.testTag("expense_${e.id}")) { Text(Money.format(e.amountPaise), style = MaterialTheme.typography.titleSmall) }
                }
            }
        }
    }
    if (adding || edit != null) ExpenseDialog(edit, s, { adding = false; edit = null }, onDelete = edit?.let { e -> { vm.delete(e) } }) { d, c, a, p, m, n -> vm.save(edit, d, c, a, p, m, n) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpenseDialog(
    existing: Expense?, s: ExpensesState, onDismiss: () -> Unit, onDelete: (() -> Unit)?,
    onSave: (java.time.LocalDate, Category, String, String, PayMode, String) -> Boolean,
) {
    var date by remember { mutableStateOf(existing?.date ?: s.today) }
    var cat by remember { mutableStateOf(existing?.category ?: Category.SECURITY) }
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) }.orEmpty()) }
    var paidTo by remember { mutableStateOf(existing?.paidTo.orEmpty()) }
    var mode by remember { mutableStateOf(existing?.mode ?: PayMode.CASH) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_expense else R.string.expense_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(Category.entries, cat, { it.emoji + " " + stringResource(it.labelRes()) }, { cat = it }) { "cat_${it.code}" }
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("exp_amount"))
                TextInput(paidTo, { paidTo = it }, stringResource(R.string.field_paid_to), max = Validation.NAME_MAX, placeholder = stringResource(R.string.field_paid_to_hint))
                if (s.payees.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { s.payees.forEach { p -> AssistChip(onClick = { paidTo = p }, label = { Text(p) }) } }
                ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "em_${it.code}" }
                DateButton(date, s.today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_date))
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.field_expense_note_hint))
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(date, cat, amount, paidTo, mode, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("exp_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
