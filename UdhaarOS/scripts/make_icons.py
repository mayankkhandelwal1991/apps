#!/usr/bin/env python3
"""Render the UdhaarOS mark (same geometry as res/drawable/ic_launcher_foreground.xml)
to legacy launcher PNGs and the 512x512 Play Store icon. Original artwork."""
import os, sys
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EMERALD, SAFFRON, WHITE = (15, 92, 76), (242, 154, 46), (255, 255, 255)

def bezier(p0, p1, p2, p3, n=40):
    out = []
    for i in range(n + 1):
        t = i / n; u = 1 - t
        out.append((u**3*p0[0] + 3*u*u*t*p1[0] + 3*u*t*t*p2[0] + t**3*p3[0],
                    u**3*p0[1] + 3*u*u*t*p1[1] + 3*u*t*t*p2[1] + t**3*p3[1]))
    return out

def mark(size, full_bleed=True, round_mask=False, scale_content=1.0):
    """Draw in the 108-unit adaptive-icon space at 4x supersampling."""
    ss = 4; S = size * ss
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # When not full-bleed (legacy icon), view the central 72 units like a launcher mask would.
    view0, view = (18, 72) if not full_bleed else (0, 108)
    k = S / view
    def P(x, y):
        cx, cy = 54 + (x - 54) * scale_content, 54 + (y - 54) * scale_content
        return ((cx - view0) * k, (cy - view0) * k)
    bg = Image.new("RGBA", (S, S), EMERALD + (255,))
    mask = Image.new("L", (S, S), 0)
    md = ImageDraw.Draw(mask)
    if round_mask:
        md.ellipse([0, 0, S - 1, S - 1], fill=255)
    else:
        md.rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * 0.22), fill=255) if hasattr(md, "rounded_rectangle") else md.rectangle([0, 0, S, S], fill=255)
    img.paste(bg, (0, 0), mask)
    r = 6 * k * scale_content
    # card + spine
    d.rectangle([P(38, 30), P(72, 80)], fill=WHITE)
    d.rectangle([P(66, 36), P(78, 74)], fill=WHITE)
    d.pieslice([P(66, 68), P(78, 80)], 0, 90, fill=WHITE)
    d.pieslice([P(66, 30), P(78, 42)], 270, 360, fill=WHITE)
    d.rectangle([P(72, 36), P(78, 74)], fill=WHITE)
    d.rectangle([P(36, 30), P(42, 80)], fill=SAFFRON)
    d.rectangle([P(30, 36), P(36, 74)], fill=SAFFRON)
    d.pieslice([P(30, 30), P(42, 42)], 180, 270, fill=SAFFRON)
    d.pieslice([P(30, 68), P(42, 80)], 90, 180, fill=SAFFRON)
    # rupee strokes
    w = int(4.2 * k * scale_content)
    def line(pts):
        d.line([P(*p) for p in pts], fill=EMERALD, width=w, joint="curve")
        for p in (pts[0], pts[-1]):
            x, y = P(*p); d.ellipse([x - w/2, y - w/2, x + w/2, y + w/2], fill=EMERALD)
    line([(50, 42), (70, 42)])
    line([(50, 50), (70, 50)])
    line([(50, 42), (56, 42)] + bezier((56, 42), (65, 42), (65, 58), (56, 58)) + [(51, 58), (66, 70)])
    return img.resize((size, size), Image.LANCZOS)

def main():
    res = os.path.join(ROOT, "app/src/main/res")
    for dpi, px in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        os.makedirs(f"{res}/mipmap-{dpi}", exist_ok=True)
        mark(px, full_bleed=False).save(f"{res}/mipmap-{dpi}/ic_launcher.png")
        mark(px, full_bleed=False, round_mask=True).save(f"{res}/mipmap-{dpi}/ic_launcher_round.png")
    out = os.path.join(ROOT, "play/graphics"); os.makedirs(out, exist_ok=True)
    # Play icon: 512x512, full square (Play applies its own mask), 32-bit PNG.
    icon = Image.new("RGBA", (512, 512), EMERALD + (255,))
    icon.alpha_composite(mark(512, full_bleed=False, scale_content=1.0).convert("RGBA"))
    sq = Image.new("RGB", (512, 512), EMERALD); sq.paste(icon, (0, 0), icon)
    sq.save(os.path.join(out, "icon-512.png"))
    print("icons written")

if __name__ == "__main__":
    main()
