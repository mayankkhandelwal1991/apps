#!/usr/bin/env python3
"""play_graphics.py <package> <app_dir>: replaces icon + feature graphic (en-US, hi-IN), leaves screenshots alone."""
import sys, warnings; warnings.filterwarnings("ignore")
from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload
pkg, d = sys.argv[1], sys.argv[2]
creds = service_account.Credentials.from_service_account_file(
    "/home/mayankk/keystores/udhaaros/play-publisher.json", scopes=["https://www.googleapis.com/auth/androidpublisher"])
ed = build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()
e = ed.insert(packageName=pkg, body={}).execute()["id"]
try:
    for lang in ("en-US", "hi-IN"):
        for kind, f in (("icon", "icon-512.png"), ("featureGraphic", "feature-1024x500.png")):
            ed.images().deleteall(packageName=pkg, editId=e, language=lang, imageType=kind).execute()
            ed.images().upload(packageName=pkg, editId=e, language=lang, imageType=kind,
                               media_body=MediaFileUpload(f"{d}/play/graphics/{f}", mimetype="image/png")).execute()
        print(lang, "icon + feature graphic uploaded")
    ed.commit(packageName=pkg, editId=e).execute(); print("committed")
except Exception:
    ed.delete(packageName=pkg, editId=e).execute(); raise
