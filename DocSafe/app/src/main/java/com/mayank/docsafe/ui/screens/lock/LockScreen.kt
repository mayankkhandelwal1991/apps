package com.mayank.docsafe.ui.screens.lock

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.docsafe.R
import com.mayank.docsafe.ui.components.PrimaryButton
import com.mayank.docsafe.ui.container

/**
 * Covers [content] while the app is locked. The app stays composed underneath, so the open screen
 * and any pending camera / photo-picker result survive a re-lock.
 */
@Composable
fun LockGate(content: @Composable () -> Unit) {
    val lock = container().lock
    val locked by lock.locked.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        content()
        if (locked) LockOverlay { activity, title -> lock.authenticate(activity, title) { lock.unlock() } }
    }
}

@Composable
private fun LockOverlay(ask: (FragmentActivity, String) -> Unit) {
    val activity = LocalContext.current as FragmentActivity
    val title = stringResource(R.string.lock_prompt)
    LaunchedEffect(Unit) { ask(activity, title) }
    BackHandler { activity.finish() }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Column(
        Modifier.fillMaxSize().padding(32.dp).testTag("lock_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🔐", style = MaterialTheme.typography.displayMedium)
        Text(stringResource(R.string.lock_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(stringResource(R.string.lock_body), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PrimaryButton(stringResource(R.string.lock_unlock), { ask(activity, title) }, Modifier.testTag("unlock"))
    } }
}
