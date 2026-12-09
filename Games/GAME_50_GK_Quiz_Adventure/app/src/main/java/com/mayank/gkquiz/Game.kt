package com.mayank.gkquiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.random.Random

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
fun topicColor(t: Topic) = when (t) {
    Topic.SCIENCE -> Color(0xFF26A69A); Topic.NATURE -> Color(0xFF66BB6A); Topic.SPACE -> Color(0xFF5C6BC0)
    Topic.GEOGRAPHY -> Color(0xFF29B6F6); Topic.HISTORY -> Color(0xFFFFA726)
}

/** Board cell of square [i] on a 5x6 snake: row 0 is the bottom, every other row runs right to left. */
fun cell(i: Int): Pair<Int, Int> { val row = i / Levels.COLS; val col = if (row % 2 == 0) i % Levels.COLS else Levels.COLS - 1 - i % Levels.COLS; return col to (Levels.ROWS - 1 - row) }

/** Die face with pips for 1..6. */
fun DrawScope.dieFace(n: Int) {
    val s = size.minDimension
    drawRoundRect(Color.White, Offset.Zero, Size(s, s), CornerRadius(s * .18f))
    drawRoundRect(Color(0xFFB0BEC5), Offset.Zero, Size(s, s), CornerRadius(s * .18f), style = Stroke(s * .04f))
    val a = s * .25f; val b = s * .5f; val c = s * .75f
    val pips = when (n) {
        1 -> listOf(b to b); 2 -> listOf(a to a, c to c); 3 -> listOf(a to a, b to b, c to c)
        4 -> listOf(a to a, c to a, a to c, c to c); 5 -> listOf(a to a, c to a, b to b, a to c, c to c)
        else -> listOf(a to a, c to a, a to b, c to b, a to c, c to c)
    }
    for ((x, y) in pips) drawCircle(if (n == 1) Color(0xFFE53935) else Ink, s * .085f, Offset(x, y))
}

