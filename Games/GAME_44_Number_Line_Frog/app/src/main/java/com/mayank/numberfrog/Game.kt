package com.mayank.numberfrog

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
private const val PAD_DP = 52f

/** A cheerful green frog, centred in the draw area; [tongue] 0..1 sticks its tongue out to the right. */
fun DrawScope.frog(blink: Boolean, tongue: Float, crouch: Float) {
    val w = size.width; val h = size.height; val c = Offset(w / 2, h * .62f)
    val s = w * .42f
    drawOval(Color(0x33000000), Offset(c.x - s, h * .9f), Size(s * 2, h * .08f))
    // legs
    for (o in listOf(-1f, 1f)) drawOval(Color(0xFF2E7D32), Offset(c.x + o * s * .55f - s * .35f, c.y + s * .25f - crouch * s * .1f), Size(s * .7f, s * .4f))
    drawOval(Brush.verticalGradient(listOf(Color(0xFF7CB342), Color(0xFF388E3C)), c.y - s * .6f, c.y + s * .6f), Offset(c.x - s * .85f, c.y - s * .55f + crouch * s * .15f), Size(s * 1.7f, s * 1.15f - crouch * s * .15f))
    drawOval(Color(0xFFC5E1A5), Offset(c.x - s * .5f, c.y - s * .05f), Size(s, s * .5f))
    for (o in listOf(-1f, 1f)) {
        val e = Offset(c.x + o * s * .42f, c.y - s * .55f)
        drawCircle(Color(0xFF558B2F), s * .3f, e); drawCircle(Color.White, s * .22f, e)
        if (blink) drawLine(Ink, e - Offset(s * .15f, 0f), e + Offset(s * .15f, 0f), s * .06f, StrokeCap.Round)
        else { drawCircle(Ink, s * .11f, e + Offset(s * .03f, s * .02f)); drawCircle(Color.White, s * .04f, e + Offset(-s * .02f, -s * .04f)) }
    }
    drawArc(Color(0xFF1B5E20), 20f, 140f, false, Offset(c.x - s * .45f, c.y - s * .5f), Size(s * .9f, s * .55f), style = Stroke(s * .06f, cap = StrokeCap.Round))
    for (o in listOf(-1f, 1f)) drawCircle(Color(0x66FF8A80), s * .1f, Offset(c.x + o * s * .55f, c.y - s * .12f))
    if (tongue > 0f) drawLine(Color(0xFFF06292), Offset(c.x, c.y - s * .25f), Offset(c.x + tongue * s * 2.2f, c.y - s * .6f), s * .1f, StrokeCap.Round)
}

