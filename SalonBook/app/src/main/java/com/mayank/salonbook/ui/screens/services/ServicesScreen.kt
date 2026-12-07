package com.mayank.salonbook.ui.screens.services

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.domain.Service
import com.mayank.salonbook.domain.Validation
import com.mayank.salonbook.ui.ServicesViewModel
import com.mayank.salonbook.ui.components.ChoiceChips
import com.mayank.salonbook.ui.components.EmptyState
import com.mayank.salonbook.ui.components.ItemRow
import com.mayank.salonbook.ui.components.ListCard
import com.mayank.salonbook.ui.components.MoneyField
import com.mayank.salonbook.ui.components.SectionTitle
import com.mayank.salonbook.ui.components.SubScreen
import com.mayank.salonbook.ui.components.TextInput

private val DURATIONS = listOf(15, 30, 45, 60, 90, 120)

@Composable
fun ServicesScreen(vm: ServicesViewModel, onBack: () -> Unit) {
    val services by vm.services.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var edit by remember { mutableStateOf<Service?>(null) }
    var adding by remember { mutableStateOf(false) }
    SubScreen(
        stringResource(R.string.services_title), onBack,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_service)) }, modifier = Modifier.testTag("add_service")) },
    ) { pad ->
        val l = services ?: return@SubScreen
        LazyColumn(
            Modifier.fillMaxSize().testTag("services_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (l.isEmpty()) item {
                EmptyState("✂️", stringResource(R.string.services_empty_title), stringResource(R.string.services_empty_body)) {
                    OutlinedButton(onClick = {
                        vm.addStarter(ctx.resources.getStringArray(R.array.starter_services).map { line ->
                            val (n, p, m) = line.split('|')
                            Service(0, n, p.toLong() * 100, m.toInt())
                        })
                    }, modifier = Modifier.testTag("starter")) { Text(stringResource(R.string.action_starter_services)) }
                }
            }
            val active = l.filter { !it.archived }; val old = l.filter { it.archived }
            if (active.isNotEmpty()) item { ListCard(active) { sv -> ServiceRow(sv) { edit = sv } } }
            if (old.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.services_hidden)) }
                item { ListCard(old) { sv -> ServiceRow(sv) { edit = sv } } }
            }
            item { Text(stringResource(R.string.services_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
    if (adding || edit != null) ServiceDialog(edit, { adding = false; edit = null }, vm)
}

@Composable
private fun ServiceRow(s: Service, onClick: () -> Unit) {
    ItemRow("✂️", if (s.archived) 0xFF78909C else 0xFF8E24AA, s.name, stringResource(R.string.minutes_n, s.minutes), onClick = onClick, modifier = Modifier.testTag("service_${s.id}")) {
        Text(Money.format(s.pricePaise), style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun ServiceDialog(existing: Service?, onDismiss: () -> Unit, vm: ServicesViewModel) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var price by remember { mutableStateOf(existing?.pricePaise?.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var minutes by remember { mutableIntStateOf(existing?.minutes ?: 30) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_service else R.string.service_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_service_name), max = Validation.SERVICE_MAX,
                    placeholder = stringResource(R.string.field_service_name_hint), modifier = Modifier.testTag("service_name"))
                MoneyField(price, { price = it; invalid = false }, stringResource(R.string.field_price), modifier = Modifier.testTag("service_price"))
                Text(stringResource(R.string.field_duration), style = MaterialTheme.typography.titleSmall)
                ChoiceChips(if (minutes in DURATIONS) DURATIONS else DURATIONS + minutes, minutes, { stringResource(R.string.minutes_n, it) }, { minutes = it }) { "dur_$it" }
                if (invalid) Text(stringResource(R.string.error_service), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (existing != null) Row {
                    TextButton(onClick = { vm.setArchived(existing, !existing.archived); onDismiss() }) {
                        Text(stringResource(if (existing.archived) R.string.action_unhide else R.string.action_hide))
                    }
                    TextButton(onClick = { vm.delete(existing); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { if (vm.save(existing, name, price, minutes)) onDismiss() else invalid = true }, modifier = Modifier.testTag("service_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
