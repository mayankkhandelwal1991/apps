package com.mayank.magicdrawingkids

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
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
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private val Ink = Color(0xFF2B2140)
private val Rainbow = listOf(Color(0xFFFF4D6D), Color(0xFFFF8A3D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))

private enum class Place { STUDIO, BOOK, PAGE, DOODLE }

@Composable
fun DrawingGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var place by remember { mutableStateOf(if (daily) Place.PAGE else Place.STUDIO) }
    var page by remember { mutableIntStateOf(if (daily) Pages.daily(System.currentTimeMillis() / 86_400_000L) else 0) }
    when (place) {
        Place.STUDIO -> Studio(onBook = { place = Place.BOOK }, onDoodle = { place = Place.DOODLE }, onBack = exit)
        Place.BOOK -> Book(onPick = { page = it; place = Place.PAGE }, onBack = { place = Place.STUDIO })
        Place.PAGE -> key(page) { Colouring(page, onBack = { if (daily) exit() else place = Place.BOOK }) }
        Place.DOODLE -> Doodle(onBack = { place = Place.STUDIO })
    }
    LaunchedEffect(place) { if (place != Place.STUDIO) kit.sound.play("click") }
}

// ---------------------------------------------------------------- studio and book

@Composable
private fun Studio(onBook: () -> Unit, onDoodle: () -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 50.dp, tag = "studio_back", onClick = onBack)
                Spacer(Modifier.width(12.dp))
                Text("What shall we make?", style = Kid.copy(color = Color.White, fontSize = 24.sp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
                StudioCard("Colouring book", "16 pictures to fill with colour", Color(0xFFFF8FB1), "studio_book", onBook) { s ->
                    Canvas(Modifier.size(s)) { drawPage(Pages.all[0], IntArray(Pages.all[0].parts.size) { i -> listOf(7, 2, -1, 2, 2, 2, 2, 2, 2, 2, 2, 3, -1, -1, -1, 14, 14, 14)[i % 18] }, 0f) }
                }
                StudioCard("Magic doodle", "Rainbow, glow and sparkle brushes", Color(0xFF7FB8FF), "studio_doodle", onDoodle) { s ->
                    Canvas(Modifier.size(s)) {
                        val p = Path().apply { moveTo(size.width * .1f, size.height * .7f); cubicTo(size.width * .3f, size.height * .1f, size.width * .6f, size.height * .9f, size.width * .9f, size.height * .3f) }
                        for ((k, c) in Rainbow.withIndex()) withTransform({ translate(0f, (k - 2.5f) * size.width * .045f) }) { drawPath(p, c, style = Stroke(size.width * .05f, cap = StrokeCap.Round)) }
                        drawStar(Offset(size.width * .82f, size.height * .2f), size.width * .1f, Color.White)
                    }
                }
            }
            kit.ads.Banner()
        }
    }
}

@Composable
private fun StudioCard(title: String, sub: String, color: Color, tag: String, onClick: () -> Unit, art: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val kit = LocalKit.current
    Row(Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(30.dp)).clip(RoundedCornerShape(30.dp))
        .background(Brush.horizontalGradient(listOf(color.lighter(0.2f), color))).clickable { kit.sound.play("tap"); onClick() }.testTag(tag).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(110.dp).clip(RoundedCornerShape(24.dp)).background(Color.White), contentAlignment = Alignment.Center) { art(96.dp) }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(title, style = Kid.copy(color = Color.White, fontSize = 25.sp))
            Text(sub, style = Kid.copy(color = Color.White.copy(alpha = .92f), fontSize = 15.sp))
        }
    }
}

private fun loadFills(kit: com.mayank.gamekit.Kit, i: Int) = Fills.decode(kit.prefs.string("page_$i"), Pages.all[i].parts.size)

