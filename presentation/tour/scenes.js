/*
  Background scenes for the guided tour: flat, mid-fidelity illustrations that sit blurred behind the device and
  tell the same story as the narrator: Noor (green top), the man who controls her (dark red top), Elise (orange),
  Priya on support (teal, headset), Marcus the admin (grey), and Olive helping. Fictional characters, no real people,
  nothing graphic: threat is shown by posture, shadow and a shouting burst, never by violence. Decorative only.
*/
import { initStage3D, setStageScene, triggerStageCue, setStageActive } from './stage3d.js';

let seed = 11;
const rnd = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
const pick = (a) => a[Math.floor(rnd() * a.length)];
const stars = (n, y1, y2, x0 = 0, w = 1600) => Array.from({ length: n }, () => `<circle class="tw" style="animation-delay:${(rnd() * 4).toFixed(1)}s" cx="${(x0 + rnd() * w).toFixed(0)}" cy="${(y1 + rnd() * (y2 - y1)).toFixed(0)}" r="${(1 + rnd() * 2).toFixed(1)}" fill="#FFF6D8"/>`).join('');

// ---------- Characters ----------
let gid = 0;
const C = {
  noor: { skin: '#C99A78', top: '#4E7A43', pants: '#3A3F52', hair: '#2B2320', style: 'long' },
  elise: { skin: '#E0B18F', top: '#D98F4E', pants: '#4B4A5E', hair: '#6A4528', style: 'bun' },
  him: { skin: '#B98468', top: '#6B2B2B', pants: '#26262E', hair: '#1E1A18', style: 'short', bulk: 1.28 },
  priya: { skin: '#B98A6A', top: '#3E8C86', pants: '#2F3A47', hair: '#1F1A18', style: 'long', headset: true },
  marcus: { skin: '#9A6E52', top: '#55606B', pants: '#2B3038', hair: '#17140F', style: 'short' },
  maya: { skin: '#D2A582', top: '#7A5AA8', pants: '#3B3F52', hair: '#3A2418', style: 'long' },
};
/** One flat figure. Origin at the feet (or the seat's floor point); faces right, flip to face left.
 *  arms: [leftRot, rightRot] in degrees (0 hangs down, +90 points left, -90 points right), acls = per-arm animation class. */
