/* Bob drop v2: type-led, high-energy cut of the same 16 bars (139.58 BPM).
   Each scene has its own typographic voice; every scene change is a zoom-through on the downbeat.
   Every frame is a pure function of t. */
const BT = 0.4298525174044795;
const B = n => n * BT;
const DUR = B(64);
const W = 1080, H = 1920;

const C = {
  lime: '#D8F74A', plum: '#5B4BD6', pink: '#FF5FA8', blue: '#2F5BFF', ink: '#14122B', red: '#F2353B',
  white: '#FFFFFF', lav: '#EEEAFE', sun: '#FFD24A', mint: '#7FDDB8', sky: '#9BDBFF', wall: '#FFE4EE',
  bob: '#FF7A45', bobDeep: '#EC5A2C', wood: '#E3A872', grey: '#8C88A8', line: '#D3D0E0',
};
const on = bg => (bg === C.lime || bg === C.sun || bg === C.white || bg === C.lav) ? C.ink : C.white;
const CONF = [C.sun, C.pink, C.lime, C.sky, C.white, C.bob, C.plum];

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
const E = bez(.7, 0, .2, 1), OUT = bez(.15, .85, .25, 1);
const clamp = (v, a = 0, b = 1) => Math.max(a, Math.min(b, v));
const lerp = (a, b, u) => a + (b - a) * u;
const snap = (t, t0, d) => E(clamp((t - t0) / d));
const land = (t, tl, d = 0.2) => snap(t, tl - d, d);
function pop(t, t0, d = 0.28) {
  const u = clamp((t - (t0 - d * 0.5)) / d);
  if (u <= 0) return 0; if (u >= 1) return 1;
  const c = 2.3, v = u - 1;
  return 1 + (c + 1) * v * v * v + c * v * v;
}
const hash = n => { const x = Math.sin(n * 127.1 + 311.7) * 43758.5453; return x - Math.floor(x); };
const phase = t => (t / BT) % 1;

/* ---------- type ---------- */
const FAM = {
  IT: [s => `900 ${s}px IT`, -0.045], ITX: [s => `800 ${s}px IT`, -0.02], ITI: [s => `italic 900 ${s}px IT`, -0.04],
  BO: [s => `400 ${s}px BO`, -0.01], IS: [s => `italic 400 ${s}px IS`, -0.01], GM: [s => `700 ${s}px GM`, 0.08], FR: [s => `700 ${s}px FR`, -0.01],
};
function setF(fam, size) { const [f, ls] = FAM[fam]; ctx.font = f(size); ctx.letterSpacing = `${(ls * size).toFixed(2)}px`; }
function measure(str, fam, size) { setF(fam, size); return ctx.measureText(str).width; }

let TXT = [];
function pushTxt(id, str, x0, y0, x1, y1) {
  const m = ctx.getTransform();
  const a = m.transformPoint(new DOMPoint(x0, y0)), b = m.transformPoint(new DOMPoint(x1, y1));
  TXT.push({ id, text: str, x0: Math.min(a.x, b.x), y0: Math.min(a.y, b.y), x1: Math.max(a.x, b.x), y1: Math.max(a.y, b.y) });
}
/* a line of type with an entrance: up (clip reveal), left/right (slide in), slam (scale down onto the beat) */
let QUEUE = [];
function type(str, x, y, fam, size, color, tIn, t, o = {}) {
  const { from = 'up', align = 'left', outline = 0, id } = o;
  if (t < tIn - 0.22) return 0;
  const w = measure(str, fam, size);
  QUEUE.push(() => {
    let x0 = align === 'center' ? x - w / 2 : align === 'right' ? x - w : x, yy = y;
    setF(fam, size);
    ctx.save();
    ctx.fillStyle = color; ctx.strokeStyle = color;
    if (from === 'up') {
      const a = land(t, tIn, 0.2);
      ctx.beginPath(); ctx.rect(x0 - 40, yy - size * 1.05, w + 80, size * 1.4); ctx.clip();
      yy += (1 - a) * size * 1.2;
    } else if (from === 'left' || from === 'right') {
      const a = land(t, tIn, 0.2);
      x0 += (1 - a) * (from === 'left' ? -1400 : 1400);
    } else if (from === 'slam') {
      const p = pop(t, tIn, 0.22); if (p <= 0) { ctx.restore(); return; }
      const s = lerp(1.8, 1, p);
      ctx.globalAlpha = clamp(p * 4);
      ctx.translate(x0 + w / 2, yy - size * 0.35); ctx.scale(s, s); ctx.translate(-(x0 + w / 2), -(yy - size * 0.35));
    }
    if (outline) { ctx.lineWidth = outline; ctx.lineJoin = 'round'; ctx.strokeText(str, x0, yy); }
    else ctx.fillText(str, x0, yy);
    ctx.restore();
    if (t >= tIn && id !== false) pushTxt(id || str, str, x0, y - size * 0.75, x0 + w, y + size * 0.1);
  });
  return w;
}
/* an Instagram-style caption: ink type on a white pill, on the steady text layer */
function caption(str, y, tIn, tOut, t) {
  if (t < tIn - 0.2 || t >= tOut) return;
  QUEUE.push(() => {
    const w = measure(str, 'ITX', 70), s = pop(t, tIn, 0.22) * (1 - snap(t, tOut - 0.12, 0.12));
    if (s <= 0) return;
    ctx.save(); ctx.translate(540, y); ctx.scale(s, s);
    rr(-w / 2 - 44, -70, w + 88, 124, 34, C.white);
    setF('ITX', 70); ctx.fillStyle = C.ink; ctx.fillText(str, -w / 2, 22);
    ctx.restore();
    if (t >= tIn && t < tOut - 0.12) pushTxt(str, str, 540 - w / 2, y - 55, 540 + w / 2, y + 30);
  });
}

