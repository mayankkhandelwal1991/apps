package com.mayank.littlegarden

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.GameBackground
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val Leaf = Color(0xFF3CB45A)
private enum class Fx { DROPS, RAYS, BUG, PICK, NO }

@Composable
fun GardenGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private fun orderWords(o: Map<Crop, Int>) = o.entries.joinToString(" and ") { (c, k) -> c.count(k) }

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val g = remember { Garden(Levels.level(n, today)) }
    val lv = g.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var tool by remember { mutableStateOf<Tool>(Tool.Seed(lv.order.keys.first())) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val grow = remember { List(lv.plots) { Animatable(1f) } }
    val fx = remember { List(lv.plots) { Animatable(1f) } }
    val fxKind = remember { Array(lv.plots) { Fx.NO } }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4_000, easing = LinearEasing)), label = "loop")
    val sway by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "sway")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Let's grow ${orderWords(lv.order)}!") }

    fun use(i: Int) {
        if (done) return
        val before = g.plots[i].need
        val res = g.use(tool, i); tick++
        fun play(kind: Fx) { fxKind[i] = kind; scope.launch { fx[i].snapTo(0f); fx[i].animateTo(1f, tween(if (kind == Fx.NO) 400 else 900)) } }
        fun bounce() = scope.launch { grow[i].snapTo(.6f); grow[i].animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        when (res) {
            Result.PLANTED -> { kit.sound.play("pop"); bounce() }
            Result.GREW, Result.RIPE -> {
                play(when (before) { Need.WATER -> Fx.DROPS; Need.SUN -> Fx.RAYS; else -> Fx.BUG }); bounce()
                kit.sound.play(if (res == Result.RIPE) "hint" else "star", 1f + g.plots[i].stage * .1f)
                if (res == Result.RIPE) speaker.say("Ready to pick!")
            }
            Result.PICKED -> {
                play(Fx.PICK); kit.sound.play("tap", 1.2f); kit.sound.buzz(20)
                if (g.done) {
                    done = true
                    if (n == Levels.DAILY) { if (g.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", g.stars) } else kit.prefs.setStars(n, g.stars)
                    scope.launch { delay(300); kit.sound.play("complete"); delay(500); kit.sound.play("win"); speaker.say("What a harvest!"); delay(1_600); panel = true }
                }
            }
            Result.WRONG -> {
                play(Fx.NO); kit.sound.play("error", 1.3f)
                val nd = g.plots[i].need
                speaker.say(when { nd == null -> "It's ready. Use the hand to pick it!"; lv.readThePlant -> "Look at the plant. What does it need?"
                    else -> when (nd) { Need.WATER -> "It needs water!"; Need.SUN -> "It needs sunshine!"; Need.BUG -> "Shoo the ladybird with your hand!" } })
            }
            Result.NOTHING -> kit.sound.play("click", .8f)
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "garden_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily garden" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text("Basket", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                @Suppress("UNUSED_EXPRESSION") tick
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((c, k) in lv.order) {
                        val got = minOf(k, g.basket[c] ?: 0)
                        Box(Modifier.clip(RoundedCornerShape(14.dp)).background(if (got >= k) Color(0xFF2ECC71) else Color.White.copy(alpha = .9f)).padding(horizontal = 8.dp, vertical = 4.dp).testTag("want_${c.name}_${k - got}")) {
                            Text("${c.emoji} $got/$k", style = Kid.copy(fontSize = 16.sp, color = if (got >= k) Color.White else Ink))
                        }
                    }
                }
            }
            // the garden
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))) {
                Canvas(Modifier.fillMaxSize()) { sky(t) }
                Column(Modifier.fillMaxSize().padding(top = 70.dp, start = 10.dp, end = 10.dp, bottom = 10.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                    for (row in 0 until (lv.plots + 2) / 3) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (i in row * 3 until minOf(lv.plots, row * 3 + 3)) {
                            @Suppress("UNUSED_EXPRESSION") tick
                            val pl = g.plots[i]
                            val state = when { pl.crop == null -> "empty"; pl.ripe -> "ripe"; else -> "need_${pl.need!!.name}" }
                            // pointerInput, not clickable: clickable would merge the state tag below into this node
                            Box(Modifier.weight(1f).aspectRatio(.85f).padding(4.dp).pointerInput(i) { detectTapGestures(onTap = { use(i) }) }.testTag("plot_$i")) {
                                Canvas(Modifier.fillMaxSize().graphicsLayer { if (fxKind[i] == Fx.NO && fx[i].value < 1f) translationX = sin(fx[i].value * 6 * PI.toFloat()) * 12f }) {
                                    plot(pl, lv.readThePlant, grow[i].value, sway, t, fxKind[i], fx[i].value)
                                }
                                Box(Modifier.size(1.dp).testTag("plot_${i}_$state"))
                            }
                        }
                    }
                }
                if (done) Box(Modifier.fillMaxSize().testTag("harvested"))
            }
            // tools
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in lv.crops) ToolButton(c.emoji, "seed_${c.name}", tool == Tool.Seed(c), p.secondary, packet = true) { tool = Tool.Seed(c); kit.sound.play("click") }
                Spacer(Modifier.width(4.dp))
                ToolButton("💧", "tool_water", tool == Tool.Water, Color(0xFF3D8BFF)) { tool = Tool.Water; kit.sound.play("click") }
                ToolButton("☀️", "tool_sun", tool == Tool.Sun, Color(0xFFFFB300)) { tool = Tool.Sun; kit.sound.play("click") }
                ToolButton("✋", "tool_hand", tool == Tool.Hand, Color(0xFFFF7A9A)) { tool = Tool.Hand; kit.sound.play("click") }
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Lovely garden!", "Great gardening!", "Super gardener!")[g.stars - 1])
        Stars(g.stars)
        Text(if (g.mistakes == 0) "No mistakes!" else "${g.mistakes} wrong tools", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next garden", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

@Composable
private fun ToolButton(emoji: String, tag: String, selected: Boolean, color: Color, packet: Boolean = false, onClick: () -> Unit) {
    Box(Modifier.size(if (selected) 64.dp else 56.dp).shadow(if (selected) 8.dp else 2.dp, if (packet) RoundedCornerShape(10.dp) else CircleShape)
        .clip(if (packet) RoundedCornerShape(10.dp) else CircleShape).background(if (selected) color else Color.White.copy(alpha = .9f))
        .border(if (selected) 3.dp else 0.dp, Color.White, if (packet) RoundedCornerShape(10.dp) else CircleShape)
        .clickable(onClick = onClick).testTag(if (selected) "${tag}_on" else tag), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = if (selected) 30.sp else 26.sp)
    }
}

