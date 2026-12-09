package com.mayank.weathermaker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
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
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val RainbowCols = listOf(Color(0xFFE53935), Color(0xFFFF9800), Color(0xFFFFEB3B), Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFF3F51B5), Color(0xFF9C27B0))

private fun DrawScope.cloud(c: Offset, s: Float, col: Color) {
    drawCircle(col, s * .5f, c + Offset(-s * .45f, s * .1f)); drawCircle(col, s * .65f, c + Offset(0f, -s * .15f))
    drawCircle(col, s * .5f, c + Offset(s * .5f, s * .1f)); drawRoundRect(col, c + Offset(-s * .9f, 0f), Size(s * 1.8f, s * .55f), androidx.compose.ui.geometry.CornerRadius(s * .27f))
}

/**
 * The whole weather scene for [d] and its [w] (both may be mid-change). [t] runs 0..1 forever and drives rain, snow,
 * drifting clouds, the swaying tree and the lightning.
 */
fun DrawScope.scene(d: Dials, w: Weather, t: Float, heat: Float, clouds: Float, wind: Float) {
    val W = size.width; val H = size.height
    val dark = when (w) { Weather.STORM -> .7f; Weather.RAIN, Weather.SNOW -> .4f; else -> clouds / 4f * .25f }
    val warm = heat / 4f
    val top = lerp(lerp(Color(0xFF90CAF9), Color(0xFF29B6F6), warm), Color(0xFF37474F), dark)
    val bottom = lerp(lerp(Color(0xFFE3F2FD), Color(0xFFFFF59D), warm), Color(0xFF78909C), dark)
    drawRect(Brush.verticalGradient(listOf(top, bottom), 0f, H * .75f))
    // sun: bigger and redder when hot, hidden behind thick cloud
    val sunC = Offset(W * .78f, H * .2f); val sunR = W * (.07f + .03f * warm)
    val sunAlpha = (1f - (clouds / 4f) * .8f).coerceIn(.15f, 1f)
    rotate(t * 360f, sunC) { for (k in 0 until 12) { val a = k * PI.toFloat() / 6; drawLine(Color(0xFFFFC107).copy(alpha = sunAlpha), sunC + Offset(kotlin.math.cos(a), sin(a)) * sunR * 1.25f, sunC + Offset(kotlin.math.cos(a), sin(a)) * sunR * 1.6f, W * .012f, StrokeCap.Round) } }
    drawCircle(lerp(Color(0xFFFFEB3B), Color(0xFFFF7043), warm).copy(alpha = sunAlpha), sunR, sunC)
    // rainbow
    if (w == Weather.RAINBOW) for ((i, c) in RainbowCols.withIndex()) {
        val r = W * (.62f - i * .035f)
        drawArc(c.copy(alpha = .75f), 180f, 180f, false, Offset(W * .45f - r, H * .78f - r), Size(r * 2, r * 2), style = Stroke(W * .035f))
    }
    // lightning every second or so in a storm
    if (w == Weather.STORM && (t * 3f % 1f) < .08f) {
        drawRect(Color.White.copy(alpha = .35f))
        val bolt = Path().apply { moveTo(W * .42f, H * .2f); lineTo(W * .36f, H * .42f); lineTo(W * .44f, H * .42f); lineTo(W * .38f, H * .66f); lineTo(W * .52f, H * .36f); lineTo(W * .44f, H * .36f); lineTo(W * .5f, H * .2f); close() }
        drawPath(bolt, Color(0xFFFFF59D))
    }
    // ground: green, or snowy white
    val snowy = w == Weather.SNOW
    drawRect(if (snowy) Color(0xFFF5F5F5) else lerp(Color(0xFF8BC34A), Color(0xFFC5E1A5), warm * .4f), Offset(0f, H * .75f), Size(W, H * .25f))
    // a house
    val hx = W * .14f; val hy = H * .75f; val hw = W * .2f
    drawRect(Color(0xFFFFCC80), Offset(hx, hy - hw * .8f), Size(hw, hw * .8f))
    drawPath(Path().apply { moveTo(hx - hw * .12f, hy - hw * .8f); lineTo(hx + hw / 2, hy - hw * 1.35f); lineTo(hx + hw * 1.12f, hy - hw * .8f); close() }, if (snowy) Color.White else Color(0xFFD84315))
    drawRect(Color(0xFF6D4C41), Offset(hx + hw * .4f, hy - hw * .42f), Size(hw * .22f, hw * .42f))
    drawRect(if (dark > .3f) Color(0xFFFFEE58) else Color(0xFF81D4FA), Offset(hx + hw * .08f, hy - hw * .65f), Size(hw * .22f, hw * .2f))
    // a tree that bends in the wind
    val tx = W * .62f; val bend = wind / 4f * W * .06f * (1f + .3f * sin(t * 2 * PI.toFloat() * 4))
    drawLine(Color(0xFF6D4C41), Offset(tx, hy), Offset(tx + bend * .5f, hy - H * .16f), W * .03f, StrokeCap.Round)
    val leaf = if (snowy) Color(0xFFE0E0E0) else Color(0xFF388E3C)
    drawCircle(leaf, W * .08f, Offset(tx + bend, hy - H * .22f)); drawCircle(leaf, W * .06f, Offset(tx + bend * .8f - W * .05f, hy - H * .17f)); drawCircle(leaf, W * .06f, Offset(tx + bend * .8f + W * .05f, hy - H * .17f))
    // clouds drift with the wind
    val n = clouds.toInt().coerceAtLeast(if (clouds > 0f) 1 else 0)
    val cloudCol = when (w) { Weather.STORM -> Color(0xFF455A64); Weather.RAIN, Weather.SNOW -> Color(0xFF90A4AE); else -> Color.White }
    val speed = .05f + wind / 4f * .5f
    for (i in 0 until n) {
        val x = ((i * .29f + t * speed * (1 + i % 2)) % 1.2f) * W * 1.1f - W * .1f
        cloud(Offset(x, H * (.12f + (i % 3) * .07f)), W * (.1f + .015f * i), cloudCol.copy(alpha = .95f))
    }
    // rain or snow
    if (w == Weather.RAIN || w == Weather.STORM || w == Weather.RAINBOW) {
        val drops = if (w == Weather.RAINBOW) 18 else 60
        for (i in 0 until drops) {
            val x0 = (i * 0.61803f % 1f) * W; val y = ((i * .37f + t * 3f) % 1f) * H * .75f
            val slant = wind / 4f * W * .04f
            drawLine(Color(0xFFBBDEFB).copy(alpha = .8f), Offset(x0 + slant * (y / H), y), Offset(x0 + slant * (y / H) + slant * .3f, y + H * .035f), W * .006f, StrokeCap.Round)
        }
    }
    if (snowy) for (i in 0 until 50) {
        val x = ((i * .618f + sin((t * 2 + i) * PI.toFloat()) * .02f) % 1f) * W; val y = ((i * .41f + t) % 1f) * H * .78f
        drawCircle(Color.White, W * (.006f + (i % 3) * .003f), Offset(x, y))
    }
    // wind lines
    if (wind >= 2.5f) for (i in 0 until 4) {
        val y = H * (.35f + i * .08f); val x = ((t * 1.6f + i * .3f) % 1.3f) * W - W * .2f
        drawArc(Color.White.copy(alpha = .7f), 200f, 140f, false, Offset(x, y), Size(W * .2f, H * .05f), style = Stroke(W * .008f, cap = StrokeCap.Round))
    }
    // fog bands
    if (w == Weather.FOG) for (i in 0 until 4) {
        val x = sin((t + i * .25f) * 2 * PI.toFloat()) * W * .05f
        drawRoundRect(Color.White.copy(alpha = .45f), Offset(x - W * .1f, H * (.4f + i * .1f)), Size(W * 1.2f, H * .09f), androidx.compose.ui.geometry.CornerRadius(H * .045f))
    }
}

