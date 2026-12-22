/* Meet Bob the Blob: every frame is a pure function of t. */
const cv = document.getElementById('c');
const ctx = cv.getContext('2d');
const VW = innerWidth, VH = innerHeight;
cv.width = VW; cv.height = VH;
const K = VW / W;                       // page → viewport

/* ---------- easing: the style's one precise curve, cubic-bezier(.7,0,.2,1) ---------- */
function bez(x1, y1, x2, y2) {
  const cx = 3 * x1, bx = 3 * (x2 - x1) - cx, ax = 1 - cx - bx;
  const cy = 3 * y1, by = 3 * (y2 - y1) - cy, ay = 1 - cy - by;
  const X = u => ((ax * u + bx) * u + cx) * u, Y = u => ((ay * u + by) * u + cy) * u;
  return x => {
    if (x <= 0) return 0; if (x >= 1) return 1;
    let lo = 0, hi = 1, u = x;
    for (let i = 0; i < 30; i++) { u = (lo + hi) / 2; if (X(u) < x) lo = u; else hi = u; }
    return Y(u);
  };
}
const E = bez(.7, 0, .2, 1);
const clamp = (v, a = 0, b = 1) => Math.max(a, Math.min(b, v));
const lerp = (a, b, u) => a + (b - a) * u;
const snap = (t, t0, d) => E(clamp((t - t0) / d));            // starts at t0
const land = (t, tl, d = 0.25) => snap(t, tl - d, d);           // lands on tl
const steps = (u, n) => Math.floor(clamp(u) * n + 1e-6) / n;

/* ---------- type ---------- */
function font(size, weight) { ctx.font = `${weight} ${size}px IS`; ctx.letterSpacing = `${(-0.02 * size).toFixed(2)}px`; }
let TXT = [];
/* clip-reveal a line: rises out of a clip rect below its baseline, leaves upward */
function line(str, x, y, size, weight, color, tIn, tOut, t, id) {
  const a = land(t, tIn), z = snap(t, tOut, 0.25);
  if (a <= 0 || z >= 1) return;
  font(size, weight);
  const w = ctx.measureText(str).width;
  ctx.save();
  ctx.beginPath(); ctx.rect(x - 20, y - size * 1.0, w + 60, size * 1.28); ctx.clip();
  ctx.fillStyle = color;
  ctx.fillText(str, x, y + (1 - a) * size * 1.2 - z * size * 1.25);
  ctx.restore();
  if (a >= 1 && z <= 0) TXT.push({ id: id || str, text: str, x0: x * K, y0: (y - size) * K, x1: (x + w) * K, y1: y * K });
}

