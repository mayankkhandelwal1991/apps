#!/usr/bin/env python3
"""DukaanOS store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Run your shop from your phone. DukaanOS makes quick bills, keeps your stock up to date with every sale and shows how much you really earned this month after costs and expenses. For kirana and general stores, medical, hardware, stationery, mobile and electronics shops, sweet shops, boutiques and every small business. In English and Hindi.

QUICK BILLING
• Tap products to add them; your best sellers are always at the top
• Sell by piece, kg, gram, litre, pack, box, dozen, metre or pair, including 0.5 kg or 250 g
• Change quantity or price on the bill, add items that are not in your list
• Discount, and payment by cash, UPI, card or credit (udhaar)
• Send the bill on WhatsApp or any app with your shop name, address and a thank-you line

STOCK THAT KEEPS ITSELF UP TO DATE
• Stock goes down with every bill and back up if a bill is deleted
• Record stock you buy with its buying price
• Correct the count after checking the shelf
• Low-stock alert level for each product and a daily reminder of what to reorder
• Value of the stock in your shop at buying price

REAL PROFIT
• Monthly sales, cost of goods sold, gross profit, expenses and net profit
• Add rent, salaries, electricity, transport and other expenses
• Sales by payment mode and your top products
• List of credit (udhaar) bills and all bills of the month

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your shop data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

DukaanOS bills are simple sale receipts, not GST tax invoices.
"""

FULL_HI = """
अपनी दुकान फ़ोन से चलाएँ। DukaanOS जल्दी बिल बनाता है, हर बिक्री पर स्टॉक अपडेट करता है और दिखाता है कि लागत और ख़र्च के बाद इस महीने असल में कितना कमाया। किराना और जनरल स्टोर, मेडिकल, हार्डवेयर, स्टेशनरी, मोबाइल और इलेक्ट्रॉनिक्स, मिठाई की दुकान, बुटीक और हर छोटे व्यापार के लिए। हिंदी और अंग्रेज़ी में।

जल्दी बिलिंग
• सामान पर टैप करके जोड़ें; सबसे ज़्यादा बिकने वाले हमेशा सबसे ऊपर
• पीस, किलो, ग्राम, लीटर, पैकेट, डिब्बा, दर्जन, मीटर या जोड़ी में बेचें, 0.5 किलो या 250 ग्राम भी
• बिल में मात्रा या दाम बदलें, लिस्ट से बाहर का सामान भी जोड़ें
• छूट, और नकद, UPI, कार्ड या उधार से भुगतान
• दुकान के नाम, पते और धन्यवाद लाइन के साथ बिल WhatsApp या किसी भी ऐप पर भेजें

अपने-आप अपडेट होने वाला स्टॉक
• हर बिल पर स्टॉक घटता है और बिल हटाने पर वापस बढ़ता है
• ख़रीदा माल ख़रीद दाम के साथ दर्ज करें
• शेल्फ़ देखकर गिनती ठीक करें
• हर सामान के लिए कम स्टॉक अलर्ट और क्या मँगाना है उसका रोज़ का रिमाइंडर
• दुकान में रखे स्टॉक की क़ीमत ख़रीद दाम पर

असली मुनाफ़ा
• महीने की बिक्री, बिके माल की लागत, कुल मुनाफ़ा, ख़र्च और शुद्ध मुनाफ़ा
• किराया, तनख़्वाह, बिजली, ढुलाई और दूसरे ख़र्च जोड़ें
• भुगतान के तरीके के हिसाब से बिक्री और सबसे ज़्यादा बिकने वाले सामान
• महीने के उधार बिल और सभी बिलों की सूची

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• दुकान का डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

DukaanOS के बिल साधारण बिक्री रसीद हैं, GST टैक्स इनवॉइस नहीं।
"""

write(ROOT, dict(
    name="DukaanOS", pkg="com.mayank.dukaanos", reminders=True,
    title_en="DukaanOS: Billing & Stock", title_hi="DukaanOS: बिल, स्टॉक, मुनाफ़ा",
    short_en="Quick shop bills on WhatsApp, stock that updates itself and monthly profit.",
    short_hi="WhatsApp पर दुकान के बिल, अपने-आप अपडेट स्टॉक, महीने का मुनाफ़ा। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Quick bills with best sellers on top, any unit incl. 0.5 kg", "Cash, UPI, card or credit; discount; share on WhatsApp",
              "Stock updates with every sale; purchases and count corrections", "Low-stock alerts and daily reorder reminder",
              "Monthly profit after cost and expenses, CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["सबसे ज़्यादा बिकने वाले ऊपर, 0.5 किलो जैसी हर इकाई में जल्दी बिल", "नकद, UPI, कार्ड या उधार; छूट; WhatsApp पर भेजें",
              "हर बिक्री पर स्टॉक अपडेट; ख़रीद और गिनती सुधार", "कम स्टॉक अलर्ट और रोज़ का मँगाने का रिमाइंडर",
              "लागत और ख़र्च के बाद महीने का मुनाफ़ा, CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="billing, stock and profit for small shops",
    target="18+ only",
    tagline="Billing, stock and profit for Indian small shops",
    features=[
        "Products: unit (10 kinds, quantities in thousandths), selling / buying price, optional stock tracking, low-stock level, hide",
        "Billing: popular-first picks, search, custom items, qty / price edit, discount, cash / UPI / card / credit; bill text shared via wa.me or share sheet",
        "Stock: decremented by bills (restored on delete), purchases update buying price, count corrections, stock value at cost",
        "Profit: month sales, COGS (cost snapshot per bill line), gross, expenses (7 kinds), net; by payment mode; top 5 products; credit bills",
        "Daily reminder (WorkManager) listing products at or below their low-stock level",
    ],
))
