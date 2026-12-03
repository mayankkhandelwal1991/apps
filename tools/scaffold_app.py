#!/usr/bin/env python3
"""Creates a new app folder from the shared parts of an existing one (default: KiraayaBook).

    python3 tools/scaffold_app.py KiraayaBook kiraayabook [--no-reminders]

Copies build files, release scripts, Play tools, theme, components, settings, welcome, reminders,
backup helpers and language code, renames the package, and writes the common English / Hindi
strings (res/values*/strings_common.xml). The app's own domain, data, screens, navigation,
strings.xml, legal texts, listing and icon are then written per app.
"""
import pathlib, re, shutil, sys

APPS = pathlib.Path(__file__).resolve().parent.parent
SRC_NAME, SRC_PKG = "KiraayaBook", "kiraayabook"  # override: --from=GaadiCare

GENERIC = [
    "settings.gradle.kts", "build.gradle.kts", "gradle.properties", "gradlew", "gradlew.bat", ".gitignore",
    "gradle/libs.versions.toml", "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties",
    "app/build.gradle.kts", "app/proguard-rules.pro", "app/src/main/AndroidManifest.xml",
    "scripts/env.sh", "scripts/create-upload-key.sh", "scripts/verify-release.sh", "scripts/screenshots.sh",
    "scripts/make_legal_pages.py",
    "tools/play/listing.py", "tools/play/publish.py", "tools/play/requirements.txt", "docs/RELEASE.md",
    "app/src/main/res/values/themes.xml", "app/src/main/res/values/colors.xml", "app/src/main/res/values-night/colors.xml",
    "app/src/main/res/xml/backup_rules.xml", "app/src/main/res/xml/data_extraction_rules.xml",
    "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml", "app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml",
    "app/src/main/res/resources.properties", "app/src/main/res/drawable/ic_stat_bell.xml",
    "@/AppMain.kt", "@/MainActivity.kt", "@/Brand.kt", "@/domain/Money.kt", "@/domain/CsvKit.kt",
    "@/data/prefs/AppPreferences.kt", "@/reminders/Reminders.kt", "@/ui/Common.kt",
    "@/ui/components/Components.kt", "@/ui/components/Nudge.kt", "@/ui/components/Share.kt", "@/ui/theme/Theme.kt", "@/ui/screens/settings/SettingsScreen.kt",
    "@/ui/screens/welcome/WelcomeScreen.kt", "@/util/Dates.kt", "@/util/Language.kt",
    "app/src/test/java/com/mayank/@PKG@/domain/MoneyTest.kt",
]