@Composable
fun WeatherGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Dial(name: String, icon: String, value: Int, color: Color, enabled: Boolean, onSet: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 24.sp, modifier = Modifier.width(36.dp))
        Text(name, style = Kid.copy(fontSize = 13.sp, color = Ink), modifier = Modifier.width(56.dp))
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom) {
            for (v in 0..Sky.MAX) {
                val on = v <= value
                Box(Modifier.weight(1f).height((18 + v * 6).dp).clip(RoundedCornerShape(8.dp))
                    .background(if (on) color else Color(0x22000000)).border(2.dp, if (v == value) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
                    .clickable(enabled = enabled) { onSet(v) }.testTag("${name.lowercase()}_$v"))
            }
        }
    }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val s = remember { Studio(Levels.level(n, today)) }
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }      // red note until the child does something new (note cleared)
    var panel by remember { mutableStateOf(false) }
    var shownWeather by remember { mutableStateOf<Weather?>(null) }      // the finished task's weather, kept during the finish
    var shownDials by remember { mutableStateOf<Dials?>(null) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing)), label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "b")
    @Suppress("UNUSED_EXPRESSION") tick
    val dials = s.dials
    val wear = s.task as? Task.Wear
    val sceneDials = shownDials ?: wear?.let { Studio.recipe(it.weather) } ?: dials
    val sceneWeather = shownWeather ?: wear?.weather ?: s.weather
    val heat by animateFloatAsState(sceneDials.heat.toFloat(), tween(500), label = "h")
    val clouds by animateFloatAsState(sceneDials.clouds.toFloat(), tween(500), label = "c")
    val wind by animateFloatAsState(sceneDials.wind.toFloat(), tween(500), label = "w")
    BackHandler(onBack = onLevels)

    fun ask() {
        when (val task = s.task) {
            is Task.Make -> speaker.say("Make it ${task.target.title}! Use the sun, cloud and wind dials.")
            is Task.Wear -> speaker.say("It is ${task.weather.title} outside. What should you take?")
            null -> {}
        }
    }
    LaunchedEffect(Unit) { delay(400); ask() }

    fun oops(msg: String) {
        bad = true; note = msg; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(msg)
        scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) }
    }
    fun right(msg: String, keep: Weather, keepDials: Dials) {
        busy = true; note = msg; shownWeather = keep; shownDials = keepDials; kit.sound.play("chime"); kit.sound.play("star"); speaker.say(msg)
        scope.launch {
            delay(2_800)
            shownWeather = null; shownDials = null; note = null; bad = false; busy = false; tick++
            if (s.done) {
                if (n == Levels.DAILY) { if (s.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", s.stars) } else kit.prefs.setStars(n, s.stars)
                kit.sound.play("complete"); speaker.say("You are a weather wizard!"); delay(1_400); kit.sound.play("win"); panel = true
            } else ask()
        }
    }
    fun setDial(h: Int = dials.heat, c: Int = dials.clouds, w: Int = dials.wind) {
        if (busy) return
        val before = s.weather
        s.set(h, c, w); note = null; bad = false; tick++
        val after = s.weather
        kit.sound.play(when { after == Weather.STORM && before != after -> "thunder"; after == Weather.RAIN && before != after -> "rain"; w != dials.wind -> "wind"; else -> "tap" })
    }

    Box(Modifier.fillMaxSize().background(Color(0xFFE1F5FE))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "weather_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily weather" else "Weather studio $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("Job ${minOf(s.index + 1, Levels.TASKS)} of ${Levels.TASKS}", style = Kid.copy(color = Color(0xFF0277BD), fontSize = 14.sp), modifier = Modifier.testTag("task_${s.index}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            // the order card
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(60.dp).offset(x = shake.value.dp).shadow(5.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!busy && !s.done) Box(Modifier.testTag("ready"))
                val task = s.task
                if (note == null && task is Task.Make) Text(task.target.emoji, fontSize = 34.sp, modifier = Modifier.offset(y = (bob * 2).dp))
                Spacer(Modifier.width(8.dp))
                Text(note ?: when (task) { is Task.Make -> "Make it ${task.target.title}!"; is Task.Wear -> "It is ${task.weather.title}. What should you take?"; null -> "All done!" },
                    style = Kid.copy(fontSize = 15.sp, color = if (bad) Color(0xFFD32F2F) else Ink), modifier = Modifier.weight(1f).testTag(if (bad) "wrong" else "ask"))
            }
            // the scene
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp).shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).testTag("scene")) {
                Canvas(Modifier.fillMaxSize()) { scene(sceneDials, sceneWeather, t, heat, clouds, wind) }
                Box(Modifier.align(Alignment.TopStart).padding(10.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .85f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("${sceneWeather.emoji} ${sceneWeather.title}", style = Kid.copy(fontSize = 15.sp, color = Ink), modifier = Modifier.testTag("now_${sceneWeather.name}"))
                }
            }
            // controls
            @Suppress("UNUSED_EXPRESSION") tick
            when (val task = s.task) {
                is Task.Make -> Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                    Dial("Sun", "🌡️", dials.heat, Color(0xFFFF7043), !busy) { setDial(h = it) }
                    Dial("Clouds", "☁️", dials.clouds, Color(0xFF78909C), !busy) { setDial(c = it) }
                    Dial("Wind", "🌬️", dials.wind, Color(0xFF26C6DA), !busy) { setDial(w = it) }
                    BigButton("Make the weather!", p.secondary, Modifier.fillMaxWidth().padding(vertical = 8.dp), emoji = "✨", height = 54.dp, fontSize = 19, tag = "check") {
                        if (busy) return@BigButton
                        val made = s.weather; val madeDials = s.dials
                        when (s.check()) {
                            Check.RIGHT -> right("Yes, ${task.target.title}! ${task.target.fact}", made, madeDials)
                            Check.WRONG -> oops("That is ${made.title}, not ${task.target.title}. ${task.target.needs}")
                            else -> {}
                        }
                        tick++
                    }
                }
                is Task.Wear -> Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (g in task.options) Column(Modifier.weight(1f).aspectRatio(.8f).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                        .clickable(enabled = !busy) {
                            when (s.wear(g)) {
                                Check.RIGHT -> right("Good thinking! Take ${g.title}.", task.weather, Studio.recipe(task.weather))
                                Check.WRONG -> oops("Hmm, ${g.title} is for ${g.goodFor.title} weather. It is ${task.weather.title} today!")
                                else -> {}
                            }
                            tick++
                        }.padding(8.dp).testTag("gear_${g.name}"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(g.emoji, fontSize = 46.sp); Text(g.title, style = Kid.copy(fontSize = 12.sp, color = Ink), textAlign = TextAlign.Center)
                    }
                }
                null -> Spacer(Modifier.height(170.dp))
            }
        }
        if (panel) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good forecasting!", "Weather maker!", "Weather wizard!")[s.stars - 1])
        Stars(s.stars)
        Text("🌈", fontSize = 44.sp)
        Text(if (s.mistakes == 0) "No oops!" else "${s.mistakes} oops", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next studio", p.secondary, Modifier.fillMaxWidth(), emoji = "⛅", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Studios", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a little rainbow scene. */
@Composable
fun LogoWeather(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing)), label = "t")
    Canvas(modifier.size(170.dp, 130.dp).clip(RoundedCornerShape(20.dp))) { scene(Dials(4, 2, 1), Weather.RAINBOW, t, 4f, 2f, 1f) }
}

