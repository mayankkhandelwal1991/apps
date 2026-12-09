package com.mayank.solarsystemexplorer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFFC233), Color(0xFF3D8BFF), Color(0xFFFF6B81), Color(0xFF2ECC71), Color(0xFFA259FF))
/** Laps per minute: inner planets race, outer ones stroll (the real order of speeds). */
private val Laps = intArrayOf(10, 8, 6, 5, 3, 2, 1, 1)
private val Start = floatArrayOf(.1f, .55f, .9f, .3f, .7f, .15f, .45f, .8f)
private val Ordinal = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th")

/** Orbit geometry in dp for a square-ish space of side [minDim]. */
private class Orbits(minDim: Float) {
    val r0 = minDim * .5f * .24f
    val rMax = minDim * .5f - 14f
    val step = (rMax - r0) / 7f
    val sun = r0 * .62f
    val scale = (step / 20f).coerceIn(.6f, 1.2f)
    fun radius(i: Int) = r0 + i * step
    fun at(dist: Float): Int? { val i = ((dist - r0) / step).roundToInt(); return if (i in 0..7 && abs(dist - radius(i)) < step * .6f) i else null }
}

@Composable
fun SolarGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val m = remember { Mission(Levels.level(n, today)) }
    val lv = m.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val stars = remember { StarField(90) }
    var tick by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Planet?>(null) }
    var fact by remember { mutableStateOf<Planet?>(null) }
    var oops by remember { mutableStateOf<String?>(null) }
    var shaking by remember { mutableStateOf<Planet?>(null) }
    var justPlaced by remember { mutableStateOf<Planet?>(null) }
    var dragging by remember { mutableStateOf<Planet?>(null) }
    var dragPos by remember { mutableStateOf(Offset.Zero) }
    var spaceAt by remember { mutableStateOf(Offset.Zero) }
    var rootAt by remember { mutableStateOf(Offset.Zero) }
    var spaceDim by remember { mutableStateOf(300f) }
    val chipAt = remember { mutableStateMapOf<Planet, Offset>() }
    var panel by remember { mutableStateOf(false) }
    var quizOn by remember { mutableStateOf(false) }      // the questions start after the last fact is read
    val pop = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val spin by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "spin")
    val twinkle by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4_000, easing = LinearEasing)), label = "tw")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "bob")
    BackHandler(onBack = onLevels)

    fun ask() {
        when (m.phase) {
            Phase.PLACE -> speaker.say("Put each planet on its path around the Sun!")
            Phase.QUIZ -> speaker.say(m.current!!.text)
            Phase.DONE -> {}
        }
    }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun finish() {
        if (n == Levels.DAILY) { if (m.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", m.stars) } else kit.prefs.setStars(n, m.stars)
        scope.launch { delay(2_600); kit.sound.play("win"); kit.sound.buzz(40); speaker.say("Mission complete!"); delay(1_400); panel = true }
    }

    fun wrong(pl: Planet, msg: String) {
        kit.sound.play("error"); kit.sound.buzz(25); oops = msg; speaker.say(msg); shaking = pl
        scope.launch { shake.snapTo(0f); shake.animateTo(1f, tween(400)); shaking = null }
    }

    fun place(pl: Planet, orbit: Int) {
        val res = m.place(pl, orbit)
        when (res) {
            Result.WRONG -> wrong(pl, "${pl.title} is the ${Ordinal[pl.orbit]} planet from the Sun.")
            Result.RIGHT, Result.PHASE_DONE, Result.ALL_DONE -> {
                selected = null; oops = null; fact = pl; justPlaced = pl
                kit.sound.play("complete"); speaker.say(pl.fact)
                scope.launch { pop.snapTo(0f); pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
                if (res == Result.PHASE_DONE) scope.launch { delay(3_200); fact = null; quizOn = true; kit.sound.play("star"); ask(); tick++ }
                if (res == Result.ALL_DONE) finish()
            }
            Result.IGNORED -> {}
        }
        tick++
    }

    fun answer(pl: Planet) {
        val q = m.current ?: return
        when (m.answer(pl)) {
            Result.WRONG -> wrong(pl, "Not ${pl.title}. Try again!")
            Result.RIGHT, Result.ALL_DONE -> {
                oops = null; fact = pl; justPlaced = pl; kit.sound.play("star"); speaker.say("Yes! ${q.answer.title}!")
                scope.launch { pop.snapTo(0f); pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
                if (m.phase == Phase.DONE) finish() else scope.launch { delay(1_800); ask() }
            }
            else -> {}
        }
        tick++
    }

    fun drop(pl: Planet, rootPos: Offset) {
        val o = Orbits(spaceDim)
        val c = spaceAt + with(density) { Offset(spaceDim.dp.toPx(), spaceDim.dp.toPx()) } / 2f
        val distDp = with(density) { (rootPos - c).getDistance().toDp().value }
        val orbit = o.at(distDp)
        if (orbit == null) { kit.sound.play("drop"); selected = pl; return }
        place(pl, orbit)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF0B0F2E)).onGloballyPositioned { rootAt = it.positionInRoot() }) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "solar_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily mission" else "Mission $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text(when (m.phase) { Phase.PLACE -> "${m.placed.size - lv.shown.size} of ${lv.toPlace.size} planets"; Phase.QUIZ -> "Question ${m.question + 1} of ${lv.questions.size}"; Phase.DONE -> "All done!" },
                        style = Kid.copy(color = Color(0xFFFFD54F), fontSize = 14.sp), modifier = Modifier.testTag("phase_${m.phase}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); fact?.let { if (m.phase == Phase.PLACE) speaker.say(it.fact) else ask() } ?: ask() }
            }
            // the fact / question card
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 84.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE8ECFF)))).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                val q = m.current
                val show = if (quizOn && m.phase == Phase.QUIZ) null else fact
                if (show != null) {
                    Canvas(Modifier.size(58.dp).scale(.6f + .4f * pop.value)) { planet(show, center, size.minDimension * (if (show == Planet.SATURN) .24f else .4f), spin * 20) }
                    Spacer(Modifier.width(10.dp))
                }
                Column(Modifier.weight(1f)) {
                    when {
                        quizOn && m.phase == Phase.QUIZ && q != null -> {
                            Text(q.text, style = Kid.copy(fontSize = 20.sp, color = Ink), modifier = Modifier.testTag("question_${m.question}"))
                            oops?.let { Text(it, style = Kid.copy(fontSize = 14.sp, color = Color(0xFFE53950)), modifier = Modifier.testTag("oops")) }
                        }
                        oops != null -> Text(oops!!, style = Kid.copy(fontSize = 17.sp, color = Color(0xFFE53950)), modifier = Modifier.testTag("oops"))
                        show != null -> {
                            Text(show.title, style = Kid.copy(fontSize = 20.sp, color = Color(0xFF3D3DB8)))
                            Text(show.fact, style = Kid.copy(fontSize = 14.sp, color = Ink), modifier = Modifier.testTag("fact_${show.name}"))
                        }
                        else -> Text(if (lv.numbers) "Drag each planet onto its path. Number 1 is closest to the Sun!" else "Drag each planet onto its path around the Sun.",
                            style = Kid.copy(fontSize = 15.sp, color = Ink), modifier = Modifier.testTag("instruct"))
                    }
                }
            }
            // space
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(6.dp), contentAlignment = Alignment.Center) {
                val dim = minOf(maxWidth.value, maxHeight.value)
                val o = Orbits(dim)
                Box(Modifier.size(dim.dp).onGloballyPositioned { spaceAt = it.positionInRoot(); spaceDim = dim }) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)).testTag("space").pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val sel = selected ?: return@detectTapGestures
                            val d = (pos - Offset(size.width / 2f, size.height / 2f)).getDistance().toDp().value
                            Orbits(size.width.toDp().value).at(d)?.let { place(sel, it) }
                        }
                    }) {
                        starfield(stars, twinkle)
                        val c = center; val u = density.density
                        for (i in 0..7) {
                            val pl = Planet.entries[i]
                            val placed = pl in m.placed
                            val glow = selected != null && !placed
                            drawCircle(Color.White.copy(alpha = if (placed) .28f else if (glow) .45f + .2f * bob else .22f), o.radius(i) * u, c,
                                style = Stroke(if (glow) 2.5f * u else 1.4f * u, pathEffect = if (placed) null else PathEffect.dashPathEffect(floatArrayOf(6 * u, 6 * u))))
                            if (pl == justPlaced && pop.value < 1f) drawCircle(pl.col.copy(alpha = (1 - pop.value) * .7f), o.radius(i) * u, c, style = Stroke(8 * u * (1 - pop.value) + 1))
                        }
                        sun(c, o.sun * u, spin * 6)
                        for (i in 0..7) {
                            val pl = Planet.entries[i]
                            val a = (Start[i] + spin * Laps[i]) * 2 * PI.toFloat()
                            val pos = c + Offset(cos(a), sin(a)) * (o.radius(i) * u)
                            val light = (c - pos).let { it / it.getDistance() }
                            if (pl in m.placed) {
                                val s = if (pl == justPlaced) .3f + .7f * pop.value else 1f
                                val hl = m.phase == Phase.QUIZ && fact == pl && oops == null
                                if (hl) drawCircle(Color(0xFFFFD54F).copy(alpha = .35f + .2f * bob), pl.size * o.scale * u * 2.1f, pos)
                                planet(pl, pos, pl.size * o.scale * u * s, spin * 20, light)
                            } else if (lv.ghosts && pl in lv.toPlace) {
                                val g = c + Offset(0f, -o.radius(i) * u).let { Offset(it.x * cos(.6f * i) - it.y * sin(.6f * i), it.x * sin(.6f * i) + it.y * cos(.6f * i)) }
                                planet(pl, g, pl.size * o.scale * u, 0f, alpha = .28f)
                            }
                        }
                    }
                    // tap targets on each path (right side of the Sun), with the path number
                    for (i in 0..7) {
                        val r = o.radius(i)
                        val box = (o.step * .95f).coerceAtMost(22f)
                        Box(Modifier.offset(x = (dim / 2 + r - box / 2).dp, y = (dim / 2 - box / 2).dp).size(box.dp).clip(CircleShape)
                            .background(if (lv.numbers) Color(0x55FFFFFF) else Color.Transparent)
                            .clickable(enabled = selected != null) { selected?.let { place(it, i) } }.testTag("orbit_$i"), contentAlignment = Alignment.Center) {
                            if (lv.numbers) Text("${i + 1}", style = Kid.copy(fontSize = 11.sp, color = Color.White))
                        }
                    }
                }
            }
            // the tray: planets to place, or answer choices
            @Suppress("UNUSED_EXPRESSION") tick
            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp).heightIn(min = 96.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                when (m.phase) {
                    Phase.PLACE -> for (row in m.tray.chunked(4)) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(3.dp)) {
                        for (pl in row) key(pl) {
                            val sx = if (shaking == pl) sin(shake.value * PI.toFloat() * 6) * 9f * (1 - shake.value) else 0f
                            val sel = selected == pl
                            Box(Modifier.offset(x = sx.dp, y = if (sel) (-6 + bob * 2).dp else 0.dp).size(if (m.tray.size > 4) 58.dp else 70.dp)
                                .alpha(if (dragging == pl) .3f else 1f)
                                .shadow(if (sel) 12.dp else 4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF2E3A8C), Color(0xFF1B2160))))
                                .border(if (sel) 3.dp else 1.dp, if (sel) Color(0xFFFFD54F) else Color(0x55FFFFFF), RoundedCornerShape(20.dp))
                                .onGloballyPositioned { chipAt[pl] = it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f) }
                                .pointerInput(pl) {
                                    detectDragGestures(
                                        onDragStart = { dragging = pl; selected = pl; dragPos = chipAt[pl] ?: Offset.Zero; kit.sound.play("tap") },
                                        onDrag = { ch, amt -> ch.consume(); dragPos += amt },
                                        onDragEnd = { dragging = null; drop(pl, dragPos) },
                                        onDragCancel = { dragging = null },
                                    )
                                }
                                .clickable { kit.sound.play("tap"); selected = pl; speaker.say(pl.title) }.testTag("tray_${pl.name}"),
                                contentAlignment = Alignment.Center) {
                                Canvas(Modifier.fillMaxSize().padding(8.dp)) { planet(pl, center, size.minDimension * (if (pl == Planet.SATURN) .22f else .34f) * (.75f + pl.size / 48f), spin * 20) }
                                Text(pl.title, style = Kid.copy(fontSize = 9.sp, color = Color.White), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp))
                            }
                        }
                    }
                    Phase.QUIZ -> if (!quizOn) Text("Get ready for questions…", style = Kid.copy(fontSize = 18.sp, color = Color.White)) else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (pl in m.current!!.choices) key(m.question, pl) {
                            val sx = if (shaking == pl) sin(shake.value * PI.toFloat() * 6) * 9f * (1 - shake.value) else 0f
                            Column(Modifier.offset(x = sx.dp).width(98.dp).shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF3949AB), Color(0xFF1B2160))))
                                .clickable { answer(pl) }.padding(8.dp).testTag("choice_${pl.name}"), horizontalAlignment = Alignment.CenterHorizontally) {
                                Canvas(Modifier.size(54.dp)) { planet(pl, center, size.minDimension * (if (pl == Planet.SATURN) .22f else .36f), spin * 20) }
                                Text(pl.title, style = Kid.copy(fontSize = 15.sp, color = Color.White), textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Phase.DONE -> Text("You know the Solar System!", style = Kid.copy(fontSize = 22.sp, color = Color(0xFFFFD54F)), modifier = Modifier.testTag("mission_done"))
                }
            }
        }
        // the planet being dragged
        dragging?.let { pl ->
            val half = 34f
            Canvas(Modifier.offset { IntOffset((dragPos.x - rootAt.x - half * density.density).roundToInt(), (dragPos.y - rootAt.y - half * density.density).roundToInt()) }.size((half * 2).dp)) {
                drawCircle(Color(0x55FFD54F), size.minDimension * .5f)
                planet(pl, center, size.minDimension * (if (pl == Planet.SATURN) .2f else .3f), spin * 20)
            }
        }
        if (m.phase == Phase.DONE) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good flying!", "Great explorer!", "Space star!")[m.stars - 1])
        Stars(m.stars)
        Row { for (pl in lv.toPlace.take(5)) Canvas(Modifier.size(34.dp)) { planet(pl, center, size.minDimension * (if (pl == Planet.SATURN) .2f else .34f), 0f) } }
        Text("${lv.toPlace.size} planets" + (if (lv.questions.isNotEmpty()) " · ${lv.questions.size} questions" else "") + if (m.mistakes > 0) " · ${m.mistakes} oops" else " · no oops!",
            style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next mission", p.secondary, Modifier.fillMaxWidth(), emoji = "🚀", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Missions", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: the smiling Sun with Earth and Saturn circling it. */
@Composable
fun LogoSolar(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing)), label = "t")
    Canvas(modifier.size(150.dp)) {
        val c = center; val r = size.minDimension
        drawCircle(Color.White.copy(alpha = .35f), r * .3f, c, style = Stroke(2f))
        drawCircle(Color.White.copy(alpha = .35f), r * .45f, c, style = Stroke(2f))
        sun(c, r * .15f, t)
        val a1 = t * 2 * PI.toFloat() * 2; val a2 = t * 2 * PI.toFloat() + 2f
        planet(Planet.EARTH, c + Offset(cos(a1), sin(a1)) * r * .3f, r * .06f, t * 4)
        planet(Planet.SATURN, c + Offset(cos(a2), sin(a2)) * r * .45f, r * .06f, t * 4)
    }
}
