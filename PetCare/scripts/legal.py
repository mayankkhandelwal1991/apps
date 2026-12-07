#!/usr/bin/env python3
"""PetCare privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "PetCare", reminders=True, en=dict(
    what="a care record and reminder app for pets: vaccines, deworming, vet visits, medicines, grooming and food",
    cannot="PetCare does not read your contacts, does not use your location, camera or microphone, and never contacts a vet by itself: calls open in your phone app.",
    stores=[
        "The pets you add (name, species, breed, sex, optional birth date, vet's name and phone, note).",
        "Care records (type, what, date, cost, next due date, note) and weights.",
    ],
    remind_for="vaccines, deworming and other care due within three days or overdue",
    audience="adults (18 and over) who look after pets",
    delete="a pet, record or weight",
    tool=[
        "PetCare is a record-keeping aid, not veterinary advice. Vaccine and deworming schedules differ by animal, age and region: follow your vet's advice.",
        "Suggested next dates are only a starting point; change them to what your vet recommends.",
    ],
    check="Dates and amounts come from what you enter. Check them with your vet's records.",
    data="Your pets, care records and weights",
), hi=dict(
    what="पालतू जानवरों की देखभाल का रिकॉर्ड और रिमाइंडर ऐप: टीके, कीड़े की दवा, डॉक्टर विज़िट, दवाएँ, ग्रूमिंग और खाना",
    cannot="PetCare आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, और खुद कभी डॉक्टर से संपर्क नहीं करता: कॉल आपके फ़ोन ऐप में खुलती है।",
    stores=[
        "आपके जोड़े पालतू (नाम, प्रजाति, नस्ल, लिंग, वैकल्पिक जन्म तारीख़, डॉक्टर का नाम और फ़ोन, नोट)।",
        "देखभाल के रिकॉर्ड (प्रकार, क्या, तारीख़, ख़र्च, अगली तारीख़, नोट) और वज़न।",
    ],
    remind_for="तीन दिन में आने वाले या छूटे टीके, कीड़े की दवा और दूसरी देखभाल",
    audience="पालतू जानवरों की देखभाल करने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई पालतू, रिकॉर्ड या वज़न",
    tool=[
        "PetCare रिकॉर्ड रखने में मदद करता है, यह पशु-चिकित्सा सलाह नहीं है। टीके और कीड़े की दवा का समय जानवर, उम्र और इलाक़े के अनुसार अलग होता है: अपने डॉक्टर की सलाह मानें।",
        "सुझाई गई अगली तारीख़ें सिर्फ़ शुरुआत हैं; इन्हें डॉक्टर की बताई तारीख़ से बदलें।",
    ],
    check="तारीख़ें और रकम आपके डाले गए डेटा से आती हैं। इन्हें अपने डॉक्टर के रिकॉर्ड से मिलाएँ।",
    data="आपके पालतू, देखभाल के रिकॉर्ड और वज़न",
))
print("legal texts written")
