import gsap from 'gsap';
import { createType, reveal, conceal } from './type.js';

/**
 * The master film. ONE paused GSAP timeline, authored as continuous shots.
 * Checkpoints are labels; `hold` checkpoints are interactive pause points for a live device.
 * Every object keeps its identity for the whole film and enters/leaves the frame physically.
 * Hold poses: device rotation 0/0/0 at z=Z0 (scale 1 at dolly 2100 => canvas ~941px tall at 1080p), camera ry/rx/roll 0, nothing moving.
 */
export const Z0 = -2100;
const D = 2100;                                   // dolly at which the Z0 plane renders at scale 1
const sc = (z, d = D) => 2000 / (2000 - (d + z)); // projected scale of a world plane

export function buildFilm(w, o) {
  const { cam, env, applyCamera, syncShadows } = w;
  const tl = gsap.timeline({ paused: true, defaults: { ease: 'power2.inOut' } });
  gsap.ticker.add(() => { applyCamera(); syncShadows(); }); // every frame (seek() suppresses onUpdate)
  const checkpoints = [];
  // after the opening hold the whole film runs at K x authored time (holds are pause points, so only motion tightens)
  const K = 0.8, T0 = 22.2;
  const tm = (t) => (t <= T0 ? t : T0 + (t - T0) * K);
  const ks = (t) => (t >= T0 - 0.001 ? K : 1);
  const cp = (label, t, meta = {}) => { tl.addLabel(label, tm(t)); checkpoints.push({ label, time: tm(t), ...meta }); };
  const world = w.cameraEl;
  const { user: U, safe: S, fit: F, staff: ST, admin: A, laptop: L, watch: W, stills, docks } = o;

  // overlap ledger (dev aid): two tweens on the same property of the same object must not overlap in time
  const led = new WeakMap();
  const SKIP = new Set(['duration', 'ease', 'delay', 'stagger', 'overwrite', 'immediateRender']);
  const guard = (target, vars, t) => {
    if (!target || typeof target.length === 'number') return;
    const m = led.get(target) || {}; led.set(target, m);
    const d = vars.duration ?? 0.5;
    for (const k of Object.keys(vars)) {
      if (SKIP.has(k)) continue;
      const kk = k === 'autoAlpha' || k === 'opacity' ? 'alpha' : k;
      if (m[kk] !== undefined && t < m[kk] - 0.02) console.warn('[film] overlap', target.id || target.className || 'cam', k, t.toFixed(2), '<', m[kk].toFixed(2));
      m[kk] = Math.max(m[kk] ?? 0, t + d);
    }
  };
  const T = (t, target, vars) => { const v = { ...vars, duration: (vars.duration ?? 0.5) * ks(t) }; guard(target, v, tm(t)); return tl.to(target, v, tm(t)); };
  const RV = (t, ty, o2 = {}) => reveal(tl, tm(t), ty, { ...o2, duration: (o2.duration ?? 1.1) * ks(t), stagger: (o2.stagger ?? 0.12) * ks(t) });
  const CN = (t, ty, o2 = {}) => conceal(tl, tm(t), ty, { ...o2, duration: (o2.duration ?? 0.7) * ks(t), stagger: (o2.stagger ?? 0.06) * ks(t) });
  const C = (t, vars) => T(t, cam, vars);
  const show = (t, ...els) => els.forEach((e) => T(t, e, { autoAlpha: 1, duration: 0.001 }));
  const hide = (t, ...els) => els.forEach((e) => T(t, e, { autoAlpha: 0, duration: 0.001 }));

  // typography anchored by its projected (screen) position at a hold camera
  const TY = ({ z = Z0, sx = 0, sy = 0, camx = 0, d = D, size, cls = 't-h', lines, align = 'left', id = '', wd, alpha }) => {
    const s = sc(z, d);
    const t = createType(world, { cls, lines, x: camx + sx / s, y: sy / s, z, align, id });
    if (size) t.el.style.fontSize = `${size / s}px`;
    if (wd) t.el.style.width = `${wd / s}px`;
    if (alpha !== undefined) gsap.set(t.el, { opacity: alpha });
    return t;
  };
  const LIGHT = { '--fg': 'rgb(250,249,245)', '--fg2': 'rgba(250,249,245,0.72)', '--tag': 'rgba(250,249,245,0.66)' };
  const DARK = { '--fg': 'rgb(37,51,34)', '--fg2': 'rgba(37,51,34,0.74)', '--tag': 'rgba(37,51,34,0.72)' };
  gsap.set(w.stage, LIGHT);

  const link = (x1, y1, x2, y2, z) => {
    const el = document.createElement('div'); el.className = 'link'; world.appendChild(el);
    el.style.width = `${Math.hypot(x2 - x1, y2 - y1)}px`;
    gsap.set(el, { x: x1, y: y1 - 1, z, rotationZ: (Math.atan2(y2 - y1, x2 - x1) * 180) / Math.PI, scaleX: 0, force3D: true });
    return el;
  };
  const dockIn = (t, dock, { x = 0, y = 0, z = 26, size = 1 } = {}) => {
    T(t, dock, { autoAlpha: 1, duration: 0.5, ease: 'power1.out' });
    T(t, dock, { x, y, z, scale: size, rotationX: 0, duration: 1.9, ease: 'expo.out' });
  };
  const dockOut = (t, dock) => { T(t, dock, { autoAlpha: 0, duration: 1.0, ease: 'power1.in' }); T(t, dock, { z: 520, y: -260, duration: 1.4, ease: 'power2.in' }); };

  // ───────────── initial state (everything off-frame / hidden until its entrance) ─────────────
  const off = (x, y, z, extra = {}) => ({ x, y, z, autoAlpha: 0, force3D: true, ...extra });
  gsap.set(U.el, { x: -2600, y: 60, z: Z0 - 300, rotationY: 262, rotationX: 14, rotationZ: -18, force3D: true });
  gsap.set(S.el, off(2400, 30, Z0 - 40, { rotationY: -70 }));
  gsap.set(F.el, off(300, 0, Z0 - 90));
  gsap.set(A.el, off(-2600, -30, Z0 - 140, { rotationY: 120 }));
  gsap.set(ST.el, off(-3300, 40, Z0 - 300, { rotationY: 120 }));
  gsap.set(L.el, off(2600, -20, Z0 - 200, { scale: 0.78, rotationY: -18 }));
  gsap.set(W.el, off(1800, 700, Z0 + 120, { rotationY: 200 }));
  stills.forEach((s) => gsap.set(s.el, off(0, 0, Z0 - 4000)));
  gsap.set(docks.all, { autoAlpha: 0, z: 700, y: -900, scale: 2, rotationX: -50, force3D: true });
  gsap.set([U.tag, S.tag, F.tag, L.tag, W.tag, ...stills.map((s) => s.tag)], { opacity: 0 });
  gsap.set(o.bloom, { scale: 0.4, autoAlpha: 0 });

  cp('start', 0);

  // ───────────── A. OPENING: light finds the mark, the camera flies through it, the phone slides across the wordmark ─────────────
  T(0.4, env.key, { autoAlpha: 1, scale: 1, duration: 3.6, ease: 'sine.inOut' });
  T(0.8, o.logo, { autoAlpha: 1, y: -70, rotationY: 0, duration: 3.4, ease: 'power3.out' });
  T(2.2, o.logoGlint, { backgroundPosition: '0% 0%', duration: 2.2, ease: 'power2.inOut' });
  const word = createType(world, { cls: 't-display', lines: ['Olive'], x: 0, y: 150, z: -300, align: 'center', id: 'wordmark' });
  RV(3.0, word, { duration: 1.6 });
  o.word = word;

  C(4.6, { dolly: 900, roll: -1.2, ry: 2.5, duration: 3.4, ease: 'power2.in' });
  C(8.0, { dolly: 2100, roll: 0, ry: -3, duration: 4.6, ease: 'power3.out' });
  T(6.1, o.logo, { autoAlpha: 0, duration: 1.7, ease: 'power1.in' });
  // the wordmark does not vanish: it recedes into depth and becomes the large word the phone slides across (7-13s)
  T(4.9, word.el, { z: Z0 - 520, y: 40, scale: 4.2, duration: 3.4, ease: 'power2.inOut' });
  T(6.4, word.el, { autoAlpha: 0.15, duration: 2.0, ease: 'sine.inOut' });
  T(13.4, word.el, { autoAlpha: 0, duration: 2.2, ease: 'sine.inOut' });
  T(4.6, env.key, { x: 380, scale: 1.25, duration: 6.9, ease: 'sine.inOut' });

  // phone: enters from the left edge back-first, travelling across the (deeper) wordmark; back catches the light, turns, screen wakes
  T(5.2, U.el, { x: -120, y: 20, rotationY: 180, rotationX: 8, rotationZ: -9, duration: 5.4, ease: 'power3.out' });
  T(8.6, U.backSheen, { opacity: 1, xPercent: 60, duration: 2.6, ease: 'sine.inOut' });
  T(10.9, U.el, { rotationY: 0, rotationX: 3, rotationZ: -3, x: 120, duration: 4.4, ease: 'power3.inOut' });
  T(12.8, U.frontSheen, { opacity: 1, xPercent: 60, duration: 2.8, ease: 'sine.inOut' });
  T(13.9, U.sleep, { opacity: 0, duration: 1.4, ease: 'power1.out' });
  T(11.5, env.dusk, { autoAlpha: 1, duration: 5, ease: 'sine.inOut' });
  T(11.5, env.key, { x: 240, scale: 1.05, autoAlpha: 0.85, duration: 5, ease: 'sine.inOut' });

  // camera creep (never static) resolving into the exact hold camera
  C(12.6, { dolly: 2140, x: -24, ry: -1.2, duration: 3.0, ease: 'sine.inOut' });
  C(15.6, { dolly: 2165, x: -42, ry: 0.8, duration: 3.2, ease: 'sine.inOut' });
  C(18.8, { dolly: 2100, x: 0, ry: 0, rx: 0, roll: 0, y: 0, duration: 3.4, ease: 'power2.out' });
  T(15.4, U.el, { x: 0, y: 0, rotationX: 0, rotationZ: 0, z: Z0, duration: 5.0, ease: 'power2.inOut' });
  T(15.6, U.frontSheen, { opacity: 0, duration: 2 });

  // hero type: larger, deeper, staggered on one baseline grid; parallaxes against the creeping camera
  // hold 1: phone dead centre; one giant low-contrast word BEHIND it (partly occluded), a small kicker bottom-left
  const h1 = TY({ cls: 't-h', lines: ['ordinary'], z: Z0 - 900, sx: 0, sy: -30, size: 400, align: 'center', alpha: 0.2 });
  const h3 = TY({ cls: 't-s', lines: ['It looks like an ordinary app.', 'That is the point.'], z: Z0 - 250, sx: -900, sy: 390, size: 30, wd: 520 });
  RV(16.8, h1, { duration: 2.2 });
  RV(18.6, h3, { duration: 1.3, stagger: 0.3 });
  cp('everyday', 22.2, { hold: 'user', note: 'Everyday cover app, live (Daily Digest). Show it is an ordinary app.' });

  // ───────────── B1. COVERS: day arrives by light; phones emerge from behind the live one; icons dock; camera trucks ─────────────
  CN(22.4, h1, { duration: 1 }); CN(22.6, h3);
  // dusk -> daylight: the key light swells into a warm bloom, the day layer rises UNDER it (no grey mid-blend), key light stays
  T(22.5, o.bloom, { autoAlpha: 0.95, scale: 3.2, duration: 2.4, ease: 'power2.in' });
  T(23.3, env.day, { autoAlpha: 1, duration: 3.2, ease: 'power1.inOut' });
  T(25.0, o.bloom, { autoAlpha: 0, duration: 3.2, ease: 'power1.out' });
  T(22.5, env.key, { x: 0, scale: 1.5, duration: 5, ease: 'sine.inOut' });
  T(25.2, w.stage, { ...DARK, duration: 2.4, ease: 'sine.inOut' });

  C(22.4, { dolly: 1500, x: -150, ry: -5, y: -10, duration: 5.0, ease: 'power2.inOut' });
  C(27.4, { x: 520, ry: 4, dolly: 1380, y: 0, duration: 14.6, ease: 'sine.inOut' });
  C(42.0, { x: 60, dolly: 1300, ry: 0, duration: 6.0, ease: 'power2.out' });

  // Daily Digest (live) yields the hold pose, turns slightly to the room
  T(22.6, U.el, { x: -140, rotationY: 14, duration: 4.8, ease: 'power3.inOut' });
  T(29.4, U.el, { rotationY: 3, duration: 2.4, ease: 'power2.inOut' });
  // Olive Fitness phone emerges from behind it and separates, turned away from the lens (screen is not the subject)
  show(22.5, F.el);
  T(23.2, F.el, { x: -760, y: 10, rotationY: 48, duration: 5.0, ease: 'power3.inOut' });
  T(36, F.el, { rotationY: 40, duration: 8, ease: 'sine.inOut' });
  dockIn(28.4, docks.fit, { y: 0, size: 1.35 });
  T(30.0, F.tag, { opacity: 1, duration: 1.0 });
  dockIn(31.2, docks.news, { y: 330, size: 0.8 });
  T(32.8, U.tag, { opacity: 1, duration: 1.0 });
  // laptop (Little Grove, web) slides in from the right
  show(31.0, L.el);
  T(31.2, L.el, { x: 880, rotationY: -14, duration: 5.0, ease: 'power3.out' });
  dockIn(36.2, docks.game, { x: -440, y: -250, size: 0.75 });
  T(37.8, L.tag, { opacity: 1, duration: 1.0 });
  // watch (Wear Olive Fitness) arrives low and turns to camera
  show(36.6, W.el);
  T(36.8, W.el, { x: 280, y: 300, rotationY: -8, duration: 4.2, ease: 'power3.out' });
  dockIn(40.2, docks.wear, { size: 0.95 });
  T(41.8, W.tag, { opacity: 1, duration: 1.0 });
  T(34.0, U.el, { rotationY: -6, duration: 10, ease: 'sine.inOut' });
  T(36.4, L.el, { rotationY: -4, duration: 10, ease: 'sine.inOut' });
  T(41.2, W.el, { rotationY: 12, duration: 6, ease: 'sine.inOut' });
  cp('covers', 48, { note: 'Four covers: Olive Fitness, Daily Digest (live), Little Grove (web), Wear Olive Fitness.' });

  // ───────────── B2. PEOPLE: four real roles, devices re-form as relationships ─────────────
  T(48.4, [F.tag, L.tag, W.tag], { opacity: 0, duration: 0.8 });
  dockOut(48.5, docks.news);
  T(48.6, U.el, { x: 0, rotationY: 0, duration: 5.0, ease: 'power3.inOut' });
  T(48.8, F.el, { x: -2900, rotationY: 70, duration: 5.0, ease: 'power3.in' }); hide(54.0, F.el);
  T(49.0, L.el, { x: 2800, duration: 5.2, ease: 'power3.in' }); hide(54.4, L.el);
  T(49.4, W.el, { y: 1500, duration: 4.0, ease: 'power3.in' }); hide(53.6, W.el);
  C(48.4, { dolly: 1280, x: -180, ry: -2, duration: 7.5, ease: 'sine.inOut' });
  C(55.9, { dolly: 1230, x: -160, ry: 2, duration: 10.1, ease: 'sine.inOut' });

  show(50.0, S.el);
  T(50.0, S.el, { x: 720, rotationY: -22, duration: 5.5, ease: 'power3.out' });
  T(50.4, S.tag, { opacity: 1, duration: 1.2 });
  show(51.0, A.el);
  T(51.0, A.el, { x: -720, rotationY: 152, duration: 5.5, ease: 'power3.out' });
  show(52.4, ST.el);
  T(52.4, ST.el, { x: -1080, rotationY: 205, duration: 5.6, ease: 'power3.out' });

  const role = (txt, x, y, z = Z0) => TY({ cls: 't-k', lines: [txt], z, sx: x * sc(z, 1340), sy: y * sc(z, 1340), camx: 0, d: 1340, align: 'center' });
  const rU = role('User', 0, -545), rS = role('Safe Contact', 720, -545), rA = role('Admin', -720, -575, Z0 - 140), rST = role('Staff', -1080, -520, Z0 - 300), rT = role('Olive Tree', -900, 585, Z0 - 200);
  [rU, rS, rA, rST, rT].forEach((r) => { r.el.classList.add('role'); });
  [rU, rS, rA, rST, rT].forEach((r, i) => RV(57.0 + i * 0.55, r, { duration: 1.1 }));
  const lnkUS = link(240, 0, 505, 0, Z0 - 20);
  const lnkUA = link(-240, -10, -520, -22, Z0 - 40);
  T(60.4, lnkUS, { scaleX: 1, duration: 2.0, ease: 'power2.out' });
  T(61.6, lnkUA, { scaleX: 1, duration: 2.0, ease: 'power2.out' });
  cp('people', 66, { note: 'User / Safe Contact (Olive Branch) / Staff + Admin (Olive Tree). Links are illustrative.' });

  // ───────────── B3. SAFETY WALKTHROUGH: dusk returns; every hold has its own framing, scale and type treatment ─────────────
  [rU, rS, rA, rST, rT].forEach((r, i) => CN(66.3 + i * 0.1, r));
  T(66.4, lnkUS, { scaleX: 0, duration: 1.0, ease: 'power2.in' });
  T(66.4, lnkUA, { scaleX: 0, duration: 1.0, ease: 'power2.in' });
  T(66.8, env.day, { autoAlpha: 0, duration: 4.8, ease: 'power2.in' });          // dusk was never removed: day simply lifts off it
  T(66.8, env.key, { x: 200, scale: 1.2, duration: 5, ease: 'sine.inOut' });
  T(68.0, w.stage, { ...LIGHT, duration: 3.0, ease: 'sine.inOut' });
  T(66.5, [U.tag, S.tag], { opacity: 0, duration: 0.8 });
  // slow light drift between holds (the key light wanders; the room is never lit the same way twice)
  [[72, -260, 14], [86.4, 300, 15], [102.4, -200, 15], [118.4, 260, 15], [134.4, -300, 17], [152.4, 200, 17], [170.4, -150, 20], [190.4, 0, 12]]
    .forEach(([t, x, d]) => T(t, env.key, { x, scale: 1.1 + (x > 0 ? 0.15 : 0), duration: d, ease: 'sine.inOut' }));

  // access: phone LEFT of centre, large (970px); a single small kicker, nothing else
  C(66.6, { dolly: 1750, x: -60, ry: 3, y: -20, duration: 9.4, ease: 'sine.inOut' });
  C(76.0, { dolly: 2130, x: 380, ry: 0, y: 0, duration: 10.0, ease: 'sine.inOut' });
  T(69.0, S.el, { x: 2300, z: Z0 - 480, rotationY: -30, y: 20, duration: 8, ease: 'power2.inOut' });
  T(69.4, A.el, { x: -2300, z: Z0 - 500, y: 0, duration: 8, ease: 'power2.inOut' });
  T(69.8, ST.el, { x: -2800, z: Z0 - 520, duration: 8, ease: 'power2.inOut' });
  const aK = TY({ cls: 't-s', lines: ['Some days are harder.'], z: Z0 - 300, sx: 170, sy: 330, camx: 380, d: 2130, size: 40, wd: 560 });
  RV(81.0, aK, { duration: 1.6 });
  cp('access', 86, { hold: 'user', note: 'Double-tap the cover olive, enter the demo PIN, open Olive Branch "Your safe space".' });

  // checkin: camera sweeps right; the Safe Contact phone comes forward and sits RIGHT of centre; giant low-contrast words sit behind it
  CN(86.3, aK);
  C(86.4, { x: 1550, dolly: 1850, ry: -3, y: -30, duration: 7.0, ease: 'power2.inOut' });
  C(93.4, { x: 1350, dolly: 2070, ry: 0, y: 0, duration: 8.6, ease: 'sine.inOut' });
  T(88.0, S.el, { x: 1650, z: Z0, y: 0, rotationY: 0, duration: 11.0, ease: 'power2.inOut' });
  const ckG = TY({ cls: 't-h', lines: ['Checking in.'], z: Z0 - 1000, sx: -140, sy: 40, camx: 1350, d: 2070, size: 300, align: 'center', alpha: 0.2 });
  RV(95.5, ckG, { duration: 2.2 });
  cp('checkin', 102, { hold: 'safe', note: 'Send "Checking in. Are you safe today?" from the Safe Contact phone.' });

  // reply: wide track back past the User, then settle slightly right of centre; no words at all
  CN(102.3, ckG, { duration: 1.0 });
  C(102.4, { x: -700, dolly: 1700, ry: 4, y: 30, duration: 7.5, ease: 'power2.inOut' });
  C(109.9, { x: -160, dolly: 2110, ry: 0, y: 0, duration: 8.1, ease: 'sine.inOut' });
  cp('reply', 118, { hold: 'user', note: 'Reply to the check-in; optional in-app call.' });

  // alert: phone RIGHT, type on the left, set deep and small
  C(118.4, { x: 200, dolly: 1800, ry: -3, y: -30, duration: 7.0, ease: 'power2.inOut' });
  C(125.4, { x: -420, dolly: 2090, ry: 0, y: 0, duration: 8.6, ease: 'sine.inOut' });
  const alK = TY({ cls: 't-k', lines: ['Alert'], z: Z0 - 450, sx: -860, sy: -250, camx: -420, d: 2090, size: 22 });
  const alH = TY({ cls: 't-h', lines: ['Hold the olive', 'for two seconds.'], z: Z0 - 450, sx: -860, sy: -90, camx: -420, d: 2090, size: 84 });
  const alS = TY({ cls: 't-s', lines: ['On the cover screen. An emergency report with live location goes to the Olive Tree response team.'], z: Z0 - 450, sx: -856, sy: 120, camx: -420, d: 2090, size: 26, wd: 540 });
  const alN = TY({ cls: 't-k', lines: ['Presenter only. Never automatic.'], z: Z0 - 450, sx: -860, sy: 270, camx: -420, d: 2090, size: 17 });
  RV(127.0, alK, { duration: 1 }); RV(127.6, alH, { duration: 1.4, stagger: 0.25 });
  RV(129.6, alS, { duration: 1.2 }); RV(131.0, alN, { duration: 1 });
  cp('alert', 134, { hold: 'user', note: 'Presenter only: go to the cover (Quick exit), long-press the olive 2 s. Real flow needs a Firebase build; never contacts anyone real.' });

  // response: no live admin session. Olive Tree phones + honest words (described, not live)
  CN(134.3, alK); CN(134.4, alH); CN(134.5, alS); CN(134.6, alN);
  C(134.4, { x: -1320, dolly: 1700, ry: 3, duration: 8.5, ease: 'power2.inOut' });
  C(142.9, { dolly: 2000, ry: 0, duration: 9.1, ease: 'sine.inOut' });
  T(136.0, A.el, { x: -1580, z: Z0, rotationY: 158, duration: 9, ease: 'power2.inOut' });
  T(136.4, ST.el, { x: -2020, z: Z0 - 260, duration: 9, ease: 'power2.inOut' });
  const rsK = TY({ cls: 't-k', lines: ['Admin, Olive Tree'], z: Z0 - 200, sx: 90, sy: -270, camx: -1320, d: 2000, size: 22 });
  const rsH = TY({ cls: 't-hero', lines: ['Open the report.', 'Track live location.', 'Mark as resolved.'], z: Z0 - 200, sx: 90, sy: -80, camx: -1320, d: 2000, size: 78 });
  const rsN = TY({ cls: 't-k', lines: ['As described. Not shown live.'], z: Z0 - 200, sx: 90, sy: 190, camx: -1320, d: 2000, size: 18 });
  RV(142.0, rsK, { duration: 1 }); RV(142.8, rsH, { duration: 1.2, stagger: 0.9 }); RV(146.8, rsN, { duration: 1 });
  cp('response', 152, { note: 'No live admin session: Olive Tree phones + words as described (open report PDF, track live location, mark resolved).' });

  // exit: phone far LEFT (928px), one small kicker lower right
  CN(152.3, rsK); CN(152.4, rsH); CN(152.5, rsN);
  C(152.4, { x: 800, dolly: 1700, ry: 3, y: 40, duration: 8.0, ease: 'power2.inOut' });
  C(160.4, { x: 520, dolly: 2060, ry: 0, y: 0, duration: 9.6, ease: 'sine.inOut' });
  const exS = TY({ cls: 't-s', lines: ['Quick exit.', 'Back to the cover.'], z: Z0 - 300, sx: 120, sy: 330, camx: 520, d: 2060, size: 44, wd: 640 });
  RV(163.0, exS, { duration: 1.4, stagger: 0.3 });
  cp('exit', 170, { hold: 'user', note: 'Quick exit returns the User to the cover.' });

  // ───────────── B4. INSIDE: words and genuine stills pass BEHIND / BESIDE the live phone, always legible ─────────────
  CN(170.3, exS);
  C(170.4, { x: 0, dolly: 1900, ry: 2, duration: 8.0, ease: 'power2.inOut' });
  C(178.4, { ry: -2, dolly: 2000, duration: 12.0, ease: 'sine.inOut' });
  C(190.4, { ry: 0, dolly: 2120, duration: 9.6, ease: 'sine.inOut' });
  cp('inside', 172, { note: 'Kinetic fly-through: Notes & incidents, Safety plan, Documents, Messages, Hotlines.' });
  const flies = [
    { t: 172.2, lines: ['Notes &', 'incidents'], side: -1, y: -150, st: 0, sy: 120 },
    { t: 176.0, lines: ['Safety', 'plan'], side: 1, y: 130, st: 1, sy: -140 },
    { t: 180.0, lines: ['Documents'], side: -1, y: -30, st: 2, sy: 160 },
    { t: 184.2, lines: ['Messages'], side: 1, y: -130, st: 3, sy: 130 },
    { t: 188.0, lines: ['Hotlines'], side: -1, y: 110, st: 4, sy: -110 },
  ];
  flies.forEach(({ t, lines, side, y, st, sy }) => {
    const dur = 10;
    const ty = createType(world, { cls: 't-h', lines, x: side * 500, y, z: Z0 - 2800, align: side < 0 ? 'right' : 'left' });
    ty.el.style.fontSize = '138px'; gsap.set(ty.spans, { yPercent: 0 }); gsap.set(ty.el, { autoAlpha: 0 });
    T(t, ty.el, { z: Z0 - 450, duration: dur, ease: 'power1.inOut' });
    T(t, ty.el, { autoAlpha: 0.92, duration: 2.0, ease: 'sine.out' });
    T(t + dur - 2.6, ty.el, { autoAlpha: 0, duration: 2.4, ease: 'sine.in' });
    const ph = stills[st];
    show(t + 1.4, ph.el);
    gsap.set(ph.el, { x: -side * 1050, y: sy, z: Z0 - 3200, rotationY: side * 34, rotationZ: side * -5 });
    T(t + 1.4, ph.el, { z: Z0 + 250, rotationY: side * 16, rotationZ: 0, duration: 8.4, ease: 'power1.in' });
    T(t + 4.0, ph.tag, { opacity: 1, duration: 1.2 });
    T(t + 8.0, ph.tag, { opacity: 0, duration: 0.8 });
    hide(t + 10.0, ph.el);
  });
  const inside = TY({ cls: 't-h', lines: ['Inside'], z: Z0 - 1000, sx: 0, sy: 0, d: 2120, size: 420, align: 'center', alpha: 0.16 });
  RV(198.0, inside, { duration: 1.6 });
  cp('explore', 200, { hold: 'user', note: 'Explore the app freely: Notes, Safety plan, Documents, Messages, Hotlines.' });

  // ───────────── B5. ECOSYSTEM ─────────────
  CN(200.3, inside, { duration: 1 });
  C(200.4, { dolly: 900, x: 0, y: -30, ry: -4, duration: 11.0, ease: 'power2.inOut' });
  C(211.4, { dolly: 850, ry: 3, y: -20, duration: 8.6, ease: 'sine.inOut' });
  T(200.6, U.el, { x: -470, y: 120, rotationY: 12, duration: 7, ease: 'power3.inOut' });
  T(201.0, S.el, { x: 470, y: 120, rotationY: -12, duration: 8, ease: 'power3.inOut' });
  T(203.0, L.el, { x: 0, y: 1300, z: Z0 - 700, rotationY: 0, duration: 0.001 }); show(203.0, L.el);
  T(203.4, L.el, { y: -170, scale: 1.0, duration: 8, ease: 'power3.out' });
  T(204.0, A.el, { x: -1050, z: Z0 - 100, y: 100, rotationY: 166, duration: 8, ease: 'power3.inOut' });
  T(204.4, ST.el, { x: -1500, z: Z0 - 400, y: 60, rotationY: 194, duration: 8, ease: 'power3.inOut' });
  T(205.0, F.el, { x: 2800, y: 120, z: Z0 - 100, rotationY: -70, duration: 0.001 }); show(205.0, F.el);
  T(205.2, F.el, { x: 1050, rotationY: -34, duration: 8, ease: 'power3.out' });
  T(207.0, W.el, { x: 1900, y: 330, z: Z0, rotationY: -160, duration: 0.001 }); show(207.0, W.el);
  T(207.2, W.el, { x: 1330, rotationY: -10, duration: 7, ease: 'power3.out' });
  T(214.0, [U.tag, S.tag, F.tag, L.tag, W.tag], { opacity: 1, duration: 1.4 });
  cp('ecosystem', 220, { note: 'One family of devices, one story.' });

  // ───────────── B6. CLOSE: devices sweep past and away from the lens on clear arcs, light falls to night, the genuine mark resolves ─────────────
  T(220.3, [U.tag, S.tag, F.tag, L.tag, W.tag], { opacity: 0, duration: 0.8 });
  C(220.2, { dolly: 1300, x: 0, y: 0, ry: 0, duration: 10.0, ease: 'sine.inOut' });
  C(230.2, { dolly: 1500, duration: 9.8, ease: 'sine.inOut' });
  T(222.0, env.dusk, { autoAlpha: 0, duration: 9.0, ease: 'sine.inOut' });
  T(222.0, env.key, { autoAlpha: 0.55, scale: 1.4, x: 0, duration: 9.0, ease: 'sine.inOut' });
  const away = (el, dir, x, y, t0) => {
    T(t0, el, { x: dir * x, y, z: Z0 + 2500, rotationY: -dir * 55, duration: 5.2, ease: 'power2.in' });
    hide(t0 + 5.3, el);
  };
  away(W.el, 1, 1500, 500, 222.0); away(U.el, -1, 1600, 0, 222.3); away(S.el, 1, 1700, -100, 222.6);
  away(A.el, -1, 1900, 220, 223.0); away(L.el, 1, 2200, -420, 223.3); away(ST.el, -1, 2200, -200, 223.6); away(F.el, 1, 2000, 120, 223.9);
  T(225.0, o.logo, { z: -1650, y: -130, rotationY: 0, duration: 0.001 });
  T(228.0, o.logo, { autoAlpha: 1, z: -1050, duration: 5.0, ease: 'power2.out' });
  T(227.5, o.logoGlint, { backgroundPosition: '100% 0%', duration: 0.001 });
  T(231.0, o.logoGlint, { backgroundPosition: '0% 0%', duration: 2.4, ease: 'power2.inOut' });
  T(225.0, word.el, { z: -1050, y: 120, scale: 1, x: 0, duration: 0.001 });
  T(231.5, word.el, { autoAlpha: 1, duration: 3.0, ease: 'sine.inOut' });
  const endLine = TY({ cls: 't-s', lines: ['Safety, kept out of sight.'], z: -1050, sx: 0, sy: 0, d: 1400, size: 34, align: 'center', wd: 700 });
  gsap.set(endLine.el, { y: 290 });
  RV(234.0, endLine, { duration: 1.6 });
  cp('end', 240, { note: 'Close.' });

  return { tl, checkpoints };
}
