#!/usr/bin/env python3
"""TuitionFees privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "TuitionFees", reminders=True, en=dict(
    what="a student, attendance and fee tracker for tutors and coaching classes",
    cannot="TuitionFees does not read your contacts, does not use your location, camera or microphone, does not take payments and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The batches you set up (name, days, time and usual fee) and the students you add: name, optional parent's name, optional mobile number, batch, note, joining and leaving dates, and monthly fee.",
        "The fees you record (month, date, amount, mode and an optional note) and the attendance you mark.",
    ],
    remind_for="today's classes and, early in the month, fees still due",
    audience="adults (18 and over) who teach or run classes; it is not meant to be used by students",
    delete="a student, a payment or a batch",
    tool=[
        "TuitionFees is a personal record of your students, their attendance and the fees you receive.",
        "It is not a school management, payment or education service, and it is not affiliated with WhatsApp or Meta.",
    ],
    check="Dates and amounts come from what you enter. The developer is not responsible for fee disputes or messages you send.",
    data="Your batches, students, fees and attendance",
), hi=dict(
    what="ट्यूटर और कोचिंग क्लास के लिए छात्र, हाज़िरी और फ़ीस का हिसाब",
    cannot="TuitionFees आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपके बनाए बैच (नाम, दिन, समय और सामान्य फ़ीस) और आपके जोड़े छात्र: नाम, वैकल्पिक माता-पिता का नाम, वैकल्पिक मोबाइल नंबर, बैच, नोट, जुड़ने और छोड़ने की तारीख़, और मासिक फ़ीस।",
        "आपकी दर्ज की फ़ीस (महीना, तारीख़, रकम, तरीका और वैकल्पिक नोट) और आपकी लगाई हाज़िरी।",
    ],
    remind_for="आज की क्लास और, महीने की शुरुआत में, बाकी फ़ीस",
    audience="पढ़ाने वाले या क्लास चलाने वाले वयस्क (18 साल और उससे बड़े); यह छात्रों के इस्तेमाल के लिए नहीं है",
    delete="कोई छात्र, भुगतान या बैच",
    tool=[
        "TuitionFees आपके छात्रों, उनकी हाज़िरी और मिली फ़ीस का निजी रिकॉर्ड है।",
        "यह कोई स्कूल मैनेजमेंट, भुगतान या शिक्षा सेवा नहीं है, और WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="तारीख़ें और रकम आपके डाले गए डेटा से आती हैं। फ़ीस के विवाद या आपके भेजे मैसेज के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके बैच, छात्र, फ़ीस और हाज़िरी",
))
print("legal texts written")