COMMON_EN = {
    "language_label": "भाषा / Language", "welcome_start": "Get started", "tab_settings": "Settings",
    "action_add": "Add", "action_back": "Back", "action_cancel": "Cancel", "action_delete": "Delete",
    "action_edit": "Edit", "action_ok": "OK", "action_save": "Save", "action_allow": "Allow",
    "action_allow_notifications": "Allow notifications", "action_share": "Share", "action_call": "Call",
    "month_previous": "Previous month", "month_next": "Next month", "date_today": "Today",
    "due_today": "Due today", "due_tomorrow": "Due tomorrow",
    "error_amount": "Enter an amount between ₹0.01 and ₹1,00,00,000", "error_required": "Please fill this in",
    "optional": "Optional", "note": "Note", "note_optional": "Note (optional)",
    "settings_reminders": "Reminders", "settings_daily_reminder": "Daily reminder",
    "settings_reminders_hint": "One notification a day listing what is due soon or overdue.",
    "settings_reminder_time": "Remind me at",
    "settings_notifications_off": "Notifications are turned off for {app}, so reminders cannot be shown.",
    "settings_remind_now": "Show today\\'s reminder now", "settings_reminded": "Reminder shown. Items: %1$d",
    "settings_nothing_due": "Nothing is due soon. No reminder needed today.",
    "settings_notifications_blocked": "Allow notifications first",
    "settings_backup": "Backup",
    "settings_backup_hint": "Your data is only on this phone. Save a backup file (CSV, opens in Excel or Google Sheets) to Google Drive or your files, and restore it on a new phone.",
    "settings_export": "Save backup", "settings_import": "Restore",
    "settings_exported": "Backup saved. Records: %1$d", "settings_imported": "Restored. Records: %1$d, lines skipped: %2$d",
    "settings_import_failed": "This file is not a {app} backup", "settings_file_error": "Could not read or write the file",
    "settings_restore_title": "Restore this backup?",
    "settings_restore_body": "All data on this phone will be replaced by the data in the file.",
    "settings_restore_confirm": "Replace and restore", "settings_about": "About",
    "settings_privacy": "Privacy policy", "settings_terms": "Terms of use", "settings_version": "Version %1$s",
    "notif_channel": "Reminders", "notif_channel_desc": "Daily reminder for what is due soon or overdue",
    "notif_title_many": "Reminders today: %1$d", "notif_tap": "Tap to open {app}",
    "home_allow_notifications": "Allow notifications so {app} can remind you on time.",
}
COMMON_HI = {
    "language_label": "भाषा / Language", "welcome_start": "शुरू करें", "tab_settings": "सेटिंग्स",
    "action_add": "जोड़ें", "action_back": "वापस", "action_cancel": "रद्द करें", "action_delete": "हटाएँ",
    "action_edit": "बदलें", "action_ok": "ठीक है", "action_save": "सेव करें", "action_allow": "अनुमति दें",
    "action_allow_notifications": "सूचनाओं की अनुमति दें", "action_share": "शेयर करें", "action_call": "कॉल करें",
    "month_previous": "पिछला महीना", "month_next": "अगला महीना", "date_today": "आज",
    "due_today": "आज देय", "due_tomorrow": "कल देय",
    "error_amount": "₹0.01 से ₹1,00,00,000 के बीच रकम डालें", "error_required": "यह भरें",
    "optional": "वैकल्पिक", "note": "नोट", "note_optional": "नोट (वैकल्पिक)",
    "settings_reminders": "रिमाइंडर", "settings_daily_reminder": "रोज़ का रिमाइंडर",
    "settings_reminders_hint": "दिन में एक सूचना, जिसमें जल्द देय या बकाया काम हों।",
    "settings_reminder_time": "याद दिलाने का समय",
    "settings_notifications_off": "{app} के लिए सूचनाएँ बंद हैं, इसलिए रिमाइंडर नहीं दिख सकते।",
    "settings_remind_now": "आज का रिमाइंडर अभी दिखाएँ", "settings_reminded": "रिमाइंडर दिखाया गया। आइटम: %1$d",
    "settings_nothing_due": "जल्द कुछ देय नहीं है। आज रिमाइंडर की ज़रूरत नहीं।",
    "settings_notifications_blocked": "पहले सूचनाओं की अनुमति दें",
    "settings_backup": "बैकअप",
    "settings_backup_hint": "आपका डेटा सिर्फ़ इसी फ़ोन पर है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) Google Drive या अपनी फ़ाइलों में सेव करें और नए फ़ोन पर रीस्टोर करें।",
    "settings_export": "बैकअप सेव करें", "settings_import": "रीस्टोर करें",
    "settings_exported": "बैकअप सेव हुआ। रिकॉर्ड: %1$d", "settings_imported": "रीस्टोर हुआ। रिकॉर्ड: %1$d, छोड़ी गई लाइनें: %2$d",
    "settings_import_failed": "यह {app} की बैकअप फ़ाइल नहीं है", "settings_file_error": "फ़ाइल पढ़ी या लिखी नहीं जा सकी",
    "settings_restore_title": "यह बैकअप रीस्टोर करें?",
    "settings_restore_body": "इस फ़ोन का सारा डेटा फ़ाइल वाले डेटा से बदल दिया जाएगा।",
    "settings_restore_confirm": "बदलें और रीस्टोर करें", "settings_about": "ऐप के बारे में",
    "settings_privacy": "गोपनीयता नीति", "settings_terms": "उपयोग की शर्तें", "settings_version": "वर्शन %1$s",
    "notif_channel": "रिमाइंडर", "notif_channel_desc": "जल्द देय या बकाया कामों का रोज़ का रिमाइंडर",
    "notif_title_many": "आज के रिमाइंडर: %1$d", "notif_tap": "{app} खोलने के लिए टैप करें",
    "home_allow_notifications": "सूचनाओं की अनुमति दें ताकि {app} समय पर याद दिला सके।",
}
PLURALS = {
    "en": {"due_in_days": ("Due in %1$d day", "Due in %1$d days"), "overdue_days": ("Overdue by %1$d day", "Overdue by %1$d days")},
    "hi": {"due_in_days": ("%1$d दिन में देय", "%1$d दिन में देय"), "overdue_days": ("%1$d दिन से बकाया", "%1$d दिन से बकाया")},
}


