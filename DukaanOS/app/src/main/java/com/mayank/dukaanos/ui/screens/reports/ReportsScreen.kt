package com.mayank.dukaanos.ui.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.Expense
import com.mayank.dukaanos.domain.ExpenseKind
import com.mayank.dukaanos.domain.Money
import com.mayank.dukaanos.domain.PayMode
import com.mayank.dukaanos.domain.Validation
import com.mayank.dukaanos.ui.ReportsViewModel
import com.mayank.dukaanos.ui.components.AmountText
import com.mayank.dukaanos.ui.components.CardBox
import com.mayank.dukaanos.ui.components.ChoiceChips
import com.mayank.dukaanos.ui.components.DateButton
import com.mayank.dukaanos.ui.components.HeroCard
import com.mayank.dukaanos.ui.components.HeroLabel
import com.mayank.dukaanos.ui.components.InfoRow
import com.mayank.dukaanos.ui.components.ItemRow
import com.mayank.dukaanos.ui.components.ListCard
import com.mayank.dukaanos.ui.components.MoneyField
import com.mayank.dukaanos.ui.components.MonthSwitcher
import com.mayank.dukaanos.ui.components.SectionTitle
import com.mayank.dukaanos.ui.components.ShareBar
import com.mayank.dukaanos.ui.components.TabScaffold
import com.mayank.dukaanos.ui.components.TextInput
import com.mayank.dukaanos.ui.labelRes
import com.mayank.dukaanos.util.Dates
import java.time.LocalDate

@Composable
fun ReportsScreen(vm: ReportsViewModel, outer: PaddingValues, onBill: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var expense by remember { mutableStateOf<Pair<Boolean, Expense?>?>(null) }   // (open, editing)
    var showAllBills by remember { mutableStateOf(false) }
    TabScaffold(
        stringResource(R.string.tab_reports), outer,
        fab = { ExtendedFloatingActionButton(onClick = { expense = true to null }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_expense)) }, modifier = Modifier.testTag("fab_expense")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("reports"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val p = s.period ?: return@LazyColumn
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.rep_net))
                        AmountText(p.net, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.rep_sales_bills, Money.format(p.sales), p.bills), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow(stringResource(R.string.rep_sales), Money.format(p.sales))
                        InfoRow(stringResource(R.string.rep_cost), "− " + Money.format(p.cost))
                        InfoRow(stringResource(R.string.rep_gross), Money.format(p.gross))
                        InfoRow(stringResource(R.string.rep_expenses), "− " + Money.format(p.expenses))
                        InfoRow(stringResource(R.string.rep_net), Money.format(p.net))
                        if (p.discounts > 0) InfoRow(stringResource(R.string.rep_discounts), Money.format(p.discounts))
                        if (p.unknownCost) Text(stringResource(R.string.rep_unknown_cost), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            s.todayPeriod?.takeIf { s.month == java.time.YearMonth.from(s.today) }?.let { t ->
                item { InfoCard(stringResource(R.string.rep_today), stringResource(R.string.rep_today_value, Money.format(t.sales), t.bills, Money.format(t.gross))) }
            }
            if (p.sales > 0) {
                item { SectionTitle(stringResource(R.string.rep_by_mode)) }
                item {
                    CardBox {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PayMode.entries.filter { (p.byMode[it] ?: 0) > 0 }.forEach { m ->
                                val v = p.byMode[m] ?: 0
                                Column {
                                    InfoRow(m.emoji + " " + stringResource(m.labelRes()), Money.format(v))
                                    ShareBar(v.toFloat() / p.sales, Color(m.color))
                                }
                            }
                        }
                    }
                }
                item { SectionTitle(stringResource(R.string.rep_top)) }
                item {
                    CardBox {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { p.top.forEachIndexed { i, (n, v) -> InfoRow("${i + 1}. $n", Money.format(v)) } }
                    }
                }
            }
            if (s.credit.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.rep_credit)) }
                item {
                    ListCard(s.credit) { b ->
                        ItemRow("📒", 0xFFE4572E, b.bill.customer.ifBlank { stringResource(R.string.bill_title, b.bill.number) },
                            stringResource(R.string.bill_title, b.bill.number) + " · " + Dates.date(b.bill.date), onClick = { onBill(b.bill.id) }) {
                            Text(Money.format(b.total), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.rep_expense_list)) }
            item {
                if (s.expenses.isEmpty()) Text(stringResource(R.string.rep_no_expenses), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(s.expenses) { e ->
                    ItemRow(e.kind.emoji, e.kind.color, stringResource(e.kind.labelRes()), listOfNotNull(Dates.date(e.date), e.note.ifBlank { null }).joinToString(" · "),
                        onClick = { expense = true to e }) { Text(Money.format(e.amountPaise), style = MaterialTheme.typography.titleSmall) }
                }
            }
            item { SectionTitle(stringResource(R.string.rep_bills)) }
            item {
                if (s.bills.isEmpty()) Text(stringResource(R.string.rep_no_bills), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(if (showAllBills) s.bills else s.bills.take(15)) { b ->
                    ItemRow(b.bill.mode.emoji, b.bill.mode.color, stringResource(R.string.bill_title, b.bill.number) + (if (b.bill.customer.isNotBlank()) " · " + b.bill.customer else ""),
                        Dates.date(b.bill.date) + " · " + b.items.size + " " + stringResource(R.string.rep_items), onClick = { onBill(b.bill.id) }) {
                        Text(Money.format(b.total), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            if (!showAllBills && s.bills.size > 15) item { TextButton(onClick = { showAllBills = true }) { Text(stringResource(R.string.action_show_all, s.bills.size)) } }
        }
    }
    expense?.let { (_, e) ->
        ExpenseDialog(e, s.today, { expense = null }, onDelete = e?.let { x -> { vm.deleteExpense(x) } }) { k, a, d, n -> vm.saveExpense(e, k, a, d, n) }
    }
}

@Composable
private fun InfoCard(title: String, body: String) = CardBox {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("📅", style = MaterialTheme.typography.titleLarge); Spacer(Modifier.width(12.dp))
        Column { Text(title, style = MaterialTheme.typography.titleSmall); Text(body, style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun ExpenseDialog(existing: Expense?, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (ExpenseKind, String, LocalDate, String) -> Boolean) {
    var kind by remember { mutableStateOf(existing?.kind ?: ExpenseKind.OTHER) }
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) }.orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_expense else R.string.expense_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(ExpenseKind.entries, kind, { it.emoji + " " + stringResource(it.labelRes()) }, { kind = it }) { "ex_${it.code}" }
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("ex_amount"))
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(kind, amount, date, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("ex_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
