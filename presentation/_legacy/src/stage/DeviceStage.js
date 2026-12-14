import gsap from 'gsap';
import { reducedMotion } from '../nav/bus.js';

const PARK = { x: 960, y: 1500, scale: 1, rotateY: 0, rotateZ: 0, opacity: 0, interactive: false };
const full = (p = {}) => ({ ...PARK, ...p });

class Device {
  constructor(el) { this.el = el; this.pose = full(); this.tween = null; this.onSettle = null; this.onStart = null; }
  /** Returns the GSAP tween/timeline. Overwrites any in-flight move. */
  goTo(pose, { duration = 1.1, immediate = false, ease = 'power3.inOut', delay = 0 } = {}) {
    this.pose = pose = full(pose);
    this.tween?.kill();
    const vars = { x: pose.x, y: pose.y, scale: pose.scale, rotateY: pose.rotateY, rotateZ: pose.rotateZ, autoAlpha: pose.opacity,
      xPercent: 0, yPercent: 0, transformPerspective: 1800, force3D: true };
    this.onStart?.();
    if (immediate) { gsap.set(this.el, vars); this.tween = null; this.onSettle?.(); return null; }
    if (reducedMotion()) { // crossfade only
      const tl = gsap.timeline({ onComplete: () => this.onSettle?.() });
      tl.to(this.el, { autoAlpha: 0, duration: 0.2 }).set(this.el, vars).to(this.el, { autoAlpha: pose.opacity, duration: 0.25 });
      return (this.tween = tl);
    }
    return (this.tween = gsap.to(this.el, { ...vars, duration, delay, ease, onComplete: () => this.onSettle?.() }));
  }
  get interactive() { const p = this.pose; return !!p.interactive && p.rotateY === 0 && p.rotateZ === 0 && p.opacity > 0; }
}

export class DeviceStage {
  constructor(layer) {
    layer.insertAdjacentHTML('beforeend', `
      <div class="device" id="phone"><div class="device-pool"></div><div class="body"><i class="btn vol1"></i><i class="btn vol2"></i><i class="btn pwr"></i>
        <div class="screen"><canvas id="live-screen" width="1080" height="2424" tabindex="0"></canvas>
          <div class="overlay"><img src="/assets/fitness.svg" alt=""><div class="msg">Connecting to device\u2026</div><small class="sub"></small></div></div>
        <i class="hole"></i></div></div>
      <div class="device" id="laptop"><div class="lid"><div class="chrome"><i></i><i></i><i></i><div class="url">127.0.0.1:5173</div></div>
        <div class="page"><div class="missing"><h4>Web portal not running</h4><p>Start it with <code>npm run dev</code> in <code>web/</code>, then reload this scene.</p></div></div></div><div class="base"></div></div>
      <div class="device" id="watch"><div class="strap t"></div><div class="strap b"></div><div class="case"><div class="face">
        <div class="time">10:09</div><div class="row"><div><b>6,420</b>steps</div><div><b>72</b>bpm</div></div><div class="ill">placeholder values</div></div></div>
        <div class="tag">Illustration, not a live watch</div></div>`);
    const $ = (s) => layer.querySelector(s);
    this.phoneEl = $('#phone'); this.canvas = $('#live-screen');
    this.phone = new Device(this.phoneEl); this.laptop = new Device($('#laptop')); this.watch = new Device($('#watch'));
    this.overlay = $('#phone .overlay');
    this.interactive = false;
    this.phone.onStart = () => this._interactive(false);
    this.phone.onSettle = () => this._interactive(this.phone.interactive);
    for (const d of [this.phone, this.laptop, this.watch]) gsap.set(d.el, { x: 960, y: 1500, autoAlpha: 0, transformPerspective: 1800 });
    window.addEventListener('live:status', (e) => this._status(e.detail));
    this._laptopLoaded = false;
  }
  _interactive(v) {
    if (v === this.interactive && !this._force) return;
    this.interactive = v;
    this.phoneEl.classList.toggle('is-interactive', v);
    window.dispatchEvent(new CustomEvent('stage:interactive', { detail: v }));
  }
  _status(s) {
    const live = s === 'streaming';
    if (live) this._seenFrame = true;
    // Once a frame has been shown keep it on screen (stale) while the stream recovers; the overlay is for the first connect only.
    this.phoneEl.classList.toggle('is-live', live || !!this._seenFrame);
    this.phoneEl.classList.toggle('is-stale', !live && !!this._seenFrame);
    const msg = this.overlay.querySelector('.msg'), sub = this.overlay.querySelector('.sub');
    if (s === 'unavailable' || s === 'disconnected') { msg.textContent = 'Device not connected'; sub.textContent = 'Start the bridge: npm run bridge'; }
    else { msg.textContent = 'Connecting to device\u2026'; sub.textContent = ''; }
  }
  /** Move the phone. Returns the tween. */
  goTo(pose, opts) { return this.phone.goTo(pose, opts); }
  /** Apply a scene's whole device layout (phone + laptop + watch). */
  applyScene(scene, opts = {}) {
    const ex = scene.extras || {};
    const t = this.goTo(scene.phone, opts);
    this.laptop.goTo(ex.laptop ? { ...ex.laptop } : { x: 960, y: 1500, opacity: 0 }, opts);
    this.watch.goTo(ex.watch ? { ...ex.watch } : { x: 960, y: 1500, opacity: 0 }, opts);
    return t;
  }
  hideExtras(opts = {}) { this.laptop.goTo({ ...this.laptop.pose, opacity: 0 }, opts); this.watch.goTo({ ...this.watch.pose, opacity: 0 }, opts); }
  setFocused(v) { this.phoneEl.classList.toggle('is-focused', v); }
  /** Lazily load the web portal into the laptop (first entry of scene 12). */
  async loadPortal() {
    if (this._laptopLoaded) return; this._laptopLoaded = true;
    const url = 'http://127.0.0.1:5173';
    const page = this.laptop.el.querySelector('.page'), missing = this.laptop.el.querySelector('.missing');
    const ctl = new AbortController(); const to = setTimeout(() => ctl.abort(), 2500);
    try {
      await fetch(url, { mode: 'no-cors', signal: ctl.signal }); clearTimeout(to);
      const f = document.createElement('iframe'); f.src = url; f.title = 'Web portal'; f.loading = 'eager'; page.prepend(f);
    } catch { clearTimeout(to); missing.classList.add('is-on'); }
  }
}
