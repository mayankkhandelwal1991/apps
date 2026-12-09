#!/usr/bin/env python3
"""Word Builder artwork: a cartoon cat face over three letter tiles C-A-T, the last tile dropping in (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(24, 50), (48, 50), (48, 74), (24, 74)], "#FFFFFF", "A"), ("poly", [(54, 40), (78, 40), (78, 64), (54, 64)], "#FFD54F", "B")]

def E(d, cx, cy, rx, ry, fill, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill, **k)

def rr(d, box, r, fill):
    if hasattr(d, "rounded_rectangle"): d.rounded_rectangle(box, radius=r, fill=fill)
    else: d.rectangle(box, fill=fill)

def cat(d, cx, cy, r):
    for sx in (-1, 1):
        d.polygon([(cx + sx * r * .85, cy - r * .3), (cx + sx * r * .75, cy - r * 1.15), (cx + sx * r * .2, cy - r * .8)], fill="#FFA94D")
        d.polygon([(cx + sx * r * .72, cy - r * .45), (cx + sx * r * .68, cy - r * .95), (cx + sx * r * .35, cy - r * .75)], fill="#FFC9D6")
    E(d, cx, cy, r, r * .88, "#FFA94D")
    for sx in (-1, 1): E(d, cx + sx * r * .38, cy - r * .1, r * .13, r * .16, INK); E(d, cx + sx * r * .34, cy - r * .16, r * .05, r * .05, "white")
    d.polygon([(cx - r * .1, cy + r * .15), (cx + r * .1, cy + r * .15), (cx, cy + r * .27)], fill="#FF6B81")
    d.arc([cx - r * .22, cy + r * .2, cx, cy + r * .42], 0, 160, fill=INK, width=max(2, int(r * .05)))
    d.arc([cx, cy + r * .2, cx + r * .22, cy + r * .42], 20, 180, fill=INK, width=max(2, int(r * .05)))
    for sx in (-1, 1):
        for k in (-1, 0, 1): d.line([(cx + sx * r * .45, cy + r * .25 + k * r * .08), (cx + sx * r * 1.05, cy + r * .2 + k * r * .16)], fill=INK, width=max(2, int(r * .025)))

def tiles(d, x, y, s, f, drop):
    for i, (ch, col) in enumerate(zip("CAT", ["#FF6B81", "#FFB82E", "#3D8BFF"])):
        yy = y - (drop if i == 2 else 0)
        rr(d, [x + i * s * 1.12, yy, x + i * s * 1.12 + s, yy + s], int(s * .22), col)
        tw, th = d.textsize(ch, font=f); ox, oy = f.getoffset(ch)
        d.text((x + i * s * 1.12 + (s - tw - ox) / 2, yy + (s - th - oy) / 2), ch, font=f, fill="white")

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(143 - 96 * k), int(227 - 59 * k), int(200 - 62 * k)))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); cat(d, 256, 190, 120); tiles(d, 90, 330, 100, ImageFont.truetype(FONT, 64), 40)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500); cat(d, 790, 170, 105); tiles(d, 625, 300, 100, ImageFont.truetype(FONT, 64), 34)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Word", font=f1, fill="white"); d.text((44, 172), "Builder", font=f1, fill=INK)
    d.text((46, 290), "Spell what you see!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1F9C7E", "#FF6B81", INK, SHAPES, "Word Builder mark: two letter tiles.",
          "Word Builder", "Spell what you see", ["Spell what you see."], ["Offline", "Kids"], window_bg="#1F9C7E")
    play_art()
    print("play art written")
