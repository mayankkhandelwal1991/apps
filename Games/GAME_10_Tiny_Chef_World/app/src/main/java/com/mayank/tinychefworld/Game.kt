package com.mayank.tinychefworld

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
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
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val Ink = Color(0xFF3A2414)

@Composable
fun ChefGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf<Int?>(if (daily) Kitchen.DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Kitchen.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) {
            Shift(lv, onLevels = { if (daily) exit() else playing = null }, onNext = { playing = if (it > Kitchen.COUNT || daily) null else it })
        }
    }
}

private class Floaty(val id: Int, val dx: Float)

@Composable
private fun Shift(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    val today = System.currentTimeMillis() / 86_400_000L
    val shift = remember { Shift(Kitchen.level(levelNo, today)) }
    var orderNo by remember { mutableIntStateOf(0) }          // mirrors shift.index for drawing
    val shown = remember { mutableStateListOf<Ing>() }
    var mistakes by remember { mutableIntStateOf(0) }
    var coins by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var cooking by remember { mutableStateOf<Ing?>(null) }
    var baking by remember { mutableStateOf(false) }
    var baked by remember { mutableStateOf(false) }
    var happy by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var idle by remember { mutableIntStateOf(0) }
    val drop = remember { Animatable(1f) }
    val cookT = remember { Animatable(0f) }
    val serve = remember { Animatable(0f) }
    val walk = remember { Animatable(1f) }
    val shake = remember { mutableStateMapOf<Ing, Int>() }
    val hearts = remember { mutableStateListOf<Floaty>() }
    var heartId by remember { mutableIntStateOf(0) }
    val inf = rememberInfiniteTransition(label = "kitchen")
    val bob by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "bob")
    val pulse by inf.animateFloat(.85f, 1.12f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "pulse")
    val flame by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(400, easing = LinearEasing)), label = "flame")
    val blinkT by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3100)), label = "blink")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) { walk.animateTo(0f, tween(650)); kit.sound.play("hint") }
    LaunchedEffect(orderNo, shown.size, idle) { delay(5_000); if (!busy && !finished) idle++ }   // wiggle the next ingredient when the child waits

    val order = shift.orders[minOf(orderNo, shift.orders.size - 1)]

    fun tap(ing: Ing) {
        if (busy || finished) return
        if (ing != shift.next) {
            shift.tap(ing); mistakes = shift.mistakes; shake[ing] = (shake[ing] ?: 0) + 1
            kit.sound.play("error", 1.15f); kit.sound.buzz(40); return
        }
        busy = true
        scope.launch {
            if (ing.cook) {
                cooking = ing; kit.sound.play("drop", .7f); cookT.snapTo(0f); cookT.animateTo(1f, tween(1_000, easing = LinearEasing)); cooking = null
            }
            val r = shift.tap(ing)
            shown += ing; kit.sound.play("pop", .85f + shown.size * .06f)
            drop.snapTo(0f); drop.animateTo(1f, spring(.45f, 380f))
            if (r == Shift.Tap.ADDED) { busy = false; return@launch }
            if (order.dish == Dish.PIZZA) { baking = true; kit.sound.play("drop", .6f); delay(1_200); baked = true; baking = false; kit.sound.play("hint") }
            happy = true; kit.sound.play("complete")
            repeat(4) { hearts += Floaty(heartId++, (it - 1.5f) * .25f) }
            serve.snapTo(0f); serve.animateTo(1f, tween(650)); coins = shift.coins; kit.sound.play("star")
            delay(500)
            if (r == Shift.Tap.SHIFT_DONE) {
                val stars = shift.stars
                if (levelNo == Kitchen.DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(levelNo, stars)
                kit.prefs.putInt("coins", kit.prefs.int("coins") + shift.coins)
                finished = true; kit.sound.play("win")
            } else {
                walk.animateTo(-1f, tween(380))                       // customer leaves to the left
                shown.clear(); baked = false; happy = false; serve.snapTo(0f); orderNo = shift.index
                walk.snapTo(1f); walk.animateTo(0f, tween(550)); kit.sound.play("hint")
                busy = false
            }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "shift_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (levelNo == Kitchen.DAILY) "Daily special" else "Day $levelNo", style = Kid.copy(color = Color.White, fontSize = 22.sp))
                    Text("Order ${minOf(orderNo + 1, shift.orders.size)} of ${shift.orders.size}", style = Kid.copy(color = Color.White.copy(alpha = .92f), fontSize = 14.sp), modifier = Modifier.testTag("order_no"))
                }
                Row(Modifier.shadow(4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(22.dp)) { drawCircle(Color(0xFFFFC233), size.minDimension * .45f); drawCircle(Color(0xFFE09A00), size.minDimension * .32f, style = Stroke(size.minDimension * .07f)) }
                    Text(" $coins", style = Kid.copy(fontSize = 19.sp), modifier = Modifier.testTag("coins"))
                }
            }
            // ---------------------------------------------------------------- counter, customer and plate
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
                Canvas(Modifier.fillMaxSize().testTag("kitchen")) {
                    drawShop(w, h)
                    val cs = minOf(w, h) * .13f
                    val cx = w * .3f + walk.value * w * .9f
                    drawCustomer(order.customer, Offset(cx, h * .34f + (if (happy) -bob * cs * .25f else 0f)), cs, happy, blinkT > .95f)
                    // order bubble
                    val bc = Offset(w * .73f, h * .2f); val br = minOf(w, h) * .16f
                    if (walk.value == 0f || busy) {
                        drawRoundRect(Color.White, bc - Offset(br * 1.05f, br * .95f), Size(br * 2.1f, br * 1.9f), CornerRadius(br * .35f))
                        drawPath(Path().apply { moveTo(bc.x - br * 1.05f, bc.y + br * .2f); lineTo(bc.x - br * 1.4f, bc.y + br * .55f); lineTo(bc.x - br * 1.05f, bc.y + br * .55f); close() }, Color.White)
                        drawDish(order.dish, order.layers, bc + Offset(0f, br * .25f), br * .62f, 1f, baked = order.dish == Dish.PIZZA)
                    }
                    // counter top
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC98B55), Color(0xFF9C6236)), h * .5f, h), Offset(0f, h * .52f), Size(w, h * .48f), CornerRadius(0f))
                    drawRect(Color(0xFFE3A96F), Offset(0f, h * .5f), Size(w, h * .04f))
                    // plate (moves to the customer when served)
                    val ps = minOf(w * .26f, h * .2f)
                    val plate = Offset(w * .5f, h * .8f) + (Offset(cx, h * .5f) - Offset(w * .5f, h * .8f)) * serve.value
                    withTransform({ scale(1f - serve.value * .45f, 1f - serve.value * .45f, plate) }) {
                        if (order.dish == Dish.PIZZA) drawCircle(Color(0xFFB57A45), ps * 1.15f, plate) else drawOval(Color.White, plate + Offset(-ps * 1.3f, ps * .55f), Size(ps * 2.6f, ps * .55f))
                        if (order.dish != Dish.PIZZA) drawOval(Color(0xFFE6E0F0), plate + Offset(-ps * .9f, ps * .66f), Size(ps * 1.8f, ps * .3f))
                        drawDish(order.dish, shown, plate, ps, drop.value, baked)
                    }
                    // grill and oven moments
                    cooking?.let { ing ->
                        val gc = Offset(w * .5f, h * .78f)
                        drawRoundRect(Color(0xFF3B3B44), gc - Offset(ps * 1.2f, ps * .5f), Size(ps * 2.4f, ps * 1f), CornerRadius(ps * .2f))
                        for (k in 0 until 6) drawLine(Color(0xFF8A8A96), gc + Offset(-ps * 1.1f + k * ps * .44f, -ps * .35f), gc + Offset(-ps * 1.1f + k * ps * .44f, ps * .35f), ps * .05f)
                        drawIng(ing, gc, ps * .7f, cooked = cookT.value)
                        for (k in 0 until 4) { val t = (cookT.value * 2f + k * .25f) % 1f; drawCircle(Color.White.copy(alpha = (1f - t) * .6f), ps * (.12f + t * .2f), gc + Offset((k - 1.5f) * ps * .4f + sin(t * 8f) * ps * .1f, -ps * (.4f + t * 1.1f))) }
                    }
                    if (baking) {
                        val oc = Offset(w * .5f, h * .76f)
                        drawRoundRect(Color(0xFF8E9AAF), oc - Offset(ps * 1.5f, ps * 1.1f), Size(ps * 3f, ps * 2.2f), CornerRadius(ps * .25f))
                        drawRoundRect(Brush.radialGradient(listOf(Color(0xFFFFC233), Color(0xFFFF6B3D)), oc, ps * 1.3f), oc - Offset(ps * 1.2f, ps * .7f), Size(ps * 2.4f, ps * 1.5f), CornerRadius(ps * .2f), alpha = .7f + .3f * flame)
                        drawDish(Dish.PIZZA, shown, oc, ps * .6f, 1f, false)
                        for (k in 0 until 5) drawCircle(Color(0xFFFF8A3D), ps * .1f, oc + Offset((k - 2) * ps * .45f, ps * .95f + sin(flame * 2 * PI.toFloat() + k) * ps * .05f))
                    }
                }
                for (f in hearts) key(f.id) { FloatHeart(f, Offset(w * .3f, h * .25f), minOf(w, h) * .05f) { hearts.remove(f) } }
            }
            // ---------------------------------------------------------------- recipe checklist
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = .9f)).padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                for ((i, ing) in order.layers.withIndex()) {
                    val done = i < shown.size; val now = i == shown.size && !busy
                    Box(Modifier.size(38.dp).graphicsLayer { val s = if (now) pulse else 1f; scaleX = s; scaleY = s }.clip(CircleShape)
                        .background(if (done) Color(0xFFD7F5DF) else if (now) Color(0xFFFFF1C9) else Color(0xFFF3EEE8))
                        .border(if (now) 3.dp else 0.dp, p.accent, CircleShape).testTag("need_$i"), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(30.dp)) { drawIng(ing, center, size.minDimension * .42f) }
                        if (done) Canvas(Modifier.size(38.dp)) { drawPath(Path().apply { moveTo(size.width * .55f, size.height * .8f); lineTo(size.width * .7f, size.height * .95f); lineTo(size.width * .98f, size.height * .62f) }, Color(0xFF2ECC71), style = Stroke(size.width * .1f, cap = StrokeCap.Round)) }
                    }
                }
            }
            // ---------------------------------------------------------------- ingredient tray
            val tray = Ing.of(order.dish)
            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in tray.chunked(4)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (ing in row) key(ing) {
                        val sh = remember { Animatable(0f) }
                        LaunchedEffect(shake[ing]) { if ((shake[ing] ?: 0) > 0) { repeat(3) { sh.animateTo(1f, tween(45)); sh.animateTo(-1f, tween(90)) }; sh.animateTo(0f, tween(45)) } }
                        val hint = remember { Animatable(0f) }
                        LaunchedEffect(idle) { if (idle > 0 && ing == shift.next) { kit.sound.play("hint"); repeat(2) { hint.animateTo(1f, tween(160)); hint.animateTo(0f, tween(160)) } } }
                        Column(Modifier.weight(1f).graphicsLayer { translationX = sh.value * 14f; rotationZ = hint.value * 10f; scaleX = 1f + hint.value * .12f; scaleY = 1f + hint.value * .12f }
                            .shadow(5.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(Color.White)
                            .clickable { idle = 0; tap(ing) }.testTag("ing_${ing.name}").padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(Modifier.size(46.dp)) { drawIng(ing, center, size.minDimension * .44f) }
                            Text(ing.label, style = Kid.copy(fontSize = 12.sp), maxLines = 1)
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (finished) Confetti(listOf(Color(0xFFFF6B6B), Color(0xFFFFC233), Color(0xFF4CC255), Color.White))
    }
    if (finished) PopupPanel({}, dismissible = false) {
        Title(listOf("Yummy work!", "Super chef!", "Delicious!")[shift.stars - 1])
        Stars(shift.stars)
        Text("${shift.orders.size} happy customers · ${shift.coins} coins", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (levelNo != Kitchen.DAILY && levelNo < Kitchen.COUNT)
            BigButton("Next day", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onNext(levelNo + 1) } }
        BigButton(if (levelNo == Kitchen.DAILY) "Back" else "All days", p.primary, Modifier.fillMaxWidth(), emoji = "📅", height = 52.dp, fontSize = 18, tag = "result_levels") {
            kit.ads.levelBreak(kit.activity) { onLevels() }
        }
    }
}

@Composable
private fun FloatHeart(f: Floaty, from: Offset, r: Float, done: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(1_000)); done() }
    Canvas(Modifier.fillMaxSize()) {
        val v = t.value; val c = from + Offset(f.dx * r * 8f + sin(v * 8f) * r * .6f, -v * r * 6f)
        drawPath(Path().apply {
            moveTo(c.x, c.y + r * .8f); cubicTo(c.x - r * 1.3f, c.y - r * .1f, c.x - r * .6f, c.y - r * 1.1f, c.x, c.y - r * .4f)
            cubicTo(c.x + r * .6f, c.y - r * 1.1f, c.x + r * 1.3f, c.y - r * .1f, c.x, c.y + r * .8f)
        }, Color(0xFFFF4D6D).copy(alpha = 1f - v))
    }
}

