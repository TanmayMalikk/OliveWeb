import { block, riseLines, lines, fadeUp, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display hero', 'left:120px;top:110px;width:1280px', `<div data-split>${c.head}</div>`);
  s.sub = block(s.root, 'body muted', 'left:124px;top:540px;width:760px', c.sub);
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.1, dir, { dur: 1.2, stagger: 0.14 });
  tl.call(() => s.ctx.theme('day', { duration: 0.9 }), null, 2.2); // one tap: back to the daylight cover
  fadeUp(tl, s.sub, 2.6);
}
export const exit = exitDefault;