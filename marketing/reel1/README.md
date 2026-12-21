# Reel 1 — "POV: you open Instagram for the 47th time today"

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