// ---------------------------------------------------------------- drawings (all original, drawn in code)

private fun DrawScope.drawShop(w: Float, h: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFF4DE), Color(0xFFFFE2B8))), size = Size(w, h * .52f))
    val t = w / 12f
    for (y in 0 until 6) for (x in 0 until 13) if ((x + y) % 2 == 0) drawRect(Color(0xFFFFEBC9), Offset(x * t, h * .12f + y * t), Size(t, t))
    for (k in 0 until 10) {                                           // striped awning with scallops
        drawRect(if (k % 2 == 0) Color(0xFFFF6B6B) else Color.White, Offset(k * w / 10f, 0f), Size(w / 10f, h * .1f))
        drawCircle(if (k % 2 == 0) Color(0xFFFF6B6B) else Color.White, w / 20f, Offset(k * w / 10f + w / 20f, h * .1f))
    }
}

private val customerFur = listOf(Color(0xFFB07A4F), Color(0xFFFFA24C), Color(0xFFF6F2F8), Color.White, Color(0xFFFF7F3F), Color(0xFF7ED36B))

fun DrawScope.drawCustomer(kind: Int, c: Offset, s: Float, happy: Boolean, blink: Boolean) {
    val fur = customerFur[kind]; val dark = fur.darker(0.25f)
    drawOval(if (kind == 3) Color(0xFF2B2B33) else fur.darker(0.08f), c + Offset(-s * 1.2f, s * .7f), Size(s * 2.4f, s * 1.8f))   // shoulders
    when (kind) {
        0, 3 -> for (dx in listOf(-.75f, .75f)) { drawCircle(if (kind == 3) Color(0xFF2B2B33) else dark, s * .34f, c + Offset(dx * s, -s * .75f)) }
        1, 4 -> for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + dx * s * .95f, c.y - s * .05f); lineTo(c.x + dx * s * .8f, c.y - s * 1.15f); lineTo(c.x + dx * s * .2f, c.y - s * .8f); close() }, fur)
        2 -> for (dx in listOf(-.38f, .38f)) { drawOval(fur, c + Offset(dx * s - s * .22f, -s * 1.95f), Size(s * .44f, s * 1.3f)); drawOval(Color(0xFFFFB3C7), c + Offset(dx * s - s * .11f, -s * 1.8f), Size(s * .22f, s)) }
        else -> for (dx in listOf(-.5f, .5f)) { drawCircle(fur, s * .38f, c + Offset(dx * s, -s * .8f)) }
    }
    drawCircle(Brush.radialGradient(listOf(fur.lighter(0.25f), fur), c - Offset(s * .3f, s * .3f), s * 1.4f), s, c)
    if (kind == 4) drawPath(Path().apply { moveTo(c.x - s * .95f, c.y + s * .05f); quadraticTo(c.x, c.y + s * 1.3f, c.x + s * .95f, c.y + s * .05f); quadraticTo(c.x, c.y + s * .5f, c.x - s * .95f, c.y + s * .05f) }, Color.White)
    val eyeY = if (kind == 5) -s * .85f else -s * .18f
    for (dx in listOf(-.38f, .38f)) {
        val e = c + Offset(dx * s, eyeY)
        if (kind == 5) drawCircle(fur, s * .32f, e)
        if (kind == 3) drawOval(Color(0xFF2B2B33), e - Offset(s * .2f, s * .16f), Size(s * .4f, s * .34f))
        if (blink || happy) drawArc(if (kind == 3) Color.White else Color(0xFF2B2140), 200f, 140f, false, e - Offset(s * .13f, s * .05f), Size(s * .26f, s * .2f), style = Stroke(s * .08f, cap = StrokeCap.Round))
        else { drawCircle(if (kind == 3) Color.White else Color(0xFF2B2140), s * .14f, e); drawCircle(if (kind == 3) Color(0xFF2B2140) else Color.White, s * .05f, e + Offset(-s * .04f, -s * .05f)) }
    }
    if (kind != 5) drawOval(Color(0xFF2B2140), c + Offset(-s * .12f, s * .08f), Size(s * .24f, s * .16f))
    if (happy) drawArc(Color(0xFFB23A55), 0f, 180f, true, c + Offset(-s * .28f, s * .12f), Size(s * .56f, s * .5f))
    else drawArc(Color(0xFF2B2140), 20f, 140f, false, c + Offset(-s * .22f, s * .1f), Size(s * .44f, s * .3f), style = Stroke(s * .07f, cap = StrokeCap.Round))
    for (dx in listOf(-.66f, .66f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .45f), s * .14f, c + Offset(dx * s, s * .18f))
}

