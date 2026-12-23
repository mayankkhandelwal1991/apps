package com.mayank.gamekit

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.concurrent.thread

/**
 * Which of our children's apps this game promotes, and where: set in the Kids Quiz admin console (Promotions),
 * downloaded at start (see [PromoFeed]). Only children's apps are ever listed, and every tap goes through
 * the parental gate (Families policy). No release needed to change the list.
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
    )

    /** Null = promotions switched off in the admin console. */
    var feed by mutableStateOf<PromoFeed.Feed?>(PromoFeed.parse(null, "", kidsHost = true, builtIn = builtIn))
        private set
    private var started = false

    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        feed = PromoFeed.cached(app, app.packageName, kidsHost = true, builtIn = builtIn)
        thread(name = "gamekit-promo") {
            val f = PromoFeed.load(app, app.packageName, kidsHost = true, builtIn = builtIn)
            Handler(Looper.getMainLooper()).post { feed = f }
        }
    }

    fun items(context: Context): List<PromoFeed.Item> =
        (feed?.items ?: emptyList()).filter { it.pkg != context.packageName.removeSuffix(".debug") }

    val places: PromoFeed.Places? get() = feed?.places
}
