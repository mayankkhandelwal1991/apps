#!/usr/bin/env python3
"""SalonBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "SalonBook", reminders=True, en=dict(
    what="an appointment, customer and earnings tracker for salons and beauty parlours",
    cannot="SalonBook does not read your contacts, does not use your location, camera or microphone, does not take payments and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The services you set up (name, price and time) and the customers you save: name, optional mobile number and note.",
        "Each booking or walk-in: date, time, services and prices, staff name, status, discount, amount received, payment mode and an optional note.",
    ],
    remind_for="today's and tomorrow's bookings",
    audience="adults (18 and over) running a salon, parlour or similar business",
    delete="a visit, a customer or a service",
    tool=[
        "SalonBook is a personal record of your bookings, customers and the money you receive.",
        "It is not an online booking, payment or marketing service, and it is not affiliated with WhatsApp or Meta.",
    ],
    check="Times and amounts come from what you enter. The developer is not responsible for disputes or messages you send.",
    data="Your services, customers and visits",
), hi=dict(
    what="सैलून और ब्यूटी पार्लर के लिए अपॉइंटमेंट, ग्राहक और कमाई का हिसाब",
    cannot="SalonBook आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपकी बनाई सर्विस (नाम, दाम और समय) और आपके सेव किए ग्राहक: नाम, वैकल्पिक मोबाइल नंबर और नोट।",
        "हर बुकिंग या वॉक-इन: तारीख़, समय, सर्विस और दाम, स्टाफ़ का नाम, स्थिति, छूट, मिली रकम, भुगतान का तरीका और वैकल्पिक नोट।",
    ],
    remind_for="आज की और कल की बुकिंग",
    audience="सैलून, पार्लर या ऐसा कारोबार चलाने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई विज़िट, ग्राहक या सर्विस",
    tool=[
        "SalonBook आपकी बुकिंग, ग्राहकों और मिली रकम का निजी रिकॉर्ड है।",
        "यह कोई ऑनलाइन बुकिंग, भुगतान या मार्केटिंग सेवा नहीं है, और WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="समय और रकम आपके डाले गए डेटा से आते हैं। विवाद या आपके भेजे मैसेज के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपकी सर्विस, ग्राहक और विज़िट",
))
print("legal texts written")