private val burgerH = mapOf(Ing.BUN_BOTTOM to .34f, Ing.PATTY to .3f, Ing.CHEESE to .1f, Ing.LETTUCE to .14f, Ing.TOMATO to .14f, Ing.ONION to .1f, Ing.BUN_TOP to .5f)

/** A dish on its plate. [s] = half width; the last layer falls in as [drop] goes 0 → 1. */
fun DrawScope.drawDish(dish: Dish, layers: List<Ing>, c: Offset, s: Float, drop: Float, baked: Boolean) {
    when (dish) {
        Dish.BURGER -> {
            var y = c.y + s * .6f
            for ((i, ing) in layers.withIndex()) {
                val hh = burgerH.getValue(ing) * s
                val fall = if (i == layers.lastIndex) (1f - drop) * s * 2.2f else 0f
                burgerLayer(ing, Offset(c.x, y - hh - fall), s, hh)
                y -= hh * .82f
            }
        }
        Dish.PIZZA -> for ((i, ing) in layers.withIndex()) {
            val k = if (i == layers.lastIndex) 1.35f - .35f * drop else 1f
            withTransform({ scale(k, k, c) }) { pizzaLayer(ing, c, s, if (i == layers.lastIndex) drop else 1f) }
            if (baked && i == layers.lastIndex) { drawCircle(Color(0xFFC98B3E), s * .98f, c, style = Stroke(s * .1f)); for (j in 0 until 6) drawCircle(Color(0xFFB0702C).copy(alpha = .35f), s * .06f, c + Offset(s * .6f * cos(j * 1.1f), s * .6f * sin(j * 1.1f))) }
        }
        Dish.SUNDAE -> {
            var y = c.y; var scoop = 0
            for ((i, ing) in layers.withIndex()) {
                val fall = if (i == layers.lastIndex) (1f - drop) * s * 2.4f else 0f
                when (ing) {
                    Ing.CONE -> { drawPath(Path().apply { moveTo(c.x - s * .5f, c.y - fall); lineTo(c.x + s * .5f, c.y - fall); lineTo(c.x, c.y + s * .75f - fall) ; close() }, Color(0xFFE0A458))
                        for (k in -2..2) drawLine(Color(0xFFC07F37), Offset(c.x + k * s * .18f, c.y - fall), Offset(c.x + k * s * .06f, c.y + s * .6f - fall), s * .03f) }
                    in Kitchen.SCOOPS -> { val sc = Offset(c.x, y - s * .25f - scoop * s * .42f - fall); drawCircle(scoopColor(ing), s * .45f, sc); drawCircle(Color.White.copy(alpha = .35f), s * .12f, sc + Offset(-s * .18f, -s * .18f)); scoop++ }
                    Ing.SYRUP -> { val top = Offset(c.x, y - s * .25f - (scoop - 1) * s * .42f); drawArc(Color(0xFF6B3A1E), 180f, 180f, true, top - Offset(s * .45f, s * .45f + fall), Size(s * .9f, s * .7f)); for (dx in listOf(-.3f, 0f, .28f)) drawLine(Color(0xFF6B3A1E), top + Offset(dx * s, -fall), top + Offset(dx * s, s * (.15f + (dx * 10).toInt() % 2 * .1f) - fall), s * .1f, StrokeCap.Round) }
                    Ing.SPRINKLES -> { val top = Offset(c.x, y - s * .25f - (scoop - 1) * s * .42f - fall); for (k in 0 until 9) { val a = k * 0.7f; drawLine(listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFFFFC233), Color(0xFF2ECC71))[k % 4], top + Offset(cos(a) * s * .3f, -s * .2f + sin(a) * s * .15f), top + Offset(cos(a) * s * .3f + s * .07f, -s * .2f + sin(a) * s * .15f + s * .04f), s * .05f, StrokeCap.Round) } }
                    Ing.CHERRY -> { val top = Offset(c.x, y - s * .25f - (scoop - 1) * s * .42f - s * .55f - fall); drawCircle(Color(0xFFE8243C), s * .17f, top); drawLine(Color(0xFF3E7D2B), top, top + Offset(s * .12f, -s * .3f), s * .04f, StrokeCap.Round); drawCircle(Color.White.copy(alpha = .6f), s * .05f, top + Offset(-s * .06f, -s * .06f)) }
                    else -> {}
                }
            }
        }
    }
}