def esc(v: str) -> str:
    return v.replace("&", "&amp;").replace("<", "&lt;")


def common_strings(app: str, lang: str) -> str:
    d = COMMON_EN if lang == "en" else COMMON_HI
    out = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- Shared by all apps (tools/scaffold_app.py). App-specific texts are in strings.xml. -->", "<resources>"]
    for k, v in d.items():
        out.append(f'    <string name="{k}">{esc(v.replace("{app}", app))}</string>')
    for k, (one, other) in PLURALS[lang].items():
        out.append(f'    <plurals name="{k}">\n        <item quantity="one">{one}</item>\n        <item quantity="other">{other}</item>\n    </plurals>')
    out.append("</resources>\n")
    return "\n".join(out)


def main():
    global SRC_NAME, SRC_PKG
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    for a in sys.argv[1:]:
        if a.startswith("--from="):
            SRC_NAME = a.split("=", 1)[1]; SRC_PKG = SRC_NAME.lower()
    name, pkg = args[0], args[1]
    reminders = "--no-reminders" not in sys.argv
    src, dst = APPS / SRC_NAME, APPS / name
    if dst.exists():
        sys.exit(f"{dst} exists")
    jsrc = f"app/src/main/java/com/mayank/{SRC_PKG}"
    for rel in GENERIC:
        s = rel.replace("@PKG@", SRC_PKG).replace("@", jsrc)
        d = s.replace(f"/{SRC_PKG}/", f"/{pkg}/")
        (dst / d).parent.mkdir(parents=True, exist_ok=True)
        if not (src / s).exists():
            print("skip (not in source):", s); continue
        shutil.copy2(src / s, dst / d)
        if d.endswith((".jar",)):
            continue
        t = (dst / d).read_text(encoding="utf-8")
        t = t.replace(f"com.mayank.{SRC_PKG}", f"com.mayank.{pkg}").replace(SRC_NAME, name) \
             .replace(SRC_PKG.upper(), pkg.upper()).replace(SRC_PKG, pkg)
        if d.endswith("Brand.kt") and not reminders:
            t = t.replace("HAS_REMINDERS = true", "HAS_REMINDERS = false")
        if d.endswith("verify-release.sh") and not reminders:
            t = t.replace("REMINDERS=1", "REMINDERS=0")
        if d.endswith("AndroidManifest.xml") and not reminders:
            t = re.sub(r"\s*<!-- Only notifications.*?/>\n", "\n    <!-- No permissions: works fully offline, no internet access. -->\n", t, flags=re.S)
        (dst / d).write_text(t, encoding="utf-8")
    for lang, folder in (("en", "values"), ("hi", "values-hi")):
        p = dst / f"app/src/main/res/{folder}/strings_common.xml"
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(common_strings(name, lang), encoding="utf-8")
    print(f"scaffolded {name} ({'with' if reminders else 'without'} reminders)")


if __name__ == "__main__":
    main()
