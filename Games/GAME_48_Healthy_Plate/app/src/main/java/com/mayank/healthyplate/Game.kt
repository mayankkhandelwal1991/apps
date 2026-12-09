package com.mayank.healthyplate

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
fun groupColor(g: Group) = when (g) {
    Group.VEG -> Color(0xFF66BB6A); Group.FRUIT -> Color(0xFFEF5350); Group.GRAIN -> Color(0xFFFFB74D)
    Group.PROTEIN -> Color(0xFF8D6E63); Group.DAIRY -> Color(0xFF64B5F6); Group.TREAT -> Color(0xFFF06292)
}

/** A plate whose sections follow [need] (sizes by count); each section is tinted by its group. */
fun DrawScope.plateArt(need: Map<Group, Int>, glow: Group? = null, pulse: Float = 0f) {
    val c = center; val r = size.minDimension / 2 * .96f
    drawCircle(Color(0x33000000), r, c + Offset(0f, r * .05f))
    drawCircle(Color.White, r, c); drawCircle(Color(0xFFECEFF1), r * .98f, c, style = Stroke(r * .05f))
    val plateGroups = need.filterKeys { it != Group.DAIRY }
    val total = plateGroups.values.sum().coerceAtLeast(1)
    var start = -90f
    val ri = r * .82f
    for ((g, cnt) in plateGroups) {
        val sweep = 360f * cnt / total
        drawArc(groupColor(g).copy(alpha = if (g == glow) .45f + .25f * pulse else .3f), start, sweep, true, c - Offset(ri, ri), Size(ri * 2, ri * 2))
        val a = Math.toRadians(start.toDouble()).toFloat()
        drawLine(Color.White, c, c + Offset(cos(a), sin(a)) * ri, r * .03f)
        start += sweep
    }
}

/** Where the [k]th food of group [g] sits on the plate, as a fraction of the plate size around the centre. */
fun spot(need: Map<Group, Int>, g: Group, k: Int): Offset {
    val plateGroups = need.filterKeys { it != Group.DAIRY }
    val total = plateGroups.values.sum().coerceAtLeast(1)
    var start = -90f
    for ((gg, cnt) in plateGroups) {
        val sweep = 360f * cnt / total
        if (gg == g) {
            val a = Math.toRadians((start + sweep * (k + .5f) / cnt).toDouble()).toFloat()
            return Offset(cos(a), sin(a)) * .27f
        }
        start += sweep
    }
    return Offset.Zero
}