/* ---------- Bob's motion: hops between stations; he alone squashes and overshoots ---------- */
let NUM = { size: 340, top: 1560, mid: 540, base: 1800 };
function hops() {
  return [
    { t: T.drop,     from: { x: 540, y: -260, s: 2.6 }, to: { x: 540, y: 1500, s: 2.6 }, kind: 'fall' },
    { t: T.hop1,     to: { x: 540, y: 1500, s: 2.6 }, h: 110 },
    { t: T.toFeed,   to: { x: 800, y: 1840, s: 1.45 }, h: 170 },
    { t: T.stopHop,  to: { x: 540, y: 1560, s: 2.05 }, h: 300 },
    { t: T.sitHop,   to: { x: NUM.mid, y: NUM.top, s: 1.6 }, h: 110 },
    { t: T.downHop,  to: { x: 540, y: 1520, s: 2.3 }, h: 190 },
    { t: T.jump,     to: { x: 540, y: 1520, s: 2.3 }, h: 280 },
    { t: T.hopOff,   to: { x: 540, y: -480, s: 2.3 }, kind: 'leave' },
  ];
}
function bobState(t) {
  const H = hops();
  let at = H[0].from, sx = 1, sy = 1, air = false;
  for (let i = 0; i < H.length; i++) {
    const hp = H[i], from = i ? H[i - 1].to : hp.from, [t0, t1] = hp.t;
    if (t < t0) {
      if (i === 0) return { ...hp.from, sx, sy, air: true, hidden: true };
      /* anticipation before take-off */
      const d = t0 - t;
      if (hp.kind !== 'fall' && d < 0.16) { const q = 1 - d / 0.16; sy = 1 - 0.16 * q; sx = 1 + 0.12 * q; }
      return { ...from, sx, sy, air };
    }
    if (t < t1) {
      const u = (t - t0) / (t1 - t0);
      if (hp.kind === 'fall') {
        const v = u * u;
        return { x: lerp(from.x, hp.to.x, v), y: lerp(from.y, hp.to.y, v), s: hp.to.s, sx: 0.9, sy: 1.14, air: true };
      }
      if (hp.kind === 'leave') {
        const v = u * u * (3 - 2 * u) * 0.3 + u * u * 0.7;
        return { x: lerp(from.x, hp.to.x, v), y: lerp(from.y, hp.to.y, v), s: from.s, sx: 0.88, sy: 1.18, air: true };
      }
      const y = lerp(from.y, hp.to.y, u) - hp.h * 4 * u * (1 - u);
      const st = Math.sin(Math.PI * u);
      return { x: lerp(from.x, hp.to.x, u), y, s: lerp(from.s, hp.to.s, u), sx: 1 - 0.08 * st, sy: 1 + 0.12 * st, air: true };
    }
    at = hp.to;
    /* landing squash with a damped wobble (the exception's bounce) */
    const d = t - t1;
    if (hp.kind !== 'leave' && d < 0.6) {
      const k = (hp.kind === 'fall' ? 0.3 : 0.2) * Math.exp(-d * 8) * Math.cos(d * 24);
      sy = 1 - k; sx = 1 + k * 0.8;
    } else { sx = 1; sy = 1; }
    if (hp.kind === 'leave') return { ...at, sx, sy, air: true, hidden: true };
  }
  return { ...at, sx, sy, air };
}

function bobFace(t) {
  /* expression changes hide inside blinks */
  const blinkAt = [T.blink1, b(16.6), b(24.6), b(26.2), b(35.8), b(41.5)];
  let blink = 1;
  for (const k of blinkAt) { const d = Math.abs(t - k); if (d < 0.09) blink = Math.min(blink, d / 0.09); }
  let face = 'calm', look = [0, 0], arms = 0;
  if (t >= b(8.7) && t < b(16.6)) {
    face = 'worried';
    const step = T.steps.reduce((m, s) => Math.max(m, clamp(1 - Math.abs(t - s) / 0.25)), 0);
    look = [-6, -8 + 4 * step];
  }
  if (t >= b(16.6) && t < b(24.6)) {
    face = 'stern'; look = [0, -2];
    arms = snap(t, T.stopHit - 0.2, 0.2) * (1 - snap(t, b(23), 0.4));
  }
  if (t >= b(24.6) && t < b(26.2)) face = 'sleepy';          // the sigh
  if (t >= T.sitHop[1] - 0.1 && t < b(35.8)) face = 'sleepy';  // napping on the timer
  if (t >= b(35.8)) face = 'happy';
  if (t >= T.jump[0] && t < T.jump[1]) arms = Math.sin(Math.PI * (t - T.jump[0]) / (T.jump[1] - T.jump[0]));
  return { face, look, blink, arms };
}

/* ---------- camera: one world→screen transform, moves only on beats ---------- */
function cam(t) {
  let s = 1, cx = 540, cy = 960;
  if (t < S.meet[1]) { s = 1 + 0.06 * E(t / S.meet[1]); cy = lerp(960, 1080, E(t / S.meet[1])); }
  const back = snap(t, S.meet[1] - 0.1, 0.5);
  if (t >= S.meet[1] - 0.1) { s = lerp(1.06, 1, back); cy = lerp(1080, 960, back); }
  if (t >= T.stopHit) {
    const p = snap(t, T.stopHit, 0.5) * (1 - snap(t, S.knife[0], 0.5));
    s = lerp(1, 1.14, p); cy = lerp(960, 1300, p);
  }
  if (t >= S.focus[0]) { const p = snap(t, S.focus[0] + 0.5, 3.5) * (1 - snap(t, S.end[0], 0.5)); s = lerp(1, 1.07, p); cy = lerp(960, 1300, p); }
  if (t >= S.end[0]) { const p = snap(t, S.end[0] + 0.5, 3.5) * (1 - snap(t, T.endOut, 0.6)); s = lerp(1, 1.04, p); cy = lerp(960, 1200, p); }
  let dx = 0, dy = 0;
  const sh = t - T.stopHit;
  if (sh >= 0 && sh < 0.125) { const f = Math.floor(sh * 24); dx = [10, -8, 5][f] || 0; dy = [-6, 5, -3][f] || 0; }
  return { s, cx, cy, dx, dy };
}