private fun scoopColor(i: Ing) = when (i) { Ing.STRAWBERRY -> Color(0xFFFF8FB1); Ing.VANILLA -> Color(0xFFFFF1C9); Ing.CHOCOLATE -> Color(0xFF8B5A3C); else -> Color(0xFF9EE6C4) }

private fun DrawScope.burgerLayer(ing: Ing, top: Offset, s: Float, h: Float, cooked: Float = 1f) {
    val l = top.x - s; val w = s * 2
    when (ing) {
        Ing.BUN_BOTTOM -> drawRoundRect(Color(0xFFE8963A), Offset(l, top.y), Size(w, h), CornerRadius(s * .12f, s * .2f))
        Ing.PATTY -> drawRoundRect(androidx.compose.ui.graphics.lerp(Color(0xFFD98C8C), Color(0xFF7A3E1D), cooked), Offset(l - s * .04f, top.y), Size(w + s * .08f, h), CornerRadius(h * .45f))
        Ing.CHEESE -> drawPath(Path().apply { moveTo(l - s * .05f, top.y); lineTo(l + w + s * .05f, top.y); lineTo(l + w * .8f, top.y + h * 2.2f); lineTo(l + w * .62f, top.y + h); lineTo(l + w * .3f, top.y + h * 2f); lineTo(l + w * .15f, top.y + h); close() }, Color(0xFFFFC233))
        Ing.LETTUCE -> for (k in 0 until 8) drawOval(if (k % 2 == 0) Color(0xFF4CC255) else Color(0xFF6BD86E), Offset(l - s * .08f + k * w / 7.5f, top.y), Size(w / 5f, h * 1.2f))
        Ing.TOMATO -> for (k in 0 until 3) { drawOval(Color(0xFFE8433A), Offset(l + k * w / 3f, top.y), Size(w / 3f, h)); drawOval(Color(0xFFFF8070), Offset(l + k * w / 3f + w * .05f, top.y + h * .25f), Size(w / 5f, h * .45f)) }
        Ing.ONION -> for (k in 0 until 4) drawOval(Color(0xFFF2D7F2), Offset(l + k * w / 4f, top.y), Size(w / 4f, h), style = Stroke(h * .3f))
        Ing.BUN_TOP -> { drawArc(Color(0xFFF2A541), 180f, 180f, true, Offset(l, top.y), Size(w, h * 2f)); for ((dx, dy) in listOf(-.5f to .45f, -.1f to .2f, .35f to .35f, .6f to .7f, -.7f to .8f, .05f to .6f)) drawOval(Color(0xFFFFF3D6), Offset(top.x + dx * s - s * .06f, top.y + dy * h), Size(s * .12f, s * .06f)) }
        else -> {}
    }
}

