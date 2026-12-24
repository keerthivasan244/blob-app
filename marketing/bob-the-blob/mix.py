"""Score, foley and voice for "Meet Bob the Blob" → out/mix.wav (48 kHz stereo).

The picture's events (events.json, exported from the page) drive the foley; the music follows the same
120 BPM grid. Sampled mallets (VCSL, CC0); drums, bass and foley are synthesised here.
"""
import json, os, sys
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
LIB = os.environ.get('LIB', '/root/lemo-opuscar')
sys.path.insert(0, os.path.join(LIB, 'core', 'audio'))
import sfx
from sfx import SR, t_, env_exp, bp, lp, hp, noise, norm, add
import sampler as S

S.seed(7)
sfx._rng = np.random.default_rng(11)
ev = json.load(open(os.path.join(HERE, 'events.json')))
DUR = ev['dur'] if 'dur' in ev else ev['DUR']
EVENTS = ev['ev']
BEAT = 0.5
b = lambda n: n * BEAT
N = int(DUR * SR) + SR

def buf(): return np.zeros((N, 2), np.float32)

# ---------------------------------------------------------------- synth voices
def kick(v=1.0):
    d = .32; tt = t_(d); f = 48 + 90 * np.exp(-tt / .035)
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) * env_exp(d, .09)
    x += hp(noise(d), 3000) * env_exp(d, .002) * .25
    return norm(np.tanh(x * 1.6)) * v

def clap(v=1.0):
    d = .22; out = np.zeros(int(d * SR))
    for k, o in enumerate([0, .011, .022]):
        s = int(o * SR); n = bp(noise(d - o), 900, 3200) * env_exp(d - o, .006 if k < 2 else .05)
        out[s:s + len(n)] += n
    return norm(out) * v

def hat(v=1.0, d=.05):
    return norm(hp(noise(d), 7500) * env_exp(d, .012)) * v

def bassnote(f, d, v=1.0):
    tt = t_(d)
    x = np.sin(2 * np.pi * f * tt) + .35 * np.sin(2 * np.pi * 2 * f * tt) + .12 * np.sign(np.sin(2 * np.pi * f * tt))
    e = np.minimum(1, tt / .006) * np.exp(-tt / (d * .9))
    return lp(x * e, 900) * v

def glide(f0, f1, d, v=1.0):
    """Bob's voice: a sine that slides (he is the only thing that sings)"""
    tt = t_(d); f = f0 * (f1 / f0) ** (tt / d)
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) + .2 * np.sin(4 * np.pi * np.cumsum(f) / SR)
    return x * np.sin(np.pi * tt / d) ** 1.2 * v

def slap(v=1.0):
    d = .12; tt = t_(d)
    x = bp(noise(d), 700, 4200) * env_exp(d, .012) + np.sin(2 * np.pi * 110 * tt) * env_exp(d, .03) * .7
    return norm(x) * v

def sparkle(n=6, v=1.0, seed=0):
    r = np.random.default_rng(seed); d = .9; out = np.zeros(int(d * SR))
    for i in range(n):
        f = 2400 + 3200 * r.random(); s = int(i / n * .5 * SR); dd = .25; tt = t_(dd)
        x = np.sin(2 * np.pi * f * tt) * env_exp(dd, .06)
        out[s:s + len(x)] += x * (.5 + .5 * r.random())
    return norm(out) * v

def snick(v=1.0):
    d = .25; tt = t_(d)
    x = hp(noise(d), 3500) * env_exp(d, .02) + np.sin(2 * np.pi * 3100 * tt) * env_exp(d, .05) * .4
    return norm(x) * v

def spring(v=1.0):
    d = .45; tt = t_(d); f = 180 + 120 * np.sin(2 * np.pi * 9 * tt) * np.exp(-tt / .15)
    return norm(np.sin(2 * np.pi * np.cumsum(f) / SR) * env_exp(d, .12)) * v

