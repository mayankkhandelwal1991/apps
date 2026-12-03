#!/usr/bin/env python3
"""KiraayaBook privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "KiraayaBook", reminders=True, en=dict(
    what="a rent tracking app for landlords",
    cannot="KiraayaBook does not read your contacts, SMS or bank accounts, and it cannot send or receive money. Messages to tenants are sent only when you choose to share them through another app such as WhatsApp.",
    stores=[
        "The tenants you add: name, phone number (optional), flat / room / shop, monthly rent, security deposit, rent due day, start and move-out dates and an optional note. You are responsible for having your tenants' agreement to keep their details.",
        "Rent and other charges (for example electricity or water): type, date, amount and an optional note.",
        "The payments you record: date, amount, how it was paid (cash, UPI, bank, cheque) and an optional note.",
    ],
    remind_for="rent that is due soon or late",
    audience="landlords and property owners managing their own rentals",
    delete="a tenant, a charge or a payment",
    tool=[
        "KiraayaBook is a record-keeping and reminder tool for rent you collect from your tenants.",
        "It does not collect rent, process payments, verify UPI or bank transfers, or give legal or tax advice. Receipts it creates are informal records you share yourself; they are not a rent agreement or a tax document.",
    ],
    check="Amounts and dates come from what you enter. Check payments in your bank or UPI app before marking them received. The developer is not responsible for disputes with tenants or for losses caused by missed reminders or wrong entries.",
    data="Your tenants, charges and payments",
), hi=dict(
    what="मकान-मालिकों के लिए किराया हिसाब ऐप",
    cannot="KiraayaBook आपके कॉन्टैक्ट, SMS या बैंक अकाउंट नहीं पढ़ता, और पैसे भेज या ले नहीं सकता। किरायेदारों को संदेश तभी जाते हैं जब आप खुद उन्हें WhatsApp जैसे किसी दूसरे ऐप से शेयर करते हैं।",
    stores=[
        "आपके जोड़े गए किरायेदार: नाम, फ़ोन नंबर (वैकल्पिक), फ़्लैट / कमरा / दुकान, महीने का किराया, सिक्योरिटी डिपॉज़िट, किराया देय तारीख़, शुरू और खाली करने की तारीख़ और वैकल्पिक नोट। किरायेदारों की जानकारी रखने के लिए उनकी सहमति लेना आपकी ज़िम्मेदारी है।",
        "किराया और दूसरे खर्च (जैसे बिजली या पानी): प्रकार, तारीख़, रकम और वैकल्पिक नोट।",
        "आपके दर्ज किए भुगतान: तारीख़, रकम, भुगतान का तरीका (नकद, UPI, बैंक, चेक) और वैकल्पिक नोट।",
    ],
    remind_for="जल्द देय या देर से चल रहे किराये",
    audience="अपनी किराये की संपत्ति संभालने वाले मकान-मालिक",
    delete="कोई किरायेदार, खर्च या भुगतान",
    tool=[
        "KiraayaBook किरायेदारों से मिलने वाले किराये का रिकॉर्ड रखने और याद दिलाने का टूल है।",
        "यह किराया वसूल नहीं करता, भुगतान प्रोसेस नहीं करता, UPI या बैंक ट्रांसफ़र की पुष्टि नहीं करता, और कोई कानूनी या टैक्स सलाह नहीं देता। इसकी रसीदें आपके द्वारा शेयर किए गए साधारण रिकॉर्ड हैं; ये किरायानामा या टैक्स दस्तावेज़ नहीं हैं।",
    ],
    check="रकम और तारीख़ें आपके डाले गए डेटा से आती हैं। भुगतान मिला दर्ज करने से पहले अपने बैंक या UPI ऐप में जाँच लें। किरायेदारों से विवाद या छूटे रिमाइंडर या गलत एंट्री से हुए नुकसान के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके किरायेदार, खर्च और भुगतान",
))
print("legal texts written")
