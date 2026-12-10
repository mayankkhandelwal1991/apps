package com.mayank.harborhop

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
    World("Sandy Bay", "🏖️", Color(0xFFFFF3D6), Color(0xFFF9A825)), World("Palm Island", "🌴", Color(0xFFDFF5E1), Color(0xFF2E7D32)),
    World("Coral Reef", "🐠", Color(0xFFFFE3DC), Color(0xFFD84315)), World("Misty Lake", "🦆", Color(0xFFE3ECF2), Color(0xFF455A64)),
    World("Lighthouse", "💡", Color(0xFFFFFBE0), Color(0xFFB8860B)), World("Icy Port", "🐧", Color(0xFFE6F7FF), Color(0xFF0277BD)),
    World("Jungle River", "🐊", Color(0xFFE4F2D0), Color(0xFF558B2F)), World("Pirate Cove", "⚓", Color(0xFFEDE3DA), Color(0xFF5D4037)),
    World("Sunset Pier", "🌅", Color(0xFFFFE0CC), Color(0xFFE65100)), World("Moonlit Sea", "🌙", Color(0xFFDDE1F7), Color(0xFF283593)),
)
private val Animals = listOf("🐱", "🐶", "🐰", "🐻", "🐼", "🐸", "🐷", "🦊")
private val Hulls = listOf(Color(0xFFFFB300), Color(0xFF8D6E63), Color(0xFFEC407A), Color(0xFF6D4C41), Color(0xFF546E7A), Color(0xFF43A047), Color(0xFFAB47BC), Color(0xFFF4511E))

@Composable
private fun BoatView(b: Boat, w: Dp, dim: Boolean) = Box(Modifier.size(w, w), contentAlignment = Alignment.Center) {
    Canvas(Modifier.fillMaxSize()) {
        val s = size.width; val c = if (dim) Hulls[b.kind].lighter(.45f) else Hulls[b.kind]
        drawPath(Path().apply { moveTo(s * .04f, s * .55f); lineTo(s * .96f, s * .55f); quadraticBezierTo(s * .9f, s * .92f, s * .7f, s * .92f); lineTo(s * .3f, s * .92f); quadraticBezierTo(s * .1f, s * .92f, s * .04f, s * .55f); close() }, c)
        drawRect(Color.White.copy(alpha = .8f), Offset(s * .08f, s * .55f), Size(s * .84f, s * .05f))
        for (i in 0 until Harbor.SEATS) drawCircle(if (i < b.seats) Color.White else Color(0x55000000), s * .075f, Offset(s * (.3f + i * .2f), s * .75f))
    }
    Text(Animals[b.kind], fontSize = (w.value * .4f).sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = w * .04f).graphicsLayer { alpha = if (dim) .55f else 1f })
}

@Composable
fun HarborGame(daily: Boolean, exit: () -> Unit) = SagaHost(WORLDS, Harbor.PER, daily, exit) { run ->
    val kit = LocalKit.current; val scope = rememberCoroutineScope()
    val h = remember { Harbor(run.n, run.day) }
    var tick by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }; var over by remember { mutableStateOf(false) }
    val t = rememberInfiniteTransition(label = "sea"); val wave by t.animateFloat(0f, 6.283f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "wave")
    fun send(lane: Int) {
        if (busy || over) return
        if (!h.send(lane)) { kit.sound.play("error"); return }
        kit.sound.play("drop"); kit.sound.buzz(15); tick++; busy = true
        scope.launch {
            delay(160)
            while (h.canBoard) { val full = h.board(); kit.sound.play(if (full != null) "complete" else "pop"); tick++; delay(if (full != null) 260L else 130L) }
            busy = false; tick++
            if (h.won) { over = true; delay(400); run.finish(h.stars) } else if (h.lost) { over = true; delay(500); run.finish(0) }
        }
    }
    Column(Modifier.fillMaxSize().background(run.world.top).safeDrawingPadding()) {
        @Suppress("UNUSED_EXPRESSION") tick
        SagaBar(run, "${h.left} animals waiting", if (busy) "busy" else "sent_${h.sent}")
        // the line: the next animal is the big one on the left
        Row(Modifier.fillMaxWidth().height(78.dp).padding(horizontal = 10.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFE7C590)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            h.line.take(8).forEachIndexed { i, k -> Box(Modifier.size(if (i == 0) 56.dp else 36.dp).clip(CircleShape).background(Hulls[k].lighter(.5f)), contentAlignment = Alignment.Center) { Text(Animals[k], fontSize = if (i == 0) 32.sp else 21.sp) } }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp)) {
            val full = maxWidth; val dw = (full - 40.dp) / Harbor.DOCKS; val high = maxHeight
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0277BD))))
                for (j in 0..14) { val y = size.height * (j + .5f) / 15; val o = kotlin.math.sin(wave + j) * 20f; for (i in -1..5) drawArc(Color.White.copy(alpha = .16f), 20f, 140f, false, Offset(size.width * i / 5 + o + (j % 2) * 60f, y), Size(70f, 18f), style = Stroke(5f)) }
            }
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth().background(Color(0xFF8D6E63)).padding(horizontal = 8.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0 until Harbor.DOCKS) Box(Modifier.size(dw).clip(RoundedCornerShape(14.dp)).background(Color(0xFF29B6F6)), contentAlignment = Alignment.Center) { h.docks.getOrNull(i)?.let { BoatView(it, dw * .95f, false) } }
                }
                Spacer(Modifier.height(16.dp))
                val lw = minOf(full / h.lanes.size, 92.dp); val rows = ((high - dw - 40.dp) / (lw * .82f)).toInt().coerceIn(2, 5)
                Row {
                    h.lanes.forEachIndexed { i, lane ->
                        Column(Modifier.width(lw).heightIn(min = lw * .82f).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { send(i) }.testTag("lane_$i"), horizontalAlignment = Alignment.CenterHorizontally) {
                            lane.take(rows).forEachIndexed { j, b -> Box(Modifier.height(lw * .82f)) { BoatView(b, lw * .8f, j > 0) } }
                            if (lane.size > rows) Text("+${lane.size - rows}", style = Kid.copy(color = Color.White, fontSize = 18.sp))
                        }
                    }
                }
            }
        }
        if (run.n in 1..3) Text("Tap a front boat. Send the one the first animal needs", style = Kid.copy(fontSize = 15.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(6.dp))
    }
}
