# Blob

A focus pet for Android. Pick the apps you want to use less. Whenever you open one,
Blob appears first, breathes with you for a few seconds, and asks if you really want in.
Walk away and stay away, and Blob grows.

## What the app does

- **Onboarding:** meet your blob, name it, pick its colour and choose the apps it guards.
- **Its name everywhere:** the name you choose shows on the board above the bed, on every page and in the
  widgets. You can rename it twice for free in the wardrobe; after that each change costs 30 coins.
- **Home: Mochi's house.** The app opens inside Mochi's two-floor house, and the house is the
  only way around the app: there is no tab bar. Each page is opened by exactly one thing in the house:

  | Ground floor (study) | Opens | First floor (bedroom) | Opens |
  |---|---|---|---|
  | Desk | Focus | Locker | Guarded apps (the padlock opens and you see them inside first) |
  | Fridge | Tasks (done ones become gold stars on the door) | Bed | Weekly dream |
  | Mailbox | Friends | Wardrobe | Dress up |
  | Firefly jar | Today's numbers | Stairs doorway | Back downstairs |
  | Window | Weather card | | |
  | Piggy bank | Shop | | |
  | Stairs (first steps, on the left) | Upstairs | | |

  Everything else (clock, hourglass, candle, plants, calendar, egg, toolbox) is just there to look
  at. Only a tap on the thing itself opens it: each one follows its own outline, so a tap just
  beside it, or on its neighbour, does nothing. Pages slide in over the house, which stays loaded
  underneath, so going back is instant. Every page has a "House" link at the top, and the back
  gesture also returns to the house.
  Tap the stairs and Mochi hops across the floor and up the steps, behind the railing, into the doorway; the house moves
  to the other floor and he runs in to his spot (and the same on the way down). Tap him and he
  jumps for joy. Rub him and his soft body leans a little after your finger, then wobbles back;
  keep rubbing and he squeezes his eyes shut, blushes and sparkles. Press and hold
  anywhere empty and his eyes follow your finger.
- **Music and sounds:** a gentle two-minute lullaby plays while the app is open. It fades in from
  silence and out to silence, then begins again after a short breath, so it never cuts. Leaving the
  app fades it away; coming back fades it in. Mochi makes a soft pat with each hop on the floor and
  the stairs, a little "boing" when he jumps, and a happy coo now and then while you rub him.
  Buttons give a soft, short tick when pressed. The music and Mochi's sounds were made with
  ElevenLabs (`app/src/main/res/raw`).
