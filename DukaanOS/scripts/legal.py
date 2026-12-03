#!/usr/bin/env python3
"""DukaanOS privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "DukaanOS", reminders=True, en=dict(
    what="a billing, stock and profit app for small shops",
    cannot="DukaanOS does not use your location, camera, contacts or microphone, does not take or process payments, and has no in-app purchases. Bills are shared only when you choose to send them through WhatsApp or another app.",
    stores=[
        "Your products: name, unit, selling and buying price, stock quantity, low-stock level and whether they are shown.",
        "Your bills: number, date and time, items with quantity and price, discount, payment mode, and an optional customer name and mobile number.",
        "Stock purchases and corrections, and the expenses you record (type, date, amount, note).",
        "Your shop name, phone, address and bill footer, used only on the bills you share.",
    ],
    remind_for="products at or below their low-stock level",
    audience="adults (18 and over) who run a shop or small business",
    delete="a product, a bill, a stock entry or an expense",
    tool=[
        "DukaanOS is a personal record of your shop's sales, stock and expenses.",
        "Its bills are simple sale receipts, not GST tax invoices, and it does not calculate tax, file returns or replace your accounts.",
    ],
    check="Totals, stock and profit are calculated from what you enter. Check them before relying on them for tax, accounts or business decisions. The developer is not responsible for losses, stock mistakes or tax matters.",
    data="Your products, bills, stock entries, expenses and shop details",
), hi=dict(
    what="छोटी दुकानों के लिए बिलिंग, स्टॉक और मुनाफ़े का ऐप",
    cannot="DukaanOS आपकी लोकेशन, कैमरा, कॉन्टैक्ट या माइक्रोफ़ोन इस्तेमाल नहीं करता, कोई भुगतान नहीं लेता या प्रोसेस करता, और इसमें कोई इन-ऐप खरीदारी नहीं है। बिल सिर्फ़ तब भेजे जाते हैं जब आप उन्हें WhatsApp या किसी और ऐप से भेजते हैं।",
    stores=[
        "आपके सामान: नाम, इकाई, बेचने और ख़रीदने का दाम, स्टॉक, कम स्टॉक का स्तर और वे दिखते हैं या नहीं।",
        "आपके बिल: नंबर, तारीख़ और समय, मात्रा और दाम के साथ सामान, छूट, भुगतान का तरीका, और वैकल्पिक ग्राहक का नाम और मोबाइल नंबर।",
        "स्टॉक की ख़रीद और सुधार, और आपके दर्ज किए ख़र्च (प्रकार, तारीख़, रकम, नोट)।",
        "आपकी दुकान का नाम, फ़ोन, पता और बिल का फ़ुटर, जो सिर्फ़ आपके भेजे बिलों पर आते हैं।",
    ],
    remind_for="कम स्टॉक के स्तर पर या उससे नीचे पहुँचे सामान",
    audience="दुकान या छोटा व्यापार चलाने वाले वयस्क (18 साल और उससे बड़े)",
    delete="कोई सामान, बिल, स्टॉक एंट्री या ख़र्च",
    tool=[
        "DukaanOS आपकी दुकान की बिक्री, स्टॉक और ख़र्च का निजी रिकॉर्ड है।",
        "इसके बिल साधारण बिक्री रसीद हैं, GST टैक्स इनवॉइस नहीं, और यह टैक्स नहीं निकालता, रिटर्न नहीं भरता और आपके हिसाब-किताब की जगह नहीं लेता।",
    ],
    check="कुल, स्टॉक और मुनाफ़ा आपके डाले गए डेटा से निकाले जाते हैं। टैक्स, हिसाब या व्यापार के फ़ैसलों में इस्तेमाल से पहले जाँचें। नुकसान, स्टॉक की गलती या टैक्स के मामलों के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपके सामान, बिल, स्टॉक एंट्री, ख़र्च और दुकान की जानकारी",
))
print("legal texts written")
