#!/usr/bin/env python3
"""SocietyBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Keep your housing society's maintenance and expenses without registers or spreadsheets. SocietyBook lists every flat with its monthly maintenance, shows who has paid this month and who hasn't, records every expense from the guard's salary to lift repairs, and keeps the fund balance up to date. Send polite reminders and receipts on WhatsApp. For secretaries, treasurers and RWAs of apartments and small societies. In English and Hindi.

MAINTENANCE COLLECTION
• This month: ₹38,000 of ₹48,000 collected, 6 flats pending
• Add many flats at once: A-101, A-102, A-103…
• Payments by cash, UPI, cheque or bank; part payments and advance months
• Older unpaid months shown per flat
• Change a flat's maintenance from any month; stop billing when a flat leaves

SPECIAL CHARGES
• One-time charges on every flat, like a painting fund or Diwali collection

EXPENSES
• Security, cleaning, electricity, water, lift, repairs, garden, staff salary, events
• Month total and split by category

ACCOUNTS
• Fund balance: opening + collected − spent
• Month-by-month in and out
• All pending dues, flat by flat
• Share a short monthly statement in the residents' group

WHATSAPP REMINDERS AND RECEIPTS
• A polite reminder or a payment receipt, ready to send
• Opens WhatsApp or WhatsApp Business with the message typed; you press send

DAILY REMINDER
• From the 1st to the 15th, one notification at the time you choose: how many flats haven't paid

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your records stay on your phone. Save a backup file (CSV) and restore it on a new phone

Not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
सोसाइटी का मेंटेनेंस और खर्च अब रजिस्टर या स्प्रेडशीट के बिना। SocietyBook हर फ़्लैट को उसके हर महीने के मेंटेनेंस के साथ रखता है, दिखाता है इस महीने किसने दिया और किसने नहीं, गार्ड के वेतन से लेकर लिफ़्ट की मरम्मत तक हर खर्च दर्ज करता है, और फ़ंड का बैलेंस हमेशा सही रखता है। WhatsApp पर विनम्र रिमाइंडर और रसीद भेजें। अपार्टमेंट और छोटी सोसाइटी के सेक्रेटरी, ट्रेज़रर और RWA के लिए। हिंदी और अंग्रेज़ी में।

मेंटेनेंस वसूली
• इस महीने: ₹48,000 में से ₹38,000 जमा, 6 फ़्लैट बाकी
• एक साथ कई फ़्लैट जोड़ें: A-101, A-102, A-103…
• नकद, UPI, चेक या बैंक से भुगतान; आंशिक और एडवांस महीने
• हर फ़्लैट के पुराने बाकी महीने
• किसी भी महीने से मेंटेनेंस बदलें; फ़्लैट हटे तो बिल बंद करें

विशेष शुल्क
• हर फ़्लैट पर एक बार का शुल्क, जैसे पेंटिंग फ़ंड या दिवाली चंदा

खर्च
• सुरक्षा, सफ़ाई, बिजली, पानी, लिफ़्ट, मरम्मत, बगीचा, स्टाफ़ वेतन, कार्यक्रम
• महीने का कुल और श्रेणी के अनुसार

हिसाब
• फ़ंड बैलेंस: शुरुआती + जमा − खर्च
• हर महीने आए और गए पैसे
• सभी बकाया, फ़्लैट के अनुसार
• निवासियों के ग्रुप में महीने का छोटा हिसाब शेयर करें

WhatsApp रिमाइंडर और रसीद
• विनम्र रिमाइंडर या भुगतान की रसीद, भेजने के लिए तैयार
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं

रोज़ का रिमाइंडर
• 1 से 15 तारीख़ तक, आपके चुने समय पर एक सूचना: कितने फ़्लैट ने नहीं दिया

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपका हिसाब आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV) सेव करें और नए फ़ोन पर रीस्टोर करें

WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="SocietyBook", pkg="com.mayank.societybook", reminders=True,
    title_en="SocietyBook: Society Hisaab", title_hi="SocietyBook: मेंटेनेंस हिसाब",
    short_en="Housing society maintenance collection, expenses and fund balance. Offline.",
    short_hi="सोसाइटी का मेंटेनेंस, खर्च और फ़ंड बैलेंस। बिना इंटरनेट।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Flats with monthly maintenance; add many at once", "Who paid this month; part and advance payments",
              "Special charges on every flat", "Expenses by category and fund balance",
              "WhatsApp reminders, receipts and monthly statement; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["हर महीने के मेंटेनेंस के साथ फ़्लैट; एक साथ कई जोड़ें", "इस महीने किसने दिया; आंशिक और एडवांस भुगतान",
              "हर फ़्लैट पर विशेष शुल्क", "श्रेणी के अनुसार खर्च और फ़ंड बैलेंस",
              "WhatsApp रिमाइंडर, रसीद और महीने का हिसाब; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="House & Home", category_why="housing society maintenance and expense records",
    target="18+ only",
    tagline="Housing society maintenance and expense book",
    features=[
        "Society setup (name, opening fund balance, starting month)",
        "Flats (number, maintenance with rate history, owner, tenant, phone, note); add many at once; stop / resume billing",
        "Collection tab: month switcher, pending hero, due / paid / all filter, older dues; payments by month with part / advance",
        "Special charges added to every flat's bill for a month",
        "Expenses tab: categories, payees, month total by category",
        "Accounts tab: fund balance, 12-month in/out, dues by flat, share statement",
        "WhatsApp reminder and receipt per flat; daily reminder 1st–15th; CSV backup",
    ],
))
