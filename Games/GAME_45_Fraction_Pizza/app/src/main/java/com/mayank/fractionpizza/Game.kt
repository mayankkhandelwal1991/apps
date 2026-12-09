package com.mayank.fractionpizza

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val customers = listOf("🐻", "🐰", "🐱", "🐶", "🐼")

/** Which slice (0 = the one starting at 12 o'clock, going clockwise) a point is in, or -1 off the pizza. */
fun sliceAt(o: Offset, c: Offset, r: Float, slices: Int): Int {
    if (hypot(o.x - c.x, o.y - c.y) > r) return -1
    val deg = (Math.toDegrees(atan2((o.y - c.y).toDouble(), (o.x - c.x).toDouble())) + 90 + 360) % 360
    return (deg / (360.0 / slices)).toInt().coerceIn(0, slices - 1)
}

fun DrawScope.toppingAt(t: Topping, p: Offset, s: Float) {
    when (t) {
        Topping.PEPPERONI -> { drawCircle(Color(0xFFC62828), s, p); drawCircle(Color(0xFFE57373), s * .25f, p + Offset(-s * .3f, -s * .3f)); drawCircle(Color(0x55000000), s * .15f, p + Offset(s * .35f, s * .2f)) }
        Topping.MUSHROOM -> { drawArc(Color(0xFFD7CCC8), 180f, 180f, true, p - Offset(s, s * .6f), Size(s * 2, s * 1.4f)); drawRect(Color(0xFFEFEBE9), p + Offset(-s * .3f, 0f), Size(s * .6f, s * .7f)) }
        Topping.OLIVE -> { drawCircle(Color(0xFF263238), s * .7f, p); drawCircle(Color(0xFFFFCA28), s * .25f, p) }
        Topping.PEPPER -> drawArc(Color(0xFF43A047), 200f, 220f, false, p - Offset(s * .8f, s * .8f), Size(s * 1.6f, s * 1.6f), style = Stroke(s * .4f, cap = StrokeCap.Round))
        Topping.TOMATO -> { drawCircle(Color(0xFFE53935), s * .9f, p); for (k in 0 until 3) { val a = k * 2.1f; drawCircle(Color(0xFFFFCDD2), s * .2f, p + Offset(cos(a), sin(a)) * s * .45f) } }
    }
}

/** A pizza cut into [slices]; [topped] slices carry [topping]; [cutAnim] 0..1 draws the cut lines in. */
fun DrawScope.pizza(slices: Int, topped: Set<Int>, topping: Topping, cutAnim: Float = 1f, glow: Int = -1, pulse: Float = 0f) {
    val c = center; val r = size.minDimension / 2 * .95f
    drawCircle(Color(0x33000000), r, c + Offset(0f, r * .04f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFCC80), Color(0xFFE6A15C)), c, r), r, c)
    val ri = r * .86f
    drawCircle(Color(0xFFE53935), ri, c)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFE082)), c, ri), ri * .96f, c)
    for (k in 0 until 18) { val a = k * 1.7f; val d = ri * ((k * 37 % 80) / 100f); drawCircle(Color(0x33FFB300), ri * .06f, c + Offset(cos(a), sin(a)) * d) }
    val step = 360f / slices
    for (s in 0 until slices) {
        val start = -90f + s * step
        val wedge = Path().apply { moveTo(c.x, c.y); arcTo(androidx.compose.ui.geometry.Rect(c - Offset(ri, ri), Size(ri * 2, ri * 2)), start, step, false); close() }
        if (s == glow) drawPath(wedge, Color.White.copy(alpha = .25f + .2f * pulse))
        if (s in topped) clipPath(wedge) {
            val mid = Math.toRadians((start + step / 2).toDouble()).toFloat()
            val count = when { slices <= 2 -> 7; slices <= 4 -> 4; else -> 2 }
            for (k in 0 until count) {
                val along = ri * (.3f + .55f * ((k + .5f) / count))
                val spread = (step * .55f) * ((k % 3) - 1) / 2f
                val a = mid + Math.toRadians(spread.toDouble()).toFloat() * (if (slices <= 2) 1.6f else 1f)
                toppingAt(topping, c + Offset(cos(a), sin(a)) * along, ri * (if (slices >= 6) .1f else .12f))
            }
        }
    }
    if (slices > 1) for (s in 0 until slices) {
        val a = Math.toRadians((-90f + s * step).toDouble()).toFloat()
        drawLine(Color(0xFF8D5524), c, c + Offset(cos(a), sin(a)) * r * cutAnim, r * .025f, StrokeCap.Round)
    }
}

