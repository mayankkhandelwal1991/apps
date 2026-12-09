package com.mayank.minigolf

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

@Composable
fun GolfGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val golf = remember { Golf(Levels.course(n, today)) }
    val c = golf.course
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var frame by remember { mutableLongStateOf(0L) }
    var shot by remember { mutableIntStateOf(0) }           // bumps when a putt starts the frame loop
    var aimFrom by remember { mutableStateOf<Offset?>(null) }
    var aimTo by remember { mutableStateOf(Offset.Zero) }
    var bumpAt by remember { mutableLongStateOf(-9_999L) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var helpShot by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    val sink = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_600, easing = LinearEasing)), label = "loop")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Pull back and let go to putt!") }

    // the ball rolls on a frame loop that runs only while it moves
    LaunchedEffect(shot) {
        if (shot == 0) return@LaunchedEffect
        var last = -1L
        while (golf.moving) withFrameMillis { now ->
            if (last >= 0) when (golf.step(((now - last) / 1000f).coerceAtMost(1 / 20f))) {
                Event.BOUNCE -> kit.sound.play("tap", 1.2f)
                Event.BUMP -> { kit.sound.play("pop", 1.3f); kit.sound.buzz(15); bumpAt = now }
                Event.SINK -> {}
                else -> {}
            }
            frame = now; last = now
        }
        frame++
        if (golf.sunk) {
            done = true
            if (n == Levels.DAILY) { if (golf.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", golf.stars) } else kit.prefs.setStars(n, golf.stars)
            kit.sound.play("complete"); sink.animateTo(0f, tween(450)); kit.sound.play("win"); kit.sound.buzz(40)
            speaker.say(when { golf.strokes == 1 -> "Hole in one!"; golf.strokes <= c.par -> "Great putting!"; else -> "In the hole!" })
            delay(1_800); panel = true
        }
    }

    fun putt(vx: Float, vy: Float) {
        if (golf.putt(vx, vy)) { kit.sound.play("click", .8f + hypot(vx, vy) / MAX_SPEED * .5f); helpShot = null; shot++ }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "golf_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text((if (n == Levels.DAILY) "Daily hole" else "Hole $n") + " · ${c.name}", style = Kid.copy(color = Color.White, fontSize = 19.sp))
                    @Suppress("UNUSED_EXPRESSION") frame
                    Text("Par ${c.par} · Putts ${golf.strokes}", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 14.sp), modifier = Modifier.testTag("strokes_${golf.strokes}"))
                }
                RoundButton("💡", p.accent, size = 48.dp, enabled = !done && !golf.moving && golf.strokes >= 2, tag = "help") {
                    kit.sound.play("hint"); val g = golf.copy(); scope.launch { helpShot = withContext(Dispatchers.Default) { Caddie.shot(g) } }
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                val unit = minOf(maxWidth / W, maxHeight / H)
                val unitPx = with(LocalDensity.current) { unit.toPx() }
                @Suppress("UNUSED_EXPRESSION") frame
                Box(Modifier.size(unit * W, unit * H).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            if (golf.moving || golf.sunk) return@awaitEachGesture
                            aimFrom = down.position; aimTo = down.position
                            while (true) {
                                val e = awaitPointerEvent(); val ch = e.changes.first()
                                aimTo = ch.position; ch.consume()
                                if (!ch.pressed) break
                            }
                            val d = (aimFrom!! - aimTo) / unitPx
                            aimFrom = null
                            putt(d.x * PULL, d.y * PULL)
                        }
                    }.testTag("course")) {
                    Canvas(Modifier.fillMaxSize()) {
                        val u = size.width / W
                        course(c, u, t, frame - bumpAt < 220 && golf.hitBumper >= 0, golf.hitBumper)
                        val b = Offset(golf.x * u, golf.y * u)
                        // aim: dotted arrow the way the ball will go
                        aimFrom?.let { from ->
                            val d = (from - aimTo) / unitPx * PULL; val s = minOf(MAX_SPEED, hypot(d.x, d.y))
                            if (s >= 1f) {
                                val dir = Offset(d.x, d.y) / hypot(d.x, d.y); val len = s / MAX_SPEED * u * 5f
                                val col = Color(0xFF2ECC71).copy(red = s / MAX_SPEED, green = 1f - s / MAX_SPEED * .6f)
                                drawLine(Color.White, b, b + dir * len, u * .14f, StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(u * .2f, u * .2f)))
                                val tip = b + dir * len; val side = Offset(-dir.y, dir.x)
                                drawPath(Path().apply { moveTo(tip.x + dir.x * u * .5f, tip.y + dir.y * u * .5f); lineTo(tip.x + side.x * u * .3f, tip.y + side.y * u * .3f); lineTo(tip.x - side.x * u * .3f, tip.y - side.y * u * .3f); close() }, col)
                                drawCircle(col.copy(alpha = .35f), u * (.5f + s / MAX_SPEED * .5f), b)
                            }
                        }
                        helpShot?.let { (hx, hy) ->
                            val dir = Offset(hx, hy) / hypot(hx, hy); val len = hypot(hx, hy) / MAX_SPEED * u * 5f
                            drawLine(Color(0xFFFFD54F), b, b + dir * len, u * .12f, StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(u * .15f, u * .25f), t * u * .8f))
                        }
                        if (sink.value > 0f) ball(b, u * BALL * (if (golf.sunk) sink.value else 1f), atan2(golf.vy, golf.vx), golf.moving, frame)
                    }
                    if (!golf.moving && !done) Box(Modifier.testTag("ball_${(golf.x * 100).toInt()}_${(golf.y * 100).toInt()}"))
                    if (done) Box(Modifier.fillMaxSize().testTag("sunk"))
                }
            }
            Text(if (done) "" else if (golf.strokes == 0) "Pull back anywhere and let go" else if (golf.strokes >= 2) "Need help? Tap the light bulb" else "Again! Pull back and let go",
                style = Kid.copy(fontSize = 14.sp, color = Color.White), modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp))
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(if (golf.strokes == 1) "Hole in one!" else listOf("In the hole!", "Nice putting!", "Golf star!")[golf.stars - 1])
        Stars(golf.stars)
        Text("${golf.strokes} putts · par ${c.par}", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next hole", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.course(c: Course, u: Float, t: Float, flash: Boolean, hit: Int) {
    val w = size.width; val h = size.height
    drawRect(Color(0xFF55C46A))
    for (k in 0 until 8) if (k % 2 == 0) drawRect(Color(0xFF4DB862), Offset(0f, h * k / 8f), Size(w, h / 8f))
    for (s in c.sand) {
        drawRoundRect(Color(0xFFF2D49B), Offset(s.l * u, s.t * u), Size((s.r - s.l) * u, (s.b - s.t) * u), CornerRadius(u * .5f))
        for (k in 0 until ((s.r - s.l) * (s.b - s.t) * 3).toInt()) drawCircle(Color(0xFFD9B574), u * .05f, Offset((s.l + ((k * .37f) % 1f) * (s.r - s.l)) * u, (s.t + ((k * .61f) % 1f) * (s.b - s.t)) * u))
    }
    // tee mark
    drawCircle(Color.White.copy(alpha = .35f), u * .45f, Offset(c.sx * u, c.sy * u), style = Stroke(u * .06f))
    // hole and flag
    val hc = Offset(c.hx * u, c.hy * u)
    drawCircle(Color(0xFF3B8C4A), u * HOLE * 1.3f, hc); drawCircle(Ink, u * HOLE, hc)
    drawLine(Color.White, hc, hc - Offset(0f, u * 1.6f), u * .07f)
    val wave = sin(t * 6.28f) * u * .1f
    drawPath(Path().apply { moveTo(hc.x, hc.y - u * 1.6f); quadraticTo(hc.x + u * .4f, hc.y - u * 1.45f + wave, hc.x + u * .8f, hc.y - u * 1.35f); lineTo(hc.x, hc.y - u * 1.1f); close() }, Color(0xFFFF4D6D))
    for (b in c.blocks) {
        drawRoundRect(Color(0xFF8A5530), Offset(b.l * u, b.t * u + u * .1f), Size((b.r - b.l) * u, (b.b - b.t) * u), CornerRadius(u * .2f))
        drawRoundRect(Color(0xFFC98B4F), Offset(b.l * u, b.t * u), Size((b.r - b.l) * u, (b.b - b.t) * u - u * .05f), CornerRadius(u * .2f))
    }
    for ((i, b) in c.bumpers.withIndex()) {
        val r = b.r * u * (if (flash && i == hit) 1.15f else 1f); val ct = Offset(b.x * u, b.y * u)
        drawCircle(Color(0xFFE8333F), r, ct); drawCircle(Color.White, r * .7f, ct); drawCircle(if (flash && i == hit) Color(0xFFFFD54F) else Color(0xFFE8333F), r * .45f, ct)
    }
    // the course edge
    drawRoundRect(Color(0xFF8A5530), Offset.Zero, size, CornerRadius(u * .7f), style = Stroke(u * .2f))
}

