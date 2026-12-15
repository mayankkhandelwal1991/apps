package com.mk.piano

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

private val Night = Brush.verticalGradient(listOf(Color(0xFF0A3450), Color(0xFF03121F)))
private val Amber = Color(0xFFFFB627)
private val Teal = Color(0xFF1FA2B8)
private val Panel = Color(0xFF12405C)
private val Rose = Color(0xFFE5484D)

private enum class Screen { HOME, PLAY, SONGS, LESSON, COLORS }

/** Sizes follow the screen's height ([u] is one hundredth of it), so phones and tablets look alike. */
private class Ui(val u: Dp)

@Composable
fun App(save: Save, sounds: Sounds, ads: Ads, onStore: (String) -> Unit, onMore: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var song by rememberSaveable { mutableIntStateOf(0) }
    var instrument by remember { mutableStateOf(save.instrument) }
    var names by remember { mutableStateOf(save.names) }
    var wallet by remember { mutableStateOf(save.wallet) }
    var colors by remember { mutableStateOf(save.colors) }
    fun wallet(w: Wallet) { wallet = w; save.wallet = w }
    LaunchedEffect(colors) { save.colors = colors }
    LaunchedEffect(instrument) { sounds.instrument = instrument; save.instrument = instrument }
    LaunchedEffect(names) { save.names = names }

    BackHandler(screen != Screen.HOME) {
        if (screen == Screen.PLAY) ads.show() // a break: leaving Free Play
        screen = if (screen == Screen.LESSON) Screen.SONGS else Screen.HOME
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Night).windowInsetsPadding(WindowInsets.displayCutout)) {
        val ui = Ui(minOf(maxHeight / 100, maxWidth / 170))
        val nextInstrument = { instrument = Instrument.entries[(instrument.ordinal + 1) % Instrument.entries.size] }
        val nextNames = { names = Names.entries[(names.ordinal + 1) % Names.entries.size] }
        when (screen) {
            Screen.HOME -> Home(ui, ads, wallet.coins, colors, onColors = { screen = Screen.COLORS }, onPlay = { screen = Screen.PLAY }, onSongs = { screen = Screen.SONGS },
                onRate = { onStore("com.mk.piano") }, onKidsQuiz = { onStore("com.mk.kidsquiz") }, onMore = onMore)
            Screen.PLAY -> FreePlay(ui, save, sounds, colors, instrument, names, nextInstrument, nextNames) { ads.show(); screen = Screen.HOME }
            Screen.SONGS -> SongList(ui, save, ads, onBack = { screen = Screen.HOME }) { song = it; screen = Screen.LESSON }
            Screen.LESSON -> LessonScreen(ui, save, sounds, colors, SONGS[song], instrument, names, nextInstrument, nextNames,
                onNext = { song = (song + 1) % SONGS.size }, onBack = { screen = Screen.SONGS }, onSongOver = ads::show, onEarn = { wallet(wallet.earn(it)) })
            Screen.COLORS -> ColorShop(ui, save, ads, wallet, colors, onBack = { screen = Screen.HOME },
                onPick = { c ->
                    if (wallet.canBuy(c)) wallet(wallet.buy(c))
                    if (c in wallet.owned) colors = c
                },
                onVideoSeen = { wallet(wallet.earn(COINS_PER_VIDEO)) })
        }
    }
}

