/* Bob, drawn from the app's mascot art (MochiArt.kt): same silhouette and face proportions,
   200 × 200 design units, flattened to one signal colour for the Swiss page. */
const BODY = new Path2D('M100 34C136 34 156 60 158 92C160 116 176 130 174 152C172 172 146 178 100 178C54 178 28 172 26 152C24 130 40 116 42 92C44 60 64 34 100 34Z');

/* face: calm | worried | stern | happy | sleepy
   opts: sx, sy (squash), look [x,y] in units, blink 0..1 (1 = open), arms 0..1 (raised), lean (rad) */
function drawBob(ctx, x, y, s, o = {}) {
  const { sx = 1, sy = 1, face = 'calm', look = [0, 0], blink = 1, arms = 0, lean = 0 } = o;
  ctx.save();
  ctx.translate(x, y);
  ctx.rotate(lean);
  ctx.scale(s * sx, s * sy);
  ctx.translate(-100, -182);

  /* contact shadow: a flat grey ellipse, the page's only "depth" */
  ctx.fillStyle = 'rgba(17,17,17,0.07)';
  ctx.beginPath(); ctx.ellipse(100, 183, 70, 8, 0, 0, Math.PI * 2); ctx.fill();

  const body = C.signal;
  ctx.fillStyle = body;
  /* feet */
  ellipse(ctx, 72, 176, 18, 8, 0); ellipse(ctx, 128, 176, 18, 8, 0);
  /* arms: rest low at the sides, raise outward when braced */
  const a = arms;
  ellipse(ctx, 30 - 3 * a, 132 - 20 * a, 13 + 5 * a, 8 + 1 * a, (-30 - 30 * a) * Math.PI / 180);
  ellipse(ctx, 170 + 3 * a, 132 - 20 * a, 13 + 5 * a, 8 + 1 * a, (30 + 30 * a) * Math.PI / 180);
  ctx.fill(BODY);

  /* blush, a deeper shade of the same orange */
  ctx.fillStyle = C.signalDeep;
  ellipse(ctx, 58, 120, 13, 7, 0); ellipse(ctx, 142, 120, 13, 7, 0);

  ctx.fillStyle = C.ink; ctx.strokeStyle = C.ink; ctx.lineCap = 'round'; ctx.lineJoin = 'round';
  const [lx, ly] = look;

  /* eyes */
  if (face === 'happy') {
    ctx.lineWidth = 6;
    arc(ctx, 'M66 102Q78 82 90 102'); arc(ctx, 'M110 102Q122 82 134 102');
  } else if (face === 'sleepy') {
    ctx.lineWidth = 5.5;
    arc(ctx, 'M66 96Q78 106 90 96'); arc(ctx, 'M110 96Q122 106 134 96');
  } else {
    const ry = 14 * Math.max(0.08, blink);
    for (const ex of [78, 122]) {
      ctx.fillStyle = C.ink;
      ellipse(ctx, ex, 96, 13.5, ry, 0);
      if (blink > 0.5) {
        ctx.fillStyle = '#fff';
        ellipse(ctx, ex + 4 + lx * 0.5, 91.5 + ly * 0.5, 5, 5, 0);
        ellipse(ctx, ex - 4.5 + lx * 0.3, 101 + ly * 0.3, 2.2, 2.2, 0);
      }
    }
    ctx.fillStyle = C.ink;
  }

  /* brows */
  ctx.lineWidth = 5;
  if (face === 'worried') { arc(ctx, 'M66 76L88 68'); arc(ctx, 'M134 76L112 68'); }
  if (face === 'stern')   { arc(ctx, 'M66 70L89 78'); arc(ctx, 'M134 70L111 78'); }

  /* mouth */
  ctx.lineWidth = 4.8;
  if (face === 'calm' || face === 'sleepy') arc(ctx, 'M91 124Q100 133 109 124');
  if (face === 'worried') { ellipse(ctx, 100, 128, 6, 7.5, 0); }
  if (face === 'stern') arc(ctx, 'M90 130Q100 122 110 130');
  if (face === 'happy') {
    ctx.beginPath(); ctx.moveTo(86, 119); ctx.quadraticCurveTo(100, 146, 114, 119); ctx.closePath(); ctx.fill();
    ctx.fillStyle = '#F25C5C';
    ctx.beginPath(); ctx.ellipse(100, 131, 7, 4.5, 0, 0, Math.PI * 2); ctx.fill();
  }
  ctx.restore();
}

function ellipse(ctx, x, y, rx, ry, rot) { ctx.beginPath(); ctx.ellipse(x, y, rx, ry, rot, 0, Math.PI * 2); ctx.fill(); }
function arc(ctx, d) { ctx.stroke(new Path2D(d)); }

/* a four-point sparkle */
function sparkle(ctx, x, y, r, rot, color) {
  ctx.save(); ctx.translate(x, y); ctx.rotate(rot); ctx.fillStyle = color;
  ctx.beginPath();
  for (let i = 0; i < 4; i++) {
    const a = i * Math.PI / 2;
    ctx.lineTo(Math.cos(a) * r, Math.sin(a) * r);
    ctx.lineTo(Math.cos(a + Math.PI / 4) * r * 0.28, Math.sin(a + Math.PI / 4) * r * 0.28);
  }
  ctx.closePath(); ctx.fill(); ctx.restore();
}
