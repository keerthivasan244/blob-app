# Meet Bob the Blob: treatment

**Style:** Swiss Motion Graphics (white page, one grid, one typeface, one signal colour).
**Format:** Instagram Reel / YouTube Short, 1080×1920, 24 fps, 24 s, built to loop.
**Language:** English, all type on screen. Voice is optional (see the open questions at the end).

## The idea in one line

Everything on the page obeys a strict Swiss grid. Bob is the only thing that doesn't: he is soft, round, orange, and he bounces. He breaks the doomscroll the same way he breaks the grid.

The style gives us the "exception" for free. The page is black, white and grey, and moves with precise, snapping motion. Bob is the only colour, and the only thing allowed to squash, wobble and bounce. That contrast is the "Apple-clean but cute" look you asked for, and it makes Bob pop at thumbnail size in a fast feed.

## Three structures considered

1. **Spec sheet.** Bob is introduced like a product launch: "meet bob the blob", then his specs (size, mood, job) and the app name. Clean, but it's a list. No story, nothing to share.
2. **Day timetable.** A 24-row grid of your day gets eaten by grey "scrolling" bars; Bob wins back the hours. Smart, but it takes too long to read for a 2-second scroll decision.
3. **The exception stops the feed (chosen).** Bob drops onto an empty page, then a grey feed starts snapping up the grid, beat after beat. Bob plants himself in its path, and it stops. A knife line cuts the feed away, a giant focus timer appears, and Bob naps on it. He hops off the page, and the empty page matches the first frame, so the reel loops.

**Why 3:** it has one subject (Bob), one goal (stop the scroll) and one turn (the feed hits him and stops). The hook lands in under a second, and the loop pushes watch time over 100%, which Instagram rewards.

## Logline and arc

A tiny orange blob meets a never-ending feed, and the feed loses.

- **Setup:** meet Bob (cute, harmless).
- **Turn:** the feed runs; Bob says no and stops it.
- **Ending:** quiet focus, a happy Bob, the app name, and a loop back to an empty page.

## Benchmark

- **Learn from:** premium product-launch films for the restraint (one object, white space, type that snaps on the beat); Swiss poster systems for the grid, flush-left type and huge scale contrast; character idents for how a few frames of squash and stretch give personality.
- **Don't take:** any brand's typeface, product shapes, sounds or layouts. The type is Instrument Sans (OFL); Bob comes from the app's own art.

## Look

- **Page** `#FFFFFF`. **Grid lines** `#EFEFEC`. **Ink** `#111111`. **Greys** `#E4E4E0` / `#CFCFCA` (the feed).
- **Signal colour:** Bob's orange `#FF7A45`. Nothing else in the film uses it, except his sparkles at the end.
- **Grid:** 6 columns, 72 px margins, 24 px gutters, 24 px baseline.
- **Bob:** flat orange (no gradient, which the style forbids), ink eyes with white highlights, and a deeper orange blush in the same colour family. His silhouette and face come from `MochiArt.kt`.
- **Motion:**
  - The page uses only `cubic-bezier(.7,0,.2,1)` snaps and linear lines: no bounce, no fades. Text enters by clip-reveal.
  - Bob alone gets squash, stretch, overshoot and wobble: he is the exception.

## Shot list