private fun DrawScope.sky(t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8FD8FF), Color(0xFFE3F6FF)), 0f, h * .3f))
    drawRect(Color(0xFF8BD66F), Offset(0f, h * .16f), Size(w, h))
    drawOval(Color(0xFF7ACB5E), Offset(-w * .2f, h * .1f), Size(w * .8f, h * .14f)); drawOval(Color(0xFF82D166), Offset(w * .4f, h * .11f), Size(w * .9f, h * .12f))
    val sc = Offset(w * .86f, h * .07f)
    rotate(t * 360f, sc) { for (k in 0 until 10) { val a = k * PI / 5; drawLine(Color(0xFFFFC233), sc + Offset((cos(a) * w * .06f).toFloat(), (sin(a) * w * .06f).toFloat()), sc + Offset((cos(a) * w * .085f).toFloat(), (sin(a) * w * .085f).toFloat()), w * .012f, StrokeCap.Round) } }
    drawCircle(Color(0xFFFFD54F), w * .05f, sc)
    for (k in 0..1) { val x = ((t + k * .5f) % 1f) * w * 1.3f - w * .2f; val y = h * (.04f + k * .04f)
        drawCircle(Color.White, w * .04f, Offset(x, y)); drawCircle(Color.White, w * .055f, Offset(x + w * .05f, y - h * .01f)); drawCircle(Color.White, w * .04f, Offset(x + w * .1f, y)) }
    // fence
    for (k in 0..12) drawRoundRect(Color(0xFFFFF3E0), Offset(w * k / 12f, h * .12f), Size(w * .035f, h * .07f), CornerRadius(w * .015f))
    drawRect(Color(0xFFFFF3E0), Offset(0f, h * .145f), Size(w, h * .012f))
}