/** A golf ball with a happy face that looks the way it rolls. */
private fun DrawScope.ball(c: Offset, r: Float, dir: Float, moving: Boolean, frame: Long) {
    drawCircle(Color.Black.copy(alpha = .2f), r, c + Offset(r * .2f, r * .3f))
    drawCircle(Color.White, r, c)
    drawCircle(Color(0xFFDDDDE8), r, c, style = Stroke(r * .12f))
    val look = if (moving) Offset(kotlin.math.cos(dir), sin(dir)) * r * .2f else Offset.Zero
    for (s in listOf(-1f, 1f)) drawCircle(Ink, r * .13f, c + look + Offset(s * r * .3f, -r * .15f))
    if (moving) drawCircle(Ink, r * .13f, c + look + Offset(0f, r * .3f))
    else drawArc(Ink, 20f, 140f, false, c + Offset(-r * .3f, -r * .05f), Size(r * .6f, r * .45f), style = Stroke(r * .1f, cap = StrokeCap.Round))
}

/** Drawn logo: a ball rolling into the hole under a waving flag. */
@Composable
fun LogoGolf(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val s = size.minDimension; val u = s / 6f
        drawCircle(Color(0xFF55C46A), s * .48f, center)
        val hc = Offset(s * .62f, s * .6f)
        drawCircle(Ink, u * .45f, hc); drawLine(Color.White, hc, hc - Offset(0f, u * 2f), u * .1f)
        drawPath(Path().apply { moveTo(hc.x, hc.y - u * 2f); quadraticTo(hc.x + u * .5f, hc.y - u * 1.8f + sin(k * 6.28f) * u * .12f, hc.x + u, hc.y - u * 1.65f); lineTo(hc.x, hc.y - u * 1.3f); close() }, Color(0xFFFF4D6D))
        val roll = (k * 1.3f).coerceAtMost(1f)
        val b = Offset(s * .2f + (hc.x - s * .2f) * roll, s * .75f + (hc.y - s * .75f) * roll)
        if (roll < 1f) ball(b, u * .35f, 0f, true, 0)
    }
}
