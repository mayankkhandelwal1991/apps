package com.mayank.gamekit

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Everything the shell needs to know about one game. */
data class GameInfo(
    val name: String,
    val logo: String,                   // emoji shown as the logo on splash and menu
    val tagline: String,
    val palette: Palette,
    val shareText: String,
    val privacyUrl: String,
    val help: List<Pair<String, String>>, // emoji to line
    val sounds: Map<String, Int>,       // name to R.raw id; the kit plays "tap" and "click"
    val music: Int?,
    val ads: Ads.AdIds,
    val versionName: String,
    val dailyLabel: String? = null,      // e.g. "Daily challenge"; null = no daily button
    val logoArt: (@Composable (Modifier) -> Unit)? = null, // drawn logo; emoji fonts on old phones load late
)

class Kit(val activity: Activity, val info: GameInfo, val prefs: Prefs, val sound: Sound, val ads: Ads) {
    val p get() = info.palette
    val look = Looks.of(activity.packageName)
    /** Text of the ribbon that flies by when a level starts; null = none. */
    val intro = mutableStateOf<String?>(null)
    init { ads.onNext = { intro.value = "Next level!" } }
    /** Runs [action] only after the parental gate (set by the shell). */
    var gated: (action: () -> Unit) -> Unit = { it() }
}

val LocalKit = staticCompositionLocalOf<Kit> { error("no kit") }

/** Base activity of every game: wires prefs, sound, ads and the menu shell around the game's own [Play]. */
abstract class GameActivity : ComponentActivity() {
    abstract fun info(): GameInfo

    /** The game itself: level select + gameplay. [daily] = started from the daily-challenge button. Call [exit] to return to the menu. */
    @Composable abstract fun Play(daily: Boolean, exit: () -> Unit)

    /** Extra rows for the Settings panel (optional). */
    @Composable open fun ExtraSettings() {}

    lateinit var kit: Kit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val info = info()
        val prefs = Prefs(this)
        kit = Kit(this, info, prefs, Sound(this, prefs, info.sounds, info.music), Ads(info.ads))
        setContent { CompositionLocalProvider(LocalKit provides kit) { Shell(this) } }
        kit.ads.start(this)
    }

    override fun onResume() { super.onResume(); kit.sound.onResume() }
    override fun onPause() { kit.sound.onPause(); super.onPause() }
    override fun onDestroy() { kit.sound.release(); super.onDestroy() }
}

private enum class Screen { SPLASH, MENU, PLAY, DAILY }

