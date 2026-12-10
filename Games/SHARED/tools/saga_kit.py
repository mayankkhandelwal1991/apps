#!/usr/bin/env python3
"""saga_kit.py [NN ...]: MainActivity, sounds, icons, Play art and store kit for the big-content games (51+)."""
import json, os, pathlib, subprocess, sys
G = pathlib.Path(__file__).resolve().parents[2]
sys.path[:0] = [str(G / "SHARED/tools"), str(G.parent / "tools")]
from PIL import Image, ImageDraw
from brand_art import build
from store_kit import write
import make_sounds
COMMON = """
★ Safe and simple
• No sign-up, no login, no in-app purchases
• Coins are earned by playing and never cost money
• Works offline
• Child-safe ads, never during a level
"""
def icon51(d):
    for pts, c in (([(90, 400), (90, 130), (300, 130)], (229, 57, 53)), ([(420, 110), (420, 400), (210, 400), (210, 250)], (30, 136, 229))):
        d.line(pts, fill=c, width=84, joint="curve")
        for p in pts: d.ellipse([p[0] - 42, p[1] - 42, p[0] + 42, p[1] + 42], fill=c)
        x, y = pts[-1]; d.ellipse([x - 54, y - 54, x + 54, y + 54], fill=c)
        for k in (-22, 22):
            ex, ey = (x + 14, y + k) if c[0] > 100 else (x + k, y - 14)
            d.ellipse([ex - 18, ey - 18, ex + 18, ey + 18], fill="white"); d.ellipse([ex - 8, ey - 8, ex + 8, ey + 8], fill="black")
def icon52(d):
    cols = ["#EF5350", "#42A5F5", "#FFB300", "#66BB6A", "#AB47BC", "#26A69A", "#42A5F5", "#EF5350", "#FFB300"]
    for i, c in enumerate(cols):
        x, y = 76 + i % 3 * 122, 76 + i // 3 * 122; d.rectangle([x, y, x + 114, y + 114], fill=c)
        for k in range(10, 104, 18):
            for q in ((x + k, y + 10, x + k + 9, y + 10), (x + k, y + 104, x + k + 9, y + 104), (x + 10, y + k, x + 10, y + k + 9), (x + 104, y + k, x + 104, y + k + 9)): d.line(q, fill="white", width=4)
    d.ellipse([186, 186, 326, 326], fill="#FFF8E1", outline="#8D6E63", width=14)
    for x in (232, 280):
        for y in (232, 280): d.ellipse([x - 13, y - 13, x + 13, y + 13], fill="#6D4C41")
def icon53(d):
    def tile(x, y, f):
        d.rectangle([x, y + 16, x + 170, y + 186], fill="#B98A4E"); d.rectangle([x, y, x + 170, y + 170], fill="#FFFBF0"); f(x + 85, y + 88)
    def apple(x, y): d.ellipse([x - 52, y - 44, x + 8, y + 54], fill="#E53935"); d.ellipse([x - 8, y - 44, x + 52, y + 54], fill="#E53935"); d.line([x, y - 36, x + 10, y - 64], fill="#5D4037", width=10)
    def melon(x, y): d.pieslice([x - 66, y - 90, x + 66, y + 42], 0, 180, fill="#2E7D32"); d.pieslice([x - 54, y - 78, x + 54, y + 30], 0, 180, fill="#FF5252")
    def egg(x, y): d.ellipse([x - 56, y - 56, x + 56, y + 56], fill="#EC407A"); d.ellipse([x - 20, y - 20, x + 20, y + 20], fill="#FFFBF0")
    tile(60, 90, melon); tile(282, 90, egg); tile(171, 220, apple)
