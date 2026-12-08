package com.mayank.babypianomusic

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

private val Ink = Color(0xFF2B2140)
val KeyColors = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF1EC8C8), Color(0xFF3D8BFF), Color(0xFFA259FF), Color(0xFFFF6FB5))
private val singerNames = listOf("Kitty", "Puppy", "Duck", "Froggy", "Cow", "Piggy", "Chick", "Bear")

private sealed interface Place { object Home : Place; data class Free(val instrument: Int) : Place; object Book : Place; data class Play(val song: Int, val daily: Boolean) : Place }

@Composable
fun PianoGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var place by remember { mutableStateOf<Place>(if (daily) Place.Play(Songs.daily(System.currentTimeMillis() / 86_400_000L), true) else Place.Home) }
    when (val pl = place) {
        Place.Home -> Home(onFree = { place = Place.Free(it) }, onSongs = { place = Place.Book }, onBack = exit)
        is Place.Free -> FreePlay(pl.instrument, onInstrument = { place = Place.Free(it) }, onBack = { place = Place.Home })
        Place.Book -> SongBook(onPick = { place = Place.Play(it, false) }, onBack = { place = Place.Home })
        is Place.Play -> key(pl) { SongPlay(pl.song, pl.daily, onBook = { if (pl.daily) exit() else place = Place.Book }, onNext = { place = Place.Play(it, false) }) }
    }
    LaunchedEffect(place) { kit.sound.play("click") }
}

// ---------------------------------------------------------------- home

@Composable
private fun Home(onFree: (Int) -> Unit, onSongs: () -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 50.dp, tag = "home_back", onClick = onBack)
                Spacer(Modifier.width(12.dp)); Text("Let's make music!", style = Kid.copy(color = Color.White, fontSize = 25.sp))
            }
            for (i in Keys.instruments.indices) Card(Keys.instrumentNames[i], listOf("Animals sing every note", "Tap the bright wooden bars", "Ring the shiny bells")[i],
                listOf(Color(0xFFFF8FB1), Color(0xFFFFB25C), Color(0xFF7FC8FF))[i], "home_instr_$i", { onFree(i) }) { m -> Canvas(m) { instrumentIcon(i) } }
            Card("Song book", "Play 10 songs by following the lights", Color(0xFF8E6CFF), "home_songs", onSongs) { m -> Canvas(m) { drawNote(center, size.minDimension * .4f, Color(0xFF8E6CFF)) } }
            Spacer(Modifier.weight(1f))
            kit.ads.Banner()
        }
    }
}

@Composable
private fun Card(title: String, sub: String, color: Color, tag: String, onClick: () -> Unit, art: @Composable (Modifier) -> Unit) {
    val kit = LocalKit.current
    Row(Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.horizontalGradient(listOf(color.lighter(0.2f), color))).clickable { kit.sound.play("tap"); onClick() }.testTag(tag).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(70.dp).clip(RoundedCornerShape(20.dp)).background(Color.White), contentAlignment = Alignment.Center) { art(Modifier.size(56.dp)) }
        Spacer(Modifier.width(14.dp))
        Column { Text(title, style = Kid.copy(color = Color.White, fontSize = 22.sp)); Text(sub, style = Kid.copy(color = Color.White.copy(alpha = .92f), fontSize = 14.sp)) }
    }
}

// ---------------------------------------------------------------- free play

@Composable
private fun FreePlay(instrument: Int, onInstrument: (Int) -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    var played by remember { mutableIntStateOf(0) }
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 48.dp, tag = "free_back", onClick = onBack)
                Spacer(Modifier.weight(1f))
                for (i in Keys.instruments.indices) {
                    val sel = i == instrument
                    Box(Modifier.padding(horizontal = 4.dp).size(if (sel) 56.dp else 46.dp).shadow(4.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(if (sel) Color.White else Color.White.copy(alpha = .6f)).clickable { onInstrument(i) }.testTag("instr_$i"), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(36.dp)) { instrumentIcon(i) }
                    }
                }
            }
            Text(Keys.instrumentNames[instrument], style = Kid.copy(color = Color.White, fontSize = 28.sp), modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(if (played == 0) "Tap the keys!" else "$played notes played", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 15.sp),
                modifier = Modifier.align(Alignment.CenterHorizontally).testTag("played"))
            Instrument(instrument, glow = null, enabled = true, Modifier.weight(1f).fillMaxWidth().padding(10.dp)) { played++ }
        }
    }
}

