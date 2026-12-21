#!/usr/bin/env python3
"""Play Store kit for one game (AdMob, made for children), written from one spec:

    play/listing/en-US/{title,short_description,full_description}.txt
    play/release-notes/<version>.txt
    play/data-safety.md        every Play Console "App content" answer, incl. Families
    web/privacy.html           public privacy policy (GitHub Pages)
    docs/PLAY_FIRST_RELEASE.md step-by-step first release

Spec keys: name, folder, pkg, version, title (<=30), short (<=80), full (<=4000), notes (bullets),
category ("Puzzle", ...), ages (Play target age groups), vibrate (bool).
Stops with an error if a text is longer than Play allows.
"""
import html, pathlib

PAGES = "https://mayankkhandelwal1991.github.io/apps/Games"
EMAIL = "mayankkhandelwal1991@gmail.com"
ADMOB_DISCLOSURE = "https://developers.google.com/admob/android/privacy/play-data-disclosure"


def _check(label, text, limit):
    if len(text) > limit:
        raise SystemExit(f"{label} is {len(text)} chars, Play allows {limit}")


def write(game_dir, s):
    root = pathlib.Path(game_dir)
    n, v = s["name"], s.get("version", "1.0.0")
    _check("title", s["title"], 30); _check("short", s["short"], 80); _check("full", s["full"].strip(), 4000)
    d = root / "play/listing/en-US"; d.mkdir(parents=True, exist_ok=True)
    (d / "title.txt").write_text(s["title"], encoding="utf-8")
    (d / "short_description.txt").write_text(s["short"], encoding="utf-8")
    (d / "full_description.txt").write_text(s["full"].strip() + "\n", encoding="utf-8")
    notes = f"First release of {n}:\n" + "\n".join("• " + b for b in s["notes"])
    _check("release notes", notes, 500)
    rn = root / "play/release-notes"; rn.mkdir(parents=True, exist_ok=True)
    (rn / f"{v}.txt").write_text(notes + "\n", encoding="utf-8")

    privacy_url = f"{PAGES}/{s['folder']}/web/privacy.html"
    vib = "| `VIBRATE` | Short buzz when a level event happens; can be switched off in Settings |\n" if s.get("vibrate", True) else ""
    (root / "play/data-safety.md").write_text(f"""# {n}: Play Console "App content" answers

{n} has no account, no login and no in-app purchases. Game progress and settings are stored only on the phone.
The only third-party SDK is **Google AdMob** (`play-services-ads`), which is on Google Play's
Families self-certified ads SDK list (version 19.0.0 or later). Every ad request is marked child-directed
with maximum ad content rating **G**; the `AD_ID` permission is removed from the manifest.

> Check the AdMob answers below against Google's own disclosure page before submitting: {ADMOB_DISCLOSURE}

## Data safety
| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** (by the AdMob SDK only) |
| Is all of the user data collected by your app encrypted in transit? | **Yes** |
| Do you provide a way for users to request that their data is deleted? | No account exists; answer as Google's AdMob guidance says |

Data types (collected **and** shared, by AdMob; not linked to an identity; processed ephemerally where Google says so):
| Data type | Purposes |
|---|---|
| Location → Approximate location (derived from IP address) | Advertising or marketing; Fraud prevention, security and compliance |
| App activity → App interactions | Advertising or marketing; Analytics; Fraud prevention |
| App info and performance → Crash logs, Diagnostics | Analytics; Fraud prevention |
| Device or other IDs | Advertising or marketing; Fraud prevention (the advertising ID itself is not available: AD_ID removed, child-directed) |

The developer collects nothing: no analytics, no crash reporting. The game downloads one public file
(`Games/ads.json` on GitHub Pages) with its ad unit IDs and sends nothing about the player.

## Permissions (what the reviewer sees)
| Permission | Why |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Loading ads (AdMob) and the public ad settings file. The game itself works fully offline. |
{vib}
`com.google.android.gms.permission.AD_ID` is **removed** (`tools:node="remove"`).

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | {privacy_url} |
| App access | All functionality is available without special access (no login) |
| Ads | **Yes, my app contains ads** |
| Content rating | IARC questionnaire: category **Game**; no violence, fear, sexuality, language, drugs, gambling or user interaction / chat / sharing of location → expected **Everyone / PEGI 3** |
| Target audience | {s.get("ages", "Ages 6-8, 9-12 and 13-15")}. Because children are included, the **Families policy** applies |
| Appeal to children | Yes (bright, simple game) |
| Families: ads | AdMob only (self-certified), child-directed treatment + max rating G on every request, no personalised ads, interstitials only between levels and capped, no rewarded ad needed to progress |
| Families: external links | Rate us, Share, More games and the privacy policy link are behind a parental gate (multiplication on a keypad) |
| News app | No |
| Government app | No |
| Financial features | None |
| Health | Not a health app |
| Data safety | As above |
| In-app purchases | None |

## Store settings
| Field | Value |
|---|---|
| App or game | Game |
| Category | {s.get("category", "Puzzle")} |
| Tags | Up to 5, e.g. Puzzle, Casual, Kids, Offline, Relaxing |
| Contact email | {EMAIL} |
| Website | https://mayankkhandelwal1991.github.io/apps/ |
""", encoding="utf-8")

    w = root / "web"; w.mkdir(exist_ok=True)
    (w / "privacy.html").write_text(f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{html.escape(n)}: Privacy Policy</title>
<style>body{{font-family:system-ui,sans-serif;max-width:760px;margin:2rem auto;padding:0 1rem;line-height:1.6;color:#222}}h1{{color:#4A2BC2}}</style>
</head><body>
<h1>{html.escape(n)}: Privacy Policy</h1>
<p>Last updated: 8 December 2026</p>
<p>{html.escape(n)} ("the game", package <code>{s['pkg']}</code>) is a free game made by an independent developer in India.
This policy explains what happens to information when you or your child play it.</p>

<h2>What the developer collects</h2>
<p><strong>Nothing.</strong> The game has no sign-up, no login and no account. It does not ask for a name, email,
phone number, photos, contacts or location. Game progress and settings (levels, stars, sound on/off) are stored
only on the device and are never sent to the developer.</p>

<h2>Advertising (Google AdMob)</h2>
<p>The game is free and shows ads from Google AdMob, which is certified by Google for apps used by children.
Every ad request is marked as <em>child-directed</em> and limited to ads rated <em>G</em> (suitable for all ages).
This means:</p>
<ul>
<li>no personalised or interest-based ads and no remarketing;</li>
<li>the Android advertising ID is not used (the game removes access to it);</li>
<li>a small banner marked “Advert” is shown at the bottom of the screen; full-screen ads appear only between levels, never in the middle of play; video ads are always optional.</li>
</ul>
<p>To show and measure ads and to prevent fraud, the AdMob SDK may process limited technical information such as the
IP address (used for approximate location), device and app information, and how ads are interacted with.
This processing is done by Google under its own policies:
<a href="https://policies.google.com/privacy">Google Privacy Policy</a> and
<a href="https://policies.google.com/technologies/partner-sites">How Google uses information from apps that use its services</a>.</p>

<h2>Children</h2>
<p>The game is designed to be suitable for children. It has no chat, no user-generated content and no in-app purchases.
Links that leave the game (rating the game, sharing it, our other games, this policy) are behind a parental gate.
The developer does not knowingly collect personal information from anyone, including children.</p>

<h2>Permissions</h2>
<ul>
<li><strong>Internet / network state</strong>: only to load ads and a small settings file that says which ads to use (a plain download from GitHub Pages; the game sends no information about the player). The game itself works offline.</li>
{"<li><strong>Vibrate</strong>: a short buzz during play; can be turned off in Settings.</li>" if s.get("vibrate", True) else ""}
</ul>

<h2>Deleting data</h2>
<p>All game data is on your device. Uninstalling the game, or clearing its storage in Android Settings, deletes it.</p>

<h2>Changes</h2>
<p>If this policy changes, the new version will be published at this address with a new date.</p>

<h2>Contact</h2>
<p>Questions: <a href="mailto:{EMAIL}">{EMAIL}</a></p>
</body></html>
""", encoding="utf-8")

    (root / "docs").mkdir(exist_ok=True)
    (root / "docs/PLAY_FIRST_RELEASE.md").write_text(f"""# {n}: first release on Google Play

Package `{s['pkg']}` · version {v} · everything to paste is in `play/`.

1. **AdMob** (once per game): create the app in AdMob with an interstitial and a rewarded ad unit, link it to the
   Play listing, then put its IDs in this game's line of `Games/ads.json` (see `admob/README.md`).
2. **Build**: `./gradlew :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`.
3. **Play Console → Create app**: name `{s['title']}`, default language English (US), **Game**, **Free**.
4. Add the app to the service account `play-publisher@udhaaros-mk.iam.gserviceaccount.com`
   (Users and permissions) so releases can be managed by the Play API afterwards.
5. **App content**: answer every section from `play/data-safety.md` (privacy policy, ads = yes, target
   audience incl. children → Families policy, content rating, data safety).
6. **Store listing**: title, short and full description from `play/listing/en-US/`, icon and feature graphic
   from `play/graphics/`, phone screenshots from `play/screenshots/`.
7. **Testing → Internal testing**: upload the AAB, release notes from `play/release-notes/{v}.txt`, then **Send for review**.
8. When it is approved: Production → create release from the same bundle (or ask Claude to promote it by the API).
""", encoding="utf-8")
    print("store kit written:", n)
