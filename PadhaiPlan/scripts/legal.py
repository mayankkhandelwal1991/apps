#!/usr/bin/env python3
"""PadhaiPlan privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "PadhaiPlan", reminders=True, en=dict(
    what="a study planner app",
    cannot="PadhaiPlan does not use your location, camera, contacts or microphone, and it has no chat, social features or in-app purchases.",
    stores=[
        "The subjects you add: name, icon, colour, exam date and weekly study goal.",
        "The chapters or topics you add: title, target date, when you finished them and how many times you revised them.",
        "Your study sessions: subject, date, minutes studied and an optional note, plus the start time of a running study timer.",
    ],
    remind_for="chapters that are due, exams that are close, and days you have not studied yet",
    audience="students aged 13 and over, and adults preparing for exams",
    delete="a subject, a chapter or a study session",
    tool=[
        "PadhaiPlan is a personal planner for your study time, syllabus and exam dates.",
        "It does not provide study material, coaching, results or exam information, and it is not linked to any school, board, university or exam body.",
    ],
    check="Exam dates and targets come from what you enter. Always check official exam schedules. The developer is not responsible for missed exams or deadlines.",
    data="Your subjects, chapters and study sessions",
), hi=dict(
    what="पढ़ाई की योजना बनाने वाला ऐप",
    cannot="PadhaiPlan आपकी लोकेशन, कैमरा, कॉन्टैक्ट या माइक्रोफ़ोन इस्तेमाल नहीं करता, और इसमें कोई चैट, सोशल फ़ीचर या इन-ऐप खरीदारी नहीं है।",
    stores=[
        "आपके जोड़े गए विषय: नाम, आइकन, रंग, परीक्षा की तारीख़ और हफ़्ते का पढ़ाई लक्ष्य।",
        "आपके जोड़े गए चैप्टर या टॉपिक: शीर्षक, लक्ष्य तारीख़, कब पूरा किया और कितनी बार दोहराया।",
        "आपके पढ़ाई के सत्र: विषय, तारीख़, कितने मिनट पढ़ा और वैकल्पिक नोट, साथ ही चल रहे स्टडी टाइमर का शुरू होने का समय।",
    ],
    remind_for="देय चैप्टर, पास आती परीक्षाओं और जिन दिनों अभी पढ़ाई नहीं हुई",
    audience="13 साल और उससे बड़े विद्यार्थी, और परीक्षा की तैयारी करने वाले वयस्क",
    delete="कोई विषय, चैप्टर या पढ़ाई का सत्र",
    tool=[
        "PadhaiPlan आपकी पढ़ाई के समय, सिलेबस और परीक्षा की तारीख़ों का निजी प्लानर है।",
        "यह पढ़ाई की सामग्री, कोचिंग, रिज़ल्ट या परीक्षा की जानकारी नहीं देता, और किसी स्कूल, बोर्ड, विश्वविद्यालय या परीक्षा संस्था से जुड़ा नहीं है।",
    ],
    check="परीक्षा की तारीख़ें और लक्ष्य आपके डाले गए डेटा से आते हैं। आधिकारिक परीक्षा कार्यक्रम हमेशा जाँचें। छूटी परीक्षा या समय-सीमा के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके विषय, चैप्टर और पढ़ाई के सत्र",
))
print("legal texts written")
