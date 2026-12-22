#!/usr/bin/env python3
"""Privacy policy and terms (English + Hindi) for the utility apps (offline, with AdMob ads since 1.1.0), from one template.
Each app passes its own facts; the rest (offline, no account, backups, deletion, law, contact) is shared.

    from legal import write
    write(app_dir, "GaadiCare", reminders=True, en=dict(...), hi=dict(...))

Keys of en / hi:
    what        "a vehicle reminder and expense app"                 (privacy intro)
    cannot      bullet: what the app does not touch / cannot do      (privacy summary)
    stores      list of bullets: what is stored                       (privacy section 2)
    remind_for  "insurance, PUC and service dates that are due soon"  (only with reminders)
    audience    "people looking after their own vehicles"             (children section)
    delete      "a vehicle, a reminder or an expense"
    tool        list of 2 bullets: what the app is / is not           (terms section 1)
    check       sentence: verify the real dates / amounts             (terms, reminders or accuracy)
    data        "Your vehicles, reminders and expenses"               (terms, data section)
Then writes app/src/main/assets/legal/{privacy,terms}_{en,hi}.txt.
"""
import pathlib


def _privacy_en(n, r, d):
    s = [f"{n} Privacy Policy", "",
         f'{n} is {d["what"]} published on Google Play by an independent developer ("we"). This policy explains what happens to your information when you use {n}.', ""]
    sec = []
    sec.append(("Summary", [
        f"• {n} works offline, with no account or sign-up. The internet is used only to show ads and the list of our games.",
        "• Everything you enter stays on your phone. We never receive, see, sell or share your data.",
        "• " + d["cannot"],
        f"• From version 1.1.0 {n} is free with ads from Google AdMob. Google collects some device information to show them, as described in section 5. Ads are not personalised, and nothing you enter is ever given to advertisers. Watching an optional video in Settings turns ads off for 24 hours."]))
    settings = "• Your settings: app language" + (", whether daily reminders are on and the time they are shown." if r else ".")
    sec.append((f"What {n} stores on your phone", ["• " + b for b in d["stores"]] + [settings,
        "This data is stored in the app's private storage on your phone. Other apps cannot read it."]))
    if r:
        sec.append(("Notifications", [
            f"• {n} asks for permission to show notifications so it can remind you about {d['remind_for']}. The reminder is created on your phone from your own data; nothing is sent anywhere.",
            f"• You can turn reminders off in {n}'s Settings or block notifications in your phone's settings at any time."]))
    sec.append(("Backups you choose to make", [
        f"• \"Back up to Drive\" in Settings hands the same backup file to the Google Drive app on your phone, which saves it in your own Google Drive. {n} does not sign in to your Google account and we cannot see the file.",
        "• \"Save backup\" in Settings writes a CSV file to a place you pick (for example Google Drive or your phone's files). That file is under your control; anyone you share it with can read it.",
        f"• Android's own device backup (your Google account backup or phone-to-phone transfer) may include {n}'s data if you have turned it on. This backup is managed by Google and your phone, is encrypted, and is not accessible to us. You can turn it off in your phone's settings."]))
    sec.append(("Ads and the data Google collects", [
        f"We ourselves collect no personal or financial data and have no servers. To show and measure ads and to prevent fraud, the Google Mobile Ads software in {n} automatically collects and shares with Google:",
        f"• Device or other IDs: identifiers for the app installation, such as the app set ID. {n} does not use the Android advertising ID.",
        f"• Approximate location: estimated from your IP address. {n} does not ask for your location.",
        f"• App interactions: for example opening the app and viewing or tapping an ad.",
        f"• Crash logs and diagnostics: for example how the ad software performs.",
        f"This information is encrypted while it is sent and is used for advertising, analytics and fraud prevention. What you enter in {n} (names, amounts, dates, notes) is never part of it. Google handles it under its own policy: https://policies.google.com/privacy and https://policies.google.com/technologies/partner-sites",
        f"In the European Economic Area, the UK and Switzerland, no ad is requested until Google's consent check allows it. Where the law requires it, you can change your choice in Settings → Ad privacy choices.",
        f"The list of our games is a public file downloaded from GitHub Pages; nothing about you is sent with it."]))
    sec.append(("Children", [f"{n} is meant for adults: {d['audience']}. It is not directed at children under 13."]))
    sec.append(("Deleting your data", [
        f"• Delete {d['delete']} in the app.",
        f"• Delete everything by clearing the app's storage (Android Settings → Apps → {n} → Storage → Clear storage) or by uninstalling the app.",
        "• Delete backup files you saved yourself from the place you saved them."]))
    sec.append(("Changes", ["If this policy changes, the new version will be shown in the app and on this page with a new date."]))
    sec.append(("Contact", [f"Questions about privacy: write to the developer email shown on the {n} Google Play listing."]))
    return s, sec


