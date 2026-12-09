package com.mayank.worldmapexplorer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.atan2
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

@Composable
fun MapGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

/** The picture for a question: an animal emoji, a landmark drawing, or a globe. */
@Composable
private fun QuestionPic(q: Question, t: Float, size: Int) {
    when (q.kind) {
        Kind.ANIMAL -> Text(q.emoji, fontSize = (size * .7f).sp)
        Kind.LANDMARK -> Canvas(Modifier.size(size.dp).clip(RoundedCornerShape((size / 6).dp))) { landmark(q.landmark!!, t) }
        Kind.NAME -> Canvas(Modifier.size(size.dp).clip(CircleShape)) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFF81D4FA), Color(0xFF1565C0))))
            val col = if (q.answer.ocean) Color(0xFF64B5F6) else Color(q.answer.color)
            drawCircle(col, size.toFloat() * .5f, center + Offset(this.size.width * .1f, -this.size.height * .05f))
        }
    }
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
    val density = LocalDensity.current
    var tick by remember { mutableIntStateOf(0) }
    val planeX = remember { Animatable(.5f) }; val planeY = remember { Animatable(.45f) }
    var from by remember { mutableStateOf(Offset(.5f, .45f)) }
    var heading by remember { mutableStateOf(0f) }
    var flying by remember { mutableStateOf(false) }
    var right by remember { mutableStateOf<Place?>(null) }
    var wrong by remember { mutableStateOf<Place?>(null) }
    var panel by remember { mutableStateOf(false) }
    val glow = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "bob")
    BackHandler(onBack = onLevels)

    fun ask() { trip.question?.let { speaker.say(it.text) } }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun tapAt(fx: Float, fy: Float) {
        if (flying || right != null || trip.done) return
        flying = true; wrong = null
        from = Offset(planeX.value, planeY.value)
        heading = atan2(fy - planeY.value, (fx - planeX.value) * 1.6f)
        kit.sound.play("whoosh")
        scope.launch {
            launch { planeX.animateTo(fx, tween(750, easing = FastOutSlowInEasing)) }
            planeY.animateTo(fy, tween(750, easing = FastOutSlowInEasing))
            val q = trip.question
            val (res, at) = trip.tap(lonAt(fx, 1f), latAt(fy, 1f))
            when (res) {
                Tap.RIGHT, Tap.ALL_DONE -> {
                    right = at; kit.sound.play("stamp"); speaker.say("Yes! ${at.title}. ${at.fact}"); tick++
                    glow.snapTo(0f); glow.animateTo(1f, tween(400)); delay(2_600); glow.animateTo(0f, tween(400))
                    if (res == Tap.ALL_DONE) {
                        if (n == Levels.DAILY) { if (trip.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", trip.stars) } else kit.prefs.setStars(n, trip.stars)
                        kit.sound.play("win"); kit.sound.buzz(40); speaker.say("Your passport is full!"); delay(1_400); panel = true
                    } else { right = null; kit.sound.play("star"); ask() }
                }
                Tap.WRONG -> {
                    wrong = at; kit.sound.play("error"); kit.sound.buzz(25)
                    speaker.say("This is ${at.title}. ${if (q != null) "Try again!" else ""}"); tick++
                    glow.snapTo(0f); glow.animateTo(1f, tween(300)); delay(900); glow.animateTo(0f, tween(400))
                }
                Tap.IGNORED -> {}
            }
            flying = false; tick++
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "map_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily journey" else "Journey $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text("Tap the map to fly there", style = Kid.copy(color = Color.White.copy(alpha = .85f), fontSize = 13.sp))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); right?.let { speaker.say(it.fact) } ?: ask() }
            }
            // question card
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 86.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                .background(Color.White).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                val q = trip.question
                val r = right; val w = wrong
                if (r != null) {
                    Box(Modifier.size(62.dp).clip(CircleShape).background(Color(if (r.ocean) 0xFF64B5F6 else r.color)), contentAlignment = Alignment.Center) { Text("✔", fontSize = 30.sp, color = Color.White) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r.title + "!", style = Kid.copy(fontSize = 20.sp, color = Color(0xFF1F9C5E)), modifier = Modifier.testTag("right_${r.name}"))
                        Text(r.fact, style = Kid.copy(fontSize = 14.sp, color = Ink))
                    }
                } else if (q != null) {
                    QuestionPic(q, t, 62); Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(q.text, style = Kid.copy(fontSize = 19.sp, color = Ink), modifier = Modifier.testTag("q_${trip.round}"))
                        if (w != null) Text("That's ${w.title}. Try again!", style = Kid.copy(fontSize = 14.sp, color = Color(0xFFE53950)), modifier = Modifier.testTag("wrong_${w.name}"))
                    }
                }
            }
            // the map
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                val mw = maxWidth; val mh = minOf(maxHeight, maxWidth * .9f)
                Box(Modifier.size(mw, mh).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).border(4.dp, Color.White, RoundedCornerShape(22.dp))) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    Canvas(Modifier.fillMaxSize().testTag("map").pointerInput(Unit) {
                        detectTapGestures { pos -> tapAt(pos.x / size.width, pos.y / size.height) }
                    }) {
                        worldMap(t, right ?: wrong, glow.value, trip.stamps)
                        val now = Offset(planeX.value * size.width, planeY.value * size.height)
                        if (flying) drawLine(Color.White.copy(alpha = .8f), Offset(from.x * size.width, from.y * size.height), now, 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                        plane(now, size.minDimension * .045f * (1f + .06f * bob), heading)
                    }
                    if (lv.labels) for (pl in Place.entries.filter { !it.ocean }) {
                        Text(pl.title, style = Kid.copy(fontSize = 11.sp, color = Ink), textAlign = TextAlign.Center,
                            modifier = Modifier.offset(x = (mapX(pl.pin.first, mw.value) - 40).dp, y = (mapY(pl.pin.second, mh.value) - 8).dp).width(80.dp))
                    }
                    if (planeX.value == planeX.targetValue && !flying) Box(Modifier.size(1.dp).testTag("landed"))
                }
            }
            // passport
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF1A3D7C)).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                Text("🛂", fontSize = 22.sp)
                for (k in 0 until Levels.ROUNDS) {
                    val s = trip.stamps.getOrNull(k)
                    val fresh = s != null && k == trip.stamps.size - 1 && right != null
                    Box(Modifier.size(46.dp).scale(if (fresh) 1f + .25f * (1 - glow.value) * glow.value * 4 else 1f).rotate(if (s != null) (k * 7 % 15 - 7).toFloat() else 0f)
                        .clip(CircleShape).background(if (s != null) Color(if (s.ocean) 0xFF64B5F6 else s.color) else Color.White.copy(alpha = .15f))
                        .border(2.dp, if (s != null) Color.White else Color.White.copy(alpha = .3f), CircleShape).testTag(if (s != null) "stamp_$k" else "empty_$k"), contentAlignment = Alignment.Center) {
                        if (s != null) Text(s.title.split(" ").joinToString("") { it.take(1) }, style = Kid.copy(fontSize = 15.sp, color = Ink))
                    }
                }
            }
        }
        if (trip.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good trip!", "Great traveller!", "World explorer!")[trip.stars - 1])
        Stars(trip.stars)
        Text(trip.stamps.joinToString(" · ") { it.title }, style = Kid.copy(fontSize = 14.sp, color = Ink), textAlign = TextAlign.Center)
        Text("${Levels.ROUNDS} stamps" + if (trip.mistakes > 0) " · ${trip.mistakes} oops" else " · no oops!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next journey", p.secondary, Modifier.fillMaxWidth(), emoji = "✈️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Journeys", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: the map with the plane circling over it. */
@Composable
fun LogoMap(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 6.283f, infiniteRepeatable(tween(5_000, easing = LinearEasing)), label = "t")
    Box(modifier.size(170.dp, 120.dp)) {
        Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))) {
            worldMap(t * 10, null, 0f, emptyList())
            val c = Offset(size.width * (.5f + .3f * kotlin.math.cos(t)), size.height * (.5f + .3f * sin(t)))
            plane(c, size.minDimension * .08f, t + 1.5708f)
        }
    }
}

