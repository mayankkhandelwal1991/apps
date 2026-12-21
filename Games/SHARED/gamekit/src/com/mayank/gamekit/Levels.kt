package com.mayank.gamekit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

/** A part of the level screen with its own heading. */
class Chapter(val name: String, val emoji: String, val levels: IntRange, val color: Color? = null)

private class MapRow(val levels: List<Int>, val xs: List<Float>, val ys: List<Float>)
private sealed interface MapItem { class Head(val c: Chapter) : MapItem; class Line(val r: MapRow, val index: Int, val next: Float?) : MapItem }

private val MapStyle.rowHeight: Dp get() = when (this) {
    MapStyle.WINDING -> 92.dp; MapStyle.TRAIL -> 118.dp; MapStyle.HONEY -> 88.dp; MapStyle.ISLANDS -> 128.dp; MapStyle.TICKETS -> 98.dp
    MapStyle.TRAIN -> 108.dp; MapStyle.SHELF -> 108.dp; MapStyle.PLANETS -> 138.dp; MapStyle.STEPS -> 168.dp
}
private val MapStyle.nodeSize: Dp get() = when (this) {
    MapStyle.WINDING -> 68.dp; MapStyle.HONEY -> 72.dp; MapStyle.PLANETS -> 78.dp; MapStyle.TICKETS -> 54.dp; MapStyle.TRAIN -> 54.dp; else -> 60.dp
}

private fun mapRows(style: MapStyle, levels: IntRange): List<MapRow> {
    val out = ArrayList<MapRow>(); var n = levels.first
    while (n <= levels.last) {
        val r = out.size
        val per = when (style) { MapStyle.WINDING -> 1; MapStyle.TICKETS, MapStyle.PLANETS -> 2; MapStyle.TRAIL, MapStyle.ISLANDS -> 3; MapStyle.HONEY -> 4 - r % 2; else -> 4 }
        val ns = (n until minOf(n + per, levels.last + 1)).toList(); n += per
        val back = r % 2 == 1
        val xs = ns.indices.map { i ->
            when (style) {
                MapStyle.WINDING -> .5f + .3f * sin(r * .9f)
                MapStyle.TICKETS -> .25f + .5f * i
                MapStyle.PLANETS -> if ((i == 0) != back) .27f else .73f
                MapStyle.TRAIL, MapStyle.ISLANDS -> (if (back) 2 - i else i) * .31f + .19f
                MapStyle.HONEY -> (i + if (per == 4) .5f else 1f) / 4f
                MapStyle.TRAIN -> .23f + .205f * i
                else -> .14f + .24f * i
            }
        }
        val ys = ns.indices.map { i ->
            when (style) {
                MapStyle.TRAIL -> if (i == 1) .62f else .38f
                MapStyle.ISLANDS -> if (i == 1) .58f else .36f
                MapStyle.PLANETS -> if (i == 0) .3f else .72f
                MapStyle.STEPS -> .68f - .14f * i
                MapStyle.SHELF -> .42f
                MapStyle.TRAIN -> .42f
                else -> .46f
            }
        }
        out += MapRow(ns, xs, ys)
    }
    return out
}

/** Level screen shared by the level-based games; the layout, shapes and colours come from the game's [Look].
 *  Tags: levels (list), level_N, levels_back. Stars come from [Prefs.stars]. */
@Composable
fun LevelSelect(count: Int, onBack: () -> Unit, onPick: (Int) -> Unit) {
    val kit = LocalKit.current
    val stars = remember { IntArray(count + 1) { if (it == 0) 0 else kit.prefs.stars(it) } }
    val chapters = remember {
        (1..count step 20).mapIndexed { i, from -> Chapter("Part ${i + 1}", kit.look.decor[i % kit.look.decor.size], from..minOf(from + 19, count)) }
    }
    LevelMap(chapters, stars, onBack, onPick, bar = {
        Text(kit.look.mapName, style = Kid.copy(color = Color.White, fontSize = 26.sp, textAlign = TextAlign.Center, shadow = TitleShadow), modifier = Modifier.weight(1f))
        Pill("⭐ ${stars.sum()}")
    })
}

@Composable
internal fun Pill(text: String) = Text(
    text, style = Kid.copy(color = Color.White, fontSize = 18.sp),
    modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = .25f)).padding(horizontal = 14.dp, vertical = 8.dp),
)

