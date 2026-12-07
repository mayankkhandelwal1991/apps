#!/usr/bin/env python3
"""TiffinBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "TiffinBook", reminders=True, en=dict(
    what="a customer, meal count and dues tracker for tiffin services and mess kitchens",
    cannot="TiffinBook does not read your contacts, does not use your location, camera or microphone, does not take payments and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The customers you add: name, optional mobile number, an optional address or note, meals, tiffins per meal, plan, prices and the dates they apply from, days, and start and stop dates.",
        "The meals you mark as different (skipped or extra) and the payments you record: date, amount, mode and an optional note.",
    ],
    remind_for="today's tiffin count for each meal and, in the first days of each month, the money still to collect",
    audience="adults (18 and over) running a tiffin service, mess or home kitchen",
    delete="a customer, a changed meal or a payment",
    tool=[
        "TiffinBook is a personal record of your customers, the tiffins you give and the payments you receive.",
        "It is not a food ordering, delivery or payment service, and it is not affiliated with WhatsApp or Meta.",
    ],
    check="Counts and bills come from what you enter. The developer is not responsible for missed meals, payment disputes or messages you send.",
    data="Your customers, meals and payments",
), hi=dict(
    what="टिफ़िन सेवा और मेस के लिए ग्राहक, खाने की गिनती और बकाया का हिसाब",
    cannot="TiffinBook आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपके जोड़े ग्राहक: नाम, वैकल्पिक मोबाइल नंबर, वैकल्पिक पता या नोट, खाना, हर खाने के टिफ़िन, प्लान, दाम और वे कब से लागू हैं, दिन, और शुरू और बंद होने की तारीख़।",
        "आपके मार्क किए अलग खाने (छोड़े या ज़्यादा) और आपके दर्ज किए भुगतान: तारीख़, रकम, तरीका और वैकल्पिक नोट।",
    ],
    remind_for="आज हर खाने के टिफ़िन की गिनती और, हर महीने के शुरुआती दिनों में, वसूलने वाला पैसा",
    audience="टिफ़िन सेवा, मेस या होम किचन चलाने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई ग्राहक, बदला हुआ खाना या भुगतान",
    tool=[
        "TiffinBook आपके ग्राहकों, दिए टिफ़िन और मिले भुगतान का निजी रिकॉर्ड है।",
        "यह कोई खाना ऑर्डर, डिलीवरी या भुगतान सेवा नहीं है, और WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="गिनती और बिल आपके डाले गए डेटा से बनते हैं। छूटे खाने, भुगतान के विवाद या आपके भेजे मैसेज के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके ग्राहक, खाने और भुगतान",
))
print("legal texts written")
