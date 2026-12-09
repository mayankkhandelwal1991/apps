package com.mayank.dinodig

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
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

/** The dinosaur picture box inside a canvas: 1.6 : 1, centred. */
fun dinoBox(w: Float, h: Float): Rect {
    val bw = minOf(w * .94f, h * .9f * 1.6f); val bh = bw / 1.6f
    return Rect(Offset((w - bw) / 2, (h - bh) / 2), Size(bw, bh))
}

@Composable
fun DinoGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val dig = remember { Dig(Levels.level(n, today)) }
    val lv = dig.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var building by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Bone?>(null) }
    var news by remember { mutableStateOf<String?>(null) }
    var brushAt by remember { mutableStateOf<Offset?>(null) }
    val dust = remember { mutableStateListOf<Triple<Offset, Float, Long>>() }
    var lastSound by remember { mutableStateOf(0L) }
    var panel by remember { mutableStateOf(false) }
    val alive = remember { Animatable(0f) }
    val roar = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 600f, infiniteRepeatable(tween(600_000, easing = LinearEasing)), label = "t")
    val breathe by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "b")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "bob")
    BackHandler(onBack = onLevels)

    LaunchedEffect(Unit) { delay(500); speaker.say("Brush away the dirt to find the dinosaur bones!") }

    fun brush(cx: Float, cy: Float, at: Offset) {
        val freed = dig.brush(cx, cy)
        val now = System.currentTimeMillis()
        if (now - lastSound > 140) { kit.sound.play("brush", .9f + (now % 5) * .05f); lastSound = now }
        dust += Triple(at, (now % 360).toFloat(), now); if (dust.size > 14) dust.removeAt(0)
        if (freed.isNotEmpty()) {
            val b = freed.first()
            kit.sound.play("found"); news = "You found the ${b.title}!"; speaker.say("A ${b.title} bone!")
            scope.launch { pop.snapTo(0f); pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy)) }
            if (!dig.digging) scope.launch {
                delay(1_300); building = true; news = null; kit.sound.play("star")
                speaker.say("Now build the dinosaur! Put each bone in its place.")
            }
        }
        tick++
    }

    fun place(b: Bone, slot: Bone) {
        when (dig.place(b, slot)) {
            Fit.RIGHT -> { kit.sound.play("click"); kit.sound.play("found", 1.2f); selected = null; news = null }
            Fit.WRONG -> { kit.sound.play("error"); kit.sound.buzz(25); news = "The ${b.title} goes somewhere else."; speaker.say("Not there. Try another place!") }
            Fit.ALL_DONE -> {
                selected = null; news = null
                if (n == Levels.DAILY) { if (dig.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", dig.stars) } else kit.prefs.setStars(n, dig.stars)
                scope.launch {
                    kit.sound.play("complete"); alive.animateTo(1f, tween(1_400)); delay(200)
                    kit.sound.play("roar"); kit.sound.buzz(60)
                    roar.animateTo(1f, tween(250)); delay(600); roar.animateTo(0f, tween(400))
                    speaker.say("${lv.dino.title}! ${lv.dino.fact}"); delay(3_800)
                    kit.sound.play("win"); panel = true
                }
            }
            Fit.IGNORED -> {}
        }
        tick++
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFE0A3), Color(0xFFF3B061))))) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "dino_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily dig" else "Dig $n", style = Kid.copy(color = Ink, fontSize = 21.sp))
                    Text(if (!building) "Bones found: ${dig.found.size} of 5" else if (dig.done) lv.dino.title else "Bones placed: ${dig.placed.size} of 5",
                        style = Kid.copy(color = Color(0xFF8A4B12), fontSize = 14.sp), modifier = Modifier.testTag(if (!building) "found_${dig.found.size}" else "placed_${dig.placed.size}"))
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); speaker.say(if (dig.done) "${lv.dino.title}! ${lv.dino.fact}" else if (building) "Put each bone in its place." else "Rub the dirt to find the bones.") }
            }
            // message card
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).heightIn(min = 64.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val text = when {
                    dig.done -> "${lv.dino.title}! ${lv.dino.fact}"
                    news != null -> news!!
                    building -> if (selected != null) "Now tap where the ${selected!!.title} goes." else "Tap a bone, then tap its place on the skeleton."
                    else -> "Rub the dirt with your finger to dig up 5 bones."
                }
                Text(text, style = Kid.copy(fontSize = if (dig.done) 16.sp else 17.sp, color = if (news?.startsWith("The") == true) Color(0xFFE53950) else Ink),
                    modifier = Modifier.testTag(if (dig.done) "alive" else "msg"))
            }
            Spacer(Modifier.height4())
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                val cw = constraints.maxWidth.toFloat(); val ch = constraints.maxHeight.toFloat()
                if (!building) {
                    // the dig site
                    val ratio = Levels.GW / Levels.GH.toFloat()
                    Box(Modifier.aspectRatio(ratio).fillMaxSize().shadow(10.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        Canvas(Modifier.fillMaxSize().testTag("dig").pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                fun at(o: Offset) { brushAt = o; brush(o.x / size.width * Levels.GW, o.y / size.height * Levels.GH, o) }
                                at(down.position)
                                while (true) { val ev = awaitPointerEvent(); val ch = ev.changes.firstOrNull() ?: break; if (!ch.pressed) break; at(ch.position); ch.consume() }
                                brushAt = null
                            }
                        }) {
                            soil(t)
                            val cw = size.width / Levels.GW; val ch = size.height / Levels.GH
                            for (bb in lv.buried) {
                                val r = Rect(bb.x * cw + cw * .1f, bb.y * ch + ch * .1f, (bb.x + bb.bone.w) * cw - cw * .1f, (bb.y + bb.bone.h) * ch - ch * .1f)
                                val got = bb.bone in dig.found
                                if (got) drawRoundRect(Color(0x66FFF59D), r.topLeft, r.size, CornerRadius(cw * .3f))
                                piece(lv.dino, bb.bone, r, 0f, t)
                            }
                            for (y in 0 until Levels.GH) for (x in 0 until Levels.GW) {
                                val dpt = dig.dirt[y * Levels.GW + x]
                                if (dpt == 0) continue
                                val tl = Offset(x * cw - 1, y * ch - 1)
                                val col = if (dpt == 2) Color(0xFF8D8478) else if ((x + y) % 2 == 0) Color(0xFFB98A55) else Color(0xFFB2834F)
                                drawRect(col, tl, Size(cw + 2, ch + 2))
                                if (dpt == 2) { drawLine(Color(0xFF6E665C), tl + Offset(cw * .2f, ch * .3f), tl + Offset(cw * .6f, ch * .7f), 2f); drawLine(Color(0xFF6E665C), tl + Offset(cw * .6f, ch * .7f), tl + Offset(cw * .8f, ch * .5f), 2f) }
                                else drawCircle(Color(0x22000000), cw * .08f, tl + Offset(cw * ((x * 7 + y * 3) % 10 / 10f), ch * ((x * 3 + y * 7) % 10 / 10f)))
                            }
                            val now = System.currentTimeMillis()
                            for ((pos, a, at) in dust) { val age = ((now - at) / 500f).coerceIn(0f, 1f); if (age < 1f) for (k in 0 until 4) {
                                val ang = a / 57f + k * 1.6f; drawCircle(Color(0xFFD7B98A).copy(alpha = 1 - age), cw * .08f, pos + Offset(kotlin.math.cos(ang), sin(ang)) * (cw * .9f * age)) } }
                            brushAt?.let { b ->
                                drawLine(Color(0xFF8D6E63), b + Offset(cw * .4f, -ch * .4f), b + Offset(cw * 1.3f, -ch * 1.3f), cw * .25f)
                                drawRoundRect(Color(0xFFFFB74D), b + Offset(-cw * .4f, -ch * .2f), Size(cw * .9f, ch * .5f), CornerRadius(cw * .15f))
                                for (k in 0 until 5) drawLine(Color(0xFF5D4037), b + Offset(-cw * .35f + k * cw * .2f, ch * .3f), b + Offset(-cw * .35f + k * cw * .2f, ch * .55f), 3f)
                            }
                        }
                    }
                } else {
                    // the build: skeleton with places
                    Box(Modifier.fillMaxSize()) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        Canvas(Modifier.fillMaxSize().testTag("skeleton")) {
                            val box = dinoBox(size.width, size.height)
                            drawOval(Color(0x33000000), Offset(box.left + box.width * .1f, box.bottom - box.height * .04f), Size(box.width * .8f, box.height * .08f))
                            dino(lv.dino, box, dig.placed, alive.value, t, roar.value, lv.ghosts || selected != null, breathe)
                            if (roar.value > 0f) {
                                val h = anchor(lv.dino, Bone.HEAD).of(box)
                                drawCircle(Color.White.copy(alpha = roar.value * .8f), h.width * .35f * (1 + roar.value), Offset(h.right + h.width * .1f, h.top))
                            }
                            if (selected != null) for (b in Bone.entries.filter { it !in dig.placed }) {
                                val r = anchor(lv.dino, b).of(box)
                                drawRoundRect(Color.White.copy(alpha = .35f + .2f * bob), r.topLeft, r.size, CornerRadius(14f), style = Stroke(3f))
                            }
                        }
                        val w = cw; val h = ch; val dens = androidx.compose.ui.platform.LocalDensity.current.density
                        val box = dinoBox(w, h)
                        if (!dig.done) for (b in Bone.entries.filter { it !in dig.placed }) {
                            val r = anchor(lv.dino, b).of(box)
                            Box(Modifier.offset((r.left / dens).dp, (r.top / dens).dp).size((r.width / dens).dp, (r.height / dens).dp)
                                .clickable { val s = selected; if (s != null) place(s, b) else kit.sound.play("tap") }.testTag("slot_${b.name}"))
                        }
                        if (roar.value > .3f) Text("ROAR!", style = Kid.copy(fontSize = 30.sp, color = Color(0xFFE53950)), modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).scale(.8f + roar.value * .4f))
                    }
                }
            }
            // tray of found bones
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(10.dp).heightIn(min = 78.dp).clip(RoundedCornerShape(18.dp)).background(Color(0x55FFFFFF)).padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                val show = if (building) dig.tray else dig.found
                if (show.isEmpty() && !dig.done) Text(if (building) "" else "Your bones will appear here", style = Kid.copy(fontSize = 14.sp, color = Color(0xFF8A4B12)))
                for (b in show) key(b) {
                    val sel = selected == b
                    val fresh = !building && b == dig.found.lastOrNull()
                    Box(Modifier.size(64.dp).scale(if (fresh) .4f + .6f * pop.value else 1f).offset(y = if (sel) (-6 + bob * 2).dp else 0.dp)
                        .shadow(if (sel) 10.dp else 3.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(Color(0xFF6D4C41))
                        .border(if (sel) 3.dp else 0.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                        .clickable(enabled = building) { kit.sound.play("tap"); selected = b; speaker.say("The ${b.title}.") }.testTag("bone_${b.name}")) {
                        Canvas(Modifier.fillMaxSize().padding(6.dp)) {
                            val a = anchor(lv.dino, b); val asp = a.width * 1.6f / a.height
                            val bw = if (asp > 1) size.width else size.height * asp; val bh = if (asp > 1) size.width / asp else size.height
                            piece(lv.dino, b, Rect(Offset((size.width - bw) / 2, (size.height - bh) / 2), Size(bw, bh)), 0f, t)
                        }
                    }
                }
            }
        }
        if (dig.done && alive.value > .9f) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good digging!", "Great builder!", "Dino expert!")[dig.stars - 1])
        Stars(dig.stars)
        Canvas(Modifier.size(180.dp, 112.dp)) { dino(lv.dino, dinoBox(size.width, size.height), Bone.entries.toSet(), 1f, t, 0f, false, breathe) }
        Text(lv.dino.title + if (dig.mistakes > 0) " · ${dig.mistakes} oops" else " · no oops!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next dig", p.secondary, Modifier.fillMaxWidth(), emoji = "⛏️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Digs", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

private fun Modifier.height4() = this.then(Modifier.padding(top = 6.dp))

/** Drawn logo: a living Triceratops that breathes and blinks. */
@Composable
fun LogoDino(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val t by inf.animateFloat(0f, 60f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "t")
    val b by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400), RepeatMode.Reverse), label = "b")
    Canvas(modifier.size(180.dp, 120.dp)) { dino(Dino.TRICERATOPS, dinoBox(size.width, size.height), Bone.entries.toSet(), 1f, t, 0f, false, b) }
}
