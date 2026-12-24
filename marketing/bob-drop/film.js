/* Bob drop: a 16-bar motion reel cut to the final drop of the track (136 BPM).
   Every frame is a pure function of t. Beat n lands at n * BT; the drop is beat 16. */
const BT = 0.4298525174044795;               // one beat: 139.58 BPM, fitted to the drop section of the track
const B = n => n * BT;
const DROP = 16;
const DUR = B(64);                         // 16 bars, 27.51 s
const W = 1080, H = 1920;

const C = {
  lav: '#EEEAFE', ink: '#1F1B4D', plum: '#5B4BD6', sky: '#9BDBFF', mint: '#7FDDB8', sun: '#FFD24A',
  pink: '#FF8FB4', bob: '#FF7A45', bobDeep: '#EC5A2C', orangeText: '#F0551F', white: '#FFFFFF',
  grey: '#8C88A8', card: '#E9E7F2', cardLine: '#D3D0E0', lilac: '#E7E1FF', wood: '#E3A872',
};
const CONF = [C.sun, C.pink, C.mint, C.sky, C.white, C.bob, C.plum];

const cv = document.getElementById('c');
const ctx = cv.getContext('2d');
const VW = innerWidth, VH = innerHeight;
cv.width = VW; cv.height = VH;
const K = VW / W;

/* ---------- easing ---------- */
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
const OUT = bez(.2, .8, .3, 1);
const clamp = (v, a = 0, b = 1) => Math.max(a, Math.min(b, v));
const lerp = (a, b, u) => a + (b - a) * u;
const snap = (t, t0, d) => E(clamp((t - t0) / d));
const land = (t, tl, d = 0.22) => snap(t, tl - d, d);          // arrives exactly on tl
function pop(t, t0, d = 0.3) {                                   // overshoot, lands on t0
  const u = clamp((t - (t0 - d * 0.5)) / d);
  if (u <= 0) return 0; if (u >= 1) return 1;
  const c = 2.2, v = u - 1;
  return 1 + (c + 1) * v * v * v + c * v * v;
}
const hash = n => { const x = Math.sin(n * 127.1 + 311.7) * 43758.5453; return x - Math.floor(x); };
const beatPhase = t => (t / BT) % 1;

/* ---------- drawing helpers ---------- */
function rr(x, y, w, h, r, fill) { ctx.beginPath(); ctx.roundRect(x, y, w, h, r); ctx.fillStyle = fill; ctx.fill(); }
function circ(x, y, r, fill) { ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2); ctx.fillStyle = fill; ctx.fill(); }
function font(size, fam = 'FR') {
  ctx.font = fam === 'FR' ? `700 ${size}px FR` : `800 ${size}px NU`;
  ctx.letterSpacing = fam === 'FR' ? `${(-0.015 * size).toFixed(2)}px` : '0px';
}

let TXT = [];
let CAM = { z: 1, x: 540, y: 960 };
/* page → viewport point, for the reading check */
const toV = (x, y) => [((x - CAM.x) * CAM.z + 540) * K, ((y - CAM.y) * CAM.z + 960) * K];

