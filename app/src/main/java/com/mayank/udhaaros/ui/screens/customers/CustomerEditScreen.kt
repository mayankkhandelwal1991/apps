package com.mayank.udhaaros.ui.screens.customers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.PrimaryButton
import com.mayank.udhaaros.ui.screens.auth.ErrorText

@Composable
fun CustomerEditScreen(vm: CustomerEditViewModel, onSaved: (String, Boolean) -> Unit, onDeleted: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(s.savedId) { s.savedId?.let { onSaved(it, s.isNew) } }
    LaunchedEffect(s.deleted) { if (s.deleted) onDeleted() }
    if (s.loading) { LoadingState(); return }

    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        OutlinedTextField(
            value = s.name, onValueChange = vm::onName,
            label = { Text(stringResource(R.string.customer_name)) }, singleLine = true,
            isError = s.nameErrorRes != null, supportingText = s.nameErrorRes?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("customer_name"),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.phone, onValueChange = vm::onPhone,
            label = { Text(stringResource(R.string.customer_phone)) }, singleLine = true,
            isError = s.phoneErrorRes != null, supportingText = s.phoneErrorRes?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("customer_phone"),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.address, onValueChange = vm::onAddress,
            label = { Text(stringResource(R.string.customer_address)) }, minLines = 2, maxLines = 4,
            isError = s.addressErrorRes != null, supportingText = s.addressErrorRes?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().testTag("customer_address"),
        )
        ErrorText(s.errorRes)
        Spacer(Modifier.height(20.dp))
        PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("customer_save"), loading = s.saving)
        if (!s.isNew) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth().testTag("customer_delete")) {
                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                Text(" " + stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmDelete) DeleteCustomerDialog(s.name, s.balancePaise, onConfirm = { confirmDelete = false; vm.delete() }, onDismiss = { confirmDelete = false })
}

/** Deleting a customer who still owes money needs an explicit typed confirmation. */
@Composable
fun DeleteCustomerDialog(name: String, balancePaise: Long, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    var typed by remember { mutableStateOf("") }
    val needsTyping = balancePaise != 0L
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.customer_delete_title)) },
        text = {
            Column {
                Text(
                    if (needsTyping) stringResource(R.string.customer_delete_has_balance, name, Money.format(balancePaise))
                    else stringResource(R.string.customer_delete_body, name)
                )
                if (needsTyping) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(typed, { typed = it.take(10) }, singleLine = true, placeholder = { Text(stringResource(R.string.customer_delete_confirm_hint)) }, modifier = Modifier.testTag("delete_confirm_input"))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !needsTyping || typed.trim() == "DELETE", modifier = Modifier.testTag("delete_confirm")) {
                Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
