# Putting Blob on Google Play

Everything the app itself needs is already in the code. These steps are the parts only
you can do, in your Google Play Console and on GitHub. Follow them in order.

## What is already done in the app

- **Targets Android 16 (API 36)**, which Google Play requires for new apps.
- **Version 1.0.0** (version code 7).
- **Portrait only**, on phones, tablets and foldables.
- **A signed app bundle (.aab)** is built by GitHub Actions on every push to `main`
  once the upload key is in the repository's secrets (step 2).
- **Privacy policy** page, linked from Settings > Privacy inside the app.
- **Accessibility disclosure:** Blob shows its own consent screen, explaining exactly
  what Blob Watcher sees and does, before it sends anyone to Android's Accessibility
  settings. "Not now" works, and the app works without it. The service is marked as
  not an accessibility tool, reads no screen content, and only listens for which app
  comes to the front.
- **No risky permissions:** no SMS, call log, contacts, background location,
  all-packages visibility, exact alarms or foreground services.
- **No ads, no accounts, no analytics, no in-app purchases yet.**

## 1. Developer account

1. Go to <https://play.google.com/console> and sign up as a **Personal** developer.
   It costs a one-time $25, and Google will verify your identity.
2. New personal accounts must run a **closed test with at least 12 testers for 14 days
   in a row** before they can publish to everyone. Line up 12 friends with Android phones
   now. Each needs a Google account.

## 2. Add the upload key to GitHub

You received a private file with four values. **Keep that file safe and never commit it
or share it.** On GitHub, open the repository > Settings > Secrets and variables >
Actions > New repository secret, and add each one:

| Secret name | Value |
| --- | --- |
| `BLOB_UPLOAD_KEYSTORE_B64` | the long block of text |
| `BLOB_UPLOAD_STORE_PASSWORD` | the password |
| `BLOB_UPLOAD_KEY_PASSWORD` | the same password |
| `BLOB_UPLOAD_KEY_ALIAS` | `blob-upload` |

After the next push to `main`, the "latest" release will also contain **blob.aab**,
the file you upload to Play.

If you ever lose this key, Play App Signing lets you ask Google for an upload key reset,
so it is not the end of the world, but it is a hassle.

## 3. Create the app

Play Console > Create app:

- App name: **Blob: Focus Pet & Screen Time**
- Default language: English (United Kingdom) or English (United States)
- App or game: **App**
- Free or paid: **Free**
- Accept the declarations.

## 4. App content (Policy > App content)

**Privacy policy:** `https://keerthivasan244.github.io/blob-app/privacy`

**App access:** All functionality is available without special access. (No login.)

**Ads:** No, my app does not contain ads.

**Content rating:** Start the questionnaire. Email: yours. Category: **All other app
types**. Answer **No** to every question about violence, sexuality, language, drugs,
gambling and user interaction. Blob's coins can't be bought or cashed out, so it has
no gambling and no purchases. This normally gives a rating of 3+ / Everyone.

**Target audience and content:** select **13–15, 16–17 and 18 and over**. Do **not**
select any age under 13. When asked whether the app could unintentionally appeal to
children, answer **No**. (Choosing under-13 ages puts the app under the stricter
Families policy.)

**News app:** No. **Health apps:** None of these (it is a productivity app).
**Financial features:** None. **Government app:** No.

### Data safety

- Does your app collect or share any of the required user data types? **Yes**
- Is all of the user data collected by your app encrypted in transit? **Yes**
- Do you provide a way for users to request that their data is deleted? **No**.
  Blob stores nothing on any server; the only thing sent is your rough location, and it
  is not stored.

Data types, select only:

- **Location > Approximate location**
  - Collected: **Yes**. Shared: **No** (Open-Meteo only works out the weather for Blob,
    which counts as a service provider, not sharing).
  - Processed ephemerally: **Yes**
  - Required or optional: **Optional** (users can choose)
  - Purpose: **App functionality**

Everything else (app activity, installed apps, tasks, stats) stays on the phone, and
Google counts data that never leaves the device as **not collected**, so leave the rest
unticked.

### Sensitive permissions and APIs

**Accessibility API.** Play will ask you to fill in a declaration. Use:

- Core feature: *Blob is a digital-wellbeing app. Its main feature is a pause screen
  shown before apps the user has chosen to limit.*
- Why the Accessibility API: *Blob Watcher listens only for window-change events to learn
  the package name of the app that comes to the front, so it can show Blob's pause screen
  over the apps the user chose. It does not read screen content
  (canRetrieveWindowContent is false), does not perform actions in other apps, and sends
  no data off the device. The user sees an in-app disclosure and must agree before being
  sent to Accessibility settings. The service sets isAccessibilityTool to false.*
- **Video:** Google asks for a short video link (YouTube, unlisted is fine). Record your
  phone screen showing: Today > the "Turn on Blob Watcher" button > the consent screen >
  "I agree, open settings" > turning Blob Watcher on > opening a limited app > Blob's pause
  screen appears. Keep it under a minute.

No other permission needs a form. Usage access, coarse location (only while the app is
open), notifications and vibration are all standard.

## 5. Store listing

Copy the text from `play-store/LISTING.md` and upload the icon and feature graphic from
this folder. Add a contact email; Google shows it publicly on the store page.

## 6. Upload and test

1. Testing > **Internal testing** > Create release > upload `blob.aab` from
   <https://github.com/keerthivasan244/blob-app/releases/tag/latest>. Opt in to
   **Play App Signing** when asked. Install it from Play on your own phone and check
   everything works.
2. Testing > **Closed testing** > create a track, add your 12+ testers' emails, upload
   the same bundle and roll it out. Send the testers the opt-in link. They must stay
   opted in for **14 days**.
3. After 14 days, Dashboard > **Apply for production**. Answer the questions about your
   test honestly (what testers said, what you fixed).
4. Production > Create release > roll out. Reviews usually take a few days; apps with
   an Accessibility service can take longer.

## 7. Screenshots

Play needs at least 2 phone screenshots (portrait, between 320 px and 3840 px). Good
ones to take: the house with Mochi, a focus session, the shop, the pause screen, and
the stats page. Press **Power + Volume down** on your phone to capture each.

## Every update after that

1. Raise `versionCode` (and usually `versionName`) in `app/build.gradle.kts`.
2. Push to `main`; download the new `blob.aab` from the latest release.
3. Upload it as a new release in Play Console.
