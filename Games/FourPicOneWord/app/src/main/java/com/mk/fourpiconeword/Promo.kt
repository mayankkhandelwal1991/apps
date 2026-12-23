package com.mk.fourpiconeword

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.concurrent.thread
import kotlin.random.Random

/**
 * Promotions of our other children's apps, as chosen in the Kids Quiz admin console (Promotions), see [PromoFeed]:
 * the "More games" list, a question on leaving, and once a day a card after a few minutes of play.
 * Every tap first asks a grown-up (a sum a young child cannot do). No release needed to change the list.
 */
internal object Promo {
    /** Live on Google Play on 23 Dec 2026: used until the admin list has been downloaded once. */
    private val builtIn = listOf(
        PromoFeed.Item("com.mk.kidsquiz", "Kids Quiz", "किड्स क्विज़", "🧠", "LKG to Class 10 quizzes", "LKG से कक्षा 10 तक क्विज़", 0xFF5E35B1, kids = true),
        PromoFeed.Item("com.mk.fourpiconeword", "4 Pics 1 Word", "4 चित्र 1 शब्द", "🖼️", "Guess the word", "शब्द पहचानें", 0xFF00897B, kids = true),
        PromoFeed.Item("com.mk.piano", "Piano", "पियानो", "🎹", "Play real songs", "गाने बजाएँ", 0xFF3949AB, kids = true),
        PromoFeed.Item("com.mk.balloonCrush", "Balloon Pop", "बलून पॉप", "🎈", "Pop the balloons", "गुब्बारे फोड़ें", 0xFFE53935, kids = true),
        PromoFeed.Item("com.mayank.colorsortkids", "Color Sort Kids", "कलर सॉर्ट", "🎨", "Sort the colourful balls", "रंगीन गेंदें छाँटें", 0xFF7C4DFF, kids = true),
        PromoFeed.Item("com.mayank.happypetworld", "Happy Pet World", "हैप्पी पेट", "🐶", "Feed, wash and play", "खिलाएँ, नहलाएँ, खेलें", 0xFFFF8A65, kids = true),
        PromoFeed.Item("com.mayank.fruitmatchmania", "Fruit Match Mania", "फ्रूट मैच", "🍓", "Match three fruits", "तीन फल मिलाएँ", 0xFFEF5350, kids = true),
        PromoFeed.Item("com.mayank.magicdrawingkids", "Magic Drawing", "मैजिक ड्रॉइंग", "✏️", "Colour and draw", "रंग भरें, चित्र बनाएँ", 0xFFEC407A, kids = true),
        PromoFeed.Item("com.mayank.animalrescuepuzzle", "Animal Rescue", "एनिमल रेस्क्यू", "🐰", "Lead animals to safety", "जानवरों को बचाएँ", 0xFF66BB6A, kids = true),
        PromoFeed.Item("com.mayank.sweetcandysort", "Sweet Candy Sort", "कैंडी सॉर्ट", "🍬", "Candy jar puzzles", "कैंडी पज़ल", 0xFFFF7043, kids = true),
        PromoFeed.Item("com.mayank.tinychefworld", "Tiny Chef World", "टाइनी शेफ़", "🍕", "Cook pizzas and cakes", "पिज़्ज़ा और केक बनाएँ", 0xFFFFA726, kids = true),
        PromoFeed.Item("com.mayank.jigsawpuzzlekids", "Jigsaw Puzzle Kids", "जिगसॉ पज़ल", "🧩", "Put the picture together", "चित्र जोड़ें", 0xFF5C6BC0, kids = true),
        PromoFeed.Item("com.mayank.babypianomusic", "Baby Piano Music", "बेबी पियानो", "🎵", "Songs and sounds", "गाने और आवाज़ें", 0xFFAB47BC, kids = true),
        PromoFeed.Item("com.mayank.abctracing", "ABC Tracing", "ABC ट्रेसिंग", "🔤", "Learn to write letters", "अक्षर लिखना सीखें", 0xFF26A69A, kids = true),
        PromoFeed.Item("com.mayank.dottodotpictures", "Dot to Dot", "डॉट टू डॉट", "🔵", "Join the dots", "बिंदु जोड़ें", 0xFF8D6E63, kids = true),
        PromoFeed.Item("com.mayank.hiddenobjectsfun", "Hidden Objects", "छिपी चीज़ें", "🔎", "Find the hidden things", "छिपी चीज़ें खोजें", 0xFF78909C, kids = true),
    )