private class Floaty(val id: Int, val key: Int)

/** The playable instrument. [glow] lights one key (song mode). [onPress] gets each pressed key after the note sounds. */
@Composable
private fun Instrument(instrument: Int, glow: Int?, enabled: Boolean, modifier: Modifier, shakeKey: Map<Int, Int> = emptyMap(), demo: Int? = null, demoTick: Int = 0, onPress: (Int) -> Unit) {
    val kit = LocalKit.current
    val pressed = remember { mutableStateMapOf<Int, Boolean>() }
    val floaties = remember { mutableStateListOf<Floaty>() }
    var fid by remember { mutableIntStateOf(0) }
    val inf = rememberInfiniteTransition(label = "keys")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "pulse")
    LaunchedEffect(demoTick) { demo?.let { floaties += Floaty(fid++, it) } }
    BoxWithConstraints(modifier) {
        val kw = constraints.maxWidth / Keys.COUNT.toFloat(); val kh = constraints.maxHeight.toFloat()
        Row(Modifier.fillMaxSize()) {
            for (k in 0 until Keys.COUNT) {
                val bounce = remember { Animatable(0f) }
                val shake = remember { Animatable(0f) }
                LaunchedEffect(pressed[k]) { if (pressed[k] == true) { bounce.snapTo(1f) } else bounce.animateTo(0f, spring(.3f, 260f)) }
                LaunchedEffect(demoTick) { if (demo == k) { bounce.snapTo(1f); bounce.animateTo(0f, spring(.3f, 200f)) } }
                LaunchedEffect(shakeKey[k]) { if ((shakeKey[k] ?: 0) > 0) { repeat(3) { shake.animateTo(1f, tween(40)); shake.animateTo(-1f, tween(80)) }; shake.animateTo(0f, tween(40)) } }
                Canvas(Modifier.weight(1f).fillMaxHeight()
                    .pointerInput(enabled) {
                        if (!enabled) return@pointerInput
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            kit.sound.play(Keys.sound(instrument, k)); pressed[k] = true; floaties += Floaty(fid++, k); onPress(k)
                            waitForUpOrCancellation(); pressed[k] = false
                        }
                    }.testTag("key_$k")) {
                    val lit = glow == k
                    when (instrument) {
                        0 -> pianoKey(k, bounce.value, if (lit) pulse else -1f, shake.value)
                        1 -> xyloBar(k, bounce.value, if (lit) pulse else -1f, shake.value)
                        else -> bell(k, bounce.value, if (lit) pulse else -1f, shake.value)
                    }
                }
            }
        }
        for (f in floaties) key(f.id) {
            val t = remember { Animatable(0f) }
            LaunchedEffect(Unit) { t.animateTo(1f, tween(1_000)); floaties.remove(f) }
            Canvas(Modifier.fillMaxSize()) {
                val x = (f.key + .5f) * kw + sin(t.value * 9f + f.id) * kw * .2f; val y = kh * .18f - t.value * kh * .2f
                drawNote(Offset(x, y), kw * .28f * (1f - t.value * .3f), KeyColors[f.key].copy(alpha = 1f - t.value))
            }
        }
    }
}

// ---------------------------------------------------------------- songs

@Composable
private fun SongBook(onPick: (Int) -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 48.dp, tag = "book_back", onClick = onBack)
                Spacer(Modifier.width(12.dp)); Text("Song book", style = Kid.copy(color = Color.White, fontSize = 26.sp))
            }
            LazyColumn(Modifier.weight(1f).testTag("songbook"), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(Songs.all) { i, s ->
                    val stars = kit.prefs.stars(i + 1)
                    Row(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
                        .clickable { kit.sound.play(Keys.sound(0, i % 8)); onPick(i) }.testTag("song_$i").padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(KeyColors[i % 8]), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", style = Kid.copy(color = Color.White, fontSize = 20.sp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, style = Kid.copy(fontSize = 18.sp))
                            Text("${s.notes.size} notes", style = Kid.copy(fontSize = 12.sp, color = Color(0xFF8E8AA0)))
                        }
                        Text("★".repeat(stars) + "☆".repeat(3 - stars), style = Kid.copy(fontSize = 20.sp, color = Color(0xFFFFB300)))
                    }
                }
            }
            kit.ads.Banner()
        }
    }
}

