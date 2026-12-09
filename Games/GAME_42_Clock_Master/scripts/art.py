#!/usr/bin/env python3
"""Clock Master artwork: a wooden cuckoo clock with a yellow bird popping out and a swinging pendulum (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 40), (50, 14), (80, 40), (80, 86), (20, 86)], "#6D4C41", "H"), ("poly", [(42, 48), (58, 48), (58, 64), (42, 64)], "#FFEB3B", "B")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def clock(d, cx, cy, r, h, m):
    d.line([(cx, cy + r), (cx + r * .25, cy + r * 2.0)], fill=(184, 134, 11), width=max(4, int(r * .04)))
    E(d, cx + r * .25, cy + r * 2.0, r * .16, r * .16, fill=(255, 193, 7))
    d.rectangle([cx - r * 1.2, cy - r * 1.05, cx + r * 1.2, cy + r * 1.2], fill=(141, 110, 99))
    for k in range(6): x = cx - r * 1.2 + k * r * .48; d.line([(x, cy - r * 1.05), (x, cy + r * 1.2)], fill=(109, 84, 75), width=3)
    d.polygon([(cx - r * 1.5, cy - r * .9), (cx, cy - r * 1.8), (cx + r * 1.5, cy - r * .9)], fill=(141, 59, 43))
    dw = r * .4; dx, dy = cx, cy - r * 1.27
    d.rectangle([dx - dw / 2, dy - dw / 2, dx + dw / 2, dy + dw / 2], fill=(62, 39, 35))
    bx, by = dx, dy - dw * .55
    E(d, bx, by, dw * .42, dw * .38, fill=(255, 235, 59)); E(d, bx - dw * .32, by - dw * .25, dw * .28, dw * .26, fill=(255, 235, 59))
    d.polygon([(bx - dw * .55, by - dw * .3), (bx - dw * .85, by - dw * .2), (bx - dw * .55, by - dw * .1)], fill=(255, 112, 67))
    E(d, bx - dw * .38, by - dw * .3, dw * .06, dw * .06, fill=INK)
    E(d, cx, cy + r * .04, r * 1.04, r * 1.04, fill=(80, 60, 50))
    E(d, cx, cy, r, r, fill=(255, 248, 225), outline=(93, 64, 55), width=max(4, int(r * .06)))
    for k in range(12):
        a = math.radians(k * 30 - 90); d.line([(cx + math.cos(a) * r * .8, cy + math.sin(a) * r * .8), (cx + math.cos(a) * r * .92, cy + math.sin(a) * r * .92)], fill=INK, width=max(3, int(r * .04)))
    f = ImageFont.truetype(FONT, int(r * .2))
    for k in (12, 3, 6, 9):
        a = math.radians(k * 30 - 90); x, y = cx + math.cos(a) * r * .63, cy + math.sin(a) * r * .63; t = str(k)
        w, hh = d.textsize(t, font=f) if hasattr(d, "textsize") else (r * .2, r * .2)
        d.text((x - w / 2, y - hh / 2 - r * .03), t, font=f, fill=INK)
    ha = math.radians((h % 12) * 30 + m * .5 - 90); ma = math.radians(m * 6 - 90)
    d.line([(cx, cy), (cx + math.cos(ha) * r * .5, cy + math.sin(ha) * r * .5)], fill=(229, 57, 53), width=max(6, int(r * .09)))
    d.line([(cx, cy), (cx + math.cos(ma) * r * .78, cy + math.sin(ma) * r * .78)], fill=(30, 136, 229), width=max(4, int(r * .06)))
    E(d, cx, cy, r * .07, r * .07, fill=INK)

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(129 + 126 * k), int(212 + 37 * k), int(250 - 54 * k)))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); clock(d, 256, 292, 98, 10, 10)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500); clock(d, 770, 270, 110, 3, 30)
    f1 = ImageFont.truetype(FONT, 84); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Clock", font=f1, fill=(109, 76, 65)); d.text((40, 175), "Master", font=f1, fill=INK)
    d.text((44, 300), "Learn to tell the time!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#6D4C41", "#FFEB3B", INK, SHAPES, "Clock Master mark: a clock house with a yellow bird.",
          "Clock Master", "Learn to tell the time", ["Learn to tell the time."], ["Offline", "Kids"], window_bg="#6D4C41")
    play_art()
    print("play art written")
