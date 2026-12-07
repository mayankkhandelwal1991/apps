package com.mayank.shaadiplanner.ui.screens.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.domain.Money
import com.mayank.shaadiplanner.domain.Validation
import com.mayank.shaadiplanner.domain.Vendor
import com.mayank.shaadiplanner.domain.VendorCat
import com.mayank.shaadiplanner.domain.VendorPayment
import com.mayank.shaadiplanner.ui.BudgetViewModel
import com.mayank.shaadiplanner.ui.VendorViewModel
import com.mayank.shaadiplanner.ui.components.AmountText
import com.mayank.shaadiplanner.ui.components.CardBox
import com.mayank.shaadiplanner.ui.components.ChoiceChips
import com.mayank.shaadiplanner.ui.components.ConfirmDialog
import com.mayank.shaadiplanner.ui.components.DateButton
import com.mayank.shaadiplanner.ui.components.EmptyState
import com.mayank.shaadiplanner.ui.components.HeroCard
import com.mayank.shaadiplanner.ui.components.HeroLabel
import com.mayank.shaadiplanner.ui.components.InfoRow
import com.mayank.shaadiplanner.ui.components.ItemRow
import com.mayank.shaadiplanner.ui.components.ListCard
import com.mayank.shaadiplanner.ui.components.MoneyField
import com.mayank.shaadiplanner.ui.components.PrimaryButton
import com.mayank.shaadiplanner.ui.components.SectionTitle
import com.mayank.shaadiplanner.ui.components.ShareBar
import com.mayank.shaadiplanner.ui.components.SubScreen
import com.mayank.shaadiplanner.ui.components.TabScaffold
import com.mayank.shaadiplanner.ui.components.TextInput
import com.mayank.shaadiplanner.ui.components.dial
import com.mayank.shaadiplanner.ui.labelRes
import com.mayank.shaadiplanner.ui.screens.OptionalDate
import com.mayank.shaadiplanner.ui.screens.dueLine
import com.mayank.shaadiplanner.ui.theme.LocalMoneyColors
import com.mayank.shaadiplanner.util.Dates
import java.time.LocalDate

@Composable
fun BudgetScreen(vm: BudgetViewModel, outer: PaddingValues, onVendor: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var adding by remember { mutableStateOf(false) }
    TabScaffold(
        stringResource(R.string.tab_budget), outer,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_vendor)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("budget"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            val b = s.budget
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.budget_to_pay))
                        AmountText(b.balance, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.budget_line, Money.format(b.committed), Money.format(b.paid)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        if (b.budget > 0) {
                            Spacer(Modifier.height(8.dp))
                            ShareBar(b.committed.toFloat() / b.budget, Color.White, track = Color.White.copy(alpha = 0.25f))
                            Spacer(Modifier.height(4.dp))
                            Text(if (b.left >= 0) stringResource(R.string.budget_left_of, Money.format(b.left), Money.format(b.budget)) else stringResource(R.string.budget_over, Money.format(-b.left)),
                                style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                }
            }
            if (s.cards.isEmpty()) {
                item { EmptyState("💐", stringResource(R.string.vendors_empty_title), stringResource(R.string.vendors_empty_body)) }
                return@LazyColumn
            }
            if (s.byCategory.size > 1) item {
                CardBox { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { s.byCategory.forEach { (c, v) -> InfoRow(c.emoji + " " + stringResource(c.labelRes()), Money.format(v)) } } }
            }
            item { SectionTitle(stringResource(R.string.vendors)) }
            item {
                ListCard(s.cards) { c ->
                    val v = c.vendor
                    val sub = listOfNotNull(stringResource(v.category.labelRes()),
                        if (c.balance > 0) v.dueDate?.let { dueLine(it, s.today) } else stringResource(R.string.fully_paid)).joinToString(" · ")
                    ItemRow(v.category.emoji, 0xFFAD1457, v.name, sub, onClick = { onVendor(v.id) }, modifier = Modifier.testTag("vendor_${v.id}")) {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Text(Money.format(maxOf(v.agreedPaise, c.paid)), style = MaterialTheme.typography.titleSmall)
                            if (c.balance > 0) Text(stringResource(R.string.balance_short, Money.format(c.balance)), style = MaterialTheme.typography.labelSmall, color = mc.warning)
                        }
                    }
                }
            }
        }
    }
    if (adding) VendorDialog(null, s.today, { adding = false }) { n, c, p, a, d, note -> vm.add(n, c, p, a, d, note, onVendor) }
}

