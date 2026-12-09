package com.mayank.coinshop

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

/** A shiny coin: silver for 1 and 2, gold for 5 and 10, with its number. */
fun DrawScope.coin(value: Int, tm: TextMeasurer) {
    val r = size.minDimension / 2; val c = center
    val gold = value >= 5
    val (light, mid, dark) = if (gold) Triple(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFB8860B)) else Triple(Color(0xFFF5F5F5), Color(0xFFBDBDBD), Color(0xFF757575))
    drawCircle(dark, r, c + Offset(0f, r * .06f))
    drawCircle(Brush.radialGradient(listOf(light, mid), c - Offset(r * .3f, r * .3f), r * 1.3f), r * .96f, c)
    drawCircle(dark.copy(alpha = .6f), r * .78f, c, style = Stroke(r * .05f))
    for (k in 0 until 24) { val a = k * Math.PI.toFloat() / 12; drawCircle(dark.copy(alpha = .35f), r * .035f, c + Offset(kotlin.math.cos(a), sin(a)) * r * .88f) }
    val res = tm.measure("$value", TextStyle(fontSize = (r * (if (value >= 10) .8f else .95f) / density).sp, fontWeight = FontWeight.Black, color = dark))
    drawText(res, topLeft = c - Offset(res.size.width / 2f, res.size.height / 2f))
    drawArc(Color.White.copy(alpha = .5f), 200f, 60f, false, c - Offset(r * .7f, r * .7f), Size(r * 1.4f, r * 1.4f), style = Stroke(r * .08f))
}

@Composable
fun Coin(value: Int, size: Dp, tm: TextMeasurer, modifier: Modifier = Modifier) { Canvas(modifier.size(size)) { coin(value, tm) } }

/** The shop front: striped awning and shelves. */
fun DrawScope.shopFront(t: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2))))
    // awning
    val stripes = 8; val sw = w / stripes
    for (k in 0 until stripes) {
        val col = if (k % 2 == 0) Color(0xFFE53935) else Color.White
        drawRect(col, Offset(k * sw, 0f), Size(sw, h * .14f))
        drawPath(Path().apply { moveTo(k * sw, h * .14f); quadraticBezierTo(k * sw + sw / 2, h * (.2f + .005f * sin(t * 2 + k)), k * sw + sw, h * .14f); close() }, col)
    }
    // shelves
    for (k in 0..1) drawRect(Color(0xFF8D6E63), Offset(w * .04f, h * (.42f + k * .22f)), Size(w * .92f, h * .025f))
}

