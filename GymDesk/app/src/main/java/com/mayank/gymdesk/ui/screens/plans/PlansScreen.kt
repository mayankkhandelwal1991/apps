package com.mayank.gymdesk.ui.screens.plans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.Money
import com.mayank.gymdesk.domain.Plan
import com.mayank.gymdesk.domain.Validation
import com.mayank.gymdesk.ui.PlansViewModel
import com.mayank.gymdesk.ui.components.ChoiceChips
import com.mayank.gymdesk.ui.components.EmptyState
import com.mayank.gymdesk.ui.components.ItemRow
import com.mayank.gymdesk.ui.components.ListCard
import com.mayank.gymdesk.ui.components.MoneyField
import com.mayank.gymdesk.ui.components.NumberField
import com.mayank.gymdesk.ui.components.SectionTitle
import com.mayank.gymdesk.ui.components.SubScreen
import com.mayank.gymdesk.ui.components.TextInput
import com.mayank.gymdesk.ui.lengthText

/** Ready-made plan lengths offered when adding a plan; "Days" for drop-in or trial plans. */
private val LENGTHS = listOf(1, 3, 6, 12, 0)

@Composable
fun PlansScreen(vm: PlansViewModel, onBack: () -> Unit) {
    val plans by vm.plans.collectAsStateWithLifecycle()
    var edit by remember { mutableStateOf<Plan?>(null) }
    var adding by remember { mutableStateOf(false) }
    SubScreen(
        stringResource(R.string.plans_title), onBack,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_plan)) }, modifier = Modifier.testTag("add_plan")) },
    ) { pad ->
        val l = plans ?: return@SubScreen
        LazyColumn(
            Modifier.fillMaxSize().testTag("plans_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (l.isEmpty()) item { EmptyState("🗓️", stringResource(R.string.plans_empty_title), stringResource(R.string.plans_empty_body)) }
            val active = l.filter { !it.archived }; val old = l.filter { it.archived }
            if (active.isNotEmpty()) item { ListCard(active) { p -> PlanRow(p) { edit = p } } }
            if (old.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.plans_archived)) }
                item { ListCard(old) { p -> PlanRow(p) { edit = p } } }
            }
            item { Text(stringResource(R.string.plans_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
    if (adding || edit != null) PlanDialog(edit, { adding = false; edit = null }, vm)
}

@Composable
private fun PlanRow(p: Plan, onClick: () -> Unit) {
    ItemRow("🗓️", if (p.archived) 0xFF78909C else 0xFF283593, p.name, p.lengthText(), onClick = onClick, modifier = Modifier.testTag("plan_${p.id}")) {
        Text(Money.format(p.pricePaise), style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun PlanDialog(existing: Plan?, onDismiss: () -> Unit, vm: PlansViewModel) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var months by remember { mutableStateOf(existing?.months ?: 1) }
    var days by remember { mutableStateOf(existing?.days?.takeIf { it > 0 }?.toString() ?: "") }
    var price by remember { mutableStateOf(existing?.let { Money.toEditable(it.pricePaise) }.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    val lengthLabel: @Composable (Int) -> String = { m ->
        when (m) { 0 -> stringResource(R.string.length_days); 1 -> stringResource(R.string.length_1); 3 -> stringResource(R.string.length_3); 6 -> stringResource(R.string.length_6); else -> stringResource(R.string.length_12) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_plan else R.string.plan_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(LENGTHS, if (months in LENGTHS) months else 1, lengthLabel, {
                    months = it
                    if (name.isBlank() || name in LENGTHS.map { m -> ctxName(ctx, m) }) name = ctxName(ctx, it)
                    invalid = false
                }) { "len_$it" }
                if (months == 0) NumberField(days, { days = it; invalid = false }, stringResource(R.string.field_days_count), maxDigits = 4, modifier = Modifier.testTag("plan_days"))
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_plan_name), max = Validation.PLAN_MAX, placeholder = stringResource(R.string.field_plan_name_hint))
                MoneyField(price, { price = it; invalid = false }, stringResource(R.string.field_fee), isError = invalid, modifier = Modifier.testTag("plan_price"))
                if (invalid) Text(stringResource(R.string.error_plan), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (existing != null) Row {
                    TextButton(onClick = { vm.setArchived(existing, !existing.archived); onDismiss() }) {
                        Text(stringResource(if (existing.archived) R.string.action_unarchive else R.string.action_archive))
                    }
                    TextButton(onClick = { vm.delete(existing); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (vm.save(existing, name, months, days.toIntOrNull() ?: 0, price)) onDismiss() else invalid = true }, modifier = Modifier.testTag("plan_save")) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private fun ctxName(ctx: android.content.Context, m: Int): String = ctx.getString(
    when (m) { 0 -> R.string.name_trial; 1 -> R.string.name_monthly; 3 -> R.string.name_quarterly; 6 -> R.string.name_half; else -> R.string.name_yearly },
)