@Composable
private fun Shell(game: GameActivity) {
    val kit = LocalKit.current
    val p = kit.p
    var screen by remember { mutableStateOf(Screen.SPLASH) }
    var panel by remember { mutableStateOf<String?>(null) }   // settings / help / more / exit
    var gateAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    kit.gated = { gateAction = it }
    // Promotions (admin console): our other children's apps; every tap goes through the parental gate.
    var promoDue by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        Promo.start(kit.activity)
        val pl = Promo.places ?: return@LaunchedEffect
        if (!pl.timer) return@LaunchedEffect
        val prefs = kit.activity.getSharedPreferences("promo_feed", android.content.Context.MODE_PRIVATE)
        val today = java.time.LocalDate.now().toString()
        if (prefs.getString("timer_day", "") == today) return@LaunchedEffect
        kotlinx.coroutines.delay((Promo.places?.timerMin ?: pl.timerMin) * 60_000L)
        if (Promo.places?.timer == true && Promo.items(kit.activity).isNotEmpty()) { prefs.edit().putString("timer_day", today).apply(); promoDue = true }
    }
    // Shown at a natural break only: back on the home screen with nothing else open.
    LaunchedEffect(promoDue, screen, panel) { if (promoDue && screen == Screen.MENU && panel == null) { promoDue = false; panel = "promo" } }

    Column(Modifier.fillMaxSize().background(p.skyBottom.darker(.35f))) {
        // While the banner strip is there it takes the navigation-bar space, so the screens above must not add it again.
        val strip = screen != Screen.SPLASH && kit.ads.bannerUnit != null
        Box(Modifier.weight(1f).let { if (strip) it.consumeWindowInsets(WindowInsets.navigationBars) else it }) {
            AnimatedContent(screen, transitionSpec = {
                (fadeIn(tween(350)) + scaleIn(tween(350), initialScale = .86f)) togetherWith (fadeOut(tween(250)) + scaleOut(tween(250), targetScale = 1.12f))
            }, label = "screen") { s ->
                when (s) {
                    Screen.SPLASH -> Splash { screen = Screen.MENU; if (!kit.prefs.helpSeen.value) panel = "help" }
                    Screen.MENU -> HomeScreen(
                        onPlay = { kit.sound.play("click"); screen = Screen.PLAY },
                        onDaily = { kit.sound.play("click"); screen = Screen.DAILY },
                        onPanel = { kit.sound.play("click"); panel = it },
                        onRate = { kit.gated { Store.open(kit.activity, kit.activity.packageName.removeSuffix(".debug")) } },
                        onShare = { kit.gated { Store.share(kit.activity, "Share ${kit.info.name}", kit.info.shareText) } },
                        onKidsQuiz = { kit.gated { Store.open(kit.activity, Store.KIDS_QUIZ) } },
                    )
                    Screen.PLAY, Screen.DAILY -> game.Play(daily = s == Screen.DAILY) { screen = Screen.MENU }
                }
            }
            kit.intro.value?.let { text -> LevelIntro(text) { kit.intro.value = null } }
        }
        if (strip) kit.ads.BannerStrip {
            val g = remember { Promo.items(kit.activity).randomOrNull() }
            if (Promo.places?.fill == true && g != null) Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) { PromoRow(g) { gateAction = { Store.open(kit.activity, g.pkg) } } }
        }
    }
    if (screen == Screen.MENU) BackHandler { panel = "exit" }

    when (panel) {
        "settings" -> PopupPanel({ panel = null }) {
            Title("Settings")
            ToggleRow("🔊", "Sounds", kit.prefs.sound.value, p.primary, "set_sound") { kit.prefs.setSound(it) }
            ToggleRow("🎵", "Music", kit.prefs.music.value, p.primary, "set_music") { kit.prefs.setMusic(it); kit.sound.updateMusic() }
            ToggleRow("📳", "Vibration", kit.prefs.vibrate.value, p.primary, "set_vibrate") { kit.prefs.setVibrate(it) }
            game.ExtraSettings()
            Text(
                "Privacy policy", style = Kid.copy(fontSize = 15.sp, color = p.primary.darker(0.1f)),
                modifier = Modifier.clickable {
                    gateAction = { runCatching { kit.activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(kit.info.privacyUrl))) } }
                }.padding(4.dp),
            )
            Text("Version ${kit.info.versionName} · No sign-up, progress stays on this phone", style = Kid.copy(fontSize = 12.sp, color = Color(0xFF8A82A0), textAlign = TextAlign.Center))
            BigButton("OK", p.primary, Modifier.fillMaxWidth(), height = 54.dp, fontSize = 20) { panel = null }
        }
        "help" -> PopupPanel({ panel = null; kit.prefs.setHelpSeen() }) {
            Title("How to play")
            kit.info.help.forEach { (e, line) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(e, fontSize = 30.sp)
                    Text(line, style = Kid.copy(fontSize = 17.sp), modifier = Modifier.padding(start = 12.dp))
                }
            }
            BigButton("Let's play!", p.secondary, Modifier.fillMaxWidth(), height = 56.dp, fontSize = 21, tag = "help_ok") { panel = null; kit.prefs.setHelpSeen() }
        }
        "more" -> PopupPanel({ panel = null }) {
            Title("🎮 More games", size = 26)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AdTag(text = "ADVERT")
                Text("Our other games on Google Play", style = Kid.copy(fontSize = 13.sp, color = Color(0xFF5F5F5F)), modifier = Modifier.padding(start = 8.dp))
            }
            MoreGamesList(kit.activity.packageName) { g -> gateAction = { Store.open(kit.activity, g.pkg) } }
            BigButton("Close", p.primary, Modifier.fillMaxWidth(), height = 54.dp, fontSize = 20) { panel = null }
        }
        "promo" -> PopupPanel({ panel = null }) {
            Title("🎁 Try another game!", size = 26)
            Text("Free, from the makers of ${kit.info.name}", style = Kid.copy(fontSize = 14.sp, color = Color(0xFF8A82A0), textAlign = TextAlign.Center))
            val g = remember { Promo.items(kit.activity).randomOrNull() }
            if (g != null) {
                val open = { gateAction = { Store.open(kit.activity, g.pkg) } }
                PromoSpotlight(g) { open() }
                BigButton("Play free", Color(g.color).darker(0.1f), Modifier.fillMaxWidth(), emoji = "▶️", height = 60.dp, fontSize = 22, tag = "promo_get") { open() }
            }
            Text("Not now", style = Kid.copy(fontSize = 16.sp, color = Color(0xFF8A82A0)), modifier = Modifier.clickable { panel = null }.padding(6.dp).testTag("promo_close"))
        }
        "exit" -> PopupPanel({ panel = null }) {
            Text("👋", fontSize = 56.sp)
            Title("Leave the game?", size = 24)
            if (Promo.places?.exit == true) {
                val g = remember { Promo.items(kit.activity).randomOrNull() }
                if (g != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AdTag(text = "ADVERT")
                        Text("Another game from us", style = Kid.copy(fontSize = 13.sp, color = Color(0xFF5F5F5F)), modifier = Modifier.padding(start = 8.dp))
                    }
                    PromoCard(g) { gateAction = { Store.open(kit.activity, g.pkg) } }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton("Stay", p.secondary, Modifier.weight(1f), height = 54.dp, fontSize = 20, tag = "exit_stay") { panel = null }
                BigButton("Exit", Color(0xFFFF6B6B), Modifier.weight(1f), height = 54.dp, fontSize = 20, tag = "exit_yes") { kit.activity.finish() }
            }
        }
    }
    gateAction?.let { action -> ParentalGate(p, onPass = { gateAction = null; action() }, onCancel = { gateAction = null }) }
}

@Composable
private fun Splash(done: () -> Unit) {
    val kit = LocalKit.current
    val s = remember { Animatable(0.2f) }
    LaunchedEffect(Unit) { s.animateTo(1f, spring(0.45f, 300f)); kotlinx.coroutines.delay(900); done() }
    GameBackground(kit.p, vivid = true) {
        Column(Modifier.align(Alignment.Center).scale(s.value), horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(170)
            Spacer(Modifier.height(20.dp))
            WaveTitle(kit.info.name)
        }
    }
}
