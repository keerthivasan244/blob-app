/* Meet Bob the Blob: every frame is a pure function of t. */
const cv = document.getElementById('c');
const ctx = cv.getContext('2d');
const VW = innerWidth, VH = innerHeight;
cv.width = VW; cv.height = VH;
const K = VW / W;                       // page → viewport

/* ---------- easing: the precise snap cubic-bezier(.7,0,.2,1), and a pop for props ---------- */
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
/* pop: lands on t0 with a small overshoot (the house is alive; type and grid stay exact) */
function pop(t, t0, d = 0.32) {
  const u = clamp((t - (t0 - d * 0.55)) / d);
  if (u <= 0) return 0; if (u >= 1) return 1;
  const c = 1.9, v = u - 1;
  return 1 + (c + 1) * v * v * v + c * v * v;
}
const hash = n => { const x = Math.sin(n * 127.1 + 311.7) * 43758.5453; return x - Math.floor(x); };

/* ---------- colour: the feed drains it, Bob brings it back ---------- */
const RGB = {};
function rgb(hex) { return RGB[hex] || (RGB[hex] = [1, 3, 5].map(i => parseInt(hex.slice(i, i + 2), 16))); }
function mix(hex, d) {
  if (d <= 0) return hex;
  const [r, g, b2] = rgb(hex);
  const y = 0.3 * r + 0.59 * g + 0.11 * b2;
  const gy = lerp(y, 228, 0.35);                         // a light, slightly cool grey
  const m = (v, k) => Math.round(lerp(v, gy + k, d));
  return `rgb(${m(r, -2)},${m(g, -2)},${m(b2, 3)})`;
}
const STUDY = { x: 650, y: 1636 };
function feedProgress(t) { let p = 0; for (const s of T.feedSteps) p += land(t, s, 0.22); return p / T.feedSteps.length; }
const RANK = { windowU: .05, bed: .2, plant: .3, windowG: .15, lamp: .35, piggy: .45, calendar: .5, locker: .55, desk: .6, clock: .65, fridge: .7, stairs: .75, wallsU: .8, wallsG: .85, shell: .9, roof: .95, decor: .4 };
let DRAIN = {};
function drainOf(id, t, x, y) {
  const d = clamp(feedProgress(t) * 1.6 - (RANK[id] ?? .5) * 0.6);
  const dist = Math.hypot(x - STUDY.x, y - STUDY.y);
  const f = snap(t, T.flood + dist / 1100 * 0.9, 0.3);
  return d * (1 - f);
}

/* ---------- type ---------- */
function font(size, weight) { ctx.font = `${weight} ${size}px IS`; ctx.letterSpacing = `${(-0.02 * size).toFixed(2)}px`; }
let TXT = [];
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

/* ---------- Bob's motion: hops between stations; he squashes, stretches and wobbles ---------- */
const BED = { x: 715, y: 1050 };
function hops() {
  return [
    { t: T.drop,      from: { x: 540, y: -260, s: 2.6 }, to: { x: 540, y: 1500, s: 2.6 }, kind: 'fall' },
    { t: T.intoHouse, to: { x: STUDY.x, y: STUDY.y, s: 1.15 }, h: 260 },
    { t: T.stopHop,   to: { x: 540, y: 1712, s: 2.2 }, h: 260 },
    { t: T.backHop,   to: { x: STUDY.x, y: STUDY.y, s: 1.15 }, h: 220 },
    { t: T.toBed,     to: { x: BED.x, y: BED.y, s: 1.15 }, h: 260 },
    { t: T.bounces[0], to: { x: BED.x, y: BED.y, s: 1.15 }, h: 150 },
    { t: T.bounces[1], to: { x: BED.x, y: BED.y, s: 1.15 }, h: 150 },
    { t: T.bounces[2], to: { x: BED.x, y: BED.y, s: 1.15 }, h: 170 },
    { t: T.hopOff,    to: { x: BED.x, y: -480, s: 1.15 }, kind: 'leave' },
  ];
}
function bobState(t) {
  const HP = hops();
  let at = HP[0].from, sx = 1, sy = 1;
  for (let i = 0; i < HP.length; i++) {
    const hp = HP[i], from = i ? HP[i - 1].to : hp.from, [t0, t1] = hp.t;
    if (t < t0) {
      if (i === 0) return { ...hp.from, sx, sy, air: true, hidden: true };
      const d = t0 - t;
      if (d < 0.16) { const q = 1 - d / 0.16; sy = 1 - 0.16 * q; sx = 1 + 0.12 * q; }
      return { ...from, sx, sy, air: false };
    }
    if (t < t1) {
      const u = (t - t0) / (t1 - t0);
      if (hp.kind === 'fall') {
        const v = u * u;
        return { x: lerp(from.x, hp.to.x, v), y: lerp(from.y, hp.to.y, v), s: hp.to.s, sx: 0.9, sy: 1.14, air: true };
      }
      if (hp.kind === 'leave') {
        const v = u * u;
        return { x: lerp(from.x, hp.to.x, v), y: lerp(from.y, hp.to.y, v), s: from.s, sx: 0.88, sy: 1.18, air: true };
      }
      const y = lerp(from.y, hp.to.y, u) - hp.h * 4 * u * (1 - u);
      const st = Math.sin(Math.PI * u);
      return { x: lerp(from.x, hp.to.x, u), y, s: lerp(from.s, hp.to.s, u), sx: 1 - 0.08 * st, sy: 1 + 0.12 * st, air: true };
    }
    at = hp.to;
    const d = t - t1;
    if (hp.kind !== 'leave' && d < 0.6) {
      const k = (hp.kind === 'fall' ? 0.3 : 0.2) * Math.exp(-d * 8) * Math.cos(d * 24);
      sy = 1 - k; sx = 1 + k * 0.8;
    } else { sx = 1; sy = 1; }
    if (hp.kind === 'leave') return { ...at, sx, sy, air: true, hidden: true };
  }
  return { ...at, sx, sy, air: false };
}

