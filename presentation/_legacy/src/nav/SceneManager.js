import gsap from 'gsap';
import { emit, reducedMotion } from './bus.js';
import { splitAll } from '../scenes/util.js';

const EXIT = 0.38, ENTER_AT = 0.3;

export class SceneManager {
  constructor({ scenes, modules, root, stage, theme }) {
    this.data = scenes; this.stage = stage; this.theme = theme; this.cur = -1; this.tl = null; this.items = [];
    this.demo = null; // set by demo.js
    scenes.forEach((data, i) => {
      const el = document.createElement('section'); el.className = 'scene'; el.dataset.id = data.id; root.appendChild(el);
      const s = { root: el, data, ctx: { stage, theme }, index: i };
      modules[i].build(s); this.items.push({ s, mod: modules[i], el, data });
    });
  }
  async init() {
    await document.fonts.ready;
    this.items.forEach((it) => splitAll(it.el));
    const id = location.hash.replace(/^#\/?/, '');
    const idx = Math.max(0, this.data.findIndex((d) => d.id === id));
    this.go(idx, { immediate: true, initial: true });
    window.addEventListener('hashchange', () => { const j = this.data.findIndex((d) => d.id === location.hash.replace(/^#\/?/, '')); if (j >= 0) this.go(j); });
  }
  get index() { return this.cur; }
  get scene() { return this.data[this.cur]; }
  next() { this.go(this.cur + 1); } prev() { this.go(this.cur - 1); }

  _hide(it) { it.el.classList.remove('is-active'); gsap.set(it.el, { opacity: 1 }); }

  go(i, { immediate = false, initial = false, remote = false } = {}) {
    i = Math.max(0, Math.min(this.data.length - 1, i));
    if (i === this.cur && !initial) return;
    if (this.demo?.active) this.demo.exit({ restore: false });
    const from = this.cur, dir = i >= from ? 1 : -1; this.cur = i;
    this.tl?.kill(); // overwrite any in-flight transition
    this.items.forEach((it, k) => { if (k !== from && k !== i) { gsap.killTweensOf(it.el); this._hide(it); } });
    const out = this.items[from], inn = this.items[i], reduced = reducedMotion();
    const tl = this.tl = gsap.timeline();

    this.theme(inn.data.stage, { duration: reduced ? 0.3 : 0.9, immediate });
    if (initial && inn.data.phoneFrom) { this.stage.goTo({ ...inn.data.phone, ...inn.data.phoneFrom }, { immediate: true }); }
    this.stage.applyScene(inn.data, { immediate, duration: 1.1, delay: initial && !immediate ? 0.3 : 0 });

    if (out && from !== i) {
      if (reduced) tl.to(out.el, { opacity: 0, duration: 0.2 }, 0);
      else { const x = gsap.timeline(); out.mod.exit(x, dir, out.s); tl.add(x, 0); }
      tl.call(() => this._hide(out), null, reduced ? 0.2 : EXIT);
    }
    const at = out && from !== i ? (reduced ? 0.2 : ENTER_AT) : 0;
    tl.call(() => { gsap.set(inn.el, { opacity: reduced ? 0 : 1 }); inn.el.classList.add('is-active'); }, null, at);
    const e = gsap.timeline(); inn.mod.enter(e, dir, inn.s);
    if (reduced) { e.progress(1); tl.to(inn.el, { opacity: 1, duration: 0.3 }, at); } else tl.add(e, at);
    if (immediate) { tl.progress(1); }
    if (location.hash !== `#/${inn.data.id}`) history.replaceState(null, '', `#/${inn.data.id}`);
    emit('scene', { index: i, id: inn.data.id, remote });
  }
}