@Composable
fun PlateGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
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
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var bad by remember { mutableStateOf(false) }      // red note until the child does something new (note cleared)
    var panel by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(k.current) }           // stays on screen while the eating animation plays
    var shownPlate by remember { mutableStateOf<List<Food>>(emptyList()) }
    var energy by remember { mutableStateOf(0f) }
    val shake = remember { Animatable(0f) }
    val munch = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "p")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "b")
    val bar by animateFloatAsState(energy, spring(Spring.DampingRatioMediumBouncy), label = "e")
    BackHandler(onBack = onLevels)

    fun ask() {
        when (val r = k.current) {
            is Round.Plate -> speaker.say("Make a healthy plate! " + r.need.entries.joinToString(", ") { (g, c) -> "$c ${g.title.lowercase()}" } + ".")
            is Round.Snack -> speaker.say("Which is the better everyday snack, the ${r.a.title} or the ${r.b.title}?")
            null -> {}
        }
    }
    LaunchedEffect(Unit) { delay(400); ask() }

    fun oops(msg: String) {
        bad = true; note = msg; kit.sound.play("error"); kit.sound.buzz(25); speaker.say(msg)
        scope.launch { shake.animateTo(0f, keyframes { durationMillis = 400; -10f at 60; 10f at 140; -7f at 220; 5f at 300 }) }
    }
    fun roundDone(msg: String) {
        busy = true; note = null; bad = false; speaker.say(msg)
        scope.launch {
            energy = (k.round.toFloat() / Levels.ROUNDS)
            repeat(3) { kit.sound.play("munch"); munch.snapTo(0f); munch.animateTo(1f, tween(260)) }
            kit.sound.play("star"); delay(900)
            shown = k.current; shownPlate = emptyList(); munch.snapTo(0f); busy = false; tick++
            if (k.done) {
                if (n == Levels.DAILY) { if (k.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", k.stars) } else kit.prefs.setStars(n, k.stars)
                kit.sound.play("complete"); speaker.say("Full of energy! Great eating!"); delay(1_400); kit.sound.play("win"); panel = true
            } else ask()
        }
    }
    fun add(f: Food) {
        if (busy) return
        if (k.current !is Round.Plate) return
        when (k.add(f)) {
            Add.ADDED -> { kit.sound.play("plop"); shownPlate = shownPlate + f; note = null; bad = false }
            Add.PLATE_DONE -> { kit.sound.play("plop"); shownPlate = shownPlate + f; roundDone("Yummy! A healthy plate with every food group.") }
            Add.TREAT -> oops("The ${f.title} is a treat. ${Group.TREAT.why}")
            Add.FULL -> oops("That is enough ${f.group.title.lowercase()}! Look for another food group.")
            else -> {}
        }
        tick++
    }
    fun pick(f: Food) {
        if (busy) return
        if (k.current !is Round.Snack) return
        when (k.pick(f)) {
            Add.RIGHT -> roundDone("Yes! The ${f.title} is a great everyday snack. ${f.group.why}")
            Add.WRONG -> oops("The ${f.title} is a treat. ${Group.TREAT.why}")
            else -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFE0B2))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "plate_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily lunch" else "Lunch $n", style = Kid.copy(color = Ink, fontSize = 20.sp))
                    Text("Meal ${minOf(k.round + 1, Levels.ROUNDS)} of ${Levels.ROUNDS}", style = Kid.copy(color = Color(0xFFE65100), fontSize = 14.sp), modifier = Modifier.testTag("round_${k.round}"))
                }
                // the hungry kid with an energy bar
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (munch.value > 0f) "😋" else if (bad) "😕" else "🧒", fontSize = 34.sp, modifier = Modifier.offset(y = (bob * 2).dp).scale(1f + .15f * munch.value))
                    Box(Modifier.size(56.dp, 8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x33000000))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(bar.coerceIn(0f, 1f)).background(Color(0xFF43A047)))
                    }
                }
                Spacer(Modifier.width(6.dp))
                RoundButton("🔊", p.secondary, size = 44.dp, tag = "say") { kit.sound.play("click"); ask() }
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(56.dp).offset(x = shake.value.dp).clip(RoundedCornerShape(16.dp))
                .background(if (bad) Color(0xFFFFEBEE) else Color.White).padding(8.dp), contentAlignment = Alignment.Center) {
                @Suppress("UNUSED_EXPRESSION") tick
                if (!busy && !k.done) Box(Modifier.testTag("ready"))
                Text(note ?: when (shown) { is Round.Snack -> "Which is the better everyday snack?"; is Round.Plate -> "Fill each part of the plate!"; null -> "All eaten up!" },
                    style = Kid.copy(fontSize = 15.sp, color = if (bad) Color(0xFFD32F2F) else Ink), textAlign = TextAlign.Center,
                    modifier = Modifier.testTag(if (bad) "wrong" else "ask"))
            }
            @Suppress("UNUSED_EXPRESSION") tick
            when (val r = shown) {
                is Round.Plate -> {
                    // the plate with a dairy glass beside it
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                        val dens = LocalDensity.current.density
                        val side = minOf(constraints.maxWidth, constraints.maxHeight).toFloat()
                        Box(Modifier.size((side / dens).dp).scale(1f - .05f * munch.value).testTag("plate")) {
                            Canvas(Modifier.fillMaxSize()) { plateArt(r.need, r.need.keys.firstOrNull { g -> k.have(g) < (r.need[g] ?: 0) && g != Group.DAIRY }.takeIf { !busy }, pulse) }
                            val placed = mutableMapOf<Group, Int>()
                            for (f in shownPlate) {
                                if (f.group == Group.DAIRY) continue
                                val i = placed.getOrDefault(f.group, 0); placed[f.group] = i + 1
                                val o = spot(r.need, f.group, i) * side
                                Text(f.emoji, fontSize = 38.sp, modifier = Modifier.align(Alignment.Center).offset((o.x / dens).dp, (o.y / dens).dp)
                                    .scale(1f - .6f * munch.value).testTag("on_${f.name}"))
                            }
                            // empty-slot labels for what is still needed
                            for ((g, c) in r.need) if (g != Group.DAIRY) for (i in placed.getOrDefault(g, 0) until c) {
                                val o = spot(r.need, g, i) * side
                                Text(if (g == Group.VEG) "Veggies" else g.title, style = Kid.copy(fontSize = 12.sp, color = groupColor(g).copy(alpha = .9f)), modifier = Modifier.align(Alignment.Center).offset((o.x / dens).dp, (o.y / dens).dp))
                            }
                        }
                        if (Group.DAIRY in r.need) Column(Modifier.align(Alignment.TopEnd).padding(4.dp).size(64.dp, 86.dp).clip(RoundedCornerShape(12.dp)).background(groupColor(Group.DAIRY).copy(alpha = .25f))
                            .border(2.dp, groupColor(Group.DAIRY), RoundedCornerShape(12.dp)), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            val dairy = shownPlate.firstOrNull { it.group == Group.DAIRY }
                            if (dairy != null) Text(dairy.emoji, fontSize = 36.sp, modifier = Modifier.testTag("on_${dairy.name}")) else Text("Dairy", style = Kid.copy(fontSize = 12.sp, color = Color(0xFF1565C0)))
                        }
                    }
                    // the shelf
                    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (row in r.shelf.chunked(6)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (f in row) {
                                val used = f in shownPlate
                                Box(Modifier.weight(1f).aspectRatio(1f).shadow(if (used) 0.dp else 4.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp))
                                    .background(if (used) Color(0x22000000) else Color.White).clickable(enabled = !used) { add(f) }.testTag("food_${f.name}"), contentAlignment = Alignment.Center) {
                                    Text(f.emoji, fontSize = 30.sp, modifier = Modifier.scale(if (used) .7f else 1f))
                                }
                            }
                            repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                is Round.Snack -> Row(Modifier.weight(1f).fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    for (f in listOf(r.a, r.b)) Column(Modifier.weight(1f).aspectRatio(.8f).shadow(8.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
                        .background(Color.White).clickable { pick(f) }.testTag("snack_${f.name}"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(f.emoji, fontSize = 72.sp, modifier = Modifier.scale(if (busy && f == r.answer) 1f + .2f * munch.value else 1f))
                        Text(f.title, style = Kid.copy(fontSize = 18.sp, color = Ink))
                    }
                }
                null -> Spacer(Modifier.weight(1f))
            }
        }
        if (panel) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good eating!", "Healthy chef!", "Nutrition star!")[k.stars - 1])
        Stars(k.stars)
        Text("🥗", fontSize = 44.sp)
        Text(if (k.mistakes == 0) "No oops!" else "${k.mistakes} oops", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next lunch", p.secondary, Modifier.fillMaxWidth(), emoji = "🥦", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Lunches", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: a plate in food-group colours with a gentle glow moving round. */
@Composable
fun LogoPlate(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "t")
    Canvas(modifier.size(140.dp)) { plateArt(mapOf(Group.VEG to 2, Group.FRUIT to 1, Group.GRAIN to 1, Group.PROTEIN to 1), Group.VEG, t) }
}