@Composable
private fun Home(ui: Ui, ads: Ads, coins: Int, colors: KeyColors, onColors: () -> Unit, onPlay: () -> Unit, onSongs: () -> Unit, onRate: () -> Unit, onKidsQuiz: () -> Unit, onMore: () -> Unit) {
    val keys = remember { keysFrom(7) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(ui.u * 9))
        Words("Piano Play", ui, 17f, Color.White)
        Words("Play freely or learn a song", ui, 5f, Color(0xFFB9D9E8))
        Spacer(Modifier.height(ui.u * 5))
        Row(horizontalArrangement = Arrangement.spacedBy(ui.u * 6)) {
            Pill("Free Play", ui, Amber, Color.Black, 7f, Modifier.width(ui.u * 48).height(ui.u * 17), onClick = onPlay)
            Pill("Learn Songs", ui, Teal, Color.White, 7f, Modifier.width(ui.u * 48).height(ui.u * 17), onClick = onSongs)
        }
        Spacer(Modifier.height(ui.u * 5))
        Row(horizontalArrangement = Arrangement.spacedBy(ui.u * 4), verticalAlignment = Alignment.CenterVertically) {
            Pill("● $coins  Key colors", ui, Panel, Amber, 4.6f, Modifier.width(ui.u * 42).height(ui.u * 11).semantics { contentDescription = "Key colors, $coins coins" }, onClick = onColors)
            Pill("Rate us", ui, Panel, Color.White, 4.6f, Modifier.width(ui.u * 26).height(ui.u * 11), onClick = onRate)
            Row(Modifier.width(ui.u * 38).height(ui.u * 11).clip(RoundedCornerShape(ui.u * 3)).background(Panel).tap(onKidsQuiz),
                Arrangement.Center, Alignment.CenterVertically) {
                Image(painterResource(R.drawable.kids_quiz), null, Modifier.size(ui.u * 9).clip(RoundedCornerShape(ui.u * 2)))
                Spacer(Modifier.width(ui.u * 2))
                Words("Kids Quiz", ui, 4.6f, Color.White)
            }
            Pill("More games", ui, Panel, Color.White, 4.6f, Modifier.width(ui.u * 34).height(ui.u * 11), onClick = onMore)
        }
        Spacer(Modifier.height(ui.u * 5))
        Canvas(Modifier.fillMaxWidth().weight(1f)) { // just a picture of a keyboard
            val tall = size.height * 1.5f
            for (k in keys) drawKey(k, tall, Color(if (isBlack(k.note)) colors.black else colors.white))
        }
        AdBanner(ads)
    }
}

/** The menu banner; takes no room while no ad is loaded. */
@Composable
private fun AdBanner(ads: Ads) = AndroidView(factory = { ads.banner() }, modifier = Modifier.fillMaxWidth())