@Composable
private fun Book(onPick: (Int) -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 50.dp, tag = "book_back", onClick = onBack)
                Spacer(Modifier.width(12.dp))
                Text("Colouring book", style = Kid.copy(color = Color.White, fontSize = 26.sp))
            }
            LazyVerticalGrid(GridCells.Fixed(2), Modifier.weight(1f).testTag("book"), contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                itemsIndexed(Pages.all) { i, pg ->
                    val fills = remember { loadFills(kit, i) }
                    val done = fills.count { it != Fills.NONE }
                    Column(Modifier.shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color.White)
                        .clickable { kit.sound.play("tap"); onPick(i) }.testTag("page_$i").padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp))) { drawPage(pg, fills, 0f) }
                        Spacer(Modifier.height(6.dp))
                        Text(pg.name, style = Kid.copy(fontSize = 16.sp))
                        if (done > 0) Text("${done * 100 / pg.fillable.size}% coloured", style = Kid.copy(fontSize = 12.sp, color = Color(0xFF8E8AA0)))
                    }
                }
            }
            kit.ads.Banner()
        }
    }
}

// ---------------------------------------------------------------- colouring

private class Splash(val id: Int, val part: Int, val fill: Int, val prev: Int, val x: Float, val y: Float)

@Composable
private fun Colouring(index: Int, onBack: () -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val pg = Pages.all[index]
    val fills = remember { mutableStateListOf<Int>().apply { addAll(loadFills(kit, index).toList()) } }
    val history = remember { mutableStateListOf<Pair<Int, Int>>() }      // part to previous fill
    var chosen by remember { mutableIntStateOf(kit.prefs.int("last_fill", 0)) }
    val splashes = remember { mutableStateListOf<Splash>() }
    var splashId by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    val inf = rememberInfiniteTransition(label = "magic")
    val phase by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3000)), label = "phase")
    fun save() = kit.prefs.putString("page_$index", Fills.encode(fills.toIntArray()))
    BackHandler { save(); onBack() }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 50.dp, tag = "page_back") { save(); onBack() }
                Spacer(Modifier.width(10.dp))
                Text(pg.name, style = Kid.copy(color = Color.White, fontSize = 24.sp), modifier = Modifier.weight(1f))
                RoundButton("↩️", p.primary, size = 50.dp, enabled = history.isNotEmpty(), tag = "btn_undo") {
                    val (part, prev) = history.removeAt(history.lastIndex); fills[part] = prev; save(); kit.sound.play("click")
                }
                Spacer(Modifier.width(8.dp))
                RoundButton("✅", p.secondary, size = 50.dp, tag = "btn_done") { save(); done = true; kit.sound.play("win") }
            }
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val side = minOf(maxWidth, maxHeight)
                Box(Modifier.size(side).shadow(12.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White).testTag("canvas")
                    .pointerInput(Unit) {
                        detectTapGestures { o ->
                            val x = o.x / size.width * 100f; val y = o.y / size.height * 100f
                            val part = pg.hit(x, y)
                            if (part < 0) return@detectTapGestures
                            if (fills[part] == chosen) { kit.sound.play("tap", 1.2f); return@detectTapGestures }
                            history += part to fills[part]
                            splashes += Splash(splashId++, part, chosen, fills[part], x, y)
                            fills[part] = chosen; save()
                            kit.sound.play(if (chosen >= Fills.RAINBOW) "star" else "pop", 0.9f + (part % 6) * 0.05f)
                        }
                    }) {
                    // the page with every finished fill, then each new fill spreading out from the finger
                    val shown = IntArray(fills.size) { i -> splashes.firstOrNull { it.part == i }?.prev ?: fills[i] }
                    Canvas(Modifier.fillMaxSize()) { drawPage(pg, shown, phase) }
                    for (s in splashes) key(s.id) { SpreadFill(pg, s, shown, phase) { splashes.remove(s) } }
                }
            }
            Spacer(Modifier.height(10.dp))
            Palette(chosen) { chosen = it; kit.prefs.putInt("last_fill", it); kit.sound.play("click") }
            Spacer(Modifier.height(12.dp))
        }
        if (done) Confetti(Rainbow)
    }
    if (done) PopupPanel({}, dismissible = false) {
        Canvas(Modifier.size(170.dp).clip(RoundedCornerShape(20.dp)).background(Color.White)) { drawPage(pg, fills.toIntArray(), phase) }
        Title(listOf("Beautiful!", "Amazing art!", "So colourful!")[index % 3])
        Text("Your picture is saved in the book.", style = Kid.copy(fontSize = 15.sp, color = Color(0xFF6B6580)))
        BigButton("Keep colouring", p.secondary, Modifier.fillMaxWidth(), emoji = "🖍️", height = 54.dp, fontSize = 19, tag = "done_more") { done = false }
        BigButton("Colouring book", p.primary, Modifier.fillMaxWidth(), emoji = "📖", height = 52.dp, fontSize = 18, tag = "done_book") {
            kit.ads.levelBreak(kit.activity) { onBack() }
        }
    }
}

