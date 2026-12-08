package com.mayank.happypetworld

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.GameBackground
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Title
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val Ink = Color(0xFF2B2140)
private enum class Mode { HOME, FEED, BATH, PLAY, SLEEP }

private fun now() = System.currentTimeMillis()
private fun today() = now() / 86_400_000L

@Composable
fun PetGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var pet by remember { mutableStateOf(Pet.decode(kit.prefs.string("pet"))?.passTime(now())) }
    val current = pet
    if (current == null) Adopt(onBack = exit) { kind, name -> pet = Pet(kind, name, updated = now()).also { kit.prefs.putString("pet", it.encode()) } }
    else Room(current, giftAtStart = daily, onChange = { pet = it.copy(updated = now()); kit.prefs.putString("pet", pet!!.encode()) }, onBack = { kit.ads.levelBreak(kit.activity) { exit() } })
}

// ---------------------------------------------------------------- adopt

@Composable
private fun Adopt(onBack: () -> Unit, onDone: (Int, String) -> Unit) {
    val kit = LocalKit.current
    var kind by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(Pets.names[0]) }
    val inf = rememberInfiniteTransition(label = "adopt")
    val bounce by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "b")
    BackHandler(onBack = onBack)
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Title("Choose your pet!", color = Color.White, size = 30)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (k in Pets.kinds.indices) {
                    val sel = k == kind
                    Column(Modifier.weight(1f).shadow(if (sel) 10.dp else 3.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
                        .background(if (sel) Color.White else Color.White.copy(alpha = .6f)).border(if (sel) 4.dp else 0.dp, kit.p.accent, RoundedCornerShape(24.dp))
                        .clickable { kind = k; kit.sound.play("pop", 1f + k * .1f) }.testTag("adopt_kind_$k").padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(Modifier.size(96.dp)) { drawPet(k, Offset(center.x, size.height * .48f - if (sel) bounce * 8f else 0f), size.minDimension * .3f, Look(happy = sel)) }
                        Text(Pets.kinds[k], style = Kid.copy(fontSize = 17.sp))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Pick a name", style = Kid.copy(color = Color.White, fontSize = 22.sp))
            Spacer(Modifier.height(8.dp))
            for (row in Pets.names.chunked(4)) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(4.dp)) {
                for (n in row) {
                    val sel = n == name
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(if (sel) kit.p.accent else Color.White.copy(alpha = .85f))
                        .clickable { name = n; kit.sound.play("click") }.testTag("adopt_name_$n").padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(n, style = Kid.copy(fontSize = 17.sp, color = if (sel) Color.White else Ink))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            BigButton("Adopt $name!", kit.p.secondary, Modifier.fillMaxWidth(), emoji = "💛", height = 64.dp, fontSize = 24, tag = "adopt_go") {
                kit.sound.play("win"); onDone(kind, name)
            }
        }
    }
}

// ---------------------------------------------------------------- room

private class Bubble(val x: Float, val y: Float, val r: Float)
private class Heart(val id: Int, val x: Float)

@Composable
private fun Room(petNow: Pet, giftAtStart: Boolean, onChange: (Pet) -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    // handlers and coroutines below always read the latest pet, never the one they were created with
    val pet by androidx.compose.runtime.rememberUpdatedState(petNow)
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf(Mode.HOME) }
    var shop by remember { mutableStateOf(false) }
    var gift by remember { mutableStateOf(giftAtStart && petNow.giftReady(today())) }
    var say by remember { mutableStateOf<String?>(null) }
    var sayId by remember { mutableIntStateOf(0) }
    val hearts = remember { mutableStateListOf<Heart>() }
    var heartId by remember { mutableIntStateOf(0) }
    val jump = remember { Animatable(0f) }
    val chew = remember { Animatable(0f) }
    var food by remember { mutableStateOf<Int?>(null) }
    val foodT = remember { Animatable(0f) }
    val bubbles = remember { mutableStateListOf<Bubble>() }
    val rinse = remember { Animatable(0f) }
    var throws by remember { mutableIntStateOf(0) }
    val ballT = remember { Animatable(0f) }
    var levelUp by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun speak(s: String) { say = s; sayId++ }
    fun change(n: Pet) { if (n.level > pet.level) { levelUp = true; kit.sound.play("win") }; onChange(n) }
    fun love(x: Float = .5f) { hearts += Heart(heartId++, x) }
    BackHandler { if (mode != Mode.HOME) { if (mode == Mode.SLEEP) change(pet.woke()); mode = Mode.HOME } else onBack() }

    // sleeping: energy comes back a little every second
    LaunchedEffect(mode) {
        if (mode == Mode.SLEEP) while (true) { delay(1_000); if (pet.energy < 100) onChange(pet.rest(4)) }
    }
    val sleeping by animateFloatAsState(if (mode == Mode.SLEEP) 1f else 0f, tween(700), label = "night")
    val inf = rememberInfiniteTransition(label = "pet")
    val breathe by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1300), RepeatMode.Reverse), label = "breathe")
    val wag by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(260), RepeatMode.Reverse), label = "wag")
    val blinkT by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3400)), label = "blink")
    val zz by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2200, easing = LinearEasing)), label = "zz")

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "room_back") { if (mode == Mode.SLEEP) change(pet.woke()); if (mode != Mode.HOME) mode = Mode.HOME else onBack() }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(pet.name, style = Kid.copy(color = Color.White, fontSize = 24.sp), modifier = Modifier.testTag("pet_name"))
                    Text("Love level ${pet.level}", style = Kid.copy(color = Color.White.copy(alpha = .92f), fontSize = 14.sp), modifier = Modifier.testTag("pet_level"))
                }
                Row(Modifier.shadow(4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(22.dp)) { drawCoin(center, size.minDimension * .45f) }
                    Text(" ${pet.coins}", style = Kid.copy(fontSize = 19.sp), modifier = Modifier.testTag("coins"))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NeedBar(0, pet.hunger, Modifier.weight(1f), "need_food"); NeedBar(1, pet.clean, Modifier.weight(1f), "need_clean")
                NeedBar(2, pet.fun_, Modifier.weight(1f), "need_fun"); NeedBar(3, pet.energy, Modifier.weight(1f), "need_energy")
            }
            Spacer(Modifier.height(8.dp))
            // ------------------------------------------------ the room
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().shadow(10.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).testTag("room")) {
                val wPx = constraints.maxWidth.toFloat(); val hPx = constraints.maxHeight.toFloat()
                val petC = Offset(wPx / 2, hPx * .55f); val petS = minOf(wPx, hPx) * .2f
                Canvas(Modifier.fillMaxSize()) { drawRoom(pet.room, sleeping, zz) }
                Canvas(Modifier.fillMaxSize()
                    .pointerInput(mode) {
                        detectTapGestures { o ->
                            if (busy) return@detectTapGestures
                            val onPet = (o - petC).getDistance() < petS * 1.6f
                            when (mode) {
                                Mode.HOME -> if (onPet) {
                                    kit.sound.play("pop", 1.3f); change(pet.petted()); love(o.x / wPx)
                                    scope.launch { jump.animateTo(1f, tween(140)); jump.animateTo(0f, spring(.35f, 300f)) }
                                    speak(listOf("Hee hee!", "I love you!", "That tickles!", "Yay!")[heartId % 4])
                                }
                                Mode.PLAY -> {}
                                else -> {}
                            }
                        }
                    }
                    .pointerInput(mode) {
                        if (mode != Mode.BATH) return@pointerInput
                        detectDragGestures { ch, _ ->
                            val o = ch.position
                            if (rinse.value > 0f || (o - petC).getDistance() > petS * 1.9f) return@detectDragGestures
                            if (bubbles.size < 60 && (bubbles.isEmpty() || (Offset(bubbles.last().x, bubbles.last().y) - o).getDistance() > petS * .18f)) {
                                bubbles += Bubble(o.x, o.y, petS * (.12f + Random.nextFloat() * .14f))
                                if (bubbles.size % 4 == 0) kit.sound.play("pop", 1.2f + Random.nextFloat() * .4f)
                                if (bubbles.size == 40) scope.launch {
                                    kit.sound.play("complete"); rinse.snapTo(0f); rinse.animateTo(1f, tween(1400, easing = LinearEasing))
                                    bubbles.clear(); rinse.snapTo(0f); change(pet.washed()); love(); speak("So fresh and clean!"); kit.sound.play("star")
                                }
                            }
                        }
                    }
                ) {
                    val blink = blinkT > .94f
                    val ball = if (mode == Mode.PLAY && ballT.value > 0f) Offset(wPx * (.12f + .38f * ballT.value), hPx * (.85f - sin(ballT.value * PI).toFloat() * .55f) - jump.value * 0f) else null
                    drawPet(pet.kind, petC + Offset(0f, -jump.value * petS * .9f), petS, Look(
                        blink = blink, breathe = breathe, wag = wag, mouth = chew.value,
                        sleeping = mode == Mode.SLEEP, sleepy = pet.energy < 30, dirt = pet.clean < 45 && rinse.value == 0f && bubbles.isEmpty(),
                        happy = jump.value > .05f || pet.mood > 75, hat = pet.hat))
                    for (b in bubbles) { drawCircle(Color.White.copy(alpha = .8f), b.r, Offset(b.x, b.y)); drawCircle(Color(0xFFB3E5FC), b.r, Offset(b.x, b.y), style = Stroke(b.r * .15f)); drawCircle(Color.White, b.r * .25f, Offset(b.x - b.r * .35f, b.y - b.r * .35f)) }
                    if (rinse.value > 0f) for (k in 0 until 24) {           // shower drops
                        val x = petC.x + (k % 8 - 3.5f) * petS * .35f; val y = (rinse.value * 2f * hPx + k * 37f) % hPx
                        drawLine(Color(0xFF7FD8FF), Offset(x, y), Offset(x, y + petS * .2f), petS * .05f, StrokeCap.Round)
                    }
                    food?.let { f -> val t = foodT.value; drawFood(f, Offset(wPx * (.2f + .3f * t), hPx * (.9f - .35f * t) - sin(t * PI).toFloat() * hPx * .15f), petS * .3f * (1f - t * .4f)) }
                    ball?.let { drawBall(it, petS * .22f) }
                    if (mode == Mode.SLEEP) for (k in 0 until 3) {
                        val f = (zz + k / 3f) % 1f
                        drawZ(petC + Offset(petS * (.6f + f * .6f), -petS * (1.1f + f * 1.2f)), petS * (.15f + f * .12f), Color.White.copy(alpha = 1f - f))
                    }
                }
                for (h in hearts) key(h.id) { FloatHeart(h, petC, petS) { hearts.remove(h) } }
                val wish = pet.wish
                val bubbleText = say ?: if (mode == Mode.HOME && wish != null) when (wish) { "hungry" -> "I'm hungry!"; "muddy" -> "Bath time?"; "bored" -> "Let's play!"; else -> "I'm sleepy..." } else null
                bubbleText?.let { t -> key(t, sayId) { SpeechBubble(t, Modifier.align(Alignment.TopCenter).padding(top = 14.dp)) { if (say != null) say = null } } }
            }
            Spacer(Modifier.height(10.dp))
            // ------------------------------------------------ bottom bar for each mode
            when (mode) {
                Mode.HOME -> Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    RoundButton("🍎", Color(0xFFFF6B6B), label = "Food", tag = "act_feed") { kit.sound.play("click"); mode = Mode.FEED }
                    RoundButton("🛁", Color(0xFF4FC3F7), label = "Bath", tag = "act_bath") { kit.sound.play("click"); bubbles.clear(); mode = Mode.BATH; speak("Rub me with soap!") }
                    RoundButton("⚽", Color(0xFF66BB6A), label = "Play", tag = "act_play") {
                        kit.sound.play("click"); if (pet.energy < 20) speak("Too sleepy to play...") else { throws = 0; mode = Mode.PLAY }
                    }
                    RoundButton("🌙", Color(0xFF7E57C2), label = "Sleep", tag = "act_sleep") { kit.sound.play("click"); mode = Mode.SLEEP }
                    RoundButton("🎁", p.accent.darker(0.1f), label = "Shop", tag = "act_shop") { kit.sound.play("click"); shop = true }
                }
                Mode.FEED -> Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    for ((i, f) in Foods.all.withIndex()) Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(enabled = !busy) {
                            if (pet.hunger >= 100) { speak("I'm full!"); kit.sound.play("error", 1.2f); return@clickable }
                            busy = true; food = i
                            scope.launch {
                                kit.sound.play("tap"); foodT.snapTo(0f); foodT.animateTo(1f, tween(500)); food = null
                                repeat(3) { kit.sound.play("pop", .8f + it * .1f); chew.animateTo(1f, tween(110)); chew.animateTo(0f, tween(110)) }
                                change(pet.feed(f)); love(); speak(listOf("Yum!", "Delicious!", "Mmm, more!", "Tasty!")[i]); busy = false
                            }
                        }.testTag("food_$i")) {
                        Box(Modifier.size(58.dp).shadow(5.dp, CircleShape).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.size(44.dp)) { drawFood(i, center, size.minDimension * .4f) }
                        }
                        Text(f.name, style = Kid.copy(color = Color.White, fontSize = 13.sp))
                    }
                    RoundButton("✅", p.secondary, label = "Done", tag = "mode_done") { mode = Mode.HOME }
                }
                Mode.BATH -> Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (rinse.value > 0f) "Rinse!" else "Scrub with your finger!", style = Kid.copy(color = Color.White, fontSize = 18.sp))
                        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = .4f))) {
                            Box(Modifier.fillMaxWidth(minOf(1f, bubbles.size / 40f)).height(16.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF4FC3F7)).testTag("soap"))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    RoundButton("✅", p.secondary, label = "Done", tag = "mode_done") { bubbles.clear(); mode = Mode.HOME }
                }
                Mode.PLAY -> Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    BigButton("Throw the ball", Color(0xFF66BB6A), Modifier.weight(1f), emoji = "⚽", height = 58.dp, fontSize = 20, enabled = !busy, tag = "play_throw") {
                        if (pet.energy < 20) { speak("I need a nap..."); return@BigButton }
                        busy = true
                        scope.launch {
                            kit.sound.play("tap"); ballT.snapTo(0f)
                            launch { delay(380); jump.animateTo(1f, tween(170)); jump.animateTo(0f, spring(.4f, 250f)) }
                            ballT.animateTo(1f, tween(650)); ballT.snapTo(0f)
                            throws++; change(pet.caught()); kit.sound.play("complete", 1f + throws * .05f); love()
                            speak(listOf("Got it!", "Again!", "Woo-hoo!", "Catch!")[throws % 4]); busy = false
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    RoundButton("✅", p.secondary, label = "Done", tag = "mode_done") { mode = Mode.HOME }
                }
                Mode.SLEEP -> Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.Center) {
                    BigButton("Wake up", p.accent.darker(0.1f), Modifier.fillMaxWidth(), emoji = "☀️", height = 58.dp, fontSize = 21, tag = "sleep_wake") {
                        change(pet.woke()); mode = Mode.HOME; kit.sound.play("star"); speak(if (pet.energy >= 90) "Good morning!" else "Yawn... still sleepy")
                    }
                }
            }
        }
        if (levelUp) Confetti(listOf(Color(0xFFFF8FB1), Color(0xFFFFC233), Color(0xFF7FD8FF), Color.White))
    }

    if (shop) ShopPanel(pet, onChange = { kit.sound.play("star"); change(it) }, onClose = { shop = false })
    if (gift) PopupPanel({ gift = false }) {
        Canvas(Modifier.size(90.dp)) { drawGift(center, size.minDimension * .4f) }
        Title("Daily gift!")
        Text("Here are 10 coins for ${pet.name}.", style = Kid.copy(fontSize = 17.sp, color = Color(0xFF6B6580)))
        BigButton("Open", p.secondary, Modifier.fillMaxWidth(), emoji = "🎁", height = 56.dp, fontSize = 21, tag = "gift_open") {
            change(pet.openGift(today())); gift = false; kit.sound.play("win"); love()
        }
    }
    if (giftAtStart && !pet.giftReady(today()) && !gift) LaunchedEffect(Unit) { speak("See you tomorrow for a new gift!") }
    if (levelUp) PopupPanel({ levelUp = false }) {
        Canvas(Modifier.size(100.dp)) { drawPet(pet.kind, Offset(center.x, size.height * .55f), size.minDimension * .3f, Look(happy = true, hat = pet.hat)) }
        Title("Love level ${pet.level}!")
        Text("${pet.name} loves you more and more. New things are open in the shop!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)))
        BigButton("Hooray!", p.secondary, Modifier.fillMaxWidth(), height = 54.dp, fontSize = 21, tag = "level_ok") { levelUp = false }
    }
}