function fig(who, o = {}) {
  const p = { ...C[who], ...o };
  const { x, y, s = 1, flip = false, pose = 'stand', mood = 'calm', arms = [0, 0], acls = ['', ''], cls = '', headCls = '', bulk = p.bulk || 1, alen = 118 } = p;
  const sit = pose === 'sit';
  const g = 'f' + (++gid);
  const hipY = sit ? -112 : -150, topY = sit ? -262 : -300, headY = topY - 34;
  const tw = 38 * bulk;
  const legs = sit
    ? `<rect x="-12" y="${hipY - 14}" width="118" height="30" rx="14" fill="${p.pants}"/><rect x="88" y="${hipY - 14}" width="30" height="${-hipY + 14}" rx="13" fill="${p.pants}"/>`
    : `<rect x="-24" y="${hipY}" width="20" height="${-hipY}" rx="9" fill="${p.pants}"/><rect x="4" y="${hipY}" width="20" height="${-hipY}" rx="9" fill="${p.pants}"/>`;
  const arm = (side, rot, c) => {
    const sx = side * (tw - 6), sy = topY + 26;
    return `<g class="arm ${c}" style="--r:${rot}deg;transform:rotate(${rot}deg);transform-box:view-box;transform-origin:${sx}px ${sy}px"><rect x="${sx - 9}" y="${sy}" width="18" height="${alen}" rx="9" fill="${p.top}"/><rect x="${sx - 9}" y="${sy}" width="18" height="${alen}" rx="9" fill="url(#${g}t)"/><circle cx="${sx}" cy="${sy + alen + 4}" r="11" fill="${p.skin}"/></g>`;
  };
  const hairBack = p.style === 'long' ? `<rect x="-40" y="${headY - 6}" width="80" height="84" rx="30" fill="${p.hair}"/>` : '';
  const bun = p.style === 'bun' ? `<circle cx="0" cy="${headY - 40}" r="17" fill="${p.hair}"/>` : '';
  const eyes = `<g class="blink" style="transform-box:view-box;transform-origin:0px ${headY - 2}px;animation-delay:-${(gid % 7) * 0.8}s">${[-12, 14].map((ex) => `<ellipse cx="${ex}" cy="${headY - 2}" rx="6" ry="5" fill="#fff" opacity=".92"/><circle cx="${ex + 1}" cy="${headY - 2}" r="3.4" fill="#2a211c"/><circle cx="${ex + 2.2}" cy="${headY - 3.4}" r="1.1" fill="#fff"/>`).join('')}</g>`;
  const nose = `<path d="M3 ${headY + 2} q6 9 -1 12" stroke="#000" stroke-opacity=".18" stroke-width="3" fill="none" stroke-linecap="round"/>`;
  const blush = mood === 'happy' ? `<ellipse cx="-22" cy="${headY + 12}" rx="9" ry="5" fill="#E58B7A" opacity=".35"/><ellipse cx="26" cy="${headY + 12}" rx="9" ry="5" fill="#E58B7A" opacity=".35"/>` : '';
  const ears = `<circle cx="-33" cy="${headY + 4}" r="8" fill="${p.skin}"/><circle cx="35" cy="${headY + 4}" r="8" fill="${p.skin}"/>`;
  const shade = `<defs><linearGradient id="${g}t" x1="0" x2="1" y1="0" y2="0"><stop offset="0" stop-color="#fff" stop-opacity=".18"/><stop offset=".5" stop-color="#fff" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".3"/></linearGradient><radialGradient id="${g}f" cx=".36" cy=".3" r=".85"><stop offset="0" stop-color="#fff" stop-opacity=".24"/><stop offset="1" stop-color="#000" stop-opacity=".2"/></radialGradient></defs>`;
  const brows = mood === 'angry'
    ? `<path d="M-22 ${headY - 16} L-4 ${headY - 8} M24 ${headY - 16} L6 ${headY - 8}" stroke="#2a211c" stroke-width="5" stroke-linecap="round"/>`
    : mood === 'sad' ? `<path d="M-22 ${headY - 8} L-4 ${headY - 15} M24 ${headY - 8} L6 ${headY - 15}" stroke="#2a211c" stroke-width="3.5" stroke-linecap="round" fill="none"/>` : '';
  const mouth = mood === 'angry' ? `<ellipse cx="2" cy="${headY + 18}" rx="12" ry="9" fill="#3A1414"/>`
    : mood === 'sad' ? `<path d="M-9 ${headY + 20} Q2 ${headY + 12} 13 ${headY + 20}" stroke="#2a211c" stroke-width="3.5" fill="none" stroke-linecap="round"/>`
    : mood === 'happy' ? `<path d="M-10 ${headY + 13} Q2 ${headY + 26} 14 ${headY + 13}" stroke="#2a211c" stroke-width="3.5" fill="none" stroke-linecap="round"/>`
    : `<path d="M-8 ${headY + 17} H12" stroke="#2a211c" stroke-width="3.5" stroke-linecap="round"/>`;
  const tear = mood === 'sad' ? `<ellipse class="tear" cx="17" cy="${headY + 8}" rx="4" ry="6" fill="#8EC9F0"/>` : '';
  const head = `<g class="head ${headCls}" style="transform-box:view-box;transform-origin:0px ${headY + 30}px">${ears}<circle cx="0" cy="${headY}" r="34" fill="${p.skin}"/><circle cx="0" cy="${headY}" r="34" fill="url(#${g}f)"/>${nose}${blush}<path d="M-36 ${headY - 2} Q-30 ${headY - 40} 2 ${headY - 38} Q34 ${headY - 40} 36 ${headY - 2} Q20 ${headY - 20} 0 ${headY - 20} Q-22 ${headY - 20} -36 ${headY - 2}Z" fill="${p.hair}"/><path d="M-22 ${headY - 30} Q0 ${headY - 40} 22 ${headY - 30}" stroke="#fff" stroke-opacity=".16" stroke-width="5" fill="none" stroke-linecap="round"/>${bun}${eyes}${brows}${mouth}${tear}${p.headset ? `<path d="M-38 ${headY} Q-38 ${headY - 46} 0 ${headY - 46} Q38 ${headY - 46} 38 ${headY}" stroke="#222" stroke-width="6" fill="none"/><rect x="-46" y="${headY - 8}" width="14" height="28" rx="7" fill="#222"/><path d="M-40 ${headY + 18} Q-30 ${headY + 40} -8 ${headY + 36}" stroke="#222" stroke-width="4" fill="none"/>` : ''}</g>`;
  const th = sit ? 156 : 164;
  const torso = `<g class="breath" style="transform-box:view-box;transform-origin:0px ${topY + th}px"><rect x="${-tw}" y="${topY}" width="${tw * 2}" height="${th}" rx="26" fill="${p.top}"/><rect x="${-tw}" y="${topY}" width="${tw * 2}" height="${th}" rx="26" fill="url(#${g}t)"/><rect x="-10" y="${topY - 8}" width="20" height="14" fill="${p.skin}"/><rect x="-10" y="${topY - 8}" width="20" height="14" fill="#000" opacity=".12"/></g>`;
  const shoes = sit ? '' : `<ellipse cx="-14" cy="-2" rx="19" ry="8" fill="#17171b"/><ellipse cx="16" cy="-2" rx="19" ry="8" fill="#17171b"/>`;
  const ground = `<ellipse cx="${sit ? 50 : 0}" cy="3" rx="${(sit ? 150 : 74) * bulk}" ry="${sit ? 15 : 13}" fill="#000" opacity=".3"/>`;
  return `<g transform="translate(${x} ${y}) scale(${flip ? -s : s} ${s})">${shade}${ground}<g class="fig ${cls}" style="transform-box:view-box;transform-origin:0px 0px">${hairBack}${legs}${shoes}${torso}${arm(-1, arms[0], acls[0])}${arm(1, arms[1], acls[1])}${head}</g></g>`;
}
/** The shouting burst above the man: a jagged red star with an exclamation mark. */
const burst = (x, y, r = 70, d = 0) => {
  const pts = Array.from({ length: 16 }, (_, i) => { const a = (i / 16) * Math.PI * 2, rr = i % 2 ? r * .62 : r; return `${(x + Math.cos(a) * rr).toFixed(0)},${(y + Math.sin(a) * rr).toFixed(0)}`; }).join(' ');
  return `<g class="burst" style="animation-delay:${d}s"><polygon points="${pts}" fill="#E53935" opacity=".9"/><text x="${x}" y="${y + r * .3}" font-size="${r * .9}" font-weight="800" text-anchor="middle" fill="#fff" font-family="sans-serif">!</text></g>`;
};
/** Olive helping: the genuine Olive mark (/brand/olive.svg) inside a circular clip, soft rings spreading from it. */
const helper = (x, y, r = 46) => {
  const cid = 'hc' + (++gid);
  return `<g class="helper"><defs><clipPath id="${cid}"><circle cx="${x}" cy="${y}" r="${r * .78}"/></clipPath></defs><circle class="hr" cx="${x}" cy="${y}" r="${r}" fill="none" stroke="#9ED08A" stroke-width="5"/><circle class="hr" style="animation-delay:-1.4s" cx="${x}" cy="${y}" r="${r}" fill="none" stroke="#9ED08A" stroke-width="5"/><circle cx="${x}" cy="${y}" r="${r * .82}" fill="#435d35" stroke="#CFE7BE" stroke-width="4"/><image href="/brand/olive.svg" x="${x - r * .78}" y="${y - r * .78}" width="${r * 1.56}" height="${r * 1.56}" clip-path="url(#${cid})"/></g>`;
};
const phone = (x, y, glow = '#9ED08A', rot = 0) => `<g transform="rotate(${rot} ${x} ${y})"><circle class="pglow" cx="${x}" cy="${y}" r="52" fill="${glow}" opacity=".35"/><rect x="${x - 17}" y="${y - 30}" width="34" height="60" rx="7" fill="#1B2220"/><rect x="${x - 13}" y="${y - 25}" width="26" height="50" rx="4" fill="${glow}"/></g>`;
const bubble = (x, y, w, c, d) => `<g class="bub" style="animation-delay:${d}s"><rect x="${x}" y="${y}" width="${w}" height="76" rx="28" fill="${c}" opacity=".88"/>${[0, 1, 2].map((i) => `<circle cx="${x + w / 2 - 26 + i * 26}" cy="${y + 38}" r="6.5" fill="#4E6340"/>`).join('')}</g>`;

