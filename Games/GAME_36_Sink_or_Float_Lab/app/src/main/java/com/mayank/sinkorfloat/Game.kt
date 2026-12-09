package com.mayank.sinkorfloat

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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.rotate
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
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
const val SURFACE = .24f
const val BOTTOM = .84f

/** Height (fraction of the tank) of a dropped thing at time [t] 0..1 of its drop. */
fun dropY(floats: Boolean, t: Float): Float {
    val hit = .3f
    if (t < hit) { val k = t / hit; return -.12f + (SURFACE - .02f + .12f) * k * k }
    val k = (t - hit) / (1 - hit)
    return if (floats) SURFACE - .02f + .12f * exp(-4f * k) * sin(k * PI.toFloat() * 3f)
    else SURFACE - .02f + (BOTTOM - SURFACE - .02f) * (1 - (1 - k) * (1 - k))
}

private fun DrawScope.tank(t: Float, splash: Float, splashX: Float) {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x22FFFFFF))), cornerRadius = CornerRadius(w * .06f))
    val sy = h * SURFACE
    val water = Path().apply {
        moveTo(0f, sy)
        var x = 0f
        while (x <= w) { val bump = if (splash > 0f) exp(-((x / w - splashX) * 9f).let { it * it }) * sin(splash * 18f) * h * .02f * (1 - splash) else 0f
            lineTo(x, sy + sin(x / w * 12f + t * 2f) * h * .006f + bump); x += w / 40 }
        lineTo(w, h); lineTo(0f, h); close()
    }
    drawPath(water, Brush.verticalGradient(listOf(Color(0xCC4FC3F7), Color(0xDD0277BD)), sy, h))
    drawRect(Brush.verticalGradient(listOf(Color(0xFFF2D7A0), Color(0xFFD9B26C)), h * .9f, h), Offset(0f, h * .9f), Size(w, h * .1f))
    for (k in 0 until 3) { val x = w * (.12f + k * .38f); val sway = sin(t * 1.3f + k) * w * .02f
        drawLine(Color(0xFF2E7D32), Offset(x, h * .92f), Offset(x + sway, h * .72f), w * .018f, StrokeCap.Round)
        drawLine(Color(0xFF43A047), Offset(x + w * .03f, h * .92f), Offset(x + w * .03f - sway, h * .78f), w * .014f, StrokeCap.Round) }
    for (k in 0 until 7) { val y = h * (.9f - ((t * .1f + k / 7f) % 1f) * (.9f - SURFACE)); drawCircle(Color.White.copy(alpha = .45f), w * .01f, Offset(w * (.08f + k * .13f) + sin(t + k) * 5f, y), style = Stroke(2f)) }
    // splash ring and drops
    if (splash in .01f..1f) {
        val cx = w * splashX
        drawOval(Color.White.copy(alpha = 1 - splash), Offset(cx - w * .15f * splash - 10f, sy - h * .015f), Size(w * .3f * splash + 20f, h * .03f), style = Stroke(3f))
        for (k in -2..2) { val dx = k * w * .04f * splash; val dy = -h * .12f * sin(splash * PI.toFloat()) * (1 - kotlin.math.abs(k) * .2f)
            drawCircle(Color(0xFFB3E5FC).copy(alpha = 1 - splash), w * .012f, Offset(cx + dx, sy + dy)) }
    }
    // glass
    drawRoundRect(Color.White.copy(alpha = .8f), cornerRadius = CornerRadius(w * .06f), style = Stroke(w * .025f))
    drawLine(Color.White.copy(alpha = .5f), Offset(w * .06f, h * .1f), Offset(w * .06f, h * .6f), w * .015f, StrokeCap.Round)
}

