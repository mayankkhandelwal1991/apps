#!/usr/bin/env python3
"""StaffBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "StaffBook", reminders=True, en=dict(
    what="a staff attendance and salary app",
    cannot="StaffBook does not use your location, camera, contacts or microphone, it does not read your staff's phones, and it has no chat, social features or in-app purchases.",
    stores=[
        "The staff you add: name, optional phone number, role, monthly salary or daily wage, joining and leaving dates and an optional note.",
        "The attendance you mark for each day: present, half day, absent, paid leave or unpaid leave.",
        "Money entries you record: salary paid, advances, bonuses, overtime and deductions, with date, amount and an optional note.",
    ],
    remind_for="attendance not yet marked today and salaries still to pay at the start of the month",
    audience="adults (18 and over) who employ staff, such as shop owners, small businesses and households",
    delete="a staff member, a day's attendance or a money entry",
    tool=[
        "StaffBook is a personal record of attendance and pay for the staff you employ.",
        "It is not a payroll service and does not work out tax, PF, ESI, minimum wage or other legal deductions, and it does not make payments.",
    ],
    check="Salaries are calculated from what you enter. Check the amounts before paying and follow the labour laws that apply to you. The developer is not responsible for payment mistakes or disputes.",
    data="Your staff, attendance and money entries",
), hi=dict(
    what="स्टाफ़ की हाज़िरी और तनख़्वाह का ऐप",
    cannot="StaffBook आपकी लोकेशन, कैमरा, कॉन्टैक्ट या माइक्रोफ़ोन इस्तेमाल नहीं करता, आपके स्टाफ़ के फ़ोन से कुछ नहीं पढ़ता, और इसमें कोई चैट, सोशल फ़ीचर या इन-ऐप खरीदारी नहीं है।",
    stores=[
        "आपके जोड़े गए स्टाफ़: नाम, वैकल्पिक फ़ोन नंबर, काम, महीने की तनख़्वाह या रोज़ की मज़दूरी, जॉइन करने और छोड़ने की तारीख़ और वैकल्पिक नोट।",
        "हर दिन की लगाई गई हाज़िरी: हाज़िर, आधा दिन, ग़ैरहाज़िर, सवेतन छुट्टी या बिना वेतन छुट्टी।",
        "आपकी दर्ज की गई रकम: दी गई तनख़्वाह, एडवांस, बोनस, ओवरटाइम और कटौती, तारीख़, रकम और वैकल्पिक नोट के साथ।",
    ],
    remind_for="आज की बाकी हाज़िरी और महीने की शुरुआत में बाकी तनख़्वाह",
    audience="स्टाफ़ रखने वाले वयस्क (18 साल और उससे बड़े), जैसे दुकानदार, छोटे व्यापार और घर",
    delete="कोई स्टाफ़, किसी दिन की हाज़िरी या कोई रकम की एंट्री",
    tool=[
        "StaffBook आपके रखे स्टाफ़ की हाज़िरी और भुगतान का निजी रिकॉर्ड है।",
        "यह पेरोल सेवा नहीं है, टैक्स, PF, ESI, न्यूनतम वेतन या अन्य कानूनी कटौती नहीं निकालता, और कोई भुगतान नहीं करता।",
    ],
    check="तनख़्वाह आपके डाले गए डेटा से निकाली जाती है। भुगतान से पहले रकम जाँचें और आप पर लागू श्रम कानूनों का पालन करें। भुगतान की गलती या विवाद के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपका स्टाफ़, हाज़िरी और रकम की एंट्री",
))
print("legal texts written")