/* ---------- the feed: grey post cards on the grid ---------- */
const CARD_H = 560, CARD_GAP = 24, FEED_TOP = 600;
function feedOffset(t) {
  let off = 0;
  for (const s of T.steps) off += land(t, s, 0.22) * (CARD_H + CARD_GAP);
  /* the step that runs into Bob: it starts, then stops dead on the hit */
  const jam = b(17.5);
  if (t > jam) off += E(clamp((Math.min(t, T.stopHit) - jam) / 0.5)) * 0.62 * (CARD_H + CARD_GAP);
  return off;
}
function drawFeed(t) {
  if (t < T.feedIn[0] || t > S.knife[1] + 0.5) return;
  const wipe = snap(t, T.feedIn[0], 0.5);
  const top = lerp(H, FEED_TOP, wipe);
  ctx.save();
  ctx.beginPath(); ctx.rect(0, top, W, H - top); ctx.clip();
  const off = feedOffset(t);
  const knifeY = 1240;
  for (let i = 0; i < 14; i++) {
    const y = FEED_TOP + 24 + i * (CARD_H + CARD_GAP) - off;
    if (y > H || y + CARD_H < FEED_TOP - 40) continue;
    /* knife: collapse to the midline, nearest first */
    const mid = y + CARD_H / 2;
    const delay = Math.abs(mid - knifeY) / 900 * 0.35;
    const k = 1 - snap(t, T.collapse + delay, 0.3);
    if (k <= 0) continue;
    card(72, mid, k, i);
  }
  ctx.restore();
  /* the knife line */
  const kl = clamp((t - T.knife[0]) / (T.knife[1] - T.knife[0]));
  const kOut = clamp((t - (T.collapse + 0.55)) / 0.25);
  if (kl > 0 && kOut < 1) {
    ctx.fillStyle = C.ink;
    ctx.fillRect(lerp(0, W, kOut), knifeY - 2, W * kl - lerp(0, W, kOut), 4);
  }
}
function card(x, mid, k, i) {
  const h = CARD_H * k, y = mid - h / 2;
  ctx.save();
  ctx.beginPath(); ctx.rect(x, y, 936, h); ctx.clip();
  const y0 = mid - CARD_H / 2;
  ctx.fillStyle = C.card; ctx.fillRect(x, y0, 936, 430);
  /* a flat geometric "post" inside each card, different per card */
  ctx.fillStyle = C.cardDeep;
  const v = i % 3;
  if (v === 0) { ctx.beginPath(); ctx.arc(x + 300, y0 + 215, 120, 0, Math.PI * 2); ctx.fill(); }
  if (v === 1) ctx.fillRect(x + 520, y0 + 90, 260, 250);
  if (v === 2) { ctx.beginPath(); ctx.moveTo(x + 200, y0 + 340); ctx.lineTo(x + 470, y0 + 90); ctx.lineTo(x + 740, y0 + 340); ctx.fill(); }
  /* play mark: it's a reel */
  ctx.fillStyle = '#fff';
  ctx.beginPath(); ctx.moveTo(x + 852, y0 + 34); ctx.lineTo(x + 852, y0 + 70); ctx.lineTo(x + 884, y0 + 52); ctx.fill();
  ctx.fillStyle = C.cardDeep;
  ctx.beginPath(); ctx.arc(x + 24, y0 + 478, 24, 0, Math.PI * 2); ctx.fill();
  ctx.fillRect(x + 66, y0 + 462, 300, 14);
  ctx.fillRect(x + 66, y0 + 488, 180, 12);
  ctx.restore();
}

