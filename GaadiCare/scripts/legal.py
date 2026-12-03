#!/usr/bin/env python3
"""GaadiCare privacy policy and terms (EN + HI) from the shared template in tools/legal.py.
Then run scripts/make_legal_pages.py to refresh web/."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "GaadiCare", reminders=True, en=dict(
    what="a vehicle reminder and expense app",
    cannot="GaadiCare does not connect to your vehicle, the RTO / Parivahan, your insurer or your bank. It does not use your location and it cannot make payments.",
    stores=[
        "The vehicles you add: name, type (for example car or scooter), registration number, odometer reading and an optional note.",
        "The reminders you add: what it is for (for example insurance, PUC or service), due date, service kilometres, how many days before to remind you and an optional note.",
        "The expenses you add: type (for example fuel or repair), date, amount, odometer reading, litres of fuel and an optional note.",
    ],
    remind_for="insurance, PUC, service and other dates that are due soon or have passed",
    audience="people looking after their own or their family's vehicles",
    delete="a vehicle, a reminder or an expense",
    tool=[
        "GaadiCare is a reminder and record-keeping tool for your vehicles' papers, service and running costs.",
        "It is not an official record. It does not renew insurance or PUC, pay taxes or challans, or connect to the RTO, insurers, garages or fuel stations, and it gives no legal or mechanical advice.",
    ],
    check="Due dates and kilometres come from what you enter. Always check the real expiry dates on your policy, PUC certificate, tax receipt or RC. The developer is not responsible for fines, lapsed insurance, penalties or damage if a reminder is missed or a date is entered wrongly. Mileage figures are estimates from your own entries.",
    data="Your vehicles, reminders and expenses",
), hi=dict(
    what="गाड़ी के रिमाइंडर और खर्च का ऐप",
    cannot="GaadiCare आपकी गाड़ी, RTO / परिवहन, बीमा कंपनी या बैंक से नहीं जुड़ता। यह आपकी लोकेशन इस्तेमाल नहीं करता और कोई भुगतान नहीं कर सकता।",
    stores=[
        "आपकी जोड़ी गई गाड़ियाँ: नाम, प्रकार (जैसे कार या स्कूटर), रजिस्ट्रेशन नंबर, मीटर रीडिंग और वैकल्पिक नोट।",
        "आपके जोड़े गए रिमाइंडर: किसके लिए (जैसे बीमा, PUC या सर्विस), तारीख़, सर्विस के किलोमीटर, कितने दिन पहले याद दिलाना है और वैकल्पिक नोट।",
        "आपके जोड़े गए खर्च: प्रकार (जैसे पेट्रोल या रिपेयर), तारीख़, रकम, मीटर रीडिंग, पेट्रोल के लीटर और वैकल्पिक नोट।",
    ],
    remind_for="जल्द खत्म होने वाले या निकल चुके बीमा, PUC, सर्विस और दूसरी तारीख़ों",
    audience="अपनी या परिवार की गाड़ियों का ध्यान रखने वाले लोग",
    delete="कोई गाड़ी, रिमाइंडर या खर्च",
    tool=[
        "GaadiCare आपकी गाड़ियों के कागज़, सर्विस और खर्च के लिए रिमाइंडर और रिकॉर्ड रखने का टूल है।",
        "यह कोई सरकारी रिकॉर्ड नहीं है। यह बीमा या PUC रिन्यू नहीं करता, टैक्स या चालान नहीं भरता, RTO, बीमा कंपनी, गैराज या पेट्रोल पंप से नहीं जुड़ता, और कोई कानूनी या मैकेनिकल सलाह नहीं देता।",
    ],
    check="तारीख़ें और किलोमीटर आपके डाले गए डेटा से आते हैं। असली समाप्ति तारीख़ हमेशा अपनी पॉलिसी, PUC सर्टिफ़िकेट, टैक्स रसीद या RC पर जाँचें। रिमाइंडर छूटने या तारीख़ गलत डालने पर लगे जुर्माने, बीमा खत्म होने या नुकसान के लिए डेवलपर ज़िम्मेदार नहीं है। माइलेज आपकी अपनी एंट्री से निकाला गया अनुमान है।",
    data="आपकी गाड़ियाँ, रिमाइंडर और खर्च",
))
print("legal texts written")
