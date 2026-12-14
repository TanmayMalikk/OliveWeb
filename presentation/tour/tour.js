/*
  Olive guided tour, v3: "Four days with Noor". One tap per screen, a calm narrator, subtitles beside the device.
  Monday morning   Daily Digest → Account → olive → PIN (five-try lockout, logged) → Olive Branch → Quick exit
  Monday evening   Account activity (two wrong PINs) → Settings: cover becomes Olive Fitness → Quick exit
  Tuesday          Little Grove on the web → account panel → hidden olive
  Wednesday night  Fitness Settings olive → Notes & incidents → incident → Documents → private camera (document scan, on-device OCR)
  Wednesday dawn   watch → Fitness Vitals → Nutrition: barcode photo and nutrition-label photo auto-fill the food log.  Thursday evening: Messages + call with Elise → group chat → Safe contacts →
                   Safety plan (share, consultation) → Hotlines → staff help (Priya) → Map view: directory pins, place details,
                   search + walking route, full-screen navigation, live sharing (E2E) → Elise's map
  Friday night     hold the olive 2 s → Marcus (Olive Tree admin): push → Emergency response → live map
  Saturday         Elise (Safe Contact) sees the shared plan → Priya (Staff) picks up the consultation → resolved → end

  Scripted with synthetic data. Nothing is sent anywhere: no Firebase, no Android, no people, no numbers dialled.
  Narration: clips pre-rendered offline with Kokoro-82M (audio/manifest.json, tools/make_voices.py), falling back to
  the browser voice for any line without a clip (?webvoice forces it). Started by the Begin button; a very quiet WebAudio pad underneath.
  Presenter: → / Space / PageDown / Enter press the current cue or move past a line (the emergency cue holds 2 s).
  M mutes the narrator, R restarts, F fullscreen.
  Test: ?fast (5x, silent, no Begin), ?mute, ?nobegin, ?clean, ?at=<beat> (monday, pin, home, evening, tuesday, wednesday, docs, chat, call, group, food, map,
  docs, thursday, chat, plan, support, friday, admin, saturday, staff, resolve, end).
*/
import { setScene, stageCue } from './scenes.js';
const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => Array.from(r.querySelectorAll(s));
const params = new URLSearchParams(location.search);
const SPEED = params.has('fast') ? 0.2 : 1;
const REDUCED = matchMedia('(prefers-reduced-motion: reduce)').matches;
const pendingSleeps = new Set();
const sleep = (ms) => new Promise((r) => {
  const t = setTimeout(fin, ms * SPEED);
  function fin() { clearTimeout(t); pendingSleeps.delete(fin); r(); }
  pendingSleeps.add(fin);
});
/** Any key press that has nothing to tap cuts the current pauses short, so a quiet stretch can always be skipped. */
const flushSleeps = () => Array.from(pendingSleeps).forEach((f) => f());
const setBeat = (b) => { document.body.dataset.beat = b; setScene(b); };

// ---------- Icons: Material-style line glyphs for UI chrome only (never brand marks) ----------
const P = {
  signal: '<path d="M3 20h2v-3H3zM8 20h2v-7H8zM13 20h2V9h-2zM18 20h2V4h-2z" fill="currentColor" stroke="none"/>',
  wifi: '<path d="M2.5 9a14 14 0 0 1 19 0M5.5 12.5a9.5 9.5 0 0 1 13 0M8.8 16a5 5 0 0 1 6.4 0"/><circle cx="12" cy="19.2" r="1.2" fill="currentColor"/>',
  battery: '<rect x="2.5" y="7" width="17" height="10" rx="2.5" fill="currentColor"/><path d="M21.5 10.5v3"/>',
  news: '<rect x="3.5" y="4.5" width="17" height="15" rx="2"/><path d="M7 9h10M7 12.5h10M7 16h6"/>',
  pin: '<path d="M12 21s-6.5-6.2-6.5-11.2a6.5 6.5 0 0 1 13 0C18.5 14.8 12 21 12 21Z"/><circle cx="12" cy="9.8" r="2.3"/>',
  pin2: '<path d="M9 4h6l-1 5 3 3v2H7v-2l3-3-1-5ZM12 14v6"/>',
  globe: '<circle cx="12" cy="12" r="8.5"/><path d="M3.5 12h17M12 3.5c2.5 2.5 3.5 5.5 3.5 8.5s-1 6-3.5 8.5c-2.5-2.5-3.5-5.5-3.5-8.5s1-6 3.5-8.5Z"/>',
  refresh: '<path d="M19.5 12a7.5 7.5 0 1 1-2.2-5.3"/><path d="M19.5 4v4.5H15"/>',
  search: '<circle cx="10.5" cy="10.5" r="6"/><path d="m15 15 5 5"/>',
  edit: '<path d="M4 20h4L19 9l-4-4L4 16v4Z"/><path d="m13.5 6.5 4 4"/>',
  bookmark: '<path d="M6.5 3.5h11v17L12 16.5l-5.5 4v-17Z"/>',
  person: '<circle cx="12" cy="8.5" r="3.6"/><path d="M5 20c.6-3.8 3.4-6 7-6s6.4 2.2 7 6"/>',
  people: '<circle cx="8.5" cy="8.5" r="3"/><circle cx="16" cy="8.5" r="3"/><path d="M2.8 19c.4-3 2.8-5 5.7-5s5.3 2 5.7 5M13.2 14.3a5.6 5.6 0 0 1 2.8-.3c2.9 0 5.3 2 5.7 5"/>',
  chev: '<path d="m9 5 7 7-7 7"/>',
  down: '<path d="m6 9 6 6 6-6"/>',
  locate: '<circle cx="12" cy="12" r="6.5"/><circle cx="12" cy="12" r="2.2" fill="currentColor"/><path d="M12 2v3.5M12 18.5V22M2 12h3.5M18.5 12H22"/>',
  lock: '<rect x="5" y="10.5" width="14" height="10" rx="2.5"/><path d="M8 10.5V7.5a4 4 0 0 1 8 0v3"/>',
  key: '<circle cx="7.5" cy="12" r="3.5"/><path d="M11 12h10M17.5 12v3M20.5 12v2.5"/>',
  text: '<path d="M5 6V4.5h14V6M12 4.5v15M9 19.5h6"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3.5 2"/>',
  x: '<path d="M6 6l12 12M18 6 6 18"/>',
  camera: '<path d="M4 8h3.5L9 5.5h6L16.5 8H20v11H4z"/><circle cx="12" cy="13.2" r="3.3"/>',
  flip: '<path d="M4 8h3.5L9 5.5h6L16.5 8H20v11H4z"/><path d="M9 13a3 3 0 0 1 5.5-1.6M15 13a3 3 0 0 1-5.5 1.6M14.5 9.5v2h-2M9.5 16.5v-2h2"/>',
  gear: '<circle cx="12" cy="12" r="3.1"/><path d="M10.3 2.8h3.4l.5 2.6 1.9.8 2.2-1.5 2.4 2.4-1.5 2.2.8 1.9 2.6.5v3.4l-2.6.5-.8 1.9 1.5 2.2-2.4 2.4-2.2-1.5-1.9.8-.5 2.6h-3.4l-.5-2.6-1.9-.8-2.2 1.5-2.4-2.4 1.5-2.2-.8-1.9-2.6-.5v-3.4l2.6-.5.8-1.9-1.5-2.2 2.4-2.4 2.2 1.5 1.9-.8.5-2.6Z"/>',
  history: '<path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4.5h4.5M12 8v4.5l3 2"/>',
  note: '<path d="M6 3h8l4 4v14H6V3Z"/><path d="M14 3v4h4M9 12h6M9 16h6"/>',
  file: '<path d="M6 3h8l4 4v14H6V3Z"/><path d="M14 3v4h4"/>',
  chat: '<path d="M4 5h16v11H9l-5 4V5Z"/>',
  shield: '<path d="M12 3 5 6v5.5c0 4.4 3 8 7 9.5 4-1.5 7-5.1 7-9.5V6l-7-3Z"/><path d="M12 9v5M9.5 11.5h5"/>',
  folder: '<path d="M3 6.5h6l2 2.2h10V19H3V6.5Z"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  minus: '<path d="M5 12h14"/>',
  compass: '<circle cx="12" cy="12" r="9"/><path d="m12 5.5 2.6 6.5h-5.2z" fill="currentColor"/><path d="m12 18.5-2.6-6.5h5.2z"/>',
  full: '<path d="M4 9V4h5M15 4h5v5M20 15v5h-5M9 20H4v-5"/>',
  fullx: '<path d="M9 4v5H4M20 9h-5V4M15 20v-5h5M4 15h5v5"/>',
  car: '<path d="M5 16V11l2-5h10l2 5v5M5 16h14M5 16v2.5M19 16v2.5M4 11h16"/><circle cx="8" cy="13.5" r=".9" fill="currentColor"/><circle cx="16" cy="13.5" r=".9" fill="currentColor"/>',
  turnl: '<path d="M16 20v-8a3 3 0 0 0-3-3H6M10 5 6 9l4 4"/>',
  back: '<path d="M19 12H5M11 6l-6 6 6 6"/>',
  invite: '<circle cx="10" cy="8.5" r="3.3"/><path d="M3.5 19.5c.5-3.4 3.2-5.5 6.5-5.5s6 2.1 6.5 5.5M18.5 8v6M15.5 11h6"/>',
  phone: '<path d="M6.5 3.5h3l1.5 4-2 1.5a11 11 0 0 0 6 6l1.5-2 4 1.5v3a2 2 0 0 1-2 2A16 16 0 0 1 4.5 5.5a2 2 0 0 1 2-2Z"/>',
  attach: '<path d="M16.5 7.5v8a4.5 4.5 0 0 1-9 0V6a3 3 0 0 1 6 0v9a1.5 1.5 0 0 1-3 0V7.5"/>',
  mic: '<rect x="9" y="3.5" width="6" height="11" rx="3"/><path d="M5.5 11.5a6.5 6.5 0 0 0 13 0M12 18v3"/>',
  speaker: '<path d="M4 9.5h3.5L12 5.5v13l-4.5-4H4z"/><path d="M15.5 9a4 4 0 0 1 0 6M18 6.5a7.5 7.5 0 0 1 0 11"/>',
  send: '<path d="M4 12 20 4l-4 16-4-6.5L4 12Z"/><path d="m12 13.5 8-9.5"/>',
  headset: '<path d="M5 13.5V12a7 7 0 0 1 14 0v1.5"/><rect x="3.5" y="12.5" width="4" height="6" rx="1.6"/><rect x="16.5" y="12.5" width="4" height="6" rx="1.6"/>',
  check: '<path d="m5 12.5 4.5 4.5L19 7.5"/>',
  pdf: '<path d="M6 3h8l4 4v14H6V3Z"/><path d="M14 3v4h4"/><path d="M9 14h6M9 17h4"/>',
  map: '<path d="M3 6.5 8.5 4l7 2.5L21 4v13.5L15.5 20l-7-2.5L3 20V6.5Z"/><path d="M8.5 4v13.5M15.5 6.5V20"/>',
  replay: '<path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4.5h4.5"/>',
  home: '<path d="M3 10.5 12 3l9 7.5"/><path d="M5 9.5V20h5v-6h4v6h5V9.5"/>',
  walk: '<circle cx="13" cy="4.5" r="1.8"/><path d="m9 21 2.5-6.5L14 17v4M10 9.5l3-1.5 2.5 3 3 1M11.5 14.5 12.8 8 9 9.8 7.5 13"/>',
  heart: '<path d="M12 20s-7.5-4.6-7.5-10A4.2 4.2 0 0 1 12 7.6 4.2 4.2 0 0 1 19.5 10c0 5.4-7.5 10-7.5 10Z"/>',
  heartf: '<path d="M12 20s-7.5-4.6-7.5-10A4.2 4.2 0 0 1 12 7.6 4.2 4.2 0 0 1 19.5 10c0 5.4-7.5 10-7.5 10Z" fill="currentColor"/>',
  food: '<path d="M6 3v8a2 2 0 0 0 4 0V3M8 11v10M16 3c-2 1.5-2.5 4-2.5 7h3V21"/>',
  spark: '<path d="M12 3c.8 4.2 2.8 6.2 7 7-4.2.8-6.2 2.8-7 7-.8-4.2-2.8-6.2-7-7 4.2-.8 6.2-2.8 7-7Z"/>',
  flame: '<path d="M12 21c-3.6 0-6-2.4-6-5.6 0-3.4 3-5.4 3.6-9.4 2.6 1.6 4 3.8 4.2 6 .8-.6 1.4-1.6 1.6-2.8 1.6 1.6 2.6 3.6 2.6 6.2 0 3.2-2.4 5.6-6 5.6Z"/>',
  leaf: '<path d="M5 19c0-8 5-13 14-14 0 9-5 14-13 14"/><path d="M5 19c3-4 6-7 10-9"/>',
  help: '<circle cx="12" cy="12" r="9.2"/><path d="M9.3 9.3a2.8 2.8 0 1 1 3.9 2.6c-.8.3-1.2 1-1.2 1.8v.6"/><circle cx="12" cy="17.2" r=".6" fill="currentColor"/>',
  warn: '<path d="M12 3.5 2.5 20h19L12 3.5Z"/><path d="M12 10v4.5"/><circle cx="12" cy="17.2" r=".7" fill="currentColor"/>',
  trash: '<path d="M4.5 7h15M10 3.5h4M6.5 7l1 13h9l1-13"/>',
  sort: '<path d="M4 7h16M7 12h10M10 17h4"/>',
  photo: '<rect x="3" y="5" width="18" height="14" rx="2.5"/><circle cx="9" cy="10" r="1.8"/><path d="m4 18 5.5-5 4 3.5 2.5-2 4 3.5"/>',
  share: '<circle cx="18" cy="5.5" r="2.5"/><circle cx="6" cy="12" r="2.5"/><circle cx="18" cy="18.5" r="2.5"/><path d="m8.2 10.8 7.6-4M8.2 13.2l7.6 4"/>',
  upload: '<path d="M12 16V5M7.5 9.5 12 5l4.5 4.5M5 19.5h14"/>',
  chart: '<path d="M6 20V11M12 20V5M18 20v-7"/>',
  star: '<path d="m12 3.5 2.6 5.4 5.9.8-4.3 4.1 1 5.8L12 16.9l-5.2 2.7 1-5.8-4.3-4.1 5.9-.8L12 3.5Z" fill="currentColor"/>',
  arrow: '<path d="M5 12h14M13 6l6 6-6 6"/>',
  download: '<path d="M12 4v11M7.5 10.5 12 15l4.5-4.5M5 19.5h14"/>',
  book: '<path d="M2 5.5A2.5 2.5 0 0 1 4.5 3H12v16H4.5A2.5 2.5 0 0 0 2 21V5.5ZM22 5.5A2.5 2.5 0 0 0 19.5 3H12v16h7.5a2.5 2.5 0 0 1 2.5 2V5.5Z"/>',
  contacts: '<rect x="5" y="3" width="15" height="18" rx="2"/><circle cx="12.5" cy="10" r="2.6"/><path d="M8 17c.6-2.3 2.3-3.5 4.5-3.5s3.9 1.2 4.5 3.5M3 7h2M3 12h2M3 17h2"/>',
  dumbbell: '<path d="M6.5 7v10M17.5 7v10M3.5 9v6M20.5 9v6M6.5 12h11"/>',
  calendar: '<rect x="3.5" y="5" width="17" height="16" rx="2"/><path d="M8 3v4M16 3v4M3.5 10h17"/>',
  nav: '<polygon points="12 3 19 20 12 16.5 5 20 12 3"/>',
  ext: '<path d="M14 4h6v6M10 14 20 4M19 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h6"/>',
  play: '<polygon points="6 4 20 12 6 20 6 4" fill="currentColor" stroke="none"/>',
  person_rm: '<circle cx="9.5" cy="8.5" r="3.4"/><path d="M3 19.5c.5-3.4 3.1-5.5 6.5-5.5s6 2.1 6.5 5.5M15.5 11h6"/>',
  eye: '<path d="M2 12s3.8-6 10-6 10 6 10 6-3.8 6-10 6-10-6-10-6Z"/><circle cx="12" cy="12" r="2.8"/>',
  scan: '<path d="M4 8V5.5A1.5 1.5 0 0 1 5.5 4H8M16 4h2.5A1.5 1.5 0 0 1 20 5.5V8M20 16v2.5A1.5 1.5 0 0 1 18.5 20H16M8 20H5.5A1.5 1.5 0 0 1 4 18.5V16M4 12h16"/>',
  smartphone: '<rect x="6.5" y="2.5" width="11" height="19" rx="2"/><path d="M11 18h2"/>',
  share_ios: '<path d="M12 15V4M7.5 8.5 12 4l4.5 4.5M5 13v6a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-6"/>',
  plus_sq: '<rect x="4" y="4" width="16" height="16" rx="2.5"/><path d="M12 8.5v7M8.5 12h7"/>',
  dots_v: '<circle cx="12" cy="6" r="1.3" fill="currentColor" stroke="none"/><circle cx="12" cy="12" r="1.3" fill="currentColor" stroke="none"/><circle cx="12" cy="18" r="1.3" fill="currentColor" stroke="none"/>',
  stop: '<rect x="6.5" y="6.5" width="11" height="11" rx="2" fill="currentColor" stroke="none"/>',
  vol_off: '<path d="M4 9.5h3.5L12 5.5v13l-4.5-4H4zM16 9l5 6M21 9l-5 6"/>',
  cup: '<path d="M4 9h12v5a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5V9ZM16 10h2a2.5 2.5 0 0 1 0 5h-2M7 5c0 1.2 1 1.8 1 3M11 5c0 1.2 1 1.8 1 3"/>',
  lunch: '<path d="M4 11a8 8 0 0 1 16 0H4ZM4 14.5h16M5 17.5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2H5Z"/>',
  bakery: '<path d="M12 6c-2.5 0-4 2-4 5h8c0-3-1.5-5-4-5ZM8 9c-2 0-4 2-4 5l4 2.5V9ZM16 9c2 0 4 2 4 5l-4 2.5V9Z"/>',
  link: '<path d="M10 13a5 5 0 0 0 7.5.5l2-2a5 5 0 0 0-7-7l-1.5 1.5M14 11a5 5 0 0 0-7.5-.5l-2 2a5 5 0 0 0 7 7l1.5-1.5"/>',
  logout: '<path d="M10 17l5-5-5-5M15 12H3M13 4h6a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-6"/>',
  shield_chk: '<path d="M12 3 5 6v5.5c0 4.4 3 8 7 9.5 4-1.5 7-5.1 7-9.5V6l-7-3Z"/><path d="m9 12 2 2 4-4"/>',
  chevu: '<path d="m6 15 6-6 6 6"/>',
  route: '<circle cx="6" cy="18.5" r="2.2"/><circle cx="18" cy="5.5" r="2.2"/><path d="M8.2 18.5H14a3.5 3.5 0 0 0 0-7h-4a3.5 3.5 0 0 1 0-7h5.8"/>',
  ne_arrow: '<path d="M7 17 17 7M9 7h8v8"/>',
};
const icon = (n) => `<svg class="ic" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${P[n] || ''}</svg>`;
function hydrateIcons(root = document) {
  $$('i[data-ic]', root).forEach((el) => { const t = document.createElement('span'); t.innerHTML = icon(el.dataset.ic); const s = t.firstChild; if (el.className) s.classList.add(...el.className.split(' ')); el.replaceWith(s); });
}
const PULL_CHAIN_SVG = `<svg class="pc-svg" viewBox="0 0 52 104" aria-hidden="true"><defs><radialGradient id="pcGlow" cx=".5" cy=".06" r=".5"><stop offset="0" stop-color="#F5C85B" stop-opacity=".42"/><stop offset="1" stop-color="#F5C85B" stop-opacity="0"/></radialGradient><linearGradient id="pcFob" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFE58F"/><stop offset="1" stop-color="#C88E2B"/></linearGradient><linearGradient id="pcFobDk" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2B352D"/><stop offset="1" stop-color="#1A221C"/></linearGradient></defs><circle class="pc-glow" cx="26" cy="8" r="24" fill="url(#pcGlow)"/><rect x="18" y="0" width="16" height="5" rx="2.5" fill="#B28F46" class="pc-collar"/><g class="pc-drop"><line x1="26" y1="5" x2="26" y2="76" stroke="#B28F46" stroke-width="2" class="pc-line"/>${Array.from({ length: 11 }, (_, i) => `<circle cx="26" cy="${9 + i * 6.2}" r="2.2" fill="#D4AC55" class="pc-bead"/>`).join('')}<path class="pc-lantern" d="M26 75 C21 82, 18 89, 20.5 95 C22.5 99, 29.5 99, 31.5 95 C34 89, 31 82, 26 75 Z" fill="url(#pcFob)" stroke="#8C631C" stroke-width="1.4"/><circle class="pc-sun" cx="26" cy="89.5" r="3.4" fill="#FFFADC"/><path class="pc-moon" d="M27.6 85.8 A4.2 4.2 0 1 0 29.8 92.6 A3.4 3.4 0 1 1 27.6 85.8 Z" fill="#B4D5A1"/></g></svg>`;
$$('i[data-pullchain]').forEach((el) => { const d = document.createElement('div'); d.className = 'pc-static'; d.innerHTML = PULL_CHAIN_SVG; el.replaceWith(d); });
$$('i[data-pullchain-inner]').forEach((el) => { const t = document.createElement('div'); t.innerHTML = PULL_CHAIN_SVG; el.replaceWith(t.firstChild); });
$$('i[data-safefabs]').forEach((el) => {
  const onlyQx = el.hasAttribute('data-only-qx');
  const w = document.createElement('div'); w.className = 'safe-fabs-ph';
  w.innerHTML = (onlyQx ? '' : '<span class="fab2" aria-hidden="true"><i data-ic="plus"></i></span>') + '<span class="qx2" aria-hidden="true"><i data-ic="x"></i>Quick exit</span>';
  el.replaceWith(...w.children);
});
hydrateIcons();
$$('.statusbar').forEach((s) => { s.innerHTML = `<span>${s.dataset.t || ''}</span><span class="sb-r">${icon('signal')}${icon('wifi')}${icon('battery')}</span>`; });
if (params.has('clean')) document.body.classList.add('clean');

