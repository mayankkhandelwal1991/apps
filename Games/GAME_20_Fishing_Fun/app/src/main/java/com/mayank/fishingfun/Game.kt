package com.mayank.fishingfun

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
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
val FishColors = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))
private const val TOP = .2f      // water starts at 20 % of the pond height
private const val LANES = 5

@Composable
fun FishingGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

private class Hooked(val fish: Fish, val x: Float, val y: Float, val kind: Catch)

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val pond = remember { Pond(Levels.level(n, today)) }
    val lv = pond.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var hooked by remember { mutableStateOf<Hooked?>(null) }
    val line = remember { Animatable(0f) }          // 0 up, 1 at the fish, back to 0
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(30_000, easing = LinearEasing)), label = "swim")
    val wave by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_200, easing = LinearEasing)), label = "wave")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "bob")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Catch " + lv.wants.joinToString(" and ") { it.words() } + "!") }

    fun cast(f: Fish, x: Float, y: Float) {
        if (hooked != null || done) return
        val res = pond.catch(f.id)
        hooked = Hooked(f, x, y, res); tick++
        kit.sound.play("click", 1.3f)
        scope.launch {
            line.snapTo(0f); line.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
            when (res) {
                Catch.GOOD -> {
                    kit.sound.play("pop"); kit.sound.buzz(25)
                    line.animateTo(0f, tween(650, easing = FastOutSlowInEasing)); kit.sound.play("star", 1f + pond.got.sum() * .05f)
                    val left = lv.wants.indices.sumOf { pond.left(it) }
                    if (left > 0) speaker.say(lv.wants.indices.firstOrNull { pond.left(it) > 0 && lv.wants[it].matches(f) }?.let { "${pond.left(it)} more!" } ?: "Got one!")
                }
                Catch.NOT_NEEDED -> { kit.sound.play("error", 1.2f); speaker.say("Not this one. Splash!"); line.animateTo(0f, tween(450)) }
                Catch.BOOT -> { kit.sound.play("tap", .6f); speaker.say("An old boot! Silly!"); line.animateTo(0f, tween(800)) }
                Catch.NONE -> line.snapTo(0f)
            }
            hooked = null; tick++
            if (pond.done && !done) {
                done = true
                if (n == Levels.DAILY) { if (pond.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", pond.stars) } else kit.prefs.setStars(n, pond.stars)
                kit.sound.play("complete"); delay(500); kit.sound.play("win"); speaker.say("Great fishing!"); delay(1_600); panel = true
            }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "fish_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Text(if (n == Levels.DAILY) "Daily catch" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp), modifier = Modifier.weight(1f))
            }
            // the order card
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                for ((i, w) in lv.wants.withIndex()) {
                    val left = pond.left(i)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("want_${i}_$left")) {
                        Canvas(Modifier.size(56.dp, 40.dp)) {
                            val sample = Fish(-1, w.color ?: -1, w.pattern ?: Pattern.PLAIN, w.big ?: true, 0, 0f, 0f, 1)
                            drawFish(sample, Offset(size.width / 2, size.height / 2), size.width * (if (w.big == false) .3f else .42f), 0f, any = w.color == null)
                        }
                        Text(if (left <= 0) "✔" else "×$left", style = Kid.copy(fontSize = 20.sp, color = if (left <= 0) Color(0xFF2ECC71) else Ink))
                    }
                }
            }
            // the pond
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))) {
                @Suppress("UNUSED_EXPRESSION") tick
                val W = constraints.maxWidth.toFloat(); val H = constraints.maxHeight.toFloat()
                val dens = LocalDensity.current
                fun laneY(l: Int) = H * (TOP + (1 - TOP) * (l + .55f) / LANES)
                val rodTip = Offset(W * .5f + W * .2f, H * TOP * .25f)
                Canvas(Modifier.fillMaxSize()) { pondArt(wave, bob, pond.got.sum()) }
                for (f in pond.fish.toList()) if (hooked?.fish?.id != f.id) key(f.id) {
                    val r = fishR(f, W)
                    val x = f.x(t) * (W + 2 * r) - r; val y = laneY(f.lane) + sin((t * 40 + f.phase * 6.28f)) * H * .01f
                    val sz: Dp = with(dens) { (r * 2.4f).toDp() }
                    Box(Modifier.offset { androidx.compose.ui.unit.IntOffset((x - r * 1.2f).toInt(), (y - r * 1.2f).toInt()) }.size(sz)
                        .clickable(remember { MutableInteractionSource() }, null) { cast(f, x, y) }.testTag("fish_${f.id}")) {
                        Canvas(Modifier.fillMaxSize()) { drawFish(f, center, r, wave) }
                    }
                }
                // line, hook and whatever is on it
                Canvas(Modifier.fillMaxSize()) {
                    val h = hooked
                    val end = if (h == null) rodTip + Offset(0f, H * .08f) else Offset(rodTip.x + (h.x - rodTip.x) * line.value, rodTip.y + (h.y - rodTip.y) * line.value)
                    drawLine(Color.White.copy(alpha = .9f), rodTip, end, 3f)
                    drawArc(Color(0xFF9AA5B8), 0f, 180f, false, end - Offset(10f, 0f), Size(20f, 22f), style = Stroke(5f, cap = StrokeCap.Round))
                    if (h != null && line.value > 0f) when (h.kind) {
                        Catch.GOOD -> if (line.targetValue == 0f) rotate(-70f, end + Offset(0f, fishR(h.fish, W))) { drawFish(h.fish, end + Offset(0f, fishR(h.fish, W)), fishR(h.fish, W), wave * 3) }
                        Catch.BOOT -> if (line.targetValue == 0f) boot(end + Offset(0f, W * .05f), W * .06f)
                        Catch.NOT_NEEDED -> { drawFish(h.fish, Offset(h.x, h.y), fishR(h.fish, W), wave * 3)
                            if (line.targetValue == 0f) for (k in 0..5) drawCircle(Color.White.copy(alpha = line.value), W * .012f, Offset(h.x + (k - 2.5f) * W * .03f, h.y - W * .06f * (1 - line.value) - (k % 2) * W * .02f)) }
                        Catch.NONE -> {}
                    }
                }
                if (done) Box(Modifier.fillMaxSize().testTag("caught_all"))
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Nice catch!", "Great fishing!", "Super angler!")[pond.stars - 1])
        Stars(pond.stars)
        Text(if (pond.mistakes == 0) "Every catch was right!" else "${pond.mistakes} splash${if (pond.mistakes > 1) "es" else ""}", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next pond", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun fishR(f: Fish, w: Float) = w * (if (f.boot) .065f else if (f.big) .085f else .058f)

private fun DrawScope.pondArt(wave: Float, bob: Float, caught: Int) {
    val w = size.width; val h = size.height; val top = h * TOP
    drawRect(Brush.verticalGradient(listOf(Color(0xFFBFE9FF), Color(0xFFE9F8FF)), 0f, top))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF1E6FB8)), top, h), Offset(0f, top), Size(w, h - top))
    // waves on the surface
    val pth = Path().apply { moveTo(0f, top); var x = -w * .1f * wave; while (x < w) { quadraticTo(x + w * .05f, top - h * .012f, x + w * .1f, top); x += w * .1f }; lineTo(w, top + 6f); lineTo(0f, top + 6f); close() }
    drawPath(pth, Color(0xFF7FD6FF))
    // light rays and bubbles
    for (k in 0..3) drawPath(Path().apply { moveTo(w * (.1f + k * .25f), top); lineTo(w * (.18f + k * .25f), top); lineTo(w * (.05f + k * .25f), h); lineTo(w * (-.05f + k * .25f), h); close() }, Color.White.copy(alpha = .06f))
    for (k in 0..9) { val y = h - ((wave + k * .1f) % 1f) * (h - top); drawCircle(Color.White.copy(alpha = .5f), w * .008f, Offset(w * ((k * .37f) % 1f), y), style = Stroke(2f)) }
    // weeds and sand
    drawRect(Color(0xFFF2D49B), Offset(0f, h * .95f), Size(w, h * .05f))
    for (k in 0..6) { val x = w * (.05f + k * .15f); val sway = sin((wave * 6.28f) + k) * w * .015f
        drawPath(Path().apply { moveTo(x, h); quadraticTo(x + sway, h * .88f, x - sway, h * .8f); quadraticTo(x + w * .01f, h * .88f, x + w * .02f, h) ; close() }, Color(0xFF2E9E5B)) }
    // the boat with a little bear fisher
    val bx = w * .5f; val by = top + bob * h * .006f
    drawPath(Path().apply { moveTo(bx - w * .2f, by - h * .03f); lineTo(bx + w * .2f, by - h * .03f); lineTo(bx + w * .14f, by + h * .02f); lineTo(bx - w * .14f, by + h * .02f); close() }, Color(0xFFE8333F))
    drawRect(Color.White, Offset(bx - w * .2f, by - h * .03f), Size(w * .4f, h * .008f))
    val bear = Offset(bx - w * .02f, by - h * .065f)
    drawCircle(Color(0xFFC98B55), w * .045f, bear + Offset(0f, h * .015f)); drawCircle(Color(0xFFC98B55), w * .04f, bear - Offset(0f, h * .03f))
    for (s in listOf(-1f, 1f)) drawCircle(Color(0xFFC98B55), w * .015f, bear + Offset(s * w * .03f, -h * .055f))
    drawCircle(Ink, w * .006f, bear + Offset(w * .012f, -h * .035f)); drawCircle(Ink, w * .006f, bear + Offset(-w * .012f, -h * .035f))
    drawArc(Ink, 20f, 140f, false, bear + Offset(-w * .012f, -h * .028f), Size(w * .024f, w * .015f), style = Stroke(2.5f))
    drawLine(Color(0xFF8A5530), bear + Offset(w * .03f, 0f), Offset(w * .7f, h * TOP * .25f), w * .01f, StrokeCap.Round)
    // bucket count
    drawRoundRect(Color(0xFF9AA5B8), Offset(bx - w * .17f, by - h * .06f), Size(w * .07f, h * .035f), CornerRadius(w * .01f))
    for (k in 0 until minOf(caught, 5)) drawCircle(FishColors[k % 6], w * .01f, Offset(bx - w * .155f + k * w * .01f, by - h * .062f))
}

