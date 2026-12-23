"""Beat map for a music track: tempo, beat and downbeat times, and the strongest drops.

    python3 scripts/beats.py assets/audio/track.mp3            # writes assets/beats/track.json
    python3 scripts/beats.py assets/audio/track.mp3 --fps 30   # frame numbers for that fps

Use the JSON in a composition: beats[i].frame is where cut i lands.
"""
import argparse, json, os
import numpy as np
import librosa

ap = argparse.ArgumentParser()
ap.add_argument("track")
ap.add_argument("--fps", type=int, default=30)
ap.add_argument("--out")
a = ap.parse_args()

y, sr = librosa.load(a.track, sr=22050, mono=True)
dur = len(y) / sr
onset = librosa.onset.onset_strength(y=y, sr=sr)
tempo, frames = librosa.beat.beat_track(onset_envelope=onset, sr=sr, units="frames")
beats = librosa.frames_to_time(frames, sr=sr)
tempo = float(np.atleast_1d(tempo)[0])
if len(beats) > 8:  # the tempo of this track as played: a straight line through the beat times
    tempo = 60 / np.polyfit(np.arange(len(beats)), beats, 1)[0]

# move the whole grid onto the kicks: librosa's grid can sit a little early or late
kick = librosa.onset.onset_strength(y=y, sr=sr, fmax=160, n_mels=32)
kt = librosa.times_like(kick, sr=sr)
if len(beats):
    offs = np.arange(-0.2, 0.2001, 0.005)
    score = [np.interp(beats + o, kt, kick).sum() for o in offs]
    beats = beats + offs[int(np.argmax(score))]
    frames = librosa.time_to_frames(beats, sr=sr)

# downbeats: the beat phase (0-3) whose beats carry the most low-end energy
S = np.abs(librosa.stft(y))
low = S[: int(S.shape[0] * 150 / (sr / 2))].sum(axis=0)
bf = np.clip(frames, 0, len(low) - 1)
phase = int(np.argmax([low[bf[i::4]].mean() if len(bf[i::4]) else 0 for i in range(4)]))

# drops: where the next second is much louder than the last one, at least 8 s apart
rms = librosa.feature.rms(y=y)[0]
w = max(1, int(1.0 * sr / 512))
c = np.concatenate([[0], np.cumsum(rms)])
idx = np.arange(w, len(rms) - w)
jump = np.zeros_like(rms)
jump[idx] = (c[idx + w] - c[idx]) / w - (c[idx] - c[idx - w]) / w
drops = []
for i in np.argsort(jump)[::-1]:
    t = float(librosa.frames_to_time(i, sr=sr))
    if all(abs(t - d) > 8 for d in drops):
        drops.append(t)
    if len(drops) == 3 or jump[i] <= 0:
        break
# snap each drop to the nearest beat
drops = sorted(float(beats[np.argmin(np.abs(beats - d))]) for d in drops) if len(beats) else []

# drops land on the first beat of a bar: when there is one, it sets the bar grid
if drops and len(beats):
    phase = int(np.argmin(np.abs(beats - drops[0]))) % 4

out = {
    "track": os.path.basename(a.track), "duration": round(dur, 3), "bpm": round(tempo, 2),
    "fps": a.fps, "beatSeconds": round(60 / tempo, 5) if tempo else None,
    "beats": [{"i": i, "t": round(float(t), 3), "frame": int(round(t * a.fps)), "downbeat": i % 4 == phase}
              for i, t in enumerate(beats)],
    "drops": [{"t": round(d, 3), "frame": int(round(d * a.fps))} for d in drops],
}
dst = a.out or os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(a.track))), "beats",
                            os.path.splitext(os.path.basename(a.track))[0] + ".json")
os.makedirs(os.path.dirname(dst), exist_ok=True)
json.dump(out, open(dst, "w"), indent=1)
print(f"{out['track']}: {out['duration']}s, {out['bpm']} BPM, {len(beats)} beats, drops at "
      + ", ".join(f"{d['t']}s" for d in out["drops"]) + f"\n-> {dst}")
