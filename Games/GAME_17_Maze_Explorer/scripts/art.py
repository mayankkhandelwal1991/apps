#!/usr/bin/env python3
"""Maze Explorer artwork: a hedge maze with a mouse, a trail and the cheese (original)."""
import os, sys, random
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 20), (88, 20), (88, 30), (30, 30), (30, 88), (20, 88)], "#FFFFFF", "A"), ("circle", 62, 62, 12, "#FFD54F", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def maze(cols, rows, seed):
    r = random.Random(seed); opened = set(); seen = {(0, 0)}; st = [(0, 0)]
    while st:
        c, w = st[-1]; nb = [(c + dc, w + dr) for dc, dr in ((0, -1), (1, 0), (0, 1), (-1, 0)) if 0 <= c + dc < cols and 0 <= w + dr < rows and (c + dc, w + dr) not in seen]
        if not nb: st.pop(); continue
        n = r.choice(nb); opened.add(frozenset([(c, w), n])); seen.add(n); st.append(n)
    return opened

def draw_maze(d, x0, y0, cell, cols, rows, opened, col, width):
    for y in range(rows):
        for x in range(cols):
            X, Y = x0 + x * cell, y0 + y * cell
            if y == 0 or frozenset([(x, y), (x, y - 1)]) not in opened: d.line([(X, Y), (X + cell, Y)], fill=col, width=width)
            if x == 0 or frozenset([(x, y), (x - 1, y)]) not in opened: d.line([(X, Y), (X, Y + cell)], fill=col, width=width)
    d.line([(x0, y0 + rows * cell), (x0 + cols * cell, y0 + rows * cell)], fill=col, width=width); d.line([(x0 + cols * cell, y0), (x0 + cols * cell, y0 + rows * cell)], fill=col, width=width)
    for y in range(rows + 1):
        for x in range(cols + 1): d.ellipse([x0 + x * cell - width / 2, y0 + y * cell - width / 2, x0 + x * cell + width / 2, y0 + y * cell + width / 2], fill=col)

def mouse(d, x, y, r):
    d.ellipse([x - r * .9, y - r * 1.05, x - r * .1, y - r * .25], fill="#B9B3C9"); d.ellipse([x - r * .7, y - r * .85, x - r * .3, y - r * .45], fill="#FFB3C7")
    d.ellipse([x - r * .85, y - r * .6, x + r * .85, y + r * .7], fill="#B9B3C9"); d.ellipse([x + r * .72, y - r * .1, x + r * .98, y + r * .16], fill="#FF8FB1")
    d.ellipse([x + r * .25, y - r * .35, x + r * .45, y - r * .15], fill=INK); d.line([(x - r * .8, y + r * .3), (x - r * 1.3, y + r * .05)], fill="#FF8FB1", width=max(3, int(r * .1)))

def cheese(d, x, y, r):
    d.polygon([(x - r, y + r * .6), (x + r, y + r * .6), (x + r, y - r * .3), (x - r, y + r * .15)], fill="#FFD54F")
    for cx, cy in ((-.4, .3), (.35, .15), (.65, .4)): d.ellipse([x + (cx - .12) * r, y + (cy - .12) * r, x + (cx + .12) * r, y + (cy + .12) * r], fill="#F2B630")

def scene(w, h, x0, y0, cell, cols, rows, seed):
    im = grad(w, h, "#C8F09A", "#3E9E4F"); d = ImageDraw.Draw(im)
    d.rectangle([x0, y0, x0 + cols * cell, y0 + rows * cell], fill="#F3E3C3")
    opened = maze(cols, rows, seed)
    for k in range(cols):
        d.ellipse([x0 + (k + .5) * cell - cell * .08, y0 + .5 * cell - cell * .08, x0 + (k + .5) * cell + cell * .08, y0 + .5 * cell + cell * .08], fill="white") if k < 2 else None
    draw_maze(d, x0, y0, cell, cols, rows, opened, "#3CB45A", int(cell * .17))
    mouse(d, x0 + .5 * cell, y0 + .5 * cell, cell * .4); cheese(d, x0 + (cols - .5) * cell, y0 + (rows - .5) * cell, cell * .4)
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 56, 56, 100, 4, 4, 3)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 600, 40, 70, 6, 6, 11)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Maze", font=f1, fill="white"); d.text((44, 170), "Explorer", font=f1, fill=INK)
    d.text((46, 290), "Help 5 animal friends", font=f2, fill=INK); d.text((46, 332), "find their way home!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#43A84F", "#FFB300", INK, SHAPES, "Maze Explorer mark: a maze corner and a coin.",
          "Maze Explorer", "Find the way", ["Find the way home."], ["Offline", "Kids"], window_bg="#43A84F")
    play_art()
    print("play art written")
