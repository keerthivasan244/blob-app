/* One timeline for picture, sound and checks. 120 BPM: a beat is 0.5 s, a bar is 2 s. */
const BPM = 120, BEAT = 60 / BPM;
const b = n => +(n * BEAT).toFixed(4);          // beats → seconds
const W = 1080, H = 1920;
const DUR = b(54);                               // 27 s

/* A white page and a grid, with the app's candy palette (flat fills, no gradients). */
const C = {
  page: '#FFFFFF', grid: '#F1F0F6', ink: '#1F1B4D', grey: '#8C88A8',
  card: '#E4E3EA', cardDeep: '#CFCDD8',
  bob: '#FF7A45', bobDeep: '#EC5A2C',
  plum: '#5B4BD6', lilac: '#E7E1FF', pinkWall: '#FFE4EE', wood: '#E3A872', woodDeep: '#B97A47',
  sky: '#9BDBFF', sun: '#FFD24A', mint: '#7FDDB8', pink: '#FF8FB4', blue: '#8EA6FF', blueDeep: '#6E86EA',
  green: '#47C48A', coral: '#FF6B6B', white: '#FFFFFF', yellow: '#FFD24A',
};
const CONFETTI = [C.plum, C.sun, C.pink, C.mint, C.sky, C.bob, C.blue, C.coral];

const GRID = { margin: 72, gutter: 24, cols: 6 };
GRID.col = (W - 2 * GRID.margin - (GRID.cols - 1) * GRID.gutter) / GRID.cols;
const colX = i => GRID.margin + i * (GRID.col + GRID.gutter);

/* The house: a two-floor cutaway, like the app's (bedroom upstairs, study downstairs). */
const HOUSE = { x0: 104, x1: 976, roof: 530, up: 664, mid: 1156, base: 1648 };

/* Scenes */
const S = {
  meet:   [0, b(8)],
  house:  [b(8), b(17)],
  feed:   [b(17), b(25)],
  stop:   [b(25), b(31)],
  flood:  [b(31), b(35)],
  focus:  [b(35), b(43)],
  end:    [b(43), DUR],
};

const T = {
  drop: [b(0.5), b(1.5)],
  words: [b(2), b(2.5), b(3)],
  blink1: b(4.5),
  meetOut: b(7),
  intoHouse: [b(8), b(9)],
  wallsG: b(9), wallsU: b(9.5), roof: b(10), stairs: b(10.5),
  houseWords: [b(10), b(10.5)],
  houseOut: b(16.5),
  feedSteps: [18, 19, 20, 21, 22, 23, 24].map(b),
  stopHop: [b(25), b(26)],
  stopHit: b(26),
  stopOut: b(30.5),
  knife: [b(31.5), b(32)],
  collapse: b(32),
  backHop: [b(32.5), b(33.5)],
  flood: b(33),
  focusWords: [b(35.5), b(37), b(38.5)],
  coins: [b(37.25), b(37.75), b(38.25)],
  decor: [b(39.25), b(39.75), b(40.25)],
  ticks: [b(36), b(38), b(40), b(42)],
  focusOut: b(42.75),
  toBed: [b(43), b(44)],
  bounces: [[b(44.5), b(45.5)], [b(46), b(47)], [b(47.5), b(48.5)]],
  title: b(44),
  hopOff: [b(50.5), b(51.5)],
  fold: b(51.5),
  endOut: b(51.75),
};

/* Props pop in one per half beat while the house builds: [id, time] */
const POPS = {
  windowU: b(11), bed: b(11.5), locker: b(12), calendar: b(12.5), plant: b(13),
  windowG: b(13.5), clock: b(14), desk: b(14.5), lamp: b(15), piggy: b(15.5), fridge: b(16),
};
