package com.mayank.udhaaros.ui.screens.customers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.CustomerSort
import com.mayank.udhaaros.ui.components.AmountText
import com.mayank.udhaaros.ui.components.Avatar
import com.mayank.udhaaros.ui.components.EmptyState
import com.mayank.udhaaros.ui.components.ErrorState
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.theme.LocalLedgerColors
import com.mayank.udhaaros.util.Dates

@Composable
fun CustomersScreen(vm: CustomersViewModel, onOpen: (String) -> Unit, onAdd: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    // After re-sorting or searching, show the top of the new order (not the old scroll position).
    LaunchedEffect(s.sort, s.query) { listState.scrollToItem(0) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = s.query, onValueChange = vm::onQuery,
                placeholder = { Text(stringResource(R.string.customers_search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (s.query.isNotEmpty()) IconButton(onClick = { vm.onQuery("") }) { Icon(Icons.Filled.Clear, stringResource(R.string.action_clear)) }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).testTag("customers_search"),
            )
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    CustomerSort.RECENT to R.string.customers_sort_recent,
                    CustomerSort.BALANCE to R.string.customers_sort_balance,
                    CustomerSort.NAME to R.string.customers_sort_name,
                ).forEach { (sort, label) ->
                    FilterChip(selected = s.sort == sort, onClick = { vm.onSort(sort) }, label = { Text(stringResource(label)) }, modifier = Modifier.testTag("sort_${sort.name}"))
                }
            }
            when {
                s.loading -> LoadingState()
                s.errorRes != null -> ErrorState(s.errorRes!!, vm::retry)
                s.all.isEmpty() -> EmptyState(
                    Icons.Filled.Person, stringResource(R.string.customers_empty_title), stringResource(R.string.customers_empty_body)
                )
                s.visible.isEmpty() -> EmptyState(Icons.Filled.Search, stringResource(R.string.customers_no_results, s.query), "")
                else -> LazyColumn(Modifier.fillMaxSize().testTag("customers_list"), state = listState, contentPadding = PaddingValues(bottom = 96.dp)) {
                    items(s.visible, key = { it.id }) { c ->
                        CustomerRow(c) { onOpen(c.id) }
                        HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onAdd,
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text(stringResource(R.string.qa_add_customer)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("customers_add"),
        )
    }
}

@Composable
fun CustomerRow(c: Customer, onClick: () -> Unit) {
    val lc = LocalLedgerColors.current
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(c.name)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(c.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = listOfNotNull(c.phone.takeIf { it.isNotEmpty() }, c.lastActivityAtMillis.takeIf { it > 0 }?.let { Dates.shortDate(it) }).joinToString(" · ")
            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            when {
                c.balancePaise > 0 -> {
                    AmountText(c.balancePaise, MaterialTheme.typography.titleMedium, lc.credit)
                    Text(stringResource(R.string.customer_due), style = MaterialTheme.typography.labelMedium, color = lc.credit)
                }
                c.balancePaise < 0 -> {
                    AmountText(-c.balancePaise, MaterialTheme.typography.titleMedium, lc.payment)
                    Text(stringResource(R.string.customer_advance), style = MaterialTheme.typography.labelMedium, color = lc.payment)
                }
                else -> Text(stringResource(R.string.customer_settled), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
