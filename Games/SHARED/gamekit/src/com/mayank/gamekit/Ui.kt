package com.mayank.gamekit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.sin

/** Colours of one game. Every game picks its own palette so the games look distinct. */
data class Palette(
    val skyTop: Color, val skyBottom: Color,
    val primary: Color, val secondary: Color, val accent: Color,
    val ink: Color = Color(0xFF2B2140), val panel: Color = Color.White,
)

val Kid = TextStyle(fontWeight = FontWeight.ExtraBold, color = Color(0xFF2B2140))

fun Color.darker(f: Float = 0.25f) = lerp(this, Color.Black, f)
fun Color.lighter(f: Float = 0.35f) = lerp(this, Color.White, f)

/** The game's animated scene (see [Look]). [vivid] = full strength for menus; behind the gameplay it stays soft. */
@Composable
fun GameBackground(p: Palette, modifier: Modifier = Modifier, vivid: Boolean = false, content: @Composable BoxScope.() -> Unit) {
    val look = LocalKit.current.look
    val t = rememberInfiniteTransition(label = "bg")
    val phase = t.animateFloat(0f, 1f, infiniteRepeatable(tween(28000, easing = LinearEasing)), label = "phase")
    val decor = rememberDecor(look.decor, 26)
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(p.skyTop, p.skyBottom)))) {
        Canvas(Modifier.fillMaxSize()) {
            val f = phase.value
            drawScene(look.scene, p, f, if (vivid) 1f else .38f)
            if (vivid) for (i in 0 until 7) {   // the game's own little things drifting about
                val l = decor[i % decor.size]
                val x = size.width * ((i * .37f + .08f) % 1f) + sin((f * 2 + i * .21f) * 6.2832f) * 14.dp.toPx()
                val y = size.height * (1.08f - (i / 7f + f) % 1f * 1.2f)
                drawText(l, topLeft = Offset(x, y), alpha = .5f)
            }
        }
        content()
    }
}

/** Big candy-style button with a 3D bottom edge that presses down. */
@Composable
fun BigButton(
    text: String, color: Color, modifier: Modifier = Modifier, emoji: String? = null, height: Dp = 64.dp,
    fontSize: Int = 24, enabled: Boolean = true, tag: String? = null, onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val c = if (enabled) color else Color(0xFFB8B3C4)
    val drop = if (pressed) 2.dp else 6.dp
    Box(
        modifier.height(height + 6.dp).let { if (tag != null) it.testTag(tag) else it }
            .clickable(src, null, enabled = enabled, role = Role.Button, onClick = onClick)
    ) {
        Box(Modifier.fillMaxWidth().height(height).offset(y = 6.dp).clip(RoundedCornerShape(height / 2)).background(c.darker(0.3f)))
        Box(
            Modifier.fillMaxWidth().height(height).offset(y = 6.dp - drop).clip(RoundedCornerShape(height / 2))
                .background(Brush.verticalGradient(listOf(c.lighter(0.25f), c))),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (emoji != null) Text(emoji + "  ", fontSize = fontSize.sp)
                Text(text, style = Kid.copy(color = Color.White, fontSize = fontSize.sp, textAlign = TextAlign.Center))
            }
        }
    }
}

/** Round icon button (emoji icon), e.g. settings, undo, hint. [badge] shows a small count. */
@Composable
fun RoundButton(
    emoji: String, color: Color, modifier: Modifier = Modifier, size: Dp = 58.dp, label: String? = null,
    badge: String? = null, enabled: Boolean = true, tag: String? = null, onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val c = if (enabled) color else Color(0xFFB8B3C4)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(size).scale(if (pressed) 0.92f else 1f).let { if (tag != null) it.testTag(tag) else it }
                .shadow(6.dp, CircleShape).clip(CircleShape)
                .background(Brush.verticalGradient(listOf(c.lighter(0.3f), c)))
                .clickable(src, null, enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = (size.value * 0.45f).sp)
            if (badge != null) Box(
                Modifier.align(Alignment.TopEnd).size(22.dp).clip(CircleShape).background(Color(0xFFFF4D6D)),
                contentAlignment = Alignment.Center,
            ) { Text(badge, style = Kid.copy(color = Color.White, fontSize = 12.sp)) }
        }
        if (label != null) Text(label, style = Kid.copy(color = Color.White, fontSize = 13.sp), modifier = Modifier.padding(top = 4.dp))
    }
}