/** A fish facing its swimming direction ([f.dir]); [any] = colour not part of the order (drawn grey). */
fun DrawScope.drawFish(f: Fish, c: Offset, r: Float, wave: Float, any: Boolean = false) {
    if (f.boot) { boot(c, r); return }
    val col = if (any || f.color < 0) Color(0xFFB9B3C9) else FishColors[f.color]
    val dark = col.copy(red = col.red * .75f, green = col.green * .75f, blue = col.blue * .75f)
    scale(if (f.dir < 0) -1f else 1f, 1f, c) {
        val wag = sin(wave * 12.56f) * r * .12f
        drawPath(Path().apply { moveTo(c.x - r * .7f, c.y); lineTo(c.x - r * 1.25f, c.y - r * .5f + wag); lineTo(c.x - r * 1.15f, c.y + wag * .3f); lineTo(c.x - r * 1.25f, c.y + r * .5f + wag); close() }, dark)
        drawPath(Path().apply { moveTo(c.x - r * .2f, c.y - r * .5f); quadraticTo(c.x, c.y - r * .95f, c.x + r * .3f, c.y - r * .5f); close() }, dark)
        val body = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c.x - r, c.y - r * .6f, c.x + r, c.y + r * .6f)) }
        drawPath(body, col)
        clipPath(body) {
            when (f.pattern) {
                Pattern.STRIPES -> for (k in 0..2) drawRect(Color.White.copy(alpha = .75f), Offset(c.x - r * (.5f - k * .4f), c.y - r), Size(r * .16f, r * 2))
                Pattern.SPOTS -> for ((x, y) in listOf(-.4f to -.2f, 0f to .2f, .1f to -.3f, -.6f to .25f, .4f to .15f)) drawCircle(Color.White.copy(alpha = .8f), r * .11f, Offset(c.x + x * r, c.y + y * r))
                Pattern.PLAIN -> drawOval(Color.White.copy(alpha = .25f), Offset(c.x - r * .5f, c.y - r * .45f), Size(r * 1.1f, r * .35f))
            }
        }
        drawCircle(Color.White, r * .2f, Offset(c.x + r * .5f, c.y - r * .12f)); drawCircle(Ink, r * .1f, Offset(c.x + r * .55f, c.y - r * .12f))
        drawArc(Ink, 20f, 120f, false, Offset(c.x + r * .62f, c.y + r * .02f), Size(r * .25f, r * .18f), style = Stroke(r * .06f, cap = StrokeCap.Round))
        drawOval(dark, Offset(c.x - r * .1f, c.y + r * .05f), Size(r * .35f, r * .2f))
    }
}

