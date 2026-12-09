package com.mayank.animaldoctor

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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** Where each spot is on the patient, as fractions of the square. */
val SpotAt = mapOf(
    Spot.HEAD to Offset(.5f, .14f), Spot.MOUTH to Offset(.5f, .38f), Spot.CHEST to Offset(.5f, .55f),
    Spot.BELLY to Offset(.5f, .74f), Spot.PAW to Offset(.2f, .6f), Spot.LEG to Offset(.7f, .9f),
)

@Composable
fun DoctorGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

/** What the patient looks like right now: how much of each problem is still showing (1 = all, 0 = cured). */
class Look(val left: Map<Problem, Float>, val plaster: Set<Spot>, val held: Tool?, val happy: Boolean)

fun Visit.look(): Look {
    val left = level.problems.associateWith { p ->
        when {
            cured(p) -> 0f
            problem != p -> 1f
            else -> { val i = steps.indexOfFirst { it.first == p }; val inP = at - i; val n = p.steps.size
                val st = step!!; 1f - (inP + scrubs.toFloat() / st.taps) / n }
        }
    }
    val plaster = steps.take(at).filter { it.second.tool == Tool.BANDAGE }.map { it.second.spot }.toSet()
    return Look(left, plaster, held, done)
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val visit = remember { Visit(Levels.level(n, today)) }
    val lv = visit.level
    val name = Levels.animals[lv.animal]
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var used by remember { mutableStateOf<Pair<Tool, Spot>?>(null) }
    val pop = remember { Animatable(0f) }
    val jump = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3_000, easing = LinearEasing)), label = "loop")
    val pulse by inf.animateFloat(.9f, 1.15f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(500); speaker.say("$name ${lv.problems[0].say}. Can you help?") }

    fun pick(tool: Tool) {
        when (visit.pick(tool)) {
            Pick.RIGHT -> { kit.sound.play("pop"); hint = false }
            Pick.WRONG -> { kit.sound.play("error"); kit.sound.buzz(25); speaker.say("Hmm, not the ${tool.word}.") }
            Pick.IGNORED -> {}
        }
        tick++
    }

    fun use(s: Spot) {
        val tool = visit.held
        val r = visit.use(s)
        tick++
        if (r == Apply.NO_TOOL) { kit.sound.play("tap", .8f); speaker.say("Pick a tool first."); return }
        if (r == Apply.WRONG_SPOT) { kit.sound.play("tap", .7f); return }
        if (r == Apply.IGNORED) return
        used = tool!! to s
        scope.launch { pop.snapTo(0f); pop.animateTo(1f, tween(450)) }
        when (r) {
            Apply.SCRUB -> kit.sound.play("click", 1f + visit.scrubs * .15f)
            Apply.STEP_DONE -> kit.sound.play("star")
            Apply.PROBLEM_DONE -> { kit.sound.play("complete"); scope.launch { jump.animateTo(1f, tween(200)); jump.animateTo(0f, tween(300)); speaker.say("All better! Now, $name ${visit.problem!!.say}.") } }
            Apply.ALL_DONE -> {
                if (n == Levels.DAILY) { if (visit.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", visit.stars) } else kit.prefs.setStars(n, visit.stars)
                scope.launch {
                    kit.sound.play("complete"); delay(300); kit.sound.play("win"); kit.sound.buzz(40); speaker.say("$name feels all better. Thank you, doctor!")
                    repeat(3) { jump.animateTo(1f, tween(220)); jump.animateTo(0f, tween(260)) }
                    delay(600); panel = true
                }
            }
            else -> {}
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "doc_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Dr. You & $name", style = Kid.copy(color = Color.White, fontSize = 20.sp))
                    Text(if (n == Levels.DAILY) "Daily patient" else "Level $n", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                RoundButton("💡", p.accent, size = 48.dp, enabled = !visit.done, tag = "hint") { hint = true; kit.sound.play("hint"); scope.launch { delay(2_500); hint = false } }
            }
            @Suppress("UNUSED_EXPRESSION") tick
            // the chart: one card per problem, ticked when cured
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).testTag("step_${visit.at}"), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                for (pr in lv.problems) {
                    val ok = visit.cured(pr)
                    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(if (ok) Color(0xFF2ECC71) else if (visit.problem == pr) Color.White else Color.White.copy(alpha = .55f))
                        .padding(horizontal = 10.dp, vertical = 6.dp).testTag(if (ok) "cured_${pr.name}" else "need_${pr.name}")) {
                        Text((if (ok) "✅ " else "") + pr.steps.joinToString("") { it.tool.emoji }, fontSize = 18.sp)
                    }
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                val side = minOf(maxWidth, maxHeight)
                @Suppress("UNUSED_EXPRESSION") tick
                Box(Modifier.size(side).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).testTag("patient")) {
                    val look = visit.look()
                    Canvas(Modifier.fillMaxSize()) {
                        room(t)
                        patient(lv.animal, look, t, jump.value)
                        val target = visit.step?.spot
                        if (target != null && (look.held != null && (lv.guided || hint))) {
                            val c = SpotAt[target]!!.let { Offset(it.x * size.width, it.y * size.height) }
                            drawCircle(Color(0xFFFFD54F), size.width * .09f * pulse, c, style = Stroke(size.width * .015f))
                        }
                    }
                    for ((s, at) in SpotAt) Box(Modifier.offset(side * (at.x - .1f), side * (at.y - .08f)).size(side * .2f, side * .16f)
                        .pointerInput(s) { detectTapGestures(onTap = { use(s) }) }.testTag("spot_${s.name}"))
                    used?.let { (tool, s) ->
                        val at = SpotAt[s]!!
                        if (pop.value < 1f) Text(tool.emoji, fontSize = 40.sp, modifier = Modifier.offset(side * (at.x - .07f), side * (at.y - .1f) - 30.dp * pop.value).scale(.6f + pop.value * .8f))
                    }
                    if (visit.done) Box(Modifier.fillMaxSize().testTag("all_better"))
                    visit.held?.let { Box(Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .85f)).padding(8.dp).testTag("held_${it.name}")) { Text(it.emoji, fontSize = 30.sp) } }
                }
            }
            // tool tray: two rows
            val tools = Tool.entries
            for (row in listOf(tools.take(4), tools.drop(4))) Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (tool in row) {
                    val glow = !visit.done && visit.held == null && tool == visit.step?.tool && (lv.guided || hint)
                    RoundButton(tool.emoji, if (visit.held == tool) p.secondary else Color.White, Modifier.scale(if (glow) pulse else 1f), size = 56.dp, tag = "tool_${tool.name}") { pick(tool) }
                }
            }
            Spacer(Modifier.size(8.dp))
        }
        if (visit.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("All better!", "Great doctor!", "Super doctor!")[visit.stars - 1])
        Stars(visit.stars)
        Text("$name is happy again" + if (visit.mistakes > 0) " · ${visit.mistakes} wrong tools" else "", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next patient", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.room(t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFE3F4FF), Color(0xFFCDEBFA))))
    drawRect(Color(0xFFB2E0D6), Offset(0f, h * .82f), Size(w, h * .18f))
    // wall cross and a little plant
    drawRect(Color(0xFFFF6B81), Offset(w * .82f, h * .06f), Size(w * .03f, h * .09f)); drawRect(Color(0xFFFF6B81), Offset(w * .79f, h * .09f), Size(w * .09f, h * .03f))
    drawRoundRect(Color(0xFFE6A85C), Offset(w * .05f, h * .72f), Size(w * .1f, h * .1f), CornerRadius(w * .02f))
    for (k in 0..2) drawOval(Color(0xFF2ECC71), Offset(w * (.05f + k * .03f), h * (.6f + sin(t * 6.28f + k) * .005f)), Size(w * .04f, h * .12f))
}

