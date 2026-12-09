#!/usr/bin/env python3
"""Color Echo Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Color Echo: colourful little birds sing a tune. Can you sing it back?

★ Listen, watch, repeat
The birds hop and sing one after another. When it says "Your turn", tap the birds in the same order. Every round the song gets one note longer.

★ Gentle memory practice
• Each bird has its own colour and its own note, so children can remember by sight or by sound
• The notes are on a five-note scale, so every song sounds nice
• A wrong bird? No problem: the birds just sing the round again
• Replay button to hear the song once more

★ 30 songs + a daily song
Start with 3 birds and short songs, then 4, 5 and 6 birds with longer, quicker songs.

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a song
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Color Echo", folder="GAME_25_Color_Echo", pkg="com.mayank.colorecho", version="1.0.0",
        title="Color Echo: Bird Song Memory",
        short="Singing birds play a tune; kids tap them to sing it back. Memory fun.",
        full=FULL,
        notes=["30 songs + daily song", "3 to 6 singing birds", "Gentle: wrong notes just replay", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
