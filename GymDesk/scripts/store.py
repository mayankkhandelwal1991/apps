#!/usr/bin/env python3
"""GymDesk store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Stop losing members to forgotten renewals. GymDesk keeps every member with their plan, start and end date and fee, shows whose membership ends this week, who has expired and who still has to pay, and sends polite reminders on WhatsApp. For gyms, yoga and dance studios, martial arts and sports academies, and personal trainers. In English and Hindi.

MEMBERS AT A GLANCE
• Active, ending this week and expired, with days left
• Search by name, batch or phone; filters for ending, expired and fees due
• Batches like Morning 6 am or Zumba
• Daily check-in in one tap; visits this month

PLANS AND RENEWALS
• Your plans: monthly, quarterly, half-yearly, yearly or any number of days
• Renew in two taps: the new period starts right after the old one
• Change a plan's fee any time; memberships already sold stay as they were

FEES AND DUES
• Record fees by cash, UPI or bank; part payments and advance
• Fees due for every member and in total
• Fees tab: money received this month, new joins and renewals

WHATSAPP MESSAGES READY TO SEND
• Renewal reminder, fee reminder and welcome message
• Opens WhatsApp or WhatsApp Business with the message typed; you press send. Or SMS or any app

DAILY REMINDER
• One notification at the time you choose: memberships ending soon or just ended, and fees due

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your members stay on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

GymDesk is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
भूले हुए रिन्यूअल की वजह से मेंबर न खोएँ। GymDesk हर मेंबर को उसके प्लान, शुरू और ख़त्म होने की तारीख़ और फ़ीस के साथ रखता है, दिखाता है किसकी मेंबरशिप इस हफ़्ते ख़त्म हो रही है, किसकी ख़त्म हो चुकी है और किसकी फ़ीस बाकी है, और WhatsApp पर विनम्र रिमाइंडर भेजता है। जिम, योग और डांस स्टूडियो, मार्शल आर्ट और स्पोर्ट्स अकादमी, और पर्सनल ट्रेनर के लिए। हिंदी और अंग्रेज़ी में।

मेंबर एक नज़र में
• एक्टिव, इस हफ़्ते ख़त्म होने वाले और ख़त्म हो चुके, बचे दिनों के साथ
• नाम, बैच या फ़ोन से खोजें; ख़त्म होने वाले, ख़त्म और फ़ीस बाकी के फ़िल्टर
• बैच जैसे सुबह 6 बजे या ज़ुम्बा
• एक टैप में रोज़ की हाज़िरी; इस महीने कितनी बार आए

प्लान और रिन्यूअल
• आपके प्लान: मासिक, तिमाही, छमाही, सालाना या कितने भी दिन
• दो टैप में रिन्यू: नई अवधि पुरानी के ठीक बाद शुरू
• प्लान की फ़ीस कभी भी बदलें; पहले बेची मेंबरशिप वैसी ही रहती हैं

फ़ीस और बकाया
• नकद, UPI या बैंक से फ़ीस दर्ज करें; आंशिक भुगतान और एडवांस
• हर मेंबर की और कुल बाकी फ़ीस
• फ़ीस टैब: इस महीने मिली फ़ीस, नए मेंबर और रिन्यूअल

भेजने के लिए तैयार WhatsApp मैसेज
• रिन्यूअल रिमाइंडर, फ़ीस रिमाइंडर और स्वागत मैसेज
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं। या SMS या कोई भी ऐप

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना: जल्द ख़त्म होने वाली या अभी ख़त्म हुई मेंबरशिप, और बाकी फ़ीस

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके मेंबर आपके फ़ोन पर ही रहते हैं। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

GymDesk, WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="GymDesk", pkg="com.mayank.gymdesk", reminders=True,
    title_en="GymDesk: Gym Member Manager", title_hi="GymDesk: जिम मेंबर मैनेजर",
    short_en="Gym members, renewals, fees and WhatsApp reminders. Offline, no sign-up.",
    short_hi="जिम मेंबर, रिन्यूअल, फ़ीस और WhatsApp रिमाइंडर। ऑफ़लाइन, बिना साइन-अप।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Members with plan, batch, start and end date", "Ending this week, expired and fees-due lists",
              "Plans: months or days, renew in two taps", "Fees by cash / UPI / bank, dues, monthly totals",
              "WhatsApp renewal and fee reminders, daily check-in, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["प्लान, बैच, शुरू और ख़त्म की तारीख़ के साथ मेंबर", "इस हफ़्ते ख़त्म, ख़त्म हो चुकी और फ़ीस बाकी की सूची",
              "प्लान: महीने या दिन, दो टैप में रिन्यू", "नकद / UPI / बैंक से फ़ीस, बकाया, महीने का जोड़",
              "WhatsApp पर रिन्यूअल और फ़ीस रिमाइंडर, रोज़ की हाज़िरी, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="member and fee records for gyms and studios",
    target="18+ only",
    tagline="Member, renewal and fee manager for gyms and fitness studios",
    features=[
        "Plans (months or days, fee; hide old plans) and members (phone, batch, note, joined date)",
        "Members tab: active / ending this week / expired / fees due, search, one-tap daily check-in",
        "Member screen: renew (starts after the current period), memberships and fees history, part payments and advance",
        "Fees tab: received this month by mode, new joins, renewals, dues list",
        "WhatsApp (wa.me) / SMS / share: renewal, fee and welcome messages; daily reminder for ending memberships and dues",
    ],
))
