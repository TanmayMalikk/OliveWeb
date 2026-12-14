import { block, wipe, riseLines, lines, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:1100px;top:200px;width:700px', `<div data-split>${c.head}</div>`);
  s.rows = block(s.root, '', 'left:1100px;top:660px;width:700px', `<ul class="rows">${c.rows.map(([a, b]) => `<li><span>${a}</span><span>${b}</span></li>`).join('')}</ul>`);
}
export function enter(tl, dir, s) {
  base(tl, s);
  tl.call(() => s.ctx.theme('night', { duration: 1.2 }), null, 0); // going inside: the stage darkens first, then the copy rises
  riseLines(tl, lines(s.head), 1.0, dir, { dur: 1.0 });
  wipe(tl, s.rows.querySelectorAll('li'), 1.7, { stagger: 0.2, dur: 1.1 });
}
export const exit = exitDefault;