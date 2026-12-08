package com.mayank.abctracing

import android.content.Context
import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.GameBackground
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF24304A)
val Crayons = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color.Unspecified) // last = rainbow
private val Rainbow = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF1EC8C8), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val letterNames = listOf("ay", "bee", "see", "dee", "ee", "eff", "jee", "aitch", "eye", "jay", "kay", "el", "em", "en", "oh", "pee", "cue", "ar",
    "ess", "tee", "you", "vee", "double you", "ex", "why", "zee")

/** What a finished glyph shows: "A is for apple!" */
fun caption(n: Int): String { val g = Alphabet.glyph(n); return if (n > 52) "${g.word.replaceFirstChar { it.uppercase() }}!" else "${g.char} is for ${g.word.lowercase()}!" }

/** What a finished glyph says (letter names spelled out so the voice says "ay", not "uh"). */
fun phrase(n: Int): String {
    val g = Alphabet.glyph(n)
    return if (n > 52) "${g.word}!" else { val name = letterNames[(n - 1) % 26]; "$name. $name is for ${g.word.lowercase()}!" }
}

/** On-device text to speech (no network). Silent if the Sound switch is off or no voice is installed. */
private class Speaker(context: Context) {
    private var ready = false
    private lateinit var tts: TextToSpeech
    init {
        tts = TextToSpeech(context.applicationContext) { ok ->
            ready = ok == TextToSpeech.SUCCESS
            if (ready) runCatching { tts.language = Locale.US; tts.setSpeechRate(.85f); tts.setPitch(1.15f) }
        }
    }
    fun say(text: String, on: Boolean) { if (ready && on) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "say") }
    fun close() { tts.stop(); tts.shutdown() }
}

private sealed interface Place { data class Pick(val tab: Int) : Place; data class Trace(val n: Int, val daily: Boolean) : Place }

@Composable
fun TracingGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    val context = LocalContext.current
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.close() } }
    val say: (String) -> Unit = { speaker.say(it, kit.prefs.sound.value) }
    var place by remember { mutableStateOf<Place>(if (daily) Place.Trace(Alphabet.daily(System.currentTimeMillis() / 86_400_000L), true) else Place.Pick(0)) }
    when (val pl = place) {
        is Place.Pick -> Picker(pl.tab, onTab = { place = Place.Pick(it) }, onPick = { place = Place.Trace(it, false) }, onBack = exit)
        is Place.Trace -> key(pl) {
            TraceScreen(pl.n, pl.daily, say, onBack = { if (pl.daily) exit() else place = Place.Pick(Alphabet.group(pl.n)) },
                onGo = { place = Place.Trace(it, false) })
        }
    }
}

// ---------------------------------------------------------------- picker

@Composable
private fun Picker(tab: Int, onTab: (Int) -> Unit, onPick: (Int) -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    val range = listOf(1..26, 27..52, 53..62)[tab]
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 48.dp, tag = "pick_back", onClick = onBack)
                Spacer(Modifier.width(10.dp))
                for ((i, label) in listOf("ABC", "abc", "123").withIndex()) {
                    val sel = i == tab
                    Box(Modifier.padding(horizontal = 4.dp).weight(1f).height(48.dp).shadow(if (sel) 6.dp else 0.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(if (sel) Color.White else Color.White.copy(alpha = .35f)).clickable { kit.sound.play("tap"); onTab(i) }.testTag("tab_$i"),
                        contentAlignment = Alignment.Center) { Text(label, style = Kid.copy(fontSize = 22.sp, color = if (sel) kit.p.primary else Color.White)) }
                }
            }
            val done = range.count { kit.prefs.stars(it) > 0 }
            Text("$done of ${range.count()} traced", style = Kid.copy(color = Color.White, fontSize = 15.sp), modifier = Modifier.align(Alignment.CenterHorizontally))
            LazyVerticalGrid(GridCells.Adaptive(78.dp), Modifier.weight(1f).testTag("grid"), contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(range.toList()) { n ->
                    val stars = kit.prefs.stars(n)
                    Column(Modifier.aspectRatio(.85f).shadow(5.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                        .background(if (stars > 0) Color.White else Color.White.copy(alpha = .85f))
                        .clickable { kit.sound.play("click"); onPick(n) }.testTag("glyph_$n"), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Text(Alphabet.glyph(n).char.toString(), style = Kid.copy(fontSize = 40.sp, fontWeight = FontWeight.Black, color = Rainbow[(n - 1) % Rainbow.size]))
                        Text("★".repeat(stars) + "☆".repeat(3 - stars), style = Kid.copy(fontSize = 13.sp, color = Color(0xFFFFB300)))
                    }
                }
            }
            kit.ads.Banner()
        }
    }
}