const shelves = () => {
  const cols = ['#8a6b4a', '#a8855a', '#6d7f56', '#9aa37a', '#b9976a', '#7a5a45', '#c2a878', '#5d7048', '#a35f4b'];
  let h = '';
  for (let r = 0; r < 4; r++) {
    const y = 130 + r * 150; h += `<rect x="40" y="${y + 118}" width="1520" height="14" fill="#5a4630"/>`;
    for (let x = 60; x < 1540;) { const w = 18 + rnd() * 26, hh = 70 + rnd() * 44; h += `<rect x="${x.toFixed(0)}" y="${(y + 118 - hh).toFixed(0)}" width="${w.toFixed(0)}" height="${hh.toFixed(0)}" rx="2" fill="${pick(cols)}"/>`; x += w + 3; }
  }
  return h;
};
const skyline = (y, c, lit, off = 0) => {
  let h = '', x = -40;
  while (x < 1640) {
    const w = 80 + rnd() * 110, hh = 120 + rnd() * 330;
    h += `<rect x="${(x + off).toFixed(0)}" y="${(y - hh).toFixed(0)}" width="${w.toFixed(0)}" height="${hh.toFixed(0)}" fill="${c}"/>`;
    for (let wy = y - hh + 22; wy < y - 30; wy += 34) for (let wx = x + 14; wx < x + w - 20; wx += 26) if (rnd() < lit) h += `<rect class="win" style="animation-delay:${(rnd() * 6).toFixed(1)}s" x="${(wx + off).toFixed(0)}" y="${wy.toFixed(0)}" width="12" height="16" fill="#FFD98A"/>`;
    x += w + 6;
  }
  return h;
};
const walker = (cls, x, y, c, s = 1, d = 0) => `<g class="walker ${cls}" style="animation-delay:${d}s"><g transform="translate(${x} ${y}) scale(${s})"><ellipse cx="0" cy="-168" rx="17" ry="19" fill="${c}"/><path d="M-26 -140 Q0 -156 26 -140 L32 -52 L-32 -52 Z" fill="${c}"/><rect class="leg l1" x="-22" y="-54" width="16" height="56" rx="8" fill="${c}"/><rect class="leg l2" x="6" y="-54" width="16" height="56" rx="8" fill="${c}"/></g></g>`;
const room = (wall, floor, fy = 700) => `<rect width="1600" height="900" fill="${wall}"/><rect y="${fy}" width="1600" height="${900 - fy}" fill="${floor}"/>`;
const windowFrame = (x, y, w, h, sky, frame, extra = '') => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="8" fill="${frame}"/><rect x="${x + 16}" y="${y + 16}" width="${w - 32}" height="${h - 32}" fill="${sky}"/>${extra}<line x1="${x + w / 2}" y1="${y + 16}" x2="${x + w / 2}" y2="${y + h - 16}" stroke="${frame}" stroke-width="10"/>`;

const SCENES = {
  // Monday morning: Noor reads the "news" at the kitchen table; he stands in the doorway, watching her
  kitchen: () => `${room('#E7D9B4', '#B79A6B', 640)}
    ${windowFrame(110, 100, 420, 380, '#BFE0E8', '#7C6A48', '<circle cx="390" cy="210" r="56" fill="#FFF3C4"/><g class="rays"><polygon points="390,210 40,900 420,900" fill="#FFF3C4" opacity=".26"/></g>')}
    <rect x="1100" y="120" width="330" height="560" rx="6" fill="#5A4630"/><rect x="1118" y="138" width="294" height="544" fill="#F0DDA8" opacity=".55"/>
    <ellipse class="loom" cx="860" cy="820" rx="460" ry="46" fill="#2A1A12" opacity=".22"/>
    ${fig('noor', { x: 330, y: 790, pose: 'sit', mood: 'sad', arms: [0, -62], acls: ['', 'hide'], headCls: 'glance', alen: 100 })}
    ${phone(448, 566, '#CFE7BE', -8)}
    <rect x="120" y="640" width="560" height="38" rx="8" fill="#7B5E3A"/><rect x="170" y="678" width="24" height="210" fill="#6D5232"/><rect x="600" y="678" width="24" height="210" fill="#6D5232"/>
    <rect x="520" y="596" width="62" height="46" rx="8" fill="#F1ECE0"/><g class="steam"><path d="M540 584 q-14 -26 0 -48 q14 -22 0 -42" stroke="#fff" stroke-width="8" fill="none" stroke-linecap="round" opacity=".5"/></g>
    <g class="him-in">${fig('him', { x: 1290, y: 800, s: 1.15, flip: true, mood: 'angry', arms: [-62, 62], alen: 96, cls: 'sway2' })}</g><g class="whisper">${helper(448, 500, 30)}</g>`,

  // Monday evening: Noor curled on the sofa, phone held close; he stands over her, pointing and shouting
  tense: () => `${room('#3A3128', '#2A2219', 650)}
    ${windowFrame(90, 90, 460, 380, '#4B5B7C', '#5B4A36', `<rect x="106" y="300" width="428" height="154" fill="#C98B56" opacity=".5"/>${skyline(470, '#2F3A52', .3, 0)}`)}
    <g class="lamp"><rect x="1478" y="360" width="10" height="330" fill="#8B7355"/><path d="M1426 360 L1540 360 L1520 290 L1446 290Z" fill="#F0C987"/><ellipse cx="1483" cy="380" rx="170" ry="240" fill="#FFD28A" opacity=".16"/></g>
    <rect x="130" y="560" width="520" height="150" rx="40" fill="#6F5B49"/><rect x="100" y="520" width="90" height="190" rx="34" fill="#7B6552"/>
    ${fig('noor', { x: 300, y: 702, pose: 'sit', mood: 'sad', arms: [58, 70], alen: 90, cls: 'shiver', headCls: 'slump' })}
    ${phone(372, 560, '#CFE7BE')}<g class="whisper">${helper(372, 500, 30)}</g>
    <ellipse class="loom" cx="800" cy="760" rx="520" ry="44" fill="#000" opacity=".28"/>
    <g class="him-storm">${fig('him', { x: 1160, y: 800, s: 1.18, flip: true, mood: 'angry', arms: [10, -88], acls: ['', 'shake'], alen: 120, cls: 'lean' })}<g class="burst-pop">${burst(1150, 300, 78)}${burst(1270, 232, 44, -.5)}</g></g>`,

  // Tuesday lunchtime at the library: the first time she can breathe; a glance over her shoulder, then calm
  library: () => `${room('#D8CBA6', '#9C8761', 760)}${shelves()}
    ${[260, 760, 1260].map((x) => `<g class="lamp"><line x1="${x}" y1="0" x2="${x}" y2="70" stroke="#4A4030" stroke-width="4"/><path d="M${x - 60} 110 Q${x} 40 ${x + 60} 110Z" fill="#3E5A33"/><ellipse cx="${x}" cy="150" rx="200" ry="150" fill="#FFF0B0" opacity=".16"/></g>`).join('')}
    ${walker('w1', 0, 790, '#4B6B45', 1.2, 0)}${walker('w2', 0, 800, '#7A5A45', 1.05, -9)}
    ${fig('noor', { x: 250, y: 804, pose: 'sit', mood: 'calm', arms: [0, -60], alen: 96, headCls: 'glanceonce' })}
    <g class="stranger" opacity=".5">${fig('him', { x: 1500, y: 790, s: .75, flip: true, mood: 'calm', top: '#241a1a', skin: '#2a1f1b', pants: '#14141a' })}</g>
    <rect x="200" y="640" width="560" height="34" rx="6" fill="#6B5636"/><rect x="240" y="674" width="22" height="130" fill="#5B4830"/><rect x="700" y="674" width="22" height="130" fill="#5B4830"/>
    <rect x="410" y="500" width="250" height="140" rx="8" fill="#26302B"/><rect x="422" y="512" width="226" height="116" fill="#CFE6D2"/><g class="scrollwin">${[0, 1, 2].map((r) => [0, 1, 2, 3].map((c) => `<rect x="${438 + c * 52}" y="${526 + r * 34}" width="40" height="26" rx="5" fill="#6F8466" opacity=".7"/>`).join('')).join('')}</g><rect x="510" y="640" width="50" height="20" fill="#26302B"/>
    <g class="dust">${Array.from({ length: 14 }, () => `<circle cx="${(rnd() * 1600).toFixed(0)}" cy="${(rnd() * 700).toFixed(0)}" r="3" fill="#FFF6D8" opacity=".6" style="animation-delay:${(rnd() * 8).toFixed(1)}s"/>`).join('')}</g>`,

  // Tuesday night: she writes it all down; his shadow passes under the door and she freezes, then goes on
  nightdesk: () => `${room('#14201F', '#0E1615', 700)}
    ${windowFrame(70, 90, 340, 340, '#1C2D3F', '#26362F', `${stars(10, 120, 410, 90, 300)}<circle cx="300" cy="200" r="38" fill="#F3EBC8"/><circle cx="316" cy="190" r="33" fill="#1C2D3F"/>`)}
    <rect x="1190" y="190" width="250" height="510" rx="8" fill="#26362F"/><rect x="1204" y="204" width="222" height="496" fill="#17201E"/><circle cx="1400" cy="460" r="9" fill="#8B7355"/>
    <rect x="1190" y="696" width="250" height="14" fill="#FFD98A" opacity=".55"/><g class="shadowpass"><rect x="1230" y="680" width="34" height="30" fill="#05080A"/><rect x="1300" y="680" width="34" height="30" fill="#05080A"/></g>
    <rect x="130" y="640" width="860" height="38" rx="8" fill="#4A3A28"/><rect x="170" y="678" width="24" height="220" fill="#3C2E20"/><rect x="900" y="678" width="24" height="220" fill="#3C2E20"/>
    <g class="lamp"><polygon points="640,420 520,640 900,640 780,420" fill="#FFD98A" opacity=".16"/><rect x="700" y="430" width="14" height="190" fill="#8B7355"/><path d="M650 430 L780 430 L750 360 L680 360Z" fill="#E0A94F"/><rect x="660" y="618" width="90" height="12" rx="6" fill="#8B7355"/></g>
    ${fig('noor', { x: 300, y: 790, pose: 'sit', mood: 'sad', arms: [0, -78], acls: ['', 'writing'], alen: 120, cls: 'freeze', headCls: 'bow' })}
    <g transform="rotate(-4 540 640)"><rect x="470" y="618" width="230" height="22" fill="#E9E1C8"/></g>
    <path class="write" d="M492 606 H640 M492 594 H600 M492 582 H650" stroke="#4A5B6F" stroke-width="4" fill="none" stroke-linecap="round" stroke-dasharray="190" stroke-dashoffset="190"/><g class="whisper late">${helper(590, 520, 34)}</g>`,

  // Wednesday dawn: Noor runs with Elise, free for an hour
  run: () => `<defs><linearGradient id="dawn" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#7FA2A8"/><stop offset=".55" stop-color="#F0C98B"/><stop offset="1" stop-color="#F7E4B6"/></linearGradient></defs>
    <rect width="1600" height="900" fill="url(#dawn)"/><circle class="sun" cx="1180" cy="520" r="120" fill="#FFF0C2" opacity=".9"/><circle cx="1180" cy="520" r="220" fill="#FFF0C2" opacity=".18"/>
    <path d="M0 560 Q300 440 640 540 T1300 520 T1600 560 V900 H0Z" fill="#9DB07A"/>
    <g class="trees">${Array.from({ length: 14 }, (_, i) => `<g transform="translate(${i * 230} 0)"><rect x="40" y="520" width="16" height="140" fill="#5B4A32"/><circle cx="48" cy="490" r="${50 + (i % 3) * 14}" fill="#5E7C42"/></g>`).join('')}</g>
    <rect y="700" width="1600" height="200" fill="#C9B88A"/><rect y="690" width="1600" height="20" fill="#7E9A5C"/>
    <g class="lines">${Array.from({ length: 20 }, (_, i) => `<rect x="${i * 120}" y="800" width="60" height="8" fill="#F3E9CB" opacity=".7"/>`).join('')}</g>
    ${[['noor', 360, 0], ['elise', 560, -.25]].map(([w, x, d]) => `<g transform="translate(${x} 0)"><g class="runner" style="animation-delay:${d}s">${fig(w, { x: 0, y: 860, mood: 'happy', arms: [40, -40], acls: ['swing', 'swing2'], alen: 104 })}</g></g>`).join('')}`,

  // Wednesday evening: two rooms, two phones, kind words crossing between them
  chat: (maya = false) => `<rect width="1600" height="900" fill="#3C3226"/><rect y="700" width="1600" height="200" fill="#2A2219"/>
    <rect x="800" y="0" width="800" height="900" fill="#403828"/><rect x="800" y="700" width="800" height="200" fill="#2E261B"/><rect x="798" y="0" width="4" height="900" fill="#1B1610" opacity=".7"/>
    <g class="lamp"><ellipse cx="380" cy="520" rx="420" ry="360" fill="#FFD28A" opacity=".11"/><ellipse cx="1220" cy="520" rx="420" ry="360" fill="#FFD28A" opacity=".11"/></g>
    ${windowFrame(110, 110, 300, 260, '#2F3B58', '#5B4A36')}${windowFrame(1160, 110, 300, 260, '#2F3B58', '#5B4A36')}
    <rect x="90" y="650" width="560" height="70" rx="20" fill="#7C6A58"/><rect x="90" y="560" width="110" height="160" rx="30" fill="#8A7766"/>
    ${fig('noor', { x: 270, y: 712, pose: 'sit', mood: 'sad', arms: [0, -72], alen: 90, cls: 'calmer', headCls: 'bow' })}${phone(396, 560, '#CFE7BE', -10)}
    <rect x="940" y="620" width="560" height="100" rx="26" fill="#7B5E4A"/><rect x="1440" y="540" width="90" height="180" rx="30" fill="#8A6A54"/>
    ${fig('elise', { x: 1290, y: 712, pose: 'sit', flip: true, mood: 'happy', arms: [0, -72], alen: 90, headCls: 'nod' })}${phone(1166, 560, '#CFE7BE', 10)}
    ${maya ? `<g class="mayain">${fig('maya', { x: 1440, y: 712, pose: 'sit', flip: true, mood: 'happy', arms: [0, 0], alen: 90 })}</g>` : ''}
    ${[0, 1, 2, 3].map((i) => bubble(420 + i * 190, 520, 170, i % 2 ? '#D8E3CF' : '#B7CFA5', -i * 2.6)).join('')}`,

  // Planning and support: Noor works through her plan; Priya on the support team answers
  help: () => `<rect width="1600" height="900" fill="#3A3128"/><rect y="700" width="1600" height="200" fill="#2A2219"/>
    <g class="lamp"><ellipse cx="320" cy="500" rx="420" ry="340" fill="#FFD28A" opacity=".12"/></g>
    <rect x="1000" y="0" width="600" height="900" fill="#202A2E"/><rect x="1000" y="700" width="600" height="200" fill="#182024"/>
    <rect x="90" y="650" width="560" height="34" rx="8" fill="#7B5E3A"/><rect x="130" y="684" width="24" height="210" fill="#6D5232"/><rect x="590" y="684" width="24" height="210" fill="#6D5232"/>
    ${fig('noor', { x: 250, y: 800, pose: 'sit', mood: 'calm', arms: [0, -66], alen: 100 })}
    <g transform="rotate(-3 470 636)"><rect x="380" y="590" width="190" height="52" rx="6" fill="#F6F1E3"/>${[0, 1, 2].map((i) => `<rect x="396" y="${602 + i * 14}" width="12" height="9" fill="none" stroke="#4E7A43" stroke-width="2.5"/><path class="tick" style="animation-delay:${i * 1.6}s" d="M397 ${606 + i * 14} l4 5 l8 -9" stroke="#4E7A43" stroke-width="3.5" fill="none"/><rect x="418" y="${604 + i * 14}" width="${110 - i * 14}" height="6" fill="#B8B09A"/>`).join('')}</g>
    <rect x="1100" y="600" width="460" height="34" rx="8" fill="#26323A"/>
    ${fig('priya', { x: 1250, y: 800, pose: 'sit', flip: true, mood: 'happy', arms: [0, -52], alen: 100 })}
    <rect x="1120" y="440" width="240" height="160" rx="10" fill="#10171C"/><rect x="1132" y="452" width="216" height="136" fill="#1D2E33"/><rect x="1150" y="474" width="140" height="10" fill="#7DD3FC" opacity=".7"/><rect x="1150" y="498" width="100" height="10" fill="#9DB28F" opacity=".7"/>
    ${bubble(1250, 300, 160, '#CFE7BE', 0)}${helper(800, 460, 54)}`,

  // The walk to Elise's: she leaves his lit window behind; the route glows ahead
  street: () => `<defs><linearGradient id="dusk" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2D3A55"/><stop offset=".7" stop-color="#C98B56"/><stop offset="1" stop-color="#E7B27A"/></linearGradient></defs>
    <rect width="1600" height="900" fill="url(#dusk)"/>${stars(10, 40, 260)}
    <g class="pan p1">${skyline(700, '#2A3347', .3)}${skyline(700, '#2A3347', .3, 1700)}</g>
    <rect x="40" y="340" width="300" height="370" fill="#3A2F2A"/><rect x="40" y="326" width="300" height="24" fill="#2A211D"/><rect x="100" y="400" width="130" height="120" fill="#FFD98A" opacity=".85"/><g class="himwin"><ellipse cx="165" cy="470" rx="34" ry="42" fill="#3A1414"/><rect x="132" y="496" width="66" height="30" fill="#3A1414"/></g>
    <rect x="1250" y="400" width="280" height="310" fill="#33402F"/><rect x="1250" y="386" width="280" height="22" fill="#26301F"/><rect x="1370" y="560" width="70" height="150" fill="#FFD98A" opacity=".9"/><circle cx="1405" cy="520" r="14" fill="#FFD98A"/><ellipse cx="1405" cy="560" rx="150" ry="170" fill="#FFD98A" opacity=".16"/>
    <rect y="720" width="1600" height="180" fill="#3A3A3E"/><rect y="700" width="1600" height="26" fill="#6C6A66"/>
    <g class="lines">${Array.from({ length: 20 }, (_, i) => `<rect x="${i * 120}" y="830" width="60" height="8" fill="#F3E9CB" opacity=".6"/>`).join('')}</g>
    <path class="routeline" d="M120 810 C 420 800 760 770 1380 760" stroke="#7DD3FC" stroke-width="7" stroke-dasharray="4 20" stroke-linecap="round" fill="none"/>
    <g class="noorwalk"><g class="runner slowbob">${fig('noor', { x: 0, y: 790, mood: 'calm', arms: [18, -14], alen: 112 })}</g><rect x="-52" y="520" width="34" height="76" rx="12" fill="#3A4F31"/>${phone(40, 560, '#9ED08A', 12)}</g>`,

  // Thursday night: he towers over her, shouting; she can't call or type, so she holds the olive and Olive sends help
  alarm: () => `<defs><radialGradient id="hw" cx=".5" cy=".1" r=".9"><stop offset="0" stop-color="#9ED08A" stop-opacity=".55"/><stop offset="1" stop-color="#9ED08A" stop-opacity="0"/></radialGradient></defs>${room('#0E1215', '#090C0E', 700)}
    ${windowFrame(1130, 90, 330, 330, '#131B25', '#1A2229', `${stars(7, 120, 390, 1150, 290)}<circle cx="1360" cy="200" r="30" fill="#E8E1C0" opacity=".85"/>`)}
    <ellipse class="loom big" cx="1000" cy="640" rx="720" ry="110" fill="#000" opacity=".5"/>
    <rect x="70" y="580" width="520" height="160" rx="22" fill="#26323A"/><rect x="70" y="520" width="110" height="220" rx="22" fill="#2C3A44"/>
    ${fig('noor', { x: 330, y: 790, mood: 'sad', arms: [34, 6], alen: 110, cls: 'tremble', headCls: 'slump' })}
    ${phone(400, 560, '#E53935')}<circle class="pr" cx="400" cy="560" r="32" fill="none" stroke="#E53935" stroke-width="5"/><circle class="pr" style="animation-delay:-1s" cx="400" cy="560" r="32" fill="none" stroke="#E53935" stroke-width="5"/><circle class="pr" style="animation-delay:-2s" cx="400" cy="560" r="32" fill="none" stroke="#E53935" stroke-width="5"/>
    <g class="him-storm quick">${fig('him', { x: 1020, y: 810, s: 1.34, flip: true, mood: 'angry', arms: [26, -92], acls: ['', 'shake'], alen: 124, cls: 'lean' })}<g class="burst-pop fade">${burst(1000, 190, 96)}${burst(1170, 120, 52, -.6)}</g></g><rect class="wash" width="1600" height="900" fill="url(#hw)"/>
    <path class="signal" d="M410 520 C 520 260 900 120 1340 70" stroke="#9ED08A" stroke-width="6" fill="none" stroke-dasharray="10 18" stroke-linecap="round"/><g class="help-arrive">${helper(1400, 66, 40)}</g>`,

  // Marcus at the admin desk: the alert opens by itself, a live map, a red dot moving
  office: () => `${room('#10171C', '#0C1115', 600)}<g opacity=".9">${skyline(560, '#1B2631', .35)}</g>
    ${[[110, 280], [500, 250]].map(([x, y], i) => `<g><rect x="${x}" y="${y}" width="340" height="220" rx="12" fill="#1A232B"/><rect x="${x + 14}" y="${y + 14}" width="312" height="192" fill="#16222B"/><g stroke="#2F4A4E" stroke-width="2">${Array.from({ length: 6 }, (_, k) => `<line x1="${x + 14}" y1="${y + 14 + k * 32}" x2="${x + 326}" y2="${y + 14 + k * 32}"/>`).join('')}${Array.from({ length: 9 }, (_, k) => `<line x1="${x + 14 + k * 36}" y1="${y + 14}" x2="${x + 14 + k * 36}" y2="${y + 206}"/>`).join('')}</g><path d="M${x + 40} ${y + 180} C ${x + 120} ${y + 140} ${x + 200} ${y + 120} ${x + 290} ${y + 50}" stroke="#7DD3FC" stroke-width="4" fill="none" stroke-dasharray="3 8"/><circle class="blip" style="animation-delay:${-i * 1.3}s" cx="${x + 200}" cy="${y + 105}" r="10" fill="#E53935"/></g>`).join('')}
    <g class="alertpop"><rect x="900" y="250" width="300" height="190" rx="14" fill="#2A1618"/><rect x="900" y="250" width="300" height="46" rx="14" fill="#E53935"/><rect x="926" y="318" width="170" height="12" fill="#F4D6D4" opacity=".8"/><rect x="926" y="344" width="120" height="12" fill="#F4D6D4" opacity=".6"/><rect x="926" y="382" width="110" height="34" rx="17" fill="#CFE7BE"/></g>
    <rect x="90" y="620" width="1420" height="38" rx="8" fill="#26323A"/>
    ${fig('marcus', { x: 1340, y: 830, pose: 'sit', flip: true, mood: 'calm', arms: [0, -58], alen: 100, cls: 'alertlean' })}${phone(1090, 596, '#E53935')}
    <g class="lamp"><ellipse cx="800" cy="420" rx="760" ry="320" fill="#7DD3FC" opacity=".05"/></g>`,

  // Safe at Elise's: Noor and Elise on the sofa, tea, a blanket; the worst is over
  safe: () => `${room('#3A2F28', '#2B221C', 690)}
    <g class="lamp"><ellipse cx="1180" cy="440" rx="560" ry="420" fill="#FFD28A" opacity=".16"/></g>
    ${windowFrame(1040, 100, 380, 340, '#1F2B3C', '#4E3E31', `${stars(7, 140, 420, 1060, 330)}<circle cx="1290" cy="230" r="36" fill="#F3EBC8"/>`)}
    <rect x="90" y="560" width="620" height="180" rx="40" fill="#7C5E4A"/><rect x="80" y="500" width="110" height="240" rx="34" fill="#8A6A54"/><rect x="620" y="500" width="100" height="240" rx="34" fill="#8A6A54"/>
    ${fig('noor', { x: 270, y: 730, pose: 'sit', mood: 'calm', arms: [0, -50], alen: 90, headCls: 'rest' })}${fig('elise', { x: 460, y: 730, pose: 'sit', flip: true, mood: 'happy', arms: [40, 0], alen: 96 })}
    <rect x="150" y="650" width="520" height="92" rx="26" fill="#6F8466"/><path d="M200 650 q160 -42 340 0 t130 -6" stroke="#9DB28F" stroke-width="8" fill="none"/>
    <rect x="780" y="660" width="70" height="60" rx="9" fill="#C8BFA4"/><g class="steam"><path d="M804 648 q-14 -26 0 -48 q14 -22 0 -42" stroke="#fff" stroke-width="7" fill="none" stroke-linecap="round" opacity=".5"/></g>
    <g class="warm"><ellipse cx="420" cy="560" rx="600" ry="380" fill="#FFD28A" opacity=".22"/></g><g class="lamp"><path d="M960 640 L1040 640 L1024 580 L976 580Z" fill="#F0C987"/><rect x="996" y="640" width="8" height="70" fill="#8B7355"/></g><g class="help-arrive soft">${helper(900, 230, 52)}</g>`,

  // Staff desk: Priya works through the plan with a headset on; the checklist fills; the alert closes
  staff: () => `${room('#1B2A2D', '#12191C', 640)}
    <g class="lamp"><ellipse cx="500" cy="420" rx="620" ry="380" fill="#7DD3FC" opacity=".06"/></g>
    <rect x="100" y="640" width="720" height="38" rx="8" fill="#26323A"/>
    <rect x="260" y="360" width="340" height="250" rx="12" fill="#10171C"/><rect x="274" y="374" width="312" height="222" fill="#1D2E33"/>${[0, 1, 2, 3].map((i) => `<rect x="296" y="${398 + i * 44}" width="16" height="16" rx="3" fill="none" stroke="#9ED08A" stroke-width="3"/><path class="tick" style="animation-delay:${i * 1.5}s" d="M298 ${407 + i * 44} l5 6 l10 -12" stroke="#9ED08A" stroke-width="4" fill="none"/><rect x="326" y="${402 + i * 44}" width="${200 - i * 24}" height="9" fill="#9DB28F" opacity=".7"/>`).join('')}
    ${fig('priya', { x: 190, y: 820, pose: 'sit', mood: 'happy', arms: [0, -52], alen: 100 })}
    <rect x="1000" y="640" width="480" height="38" rx="8" fill="#26323A"/><rect x="1060" y="420" width="260" height="190" rx="12" fill="#10171C"/><rect x="1072" y="432" width="236" height="166" fill="#16222B"/>
    ${fig('marcus', { x: 1400, y: 830, pose: 'sit', flip: true, mood: 'calm', arms: [0, -58], alen: 100 })}
    <g class="closed"><circle cx="1190" cy="515" r="56" fill="#4E7A43"/><path d="M1162 515 L1184 540 L1222 492" stroke="#fff" stroke-width="10" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>${helper(800, 250, 50)}`,

  // The next morning: sunrise through the window, Noor with a mug, standing a little taller
  dawn: () => `<defs><linearGradient id="sunr" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#7FA2A8"/><stop offset=".6" stop-color="#F0C98B"/><stop offset="1" stop-color="#F7E4B6"/></linearGradient></defs>
    ${room('#E7D9B4', '#B79A6B', 700)}
    <rect x="780" y="80" width="640" height="560" rx="10" fill="#7C6A48"/><rect x="800" y="100" width="600" height="520" fill="url(#sunr)"/><circle class="sun" cx="1100" cy="470" r="90" fill="#FFF0C2"/><path d="M800 520 Q960 440 1100 510 T1400 490 V620 H800Z" fill="#9DB07A"/><g class="rays"><polygon points="1100,470 700,900 1000,900" fill="#FFF3C4" opacity=".3"/></g>
    <line x1="1100" y1="100" x2="1100" y2="620" stroke="#7C6A48" stroke-width="10"/>
    <g class="noor-in">${fig('noor', { x: 560, y: 800, mood: 'happy', arms: [0, -48], alen: 96 })}<rect x="640" y="540" width="46" height="40" rx="8" fill="#F1ECE0"/><g class="steam"><path d="M656 530 q-12 -24 0 -44 q12 -20 0 -40" stroke="#fff" stroke-width="7" fill="none" stroke-linecap="round" opacity=".55"/></g></g><g class="help-arrive soft">${helper(300, 300, 50)}</g>`,
};
SCENES.chat3 = () => SCENES.chat(true);
SCENES.advocate = SCENES.help;
SCENES.broken = SCENES.tense;

const BEAT_SCENE = {
  reach: 'advocate', onboard: 'advocate', cnews: 'kitchen', cfit: 'run', food: 'run', cweb: 'library', monday: 'kitchen', pin: 'kitchen', home: 'kitchen', evening: 'tense',
  recoveryset: 'nightdesk', broken: 'broken', recovery: 'library', wednesday: 'nightdesk', docs: 'nightdesk', setup: 'nightdesk', chat: 'chat', group: 'chat3',
  plan: 'help', share: 'help', support: 'help', consult: 'help', map: 'street', friday: 'alarm', report: 'alarm', admin: 'office', saturday: 'safe', staff: 'staff', resolve: 'staff', end: 'dawn',
};

const REDUCED_MQ = matchMedia('(prefers-reduced-motion: reduce)');
const SHIELD_MODE = {
  tense: 'strong', alarm: 'strong', kitchen: 'strong', nightdesk: 'strong', street: 'strong',
  advocate: 'calm', chat: 'calm', chat3: 'calm', help: 'calm', safe: 'calm', dawn: 'calm', library: 'calm', office: 'calm', staff: 'calm', run: 'calm',
  broken: 'off',
};
let svgRoot = null, videoRoot = null, posterRoot = null, shieldRoot = null, use3D = null;
let decks = [], posterDecks = [], activeDeck = 0, curKey = null, svgFallback = false, resizeBound = false;

function buildSvg() {
  const bg = document.getElementById('stagebg');
  if (!bg || svgRoot) return;
  svgRoot = document.createElement('div'); svgRoot.id = 'scene'; svgRoot.setAttribute('aria-hidden', 'true');
  for (const [name, fn] of Object.entries(SCENES)) {
    seed = 11 + name.length * 7;
    const s = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    s.setAttribute('viewBox', '0 0 1600 900'); s.setAttribute('preserveAspectRatio', 'xMidYMid slice'); s.setAttribute('class', 'sc sc-' + name); s.dataset.s = name;
    s.innerHTML = fn(); svgRoot.appendChild(s);
  }
  bg.insertBefore(svgRoot, bg.firstChild);
}

function buildMedia() {
  const bg = document.getElementById('stagebg');
  if (!bg) return;
  if (use3D === null) use3D = initStage3D(bg);
  if (videoRoot) return;
  videoRoot = document.createElement('div'); videoRoot.id = 'scene-video'; videoRoot.setAttribute('aria-hidden', 'true');
  decks = [0, 1].map(() => {
    const v = document.createElement('video');
    v.className = 'sv-deck';
    v.muted = true; v.loop = true; v.playsInline = true; v.preload = 'auto';
    v.setAttribute('muted', ''); v.setAttribute('playsinline', '');
    v.addEventListener('error', () => {
      if (!v.getAttribute('data-scene')) return;
      svgFallback = true;
      stopVideos();
      showSvg(curKey);
    });
    videoRoot.appendChild(v);
    return v;
  });
  posterRoot = document.createElement('div'); posterRoot.id = 'scene-poster'; posterRoot.setAttribute('aria-hidden', 'true');
  posterDecks = [0, 1].map(() => {
    const img = document.createElement('img');
    img.className = 'sp-deck'; img.alt = '';
    posterRoot.appendChild(img);
    return img;
  });
  bg.insertBefore(posterRoot, bg.firstChild);
  bg.insertBefore(videoRoot, bg.firstChild);
  shieldRoot = document.createElement('div');
  shieldRoot.id = 'scene-shield';
  shieldRoot.setAttribute('aria-hidden', 'true');
  shieldRoot.innerHTML = `<svg class="sh-arc" viewBox="0 0 1600 900" preserveAspectRatio="xMidYMid slice"><defs><linearGradient id="shBeam" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#C9E29A" stop-opacity="0"/><stop offset=".5" stop-color="#A6DA8E" stop-opacity=".62"/><stop offset="1" stop-color="#C9E29A" stop-opacity="0"/></linearGradient><radialGradient id="shWash" cx=".34" cy=".5" r=".42"><stop offset="0" stop-color="#87C975" stop-opacity=".28"/><stop offset="1" stop-color="#87C975" stop-opacity="0"/></radialGradient></defs><rect width="1600" height="900" fill="url(#shWash)"/><path d="M565 40 Q475 450 565 860" fill="none" stroke="url(#shBeam)" stroke-width="18" stroke-linecap="round"/><path d="M565 40 Q475 450 565 860" fill="none" stroke="#E4F5D8" stroke-opacity=".42" stroke-width="2.5" stroke-linecap="round"/></svg><div class="sh-crest"><span class="sh-ring"></span><img src="/brand/olive.svg" alt=""></div>`;
  bg.appendChild(shieldRoot);
  if (!resizeBound) {
    resizeBound = true;
    addEventListener('resize', () => { if (curKey) renderKey(curKey, true); });
    REDUCED_MQ.addEventListener?.('change', () => { if (curKey) renderKey(curKey, true); });
  }
}

