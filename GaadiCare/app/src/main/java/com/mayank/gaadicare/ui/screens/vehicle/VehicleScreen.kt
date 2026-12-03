package com.mayank.gaadicare.ui.screens.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.gaadicare.R
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.Money
import com.mayank.gaadicare.domain.Renewal
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.domain.Rules
import com.mayank.gaadicare.ui.VehicleViewModel
import com.mayank.gaadicare.ui.components.AmountText
import com.mayank.gaadicare.ui.components.ConfirmDialog
import com.mayank.gaadicare.ui.components.DateButton
import com.mayank.gaadicare.ui.components.HeroCard
import com.mayank.gaadicare.ui.components.HeroLabel
import com.mayank.gaadicare.ui.components.ItemRow
import com.mayank.gaadicare.ui.components.ListCard
import com.mayank.gaadicare.ui.components.MoneyField
import com.mayank.gaadicare.ui.components.NumberField
import com.mayank.gaadicare.ui.components.SectionTitle
import com.mayank.gaadicare.ui.components.SubScreen
import com.mayank.gaadicare.ui.labelRes
import com.mayank.gaadicare.ui.screens.garage.DueRow
import com.mayank.gaadicare.util.Dates
import kotlinx.coroutines.launch

private val QUICK = listOf(RenewalKind.INSURANCE, RenewalKind.PUC, RenewalKind.SERVICE, RenewalKind.ROAD_TAX)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleScreen(
    vm: VehicleViewModel, onBack: () -> Unit, onEdit: () -> Unit,
    onAddRenewal: (RenewalKind?) -> Unit, onEditRenewal: (Long) -> Unit,
    onAddLog: (LogKind?) -> Unit, onEditLog: (Long) -> Unit,
) {
    val s by vm.state.collectAsStateWithLifecycle()
    var renewing by remember { mutableStateOf<Renewal?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.vehicle) { if (!s.loading && s.vehicle == null) onBack() }
    val v = s.vehicle

    SubScreen(
        v?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_vehicle")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (v == null) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("vehicle"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(v.type.emoji + "  " + stringResource(v.type.labelRes()) + (if (v.regNumber.isNotBlank()) " · " + v.regNumber else ""))
                    Spacer(Modifier.height(6.dp))
                    Text(s.km?.let { stringResource(R.string.km_value, it) } ?: stringResource(R.string.vehicle_km_unknown), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.vehicle_spent_year, Money.format(s.spentThisYear)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    s.mileage?.let { Text(stringResource(R.string.vehicle_mileage, "%.1f".format(it.kmPerLitre)), style = MaterialTheme.typography.bodyMedium, color = Color.White) }
                }
            }
            SectionTitle(stringResource(R.string.vehicle_renewals)) {
                TextButton(onClick = { onAddRenewal(null) }, modifier = Modifier.testTag("add_renewal")) { Text("+ " + stringResource(R.string.action_add)) }
            }
            if (s.due.isEmpty()) {
                Text(stringResource(R.string.vehicle_no_renewals), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QUICK.forEach { k -> AssistChip(onClick = { onAddRenewal(k) }, label = { Text(k.emoji + " " + stringResource(k.labelRes())) }, modifier = Modifier.testTag("quick_${k.code}")) }
                }
            } else ListCard(s.due) { d ->
                DueRow(d, showVehicle = false, onClick = { onEditRenewal(d.renewal.id) }) {
                    FilledTonalButton(onClick = { renewing = d.renewal }, modifier = Modifier.testTag("renew_${d.renewal.id}")) { Text(stringResource(R.string.action_renew)) }
                }
            }
            SectionTitle(stringResource(R.string.vehicle_log)) {
                TextButton(onClick = { onAddLog(null) }, modifier = Modifier.testTag("add_log")) { Text("+ " + stringResource(R.string.action_add)) }
            }
            if (s.logs.isEmpty()) {
                Text(stringResource(R.string.vehicle_no_logs), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(LogKind.FUEL, LogKind.SERVICE, LogKind.REPAIR).forEach { k ->
                        AssistChip(onClick = { onAddLog(k) }, label = { Text(k.emoji + " " + stringResource(k.labelRes())) })
                    }
                }
            } else ListCard(s.logs.take(30)) { l ->
                ItemRow(
                    l.kind.emoji, l.kind.color, l.note.ifBlank { stringResource(l.kind.labelRes()) },
                    listOfNotNull(Dates.date(l.date), l.odometerKm?.let { stringResource(R.string.km_value, it) }, l.litres?.let { stringResource(R.string.litres_value, "%.2f".format(it)) }).joinToString(" · "),
                    onClick = { onEditLog(l.id) },
                ) { AmountText(l.amountPaise, MaterialTheme.typography.titleSmall) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    renewing?.let { r -> RenewDialog(r, s.today, s.km, onDismiss = { renewing = null }) { due, amt, km, dueKm -> vm.renew(r, due, amt, km, dueKm) } }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_vehicle_title), stringResource(R.string.delete_vehicle_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteVehicle() }, onDismiss = { confirmDelete = false },
    )
}

/** "Renewed": new due date (one interval later by default), optional amount paid and odometer. */
@Composable
private fun RenewDialog(r: Renewal, today: java.time.LocalDate, km: Long?, onDismiss: () -> Unit, onSave: suspend (java.time.LocalDate, String, String, String) -> Boolean) {
    var due by remember(r.id) { mutableStateOf(Rules.nextDue(r, today)) }
    var amount by remember(r.id) { mutableStateOf("") }
    var odo by remember(r.id) { mutableStateOf(km?.toString().orEmpty()) }
    var dueKm by remember(r.id) { mutableStateOf("") }
    var invalid by remember(r.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.renew_title, stringResource(r.kind.labelRes()))) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DateButton(due, today, allowFuture = true, onPick = { due = it }, label = stringResource(R.string.renew_next_due))
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.renew_amount), isError = invalid,
                    supporting = stringResource(R.string.renew_amount_hint), modifier = Modifier.testTag("renew_amount"))
                NumberField(odo, { odo = it; invalid = false }, stringResource(R.string.field_odometer))
                if (r.kind == RenewalKind.SERVICE) NumberField(dueKm, { dueKm = it; invalid = false }, stringResource(R.string.field_next_service_km))
                if (invalid) Text(stringResource(R.string.error_amount), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = { scope.launch { if (onSave(due, amount, odo, dueKm)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("renew_save")) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
