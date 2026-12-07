#!/usr/bin/env python3
"""ShaadiPlanner store listing, release notes, data-safety, first-release doc and README (tools/play_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from play_kit import write

FULL_EN = """
Plan the wedding without notebooks and endless WhatsApp lists. ShaadiPlanner keeps the guest list with how many people are coming, the budget with every vendor and payment, and a ready checklist with due dates counting down to the big day. Send invitations on WhatsApp in one tap. For weddings, engagements, mundan, griha pravesh and every family function. In English and Hindi.

COUNTDOWN
• 45 days to go, with venue and date
• Guests coming, budget left and the next to-dos on one screen

GUEST LIST
• Each family or person with the number of people coming
• Bride's side, groom's side or common; groups like Relatives, Office, Friends
• Reply: coming, maybe, not coming, awaiting reply; invited or not
• Search and filter; share the list with the family
• Send the invitation on WhatsApp or SMS

BUDGET AND VENDORS
• Venue, catering, decoration, photo, music, makeup, clothes, jewellery, cards, transport, pandit, gifts
• Agreed amount, advance and payments, balance and when it is due
• Total booked vs your budget, and what's left

CHECKLIST
• A ready list of 22 common tasks, each due the right number of days before the event
• Add your own, tick them off

DAILY REMINDER
• One notification at the time you choose: to-dos due and vendor balances due soon

PRIVATE AND OFFLINE
• No sign-up, no ads, no internet permission
• Your plans stay on your phone. Save a backup file (CSV) and restore it on a new phone

Not affiliated with WhatsApp or Meta.
"""

FULL_HI = """
शादी की तैयारी अब कॉपी और लंबी WhatsApp सूचियों के बिना। ShaadiPlanner मेहमानों की सूची कितने लोग आएँगे के साथ रखता है, बजट हर वेंडर और भुगतान के साथ, और बड़े दिन तक की तारीख़ों वाली तैयार चेकलिस्ट। एक टैप में WhatsApp पर न्योता भेजें। शादी, सगाई, मुंडन, गृह प्रवेश और हर पारिवारिक कार्यक्रम के लिए। हिंदी और अंग्रेज़ी में।

उलटी गिनती
• 45 दिन बाकी, जगह और तारीख़ के साथ
• कितने मेहमान आएँगे, कितना बजट बचा और अगले काम, एक ही स्क्रीन पर

मेहमानों की सूची
• हर परिवार या व्यक्ति, कितने लोग आएँगे के साथ
• लड़की वाले, लड़के वाले या दोनों के; रिश्तेदार, ऑफ़िस, दोस्त जैसे समूह
• जवाब: आएँगे, शायद, नहीं आएँगे, जवाब बाकी; न्योता दिया या नहीं
• खोजें और छाँटें; सूची परिवार के साथ शेयर करें
• WhatsApp या SMS पर न्योता भेजें

बजट और वेंडर
• जगह, खाना, सजावट, फ़ोटो, संगीत, मेकअप, कपड़े, गहने, कार्ड, गाड़ियाँ, पंडित, तोहफ़े
• तय रकम, एडवांस और भुगतान, बाकी और कब देना है
• आपके बजट के मुकाबले कुल बुक, और कितना बचा

चेकलिस्ट
• 22 आम कामों की तैयार सूची, हर काम कार्यक्रम से सही दिन पहले
• अपने काम जोड़ें, पूरे होने पर टिक करें

रोज़ का रिमाइंडर
• आपके चुने समय पर एक सूचना: बाकी काम और जल्द देने वाले वेंडर के पैसे

निजी और ऑफ़लाइन
• न साइन-अप, न विज्ञापन, न इंटरनेट की अनुमति
• आपकी तैयारी आपके फ़ोन पर ही रहती है। बैकअप फ़ाइल (CSV) सेव करें और नए फ़ोन पर रीस्टोर करें

WhatsApp या Meta से जुड़ा नहीं है।
"""

write(ROOT, dict(
    name="ShaadiPlanner", pkg="com.mayank.shaadiplanner", reminders=True,
    title_en="ShaadiPlanner: Wedding Planner", title_hi="ShaadiPlanner: शादी की तैयारी",
    short_en="Wedding guest list, budget, vendors and checklist with countdown. Offline.",
    short_hi="शादी के मेहमान, बजट, वेंडर और चेकलिस्ट, उलटी गिनती के साथ। ऑफ़लाइन।",
    full_en=FULL_EN, full_hi=FULL_HI,
    notes_en=["Countdown with guests, budget and next to-dos", "Guest list with people count, sides, groups and replies",
              "Vendors with agreed amount, payments and balance due", "Ready 22-task checklist with due dates",
              "WhatsApp invitations; share guest list; CSV backup", "English and Hindi, fully offline, no sign-up"],
    notes_hi=["उलटी गिनती, मेहमान, बजट और अगले काम", "लोगों की संख्या, पक्ष, समूह और जवाब के साथ मेहमानों की सूची",
              "तय रकम, भुगतान और बाकी के साथ वेंडर", "तारीख़ों के साथ 22 कामों की तैयार चेकलिस्ट",
              "WhatsApp पर न्योता; मेहमानों की सूची शेयर; CSV बैकअप", "हिंदी और अंग्रेज़ी, बिना इंटरनेट, बिना साइन-अप"],
    category="Events", category_why="wedding and family event planning",
    target="18+ only",
    tagline="Wedding and family event planner",
    features=[
        "Event setup (name, date, venue, budget) with countdown home screen",
        "Guests: people count, side, group, phone, reply, invited; search, filters, share list, WhatsApp / SMS invitation",
        "Budget: vendors by category with agreed amount, payments, balance due date; budget vs booked",
        "To-do: ready 22-task checklist dated back from the event; add / edit / tick",
        "Daily reminder for due to-dos and vendor balances; CSV backup",
    ],
))
