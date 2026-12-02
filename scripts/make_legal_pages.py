#!/usr/bin/env python3
"""Builds the public legal pages in web/ from the texts the app ships in
app/src/main/assets/legal/, so the website and the in-app policy never differ.

    python3 scripts/make_legal_pages.py

Served by GitHub Pages at https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/
(web/ is also the Firebase Hosting public folder, see firebase.json).
"""
import html
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parent.parent
LEGAL = ROOT / "app/src/main/assets/legal"
WEB = ROOT / "web"
STRINGS = (ROOT / "app/src/main/res/values/strings.xml").read_text(encoding="utf-8")
UPDATED = re.search(r'name="legal_last_updated">([^<]+)<', STRINGS).group(1)

CSS = """body{font:16px/1.6 system-ui,-apple-system,"Segoe UI",Roboto,"Noto Sans Devanagari",sans-serif;
max-width:760px;margin:0 auto;padding:24px 20px 64px;color:#1b1b1f;background:#fff}
h1{font-size:1.6rem;margin:.2em 0}h2{font-size:1.1rem;margin:1.6em 0 .4em}
p,li{margin:.35em 0}ul{padding-left:1.3em}.muted{color:#5d5e66;font-size:.9rem}
nav a{margin-right:14px}hr{border:0;border-top:1px solid #ddd;margin:40px 0}
@media(prefers-color-scheme:dark){body{background:#121316;color:#e4e2e6}.muted{color:#a9a9b2}a{color:#9ecaff}}"""

NAV = ('<nav><a href="privacy.html">Privacy policy</a><a href="terms.html">Terms</a>'
       '<a href="delete-account.html">Delete account</a></nav>')


def render(text: str) -> str:
    """Plain text -> HTML: first line is the title, 'N. Heading' lines are headings, '•' lines are lists."""
    lines = [l.rstrip() for l in text.strip().splitlines()]
    out, in_list = [f"<h1>{html.escape(lines[0])}</h1>"], False
    for line in lines[1:]:
        bullet = line.startswith("•")
        if in_list and not bullet:
            out.append("</ul>"); in_list = False
        if not line:
            continue
        if bullet:
            if not in_list:
                out.append("<ul>"); in_list = True
            out.append(f"<li>{html.escape(line[1:].strip())}</li>")
        elif re.match(r"^\d+\.\s", line):
            out.append(f"<h2>{html.escape(line)}</h2>")
        else:
            out.append(f"<p>{html.escape(line)}</p>")
    if in_list:
        out.append("</ul>")
    return "\n".join(out)


def page(title: str, body: str) -> str:
    return f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>{html.escape(title)} · UdhaarOS</title><style>{CSS}</style></head>
<body>{NAV}
<p class="muted">{html.escape(UPDATED)}</p>
{body}
</body></html>
"""


def legal(kind: str, title: str) -> str:
    en = render((LEGAL / f"{kind}_en.txt").read_text(encoding="utf-8"))
    hi = render((LEGAL / f"{kind}_hi.txt").read_text(encoding="utf-8"))
    return page(title, f'{en}\n<hr>\n<div lang="hi">\n{hi}\n</div>')


DELETE = """<h1>Delete your UdhaarOS account and data</h1>
<p>UdhaarOS is published on Google Play by its independent developer. You can delete your account and
<strong>all</strong> of its data at any time.</p>
<h2>In the app (fastest)</h2>
<ul><li>Open UdhaarOS and go to <strong>Settings → Delete account</strong>.</li>
<li>Type <strong>DELETE</strong> to confirm, then verify with the OTP sent to your mobile number.</li>
<li>Your account is deleted immediately.</li></ul>
<h2>Without the app</h2>
<p>Email the developer address shown on the UdhaarOS Google Play listing from any account, with the
subject <em>Delete my UdhaarOS account</em> and the mobile number you log in with. We will confirm the
request and delete the account within 30 days.</p>
<h2>What is deleted</h2>
<ul><li>Your login (mobile number) in Firebase Authentication</li>
<li>Your shop profile (owner name, shop name)</li>
<li>All customers (names, mobile numbers, addresses) and every credit and payment entry</li></ul>
<p>Nothing is kept after deletion, except crash and usage diagnostics that do not contain your ledger data
and expire automatically under Firebase's data-retention settings.</p>
<hr>
<div lang="hi"><h1>UdhaarOS अकाउंट और डेटा मिटाएँ</h1>
<ul><li>ऐप में <strong>Settings → Delete account</strong> खोलें, <strong>DELETE</strong> टाइप करें और OTP से पुष्टि करें। अकाउंट तुरंत मिट जाता है।</li>
<li>ऐप नहीं खुल रहा? Google Play लिस्टिंग पर दिए डेवलपर ईमेल पर अपने लॉगिन मोबाइल नंबर के साथ लिखें। 30 दिन के अंदर पूरा डेटा मिटा दिया जाएगा।</li>
<li>मिटाया जाता है: लॉगिन, दुकान की प्रोफ़ाइल, सभी ग्राहक और सभी उधार/भुगतान एंट्री।</li></ul></div>"""

INDEX = """<h1>UdhaarOS</h1>
<p>A customer credit (udhaar) and payment ledger for Indian kirana stores and small shops, in English and Hindi.
UdhaarOS is a bookkeeping app: it does not lend money, hold money or process payments.</p>
<ul><li><a href="privacy.html">Privacy policy</a></li><li><a href="terms.html">Terms and conditions</a></li>
<li><a href="delete-account.html">Delete your account and data</a></li></ul>"""

if __name__ == "__main__":
    WEB.mkdir(exist_ok=True)
    pages = {
        "privacy.html": legal("privacy", "Privacy policy"),
        "terms.html": legal("terms", "Terms and conditions"),
        "delete-account.html": page("Delete account", DELETE),
        "index.html": page("UdhaarOS", INDEX),
    }
    for name, content in pages.items():
        (WEB / name).write_text(content, encoding="utf-8")
        print("wrote", (WEB / name).relative_to(ROOT))