// ---------- Frame + device morphs (subtitles get their own room beside the device) ----------
const DEV = { phone: [390, 844], watch: [330, 330], laptop: [980, 625] };
let devKind = 'phone';
let wantDuo = false;
const DUO_IDS = new Set(['s-safe', 's-shared', 's-sharedplan', 's-scmap', 's-staff', 's-consult', 's-admin', 's-resp', 's-map', 's2-chat', 's2-call', 's2-tk']);
const duoVisible = () => document.body.classList.contains('duo');
let current2 = null;
function fit() {
  const small = !(innerWidth >= 620 && innerHeight >= 480);
  const portrait = innerHeight >= innerWidth;
  const fill = small && portrait && devKind === 'phone';      // the app itself fills a portrait phone
  const dock = small && !fill;                                // laptop / watch / landscape on a small screen: scaled device, caption docked below
  document.body.classList.toggle('framed', !fill);
  document.body.classList.toggle('mobile-ui', small || matchMedia('(pointer: coarse)').matches);
  document.body.classList.toggle('subs-dock', dock);
  document.body.classList.toggle('rotate', small && !portrait && innerHeight < 480);
  const [w, h] = DEV[devKind], lap = devKind === 'laptop';
  let k, side = false;
  const duoNow = wantDuo && innerWidth >= 900 && innerHeight >= 560 && devKind === 'phone';
  document.body.classList.toggle('duo', duoNow);
  if (duoNow) {
    k = Math.min(1.1, (innerHeight - 240) / (h + 22), (innerWidth - 60) / (2 * w + 110));
    document.body.classList.remove('subs-dock'); document.body.classList.remove('subs-inside');
    document.documentElement.style.setProperty('--fit', k.toFixed(4));
    document.documentElement.style.setProperty('--duox', `${((w + 60) / 2 * k).toFixed(1)}px`);
    document.documentElement.style.setProperty('--dw', `${w / 2}px`);
    return;
  }
  if (dock) {
    k = Math.min((innerWidth - 24) / (lap ? w + 28 : w + 36), (innerHeight - 190) / (h + 40), 1);
  } else {
    k = Math.min(devKind === 'phone' ? 1.25 : lap ? 1.4 : 1.45, (innerHeight - (lap ? 215 : 70)) / (h + 22), (innerWidth - 40) / (w + (lap ? 150 : 22)));
    if (lap) side = k >= 0.45;
    else { const k2 = (innerWidth / 2 - 70 - 320) / (w / 2); side = k2 >= 0.6; if (side) k = Math.min(k, k2); }
  }
  document.body.classList.toggle('subs-inside', !side && !dock);
  document.documentElement.style.setProperty('--fit', k.toFixed(4));
  document.documentElement.style.setProperty('--dw', `${w / 2}px`);
}
addEventListener('resize', fit); fit();
async function device(kind) {
  if (kind === devKind) return;
  devKind = kind;
  document.body.classList.remove('dev-watch', 'dev-laptop');
  if (kind !== 'phone') document.body.classList.add('dev-' + kind);
  fit();
  await sleep(620);
}
/** Two phones side by side. a/b are the owners' names. On narrow screens it falls back to one device at a time. */
async function duo(on, a = '', b = '') {
  wantDuo = !!on;
  if (on) { $('#dtag1').textContent = a; $('#dtag2').textContent = b; }
  else { for (const s of $$('#screen2 .scr')) s.classList.remove('on'); current2 = null; }
  fit();
  await sleep(on ? 650 : 380);
}
const who = (r) => (duoVisible() ? Promise.resolve() : role(r));
const inside = () => document.body.classList.contains('subs-inside');

const ROLES = {
  digest: ['/brand/ic_news_launcher_art.png', 'Noor · User', 'Daily Digest'],
  fitness: ['/brand/ic_fitness_launcher_art.png', 'Noor · User', 'Olive Fitness'],
  grove: ['/brand/ic_game_web-512.png', 'Noor · Little Grove (web)', 'Little Grove'],
  branch: ['/brand/ic_branch_launcher_art.png', 'Noor · User', 'Olive Branch'],
  safe: ['/brand/ic_branch_launcher_art.png', 'Elise · Safe Contact', 'Olive Branch'],
  admin: ['/brand/ic_tree_launcher_art.png', 'Marcus · Admin', 'Olive Tree'],
  staff: ['/brand/ic_tree_launcher_art.png', 'Priya · Staff', 'Olive Tree'],
};
async function role(r) {
  const [src, name, title] = ROLES[r];
  document.body.classList.toggle('role-tree', r === 'admin' || r === 'staff');
  document.title = `${title} · Four days with Noor`;
  if ($('#role-ic').getAttribute('src') === src && $('#role-name').textContent === name) return;
  const box = $('#role'); box.classList.add('swap'); await sleep(180);
  $('#role-ic').src = src; $('#role-name').textContent = name; box.classList.remove('swap');
}
/** Top-left: which day, and where we are in it. */
async function chapter(day, where) {
  const c = $('#chapter');
  if ($('#ch-n').textContent === day && $('#ch-t').textContent === where) return;
  c.classList.add('swap'); await sleep(180);
  $('#ch-n').textContent = day; $('#ch-t').textContent = where;
  c.classList.remove('swap');
}
function setMood(m) { document.body.classList.remove('mood-morning', 'mood-day', 'mood-evening', 'mood-night', 'mood-dawn'); document.body.classList.add('mood-' + m); }
function setClock(t) { $$('.statusbar > span:first-child').forEach((s) => { s.textContent = t; }); }

// ---------- Narrator: a calm voice (Web Speech) over a very quiet pad (WebAudio) ----------
const plain = (html) => { const d = document.createElement('div'); d.innerHTML = html; d.querySelectorAll('button').forEach((b) => b.remove()); return d.textContent.replace(/\s+/g, ' ').replace(/·/g, ',').trim(); };
const amb = {
  ctx: null, g: null, on: true,
  start() {
    if (this.ctx) return;
    try {
      const ctx = new (window.AudioContext || window.webkitAudioContext)(); this.ctx = ctx;
      const g = ctx.createGain(); g.gain.value = 0;
      const lp = ctx.createBiquadFilter(); lp.type = 'lowpass'; lp.frequency.value = 650; lp.Q.value = 0.4;
      lp.connect(g); g.connect(ctx.destination);
      // D, A, C#, E, A: an open, unresolved major-ninth wash
      [[146.83, 0.2], [220, 0.18], [277.18, 0.12], [329.63, 0.12], [440, 0.05]].forEach(([f, v]) => {
        [-5, 5].forEach((d) => { const o = ctx.createOscillator(); o.type = 'sine'; o.frequency.value = f; o.detune.value = d; const og = ctx.createGain(); og.gain.value = v; o.connect(og); og.connect(lp); o.start(); });
      });
      const lfo = ctx.createOscillator(); lfo.frequency.value = 0.04; const lg = ctx.createGain(); lg.gain.value = 220; lfo.connect(lg); lg.connect(lp.frequency); lfo.start();
      const trem = ctx.createOscillator(); trem.frequency.value = 0.09; const tg = ctx.createGain(); tg.gain.value = 0.006; trem.connect(tg); tg.connect(g.gain); trem.start();
      this.g = g; this.level(0.032, 6);
    } catch (e) { console.warn('[tour] ambient off', e.message); }
  },
  level(v, s = 1.5) { if (!this.g) return; const t = this.ctx.currentTime; this.g.gain.cancelScheduledValues(t); this.g.gain.setTargetAtTime(this.on ? v : 0, t, s / 3); },
  duck(d) { this.level(d ? 0.02 : 0.032, 1.2); },
};
/**
 * Pre-rendered voices: audio/manifest.json maps each spoken line to a clip made offline with Kokoro-82M
 * (presentation/tour/tools/make_voices.py). Lines without a clip fall back to the browser's own voice.
 */
const said = new Map();
let clips = {}, curClip = null;
const clipsReady = fetch('./audio/manifest.json').then((r) => (r.ok ? r.json() : {})).then((m) => { clips = m || {}; }).catch(() => {});
const clip = (text) => (params.has('webvoice') ? null : clips[text]);
const voiceEl = new Audio();
voiceEl.preload = 'auto'; voiceEl.setAttribute('playsinline', '');
const SILENT = 'data:audio/wav;base64,UklGRiQAAABXQVZFZm10IBAAAAABAAEAQB8AAEAfAAABAAgAZGF0YQAAAAA=';
/** Called from the Begin tap: playing once inside a gesture lets the same element play every later clip. */
function unlockVoice() { try { voiceEl.src = SILENT; voiceEl.play().catch(() => {}); } catch (e) { /* ignore */ } }
function playClip(file, t, onstart, done, setCancel) {
  const a = voiceEl, id = (a.__id = (a.__id || 0) + 1); curClip = a;
  // The element is shared, so a late 'end' from a previous clip must not touch the current clip's handlers.
  const end = () => { if (a.__id === id) { a.onplaying = a.onended = a.onerror = null; if (curClip === a) curClip = null; } done(); };
  a.onplaying = () => { if (t === N.token) onstart(); };
  a.onended = a.onerror = end;
  setCancel(() => { a.pause(); end(); });
  a.src = `./audio/${file}`;
  a.play().catch(end);
}
const N = {
  muted: SPEED < 1 || params.has('mute'), voice: null, token: 0, current: null, busy: false,
  pick() {
    if (!('speechSynthesis' in window)) return;
    const score = (v) => {
      let s = 0;
      if (/Natural|Neural/i.test(v.name)) s += 60;
      if (/Aria|Jenny|Sonia|Libby|Ava|Emma|Natasha|Clara|Michelle/i.test(v.name)) s += 20;
      if (/Google UK English Female/i.test(v.name)) s += 40;
      if (/Samantha|Serena|Karen|Moira/i.test(v.name)) s += 25;
      if (/Zira|Linda|Hazel|Susan|Catherine|Heera/i.test(v.name)) s += 15;
      if (/David|Mark|Richard|George|James|Guy|Ryan|Daniel|Fred/i.test(v.name)) s -= 15;
      if (/en[-_]GB/i.test(v.lang)) s += 3;
      return s;
    };
    const en = speechSynthesis.getVoices().filter((v) => /^en/i.test(v.lang));
    this.voice = en.sort((a, b) => score(b) - score(a))[0] || null;
  },
  /** Speak a line; resolves when it has been said (or would have been read, when muted). */
  speak(html) {
    const text = plain(html), t = ++this.token;
    this.busy = true;
    const words = text.split(' ').length;
    return (this.current = new Promise((res) => {
      let fin = false;
      const done = () => { if (fin) return; fin = true; clearTimeout(guard); if (t === this.token) { this.busy = false; document.body.classList.remove('speaking'); amb.duck(false); } res(); };
      said.set(text, 'n');
      if (this.muted || (!this.voice && !clip(text))) { var guard = setTimeout(done, (words * 270 + 400) * SPEED); this.cancelCur = done; return; }
      guard = setTimeout(done, words * 520 + 6000);
      if (clip(text)) return playClip(clip(text), t, () => { document.body.classList.add('speaking'); amb.duck(true); }, done, (c) => { this.cancelCur = c; });
      speechSynthesis.cancel();
      const u = new SpeechSynthesisUtterance(text);
      u.voice = this.voice; u.lang = this.voice.lang; u.rate = /Natural|Neural/i.test(this.voice.name) ? 1.06 : 1.02; u.pitch = 1;
      u.onstart = () => { if (t === this.token) { document.body.classList.add('speaking'); amb.duck(true); } };
      u.onend = u.onerror = done;
      this.cancelCur = done;
      speechSynthesis.speak(u);
    }));
  },
  stop() { this.token++; if ('speechSynthesis' in window) speechSynthesis.cancel(); if (curClip) { curClip.pause(); curClip = null; } this.cancelCur?.(); this.busy = false; speechPending = false; document.body.classList.remove('speaking'); amb.duck(false); },
  toggle() {
    this.muted = !this.muted; amb.on = !this.muted; amb.level(0.032);
    document.body.classList.toggle('muted', this.muted);
    if (this.muted) this.stop();
    toast(this.muted ? 'Narrator muted' : 'Narrator on', 1400);
  },
};
/** The other end of a phone call: a second voice, a little brighter, never the narrator's. */
N.speakAs = function (text, { pitch = 1.12, rate = 1.0 } = {}) {
  const t = ++this.token;
  this.busy = true;
  return (this.current = new Promise((res) => {
    let fin = false; const done = () => { if (fin) return; fin = true; clearTimeout(guard); if (t === this.token) this.busy = false; document.body.classList.remove('caller'); res(); };
    const words = text.split(' ').length;
    said.set(text, 'e');
    if (this.muted || (!this.voice && !clip(text))) { var guard = setTimeout(done, (words * 300 + 400) * SPEED); this.cancelCur = done; return; }
    guard = setTimeout(done, words * 600 + 6000);
    if (clip(text)) return playClip(clip(text), t, () => document.body.classList.add('caller'), done, (c) => { this.cancelCur = c; });
    const all = speechSynthesis.getVoices().filter((v) => /^en/i.test(v.lang) && v !== this.voice && !/David|Mark|Richard|George|Guy|Ryan|Daniel|Fred/i.test(v.name));
    const pref = all.find((v) => /Natural|Neural/i.test(v.name)) || all.find((v) => /Linda|Hazel|Susan|Zira|Samantha|Female/i.test(v.name)) || all[0] || this.voice;
    speechSynthesis.cancel();
    const u = new SpeechSynthesisUtterance(text); u.voice = pref; u.lang = pref.lang; u.rate = rate; u.pitch = pref === this.voice ? pitch : 1.04; u.volume = 0.9;
    u.onstart = () => { if (t === this.token) document.body.classList.add('caller'); };
    u.onend = u.onerror = done; this.cancelCur = done;
    speechSynthesis.speak(u);
  }));
};
/** North-American ringback, very quiet: 440 + 480 Hz, 2 s on, 4 s off. Returns stop(). */
amb.ring = function () {
  if (!this.ctx || !this.on) return () => {};
  const ctx = this.ctx, g = ctx.createGain(); g.gain.value = 0; g.connect(ctx.destination);
  const os = [440, 480].map((f) => { const o = ctx.createOscillator(); o.frequency.value = f; o.connect(g); o.start(); return o; });
  const t0 = ctx.currentTime + 0.1;
  for (let i = 0; i < 4; i++) { const a = t0 + i * 6; g.gain.setTargetAtTime(0.035, a, 0.02); g.gain.setTargetAtTime(0, a + 2, 0.03); }
  return () => { g.gain.cancelScheduledValues(ctx.currentTime); g.gain.setTargetAtTime(0, ctx.currentTime, 0.03); setTimeout(() => os.forEach((o) => o.stop()), 300); };
};
if ('speechSynthesis' in window) { N.pick(); speechSynthesis.addEventListener?.('voiceschanged', () => N.pick()); }
if (N.muted) document.body.classList.add('muted');

