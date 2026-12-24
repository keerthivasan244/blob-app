#!/bin/sh
# Rebuild the Bob drop reel. Usage: sh build.sh /path/to/the-song.mp3
# The song is not stored in this repo (it is copyrighted); bring your own copy.
set -e
LIB=${LIB:-/root/lemo-opuscar}
HERE=$(cd "$(dirname "$0")" && pwd)
SONG=$1
BT=0.4298525174044795          # 139.58 BPM, fitted to the final drop
S0=182.39728705947527          # 16 beats before the drop at 3:09.275
DUR=27.510561113886688         # 64 beats
mkdir -p "$HERE/out"
(cd "$LIB" && node core/render/video.mjs "$HERE" --size 1080x1920 --fps 30 --workers 3 --out "$HERE/out/video.mp4")
cd "$HERE"
ffmpeg -y -hide_banner -loglevel error -i out/video.mp4 -c copy -an bob-drop-v2_silent.mp4
if [ -n "$SONG" ]; then
  ffmpeg -y -hide_banner -loglevel error -ss $S0 -i "$SONG" -t $DUR -af "afade=t=in:d=0.02,afade=t=out:st=26.86:d=0.65" -ar 48000 -c:a pcm_s16le out/song_cut.wav
  sh mux.sh out/video.mp4 out/song_cut.wav bob-drop-v2_with-song.mp4
fi
ffmpeg -y -hide_banner -loglevel error -ss 9.0 -i bob-drop-v2_silent.mp4 -frames:v 1 -q:v 2 poster.jpg
