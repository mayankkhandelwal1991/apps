package com.mayank.dukaanos.ui.screens.stock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.Money
import com.mayank.dukaanos.domain.MoveKind
import com.mayank.dukaanos.domain.Qty
import com.mayank.dukaanos.domain.StockMove
import com.mayank.dukaanos.domain.Validation
import com.mayank.dukaanos.ui.ProductViewModel
import com.mayank.dukaanos.ui.components.CardBox
import com.mayank.dukaanos.ui.components.ConfirmDialog
import com.mayank.dukaanos.ui.components.DateButton
import com.mayank.dukaanos.ui.components.HeroCard
import com.mayank.dukaanos.ui.components.HeroLabel
import com.mayank.dukaanos.ui.components.InfoRow
import com.mayank.dukaanos.ui.components.ItemRow
import com.mayank.dukaanos.ui.components.ListCard
import com.mayank.dukaanos.ui.components.MoneyField
import com.mayank.dukaanos.ui.components.PrimaryButton
import com.mayank.dukaanos.ui.components.SectionTitle
import com.mayank.dukaanos.ui.components.SubScreen
import com.mayank.dukaanos.ui.components.TextInput
import com.mayank.dukaanos.ui.screens.sell.QtyField
import com.mayank.dukaanos.ui.unitLabel
import com.mayank.dukaanos.util.Dates
import java.time.LocalDate

@Composable
fun ProductScreen(vm: ProductViewModel, onBack: () -> Unit, onEdit: () -> Unit, onBill: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var buying by remember { mutableStateOf(false) }
    var counting by remember { mutableStateOf(false) }
    var deleteMove by remember { mutableStateOf<StockMove?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.product) { if (!s.loading && s.product == null) onBack() }
    val p = s.product
    SubScreen(
        p?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_product")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (p == null) return@SubScreen
        val u = unitLabel(p.unit)
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("product"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(stringResource(if (p.trackStock) R.string.product_in_stock else R.string.stock_not_tracked))
                    if (p.trackStock) Text(Qty.format(p.stockMilli) + " " + u, style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.product_sold_month, Qty.format(s.soldThisMonth) + " " + u, Money.format(s.salesThisMonth)),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            if (p.trackStock) {
                PrimaryButton(stringResource(R.string.action_stock_in), { buying = true }, Modifier.testTag("stock_in"))
                OutlinedButton(onClick = { counting = true }, modifier = Modifier.fillMaxWidth().testTag("count")) { Text(stringResource(R.string.action_count)) }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.field_price), Money.format(p.pricePaise) + " / " + u)
                    InfoRow(stringResource(R.string.field_cost), if (p.costPaise > 0) Money.format(p.costPaise) + " / " + u else "—")
                    if (p.costPaise > 0 && p.pricePaise > 0) InfoRow(stringResource(R.string.product_margin),
                        Money.format(p.pricePaise - p.costPaise) + " (" + ((p.pricePaise - p.costPaise) * 100 / p.pricePaise) + "%)")
                    if (p.trackStock && p.lowMilli > 0) InfoRow(stringResource(R.string.field_low), Qty.format(p.lowMilli) + " " + u)
                }
            }
            if (p.trackStock) {
                SectionTitle(stringResource(R.string.product_history))
                if (s.moves.isEmpty()) Text(stringResource(R.string.product_no_history), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(s.moves) { m ->
                    ItemRow(
                        if (m.kind == MoveKind.PURCHASE) "📥" else "🔢", if (m.kind == MoveKind.PURCHASE) 0xFF2E7D32 else 0xFF546E7A,
                        stringResource(if (m.kind == MoveKind.PURCHASE) R.string.move_purchase else R.string.move_correction) + " · " + Dates.date(m.date),
                        listOfNotNull(if (m.costPaise > 0) stringResource(R.string.move_cost, Money.format(m.costPaise)) else null, m.note.ifBlank { null }).joinToString(" · "),
                        onClick = { deleteMove = m },
                    ) { Text((if (m.qtyMilli > 0) "+" else "") + Qty.format(m.qtyMilli) + " " + u, style = MaterialTheme.typography.titleSmall) }
                }
            }
            if (s.sales.isNotEmpty()) {
                SectionTitle(stringResource(R.string.product_sales))
                ListCard(s.sales) { sale ->
                    ItemRow("🧾", 0xFFC2410C, stringResource(R.string.bill_title, sale.number), Dates.date(sale.date) + " · " + Qty.format(sale.qtyMilli) + " " + u,
                        onClick = { onBill(sale.billId) }) { Text(Money.format(sale.amount), style = MaterialTheme.typography.titleSmall) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (buying && p != null) StockInDialog(unitLabel(p.unit), p.costPaise, s.today, { buying = false }) { q, c, d, n -> vm.stockIn(q, c, d, n) }
    if (counting && p != null) CountDialog(unitLabel(p.unit), p.stockMilli, { counting = false }) { q, n -> vm.count(q, n) }
    deleteMove?.let { m ->
        ConfirmDialog(stringResource(R.string.delete_move_title), stringResource(R.string.delete_move_body), stringResource(R.string.action_delete),
            onConfirm = { vm.deleteMove(m) }, onDismiss = { deleteMove = null })
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_product_title), stringResource(R.string.delete_product_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteProduct() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun StockInDialog(unit: String, lastCost: Long, today: LocalDate, onDismiss: () -> Unit, onSave: (String, String, LocalDate, String) -> Boolean) {
    var qty by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf(if (lastCost > 0) Money.toEditable(lastCost) else "") }
    var date by remember { mutableStateOf(today) }
    var note by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_stock_in)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QtyField(qty, { qty = it; invalid = false }, stringResource(R.string.field_qty_bought) + " ($unit)", modifier = Modifier.testTag("in_qty"))
                MoneyField(cost, { cost = it; invalid = false }, stringResource(R.string.field_cost_each), supporting = stringResource(R.string.field_cost_hint))
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.field_supplier), max = Validation.NOTE_MAX)
                if (invalid) Text(stringResource(R.string.error_qty), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(qty, cost, date, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("in_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun CountDialog(unit: String, current: Long, onDismiss: () -> Unit, onSave: (String, String) -> Boolean) {
    var qty by remember { mutableStateOf(Qty.toEditable(current.coerceAtLeast(0))) }
    var note by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_count)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.count_body), style = MaterialTheme.typography.bodyMedium)
                QtyField(qty, { qty = it; invalid = false }, stringResource(R.string.field_counted) + " ($unit)", modifier = Modifier.testTag("count_qty"))
                TextInput(note, { note = it }, stringResource(R.string.field_reason), max = Validation.NOTE_MAX)
                if (invalid) Text(stringResource(R.string.error_qty), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(qty, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("count_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