// ---------- Screens: new screens grow out of what was tapped ----------
let current = null, lastTap = null;
function markTap(el, e) {
  const host = el.closest?.('#screen2') ? $('#screen2') : $('#screen');
  const sr = host.getBoundingClientRect();
  let x, y;
  if (e && e.clientX) { x = e.clientX; y = e.clientY; } else { const r = el.getBoundingClientRect(); x = r.left + r.width / 2; y = r.top + r.height / 2; }
  const px = (x - sr.left) / sr.width * 100, py = (y - sr.top) / sr.height * 100;
  if (px < 0 || px > 100 || py < 0 || py > 100) { lastTap = null; return; } // a subtitle button, not the app
  lastTap = { x: px, y: py, t: performance.now() };
  if (REDUCED) return;
  const d = document.createElement('i'); d.className = 'tapdot'; d.style.left = px + '%'; d.style.top = py + '%';
  host.appendChild(d); setTimeout(() => d.remove(), 700);
}
function show(id, how = 'auto') {
  clearHl();
  const next = $('#' + id);
  if (DUO_IDS.has(id)) { const host = duoVisible() ? $('#screen2') : $('#screen'); if (next.parentNode !== host) host.appendChild(next); }
  const two = next.parentNode.id === 'screen2';
  const prev = two ? current2 : current;
  if (next === prev) return;
  if (two && (how === 'auto' || how === 'reveal')) how = 'fade';
  if (how === 'auto') how = lastTap && performance.now() - lastTap.t < 2500 ? 'reveal' : 'fade';
  if (REDUCED && how !== 'keep') how = 'fade';
  next.classList.remove('enter-push', 'enter-rise', 'enter-zoom', 'leave-push', 'reveal', 'sink', 'under');
  if (how === 'reveal') { next.style.setProperty('--tx', lastTap.x.toFixed(1) + '%'); next.style.setProperty('--ty', lastTap.y.toFixed(1) + '%'); }
  lastTap = null;
  if (['push', 'rise', 'zoom'].includes(how)) next.classList.add('enter-' + how);
  void next.offsetWidth;
  next.classList.add('on');
  if (how === 'reveal' || how === 'sink') next.classList.add(how);
  requestAnimationFrame(() => requestAnimationFrame(() => next.classList.remove('enter-push', 'enter-rise', 'enter-zoom')));
  if (prev) {
    if (how === 'reveal') { prev.classList.add('under'); setTimeout(() => { prev.classList.remove('under'); if (prev !== current) prev.classList.remove('on'); }, 560); }
    else {
      prev.classList.remove('on', 'under');
      if (how === 'push') { prev.classList.add('leave-push'); setTimeout(() => prev.classList.remove('leave-push'), 500); }
    }
  }
  if (two) current2 = next; else current = next;
  $('#screen').scrollTop = 0; $('#device').scrollTop = 0;
  const sc = next.querySelector('.scroll'); if (sc && how !== 'keep') sc.scrollTop = 0;
}
async function flashTo(id, after) {
  const f = $('#flash');
  await f.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 240 * SPEED, easing: 'cubic-bezier(0.4, 0, 0.2, 1)', fill: 'forwards' }).finished;
  show(id, 'fade'); after?.();
  await sleep(70);
  f.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 520 * SPEED, easing: 'cubic-bezier(0.22, 1, 0.36, 1)', fill: 'forwards' });
}
/** Between days: the phone steps back into the dark, the day's title comes up, the light changes. */
async function dayCard(day, time, title, mood, spoken = '') {
  unsay();
  document.body.classList.add('stepback');
  await sleep(160);
  setMood(mood);
  $('#day-k').textContent = time ? `${day} · ${time}` : day; $('#day-t').textContent = title;
  $('#day').classList.add('show');
  chapter(day, time || title);
  activeCue = { el: $('#day'), fire: () => N.stop() };
  await Promise.all([sleep(spoken ? 1350 : 880), spoken ? N.speak(spoken) : Promise.resolve()]);
  activeCue = null;
  $('#day').classList.remove('show');
  document.body.classList.remove('stepback');
  await sleep(240);
}

// ---------- Words: subtitles beside the device, or inside it, never over the thing to tap ----------
const cap = $('#caption'), capText = $('#caption-text'), subs = $('#subs'), subsT = $('#subs-t');
let capToken = 0, speechPending = false, speechReady = Promise.resolve();
const finishSpeech = async () => { await speechReady; if (N.current) await N.current; };
async function say(html, pos = 'bottom', target = null) {
  const token = ++capToken;
  speechPending = true;
  N.busy = true;
  let resolveReady;
  speechReady = new Promise((r) => { resolveReady = r; });
  try {
    if (target) hl(target); else clearHl();
    said.set(plain(html), 'n');
    if (inside()) {
      if (cap.classList.contains('show')) { cap.classList.remove('show'); await sleep(140); if (token !== capToken) return; }
      capText.innerHTML = html;
      cap.classList.remove('top', 'mid', 'flip-top', 'flip-bottom'); if (pos !== 'bottom') cap.classList.add(pos);
      void cap.offsetWidth; cap.classList.add('show');
      requestAnimationFrame(placeCaption);
    } else {
      if (subs.classList.contains('show')) { subs.classList.remove('show'); await sleep(160); if (token !== capToken) return; }
      subsT.innerHTML = html;
      void subs.offsetWidth; subs.classList.add('show');
    }
    N.speak(html);
  } finally {
    if (token === capToken) speechPending = false;
    resolveReady?.();
  }
}
/** Say it and wait until it has been said. → skips ahead. */
async function line(html, pos, target) {
  await say(html, pos, target);
  activeCue = { el: subs, fire: () => N.stop() };
  await finishSpeech();
  await sleep(110);
  if (activeCue?.el === subs) activeCue = null;
}
function unsay() { capToken++; speechPending = false; clearHl(); cap.classList.remove('show'); subs.classList.remove('show'); }
/**
 * A soft green box over the part of the screen being talked about. target: selector, element, function returning elements,
 * or an array of those. Cleared when the next caption or screen arrives.
 */
const mkHost = (id, where) => { const d = document.createElement('div'); d.id = id; d.className = 'hl-layer'; where.appendChild(d); return d; };
const hlHost = mkHost('hl-layer', $('#screen')), hlHost2 = mkHost('hl-layer2', $('#screen2'));
let hlToken = 0, hlEntries = [], hlPlaceFn = null;
addEventListener('resize', () => { hlPlaceFn?.(false); });
function clearHl() {
  hlToken++; hlEntries = []; hlPlaceFn = null;
  for (const b of [...Array.from(hlHost.children), ...Array.from(hlHost2.children)]) { b.classList.remove('on'); setTimeout(() => { if (b.parentNode) b.parentNode.removeChild(b); }, 350); }
}
function hl(target, pad = 5) {
  clearHl(); const tk = hlToken;
  const list = (Array.isArray(target) ? target : [target]).flatMap((t) => {
    const v = typeof t === 'function' ? t() : typeof t === 'string' ? $$(t) : t;
    return Array.isArray(v) ? v : [v];
  }).filter(Boolean);
  const two = !!list[0]?.closest?.('#screen2'), hostEl = two ? hlHost2 : hlHost;
  const boxes = list.map((el) => { const b = document.createElement('div'); b.className = 'hl-box'; hostEl.appendChild(b); hlEntries.push({ el, box: b }); return b; });
  const place = (scroll) => {
    if (tk !== hlToken) return;
    const scr = two ? $('#screen2') : $('#screen'), sr = scr.getBoundingClientRect(), k = sr.width / scr.offsetWidth || 1;
    const sw = scr.offsetWidth, sh = scr.offsetHeight;
    list.forEach((el, i) => {
      const b = boxes[i];
      if (!b || !b.parentNode) return;
      if (scroll) {
        const sc = el.closest('.scroll, .sp-sheet');
        if (sc) { const r0 = el.getBoundingClientRect(), s0 = sc.getBoundingClientRect(); if (r0.bottom < s0.top + 24 || r0.top > s0.bottom - 70) sc.scrollTo({ top: sc.scrollTop + (r0.top - s0.top) - 90, behavior: REDUCED ? 'auto' : 'smooth' }); }
      }
      const r = el.getBoundingClientRect();
      if (!r.width || !r.height) { b.style.display = 'none'; return; }
      let left = (r.left - sr.left) / k - pad, top = (r.top - sr.top) / k - pad;
      let right = (r.right - sr.left) / k + pad, bottom = (r.bottom - sr.top) / k + pad;
      // Clip highlight inside its scroll viewport and screen frame so outlines never bleed over headers/FABs.
      const sc = el.closest('.scroll, .sp-sheet');
      let minL = 6, minT = 6, maxR = sw - 6, maxB = sh - 6;
      if (sc) {
        const s0 = sc.getBoundingClientRect();
        minL = Math.max(minL, (s0.left - sr.left) / k + 2);
        minT = Math.max(minT, (s0.top - sr.top) / k + 2);
        maxR = Math.min(maxR, (s0.right - sr.left) / k - 2);
        maxB = Math.min(maxB, (s0.bottom - sr.top) / k - 2);
      }
      left = Math.max(minL, left); top = Math.max(minT, top);
      right = Math.min(maxR, right); bottom = Math.min(maxB, bottom);
      if (right - left <= 4 || bottom - top <= 4) { b.style.display = 'none'; return; }
      b.style.display = '';
      b.style.left = `${left}px`; b.style.top = `${top}px`;
      b.style.width = `${right - left}px`; b.style.height = `${bottom - top}px`;
      const br = getComputedStyle(el).borderRadius || '';
      const brNum = parseFloat(br);
      if (br.includes('%') || (Number.isFinite(brNum) && brNum >= Math.min(r.width / k, r.height / k) / 2 - 1)) b.style.borderRadius = '9999px';
      else b.style.borderRadius = `${Math.min(28, (Number.isFinite(brNum) ? brNum : 10) + pad)}px`;
    });
  };
  hlPlaceFn = place;
  place(true);
  requestAnimationFrame(() => boxes.forEach((b) => b.classList.add('on')));
  setTimeout(() => { place(false); placeCaption(); }, 220);
  setTimeout(() => { place(false); placeCaption(); }, 600);
  setTimeout(() => { place(false); placeCaption(); }, 1050);
}
function toast(text, ms = 2400) { const t = $('#toast'); t.textContent = text; t.classList.add('show'); clearTimeout(toast.t); toast.t = setTimeout(() => t.classList.remove('show'), ms); }
/** Inside the device, a caption flips to the other half if it would sit on top of the cue. */
function placeCaption() {
  if (!inside() || !cap.classList.contains('show')) return;
  if (document.body.classList.contains('framed') && devKind === 'watch') return;
  let a;
  if (activeCue && $('#screen').contains(activeCue.el)) a = activeCue.el.getBoundingClientRect();
  else {
    // no cue: keep the caption off the part of the screen being highlighted
    const rs = Array.from(hlHost.children).filter((b) => b.classList.contains('on')).map((b) => b.getBoundingClientRect());
    if (!rs.length) return;
    a = { top: Math.min(...rs.map((r) => r.top)), bottom: Math.max(...rs.map((r) => r.bottom)), left: Math.min(...rs.map((r) => r.left)), right: Math.max(...rs.map((r) => r.right)) };
  }
  const c = capText.getBoundingClientRect();
  const hit = !(a.bottom < c.top - 10 || a.top > c.bottom + 10 || a.right < c.left || a.left > c.right);
  if (!hit) return;
  const sr = $('#screen').getBoundingClientRect();
  cap.classList.remove('top', 'mid', 'flip-top', 'flip-bottom');
  cap.classList.add((a.top + a.bottom) / 2 > sr.top + sr.height / 2 ? 'flip-top' : 'flip-bottom');
}

// ---------- Autoplay: after the narrator finishes, the tour taps the highlighted control itself ----------
// On by default; ?manual turns it off, A toggles it. The press-and-hold cue (the demo's emergency hold) is held for the full two seconds by autoplay too.
const AUTO = { on: !params.has('manual') && (SPEED >= 1 || params.has('auto')) };
const realWait = (ms) => new Promise((r) => setTimeout(r, ms));
function autoFire(el) {
  if (!AUTO.on || el.id === 'replay') return;
  const mine = activeCue;
  (async () => {
    await realWait(SPEED < 1 ? 60 : 140);                           // let caption/transition settle
    await speechReady;
    while ((speechPending || N.busy) && activeCue === mine && AUTO.on) {
      if (N.current) await N.current; else await realWait(50);
    }
    if (!AUTO.on || activeCue !== mine) return;
    await realWait(SPEED < 1 ? 60 : 240);                           // a beat to see the ring before tapping
    if (!AUTO.on || activeCue !== mine) return;
    const r = el.getBoundingClientRect();
    el.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true, clientX: r.left + r.width / 2, clientY: r.top + r.height / 2 }));
  })();
}
function setAuto(on) {
  AUTO.on = on; document.body.classList.toggle('auto-on', on);
  $('#tb-auto').setAttribute('aria-pressed', on ? 'true' : 'false'); $('#tb-auto b').textContent = on ? 'Auto' : 'Manual';
  toast(on ? 'Autoplay on' : 'Autoplay off. Tap or press → to move on', 1800);
  if (on && activeCue?.tap) autoFire(activeCue.el);
}

// ---------- Cues: the one thing to tap (or hold) ----------
let activeCue = null;
function cue(el, strong) {
  return new Promise((resolve) => {
    // Avoid double outline (hl-box + cue::after) colliding on the exact same control
    hlEntries = hlEntries.filter((h) => { if (h.el === el) { h.box?.remove(); return false; } return true; });
    activeCue = { el, tap: true, fire: () => done() };
    el.disabled = false; el.classList.add('cue'); el.classList.toggle('cue-strong', !!strong);
    const sc = el.closest('.scroll, .sp-sheet');
    if (sc) {
      const r = el.getBoundingClientRect(), s = sc.getBoundingClientRect();
      if (r.top < s.top + 40 || r.bottom > s.bottom - 130) sc.scrollTo({ top: sc.scrollTop + (r.top - s.top) - (s.height - r.height) / 2, behavior: REDUCED ? 'auto' : 'smooth' });
    }
    requestAnimationFrame(placeCaption); setTimeout(placeCaption, 500);
    const done = (e) => {
      e?.preventDefault(); e?.stopPropagation();
      el.removeEventListener('click', done); el.classList.remove('cue', 'cue-strong');
      markTap(el, e); N.stop(); activeCue = null; resolve();
    };
    el.addEventListener('click', done);
    autoFire(el);
  });
}
/** Tap-highlight that advances live while narration continues (never waits for or stops N.speak). */
function stepTap(el, delayMs = 360, strong = false) {
  return new Promise((resolve) => {
    if (!el) return resolve();
    hlEntries = hlEntries.filter((h) => { if (h.el === el) { h.box?.remove(); return false; } return true; });
    el.disabled = false; el.classList.add('cue'); el.classList.toggle('cue-strong', !!strong);
    const sc = el.closest?.('.scroll, .sp-sheet');
    if (sc) {
      const r = el.getBoundingClientRect(), s = sc.getBoundingClientRect();
      if (r.top < s.top + 40 || r.bottom > s.bottom - 130) sc.scrollTo({ top: sc.scrollTop + (r.top - s.top) - (s.height - r.height) / 2, behavior: REDUCED ? 'auto' : 'smooth' });
    }
    requestAnimationFrame(placeCaption);
    let finished = false;
    const finish = (e) => {
      if (finished) return;
      finished = true;
      e?.preventDefault(); e?.stopPropagation();
      el.removeEventListener('click', finish);
      el.classList.remove('cue', 'cue-strong');
      markTap(el, e);
      if (activeCue?.el === el) activeCue = null;
      resolve();
    };
    activeCue = { el, tap: true, fire: () => finish() };
    el.addEventListener('click', finish);
    if (AUTO.on) {
      const mine = activeCue;
      (async () => {
        await sleep(delayMs);
        if (!finished && activeCue === mine && AUTO.on) finish();
      })();
    }
  });
}
function setCallActive(connected, isGroup = false) {
  $('#vc-mute').hidden = !connected;
  $('#vc-spk').hidden = !connected;
  $('#vc-wave').hidden = !(connected && isGroup);
  $('#call-end-lbl').textContent = isGroup ? 'Leave call' : 'End call';
  $('#vc2-top').hidden = !connected;
  $('#vc2-inc-btns').hidden = connected;
  $('#vc2-act-btns').hidden = !connected;
  if (!connected) $('#call-bubble').hidden = true;
}
/** A tour button in the subtitles, for moving between things with no in-app link. */
async function sayNext(html, label = 'Next', target = null) {
  await say(html, 'bottom', target);
  const host = inside() ? capText : subsT;
  const b = document.createElement('button'); b.className = 'capbtn'; b.innerHTML = `${label} ${icon('chev')}`;
  host.appendChild(b);
  await cue(b);
  unsay();
}
/** Press-and-hold cue: 2 s, like the app's emergency hold. Letting go early cancels. */
function holdCue(el, ms = 2000) {
  return new Promise((resolve) => {
    hlEntries = hlEntries.filter((h) => { if (h.el === el) { h.box?.remove(); return false; } return true; });
    el.classList.add('cue', 'cue-strong');
    requestAnimationFrame(placeCaption);
    let t = null;
    const start = (e) => { e?.preventDefault(); if (t) return; el.classList.add('holding'); t = setTimeout(finish, ms * Math.max(SPEED, 0.5)); };
    const cancel = () => { if (!t) return; clearTimeout(t); t = null; el.classList.remove('holding'); toast('Hold for 2 seconds', 1300); };
    const finish = () => {
      t = null; el.classList.remove('cue', 'cue-strong');
      el.removeEventListener('pointerdown', start); removeEventListener('pointerup', cancel); el.removeEventListener('pointerleave', cancel);
      N.stop(); activeCue = null; resolve();
    };
    el.addEventListener('pointerdown', start); addEventListener('pointerup', cancel); el.addEventListener('pointerleave', cancel);
    activeCue = { el, fire: () => { removeEventListener('pointerup', cancel); el.removeEventListener('pointerleave', cancel); start(); } };
    // Autoplay holds it too: after the narration finishes, the olive is held for the full two seconds on screen (nothing real is sent).
    const mine = activeCue;
    if (AUTO.on && !(SPEED < 1 && !params.has('auto'))) (async () => {
      await realWait(SPEED < 1 ? 60 : 140);
      await speechReady;
      while ((speechPending || N.busy) && activeCue === mine && AUTO.on) {
        if (N.current) await N.current; else await realWait(50);
      }
      if (!AUTO.on || activeCue !== mine) return;
      await realWait(SPEED < 1 ? 60 : 240);
      if (!AUTO.on || activeCue !== mine) return;
      mine.fire();
    })();
  });
}
$('#screen').addEventListener('click', (e) => {
  if (!activeCue || activeCue.el.contains(e.target) || !$('#screen').contains(activeCue.el)) return;
  const el = activeCue.el; el.classList.remove('nudge'); void el.offsetWidth; el.classList.add('nudge');
}, true);