// ---------------------------------------------------------------- tracing

private class Spark(val id: Int, val x: Float, val y: Float, val col: Color)

@Composable
private fun TraceScreen(n: Int, daily: Boolean, say: (String) -> Unit, onBack: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val glyph = Alphabet.glyph(n)
    val tracer = remember { Tracer(glyph) }
    var tick by remember { mutableIntStateOf(0) }
    var crayon by remember { mutableIntStateOf(kit.prefs.int("crayon", 5)) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    var lastMove by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var idle by remember { mutableStateOf(false) }
    val sparks = remember { mutableStateListOf<Spark>() }
    var sid by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf(false) }
    val wobble = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    val startPulse = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val today = System.currentTimeMillis() / 86_400_000L
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_000, easing = LinearEasing)), label = "loop")
    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) { delay(400); say(if (n > 52) glyph.word else letterNames[(n - 1) % 26]) }
    LaunchedEffect(tick, finished) { idle = false; if (!finished) { delay(4_000); idle = true } }

    fun complete() {
        finished = true
        if (daily) { if (tracer.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", tracer.stars) } else kit.prefs.setStars(n, tracer.stars)
        kit.sound.play("complete")
        scope.launch {
            reveal.animateTo(1f, tween(900)); kit.sound.play("win"); say(phrase(n))
            delay(2_200); result = true
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "trace_back", onClick = onBack)
                Spacer(Modifier.width(10.dp))
                Text(if (n > 52) "${glyph.char}  ${glyph.word}" else "${glyph.char}  is for  ${glyph.word}", style = Kid.copy(color = Color.White, fontSize = 22.sp), modifier = Modifier.weight(1f))
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "speak") { say(phrase(n)) }
            }
            // crayon box
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.Center) {
                for ((i, col) in Crayons.withIndex()) {
                    val sel = i == crayon
                    Box(Modifier.padding(horizontal = 5.dp).size(if (sel) 42.dp else 34.dp).shadow(3.dp, CircleShape).clip(CircleShape)
                        .background(if (col == Color.Unspecified) androidx.compose.ui.graphics.Brush.sweepGradient(Rainbow + Rainbow.first()) else androidx.compose.ui.graphics.Brush.linearGradient(listOf(col, col)))
                        .border(if (sel) 3.dp else 0.dp, Color.White, CircleShape)
                        .clickable { kit.sound.play("tap"); crayon = i; kit.prefs.putInt("crayon", i) }.testTag("crayon_$i"))
                }
            }
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                val side = minOf(constraints.maxWidth, constraints.maxHeight).toFloat()
                val boxPx = side * .74f; val pad = (side - boxPx) / 2
                fun toLetter(o: Offset) = P((o.x - pad) / boxPx, (o.y - pad) / boxPx)
                fun toScreen(q: P) = Offset(pad + q.x * boxPx, pad + q.y * boxPx)
                val onDown by rememberUpdatedState { o: Offset ->
                    finger = o; lastMove = System.currentTimeMillis()
                    if (!tracer.down(toLetter(o))) {
                        scope.launch { startPulse.snapTo(1.8f); startPulse.animateTo(1f, spring(.35f, 300f)) }
                        kit.sound.play("hint")
                    } else kit.sound.play("tap", 1f)
                    tick++
                }
                val onMove by rememberUpdatedState { o: Offset ->
                    finger = o
                    when (tracer.move(toLetter(o))) {
                        Tracer.Event.MOVED -> { tick++; if (tracer.index % 3 == 0) kit.sound.play("tap", .8f + tracer.progress * .9f)
                            if (sid % 2 == 0) sparks += Spark(sid, o.x, o.y, if (crayon == 5) Rainbow[sid % Rainbow.size] else Crayons[crayon]); sid++ }
                        Tracer.Event.STROKE_DONE -> { tick++; kit.sound.play("pop", 1.2f); kit.sound.buzz(20)
                            repeat(6) { sparks += Spark(sid++, o.x, o.y, Rainbow[it]) } }
                        Tracer.Event.ALL_DONE -> { tick++; repeat(10) { sparks += Spark(sid++, o.x, o.y, Rainbow[it % 7]) }; complete() }
                        Tracer.Event.OFF -> { tick++; kit.sound.play("error"); kit.sound.buzz(40); scope.launch { wobble.snapTo(1f); wobble.animateTo(0f, spring(.2f, 400f)) } }
                        Tracer.Event.NONE -> {}
                    }
                }
                val sideDp = with(androidx.compose.ui.platform.LocalDensity.current) { side.toDp() }
                Box(Modifier.size(sideDp)
                    .graphicsLayer { translationX = wobble.value * 14f * sin(wobble.value * 20f) }
                    .shadow(10.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp)).background(Color(0xFFFFFDF6))
                    .pointerInput(finished) {
                        if (finished) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(); onDown(down.position)
                            while (true) {
                                val ev = awaitPointerEvent(); val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) break
                                if (ch.positionChange() != Offset.Zero) { onMove(ch.position); ch.consume() }
                            }
                            tracer.up(); finger = null; tick++
                        }
                    }.testTag("board")) {
                    Canvas(Modifier.fillMaxSize()) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        // writing lines
                        for ((k, y) in listOf(.05f, .42f, .95f).withIndex())
                            drawLine(if (k == 1) Color(0xFFFFB3C7) else Color(0xFFBFD8F5), Offset(side * .06f, pad + y * boxPx), Offset(side * .94f, pad + y * boxPx), side * .006f,
                                pathEffect = if (k == 1) PathEffect.dashPathEffect(floatArrayOf(side * .02f, side * .015f)) else null)
                        val w = boxPx * .13f
                        // guide
                        for (s in glyph.strokes) drawPath(pathOf(s.map(::toScreen)), Color(0xFFE4E8F2), style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        for (s in glyph.strokes) drawPath(pathOf(s.map(::toScreen)), Color(0xFFB7C0D6), style = Stroke(w * .1f, cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * .25f, w * .3f))))
                        // traced
                        val traced = tracer.traced()
                        var seg = 0
                        for (part in traced) for (k in 1 until part.size) {
                            val col = if (crayon == 5) Rainbow[(seg / 2) % Rainbow.size] else Crayons[crayon]
                            drawLine(col, toScreen(part[k - 1]), toScreen(part[k]), w * .85f, StrokeCap.Round); seg++
                        }
                        // finished: the letter glows rainbow
                        if (finished) for ((k, s) in glyph.strokes.withIndex())
                            drawPath(pathOf(s.map(::toScreen)), Rainbow[k % Rainbow.size].copy(alpha = reveal.value), style = Stroke(w * (.85f + .2f * reveal.value), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        // start dot + direction arrow + stroke number
                        if (!finished) {
                            val cps = tracer.checkpoints[tracer.stroke]
                            val at = toScreen(cps[tracer.index]); val nx = toScreen(cps[minOf(tracer.index + 2, cps.size - 1)])
                            drawCircle(Color(0xFF2ECC71).copy(alpha = .35f), w * .9f * startPulse.value * (1f + .15f * sin(t * 12.56f)), at)
                            drawCircle(Color(0xFF2ECC71), w * .55f, at)
                            val a = atan2(nx.y - at.y, nx.x - at.x)
                            drawPath(Path().apply {
                                moveTo(at.x + cos(a) * w * .35f, at.y + sin(a) * w * .35f)
                                lineTo(at.x + cos(a + 2.4f) * w * .28f, at.y + sin(a + 2.4f) * w * .28f); lineTo(at.x + cos(a - 2.4f) * w * .28f, at.y + sin(a - 2.4f) * w * .28f); close()
                            }, Color.White)
                            // idle hint: a star runs along the rest of the stroke
                            if (idle) { val k = (tracer.index + ((cps.size - 1 - tracer.index) * t).toInt()).coerceAtMost(cps.size - 1); drawStar(toScreen(cps[k]), w * .45f, Color(0xFFFFC233)) }
                        }
                        finger?.let { if (!finished) drawCircle((if (crayon == 5) Rainbow[(t * 7).toInt() % 7] else Crayons[crayon]).copy(alpha = .35f), w * .7f, it) }
                    }
                    for (s in sparks) key(s.id) {
                        val a = remember { Animatable(0f) }
                        LaunchedEffect(Unit) { a.animateTo(1f, tween(600)); sparks.remove(s) }
                        Canvas(Modifier.fillMaxSize()) {
                            val ang = s.id * 2.4f
                            drawStar(Offset(s.x + cos(ang) * a.value * side * .08f, s.y + sin(ang) * a.value * side * .08f - a.value * side * .04f), side * .022f * (1f - a.value * .5f), s.col.copy(alpha = 1f - a.value))
                        }
                    }
                    // the picture pops in once the letter is done
                    if (finished) Canvas(Modifier.fillMaxSize().testTag("finished")) {
                        val r = side * .14f * reveal.value
                        if (r < 2f) return@Canvas
                        val c = Offset(side * .82f, side * .2f)
                        drawCircle(Color.White, r * 1.15f, c); drawCircle(Color(0xFFFFE9A8), r * 1.15f, c, style = Stroke(r * .08f))
                        if (n > 52) drawCount(n - 53, c, r, t) else drawWord((n - 1) % 26, c, r, t)
                    }
                }
            }
            Text(when { finished -> caption(n); tracer.stroke == 0 && tracer.index == 0 -> "Start at the green dot"; else -> "Keep going! Line ${tracer.stroke + 1} of ${glyph.strokes.size}" },
                style = Kid.copy(color = Color.White, fontSize = 17.sp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp).testTag("status_${tracer.stroke}"))
        }
        if (finished) Confetti(Rainbow)
    }
    if (result) PopupPanel({}, dismissible = false) {
        Title(listOf("Good try!", "Great tracing!", "Perfect!")[tracer.stars - 1])
        Stars(tracer.stars)
        Text(caption(n), style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (!daily && n < Alphabet.COUNT)
            BigButton("Next: ${Alphabet.glyph(n + 1).char}", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Trace again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (daily) "Back" else "All letters", p.primary, Modifier.fillMaxWidth(), emoji = "🔤", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onBack() } }
    }
}

private fun pathOf(pts: List<Offset>) = Path().apply { pts.forEachIndexed { i, o -> if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) } }

/** Drawn logo: a dotted A with a rainbow half traced. */
@Composable
fun LogoAbc(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_800), RepeatMode.Restart), label = "k")
    Canvas(modifier) { drawLogo(k) }
}

private fun DrawScope.drawLogo(k: Float) {
    val s = size.minDimension
    val g = Alphabet.glyph(1)
    fun o(q: P) = Offset(s * .12f + q.x * s * .76f, s * .1f + q.y * s * .8f)
    for (st in g.strokes) drawPath(pathOf(st.map(::o)), Color.White, style = Stroke(s * .11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val total = g.strokes.sumOf { it.size }; var left = (total * k).toInt(); var seen = 0
    for (st in g.strokes) { for (i in 1 until minOf(st.size, left)) drawLine(Rainbow[(seen + i) * 7 / total], o(st[i - 1]), o(st[i]), s * .08f, StrokeCap.Round); left -= st.size; seen += st.size }
}
