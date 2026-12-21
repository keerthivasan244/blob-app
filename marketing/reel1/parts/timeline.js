const SW = 1080, SH = 1920;                                // vertical 9:16
const BPM = 112, BEAT = 60 / BPM, b = n => +(n * BEAT).toFixed(4);
const DUR = b(24), POSTER = b(7);
const MOTION = { enter: 0.55, stagger: 0.06, exit: 0.28 };    // Fun preset, in Blob's own palette
const MIX = { master: 1, drums: 0.9, bass: 0.85, keys: 1.25, pads: 0.8, reverb: 0.3, underVO: 0.3 };
const DUCK = [];
const HOOK_T = [b(0), b(0.75), b(1.5)];                     // the hook lines land on frame 1, then every 3/4 beat
const T_TAP1 = b(3);                                        // the thumb taps Instagram
const T_PUSH = [b(3.25), b(4.25)];                          // camera pushes into the phone, the pause screen rises
const CD_T = [b(4.25), b(5.5), b(6.75)];                    // countdown 3, 2, 1
const T_YES = b(8);                                         // the Yes buttons appear (as in the app, after the countdown)
const T_HOVER = b(9.25), T_NO = b(10.5);                    // the thumb hovers over "Yes, 2 min"… then taps "No, take me back"
const T_SWAP = b(10.75), T_XP = b(11.5), T_HOP2 = b(12.5);
const T_OUT = b(14), T_END = b(14.4);                      // phone drops away, end card
