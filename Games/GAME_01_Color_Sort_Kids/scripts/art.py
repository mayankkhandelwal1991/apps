#!/usr/bin/env python3
"""Color Sort Kids artwork. Launcher icon via tools/brand_art.py (three glass tubes with balls);
Play icon and feature graphic drawn here in the game's own style. Original artwork."""
import os, sys, random
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

RED, BLUE, YEL, GRN, PUR, ORA = "#FF4D6D", "#3D8BFF", "#FFC233", "#2ECC71", "#A259FF", "#FF8A3D"
SHAPES = []
for i, x in enumerate((27, 46.5, 66)):
    SHAPES.append(("rrect", x, 29, x + 15, 81, 7.5, "fg"))
cols = [[RED, BLUE, RED, YEL], [BLUE, YEL, BLUE, RED], [YEL, RED, YEL, BLUE]]
for i, x in enumerate((34.5, 54, 73.5)):
    for j, c in enumerate(cols[i]):
        SHAPES.append(("circle", x, 74 - j * 11.5, 5.2, c, "B"))

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def tube(d, x, y, w, h, balls, s):
    r = w // 2
    d.rectangle([x, y, x + w, y + h - r], fill=(255, 255, 255, 90), outline=None)
    d.ellipse([x, y + h - 2 * r, x + w, y + h], fill=(255, 255, 255, 90))
    d.line([(x, y), (x, y + h - r)], fill="white", width=max(3, s // 6)); d.line([(x + w, y), (x + w, y + h - r)], fill="white", width=max(3, s // 6))
    d.arc([x, y + h - 2 * r, x + w, y + h], 0, 180, fill="white", width=max(3, s // 6))
    br = int(w * 0.38)
    for j, c in enumerate(balls):
        cy = y + h - r - j * (2 * br + s // 4); cx = x + w // 2
        d.ellipse([cx - br, cy - br, cx + br, cy + br], fill=c)
        d.ellipse([cx - br // 2, cy - br * 3 // 4, cx - br // 8, cy - br // 3], fill=(255, 255, 255, 170))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    # 512 icon
    im = grad(512, 512, "#8E5CFF", "#4A2BC2"); d = ImageDraw.Draw(im, "RGBA")
    for i, x in enumerate((112, 216, 320)):
        tube(d, x, 110, 80, 300, cols[i], 40)
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    # 1024x500 feature
    im = grad(1024, 500, "#9B6BFF", "#4A2BC2"); d = ImageDraw.Draw(im, "RGBA")
    rnd = random.Random(4)
    for _ in range(18):
        x, y, r = rnd.randint(0, 1024), rnd.randint(0, 500), rnd.randint(8, 34)
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, 30))
    sets = [[RED, RED, RED, RED], [BLUE, YEL, BLUE, GRN], [YEL, BLUE, GRN, PUR], [PUR, GRN, ORA, YEL], [ORA, PUR, ORA, BLUE]]
    for i, x in enumerate((560, 650, 740, 830, 920)):
        tube(d, x, 120 + (i % 2) * 24, 66, 270, sets[i], 30)
    f1 = ImageFont.truetype(FONT, 74); f2 = ImageFont.truetype(FONT, 34)
    d.text((60, 140), "Color Sort", font=f1, fill="white"); d.text((60, 220), "Kids", font=f1, fill="#FFD84D")
    d.text((62, 330), "150 colourful puzzles", font=f2, fill="white")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#6A3FE6", "#FFC233", "#2B2140", SHAPES, "Color Sort Kids mark: three tubes of coloured balls.",
          "Color Sort Kids", "Sort the balls", ["150 colourful puzzles."], ["Offline", "Kids"], window_bg="#6A3FE6")
    play_art()
    print("play art written")
