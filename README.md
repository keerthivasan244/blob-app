# Blob

A focus pet for Android. Pick the apps you want to use less. Whenever you open one,
Blob appears first, breathes with you for a few seconds, and asks if you really want in.
Walk away and stay away, and Blob grows.

## What the prototype does

- **App picker:** choose the apps Blob guards (common distractions are listed first).
- **Pause screen:** an unskippable countdown before a guarded app opens. 5 seconds at first,
  10 seconds from the 5th open of the day, 15 seconds from the 10th.
- **Choices:** "No, take me back", "Quick (2 min)" or "Yes, 10 min". Entering gives a pass,
  so Blob doesn't pop up again until it runs out.
- **Fair XP:** walking away earns +10 XP, but only if you stay off that app for 20 minutes.
  Opening it again cancels the reward. Walking-away XP is capped at 100 a day.
- **The blob:** drawn in code. It wobbles, blinks, breathes, grows with each level, changes mood,
  and comes in five colours.
- **Stats:** pauses per app today, plus real open counts if you grant usage access.
- **Home-screen widget:** your blob in its current mood and colour, your level, an XP bar and
  today's progress. It updates whenever something changes, gets sleepy at night (11 pm–6 am),
  happy after you walk away, and worried after 10+ pauses with no walk-aways. Tap it to open Blob.
  Add it from the card in the app, or long-press your home screen → Widgets → Blob.

Everything stays on the phone. Blob only sees the *name* of the app in front, never the screen.

## Install on your phone

1. On your Android phone, open this repo's **Releases** page and the **latest** release.
2. Tap **blob.apk** to download it. If asked, allow your browser to install unknown apps.
3. Open Blob and follow the setup card:
   - Turn on **Blob Watcher** in Accessibility settings.
   - On Android 13+, if the switch is greyed out: App info → ⋮ → **Allow restricted settings**, then try again.
   - Optionally allow **Usage access** for open counts.
4. Tap **Choose apps**, pick a few, and save. Then try opening one.

Some phones (Xiaomi, Oppo, Vivo, some Samsung models) stop background services to save battery.
If Blob stops appearing, set Blob's battery usage to **Unrestricted** in App info.

## How builds work

Every push to `main` runs GitHub Actions (`.github/workflows/build.yml`). It builds a debug APK
and publishes it to the `latest` release. Nothing needs installing on your computer.

To work on it locally instead, open the folder in Android Studio.

## Project layout

```
app/src/main/java/com/blobapp/blob/
  MainActivity.kt        Home screen, setup card, app picker, theme
  PauseScreen.kt         The pause screen UI (countdown, question, choices)
  PauseOverlay.kt        Draws the pause screen on top of the app that was opened
  BlobWatcherService.kt  Accessibility service that notices which app opened
  BlobView.kt            The blob character, drawn and animated in code
  BlobBitmap.kt          A still picture of the blob, for the widget
  BlobWidget.kt          The home-screen widget
  BlobMoods.kt           Mood rules shared by the app and the widget
  BlobStore.kt           XP, levels, passes, delayed rewards (on-device storage)
  PhoneAccess.kt         Permission checks, settings shortcuts, app list, usage stats
```