def _privacy_hi(n, r, d):
    s = [f"{n} गोपनीयता नीति", "",
         f'{n} {d["what"]} है, जिसे एक स्वतंत्र डेवलपर ("हम") ने Google Play पर प्रकाशित किया है। यह नीति बताती है कि {n} इस्तेमाल करने पर आपकी जानकारी का क्या होता है।', ""]
    sec = []
    sec.append(("सारांश", [
        f"• {n} ऑफ़लाइन काम करता है, बिना अकाउंट या साइन-अप के। इंटरनेट का इस्तेमाल सिर्फ़ विज्ञापन और हमारे गेम की सूची दिखाने के लिए होता है।",
        "• आप जो भी डालते हैं, वह आपके फ़ोन पर ही रहता है। हम आपका डेटा न पाते हैं, न देखते हैं, न बेचते हैं, न किसी से साझा करते हैं।",
        "• " + d["cannot"],
        f"• वर्शन 1.1.0 से {n} मुफ़्त है और इसमें Google AdMob के विज्ञापन हैं। इन्हें दिखाने के लिए Google डिवाइस की कुछ जानकारी इकट्ठा करता है, जैसा भाग 5 में बताया गया है। विज्ञापन आपकी पसंद के हिसाब से (पर्सनलाइज़्ड) नहीं होते, और आपका डाला कुछ भी विज्ञापन देने वालों को कभी नहीं दिया जाता। सेटिंग्स में एक वीडियो देखकर 24 घंटे के लिए विज्ञापन बंद कर सकते हैं।"]))
    settings = "• आपकी सेटिंग्स: ऐप की भाषा" + (", रोज़ का रिमाइंडर चालू है या नहीं, और उसका समय।" if r else "।")
    sec.append((f"{n} आपके फ़ोन पर क्या सेव करता है", ["• " + b for b in d["stores"]] + [settings,
        "यह डेटा आपके फ़ोन पर ऐप की निजी स्टोरेज में रहता है। दूसरे ऐप इसे नहीं पढ़ सकते।"]))
    if r:
        sec.append(("सूचनाएँ (नोटिफ़िकेशन)", [
            f"• {n} सूचनाएँ दिखाने की अनुमति माँगता है ताकि {d['remind_for']} की याद दिला सके। रिमाइंडर आपके ही डेटा से आपके फ़ोन पर बनता है; कुछ भी कहीं नहीं भेजा जाता।",
            f"• आप {n} की सेटिंग्स में रिमाइंडर बंद कर सकते हैं या फ़ोन की सेटिंग्स में कभी भी सूचनाएँ रोक सकते हैं।"]))
    sec.append(("आपके द्वारा बनाए गए बैकअप", [
        f"• सेटिंग्स में \"Drive पर बैकअप\" वही बैकअप फ़ाइल आपके फ़ोन के Google Drive ऐप को देता है, जो उसे आपके अपने Google Drive में सेव करता है। {n} आपके Google अकाउंट में साइन इन नहीं करता और हम वह फ़ाइल नहीं देख सकते।",
        "• सेटिंग्स में \"बैकअप सेव करें\" आपकी चुनी जगह (जैसे Google Drive या फ़ोन की फ़ाइलें) पर एक CSV फ़ाइल लिखता है। वह फ़ाइल आपके नियंत्रण में है; जिसके साथ आप इसे साझा करेंगे, वह इसे पढ़ सकता है।",
        f"• अगर आपने Android का डिवाइस बैकअप (Google अकाउंट बैकअप या फ़ोन-से-फ़ोन ट्रांसफ़र) चालू किया है, तो उसमें {n} का डेटा शामिल हो सकता है। यह बैकअप Google और आपका फ़ोन संभालते हैं, यह एन्क्रिप्टेड होता है और हम इसे नहीं देख सकते। आप इसे फ़ोन की सेटिंग्स में बंद कर सकते हैं।"]))
    sec.append(("विज्ञापन और Google द्वारा इकट्ठा किया जाने वाला डेटा", [
        f"हम खुद कोई निजी या वित्तीय डेटा इकट्ठा नहीं करते और हमारा कोई सर्वर नहीं है। विज्ञापन दिखाने, उन्हें मापने और धोखाधड़ी रोकने के लिए {n} में मौजूद Google Mobile Ads सॉफ़्टवेयर अपने-आप यह जानकारी इकट्ठा करके Google के साथ साझा करता है:",
        f"• डिवाइस या दूसरी ID: ऐप इंस्टॉलेशन की पहचान, जैसे ऐप सेट ID। {n} Android विज्ञापन ID का इस्तेमाल नहीं करता।",
        f"• अनुमानित जगह: आपके IP पते से अंदाज़ा। {n} आपसे लोकेशन नहीं माँगता।",
        f"• ऐप में गतिविधि: जैसे ऐप खोलना, विज्ञापन देखना या उस पर टैप करना।",
        f"• क्रैश लॉग और डायग्नोस्टिक्स: जैसे विज्ञापन सॉफ़्टवेयर कैसा चल रहा है।",
        f"यह जानकारी भेजते समय एन्क्रिप्टेड रहती है और विज्ञापन, एनालिटिक्स और धोखाधड़ी रोकने के लिए इस्तेमाल होती है। आप {n} में जो डालते हैं (नाम, रकम, तारीख़, नोट) वह इसमें कभी शामिल नहीं होता। Google इसे अपनी नीति के अनुसार संभालता है: https://policies.google.com/privacy और https://policies.google.com/technologies/partner-sites",
        f"यूरोपीय आर्थिक क्षेत्र, यूके और स्विट्ज़रलैंड में Google की सहमति जाँच के बाद ही विज्ञापन माँगा जाता है। जहाँ कानून में ज़रूरी है, वहाँ आप सेटिंग्स → विज्ञापन गोपनीयता विकल्प में अपनी पसंद बदल सकते हैं।",
        f"हमारे गेम की सूची GitHub Pages से डाउनलोड होने वाली एक सार्वजनिक फ़ाइल है; इसके साथ आपके बारे में कुछ नहीं भेजा जाता।"]))
    sec.append(("बच्चे", [f"{n} वयस्कों के लिए है: {d['audience']}। यह 13 साल से कम उम्र के बच्चों के लिए नहीं है।"]))
    sec.append(("अपना डेटा हटाना", [
        f"• ऐप में {d['delete']} हटाएँ।",
        f"• ऐप की स्टोरेज साफ़ करके (Android सेटिंग्स → ऐप्स → {n} → स्टोरेज → स्टोरेज साफ़ करें) या ऐप अनइंस्टॉल करके सब कुछ हटाएँ।",
        "• खुद सेव की गई बैकअप फ़ाइलें उसी जगह से हटाएँ जहाँ आपने उन्हें सेव किया था।"]))
    sec.append(("बदलाव", ["अगर यह नीति बदलती है, तो नया वर्शन नई तारीख के साथ ऐप में और इस पेज पर दिखाया जाएगा।"]))
    sec.append(("संपर्क", [f"गोपनीयता से जुड़े सवाल: {n} की Google Play लिस्टिंग पर दिए गए डेवलपर ईमेल पर लिखें।"]))
    return s, sec


