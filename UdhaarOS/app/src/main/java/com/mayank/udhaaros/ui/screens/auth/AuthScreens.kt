package com.mayank.udhaaros.ui.screens.auth

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.ui.components.PrimaryButton
import com.mayank.udhaaros.ui.theme.LocalLedgerColors
import com.mayank.udhaaros.util.AppLanguage
import kotlinx.coroutines.launch

@Composable
fun LanguageToggle(modifier: Modifier = Modifier, onChanged: (String) -> Unit = {}) {
    val current = AppLanguage.current()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        FilterChip(selected = current == AppLanguage.EN, onClick = { AppLanguage.set(AppLanguage.EN); onChanged(AppLanguage.EN) }, label = { Text("English") })
        FilterChip(selected = current == AppLanguage.HI, onClick = { AppLanguage.set(AppLanguage.HI); onChanged(AppLanguage.HI) }, label = { Text("हिंदी") })
    }
}

@Composable
private fun BrandHeader() {
    val lc = LocalLedgerColors.current
    Box(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(lc.heroStart, lc.heroEnd)))
            .statusBarsPadding().padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(MaterialTheme.shapes.medium).background(Color(0xFF0F5C4C))) {
                Icon(painterResource(R.drawable.ic_launcher_foreground), null, tint = Color.Unspecified, modifier = Modifier.size(56.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BrandHeader()
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(20.dp))
            listOf(R.string.welcome_point_1, R.string.welcome_point_2, R.string.welcome_point_3, R.string.welcome_point_4).forEach {
                Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.welcome_language), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            LanguageToggle()
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.welcome_disclaimer), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(Modifier.navigationBarsPadding().padding(24.dp)) {
            PrimaryButton(stringResource(R.string.welcome_cta), onStart, Modifier.testTag("welcome_start"))
        }
    }
}

/**
 * Login screen: Google sign-in ([googleMode]) or phone + OTP. With a [lockedPhone] / in
 * re-auth mode it verifies the already signed-in user (before account deletion) and calls [onVerified].
 */
@Composable
fun LoginScreen(
    vm: LoginViewModel,
    onVerified: () -> Unit = {},
    onOpenTerms: () -> Unit = {},
    title: String = stringResource(R.string.login_title),
    lockedPhone: String? = null,
    googleMode: Boolean = false,
    showTerms: Boolean = true,
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(lockedPhone) { lockedPhone?.let { vm.prefillPhone(it) } }
    LaunchedEffect(s.signedIn) { if (s.signedIn) onVerified() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        BrandHeader()
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp)) {
            if (googleMode) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.login_google_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
                PrimaryButton(
                    stringResource(R.string.login_google_button),
                    {
                        activity?.let { a ->
                            vm.onGoogleStarted()
                            scope.launch { vm.onGoogleResult(GoogleSignIn.requestIdToken(a)) }
                        }
                    },
                    Modifier.testTag("login_google"),
                    loading = s.googleLoading,
                )
                ErrorText(s.errorRes)
                if (showTerms) {
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onOpenTerms, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.login_terms), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            } else if (s.step == LoginUiState.Step.PHONE) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.login_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = s.phone,
                    onValueChange = vm::onPhoneChange,
                    enabled = lockedPhone == null,
                    label = { Text(stringResource(R.string.login_phone_label)) },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    isError = s.phoneErrorRes != null,
                    supportingText = s.phoneErrorRes?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { activity?.let { vm.sendOtp(it) } }),
                    modifier = Modifier.fillMaxWidth().testTag("login_phone"),
                    textStyle = MaterialTheme.typography.titleLarge,
                )
                ErrorText(s.errorRes)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(stringResource(R.string.login_send_otp), { activity?.let { vm.sendOtp(it) } }, Modifier.testTag("login_send"), loading = s.sending)
                if (lockedPhone == null) {
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onOpenTerms, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.login_terms), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            } else {
                Text(stringResource(R.string.otp_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.otp_subtitle, "+91 " + s.phone), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = s.code,
                    onValueChange = vm::onCodeChange,
                    label = { Text(stringResource(R.string.otp_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { vm.verify() }),
                    modifier = Modifier.fillMaxWidth().testTag("login_code"),
                    textStyle = MaterialTheme.typography.headlineSmall,
                )
                ErrorText(s.errorRes)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(stringResource(R.string.otp_verify), vm::verify, Modifier.testTag("login_verify"), enabled = s.code.length == 6, loading = s.verifying)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (lockedPhone == null) TextButton(onClick = vm::changeNumber) { Text(stringResource(R.string.otp_change_number)) } else Spacer(Modifier)
                    TextButton(onClick = { activity?.let { vm.sendOtp(it, resend = true) } }, enabled = s.resendSeconds == 0 && !s.sending) {
                        Text(if (s.resendSeconds > 0) stringResource(R.string.otp_resend_in, s.resendSeconds) else stringResource(R.string.otp_resend))
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorText(res: Int?) {
    if (res != null) {
        Spacer(Modifier.height(8.dp))
        Text(stringResource(res), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}
