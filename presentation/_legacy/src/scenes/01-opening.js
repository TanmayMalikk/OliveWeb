import { block, markSVG, drawMark, riseLines, lines, fadeUp, base, exitDefault } from './util.js';
export function build(s) {
  s.mark = block(s.root, 'mark-wrap', 'left:900px;top:96px;width:120px;height:120px', markSVG(120));
  s.word = block(s.root, 'display h1', 'left:0;top:250px;width:1920px;text-align:center', `<div data-split>${s.data.copy.wordmark}</div>`);
  s.line = block(s.root, 'small muted', 'left:0;top:392px;width:1920px;text-align:center', 'Live on a real Android phone');
}
export function enter(tl, dir, s) {
  base(tl, s);
  drawMark(tl, s.mark, 0.1);
  riseLines(tl, lines(s.word), 1.0, dir, { dur: 1.3 });
  fadeUp(tl, s.line, 1.9, { y: 10 });
}
export const exit = exitDefault;