@Composable
fun VendorScreen(vm: VendorViewModel, onBack: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var edit by remember { mutableStateOf(false) }
    var pay by remember { mutableStateOf<VendorPayment?>(null) }
    var adding by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.vendor?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = { edit = true }, modifier = Modifier.testTag("edit_vendor")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val v = c.vendor
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroCard {
                Column {
                    HeroLabel(v.category.emoji + " " + stringResource(v.category.labelRes()))
                    Text(if (c.balance > 0) stringResource(R.string.balance_short, Money.format(c.balance)) else stringResource(R.string.fully_paid), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text(stringResource(R.string.vendor_line, Money.format(v.agreedPaise), Money.format(c.paid)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    if (c.balance > 0 && v.dueDate != null) Text(dueLine(v.dueDate, s.today), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_add_payment), { adding = true }, Modifier.testTag("add_payment"))
            if (v.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, v.phone) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_call) + " " + v.phone) }
            if (v.note.isNotBlank()) CardBox { Text(v.note) }
            SectionTitle(stringResource(R.string.payments))
            if (s.payments.isEmpty()) Text(stringResource(R.string.no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.payments) { p ->
                ItemRow("💸", 0xFF2E7D32, Money.format(p.amountPaise), Dates.date(p.date) + (if (p.note.isNotBlank()) " · " + p.note else ""), onClick = { pay = p })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (c != null && edit) VendorDialog(c.vendor, s.today, { edit = false }) { n, cat, p, a, d, note -> vm.save(n, cat, p, a, d, note) }
    if (c != null && (adding || pay != null)) {
        val p = pay
        var amount by remember(p) { mutableStateOf(p?.let { Money.toEditable(it.amountPaise) } ?: c.balance.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
        var date by remember(p) { mutableStateOf(p?.date ?: s.today) }
        var note by remember(p) { mutableStateOf(p?.note.orEmpty()) }
        var invalid by remember(p) { mutableStateOf(false) }
        val close = { adding = false; pay = null }
        AlertDialog(
            onDismissRequest = close,
            title = { Text(stringResource(if (p == null) R.string.action_add_payment else R.string.payment_edit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                        supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("pay_amount"))
                    DateButton(date, s.today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_paid_on))
                    TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.field_payment_note_hint))
                }
            },
            confirmButton = { TextButton(onClick = { if (vm.savePayment(p, amount, date, note)) close() else invalid = true }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
            dismissButton = {
                Row {
                    if (p != null) TextButton(onClick = { vm.deletePayment(p); close() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                    TextButton(onClick = close) { Text(stringResource(R.string.action_cancel)) }
                }
            },
        )
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_vendor_title), stringResource(R.string.delete_vendor_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun VendorDialog(existing: Vendor?, today: LocalDate, onDismiss: () -> Unit, onSave: (String, VendorCat, String, String, LocalDate?, String) -> Boolean) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var cat by remember { mutableStateOf(existing?.category ?: VendorCat.VENUE) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var agreed by remember { mutableStateOf(existing?.agreedPaise?.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var due by remember { mutableStateOf(existing?.dueDate) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_vendor else R.string.vendor_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(VendorCat.entries, cat, { it.emoji + " " + stringResource(it.labelRes()) }, { cat = it }) { "vc_${it.code}" }
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_vendor_name), max = Validation.NAME_MAX,
                    placeholder = stringResource(R.string.field_vendor_name_hint), modifier = Modifier.testTag("vendor_name"))
                MoneyField(agreed, { agreed = it; invalid = false }, stringResource(R.string.field_agreed), supporting = stringResource(R.string.field_agreed_hint), modifier = Modifier.testTag("vendor_agreed"))
                OptionalDate(due, today, stringResource(R.string.field_balance_due)) { due = it }
                OutlinedTextField(phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18); invalid = false }, singleLine = true,
                    label = { Text(stringResource(R.string.field_phone)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_vendor_note_hint))
                if (invalid) Text(stringResource(R.string.error_vendor), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(name, cat, phone, agreed, due, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("vendor_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