/* ---------- shapes ---------- */
function rr(x, y, w, h, r, fill) { ctx.beginPath(); ctx.roundRect(x, y, w, h, r); ctx.fillStyle = fill; ctx.fill(); }
function circ(x, y, r, fill) { ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2); ctx.fillStyle = fill; ctx.fill(); }
function burst(t, t0, x, y, n, spd, seed, sc = 1) {
  const dt = t - t0; if (dt < 0 || dt > 2) return;
  for (let i = 0; i < n; i++) {
    const a = hash(seed + i) * Math.PI * 2, v = spd * (0.45 + 0.75 * hash(seed + i * 3.1));
    const px = x + Math.cos(a) * v * dt * (1 - dt * 0.2), py = y + Math.sin(a) * v * dt * (1 - dt * 0.2) - 300 * dt + 1600 * dt * dt;
    ctx.save(); ctx.translate(px, py); ctx.rotate(dt * (4 + 6 * hash(seed + i * 7))); ctx.globalAlpha = clamp(2 - dt);
    ctx.fillStyle = CONF[(i + seed) % CONF.length];
    const w = (14 + 14 * hash(seed + i * 5)) * sc;
    if (i % 3 === 0) { ctx.beginPath(); ctx.arc(0, 0, w * 0.5, 0, Math.PI * 2); ctx.fill(); } else ctx.fillRect(-w / 2, -w * 0.3, w, w * 0.6);
    ctx.restore();
  }
}
function bounce(t, h, sq = 0.16) {
  const u = phase(t), k = Math.exp(-u * 11);
  return { dy: -h * 4 * u * (1 - u), sx: 1 + sq * 0.8 * k, sy: 1 - sq * k };
}
let CURBG = C.ink;
function bg(col) { CURBG = col; ctx.fillStyle = col; ctx.fillRect(-1500, -1500, W + 3000, H + 3000); }

/* a phone mockup; screen(x, y, w, h) draws in screen space, clipped */
let BOXES = [], CLIP = null;
function phone(cx, top, w, h, rot, screen, sc = 1) {
  ctx.save(); ctx.translate(cx, top); ctx.scale(sc, sc); ctx.translate(-cx, -top);
  ctx.translate(cx, top + h / 2); ctx.rotate(rot); ctx.translate(-cx, -(top + h / 2));
  const x = cx - w / 2;
  ctx.shadowColor = 'rgba(0,0,0,.28)'; ctx.shadowBlur = 60; ctx.shadowOffsetY = 30;
  rr(x, top, w, h, 86, '#0E0D18'); ctx.shadowColor = 'transparent';
  ctx.save(); ctx.beginPath(); ctx.roundRect(x + 18, top + 18, w - 36, h - 36, 70); ctx.clip();
  CLIP = { m: ctx.getTransform(), x: x + 18, y: top + 18, w: w - 36, h: h - 36 };
  screen(x + 18, top + 18, w - 36, h - 36);
  CLIP = null;
  ctx.restore();
  rr(cx - 80, top + 40, 160, 44, 22, '#0E0D18');
  ctx.restore();
}
const _drawBob = drawBob;
drawBob = function (c, x, y, s, o = {}) {
  const { sx = 1, sy = 1, lean = 0 } = o;
  const m = ctx.getTransform().translate(x, y).rotate(lean * 180 / Math.PI).scale(s * sx, s * sy).translate(-100, -182);
  BOXES.push({ kind: 'bob', pts: [[8, 26], [192, 26], [8, 194], [192, 194]].map(([a, b]) => { const p = m.transformPoint(new DOMPoint(a, b)); return [p.x, p.y]; }), clip: CLIP });
  _drawBob(c, x, y, s, o);
};
/* a tilted pill sticker; its resting place is kept inside the frame */
function pill(x, y, rot, s, label, value, col, t, strike = 0, ox = 0, oy = 0, k = 1) {
  if (s <= 0) return;
  setF('ITX', 60); const lw = ctx.measureText(label).width;
  setF('GM', 40); const vw = ctx.measureText(value).width;
  const w = 150 + lw + 30 + vw + 60, h = 138;
  const hw = w / 2 * Math.abs(Math.cos(rot)) + h / 2 * Math.abs(Math.sin(rot)) + 20, hh = w / 2 * Math.abs(Math.sin(rot)) + h / 2 * Math.abs(Math.cos(rot)) + 20;
  const hwk = hw * k, hhk = hh * k;
  x = clamp(x, hwk * 1.12 + 30, W - hwk * 1.12 - 30) + ox; y = clamp(y, hhk * 1.12 + 30, H - hhk * 1.12 - 30) + oy;   // room for the pop's overshoot
  ctx.save(); ctx.translate(x, y); ctx.rotate(rot); ctx.scale(s * k, s * k);
  if (s > 0.999 && !ox && !oy) {
    const m = ctx.getTransform();
    BOXES.push({ kind: 'pill ' + label, pts: [[-w / 2, -h / 2], [w / 2, -h / 2], [-w / 2, h / 2], [w / 2, h / 2]].map(([a, b]) => { const p = m.transformPoint(new DOMPoint(a, b)); return [p.x, p.y]; }), clip: null });
  }
  ctx.shadowColor = 'rgba(0,0,0,.22)'; ctx.shadowBlur = 30; ctx.shadowOffsetY = 14;
  rr(-w / 2, -h / 2, w, h, h / 2, col); ctx.shadowColor = 'transparent';
  circ(-w / 2 + 70, 0, 46, C.white);
  ctx.fillStyle = col; ctx.font = '700 46px GM'; ctx.letterSpacing = '0px'; ctx.fillText(label[0], -w / 2 + 56, 16);
  const tc = on(col);
  setF('ITX', 60); ctx.fillStyle = tc; ctx.fillText(label, -w / 2 + 140, 21);
  setF('GM', 40); ctx.globalAlpha = 0.75; ctx.fillText(value, -w / 2 + 140 + lw + 30, 16); ctx.globalAlpha = 1;
  if (strike > 0) { ctx.strokeStyle = tc; ctx.lineWidth = 12; ctx.lineCap = 'round'; ctx.beginPath(); ctx.moveTo(-w / 2 + 120, 0); ctx.lineTo(-w / 2 + 120 + (w - 160) * strike, 0); ctx.stroke(); }
  ctx.restore();
}

