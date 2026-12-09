#!/usr/bin/env python3
"""Balance Scale artwork: a golden balance scale with an elephant pan and number blocks, slightly tipped (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(14, 40), (86, 40), (86, 46), (14, 46)], "#FFC107", "B"), ("poly", [(46, 40), (54, 40), (56, 88), (44, 88)], "#6D4C41", "S")]
COLORS = {1: (66, 165, 245), 2: (102, 187, 106), 5: (255, 167, 38), 10: (171, 71, 188)}

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def block(d, x, y, w, h, n, f):
    d.rectangle([x, y, x + w, y + h], fill=COLORS[n], outline="white", width=3)
    t = str(n); tw = d.textsize(t, font=f)[0]; d.text((x + w / 2 - tw / 2, y + h * .12), t, font=f, fill="white")

def scale(d, cx, top, half, tilt, s, left_items, right_blocks):
    a = math.radians(tilt); L = (cx - math.cos(a) * half, top - math.sin(a) * half); R = (cx + math.cos(a) * half, top + math.sin(a) * half)
    base = top + s * 2.6
    d.polygon([(cx - s * .9, base + s * .3), (cx + s * .9, base + s * .3), (cx + s * .35, base - s * .15), (cx - s * .35, base - s * .15)], fill=(109, 76, 65))
    d.rectangle([cx - s * .1, top, cx + s * .1, base], fill=(184, 134, 11))
    d.line([L, R], fill=(141, 110, 99), width=int(s * .2)); d.line([L, R], fill=(255, 213, 79), width=int(s * .08))
    E(d, cx, top, s * .22, s * .22, fill=(255, 193, 7))
    pans = []
    for e in (L, R):
        py = e[1] + s * 1.5; pw = s * 1.3
        d.line([e, (e[0] - pw, py)], fill=(141, 110, 99), width=4); d.line([e, (e[0] + pw, py)], fill=(141, 110, 99), width=4)
        d.chord([e[0] - pw, py - s * .4, e[0] + pw, py + s * .4], 0, 180, fill=(218, 165, 32)); d.rectangle([e[0] - pw, py - 4, e[0] + pw, py + 4], fill=(255, 213, 79))
        pans.append((e[0], py))
    return pans

def elephant(d, x, y, s):
    E(d, x, y - s * .5, s * .8, s * .55, fill=(144, 164, 174))
    for o in (-.45, .35): d.rectangle([x + o * s, y - s * .2, x + o * s + s * .25, y], fill=(120, 144, 156))
    E(d, x + s * .75, y - s * .75, s * .4, s * .38, fill=(144, 164, 174)); E(d, x + s * .6, y - s * .8, s * .3, s * .35, fill=(176, 190, 197))
    d.line([(x + s * 1.05, y - s * .7), (x + s * 1.2, y - s * .25)], fill=(144, 164, 174), width=int(s * .18))
    E(d, x + s * .85, y - s * .85, s * .06, s * .06, fill=INK)

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(232 - 73 * k), int(234 - 66 * k), int(246 - 28 * k)))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); f = ImageFont.truetype(FONT, 30)
    f = ImageFont.truetype(FONT, 24)
    (lx, ly), (rx, ry) = scale(d, 256, 175, 118, -10, 50, None, None)
    elephant(d, lx - 18, ly, 40)
    for i, n in enumerate((10, 5)): block(d, rx - 42 + i * 44, ry - 36, 40, 34, n, f)
    block(d, rx - 20, ry - 72, 40, 34, 2, f)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500)
    (lx, ly), (rx, ry) = scale(d, 760, 150, 200, 0, 66, None, None)
    elephant(d, lx - 25, ly, 56)
    for i, n in enumerate((10, 5, 2)): block(d, rx - 84 + i * 56, ry - 46, 52, 44, n, f)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Balance", font=f1, fill=(57, 73, 171)); d.text((40, 170), "Scale", font=f1, fill=INK)
    d.text((44, 300), "Add blocks and", font=f2, fill=INK); d.text((44, 342), "make it level!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3949AB", "#FFC107", INK, SHAPES, "Balance Scale mark: a gold beam on a brown stand.",
          "Balance Scale", "Make it level", ["Make it level."], ["Offline", "Kids"], window_bg="#3949AB")
    play_art()
    print("play art written")