function stopVideos() {
  for (const v of decks) {
    v.classList.remove('on');
    v.removeAttribute('data-scene');
    v.pause();
    v.innerHTML = '';
    v.removeAttribute('src');
    v.removeAttribute('poster');
  }
  if (videoRoot) videoRoot.classList.remove('active');
}

function stopPosters() {
  for (const p of posterDecks) p.classList.remove('on');
  if (posterRoot) posterRoot.classList.remove('active');
}

function showSvg(key) {
  buildSvg();
  if (!svgRoot) return;
  svgRoot.querySelectorAll('.sc').forEach((s) => s.classList.toggle('on', s.dataset.s === key));
  document.body.classList.toggle('has-scene', !!svgRoot.querySelector('.sc.on'));
}

function renderKey(key, force = false) {
  buildMedia();
  if (!videoRoot) return;
  if (innerWidth < 900 || document.body.classList.contains('clean')) {
    setStageActive(false);
    stopVideos();
    stopPosters();
    if (shieldRoot) shieldRoot.dataset.mode = 'off';
    if (svgRoot) svgRoot.querySelectorAll('.sc').forEach((s) => s.classList.remove('on'));
    document.body.classList.remove('has-scene');
    return;
  }
  if (use3D) {
    stopVideos();
    stopPosters();
    if (shieldRoot) shieldRoot.dataset.mode = 'off';
    setStageScene(key);
    setStageActive(true, REDUCED_MQ.matches);
    document.body.classList.add('has-scene');
    return;
  }
  if (shieldRoot) shieldRoot.dataset.mode = SHIELD_MODE[key] || 'calm';
  if (svgFallback) {
    stopVideos();
    stopPosters();
    showSvg(key);
    return;
  }
  if (REDUCED_MQ.matches) {
    stopVideos();
    posterRoot.classList.add('active');
    const prev = posterDecks[activeDeck];
    activeDeck = 1 - activeDeck;
    const next = posterDecks[activeDeck];
    next.src = `/tour/video/${key}.jpg`;
    next.classList.add('on');
    if (prev !== next) prev.classList.remove('on');
    document.body.classList.add('has-scene');
    return;
  }
  stopPosters();
  videoRoot.classList.add('active');
  const prev = decks[activeDeck];
  if (!force && prev.dataset.scene === key && prev.classList.contains('on')) return;
  activeDeck = 1 - activeDeck;
  const next = decks[activeDeck];
  next.dataset.scene = key;
  next.poster = `/tour/video/${key}.jpg`;
  next.innerHTML = `<source src="/tour/video/${key}.webm" type="video/webm"><source src="/tour/video/${key}.mp4" type="video/mp4">`;
  next.load();
  const reveal = () => {
    if (next.dataset.scene !== key) return;
    next.play().catch(() => {});
    next.classList.add('on');
    if (prev !== next) prev.classList.remove('on');
  };
  if (next.readyState >= 2) reveal();
  else {
    next.addEventListener('canplay', reveal, { once: true });
    setTimeout(reveal, 220);
  }
  document.body.classList.add('has-scene');
}

export function setScene(name) {
  const key = BEAT_SCENE[name] || name;
  if (key === curKey && !svgFallback && !use3D) {
    if (videoRoot?.classList.contains('active') || posterRoot?.classList.contains('active')) return;
  }
  curKey = key;
  renderKey(key);
}

export function stageCue(name) {
  if (use3D) triggerStageCue(name);
}
