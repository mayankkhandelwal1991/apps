#!/usr/bin/env python3
"""clean_statusbar.py <png>...: paints over the phone's status bar (24dp) with the app colour just below it.
The USB phone (Android 9, OPPO) refuses System UI demo mode, so real notification icons would show in store shots."""
import sys
from PIL import Image, ImageDraw

for f in sys.argv[1:]:
    im = Image.open(f).convert("RGB")
    w = im.size[0]
    h = round(72 * w / 1080)  # 24dp at 480dpi
    colour = im.getpixel((min(8, w - 1), h + 2))
    ImageDraw.Draw(im).rectangle([0, 0, w, h - 1], fill=colour)
    im.save(f)