function bobFace(t) {
  /* expressions change inside blinks */
  const blinkAt = [T.blink1, b(16.8), b(24.7), b(32.4), b(35.2), b(42.8)];
  let blink = 1;
  for (const k of blinkAt) { const d = Math.abs(t - k); if (d < 0.09) blink = Math.min(blink, d / 0.09); }
  let face = 'calm', look = [0, 0], arms = 0;
  if (t >= b(9) && t < b(16.8)) { const k = Math.floor((t - b(11)) / BEAT); look = [k % 2 ? 5 : -5, -3]; }
  if (t >= b(16.8) && t < b(24.7)) {
    face = 'worried';
    const step = T.feedSteps.reduce((m, s) => Math.max(m, clamp(1 - Math.abs(t - s) / 0.25)), 0);
    look = [-4, -8 + 4 * step];
  }
  if (t >= b(24.7) && t < b(32.4)) { face = 'stern'; arms = snap(t, T.stopHit - 0.2, 0.2) * (1 - snap(t, b(31), 0.4)); }
  if (t >= b(32.4) && t < b(35.2)) face = 'happy';
  if (t >= b(35.2) && t < b(42.8)) face = 'sleepy';
  if (t >= b(42.8)) face = 'happy';
  for (const [a, z] of T.bounces) if (t >= a && t < z) arms = Math.sin(Math.PI * (t - a) / (z - a));
  return { face, look, blink, arms };
}

/* ---------- camera: one world→screen transform ---------- */
function cam(t) {
  let s = 1, cy = 960;
  const ease2 = (p, s1, c1) => { s = lerp(s, s1, p); cy = lerp(cy, c1, p); };
  if (t < S.house[0] + 0.5) { const p = E(clamp(t / S.meet[1])) * (1 - snap(t, S.meet[1], 0.5)); ease2(p, 1.06, 1080); }
  if (t >= S.house[0]) ease2(snap(t, b(9), b(16) - b(9)) * (1 - snap(t, S.house[1], 0.5)), 1.03, 960);
  if (t >= T.stopHit) ease2(snap(t, T.stopHit, 0.5) * (1 - snap(t, S.flood[0], 0.5)), 1.18, 1460);
  if (t >= S.focus[0] - 0.3) ease2(snap(t, S.focus[0] - 0.3, 0.6) * (1 - snap(t, S.end[0], 0.5)), 1.12 + 0.03 * clamp((t - S.focus[0]) / 4), 1330);
  let dx = 0, dy = 0;
  const sh = t - T.stopHit;
  if (sh >= 0 && sh < 0.125) { const f = Math.floor(sh * 24); dx = [12, -9, 5][f] || 0; dy = [-7, 6, -3][f] || 0; }
  return { s, cy, dx, dy };
}

