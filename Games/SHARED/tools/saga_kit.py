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
def icon54(d):
    d.polygon([(70, 290), (442, 290), (380, 430), (132, 430)], fill="#E53935"); d.rectangle([82, 290, 430, 318], fill="white")
    for x, c in ((170, "#FFB300"), (256, "#43A047"), (342, "#EC407A")):
        for k in (-1, 1): d.ellipse([x + k * 36 - 20, 150, x + k * 36 + 20, 190], fill=c)
        d.ellipse([x - 54, 160, x + 54, 288], fill=c)
        for k in (-20, 20): d.ellipse([x + k - 11, 205, x + k + 11, 227], fill="white"); d.ellipse([x + k - 5, 211, x + k + 5, 221], fill="black")
    for x in range(40, 440, 100): d.arc([x, 430, x + 80, 480], 0, 180, fill="white", width=10)
def icon55(d):
    for x in range(4):
        for y in range(4): d.rectangle([56 + x * 100, 56 + y * 100, 155 + x * 100, 155 + y * 100], fill=["#FFCC80", "#90CAF9", "#F48FB1", "#A5D6A7"][(x // 2) + (y // 2) * 2])
    for k in (-1, 1): d.polygon([(256 + k * 130, 110), (256 + k * 140, 260), (256 + k * 30, 180)], fill="#FB8C00"); d.polygon([(256 + k * 115, 145), (256 + k * 118, 220), (256 + k * 60, 185)], fill="#F8BBD0")
    d.ellipse([108, 160, 404, 400], fill="#FB8C00")
    for k in (-1, 1): d.arc([256 + k * 62 - 30, 235, 256 + k * 62 + 30, 285], 10, 170, fill="#3E2723", width=12)
    d.ellipse([238, 290, 274, 318], fill="#EC407A"); d.arc([216, 300, 296, 350], 20, 160, fill="#3E2723", width=10)
def icon56(d):
    for i, c in enumerate(("#BA68C8", "#FFD54F", "#81C784", "#F06292")):
        y = 350 - i * 78; w = 170
        d.ellipse([256 - w, y - 30, 256 + w, y + 76], fill=c); d.ellipse([256 - w + 8, y - 44, 256 + w - 8, y + 52], fill="#FFF8E1"); d.ellipse([256 - w, y - 70, 256 + w, y + 30], fill=c)
    d.ellipse([150, 60, 290, 92], fill="#F8A5C2")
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
 "54": dict(folder="GAME_54_Harbor_Hop", pkg="harborhop", name="Harbor Hop", title="Harbor Hop: Boat Jam Puzzle", fn="HarborGame", tag="All aboard!", logo="⛵", daily="Daily sailing",
  col=("B3E5FC", "039BE5", "01579B", "FF7043", "FFCA28"), icon=icon54, seed=54, root=392.0, cat="Puzzle",
  help=[("👆", "Tap a front boat to send it to a dock."), ("🐱", "Animals only board a boat of their own kind."), ("⛵", "Three animals fill a boat and it sails away."), ("⚓", "Don't let all the docks get stuck!")],
  short="Send the right boats to the docks and help every animal get aboard!",
  full="Harbor Hop: animals are lining up at the pier and the harbor is packed with boats.\n\n★ Send the right boat\nTap a boat at the front of its lane. Animals hop into boats of their own kind, and a full boat sails away.\n\n★ Mind the docks\nThere are only five. Send the wrong boats and the harbor jams!\n\n★ 300 levels in 10 worlds\nEvery level can be won with three stars.\n\n★ No timer, a daily sailing, coins and trophies\n", notes=["300 levels in 10 worlds", "Daily sailing", "Coins and trophies"]),
 "55": dict(folder="GAME_55_Cosy_Cats", pkg="cosycats", name="Cosy Cats", title="Cosy Cats: Logic Puzzle", fn="CatsGame", tag="A nap for every cat", logo="🐱", daily="Daily nap",
  col=("FFE0B2", "F48FB1", "AD1457", "6A1B9A", "FFB74D"), icon=icon55, seed=55, root=329.6, cat="Puzzle",
  help=[("🐱", "Put one cat in every row, column and rug."), ("↔️", "Cats never touch, not even at corners."), ("👆", "Tap once for a cross, again for a cat."), ("❤️", "Three wrong cats and you start again.")],
  short="One cat in every row, column and rug. A calm logic puzzle with 240 levels!",
  full="Cosy Cats is a calm logic puzzle about finding every cat a place to nap.\n\n★ Simple rules\nOne cat in every row, every column and every coloured rug. Cats never touch.\n\n★ Pure logic\nEvery puzzle has exactly one answer.\n\n★ 240 puzzles in 8 worlds\nFrom tiny 5 by 5 rooms to tricky 9 by 9 ones.\n\n★ No timer, a daily nap, hints and trophies\n", notes=["240 logic puzzles", "Daily puzzle", "Hints and trophies"]),
 "56": dict(folder="GAME_56_Macaron_Stacks", pkg="macaronstacks", name="Macaron Stacks", title="Macaron Stacks: Hexa Sort", fn="MacaronGame", tag="Stack, slide, box!", logo="🍪", daily="Daily box",
  col=("F8BBD0", "CE93D8", "6A1B9A", "00897B", "FFB300"), icon=icon56, seed=56, root=369.9, cat="Puzzle",
  help=[("👆", "Pick a pile, then tap a place on the table."), ("🍪", "Same flavours on top slide together."), ("🎁", "Ten of one flavour get boxed."), ("🥄", "Don't let the table fill up!")],
  short="Stack sweet macarons, slide matching flavours together and box up ten!",
  full="Macaron Stacks: a sweet sorting puzzle on a honeycomb table.\n\n★ Stack and slide\nPlace piles of macarons. When two touching piles have the same flavour on top, they slide together.\n\n★ Box up ten\nTen of one flavour get boxed. Reach the goal before the table is full!\n\n★ 240 levels in 8 worlds\nMore flavours, bigger tables and flower vases in the way.\n\n★ No timer, a daily box, coins and trophies\n", notes=["240 levels in 8 worlds", "Daily box", "Coins and trophies"]),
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