@Composable
fun PizzaGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun FracText(f: Frac, size: Int, color: Color = Ink) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${f.n}", style = Kid.copy(fontSize = size.sp, color = color))
        Box(Modifier.width((size * 1.2f).dp).height(3.dp).background(color))
        Text("${f.d}", style = Kid.copy(fontSize = size.sp, color = color))
    }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val k = remember { Kitchen(Levels.level(n, today)) }
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val cutAnim = remember { Animatable(1f) }
    val away = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "b")
    BackHandler(onBack = onLevels)

    fun ask() {
        when (val o = k.order) {
            is Order.CutAndTop -> speaker.say("I would like ${o.frac.words()} of a pizza with ${o.topping.title}. First cut the pizza into ${o.frac.d} equal slices.")
            is Order.Top -> speaker.say("Put ${o.topping.title} on ${o.frac.words()} of the pizza.")
            is Order.Compare -> speaker.say("Which pizza has more ${o.topping.title}? ${o.a.words()} or ${o.b.words()}?")
            null -> {}
        }
    }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun oops(msg: String) {
        bad = true; note = msg; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(msg)
        scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }); bad = false }
    }
    fun served(msg: String) {
        busy = true; note = null; kit.sound.play("bell"); speaker.say(msg)
        scope.launch {
            away.animateTo(1f, tween(600)); kit.sound.play("star"); delay(500)
            away.snapTo(0f); busy = false; tick++
            if (k.done) {
                if (n == Levels.DAILY) { if (k.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", k.stars) } else kit.prefs.setStars(n, k.stars)
                kit.sound.play("complete"); speaker.say("All the customers are happy!"); delay(1_600); kit.sound.play("win"); panel = true
            } else ask()
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFAB91))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "pizza_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily pizzas" else "Pizza shop $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("Order ${minOf(k.index + 1, Levels.ORDERS)} of ${Levels.ORDERS}", style = Kid.copy(color = Color(0xFFBF360C), fontSize = 14.sp), modifier = Modifier.testTag("order_${k.index}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            // the customer and the order
            @Suppress("UNUSED_EXPRESSION") tick
            val o = k.order
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 92.dp).offset(x = shake.value.dp).shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (o != null) Text(customers[o.customer % customers.size], fontSize = 46.sp, modifier = Modifier.offset(y = (bob * 3).dp))
                Spacer(Modifier.width(10.dp))
                if (!busy) Box(Modifier.testTag("ready"))
                when {
                    note != null -> Text(note!!, style = Kid.copy(fontSize = 15.sp, color = Color(0xFFD32F2F)), modifier = Modifier.weight(1f).testTag("wrong"))
                    o is Order.CutAndTop -> { FracText(o.frac, 22, Color(0xFFD84315)); Spacer(Modifier.width(10.dp))
                        Text(if (k.slices == 1) "${o.frac.words()} with ${o.topping.title}, please! Cut it into ${o.frac.d} slices first." else "Now put ${o.topping.title} on ${o.frac.n} of the ${o.frac.d} slices.",
                            style = Kid.copy(fontSize = 15.sp, color = Ink), modifier = Modifier.weight(1f).testTag("ask_${k.index}")) }
                    o is Order.Top -> { FracText(o.frac, 22, Color(0xFFD84315)); Spacer(Modifier.width(10.dp))
                        Text("${o.frac.words()} with ${o.topping.title}, please!" + if (o.cut != o.frac.d) " (It is cut into ${o.cut} slices.)" else "", style = Kid.copy(fontSize = 15.sp, color = Ink), modifier = Modifier.weight(1f).testTag("ask_${k.index}")) }
                    o is Order.Compare -> Text("Which pizza has more ${o.topping.title}?", style = Kid.copy(fontSize = 17.sp, color = Ink), modifier = Modifier.weight(1f).testTag("ask_${k.index}"))
                    else -> Text("All done!", style = Kid.copy(fontSize = 18.sp, color = Ink))
                }
            }
            // the pizza board
            @Suppress("UNUSED_EXPRESSION") tick
            Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                when (o) {
                    is Order.Compare -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        for (f in listOf(o.a, o.b)) Column(Modifier.weight(1f).shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color(0xFFFFF8E1))
                            .clickable {
                                if (busy) return@clickable
                                when (k.pick(f)) { Step.RIGHT -> served("Yes! ${f.words()} is more."); Step.WRONG -> oops("Look again! Which one has more slices with ${o.topping.title}?"); else -> {} }
                                tick++
                            }.padding(10.dp).testTag("pick_${f.n}_${f.d}"), horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) { pizza(f.d, (0 until f.n).toSet(), o.topping) }
                            FracText(f, 20)
                        }
                    }
                    null -> {}
                    else -> Box(Modifier.fillMaxSize().offset(x = (away.value * 400).dp).scale(1f - away.value * .3f), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize().aspectRatio(1f).shadow(0.dp).testTag("pizza").pointerInput(Unit) {
                            detectTapGestures { pos ->
                                if (busy) return@detectTapGestures
                                val c = Offset(size.width / 2f, size.height / 2f); val r = minOf(size.width, size.height) / 2f * .95f
                                if (k.slices == 1) { note = "First choose how many slices to cut."; kit.sound.play("tap"); tick++; return@detectTapGestures }
                                val s = sliceAt(pos, c, r, k.slices)
                                if (s >= 0 && k.toggle(s)) { kit.sound.play(if (s in k.topped) "plop" else "tap"); note = null; tick++ }
                            }
                        }) {
                            drawCircle(Color(0xFF8D6E63), size.minDimension / 2, center)
                            drawCircle(Color(0xFFA1887F), size.minDimension / 2 * .97f, center)
                            pizza(k.slices, k.topped, (o as? Order.CutAndTop)?.topping ?: (o as Order.Top).topping, cutAnim.value)
                        }
                        Box(Modifier.align(Alignment.BottomEnd).testTag("topped_${k.topped.size}_of_${k.slices}"))
                    }
                }
            }
            // controls
            @Suppress("UNUSED_EXPRESSION") tick
            when {
                o is Order.CutAndTop && k.slices == 1 -> Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("Cut into how many equal slices?", style = Kid.copy(fontSize = 15.sp, color = Ink), modifier = Modifier.padding(bottom = 6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in Levels.CUTS) Box(Modifier.weight(1f).aspectRatio(1f).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White).border(3.dp, Color(0xFFFF7043), CircleShape)
                            .clickable {
                                if (busy) return@clickable
                                when (k.cut(c)) {
                                    Step.CUT_OK -> { kit.sound.play("chop"); scope.launch { cutAnim.snapTo(0f); cutAnim.animateTo(1f, tween(600)) }; note = null; speaker.say("$c equal slices. Each one is one ${Frac(1, c).words().removePrefix("one ")}.") }
                                    Step.WRONG_CUT -> oops("We need ${o.frac.d} equal slices for ${o.frac.words()}. The bottom number tells you!")
                                    else -> {}
                                }
                                tick++
                            }.testTag("cut_$c"), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.fillMaxSize().padding(6.dp)) { pizza(c, emptySet(), Topping.PEPPERONI) }
                            Text("$c", style = Kid.copy(fontSize = 18.sp, color = Ink))
                        }
                    }
                }
                o is Order.CutAndTop || o is Order.Top -> {
                    val need = k.need
                    BigButton("Serve (${k.topped.size} of ${k.slices} slices)", p.secondary, Modifier.fillMaxWidth().padding(12.dp), emoji = "🍕", height = 58.dp, fontSize = 19, tag = "serve") {
                        if (busy) return@BigButton
                        val frac = (o as? Order.CutAndTop)?.frac ?: (o as Order.Top).frac
                        when (k.serve()) {
                            Step.SERVED -> served("Yummy! ${frac.words()}, just right.")
                            Step.WRONG_AMOUNT -> oops(if (k.topped.size > need) "Too many slices! ${frac.words()} means $need of ${k.slices}." else "Not enough! ${frac.words()} means $need of ${k.slices}.")
                            else -> {}
                        }
                        tick++
                    }
                }
                else -> Spacer(Modifier.height(80.dp))
            }
        }
        if (k.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good cooking!", "Great chef!", "Fraction master!")[k.stars - 1])
        Stars(k.stars)
        Canvas(Modifier.size(110.dp)) { pizza(8, (0 until 8).toSet(), Topping.PEPPERONI) }
        Text(if (k.mistakes == 0) "No oops!" else "${k.mistakes} oops", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next shop", p.secondary, Modifier.fillMaxWidth(), emoji = "🍕", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Shops", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a pizza with three of four slices topped and one slice pulled out. */
@Composable
fun LogoPizza(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val spin by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_200), RepeatMode.Reverse), label = "s")
    Canvas(modifier.size(140.dp)) { pizza(4, setOf(0, 1, 2), Topping.PEPPERONI, 1f, 3, spin) }
}

