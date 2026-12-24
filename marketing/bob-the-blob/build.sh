#!/bin/sh
# Rebuild "Meet Bob the Blob": picture → events → score/foley/voice mix → MP4 at -14 LUFS → poster.
set -e
LIB=${LIB:-/root/lemo-opuscar}
export LIB
HERE=$(cd "$(dirname "$0")" && pwd)
[ -f "$LIB/core/render/video.mjs" ] || { echo "set LIB to the Lemo-Opuscar library folder"; exit 1; }
cd "$LIB"
[ -f "$HERE/voice/v1_meet.wav" ] || .venv/bin/python core/tts/tts.py "$HERE/voice/lines.json" "$HERE/voice"
node core/render/events.mjs "$HERE" --size 1080x1920
node core/render/video.mjs "$HERE" --size 1080x1920 --fps 24 --workers 3 --out "$HERE/out/video.mp4"
"$LIB/.venv/bin/python" "$HERE/mix.py"          # voice lines are picked up from voice/*.wav when present
cd "$HERE"
sh mux.sh out/video.mp4 out/mix.wav bob-the-blob.mp4
ffmpeg -y -hide_banner -loglevel error -ss 20.6 -i bob-the-blob.mp4 -frames:v 1 -q:v 2 poster.jpg
