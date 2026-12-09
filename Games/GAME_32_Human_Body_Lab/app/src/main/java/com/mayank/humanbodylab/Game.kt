package com.mayank.humanbodylab

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** The lens sits up and to the left of the finger, like holding a magnifier by its handle. */
const val GRIP_GAP_DP = 26f
val GRIP_DIR = Offset(-.6f, -.8f)

/** Body box inside a space of [w] x [h] px (half as wide as tall, centred). */
fun bodyBox(w: Float, h: Float): Rect {
    val bh = minOf(h * .86f, w * 2f * .62f); val bw = bh / 2
    return Rect(Offset((w - bw) / 2, h * .03f), Size(bw, bh))
}

@Composable
fun BodyGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val scan = remember { Scan(Levels.level(n, today)) }
    val lv = scan.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var lens by remember { mutableStateOf<Offset?>(null) }      // lens centre in body coordinates
    var showing by remember { mutableStateOf<Part?>(null) }     // just found: its fact is on the card
    var hintOn by remember { mutableStateOf(false) }
    var named by remember { mutableStateOf<Part?>(null) }
    var panel by remember { mutableStateOf(false) }
    val reveal = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 100f, infiniteRepeatable(tween(100_000, easing = LinearEasing)), label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "bob")
    BackHandler(onBack = onLevels)

    fun clueText() = if (lv.clueByUse) scan.target.clue else "Find the ${scan.target.title}!"
    fun ask() { if (!scan.done) speaker.say(clueText()) }
    LaunchedEffect(Unit) { delay(500); ask() }

    // the lens has to rest on a part for a moment: on the target it is found; elsewhere the part is named
    val under = lens?.let { Body.partAt(scan.view, it.x, it.y) }
    LaunchedEffect(lens, scan.round) {
        val l = lens ?: return@LaunchedEffect
        if (showing != null || scan.done) return@LaunchedEffect
        delay(550)
        val found = scan.target
        if (scan.look(l.x, l.y)) {
            showing = found; hintOn = false; kit.sound.play("complete"); speaker.say(found.fact); tick++
            scope.launch {      // not tied to this effect: the round change below would cancel it
                reveal.snapTo(0f); reveal.animateTo(1f, tween(500)); delay(1_700); reveal.animateTo(0f, tween(500))
                delay(1_200)
                if (scan.done) {
                    if (n == Levels.DAILY) { if (scan.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", scan.stars) } else kit.prefs.setStars(n, scan.stars)
                    kit.sound.play("win"); kit.sound.buzz(40); speaker.say("You found them all, doctor!"); delay(1_400); panel = true
                } else { showing = null; lens = null; named = null; kit.sound.play("star"); ask(); tick++ }
            }
        } else {
            val part = Body.partAt(scan.view, l.x, l.y)
            if (part != null && part != named) { named = part; kit.sound.play("tap"); delay(350); speaker.say("That's the ${part.title}.") }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "body_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily check-up" else "Check-up $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Row(Modifier.testTag("round_${scan.round}"), verticalAlignment = Alignment.CenterVertically) {
                        for (k in 0 until Levels.ROUNDS) Box(Modifier.padding(end = 5.dp, top = 4.dp).size(12.dp).clip(CircleShape).background(if (k < scan.round) Color(0xFFFFD54F) else Color.White.copy(alpha = .35f)))
                        Spacer(Modifier.width(6.dp))
                        Text(if (scan.view == View.ORGANS) "X-ray: insides" else "X-ray: bones", style = Kid.copy(fontSize = 13.sp, color = Color.White), modifier = Modifier.testTag("view_${scan.view}"))
                    }
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); showing?.let { speaker.say(it.fact) } ?: ask() }
                Spacer(Modifier.width(6.dp))
                RoundButton("💡", p.accent, size = 48.dp, enabled = showing == null && !scan.done, tag = "hint") {
                    kit.sound.play("hint"); scan.hint(); hintOn = true; speaker.say("Look where it glows!"); tick++
                }
            }
            // the clue / fact card
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 84.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                .background(if (showing != null) Brush.horizontalGradient(listOf(Color(0xFFE9FFF3), Color.White)) else Brush.horizontalGradient(listOf(Color.White, Color(0xFFEAF6FF))))
                .padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                val pic = showing ?: if (!lv.clueByUse && !scan.done) scan.target else null
                if (pic != null) {
                    Canvas(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))) { zoom(pic, t) }
                    Spacer(Modifier.width(10.dp))
                }
                Column(Modifier.weight(1f)) {
                    val s = showing
                    if (s != null) {
                        Text("You found the ${s.title}!", style = Kid.copy(fontSize = 18.sp, color = Color(0xFF1F9C5E)))
                        Text(s.fact, style = Kid.copy(fontSize = 14.sp, color = Ink), modifier = Modifier.testTag("found_${s.name}"))
                    } else if (!scan.done) {
                        Text(clueText(), style = Kid.copy(fontSize = 19.sp, color = Ink), modifier = Modifier.testTag("clue_${scan.target.name}"))
                        Text("Slide the X-ray over the body", style = Kid.copy(fontSize = 13.sp, color = Color(0xFF6B6580)))
                    }
                }
            }
            // the body and the X-ray lens
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(8.dp)) {
                @Suppress("UNUSED_EXPRESSION") tick
                Canvas(Modifier.fillMaxSize().testTag("space").pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val b = bodyBox(size.width.toFloat(), size.height.toFloat())
                        val lensR = lv.lens * b.width
                        fun move(pos: Offset) {
                            if (showing != null) return
                            val c = pos + GRIP_DIR * (lensR + GRIP_GAP_DP.dp.toPx())
                            lens = Offset((c.x - b.left) / b.width, (c.y - b.top) / b.height)
                        }
                        move(down.position)
                        while (true) {
                            val ev = awaitPointerEvent(); val ch = ev.changes.firstOrNull() ?: break
                            if (!ch.pressed) break
                            move(ch.position); ch.consume()
                        }
                    }
                }) {
                    val b = bodyBox(size.width, size.height)
                    // floor and lab wall
                    drawRoundRect(Color.White.copy(alpha = .12f), Offset(b.left - b.width * .25f, b.top - 8f), Size(b.width * 1.5f, b.height + 16f), androidx.compose.ui.geometry.CornerRadius(40f))
                    kid(b, lv.kid, t)
                    if (hintOn && showing == null && !scan.done) for (s in scan.target.spots) {
                        val c = Offset(b.left + s.x * b.width, b.top + s.y * b.height)
                        drawCircle(Color(0xFFFFF59D).copy(alpha = .35f + .25f * bob), b.width * (.12f + .03f * bob), c)
                        drawCircle(Color(0xFFFFF59D), b.width * (.14f + .03f * bob), c, style = Stroke(5f))
                    }
                    val lensR = lv.lens * b.width
                    val l = lens
                    if (reveal.value > 0f) {
                        // found: the whole body turns to X-ray for a moment
                        val r = lensR + (b.height) * reveal.value
                        val c = if (l != null) Offset(b.left + l.x * b.width, b.top + l.y * b.height) else b.center
                        clipPath(Path().apply { addOval(Rect(c, r)) }) { xray(b, scan.target.let { showing?.view ?: it.view }, t, showing) }
                    } else if (l != null) {
                        val c = Offset(b.left + l.x * b.width, b.top + l.y * b.height)
                        clipPath(Path().apply { addOval(Rect(c, lensR)) }) { xray(b, scan.view, t) }
                        drawCircle(Color(0xFF7FD8FF).copy(alpha = .25f), lensR * 1.04f, c, style = Stroke(lensR * .08f))
                        drawCircle(Color(0xFF37474F), lensR, c, style = Stroke(lensR * .1f))
                        drawCircle(Color.White.copy(alpha = .5f), lensR * .8f, c - Offset(lensR * .1f, lensR * .1f), style = Stroke(lensR * .04f))
                        val grip = c - GRIP_DIR * (lensR + GRIP_GAP_DP.dp.toPx())
                        drawLine(Color(0xFF37474F), c - GRIP_DIR * lensR, grip, lensR * .18f, StrokeCap.Round)
                        drawLine(Color(0xFFFF8A3D), c - GRIP_DIR * (lensR * 1.25f), grip, lensR * .14f, StrokeCap.Round)
                        // crosshair
                        drawLine(Color.White.copy(alpha = .6f), c - Offset(lensR * .15f, 0f), c + Offset(lensR * .15f, 0f), 2f)
                        drawLine(Color.White.copy(alpha = .6f), c - Offset(0f, lensR * .15f), c + Offset(0f, lensR * .15f), 2f)
                    } else {
                        // a resting lens next to the child invites a drag
                        val c = Offset(b.right + b.width * .1f, b.top + b.height * .78f)
                        drawCircle(Color(0xFF0E3A5C), lensR * .7f, c); drawCircle(Color(0xFF37474F), lensR * .7f, c, style = Stroke(lensR * .1f))
                        drawLine(Color(0xFFFF8A3D), c + Offset(lensR * .5f, lensR * .5f), c + Offset(lensR * 1.1f, lensR * 1.1f), lensR * .14f, StrokeCap.Round)
                        drawCircle(Color.White.copy(alpha = .4f + .3f * bob), lensR * .25f, c)
                    }
                }
                val l = lens
                if (l != null && under != null && showing == null && reveal.value == 0f) {
                    Text(under.title, style = Kid.copy(fontSize = 14.sp, color = Color.White), modifier = Modifier.align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(12.dp)).background(Color(0xCC0E3A5C)).padding(horizontal = 12.dp, vertical = 4.dp).testTag("under_${under.name}"))
                }
            }
            Text(if (showing != null) "Great finding!" else "Hold the orange handle and slide", style = Kid.copy(fontSize = 15.sp, color = Color.White), modifier = Modifier.padding(bottom = 12.dp))
        }
        if (scan.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good looking!", "Great doctor!", "Body expert!")[scan.stars - 1])
        Stars(scan.stars)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { for (pt in lv.targets) Canvas(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))) { zoom(pt, 0f) } }
        Text("${Levels.ROUNDS} found" + if (scan.hints > 0) " · ${scan.hints} hints" else " · no hints!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next check-up", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** A close-up X-ray of one part, centred in the canvas. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.zoom(part: Part, t: Float) {
    val s = part.spots.first()
    val bw = size.minDimension * .42f / maxOf(s.rx, s.ry * 2f)
    val b = Rect(Offset(center.x - s.x * bw, center.y - s.y * bw * 2), Size(bw, bw * 2))
    xray(b, part.view, t, null)
}

/** Drawn logo: an X-ray lens over a beating heart. */
@Composable
fun LogoBody(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 10f, infiniteRepeatable(tween(10_000, easing = LinearEasing)), label = "t")
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(120.dp).clip(CircleShape).scale(1f)) { zoom(Part.HEART, t) }
        Canvas(Modifier.size(150.dp)) {
            drawCircle(Color(0xFF37474F), size.minDimension * .41f, style = Stroke(size.minDimension * .06f))
            drawLine(Color(0xFFFF8A3D), center + Offset(size.minDimension * .3f, size.minDimension * .3f), center + Offset(size.minDimension * .48f, size.minDimension * .48f), size.minDimension * .08f, StrokeCap.Round)
        }
    }
}