@Composable
private fun SpreadFill(pg: Page, s: Splash, shown: IntArray, phase: Float, done: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(480, easing = FastOutSlowInEasing)); done() }
    Canvas(Modifier.fillMaxSize()) {
        val k = size.width / 100f
        val clip = Path().apply { addOval(Rect(Offset(s.x * k, s.y * k), 150f * k * t.value)) }
        clipPath(clip) {
            drawPart(pg, s.part, s.fill, k, phase)
            drawPath(pg.parts[s.part].shape.path(k), Ink, style = Stroke(k * 1.1f, join = StrokeJoin.Round))
            for (j in s.part + 1 until pg.parts.size) {          // parts lying on top stay on top
                drawPart(pg, j, shown[j], k, phase)
                if (!pg.parts[j].ink) drawPath(pg.parts[j].shape.path(k), Ink, style = Stroke(k * 1.1f, join = StrokeJoin.Round))
            }
        }
        // sparkles around the edge of the spreading colour
        for (j in 0 until 8) {
            val a = j * PI / 4 + s.id; val d = 150f * k * t.value * .25f
            drawStar(Offset(s.x * k + (d * cos(a)).toFloat(), s.y * k + (d * sin(a)).toFloat()), k * 2.4f * (1f - t.value), Color.White.copy(alpha = 1f - t.value))
        }
    }
}

@Composable
private fun Palette(chosen: Int, onPick: (Int) -> Unit) {
    LazyRow(Modifier.fillMaxWidth().testTag("palette"), horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
        items(Fills.all) { f ->
            val sel by animateFloatAsState(if (f == chosen) 1.18f else 1f, spring(.4f), label = "sel")
            Box(Modifier.graphicsLayer { scaleX = sel; scaleY = sel; translationY = if (f == chosen) -8f else 0f }.size(50.dp).shadow(4.dp, CircleShape).clip(CircleShape)
                .background(Color.White).border(if (f == chosen) 4.dp else 2.dp, if (f == chosen) Ink else Color.White, CircleShape)
                .clickable { onPick(f) }.testTag("fill_$f"), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(42.dp).clip(CircleShape)) { drawFill(f, Path().apply { addOval(Rect(Offset.Zero, size)) }, size.width / 30f, 0f) }
            }
        }
    }
}

// ---------------------------------------------------------------- drawing helpers

private fun Shape.path(k: Float): Path = Path().apply {
    when (val s = this@path) {
        is Shape.Ellipse -> addOval(Rect((s.cx - s.rx) * k, (s.cy - s.ry) * k, (s.cx + s.rx) * k, (s.cy + s.ry) * k))
        is Shape.Box -> addRoundRect(RoundRect(s.l * k, s.t * k, s.r * k, s.b * k, androidx.compose.ui.geometry.CornerRadius(s.corner * k)))
        is Shape.Poly -> { moveTo(s.pts[0].first * k, s.pts[0].second * k); for (pt in s.pts.drop(1)) lineTo(pt.first * k, pt.second * k); close() }
    }
}

