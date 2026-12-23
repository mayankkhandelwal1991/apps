package com.mayank.gamekit

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val TitleShadow = Shadow(Color.Black.copy(alpha = .35f), Offset(0f, 4f), 6f)

/** Game logo in a glossy disc that rocks gently. */
@Composable
internal fun Logo(size: Int, disc: Boolean = true) {
    val kit = LocalKit.current
    val t = rememberInfiniteTransition(label = "logo")
    val wob = t.animateFloat(-6f, 6f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "wob")
    Box(
        Modifier.size(size.dp).graphicsLayer { rotationZ = wob.value }.let {
            if (disc) it.shadow(18.dp, CircleShape).clip(CircleShape).background(Brush.radialGradient(listOf(Color.White, kit.p.accent.lighter(0.5f)))) else it
        },
        contentAlignment = Alignment.Center,
    ) { kit.info.logoArt?.invoke(Modifier.fillMaxSize().padding((size * (if (disc) .2f else .08f)).dp)) ?: Text(kit.info.logo, fontSize = (size * (if (disc) .5f else .72f)).sp) }
}

/** The game's name in bouncing letters. Read out as one text. */
@Composable
internal fun WaveTitle(name: String, colors: List<Color> = listOf(Color.White), maxSize: Int = 42) {
    val lines = remember(name) {
        val out = ArrayList<String>()
        name.split(" ").forEach { w -> if (out.isNotEmpty() && out.last().length + w.length < 12) out[out.lastIndex] = out.last() + " " + w else out += w }
        out
    }
    val size = minOf(maxSize.toFloat(), 300f / (lines.maxOf { it.length } * .62f))
    val t = rememberInfiniteTransition(label = "title")
    val f = t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "f")
    Column(Modifier.clearAndSetSemantics { text = AnnotatedString(name) }, horizontalAlignment = Alignment.CenterHorizontally) {
        var k = 0
        lines.forEach { line ->
            Row {
                line.forEach { ch ->
                    val i = k++
                    Text(ch.toString(), style = Kid.copy(color = colors[i % colors.size], fontSize = size.sp, shadow = Shadow(Color.Black.copy(alpha = .4f), Offset(0f, 7f), 5f)),
                        modifier = Modifier.graphicsLayer { translationY = -maxOf(0f, sin((f.value * 2 - i * .07f) * 2 * PI.toFloat())) * 7 * density })
                }
            }
        }
    }
}

