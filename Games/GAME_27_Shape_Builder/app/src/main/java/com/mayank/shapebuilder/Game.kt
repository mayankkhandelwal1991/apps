package com.mayank.shapebuilder

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.sin

private val Party = listOf(Color(0xFFFF4D6D), Color(0xFFFFC233), Color(0xFF2ECC71), Color(0xFF3D8BFF), Color(0xFFA259FF))
val KindColor = mapOf(
    Kind.SQUARE to Color(0xFF3D8BFF), Kind.TRI to Color(0xFFFF8A3D), Kind.RECT to Color(0xFF2ECC71),
    Kind.CIRCLE to Color(0xFFFFC233), Kind.SEMI to Color(0xFFA259FF), Kind.ROOF to Color(0xFFFF4D6D),
)

fun shapePath(k: Kind, rot: Int, c: Offset, unit: Float): Path = Path().apply {
    val pts = k.points(rot)
    pts.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(c.x + x * unit, c.y + y * unit) else lineTo(c.x + x * unit, c.y + y * unit) }
    close()
}

fun DrawScope.shape(k: Kind, rot: Int, c: Offset, unit: Float, alpha: Float = 1f) {
    val col = KindColor[k]!!
    val p = shapePath(k, rot, c, unit)
    drawPath(p, Brush.verticalGradient(listOf(col.copy(alpha = alpha).let { Color(minOf(1f, it.red + .15f), minOf(1f, it.green + .15f), minOf(1f, it.blue + .15f), alpha) }, col.copy(alpha = alpha)), c.y - unit * 2, c.y + unit * 2))
    drawPath(p, col.copy(red = col.red * .7f, green = col.green * .7f, blue = col.blue * .7f, alpha = alpha), style = Stroke(unit * .1f, join = StrokeJoin.Round))
}

@Composable
fun ShapeGame(daily: Boolean, exit: () -> Unit) {
    var level by remember { mutableStateOf(if (daily) Levels.DAILY else -1) }
    if (level < 0) LevelSelect(Levels.COUNT, onBack = exit, onPick = { level = it })
    else key(level) { Play(level, onLevels = { if (level == Levels.DAILY) exit() else level = -1 }, onGo = { level = it }) }
}

