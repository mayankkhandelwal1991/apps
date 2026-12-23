package com.mayank.appkit

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import kotlin.concurrent.thread

/** One of our games or apps to promote. */
data class PromoGame(val pkg: String, val name: String, val nameHi: String, val emoji: String, val line: String, val lineHi: String, val color: Long)

/**
 * Which of our apps and games this app promotes, and where: set in the Kids Quiz admin console (Promotions),
 * downloaded at start (see [PromoFeed]); no release needed to change it.
 */
internal object Promo {
    /** Live on Google Play on 23 Dec 2026: used until the admin list has been downloaded once. */
    val builtIn = listOf(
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
        PromoFeed.Item("com.mayank.billbuddy", "BillBuddy", "बिलबडी", "🧾", "Bill & EMI reminders", "बिल और EMI रिमाइंडर", 0xFF1E88E5, kids = false),
        PromoFeed.Item("com.mayank.docsafe", "DocSafe", "डॉकसेफ़", "📄", "Document expiry reminders", "दस्तावेज़ एक्सपायरी रिमाइंडर", 0xFF5D4037, kids = false),
        PromoFeed.Item("com.mayank.doodhhisaab", "DoodhHisaab", "दूध हिसाब", "🥛", "Milk & maid monthly bill", "दूध और बाई का हिसाब", 0xFF0288D1, kids = false),
        PromoFeed.Item("com.mayank.gaadicare", "GaadiCare", "गाड़ीकेयर", "🚗", "Car & bike reminders", "कार और बाइक रिमाइंडर", 0xFFF4511E, kids = false),
        PromoFeed.Item("com.mayank.gymdesk", "GymDesk", "जिमडेस्क", "🏋️", "Gym members & fees", "जिम मेंबर और फ़ीस", 0xFFD81B60, kids = false),
        PromoFeed.Item("com.mayank.kiraayabook", "KiraayaBook", "किराया बुक", "🏠", "Rent tracker for landlords", "मकान-मालिकों का किराया हिसाब", 0xFF6D4C41, kids = false),
        PromoFeed.Item("com.mayank.medremind", "MedRemind", "मेडरिमाइंड", "💊", "Medicine reminders", "दवा रिमाइंडर", 0xFF00897B, kids = false),
        PromoFeed.Item("com.mayank.padhaiplan", "PadhaiPlan", "पढ़ाई प्लान", "📚", "Study planner & timer", "स्टडी प्लानर और टाइमर", 0xFF3949AB, kids = false),
        PromoFeed.Item("com.mayank.paisatrack", "PaisaTrack", "पैसाट्रैक", "💰", "Expenses & family budget", "ख़र्च और पारिवारिक बजट", 0xFF2E7D32, kids = false),
        PromoFeed.Item("com.mayank.petcare", "PetCare", "पेटकेयर", "🐾", "Pet vaccine reminders", "पालतू टीका रिमाइंडर", 0xFF8E24AA, kids = false),
        PromoFeed.Item("com.mayank.salonbook", "SalonBook", "सैलून बुक", "💇", "Salon bookings & billing", "सैलून बुकिंग और बिल", 0xFFC2185B, kids = false),
        PromoFeed.Item("com.mayank.shaadiplanner", "ShaadiPlanner", "शादी प्लानर", "💍", "Wedding guests & budget", "शादी के मेहमान और बजट", 0xFFAD1457, kids = false),
        PromoFeed.Item("com.mayank.staffbook", "StaffBook", "स्टाफ़बुक", "👷", "Staff attendance & salary", "स्टाफ़ हाज़िरी और तनख़्वाह", 0xFF455A64, kids = false),
        PromoFeed.Item("com.mayank.tiffinbook", "TiffinBook", "टिफ़िन बुक", "🍱", "Tiffin & mess billing", "टिफ़िन और मेस का बिल", 0xFFEF6C00, kids = false),
        PromoFeed.Item("com.mayank.tuitionfees", "TuitionFees", "ट्यूशन फ़ीस", "🎓", "Tuition fees & batches", "ट्यूशन फ़ीस और बैच", 0xFF5E35B1, kids = false),
        PromoFeed.Item("com.mayank.udhaaros", "UdhaarOS", "उधारOS", "📒", "Shop udhaar ledger", "दुकान का उधार खाता", 0xFF00796B, kids = false),
    )

