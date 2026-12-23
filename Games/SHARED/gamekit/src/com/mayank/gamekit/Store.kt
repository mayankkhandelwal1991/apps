package com.mayank.gamekit

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

/** One of our games, for the "More games" screen. Only [released] games are shown (others are not on Play yet). */
data class CatalogGame(val pkg: String, val title: String, val emoji: String, val tagline: String, val color: Color, val released: Boolean)

/** All games of the series. Set released = true once a game is live on Google Play. */
object Catalog {
    val games = listOf(
        CatalogGame("com.mayank.colorsortkids", "Color Sort Kids", "🎨", "Sort the colourful balls", Color(0xFF7C4DFF), true),
        CatalogGame("com.mayank.happypetworld", "Happy Pet World", "🐶", "Feed, wash and play", Color(0xFFFF8A65), true),
        CatalogGame("com.mayank.fruitmatchmania", "Fruit Match Mania", "🍓", "Match three fruits", Color(0xFFEF5350), true),
        CatalogGame("com.mayank.brainykidsacademy", "Brainy Kids Academy", "🧠", "Maths and memory games", Color(0xFF26A69A), false),
        CatalogGame("com.mayank.littlecarracing", "Little Car Racing", "🏎️", "One-finger racing", Color(0xFF42A5F5), false),
        CatalogGame("com.mayank.magicdrawingkids", "Magic Drawing Kids", "🎨", "Colour and draw", Color(0xFFEC407A), true),
        CatalogGame("com.mayank.animalrescuepuzzle", "Animal Rescue Puzzle", "🐰", "Lead animals to safety", Color(0xFF66BB6A), true),
        CatalogGame("com.mayank.bubblepopfriends", "Bubble Pop Friends", "🔵", "Aim and pop bubbles", Color(0xFF29B6F6), false),
        CatalogGame("com.mayank.sweetcandysort", "Sweet Candy Sort", "🍬", "Candy jar puzzles", Color(0xFFFF7043), true),
        CatalogGame("com.mayank.tinychefworld", "Tiny Chef World", "🍕", "Cook pizzas and cakes", Color(0xFFFFA726), true),
        CatalogGame("com.mayank.jigsawpuzzlekids", "Jigsaw Puzzle Kids", "🧩", "Put the picture together", Color(0xFF5C6BC0), true),
        CatalogGame("com.mayank.babypianomusic", "Baby Piano Music", "🎹", "Play songs and sounds", Color(0xFFAB47BC), true),
        CatalogGame("com.mayank.abctracing", "ABC Tracing", "🔤", "Learn to write letters", Color(0xFF26A69A), true),
        CatalogGame("com.mayank.dottodotpictures", "Dot to Dot Pictures", "✏️", "Join the dots", Color(0xFF8D6E63), true),
        CatalogGame("com.mayank.hiddenobjectsfun", "Hidden Objects Fun", "🔎", "Find the hidden things", Color(0xFF78909C), true),
    )
}

object Store {
    /** Our quiz app for children, linked from the home screen of every game. */
    const val KIDS_QUIZ = "com.mk.kidsquiz"

    fun web(pkg: String) = "https://play.google.com/store/apps/details?id=$pkg"

    fun open(context: Context, pkg: String) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(market) } catch (_: ActivityNotFoundException) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(web(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }

    fun share(context: Context, title: String, text: String) {
        val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "$text\n${web(context.packageName.removeSuffix(".debug"))}")
        runCatching { context.startActivity(Intent.createChooser(i, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}

/**
 * Parental gate: anything that leaves the game (store, share) first asks a sum a young child cannot do
 * (two-digit multiplication picked on a keypad). Required by the Google Play Families policy.
 */
@Composable
fun ParentalGate(p: Palette, onPass: () -> Unit, onCancel: () -> Unit) {
    val q = remember { Pair(Random.nextInt(3, 10), Random.nextInt(12, 20)) }
    var typed by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    PopupPanel(onCancel) {
        Title("Ask a grown-up", size = 24)
        Text("For parents: what is ${q.first} × ${q.second}?", style = Kid.copy(fontSize = 18.sp, textAlign = TextAlign.Center))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (wrong) Color(0xFFFFE3E8) else Color(0xFFF4F1FA)).padding(12.dp).testTag("gate_answer"),
            contentAlignment = Alignment.Center,
        ) { Text(typed.ifEmpty { " " }, style = Kid.copy(fontSize = 28.sp)) }
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("⌫", "0", "✔"))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    r.forEach { k ->
                        Box(
                            Modifier.size(64.dp, 52.dp).clip(RoundedCornerShape(14.dp))
                                .background(if (k == "✔") p.primary else Color(0xFFEDE8F6)).testTag("gate_$k")
                                .clickable {
                                    wrong = false
                                    when (k) {
                                        "⌫" -> typed = typed.dropLast(1)
                                        "✔" -> if (typed == (q.first * q.second).toString()) onPass() else { wrong = true; typed = "" }
                                        else -> if (typed.length < 3) typed += k
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) { Text(k, style = Kid.copy(fontSize = 22.sp, color = if (k == "✔") Color.White else Color(0xFF2B2140))) }
                    }
                }
            }
        }
        Text("Cancel", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF8A82A0)), modifier = Modifier.clickable(onClick = onCancel).padding(8.dp))
    }
}

