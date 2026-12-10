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
def icon57(d):
    import math
    from PIL import ImageFont
    f = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 130)
    for i in range(6):
        a = math.radians(60 * i - 30); x, y = 256 + 130 * math.cos(a), 256 + 130 * math.sin(a); d.ellipse([x - 88, y - 88, x + 88, y + 88], fill=("#F06292", "#EC407A")[i % 2])
    d.ellipse([166, 166, 346, 346], fill="#FFD54F"); w = d.textsize("W", font=f)[0]; d.text((256 - w / 2, 180), "W", font=f, fill="#6A1B4D")
def icon58(d):
    d.polygon([(256, 60), (425, 158), (425, 354), (256, 452), (87, 354), (87, 158)], fill="#FFB300"); d.polygon([(256, 92), (397, 174), (397, 338), (256, 420), (115, 338), (115, 174)], fill="#FFE082")
    d.ellipse([250, 130, 350, 250], fill="white"); d.ellipse([180, 140, 270, 250], fill="white"); d.ellipse([146, 210, 366, 350], fill="#FFC107")
    for x in (205, 262): d.rectangle([x, 220, x + 26, 340], fill="#3E2723")
    d.ellipse([318, 250, 340, 272], fill="#3E2723")
def icon59(d):
    for x, y, r in ((170, 190, 100), (330, 130, 62), (370, 250, 40)): d.ellipse([x - r, y - r, x + r, y + r], fill="#B3E5FC", outline="white", width=10); d.ellipse([x - r * .5, y - r * .6, x - r * .1, y - r * .25], fill="white")
    d.ellipse([190, 280, 430, 460], fill="#795548"); d.ellipse([150, 380, 470, 470], fill="#795548")
    for x in (270, 350): d.ellipse([x - 28, 330, x + 28, 386], fill="white"); d.ellipse([x - 12, 348, x + 12, 372], fill="black")
    d.line([(250, 316), (295, 334)], fill="#3E2723", width=12); d.line([(370, 334), (412, 316)], fill="#3E2723", width=12); d.arc([280, 398, 340, 440], 190, 350, fill="#3E2723", width=10)
