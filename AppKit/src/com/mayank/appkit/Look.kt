package com.mayank.appkit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The app's look. Each app picks one, so the apps no longer all look the same:
 * - CLASSIC: plain top bar with an accent underline, standard bottom bar.
 * - BOLD: coloured top bar and coloured bottom bar, square-ish corners.
 * - FLOATING: title in a floating pill, floating rounded bottom bar.
 * - SOFT: tinted header with big rounded bottom, very round cards, tinted bottom bar with round top.
 * - SHARP: cut corners, big heavy title with the app name above it, bottom bar with an underline marker.
 * - ELEGANT: serif titles, centred, thin lines, small corners, dot marker in the bottom bar.
 */
enum class Style { CLASSIC, BOLD, FLOATING, SOFT, SHARP, ELEGANT }

/** A main tab for [KitNavBar]. [tag] keeps the test tag the app's tests use. */
data class KitTab(val label: String, val emoji: String, val tag: String)

fun kitShapes(style: Style): Shapes = when (style) {
    Style.CLASSIC -> Shapes(RoundedCornerShape(6.dp), RoundedCornerShape(10.dp), RoundedCornerShape(16.dp), RoundedCornerShape(22.dp), RoundedCornerShape(28.dp))
    Style.BOLD -> Shapes(RoundedCornerShape(4.dp), RoundedCornerShape(6.dp), RoundedCornerShape(10.dp), RoundedCornerShape(14.dp), RoundedCornerShape(18.dp))
    Style.FLOATING -> Shapes(RoundedCornerShape(10.dp), RoundedCornerShape(16.dp), RoundedCornerShape(22.dp), RoundedCornerShape(28.dp), RoundedCornerShape(34.dp))
    Style.SOFT -> Shapes(RoundedCornerShape(12.dp), RoundedCornerShape(20.dp), RoundedCornerShape(26.dp), RoundedCornerShape(32.dp), RoundedCornerShape(40.dp))
    Style.SHARP -> Shapes(CutCornerShape(3.dp), CutCornerShape(5.dp), CutCornerShape(8.dp), CutCornerShape(12.dp), CutCornerShape(14.dp))
    Style.ELEGANT -> Shapes(RoundedCornerShape(2.dp), RoundedCornerShape(4.dp), RoundedCornerShape(6.dp), RoundedCornerShape(8.dp), RoundedCornerShape(12.dp))
}

/** The app's type scale with this look's title font. Body text stays the same for readability. */
fun kitTypography(base: Typography, style: Style): Typography {
    fun Typography.titles(family: FontFamily?, weight: FontWeight?) = copy(
        displaySmall = displaySmall.copy(fontFamily = family ?: displaySmall.fontFamily, fontWeight = weight ?: displaySmall.fontWeight),
        headlineMedium = headlineMedium.copy(fontFamily = family ?: headlineMedium.fontFamily, fontWeight = weight ?: headlineMedium.fontWeight),
        headlineSmall = headlineSmall.copy(fontFamily = family ?: headlineSmall.fontFamily, fontWeight = weight ?: headlineSmall.fontWeight),
        titleLarge = titleLarge.copy(fontFamily = family ?: titleLarge.fontFamily, fontWeight = weight ?: titleLarge.fontWeight),
        titleMedium = titleMedium.copy(fontFamily = family ?: titleMedium.fontFamily),
    )
    return when (style) {
        Style.ELEGANT -> base.titles(FontFamily.Serif, FontWeight.SemiBold)
        Style.SHARP -> base.titles(FontFamily.SansSerif, FontWeight.Black)
        Style.BOLD -> base.titles(null, FontWeight.ExtraBold)
        else -> base
    }
}

