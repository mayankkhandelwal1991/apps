#!/usr/bin/env python3
"""Dino Dig artwork: a friendly green dinosaur looking at fossil bones in a dig site, with a brush (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"; BONE = (245, 235, 221); BLINE = (168, 145, 111)
SHAPES = [("poly", [(20, 50), (46, 50), (46, 76), (20, 76)], "#8A4B12", "D"), ("poly", [(54, 30), (80, 30), (80, 56), (54, 56)], "#6B8E23", "R")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def bg(w, h, ground):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        if y < ground: k = y / ground; c = (int(255 - 20 * k), int(224 - 40 * k), int(163 - 60 * k))
        else: k = (y - ground) / (h - ground); c = (int(199 - 60 * k), int(154 - 64 * k), int(99 - 53 * k))
        d.line([(0, y), (w, y)], fill=c)
    for i in range(3): d.line([(0, ground + 40 + i * 60), (w, ground + 40 + i * 60)], fill=(150, 100, 55), width=3)
    return im, d

def bone(d, x1, y1, x2, y2, s):
    d.line([(x1, y1), (x2, y2)], fill=BONE, width=int(s))
    for x, y in ((x1, y1), (x2, y2)):
        for o in (-1, 1): E(d, x + o * s * .35, y + o * s * .35, s * .55, s * .55, fill=BONE, outline=BLINE, width=2)

def skull(d, cx, cy, s):
    d.polygon([(cx - s, cy), (cx - s * .6, cy - s * .55), (cx + s * .5, cy - s * .65), (cx + s * 1.1, cy - s * .2), (cx + s * 1.1, cy + s * .25), (cx - s * .8, cy + s * .3)], fill=BONE, outline=BLINE)
    E(d, cx - s * .2, cy - s * .2, s * .18, s * .18, fill=(109, 90, 68))
    for k in range(5): x = cx - s * .1 + k * s * .22; d.polygon([(x, cy + s * .28), (x + s * .08, cy + s * .48), (x + s * .16, cy + s * .28)], fill="white")

def dino(d, cx, cy, s):
    """A friendly long-necked green dinosaur peeking in from the right."""
    G = (111, 168, 70); G2 = (88, 140, 52); B = (197, 216, 109)
    d.line([(cx + s * 1.2, cy + s * 2.2), (cx + s * .55, cy + s * .2)], fill=G, width=int(s * .75))
    E(d, cx, cy, s * .85, s * .62, fill=G)
    E(d, cx - s * .55, cy + s * .12, s * .45, s * .3, fill=G)
    E(d, cx - s * .3, cy + s * .3, s * .55, s * .12, fill=B)
    for k in range(4): E(d, cx + s * (.6 + k * .18), cy + s * (.5 + k * .45), s * .12, s * .1, fill=G2)
    E(d, cx + s * .05, cy - s * .2, s * .2, s * .22, fill="white"); E(d, cx + s * .0, cy - s * .18, s * .1, s * .12, fill=INK); E(d, cx - s * .03, cy - s * .24, s * .04, s * .04, fill="white")
    E(d, cx - s * .85, cy + s * .05, s * .05, s * .04, fill=G2)
    d.arc([cx - s * .9, cy - s * .05, cx - s * .2, cy + s * .4], 30, 120, fill=INK, width=max(3, int(s * .06)))
    E(d, cx - s * .3, cy + s * .22, s * .12, s * .07, fill=(255, 138, 128))

def brush(d, x, y, s):
    d.line([(x, y), (x + s * 1.2, y - s * 1.2)], fill="#8D6E63", width=int(s * .22))
    d.rounded_rectangle([x - s * .45, y - s * .1, x + s * .45, y + s * .35], radius=int(s * .1), fill="#FFB74D") if hasattr(d, "rounded_rectangle") else d.rectangle([x - s * .45, y - s * .1, x + s * .45, y + s * .35], fill="#FFB74D")
    for k in range(6): d.line([(x - s * .4 + k * s * .16, y + s * .35), (x - s * .4 + k * s * .16, y + s * .6)], fill="#5D4037", width=3)

def scene(w, h, ground, ox, oy, s):
    im, d = bg(w, h, ground)
    skull(d, ox, oy, s)
    bone(d, ox - s * 1.6, oy + s * 1.2, ox - s * .2, oy + s * 1.5, s * .28)
    bone(d, ox + s * .3, oy + s * 1.1, ox + s * 1.4, oy + s * .8, s * .25)
    for k in range(5): d.arc([ox - s * 1.5 + k * s * .3, oy - s * 1.9 + s * 2.6, ox - s * 1.2 + k * s * .3, oy - s * 1.2 + s * 2.6], 200, 340, fill=BONE, width=int(s * .12))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 250, 200, 330, 66)
    dino(d, 330, 165, 100); brush(d, 320, 390, 62)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 250, 690, 350, 70)
    dino(d, 880, 150, 120); brush(d, 560, 330, 60)
    f1 = ImageFont.truetype(FONT, 88); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 60), "Dino Dig", font=f1, fill=INK)
    d.text((48, 170), "Dig up bones,", font=f2, fill=INK); d.text((48, 210), "build a dinosaur!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#8A4B12", "#6B8E23", INK, SHAPES, "Dino Dig mark: a soil square and a green square.",
          "Dino Dig", "Dig up bones, build a dinosaur", ["Dig up bones, build a dinosaur."], ["Offline", "Kids"], window_bg="#8A4B12")
    play_art()
    print("play art written")
