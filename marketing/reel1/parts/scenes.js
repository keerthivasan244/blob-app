/* ===================== scenes: one renderer per scene, gated by time ===================== */
const M = {};
/* ---- Mochi, ported from MochiArt.kt (200 × 200 design units, the same paths and shading) ---- */
const SPROUT = 'M100 34C136 34 156 60 158 92C160 116 176 130 174 152C172 172 146 178 100 178C54 178 28 172 26 152C24 130 40 116 42 92C44 60 64 34 100 34Z';
const SPARKS = [[-62, -40, 16, 0, '#FFD45E'], [54, -52, 13, 350, '#FFFFFF'], [66, 4, 18, 700, '#FFD45E'], [-70, 14, 12, 350, '#FF9EC4'], [-30, -70, 11, 700, '#FFFFFF'], [24, -78, 15, 0, '#FF9EC4'], [48, 40, 11, 350, '#FFFFFF']];
const HEARTS = [[-26, -60, 0], [10, -74, 550], [40, -58, 1100]];
function mochiSVG(id) {
  const g = `url(#${id}g)`, ed = 'stroke="rgba(59,42,107,.18)" stroke-width="3"';
  const eye = ex => `<g transform="translate(${ex} 96)"><g class="ey"><ellipse rx="13" ry="13" fill="#1F1B4D"/><circle cx="4" cy="-4.5" r="5" fill="#fff"/><circle cx="-4.5" cy="5" r="2.2" fill="#fff"/></g></g>`;
  return `<svg viewBox="0 0 200 200"><defs><radialGradient id="${id}g" cx=".35" cy=".3" r=".8"><stop offset="0" stop-color="#FFE2D0"/><stop offset="1" stop-color="#FF9466"/></radialGradient></defs>
  <ellipse class="sh" cx="100" cy="183" rx="66" ry="11" fill="rgba(31,27,77,.16)"/>
  <g class="jp"><g class="bd">
    <ellipse cx="72" cy="176" rx="17" ry="8" fill="${g}" ${ed}/><ellipse cx="128" cy="176" rx="17" ry="8" fill="${g}" ${ed}/>
    <ellipse cx="30" cy="132" rx="12" ry="8" transform="rotate(-30 30 132)" fill="${g}" ${ed}/><ellipse cx="170" cy="132" rx="12" ry="8" transform="rotate(30 170 132)" fill="${g}" ${ed}/>
    <path d="${SPROUT}" fill="${g}" ${ed}/>
    <ellipse cx="128" cy="62" rx="15" ry="8" transform="rotate(25 128 62)" fill="rgba(255,255,255,.5)"/>
    <g class="eo">${eye(78)}${eye(122)}</g>
    <path class="eh" d="M66 100Q78 82 90 100M110 100Q122 82 134 100" fill="none" stroke="#1F1B4D" stroke-width="5" stroke-linecap="round"/>
    <path class="ms" d="M91 125Q100 133 109 125" fill="none" stroke="#1F1B4D" stroke-width="4.5" stroke-linecap="round"/>
    <path class="mc" d="M88 124Q94 132 100 125Q106 132 112 124" fill="none" stroke="#1F1B4D" stroke-width="4.5" stroke-linecap="round" stroke-linejoin="round"/>
    <ellipse cx="60" cy="118" rx="14" ry="8" fill="rgba(255,126,157,.5)"/><ellipse cx="140" cy="118" rx="14" ry="8" fill="rgba(255,126,157,.5)"/>
  </g>
  <g class="sp">${SPARKS.map(s => `<g fill="${s[4]}"><use href="#star" width="20" height="20"/></g>`).join('')}${HEARTS.map(() => `<path d="M0 -5c-3-6-12-3-8 4l8 8 8-8c4-7-5-10-8-4z" fill="#F06FA8"/>`).join('')}</g></g></svg>`;
}
function mochiRefs(el) {
  return { jp: $('.jp', el), bd: $('.bd', el), sh: $('.sh', el), eyes: $$('.ey', el), eo: $('.eo', el), eh: $('.eh', el), ms: $('.ms', el), mc: $('.mc', el), sp: $('.sp', el), stars: $$('.sp > g', el), hearts: $$('.sp > path', el) };
}
const attr = (el, k, v) => { if (el['_a' + k] !== v) { el.setAttribute(k, v); el['_a' + k] = v; } };
// face: 'calm' (open eyes, soft smile) or 'happy' (happy eyes, cat mouth); stretch > 1 taller; dy lifts him (design units); spark = seconds since sparkles began, or null
function drawMochi(m, { face = 'calm', stretch = 1, dy = 0, blink = 1, spark = null }) {
  const sy = stretch, sx = 1 / Math.sqrt(sy);
  attr(m.bd, 'transform', `matrix(${sx.toFixed(4)} 0 0 ${sy.toFixed(4)} ${(100 - sx * 100).toFixed(2)} ${(178 - sy * 178).toFixed(2)})`);
  attr(m.jp, 'transform', `translate(0 ${dy.toFixed(2)})`);
  attr(m.sh, 'transform', `translate(100 183) scale(${(1 + dy / 300).toFixed(3)}) translate(-100 -183)`);
  const happy = face === 'happy';
  st(m.eo, 'display', happy ? 'none' : ''); st(m.eh, 'display', happy ? '' : 'none');
  st(m.ms, 'display', happy ? 'none' : ''); st(m.mc, 'display', happy ? '' : 'none');
  m.eyes.forEach(e => attr(e, 'transform', `scale(1 ${Math.max(0.08, blink).toFixed(3)})`));
  if (!show(m.sp, spark != null && spark >= 0)) return;
  const ms = spark * 1000, k = 200 / 130;
  m.stars.forEach((e, i) => {
    const [dx, dy2, size, delay] = SPARKS[i], u = ms - delay;
    if (!show(e, u >= 0)) return;
    const tt = (u % 1100) / 1100, sc = tt < 0.3 ? tt / 0.3 * 1.2 : tt < 0.7 ? 1.2 - (tt - 0.3) / 0.4 * 0.3 : 0.9 * (1 - (tt - 0.7) / 0.3);
    const sz = size * k * Math.max(0, sc), rot = tt > 0.7 ? (tt - 0.7) / 0.3 * 60 : 0;
    attr(e, 'transform', `translate(${(100 + dx * k).toFixed(1)} ${(95 + dy2 * k).toFixed(1)}) rotate(${rot.toFixed(1)}) scale(${(sz / 20).toFixed(3)}) translate(-10 -10)`);
  });
  m.hearts.forEach((e, i) => {
    const [dx, dy2, delay] = HEARTS[i], u = ms - delay;
    if (!show(e, u >= 0)) return;
    const tt = (u % 1600) / 1600, al = tt < 0.2 ? tt / 0.2 : 1 - (tt - 0.2) / 0.8, sc = (0.6 + 0.5 * tt) * 18 / 24 * k;
    attr(e, 'transform', `translate(${(100 + dx * k).toFixed(1)} ${(95 + (dy2 - 36 * tt) * k).toFixed(1)}) scale(${sc.toFixed(3)})`);
    attr(e, 'opacity', al.toFixed(3));
  });
}