/** Fills [path] with crayon colour or a magic pattern; [k] = pixels per page unit, [phase] animates the magic. */
private fun DrawScope.drawFill(f: Int, path: Path, k: Float, phase: Float) {
    when {
        f == Fills.NONE -> drawPath(path, Color.White)
        f < Fills.colors.size -> drawPath(path, Color(Fills.colors[f]))
        f == Fills.RAINBOW -> drawPath(path, Brush.linearGradient(Rainbow + Rainbow.first(), Offset(phase * 200f * k, 0f), Offset((phase * 200f + 100f) * k, 100f * k), androidx.compose.ui.graphics.TileMode.Repeated))
        f == Fills.DOTS -> {
            drawPath(path, Color(0xFFFFE0EC))
            clipPath(path) { for (y in 0..20) for (x in 0..20) drawCircle(Rainbow[(x + y) % Rainbow.size], k * 1.6f, Offset((x * 5 + (y % 2) * 2.5f) * k, y * 5f * k)) }
        }
        else -> {
            drawPath(path, Color(0xFF3B2A7A))
            clipPath(path) { for (y in 0..12) for (x in 0..12) {
                val tw = .6f + .4f * sin((phase * 2 * PI + x * 1.7 + y * 2.3)).toFloat()
                drawStar(Offset((x * 8.3f + (y % 2) * 4f) * k, y * 8.3f * k), k * 2.4f * tw, Color(0xFFFFE45C))
            } }
        }
    }
}

private fun DrawScope.drawPart(pg: Page, i: Int, f: Int, k: Float, phase: Float) {
    val part = pg.parts[i]
    if (part.ink) drawPath(part.shape.path(k), Ink) else drawFill(f, part.shape.path(k), k, phase)
}

/** The whole page: each part filled then outlined, in order, so parts on top cover the ones below. */
fun DrawScope.drawPage(pg: Page, fills: IntArray, phase: Float) {
    val k = size.width / 100f
    for (i in pg.parts.indices) {
        drawPart(pg, i, fills.getOrElse(i) { Fills.NONE }, k, phase)
        if (!pg.parts[i].ink) drawPath(pg.parts[i].shape.path(k), Ink, style = Stroke(k * 1.1f, join = StrokeJoin.Round))
    }
}

