// Mochi's house inside the app. index.html is rendered once; this file keeps it in step with
// the app's data (window.house.set) and handles everything that happens inside the house:
// the stairs, the locker, rubbing Mochi and his eyes following your finger.
(function () {
  'use strict';
  var bridge = window.Android || { open: function (k) { console.log('open', k); }, haptic: function () {}, ready: function () {} };

  // ---- data from the app, and the house's own state ----
  var app = {
    level: 1, xpText: '', xpProgress: 0, coins: 0, name: 'Mochi',
    color: { light: '#FFE2D0', main: '#FF9466' }, hat: 'NONE',
    tasks: [], focusing: false, weather: 'sun', night: false,
    owned: {}, apps: [],
  };
  var st = { floor: 'g', leaving: null, enter: '', leave: '', lockerOpen: false, rubbed: false, lookAt: null, petted: false, jellyOn: false };
  var timers = {};

  function later(key, ms, fn) { clearTimeout(timers[key]); timers[key] = setTimeout(fn, ms); }
  function set(patch) { for (var k in patch) st[k] = patch[k]; apply(); }

  function move(to) {
    if (st.floor === to) return;
    var up = to === 'f';
    set({ floor: to, leaving: st.floor, enter: up ? 'enterUp' : 'enterDown', leave: up ? 'leaveDown' : 'leaveUp', lookAt: null });
    later('move', 820, function () { set({ leaving: null, enter: '' }); });
  }

  // ---- what the page shows, worked out from the data ----
  var NOTE_FILLS = ['#E6E0FF', '#FFE3D2', '#DDF5E8', '#FFF1BF'];
  function R(x, h) { return [Math.round(x * 10) / 10, Math.round((330 + (h - 330) * (x - 195) / 115) * 10) / 10]; }

  function values() {
    var W = app.weather;
    var g = st.floor === 'g';
    var moving = !!st.leaving;
    var blob = g ? { x: 150, y: 560, cx: 215, sy: 676, hx: 238, hy: 552 } : { x: 150, y: 626, cx: 215, sy: 742, hx: 238, hy: 618 };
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
    var l = eyeAt(78, 94), r = eyeAt(122, 94);
    // big, glossy eyes: a large sparkle up top and a little one below
    var eye = { lx: l[0], ly: l[1], rx: r[0], ry: r[1], lhx: l[0] + 3.4, lhy: l[1] - 4.6, rhx: r[0] + 3.4, rhy: r[1] - 4.6,
      lsx: l[0] - 3.6, lsy: l[1] + 5.4, rsx: r[0] - 3.6, rsy: r[1] + 5.4 };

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
      levelLabel: 'Level ' + app.level + ', ' + app.xpText,
      xpBar: Math.max(4, Math.round(104 * app.xpProgress)),
      coins: app.coins,
      coinLabel: app.coins + ' coins',
      wSun: W === 'sun', wRain: W === 'rain', wStorm: W === 'storm', wNight: W === 'night',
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
      hasLights: !!app.owned.lights, wallSunny: !!app.owned.sunny, wallPlain: !app.owned.sunny, hasStarRug: !!app.owned.starrug,
      blob: blob, notes: notes,
      lockerOpen: st.lockerOpen,
      doorClass: st.lockerOpen ? 'doorOpen' : '',
      shackleClass: st.lockerOpen ? 'shackleUp' : '',
      apps: app.apps.slice(0, 6),
      eye: eye, rubbed: st.rubbed, sparkles: sparkles, hearts: hearts,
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
    if (action === 'goUp') return move('f');
    if (action === 'goDown') return move('g');
    if (action === 'blobTap') {
      // Mochi himself is not a door to anywhere: a tap just makes him happy
      if (rubbedNow) { rubbedNow = false; return; }
      bridge.haptic('tick');
      set({ rubbed: true });
      return later('rub', 1400, function () { set({ rubbed: false }); });
    }
    if (action === 'unlockLocker') {
      if (st.lockerOpen) return bridge.open('locker');
      set({ lockerOpen: true });
      bridge.haptic('tick');
      return later('locker', 1050, function () { bridge.open('locker'); });
    }
    if (action.indexOf('open.') === 0) return bridge.open(action.slice(5));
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
    var v = st.floor === 'g' ? { x: 150, y: 560 } : { x: 150, y: 626 };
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

  function rubHandlers(el) {
    var r = null;
    el.addEventListener('pointerdown', function (e) {
      try { el.setPointerCapture(e.pointerId); } catch (_) { /* not supported */ }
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
        if (!st.rubbed) bridge.haptic('rub');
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
    // up to 14px of each side wall may be trimmed on narrow screens
    var s = Math.min(w / 362, (avail + 40) / 740);
    var stage = document.getElementById('stage'), hud = document.getElementById('hud');
    var tx = (w - 390 * s) / 2, ty;
    if (844 * s <= h) ty = (h - 844 * s) / 2 + Math.max(0, Math.min((h - 844 * s) / 2, (inset.top - inset.bottom) / 2));
    else ty = Math.min(0, Math.max(h - 844 * s, inset.top + avail / 2 - 410 * s));
    stage.style.transform = 'translate(' + Math.round(tx) + 'px,' + Math.round(ty) + 'px) scale(' + s + ')';
    // a few pixels either side: carry the walls and floor on; a real gap: the night-sky backdrop
    var root = document.documentElement, wide = tx > 48;
    root.classList.toggle('wide', wide);
    var fy = Math.round(ty + 652 * s);
    root.style.background = wide ? '' : 'linear-gradient(#E3DBF8 0,#EFEAFD ' + fy + 'px,#C08A60 ' + fy + 'px,#A87048 100%)';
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
  };

  function init() {
    scan();
    document.querySelectorAll('[data-tap]').forEach(function (el) {
      el.addEventListener('click', function () { tap(el.getAttribute('data-tap')); });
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