/* ---------- the house ---------- */
function R(x0, y0, x1, y1, c) { ctx.fillStyle = c; ctx.fillRect(x0, y0, x1 - x0, y1 - y0); }
function RR(x0, y0, x1, y1, r, c) { ctx.fillStyle = c; ctx.beginPath(); ctx.roundRect(x0, y0, x1 - x0, y1 - y0, r); ctx.fill(); }
function O(x, y, rx, ry, c, rot = 0) { ctx.fillStyle = c; ctx.beginPath(); ctx.ellipse(x, y, rx, ry, rot, 0, Math.PI * 2); ctx.fill(); }
function P(pts, c) { ctx.fillStyle = c; ctx.beginPath(); pts.forEach(([x, y], i) => i ? ctx.lineTo(x, y) : ctx.moveTo(x, y)); ctx.closePath(); ctx.fill(); }
function Ln(pts, w, c) { ctx.strokeStyle = c; ctx.lineWidth = w; ctx.lineCap = 'round'; ctx.lineJoin = 'round'; ctx.beginPath(); pts.forEach(([x, y], i) => i ? ctx.lineTo(x, y) : ctx.moveTo(x, y)); ctx.stroke(); }

/* draws one prop: popped in around its anchor, drained by the feed */
function prop(id, t, ax, ay, fn, t0 = POPS[id]) {
  const k = pop(t, t0);
  if (k <= 0) return;
  const d = drainOf(id, t, ax, ay);
  const c = hex => mix(hex, d);
  ctx.save(); ctx.translate(ax, ay); ctx.scale(k, k); ctx.translate(-ax, -ay);
  fn(c);
  ctx.restore();
}
function dots(x0, y0, x1, y1, step, r, c) {
  ctx.fillStyle = c;
  for (let y = y0 + step / 2, j = 0; y < y1; y += step, j++)
    for (let x = x0 + step / 2 + (j % 2) * step / 2; x < x1; x += step) { ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2); ctx.fill(); }
}