/* ---------- A · beats 0–15: the hook. A cut on every beat, then every half beat, then the dark ---------- */
const SA = [[0, 'feed', C.blue, 0], [1, 'count', C.plum, 37], [2, 'feed', C.pink, 1], [3, 'clock', C.ink, '01:04'],
  [4, 'fan', C.lime, 0], [5, 'count', C.blue, 41], [6, 'feed', C.plum, 2], [7, 'clock', C.pink, '02:17'],
  [8, 'count', C.ink, 52], [8.5, 'count', C.lime, 61], [9, 'count', C.blue, 69], [9.5, 'count', C.pink, 78],
  [10, 'count', C.plum, 86], [10.5, 'count', C.lime, 93], [11, 'count', C.red, 103], [11.5, 'count', C.ink, 112], [12, 'dark', C.ink, 0]];
const THUMB = [C.pink, C.sun, C.sky, C.mint, C.bob, C.lime, C.plum];
function feedCard(x, y, w, h, i) {
  rr(x, y, w, h, 34, '#F1F0F6');
  ctx.globalAlpha = 0.9; rr(x + 20, y + 20, w - 40, h * 0.68, 24, THUMB[((i % 7) + 7) % 7]); ctx.globalAlpha = 1;
  rr(x + 20, y + h * 0.68 + 44, (w - 40) * (0.5 + 0.35 * hash(i)), 22, 11, C.line);
  rr(x + 20, y + h * 0.68 + 82, (w - 40) * 0.3, 22, 11, C.line);
}
function feedScreen(x, y, w, h, t, t0, k, dim) {
  rr(x, y, w, h, 0, dim ? '#1C1A33' : C.white);
  const ch = 520, off = k * ch + ch * OUT(clamp((t - t0) / 0.22)) + (t - t0) * 90;
  ctx.globalAlpha = dim ? 0.22 : 1;
  for (let j = -1; j < 4; j++) { const i = Math.floor(off / ch) + j; feedCard(x + 26, y + 120 + i * ch - off, w - 52, ch - 30, i); }
  ctx.globalAlpha = 1;
  if (!dim) { rr(x, y, w, 100, 0, C.white); setF('ITX', 40); ctx.fillStyle = C.ink; ctx.fillText('Reels', x + 40, y + 74); }
}
function sceneA(t) {
  let i = 0; for (let k = 0; k < SA.length; k++) if (t >= B(SA[k][0])) i = k;
  const [n0, kind, col, arg] = SA[i], t0 = B(n0), fg = on(col);
  bg(col);
  if (kind === 'feed') {
    phone(540, 300, 680, 1480, arg % 2 ? 0.07 : -0.07, (x, y, w, h) => feedScreen(x, y, w, h, t, t0, arg * 3, false));
  } else if (kind === 'count') {
    const p = pop(t, t0 + 0.06, 0.2);
    setF('GM', 40); ctx.fillStyle = fg; ctx.globalAlpha = 0.75;
    const lab = 'REELS WATCHED TONIGHT'; ctx.fillText(lab, 540 - measure(lab, 'GM', 40) / 2, 720); ctx.globalAlpha = 1;
    const s = String(arg), size = Math.min(620, 880 / measure(s, 'IT', 620) * 620);
    ctx.save(); ctx.translate(540, 1150); ctx.scale(lerp(0.8, 1, p), lerp(0.8, 1, p));
    setF('IT', size); ctx.fillStyle = fg; ctx.fillText(s, -measure(s, 'IT', size) / 2, 220);
    ctx.restore();
    if (arg >= 52) { setF('GM', 44); ctx.fillStyle = fg; ctx.globalAlpha = 0.75; const d = `+${arg - (SA[i - 1][3] || 0)}`; ctx.fillText(d, 540 - measure(d, 'GM', 44) / 2, 1540); ctx.globalAlpha = 1; }
  } else if (kind === 'clock') {
    setF('GM', 270); ctx.fillStyle = fg; ctx.fillText(arg, 540 - measure(arg, 'GM', 270) / 2, 1150);
    setF('GM', 70); ctx.globalAlpha = 0.6; ctx.fillText('AM', 540 - measure('AM', 'GM', 70) / 2, 1300); ctx.globalAlpha = 1;
  } else if (kind === 'fan') {
    for (let j = 0; j < 7; j++) {
      const s = pop(t, t0 + 0.05 + j * 0.035, 0.24); if (s <= 0) continue;
      ctx.save(); ctx.translate(540, 1950); ctx.rotate((j - 3) * 0.12 * s); ctx.translate(0, -900);
      ctx.shadowColor = 'rgba(0,0,0,.2)'; ctx.shadowBlur = 30; ctx.shadowOffsetY = 12;
      feedCard(-160, -220, 320, 440, j + 2); ctx.shadowColor = 'transparent'; ctx.restore();
    }
  } else {
    // the dark: the phone glows, Bob's eyes open in the screen, he climbs out to stop it
    const g = ctx.createRadialGradient(540, 1100, 100, 540, 1100, 900);
    g.addColorStop(0, 'rgba(91,75,214,.45)'); g.addColorStop(1, 'rgba(91,75,214,0)'); ctx.fillStyle = g; ctx.fillRect(-500, -500, 2100, 2900);
    const ant = snap(t, B(15) - 0.05, 0.3), sh = t > B(14) ? Math.sin(t * 90) * 6 * (1 - ant) : 0;
    phone(540 + sh, 300, 680, 1480, 0, (x, y, w, h) => {
      feedScreen(x, y, w, h, B(12), B(12), 30, true);
      const s1 = pop(t, B(12) + 0.1, 0.26), s2 = 1 + 0.15 * pop(t, B(13), 0.22);
      if (s1 > 0) drawBob(ctx, x + w / 2, y + h - 170, 2.3 * s1 * s2, {
        face: t < B(13) ? 'worried' : 'stern', blink: t < B(12) + 0.25 ? 0.1 : 1, look: t < B(13) ? [0, -8] : [0, 0],
        sx: 1 + ant * 0.15, sy: 1 - ant * 0.22, arms: ant,
      });
    });
  }
  caption('POV: one more reel.', 230, 0, B(8), t);
  caption("it's 3 AM.", 230, B(8), B(16) - 0.05, t);
}

