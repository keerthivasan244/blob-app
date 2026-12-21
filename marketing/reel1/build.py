#!/usr/bin/env python3
"""Assemble film.src.html from the starter engine + this film's parts, then inline fonts into film.html."""
import pathlib, subprocess, sys
# hook variants: only the first 1.9 s differ, so an A/B test compares the hooks alone
HI = lambda w: f'<span class="hi"><i id="hBar"></i><b>{w}</b></span>'
VARIANTS = {
  'pov-47th':   ('POV', ['you open Instagram', f'for the {HI("47th")} time', 'today.'], 'POV: the 47th time'),
  'guilt-trip': ('screen time hack', ['an app that', 'guilt-trips you', f'and it {HI("WORKS.")}'], 'An app that guilt-trips you'),
  'late-night': ('11:47 PM', ['me:', '“just one reel”', HI('my blob:')], 'Me at 11:47 PM vs my blob'),
}
ARGS = [a for a in sys.argv[1:] if not a.startswith('--')]
SLUG = ARGS[0] if ARGS else 'pov-47th'
BETA = '--beta' in sys.argv   # pre-launch end card: "Join the beta · Link in bio" instead of the Google Play search
# the icon keeps id="eMag": it nudges on the beat (scenes.js)
CTA = ('Join the beta<svg viewBox="0 0 24 24" id="eMag"><path d="M5 12h13M13 6l6 6-6 6"/></svg>' if BETA else
       '<svg viewBox="0 0 24 24" id="eMag"><circle cx="10.5" cy="10.5" r="6.5"/><path d="M15.5 15.5 21 21"/></svg>Search “Blob focus pet”')
FINE = 'Link in bio · Android<br>Free · no ads · no account' if BETA else 'on Google Play<br>Free · no ads · no account'
CHIP, LINES, NAME = VARIANTS[SLUG]
BIG = '' if SLUG == 'pov-47th' else ' big'   # shorter lines get bigger type
HOOK = '\n'.join([f'      <div class="pov" id="hPov">{CHIP}</div>'] + [f'      <div class="hl{BIG}" id="h{i + 1}">{l}</div>' for i, l in enumerate(LINES)])
here = pathlib.Path(__file__).parent
L = (here / 'starter.html').read_text(encoding='utf-8').split('\n')
part = lambda n: (here / 'parts' / n).read_text(encoding='utf-8').rstrip('\n')

def find(s, start=0):
    for i in range(start, len(L)):
        if s in L[i]:
            return i
    sys.exit('marker not found: ' + s)

# home-screen apps: 4 columns × 3 rows, plus a dock (generic apps; only Instagram's label is real)
G = {
 'clock': '<circle cx="50" cy="50" r="36"/><path d="M50 28v24l14 10"/>',
 'notes': '<path d="M24 30h52M24 50h52M24 70h34"/>',
 'maps': '<path d="M50 88s-28-26-28-46a28 28 0 0 1 56 0c0 20-28 46-28 46z"/><circle cx="50" cy="42" r="10"/>',
 'photos': '<circle cx="50" cy="50" r="14"/><circle cx="50" cy="50" r="34"/>',
 'music': '<path d="M40 72V26l34-8v46"/><circle cx="31" cy="72" r="9"/><circle cx="65" cy="64" r="9"/>',
 'mail': '<rect x="16" y="26" width="68" height="50" rx="8"/><path d="M18 30l32 24 32-24"/>',
 'camera': '<rect x="14" y="32" width="72" height="48" rx="12"/><circle cx="50" cy="56" r="13"/><path d="M38 32l6-10h12l6 10"/>',
 'cal': '<rect x="18" y="24" width="64" height="60" rx="10"/><path d="M18 42h64M36 16v14M64 16v14"/>',
 'weather': '<circle cx="38" cy="38" r="14"/><path d="M32 80h40a14 14 0 0 0 0-28 20 20 0 0 0-38 6 11 11 0 0 0-2 22z"/>',
 'reels': '<rect x="16" y="16" width="68" height="68" rx="20"/><path d="M42 36v28l22-14z"/>',
 'files': '<path d="M14 32a6 6 0 0 1 6-6h20l8 10h32a6 6 0 0 1 6 6v34a6 6 0 0 1-6 6H20a6 6 0 0 1-6-6z"/>',
 'gear': '<circle cx="50" cy="50" r="13"/><circle cx="50" cy="50" r="32" stroke-dasharray="11 9"/>',
 'phone': '<path d="M30 18l12 4 4 18-9 6a40 40 0 0 0 17 17l6-9 18 4 4 12c-2 8-10 12-18 10C42 76 24 58 20 36c-2-8 2-16 10-18z"/>',
 'chat': '<path d="M20 30a10 10 0 0 1 10-10h40a10 10 0 0 1 10 10v26a10 10 0 0 1-10 10H44l-16 14v-14h0a10 10 0 0 1-8-10z"/>',
 'web': '<circle cx="50" cy="50" r="34"/><path d="M16 50h68M50 16c-14 18-14 50 0 68M50 16c14 18 14 50 0 68"/>',
}
APPS = [('Clock', '#8F7FF0', 'clock'), ('Notes', '#F2A53C', 'notes'), ('Maps', '#4FA872', 'maps'), ('Photos', '#E8668F', 'photos'),
        ('Music', '#F0705A', 'music'), ('Mail', '#4C8FD6', 'mail'), ('Camera', '#6B6880', 'camera'), ('Calendar', '#D9577E', 'cal'),
        ('Weather', '#5FA6E8', 'weather'), ('Instagram', '#E8507A', 'reels'), ('Files', '#5B4BD6', 'files'), ('Settings', '#7E8296', 'gear')]