@Composable
private fun SongPlay(index: Int, daily: Boolean, onBook: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val song = Songs.all[index]
    val follow = remember { Follow(song) }
    val scope = rememberCoroutineScope()
    var pos by remember { mutableIntStateOf(0) }
    var instrument by remember { mutableIntStateOf(kit.prefs.int("song_instr", 0)) }
    var demo by remember { mutableStateOf<Int?>(null) }
    var demoTick by remember { mutableIntStateOf(0) }
    var playingDemo by remember { mutableStateOf(false) }
    val shake = remember { mutableStateMapOf<Int, Int>() }
    var done by remember { mutableStateOf(false) }
    val today = System.currentTimeMillis() / 86_400_000L
    BackHandler(onBack = onBook)

    fun listen() {
        if (playingDemo) return
        playingDemo = true
        scope.launch {
            delay(300)
            for ((k, n) in song.notes.withIndex()) {
                demo = n; demoTick++; kit.sound.play(Keys.sound(instrument, n))
                delay(if (song.beats[k] == 2) 700L else 380L); demo = null; delay(40)
            }
            playingDemo = false
        }
    }
    LaunchedEffect(Unit) { delay(500); if (!kit.prefs.bool("heard_$index")) { kit.prefs.putBool("heard_$index", true); listen() } }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "play_back", onClick = onBook)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(song.name, style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text(if (playingDemo) "Listen..." else "Tap the glowing key", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                RoundButton("👂", p.secondary, size = 48.dp, enabled = !playingDemo, tag = "listen") { listen() }
                Spacer(Modifier.width(6.dp))
                RoundButton("🔁", p.accent, size = 48.dp, tag = "switch_instr") { instrument = (instrument + 1) % Keys.instruments.size; kit.prefs.putInt("song_instr", instrument) }
            }
            // progress: one dot per note
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(18.dp).testTag("progress_$pos"), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (k in song.notes.indices) Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(4.dp))
                    .background(if (k < pos) KeyColors[song.notes[k]] else Color.White.copy(alpha = .35f)))
            }
            Spacer(Modifier.height(6.dp))
            // the next few notes as coloured singers' names, the first one big
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                for ((j, n) in song.notes.drop(pos).take(5).withIndex())
                    Box(Modifier.padding(3.dp).size(if (j == 0) 54.dp else 36.dp).clip(RoundedCornerShape(14.dp)).background(KeyColors[n].copy(alpha = if (j == 0) 1f else .6f)),
                        contentAlignment = Alignment.Center) { Text(Keys.names[n], style = Kid.copy(color = Color.White, fontSize = if (j == 0) 18.sp else 12.sp)) }
            }
            Instrument(instrument, glow = if (playingDemo || done) demo else follow.next, enabled = !playingDemo && !done,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(10.dp), shakeKey = shake, demo = if (playingDemo) demo else null, demoTick = demoTick) { k ->
                when (follow.press(k)) {
                    Follow.Press.RIGHT -> pos = follow.pos
                    Follow.Press.WRONG -> { shake[k] = (shake[k] ?: 0) + 1; kit.sound.buzz(30) }
                    Follow.Press.DONE -> {
                        pos = follow.pos
                        if (!done) {
                            done = true
                            if (daily) { if (follow.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", follow.stars) } else kit.prefs.setStars(index + 1, follow.stars)
                            scope.launch { delay(600); kit.sound.play("win") }
                        }
                    }
                }
            }
        }
        if (done) Confetti(KeyColors)
    }
    if (done) PopupPanel({}, dismissible = false) {
        Title(listOf("Nice music!", "Great playing!", "Super star!")[follow.stars - 1])
        Stars(follow.stars)
        Text("You played ${song.name}!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (!daily && index < Songs.all.size - 1)
            BigButton("Next song", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onNext(index + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onNext(index) } }
        BigButton(if (daily) "Back" else "Song book", p.primary, Modifier.fillMaxWidth(), emoji = "🎵", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onBook() } }
    }
}

