#!/usr/bin/env python3
"""
game_icon.py <GAME_DIR> [scale]

Makes the launcher icon from the game's illustrated Play icon (play/graphics/icon-512.png), so the icon on the
phone looks like the store icon instead of the plain vector mark:
  res/mipmap-*/ic_launcher_art.png    full-bleed adaptive background (108 dp at every density)
  res/mipmap-anydpi-v26/ic_launcher*.xml   background = the art, transparent foreground, vector monochrome kept

Launchers mask the 108 dp layer down to about 72 dp, so the art is shrunk to [scale] (default 0.80) of the layer
and the margin is filled with a blurred, full-size copy of the same art (no hard edges in any mask shape).
Also writes play/graphics/launcher-preview.png (circle, squircle and rounded-square masks) to check cropping.
"""
import os, sys
from PIL import Image, ImageDraw, ImageFilter

DENS = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
XML = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_art" />
    <foreground android:drawable="@android:color/transparent" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
"""


def layer(art, size, scale):
    base = art.resize((size, size), Image.LANCZOS).filter(ImageFilter.GaussianBlur(size / 40))
    inner = int(size * scale)
    base.paste(art.resize((inner, inner), Image.LANCZOS), ((size - inner) // 2, (size - inner) // 2))
    return base


def preview(img, out):
    s = 220; vis = int(s * 72 / 108); off = (s - vis) // 2
    crop = img.resize((s, s), Image.LANCZOS).crop((off, off, off + vis, off + vis))
    sheet = Image.new("RGB", (vis * 3 + 40, vis + 20), "white")
    for k, shape in enumerate(("circle", "squircle", "rounded")):
        m = Image.new("L", (vis, vis), 0); d = ImageDraw.Draw(m)
        if shape == "circle": d.ellipse([0, 0, vis - 1, vis - 1], fill=255)
        elif shape == "squircle": d.rounded_rectangle([0, 0, vis - 1, vis - 1], radius=vis // 3, fill=255) if hasattr(d, "rounded_rectangle") else d.ellipse([0, 0, vis - 1, vis - 1], fill=255)
        else:
            r = vis // 6
            d.rectangle([r, 0, vis - r, vis], fill=255); d.rectangle([0, r, vis, vis - r], fill=255)
            for (x, y) in ((0, 0), (vis - 2 * r, 0), (0, vis - 2 * r), (vis - 2 * r, vis - 2 * r)): d.ellipse([x, y, x + 2 * r, y + 2 * r], fill=255)
        sheet.paste(crop, (10 + k * (vis + 10), 10), m)
    sheet.save(out)


def main():
    game = os.path.abspath(sys.argv[1]); scale = float(sys.argv[2]) if len(sys.argv) > 2 else .80
    art = Image.open(os.path.join(game, "play/graphics/icon-512.png")).convert("RGB")
    res = os.path.join(game, "app/src/main/res")
    for dens, px in DENS.items():
        os.makedirs(os.path.join(res, "mipmap-" + dens), exist_ok=True)
        layer(art, px, scale).save(os.path.join(res, "mipmap-%s/ic_launcher_art.png" % dens), optimize=True)
    for n in ("ic_launcher.xml", "ic_launcher_round.xml"):
        open(os.path.join(res, "mipmap-anydpi-v26", n), "w").write(XML)
    preview(layer(art, 432, scale), os.path.join(game, "play/graphics/launcher-preview.png"))
    print("launcher icon from art:", os.path.basename(game))


if __name__ == "__main__":
    main()
