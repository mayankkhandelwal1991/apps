#!/usr/bin/env python3
"""Sink or Float Lab artwork: a glass tank with an apple and a toy boat floating, an anchor and a key on the sand (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont, ImageFilter

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(22, 30), (46, 30), (46, 54), (22, 54)], "#FF5252", "F"), ("poly", [(54, 54), (78, 54), (78, 78), (54, 78)], "#5C6BC0", "S")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def apple(d, x, y, s):
    E(d, x - s * .25, y, s * .55, s * .5, fill="#E53935"); E(d, x + s * .25, y, s * .55, s * .5, fill="#E53935")
    E(d, x - s * .3, y - s * .2, s * .15, s * .12, fill="#FF8A80")
    d.line([(x, y - s * .45), (x + s * .1, y - s * .75)], fill="#6D4C41", width=max(3, int(s * .1)))
    E(d, x + s * .3, y - s * .62, s * .22, s * .1, fill="#43A047")

def boat(d, x, y, s):
    d.polygon([(x - s, y - s * .1), (x + s, y - s * .1), (x + s * .7, y + s * .35), (x - s * .7, y + s * .35)], fill="#FFB300")
    d.line([(x, y - s * .1), (x, y - s * 1.2)], fill="#6D4C41", width=max(3, int(s * .08)))
    d.polygon([(x + s * .05, y - s * 1.15), (x + s * .75, y - s * .25), (x + s * .05, y - s * .25)], fill="white")

def anchor(d, x, y, s):
    c = "#455A64"; w = max(3, int(s * .16))
    E(d, x, y - s * .9, s * .18, s * .18, outline=c, width=w)
    d.line([(x, y - s * .72), (x, y + s * .5)], fill=c, width=w); d.line([(x - s * .35, y - s * .45), (x + s * .35, y - s * .45)], fill=c, width=w)
    d.arc([x - s * .6, y - s * .3, x + s * .6, y + s * .6], 20, 160, fill=c, width=w)

def key(d, x, y, s):
    c = "#FFC107"; E(d, x - s * .5, y, s * .3, s * .3, outline=c, width=max(3, int(s * .14)))
    d.line([(x - s * .2, y), (x + s * .7, y)], fill=c, width=max(3, int(s * .14)))
    for k in (.45, .65): d.line([(x + s * k, y), (x + s * k, y + s * .22)], fill=c, width=max(3, int(s * .1)))

def scene(w, h, tx, ty, tw, th):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(224 - 96 * k), int(247 - 25 * k), int(250 - 16 * k)))
    sy = ty + th * .26
    for y in range(int(sy), ty + th):
        k = (y - sy) / (ty + th - sy); d.line([(tx, y), (tx + tw, y)], fill=(int(79 - 77 * k), int(195 - 76 * k), int(247 - 58 * k)))
    d.line([(tx + x, sy + 6 * math.sin(x / 20)) for x in range(0, tw, 4)], fill=(225, 245, 254), width=4)
    d.rectangle([tx, ty + th * .88, tx + tw, ty + th], fill=(232, 205, 150))
    for k in range(8): E(d, tx + tw * (.15 + k * .1), ty + th * (.8 - (k % 4) * .13), 5 + k % 3, 5 + k % 3, outline=(255, 255, 255), width=2)
    for k in (0, 1):
        x = tx + tw * (.12 + k * .72)
        d.line([(x, ty + th * .9), (x + 12, ty + th * .65), (x, ty + th * .45)], fill="#2E7D32", width=8)
    d.rounded_rectangle([tx, ty, tx + tw, ty + th], radius=int(tw * .06), outline="white", width=max(4, int(tw * .025))) if hasattr(d, "rounded_rectangle") else d.rectangle([tx, ty, tx + tw, ty + th], outline="white", width=6)
    d.line([(tx + tw * .07, ty + th * .12), (tx + tw * .07, ty + th * .55)], fill=(255, 255, 255), width=max(3, int(tw * .02)))
    return im, d, sy

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d, sy = scene(512, 512, 66, 70, 380, 380)
    apple(d, 190, sy - 8, 62); boat(d, 330, sy - 6, 58); anchor(d, 170, 70 + 380 * .78, 70); key(d, 330, 70 + 380 * .84, 62)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d, sy = scene(1024, 500, 600, 50, 380, 400)
    apple(d, 720, sy - 8, 60); boat(d, 860, sy - 6, 54); anchor(d, 700, 50 + 400 * .78, 66); key(d, 860, 50 + 400 * .84, 58)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Sink or Float", font=f1, fill="#00838F"); d.text((44, 170), "Lab", font=f1, fill=INK)
    d.text((46, 282), "Guess, drop, and find out!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#00838F", "#FF5252", INK, SHAPES, "Sink or Float Lab mark: a red square above, a blue square below.",
          "Sink or Float Lab", "Guess, drop, and find out", ["Guess, drop, and find out."], ["Offline", "Kids"], window_bg="#00838F")
    play_art()
    print("play art written")
