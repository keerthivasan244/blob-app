# Bob drop v3: faster, a zoom cut on every shot

Same 16 bars and beat grid as v1/v2 (*Delilah* by Fred again.., 3:02.40–3:29.91, 139.58 BPM, drop at 7.05 s).
v2 had 5 zoom-throughs and 7 colour flips; v3 has about **46 cuts**, and they speed up as the reel goes.

- **Hook (0–7 s):** a hard zoom cut on every beat: phone feed → reel counter → feed → clock → fanned reel cards…
  Then a cut on every half beat as the counter climbs 52 → 112, each with a colour flip. When the bass cuts, the screen goes dark:
  the phone glows, Bob's eyes open in it, and he climbs out. A "POV: one more reel." / "it's 3 AM." caption carries the story from frame one.
- **After the drop:** a new shot every 2 beats (colour, tilt and scale change), each popping in with a zoom cut.
  Each scene change is a push-out/pop-in: the old scene shrinks away with a twist and speed streaks, and the new one pops up to full frame.
- **Nothing is ever cut off:** zooms never go past full frame. The phones are scaled to fit, Bob appears whole inside the phone during the freeze,
  and stickers and numbers are kept inside the frame. `node check_visibility.mjs <this folder>` checks every frame:
  Bob and every resting sticker must be fully inside the frame (and inside the phone screen when drawn in one), and so must every line of text.
- **Readable while it cuts:** the words sit on a steady type layer, with captions as white pills.
- **Builds to the end:** the end card keeps cutting, the background flips, and four feature stickers (streak, coins, focus, feed blocked)
  pop in one per beat in a grid above Bob.

Posting: upload `bob-drop-v3_silent.mp4` and add the song from Instagram's music picker at **3:02**.
Rebuild: `sh build.sh /path/to/song.mp3`.
Fonts (SIL Open Font License): Inter Tight, Boldonse, Instrument Serif, Geist Mono, Fredoka.
