package com.mayank.foodchain

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LevelSelect
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import com.mayank.gamekit.rememberSpeaker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private const val CARD_DP = 78f

/** Painted habitat behind the cards. */
fun DrawScope.habitat(h: Habitat, t: Float) {
    val w = size.width; val hh = size.height
    val water = h == Habitat.OCEAN
    val (top, bottom) = when (h) {
        Habitat.OCEAN -> Color(0xFF4FC3F7) to Color(0xFF01579B)
        Habitat.SAVANNA -> Color(0xFFFFE0B2) to Color(0xFFFFB74D)
        Habitat.POND -> Color(0xFFB3E5FC) to Color(0xFF81D4FA)
        else -> Color(0xFFB3E5FC) to Color(0xFFE1F5FE)
    }
    drawRect(Brush.verticalGradient(listOf(top, bottom)))
    if (water) {
        for (k in 0 until 12) { val y = hh * (1 - ((t * .05f + k / 12f) % 1f)); drawCircle(Color.White.copy(alpha = .35f), w * .012f, Offset(w * ((k * 37 % 100) / 100f) + sin(t + k) * 6f, y), style = Stroke(2f)) }
        for (k in 0 until 6) { val x = w * (k / 5f); val sway = sin(t + k) * w * .03f
            drawLine(Color(0xFF2E7D32), Offset(x, hh), Offset(x + sway, hh * .78f), w * .02f, StrokeCap.Round) }
        drawRect(Color(0xFFE6C88A), Offset(0f, hh * .94f), Size(w, hh * .06f))
        // light rays from the surface
        for (k in 0 until 4) drawLine(Color.White.copy(alpha = .08f), Offset(w * (.1f + k * .25f), 0f), Offset(w * (.0f + k * .25f), hh * .7f), w * .08f)
        return
    }
    // clouds
    for (k in 0 until 2) { val cx = (w * (.3f + k * .45f) + t * 6f) % (w * 1.2f) - w * .1f; val cy = hh * (.07f + k * .05f)
        drawCircle(Color.White.copy(alpha = .8f), w * .05f, Offset(cx, cy)); drawCircle(Color.White.copy(alpha = .8f), w * .065f, Offset(cx + w * .06f, cy - hh * .01f)); drawCircle(Color.White.copy(alpha = .8f), w * .045f, Offset(cx + w * .12f, cy)) }
    val ground = when (h) { Habitat.SAVANNA -> Color(0xFFD4A15A); Habitat.FIELD -> Color(0xFFE5C66B); Habitat.POND -> Color(0xFF7CB342); else -> Color(0xFF8BC34A) }
    val hill = Path().apply { moveTo(0f, hh * .3f); cubicTo(w * .3f, hh * .22f, w * .6f, hh * .36f, w, hh * .28f); lineTo(w, hh); lineTo(0f, hh); close() }
    drawPath(hill, Brush.verticalGradient(listOf(ground, ground.copy(red = ground.red * .8f, green = ground.green * .85f)), hh * .25f, hh))
    if (h == Habitat.POND) drawOval(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1))), Offset(w * .2f, hh * .55f), Size(w * .6f, hh * .3f))
    for (k in 0 until 30) { val x = (k * 53 % 100) / 100f * w; val y = hh * (.35f + (k * 29 % 60) / 100f)
        drawLine(Color(0x55336600), Offset(x, y), Offset(x + 3f, y - hh * .02f), 3f, StrokeCap.Round) }
}

/** An arrow from [a] to [b] that stops at the card edges, with energy dots flowing along it. */
fun DrawScope.arrow(a: Offset, b: Offset, gap: Float, color: Color, flow: Float, width: Float) {
    val d = b - a; val len = hypot(d.x, d.y); if (len < gap * 2) return
    val u = d / len
    val s = a + u * gap; val e = b - u * gap
    val bend = Offset(-u.y, u.x) * (len * .12f)
    val mid = (s + e) / 2f + bend
    val path = Path().apply { moveTo(s.x, s.y); quadraticBezierTo(mid.x, mid.y, e.x, e.y) }
    drawPath(path, Color.White, style = Stroke(width * 1.8f, cap = StrokeCap.Round))
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round))
    val ang = atan2(e.y - mid.y, e.x - mid.x)
    val head = Path().apply {
        moveTo(e.x, e.y)
        lineTo(e.x - cos(ang - .5f) * width * 3.2f, e.y - sin(ang - .5f) * width * 3.2f)
        lineTo(e.x - cos(ang + .5f) * width * 3.2f, e.y - sin(ang + .5f) * width * 3.2f); close()
    }
    drawPath(head, color)
    for (k in 0 until 3) { val q = (flow + k / 3f) % 1f
        val p = s * ((1 - q) * (1 - q)) + mid * (2 * q * (1 - q)) + e * (q * q)
        drawCircle(Color(0xFFFFF59D), width * .55f, p) }
}