SPECS = {
 "51": dict(folder="GAME_51_Wiggle_Out", pkg="wiggleout", name="Wiggle Out", title="Wiggle Out: Worm Puzzle", fn="WiggleGame", tag="Free every worm!", logo="🐛", daily="Daily tangle",
  col=("DCEDC8", "7CB342", "558B2F", "F4511E", "FFCA28"), icon=icon51, seed=51, root=415.3, cat="Puzzle",
  help=[("🐛", "Tap a worm to send it wiggling out."), ("➡️", "Worms leave the way they face."), ("💥", "If another worm is in the way, it bumps!"), ("❤️", "Three bumps and the level restarts.")],
  short="Untangle the garden! Tap worms in the right order to set them all free.",
  full="Wiggle Out: the garden is full of tangled worms. Can you set them all free?\n\n★ Simple to learn\nTap a worm and it wiggles off the way it is facing. If another worm is in the way, it bumps. Find the right order!\n\n★ 300 levels in 10 worlds\nFrom the garden lawn to the moon garden. The tangles grow bigger and the worms longer.\n\n★ Never stuck\nEvery level can be solved, and there is no timer.\n\n★ A new daily tangle, coins, hints and trophies\n", notes=["300 levels in 10 worlds", "Daily tangle", "Trophies and hints"]),
 "52": dict(folder="GAME_52_Quilt_Pop", pkg="quiltpop", name="Quilt Pop", title="Quilt Pop: Block Puzzle", fn="QuiltGame", tag="Fit, fill, pop!", logo="🧵", daily="Daily quilt",
  col=("FFE0B2", "FB8C00", "D84315", "00897B", "FFB300"), icon=icon52, seed=52, root=349.2, cat="Puzzle",
  help=[("👆", "Drag cloth patches onto the quilt."), ("🧵", "Fill a whole row or column to pop it."), ("🔘", "Free all the buttons to win."), ("⭐", "Use fewer patches for more stars.")],
  short="Fit cloth patches, fill rows and columns, and free every button on the quilt!",
  full="Quilt Pop is a cosy block puzzle made of cloth.\n\n★ Fit the patches\nDrag patches onto the quilt. Fill a whole row or column and it pops!\n\n★ Free the buttons\nEvery level hides buttons. Pop their rows and columns to collect them all.\n\n★ 240 levels in 8 worlds\nFrom a cosy cottage to a starlit sky.\n\n★ No timer: think as long as you like\n\n★ A daily quilt, coins and trophies\n", notes=["240 levels in 8 worlds", "Daily quilt", "Coins and trophies"]),
 "53": dict(folder="GAME_53_Picnic_Tiles", pkg="picnictiles", name="Picnic Tiles", title="Picnic Tiles: Match 3 Tiles", fn="PicnicGame", tag="Pack three the same!", logo="🧺", daily="Daily picnic",
  col=("C8E6C9", "43A047", "2E7D32", "F4511E", "FFB300"), icon=icon53, seed=53, root=440.0, cat="Puzzle",
  help=[("👆", "Tap a bright tile to take it."), ("🍎", "Three the same pack into the basket."), ("🧺", "The basket holds seven. Don't fill it!"), ("↩️", "Undo puts the last tile back.")],
  short="Tap the picnic tiles, match three the same and clear the whole table!",
  full="Picnic Tiles: the table is piled high with treats. Pack them all!\n\n★ Match three\nTap tiles to move them to your basket. Three the same pack away.\n\n★ Plan ahead\nTiles underneath stay dark until you clear what is on top. The basket holds seven, so choose with care.\n\n★ 300 levels in 10 worlds\nEvery level can be cleared.\n\n★ No timer\n\n★ A daily picnic, coins, undo and trophies\n", notes=["300 levels in 10 worlds", "Daily picnic", "Undo, coins and trophies"]),
}
def kt(s): return json.dumps(s, ensure_ascii=False).replace("$", "\\$")
def make(nn):
    s = SPECS[nn]; R = G / s["folder"]; top, bot, pri, sec, acc = s["col"]
    raw = R / "app/src/main/res/raw"; make_sounds.random.seed(7); make_sounds.effects(str(raw)); make_sounds.music(str(raw), s["seed"], s["root"])
    sounds = ", ".join(f'"{f.stem[4:]}" to R.raw.{f.stem}' for f in sorted(raw.glob("sfx_*.wav")))
    hl = "\n".join(f"            {kt(a)} to {kt(b)}," for a, b in s["help"])
    (R / f"app/src/main/java/com/mayank/{s['pkg']}/MainActivity.kt").write_text(f'''package com.mayank.{s["pkg"]}

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.mayank.gamekit.Ads
import com.mayank.gamekit.GameActivity
import com.mayank.gamekit.GameInfo
import com.mayank.gamekit.Palette

class MainActivity : GameActivity() {{
    override fun info() = GameInfo(
        name = {kt(s["name"])}, logo = {kt(s["logo"])}, tagline = {kt(s["tag"])},
        palette = Palette(skyTop = Color(0xFF{top}), skyBottom = Color(0xFF{bot}), primary = Color(0xFF{pri}), secondary = Color(0xFF{sec}), accent = Color(0xFF{acc})),
        shareText = {kt(s["name"] + ": " + s["short"] + " Free, no sign-up!")},
        privacyUrl = "https://mayankkhandelwal1991.github.io/apps/Games/{s["folder"]}/web/privacy.html",
        help = listOf(
{hl}
        ),
        sounds = mapOf({sounds}),
        music = R.raw.music_loop,
        ads = Ads.AdIds(BuildConfig.AD_BANNER, BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED),
        versionName = BuildConfig.VERSION_NAME,
        dailyLabel = {kt(s["daily"])},
        logoArt = {{ m -> Image(painterResource(R.drawable.logo_art), null, m) }},
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = {s["fn"]}(daily, exit)
}}
''', encoding="utf-8")
    (R / "play/graphics").mkdir(parents=True, exist_ok=True)
    write(str(R), dict(name=s["name"], folder=s["folder"], pkg="com.mayank." + s["pkg"], version="1.0.0", title=s["title"], short=s["short"], full=s["full"] + COMMON, notes=s["notes"] + ["Works offline, no sign-up"], category=s["cat"], ages="Ages 6-8 and 9-12", vibrate=True))
    build(str(R), "#" + pri, "#" + acc, "#2B2140", [("rrect", 30, 30, 78, 78, 14, "accent", "A"), ("circle", 54, 54, 14, "#FFFFFF", "A")], s["name"] + " mark.", s["name"], s["tag"], [s["short"][:44]], ["Offline", "Free"], window_bg="#" + pri)
    def bg(w, h):
        a, b = (tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in (top, bot)); im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
        for y in range(h): k = y / h; d.line([(0, y), (w, y)], fill=tuple(int(a[i] + (b[i] - a[i]) * k) for i in range(3)))
        return im
    im = bg(512, 512); s["icon"](ImageDraw.Draw(im)); im.save(R / "play/graphics/icon-512.png", optimize=True)
    lg = Image.new("RGBA", (512, 512), (0, 0, 0, 0)); s["icon"](ImageDraw.Draw(lg)); (R / "app/src/main/res/drawable-nodpi").mkdir(exist_ok=True); lg.resize((256, 256), Image.LANCZOS).save(R / "app/src/main/res/drawable-nodpi/logo_art.png", optimize=True)
    from PIL import ImageFont
    f = lambda z: ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", z)
    im = bg(1024, 500); im.paste(lg.resize((430, 430), Image.LANCZOS), (560, 35), lg.resize((430, 430), Image.LANCZOS)); d = ImageDraw.Draw(im)
    for i, word in enumerate(s["name"].split()): d.text((50, 100 + i * 100), word, font=f(88), fill="#2B2140")
    d.text((54, 330), s["tag"], font=f(36), fill="#2B2140"); im.save(R / "play/graphics/feature-1024x500.png", optimize=True)
    subprocess.run([sys.executable, str(G / "SHARED/tools/game_icon.py"), str(R)], check=True)
if __name__ == "__main__":
    for nn in sys.argv[1:] or SPECS: make(nn)
