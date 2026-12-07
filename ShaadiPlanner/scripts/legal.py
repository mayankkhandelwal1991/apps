#!/usr/bin/env python3
"""ShaadiPlanner privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "ShaadiPlanner", reminders=True, en=dict(
    what="a planner for weddings and family events: guests, budget, vendors and to-dos",
    cannot="ShaadiPlanner does not read your contacts, does not use your location, camera or microphone, and never sends messages by itself: WhatsApp and SMS open in their own apps and you press send.",
    stores=[
        "The event you plan (name, date, venue and budget).",
        "Your guests (name, side, group, optional mobile number, number of people, reply, whether invited, note).",
        "Vendors (name, category, optional mobile number, agreed amount, balance due date, note) and the payments you record for them, and your to-dos.",
    ],
    remind_for="to-dos that are due and vendor balances due within three days",
    audience="adults (18 and over) planning a wedding or family event",
    delete="a guest, vendor, payment or to-do",
    tool=[
        "ShaadiPlanner is a planning aid. It does not book, pay or contact vendors for you.",
        "Save only the guests' details you are allowed to use for inviting them.",
        "ShaadiPlanner is not affiliated with WhatsApp or Meta.",
    ],
    check="Amounts, dates and counts come from what you enter. Confirm bookings and payments with your vendors.",
    data="Your event, guests, vendors, payments and to-dos",
), hi=dict(
    what="शादी और पारिवारिक कार्यक्रमों की तैयारी का ऐप: मेहमान, बजट, वेंडर और काम",
    cannot="ShaadiPlanner आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, और खुद कभी मैसेज नहीं भेजता: WhatsApp और SMS अपने ऐप में खुलते हैं और भेजना आप दबाते हैं।",
    stores=[
        "आपका कार्यक्रम (नाम, तारीख़, जगह और बजट)।",
        "आपके मेहमान (नाम, पक्ष, समूह, वैकल्पिक मोबाइल नंबर, लोगों की संख्या, जवाब, न्योता दिया या नहीं, नोट)।",
        "वेंडर (नाम, श्रेणी, वैकल्पिक मोबाइल नंबर, तय रकम, बाकी देने की तारीख़, नोट), उनके दर्ज किए भुगतान, और आपके काम।",
    ],
    remind_for="जिन कामों की तारीख़ आ गई है और तीन दिन में देने वाले वेंडर के बाकी पैसे",
    audience="शादी या पारिवारिक कार्यक्रम की तैयारी करने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई मेहमान, वेंडर, भुगतान या काम",
    tool=[
        "ShaadiPlanner तैयारी में मदद करता है। यह आपके लिए वेंडर बुक नहीं करता, पैसे नहीं देता, न उनसे संपर्क करता है।",
        "मेहमानों की सिर्फ़ वही जानकारी सेव करें जो न्योता देने के लिए आप इस्तेमाल कर सकते हैं।",
        "ShaadiPlanner, WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="रकम, तारीख़ें और गिनती आपके डाले गए डेटा से आती हैं। बुकिंग और भुगतान अपने वेंडर से पक्का करें।",
    data="आपका कार्यक्रम, मेहमान, वेंडर, भुगतान और काम",
))
print("legal texts written")