private fun DrawScope.plot(pl: Plot, read: Boolean, g: Float, sway: Float, t: Float, fx: Fx, f: Float) {
    val w = size.width; val h = size.height
    val dry = pl.need == Need.WATER && pl.stage > 0
    // soil
    drawOval(Color(0x33000000), Offset(w * .06f, h * .72f), Size(w * .88f, h * .24f))
    drawOval(if (dry) Color(0xFFC69A6B) else Color(0xFF8A5530), Offset(w * .05f, h * .68f), Size(w * .9f, h * .24f))
    if (dry) for (k in 0..2) drawLine(Color(0xFF8A5530), Offset(w * (.25f + k * .22f), h * .75f), Offset(w * (.3f + k * .22f), h * .83f), w * .01f)
    for (k in 0..4) drawCircle(Color(0xFF6E4325), w * .012f, Offset(w * (.18f + k * .16f), h * (.78f + (k % 2) * .05f)))
    val crop = pl.crop ?: run { drawCircle(Color.White.copy(alpha = .6f), w * .06f, Offset(w * .5f, h * .78f)); return }
    val base = Offset(w * .5f, h * .78f)
    val pale = pl.need == Need.SUN && pl.stage > 0
    val leaf = if (pale) Color(0xFFA5C98F) else Leaf
    val droop = if (dry) 25f else 0f
    rotate(sway * 3f, base) { scale(1.4f, 1.4f, base) {
        val s = g
        when (pl.stage) {
            0 -> { drawOval(Color(0xFF6E4325), Offset(w * .38f, h * .7f), Size(w * .24f, h * .1f)); drawOval(Color(0xFFE8C07A), Offset(w * .46f, h * .7f), Size(w * .08f, h * .05f)) }
            1 -> sprout(base, w * .18f * s, leaf, droop)
            2 -> { stem(base, h * .3f * s, leaf); for (k in 0..1) leafPair(base - Offset(0f, h * (.1f + k * .1f) * s), w * .15f * s, leaf, droop) }
            3 -> { stem(base, h * .45f * s, leaf); for (k in 0..2) leafPair(base - Offset(0f, h * (.08f + k * .11f) * s), w * .17f * s, leaf, droop); drawCircle(budColor(crop), w * .06f * s, base - Offset(0f, h * .46f * s)) }
            else -> ripe(crop, base, w, h, s, sway)
        }
        if (pl.need == Need.BUG) ladybird(base - Offset(w * .1f, h * (.12f + .06f * pl.stage)), w * .07f, t)
    } }
    if (pale) { drawCircle(Color(0xFFDDE3EA), w * .1f, Offset(w * .4f, h * .12f)); drawCircle(Color(0xFFDDE3EA), w * .13f, Offset(w * .55f, h * .1f)); drawCircle(Color(0xFFDDE3EA), w * .09f, Offset(w * .68f, h * .13f)) }
    // need bubble (only in the early levels)
    val nd = pl.need
    if (!read && nd != null && pl.stage < 4) {
        val bc = Offset(w * .82f, h * .14f); val bob = sin(t * 12f) * h * .015f
        drawCircle(Color.White, w * .14f, bc + Offset(0f, bob)); drawCircle(Color.White, w * .035f, Offset(w * .7f, h * .3f))
        when (nd) {
            Need.WATER -> { val c = bc + Offset(0f, bob); drawPath(Path().apply { moveTo(c.x, c.y - w * .09f); quadraticTo(c.x + w * .08f, c.y + w * .02f, c.x, c.y + w * .07f); quadraticTo(c.x - w * .08f, c.y + w * .02f, c.x, c.y - w * .09f) }, Color(0xFF3D8BFF)) }
            Need.SUN -> { drawCircle(Color(0xFFFFC233), w * .06f, bc + Offset(0f, bob)); for (k in 0 until 8) { val a = k * PI / 4; drawLine(Color(0xFFFFC233), bc + Offset((cos(a) * w * .08f).toFloat(), (sin(a) * w * .08f).toFloat() + bob), bc + Offset((cos(a) * w * .11f).toFloat(), (sin(a) * w * .11f).toFloat() + bob), w * .015f, StrokeCap.Round) } }
            Need.BUG -> ladybird(bc + Offset(0f, bob), w * .07f, t)
        }
    }
    if (pl.ripe) for (k in 0..3) { val a = k * PI / 2 + t * 6; drawCircle(Color(0xFFFFF3B0).copy(alpha = .9f), w * .02f, Offset(w * .5f + (cos(a) * w * .38f).toFloat(), h * .45f + (sin(a) * h * .3f).toFloat())) }
    // effects
    if (f < 1f) when (fx) {
        Fx.DROPS -> for (k in 0..5) drawCircle(Color(0xFF3D8BFF).copy(alpha = 1 - f), w * .025f, Offset(w * (.25f + k * .1f), h * (.1f + f * .6f + (k % 2) * .08f)))
        Fx.RAYS -> for (k in 0 until 8) { val a = k * PI / 4; val r0 = w * (.1f + f * .3f); drawLine(Color(0xFFFFC233).copy(alpha = 1 - f), base - Offset(0f, h * .3f) + Offset((cos(a) * r0).toFloat(), (sin(a) * r0).toFloat()), base - Offset(0f, h * .3f) + Offset((cos(a) * (r0 + w * .08f)).toFloat(), (sin(a) * (r0 + w * .08f)).toFloat()), w * .02f, StrokeCap.Round) }
        Fx.BUG -> ladybird(Offset(w * (.4f + f * .6f), h * (.4f - f * .45f)), w * .07f, t)
        Fx.PICK -> for (k in 0..7) { val a = k * PI / 4; drawCircle(Party[k % 5].copy(alpha = 1 - f), w * .025f, Offset(w * .5f + (cos(a) * w * .4f * f).toFloat(), h * .5f + (sin(a) * h * .4f * f).toFloat())) }
        Fx.NO -> {}
    }
}

