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
import org.json.JSONObject

/** One of our games (or apps) to promote. */
data class PromoGame(val pkg: String, val name: String, val nameHi: String, val emoji: String, val line: String, val lineHi: String, val color: Long)

internal object Promo {
    /** Live on Google Play on 22 Dec 2026. ads.json ("games") replaces this list when it is downloaded. */
    val builtIn = listOf(
        PromoGame("com.mk.kidsquiz", "Kids Quiz", "किड्स क्विज़", "🧠", "LKG to Class 5 quizzes", "LKG से कक्षा 5 तक क्विज़", 0xFF5E35B1),
        PromoGame("com.mk.fourpiconeword", "4 Pics 1 Word", "4 चित्र 1 शब्द", "🖼️", "Guess the word", "शब्द पहचानें", 0xFF00897B),
        PromoGame("com.mk.piano", "Piano", "पियानो", "🎹", "Play real songs", "गाने बजाएँ", 0xFF3949AB),
        PromoGame("com.mk.balloonCrush", "Balloon Pop", "बलून पॉप", "🎈", "Pop the balloons", "गुब्बारे फोड़ें", 0xFFE53935),
        PromoGame("com.mayank.colorsortkids", "Color Sort Kids", "कलर सॉर्ट", "🎨", "Sort the colourful balls", "रंगीन गेंदें छाँटें", 0xFF7C4DFF),
        PromoGame("com.mayank.abctracing", "ABC Tracing", "ABC ट्रेसिंग", "🔤", "Learn to write letters", "अक्षर लिखना सीखें", 0xFF26A69A),
        PromoGame("com.mayank.babypianomusic", "Baby Piano Music", "बेबी पियानो", "🎵", "Songs and sounds", "गाने और आवाज़ें", 0xFFAB47BC),
        PromoGame("com.mayank.jigsawpuzzlekids", "Jigsaw Puzzle Kids", "जिगसॉ पज़ल", "🧩", "Put the picture together", "चित्र जोड़ें", 0xFF5C6BC0),
        PromoGame("com.mayank.fruitmatchmania", "Fruit Match Mania", "फ्रूट मैच", "🍓", "Match three fruits", "तीन फल मिलाएँ", 0xFFEF5350),
        PromoGame("com.mayank.animalrescuepuzzle", "Animal Rescue", "एनिमल रेस्क्यू", "🐰", "Lead animals to safety", "जानवरों को बचाएँ", 0xFF66BB6A),
        PromoGame("com.mayank.happypetworld", "Happy Pet World", "हैप्पी पेट", "🐶", "Feed, wash and play", "खिलाएँ, नहलाएँ, खेलें", 0xFFFF8A65),
        PromoGame("com.mayank.magicdrawingkids", "Magic Drawing", "मैजिक ड्रॉइंग", "✏️", "Colour and draw", "रंग भरें, चित्र बनाएँ", 0xFFEC407A),
        PromoGame("com.mayank.sweetcandysort", "Sweet Candy Sort", "कैंडी सॉर्ट", "🍬", "Candy jar puzzles", "कैंडी पज़ल", 0xFFFF7043),
        PromoGame("com.mayank.tinychefworld", "Tiny Chef World", "टाइनी शेफ़", "🍕", "Cook pizzas and cakes", "पिज़्ज़ा और केक बनाएँ", 0xFFFFA726),
        PromoGame("com.mayank.dottodotpictures", "Dot to Dot", "डॉट टू डॉट", "🔵", "Join the dots", "बिंदु जोड़ें", 0xFF8D6E63),
        PromoGame("com.mayank.hiddenobjectsfun", "Hidden Objects", "छिपी चीज़ें", "🔎", "Find the hidden things", "छिपी चीज़ें खोजें", 0xFF78909C),
    )

    fun games(context: Context): List<PromoGame> {
        val arr = AdManager.file?.optJSONArray("games") ?: return builtIn.withoutSelf(context)
        val list = (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let(::parse) }
        return (list.ifEmpty { builtIn }).withoutSelf(context)
    }

    private fun List<PromoGame>.withoutSelf(context: Context) = filter { it.pkg != context.packageName.removeSuffix(".debug") }

    private fun parse(o: JSONObject): PromoGame? {
        val pkg = o.optString("package").trim()
        if (pkg.isEmpty() || !o.optBoolean("live", true)) return null
        val name = o.optString("name").ifBlank { return null }
        return PromoGame(
            pkg, name, o.optString("nameHi").ifBlank { name }, o.optString("emoji").ifBlank { "🎮" },
            o.optString("line"), o.optString("lineHi").ifBlank { o.optString("line") },
            runCatching { java.lang.Long.parseLong(o.optString("color").removePrefix("#").let { if (it.length == 6) "FF$it" else it }, 16) }
                .getOrDefault(0xFF546E7A),
        )
    }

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

/** A 🎮 button for top bars: opens the list of our games. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitGamesButton(tint: Color = Color.Unspecified) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }, modifier = Modifier.testTag("kit_games")) {
        Text("🎮", fontSize = 22.sp, color = tint)
    }
    if (open) {
        val ctx = LocalContext.current
        ModalBottomSheet(onDismissRequest = { open = false }) {
            Text(
                tr("Our games: free on Google Play", "हमारे गेम: Google Play पर मुफ़्त"),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            Text(
                tr("Fun for the whole family. Tap one to open it on Google Play.", "पूरे परिवार के लिए। Google Play पर खोलने के लिए टैप करें।"),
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
        OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 14.dp)) { Text(tr("Play", "खेलें")) }
    }
}

/** A row of game cards, for Settings or a home screen. */
@Composable
fun KitGamesRow(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val games = Promo.games(ctx)
    if (games.isEmpty()) return
    Column(modifier.fillMaxWidth().testTag("kit_games_row"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr("🎮  Our games", "🎮  हमारे गेम"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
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
                    Text(tr("Play free", "मुफ़्त खेलें"), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
