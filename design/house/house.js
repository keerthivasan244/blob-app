// Mochi's house inside the app. index.html is rendered once; this file keeps it in step with
// the app's data (window.house.set) and handles everything that happens inside the house:
// the stairs, the locker, rubbing Mochi and his eyes following your finger.
(function () {
  'use strict';
  var bridge = window.Android || { open: function (k) { console.log('open', k); }, haptic: function () {}, ready: function () {} };
  // Mochi's little sounds, played by the app (quiet, and never piled on top of each other)
  function sfx(name, vol) { try { if (bridge.sound) bridge.sound(name, vol); } catch (_) { /* no sound */ } }

  // ---- data from the app, and the house's own state ----
  var app = {
    level: 1, xpText: '', xpProgress: 0, coins: 0, name: 'Mochi', blobLabel: '', coinText: '', levelText: '',
    color: { light: '#E2C9E2', main: '#A893C5' }, hat: 'NONE',
    tasks: [], focusing: false, weather: 'sun', night: false,
    owned: {}, apps: [],
  };
  var st = { floor: 'g', leaving: null, enter: '', leave: '', lockerOpen: false, rubbed: false, lookAt: null, petted: false, jellyOn: false, fresh: {} };
  var timers = {};

  function later(key, ms, fn) { clearTimeout(timers[key]); timers[key] = setTimeout(fn, ms); }
  function set(patch) { for (var k in patch) st[k] = patch[k]; apply(); }

  // Mochi's spot on each floor: the top-left of his 130 x 130 picture. His feet are at
  // (x + 65, y + 116), and that is the point every run, jump and wobble is anchored to.
  var SPOT = { g: { x: 149, y: 588 }, f: { x: 150, y: 584 } };
  function feetOf(f) { var s = SPOT[f]; return { x: s.x + 65, y: s.y + 116 }; }

  // tell the app when Mochi sets off and when he has fully arrived (the tour waits for him)
  function moving(to) { try { if (bridge.moving) bridge.moving(to); } catch (_) { /* older app */ } }
  function settled(f) { try { if (bridge.settled) bridge.settled(f); } catch (_) { /* older app */ } }

  function move(to) {
    if (st.floor === to) return;
    if (!motion.busy) moving(to);
    var up = to === 'f';
    set({ floor: to, leaving: st.floor, enter: up ? 'enterUp' : 'enterDown', leave: up ? 'leaveDown' : 'leaveUp', lookAt: null });
    later('move', 820, function () {
      set({ leaving: null, enter: '' });
      try { if (bridge.floor) bridge.floor(to); } catch (_) { /* older app */ }
      if (!motion.busy) settled(to);
    });
  }

  // ---- what the page shows, worked out from the data ----
  var NOTE_FILLS = ['#E6E0FF', '#FFE3D2', '#DDF5E8', '#FFF1BF'];
  function R(x, h) { return [Math.round(x * 10) / 10, Math.round((330 + (h - 330) * (x - 195) / 115) * 10) / 10]; }

  function values() {
    var W = app.weather;
    var g = st.floor === 'g';
    var moving = !!st.leaving;
    var sp = SPOT[st.floor];
    var blob = { x: sp.x, y: sp.y, cx: sp.x + 65, sy: sp.y + 116, hx: sp.x + 88, hy: sp.y - 8 };
    var tint = { sun: ['#BFE3A6', '#8FCB7A', '#5FA35A'], rain: ['#9BB39A', '#77997A', '#4E7A55'], storm: ['#7F9284', '#5F7666', '#3F5E49'], night: ['#45507A', '#36406A', '#2B3A5C'] }[W] || ['#BFE3A6', '#8FCB7A', '#5FA35A'];

    // fridge notes: today's first four tasks, on the fridge door in its perspective
    var spots = [[343, 455], [361, 455], [343, 482], [361, 482]];
    var notes = app.tasks.slice(0, 4).map(function (t, i) {
      var x0 = spots[i][0], h0 = spots[i][1];
      var a = R(x0, h0), b = R(x0 + 14, h0), c = R(x0 + 14, h0 + 22), d = R(x0, h0 + 22), pin = R(x0 + 7, h0 + 2), o = R(x0 + 1.5, h0 + 5);
      var tf = 'matrix(1 ' + ((h0 - 330) / 115).toFixed(4) + ' 0 ' + ((x0 - 195) / 115).toFixed(4) + ' ' + o[0] + ' ' + o[1] + ')';
      return { pts: a + ' ' + b + ' ' + c + ' ' + d, px: pin[0], py: pin[1], tf: tf, fill: NOTE_FILLS[i], done: !!t.done, todo: !t.done };
    });

    // eyes follow a held finger
    var k = 130 / 200;
    function eyeAt(cx, cy) {
      if (!st.lookAt) return [cx, cy];
      var dx = st.lookAt.x - (blob.x + cx * k), dy = st.lookAt.y - (blob.y + cy * k);
      var dd = Math.hypot(dx, dy) || 1, m = Math.min(3.5, dd / 20);
      return [Math.round((cx + dx / dd * m) * 10) / 10, Math.round((cy + dy / dd * m * 1.2) * 10) / 10];
    }
    var l = eyeAt(73.5, 95.5), r = eyeAt(130, 95.5);
    // tall, dark oval eyes with one small glint up and to the left
    var eye = { lx: l[0], ly: l[1], rx: r[0], ry: r[1], lhx: l[0] - 2, lhy: l[1] - 4, rhx: r[0] - 2, rhy: r[1] - 4 };

    var cx = blob.x + 65, cy = blob.y + 62;
    var sparkles = [[-62, -40, 16, 0, '#FFD45E'], [54, -52, 13, 1, '#FFFFFF'], [66, 4, 18, 2, '#FFD45E'], [-70, 14, 12, 1, '#FF9EC4'], [-30, -70, 11, 2, '#FFFFFF'], [24, -78, 15, 0, '#FF9EC4'], [48, 40, 11, 1, '#FFFFFF']]
      .map(function (s) { return { x: cx + s[0] - s[2] / 2, y: cy + s[1] - s[2] / 2, s: s[2], cls: 'burst' + s[3], c: s[4] }; });
    var hearts = [[-26, -60, 0], [10, -74, 1], [40, -58, 2]].map(function (h) { return { x: cx + h[0], y: cy + h[1], cls: 'float' + h[2] }; });
    var looking = !!st.lookAt && !st.rubbed;
    var animFor = function (f) { return st.floor === f ? st.enter : st.leaving === f ? st.leave : ''; };

    return {
      ground: st.floor === 'g' || st.leaving === 'g',
      upstairs: st.floor === 'f' || st.leaving === 'f',
      groundAnim: animFor('g'),
      upAnim: animFor('f'),
      floorName: g ? 'Ground floor · study' : 'First floor · bedroom',
      level: app.level,
      xpText: app.xpText,
      levelLabel: (app.levelText || ('Level ' + app.level)) + ', ' + app.xpText,
      xpBar: Math.max(4, Math.round(104 * app.xpProgress)),
      coins: app.coins,
      coinLabel: app.coinText || (app.coins + ' coins'),
      blobLabel: app.blobLabel || (app.name + ': tap to say hi, or rub gently'),
      wSun: W === 'sun', wLive: W !== 'sun', wRain: W === 'rain', wStorm: W === 'storm', wNight: W === 'night',
      wet: W === 'rain' || W === 'storm',
      hillFar: tint[0], hillNear: tint[1], treeCol: tint[2],
      swayClass: W === 'storm' ? 'swayHard' : 'sway',
      shake: W === 'storm' ? 'shake' : '',
      day: W === 'sun' && !app.night,
      night: app.night,
      lampOn: app.focusing || app.night,
      atDesk: app.focusing && g && !moving,
      onFloor: !(app.focusing && g) && !moving,
      petted: st.petted,
      col: app.color,
      hatBeret: app.hat === 'BERET', hatFlowers: app.hat === 'FLOWERS', hatPhones: app.hat === 'PHONES', hatCrown: app.hat === 'CROWN',
      glasses: false,
      own: app.owned, glow: app.night ? app.owned : {}, fresh: st.fresh,
      hasLights: !!app.owned.lights, wallSunny: !!app.owned.sunny, wallPlain: !app.owned.sunny, hasStarRug: !!app.owned.starrug,
      blob: blob, notes: notes,
      lockerOpen: st.lockerOpen,
      doorClass: st.lockerOpen ? 'doorOpen' : '',
      shackleClass: st.lockerOpen ? 'shackleUp' : '',
      apps: app.apps.slice(0, 6),
      eye: eye, rubbed: st.rubbed, sparkles: sparkles, hearts: hearts,
      name: app.name,
      plateFont: app.name.length <= 8 ? 15 : app.name.length <= 11 ? 13 : 11,
      faceRub: st.rubbed, faceCalm: !st.rubbed, faceLook: looking, faceHappy: !st.rubbed && !looking,
      blobAnim: st.jellyOn ? '' : 'bob',
    };
  }

  // ---- keep the page in step ----
  function get(v, path) {
    var parts = path.split('.');
    for (var i = 0; i < parts.length; i++) { if (v == null) return undefined; v = v[parts[i]]; }
    return v;
  }
  var bound = [];
  function scan() {
    var all = document.querySelectorAll('[data-if],[data-text],[data-wpx],*');
    for (var i = 0; i < all.length; i++) {
      var el = all[i], b = [];
      for (var j = 0; j < el.attributes.length; j++) {
        var at = el.attributes[j];
        if (at.name === 'data-if') b.push(['if', at.value]);
        else if (at.name === 'data-text') b.push(['text', at.value]);
        else if (at.name === 'data-wpx') b.push(['wpx', at.value]);
        else if (at.name.indexOf('data-b-') === 0) b.push(['attr', at.value, at.name.slice(7)]);
      }
      if (b.length) bound.push([el, b, {}]);
    }
  }
  function apply() {
    var v = values();
    for (var i = 0; i < bound.length; i++) {
      var el = bound[i][0], bs = bound[i][1], last = bound[i][2];
      for (var j = 0; j < bs.length; j++) {
        var kind = bs[j][0], val = get(v, bs[j][1]), key = kind + (bs[j][2] || '');
        if (kind === 'if') val = !!val && !(Array.isArray(val) && !val.length);
        if (last[key] === val) continue;
        last[key] = val;
        if (kind === 'if') el.style.display = val ? '' : 'none';
        else if (kind === 'text') el.textContent = val == null ? '' : String(val);
        else if (kind === 'wpx') el.style.width = val + 'px';
        else {
          var name = bs[j][2] === 'href' ? 'href' : bs[j][2];
          if (val == null || val === '') el.removeAttribute(name); else el.setAttribute(name, String(val));
        }
      }
    }
  }

  // ---- taps ----
  var rubbedNow = false;
  function tap(action) {
    if (action === 'goUp') { sfx('tap', 0.25); return go('f'); }
    if (action === 'goDown') { sfx('tap', 0.25); return go('g'); }
    if (action === 'blobTap') {
      // Mochi himself is not a door to anywhere: a tap makes him jump for joy
      if (rubbedNow) { rubbedNow = false; return; }
      return jump();
    }
    if (action === 'unlockLocker') {
      sfx('tap', 0.25);
      if (st.lockerOpen) return bridge.open('locker');
      set({ lockerOpen: true });
      bridge.haptic('tick');
      return later('locker', 1050, function () { bridge.open('locker'); });
    }
    if (action.indexOf('open.') === 0) { sfx('tap', 0.25); return bridge.open(action.slice(5)); }
  }


  // ---- Mochi on the move: running up and down the stairs, and jumping when tapped ----
  // Every move is a list of hops between feet positions. Each hop lifts him in an arc, squashes
  // him on landing and stretches him in the air; k is his size (smaller further back), op his
  // opacity (he fades into the stair doorway).
  var motion = { busy: false, raf: 0 };
  var reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  function els() { return { run: document.getElementById('mochiRun'), sh: document.getElementById('mochiShadow') }; }
  function pose(px, py, hop, k, sx, sy, rot, op, shw) {
    var e = els(), F = feetOf(st.floor);
    if (!e.run) return;
    e.run.setAttribute('transform', 'translate(' + px.toFixed(1) + ' ' + (py - hop).toFixed(1) + ') rotate(' + rot.toFixed(1) + ') scale(' +
      (k * sx).toFixed(3) + ' ' + (k * sy).toFixed(3) + ') translate(' + (-F.x) + ' ' + (-F.y) + ')');
    var ks = k * Math.max(0.55, 1 - hop / 90), sx0 = shw ? shw.x : px, sy0 = shw ? shw.y : py;
    if (shw) ks = k * (0.6 + 0.4 * shw.o);
    e.sh.setAttribute('transform', 'translate(' + sx0.toFixed(1) + ' ' + sy0.toFixed(1) + ') scale(' + ks.toFixed(3) + ') translate(' + (-F.x) + ' ' + (-F.y) + ')');
    e.run.style.opacity = op >= 1 ? '' : op.toFixed(2);
    var so = op * (shw ? shw.o : 1);
    e.sh.style.opacity = so >= 1 ? '' : so.toFixed(2);
  }
  // While Mochi is on the ground-floor stairs, the railing is drawn again in front of him, and
  // once he passes the wall he is only seen through the doorway.
  // On the stairs Mochi is clipped at the doorway, so he disappears into it; the railing's own layer
  // is always above him, so he climbs behind it. Nothing in the room's drawing changes.
  // On the ground-floor stairs Mochi is clipped by a still wrapper round him and his shadow.
  function onStairs(on) {
    var w = document.getElementById('mochiWrap');
    if (!w) return;
    if (on) w.setAttribute('clip-path', 'url(#mochiStairClip)'); else w.removeAttribute('clip-path');
  }



  function unpose() {
    var e = els();
    if (!e.run) return;
    e.run.removeAttribute('transform'); e.sh.removeAttribute('transform');
    e.run.style.opacity = e.sh.style.opacity = '';
  }
  // hops from point to point; flat ground is split into short hops
  function hops(points) {
    var segs = [];
    for (var i = 1; i < points.length; i++) {
      var a = points[i - 1], b = points[i];
      // a step: a proper little jump, higher for a bigger rise, a touch slower going up than down
      if (b.step) { var rise = a.y - b.y; segs.push({ a: a, b: b, rise: rise, hop: 8 + Math.max(0, rise) * 0.5 + Math.max(0, -rise) * 0.12, ms: rise > 0 ? 300 + rise * 1.6 : 260 - rise * 0.9 }); continue; }
      var d = Math.hypot(b.x - a.x, b.y - a.y), n = Math.max(1, Math.round(d / (38 * Math.max(0.5, (a.k + b.k) / 2))));
      for (var j = 0; j < n; j++) {
        var lerp = function (t) { return { x: a.x + (b.x - a.x) * t, y: a.y + (b.y - a.y) * t, k: a.k + (b.k - a.k) * t, op: a.op + (b.op - a.op) * t }; };
        segs.push({ a: lerp(j / n), b: lerp((j + 1) / n), hop: 9 * Math.min(1, (a.k + b.k) / 2), ms: 185 });
      }
    }
    return segs;
  }
  function play(segs, done) {
    var total = segs.reduce(function (s, g) { return s + g.ms; }, 0), t0 = performance.now(), heard = -1;
    cancelAnimationFrame(motion.raf);
    (function frame(now) {
      var el = now - t0, i = 0, acc = 0;
      if (el >= total) { var z = segs[segs.length - 1].b; pose(z.x, z.y, 0, z.k, 1, 1, 0, z.op); return done(); }
      while (acc + segs[i].ms < el) { acc += segs[i].ms; i++; }
      // a soft pat for each hop he can be seen making: a little louder on a stair than on the floor
      if (i !== heard) {
        heard = i;
        var vis = Math.max(segs[i].a.op, segs[i].b.op);
        if (vis > 0.3) sfx('hop', segs[i].hop >= 15 ? 0.22 : 0.1);
      }
      var s = segs[i], t = (el - acc) / s.ms, e = t * t * (3 - 2 * t), arc = Math.sin(Math.PI * t);
      var dx = s.b.x - s.a.x;
      var sy = 0.9 + 0.17 * arc;
      // up a step he rises first and then moves over it; down one he moves over first, then drops,
      // so he always clears the step's edge. His shadow stays where he took off, then appears where he lands.
      var ey = s.rise > 0 ? 1 - (1 - t) * (1 - t) : s.rise < 0 ? t * t : e;
      var shw = s.rise ? (t < 0.5 ? { x: s.a.x, y: s.a.y, o: 1 - 2 * t } : { x: s.b.x, y: s.b.y, o: 2 * t - 1 }) : null;
      pose(s.a.x + dx * e, s.a.y + (s.b.y - s.a.y) * ey, s.hop * arc, s.a.k + (s.b.k - s.a.k) * e,
        1 / Math.sqrt(sy), sy, Math.max(-4, Math.min(4, dx * 0.12)), s.a.op + (s.b.op - s.a.op) * e, shw);
      motion.raf = requestAnimationFrame(frame);
    })(t0);
  }
  // the stairs on the ground floor, as feet positions: the floor in front, three steps, the doorway
  function P(xw, h, s) { return { x: 195 + xw * s, y: 330 + (h - 330) * s }; }
  function pt(p, k, op, step) { return { x: p.x, y: p.y, k: k, op: op, step: step }; }
  function groundStairs(op) {
    // the stairs in the ground floor's picture: one big step, as deep as Mochi is wide, between the
    // newel post and the left edge, with the next steps and the handrail carrying on off the left
    // edge. He keeps his size the whole way. He walks over to the floor just right of the post (his
    // left side already behind it), hops up onto the big step behind the post and the balusters,
    // then up onto the next step and out of the picture on the left. Each point's step says the
    // hop into it is a jump up a step.
    return [pt({ x: 182, y: 690 }, 1, 1), pt({ x: 146, y: 678 }, 1, 1), pt({ x: 42, y: 627 }, 1, 1, 1),
            pt({ x: -40, y: 565 }, 1, 1, 1), pt({ x: -122, y: 503 }, 1, op, 1)];
  }
  // the same way back down: each hop that was a step up is a step down
  function reversed(points) {
    var r = points.slice().reverse().map(function (p) { return pt(p, p.k, p.op, 0); });
    for (var i = 1; i < r.length; i++) r[i].step = points[points.length - i].step;
    return r;
  }
  // upstairs: the stairs come up on the left, through the doorway behind the newel post (the post
  // is drawn above him). He comes up from behind the post onto the top step, or goes down behind it.
  function upWell() {
    return [pt({ x: 2, y: 622 }, 1, 0), pt({ x: 20, y: 612 }, 1, 1, 1), pt({ x: 40, y: 602 }, 1, 1, 1)];
  }
  function upFloor() { return pt({ x: 82, y: 636 }, 1, 1); }
  function spotPt(f, op) { var F = feetOf(f); return pt(F, 1, op); }
  var upDoor = function (op) { return pt(P(-112, 520, 1.5), 0.8, op); };

  function go(to) {
    if (st.floor === to || motion.busy || st.leaving) return;
    if (reduced || app.focusing) return move(to);
    motion.busy = true;
    moving(to);
    set({ lookAt: null, rubbed: false });
    var from = st.floor;
    var done = function () { unpose(); motion.busy = false; settled(to); };
    var arrive = function () {
      move(to);
      var s0 = to === 'g' ? groundStairs(0)[groundStairs(0).length - 1] : upWell()[0];
      pose(s0.x, s0.y, 0, s0.k, 1, 1, 0, 0);
      // he only comes into view once the new floor has finished sliding in, so the railing never
      // floats over the room while the house moves
      later('arrive', 820, function () {
        if (to === 'g') {
          // down the stairs behind the balusters, round behind the post, onto the floor
          var down = reversed(groundStairs(1));
          down[0].op = 0;
          onStairs(true);
          play(hops(down.concat([spotPt('g', 1)])), function () { onStairs(false); done(); });
        } else {
          // up out of the stairwell behind the post, then a hop out onto the floor and over to the rug
          play(hops(upWell().concat([upFloor(), spotPt('f', 1)])), done);
        }
      });
    };
    if (from === 'g') {
      onStairs(true);
      play(hops([spotPt('g', 1)].concat(groundStairs(0))), function () { onStairs(false); arrive(); });
    } else {
      // over to the stairwell, then down into it behind the post
      var well = upWell().reverse();
      well.forEach(function (p, i) { p.step = i > 0 ? 1 : 0; });
      play(hops([spotPt('f', 1), upFloor()].concat(well)), arrive);
    }
  }

  // a tap: crouch, spring up with a little stretch, land with a squash, one small bounce
  function jump() {
    if (motion.busy || st.leaving || app.focusing && st.floor === 'g') return;
    motion.busy = true;
    set({ lookAt: null });
    bridge.haptic('tick');
    var F = feetOf(st.floor), t0 = performance.now(), T = 760, landed = false;
    sfx('jump', 0.38);
    cancelAnimationFrame(motion.raf);
    (function frame(now) {
      var t = Math.min(1, (now - t0) / T), hop = 0, sy = 1, u;
      if (t < 0.14) { u = t / 0.14; sy = 1 - 0.16 * Math.sin(Math.PI / 2 * u); }
      else if (t < 0.62) { u = (t - 0.14) / 0.48; hop = 46 * Math.sin(Math.PI * u); sy = 1.1 - 0.16 * u; }
      else if (t < 0.76) { u = (t - 0.62) / 0.14; sy = 1 - 0.15 * Math.sin(Math.PI * u); if (!landed) { landed = true; bridge.haptic('tick'); } }
      else { u = (t - 0.76) / 0.24; hop = 9 * Math.sin(Math.PI * u); sy = 1 + 0.04 * Math.sin(Math.PI * u); }
      pose(F.x, F.y, hop, 1, 1 / Math.sqrt(sy), sy, 0, 1);
      if (t < 1) motion.raf = requestAnimationFrame(frame); else { unpose(); motion.busy = false; }
    })(t0);
  }

  // ---- touch: press and hold anywhere empty, and Mochi's eyes follow your finger ----
  function stageScale() { var r = document.getElementById('stage').getBoundingClientRect(); return { r: r, k: r.width / 390 || 1 }; }
  function local(e) { var s = stageScale(); return { x: (e.clientX - s.r.left) / s.k, y: (e.clientY - s.r.top) / s.k }; }
  function lookHandlers(el) {
    var active = false, pend = null;
    el.addEventListener('pointerdown', function (e) {
      try { el.setPointerCapture(e.pointerId); } catch (_) { /* not supported */ }
      active = true; pend = local(e);
      later('hold', 160, function () { if (active) set({ lookAt: pend }); });
    });
    el.addEventListener('pointermove', function (e) {
      if (!active) return;
      pend = local(e);
      if (st.lookAt) set({ lookAt: pend });
    });
    var end = function () { active = false; clearTimeout(timers.hold); if (st.lookAt) set({ lookAt: null }); };
    el.addEventListener('pointerup', end);
    el.addEventListener('pointercancel', end);
  }

  // ---- touch: rubbing Mochi ----
  // Mochi is a soft jelly anchored at his feet. While a finger is on him, his body is pulled
  // toward it on a spring: the top leans and stretches after the finger, the feet stay put,
  // and he keeps his volume (taller means thinner). Quick strokes add a kick, so a fast rub
  // makes him jiggle. Let go and he wobbles back and settles. Rub for a moment and he
  // squeezes his eyes shut with joy, blushes and sparkles.
  var jelly = { x: 0, y: 0, vx: 0, vy: 0, tx: 0, ty: 0, held: false, running: false, last: 0, el: null };
  var MAX_LEAN = 10, MAX_PULL = 4;      // how far the top of Mochi can follow, in house units
  function jellyFrame(t) {
    var j = jelly;
    var dt = Math.min(0.033, (t - (j.last || t)) / 1000) || 0.016;
    j.last = t;
    // stiffer and more damped while held (follows the finger), looser once let go (wobbles)
    var k = j.held ? 260 : 190, c = j.held ? 16 : 7.5;
    var steps = 4, h = dt / steps;
    for (var i = 0; i < steps; i++) {
      j.vx += (k * (j.tx - j.x) - c * j.vx) * h;
      j.vy += (k * (j.ty - j.y) - c * j.vy) * h;
      j.x += j.vx * h;
      j.y += j.vy * h;
    }
    applyJelly();
    var still = Math.abs(j.x) + Math.abs(j.y) + Math.abs(j.vx) / 20 + Math.abs(j.vy) / 20 < 0.05;
    if (!j.held && still) {
      j.x = j.y = j.vx = j.vy = 0; applyJelly();
      j.running = false; j.last = 0;
      set({ jellyOn: false });
      return;
    }
    requestAnimationFrame(jellyFrame);
  }
  function runJelly() {
    if (jelly.running) return;
    jelly.running = true; jelly.last = 0;
    set({ jellyOn: true });
    requestAnimationFrame(jellyFrame);
  }
  function applyJelly() {
    var el = jelly.el || (jelly.el = document.getElementById('jelly'));
    if (!el) return;
    var v = SPOT[st.floor];
    // Mochi's feet, and his height, in house units (his body spans 34..178 of a 200 box drawn at 130)
    var ax = v.x + 65, ay = v.y + 178 * 0.65, H = 144 * 0.65;
    // a gentle give: even with a wobble overshooting, he never leans or stretches more than a little
    var lean = Math.max(-14, Math.min(14, jelly.x)), pull = jelly.y;
    var sy = 1 - pull / H;                               // pulled up: taller; pressed down: squashed
    sy = Math.max(0.95, Math.min(1.05, sy));
    var sx = 1 / Math.sqrt(sy);                           // keeps his volume
    var shear = lean / H;                                 // the top follows the finger, the feet stay
    var a = sx, b = 0, cc = -shear, d = sy;
    var e = ax - a * ax - cc * ay + lean * 0.12, f = ay - d * ay;
    el.setAttribute('transform', 'matrix(' + [a, b, cc, d, e, f].map(function (n) { return n.toFixed(4); }).join(' ') + ')');
  }

  var lastCoo = 0;
  function rubHandlers(el) {
    var r = null;
    el.addEventListener('pointerdown', function (e) {
      try { el.setPointerCapture(e.pointerId); } catch (_) { /* not supported */ }
      if (motion.busy) return;
      var p = local(e);
      r = { gx: p.x, gy: p.y, x: e.clientX, y: e.clientY, px: p.x, py: p.y, pt: performance.now(), dist: 0, turns: 0, dir: 0, t: Date.now() };
      rubbedNow = false;
      jelly.held = true; jelly.tx = 0; jelly.ty = 0;
      runJelly();
    });
    el.addEventListener('pointermove', function (e) {
      if (!r) return;
      var k = stageScale().k;
      var p = local(e);
      var now = performance.now();
      // the body is pulled toward the finger, softly limited so he never tears
      var dx = p.x - r.gx, dy = p.y - r.gy;
      jelly.tx = MAX_LEAN * Math.tanh(dx * 0.75 / MAX_LEAN);
      jelly.ty = MAX_PULL * Math.tanh(dy * 0.5 / MAX_PULL);
      // a quick stroke gives the jelly a little kick in the same direction
      var dtm = Math.max(8, now - r.pt);
      jelly.vx += Math.max(-35, Math.min(35, (p.x - r.px) / dtm * 1000 * 0.025));
      jelly.vy += Math.max(-15, Math.min(15, (p.y - r.py) / dtm * 1000 * 0.015));
      r.px = p.x; r.py = p.y; r.pt = now;
      runJelly();

      // counting a real rub: back-and-forth strokes for half a second
      var mx = (e.clientX - r.x) / k, my = (e.clientY - r.y) / k;
      r.dist += Math.hypot(mx, my);
      var dir = Math.abs(mx) >= Math.abs(my) ? Math.sign(mx) : 2 * Math.sign(my);
      if (dir && r.dir && dir !== r.dir) r.turns += 1;
      if (dir) r.dir = dir;
      r.x = e.clientX; r.y = e.clientY;
      if (r.dist > 200 && r.turns >= 3 && Date.now() - r.t > 450) {
        rubbedNow = true;
        r.dist = 0; r.turns = 0; r.t = Date.now();
        // a light tick you feel with each stroke, and now and then a happy coo with a little purr
        if (Date.now() - lastCoo > 2600) { lastCoo = Date.now(); sfx('rub', 0.32); bridge.haptic('purr'); }
        else bridge.haptic('stroke');
        set({ rubbed: true });
      }
      if (st.rubbed) later('rub', 1800, function () { set({ rubbed: false }); });
    });
    var end = function () {
      if (r && r.dist > 30) rubbedNow = true;
      r = null;
      jelly.held = false; jelly.tx = 0; jelly.ty = 0;
      runJelly();
      if (st.rubbed) later('rub', 1800, function () { set({ rubbed: false }); });
    };
    el.addEventListener('pointerup', end);
    el.addEventListener('pointercancel', end);
  }

  // ---- fit the 390 x 844 house to any screen ----
  // The part that matters (y 40..780) always shows whole and as large as the screen allows.
  // Narrow, tall screens get more ceiling and floor; wide screens (tablets, landscape, foldables)
  // get the house centred on a night-sky backdrop. The top bar is laid out in screen space, just
  // below the status bar, at the same size everywhere.
  var inset = { top: 24, bottom: 0 };
  function fit() {
    var w = window.innerWidth, h = window.innerHeight;
    var avail = h - inset.top - inset.bottom;
    // the whole room is shown, as painted: nothing is trimmed
    var s = Math.min(w / 390, h / 844);
    var stage = document.getElementById('stage'), hud = document.getElementById('hud');
    var tx = (w - 390 * s) / 2, ty;
    if (844 * s <= h) ty = (h - 844 * s) / 2 + Math.max(0, Math.min((h - 844 * s) / 2, (inset.top - inset.bottom) / 2));
    else ty = Math.min(0, Math.max(h - 844 * s, inset.top + avail / 2 - 410 * s));
    stage.style.transform = 'translate(' + Math.round(tx) + 'px,' + Math.round(ty) + 'px) scale(' + s + ')';
    // a few pixels either side: carry the walls and floor on; a real gap: the night-sky backdrop
    var root = document.documentElement, wide = tx > 48;
    root.classList.toggle('wide', wide);
    var fy = Math.round(ty + 652 * s);
    root.style.background = wide ? '' : 'linear-gradient(#D0AF9E 0,#D0AF9E ' + fy + 'px,#BF7F56 ' + fy + 'px,#BF7F56 100%)';
    if (hud) {
      var hw = Math.min(w, 520);
      hud.style.width = hw + 'px';
      hud.style.transform = 'translate(' + Math.round((w - hw) / 2) + 'px,' + Math.round(inset.top - 38) + 'px)';
    }
  }

  // ---- what the app can call ----
  window.house = {
    set: function (data) {
      if (typeof data === 'string') data = JSON.parse(data);
      if (data.insetTop != null || data.insetBottom != null) {
        inset.top = data.insetTop != null ? data.insetTop : inset.top;
        inset.bottom = data.insetBottom != null ? data.insetBottom : inset.bottom;
        fit();
      }
      for (var k in data) app[k] = data[k];
      apply();
    },
    // coming back to the house: close the locker again
    resume: function () { clearTimeout(timers.locker); set({ lockerOpen: false, lookAt: null }); },
    floor: function (f) { move(f); },
    // the tour: walk Mochi up or down the stairs, and find things on screen
    climb: function (f) { if (st.floor !== f) go(f); },
    // just bought: go to its floor, then a burst of sparkles round it
    celebrate: function (id, f) {
      if (st.floor !== f) go(f);
      var tries = 0;
      (function arrive() {
        // wait until the house has finished moving to that floor
        if ((st.floor !== f || st.leaving) && tries++ < 40) return later('fresh', 200, arrive);
        later('fresh', 250, function () {
          var fr = {}; fr[id] = true; set({ fresh: fr });
          sfx('jump', 0.35);
          later('fresh', 4000, function () { set({ fresh: {} }); });
        });
      })();
    },
    currentFloor: function () { return st.floor; },
    // The box the tour lights up: tight around what you see of the thing (its own drawing, not
    // its tap area), so the thing sits exactly in the middle of the box.
    rectOf: function (key) {
      var r = drawnBox(key);
      return r ? JSON.stringify({ x: r.l, y: r.t, w: r.r - r.l, h: r.b - r.t }) : '';
    },
  };

  // ---- where a thing is drawn on screen (for the tour's spotlight)
  // Each thing's drawing follows a comment in the house markup that starts with these words.
  var SECTIONS = {
    window: 'window: the live view outside (moves', jar: 'shelf: the firefly jar', mailbox: 'mailbox',
    fridge: 'fridge with task notes', desk: 'desk: lamp', piggy: 'desk: lamp', stairsUp: 'stairs up',
    locker: 'app locker', bed: 'bed: weekly dream', wardrobe: 'wardrobe on the right wall', stairsDown: 'stairs down',
  };
  // things drawn as one group inside a bigger drawing: the group that holds this paint
  var GROUP_WITH = { piggy: '[fill="url(#piggy)"]' };
  // the jar: just the jar (its own group), not the shelf under it or its soft glow
  var GROUP_ONLY = { jar: true };
  // (the railing is cut from the painted room and drawn above Mochi; its outline marker covers it)
  var ALSO = {};
  var SHAPES = 'path,rect,ellipse,circle,polygon,polyline,line,image,text';

  // what a clip-path lets through, on screen (a clipped drawing only shows inside it)
  function clipBox(el) {
    var u = null;
    for (var e = el; e && e.nodeType === 1 && e.tagName.toLowerCase() !== 'html'; e = e.parentNode) {
      var c = e.getAttribute && e.getAttribute('clip-path');
      var m = c && /url\(#([^)]+)\)/.exec(c);
      if (!m || !e.getScreenCTM) continue;
      var cp = document.getElementById(m[1]), ctm = e.getScreenCTM();
      if (!cp || !ctm) continue;
      var box = null;
      [].forEach.call(cp.children, function (k) {
        if (!k.getBBox) return;
        var b = k.getBBox();
        [[b.x, b.y], [b.x + b.width, b.y], [b.x, b.y + b.height], [b.x + b.width, b.y + b.height]].forEach(function (pt) {
          var x = ctm.a * pt[0] + ctm.c * pt[1] + ctm.e, y = ctm.b * pt[0] + ctm.d * pt[1] + ctm.f;
          box = box ? { l: Math.min(box.l, x), t: Math.min(box.t, y), r: Math.max(box.r, x), b: Math.max(box.b, y) } : { l: x, t: y, r: x, b: y };
        });
      });
      if (box) u = u ? { l: Math.max(u.l, box.l), t: Math.max(u.t, box.t), r: Math.min(u.r, box.r), b: Math.min(u.b, box.b) } : box;
    }
    return u;
  }

  function shown(el) {
    for (var e = el; e && e.nodeType === 1 && e !== document.body; e = e.parentNode) {
      var cs = getComputedStyle(e);
      if (cs.display === 'none' || cs.visibility === 'hidden' || +cs.opacity === 0) return false;
    }
    return !el.closest('defs,clipPath,mask,pattern,linearGradient,radialGradient,symbol');
  }
  function grow(u, q) {
    if (q.width * q.height < 0.5) return u;
    return u ? { l: Math.min(u.l, q.left), t: Math.min(u.t, q.top), r: Math.max(u.r, q.right), b: Math.max(u.b, q.bottom) }
      : { l: q.left, t: q.top, r: q.right, b: q.bottom };
  }
  function shapesBox(nodes, keep) {
    var u = null;
    nodes.forEach(function (n) {
      var list = n.matches && n.matches(SHAPES) ? [n] : [];
      if (n.querySelectorAll) list = list.concat([].slice.call(n.querySelectorAll(SHAPES)));
      list.forEach(function (el) {
        // glows and twinkles (sparkles, a coin dropping in) come and go around a thing
        if (!shown(el) || el.closest('.pulse,.tw,.tw2,.tw3')) return;
        // faint shadows and glints are not part of the thing's outline
        if (+getComputedStyle(el).opacity <= 0.2) return;
        var q = el.getBoundingClientRect();
        var c = clipBox(el);
        if (c) {
          var l = Math.max(q.left, c.l), t = Math.max(q.top, c.t), r = Math.min(q.right, c.r), b = Math.min(q.bottom, c.b);
          if (r <= l || b <= t) return;
          q = { left: l, top: t, right: r, bottom: b, width: r - l, height: b - t };
        }
        if (keep && !keep(q)) return;
        u = grow(u, q);
      });
    });
    return u;
  }
  function sectionNodes(prefix) {
    var w = document.createTreeWalker(document.body, NodeFilter.SHOW_COMMENT), n, out = [];
    while ((n = w.nextNode())) {
      if (n.nodeValue.trim().indexOf(prefix) !== 0) continue;
      for (var s = n.nextSibling; s && s.nodeType !== 8; s = s.nextSibling) if (s.nodeType === 1) out.push(s);
      if (out.length && shapesBox(out)) return out;
      out = [];
    }
    return out;
  }
  function screenBox() {
    return { l: 0, t: 0, r: window.innerWidth, b: window.innerHeight };
  }
  function cut(u) {
    // the whole thing, even where it runs past the edge of the screen (so it stays in the middle
    // of its box), as long as some of it is on screen
    if (!u) return null;
    var s = screenBox();
    var on = Math.min(u.r, s.r) - Math.max(u.l, s.l) > 2 && Math.min(u.b, s.b) - Math.max(u.t, s.t) > 2;
    return on ? u : null;
  }
  function drawnBox(key) {
    if (key === 'mochi') {
      // Mochi's own body, feet, arms and hat: not the shadow, sparkles or hearts around him
      var j = document.getElementById('jelly');
      return j ? cut(shapesBox([j])) : null;
    }
    if (key === 'gear' || key === 'level' || key === 'coins') {
      var el = document.querySelector({ gear: '.gear', level: '#hudLevel', coins: '#hudCoins' }[key]);
      if (!el) return null;
      var q = el.getBoundingClientRect();
      return q.width ? cut({ l: q.left, t: q.top, r: q.right, b: q.bottom }) : null;
    }
    var prefix = SECTIONS[key];
    if (!prefix) return null;
    var keep = null;
    var nodes = sectionNodes(prefix);
    if (ALSO[key]) nodes = nodes.concat(sectionNodes(ALSO[key]));
    if (GROUP_ONLY[key]) nodes = nodes.filter(function (n) { return n.tagName.toLowerCase() === 'g'; });
    if (GROUP_WITH[key]) nodes = nodes.filter(function (n) { return n.tagName.toLowerCase() === 'g' && n.querySelector(GROUP_WITH[key]); });
    return cut(shapesBox(nodes, keep));
  }

  // the wall clock shows the phone's own time, in its time zone
  function clock() {
    var d = new Date(), h = document.getElementById('clockH'), m = document.getElementById('clockM'), s = document.getElementById('clockS');
    if (h) h.setAttribute('transform', 'rotate(' + ((d.getHours() % 12) * 30 + d.getMinutes() * 0.5) + ' 285 196)');
    if (m) m.setAttribute('transform', 'rotate(' + (d.getMinutes() * 6 + d.getSeconds() * 0.1) + ' 285 196)');
    if (s) s.setAttribute('transform', 'rotate(' + d.getSeconds() * 6 + ' 285 196)');
    setTimeout(clock, 1000 - d.getMilliseconds() + 5);
  }

  function init() {
    scan();
    clock();
    // Each hot spot takes only taps on its own object: its outline (in house units, data-clip)
    // clips the button, so a tap just beside it, or on a neighbouring thing, does nothing.
    document.querySelectorAll('[data-clip]').forEach(function (el) {
      var spec = el.getAttribute('data-clip').split(':'), pts;
      if (spec[0] === 'ellipse') {
        var v = spec[1].split(',').map(Number);
        pts = [[v[0] - v[2], v[1] - v[3]], [v[0] + v[2], v[1] + v[3]]];
      } else {
        pts = spec[1].trim().split(/\s+/).map(function (pt) { return pt.split(',').map(Number); });
      }
      // the button is exactly the outline's box, and the outline clips it
      var xs = pts.map(function (q) { return q[0]; }), ys = pts.map(function (q) { return q[1]; });
      var x0 = Math.min.apply(null, xs), y0 = Math.min.apply(null, ys);
      el.style.left = x0 + 'px'; el.style.top = y0 + 'px';
      el.style.width = (Math.max.apply(null, xs) - x0) + 'px'; el.style.height = (Math.max.apply(null, ys) - y0) + 'px';
      el.style.borderRadius = '0';
      el.style.clipPath = spec[0] === 'ellipse'
        ? 'ellipse(' + v[2] + 'px ' + v[3] + 'px at ' + (v[0] - x0) + 'px ' + (v[1] - y0) + 'px)'
        : 'polygon(' + pts.map(function (q) { return (q[0] - x0) + 'px ' + (q[1] - y0) + 'px'; }).join(',') + ')';
    });
    document.querySelectorAll('[data-tap]').forEach(function (el) {
      // a tap never leaves the button focused (no glow or ring stays on the thing you tapped)
      el.addEventListener('mousedown', function (ev) { ev.preventDefault(); });
      el.addEventListener('click', function () { el.blur(); tap(el.getAttribute('data-tap')); });
    });
    document.querySelectorAll('[data-look]').forEach(lookHandlers);
    document.querySelectorAll('[data-rub]').forEach(rubHandlers);
    window.addEventListener('resize', fit);
    fit();
    apply();
    if (bridge.ready) bridge.ready();
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init); else init();
})();
