#!/usr/bin/env python3
"""StaffBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Throw away the attendance register. StaffBook keeps attendance for your staff, works out their salary from it and tracks every advance and payment, so month-end settlement takes a minute. For shops, offices, workshops, restaurants, factories and homes with a maid, cook or driver. In English and Hindi.

ATTENDANCE IN A FEW TAPS
• See everyone on one screen and mark present, half day, absent, paid leave or unpaid leave
• "Mark everyone else present" in one tap
• Go back to any day to correct a mark
• Monthly staff: only mark absences, unmarked days count as present

SALARY WORKED OUT FOR YOU
• Monthly salary or daily wage for each person
• Pay is calculated from attendance, including half days and unpaid leave
• Joining and leaving dates are handled for part months
• See what each person has earned this month and what you still owe

ADVANCES, BONUSES AND PAYMENTS
• Record salary paid, advances, bonuses, overtime and deductions
• Advances are recovered automatically from the balance
• Full history for every staff member

SALARY SLIPS AND REMINDERS
• Share a clear monthly salary slip on WhatsApp or SMS
• A daily reminder at the time you choose: attendance not marked, or salaries still to pay at the start of the month

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

StaffBook is a personal record. It does not calculate tax, PF or ESI and does not make payments.
"""

FULL_HI = """
हाज़िरी रजिस्टर की छुट्टी। StaffBook आपके स्टाफ़ की हाज़िरी रखता है, उससे तनख़्वाह निकालता है और हर एडवांस और भुगतान का हिसाब रखता है, ताकि महीने के आख़िर का हिसाब एक मिनट में हो जाए। दुकान, ऑफ़िस, वर्कशॉप, रेस्टोरेंट, फ़ैक्ट्री और घर (कामवाली, कुक, ड्राइवर) के लिए। हिंदी और अंग्रेज़ी में।

कुछ टैप में हाज़िरी
• सबको एक स्क्रीन पर देखें और हाज़िर, आधा दिन, ग़ैरहाज़िर, सवेतन छुट्टी या बिना वेतन छुट्टी लगाएँ
• एक टैप में "बाकी सबको हाज़िर लगाएँ"
• किसी भी पुराने दिन की हाज़िरी ठीक करें
• महीने वाले स्टाफ़: सिर्फ़ ग़ैरहाज़िरी लगाएँ, बाकी दिन हाज़िर गिने जाते हैं

तनख़्वाह अपने-आप
• हर व्यक्ति के लिए महीने की तनख़्वाह या रोज़ की मज़दूरी
• हाज़िरी से भुगतान, आधे दिन और बिना वेतन छुट्टी समेत
• अधूरे महीने के लिए जॉइन और छोड़ने की तारीख़ का हिसाब
• देखें इस महीने किसकी कितनी बनी और कितना देना बाकी है

एडवांस, बोनस और भुगतान
• दी गई तनख़्वाह, एडवांस, बोनस, ओवरटाइम और कटौती दर्ज करें
• एडवांस बाकी रकम से अपने-आप कटता है
• हर स्टाफ़ का पूरा इतिहास

सैलरी स्लिप और रिमाइंडर
• महीने की साफ़ सैलरी स्लिप WhatsApp या SMS पर भेजें
• आपके चुने समय पर रोज़ एक रिमाइंडर: हाज़िरी बाकी हो, या महीने की शुरुआत में तनख़्वाह देनी हो

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपका डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

StaffBook निजी रिकॉर्ड है। यह टैक्स, PF या ESI नहीं निकालता और कोई भुगतान नहीं करता।
"""

write(ROOT, dict(
    name="StaffBook", pkg="com.mayank.staffbook", reminders=True,
    title_en="StaffBook: Attendance & Salary", title_hi="StaffBook: हाज़िरी और तनख़्वाह",
    short_en="Staff attendance, salary, advances and salary slips. Offline, no sign-up.",
    short_hi="स्टाफ़ की हाज़िरी, तनख़्वाह, एडवांस और सैलरी स्लिप। बिना इंटरनेट, बिना साइन-अप।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Daily attendance for all staff in a few taps", "Salary from attendance, monthly or daily wage",
              "Advances, bonuses, overtime, deductions and payments", "Shareable salary slips and a daily reminder",
              "CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["कुछ टैप में सब स्टाफ़ की रोज़ की हाज़िरी", "हाज़िरी से तनख़्वाह, महीने या रोज़ की मज़दूरी",
              "एडवांस, बोनस, ओवरटाइम, कटौती और भुगतान", "सैलरी स्लिप भेजें और रोज़ का रिमाइंडर",
              "CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="attendance and salary records for employers",
    target="18+ only",
    tagline="Staff attendance and salary for Indian shops, businesses and homes",
    features=[
        "Staff with monthly salary or daily wage, role, phone, joining / leaving dates",
        "Attendance per day: present, half, absent, paid leave, unpaid leave; monthly staff unmarked = present",
        "Payroll: pay from attendance (month length pro-rata), part months, running balance with advances recovered",
        "Money entries: salary, advance, bonus, overtime, deduction; shareable salary slip",
        "Daily reminder (WorkManager): attendance not marked, salaries owed in the first week of the month",
    ],
))
