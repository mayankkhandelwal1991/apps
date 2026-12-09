#!/usr/bin/env python3
"""Hidden Objects Fun artwork: a magnifying glass finding a duck among toys (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont, ImageFilter

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 48, 48, 26, "#FFFFFF", "A"), ("poly", [(66, 66), (74, 62), (96, 84), (88, 92)], "#8A5530", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def star(d, x, y, r, col):
    pts = [(x + math.cos(-math.pi / 2 + i * math.pi / 5) * (r if i % 2 == 0 else r * .42), y + math.sin(-math.pi / 2 + i * math.pi / 5) * (r if i % 2 == 0 else r * .42)) for i in range(10)]
    d.polygon(pts, fill=col)

def duck(d, x, y, r):
    d.ellipse([x - r * .85, y - r * .1, x + r * .65, y + r * .8], fill="#FFD84D"); d.ellipse([x - r * .15, y - r * .8, x + r * .75, y + r * .1], fill="#FFD84D")
    d.polygon([(x + r * .68, y - r * .4), (x + r * 1.05, y - r * .28), (x + r * .68, y - r * .16)], fill="#FF8A3D"); d.ellipse([x + r * .33, y - r * .53, x + r * .49, y - r * .37], fill=INK)

def ball(d, x, y, r):
    d.ellipse([x - r, y - r, x + r, y + r], fill="#FF4D6D"); d.pieslice([x - r, y - r, x + r, y + r], -60, 60, fill="#FFC233"); d.pieslice([x - r, y - r, x + r, y + r], 120, 240, fill="#3D8BFF")

def apple(d, x, y, r):
    d.ellipse([x - r * .85, y - r * .5, x + r * .4, y + r * .8], fill="#E8333F"); d.ellipse([x - r * .4, y - r * .5, x + r * .85, y + r * .8], fill="#E8333F")
    d.line([(x, y - r * .4), (x + r * .1, y - r * .85)], fill="#7A4A24", width=max(3, int(r * .12))); d.ellipse([x + r * .1, y - r * .95, x + r * .55, y - r * .7], fill="#3CB45A")

def scene(w, h, top, bottom):
    im = grad(w, h, top, bottom).convert("RGBA"); d = ImageDraw.Draw(im)
    for yy in range(0, h, 40):
        for xx in range(0, w, 40): d.ellipse([xx + (yy // 40 % 2) * 20 - 3, yy - 3, xx + (yy // 40 % 2) * 20 + 3, yy + 3], fill=(255, 255, 255, 70))
    return im, d

def magnifier(im, cx, cy, r, inside):
    # lens: draw the inside picture enlarged, then the rim and handle
    lens = Image.new("RGBA", im.size, (0, 0, 0, 0)); ld = ImageDraw.Draw(lens)
    ld.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(220, 240, 255, 255)); inside(ld)
    mask = Image.new("L", im.size, 0); ImageDraw.Draw(mask).ellipse([cx - r, cy - r, cx + r, cy + r], fill=255)
    im.paste(lens, (0, 0), mask)
    d = ImageDraw.Draw(im)
    a = math.radians(45); hx, hy = cx + math.cos(a) * r, cy + math.sin(a) * r
    d.line([(hx, hy), (hx + r * .75, hy + r * .75)], fill="#8A5530", width=int(r * .32))
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=INK, width=int(r * .14))
    d.arc([cx - r * .7, cy - r * .7, cx + r * .4, cy + r * .4], 200, 250, fill=(255, 255, 255, 200), width=int(r * .08))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, "#FFE08A", "#FF8A3D")
    ball(d, 95, 110, 48); apple(d, 420, 95, 50); star(d, 420, 420, 52, "#FFC233"); star(d, 70, 380, 32, "#A259FF"); ball(d, 150, 455, 30)
    magnifier(im, 235, 235, 150, lambda ld: duck(ld, 225, 225, 105))
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, "#FFE9A8", "#FF9A4D")
    ball(d, 620, 90, 40); apple(d, 960, 120, 44); star(d, 940, 400, 46, "#FFC233"); star(d, 600, 420, 30, "#A259FF")
    magnifier(im, 790, 240, 140, lambda ld: duck(ld, 780, 230, 95))
    d = ImageDraw.Draw(im); f1 = ImageFont.truetype(FONT, 74); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Hidden", font=f1, fill="#D9480F"); d.text((44, 168), "Objects Fun", font=f1, fill=INK)
    d.text((46, 290), "Find hidden things in", font=f2, fill=INK); d.text((46, 332), "8 busy, happy scenes!", font=f2, fill=INK)
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#FF7A2E", "#8E6CFF", INK, SHAPES, "Hidden Objects mark: a magnifying glass.",
          "Hidden Objects Fun", "Find them all", ["Look and find."], ["Offline", "Kids"], window_bg="#FF7A2E")
    play_art()
    print("play art written")