private val toppingSpots = List(7) { k -> Offset((.55f * cos(k * 2 * PI / 7 + .3)).toFloat(), (.55f * sin(k * 2 * PI / 7 + .3)).toFloat()) } + Offset(0f, 0f)

private fun DrawScope.pizzaLayer(ing: Ing, c: Offset, s: Float, a: Float) {
    when (ing) {
        Ing.DOUGH -> { drawCircle(Color(0xFFF2C46D), s, c); drawCircle(Color(0xFFF7D78E), s * .86f, c) }
        Ing.SAUCE -> drawCircle(Color(0xFFD8433A), s * .82f, c)
        Ing.MOZZARELLA -> for (k in 0 until 9) { val o = if (k == 8) Offset.Zero else Offset(cos(k * .785f) * s * .45f, sin(k * .785f) * s * .45f); drawCircle(Color(0xFFFFE07A), s * .33f, c + o) }
        else -> {
            val shift = Kitchen.TOPPINGS.indexOf(ing) * .4f
            for ((k, o) in toppingSpots.withIndex()) {
                if ((k + Kitchen.TOPPINGS.indexOf(ing)) % 2 == 1 && k < 7) continue
                val pos = c + Offset((o.x * cos(shift) - o.y * sin(shift)) * s, (o.x * sin(shift) + o.y * cos(shift)) * s) * (if (k == 7) 0f else 1f) + if (k == 7) Offset((Kitchen.TOPPINGS.indexOf(ing) - 1.5f) * s * .18f, s * .15f) else Offset.Zero
                drawTopping(ing, pos, s * .14f, a)
            }
        }
    }
}