private fun DrawScope.boot(c: Offset, r: Float) {
    drawRoundRect(Color(0xFF8A5530), Offset(c.x - r * .5f, c.y - r), Size(r * .7f, r * 1.4f), CornerRadius(r * .15f))
    drawRoundRect(Color(0xFF8A5530), Offset(c.x - r * .5f, c.y + r * .05f), Size(r * 1.3f, r * .55f), CornerRadius(r * .25f))
    drawRect(Color(0xFF6E4325), Offset(c.x - r * .5f, c.y + r * .5f), Size(r * 1.25f, r * .12f))
    for (k in 0..2) drawLine(Color(0xFFFFE07A), Offset(c.x - r * .4f, c.y - r * (.7f - k * .25f)), Offset(c.x + r * .1f, c.y - r * (.6f - k * .25f)), r * .06f)
    drawLine(Color(0xFF3CB45A), Offset(c.x - r * .2f, c.y - r), Offset(c.x - r * .35f, c.y - r * 1.4f), r * .08f, StrokeCap.Round)
}

/** Drawn logo: three fish swimming around a hook. */
@Composable
fun LogoFishing(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val s = size.minDimension
        drawCircle(Color(0xFF4FC3F7), s * .46f, center)
        drawLine(Color.White, Offset(center.x, 0f), Offset(center.x, center.y), 3f)
        drawArc(Color(0xFF9AA5B8), 0f, 180f, false, Offset(center.x - s * .04f, center.y - s * .02f), Size(s * .08f, s * .09f), style = Stroke(s * .02f, cap = StrokeCap.Round))
        drawFish(Fish(0, 0, Pattern.STRIPES, true, 0, 0f, 0f, 1), center + Offset(-s * .2f, s * .22f), s * .14f, k)
        drawFish(Fish(1, 1, Pattern.SPOTS, false, 0, 0f, 0f, -1), center + Offset(s * .22f, s * .05f), s * .1f, k)
        drawFish(Fish(2, 3, Pattern.PLAIN, false, 0, 0f, 0f, 1), center + Offset(s * .05f, s * .32f), s * .08f, k)
    }
}
