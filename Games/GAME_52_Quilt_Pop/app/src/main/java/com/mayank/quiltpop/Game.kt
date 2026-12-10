package com.mayank.quiltpop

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
    World("Cosy Cottage", "🏡", Color(0xFFFFF3E0), Color(0xFFEF6C00)), World("Flower Meadow", "🌼", Color(0xFFF1F8E9), Color(0xFF558B2F)),
    World("Seaside", "⛵", Color(0xFFE1F5FE), Color(0xFF0277BD)), World("Berry Farm", "🍇", Color(0xFFF3E5F5), Color(0xFF7B1FA2)),
    World("Autumn Lane", "🍁", Color(0xFFFBE9E7), Color(0xFFBF360C)), World("Winter Lodge", "❄️", Color(0xFFECEFF1), Color(0xFF455A64)),
    World("Royal Palace", "👑", Color(0xFFFFFDE7), Color(0xFFA67C00)), World("Starlight", "✨", Color(0xFFE8EAF6), Color(0xFF283593)),
)
private val Cloth = listOf(Color(0xFFEF5350), Color(0xFF42A5F5), Color(0xFF66BB6A), Color(0xFFFFB300), Color(0xFFAB47BC), Color(0xFF26A69A))

fun DrawScope.patch(o: Offset, c: Float, col: Int, button: Boolean, scale: Float = 1f) {
    val s = c * scale; val q = o + Offset((c - s) / 2, (c - s) / 2); val k = Cloth[col]
    drawRoundRect(k, q + Offset(s * .03f, s * .03f), Size(s * .94f, s * .94f), CornerRadius(s * .14f))
    when (col % 3) {     // each cloth has its own print, so colours are never the only clue
        0 -> for (i in 1..2) for (j in 1..2) drawCircle(Color.White.copy(alpha = .4f), s * .07f, q + Offset(s * i / 3f, s * j / 3f))
        1 -> for (i in 1..3) drawLine(Color.White.copy(alpha = .35f), q + Offset(s * i / 4f, s * .12f), q + Offset(s * i / 4f, s * .88f), s * .05f)
        else -> { drawLine(Color.White.copy(alpha = .35f), q + Offset(s * .2f, s * .2f), q + Offset(s * .8f, s * .8f), s * .06f); drawLine(Color.White.copy(alpha = .35f), q + Offset(s * .8f, s * .2f), q + Offset(s * .2f, s * .8f), s * .06f) }
    }
    drawRoundRect(k.darker(.3f), q + Offset(s * .09f, s * .09f), Size(s * .82f, s * .82f), CornerRadius(s * .1f), Stroke(s * .03f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(s * .1f, s * .07f))))
    if (button) { val m = q + Offset(s / 2, s / 2); drawCircle(Color(0xFFFFF8E1), s * .3f, m); drawCircle(Color(0xFF8D6E63), s * .3f, m, style = Stroke(s * .06f)); for (i in listOf(-1, 1)) for (j in listOf(-1, 1)) drawCircle(Color(0xFF6D4C41), s * .05f, m + Offset(i * s * .09f, j * s * .09f)) }
}