@Composable
fun LabGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private class Falling(val thing: Thing, val x: Float)

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val lab = remember { Lab(Levels.level(n, today)) }
    val lv = lab.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var falling by remember { mutableStateOf<List<Falling>>(emptyList()) }
    var reveal by remember { mutableStateOf<Pair<Boolean, List<Thing>>?>(null) }   // was the guess right, things shown
    var panel by remember { mutableStateOf(false) }
    val fall = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_100), RepeatMode.Reverse), label = "bob")
    BackHandler(onBack = onLevels)

    fun ask() {
        when (val r = lab.current) {
            is Round.Predict -> speaker.say("Will the ${r.thing.title} sink or float?")
            is Round.Pick -> speaker.say("Which one ${if (r.sinks) "sinks" else "floats"}? The ${r.a.title} or the ${r.b.title}?")
            null -> {}
        }
    }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun drop(ok: Boolean, things: List<Thing>) {
        falling = things.mapIndexed { i, th -> Falling(th, if (things.size == 1) .5f else .3f + i * .4f) }
        kit.sound.play("drop")
        scope.launch {
            fall.snapTo(0f)
            launch { delay(480); kit.sound.play("splash") }
            fall.animateTo(1f, tween(1_700, easing = LinearEasing))
            reveal = ok to things; falling = emptyList(); tick++
            if (ok) { kit.sound.play("star"); kit.sound.play("complete") } else kit.sound.play("error")
            val why = things.joinToString(" ") { it.why }
            speaker.say((if (ok) "You were right! " else "Good guess! ") + why)
            delay(3_200)
            reveal = null
            if (lab.done) {
                if (n == Levels.DAILY) { if (lab.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", lab.stars) } else kit.prefs.setStars(n, lab.stars)
                kit.sound.play("win"); kit.sound.buzz(40); speaker.say("Experiment complete!"); delay(1_200); panel = true
            } else ask()
            tick++
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE0F7FA), Color(0xFF80DEEA))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "lab_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily experiment" else "Experiment $n", style = Kid.copy(color = Ink, fontSize = 21.sp))
                    Row(Modifier.testTag("round_${lab.round}")) {
                        for (k in 0 until Levels.ROUNDS) Box(Modifier.padding(end = 5.dp, top = 4.dp).size(12.dp).clip(CircleShape).background(if (k < lab.round) Color(0xFF00897B) else Color(0x33000000)))
                    }
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            // question / reveal card
            @Suppress("UNUSED_EXPRESSION") tick
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 86.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color.White).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                val rv = reveal; val cur = lab.current
                when {
                    rv != null -> {
                        Text(if (rv.first) "✔ You were right!" else "Good guess! Now you know:", style = Kid.copy(fontSize = 18.sp, color = if (rv.first) Color(0xFF1F9C5E) else Color(0xFFE07B00)),
                            modifier = Modifier.testTag(if (rv.first) "right" else "wrong"))
                        for (th in rv.second) Text("${th.emoji} ${th.why}", style = Kid.copy(fontSize = 14.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag("why_${th.name}_${if (th.floats) "FLOATS" else "SINKS"}"))
                    }
                    falling.isNotEmpty() -> Text("Watch…", style = Kid.copy(fontSize = 22.sp, color = Ink), modifier = Modifier.testTag("watch"))
                    cur is Round.Predict -> Text("Will the ${cur.thing.title} sink or float?", style = Kid.copy(fontSize = 20.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag("q_${lab.round}"))
                    cur is Round.Pick -> Text("Which one ${if (cur.sinks) "SINKS" else "FLOATS"}?", style = Kid.copy(fontSize = 22.sp, color = Ink), modifier = Modifier.testTag("q_${lab.round}"))
                    else -> Text("All done!", style = Kid.copy(fontSize = 20.sp, color = Ink))
                }
            }
            // the tank
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 26.dp, vertical = 12.dp)) {
                val tw = maxWidth; val th = maxHeight
                @Suppress("UNUSED_EXPRESSION") tick
                val splash = ((fall.value - .3f) / .4f).coerceIn(0f, 1f)
                Canvas(Modifier.fillMaxSize().testTag("tank")) { tank(t, if (falling.isEmpty()) 0f else splash, falling.firstOrNull()?.x ?: .5f) }
                // things already tested
                val floaters = lab.tank.filter { it.floats && falling.none { f -> f.thing == it } }
                val sinkers = lab.tank.filter { !it.floats && falling.none { f -> f.thing == it } }
                for ((i, thg) in floaters.withIndex()) {
                    val x = tw * (.1f + (i % 5) * .19f); val y = th * SURFACE - 26.dp + (sin(t * 2f + i) * 3).dp
                    Text(thg.emoji, fontSize = 34.sp, modifier = Modifier.offset(x, y).rotate(sin(t * 1.5f + i) * 8f).testTag("in_${thg.name}"))
                }
                for ((i, thg) in sinkers.withIndex()) {
                    val x = tw * (.1f + (i % 5) * .19f); val y = th * BOTTOM - 22.dp
                    Text(thg.emoji, fontSize = 30.sp, modifier = Modifier.offset(x, y).testTag("in_${thg.name}"))
                }
                for (f in falling) {
                    val y = th * dropY(f.thing.floats, fall.value) - 26.dp
                    Text(f.thing.emoji, fontSize = 44.sp, modifier = Modifier.offset(tw * f.x - 28.dp, y).rotate(fall.value * 40f))
                }
                // the thing waiting above the tank
                val cur = lab.current
                if (falling.isEmpty() && reveal == null && cur is Round.Predict)
                    Text(cur.thing.emoji, fontSize = 56.sp, modifier = Modifier.align(Alignment.TopCenter).offset(y = (-6 + bob * 4).dp).testTag("thing_${cur.thing.name}"))
            }
            // answer buttons
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).heightIn(min = 92.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                val cur = lab.current
                val ready = falling.isEmpty() && reveal == null
                if (ready && cur is Round.Predict) {
                    Choice("Float", Color(0xFF29B6F6), true, Modifier.weight(1f).testTag("float")) { val ok = lab.guess(true) ?: return@Choice; kit.sound.play("click"); drop(ok, listOf(cur.thing)) }
                    Choice("Sink", Color(0xFF5C6BC0), false, Modifier.weight(1f).testTag("sink")) { val ok = lab.guess(false) ?: return@Choice; kit.sound.play("click"); drop(ok, listOf(cur.thing)) }
                } else if (ready && cur is Round.Pick) {
                    for (thg in listOf(cur.a, cur.b)) Column(Modifier.weight(1f).shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color.White)
                        .clickable { val ok = lab.pick(thg) ?: return@clickable; kit.sound.play("click"); drop(ok, listOf(cur.a, cur.b)) }.padding(8.dp).testTag("pick_${thg.name}"),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(thg.emoji, fontSize = 44.sp, modifier = Modifier.offset(y = (bob * 3).dp)); Text(thg.title, style = Kid.copy(fontSize = 16.sp, color = Ink))
                    }
                }
            }
        }
        if (lab.done && reveal == null && falling.isEmpty()) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good testing!", "Great scientist!", "Super scientist!")[lab.stars - 1])
        Stars(lab.stars)
        Text(lab.tank.joinToString(" ") { it.emoji }, fontSize = 26.sp)
        Text("${lab.right} of ${lv.rounds.size} guesses right", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next experiment", p.secondary, Modifier.fillMaxWidth(), emoji = "🧪", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Experiments", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** A big answer button with a little drawing of floating (box on the waves) or sinking (box falling to the bottom). */
@Composable
private fun Choice(label: String, color: Color, up: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(modifier.height(84.dp).shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(color.copy(alpha = .85f), color)))
        .border(3.dp, Color.White, RoundedCornerShape(24.dp)).clickable(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(54.dp)) {
            val w = size.width; val h = size.height
            drawRoundRect(Color(0x55FFFFFF), cornerRadius = CornerRadius(10f))
            drawRect(Color(0xAA0277BD), Offset(0f, h * .35f), Size(w, h * .65f))
            val by = if (up) h * .18f else h * .68f
            drawRoundRect(Color(0xFFFFB74D), Offset(w * .3f, by), Size(w * .4f, h * .28f), CornerRadius(6f))
            val ay = if (up) h * .1f else h * .95f
            drawLine(Color.White, Offset(w * .82f, h * .5f), Offset(w * .82f, ay), 4f, StrokeCap.Round)
            drawLine(Color.White, Offset(w * .82f, ay), Offset(w * .72f, ay + (if (up) 1 else -1) * h * .1f), 4f, StrokeCap.Round)
            drawLine(Color.White, Offset(w * .82f, ay), Offset(w * .92f, ay + (if (up) 1 else -1) * h * .1f), 4f, StrokeCap.Round)
        }
        Spacer(Modifier.width(8.dp))
        Text(label, style = Kid.copy(fontSize = 26.sp, color = Color.White))
    }
}

/** Drawn logo: a little tank with an apple bobbing and a key resting on the sand. */
@Composable
fun LogoLab(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 60f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "t")
    Box(modifier.size(150.dp, 130.dp)) {
        Canvas(Modifier.fillMaxSize()) { tank(t, 0f, .5f) }
        Text("🍎", fontSize = 34.sp, modifier = Modifier.offset(30.dp, (130 * SURFACE - 24 + sin(t * 2f) * 3).dp))
        Text("🔑", fontSize = 28.sp, modifier = Modifier.offset(90.dp, (130 * BOTTOM - 22).dp))
    }
}