function drawHouse(t) {
  const { x0, x1, roof, up, mid, base } = HOUSE;
  if (t < T.wallsG - 0.35) return;
  const fU = snap(t, T.fold, 0.3), fG = snap(t, T.fold + 0.3, 0.3), fP = snap(t, T.fold + 0.6, 0.3);
  const gY = y => base - (base - y) * (1 - fG);

  /* plinth: the line the house stands on */
  const pw = (x1 - x0 + 48) * (1 - fP);
  const pg = snap(t, T.wallsG - 0.35, 0.35);
  if (pw > 0) R(540 - pw / 2 * pg, base, 540 + pw / 2 * pg, base + 22, mix(C.plum, drainOf('shell', t, 540, base)));

  /* ---- ground floor (study) ---- */
  if (fG < 1) {
    ctx.save();
    ctx.translate(0, base); ctx.scale(1, 1 - fG); ctx.translate(0, -base);
    const k = land(t, T.wallsG, 0.35);
    ctx.save(); ctx.beginPath(); ctx.rect(x0 - 40, base - k * (base - mid + 8), x1 - x0 + 80, k * (base - mid + 8)); ctx.clip();
    const dW = drainOf('wallsG', t, 540, 1400), dS = drainOf('shell', t, 540, 1400);
    R(x0, mid - 8, x1, base, mix(C.plum, dS));
    R(x0 + 14, mid + 8, x1 - 14, base, mix(C.lilac, dW));
    dots(x0 + 14, mid + 8, x1 - 14, base - 36, 56, 4, mix('#D6CCFF', dW));
    R(x0 + 14, base - 36, x1 - 14, base, mix(C.wood, dW));
    for (let x = x0 + 60; x < x1; x += 120) R(x, base - 36, x + 3, base, mix(C.woodDeep, dW));
    ctx.restore();

    /* stairs up to the bedroom */
    prop('stairs', t, 230, base - 36, c => {
      const n = 6, sx0 = x0 + 14, sw = 250, top = mid + 8, h = (base - 36 - top) / n;
      const pts = [[sx0, base - 36]];
      for (let i = 0; i < n; i++) { const x = sx0 + sw - i * (sw / n); pts.push([x, base - 36 - i * h], [x, base - 36 - (i + 1) * h]); }
      pts.push([sx0, top]);
      P(pts, c(C.wood));
      for (let i = 0; i < n; i++) { const x = sx0 + sw - i * (sw / n); R(x - sw / n, base - 36 - (i + 1) * h, x, base - 36 - (i + 1) * h + 10, c(C.woodDeep)); }
      Ln([[sx0 + sw + 10, base - 150], [sx0 + 30, top + 40]], 9, c(C.woodDeep));
      for (let i = 0; i < 5; i++) { const u = i / 4, x = lerp(sx0 + sw + 10, sx0 + 30, u), y = lerp(base - 150, top + 40, u); Ln([[x, y], [x, y + 110]], 5, c(C.woodDeep)); }
    }, T.stairs);
    prop('windowG', t, 580, 1360, c => {
      R(452, 1196, 474, 1372, c(C.pink)); R(686, 1196, 708, 1372, c(C.pink));
      R(470, 1200, 690, 1360, c(C.white));
      ctx.save(); ctx.beginPath(); ctx.rect(482, 1212, 196, 136); ctx.clip();
      R(482, 1212, 678, 1348, c(C.sky)); O(640, 1250, 22, 22, c(C.sun));
      O(530, 1262, 34, 14, c(C.white)); O(556, 1252, 24, 14, c(C.white)); O(560, 1360, 130, 50, c(C.green));
      ctx.restore();
      R(578, 1212, 582, 1348, c(C.white)); R(482, 1278, 678, 1282, c(C.white));
      R(446, 1188, 714, 1196, c(C.woodDeep));
    });
    prop('clock', t, 770, 1250, c => {
      O(770, 1250, 40, 40, c(C.ink)); O(770, 1250, 33, 33, c(C.white));
      const a = (t * 0.8) % (Math.PI * 2);
      Ln([[770, 1250], [770 + Math.sin(a) * 24, 1250 - Math.cos(a) * 24]], 5, c(C.ink));
      Ln([[770, 1250], [782, 1238]], 6, c(C.ink));
      O(770, 1250, 5, 5, c(C.bob));
    });
    prop('fridge', t, 890, base - 36, c => {
      RR(832, 1250, 950, base - 36, 14, c(C.mint));
      R(832, 1384, 950, 1390, c('#59C79E'));
      RR(846, 1300, 856, 1360, 4, c(C.white)); RR(846, 1404, 856, 1480, 4, c(C.white));
      O(910, 1300, 12, 12, c(C.pink)); O(926, 1330, 10, 10, c(C.sun));
    });
    O(STUDY.x, base - 10, 170, 22, mix('#CFC3FF', drainOf('desk', t, STUDY.x, base)));
    prop('desk', t, 640, base - 36, c => {
      R(470, 1452, 812, 1476, c(C.woodDeep)); R(470, 1446, 812, 1456, c(C.wood));
      R(486, 1476, 502, base - 36, c(C.woodDeep)); R(780, 1476, 796, base - 36, c(C.woodDeep));
      R(690, 1476, 780, 1530, c(C.wood)); R(722, 1498, 748, 1504, c(C.woodDeep));
    });
    prop('lamp', t, 520, 1446, c => {
      O(520, 1442, 26, 7, c(C.ink));
      Ln([[520, 1440], [540, 1380], [574, 1392]], 7, c(C.ink));
      P([[556, 1370], [606, 1386], [590, 1420]], c(C.sun));
      if (t > POPS.lamp + 0.3) P([[590, 1420], [640, 1446], [520, 1446]], c('rgba(255,210,74,0.30)'));
    });
    prop('piggy', t, 750, 1446, c => {
      O(750, 1416, 44, 31, c(C.pink));
      O(790, 1414, 12, 14, c('#FF6F9F'));
      P([[724, 1392], [734, 1374], [744, 1392]], c('#FF6F9F'));
      R(728, 1440, 738, 1448, c('#FF6F9F')); R(762, 1440, 772, 1448, c('#FF6F9F'));
      O(770, 1406, 4, 4, c(C.ink));
      R(740, 1386, 760, 1390, c(C.ink));
    });
    ctx.restore();
  }

  /* ---- first floor (bedroom) and roof, standing on the ground floor ---- */
  if (fU < 1) {
    ctx.save();
    ctx.translate(0, gY(mid) - mid);
    ctx.translate(0, mid); ctx.scale(1, 1 - fU); ctx.translate(0, -mid);
    const k = land(t, T.wallsU, 0.35);
    ctx.save(); ctx.beginPath(); ctx.rect(x0 - 40, mid - k * (mid - up), x1 - x0 + 80, k * (mid - up)); ctx.clip();
    const dW = drainOf('wallsU', t, 540, 900), dS = drainOf('shell', t, 540, 900);
    R(x0, up, x1, mid + 8, mix(C.plum, dS));
    R(x0 + 14, up + 14, x1 - 14, mid - 8, mix(C.pinkWall, dW));
    dots(x0 + 14, up + 14, x1 - 14, mid - 44, 56, 4, mix('#FFC9DC', dW));
    R(x0 + 14, mid - 44, x1 - 14, mid - 8, mix(C.wood, dW));
    for (let x = x0 + 60; x < x1; x += 120) R(x, mid - 44, x + 3, mid - 8, mix(C.woodDeep, dW));
    /* the stairwell: the stairs come up through the floor */
    R(x0 + 14, mid - 8, x0 + 140, mid + 8, mix(C.wood, dW));
    ctx.restore();

    /* roof */
    const kr = pop(t, T.roof);
    if (kr > 0) {
      const d = drainOf('roof', t, 540, roof);
      ctx.save(); ctx.translate(540, up); ctx.scale(kr, kr); ctx.translate(-540, -up);
      P([[x0 - 34, up + 2], [540, roof], [x1 + 34, up + 2]], mix(C.plum, d));
      O(540, up - 52, 30, 30, mix(C.white, d)); O(540, up - 52, 18, 18, mix(C.sun, d));
      ctx.restore();
    }

    prop('locker', t, 210, mid - 44, c => {
      RR(150, 800, 272, mid - 44, 8, c(C.blue));
      for (let i = 0; i < 4; i++) R(170, 830 + i * 16, 252, 836 + i * 16, c(C.blueDeep));
      R(172, 900, 250, 904, c(C.blueDeep));
      RR(240, 960, 258, 980, 4, c(C.sun));
    });
    prop('calendar', t, 356, 800, c => {
      R(300, 744, 412, 852, c(C.white)); R(300, 744, 412, 772, c(C.pink));
      for (let i = 0; i < 9; i++) O(320 + (i % 3) * 36, 792 + Math.floor(i / 3) * 22, 7, 7, c(i < 5 ? C.pink : C.lilac));
    });
    prop('plant', t, 340, mid - 44, c => {
      O(318, 1040, 16, 34, c(C.green), -0.5); O(362, 1036, 16, 36, c(C.green), 0.5); O(340, 1022, 15, 40, c('#2FAE72'));
      P([[312, 1066], [368, 1066], [360, mid - 44], [320, mid - 44]], c(C.coral));
    });
    prop('windowU', t, 680, 890, c => {
      R(548, 698, 578, 898, c(C.mint)); R(782, 698, 812, 898, c(C.mint));
      R(570, 704, 790, 884, c(C.white));
      ctx.save(); ctx.beginPath(); ctx.rect(582, 716, 196, 156); ctx.clip();
      R(582, 716, 778, 872, c(C.sky)); O(742, 754, 24, 24, c(C.sun));
      O(620, 770, 30, 13, c(C.white)); O(644, 762, 22, 13, c(C.white)); O(700, 890, 140, 56, c(C.green));
      ctx.restore();
      R(678, 716, 682, 872, c(C.white)); R(582, 792, 778, 796, c(C.white));
      R(540, 690, 820, 698, c(C.woodDeep));
    });
    prop('bed', t, 715, mid - 44, c => {
      RR(552, 930, 878, 1070, [80, 80, 0, 0], c(C.woodDeep));
      RR(572, 950, 858, 1070, [66, 66, 0, 0], c('#D9C8FF'));
      R(536, 1034, 894, 1064, c(C.white));
      O(632, 1030, 48, 20, c(C.white)); O(798, 1030, 48, 20, c(C.white));
      RR(532, 1054, 898, 1104, 10, c(C.pink));
      for (let x = 560; x < 890; x += 44) O(x, 1080, 6, 6, c('#FFC2D6'));
      R(544, 1104, 560, mid - 44, c(C.woodDeep)); R(870, 1104, 886, mid - 44, c(C.woodDeep));
    });
    ctx.restore();
  }
  drawDecor(t, gY);
}

