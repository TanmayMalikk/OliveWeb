import { block, fadeUp, riseLines, lines, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:120px;top:150px;width:520px', `<div data-split>${c.head}</div>`);
  s.side = block(s.root, 'body muted', 'left:1330px;top:760px;width:430px', c.side);
}
export function enter(tl, dir, s) {
  base(tl, s);
  tl.fromTo(lines(s.head), { yPercent: 0, xPercent: -30, autoAlpha: 0 }, { xPercent: 0, autoAlpha: 1, duration: 1.1, ease: 'power3.out', stagger: 0.1 }, 0.5);
  fadeUp(tl, s.side, 1.2);
}
export const exit = exitDefault;