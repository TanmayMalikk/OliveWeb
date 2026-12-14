import gsap from 'gsap';

export const EXPO = 'expo.out';

export function h(html) { const t = document.createElement('template'); t.innerHTML = html.trim(); return t.content.firstElementChild; }

/** Absolutely positioned copy block. style is a canvas-px style string. */
export function block(root, cls, style, html) {
  const n = h(`<div class="copy ${cls}" style="${style}">${html}</div>`); root.appendChild(n); return n;
}

/** Wrap the words of [data-split] elements into masked lines (measured). Call after fonts are loaded. */
export function splitAll(root) {
  root.querySelectorAll('[data-split]').forEach((el) => {
    const words = el.textContent.trim().split(/\s+/);
    el.innerHTML = words.map((w) => `<span class="w">${w}</span>`).join(' ');
    const groups = []; let top = null;
    el.querySelectorAll('.w').forEach((w) => { if (top === null || Math.abs(w.offsetTop - top) > 8) { groups.push([]); top = w.offsetTop; } groups[groups.length - 1].push(w.textContent); });
    el.setAttribute('aria-label', words.join(' '));
    el.innerHTML = groups.map((g) => `<span class="line" aria-hidden="true"><span class="li">${g.join(' ')}</span></span>`).join('');
  });
}
export const lines = (n) => n.querySelectorAll('.li');

export function riseLines(tl, nodes, at = 0, dir = 1, { dur = 0.9, stagger = 0.07 } = {}) {
  return tl.fromTo(nodes, { yPercent: 108 * dir }, { yPercent: 0, duration: dur, ease: EXPO, stagger }, at);
}
export function fadeUp(tl, nodes, at = 0, { y = 22, dur = 0.8, stagger = 0.08 } = {}) {
  return tl.fromTo(nodes, { autoAlpha: 0, y }, { autoAlpha: 1, y: 0, duration: dur, ease: 'power3.out', stagger }, at);
}
export function wipe(tl, nodes, at = 0, { dur = 0.9, stagger = 0.09 } = {}) {
  return tl.fromTo(nodes, { clipPath: 'inset(0 100% 0 0)' }, { clipPath: 'inset(0 0% 0 0)', duration: dur, ease: 'power3.out', stagger }, at);
}
export function drawRule(tl, nodes, at = 0, { dur = 0.9, stagger = 0.1 } = {}) {
  return tl.fromTo(nodes, { scaleX: 0 }, { scaleX: 1, duration: dur, ease: 'power3.inOut', stagger }, at);
}
/** Reset whatever the previous exit left behind. */
export function base(tl, s) { tl.set(s.root.querySelectorAll('.copy'), { opacity: 1, y: 0, clearProps: 'clipPath' }, 0); }

export function exitDefault(tl, dir, s) {
  tl.to(s.root.querySelectorAll('.copy'), { opacity: 0, duration: 0.35, ease: 'power2.in' }, 0);
  tl.to(s.root.querySelectorAll('.li'), { yPercent: -40 * dir, duration: 0.35, ease: 'power2.in' }, 0);
}

/* The olive mark, built from the real olive.svg shapes (tile + five cream shapes), so it can draw in. */
const SHAPES = ['M65 191C100 136 151 102 199 68Z', 'M104 145C76 146 64 119 71 100C94 105 112 121 104 145Z', 'M142 111C121 94 131 66 146 58C161 78 159 98 142 111Z', 'M127 126C148 116 171 126 178 145C154 152 136 146 127 126Z'];
export function markSVG(size) {
  return `<svg class="mark" width="${size}" height="${size}" viewBox="0 0 256 256" aria-hidden="true"><rect class="m-tile" width="256" height="256" rx="58" fill="#435d35"/>
  <g fill="#f5f5e8" stroke="#f5f5e8" stroke-width="2.5" stroke-linejoin="round">${SHAPES.map((d) => `<path class="m-leaf" d="${d}"/>`).join('')}<ellipse class="m-leaf" cx="108" cy="172" rx="13" ry="18"/></g></svg>`;
}
export function drawMark(tl, node, at = 0) {
  const tile = node.querySelector('.m-tile');
  tl.fromTo(tile, { scale: 0.9, opacity: 0, transformOrigin: '50% 50%' }, { scale: 1, opacity: 1, duration: 0.8, ease: EXPO }, at);
  node.querySelectorAll('.m-leaf').forEach((p, i) => {
    let L = 400; try { L = Math.ceil(p.getTotalLength()) + 2; } catch { /* ignore */ }
    tl.fromTo(p, { strokeDasharray: L, strokeDashoffset: L, fillOpacity: 0 }, { strokeDashoffset: 0, duration: 1.0, ease: 'power2.inOut' }, at + 0.3 + i * 0.12);
    tl.to(p, { fillOpacity: 1, duration: 0.5, ease: 'power1.out' }, at + 1.1 + i * 0.1);
  });
}
export { gsap };
