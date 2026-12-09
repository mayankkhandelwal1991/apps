package com.mayank.spotthedifference

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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

const val HINTS = 3
/** Each picture's width / height. */
const val PIC_ASPECT = 1.3f

@Composable
fun SpotGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Round(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private class Miss(val id: Int, val panel: Int, val at: Offset)

@Composable
private fun Round(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val spot = remember { Spot(Levels.make(n, today)) }
    val pair = spot.pair
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var hintAt by remember { mutableStateOf<Int?>(null) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val rings = remember { List(pair.diffs.size) { Animatable(0f) } }
    val misses = remember { mutableStateListOf<Miss>() }
    var mid by remember { mutableIntStateOf(0) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3_000, easing = LinearEasing)), label = "loop")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(500); speaker.say("Find ${pair.diffs.size} differences!") }

    fun tapped(panelNo: Int, o: Offset, w: Float, h: Float) {
        if (done) return
        val i = spot.tap(o.x / w, o.y / h, w / h)
        if (i == null) { kit.sound.play("tap", .7f); misses += Miss(mid++, panelNo, o); return }
        kit.sound.play("pop", .9f + spot.found.count { it } * .08f); kit.sound.buzz(20)
        if (hintAt == i) hintAt = null
        tick++
        scope.launch { rings[i].animateTo(1f, spring(.4f, 200f)) }
        if (spot.done) {
            done = true
            if (n == Levels.DAILY) { if (spot.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", spot.stars) } else kit.prefs.setStars(n, spot.stars)
            scope.launch { delay(600); kit.sound.play("win"); speaker.say("You spotted them all!"); delay(1_600); panel = true }
        } else speaker.say("${spot.found.count { it }}!")
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "spot_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(Levels.sceneNames[pair.scene], style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text(if (n == Levels.DAILY) "Daily puzzle" else "Level $n", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                val left = HINTS - spot.hints
                RoundButton("💡", p.secondary, size = 50.dp, enabled = left > 0 && !done, tag = "hint") {
                    spot.hint()?.let { hintAt = it; kit.sound.play("hint"); tick++; scope.launch { delay(3_500); if (hintAt == it) hintAt = null } }
                }
                Text("$left", style = Kid.copy(color = Color.White, fontSize = 18.sp), modifier = Modifier.padding(start = 4.dp).testTag("hints_$left"))
            }
            // found counter: one dot per difference
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp).testTag("found_${spot.found.count { it }}"), horizontalArrangement = Arrangement.Center) {
                @Suppress("UNUSED_EXPRESSION") tick
                for (i in pair.diffs.indices) Box(Modifier.padding(horizontal = 4.dp).size(22.dp).clip(CircleShape)
                    .background(if (spot.found[i]) Color(0xFF2ECC71) else Color.White.copy(alpha = .4f)), contentAlignment = Alignment.Center) {
                    if (spot.found[i]) Text("✔", style = Kid.copy(color = Color.White, fontSize = 12.sp))
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                val gap = with(LocalDensity.current) { 12.dp.toPx() }
                val wPx = minOf(constraints.maxWidth.toFloat(), (constraints.maxHeight - gap) / 2 * PIC_ASPECT)
                val hPx = wPx / PIC_ASPECT
                val wDp = with(LocalDensity.current) { wPx.toDp() }; val hDp = with(LocalDensity.current) { hPx.toDp() }
                val onTap by rememberUpdatedState(::tapped)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (panelNo in 0..1) {
                        Box(Modifier.size(wDp, hDp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                            .pointerInput(panelNo) { detectTapGestures { o -> onTap(panelNo, o, size.width.toFloat(), size.height.toFloat()) } }
                            .testTag("pic_$panelNo")) {
                            Canvas(Modifier.fillMaxSize()) {
                                @Suppress("UNUSED_EXPRESSION") tick
                                val w = size.width; val h = size.height
                                drawBackdrop(pair.scene, t)
                                for (e in if (panelNo == 0) pair.left else pair.right) drawElem(e, w, h, t)
                                for ((i, d) in pair.diffs.withIndex()) {
                                    val c = Offset(d.x * w, d.y * h); val r = maxOf(d.r, .07f) * w * 1.1f
                                    if (spot.found[i]) { drawCircle(Color.White, r * rings[i].value, c, style = Stroke(w * .014f)); drawCircle(Color(0xFF2ECC71), r * rings[i].value, c, style = Stroke(w * .008f)) }
                                    if (hintAt == i) drawCircle(Color(0xFFFFC233), r * (1.1f + .3f * pulse), c, style = Stroke(w * .012f))
                                }
                            }
                            for (m in misses) if (m.panel == panelNo) key(m.id) {
                                val a = remember { Animatable(0f) }
                                LaunchedEffect(Unit) { a.animateTo(1f, tween(500)); misses.remove(m) }
                                Canvas(Modifier.fillMaxSize()) {
                                    val s = size.width * .025f; val col = Color(0xFFFF4D6D).copy(alpha = 1f - a.value)
                                    drawLine(col, m.at - Offset(s, s), m.at + Offset(s, s), size.width * .01f, StrokeCap.Round); drawLine(col, m.at + Offset(-s, s), m.at + Offset(s, -s), size.width * .01f, StrokeCap.Round)
                                }
                            }
                        }
                    }
                }
            }
            Text(if (done) "All found!" else "Tap what is different in either picture", style = Kid.copy(color = Color.White, fontSize = 16.sp),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp))
            Spacer(Modifier.height(2.dp))
        }
        if (done) Confetti(Paints)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Well done!", "Sharp eyes!", "Super spotter!")[spot.stars - 1])
        Stars(spot.stars)
        Text("You found all ${pair.diffs.size} differences!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next level", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: two little houses, one with a different roof, and a ring around it. */
@Composable
fun LogoSpot(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(.9f, 1.1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "k")
    Canvas(modifier) {
        val s = size.minDimension
        drawElem(Elem(4, .28f, .55f, .4f, 3), s, s, 0f); drawElem(Elem(4, .72f, .55f, .4f, 0), s, s, 0f)
        drawCircle(Color(0xFF2ECC71), s * .26f * k, Offset(s * .72f, s * .52f), style = Stroke(s * .04f))
    }
}
