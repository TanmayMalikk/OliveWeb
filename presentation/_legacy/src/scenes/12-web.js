import { block, riseLines, lines, fadeUp, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:120px;top:84px;width:1200px', `<div data-split>${c.head}</div>`);
  s.sub = block(s.root, 'body muted', 'left:120px;top:186px;width:760px', c.sub);
}
export function enter(tl, dir, s) {
  base(tl, s);
  tl.call(() => s.ctx.stage.loadPortal(), null, 0);
  riseLines(tl, lines(s.head), 0.5, dir);
  fadeUp(tl, s.sub, 1.0);
}
export const exit = exitDefault;