/* ---- camera on the phone: x, y and scale of the phone's top-left ---- */
function camAt(t) {
  let [x, y, s] = keys([[0, 250, 900, 0.58], [b(1.5), 250, 800, 0.58], [T_PUSH[0], 250, 800, 0.58], [T_PUSH[1], 40, 60, 1]], t, Ez.q5);
  if (t > T_PUSH[1]) { const p = 0.035 * P(t, T_PUSH[1], T_NO, Ez.lin); s = 1 + p; x = 40 - p * 500; y = 60 - p * 560; }   // a slow push towards Mochi while you breathe
  if (t > T_NO) { const p = 0.035 * (1 - P(t, T_NO, T_NO + 0.6, Ez.q5)); s = 1 + p; x = 40 - p * 500; y = 60 - p * 560; }
  y += 2300 * P(t, T_OUT, T_OUT + b(1), Ez.in);
  return { x, y, s };
}
const toStage = (lx, ly, c) => [c.x + (14 + lx) * c.s, c.y + (14 + ly) * c.s];
const breath = t => 0.5 - 0.5 * Math.cos(Math.PI * Math.max(0, t - T_PUSH[1]) / 2.2);   // 0 → 1 → 0, one slow breath in 2.2 s
function slam(el, t, a) { const u = t - a; S(el, { s: 1.07 - 0.07 * P(u, 0, 0.24, Ez.back), o: u >= 0 ? 1 : 0 }); }

