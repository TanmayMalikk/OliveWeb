import { block, drawRule, riseLines, lines, base, exitDefault } from './util.js';
const LEFTS = [120, 560, 1000, 1440];
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:120px;top:84px;width:800px', `<div data-split>${c.head}</div>`);
  s.roles = c.roles.map(([a, b], i) => ({
    rule: block(s.root, 'rule', `left:${LEFTS[i]}px;top:920px;width:380px;height:1px`, ''),
    n: block(s.root, 'cap', `left:${LEFTS[i]}px;top:940px;width:380px`, `<b>${a}</b><span>${b}</span>`) }));
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.5, dir);
  s.roles.forEach((r, i) => {
    drawRule(tl, r.rule, 1.0 + i * 0.12, { dur: 0.8 });
    tl.fromTo(r.n, { autoAlpha: 0, y: 12 }, { autoAlpha: 1, y: 0, duration: 0.7, ease: 'power3.out' }, 1.2 + i * 0.12);
  });
}
export const exit = exitDefault;