/** White rounded card used by every dialog. */
@Composable
fun Panel(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(32.dp), content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.widthIn(max = 420.dp).shadow(16.dp, shape).clip(shape).background(LocalKit.current.p.accent).padding(5.dp).clip(RoundedCornerShape(27.dp)).background(Color.White).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), content = content,
    )
}

/** Modal panel that pops in with a spring. */
@Composable
fun PopupPanel(onDismiss: () -> Unit, dismissible: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismiss, DialogProperties(dismissOnBackPress = dismissible, dismissOnClickOutside = dismissible)) {
        val s = remember { Animatable(0.6f) }
        LaunchedEffect(Unit) { s.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 500f)) }
        Panel(Modifier.scale(s.value), content = content)
    }
}

@Composable
fun Title(text: String, color: Color = Color(0xFF2B2140), size: Int = 28) =
    Text(text, style = Kid.copy(color = color, fontSize = size.sp, textAlign = TextAlign.Center))

/** Three stars; [count] filled, popping in one after another. */
@Composable
fun Stars(count: Int, size: Dp = 52.dp, animate: Boolean = true) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        for (i in 0 until 3) {
            val a = remember { Animatable(if (animate) 0f else 1f) }
            LaunchedEffect(count) { if (animate) { kotlinx.coroutines.delay(250L * i + 200); a.animateTo(1f, spring(0.4f, 400f)) } }
            val big = if (i == 1) size * 1.25f else size
            Text(
                if (i < count) "⭐" else "☆", fontSize = big.value.sp,
                color = if (i < count) Color.Unspecified else Color(0xFFD5D0E0),
                modifier = Modifier.scale(a.value).rotate((i - 1) * 12f),
            )
        }
    }
}

/** Celebration over the whole screen in the game's own style (see [WinStyle]); fades out after a few seconds. */
@Composable
fun Confetti(@Suppress("UNUSED_PARAMETER") colors: List<Color>, modifier: Modifier = Modifier) {
    val kit = LocalKit.current
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(3200, easing = LinearEasing)) }
    val decor = rememberDecor(kit.look.decor, 30)
    Canvas(modifier.fillMaxSize().graphicsLayer { alpha = ((1f - t.value) * 4f).coerceIn(0f, 1f) }) { if (t.value < 1f) celebrate(kit.look.win, kit.p, t.value * .55f, decor) }
}

/** Toggle row for Settings. */
@Composable
fun ToggleRow(emoji: String, label: String, on: Boolean, color: Color, tag: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFFF4F1FA))
            .let { if (tag != null) it.testTag(tag) else it }.clickable { onChange(!on) }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 26.sp)
        Text(label, style = Kid.copy(fontSize = 19.sp), modifier = Modifier.weight(1f).padding(start = 12.dp))
        Box(
            Modifier.size(width = 58.dp, height = 34.dp).clip(RoundedCornerShape(17.dp)).background(if (on) color else Color(0xFFCFC9DC)),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
        ) { Box(Modifier.padding(4.dp).size(26.dp).clip(CircleShape).background(Color.White)) }
    }
}

/** Small "AD" label: goes on everything that is an advert, including links to our own other games. */
@Composable
fun AdTag(modifier: Modifier = Modifier, text: String = "AD") {
    Text(
        text, style = Kid.copy(color = Color(0xFF3C3C3C), fontSize = 12.sp),
        modifier = modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFFFD54F)).padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/** Offer to watch a video ad. Flat grey box with an AD label, so a child cannot mistake it for a game button. */
@Composable
fun AdOffer(reward: String, tag: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().testTag(tag).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF1F1F1))
            .clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdTag()
        Column(Modifier.padding(start = 10.dp)) {
            Text("Watch a video advert", style = Kid.copy(color = Color(0xFF3C3C3C), fontSize = 15.sp))
            Text("You get $reward. You can skip this.", style = Kid.copy(color = Color(0xFF5F5F5F), fontSize = 13.sp))
        }
    }
}
