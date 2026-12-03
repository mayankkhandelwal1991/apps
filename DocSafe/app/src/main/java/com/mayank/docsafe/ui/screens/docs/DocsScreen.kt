package com.mayank.docsafe.ui.screens.docs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.docsafe.R
import com.mayank.docsafe.domain.Doc
import com.mayank.docsafe.domain.Expiry
import com.mayank.docsafe.ui.DocsViewModel
import com.mayank.docsafe.ui.components.CardBox
import com.mayank.docsafe.ui.components.ChoiceChips
import com.mayank.docsafe.ui.components.EmptyState
import com.mayank.docsafe.ui.components.HeroCard
import com.mayank.docsafe.ui.components.HeroLabel
import com.mayank.docsafe.ui.components.ItemRow
import com.mayank.docsafe.ui.components.ListCard
import com.mayank.docsafe.ui.components.NotificationNudge
import com.mayank.docsafe.ui.components.PrimaryButton
import com.mayank.docsafe.ui.components.SectionTitle
import com.mayank.docsafe.ui.components.TabScaffold
import com.mayank.docsafe.ui.components.dueColor
import java.time.LocalDate

@Composable
fun DocsScreen(vm: DocsViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_docs), outer,
        fab = { ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_doc)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("docs"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { NotificationNudge(s.remindersOn) }
            if (s.total == 0) {
                item {
                    EmptyState("🗂️", stringResource(R.string.docs_empty_title), stringResource(R.string.docs_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_doc), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.docs_attention))
                        Text((s.expired + s.soon).toString(), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.docs_counts, s.expired, s.soon, s.total), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            if (s.attention.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.docs_renew_soon)) }
                item { ListCard(s.attention) { d -> DocRow(d, s.today, s.photoCount[d.id] ?: 0) { onOpen(d.id) } } }
            } else item { CardBox { Text(stringResource(R.string.docs_all_valid), style = MaterialTheme.typography.bodyLarge) } }
            item { SectionTitle(stringResource(R.string.docs_all)) }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.docs_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            if (s.owners.size > 1) item {
                ChoiceChips(listOf<String?>(null) + s.owners, s.owner, { it ?: stringResource(R.string.docs_everyone) }, vm::setOwner) { "owner_${it ?: "all"}" }
            }
            item {
                if (s.shown.isEmpty()) Text(stringResource(R.string.docs_none_match), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(s.shown) { d -> DocRow(d, s.today, s.photoCount[d.id] ?: 0) { onOpen(d.id) } }
            }
        }
    }
}

@Composable
fun expiryText(d: Doc, today: LocalDate): String {
    val left = Expiry.daysLeft(d, today) ?: return stringResource(R.string.doc_no_expiry)
    return when {
        left < 0 -> androidx.compose.ui.res.pluralStringResource(R.plurals.doc_expired_ago, -left, -left)
        left == 0 -> stringResource(R.string.doc_expires_today)
        else -> androidx.compose.ui.res.pluralStringResource(R.plurals.doc_expires_in, left, left)
    }
}

@Composable
private fun DocRow(d: Doc, today: LocalDate, photos: Int, onClick: () -> Unit) {
    val left = Expiry.daysLeft(d, today)
    ItemRow(
        d.category.emoji, d.category.color, d.title,
        listOfNotNull(d.owner.ifBlank { null }, expiryText(d, today), if (photos > 0) "📷 $photos" else null).joinToString(" · "),
        subtitleColor = if (left != null) dueColor(left, soonDays = d.remindDays) else Color.Unspecified,
        onClick = onClick, modifier = Modifier.testTag("doc_${d.id}"),
    )
}