@Composable
fun QuizGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val trip = remember { Trip(Levels.level(n, today)) }
    val lv = trip.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var face by remember { mutableIntStateOf(1) }
    var shownPos by remember { mutableIntStateOf(0) }
    var asking by remember { mutableStateOf<Q?>(null) }
    var options by remember { mutableStateOf<List<String>>(emptyList()) }
    var picked by remember { mutableStateOf<String?>(null) }
    var panel by remember { mutableStateOf(false) }
    val dieSpin = remember { Animatable(0f) }
    val hop = remember { Animatable(0f) }
    val card = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "p")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Roll the dice and answer questions on your way to the trophy!") }

    fun finish() = scope.launch {
        if (n == Levels.DAILY) { if (trip.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", trip.stars) } else kit.prefs.setStars(n, trip.stars)
        kit.sound.play("complete"); speaker.say("You reached the trophy! ${trip.right} right answers!"); delay(1_600); kit.sound.play("win"); panel = true
    }

    suspend fun hopTo(target: Int) {
        while (shownPos < target) { shownPos++; kit.sound.play("hop"); hop.snapTo(0f); hop.animateTo(1f, tween(200)) }
    }

    fun roll() {
        if (busy || asking != null || trip.done) return
        busy = true
        val from = trip.pos
        val step = trip.roll()
        scope.launch {
            kit.sound.play("roll")
            val r = Random(System.nanoTime())
            dieSpin.snapTo(0f)
            launch { dieSpin.animateTo(1f, tween(700)) }
            repeat(7) { face = 1 + r.nextInt(6); delay(90) }
            face = trip.lastRoll; tick++
            delay(250)
            val land = minOf(from + trip.lastRoll, Levels.SIZE - 1)
            hopTo(land)
            if (lv.squares[land] == Square.BOOST) { kit.sound.play("boost"); speaker.say("Rocket boost!"); delay(300); hopTo(trip.pos) }
            when (step) {
                Step.ASK -> {
                    val q = trip.question!!
                    options = q.options.shuffled(Random(q.id * 13L + trip.rolls)); picked = null; asking = q
                    kit.sound.play("pop"); card.snapTo(0f); card.animateTo(1f, spring(Spring.DampingRatioMediumBouncy))
                    speaker.say(q.text + " " + options.joinToString(", or ") { it })
                }
                Step.FINISHED -> finish()
                else -> {}
            }
            busy = false; tick++
        }
    }

    fun answer(o: String) {
        val q = asking ?: return
        if (busy || picked != null) return
        busy = true; picked = o
        val res = trip.answer(o)
        scope.launch {
            if (res == Step.RIGHT) { kit.sound.play("ding"); kit.sound.play("star"); speaker.say("Yes! ${q.answer}!") }
            else { kit.sound.play("error"); kit.sound.buzz(25); speaker.say("Good try! The answer is ${q.answer}.") }
            tick++
            delay(if (res == Step.RIGHT) 1_400 else 2_200)
            card.animateTo(0f, tween(250)); asking = null; picked = null; busy = false; tick++
            if (trip.done) finish()
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFE1BEE7))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "quiz_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily adventure" else "Adventure $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("⭐ ${trip.right}   ✖ ${trip.wrong}", style = Kid.copy(color = Color(0xFF6A1B9A), fontSize = 15.sp), modifier = Modifier.testTag("coins_${trip.right}"))
                }
                Row { for (t in Topic.entries) Text(t.emoji, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 1.dp)) }
            }
            // the board
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                val dens = LocalDensity.current.density
                val cs = minOf(constraints.maxWidth / 5f, constraints.maxHeight / 6f) / dens
                Box(Modifier.size((cs * Levels.COLS).dp, (cs * Levels.ROWS).dp).testTag("board")) {
                    Canvas(Modifier.fillMaxSize()) {
                        val u = size.width / 5f
                        fun center(i: Int) = cell(i).let { (c, r) -> Offset((c + .5f) * u, (r + .5f) * u) }
                        for (i in 0 until Levels.SIZE - 1) drawLine(Color(0xFF8D6E63).copy(alpha = .5f), center(i), center(i + 1), u * .14f, StrokeCap.Round)
                        for (i in 0 until Levels.SIZE - 1) drawLine(Color.White, center(i), center(i + 1), u * .03f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(u * .08f, u * .08f)))
                        for (i in 0 until Levels.SIZE) {
                            val (c, r) = cell(i)
                            val col = when (lv.squares[i]) { Square.QUESTION -> topicColor(lv.topics[i]!!); Square.BOOST -> Color(0xFFEF5350); Square.START -> Color(0xFF8D6E63); Square.FINISH -> Color(0xFFFFC107) }
                            val tl = Offset(c * u + u * .08f, r * u + u * .08f); val sz = Size(u * .84f, u * .84f)
                            drawRoundRect(Color.Black.copy(alpha = .15f), tl + Offset(0f, u * .04f), sz, CornerRadius(u * .18f))
                            drawRoundRect(Brush.verticalGradient(listOf(col.copy(alpha = .75f), col), tl.y, tl.y + sz.height), tl, sz, CornerRadius(u * .18f))
                            if (i == shownPos) drawRoundRect(Color.White.copy(alpha = .5f + .4f * pulse), tl, sz, CornerRadius(u * .18f), style = Stroke(u * .05f))
                        }
                    }
                    for (i in 0 until Levels.SIZE) {
                        val (c, r) = cell(i)
                        val label = when (lv.squares[i]) { Square.QUESTION -> lv.topics[i]!!.emoji; Square.BOOST -> "🚀"; Square.START -> "🏁"; Square.FINISH -> "🏆" }
                        Box(Modifier.offset((c * cs).dp, (r * cs).dp).size(cs.dp), contentAlignment = Alignment.Center) {
                            Text(label, fontSize = (cs * .38f).sp, modifier = Modifier.offset(y = (-cs * .08f).dp))
                            Text("${i + 1}", style = Kid.copy(fontSize = (cs * .16f).sp, color = Color.White), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = (cs * .1f).dp))
                        }
                    }
                    // the owl explorer, hopping in an arc between squares
                    val (pc, pr) = cell(shownPos)
                    val lift = 4 * hop.value * (1 - hop.value)
                    Box(Modifier.offset((pc * cs + cs * .15f).dp, (pr * cs - cs * .1f - lift * cs * .35f).dp).size((cs * .7f).dp).testTag("pos_$shownPos"), contentAlignment = Alignment.Center) {
                        Text("🦉", fontSize = (cs * .48f).sp)
                    }
                }
            }
            // die and roll button
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(70.dp).rotate(dieSpin.value * 720f).scale(1f + .25f * (4 * dieSpin.value * (1 - dieSpin.value))).shadow(6.dp, RoundedCornerShape(12.dp)).testTag("die_$face")) { dieFace(face) }
                Spacer(Modifier.width(14.dp))
                if (!busy && asking == null && !trip.done) Box(Modifier.testTag("ready"))
                BigButton(if (trip.done) "Finished!" else "Roll the dice", p.secondary, Modifier.weight(1f), emoji = "🎲", height = 64.dp, fontSize = 21, tag = "roll") { roll() }
            }
        }
        // the question card
        val q = asking
        if (q != null) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .35f * card.value)).pointerInput(Unit) { detectTapGestures { } }, contentAlignment = Alignment.Center) {
            Column(Modifier.fillMaxWidth().padding(20.dp).scale(.6f + .4f * card.value).shadow(14.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).testTag("q_${q.id}"),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth().background(topicColor(q.topic)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(q.topic.emoji, fontSize = 28.sp); Spacer(Modifier.width(8.dp))
                    Text(q.topic.title, style = Kid.copy(fontSize = 18.sp, color = Color.White))
                }
                Text(q.text, style = Kid.copy(fontSize = 20.sp, color = Ink), textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp).heightIn(min = 56.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (o in options) {
                        val isRight = o == q.answer
                        val bg = when { picked == null -> Color(0xFFF3E5F5); isRight -> Color(0xFFC8E6C9); o == picked -> Color(0xFFFFCDD2); else -> Color(0xFFF5F5F5) }
                        Row(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(bg)
                            .border(2.dp, if (picked != null && isRight) Color(0xFF43A047) else Color.Transparent, RoundedCornerShape(16.dp))
                            .clickable(enabled = picked == null) { answer(o) }.padding(horizontal = 16.dp).testTag("opt_$o"), verticalAlignment = Alignment.CenterVertically) {
                            Text(o, style = Kid.copy(fontSize = 18.sp, color = Ink), modifier = Modifier.weight(1f))
                            if (picked != null && isRight) Text("✅", fontSize = 20.sp, modifier = Modifier.testTag("right"))
                            if (picked == o && !isRight) Text("❌", fontSize = 20.sp, modifier = Modifier.testTag("wrong"))
                        }
                    }
                }
            }
        }
        if (panel) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good adventure!", "Super explorer!", "Quiz champion!")[trip.stars - 1])
        Stars(trip.stars)
        Text("🏆", fontSize = 44.sp)
        Text("${trip.right} of ${trip.right + trip.wrong} right", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next adventure", p.secondary, Modifier.fillMaxWidth(), emoji = "🎲", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Adventures", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a tumbling die. */
@Composable
fun LogoDie(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val a by inf.animateFloat(-12f, 12f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "a")
    Canvas(modifier.size(110.dp).rotate(a)) { dieFace(5) }
}