@Composable
private fun NeedBar(kind: Int, value: Int, modifier: Modifier, tag: String) {
    val v by animateFloatAsState(value / 100f, tween(600), label = "need")
    val col = listOf(Color(0xFFFF6B6B), Color(0xFF4FC3F7), Color(0xFF66BB6A), Color(0xFF9575CD))[kind]
    val low = value < 45
    val inf = rememberInfiniteTransition(label = "low")
    val pulse by inf.animateFloat(1f, if (low) 1.15f else 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "p")
    Row(modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .9f)).padding(5.dp).testTag(tag), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(24.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }) { drawNeedIcon(kind, center, size.minDimension * .45f, col) }
        Spacer(Modifier.width(4.dp))
        Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(col.copy(alpha = .2f))) {
            Box(Modifier.fillMaxWidth(v).height(10.dp).clip(RoundedCornerShape(5.dp)).background(col))
        }
    }
}

@Composable
private fun SpeechBubble(text: String, modifier: Modifier, done: () -> Unit) {
    val s = remember { Animatable(.5f) }
    LaunchedEffect(Unit) { s.animateTo(1f, spring(.45f, 400f)); delay(1_800); done() }
    Box(modifier.graphicsLayer { scaleX = s.value; scaleY = s.value }.shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
        .background(Color.White).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text, style = Kid.copy(fontSize = 20.sp), modifier = Modifier.testTag("speech"))
    }
}

