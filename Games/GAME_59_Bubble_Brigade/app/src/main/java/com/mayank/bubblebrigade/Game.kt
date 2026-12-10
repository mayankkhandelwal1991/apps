package com.mayank.bubblebrigade

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
import com.mayank.gamekit.*
import kotlinx.coroutines.*

val WORLDS = listOf(
    World("Front Yard", "🏡", Color(0xFFC5E1A5), Color(0xFF558B2F)), World("Playground", "🎠", Color(0xFFFFE0B2), Color(0xFFEF6C00)),
    World("Duck Pond", "🦆", Color(0xFFB2DFDB), Color(0xFF00796B)), World("Orchard", "🍏", Color(0xFFDCEDC8), Color(0xFF689F38)),
    World("Sandy Shore", "🏖️", Color(0xFFFFF0C2), Color(0xFFB8860B)), World("Snow Park", "❄️", Color(0xFFE1F0F7), Color(0xFF0277BD)),
    World("Autumn Park", "🍂", Color(0xFFF5D6B8), Color(0xFFBF360C)), World("Night Garden", "🌙", Color(0xFFB5BBDE), Color(0xFF283593)),
)
private val Hue = listOf(Color(0xFF29B6F6), Color(0xFFFF7043), Color(0xFF26A69A), Color(0xFFAB47BC))

fun DrawScope.machine(kind: Int, m: Offset, s: Float, level: Int) {
    drawOval(Color(0x33000000), m + Offset(-s * .4f, s * .2f), Size(s * .8f, s * .25f))
    val c = Hue[kind]
    when (kind) {
        0 -> { drawRoundRect(c.darker(.2f), m + Offset(-s * .28f, -s * .05f), Size(s * .56f, s * .42f), CornerRadius(s * .12f)); drawCircle(Color(0xFFB3E5FC), s * .26f, m - Offset(0f, s * .18f)); drawCircle(c, s * .26f, m - Offset(0f, s * .18f), style = Stroke(s * .06f)) }
        1 -> { drawPath(Path().apply { moveTo(m.x - s * .32f, m.y - s * .25f); lineTo(m.x + s * .32f, m.y - s * .25f); lineTo(m.x + s * .22f, m.y + s * .36f); lineTo(m.x - s * .22f, m.y + s * .36f); close() }, c); drawOval(Color(0xFF81D4FA), m + Offset(-s * .32f, -s * .34f), Size(s * .64f, s * .2f)) }
        2 -> { drawRect(c.darker(.25f), m + Offset(-s * .06f, 0f), Size(s * .12f, s * .36f)); for (a in 0..3) { val t = Math.toRadians(90.0 * a + 20); drawCircle(c.lighter(.2f), s * .14f, m + Offset((kotlin.math.cos(t) * s * .2f).toFloat(), (kotlin.math.sin(t) * s * .2f).toFloat() - s * .1f)) }; drawCircle(Color.White, s * .08f, m - Offset(0f, s * .1f)) }
        else -> { for ((i, q) in listOf(Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF43A047), Color(0xFF1E88E5)).withIndex()) drawArc(q, 180f, 180f, false, m + Offset(-s * (.36f - i * .07f), -s * (.3f - i * .07f)), Size(s * (.72f - i * .14f), s * (.72f - i * .14f)), style = Stroke(s * .07f)); drawRoundRect(c, m + Offset(-s * .34f, s * .1f), Size(s * .68f, s * .24f), CornerRadius(s * .1f)) }
    }
    for (i in 0 until level) drawCircle(Color(0xFFFFEB3B), s * .06f, m + Offset((i - (level - 1) / 2f) * s * .18f, s * .42f))
}
fun DrawScope.mud(t: Int, m: Offset, s: Float, hp: Float, slow: Boolean, wob: Float) {
    val k = listOf(.62f, .5f, .86f, 1.15f)[t] * s; val c = listOf(Color(0xFF795548), Color(0xFF9E9D24), Color(0xFF5D4037), Color(0xFF3E2723))[t]; val w = 1f + wob * .07f
    drawOval(c, m + Offset(-k / 2 * w, -k * .45f / w), Size(k * w, k * .8f / w)); drawOval(c.lighter(.18f), m + Offset(-k * .3f, -k * .36f), Size(k * .28f, k * .2f))
    if (slow) drawOval(Color(0x8881D4FA), m + Offset(-k / 2, -k * .45f), Size(k, k * .8f))
    for (q in listOf(-1f, 1f)) { drawCircle(Color.White, k * .12f, m + Offset(q * k * .16f, -k * .08f)); drawCircle(Color.Black, k * .055f, m + Offset(q * k * .14f, -k * .06f)) }
    if (hp < 1f) { drawRect(Color(0x66000000), m + Offset(-s * .3f, -k * .62f), Size(s * .6f, s * .08f)); drawRect(Color(0xFF76FF03), m + Offset(-s * .3f, -k * .62f), Size(s * .6f * hp.coerceAtLeast(0f), s * .08f)) }
}