/** Colours for the keys, bought with coins. The video is a plain, labelled choice; there is no banner here. */
@Composable
private fun ColorShop(
    ui: Ui, save: Save, ads: Ads, wallet: Wallet, colors: KeyColors,
    onBack: () -> Unit, onPick: (KeyColors) -> Unit, onVideoSeen: () -> Unit,
) {
    var watched by remember { mutableStateOf(save.watched) }
    val today = System.currentTimeMillis() / 86_400_000
    val left = watched.left(today)
    LaunchedEffect(left, ads.ready) { if (left > 0) ads.loadVideo() }
    Column(Modifier.fillMaxSize().padding(horizontal = ui.u * 2)) {
        Row(Modifier.fillMaxWidth().height(ui.u * 20), verticalAlignment = Alignment.CenterVertically) {
            Bar("‹", ui, 13f, "Back", onClick = onBack)
            Spacer(Modifier.width(ui.u * 4))
            Words("Key colors", ui, 8f, Color.White)
            Spacer(Modifier.weight(1f))
            Words("● ${wallet.coins} coins", ui, 7f, Amber)
            Spacer(Modifier.width(ui.u * 4))
        }
        Column(Modifier.fillMaxWidth().weight(1f), Arrangement.spacedBy(ui.u * 3)) {
            KeyColors.entries.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().weight(1f), Arrangement.spacedBy(ui.u * 3)) {
                    for (c in row) {
                        val state = when {
                            c == colors -> "Using"
                            c in wallet.owned -> "Use"
                            else -> "● ${c.price}"
                        }
                        Row(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(ui.u * 3)).background(Panel)
                            .border(ui.u * 0.7f, if (c == colors) Amber else Color.Transparent, RoundedCornerShape(ui.u * 3))
                            .semantics { contentDescription = "${c.label} keys" }.tap { onPick(c) }.padding(ui.u * 3),
                            Arrangement.spacedBy(ui.u * 3), Alignment.CenterVertically) {
                            Swatch(c, Modifier.width(ui.u * 18).fillMaxHeight())
                            Column {
                                Words(c.label, ui, 5.4f, Color.White)
                                Words(state, ui, 5f, if (c in wallet.owned || wallet.canBuy(c)) Amber else Color(0xFF8FB3C4))
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(ui.u * 21), Arrangement.spacedBy(ui.u * 4), Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Words("Finish a song: $COINS_PER_STAR coins for each star.", ui, 4.4f, Color.White)
                Words("All songs and sounds are free. Coins are not real money.", ui, 3.8f, Color(0xFFB9D9E8))
            }
            val on = left > 0 && ads.videoReady
            Pill(when { left == 0 -> "No more videos today"; on -> "Ad: watch a video, +$COINS_PER_VIDEO"; else -> "No video right now" }, ui,
                if (on) Teal else Panel.copy(alpha = 0.5f), if (on) Color.White else Color(0x99FFFFFF), 4.4f,
                Modifier.width(ui.u * 60).height(ui.u * 13).semantics { contentDescription = "Watch a video ad" }) {
                if (on) ads.showVideo { watched = watched.plusOne(today); save.watched = watched; onVideoSeen() }
            }
        }
    }
}

@Composable
private fun Swatch(c: KeyColors, modifier: Modifier) = Canvas(modifier.clip(RoundedCornerShape(8))) {
    val w = size.width / 3
    for (i in 0..2) drawRect(Color(c.white), Offset(i * w + w * 0.04f, 0f), Size(w * 0.92f, size.height))
    for (i in 1..2) drawRect(Color(c.black), Offset(i * w - w * 0.3f, 0f), Size(w * 0.6f, size.height * 0.6f))
}

@Composable
private fun FreePlay(
    ui: Ui, save: Save, sounds: Sounds, colors: KeyColors, instrument: Instrument, names: Names,
    nextInstrument: () -> Unit, nextNames: () -> Unit, onBack: () -> Unit,
) {
    var octave by rememberSaveable { mutableIntStateOf(1) }
    var tune by remember { mutableStateOf(save.recording) }
    val taken = remember { mutableStateListOf<Pair<Int, Int>>() }
    var recording by remember { mutableStateOf(false) }
    var began by remember { mutableStateOf(0L) }
    var playing by remember { mutableStateOf(false) }
    val lit = remember { mutableStateMapOf<Int, Int>() }

    fun stopRecording() {
        recording = false
        if (taken.isNotEmpty()) { tune = Recording(taken.toList()); save.recording = tune }
    }
    LaunchedEffect(playing) {
        lit.clear()
        if (!playing) return@LaunchedEffect
        var at = 0
        for ((t, n) in tune.presses) {
            delay((t - at).toLong().coerceIn(0, 5000)); at = t
            sounds.play(n)
            lit[n] = (lit[n] ?: 0) + 1
            if (lit.size > 4) lit.keys.filter { it != n }.take(lit.size - 4).forEach(lit::remove)
        }
        delay(600)
        playing = false
    }

    Column(Modifier.fillMaxSize().padding(horizontal = ui.u * 2)) {
        Row(Modifier.fillMaxWidth().height(ui.u * 20), Arrangement.spacedBy(ui.u * 2), Alignment.CenterVertically) {
            Bar("‹", ui, 13f, "Back", onClick = onBack)
            Bar("♪ ${instrument.label}", ui, 34f, "Instrument ${instrument.label}", onClick = nextInstrument)
            Bar(namesLabel(names), ui, 22f, "Key names", onClick = nextNames)
            Spacer(Modifier.weight(1f))
            Bar(if (recording) "■ Stop" else "● Record", ui, 28f, if (recording) "Stop recording" else "Record",
                if (recording) Rose else Panel) {
                playing = false
                if (recording) stopRecording() else { taken.clear(); recording = true }
            }
            Bar(if (playing) "■ Stop" else "▶ Play", ui, 24f, if (playing) "Stop playing" else "Play recording", on = tune.presses.isNotEmpty() && !recording) {
                playing = !playing
            }
            Bar("◄", ui, 13f, "Lower notes", on = octave > 0) { octave-- }
            Bar("►", ui, 13f, "Higher notes", on = octave < STARTS.lastIndex) { octave++ }
        }
        Keyboard(STARTS[octave], sounds, colors, names, Modifier.fillMaxSize(), lit = lit.keys) { n ->
            if (recording) {
                val now = SystemClock.elapsedRealtime()
                if (taken.isEmpty()) began = now
                taken += (now - began).toInt() to n
                if (taken.size >= Recording.MAX_PRESSES) stopRecording()
            }
        }
    }
}

@Composable
private fun SongList(ui: Ui, save: Save, ads: Ads, onBack: () -> Unit, onPick: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = ui.u * 2)) {
        Row(Modifier.fillMaxWidth().height(ui.u * 20), verticalAlignment = Alignment.CenterVertically) {
            Bar("‹", ui, 13f, "Back", onClick = onBack)
            Spacer(Modifier.width(ui.u * 4))
            Words("Choose a song", ui, 8f, Color.White)
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(bottom = ui.u * 3),
            Arrangement.spacedBy(ui.u * 3)) {
            SONGS.indices.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().height(ui.u * 15), Arrangement.spacedBy(ui.u * 3)) {
                    for (i in pair) Row(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(ui.u * 3)).background(Panel)
                        .tap { onPick(i) }.padding(horizontal = ui.u * 4), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Words(SONGS[i].title, ui, 5.4f, Color.White)
                        Stars(save.stars(SONGS[i]), ui, 6f)
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        AdBanner(ads)
    }
}