/* ---------- B · beats 16–23: huge grotesk bleeding off the edges, colour flips every two beats ---------- */
function sceneB(t) {
  const cols = [C.plum, C.pink, C.blue, C.lime];
  const col = cols[clamp(Math.floor((t - B(16) + 0.01) / B(2)), 0, 3)];
  bg(col);
  burst(t, B(16), 540, 1500, 80, 1600, 3, 1.5);
  burst(t, B(20), 540, 1500, 50, 1300, 11, 1.2);
  const fg = on(col), dt = t - B(16);
  type('Meet', 100 - dt * 6, 640, 'IT', 350, fg, B(16), t, { from: 'left' });
  type('Bob.', 975 + dt * 6, 960, 'IT', 350, col === C.lime ? C.plum : C.lime, B(17), t, { from: 'right', align: 'right' });
  const bb = bounce(t, 170), p = pop(t, B(16), 0.3);
  drawBob(ctx, 540, 1790 + bb.dy, lerp(1.4, 3.1, p), { face: 'happy', sx: bb.sx, sy: bb.sy, arms: 1 - phase(t) * 0.6 });
}

/* ---------- C · beats 24–31: phone mockup + pill stickers that get struck off ---------- */
function homeScreen(x, y, w, h, t) {
  rr(x, y, w, h, 0, C.lav);
  setF('GM', 26); ctx.fillStyle = C.ink; ctx.fillText('9:41', x + 50, y + 66);
  setF('FR', 70); ctx.fillText('Blob', x + 44, y + 190);
  rr(x + w - 200, y + 128, 156, 72, 36, C.white); setF('GM', 30); ctx.fillStyle = C.ink; ctx.fillText('◎ 120', x + w - 178, y + 175);
  rr(x + 36, y + 240, w - 72, 470, 46, C.wall);
  rr(x + w - 230, y + 290, 150, 130, 16, C.wood); rr(x + w - 218, y + 302, 126, 106, 10, C.sky); circ(x + w - 130, y + 340, 18, C.sun);
  rr(x + 36, y + 600, w - 72, 110, 0, '#F5C9DA');
  const bb = bounce(t, 40, 0.1);
  drawBob(ctx, x + w / 2 - 40, y + 640 + bb.dy, 1.25, { face: t < B(28) ? 'stern' : 'happy', sx: bb.sx, sy: bb.sy });
  rr(x + 36, y + 750, w - 72, 130, 65, C.ink);
  setF('ITX', 50); ctx.fillStyle = C.lime; const s = 'Start focus'; ctx.fillText(s, x + w / 2 - ctx.measureText(s).width / 2, y + 832);
  rr(x + 36, y + 910, (w - 92) / 2, 120, 30, C.white); rr(x + 56 + (w - 92) / 2, y + 910, (w - 92) / 2, 120, 30, C.white);
  setF('GM', 24); ctx.fillStyle = C.grey; ctx.fillText('STREAK', x + 64, y + 958); ctx.fillText('COINS', x + 84 + (w - 92) / 2, y + 958);
  setF('IT', 46); ctx.fillStyle = C.ink; ctx.fillText('14 days', x + 64, y + 1008); ctx.fillText('120', x + 84 + (w - 92) / 2, y + 1008);
}
const PILLS = [
  { l: 'Doomscroll', v: '3h 12m', col: C.red, x: 330, y: 1020, r: -0.2, in: 24, out: 28 },
  { l: 'Feed', v: '1h 48m', col: C.pink, x: 800, y: 1250, r: 0.16, in: 25, out: 29 },
  { l: 'Reels', v: '58m', col: C.ink, x: 300, y: 1480, r: -0.08, in: 26, out: 30 },
];
function sceneC(t) {
  const col = t < B(28) ? C.lime : C.blue;
  bg(col);
  const fg = on(col), dt = t - B(24);
  type('Stops', 100 - dt * 6, 420, 'IT', 320, fg, B(24), t, { from: 'left' });
  type('the scroll.', 975 + dt * 6, 610, 'IT', 190, col === C.lime ? C.plum : C.lime, B(25), t, { from: 'right', align: 'right' });
  const rise = land(t, B(24), 0.24);
  phone(560, 760 + (1 - rise) * 1300, 620, 1280, -0.04, (x, y, w, h) => homeScreen(x, y, w, h, t), 0.86);
  for (const P of PILLS) {
    const s = pop(t, B(P.in), 0.26);
    const strike = snap(t, B(P.out) - 0.12, 0.14);
    const f = clamp((t - B(P.out)) / 0.5);
    if (f >= 1) continue;
    const dir = P.x < 540 ? -1 : 1;
    pill(P.x, P.y, P.r + dir * 1.6 * f, s, P.l, P.v, P.col, t, strike, dir * 1500 * f * f, -500 * f + 900 * f * f);
  }
  pill(700, 1560, 0.12, pop(t, B(31), 0.26), 'Focus', '25:00', C.plum, t);
}

