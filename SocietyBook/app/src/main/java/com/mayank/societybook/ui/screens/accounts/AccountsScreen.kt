package com.mayank.societybook.ui.screens.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.mayank.societybook.R
import com.mayank.societybook.domain.Money
import com.mayank.societybook.domain.Society
import com.mayank.societybook.domain.Validation
import com.mayank.societybook.ui.AccountsState
import com.mayank.societybook.ui.AccountsViewModel
import com.mayank.societybook.ui.components.AmountText
import com.mayank.societybook.ui.components.CardBox
import com.mayank.societybook.ui.components.HeroCard
import com.mayank.societybook.ui.components.HeroLabel
import com.mayank.societybook.ui.components.InfoRow
import com.mayank.societybook.ui.components.ItemRow
import com.mayank.societybook.ui.components.ListCard
import com.mayank.societybook.ui.components.MoneyField
import com.mayank.societybook.ui.components.MonthSwitcher
import com.mayank.societybook.ui.components.SectionTitle
import com.mayank.societybook.ui.components.TabScaffold
import com.mayank.societybook.ui.components.TextInput
import com.mayank.societybook.ui.components.shareText
import com.mayank.societybook.ui.theme.LocalMoneyColors
import com.mayank.societybook.util.Dates
import java.time.YearMonth

@Composable
fun AccountsScreen(vm: AccountsViewModel, outer: PaddingValues, onFlat: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var edit by remember { mutableStateOf(false) }
    TabScaffold(stringResource(R.string.tab_accounts), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("accounts"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.fund_balance))
                        AmountText(s.balance, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.balance_line, Money.format(s.society?.opening ?: 0), Money.format(s.collectedAll), Money.format(s.spentAll)),
                            style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow(stringResource(R.string.field_society_name), s.society?.name.orEmpty().ifBlank { "—" })
                        s.society?.let { InfoRow(stringResource(R.string.opening_on, Dates.month(it.since)), Money.format(it.opening)) }
                        TextButton(onClick = { edit = true }, modifier = Modifier.testTag("edit_society")) { Text(stringResource(R.string.action_edit_society)) }
                    }
                }
            }
            item { OutlinedButton(onClick = { shareText(ctx, statement(ctx, s)) }, modifier = Modifier.fillMaxWidth().testTag("share_statement")) { Text(stringResource(R.string.action_share_statement)) } }
            item { SectionTitle(stringResource(R.string.by_month)) }
            item {
                ListCard(s.months) { m ->
                    ItemRow("📅", 0xFF2E7D32, Dates.month(m.month), stringResource(R.string.in_out, Money.format(m.collected), Money.format(m.spent))) {
                        val net = m.collected - m.spent
                        Text((if (net < 0) "− " else "") + Money.format(kotlin.math.abs(net)), style = MaterialTheme.typography.titleSmall, color = if (net < 0) mc.expense else mc.income)
                    }
                }
            }
            if (s.dueFlats.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.dues_total, Money.format(s.dues))) }
                item {
                    ListCard(s.dueFlats) { c ->
                        ItemRow("⏳", 0xFFC62828, c.flat.number, listOfNotNull(c.flat.owner.ifBlank { null }, c.unpaid.joinToString(", ") { Dates.shortMonth(it.month) }).joinToString(" · "),
                            onClick = { onFlat(c.flat.id) }) { Text(Money.format(c.due), style = MaterialTheme.typography.titleSmall, color = mc.expense) }
                    }
                }
            }
        }
    }
    if (edit) SocietyDialog(s.society, { edit = false }, vm::saveSociety)
}

private fun statement(ctx: android.content.Context, s: AccountsState): String = buildString {
    append(ctx.getString(R.string.statement_title, s.society?.name.orEmpty())).append('\n')
    s.months.take(6).forEach { m -> append(ctx.getString(R.string.statement_month, Dates.month(m.month), Money.format(m.collected), Money.format(m.spent))).append('\n') }
    append(ctx.getString(R.string.statement_balance, Money.format(s.balance))).append('\n')
    if (s.dues > 0) append(ctx.getString(R.string.statement_dues, Money.format(s.dues), s.dueFlats.size))
}

@Composable
fun SocietyDialog(existing: Society?, onDismiss: () -> Unit, onSave: (String, String, YearMonth) -> Boolean) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var opening by remember { mutableStateOf(existing?.opening?.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var since by remember { mutableStateOf(existing?.since ?: YearMonth.now()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.setup_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_society_name), max = Validation.NAME_MAX,
                    placeholder = stringResource(R.string.field_society_name_hint), modifier = Modifier.testTag("society_name"))
                MoneyField(opening, { opening = it; invalid = false }, stringResource(R.string.field_opening), supporting = stringResource(R.string.field_opening_hint), modifier = Modifier.testTag("opening"))
                Text(stringResource(R.string.field_opening_month), style = MaterialTheme.typography.titleSmall)
                MonthSwitcher(since, { since = it }, true)
                if (invalid) Text(stringResource(R.string.error_society), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(name, opening, since)) onDismiss() else invalid = true }, modifier = Modifier.testTag("society_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
