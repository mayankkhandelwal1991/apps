#!/usr/bin/env python3
"""OrderBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "OrderBook", reminders=True, en=dict(
    what="an order and delivery tracker for small businesses",
    cannot="OrderBook does not read your contacts, does not use your location, camera or microphone, does not take payments and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The orders you add: customer name, optional mobile number, what was ordered, details, price, date and time needed, status and booking date.",
        "The payments you record against each order: date, amount, mode and an optional note.",
    ],
    remind_for="late orders, orders due today and tomorrow, and money still to collect for delivered orders",
    audience="adults (18 and over) running a home or small business",
    delete="an order or a payment",
    tool=[
        "OrderBook is a personal record of the orders you take and the payments you receive.",
        "It is not a marketplace, payment service or delivery service, and it is not affiliated with WhatsApp or Meta.",
    ],
    check="Dates and amounts come from what you enter. The developer is not responsible for missed orders, payment disputes or messages you send.",
    data="Your orders and payments",
), hi=dict(
    what="छोटे व्यापार के लिए ऑर्डर और डिलीवरी ट्रैकर",
    cannot="OrderBook आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपके जोड़े गए ऑर्डर: ग्राहक का नाम, वैकल्पिक मोबाइल नंबर, क्या ऑर्डर है, विवरण, दाम, किस तारीख़ और समय चाहिए, स्थिति और बुकिंग की तारीख़।",
        "हर ऑर्डर पर आपके दर्ज किए भुगतान: तारीख़, रकम, तरीका और वैकल्पिक नोट।",
    ],
    remind_for="देर वाले ऑर्डर, आज और कल के ऑर्डर, और पहुँचाए ऑर्डर का बाकी पैसा",
    audience="घर से या छोटा व्यापार चलाने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई ऑर्डर या भुगतान",
    tool=[
        "OrderBook आपके लिए गए ऑर्डर और मिले भुगतान का निजी रिकॉर्ड है।",
        "यह कोई मार्केटप्लेस, भुगतान सेवा या डिलीवरी सेवा नहीं है, और WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="तारीख़ें और रकम आपके डाले गए डेटा से आती हैं। छूटे ऑर्डर, भुगतान के विवाद या आपके भेजे मैसेज के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके ऑर्डर और भुगतान",
))
print("legal texts written")
