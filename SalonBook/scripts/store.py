#!/usr/bin/env python3
"""SalonBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Run your salon from your phone. SalonBook keeps your appointments and walk-ins for the day, bills each visit with its services, shows what you earned today and this month, remembers every customer's history, and sends booking confirmations and reminders on WhatsApp. For salons, beauty parlours, barber shops, spas, mehendi and makeup artists. In English and Hindi.

APPOINTMENTS AND WALK-INS
• Day schedule with time, services, staff and status
• Book in seconds: search a customer or add a new one, tick the services
• Walk-in now: one tap for customers at the counter
• Done, didn't come or cancelled

BILLING
• Services with prices and time, like Haircut ₹150 · 30 min
• Discount, amount received and cash / UPI / card
• Part payments: what's still to collect, per customer and in total

CUSTOMERS
• Every customer's visits, total spent and dues
• Book again from their page; call or WhatsApp them

EARNINGS
• Received today and this month, by payment mode
• Top services, earnings by staff and by day, average bill

WHATSAPP MESSAGES READY TO SEND
• Booking confirmation, appointment reminder and thank-you with the bill
• Opens WhatsApp or WhatsApp Business with the message typed; you press send. Or SMS or any app

DAILY REMINDER
• One notification at the time you choose: today's bookings and tomorrow's to confirm

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your customers stay on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

SalonBook is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
अपना सैलून फ़ोन से चलाएँ। SalonBook दिन के अपॉइंटमेंट और वॉक-इन रखता है, हर विज़िट का सर्विस के साथ बिल बनाता है, आज और इस महीने की कमाई दिखाता है, हर ग्राहक का इतिहास याद रखता है, और WhatsApp पर बुकिंग कन्फ़र्मेशन और रिमाइंडर भेजता है। सैलून, ब्यूटी पार्लर, नाई की दुकान, स्पा, मेहंदी और मेकअप आर्टिस्ट के लिए। हिंदी और अंग्रेज़ी में।

अपॉइंटमेंट और वॉक-इन
• समय, सर्विस, स्टाफ़ और स्थिति के साथ दिन का शेड्यूल
• सेकंडों में बुक करें: ग्राहक खोजें या नया जोड़ें, सर्विस चुनें
• अभी वॉक-इन: काउंटर पर आए ग्राहक के लिए एक टैप
• पूरा, नहीं आए या रद्द

बिलिंग
• दाम और समय के साथ सर्विस, जैसे हेयरकट ₹150 · 30 मिनट
• छूट, मिली रकम और नकद / UPI / कार्ड
• आंशिक भुगतान: हर ग्राहक से और कुल कितना लेना बाकी

ग्राहक
• हर ग्राहक की विज़िट, कुल ख़र्च और बकाया
• उनके पेज से फिर बुक करें; कॉल या WhatsApp करें

कमाई
• आज और इस महीने मिली रकम, भुगतान के तरीके के हिसाब से
• सबसे ज़्यादा सर्विस, स्टाफ़ और दिन के हिसाब से कमाई, औसत बिल

भेजने के लिए तैयार WhatsApp मैसेज
• बुकिंग कन्फ़र्मेशन, अपॉइंटमेंट रिमाइंडर और बिल के साथ धन्यवाद
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं। या SMS या कोई भी ऐप

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना: आज की बुकिंग और कल की कन्फ़र्म करने वाली

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके ग्राहक आपके फ़ोन पर ही रहते हैं। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

SalonBook, WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="SalonBook", pkg="com.mayank.salonbook", reminders=True,
    title_en="SalonBook: Salon Appointments", title_hi="SalonBook: सैलून बुकिंग",
    short_en="Salon & parlour bookings, walk-ins, billing and earnings. Offline, no sign-up.",
    short_hi="सैलून और पार्लर की बुकिंग, वॉक-इन, बिल और कमाई। ऑफ़लाइन, बिना साइन-अप।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Day schedule with bookings and walk-ins", "Services with price and time; billing with discount and payment mode",
              "Customers with visit history, spend and dues", "Earnings by day, service, staff and payment mode",
              "WhatsApp booking confirmation, reminder and thank-you; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["बुकिंग और वॉक-इन के साथ दिन का शेड्यूल", "दाम और समय के साथ सर्विस; छूट और भुगतान के तरीके के साथ बिल",
              "विज़िट इतिहास, ख़र्च और बकाया के साथ ग्राहक", "दिन, सर्विस, स्टाफ़ और भुगतान के तरीके के हिसाब से कमाई",
              "WhatsApp पर बुकिंग कन्फ़र्मेशन, रिमाइंडर और धन्यवाद; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="appointment and billing records for salons and parlours",
    target="18+ only",
    tagline="Appointment, billing and earnings manager for salons and beauty parlours",
    features=[
        "Services (name, price, minutes; hide old ones; starter list) and customers (phone, note)",
        "Schedule tab: day switcher, bookings and walk-ins with status, today's received and dues",
        "Visit: services with prices kept, done with discount / received / mode, didn't come, cancelled, WhatsApp messages",
        "Customers tab: search, visits, last / next visit, spend and dues; book again",
        "Earnings tab: month received by mode, top services, staff, days, dues; daily reminder for today's and tomorrow's bookings",
    ],
))
