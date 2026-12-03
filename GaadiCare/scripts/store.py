#!/usr/bin/env python3
"""GaadiCare store listing, release notes, data-safety answers, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Never get caught with expired insurance or PUC again. GaadiCare keeps your car, bike and scooter papers, service dates and running costs in one simple app, and reminds you before anything expires. In English and Hindi.

REMINDERS FOR EVERY VEHICLE
• Insurance, PUC, service, road tax, fitness, permit, battery, tyres and driving licence
• Choose when to be reminded: 1, 7, 15 or 30 days before
• Service by kilometres too: get reminded when the odometer gets close
• One daily notification lists what is due soon or overdue, at the time you choose
• Tap "Renewed" and the next due date is set for you (insurance a year later, PUC six months later)

TRACK FUEL AND COSTS
• Fuel, service, repair, parts, insurance, PUC, tax, wash, parking / toll and challans
• Add litres with the odometer reading and GaadiCare works out your mileage (km per litre)
• See what each vehicle cost you this month and this year
• Monthly totals by type and by vehicle

MADE FOR FAMILIES
• Add every vehicle in the house: cars, bikes, scooters, autos, trucks and EVs
• The garage screen shows what is due in the next 30 days for all of them

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission, no location access
• Your data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

GaadiCare is a personal reminder and record app. It is not an official record and does not renew insurance or PUC, pay challans or connect to the RTO. Always check dates on your actual documents.
"""

FULL_HI = """
अब बीमा या PUC की तारीख़ निकलने पर परेशान न हों। GaadiCare आपकी कार, बाइक और स्कूटर के कागज़, सर्विस की तारीख़ें और खर्च एक आसान ऐप में रखता है, और कुछ भी खत्म होने से पहले याद दिलाता है। हिंदी और अंग्रेज़ी में।

हर गाड़ी के लिए रिमाइंडर
• बीमा, PUC, सर्विस, रोड टैक्स, फ़िटनेस, परमिट, बैटरी, टायर और ड्राइविंग लाइसेंस
• कब याद दिलाएँ, आप चुनें: 1, 7, 15 या 30 दिन पहले
• किलोमीटर के हिसाब से सर्विस: मीटर रीडिंग पास आने पर रिमाइंडर
• रोज़ एक सूचना, जिसमें जल्द देय या निकल चुकी तारीख़ें हों, आपके चुने समय पर
• "रिन्यू हुआ" दबाएँ और अगली तारीख़ अपने-आप सेट (बीमा एक साल बाद, PUC छह महीने बाद)

पेट्रोल और खर्च का हिसाब
• पेट्रोल/डीज़ल, सर्विस, रिपेयर, पार्ट्स, बीमा, PUC, टैक्स, धुलाई, पार्किंग / टोल और चालान
• लीटर और मीटर रीडिंग डालें, GaadiCare माइलेज (किमी प्रति लीटर) निकाल देगा
• हर गाड़ी का इस महीने और इस साल का खर्च देखें
• महीने का कुल खर्च, प्रकार और गाड़ी के हिसाब से

पूरे परिवार के लिए
• घर की हर गाड़ी जोड़ें: कार, बाइक, स्कूटर, ऑटो, ट्रक और इलेक्ट्रिक
• गैराज स्क्रीन पर सबकी अगले 30 दिनों की तारीख़ें एक साथ

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति, न लोकेशन
• आपका डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

GaadiCare निजी रिमाइंडर और रिकॉर्ड ऐप है। यह सरकारी रिकॉर्ड नहीं है और बीमा या PUC रिन्यू नहीं करता, चालान नहीं भरता और RTO से नहीं जुड़ता। तारीख़ें हमेशा अपने असली कागज़ों पर जाँचें।
"""

write(ROOT, dict(
    name="GaadiCare", pkg="com.mayank.gaadicare", reminders=True,
    title_en="GaadiCare: Vehicle Reminders", title_hi="GaadiCare: गाड़ी रिमाइंडर",
    short_en="Insurance, PUC & service reminders, fuel and mileage for your car and bike.",
    short_hi="कार और बाइक के बीमा, PUC, सर्विस के रिमाइंडर, पेट्रोल और माइलेज का हिसाब।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Cars, bikes, scooters and more in one garage", "Reminders for insurance, PUC, service, road tax and more",
              "Service by date or kilometres", "Fuel log with mileage, expenses by month and vehicle",
              "CSV backup and restore", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["कार, बाइक, स्कूटर और बाकी गाड़ियाँ एक गैराज में", "बीमा, PUC, सर्विस, रोड टैक्स और बाकी के रिमाइंडर",
              "तारीख़ या किलोमीटर से सर्विस", "पेट्रोल लॉग और माइलेज, महीने और गाड़ी के हिसाब से खर्च",
              "CSV बैकअप और रीस्टोर", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Auto & Vehicles", category_why="vehicle papers, service and running costs",
    tagline="Vehicle reminders and running costs for Indian families",
    features=[
        "Vehicles (car, bike, scooter, auto, truck, EV) with registration number and odometer",
        "Reminders for insurance, PUC, service, road tax, fitness, permit, battery, tyres, licence; by date and, for service, by km",
        "\"Renewed\" sets the next due date from the usual interval and can log the amount paid",
        "Daily reminder notification (WorkManager) for items inside their window (1/7/15/30 days) or near their service km",
        "Expense and fuel log; mileage from full-tank fills; month totals by type and vehicle",
    ],
))
