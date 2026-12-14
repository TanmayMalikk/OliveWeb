import { block, drawRule, riseLines, lines, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:120px;top:150px;width:580px', `<div data-split>${c.head}</div>`);
  s.items = c.items.map(([a, b], i) => ({
    rule: block(s.root, 'rule', `left:1290px;top:${230 + i * 230}px;width:510px;height:1px`, ''),
    n: block(s.root, '', `left:1290px;top:${252 + i * 230}px;width:510px`, `<div class="display h3">${a}</div><div class="small muted" style="margin-top:8px">${b}</div>`) }));
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.4, dir);
  s.items.forEach((it, i) => {
    drawRule(tl, it.rule, 0.8 + i * 0.25, { dur: 0.8 });
    tl.fromTo(it.n, { autoAlpha: 0, x: 40 }, { autoAlpha: 1, x: 0, duration: 0.9, ease: 'expo.out' }, 0.95 + i * 0.25);
  });
}
export const exit = exitDefault;