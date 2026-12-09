package com.mayank.colorecho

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
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.shadow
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
val BirdColors = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))

@Composable
fun EchoGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val echo = remember { Echo(Levels.level(n, today)) }
    val lv = echo.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var listening by remember { mutableStateOf(true) }      // the birds are singing; taps wait
    var singing by remember { mutableIntStateOf(-1) }
    var shaking by remember { mutableStateOf(false) }
    var replay by remember { mutableIntStateOf(0) }          // bump to make the birds sing the round again
    var round by remember { mutableIntStateOf(1) }           // echo.shown as state, so a new round restarts the song
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val hop = remember { List(lv.birds) { Animatable(0f) } }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "loop")
    val shake by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(90), RepeatMode.Reverse), label = "shake")
    BackHandler(onBack = onLevels)

    suspend fun sing(b: Int, ms: Long) {
        singing = b; kit.sound.play("note$b"); scope.launch { hop[b].snapTo(0f); hop[b].animateTo(1f, tween((ms * .45f).toInt())); hop[b].animateTo(0f, tween((ms * .45f).toInt())) }
        delay(ms); singing = -1
    }

    LaunchedEffect(round, replay) {
        if (echo.done) return@LaunchedEffect
        listening = true
        delay(if (echo.shown == 1 && replay == 0) 900 else 700)
        if (echo.shown == 1 && replay == 0) { speaker.say("Listen to the birds, then sing it back!"); delay(1_400) }
        for (b in echo.round) { sing(b, lv.noteMs); delay(lv.noteMs / 5) }
        listening = false
    }

    fun press(b: Int) {
        if (listening || done) return
        scope.launch { hop[b].snapTo(0f); hop[b].animateTo(1f, tween(110)); hop[b].animateTo(0f, tween(140)) }
        when (echo.press(b)) {
            Press.RIGHT -> kit.sound.play("note$b")
            Press.ROUND_DONE -> { kit.sound.play("note$b"); listening = true; scope.launch { delay(350); kit.sound.play("star"); tick++; round = echo.shown } }
            Press.ALL_DONE -> {
                kit.sound.play("note$b"); done = true; listening = true; tick++
                if (n == Levels.DAILY) { if (echo.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", echo.stars) } else kit.prefs.setStars(n, echo.stars)
                scope.launch { delay(400); kit.sound.play("complete"); delay(400); kit.sound.play("win"); speaker.say("What a beautiful song!"); delay(1_600); panel = true }
            }
            Press.WRONG -> {
                kit.sound.play("error"); kit.sound.buzz(30); listening = true; shaking = true; tick++
                scope.launch { delay(600); shaking = false; speaker.say("Let's listen again."); delay(500); replay++ }
            }
            Press.IGNORED -> {}
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "echo_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Text(if (n == Levels.DAILY) "Daily song" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp), modifier = Modifier.weight(1f))
                RoundButton("🔁", p.secondary, size = 48.dp, enabled = !listening && !done, tag = "replay") { kit.sound.play("hint"); replay++ }
            }
            // song progress: one dot per note of the whole song
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp).testTag("round_${echo.shown}"), horizontalArrangement = Arrangement.Center) {
                for (i in 0 until lv.target) Box(Modifier.padding(3.dp).size(14.dp).clip(CircleShape).background(when { done || i < echo.shown - 1 -> Color(0xFFFFD54F); i == echo.shown - 1 -> Color.White; else -> Color.White.copy(alpha = .3f) }))
            }
            Text(when { done -> "Bravo!"; shaking -> "Oops!"; listening -> "Listen..."; else -> "Your turn!" }, style = Kid.copy(fontSize = 30.sp, color = Color.White),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(6.dp).testTag(when { done -> "done"; listening -> "listen"; else -> "your_turn" }))
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))) {
                Canvas(Modifier.fillMaxSize()) { scene(t) }
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                    // birds sit on two branches when there are more than three
                    val rows = if (lv.birds <= 3) listOf(0 until lv.birds) else listOf(0 until (lv.birds + 1) / 2, (lv.birds + 1) / 2 until lv.birds)
                    for (r in rows) Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (b in r) Box(Modifier.weight(1f).aspectRatio(.9f).padding(4.dp).pointerInput(b) { detectTapGestures(onPress = { press(b) }) }.testTag("bird_$b")) {
                            Canvas(Modifier.fillMaxSize()) {
                                val c = Offset(size.width / 2, size.height * .5f - hop[b].value * size.height * .12f)
                                drawLine(Color(0xFF8A5530), Offset(0f, size.height * .86f), Offset(size.width, size.height * .86f), size.height * .06f, StrokeCap.Round)
                                rotate(if (shaking) shake * 8f else sin((t * 6.28f) + b) * 3f, c) { bird(c, size.minDimension * .3f, BirdColors[b], singing == b || hop[b].value > .3f, t + b * .17f, done) }
                                if (singing == b) { val k = hop[b].value; musicNote(Offset(c.x + size.width * .3f, c.y - size.height * (.25f + k * .15f)), size.minDimension * .08f, BirdColors[b].copy(alpha = 1f)) }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Lovely song!", "Great singing!", "Super echo!")[echo.stars - 1])
        Stars(echo.stars)
        Text("${lv.target} notes" + if (echo.mistakes > 0) " · ${echo.mistakes} oops" else " · no oops!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next song", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun DrawScope.scene(t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFBDEBFF), Color(0xFFFFF3E0))))
    drawCircle(Color(0xFFFFE07A), w * .12f, Offset(w * .85f, h * .1f))
    for (k in 0..2) { val x = ((t * .5f + k * .37f) % 1f) * w * 1.3f - w * .15f; drawCircle(Color.White, w * .05f, Offset(x, h * (.08f + k * .05f))); drawCircle(Color.White, w * .065f, Offset(x + w * .06f, h * (.07f + k * .05f))) }
    for (k in 0..8) drawCircle(Color(0xFF7ED36B).copy(alpha = .5f), w * .12f, Offset(w * (k * .14f), h * 1.02f))
}

