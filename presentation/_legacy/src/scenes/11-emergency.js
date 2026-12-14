import { block, riseLines, lines, fadeUp, base, exitDefault, gsap } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h1', 'left:120px;top:250px;width:900px', `<div data-split>${c.head}</div>`);
  s.ring = block(s.root, '', 'left:120px;top:628px;width:72px;height:72px', `<svg width="72" height="72" viewBox="0 0 72 72"><circle cx="36" cy="36" r="33" fill="none" stroke="var(--line)" stroke-width="1.5"/><circle class="prog" cx="36" cy="36" r="33" fill="none" stroke="var(--fg)" stroke-width="1.5" stroke-linecap="round" transform="rotate(-90 36 36)" stroke-dasharray="208" stroke-dashoffset="208"/><circle cx="36" cy="36" r="6" fill="var(--fg)"/></svg>`);
  s.body = block(s.root, 'body muted', 'left:230px;top:630px;width:620px', c.body);
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.3, dir, { dur: 1.3, stagger: 0.12 });
  fadeUp(tl, s.ring, 1.4, { y: 0 });
  tl.fromTo(s.ring.querySelector('.prog'), { strokeDashoffset: 208 }, { strokeDashoffset: 0, duration: 2.4, ease: 'power1.inOut' }, 1.6);
  fadeUp(tl, s.body, 1.7, { y: 10 });
}
export const exit = exitDefault;