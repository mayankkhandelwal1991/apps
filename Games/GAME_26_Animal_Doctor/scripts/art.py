#!/usr/bin/env python3
"""Animal Doctor artwork: a puppy with a plaster on its head and a stethoscope, on a mint background (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 48, 52, 22, "#FFFFFF", "A"), ("poly", [(66, 30), (74, 30), (74, 38), (82, 38), (82, 46), (74, 46), (74, 54), (66, 54), (66, 46), (58, 46), (58, 38), (66, 38)], "#FF6B81", "B")]

def E(d, cx, cy, rx, ry, fill, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill, **k)

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def puppy(d, cx, cy, r):
    fur, ear = "#E0A96D", "#9A6A45"
    for s in (-1, 1): E(d, cx + s * r * .85, cy + r * .05, r * .3, r * .62, ear)
    E(d, cx, cy, r, r, fur)
    E(d, cx, cy + r * .4, r * .45, r * .32, "#F3CFA0")
    for s in (-1, 1):
        d.arc([cx + s * r * .38 - r * .15, cy - r * .2, cx + s * r * .38 + r * .15, cy + r * .05], 200, 340, fill=INK, width=max(3, int(r * .07)))
        E(d, cx + s * r * .62, cy + r * .2, r * .14, r * .1, "#FF9AAE")
    E(d, cx, cy + r * .2, r * .12, r * .08, INK)
    d.arc([cx - r * .2, cy + r * .22, cx + r * .2, cy + r * .5], 20, 160, fill=INK, width=max(3, int(r * .06)))
    # plaster on the head
    pl = Image.new("RGBA", (int(r * .9), int(r * .3)), (0, 0, 0, 0)); pd = ImageDraw.Draw(pl)
    pd.rounded_rectangle([0, 0, pl.width - 1, pl.height - 1], radius=int(r * .15), fill="#FFD6A5") if hasattr(pd, "rounded_rectangle") else pd.rectangle([0, 0, pl.width - 1, pl.height - 1], fill="#FFD6A5")
    pd.rectangle([pl.width * .38, 0, pl.width * .62, pl.height - 1], fill="#F0B27A")
    return pl.rotate(25, expand=True)

def icon(size, bg=True):
    im = grad(size, size, "#A8E6E0", "#2BAE9F"); d = ImageDraw.Draw(im)
    s = size / 512
    # stethoscope tube around the neck
    d.arc([130 * s, 250 * s, 382 * s, 470 * s], 0, 180, fill="#3D8BFF", width=int(16 * s))
    pl = puppy(d, 256 * s, 250 * s, 150 * s)
    im.paste(pl, (int(250 * s), int(105 * s)), pl)
    E(d, 382 * s, 360 * s, 30 * s, 30 * s, "#C0C4D6"); E(d, 382 * s, 360 * s, 16 * s, 16 * s, "#8A8FA8")
    d.line([(382 * s, 360 * s), (382 * s, 330 * s)], fill="#3D8BFF", width=int(14 * s))
    # red cross badge
    cx, cy, a, b = 372 * s, 132 * s, 17 * s, 48 * s
    E(d, cx, cy, 46 * s, 46 * s, "white"); d.rectangle([cx - a, cy - b * .7, cx + a, cy + b * .7], fill="#FF6B81"); d.rectangle([cx - b * .7, cy - a, cx + b * .7, cy + a], fill="#FF6B81")
    return im

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    icon(512).save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#A8E6E0", "#2BAE9F"); d = ImageDraw.Draw(im)
    ic = icon(460); m = Image.new("L", (460, 460), 0); ImageDraw.Draw(m).ellipse([0, 0, 459, 459], fill=255)
    im.paste(ic, (540, 20), m)
    f1 = ImageFont.truetype(FONT, 78); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 90), "Animal", font=f1, fill="white"); d.text((44, 180), "Doctor", font=f1, fill=INK)
    d.text((46, 300), "Clean, bandage, medicine:", font=f2, fill="white"); d.text((46, 342), "make them all better!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1E9E90", "#FF6B81", INK, SHAPES, "Animal Doctor mark: a face and a first-aid cross.",
          "Animal Doctor", "Make them all better", ["Make them all better."], ["Offline", "Kids"], window_bg="#1E9E90")
    play_art()
    print("play art written")
