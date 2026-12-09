#!/usr/bin/env python3
"""Clock Master Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Clock Master: learn to tell the time with a friendly cuckoo clock!

★ Set the clock
"Time to eat breakfast at half past 7!" Drag the hands round the clock (or use the big buttons) and tap Check. Move the long hand past 12 and the short hand moves on, just like a real clock.

★ Read the clock
"What time do we go to school?" Look at the hands and pick the right time.

★ A whole day, in order
Each level is a day: wake up, breakfast, school, lunch, the park, music class, dinner, bath and bed. The sky turns to night for evening times.

★ The cuckoo pops out!
Every right answer opens the little door and the cuckoo sings.

★ Step by step
O'clock, then half past, then quarter past and quarter to, then five-minute times. Early levels show the minute numbers round the edge. Gentle hints say which hand to look at.

★ 30 days + a daily clock

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a day
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Clock Master", folder="GAME_42_Clock_Master", pkg="com.mayank.clockmaster", version="1.0.0",
        title="Clock Master: Tell the Time",
        short="Set and read a cuckoo clock through a busy day. Learn to tell the time!",
        full=FULL,
        notes=["30 days + daily clock", "O'clock to five-minute times", "Drag the hands or use buttons", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