/* ---------- the giant numeral ---------- */
function numText(t) {
  if (t < T.ticks[0]) return '25:00';
  if (t < T.ticks[1]) return '24:59';
  if (t < T.ticks[2]) return '24:58';
  return '24:57';
}
function measureNum() {
  font(100, 700);
  const m = ctx.measureText('25:00');
  const size = Math.floor(100 * 936 / m.width);
  font(size, 700);
  const mm = ctx.measureText('25:00');
  NUM = { size, base: 1800, top: 1800 - mm.actualBoundingBoxAscent, mid: 72 + mm.width / 2, left: 72 - mm.actualBoundingBoxLeft };
}
function drawNumeral(t) {
  if (t < T.numIn[0] || t > T.numOut[1]) return;
  const climb = steps((t - T.numIn[0]) / (T.numIn[1] - T.numIn[0]), 4);
  const out = snap(t, T.numOut[0], T.numOut[1] - T.numOut[0]);
  const hgt = NUM.base - NUM.top;
  ctx.save();
  ctx.beginPath(); ctx.rect(0, NUM.top - 6, W, hgt + 40); ctx.clip();
  font(NUM.size, 700); ctx.fillStyle = C.ink;
  ctx.fillText(numText(t), NUM.left, NUM.base + (1 - climb) * (hgt + 40) - out * (hgt + 40));
  ctx.restore();
}

/* ---------- page furniture: grid and caption row ---------- */
function drawGrid() {
  ctx.fillStyle = C.grid;
  for (let i = 0; i < GRID.cols; i++) {
    ctx.fillRect(colX(i), 0, 1.5, H);
    ctx.fillRect(colX(i) + GRID.col - 1.5, 0, 1.5, H);
  }
}
function sceneNo(t) {
  const keys = Object.keys(S);
  for (let i = keys.length - 1; i >= 0; i--) if (t >= S[keys[i]][0]) return i;
  return 0;
}
function drawCaptionRow(t) {
  ctx.fillStyle = C.ink; ctx.fillRect(72, 132, 936, 2);
  font(26, 400); ctx.fillStyle = C.grey;
  ctx.fillText('Bob the Blob', 72, 172);
  const n = String(sceneNo(t) + 1).padStart(2, '0');
  font(26, 700); ctx.fillStyle = C.ink;
  const w = ctx.measureText(n + ' / 06').width;
  ctx.fillText(n + ' / 06', 1008 - w, 172);
  /* the reel counter during the feed */
  if (t >= T.feedIn[1] && t < S.knife[0]) {
    let n2 = 46; for (const s of T.steps) if (t >= s) n2++;
    font(26, 400); ctx.fillStyle = C.grey;
    const lbl = 'reel ' + n2;
    ctx.fillText(lbl, 540 - ctx.measureText(lbl).width / 2, 172);
  }
}

/* ---------- words, per scene (screen space, on the grid) ---------- */
function drawWords(t) {
  const L = 72;
  /* 01 meet */
  line('meet', L, 420, 170, 700, C.ink, T.words[0], T.meetOut, t);
  line('bob', L, 590, 170, 700, C.ink, T.words[1], T.meetOut + 0.05, t);
  line('the blob.', L, 760, 170, 700, C.signal, T.words[2], T.meetOut + 0.1, t);
  /* 02 feed */
  line('you, at 1 AM:', L, 300, 48, 400, C.grey, b(10), b(16.5), t);
  font(96, 700);
  const sw = ctx.measureText('scroll. ').width;
  ['scroll.', 'scroll.', 'scroll.'].forEach((w, i) => line(w, L + i * sw, 430, 96, 700, C.ink, b(11 + 2 * i), b(16.5) + i * 0.05, t, 'scroll' + i));
  /* 03 stop */
  line('bob:', L, 330, 52, 400, C.grey, b(18.5), T.stopOut, t);
  line('no.', L, 590, 260, 700, C.ink, b(19), T.stopOut + 0.05, t);
  /* 05 focus */
  line('25 minutes. no feed.', L, 300, 44, 400, C.grey, b(29), T.focusOut, t);
  line('focus', L, 470, 150, 700, C.ink, b(29.5), T.focusOut + 0.05, t);
  line('with bob.', L, 625, 150, 700, C.ink, b(30), T.focusOut + 0.1, t);
  /* 06 end */
  line('Blob:', L, 420, 170, 700, C.ink, T.title, T.endOut, t);
  line('Focus Pet', L, 590, 170, 700, C.ink, T.title + 0.5, T.endOut + 0.05, t);
  line('the pet that stops your scroll', L, 680, 44, 400, C.grey, T.title + 1.0, T.endOut + 0.1, t);
  const r = clamp((t - (T.title + 1.5)) / 0.4) * (1 - snap(t, T.endOut, 0.3));
  if (r > 0) { ctx.fillStyle = C.ink; ctx.fillRect(L, 1712, 936 * r, 2); }
  line('join the beta', L, 1790, 56, 700, C.ink, T.title + 1.75, T.endOut + 0.1, t);
  line('link in bio · Android · free', L, 1850, 36, 400, C.grey, T.title + 2.0, T.endOut + 0.15, t);
}