/* a word that slides up out of a clip on its beat and leaves upward */
function word(str, x, y, size, color, tIn, tOut, t, o = {}) {
  const { fam = 'FR', align = 'left', slam = false, id } = o;
  const a = slam ? 1 : land(t, tIn, 0.2), z = snap(t, tOut, 0.22);
  if (t < tIn - 0.2 || z >= 1) return 0;
  font(size, fam);
  const w = ctx.measureText(str).width;
  const x0 = align === 'center' ? x - w / 2 : x;
  ctx.save();
  if (slam) {                              // scale slam: big → exact on the beat
    const p = pop(t, tIn, 0.26);
    if (p <= 0) { ctx.restore(); return w; }
    const s = lerp(1.45, 1, p);
    ctx.globalAlpha = clamp(p * 3) * (1 - z);
    ctx.translate(x0 + w / 2, y - size * 0.35); ctx.scale(s, s); ctx.translate(-(x0 + w / 2), -(y - size * 0.35));
    ctx.fillStyle = color; ctx.fillText(str, x0, y - z * size * 0.6);
  } else {
    ctx.beginPath(); ctx.rect(x0 - 30, y - size * 1.05, w + 60, size * 1.35); ctx.clip();
    ctx.fillStyle = color; ctx.fillText(str, x0, y + (1 - a) * size * 1.25 - z * size * 1.3);
  }
  ctx.restore();
  if (t >= tIn && z <= 0) {
    const [vx0, vy0] = toV(x0, y - size * 0.8), [vx1, vy1] = toV(x0 + w, y + size * 0.2);
    TXT.push({ id: id || str, text: str, x0: vx0, y0: vy0, x1: vx1, y1: vy1 });
  }
  return w;
}

/* confetti burst from (x, y) at t0 */
function burst(t, t0, x, y, n, spd, seed, scale = 1) {
  const dt = t - t0; if (dt < 0 || dt > 2.2) return;
  for (let i = 0; i < n; i++) {
    const a = hash(seed + i) * Math.PI * 2, v = spd * (0.45 + 0.75 * hash(seed + i * 3.1));
    const px = x + Math.cos(a) * v * dt * (1 - dt * 0.18);
    const py = y + Math.sin(a) * v * dt * (1 - dt * 0.18) - 300 * dt + 1500 * dt * dt;
    const r = dt * (4 + 6 * hash(seed + i * 7)) + hash(i);
    ctx.save(); ctx.translate(px, py); ctx.rotate(r); ctx.globalAlpha = clamp(2.2 - dt);
    ctx.fillStyle = CONF[(i + seed) % CONF.length];
    const w = (12 + 12 * hash(seed + i * 5)) * scale;
    if (i % 3 === 0) { ctx.beginPath(); ctx.arc(0, 0, w * 0.5, 0, Math.PI * 2); ctx.fill(); }
    else ctx.fillRect(-w / 2, -w * 0.3, w, w * 0.6);
    ctx.restore();
  }
}

/* beat bounce: on the ground at every beat, airborne between */
function bounce(t, h, squash = 0.16) {
  const u = beatPhase(t);
  const dy = -h * 4 * u * (1 - u);
  const k = Math.exp(-u * 11);
  return { dy, sx: 1 + squash * 0.8 * k, sy: 1 - squash * k };
}

/* ---------- scenes: background colour per section, iris-wiped from a point on its downbeat ---------- */
const SECT = [
  { n: 0, col: C.lav, cx: 540, cy: 960 },
  { n: 16, col: C.plum, cx: 540, cy: 1520 },
  { n: 24, col: C.sky, cx: 540, cy: 1500 },
  { n: 32, col: C.mint, cx: 540, cy: 1450 },
  { n: 40, col: C.ink, cx: 540, cy: 1450 },
  { n: 48, col: C.lav, cx: 540, cy: 1450 },
];
function background(t) {
  let i = 0;
  for (let k = 0; k < SECT.length; k++) if (t >= B(SECT[k].n) - 0.2) i = k;
  const s = SECT[i];
  const r = i === 0 ? 1 : land(t, B(s.n), 0.2);
  ctx.fillStyle = i === 0 ? s.col : SECT[i - 1].col; ctx.fillRect(-200, -200, W + 400, H + 400);
  if (i > 0) { ctx.beginPath(); ctx.arc(s.cx, s.cy, r * 2300, 0, Math.PI * 2); ctx.fillStyle = s.col; ctx.fill(); }
}

