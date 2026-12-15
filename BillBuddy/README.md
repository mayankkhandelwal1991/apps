# BillBuddy

Bill, EMI and subscription reminders for Indian households: Android, English + Hindi, **offline data**
(no account, no SMS or bank access). Since 1.1.0 one AdMob banner at the end of the Bills list, the only use of the internet.

* Bills with type (electricity, mobile, credit card, rent, loan EMI, insurance, fees…), fixed or varying amount,
  due date and repeat (once / monthly / 2, 3, 6 months / yearly). Day-31 bills land on the month's last day and come back
* Daily reminder notification (WorkManager) for bills overdue or inside their window (due day, 1, 3 or 7 days before);
  autopay bills only on the due day; time of day selectable; never twice a day
* Mark paid (amount, date, note) → next due date; skip a due date; EMIs count down and finish
* Home: to pay this month, overdue, next 7 days; month calendar; paid history by type
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.billbuddy`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

## Build and test
```bash
. scripts/env.sh                      # JDK 21 from Android Studio
./gradlew testDebugUnitTest lintDebug # unit tests (schedule rules, CSV, ViewModels) + lint
./gradlew connectedDebugAndroidTest   # Room, reminders/worker, end-to-end UI; run on an EMULATOR, not your phone
scripts/screenshots.sh                # EN + HI store screenshots into play/screenshots/
```

## Release
See [`docs/RELEASE.md`](docs/RELEASE.md) and the first-release walkthrough [`docs/PLAY_FIRST_RELEASE.md`](docs/PLAY_FIRST_RELEASE.md).

## Layout
| Path | What |
|---|---|
| `app/src/main/java/.../domain` | Money, bill model, due-date / reminder rules, CSV backup format (pure Kotlin, unit-tested) |
| `app/src/main/java/.../data` | Room database, repository, DataStore preferences |
| `app/src/main/java/.../reminders` | Daily WorkManager job and the reminder notification |
| `app/src/main/java/.../ui` | ViewModels and Compose screens |
| `app/src/main/assets/legal` | Privacy policy and terms shown in the app (source for `web/`) |
| `play/` | Store listing texts, graphics, screenshots, release notes, data-safety answers |
| `web/` | Public privacy / terms pages (GitHub Pages), built by `scripts/make_legal_pages.py` |
| `tools/play/` | Upload listing and releases through the Play Developer API |