/** The logo area, different for every [HomeStyle]. */
@Composable
private fun Hero() {
    val kit = LocalKit.current; val p = kit.p; val look = kit.look
    val t = rememberInfiniteTransition(label = "hero")
    val turn = t.animateFloat(0f, 1f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "turn")
    val bob = t.animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val bright = listOf(Color.White, Color(0xFFFFE27A))
    when (look.home) {
        HomeStyle.ORBIT -> {
            Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) { drawCircle(Color.White.copy(alpha = .35f), size.minDimension * .43f, style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 16f)))) }
                Logo(136)
                look.decor.forEachIndexed { i, e ->
                    Text(e, fontSize = 32.sp, modifier = Modifier.graphicsLayer { val a = (turn.value + i / look.decor.size.toFloat()) * 2 * PI.toFloat(); translationX = cos(a) * 99 * density; translationY = sin(a) * 99 * density })
                }
            }
            WaveTitle(kit.info.name, bright)
        }
        HomeStyle.SIGN -> {
            Logo(132)
            Box(Modifier.offset(y = (-14).dp).graphicsLayer { transformOrigin = TransformOrigin(.5f, -.4f); rotationZ = -2f + 4f * bob.value }, contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    val u = 1.dp.toPx(); val wood = Color(0xFFB9783F)
                    for (x in listOf(.18f, .82f)) drawLine(Color(0xFF6D4326), Offset(size.width * x, -26 * u), Offset(size.width * x, 10 * u), 4 * u)
                    drawRoundRect(wood.darker(.35f), Offset(0f, 6 * u), size, CornerRadius(20 * u)); drawRoundRect(wood, size = size, cornerRadius = CornerRadius(20 * u))
                    for (k in 1..3) drawLine(wood.darker(.14f), Offset(14 * u, size.height * k / 4), Offset(size.width - 14 * u, size.height * k / 4 + (k - 2) * 4 * u), 2 * u)
                    drawRoundRect(wood.lighter(.35f), Offset(5 * u, 5 * u), Size(size.width - 10 * u, size.height - 10 * u), CornerRadius(16 * u), style = Stroke(2.5f * u))
                }
                Box(Modifier.padding(horizontal = 26.dp, vertical = 14.dp)) { WaveTitle(kit.info.name, listOf(Color.White), 36) }
            }
        }
        HomeStyle.STAGE -> {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2, size.height * .5f); val r = size.height * .62f
                    rotate(turn.value * 360f, c) { for (i in 0 until 12) drawArc(Color.White.copy(alpha = .28f), i * 30f, 15f, true, c - Offset(r, r), Size(2 * r, 2 * r)) }
                    val u = 1.dp.toPx(); val y = size.height * .86f
                    drawOval(p.primary.darker(.35f), Offset(c.x - 96 * u, y - 6 * u), Size(192 * u, 34 * u)); drawOval(p.accent, Offset(c.x - 96 * u, y - 14 * u), Size(192 * u, 34 * u)); drawOval(p.accent.lighter(.45f), Offset(c.x - 78 * u, y - 10 * u), Size(156 * u, 22 * u))
                }
                Box(Modifier.offset(y = (-8).dp).graphicsLayer { translationY = -14 * bob.value * density; scaleY = .97f + .05f * bob.value }) { Logo(150, disc = false) }
                look.decor.take(2).forEachIndexed { i, e -> Text(e, fontSize = 38.sp, modifier = Modifier.align(if (i == 0) Alignment.CenterStart else Alignment.CenterEnd).padding(horizontal = 34.dp).graphicsLayer { translationY = (if (i == 0) bob.value else 1 - bob.value) * 18 * density; rotationZ = (bob.value - .5f) * 24 }) }
            }
            WaveTitle(kit.info.name, bright)
        }
        HomeStyle.SHEET -> {
            WaveTitle(kit.info.name, bright, 44)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(look.decor[0], fontSize = 40.sp, modifier = Modifier.graphicsLayer { translationY = -12 * bob.value * density })
                Logo(140)
                Text(look.decor[1], fontSize = 40.sp, modifier = Modifier.graphicsLayer { translationY = -12 * (1 - bob.value) * density })
            }
        }
        HomeStyle.POSTER -> {
            Box(Modifier.graphicsLayer { rotationZ = -3f + 1.5f * bob.value }.shadow(14.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).padding(9.dp)) {
                Box(Modifier.size(210.dp, 158.dp).clip(RoundedCornerShape(19.dp)).background(Brush.verticalGradient(listOf(p.accent.lighter(.5f), p.secondary.lighter(.35f)))), contentAlignment = Alignment.Center) {
                    look.decor.forEachIndexed { i, e -> Text(e, fontSize = 28.sp, modifier = Modifier.align(listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd)[i % 4]).padding(9.dp).graphicsLayer { rotationZ = (bob.value - .5f) * 26 }) }
                    Box(Modifier.graphicsLayer { translationY = -8 * bob.value * density }) { Logo(122, disc = false) }
                }
            }
            Spacer(Modifier.height(14.dp))
            WaveTitle(kit.info.name, bright)
        }
    }
}

/** A plain, labelled link to another of our apps on Google Play. It must not look like a game button. */
@Composable
internal fun AppLink(emoji: String, title: String, sub: String, tag: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().testTag(tag).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF1F1F1)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 24.sp)
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(title, style = Kid.copy(fontSize = 16.sp, color = Color(0xFF3C3C3C)))
            Text(sub, maxLines = 1, style = Kid.copy(fontSize = 11.sp, color = Color(0xFF5F5F5F)))
        }
        AdTag()
    }
}