def icon60(d):
    for x, y, r in ((90, 100, 8), (420, 90, 10), (440, 300, 7), (70, 360, 9), (250, 60, 6)): d.ellipse([x - r, y - r, x + r, y + r], fill="white")
    d.polygon([(256, 110), (350, 330), (256, 290), (162, 330)], fill="#ECEFF1"); d.polygon([(256, 110), (256, 290), (162, 330)], fill="#B0BEC5"); d.ellipse([226, 200, 286, 260], fill="#29B6F6")
    d.polygon([(220, 310), (256, 420), (292, 310), (256, 290)], fill="#FFB300")
    d.ellipse([340, 110, 450, 210], fill="#8D6E63"); d.ellipse([365, 130, 390, 150], fill="#5D4037"); d.ellipse([405, 165, 430, 185], fill="#5D4037")
    d.ellipse([60, 180, 140, 250], fill="#8D6E63"); d.ellipse([80, 200, 100, 215], fill="#5D4037")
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
 "57": dict(folder="GAME_57_Word_Blossom", pkg="wordblossom", name="Word Blossom", title="Word Blossom: Word Connect", fn="WordGame", tag="Swipe, spell, bloom!", logo="🌸", daily="Daily bouquet",
  col=("FCE4EC", "EC407A", "AD1457", "2E7D32", "FFB300"), icon=icon57, seed=57, root=311.1, cat="Word",
  help=[("👆", "Swipe across letters to spell a word."), ("🌸", "Find every word to fill the crossword."), ("🔀", "Shuffle the letters for a fresh look."), ("💡", "Hints show a letter, but cost stars.")],
  short="Swipe letters to spell words and fill little crosswords. 400 cosy levels!",
  full="Word Blossom: swipe letters, find words and watch the crossword bloom.\n\n★ Swipe to spell\nSlide your finger from letter to letter. Every word you find fills part of the crossword.\n\n★ 400 levels in 8 gardens\nFrom easy four-letter puzzles to tricky seven-letter ones.\n\n★ Friendly everyday words\nAll words are common and child-friendly, great for spelling practice.\n\n★ No timer, a daily bouquet, hints and trophies\n", notes=["400 word puzzles", "Daily bouquet", "Hints and trophies"]),
 "58": dict(folder="GAME_58_Honey_Hive_Tycoon", pkg="honeyhive", name="Honey Hive Tycoon", title="Honey Hive Tycoon: Idle Bees", fn="HiveGame", tag="Grow a honey empire!", logo="🐝", daily=None,
  col=("FFECB3", "FFA000", "6D4C41", "E65100", "FFCA28"), icon=icon58, seed=58, root=349.2, cat="Simulation",
  help=[("🍀", "Tap a place to make honey."), ("🛒", "Buy levels to make more."), ("🐝", "Hire helper bees to work for you."), ("👑", "A new queen makes the next hive faster.")],
  short="Grow a tiny clover patch into a honey empire. Helper bees work while you rest!",
  full="Honey Hive Tycoon: start with one little clover patch and grow a honey empire!\n\n★ 12 places to open\nFrom the clover patch to the honey bakery, the bee school and a garden on the moon.\n\n★ Helper bees\nHire bees to work for you. They keep making honey for up to 8 hours while the game is closed.\n\n★ New queens\nStart a fresh hive with a queen and grow even faster.\n\n★ 60 goals that make your hive stronger\n\n★ Nothing to pay: honey is only earned by playing\n", notes=["12 places to grow", "Helper bees work while you rest", "60 goals and new queens"]),
 "59": dict(folder="GAME_59_Bubble_Brigade", pkg="bubblebrigade", name="Bubble Brigade", title="Bubble Brigade: Tower Defense", fn="YardGame", tag="Wash the mud away!", logo="🏡", daily="Daily clean-up",
  col=("B3E5FC", "4FC3F7", "00695C", "F4511E", "FFCA28"), icon=icon59, seed=59, root=369.9, cat="Strategy",
  help=[("👆", "Tap the grass to place bubble machines."), ("🏡", "Stop the mud before it reaches the house."), ("💧", "Washing mud earns drops to spend."), ("⭐", "Tap a machine to upgrade it.")],
  short="Place bubble machines and wash the grumpy mud blobs before they get home!",
  full="Bubble Brigade: grumpy mud blobs are sliding towards the clean house. Wash them away!\n\n★ Four bubble machines\nQuick Bubblers, splashy Buckets, slowing Breezes and far-reaching Rainbows. Place them, upgrade them, sell them.\n\n★ 160 levels in 8 worlds\nEvery level has its own winding path and waves of mud, with giant blobs along the way.\n\n★ Friendly fun\nNo fighting and no weapons: just soap, bubbles and a lot of mud.\n\n★ A daily clean-up, coins and trophies\n", notes=["160 levels in 8 worlds", "Four bubble machines to upgrade", "Daily clean-up"]),
 "60": dict(folder="GAME_60_Comet_Keeper", pkg="cometkeeper", name="Comet Keeper", title="Comet Keeper: Space Survivor", fn="SpaceGame", tag="Guard the stars!", logo="🚀", daily="Daily patrol",
  col=("3949AB", "1A1447", "5E35B1", "F4511E", "FFB300"), icon=icon60, seed=60, root=293.7, cat="Action",
  help=[("👆", "Touch and drag to fly the ship."), ("✨", "It shoots sparks by itself."), ("💎", "Collect gems to pick a boost."), ("⏱️", "Keep away from rocks until time is up!")],
  short="Fly, dodge grumpy space rocks, collect gems and pick boosts. 160 patrols!",
  full="Comet Keeper: grumpy space rocks are everywhere. Keep your little ship safe until the patrol is over!\n\n★ One finger to fly\nDrag to move. The ship shoots sparks by itself.\n\n★ Pick your boosts\nCollect gems and choose: more sparks, a guard star, a star burst, a gem magnet and others. Every patrol is different.\n\n★ 160 patrols in 8 worlds\nFrom the moon base to the star core, with giant rocks on every fifth patrol.\n\n★ A daily patrol, coins and trophies\n", notes=["160 patrols in 8 worlds", "Eight boosts to mix", "Daily patrol"]),
}
def ink(s): return "white" if s["pkg"] == "cometkeeper" else "#2B2140"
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
        dailyLabel = {kt(s["daily"]) if s["daily"] else "null"},
        logoArt = {{ m -> Image(painterResource(R.drawable.logo_art), null, m) }},
    )

    @Composable override fun Play(daily: Boolean, exit: () -> Unit) = {s["fn"]}({'daily, ' if s['daily'] else ''}exit)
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
    for i, word in enumerate(s["name"].split()): d.text((50, (100 if len(s["name"].split()) < 3 else 50) + i * (100 if len(s["name"].split()) < 3 else 90)), word, font=f(88 if len(s["name"].split()) < 3 else 76), fill=ink(s))
    d.text((54, 330), s["tag"], font=f(36), fill=ink(s)); im.save(R / "play/graphics/feature-1024x500.png", optimize=True)
    subprocess.run([sys.executable, str(G / "SHARED/tools/game_icon.py"), str(R)], check=True)
if __name__ == "__main__":
    for nn in sys.argv[1:] or SPECS: make(nn)
