# Blob video studio (Remotion, TypeScript, Tailwind)

Beat-synced app promos for Blob.

1. Drop files into `assets/`:
   - `assets/audio/`: the music (`.mp3`/`.wav`). It stays local and is never committed, because songs are usually copyrighted and this repo is public.
   - `assets/screens/`: screen recordings and UI screenshots.
2. Map the beats: `python3 scripts/beats.py assets/audio/track.mp3 --fps 30` writes `assets/beats/track.json` with:
   - BPM;
   - every beat's time and frame;
   - which beats start a bar;
   - the strongest drops.

   Needs Python 3 with `librosa`, `numpy` and `scipy`.
3. Use them in a composition: `staticFile("audio/track.mp3")` and `staticFile("screens/home.mp4")`. Remotion serves `assets/` as its public folder.
4. Preview with `npm run dev`. Render with `npx remotion render`.

To use a Chrome you already have instead of Remotion's download, set `REMOTION_BROWSER=/path/to/chrome`.

---

# Remotion video

<p align="center">
  <a href="https://github.com/remotion-dev/logo">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://github.com/remotion-dev/logo/raw/main/animated-logo-banner-dark.apng">
      <img alt="Animated Remotion Logo" src="https://github.com/remotion-dev/logo/raw/main/animated-logo-banner-light.gif">
    </picture>
  </a>
</p>

Welcome to your Remotion project!

## Commands

**Install Dependencies**

```console
npm i --loglevel=error
```

**Start Preview**

```console
npm run dev
```

**Render video**

```console
npx remotion render
```

**Upgrade Remotion**

```console
npx remotion upgrade
```

## Docs

Get started with Remotion by reading the [fundamentals page](https://www.remotion.dev/docs/the-fundamentals).

## Help

We provide help on our [Discord server](https://discord.gg/6VzzNDwUwV).

## Issues

Found an issue with Remotion? [File an issue here](https://github.com/remotion-dev/remotion/issues/new).

## License

Note that for some entities a company license is needed. [Read the terms here](https://github.com/remotion-dev/remotion/blob/main/LICENSE.md).
