package com.mayank.kittybook.ui.screens.groups

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.kittybook.R
import com.mayank.kittybook.domain.Group
import com.mayank.kittybook.domain.Member
import com.mayank.kittybook.domain.MemberRound
import com.mayank.kittybook.domain.Money
import com.mayank.kittybook.domain.PayMode
import com.mayank.kittybook.domain.Phone
import com.mayank.kittybook.domain.RoundView
import com.mayank.kittybook.ui.GroupState
import com.mayank.kittybook.ui.GroupViewModel
import com.mayank.kittybook.ui.components.CardBox
import com.mayank.kittybook.ui.components.ChoiceChips
import com.mayank.kittybook.ui.components.ConfirmDialog
import com.mayank.kittybook.ui.components.DateButton
import com.mayank.kittybook.ui.components.HeroCard
import com.mayank.kittybook.ui.components.HeroLabel
import com.mayank.kittybook.ui.components.ItemRow
import com.mayank.kittybook.ui.components.ListCard
import com.mayank.kittybook.ui.components.MoneyField
import com.mayank.kittybook.ui.components.PrimaryButton
import com.mayank.kittybook.ui.components.SectionTitle
import com.mayank.kittybook.ui.components.ShareBar
import com.mayank.kittybook.ui.components.SubScreen
import com.mayank.kittybook.ui.components.openWhatsApp
import com.mayank.kittybook.ui.components.shareText
import com.mayank.kittybook.ui.components.sms
import com.mayank.kittybook.ui.labelRes
import com.mayank.kittybook.ui.theme.LocalMoneyColors
import com.mayank.kittybook.util.Dates
import java.time.LocalDate

private sealed interface GDialog {
    data class Pay(val mr: MemberRound) : GDialog
    data class Remind(val mr: MemberRound) : GDialog
    data class Payout(val member: Member?) : GDialog
    data object Draw : GDialog
}

