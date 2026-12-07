#!/usr/bin/env python3
"""MedRemind privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "MedRemind", reminders=True, en=dict(
    what="a medicine reminder and refill tracker for you and your family",
    cannot="MedRemind does not read your contacts, does not use your location, camera or microphone, does not connect to any pharmacy, doctor or health service, and does not use the internet at all.",
    stores=[
        "The names (and an emoji) of the family members you add.",
        "Each medicine you add: name, form, dose, times, days, food timing, start and end dates, stock count and an optional note; and the doses you mark as taken or skipped.",
        "This is health information. It stays on your phone and is never sent anywhere by MedRemind.",
    ],
    remind_for="each dose time, medicines running low, courses ending and doses not marked",
    audience="adults (18 and over) managing medicines for themselves or their family",
    delete="a medicine or a family member",
    tool=[
        "MedRemind is a reminder and record-keeping tool. It is not a medical device and does not give medical advice, diagnosis or dosage recommendations.",
        "Always follow your doctor's or pharmacist's instructions. Do not change or stop a medicine because of anything shown in the app.",
        "Reminders depend on your phone's settings (notifications, battery saving, alarms permission) and can be late or missed. Do not rely on MedRemind alone for critical medicines.",
    ],
    check="Doses, times and stock come from what you enter. The developer is not responsible for missed or wrong doses.",
    data="Your family members, medicines and dose history",
), hi=dict(
    what="आपके और आपके परिवार के लिए दवा रिमाइंडर और रीफ़िल ट्रैकर",
    cannot="MedRemind आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, किसी फ़ार्मेसी, डॉक्टर या स्वास्थ्य सेवा से नहीं जुड़ता, और इंटरनेट बिल्कुल इस्तेमाल नहीं करता।",
    stores=[
        "आपके जोड़े परिवार के सदस्यों के नाम (और एक इमोजी)।",
        "आपकी जोड़ी हर दवा: नाम, प्रकार, खुराक, समय, दिन, खाने का समय, शुरू और ख़त्म की तारीख़, स्टॉक और वैकल्पिक नोट; और वे खुराकें जिन्हें आपने ली या छोड़ी दर्ज किया।",
        "यह सेहत से जुड़ी जानकारी है। यह आपके फ़ोन पर ही रहती है और MedRemind इसे कहीं नहीं भेजता।",
    ],
    remind_for="हर दवा का समय, ख़त्म होने वाली दवाइयाँ, पूरे होते कोर्स और दर्ज न हुई खुराकें",
    audience="अपने या परिवार की दवाइयाँ संभालने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई दवा या परिवार का सदस्य",
    tool=[
        "MedRemind एक रिमाइंडर और रिकॉर्ड रखने का टूल है। यह कोई मेडिकल डिवाइस नहीं है और चिकित्सा सलाह, निदान या खुराक की सिफ़ारिश नहीं देता।",
        "हमेशा अपने डॉक्टर या फ़ार्मासिस्ट के निर्देश मानें। ऐप में दिखी किसी बात की वजह से कोई दवा न बदलें, न बंद करें।",
        "रिमाइंडर आपके फ़ोन की सेटिंग (सूचनाएँ, बैटरी सेवर, अलार्म की अनुमति) पर निर्भर हैं और देर से आ सकते हैं या छूट सकते हैं। ज़रूरी दवाओं के लिए सिर्फ़ MedRemind पर निर्भर न रहें।",
    ],
    check="खुराक, समय और स्टॉक आपके डाले गए डेटा से आते हैं। छूटी या ग़लत खुराक के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके परिवार के सदस्य, दवाइयाँ और खुराक का इतिहास",
))
print("legal texts written")
