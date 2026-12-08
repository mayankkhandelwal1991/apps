package com.mayank.dottodotpictures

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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import com.mayank.gamekit.rememberSpeaker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val LineCols = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF1EC8C8), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val letterNames = listOf("ay", "bee", "see", "dee", "ee", "eff", "jee", "aitch", "eye", "jay", "kay", "el", "em", "en", "oh", "pee", "cue", "ar",
    "ess", "tee", "you", "vee", "double you", "ex", "why", "zee")

@Composable
fun DotsGame(daily: Boolean, exit: () -> Unit) {
    val today = System.currentTimeMillis() / 86_400_000L
    var level by remember { mutableStateOf(if (daily) Pictures.daily(today) else 0) }
    var isDaily by remember { mutableStateOf(daily) }
    if (level == 0) LevelSelect(Pictures.COUNT, onBack = exit, onPick = { level = it; isDaily = false })
    else key(level, isDaily) {
        Puzzle(level, isDaily, onLevels = { if (isDaily) exit() else level = 0 }, onGo = { level = it; isDaily = false })
    }
}

private class Burst(val id: Int, val at: Offset)

@Composable
private fun Puzzle(level: Int, daily: Boolean, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val pic = Pictures.all[level - 1]
    val join = remember { Join(pic) }
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    val measurer = rememberTextMeasurer()
    var tick by remember { mutableIntStateOf(0) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    var idle by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val reveal = remember { Animatable(0f) }
    val shakes = remember { mutableStateMapOf<Int, Int>() }
    val bursts = remember { mutableStateListOf<Burst>() }
    var bid by remember { mutableIntStateOf(0) }
    val today = System.currentTimeMillis() / 86_400_000L
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "loop")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onLevels)
    LaunchedEffect(tick, finished) { idle = false; if (!finished) { delay(5_000); idle = true; kit.sound.play("hint") } }

    fun spoken(i: Int) = if (Pictures.letters(level)) letterNames[i] else (i + 1).toString()
    fun finish() {
        finished = true
        val stars = join.stars
        if (daily) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(level, stars)
        scope.launch {
            delay(250); kit.sound.play("complete")
            reveal.animateTo(1f, tween(1_000)); kit.sound.play("win"); speaker.say("It's a ${pic.name.lowercase()}!")
            delay(1_800); panel = true
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "dots_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (finished) "${pic.name}!" else "What is it?", style = Kid.copy(color = Color.White, fontSize = 22.sp))
                    Text((if (daily) "Picture of the day" else "Picture $level") + " · ${pic.dots.size} dots" + if (Pictures.letters(level)) " · A B C" else "",
                        style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                Box(Modifier.shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 6.dp).testTag("next_${join.next}")) {
                    Text(if (finished) "★" else Pictures.label(level, join.next), style = Kid.copy(fontSize = 24.sp, color = LineCols[maxOf(0, join.next) % LineCols.size]))
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
                val side = minOf(constraints.maxWidth, constraints.maxHeight).toFloat()
                val box = side * .86f; val pad = (side - box) / 2
                fun scr(d: D) = Offset(pad + d.x * box, pad + d.y * box)
                val hitR = side * .07f
                val onTouch by rememberUpdatedState { o: Offset, isDown: Boolean ->
                    finger = o
                    val i = join.dotAt((o.x - pad) / box, (o.y - pad) / box, hitR / box)
                    if (i != null && (isDown || i == join.next)) {
                        when (join.touch(i)) {
                            Join.Result.RIGHT -> { kit.sound.play("pop", .8f + join.reached * .03f); speaker.say(spoken(i)); bursts += Burst(bid++, scr(pic.dots[i])); tick++ }
                            Join.Result.DONE -> { kit.sound.play("pop", 1.6f); speaker.say(spoken(i)); bursts += Burst(bid++, scr(pic.dots[i])); tick++; finish() }
                            Join.Result.WRONG -> { kit.sound.play("error"); kit.sound.buzz(35); shakes[i] = (shakes[i] ?: 0) + 1; tick++ }
                            Join.Result.SAME -> {}
                        }
                    }
                }
                val sideDp = with(LocalDensity.current) { side.toDp() }
                Box(Modifier.size(sideDp).shadow(10.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFFDF6), Color(0xFFF3F0FF))))
                    .pointerInput(finished) {
                        if (finished) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(); onTouch(down.position, true)
                            while (true) {
                                val ev = awaitPointerEvent(); val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) break
                                onTouch(ch.position, false); ch.consume()
                            }
                            finger = null; tick++
                        }
                    }.testTag("board")) {
                    Canvas(Modifier.fillMaxSize().graphicsLayer {
                        if (finished) { val b = sin(t * 2 * PI.toFloat() * 2) * .03f * reveal.value; scaleX = 1f + b; scaleY = 1f - b; rotationZ = sin(t * 2 * PI.toFloat()) * 3f * reveal.value }
                    }) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        val dots = pic.dots.map(::scr)
                        val w = side * .022f
                        // the coloured picture fades in under the lines
                        if (finished) {
                            val outline = Path().apply { dots.forEachIndexed { i, o -> if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) }; close() }
                            val col = Color(pic.fill)
                            drawPath(outline, Brush.verticalGradient(listOf(col.lighter(.25f), col, col.darker(.12f)), pad, pad + box), alpha = reveal.value)
                            if (reveal.value > .3f) drawDetails(pic.kind, { x, y -> Offset(pad + x * box, pad + y * box) }, box, t, (reveal.value - .3f) / .7f)
                        }
                        // joined lines
                        for (k in 1 until join.reached) drawLine(LineCols[k % LineCols.size].copy(alpha = if (finished) .9f else 1f), dots[k - 1], dots[k], w, StrokeCap.Round)
                        if (finished) drawLine(LineCols[0], dots.last(), dots.first(), w, StrokeCap.Round)
                        // live line to the finger
                        finger?.let { f -> if (!finished) drawLine(LineCols[join.reached % LineCols.size].copy(alpha = .5f), dots[join.reached - 1], f, w * .8f, StrokeCap.Round) }
                        // dots and labels
                        if (!finished || reveal.value < 1f) {
                            val fade = 1f - reveal.value
                            val cx = dots.map { it.x }.average().toFloat(); val cy = dots.map { it.y }.average().toFloat()
                            for ((i, o) in dots.withIndex()) {
                                val isNext = i == join.next; val joined = i < join.reached
                                val r = side * (if (isNext) .026f + .006f * pulse else .02f)
                                val shake = (shakes[i] ?: 0)
                                val so = if (shake > 0) Offset(sin(t * 80f) * side * .006f * (1f - pulse), 0f) else Offset.Zero
                                if (isNext && idle) drawCircle(Color(0xFFFFC233).copy(alpha = .5f * fade), r * (2.2f + pulse), o)
                                if (isNext) drawCircle(Color(0xFF2ECC71).copy(alpha = .3f * fade), r * 1.9f, o)
                                drawCircle(if (joined) LineCols[i % LineCols.size] else if (isNext) Color(0xFF2ECC71) else Color.White, r, o + so, alpha = fade)
                                drawCircle(Ink.copy(alpha = .75f * fade), r, o + so, style = Stroke(side * .005f))
                                val dir = Offset(o.x - cx, o.y - cy).let { val l = hypot(it.x, it.y).coerceAtLeast(1f); Offset(it.x / l, it.y / l) }
                                label(measurer, Pictures.label(level, i), o + so + dir * side * .055f, side * (if (isNext) .05f else .038f),
                                    (if (isNext) Color(0xFF1E9E55) else if (joined) Color(0xFF8E8AA0) else Ink).copy(alpha = fade))
                            }
                        }
                    }
                    for (b in bursts) key(b.id) {
                        val a = remember { Animatable(0f) }
                        LaunchedEffect(Unit) { a.animateTo(1f, tween(550)); bursts.remove(b) }
                        Canvas(Modifier.fillMaxSize()) {
                            for (k in 0 until 6) { val ang = k * PI.toFloat() / 3 + b.id; drawCircle(LineCols[(k + b.id) % LineCols.size].copy(alpha = 1f - a.value), side * .012f * (1f - a.value * .5f),
                                b.at + Offset(cos(ang), sin(ang)) * side * .07f * a.value) }
                        }
                    }
                    if (finished) Box(Modifier.fillMaxSize().testTag("finished"))
                }
            }
            Text(if (finished) "You found a ${pic.name.lowercase()}!" else if (join.reached == 1) "Start at ${Pictures.label(level, 0)}, then touch ${Pictures.label(level, 1)}" else "Next: ${Pictures.label(level, join.next)}",
                style = Kid.copy(color = Color.White, fontSize = 18.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
        }
        if (finished) Confetti(LineCols)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good job!", "Great!", "Perfect!")[join.stars - 1])
        Stars(join.stars)
        Text("It's a ${pic.name.lowercase()}!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (!daily && level < Pictures.COUNT)
            BigButton("Next picture", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(level + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(level) } }
        BigButton(if (daily) "Back" else "Pictures", p.primary, Modifier.fillMaxWidth(), emoji = "🖼️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.label(m: TextMeasurer, s: String, c: Offset, px: Float, col: Color) {
    val r = m.measure(s, TextStyle(fontSize = (px / density / fontScale).sp, fontWeight = FontWeight.Black, color = col))
    drawText(r, topLeft = c - Offset(r.size.width / 2f, r.size.height / 2f))
}

/** Little extras drawn on the finished picture. [at] maps box units to the screen; [a] 0..1 fades them in. */
private fun DrawScope.drawDetails(kind: Int, at: (Float, Float) -> Offset, box: Float, t: Float, a: Float) {
    val u = box
    fun eye(x: Float, y: Float, r: Float = .035f) { drawCircle(Color.White, u * r, at(x, y), alpha = a); drawCircle(Ink, u * r * .55f, at(x + r * .15f, y), alpha = a); drawCircle(Color.White, u * r * .2f, at(x, y - r * .3f), alpha = a) }
    fun smile(x: Float, y: Float, w: Float = .12f) = drawArc(Ink, 20f, 140f, false, at(x - w / 2, y - w * .3f), Size(u * w, u * w * .6f), style = Stroke(u * .012f, cap = StrokeCap.Round), alpha = a)
    fun rect(x: Float, y: Float, w: Float, h: Float, c: Color) = drawRoundRect(c, at(x, y), Size(u * w, u * h), CornerRadius(u * .02f), alpha = a)
    val wave = sin(t * 2 * PI).toFloat()
    when (kind) {
        0 -> { drawLine(Color(0xFFFF4D6D), at(.5f, .1f), at(.5f, .9f), u * .01f, alpha = a); drawLine(Color(0xFFFF4D6D), at(.2f, .45f), at(.8f, .45f), u * .01f, alpha = a)
            val tail = Path().apply { moveTo(at(.5f, .9f).x, at(.5f, .9f).y); for (k in 1..6) { val o = at(.5f + sin(k + t * 6.28f) * .05f, .9f + k * .015f); lineTo(o.x, o.y) } }
            drawPath(tail, Ink, style = Stroke(u * .008f), alpha = a) }
        1 -> { rect(.43f, .66f, .14f, .24f, Color(0xFF8A5530)); rect(.27f, .52f, .12f, .12f, Color(0xFFBFE4FF)); rect(.61f, .52f, .12f, .12f, Color(0xFFBFE4FF))
            for (k in 0..2) drawCircle(Color.White.copy(alpha = .6f), u * (.03f + k * .01f), at(.7f + k * .02f, .2f - k * .06f - t * .05f), alpha = a) }
        2 -> for ((k, x) in listOf(.3f, .5f, .7f).withIndex()) drawCircle(listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFF2ECC71))[k], u * .035f, at(x, .68f), alpha = a)
        3 -> { rect(.38f, .35f, .11f, .13f, Color(0xFFBFE4FF)); rect(.52f, .35f, .11f, .13f, Color(0xFFBFE4FF))
            for (x in listOf(.27f, .73f)) rotate(t * 720f, at(x, .72f)) { drawCircle(Ink, u * .08f, at(x, .72f), alpha = a); drawCircle(Color(0xFFD9D4E4), u * .035f, at(x, .72f), alpha = a); drawLine(Ink, at(x - .03f, .72f), at(x + .03f, .72f), u * .01f, alpha = a) } }
        4 -> { eye(.28f, .45f); smile(.2f, .56f, .08f); for (k in 0..2) drawCircle(Color(0xFFBFE4FF), u * (.015f + k * .006f), at(.08f - k * .01f, .4f - k * .08f - t * .04f), style = Stroke(u * .005f), alpha = a) }
        5 -> for (k in 0..2) drawArc(Color(0xFF3D8BFF), 180f, 180f, false, at(.05f + k * .3f + wave * .02f, .88f), Size(u * .3f, u * .08f), style = Stroke(u * .015f), alpha = a)
        6 -> { eye(.43f, .5f, .03f); eye(.57f, .5f, .03f); smile(.5f, .6f, .1f) }
        7 -> for ((x, y) in listOf(.3f to .35f, .5f to .25f, .7f to .37f, .42f to .43f)) drawCircle(Color.White, u * .04f, at(x, y), alpha = a)
        8 -> { eye(.38f, .5f); eye(.62f, .5f); drawCircle(Color(0xFFFF8FB1), u * .025f, at(.5f, .62f), alpha = a); smile(.5f, .7f, .1f)
            for (s in listOf(-1f, 1f)) for (dy in listOf(0f, .04f)) drawLine(Ink, at(.5f + s * .1f, .64f + dy), at(.5f + s * .3f, .6f + dy * 1.6f), u * .006f, alpha = a) }
        9 -> { drawCircle(Color(0xFF3D8BFF), u * .06f, at(.5f, .38f), alpha = a); drawCircle(Color.White, u * .06f, at(.5f, .38f), style = Stroke(u * .012f), alpha = a)
            val f = .1f + .04f * wave; drawPath(Path().apply { val l = at(.4f, .82f); moveTo(l.x, l.y); val r = at(.6f, .82f); lineTo(r.x, r.y); val b = at(.5f, .82f + f); lineTo(b.x, b.y); close() }, Color(0xFFFF8A3D), alpha = a) }
        10 -> { drawCircle(Color(0xFFFFF3B0), u * .09f, at(.38f, .42f), alpha = a); drawCircle(Color(0xFFFFF3B0), u * .09f, at(.62f, .42f), alpha = a); eye(.38f, .42f, .05f); eye(.62f, .42f, .05f)
            drawPath(Path().apply { val p1 = at(.46f, .52f); moveTo(p1.x, p1.y); val p2 = at(.54f, .52f); lineTo(p2.x, p2.y); val p3 = at(.5f, .6f); lineTo(p3.x, p3.y); close() }, Color(0xFFFF8A3D), alpha = a)
            drawOval(Color(0xFFE6C9A8), at(.32f, .62f), Size(u * .36f, u * .24f), alpha = a) }
        11 -> { eye(.8f, .42f, .025f); drawPath(Path().apply { val p1 = at(.88f, .4f); moveTo(p1.x, p1.y); val p2 = at(.98f, .42f); lineTo(p2.x, p2.y); val p3 = at(.88f, .46f); lineTo(p3.x, p3.y); close() }, Color(0xFFFFC233), alpha = a)
            rotate(wave * 15f, at(.55f, .45f)) { drawOval(Color(0xFF2F6FE0), at(.4f, .35f), Size(u * .25f, u * .15f), alpha = a) } }
        12 -> { drawCircle(Color.White.copy(alpha = .5f), u * .06f, at(.3f, .3f), alpha = a); eye(.4f, .45f, .03f); eye(.6f, .45f, .03f); smile(.5f, .56f, .1f) }
        13 -> { drawLine(Color(0xFF7A4A24), at(.5f, .3f), at(.52f, .1f), u * .02f, StrokeCap.Round, alpha = a); drawOval(Color(0xFF3CB45A), at(.53f, .08f), Size(u * .14f, u * .07f), alpha = a); drawOval(Color.White.copy(alpha = .4f), at(.22f, .4f), Size(u * .06f, u * .14f), alpha = a) }
        14 -> { for (k in 0..5) drawLine(Color(0xFFC9873F), at(.36f + k * .05f, .52f), at(.48f + k * .01f, .85f), u * .006f, alpha = a); drawCircle(Color(0xFFE8333F), u * .04f, at(.5f, .07f + wave * .005f), alpha = a) }
        15 -> { eye(.3f, .48f); smile(.24f, .58f, .08f); for (k in 0..3) { val h = (.1f + .04f * wave) * (k + 1) / 4f; drawCircle(Color(0xFF8FD3FF), u * .015f, at(.3f + (k - 1.5f) * .04f, .28f - h), alpha = a) } }
        16 -> for ((x, y) in listOf(.35f to .62f, .62f to .45f, .45f to .38f, .7f to .64f)) drawCircle(listOf(Color(0xFFE8333F), Color(0xFFFFC233))[(x * 10).toInt() % 2], u * .025f, at(x, y), alpha = a)
        17 -> { for ((x, y) in listOf(.38f to .45f, .52f to .42f, .62f to .52f, .45f to .55f)) drawCircle(Color(0xFF1E9E55), u * .045f, at(x, y), alpha = a); eye(.88f, .44f, .022f) }
        18 -> { drawCircle(Color(0xFFFFE07A), u * .25f, at(.5f, .52f), alpha = a); eye(.42f, .47f); eye(.58f, .47f); smile(.5f, .6f, .14f)
            drawCircle(Color(0xFFFF8FB1).copy(alpha = .5f), u * .03f, at(.36f, .58f), alpha = a); drawCircle(Color(0xFFFF8FB1).copy(alpha = .5f), u * .03f, at(.64f, .58f), alpha = a) }
        19 -> { scale(1f + .04f * wave, 1f, at(.5f, .5f)) { for ((x, y) in listOf(.25f to .3f, .75f to .3f, .3f to .7f, .7f to .7f)) drawCircle(Color(0xFFFFC233), u * .06f, at(x, y), alpha = a) }
            drawOval(Ink, at(.47f, .25f), Size(u * .06f, u * .5f), alpha = a); drawLine(Ink, at(.49f, .27f), at(.42f, .12f), u * .008f, alpha = a); drawLine(Ink, at(.51f, .27f), at(.58f, .12f), u * .008f, alpha = a) }
        20 -> { drawCircle(Color(0xFFFFC233), u * .12f, at(.5f, .52f), alpha = a); eye(.45f, .5f, .025f); eye(.55f, .5f, .025f); smile(.5f, .57f, .07f) }
        21 -> { val sp = Path(); for (k in 0..40) { val ang = k * .35f; val r = .02f + k * .0045f; val o = at(.53f + cos(ang) * r, .55f + sin(ang) * r); if (k == 0) sp.moveTo(o.x, o.y) else sp.lineTo(o.x, o.y) }
            drawPath(sp, Color(0xFFB2662E), style = Stroke(u * .012f), alpha = a); eye(.91f, .5f, .022f) }
        22 -> { for (k in 0..2) drawCircle(Color.White.copy(alpha = .5f), u * (.02f + k * .008f), at(.95f + k * .01f, .32f - k * .07f - t * .05f), alpha = a); rect(.3f, .55f, .4f, .05f, Color(0xFFFFC233)) }
        23 -> { rect(.6f, .32f, .24f, .15f, Color(0xFFBFE4FF)); for (x in listOf(.15f, .4f, .7f)) rotate(t * 720f, at(x, .84f)) { drawCircle(Ink, u * .07f, at(x, .84f), alpha = a); drawLine(Color(0xFFD9D4E4), at(x - .05f, .84f), at(x + .05f, .84f), u * .01f, alpha = a) }
            for (k in 0..2) drawCircle(Color(0xFFDDDDDD), u * (.03f + k * .015f), at(.24f + k * .03f, .14f - k * .05f - t * .03f), alpha = a * .8f) }
        24 -> for (k in 0..3) { val x = .2f + k * .2f; drawLine(Color(0xFF8FD3FF), at(x + wave * .01f, .55f + k % 2 * .1f), at(x - .02f, .63f + k % 2 * .1f), u * .01f, StrokeCap.Round, alpha = a) }
        25 -> { for (k in 0..3) drawCircle(Color(0xFFBFE4FF), u * .02f, at(.25f + k * .1f, .5f), alpha = a); drawCircle(Color(0xFFFF4D6D), u * .03f, at(.06f, .5f), alpha = a) }
        26 -> { rect(.43f, .7f, .14f, .22f, Color(0xFF8A5530)); for (x in listOf(.15f, .85f)) rect(x - .03f, .5f, .06f, .1f, Color(0xFF5B3FD6))
            drawLine(Ink, at(.5f, .46f), at(.5f, .3f), u * .008f, alpha = a); drawRect(Color(0xFFFF4D6D), at(.5f, .3f), Size(u * (.1f + .01f * wave), u * .06f), alpha = a) }
        27 -> { for ((x, y) in listOf(.76f to .32f, .72f to .68f)) drawCircle(Color(0xFFF2C230), u * .03f, at(x, y), alpha = a); eye(.8f, .5f, .025f)
            for ((k, s) in listOf(.2f to .25f, .12f to .6f, .3f to .5f).withIndex()) drawCircle(Color.White, u * .012f * (1f + .5f * sin(t * 6.28f + k)), at(s.first, s.second), alpha = a) }
        28 -> { eye(.8f, .18f, .025f); for (k in 0..3) drawPath(Path().apply { val b = at(.25f + k * .1f, .55f - k * .015f); moveTo(b.x, b.y); val tp = at(.3f + k * .1f, .43f - k * .02f); lineTo(tp.x, tp.y); val c = at(.35f + k * .1f, .52f - k * .015f); lineTo(c.x, c.y); close() }, Color(0xFF4FAE44), alpha = a) }
        else -> { eye(.72f, .4f, .03f); drawOval(Color(0xFF8396B0), at(.5f, .3f), Size(u * .2f, u * .28f), alpha = a)
            for (k in 0..2) drawCircle(Color(0xFF8FD3FF), u * .015f, at(.85f + k * .02f, .9f - k * .06f - t * .1f), alpha = a) }
    }
}

/** Drawn logo: numbered dots half joined into a star. */
@Composable
fun LogoDots(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_000), RepeatMode.Restart), label = "k")
    Canvas(modifier) {
        val s = size.minDimension
        val dots = Pictures.all[6].dots.map { Offset(it.x * s, it.y * s) }
        val n = (dots.size * k).toInt()
        for (i in 1..minOf(n, dots.size - 1)) drawLine(LineCols[i % LineCols.size], dots[i - 1], dots[i], s * .05f, StrokeCap.Round)
        for ((i, o) in dots.withIndex()) { drawCircle(if (i < n) LineCols[i % LineCols.size] else Color.White, s * .045f, o); drawCircle(Ink, s * .045f, o, style = Stroke(s * .012f)) }
    }
}
