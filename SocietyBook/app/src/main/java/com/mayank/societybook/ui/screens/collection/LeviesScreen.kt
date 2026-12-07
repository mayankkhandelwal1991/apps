package com.mayank.societybook.ui.screens.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.societybook.R
import com.mayank.societybook.domain.Levy
import com.mayank.societybook.domain.Money
import com.mayank.societybook.domain.Validation
import com.mayank.societybook.ui.LeviesViewModel
import com.mayank.societybook.ui.components.EmptyState
import com.mayank.societybook.ui.components.ItemRow
import com.mayank.societybook.ui.components.ListCard
import com.mayank.societybook.ui.components.MoneyField
import com.mayank.societybook.ui.components.MonthSwitcher
import com.mayank.societybook.ui.components.SubScreen
import com.mayank.societybook.ui.components.TextInput
import com.mayank.societybook.util.Dates

@Composable
fun LeviesScreen(vm: LeviesViewModel, onBack: () -> Unit) {
    val levies by vm.levies.collectAsStateWithLifecycle()
    var edit by remember { mutableStateOf<Levy?>(null) }
    var adding by remember { mutableStateOf(false) }
    SubScreen(
        stringResource(R.string.levies_title), onBack,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_levy)) }, modifier = Modifier.testTag("add_levy")) },
    ) { pad ->
        val l = levies ?: return@SubScreen
        LazyColumn(
            Modifier.fillMaxSize().testTag("levies_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (l.isEmpty()) item { EmptyState("🧾", stringResource(R.string.levies_empty_title), stringResource(R.string.levies_empty_body)) }
            else item {
                ListCard(l) { x ->
                    ItemRow("🧾", 0xFF5D4037, x.name, Dates.month(x.month), onClick = { edit = x }, modifier = Modifier.testTag("levy_${x.id}")) {
                        Text(stringResource(R.string.per_flat, Money.format(x.paise)), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
    if (adding || edit != null) {
        val e = edit
        var name by remember(e) { mutableStateOf(e?.name.orEmpty()) }
        var month by remember(e) { mutableStateOf(e?.month ?: vm.thisMonth) }
        var amount by remember(e) { mutableStateOf(e?.let { Money.toEditable(it.paise) }.orEmpty()) }
        var invalid by remember(e) { mutableStateOf(false) }
        val close = { adding = false; edit = null }
        AlertDialog(
            onDismissRequest = close,
            title = { Text(stringResource(if (e == null) R.string.action_add_levy else R.string.levy_edit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_levy_name), max = Validation.NAME_MAX,
                        placeholder = stringResource(R.string.field_levy_name_hint), modifier = Modifier.testTag("levy_name"))
                    MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_levy_amount), modifier = Modifier.testTag("levy_amount"))
                    Text(stringResource(R.string.field_levy_month), style = MaterialTheme.typography.titleSmall)
                    MonthSwitcher(month, { month = it }, true)
                    if (invalid) Text(stringResource(R.string.error_levy), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (e != null) TextButton(onClick = { vm.delete(e); close() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = { TextButton(onClick = { if (vm.save(e, name, month, amount)) close() else invalid = true }, modifier = Modifier.testTag("levy_save")) { Text(stringResource(R.string.action_save)) } },
            dismissButton = { TextButton(onClick = close) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
