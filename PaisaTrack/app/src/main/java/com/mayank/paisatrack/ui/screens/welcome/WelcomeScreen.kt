package com.mayank.paisatrack.ui.screens.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mayank.paisatrack.R
import com.mayank.paisatrack.ui.components.PrimaryButton
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import com.mayank.paisatrack.util.AppLanguage

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val mc = LocalMoneyColors.current
    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(mc.heroStart, mc.heroEnd)))
                .statusBarsPadding().padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(MaterialTheme.shapes.medium).background(Color.White.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Text("₹", style = MaterialTheme.typography.headlineMedium, color = mc.accent)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(stringResource(R.string.welcome_tagline), style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineSmall)
            listOf(
                "🧾" to R.string.welcome_point_1, "🎯" to R.string.welcome_point_2,
                "👨‍👩‍👧" to R.string.welcome_point_3, "🔒" to R.string.welcome_point_4,
            ).forEach { (e, res) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(14.dp))
                    Text(stringResource(res), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.language_label), style = MaterialTheme.typography.titleSmall)
            val current = AppLanguage.current()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = current == AppLanguage.EN, onClick = { AppLanguage.set(AppLanguage.EN) }, label = { Text("English") }, modifier = Modifier.testTag("lang_en"))
                FilterChip(selected = current == AppLanguage.HI, onClick = { AppLanguage.set(AppLanguage.HI) }, label = { Text("हिंदी") }, modifier = Modifier.testTag("lang_hi"))
            }
            Text(stringResource(R.string.welcome_privacy), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryButton(stringResource(R.string.welcome_start), onStart, Modifier.navigationBarsPadding().padding(24.dp).testTag("welcome_start"))
    }
}
