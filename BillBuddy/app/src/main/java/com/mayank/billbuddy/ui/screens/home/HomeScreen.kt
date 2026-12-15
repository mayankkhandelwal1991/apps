package com.mayank.billbuddy.ui.screens.home

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.viewinterop.AndroidView
import com.mayank.billbuddy.LocalAds
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.ui.HomeViewModel
import com.mayank.billbuddy.ui.components.AmountText
import com.mayank.billbuddy.ui.components.BillRow
import com.mayank.billbuddy.ui.components.EmptyState
import com.mayank.billbuddy.ui.components.HeroCard
import com.mayank.billbuddy.ui.components.PayDialog
import com.mayank.billbuddy.ui.components.SectionTitle
import com.mayank.billbuddy.ui.components.TabScaffold
import com.mayank.billbuddy.ui.components.labelRes
import com.mayank.billbuddy.ui.theme.LocalMoneyColors
import com.mayank.billbuddy.domain.Money

private val QUICK_KINDS = listOf(BillKind.ELECTRICITY, BillKind.MOBILE, BillKind.CREDIT_CARD, BillKind.RENT, BillKind.LOAN_EMI, BillKind.SUBSCRIPTION)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(vm: HomeViewModel, outer: PaddingValues, onAdd: (BillKind?) -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    val ctx = LocalContext.current
    val ads = LocalAds.current
    var paying by remember { mutableStateOf<Bill?>(null) }
    var canNotify by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        canNotify = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        onPauseOrDispose { }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = granted
        if (!granted) ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
    }

    TabScaffold(
        stringResource(R.string.app_name), outer,
        fab = {
            if (s.hasBills) ExtendedFloatingActionButton(
                onClick = { onAdd(null) }, icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.action_add_bill)) }, modifier = Modifier.testTag("fab_add"),
            )
        },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("home"),
            contentPadding = PaddingValues(top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard(Modifier.padding(horizontal = 16.dp)) {
                    Column {
                        Text(stringResource(R.string.home_to_pay), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                        AmountText(s.dueThisMonth, MaterialTheme.typography.displaySmall, Color.White, Modifier.testTag("home_due"))
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.home_paid_month, Money.format(s.paidThisMonth)), style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.weight(1f))
                            if (s.groups.overdue.isNotEmpty()) Surface(shape = MaterialTheme.shapes.small, color = Color(0xFFFFDAD6)) {
                                Text(
                                    stringResource(R.string.home_overdue_count, s.groups.overdue.size),
                                    style = MaterialTheme.typography.labelMedium, color = Color(0xFF93000A),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (s.remindersOn && !canNotify && s.hasBills) item {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                    Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔔", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.home_allow_notifications), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
                        }, modifier = Modifier.testTag("allow_notifications")) { Text(stringResource(R.string.action_allow)) }
                    }
                }
            }
            if (!s.hasBills) {
                item {
                    EmptyState("🧾", stringResource(R.string.home_empty_title), stringResource(R.string.home_empty_body)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
                            QUICK_KINDS.forEach { k ->
                                AssistChip(onClick = { onAdd(k) }, label = { Text(k.emoji + " " + stringResource(k.labelRes())) }, modifier = Modifier.testTag("quick_${k.code}"))
                            }
                            AssistChip(onClick = { onAdd(null) }, label = { Text("+ " + stringResource(R.string.home_other_bill)) }, modifier = Modifier.testTag("quick_other"))
                        }
                    }
                }
                return@LazyColumn
            }
            val g = s.groups
            section(R.string.home_overdue, g.overdue, s.today, onOpen, { paying = it }, titleColor = mc.expense)
            section(R.string.home_this_week, g.thisWeek, s.today, onOpen, { paying = it })
            section(R.string.home_later, g.later, s.today, onOpen, { paying = it })
            section(R.string.home_finished, g.finished, s.today, onOpen, null)
            if (g.overdue.isEmpty() && g.thisWeek.isEmpty()) item {
                Text(
                    stringResource(R.string.home_all_clear), style = MaterialTheme.typography.bodyMedium,
                    color = mc.income, modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            // Last in the list, so it never pushes a "Paid" button away from under a finger.
            if (ads?.loaded == true) item(key = "ad") {
                Column(Modifier.padding(top = 12.dp).testTag("home_ad")) {
                    Text(
                        stringResource(R.string.ad_label), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
                    )
                    AndroidView(factory = { ads.banner() }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }

    paying?.let { b ->
        PayDialog(b, s.today, onDismiss = { paying = null }) { amount, date, _ -> vm.pay(b, amount, date) }
    }
}

private fun LazyListScope.section(
    title: Int, bills: List<Bill>, today: java.time.LocalDate,
    onOpen: (Long) -> Unit, onPay: ((Bill) -> Unit)?, titleColor: Color? = null,
) {
    if (bills.isEmpty()) return
    item(key = "h$title") {
        Column(Modifier.padding(horizontal = 16.dp)) {
            SectionTitle(stringResource(title) + " · " + bills.size)
            if (titleColor != null) HorizontalDivider(thickness = 2.dp, color = titleColor.copy(alpha = 0.6f), modifier = Modifier.width(48.dp))
        }
    }
    item(key = "s$title") {
        Surface(
            shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp,
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        ) {
            Column {
                bills.forEachIndexed { i, b ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(start = 70.dp))
                    BillRow(b, today, onClick = { onOpen(b.id) }, onPay = onPay?.let { p -> { p(b) } })
                }
            }
        }
    }
}
