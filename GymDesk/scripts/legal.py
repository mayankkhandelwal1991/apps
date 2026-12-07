#!/usr/bin/env python3
"""GymDesk privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "GymDesk", reminders=True, en=dict(
    what="a member, membership and fee tracker for gyms and fitness studios",
    cannot="GymDesk does not read your contacts, does not use your location, camera or microphone, does not take payments and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The plans you set up (name, length and fee) and the members you add: name, optional mobile number, optional batch and note, and joining date.",
        "Each member's memberships (plan, dates and fee), the fees you record (date, amount, mode and an optional note) and the days they checked in.",
    ],
    remind_for="memberships ending in the next few days or ended recently, and fees still due",
    audience="adults (18 and over) running a gym, studio or class",
    delete="a member, a membership, a payment or a plan",
    tool=[
        "GymDesk is a personal record of your members, their memberships and the fees you receive.",
        "It is not a booking, payment or fitness advice service, and it is not affiliated with WhatsApp or Meta.",
    ],
    check="Dates and amounts come from what you enter. The developer is not responsible for fee disputes or messages you send.",
    data="Your plans, members, memberships, fees and check-ins",
), hi=dict(
    what="जिम और फ़िटनेस स्टूडियो के लिए मेंबर, मेंबरशिप और फ़ीस का हिसाब",
    cannot="GymDesk आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपके बनाए प्लान (नाम, अवधि और फ़ीस) और आपके जोड़े मेंबर: नाम, वैकल्पिक मोबाइल नंबर, वैकल्पिक बैच और नोट, और जुड़ने की तारीख़।",
        "हर मेंबर की मेंबरशिप (प्लान, तारीख़ें और फ़ीस), आपकी दर्ज की फ़ीस (तारीख़, रकम, तरीका और वैकल्पिक नोट) और वे दिन जब वे आए।",
    ],
    remind_for="अगले कुछ दिनों में ख़त्म होने वाली या हाल में ख़त्म हुई मेंबरशिप, और बाकी फ़ीस",
    audience="जिम, स्टूडियो या क्लास चलाने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई मेंबर, मेंबरशिप, भुगतान या प्लान",
    tool=[
        "GymDesk आपके मेंबर, उनकी मेंबरशिप और मिली फ़ीस का निजी रिकॉर्ड है।",
        "यह कोई बुकिंग, भुगतान या फ़िटनेस सलाह सेवा नहीं है, और WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="तारीख़ें और रकम आपके डाले गए डेटा से आती हैं। फ़ीस के विवाद या आपके भेजे मैसेज के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके प्लान, मेंबर, मेंबरशिप, फ़ीस और हाज़िरी",
))
print("legal texts written")
