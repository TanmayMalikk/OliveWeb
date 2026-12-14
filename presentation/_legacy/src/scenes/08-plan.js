import { block, drawRule, riseLines, lines, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:940px;top:160px;width:860px', `<div data-split>${c.head}</div>`);
  s.rows = block(s.root, '', 'left:940px;top:470px;width:820px', `<ul class="rows">${c.rows.map(([a]) => `<li><span>${a}</span></li>`).join('')}</ul>`);
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.5, dir);
  tl.fromTo(s.rows.querySelectorAll('li'), { x: 70, autoAlpha: 0 }, { x: 0, autoAlpha: 1, duration: 0.9, ease: 'expo.out', stagger: 0.12 }, 0.95);
}
export const exit = exitDefault;