@Composable
fun ShopGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val shop = remember { Shop(Levels.level(n, today)) }
    val lv = shop.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    val tm = rememberTextMeasurer()
    var tick by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }      // red note until the child does something new (note cleared)
    var happy by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val hop = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val slide = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "b")
    BackHandler(onBack = onLevels)

    fun ask() {
        val o = shop.current ?: return
        speaker.say(if (o.mode == Mode.PAY) "${o.customer.title} wants to buy the ${o.item.title}. It costs ${o.price}. Put ${o.price} on the counter."
        else "${o.customer.title} buys the ${o.item.title} for ${o.price}, and pays with ${o.given}. Give ${o.change} back as change.")
    }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun give() {
        if (happy) return
        val o = shop.current ?: return
        when (shop.hand()) {
            Pay.RIGHT, Pay.DONE -> {
                happy = true; note = null; bad = false; kit.sound.play("till"); kit.sound.buzz(20)
                speaker.say(if (o.mode == Mode.PAY) "Thank you! Here is your ${o.item.title}." else "Thank you for my change!")
                scope.launch {
                    launch { slide.snapTo(0f); slide.animateTo(1f, tween(700)) }
                    repeat(2) { hop.animateTo(1f, tween(160)); hop.animateTo(0f, spring(Spring.DampingRatioMediumBouncy)) }
                    kit.sound.play("star"); delay(900); happy = false; tick++
                    if (shop.done) {
                        if (n == Levels.DAILY) { if (shop.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", shop.stars) } else kit.prefs.setStars(n, shop.stars)
                        kit.sound.play("complete"); speaker.say("The shop is closed. You earned ${shop.earned} coins today!"); delay(2_200); kit.sound.play("win"); panel = true
                    } else ask()
                }
            }
            Pay.TOO_MUCH -> { bad = true; note = "That is ${shop.total}. Too much! We need ${shop.want}."; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            Pay.TOO_LITTLE -> { bad = true; note = "That is ${shop.total}. Not enough yet! We need ${shop.want}."; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(note!!)
                scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) } }
            Pay.IGNORED -> { note = "Tap the coins in your purse to put them on the counter."; kit.sound.play("tap") }
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFCC80))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "shop_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily shop" else "Shop day $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("Customer ${minOf(shop.order + 1, lv.orders.size)} of ${lv.orders.size} · till: ${shop.earned}", style = Kid.copy(color = Color(0xFFBF360C), fontSize = 14.sp), modifier = Modifier.testTag("order_${shop.order}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            // the shop and the customer
            @Suppress("UNUSED_EXPRESSION") tick
            val o = shop.current
            Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))) {
                Canvas(Modifier.fillMaxSize()) { shopFront(t) }
                // shelf goods
                Row(Modifier.fillMaxWidth().padding(top = 44.dp, start = 18.dp, end = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (it in lv.orders.map { it.item }) Text(it.emoji, fontSize = 26.sp, modifier = Modifier.scale(if (o?.item == it) 1.2f + .08f * bob else .9f))
                }
                if (o != null) {
                    Column(Modifier.align(Alignment.BottomStart).padding(14.dp).offset(y = (-hop.value * 24).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(o.customer.emoji, fontSize = 64.sp)
                    }
                    // speech bubble
                    Column(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 22.dp).width(200.dp).offset(x = shake.value.dp).shadow(6.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp)).background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(o.item.emoji, fontSize = 34.sp, modifier = Modifier.offset(x = (if (happy) (1 - slide.value) * 120 else 0f).dp))
                            Spacer(Modifier.width(6.dp))
                            Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFEB3B)).padding(horizontal = 8.dp, vertical = 2.dp).rotate(-6f)) {
                                Text("${o.price}", style = Kid.copy(fontSize = 22.sp, color = Ink), modifier = Modifier.testTag("price_${o.price}"))
                            }
                        }
                        Text(note ?: if (o.mode == Mode.PAY) "I'd like the ${o.item.title}, please!" else "Here is ${o.given}. Can I have my change?",
                            style = Kid.copy(fontSize = 14.sp, color = if (bad) Color(0xFFD32F2F) else Ink), textAlign = TextAlign.Center, modifier = Modifier.testTag(if (bad) "wrong" else "bubble"))
                        if (o.mode == Mode.CHANGE) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("given_${o.given}")) {
                            Text("Paid: ", style = Kid.copy(fontSize = 13.sp, color = Ink)); Coin(o.given, 34.dp, tm)
                        }
                    }
                }
            }
            // the counter
            @Suppress("UNUSED_EXPRESSION") tick
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).clip(RoundedCornerShape(18.dp)).background(Brush.verticalGradient(listOf(Color(0xFFA1887F), Color(0xFF6D4C41)))).padding(8.dp)) {
                if (!happy) Box(Modifier.testTag("ready"))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (o?.mode == Mode.CHANGE) "Change: " else "Counter: ", style = Kid.copy(fontSize = 16.sp, color = Color.White))
                    Text("${shop.total}", style = Kid.copy(fontSize = 22.sp, color = Color(0xFFFFEB3B)), modifier = Modifier.testTag("total_${shop.total}"))
                    if (shop.counter.isNotEmpty()) Text("  (tap a coin to take it back)", style = Kid.copy(fontSize = 11.sp, color = Color.White.copy(alpha = .8f)))
                }
                FlowRow(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for ((i, c) in shop.counter.withIndex()) Coin(c, 44.dp, tm, Modifier.clickable { if (!happy && shop.remove(i)) { kit.sound.play("tap"); note = null; bad = false; tick++ } }.testTag("counter_$i"))
                }
            }
            // purse
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                for (c in lv.coins) Coin(c, 62.dp, tm, Modifier.clickable { if (!happy && shop.add(c)) { kit.sound.play("coin", .9f + c * .02f); note = null; bad = false; tick++ } }.testTag("coin_$c"))
            }
            BigButton(if (o?.mode == Mode.CHANGE) "Give change" else "Pay", p.secondary, Modifier.fillMaxWidth().padding(12.dp), emoji = "🤝", height = 58.dp, fontSize = 22, tag = "give") { give() }
        }
        if (shop.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good shopping!", "Great shopkeeper!", "Money master!")[shop.stars - 1])
        Stars(shop.stars)
        Row(verticalAlignment = Alignment.CenterVertically) { Coin(10, 40.dp, tm); Text("  ${shop.earned} coins earned", style = Kid.copy(fontSize = 18.sp, color = Ink)) }
        Text(if (shop.mistakes == 0) "No oops!" else "${shop.mistakes} oops", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next day", p.secondary, Modifier.fillMaxWidth(), emoji = "🛒", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Days", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a pile of coins. */
@Composable
fun LogoCoins(modifier: Modifier) {
    val tm = rememberTextMeasurer()
    val inf = rememberInfiniteTransition(label = "logo")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "b")
    Box(modifier.size(170.dp, 110.dp)) {
        Coin(10, 70.dp, tm, Modifier.offset(50.dp, (8 + bob * 4).dp))
        Coin(5, 58.dp, tm, Modifier.offset(4.dp, 44.dp))
        Coin(2, 52.dp, tm, Modifier.offset(112.dp, 50.dp))
        Coin(1, 44.dp, tm, Modifier.offset(70.dp, 64.dp))
    }
}

