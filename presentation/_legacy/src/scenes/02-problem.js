import { block, drawRule, riseLines, lines, fadeUp, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h1', 'left:120px;top:200px;width:1560px', `<div data-split>${c.head}</div>`);
  s.rule = block(s.root, 'rule', 'left:120px;top:760px;width:120px;height:1px', '');
  s.sub = block(s.root, 'body muted', 'left:120px;top:790px;width:700px', c.sub);
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.1, dir, { dur: 1.4, stagger: 0.14 });
  drawRule(tl, s.rule, 1.5, { dur: 1.1 });
  fadeUp(tl, s.sub, 1.9, { y: 12, dur: 1.1 });
}
export const exit = exitDefault;