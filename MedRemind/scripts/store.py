#!/usr/bin/env python3
"""MedRemind store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Never miss a dose again, yours or your parents'. MedRemind alerts you at every medicine time, lets you mark each dose taken or skipped, keeps one list for the whole family, and reminds you to buy more before a medicine runs out. In English and Hindi.

AN ALERT AT EVERY DOSE TIME
• Once, twice, three times a day or any times you set
• Every day or chosen weekdays; ongoing or a course of N days
• Before food, after food, with food or empty stomach
• Notification buttons: Taken, or remind me in 10 minutes

TODAY AT A GLANCE
• All doses of the day by time, for everyone or one person
• ✓ taken, ✕ skipped, missed ones highlighted
• "All taken" for a time in one tap; look back at any day

THE WHOLE FAMILY
• Add yourself, Papa, Maa, kids… each with their own medicines
• Share a person's medicine list with a doctor or caretaker

REFILLS AND COURSES
• Count tablets, capsules, ml, drops or puffs; each dose taken counts off the stock
• "Running low" before it runs out, with the days it will last
• Reminder when a course ends; pause or stop a medicine and keep its history
• Last 14 days of each medicine: taken, skipped, missed

DAILY SUMMARY
• One notification at the time you choose: medicines running low, courses ending and doses not marked yesterday

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission. Your health data never leaves your phone
• Save a backup file (CSV) and restore it on a new phone

MedRemind is a reminder tool, not medical advice. Always follow your doctor's instructions.
"""

FULL_HI = """
अब कोई दवा न छूटे, न आपकी, न माता-पिता की। MedRemind हर दवा के समय अलर्ट करता है, हर खुराक को ली या छोड़ी दर्ज करने देता है, पूरे परिवार की एक सूची रखता है, और दवा ख़त्म होने से पहले ख़रीदने की याद दिलाता है। हिंदी और अंग्रेज़ी में।

हर दवा के समय अलर्ट
• दिन में एक, दो, तीन बार या आपके चुने कोई भी समय
• रोज़ या चुने हुए दिन; लगातार या N दिन का कोर्स
• खाने से पहले, खाने के बाद, खाने के साथ या ख़ाली पेट
• सूचना में बटन: ले ली, या 10 मिनट में फिर याद दिलाएँ

आज एक नज़र में
• दिन की सारी दवाइयाँ समय के हिसाब से, सबकी या किसी एक की
• ✓ ली, ✕ छोड़ी, छूटी हुई अलग दिखती हैं
• एक समय की "सब ले लीं" एक टैप में; कोई भी पिछला दिन देखें

पूरा परिवार
• खुद को, पापा, माँ, बच्चों को जोड़ें… हर किसी की अपनी दवाइयाँ
• किसी की दवाओं की सूची डॉक्टर या देखभाल करने वाले को शेयर करें

रीफ़िल और कोर्स
• गोली, कैप्सूल, ml, बूँद या पफ़ गिनें; हर ली गई खुराक स्टॉक से घटती है
• ख़त्म होने से पहले "ख़त्म होने वाली", कितने दिन चलेगी के साथ
• कोर्स पूरा होने पर रिमाइंडर; दवा रोकें या बंद करें, इतिहास बना रहे
• हर दवा के पिछले 14 दिन: ली, छोड़ी, छूटी

रोज़ का सारांश
• आपके चुने समय पर एक सूचना: ख़त्म होने वाली दवाइयाँ, पूरे होते कोर्स और कल दर्ज न हुई खुराकें

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति। आपकी सेहत की जानकारी आपके फ़ोन से बाहर नहीं जाती
• बैकअप फ़ाइल (CSV) सेव करें और नए फ़ोन पर रीस्टोर करें

MedRemind एक रिमाइंडर टूल है, चिकित्सा सलाह नहीं। हमेशा अपने डॉक्टर के निर्देश मानें।
"""

write(ROOT, dict(
    name="MedRemind", pkg="com.mayank.medremind", reminders=True,
    title_en="MedRemind: Pill Reminder", title_hi="MedRemind: दवा रिमाइंडर",
    short_en="Medicine reminders for the whole family, with refill alerts. Offline.",
    short_hi="पूरे परिवार के लिए दवा रिमाइंडर, रीफ़िल अलर्ट के साथ। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["An alert at every dose time with Taken and Snooze", "Today's doses by time: taken, skipped, missed",
              "Medicines for each family member, share the list", "Stock count with running-low and course-end reminders",
              "Last 14 days per medicine; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["हर दवा के समय अलर्ट, ले ली और बाद में के बटन के साथ", "आज की दवाइयाँ समय के हिसाब से: ली, छोड़ी, छूटी",
              "परिवार के हर सदस्य की दवाइयाँ, सूची शेयर करें", "स्टॉक गिनती, ख़त्म होने और कोर्स पूरा होने के रिमाइंडर",
              "हर दवा के पिछले 14 दिन; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Medical", category_why="medicine reminders and refill tracking (complete the Health apps declaration in Play Console)",
    target="18+ only",
    extra_permissions=[
        "| `SCHEDULE_EXACT_ALARM` | Dose alerts at the exact medicine time. Not granted by default on Android 14+; the app asks the user and falls back to inexact alarms. |",
        "| `RECEIVE_BOOT_COMPLETED` | Set the next dose alarm again after the phone restarts. |",
    ],
    policy_notes="""**Health apps declaration** (App content → Health apps): select *Medication and treatment management* (reminders, refill tracking).
It is not a medical device and gives no medical advice; the disclaimer is in the app, listing and terms.
Data safety: health info (medicines, doses) is stored **only on the device** and never transmitted, so it is *not collected*.
Exact alarms: `SCHEDULE_EXACT_ALARM` is user-granted (no Play declaration needed; `USE_EXACT_ALARM` is **not** used).""",
    tagline="Medicine reminders and refill tracking for the whole family",
    features=[
        "Family members (name, emoji) and medicines (form, dose, times, weekdays, food timing, start, course end, stock, note)",
        "Dose alarms: one exact (or inexact if not allowed) alarm at the next dose time; notification with Taken and Snooze 10 min; re-set after boot / time change",
        "Today tab: doses by time with taken / skipped / missed, all taken, person filter, any day, low-stock card",
        "Medicine screen: stock and days left, add stock, pause / stop, last 14 days adherence, share",
        "Daily summary reminder: running low, course ending, doses not marked yesterday",
    ],
))