@Composable
fun FrogGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val pond = remember { Pond(Levels.level(n, today)) }
    val lv = pond.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    val tm = rememberTextMeasurer()
    var tick by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }      // red note until the child does something new (note cleared)
    var busy by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val trail = remember { mutableStateListOf<Pair<Int, Int>>() }
    val pos = remember { Animatable(pond.frog.toFloat()) }
    val air = remember { Animatable(0f) }
    val tongue = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val scroll = rememberScrollState()
    val dens = LocalDensity.current.density
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "b")
    BackHandler(onBack = onLevels)

    fun sign(x: Int) = if (x >= 0) "+$x" else "−${-x}"
    fun ask() {
        val r = pond.current ?: return
        speaker.say(if (r.mode == Mode.HOP) "The frog is on ${pond.frog}. The fly is on ${r.target}. Use the jumps to land on the fly!"
        else "The frog is on ${r.start}. It jumps ${if (r.jump >= 0) "forward ${r.jump}" else "back ${-r.jump}"}. Where will it land?")
    }
    LaunchedEffect(Unit) { delay(500); ask() }
    LaunchedEffect(tick) {
        val view = scroll.viewportSize; if (view > 0) scroll.animateScrollTo(((pos.value + .5f) * PAD_DP * dens - view / 2f).toInt().coerceIn(0, scroll.maxValue))
    }

    suspend fun leap(to: Int) {
        val from = pos.value
        kit.sound.play("boing")
        scope.launch { air.snapTo(0f); air.animateTo(1f, tween(520, easing = LinearEasing)); air.snapTo(0f) }
        pos.animateTo(to.toFloat(), tween(520, easing = FastOutSlowInEasing))
        kit.sound.play("plop"); if (from != to.toFloat()) tick++
    }

    fun caught(nextStart: Int?) {
        scope.launch {
            busy = true
            tongue.animateTo(1f, tween(150)); kit.sound.play("gulp"); tongue.animateTo(0f, tween(200)); kit.sound.play("star")
            delay(900); trail.clear()
            if (pond.done) {
                if (n == Levels.DAILY) { if (pond.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", pond.stars) } else kit.prefs.setStars(n, pond.stars)
                kit.sound.play("complete"); speaker.say("Yum! The frog is full."); delay(1_600); kit.sound.play("win"); panel = true
            } else { if (nextStart != null) pos.snapTo(nextStart.toFloat()); tick++; ask() }
            busy = false; tick++
        }
    }

    fun jump(card: Int) {
        if (busy) return
        val from = pond.frog
        when (pond.jump(card)) {
            Hop.MOVED -> { busy = true; note = null; bad = false; trail += from to pond.frog; scope.launch { leap(pond.frog); busy = false; tick++ } }
            Hop.CAUGHT -> { busy = true; note = null; bad = false; val target = from + card; trail += from to target
                scope.launch { leap(target); speaker.say("Gulp! ${sign(card)} lands on $target."); caught(pond.current?.start) } }
            Hop.OFF_LINE -> { bad = true; note = "Oops! ${sign(card)} would jump off the line."; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            else -> {}
        }
        tick++
    }

    fun guess(pad: Int) {
        if (busy) return
        val r = pond.current ?: return
        if (r.mode != Mode.GUESS) return
        when (pond.guess(pad)) {
            Hop.RIGHT -> { busy = true; note = null; bad = false; trail += r.start to r.target
                scope.launch { leap(r.target); speaker.say("Yes! ${r.start} ${if (r.jump >= 0) "plus ${r.jump}" else "take away ${-r.jump}"} is ${r.target}."); caught(pond.current?.start) } }
            Hop.WRONG -> { bad = true; note = "Not $pad. Count the jumps from ${r.start}."; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            else -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFB2EBF2), Color(0xFF4DB6AC))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "frog_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily pond" else "Pond $n", style = Kid.copy(color = Ink, fontSize = 21.sp))
                    Row(Modifier.testTag("round_${pond.round}")) { for (k in 0 until Levels.ROUNDS) Text(if (k < pond.round) "✔" else "○", style = Kid.copy(fontSize = 14.sp, color = Color(0xFF00695C)), modifier = Modifier.padding(end = 4.dp)) }
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            val r = pond.current
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 64.dp).offset(x = shake.value.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(10.dp), contentAlignment = Alignment.Center) {
                val text = when {
                    note != null -> note!!
                    r == null -> "The frog is full!"
                    r.mode == Mode.HOP -> "Frog is on ${pond.frog}. Catch the fly on ${r.target}!"
                    else -> "${r.start} ${if (r.jump >= 0) "+ ${r.jump}" else "− ${-r.jump}"} = ?   Tap where the frog lands."
                }
                Text(text, style = Kid.copy(fontSize = 18.sp, color = if (bad) Color(0xFFD32F2F) else Ink), textAlign = TextAlign.Center,
                    modifier = Modifier.testTag(if (bad) "wrong" else "note"))
                Box(Modifier.testTag(if (r?.mode == Mode.GUESS) "guess_${pond.round}" else "hop_${pond.round}"))      // which round, while a hint shows too
            }
            if (!busy) Box(Modifier.testTag("ready"))
            // the pond with the number line
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(vertical = 10.dp)) {
                val lineW = ((lv.max + 1) * PAD_DP).dp
                val h = maxHeight
                Box(Modifier.fillMaxHeight().horizontalScroll(scroll).testTag("pond")) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    Canvas(Modifier.width(lineW + 16.dp).fillMaxHeight()) {
                        val u = PAD_DP * density; val y = size.height * .62f
                        // water ripples
                        for (k in 0 until 12) { val x = (k * 97 % 100) / 100f * size.width; val yy = size.height * (.2f + (k * 31 % 70) / 100f)
                            drawOval(Color.White.copy(alpha = .15f), Offset(x + sin(t + k) * 8f, yy), Size(u * .8f, u * .15f), style = Stroke(2f)) }
                        // jump arcs already made this round
                        for ((a, b) in trail) {
                            val ax = (a + .5f) * u; val bx = (b + .5f) * u; val hgt = kotlin.math.abs(bx - ax) * .35f + u * .3f
                            val path = Path().apply { moveTo(ax, y - u * .3f); quadraticBezierTo((ax + bx) / 2, y - u * .3f - hgt * 2, bx, y - u * .3f) }
                            drawPath(path, Color(0xFFFFF59D), style = Stroke(4f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))))
                            val res = tm.measure(sign(b - a), TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White))
                            drawText(res, topLeft = Offset((ax + bx) / 2 - res.size.width / 2f, y - u * .3f - hgt - res.size.height))
                        }
                        for (i in 0..lv.max) {
                            val cx = (i + .5f) * u
                            drawOval(Color(0xFF2E7D32), Offset(cx - u * .45f, y - u * .2f), Size(u * .9f, u * .5f))
                            drawOval(Brush.verticalGradient(listOf(Color(0xFF9CCC65), Color(0xFF558B2F)), y - u * .25f, y + u * .25f), Offset(cx - u * .42f, y - u * .24f), Size(u * .84f, u * .44f))
                            drawLine(Color(0xFF33691E), Offset(cx, y), Offset(cx + u * .3f, y - u * .12f), 3f)
                            val res = tm.measure("$i", TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (i % 5 == 0) Color(0xFF004D40) else Ink))
                            drawText(res, topLeft = Offset(cx - res.size.width / 2f, y + u * .32f))
                        }
                    }
                    // pads to tap in guess rounds
                    if (r?.mode == Mode.GUESS && !busy) for (i in 0..lv.max) Box(Modifier.offset((i * PAD_DP).dp, h * .45f).size(PAD_DP.dp, h * .4f).clickable { guess(i) }.testTag("pad_$i"))
                    // the fly
                    if (r != null && !busy || (r != null && tongue.value > 0f)) {
                        val fx = (r.target + .5f) * PAD_DP
                        if (r.mode == Mode.HOP) Text("🐞", fontSize = 26.sp, modifier = Modifier.offset((fx - 14 + sin(t * 4) * 6).dp, h * .62f - 62.dp + (bob * 5).dp).testTag("fly_${r.target}"))
                    }
                    // the frog
                    val fx = (pos.value + .5f) * PAD_DP
                    val lift = sin(air.value * Math.PI).toFloat()
                    Canvas(Modifier.offset((fx - 30).dp, h * .62f - 56.dp - (lift * 70).dp).size(60.dp, 60.dp).testTag("frog_${pond.frog}")) {
                        frog(blink = (t * 10).toInt() % 37 == 0, tongue = tongue.value, crouch = if (air.value > 0f) 0f else (.5f + .5f * bob) * .3f)
                    }
                }
            }
            // jump cards
            @Suppress("UNUSED_EXPRESSION") tick
            if (r?.mode == Mode.HOP) Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (c in r.cards) Box(Modifier.weight(1f).height(72.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(if (c > 0) listOf(Color(0xFF66BB6A), Color(0xFF2E7D32)) else listOf(Color(0xFFFFB74D), Color(0xFFEF6C00))))
                    .border(3.dp, Color.White, RoundedCornerShape(20.dp)).clickable { jump(c) }.testTag("card_$c"), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(sign(c), style = Kid.copy(fontSize = 28.sp, color = Color.White))
                        Text(if (c > 0) "forward" else "back", style = Kid.copy(fontSize = 11.sp, color = Color.White.copy(alpha = .9f)))
                    }
                }
            } else Spacer(Modifier.height(96.dp))
        }
        if (pond.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good hopping!", "Great jumper!", "Number line star!")[pond.stars - 1])
        Stars(pond.stars)
        Text("🐸 ${lv.rounds.size} bugs caught", style = Kid.copy(fontSize = 18.sp, color = Ink))
        Text(if (pond.mistakes == 0 && pond.extra == 0) "Perfect jumps!" else "${pond.mistakes} oops, ${pond.extra} extra jumps", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next pond", p.secondary, Modifier.fillMaxWidth(), emoji = "🐸", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Ponds", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: the frog mid-hop over a lily pad. */
@Composable
fun LogoFrog(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val hop by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "h")
    Box(modifier.size(150.dp, 130.dp)) {
        Canvas(Modifier.fillMaxSize()) { drawOval(Color(0xFF558B2F), Offset(size.width * .15f, size.height * .78f), Size(size.width * .7f, size.height * .18f)) }
        Canvas(Modifier.size(100.dp).offset(25.dp, (16 - hop * 14).dp)) { frog(false, 0f, (1 - hop) * .3f) }
    }
}
