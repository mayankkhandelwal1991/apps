#!/usr/bin/env python3
"""Monument Builder artwork: a crane lowering the golden top onto a pyramid, with the Eiffel Tower and Taj Mahal behind (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(18, 78), (82, 78), (50, 22)], "#E0B55B", "P"), ("poly", [(44, 22), (56, 22), (50, 10)], "#FFD54F", "T")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def sky(w, h, ground):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        if y < ground: k = y / ground; c = (int(129 + 126 * k), int(212 + 12 * k), int(250 - 72 * k))
        else: k = (y - ground) / (h - ground); c = (int(235 - 40 * k), int(199 - 40 * k), int(127 - 30 * k))
        d.line([(0, y), (w, y)], fill=c)
    return im, d

def eiffel(d, x, base, s):
    c = (141, 110, 99)
    d.polygon([(x - s * .4, base), (x - s * .2, base), (x - s * .08, base - s * .3), (x + s * .08, base - s * .3), (x + s * .2, base), (x + s * .4, base), (x + s * .18, base - s * .62), (x - s * .18, base - s * .62)], fill=c)
    d.rectangle([x - s * .24, base - s * .68, x + s * .24, base - s * .62], fill=(109, 76, 65))
    d.polygon([(x - s * .16, base - s * .68), (x + s * .16, base - s * .68), (x + s * .07, base - s * 1.1), (x - s * .07, base - s * 1.1)], fill=c)
    d.polygon([(x - s * .07, base - s * 1.1), (x + s * .07, base - s * 1.1), (x, base - s * 1.6)], fill=(161, 136, 127))

def taj(d, x, base, s):
    W = (250, 250, 250)
    d.rectangle([x - s * .6, base - s * .1, x + s * .6, base], fill=(224, 224, 224))
    d.rectangle([x - s * .35, base - s * .5, x + s * .35, base - s * .1], fill=W)
    E(d, x, base - s * .62, s * .26, s * .22, fill=W); d.polygon([(x - s * .04, base - s * .8), (x + s * .04, base - s * .8), (x, base - s * .98)], fill=(255, 213, 79))
    for o in (-1, 1): d.rectangle([x + o * s * .52 - s * .035, base - s * .75, x + o * s * .52 + s * .035, base - s * .1], fill=W)
    d.pieslice([x - s * .09, base - s * .42, x + s * .09, base - s * .12], 180, 360, fill=(176, 190, 197)); d.rectangle([x - s * .09, base - s * .27, x + s * .09, base - s * .12], fill=(176, 190, 197))

def pyramid(d, x, base, s, cap_dy):
    cols = [(224, 181, 91), (217, 168, 78), (208, 156, 69)]
    for i in range(3):
        y2 = base - i * s * .25; y1 = y2 - s * .25; w2 = s * (1 - i * .25); w1 = s * (1 - (i + 1) * .25)
        d.polygon([(x - w2, y2), (x + w2, y2), (x + w1, y1), (x - w1, y1)], fill=cols[i])
        for k in range(1, 3): yy = y2 - k * s * .083; d.line([(x - w2 + (w2 - w1) * k / 3, yy), (x + w2 - (w2 - w1) * k / 3, yy)], fill=(180, 130, 50), width=2)
    ty = base - s * .75 - cap_dy
    d.polygon([(x - s * .25, ty), (x + s * .25, ty), (x, ty - s * .27)], fill=(255, 213, 79), outline=(200, 150, 0))
    return ty - s * .27

def crane(d, x, top, hook_x, hook_y, s):
    Y = (255, 179, 0)
    d.rectangle([x - s * .05, top, x + s * .05, top + s * 2], fill=Y)
    for k in range(10): yy = top + k * s * .2; d.line([(x - s * .05, yy), (x + s * .05, yy + s * .2)], fill=(200, 120, 0), width=3)
    d.rectangle([x - s * .3, top - s * .06, hook_x + s * .1, top + s * .04], fill=Y)
    d.line([(hook_x, top + s * .04), (hook_x, hook_y)], fill=(80, 80, 80), width=3)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = sky(512, 512, 400)
    eiffel(d, 375, 395, 118); taj(d, 145, 395, 80)
    tip = pyramid(d, 256, 420, 135, 60)
    d.line([(256, 112), (256, tip)], fill=(80, 80, 80), width=4)
    d.rectangle([170, 100, 342, 114], fill=(255, 179, 0)); d.rectangle([248, 112, 264, 124], fill=(120, 120, 120))
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = sky(1024, 500, 400)
    eiffel(d, 930, 400, 160); taj(d, 560, 400, 110)
    tip = pyramid(d, 740, 430, 170, 70); crane(d, 990, 40, 740, tip, 150)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d.text((40, 70), "Monument", font=f1, fill=(191, 54, 12)); d.text((40, 160), "Builder", font=f1, fill=INK)
    d.text((44, 285), "Build the wonders", font=f2, fill=INK); d.text((44, 325), "of the world!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#BF360C", "#E0B55B", INK, SHAPES, "Monument Builder mark: a pyramid with a golden top.",
          "Monument Builder", "Build the wonders of the world", ["Build the wonders of the world."], ["Offline", "Kids"], window_bg="#BF360C")
    play_art()
    print("play art written")
