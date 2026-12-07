package com.mayank.salonbook.ui.screens.customers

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.CustomerCard
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.domain.Validation
import com.mayank.salonbook.ui.CustomerViewModel
import com.mayank.salonbook.ui.CustomersViewModel
import com.mayank.salonbook.ui.components.CardBox
import com.mayank.salonbook.ui.components.ConfirmDialog
import com.mayank.salonbook.ui.components.EmptyState
import com.mayank.salonbook.ui.components.HeroCard
import com.mayank.salonbook.ui.components.HeroLabel
import com.mayank.salonbook.ui.components.InfoRow
import com.mayank.salonbook.ui.components.ItemRow
import com.mayank.salonbook.ui.components.ListCard
import com.mayank.salonbook.ui.components.PrimaryButton
import com.mayank.salonbook.ui.components.SectionTitle
import com.mayank.salonbook.ui.components.SubScreen
import com.mayank.salonbook.ui.components.TabScaffold
import com.mayank.salonbook.ui.components.TextInput
import com.mayank.salonbook.ui.components.dial
import com.mayank.salonbook.ui.components.openWhatsApp
import com.mayank.salonbook.ui.screens.schedule.VisitRow
import com.mayank.salonbook.ui.theme.LocalMoneyColors
import com.mayank.salonbook.domain.Phone
import com.mayank.salonbook.util.Dates

@Composable
fun CustomersScreen(vm: CustomersViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_customers), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("customers"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasAny) {
                item { EmptyState("🙋", stringResource(R.string.customers_empty_title), stringResource(R.string.customers_empty_body)) }
                return@LazyColumn
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.customers_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            if (s.totalDue > 0) item { Text(stringResource(R.string.customers_total_due, Money.format(s.totalDue)), style = MaterialTheme.typography.bodyMedium, color = LocalMoneyColors.current.expense) }
            if (s.cards.isEmpty()) item { CardBox { Text(stringResource(R.string.nobody_here)) } }
            else item { ListCard(s.cards) { c -> CustomerRow(c) { onOpen(c.customer.id) } } }
        }
    }
}

@Composable
private fun CustomerRow(c: CustomerCard, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val sub = listOfNotNull(
        LocalContext.current.resources.getQuantityString(R.plurals.visits_n, c.visits, c.visits),
        c.last?.let { stringResource(R.string.last_visit, Dates.shortDate(it)) },
        c.next?.let { stringResource(R.string.next_visit, Dates.shortDate(it.date)) },
    ).joinToString(" · ")
    ItemRow("🙋", 0xFF8E24AA, c.customer.name, sub, onClick = onClick, modifier = Modifier.testTag("customer_${c.customer.id}")) {
        if (c.due > 0) Text(Money.format(c.due), style = MaterialTheme.typography.titleSmall, color = mc.expense)
    }
}

@Composable
fun CustomerScreen(vm: CustomerViewModel, onBack: () -> Unit, onBook: () -> Unit, onVisit: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var edit by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.customer?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = { edit = true }, modifier = Modifier.testTag("edit_customer")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val cu = c.customer
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("customer"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(ctx.resources.getQuantityString(R.plurals.visits_n, c.visits, c.visits) + (c.last?.let { " · " + stringResource(R.string.last_visit, Dates.shortDate(it)) } ?: ""))
                    Text(stringResource(R.string.spent_total, Money.format(c.spent)), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    if (c.due > 0) Text(stringResource(R.string.fee_due, Money.format(c.due)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_book), onBook, Modifier.testTag("book_customer"))
            if (cu.phone.isNotBlank()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dial(ctx, cu.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
                val hello = stringResource(R.string.msg_hello, cu.name.substringBefore(' '))
                Phone.international(cu.phone)?.let { n ->
                    OutlinedButton(onClick = { openWhatsApp(ctx, n, hello) }, modifier = Modifier.weight(1f)) { Text("💬 WhatsApp") }
                }
            }
            if (cu.note.isNotBlank() || cu.phone.isNotBlank()) CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (cu.phone.isNotBlank()) InfoRow(stringResource(R.string.field_phone_short), cu.phone)
                    if (cu.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), cu.note)
                    InfoRow(stringResource(R.string.customer_since), Dates.date(cu.since))
                }
            }
            SectionTitle(stringResource(R.string.visits))
            if (s.visits.isEmpty()) Text(stringResource(R.string.no_visits), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.visits) { v -> VisitRow(v, showDate = true) { onVisit(v.id) } }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (edit && c != null) EditCustomerDialog(c, { edit = false }, vm::update)
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_customer_title), stringResource(R.string.delete_customer_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun EditCustomerDialog(c: CustomerCard, onDismiss: () -> Unit, onSave: (String, String, String) -> Boolean) {
    var name by remember { mutableStateOf(c.customer.name) }
    var phone by remember { mutableStateOf(c.customer.phone) }
    var note by remember { mutableStateOf(c.customer.note) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.customer_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_name), max = Validation.NAME_MAX, modifier = Modifier.testTag("c_name"))
                OutlinedTextField(phone, { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(18); invalid = false }, singleLine = true,
                    label = { Text(stringResource(R.string.field_phone)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_customer_note_hint))
                if (invalid) Text(stringResource(R.string.error_customer), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(name, phone, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("c_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
