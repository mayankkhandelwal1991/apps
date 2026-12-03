#!/usr/bin/env python3
"""PadhaiPlan store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Know exactly what to study today. PadhaiPlan keeps your subjects, chapters and exam dates in one place, times your study sessions and shows your progress, so you finish the syllabus before the exam. For school, college, board exams and competitive exam preparation. In English and Hindi.

SYLLABUS CHECKLIST
• Add your subjects with an icon and colour
• Add chapters or topics and tick them off as you finish
• Give chapters a target date; overdue ones are shown first
• Mark chapters as revised and see how many times you went over them
• See how much of each subject's syllabus is done

STUDY TIMER AND STREAKS
• Start a timer for a subject with one tap; it keeps running even if you close the app
• Stop and save, or add study time by hand
• A daily streak for every day you study
• Set a weekly study goal for each subject and see your daily target

EXAM COUNTDOWN AND REMINDERS
• Add exam dates and see how many days are left
• One daily reminder at the time you choose: chapters due, exams within a week, or a nudge if you have not studied yet

PROGRESS
• Study minutes for the last 7 days as a simple chart
• This week by subject against your goal
• Recent study sessions

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission, no chat or social features
• Your data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

PadhaiPlan is a personal planner. It does not provide study material and is not linked to any school, board or exam body.
"""

FULL_HI = """
जानें आज क्या पढ़ना है। PadhaiPlan आपके विषय, चैप्टर और परीक्षा की तारीख़ें एक जगह रखता है, पढ़ाई का समय मापता है और आपकी प्रगति दिखाता है, ताकि परीक्षा से पहले सिलेबस पूरा हो। स्कूल, कॉलेज, बोर्ड परीक्षा और प्रतियोगी परीक्षा की तैयारी के लिए। हिंदी और अंग्रेज़ी में।

सिलेबस चेकलिस्ट
• आइकन और रंग के साथ अपने विषय जोड़ें
• चैप्टर या टॉपिक जोड़ें और पूरे होते ही टिक करें
• चैप्टर को लक्ष्य तारीख़ दें; देर वाले सबसे ऊपर दिखते हैं
• दोहराए गए चैप्टर मार्क करें और देखें कितनी बार दोहराया
• देखें हर विषय का कितना सिलेबस पूरा हुआ

स्टडी टाइमर और लय
• एक टैप में किसी विषय का टाइमर शुरू करें; ऐप बंद करने पर भी चलता रहता है
• रोकें और सेव करें, या पढ़ाई का समय खुद जोड़ें
• हर दिन पढ़ने पर रोज़ की लय (स्ट्रीक)
• हर विषय का हफ़्ते का लक्ष्य रखें और रोज़ का लक्ष्य देखें

परीक्षा काउंटडाउन और रिमाइंडर
• परीक्षा की तारीख़ जोड़ें और देखें कितने दिन बाकी हैं
• आपके चुने समय पर रोज़ एक रिमाइंडर: देय चैप्टर, एक हफ़्ते में आने वाली परीक्षा, या आज पढ़ाई न हुई हो तो याद

प्रगति
• पिछले 7 दिनों की पढ़ाई का आसान चार्ट
• इस हफ़्ते विषय के हिसाब से, लक्ष्य के मुकाबले
• हाल के पढ़ाई सत्र

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति, न चैट या सोशल फ़ीचर
• आपका डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

PadhaiPlan निजी प्लानर है। यह पढ़ाई की सामग्री नहीं देता और किसी स्कूल, बोर्ड या परीक्षा संस्था से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="PadhaiPlan", pkg="com.mayank.padhaiplan", reminders=True,
    title_en="PadhaiPlan: Study Planner", title_hi="PadhaiPlan: स्टडी प्लानर",
    short_en="Study planner: syllabus checklist, study timer, streaks and exam countdown.",
    short_hi="स्टडी प्लानर: सिलेबस चेकलिस्ट, स्टडी टाइमर, लय और परीक्षा काउंटडाउन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Subjects with chapter checklist and syllabus progress", "Study timer that keeps running, plus manual time",
              "Daily streak and weekly goals", "Exam countdown and daily reminder",
              "7-day progress chart, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["विषय, चैप्टर चेकलिस्ट और सिलेबस प्रगति", "लगातार चलने वाला स्टडी टाइमर और खुद जोड़ा समय",
              "रोज़ की लय और हफ़्ते के लक्ष्य", "परीक्षा काउंटडाउन और रोज़ का रिमाइंडर",
              "7 दिन का प्रगति चार्ट, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Education", category_why="study planner for students",
    target="13-15, 16-17 and 18+ (not under 13, so the Families policy does not apply)",
    tagline="Study planner for Indian students",
    features=[
        "Subjects (icon, colour, exam date, weekly goal) with chapter checklist, target dates, revision count",
        "Study timer stored in Room (survives the app closing); manual time entry",
        "Today: minutes vs daily goal, streak, chapters due within 2 days, exams within 30 days",
        "Daily reminder (WorkManager): chapters due, exams within 7 days, or a nudge if not studied today",
        "Progress: 7-day bar chart, this week by subject vs goal, recent sessions",
    ],
))
