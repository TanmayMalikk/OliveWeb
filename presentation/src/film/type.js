import gsap from 'gsap';

/** Typography that lives in the world. Lines are masked so they can rise into place. */
export function createType(parent, { cls = 't-h', lines = [], x = 0, y = 0, z = 0, align = 'left', dark = false, id = '' } = {}) {
  const el = document.createElement('div');
  el.className = `type ${cls}${dark ? ' dark' : ''}`;
  if (id) el.id = id;
  el.style.textAlign = align;
  el.innerHTML = lines.map((l) => `<span class="ln"><span>${l}</span></span>`).join('');
  parent.appendChild(el);
  // anchor: left/centre/right edge at x, vertical centre at y
  const xp = align === 'center' ? -50 : align === 'right' ? -100 : 0;
  gsap.set(el, { x, y, z, xPercent: xp, yPercent: -50, force3D: true });
  const spans = [...el.querySelectorAll('.ln > span')];
  gsap.set(spans, { yPercent: 115 });
  return { el, spans };
}

/** Add a line-rise reveal to the timeline. */
export function reveal(tl, t, type, { stagger = 0.12, duration = 1.1, ease = 'expo.out' } = {}) {
  tl.to(type.spans, { yPercent: 0, duration, ease, stagger }, t);
}
/** Lines leave upward (continuing the same direction they arrived). */
export function conceal(tl, t, type, { stagger = 0.06, duration = 0.7, ease = 'power3.in', dir = -1 } = {}) {
  tl.to(type.spans, { yPercent: dir < 0 ? -115 : 115, duration, ease, stagger }, t);
}
