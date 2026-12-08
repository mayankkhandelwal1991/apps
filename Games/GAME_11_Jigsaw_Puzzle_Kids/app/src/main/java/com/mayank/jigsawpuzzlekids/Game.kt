package com.mayank.jigsawpuzzlekids

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as GCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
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
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val PAD = .26f            // room around a piece for its knobs, in piece units

@Composable
fun JigsawGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var playing by remember { mutableStateOf<Int?>(if (daily) Levels.DAILY else null) }
    when (val lv = playing) {
        null -> LevelSelect(Levels.COUNT, onBack = exit, onPick = { kit.sound.play("click"); playing = it })
        else -> key(lv) { Puzzle(lv, onLevels = { if (daily) exit() else playing = null }, onNext = { playing = if (it > Levels.COUNT || daily) null else it }) }
    }
}

private class Burst(val id: Int, val x: Float, val y: Float)

@Composable
private fun Puzzle(levelNo: Int, onLevels: () -> Unit, onNext: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val pic = Levels.picture(levelNo, today)
    val cut = remember { Levels.cut(levelNo, today) }
    val board = remember { Board(cut, levelNo * 31L + today) }
    var tick by remember { mutableIntStateOf(0) }
    val order = remember { mutableStateListOf<Int>().apply { addAll(0 until cut.count) } }      // drawing order, last on top
    var dragging by remember { mutableStateOf<Int?>(null) }
    var ghost by remember { mutableStateOf(kit.prefs.bool("ghost", true)) }
    var idle by remember { mutableIntStateOf(0) }
    var hintPiece by remember { mutableStateOf<Int?>(null) }
    val bursts = remember { mutableStateListOf<Burst>() }
    var burstId by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(false) }
    val reveal = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "puzzle")
    val t by inf.animateFloat(0f, 1000f, infiniteRepeatable(tween(1_000_000, easing = LinearEasing)), label = "t")
    val wiggle by inf.animateFloat(-1f, 1f, infiniteRepeatable(tween(180), RepeatMode.Reverse), label = "w")
    BackHandler(onBack = onLevels)

    LaunchedEffect(tick, idle) {
        hintPiece = null
        delay(8_000)
        if (!board.done) { hintPiece = (0 until cut.count).firstOrNull { !board.placed[it] }; kit.sound.play("hint") }
    }
    LaunchedEffect(finished) {
        if (finished) {
            val stars = board.stars
            if (levelNo == Levels.DAILY) { if (stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", stars) } else kit.prefs.setStars(levelNo, stars)
            kit.sound.play("complete"); reveal.animateTo(1f, spring(.5f, 200f)); kit.sound.play("win"); delay(1_400); panel = true
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 48.dp, tag = "puzzle_back", onClick = onLevels)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(Scenes.names[pic], style = Kid.copy(color = Color.White, fontSize = 21.sp))
                    Text(if (levelNo == Levels.DAILY) "Daily puzzle · ${cut.count} pieces" else "Level $levelNo · ${cut.count} pieces", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                }
                RoundButton(if (ghost) "👁️" else "🙈", p.secondary, size = 48.dp, tag = "ghost") { ghost = !ghost; kit.prefs.putBool("ghost", ghost); kit.sound.play("click") }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                val density = LocalDensity.current; val dir = LocalLayoutDirection.current
                val wPx = constraints.maxWidth.toFloat(); val hPx = constraints.maxHeight.toFloat()
                val unit = minOf(wPx / (cut.cols + 2 * PAD * .6f), hPx / (Board.height(cut) + PAD))
                val ox = (wPx - cut.cols * unit) / 2; val oy = unit * PAD * .5f
                val img = remember(unit) {
                    val bw = (cut.cols * unit).roundToInt().coerceAtLeast(1); val bh = (cut.rows * unit).roundToInt().coerceAtLeast(1)
                    ImageBitmap(bw, bh).also { CanvasDrawScope().draw(density, dir, GCanvas(it), Size(bw.toFloat(), bh.toFloat())) { drawScene(pic, 0f) } }
                }
                val trayScale = Board.trayScale(cut)
                tick
                // board with the faint picture and the dashed piece outlines
                Canvas(Modifier.fillMaxSize().testTag("board")) {
                    translate(ox, oy) {
                        drawRoundRect(Color.White.copy(alpha = .92f), Offset(-8f, -8f), Size(cut.cols * unit + 16f, cut.rows * unit + 16f), CornerRadius(18f))
                        if (ghost) drawImage(img, alpha = .22f)
                        for (i in 0 until cut.count) if (!board.placed[i]) {
                            val path = piecePath(cut.edges(i), unit, 0f).apply { translate(Offset(cut.col(i) * unit, cut.row(i) * unit)) }
                            drawPath(path, if (hintPiece == i) Color(0xFFFFC233) else Color(0xFFB9AEDB), style = Stroke(if (hintPiece == i) 6f else 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))))
                        }
                        // tray shelf
                        drawRoundRect(Color.White.copy(alpha = .25f), Offset(-6f, (cut.rows + .15f) * unit), Size(cut.cols * unit + 12f, (Board.height(cut) - cut.rows - .2f) * unit), CornerRadius(22f))
                    }
                }
                // invisible slots for tests
                for (i in 0 until cut.count) Box(Modifier.offset { IntOffset((ox + cut.col(i) * unit).roundToInt(), (oy + cut.row(i) * unit).roundToInt()) }
                    .size(with(density) { unit.toDp() }).testTag("slot_$i"))
                // pieces: composed in a fixed order (moving a node mid-drag would cancel the drag); z-index stacks them
                for (i in 0 until cut.count) key(i) {
                    val pad = unit * PAD
                    val inTray = !board.placed[i] && dragging != i && board.y[i] > cut.rows - .1f
                    val snap = remember { Animatable(1f) }
                    // the piece is drawn smaller in the tray by resizing its layout (not a layer scale), so finger and piece move 1:1
                    val sc = (if (inTray) trayScale else if (dragging == i) 1.06f else 1f) * snap.value
                    val full = unit + 2 * pad; val px = full * sc
                    Canvas(Modifier.offset { IntOffset((ox + (board.x[i] + .5f) * unit - px / 2).roundToInt(), (oy + (board.y[i] + .5f) * unit - px / 2).roundToInt()) }
                        .size(with(density) { px.toDp() }).zIndex(if (dragging == i) 10f else if (board.placed[i]) 0f else 1f + order.indexOf(i) / 100f)
                        .graphicsLayer {
                            rotationZ = if (hintPiece == i && !board.placed[i] && dragging != i) wiggle * 6f else 0f
                        }
                        .pointerInput(i) {
                            if (board.placed[i]) return@pointerInput
                            detectDragGestures(
                                onDragStart = { dragging = i; order.remove(i); order.add(i); kit.sound.play("click", 1.2f); idle++ },
                                onDragEnd = {
                                    dragging = null
                                    val ok = board.drop(i, board.x[i], board.y[i])
                                    if (ok) {
                                        bursts += Burst(burstId++, ox + (cut.col(i) + .5f) * unit, oy + (cut.row(i) + .5f) * unit)
                                        kit.sound.play("pop", .9f + board.placed.count { it } * .04f)
                                        if (board.done) finished = true
                                    } else if (board.y[i] < cut.rows - .2f) kit.sound.play("error", 1.3f)
                                    tick++
                                },
                                onDragCancel = { dragging = null; tick++ },
                            ) { ch, d -> ch.consume(); board.x[i] += d.x / unit; board.y[i] += d.y / unit
                                board.x[i] = board.x[i].coerceIn(-PAD, cut.cols - 1 + PAD); board.y[i] = board.y[i].coerceIn(-PAD, Board.height(cut) - 1f); tick++ }
                        }.testTag("piece_$i")) {
                        tick
                        scale(sc, Offset.Zero) {
                            val path = piecePath(cut.edges(i), unit, pad)
                            if (!board.placed[i]) translate(if (dragging == i) 10f else 4f, if (dragging == i) 14f else 6f) { drawPath(path, Color.Black.copy(alpha = if (dragging == i) .22f else .16f)) }
                            clipPath(path) { drawImage(img, topLeft = Offset(pad - cut.col(i) * unit, pad - cut.row(i) * unit)) }
                            drawPath(path, Color.White.copy(alpha = if (board.placed[i]) .35f else .95f), style = Stroke((if (board.placed[i]) 1.5f else 3.5f) / sc))
                        }
                    }
                }
                for (b in bursts) key(b.id) {
                    val a = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { a.animateTo(1f, tween(600)); bursts.remove(b) }
                    Canvas(Modifier.fillMaxSize().zIndex(20f)) {
                        for (k in 0 until 8) { val ang = k * .785f; drawStar(Offset(b.x + cos(ang) * unit * .7f * a.value, b.y + sin(ang) * unit * .7f * a.value), unit * .09f * (1f - a.value), Color(0xFFFFE45C)) }
                    }
                }
                // finished: the picture comes alive
                if (finished) Canvas(Modifier.fillMaxSize().zIndex(30f).testTag("finished")) {
                    translate(ox, oy) {
                        val s = .9f + .1f * reveal.value
                        drawContext.transform.scale(s, s, Offset(cut.cols * unit / 2, cut.rows * unit / 2))
                        drawRoundRect(Color.White, Offset(-10f, -10f), Size(cut.cols * unit + 20f, cut.rows * unit + 20f), CornerRadius(20f))
                        clipPath(Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, cut.cols * unit, cut.rows * unit, CornerRadius(14f))) }) {
                            drawContext.transform.clipRect(0f, 0f, cut.cols * unit, cut.rows * unit)
                            val sz = Size(cut.cols * unit, cut.rows * unit)
                            drawIntoScene(sz) { drawScene(pic, t) }
                        }
                    }
                }
            }
        }
        if (finished) Confetti(listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color.White))
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("Well done!", "Great puzzling!", "Puzzle star!")[board.stars - 1])
        Stars(board.stars)
        Text("You finished ${Scenes.names[pic]}!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (levelNo != Levels.DAILY && levelNo < Levels.COUNT)
            BigButton("Next puzzle", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onNext(levelNo + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onNext(levelNo) } }
        BigButton(if (levelNo == Levels.DAILY) "Back" else "All puzzles", p.primary, Modifier.fillMaxWidth(), emoji = "🧩", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Draws [block] as if the canvas were exactly [sz] (scenes size themselves from `size`). */
private fun DrawScope.drawIntoScene(sz: Size, block: DrawScope.() -> Unit) {
    val ctx = drawContext; val old = ctx.size
    ctx.size = sz; try { block() } finally { ctx.size = old }
}

/** Outline of a piece with knobs (out) and holes (in); the piece's square starts at (pad, pad). */
fun piecePath(e: Edges, unit: Float, pad: Float): Path {
    val p = Path()
    val corners = listOf(Offset(pad, pad), Offset(pad + unit, pad), Offset(pad + unit, pad + unit), Offset(pad, pad + unit))
    val normals = listOf(Offset(0f, -1f), Offset(1f, 0f), Offset(0f, 1f), Offset(-1f, 0f))
    val tabs = listOf(e.top, e.right, e.bottom, e.left)
    p.moveTo(corners[0].x, corners[0].y)
    for (k in 0 until 4) {
        val a = corners[k]; val b = corners[(k + 1) % 4]; val d = b - a
        fun pt(t: Float, n: Float) = a + d * t + normals[k] * (n * unit * tabs[k])
        if (tabs[k] == 0) { p.lineTo(b.x, b.y); continue }
        val q1 = pt(.36f, 0f); p.lineTo(q1.x, q1.y)
        val c1 = pt(.42f, .08f); val c2 = pt(.28f, .24f); val m = pt(.5f, .24f)
        p.cubicTo(c1.x, c1.y, c2.x, c2.y, m.x, m.y)
        val c3 = pt(.72f, .24f); val c4 = pt(.58f, .08f); val q2 = pt(.64f, 0f)
        p.cubicTo(c3.x, c3.y, c4.x, c4.y, q2.x, q2.y)
        p.lineTo(b.x, b.y)
    }
    p.close()
    return p
}

/** Drawn logo: four bright jigsaw pieces, one floating into place. */
@Composable
fun LogoJigsaw(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val f by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "f")
    val cut = remember { Cut(2, 2, 7) }
    Canvas(modifier) {
        val unit = size.minDimension * .34f; val o = Offset((size.width - 2 * unit) / 2, (size.height - 2 * unit) / 2)
        val cols = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF3D8BFF), Color(0xFF2ECC71))
        for (i in 0 until 4) {
            val lift = if (i == 3) Offset(unit * .25f, unit * .25f) * f else Offset.Zero
            translate(o.x + cut.col(i) * unit + lift.x, o.y + cut.row(i) * unit + lift.y) {
                val path = piecePath(cut.edges(i), unit, 0f)
                drawPath(path, cols[i]); drawPath(path, Color.White, style = Stroke(unit * .05f))
            }
        }
    }
}
