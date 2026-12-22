# Meet Bob the Blob: treatment (v2)

**Format:** Instagram Reel / YouTube Short, 1080×1920, 24 fps, 26 s, built to loop.
**Language:** English, all type on screen. No voice by default.
**Style:** based on Lemo-Opuscar's **Swiss Motion Graphics**, with one change (below).

## Style: what we keep, what we changed

**Kept from Swiss Motion Graphics:**
- a white page with a visible 6-column grid;
- one typeface (Instrument Sans), flush left, with clip-reveal entrances;
- precise `cubic-bezier(.7,0,.2,1)` snaps, one action per beat;
- a caption row with a scene counter;
- knife cuts and an ordered ripple as transitions.

**Changed: the colour logic.** Swiss allows one signal colour. You asked for "more colourful and happening", so the picture now uses the app's own candy palette: Bob orange, plum, lilac, pink, mint, sky, sun yellow and wood. Every fill stays flat, with no gradients or shadows.

To keep the design clean, colour lives only in Bob, his house and confetti. Type and page furniture stay ink and grey on white. Props pop in with a small overshoot, so the house feels alive; the grid and type stay exact.

This is a custom version of the library style. It changes the style's colour rule, so it isn't the library style anymore. If you want to reuse it for future reels, it can be saved as your own style.

## The idea in one line

The doomscroll drains the colour out of Bob's house; Bob says no, and focusing brings the colour back, with coins to decorate.

## Why Bob's house is the stage

The house is the app's reward loop: focus earns coins, and coins decorate the house. So the reel shows the house **being built, losing its colour to the feed, getting it back, and growing**. That's the app's promise told visually, not just a backdrop.

The house is redrawn from the app's own house (`app/src/main/assets/house`): the bedroom upstairs (bed, locker, heart calendar, mint curtains, plant), and the study downstairs (desk, lamp, piggy bank, mint fridge, wall clock, stairs). Everything is flattened to the reel's style.

## Three structures considered

1. **House tour.** The camera walks through the house room by room, with Bob as host. Cute, but no conflict, so there's no reason to share it.
2. **Before/after split screen.** The left half is a grey doomscroll house and the right half is a colourful focus house. Clear, but static; it reads like an ad, not a story.
3. **Colour is life (chosen).** The house builds itself and is full of colour; the feed drains it card by card; Bob stops it; colour floods back; focus adds more. It has one subject, one goal and one turn, plus a strong visual change (colour → grey → colour) that reads at thumbnail size.

## Logline and arc

A tiny blob's colourful home gets eaten by the feed, until he says no.

- **Setup:** meet Bob and his house.
- **Turn:** the feed drains the house; Bob stops it.
- **Ending:** the colour returns, focus decorates the house, and the house folds flat into the empty first frame (loop).

## Benchmark

- **Learn from:**
  - premium launch films: restraint, white space, one action per beat;
  - dollhouse cutaways in picture books: a whole home readable at once;
  - character idents: squash and stretch for personality.
- **Don't take:** any brand's typeface, character, layout or music.

## Shot list

| # | Time | Shot | Camera | Why |
|---|---|---|---|---|
| 1 | 0–4 s | **Meet.** Bob drops onto the white page; confetti pops on landing. "meet / bob / the blob." | Slow push-in | Hook in the first second: a fall, a burst of colour, a big face. |
| 2 | 4–8.5 s | **His house.** Bob hops into place, and the study, the bedroom and the roof build around him. The props pop in one per half beat. "this is / his house." | Gentle push | Colour and rhythm: something new appears on every beat. |
| 3 | 8.5–12.5 s | **The feed.** Grey reel cards slam onto the house, one per beat, and the colour drains, prop by prop. "you, at 1 AM: scroll. scroll. scroll." | Locked | A visual metaphor anyone gets in one second. |
| 4 | 12.5–15.5 s | **Stop.** Half a beat of silence. Bob jumps out to the front and braces; the feed stops dead, with a shake. "bob: no." on a white card. | Push in on Bob | The turn. Bob fills a third of the frame. |
| 5 | 15.5–17.5 s | **Colour back.** A knife line slices the feed; the cards collapse, nearest first. Bob hops home, and colour floods out from him, room by room. | Ease back to wide | The native move and the emotional peak: the payoff of the drain. |
| 6 | 17.5–21.5 s | **Focus.** Bob naps at his desk; the timer ticks in the caption row. Coins drop into the piggy bank; string lights, a star poster and a flower pop in. "focus. earn. decorate." | Push into the study | The app's loop in three words, each with its own action. |
| 7 | 21.5–26 s | **End.** Bob runs up to the bedroom and bounces on his bed with confetti. "Blob: Focus Pet", plus "join the beta". He hops off the top, the house folds flat, and the page is empty: it loops to shot 1. | Wide, hold | Title and CTA, then a seamless loop. |

## Cue map (120 BPM: a beat is 0.5 s, a bar is 2 s, 13 bars)

| Time | Picture | Sound |
|---|---|---|
| 0.75 | Bob lands, confetti | Felt thump, sine boing, confetti sparkle |
| 1.0 / 1.25 / 1.5 | meet / bob / the blob. | Type ticks; marimba pickup |
| 4.0–4.5 | Bob hops into the house | Boing |
| 4.5 / 4.75 / 5.0 | Walls, walls, roof | Wooden block snaps; kit and bass enter |
| 5.5–8.0 | 11 props pop, one per half beat | A rising pluck per prop (a scale) |
| 9.0–12.0 | 7 reel cards slam | Paper slaps; each removes a layer of the music |
| 12.5–13.0 | Bob jumps | **Silence** |
| 13.0 | The feed stops | Big thunk, then just the bass |
| 15.75–16.0 | Knife line, collapse | Snick, paper collapse |
| 16.5–17.5 | Colour flood | Glissando up; the full band returns |
| 18.5–19.0 | Coins | Three coin chimes |
| 19.5–20.0 | Decor pops | Sparkle plucks |
| 22.0–23.5 | Bed bounces, confetti | Bed-spring boings, confetti sparkles |
| 24.75–25.5 | House folds | Three soft paper folds, resolve chord |

## Sound design

- **Music:** marimba and glockenspiel over a motorik kit and bass, bright and major.
- **The drain:** each card slam strips a layer of the arrangement, so the music empties as the colour does.
- **The flood:** brings the arrangement back.
- **Bob alone sings:** every boing and hop is a sine glide that follows his height.

## Type

Instrument Sans Bold and Regular, flush left, −2% tracking.
- Ink for statements; grey for lead-ins.
- Colour for three words only: "the blob." (Bob orange), "his house." / "decorate." (plum) and "earn." (gold).
- Holds meet the reading rule (letters ÷ 15 + 1.5 s).

## Open questions

- **Name:** the app calls the pet "Mochi"; this reel calls him "Bob". Pick one before launch.
- **Voice:** none by default (most reels play muted); an optional TTS line "meet bob the blob" could be added.
- **CTA:** "join the beta · link in bio" until the app is on Google Play.