private fun DrawScope.drawTopping(ing: Ing, c: Offset, r: Float, a: Float = 1f) {
    when (ing) {
        Ing.PEPPERONI -> { drawCircle(Color(0xFFB8322A).copy(alpha = a), r, c); for (k in 0 until 3) drawCircle(Color(0xFF8E2219).copy(alpha = a), r * .15f, c + Offset(cos(k * 2.1f) * r * .5f, sin(k * 2.1f) * r * .5f)) }
        Ing.MUSHROOM -> { drawArc(Color(0xFFC9A27E).copy(alpha = a), 180f, 180f, true, c - Offset(r, r * .7f), Size(r * 2, r * 1.4f)); drawRect(Color(0xFFEEDCC6).copy(alpha = a), c - Offset(r * .3f, 0f), Size(r * .6f, r * .6f)) }
        Ing.OLIVE -> drawCircle(Color(0xFF2B2B33).copy(alpha = a), r * .7f, c, style = Stroke(r * .35f))
        Ing.PEPPER -> drawArc(Color(0xFF3DAA4A).copy(alpha = a), 200f, 220f, false, c - Offset(r * .8f, r * .8f), Size(r * 1.6f, r * 1.6f), style = Stroke(r * .35f, cap = StrokeCap.Round))
        else -> {}
    }
}

