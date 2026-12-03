package com.mayank.dukaanos.ui.screens.stock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.QtyUnit
import com.mayank.dukaanos.ui.ProductEditViewModel
import com.mayank.dukaanos.ui.components.ChoiceChips
import com.mayank.dukaanos.ui.components.MoneyField
import com.mayank.dukaanos.ui.components.PrimaryButton
import com.mayank.dukaanos.ui.components.SubScreen
import com.mayank.dukaanos.ui.screens.sell.QtyField
import com.mayank.dukaanos.ui.unitLabel

@Composable
fun ProductEditScreen(vm: ProductEditViewModel, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.product_edit_title else R.string.product_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        val u = unitLabel(s.unit)
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_product_name)) }, placeholder = { Text(stringResource(R.string.field_product_hint)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("product_name"),
            )
            Text(stringResource(R.string.field_unit), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(QtyUnit.entries, s.unit, { unitLabel(it) }, vm::setUnit) { "u_${it.code}" }
            MoneyField(s.price, vm::setPrice, stringResource(R.string.field_price) + " / " + u, isError = s.priceError,
                supporting = if (s.priceError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("product_price"))
            MoneyField(s.cost, vm::setCost, stringResource(R.string.field_cost_optional) + " / " + u, isError = s.costError,
                supporting = stringResource(if (s.costError) R.string.error_amount else R.string.field_cost_profit_hint))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.field_track), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.field_track_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = s.trackStock, onCheckedChange = vm::setTrack, modifier = Modifier.testTag("track"))
            }
            if (s.trackStock) {
                if (!s.isEdit) QtyField(s.stock, vm::setStock, stringResource(R.string.field_opening_stock) + " ($u)", isError = s.stockError,
                    supporting = if (s.stockError) stringResource(R.string.error_qty) else null)
                QtyField(s.low, vm::setLow, stringResource(R.string.field_low_optional) + " ($u)", isError = s.lowError,
                    supporting = stringResource(if (s.lowError) R.string.error_qty else R.string.field_low_hint))
            }
            if (s.isEdit) Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.field_active), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.field_active_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = s.active, onCheckedChange = vm::setActive)
            }
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