@Composable
fun LevelMap(chapters: List<Chapter>, stars: IntArray, onBack: () -> Unit, onPick: (Int) -> Unit, bar: @Composable RowScope.() -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val style = kit.look.map
    val count = chapters.last().levels.last
    val first = (1..count).firstOrNull { stars[it] == 0 } ?: count
    val items = remember {
        chapters.flatMap { c ->
            val rows = mapRows(style, c.levels)
            listOf(MapItem.Head(c)) + rows.mapIndexed { i, r -> MapItem.Line(r, i, rows.getOrNull(i + 1)?.xs?.first()) }
        }
    }
    val start = remember { items.indexOfFirst { it is MapItem.Line && first in it.r.levels } }
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (start - 2).coerceAtLeast(0))
    fun pick(n: Int) { kit.intro.value = "Level $n"; onPick(n) }
    BackHandler(onBack = onBack)
    GameBackground(p, vivid = true) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoundButton("◀️", p.primary, size = 50.dp, tag = "levels_back", onClick = onBack)
                bar()
            }
            LazyColumn(Modifier.weight(1f).widthIn(max = 520.dp).fillMaxWidth().testTag("levels"), state = list, contentPadding = PaddingValues(bottom = 24.dp)) {
                items(items.size, contentType = { items[it] is MapItem.Head }) { i ->
                    when (val it = items[i]) {
                        is MapItem.Head -> ChapterCard(it.c, stars)
                        is MapItem.Line -> MapLine(it, stars, first, ::pick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterCard(c: Chapter, stars: IntArray) {
    val p = LocalKit.current.p
    val got = c.levels.sumOf { stars[it] }; val max = c.levels.count() * 3
    val col = c.color ?: p.primary.darker(.12f)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(col, col.lighter(.22f)))).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(c.emoji, fontSize = 30.sp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(c.name, style = Kid.copy(color = Color.White, fontSize = 19.sp))
            Box(Modifier.padding(top = 5.dp).fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)).background(Color.Black.copy(alpha = .22f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(got.toFloat() / max).clip(RoundedCornerShape(5.dp)).background(Color(0xFFFFD84D)))
            }
        }
        Text("$got/$max ★", style = Kid.copy(color = Color.White, fontSize = 14.sp))
    }
}

@Composable
private fun MapLine(line: MapItem.Line, stars: IntArray, first: Int, onPick: (Int) -> Unit) {
    val kit = LocalKit.current; val p = kit.p; val look = kit.look; val style = look.map
    val r = line.r; val node = style.nodeSize; val height = style.rowHeight
    BoxWithConstraints(Modifier.fillMaxWidth().height(height)) {
        val w = maxWidth
        Canvas(Modifier.fillMaxSize()) { mapGround(style, p, r, line.next, node.toPx(), r.levels.map { stars[it] > 0 }) }
        if (style == MapStyle.WINDING) {
            Text(look.decor[line.index % look.decor.size], fontSize = 34.sp, modifier = Modifier.offset(w * (if (r.xs[0] > .5f) .14f else .74f), height * .22f))
        }
        if (style == MapStyle.TRAIN) Text("🚂", fontSize = 40.sp, modifier = Modifier.offset(2.dp, height * .2f))
        r.levels.forEachIndexed { i, n ->
            val open = n == 1 || stars[n - 1] > 0 || stars[n] > 0
            if (style == MapStyle.TICKETS) Ticket(n, open, stars[n], n == first, Modifier.offset(w * (r.xs[i] - .25f), 0.dp).width(w / 2).fillMaxHeight()) { onPick(n) }
            else LevelNode(n, open, stars[n], n == first, node, Modifier.offset(w * r.xs[i] - node / 2, height * r.ys[i] - node / 2)) { onPick(n) }
        }
    }
}

