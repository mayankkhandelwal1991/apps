#!/usr/bin/env python3
"""KiraayaBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Stop keeping rent in a notebook. KiraayaBook adds each tenant's rent every month on its own, shows who has paid and who is late, and reminds you on time. For flats, rooms, PGs, shops and offices. In English and Hindi.

RENT THAT ADDS ITSELF
• Add a tenant with monthly rent, the day it is due and the month it starts
• Rent is added on the due date every month until the tenant moves out
• Change the rent any time; earlier months stay as they were
• Waive or change a single month when you need to

WHO HAS PAID, WHO IS LATE
• Home screen: total still to collect, late tenants first, then due soon and paid up
• Partial payments and advances are handled: payments clear the oldest dues first
• Add electricity, water, maintenance, repair or late-fee charges to any tenant
• Daily reminder notification when rent is due in 3 days or is late

RECEIPTS AND REMINDERS ON WHATSAPP
• Record payments by cash, UPI, bank transfer or cheque
• Share a rent receipt with one tap through WhatsApp, SMS or any app
• Send a polite rent reminder message to a tenant
• Call a tenant straight from their page

MONTHLY COLLECTIONS
• See what you received each month against the rent and charges billed
• Totals by payment mode

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Does not read your SMS, contacts or bank accounts
• Your data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

KiraayaBook is a record-keeping app. It does not collect rent or process payments, and its receipts are not a rent agreement or a tax document.
"""

FULL_HI = """
किराये का हिसाब अब डायरी में नहीं। KiraayaBook हर किरायेदार का किराया हर महीने अपने-आप जोड़ता है, दिखाता है किसने दिया और किसका बाकी है, और समय पर याद दिलाता है। फ़्लैट, कमरे, PG, दुकान और ऑफ़िस के लिए। हिंदी और अंग्रेज़ी में।

किराया अपने-आप जुड़ता है
• किरायेदार, महीने का किराया, देय तारीख़ और शुरू होने का महीना डालें
• किरायेदार के खाली करने तक हर महीने देय तारीख़ पर किराया जुड़ता है
• किराया कभी भी बदलें; पिछले महीने वैसे ही रहेंगे
• ज़रूरत हो तो किसी एक महीने का किराया माफ़ करें या बदलें

किसने दिया, किसका बाकी
• होम स्क्रीन: कुल वसूलना बाकी, पहले देर वाले, फिर जल्द देय और पूरा भुगतान वाले
• आंशिक भुगतान और एडवांस का हिसाब: भुगतान पहले सबसे पुराने बकाये में जाता है
• किसी भी किरायेदार पर बिजली, पानी, मेंटेनेंस, रिपेयर या लेट फ़ीस जोड़ें
• किराया 3 दिन में देय हो या देर हो जाए तो रोज़ रिमाइंडर

WhatsApp पर रसीद और रिमाइंडर
• नकद, UPI, बैंक ट्रांसफ़र या चेक से मिला भुगतान दर्ज करें
• एक टैप में WhatsApp, SMS या किसी भी ऐप से किराया रसीद भेजें
• किरायेदार को विनम्र रिमाइंडर संदेश भेजें
• किरायेदार के पेज से सीधे कॉल करें

महीने की वसूली
• हर महीने कितना मिला और कितना किराया व खर्च बना, देखें
• भुगतान के तरीके के हिसाब से कुल

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके SMS, कॉन्टैक्ट या बैंक अकाउंट नहीं पढ़ता
• आपका डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

KiraayaBook रिकॉर्ड रखने का ऐप है। यह किराया वसूल या भुगतान प्रोसेस नहीं करता, और इसकी रसीदें किरायानामा या टैक्स दस्तावेज़ नहीं हैं।
"""

write(ROOT, dict(
    name="KiraayaBook", pkg="com.mayank.kiraayabook", reminders=True,
    title_en="KiraayaBook: Rent Tracker", title_hi="KiraayaBook: किराया हिसाब",
    short_en="Rent tracker for landlords: monthly rent, dues, receipts & reminders.",
    short_hi="मकान-मालिकों के लिए किराया हिसाब: हर महीने किराया, बकाया, रसीद और रिमाइंडर।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Tenants with monthly rent added automatically", "Late, due soon and paid-up at a glance",
              "Payments, partial payments, advances and extra charges", "Receipts and reminders through WhatsApp or SMS",
              "Monthly collections, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["किरायेदार और हर महीने अपने-आप जुड़ता किराया", "देर, जल्द देय और पूरा भुगतान एक नज़र में",
              "भुगतान, आंशिक भुगतान, एडवांस और अतिरिक्त खर्च", "WhatsApp या SMS से रसीद और रिमाइंडर",
              "महीने की वसूली, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="House & Home", category_why="rent records for landlords; no payments are made in the app",
    tagline="Rent tracker for Indian landlords",
    features=[
        "Tenants (unit, rent, due day 1-28, deposit, phone, start / move-out); rent rows added monthly (unique per month, waive instead of delete)",
        "Extra charges (electricity, water, maintenance, repair, late fee); payments by cash / UPI / bank / cheque",
        "Balance with payments applied to the oldest dues first; late / due soon / paid up / advance",
        "Daily reminder (WorkManager) when rent is due within 3 days or late; share receipt / reminder text; dial tenant",
        "Collections per month vs billed, by payment mode",
    ],
))
