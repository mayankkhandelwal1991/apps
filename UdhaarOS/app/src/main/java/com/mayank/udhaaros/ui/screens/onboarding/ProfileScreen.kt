package com.mayank.udhaaros.ui.screens.onboarding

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.ui.components.PrimaryButton
import com.mayank.udhaaros.ui.screens.auth.ErrorText
import com.mayank.udhaaros.ui.screens.auth.LanguageToggle
import com.mayank.udhaaros.util.AppLanguage

/** Shop profile form, used for first-time onboarding and editing from Settings. */
@Composable
fun ProfileForm(
    vm: ProfileViewModel,
    phone: String,
    title: String,
    subtitle: String?,
    buttonText: String,
    showLanguage: Boolean,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.saved) { if (s.saved != null) { vm.consumeSaved(); onSaved() } }
    Column(modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = s.ownerName, onValueChange = vm::onOwner,
            label = { Text(stringResource(R.string.profile_owner_name)) },
            singleLine = true, isError = s.ownerErrorRes != null,
            supportingText = s.ownerErrorRes?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("profile_owner"),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.shopName, onValueChange = vm::onShop,
            label = { Text(stringResource(R.string.profile_shop_name)) },
            singleLine = true, isError = s.shopErrorRes != null,
            supportingText = s.shopErrorRes?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().testTag("profile_shop"),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = phone, onValueChange = {}, enabled = false,
            label = { Text(stringResource(R.string.profile_phone)) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (showLanguage) {
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LanguageToggle()
        }
        ErrorText(s.errorRes)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(buttonText, { vm.save(AppLanguage.current()) }, Modifier.testTag("profile_save"), loading = s.saving)
    }
}