/** One ingredient as a button icon; [cooked] browns a patty on the grill. */
fun DrawScope.drawIng(ing: Ing, c: Offset, r: Float, cooked: Float = 1f) {
    when (ing.dish) {
        Dish.BURGER -> { val h = burgerH.getValue(ing) * r * 1.4f; burgerLayer(ing, Offset(c.x, c.y - h / 2), r * .9f, h, cooked) }
        Dish.PIZZA -> when (ing) {
            Ing.DOUGH, Ing.SAUCE, Ing.MOZZARELLA -> { drawCircle(Color(0xFFF2C46D), r * .9f, c); if (ing != Ing.DOUGH) drawCircle(Color(0xFFD8433A), r * .74f, c); if (ing == Ing.MOZZARELLA) for (k in 0 until 5) drawCircle(Color(0xFFFFE07A), r * .3f, c + Offset(cos(k * 1.26f) * r * .35f, sin(k * 1.26f) * r * .35f)) }
            else -> { drawTopping(ing, c + Offset(-r * .35f, r * .2f), r * .42f); drawTopping(ing, c + Offset(r * .35f, -r * .2f), r * .42f) }
        }
        Dish.SUNDAE -> when (ing) {
            Ing.CONE -> drawPath(Path().apply { moveTo(c.x - r * .6f, c.y - r * .6f); lineTo(c.x + r * .6f, c.y - r * .6f); lineTo(c.x, c.y + r * .9f); close() }, Color(0xFFE0A458))
            in Kitchen.SCOOPS -> { drawCircle(scoopColor(ing), r * .75f, c); drawCircle(Color.White.copy(alpha = .4f), r * .2f, c + Offset(-r * .3f, -r * .3f)) }
            Ing.SYRUP -> { drawRoundRect(Color(0xFF6B3A1E), c - Offset(r * .35f, r * .5f), Size(r * .7f, r * 1.2f), CornerRadius(r * .2f)); drawRect(Color(0xFFFF4D6D), c - Offset(r * .15f, r * .85f), Size(r * .3f, r * .35f)) }
            Ing.SPRINKLES -> for (k in 0 until 10) { val a = k * 1.9f; drawLine(listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFFFFC233), Color(0xFF2ECC71))[k % 4], c + Offset(cos(a) * r * .6f, sin(a) * r * .6f), c + Offset(cos(a) * r * .6f + r * .2f, sin(a) * r * .6f + r * .1f), r * .12f, StrokeCap.Round) }
            else -> { drawCircle(Color(0xFFE8243C), r * .5f, c + Offset(0f, r * .2f)); drawLine(Color(0xFF3E7D2B), c + Offset(0f, -r * .2f), c + Offset(r * .35f, -r * .8f), r * .1f, StrokeCap.Round) }
        }
    }
}

