#!/usr/bin/env python3
"""Weather Maker artwork: a split sky, sun and rainbow on one side, a rain cloud with a lightning bolt on the other (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 60), (80, 60), (80, 74), (20, 74)], "#ECEFF1", "C"), ("poly", [(46, 74), (56, 74), (48, 90), (52, 82)], "#FFEB3B", "L")]
RAINBOW = [(229, 57, 53), (255, 152, 0), (255, 235, 59), (76, 175, 80), (33, 150, 243), (63, 81, 181), (156, 39, 176)]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def cloud(d, x, y, s, col):
    E(d, x - s * .45, y + s * .1, s * .5, s * .5, fill=col); E(d, x, y - s * .15, s * .65, s * .65, fill=col); E(d, x + s * .5, y + s * .1, s * .5, s * .5, fill=col)
    d.rectangle([x - s * .9, y + s * .05, x + s * .9, y + s * .6], fill=col)

def sky(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1)
        for x0, x1, a, b in ((0, w // 2, (41, 182, 246), (255, 245, 157)), (w // 2, w, (69, 90, 100), (144, 164, 174))):
            d.line([(x0, y), (x1, y)], fill=tuple(int(a[i] + (b[i] - a[i]) * k) for i in range(3)))
    return im, d

def scene(d, w, h, s):
    # rainbow on the sunny half
    for i, c in enumerate(RAINBOW):
        r = s * (1.9 - i * .14)
        d.arc([w * .5 - r, h * .9 - r, w * .5 + r, h * .9 + r], 180, 270, fill=c, width=max(6, int(s * .13)))
    sx, sy, sr = w * .3, h * .3, s * .5
    for k in range(12):
        a = k * math.pi / 6; d.line([(sx + math.cos(a) * sr * 1.3, sy + math.sin(a) * sr * 1.3), (sx + math.cos(a) * sr * 1.7, sy + math.sin(a) * sr * 1.7)], fill=(255, 193, 7), width=max(5, int(s * .09)))
    E(d, sx, sy, sr, sr, fill=(255, 213, 79))
    # storm cloud with rain and a bolt
    cx, cy = w * .68, h * .4
    for i in range(9):
        x = cx - s * .9 + i * s * .23; d.line([(x, cy + s * .75), (x - s * .1, cy + s * 1.15 + (i % 3) * s * .15)], fill=(187, 222, 251), width=max(3, int(s * .05)))
    cloud(d, cx, cy, s * 1.04, (55, 71, 79)); cloud(d, cx, cy, s, (207, 216, 220))
    b = [(0, 0), (-.3, .9), (.05, .9), (-.25, 1.8), (.45, .55), (.1, .55), (.3, 0)]
    d.polygon([(cx - s * .1 + x * s * .55, cy + s * .55 + y * s * .55) for x, y in b], fill=(255, 235, 59))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = sky(512, 512); scene(d, 512, 512, 88)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = Image.new("RGB", (1024, 500)); sim, sd = sky(500, 500); scene(sd, 500, 500, 100)
    d = ImageDraw.Draw(im)
    for y in range(500): d.line([(0, y), (524, y)], fill=(int(225 - 40 * y / 500), int(245 - 20 * y / 500), 254))
    im.paste(sim, (524, 0))
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Weather", font=f1, fill=(2, 119, 189)); d.text((40, 170), "Maker", font=f1, fill=INK)
    d.text((44, 300), "Turn the dials,", font=f2, fill=INK); d.text((44, 342), "make the weather!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#0277BD", "#ECEFF1", INK, SHAPES, "Weather Maker mark: a cloud with a small lightning bolt.",
          "Weather Maker", "Turn the dials, make the weather", ["Turn the dials, make the weather."], ["Offline", "Kids"], window_bg="#0277BD")
    play_art()
    print("play art written")