/* things the focus coins buy: string lights, a star poster, a flower */
function drawDecor(t, gY) {
  if (t >= T.fold) return;
  /* string lights across the bedroom ceiling */
  const k0 = pop(t, T.decor[0]);
  if (k0 > 0) {
    const y0 = HOUSE.up + 40;
    const pts = []; for (let i = 0; i <= 20; i++) { const u = i / 20; pts.push([lerp(130, 950, u), y0 + Math.sin(Math.PI * u * 2) * 22 * 0.5 + 18 * Math.sin(Math.PI * u)]); }
    ctx.save(); ctx.beginPath(); ctx.rect(0, 0, lerp(130, 960, k0), H); ctx.clip();
    Ln(pts, 3, C.ink);
    for (let i = 1; i < 20; i += 2) {
      const [x, y] = pts[i], on = 0.6 + 0.4 * Math.sin(t * 6 + i);
      O(x, y + 12, 9, 12, CONFETTI[i % CONFETTI.length]);
      if (on > 0.85) O(x, y + 12, 4, 5, C.white);
    }
    ctx.restore();
  }
  prop('decor', t, 205, 1290, c => {
    RR(160, 1196, 250, 1290, 6, c(C.pink)); RR(170, 1206, 240, 1280, 4, c(C.white));
    star(205, 1243, 28, c(C.sun));
  }, T.decor[1]);
  prop('decor', t, 614, 1446, c => {
    RR(600, 1406, 628, 1446, 6, c(C.blue));
    Ln([[614, 1406], [614, 1370]], 4, c(C.green));
    for (let i = 0; i < 5; i++) { const a = i / 5 * Math.PI * 2; O(614 + Math.cos(a) * 11, 1362 + Math.sin(a) * 11, 8, 8, c(C.pink)); }
    O(614, 1362, 7, 7, c(C.sun));
  }, T.decor[2]);
}
function star(x, y, r, c) {
  const pts = []; for (let i = 0; i < 10; i++) { const a = -Math.PI / 2 + i * Math.PI / 5, rr = i % 2 ? r * 0.45 : r; pts.push([x + Math.cos(a) * rr, y + Math.sin(a) * rr]); }
  P(pts, c);
}

