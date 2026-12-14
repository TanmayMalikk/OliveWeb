import { block, wipe, riseLines, lines, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:1340px;top:170px;width:470px', `<div data-split>${c.head}</div>`);
  s.rows = block(s.root, '', 'left:1340px;top:600px;width:470px', `<ul class="rows">${c.rows.map(([a]) => `<li><span>${a}</span></li>`).join('')}</ul>`);
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.6, dir);
  tl.fromTo(s.rows.querySelectorAll('li'), { autoAlpha: 0, y: 16 }, { autoAlpha: 1, y: 0, duration: 0.7, ease: 'power3.out', stagger: 0.1 }, 1.1);
}
export const exit = exitDefault;