private val Fur = listOf(Color(0xFFE0A96D), Color(0xFFB0B0C0), Color(0xFFF5F0F0), Color(0xFF9A6A45), Color(0xFFFFB3C6), Color(0xFFFFF6E8))
private val Inner = listOf(Color(0xFF9A6A45), Color(0xFFFFB3C6), Color(0xFFFFB3C6), Color(0xFF6E4A30), Color(0xFFFF8FAB), Color(0xFFFFD6C9))

/** The patient sitting on the bed, with whatever is still wrong showing and plasters where they were put. */
fun DrawScope.patient(animal: Int, look: Look, t: Float, jump: Float) {
    val w = size.width; val h = size.height
    val fur = Fur[animal % 6]; val inner = Inner[animal % 6]
    val left = look.left
    val up = -jump * h * .06f
    fun at(x: Float, y: Float) = Offset(w * x, h * y + up)
    // bed
    drawRoundRect(Color.White, Offset(w * .12f, h * .82f), Size(w * .76f, h * .1f), CornerRadius(w * .03f))
    drawRoundRect(Color(0xFF8FD3FF), Offset(w * .12f, h * .87f), Size(w * .76f, h * .05f), CornerRadius(w * .03f))
    // body, legs, arms
    drawOval(fur, Offset(w * .28f, h * .45f + up), Size(w * .44f, h * .42f))
    drawOval(inner.copy(alpha = .45f), Offset(w * .36f, h * .58f + up), Size(w * .28f, h * .26f))
    for (s in listOf(-1f, 1f)) drawOval(fur, Offset(w * (.5f + s * .2f) - w * .08f, h * .8f + up), Size(w * .16f, h * .1f))
    val wave = if (look.happy) sin(t * 40f) * 20f else 0f
    rotate(-20f - wave, at(.3f, .5f)) { drawOval(fur, Offset(w * .14f, h * .52f + up), Size(w * .18f, h * .1f)) }
    rotate(20f + wave, at(.7f, .5f)) { drawOval(fur, Offset(w * .68f, h * .52f + up), Size(w * .18f, h * .1f)) }
    // head and ears by animal
    val hc = at(.5f, .3f); val hr = w * .2f
    when (animal % 6) {
        0 -> for (s in listOf(-1f, 1f)) rotate(s * 20f, hc + Offset(s * hr * .8f, -hr * .3f)) { drawOval(Inner[3].copy(alpha = .9f), Offset(hc.x + s * hr * .8f - hr * .25f, hc.y - hr * .5f), Size(hr * .5f, hr * 1.1f)) }
        1 -> for (s in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(hc.x + s * hr * .3f, hc.y - hr * .8f); lineTo(hc.x + s * hr * .9f, hc.y - hr * 1.25f); lineTo(hc.x + s * hr * .95f, hc.y - hr * .4f); close() }, fur)
        2 -> for (s in listOf(-1f, 1f)) { drawOval(fur, Offset(hc.x + s * hr * .35f - hr * .2f, hc.y - hr * 1.9f), Size(hr * .4f, hr * 1.3f)); drawOval(inner, Offset(hc.x + s * hr * .35f - hr * .1f, hc.y - hr * 1.75f), Size(hr * .2f, hr * 1f)) }
        3 -> for (s in listOf(-1f, 1f)) { drawCircle(fur, hr * .32f, hc + Offset(s * hr * .75f, -hr * .75f)); drawCircle(inner, hr * .17f, hc + Offset(s * hr * .75f, -hr * .75f)) }
        4 -> for (s in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(hc.x + s * hr * .3f, hc.y - hr * .85f); lineTo(hc.x + s * hr * .85f, hc.y - hr * 1.15f); lineTo(hc.x + s * hr * .85f, hc.y - hr * .45f); close() }, inner)
        else -> { for (k in 0..6) drawCircle(fur, hr * .3f, hc + Offset((k - 3) * hr * .25f, -hr * .85f + (k % 2) * hr * .1f)); for (s in listOf(-1f, 1f)) drawOval(inner, Offset(hc.x + s * hr * 1.05f - hr * .25f, hc.y - hr * .2f), Size(hr * .5f, hr * .25f)) }
    }
    val fever = left[Problem.FEVER] ?: 0f
    drawCircle(fur, hr, hc)
    if (fever > 0f) drawCircle(Color(0xFFFF5A5A).copy(alpha = .3f * fever), hr, hc)
    // face
    val sad = !look.happy && left.values.any { it > 0f }
    for (s in listOf(-1f, 1f)) {
        val e = hc + Offset(s * hr * .38f, -hr * .1f)
        if (look.happy) drawArc(Ink, 200f, 140f, false, e - Offset(hr * .14f, hr * .05f), Size(hr * .28f, hr * .25f), style = Stroke(hr * .07f, cap = StrokeCap.Round))
        else { drawCircle(Ink, hr * .11f, e); drawCircle(Color.White, hr * .04f, e + Offset(hr * .03f, -hr * .04f)) }
        if (sad) drawLine(Ink, e + Offset(-s * hr * .15f, -hr * .25f), e + Offset(s * hr * .1f, -hr * .3f), hr * .05f, StrokeCap.Round)
        drawCircle((if (fever > 0f) Color(0xFFFF3B3B) else Color(0xFFFF7A9A)).copy(alpha = .35f + .35f * fever), hr * .14f, hc + Offset(s * hr * .62f, hr * .2f))
    }
    if (animal % 6 == 4) { drawOval(inner, Offset(hc.x - hr * .25f, hc.y + hr * .05f), Size(hr * .5f, hr * .32f)); for (s in listOf(-1f, 1f)) drawCircle(Ink, hr * .05f, hc + Offset(s * hr * .1f, hr * .2f)) }
    else drawOval(Ink, Offset(hc.x - hr * .1f, hc.y + hr * .08f), Size(hr * .2f, hr * .13f))
    val m = hc + Offset(0f, hr * .42f)
    if (sad) drawArc(Ink, 200f, 140f, false, m - Offset(hr * .18f, -hr * .02f), Size(hr * .36f, hr * .25f), style = Stroke(hr * .06f, cap = StrokeCap.Round))
    else drawArc(Ink, 20f, 140f, false, m - Offset(hr * .2f, hr * .15f), Size(hr * .4f, hr * .28f), style = Stroke(hr * .06f, cap = StrokeCap.Round))
    // problems still showing
    left[Problem.MUD]?.takeIf { it > 0f }?.let { a -> for ((x, y, r) in listOf(Triple(.42f, .7f, .06f), Triple(.56f, .76f, .05f), Triple(.5f, .64f, .04f), Triple(.6f, .68f, .035f))) drawCircle(Color(0xFF7A5230).copy(alpha = .85f * a), w * r, at(x, y)) }
    left[Problem.BITE]?.takeIf { it > 0f }?.let { a -> for ((x, y) in listOf(.19f to .58f, .23f to .62f, .17f to .63f)) drawCircle(Color(0xFFE8333F).copy(alpha = a), w * .016f, at(x, y)) }
    left[Problem.CUT]?.takeIf { it > 0f }?.let { a ->
        if (a > .6f) for (k in 0..3) drawCircle(Color(0xFF7A5230).copy(alpha = .6f), w * .02f, at(.66f + k * .02f, .86f + (k % 2) * .02f))
        drawLine(Color(0xFFE8333F), at(.66f, .85f), at(.74f, .88f), w * .012f, StrokeCap.Round) }
    if (fever > 0f) { drawPath(Path().apply { val s0 = hc + Offset(hr * .9f, -hr * .5f + sin(t * 12f) * hr * .05f); moveTo(s0.x, s0.y - hr * .2f); quadraticTo(s0.x + hr * .12f, s0.y, s0.x, s0.y + hr * .05f); quadraticTo(s0.x - hr * .12f, s0.y, s0.x, s0.y - hr * .2f) }, Color(0xFF7FD6FF)) }
    left[Problem.COUGH]?.takeIf { it > 0f }?.let { _ -> val k = (t * 2f) % 1f; for (i in 0..2) drawCircle(Color.White.copy(alpha = (1f - k) * .9f), w * (.02f + i * .008f + k * .02f), m + Offset(w * (.1f + i * .05f + k * .06f), -w * i * .02f)) }
    left[Problem.BUMP]?.takeIf { it > 0f }?.let { a -> drawCircle(Color(0xFFB36BFF).copy(alpha = .4f + .5f * a), w * (.02f + .025f * a), at(.5f, .14f)) }
    // plasters
    for (s in look.plaster) { val c = SpotAt[s]!!.let { at(it.x, it.y) }; rotate(-25f, c) { drawRoundRect(Color(0xFFFFD6A5), c - Offset(w * .06f, w * .02f), Size(w * .12f, w * .04f), CornerRadius(w * .02f)); drawRect(Color(0xFFF0B27A), c - Offset(w * .02f, w * .02f), Size(w * .04f, w * .04f)) } }
}

/** Drawn logo: the puppy with a plaster, waving. */
@Composable
fun LogoDoctor(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_800), RepeatMode.Reverse), label = "k")
    Canvas(modifier) { patient(0, Look(emptyMap(), setOf(Spot.HEAD), null, true), k * .2f, k * .4f) }
}