function rA(t) {
  if (!show(M.sA, t < T_OUT + b(1.1))) return;
  const c = camAt(t);
  st(M.ph, 'transform', `translate3d(${c.x.toFixed(2)}px,${c.y.toFixed(2)}px,0) scale(${c.s.toFixed(5)})`);
  // hook: on screen from frame 1, leaves upward as the camera pushes in
  const out = P(t, T_PUSH[0] - 0.15, T_PUSH[0] + 0.3, Ez.in);
  if (show(M.hook, out < 1)) {
    S(M.hook, { y: -160 * out, o: 1 - out });
    slam(M.hPov, t, 0);
    M.hl.forEach((e, i) => { if (show(e, t >= HOOK_T[i])) slam(e, t, HOOK_T[i]); });
    st(M.hBar, 'transform', `scaleX(${P(t, b(1.75), b(2.25), Ez.q5).toFixed(4)})`);
  }
  // pause screen slides up over Instagram's spot, as Blob does
  const pz = P(t, T_PUSH[0] + 0.1, T_PUSH[1], Ez.expo);
  if (show(M.pause, pz > 0)) S(M.pause, { y: 260 * (1 - pz), o: P(t, T_PUSH[0] + 0.1, T_PUSH[0] + 0.3, Ez.lin) });
  show(M.home, pz < 1);
  // the app icon presses in when tapped
  S(M.igIc, { s: 1 - 0.08 * (P(t, T_TAP1 - 0.08, T_TAP1, Ez.out) - P(t, T_TAP1 + 0.05, T_TAP1 + 0.25, Ez.out)) });
  // breathing rings and Mochi
  const br = breath(t), happy = t >= T_NO;
  const g = 0.62 + 0.38 * (happy ? 1 - P(t, T_NO, T_NO + 0.5, Ez.out) * 0.2 : br);
  attr(M.r1, 'r', (280 * g).toFixed(1)); attr(M.r2, 'r', (280 * g).toFixed(1)); attr(M.r3, 'r', (224 * g).toFixed(1));
  attr(M.rs1, 'transform', `translate(482 101) scale(${(0.8 + 0.25 * br).toFixed(3)})`); attr(M.rs2, 'transform', `translate(67 392) scale(${(0.8 + 0.25 * (1 - br)).toFixed(3)})`);
  let dy = 0, sy = 1 + 0.035 * (br - 0.5);
  if (happy) {
    const u = t - T_NO;
    [dy, sy] = keys([[0, 0, 1], [0.13, 0, 0.86], [0.32, -52, 1.1], [0.47, -58, 1.0], [0.67, 0, 0.87], [0.82, 0, 1.05], [1.0, 0, 1]], u, Ez.q5);
    if (t > T_HOP2) [dy, sy] = keys([[0, 0, 1], [0.1, 0, 0.92], [0.27, -46, 1.06], [0.45, 0, 0.93], [0.6, 0, 1]], t - T_HOP2, Ez.q5);
    if (t > T_HOP2 + 0.6) sy = 1 + 0.02 * Math.sin((t - T_HOP2 - 0.6) * 2.6);
  }
  const blink = 1 - (P(t, b(6.1), b(6.1) + 0.07, Ez.lin) - P(t, b(6.1) + 0.09, b(6.1) + 0.17, Ez.lin));
  drawMochi(M.pm, { face: happy ? 'happy' : 'calm', stretch: sy, dy, blink, spark: happy ? t - T_NO - 0.12 : null });
  // countdown, then the Yes buttons (the app shows them once the countdown ends)
  let n = 3; CD_T.forEach((a, i) => { if (t >= a) n = 3 - i; });
  txt(M.cdN, `You can choose in ${n}…`);
  S(M.cd, { o: 1 - P(t, T_YES - 0.1, T_YES + 0.1, Ez.lin) });
  const yi = P(t, T_YES, T_YES + 0.4, Ez.expo), yo = P(t, T_NO + 0.05, T_NO + 0.35, Ez.in);
  if (show(M.yes, yi > 0 && yo < 1)) S(M.yes, { y: 30 * (1 - yi) + 20 * yo, o: Math.min(yi * 2, 1) * (1 - yo) });
  if (show(M.fc, yo < 1)) S(M.fc, { y: 20 * yo, o: 1 - yo });
  S(M.bY2, { s: 1 + 0.025 * P(t, T_HOVER - 0.1, T_HOVER + 0.15, Ez.out) * (1 - P(t, b(9.85), b(10.1), Ez.out)) });   // it leans in under the thumb, as if tempting
  // "No, take me back": pressed, then disabled as in the app
  const pr = P(t, T_NO - 0.07, T_NO, Ez.out) - P(t, T_NO + 0.05, T_NO + 0.25, Ez.out);
  S(M.bNo, { s: 1 - 0.035 * pr });
  st(M.bNo, 'background', mixC('#5B4BD6', '#B9ABF7', P(t, T_NO + 0.1, T_NO + 0.4, Ez.lin)));
  // title and body swap inside their masks
  const sa = P(t, T_SWAP, T_SWAP + 0.2, Ez.in), sb = P(t, T_SWAP + 0.2, T_SWAP + 0.65, Ez.expo);
  S(M.ttA, { y: -110 * sa }); S(M.ttB, { y: 110 * (1 - sb) }); S(M.tbA, { y: -130 * P(t, T_SWAP + 0.05, T_SWAP + 0.25, Ez.in) }); S(M.tbB, { y: 130 * (1 - P(t, T_SWAP + 0.27, T_SWAP + 0.72, Ez.expo)) });
  // +10 XP sticker pops beside him
  const xp = P(t, T_XP, T_XP + 0.4, Ez.back);
  if (show(M.xp, t >= T_XP)) S(M.xp, { s: Math.max(0.01, xp), r: -6, y: 2300 * P(t, T_OUT, T_OUT + b(1), Ez.in), o: P(t, T_XP, T_XP + 0.06, Ez.lin) });
  // the thumb: home screen tap, then the pause-screen hesitation
  let fp = null, fo = 0, press = 0, rip = null;
  if (t < T_PUSH[0] + 0.1) {
    const [lx, ly] = pathAt([[0, 880, 2280], [b(1.25), 760, 1640], [T_TAP1 - 0.12, M.igL[0], M.igL[1]]], t);
    fp = toStage(lx, ly, c); fo = 1 - P(t, T_TAP1 + 0.2, T_TAP1 + 0.4, Ez.lin);
    press = P(t, T_TAP1 - 0.08, T_TAP1, Ez.out) - P(t, T_TAP1 + 0.05, T_TAP1 + 0.2, Ez.out); rip = t - T_TAP1;
  } else if (t > b(8.25) && t < T_NO + 0.6) {
    const wig = t > T_HOVER && t < b(9.9) ? Math.sin((t - T_HOVER) * 26) * 10 * (1 - P(t, T_HOVER, b(9.9), Ez.lin)) : 0;   // hesitation
    const [lx, ly] = pathAt([[b(8.25), 520, 2200], [T_HOVER, M.y2L[0] - 20, M.y2L[1] + 10], [b(9.9), M.y2L[0] - 20, M.y2L[1] + 10], [T_NO - 0.12, M.noL[0], M.noL[1]]], t);
    fp = toStage(lx + wig, ly, c); fo = P(t, b(8.25), b(8.6), Ez.lin) * (1 - P(t, T_NO + 0.25, T_NO + 0.5, Ez.lin));
    press = P(t, T_NO - 0.08, T_NO, Ez.out) - P(t, T_NO + 0.05, T_NO + 0.2, Ez.out); rip = t - T_NO;
  }
  if (show(M.fg, fp && fo > 0)) S(M.fg, { x: fp[0], y: fp[1], s: 1 - 0.15 * press, o: fo });
  if (show(M.rp, fp && rip > 0 && rip < 0.45)) S(M.rp, { x: fp[0], y: fp[1], s: 1 + 1.3 * P(rip, 0, 0.45, Ez.out), o: 1 - P(rip, 0, 0.45, Ez.lin) });
}
function rD(t) {
  if (!show(M.sD, t >= T_END)) return;
  const u = t - T_END, k = P(u, 0, 0.5, Ez.back);
  S(M.em, { s: Math.max(0.01, k), y: 40 * (1 - k), o: P(u, 0, 0.08, Ez.lin) });
  drawMochi(M.emm, { face: 'happy', stretch: 1 + 0.025 * Math.sin(Math.max(0, u) * 2.6), spark: u - 0.2 });
  rise(M.eWord, t, b(15.25), null, 50, 0.55);
  rise(M.eSub, t, b(15.75), null, 30, 0.55);
  const kc = P(t, b(16.5), b(16.5) + 0.45, Ez.back); S(M.eCtaW, { y: 40 * (1 - kc), s: 0.9 + 0.1 * kc, o: P(t, b(16.5), b(16.5) + 0.1, Ez.lin) });
  rise(M.eFine, t, b(17.25), null, 24, 0.55);
  const nb = Math.max(0, Math.sin((t - b(17)) * Math.PI / BEAT)) * P(t, b(17), b(17.5), Ez.lin);   // the search glass nudges on every beat
  st(M.eMag, 'transform', `scale(${(1 + 0.12 * nb).toFixed(3)})`);
}
function render(t) { rA(t); rD(t); }
function measure() {
  $$('#stage [style*="display: none"]').forEach(e => { e.style.display = ''; e._display = undefined; });
  const g = id => document.getElementById(id);
  if (!g('pm').firstChild) { g('pm').innerHTML = mochiSVG('mp'); g('em').innerHTML = mochiSVG('me'); }
  Object.assign(M, { sA: g('sA'), ph: g('ph'), home: g('home'), pause: g('pause'), hook: g('hook'), hPov: g('hPov'), hl: [g('h1'), g('h2'), g('h3')], hBar: g('hBar'),
    r1: g('r1'), r2: g('r2'), r3: g('r3'), rs1: g('rs1'), rs2: g('rs2'), cd: g('cd'), cdN: g('cdN'), yes: g('yes'), fc: g('fc'), bY2: g('bY2'), bNo: g('bNo'),
    ttA: g('ttA'), ttB: g('ttB'), tbA: g('tbA'), tbB: g('tbB'), xp: g('xp'), fg: g('fg'), rp: g('rp'), igIc: $('#igApp .ic'),
    sD: g('sD'), em: g('em'), eWord: g('eWord'), eSub: g('eSub'), eCtaW: g('eCtaW'), eFine: g('eFine'), eMag: g('eMag') });
  M.pm = mochiRefs(g('pm')); M.emm = mochiRefs(g('em'));
  const scr = g('scr'), ctr = el => { const r = rel(el, scr); return [r.cx, r.cy]; };
  M.igL = ctr($('#igApp .ic')); M.y2L = ctr(M.bY2); M.noL = ctr(M.bNo);
  const fitW = (el, max) => { el.style.fontSize = ''; const w = el.scrollWidth; if (w > max) el.style.fontSize = (parseFloat(getComputedStyle(el).fontSize) * max / w).toFixed(1) + 'px'; };
  M.hl.forEach(e => fitW(e, 840));   // hook lines stay inside the 900 px safe width
}