@Composable
private fun FloatHeart(h: Heart, petC: Offset, petS: Float, done: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(1100)); done() }
    Canvas(Modifier.fillMaxSize()) {
        val v = t.value
        drawHeart(Offset(petC.x + (h.x - .5f) * petS * 2f + sin(v * 9f) * petS * .2f, petC.y - petS * (1.2f + v * 1.8f)), petS * .2f * (1f + v * .4f), Color(0xFFFF4D6D).copy(alpha = 1f - v))
    }
}

@Composable
private fun ShopPanel(pet: Pet, onChange: (Pet) -> Unit, onClose: () -> Unit) {
    val kit = LocalKit.current
    var tab by remember { mutableIntStateOf(0) }
    PopupPanel(onClose) {
        Title("Shop")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((i, t) in listOf("Hats", "Rooms").withIndex())
                Box(Modifier.clip(RoundedCornerShape(16.dp)).background(if (tab == i) kit.p.primary else Color(0xFFEDE9F5)).clickable { tab = i; kit.sound.play("click") }
                    .testTag("shop_tab_$i").padding(horizontal = 20.dp, vertical = 8.dp)) { Text(t, style = Kid.copy(fontSize = 17.sp, color = if (tab == i) Color.White else Ink)) }
        }
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(if (tab == 0) Shop.hats else Shop.rooms) { item ->
                val owned = item.id in pet.owned; val worn = pet.hat == item.id || pet.room == item.id
                val locked = pet.level < item.level
                Column(Modifier.clip(RoundedCornerShape(16.dp)).background(if (worn) Color(0xFFE8F8EE) else Color(0xFFF6F3FB))
                    .border(if (worn) 3.dp else 0.dp, Color(0xFF2ECC71), RoundedCornerShape(16.dp))
                    .clickable {
                        when { owned -> onChange(pet.wear(item.id)); pet.canBuy(item.id) -> onChange(pet.buy(item.id).wear(item.id)); else -> kit.sound.play("error", 1.2f) }
                    }.testTag("shop_${item.id}").padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(60.dp)) {
                        if (item.id.startsWith("hat")) { drawPet(pet.kind, Offset(center.x, size.height * .62f), size.minDimension * .26f, Look(hat = item.id), headOnly = true) }
                        else drawRoom(item.id, 0f, 0f)
                    }
                    Text(item.name, style = Kid.copy(fontSize = 12.sp), maxLines = 1)
                    Text(when { worn -> "Wearing"; owned -> "Owned"; locked -> "Level ${item.level}"; else -> "${item.price} coins" },
                        style = Kid.copy(fontSize = 11.sp, color = if (!owned && (locked || pet.coins < item.price)) Color(0xFFB0A8C8) else Color(0xFF2E9E57)))
                }
            }
        }
        BigButton("Close", Color(0xFF8E8AA0), Modifier.fillMaxWidth(), height = 48.dp, fontSize = 17, tag = "shop_close") { onClose() }
    }
}