/** Drawn logo: a smiling burger in a chef hat. */
@Composable
fun LogoChef(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val b by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "b")
    Canvas(modifier) {
        val s = size.minDimension * .32f; val c = Offset(center.x, size.height * .58f - b * s * .08f)
        drawDish(Dish.BURGER, listOf(Ing.BUN_BOTTOM, Ing.PATTY, Ing.CHEESE, Ing.LETTUCE, Ing.BUN_TOP), c, s, 1f, false)
        val hat = c + Offset(0f, -s * 1.05f)
        rotate(-8f + b * 16f, hat) {
            drawRect(Color.White, hat - Offset(s * .38f, s * .1f), Size(s * .76f, s * .32f))
            for ((dx, r) in listOf(-.3f to .26f, .3f to .26f, 0f to .32f)) drawCircle(Color.White, s * r, hat + Offset(dx * s, -s * .3f))
        }
        for (dx in listOf(-.32f, .32f)) drawCircle(Color(0xFF2B2140), s * .07f, c + Offset(dx * s, -s * .32f))
        drawArc(Color(0xFF2B2140), 20f, 140f, false, c + Offset(-s * .15f, -s * .3f), Size(s * .3f, s * .18f), style = Stroke(s * .05f, cap = StrokeCap.Round))
    }
}
