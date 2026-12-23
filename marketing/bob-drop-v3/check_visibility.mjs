// Every frame: Bob and every resting sticker must sit fully inside the frame (and inside the phone screen when drawn in one);
// every readable line must sit fully inside the frame.
import { createRequire } from 'module'; const require = createRequire('/opt/node-tools/node_modules/'); const { chromium } = require('playwright');
const dir = process.argv[2], fps = 30;
const b = await chromium.launch();
const p = await b.newPage({ viewport: { width: 1080, height: 1920 }, deviceScaleFactor: 1 });
await p.goto('file://' + dir + '/index.html');
await p.waitForFunction(() => window.READY === true);
const res = await p.evaluate((fps) => {
  const bad = [], N = Math.round(window.DUR * fps), tol = 1;
  const inside = (pts) => pts.every(([x, y]) => x >= -tol && x <= 1080 + tol && y >= -tol && y <= 1920 + tol);
  for (let i = 0; i < N; i++) {
    const t = i / fps, { boxes, txt } = window.CHECK(t);
    for (const bx of boxes) {
      let ok = inside(bx.pts), why = 'frame edge';
      if (ok && bx.clip) {
        const inv = bx.clip.m.inverse();
        ok = bx.pts.every(([x, y]) => { const q = inv.transformPoint(new DOMPoint(x, y)); return q.x >= bx.clip.x - tol && q.x <= bx.clip.x + bx.clip.w + tol && q.y >= bx.clip.y - tol && q.y <= bx.clip.y + bx.clip.h + tol; });
        why = 'phone screen';
      }
      if (!ok) bad.push(`${t.toFixed(2)}s ${bx.kind} cut by ${why}`);
    }
    for (const x of txt) if (!inside([[x.x0, x.y0], [x.x1, x.y1]])) bad.push(`${t.toFixed(2)}s text "${x.text}" cut by frame edge`);
  }
  return { N, bad };
}, fps);
await b.close();
console.log(`${res.N} frames checked, ${res.bad.length} problems`);
const grp = {}; for (const l of res.bad) { const k = l.replace(/^\S+ /, ''); (grp[k] = grp[k] || []).push(l.split(' ')[0]); }
for (const [k, v] of Object.entries(grp)) console.log(`${k}: ${v.length} frames, ${v[0]} … ${v[v.length - 1]}`);
