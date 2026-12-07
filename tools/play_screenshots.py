#!/usr/bin/env python3
"""play_screenshots.py <package> <app_dir>: replaces phone screenshots, en_*.png -> en-US and hi_*.png -> hi-IN (sorted by name)."""
import glob, sys, warnings; warnings.filterwarnings("ignore")
from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload
pkg, d = sys.argv[1], sys.argv[2]
shots = {lang: sorted(glob.glob(f"{d}/play/screenshots/{p}_*.png")) for lang, p in (("en-US", "en"), ("hi-IN", "hi"))}
if any(len(v) < 2 for v in shots.values()): sys.exit(f"{pkg}: need at least 2 screenshots per language, have {[len(v) for v in shots.values()]}")
creds = service_account.Credentials.from_service_account_file(
    "/home/mayankk/keystores/udhaaros/play-publisher.json", scopes=["https://www.googleapis.com/auth/androidpublisher"])
ed = build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()
e = ed.insert(packageName=pkg, body={}).execute()["id"]
try:
    for lang, files in shots.items():
        ed.images().deleteall(packageName=pkg, editId=e, language=lang, imageType="phoneScreenshots").execute()
        for f in files[:8]:
            ed.images().upload(packageName=pkg, editId=e, language=lang, imageType="phoneScreenshots",
                               media_body=MediaFileUpload(f, mimetype="image/png")).execute()
        print(pkg, lang, len(files[:8]), "screenshots")
    ed.commit(packageName=pkg, editId=e).execute(); print(pkg, "committed")
except Exception:
    ed.delete(packageName=pkg, editId=e).execute(); raise