/* ---------- BUILD (beats 0–15): one more reel ---------- */
const PH = { x: 230, y: 560, w: 620, h: 1180, r: 78 };
function flickOffset(t) {
  // one flick per beat for bars -4..-3, two per beat for bar -2, frozen at beat 12
  let off = 0, count = 0;
  const flicks = [];
  for (let n = 0; n < 8; n++) flicks.push(B(n));
  for (let n = 8; n < 12; n += 0.5) flicks.push(B(n));
  for (const f of flicks) { const u = clamp((t - f) / 0.32); off += OUT(u) * 404; if (t >= f) count++; }
  return { off, count };
}
function feedCard(x, y, w, i, dim) {
  rr(x, y, w, 380, 34, C.card);
  const th = [C.pink, C.sky, C.sun, C.mint, C.lilac, C.bob][i % 6];
  ctx.globalAlpha = 0.55 * (1 - dim * 0.4);
  rr(x + 22, y + 22, w - 44, 250, 22, th);
  ctx.globalAlpha = 1;
  rr(x + 22, y + 296, (w - 44) * (0.55 + 0.3 * hash(i)), 22, 11, C.cardLine);
  rr(x + 22, y + 334, (w - 44) * 0.35, 22, 11, C.cardLine);
}
function phone(t) {
  const { x, y, w, h, r } = PH;
  rr(x - 22, y - 22, w + 44, h + 44, r + 22, C.ink);
  ctx.save(); ctx.beginPath(); ctx.roundRect(x, y, w, h, r); ctx.clip();
  ctx.fillStyle = C.white; ctx.fillRect(x, y, w, h);
  const { off, count } = flickOffset(t);
  const freeze = snap(t, B(12), 0.15);
  const first = Math.floor(off / 404);
  for (let k = -1; k < 4; k++) {
    const i = first + k;
    feedCard(x + 30, y + 150 + i * 404 - off, w - 60, i, freeze);
  }
  // header bar
  ctx.fillStyle = C.white; ctx.fillRect(x, y, w, 128);
  font(40, 'NU'); ctx.fillStyle = C.ink; ctx.fillText('reels', x + 46, y + 88);
  const n = 37 + count * (count > 8 ? 3 : 1);
  font(40, 'NU'); ctx.fillStyle = C.grey;
  const s = `#${n}`; ctx.fillText(s, x + w - 46 - ctx.measureText(s).width, y + 88);
  // the freeze: the feed dims, Bob climbs into the screen
  if (t >= B(12) - 0.1) {
    ctx.fillStyle = `rgba(31,27,77,${0.28 * freeze})`; ctx.fillRect(x, y, w, h);
    const rise = 0.45 * land(t, B(12), 0.2) + 0.55 * land(t, B(13), 0.2);
    const ant = snap(t, B(15) - 0.05, 0.3);                    // anticipation squash before the drop
    const face = t < B(13) ? 'worried' : 'stern';
    const sh = t > B(14) ? Math.sin(t * 90) * 4 * (1 - ant) : 0;
    drawBob(ctx, x + w / 2 + sh, y + h + 120 - rise * 470 + ant * 40, 2.6, {
      face, look: t < B(13) ? [0, -8] : [0, 0], sx: 1 + ant * 0.14, sy: 1 - ant * 0.2, arms: ant,
    });
  }
  ctx.restore();
}
function build(t) {
  const shake = t > B(14) && t < B(16) ? 1 : 0;
  ctx.save();
  if (shake) ctx.translate(Math.sin(t * 77) * 3, Math.cos(t * 63) * 3);
  phone(t);
  ctx.restore();
  // the words stay put while the camera pushes into the phone
  CAM = { z: 1, x: 540, y: 960 }; ctx.setTransform(K, 0, 0, K, 0, 0);
  if (t > B(12)) { const g = ctx.createLinearGradient(0, 0, 0, 560); g.addColorStop(0, C.lav); g.addColorStop(.8, C.lav); g.addColorStop(1, 'rgba(238,234,254,0)'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, 560 * snap(t, B(12), 0.3)); }
  font(44, 'NU'); ctx.fillStyle = C.grey;
  ctx.fillText(t < B(8) ? '1:04 AM' : '3:12 AM', 80, 210);
  let x = 80;
  x += word('one', x, 400, 128, C.ink, 0, B(7.75), t) + 30;
  x += word('more', x, 400, 128, C.ink, B(1), B(7.75), t) + 30;
  word('reel.', x, 400, 128, C.plum, B(2), B(7.75), t);
  word("it's", 80, 400, 128, C.ink, B(8), B(15.75), t);
  word('3 AM.', 80 + 210, 400, 128, C.bobDeep, B(9), B(15.75), t);
}

