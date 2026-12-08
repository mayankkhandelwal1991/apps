#!/usr/bin/env python3
"""Tiny Chef World artwork: a big burger with a chef hat, pizza and ice cream (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
SHAPES = [
    ("circle", 54, 46, 16, "#FFFFFF", "A"), ("circle", 40, 50, 11, "#FFFFFF", "A"), ("circle", 68, 50, 11, "#FFFFFF", "A"),
    ("poly", [(38, 54), (70, 54), (68, 64), (40, 64)], "#FFFFFF", "A"),
    ("poly", [(30, 70), (78, 70), (74, 76), (34, 76)], "#F2A541", "B"),
    ("poly", [(30, 77), (78, 77), (78, 82), (30, 82)], "#7A3E1D", "B"),
    ("poly", [(30, 83), (78, 83), (74, 90), (34, 90)], "#F2A541", "B"),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def rrect(d, box, radius, fill):
    x0, y0, x1, y1 = box; r = min(radius, (x1 - x0) / 2, (y1 - y0) / 2)
    d.rectangle([x0 + r, y0, x1 - r, y1], fill=fill); d.rectangle([x0, y0 + r, x1, y1 - r], fill=fill)
    for (cx, cy) in ((x0, y0), (x1 - 2 * r, y0), (x0, y1 - 2 * r), (x1 - 2 * r, y1 - 2 * r)): d.ellipse([cx, cy, cx + 2 * r, cy + 2 * r], fill=fill)

def burger(d, x, y, s):
    rrect(d, [x - s, y + s * .55, x + s, y + s * .9], s * .2, "#E8963A")
    rrect(d, [x - s * 1.02, y + s * .3, x + s * 1.02, y + s * .58], s * .14, "#7A3E1D")
    d.polygon([(x - s * 1.05, y + s * .3), (x + s * 1.05, y + s * .3), (x + s * .6, y + s * .48), (x + s * .3, y + s * .32), (x - s * .2, y + s * .5), (x - s * .6, y + s * .32)], fill="#FFC233")
    for k in range(7): d.ellipse([x - s * 1.05 + k * s * .3, y + s * .12, x - s * .7 + k * s * .3, y + s * .34], fill="#4CC255")
    d.chord([x - s, y - s * .75, x + s, y + s * .45], 180, 360, fill="#F2A541")
    for (dx, dy) in ((-.5, -.35), (-.1, -.55), (.35, -.4), (.6, -.15), (-.7, -.1), (.1, -.25)):
        d.ellipse([x + dx * s - s * .06, y + dy * s - s * .03, x + dx * s + s * .06, y + dy * s + s * .03], fill="#FFF3D6")
    # chef hat
    for (dx, r) in ((-.32, .26), (.32, .26), (0, .32)): d.ellipse([x + dx * s - r * s, y - s * 1.25 - r * s, x + dx * s + r * s, y - s * 1.25 + r * s], fill="white")
    d.rectangle([x - s * .42, y - s * 1.12, x + s * .42, y - s * .78], fill="white")
    # face
    for dx in (-.32, .32): d.ellipse([x + dx * s - s * .08, y - s * .2, x + dx * s + s * .08, y - s * .02], fill="#2B2140")
    d.arc([x - s * .2, y - s * .1, x + s * .2, y + s * .12], 20, 160, fill="#2B2140", width=max(2, int(s * .05)))
    for dx in (-.55, .55): d.ellipse([x + dx * s - s * .1, y - s * .08, x + dx * s + s * .1, y + s * .04], fill=(255, 120, 140, 170))

def pizza(d, x, y, r):
    d.pieslice([x - r, y - r, x + r, y + r], 200, 340, fill="#F2C46D"); d.pieslice([x - r * .88, y - r * .88, x + r * .88, y + r * .88], 200, 340, fill="#FFD95A")
    for (dx, dy) in ((-.2, -.6), (.25, -.7), (0, -.4)): d.ellipse([x + dx * r - r * .1, y + dy * r - r * .1, x + dx * r + r * .1, y + dy * r + r * .1], fill="#D8433A")

def cone(d, x, y, s):
    d.polygon([(x - s * .5, y), (x + s * .5, y), (x, y + s * 1.2)], fill="#E0A458")
    d.ellipse([x - s * .55, y - s * .9, x + s * .55, y + s * .15], fill="#FF8FB1"); d.ellipse([x - s * .45, y - s * 1.6, x + s * .45, y - s * .7], fill="#FFF1DC")
    d.ellipse([x - s * .12, y - s * 1.85, x + s * .12, y - s * 1.6], fill="#E8243C")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#FFE08A", "#FF9F45"); d = ImageDraw.Draw(im, "RGBA")
    for k in range(9): d.rectangle([k * 64, 420, k * 64 + 32, 512], fill="#FFFFFF"); d.rectangle([k * 64 + 32, 420, k * 64 + 64, 512], fill="#FF6B6B")
    burger(d, 256, 280, 150)
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#FFE9A8", "#FFB25C"); d = ImageDraw.Draw(im, "RGBA")
    for k in range(17): d.rectangle([k * 64, 430, k * 64 + 32, 500], fill="#FFFFFF"); d.rectangle([k * 64 + 32, 430, k * 64 + 64, 500], fill="#FF6B6B")
    burger(d, 770, 270, 110); pizza(d, 610, 410, 90); cone(d, 950, 330, 55)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 32)
    d.text((48, 90), "Tiny Chef", font=f1, fill="white"); d.text((48, 180), "World", font=f1, fill="#D8433A")
    d.text((50, 300), "Cook yummy orders!", font=f2, fill="#4A2A10")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#FF8A3D", "#D8433A", "#4A2A10", SHAPES, "Tiny Chef World mark: a chef hat over a burger.",
          "Tiny Chef World", "Cooking for kids", ["Burgers, pizza, ice cream."], ["Offline", "Kids"], window_bg="#FF8A3D")
    play_art()
    print("play art written")