def _terms_en(n, r, d):
    s = [f"{n} Terms of Use", "", f"By using {n} you agree to these terms.", ""]
    sec = [(f"What {n} is", ["• " + b for b in d["tool"]])]
    if r:
        sec.append(("Reminders", [
            "• Reminders depend on your phone: battery saving, \"do not disturb\", blocked notifications, a wrong date or time, or the app being force-stopped can delay or stop them.",
            "• " + d["check"]]))
    else:
        sec.append(("Accuracy", ["• " + d["check"]]))
    sec += [
        ("Your data and backups", [
            f"• {d['data']} are stored only on your phone. If the phone is lost, reset, or the app is uninstalled without a backup, the data cannot be recovered by us.",
            "• Keep regular backups with Settings → Save backup, and keep the backup files safe."]),
        ("No warranty", [f"{n} is provided \"as is\", without warranties. To the extent the law allows, the developer is not liable for losses arising from use of the app or from lost data."]),
        ("Fair use", ["Do not copy, modify or redistribute the app, or use it for anything unlawful."]),
        ("Changes", [f"These terms may be updated; the current version is always in the app and on the {n} website."]),
        ("Law", ["These terms are governed by the laws of India."]),
        ("Contact", [f"Write to the developer email shown on the {n} Google Play listing."]),
    ]
    return s, sec


