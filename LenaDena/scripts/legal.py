#!/usr/bin/env python3
"""LenaDena privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "LenaDena", reminders=True, en=dict(
    what="a personal record of money you lend to or borrow from friends, family and colleagues",
    cannot="LenaDena does not read your contacts, does not use your location, camera or microphone, does not collect, hold or transfer money, and never sends messages by itself: WhatsApp and SMS open in their own apps and you press send.",
    stores=[
        "The people you add (name, optional mobile number and note).",
        "The entries you record with them (gave or got, amount, date, note and optional due date).",
    ],
    remind_for="money to get back or repay whose due date is near or past",
    audience="adults (18 and over)",
    delete="a person or an entry",
    tool=[
        "LenaDena is a personal notebook. It does not lend money, arrange loans, charge interest or collect payments, and it is not a financial service.",
        "Records in LenaDena are your own notes, not proof of a debt.",
        "LenaDena is not affiliated with WhatsApp or Meta.",
    ],
    check="Balances come from what you enter.",
    data="Your people and entries",
), hi=dict(
    what="दोस्तों, परिवार और साथियों को दिए या उनसे लिए पैसों का निजी हिसाब",
    cannot="LenaDena आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई पैसा न लेता, न रखता, न भेजता है, और खुद कभी मैसेज नहीं भेजता: WhatsApp और SMS अपने ऐप में खुलते हैं और भेजना आप दबाते हैं।",
    stores=[
        "आपके जोड़े लोग (नाम, वैकल्पिक मोबाइल नंबर और नोट)।",
        "उनके साथ दर्ज एंट्री (दिए या लिए, रकम, तारीख़, नोट और वैकल्पिक तारीख़)।",
    ],
    remind_for="जिन पैसों को वापस लेने या लौटाने की तारीख़ पास है या निकल गई है",
    audience="वयस्क (18 साल और उससे बड़े)",
    delete="कोई व्यक्ति या एंट्री",
    tool=[
        "LenaDena एक निजी डायरी है। यह पैसा उधार नहीं देता, लोन नहीं दिलाता, ब्याज नहीं लेता, भुगतान नहीं वसूलता, और यह कोई वित्तीय सेवा नहीं है।",
        "LenaDena के रिकॉर्ड आपके अपने नोट हैं, किसी कर्ज़ का सबूत नहीं।",
        "LenaDena, WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="बाकी रकम आपके डाले गए डेटा से आती है।",
    data="आपके लोग और एंट्री",
))
print("legal texts written")
