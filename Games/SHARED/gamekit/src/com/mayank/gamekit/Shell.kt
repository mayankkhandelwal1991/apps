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
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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

    AnimatedContent(screen, transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) }, label = "screen") { s ->
        when (s) {
            Screen.SPLASH -> Splash { screen = Screen.MENU; if (!kit.prefs.helpSeen.value) panel = "help" }
            Screen.MENU -> Menu(
                onPlay = { kit.sound.play("click"); screen = Screen.PLAY },
                onDaily = { kit.sound.play("click"); screen = Screen.DAILY },
                onPanel = { kit.sound.play("click"); panel = it },
            )
            Screen.PLAY, Screen.DAILY -> game.Play(daily = s == Screen.DAILY) { screen = Screen.MENU }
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
            Title("More games")
            Row(verticalAlignment = Alignment.CenterVertically) {
                AdTag(text = "ADVERT")
                Text("Our other games on Google Play", style = Kid.copy(fontSize = 13.sp, color = Color(0xFF5F5F5F)), modifier = Modifier.padding(start = 8.dp))
            }
            MoreGamesList(kit.activity.packageName) { g -> gateAction = { Store.open(kit.activity, g.pkg) } }
            BigButton("Close", p.primary, Modifier.fillMaxWidth(), height = 54.dp, fontSize = 20) { panel = null }
        }
        "exit" -> PopupPanel({ panel = null }) {
            Text("👋", fontSize = 56.sp)
            Title("Leave the game?", size = 24)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton("Stay", p.secondary, Modifier.weight(1f), height = 54.dp, fontSize = 20, tag = "exit_stay") { panel = null }
                BigButton("Exit", Color(0xFFFF6B6B), Modifier.weight(1f), height = 54.dp, fontSize = 20, tag = "exit_yes") { kit.activity.finish() }
            }
        }
    }
    gateAction?.let { action -> ParentalGate(p, onPass = { gateAction = null; action() }, onCancel = { gateAction = null }) }
}

@Composable
private fun Logo(size: Int) {
    val kit = LocalKit.current
    val t = rememberInfiniteTransition(label = "logo")
    val wob by t.animateFloat(-6f, 6f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "wob")
    Box(
        Modifier.size(size.dp).rotate(wob).shadow(18.dp, CircleShape).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color.White, kit.p.accent.lighter(0.5f)))),
        contentAlignment = Alignment.Center,
    ) { kit.info.logoArt?.invoke(Modifier.fillMaxSize().padding((size * 0.2f).dp)) ?: Text(kit.info.logo, fontSize = (size * 0.5f).sp) }
}

@Composable
private fun Splash(done: () -> Unit) {
    val kit = LocalKit.current
    val s = remember { Animatable(0.2f) }
    LaunchedEffect(Unit) { s.animateTo(1f, spring(0.45f, 300f)); kotlinx.coroutines.delay(900); done() }
    GameBackground(kit.p) {
        Column(Modifier.align(Alignment.Center).scale(s.value), horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(170)
            Spacer(Modifier.height(20.dp))
            Title(kit.info.name, Color.White, 36)
        }
    }
}

@Composable
private fun Menu(onPlay: () -> Unit, onDaily: () -> Unit, onPanel: (String) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    GameBackground(p) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(28.dp))
            Logo(140)
            Spacer(Modifier.height(16.dp))
            Title(kit.info.name, Color.White, 38)
            Text(kit.info.tagline, style = Kid.copy(color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp, textAlign = TextAlign.Center), modifier = Modifier.padding(horizontal = 24.dp))
            Spacer(Modifier.height(28.dp))
            Column(Modifier.widthIn(max = 360.dp).padding(horizontal = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BigButton("PLAY", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 76.dp, fontSize = 30, tag = "menu_play", onClick = onPlay)
                kit.info.dailyLabel?.let { BigButton(it, p.accent.darker(0.1f), Modifier.fillMaxWidth(), emoji = "📅", fontSize = 21, tag = "menu_daily", onClick = onDaily) }
            }
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val b = 54.dp
                RoundButton("⚙️", p.primary, size = b, label = "Settings", tag = "menu_settings") { onPanel("settings") }
                RoundButton("❓", p.primary, size = b, label = "Help", tag = "menu_help") { onPanel("help") }
                RoundButton("🎮", p.primary, size = b, label = "More games", tag = "menu_more") { onPanel("more") }
                RoundButton("⭐", p.accent.darker(0.15f), size = b, label = "Rate us", tag = "menu_rate") { kit.gated { Store.open(kit.activity, kit.activity.packageName.removeSuffix(".debug")) } }
                RoundButton("📤", p.accent.darker(0.15f), size = b, label = "Share", tag = "menu_share") { kit.gated { Store.share(kit.activity, "Share ${kit.info.name}", kit.info.shareText) } }
            }
            Spacer(Modifier.height(16.dp))
        }
        }
    }
}
