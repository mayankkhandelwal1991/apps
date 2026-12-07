#!/usr/bin/env python3
"""LenaDena store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Lent ₹2,000 to a friend last month? Paid for a colleague's lunch? Borrowed from your cousin? LenaDena remembers, so you don't have to. Note money you gave or got in seconds, set a date to get it back, and send a polite reminder on WhatsApp when it's due. In English and Hindi.

AT A GLANCE
• You'll get ₹8,500 · You'll give ₹1,200
• Everyone with an open balance, soonest due first
• Filter: to get, to give, settled

EVERY PERSON
• "I gave" and "I got" with amount, date and note
• Balance after every entry
• An optional date to get it back, or to repay
• Mark all settled in one tap

REMINDERS
• One notification at the time you choose when a return date is near or past
• A polite WhatsApp or SMS reminder, ready to send; you press send
• Share the full hisaab with the person

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your records stay on your phone. Save a backup file (CSV) and restore it on a new phone

LenaDena is a personal notebook only. It does not lend money, arrange loans or collect payments. Not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
पिछले महीने दोस्त को ₹2,000 दिए? साथी का खाना भरा? भाई से उधार लिया? LenaDena याद रखता है, ताकि आपको न रखना पड़े। दिए या लिए पैसे सेकंडों में लिखें, वापस लेने की तारीख़ रखें, और तारीख़ आने पर WhatsApp पर विनम्र रिमाइंडर भेजें। हिंदी और अंग्रेज़ी में।

एक नज़र में
• आपको मिलेंगे ₹8,500 · आपको देने हैं ₹1,200
• जिनका हिसाब बाकी है, सबसे पास की तारीख़ पहले
• छाँटें: लेने हैं, देने हैं, हिसाब साफ़

हर व्यक्ति
• "मैंने दिए" और "मैंने लिए" रकम, तारीख़ और नोट के साथ
• हर एंट्री के बाद बाकी रकम
• वापस लेने या लौटाने की वैकल्पिक तारीख़
• एक टैप में हिसाब बराबर करें

रिमाइंडर
• तारीख़ पास आने या निकलने पर आपके चुने समय पर एक सूचना
• विनम्र WhatsApp या SMS रिमाइंडर, भेजने के लिए तैयार; भेजना आप दबाते हैं
• पूरा हिसाब उस व्यक्ति के साथ शेयर करें

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपका हिसाब आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV) सेव करें और नए फ़ोन पर रीस्टोर करें

LenaDena सिर्फ़ निजी डायरी है। यह पैसा उधार नहीं देता, लोन नहीं दिलाता और भुगतान नहीं वसूलता। WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="LenaDena", pkg="com.mayank.lenadena", reminders=True,
    title_en="LenaDena: Udhaar Diary", title_hi="LenaDena: उधार डायरी",
    short_en="Remember money you lent or borrowed from friends, with reminders. Offline.",
    short_hi="दोस्तों को दिए या उनसे लिए पैसे याद रखें, रिमाइंडर के साथ। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["You'll get / you'll give totals", "\"I gave\" and \"I got\" entries with running balance",
              "Return and repay dates with reminders", "Polite WhatsApp / SMS reminders; share the hisaab",
              "Mark settled; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["आपको मिलेंगे / देने हैं का कुल", "\"मैंने दिए\" और \"मैंने लिए\" एंट्री, बाकी रकम के साथ",
              "वापस लेने और लौटाने की तारीख़, रिमाइंडर के साथ", "विनम्र WhatsApp / SMS रिमाइंडर; हिसाब शेयर करें",
              "हिसाब बराबर करें; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Finance", category_why="personal record of money lent and borrowed (no money handled)",
    target="18+ only",
    policy_notes="""No sensitive-permission declaration is needed.
**Financial features** declaration: LenaDena is a personal notebook only (no loans, payments or money transfer). If Play asks, choose *My app doesn't provide any financial features*; the listing and terms say it does not lend money or arrange loans.""",
    tagline="Personal lend and borrow diary",
    features=[
        "People (name, phone, note) with you'll get / you'll give totals, filters and search",
        "Person screen: I gave / I got entries with running balance, due dates, settle, share hisaab",
        "WhatsApp / SMS reminder templates for getting back or repaying",
        "Daily reminder for due dates within 2 days or past; CSV backup",
    ],
))