async function typeInto(el, text, per = 34) {
  const f = el.closest('.msgfield'); f?.classList.add('focus');
  el.classList.add('caret');
  for (let i = 1; i <= text.length; i++) { el.textContent = text.slice(0, i); await sleep(per + (text[i - 1] === ' ' ? 16 : 0)); }
  el.classList.remove('caret'); f?.classList.remove('focus');
}

// ---------- Chat (Noor and Elise) ----------
const chatScroll = () => { const s = $('#chat-scroll'); s.scrollTo({ top: s.scrollHeight, behavior: REDUCED ? 'auto' : 'smooth' }); };
function bubble(who, text, time, date = 'Dec 3') {
  const b = document.createElement('div');
  b.className = 'bubble ' + (who === 'me' ? 'me' : 'them');
  b.innerHTML = `<b>${who === 'me' ? 'Noor' : 'Elise'}</b>${text}<small>${date}, ${time}${who === 'me' ? '<span class="st">Sent</span>' : ''}</small>`;
  $('#msgs').appendChild(b); chatScroll(); mirror(who, text, time, date); return b;
}
/** Duo mode: the same message, as it looks on Elise's phone. */
function mirror(who, text, time, date) {
  const m = $('#msgs2'); if (!m || !duoVisible()) return;
  const b = document.createElement('div'); b.className = 'bubble ' + (who === 'me' ? 'them' : 'me');
  b.innerHTML = `<b>${who === 'me' ? 'Noor' : 'Elise'}</b>${text}<small>${date}, ${time}${who === 'me' ? '' : '<span class="st">Sent</span>'}</small>`;
  m.appendChild(b); const sc = m.closest('.chat-scroll'); if (sc) sc.scrollTop = sc.scrollHeight;
}
function callRow(time, date = 'Dec 3') {
  const mk = () => { const c = document.createElement('div'); c.className = 'callrow'; c.innerHTML = `${icon('phone')}<span>Call ended<small>${date}, ${time}</small></span>`; return c; };
  $('#msgs').appendChild(mk()); chatScroll();
  const m2 = $('#msgs2');
  if (m2 && duoVisible()) { m2.appendChild(mk()); const sc = m2.closest('.chat-scroll'); if (sc) sc.scrollTop = sc.scrollHeight; }
}

// ---------- Group chat helpers ----------
function sysRow(text) { const c = document.createElement('div'); c.className = 'sysrow'; c.textContent = text; $('#msgs').appendChild(c); chatScroll(); }
function groupBubble(name, text, time, date = 'Dec 3') {
  const b = document.createElement('div'); b.className = 'bubble them maya';
  b.innerHTML = `<b>${name}</b>${text}<small>${date}, ${time}</small>`; $('#msgs').appendChild(b); chatScroll(); return b;
}
function ciPeople(list, canRemove) {
  $('#ci-people').innerHTML = list.map((p) => `<div class="ci-m${p.pop ? ' pop' : ''}"><span class="ci-av-init">${p.n[0]}</span><div><b>${p.n}</b>${p.you ? '<small>You</small>' : ''}</div>${p.you ? '' : `<span class="rm${canRemove ? ' can' : ''}" title="Remove ${p.n} from this group">${icon('person_rm')}</span>`}</div>`).join('');
  $('#ci-count').textContent = `${list.length} ${list.length === 1 ? 'person' : 'people'}`;
}
// A deterministic scatter of dots over a rough Alberta / BC outline (illustrative, not real positions)
function drawScale() {
  const svg = $('#scale-svg'); let s = 7; const rnd = () => (s = (s * 16807) % 2147483647) / 2147483647;
  let h = '<path d="M30 20 L120 14 L200 22 L200 200 L150 214 L110 190 L70 130 L40 80 Z" fill="#DCE7D2" stroke="#B8C7A9" stroke-width="1.2"/><path d="M210 20 L330 24 L330 212 L210 206 Z" fill="#D5E2CA" stroke="#B8C7A9" stroke-width="1.2"/>';
  for (let i = 0; i < 250; i++) {
    const west = rnd() < .45; const x = west ? 50 + rnd() * 140 : 220 + rnd() * 100; const y = 34 + rnd() * 160;
    h += `<circle class="${i % 2 ? 'last' : 'live'}" cx="${x.toFixed(1)}" cy="${y.toFixed(1)}" r="3.4" fill="${i % 2 ? '#c52b25' : '#e53935'}"/>`;
  }
  svg.innerHTML = h;
  return [...svg.querySelectorAll('circle')];
}
async function countUp(box) {
  for (let k = 1; k <= 10; k++) { for (const b of box.querySelectorAll('b')) b.textContent = Math.round(+b.dataset.n * k / 10); await sleep(40); }
}

// ---------- Food logging helpers ----------
const FOOD = { cal: 0, p: 0, c: 0, f: 0 };
function fillBars() {
  const svg = $('#fc-bars'); if (svg.dataset.done) return; svg.dataset.done = 1;
  let x = 4, h = ''; let s = 5;
  const r = () => (s = (s * 16807) % 2147483647) / 2147483647;
  while (x < 194) { const w = 1.5 + Math.floor(r() * 4) * 1.4; h += `<rect x="${x.toFixed(1)}" y="0" width="${w.toFixed(1)}" height="70" fill="#1c1c1c"/>`; x += w + 1.2 + Math.floor(r() * 3) * 1.2; }
  svg.innerHTML = h;
}
function resetFood() {
  FOOD.cal = FOOD.p = FOOD.c = FOOD.f = 0; setFoodTotals();
  $('#nu-bk-list').innerHTML = ''; $('#nu-bk-kcal').hidden = true; $('#nu-bk-kcal').textContent = '0 kcal';
  $('#ff-val').textContent = ''; $('#ff-res').innerHTML = ''; $('#ff-label').textContent = 'Search foods and brands';
  $('#ff-chip-s').classList.add('on'); $('#ff-chip-b').classList.remove('on'); $('#ff-cam').hidden = true;
  for (const id of ['md-name', 'md-serving', 'md-cal', 'md-pro', 'md-car', 'md-fat', 'md-sat', 'md-tra', 'md-fib', 'md-sug', 'md-sod', 'md-cho', 'md-pot']) { const e = $('#' + id); if (e) { e.textContent = ''; e.closest('.md-f').classList.remove('filled'); } }
  $('#md-extra').classList.remove('show'); $('#md-note').hidden = true; $('#md-more').textContent = 'More nutrients (optional)';
  $('#ff-scrim').classList.remove('show'); $('#md').classList.remove('show'); $('#pd').classList.remove('show');
  $('#fc-line').parentElement.parentElement.classList.remove('scan');
}
function setFoodTotals() {
  $('#nu-cal').textContent = String(FOOD.cal); $('#nu-left').textContent = `${2000 - FOOD.cal} kcal left`;
  $('#nu-bar').style.width = Math.min(100, FOOD.cal / 20) + '%';
  $('#nu-c').textContent = `${FOOD.c} / 250 g`; $('#nu-bc').style.width = Math.min(100, FOOD.c / 2.5) + '%';
  $('#nu-f').textContent = `${FOOD.f} / 65 g`; $('#nu-bf').style.width = Math.min(100, FOOD.f / .65) + '%';
  $('#nu-p').textContent = `${FOOD.p} / 120 g`; $('#nu-bp').style.width = Math.min(100, FOOD.p / 1.2) + '%';
  $('#nu-bk-kcal').hidden = FOOD.cal === 0;
  $('#nu-bk-kcal').textContent = FOOD.cal + ' kcal';
}
function logFood(name, serving, cal, p, c, f) {
  FOOD.cal += cal; FOOD.p += p; FOOD.c += c; FOOD.f += f;
  const e = document.createElement('div'); e.className = 'nu-e';
  e.innerHTML = `<div><b>${name}</b><small>1 × ${serving} · ${cal} kcal</small></div>${icon('edit')}${icon('trash')}`;
  $('#nu-bk-list').appendChild(e); setFoodTotals();
}
function camMode(m) { const fc = $('#s-foodcam .fc'); fc.classList.remove('bar', 'lab', 'scan'); fc.classList.add(m); $('#fc-title').textContent = m === 'bar' ? 'Scan barcode' : 'Read label photo'; $('#fc-msg').textContent = m === 'bar' ? 'Point at the barcode and take a photo' : 'Fill the frame with the nutrition label'; fillBars(); }
async function camShoot(reading) {
  const fc = $('#s-foodcam .fc'); fc.classList.add('scan'); $('#fc-msg').textContent = reading;
  await sleep(SPEED < 1 ? 500 : 2000); fc.classList.remove('scan');
}
async function fillField(id, text) { const e = $('#' + id); e.classList.add('caret'); await typeInto(e, text, 22); e.classList.remove('caret'); e.closest('.md-f').classList.add('filled'); }
async function eliseTypes(text, time, ms = 1500) {
  if (duoVisible()) {   // Elise types on her own phone
    const s2 = $('#msg2-send');
    await typeInto($('#msg2-val'), text, 18); if (s2) s2.disabled = false; await sleep(220); $('#msg2-val').textContent = ''; if (s2) s2.disabled = true;
    return bubble('them', text, time);
  }
  const t = document.createElement('div'); t.className = 'typing'; t.innerHTML = '<i></i><i></i><i></i>';
  $('#msgs').appendChild(t); chatScroll(); await sleep(ms); t.remove(); return bubble('them', text, time);
}
async function noorSends(text, time) {
  await typeInto($('#msg-val'), text);
  await cue($('#msg-send'), true);
  $('#msg-val').textContent = ''; $('#msg-send').disabled = true;
  return bubble('me', text, time);
}

// ---------- Drawings (illustrative streets and a sample heart-rate line) ----------
/**
 * A light street map in the app's Mapbox light style, with the app's real marker kinds (assets/map/map.html):
 * live #e53935 (pulsing), last known #c52b25, own/blue #1a73e8 (+ heading cone), saved-address contact #314b28 rounded square,
 * directory place #258142 (breathing), saved place #c62828 with a gold #ffd54f ring; route #1a73e8 / casing #0d47a1 / glow #7DD3FC.
 * opts: string (a single live marker) or { markers:[{t,x,y,label,cone}], route:[[x,y]], trail:[[x,y]], acc:{x,y,r}, drawRoute }.
 */
