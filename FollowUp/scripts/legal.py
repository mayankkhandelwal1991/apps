#!/usr/bin/env python3
"""FollowUp privacy policy and terms (EN + HI) from tools/legal.py. Then run scripts/make_legal_pages.py."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from legal import write

write(ROOT, "FollowUp", reminders=True, en=dict(
    what="a follow-up reminder app for leads and customers",
    cannot="FollowUp does not read your phone's contacts, call log, SMS or WhatsApp chats, does not use your location, camera or microphone, and never sends messages by itself: WhatsApp, SMS and calls open in their own apps and you press send or call.",
    stores=[
        "The leads you add: name, optional phone number, tag, stage, expected amount, next follow-up date and an optional note.",
        "The history you record for each lead: calls, messages, meetings and notes, with date and text.",
        "The message templates you save.",
    ],
    remind_for="follow-ups due today and follow-ups that are overdue",
    audience="adults (18 and over) such as shop owners, agents, freelancers, sales people and small businesses",
    delete="a lead, a history entry or a saved message",
    tool=[
        "FollowUp is a personal list of people to follow up with, plus a shortcut to message or call them from your own apps.",
        "It is not affiliated with WhatsApp or Meta. Use it only to contact people who expect to hear from you, and follow WhatsApp's terms and the laws on unsolicited messages that apply to you.",
    ],
    check="Follow-up dates and amounts come from what you enter. The developer is not responsible for missed follow-ups, lost business or messages you send.",
    data="Your leads, their history and your saved messages",
), hi=dict(
    what="लीड और ग्राहकों के फ़ॉलो-अप का रिमाइंडर ऐप",
    cannot="FollowUp आपके फ़ोन के कॉन्टैक्ट, कॉल लॉग, SMS या WhatsApp चैट नहीं पढ़ता, आपकी लोकेशन, कैमरा या माइक्रोफ़ोन इस्तेमाल नहीं करता, और खुद कभी मैसेज नहीं भेजता: WhatsApp, SMS और कॉल अपने ऐप में खुलते हैं और भेजना या कॉल करना आप दबाते हैं।",
    stores=[
        "आपकी जोड़ी गई लीड: नाम, वैकल्पिक फ़ोन नंबर, टैग, स्थिति, अपेक्षित रकम, अगले फ़ॉलो-अप की तारीख़ और वैकल्पिक नोट।",
        "हर लीड का आपका दर्ज किया इतिहास: कॉल, मैसेज, मुलाक़ात और नोट, तारीख़ और टेक्स्ट के साथ।",
        "आपके सेव किए मैसेज टेम्पलेट।",
    ],
    remind_for="आज के और देर हो चुके फ़ॉलो-अप",
    audience="वयस्क (18 साल और उससे बड़े), जैसे दुकानदार, एजेंट, फ़्रीलांसर, सेल्स और छोटे व्यापार",
    delete="कोई लीड, इतिहास की एंट्री या सेव मैसेज",
    tool=[
        "FollowUp उन लोगों की निजी सूची है जिनका फ़ॉलो-अप करना है, साथ में आपके अपने ऐप से उन्हें मैसेज या कॉल करने का शॉर्टकट।",
        "यह WhatsApp या Meta से जुड़ा नहीं है। इसे सिर्फ़ उन लोगों से संपर्क के लिए इस्तेमाल करें जो आपसे बात की उम्मीद रखते हैं, और WhatsApp की शर्तों और बिना माँगे मैसेज से जुड़े लागू कानूनों का पालन करें।",
    ],
    check="फ़ॉलो-अप की तारीख़ें और रकम आपके डाले गए डेटा से आती हैं। छूटे फ़ॉलो-अप, व्यापार के नुकसान या आपके भेजे मैसेज के लिए डेवलपर ज़िम्मेदार नहीं है।",
    data="आपकी लीड, उनका इतिहास और आपके सेव मैसेज",
))
print("legal texts written")
