package com.mayank.wiggleout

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
    World("Garden Lawn", "🌱", Color(0xFFDCEDC8), Color(0xFF558B2F)), World("Berry Patch", "🍓", Color(0xFFFCE4EC), Color(0xFFC2185B)),
    World("Pumpkin Field", "🎃", Color(0xFFFFE0B2), Color(0xFFE65100)), World("Sunny Beach", "🏖️", Color(0xFFFFF9C4), Color(0xFFF9A825)),
    World("Lily Pond", "🐸", Color(0xFFB2DFDB), Color(0xFF00796B)), World("Cactus Desert", "🌵", Color(0xFFFFECB3), Color(0xFFA1662F)),
    World("Mushroom Wood", "🍄", Color(0xFFD7CCC8), Color(0xFF5D4037)), World("Snowy Hill", "⛄", Color(0xFFE1F5FE), Color(0xFF0277BD)),
    World("Candy Cave", "🍭", Color(0xFFF3E5F5), Color(0xFF8E24AA)), World("Moon Garden", "🌙", Color(0xFFC5CAE9), Color(0xFF283593)),
)
private val Skins = listOf(Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFFFB8C00), Color(0xFF8E24AA), Color(0xFF00897B), Color(0xFFD81B60), Color(0xFF6D4C41), Color(0xFF3949AB))

/** Draws a worm whose body has crawled [s] cells along its own track and then straight out. */
fun DrawScope.worm(b: Board, worm: Worm, cell: Float, s: Float, glow: Boolean) {
    fun at(c: Int) = Offset((c % b.w + .5f) * cell, (c / b.w + .5f) * cell)
    val head = at(worm.cells[0]); val step = Offset(Board.DX[worm.dir] * cell, Board.DY[worm.dir] * cell)
    val track = worm.cells.reversed().map(::at)
    fun p(t: Float): Offset { val i = t.toInt(); return if (t >= track.size - 1) head + step * (t - track.size + 1) else track[i] + (track[i + 1] - track[i]) * (t - i) }
    val col = Skins[worm.id % Skins.size]; val end = s + track.size - 1
    val path = Path().apply { val o = p(s); moveTo(o.x, o.y); var t = s.toInt() + 1f; while (t < end) { val q = p(t); lineTo(q.x, q.y); t += 1f }; val q = p(end); lineTo(q.x, q.y) }
    if (glow) drawPath(path, Color(0xFFFFF176), style = Stroke(cell * .92f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, col.darker(.3f), style = Stroke(cell * .66f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, col, style = Stroke(cell * .56f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    var t = s; while (t < end - .6f) { drawCircle(col.lighter(.35f), cell * .1f, p(t)); t += 1f }
    val h = p(end); val f = step / cell; val side = Offset(-f.y, f.x)
    drawCircle(col.lighter(.12f), cell * .36f, h)
    for (k in listOf(-1f, 1f)) { val e = h + side * (cell * .15f * k) + f * (cell * .08f); drawCircle(Color.White, cell * .12f, e); drawCircle(Color.Black, cell * .06f, e + f * (cell * .04f)) }
    // an arrow nose shows which way it will go
    val tip = h + f * (cell * .5f)
    drawPath(Path().apply { moveTo(tip.x, tip.y); val a = h + f * (cell * .3f) + side * (cell * .16f); val c = h + f * (cell * .3f) - side * (cell * .16f); lineTo(a.x, a.y); lineTo(c.x, c.y); close() }, Color.White)
}

private class Leaving(val worm: Worm) { val s = Animatable(0f) }

@Composable
fun WiggleGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Levels.PER, daily, exit) { run ->
    val kit = LocalKit.current; val scope = rememberCoroutineScope()
    val b = remember { Levels.board(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }
    var hint by remember { mutableIntStateOf(-1) }
    val leaving = remember { mutableStateListOf<Leaving>() }
    val bump = remember { Animatable(0f) }; var bumped by remember { mutableIntStateOf(-1) }
    fun tap(c: Int) {
        val w = b.at(c) ?: return
        if (b.won || b.lost) return
        hint = -1
        if (b.tap(w)) {
            kit.sound.play("pop", .8f + (w.id % 8) * .08f); val l = Leaving(w); leaving += l
            scope.launch { l.s.animateTo(w.cells.size + maxOf(b.w, b.h).toFloat(), tween(650, easing = FastOutLinearInEasing)); leaving -= l; if (b.won && leaving.isEmpty()) { kit.sound.play("complete"); delay(350); run.finish(b.stars) } }
        } else {
            kit.sound.play("error"); kit.sound.buzz(40); bumped = w.id
            scope.launch { bump.snapTo(0f); bump.animateTo(.35f, tween(90)); bump.animateTo(0f, spring(.35f)); if (b.lost) { delay(300); run.finish(0) } }
        }
        tick++
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(run.world.top, run.world.top.darker(.12f)))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "❤️".repeat(b.maxBumps - b.bumps) + "   ${b.left.size} to go", "left_${b.left.size}") {
            RoundButton("💡", kit.p.secondary, size = 48.dp, badge = "20", tag = "hint") { if (!b.won && !b.lost && Wallet.spend(kit, 20)) { hint = b.hint()?.id ?: -1; kit.sound.play("hint") } else kit.sound.play("error") }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
            val u = minOf(maxWidth / b.w, maxHeight / b.h)
            Canvas(Modifier.size(u * b.w, u * b.h).testTag("board").pointerInput(Unit) {
                detectTapGestures { o -> val cs = size.width / b.w.toFloat(); val x = (o.x / cs).toInt(); val y = (o.y / cs).toInt(); if (x in 0 until b.w && y in 0 until b.h) tap(y * b.w + x) }
            }) {
                @Suppress("UNUSED_EXPRESSION") tick
                val cell = size.width / b.w
                for (c in 0 until b.w * b.h) drawRoundRect(Color.White.copy(alpha = if ((c % b.w + c / b.w) % 2 == 0) .5f else .3f), Offset(c % b.w * cell, c / b.w * cell), Size(cell, cell), CornerRadius(cell * .16f))
                for (w in b.left) worm(b, w, cell, if (w.id == bumped) bump.value else 0f, w.id == hint)
                for (l in leaving) worm(b, l.worm, cell, l.s.value, false)
            }
        }
        Text(if (run.n in 1..3) "Tap a worm with a clear way out" else " ", style = Kid.copy(fontSize = 17.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
    }
}