// ---------------------------------------------------------------- drawings (all original)

/** One animal head per key; [open] makes it sing. */
fun DrawScope.drawSinger(k: Int, c: Offset, r: Float, open: Float) {
    val fur = listOf(Color(0xFFFFA24C), Color(0xFFC98B55), Color(0xFFFFE45C), Color(0xFF7ED36B), Color(0xFFF4F0F7), Color(0xFFFFB3C7), Color(0xFFFFD54F), Color(0xFFB07A4F))[k]
    when (k) {
        0 -> for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + dx * r * .9f, c.y - r * .1f); lineTo(c.x + dx * r * .75f, c.y - r * 1.1f); lineTo(c.x + dx * r * .2f, c.y - r * .8f); close() }, fur)
        1 -> for (dx in listOf(-1f, 1f)) drawOval(fur.darker(0.25f), c + Offset(dx * r * .85f - r * .25f, -r * .5f), Size(r * .5f, r * .95f))
        3 -> for (dx in listOf(-.45f, .45f)) { drawCircle(fur, r * .35f, c + Offset(dx * r, -r * .8f)); drawCircle(Color.White, r * .2f, c + Offset(dx * r, -r * .82f)); drawCircle(Ink, r * .1f, c + Offset(dx * r, -r * .82f)) }
        4 -> for (dx in listOf(-1f, 1f)) { drawOval(Color(0xFFE0C9A6), c + Offset(dx * r * .55f - r * .12f, -r * 1.2f), Size(r * .24f, r * .45f)); drawOval(fur, c + Offset(dx * r * 1.05f - r * .25f, -r * .4f), Size(r * .5f, r * .3f)) }
        5 -> for (dx in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(c.x + dx * r * .8f, c.y - r * .45f); lineTo(c.x + dx * r * .7f, c.y - r * 1.05f); lineTo(c.x + dx * r * .25f, c.y - r * .85f); close() }, fur.darker(0.1f))
        6 -> drawPath(Path().apply { moveTo(c.x - r * .2f, c.y - r * .9f); lineTo(c.x, c.y - r * 1.3f); lineTo(c.x + r * .2f, c.y - r * .9f); close() }, Color(0xFFFF8A3D))
        7 -> for (dx in listOf(-.75f, .75f)) drawCircle(fur.darker(0.15f), r * .32f, c + Offset(dx * r, -r * .75f))
        else -> {}
    }
    drawCircle(Brush.radialGradient(listOf(fur.lighter(0.25f), fur), c - Offset(r * .3f, r * .3f), r * 1.4f), r, c)
    if (k == 4) for ((dx, dy) in listOf(-.5f to -.4f, .45f to .2f)) drawOval(Ink.copy(alpha = .8f), c + Offset(dx * r - r * .15f, dy * r - r * .1f), Size(r * .3f, r * .22f))
    if (k != 3) for (dx in listOf(-.35f, .35f)) { drawCircle(Ink, r * .12f, c + Offset(dx * r, -r * .15f)); drawCircle(Color.White, r * .04f, c + Offset(dx * r - r * .03f, -r * .19f)) }
    when (k) {
        2, 6 -> { val o = open * r * .15f; drawPath(Path().apply { moveTo(c.x - r * .25f, c.y + r * .05f); lineTo(c.x + r * .25f, c.y + r * .05f); lineTo(c.x, c.y + r * .3f + o); close() }, Color(0xFFFF8A3D)) }
        4, 5 -> { drawOval(if (k == 4) Color(0xFFFFC2D4) else Color(0xFFFF8FB1), c + Offset(-r * .4f, r * .05f), Size(r * .8f, r * .5f)); for (dx in listOf(-.15f, .15f)) drawCircle(Ink.copy(alpha = .6f), r * .06f, c + Offset(dx * r, r * .3f)) }
        else -> drawCircle(Ink, r * .09f, c + Offset(0f, r * .12f))
    }
    if (open > .05f) drawOval(Color(0xFFB23A55), c + Offset(-r * .16f, r * (if (k == 4 || k == 5) .58f else .3f)), Size(r * .32f, r * .32f * open + r * .05f))
    else if (k != 2 && k != 6) drawArc(Ink, 20f, 140f, false, c + Offset(-r * .2f, r * (if (k == 4 || k == 5) .5f else .2f)), Size(r * .4f, r * .25f), style = Stroke(r * .07f, cap = StrokeCap.Round))
    for (dx in listOf(-.62f, .62f)) drawCircle(Color(0xFFFF7A9A).copy(alpha = .4f), r * .13f, c + Offset(dx * r, r * .2f))
}