function drawMap(svg, opts = {}) {
  if (typeof opts === 'string') opts = { markers: [{ t: 'live', x: 196, y: 230, label: opts }] };
  const vb = svg.viewBox.baseVal, W = vb.width || 390, H = vb.height || 600;
  const rnd = (i) => Math.abs((Math.sin(i * 91.7) * 43758.5) % 1);
  let h = `<rect width="${W}" height="${H}" fill="#f1ede4"/>`;
  h += `<rect x="${W * .58}" y="${H * .1}" width="${W * .3}" height="${H * .16}" rx="8" fill="#d6e5c6"/><rect x="${W * .06}" y="${H * .56}" width="${W * .24}" height="${H * .2}" rx="8" fill="#d6e5c6"/>`;
  h += `<path d="M-20 ${H * .88} C ${W * .25} ${H * .8}, ${W * .5} ${H * .95}, ${W + 20} ${H * .84}" stroke="#bcd8e8" stroke-width="30" fill="none"/>`;
  const roads = [], names = ['Harbord St', 'College St', 'Bloor St W'];
  for (let i = 0; i < Math.ceil(H / 46); i++) { const y = 18 + i * 46 + rnd(i) * 10; roads.push([`M-10 ${y} L${W + 10} ${y + rnd(i + 3) * 30 - 15}`, i % 4 === 1]); }
  for (let i = 0; i < 10; i++) { const x = 12 + i * 42 + rnd(i + 9) * 10; roads.push([`M${x} -10 L${x + rnd(i + 5) * 40 - 20} ${H + 10}`, i % 4 === 2]); }
  h += roads.map(([d, m]) => `<path d="${d}" stroke="#e0d9c8" stroke-width="${m ? 12 : 7}"/>`).join('');
  h += roads.map(([d, m]) => `<path d="${d}" stroke="${m ? '#fbf3d9' : '#fff'}" stroke-width="${m ? 9 : 4.5}"/>`).join('');
  [[0.06, 0.26, 0], [0.62, 0.47, 1], [0.08, 0.08, 2]].forEach(([fx, fy, n]) => { h += `<text x="${W * fx}" y="${H * fy}" font-size="9.5" fill="#8a8574" font-family="Roboto, system-ui" letter-spacing=".3">${names[n]}</text>`; });
  const pl = (pts) => pts.map((p) => p.join(',')).join(' ');
  // Stylized 3D foliage canopies inside the two green park blocks.
  const trees = [
    [W * .63, H * .14, 11], [W * .71, H * .18, 14], [W * .80, H * .15, 10], [W * .76, H * .22, 9],
    [W * .11, H * .62, 11], [W * .19, H * .68, 13], [W * .24, H * .61, 9], [W * .14, H * .72, 10],
  ];
  h += trees.map(([tx, ty, tr]) => `<ellipse cx="${(tx + 3).toFixed(1)}" cy="${(ty + 4).toFixed(1)}" rx="${tr}" ry="${(tr * .78).toFixed(1)}" fill="rgba(37,51,34,.12)"/><circle cx="${tx.toFixed(1)}" cy="${ty.toFixed(1)}" r="${tr}" fill="#b7d29d" stroke="#99b97d" stroke-width="1"/>`).join('');
  // 3D extruded building tiles (painted back-to-front by base y, matching Mapbox pitch styling).
  const dxK = -0.36, dyK = opts.pitch3d ? -1.05 : -0.68;
  const avoid = [...(opts.markers || []).map((m) => [m.x, m.y]), ...[[0.06, 0.26], [0.62, 0.47], [0.08, 0.08]].map(([fx, fy]) => [W * fx + 28, H * fy - 4])];
  const bldgs = [];
  for (let row = 0; row < Math.floor(H / 46); row++) {
    for (let col = 0; col < 9; col++) {
      const i = row * 11 + col;
      if (rnd(i + 17) < 0.34) continue;
      const cx = 32 + col * 42 + (rnd(i + 1) - 0.5) * 8;
      const cy = 38 + row * 46 + (rnd(i + 2) - 0.5) * 8;
      if (cy > H * 0.78) continue;
      if (cx > W * 0.53 && cx < W * 0.91 && cy > H * 0.07 && cy < H * 0.29) continue;
      if (cx > W * 0.03 && cx < W * 0.34 && cy > H * 0.53 && cy < H * 0.79) continue;
      if (avoid.some(([ax, ay]) => Math.hypot(cx - ax, cy - ay) < 34)) continue;
      const bw = 18 + rnd(i + 3) * 14, bd = 13 + rnd(i + 4) * 11;
      const tall = rnd(i + 5) > 0.72;
      const bh = (tall ? 18 + rnd(i + 6) * 16 : 7 + rnd(i + 6) * 9) * (opts.pitch3d ? 1.18 : 1);
      bldgs.push({ x: cx - bw / 2, y: cy - bd / 2, w: bw, d: bd, h: bh, tall });
    }
  }
  bldgs.sort((a, b) => (a.y + a.d) - (b.y + b.d));
  for (const b of bldgs) {
    const dx = b.h * dxK, dy = b.h * dyK;
    const x1 = b.x, y1 = b.y, x2 = b.x + b.w, y2 = b.y + b.d;
    const rx1 = x1 + dx, ry1 = y1 + dy, rx2 = x2 + dx, ry2 = y2 + dy;
    const f = (n) => n.toFixed(1);
    const sx = b.h * 0.28, sy = b.h * 0.16;
    h += `<polygon points="${f(x2)},${f(y1)} ${f(x2 + sx)},${f(y1 + sy)} ${f(x2 + sx)},${f(y2 + sy)} ${f(x1 + sx)},${f(y2 + sy)} ${f(x1)},${f(y2)} ${f(x2)},${f(y2)}" fill="rgba(37,51,34,.11)"/>`;
    h += `<polygon points="${f(x1)},${f(y2)} ${f(x2)},${f(y2)} ${f(rx2)},${f(ry2)} ${f(rx1)},${f(ry2)}" fill="${opts.pitch3d ? '#cbc3b1' : '#d6cfbf'}" stroke="#b9b09c" stroke-width=".6" stroke-linejoin="round"/>`;
    h += `<polygon points="${f(x2)},${f(y1)} ${f(x2)},${f(y2)} ${f(rx2)},${f(ry2)} ${f(rx2)},${f(ry1)}" fill="${opts.pitch3d ? '#dbd4c4' : '#e5dfd1'}" stroke="#bfb6a3" stroke-width=".6" stroke-linejoin="round"/>`;
    h += `<polygon points="${f(rx1)},${f(ry1)} ${f(rx2)},${f(ry1)} ${f(rx2)},${f(ry2)} ${f(rx1)},${f(ry2)}" fill="${b.tall ? '#faf7f0' : '#f4f0e6'}" stroke="#c4bca8" stroke-width=".8" stroke-linejoin="round"/>`;
    if (b.tall) {
      const pw = b.w * 0.46, pd = b.d * 0.44, ph = 5;
      const px = rx1 + (b.w - pw) * 0.45, py = ry1 + (b.d - pd) * 0.45;
      const prx = px + ph * dxK, pry = py + ph * dyK;
      h += `<polygon points="${f(px)},${f(py + pd)} ${f(px + pw)},${f(py + pd)} ${f(prx + pw)},${f(pry + pd)} ${f(prx)},${f(pry + pd)}" fill="#ccc4b2"/>`;
      h += `<rect x="${f(prx)}" y="${f(pry)}" width="${f(pw)}" height="${f(pd)}" fill="#fcfaf5" stroke="#c8c0ac" stroke-width=".6"/>`;
    }
  }
  if (opts.trail) h += `<polyline points="${pl(opts.trail)}" fill="none" stroke="#c52b25" stroke-width="3.2" stroke-linejoin="round" stroke-linecap="round" opacity=".78"/>`;
  if (opts.route) h += `<polyline class="rt" points="${pl(opts.route)}" fill="none" stroke="#7DD3FC" stroke-width="12" stroke-linejoin="round" stroke-linecap="round" opacity=".45"/>
    <polyline class="rt" points="${pl(opts.route)}" fill="none" stroke="#0d47a1" stroke-width="9" stroke-linejoin="round" stroke-linecap="round"/>
    <polyline class="rt" points="${pl(opts.route)}" fill="none" stroke="#1a73e8" stroke-width="6" stroke-linejoin="round" stroke-linecap="round"/>`;
  if (opts.acc) h += `<circle cx="${opts.acc.x}" cy="${opts.acc.y}" r="${opts.acc.r}" fill="#e53935" opacity=".1" stroke="#e53935" stroke-opacity=".35"/>`;
  const lab = (m) => m.label ? `<text x="${m.x}" y="${m.y - 16}" text-anchor="middle" font-size="12.5" font-weight="600" fill="#253322" stroke="#fff" stroke-width="3" paint-order="stroke" font-family="Roboto, system-ui">${m.label}</text>` : '';
  for (const m of opts.markers || []) {
    const { x, y } = m;
    if (m.t === 'live' || m.t === 'last') h += `${m.t === 'live' ? `<circle class="pulse" cx="${x}" cy="${y}" r="14" fill="#e53935" opacity=".25"/>` : ''}<circle cx="${x}" cy="${y}" r="7.5" fill="${m.t === 'live' ? '#e53935' : '#c52b25'}" stroke="#fff" stroke-width="2"/>`;
    else if (m.t === 'me') h += `${m.cone != null ? `<path d="M${x} ${y} L${x - 15} ${y - 34} Q${x} ${y - 40} ${x + 15} ${y - 34} Z" fill="#1a73e8" opacity=".22" transform="rotate(${m.cone} ${x} ${y})"/>` : ''}<circle class="bpulse" cx="${x}" cy="${y}" r="12" fill="#1a73e8" opacity=".18"/><circle cx="${x}" cy="${y}" r="7.5" fill="#1a73e8" stroke="#fff" stroke-width="2.5"/>`;
    else if (m.t === 'addr') h += `<rect x="${x - 8}" y="${y - 8}" width="16" height="16" rx="4.5" fill="#314b28" stroke="#fff" stroke-width="2"/>`;
    else if (m.t === 'place') h += `<circle class="breath" cx="${x}" cy="${y}" r="7" fill="#258142" stroke="#fff" stroke-width="2"/><circle cx="${x}" cy="${y}" r="9" fill="none" stroke="#175c2c" stroke-width="2"/>`;
    else if (m.t === 'saved') h += `<circle cx="${x}" cy="${y}" r="12" fill="#ffd54f" stroke="rgba(0,0,0,.25)" stroke-width="1"/><circle cx="${x}" cy="${y}" r="8" fill="#c62828" stroke="#fff" stroke-width="2"/>`;
    else if (m.t === 'pin') h += `<path d="M${x} ${y} C${x - 3} ${y - 9} ${x - 11} ${y - 14} ${x - 11} ${y - 22} a11 11 0 0 1 22 0 C${x + 11} ${y - 14} ${x + 3} ${y - 9} ${x} ${y}Z" fill="#c52b25" stroke="#fff" stroke-width="2"/><circle cx="${x}" cy="${y - 22}" r="4" fill="#fff"/>`;
    h += lab(m);
  }
  svg.innerHTML = h;
  if (!REDUCED) {
    $$('.pulse', svg).forEach((c) => c.animate([{ r: 8, opacity: .45 }, { r: 26, opacity: 0 }], { duration: 2400, iterations: Infinity, easing: 'ease-out' }));
    $$('.bpulse', svg).forEach((c) => c.animate([{ r: 8, opacity: .35 }, { r: 20, opacity: 0 }], { duration: 2400, iterations: Infinity, easing: 'ease-out' }));
    $$('.breath', svg).forEach((c) => c.animate([{ opacity: .78 }, { opacity: 1 }, { opacity: .78 }], { duration: 3600, iterations: Infinity }));
  }
  if (opts.route && opts.drawRoute) $$('.rt', svg).forEach((r) => { r.setAttribute('pathLength', '1'); r.style.strokeDasharray = '1'; r.animate([{ strokeDashoffset: 1 }, { strokeDashoffset: 0 }], { duration: 1300 * Math.max(SPEED, .3), fill: 'forwards', easing: 'cubic-bezier(.65,0,.35,1)' }); });
}
/** An invisible button over an SVG map point (viewBox units), so a cue can ring it. Call while the screen is visible. */
function mapHotspot(svg, x, y, id) {
  const host = svg.closest('.map');
  for (const old of $$('.mhot', host)) old.parentNode.removeChild(old);
  const m = svg.getScreenCTM(), hr = host.getBoundingClientRect(), k = hr.width / host.offsetWidth || 1;
  const pt = new DOMPoint(x, y).matrixTransform(m);
  const b = document.createElement('button'); b.className = 'mhot'; if (id) b.id = id;
  b.style.left = `${(pt.x - hr.left) / k}px`; b.style.top = `${(pt.y - hr.top) / k}px`;
  host.appendChild(b); return b;
}
function drawHr() {
  const days = [
    [60, 128], [62, 134], [58, 121], [64, 140], [59, 132], [61, 126], [63, 144],
    [57, 119], [60, 137], [62, 142], [58, 131], [61, 146], [59, 139], [58, 151],
  ];
  const yv = (v) => 156 - (v - 45) * 1.05;
  const colW = (320 - 44) / 14;
  const grid = [50, 75, 100, 125, 150, 175].map((v) =>
    `<text x="34" y="${yv(v) + 4}" text-anchor="end" font-size="10.5" fill="#39492D" font-family="Roboto, system-ui">${v}</text><line x1="42" x2="318" y1="${yv(v)}" y2="${yv(v)}" stroke="#DBE8D4" stroke-width="1"/>`
  ).join('');
  const selX = 44 + 13 * colW;
  const hl = `<rect x="${(selX - colW * .42).toFixed(1)}" y="10" width="${(colW * .84).toFixed(1)}" height="148" rx="6" fill="#DBE8D4" opacity=".58"/><line x1="${(selX - colW * .35).toFixed(1)}" x2="${(selX + colW * .35).toFixed(1)}" y1="158" y2="158" stroke="#354E2C" stroke-width="3" stroke-linecap="round"/>`;
  const bars = days.map(([lo, hi], i) => {
    const x = 44 + i * colW, sel = i === 13;
    return `<line class="hrb" x1="${x.toFixed(1)}" x2="${x.toFixed(1)}" y1="${yv(lo).toFixed(1)}" y2="${yv(hi).toFixed(1)}" stroke="${sel ? '#354E2C' : '#68745F'}" stroke-width="${sel ? 11 : 7.5}" stroke-linecap="round"/><circle cx="${x.toFixed(1)}" cy="${yv(hi).toFixed(1)}" r="${sel ? 4.5 : 3}" fill="${sel ? '#FAF9F5' : '#354E2C'}"/>`;
  }).join('');
  $('#hr-chart').innerHTML = `${grid}${hl}${bars}`;
  $('#hr-days').innerHTML = Array.from({ length: 14 }, (_, i) => {
    const d = 17 + i;
    return `<span class="${i === 13 ? 'on' : ''}">${d}</span>`;
  }).join('');
}

// ---------- Support menu ----------
async function openSupport(pick, words) {
  if (current?.id !== 's-home') { show('s-home', 'sink'); await sleep(260); }
  if (words) say(words);
  const fab = $('#fab');
  await stepTap(fab, 320, true);
  fab.classList.add('open'); $('#support').classList.add('show'); $('#scrim').classList.add('show');
  await sleep(240);
  await stepTap($(pick), 340, true);
  closeSupport();
}
function closeSupport() { $('#fab').classList.remove('open'); $('#support').classList.remove('show'); $('#scrim').classList.remove('show'); }
/** Unlock without re-telling it: the PIN fills itself, then home. */
async function quietUnlock(words) {
  if (words) say(words);
  await role('branch');
  $$('#dots i').forEach((d) => d.classList.remove('f')); $('#dots').classList.remove('ok'); $('#unlock').disabled = true;
  show('s-pin');
  await sleep(400);
  for (const d of $$('#dots i')) { await sleep(130); d.classList.add('f'); }
  $('#dots').classList.add('ok');
  await sleep(350);
  closeSupport();
  await flashTo('s-home');
  await finishSpeech();
  await sleep(220);
}

// ---------- Small scene helpers ----------
function resetDigest() {
  $('#dd-q').textContent = ''; $('#dd-search').classList.remove('typed', 'focus');
  $('#dd-hero').classList.remove('hide'); $$('#dd-results .dd-story').forEach((s) => s.classList.remove('hide', 'hit'));
}
async function typeSearch(text, per = 90) {
  const box = $('#dd-search'), q = $('#dd-q');
  box.classList.add('focus', 'typed'); q.classList.add('caret');
  for (let i = 1; i <= text.length; i++) { q.textContent = text.slice(0, i); await sleep(per); }
  q.classList.remove('caret');
}
/** NewsFeedScreen.visibleArticles: non-matching text filters the loaded stories by title or source; the hero hides while searching. */
function filterStories(term) {
  $('#dd-hero').classList.toggle('hide', !!term);
  $$('#dd-results .dd-story').forEach((s) => { const hit = !term || s.textContent.toLowerCase().includes(term.toLowerCase()); s.classList.toggle('hide', !hit); s.classList.toggle('hit', hit && !!term); });
}
function resetPlan(staff = false) {
  $('#ck-pass').classList.remove('on'); setProgress(11);
  $('#consult-st').textContent = ''; $('#consult-btn').textContent = 'Request consultation'; $('#consult-open').hidden = true;
  $('#consult-sc-wrap').hidden = true; $('#consult-add-elise').classList.remove('on');
  $('#share-elise').classList.remove('on');
  $('#plan-title').textContent = staff ? 'Consult Ticket #7' : 'Safety plan';
  $('#plan-sub').hidden = !staff;
  $('#consult-card').hidden = staff; $('#share-card').hidden = staff; $('#mark-bar').hidden = !staff;
  $('#mc-dlg').classList.remove('show'); $('#mc-scrim').classList.remove('show');
}
function setProgress(all) { $('#p-all').textContent = all; $('#pb-all').style.width = (all / 31 * 100).toFixed(1) + '%'; }
function showMsgsTab(t) {
  $('#tab-dms').classList.toggle('on', t === 'dms'); $('#tab-tix').classList.toggle('on', t === 'tix');
  $('#pane-dms').hidden = t !== 'dms'; $('#pane-tix').hidden = t !== 'tix';
}
function ticketBubble(text, time) {
  const b = document.createElement('div'); b.className = 'bubble them';
  b.innerHTML = `<b>Olive Staff</b>${text}<small>Dec 3, ${time}</small>`;
  $('#tk-msgs').appendChild(b); return b;
}
function resetAlert() {
  $('#alert').classList.remove('resolved');
  $('#n-active').textContent = '1'; $('#n-res').textContent = '0'; $('#n-active').classList.add('hot');
  $('#seg-active').classList.add('on'); $('#seg-res').classList.remove('on');
}
function setStatus(id, text) { $(id).textContent = text; }

// ---------- The story: four days with Noor ----------
// ---------- Onboarding pages (AccountSignInAndRegistration.kt, AccountProfileSetup.kt, AppPinSetup) ----------
const fld = (i, label, extra = '') => `<div class="a-field ${extra}"><label>${label}</label><span class="val" id="ob-f${i}"></span></div>`;
const reqB = (...items) => `<div class="req-list">${items.map((t) => `<div class="req"><i>•</i><span>${t}</span></div>`).join('')}</div>`;
function obBranch(n) {
  const pts = [[32, 62], [78, 49], [124, 38], [170, 32], [216, 30], [262, 34], [308, 41]];
  const leaves = pts.slice(0, -1).map(([x, y], i) => {
    const dir = i % 2 ? 1 : -1;
    return `<ellipse cx="${x + 22}" cy="${y + dir * 13}" rx="9" ry="4.5" transform="rotate(${dir * 28} ${x + 22} ${y + dir * 13})" fill="${i < n - 1 ? '#55622C' : '#CDE0C3'}"/>`;
  }).join('');
  const olives = pts.map(([x, y], i) => {
    const st = i < n - 1 ? 'done' : i === n - 1 ? 'act' : 'pend';
    const dy = i % 2 ? -15 : 15;
    const fill = st === 'done' ? '#354E2C' : st === 'act' ? '#CDE0C3' : '#F3F6EE';
    const stroke = st === 'done' ? '#354E2C' : st === 'act' ? '#354E2C' : '#9EB095';
    const sw = st === 'act' ? 2.4 : 1.5;
    const tc = st === 'done' ? '#FFFFFF' : st === 'act' ? '#253322' : '#39492D';
    const rx = st === 'act' ? 14 : 12, ry = st === 'act' ? 18 : 15.5;
    return `<g transform="translate(${x} ${y + dy}) rotate(${i % 2 ? -14 : 14})"><ellipse cx="0" cy="0" rx="${rx}" ry="${ry}" fill="${fill}" stroke="${stroke}" stroke-width="${sw}"/><text x="0" y="4.5" text-anchor="middle" font-size="12" font-weight="700" fill="${tc}" transform="rotate(${i % 2 ? 14 : -14})">${i + 1}</text></g>`;
  }).join('');
  return `<svg class="ob-branch" viewBox="0 0 340 94" aria-hidden="true"><path d="M16 70 Q 150 20 326 42" stroke="#7A5326" stroke-width="3" stroke-linecap="round" fill="none"/>${leaves}${olives}</svg>`;
}
const OBP = {
  1: { h: 'Create your User account', sub: 'Use these credentials when setting up another device.', req: 0, next: 'Create account',
    body: () => `${fld(0, 'Username')}${reqB('8–24 characters', 'Letters, numbers or _', 'At least 1 letter')}${fld(1, 'Password', 'eye')}${reqB('8–24 characters', 'At least 1 letter', 'At least 1 number', 'At least 1 special character', 'Password must not contain your username.')}${fld(2, 'Confirm password', 'eye')}${reqB('Passwords match')}` },
  2: { h: 'Your profile', sub: 'Personal details', req: 3, next: 'Next',
    body: () => `${fld(0, 'Full name (required)')}<div class="ob-bday"><small>Date of birth (required)</small><span class="a-btn out wide" id="ob-bday-btn"><span id="ob-f1">Select date of birth</span></span></div>${fld(4, 'Email (optional)')}<hr class="a-div"><h4>Names of people experiencing abuse (optional)</h4>${fld(5, 'Person 1 name')}${fld(6, 'Person 1 age (optional)')}<span class="a-btn out sm"><i data-ic="plus"></i>Add another person</span>${fld(2, 'Abuser’s name (optional)')}${fld(3, 'Brief description (optional)', 'tall')}<small class="a-muted">If you choose to share, describe what is happening, such as physical, emotional, or financial harm.</small>` },
  3: { h: 'Your profile', sub: 'Location', req: 5, next: 'Next',
    body: () => `<p class="a-muted">Only your city is required.</p>${fld(1, 'Street address (optional)')}${fld(2, 'Apartment / unit (optional)')}${fld(0, 'City (required)')}${fld(3, 'Province / state (optional)')}${fld(4, 'Postal / ZIP code (optional)')}${fld(5, 'Country (optional)')}` },
  4: { h: 'Your profile', sub: 'Safe entry & cover', req: 6, next: 'Next',
    body: () => `${fld(0, 'Trigger word or phrase', 'eye')}${reqB('3–64 characters')}<hr class="a-div"><h4>Choose your cover app</h4><small class="a-muted">The app stays open. Its icon and name update after you return to the Home screen.</small><div class="ob-cov-list" id="ob-cover-f"><span class="a-btn out wide ob-cov on" id="ob-c-news">${icon('news')}News App · Daily Digest</span><button class="a-btn out wide ob-cov" id="ob-c-fit">${icon('dumbbell')}Olive Fitness</button></div><small class="a-muted">Name and icon update after leaving the app.</small><hr class="a-div"><h4>Safe contacts · optional</h4><small class="a-muted">Add one or more trusted people. Olive never contacts them automatically.</small>${fld(2, 'Contact name (optional)')}${fld(3, 'Relationship (optional)')}${fld(4, 'Phone or email (optional)')}<span class="a-btn out sm"><i data-ic="plus"></i>Add another contact</span>` },
  5: { h: 'Your profile', sub: 'Invite code', req: 7, next: 'Next',
    body: () => `<div class="a-ocard"><small>Have an invite code? (optional)</small><div class="row-sb">${fld(0, 'Invite code', 'mini')}<button class="a-btn sm" id="ob-conn">Add connection</button></div><p class="rc-ok" id="ob-conn-ok" hidden>Connected with Elise. You can add another code.</p></div>` },
  7: { h: 'Protect your safe area', sub: 'Create a separate 4–6 digit app PIN. Avoid using your phone’s PIN.', req: 7, next: 'Finish',
    body: () => `${fld(0, '4–6 digit PIN', 'eye')}<div class="req" id="ob-req7"><i>•</i><span>4–6 digits</span></div>${fld(1, 'Confirm PIN', 'eye')}${reqB('PINs match')}` },
};
function obRender(n) {
  const p = OBP[n];
  $('#ob-h').textContent = p.h; $('#ob-sub').textContent = p.sub;
  $('#ob-body').innerHTML = p.body(); hydrateIcons($('#ob-body'));
  $('#ob-scroll').scrollTop = 0;
  $('#ob-dots').innerHTML = obBranch(n);
  $('#ob-step').textContent = `Step ${n} of 7`;
  $('#ob-reqc').textContent = `${p.req} of 9 required`;
  $('#ob-next').innerHTML = `${p.next} ${icon('arrow')}`;
  $('#ob-scrim').classList.remove('show'); $('#ob-cover').classList.remove('show');
}
const obFill = (i, text, per = 15) => typeInto($(`#ob-f${i}`), text, per);