@Composable
fun GroupScreen(vm: GroupViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var dialog by remember { mutableStateOf<GDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.group?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_group")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val g = c.group
        val r = s.round
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("group"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (r == null) { Text(stringResource(R.string.no_members)); return@Column }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.setRound(r.round - 1) }, enabled = r.round > 0, modifier = Modifier.testTag("round_prev")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.round_previous)) }
                Text(stringResource(R.string.round_of, r.round + 1, c.rounds) + " · " + Dates.month(r.month), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { vm.setRound(r.round + 1) }, enabled = r.round < c.rounds - 1, modifier = Modifier.testTag("round_next")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.round_next)) }
            }
            HeroCard {
                Column {
                    HeroLabel(stringResource(R.string.collected_by, Dates.date(r.dueDate)))
                    Text(Money.format(r.collected) + " / " + Money.format(r.expected), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    ShareBar(if (r.expected > 0) r.collected.toFloat() / r.expected else 0f, Color.White, track = Color.White.copy(alpha = 0.25f))
                    Spacer(Modifier.height(8.dp))
                    Text(r.payout?.let { p -> stringResource(R.string.pot_taken_by, r.members.firstOrNull { it.member.id == p.memberId }?.member?.name.orEmpty(), Money.format(p.amountPaise)) }
                        ?: stringResource(R.string.pot_not_given, Money.format(s.pot)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            if (r.payout == null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dialog = GDialog.Draw }, enabled = s.eligible.isNotEmpty(), modifier = Modifier.weight(1f).testTag("draw")) { Text(stringResource(R.string.action_draw)) }
                OutlinedButton(onClick = { dialog = GDialog.Payout(null) }, enabled = s.eligible.isNotEmpty(), modifier = Modifier.weight(1f).testTag("give_pot")) { Text(stringResource(R.string.action_give_pot)) }
            } else TextButton(onClick = { vm.clearPayout(r.round) }, modifier = Modifier.testTag("undo_pot")) { Text(stringResource(R.string.action_undo_pot)) }
            Text(stringResource(R.string.group_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CardBox(Modifier.testTag("members_round")) {
                Column {
                    r.members.forEachIndexed { i, mr ->
                        if (i > 0) HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text((if (mr.wonRound != null) "🎉 " else "") + mr.member.name, style = MaterialTheme.typography.bodyLarge)
                                Text(when {
                                    mr.due == 0L -> stringResource(R.string.paid_amount, Money.format(mr.paid))
                                    mr.paid > 0 -> stringResource(R.string.part_paid, Money.format(mr.paid), Money.format(mr.due))
                                    else -> stringResource(R.string.not_paid)
                                }, style = MaterialTheme.typography.bodySmall, color = if (mr.due == 0L) mc.income else mc.expense)
                            }
                            if (mr.due > 0) TextButton(onClick = { dialog = GDialog.Remind(mr) }) { Text("💬") }
                            TextButton(onClick = { dialog = GDialog.Pay(mr) }) { Text("₹") }
                            FilterChip(selected = mr.due == 0L, onClick = { vm.toggle(mr, r.round, g.amountPaise) }, label = { Text("✓") }, modifier = Modifier.testTag("paid_${mr.member.id}"))
                        }
                    }
                }
            }
            OutlinedButton(onClick = { shareText(ctx, roundStatus(ctx, g, r, s)) }, modifier = Modifier.fillMaxWidth().testTag("share_round")) { Text(stringResource(R.string.action_share_round)) }
            SectionTitle(stringResource(R.string.members_summary))
            ListCard(s.summary) { m ->
                ItemRow(if (m.wonRound != null) "🎉" else "🙂", if (m.wonRound != null) 0xFFFFA000 else 0xFFC2185B, m.member.name,
                    listOfNotNull(stringResource(R.string.paid_total, Money.format(m.paid)), m.wonRound?.let { stringResource(R.string.won_round, it + 1, Money.format(m.got)) }).joinToString(" · "))
            }
            OutlinedButton(onClick = { vm.setClosed(!g.closed) }, modifier = Modifier.fillMaxWidth().testTag("close_group")) {
                Text(stringResource(if (g.closed) R.string.action_reopen else R.string.action_close_group))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    val r = s.round
    when (val d = dialog) {
        is GDialog.Pay -> if (r != null) PayDialog(d.mr, c!!.group.amountPaise, s.today, { dialog = null }, onUnpay = { vm.unpay(d.mr, r.round) }) { a, m, dt -> vm.pay(d.mr, r.round, a, m, dt) }
        is GDialog.Remind -> if (r != null) RemindDialog(c!!.group, r, d.mr) { dialog = null }
        is GDialog.Payout -> if (r != null) PayoutDialog(s, d.member, { dialog = null }) { m, a, dt -> vm.setPayout(r.round, m, a, dt) }
        GDialog.Draw -> DrawDialog(s.eligible, { dialog = null }) { dialog = GDialog.Payout(it) }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_group_title), stringResource(R.string.delete_group_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

private fun roundStatus(ctx: android.content.Context, g: Group, r: RoundView, s: GroupState): String = buildString {
    append(ctx.getString(R.string.share_round_title, g.name, r.round + 1, Dates.month(r.month))).append('\n')
    r.members.forEach { m -> append(if (m.due == 0L) "✅ " else "⏳ ").append(m.member.name).append('\n') }
    append(ctx.getString(R.string.share_round_collected, Money.format(r.collected), Money.format(r.expected)))
    r.payout?.let { p -> append('\n').append(ctx.getString(R.string.share_round_pot, r.members.firstOrNull { it.member.id == p.memberId }?.member?.name.orEmpty())) }
}

@Composable
private fun PayDialog(mr: MemberRound, amount: Long, today: LocalDate, onDismiss: () -> Unit, onUnpay: () -> Unit, onSave: (String, PayMode, LocalDate) -> Boolean) {
    var a by remember { mutableStateOf(Money.toEditable(if (mr.paid > 0) mr.paid else amount)) }
    var mode by remember { mutableStateOf(PayMode.CASH) }
    var date by remember { mutableStateOf(today) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pay_title, mr.member.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MoneyField(a, { a = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else stringResource(R.string.share_is, Money.format(amount)), modifier = Modifier.testTag("pay_amount"))
                ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "pm_${it.code}" }
                DateButton(date, today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_paid_on))
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(a, mode, date)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (mr.paid > 0) TextButton(onClick = { onUnpay(); onDismiss() }) { Text(stringResource(R.string.action_mark_unpaid), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun PayoutDialog(s: GroupState, preset: Member?, onDismiss: () -> Unit, onSave: (Member, String, LocalDate) -> Boolean) {
    var member by remember { mutableStateOf(preset ?: s.eligible.singleOrNull()) }
    var a by remember { mutableStateOf(Money.toEditable(s.pot)) }
    var date by remember { mutableStateOf(s.today) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_give_pot)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.field_who_takes), style = MaterialTheme.typography.titleSmall)
                ChoiceChips(s.eligible, member, { it.name }, { member = it; invalid = false }) { "win_${it.id}" }
                MoneyField(a, { a = it; invalid = false }, stringResource(R.string.field_pot_amount),
                    supporting = stringResource(R.string.field_pot_hint, Money.format(s.pot)), modifier = Modifier.testTag("pot_amount"))
                DateButton(date, s.today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_given_on))
                if (invalid) Text(stringResource(R.string.error_payout), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { val m = member; if (m != null && onSave(m, a, date)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pot_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun DrawDialog(eligible: List<Member>, onDismiss: () -> Unit, onAccept: (Member) -> Unit) {
    var pick by remember { mutableStateOf(eligible.randomOrNull()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_draw)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.draw_among, eligible.size), style = MaterialTheme.typography.bodyMedium)
                Text("🎉 " + (pick?.name ?: "—"), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("draw_result"))
                TextButton(onClick = { pick = eligible.randomOrNull() }) { Text(stringResource(R.string.action_draw_again)) }
            }
        },
        confirmButton = { TextButton(onClick = { pick?.let(onAccept) }, enabled = pick != null, modifier = Modifier.testTag("draw_accept")) { Text(stringResource(R.string.action_give_pot)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
fun RemindDialog(g: Group, r: RoundView, mr: MemberRound, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var text by remember { mutableStateOf(ctx.getString(R.string.msg_remind, mr.member.name.substringBefore(' '), Money.format(mr.due), g.name, Dates.month(r.month), Dates.date(r.dueDate))) }
    val number = Phone.international(mr.member.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, mr.member.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp).testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (mr.member.phone.isNotBlank()) TextButton(onClick = { sms(ctx, mr.member.phone, text); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
                    TextButton(onClick = { shareText(ctx, text); onDismiss() }) { Text(stringResource(R.string.action_other_app)) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = number != null, onClick = { if (openWhatsApp(ctx, number!!, text)) onDismiss() else noWhatsApp = true }, modifier = Modifier.testTag("send_whatsapp")) {
                Text(stringResource(R.string.action_open_whatsapp))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