/** [press] 0..1 pushes the key down; [lit] ≥ 0 pulses a glow (song mode); [shake] wobbles it. */
private fun DrawScope.pianoKey(k: Int, press: Float, lit: Float, shake: Float) {
    val w = size.width; val h = size.height; val col = KeyColors[k]
    val r = w * .4f
    drawSinger(k, Offset(w / 2 + shake * w * .08f, r * 1.25f - press * r * .3f), r, press)
    val top = r * 2.6f + press * h * .02f
    if (lit >= 0f) drawRoundRect(col.copy(alpha = .35f + .35f * lit), Offset(w * .02f, top - w * .1f), Size(w * .96f, h - top + w * .1f), CornerRadius(w * .25f))
    drawRoundRect(Color(0x33000000), Offset(w * .08f, top + w * .08f), Size(w * .84f, h - top - w * .08f), CornerRadius(w * .18f))
    drawRoundRect(Brush.verticalGradient(listOf(Color.White, if (press > .05f) Color(0xFFE6E0F0) else Color(0xFFF6F3FB)), top, h), Offset(w * .06f, top), Size(w * .84f, h - top - w * .1f), CornerRadius(w * .18f))
    drawRoundRect(col, Offset(w * .06f, top), Size(w * .84f, h * .06f), CornerRadius(w * .18f, w * .18f))
    drawCircle(col, w * .14f, Offset(w * .48f, h - w * .5f))
}

private fun DrawScope.xyloBar(k: Int, press: Float, lit: Float, shake: Float) {
    val w = size.width; val h = size.height; val col = KeyColors[k]
    val len = h * (.92f - k * .045f); val top = (h - len) / 2
    rotate(shake * 6f + press * 3f, Offset(w / 2, h / 2)) {
        if (lit >= 0f) drawRoundRect(Color.White.copy(alpha = .3f + .4f * lit), Offset(w * .02f, top - w * .12f), Size(w * .96f, len + w * .24f), CornerRadius(w * .3f))
        drawRoundRect(Brush.horizontalGradient(listOf(col.lighter(0.15f), col, col.darker(0.15f))), Offset(w * .1f, top), Size(w * .8f, len), CornerRadius(w * .2f))
        drawRoundRect(Color.White.copy(alpha = .35f), Offset(w * .22f, top + w * .2f), Size(w * .12f, len - w * .4f), CornerRadius(w * .06f))
        for (y in listOf(top + len * .12f, top + len * .88f)) { drawCircle(Color(0xFFD9D4E4), w * .1f, Offset(w / 2, y)); drawCircle(Color(0xFF8E8AA0), w * .05f, Offset(w / 2, y)) }
        drawSinger(k, Offset(w / 2, top + len / 2), w * .26f, press)
    }
}