@Composable
internal fun HomeScreen(onPlay: () -> Unit, onDaily: () -> Unit, onPanel: (String) -> Unit, onRate: () -> Unit, onShare: () -> Unit, onKidsQuiz: () -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val t = rememberInfiniteTransition(label = "play")
    val pulse = t.animateFloat(1f, 1.045f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, spring(.65f, 160f)) }
    val sheet = kit.look.home == HomeStyle.SHEET
    GameBackground(p, vivid = true) {
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        // Shrinks everything a little on short screens, so the links at the bottom are visible without scrolling.
        val d = LocalDensity.current; val fit = (maxHeight / 735.dp).coerceIn(.74f, 1f)
        CompositionLocalProvider(LocalDensity provides Density(d.density * fit, d.fontScale)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(12.dp))
            Hero()
            Text(kit.info.tagline, style = Kid.copy(color = Color.White, fontSize = 17.sp, textAlign = TextAlign.Center, shadow = TitleShadow), modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))
            Spacer(Modifier.height(6.dp))
            Column(
                Modifier.widthIn(max = 420.dp).graphicsLayer { translationY = (1 - rise.value) * 120 * density; alpha = rise.value.coerceIn(0f, 1f) }
                    .let { if (sheet) it.padding(horizontal = 14.dp).clip(RoundedCornerShape(32.dp)).background(p.primary.darker(.45f).copy(alpha = .55f)).padding(vertical = 18.dp) else it }
                    .padding(horizontal = if (sheet) 18.dp else 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                BigButton("PLAY", p.secondary, Modifier.fillMaxWidth().graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }, emoji = "▶️", height = 66.dp, fontSize = 28, tag = "menu_play", onClick = onPlay)
                kit.info.dailyLabel?.let { BigButton(it, p.accent.darker(0.1f), Modifier.fillMaxWidth(), emoji = "📅", height = 50.dp, fontSize = 19, tag = "menu_daily", onClick = onDaily) }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                    val b: Dp = 48.dp
                    RoundButton("⚙️", p.primary, size = b, label = "Settings", tag = "menu_settings") { onPanel("settings") }
                    RoundButton("❓", p.primary, size = b, label = "Help", tag = "menu_help") { onPanel("help") }
                    RoundButton("⭐", p.accent.darker(0.15f), size = b, label = "Rate us", tag = "menu_rate", onClick = onRate)
                    RoundButton("📤", p.accent.darker(0.15f), size = b, label = "Share", tag = "menu_share", onClick = onShare)
                }
                if (Promo.places?.button == true) AppLink("🎮", "More games", "See our games on Google Play", "menu_more") { onPanel("more") }
                AppLink("🎓", "Kids Quiz", "Get it on Google Play ↗", "menu_kidsquiz", onKidsQuiz)
            }
            Spacer(Modifier.height(18.dp))
        }
        }
        }
    }
}

/** Ribbon that flies across when a level starts. Never blocks touches. */
@Composable
internal fun LevelIntro(text: String, done: () -> Unit) {
    val kit = LocalKit.current; val p = kit.p
    val x = remember { Animatable(-1.2f) }
    LaunchedEffect(text) { x.snapTo(-1.2f); x.animateTo(0f, spring(.7f, 420f)); kotlinx.coroutines.delay(380); x.animateTo(1.3f, tween(260, easing = FastOutLinearInEasing)); done() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
            Modifier.fillMaxWidth().graphicsLayer { translationX = x.value * size.width; rotationZ = -4f }
                .background(Brush.horizontalGradient(listOf(p.accent, p.secondary, p.accent))).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(kit.look.decor[0], fontSize = 30.sp)
            Text("  $text  ", style = Kid.copy(color = Color.White, fontSize = 32.sp, shadow = TitleShadow))
            Text(kit.look.decor[1], fontSize = 30.sp)
        }
    }
}
