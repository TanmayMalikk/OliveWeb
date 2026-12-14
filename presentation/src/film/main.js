import gsap from 'gsap';
import './film.css';
import './scene.css';
import { createWorld } from './world.js';
import { createPhone, createWatch, createLaptop } from './devices.js';
import { buildFilm, Z0 } from './timeline.js';
import { Director } from './director.js';
import { createHud } from './hud.js';
import { initLive } from '../stage/live.js';

const params = new URLSearchParams(location.search);
const w = createWorld(document.getElementById('film'));
const world = w.cameraEl;

// warm bloom layer (light only) between key light and shadows
const bloom = document.createElement('div'); bloom.id = 'bloom';
w.env.key.after(bloom);

// ── persistent objects (created once, never re-created) ──
const add = (o) => { world.appendChild(o.el); return o; };
const user = add(createPhone({ id: 'phone-user', live: true, label: 'Daily Digest' }));
const safe = add(createPhone({ id: 'phone-safe', live: true, label: 'Olive Branch' }));
const fit = add(createPhone({ id: 'phone-fit', label: 'Olive Fitness', slices: 8 })); fit.el.classList.add('fit');
const staff = add(createPhone({ id: 'phone-staff', mark: '/brand/ic_tree_launcher_art.png', slices: 8 })); staff.el.classList.add('tree');
const admin = add(createPhone({ id: 'phone-admin', mark: '/brand/ic_tree_launcher_art.png', slices: 8 })); admin.el.classList.add('tree');
const REC = ['user_entry_tour-06', 'duo_safe_contact-08', 'user_entry_tour-07', 'duo2_user-10', 'user_entry_tour-09'];
const stills = REC.map((n, i) => add(createPhone({ id: `phone-rec${i}`, src: `/rec/stills/${n}.jpg`, label: 'Recorded screen', slices: 8 })));
const laptop = add(createLaptop({ id: 'laptop', src: '/screens/little-grove.png' }));
const watch = add(createWatch({ id: 'watch' }));
laptop.tag = Object.assign(document.createElement('div'), { className: 'dtag', textContent: 'Little Grove · web' }); laptop.el.appendChild(laptop.tag);
watch.tag = Object.assign(document.createElement('div'), { className: 'dtag', textContent: 'Wear Olive Fitness' }); watch.el.appendChild(watch.tag);

const mkDock = (parent, src, cls = '') => { const d = document.createElement('div'); d.className = `dock ${cls}`; d.innerHTML = `<img src="${src}" alt="">`; parent.appendChild(d); return d; };
const docks = {
  fit: mkDock(fit.el, '/brand/ic_fitness.svg'), news: mkDock(user.el, '/brand/ic_news.svg'),
  game: mkDock(laptop.lid, '/brand/ic_game_web.svg'), wear: mkDock(watch.el.querySelector('.case'), '/brand/ic_wear_fitness.svg', 'round'),
};
docks.all = Object.values(docks);

const logo = document.createElement('div');
logo.className = 'logo'; logo.id = 'logo';
logo.innerHTML = `<img src="/brand/welcome_olive_logo.png" alt="Olive"><i class="glint"></i>`;
world.appendChild(logo);
const logoGlint = logo.querySelector('.glint');
gsap.set(logo, { x: 0, y: -40, z: -300, xPercent: -50, yPercent: -50, rotationY: 14, autoAlpha: 0, force3D: true });
gsap.set(w.env.key, { autoAlpha: 0, scale: 0.6, x: 0 });
gsap.set([user.frontSheen, user.backSheen], { opacity: 0, xPercent: -60 });
gsap.set(user.sleep, { opacity: 1 });
[safe, fit, staff, admin, ...stills].forEach((p) => gsap.set(p.sleep, { opacity: 0 }));
watch.tag.style.top = 'calc(100% + 150px)';

[[user, 520], [safe, 520], [fit, 520], [staff, 520], [admin, 520], ...stills.map((s) => [s, 520])].forEach(([p, wd]) => w.addShadow(p.el, { width: wd, floor: 600, strength: 0.9 }));
w.addShadow(laptop.el, { width: 1300, floor: 700, strength: 0.8 });
w.addShadow(watch.el, { width: 300, floor: 300, strength: 0.8 });