// ---------------------------------------------------------------- drawings (all original)

data class Look(
    val blink: Boolean = false, val breathe: Float = 0f, val wag: Float = 0f, val mouth: Float = 0f,
    val sleeping: Boolean = false, val sleepy: Boolean = false, val dirt: Boolean = false, val happy: Boolean = false, val hat: String = "hat_none",
)

private val furs = listOf(Triple(Color(0xFFD9A066), Color(0xFFA86F3C), Color(0xFFFFF1DC)), Triple(Color(0xFFFFB25C), Color(0xFFE8892E), Color(0xFFFFF3E3)), Triple(Color(0xFFF4F0F7), Color(0xFFFFB3C7), Color.White))

/** Puppy (0), kitten (1) or bunny (2), sitting; [s] = head radius. */
fun DrawScope.drawPet(kind: Int, c: Offset, s: Float, look: Look, headOnly: Boolean = false) {
    val (fur, dark, belly) = furs[kind]
    val head = c + Offset(0f, -s * .15f - look.breathe * s * .03f)
    if (!headOnly) {
        // tail
        rotate(look.wag * (if (look.sleeping) 4f else 18f), c + Offset(s * .7f, s * 1.3f)) {
            when (kind) {
                0 -> drawLine(dark, c + Offset(s * .7f, s * 1.3f), c + Offset(s * 1.25f, s * .85f), s * .22f, StrokeCap.Round)
                1 -> { val t = Path().apply { moveTo(c.x + s * .7f, c.y + s * 1.35f); quadraticTo(c.x + s * 1.5f, c.y + s * 1.3f, c.x + s * 1.3f, c.y + s * .6f) }; drawPath(t, fur, style = Stroke(s * .22f, cap = StrokeCap.Round)) }
                else -> drawCircle(Color.White, s * .26f, c + Offset(s * .8f, s * 1.3f))
            }
        }
        drawOval(Brush.verticalGradient(listOf(fur.lighter(0.1f), fur), c.y + s * .4f, c.y + s * 1.9f), c + Offset(-s * .85f, s * .45f - look.breathe * s * .04f), Size(s * 1.7f, s * 1.45f + look.breathe * s * .06f))
        drawOval(belly, c + Offset(-s * .5f, s * .8f), Size(s, s * 1.0f))
        for (dx in listOf(-.48f, .48f)) drawOval(if (kind == 2) Color.White else dark, c + Offset(dx * s - s * .28f, s * 1.65f), Size(s * .56f, s * .32f))
    }
    // ears
    when (kind) {
        0 -> for (dx in listOf(-1f, 1f)) drawOval(dark, head + Offset(dx * s * .85f - s * .28f, -s * .45f), Size(s * .56f, s * 1.05f))
        1 -> for (dx in listOf(-1f, 1f)) { val e = Path().apply { moveTo(head.x + dx * s * .9f, head.y - s * .1f); lineTo(head.x + dx * s * .75f, head.y - s * 1.05f); lineTo(head.x + dx * s * .2f, head.y - s * .78f); close() }; drawPath(e, fur); val i = Path().apply { moveTo(head.x + dx * s * .75f, head.y - s * .3f); lineTo(head.x + dx * s * .7f, head.y - s * .85f); lineTo(head.x + dx * s * .35f, head.y - s * .68f); close() }; drawPath(i, Color(0xFFFF9EB5)) }
        else -> for (dx in listOf(-.38f, .38f)) { drawOval(fur, head + Offset(dx * s - s * .22f, -s * 1.85f), Size(s * .44f, s * 1.3f)); drawOval(dark, head + Offset(dx * s - s * .11f, -s * 1.7f), Size(s * .22f, s * 1.0f)) }
    }
    drawCircle(Brush.radialGradient(listOf(fur.lighter(0.25f), fur), head - Offset(s * .3f, s * .3f), s * 1.4f), s, head)
    drawOval(belly, head + Offset(-s * .45f, s * .05f), Size(s * .9f, s * .7f))
    if (look.dirt) for ((dx, dy) in listOf(-.5f to -.3f, .55f to .1f, -.1f to .6f)) drawOval(Color(0xFF8D6E63).copy(alpha = .55f), head + Offset(dx * s - s * .15f, dy * s), Size(s * .3f, s * .2f))
    // eyes
    for (dx in listOf(-.38f, .38f)) {
        val e = head + Offset(dx * s, -s * .2f)
        when {
            look.sleeping || look.blink -> drawArc(Ink, 20f, 140f, false, e - Offset(s * .14f, s * .1f), Size(s * .28f, s * .2f), style = Stroke(s * .07f, cap = StrokeCap.Round))
            look.happy -> drawArc(Ink, 200f, 140f, false, e - Offset(s * .14f, s * .06f), Size(s * .28f, s * .22f), style = Stroke(s * .08f, cap = StrokeCap.Round))
            else -> {
                drawCircle(Ink, s * .15f, e); drawCircle(Color.White, s * .055f, e + Offset(-s * .05f, -s * .06f))
                if (look.sleepy) drawRect(furs[kind].first, e - Offset(s * .17f, s * .17f), Size(s * .34f, s * .13f))
            }
        }
    }
    // nose and mouth
    drawOval(if (kind == 0) Ink else Color(0xFFFF7A9A), head + Offset(-s * .13f, s * .1f), Size(s * .26f, s * .18f))
    if (look.mouth > .05f) drawOval(Color(0xFFB23A55), head + Offset(-s * .16f, s * .3f), Size(s * .32f, s * .3f * look.mouth + s * .05f))
    else drawArc(Ink, 20f, 140f, false, head + Offset(-s * .2f, s * .18f), Size(s * .4f, s * .28f), style = Stroke(s * .06f, cap = StrokeCap.Round))
    if (kind == 1) for (dy in listOf(-.02f, .1f)) for (dx in listOf(-1f, 1f)) drawLine(Ink.copy(alpha = .6f), head + Offset(dx * s * .45f, s * (.2f + dy)), head + Offset(dx * s * .95f, s * (.12f + dy * 1.6f)), s * .025f)
    for (dx in listOf(-.66f, .66f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .45f), s * .13f, head + Offset(dx * s, s * .12f))
    drawHat(look.hat, head + Offset(0f, -s * .9f), s)
}