@Composable
fun FoodGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val chain = remember { Chain(Levels.level(n, today)) }
    val lv = chain.level
    val h = chain.habitat
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Being?>(null) }
    var dragFrom by remember { mutableStateOf<Being?>(null) }
    var dragTo by remember { mutableStateOf<Offset?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf<Being?>(null) }           // the card that shakes
    var oops by remember { mutableStateOf(false) }                 // the wrong-arrow note stays pink until the next arrow
    var munch by remember { mutableStateOf<Being?>(null) }
    var panel by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val chomp = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val flow by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_200, easing = LinearEasing)), label = "f")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)

    fun ask() { val nx = chain.next; if (nx != null) speaker.say("Who eats the ${chain.end.title.lowercase()}?".let { if (chain.end == Being.SUN) "Which living thing uses the Sun's light to make food?" else it }) }
    LaunchedEffect(Unit) { delay(500); speaker.say("${h.title}! Draw arrows from each thing to what eats it, starting with the Sun."); delay(3_500); ask() }

    fun link(from: Being, to: Being) {
        when (chain.link(from, to)) {
            Link.IGNORED -> { if (from != chain.end) { note = "Start your arrow from the ${chain.end.title.lowercase()}."; kit.sound.play("tap") } }
            Link.WRONG -> {
                kit.sound.play("error"); kit.sound.buzz(25); bad = to; oops = true
                note = if (from == Being.SUN) "The ${to.title} can't make food from sunlight." else "The ${to.title} does not eat the ${from.title}."
                speaker.say(note!!)
                scope.launch { shake.snapTo(0f); shake.animateTo(0f, keyframes { durationMillis = 400; -12f at 60; 12f at 140; -8f at 220; 6f at 300 }); bad = null }
            }
            Link.RIGHT, Link.DONE -> {
                kit.sound.play("munch"); kit.sound.play("star"); munch = to; oops = false; note = "${to.emoji} ${to.eats}"
                speaker.say("Yes! The ${to.title}. ${to.eats}")
                scope.launch { chomp.snapTo(.6f); chomp.animateTo(1f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessLow)); munch = null }
                if (chain.done) {
                    if (n == Levels.DAILY) { if (chain.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", chain.stars) } else kit.prefs.setStars(n, chain.stars)
                    scope.launch { delay(2_600); kit.sound.play("complete"); note = h.fact; speaker.say("You built the food chain! ${h.fact}"); delay(4_200); kit.sound.play("win"); panel = true }
                } else scope.launch { delay(2_800); ask() }
            }
        }
        picked = null; tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFDCEDC8), Color(0xFFAED581))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "chain_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily chain" else "${h.title} · $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("Arrows: ${chain.linked - 1} of ${h.chain.size - 1}", style = Kid.copy(color = Color(0xFF33691E), fontSize = 14.sp), modifier = Modifier.testTag("link_${chain.linked - 1}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 60.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (oops) Color(0xFFFFEBEE) else Color.White).padding(10.dp), contentAlignment = Alignment.Center) {
                val text = note ?: if (chain.end == Being.SUN) "Draw an arrow from the Sun ☀️ to the plant that uses its light." else "Draw an arrow from the ${chain.end.title} ${chain.end.emoji} to what eats it."
                Text(text, style = Kid.copy(fontSize = 16.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag(if (chain.done) "chain_done" else if (oops) "wrong" else "note"))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                // drags are read here, on the parent: the cards sit on top of the scene, so a drag that starts on a card
                // would never reach the scene canvas. A drag past touch slop cancels the card's tap.
                .pointerInput(Unit) {
                    val cardR = CARD_DP * density * .6f
                    fun at(o: Offset) = lv.cards.firstOrNull { hypot(it.x * size.width - o.x, it.y * size.height - o.y) < cardR }
                    detectDragGestures(
                        onDragStart = { o -> dragFrom = at(o)?.being; dragTo = o },
                        onDrag = { ch, _ -> dragTo = ch.position },
                        onDragEnd = { val f = dragFrom; val to = dragTo?.let { at(it) }?.being; dragFrom = null; dragTo = null; if (f != null && to != null && to != f) link(f, to) },
                        onDragCancel = { dragFrom = null; dragTo = null },
                    )
                }) {
                val dens = LocalDensity.current.density
                val w = constraints.maxWidth.toFloat(); val hh = constraints.maxHeight.toFloat()
                val cardPx = CARD_DP * dens
                fun pos(c: Card) = Offset(c.x * w, c.y * hh)
                @Suppress("UNUSED_EXPRESSION") tick
                Canvas(Modifier.fillMaxSize().testTag("scene")) {
                    habitat(h, t)
                    val byBeing = lv.cards.associateBy { it.being }
                    for (i in 1 until chain.linked) {
                        val a = pos(byBeing.getValue(h.chain[i - 1])); val b = pos(byBeing.getValue(h.chain[i]))
                        arrow(a, b, cardPx * .55f, if (chain.done) Color(0xFFFF9800) else Color(0xFF43A047), flow, 7f * dens / 2.6f + 4f)
                    }
                    val from = dragFrom; val to = dragTo
                    if (from != null && to != null) {
                        val a = pos(byBeing.getValue(from))
                        drawLine(Color.White, a, to, 8f, StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), flow * 32f))
                        drawCircle(Color.White, 12f, to)
                    }
                }
                for (c in lv.cards) {
                    val b = c.being
                    val inChain = h.chain.indexOf(b).let { it in 0 until chain.linked }
                    val isEnd = b == chain.end && !chain.done
                    val sel = picked == b
                    val o = pos(c)
                    Column(Modifier.offset(((o.x - cardPx / 2) / dens).dp + if (bad == b) shake.value.dp else 0.dp, ((o.y - cardPx / 2) / dens).dp)
                        .scale(if (munch == b) chomp.value else if (isEnd) 1f + .05f * pulse else 1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(CARD_DP.dp).shadow(if (sel) 14.dp else 6.dp, CircleShape).clip(CircleShape)
                            .background(if (b == Being.SUN) Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300))) else Brush.radialGradient(listOf(Color.White, if (inChain) Color(0xFFC8E6C9) else Color(0xFFF5F5F5))))
                            .border(if (sel || isEnd) 4.dp else 2.dp, if (sel) Color(0xFFFF9800) else if (isEnd) Color(0xFF43A047) else Color.White, CircleShape)
                            .clickable {
                                val s = picked
                                when { s == null -> { kit.sound.play("tap"); picked = b }; s == b -> picked = null; else -> link(s, b) }
                                tick++
                            }.testTag("card_${b.name}"), contentAlignment = Alignment.Center) {
                            Text(b.emoji, fontSize = 38.sp)
                        }
                        Text(b.title.replaceFirstChar { it.uppercase() }, style = Kid.copy(fontSize = 12.sp, color = Ink), modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xCCFFFFFF)).padding(horizontal = 5.dp))
                        if (lv.labels && inChain) Text(h.role(b).title, style = Kid.copy(fontSize = 10.sp, color = Color.White), modifier = Modifier.padding(top = 2.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF558B2F)).padding(horizontal = 5.dp))
                    }
                }
            }
        }
        if (chain.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good work!", "Great chain!", "Nature expert!")[chain.stars - 1])
        Stars(chain.stars)
        Text(h.chain.joinToString(" → ") { it.emoji }, fontSize = 24.sp)
        Text(if (chain.mistakes == 0) "No wrong arrows!" else "${chain.mistakes} wrong arrow" + (if (chain.mistakes > 1) "s" else ""), style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next chain", p.secondary, Modifier.fillMaxWidth(), emoji = "🌿", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Chains", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: sun → carrot → rabbit → fox with flowing arrows. */
@Composable
fun LogoChain(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val f by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_200, easing = LinearEasing)), label = "f")
    val items = listOf("☀️", "🥕", "🐇", "🦊")
    Box(modifier.size(200.dp, 110.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            for (i in 0 until 3) { val a = Offset(size.width * (.12f + i * .25f), size.height * (if (i % 2 == 0) .35f else .65f)); val b = Offset(size.width * (.12f + (i + 1) * .25f), size.height * (if (i % 2 == 1) .35f else .65f))
                arrow(a, b, size.height * .2f, Color(0xFF43A047), f, 8f) }
        }
        for ((i, e) in items.withIndex()) Text(e, fontSize = 30.sp, modifier = Modifier.offset((200 * (.12f + i * .25f) - 20).dp, (110 * (if (i % 2 == 0) .35f else .65f) - 22).dp))
    }
}