/* ---------- DROP bars 0–1 (beats 16–23): meet bob ---------- */
function phoneShards(t) {
  const dt = t - B(DROP); if (dt < 0 || dt > 1.6) return;
  for (let i = 0; i < 9; i++) {
    const j = Math.floor(i / 2), a = (i % 2 ? -0.55 - 0.28 * j : Math.PI + 0.55 + 0.28 * j) + (hash(i) - 0.5) * 0.2;
    const v = 1500 + 900 * hash(i + 4);
    const x = 540 + Math.cos(a) * v * dt, y = 1150 + Math.sin(a) * v * dt + 1700 * dt * dt;
    ctx.save(); ctx.translate(x, y); ctx.rotate((hash(i + 9) - 0.5) * 9 * dt);
    feedCard(-150, -190, 300, i, 0);
    ctx.restore();
  }
}
function meet(t) {
  phoneShards(t);
  burst(t, B(DROP), 540, 1400, 70, 1500, 3, 1.4);
  burst(t, B(20), 540, 1400, 40, 1200, 11);
  const p = pop(t, B(DROP), 0.3);
  const bb = bounce(t, 150);
  drawBob(ctx, 540, 1660 + bb.dy, lerp(1.2, 2.9, p), { face: 'happy', sx: bb.sx, sy: bb.sy, arms: 1 - beatPhase(t) * 0.6 });
  word('meet', 540, 470, 230, C.white, B(16), B(23.75), t, { align: 'center', slam: true });
  word('bob.', 540, 720, 280, C.sun, B(17), B(23.75), t, { align: 'center', slam: true });
}

/* ---------- bars 2–3 (beats 24–31): he stops your scroll ---------- */
function pow(x, y, t0, t) {
  const u = clamp((t - t0) / 0.32); if (u <= 0 || u >= 1) return;
  const s = Math.sin(u * Math.PI) * 1.2;
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s);
  sparkle(ctx, 0, 0, 120, u * 0.8, C.sun);
  sparkle(ctx, 0, 0, 60, 0.4 + u, C.white);
  ctx.restore();
}
function stop(t) {
  for (let k = 0; k < 4; k++) {
    const tin = B(24 + 2 * k), thit = B(25 + 2 * k);
    if (t < tin - 0.25) continue;
    const a = land(t, tin, 0.24);
    let x = lerp(1400, 600, a), y = 1050, rot = lerp(0.2, -0.06, a);
    const f = clamp((t - thit) / 0.7);
    if (f > 0) { x += 1700 * OUT(f); y -= 900 * f - 700 * f * f; rot += 2.2 * f; }
    if (f >= 1) continue;
    ctx.save(); ctx.translate(x + 200, y + 260); ctx.rotate(rot);
    ctx.shadowColor = 'rgba(31,27,77,.18)'; ctx.shadowBlur = 40; ctx.shadowOffsetY = 18;
    rr(-200, -260, 400, 520, 40, C.white); ctx.shadowColor = 'transparent';
    ctx.globalAlpha = .7; rr(-176, -236, 352, 330, 26, [C.pink, C.sun, C.mint, C.lilac][k]); ctx.globalAlpha = 1;
    rr(-176, 124, 230, 26, 13, C.cardLine); rr(-176, 170, 150, 26, 13, C.cardLine);
    ctx.restore();
    pow(600, 1300, thit, t);
  }
  // Bob: hops on every beat, lunges into each card on the off-bar beats
  const bb = bounce(t, 90);
  let lunge = 0;
  for (let k = 0; k < 4; k++) { const th = B(25 + 2 * k); const u = (t - th + 0.12) / 0.45; if (u > 0 && u < 1) lunge = Math.sin(u * Math.PI); }
  drawBob(ctx, 330 + lunge * 110, 1720 + bb.dy, 2.0, { face: 'stern', sx: bb.sx, sy: bb.sy, lean: lunge * 0.35, arms: lunge });
  word('he stops', 80, 380, 150, C.ink, B(24), B(31.75), t, { slam: true });
  word('your scroll.', 80, 560, 150, C.plum, B(25), B(31.75), t, { slam: true });
}

