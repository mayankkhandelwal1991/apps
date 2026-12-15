#!/usr/bin/env python3
"""Re-upload an app's Play icon + feature graphic (all listing languages) after a metadata fix.
    python3 tools/play_regraphics.py <AppDir> <package>
Rejected apps: saved unsent (press Send for review). Others: sent for review automatically."""
import os, sys, warnings
warnings.filterwarnings("ignore")
from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload
app, P = sys.argv[1], sys.argv[2]
KEY = os.path.expanduser("~/keystores/udhaaros/play-publisher.json")
c = service_account.Credentials.from_service_account_file(KEY, scopes=["https://www.googleapis.com/auth/androidpublisher"])
e = build("androidpublisher", "v3", credentials=c, cache_discovery=False).edits()
eid = e.insert(packageName=P, body={}).execute()["id"]
try:
    langs = [l["language"] for l in e.listings().list(packageName=P, editId=eid).execute().get("listings", [])]
    for lang in langs:
        for kind, f in [("icon", "icon-512.png"), ("featureGraphic", "feature-1024x500.png")]:
            e.images().deleteall(packageName=P, editId=eid, language=lang, imageType=kind).execute()
            e.images().upload(packageName=P, editId=eid, language=lang, imageType=kind,
                              media_body=MediaFileUpload(os.path.join(app, "play/graphics", f), mimetype="image/png")).execute()
            print(P, "uploaded", lang, kind)
    try:   # rejected / unpublished apps: Play refuses auto-send, so save and send from Console
        r = e.commit(packageName=P, editId=eid, changesNotSentForReview=True).execute(); how = "saved, NOT sent - press Send for review"
    except Exception as x:
        if "sent for review automatically" not in str(x): raise
        r = e.commit(packageName=P, editId=eid).execute(); how = "sent for review automatically"
    print(P, "committed", r["id"], "-", how)
except Exception as x:
    e.delete(packageName=P, editId=eid).execute(); sys.exit(f"{P} FAILED {x}")
