#!/usr/bin/env python3
"""OrderBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Stop keeping orders in WhatsApp chats and notebooks. OrderBook keeps every order with its date, time, price and advance, shows what to make and deliver today and tomorrow, and tells you how much money is still to collect. For home bakers and cake makers, tailors and boutiques, caterers and tiffin services, mehendi artists, florists, gift, craft and print shops. In English and Hindi.

ORDERS BY DAY
• Late, today, tomorrow and later, with the delivery time
• Status in one tap: new, making, ready, delivered or cancelled
• Details for each order: design, size, message, address, measurements
• Repeat an order for a regular customer in one tap; earlier customers fill in by name

ADVANCE AND BALANCE
• Price, advance and every later payment by cash, UPI or bank
• Balance worked out for each order
• Money tab: total still to collect, who owes it, money received this month

WHATSAPP MESSAGES READY TO SEND
• Order confirmation with date, time, price, advance and balance
• "Your order is ready" and payment reminder messages
• Opens WhatsApp or WhatsApp Business with the message typed; you press send. Or SMS or any app

DAILY REMINDER
• One notification at the time you choose: late orders, today's and tomorrow's orders, and money to collect

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your orders stay on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

OrderBook is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
ऑर्डर WhatsApp चैट और कॉपी में रखना बंद करें। OrderBook हर ऑर्डर को उसकी तारीख़, समय, दाम और एडवांस के साथ रखता है, दिखाता है कि आज और कल क्या बनाना और पहुँचाना है, और बताता है कितना पैसा अभी वसूलना बाकी है। होम बेकर और केक बनाने वाले, दर्ज़ी और बुटीक, कैटरर और टिफ़िन सेवा, मेहंदी आर्टिस्ट, फ़्लोरिस्ट, गिफ़्ट, हस्तकला और प्रिंट की दुकानों के लिए। हिंदी और अंग्रेज़ी में।

दिन के हिसाब से ऑर्डर
• देर वाले, आज, कल और बाद के, डिलीवरी के समय के साथ
• एक टैप में स्थिति: नया, बन रहा, तैयार, पहुँचाया या रद्द
• हर ऑर्डर का विवरण: डिज़ाइन, साइज़, संदेश, पता, नाप
• नियमित ग्राहक का ऑर्डर एक टैप में दोहराएँ; पुराने ग्राहक नाम से भर जाते हैं

एडवांस और बाकी
• दाम, एडवांस और बाद का हर भुगतान नकद, UPI या बैंक से
• हर ऑर्डर का बाकी पैसा अपने-आप
• पैसा टैब: कुल कितना वसूलना है, किससे, और इस महीने कितना मिला

भेजने के लिए तैयार WhatsApp मैसेज
• तारीख़, समय, दाम, एडवांस और बाकी के साथ ऑर्डर कन्फ़र्मेशन
• "आपका ऑर्डर तैयार है" और भुगतान याद के मैसेज
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं। या SMS या कोई भी ऐप

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना: देर वाले, आज और कल के ऑर्डर, और वसूलने वाला पैसा

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके ऑर्डर आपके फ़ोन पर ही रहते हैं। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

OrderBook, WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="OrderBook", pkg="com.mayank.orderbook", reminders=True,
    title_en="OrderBook: Order Tracker", title_hi="OrderBook: ऑर्डर ट्रैकर",
    short_en="Orders by day, advance and balance, WhatsApp updates. For home businesses.",
    short_hi="दिन के हिसाब से ऑर्डर, एडवांस और बाकी, WhatsApp अपडेट। घरेलू व्यापार के लिए।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Orders by day: late, today, tomorrow, later, with time", "Status: new, making, ready, delivered, cancelled",
              "Advance, payments and balance; money still to collect", "WhatsApp confirmation, ready and payment messages",
              "Repeat orders, daily reminder, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["दिन के हिसाब से ऑर्डर: देर वाले, आज, कल, बाद के, समय के साथ", "स्थिति: नया, बन रहा, तैयार, पहुँचाया, रद्द",
              "एडवांस, भुगतान और बाकी; वसूलने वाला पैसा", "WhatsApp पर कन्फ़र्मेशन, तैयार और भुगतान मैसेज",
              "ऑर्डर दोहराएँ, रोज़ का रिमाइंडर, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="order and payment tracking for home businesses",
    target="18+ only",
    tagline="Order and delivery tracker for Indian home businesses",
    features=[
        "Orders: customer (name autocompletes from earlier orders), phone, item, details, price, due date and optional time, status",
        "Home: late / today / tomorrow / later groups, search, delivered and cancelled filters, one-tap next status, repeat order",
        "Payments: advance on create, later payments (cash, UPI, bank), balance; Money tab with dues and monthly received / booked / delivered",
        "WhatsApp (wa.me) / SMS / share messages: confirmation, ready, payment reminder",
        "Daily reminder (WorkManager): late, today, tomorrow, and total due on delivered orders",
    ],
))