@Composable
fun YardGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Yard.PER, daily, exit) { run ->
    val kit = LocalKit.current
    val y = remember { Yard(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }
    var pick by remember { mutableIntStateOf(0) }; var sel by remember { mutableStateOf<Tower?>(null) }; var fast by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        var last = 0L; var left = 0f
        while (!y.won && !y.lost) withFrameNanos { now ->
            if (last != 0L) { left += ((now - last) / 1e9f).coerceAtMost(.1f) * (if (fast) 2 else 1); val l = y.lives; val w = y.washed
                while (left >= 1 / 60f) { y.step(1 / 60f); left -= 1 / 60f }
                if (y.lives < l) { kit.sound.play("error"); kit.sound.buzz(40) } else if (y.washed > w) kit.sound.play("pop", .8f + (y.washed % 6) * .1f) }
            last = now; tick++
        }
        tick++; if (y.won) kit.sound.play("complete"); delay(700); run.finish(y.stars)
    }
    Column(Modifier.fillMaxSize().background(run.world.top).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "❤️ ${y.lives}   💧 ${y.coins}   Wave ${y.wave}/${y.waves}", "coins") {
            RoundButton(if (fast) "⏩" else "▶️", kit.p.primary, size = 46.dp, tag = "fast") { fast = !fast; kit.sound.play("tap") }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(6.dp), contentAlignment = Alignment.Center) {
            val u = minOf(maxWidth / Yard.W, maxHeight / Yard.H)
            Canvas(Modifier.size(u * Yard.W, u * Yard.H).testTag("yard").pointerInput(Unit) {
                detectTapGestures { o -> val c = size.width / Yard.W.toFloat(); val a = (o.x / c).toInt(); val b = (o.y / c).toInt(); val t = y.tower(a, b)
                    if (t != null) { sel = if (sel == t) null else t; kit.sound.play("tap") }
                    else { sel = null; if (y.build(pick, a, b)) { kit.sound.play("drop"); kit.sound.buzz(15) } else kit.sound.play("error") } }
            }) {
                @Suppress("UNUSED_EXPRESSION") tick
                val c = size.width / Yard.W; fun at(a: Float, b: Float) = Offset((a + .5f) * c, (b + .5f) * c)
                drawRoundRect(run.world.top.darker(.08f), cornerRadius = CornerRadius(c * .3f))
                for (i in 0 until Yard.W * Yard.H) if ((i % Yard.W + i / Yard.W) % 2 == 0) drawRect(Color.White.copy(alpha = .13f), Offset(i % Yard.W * c, i / Yard.W * c), Size(c, c))
                val lane = Path().apply { y.path.forEachIndexed { i, (a, b) -> val p = at(a.toFloat(), b.toFloat()); if (i == 0) { moveTo(p.x, p.y - c * .5f) }; lineTo(p.x, p.y) }; val e = y.path.last(); val p = at(e.first.toFloat(), e.second.toFloat()); lineTo(p.x, p.y + c * .5f) }
                drawPath(lane, Color(0xFFB08A5B), style = Stroke(c * .82f, join = StrokeJoin.Round)); drawPath(lane, Color(0xFFE3C796), style = Stroke(c * .7f, join = StrokeJoin.Round))
                val e = y.path.last().let { at(it.first.toFloat(), it.second.toFloat()) }     // the clean house
                drawRect(Color.White, e + Offset(-c * .34f, -c * .12f), Size(c * .68f, c * .55f)); drawPath(Path().apply { moveTo(e.x - c * .46f, e.y - c * .1f); lineTo(e.x, e.y - c * .48f); lineTo(e.x + c * .46f, e.y - c * .1f); close() }, Color(0xFFE53935)); drawRect(Color(0xFF6D4C41), e + Offset(-c * .1f, c * .12f), Size(c * .2f, c * .31f))
                sel?.let { drawCircle(Color(0x33FFFFFF), it.range * c, at(it.x.toFloat(), it.y.toFloat())); drawCircle(Color.White, it.range * c, at(it.x.toFloat(), it.y.toFloat()), style = Stroke(4f)) }
                for (t in y.towers) machine(t.kind, at(t.x.toFloat(), t.y.toFloat()), c * .95f, t.level)
                for (m in y.muds.sortedBy { it.at }) { val (a, b) = y.pos(m.at); mud(m.type, at(a, b), c, m.hp / m.full, m.slow > 0, kotlin.math.sin(m.at * 9f)) }
                for (q in y.pops) { val f = (q.age / .2f).coerceAtMost(1f); val p = at(q.x0 + (q.x1 - q.x0) * f, q.y0 + (q.y1 - q.y0) * f); if (f < 1f) { drawCircle(Hue[q.kind].lighter(.4f), c * .12f, p); drawCircle(Color.White, c * .12f, p, style = Stroke(3f)) } else drawCircle(Color.White.copy(alpha = (1 - (q.age - .2f) / .15f).coerceIn(0f, 1f)), c * Yard.KINDS[q.kind].splash.coerceAtLeast(.35f), p, style = Stroke(5f)) }
            }
            if (!y.busy && y.wave < y.waves && !y.lost) BigButton(if (y.wave == 0) "Start!" else "Next wave (${y.rest.toInt()})", kit.p.secondary, Modifier.align(Alignment.TopCenter).width(210.dp), height = 48.dp, fontSize = 18, tag = "go") { y.next(); kit.sound.play("click") }
        }
        val s = sel
        if (s != null && s in y.towers) Row(Modifier.fillMaxWidth().height(96.dp).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${Yard.KINDS[s.kind].name} ${s.level}", style = Kid.copy(fontSize = 16.sp), modifier = Modifier.weight(.8f))
            if (s.level < 3) BigButton("Upgrade ${y.upPrice(s)}", if (y.coins >= y.upPrice(s)) kit.p.primary else Color.Gray, Modifier.weight(1.2f), height = 48.dp, fontSize = 15, tag = "upgrade") { if (y.upgrade(s)) kit.sound.play("star") else kit.sound.play("error") }
            BigButton("Sell ${s.spent * 7 / 10}", Color(0xFF8D6E63), Modifier.weight(.9f), height = 48.dp, fontSize = 15, tag = "sell") { y.sell(s); sel = null; kit.sound.play("drop") }
        } else Row(Modifier.fillMaxWidth().height(96.dp).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Yard.KINDS.forEachIndexed { i, kd -> val open = y.unlocked(i)
                Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(18.dp)).background(if (pick == i) Color(0xFFFFF59D) else Color.White.copy(alpha = .75f)).clickable { if (open) { pick = i; kit.sound.play("tap") } else kit.sound.play("error") }.testTag("kind_$i"), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (open) { Canvas(Modifier.size(44.dp)) { machine(i, center, size.width * .9f, 0) }; Text(kd.name, style = Kid.copy(fontSize = 12.sp)); Text("💧${kd.cost}", style = Kid.copy(fontSize = 13.sp, color = if (y.coins >= kd.cost) Color(0xFF1B5E20) else Color(0xFFB71C1C))) }
                    else { Text("🔒", fontSize = 26.sp, modifier = Modifier.padding(top = 10.dp)); Text("Level ${kd.from}", style = Kid.copy(fontSize = 12.sp)) } } }
        }
    }
}