/** The road, shelf, rails... under one row of levels. */
private fun DrawScope.mapGround(style: MapStyle, p: Palette, r: MapRow, next: Float?, node: Float, done: List<Boolean>) {
    val u = 1.dp.toPx(); val w = size.width; val h = size.height
    val pts = r.xs.indices.map { Offset(r.xs[it] * w, r.ys[it] * h) } + listOfNotNull(next?.let { Offset(it * w, h + h * (when (style) { MapStyle.TRAIL -> .38f; MapStyle.ISLANDS -> .36f; MapStyle.PLANETS -> .3f; else -> .46f })) })
    fun road(width: Float, base: Color, dash: Boolean) {
        for (i in 0 until pts.size - 1) {
            val a = pts[i]; val b = pts[i + 1]; val m = (a + b) / 2f
            val path = Path().apply { moveTo(a.x, a.y); if (kotlin.math.abs(a.x - b.x) > kotlin.math.abs(a.y - b.y)) cubicTo(m.x, a.y, m.x, b.y, b.x, b.y) else cubicTo(a.x, m.y, b.x, m.y, b.x, b.y) }
            if (!dash) { drawPath(path, Color.Black.copy(alpha = .14f), style = Stroke(width + 6 * u, cap = StrokeCap.Round)); drawPath(path, base, style = Stroke(width, cap = StrokeCap.Round)) }
            val on = done.getOrElse(i) { false }
            drawPath(path, if (on) Color(0xFFFFE27A) else Color.White.copy(alpha = .75f), style = Stroke(4 * u, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9 * u, 11 * u))))
        }
    }
    when (style) {
        MapStyle.WINDING -> road(26 * u, p.accent.lighter(.45f), false)
        MapStyle.TRAIL -> road(18 * u, p.primary.lighter(.3f), false)
        MapStyle.ISLANDS -> {
            road(0f, Color.White, true)
            for (i in r.xs.indices) { val c = pts[i] + Offset(0f, node * .42f)
                drawOval(Color.White.copy(alpha = .35f), c - Offset(node * .98f, node * .36f), Size(node * 1.96f, node * .9f))
                drawOval(Color(0xFFF3D9A4), c - Offset(node * .86f, node * .3f), Size(node * 1.72f, node * .76f)); drawOval(Color(0xFF7CCB6B), c - Offset(node * .72f, node * .32f), Size(node * 1.44f, node * .56f)) }
        }
        MapStyle.PLANETS -> { road(0f, Color.White, true)
            for (i in r.xs.indices) rotate(-20f, pts[i]) { drawOval(p.accent.lighter(.4f).copy(alpha = .8f), pts[i] - Offset(node * .82f, node * .2f), Size(node * 1.64f, node * .4f), style = Stroke(5 * u)) } }
        MapStyle.SHELF -> {
            val y = r.ys[0] * h + node * .56f
            drawRoundRect(Color.Black.copy(alpha = .18f), Offset(w * .02f, y + 5 * u), Size(w * .96f, 13 * u), CornerRadius(6 * u))
            drawRoundRect(Color(0xFFC98B5A), Offset(w * .02f, y), Size(w * .96f, 13 * u), CornerRadius(6 * u)); drawRoundRect(Color(0xFFE3AE7E), Offset(w * .02f, y), Size(w * .96f, 5 * u), CornerRadius(4 * u))
        }
        MapStyle.TRAIN -> {
            val y = r.ys[0] * h + node * .62f; var x = 0f
            while (x < w) { drawRect(Color(0xFF8D5A3B), Offset(x, y + 9 * u), Size(6 * u, 9 * u)); x += 16 * u }
            drawRect(Color(0xFFE0E0E0), Offset(0f, y + 8 * u), Size(w, 3.5f * u))
            drawLine(Color(0xFF5D4037), Offset(w * .1f, y - 7 * u), Offset(pts[r.xs.size - 1].x, y - 7 * u), 5 * u)
            for (i in r.xs.indices) for (d in listOf(-.28f, .28f)) { val c = Offset(pts[i].x + node * d, y + 1 * u); drawCircle(Color(0xFF3E2723), 8 * u, c); drawCircle(Color(0xFFFFE27A), 3 * u, c) }
        }
        MapStyle.STEPS -> for (i in r.xs.indices) {
            val bw = w * .235f; val top = pts[i].y + node * .5f
            val c = listOf(p.accent, p.primary, p.secondary, p.primary.lighter(.25f))[i % 4]
            drawRoundRect(c.darker(.25f), Offset(pts[i].x - bw / 2, top + 5 * u), Size(bw, h - top - 6 * u), CornerRadius(9 * u))
            drawRoundRect(Brush.verticalGradient(listOf(c.lighter(.25f), c), top, h), Offset(pts[i].x - bw / 2, top), Size(bw, h - top - 6 * u), CornerRadius(9 * u))
        }
        else -> {}
    }
}

/** Colours of a level button: locked, won, open. */
private fun nodeColor(p: Palette, open: Boolean, stars: Int) = when { !open -> Color(0xFFA79DC0); stars > 0 -> p.secondary; else -> p.accent }

