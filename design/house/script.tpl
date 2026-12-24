<script type="text/x-dc" data-dc-script data-props='{"$preview":{"width":390,"height":844}}'>
class Component extends DCLogic {
  constructor(props) {
    super(props);
    this.state = {
      floor: '@@INIT_FLOOR@@',
      leaving: null,
      enter: '',
      leave: '',
      sheet: @@INIT_SHEET@@,
      shopTab: '@@INIT_TAB@@',
      night: false,
      weather: 'sun',
      lockerOpen: false,
      rubbed: false,
      lookAt: null,
      focusing: false,
      minutes: 25,
      petted: false,
      coins: 240,
      level: 3,
      owned: ['beret', 'peach'],
      color: 'peach',
      hat: 'beret',
      glasses: false,
      strength: 'gentle',
      tasks: [
        { id: 1, title: 'Chapter 3 notes', fill: '#E6E0FF', done: false },
        { id: 2, title: 'Morning walk', fill: '#DDF3E8', done: true },
        { id: 3, title: 'Reply to emails', fill: '#FFE3D2', done: true },
        { id: 4, title: 'Tidy my desk', fill: '#FFF4CC', done: false },
      ],
    };
  }
  catalog() {
    const circle = 'M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0';
    const none = 'M0 0';
    return {
      house: [
        { id: 'lights', name: 'Fairy lights', price: 80, lvl: 1, bg: '#FFF4CC', d: none, c1: '#FFD66B', d2: 'M1 9a3 3 0 1 0 6 0a3 3 0 1 0-6 0M9 13a3 3 0 1 0 6 0a3 3 0 1 0-6 0M17 9a3 3 0 1 0 6 0a3 3 0 1 0-6 0', c2: '#FFC43D', line: 'M0 5q6 5 12 3t12-3' },
        { id: 'sunny', name: 'Sunny wallpaper', price: 60, lvl: 1, bg: '#FFF7E2', d: 'M3 3h13a4 4 0 0 1 0 8H3z', c1: '#FFE7A8', d2: 'M3 11h5v10H3z', c2: '#F5BF3C', line: 'M16 7h0' },
        { id: 'starrug', name: 'Star rug', price: 90, lvl: 2, bg: '#EEE8FF', d: 'M1 16a11 5 0 1 0 22 0a11 5 0 1 0-22 0', c1: '#D9CFFB', d2: 'M12 4l2.2 4.6 5 .6-3.7 3.4 1 5L12 15l-4.5 2.6 1-5L4.8 9.2l5-.6z', c2: '#FFC43D', line: none },
        { id: 'armchair', name: 'Armchair', price: 150, lvl: 4, bg: '#E6E0FF', d: 'M4 10a3 3 0 0 1 3-3h10a3 3 0 0 1 3 3v3H4z', c1: '#8E7CF0', d2: 'M1 13a2 2 0 0 1 2-2h18a2 2 0 0 1 2 2v6H1zM3 19h3v2H3zM18 19h3v2h-3z', c2: '#5B4BD6', line: none },
        { id: 'bookshelf', name: 'Bookshelf', price: 200, lvl: 5, bg: '#FFE9DA', d: 'M3 2h18v20H3z', c1: '#C9865B', d2: 'M5 4h3v7H5zM9 5h2v6H9zM12 4h3v7h-3zM5 13h2v7H5zM8 14h3v6H8zM13 13h3v7h-3z', c2: '#FFF7E2', line: none },
        { id: 'aquarium', name: 'Aquarium', price: 320, lvl: 6, bg: '#DDF0FF', d: 'M2 5h20v15H2z', c1: '#9FD4FA', d2: 'M7 12q3-4 7 0q-4 4-7 0zM14 12l3-2v4z', c2: '#FF9466', line: none },
      ],
      mochi: [
        { id: 'glasses', name: 'Round glasses', price: 80, lvl: 1, bg: '#E6E0FF', d: none, c1: '#000', d2: none, c2: '#000', line: 'M2 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0M14 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0M10 12h4' },
        { id: 'flowers', name: 'Flower crown', price: 100, lvl: 3, bg: '#FFE0EC', d: 'M2 15q10 5 20 0v2.5q-10 5-20 0z', c1: '#4FB37E', d2: 'M2 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0M9 9a3 3 0 1 0 6 0a3 3 0 1 0-6 0M16 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0', c2: '#FF8FB1', line: none },
        { id: 'mint', name: 'Mint colour', price: 60, lvl: 1, bg: '#F7F4FF', d: circle, c1: '#5FCF95', d2: none, c2: '#000', line: none, color: { light: '#DDF7E8', main: '#5FCF95' } },
        { id: 'lilac', name: 'Lilac colour', price: 90, lvl: 2, bg: '#F7F4FF', d: circle, c1: '#A48BFA', d2: none, c2: '#000', line: none, color: { light: '#E2C9E2', main: '#A893C5' } },
        { id: 'sky', name: 'Sky colour', price: 120, lvl: 3, bg: '#F7F4FF', d: circle, c1: '#5AAEF0', d2: none, c2: '#000', line: none, color: { light: '#DDF0FF', main: '#5AAEF0' } },
        { id: 'scarf', name: 'Cosy scarf', price: 140, lvl: 4, bg: '#FFE3D2', d: 'M3 6h18v5H3z', c1: '#E5484D', d2: 'M13 11h5v10h-5z', c2: '#C93439', line: none },
        { id: 'headphones', name: 'Headphones', price: 220, lvl: 5, bg: '#E6E0FF', d: 'M2 13h5v8H2zM17 13h5v8h-5z', c1: '#5B4BD6', d2: none, c2: '#000', line: 'M4 14v-2a8 8 0 0 1 16 0v2' },
        { id: 'butter', name: 'Butter colour', price: 180, lvl: 5, bg: '#F7F4FF', d: circle, c1: '#F5BF3C', d2: none, c2: '#000', line: none, color: { light: '#FFF4CC', main: '#F5BF3C' } },
        { id: 'crown', name: 'Gold crown', price: 500, lvl: 8, bg: '#FFF4CC', d: 'M2 8l5 4 5-7 5 7 5-4-2 12H4z', c1: '#FFC43D', d2: 'M11 13a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0-3.2 0', c2: '#F06FA8', line: none },
      ],
    };
  }
  move(to, extra) {
    const st = this.state;
    if (st.floor === to) return this.setState({ ...(extra || {}) });
    const up = to === 'f';
    this.setState({ floor: to, leaving: st.floor, enter: up ? 'enterUp' : 'enterDown', leave: up ? 'leaveDown' : 'leaveUp', sheet: null, ...(extra || {}) });
    clearTimeout(this.t);
    this.t = setTimeout(() => this.setState({ leaving: null, enter: '' }), 820);
  }
  sheets() {
    const st = this.state;
    const done = st.tasks.filter((t) => t.done).length;
    const has = (id) => st.owned.includes(id);
    const strengthText = { gentle: 'Gentle · 5–15 s', firm: 'Firm · 10–20 s', strict: 'Strict · 15–30 s' }[st.strength];
    return {
      marks: { title: 'Growth marks', big: 'Level 3', sub: '214 XP · 86 XP to level 4', isMarks: true, rows: [{ k: 'At level 4', v: 'Armchair and scarf in the shop' }, { k: 'At level 5', v: 'Mochi grows bigger' }], action: 'Done' },
      jar: { title: 'Firefly jar', big: `+${35 + done * 15} XP`, sub: 'Glowing today. Each firefly is XP you earned', rows: [{ k: 'Walk-aways', v: '+20 XP' }, { k: 'Focus', v: '+15 XP' }, { k: 'Tasks', v: `+${done * 15} XP` }], action: 'Done' },
      piggy: { title: 'Piggy bank', big: `${st.coins} coins`, sub: 'Spend them on the house and on Mochi', rows: [{ k: 'Walk away from an app', v: '+5' }, { k: 'Finish a focus session', v: '+10' }, { k: 'Finish a task', v: '+3' }, { k: 'Every 5-day streak', v: '+20' }], action: 'Open the shop' },
      shop: { title: 'Shop', big: `${st.coins} coins`, sub: 'New things unlock as Mochi levels up', isShop: true, rows: [], action: 'Done' },
      plant: { title: 'Windowsill plant', big: '2 walk-aways', sub: 'A new leaf for each one today', rows: [{ k: 'Instagram', v: '1' }, { k: 'YouTube', v: '1' }, { k: 'Bud (TikTok)', v: 'Blooms in 12 min · +10 XP' }], action: 'Done' },
      hourglass: { title: 'Hourglass', big: '20 min saved', sub: 'About 10 minutes for each walk-away', rows: [{ k: 'This week', v: '2h 20m' }, { k: 'Since you met Mochi', v: '14h 40m' }], action: 'Done' },
      desk: st.focusing
        ? { title: 'Study desk', big: 'Focusing', sub: 'On “Chapter 3 notes”', isTimer: true, running: true, clock: '18:42', ringOffset: 98, ringLabel: '18 minutes 42 seconds left', rows: [{ k: 'When you finish', v: `+${st.minutes / 5 + 10} XP · +10 coins` }], action: 'End session' }
        : { title: 'Study desk', big: 'Focus with Mochi', sub: 'On “Chapter 3 notes”', isTimer: true, choosing: true, clock: `${st.minutes}:00`, ringOffset: 0, ringLabel: `${st.minutes} minute session`, rows: [{ k: 'When you finish', v: `+${st.minutes / 5 + 10} XP · +10 coins` }], action: `Start ${st.minutes} minutes` },
      candle: { title: 'Candle', big: '25 min', sub: 'Focused today, in 1 session', hasBars: true, rows: [{ k: 'This week', v: '3h 15m' }], action: 'Done' },
      fridge: { title: 'Fridge notes', big: `${done} of ${st.tasks.length} done`, sub: 'Finished notes turn into gold stars', isFridge: true, rows: [], action: 'Done' },
      calendar: { title: 'Calendar', big: '5-day streak', sub: 'A heart for every good day in a row', rows: [{ k: 'Streak bonus', v: '+20 coins today' }, { k: 'Longest streak', v: '9 days' }], action: 'Done' },
      bed: { title: "Mochi's bed", big: 'Weekly dream', sub: 'Your week, as Mochi dreamed it', hasBars: true, rows: [{ k: 'Walk-aways', v: '14' }, { k: 'Tasks done', v: '11' }, { k: 'Coins earned', v: '+148' }], action: 'Share my week' },
      locker: { title: 'App locker', big: 'Unlocked: 3 apps inside', sub: 'Mochi asks you to pause before opening these', isLocker: true, rows: [{ k: 'Instagram', v: '4 pauses · 1 walk-away' }, { k: 'YouTube', v: '2 pauses · 1 walk-away' }, { k: 'TikTok', v: '1 pause' }, { k: 'Now', v: strengthText }], action: 'Add or remove apps' },
      nightlight: { title: 'Night light', big: 'Watcher is on', sub: 'Last saw YouTube 3 min ago', rows: [{ k: 'Sees', v: 'App names only' }, { k: 'Your data', v: 'Stays on your phone' }], action: 'Done' },
      basket: { title: 'Phone basket', big: '23 opens', sub: 'Locked apps you opened today', rows: [{ k: 'Instagram', v: '12×' }, { k: 'YouTube', v: '8×' }, { k: 'TikTok', v: '3×' }], action: 'Done' },
      wardrobe: { title: 'Wardrobe', big: 'Dress up Mochi', sub: 'Only things you own. Buy more in the shop', isWardrobe: true, rows: [], action: 'Visit the shop' },
      nameplate: { title: 'Name plate', big: 'Mochi', sub: 'Your blob, since 2 December', rows: [], action: 'Rename' },
      mailbox: { title: 'Mailbox', big: 'No letters yet', sub: 'Invite a friend so your blobs can cheer each other on', rows: [], action: 'Invite a friend' },
      chair: { title: 'Spare chair', big: 'Co-focus', sub: "Soon a friend's blob can sit here and focus with you", rows: [{ k: 'Status', v: 'Coming soon' }], action: 'Done' },
      egg: { title: 'Egg', big: '5 of 30 days', sub: 'Keep a streak with a friend and it hatches a baby blob', rows: [{ k: 'Cracks so far', v: '1' }], action: 'Done' },
      toolbox: { title: 'Toolbox', big: 'Settings', sub: 'Widgets, reminders and privacy', rows: [{ k: 'Widgets', v: 'Add to home screen' }, { k: 'Focus reminders', v: 'On' }, { k: 'Weather', v: 'On · approximate' }], action: 'Done' },
      window: {
        isWeather: true,
        title: 'Window',
        sub: 'Follows the weather where you are. Preview it here',
        action: 'Done',
        ...({
          sun: { big: 'Sunny, 24°', rows: [{ k: 'Time', v: '4:12 pm' }, { k: 'Mochi says', v: 'Nice day for a walk!' }] },
          rain: { big: 'Rain, 18°', rows: [{ k: 'Time', v: '4:12 pm' }, { k: 'Mochi says', v: 'Cosy day to study inside' }] },
          storm: { big: 'Thunderstorm, 16°', rows: [{ k: 'Time', v: '4:12 pm' }, { k: 'Mochi says', v: "I'll stay close to you" }] },
          night: { big: 'Clear night, 17°', rows: [{ k: 'Time', v: '10:48 pm' }, { k: 'Mochi says', v: 'Time to wind down?' }] },
        })[st.weather],
      },
      blob: { title: 'Mochi', big: 'Happy', sub: 'You walked away twice today', rows: [{ k: 'Level', v: '3' }, { k: 'Wearing', v: [has('beret') && st.hat === 'beret' ? 'beret' : '', st.hat === 'flowers' ? 'flower crown' : '', st.glasses ? 'glasses' : ''].filter(Boolean).join(', ') || 'nothing' }], action: 'Pet Mochi' },
    };
  }
  equipPatch(id, st) {
    const it = this.catalog().mochi.find((x) => x.id === id);
    if (!it) return {};
    if (it.color) return { color: id };
    if (id === 'glasses') return { glasses: !st.glasses };
    if (id === 'flowers') return { hat: st.hat === 'flowers' ? 'none' : 'flowers' };
    return {};
  }
  buy(it) {
    const st = this.state;
    if (st.owned.includes(it.id)) return this.setState(this.equipPatch(it.id, st));
    if (it.lvl > st.level || st.coins < it.price) return;
    this.setState({ coins: st.coins - it.price, owned: [...st.owned, it.id], ...this.equipPatch(it.id, st) });
  }
  renderVals() {
    const st = this.state;
    const all = this.sheets();
    const open = {};
    Object.keys(all).forEach((k) => { open[k] = () => this.setState({ sheet: k }); });
    const empty = { title: '', big: '', sub: '', rows: [], action: '', clock: '', ringOffset: 0, ringLabel: '' };
    const s = { ...empty, ...(st.sheet ? all[st.sheet] : {}) };
    ['isWeather', 'hasBars', 'isFridge', 'isTimer', 'isWardrobe', 'isLocker', 'isShop', 'isMarks', 'choosing', 'running'].forEach((k) => { s[k] = !!s[k]; });
    const close = () => this.setState({ sheet: null, lockerOpen: false });
    const act = () => {
      if (st.sheet === 'desk') return this.move('g', { focusing: !st.focusing, sheet: null, coins: st.focusing ? st.coins + 10 : st.coins });
      if (st.sheet === 'blob') return this.setState({ petted: true, sheet: null });
      if (st.sheet === 'piggy' || st.sheet === 'wardrobe') return this.setState({ sheet: 'shop', shopTab: st.sheet === 'wardrobe' ? 'mochi' : st.shopTab });
      return close();
    };
    const has = (id) => st.owned.includes(id);

    const week = [40, 0, 25, 60, 30, 15, 25];
    const days = ['M', 'T', 'W', 'T', 'F', 'S', 'S'];
    const bars = week.map((v, i) => {
      const h = Math.max(6, Math.round((v / 60) * 86));
      return { x: i * 50 + 11, cx: i * 50 + 25, y: 94 - h, h, d: days[i], fill: i === 6 ? '#5B4BD6' : '#B9ABF7' };
    });

    // fridge notes, mapped onto the right wall in perspective
    const R = (x, h) => [Math.round(x * 10) / 10, Math.round((330 + (h - 330) * (x - 195) / 115) * 10) / 10];
    const spots = [[343, 455], [361, 455], [343, 482], [361, 482]];
    const notes = st.tasks.map((t, i) => {
      const [x0, h0] = spots[i];
      const a = R(x0, h0), b = R(x0 + 14, h0), c = R(x0 + 14, h0 + 22), d = R(x0, h0 + 22);
      const pin = R(x0 + 7, h0 + 2);
      const o = R(x0 + 1.5, h0 + 5);
      const tf = `matrix(1 ${((h0 - 330) / 115).toFixed(4)} 0 ${((x0 - 195) / 115).toFixed(4)} ${o[0]} ${o[1]})`;
      return { pts: `${a} ${b} ${c} ${d}`, px: pin[0], py: pin[1], x: a[0] - 1, y: a[1], tf, fill: t.fill, done: t.done, todo: !t.done };
    });
    const tasks = st.tasks.map((t) => ({
      ...t,
      todo: !t.done,
      toggle: () => this.setState({ coins: st.coins + (t.done ? -3 : 3), tasks: st.tasks.map((x) => (x.id === t.id ? { ...x, done: !x.done } : x)) }),
    }));

    const cat = this.catalog();
    const palette = [{ id: 'peach', label: 'Peach', light: '#FFE2D0', main: '#FF9466' }].concat(
      cat.mochi.filter((x) => x.color).map((x) => ({ id: x.id, label: x.name.replace(' colour', ''), light: x.color.light, main: x.color.main })),
    );
    const col = palette.find((c) => c.id === st.color) || palette[0];
    const colors = palette.filter((c) => has(c.id)).map((c) => ({ ...c, on: c.id === st.color, pick: () => this.setState({ color: c.id }) }));
    const wear = [
      { id: 'none', label: 'No hat', on: st.hat === 'none', pick: () => this.setState({ hat: 'none' }) },
      { id: 'beret', label: 'Beret', on: st.hat === 'beret', pick: () => this.setState({ hat: 'beret' }) },
    ];
    if (has('flowers')) wear.push({ id: 'flowers', label: 'Flower crown', on: st.hat === 'flowers', pick: () => this.setState({ hat: 'flowers' }) });
    if (has('glasses')) wear.push({ id: 'glasses', label: 'Glasses', on: st.glasses, pick: () => this.setState({ glasses: !st.glasses }) });
    wear.forEach((w) => { w.off = !w.on; });

    const shopTabs = [['house', 'House'], ['mochi', 'Mochi']].map(([id, label]) => ({ label, on: st.shopTab === id, off: st.shopTab !== id, go: () => this.setState({ shopTab: id }) }));
    const worn = (id) => (id === 'glasses' ? st.glasses : id === 'flowers' ? st.hat === 'flowers' : st.color === id);
    const shopItems = cat[st.shopTab].map((it) => {
      const owned = has(it.id);
      const locked = !owned && it.lvl > st.level;
      const short = !owned && !locked && st.coins < it.price;
      const forSale = !owned && !locked && !short;
      const ownedLabel = st.shopTab === 'house' ? 'In your house' : worn(it.id) ? 'Wearing' : 'Owned';
      const aria = locked ? `${it.name}, unlocks at level ${it.lvl}, ${it.price} coins` : owned ? `${it.name}, ${ownedLabel}` : `Buy ${it.name} for ${it.price} coins`;
      return { ...it, owned, locked, short, forSale, ownedLabel, aria, tap: () => this.buy(it) };
    });
    const strengths = [['gentle', 'Gentle', '5–15 s'], ['firm', 'Firm', '10–20 s'], ['strict', 'Strict', '15–30 s']].map(([id, label, secs]) => ({
      label, secs, on: st.strength === id, off: st.strength !== id, pick: () => this.setState({ strength: id }),
    }));
    const lengths = [15, 25, 45].map((m) => ({ label: `${m}`, on: st.minutes === m, off: st.minutes !== m, pick: () => this.setState({ minutes: m }) }));

    // weather outside the windows (in the app: the user's local forecast)
    const W = st.weather;
    const weathers = [['sun', 'Sunny'], ['rain', 'Rain'], ['storm', 'Storm'], ['night', 'Night']].map(([id, label]) => ({
      label, on: W === id, off: W !== id, pick: () => this.setState({ weather: id, night: id === 'night' }),
    }));
    const tint = { sun: ['#BFE3A6', '#8FCB7A', '#5FA35A'], rain: ['#9BB39A', '#77997A', '#4E7A55'], storm: ['#7F9284', '#5F7666', '#3F5E49'], night: ['#45507A', '#36406A', '#2B3A5C'] }[W];

    const g = st.floor === 'g';
    const moving = !!st.leaving;
    const blob = g
      ? { x: 149, y: 588, cx: 214, sy: 704, hx: 237, hy: 580 }
      : { x: 150, y: 626, cx: 215, sy: 742, hx: 238, hy: 618 };
    const animFor = (f) => (st.floor === f ? st.enter : st.leaving === f ? st.leave : '');

    // touch: press and hold anywhere empty and Mochi's eyes follow your finger
    const local = (e) => {
      const r = this.root || e.currentTarget.getBoundingClientRect();
      const k = r.width / 390 || 1;
      return { x: (e.clientX - r.left) / k, y: (e.clientY - r.top) / k };
    };
    const look = {
      down: (e) => {
        try { e.currentTarget.setPointerCapture(e.pointerId); } catch (_) { /* older webviews */ }
        this.root = e.currentTarget.getBoundingClientRect();
        this.pend = local(e);
        clearTimeout(this.hold);
        this.hold = setTimeout(() => this.setState({ lookAt: this.pend }), 160);
      },
      move: (e) => {
        if (!this.root) return;
        this.pend = local(e);
        if (this.state.lookAt) this.setState({ lookAt: this.pend });
      },
      up: () => { clearTimeout(this.hold); this.root = null; this.setState({ lookAt: null }); },
    };
    const k = 130 / 200;
    const eyeAt = (cx, cy) => {
      if (!st.lookAt) return [cx, cy];
      const dx = st.lookAt.x - (blob.x + cx * k), dy = st.lookAt.y - (blob.y + cy * k);
      const d = Math.hypot(dx, dy) || 1, m = Math.min(6, d / 14);
      return [Math.round((cx + (dx / d) * m) * 10) / 10, Math.round((cy + (dy / d) * m * 1.2) * 10) / 10];
    };
    const [lx, ly] = eyeAt(73.5, 95.5), [rx, ry] = eyeAt(130, 95.5);
    const eye = { lx, ly, rx, ry, lhx: lx - 3, lhy: ly - 6, rhx: rx - 3, rhy: ry - 6 };

    // touch: rub Mochi back and forth for a moment and he wiggles, blushes and sparkles
    const rub = {
      down: (e) => {
        try { e.currentTarget.setPointerCapture(e.pointerId); } catch (_) { /* older webviews */ }
        this.rub = { x: e.clientX, y: e.clientY, dist: 0, turns: 0, dir: 0, t: Date.now() };
        this.rubbedNow = false;
      },
      move: (e) => {
        const r = this.rub;
        if (!r) return;
        const dx = e.clientX - r.x, dy = e.clientY - r.y;
        r.dist += Math.hypot(dx, dy);
        const dir = Math.abs(dx) >= Math.abs(dy) ? Math.sign(dx) : 2 * Math.sign(dy);
        if (dir && r.dir && dir !== r.dir) r.turns += 1;
        if (dir) r.dir = dir;
        r.x = e.clientX; r.y = e.clientY;
        if (r.dist > 240 && r.turns >= 3 && Date.now() - r.t > 500) {
          this.rubbedNow = true;
          r.dist = 0; r.turns = 0; r.t = Date.now();
          clearTimeout(this.rubT);
          this.setState({ rubbed: true, sheet: null });
          this.rubT = setTimeout(() => this.setState({ rubbed: false }), 2600);
        }
      },
      up: () => {
        const r = this.rub;
        this.rub = null;
        if (r && r.dist > 30) this.rubbedNow = true;
      },
    };
    const blobTap = () => {
      if (this.rubbedNow) { this.rubbedNow = false; return; }
      open.blob();
    };
    const cx = blob.x + 65, cy = blob.y + 62;
    const sparkles = [[-62, -40, 16, 0, '#FFD45E'], [54, -52, 13, 1, '#FFFFFF'], [66, 4, 18, 2, '#FFD45E'], [-70, 14, 12, 1, '#FF9EC4'], [-30, -70, 11, 2, '#FFFFFF'], [24, -78, 15, 0, '#FF9EC4'], [48, 40, 11, 1, '#FFFFFF']]
      .map(([x, y, s, c, f]) => ({ x: cx + x - s / 2, y: cy + y - s / 2, s, cls: `burst${c}`, c: f }));
    const hearts = [[-26, -60, 0], [10, -74, 1], [40, -58, 2]].map(([x, y, c]) => ({ x: cx + x, y: cy + y, cls: `float${c}` }));
    const looking = !!st.lookAt && !st.rubbed;

    return {
      weathers,
      wSun: W === 'sun',
      wLive: W !== 'sun',
      wRain: W === 'rain',
      wStorm: W === 'storm',
      wNight: W === 'night',
      wet: W === 'rain' || W === 'storm',
      hillFar: tint[0],
      hillNear: tint[1],
      treeCol: tint[2],
      swayClass: W === 'storm' ? 'swayHard' : 'sway',
      shake: W === 'storm' ? 'shake' : '',
      lockerOpen: st.lockerOpen,
      doorClass: st.lockerOpen ? 'doorOpen' : '',
      shackleClass: st.lockerOpen ? 'shackleUp' : '',
      unlockLocker: () => {
        if (this.state.lockerOpen) return this.setState({ sheet: 'locker' });
        this.setState({ lockerOpen: true });
        clearTimeout(this.lockT);
        this.lockT = setTimeout(() => this.setState({ sheet: 'locker' }), 1050);
      },
      look,
      rub,
      blobTap,
      eye,
      rubbed: st.rubbed,
      sparkles,
      hearts,
      faceRub: st.rubbed,
      faceCalm: !st.rubbed,
      faceLook: looking,
      faceHappy: !st.rubbed && !looking,
      blobAnim: st.rubbed ? 'wiggle' : 'bob',
      ground: st.floor === 'g' || st.leaving === 'g',
      upstairs: st.floor === 'f' || st.leaving === 'f',
      groundAnim: animFor('g'),
      upAnim: animFor('f'),
      goUp: () => this.move('f'),
      goDown: () => this.move('g'),
      floorName: g ? 'Ground floor · study' : 'First floor · bedroom',
      day: W === 'sun',
      night: st.night,
      lampOn: st.focusing || st.night,
      atDesk: st.focusing && g && !moving,
      onFloor: !(st.focusing && g) && !moving,
      petted: st.petted,
      hatBeret: st.hat === 'beret',
      hatFlowers: st.hat === 'flowers',
      glasses: st.glasses,
      hasLights: has('lights'),
      wallSunny: has('sunny'),
      wallPlain: !has('sunny'),
      hasStarRug: has('starrug'),
      coins: st.coins,
      coinLabel: `${st.coins} coins: open the shop`,
      col,
      blob,
      notes,
      tasks,
      bars,
      colors,
      wear,
      shopTabs,
      shopItems,
      strengths,
      lengths,
      open,
      hasSheet: !!st.sheet,
      s,
      close,
      act,
      noSubmit: (e) => e.preventDefault(),
    };
  }
}
</script>
