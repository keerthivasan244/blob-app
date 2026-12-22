/* One timeline for picture, sound and checks. 120 BPM: a beat is 0.5 s, a bar is 2 s. */
const BPM = 120, BEAT = 60 / BPM;
const b = n => +(n * BEAT).toFixed(4);          // beats → seconds
const W = 1080, H = 1920;
const DUR = b(48);                               // 24 s, 12 bars

const C = {
  page: '#FFFFFF', grid: '#F0F0ED', ink: '#111111', grey: '#8A8A85',
  card: '#E6E6E2', cardDeep: '#D2D2CD', signal: '#FF7A45', signalDeep: '#E8592A',
};
const GRID = { margin: 72, gutter: 24, cols: 6 };
GRID.col = (W - 2 * GRID.margin - (GRID.cols - 1) * GRID.gutter) / GRID.cols;
const colX = i => GRID.margin + i * (GRID.col + GRID.gutter);

/* Scenes */
const S = {
  meet:  [0, b(9)],
  feed:  [b(9), b(17)],
  stop:  [b(17), b(23)],
  knife: [b(23), b(27)],
  focus: [b(27), b(36)],
  end:   [b(36), DUR],
};

/* Key times */
const T = {
  drop: [b(0.5), b(1.5)],
  words: [b(2), b(2.5), b(3)],
  blink1: b(4.5),
  hop1: [b(7), b(7.8)],
  meetOut: b(8.5),
  toFeed: [b(8.6), b(9.6)],
  feedIn: [b(9), b(10)],
  steps: [10, 11, 12, 13, 14, 15, 16].map(b),     // one scroll step per beat
  stopHop: [b(17), b(18)],
  stopHit: b(18),
  noWord: b(18.5),
  stopOut: b(22.5),
  knife: [b(23.5), b(24)],
  collapse: b(24),
  sigh: b(25),
  numIn: [b(27.2), b(28)],
  sitHop: [b(28), b(29)],
  ticks: [30, 32, 34].map(b),
  focusWords: b(29),
  focusOut: b(35.5),
  numOut: [b(36), b(36.6)],
  downHop: [b(36), b(37)],
  title: b(37),
  jump: [b(38), b(39.2)],
  hopOff: [b(44), b(45)],
  endOut: b(46.5),
};
