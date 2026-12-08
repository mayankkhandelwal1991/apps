#!/usr/bin/env python3
"""Jigsaw Puzzle Kids artwork: four bright jigsaw pieces, one lifting into place (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont, ImageFilter

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [
    ("poly", [(22, 22), (52, 22), (52, 52), (22, 52)], "#FF4D6D", "A"), ("poly", [(56, 22), (86, 22), (86, 52), (56, 52)], "#FFC233", "A"),
    ("poly", [(22, 56), (52, 56), (52, 86), (22, 86)], "#3D8BFF", "B"), ("poly", [(60, 60), (90, 60), (90, 90), (60, 90)], "#2ECC71", "B"),
    ("circle", 52, 37, 6, "#FFC233", None), ("circle", 37, 54, 6, "#3D8BFF", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def piece_mask(s, edges):
    """edges = (top, right, bottom, left): 1 knob out, -1 hole in, 0 flat. Square of side s inside a 1.6 s canvas."""
    W = int(s * 1.6); o = s * .3; r = s * .17
    m = Image.new("L", (W, W), 0); d = ImageDraw.Draw(m)
    d.rectangle([o, o, o + s, o + s], fill=255)
    cs = [(o + s / 2, o), (o + s, o + s / 2), (o + s / 2, o + s), (o, o + s / 2)]
    out = [(0, -1), (1, 0), (0, 1), (-1, 0)]
    for (cx, cy), (nx, ny), e in zip(cs, out, edges):
        if e == 0: continue
        x, y = cx + nx * r * .75 * e, cy + ny * r * .75 * e
        d.ellipse([x - r, y - r, x + r, y + r], fill=255 if e > 0 else 0)
    return m

def piece(im, x, y, s, col, edges, face=False, shadow=True):
    m = piece_mask(s, edges); W = m.size[0]; ox, oy = int(x - W / 2), int(y - W / 2)
    if shadow:
        sh = Image.new("RGBA", (W, W), (40, 20, 60, 0)); sh.putalpha(m.filter(ImageFilter.GaussianBlur(s * .05)).point(lambda v: v * 90 // 255))
        im.paste(sh, (ox + int(s * .04), oy + int(s * .07)), sh)
    border = m.filter(ImageFilter.MaxFilter(max(3, int(s * .05)) | 1))
    im.paste(Image.new("RGB", (W, W), "white"), (ox, oy), border)
    im.paste(Image.new("RGB", (W, W), col), (ox, oy), m)
    hl = Image.new("RGBA", (W, W), (255, 255, 255, 0)); ImageDraw.Draw(hl).ellipse([W * .25, W * .22, W * .55, W * .4], fill=(255, 255, 255, 70))
    im.paste(hl, (ox, oy), Image.composite(hl, Image.new("RGBA", (W, W), (0, 0, 0, 0)), m))
    if face:
        d = ImageDraw.Draw(im)
        for dx in (-.17, .17): d.ellipse([x + dx * s - s * .06, y - s * .1, x + dx * s + s * .06, y + s * .04], fill=INK)
        d.arc([x - s * .16, y - s * .04, x + s * .16, y + s * .2], 20, 160, fill=INK, width=max(3, int(s * .04)))
        for dx in (-.3, .3): d.ellipse([x + dx * s - s * .07, y + s * .04, x + dx * s + s * .07, y + s * .12], fill="#FF8FB1")

def sparkle(d, x, y, r):
    d.polygon([(x, y - r), (x + r * .25, y - r * .25), (x + r, y), (x + r * .25, y + r * .25), (x, y + r), (x - r * .25, y + r * .25), (x - r, y), (x - r * .25, y - r * .25)], fill="white")

def cluster(im, cx, cy, s, lift):
    piece(im, cx - s / 2, cy - s / 2, s, "#FF4D6D", (0, 1, -1, 0))
    piece(im, cx + s / 2, cy - s / 2, s, "#FFC233", (0, 0, 1, -1), face=True)
    piece(im, cx - s / 2, cy + s / 2, s, "#3D8BFF", (1, -1, 0, 0))
    piece(im, cx + s / 2 + lift, cy + s / 2 + lift, s, "#2ECC71", (-1, 0, 0, 1))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#8FF0D8", "#1E9E8A"); d = ImageDraw.Draw(im, "RGBA")
    for k in range(7): d.ellipse([k * 80 - 20, 440 - (k % 2) * 20, k * 80 + 60, 520], fill=(255, 255, 255, 40))
    cluster(im, 240, 236, 150, 40)
    d = ImageDraw.Draw(im, "RGBA"); sparkle(d, 420, 400, 26); sparkle(d, 395, 330, 13); sparkle(d, 90, 90, 18)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#A8F5E2", "#3DBFA6"); d = ImageDraw.Draw(im, "RGBA")
    cluster(im, 790, 235, 120, 34); d = ImageDraw.Draw(im, "RGBA"); sparkle(d, 945, 380, 22); sparkle(d, 640, 90, 14)
    f1 = ImageFont.truetype(FONT, 72); f2 = ImageFont.truetype(FONT, 30)
    d.text((48, 80), "Jigsaw", font=f1, fill="white"); d.text((48, 165), "Puzzle Kids", font=f1, fill=INK)
    d.text((50, 285), "12 happy pictures,", font=f2, fill=INK); d.text((50, 327), "4 to 20 pieces", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1EAE98", "#FF4D6D", INK, SHAPES, "Jigsaw Puzzle Kids mark: four jigsaw pieces.",
          "Jigsaw Puzzle Kids", "Puzzles for kids", ["Drag and snap."], ["Offline", "Kids"], window_bg="#1EAE98")
    play_art()
    print("play art written")
