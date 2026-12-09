#!/usr/bin/env python3
"""Water Cycle Story artwork: smiling sun, sea with rising vapour, a rain cloud over a snowy mountain, a river (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 26), (44, 26), (44, 50), (20, 50)], "#FFB300", "S"), ("poly", [(54, 50), (78, 50), (78, 74), (54, 74)], "#0288D1", "W")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def sun(d, x, y, s):
    for k in range(12):
        a = k * math.pi / 6; d.line([(x + math.cos(a) * s * 1.2, y + math.sin(a) * s * 1.2), (x + math.cos(a) * s * 1.6, y + math.sin(a) * s * 1.6)], fill=(255, 179, 0), width=max(4, int(s * .15)))
    E(d, x, y, s, s, fill=(255, 213, 79))
    E(d, x - s * .3, y - s * .1, s * .09, s * .1, fill=INK); E(d, x + s * .3, y - s * .1, s * .09, s * .1, fill=INK)
    d.arc([x - s * .35, y - s * .15, x + s * .35, y + s * .45], 20, 160, fill=INK, width=max(3, int(s * .08)))

def cloud(d, x, y, s, col):
    for dx, dy, r in ((-1, .1, .7), (0, -.25, 1), (1, .05, .75), (-.5, .3, .7), (.55, .3, .7)): E(d, x + dx * s * .9, y + dy * s, s * r, s * r, fill=col)
    E(d, x - s * .3, y, s * .07, s * .08, fill=INK); E(d, x + s * .3, y, s * .07, s * .08, fill=INK)
    d.arc([x - s * .25, y + s * .05, x + s * .25, y + s * .4], 20, 160, fill=INK, width=max(3, int(s * .06)))

def scene(w, h, ox, sc):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(129 + 96 * k), int(212 + 33 * k), int(250 + 4 * k)))
    X = lambda f: ox + f * sc; Y = lambda f: f * h
    d.polygon([(X(.48), Y(.8)), (X(.78), Y(.3)), (X(.9), Y(.45)), (X(1.05), Y(.36)), (X(1.05), Y(.8))], fill=(121, 85, 72))
    d.polygon([(X(.7), Y(.43)), (X(.78), Y(.3)), (X(.84), Y(.38)), (X(.79), Y(.41)), (X(.75), Y(.38))], fill="white")
    d.rectangle([0, Y(.78), w, h], fill=(139, 195, 74))
    d.polygon([(0, Y(.76)), (X(.42), Y(.76)), (X(.48), h), (0, h)], fill=(2, 136, 209))
    d.line([(X(.66), Y(.78)), (X(.6), Y(.86)), (X(.66), Y(.92)), (X(.56), Y(1))], fill=(79, 195, 247), width=int(sc * .04))
    for k in range(3):
        x = X(.1 + k * .12)
        pts = [(x + math.sin(j / 3) * sc * .02, Y(.72 - j * .025)) for j in range(9)]
        d.line(pts, fill="white", width=max(4, int(sc * .014)))
        tx, ty = pts[-1]; d.polygon([(tx - sc * .025, ty + sc * .01), (tx + sc * .025, ty + sc * .01), (tx, ty - sc * .03)], fill="white")
    return im, d, X, Y

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d, X, Y = scene(512, 512, 0, 512)
    sun(d, X(.25), Y(.24), 44)
    for k in range(5): x = X(.55 + k * .05); d.line([(x, Y(.36)), (x - 6, Y(.46))], fill=(41, 182, 246), width=7)
    cloud(d, X(.64), Y(.27), 50, (176, 190, 197))
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d, X, Y = scene(1024, 500, 500, 524)
    sun(d, X(.22), Y(.2), 44)
    for k in range(7): x = X(.6 + k * .045); d.line([(x, Y(.36)), (x - 6, Y(.46))], fill=(41, 182, 246), width=6)
    cloud(d, X(.7), Y(.24), 58, (176, 190, 197))
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d.text((40, 70), "Water Cycle", font=f1, fill=(2, 119, 189)); d.text((40, 160), "Story", font=f1, fill=INK)
    d.text((44, 290), "Sun, cloud, rain, river:", font=f2, fill=INK); d.text((44, 330), "make it go round!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#0277BD", "#FFB300", INK, SHAPES, "Water Cycle Story mark: a sun square and a water square.",
          "Water Cycle Story", "Make the water cycle go round", ["Make the water cycle go round."], ["Offline", "Kids"], window_bg="#0277BD")
    play_art()
    print("play art written")
