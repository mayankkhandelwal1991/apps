#!/usr/bin/env python3
"""DocSafe privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "DocSafe", reminders=True, en=dict(
    what="a document and renewal reminder app",
    cannot="DocSafe does not use your location, contacts or microphone. It has no camera permission: when you take a photo, your phone's camera app takes it and hands it to DocSafe. The optional app lock uses your phone's own fingerprint, face or screen lock; DocSafe never sees or stores your fingerprint, face or PIN.",
    stores=[
        "The documents you add: name, type, whose document it is, an optional document or policy number, expiry date, how early to remind you and an optional note.",
        "Photos of documents that you take or pick, stored in the app's private storage on your phone. Photos are not included in the backup file or in Android's cloud backup, and are deleted when you delete the photo or the document.",
        "Whether the app lock is turned on.",
    ],
    remind_for="documents that expire soon and documents that expired in the last 30 days",
    audience="adults (18 and over) keeping track of their own, their family's or their business's documents",
    delete="a document or a photo",
    tool=[
        "DocSafe is a personal reminder list and photo store for your documents.",
        "It is not a government service or DigiLocker, the photos it keeps are not official or verified copies, and it does not renew, apply for or submit anything.",
    ],
    check="Expiry dates come from what you enter. Always check the dates on the original documents and with the issuing office. The developer is not responsible for expired documents, fines or missed renewals.",
    data="Your documents, photos and settings",
), hi=dict(
    what="दस्तावेज़ और रिन्यूअल रिमाइंडर ऐप",
    cannot="DocSafe आपकी लोकेशन, कॉन्टैक्ट या माइक्रोफ़ोन इस्तेमाल नहीं करता। इसके पास कैमरा की अनुमति नहीं है: फ़ोटो खींचने पर आपके फ़ोन का कैमरा ऐप फ़ोटो लेकर DocSafe को देता है। वैकल्पिक ऐप लॉक आपके फ़ोन का अपना फ़िंगरप्रिंट, फ़ेस या स्क्रीन लॉक इस्तेमाल करता है; DocSafe आपका फ़िंगरप्रिंट, चेहरा या PIN कभी नहीं देखता या रखता।",
    stores=[
        "आपके जोड़े गए दस्तावेज़: नाम, प्रकार, किसका है, वैकल्पिक दस्तावेज़ या पॉलिसी नंबर, एक्सपायरी तारीख़, कितना पहले याद दिलाना है और वैकल्पिक नोट।",
        "आपकी खींची या चुनी दस्तावेज़ों की फ़ोटो, फ़ोन पर ऐप की निजी स्टोरेज में। फ़ोटो बैकअप फ़ाइल या Android के क्लाउड बैकअप में नहीं जातीं, और फ़ोटो या दस्तावेज़ हटाने पर मिट जाती हैं।",
        "ऐप लॉक चालू है या नहीं।",
    ],
    remind_for="जल्द एक्सपायर होने वाले और पिछले 30 दिनों में एक्सपायर हुए दस्तावेज़",
    audience="अपने, परिवार के या व्यापार के दस्तावेज़ों का हिसाब रखने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई दस्तावेज़ या फ़ोटो",
    tool=[
        "DocSafe आपके दस्तावेज़ों की निजी रिमाइंडर सूची और फ़ोटो स्टोर है।",
        "यह कोई सरकारी सेवा या DigiLocker नहीं है, इसकी फ़ोटो आधिकारिक या सत्यापित कॉपी नहीं हैं, और यह कुछ भी रिन्यू, आवेदन या जमा नहीं करता।",
    ],
    check="एक्सपायरी तारीख़ें आपके डाले गए डेटा से आती हैं। असली दस्तावेज़ और जारी करने वाले दफ़्तर से तारीख़ें हमेशा जाँचें। एक्सपायर दस्तावेज़, जुर्माने या छूटे रिन्यूअल के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके दस्तावेज़, फ़ोटो और सेटिंग्स",
))
print("legal texts written")