@Composable
private fun LessonScreen(
    ui: Ui, save: Save, sounds: Sounds, colors: KeyColors, song: Song, instrument: Instrument, names: Names,
    nextInstrument: () -> Unit, nextNames: () -> Unit, onNext: () -> Unit, onBack: () -> Unit, onSongOver: () -> Unit, onEarn: (Int) -> Unit,
) {
    var attempt by remember(song) { mutableIntStateOf(0) }
    val lesson = remember(song, attempt) { Lesson(song) }
    var done by remember(lesson) { mutableIntStateOf(0) }
    var wrong by remember(lesson) { mutableIntStateOf(0) }
    var listening by remember(song) { mutableStateOf(false) }
    var showing by remember(song) { mutableStateOf<Int?>(null) }
    var over by remember(lesson) { mutableStateOf(false) }

    LaunchedEffect(song, listening) {
        showing = null
        if (!listening) return@LaunchedEffect
        delay(300)
        for (b in song.notes) {
            val ms = (b.beats * 60_000 / song.bpm).toLong()
            showing = b.note
            val s = sounds.play(b.note)
            delay(ms * 8 / 10)
            sounds.release(s)
            showing = null // a short gap, so repeated notes can be seen
            delay(ms * 2 / 10)
        }
        listening = false
    }
    LaunchedEffect(lesson, done) {
        if (lesson.finished) { save.stars(song, lesson.stars); onEarn(lesson.stars * COINS_PER_STAR); delay(900); over = true }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = ui.u * 2)) {
            Row(Modifier.fillMaxWidth().height(ui.u * 20), Arrangement.spacedBy(ui.u * 2), Alignment.CenterVertically) {
                Bar("‹", ui, 13f, "Back", onClick = onBack)
                Column(Modifier.weight(1f)) {
                    Words(song.title, ui, 5.6f, Color.White)
                    Spacer(Modifier.height(ui.u * 1.5f))
                    Box(Modifier.fillMaxWidth(0.9f).height(ui.u * 2.4f).clip(RoundedCornerShape(ui.u * 2)).background(Color(0xFF062033))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(done / song.notes.size.toFloat()).background(Amber))
                    }
                }
                Bar("♪ ${instrument.label}", ui, 34f, "Instrument ${instrument.label}", onClick = nextInstrument)
                Bar(namesLabel(names), ui, 22f, "Key names", onClick = nextNames)
                Bar(if (listening) "■ Stop" else "▶ Listen", ui, 28f, if (listening) "Stop listening" else "Listen", Teal) { listening = !listening }
            }
            Keyboard(STARTS[1], sounds, colors, names, Modifier.fillMaxSize(),
                lit = setOfNotNull(showing), target = if (listening || done == song.notes.size) null else song.notes[done].note,
                shake = wrong) { n ->
                if (!listening && !lesson.finished) { lesson.press(n); done = lesson.done; wrong = lesson.mistakes }
            }
        }
        if (over) Box(Modifier.fillMaxSize().background(Color(0xCC000000)).tap {}, Alignment.Center) {
            Column(Modifier.clip(RoundedCornerShape(ui.u * 5)).background(Panel).padding(horizontal = ui.u * 10, vertical = ui.u * 7),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Words(listOf("Good try!", "Well done!", "Excellent!")[lesson.stars - 1], ui, 11f, Color.White)
                Spacer(Modifier.height(ui.u * 3))
                Stars(lesson.stars, ui, 16f)
                Words(if (wrong == 1) "1 wrong key" else "$wrong wrong keys", ui, 5f, Color(0xFFB9D9E8))
                Words("+${lesson.stars * COINS_PER_STAR} coins", ui, 5f, Amber)
                Spacer(Modifier.height(ui.u * 6))
                Row(horizontalArrangement = Arrangement.spacedBy(ui.u * 4)) {
                    // A finished song is a natural break for a full-screen ad (at most one a minute).
                    Pill("Songs", ui, Color(0xFF0A2A3F), Color.White, 5f, Modifier.width(ui.u * 28).height(ui.u * 13)) { onSongOver(); onBack() }
                    Pill("Again", ui, Teal, Color.White, 5f, Modifier.width(ui.u * 28).height(ui.u * 13)) { onSongOver(); attempt++ }
                    Pill("Next song", ui, Amber, Color.Black, 5f, Modifier.width(ui.u * 32).height(ui.u * 13)) { onSongOver(); onNext() }
                }
            }
        }
    }
}