/* ---------- D · beats 32–39: mixed-type stack (grotesk, serif italic, ultra-wide) over the timer ---------- */
function timerScreen(x, y, w, h, t) {
  rr(x, y, w, h, 0, C.ink);
  setF('GM', 30); ctx.fillStyle = C.lime; const fm = 'FOCUS MODE'; ctx.fillText(fm, x + w / 2 - measure(fm, 'GM', 30) / 2, y + 140);
  const cx = x + w / 2, cy = y + 420, R = 190;
  ctx.lineWidth = 26; ctx.lineCap = 'round';
  ctx.strokeStyle = 'rgba(255,255,255,.15)'; ctx.beginPath(); ctx.arc(cx, cy, R, 0, Math.PI * 2); ctx.stroke();
  let p = 0; for (let n = 32; n < 40; n++) p += land(t, B(n + 1), 0.16);
  ctx.strokeStyle = C.lime; ctx.beginPath(); ctx.arc(cx, cy, R, -Math.PI / 2, -Math.PI / 2 + (p / 8) * Math.PI * 2); ctx.stroke();
  const secs = 1500 - Math.max(0, Math.floor((t - B(32)) / BT));
  const s = `${String(Math.floor(secs / 60)).padStart(2, '0')}:${String(secs % 60).padStart(2, '0')}`;
  setF('IT', 110); ctx.fillStyle = C.white; ctx.fillText(s, cx - measure(s, 'IT', 110) / 2, cy + 38);
  const br = bounce(t, 0, 0.06);
  drawBob(ctx, cx, y + 900, 1.25, { face: 'sleepy', sx: br.sx, sy: br.sy });
  rr(cx - 170, y + 950, 340, 74, 37, 'rgba(255,255,255,.12)');
  setF('GM', 26); ctx.fillStyle = C.white; const fb = 'FEED BLOCKED'; ctx.fillText(fb, cx - measure(fb, 'GM', 26) / 2, y + 996);
}
function coin(x, y, s) {
  if (s <= 0) return;
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s);
  circ(0, 0, 58, '#E5A700'); circ(0, 0, 47, C.sun); sparkle(ctx, 0, 0, 26, 0, '#E5A700'); ctx.restore();
}
function sceneD(t) {
  const col = t < B(36) ? C.blue : C.plum;
  bg(col);
  type('Focus,', 70, 390, 'IT', 300, C.white, B(32), t, { from: 'slam' });
  type('earn', 110, 690, 'IS', 380, C.lime, B(33), t, { from: 'up' });
  const dw = measure('& DECORATE.', 'BO', 100), ds = Math.min(100, 940 / dw * 100);
  type('& DECORATE.', 70, 900, 'BO', ds, C.white, B(34), t, { from: 'left' });
  const rise = land(t, B(32), 0.24);
  phone(540, 980 + (1 - rise) * 1200, 600, 1200, 0.03, (x, y, w, h) => timerScreen(x, y, w, h, t), 0.74);
  for (const [i, n] of [35, 37, 39].entries()) {
    const u = clamp((t - B(n)) / 0.9); if (u <= 0 || u >= 1) continue;
    const dir = i % 2 ? 1 : -1;
    coin(540 + dir * 520 * OUT(u), 1250 - 600 * u + 500 * u * u, pop(t, B(n), 0.2));
  }
}