private fun DrawScope.drawHat(id: String, top: Offset, s: Float) {
    when (id) {
        "hat_party" -> { val p = Path().apply { moveTo(top.x - s * .38f, top.y + s * .12f); lineTo(top.x, top.y - s * .75f); lineTo(top.x + s * .38f, top.y + s * .12f); close() }
            drawPath(p, Color(0xFFFF4D6D)); for (k in 0 until 3) drawCircle(Color(0xFFFFE45C), s * .06f, top + Offset((k - 1) * s * .15f, -s * .05f - k % 2 * s * .2f)); drawCircle(Color(0xFFFFC233), s * .1f, top - Offset(0f, s * .78f)) }
        "hat_bow" -> { for (dx in listOf(-1f, 1f)) { val p = Path().apply { moveTo(top.x + dx * s * .45f, top.y + s * .05f); lineTo(top.x + dx * s * .05f, top.y + s * .25f); lineTo(top.x + dx * s * .05f, top.y - s * .1f); close() }
            drawPath(Path().apply { moveTo(top.x + s * .4f, top.y); lineTo(top.x + s * .05f, top.y + s * .15f) }, Color.Transparent); drawOval(Color(0xFFFF6FA5), top + Offset(dx * s * .05f + (if (dx < 0) -s * .45f else 0f), -s * .12f), Size(s * .45f, s * .32f)) }
            drawCircle(Color(0xFFE0447F), s * .1f, top + Offset(0f, s * .04f)) }
        "hat_cap" -> { drawArc(Color(0xFF3D8BFF), 180f, 180f, true, top + Offset(-s * .55f, -s * .3f), Size(s * 1.1f, s * .8f)); drawOval(Color(0xFF2A6FD6), top + Offset(-s * .15f, s * .02f), Size(s * .85f, s * .18f)); drawCircle(Color.White, s * .06f, top + Offset(0f, -s * .3f)) }
        "hat_flower" -> { val c = top + Offset(s * .45f, s * .1f); for (k in 0 until 5) { val a = k * 2 * PI / 5; drawCircle(Color(0xFFFF8FB1), s * .13f, c + Offset((s * .15f * cos(a)).toFloat(), (s * .15f * sin(a)).toFloat())) }; drawCircle(Color(0xFFFFC233), s * .09f, c) }
        "hat_crown" -> { val p = Path().apply { moveTo(top.x - s * .42f, top.y + s * .12f); lineTo(top.x - s * .42f, top.y - s * .3f); lineTo(top.x - s * .2f, top.y - s * .08f); lineTo(top.x, top.y - s * .42f); lineTo(top.x + s * .2f, top.y - s * .08f); lineTo(top.x + s * .42f, top.y - s * .3f); lineTo(top.x + s * .42f, top.y + s * .12f); close() }
            drawPath(p, Color(0xFFFFC233)); drawPath(p, Color(0xFFE09A00), style = Stroke(s * .03f)); for (dx in listOf(-.25f, 0f, .25f)) drawCircle(listOf(Color(0xFFFF4D6D), Color(0xFF3D8BFF), Color(0xFF2ECC71))[((dx + .25f) * 4).toInt().coerceIn(0, 2)], s * .06f, top + Offset(dx * s, 0f)) }
        else -> {}
    }
}

