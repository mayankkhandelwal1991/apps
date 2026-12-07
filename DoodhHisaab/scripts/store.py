#!/usr/bin/env python3
"""DoodhHisaab store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
No more calendar ticks and month-end arguments. DoodhHisaab keeps the hisaab of everything that comes to your home every day: milk, curd, newspaper, water cans, bread and eggs, and the maid or cook. Add each one once with its usual quantity and price. After that, only mark the days that were different, and the month's bill is ready. In English and Hindi.

MARK ONLY WHAT CHANGED
• Every day counts as usual on its own
• Extra milk, half a litre less, or not delivered: one tap with + and −
• Maid or cook: mark absent days
• Weekly off days, like no newspaper on Sunday

THE MONTH'S BILL, CORRECT
• Quantity × price for each day, even when the price changes mid-month
• Fixed monthly pay for help, with optional cut for absent days
• Calendar of the month showing every day at a glance
• Balance across months: billed minus paid

SHARE AND PAY
• Send the bill on WhatsApp with days, quantity, price and the dates it did not come
• Record payments by date; see what is still to pay
• Reminder in the first days of the month for unpaid bills

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

DoodhHisaab is not linked to any dairy, newspaper or agency, and is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
कैलेंडर पर निशान और महीने के आख़िर की बहस अब नहीं। DoodhHisaab हर उस चीज़ का हिसाब रखता है जो रोज़ आपके घर आती है: दूध, दही, अख़बार, पानी की कैन, ब्रेड और अंडे, और बाई या खाना बनाने वाली। हर एक को उसकी रोज़ की मात्रा और दाम के साथ एक बार जोड़ें। उसके बाद सिर्फ़ वे दिन मार्क करें जो अलग थे, और महीने का बिल तैयार। हिंदी और अंग्रेज़ी में।

सिर्फ़ बदलाव मार्क करें
• हर दिन अपने-आप रोज़ जितना गिना जाता है
• ज़्यादा दूध, आधा लीटर कम, या नहीं आया: + और − से एक टैप
• बाई या खाना बनाने वाली: छुट्टी के दिन मार्क करें
• हफ़्ते की छुट्टी, जैसे रविवार को अख़बार नहीं

महीने का सही बिल
• हर दिन की मात्रा × दाम, महीने के बीच दाम बदले तब भी
• काम वालों के लिए महीने की तय रकम, छुट्टी पर कटौती का विकल्प
• महीने का कैलेंडर, हर दिन एक नज़र में
• महीनों का बाकी: कुल बिल घटा कुल भुगतान

भेजें और चुकाएँ
• दिन, मात्रा, दाम और नहीं आने की तारीख़ों के साथ बिल WhatsApp पर भेजें
• तारीख़ के साथ भुगतान दर्ज करें; देखें कितना बाकी है
• महीने के शुरुआती दिनों में बाकी बिलों का रिमाइंडर

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपका डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

DoodhHisaab किसी डेयरी, अख़बार या एजेंसी से जुड़ा नहीं है, और WhatsApp या Meta से भी जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="DoodhHisaab", pkg="com.mayank.doodhhisaab", reminders=True,
    title_en="DoodhHisaab: Milk & Maid Bill", title_hi="DoodhHisaab: दूध का हिसाब",
    short_en="Daily milk, newspaper and maid hisaab. Mark changes, get the month's bill.",
    short_hi="दूध, अख़बार और बाई का रोज़ का हिसाब। बदलाव मार्क करें, महीने का बिल पाएँ।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Milk, curd, newspaper, water, bread and help with usual quantity and price", "Mark extra, less, not delivered or absent days",
              "Monthly bill with price changes, calendar view", "Payments and balance across months",
              "Share the bill on WhatsApp, month-start reminder, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["दूध, दही, अख़बार, पानी, ब्रेड और काम वाले, रोज़ की मात्रा और दाम के साथ", "ज़्यादा, कम, नहीं आया या छुट्टी के दिन मार्क करें",
              "दाम बदलने के साथ महीने का बिल, कैलेंडर", "भुगतान और महीनों का बाकी",
              "बिल WhatsApp पर भेजें, महीने की शुरुआत में रिमाइंडर, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="House & Home", category_why="household deliveries and help, monthly bills",
    target="18+ only",
    tagline="Daily milk, newspaper and household help tracker for Indian homes",
    features=[
        "Items: milk, curd, newspaper, water, bread, maid, cook, other; per-quantity (L, kg, packet, piece, can, copy) or fixed monthly pay",
        "Daily tab: every day counts as usual; +/− to change a day, not delivered / absent, previous days",
        "Price history (new price from a date), weekly off days, start / stop dates",
        "Bills tab: month total per item; item screen with month calendar, bill breakdown, payments, balance",
        "WhatsApp (wa.me) / share bill text; reminder on days 1-5 of the month for unpaid bills",
    ],
))