def _terms_hi(n, r, d):
    s = [f"{n} उपयोग की शर्तें", "", f"{n} इस्तेमाल करके आप इन शर्तों से सहमत होते हैं।", ""]
    sec = [(f"{n} क्या है", ["• " + b for b in d["tool"]])]
    if r:
        sec.append(("रिमाइंडर", [
            "• रिमाइंडर आपके फ़ोन पर निर्भर हैं: बैटरी सेविंग, \"डू नॉट डिस्टर्ब\", बंद सूचनाएँ, गलत तारीख या समय, या ऐप को ज़बरदस्ती बंद करने से वे देर से आ सकते हैं या रुक सकते हैं।",
            "• " + d["check"]]))
    else:
        sec.append(("सटीकता", ["• " + d["check"]]))
    sec += [
        ("आपका डेटा और बैकअप", [
            f"• {d['data']} सिर्फ़ आपके फ़ोन पर रहते हैं। अगर फ़ोन खो जाए, रीसेट हो जाए या बैकअप के बिना ऐप अनइंस्टॉल हो जाए, तो हम डेटा वापस नहीं ला सकते।",
            "• सेटिंग्स → बैकअप सेव करें से नियमित बैकअप लें और बैकअप फ़ाइलें सुरक्षित रखें।"]),
        ("कोई वारंटी नहीं", [f"{n} \"जैसा है\" वैसा ही दिया जाता है, बिना किसी वारंटी के। कानून जितनी अनुमति देता है, उस हद तक ऐप के इस्तेमाल या डेटा खोने से हुए नुकसान के लिए डेवलपर ज़िम्मेदार नहीं है।"]),
        ("सही इस्तेमाल", ["ऐप की नकल, बदलाव या दोबारा वितरण न करें, और इसे किसी गैरकानूनी काम के लिए इस्तेमाल न करें।"]),
        ("बदलाव", [f"ये शर्तें बदल सकती हैं; मौजूदा वर्शन हमेशा ऐप में और {n} की वेबसाइट पर रहता है।"]),
        ("कानून", ["ये शर्तें भारत के कानूनों के अधीन हैं।"]),
        ("संपर्क", [f"{n} की Google Play लिस्टिंग पर दिए गए डेवलपर ईमेल पर लिखें।"]),
    ]
    return s, sec


def _render(parts):
    head, sec = parts
    out = list(head)
    for i, (title, body) in enumerate(sec, 1):
        out.append(f"{i}. {title}")
        out += body
        out.append("")
    return "\n".join(out).rstrip() + "\n"


def write(app_dir, name, reminders, en, hi):
    d = pathlib.Path(app_dir) / "app/src/main/assets/legal"
    d.mkdir(parents=True, exist_ok=True)
    (d / "privacy_en.txt").write_text(_render(_privacy_en(name, reminders, en)), encoding="utf-8")
    (d / "privacy_hi.txt").write_text(_render(_privacy_hi(name, reminders, hi)), encoding="utf-8")
    (d / "terms_en.txt").write_text(_render(_terms_en(name, reminders, en)), encoding="utf-8")
    (d / "terms_hi.txt").write_text(_render(_terms_hi(name, reminders, hi)), encoding="utf-8")
