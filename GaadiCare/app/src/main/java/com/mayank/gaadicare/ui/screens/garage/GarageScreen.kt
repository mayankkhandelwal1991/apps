package com.mayank.gaadicare.ui.screens.garage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.gaadicare.R
import com.mayank.gaadicare.domain.DueItem
import com.mayank.gaadicare.domain.Money
import com.mayank.gaadicare.domain.Rules
import com.mayank.gaadicare.ui.GarageViewModel
import com.mayank.gaadicare.ui.components.CardBox
import com.mayank.gaadicare.ui.components.EmptyState
import com.mayank.gaadicare.ui.components.HeroCard
import com.mayank.gaadicare.ui.components.HeroLabel
import com.mayank.gaadicare.ui.components.ItemRow
import com.mayank.gaadicare.ui.components.ListCard
import com.mayank.gaadicare.ui.components.NotificationNudge
import com.mayank.gaadicare.ui.components.PrimaryButton
import com.mayank.gaadicare.ui.components.SectionTitle
import com.mayank.gaadicare.ui.components.TabScaffold
import com.mayank.gaadicare.ui.components.dueColor
import com.mayank.gaadicare.ui.components.dueText
import com.mayank.gaadicare.ui.labelRes
import com.mayank.gaadicare.util.Dates

@Composable
fun GarageScreen(vm: GarageViewModel, outer: PaddingValues, onAddVehicle: () -> Unit, onOpenVehicle: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.app_name), outer,
        fab = {
            if (s.cards.isNotEmpty()) ExtendedFloatingActionButton(onClick = onAddVehicle, icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.action_add_vehicle)) }, modifier = Modifier.testTag("fab_add"))
        },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("garage"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.cards.isEmpty()) {
                item {
                    EmptyState("🚗", stringResource(R.string.garage_empty_title), stringResource(R.string.garage_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_vehicle), onAddVehicle, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.garage_due_30))
                        Text(s.upcoming.size.toString(), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.garage_spent_month, Money.format(s.spentThisMonth)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item { NotificationNudge(s.remindersOn) }
            if (s.upcoming.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.garage_coming_up)) }
                item { ListCard(s.upcoming) { d -> DueRow(d, showVehicle = true, onClick = { onOpenVehicle(d.vehicle.id) }) } }
            } else item {
                Text(stringResource(R.string.garage_all_clear), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { SectionTitle(stringResource(R.string.garage_vehicles)) }
            items(s.cards, key = { it.vehicle.id }) { c ->
                ListCard(listOf(c)) {
                    ItemRow(
                        c.vehicle.type.emoji, 0xFF1F4E9C, c.vehicle.name,
                        listOfNotNull(c.vehicle.regNumber.ifBlank { null }, c.km?.let { stringResource(R.string.km_value, it) },
                            c.next?.let { stringResource(c.next.renewal.kind.labelRes()) + ": " + dueText(it.days) }).joinToString(" · "),
                        subtitleColor = c.next?.let { dueColor(it.days) } ?: Color.Unspecified,
                        onClick = { onOpenVehicle(c.vehicle.id) }, modifier = Modifier.testTag("vehicle_${c.vehicle.id}"),
                    )
                }
            }
        }
    }
}

/** One renewal: "Insurance · Due in 5 days · 12 Jan" (+ km left for service). */
@Composable
fun DueRow(d: DueItem, showVehicle: Boolean, onClick: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    val kind = stringResource(d.renewal.kind.labelRes())
    val km = d.kmLeft?.let { if (it <= 0) stringResource(R.string.km_over, -it) else stringResource(R.string.km_left, it) }
    val overdueByKm = d.kmLeft != null && d.kmLeft <= 0
    ItemRow(
        d.renewal.kind.emoji, d.renewal.kind.color,
        if (showVehicle) "${d.vehicle.name} · $kind" else kind,
        listOfNotNull(dueText(d.days), Dates.shortDate(d.renewal.dueDate), km).joinToString(" · "),
        subtitleColor = dueColor(if (overdueByKm) -1 else d.days, d.renewal.remindDaysBefore.coerceAtLeast(7)),
        onClick = onClick, trailing = trailing, modifier = Modifier.testTag("renewal_${d.renewal.id}"),
    )
}