const B = {
  // ===== Monday morning: the cover, the trigger word, the door, the room =====
  // ===== Part one: reaching out =====
  async reach() {
    setBeat('reach'); await device('phone'); await role('branch'); setClock('9:05');
    await dayCard('Part one', '', 'Reaching out', 'night');
    await device('laptop');
    $('#s-getapp').classList.remove('qr');
    show('s-getapp', 'fade');
    await sleep(200);
    await line('Home is supposed to feel safe. For Noor, it doesn’t.', 'top');
    say('After experiencing violence at home, she reaches out to a support organization, where an advocate introduces her to Olive Branch.', 'top', '#ga-android');
    await sleep(3600);
    $('#s-getapp').classList.add('qr');
    await finishSpeech();
    await line('A simple QR code is all she needs to get started.', 'top', '#ga-android');
    return B.onboard();
  },
  // ===== Part three: the cover apps (a glance, to show each works as a real app on its own) =====
  async cnews() {
    setBeat('cnews'); await device('phone'); await role('digest'); setClock('7:12'); resetDigest();
    await dayCard('Part three', '', 'Daily Digest', 'morning');
    show('s-digest', 'fade');
    await sleep(160);
    await line('On the outside, Olive looks like an everyday app.', undefined, ['#s-digest .dd-brand', '#dd-hero']);
    say('Daily Digest lets her browse and search real news stories without drawing attention.');
    await stepTap($('#dd-search'), 650);
    await typeSearch('library');
    filterStories('library');
    await finishSpeech();
    await sleep(180);
    resetDigest();
    return B.cfit();
  },
  async cfit() {
    setBeat('cfit'); await device('phone'); await role('fitness'); setClock('7:30');
    show('s-fit', 'fade');
    await sleep(160);
    say('Olive Fitness offers step tracking, workouts, personal goals, an AI coach, and a companion smartwatch app.', undefined, ['.fit-tabs', '.fit-sum']);
    await sleep(3200);
    show('s-watch', 'fade'); $('#w-val').style.strokeDashoffset = 263.9;
    await device('watch');
    $('#w-val').style.strokeDashoffset = (263.9 * (1 - 0.81)).toFixed(1);
    await finishSpeech();
    await sleep(220);
    await device('phone');
    show('s-fit', 'fade');
    await sleep(140);
    await stepTap($('#fit-vitals-tab'), 240);
    show('s-fitvitals'); drawHr();
    await sleep(140);
    return B.food();
  },
  async cweb() {
    setBeat('cweb'); await role('grove');
    $('#grove-panel').classList.remove('show');
    show('s-grove', 'fade');
    await device('laptop');
    await sleep(180);
    await line('And on the web, Little Grove offers six casual games.', 'top');
    await line('These aren’t just disguises. They’re fully functional everyday tools.', 'top');
    return B.monday();
  },
  // ===== Part two: onboarding =====
  async onboard() {
    setBeat('onboard'); await device('phone'); await role('branch'); setClock('7:02');
    await dayCard('Part two', '', 'Setting it up', 'night');
    obRender(1); show('s-ob', 'fade');
    await sleep(160);
    say('Together, they create her account, enter a few personal details, and choose a private trigger word.', undefined, '#ob-body');
    await obFill(0, 'noor', 10); await obFill(1, '••••••••••', 7); await obFill(2, '••••••••••', 7);
    await stepTap($('#ob-next'), 260, true);
    obRender(2);
    await obFill(0, 'Noor', 10); await obFill(1, 'March 14, 1996', 9);
    await stepTap($('#ob-next'), 260, true);
    obRender(3);
    await obFill(0, 'Toronto', 10);
    await stepTap($('#ob-next'), 260, true);
    obRender(4);
    await obFill(0, 'bluebird', 12);
    await finishSpeech();
    say('Available in five languages, Olive adapts to her device and lets her choose how the app appears.', undefined, '#ob-c-fit');
    await stepTap($('#ob-c-fit'), 1500, true);
    $('#ob-c-news').classList.remove('on'); $('#ob-c-fit').classList.add('on');
    await finishSpeech();
    say('She can add trusted contacts and connect with friends using an invite code.', undefined, '#ob-f2');
    await obFill(2, 'Elise', 10); await obFill(3, 'Friend', 10);
    await stepTap($('#ob-next'), 240, true);
    obRender(5);
    await obFill(0, 'K7M2 9QX4', 12);
    await stepTap($('#ob-conn'), 260, true);
    $('#ob-conn-ok').hidden = false;
    await finishSpeech();
    await stepTap($('#ob-next'), 240, true);
    $$('#s-quest .q-opt.cb').forEach((x) => x.classList.remove('on'));
    $('#q-prog').innerHTML = `${obBranch(6)}<div class="onb-meta"><small>Step 6 of 7</small><small>7 of 9 required</small></div>`;
    show('s-quest', 'push');
    await sleep(180);
    say('A short questionnaire helps personalize her safety plan, from protecting her digital privacy to preparing documents and arranging a safe place to stay.', undefined, '#q-abuse');
    for (const id of ['#q-a1', '#q-a2', '#q-d3', '#q-f2', '#q-t2', '#q-c3', '#q-c4']) { $(id).scrollIntoView({ block: 'center', behavior: REDUCED ? 'auto' : 'smooth' }); $(id).classList.add('on'); await sleep(620); }
    $('#q-apply').scrollIntoView({ block: 'center', behavior: REDUCED ? 'auto' : 'smooth' });
    await stepTap($('#q-apply'), 450, true);
    toast('Plan updated');
    await finishSpeech();
    unsay();
    await sleep(140);
    obRender(7); show('s-ob', 'push');
    await sleep(160);
    say('Finally, she creates a separate PIN. Her private space is ready.', undefined, '#ob-f0');
    await obFill(0, '••••••', 12); await obFill(1, '••••••', 12);
    await stepTap($('#ob-next'), 360, true);
    await finishSpeech();
    await sleep(140);
    return B.cnews();
  },
  // ===== Part four: getting in =====
  async monday() {
    setBeat('monday'); await device('phone'); await role('digest'); setClock('7:12'); resetDigest();
    await dayCard('Part four', '', 'Getting in', 'morning');
    show('s-digest', 'fade');
    await sleep(160);
    await line('Monday morning. Noor needs to access her private space.', undefined, '#dd-search');
    say('She opens the news app and searches for a word only she knows.', undefined, '#dd-search');
    await stepTap($('#dd-search'), 650);
    $('#dd-q').textContent = ''; filterStories('');
    await typeSearch('bluebird', 100);
    await finishSpeech();
    await sleep(140);
    resetDigest();
    return B.pin();
  },
  async pin() {
    setBeat('pin'); await device('phone'); await role('branch');
    $$('#dots i').forEach((d) => d.classList.remove('f')); $('#dots').classList.remove('ok'); $('#unlock').disabled = true;
    show('s-pin', 'zoom');
    await sleep(180);
    say('The search disappears, revealing a private PIN screen.', 'bottom', '#dots');
    for (const d of $$('#dots i')) { await sleep(150); d.classList.add('f'); }
    await finishSpeech();
    say('Repeated incorrect attempts return the app to its cover and progressively extend the lockout.');
    await sleep(2800);
    await stepTap($('#unlock'), 360, true);
    await finishSpeech();
    unsay();
    $('#dots').classList.add('ok');
    await sleep(220);
    await flashTo('s-home');
    return B.home();
  },
  async home() {
    setBeat('home'); await role('branch'); closeSupport();
    if (current?.id !== 's-home') show('s-home', 'fade');
    await sleep(160);
    await line('Behind the headlines is Olive Branch.', undefined, ['#t-notes', '#t-msgs', '#t-plan', '#t-docs']);
    say('And if someone walks into the room, Quick Exit immediately locks her private space and returns her to the cover.');
    $('#qx-home').animate([{ transform: 'scale(1)' }, { transform: 'scale(1.06)' }, { transform: 'scale(1)' }], { duration: 600 * SPEED, iterations: 2 });
    await sleep(2200);
    await stepTap($('#qx-home'), 360, true);
    await role('digest');
    await flashTo('s-digest');
    await finishSpeech();
    unsay();
    await sleep(120);
    return B.evening();
  },
  // ===== Monday evening: the olive, account activity, the disguise changes =====
  async evening() {
    setBeat('evening'); await device('phone'); setClock('6:41'); resetDigest(); await role('digest');
    await dayCard('Monday', '6:40 PM', 'Account activity & covers', 'evening');
    show('s-digest', 'fade');
    await sleep(140);
    say('That evening, Noor uses her other way in: double-tapping the small olive.');
    await stepTap($('#dd-account'), 320);
    show('s-account');
    await sleep(220);
    $('#s-account .scroll').scrollTo({ top: 500, behavior: REDUCED ? 'auto' : 'smooth' });
    await stepTap($('#olive'), 650, true);
    await quietUnlock();
    await stepTap($('#home-activity'), 240, true);
    unsay();
    show('s-activity');
    await sleep(200);
    await line('Her account activity reveals two unsuccessful PIN attempts while her phone was unattended.', undefined, () => $$('#s-activity .act2').slice(1, 3));
    show('s-home', 'sink');
    await sleep(160);
    say('Feeling uncomfortable keeping the news app, she switches to Olive Fitness.');
    $('#pick-news').classList.add('on'); $('#pick-fit').classList.remove('on');
    showSettingsTab('profile');
    await stepTap($('#home-set'), 300, true);
    show('s-settings');
    await sleep(180);
    await stepTap($('#pick-fit'), 420, true);
    $('#pick-news').classList.remove('on'); $('#pick-fit').classList.add('on');
    toast('Icon and name update on the Home screen', 2200);
    await finishSpeech();
    await stepTap($('#st-privacy'), 240);
    showSettingsTab('privacy');
    await sleep(140);
    await line('Screen capture protection and automatic locking provide additional privacy.', undefined, () => $$('#set-privacy > *').slice(0, 3));
    await stepTap($('#qx-set'), 280, true);
    unsay();
    await role('fitness');
    await flashTo('s-fit');
    await sleep(140);
    return B.recoveryset();
  },
  async recoveryset() {
    setBeat('recoveryset'); await device('phone'); await role('branch'); setClock('7:41');
    await quietUnlock();
    await stepTap($('#home-set'), 260, true);
    show('s-recset');
    await sleep(200);
    await line('Even if something happens to her phone, her encrypted conversations and documents can be recovered using her account password.', undefined, '#rc-card');
    return B.broken();
  },
  async broken() {
    setBeat('broken'); await device('phone'); await role('branch'); setClock('10:20');
    await dayCard('Monday', '10:20 PM', 'The worst night', 'night');
    show('s-cracked', 'fade');
    await sleep(600);
    await line('Later that night, an argument leaves her phone shattered.');
    await line('But losing her phone doesn’t mean losing everything she’s trusted Olive with.');
    return B.recovery();
  },
  // ===== Tuesday: the web, on a public computer =====
  async recovery() {
    setBeat('recovery'); setClock('12:31');
    await dayCard('Tuesday', '12:30 PM', 'A computer at the library', 'day');
    await role('grove');
    for (const id of ['#ws-modal', '#ws-scrim']) $(id).classList.remove('show');
    for (const id of ['#ws-u', '#ws-p', '#ws-up']) $(id).textContent = '';
    $('#grove-panel').classList.remove('show');
    show('s-grove', 'fade');
    await device('laptop');
    await sleep(160);
    await line('The next day, Noor visits the library.', 'top');
    say('Through Little Grove, she signs in and restores access to her encrypted information.', 'top');
    await stepTap($('#grove-acct'), 420);
    $('#grove-panel').classList.add('show');
    await stepTap($('#grove-olive'), 420, true);
    show('s-websign', 'fade');
    await sleep(160);
    await typeInto($('#ws-u'), 'noor', 24); await typeInto($('#ws-p'), '••••••••••', 12);
    await stepTap($('#ws-go'), 300, true);
    $('#ws-scrim').classList.add('show'); $('#ws-modal').classList.add('show');
    await sleep(160);
    await typeInto($('#ws-up'), '••••••••••', 12);
    await stepTap($('#ws-unlock'), 320, true);
    $('#ws-scrim').classList.remove('show'); $('#ws-modal').classList.remove('show');
    show('s-webhome', 'fade');
    await finishSpeech();
    await sleep(200);
    $$('#s-webhome .wb-tile').slice(0, 2).forEach((x) => x.classList.add('pop'));
    await line('Her safety tools, conversations, and documents are available again, right from the browser.', 'top', '#wh-msgs');
    $$('#s-webhome .wb-tile').forEach((x) => x.classList.remove('pop'));
    return B.wednesday();
  },
  // ===== Tuesday night: writing it down, sharing it safely, keeping papers =====
  async wednesday() {
    setBeat('wednesday'); setClock('11:41');
    await dayCard('Tuesday', '11:40 PM', 'Writing it down', 'night');
    await device('phone'); await role('fitness');
    show('s-fit', 'fade');
    await sleep(140);
    say('By Tuesday evening, her friend Elise has lent her a spare phone.');
    await stepTap($('#fit-gear'), 340, true);
    $('#veil').classList.remove('on'); $('#veil-text').innerHTML = '';
    show('s-fitset');
    await sleep(160);
    await stepTap($('#olive2'), 340, true);
    await quietUnlock();
    await finishSpeech();
    say('Noor begins documenting what happened, recording the time, location, details, and supporting evidence.');
    await stepTap($('#t-notes'), 400, true);
    show('s-notes');
    await sleep(180);
    await stepTap($('#e-inc'), 420, true);
    $('#ns-elise').classList.remove('on'); $('#ns-sheet').classList.remove('show'); $('#ns-scrim').classList.remove('show');
    drawMap($('#inc-svg'), { markers: [{ t: 'pin', x: 195, y: 92 }] });
    show('s-incident');
    await finishSpeech();
    await line('Every edit is logged.');
    say('She can keep these records private or securely share them with someone she trusts, with the ability to revoke access.', undefined, '#ns-elise');
    await stepTap($('#inc-share'), 900, true);
    $('#ns-sheet').classList.add('show'); $('#ns-scrim').classList.add('show');
    await stepTap($('#ns-elise'), 1200, true);
    $('#ns-elise').classList.add('on');
    await finishSpeech();
    await stepTap($('#ns-done'), 240, true);
    $('#ns-sheet').classList.remove('show'); $('#ns-scrim').classList.remove('show');
    await stepTap($('#inc-save'), 240, true);
    unsay();
    toast('Saved');
    return B.docs();
  },
  async docs() {
    setBeat('docs'); await device('phone'); await role('branch');
    show('s-home', 'sink');
    await sleep(140);
    say('She also starts gathering important documents.');
    await stepTap($('#t-docs'), 420, true);
    $('#up-sheet').classList.remove('show'); $('#doc-scrim').classList.remove('show');
    show('s-docs');
    await finishSpeech();
    say('Olive’s private camera captures photos, videos, and searchable documents without saving anything to her regular phone gallery.', 'top');
    await stepTap($('#doc-upload'), 500, true);
    $('#up-sheet').classList.add('show'); $('#doc-scrim').classList.add('show');
    await stepTap($('#up-cam'), 500, true);
    const cv = $('#cam-view');
    $('#cam-review').classList.remove('show'); $('#cam-saving').classList.remove('show');
    cv.classList.remove('review', 'snap'); $('#cam-busy').classList.remove('show'); $('#cam-ctl').classList.remove('hide');
    show('s-camera');
    await sleep(180);
    await stepTap($('#shutter'), 750, true);
    void cv.offsetWidth; cv.classList.add('snap'); stageCue('doc_scan');
    $('#cam-busy').classList.add('show');
    await finishSpeech();
    $('#cam-busy').classList.remove('show'); $('#cam-ctl').classList.add('hide');
    cv.classList.add('review');
    await sleep(240);
    $('#cam-review').classList.add('show');
    say('Document recognition happens directly on her device, and saved files are encrypted.', 'top', '#cam-doc');
    await stepTap($('#cam-save'), 1800, true);
    $('#cam-saving').classList.add('show');
    await finishSpeech();
    await sleep(160);
    unsay();
    return B.setup();
  },
  async setup() {
    setBeat('setup'); await device('phone'); await role('branch'); setClock('9:10');
    $('#s-theme').classList.remove('dk'); $('#pc').classList.remove('pull');
    show('s-theme', 'fade');
    await sleep(220);
    say('A pull of the lamp chain switches to dark mode, while an interactive walkthrough helps her find unfamiliar features.', undefined, '#pc-fob');
    await stepTap($('#pc-fob'), 850, true);
    $('#pc').classList.add('pull'); setTimeout(() => $('#pc').classList.remove('pull'), 500);
    $('#s-theme').classList.add('dk'); $('#th-sys').classList.remove('on'); $('#th-dark').classList.add('on');
    stageCue('lamp_pull');
    await sleep(1100);
    $('#s-theme').classList.remove('dk'); $('#th-dark').classList.remove('on'); $('#th-sys').classList.add('on');
    stageCue('lamp_pull');
    show('s-walk', 'push');
    $('#wk-coach').classList.remove('show');
    await sleep(200);
    $('#wk-coach').classList.add('show');
    await stepTap($('#wk-next'), 1200, true); $('#wk-n').textContent = 2;
    await finishSpeech();
    unsay();
    $('#wk-coach').classList.remove('show');
    return B.chat();
  },
  // ===== Part three continued: nutrition & food logging (only the Nutrition Facts label shown while mentioning both) =====
  async food() {
    setBeat('food'); await device('phone'); await role('fitness'); setClock('7:48');
    resetFood();
    if (current?.id !== 's-fitvitals') show('s-fitvitals', 'fade');
    await sleep(140);
    say('She can even log meals by scanning barcodes or nutrition labels directly on her phone.', undefined, '#nu-sum');
    await stepTap($('#fv-nut-tab'), 240, true);
    show('s-nutri');
    await sleep(140);
    await stepTap($('#nu-log-bk'), 260, true);
    show('s-findfood');
    await sleep(140);
    await stepTap($('#ff-manual'), 280, true);
    $('#ff-val').textContent = ''; $('#ff-res').innerHTML = ''; $('#ff-cam').hidden = true; $('#ff-chip-b').classList.remove('on'); $('#ff-chip-s').classList.add('on'); $('#ff-label').textContent = 'Search foods and brands';
    $('#ff-scrim').classList.add('show'); $('#md').classList.add('show');
    await sleep(120);
    await fillField('md-name', 'Homemade oat bar');
    await stepTap($('#md-cam'), 260, true);
    camMode('lab'); show('s-foodcam', 'zoom');
    await sleep(180);
    await stepTap($('#fc-shutter'), 300, true);
    await camShoot('Reading label…');
    show('s-findfood', 'fade');
    await sleep(140);
    $('#md-note').hidden = false; $('#md-more').textContent = 'Fewer nutrients';
    $('#md-extra').classList.add('show');
    for (const [id, v] of [['md-serving', '1 bar (45 g)'], ['md-cal', '210'], ['md-pro', '5'], ['md-car', '31'], ['md-fat', '8'], ['md-sat', '1'], ['md-tra', '0'], ['md-fib', '4'], ['md-sug', '9'], ['md-sod', '60'], ['md-cho', '0'], ['md-pot', '140']]) await fillField(id, v);
    await stepTap($('#md-cont'), 380, true);
    $('#md').classList.remove('show');
    $('#pd-name').textContent = 'Homemade oat bar'; $('#pd-macros').textContent = '1 bar (45 g) · 210 kcal · P 5 g · C 31 g · F 8 g'; $('#pd-por').textContent = '1 bar (45 g)';
    $('#pd').classList.add('show');
    await stepTap($('#pd-add'), 320, true);
    $('#ff-scrim').classList.remove('show'); $('#pd').classList.remove('show');
    show('s-nutri');
    await sleep(160);
    logFood('Homemade oat bar', '1 bar (45 g)', 210, 5, 31, 8);
    await finishSpeech();
    await sleep(200 * SPEED);
    unsay();
    return B.cweb();
  },
  // ===== Wednesday evening: asking for help =====
  async chat() {
    setBeat('chat'); await device('phone'); setClock('8:03');
    setCallActive(false, false);
    $('#cv-name').textContent = 'Elise'; $('#cv-sub').textContent = '2 members'; $('#cv-av').innerHTML = icon('person') + '<em></em>';
    $('#msg-val').textContent = ''; $('#msg2-val').textContent = ''; $('#msg-send').disabled = true;
    if ($('#msg2-send')) $('#msg2-send').disabled = true;
    await dayCard('Wednesday', '8:00 PM', 'Asking for help', 'evening');
    await quietUnlock();
    await duo(true, 'Noor', 'Elise');
    await who('safe');
    show('s-safe', 'fade');
    await who('branch');
    await line('Wednesday evening. Noor needs someone to talk to.');
    say('She messages Elise through an end-to-end encrypted conversation.', 'top');
    await stepTap($('#t-msgs'), 320, true);
    showMsgsTab('dms'); $('#tix-badge').hidden = true;
    show('s-msgs');
    await sleep(220);
    await stepTap($('#dm-sam'), 320);
    $('#msgs').innerHTML = ''; $('#msgs2').innerHTML = '';
    await who('safe'); show('s2-chat', 'fade'); await who('branch');
    bubble('them', 'Good run this morning. You seemed quiet.', '09:14'); callRow('09:20');
    show('s-chat');
    await sleep(160);
    await eliseTypes('Same time Saturday? Or sooner, if you need.', '20:04', 900);
    await noorSends('Sooner. Can I stay with you?', '20:06');
    await eliseTypes('Spare room’s made up. Come whenever.', '20:07', 950);
    await finishSpeech();
    unsay();
    await sleep(140);
    // ---- a voice message
    $('#vm-rec').classList.remove('show'); $('#vm-rev').classList.remove('show'); $('#msg-mic').hidden = false; $('#vm-stop').hidden = true;
    say('When typing becomes difficult, she records a voice note, listens back, and sends it.', 'top');
    await stepTap($('#msg-mic'), 320, true);
    $('#msg-mic').hidden = true; $('#vm-stop').hidden = false;
    $('#vm-rec').classList.add('show');
    let sec = 0;
    const tick = setInterval(() => { sec++; $('#vm-t').textContent = `0:0${Math.min(sec, 9)} / 5:00`; }, 520 * SPEED + 40);
    await sleep(900 * SPEED + 120);
    await stepTap($('#vm-stop'), 320, true);
    clearInterval(tick);
    $('#vm-stop').hidden = true; $('#msg-mic').hidden = false;
    $('#vm-rec').classList.remove('show'); $('#vm-rev').classList.add('show');
    await stepTap($('#vm-pl'), 380, true);
    await stepTap($('#vm-send'), 320, true);
    $('#vm-rev').classList.remove('show');
    const vb = document.createElement('div'); vb.className = 'bubble me';
    vb.innerHTML = `<b>Noor</b><div class="vbub"><span class="vb-p">&#9654;</span><span class="vm-wave"></span><em id="vb-sp" class="vb-sp">1×</em></div><small>Dec 3, 20:09<span class="st">Sent</span></small>`;
    $('#msgs').appendChild(vb); chatScroll();
    if (duoVisible()) {
      const c = vb.cloneNode(true); c.className = 'bubble them'; c.querySelectorAll('[id]').forEach((e) => e.removeAttribute('id'));
      c.querySelector('.st')?.remove(); $('#msgs2').appendChild(c);
      const sc2 = $('#msgs2').closest('.chat-scroll'); sc2.scrollTop = sc2.scrollHeight;
    }
    await finishSpeech();
    unsay();
    await sleep(160);
    // ---- a voice call (syncs Mute + Speaker on both phones, minimizes to floating bubble & normal phone home)
    say('Eventually, she decides to call.', 'top');
    await stepTap($('#chat-call'), 320, true);
    setCallActive(false, false);
    $('#s-call h2').textContent = 'Elise'; $('#vc-av').innerHTML = icon('headset');
    setStatus('#call-st', 'Calling…'); $('#call2-st').textContent = 'Incoming call';
    show('s-call', 'zoom'); stageCue('call_start');
    await who('safe'); show('s2-call', 'fade');
    const stopRing = amb.ring();
    await sleep(SPEED < 1 ? 350 : 850);
    await stepTap($('#call2-ans'), 350, true);
    stopRing();
    setCallActive(true, false);
    let secs = 0;
    const syncCallTime = (s) => {
      const fmt = `00:${String(s).padStart(2, '0')}`;
      setStatus('#call-st', fmt);
      $('#call2-st').textContent = fmt;
      $('#cb-time').textContent = fmt;
      $('#ph-time').textContent = fmt;
    };
    syncCallTime(0);
    const timer = setInterval(() => { secs++; syncCallTime(secs); }, 1000 * SPEED);
    await who('branch'); show('s-call');
    await finishSpeech();
    await sleep(220);
    await callerSays('Hey, Noor. I’m here.');
    const elise2 = callerSays('Take your time, okay? You’re not alone.');
    await sleep(220);
    await stepTap($('#vc-min'), 280, true);
    $('#call-bubble').hidden = false;
    show('s-chat', 'sink');
    await sleep(900);
    show('s-phonehome', 'fade');
    await elise2;
    await sleep(280);
    await stepTap($('#call-bubble'), 360, true);
    $('#call-bubble').hidden = true;
    show('s-call', 'zoom');
    await sleep(180);
    say('Even during an encrypted call, Quick Exit remains within reach.', undefined, '#vc-qx');
    await finishSpeech();
    await stepTap($('#call-end'), 350, true);
    unsay();
    clearInterval(timer); stageCue('call_end');
    setCallActive(false, false);
    setStatus('#call-st', 'End call');
    callRow('20:09');
    await sleep(240);
    show('s-chat', 'fade');
    await duo(false);
    await who('branch');
    await sleep(220);
    return B.group();
  },
  async group() {
    setBeat('group'); await device('phone'); await role('branch');
    setCallActive(false, false);
    $('#ci-scrim').classList.remove('show'); $('#ci-main').hidden = false; $('#ci-addp').hidden = true; $('#ci-leavedlg').classList.remove('show');
    $('#cv-name').textContent = 'Elise'; $('#cv-sub').textContent = '2 members'; $('#cv-av').innerHTML = icon('person') + '<em></em>';
    document.body.classList.add('ci-owner');
    show('s-chat', 'fade');
    await sleep(200);
    say('They bring their friend Maya into the conversation.', 'top', '#cv-open');
    await stepTap($('#cv-open'), 320, true);
    ciPeople([{ n: 'Noor', you: 1 }, { n: 'Elise' }], false);
    $('#ci-av').innerHTML = icon('person');
    $('#ci-name').textContent = 'Elise';
    show('s-chatinfo');
    await sleep(160);
    await stepTap($('#ci-add'), 280, true);
    $('#ci-main').hidden = true; $('#ci-addp').hidden = false;
    await sleep(160);
    await stepTap($('#ci-addmaya'), 300, true);
    $('#ci-addp').hidden = true; $('#ci-main').hidden = false;
    ciPeople([{ n: 'Noor', you: 1 }, { n: 'Elise' }, { n: 'Maya', pop: 1 }], true);
    $('#ci-av').innerHTML = icon('people'); $('#ci-name').textContent = 'Elise, Maya';
    await stepTap($('#ci-close'), 280, true);
    $('#cv-name').textContent = 'Elise, Maya'; $('#cv-sub').textContent = '3 members';
    $('#cv-av').innerHTML = icon('people') + '<em></em>';
    sysRow('Noor added Maya'); stageCue('maya_joined');
    show('s-chat');
    await finishSpeech();
    await sleep(220);
    await groupBubble('Maya', 'I’m on my way too. See you both soon.', '20:13');
    await sleep(180);
    say('Olive supports private group messaging, encrypted group calls, and the option to invite a staff member when additional support is needed.');
    await stepTap($('#chat-call'), 1400, true);
    $('#s-call h2').textContent = 'Group voice call';
    setStatus('#call-st', '3 connected • 00:12');
    $('#vc-av').innerHTML = icon('people');
    setCallActive(true, true);
    show('s-call', 'zoom'); stageCue('call_start');
    await finishSpeech();
    await stepTap($('#call-end'), 350, true);
    stageCue('call_end');
    unsay();
    setCallActive(false, false);
    $('#s-call h2').textContent = 'Elise'; $('#vc-av').innerHTML = icon('headset');
    document.body.classList.remove('ci-owner');
    show('s-chat', 'fade');
    await sleep(220);
    return B.plan();
  },
  async plan() {
    setBeat('plan'); await device('phone'); await role('branch');
    $('#sw-stay').classList.remove('on'); $('#sc-stay-box').hidden = true; $('#sc-stay-lbl').hidden = true;
    await openSupport('#sp-contacts', 'Noor decides it’s time to prepare to leave.');
    await finishSpeech();
    unsay();
    show('s-contacts');
    await sleep(180);
    say('With Elise as a safe contact, she builds a primary and backup safety plan covering essentials, important documents, transportation, and somewhere safe to stay.');
    await stepTap($('#sw-stay'), 1400, true);
    $('#sw-stay').classList.add('on'); $('#sc-stay-box').hidden = false; $('#sc-stay-lbl').hidden = false;
    await sleep(450);
    show('s-home', 'sink');
    await sleep(160);
    await stepTap($('#t-plan'), 450, true);
    resetPlan(false);
    show('s-plan');
    await sleep(180);
    await stepTap($('#ck-pass'), 1100, true);
    $('#ck-pass').classList.add('on', 'pop'); setProgress(12);
    await finishSpeech();
    await sleep(160);
    return B.share();
  },
  async share() {
    setBeat('share'); await device('phone'); setClock('8:20');
    await duo(true, 'Noor', 'Elise');
    await who('branch');
    show('s-plan');
    await who('safe'); show('s-safe', 'fade'); await who('branch');
    say('She shares her plan with Elise and requests a professional consultation.');
    await stepTap($('#share-elise'), 380, true);
    $('#share-elise').classList.add('on');
    await stepTap($('#share-save'), 340, true);
    toast('Sharing access saved.');
    await who('safe');
    await stepTap($('#sc-plan'), 420, true);
    show('s-shared');
    await sleep(220);
    await stepTap($('#sh-view'), 380, true);
    show('s-sharedplan');
    await finishSpeech();
    await who('branch');
    await line('Noor decides who can access her plan and can withdraw that access whenever she needs.', undefined, '#share-card');
    await duo(false);
    await who('branch');
    show('s-plan');
    await stepTap($('#consult-btn'), 340, true);
    setStatus('#consult-st', 'Waiting for the next available staff member.');
    $('#consult-btn').textContent = 'Stop sharing'; $('#consult-open').hidden = false; $('#consult-sc-wrap').hidden = false;
    await sleep(180);
    return B.support();
  },
  async support() {
    setBeat('support'); await device('phone'); await role('branch');
    $('#tk-staff-bar').hidden = true; $('#tk-attach').hidden = false;
    $('#tk-qx').hidden = false; $('#s-ticket').classList.remove('no-qx');
    $('#tk-title').textContent = 'Support Ticket #12'; $('#tk-sub').textContent = 'Support conversation';
    await openSupport('#sp-hot', 'Through Support, she can find nearby shelters, crisis lines, and legal assistance.');
    show('s-hot');
    await sleep(180);
    hl(() => $$('#s-hot .res').slice(0, 2));
    await finishSpeech();
    await sleep(180);
    unsay();
    await openSupport('#sp-staff', 'She can also speak directly with an Olive staff member.');
    setStatus('#sh-st', 'Looking for staff members…'); $('#sh-ic').classList.add('search');
    show('s-staffhelp');
    await sleep(900);
    $('#sh-ic').classList.remove('search');
    setStatus('#sh-st', 'A staff member was assigned. Opening Olive Staff…');
    await finishSpeech();
    await sleep(320);
    $('#tk-msgs').innerHTML = '';
    show('s-ticket', 'push');
    await sleep(350);
    const t = document.createElement('div'); t.className = 'typing'; t.innerHTML = '<i></i><i></i><i></i>'; $('#tk-msgs').appendChild(t);
    await sleep(700); t.remove();
    ticketBubble('Hi Noor, I’m Priya from the Olive support team. I’m here with you. What would help most tonight?', '20:32');
    await line('Priya, an advocate, joins her support ticket.', undefined, '#tk-msgs');
    showMsgsTab('dms'); $('#tix-badge').hidden = false;
    show('s-msgs', 'sink');
    await sleep(180);
    await stepTap($('#tab-tix'), 280);
    showMsgsTab('tix');
    await sleep(220);
    return B.consult();
  },
  async consult() {
    setBeat('consult'); await device('phone'); await role('branch'); setClock('8:40');
    resetPlan(false);
    setStatus('#consult-st', 'Waiting for the next available staff member.');
    $('#consult-btn').textContent = 'Stop sharing'; $('#consult-open').hidden = false; $('#consult-sc-wrap').hidden = false;
    $('#tk-staff-bar').hidden = true; $('#tk-attach').hidden = false;
    $('#tk-qx').hidden = false; $('#s-ticket').classList.remove('no-qx');
    $('#tk-title').textContent = 'Consult Ticket #7'; $('#tk-sub').textContent = 'Support conversation'; $('#tk-msgs').innerHTML = '';
    ticketBubble('Hi Noor, I’ve read your plan. Shall we go through the transport part together?', '20:41');
    show('s-plan', 'push');
    await sleep(160);
    $('#plan-scroll').scrollTo({ top: $('#plan-scroll').scrollHeight, behavior: REDUCED ? 'auto' : 'smooth' });
    await sleep(180);
    say('Noor invites Elise into her consultation so the three can prepare together.', undefined, '#consult-sc-wrap');
    await stepTap($('#consult-add-elise'), 700, true);
    $('#consult-add-elise').classList.add('on');
    toast('Elise added to consultation chat');
    await sleep(180);
    await duo(true, 'Noor', 'Elise');
    await who('branch');
    const sy = document.createElement('div'); sy.className = 'sysrow'; sy.textContent = 'Noor added Elise'; $('#tk-msgs').appendChild(sy);
    show('s-ticket', 'push');
    $('#tk2-msgs').innerHTML = '<div class="bubble them"><b>Olive Staff</b>Hi Noor, I’ve read your plan. Shall we go through the transport part together?<small>20:41</small></div><div class="sysrow">Noor added Elise</div>';
    await who('safe'); show('s2-tk', 'fade'); await who('branch');
    await finishSpeech();
    unsay();
    await duo(false);
    await who('branch');
    return B.map();
  },
  // ===== Thursday 8:15 PM: the walk to Elise's =====
  async map() {
    setBeat('map'); await device('phone'); await role('branch'); setClock('8:15');
    await dayCard('Thursday', '8:15 PM', 'Getting to Elise’s', 'evening');
    const Y = { x: 195, y: 330 }, EL = { x: 272, y: 192 }, CL = { x: 92, y: 300 };
    const base = [{ t: 'place', ...CL }, { t: 'place', x: 305, y: 405 }, { t: 'place', x: 150, y: 430 }, { t: 'saved', x: 64, y: 186 }, { t: 'addr', ...EL, label: 'Elise' }];
    $('#loc-st').textContent = ''; $('#loc-start').innerHTML = `${icon('pin')}Start sharing live location`; $('#loc-start').classList.remove('stop');
    for (const id of ['#dur-dlg', '#dur-scrim', '#pl-dlg', '#lc-sugg', '#lc-routecard']) $(id).classList.remove('show');
    $('#lc-qt').textContent = 'Search places, addresses, or coordinates'; $('#lc-qt').classList.add('ph');
    $('#lc-drive').classList.add('on'); $('#lc-walk').classList.remove('on'); $('#lc-clear').hidden = true; $('#lc-q').classList.remove('focus');
    $('#loc-scroll').scrollTop = 0;
    drawMap($('#loc-svg'), { markers: [...base, { t: 'live', ...Y, label: 'You' }] });
    await openSupport('#sp-map', 'Thursday evening. Noor prepares for the journey to Elise’s home.');
    show('s-loc');
    await finishSpeech();
    unsay();
    say('Olive’s map brings nearby support services, saved destinations, and navigation together.', undefined, '#s-loc .lc-mapcard');
    await stepTap(mapHotspot($('#loc-svg'), CL.x, CL.y, 'hot-clinic'), 450, true);
    $('#dur-scrim').classList.add('show'); $('#pl-dlg').classList.add('show');
    await stepTap($('#pl-cancel'), 420);
    $('#pl-dlg').classList.remove('show'); $('#dur-scrim').classList.remove('show');
    $('#lc-q').classList.add('focus'); $('#lc-qt').classList.remove('ph'); $('#lc-qt').textContent = '';
    await typeInto($('#lc-qt'), '48 Birch', 35);
    $('#lc-sugg').classList.add('show');
    await stepTap($('#lc-sg1'), 320, true);
    $('#lc-sugg').classList.remove('show'); $('#lc-qt').textContent = '48 Birch Avenue, Toronto, ON'; $('#lc-q').classList.remove('focus');
    $('#lc-clear').hidden = false;
    await stepTap($('#lc-walk'), 320, true);
    $('#lc-drive').classList.remove('on'); $('#lc-walk').classList.add('on');
    drawMap($('#loc-svg'), { markers: [...base, { t: 'me', ...Y, cone: 20 }], route: [[Y.x, Y.y], [Y.x, 262], [262, 258], [EL.x, EL.y + 10]], drawRoute: true });
    $('#lc-routecard').classList.add('show');
    await stepTap($('#lc-full'), 420, true);
    drawMap($('#nav-svg'), { pitch3d: true, markers: [{ t: 'me', x: 195, y: 560, cone: 0 }, { t: 'addr', x: 180, y: 235, label: 'Elise' }, { t: 'place', x: 300, y: 330 }],
      route: [[195, 560], [195, 432], [108, 426], [104, 252], [172, 240]], drawRoute: true });
    show('s-nav', 'zoom');
    await sleep(220);
    await stepTap($('#nv-mapview'), 450, true);
    show('s-loc', 'sink');
    await finishSpeech();
    say('Before leaving, she shares her live location with Elise for one hour.', undefined, '#loc-card');
    await stepTap($('#loc-start'), 650, true);
    $('#dur-dlg').classList.add('show'); $('#dur-scrim').classList.add('show');
    await stepTap($('#dur-share'), 700, true);
    $('#dur-dlg').classList.remove('show'); $('#dur-scrim').classList.remove('show');
    setStatus('#loc-st', 'Sharing until 21:16'); $('#loc-start').innerHTML = 'Stop sharing'; $('#loc-start').classList.add('stop');
    await finishSpeech();
    await line('Their location sharing is end-to-end encrypted and automatically expires when the timer ends.', undefined, '#loc-card');
    await duo(true, 'Noor', 'Elise');
    await who('branch');
    await who('safe');
    drawMap($('#sc-svg'), { markers: [{ t: 'live', x: 196, y: 214, label: 'Noor' }, { t: 'me', x: 290, y: 120, label: 'You' }],
      trail: [[150, 330], [168, 300], [190, 268], [194, 238], [196, 214]] });
    show('s-scmap', 'fade');
    await sleep(200);
    await line('Elise can follow Noor’s journey without revealing her own live location.', undefined, '#s-scmap .lc-mapcard');
    await stepTap($('#sc-noor'), 320);
    unsay();
    await sleep(180);
    await duo(false);
    return B.friday();
  },
  // ===== Thursday night: when she can't speak =====
  async friday() {
    setBeat('friday'); await device('phone'); setClock('11:10');
    await dayCard('Thursday', '11:10 PM', 'When she can’t speak', 'night');
    await role('fitness');
    $('#veil').classList.remove('on'); $('#veil-text').innerHTML = '';
    show('s-fit', 'fade');
    await sleep(160);
    await line('Later that night, things escalate.');
    say('Noor can’t make a call or send a message.');
    await stepTap($('#fit-gear'), 550, true);
    show('s-fitset');
    await finishSpeech();
    say('She opens Olive Fitness and holds the small olive for two seconds.', 'top');
    const olive = $('#olive2');
    await holdCue(olive); stageCue('emergency_hold');
    olive.classList.remove('holding'); olive.classList.add('buzz'); setTimeout(() => olive.classList.remove('buzz'), 800);
    await finishSpeech();
    unsay();
    const vt = $('#veil-text');
    const ws = ['A discreet vibration confirms her emergency alert.', 'Visually, nothing changes.'];
    vt.innerHTML = ws.map((w) => `<p>${w}</p>`).join('');
    $('#veil').classList.add('on');
    await sleep(320);
    $$('p', vt).forEach((p) => p.classList.add('in'));
    await line('A discreet vibration confirms her emergency alert. Visually, nothing changes.');
    return B.report();
  },
  async report() {
    setBeat('report'); await device('phone'); await role('branch'); setClock('11:11');
    show('s-report', 'fade');
    await sleep(200);
    await line('Behind the scenes, Olive prepares an emergency report containing her available profile information, emergency contacts, documented incidents, evidence, and current location.', undefined, '#rp-user');
    await line('Administrators receive the information without Noor having to explain everything again.', undefined, '#rp-inc');
    return B.admin();
  },
  async admin() {
    setBeat('admin'); await device('phone'); setClock('11:11');
    $('#veil').classList.remove('on'); $('#veil-text').innerHTML = '';
    await duo(true, 'Noor', 'Marcus');
    show('s-fitset', 'fade');
    await who('admin');
    $('#emg-pop').classList.remove('show'); $('#pop-scrim').classList.remove('show');
    show('s-admin', 'fade');
    await sleep(160);
    drawMap($('#pop-svg'), 'noor');
    $('#pop-scrim').classList.add('show'); $('#emg-pop').classList.add('show'); stageCue('alert_arrived');
    await line('Across town, Marcus receives the alert through Olive Tree.');
    say('He can review her emergency report and monitor her live location from a dedicated response dashboard.', 'mid');
    await stepTap($('#pop-track'), 900, true);
    $('#emg-pop').classList.remove('show'); $('#pop-scrim').classList.remove('show');
    drawMap($('#map-svg'), { markers: [{ t: 'live', x: 196, y: 400, label: 'noor' }], acc: { x: 196, y: 400, r: 26 }, trail: [[120, 600], [150, 540], [178, 470], [190, 430], [196, 400]] }); $('#sheet').classList.remove('show');
    show('s-map');
    await sleep(320); $('#sheet').classList.add('show');
    await stepTap($('#map-back'), 1400);
    resetAlert();
    show('s-resp');
    await finishSpeech();
    show('s-admin', 'fade');
    await sleep(180);
    say('Access to the organization’s location tools is restricted to authorized personnel.', 'mid', '#a-orgmap');
    await stepTap($('#a-orgmap'), 1200, true);
    drawMap($('#map-svg'), { markers: [{ t: 'last', x: 80, y: 190 }, { t: 'last', x: 300, y: 260 }, { t: 'last', x: 150, y: 560 }, { t: 'last', x: 320, y: 620 }, { t: 'last', x: 60, y: 480 }, { t: 'live', x: 196, y: 400, label: 'noor' }] });
    $('#sheet').classList.remove('show');
    show('s-map');
    await sleep(320); $('#sheet').classList.add('show');
    await finishSpeech();
    unsay();
    await duo(false);
    return B.staff();
  },
  async staff() {
    setBeat('saturday'); await device('phone'); setClock('9:31');
    await dayCard('Thursday', '11:50 PM', 'Safe at Elise’s', 'night');
    await line('Near midnight, Noor finally reaches Elise’s home.');
    setBeat('staff'); await role('staff'); setClock('9:40');
    show('s-staff', 'zoom');
    await sleep(180);
    say('The following morning, Priya continues reviewing her safety plan.');
    await stepTap($('#st-plans'), 650, true);
    show('s-consult');
    await sleep(180);
    await stepTap($('#st-open'), 650, true);
    $('#tk-title').textContent = 'Consult Ticket #7'; $('#tk-sub').textContent = 'Plan Consults'; $('#tk-msgs').innerHTML = '';
    $('#tk-staff-bar').hidden = false; $('#tk-admbtn').hidden = false; $('#tk-attach').hidden = true;
    $('#tk-qx').hidden = true; $('#s-ticket').classList.add('no-qx');
    ticketBubble('Noor, I’d like a colleague to look at the housing part with us.', '09:44');
    show('s-ticket', 'push');
    await finishSpeech();
    say('When additional assistance is needed, she can escalate the consultation to an administrator, keeping everyone involved within the same conversation.', undefined, '#tk-admbtn');
    await stepTap($('#tk-admbtn'), 1500, true);
    $('#tk-title').textContent = 'Admin Ticket #7'; $('#tk-sub').textContent = 'Need Admins'; $('#tk-admbtn').hidden = true;
    const ys = document.createElement('div'); ys.className = 'sysrow'; ys.textContent = 'Admin help requested'; $('#tk-msgs').appendChild(ys);
    await finishSpeech();
    $('#tk-staff-bar').hidden = true; $('#tk-attach').hidden = false; $('#tk-sub').textContent = 'Support conversation';
    resetPlan(true);
    show('s-plan');
    await sleep(180);
    say('Together, they finalize Noor’s plan.');
    await stepTap($('#mark-complete'), 550, true);
    $('#mc-scrim').classList.add('show'); $('#mc-dlg').classList.add('show');
    await stepTap($('#mc-ok'), 480, true);
    $('#mc-scrim').classList.remove('show'); $('#mc-dlg').classList.remove('show');
    await finishSpeech();
    unsay();
    await sleep(180);
    return B.resolve();
  },
  async resolve() {
    setBeat('resolve'); await device('phone'); await role('admin');
    resetAlert();
    show('s-resp', 'zoom');
    await sleep(180);
    say('With Noor safely at Elise’s, Marcus resolves the emergency alert, which can be reopened if circumstances change.');
    await stepTap($('#b-resolve'), 1600, true);
    stageCue('alert_resolved');
    $('#alert').classList.add('resolved');
    $('#n-active').textContent = '0'; $('#n-res').textContent = '1'; $('#n-active').classList.remove('hot');
    $('#seg-active').classList.remove('on'); $('#seg-res').classList.add('on');
    await finishSpeech();
    unsay();
    return B.end();
  },
  async end() {
    setBeat('end'); await device('phone'); document.title = 'Olive · Four days with Noor'; setMood('dawn');
    unsay(); resetPlan(false);
    $('#chapter').classList.add('swap'); $('#role').classList.add('swap');
    $('.end').classList.remove('in');
    show('s-end', 'fade');
    await sleep(250);
    $('.end').classList.add('in');
    await sleep(280);
    await line('Throughout Noor’s journey, her private conversations and shared records are protected by encryption. Her PIN and trigger word stay on her device, and secure account recovery keeps her password out of the server’s hands.');
    await line('Olive Branch isn’t about making decisions for Noor. It’s about giving her the tools, support, and control to make her own.');
    await line('Olive. Everyday on the outside. A safe space inside.');
    unsay();
    await cue($('#replay'));
    $('.end').classList.remove('in'); $('#chapter').classList.remove('swap'); $('#role').classList.remove('swap');
    return B.reach();
  },
};
function showSettingsTab(t) {
  $('#st-profile').classList.toggle('on', t === 'profile'); $('#st-privacy').classList.toggle('on', t === 'privacy');
  $('#set-profile').hidden = t !== 'profile'; $('#set-privacy').hidden = t !== 'privacy';
}
/** Elise on the other end of the call: her own voice, her name on the subtitle. */
async function callerSays(text) {
  const token = ++capToken;
  $('#nar-who').textContent = 'Elise';
  if (inside()) { capText.innerHTML = `“${text}”`; cap.classList.add('show'); }
  else { subsT.innerHTML = `“${text}”`; subs.classList.add('show', 'caller-line'); }
  activeCue = { el: subs, fire: () => N.stop() };
  await N.speakAs(text);
  if (activeCue?.el === subs) activeCue = null;
  if (token === capToken) { subs.classList.remove('caller-line'); }
  $('#nar-who').textContent = 'Narrator';
}