    var feed by mutableStateOf<PromoFeed.Feed?>(PromoFeed.parse(null, "", kidsHost = true, builtIn = builtIn))
        private set
    private var started = false

    /** Open the "More games" list. */
    var showList by mutableStateOf(false)
    /** Non-null while asking "Leave?": runs when the player really leaves. */
    var leave by mutableStateOf<(() -> Unit)?>(null)

    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        feed = PromoFeed.cached(app, app.packageName, kidsHost = true, builtIn = builtIn)
        thread(name = "promo") {
            val f = PromoFeed.load(app, app.packageName, kidsHost = true, builtIn = builtIn)
            Handler(Looper.getMainLooper()).post { feed = f }
        }
    }

    fun items(context: Context): List<PromoFeed.Item> =
        feed?.items.orEmpty().filter { it.pkg != context.packageName.removeSuffix(".debug") }

    /** "More games": our list in the app (or the Play page of all our games when the admin switched the list off). */
    fun more(activity: Activity) {
        if (feed?.places?.button == true && items(activity).isNotEmpty()) showList = true
        else open(activity, "https://play.google.com/store/apps/developer?id=Mayank+Logic")
    }

    /** Leaving the game: first one of our other games, if the admin allows it; else [finish] at once. */
    fun askLeave(activity: Activity, finish: () -> Unit) {
        if (feed?.places?.exit == true && items(activity).isNotEmpty()) leave = finish else finish()
    }

    fun store(activity: Activity, pkg: String) {
        if (!open(activity, "market://details?id=$pkg")) open(activity, "https://play.google.com/store/apps/details?id=$pkg")
    }

    private fun open(activity: Activity, url: String): Boolean = try {
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

/** Put before the game's own content: Back with nothing else to close asks "Leave?" (the game's own Back handling comes first). */
@Composable
internal fun PromoBack(activity: Activity) {
    val places = Promo.feed?.places
    BackHandler(enabled = places?.exit == true && Promo.items(activity).isNotEmpty()) { Promo.askLeave(activity) { activity.finish() } }
}

/** Put after the game's content: the dialogs (list, leaving, the daily card) and the parental gate. */
@Composable
internal fun PromoLayer(activity: Activity) {
    var gateFor by remember { mutableStateOf<String?>(null) }
    var daily by remember { mutableStateOf<PromoFeed.Item?>(null) }
    val open: (PromoFeed.Item) -> Unit = { gateFor = it.pkg }
    LaunchedEffect(Unit) {
        Promo.start(activity)
        val pl = Promo.feed?.places ?: return@LaunchedEffect
        if (!pl.timer) return@LaunchedEffect
        val prefs = activity.getSharedPreferences("promo_feed", Context.MODE_PRIVATE)
        val today = java.time.LocalDate.now().toString()
        if (prefs.getString("timer_day", "") == today) return@LaunchedEffect
        kotlinx.coroutines.delay((Promo.feed?.places?.timerMin ?: pl.timerMin) * 60_000L)
        if (Promo.feed?.places?.timer != true) return@LaunchedEffect
        val g = Promo.items(activity).randomOrNull() ?: return@LaunchedEffect
        prefs.edit().putString("timer_day", today).apply()
        daily = g
    }

    if (Promo.showList) androidx.compose.ui.window.Dialog(onDismissRequest = { Promo.showList = false }) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(Color.White).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("🎮 More games", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2B2140), textAlign = TextAlign.Center)
            Text("Advert · our other games, free on Google Play", fontSize = 13.sp, color = Color(0xFF8A82A0), textAlign = TextAlign.Center)
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()).padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Promo.items(activity).forEach { g -> PromoItemRow(g) { open(g) } }
            }
            Text("Close", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8A82A0), modifier = Modifier.clickable { Promo.showList = false }.padding(6.dp))
        }
    }

    Promo.leave?.let { finish ->
        val g = remember { Promo.items(activity).randomOrNull() }
        AlertDialog(
            onDismissRequest = { Promo.leave = null },
            title = { Text("Leave the game?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (g != null) {
                        Text("Advert · another game from us, free on Google Play", fontSize = 12.sp, color = Color(0xFF6B6B6B))
                        PromoItemRow(g) { open(g) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { Promo.leave = null; finish() }) { Text("Exit") } },
            dismissButton = { TextButton(onClick = { Promo.leave = null }) { Text("Stay") } },
        )
    }

    daily?.let { g ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { daily = null }) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(Color.White).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("🎁 Try another game!", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2B2140), textAlign = TextAlign.Center)
                Text("Free, from the makers of this game", fontSize = 13.sp, color = Color(0xFF8A82A0))
                PromoSpotlight(g) { daily = null; open(g) }
                Box(
                    Modifier.fillMaxWidth().height(58.dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(lerp(Color(g.color), Color.White, 0.15f), lerp(Color(g.color), Color.Black, 0.15f))))
                        .clickable { daily = null; open(g) },
                    contentAlignment = Alignment.Center,
                ) { Text("▶  Play free", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Color.White) }
                Text("Not now", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8A82A0), modifier = Modifier.clickable { daily = null }.padding(6.dp))
            }
        }
    }

    gateFor?.let { pkg -> ParentGate(onPass = { gateFor = null; Promo.showList = false; Promo.store(activity, pkg) }, onCancel = { gateFor = null }) }
}