/* ---------- E · beats 40–47: marquee rows, filled and outlined; rooms stick on top ---------- */
const ROOMS = [
  { x: 280, y: 700, r: -0.12, col: C.lav, icon: 'bed' }, { x: 800, y: 860, r: 0.1, col: C.sky, icon: 'window' },
  { x: 300, y: 1330, r: 0.08, col: C.mint, icon: 'plant' }, { x: 790, y: 1480, r: -0.1, col: C.sun, icon: 'lamp' },
];
function roomIcon(kind) {
  if (kind === 'bed') { rr(-130, 0, 260, 80, 20, C.pink); rr(-140, -70, 36, 170, 16, C.wood); rr(104, -30, 36, 130, 16, C.wood); rr(-90, -40, 100, 46, 23, C.white); }
  else if (kind === 'window') { rr(-120, -110, 240, 210, 18, C.wood); rr(-100, -90, 200, 170, 10, '#D8F1FF'); circ(46, -36, 28, C.sun); rr(-100, 30, 200, 50, 0, C.mint); }
  else if (kind === 'plant') {
    rr(-64, 20, 128, 100, 16, C.bob); ctx.fillStyle = '#2E9E66';
    for (const [a, l] of [[-0.6, 110], [0, 140], [0.6, 110]]) { ctx.save(); ctx.translate(0, 20); ctx.rotate(a); ctx.beginPath(); ctx.ellipse(0, -l / 2, 30, l / 2, 0, 0, Math.PI * 2); ctx.fill(); ctx.restore(); }
  } else { rr(-9, -50, 18, 160, 9, C.ink); rr(-64, 100, 128, 24, 12, C.ink); ctx.fillStyle = C.white; ctx.beginPath(); ctx.moveTo(-46, -150); ctx.lineTo(46, -150); ctx.lineTo(92, -46); ctx.lineTo(-92, -46); ctx.closePath(); ctx.fill(); }
}
function sceneE(t) {
  bg(C.pink);
  const ROW = 'BUILD HIS HOME ✦ ', size = 190, dt = t - B(40);
  const rwF = measure(ROW, 'IT', size); setF('IT', size); ctx.letterSpacing = '4px'; const rwO = ctx.measureText(ROW).width;
  for (let i = 0; i < 7; i++) {
    const tin = B(40 + i * 0.5);
    if (t < tin - 0.1) continue;
    const y = 300 + i * 245, dir = i % 2 ? 1 : -1, rw = i % 2 ? rwO : rwF;
    const a = land(t, tin, 0.18);
    let x = ((dt * 320 * dir + i * 377) % rw + rw) % rw - rw + dir * (1 - a) * 700;
    setF('IT', size); if (i % 2) ctx.letterSpacing = '4px';
    ctx.fillStyle = C.white; ctx.strokeStyle = C.white; ctx.lineWidth = 4; ctx.lineJoin = 'round';
    for (; x < W + 50; x += rw) { if (i % 2) ctx.strokeText(ROW, x, y); else ctx.fillText(ROW, x, y); }
  }
  ROOMS.forEach((R, i) => {
    const s = pop(t, B(44 + i), 0.28); if (s <= 0) return;
    ctx.save(); ctx.translate(R.x, R.y); ctx.rotate(R.r); ctx.scale(s, s);
    ctx.shadowColor = 'rgba(0,0,0,.25)'; ctx.shadowBlur = 40; ctx.shadowOffsetY = 18;
    rr(-200, -200, 400, 400, 50, R.col); ctx.shadowColor = 'transparent';
    roomIcon(R.icon); ctx.restore();
  });
  caption('build his home.', 1080, B(40), B(48) - 0.05, t);
  const bb = bounce(t, 120);
  drawBob(ctx, 540, 1800 + bb.dy, 2.0, { face: 'happy', sx: bb.sx, sy: bb.sy, arms: 1 - phase(t) * 0.5 });
}