/* ---------- bars 4–5 (beats 32–39): focus, earn, decorate ---------- */
function coin(x, y, s) {
  circ(x, y, 46 * s, '#E5A700'); circ(x, y, 38 * s, C.sun);
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s); sparkle(ctx, 0, 0, 22, 0, '#E5A700'); ctx.restore();
}
function heart(x, y, s, col) {
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s); ctx.fillStyle = col;
  ctx.beginPath(); ctx.moveTo(0, 30);
  ctx.bezierCurveTo(-60, -10, -30, -55, 0, -25); ctx.bezierCurveTo(30, -55, 60, -10, 0, 30); ctx.fill();
  ctx.restore();
}
function focus(t) {
  const cx = 540, cy = 1340, R = 360;
  ctx.lineWidth = 34; ctx.lineCap = 'round';
  ctx.strokeStyle = 'rgba(255,255,255,.55)'; ctx.beginPath(); ctx.arc(cx, cy, R, 0, Math.PI * 2); ctx.stroke();
  let p = 0; for (let n = 32; n < 40; n++) p += land(t, B(n + 1), 0.18);
  p /= 8;
  if (p > 0) { ctx.strokeStyle = C.plum; ctx.beginPath(); ctx.arc(cx, cy, R, -Math.PI / 2, -Math.PI / 2 + p * Math.PI * 2); ctx.stroke(); }
  const secs = 25 * 60 - Math.max(0, Math.floor((t - B(32)) / BT));
  const mm = String(Math.floor(secs / 60)).padStart(2, '0'), ss = String(secs % 60).padStart(2, '0');
  font(120); ctx.fillStyle = C.ink;
  const tw = ctx.measureText(`${mm}:${ss}`).width; ctx.fillText(`${mm}:${ss}`, cx - tw / 2, cy - 120);
  const br = bounce(t, 0, 0.06);
  drawBob(ctx, cx, cy + 300, 1.5, { face: 'sleepy', sx: br.sx, sy: br.sy });
  // coins fly out on earn beats, stickers land on the ring
  for (const [i, n] of [33, 35, 37, 39].entries()) {
    const u = clamp((t - B(n)) / 0.9); if (u <= 0 || u >= 1) continue;
    const dir = i % 2 ? 1 : -1;
    coin(cx + dir * 420 * OUT(u), cy + 80 - 560 * u + 420 * u * u, pop(t, B(n), 0.2));
  }
  const ST = [[34, -2.3, C.pink], [36, -0.7, C.sun], [38, 0.6, C.white], [39, 2.4, C.pink]];
  for (const [n, a, col] of ST) {
    const s = pop(t, B(n), 0.26); if (s <= 0) continue;
    const x = cx + Math.cos(a) * R, y = cy + Math.sin(a) * R;
    if (col === C.pink) heart(x, y, s * 1.1, col); else { ctx.save(); ctx.translate(x, y); ctx.scale(s, s); sparkle(ctx, 0, 0, 56, 0.3, col); ctx.restore(); }
  }
  word('focus.', 80, 330, 150, C.ink, B(32), B(39.75), t, { slam: true });
  word('earn.', 80, 500, 150, C.plum, B(33), B(39.75), t, { slam: true });
  word('decorate.', 80, 670, 150, '#C2255C', B(34), B(39.75), t, { slam: true });
}

