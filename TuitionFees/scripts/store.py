#!/usr/bin/env python3
"""TuitionFees store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Stop chasing fees in a notebook. TuitionFees keeps your students in batches with their monthly fee, lets you mark attendance in a few taps, shows who has paid this month and who hasn't, and sends polite fee reminders, attendance and receipts to parents on WhatsApp. For home tutors, coaching classes, and music, dance, art and sports teachers. In English and Hindi.

ATTENDANCE IN A FEW TAPS
• Today's batches with their students: P for present, A for absent
• "Rest present" marks everyone left in one tap
• Go back to any earlier day; month-wise attendance and absent dates for each student

MONTHLY FEES
• Each student's fee from the month they joined, with earlier dues carried
• Fees tab: pending and collected for the month, who paid, who didn't
• Part payments, any month (including advance), cash, UPI or bank
• Fee changes from a chosen month; old months stay as they were
• Mark a student as left: no fee after that month

BATCHES
• Class 10 Maths at 5 pm, Mon to Sat; Guitar beginners on weekends
• A usual fee per batch is filled in for new students

WHATSAPP MESSAGES READY TO SEND
• Fee reminder, monthly attendance and payment receipt for parents
• Opens WhatsApp or WhatsApp Business with the message typed; you press send. Or SMS or any app

DAILY REMINDER
• One notification at the time you choose: today's classes and, early in the month, fees still due

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your students stay on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

TuitionFees is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
कॉपी में फ़ीस का हिसाब रखना छोड़ें। TuitionFees आपके छात्रों को बैच और मासिक फ़ीस के साथ रखता है, कुछ टैप में हाज़िरी लगवाता है, दिखाता है इस महीने किसने फ़ीस दी और किसने नहीं, और माता-पिता को WhatsApp पर विनम्र फ़ीस रिमाइंडर, हाज़िरी और रसीद भेजता है। होम ट्यूटर, कोचिंग क्लास, और संगीत, डांस, आर्ट और खेल सिखाने वालों के लिए। हिंदी और अंग्रेज़ी में।

कुछ टैप में हाज़िरी
• आज के बैच और उनके छात्र: हाज़िर के लिए P, ग़ैरहाज़िर के लिए A
• "बाकी सब हाज़िर" एक टैप में
• किसी भी पिछले दिन पर जाएँ; हर छात्र की महीने की हाज़िरी और ग़ैरहाज़िर तारीख़ें

मासिक फ़ीस
• जुड़ने के महीने से हर छात्र की फ़ीस, पिछला बकाया साथ में
• फ़ीस टैब: महीने की बाकी और मिली फ़ीस, किसने दी, किसने नहीं
• आंशिक भुगतान, किसी भी महीने के लिए (एडवांस भी), नकद, UPI या बैंक
• चुने महीने से फ़ीस बदलें; पुराने महीने वैसे ही रहते हैं
• छात्र ने छोड़ दिया तो उसके बाद कोई फ़ीस नहीं

बैच
• कक्षा 10 गणित शाम 5 बजे, सोम से शनि; गिटार शुरुआती वीकेंड पर
• बैच की सामान्य फ़ीस नए छात्रों के लिए अपने आप भरती है

भेजने के लिए तैयार WhatsApp मैसेज
• माता-पिता के लिए फ़ीस रिमाइंडर, महीने की हाज़िरी और भुगतान की रसीद
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं। या SMS या कोई भी ऐप

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना: आज की क्लास और, महीने की शुरुआत में, बाकी फ़ीस

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके छात्र आपके फ़ोन पर ही रहते हैं। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

TuitionFees, WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="TuitionFees", pkg="com.mayank.tuitionfees", reminders=True,
    title_en="TuitionFees: Tuition Manager", title_hi="TuitionFees: ट्यूशन फ़ीस हिसाब",
    short_en="Tuition fees, batches and attendance with WhatsApp reminders. Offline.",
    short_hi="ट्यूशन फ़ीस, बैच और हाज़िरी, WhatsApp रिमाइंडर के साथ। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Batches with days, time and usual fee", "Attendance: P / A per student, rest present in one tap",
              "Monthly fees with dues carried, part payments, fee changes from a month", "Fees tab: pending, collected, paid and unpaid lists",
              "WhatsApp fee reminders, attendance and receipts for parents; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["दिन, समय और सामान्य फ़ीस के साथ बैच", "हाज़िरी: हर छात्र के लिए P / A, बाकी सब हाज़िर एक टैप में",
              "बकाया के साथ मासिक फ़ीस, आंशिक भुगतान, किसी महीने से फ़ीस बदलें", "फ़ीस टैब: बाकी, मिली, दी और नहीं दी की सूची",
              "माता-पिता को WhatsApp पर फ़ीस रिमाइंडर, हाज़िरी और रसीद; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="student and fee records for tutors and coaching classes",
    target="18+ only",
    tagline="Fee, batch and attendance manager for tutors and coaching classes",
    features=[
        "Batches (name, weekdays, time, usual fee) and students (parent, phone, batch, note, joined / left, monthly fee)",
        "Classes tab: the day's batches, P / A attendance, rest present, any past day",
        "Fees tab: month switcher, pending / collected, due / paid / all lists with earlier dues",
        "Student screen: monthly fees with status, attendance per month, payments for any month, left / back",
        "WhatsApp (wa.me) / SMS / share: fee reminder, attendance and receipt; daily reminder for classes and dues",
    ],
))
