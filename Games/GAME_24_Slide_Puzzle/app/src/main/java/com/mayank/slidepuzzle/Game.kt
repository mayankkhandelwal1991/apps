package com.mayank.slidepuzzle

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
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

private val Ink = Color(0xFF2B2140)
private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

@Composable
fun SlideGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val board = remember { Levels.board(n, today) }
    val pic = Levels.picture(n, today)
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var numbers by remember { mutableStateOf(n <= 3) }
    var peek by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val lastPiece = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4_000, easing = LinearEasing)), label = "loop")
    val gap by animateDpAsState(if (done) 0.dp else 3.dp, tween(500), label = "gap")
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Slide the pieces to make the ${Levels.names[pic].lowercase()}!") }

    fun tap(tile: Int) {
        if (done) return
        val moved = board.tap(tile)
        if (moved.isEmpty()) { kit.sound.play("tap", .7f); return }
        tick++; kit.sound.play("click", 1f + (moved.size - 1) * .1f)
        if (board.solved) {
            done = true
            if (n == Levels.DAILY) { if (board.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", board.stars) } else kit.prefs.setStars(n, board.stars)
            scope.launch {
                delay(250); kit.sound.play("complete"); lastPiece.animateTo(1f, tween(600)); kit.sound.play("win"); kit.sound.buzz(40)
                speaker.say("You made the ${Levels.names[pic].lowercase()}!"); delay(1_800); panel = true
            }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "slide_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(Levels.names[pic], style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    @Suppress("UNUSED_EXPRESSION") tick
                    Text((if (n == Levels.DAILY) "Daily puzzle" else "Level $n") + " · ${board.moves} moves", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp), modifier = Modifier.testTag("moves_${board.moves}"))
                }
                RoundButton("🔢", if (numbers) p.secondary else Color.White.copy(alpha = .6f), size = 48.dp, tag = "numbers") { numbers = !numbers; kit.sound.play("click") }
                Spacer(Modifier.width(6.dp))
                RoundButton("👀", p.accent, size = 48.dp, enabled = !done, tag = "peek") { peek = true; kit.sound.play("hint"); scope.launch { delay(1_500); peek = false } }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                val side = minOf(maxWidth, maxHeight)
                val sidePx = with(LocalDensity.current) { side.toPx() }
                val cell = sidePx / board.size
                Box(Modifier.size(side).shadow(12.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(Color(0xFF2B2140)).testTag("board")) {
                    @Suppress("UNUSED_EXPRESSION") tick
                    for (tile in 0 until board.size * board.size) key(tile) {
                        val pos = board.posOf(tile)
                        val target = IntOffset(((pos % board.size) * cell).toInt(), ((pos / board.size) * cell).toInt())
                        val at by animateIntOffsetAsState(target, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "tile$tile")
                        val isBlank = tile == board.blankTile
                        Box(Modifier.offset { at }.size(with(LocalDensity.current) { cell.toDp() }).padding(gap / 2)
                            .alpha(if (isBlank) lastPiece.value else 1f)
                            .clip(RoundedCornerShape(if (done) 0.dp else 10.dp)).clipToBounds()
                            .then(if (isBlank) Modifier else Modifier.clickable { tap(tile) }).testTag(if (isBlank) "gap" else "tile_$tile")) {
                            Canvas(Modifier.fillMaxSize()) {
                                val col = tile % board.size; val row = tile / board.size
                                translate(-col * cell + gap.toPx() / 2, -row * cell + gap.toPx() / 2) { drawPicture(pic, t, sidePx, sidePx) }
                            }
                            if (numbers && !isBlank && !done) Box(Modifier.padding(4.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = .85f)).padding(horizontal = 6.dp)) {
                                Text("${tile + 1}", style = Kid.copy(fontSize = 14.sp, color = Ink))
                            }
                        }
                    }
                    if (peek) Canvas(Modifier.fillMaxSize().alpha(.95f).testTag("peeking")) { drawPicture(pic, t) }
                    if (done) Box(Modifier.fillMaxSize().testTag("solved"))
                }
            }
            Text(if (done) "" else "Tap a piece next to the gap to slide it", style = Kid.copy(fontSize = 15.sp, color = Color.White), modifier = Modifier.padding(bottom = 16.dp))
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("You did it!", "Great sliding!", "Puzzle master!")[board.stars - 1])
        Stars(board.stars)
        Text("${board.moves} moves", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next puzzle", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: the rocket picture cut in a 2×2 with one piece sliding. */
@Composable
fun LogoSlide(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_400, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val s = size.minDimension; val c = s / 2; val g = s * .03f
        val slide = (kotlin.math.sin(k * 2 * Math.PI).toFloat() * .5f + .5f) * c
        for (tile in 0..2) {
            val col = tile % 2; val row = tile / 2
            val dx = if (tile == 2) slide else 0f
            translate(col * c + dx, row * c) {
                clipRect(g, g, c - g, c - g) { translate(-col * c, -row * c) { drawPicture(1, k, s, s) } }
            }
        }
    }
}
