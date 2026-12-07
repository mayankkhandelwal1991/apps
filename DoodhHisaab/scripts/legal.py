#!/usr/bin/env python3
"""DoodhHisaab privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "DoodhHisaab", reminders=True, en=dict(
    what="a tracker for daily home deliveries (milk, newspaper, water) and household help",
    cannot="DoodhHisaab does not read your contacts, does not use your location, camera or microphone, does not take payments and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The items and help you add: name, type, how they are paid, usual quantity, prices and the dates they apply from, delivery days, start and stop dates, and an optional mobile number.",
        "The days you mark as different (more, less, not delivered or absent) and the payments you record: date, amount and an optional note.",
    ],
    remind_for="last month's bills that still have money to pay, in the first days of each month",
    audience="adults (18 and over) managing a household",
    delete="an item, a changed day or a payment",
    tool=[
        "DoodhHisaab is a personal record of daily deliveries, household help and what you pay for them.",
        "It is not a delivery or payment service and is not linked to any dairy, newspaper or agency. It is not affiliated with WhatsApp or Meta.",
    ],
    check="Bills come from what you enter. Check them with the person you pay; the developer is not responsible for disputes about quantities or amounts.",
    data="Your items, days and payments",
), hi=dict(
    what="रोज़ की घरेलू डिलीवरी (दूध, अख़बार, पानी) और घर के काम वालों का हिसाब रखने का ऐप",
    cannot="DoodhHisaab आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपकी जोड़ी चीज़ें और काम वाले: नाम, प्रकार, भुगतान का तरीका, रोज़ की मात्रा, दाम और वे कब से लागू हैं, आने के दिन, शुरू और बंद होने की तारीख़, और वैकल्पिक मोबाइल नंबर।",
        "आपके मार्क किए अलग दिन (ज़्यादा, कम, नहीं आया या छुट्टी) और आपके दर्ज किए भुगतान: तारीख़, रकम और वैकल्पिक नोट।",
    ],
    remind_for="पिछले महीने के वे बिल जिनका पैसा चुकाना बाकी है, हर महीने के शुरुआती दिनों में",
    audience="घर का हिसाब रखने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई चीज़, बदला हुआ दिन या भुगतान",
    tool=[
        "DoodhHisaab रोज़ की डिलीवरी, घर के काम वालों और उनके भुगतान का आपका निजी रिकॉर्ड है।",
        "यह कोई डिलीवरी या भुगतान सेवा नहीं है और किसी डेयरी, अख़बार या एजेंसी से जुड़ा नहीं है। यह WhatsApp या Meta से भी जुड़ा नहीं है।",
    ],
    check="बिल आपके डाले गए डेटा से बनते हैं। जिन्हें भुगतान करते हैं उनसे मिला लें; मात्रा या रकम के विवाद के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपकी चीज़ें, दिन और भुगतान",
))
print("legal texts written")