/** The top bar of a main tab, in the app's look. A 🎮 button (our games) is always added. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitTopBar(style: Style, title: String, appName: String, mark: String, actions: @Composable RowScope.() -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    val titleText: @Composable (Modifier) -> Unit = { m -> Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = m) }
    when (style) {
        Style.CLASSIC -> TopAppBar(
            title = {
                Column {
                    titleText(Modifier)
                    Box(Modifier.padding(top = 2.dp).width(28.dp).height(4.dp).background(cs.secondary, CircleShape))
                }
            },
            actions = { actions(); KitGamesButton() },
        )
        Style.BOLD -> TopAppBar(
            title = { Row(verticalAlignment = Alignment.CenterVertically) { Text("$mark ", fontSize = 22.sp); titleText(Modifier) } },
            actions = { CompositionLocalProvider(LocalContentColor provides cs.onPrimary) { actions(); KitGamesButton() } },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = cs.primary, titleContentColor = cs.onPrimary,
                actionIconContentColor = cs.onPrimary, navigationIconContentColor = cs.onPrimary,
            ),
        )
        Style.FLOATING -> Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Surface(shape = CircleShape, color = cs.surfaceContainerHigh, shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.heightIn(min = 52.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).background(cs.primary, CircleShape), contentAlignment = Alignment.Center) { Text(mark, fontSize = 18.sp) }
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                            Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    actions(); KitGamesButton()
                }
            }
        }
        Style.SOFT -> Box(
            Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(cs.primaryContainer, cs.primaryContainer.copy(alpha = 0.55f))), RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .statusBarsPadding()
                .padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("$mark  $appName", style = MaterialTheme.typography.labelMedium, color = cs.onPrimaryContainer.copy(alpha = 0.75f))
                    Text(title, style = MaterialTheme.typography.headlineSmall, color = cs.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                CompositionLocalProvider(LocalContentColor provides cs.onPrimaryContainer) { actions(); KitGamesButton() }
            }
        }
        Style.SHARP -> Column(Modifier.fillMaxWidth().background(cs.surface).statusBarsPadding()) {
            Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(appName.uppercase(), style = MaterialTheme.typography.labelSmall, color = cs.primary, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text(title, style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                actions(); KitGamesButton()
            }
            Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(3.dp).background(Brush.horizontalGradient(listOf(cs.primary, cs.secondary, cs.surface))))
        }
        Style.ELEGANT -> Column(Modifier.fillMaxWidth().background(cs.surface)) {
            CenterAlignedTopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { Text(mark, fontSize = 22.sp, modifier = Modifier.padding(start = 14.dp)) },
                actions = { actions(); KitGamesButton() },
            )
            HorizontalDivider(Modifier.padding(horizontal = 24.dp), thickness = 0.5.dp, color = cs.outline)
        }
    }
}

/** The bottom bar of the main tabs, in the app's look. Put [KitBanner] above it. */
@Composable
fun KitNavBar(style: Style, tabs: List<KitTab>, selected: Int, onSelect: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    when (style) {
        Style.CLASSIC, Style.BOLD -> {
            val bold = style == Style.BOLD
            NavigationBar(containerColor = if (bold) cs.primary else cs.surfaceContainer) {
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = i == selected, onClick = { onSelect(i) },
                        icon = { Text(t.emoji, style = MaterialTheme.typography.titleMedium) },
                        label = { Text(t.label, maxLines = 1) },
                        modifier = Modifier.testTag(t.tag),
                        colors = if (bold) NavigationBarItemDefaults.colors(
                            selectedTextColor = cs.onPrimary, unselectedTextColor = cs.onPrimary.copy(alpha = 0.7f),
                            indicatorColor = cs.onPrimary.copy(alpha = 0.22f),
                        ) else NavigationBarItemDefaults.colors(),
                    )
                }
            }
        }
        Style.FLOATING -> Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp)) {
            Surface(shape = RoundedCornerShape(30.dp), color = cs.surfaceContainerHigh, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    tabs.forEachIndexed { i, t ->
                        val on = i == selected
                        Column(
                            Modifier.weight(1f)
                                .background(if (on) cs.primary else cs.surfaceContainerHigh, RoundedCornerShape(24.dp))
                                .clickable { onSelect(i) }.testTag(t.tag)
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(t.emoji, fontSize = 20.sp)
                            Text(t.label, style = MaterialTheme.typography.labelSmall, color = if (on) cs.onPrimary else cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        Style.SOFT -> Surface(color = cs.primaryContainer, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp)) {
                tabs.forEachIndexed { i, t ->
                    val on = i == selected
                    Column(
                        Modifier.weight(1f).clickable { onSelect(i) }.testTag(t.tag).padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(width = 56.dp, height = 34.dp).background(if (on) cs.surface else cs.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text(t.emoji, fontSize = if (on) 22.sp else 19.sp) }
                        Text(t.label, style = MaterialTheme.typography.labelSmall, color = cs.onPrimaryContainer, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Style.SHARP -> Column(Modifier.background(cs.surface)) {
            HorizontalDivider(thickness = 1.dp, color = cs.outlineVariant)
            Row(Modifier.fillMaxWidth().navigationBarsPadding()) {
                tabs.forEachIndexed { i, t ->
                    val on = i == selected
                    Column(Modifier.weight(1f).clickable { onSelect(i) }.testTag(t.tag), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth(0.6f).height(3.dp).background(if (on) cs.primary else cs.surface))
                        Spacer(Modifier.height(6.dp))
                        Text(t.emoji, fontSize = 20.sp)
                        Text(t.label.uppercase(), style = MaterialTheme.typography.labelSmall, letterSpacing = 0.8.sp, color = if (on) cs.primary else cs.onSurfaceVariant, fontWeight = if (on) FontWeight.Black else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
        Style.ELEGANT -> Column(Modifier.background(cs.surface)) {
            HorizontalDivider(Modifier.padding(horizontal = 24.dp), thickness = 0.5.dp, color = cs.outline)
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 6.dp)) {
                tabs.forEachIndexed { i, t ->
                    val on = i == selected
                    Column(Modifier.weight(1f).clickable { onSelect(i) }.testTag(t.tag).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(t.emoji, fontSize = 20.sp)
                        Text(t.label, style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Serif), color = if (on) cs.primary else cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(Modifier.padding(top = 3.dp).size(5.dp).background(if (on) cs.primary else cs.surface, CircleShape))
                    }
                }
            }
        }
    }
}