/** The piano. Any number of fingers; sliding plays every key on the way. */
@Composable
private fun Keyboard(
    start: Int, sounds: Sounds, colors: KeyColors, names: Names, modifier: Modifier,
    lit: Set<Int> = emptySet(), target: Int? = null, shake: Int = 0, onPress: (Int) -> Unit,
) {
    val keys = remember(start) { keysFrom(start) }
    val held = remember(start) { mutableStateMapOf<PointerId, Int>() }
    val press by rememberUpdatedState(onPress)
    val measurer = rememberTextMeasurer()
    var bad by remember { mutableStateOf(false) }
    LaunchedEffect(shake) { if (shake > 0) { bad = true; delay(250); bad = false } }

    Canvas(modifier.semantics { contentDescription = "Piano keyboard" }.pointerInput(start) {
        val streams = HashMap<PointerId, Int>()
        fun up(id: PointerId) { held.remove(id); streams.remove(id)?.let(sounds::release) }
        try {
            awaitEachGesture {
                do {
                    val e = awaitPointerEvent()
                    for (c in e.changes) {
                        c.consume()
                        val note = if (c.pressed) keyAt(keys, c.position.x / size.width, c.position.y / size.height) else null
                        if (note == null) up(c.id)
                        else if (held[c.id] != note) {
                            up(c.id)
                            held[c.id] = note
                            streams[c.id] = sounds.play(note)
                            press(note)
                        }
                    }
                } while (e.changes.any { it.pressed })
            }
        } finally { streams.keys.toList().forEach(::up) } // the keyboard moved while keys were down
    }) {
        val down = held.values.toSet()
        for (k in keys) {
            val black = isBlack(k.note)
            val color = when {
                k.note in down && bad && target != null && k.note != target -> Rose
                k.note in down || k.note in lit -> Teal
                k.note == target -> Amber
                black -> Color(colors.black)
                else -> Color(colors.white)
            }
            drawKey(k, size.height, color)
            val label = keyName(k.note, names)
            if (label.isNotEmpty() && (!black || k.note == target)) {
                val px = (k.right - k.left) * size.width * if (black) 0.34f else if (names == Names.SARGAM) 0.26f else 0.32f
                val t = measurer.measure(label, TextStyle(
                    if (color == Color(colors.white)) Color(0xFF4A5862) else Color.Black, px.toSp(), FontWeight.Bold))
                drawText(t, topLeft = Offset((k.left + k.right) / 2 * size.width - t.size.width / 2f, k.bottom * size.height - t.size.height * 1.5f))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawKey(k: Key, height: Float, color: Color) {
    val gap = size.width * if (isBlack(k.note)) 0f else 0.0025f
    val w = (k.right - k.left) * size.width - 2 * gap
    val r = CornerRadius(w * 0.09f)
    val at = Offset(k.left * size.width + gap, -r.y)
    val box = Size(w, k.bottom * height + r.y)
    if (isBlack(k.note)) drawRoundRect(Color(0x66000000), at + Offset(w * 0.08f, 0f), Size(w, box.height + w * 0.08f), r)
    drawRoundRect(color, at, box, r)
    if (isBlack(k.note)) drawRoundRect(Color(0x22FFFFFF), at + Offset(w * 0.16f, 0f), Size(w * 0.68f, box.height - w * 0.3f), r)
    else drawRoundRect(Color(0x18000000), at + Offset(0f, box.height - w * 0.12f), Size(w, w * 0.12f), r)
}

private fun namesLabel(n: Names) = when (n) { Names.ABC -> "C D E"; Names.SARGAM -> "Sa Re"; Names.OFF -> "No names" }

@Composable
private fun Bar(
    text: String, ui: Ui, width: Float, label: String, color: Color = Panel, on: Boolean = true, onClick: () -> Unit,
) = Pill(text, ui, if (on) color else color.copy(alpha = 0.35f), if (on) Color.White else Color(0x66FFFFFF), if (width < 15) 7f else 4.6f,
    Modifier.width(ui.u * width).height(ui.u * 13).semantics { contentDescription = label }) { if (on) onClick() }

@Composable
private fun Pill(text: String, ui: Ui, color: Color, ink: Color, size: Float, modifier: Modifier, onClick: () -> Unit) =
    Box(modifier.clip(RoundedCornerShape(ui.u * 3)).background(color)
        .border(ui.u * 0.4f, Color(0x33FFFFFF), RoundedCornerShape(ui.u * 3)).tap(onClick), Alignment.Center) { Words(text, ui, size, ink) }

@Composable
private fun Stars(n: Int, ui: Ui, size: Float) = Row(Modifier.semantics { contentDescription = "$n of 3 stars" }) {
    repeat(3) { Words("★", ui, size, if (it < n) Amber else Color(0xFF0A2A3F)) }
}

@Composable
private fun Words(text: String, ui: Ui, size: Float, color: Color) = with(LocalDensity.current) {
    BasicText(text, style = TextStyle(color, (ui.u * size).toSp(), FontWeight.Bold), maxLines = 1)
}

@Composable
private fun Modifier.tap(onClick: () -> Unit) =
    clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClick = onClick)
