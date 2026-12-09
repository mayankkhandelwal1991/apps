#!/usr/bin/env python3
"""Spot the Difference artwork: two little scenes side by side, one difference circled (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 34, 54, 22, "#FFFFFF", "A"), ("circle", 74, 54, 22, "#FFFFFF", "A"), ("circle", 74, 54, 10, "#FF8A3D", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def card(im, x, y, w, h, roof, sun):
    pic = grad(w, h, "#8FD8FF", "#DDF4FF"); d = ImageDraw.Draw(pic)
    d.rectangle([0, h * .58, w, h], fill="#9BE08A")
    if sun: d.ellipse([w * .72, h * .08, w * .72 + h * .22, h * .3], fill="#FFC233")
    d.rectangle([w * .2, h * .45, w * .55, h * .8], fill="#FFB25C"); d.polygon([(w * .15, h * .47), (w * .375, h * .22), (w * .6, h * .47)], fill=roof)
    d.rectangle([w * .33, h * .6, w * .42, h * .8], fill="#8A5530")
    d.ellipse([w * .66, h * .42, w * .9, h * .66], fill="#2ECC71"); d.rectangle([w * .76, h * .64, w * .8, h * .8], fill="#8A5530")
    d.ellipse([w * .06, h * .1, w * .3, h * .2], fill="white")
    mask = Image.new("L", (w, h), 0); ImageDraw.Draw(mask).rounded_rectangle([0, 0, w - 1, h - 1], radius=int(w * .1), fill=255) if hasattr(ImageDraw.ImageDraw, "rounded_rectangle") else ImageDraw.Draw(mask).rectangle([0, 0, w, h], fill=255)
    im.paste(pic, (x, y), mask)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#B5F0C8", "#1E9E8A"); d = ImageDraw.Draw(im)
    card(im, 40, 60, 432, 190, "#FF4D6D", True); card(im, 40, 270, 432, 190, "#3D8BFF", False)
    for (cx, cy, r) in [(40 + 432 * .375, 270 + 190 * .38, 62), (40 + 432 * .8, 270 + 190 * .19, 40)]:
        d.ellipse([cx - r, cy - r, cx + r, cy + r], outline="white", width=12); d.ellipse([cx - r, cy - r, cx + r, cy + r], outline="#2ECC71", width=6)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#C6F5D5", "#1E9E8A"); d = ImageDraw.Draw(im)
    card(im, 520, 40, 470, 200, "#FF4D6D", True); card(im, 520, 260, 470, 200, "#3D8BFF", False)
    cx, cy, r = 520 + 470 * .375, 260 + 200 * .38, 64
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline="white", width=12); d.ellipse([cx - r, cy - r, cx + r, cy + r], outline="#2ECC71", width=6)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Spot the", font=f1, fill="white"); d.text((44, 168), "Difference", font=f1, fill=INK)
    d.text((46, 290), "Two pictures, little", font=f2, fill=INK); d.text((46, 332), "changes. Find them all!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#14A38B", "#FF8A3D", INK, SHAPES, "Spot the Difference mark: two circles, one different.",
          "Spot the Difference", "Find what changed", ["Look closely."], ["Offline", "Kids"], window_bg="#14A38B")
    play_art()
    print("play art written")