/* ---------- F · beats 48–63: logo end card ---------- */
const ENDPILLS = [
  { l: 'Streak', v: '14 days', col: C.plum, x: 275, y: 250, r: -0.08, n: 56 },
  { l: 'Coins', v: '+120', col: C.pink, x: 805, y: 250, r: 0.08, n: 57 },
  { l: 'Focus', v: '25:00', col: C.blue, x: 275, y: 440, r: 0.07, n: 58 },
  { l: 'Feed', v: 'blocked', col: C.red, x: 805, y: 440, r: -0.07, n: 59 },
];
function sceneF(t) {
  const cyc = [C.lime, C.sun, C.lime, C.white, C.lime, C.sun, C.lime, C.white];
  bg(cyc[clamp(Math.floor((t - B(48)) / B(2)), 0, 7)]);
  for (let k = 0; k < 4; k++) burst(t, B(48 + 4 * k), 540, 1000, 60 - k * 5, 1500, 21 + k * 7, 1.3);
  for (const P of ENDPILLS) pill(P.x, P.y, P.r + Math.sin(t * 3 + P.n) * 0.02, pop(t, B(P.n), 0.26), P.l, P.v, P.col, t, 0, 0, 0, 0.78);
  const bb = bounce(t, 100), p = pop(t, B(48), 0.3);
  drawBob(ctx, 540, 1110 + bb.dy, lerp(1.1, 2.3, p), { face: 'happy', sx: bb.sx, sy: bb.sy, arms: 1 - phase(t) * 0.7 });
  type('Blob', 540, 1390, 'BO', 210, C.ink, B(48), t, { from: 'slam', align: 'center' });
  type('FOCUS PET', 540, 1490, 'GM', 60, C.ink, B(49), t, { align: 'center' });
  const s = pop(t, B(52), 0.3);
  if (s > 0) {
    const pulse = 1 + 0.04 * Math.exp(-phase(t) * 9);
    QUEUE.push(() => { ctx.save(); ctx.translate(540, 1625); ctx.scale(s * pulse, s * pulse); rr(-350, -78, 700, 156, 78, C.ink); ctx.restore(); });
    if (s > 0.98) type('Join the beta →', 540, 1650, 'ITX', 70, C.lime, B(52), t, { from: 'slam', align: 'center' });
  }
  type('LINK IN BIO · ANDROID · FREE', 540, 1780, 'GM', 36, C.ink, B(54), t, { align: 'center' });
}