private fun roomColor(id: String) = when (id) {
    "room_peach" -> Color(0xFFFFD3B6); "room_mint" -> Color(0xFFBFF0D4); "room_lilac" -> Color(0xFFE0CCFF); "room_night" -> Color(0xFF3B3F8F); else -> Color(0xFFBDE6FF)
}

private fun DrawScope.drawRoom(id: String, night: Float, twinkle: Float) {
    val w = size.width; val h = size.height; val wall = roomColor(id)
    drawRect(Brush.verticalGradient(listOf(wall.lighter(0.15f), wall)), size = Size(w, h * .72f))
    if (id == "room_night") for (k in 0 until 14) drawCircle(Color.White.copy(alpha = .5f + .5f * sin(twinkle * 6f + k).toFloat().let { it * it }), w * .006f, Offset((k * 97 % 100) / 100f * w, (k * 61 % 60) / 100f * h))
    else for (k in 0 until 6) drawCircle(Color.White.copy(alpha = .25f), w * .02f, Offset((k * 37 % 100) / 100f * w, (k * 53 % 50 + 8) / 100f * h))
    // window with sky (dark at night)
    val win = Offset(w * .08f, h * .1f); val ws = Size(w * .26f, h * .22f)
    drawRoundRect(Color.White, win - Offset(6f, 6f), Size(ws.width + 12f, ws.height + 12f), CornerRadius(14f))
    drawRoundRect(androidx.compose.ui.graphics.lerp(Color(0xFF8FD3FF), Color(0xFF1C1F4A), night), win, ws, CornerRadius(10f))
    if (night > .5f) drawCircle(Color(0xFFFFF3B0), ws.height * .2f, win + Offset(ws.width * .7f, ws.height * .35f)) else drawCircle(Color(0xFFFFD54F), ws.height * .18f, win + Offset(ws.width * .7f, ws.height * .35f))
    drawLine(Color.White, win + Offset(ws.width / 2, 0f), win + Offset(ws.width / 2, ws.height), 5f)
    // floor and rug
    drawRect(Brush.verticalGradient(listOf(Color(0xFFF2C98F), Color(0xFFE0B070)), h * .72f, h), Offset(0f, h * .72f), Size(w, h * .28f))
    drawOval(Color(0xFFFF8FB1).copy(alpha = .7f), Offset(w * .18f, h * .8f), Size(w * .64f, h * .14f))
    drawOval(Color(0xFFFFC2D4).copy(alpha = .8f), Offset(w * .26f, h * .83f), Size(w * .48f, h * .08f))
    if (night > 0f) drawRect(Color(0xFF0D0B2E).copy(alpha = .55f * night))
}

