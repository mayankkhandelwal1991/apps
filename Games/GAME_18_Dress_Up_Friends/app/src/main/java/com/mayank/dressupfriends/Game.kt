package com.mayank.dressupfriends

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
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
import com.mayank.gamekit.rememberSpeaker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
val catEmoji = mapOf(Cat.HAT to "🎩", Cat.TOP to "👕", Cat.BOTTOM to "👖", Cat.SHOES to "👟", Cat.EXTRA to "🎈")
private val catWord = mapOf(Cat.HAT to "hat", Cat.TOP to "top", Cat.BOTTOM to "trousers or skirt", Cat.SHOES to "shoes", Cat.EXTRA to "something extra")

@Composable
fun DressGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val ch = remember { Levels.challenge(n, today) }
    val outfit = remember { Outfit() }
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var tab by remember { mutableStateOf(ch.needs.first()) }
    var hints by remember { mutableIntStateOf(0) }
    var hinted by remember { mutableStateOf<Int?>(null) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    var wobble by remember { mutableStateOf(emptySet<Cat>()) }
    val joy = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "loop")
    val shake by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(120), RepeatMode.Reverse), label = "shake")
    val friend = Levels.friends[ch.friend]
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("${ch.theme.ask} Help ${friend.substringBefore(' ')} get dressed!") }

    fun wear(it: Item) {
        if (done) return
        val on = outfit.toggle(it); tick++; hinted = null
        scope.launch { pop.snapTo(.9f); pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy)) }
        if (!on) { kit.sound.play("pop", .8f); return }
        if (ch.theme in it.fits) { kit.sound.play("star", 1f + it.cat.ordinal * .08f); speaker.say(it.name) }
        else { kit.sound.play("tap"); speaker.say(it.name) }
    }
    fun ready() {
        if (done) return
        val miss = ch.missing(outfit)
        if (miss.isEmpty()) {
            done = true
            val stars = Levels.stars(hints)
            if (n == Levels.DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(n, stars)
            scope.launch {
                kit.sound.play("complete"); kit.sound.buzz(40)
                launch { repeat(3) { joy.animateTo(1f, tween(260)); joy.animateTo(.3f, tween(260)) }; joy.animateTo(1f, tween(200)) }
                delay(400); kit.sound.play("win"); speaker.say("Perfect for a ${ch.theme.label.lowercase()}!"); delay(1_900); panel = true
            }
        } else {
            hints++; kit.sound.play("error", 1.2f); wobble = miss.toSet(); tab = miss.first()
            speaker.say("Not quite. Choose a better ${catWord[miss.first()]}.")
            scope.launch { delay(900); wobble = emptySet() }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "dress_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(ch.theme.label, style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text((if (n == Levels.DAILY) "Daily outfit" else "Level $n") + " · $friend", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                RoundButton("💡", p.secondary, size = 48.dp, enabled = !done, tag = "hint") {
                    val miss = ch.missing(outfit).firstOrNull() ?: return@RoundButton
                    hints++; tab = miss; hinted = Wardrobe.of(miss).first { ch.theme in it.fits }.id; kit.sound.play("hint")
                }
            }
            // stage
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp).shadow(8.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).testTag("stage")) {
                Canvas(Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    drawStage(ch.theme, t)
                    val u = minOf(size.height / 2.6f, size.width / 2.2f)
                    val hop = joy.value * u * .12f * kotlin.math.abs(sin(t * 8 * PI.toFloat()))
                    drawFriend(ch.friend, outfit, Offset(size.width / 2, size.height * .56f - hop), u * pop.value, t, joy.value)
                    if (done) for (k in 0 until 8) { val a = k * PI / 4 + t * 2 * PI
                        drawCircle(Party[k % 5], u * .04f, Offset(size.width / 2 + (cos(a) * u * .9f).toFloat(), size.height * .45f + (sin(a) * u * .9f).toFloat())) }
                }
                if (done) Box(Modifier.fillMaxSize().testTag("dressed"))
                // checklist of what the theme needs
                Row(Modifier.align(Alignment.TopCenter).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    for (c in ch.needs) {
                        val ok = c !in ch.missing(outfit)
                        Box(Modifier.size(40.dp).graphicsLayer { translationX = if (c in wobble) shake * 10f else 0f }.clip(CircleShape)
                            .background(if (ok) Color(0xFF2ECC71) else Color.White.copy(alpha = .85f)).testTag(if (ok) "need_${c.name}_ok" else "need_${c.name}"), contentAlignment = Alignment.Center) {
                            Text(if (ok) "✔" else catEmoji[c]!!, style = Kid.copy(fontSize = 19.sp, color = Color.White))
                        }
                    }
                }
            }
            // category tabs
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (c in Cat.entries) {
                    val sel = c == tab
                    Box(Modifier.size(52.dp).scale(if (sel) 1.1f else 1f).clip(RoundedCornerShape(16.dp)).background(if (sel) Color.White else Color.White.copy(alpha = .45f))
                        .border(if (c in wobble) 3.dp else 0.dp, Color(0xFFFF4D6D), RoundedCornerShape(16.dp))
                        .clickable { tab = c; kit.sound.play("click") }.testTag("tab_${c.name}"), contentAlignment = Alignment.Center) { Text(catEmoji[c]!!, fontSize = 26.sp) }
                }
            }
            // wardrobe
            Row(Modifier.fillMaxWidth().height(96.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                @Suppress("UNUSED_EXPRESSION") tick
                for (item in Wardrobe.of(tab)) { val it = item
                    val worn = outfit.item(it.cat) == it
                    val glow = hinted == it.id
                    Box(Modifier.size(84.dp).graphicsLayer { val k = if (glow) 1f + .08f * sin(t * 12 * PI.toFloat()) else 1f; scaleX = k; scaleY = k }
                        .shadow(if (worn) 8.dp else 3.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                        .background(if (worn) Color(0xFFFFF3B0) else Color.White).border(if (glow) 4.dp else if (worn) 3.dp else 0.dp, if (glow) Color(0xFFFFC233) else p.primary, RoundedCornerShape(18.dp))
                        .clickable { wear(it) }.testTag(if (worn) "item_${it.id}_worn" else "item_${it.id}")) {
                        Canvas(Modifier.fillMaxSize()) { drawItem(it, Offset(size.width / 2, size.height / 2), size.minDimension * when { it.cat == Cat.EXTRA && it.look in listOf(1, 3, 6) -> .42f; it.cat == Cat.TOP || it.cat == Cat.HAT -> .62f; else -> .75f }, t) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("Take off all", p.accent, Modifier.weight(1f), emoji = "🧺", height = 54.dp, fontSize = 16, enabled = !done, tag = "clear") { outfit.clear(); tick++; kit.sound.play("pop") }
                BigButton("Ready!", p.secondary, Modifier.weight(1.3f), emoji = "✨", height = 54.dp, fontSize = 20, enabled = !done, tag = "ready") { ready() }
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        val stars = Levels.stars(hints)
        Title(listOf("All dressed!", "Looking good!", "Super stylish!")[stars - 1])
        Stars(stars)
        Text("Ready for the ${ch.theme.label.lowercase()}", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next friend", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: the bunny in a party hat, gently waving. */
@Composable
fun LogoDress(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "k")
    val o = remember { Outfit().also { it.toggle(Wardrobe.of(Cat.HAT)[3]); it.toggle(Wardrobe.of(Cat.TOP)[4]); it.toggle(Wardrobe.of(Cat.SHOES)[4]) } }
    Canvas(modifier) { drawFriend(1, o, Offset(size.width / 2, size.height * .58f), size.minDimension * .36f, k, .4f) }
}
