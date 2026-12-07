#!/usr/bin/env python3
"""SocietyBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "SocietyBook", reminders=True, en=dict(
    what="a maintenance collection and expense record app for housing societies, apartments and resident welfare associations",
    cannot="SocietyBook does not read your contacts, does not use your location, camera or microphone, does not collect or transfer any money, and never sends messages by itself: WhatsApp and SMS open in their own apps and you press send.",
    stores=[
        "The society's name and opening fund balance, and the flats you add (number, monthly maintenance, optional owner and tenant names, mobile number and note).",
        "Maintenance payments (month, amount, date, mode, note), special charges, and expenses (date, category, amount, who was paid, mode, note).",
    ],
    remind_for="flats that have not paid this month's maintenance",
    audience="adults (18 and over) who manage or keep accounts for a housing society",
    delete="a flat, payment, charge or expense",
    tool=[
        "SocietyBook is a record-keeping aid. It does not replace audited accounts, statutory registers or the bye-laws of your society.",
        "Before saving residents' names and mobile numbers, make sure your society is allowed to use them for this purpose.",
        "SocietyBook is not affiliated with WhatsApp or Meta.",
    ],
    check="Balances and dues come from what you enter. Check them against your bank statement and receipts.",
    data="Your society's flats, payments, charges and expenses",
), hi=dict(
    what="हाउसिंग सोसाइटी, अपार्टमेंट और RWA के लिए मेंटेनेंस वसूली और खर्च का हिसाब रखने का ऐप",
    cannot="SocietyBook आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई पैसा न लेता, न भेजता है, और खुद कभी मैसेज नहीं भेजता: WhatsApp और SMS अपने ऐप में खुलते हैं और भेजना आप दबाते हैं।",
    stores=[
        "सोसाइटी का नाम और फ़ंड का शुरुआती बैलेंस, और आपके जोड़े फ़्लैट (नंबर, हर महीने का मेंटेनेंस, वैकल्पिक मालिक और किरायेदार का नाम, मोबाइल नंबर और नोट)।",
        "मेंटेनेंस भुगतान (महीना, रकम, तारीख़, तरीका, नोट), विशेष शुल्क, और खर्च (तारीख़, श्रेणी, रकम, किसे दिया, तरीका, नोट)।",
    ],
    remind_for="जिन फ़्लैट ने इस महीने का मेंटेनेंस नहीं दिया",
    audience="हाउसिंग सोसाइटी का प्रबंधन या हिसाब रखने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई फ़्लैट, भुगतान, शुल्क या खर्च",
    tool=[
        "SocietyBook हिसाब रखने में मदद करता है। यह ऑडिट किए खातों, क़ानूनी रजिस्टर या आपकी सोसाइटी के उपनियमों की जगह नहीं लेता।",
        "निवासियों के नाम और मोबाइल नंबर सेव करने से पहले पक्का करें कि आपकी सोसाइटी इस काम के लिए उनका इस्तेमाल कर सकती है।",
        "SocietyBook, WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="बैलेंस और बकाया आपके डाले गए डेटा से आते हैं। इन्हें अपने बैंक स्टेटमेंट और रसीदों से मिलाएँ।",
    data="आपकी सोसाइटी के फ़्लैट, भुगतान, शुल्क और खर्च",
))
print("legal texts written")
