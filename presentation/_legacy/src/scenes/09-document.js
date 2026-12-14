import { block, drawRule, riseLines, lines, fadeUp, base, exitDefault } from './util.js';
export function build(s) {
  s.items = s.data.copy.items.map(([a, b], i) => {
    const top = 130 + i * 290;
    return { rule: block(s.root, 'rule', `left:120px;top:${top}px;width:1000px;height:1px`, ''),
      t: block(s.root, 'display h2', `left:120px;top:${top + 32}px;width:1000px`, `<div data-split>${a}</div>`),
      d: block(s.root, 'body muted', `left:120px;top:${top + (a.length > 24 ? 222 : 130)}px;width:700px`, b) };
  });
}
export function enter(tl, dir, s) {
  base(tl, s);
  s.items.forEach((it, i) => {
    const at = 0.4 + i * 0.45;
    drawRule(tl, it.rule, at, { dur: 0.9 });
    riseLines(tl, lines(it.t), at + 0.15, dir, { dur: 1.0 });
    fadeUp(tl, it.d, at + 0.55, { y: 10 });
  });
}
export const exit = exitDefault;