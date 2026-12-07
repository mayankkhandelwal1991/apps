#!/usr/bin/env python3
"""PetCare store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Never miss your pet's vaccine or deworming again. PetCare keeps every pet's care record, from the rabies shot to the last bag of food, works out when the next one is due and reminds you before it is. Share a clean health record with your vet or pet sitter. For dogs, cats, birds, rabbits, fish and cows. In English and Hindi.

EVERY PET
• Name, species, breed, sex and age from the birth date
• Vet's name and phone, one tap to call
• Weight log

CARE RECORDS
• Vaccines, deworming, tick & flea, vet visits, medicines, grooming, food
• Common vaccine names for dogs and cats, one tap to fill
• Next due date suggested (vaccine yearly, deworming 3 months, tick monthly); change it to your vet's advice
• Cost of each, with spending this month and this year

UPCOMING
• Everything due across your pets: overdue, this week, later
• Tap Done to record it and set the next date

DAILY REMINDER
• One notification at the time you choose, 3 days before anything is due and when it is overdue

SHARE WITH YOUR VET
• A plain health summary: vaccines, deworming, visits and medicines with dates

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your records stay on your phone. Save a backup file (CSV) and restore it on a new phone

PetCare is a record keeper, not veterinary advice. Follow your vet's schedule.
"""

FULL_HI = """
अब आपके पालतू का टीका या कीड़े की दवा कभी न छूटे। PetCare हर पालतू का देखभाल रिकॉर्ड रखता है, रेबीज़ के टीके से लेकर खाने के आख़िरी पैकेट तक, अगली बार कब है निकालता है और पहले याद दिलाता है। डॉक्टर या देखभाल करने वाले के साथ साफ़ स्वास्थ्य रिकॉर्ड शेयर करें। कुत्ते, बिल्ली, पक्षी, ख़रगोश, मछली और गाय के लिए। हिंदी और अंग्रेज़ी में।

हर पालतू
• नाम, प्रजाति, नस्ल, लिंग और जन्म तारीख़ से उम्र
• डॉक्टर का नाम और फ़ोन, एक टैप में कॉल
• वज़न का रिकॉर्ड

देखभाल के रिकॉर्ड
• टीके, कीड़े की दवा, टिक और पिस्सू, डॉक्टर विज़िट, दवाएँ, ग्रूमिंग, खाना
• कुत्ते और बिल्ली के आम टीकों के नाम, एक टैप में
• अगली तारीख़ का सुझाव (टीका हर साल, कीड़े की दवा 3 महीने, टिक हर महीने); डॉक्टर की सलाह से बदलें
• हर चीज़ का ख़र्च, इस महीने और इस साल का कुल

आगे क्या है
• सभी पालतू का बाकी: छूटा हुआ, इस हफ़्ते, बाद में
• "हो गया" दबाकर दर्ज करें और अगली तारीख़ तय करें

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना, तारीख़ से 3 दिन पहले और छूट जाने पर

डॉक्टर के साथ शेयर करें
• सादा स्वास्थ्य सारांश: टीके, कीड़े की दवा, विज़िट और दवाएँ तारीख़ों के साथ

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपका रिकॉर्ड आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV) सेव करें और नए फ़ोन पर रीस्टोर करें

PetCare रिकॉर्ड रखता है, यह पशु-चिकित्सा सलाह नहीं है। अपने डॉक्टर का बताया समय मानें।
"""

write(ROOT, dict(
    name="PetCare", pkg="com.mayank.petcare", reminders=True,
    title_en="PetCare: Pet Vaccine Reminder", title_hi="PetCare: पालतू टीका रिमाइंडर",
    short_en="Pet vaccines, deworming, vet visits and costs with due-date reminders. Offline.",
    short_hi="पालतू के टीके, कीड़े की दवा, डॉक्टर विज़िट और ख़र्च, रिमाइंडर के साथ। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Pets with breed, age, vet and weight log", "Vaccines, deworming, tick, vet visits, medicines, grooming, food",
              "Next due dates suggested; upcoming list with Done", "Spending this month and year",
              "Share a health summary; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["नस्ल, उम्र, डॉक्टर और वज़न के साथ पालतू", "टीके, कीड़े की दवा, टिक, डॉक्टर विज़िट, दवाएँ, ग्रूमिंग, खाना",
              "अगली तारीख़ का सुझाव; 'हो गया' के साथ आने वाली सूची", "इस महीने और साल का ख़र्च",
              "स्वास्थ्य सारांश शेयर करें; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Lifestyle", category_why="pet care records and reminders",
    target="18+ only",
    tagline="Pet vaccine, vet and care record keeper",
    features=[
        "Pets (name, species, breed, sex, birth date, vet, phone, note); archive / delete",
        "Care records by kind with title suggestions, cost and next due date (suggested per kind)",
        "Pet screen: weight, spending, due next with Done, history filter, weight log, share health summary",
        "Upcoming tab: overdue / this week / later across pets; spending this month and year",
        "Daily reminder 3 days before and when overdue; CSV backup",
    ],
))
