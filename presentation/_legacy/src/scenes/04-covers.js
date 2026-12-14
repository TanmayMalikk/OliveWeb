import { block, drawRule, riseLines, lines, base, exitDefault, gsap } from './util.js';
const COLS = [207, 770, 1300];
export function build(s) {
  const c = s.data.copy;
  s.head = block(s.root, 'display h2', 'left:120px;top:110px;width:1300px', `<div data-split>${c.head}</div>`);
  s.shelf = block(s.root, 'rule', 'left:120px;top:962px;width:1680px;height:1px', '');
  s.tiles = [['/assets/daily-digest.svg', 770], ['/assets/game.svg', 1300]].map(([src, x]) =>
    block(s.root, 'tile', `left:${x}px;top:702px;width:258px;height:258px`, `<img src="${src}" alt="">`));
  s.caps = c.items.map(([a, b], i) => block(s.root, 'cap', `left:${COLS[i]}px;top:978px`, `<b>${a}</b><span>${b}</span>`));
}
export function enter(tl, dir, s) {
  base(tl, s);
  riseLines(tl, lines(s.head), 0.2, dir);
  drawRule(tl, s.shelf, 0.3, { dur: 1.2 });
  tl.fromTo(s.tiles, { y: 60, autoAlpha: 0, scale: 0.94 }, { y: 0, autoAlpha: 1, scale: 1, duration: 1, ease: 'expo.out', stagger: 0.15 }, 0.7);
  tl.fromTo(s.caps, { autoAlpha: 0, x: -14 }, { autoAlpha: 1, x: 0, duration: 0.8, ease: 'power3.out', stagger: 0.12 }, 1.0);
}
export const exit = exitDefault;