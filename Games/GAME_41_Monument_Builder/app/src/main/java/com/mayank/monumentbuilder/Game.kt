package com.mayank.monumentbuilder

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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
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
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** The monument's square box inside a canvas, standing on the ground line. */
fun siteBox(w: Float, h: Float): Rect { val s = minOf(w * .9f, h * .82f); return Rect(Offset((w - s) / 2, h * .9f - s), Size(s, s)) }

fun Part.path(box: Rect): Path = Path().apply {
    poly.forEachIndexed { i, p -> val x = box.left + p.x * box.width; val y = box.top + p.y * box.height; if (i == 0) moveTo(x, y) else lineTo(x, y) }
    close()
}

/** One built part, with a little texture so it looks like stone, iron or marble. */
fun DrawScope.part(m: Monument, i: Int, box: Rect, dy: Float = 0f, alpha: Float = 1f) {
    val pt = m.parts[i]; val c = Color(pt.color)
    translate(0f, dy) {
        val path = pt.path(box)
        val top = box.top + pt.minY * box.height; val bot = box.top + pt.maxY * box.height
        drawPath(path, Brush.verticalGradient(listOf(lerp(c, Color.White, .25f), c, lerp(c, Color.Black, .15f)), top, bot), alpha = alpha)
        clipPath(path) {
            val l = box.left + pt.minX * box.width; val r = box.left + pt.maxX * box.width
            val line = lerp(c, Color.Black, .25f).copy(alpha = .5f * alpha)
            when (m) {
                Monument.PYRAMID, Monument.GREAT_WALL, Monument.GATEWAY -> { var y = top + box.height * .03f; var row = 0
                    while (y < bot) { drawLine(line, Offset(l, y), Offset(r, y), 2f); var x = l + (if (row % 2 == 0) 0f else box.width * .03f); while (x < r) { drawLine(line, Offset(x, y), Offset(x, y + box.height * .03f), 2f); x += box.width * .06f }; y += box.height * .03f; row++ } }
                Monument.EIFFEL -> { var x = l - (bot - top); while (x < r) { drawLine(line, Offset(x, bot), Offset(x + (bot - top), top), 2.5f); drawLine(line, Offset(x, top), Offset(x + (bot - top), bot), 2.5f); x += box.width * .05f } }
                Monument.PISA -> { var x = l + box.width * .02f; while (x < r) { drawRoundRect(line, Offset(x, top + (bot - top) * .25f), Size(box.width * .025f, (bot - top) * .6f), androidx.compose.ui.geometry.CornerRadius(box.width * .012f)); x += box.width * .055f } }
                Monument.OPERA -> if (i > 0) for (k in 1..4) drawLine(line, Offset(l + (r - l) * k / 5f, bot), Offset(box.left + pt.poly.minBy { it.y }.x * box.width, top), 2f)
                else -> {}
            }
            if (m == Monument.BIG_BEN && i == 1) {
                val cc = Offset((l + r) / 2, (top + bot) / 2); val rr = (bot - top) * .38f
                drawCircle(Color(0xFFFFF8E1), rr, cc); drawCircle(Color(0xFF3E2723), rr, cc, style = Stroke(3f))
                drawLine(Color(0xFF3E2723), cc, cc + Offset(0f, -rr * .75f), 3f, StrokeCap.Round); drawLine(Color(0xFF3E2723), cc, cc + Offset(rr * .5f, 0f), 3f, StrokeCap.Round)
            }
            if (m == Monument.TAJ && i == 1) { val cx = (l + r) / 2
                drawPath(Path().apply { moveTo(cx - box.width * .07f, bot); lineTo(cx - box.width * .07f, top + (bot - top) * .45f); quadraticBezierTo(cx, top + (bot - top) * .1f, cx + box.width * .07f, top + (bot - top) * .45f); lineTo(cx + box.width * .07f, bot); close() }, Color(0xFFB0BEC5).copy(alpha = alpha)) }
        }
        drawPath(path, lerp(c, Color.Black, .35f).copy(alpha = alpha), style = Stroke(2.5f))
    }
}

fun DrawScope.site(m: Monument, t: Float, dusk: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(lerp(Color(0xFF81D4FA), Color(0xFFFF8A65), dusk), lerp(Color(0xFFE1F5FE), Color(0xFFFFE0B2), dusk))))
    val sun = Offset(w * .85f, h * (.15f + .1f * dusk)); drawCircle(Color(0x55FFF176), w * .1f, sun); drawCircle(Color(0xFFFFEE58), w * .06f, sun)
    for (k in 0 until 2) { val cx = (w * (.2f + k * .45f) + t * 8f) % (w * 1.2f) - w * .1f; val cy = h * (.1f + k * .07f)
        for ((dx, rr) in listOf(0f to .05f, .06f to .065f, .12f to .045f)) drawCircle(Color.White.copy(alpha = .85f), w * rr, Offset(cx + w * dx, cy)) }
    val ground = when (m) { Monument.PYRAMID -> Color(0xFFEBC77F); Monument.OPERA, Monument.GATEWAY -> Color(0xFF4FC3F7); else -> Color(0xFF8BC34A) }
    drawRect(Brush.verticalGradient(listOf(ground, lerp(ground, Color.Black, .2f)), h * .9f, h), Offset(0f, h * .9f), Size(w, h * .1f))
    if (m == Monument.OPERA || m == Monument.GATEWAY) for (k in 0 until 8) { val x = (k * w / 7 + t * 20) % w; drawLine(Color.White.copy(alpha = .5f), Offset(x, h * .94f), Offset(x + w * .05f, h * .94f), 3f, StrokeCap.Round) }
}