/** One game as a small spotlight card: its colours, its icon bobbing in a white tile, name, line and "FREE". */
@Composable
private fun PromoItemRow(g: PromoFeed.Item, onClick: () -> Unit) {
    val c = Color(g.color)
    val t = rememberInfiniteTransition(label = "card")
    val bob by t.animateFloat(-3f, 3f, infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val twinkle by t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "twinkle")
    Box(
        Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(lerp(c, Color.White, 0.4f), c, lerp(c, Color.Black, 0.25f))))
            .clickable(onClick = onClick).padding(12.dp),
    ) {
        Text("✨", fontSize = 14.sp, modifier = Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = twinkle })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(62.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                Box(
                    Modifier.size(50.dp).graphicsLayer { translationY = bob * density }
                        .shadow(6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) { Text(g.emoji, fontSize = 30.sp) }
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(g.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1,
                    style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(0f, 2f), 4f)))
                Text(g.line, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.92f), maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "AD", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3C3C3C),
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFFFD54F)).padding(horizontal = 5.dp),
                )
                Text(
                    "FREE ▶", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = lerp(c, Color.Black, 0.35f),
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/** Families policy: anything that leaves the game first asks a sum a young child cannot do. */
@Composable
private fun ParentGate(onPass: () -> Unit, onCancel: () -> Unit) {
    val a = remember { Random.nextInt(3, 10) }
    val b = remember { Random.nextInt(12, 20) }
    var typed by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Ask a grown-up") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("For parents: what is $a × $b?")
                OutlinedTextField(
                    value = typed, onValueChange = { typed = it.filter(Char::isDigit).take(3); wrong = false },
                    singleLine = true, isError = wrong, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = { TextButton(onClick = { if (typed == (a * b).toString()) onPass() else { wrong = true; typed = "" } }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}

/** The game's own colours, its icon bobbing on a glowing halo, sparkles, name and line. */
@Composable
private fun PromoSpotlight(g: PromoFeed.Item, onClick: () -> Unit) {
    val c = Color(g.color)
    val t = rememberInfiniteTransition(label = "spotlight")
    val bob by t.animateFloat(-7f, 7f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val tilt by t.animateFloat(-7f, 7f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "tilt")
    val glow by t.animateFloat(0.86f, 1.08f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "glow")
    val twinkle by t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "twinkle")
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(lerp(c, Color.White, 0.45f), c, lerp(c, Color.Black, 0.3f))))
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 18.dp),
    ) {
        Text("✨", fontSize = 22.sp, modifier = Modifier.align(Alignment.TopStart).graphicsLayer { alpha = twinkle })
        Text("⭐", fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp, bottom = 40.dp).graphicsLayer { alpha = twinkle })
        Text("✨", fontSize = 18.sp, modifier = Modifier.align(Alignment.BottomEnd).graphicsLayer { alpha = 1.25f - twinkle })
        Text(
            "AD", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3C3C3C),
            modifier = Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(4.dp)).background(Color(0xFFFFD54F)).padding(horizontal = 6.dp, vertical = 1.dp),
        )
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(112.dp).graphicsLayer { scaleX = glow; scaleY = glow }.clip(CircleShape).background(Color.White.copy(alpha = 0.28f)))
                Box(
                    Modifier.size(90.dp).graphicsLayer { translationY = bob * density; rotationZ = tilt }
                        .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) { Text(g.emoji, fontSize = 54.sp) }
            }
            Text(g.name, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(0f, 3f), 6f)))
            Text(g.line, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.92f), textAlign = TextAlign.Center)
            Text(
                "FREE on Google Play", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = lerp(c, Color.Black, 0.35f),
                modifier = Modifier.padding(top = 8.dp).clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}
