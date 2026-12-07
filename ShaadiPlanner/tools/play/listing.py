#!/usr/bin/env python3
"""Upload the ShaadiPlanner store listing (texts + graphics, English and Hindi) to Google Play.

    python3 tools/play/listing.py --dry-run          # check everything locally, no network
    python3 tools/play/listing.py --validate-only    # send to Play, let it validate, then discard
    python3 tools/play/listing.py                    # upload and commit

Reads, per language (en-US, hi-IN):
    play/listing/<lang>/title.txt, short_description.txt, full_description.txt
    play/graphics/icon-512.png, play/graphics/feature-1024x500.png (same files for both languages)
    play/screenshots/<en|hi>_*.png  (phone screenshots, in file-name order)

* Replaces the existing icon, feature graphic and phone screenshots for each language.
* --texts-only / --images-only limit what is changed.
* Needs the same service account key as publish.py (~/keystores/shaadiplanner/play-publisher.json or
  $SHAADIPLANNER_PLAY_KEY), and the app must already exist in Play Console.
* Install deps once:  python3 -m pip install --user -r tools/play/requirements.txt
"""
import argparse
import glob
import os
import struct
import sys

PACKAGE = "com.mayank.shaadiplanner"
DEFAULT_KEY = os.path.expanduser("~/keystores/shaadiplanner/play-publisher.json")
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
LANGS = {"en-US": "en", "hi-IN": "hi"}  # Play language -> screenshot file prefix
TEXT_LIMITS = {"title": 30, "short_description": 80, "full_description": 4000}
ICON = "play/graphics/icon-512.png"
FEATURE = "play/graphics/feature-1024x500.png"
MAX_IMAGE_BYTES = {"icon": 1024 * 1024, "featureGraphic": 15 * 1024 * 1024, "phoneScreenshots": 8 * 1024 * 1024}


def png_size(path):
    with open(path, "rb") as f:
        head = f.read(24)
    if head[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"{path}: not a PNG file")
    return struct.unpack(">II", head[16:24])


def check_image(kind, path, errors):
    rel = os.path.relpath(path, ROOT)
    if not os.path.isfile(path):
        errors.append(f"{rel}: missing")
        return
    try:
        w, h = png_size(path)
    except ValueError as e:
        errors.append(str(e))
        return
    if os.path.getsize(path) > MAX_IMAGE_BYTES[kind]:
        errors.append(f"{rel}: larger than {MAX_IMAGE_BYTES[kind] // 1024} KB")
    if kind == "icon" and (w, h) != (512, 512):
        errors.append(f"{rel}: icon must be 512x512 (is {w}x{h})")
    if kind == "featureGraphic" and (w, h) != (1024, 500):
        errors.append(f"{rel}: feature graphic must be 1024x500 (is {w}x{h})")
    if kind == "phoneScreenshots":
        if not (320 <= min(w, h) and max(w, h) <= 3840):
            errors.append(f"{rel}: each side must be 320..3840 px (is {w}x{h})")
        if max(w, h) > 2 * min(w, h):
            errors.append(f"{rel}: long side may be at most twice the short side (is {w}x{h})")


def collect(texts_only, images_only):
    """Returns ({lang: {texts}}, {lang: [(imageType, path)]}, errors)."""
    texts, images, errors = {}, {}, []
    for lang, prefix in LANGS.items():
        if not images_only:
            t = {}
            for field, limit in TEXT_LIMITS.items():
                path = os.path.join(ROOT, "play", "listing", lang, f"{field}.txt")
                if not os.path.isfile(path):
                    errors.append(f"{os.path.relpath(path, ROOT)}: missing")
                    continue
                value = open(path, encoding="utf-8").read().strip()
                if not value or len(value) > limit:
                    errors.append(f"{os.path.relpath(path, ROOT)}: must be 1..{limit} characters (got {len(value)})")
                t[field] = value
            texts[lang] = t
        if not texts_only:
            shots = sorted(glob.glob(os.path.join(ROOT, "play", "screenshots", f"{prefix}_*.png")))
            if not 2 <= len(shots) <= 8:
                errors.append(f"play/screenshots/{prefix}_*.png: need 2..8 phone screenshots (found {len(shots)})")
            imgs = [("icon", os.path.join(ROOT, ICON)), ("featureGraphic", os.path.join(ROOT, FEATURE))]
            imgs += [("phoneScreenshots", s) for s in shots]
            for kind, path in imgs:
                check_image(kind, path, errors)
            images[lang] = imgs
    return texts, images, errors


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--dry-run", action="store_true", help="only check the local files; no network")
    p.add_argument("--validate-only", action="store_true", help="upload into a Play edit, validate it, then discard it")
    g = p.add_mutually_exclusive_group()
    g.add_argument("--texts-only", action="store_true")
    g.add_argument("--images-only", action="store_true")
    p.add_argument("--key", default=os.environ.get("SHAADIPLANNER_PLAY_KEY", DEFAULT_KEY))
    a = p.parse_args()

    texts, images, errors = collect(a.texts_only, a.images_only)
    for lang in LANGS:
        parts = []
        if lang in texts:
            parts.append(f"title '{texts[lang].get('title', '?')}'")
        if lang in images:
            parts.append(f"{sum(k == 'phoneScreenshots' for k, _ in images[lang])} screenshots + icon + feature graphic")
        print(f"{lang}: " + ", ".join(parts))
    if errors:
        print("\n".join("ERROR " + e for e in errors), file=sys.stderr)
        return 1
    if a.dry_run:
        print("dry run: all files OK")
        return 0

    if not os.path.isfile(a.key):
        sys.exit(f"service account key not found: {a.key}")
    try:
        from google.oauth2 import service_account
        from googleapiclient.discovery import build
        from googleapiclient.http import MediaFileUpload
    except ImportError:
        sys.exit("missing libraries: python3 -m pip install --user -r tools/play/requirements.txt")

    creds = service_account.Credentials.from_service_account_file(
        a.key, scopes=["https://www.googleapis.com/auth/androidpublisher"])
    edits = build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()
    edit_id = edits.insert(packageName=PACKAGE, body={}).execute()["id"]
    try:
        for lang, t in texts.items():
            edits.listings().update(packageName=PACKAGE, editId=edit_id, language=lang, body={
                "language": lang,
                "title": t["title"],
                "shortDescription": t["short_description"],
                "fullDescription": t["full_description"],
            }).execute()
            print(f"{lang}: texts updated")
        for lang, imgs in images.items():
            for kind in ("icon", "featureGraphic", "phoneScreenshots"):
                edits.images().deleteall(packageName=PACKAGE, editId=edit_id, language=lang, imageType=kind).execute()
            for kind, path in imgs:
                edits.images().upload(packageName=PACKAGE, editId=edit_id, language=lang, imageType=kind,
                                      media_body=MediaFileUpload(path, mimetype="image/png")).execute()
            print(f"{lang}: {len(imgs)} images uploaded")
        if a.validate_only:
            edits.validate(packageName=PACKAGE, editId=edit_id).execute()
            edits.delete(packageName=PACKAGE, editId=edit_id).execute()
            print("validated by Play; edit discarded (nothing changed)")
            return 0
        edits.commit(packageName=PACKAGE, editId=edit_id).execute()
    except Exception:
        edits.delete(packageName=PACKAGE, editId=edit_id).execute()
        raise
    print("store listing committed. Check it in Play Console → Main store listing")
    return 0


if __name__ == "__main__":
    sys.exit(main())
