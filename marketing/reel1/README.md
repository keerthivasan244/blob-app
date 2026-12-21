# Reel 1 — three hook variants for an A/B test

Only the first 1.9 s differ; the pause screen, payoff and end card are identical, so views compare the hooks alone.

| Variant | Hook | Files |
|---|---|---|
| A `pov-47th` | POV · you open Instagram / for the **47th** time / today. | `blob-reel1-pov-47th.*` |
| B `guilt-trip` | screen time hack · an app that / guilt-trips you / and it **WORKS.** | `blob-reel1-guilt-trip.*` |
| C `late-night` | 11:47 PM · me: / “just one reel” / **my blob:** | `blob-reel1-late-night.*` |

**Two end cards.** Files ending in `-beta` end with "Join the beta · Link in bio · Android": use them before launch.
The others end with "Search “Blob focus pet” on Google Play": use them once Blob is live there.

Build one with `python3 build.py <variant>` (default `pov-47th`), adding `--beta` for the pre-launch end card; the hooks live in `VARIANTS` at the top of `build.py`.

- `blob-reel1-pov-47th.mp4` — the reel (1080×1920, 12.9 s, H.264, −14 LUFS). Upload this.
- `blob-reel1-pov-47th.jpg` — cover frame (the pause screen).
- `blob-reel1-pov-47th.html` — the same film as a self-contained HTML player (Chrome/Edge).

To edit: change files in `parts/`, then

```bash
F=../../app/src/main/res/font
python3 fonts.py local "Fredoka" $F/fredoka_semibold.ttf:600 $F/fredoka_bold.ttf:700 > fonts.css
python3 fonts.py local "Nunito" $F/nunito_semibold.ttf:600 $F/nunito_bold.ttf:700 $F/nunito_extrabold.ttf:800 >> fonts.css
python3 build.py && python3 verify.py film.html check && python3 verify.py film.html mp4 30 --mp4 blob-reel1-pov-47th.mp4
```
(needs `pip install websocket-client pillow numpy`, Chrome and ffmpeg)
