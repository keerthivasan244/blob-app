  /* ---- the score, written on the same beat grid as the picture ---- */
  const H = harmony([[b(0), 'D'], [b(2), 'A'], [b(3.25), 'Bm'], [b(8.25), 'G'], [b(10.5), 'D'], [b(12.5), 'A'], [b(14.5), 'G'], [b(16.5), 'D'], [b(20), 'A'], [b(22), 'D'], [DUR + 9, null]]);
  // hook: a light bouncy groove from frame 1, a mallet note per line
  H.groove(b(0), b(3), { clap: false, kv: 0.26, bv: 0.08, hv: 0.12 });
  H.chords(b(0), b(3), 0.06);
  HOOK_T.forEach((x, i) => one(x, (w, B) => { mallet(w, B, hz(PENTA[i * 2 + 1]), 0.13); }));
  one(b(1.75), (w, B) => pop(w, B, 0.07));                                     // the 47th highlight
  one(T_TAP1, (w, B) => { click(w, B, 0.12); pop(w, B, 0.06); });              // tap on Instagram
  one(T_PUSH[0], (w, B) => whoosh(w, B, 0.5, 0.1));
  sus(T_PUSH[0], T_PUSH[1] - T_PUSH[0], (w, B, off, rem) => swell(w, B, off, rem, 0.05, 6000));
  // the breath: the beat drops away, a pad and a bell, one tick per countdown number
  H.pads(T_PUSH[1], T_NO, 0.024, 1500, false);
  one(T_PUSH[1], (w, B) => { bell(w, B, hz(74), 0.07, 2.4); bass(w, B, hz(35), 1.2, 0.07); });
  CD_T.forEach((x, i) => one(x, (w, B) => { tick(w, B, i, 0.06); mallet(w, B, hz([78, 76, 74][i]), 0.06, 0.5, 0.25); }));
  range(T_PUSH[1], b(8), BEAT).forEach((x, i) => one(x + BEAT / 2, (w, B) => shaker(w, B, 0.03 * hum(i))));
  one(T_YES, (w, B) => pop(w, B, 0.05));
  // hesitation: a low pulse and rising ticks while the thumb hovers over "Yes"
  range(b(8.25), T_NO, BEAT / 2).forEach((x, i) => one(x, (w, B) => bass(w, B, hz(31), BEAT * 0.35, 0.05 + i * 0.004)));
  range(b(8.5), T_NO, BEAT / 4).forEach((x, i) => one(x, (w, B) => hat(w, B, (0.03 + i * 0.004) * hum(i), i % 2 ? 0.3 : -0.3)));
  sus(b(9.5), T_NO - b(9.5), (w, B, off, rem) => swell(w, B, off, rem, 0.07, 7000));
  // "No, take me back": the payoff, a rising arpeggio, the groove comes back
  one(T_NO, (w, B) => { click(w, B, 0.12); impact(w, B, 0.4); clap(w, B, 0.18); });
  KICKS.push(T_NO);
  [0, 1, 2, 3, 4, 5, 6].forEach(i => one(T_NO + i * BEAT / 4, (w, B) => mallet(w, B, hz(PENTA[i + 1]), 0.1, 0.5, (i % 2 ? 0.3 : -0.3))));
  one(T_SWAP, (w, B) => tone(w, B, { f: 330, f2: 760, type: 'triangle', v: 0.05, d: 0.25, send: 0.2 }));   // boing: the jump
  one(b(11.75), (w, B) => kick(w, B, 0.2));                                    // he lands
  H.groove(b(11), T_OUT, { kv: 0.28, cv: 0.16, hv: 0.12 });
  H.chords(T_NO, T_OUT, 0.06);
  H.arp(b(11), T_OUT, BEAT / 2, 0.04);
  one(T_XP, (w, B) => { [86, 90].forEach((m, i) => bell(w + i * 0.07, B, hz(m), 0.06, 1.2, i ? 0.3 : -0.3)); pop(w, B, 0.07); });
  one(T_HOP2, (w, B) => tone(w, B, { f: 380, f2: 680, type: 'triangle', v: 0.035, d: 0.2, send: 0.2 }));
  range(b(13), T_OUT, BEAT / 4).forEach((x, i) => one(x, (w, B) => snare(w, B, 0.03 + i * 0.01)));
  // end card: the phone drops, Mochi pops, the lockup lands, the groove settles for the loop
  one(T_OUT, (w, B) => whoosh(w, B, 0.45, 0.1));
  one(b(14.5), (w, B) => { pop(w, B, 0.08); mallet(w, B, hz(86), 0.11); });
  one(b(15.25), (w, B) => { kick(w, B, 0.3); CH.G.forEach((m, i) => ep(w + i * 0.007, B, hz(m), 0.09, 1.2, (i - 1.5) * 0.22)); });
  KICKS.push(b(15.25));
  one(b(15.75), (w, B) => mallet(w, B, hz(83), 0.1));
  one(b(16.5), (w, B) => { impact(w, B, 0.4); clap(w, B, 0.16); });
  KICKS.push(b(16.5));
  one(b(17.25), (w, B) => mallet(w, B, hz(90), 0.08));
  H.groove(b(17), b(23.5), { half: true, kv: 0.26, cv: 0.14, hv: 0.1 });
  H.chords(b(16.5), b(23.5), 0.06);
  H.arp(b(18), b(23.5), BEAT / 2, 0.035);
  // air: a quiet 16th-note hat layer under the hook, the payoff and the end card
  [[b(0), b(3)], [b(11), T_OUT], [b(17), b(23.5)]].forEach(([a, c]) => range(a, c, BEAT / 4).forEach((x, i) => one(x, (w, B) => hat(w, B, 0.085 * hum(i, 0.3), i % 2 ? 0.35 : -0.25))));