/* ---------- bars 6–7 (beats 40–47): build his home ---------- */
const TILES = [
  { x: 100, y: 820, col: C.lilac, icon: 'bed' }, { x: 560, y: 820, col: '#FFE4EE', icon: 'window' },
  { x: 100, y: 1280, col: '#DDF6EC', icon: 'plant' }, { x: 560, y: 1280, col: '#FFF1C7', icon: 'lamp' },
];
function icon(kind, x, y) {
  if (kind === 'bed') {
    rr(x - 140, y - 10, 280, 90, 22, C.pink); rr(x - 150, y - 80, 40, 190, 18, C.wood); rr(x + 110, y - 40, 40, 150, 18, C.wood);
    rr(x - 100, y - 50, 110, 50, 25, C.white);
  } else if (kind === 'window') {
    rr(x - 130, y - 120, 260, 230, 20, C.wood); rr(x - 108, y - 98, 216, 186, 12, C.sky);
    circ(x + 50, y - 40, 30, C.sun); rr(x - 108, y + 40, 216, 48, 0, C.mint); rr(x - 6, y - 98, 12, 186, 0, C.wood);
  } else if (kind === 'plant') {
    rr(x - 70, y + 20, 140, 110, 18, C.bob);
    ctx.fillStyle = '#47C48A';
    for (const [a, l] of [[-0.6, 120], [0, 150], [0.6, 120]]) {
      ctx.save(); ctx.translate(x, y + 20); ctx.rotate(a); ctx.beginPath(); ctx.ellipse(0, -l / 2, 34, l / 2, 0, 0, Math.PI * 2); ctx.fill(); ctx.restore();
    }
  } else {
    rr(x - 10, y - 60, 20, 170, 10, C.ink); rr(x - 70, y + 100, 140, 26, 13, C.ink);
    ctx.fillStyle = C.sun; ctx.beginPath(); ctx.moveTo(x - 50, y - 160); ctx.lineTo(x + 50, y - 160); ctx.lineTo(x + 100, y - 50); ctx.lineTo(x - 100, y - 50); ctx.closePath(); ctx.fill();
  }
}
const HOPS = [[44, 1], [45, 3], [46, 2], [47, 0]];
function home(t) {
  TILES.forEach((T, i) => {
    const s = pop(t, B(40 + i), 0.3) * (1 - snap(t, B(47.5) + i * 0.03, 0.2)); if (s <= 0) return;
    const pulse = 1 + 0.03 * Math.exp(-beatPhase(t) * 8) * (t > B(44) ? 1 : 0);
    ctx.save(); ctx.translate(T.x + 210, T.y + 210); ctx.scale(s * pulse, s * pulse);
    rr(-210, -210, 420, 420, 48, T.col); icon(T.icon, 0, -10);
    ctx.restore();
  });
  // Bob lands on a tile per beat from beat 44, then leaps to the end card on 48
  const pos = i => [TILES[i].x + 210, TILES[i].y + 400];
  let bx = 540, by = 1990, s = 1.0, air = 0;
  if (t >= B(43)) {
    const k = Math.min(HOPS.length - 1, Math.floor((t - B(43)) / BT));
    const from = k === 0 ? [540, 1990] : pos(HOPS[k - 1][1]);
    const to = pos(HOPS[k][1]);
    const u = clamp((t - B(HOPS[k][0] - 1)) / BT);
    bx = lerp(from[0], to[0], u); by = lerp(from[1], to[1], u) - 260 * 4 * u * (1 - u); air = u;
    if (t >= B(47)) {
      const v = clamp((t - B(47)) / BT);
      bx = lerp(to[0], 540, v); by = lerp(to[1], 1500, v) - 420 * 4 * v * (1 - v); s = lerp(1.0, 2.7, E(v));
    }
    const k2 = Math.exp(-beatPhase(t) * 11);
    drawBob(ctx, bx, by, s, { face: 'happy', sx: 1 + 0.12 * k2, sy: 1 - 0.16 * k2, arms: 1 - air * 0.3 });
  }
  word('build', 80, 400, 170, C.white, B(40), B(47.4), t, { slam: true });
  word('his home.', 80, 600, 170, C.sun, B(41), B(47.4), t, { slam: true });
}

