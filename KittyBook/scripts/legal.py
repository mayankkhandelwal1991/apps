#!/usr/bin/env python3
"""KittyBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "KittyBook", reminders=True, en=dict(
    what="a record-keeping app for kitty parties, BC / committees and savings groups",
    cannot="KittyBook does not read your contacts, does not use your location, camera or microphone, does not collect, hold or transfer any money, and never sends messages by itself: WhatsApp and SMS open in their own apps and you press send.",
    stores=[
        "The groups you add (name, monthly share, first month, due day and note) and their members (name and optional mobile number).",
        "Who paid each month (amount, date and mode) and who took the pot in each round (amount and date).",
    ],
    remind_for="shares not yet paid near the due date and pots still to be given",
    audience="adults (18 and over) who organise or take part in such groups",
    delete="a group or a member",
    tool=[
        "KittyBook only keeps a record of money that members pay each other in person or by their own means. It does not collect, hold, invest or pay out money, and it is not a chit fund, bank or financial service.",
        "Running a chit fund as a business may need registration under the laws that apply to you (in India, the Chit Funds Act, 1982 and state rules). You are responsible for following them.",
        "KittyBook is not affiliated with WhatsApp or Meta.",
    ],
    check="Amounts and dates come from what you enter. The developer is not responsible for disputes between members.",
    data="Your groups, members, payments and pots",
), hi=dict(
    what="किटी पार्टी, BC / कमेटी और बचत समूहों का हिसाब रखने का ऐप",
    cannot="KittyBook आपके कॉन्टैक्ट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई पैसा न लेता, न रखता, न भेजता है, और खुद कभी मैसेज नहीं भेजता: WhatsApp और SMS अपने ऐप में खुलते हैं और भेजना आप दबाते हैं।",
    stores=[
        "आपके जोड़े समूह (नाम, हर महीने का हिस्सा, पहला महीना, देने की तारीख़ और नोट) और उनके सदस्य (नाम और वैकल्पिक मोबाइल नंबर)।",
        "हर महीने किसने कितना दिया (रकम, तारीख़ और तरीका) और हर राउंड में पैसे किसने उठाए (रकम और तारीख़)।",
    ],
    remind_for="देने की तारीख़ के पास बाकी हिस्से और अभी देने वाले पैसे",
    audience="ऐसे समूह चलाने या उनमें शामिल होने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई समूह या सदस्य",
    tool=[
        "KittyBook सिर्फ़ उस पैसे का रिकॉर्ड रखता है जो सदस्य आपस में खुद देते हैं। यह कोई पैसा न लेता, न रखता, न लगाता, न बाँटता है, और यह कोई चिट फ़ंड, बैंक या वित्तीय सेवा नहीं है।",
        "चिट फ़ंड को कारोबार के रूप में चलाने के लिए आप पर लागू क़ानूनों (भारत में चिट फ़ंड अधिनियम, 1982 और राज्य के नियम) के तहत पंजीकरण ज़रूरी हो सकता है। उनका पालन आपकी ज़िम्मेदारी है।",
        "KittyBook, WhatsApp या Meta से जुड़ा नहीं है।",
    ],
    check="रकम और तारीख़ें आपके डाले गए डेटा से आती हैं। सदस्यों के बीच विवाद के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके समूह, सदस्य, भुगतान और उठाए पैसे",
))
print("legal texts written")
