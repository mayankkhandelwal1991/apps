#!/usr/bin/env python3
"""Collects everything Play Console asks for into one folder per app, for a by-hand upload:

    ~/PlayUpload/<App>/app-release.aab, icon-512.png, feature-1024x500.png, screenshots/, PLAY_CONSOLE.txt

PLAY_CONSOLE.txt lists every field in the order Play Console shows them, ready to copy.
Usage: python3 tools/play_upload_kit.py App [App ...]   (run from the repo root; bundles must be built)
"""
import pathlib, shutil, sys

PAGES = "https://mayankkhandelwal1991.github.io/apps"
OUT = pathlib.Path.home() / "PlayUpload"


def read(p):
    return p.read_text(encoding="utf-8").strip() if p.exists() else "(missing)"


def kit(app):
    a = pathlib.Path(app)
    o = OUT / app
    (o / "screenshots").mkdir(parents=True, exist_ok=True)
    aab = a / "app/build/outputs/bundle/release/app-release.aab"
    missing = []
    for src, dst in ((aab, "app-release.aab"), (a / "play/graphics/icon-512.png", "icon-512.png"),
                     (a / "play/graphics/feature-1024x500.png", "feature-1024x500.png")):
        if src.exists(): shutil.copy2(src, o / dst)
        else: missing.append(dst)
    shots = sorted((a / "play/screenshots").glob("*.png")) if (a / "play/screenshots").exists() else []
    for s in shots: shutil.copy2(s, o / "screenshots" / s.name)
    if not shots: missing.append("screenshots (run scripts/screenshots.sh with the phone connected)")
    L = lambda loc, f: read(a / "play/listing" / loc / f)
    pkg = next((l.split("`")[1] for l in read(a / "docs/PLAY_FIRST_RELEASE.md").splitlines() if l.startswith("Package:")), "")
    text = f"""{app}: everything to paste into Play Console
Package: {pkg}
Files in this folder: app-release.aab, icon-512.png, feature-1024x500.png, screenshots/ (en_* English, hi_* Hindi)
{"STILL MISSING: " + ", ".join(missing) if missing else "All files present."}

==== 1. Main store listing (Grow users -> Store presence -> Main store listing), English (en-US)
App name:
{L("en-US", "title.txt")}

Short description:
{L("en-US", "short_description.txt")}

Full description:
{L("en-US", "full_description.txt")}

Graphics: App icon = icon-512.png, Feature graphic = feature-1024x500.png,
Phone screenshots = screenshots/en_*.png (2 to 8, in order)

==== 2. Translation: Hindi (hi-IN)  (Main store listing -> Manage translations -> Add -> Hindi)
App name:
{L("hi-IN", "title.txt")}

Short description:
{L("hi-IN", "short_description.txt")}

Full description:
{L("hi-IN", "full_description.txt")}

Phone screenshots (Hindi): screenshots/hi_*.png

==== 3. Release (Test and release -> Production -> Create new release)
Upload: app-release.aab   (accept Play App Signing if asked)
Release name: 1.0.0 (1)
Release notes (paste as is, both languages):
{read(a / "play/release-notes/1.0.0.play-console.txt")}
Countries / regions: India (add more if you like)

==== 4. App content and store settings (answers)
Privacy policy URL: {PAGES}/{app}/web/privacy.html
Terms (website field, optional): {PAGES}/{app}/web/terms.html

{read(a / "play/data-safety.md")}
"""
    (o / "PLAY_CONSOLE.txt").write_text(text, encoding="utf-8")
    print(f"{app}: {o}  {'missing: ' + ', '.join(missing) if missing else 'complete'}")


if __name__ == "__main__":
    for app in sys.argv[1:]:
        kit(app)