private fun DrawScope.drawNeedIcon(kind: Int, c: Offset, r: Float, col: Color) {
    when (kind) {
        0 -> drawFood(0, c, r)
        1 -> { val p = Path().apply { moveTo(c.x, c.y - r); cubicTo(c.x + r * .9f, c.y, c.x + r * .7f, c.y + r, c.x, c.y + r); cubicTo(c.x - r * .7f, c.y + r, c.x - r * .9f, c.y, c.x, c.y - r) }; drawPath(p, col) }
        2 -> drawBall(c, r * .9f)
        else -> { drawCircle(col, r * .85f, c); drawCircle(Color.White, r * .75f, c + Offset(r * .4f, -r * .3f)) }
    }
}

private fun DrawScope.drawFood(i: Int, c: Offset, r: Float) {
    when (i) {
        0 -> { drawCircle(Color(0xFFFF4D6D), r * .85f, c + Offset(0f, r * .1f)); drawLine(Color(0xFF6D4C41), c - Offset(0f, r * .6f), c - Offset(-r * .1f, r * 1.0f), r * .12f); drawOval(Color(0xFF43A047), c + Offset(r * .05f, -r * 1.05f), Size(r * .5f, r * .28f)) }
        1 -> { val p = Path().apply { moveTo(c.x - r * .3f, c.y - r * .6f); lineTo(c.x + r * .3f, c.y - r * .6f); lineTo(c.x, c.y + r); close() }; drawPath(p, Color(0xFFFF8A3D)); for (dx in listOf(-.15f, 0f, .15f)) drawLine(Color(0xFF43A047), c + Offset(dx * r, -r * .6f), c + Offset(dx * r * 2, -r), r * .1f, StrokeCap.Round) }
        2 -> { drawRoundRect(Color(0xFFD7B48A), c - Offset(r * .7f, r * .25f), Size(r * 1.4f, r * .5f), CornerRadius(r * .2f)); for (dx in listOf(-1f, 1f)) for (dy in listOf(-1f, 1f)) drawCircle(Color(0xFFD7B48A), r * .24f, c + Offset(dx * r * .7f, dy * r * .22f)) }
        else -> { drawCircle(Color(0xFFD9A066), r * .85f, c); for ((dx, dy) in listOf(-.35f to -.2f, .3f to -.35f, .1f to .3f, -.25f to .4f, .45f to .15f)) drawCircle(Color(0xFF6D4C41), r * .11f, c + Offset(dx * r, dy * r)) }
    }
}