/* ---------- bars 8–11 (beats 48–63): end card ---------- */
function endCard(t) {
  burst(t, B(48), 540, 1300, 60, 1400, 21, 1.3);
  burst(t, B(56), 540, 1300, 50, 1300, 33, 1.2);
  const bb = bounce(t, 130);
  drawBob(ctx, 540, 1500 + bb.dy, 2.7, { face: 'happy', sx: bb.sx, sy: bb.sy, arms: 1 - beatPhase(t) * 0.7 });
  word('Blob:', 540, 420, 200, C.ink, B(48), DUR + 1, t, { align: 'center', slam: true });
  word('Focus Pet', 540, 640, 200, C.orangeText, B(49), DUR + 1, t, { align: 'center', slam: true });
  const s = pop(t, B(52), 0.3);
  if (s > 0) {
    const pulse = 1 + 0.035 * Math.exp(-beatPhase(t) * 9);
    ctx.save(); ctx.translate(540, 1665); ctx.scale(s * pulse, s * pulse);
    rr(-330, -72, 660, 144, 72, C.plum);
    ctx.restore();
    if (s > 0.98) word('join the beta', 540, 1692, 78, C.white, B(52), DUR + 1, t, { align: 'center', slam: true });
  }
  word('link in bio · Android · free', 540, 1830, 46, C.ink, B(54), DUR + 1, t, { align: 'center', fam: 'NU' });
}

/* ---------- camera ---------- */
function camera(t) {
  if (t < B(DROP)) {
    const z = 1 + 0.06 * (t / B(12)) ** 2 * (t < B(12) ? 1 : 0) + (t >= B(12) ? 0.06 + 0.16 * E(clamp((t - B(12)) / B(4))) : 0);
    return { z, x: 540, y: lerp(960, 1300, clamp((t - B(12)) / B(4))) };
  }
  // a punch on every bar downbeat, a smaller one on beat 3
  const n = t / BT, intoBar = (n - DROP) % 4;
  const k = Math.exp(-(intoBar * BT) * 7) * 0.045 + (intoBar >= 2 ? Math.exp(-((intoBar - 2) * BT) * 9) * 0.02 : 0);
  return { z: 1 + k, x: 540, y: 960 };
}

function render(t) {
  TXT = [];
  t = clamp(t, 0, DUR - 1e-4);
  CAM = camera(t);
  ctx.setTransform(K, 0, 0, K, 0, 0);
  ctx.fillStyle = C.lav; ctx.fillRect(0, 0, W, H);
  ctx.setTransform(K * CAM.z, 0, 0, K * CAM.z, K * (540 - CAM.x * CAM.z), K * (960 - CAM.y * CAM.z));
  background(t);
  if (t < B(DROP)) build(t);
  else if (t < B(24) - 0.05) meet(t);
  else if (t < B(32) - 0.05) stop(t);
  else if (t < B(40) - 0.05) focus(t);
  else if (t < B(48) - 0.02) home(t);
  else endCard(t);
  // the white flash on the drop
  const f = clamp(1 - (t - B(DROP)) / 0.12);
  if (t >= B(DROP) && f > 0) { ctx.setTransform(1, 0, 0, 1, 0, 0); ctx.fillStyle = `rgba(255,255,255,${f * 0.85})`; ctx.fillRect(0, 0, VW, VH); }
}

window.DUR = DUR;
window.render = render;
window.TEXTS = t => { render(t); return TXT; };
window.EV = Array.from({ length: 64 }, (_, n) => ({ t: B(n), type: n % 4 ? 'beat' : 'bar' }));

Promise.all([document.fonts.load('700 100px FR'), document.fonts.load('800 100px NU')]).then(() => {
  render(0);
  window.READY = true;
});