/** One of our children's apps as a row; [onOpen] goes through the parental gate (handled by the caller). */
@Composable
internal fun PromoRow(g: PromoFeed.Item, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFFF1F1F1)).clickable(onClick = onOpen).padding(12.dp).testTag("promo_row"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Color(g.color)), contentAlignment = Alignment.Center) { Text(g.emoji, fontSize = 28.sp) }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(g.name, style = Kid.copy(fontSize = 18.sp))
            Text(g.line, style = Kid.copy(fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, color = Color(0xFF6B6380)))
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AdTag()
            Text("Google Play ↗", style = Kid.copy(fontSize = 11.sp, color = Color(0xFF5F5F5F)))
        }
    }
}

/** Our other children's apps, as chosen in the admin console; each opens its Play page (after the parental gate, handled by the caller). */
@Composable
internal fun MoreGamesList(selfPkg: String, onOpen: (PromoFeed.Item) -> Unit) {
    val others = Promo.feed?.items.orEmpty().filter { it.pkg != selfPkg.removeSuffix(".debug") }
    Column(Modifier.fillMaxWidth().heightIn(max = 400.dp).verticalScroll(rememberScrollState()).padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (others.isEmpty()) {
            Text("🚀", fontSize = 48.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("More fun games are coming soon!", style = Kid.copy(fontSize = 19.sp, textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth())
        }
        others.forEach { g -> PromoCard(g) { onOpen(g) } }
    }
}

/** One game as a small spotlight card (same look as "Try another game!"): its colours, its icon bobbing in a white tile, name, line and "FREE". */
@Composable
internal fun PromoCard(g: PromoFeed.Item, onOpen: () -> Unit) {
    val c = Color(g.color)
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "card")
    fun loop(ms: Int) = androidx.compose.animation.core.infiniteRepeatable<Float>(
        androidx.compose.animation.core.tween(ms, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        androidx.compose.animation.core.RepeatMode.Reverse,
    )
    val bob by t.animateFloat(-3f, 3f, loop(1000), label = "bob")
    val twinkle by t.animateFloat(0.25f, 1f, loop(800), label = "twinkle")
    Box(
        Modifier.fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.lighter(0.4f), c, c.darker(0.25f))))
            .clickable(onClick = onOpen)
            .padding(12.dp)
            .testTag("promo_row"),
    ) {
        Text("✨", fontSize = 14.sp, modifier = Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = twinkle })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(62.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White.copy(alpha = 0.25f)))
                Box(
                    Modifier.size(50.dp)
                        .graphicsLayer { translationY = bob * density }
                        .shadow(6.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) { Text(g.emoji, fontSize = 30.sp) }
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(g.name, maxLines = 1, style = Kid.copy(color = Color.White, fontSize = 18.sp, shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.25f), androidx.compose.ui.geometry.Offset(0f, 2f), 4f)))
                Text(g.line, maxLines = 1, style = Kid.copy(color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold))
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AdTag()
                Text(
                    "FREE ▶",
                    style = Kid.copy(color = c.darker(0.35f), fontSize = 12.sp),
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/**
 * The "Try another game!" spotlight: the game's own colours, its icon bobbing on a glowing halo, sparkles,
 * name and line. A tap goes to [onOpen] (the caller puts the parental gate in front).
 */
@Composable
internal fun PromoSpotlight(g: PromoFeed.Item, onOpen: () -> Unit) {
    val c = Color(g.color)
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "spotlight")
    fun loop(ms: Int) = androidx.compose.animation.core.infiniteRepeatable<Float>(
        androidx.compose.animation.core.tween(ms, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        androidx.compose.animation.core.RepeatMode.Reverse,
    )
    val bob by t.animateFloat(-7f, 7f, loop(900), label = "bob")
    val tilt by t.animateFloat(-7f, 7f, loop(1400), label = "tilt")
    val glow by t.animateFloat(0.86f, 1.08f, loop(1100), label = "glow")
    val twinkle by t.animateFloat(0.25f, 1f, loop(700), label = "twinkle")
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.lighter(0.45f), c, c.darker(0.3f))))
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .testTag("promo_spotlight"),
    ) {
        Text("✨", fontSize = 22.sp, modifier = Modifier.align(Alignment.TopStart).graphicsLayer { alpha = twinkle })
        Text("⭐", fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp).graphicsLayer { alpha = 1.25f - twinkle })
        Text("✨", fontSize = 18.sp, modifier = Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = 1.25f - twinkle })
        Text("⭐", fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp, bottom = 40.dp).graphicsLayer { alpha = twinkle })
        AdTag(Modifier.align(Alignment.TopEnd))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(128.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(120.dp).graphicsLayer { scaleX = glow; scaleY = glow }.clip(androidx.compose.foundation.shape.CircleShape).background(Color.White.copy(alpha = 0.28f)))
                Box(
                    Modifier.size(96.dp)
                        .graphicsLayer { translationY = bob * density; rotationZ = tilt }
                        .shadow(12.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) { Text(g.emoji, fontSize = 58.sp) }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.size(10.dp))
            Text(g.name, style = Kid.copy(color = Color.White, fontSize = 27.sp, textAlign = TextAlign.Center, shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.25f), androidx.compose.ui.geometry.Offset(0f, 3f), 6f)))
            Text(g.line, style = Kid.copy(color = Color.White.copy(alpha = 0.92f), fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, textAlign = TextAlign.Center))
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
            Text(
                "FREE on Google Play",
                style = Kid.copy(color = c.darker(0.35f), fontSize = 13.sp),
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}