// ── live devices: one genuine session per serial; serials are resolved from the bridge unless given in the URL ──
function lazyLive(canvas, serialP) {
  const bus = new EventTarget(); let real = null, want = false, blocked = false;
  const api = {
    get status() { return real ? real.status : api.none ? 'unavailable' : 'connecting'; },
    get serial() { return real?.serial; },
    get blocked() { return blocked; },
    block(v) { blocked = v; if (v) real?.setInputEnabled(false); else real?.setInputEnabled(want); },
    setInputEnabled(v) { want = !!v; real?.setInputEnabled(want && !blocked); },
    reconnect() { real?.reconnect(); },
    focus() { real?.focus(); },
    on(evt, cb) { const f = (e) => cb(e.detail); bus.addEventListener(evt, f); return () => bus.removeEventListener(evt, f); },
  };
  serialP.then((serial) => {
    if (!serial) { api.none = true; bus.dispatchEvent(new CustomEvent('status', { detail: 'unavailable' })); return; } // never mirror another device
    real = initLive(canvas, { serial: serial || undefined });
    real.on('status', (s) => bus.dispatchEvent(new CustomEvent('status', { detail: s })));
    real.setInputEnabled(want && !blocked);
  });
  return api;
}
async function pickSerials() {
  let u = params.get('user'), s = params.get('safe');
  if (u && s) return { u, s };
  try {
    const base = location.port === '8787' ? '' : '/bridge';
    const list = (await (await fetch(`${base}/api/devices`)).json()).filter((d) => d.state === 'device').map((d) => d.serial);
    u = u || (list.includes('emulator-5554') && s !== 'emulator-5554' ? 'emulator-5554' : list.find((x) => x !== s));
    s = s || list.find((x) => x !== u);
  } catch (e) { console.warn('[film] device list unavailable', e); }
  return { u, s };
}
const serials = pickSerials();
const userLive = lazyLive(user.canvas, serials.then((x) => x.u));
const safeLive = lazyLive(safe.canvas, serials.then((x) => x.s));
const track = (p, live) => live.on('status', (s) => { p.el.classList.toggle('is-live', s === 'streaming' || p._seen); if (s === 'streaming') p._seen = true;
  p.overlay.querySelector('.sub').textContent = s === 'unavailable' ? 'Live device unavailable. Start the bridge.' : s; });
track(user, userLive); track(safe, safeLive);

// Safe Contact: Olive Branch may be a secure screen (renders black in capture). If so, show the genuine recorded still, say so, never touch FLAG_SECURE.
const rec = document.createElement('img'); rec.className = 'rec'; rec.alt = ''; rec.src = '/rec/stills/duo_safe_contact-01.jpg';
const recTag = Object.assign(document.createElement('div'), { className: 'rectag', textContent: 'Recorded screen — live capture blocked by secure screen' });
safe.screen.append(rec, recTag);
const probe = document.createElement('canvas'); probe.width = probe.height = 8;
const pctx = probe.getContext('2d', { willReadFrequently: true });
let blackSince = 0;
const setRec = (v, msg) => { if (msg) recTag.textContent = msg; safe.el.classList.toggle('is-rec', v); safeLive.block(v); };
safeLive.on('status', (s) => { if (s === 'unavailable') setRec(true, 'Recorded screen — second device not connected'); });
setInterval(() => {
  if (safeLive.status !== 'streaming') { blackSince = 0; return; }
  try {
    pctx.drawImage(safe.canvas, 0, 0, 8, 8);
    const d = pctx.getImageData(0, 0, 8, 8).data; let s = 0;
    for (let i = 0; i < d.length; i += 4) s += 0.2126 * d[i] + 0.7152 * d[i + 1] + 0.0722 * d[i + 2];
    const mean = s / 64, now = performance.now();
    if (mean < 6) { blackSince ||= now; if (now - blackSince > 2000) setRec(true); }
    else { blackSince = 0; if (safe.el.classList.contains('is-rec')) setRec(false); }
  } catch { /* ignore */ }
}, 1000);

const { tl, checkpoints } = buildFilm(w, { user, safe, fit, staff, admin, stills, laptop, watch, docks, logo, logoGlint, bloom });
const devices = { user: { phone: user, live: userLive }, safe: { phone: safe, live: safeLive } };
const hud = createHud(document.body, { devices });
const director = new Director({ tl, checkpoints, devices, hud });
hud.bind(director);
tl.seek(0);

// ── presenter keys (never while Android owns the keyboard, except Esc) ──
addEventListener('keydown', (e) => {
  if (director.deviceHasKeys) {
    if (e.key === 'Escape') { e.preventDefault(); director.release(); }
    return; // everything else belongs to Android
  }
  if (e.target.closest?.('input, textarea')) return;
  const k = e.key.toLowerCase();
  const act = {
    arrowright: () => director.next(), pagedown: () => director.next(),
    arrowleft: () => director.prev(), pageup: () => director.prev(),
    ' ': () => director.togglePause(),
    d: () => director.focusDevice(),
    f: () => (document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen()).catch((err) => console.warn('[film] fullscreen', err.message)),
    escape: () => { director.release(); hud.hide(); },
    r: () => director.restart(),
    h: () => hud.toggle(),
  }[k];
  if (act) { e.preventDefault(); act(); }
});
addEventListener('pointerdown', (e) => { if (!e.target.closest('canvas')) director.release(); }, true);
let idle; addEventListener('pointermove', () => { document.body.classList.remove('idle'); clearTimeout(idle); idle = setTimeout(() => document.body.classList.add('idle'), 2500); });

if (params.has('t')) director.seek(+params.get('t'));
Object.assign(window, { film: { tl, director, w, user, safe, userLive, safeLive, gsap, Z0 } });
