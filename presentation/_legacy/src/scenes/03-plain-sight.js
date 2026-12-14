import { block, wipe, riseLines, lines, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h1', 'left:120px;top:170px;width:860px', `<div data-split>${c.head}</div>`);
  s.rows = block(s.root, '', 'left:120px;top:680px;width:760px', `<ul class="rows">${c.rows.map(([a, b]) => `<li><span>${a}</span><span>${b}</span></li>`).join('')}</ul>`);
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.1, dir, { dur: 1.1, stagger: 0.1 });
  wipe(tl, s.rows.querySelectorAll('li'), 0.7, { stagger: 0.1 });
}
export const exit = exitDefault;