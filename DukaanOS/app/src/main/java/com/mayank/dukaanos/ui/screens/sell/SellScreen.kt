package com.mayank.dukaanos.ui.screens.sell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.Money
import com.mayank.dukaanos.domain.PayMode
import com.mayank.dukaanos.domain.Qty
import com.mayank.dukaanos.ui.CartLine
import com.mayank.dukaanos.ui.SellViewModel
import com.mayank.dukaanos.ui.components.AmountText
import com.mayank.dukaanos.ui.components.CardBox
import com.mayank.dukaanos.ui.components.ChoiceChips
import com.mayank.dukaanos.ui.components.EmptyState
import com.mayank.dukaanos.ui.components.HeroCard
import com.mayank.dukaanos.ui.components.HeroLabel
import com.mayank.dukaanos.ui.components.ItemRow
import com.mayank.dukaanos.ui.components.ListCard
import com.mayank.dukaanos.ui.components.MoneyField
import com.mayank.dukaanos.ui.components.NotificationNudge
import com.mayank.dukaanos.ui.components.PrimaryButton
import com.mayank.dukaanos.ui.components.SectionTitle
import com.mayank.dukaanos.ui.components.TabScaffold
import com.mayank.dukaanos.ui.components.TextInput
import com.mayank.dukaanos.ui.labelRes
import com.mayank.dukaanos.ui.theme.LocalMoneyColors
import com.mayank.dukaanos.ui.unitLabel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellScreen(vm: SellViewModel, outer: PaddingValues, onAddProduct: () -> Unit, onBill: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val needsName by vm.creditNeedsName.collectAsStateWithLifecycle()
    var custom by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CartLine?>(null) }
    LaunchedEffect(saved) { saved?.let { vm.consumeSaved(); onBill(it) } }
    val mc = LocalMoneyColors.current

    TabScaffold(stringResource(R.string.tab_sell), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("sell"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { NotificationNudge(s.remindersOn) }
            s.today?.let { t ->
                item {
                    HeroCard {
                        Column {
                            HeroLabel(stringResource(R.string.sell_today))
                            AmountText(t.sales, MaterialTheme.typography.headlineMedium, Color.White)
                            Text(stringResource(R.string.sell_today_bills, t.bills, Money.format(t.gross)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                    }
                }
            }
            if (!s.hasProducts && s.cart.isEmpty()) item {
                EmptyState("📦", stringResource(R.string.sell_empty_title), stringResource(R.string.sell_empty_body)) {
                    PrimaryButton(stringResource(R.string.action_add_product), onAddProduct, Modifier.testTag("add_first"))
                }
            }
            if (s.hasProducts) item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.sell_search)) }, modifier = Modifier.fillMaxWidth().testTag("sell_search"),
                )
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.picks.forEach { p ->
                        AssistChip(
                            onClick = { vm.add(p) }, modifier = Modifier.testTag("pick_${p.id}"),
                            label = { Text(p.name + " · " + Money.format(p.pricePaise), maxLines = 1) },
                        )
                    }
                    AssistChip(onClick = { custom = true }, label = { Text(stringResource(R.string.sell_custom)) }, modifier = Modifier.testTag("pick_custom"))
                }
            }
            if (s.cart.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.sell_cart)) { TextButton(onClick = vm::clear) { Text(stringResource(R.string.action_clear)) } } }
                item {
                    ListCard(s.cart) { l ->
                        val short = s.short(l)
                        ItemRow(
                            "🛒", 0xFFC2410C, l.name,
                            Qty.format(l.qtyMilli) + " " + unitLabel(l.unit) + " × " + Money.format(l.pricePaise) + (if (short) " · " + stringResource(R.string.sell_short) else ""),
                            subtitleColor = if (short) mc.warning else Color.Unspecified, onClick = { editing = l }, modifier = Modifier.testTag("line_${l.key}"),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { vm.step(l.key, false) }, modifier = Modifier.testTag("minus_${l.key}")) { Text("−", style = MaterialTheme.typography.titleLarge) }
                                Text(Money.format(l.amount), style = MaterialTheme.typography.titleSmall)
                                IconButton(onClick = { vm.step(l.key, true) }, modifier = Modifier.testTag("plus_${l.key}")) { Text("+", style = MaterialTheme.typography.titleLarge) }
                            }
                        }
                    }
                }
                item {
                    CardBox {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.sell_payment), style = MaterialTheme.typography.titleSmall)
                            ChoiceChips(PayMode.entries, s.form.mode, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setMode) { "mode_${it.code}" }
                            TextInput(s.form.customer, vm::setCustomer, stringResource(if (s.form.mode == PayMode.CREDIT) R.string.field_customer_required else R.string.field_customer))
                            if (needsName && s.form.mode == PayMode.CREDIT && s.form.customer.isBlank())
                                Text(stringResource(R.string.sell_credit_name), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            OutlinedTextField(
                                value = s.form.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.form.phoneError,
                                label = { Text(stringResource(R.string.field_phone_optional)) },
                                supportingText = if (s.form.phoneError) { { Text(stringResource(R.string.error_phone)) } } else null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
                            )
                            MoneyField(s.form.discount, vm::setDiscount, stringResource(R.string.field_discount), isError = s.form.discountError,
                                supporting = if (s.form.discountError) stringResource(R.string.error_discount) else null)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                Text(stringResource(R.string.sell_total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                AmountText(s.total, MaterialTheme.typography.headlineSmall)
                            }
                            PrimaryButton(stringResource(R.string.action_save_bill), vm::save, Modifier.testTag("save_bill"))
                        }
                    }
                }
            } else if (s.hasProducts) item {
                Text(stringResource(R.string.sell_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (custom) CustomItemDialog({ custom = false }) { n, p, q -> vm.addCustom(n, p, q) }
    editing?.let { l -> LineDialog(l, { editing = null }, onRemove = { vm.remove(l.key) }) { q, p -> vm.editLine(l.key, q, p) } }
}

@Composable
private fun CustomItemDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Boolean) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sell_custom_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_item_name), max = 40)
                MoneyField(price, { price = it; invalid = false }, stringResource(R.string.field_price_each))
                QtyField(qty, { qty = it; invalid = false }, stringResource(R.string.field_qty))
                if (invalid) Text(stringResource(R.string.error_item), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onAdd(name, price, qty)) onDismiss() else invalid = true }, modifier = Modifier.testTag("custom_add")) { Text(stringResource(R.string.action_add)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun LineDialog(l: CartLine, onDismiss: () -> Unit, onRemove: () -> Unit, onSave: (String, String) -> Boolean) {
    var qty by remember { mutableStateOf(Qty.toEditable(l.qtyMilli)) }
    var price by remember { mutableStateOf(Money.toEditable(l.pricePaise)) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(l.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QtyField(qty, { qty = it; invalid = false }, stringResource(R.string.field_qty) + " (" + unitLabel(l.unit) + ")")
                MoneyField(price, { price = it; invalid = false }, stringResource(R.string.field_price_each))
                if (invalid) Text(stringResource(R.string.error_item), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(qty, price)) onDismiss() else invalid = true }, modifier = Modifier.testTag("line_save")) { Text(stringResource(R.string.action_ok)) } },
        dismissButton = {
            Row {
                TextButton(onClick = { onRemove(); onDismiss() }) { Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

/** Quantity with up to 3 decimals (0.25 kg). */
@Composable
fun QtyField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, isError: Boolean = false, supporting: String? = null) {
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.filter { c -> c.isDigit() || c == '.' }.take(12)) }, label = { Text(label) }, singleLine = true,
        isError = isError, supportingText = supporting?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = modifier.fillMaxWidth(),
    )
}
