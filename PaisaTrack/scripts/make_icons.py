#!/usr/bin/env python3
"""Render the PaisaTrack mark (same geometry as res/drawable/ic_launcher_foreground.xml) to the
512x512 Play Store icon. The launcher icon itself is the adaptive vector (minSdk 26). Original artwork."""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
INDIGO, CORAL, WHITE = (47, 58, 158), (255, 122, 89), (255, 255, 255)


def rounded(d, box, r, fill):
    """rounded_rectangle for old Pillow versions."""
    (x0, y0), (x1, y1) = box
    d.rectangle([x0 + r, y0, x1 - r, y1], fill=fill)
    d.rectangle([x0, y0 + r, x1, y1 - r], fill=fill)
    for cx, cy in ((x0, y0), (x1 - 2 * r, y0), (x0, y1 - 2 * r), (x1 - 2 * r, y1 - 2 * r)):
        d.ellipse([cx, cy, cx + 2 * r, cy + 2 * r], fill=fill)


def icon(size=512):
    ss = 4; S = size * ss
    img = Image.new("RGBA", (S, S), INDIGO + (255,))
    d = ImageDraw.Draw(img)
    # Play icons are full-bleed squares (Play applies the mask). Show the central 76 of 108 units.
    v0, v = 16, 76
    k = S / v
    P = lambda x, y: ((x - v0) * k, (y - v0) * k)
    rounded(d, [P(28, 36), P(80, 76)], 7 * k, WHITE)
    rounded(d, [P(62, 49), P(84, 63)], 4 * k, CORAL)
    d.rectangle([P(70, 49), P(84, 63)], fill=CORAL)
    cx, cy = P(70, 56); r = 2.6 * k
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=WHITE)
    for x0, y0 in ((35, 58), (42, 52), (49, 45)):
        d.rectangle([P(x0, y0), P(x0 + 4, 69)], fill=INDIGO)
    return img.resize((size, size), Image.LANCZOS).convert("RGB")


if __name__ == "__main__":
    out = os.path.join(ROOT, "play/graphics/icon-512.png")
    icon().save(out, optimize=True)
    print("wrote", os.path.relpath(out, ROOT))
