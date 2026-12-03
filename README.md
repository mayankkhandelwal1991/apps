# Apps

| App | Platform | Folder | Public pages |
|---|---|---|---|
| **UdhaarOS** — customer credit & payment ledger for Indian shops | Android | [`UdhaarOS/`](UdhaarOS/) | [Privacy](https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/privacy.html) · [Terms](https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/terms.html) · [Delete account](https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/delete-account.html) |
| **PaisaTrack** — offline expense tracker & family budget | Android | [`PaisaTrack/`](PaisaTrack/) | [Privacy](https://mayankkhandelwal1991.github.io/apps/PaisaTrack/web/privacy.html) · [Terms](https://mayankkhandelwal1991.github.io/apps/PaisaTrack/web/terms.html) |
| **BillBuddy** — bill, EMI & subscription reminders | Android | [`BillBuddy/`](BillBuddy/) | [Privacy](https://mayankkhandelwal1991.github.io/apps/BillBuddy/web/privacy.html) · [Terms](https://mayankkhandelwal1991.github.io/apps/BillBuddy/web/terms.html) |
| **GaadiCare** — vehicle reminders (insurance, PUC, service), fuel & costs | Android | [`GaadiCare/`](GaadiCare/) | [Privacy](https://mayankkhandelwal1991.github.io/apps/GaadiCare/web/privacy.html) · [Terms](https://mayankkhandelwal1991.github.io/apps/GaadiCare/web/terms.html) |
| **KiraayaBook** — rent tracker for landlords | Android | [`KiraayaBook/`](KiraayaBook/) | [Privacy](https://mayankkhandelwal1991.github.io/apps/KiraayaBook/web/privacy.html) · [Terms](https://mayankkhandelwal1991.github.io/apps/KiraayaBook/web/terms.html) |
| **PadhaiPlan** — study planner: syllabus, timer, exam countdown | Android | [`PadhaiPlan/`](PadhaiPlan/) | [Privacy](https://mayankkhandelwal1991.github.io/apps/PadhaiPlan/web/privacy.html) · [Terms](https://mayankkhandelwal1991.github.io/apps/PadhaiPlan/web/terms.html) |

GitHub Pages serves this repository as-is (`.nojekyll`); each app keeps its public pages in `<App>/web/`.

## Shared tools (`tools/`)
| Script | What |
|---|---|
| `scaffold_app.py NAME pkg` | New app folder from the latest app's shared parts (`--from=App` to pick) (build, theme, components, settings, welcome, reminders, backup, common EN/HI strings) |
| `write_strings.py` | `app/strings.py` in each app → `strings.xml` (EN + HI) |
| `brand_art.py` | `scripts/art.py` in each app → launcher icon vectors, Play icon, feature graphic |
| `legal.py` | `scripts/legal.py` in each app → privacy policy + terms (EN + HI) |
| `play_kit.py` | `scripts/store.py` in each app → Play listing, release notes, data-safety, first-release doc, README |