@Composable
fun MonumentGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val b = remember { Build(Levels.level(n, today)) }
    val lv = b.level; val m = b.m
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }      // the note is red until the next right piece
    var dropping by remember { mutableStateOf(-1) }
    var quiz by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val drop = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val dusk = remember { Animatable(0f) }
    val flagUp = remember { Animatable(0f) }
    val choices = remember { b.choices(n * 7L + today) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) { delay(500); speaker.say("Let's build the ${m.title}! Start from the bottom. Tap a piece, then tap where it goes.") }

    fun finish() {
        if (n == Levels.DAILY) { if (b.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", b.stars) } else kit.prefs.setStars(n, b.stars)
        scope.launch { kit.sound.play("win"); delay(600); panel = true }
    }

    fun put(slot: Int) {
        val pc = picked ?: run { kit.sound.play("tap"); note = "First tap a piece at the bottom."; tick++; return }
        when (b.put(pc, slot)) {
            Put.RIGHT, Put.DONE -> {
                bad = false     // the red note stays until the child gets one right
                picked = null; note = null; dropping = slot
                scope.launch {
                    drop.snapTo(-1f); drop.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                    kit.sound.play("thud"); kit.sound.buzz(20); dropping = -1; tick++
                    if (b.built) {
                        kit.sound.play("complete"); speaker.say("You built the ${m.title}! It is in ${m.country}. ${m.fact}")
                        launch { dusk.animateTo(1f, tween(1_500)) }; flagUp.animateTo(1f, tween(1_200))
                        delay(4_500)
                        if (lv.quiz) { quiz = true; speaker.say("Which country is the ${m.title} in?") } else finish()
                    }
                }
                speaker.say("The ${m.parts[slot].title}!")
            }
            Put.NEEDS_SUPPORT -> { bad = true; note = "The ${m.parts[pc].title} needs something under it first!"; kit.sound.play("error"); kit.sound.buzz(30); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            Put.WRONG_SPOT -> { bad = true; note = "That is not where the ${m.parts[pc].title} goes."; kit.sound.play("error"); kit.sound.buzz(30); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            Put.DECOY -> { picked = null; bad = true; note = "Oops! That piece is not from the ${m.title}. It goes away."; kit.sound.play("error"); speaker.say(note!!)
                }
            Put.IGNORED -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFCC80))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "build_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(m.title, style = Kid.copy(color = Ink, fontSize = 20.sp), maxLines = 1)
                    Text("Pieces built: ${b.placed.size} of ${m.parts.size}", style = Kid.copy(color = Color(0xFFBF360C), fontSize = 14.sp), modifier = Modifier.testTag("placed_${b.placed.size}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); speaker.say(if (b.built) "${m.title}, ${m.country}. ${m.fact}" else "Build the ${m.title} from the bottom up.") }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 58.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(10.dp), contentAlignment = Alignment.Center) {
                val text = when { b.built -> "${m.flag} ${m.title}, ${m.country}. ${m.fact}"; note != null -> note!!; picked != null -> "Now tap where it goes."; else -> "Tap a piece below. Build from the ground up!" }
                Text(text, style = Kid.copy(fontSize = 15.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag(if (b.built) "built" else if (bad) "wrong" else "note"))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp).offset(x = shake.value.dp).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))) {
                val dens = LocalDensity.current.density
                val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
                val box = siteBox(w, h)
                @Suppress("UNUSED_EXPRESSION") tick
                Canvas(Modifier.fillMaxSize().testTag("site")) {
                    site(m, t, dusk.value)
                    for (i in m.parts.indices) if (i !in b.placed) {
                        val path = m.parts[i].path(box)
                        val ready = b.canPlace(i)
                        drawPath(path, Color.White.copy(alpha = if (picked != null && ready) .18f + .15f * pulse else .1f))
                        drawPath(path, Color.White.copy(alpha = .75f), style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))))
                    }
                    for (i in m.parts.indices) if (i in b.placed) part(m, i, box, if (i == dropping) drop.value * box.height * .35f else 0f, if (i == dropping) (1 + drop.value).coerceIn(.3f, 1f) else 1f)
                    if (flagUp.value > 0f) {
                        val pole = Offset(box.right - box.width * .02f, box.bottom)
                        drawLine(Color(0xFF5D4037), pole, pole - Offset(0f, box.height * .45f), 4f)
                    }
                    // sparkles when finished
                    if (dusk.value > .5f) for (k in 0 until 16) { val a = k * 0.39f + t; val r = box.width * (.35f + .1f * sin(t * 3 + k))
                        drawCircle(Color(0xFFFFF59D).copy(alpha = (dusk.value - .5f) * 2 * (.5f + .5f * sin(t * 5 + k))), 4f, box.center + Offset(kotlin.math.cos(a), sin(a)) * r) }
                }
                if (lv.numbers) for (i in m.parts.indices) if (i !in b.placed && b.canPlace(i)) {
                    val pt = m.parts[i]
                    Text("${b.placed.size + 1}", style = Kid.copy(fontSize = 16.sp, color = Color.White), modifier = Modifier.offset(((box.left + pt.cx * box.width) / dens - 8).dp, ((box.top + pt.cy * box.height) / dens - 12).dp)
                        .clip(RoundedCornerShape(10.dp)).background(Color(0xAAE65100)).padding(horizontal = 6.dp))
                }
                if (flagUp.value > 0f) Text(m.flag, fontSize = 34.sp, modifier = Modifier.offset(((box.right - box.width * .02f) / dens + 2).dp, ((box.bottom - box.height * .45f * flagUp.value) / dens).dp).testTag("flag"))
                // tap targets over each empty slot: big ones first so small ones sit on top
                if (!b.built) for (i in m.parts.indices.sortedByDescending { (m.parts[it].maxX - m.parts[it].minX) * (m.parts[it].maxY - m.parts[it].minY) }) if (i !in b.placed) {
                    val pt = m.parts[i]
                    val l = box.left + pt.minX * box.width; val tp = box.top + pt.minY * box.height
                    Box(Modifier.offset((l / dens).dp, (tp / dens).dp).size(((pt.maxX - pt.minX) * box.width / dens).dp, ((pt.maxY - pt.minY) * box.height / dens).dp.coerceAtLeast(24.dp))
                        .clickable { put(i) }.testTag("slot_$i"))
                }
            }
            // tray of pieces or the quiz
            @Suppress("UNUSED_EXPRESSION") tick
            if (quiz && !b.quizDone) Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Which country is the ${m.title} in?", style = Kid.copy(fontSize = 17.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag("quiz"))
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in choices) Column(Modifier.weight(1f).shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(Color.White)
                        .clickable {
                            if (b.answer(c)) { kit.sound.play("star"); speaker.say("Yes! ${m.country}."); tick++; finish() }
                            else { kit.sound.play("error"); kit.sound.buzz(20); speaker.say("Not that one. Try again!"); tick++ }
                        }.padding(6.dp).testTag("country_${c.replace(' ', '_')}"), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(flags.getValue(c), fontSize = 30.sp); Text(c, style = Kid.copy(fontSize = 13.sp, color = Ink), textAlign = TextAlign.Center, maxLines = 2)
                    }
                }
            } else Row(Modifier.fillMaxWidth().padding(10.dp).heightIn(min = 84.dp).clip(RoundedCornerShape(18.dp)).background(Color(0x55FFFFFF)).horizontalScroll(rememberScrollState()).padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                for (pc in b.tray) key(pc) {
                    val sel = picked == pc
                    val pt = if (pc == Levels.DECOY) lv.decoy!! else m.parts[pc]
                    val pm = if (pc == Levels.DECOY) Monument.entries.first { it.parts.contains(pt) } else m
                    Box(Modifier.size(74.dp).offset(y = if (sel) (-6 - 2 * pulse).dp else 0.dp).shadow(if (sel) 10.dp else 3.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF5D4037)).border(if (sel) 3.dp else 0.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                        .clickable { kit.sound.play("tap"); picked = if (sel) null else pc; note = null; tick++; if (!sel) speaker.say("The ${pt.title}.") }
                        .testTag(if (pc == Levels.DECOY) "piece_DECOY" else "piece_$pc")) {
                        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                            val pw = pt.maxX - pt.minX; val ph = pt.maxY - pt.minY; val s = minOf(size.width / pw, size.height / ph)
                            val bx = Rect(Offset((size.width - pw * s) / 2 - pt.minX * s, (size.height - ph * s) / 2 - pt.minY * s), Size(s, s))
                            part(pm, pm.parts.indexOf(pt), bx)
                        }
                    }
                }
            }
        }
        if (b.built && dusk.value > .8f) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good building!", "Great builder!", "Master builder!")[b.stars - 1])
        Stars(b.stars)
        Canvas(Modifier.size(150.dp)) { val bx = Rect(Offset.Zero, size); for (i in m.parts.indices) part(m, i, bx) }
        Text("${m.flag} ${m.country}" + if (b.mistakes > 0) " · ${b.mistakes} oops" else " · no oops!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next monument", p.secondary, Modifier.fillMaxWidth(), emoji = "🏗️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Monuments", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a little skyline of three finished monuments. */
@Composable
fun LogoMonuments(modifier: Modifier) {
    Canvas(modifier.size(200.dp, 120.dp)) {
        val s = size.height
        for ((k, m) in listOf(Monument.PYRAMID, Monument.EIFFEL, Monument.TAJ).withIndex()) {
            val bx = Rect(Offset(size.width * (.02f + k * .33f), 0f), Size(s * .95f, s))
            for (i in m.parts.indices) part(m, i, bx)
        }
    }
}