fun DrawScope.drawStar(c: Offset, r: Float, col: Color) {
    if (r <= 0f) return
    val p = Path()
    for (i in 0 until 10) {
        val rr = if (i % 2 == 0) r else r * .45f; val a = -PI / 2 + i * PI / 5
        val x = c.x + (rr * cos(a)).toFloat(); val y = c.y + (rr * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close(); drawPath(p, col)
}

// ---------------------------------------------------------------- magic doodle

enum class Brush2(val label: String) { CRAYON("Crayon"), RAINBOW("Rainbow"), GLOW("Glow"), SPARKLE("Sparkle"), STAMP("Stars") }

private class Stroke2(val brush: Brush2, val color: Int, val size: Float, val seed: Int) { val pts = mutableStateListOf<Offset>() }

@Composable
private fun Doodle(onBack: () -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val strokes = remember { mutableStateListOf<Stroke2>() }
    var brush by remember { mutableStateOf(Brush2.RAINBOW) }
    var color by remember { mutableIntStateOf(8) }
    var big by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var seed by remember { mutableIntStateOf(1) }
    val inf = rememberInfiniteTransition(label = "glow")
    val pulse by inf.animateFloat(.6f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "pulse")
    BackHandler(onBack = onBack)

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 50.dp, tag = "doodle_back", onClick = onBack)
                Spacer(Modifier.width(10.dp))
                Text("Magic doodle", style = Kid.copy(color = Color.White, fontSize = 24.sp), modifier = Modifier.weight(1f))
                RoundButton("↩️", p.primary, size = 50.dp, enabled = strokes.isNotEmpty(), tag = "btn_undo") { strokes.removeAt(strokes.lastIndex); kit.sound.play("click") }
                Spacer(Modifier.width(8.dp))
                RoundButton("🗑️", Color(0xFFFF8A3D), size = 50.dp, enabled = strokes.isNotEmpty(), tag = "btn_clear") { strokes.clear(); kit.sound.play("drop") }
                Spacer(Modifier.width(8.dp))
                RoundButton("✅", p.secondary, size = 50.dp, enabled = strokes.isNotEmpty(), tag = "btn_done") { done = true; kit.sound.play("win") }
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f).fillMaxWidth().shadow(12.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
                .background(if (brush == Brush2.GLOW) Color(0xFF1C1640) else Color.White).testTag("pad")
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val s = Stroke2(brush, color, if (big) 2f else 1f, seed++); s.pts += down.position; strokes += s
                        kit.sound.play("tap", 1.3f)
                        var last = down.position
                        while (true) {
                            val e = awaitPointerEvent(); val ch = e.changes.firstOrNull() ?: break
                            if (!ch.pressed) break
                            if (hypot(ch.position.x - last.x, ch.position.y - last.y) > 4f) { s.pts += ch.position; last = ch.position }
                            ch.consume()
                        }
                    }
                }) {
                Canvas(Modifier.fillMaxSize()) {
                    if (strokes.isEmpty()) {
                        for (k in 0 until 3) drawStar(Offset(size.width * (.3f + k * .2f), size.height * .45f), 18f * pulse, Color(0xFFE8E0FF))
                    }
                    for (s in strokes) drawStroke(s, pulse)
                }
                if (strokes.isEmpty()) Text("Draw anything with your finger!", style = Kid.copy(fontSize = 18.sp, color = Color(0xFFB0A8C8)),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (b in Brush2.entries) {
                    val sel = b == brush
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { brush = b; kit.sound.play("click") }.testTag("brush_${b.name}")) {
                        Box(Modifier.size(if (sel) 54.dp else 46.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(if (sel) Color.White else Color.White.copy(alpha = .7f)),
                            contentAlignment = Alignment.Center) {
                            Canvas(Modifier.size(34.dp)) { brushIcon(b, Color(Fills.colors[color])) }
                        }
                        Text(b.label, style = Kid.copy(color = Color.White, fontSize = 12.sp))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { big = !big; kit.sound.play("click") }.testTag("brush_size")) {
                    Box(Modifier.size(46.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White.copy(alpha = .85f)), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(if (big) 26.dp else 12.dp).clip(CircleShape).background(Ink))
                    }
                    Text(if (big) "Big" else "Small", style = Kid.copy(color = Color.White, fontSize = 12.sp))
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(Modifier.fillMaxWidth().testTag("colors"), horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)) {
                items(Fills.colors.indices.toList()) { f ->
                    Box(Modifier.size(if (f == color) 44.dp else 36.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color(Fills.colors[f]))
                        .border(3.dp, if (f == color) Ink else Color.White, CircleShape).clickable { color = f; kit.sound.play("click") }.testTag("color_$f"))
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (done) Confetti(Rainbow)
    }
    if (done) PopupPanel({}, dismissible = false) {
        Title("What a masterpiece!")
        BigButton("Keep drawing", p.secondary, Modifier.fillMaxWidth(), emoji = "✏️", height = 54.dp, fontSize = 19, tag = "done_more") { done = false }
        BigButton("New page", p.primary, Modifier.fillMaxWidth(), emoji = "📄", height = 52.dp, fontSize = 18, tag = "done_new") {
            kit.ads.levelBreak(kit.activity) { strokes.clear(); done = false }
        }
    }
}

private fun DrawScope.brushIcon(b: Brush2, c: Color) {
    val p = Path().apply { moveTo(size.width * .1f, size.height * .7f); quadraticTo(size.width * .5f, size.height * .05f, size.width * .9f, size.height * .6f) }
    when (b) {
        Brush2.CRAYON -> drawPath(p, c, style = Stroke(size.width * .14f, cap = StrokeCap.Round))
        Brush2.RAINBOW -> drawPath(p, Brush.horizontalGradient(Rainbow), style = Stroke(size.width * .16f, cap = StrokeCap.Round))
        Brush2.GLOW -> { drawCircle(Color(0xFF1C1640), size.minDimension / 2); drawPath(p, c.copy(alpha = .4f), style = Stroke(size.width * .26f, cap = StrokeCap.Round)); drawPath(p, Color.White, style = Stroke(size.width * .07f, cap = StrokeCap.Round)) }
        Brush2.SPARKLE -> for (k in 0 until 6) drawCircle(Rainbow[k], size.width * .07f, Offset(size.width * (.15f + k * .14f), size.height * (.6f - sin(k * .9f) * .3f)))
        Brush2.STAMP -> { drawStar(Offset(size.width * .3f, size.height * .6f), size.width * .2f, c); drawStar(Offset(size.width * .72f, size.height * .35f), size.width * .16f, Color(0xFFFFC233)) }
    }
}

private fun DrawScope.drawStroke(s: Stroke2, pulse: Float) {
    val c = Color(Fills.colors[s.color]); val w = 9.dp.toPx() * s.size
    val pts = s.pts
    if (pts.isEmpty()) return
    val path = Path().apply { moveTo(pts[0].x, pts[0].y); for (pt in pts.drop(1)) lineTo(pt.x, pt.y) }
    when (s.brush) {
        Brush2.CRAYON -> { drawPath(path, c, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)); if (pts.size == 1) drawCircle(c, w / 2, pts[0]) }
        Brush2.RAINBOW -> {
            for (i in 0 until pts.size - 1) drawLine(Rainbow[(i / 3) % Rainbow.size], pts[i], pts[i + 1], w * 1.2f, StrokeCap.Round)
            if (pts.size == 1) drawCircle(Rainbow[0], w * .6f, pts[0])
        }
        Brush2.GLOW -> {
            drawPath(path, c.copy(alpha = .25f * pulse), style = Stroke(w * 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path, c.copy(alpha = .55f), style = Stroke(w * 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path, Color.White, style = Stroke(w * .5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Brush2.SPARKLE -> {
            val r = Random(s.seed)
            for (pt in pts) repeat(2) {
                val o = Offset(pt.x + (r.nextFloat() - .5f) * w * 2.6f, pt.y + (r.nextFloat() - .5f) * w * 2.6f)
                if (r.nextInt(4) == 0) drawStar(o, w * .5f * pulse, Rainbow[r.nextInt(Rainbow.size)]) else drawCircle(Rainbow[r.nextInt(Rainbow.size)], w * .22f, o)
            }
        }
        Brush2.STAMP -> {
            var acc = 0f; var k = 0
            drawStar(pts[0], w * 1.4f, c)
            for (i in 1 until pts.size) {
                acc += hypot(pts[i].x - pts[i - 1].x, pts[i].y - pts[i - 1].y)
                if (acc > w * 3.2f) { acc = 0f; k++; drawStar(pts[i], w * (1.1f + (k % 3) * .25f), if (k % 2 == 0) c else Color(0xFFFFC233)) }
            }
        }
    }
}

/** Drawn logo for splash and menu: a crayon with a rainbow trail and a star. */
@Composable
fun LogoCrayon(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "logo")
    val w by t.animateFloat(-8f, 8f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "w")
    Canvas(modifier) {
        val s = size.minDimension
        for ((k, c) in Rainbow.withIndex()) drawArc(c, 180f, 180f, false, Offset(s * (.12f + k * .045f), s * (.3f + k * .045f)), Size(s * (.76f - k * .09f), s * (.76f - k * .09f)), style = Stroke(s * .045f))
        withTransform({ rotate(-40f + w, Offset(s * .5f, s * .6f)) }) {
            drawRoundRect(Color(0xFF3D8BFF), Offset(s * .2f, s * .53f), Size(s * .5f, s * .14f), androidx.compose.ui.geometry.CornerRadius(s * .03f))
            val tip = Path().apply { moveTo(s * .7f, s * .53f); lineTo(s * .84f, s * .6f); lineTo(s * .7f, s * .67f); close() }
            drawPath(tip, Color(0xFFF5E1C8))
            drawCircle(Color(0xFF3D8BFF), s * .025f, Offset(s * .82f, s * .6f))
        }
        drawStar(Offset(s * .8f, s * .22f), s * .1f, Color(0xFFFFC233))
    }
}