private fun DrawScope.bell(k: Int, press: Float, lit: Float, shake: Float) {
    val w = size.width; val h = size.height; val col = KeyColors[k]
    val pivot = Offset(w / 2, 0f); val bs = w * .42f * (1.25f - k * .04f)
    val bellY = h * (.35f + (k % 2) * .18f)
    rotate(press * 18f * (if (k % 2 == 0) 1f else -1f) + shake * 10f, pivot) {
        drawLine(Color(0xFFB57A45), pivot, Offset(w / 2, bellY - bs), w * .05f)
        if (lit >= 0f) drawCircle(Color.White.copy(alpha = .3f + .4f * lit), bs * 1.5f, Offset(w / 2, bellY))
        val body = Path().apply {
            moveTo(w / 2 - bs * .55f, bellY - bs * .5f); quadraticTo(w / 2, bellY - bs * 1.3f, w / 2 + bs * .55f, bellY - bs * .5f)
            lineTo(w / 2 + bs, bellY + bs * .6f); quadraticTo(w / 2, bellY + bs * .9f, w / 2 - bs, bellY + bs * .6f); close()
        }
        drawPath(body, Brush.verticalGradient(listOf(col.lighter(0.25f), col, col.darker(0.2f)), bellY - bs, bellY + bs))
        drawCircle(Color(0xFFFFE07A), bs * .2f, Offset(w / 2, bellY + bs * .85f))
        drawOval(Color.White.copy(alpha = .4f), Offset(w / 2 - bs * .4f, bellY - bs * .5f), Size(bs * .2f, bs * .6f))
        drawSinger(k, Offset(w / 2, bellY + bs * .05f), bs * .38f, press)
    }
}

fun DrawScope.drawNote(c: Offset, r: Float, col: Color) {
    drawOval(col, c + Offset(-r * .55f, r * .2f), Size(r * .7f, r * .5f))
    drawLine(col, c + Offset(r * .1f, r * .45f), c + Offset(r * .1f, -r * .8f), r * .14f)
    drawPath(Path().apply { moveTo(c.x + r * .1f, c.y - r * .8f); quadraticTo(c.x + r * .7f, c.y - r * .5f, c.x + r * .5f, c.y - r * .05f); quadraticTo(c.x + r * .5f, c.y - r * .45f, c.x + r * .1f, c.y - r * .5f); close() }, col)
}

private fun DrawScope.instrumentIcon(i: Int) {
    val w = size.width; val h = size.height
    when (i) {
        0 -> for (k in 0 until 4) { drawRoundRect(Color.White, Offset(w * (.08f + k * .22f), h * .2f), Size(w * .19f, h * .7f), CornerRadius(w * .05f)); drawRoundRect(KeyColors[k * 2], Offset(w * (.08f + k * .22f), h * .2f), Size(w * .19f, h * .1f), CornerRadius(w * .05f)); drawRoundRect(Color(0xFFCFC8DE), Offset(w * (.08f + k * .22f), h * .2f), Size(w * .19f, h * .7f), CornerRadius(w * .05f), style = Stroke(w * .02f)) }
        1 -> for (k in 0 until 5) drawRoundRect(KeyColors[k], Offset(w * (.06f + k * .18f), h * (.1f + k * .05f)), Size(w * .15f, h * (.8f - k * .1f)), CornerRadius(w * .05f))
        else -> for (k in 0 until 3) { val c = Offset(w * (.2f + k * .3f), h * (.5f + (k % 2) * .15f)); drawLine(Color(0xFFB57A45), Offset(c.x, 0f), c, w * .03f); drawCircle(KeyColors[k * 3], w * .13f, c); drawCircle(Color(0xFFFFE07A), w * .04f, c + Offset(0f, w * .13f)) }
    }
}

/** Drawn logo: a cat singing over three piano keys, with notes floating. */
@Composable
fun LogoPiano(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val o by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "o")
    Canvas(modifier) {
        val s = size.minDimension
        for (k in 0 until 3) { drawRoundRect(Color.White, Offset(s * (.18f + k * .22f), s * .58f), Size(s * .2f, s * .34f), CornerRadius(s * .04f)); drawRoundRect(KeyColors[k * 3], Offset(s * (.18f + k * .22f), s * .58f), Size(s * .2f, s * .05f), CornerRadius(s * .04f)) }
        drawSinger(0, Offset(s * .5f, s * .36f), s * .17f, o)
        drawNote(Offset(s * .85f, s * .22f - o * s * .04f), s * .09f, Color(0xFFFF4D6D)); drawNote(Offset(s * .16f, s * .3f + o * s * .04f), s * .07f, Color(0xFF3D8BFF))
    }
}