private fun budColor(c: Crop) = when (c) { Crop.CARROT -> Color(0xFFFFFFFF); Crop.TOMATO, Crop.STRAWBERRY -> Color(0xFFFFFFFF); Crop.SUNFLOWER, Crop.CORN -> Color(0xFFFFE07A); Crop.PUMPKIN -> Color(0xFFFFC233) }

private fun DrawScope.stem(b: Offset, len: Float, col: Color) = drawLine(col, b, b - Offset(0f, len), size.width * .035f, StrokeCap.Round)
private fun DrawScope.sprout(b: Offset, r: Float, col: Color, droop: Float) {
    drawLine(col, b, b - Offset(0f, r * 1.1f), size.width * .03f, StrokeCap.Round)
    for (s in listOf(-1f, 1f)) rotate(s * (-30f - droop), b - Offset(0f, r * 1.1f)) { drawOval(col, b - Offset(if (s < 0) r * .9f else 0f, r * 1.4f), Size(r * .9f, r * .5f)) }
}
private fun DrawScope.leafPair(at: Offset, r: Float, col: Color, droop: Float) {
    for (s in listOf(-1f, 1f)) rotate(s * (-25f - droop) + if (s < 0) 0f else 0f, at) { drawOval(col, at - Offset(if (s < 0) r else 0f, r * .25f), Size(r, r * .5f)) }
}
private fun DrawScope.ladybird(c: Offset, r: Float, t: Float) {
    drawCircle(Ink, r * .45f, c + Offset(r * .7f, 0f))
    drawCircle(Color(0xFFE8333F), r, c); drawLine(Ink, c - Offset(0f, r), c + Offset(0f, r), r * .12f)
    for ((x, y) in listOf(-.45f to -.3f, .45f to -.3f, -.4f to .35f, .4f to .35f)) drawCircle(Ink, r * .2f, c + Offset(x * r, y * r))
    for (s in listOf(-1f, 1f)) drawLine(Ink, c + Offset(r * .9f, -r * .2f * s), c + Offset(r * 1.4f, -r * (.5f + .1f * sin(t * 40f)) * s), r * .08f)
}