// ---------- Presenter keys: a clicker presses the current cue, or moves past a line ----------
addEventListener('keydown', (e) => {
  if (e.metaKey || e.ctrlKey || e.altKey || !started) return;
  if (['ArrowRight', 'PageDown', ' ', 'Enter'].includes(e.key)) { e.preventDefault(); if (activeCue) activeCue.fire(); else { N.stop(); flushSleeps(); } }
  else if (e.key === 'm' || e.key === 'M') N.toggle();
  else if (e.key === 'a' || e.key === 'A') setAuto(!AUTO.on);
  else if (e.key === 'r' || e.key === 'R') location.href = location.pathname + location.search.replace(/[?&]at=[^&]*/, '');
  else if (e.key === 'f' || e.key === 'F') (document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen()).catch(() => {});
});

// ---------- Touch controls: Skip and Mute for phones (no keyboard) ----------
const skipNow = () => { if (!started) return; if (activeCue) activeCue.fire(); else { N.stop(); flushSleeps(); } };
$('#tb-skip').addEventListener('click', skipNow);
$('#tb-mute').addEventListener('click', () => N.toggle());
$('#tb-auto').addEventListener('click', () => setAuto(!AUTO.on));
document.body.classList.toggle('auto-on', AUTO.on); $('#tb-auto b').textContent = AUTO.on ? 'Auto' : 'Manual';
if (matchMedia('(pointer: coarse)').matches) $('#begin small').textContent = 'Tap Begin and it plays by itself. Skip moves on, the speaker mutes, Auto pauses autoplay.';

