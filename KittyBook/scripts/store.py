#!/usr/bin/env python3
"""KittyBook store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
No more diary pages for your kitty or committee. KittyBook keeps every group with its members and monthly share, lets you tick who has paid this month, records who took the pot each round (or picks the winner by lucky draw), shows who still owes across all your groups, and sends polite reminders on WhatsApp. For kitty parties, BC / committees, office and society savings groups. In English and Hindi.

EVERY MONTH AT A GLANCE
• Round 3 of 10 · December: collected ₹7,000 of ₹10,000
• Tick ✓ when a member pays; part payments by cash, UPI or bank
• Go back to any earlier round

WHO TAKES THE POT
• Pick the member, or 🎲 lucky draw among those who haven't taken it yet
• Change the amount if your group runs bids or keeps a cut
• Every member's total paid and the round they took the pot

DUES ACROSS GROUPS
• Who hasn't paid, in all groups, with due dates
• Pots still to be given

WHATSAPP REMINDERS
• A polite reminder to each member, ready to send
• Share the round's status (✅ paid / ⏳ pending) to the group
• Opens WhatsApp or WhatsApp Business with the message typed; you press send

DAILY REMINDER
• One notification at the time you choose, near the due date: who hasn't paid, and pots to give

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your groups stay on your phone. Save a backup file (CSV) and restore it on a new phone

KittyBook only keeps a record. It does not collect, hold or transfer money, and it is not a chit fund or financial service. Not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
किटी या कमेटी के लिए डायरी के पन्ने अब नहीं। KittyBook हर समूह को उसके सदस्यों और हर महीने के हिस्से के साथ रखता है, इस महीने किसने दिया टिक करने देता है, हर राउंड में पैसे किसने उठाए दर्ज करता है (या लकी ड्रॉ से चुनता है), सभी समूहों में किसका बाकी है दिखाता है, और WhatsApp पर विनम्र रिमाइंडर भेजता है। किटी पार्टी, BC / कमेटी, ऑफ़िस और सोसाइटी के बचत समूहों के लिए। हिंदी और अंग्रेज़ी में।

हर महीना एक नज़र में
• राउंड 3 / 10 · दिसंबर: ₹10,000 में से ₹7,000 जमा
• सदस्य के देने पर ✓ टिक करें; नकद, UPI या बैंक से आंशिक भुगतान
• किसी भी पिछले राउंड पर जाएँ

पैसे कौन उठाएगा
• सदस्य चुनें, या जिन्होंने अभी तक नहीं उठाए उनमें 🎲 लकी ड्रॉ
• बोली या कटौती हो तो रकम बदलें
• हर सदस्य का कुल दिया और किस राउंड में उठाया

सभी समूहों का बकाया
• किसने नहीं दिया, सभी समूहों में, तारीख़ के साथ
• अभी देने वाले पैसे

WhatsApp रिमाइंडर
• हर सदस्य के लिए विनम्र रिमाइंडर, भेजने के लिए तैयार
• राउंड की स्थिति (✅ दिए / ⏳ बाकी) समूह में शेयर करें
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं

रोज़ का रिमाइंडर
• आपके चुने समय पर, देने की तारीख़ के पास एक सूचना: किसने नहीं दिया, और कौन से पैसे देने हैं

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके समूह आपके फ़ोन पर ही रहते हैं। बैकअप फ़ाइल (CSV) सेव करें और नए फ़ोन पर रीस्टोर करें

KittyBook सिर्फ़ रिकॉर्ड रखता है। यह कोई पैसा न लेता, न रखता, न भेजता है, और यह कोई चिट फ़ंड या वित्तीय सेवा नहीं है। WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="KittyBook", pkg="com.mayank.kittybook", reminders=True,
    title_en="KittyBook: Kitty & BC Hisaab", title_hi="KittyBook: किटी और BC हिसाब",
    short_en="Kitty party, BC and committee records: who paid, who took the pot. Offline.",
    short_hi="किटी पार्टी, BC और कमेटी का हिसाब: किसने दिया, किसने उठाया। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Groups with members, monthly share and due day", "Tick who paid each round; part payments",
              "Who takes the pot, with lucky draw and custom amount", "Dues across all groups and pots to give",
              "WhatsApp reminders and round status sharing; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["सदस्य, हर महीने का हिस्सा और तारीख़ के साथ समूह", "हर राउंड में किसने दिया टिक करें; आंशिक भुगतान",
              "पैसे कौन उठाएगा, लकी ड्रॉ और अपनी रकम के साथ", "सभी समूहों का बकाया और देने वाले पैसे",
              "WhatsApp रिमाइंडर और राउंड की स्थिति शेयर; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Finance", category_why="personal record of group savings contributions (no money handled)",
    target="18+ only",
    policy_notes="""No sensitive-permission declaration is needed.
**Financial features** declaration: KittyBook is a personal record only (no payments, loans, deposits or money transfer). If Play asks, choose *My app doesn't provide any financial features*; the listing and terms state it is not a chit fund or financial service.""",
    tagline="Kitty party, BC and committee record keeper",
    features=[
        "Groups (name, monthly share, first month, due day, note) with ordered members (name, phone)",
        "Group screen: rounds by month, ✓ paid / part payments, pot giving with lucky draw and custom amount, member summary, share status",
        "Dues tab: unpaid shares across groups (due within 3 days or overdue) and pots to give; WhatsApp reminders",
        "Close / reopen groups; finished groups listed separately",
        "Daily reminder near due dates; CSV backup",
    ],
))