@Composable
fun QuiltGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Quilt.PER, daily, exit) { run ->
    val kit = LocalKit.current; val scope = rememberCoroutineScope()
    val q = remember { Quilt(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }
    var held by remember { mutableIntStateOf(-1) }; var finger by remember { mutableStateOf(Offset.Zero) }
    var popped by remember { mutableStateOf(emptyMap<Int, Int>()) }; val pop = remember { Animatable(0f) }
    var over by remember { mutableStateOf(false) }
    fun check() { if (!over && q.won) { over = true; kit.sound.play("complete"); scope.launch { delay(600); run.finish(q.stars) } } else if (q.stuck) kit.sound.play("error") }
    fun drop(i: Int, x: Int, y: Int) {
        val was = q.board.copyOf(); val col = q.tray[i]!!.color
        val out = q.place(i, x, y) ?: run { kit.sound.play("tap", .7f); return }
        kit.sound.play("drop"); kit.sound.buzz(15)
        if (out.isNotEmpty()) { popped = out.associateWith { if (was[it] >= 0) was[it] else col }; kit.sound.play("complete", 1f + out.size / 40f); scope.launch { pop.snapTo(0f); pop.animateTo(1f, tween(420)); popped = emptyMap() } }
        tick++; check()
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(run.world.top, run.world.top.darker(.1f)))).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "Buttons left: ${q.buttons.size}   Patches: ${q.used}/${q.par}", "patches_${q.used}") {
            RoundButton("🔄", kit.p.secondary, size = 48.dp, badge = "30", tag = "swap") { if (!q.won && Wallet.spend(kit, 30)) { q.deal(); kit.sound.play("hint"); tick++ } else kit.sound.play("error") }
        }
        val press = rememberUpdatedState { i: Int, x: Int, y: Int -> drop(i, x, y) }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
            val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
            val c = minOf(w / Quilt.S, h / (Quilt.S + 4f)); val bx = (w - c * Quilt.S) / 2; val ty = c * (Quilt.S + .6f); val tc = c * .55f
            fun target(i: Int): Pair<Int, Int>? { val p = q.tray[i] ?: return null; val o = finger - Offset(p.w * c / 2, p.h * c + c * 1.2f); return Math.round((o.x - bx) / c) to Math.round(o.y / c) }
            Canvas(Modifier.fillMaxSize().testTag("quilt").pointerInput(w, h) {
                detectDragGestures(
                    onDragStart = { o -> finger = o; held = if (o.y > ty - c * .5f) (o.x / (w / 3)).toInt().coerceIn(0, 2).let { if (q.tray[it] != null && !q.won) it else -1 } else -1; if (held >= 0) kit.sound.play("tap") },
                    onDrag = { ch, _ -> ch.consume(); finger = ch.position },
                    onDragEnd = { val i = held; if (i >= 0) target(i)?.let { (x, y) -> press.value(i, x, y) }; held = -1 },
                    onDragCancel = { held = -1 },
                )
            }) {
                @Suppress("UNUSED_EXPRESSION") tick
                drawRoundRect(Color(0xFF8D6E63), Offset(bx - c * .12f, -c * .12f), Size(c * 8.24f, c * 8.24f), CornerRadius(c * .25f))
                for (i in 0 until 64) { val o = Offset(bx + i % 8 * c, i / 8 * c)
                    drawRoundRect(Color(0xFFFFF8E1).copy(alpha = if ((i + i / 8) % 2 == 0) 1f else .88f), o + Offset(1f, 1f), Size(c - 2f, c - 2f), CornerRadius(c * .1f))
                    if (q.board[i] >= 0) patch(o, c, q.board[i], i in q.buttons) else popped[i]?.let { patch(o, c, it, false, 1f - pop.value) } }
                val p = held.takeIf { it >= 0 }?.let { q.tray[it] }
                if (p != null) target(held)?.let { (x, y) -> if (q.fits(p, x, y)) for ((a, b) in p.cells) drawRoundRect(Cloth[p.color].copy(alpha = .45f), Offset(bx + (x + a) * c, (y + b) * c), Size(c, c), CornerRadius(c * .14f)) }
                for (i in 0..2) { val t = q.tray[i] ?: continue
                    if (i == held) continue
                    val ok = q.spots(t).any(); val o = Offset(w / 3 * (i + .5f) - t.w * tc / 2, ty + c * 1.5f - t.h * tc / 2)
                    for ((a, b) in t.cells) { patch(o + Offset(a * tc, b * tc), tc, t.color, false); if (!ok) drawRect(Color.White.copy(alpha = .65f), o + Offset(a * tc, b * tc), Size(tc, tc)) } }
                if (p != null) { val o = finger - Offset(p.w * c / 2, p.h * c + c * 1.2f); for ((a, b) in p.cells) patch(o + Offset(a * c, b * c), c, p.color, false) }
            }
            if (q.stuck && !over) Column(Modifier.align(Alignment.Center).clip(RoundedCornerShape(24.dp)).background(Color.White).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("No room left!", style = Kid.copy(fontSize = 24.sp), modifier = Modifier.testTag("stuck"))
                if (Wallet.coins(kit) >= 30) BigButton("New patches (30 coins)", kit.p.secondary, Modifier.width(260.dp), height = 52.dp, fontSize = 17, tag = "rescue") { if (Wallet.spend(kit, 30)) { q.deal(); tick++ } }
                BigButton("Finish", kit.p.primary, Modifier.width(260.dp), height = 52.dp, fontSize = 18, tag = "give_up") { over = true; run.finish(0) }
            }
        }
        Text(if (run.n in 1..3) "Drag patches. Fill a whole row or column to free its buttons" else " ", style = Kid.copy(fontSize = 15.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(6.dp))
    }
}
