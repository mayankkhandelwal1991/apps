#!/usr/bin/env python3
"""FollowUp store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Every enquiry is money. FollowUp makes sure you get back to each one on time. Add the people you need to follow up with, pick a date, and every morning FollowUp shows who to call or message today. Send a WhatsApp message from a ready template in one tap. For shops, real estate and insurance agents, tutors, freelancers, boutiques, caterers, sales people and any small business. In English and Hindi.

TODAY'S FOLLOW-UPS
• One list of who to contact today, with overdue ones first
• Tap ✓ when done and pick the next date: tomorrow, 3 days, 1 week, 2 weeks, 1 month or any date
• See the next 7 days, and leads that have no follow-up date yet

WHATSAPP IN ONE TAP
• Save your own messages, or start with ready-made ones (first reply, checking in, payment reminder, thank you)
• {name} is filled in with the person's first name
• Opens WhatsApp or WhatsApp Business with the message typed; you press send
• Or send by SMS or any other app, or call directly

EVERY LEAD IN ONE PLACE
• Stages: New, In talks, Hot, Won, Lost
• Tag leads by source, product or area and search by name, phone or tag
• Expected amount for each lead and the total in your pipeline
• History of every call, message, meeting and note

DAILY REMINDER
• One notification at the time you choose with today's and overdue follow-ups

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Does not read your contacts, call log or chats, and never sends anything by itself
• Your data stays on your phone. Save a backup file (CSV, opens in Excel or Google Sheets) and restore it on a new phone

FollowUp is not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
हर पूछताछ में पैसा है। FollowUp पक्का करता है कि आप हर एक को समय पर जवाब दें। जिनका फ़ॉलो-अप करना है उन्हें जोड़ें, तारीख़ चुनें, और FollowUp हर सुबह बताएगा कि आज किसे कॉल या मैसेज करना है। तैयार टेम्पलेट से एक टैप में WhatsApp मैसेज भेजें। दुकान, प्रॉपर्टी और बीमा एजेंट, ट्यूटर, फ़्रीलांसर, बुटीक, कैटरर, सेल्स और हर छोटे व्यापार के लिए। हिंदी और अंग्रेज़ी में।

आज के फ़ॉलो-अप
• आज किससे संपर्क करना है उसकी एक सूची, देर वाले सबसे ऊपर
• हो जाने पर ✓ दबाएँ और अगली तारीख़ चुनें: कल, 3 दिन, 1 हफ़्ता, 2 हफ़्ते, 1 महीना या कोई भी तारीख़
• अगले 7 दिन देखें, और वे लीड भी जिनकी अभी कोई तारीख़ नहीं

एक टैप में WhatsApp
• अपने मैसेज सेव करें, या तैयार मैसेज से शुरू करें (पहला जवाब, हाल-चाल, भुगतान याद, धन्यवाद)
• {name} की जगह व्यक्ति का पहला नाम अपने-आप
• WhatsApp या WhatsApp Business मैसेज लिखा हुआ खुलता है; भेजना आप दबाते हैं
• या SMS या किसी और ऐप से भेजें, या सीधे कॉल करें

हर लीड एक जगह
• स्थिति: नई, बातचीत, पक्की होने वाली, पक्की, हाथ से गई
• लीड को स्रोत, सामान या इलाक़े का टैग दें और नाम, फ़ोन या टैग से खोजें
• हर लीड की अपेक्षित रकम और कुल रकम
• हर कॉल, मैसेज, मुलाक़ात और नोट का इतिहास

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना, आज और देर वाले फ़ॉलो-अप के साथ

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपके कॉन्टैक्ट, कॉल लॉग या चैट नहीं पढ़ता, और खुद कुछ नहीं भेजता
• आपका डेटा आपके फ़ोन पर ही रहता है। बैकअप फ़ाइल (CSV, Excel या Google Sheets में खुलती है) सेव करें और नए फ़ोन पर रीस्टोर करें

FollowUp, WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="FollowUp", pkg="com.mayank.followup", reminders=True,
    title_en="FollowUp: Lead Reminders", title_hi="FollowUp: लीड रिमाइंडर",
    short_en="Follow up every lead on time: daily list, quick message templates, reminders.",
    short_hi="हर लीड का समय पर फ़ॉलो-अप: रोज़ की सूची, तैयार मैसेज टेम्पलेट, रिमाइंडर।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Today's follow-ups with overdue first", "Quick next date: tomorrow, 3 days, 1 week, 2 weeks, 1 month",
              "WhatsApp, SMS or call with saved message templates", "Lead stages, tags, expected amount, search and history",
              "Daily reminder and CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["आज के फ़ॉलो-अप, देर वाले सबसे ऊपर", "अगली तारीख़ जल्दी: कल, 3 दिन, 1 हफ़्ता, 2 हफ़्ते, 1 महीना",
              "सेव मैसेज टेम्पलेट से WhatsApp, SMS या कॉल", "लीड की स्थिति, टैग, अपेक्षित रकम, खोज और इतिहास",
              "रोज़ का रिमाइंडर और CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Business", category_why="lead and customer follow-ups for small businesses",
    target="18+ only",
    tagline="Lead and customer follow-ups for Indian small businesses",
    features=[
        "Leads: name, phone, tag, stage (new, in talks, hot, won, lost), expected amount, next follow-up date, note",
        "Today: due and overdue follow-ups with one-tap done + next date, next 7 days, leads without a date",
        "Message templates with {name}; opens WhatsApp via wa.me link (no internet permission), SMS, share or dial",
        "History per lead: calls, WhatsApp, meetings, notes; search and stage filter",
        "Daily reminder (WorkManager) listing due and overdue follow-ups",
    ],
))