private fun DrawScope.drawBall(c: Offset, r: Float) {
    drawCircle(Color.White, r, c); drawCircle(Ink, r, c, style = Stroke(r * .08f))
    val p = Path().apply { for (k in 0 until 5) { val a = -PI / 2 + k * 2 * PI / 5; val x = c.x + (r * .38f * cos(a)).toFloat(); val y = c.y + (r * .38f * sin(a)).toFloat(); if (k == 0) moveTo(x, y) else lineTo(x, y) }; close() }
    drawPath(p, Ink)
}

private fun DrawScope.drawZ(c: Offset, s: Float, col: Color) {
    val p = Path().apply { moveTo(c.x - s / 2, c.y - s / 2); lineTo(c.x + s / 2, c.y - s / 2); lineTo(c.x - s / 2, c.y + s / 2); lineTo(c.x + s / 2, c.y + s / 2) }
    drawPath(p, col, style = Stroke(s * .18f, cap = StrokeCap.Round))
}

private fun DrawScope.drawHeart(c: Offset, r: Float, col: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y + r * .8f)
        cubicTo(c.x - r * 1.3f, c.y - r * .1f, c.x - r * .6f, c.y - r * 1.1f, c.x, c.y - r * .4f)
        cubicTo(c.x + r * .6f, c.y - r * 1.1f, c.x + r * 1.3f, c.y - r * .1f, c.x, c.y + r * .8f)
    }
    drawPath(p, col)
}

private fun DrawScope.drawCoin(c: Offset, r: Float) { drawCircle(Color(0xFFFFC233), r, c); drawCircle(Color(0xFFE09A00), r * .7f, c, style = Stroke(r * .14f)) }

private fun DrawScope.drawGift(c: Offset, r: Float) {
    drawRoundRect(Color(0xFFFF4D6D), c - Offset(r, r * .5f), Size(r * 2, r * 1.5f), CornerRadius(r * .15f))
    drawRect(Color(0xFFFF7A90), c - Offset(r * 1.1f, r * .75f), Size(r * 2.2f, r * .4f))
    drawRect(Color(0xFFFFC233), c - Offset(r * .15f, r * .75f), Size(r * .3f, r * 1.75f))
    for (dx in listOf(-1f, 1f)) drawOval(Color(0xFFFFC233), c + Offset(dx * r * .1f + (if (dx < 0) -r * .5f else 0f), -r * 1.05f), Size(r * .5f, r * .32f))
}

/** Drawn logo for splash and menu: the puppy with a party hat. */
@androidx.compose.runtime.Composable
fun LogoPet(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val wag by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(300), RepeatMode.Reverse), label = "w")
    val br by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "b")
    Canvas(modifier) { drawPet(0, Offset(center.x, size.height * .42f), size.minDimension * .2f, Look(wag = wag, breathe = br, happy = true, hat = "hat_party")) }
}