fun DrawScope.ripe(c: Crop, b: Offset, w: Float, h: Float, s: Float, sway: Float) {
    when (c) {
        Crop.CARROT -> { for (k in -2..2) drawLine(Leaf, b - Offset(0f, h * .05f), b + Offset(k * w * .06f, -h * (.3f + (2 - kotlin.math.abs(k)) * .04f) * s), w * .03f, StrokeCap.Round)
            drawPath(Path().apply { moveTo(b.x - w * .1f, b.y - h * .06f); lineTo(b.x + w * .1f, b.y - h * .06f); lineTo(b.x, b.y + h * .14f * s); close() }, Color(0xFFFF8A3D))
            for (k in 0..1) drawLine(Color(0xFFE06A1F), b + Offset(-w * .05f, h * (.0f + k * .05f)), b + Offset(w * .03f, h * (.0f + k * .05f)), w * .01f) }
        Crop.TOMATO -> { stem(b, h * .5f * s, Leaf); for (k in 0..2) leafPair(b - Offset(0f, h * (.1f + k * .13f) * s), w * .17f, Leaf, 0f)
            for ((x, y) in listOf(-.14f to .22f, .14f to .3f, -.1f to .42f, .12f to .15f)) { drawCircle(Color(0xFFE8333F), w * .075f * s, b - Offset(x * w, y * h * s)); drawCircle(Color.White.copy(alpha = .5f), w * .02f, b - Offset(x * w + w * .025f, y * h * s + w * .025f)) } }
        Crop.SUNFLOWER -> { stem(b, h * .55f * s, Leaf); leafPair(b - Offset(0f, h * .18f), w * .2f, Leaf, 0f); val fc = b - Offset(-sway * w * .02f, h * .58f * s)
            for (k in 0 until 12) { val a = k * PI / 6; drawCircle(Color(0xFFFFC233), w * .07f * s, fc + Offset((cos(a) * w * .12f * s).toFloat(), (sin(a) * w * .12f * s).toFloat())) }
            drawCircle(Color(0xFF8A5530), w * .1f * s, fc); drawCircle(Ink, w * .015f, fc + Offset(-w * .035f, -w * .02f)); drawCircle(Ink, w * .015f, fc + Offset(w * .035f, -w * .02f))
            drawArc(Ink, 20f, 140f, false, fc - Offset(w * .04f, w * .01f), Size(w * .08f, w * .06f), style = Stroke(w * .012f)) }
        Crop.STRAWBERRY -> { for (k in 0..2) leafPair(b - Offset((k - 1) * w * .15f, h * .12f), w * .15f, Leaf, 0f)
            for (x in listOf(-.2f, 0f, .2f)) { val bc = b - Offset(x * w, h * .08f); drawPath(Path().apply { moveTo(bc.x - w * .07f * s, bc.y - w * .04f); quadraticTo(bc.x, bc.y - w * .1f, bc.x + w * .07f * s, bc.y - w * .04f); lineTo(bc.x, bc.y + w * .1f * s); close() }, Color(0xFFFF4D6D))
                for (k in 0..2) drawCircle(Color(0xFFFFF3B0), w * .008f, bc + Offset((k - 1) * w * .025f, w * .01f)); drawLine(Leaf, bc - Offset(0f, w * .06f), bc - Offset(0f, w * .1f), w * .015f) } }
        Crop.PUMPKIN -> { drawArc(Leaf, 200f, 140f, false, b - Offset(w * .4f, h * .35f), Size(w * .5f, h * .3f), style = Stroke(w * .02f)); leafPair(b - Offset(w * .2f, h * .3f), w * .14f, Leaf, 0f)
            for (k in -1..1) drawOval(if (k == 0) Color(0xFFFF8A3D) else Color(0xFFF07A2D), b - Offset(w * (.14f - k * .1f) * s, h * .26f * s), Size(w * .28f * s, h * .3f * s))
            drawRect(Color(0xFF6E4325), b - Offset(w * .02f, h * .3f * s), Size(w * .04f, h * .06f)) }
        Crop.CORN -> { stem(b, h * .62f * s, Leaf); for (k in 0..2) leafPair(b - Offset(0f, h * (.12f + k * .14f) * s), w * .22f, Leaf, 0f); val cc = b - Offset(-w * .08f, h * .42f * s)
            drawOval(Color(0xFFFFD54F), cc - Offset(w * .05f, h * .12f * s), Size(w * .1f, h * .24f * s)); for (k in 0..3) drawLine(Color(0xFFF2B630), cc + Offset(-w * .04f, h * (k * .05f - .08f) * s), cc + Offset(w * .04f, h * (k * .05f - .08f) * s), w * .008f)
            drawOval(Color(0xFF7ED36B), cc - Offset(w * .08f, -h * .0f), Size(w * .08f, h * .14f * s)) }
    }
}

/** Drawn logo: a smiling sunflower in a pot of soil with a carrot. */
@Composable
fun LogoGarden(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "k")
    Canvas(modifier) {
        val w = size.minDimension
        drawOval(Color(0xFF8A5530), Offset(w * .1f, w * .78f), Size(w * .8f, w * .16f))
        rotate(k * 4f, Offset(w * .5f, w * .86f)) { ripe(Crop.SUNFLOWER, Offset(w * .55f, w * .86f), w, w, 1f, k) }
        ripe(Crop.CARROT, Offset(w * .25f, w * .86f), w * .8f, w * .8f, 1f, k)
    }
}