/* coins dropping into the piggy bank while Bob focuses */
function drawCoins(t) {
  for (const tc of T.coins) {
    const u = (t - (tc - 0.4)) / 0.55;
    if (u <= 0 || u >= 1) continue;
    const y = lerp(1250, 1392, Math.min(1, (u / 0.75) ** 2));
    const s = u < 0.75 ? 1 : 1 - (u - 0.75) / 0.25;
    const w = Math.abs(Math.cos(t * 14)) * 22 * s + 4;
    O(750, y, w, 22 * s, C.sun); O(750, y, Math.max(1, w - 8), 15 * s, '#FFE38A');
  }
}

/* ---------- the feed: grey reel cards slam onto the house, one per beat ---------- */
const CW = 296, CH = 380;
const CARDS = [[colX(4), 690], [colX(0), 760], [colX(2), 930], [colX(4), 1150], [colX(0), 1230], [colX(2), 1320], [colX(3) + 20, 990]];
function drawFeed(t) {
  if (t < T.feedSteps[0] - 0.5 || t > T.collapse + 1.2) return;
  const knifeY = HOUSE.mid;
  CARDS.forEach(([x, y], i) => {
    const s = T.feedSteps[i];
    const a = land(t, s, 0.22);
    if (a <= 0) return;
    const yy = lerp(-CH - 60, y, a);
    const mid = yy + CH / 2;
    const delay = Math.abs(mid - knifeY) / 900 * 0.35;
    const k = 1 - snap(t, T.collapse + delay, 0.3);
    if (k <= 0) return;
    card(x, mid, k, i);
  });
  const kl = clamp((t - T.knife[0]) / (T.knife[1] - T.knife[0]));
  const kOut = clamp((t - (T.collapse + 0.6)) / 0.25);
  if (kl > 0 && kOut < 1) { ctx.fillStyle = C.ink; ctx.fillRect(lerp(0, W, kOut), knifeY - 3, W * kl - lerp(0, W, kOut), 6); }
}
function card(x, mid, k, i) {
  const h = CH * k, y = mid - h / 2, y0 = mid - CH / 2;
  ctx.save();
  ctx.beginPath(); ctx.rect(x, y, CW, h); ctx.clip();
  R(x, y0, x + CW, y0 + CH, '#F7F7FA');
  R(x, y0, x + CW, y0 + 290, C.card);
  ctx.fillStyle = C.cardDeep;
  const v = i % 3;
  if (v === 0) { ctx.beginPath(); ctx.arc(x + 110, y0 + 150, 60, 0, Math.PI * 2); ctx.fill(); }
  if (v === 1) ctx.fillRect(x + 150, y0 + 70, 100, 110);
  if (v === 2) { ctx.beginPath(); ctx.moveTo(x + 50, y0 + 240); ctx.lineTo(x + 150, y0 + 90); ctx.lineTo(x + 250, y0 + 240); ctx.fill(); }
  ctx.fillStyle = '#fff';
  ctx.beginPath(); ctx.moveTo(x + 254, y0 + 22); ctx.lineTo(x + 254, y0 + 50); ctx.lineTo(x + 278, y0 + 36); ctx.fill();
  O(x + 26, y0 + 322, 16, 16, C.cardDeep);
  R(x + 52, y0 + 312, x + 200, y0 + 322, C.cardDeep);
  R(x + 52, y0 + 332, x + 150, y0 + 340, C.cardDeep);
  ctx.restore();
}

