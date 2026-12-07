#!/usr/bin/env python3
"""TiffinBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Run your tiffin service without the register. TiffinBook knows every customer's meals and plan, tells you how many tiffins to make today for breakfast, lunch and dinner, and works out each customer's monthly bill with skipped and extra tiffins. For tiffin services, mess, PG kitchens and home cooks. In English and Hindi.

TODAY'S KITCHEN COUNT
• Tiffins to make for each meal, worked out from every customer's plan
• Tap a meal to mark it skipped; ± for extra tiffins
• Mark days ahead when a customer says "no lunch tomorrow"
• Weekly offs, like no tiffin on Sunday

MONTHLY BILLS, DONE
• Per-tiffin price or a fixed monthly plan
• Skipped tiffins cut from the plan if you want; extra tiffins added
• Price change from a date, without touching old months
• Calendar of each customer's month at a glance

DUES AND PAYMENTS
• Total to collect and who owes it
• Payments by cash, UPI or bank, with date
• Send the bill on WhatsApp with tiffins, skips, amount and balance
• Daily reminder with today's count; dues reminder at the start of the month

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your customers stay on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

TiffinBook is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
टिफ़िन सेवा रजिस्टर के बिना चलाएँ। TiffinBook हर ग्राहक का खाना और प्लान जानता है, बताता है कि आज नाश्ते, लंच और डिनर के कितने टिफ़िन बनाने हैं, और छोड़े और ज़्यादा टिफ़िन के साथ हर ग्राहक का महीने का बिल बनाता है। टिफ़िन सेवा, मेस, PG किचन और घर से खाना बनाने वालों के लिए। हिंदी और अंग्रेज़ी में।

आज की रसोई की गिनती
• हर ग्राहक के प्लान से हर खाने के टिफ़िन की गिनती
• छोड़ा मार्क करने के लिए खाने पर टैप करें; ज़्यादा टिफ़िन के लिए ±
• ग्राहक कहे "कल लंच नहीं" तो आगे का दिन भी मार्क करें
• हफ़्ते की छुट्टी, जैसे रविवार को टिफ़िन नहीं

महीने का बिल, तैयार
• प्रति टिफ़िन दाम या महीने का तय प्लान
• चाहें तो छोड़े टिफ़िन प्लान से कटें; ज़्यादा टिफ़िन जुड़ें
• किसी तारीख़ से नया दाम, पुराने महीने वैसे ही
• हर ग्राहक के महीने का कैलेंडर एक नज़र में

बकाया और भुगतान
• कुल कितना वसूलना है और किससे
• नकद, UPI या बैंक से भुगतान, तारीख़ के साथ
• टिफ़िन, छोड़े, रकम और बकाया के साथ बिल WhatsApp पर भेजें
• आज की गिनती का रोज़ का रिमाइंडर; महीने की शुरुआत में बकाया का रिमाइंडर

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके ग्राहक आपके फ़ोन पर ही रहते हैं। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

TiffinBook, WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="TiffinBook", pkg="com.mayank.tiffinbook", reminders=True,
    title_en="TiffinBook: Tiffin & Mess", title_hi="TiffinBook: टिफ़िन और मेस",
    short_en="Daily tiffin count, skips and monthly bills for tiffin services and mess.",
    short_hi="टिफ़िन सेवा और मेस के लिए रोज़ की गिनती, छोड़े टिफ़िन और महीने का बिल।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Customers with breakfast, lunch, dinner and tiffins per meal", "Today's tiffin count; mark skipped or extra tiffins, days ahead too",
              "Per-tiffin price or monthly plan, price change from a date", "Dues, payments by cash / UPI / bank",
              "Send the bill on WhatsApp, daily count reminder, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["ग्राहक: नाश्ता, लंच, डिनर और हर खाने के टिफ़िन", "आज की गिनती; छोड़े या ज़्यादा टिफ़िन, आगे के दिन भी",
              "प्रति टिफ़िन दाम या महीने का प्लान, तारीख़ से नया दाम", "बकाया, नकद / UPI / बैंक से भुगतान",
              "बिल WhatsApp पर भेजें, रोज़ की गिनती का रिमाइंडर, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="customer and billing records for food businesses",
    target="18+ only",
    tagline="Tiffin service and mess manager for Indian home kitchens",
    features=[
        "Customers: meals (breakfast / lunch / dinner), tiffins per meal, days, per-tiffin or monthly plan, price history, start / stop",
        "Kitchen tab: tiffin count per meal for any day; tap to skip, ± for extra; search",
        "Dues tab: total to collect, month billed / received / tiffins; customer screen with month calendar, payments, balance",
        "Monthly plan with optional cut for skipped tiffins; extra tiffins added",
        "WhatsApp (wa.me) / share bill; daily reminder with today's count and month-start dues",
    ],
))
