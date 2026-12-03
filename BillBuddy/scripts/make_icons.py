#!/usr/bin/env python3
"""Render the BillBuddy mark (same geometry as res/drawable/ic_launcher_foreground.xml) to the
512x512 Play Store icon. The launcher icon itself is the adaptive vector (minSdk 26). Original artwork."""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEAL, AMBER, WHITE, INK = (0, 105, 92), (255, 179, 0), (255, 255, 255), (0, 53, 47)


def rounded(d, box, r, fill):
    """rounded_rectangle for old Pillow versions."""
    (x0, y0), (x1, y1) = box
    d.rectangle([x0 + r, y0, x1 - r, y1], fill=fill)
    d.rectangle([x0, y0 + r, x1, y1 - r], fill=fill)
    for cx, cy in ((x0, y0), (x1 - 2 * r, y0), (x0, y1 - 2 * r), (x1 - 2 * r, y1 - 2 * r)):
        d.ellipse([cx, cy, cx + 2 * r, cy + 2 * r], fill=fill)


def icon(size=512):
    ss = 4; S = size * ss
    img = Image.new("RGBA", (S, S), TEAL + (255,))
    d = ImageDraw.Draw(img)
    # Play icons are full-bleed squares (Play applies the mask). Show the central 76 of 108 units.
    v0, v = 16, 76
    k = S / v
    P = lambda x, y: ((x - v0) * k, (y - v0) * k)
    # Receipt: rounded top, zig-zag bottom.
    rounded(d, [P(34, 29), P(66, 45)], 4 * k, WHITE)
    zig = [P(34, 35), P(66, 35), P(66, 77)]
    for i, x in enumerate(range(62, 33, -4)):
        zig.append(P(x, 73 if i % 2 == 0 else 77))
    d.polygon(zig, fill=WHITE)
    for x1, y in ((58, 38), (55, 47), (52, 56)):
        d.rectangle([P(40, y), P(x1, y + 4)], fill=TEAL)
    # Amber reminder badge with a bell.
    for r, col in ((14.5, TEAL), (12, AMBER)):
        cx, cy = P(70, 44); rr = r * k
        d.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], fill=col)
    d.ellipse([P(65.2, 36.5), P(74.8, 46.1)], fill=INK)
    d.rectangle([P(65.2, 41.8), P(74.8, 45.4)], fill=INK)
    d.polygon([P(65.2, 45.4), P(74.8, 45.4), P(76.5, 47.6), P(63.5, 47.6)], fill=INK)
    d.pieslice([P(68.2, 47.2), P(71.8, 50.8)], 0, 180, fill=INK)
    return img.resize((size, size), Image.LANCZOS).convert("RGB")


if __name__ == "__main__":
    out = os.path.join(ROOT, "play/graphics/icon-512.png")
    icon().save(out, optimize=True)
    print("wrote", os.path.relpath(out, ROOT))