/* ---------- confetti: flat shapes in the palette ---------- */
function burst(t, t0, x, y, n, power, seed) {
  const u = t - t0;
  if (u < 0 || u > 1.4) return;
  for (let i = 0; i < n; i++) {
    const a = -Math.PI / 2 + (hash(seed + i) - 0.5) * 2.6;
    const v = power * (0.55 + 0.6 * hash(seed + i * 3.1));
    const px = x + Math.cos(a) * v * u, py = y + Math.sin(a) * v * u + 1300 * u * u;
    const sz = (14 + 14 * hash(seed + i * 7.7)) * (1 - clamp((u - 1.0) / 0.4));
    if (sz <= 0) continue;
    const rot = u * (4 + 6 * hash(seed + i)) * (i % 2 ? 1 : -1);
    const c = CONFETTI[i % CONFETTI.length];
    ctx.save(); ctx.translate(px, py); ctx.rotate(rot);
    const kind = i % 4;
    if (kind === 0) O(0, 0, sz * 0.6, sz * 0.6, c);
    if (kind === 1) R(-sz / 2, -sz / 2, sz / 2, sz / 2, c);
    if (kind === 2) P([[0, -sz * 0.6], [sz * 0.55, sz * 0.4], [-sz * 0.55, sz * 0.4]], c);
    if (kind === 3) { ctx.strokeStyle = c; ctx.lineWidth = sz * 0.28; ctx.beginPath(); ctx.arc(0, 0, sz * 0.45, 0, Math.PI * 2); ctx.stroke(); }
    ctx.restore();
  }
}

/* ---------- page furniture: grid and caption row ---------- */
function drawGrid() {
  ctx.fillStyle = C.grid;
  for (let i = 0; i < GRID.cols; i++) { ctx.fillRect(colX(i), 0, 1.5, H); ctx.fillRect(colX(i) + GRID.col - 1.5, 0, 1.5, H); }
}
function sceneNo(t) { const k = Object.keys(S); for (let i = k.length - 1; i >= 0; i--) if (t >= S[k[i]][0]) return i; return 0; }
function drawCaptionRow(t) {
  R(72, 132, 1008, 134, C.ink);
  font(26, 400); ctx.fillStyle = C.grey; ctx.fillText('Bob the Blob', 72, 172);
  const n = String(sceneNo(t) + 1).padStart(2, '0') + ' / 07';
  font(26, 700); ctx.fillStyle = C.ink; ctx.fillText(n, 1008 - ctx.measureText(n).width, 172);
  let mid = '';
  if (t >= T.feedSteps[0] - 0.3 && t < S.flood[0]) { let r = 46; for (const s of T.feedSteps) if (t >= s) r++; mid = 'reel ' + r; }
  if (t >= S.focus[0] && t < S.end[0]) { let m = 0; for (const s of T.ticks) if (t >= s) m++; mid = 'focus ' + (m ? '24:' + (60 - m) : '25:00'); }
  if (mid) { font(26, 400); ctx.fillStyle = C.grey; ctx.fillText(mid, 540 - ctx.measureText(mid).width / 2, 172); }
}

/* ---------- words, per scene, flush left on the grid ---------- */
function drawWords(t) {
  const L = 72;
  line('meet', L, 420, 170, 700, C.ink, T.words[0], T.meetOut, t);
  line('bob', L, 590, 170, 700, C.ink, T.words[1], T.meetOut + 0.05, t);
  line('the blob.', L, 760, 170, 700, C.bob, T.words[2], T.meetOut + 0.1, t);

  line('this is', L, 290, 52, 400, C.grey, T.houseWords[0], T.houseOut, t);
  line('his house.', L, 450, 150, 700, C.plum, T.houseWords[1], T.houseOut + 0.05, t);

  line('you, at 1 AM:', L, 290, 52, 400, C.grey, b(18), b(25), t);
  font(96, 700);
  const sw = ctx.measureText('scroll. ').width;
  for (let i = 0; i < 3; i++) line('scroll.', L + i * sw, 430, 96, 700, C.ink, b(19 + i), b(25) + i * 0.05, t, 'scroll' + i);

  /* Bob's answer is a clean white card laid over the grey feed */
  const pk = land(t, b(26.25), 0.25) * (1 - snap(t, T.stopOut + 0.1, 0.25));
  if (pk > 0) R(0, 196, lerp(0, 560, pk), 520, C.white);
  line('bob:', L, 290, 52, 400, C.grey, b(26.5), T.stopOut, t);
  line('no.', L, 480, 200, 700, C.bob, b(27), T.stopOut + 0.05, t);

  /* focus: the camera is in the study, so the words sit in the free space below it */
  line('25 minutes. no feed.', L, 1470, 46, 400, C.grey, T.focusWords[0] - 0.25, T.focusOut, t);
  font(104, 700);
  const fw = ctx.measureText('focus. ').width;
  line('focus.', L, 1600, 104, 700, C.ink, T.focusWords[0], T.focusOut + 0.05, t);
  line('earn.', L + fw, 1600, 104, 700, '#E39A00', T.focusWords[1], T.focusOut + 0.1, t);
  line('decorate.', L, 1720, 104, 700, C.plum, T.focusWords[2], T.focusOut + 0.15, t);

  line('stops your scroll', L, 250, 46, 400, C.grey, T.title, T.endOut + 0.1, t);
  line('Blob:', L, 380, 132, 700, C.ink, T.title + 0.25, T.endOut, t);
  line('Focus Pet', L, 500, 132, 700, C.bob, T.title + 0.5, T.endOut + 0.05, t);
  const r = clamp((t - (T.title + 0.25)) / 0.4) * (1 - snap(t, T.endOut, 0.3));
  if (r > 0) R(L, 1712, L + 936 * r, 1714, C.ink);
  line('join the beta', L, 1790, 56, 700, C.ink, T.title + 0.5, T.endOut + 0.1, t);
  line('link in bio · Android · free', L, 1850, 36, 400, C.grey, T.title + 0.75, T.endOut + 0.15, t);
}