@Composable
private fun Play(n: Int, onLevels: () -> Unit, onGo: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val today = System.currentTimeMillis() / 86_400_000L
    val build = remember { Build(Levels.level(n, today)) }
    val lv = build.level
    val pic = build.picture
    val speaker = rememberSpeaker()
    val scope = rememberCoroutineScope()
    var tick by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var lastSlot by remember { mutableIntStateOf(-1) }
    var panel by remember { mutableStateOf(false) }
    var dragging by remember { mutableIntStateOf(-1) }
    var dragAt by remember { mutableStateOf(Offset.Zero) }
    var rootAt by remember { mutableStateOf(Offset.Zero) }
    var boardAt by remember { mutableStateOf(Offset.Zero) }
    var unitPx by remember { mutableStateOf(1f) }
    val trayAt = remember { mutableStateMapOf<Int, Offset>() }
    val snap = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "t")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2_000, easing = LinearEasing)), label = "loop")
    val pulse by inf.animateFloat(.35f, .8f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "pulse")
    val done = build.done
    BackHandler(onBack = onLevels)
    LaunchedEffect(Unit) { delay(400); speaker.say("Let's build a ${pic.name.lowercase()}!") }

    fun turn(pc: Piece) { build.turn(pc); kit.sound.play("click", 1.1f); tick++ }
    fun select(pc: Piece) { if (pc.slot >= 0 || done) return; if (selected == pc.id) turn(pc) else { selected = pc.id; kit.sound.play("pop"); tick++ } }

    fun place(pc: Piece, slot: Int) {
        val r = build.place(pc, slot)
        if (r == Place.PLACED || r == Place.DONE) { lastSlot = slot; scope.launch { snap.snapTo(1.25f); snap.animateTo(1f, tween(250)) } }
        when (r) {
            Place.PLACED -> { kit.sound.play("star", 1f + build.pieces.count { it.slot >= 0 } * .05f); selected = -1 }
            Place.DONE -> {
                selected = -1
                if (n == Levels.DAILY) { if (build.stars > kit.prefs.int("daily_$today")) kit.prefs.putInt("daily_$today", build.stars) } else kit.prefs.setStars(n, build.stars)
                scope.launch { kit.sound.play("complete"); delay(350); kit.sound.play("win"); kit.sound.buzz(40); speaker.say("You built a ${pic.name.lowercase()}!"); delay(2_400); panel = true }
            }
            Place.TURN -> { kit.sound.play("hint"); speaker.say("Turn it around!"); scope.launch { shake.animateTo(1f, tween(300)); shake.snapTo(0f) } }
            Place.WRONG -> { kit.sound.play("error"); kit.sound.buzz(25); scope.launch { shake.animateTo(1f, tween(300)); shake.snapTo(0f) } }
            Place.TAKEN, Place.IGNORED -> kit.sound.play("tap", .8f)
        }
        tick++
    }

    GameBackground(p) {
        Box(Modifier.fillMaxSize().onGloballyPositioned { rootAt = it.positionInRoot() }) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RoundButton("◀️", p.primary, size = 48.dp, tag = "shape_back", onClick = onLevels)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (done) "A ${pic.name}!" else "Build a ${pic.name.lowercase()}", style = Kid.copy(color = Color.White, fontSize = 21.sp))
                        Text(if (n == Levels.DAILY) "Daily build" else "Level $n", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 13.sp))
                    }
                    RoundButton("🔄", p.secondary, size = 48.dp, enabled = selected >= 0 && !done, tag = "turn") { build.pieces.getOrNull(selected)?.let { turn(it) } }
                }
                @Suppress("UNUSED_EXPRESSION") tick
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    val unit = minOf(maxWidth / Pictures.W, maxHeight / Pictures.H)
                    val density = LocalDensity.current
                    Box(Modifier.size(unit * Pictures.W, unit * Pictures.H).shadow(10.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFFFEBD0))))
                        .onGloballyPositioned { boardAt = it.positionInRoot(); unitPx = with(density) { unit.toPx() } }.testTag("board")) {
                        @Suppress("UNUSED_EXPRESSION") tick
                        val sel = build.pieces.getOrNull(selected)
                        Canvas(Modifier.fillMaxSize()) {
                            val u = size.width / Pictures.W
                            // the picture comes alive when it is done
                            val tau = (t * 2 * PI).toFloat()
                            val move = if (!done) Offset.Zero else when (pic.name) {
                                "Rocket" -> Offset(0f, -kotlin.math.abs(sin(tau)) * u * .8f)
                                "Car" -> Offset(sin(tau) * u * .8f, 0f)
                                "Fish" -> Offset(sin(tau) * u * .6f, sin(tau * 2) * u * .2f)
                                "Boat", "Bird", "Butterfly" -> Offset(0f, sin(tau) * u * .3f)
                                else -> Offset(0f, -kotlin.math.abs(sin(tau)) * u * .3f)
                            }
                            for ((i, s) in build.slots.withIndex()) {
                                val c = Offset(s.x * u, s.y * u)
                                val placed = build.pieces.firstOrNull { it.slot == i }
                                if (placed != null) {
                                    val sc = if (i == lastSlot) snap.value else 1f
                                    shape(s.kind, s.rot, c + move, u * sc)
                                } else {
                                    val path = shapePath(s.kind, s.rot, c, u)
                                    if (lv.outlines) {
                                        drawPath(path, Color.Black.copy(alpha = .07f))
                                        val hint = sel != null && sel.kind == s.kind && lv.n in 1..10
                                        drawPath(path, (if (hint) KindColor[s.kind]!!.copy(alpha = pulse) else Color(0xFF8A7A6A).copy(alpha = .6f)),
                                            style = Stroke(u * .08f, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(u * .3f, u * .2f))))
                                    } else drawPath(path, Color(0xFF6B5B4B).copy(alpha = .35f))
                                }
                            }
                            if (done) for (k in 0..7) { val a = tau + k * PI.toFloat() / 4; drawCircle(Party[k % 5].copy(alpha = .8f), u * .15f, Offset(size.width / 2 + sin(a) * size.width * .42f, size.height / 2 + kotlin.math.cos(a) * size.height * .42f)) }
                        }
                        for ((i, s) in build.slots.withIndex()) {
                            val (w, h) = if (s.rot % 2 == 0) s.kind.w to s.kind.h else s.kind.h to s.kind.w
                            Box(Modifier.offset(unit * (s.x - w / 2f), unit * (s.y - h / 2f)).size(unit * w, unit * h)
                                .pointerInput(i) { detectTapGestures(onTap = { build.pieces.getOrNull(selected)?.let { pc -> place(pc, i) } ?: kit.sound.play("tap", .8f) }) }
                                .testTag(if (build.free(i)) "slot_$i" else "filled_$i"))
                        }
                        if (done) Box(Modifier.fillMaxSize().testTag("built"))
                    }
                }
                // the tray
                Row(Modifier.fillMaxWidth().padding(10.dp).height(84.dp).testTag("placed_${build.pieces.count { it.slot >= 0 }}"), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                    for (pc in build.pieces) key(pc.id) {
                        val inTray = pc.slot < 0
                        val isSel = selected == pc.id
                        Box(Modifier.weight(1f).aspectRatio(1f).alpha(if (!inTray) .15f else if (dragging == pc.id) .3f else 1f)
                            .offset(x = if (isSel) (sin(shake.value * PI.toFloat() * 4) * 6).dp else 0.dp)
                            .clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = if (isSel) .95f else .6f))
                            .border(if (isSel) 3.dp else 0.dp, if (isSel) p.secondary else Color.Transparent, RoundedCornerShape(14.dp))
                            .onGloballyPositioned { trayAt[pc.id] = it.positionInRoot() }
                            .pointerInput(pc.id) { detectTapGestures(onTap = { select(pc) }) }
                            .pointerInput(pc.id) {
                                detectDragGestures(
                                    onDragStart = { o -> if (inTray && !done) { dragging = pc.id; selected = pc.id; dragAt = (trayAt[pc.id] ?: Offset.Zero) + o; kit.sound.play("pop") } },
                                    onDrag = { ch, d -> ch.consume(); if (dragging == pc.id) dragAt += d },
                                    onDragEnd = {
                                        if (dragging == pc.id) {
                                            val g = (dragAt - boardAt) / unitPx
                                            build.nearest(g.x, g.y)?.let { place(pc, it) }
                                            dragging = -1
                                        }
                                    },
                                    onDragCancel = { dragging = -1 },
                                )
                            }
                            .testTag(if (inTray) "piece_${pc.id}" else "used_${pc.id}")) {
                            @Suppress("UNUSED_EXPRESSION") tick
                            Canvas(Modifier.fillMaxSize().padding(6.dp).testTag("rot_${pc.id}_${pc.rot}")) { shape(pc.kind, pc.rot, center, size.minDimension / 4.6f) }
                        }
                    }
                }
                Text(if (done) "" else if (selected >= 0) "Tap the shape again to turn it" else "Drag a shape onto the picture", style = Kid.copy(fontSize = 14.sp, color = Color.White),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp))
            }
            // the piece being dragged
            if (dragging >= 0) Canvas(Modifier.fillMaxSize()) {
                val pc = build.pieces[dragging]; shape(pc.kind, pc.rot, dragAt - rootAt, unitPx, .9f)
            }
        }
        if (done) Confetti(Party)
    }
    if (panel) PopupPanel({}, dismissible = false) {
        Title(listOf("You built it!", "Great building!", "Shape master!")[build.stars - 1])
        Stars(build.stars)
        Text("A ${pic.name.lowercase()}" + if (build.mistakes > 0) " · ${build.mistakes} wrong shapes" else " · no wrong shapes!", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result"))
        if (n != Levels.DAILY && n < Levels.COUNT)
            BigButton("Next build", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "result_next") { kit.ads.levelBreak(kit.activity) { onGo(n + 1) } }
        BigButton("Play again", p.accent, Modifier.fillMaxWidth(), emoji = "🔁", height = 52.dp, fontSize = 18, tag = "result_again") { kit.ads.levelBreak(kit.activity) { onGo(n) } }
        BigButton(if (n == Levels.DAILY) "Back" else "Levels", p.primary, Modifier.fillMaxWidth(), emoji = "🗺️", height = 52.dp, fontSize = 18, tag = "result_levels") { kit.ads.levelBreak(kit.activity) { onLevels() } }
    }
}

/** Drawn logo: the house builds itself piece by piece, then the sun comes out. */
@Composable
fun LogoShapes(modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "logo")
    val k by inf.animateFloat(0f, 6f, infiniteRepeatable(tween(4_000, easing = LinearEasing)), label = "k")
    Canvas(modifier) {
        val u = size.minDimension / 11f
        val pic = Pictures.all[0]
        for ((i, s) in pic.slots.withIndex()) {
            val c = Offset((s.x + .5f) * u, (s.y + .3f) * u)
            if (k >= i) shape(s.kind, s.rot, c, u) else drawPath(shapePath(s.kind, s.rot, c, u), Color.Black.copy(alpha = .28f), style = Stroke(u * .12f))   // first shape always in; dark outlines show on the pale badge
        }
    }
}
