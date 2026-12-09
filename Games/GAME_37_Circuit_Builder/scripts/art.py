#!/usr/bin/env python3
"""Circuit Builder artwork: a battery wired in a loop to a glowing light bulb, on a green circuit board (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"; COPPER = (224, 138, 60); DARK = (59, 51, 85)
SHAPES = [("poly", [(20, 40), (40, 40), (40, 70), (20, 70)], "#FFB300", "B"), ("poly", [(56, 26), (80, 26), (80, 50), (56, 50)], "#FFEB3B", "L")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)
def RR(d, box, r, **k):
    if hasattr(d, "rounded_rectangle"): d.rounded_rectangle(box, radius=r, **k)
    else: d.rectangle(box, **k)

def wire(d, pts, s):
    d.line(pts, fill=DARK, width=int(s * .22), joint="curve"); d.line(pts, fill=COPPER, width=int(s * .12), joint="curve")
    for p in pts: E(d, p[0], p[1], s * .1, s * .1, fill=COPPER)

def battery(d, x, y, s):
    RR(d, [x - s * .35, y - s, x + s * .35, y + s], int(s * .12), fill=(38, 50, 56))
    RR(d, [x - s * .35, y - s, x + s * .35, y - s * .1], int(s * .12), fill=(255, 179, 0))
    d.rectangle([x - s * .14, y - s * 1.12, x + s * .14, y - s], fill=(144, 164, 174))
    w = max(3, int(s * .07))
    d.line([(x - s * .15, y - s * .55), (x + s * .15, y - s * .55)], fill="white", width=w); d.line([(x, y - s * .7), (x, y - s * .4)], fill="white", width=w)
    d.line([(x - s * .15, y + s * .5), (x + s * .15, y + s * .5)], fill="white", width=w)

def bulb(d, x, y, s):
    for k in range(12):
        a = k * math.pi / 6; d.line([(x + math.cos(a) * s * .75, y + math.sin(a) * s * .75), (x + math.cos(a) * s * 1.05, y + math.sin(a) * s * 1.05)], fill=(255, 224, 130), width=max(3, int(s * .07)))
    for r, c in ((s * .7, (255, 249, 196)), (s * .55, (255, 241, 118)), (s * .45, (255, 235, 59))): E(d, x, y, r, r, fill=c)
    RR(d, [x - s * .22, y + s * .4, x + s * .22, y + s * .75], int(s * .06), fill=(144, 164, 174))
    d.line([(x - s * .15, y + s * .05), (x - s * .05, y - s * .12), (x + s * .05, y + s * .05), (x + s * .15, y - s * .12)], fill=(255, 111, 0), width=max(3, int(s * .06)))
    E(d, x - s * .2, y - s * .2, s * .08, s * .12, fill="white")

def board(w, h, box):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(26 + 21 * k), int(35 + 27 * k), int(64 + 43 * k)))
    RR(d, box, 30, fill=(46, 125, 91))
    x1, y1, x2, y2 = box
    for x in range(int(x1) + 30, int(x2) - 10, 40):
        for y in range(int(y1) + 30, int(y2) - 10, 40): E(d, x, y, 3, 3, fill=(36, 100, 72))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = board(512, 512, [40, 40, 472, 472])
    s = 60
    wire(d, [(165, 160), (165, 135), (370, 135), (370, 230)], s)
    wire(d, [(165, 350), (165, 385), (370, 385), (370, 300)], s)
    battery(d, 165, 255, 95); bulb(d, 365, 265, 85)
    for k in range(8):
        t = k / 8; pts = [(150, 150), (150, 100), (380, 100), (380, 230)]
        x = 165 + (370 - 165) * t; E(d, x, 135, 8, 8, fill=(255, 245, 157))
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = board(1024, 500, [560, 30, 994, 470])
    wire(d, [(680, 140), (680, 90), (900, 90), (900, 210)], s)
    wire(d, [(680, 350), (680, 410), (900, 410), (900, 290)], s)
    battery(d, 680, 245, 105); bulb(d, 890, 255, 90)
    f1 = ImageFont.truetype(FONT, 78); f2 = ImageFont.truetype(FONT, 30)
    d.text((40, 90), "Circuit", font=f1, fill=(255, 235, 59)); d.text((40, 180), "Builder", font=f1, fill="white")
    d.text((44, 300), "Turn the wires, light the bulb!", font=f2, fill=(200, 210, 255))
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1A2340", "#FFEB3B", INK, SHAPES, "Circuit Builder mark: a battery bar and a lit square.",
          "Circuit Builder", "Turn the wires, light the bulb", ["Turn the wires, light the bulb."], ["Offline", "Kids"], window_bg="#1A2340")
    play_art()
    print("play art written")