/** A round little bird. [open] = singing, [happy] = flapping wings. */
fun DrawScope.bird(c: Offset, r: Float, col: Color, open: Boolean, t: Float, happy: Boolean) {
    val dark = col.copy(red = col.red * .78f, green = col.green * .78f, blue = col.blue * .78f)
    val flap = if (happy) sin(t * 40f) * 25f else sin(t * 6.28f) * 5f
    drawPath(Path().apply { moveTo(c.x - r * .8f, c.y + r * .1f); lineTo(c.x - r * 1.35f, c.y - r * .2f); lineTo(c.x - r * 1.3f, c.y + r * .3f); close() }, dark)
    for (s in listOf(-1f, 1f)) drawLine(Color(0xFFFF8A3D), c + Offset(s * r * .25f, r * .85f), c + Offset(s * r * .25f, r * 1.15f), r * .08f, StrokeCap.Round)
    drawCircle(col, r, c)
    drawOval(Color.White.copy(alpha = .45f), Offset(c.x - r * .45f, c.y + r * .05f), Size(r * .9f, r * .75f))
    rotate(-flap, c + Offset(-r * .4f, 0f)) { drawOval(dark, Offset(c.x - r * .95f, c.y - r * .15f), Size(r * .8f, r * .5f)) }
    for (s in listOf(-1f, 1f)) { drawCircle(Color.White, r * .22f, c + Offset(s * r * .32f, -r * .3f)); drawCircle(Ink, r * .12f, c + Offset(s * r * .32f + r * .03f, -r * .28f)) }
    val beak = c + Offset(0f, -r * .02f)
    if (open) { drawPath(Path().apply { moveTo(beak.x - r * .2f, beak.y); lineTo(beak.x + r * .2f, beak.y); lineTo(beak.x, beak.y - r * .2f); close() }, Color(0xFFFF8A3D))
        drawPath(Path().apply { moveTo(beak.x - r * .18f, beak.y + r * .06f); lineTo(beak.x + r * .18f, beak.y + r * .06f); lineTo(beak.x, beak.y + r * .28f); close() }, Color(0xFFFF8A3D)) }
    else drawPath(Path().apply { moveTo(beak.x - r * .18f, beak.y); lineTo(beak.x + r * .18f, beak.y); lineTo(beak.x, beak.y + r * .22f); close() }, Color(0xFFFF8A3D))
    for (s in listOf(-1f, 1f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .12f, c + Offset(s * r * .55f, r * .05f))
    drawLine(dark, c + Offset(0f, -r * .95f), c + Offset(r * .15f, -r * 1.25f), r * .1f, StrokeCap.Round)
}

private fun DrawScope.musicNote(at: Offset, r: Float, col: Color) {
    drawOval(col, Offset(at.x - r, at.y - r * .7f), Size(r * 2f, r * 1.4f))
    drawLine(col, at + Offset(r * .9f, 0f), at + Offset(r * .9f, -r * 3f), r * .35f)
    drawLine(col, at + Offset(r * .9f, -r * 3f), at + Offset(r * 2f, -r * 2.3f), r * .45f, StrokeCap.Round)
}

/** Drawn logo: three birds singing in turn. */
@Composable
fun LogoEcho(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 3f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val s = size.minDimension
        drawLine(Color(0xFF8A5530), Offset(0f, s * .72f), Offset(s, s * .72f), s * .04f, StrokeCap.Round)
        for (b in 0..2) { val on = k.toInt() == b; bird(Offset(s * (.2f + b * .3f), s * (.55f - if (on) .06f else 0f)), s * .13f, BirdColors[b], on, k, false) }
    }
}