    /** The promotions for this app; null = switched off in the admin console. */
    var feed by mutableStateOf<PromoFeed.Feed?>(PromoFeed.parse(null, "", kidsHost = false, builtIn = builtIn))
        private set
    private var started = false

    /** Shows the last downloaded list at once, then fetches a fresh one in the background. */
    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        val host = app.packageName
        feed = PromoFeed.cached(app, host, kidsHost = false, builtIn = builtIn)
        thread(name = "appkit-promo") {
            val f = PromoFeed.load(app, host, kidsHost = false, builtIn = builtIn)
            android.os.Handler(android.os.Looper.getMainLooper()).post { feed = f }
        }
    }

    fun games(context: Context): List<PromoGame> =
        (feed?.items ?: emptyList()).filter { it.pkg != context.packageName.removeSuffix(".debug") }
            .map { PromoGame(it.pkg, it.name, it.nameHi, it.emoji, it.line, it.lineHi, it.color) }

    val places: PromoFeed.Places? get() = feed?.places

    fun open(context: Context, pkg: String) {
        AdManager.skipNextAppOpen()
        val market = Intent(Intent.ACTION_VIEW, "market://details?id=$pkg".toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (_: ActivityNotFoundException) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$pkg".toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}

@Composable
private fun gameName(g: PromoGame) = tr(g.name, g.nameHi)

@Composable
private fun gameLine(g: PromoGame) = tr(g.line, g.lineHi)

/** A 🎮 button for top bars: opens the list of our apps and games (hidden when the admin switched it off). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitGamesButton(tint: Color = Color.Unspecified) {
    var open by remember { mutableStateOf(false) }
    val ctx0 = LocalContext.current
    if (Promo.places?.button != true || Promo.games(ctx0).isEmpty()) return
    IconButton(onClick = { open = true }, modifier = Modifier.testTag("kit_games")) {
        Text("🎮", fontSize = 22.sp, color = tint)
    }
    if (open) {
        val ctx = LocalContext.current
        ModalBottomSheet(onDismissRequest = { open = false }) {
            Text(
                tr("More apps and games, free on Google Play", "और ऐप और गेम, Google Play पर मुफ़्त"),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            Text(
                tr("From Mayank Logic. Tap one to open it on Google Play.", "Mayank Logic से। Google Play पर खोलने के लिए टैप करें।"),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.navigationBarsPadding(),
            ) {
                items(Promo.games(ctx), key = { it.pkg }) { g -> GameRow(g) { Promo.open(ctx, g.pkg) } }
            }
        }
    }
}

@Composable
private fun GameRow(g: PromoGame, onClick: () -> Unit) {
    val c = Color(g.color)
    Row(
        Modifier.fillMaxWidth()
            .background(c.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(52.dp).background(Brush.linearGradient(listOf(c, c.copy(alpha = 0.7f))), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Text(g.emoji, fontSize = 28.sp)
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(gameName(g), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(gameLine(g), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 14.dp)) { Text(tr("Get", "पाएँ")) }
    }
}

/** A row of game cards, for Settings or a home screen. */
@Composable
fun KitGamesRow(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val games = Promo.games(ctx)
    if (games.isEmpty() || Promo.places?.button != true) return
    Column(modifier.fillMaxWidth().testTag("kit_games_row"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr("🎮  More apps and games", "🎮  और ऐप और गेम"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(games, key = { it.pkg }) { g ->
                val c = Color(g.color)
                Column(
                    Modifier.width(108.dp)
                        .background(Brush.verticalGradient(listOf(c, c.copy(alpha = 0.75f))), RoundedCornerShape(18.dp))
                        .clickable { Promo.open(ctx, g.pkg) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(g.emoji, fontSize = 34.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(gameName(g), color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(tr("Free", "मुफ़्त"), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** One promotion as a small card: icon, name, line and a "Get" button. Used in the ad space, on exit and after a while. */
@Composable
internal fun PromoCard(g: PromoGame, modifier: Modifier = Modifier, onClose: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    val c = Color(g.color)
    Row(
        modifier.fillMaxWidth()
            .background(c.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .clickable { Promo.open(ctx, g.pkg) }
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("kit_promo_card"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).background(c, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Text(g.emoji, fontSize = 22.sp) }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(gameName(g), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(gameLine(g), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(onClick = { Promo.open(ctx, g.pkg) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text(tr("Get", "पाएँ")) }
        if (onClose != null) {
            IconButton(onClick = onClose, modifier = Modifier.size(36.dp).testTag("kit_promo_close")) { Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** A promotion picked for this moment (changes each time, so all promoted apps get a turn). */
@Composable
internal fun rememberPromo(salt: Any? = null): PromoGame? {
    val ctx = LocalContext.current
    val list = Promo.games(ctx)
    return remember(list, salt) { list.randomOrNull() }
}

/** In the ad space when no ad could be loaded: one of our apps (if the admin allows it). */
@Composable
internal fun PromoFill(modifier: Modifier = Modifier) {
    if (Promo.places?.fill != true) return
    val g = rememberPromo() ?: return
    PromoCard(g, modifier.padding(horizontal = 8.dp, vertical = 6.dp))
}

/** Back on the first screen asks "Leave?" with one of our apps, instead of closing at once (placed by [KitHost]). */
@Composable
internal fun PromoExitHandler(activity: android.app.Activity) {
    val places = Promo.places ?: return
    val list = Promo.games(LocalContext.current)
    var asking by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = places.exit && list.isNotEmpty()) { asking = true }
    if (asking && list.isNotEmpty()) {
        val g = remember { list.random() }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(tr("Leave the app?", "ऐप बंद करें?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("Before you go, try this free app from us:", "जाने से पहले, हमारा यह मुफ़्त ऐप देखें:"), style = MaterialTheme.typography.bodyMedium)
                    PromoCard(g)
                }
            },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { asking = false; activity.finish() }, modifier = Modifier.testTag("kit_exit_yes")) { Text(tr("Exit", "बंद करें")) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { asking = false }) { Text(tr("Stay", "रुकें")) } },
        )
    }
}

/** Once per day, after the admin's number of minutes in the app, a small card at the bottom for 20 s (placed by [KitHost]). */
@Composable
internal fun PromoTimerCard() {
    val places = Promo.places ?: return
    if (!places.timer) return
    val ctx = LocalContext.current
    var card by remember { mutableStateOf<PromoGame?>(null) }
    androidx.compose.runtime.LaunchedEffect(places.timerMin) {
        val prefs = ctx.getSharedPreferences("promo_feed", Context.MODE_PRIVATE)
        val today = java.time.LocalDate.now().toString()
        if (prefs.getString("timer_day", "") == today) return@LaunchedEffect
        kotlinx.coroutines.delay(places.timerMin * 60_000L)
        val g = Promo.games(ctx).randomOrNull() ?: return@LaunchedEffect
        prefs.edit().putString("timer_day", today).apply()
        card = g
        kotlinx.coroutines.delay(20_000)
        card = null
    }
    card?.let { g ->
        Box(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 90.dp), contentAlignment = Alignment.BottomCenter) {
            androidx.compose.material3.Surface(shape = RoundedCornerShape(16.dp), tonalElevation = 6.dp, shadowElevation = 8.dp) {
                Column(Modifier.padding(8.dp)) {
                    Text(tr("You may also like", "आपको यह भी पसंद आ सकता है"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp, bottom = 4.dp))
                    PromoCard(g) { card = null }
                }
            }
        }
    }
}