- **First-run tour:** the first time Blob opens (after setup), a short guided tour walks through
  the house in the order you would use it on a normal day: say hi to Mochi, level and coins, plan in
  the fridge, focus at the desk, the window, the shop, the jar's numbers, friends, then upstairs to the
  locker (the watcher and the pause screen), the wardrobe, the bed and the settings. Each step is one short line, with no step counter. A soft spotlight
  shows what to press, with the thing exactly in the middle of its box (the box is measured from
  the thing's own drawing, `house.rectOf`); you can tap the lit thing yourself or press Next, go Back, or Skip. Settings →
  "Take the tour again" replays it.
- **Rub purr:** rubbing Mochi gives a light tick you feel with each stroke, and now
  and then a happy coo with a short three-beat purr (`Haptics.kt`). Turn vibration off in Settings to stop it.
- **Settings** (the gear at the top right of the house): language, music volume and sound effects
  volume (smooth sliders: touch anywhere on the bar or drag), and vibration. The four main languages
  (English, हिन्दी, தமிழ், Español) are always shown; "More languages" opens Français, Deutsch,
  Português, Italiano, Bahasa Indonesia, 日本語, 한국어, 中文, বাংলা, తెలుగు and मराठी. Changes apply
  at once and are kept on the phone. Your blob's name shows in Settings too.
- **Translations:** every text in the app goes through `tr()` (`I18n.kt`), keyed by its English
  text. The tables live in `i18n/<code>.txt` (one `id<TAB>text` line per text, with the same ids as
  `i18n/en.txt`); `python3 i18n/build.py` checks every language has every text with the same
  `{0}` slots and writes `app/src/main/assets/i18n/<code>.json`, which the app reads. Anything
  without a translation, such as a task you typed or your blob's name, shows as it is. All languages
  other than English were written by Claude and would benefit from a native speaker's review.
- **One Mochi everywhere:** the pages, the pause screen and both widgets all draw the same Mochi as
  the house, with faces for each mood (happy, calm, sleepy, worried, focused, hungry).
- **Any screen size:** the house always shows the part that matters as large as the screen allows,
  keeps its top bar clear of the status bar, and sits on a night-sky backdrop on tablets. Pages keep
  a comfortable reading width on tablets and stay clear of the system bars.
- **Mochi widget:** just Mochi on your home screen, no box and no background, in his colour and
  hat. Tap him and he squeezes his eyes shut, blushes and sparkles for a moment.
- **Window weather (optional):** the view outside moves (clouds, birds, a swaying tree) and can
  show the real weather where you are: rain, thunderstorms with lightning, clear nights. It is off
  until you turn it on in the window card. Then Blob sends only your rough area (about 10 km) to
  Open-Meteo every 30 minutes while the house is open. You can also preview each weather.
- **Coins and the shop:** +3 coins a task, +10 a finished focus session, +5 a walk-away. Tap the
  piggy bank to open the shop: 17 things for the house on three shelves (Cosy, Glow, Fun), from a
  25-coin cactus pal to a 500-coin golden blob. Each is Common, Rare, Epic or Legendary by price,
  and many move in the house (a goldfish that swims, a sleepy kitty, a spinning record player, a
  lava lamp, a disco ball). Glowing things light up above the dark at night. The shop shows how
  full your house is, the next thing to save for, and **today's deal**: one thing you can already
  buy at 30% off until midnight. Buying something plays a chime and a little celebration, and
  "See it in the house" takes you to its floor with a burst of sparkles round it.
- **Today's numbers** (the firefly jar): a Sunday-to-Saturday week strip where only today is
  highlighted, your blob in its little scene, level and XP, today's walk-aways, focus minutes and
  tasks, and any reward that is on its way. Below it, **your history**: pick Day, Week, Month,
  3 months, 6 months or Year, then Walk-aways, Focus, Tasks or XP. Bars grow in (days, weeks or
  months depending on the range), a dashed line marks the average, tap a bar for its number, swipe
  or use the arrows to go back in time, and a line compares it with the period before.
- **Pause screen:** a calm, breathing countdown before a guarded app opens. Its length depends
  on the pause strength you choose (Gentle 5–15 s, Firm 10–20 s, Strict 15–30 s) and grows the
  more you open the same app in a day. Choose "No, take me back", "Yes, 2 min" or "Yes, 10 min",
  or "Focus with your blob instead". During a focus session it reminds you that you're focusing.
- **Fair XP:** walking away earns +10 XP, but only if you stay off that app for 20 minutes.
  Opening it again cancels the reward. Walking-away XP is capped at 100 a day.
- **Focus timer:** 15, 25, 45 or 60 minutes, tied to a task if you like. Pause, add 5 minutes
  or end early. It keeps running with the app closed, and a notification says well done.
  1 XP per 5 minutes, +10 bonus for finishing.
- **Tasks:** today's to-do list with tags. +15 XP for each one you tick. Study, Work, Home and Me
  come ready; tap "New tag" to make your own and pick its colour from 20 (each colour belongs to
  one tag only). Hold a tag to rename it, recolour it or delete it.
- **Dress up:** Mochi stays in view, drawn exactly as in the house, while you pick Colour, Hat or
  Name. Peach (Mochi's own) and the four favourite colours, Sky, Lilac, Mint and Rose, are yours
  from the start; thirteen more (Butter, Coral, Aqua, Cherry, Grape, Ocean, Lime, Bubblegum, Tangerine,
  Cocoa, Cloud, Midnight, Gold) and the hats (beret, flower crown, headphones, crown) unlock as your blob levels up.
- **Weekly dream:** your last 7 days: walk-aways, focus minutes per day, tasks, XP, streak and
  time saved, with a share button.
- **Guarded apps:** switch apps on and off, add or remove apps, set the pause strength, check
  that the watcher works, add widgets.
- **Friends:** invite a friend through any app. Co-focus and baby blobs need a server and are
  marked "coming soon".
- **Widgets:** Mochi (see above), and a one-tap "Focus with your blob" shortcut.

Everything stays on the phone, except the optional window weather (your rough area, sent to Open-Meteo).
Blob only sees the *name* of the app in front, never the screen.

## Install on your phone

1. On your Android phone, open this repo's **Releases** page and the **latest** release.
2. Tap **blob.apk** to download it. If asked, allow your browser to install unknown apps.
3. Open Blob and follow the setup card:
   - Tap **Turn on Blob Watcher**. The first time, Blob shows what the watcher sees (only the name of the
     app that opens), what it does (the pause screen, and Home when you walk away), that nothing leaves the
     phone, and that you can turn it off any time. **I agree, open settings** opens Accessibility settings;
     **Not now** opens nothing. This is the prominent disclosure Google Play asks for.
   - Turn on **Blob Watcher** in Accessibility settings.
   - On Android 13+, if the switch is greyed out: App info → ⋮ → **Allow restricted settings**, then try again.
     (Only for an APK installed directly; the tip is hidden when Blob comes from Google Play.)
   - Optionally allow **Usage access** for open counts.
4. Tap **Choose apps**, pick a few, and save. Then try opening one.

Some phones (Xiaomi, Oppo, Vivo, some Samsung models) stop background services to save battery.
If Blob stops appearing, set Blob's battery usage to **Unrestricted** in App info.

## How builds work

Every push to `main` runs GitHub Actions (`.github/workflows/build.yml`). It builds a debug APK
and publishes it to the `latest` release. Nothing needs installing on your computer.

It also builds the Play Store bundle (`blob.aab`). On `main`, once the upload key is in the
repository's secrets, the bundle is signed and added to the same release. The steps for
Google Play, the store text and the store graphics are in [`play-store/`](play-store/SETUP.md).
The privacy policy is `docs/privacy.md`, served by GitHub Pages.

To work on it locally instead, open the folder in Android Studio.

## Project layout

```
app/src/main/java/com/blobapp/blob/
  MainActivity.kt        App shell: the house, the pages it opens, links from widgets and the pause screen
  House.kt               The house (WebView), where each object leads, the weather card
  Shop.kt                The illustrated shop
  MochiArt.kt            Mochi's drawing, shared by every screen and widget
  ScreensToday.kt        Today, weekly dream, setup card
  ScreensStats.kt        History charts (day to year) on the jar page
  ScreensSettings.kt     Settings: language, volume sliders, vibration, replay the tour
  TaskTags.kt            Task tags and their 20 colours; TaskTagsUi.kt: picking and making tags
  Tour.kt                The first-run guided tour and its spotlight
  Haptics.kt             The one-second purr vibration
  I18n.kt                tr(), the language list and the chosen language
  ScreensFocus.kt        Focus timer and tasks
  ScreensBlob.kt         Dress up and friends
  ScreensSetup.kt        Onboarding, guarded apps, app picker
  BlobUi.kt              Colours, fonts, icons and shared building blocks
  PauseScreen.kt         The pause screen UI
  PauseOverlay.kt        Draws the pause screen on top of the app that was opened
  BlobWatcherService.kt  Accessibility service that notices which app opened
  BlobView.kt            Colours, hats and moods; Mochi on a page, gently animated
  BlobBitmap.kt          A still picture of the blob, for the widgets
  BlobWidget.kt          The two home-screen widgets
  BlobMoods.kt           Mood rules shared by the app and the widgets
  FocusAlarm.kt          Ends focus sessions on time and says well done
  BlobStore.kt           Everything Blob remembers (on-device storage)
  PhoneAccess.kt         Permission checks, settings shortcuts, app list, usage stats
```

## The house drawing

The house is generated, not hand-drawn. `design/house/` holds the generator shared with the design
canvas. Shop items are drawn once in `design/house/items.py`, which places them in the house and
writes their shop pictures (`res/drawable/shop_*.xml`, run `python3 design/house/items.py`).
After changing it, run `python3 design/house/export_app.py` to rebuild
`app/src/main/assets/house/` (the page, its runtime `house.js` and the fonts).