/* ---------- frame ---------- */
function render(t) {
  TXT = [];
  ctx.setTransform(1, 0, 0, 1, 0, 0);
  ctx.fillStyle = C.page; ctx.fillRect(0, 0, VW, VH);
  ctx.setTransform(K, 0, 0, K, 0, 0);
  drawGrid();

  const c = cam(t);
  ctx.save();
  ctx.translate(540 + c.dx, 960 + c.dy); ctx.scale(c.s, c.s); ctx.translate(-540, -c.cy);
  drawHouse(t);
  drawCoins(t);
  drawFeed(t);
  burst(t, T.drop[1], 540, 1440, 26, 1300, 1);          // behind Bob on landing
  const bs = bobState(t);
  if (!bs.hidden) {
    const f = bobFace(t);
    let sy = bs.sy, sx = bs.sx;
    if (!bs.air) { const br = 1 + 0.014 * Math.sin(t * Math.PI * 2 / (f.face === 'sleepy' ? 2.4 : 1.6)); sy *= br; sx /= Math.sqrt(br); }
    drawBob(ctx, bs.x, bs.y, bs.s, { sx, sy, ...f });
  }
  burst(t, T.flood, STUDY.x, STUDY.y - 120, 14, 700, 40);
  burst(t, T.bounces[0][1] - 0.45, BED.x, BED.y - 160, 16, 760, 80);
  burst(t, T.bounces[1][1] - 0.45, BED.x, BED.y - 160, 16, 760, 120);
  burst(t, T.bounces[2][1] - 0.5, BED.x, BED.y - 160, 22, 900, 160);
  ctx.restore();

  /* a white header band: when the camera moves in, the page slides under it */
  R(0, 0, W, 196, C.page);
  ctx.save(); ctx.beginPath(); ctx.rect(0, 0, W, 196); ctx.clip(); drawGrid(); ctx.restore();
  drawCaptionRow(t);
  drawWords(t);
}

window.DUR = DUR;
window.render = render;
window.TEXTS = t => { render(t); return TXT; };
window.EV = [
  { t: T.drop[1], type: 'land_big' }, { t: T.drop[1], type: 'confetti' },
  ...T.words.map(x => ({ t: x, type: 'type' })),
  { t: T.intoHouse[0], type: 'hop' }, { t: T.intoHouse[1], type: 'land' },
  { t: T.wallsG, type: 'wall' }, { t: T.wallsU, type: 'wall' }, { t: T.roof, type: 'pop' }, { t: T.stairs, type: 'pop' },
  ...Object.values(POPS).map(x => ({ t: x, type: 'pop' })),
  ...T.feedSteps.map(x => ({ t: x, type: 'slam' })),
  { t: T.stopHop[0], type: 'hop' }, { t: T.stopHit, type: 'hit' },
  { t: T.knife[0], type: 'knife' }, { t: T.collapse, type: 'collapse' },
  { t: T.backHop[0], type: 'hop' }, { t: T.flood, type: 'flood' },
  ...T.coins.map(x => ({ t: x, type: 'coin' })), ...T.decor.map(x => ({ t: x, type: 'pop' })),
  ...T.ticks.map(x => ({ t: x, type: 'tick' })),
  { t: T.toBed[0], type: 'hop' }, ...T.bounces.map(([a]) => ({ t: a, type: 'spring' })), { t: T.toBed[1], type: 'land' },
  ...T.bounces.map(([a, z]) => ({ t: z, type: 'bounce' })),
  { t: T.hopOff[0], type: 'hop_off' }, { t: T.fold, type: 'fold' },
];

document.fonts.load('700 100px IS').then(() => document.fonts.load('400 100px IS')).then(() => {
  render(0);
  window.READY = true;
});
