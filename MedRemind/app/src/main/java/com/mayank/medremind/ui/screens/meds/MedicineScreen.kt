package com.mayank.medremind.ui.screens.meds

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.medremind.R
import com.mayank.medremind.domain.DoseStatus
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.ui.MedicineViewModel
import com.mayank.medremind.ui.components.CardBox
import com.mayank.medremind.ui.components.ConfirmDialog
import com.mayank.medremind.ui.components.HeroCard
import com.mayank.medremind.ui.components.HeroLabel
import com.mayank.medremind.ui.components.InfoRow
import com.mayank.medremind.ui.components.ItemRow
import com.mayank.medremind.ui.components.ListCard
import com.mayank.medremind.ui.components.NumberField
import com.mayank.medremind.ui.components.PrimaryButton
import com.mayank.medremind.ui.components.SectionTitle
import com.mayank.medremind.ui.components.SubScreen
import com.mayank.medremind.ui.components.shareText
import com.mayank.medremind.ui.doseText
import com.mayank.medremind.ui.labelRes
import com.mayank.medremind.ui.qtyText
import com.mayank.medremind.ui.screens.family.daysText
import com.mayank.medremind.ui.theme.LocalMoneyColors
import com.mayank.medremind.util.Dates

@Composable
fun MedicineScreen(vm: MedicineViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var confirmDelete by remember { mutableStateOf(false) }
    var addStock by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.medicine) { if (!s.loading && s.medicine == null) onBack() }
    val m = s.medicine
    SubScreen(
        m?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_medicine")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (m == null) return@SubScreen
        val off = m.paused || m.finished(s.today)
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("medicine"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(listOfNotNull(s.person?.let { "${it.emoji} ${it.name}" }, stringResource(m.form.labelRes())).joinToString(" · "))
                    Text(doseText(ctx, m), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(timesText(m) + " · " + daysText(m.days), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    when {
                        m.paused -> Text(stringResource(R.string.paused), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        m.finished(s.today) -> Text(stringResource(R.string.course_done), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            if (m.stock != null) CardBox(Modifier.testTag("stock")) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.stock_left), qtyText(ctx, m.form, m.stock))
                    m.daysLeft?.let { InfoRow(stringResource(R.string.stock_lasts), pluralDays(it)) }
                    if (m.lowStock && !off) Text(stringResource(R.string.stock_low_hint), style = MaterialTheme.typography.bodySmall, color = mc.expense)
                    PrimaryButton(stringResource(R.string.action_add_stock), { addStock = true }, Modifier.testTag("add_stock"))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { vm.setPaused(!m.paused) }, modifier = Modifier.weight(1f).testTag("pause")) {
                    Text(stringResource(if (m.paused) R.string.action_resume else R.string.action_pause))
                }
                OutlinedButton(onClick = { shareText(ctx, shareLine(ctx, m, s.person?.name)) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_share)) }
            }
            if (!m.finished(s.today) && m.end == null) OutlinedButton(onClick = { vm.finishCourse() }, modifier = Modifier.fillMaxWidth().testTag("stop")) { Text(stringResource(R.string.action_stop)) }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.field_food), stringResource(m.food.labelRes()))
                    InfoRow(stringResource(R.string.started_on), Dates.date(m.start))
                    InfoRow(stringResource(R.string.ends_on), m.end?.let(Dates::date) ?: stringResource(R.string.ongoing))
                    if (m.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), m.note)
                }
            }
            SectionTitle(stringResource(R.string.last_14_days) + (s.adherence?.let { " · $it%" } ?: ""))
            if (s.days.isEmpty()) Text(stringResource(R.string.no_history), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.days) { (d, taken, planned) ->
                val (emoji, color) = when { planned == 0 -> "➖" to 0xFF78909C; taken >= planned -> "✅" to 0xFF2E7D32; taken > 0 -> "🟡" to 0xFFEF6C00; else -> "⚠️" to 0xFFC62828 }
                val skipped = s.logs.count { it.date == d && it.status == DoseStatus.SKIPPED }
                ItemRow(emoji, color, Dates.dayLabel(d), stringResource(R.string.day_line, taken, planned) + if (skipped > 0) " · " + stringResource(R.string.day_skipped, skipped) else "")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (addStock && m != null) StockDialog(m, { addStock = false }) { vm.addStock(it) }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_medicine_title), stringResource(R.string.delete_medicine_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun pluralDays(n: Int): String = LocalContext.current.resources.getQuantityString(R.plurals.days_n, n, n)

private fun shareLine(ctx: android.content.Context, m: Medicine, person: String?): String =
    listOfNotNull(person, m.name, doseText(ctx, m), m.times.joinToString(", ") { Dates.time(java.time.LocalTime.of(it / 60, it % 60)) }, m.note.ifBlank { null }).joinToString(" · ")

@Composable
private fun StockDialog(m: Medicine, onDismiss: () -> Unit, onAdd: (String) -> Boolean) {
    val ctx = LocalContext.current
    var qty by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_add_stock)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.stock_add_hint, qtyText(ctx, m.form, m.stock ?: 0)), style = MaterialTheme.typography.bodyMedium)
                NumberField(qty, { qty = it; invalid = false }, stringResource(R.string.field_quantity), maxDigits = 5, isError = invalid, modifier = Modifier.testTag("stock_qty"))
            }
        },
        confirmButton = { TextButton(onClick = { if (onAdd(qty)) onDismiss() else invalid = true }, modifier = Modifier.testTag("stock_save")) { Text(stringResource(R.string.action_add)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