/** One level: a chunky shape with stars; the next level to play bounces and has the game's mascot on top. */
@Composable
fun LevelNode(n: Int, open: Boolean, stars: Int, current: Boolean, size: Dp, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val kit = LocalKit.current; val p = kit.p
    val pop = remember { Animatable(.4f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(.5f, 350f)) }
    val src = remember { MutableInteractionSource() }; val pressed by src.collectIsPressedAsState()
    val hop = if (current) rememberInfiniteTransition(label = "hop").animateFloat(0f, 1f, infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "h") else null
    val shape = kit.look.node; val col = nodeColor(p, open, stars)
    Box(modifier.size(size).graphicsLayer { val s = pop.value * (if (pressed) .9f else 1f) * (1f + .06f * (hop?.value ?: 0f)); scaleX = s; scaleY = s }) {
        Box(
            Modifier.fillMaxSize().testTag("level_$n").clickable(src, null, enabled = open, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) { drawNode(shape, col, current, hop?.value ?: 0f) }
            if (open) Text("$n", style = Kid.copy(color = Color.White, fontSize = (size.value * (if (n > 99) .3f else .37f)).sp, shadow = TitleShadow)) else Text("🔒", fontSize = (size.value * .32f).sp)
        }
        if (stars > 0) Text("★".repeat(stars) + "☆".repeat(3 - stars), style = Kid.copy(color = Color(0xFFFFE94D), fontSize = 15.sp, shadow = TitleShadow), modifier = Modifier.align(Alignment.BottomCenter).offset(y = 9.dp))
        if (current) Text(kit.info.logo, fontSize = 24.sp, modifier = Modifier.align(Alignment.TopCenter).graphicsLayer { translationY = -(20 + 9 * (hop?.value ?: 0f)) * density })
    }
}

private fun DrawScope.drawNode(shape: NodeShape, col: Color, current: Boolean, pulse: Float) {
    val r = size.minDimension / 2; val c = Offset(size.width / 2, size.height / 2)
    if (current) drawPath(nodePath(shape, c, r * (1.12f + .14f * pulse)), Color.White.copy(alpha = .65f - .35f * pulse))
    drawPath(nodePath(shape, c + Offset(0f, r * .14f), r * .96f), col.darker(.35f))
    drawPath(nodePath(shape, c, r * .96f), Color.White)
    drawPath(nodePath(shape, c, r * .84f), Brush.verticalGradient(listOf(col.lighter(.35f), col), 0f, size.height))
    drawOval(Color.White.copy(alpha = .35f), Offset(c.x - r * .5f, c.y - r * .68f), Size(r, r * .34f))
}

/** Level as a wide ticket / card: shape with the number on the left, stars on the right. */
@Composable
private fun Ticket(n: Int, open: Boolean, stars: Int, current: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val kit = LocalKit.current; val p = kit.p
    val src = remember { MutableInteractionSource() }; val pressed by src.collectIsPressedAsState()
    val slide = remember { Animatable(0f) }; LaunchedEffect(Unit) { slide.animateTo(1f, spring(.6f, 260f)) }
    val sway = if (current) rememberInfiniteTransition(label = "sway").animateFloat(-2.5f, 2.5f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "s") else null
    val col = nodeColor(p, open, stars)
    Row(
        modifier.graphicsLayer { translationX = (if (n % 2 == 1) -1 else 1) * (1 - slide.value) * 60 * density; alpha = slide.value.coerceIn(0f, 1f); rotationZ = sway?.value ?: 0f; val s = if (pressed) .95f else 1f; scaleX = s; scaleY = s }
            .padding(horizontal = 10.dp, vertical = 7.dp).testTag("level_$n").clickable(src, null, enabled = open, role = Role.Button, onClick = onClick)
            .clip(RoundedCornerShape(18.dp)).background(if (open) Color.White else Color(0xFFE6E1EF)).padding(start = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) { drawNode(kit.look.node, col, false, 0f) }
            if (open) Text("$n", style = Kid.copy(color = Color.White, fontSize = (if (n > 99) 16 else 20).sp, shadow = TitleShadow)) else Text("🔒", fontSize = 17.sp)
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (current) kit.info.logo else kit.look.decor[n % kit.look.decor.size], fontSize = 22.sp, modifier = Modifier.graphicsLayer { alpha = if (open) 1f else .35f })
            Text("★".repeat(stars) + "☆".repeat(3 - stars), style = Kid.copy(color = if (stars > 0) Color(0xFFFFA000) else Color(0xFFBDB6CC), fontSize = 17.sp))
        }
        Box(Modifier.width(12.dp).fillMaxHeight().background(col))
    }
}