/* ---------- sparkles on the happy jump ---------- */
function drawSparkles(t, bs) {
  const t0 = T.jump[0] + 0.35, p = (t - t0) / 1.0;
  if (p <= 0 || p >= 1) return;
  const cy = bs.y - bs.s * 95;
  for (let i = 0; i < 8; i++) {
    const a = i / 8 * Math.PI * 2 + 0.3;
    const r = bs.s * (90 + 120 * E(p));
    const sz = (i % 2 ? 22 : 34) * Math.sin(Math.PI * p);
    sparkle(ctx, bs.x + Math.cos(a) * r, cy + Math.sin(a) * r * 0.9, sz, p * 1.5 + i, i % 3 === 2 ? C.ink : C.signal);
  }
}

/* ---------- frame ---------- */
function render(t) {
  TXT = [];
  ctx.setTransform(1, 0, 0, 1, 0, 0);
  ctx.fillStyle = C.page; ctx.fillRect(0, 0, VW, VH);
  ctx.setTransform(K, 0, 0, K, 0, 0);
  drawGrid();

  const c = cam(t);
  const toWorld = () => { ctx.translate(540 + c.dx, 960 + c.dy); ctx.scale(c.s, c.s); ctx.translate(-540, -c.cy); };
  /* the feed lives in a fixed window below the headline zone; the camera moves inside it */
  ctx.save();
  ctx.beginPath(); ctx.rect(0, FEED_TOP, W, H - FEED_TOP); ctx.clip();
  toWorld(); drawFeed(t);
  ctx.restore();
  ctx.save();
  toWorld();
  drawNumeral(t);
  const bs = bobState(t);
  if (!bs.hidden) {
    const f = bobFace(t);
    let sy = bs.sy, sx = bs.sx;
    if (!bs.air) { const br = 1 + 0.014 * Math.sin(t * Math.PI * 2 / (f.face === 'sleepy' ? 2.4 : 1.6)); sy *= br; sx /= Math.sqrt(br); }
    drawBob(ctx, bs.x, bs.y, bs.s, { sx, sy, ...f });
  }
  drawSparkles(t, bs);
  ctx.restore();

  drawCaptionRow(t);
  drawWords(t);
}

window.DUR = DUR;
window.render = render;
window.TEXTS = t => { render(t); return TXT; };
window.EV = [
  { t: T.drop[1], type: 'land_big' },
  { t: T.words[0], type: 'type' }, { t: T.words[1], type: 'type' }, { t: T.words[2], type: 'type' },
  { t: T.blink1, type: 'blink' },
  { t: T.hop1[0], type: 'hop' }, { t: T.hop1[1], type: 'land' },
  { t: T.toFeed[0], type: 'hop' }, { t: T.toFeed[1], type: 'land' },
  { t: T.feedIn[0], type: 'wipe' },
  ...T.steps.map(s => ({ t: s, type: 'step' })),
  { t: T.stopHop[0], type: 'hop' }, { t: T.stopHit, type: 'hit' },
  { t: T.knife[0], type: 'knife' }, { t: T.collapse, type: 'collapse' }, { t: T.sigh, type: 'sigh' },
  { t: T.numIn[1], type: 'numeral' }, { t: T.sitHop[1], type: 'land' },
  ...T.ticks.map(s => ({ t: s, type: 'tick' })),
  { t: T.downHop[1], type: 'land' }, { t: T.jump[0] + 0.35, type: 'sparkle' }, { t: T.jump[1], type: 'land' },
  { t: T.hopOff[0], type: 'hop_off' },
];

document.fonts.load('700 100px IS').then(() => document.fonts.load('400 100px IS')).then(() => {
  measureNum();
  render(0);
  window.READY = true;
});
