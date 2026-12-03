#!/usr/bin/env python3
"""DocSafe store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Stop paying fines for expired papers. DocSafe keeps every document with an expiry date in one place and reminds you before it runs out: driving licence, vehicle insurance, PUC, passport, health insurance, rent agreement, FSSAI and trade licences, warranties and more, for you, your family and your business. Keep photos of each document on your phone, ready to send when someone asks. In English and Hindi.

REMINDERS BEFORE EXPIRY
• Add the expiry date and choose how early to be reminded: 7 days to 6 months
• Sensible defaults for each type (passports remind 6 months ahead, warranties 15 days)
• One daily notification at the time you choose with what is expiring or already expired
• Renewed? Enter the new date in one tap and the reminders start again

ALL YOUR DOCUMENTS IN ONE LIST
• Types: ID cards, passport and visa, driving licence, vehicle papers, insurance, home and rent, business licences, education, warranties and bills, medical, other
• Whose document it is: you, family members, your shop or office
• Search by name, person or number; filter by person
• Document numbers are hidden until you tap Show, and can be copied in one tap

PHOTOS, READY TO SHARE
• Up to 4 photos per document from the camera or gallery
• Send a photo straight to WhatsApp, email or any app when someone asks for a copy
• Photos stay in the app's private storage on your phone

PRIVATE AND OFFLINE
• Optional app lock with your fingerprint, face or phone PIN
• No sign-up, no ads, no internet permission, no camera permission
• Save a backup of your document list (CSV, opens in Excel or Google Sheets) and restore it on a new phone

DocSafe is a personal reminder app. It is not DigiLocker or a government service, and its photos are not official copies.
"""

FULL_HI = """
एक्सपायर काग़ज़ों का जुर्माना भरना बंद करें। DocSafe हर उस दस्तावेज़ को एक जगह रखता है जिसकी एक्सपायरी होती है और ख़त्म होने से पहले याद दिलाता है: ड्राइविंग लाइसेंस, गाड़ी का बीमा, PUC, पासपोर्ट, हेल्थ बीमा, किराया अनुबंध, FSSAI और ट्रेड लाइसेंस, वारंटी और भी बहुत कुछ, आपके, परिवार के और व्यापार के। हर दस्तावेज़ की फ़ोटो फ़ोन पर रखें, कोई माँगे तो भेजने के लिए तैयार। हिंदी और अंग्रेज़ी में।

एक्सपायरी से पहले रिमाइंडर
• एक्सपायरी तारीख़ डालें और चुनें कितना पहले याद दिलाना है: 7 दिन से 6 महीने
• हर प्रकार के लिए सही डिफ़ॉल्ट (पासपोर्ट 6 महीने पहले, वारंटी 15 दिन पहले)
• आपके चुने समय पर रोज़ एक सूचना, जिसमें एक्सपायर होने वाले या हो चुके दस्तावेज़ हों
• रिन्यू हो गया? एक टैप में नई तारीख़ डालें और रिमाइंडर फिर शुरू

सारे दस्तावेज़ एक सूची में
• प्रकार: पहचान पत्र, पासपोर्ट और वीज़ा, ड्राइविंग लाइसेंस, गाड़ी के काग़ज़, बीमा, घर और किराया, व्यापार लाइसेंस, शिक्षा, वारंटी और बिल, मेडिकल, अन्य
• किसका दस्तावेज़ है: आपका, परिवार का, दुकान या ऑफ़िस का
• नाम, व्यक्ति या नंबर से खोजें; व्यक्ति के हिसाब से छाँटें
• दस्तावेज़ नंबर "दिखाएँ" दबाने तक छिपे रहते हैं, एक टैप में कॉपी करें

फ़ोटो, भेजने के लिए तैयार
• हर दस्तावेज़ की 4 फ़ोटो तक, कैमरा या गैलरी से
• कोई कॉपी माँगे तो फ़ोटो सीधे WhatsApp, ईमेल या किसी भी ऐप पर भेजें
• फ़ोटो आपके फ़ोन पर ऐप की निजी स्टोरेज में रहती हैं

निजी और ऑफ़लाइन
• फ़िंगरप्रिंट, फ़ेस या फ़ोन PIN से वैकल्पिक ऐप लॉक
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति, न कैमरा की अनुमति
• दस्तावेज़ों की सूची का बैकअप (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

DocSafe निजी रिमाइंडर ऐप है। यह DigiLocker या सरकारी सेवा नहीं है, और इसकी फ़ोटो आधिकारिक कॉपी नहीं हैं।
"""

write(ROOT, dict(
    name="DocSafe", pkg="com.mayank.docsafe", reminders=True,
    title_en="DocSafe: Document Reminders", title_hi="DocSafe: दस्तावेज़ रिमाइंडर",
    short_en="Reminders before your licence, insurance, PUC or passport expires. Offline.",
    short_hi="लाइसेंस, बीमा, PUC या पासपोर्ट एक्सपायर होने से पहले रिमाइंडर। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Expiry reminders for every document, for the whole family", "Choose how early to be reminded; renew in one tap",
              "Up to 4 photos per document, ready to share", "Hidden document numbers, search and filter by person",
              "Optional fingerprint / PIN app lock, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["पूरे परिवार के हर दस्तावेज़ की एक्सपायरी रिमाइंडर", "कितना पहले याद दिलाना है चुनें; एक टैप में रिन्यू",
              "हर दस्तावेज़ की 4 फ़ोटो तक, भेजने के लिए तैयार", "छिपे दस्तावेज़ नंबर, खोज और व्यक्ति के हिसाब से फ़िल्टर",
              "वैकल्पिक फ़िंगरप्रिंट / PIN ऐप लॉक, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Productivity", category_why="personal document expiry reminders",
    target="18+ only",
    tagline="Document expiry reminders for Indian families and small businesses",
    features=[
        "Documents: type (11), owner, number (masked, copy), expiry date, remind-before window (7–180 days), note",
        "Home: needs-renewal list, search, owner filter; renew sets a new expiry in one step",
        "Photos (max 4 per document) via camera intent (no CAMERA permission) or photo picker, stored in filesDir/photos, shared through FileProvider; not in CSV or Auto Backup",
        "Optional app lock with BiometricPrompt (BIOMETRIC_WEAK or device credential), re-locks after 60 s in background",
        "Daily reminder (WorkManager): expiring within the window or expired in the last 30 days",
    ],
))