/* ---------- camera: zoom-through cuts, punch on colour flips, pump on every beat ---------- */
const CUTS = [ // the outgoing zoom dives into this point; dir sets the twist
  { n: 16, f: [540, 1640], dir: 1 }, { n: 24, f: [540, 1640], dir: -1 }, { n: 32, f: [600, 1150], dir: 1 },
  { n: 40, f: [540, 1350], dir: -1 }, { n: 48, f: [540, 1730], dir: 1 },
];
const OUTD = 0.24, IND = 0.34;
/* sub-shots: a new framing every two beats after the drop (every beat before it), each arriving with a zoom cut */
const TILT = n => [n + 2, 0.93, 540, 960, ((n / 2) % 2 ? 1 : -1) * 0.035];
const FR = [];
for (const n0 of [16, 24, 32, 40, 48, 56]) { FR.push([n0, 1]); FR.push(TILT(n0 + 2)); FR.push([n0 + 4, 1]); FR.push(TILT(n0 + 6)); }
FR.forEach(r => { if (r.length > 2) r[0] -= 2; });
const SUB = [1, 2, 3, 4, 5, 6, 7, 8, 8.5, 9, 9.5, 10, 10.5, 11, 11.5, 18, 20, 22, 26, 28, 30, 34, 36, 38, 42, 44, 46, 50, 52, 54, 56, 58, 60, 62];
function framing(t) {
  let f = [0, 1, 540, 960, 0];
  for (const r of FR) if (t >= B(r[0])) f = r;
  let z = f[1], fx = f[2] ?? 540, fy = f[3] ?? 960, rot = f[4] ?? 0, streak = 0;
  if (t >= B(12) && t < B(16)) { const u = E(clamp((t - B(12)) / B(4))); z *= 1 + 0.08 * u; fy = lerp(960, 1040, u); }
  for (const [j, n] of SUB.entries()) {
    const v = (t - B(n)) / (n < 16 ? 0.2 : 0.26);
    if (v >= 0 && v < 1) { const e = OUT(v); z *= lerp(n < 16 ? 0.82 : 0.72, 1, e); rot += (j % 2 ? 1 : -1) * 0.07 * (1 - e); streak = Math.max(streak, (1 - v) * 0.6); }
  }
  if (t < 0.2) z *= lerp(0.7, 1, OUT(t / 0.2));
  return { z, fx, fy, rot, sy: 960, streak, close: false };
}
function camera(t) {
  let z = 1, rot = 0, fx = 540, fy = 960, streak = 0;
  const fr = framing(t);
  for (const c of CUTS) {
    const tb = B(c.n);
    const u = (t - (tb - OUTD)) / OUTD;
    if (u > 0 && u < 1) { const e = u * u; z *= lerp(1, 0.32, e); rot += c.dir * 0.3 * e; streak = Math.max(streak, u); }
    const v = (t - tb) / IND;
    if (v >= 0 && v < 1) { const e = OUT(v); z *= lerp(0.45, 1, e); rot -= c.dir * 0.18 * (1 - e); streak = Math.max(streak, 1 - v); }
  }
  if (t >= B(16)) z *= 1 + 0.02 * Math.exp(-phase(t) * BT * 10);
  return { z, rot, fx, fy, streak: Math.max(streak, fr.streak), fr };
}
function streaks(s, t) {
  if (s <= 0.02) return;
  ctx.save(); ctx.setTransform(K, 0, 0, K, 0, 0);
  ctx.strokeStyle = `rgba(255,255,255,${0.55 * s})`; ctx.lineCap = 'round';
  for (let i = 0; i < 46; i++) {
    const a = hash(i * 3.7) * Math.PI * 2, r0 = 260 + 500 * hash(i + 2) + 600 * (1 - s), len = 120 + 380 * s * hash(i + 9);
    ctx.lineWidth = 3 + 7 * hash(i + 5);
    ctx.beginPath(); ctx.moveTo(540 + Math.cos(a) * r0, 960 + Math.sin(a) * r0);
    ctx.lineTo(540 + Math.cos(a) * (r0 + len), 960 + Math.sin(a) * (r0 + len)); ctx.stroke();
  }
  ctx.restore();
}

function render(t) {
  TXT = []; QUEUE = []; BOXES = [];
  t = clamp(t, 0, DUR - 1e-4);
  const cam = camera(t), fr = cam.fr;
  const sceneCam = () => { ctx.setTransform(K, 0, 0, K, 0, 0); ctx.translate(540, 960); ctx.rotate(cam.rot); ctx.scale(cam.z, cam.z); ctx.translate(-cam.fx, -cam.fy); };
  ctx.setTransform(1, 0, 0, 1, 0, 0); ctx.fillStyle = C.ink; ctx.fillRect(0, 0, VW, VH);
  sceneCam();
  ctx.translate(540, fr.sy); ctx.rotate(fr.rot); ctx.scale(fr.z, fr.z); ctx.translate(-fr.fx, -fr.fy);
  if (t < B(16)) sceneA(t);
  else if (t < B(24)) sceneB(t);
  else if (t < B(32)) sceneC(t);
  else if (t < B(40)) sceneD(t);
  else if (t < B(48)) sceneE(t);
  else sceneF(t);
  sceneCam();
  // close-ups: the headline sits on a band of the scene colour, the close-up frames below it
  const band = t >= B(16) && t < B(24) ? 1060 : t >= B(24) && t < B(32) ? 680 : t >= B(32) && t < B(40) ? 960 : 0;
  if (fr.close && band) { ctx.fillStyle = CURBG; ctx.fillRect(-600, -900, W + 1200, band + 900); }
  for (const q of QUEUE) q();
  streaks(cam.streak, t);
  for (const c of CUTS) {
    const d = t - B(c.n), f = c.n === 16 ? clamp(1 - d / 0.12) * 0.9 : clamp(1 - d / 0.07) * 0.45;
    if (d >= 0 && f > 0) { ctx.setTransform(1, 0, 0, 1, 0, 0); ctx.fillStyle = `rgba(255,255,255,${f})`; ctx.fillRect(0, 0, VW, VH); }
  }
}

window.DUR = DUR;
window.CHECK = t => { BOXES = []; render(t); return { boxes: BOXES, txt: TXT }; };
window.render = render;
window.TEXTS = t => { render(t); return TXT; };
window.EV = Array.from({ length: 64 }, (_, n) => ({ t: B(n), type: n % 4 ? 'beat' : 'bar' }));
Promise.all(['900 100px IT', 'italic 900 100px IT', '800 100px IT', '400 100px BO', 'italic 400 100px IS', '700 100px GM', '700 100px FR']
  .map(f => document.fonts.load(f))).then(() => { render(0); window.READY = true; });
