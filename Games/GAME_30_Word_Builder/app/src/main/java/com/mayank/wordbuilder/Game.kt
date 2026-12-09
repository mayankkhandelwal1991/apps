package com.mayank.wordbuilder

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
private val TileCols = listOf(Color(0xFFFF6B81), Color(0xFFFFB82E), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF8A3D))

@Composable
fun WordGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val spell = remember { Spell(Levels.level(n, today)) }
    val lv = spell.level
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var showing by remember { mutableStateOf<Word?>(null) }     // a finished word stays up for a moment
    var shakeTile by remember { mutableIntStateOf(-1) }
    var hintTile by remember { mutableIntStateOf(-1) }
    var panel by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val joy = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val bob by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(1_200), RepeatMode.Reverse), label = "bob")
    val spin by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_000, easing = LinearEasing)), label = "spin")
    BackHandler(onBack = onLevels)

    fun ask() { val w = spell.word; speaker.say(if (lv.sayWord) "Can you spell ${w.text.lowercase()}?" else "What is it? Spell it!") }
    LaunchedEffect(Unit) { delay(500); ask() }

    fun tap(i: Int) {
        if (showing != null || spell.done) return
        val before = spell.word
        val letter = spell.tiles.getOrNull(i)
        when (spell.tap(i)) {
            Tap.RIGHT -> { kit.sound.play("pop", 1f + spell.filled * .08f); speaker.say(letter.toString()); hintTile = -1 }
            Tap.WORD_DONE, Tap.ALL_DONE -> {
                kit.sound.play("complete"); hintTile = -1; showing = before
                scope.launch {
                    joy.snapTo(0f); joy.animateTo(1f, spring(Spring.DampingRatioMediumBouncy)); speaker.say(before.text.lowercase())
                    delay(1_400)
                    if (spell.done) {
                        if (n == Levels.DAILY) { if (spell.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", spell.stars) } else kit.prefs.setStars(n, spell.stars)
                        kit.sound.play("win"); kit.sound.buzz(40); speaker.say("You built all the words!"); delay(1_400); panel = true
                    } else { showing = null; joy.snapTo(0f); kit.sound.play("star"); ask(); tick++ }
                }
            }
            Tap.WRONG -> { kit.sound.play("error"); kit.sound.buzz(25); shakeTile = i; scope.launch { shake.snapTo(0f); shake.animateTo(1f, tween(350)); shakeTile = -1 } }
            Tap.USED, Tap.IGNORED -> {}
        }
        tick++
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "word_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                @Suppress("UNUSED_EXPRESSION") tick
                Column(Modifier.weight(1f)) {
                    Text(if (n == Levels.DAILY) "Daily words" else "Level $n", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Row(Modifier.testTag("round_${spell.round}")) {
                        for (k in 0 until Levels.ROUNDS) Box(Modifier.padding(end = 5.dp, top = 4.dp).size(12.dp).clip(CircleShape).background(if (k < spell.round) Color(0xFFFFD54F) else Color.White.copy(alpha = .35f)))
                    }
                }
                RoundButton("🔊", p.secondary, size = 48.dp, tag = "say") { kit.sound.play("click"); ask() }
                Spacer(Modifier.width(6.dp))
                RoundButton("💡", p.accent, size = 48.dp, enabled = showing == null && !spell.done, tag = "hint") { kit.sound.play("hint"); hintTile = spell.next() }
            }
            val w = showing ?: spell.word
            // the picture card
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 40.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(210.dp).shadow(12.dp, RoundedCornerShape(36.dp)).clip(RoundedCornerShape(36.dp))
                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF3D6)))).testTag("picture"), contentAlignment = Alignment.Center) {
                    if (showing != null) Canvas(Modifier.fillMaxSize()) {
                        for (k in 0 until 10) { val a = (spin * 2 * PI + k * PI / 5).toFloat(); val r = size.minDimension * (.25f + .2f * joy.value)
                            drawCircle(Party[k % 5].copy(alpha = joy.value), size.minDimension * .03f, center + Offset(cos(a) * r, sin(a) * r)) }
                    }
                    Text(w.emoji, fontSize = 110.sp, modifier = Modifier.offset(y = (bob * 6 - joy.value * 18).dp).scale(1f + joy.value * .15f).rotate(if (showing != null) sin(spin * 2 * PI.toFloat() * 2) * 10f else 0f))
                }
            }
            // the slots
            Row(Modifier.padding(8.dp).testTag("filled_${if (showing != null) w.text.length else spell.filled}"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((j, ch) in w.text.withIndex()) {
                    val have = showing != null || j < spell.filled
                    Box(Modifier.size(62.dp).scale(if (showing != null) 1f + joy.value * .1f else 1f).clip(RoundedCornerShape(16.dp))
                        .background(if (have) (if (showing != null) Color(0xFF2ECC71) else Color.White) else Color.White.copy(alpha = .3f))
                        .border(3.dp, if (!have && j == spell.filled) Color(0xFFFFD54F) else Color.Transparent, RoundedCornerShape(16.dp)).testTag("slot_$j"),
                        contentAlignment = Alignment.Center) {
                        if (have) Text("$ch", style = Kid.copy(fontSize = 34.sp, color = if (showing != null) Color.White else Ink))
                        else if (lv.ghost) Text("$ch", style = Kid.copy(fontSize = 34.sp, color = Color.White.copy(alpha = .4f)))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // the letter tiles
            @Suppress("UNUSED_EXPRESSION") tick
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp).alpha(if (showing != null) .3f else 1f), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                for ((i, ch) in spell.tiles.withIndex()) key(spell.round, i) {
                    val usedIt = i in spell.used
                    val sx = if (shakeTile == i) sin(shake.value * PI.toFloat() * 6) * 8f * (1 - shake.value) else 0f
                    val glow = hintTile == i
                    Box(Modifier.offset(x = sx.dp).size(if (spell.tiles.size > 5) 50.dp else 58.dp).scale(if (glow) 1f + (bob + 1) * .06f else 1f).alpha(if (usedIt) .15f else 1f)
                        .shadow(if (usedIt) 0.dp else 6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(TileCols[i % 6].copy(alpha = .8f), TileCols[i % 6])))
                        .border(if (glow) 4.dp else 0.dp, if (glow) Color(0xFFFFF59D) else Color.Transparent, RoundedCornerShape(16.dp))
                        .clickable(enabled = !usedIt && showing == null) { tap(i) }.testTag("tile_$i"), contentAlignment = Alignment.Center) {
                        Text("$ch", style = Kid.copy(fontSize = 30.sp, color = Color.White))
                    }
                }
            }
            Text(if (showing != null) w.text.lowercase().replaceFirstChar { it.uppercase() } + "!" else "Tap the letters in order", style = Kid.copy(fontSize = if (showing != null) 26.sp else 15.sp, color = Color.White),
                modifier = Modifier.padding(vertical = 16.dp).testTag(if (showing != null) "word_done" else "spelling"))
        }
        if (spell.done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Good spelling!", "Great words!", "Word builder!")[spell.stars - 1])
        Stars(spell.stars)
        Text(lv.words.joinToString("  ") { it.emoji }, fontSize = 30.sp)
        Text("${Levels.ROUNDS} words" + if (spell.mistakes > 0) " · ${spell.mistakes} oops" else " · no oops!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next words", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: A-B-C tiles hopping one after another. */
@Composable
fun LogoWord(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 3f, infiniteRepeatable(tween(1_800, easing = LinearEasing)), label = "k")
    Row(modifier, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        for ((i, ch) in "ABC".withIndex()) {
            val up = if (k.toInt() == i) sin((k - i) * PI.toFloat()) * 14f else 0f
            Box(Modifier.offset(y = (-up).dp).padding(4.dp).size(52.dp).shadow(6.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)).background(TileCols[i]), contentAlignment = Alignment.Center) {
                Text("$ch", style = Kid.copy(fontSize = 28.sp, color = Color.White))
            }
        }
    }
}