| # | Time | Shot | Camera | Why |
|---|---|---|---|---|
| 1 | 0.0–4.5 | **Meet.** An empty page; Bob drops in, squashes on landing and blinks. "meet / bob / the blob." clip-reveals flush left. | Slow push-in, 1.00→1.06 | Hook in the first second: something falls. A big face, big words. |
| 2 | 4.5–8.5 | **The feed.** Grey post cards wipe in and snap up one step per beat; a "reel 46…" counter ticks. Bob watches, worried. Caption: "you, at 1 AM: / scroll. scroll. scroll." | Locked spread, the content scrolls past | The system at its most relentless; everyone recognises it. |
| 3 | 8.5–11.5 | **Stop.** Half a beat of silence. Bob hops into the column and braces, arms out. On the downbeat the feed stops dead, with a two-frame shake. "bob: no." | Push into one module (Bob), 1.0→1.22 | The turn and emotional peak. Bob fills a third of the frame. |
| 4 | 11.5–13.5 | **Knife cut.** An ink line crosses the page; the feed cards collapse to their midlines, nearest first, and the page is white again. Bob exhales. | Ease back to 1.0 | The style's native move at the peak. The film's one breath. |
| 5 | 13.5–18.0 | **Focus.** A giant "25:00" climbs in, flush left, edge to edge; Bob sits on it with eyes closed and breathes. It ticks to 24:58. Caption: "focus with bob." | Slow push, 1.00→1.07 | Extreme scale contrast: tiny Bob, huge number. Calm after the chaos. |
| 6 | 18.0–24.0 | **End.** The numeral leaves; "Blob: / Focus Pet" plus a caption row. Bob jumps with orange sparkles, then hops off the top. The type wipes away, leaving the empty page of frame 1. | Small push, then hold | Name and CTA, then the loop. |

## Beat sheet and cue map

120 BPM: one beat is 0.5 s and one bar is 2 s, 12 bars in all.

| Bar | Time | Picture | Music |
|---|---|---|---|
| 1 | 0–2 | Bob lands at 0.75 s; "meet" 1.0, "bob" 1.25, "the blob." 1.5 | Marimba pickup; felt thump plus a rising sine "boing" on the landing |
| 2–3 | 2–4.5 | Blink 2.25; a small hop 3.5 | Marimba ostinato, soft kick |
| 3–4 | 4.5–8.5 | Feed wipe 4.5; a scroll step every beat from 5.0; counter ticks | Full kit and bass (motorik); a paper "slap" on every step |
| 5 | 8.5–9.0 | Bob hops in (linear) | **Hard stop: silence** |
| 5–6 | 9.0–11.5 | The feed stops on 9.0; "bob: no." 9.25 | A big numeral thunk on 9.0, then just the bass note |
| 6–7 | 11.5–13.5 | Knife line 11.75; collapse 12.0–12.5 | Guillotine "snick"; near silence; Bob's sigh as a sine glide down |
| 7–9 | 13.5–18 | Numeral climbs 13.75–14.25; ticks at 15, 16, 17 | Glockenspiel enters, warm and slower; a clock tick on each second |
| 10–12 | 18–24 | Title 18.5; jump plus sparkles 19.0; hop off 22.0; wipe 23.25 | Full groove returns, resolves on 22.0; the tail leaves the loop clean |

## Sound design

| Section | Ambience | Foley | Music |
|---|---|---|---|
| Meet | Quiet room tone | Felt thump, sine boing, blink tick | Marimba |
| Feed | Room tone | Paper slaps, counter clicks | Kit, bass, marimba |
| Stop | **Silence** | Numeral thunk, micro rattle | Bass note only |
| Knife | Near silence | Snick, paper collapse, sigh glide | None |
| Focus | Room tone | Clock ticks, soft breathing glides | Glockenspiel and pad |
| End | Room tone | Sparkle chimes, hop boing | Full groove, resolve |

Bob is the only sound that sings: every boing, sigh and hop is a sine glide that follows his height.

## Type

Instrument Sans Bold and Regular, flush left, −2% tracking at large sizes. Captions are part of the layout, not a subtitle bar. Each word clip-reveals on its beat. Holds meet the reading rule (letters ÷ 15 + 1.5 s).

## Open questions for review

- **Name:** the app calls the pet "Mochi"; this reel calls him "Bob". Pick one before launch.
- **Voice:** a voice saying "meet bob the blob" (synthetic TTS) or type and music only? The default is type and music, because most reels play muted.
- **CTA:** the app isn't on Play yet, so the end card says "join the beta · link in bio". It can be swapped for "on Google Play" at launch.
