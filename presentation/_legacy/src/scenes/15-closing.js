import { block, markSVG, drawMark, riseLines, lines, fadeUp, base, exitDefault } from './util.js';
export function build(s) {
  const c = s.data.copy;
  s.mark = block(s.root, '', 'left:890px;top:150px;width:140px;height:140px', markSVG(140));
  s.word = block(s.root, 'display hero', 'left:0;top:340px;width:1920px;text-align:center', `<div data-split>${c.wordmark}</div>`);
  s.tag = block(s.root, 'display h3 muted', 'left:0;top:590px;width:1920px;text-align:center', c.tag);
  s.fine = block(s.root, 'small muted', 'left:0;top:990px;width:1920px;text-align:center', c.fine);
}
export function enter(tl, dir, s) {
  base(tl, s);
  drawMark(tl, s.mark, 0.4);
  riseLines(tl, lines(s.word), 1.1, dir, { dur: 1.4 });
  fadeUp(tl, s.tag, 1.9, { y: 14, dur: 1.1 });
  fadeUp(tl, s.fine, 2.6, { y: 0, dur: 1.2 });
}
export const exit = exitDefault;