# ---------------------------------------------------------------- music
# F major, 120 BPM. One chord per bar (2 s): F – Dm – Bb – C
PROG = [('F', ['F3', 'A3', 'C4']), ('D', ['D3', 'F3', 'A3']), ('Bb', ['Bb2', 'D3', 'F3']), ('C', ['C3', 'E3', 'G3'])]
ROOT = {'F': 87.31, 'D': 73.42, 'Bb': 58.27, 'C': 65.41}
ARP = {'F': ['F4', 'A4', 'C5', 'A4', 'F5', 'C5', 'A4', 'C5'], 'D': ['D4', 'F4', 'A4', 'F4', 'D5', 'A4', 'F4', 'A4'],
       'Bb': ['Bb3', 'D4', 'F4', 'D4', 'Bb4', 'F4', 'D4', 'F4'], 'C': ['C4', 'E4', 'G4', 'E4', 'C5', 'G4', 'E4', 'G4']}
def chord_at(t): return PROG[int(t // 2) % 4]

# Sections (seconds)
FEED0, FEED1 = b(17), b(25)
SILENT0, HIT = b(25), b(26)
STOP1 = b(31)
BAND_BACK = b(34)
FOCUS0, FOCUS1 = b(35), b(43)
END_RES = b(51.5)

def feed_prog(t):
    steps = [b(s) for s in range(18, 25)]
    return sum(1 for s in steps if t >= s) / len(steps)

def layer_on(t, layer):
    """which layers play at time t; the feed strips them one per card"""
    if t < 0: return False
    if SILENT0 <= t < BAND_BACK: return False
    p = feed_prog(t) if FEED0 <= t < SILENT0 else 0
    order = {'glock': 1 / 7, 'hat': 2 / 7, 'arp': 3 / 7, 'clap': 4 / 7, 'pad': 5 / 7, 'bass': 6 / 7, 'kick': 1.01}
    if p >= order[layer]: return False
    if t < b(8):           # meet: mallets only, kick from bar 2
        return layer in ('arp', 'pad') or (layer == 'kick' and t >= b(4))
    if FOCUS0 <= t < FOCUS1 and layer == 'clap': return False
    if t >= END_RES: return False
    return True

music = []          # sampler events
drums = buf(); bass = buf()
t = 0.0
step = BEAT / 2     # eighth notes
k = 0
while t < DUR:
    name, ch = chord_at(t)
    beat_i = int(round(t / BEAT))
    on_beat = abs(t / BEAT - round(t / BEAT)) < 1e-6
    if on_beat and layer_on(t, 'kick'): add(drums, hp(kick(.9), 45), t, .6)
    if on_beat and beat_i % 2 == 1 and layer_on(t, 'clap'): add(drums, clap(.55), t, 1.0, .1)
    if layer_on(t, 'hat'): add(drums, hat(.32 if not on_beat else .2), t, 1.0, -.55 if k % 2 else .45)
    if layer_on(t, 'bass'):
        f = ROOT[name] * (2 if k % 4 == 2 else 1)
        add(bass, hp(bassnote(f, step * .9, .55), 55), t, .7)
    if layer_on(t, 'arp'):
        music.append((t, 'marimba', ARP[name][k % 8], step, .62 + .1 * on_beat, .5 * (1 if k % 2 else -1), .6))
    if abs(t % 2) < 1e-6 and layer_on(t, 'pad'):
        for p_ in ch:
            music.append((t, 'vibraphone', S.name(S.midi(p_) + 12), 1.9, .45, 0, .35))
    if layer_on(t, 'glock') and t >= b(8) and k % 8 in (0, 3, 6):
        music.append((t, 'glockenspiel', ARP[name][(k + 4) % 8].replace('4', '6').replace('5', '7').replace('3', '6'), .4, .35, .6, .22))
    t = round(t + step, 6); k += 1

# the stop: one long low bass note under "bob: no."
add(bass, hp(bassnote(ROOT['F'], STOP1 - HIT, .9), 55), HIT, .8)

# props popping in: a rising F-major scale on the glockenspiel
SCALE = ['F5', 'G5', 'A5', 'Bb5', 'C6', 'D6', 'E6', 'F6', 'G6', 'A6', 'C7', 'F7', 'G7', 'A7']
pops = sorted(e['t'] for e in EVENTS if e['type'] == 'pop' and b(9) < e['t'] < b(17))
for i, tp in enumerate(pops): music.append((tp, 'glockenspiel', SCALE[min(i, len(SCALE) - 1)], .5, .6, .2 * ((i % 3) - 1), .45))
# the flood: a fast glissando up, then the band returns
for i in range(14): music.append((b(33) + i * .045, 'glockenspiel', S.name(S.midi('F5') + [0, 2, 4, 5, 7, 9, 11][i % 7] + 12 * (i // 7)), .3, .5 + i * .02, (i / 7) - 1, .4))
# the flood's accent: a bright chord on the downbeat of the colour wave
for p_ in ['F5', 'A5', 'C6']: music.append((b(33), 'vibraphone_hard', p_, 1.2, .9, 0, .7))
music.append((b(33), 'glockenspiel', 'F7', 1.0, .9, .3, .6))
# coins: three bright dings
for i, tc in enumerate([e['t'] for e in EVENTS if e['type'] == 'coin']): music.append((tc, 'glockenspiel', ['C7', 'E7', 'G7'][i % 3], .8, .75, .35, .6))
# decor pops after the coins
for i, tc in enumerate(sorted(e['t'] for e in EVENTS if e['type'] == 'pop' and e['t'] > b(39))): music.append((tc, 'glockenspiel', ['A6', 'C7', 'F7'][i % 3], .6, .6, -.2, .45))
# resolve: a final F chord as the house folds
for p_ in ['F4', 'A4', 'C5', 'F5']: music.append((END_RES, 'vibraphone', p_, 2.5, .6, 0, .5))
music.append((END_RES, 'glockenspiel', 'F6', 2.0, .55, 0, .4))

mus = S.render(music, dur=N / SR, master=False)
mus = S.room(mus, size=.4, mix=.24)
mus = mus[:N] + drums * .55 + bass * .55

# the feed drains the colour; the music loses its top end with it
p_env = np.array([feed_prog(x) if FEED0 <= x < SILENT0 else 0 for x in np.arange(N) / SR], np.float32)
dull = np.stack([lp(mus[:, 0], 700), lp(mus[:, 1], 700)], 1)
mus = mus * (1 - p_env[:, None] * .8) + dull * (p_env[:, None] * .8)
# hard silence before the hit (tails cut too)
mus[int(SILENT0 * SR) + int(.12 * SR):int(HIT * SR)] *= 0
fade = int(.12 * SR); mus[int(SILENT0 * SR):int(SILENT0 * SR) + fade] *= np.linspace(1, 0, fade)[:, None]

# ---------------------------------------------------------------- foley from the picture's events
fx = buf()
for e in EVENTS:
    t0, ty = e['t'], e['type']
    if ty == 'land_big': add(fx, sfx.thump(1.0, 62), t0, .9); add(fx, glide(900, 380, .28, .5), t0 - .02, 1.0)
    elif ty == 'confetti': add(fx, sparkle(10, .5, 1), t0 + .03, .55, .2)
    elif ty == 'type': add(fx, sfx.click(1.4, .25), t0, .5, -.3)
    elif ty == 'hop': add(fx, glide(320, 760, .26, .5), t0 - .05, 1.0)
    elif ty == 'land': add(fx, sfx.thump(.55, 85), t0, .7); add(fx, glide(620, 330, .16, .35), t0, 1.0)
    elif ty == 'wall': add(fx, sfx.clack(.8, .7), t0, .8)
    elif ty == 'pop': add(fx, sfx.pop(.4), t0 - .03, .45, .1)
    elif ty == 'slam': add(fx, slap(.9), t0, .85, .15 * np.sin(t0 * 7))
    elif ty == 'hit': add(fx, sfx.thump(1.0, 50), t0, 1.0); add(fx, slap(1.0), t0, .9); add(fx, glide(240, 180, .3, .4), t0, 1.0)
    elif ty == 'knife': add(fx, snick(.8), t0, .7, -.5)
    elif ty == 'collapse':
        for i in range(6): add(fx, sfx.whoosh(.16, .5), t0 + i * .06, .35, (i / 3) - 1)
    elif ty == 'flood': add(fx, sparkle(14, .6, 5), t0, .5); add(fx, sfx.whoosh(.6, .7), t0 - .1, .35)
    elif ty == 'coin': add(fx, sfx.click(2.2, .6), t0 + .02, .5, .35)
    elif ty == 'tick': add(fx, sfx.click(1.0, .4), t0, .35, .3)
    elif ty == 'spring': add(fx, spring(.7), t0 + .45, .55)
    elif ty == 'bounce': add(fx, sparkle(8, .45, int(t0 * 10)), t0 - .4, .5, .1)
    elif ty == 'hop_off': add(fx, glide(380, 1300, .4, .55), t0 - .05, 1.0)
    elif ty == 'fold':
        for i in range(3): add(fx, sfx.whoosh(.22, .6), t0 + i * .3, .45); add(fx, sfx.thump(.35, 90), t0 + i * .3 + .18, .45)
# the sigh as colour comes back
add(fx, glide(520, 300, .5, .35), b(32.6), 1.0)

# ---------------------------------------------------------------- voice (ElevenLabs), if present
VOICE = [('v1_meet', b(2)), ('v2_house', b(10.4)), ('v3_scroll', b(17.6)), ('v4_no', b(26.5)),
         ('v5a_focus', b(35.5)), ('v5b_earn', b(37)), ('v5c_decorate', b(38.5)), ('v6_end', b(44.2))]
vox = buf(); have_voice = False
for nm, at in VOICE:
    pth = os.path.join(HERE, 'voice', nm + '.wav')
    if not os.path.exists(pth): continue
    import soundfile as sf
    x, sr = sf.read(pth, always_2d=True)
    x = x.mean(1)
    if sr != SR:
        import soxr; x = soxr.resample(x, sr, SR)
    x = hp(x.astype(np.float32), 90)
    x = sfx.compress(x / (np.abs(x).max() + 1e-9), thr=.22, ratio=3.5)
    x = x / np.sqrt((x ** 2).mean() + 1e-12) * 10 ** (-17 / 20)       # every line at the same loudness
    add(vox, x.astype(np.float32), at, 1.0); have_voice = True

# ---------------------------------------------------------------- mix
fx = np.stack([hp(fx[:, 0], 70), hp(fx[:, 1], 70)], 1)
mix = mus * .8 + fx * .75
if have_voice:
    env = np.abs(vox[:, 0]); from scipy.ndimage import maximum_filter1d, uniform_filter1d
    env = uniform_filter1d(maximum_filter1d(env, int(.15 * SR)), int(.08 * SR))
    duck = 1 - .6 * np.clip(env / (env.max() + 1e-9) * 4, 0, 1)
    vr = S.room(vox, size=.25, mix=.08)[:len(vox)]
    mix = mix * duck[:, None] + vr * 1.0
mix = mix[:int(DUR * SR)]
# the silence before the hit: everything out, Bob's jump included
a0, a1 = int(b(25.4) * SR), int((HIT - .01) * SR); fd = int(.04 * SR)
mix[a0:a1] *= .0; mix[a0 - fd:a0] *= np.linspace(1, 0, fd)[:, None]
mix = np.stack([sfx.limit(mix[:, 0], .9), sfx.limit(mix[:, 1], .9)], 1)
mix = mix / max(1e-9, np.abs(mix).max()) * .89
os.makedirs(os.path.join(HERE, 'out'), exist_ok=True)
import soundfile as sf
sf.write(os.path.join(HERE, 'out', 'mix.wav'), mix.astype(np.float32), SR, subtype='PCM_24')
print('mix.wav', round(len(mix) / SR, 2), 's', 'voice' if have_voice else 'no voice')