apps = []
for i, (name, col, gl) in enumerate(APPS):
    x, y = (i % 4) * 243, 200 + (i // 4) * 300
    idattr = ' id="igApp"' if name == 'Instagram' else ''
    apps.append(f'<div class="ap"{idattr} style="left:{x}px;top:{y}px"><i class="ic" style="background:{col}"><svg viewBox="0 0 100 100">{G[gl]}</svg></i><span class="lb">{name}</span></div>')
dock = []
for i, (col, gl) in enumerate([('#4FA872', 'phone'), ('#3FB27F', 'chat'), ('#4C8FD6', 'web'), ('#FF9466', None)]):
    x = 22 + i * 216
    inner = f'<svg viewBox="0 0 100 100">{G[gl]}</svg>' if gl else '<svg viewBox="0 0 100 100" style="stroke:none;fill:#fff"><path d="M50 18c18 0 28 13 29 29 1 12 9 19 8 30-1 10-14 13-37 13s-36-3-37-13c-1-11 7-18 8-30 1-16 11-29 29-29z"/><circle cx="40" cy="50" r="5" fill="#1F1B4D"/><circle cx="60" cy="50" r="5" fill="#1F1B4D"/></svg>'
    dock.append(f'<div class="ap" style="left:{x}px;top:31px"><i class="ic" style="background:{col}">{inner}</i></div>')
stage = part('stage.html').replace('{{APPS}}', '\n        '.join(apps)).replace('{{DOCK}}', ''.join(dock)).replace('{{HOOK}}', HOOK).replace('{{CTA}}', CTA).replace('{{FINE}}', FINE)

head = ['<!doctype html>', '''<!--
  Blob · Reel 1 · hook variant: ''' + SLUG + '''  (1080×1920, 12.9 s, 112 BPM)
  Watch     open in Chrome or Edge, click play. Space play/pause · ←/→ seek · M mute · F fullscreen · H hide controls
  Record    film.html?record → await window.videoReady → window.seek(t) per frame (silent, UI hidden)
  Source    built by build.py from parts/ + the social-ad starter engine; Mochi and the pause-screen copy come from the app
  Creative  --creativity:medium --typography:medium --animation:medium --motion:medium
-->'''] + L[find('-->') + 1:find('<title>')]
out = head + [f'<title>Blob — Reel 1 · {NAME}</title>', '<link rel="stylesheet" href="fonts.css">']
i0 = find('<style>'); out += L[find('<title>') + 1:i0 + 1]
out += [part('css.css')]
out += L[find('/* ---------- player UI'):find('/* ===================== this film')]
out += [part('film.css')]
out += L[find('</style>'):find('<svg width="0"')]
out += [stage]
ui = find('<div id="ui">')
tail = L[ui:find('const SW = 1080')]
tail = [s.replace('<em>Acme — 12s Reel</em>', f'<em>Blob · {NAME}</em>').replace('<small>0:11 ·', '<small>0:13 ·') for s in tail]
out += tail + [part('timeline.js')]
out += L[find('/* ===================== helpers'):find('/* ===================== scenes')]
out += [part('scenes.js')]
out += L[find('/* ===================== score'):find('/* ---- the score, written on')]
out += [part('score.js')]
out += L[find('KICKS.sort'):]
(here / 'film.src.html').write_text('\n'.join(out), encoding='utf-8')
subprocess.run([sys.executable, str(here / 'inline.py'), str(here / 'film.src.html'), str(here / 'film.html')], check=True)
