package com.mayank.dukaanos.ui.screens.sell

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.dukaanos.R
import com.mayank.dukaanos.data.ShopDetails
import com.mayank.dukaanos.domain.BillWithItems
import com.mayank.dukaanos.domain.Money
import com.mayank.dukaanos.domain.Phone
import com.mayank.dukaanos.domain.Qty
import com.mayank.dukaanos.ui.BillViewModel
import com.mayank.dukaanos.ui.components.CardBox
import com.mayank.dukaanos.ui.components.ConfirmDialog
import com.mayank.dukaanos.ui.components.PrimaryButton
import com.mayank.dukaanos.ui.components.SubScreen
import com.mayank.dukaanos.ui.components.openWhatsApp
import com.mayank.dukaanos.ui.components.shareText
import com.mayank.dukaanos.ui.labelRes
import com.mayank.dukaanos.ui.unitLabel
import com.mayank.dukaanos.util.Dates
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun BillScreen(vm: BillViewModel, onBack: () -> Unit, onNewBill: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.bill) { if (!s.loading && s.bill == null) onBack() }
    val b = s.bill
    SubScreen(b?.let { stringResource(R.string.bill_title, it.bill.number) }.orEmpty(), onBack, onDelete = { confirmDelete = true }) { pad ->
        if (b == null) return@SubScreen
        val text = billText(b, s.shop)
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("bill"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CardBox { Text(text, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium) }
            val number = Phone.international(b.bill.phone)
            if (number != null) PrimaryButton(stringResource(R.string.action_whatsapp_bill), { if (!openWhatsApp(ctx, number, text)) shareText(ctx, text) }, Modifier.testTag("wa_bill"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { shareText(ctx, text) }, modifier = Modifier.weight(1f).testTag("share_bill")) { Text(stringResource(R.string.action_share)) }
                OutlinedButton(onClick = onNewBill, modifier = Modifier.weight(1f).testTag("new_bill")) { Text(stringResource(R.string.action_new_bill)) }
            }
            if (s.shop.name.isBlank()) Text(stringResource(R.string.bill_shop_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_bill_title), stringResource(R.string.delete_bill_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

/** Plain-text bill for WhatsApp / SMS / printing apps. */
@Composable
fun billText(b: BillWithItems, shop: ShopDetails): String {
    val time = Instant.ofEpochMilli(b.bill.createdAt).atZone(ZoneId.systemDefault()).toLocalTime().format(DateTimeFormatter.ofPattern("h:mm a", Dates.locale()))
    val line = "--------------------------------"
    return buildList {
        if (shop.name.isNotBlank()) add(shop.name)
        if (shop.address.isNotBlank()) add(shop.address)
        if (shop.phone.isNotBlank()) add(stringResource(R.string.bill_phone, shop.phone))
        add(stringResource(R.string.bill_header, b.bill.number, Dates.date(b.bill.date), time))
        if (b.bill.customer.isNotBlank()) add(stringResource(R.string.bill_customer, b.bill.customer))
        add(line)
        b.items.forEach { i -> add(i.name); add("  " + Qty.format(i.qtyMilli) + " " + unitLabel(i.unit) + " × " + Money.format(i.pricePaise) + " = " + Money.format(i.amount)) }
        add(line)
        if (b.bill.discountPaise > 0) {
            add(stringResource(R.string.bill_subtotal, Money.format(b.subtotal)))
            add(stringResource(R.string.bill_discount, Money.format(b.bill.discountPaise)))
        }
        add(stringResource(R.string.bill_total, Money.format(b.total)))
        add(stringResource(R.string.bill_paid_by, stringResource(b.bill.mode.labelRes())))
        if (shop.footer.isNotBlank()) { add(""); add(shop.footer) }
    }.joinToString("\n")
}