// ---------- Begin: one gesture unlocks sound, then the story starts ----------
let started = false;
function begin() {
  return new Promise((res) => {
    const go = () => {
      if (started) return; started = true;
      removeEventListener('keydown', key, true);
      $('#begin').classList.add('gone');
      if (!N.muted) { amb.start(); N.pick(); unlockVoice(); Object.values(clips || {}).forEach((f) => fetch(`./audio/${f}`).catch(() => {})); }
      setTimeout(res, 900 * SPEED);
    };
    const key = (e) => { if (e.metaKey || e.ctrlKey || e.altKey) return; e.preventDefault(); e.stopImmediatePropagation(); go(); };
    if (SPEED < 1 || params.has('nobegin')) return go();
    $('#begin-btn').addEventListener('click', go, { once: true });
    addEventListener('keydown', key, true);
  });
}
const AT = { reach: B.reach, onboard: B.onboard, cnews: B.cnews, cfit: B.cfit, food: B.food, cweb: B.cweb, monday: B.monday, pin: B.pin, home: B.home, evening: B.evening,
  recoveryset: B.recoveryset, broken: B.broken, recovery: B.recovery, wednesday: B.wednesday, docs: B.docs, setup: B.setup, chat: B.chat, group: B.group, plan: B.plan, share: B.share,
  support: B.support, consult: B.consult, map: B.map, friday: B.friday, report: B.report, admin: B.admin, staff: B.staff, resolve: B.resolve, end: B.end };
setMood('morning');
begin().then(() => (AT[params.get('at')] || B.reach)());
window.__tour = { B, N, said };
